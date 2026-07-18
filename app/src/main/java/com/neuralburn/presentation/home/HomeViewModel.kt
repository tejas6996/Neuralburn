package com.neuralburn.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.usecase.GetNextDatasetUseCase
import com.neuralburn.domain.usecase.HomeData
import com.neuralburn.domain.usecase.ObserveHomeStateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Ui state for the Home / Play tab. */
sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Ready(
        val categories: List<Category>,
        val selectedCategory: Category,
        val streak: Int,
        val shields: Int,
        val longestStreak: Int,
        val difficultyFor: Map<Category, Difficulty>,
        val totalSessions: Int,
        val isStarting: Boolean = false,
        val errorMessage: String? = null,
    ) : HomeUiState

    data object Empty : HomeUiState
}

/** One-shot navigation events. */
sealed interface HomeEvent {
    data class StartStudy(val datasetId: String) : HomeEvent
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeHomeState: ObserveHomeStateUseCase,
    private val getNextDataset: GetNextDatasetUseCase,
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<Category?>(null)
    private val starting = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    private val events = Channel<HomeEvent>(Channel.BUFFERED)
    val eventFlow = events.receiveAsFlow()

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(observeHomeState(), selectedCategory, starting, error) { home, selected, isStarting, err ->
                buildState(home, selected, isStarting, err)
            }.collect { _uiState.value = it }
        }
    }

    private fun buildState(home: HomeData, selected: Category?, isStarting: Boolean, err: String?): HomeUiState {
        if (home.categories.isEmpty()) return HomeUiState.Empty
        val effective = selected?.takeIf { it in home.categories } ?: home.categories.first()
        val profile = home.profile
        return HomeUiState.Ready(
            categories = home.categories,
            selectedCategory = effective,
            streak = profile.currentStreak,
            shields = profile.streakShields,
            longestStreak = profile.longestStreak,
            difficultyFor = home.categories.associateWith { profile.difficultyFor(it) },
            totalSessions = profile.totalSessions,
            isStarting = isStarting,
            errorMessage = err,
        )
    }

    fun onSelectCategory(category: Category) {
        error.value = null
        selectedCategory.value = category
    }

    fun onStart() {
        val state = _uiState.value as? HomeUiState.Ready ?: return
        if (state.isStarting) return
        error.value = null
        starting.value = true
        viewModelScope.launch {
            val dataset = getNextDataset(state.selectedCategory)
            starting.value = false
            if (dataset == null) {
                error.value = "No datasets available for ${state.selectedCategory.displayName} yet."
            } else {
                events.send(HomeEvent.StartStudy(dataset.id))
            }
        }
    }
}
