package com.neuralburn.presentation.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuralburn.domain.model.DashboardStats
import com.neuralburn.domain.usecase.GetUserStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface ProgressUiState {
    data object Loading : ProgressUiState
    data class Ready(val stats: DashboardStats) : ProgressUiState
}

@HiltViewModel
class ProgressViewModel @Inject constructor(
    getUserStats: GetUserStatsUseCase,
) : ViewModel() {

    val uiState: StateFlow<ProgressUiState> = getUserStats()
        .map<DashboardStats, ProgressUiState> { ProgressUiState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState.Loading)
}
