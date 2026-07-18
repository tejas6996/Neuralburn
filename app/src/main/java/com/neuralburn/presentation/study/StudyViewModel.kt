package com.neuralburn.presentation.study

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuralburn.domain.model.DatasetItem
import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.GameConstants
import com.neuralburn.domain.repository.DatasetRepository
import com.neuralburn.domain.repository.UserProfileRepository
import com.neuralburn.domain.usecase.MarkDatasetShownUseCase
import com.neuralburn.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface StudyUiState {
    data object Loading : StudyUiState
    data class Error(val message: String) : StudyUiState

    data class Studying(
        val title: String,
        val items: List<DatasetItem>,
        val index: Int,
        val secondsLeft: Int,
        val totalSeconds: Int,
        val countingDown: Boolean,
        val countdownValue: Int,
    ) : StudyUiState {
        val total: Int get() = items.size
        val isLastCard: Boolean get() = index >= items.lastIndex
        val timeFraction: Float get() = if (totalSeconds == 0) 0f else secondsLeft.toFloat() / totalSeconds
    }
}

sealed interface StudyEvent {
    data class StartQuiz(val datasetId: String, val difficulty: String) : StudyEvent
}

@HiltViewModel
class StudyViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val datasetRepository: DatasetRepository,
    private val userProfileRepository: UserProfileRepository,
    private val markDatasetShown: MarkDatasetShownUseCase,
) : ViewModel() {

    private val datasetId: String = checkNotNull(savedStateHandle[Routes.Args.DATASET_ID])

    private val _uiState = MutableStateFlow<StudyUiState>(StudyUiState.Loading)
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    private val events = Channel<StudyEvent>(Channel.BUFFERED)
    val eventFlow = events.receiveAsFlow()

    private var difficulty: Difficulty = Difficulty.WARM_UP
    private var finished = false

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val dataset = datasetRepository.getDatasetById(datasetId)
            if (dataset == null) {
                _uiState.value = StudyUiState.Error("This challenge could not be loaded.")
                return@launch
            }
            difficulty = userProfileRepository.getProfile().difficultyFor(dataset.category)
            _uiState.value = StudyUiState.Studying(
                title = dataset.title,
                items = dataset.items,
                index = 0,
                secondsLeft = GameConstants.STUDY_DURATION_SECONDS,
                totalSeconds = GameConstants.STUDY_DURATION_SECONDS,
                countingDown = false,
                countdownValue = GameConstants.STUDY_COUNTDOWN_SECONDS,
            )
            runTimer()
        }
    }

    /** Drains the study clock; when it hits zero we move on whether or not the
     * user finished swiping (the timer is visible but not blocking). */
    private fun runTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _uiState.value as? StudyUiState.Studying ?: return@launch
                if (current.countingDown) return@launch
                val next = current.secondsLeft - 1
                if (next <= 0) {
                    _uiState.value = current.copy(secondsLeft = 0)
                    beginCountdown()
                    return@launch
                }
                _uiState.value = current.copy(secondsLeft = next)
            }
        }
    }

    /** Forward-only swipe. Past the last card we start the quiz countdown. */
    fun onSwipeNext() {
        val current = _uiState.value as? StudyUiState.Studying ?: return
        if (current.countingDown) return
        if (current.index < current.items.lastIndex) {
            _uiState.value = current.copy(index = current.index + 1)
        } else {
            beginCountdown()
        }
    }

    private fun beginCountdown() {
        val current = _uiState.value as? StudyUiState.Studying ?: return
        if (current.countingDown) return
        _uiState.value = current.copy(countingDown = true, countdownValue = GameConstants.STUDY_COUNTDOWN_SECONDS)
        viewModelScope.launch {
            for (n in GameConstants.STUDY_COUNTDOWN_SECONDS downTo 1) {
                val s = _uiState.value as? StudyUiState.Studying ?: return@launch
                _uiState.value = s.copy(countdownValue = n)
                delay(800)
            }
            finish()
        }
    }

    private suspend fun finish() {
        if (finished) return
        finished = true
        markDatasetShown(datasetId)
        events.send(StudyEvent.StartQuiz(datasetId, difficulty.name))
    }
}
