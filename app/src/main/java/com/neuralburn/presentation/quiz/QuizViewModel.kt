package com.neuralburn.presentation.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neuralburn.core.util.Clock
import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.GameConstants
import com.neuralburn.domain.model.Question
import com.neuralburn.domain.model.QuestionResult
import com.neuralburn.domain.model.QuestionType
import com.neuralburn.domain.usecase.AdaptDifficultyUseCase
import com.neuralburn.domain.usecase.CalculateScoreUseCase
import com.neuralburn.domain.usecase.CompleteRoundUseCase
import com.neuralburn.domain.usecase.GenerateRoundUseCase
import com.neuralburn.domain.usecase.RoundInput
import com.neuralburn.domain.usecase.SubmitAnswerUseCase
import com.neuralburn.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class QuizPhase { ANSWERING, REVEALING }

sealed interface QuizUiState {
    data object Loading : QuizUiState
    data class Error(val message: String) : QuizUiState

    data class Active(
        val question: Question,
        val questionNumber: Int,        // 1-based
        val totalQuestions: Int,
        val phase: QuizPhase,
        val secondsLeft: Int,
        val timeLimit: Int,
        val totalScore: Int,
        val combo: Int,
        val comboMultiplier: Float,
        val difficulty: Difficulty,
        val selectedAnswer: String?,
        val correctAnswer: String?,     // populated during REVEALING
        val lastAnswerCorrect: Boolean?,
        val lastPoints: Int?,
        val sequenceSelection: List<String>,
        val resolutionTick: Int,        // increments each reveal — drives haptics/pulse/shake
    ) : QuizUiState {
        val isLastQuestion: Boolean get() = questionNumber >= totalQuestions
        val roundProgress: Float get() = (questionNumber - 1).toFloat() / totalQuestions
        val timeFraction: Float get() = if (timeLimit == 0) 0f else secondsLeft.toFloat() / timeLimit
    }
}

sealed interface QuizEvent {
    data class ShowResult(val sessionId: String) : QuizEvent
}

@HiltViewModel
class QuizViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val datasetRepository: com.neuralburn.domain.repository.DatasetRepository,
    private val generateRound: GenerateRoundUseCase,
    private val submitAnswer: SubmitAnswerUseCase,
    private val calculateScore: CalculateScoreUseCase,
    private val adaptDifficulty: AdaptDifficultyUseCase,
    private val completeRound: CompleteRoundUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val datasetId: String = checkNotNull(savedStateHandle[Routes.Args.DATASET_ID])
    private val startDifficulty: Difficulty =
        Difficulty.fromName(savedStateHandle[Routes.Args.DIFFICULTY])

    private val timeLimitMs = GameConstants.TIME_PER_QUESTION_SECONDS * 1000L

    private val _uiState = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private val events = Channel<QuizEvent>(Channel.BUFFERED)
    val eventFlow = events.receiveAsFlow()

    private lateinit var questions: List<Question>
    private lateinit var category: Category
    private var index = 0
    private val results = mutableListOf<QuestionResult>()
    private var combo = 0
    private var totalScore = 0
    private var currentDifficulty = startDifficulty
    private var resolutionTick = 0

    private var questionStartMillis = 0L
    private var roundStartMillis = 0L
    private var timerJob: Job? = null
    private var advanceJob: Job? = null
    private var resolving = false

    init {
        viewModelScope.launch {
            val dataset = datasetRepository.getDatasetById(datasetId)
            if (dataset == null) {
                _uiState.value = QuizUiState.Error("This round could not be loaded.")
                return@launch
            }
            category = dataset.category
            questions = generateRound(datasetId, startDifficulty)
            if (questions.isEmpty()) {
                _uiState.value = QuizUiState.Error("No questions available for this set.")
                return@launch
            }
            roundStartMillis = clock.nowMillis()
            startQuestion(0)
        }
    }

    private fun startQuestion(at: Int) {
        index = at
        resolving = false
        questionStartMillis = clock.nowMillis()
        emitActive(
            phase = QuizPhase.ANSWERING,
            secondsLeft = GameConstants.TIME_PER_QUESTION_SECONDS,
            selectedAnswer = null,
            correctAnswer = null,
            lastAnswerCorrect = null,
            lastPoints = null,
            sequenceSelection = emptyList(),
        )
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = GameConstants.TIME_PER_QUESTION_SECONDS
            while (remaining > 0) {
                delay(1000)
                remaining--
                val s = _uiState.value as? QuizUiState.Active ?: return@launch
                if (s.phase != QuizPhase.ANSWERING) return@launch
                _uiState.value = s.copy(secondsLeft = remaining)
                if (remaining == 0) {
                    resolve(answer = "") // timed out → counts as wrong
                }
            }
        }
    }

    // ---- user input ----

    fun onOptionSelected(option: String) {
        val s = _uiState.value as? QuizUiState.Active ?: return
        if (s.phase != QuizPhase.ANSWERING) return
        if (s.question.type == QuestionType.SEQUENCE) {
            toggleSequencePick(option)
        } else {
            resolve(option)
        }
    }

    private fun toggleSequencePick(option: String) {
        val s = _uiState.value as? QuizUiState.Active ?: return
        val current = s.sequenceSelection
        val updated = if (option in current) current - option else current + option
        _uiState.value = s.copy(sequenceSelection = updated)
    }

    /** Confirm a SEQUENCE answer (other types resolve on tap). */
    fun onSubmitSequence() {
        val s = _uiState.value as? QuizUiState.Active ?: return
        if (s.phase != QuizPhase.ANSWERING) return
        resolve(s.sequenceSelection.joinToString(", "))
    }

    fun onNext() {
        if ((_uiState.value as? QuizUiState.Active)?.phase != QuizPhase.REVEALING) return
        advanceJob?.cancel()
        advance()
    }

    // ---- core resolution ----

    private fun resolve(answer: String) {
        if (resolving) return
        resolving = true
        timerJob?.cancel()

        val s = _uiState.value as? QuizUiState.Active ?: return
        val responseTime = (clock.nowMillis() - questionStartMillis).coerceAtLeast(0)
        val scored = submitAnswer(
            question = s.question.copy(difficulty = currentDifficulty),
            userAnswer = answer,
            responseTimeMs = responseTime,
            timeLimitMs = timeLimitMs,
            previousCombo = combo,
        )

        combo = scored.score.newCombo
        totalScore += scored.score.pointsAwarded
        results.add(scored.questionResult)
        resolutionTick++

        _uiState.value = s.copy(
            phase = QuizPhase.REVEALING,
            selectedAnswer = answer.ifBlank { null },
            correctAnswer = s.question.correctAnswer,
            lastAnswerCorrect = scored.isCorrect,
            lastPoints = scored.score.pointsAwarded,
            totalScore = totalScore,
            combo = combo,
            comboMultiplier = calculateScore.comboMultiplier(combo),
            resolutionTick = resolutionTick,
        )

        maybeAdaptDifficulty()
        scheduleAdvance()
    }

    /** DDA: re-evaluate difficulty after each window of questions. */
    private fun maybeAdaptDifficulty() {
        if (results.size % GameConstants.DDA_WINDOW != 0) return
        if (index >= questions.lastIndex) return
        val window = results.takeLast(GameConstants.DDA_WINDOW)
        val decision = adaptDifficulty(currentDifficulty, window, timeLimitMs)
        currentDifficulty = decision.next
    }

    private fun scheduleAdvance() {
        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(1700)
            advance()
        }
    }

    private fun advance() {
        if (index >= questions.lastIndex) {
            finishRound()
        } else {
            startQuestion(index + 1)
        }
    }

    private fun finishRound() {
        timerJob?.cancel()
        viewModelScope.launch {
            val timeTaken = ((clock.nowMillis() - roundStartMillis) / 1000).toInt()
            val outcome = completeRound(
                RoundInput(
                    datasetId = datasetId,
                    category = category,
                    difficulty = currentDifficulty,
                    results = results.toList(),
                    timeTakenSeconds = timeTaken,
                ),
            )
            events.send(QuizEvent.ShowResult(outcome.sessionId))
        }
    }

    private fun emitActive(
        phase: QuizPhase,
        secondsLeft: Int,
        selectedAnswer: String?,
        correctAnswer: String?,
        lastAnswerCorrect: Boolean?,
        lastPoints: Int?,
        sequenceSelection: List<String>,
    ) {
        _uiState.value = QuizUiState.Active(
            question = questions[index],
            questionNumber = index + 1,
            totalQuestions = questions.size,
            phase = phase,
            secondsLeft = secondsLeft,
            timeLimit = GameConstants.TIME_PER_QUESTION_SECONDS,
            totalScore = totalScore,
            combo = combo,
            comboMultiplier = calculateScore.comboMultiplier(combo),
            difficulty = currentDifficulty,
            selectedAnswer = selectedAnswer,
            correctAnswer = correctAnswer,
            lastAnswerCorrect = lastAnswerCorrect,
            lastPoints = lastPoints,
            sequenceSelection = sequenceSelection,
            resolutionTick = resolutionTick,
        )
    }

    override fun onCleared() {
        timerJob?.cancel()
        advanceJob?.cancel()
        super.onCleared()
    }
}
