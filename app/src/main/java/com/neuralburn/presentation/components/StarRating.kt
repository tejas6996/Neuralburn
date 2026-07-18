package com.neuralburn.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neuralburn.core.ui.theme.NbColors
import com.neuralburn.core.ui.theme.NbTheme
import kotlinx.coroutines.delay

/**
 * 1–3 star rating with a staggered "pop + spin" reveal of the earned stars.
 */
@Composable
fun StarRating(
    earned: Int,
    modifier: Modifier = Modifier,
    starSize: Dp = 44.dp,
    animate: Boolean = true,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier,
    ) {
        repeat(3) { index ->
            val filled = index < earned
            val scale = remember { Animatable(if (animate && filled) 0f else 1f) }
            val spin = remember { Animatable(if (animate && filled) -90f else 0f) }
            LaunchedEffect(earned) {
                if (animate && filled) {
                    delay(index * 160L)
                    scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
                }
            }
            LaunchedEffect(earned) {
                if (animate && filled) {
                    delay(index * 160L)
                    spin.animateTo(0f, spring(dampingRatio = Spring.DampingRatioLowBouncy))
                }
            }
            if (filled) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = "Star ${index + 1}",
                    tint = NbColors.AcidYellow,
                    modifier = Modifier
                        .size(starSize)
                        .scale(scale.value)
                        .graphicsLayer { rotationZ = spin.value },
                )
            } else {
                Icon(
                    Icons.Outlined.StarOutline,
                    contentDescription = null,
                    tint = NbTheme.colors.textMuted,
                    modifier = Modifier.size(starSize),
                )
            }
        }
    }
}
