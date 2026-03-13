package com.example.languagelearner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.languagelearner.data.AppRepository
import com.example.languagelearner.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repo: AppRepository) : ViewModel() {

    data class UiState(
        val theme: String = "system",
        val fontScale: Float = 1.0f,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.profile.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                UserProfile(),
            ).collect { profile ->
                val p = profile ?: UserProfile()
                _state.value = UiState(
                    theme = p.theme,
                    fontScale = p.fontScale,
                )
            }
        }
    }

    companion object {
        fun factory(repo: AppRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(repo) as T
                }
            }
    }
}

