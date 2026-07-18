package com.neuralburn.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.neuralburn.core.ui.theme.NbColors

/**
 * Combo multiplier display (top-right of the quiz). Bounces each time the
 * multiplier ticks up. Hidden at 1x.
 */
@Composable
fun ComboBadge(
    multiplier: Float,
    modifier: Modifier = Modifier,
) {
    val visible = multiplier > 1f
    val pop by animateFloatAsState(
        targetValue = multiplier,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "comboPop",
    )
    val scale = 1f + ((pop - multiplier).coerceIn(-1f, 1f)) * 0.12f

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Text(
            text = "${formatMultiplier(multiplier)}x",
            style = MaterialTheme.typography.titleLarge,
            color = NbColors.Base,
            modifier = Modifier
                .scale(scale)
                .background(NbColors.AcidYellow, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

private fun formatMultiplier(m: Float): String =
    if (m % 1f == 0f) m.toInt().toString() else m.toString().trimEnd('0').trimEnd('.')
