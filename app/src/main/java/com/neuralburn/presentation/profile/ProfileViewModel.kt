package com.neuralburn.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuralburn.core.ui.theme.AppTheme
import com.neuralburn.domain.model.UserProfile
import com.neuralburn.domain.repository.UserProfileRepository
import com.neuralburn.domain.usecase.SetActiveThemeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ThemeOption(
    val theme: AppTheme,
    val unlocked: Boolean,
    val active: Boolean,
)

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Ready(
        val currentStreak: Int,
        val longestStreak: Int,
        val totalSessions: Int,
        val shields: Int,
        val themes: List<ThemeOption>,
    ) : ProfileUiState
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    profileRepository: UserProfileRepository,
    private val setActiveTheme: SetActiveThemeUseCase,
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = profileRepository.observeProfile()
        .map<UserProfile, ProfileUiState> { profile ->
            ProfileUiState.Ready(
                currentStreak = profile.currentStreak,
                longestStreak = profile.longestStreak,
                totalSessions = profile.totalSessions,
                shields = profile.streakShields,
                themes = AppTheme.entries.map { theme ->
                    ThemeOption(
                        theme = theme,
                        unlocked = theme.id in profile.unlockedThemes,
                        active = theme.id == profile.activeTheme,
                    )
                },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState.Loading)

    fun onSelectTheme(theme: AppTheme) {
        viewModelScope.launch { setActiveTheme(theme.id) }
    }
}
