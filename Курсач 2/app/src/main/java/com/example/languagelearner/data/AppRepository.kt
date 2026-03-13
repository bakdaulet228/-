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
}

