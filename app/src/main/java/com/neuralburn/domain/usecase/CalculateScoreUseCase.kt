package com.neuralburn.domain.usecase

import com.neuralburn.domain.model.GameConstants
import com.neuralburn.domain.model.ScoreInput
import com.neuralburn.domain.model.ScoreResult
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Pure scoring for a single answered question.
 *
 * points = (base + speedBonus + difficultyBonus) × comboMultiplier
 *
 *  - base          : [GameConstants.BASE_POINTS] (100)
 *  - speedBonus    : up to +50, scaling linearly down to 0 across the first
 *                    [GameConstants.SPEED_BONUS_WINDOW_SECONDS] seconds
 *  - difficultyBonus: +10 per tier above Warm-Up (rewards harder questions)
 *  - combo         : consecutive-correct count drives the multiplier ladder
 *                    1x → 1.5x → 2x → 3x (capped). A wrong answer scores 0 and
 *                    resets the combo to 0.
 */
class CalculateScoreUseCase @Inject constructor() {

    operator fun invoke(input: ScoreInput): ScoreResult {
        if (!input.isCorrect) {
            // Combo break: no points, combo resets.
            return ScoreResult.ZERO
        }

        val newCombo = input.previousCombo + 1
        val multiplier = comboMultiplier(newCombo)

        val base = GameConstants.BASE_POINTS
        val speedBonus = speedBonus(input.responseTimeMs, input.timeLimitMs)
        val difficultyBonus = input.difficulty.order * 10

        val raw = (base + speedBonus + difficultyBonus) * multiplier
        return ScoreResult(
            pointsAwarded = raw.roundToInt(),
            basePoints = base,
            speedBonus = speedBonus,
            difficultyBonus = difficultyBonus,
            multiplier = multiplier,
            newCombo = newCombo,
        )
    }

    /** Maps a consecutive-correct count to its multiplier on the combo ladder. */
    fun comboMultiplier(combo: Int): Float {
        if (combo <= 0) return 1f
        val index = (combo - 1).coerceAtMost(GameConstants.COMBO_LADDER.lastIndex)
        return GameConstants.COMBO_LADDER[index]
    }

    private fun speedBonus(responseTimeMs: Long, timeLimitMs: Long): Int {
        val windowMs = GameConstants.SPEED_BONUS_WINDOW_SECONDS * 1000L
        if (responseTimeMs >= windowMs) return 0
        val fraction = 1f - (responseTimeMs.toFloat() / windowMs)
        return (GameConstants.MAX_SPEED_BONUS * fraction).roundToInt().coerceIn(0, GameConstants.MAX_SPEED_BONUS)
    }
}
