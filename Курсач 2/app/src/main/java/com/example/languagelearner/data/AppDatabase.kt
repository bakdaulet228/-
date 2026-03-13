package com.example.languagelearner.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [VocabItem::class, Phrase::class, GrammarLesson::class, UserProfile::class, StudyLevel::class],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vocabDao(): VocabDao
    abstract fun phraseDao(): PhraseDao
    abstract fun grammarDao(): GrammarDao
    abstract fun profileDao(): ProfileDao
    abstract fun studyLevelDao(): StudyLevelDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "language_learner.db",
            )
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}

