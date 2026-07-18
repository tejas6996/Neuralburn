package com.neuralburn.domain.model

/** Input to the scoring calculator for a single answered question. */
data class ScoreInput(
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val timeLimitMs: Long,
    val previousCombo: Int,
    val difficulty: Difficulty,
)

/** Result of scoring one question. */
data class ScoreResult(
    val pointsAwarded: Int,
    val basePoints: Int,
    val speedBonus: Int,
    val difficultyBonus: Int,
    val multiplier: Float,
    val newCombo: Int,
) {
    companion object {
        val ZERO = ScoreResult(0, 0, 0, 0, 1f, 1)
    }
}

/** Outcome of a DDA recalculation. */
data class DifficultyDecision(
    val previous: Difficulty,
    val next: Difficulty,
    val windowAccuracy: Float,
    val averageResponseRatio: Float,
    val reason: String,
) {
    val changed: Boolean get() = previous != next
}
