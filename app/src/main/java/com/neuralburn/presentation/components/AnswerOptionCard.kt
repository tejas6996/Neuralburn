package com.neuralburn.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.neuralburn.core.ui.theme.NbTheme

/** Visual state of an answer option after the user has answered. */
enum class AnswerState { IDLE, SELECTED, CORRECT, WRONG, REVEAL_CORRECT }

/**
 * Full-width answer card that flashes green/red on resolution and gently scales
 * on press. The correct option is revealed (green) even if the user picked a
 * wrong one.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnswerOptionCard(
    text: String,
    state: AnswerState,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val correct = NbTheme.colors.correct
    val wrong = NbTheme.colors.wrong
    val accent = NbTheme.colors.accent

    val container by animateColorAsState(
        when (state) {
            AnswerState.CORRECT, AnswerState.REVEAL_CORRECT -> correct.copy(alpha = 0.18f)
            AnswerState.WRONG -> wrong.copy(alpha = 0.18f)
            AnswerState.SELECTED -> accent.copy(alpha = 0.14f)
            AnswerState.IDLE -> MaterialTheme.colorScheme.surface
        },
        label = "answerContainer",
    )
    val borderColor by animateColorAsState(
        when (state) {
            AnswerState.CORRECT, AnswerState.REVEAL_CORRECT -> correct
            AnswerState.WRONG -> wrong
            AnswerState.SELECTED -> accent
            AnswerState.IDLE -> MaterialTheme.colorScheme.outline
        },
        label = "answerBorder",
    )
    val scale by animateFloatAsState(
        if (state == AnswerState.CORRECT) 1.02f else 1f,
        label = "answerScale",
    )

    Card(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.5.dp, borderColor),
        interactionSource = remember { MutableInteractionSource() },
        modifier = modifier
            .fillMaxWidth()
            .scale(scale),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            when (state) {
                AnswerState.CORRECT, AnswerState.REVEAL_CORRECT ->
                    Icon(Icons.Filled.Check, contentDescription = "Correct", tint = correct, modifier = Modifier.size(22.dp))
                AnswerState.WRONG ->
                    Icon(Icons.Filled.Close, contentDescription = "Wrong", tint = wrong, modifier = Modifier.size(22.dp))
                else -> Box(Modifier.size(22.dp))
            }
        }
    }
}
