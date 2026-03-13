package com.example.languagelearner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.languagelearner.data.AppRepository
import com.example.languagelearner.data.GrammarLesson
import com.example.languagelearner.data.Phrase
import com.example.languagelearner.data.StudyLevel
import com.example.languagelearner.data.UserProfile
import com.example.languagelearner.data.VocabItem
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FlashcardsViewModel(private val repo: AppRepository) : ViewModel() {

    data class UiState(val current: VocabItem?)

    private val _state = MutableStateFlow(UiState(current = null))
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.nextToLearn.collect { item ->
                _state.value = UiState(current = item)
            }
        }
    }

    suspend fun markKnown(item: VocabItem) {
        repo.markVocabLearnedAndGainXp(item.id, xpGain = 10)
    }

    suspend fun skip(item: VocabItem) {
        // Просто не отмечаем как выученное, следующее слово придёт из потока
    }

    companion object {
        fun factory(repo: AppRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FlashcardsViewModel(repo) as T
                }
            }
    }
}

class PhrasesViewModel(repo: AppRepository) : ViewModel() {
    val phrases: StateFlow<List<Phrase>> =
        repo.allPhrases
            .map { it }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    companion object {
        fun factory(repo: AppRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PhrasesViewModel(repo) as T
                }
            }
    }
}

class GrammarViewModel(repo: AppRepository) : ViewModel() {
    val lessons: StateFlow<List<GrammarLesson>> =
        repo.allGrammar
            .map { it }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    companion object {
        fun factory(repo: AppRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GrammarViewModel(repo) as T
                }
            }
    }
}

class ProfileViewModel(private val repo: AppRepository) : ViewModel() {

    data class StudyLevelUi(
        val code: String,
        val title: String,
        val difficulty: Int,
        val requiredXp: Int,
        val isUnlocked: Boolean,
    )

    data class UiState(
        val profile: UserProfile,
        val vocabLearned: Int,
        val vocabTotal: Int,
        val level: Int,
        val xpInLevel: Int,
        val xpToNext: Int,
        val studyLevels: List<StudyLevelUi>,
        val currentStudyLevel: StudyLevelUi?,
    )

    private val emptyProfile = UserProfile()
    private val xpPerLevel = 100

    val state: StateFlow<UiState> =
        combine(
            repo.profile.map { it ?: emptyProfile },
            repo.vocabLearnedCount,
            repo.vocabTotalCount,
            repo.studyLevels,
        ) { profile, learned, total, levels ->
            val xp = profile.xp.coerceAtLeast(0)
            val level = (xp / xpPerLevel) + 1
            val xpInLevel = xp % xpPerLevel
            val xpToNext = xpPerLevel - xpInLevel

            val uiLevels = levels
                .sortedBy { it.requiredXp }
                .map { it.toUi(xp) }
            val current = uiLevels.lastOrNull { it.isUnlocked } ?: uiLevels.firstOrNull()

            UiState(
                profile = profile,
                vocabLearned = learned,
                vocabTotal = total,
                level = level,
                xpInLevel = xpInLevel,
                xpToNext = xpToNext,
                studyLevels = uiLevels,
                currentStudyLevel = current,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            UiState(
                profile = emptyProfile,
                vocabLearned = 0,
                vocabTotal = 0,
                level = 1,
                xpInLevel = 0,
                xpToNext = xpPerLevel,
                studyLevels = emptyList(),
                currentStudyLevel = null,
            ),
        )

    fun setName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repo.setUserName(trimmed)
        }
    }

    companion object {
        fun factory(repo: AppRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProfileViewModel(repo) as T
                }
            }
    }
}

private fun StudyLevel.toUi(userXp: Int): ProfileViewModel.StudyLevelUi {
    return ProfileViewModel.StudyLevelUi(
        code = code,
        title = title,
        difficulty = difficulty,
        requiredXp = requiredXp,
        isUnlocked = userXp >= requiredXp,
    )
}

