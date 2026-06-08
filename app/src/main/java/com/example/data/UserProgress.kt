package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val id: Int = 1, // Single row user config
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalXp: Int = 0,
    val lastActiveDate: Long = 0, // Milliseconds timestamp of study day
    val dailyGoalWords: Int = 10, // Default 10 words per day
    val studyWordsToday: Int = 0 // Words studied today
)
