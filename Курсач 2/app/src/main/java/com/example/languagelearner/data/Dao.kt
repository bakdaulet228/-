package com.example.languagelearner.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabDao {
    @Query("SELECT * FROM vocab_items ORDER BY id")
    fun getAll(): Flow<List<VocabItem>>

    @Query("SELECT * FROM vocab_items WHERE isLearned = 0 ORDER BY id LIMIT 1")
    fun getNextToLearn(): Flow<VocabItem?>

    @Query("SELECT * FROM vocab_items WHERE id = :id LIMIT 1")
    suspend fun getByIdOnce(id: Long): VocabItem?

    @Query("SELECT COUNT(*) FROM vocab_items")
    suspend fun countOnce(): Int

    @Query("SELECT COUNT(*) FROM vocab_items")
    fun totalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocab_items WHERE isLearned = 1")
    fun learnedCount(): Flow<Int>

    @Update
    suspend fun update(item: VocabItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<VocabItem>)
}

@Dao
interface PhraseDao {
    @Query("SELECT * FROM phrases ORDER BY id")
    fun getAll(): Flow<List<Phrase>>

    @Query("SELECT COUNT(*) FROM phrases")
    suspend fun countOnce(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<Phrase>)
}

@Dao
interface GrammarDao {
    @Query("SELECT * FROM grammar_lessons ORDER BY id")
    fun getAll(): Flow<List<GrammarLesson>>

    @Query("SELECT COUNT(*) FROM grammar_lessons")
    suspend fun countOnce(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<GrammarLesson>)
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observe(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfile)

    @Query("UPDATE user_profile SET xp = xp + :delta WHERE id = 1")
    suspend fun addXp(delta: Int)

    @Query("UPDATE user_profile SET name = :name WHERE id = 1")
    suspend fun setName(name: String)

    @Query(
        "UPDATE user_profile " +
            "SET email = :email, password = :password, name = :name, isLoggedIn = 1 " +
            "WHERE id = 1",
    )
    suspend fun register(email: String, password: String, name: String)

    @Query("UPDATE user_profile SET isLoggedIn = :loggedIn WHERE id = 1")
    suspend fun setLoggedIn(loggedIn: Boolean)

    @Query("UPDATE user_profile SET theme = :theme WHERE id = 1")
    suspend fun setTheme(theme: String)

    @Query("UPDATE user_profile SET fontScale = :fontScale WHERE id = 1")
    suspend fun setFontScale(fontScale: Float)
}

@Dao
interface StudyLevelDao {
    @Query("SELECT * FROM study_levels ORDER BY requiredXp ASC")
    fun getAll(): Flow<List<StudyLevel>>

    @Query("SELECT COUNT(*) FROM study_levels")
    suspend fun countOnce(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StudyLevel>)
}

