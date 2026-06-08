package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completed_lessons")
data class CompletedLesson(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val unitId: Int,
    val lessonId: Int,
    val completedAt: Long = System.currentTimeMillis()
)
