package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuestRepository(private val dao: QuestDao) {

    val allVocabulary: Flow<List<Vocabulary>> = dao.getAllVocabularyFlow()
    val userProgress: Flow<UserProgress?> = dao.getUserProgressFlow()
    val completedLessons: Flow<List<CompletedLesson>> = dao.getAllCompletedLessonsFlow()

    suspend fun getVocabularyByCategory(category: String): List<Vocabulary> = withContext(Dispatchers.IO) {
        dao.getVocabularyByCategoryList(category)
    }

    suspend fun updateVocabulary(word: Vocabulary) = withContext(Dispatchers.IO) {
        dao.updateVocabulary(word)
    }

    suspend fun updateVocabularyList(words: List<Vocabulary>) = withContext(Dispatchers.IO) {
        dao.updateVocabularyList(words)
    }

    suspend fun saveUserProgress(progress: UserProgress) = withContext(Dispatchers.IO) {
        dao.saveUserProgress(progress)
    }

    suspend fun addCompletedLesson(unitId: Int, lessonId: Int) = withContext(Dispatchers.IO) {
        dao.insertCompletedLesson(CompletedLesson(unitId = unitId, lessonId = lessonId))
    }

    suspend fun resetAllProgress() = withContext(Dispatchers.IO) {
        dao.resetVocabularyProgress()
        dao.clearCompletedLessons()
        dao.saveUserProgress(UserProgress(id = 1))
    }

    /**
     * Ensures data is seeded if Room onCreate callbacks haven't processed yet or ran into a race.
     */
    suspend fun ensureDatabaseSeeded() = withContext(Dispatchers.IO) {
        val currentWords = dao.getAllVocabularyList()
        if (currentWords.isEmpty()) {
            val defaultWords = DefaultVocabulary.getInitialDataset()
            dao.insertVocabularyList(defaultWords)
        }
        val progress = dao.getUserProgress()
        if (progress == null) {
            dao.saveUserProgress(UserProgress(id = 1))
        }
    }
}
