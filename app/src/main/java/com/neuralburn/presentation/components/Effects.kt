package com.neuralburn.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Horizontal shake, played once whenever [key] changes to a non-zero value.
 * Used on a wrong answer.
 */
fun Modifier.shake(key: Int): Modifier = composed {
    val translation = remember { Animatable(0f) }
    LaunchedEffect(key) {
        if (key == 0) return@LaunchedEffect
        val keyframes = floatArrayOf(0f, -16f, 14f, -11f, 8f, -5f, 3f, 0f)
        keyframes.forEach { target ->
            translation.animateTo(target, tween(durationMillis = 45, easing = LinearEasing))
        }
    }
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) {
            placeable.placeRelative(IntOffset(translation.value.roundToInt(), 0))
        }
    }
}

/**
 * A soft, breathing neon glow drawn just outside a rounded-rect element. Used on
 * the Home "Start" button and the streak badge.
 */
fun Modifier.glowPulse(
    color: Color,
    cornerRadiusDp: Float = 24f,
    enabled: Boolean = true,
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "glow")
    val pulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse),
        label = "glowAlpha",
    )
    drawBehind {
        if (!enabled) return@drawBehind
        val radius = CornerRadius(cornerRadiusDp.dp.toPx(), cornerRadiusDp.dp.toPx())
        // Two concentric strokes give a cheap "bloom" without a blur shader.
        listOf(6.dp.toPx() to pulse * 0.5f, 2.dp.toPx() to pulse).forEach { (inset, alpha) ->
            drawRoundRect(
                color = color.copy(alpha = alpha),
                topLeft = Offset(-inset, -inset),
                size = Size(size.width + inset * 2, size.height + inset * 2),
                cornerRadius = radius,
                style = Stroke(width = 2.dp.toPx()),
            )
        }
    }
}

/**
 * Expanding ring that fires once per [trigger] change — the "correct answer"
 * confirmation. Rendered as an overlay; size yourself with the [Modifier].
 */
@Composable
fun PulseRing(
    color: Color,
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger == 0) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(520, easing = LinearEasing))
    }
    Canvas(modifier = modifier) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas
        val maxR = size.minDimension * 0.75f
        drawCircle(
            color = color.copy(alpha = (1f - p) * 0.9f),
            radius = maxR * p,
            center = center,
            style = Stroke(width = (1f - p) * 8.dp.toPx() + 1f),
        )
    }
}
