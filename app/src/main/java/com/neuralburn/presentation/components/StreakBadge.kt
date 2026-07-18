package com.neuralburn.presentation.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.neuralburn.core.ui.theme.NbColors
import com.neuralburn.core.ui.theme.NbTheme

/**
 * Streak counter that bounces + glows when the count increments. Shows shield
 * count when the player holds any.
 */
@Composable
fun StreakBadge(
    streak: Int,
    shields: Int,
    modifier: Modifier = Modifier,
) {
    val bounce by animateFloatAsState(
        targetValue = streak.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "streakBounce",
    )
    // Map the spring's overshoot to a subtle scale pop.
    val pop = 1f + ((bounce - streak).coerceIn(-1f, 1f)) * 0.06f
    val flame = NbColors.Warning

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .scale(pop)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Streak", tint = flame)
        Text(
            text = streak.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (shields > 0) {
            Icon(
                Icons.Filled.Shield,
                contentDescription = "Streak shields",
                tint = NbTheme.colors.accent,
                modifier = Modifier.padding(start = 4.dp),
            )
            Text(
                text = shields.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = NbTheme.colors.textSecondary,
            )
        }
    }
}

/** Small inline pill for "best streak", milestones, etc. */
@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}
