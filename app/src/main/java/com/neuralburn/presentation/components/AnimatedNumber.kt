package com.neuralburn.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/**
 * Slot-machine number: each digit slides vertically when it changes, so a score
 * "rolls up" digit-by-digit. [value] is typically driven by an animated counter
 * in the ViewModel/Screen.
 */
@Composable
fun RollingNumber(
    value: Int,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    prefix: String = "",
    suffix: String = "",
) {
    val digits = value.coerceAtLeast(0).toString()
    Row(modifier = modifier) {
        if (prefix.isNotEmpty()) Text(prefix, style = textStyle, color = color)
        digits.forEach { ch ->
            AnimatedContent(
                targetState = ch,
                transitionSpec = {
                    slideInVertically { it } togetherWith slideOutVertically { -it }
                },
                label = "digit",
            ) { c ->
                Text(text = c.toString(), style = textStyle, color = color)
            }
        }
        if (suffix.isNotEmpty()) Text(suffix, style = textStyle, color = color)
    }
}

/** Convenience animation spec used by callers driving [RollingNumber]. */
fun scoreRollSpec() = tween<Int>(durationMillis = 900)
