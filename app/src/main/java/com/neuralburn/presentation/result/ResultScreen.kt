package com.neuralburn.presentation.result

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neuralburn.core.ui.theme.NbColors
import com.neuralburn.core.ui.theme.NbTheme
import com.neuralburn.presentation.components.GlowButton
import com.neuralburn.presentation.components.LoadingState
import com.neuralburn.presentation.components.MessageState
import com.neuralburn.presentation.components.NbBackground
import com.neuralburn.presentation.components.Pill
import com.neuralburn.presentation.components.RollingNumber
import com.neuralburn.presentation.components.StarRating
import com.neuralburn.presentation.components.StatTile

@Composable
fun ResultScreen(
    onStartStudy: (String) -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResultViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is ResultEvent.StartStudy -> onStartStudy(event.datasetId)
                ResultEvent.GoHome -> onGoHome()
            }
        }
    }

    NbBackground {
        when (val s = state) {
            is ResultUiState.Loading -> LoadingState()
            is ResultUiState.Error -> MessageState(s.message)
            is ResultUiState.Ready -> ResultContent(
                state = s,
                onNextRound = viewModel::onNextRound,
                onGoHome = viewModel::onGoHome,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun ResultContent(
    state: ResultUiState.Ready,
    onNextRound: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Animated score roll-up (0 → total) feeding the slot-machine digits.
    var scoreTarget by remember { mutableIntStateOf(0) }
    LaunchedEffect(state.totalScore) { scoreTarget = state.totalScore }
    val animatedScore by animateIntAsState(
        targetValue = scoreTarget,
        animationSpec = tween(durationMillis = 1000),
        label = "scoreRollUp",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                "ROUND COMPLETE",
                style = MaterialTheme.typography.labelLarge,
                color = NbTheme.colors.textSecondary,
            )
            Spacer(Modifier.height(16.dp))
            StarRating(earned = state.stars)
            Spacer(Modifier.height(20.dp))

            RollingNumber(
                value = animatedScore,
                textStyle = MaterialTheme.typography.displayLarge,
                color = NbTheme.colors.accent,
            )
            Text("points", style = MaterialTheme.typography.bodyMedium, color = NbTheme.colors.textMuted)

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(text = state.difficulty, color = NbTheme.colors.accent)
                Pill(text = "${state.accuracyPercent}% accuracy", color = NbColors.AcidYellow)
            }

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(label = "Correct", value = "${state.correctCount}/${state.totalQuestions}", modifier = Modifier.weight(1f))
                StatTile(label = "Best combo", value = "${state.highestCombo}x", modifier = Modifier.weight(1f))
                StatTile(label = "Streak", value = state.currentStreak.toString(), modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Answer review",
                style = MaterialTheme.typography.titleMedium,
                color = NbTheme.colors.textSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            )
            state.review.forEach { ReviewRow(it) }
            Spacer(Modifier.height(12.dp))
        }

        GlowButton(
            text = if (state.loadingNext) "Loading…" else "Next round",
            onClick = onNextRound,
            enabled = !state.loadingNext,
        )
        TextButton(
            onClick = onGoHome,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Back to home", color = NbTheme.colors.textSecondary)
        }
    }
}

@Composable
private fun ReviewRow(item: ReviewItem) {
    val accent = if (item.isCorrect) NbTheme.colors.correct else NbTheme.colors.wrong
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(14.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "Q${item.number}",
                style = MaterialTheme.typography.labelLarge,
                color = NbTheme.colors.textMuted,
            )
            Text(
                if (item.isCorrect) "Correct" else "Missed",
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Bold,
            )
        }
        item.questionText?.let {
            Spacer(Modifier.height(4.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Your answer: ${item.userAnswer}",
            style = MaterialTheme.typography.bodySmall,
            color = NbTheme.colors.textSecondary,
        )
        if (!item.isCorrect && item.correctAnswer != null) {
            Text(
                "Correct: ${item.correctAnswer}",
                style = MaterialTheme.typography.bodySmall,
                color = NbTheme.colors.correct,
            )
        }
        if (!item.isCorrect && item.explanation != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                item.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = NbTheme.colors.textMuted,
                textAlign = TextAlign.Start,
            )
        }
    }
}
