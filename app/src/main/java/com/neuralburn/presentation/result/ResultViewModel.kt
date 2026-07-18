package com.neuralburn.presentation.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.StarThresholds
import com.neuralburn.domain.repository.DatasetRepository
import com.neuralburn.domain.repository.SessionRepository
import com.neuralburn.domain.repository.UserProfileRepository
import com.neuralburn.domain.usecase.GetNextDatasetUseCase
import com.neuralburn.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** A single row in the answer review. */
data class ReviewItem(
    val number: Int,
    val isCorrect: Boolean,
    val questionText: String?,
    val userAnswer: String,
    val correctAnswer: String?,
    val explanation: String?,
)

sealed interface ResultUiState {
    data object Loading : ResultUiState
    data class Error(val message: String) : ResultUiState

    data class Ready(
        val totalScore: Int,
        val accuracyPercent: Int,
        val stars: Int,
        val correctCount: Int,
        val totalQuestions: Int,
        val highestCombo: Int,
        val difficulty: String,
        val category: Category,
        val timeTakenSeconds: Int,
        val currentStreak: Int,
        val review: List<ReviewItem>,
        val loadingNext: Boolean = false,
    ) : ResultUiState
}

sealed interface ResultEvent {
    data class StartStudy(val datasetId: String) : ResultEvent
    data object GoHome : ResultEvent
}

@HiltViewModel
class ResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
    private val datasetRepository: DatasetRepository,
    private val userProfileRepository: UserProfileRepository,
    private val getNextDataset: GetNextDatasetUseCase,
) : ViewModel() {

    private val sessionId: String = checkNotNull(savedStateHandle[Routes.Args.SESSION_ID])

    private val _uiState = MutableStateFlow<ResultUiState>(ResultUiState.Loading)
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    private val events = Channel<ResultEvent>(Channel.BUFFERED)
    val eventFlow = events.receiveAsFlow()

    private var category: Category? = null
    private var loadingNext = false

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val session = sessionRepository.getSession(sessionId)
            if (session == null) {
                _uiState.value = ResultUiState.Error("Results are no longer available.")
                return@launch
            }
            category = session.category

            // Resolve authored question text where possible (synthesised questions
            // aren't persisted, so those fall back to a generic label).
            val authoredById = datasetRepository.getQuestions(session.datasetId).associateBy { it.id }
            val review = session.questionResults.mapIndexed { i, r ->
                val q = authoredById[r.questionId]
                ReviewItem(
                    number = i + 1,
                    isCorrect = r.isCorrect,
                    questionText = q?.text,
                    userAnswer = r.userAnswer.ifBlank { "—" },
                    correctAnswer = q?.correctAnswer,
                    explanation = q?.explanation,
                )
            }
            val profile = userProfileRepository.getProfile()

            _uiState.value = ResultUiState.Ready(
                totalScore = session.totalScore,
                accuracyPercent = (session.accuracy * 100).toInt(),
                stars = StarThresholds.starsFor(session.accuracy),
                correctCount = session.correctCount,
                totalQuestions = session.questionCount,
                highestCombo = session.highestCombo,
                difficulty = session.difficultyLevel,
                category = session.category,
                timeTakenSeconds = session.timeTakenSeconds,
                currentStreak = profile.currentStreak,
                review = review,
            )
        }
    }

    fun onNextRound() {
        val cat = category ?: return
        if (loadingNext) return
        loadingNext = true
        (_uiState.value as? ResultUiState.Ready)?.let { _uiState.value = it.copy(loadingNext = true) }
        viewModelScope.launch {
            val dataset = getNextDataset(cat)
            loadingNext = false
            if (dataset != null) {
                events.send(ResultEvent.StartStudy(dataset.id))
            } else {
                events.send(ResultEvent.GoHome)
            }
        }
    }

    fun onGoHome() {
        viewModelScope.launch { events.send(ResultEvent.GoHome) }
    }
}
