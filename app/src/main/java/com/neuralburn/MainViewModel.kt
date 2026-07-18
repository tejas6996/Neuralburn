package com.neuralburn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuralburn.core.ui.theme.AppTheme
import com.neuralburn.domain.repository.UserProfileRepository
import com.neuralburn.domain.usecase.EnsureSeededUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** App-level state: which cosmetic theme to apply, and first-launch seeding. */
@HiltViewModel
class MainViewModel @Inject constructor(
    profileRepository: UserProfileRepository,
    ensureSeeded: EnsureSeededUseCase,
) : ViewModel() {

    val activeTheme: StateFlow<AppTheme> = profileRepository.observeProfile()
        .map { AppTheme.fromId(it.activeTheme) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppTheme.DEFAULT)

    init {
        viewModelScope.launch { ensureSeeded() }
    }
}
