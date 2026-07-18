package com.neuralburn.presentation.home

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import com.neuralburn.core.ui.theme.NbTheme
import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.Difficulty
import com.neuralburn.presentation.components.CategoryChip
import com.neuralburn.presentation.components.GlowButton
import com.neuralburn.presentation.components.LoadingState
import com.neuralburn.presentation.components.MessageState
import com.neuralburn.presentation.components.NbBackground
import com.neuralburn.presentation.components.Pill
import com.neuralburn.presentation.components.StatTile
import com.neuralburn.presentation.components.StreakBadge

@Composable
fun HomeScreen(
    onNavigateToStudy: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is HomeEvent.StartStudy -> onNavigateToStudy(event.datasetId)
            }
        }
    }

    NbBackground {
        when (val s = state) {
            is HomeUiState.Loading -> LoadingState()
            is HomeUiState.Empty -> MessageState("No challenges available. Pull a fresh dataset soon.")
            is HomeUiState.Ready -> HomeContent(
                state = s,
                onSelectCategory = viewModel::onSelectCategory,
                onStart = viewModel::onStart,
                modifier = modifier,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeContent(
    state: HomeUiState.Ready,
    onSelectCategory: (Category) -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 16.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column {
                Text(
                    "NeuralBurn",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Train your brain. Break your streak.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NbTheme.colors.textMuted,
                )
            }
            StreakBadge(streak = state.streak, shields = state.shields)
        }

        Spacer(Modifier.height(28.dp))

        ChallengeCard(
            category = state.selectedCategory,
            difficulty = state.difficultyFor[state.selectedCategory] ?: Difficulty.WARM_UP,
        )

        Spacer(Modifier.height(24.dp))

        Text(
            "Pick your arena",
            style = MaterialTheme.typography.titleMedium,
            color = NbTheme.colors.textSecondary,
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.categories.forEach { category ->
                CategoryChip(
                    category = category,
                    selected = category == state.selectedCategory,
                    onClick = { onSelectCategory(category) },
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            StatTile(label = "Best streak", value = state.longestStreak.toString(), modifier = Modifier.weight(1f))
            StatTile(label = "Rounds played", value = state.totalSessions.toString(), modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.weight(1f))

        state.errorMessage?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = NbTheme.colors.wrong, modifier = Modifier.padding(bottom = 8.dp))
        }

        GlowButton(
            text = if (state.isStarting) "Loading…" else "Start",
            onClick = onStart,
            enabled = !state.isStarting,
            leadingIcon = Icons.Filled.Bolt,
        )
    }
}

@Composable
private fun ChallengeCard(
    category: Category,
    difficulty: Difficulty,
) {
    val accent = NbTheme.colors.accent
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface,
                        NbTheme.colors.surfaceHigh,
                    ),
                ),
                shape = RoundedCornerShape(26.dp),
            )
            .padding(22.dp),
    ) {
        Column {
            Pill(text = "TODAY'S CHALLENGE", color = accent)
            Spacer(Modifier.height(14.dp))
            Text(
                category.displayName,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(text = difficulty.displayName, color = NbTheme.colors.combo)
                Text(
                    "Study 75s · 8 questions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NbTheme.colors.textMuted,
                )
            }
        }
    }
}
