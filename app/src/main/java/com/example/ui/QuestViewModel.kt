package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class QuestViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: QuestRepository
    
    // Core Database Flows
    val allVocabulary: StateFlow<List<Vocabulary>>
    val userProgress: StateFlow<UserProgress?>
    val completedLessons: StateFlow<List<CompletedLesson>>

    // Navigation and Study Session State
    private val _currentScreen = MutableStateFlow<String>("splash")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Screen-specific selection parameters
    val selectedUnitId = MutableStateFlow(1)
    val selectedLessonId = MutableStateFlow(1)

    // Active learning session state
    private val _activeLessonWords = MutableStateFlow<List<Vocabulary>>(emptyList())
    val activeLessonWords: StateFlow<List<Vocabulary>> = _activeLessonWords.asStateFlow()

    private val _activeWordIndex = MutableStateFlow(0)
    val activeWordIndex: StateFlow<Int> = _activeWordIndex.asStateFlow()

    // Active quiz session state
    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    private val _quizQuestionIndex = MutableStateFlow(0)
    val quizQuestionIndex: StateFlow<Int> = _quizQuestionIndex.asStateFlow()

    private val _quizCorrectCount = MutableStateFlow(0)
    val quizCorrectCount: StateFlow<Int> = _quizCorrectCount.asStateFlow()

    private val _xpEarned = MutableStateFlow(0)
    val xpEarned: StateFlow<Int> = _xpEarned.asStateFlow()

    init {
        val database = QuestDatabase.getInstance(application)
        repository = QuestRepository(database.questDao())

        allVocabulary = repository.allVocabulary
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        userProgress = repository.userProgress
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

        completedLessons = repository.completedLessons
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Ensure database is populated right off the bat
        viewModelScope.launch {
            repository.ensureDatabaseSeeded()
        }
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    // Translate unit number to human category string
    fun getUnitCategoryName(unitId: Int): String {
        return when (unitId) {
            1 -> "Greetings"
            2 -> "Numbers"
            3 -> "Family"
            4 -> "School"
            5 -> "Food"
            6 -> "Travel"
            7 -> "Shopping"
            8 -> "Time & Dates"
            else -> "Greetings"
        }
    }

    // Start a lesson and prepare it
    fun startLesson(unitId: Int, lessonId: Int) {
        selectedUnitId.value = unitId
        selectedLessonId.value = lessonId

        val category = getUnitCategoryName(unitId)
        val fullVocab = allVocabulary.value

        // Filter words belonging to the category
        val categoryWords = fullVocab.filter { it.category == category }.sortedBy { it.id }
        
        // Partition words to three parts (one per lesson)
        val lessonWords = getWordsForLesson(categoryWords, lessonId)

        if (lessonWords.isNotEmpty()) {
            _activeLessonWords.value = lessonWords
            _activeWordIndex.value = 0
            _currentScreen.value = "lesson"
        } else {
            // Fallback, just go home
            _currentScreen.value = "home"
        }
    }

    private fun getWordsForLesson(categoryWords: List<Vocabulary>, lessonId: Int): List<Vocabulary> {
        if (categoryWords.isEmpty()) return emptyList()
        val partitionSize = (categoryWords.size + 2) / 3 // ceiling division
        val start = (lessonId - 1) * partitionSize
        val end = minOf(start + partitionSize, categoryWords.size)
        if (start >= categoryWords.size) return emptyList()
        return categoryWords.subList(start, end)
    }

    // Move to next word, or transition to quiz if words finished
    fun nextWord() {
        val nextIndex = _activeWordIndex.value + 1
        if (nextIndex < _activeLessonWords.value.size) {
            _activeWordIndex.value = nextIndex
        } else {
            // Concluded terms. Transition to checkout quiz!
            generateLessonQuiz()
            _quizQuestionIndex.value = 0
            _quizCorrectCount.value = 0
            _currentScreen.value = "quiz"
        }
    }

    // Generate exactly 5 quiz exercises from our learned words
    private fun generateLessonQuiz() {
        val lessonWords = _activeLessonWords.value
        val allWords = allVocabulary.value
        val questions = mutableListOf<QuizQuestion>()

        if (lessonWords.isEmpty()) return

        // 1. Multiple Choice (Jp Word -> Eng Meaning)
        val word1 = lessonWords[0]
        questions.add(
            QuizQuestion.MultipleChoice(
                word = word1,
                question = "What does \"${word1.japanese}\" mean?",
                options = createDistractors(word1.english, allWords),
                correctAnswer = word1.english
            )
        )

        // 2. Reverse Translation (Eng Meaning -> JP Word)
        val word2 = if (lessonWords.size > 1) lessonWords[1] else lessonWords[0]
        questions.add(
            QuizQuestion.ReverseTranslation(
                word = word2,
                question = "Choose the Japanese word for \"${word2.english}\":",
                options = createJapaneseDistractors(word2.japanese, allWords),
                correctAnswer = word2.japanese
            )
        )

        // 3. Sentence Understanding (Jp Sentence -> Eng Translation)
        val word3 = if (lessonWords.size > 2) lessonWords[2] else lessonWords[0]
        questions.add(
            QuizQuestion.SentenceUnderstanding(
                word = word3,
                question = "Translate this Japanese sentence:",
                sentence = word3.exampleSentence,
                options = createSentenceDistractors(word3.exampleTranslation, allWords),
                correctAnswer = word3.exampleTranslation
            )
        )

        // 4. Hiragana Multiple Choice (Hiragana -> Eng Meaning)
        val word4 = if (lessonWords.size > 3) lessonWords[3] else (if (lessonWords.size > 1) lessonWords[1] else lessonWords[0])
        questions.add(
            QuizQuestion.MultipleChoice(
                word = word4,
                question = "What does \"${word4.hiragana}\" mean?",
                options = createDistractors(word4.english, allWords),
                correctAnswer = word4.english
            )
        )

        // 5. Matching Exercise (3 pairs)
        val matchingSet = lessonWords.take(3).toMutableList()
        while (matchingSet.size < 3 && allWords.isNotEmpty()) {
            val randomWord = allWords.random()
            if (!matchingSet.contains(randomWord)) {
                matchingSet.add(randomWord)
            }
        }
        val jpItems = matchingSet.map { it.japanese }.shuffled()
        val enItems = matchingSet.map { it.english }.shuffled()
        val pairs = matchingSet.associate { it.japanese to it.english }
        questions.add(
            QuizQuestion.Matching(
                jpOptions = jpItems,
                enOptions = enItems,
                correctPairs = pairs
            )
        )

        _quizQuestions.value = questions
    }

    private fun createDistractors(correct: String, allWords: List<Vocabulary>): List<String> {
        val distractors = allWords
            .map { it.english }
            .filter { it != correct && it.isNotBlank() }
            .distinct()
            .shuffled()
            .take(3)
            .toMutableList()
        distractors.add(correct)
        return distractors.shuffled()
    }

    private fun createJapaneseDistractors(correct: String, allWords: List<Vocabulary>): List<String> {
        val distractors = allWords
            .map { it.japanese }
            .filter { it != correct && it.isNotBlank() }
            .distinct()
            .shuffled()
            .take(3)
            .toMutableList()
        distractors.add(correct)
        return distractors.shuffled()
    }

    private fun createSentenceDistractors(correct: String, allWords: List<Vocabulary>): List<String> {
        val distractors = allWords
            .map { it.exampleTranslation }
            .filter { it != correct && it.isNotBlank() }
            .distinct()
            .shuffled()
            .take(3)
            .toMutableList()
        distractors.add(correct)
        return distractors.shuffled()
    }

    // Track answers
    fun submitQuizAnswer(isCorrect: Boolean) {
        if (isCorrect) {
            _quizCorrectCount.value += 1
        }
        val nextIndex = _quizQuestionIndex.value + 1
        if (nextIndex < _quizQuestions.value.size) {
            _quizQuestionIndex.value = nextIndex
        } else {
            // Quiz Completed! Wrap up and compute progress
            finalizeLessonAndQuiz()
        }
    }

    private fun finalizeLessonAndQuiz() {
        val unitId = selectedUnitId.value
        val lessonId = selectedLessonId.value
        val correctCount = _quizCorrectCount.value
        val totalQuestions = _quizQuestions.value.size

        // Calculate XP: 15 base points + 5 XP per correct answer
        val xpReward = 15 + (correctCount * 5)
        _xpEarned.value = xpReward

        viewModelScope.launch {
            // Mark lesson words as learned in database
            val updatedWords = _activeLessonWords.value.map { word ->
                word.copy(
                    isLearned = true,
                    masteryLevel = minOf(word.masteryLevel + 1, 3) // Increment mastery up to max 3
                )
            }
            repository.updateVocabularyList(updatedWords)

            // Insert lesson completion record
            repository.addCompletedLesson(unitId, lessonId)

            // Safely retrieve and update user progress metrics
            val currentProgress = repository.userProgress.first() ?: UserProgress()
            
            // Streak math with precision
            val ONE_DAY_MS = 24 * 60 * 60 * 1000L
            val currentTime = System.currentTimeMillis()
            val todayMidnight = (currentTime / ONE_DAY_MS) * ONE_DAY_MS
            val lastMidnight = (currentProgress.lastActiveDate / ONE_DAY_MS) * ONE_DAY_MS

            var newStreak = currentProgress.currentStreak
            var newWordsStudiedToday = currentProgress.studyWordsToday + updatedWords.size

            if (lastMidnight == 0L) {
                newStreak = 1
                newWordsStudiedToday = updatedWords.size
            } else if (todayMidnight == lastMidnight) {
                // Studied on the same day, streak doesn't change
            } else if (todayMidnight == lastMidnight + ONE_DAY_MS) {
                // Studied on consecutive days
                newStreak += 1
                newWordsStudiedToday = updatedWords.size // Reset daily words counter for a new day
            } else if (todayMidnight > lastMidnight + ONE_DAY_MS) {
                // Broken streak, resets back to 1
                newStreak = 1
                newWordsStudiedToday = updatedWords.size
            }

            val newLongest = maxOf(currentProgress.longestStreak, newStreak)

            val updatedProgress = currentProgress.copy(
                currentStreak = newStreak,
                longestStreak = newLongest,
                totalXp = currentProgress.totalXp + xpReward,
                lastActiveDate = currentTime,
                studyWordsToday = newWordsStudiedToday
            )

            repository.saveUserProgress(updatedProgress)

            // Move to Lesson Complete finish Screen
            _currentScreen.value = "complete"
        }
    }

    // Reset all states
    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _currentScreen.value = "home"
        }
    }

    // Update daily study word limits
    fun updateDailyGoal(goal: Int) {
        viewModelScope.launch {
            val progress = repository.userProgress.first() ?: UserProgress()
            repository.saveUserProgress(progress.copy(dailyGoalWords = goal))
        }
    }

    // Fast direct route continuing to uncompleted unit
    fun continueLearning() {
        val completed = completedLessons.value
        // Search first lock or uncompleted unit/lesson combo
        for (u in 1..8) {
            for (l in 1..3) {
                val isDone = completed.any { it.unitId == u && it.lessonId == l }
                if (!isDone) {
                    startLesson(u, l)
                    return
                }
            }
        }
        // If all completed, just launch first lesson again
        startLesson(1, 1)
    }

    // Clean diagnostic triggers
    fun forceAddXp(points: Int) {
        viewModelScope.launch {
            val progress = repository.userProgress.first() ?: UserProgress()
            repository.saveUserProgress(progress.copy(totalXp = progress.totalXp + points))
        }
    }
}

// Sealed design representations for the Dynamic Quiz UI
sealed interface QuizQuestion {
    val word: Vocabulary?

    data class MultipleChoice(
        override val word: Vocabulary,
        val question: String,
        val options: List<String>,
        val correctAnswer: String
    ) : QuizQuestion

    data class ReverseTranslation(
        override val word: Vocabulary,
        val question: String,
        val options: List<String>,
        val correctAnswer: String
    ) : QuizQuestion

    data class SentenceUnderstanding(
        override val word: Vocabulary,
        val question: String,
        val sentence: String,
        val options: List<String>,
        val correctAnswer: String
    ) : QuizQuestion

    data class Matching(
        override val word: Vocabulary? = null,
        val jpOptions: List<String>,
        val enOptions: List<String>,
        val correctPairs: Map<String, String>
    ) : QuizQuestion
}
