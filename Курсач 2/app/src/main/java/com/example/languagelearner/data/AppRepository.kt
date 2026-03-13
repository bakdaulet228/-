package com.example.languagelearner.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {

    val allVocab: Flow<List<VocabItem>> = db.vocabDao().getAll()
    val nextToLearn: Flow<VocabItem?> = db.vocabDao().getNextToLearn()
    val allPhrases: Flow<List<Phrase>> = db.phraseDao().getAll()
    val allGrammar: Flow<List<GrammarLesson>> = db.grammarDao().getAll()

    val profile: Flow<UserProfile?> = db.profileDao().observe()
    val vocabTotalCount: Flow<Int> = db.vocabDao().totalCount()
    val vocabLearnedCount: Flow<Int> = db.vocabDao().learnedCount()
    val studyLevels: Flow<List<StudyLevel>> = db.studyLevelDao().getAll()
    val authProfile: Flow<UserProfile?> = db.profileDao().observe()

    suspend fun initializeIfNeeded() {
        if (db.profileDao().getOnce() == null) {
            db.profileDao().upsert(UserProfile())
        }
        if (db.studyLevelDao().countOnce() == 0) {
            SeedData.seedStudyLevels(db)
        }
        if (db.vocabDao().countOnce() == 0 && db.phraseDao().countOnce() == 0 && db.grammarDao().countOnce() == 0) {
            SeedData.seed(db)
        }
    }

    suspend fun setUserName(name: String) {
        db.profileDao().setName(name)
    }

    suspend fun markVocabLearnedAndGainXp(itemId: Long, xpGain: Int) {
        val current = db.vocabDao().getByIdOnce(itemId) ?: return
        if (current.isLearned) return
        db.vocabDao().update(current.copy(isLearned = true))
        db.profileDao().addXp(xpGain)
    }

    suspend fun register(name: String, email: String, password: String) {
        db.profileDao().register(email = email, password = password, name = name)
    }

    /**
     * Возвращает true, если логин прошёл успешно.
     */
    suspend fun login(email: String, password: String): Boolean {
        val current = db.profileDao().getOnce() ?: return false
        val ok = current.email == email && current.password == password
        if (ok) {
            db.profileDao().setLoggedIn(true)
        }
        return ok
    }

    suspend fun logout() {
        db.profileDao().setLoggedIn(false)
    }

    suspend fun setTheme(theme: String) {
        db.profileDao().setTheme(theme)
    }

    suspend fun setFontScale(fontScale: Float) {
        db.profileDao().setFontScale(fontScale)
    }
}

