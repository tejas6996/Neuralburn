package com.neuralburn.domain.usecase

import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.DifficultyDecision
import com.neuralburn.domain.model.GameConstants
import com.neuralburn.domain.model.QuestionResult
import javax.inject.Inject

/**
 * Dynamic Difficulty Adaptation.
 *
 * Called after every [GameConstants.DDA_WINDOW] questions (the ViewModel feeds
 * the results from the most recent window). The next questions are nudged up or
 * down a tier to keep the player in flow:
 *
 *  - High accuracy (≥ promote threshold)            → harder
 *  - High accuracy AND fast responses               → harder (confidently)
 *  - Mostly-right AND fast                          → harder
 *  - Low accuracy (≤ demote threshold)              → easier
 *  - otherwise                                      → hold
 *
 * "Fast" = average response used ≤ half the per-question clock.
 */
class AdaptDifficultyUseCase @Inject constructor() {

    operator fun invoke(
        current: Difficulty,
        window: List<QuestionResult>,
        timeLimitMs: Long,
    ): DifficultyDecision {
        if (window.isEmpty()) {
            return DifficultyDecision(current, current, 0f, 1f, "No data in window")
        }

        val accuracy = window.count { it.isCorrect }.toFloat() / window.size
        val avgRatio = window
            .map { (it.responseTimeMs.toFloat() / timeLimitMs).coerceIn(0f, 1f) }
            .average()
            .toFloat()

        val fast = avgRatio <= GameConstants.DDA_FAST_RESPONSE_RATIO

        val next = when {
            accuracy >= GameConstants.DDA_PROMOTE_ACCURACY -> current.harder()
            accuracy <= GameConstants.DDA_DEMOTE_ACCURACY -> current.easier()
            accuracy >= 0.66f && fast -> current.harder()
            else -> current
        }

        val reason = buildReason(current, next, accuracy, fast)
        return DifficultyDecision(current, next, accuracy, avgRatio, reason)
    }

    private fun buildReason(current: Difficulty, next: Difficulty, accuracy: Float, fast: Boolean): String {
        val pct = (accuracy * 100).toInt()
        return when {
            next.order > current.order && fast -> "Sharp & fast ($pct%) — ramping up"
            next.order > current.order -> "Strong accuracy ($pct%) — ramping up"
            next.order < current.order -> "Struggling ($pct%) — easing off"
            else -> "Holding at ${current.displayName} ($pct%)"
        }
    }
}
