package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestDao {
    @Query("SELECT * FROM vocabulary")
    fun getAllVocabularyFlow(): Flow<List<Vocabulary>>

    @Query("SELECT * FROM vocabulary")
    suspend fun getAllVocabularyList(): List<Vocabulary>

    @Query("SELECT * FROM vocabulary WHERE category = :category")
    fun getVocabularyByCategoryFlow(category: String): Flow<List<Vocabulary>>

    @Query("SELECT * FROM vocabulary WHERE category = :category")
    suspend fun getVocabularyByCategoryList(category: String): List<Vocabulary>

    @Query("SELECT COUNT(*) FROM vocabulary WHERE isLearned = 1")
    fun getLearnedWordsCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabularyList(vocabulary: List<Vocabulary>)

    @Update
    suspend fun updateVocabulary(vocabulary: Vocabulary)

    @Update
    suspend fun updateVocabularyList(vocabulary: List<Vocabulary>)

    // User Progress queries
    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    fun getUserProgressFlow(): Flow<UserProgress?>

    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    suspend fun getUserProgress(): UserProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProgress(progress: UserProgress)

    // Completed Lessons queries
    @Query("SELECT * FROM completed_lessons")
    fun getAllCompletedLessonsFlow(): Flow<List<CompletedLesson>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedLesson(lesson: CompletedLesson)

    @Query("DELETE FROM completed_lessons")
    suspend fun clearCompletedLessons()

    @Query("UPDATE vocabulary SET isLearned = 0, masteryLevel = 0")
    suspend fun resetVocabularyProgress()
}
