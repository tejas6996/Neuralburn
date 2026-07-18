package com.neuralburn.presentation.progress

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neuralburn.core.ui.theme.NbTheme
import com.neuralburn.domain.model.DashboardStats
import com.neuralburn.presentation.components.LoadingState
import com.neuralburn.presentation.components.NbBackground
import com.neuralburn.presentation.components.SectionHeader
import com.neuralburn.presentation.components.StatTile

@Composable
fun ProgressScreen(
    modifier: Modifier = Modifier,
    viewModel: ProgressViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NbBackground {
        when (val s = state) {
            is ProgressUiState.Loading -> LoadingState()
            is ProgressUiState.Ready -> ProgressContent(s.stats, modifier)
        }
    }
}

@Composable
private fun ProgressContent(
    stats: DashboardStats,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 24.dp),
    ) {
        Text(
            "Progress",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            StatTile("Current streak", stats.currentStreak.toString(), Modifier.weight(1f))
            StatTile("Best streak", stats.longestStreak.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            StatTile("Rounds", stats.totalSessions.toString(), Modifier.weight(1f))
            StatTile("Accuracy", "${stats.overallAccuracyPercent.toInt()}%", Modifier.weight(1f))
            StatTile("Shields", stats.streakShields.toString(), Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        Card {
            SectionHeader("Weekly accuracy")
            WeeklyAccuracyChart(stats.weeklyAccuracy)
        }

        Spacer(Modifier.height(16.dp))
        Card {
            SectionHeader("Category breakdown")
            Spacer(Modifier.height(8.dp))
            if (stats.categoryBreakdown.isEmpty()) {
                Text("Play a few rounds to see your category split.", style = MaterialTheme.typography.bodyMedium, color = NbTheme.colors.textMuted)
            } else {
                CategoryDonut(stats.categoryBreakdown)
            }
        }

        Spacer(Modifier.height(16.dp))
        Card {
            SectionHeader("Activity (last 12 weeks)")
            Spacer(Modifier.height(8.dp))
            ActivityHeatmap(stats.heatmap)
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(22.dp))
            .padding(18.dp),
    ) { content() }
}
