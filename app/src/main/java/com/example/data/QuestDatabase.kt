package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Vocabulary::class, UserProgress::class, CompletedLesson::class], version = 1, exportSchema = false)
abstract class QuestDatabase : RoomDatabase() {
    abstract fun questDao(): QuestDao

    companion object {
        @Volatile
        private var INSTANCE: QuestDatabase? = null

        fun getInstance(context: Context): QuestDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    QuestDatabase::class.java,
                    "kotoba_quest_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Use IO dispatcher to seed default data
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val database = getInstance(context)
                                val dao = database.questDao()
                                // Seeding vocabulary
                                val dataset = DefaultVocabulary.getInitialDataset()
                                dao.insertVocabularyList(dataset)
                                // Seeding initial single-row user progress
                                dao.saveUserProgress(UserProgress())
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
