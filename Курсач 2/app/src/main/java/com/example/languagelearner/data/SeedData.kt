package com.example.languagelearner.data

object SeedData {

    suspend fun seed(db: AppDatabase) {
        seedStudyLevels(db)

        val vocab = listOf(
            VocabItem(
                term = "hello",
                translation = "привет",
                languageFrom = "en",
                languageTo = "ru",
                example = "Hello, how are you?",
                category = "Базовые фразы",
            ),
            VocabItem(
                term = "thank you",
                translation = "спасибо",
                languageFrom = "en",
                languageTo = "ru",
                example = "Thank you for your help!",
                category = "Вежливость",
            ),
            VocabItem(
                term = "book",
                translation = "книга",
                languageFrom = "en",
                languageTo = "ru",
                example = "This book is interesting.",
                category = "Учёба",
            ),
        )

        val phrases = listOf(
            Phrase(
                text = "Where is the nearest bus stop?",
                translation = "Где ближайшая автобусная остановка?",
                languageFrom = "en",
                languageTo = "ru",
                category = "Путешествия",
            ),
            Phrase(
                text = "I would like a cup of coffee.",
                translation = "Я бы хотел чашку кофе.",
                languageFrom = "en",
                languageTo = "ru",
                category = "Кафе",
            ),
        )

        val grammar = listOf(
            GrammarLesson(
                title = "Present Simple",
                description = "Используется для описания фактов, привычек и регулярных действий.\n\nПример: I work, she works.",
                level = "A1",
            ),
            GrammarLesson(
                title = "Past Simple",
                description = "Описывает действия, завершившиеся в прошлом.\n\nПример: I visited London last year.",
                level = "A2",
            ),
        )

        db.vocabDao().insertAll(vocab)
        db.phraseDao().insertAll(phrases)
        db.grammarDao().insertAll(grammar)
    }

    suspend fun seedStudyLevels(db: AppDatabase) {
        val levels = listOf(
            StudyLevel(code = "A1", title = "Beginner", difficulty = 1, requiredXp = 0),
            StudyLevel(code = "A2", title = "Elementary", difficulty = 2, requiredXp = 100),
            StudyLevel(code = "B1", title = "Intermediate", difficulty = 3, requiredXp = 250),
            StudyLevel(code = "B2", title = "Upper-Intermediate", difficulty = 4, requiredXp = 450),
            StudyLevel(code = "C1", title = "Advanced", difficulty = 5, requiredXp = 700),
        )
        db.studyLevelDao().insertAll(levels)
    }
}

