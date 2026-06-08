package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocabulary")
data class Vocabulary(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val japanese: String,
    val hiragana: String,
    val english: String,
    val category: String,
    val exampleSentence: String,
    val exampleTranslation: String,
    val masteryLevel: Int = 0, // 0 = New/Not Learned, 1, 2, 3 = Mastered
    val isLearned: Boolean = false
)
