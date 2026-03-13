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

// ------------------------------------------------------------------------------------
// Карточки
// ------------------------------------------------------------------------------------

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

    data class AchievementUi(
        val id: String,
        val title: String,
        val description: String,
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
        val achievements: List<AchievementUi>,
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

            val achievements = buildList {
                add(
                    AchievementUi(
                        id = "first_word",
                        title = "Первое слово",
                        description = "Выучите 1 слово.",
                        isUnlocked = learned >= 1,
                    ),
                )
                add(
                    AchievementUi(
                        id = "ten_words",
                        title = "Десять слов",
                        description = "Выучите 10 слов.",
                        isUnlocked = learned >= 10,
                    ),
                )
                add(
                    AchievementUi(
                        id = "hundred_xp",
                        title = "Сотня опыта",
                        description = "Наберите 100 XP.",
                        isUnlocked = xp >= 100,
                    ),
                )
            }

            UiState(
                profile = profile,
                vocabLearned = learned,
                vocabTotal = total,
                level = level,
                xpInLevel = xpInLevel,
                xpToNext = xpToNext,
                studyLevels = uiLevels,
                currentStudyLevel = current,
                achievements = achievements,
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
                achievements = emptyList(),
            ),
        )

    fun setName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repo.setUserName(trimmed)
        }
    }

    fun setTheme(theme: String) {
        viewModelScope.launch {
            repo.setTheme(theme)
        }
    }

    fun setFontScale(fontScale: Float) {
        viewModelScope.launch {
            repo.setFontScale(fontScale)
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

// ------------------------------------------------------------------------------------
// Авторизация (вход и регистрация)
// ------------------------------------------------------------------------------------

class AuthViewModel(private val repo: AppRepository) : ViewModel() {

    data class UiState(
        val isLoggedIn: Boolean = false,
        val hasAccount: Boolean = false,
        val isLoading: Boolean = false,
        val errorMessage: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.authProfile.collect { profile ->
                val p = profile ?: UserProfile()
                _state.value = _state.value.copy(
                    isLoggedIn = p.isLoggedIn,
                    hasAccount = !p.email.isNullOrBlank() && !p.password.isNullOrBlank(),
                )
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
        }
    }

    fun register(name: String, email: String, password: String) {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()
        if (trimmedName.isEmpty() || trimmedEmail.isEmpty() || trimmedPassword.isEmpty()) {
            _state.value = _state.value.copy(errorMessage = "Все поля обязательны")
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            try {
                repo.register(
                    name = trimmedName,
                    email = trimmedEmail,
                    password = trimmedPassword,
                )
            } catch (t: Throwable) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    errorMessage = "Ошибка регистрации: ${t.message}",
                )
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()
        if (trimmedEmail.isEmpty() || trimmedPassword.isEmpty()) {
            _state.value = _state.value.copy(errorMessage = "Введите email и пароль")
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            try {
                val ok = repo.login(
                    email = trimmedEmail,
                    password = trimmedPassword,
                )
                if (!ok) {
                    _state.value = _state.value.copy(
                        errorMessage = "Неверный email или пароль",
                    )
                }
            } catch (t: Throwable) {
                _state.value = _state.value.copy(
                    errorMessage = "Ошибка входа: ${t.message}",
                )
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    companion object {
        fun factory(repo: AppRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(repo) as T
                }
            }
    }
}


