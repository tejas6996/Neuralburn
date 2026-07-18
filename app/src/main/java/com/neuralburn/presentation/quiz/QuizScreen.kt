package com.neuralburn.presentation.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neuralburn.core.ui.theme.NbColors
import com.neuralburn.core.ui.theme.NbTheme
import com.neuralburn.core.util.HapticEvent
import com.neuralburn.core.util.rememberHaptics
import com.neuralburn.domain.model.QuestionType
import com.neuralburn.presentation.components.AnswerOptionCard
import com.neuralburn.presentation.components.AnswerState
import com.neuralburn.presentation.components.ComboBadge
import com.neuralburn.presentation.components.GlowButton
import com.neuralburn.presentation.components.LoadingState
import com.neuralburn.presentation.components.MessageState
import com.neuralburn.presentation.components.NbBackground
import com.neuralburn.presentation.components.Pill
import com.neuralburn.presentation.components.PulseRing
import com.neuralburn.presentation.components.RoundProgressBar
import com.neuralburn.presentation.components.TimerBar
import com.neuralburn.presentation.components.shake

@Composable
fun QuizScreen(
    onShowResult: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuizViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberHaptics()

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is QuizEvent.ShowResult -> onShowResult(event.sessionId)
            }
        }
    }

    NbBackground {
        when (val s = state) {
            is QuizUiState.Loading -> LoadingState()
            is QuizUiState.Error -> MessageState(s.message)
            is QuizUiState.Active -> {
                LaunchedEffect(s.resolutionTick) {
                    if (s.resolutionTick > 0 && s.lastAnswerCorrect != null) {
                        haptics.perform(if (s.lastAnswerCorrect) HapticEvent.CORRECT else HapticEvent.WRONG)
                    }
                }
                QuizContent(
                    state = s,
                    onOptionSelected = viewModel::onOptionSelected,
                    onSubmitSequence = viewModel::onSubmitSequence,
                    onNext = viewModel::onNext,
                    modifier = modifier,
                )
            }
        }
    }
}

@Composable
private fun QuizContent(
    state: QuizUiState.Active,
    onOptionSelected: (String) -> Unit,
    onSubmitSequence: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val revealing = state.phase == QuizPhase.REVEALING
    val wrongShakeKey = if (revealing && state.lastAnswerCorrect == false) state.resolutionTick else 0

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
        ) {
            // ---- HUD ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        "Question ${state.questionNumber}/${state.totalQuestions}",
                        style = MaterialTheme.typography.labelLarge,
                        color = NbTheme.colors.textSecondary,
                    )
                    Text(
                        state.totalScore.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                    )
                }
                ComboBadge(multiplier = state.comboMultiplier)
            }

            Spacer(Modifier.height(12.dp))
            RoundProgressBar(progress = state.roundProgress)
            Spacer(Modifier.height(8.dp))
            TimerBar(fraction = state.timeFraction)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(text = state.difficulty.displayName, color = NbTheme.colors.accent)
                if (state.question.isTrick) Pill(text = "TRICK", color = NbColors.Magenta)
                Text("${state.secondsLeft}s", style = MaterialTheme.typography.labelLarge, color = NbTheme.colors.textMuted)
            }

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .shake(wrongShakeKey),
            ) {
                Text(
                    state.question.text,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(20.dp))

                if (state.question.type == QuestionType.SEQUENCE) {
                    SequenceAnswers(state, onOptionSelected, onSubmitSequence)
                } else {
                    OptionAnswers(state, onOptionSelected)
                }

                if (revealing) {
                    Spacer(Modifier.height(16.dp))
                    ExplanationPanel(state)
                }
            }

            if (revealing) {
                GlowButton(
                    text = if (state.isLastQuestion) "See results" else "Next",
                    onClick = onNext,
                    pulsing = true,
                )
            }
        }

        // Correct-answer pulse ring overlay.
        if (revealing && state.lastAnswerCorrect == true) {
            PulseRing(
                color = NbTheme.colors.correct,
                trigger = state.resolutionTick,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun OptionAnswers(
    state: QuizUiState.Active,
    onOptionSelected: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.question.options.forEach { option ->
            AnswerOptionCard(
                text = option,
                state = answerStateFor(state, option),
                enabled = state.phase == QuizPhase.ANSWERING,
                onClick = { onOptionSelected(option) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SequenceAnswers(
    state: QuizUiState.Active,
    onOptionSelected: (String) -> Unit,
    onSubmitSequence: () -> Unit,
) {
    Text(
        "Tap in order — lowest to highest:",
        style = MaterialTheme.typography.bodyMedium,
        color = NbTheme.colors.textMuted,
    )
    Spacer(Modifier.height(12.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        state.question.options.forEach { option ->
            val pickOrder = state.sequenceSelection.indexOf(option).takeIf { it >= 0 }
            val label = if (pickOrder != null) "${pickOrder + 1}. $option" else option
            AnswerOptionCard(
                text = label,
                state = if (pickOrder != null) AnswerState.SELECTED else AnswerState.IDLE,
                enabled = state.phase == QuizPhase.ANSWERING,
                onClick = { onOptionSelected(option) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (state.phase == QuizPhase.ANSWERING) {
        Spacer(Modifier.height(14.dp))
        GlowButton(
            text = "Submit order",
            onClick = onSubmitSequence,
            enabled = state.sequenceSelection.size == state.question.options.size,
            pulsing = state.sequenceSelection.size == state.question.options.size,
        )
    }
}

@Composable
private fun ExplanationPanel(state: QuizUiState.Active) {
    val correct = state.lastAnswerCorrect == true
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
            .padding(18.dp),
    ) {
        AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        if (correct) "Correct" else "Not quite",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (correct) NbTheme.colors.correct else NbTheme.colors.wrong,
                    )
                    state.lastPoints?.takeIf { it > 0 }?.let {
                        Text("+$it", style = MaterialTheme.typography.titleMedium, color = NbColors.AcidYellow)
                    }
                }
                if (state.question.type == QuestionType.SEQUENCE) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Correct order: ${state.correctAnswer}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    state.question.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NbTheme.colors.textSecondary,
                )
            }
        }
    }
}

/** Maps a question option to its visual state given the current phase. */
private fun answerStateFor(state: QuizUiState.Active, option: String): AnswerState {
    if (state.phase == QuizPhase.ANSWERING) return AnswerState.IDLE
    return when {
        option.equals(state.correctAnswer, ignoreCase = true) -> AnswerState.CORRECT
        option == state.selectedAnswer -> AnswerState.WRONG
        else -> AnswerState.IDLE
    }
}
