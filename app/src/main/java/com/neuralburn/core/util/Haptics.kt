package com.neuralburn.core.util

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/** Semantic haptic events used across the quiz loop. */
enum class HapticEvent { CORRECT, WRONG, COMBO, TICK, TAP }

/**
 * Thin wrapper over [View.performHapticFeedback] (works back to API 26 without
 * the VIBRATE permission). [HapticFeedbackConstants] gained richer effects over
 * time, so we degrade gracefully on older APIs.
 */
class Haptics(private val view: View) {
    fun perform(event: HapticEvent) {
        val constant = when (event) {
            HapticEvent.CORRECT -> HapticFeedbackConstants.CONFIRM
            HapticEvent.WRONG -> HapticFeedbackConstants.REJECT
            HapticEvent.COMBO -> HapticFeedbackConstants.LONG_PRESS
            HapticEvent.TICK -> HapticFeedbackConstants.CLOCK_TICK
            HapticEvent.TAP -> HapticFeedbackConstants.VIRTUAL_KEY
        }
        runCatching {
            view.performHapticFeedback(
                constant,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING,
            )
        }
    }
}

@Composable
fun rememberHaptics(): Haptics {
    val view = LocalView.current
    return remember(view) { Haptics(view) }
}
