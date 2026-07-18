package com.neuralburn.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.neuralburn.core.ui.theme.NbTheme

/**
 * Draining timer bar. [fraction] is remaining time in 0f..1f. Colour transitions
 * green → yellow → red as time runs out (red in the final ~13%, ≈ last 10s of a
 * 75s study phase / last few seconds of a 20s question).
 */
@Composable
fun TimerBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
) {
    val clamped = fraction.coerceIn(0f, 1f)
    val target = timerColor(clamped)
    val color by animateColorAsState(target, label = "timerColor")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(clamped)
                .clip(RoundedCornerShape(50))
                .background(color),
        )
    }
}

/** green → yellow (at 0.5) → red (toward 0). */
@Composable
fun timerColor(fraction: Float): Color {
    val green = NbTheme.colors.timerGreen
    val yellow = NbTheme.colors.timerYellow
    val red = NbTheme.colors.timerRed
    return when {
        fraction >= 0.5f -> lerp(yellow, green, (fraction - 0.5f) / 0.5f)
        else -> lerp(red, yellow, fraction / 0.5f)
    }
}

/**
 * Round progress bar that fills "with tension": the supplied [progress] should
 * already be eased (slow start, fast finish). See [tensionEased].
 */
@Composable
fun RoundProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
) {
    val accent = NbTheme.colors.accent
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .clip(RoundedCornerShape(50))
                .background(accent),
        )
    }
}

/** Ease-in cubic: slow start, fast finish. */
fun tensionEased(linear: Float): Float {
    val x = linear.coerceIn(0f, 1f)
    return x * x * x
}
