package com.example.languagelearner.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocab_items")
data class VocabItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val term: String,
    val translation: String,
    val languageFrom: String,
    val languageTo: String,
    val example: String? = null,
    val isLearned: Boolean = false,
)

@Entity(tableName = "phrases")
data class Phrase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val translation: String,
    val context: String? = null,
    val languageFrom: String,
    val languageTo: String,
)

@Entity(tableName = "grammar_lessons")
data class GrammarLesson(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val level: String? = null,
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Long = 1,
    val name: String = "Пользователь",
    val xp: Int = 0,
)

@Entity(tableName = "study_levels")
data class StudyLevel(
    @PrimaryKey val code: String, // e.g. A1, A2, B1...
    val title: String,
    val difficulty: Int, // 1..5
    val requiredXp: Int,
)

