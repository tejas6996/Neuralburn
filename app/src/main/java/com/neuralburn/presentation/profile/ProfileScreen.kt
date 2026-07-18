package com.neuralburn.presentation.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neuralburn.core.ui.theme.AppTheme
import com.neuralburn.core.ui.theme.NbTheme
import com.neuralburn.presentation.components.LoadingState
import com.neuralburn.presentation.components.NbBackground
import com.neuralburn.presentation.components.Pill
import com.neuralburn.presentation.components.SectionHeader
import com.neuralburn.presentation.components.StatTile

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NbBackground {
        when (val s = state) {
            is ProfileUiState.Loading -> LoadingState()
            is ProfileUiState.Ready -> ProfileContent(s, viewModel::onSelectTheme, modifier)
        }
    }
}

@Composable
private fun ProfileContent(
    state: ProfileUiState.Ready,
    onSelectTheme: (AppTheme) -> Unit,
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
            "Profile",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            StatTile("Streak", state.currentStreak.toString(), Modifier.weight(1f))
            StatTile("Best", state.longestStreak.toString(), Modifier.weight(1f))
            StatTile("Rounds", state.totalSessions.toString(), Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        SectionHeader("Themes")
        Text(
            "Unlock cosmetic themes by extending your streak.",
            style = MaterialTheme.typography.bodySmall,
            color = NbTheme.colors.textMuted,
        )
        Spacer(Modifier.height(12.dp))
        state.themes.forEach { option ->
            ThemeRow(option = option, onSelect = { onSelectTheme(option.theme) })
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(24.dp))
        SectionHeader("About")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("NeuralBurn v1.0.0", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text("Train your brain. Break your streak.", style = MaterialTheme.typography.bodySmall, color = NbTheme.colors.textSecondary)
            Text(
                "Fully offline. Cloud sync, accounts and daily challenges arrive in Phase 2.",
                style = MaterialTheme.typography.bodySmall,
                color = NbTheme.colors.textMuted,
            )
        }
    }
}

@Composable
private fun ThemeRow(
    option: ThemeOption,
    onSelect: () -> Unit,
) {
    val accent = NbTheme.colors.accent
    val border = if (option.active) BorderStroke(2.dp, accent) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .border(border, RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .clickable(enabled = option.unlocked, onClick = onSelect)
            .padding(16.dp),
    ) {
        Column {
            Text(
                option.theme.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = if (option.unlocked) MaterialTheme.colorScheme.onSurface else NbTheme.colors.textMuted,
            )
            val sub = when {
                option.active -> "Active"
                option.unlocked -> "Tap to apply"
                else -> "Unlocks at ${option.theme.unlockStreak}-day streak"
            }
            Text(sub, style = MaterialTheme.typography.bodySmall, color = NbTheme.colors.textMuted)
        }
        if (!option.unlocked) {
            Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = NbTheme.colors.textMuted)
        } else if (option.active) {
            Pill(text = "ON", color = accent)
        }
    }
}
