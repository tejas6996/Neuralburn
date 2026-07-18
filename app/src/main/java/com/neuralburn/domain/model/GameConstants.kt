package com.neuralburn.domain.model

/**
 * Central tunables for the game loop. Phase 2 can source these from Firebase
 * Remote Config for A/B testing difficulty curves without an app update.
 */
object GameConstants {
    // Study phase
    const val STUDY_DURATION_SECONDS = 75
    const val STUDY_COUNTDOWN_SECONDS = 3

    // Quiz phase
    const val QUESTIONS_PER_ROUND = 8
    const val TIME_PER_QUESTION_SECONDS = 20

    // Scoring
    const val BASE_POINTS = 100
    const val MAX_SPEED_BONUS = 50
    const val SPEED_BONUS_WINDOW_SECONDS = 5

    // Combo multiplier ladder (index = consecutive-correct tier, capped at last).
    val COMBO_LADDER = listOf(1.0f, 1.5f, 2.0f, 3.0f)
    const val MAX_COMBO_MULTIPLIER = 3.0f

    // Dynamic Difficulty Adaptation
    const val DDA_WINDOW = 3                 // recalc cadence (every N questions)
    const val DDA_PROMOTE_ACCURACY = 0.85f   // accuracy at/above → harder
    const val DDA_DEMOTE_ACCURACY = 0.45f    // accuracy at/below → easier
    const val DDA_FAST_RESPONSE_RATIO = 0.5f // answered within 50% of the clock = "fast"

    // Difficulty unlock
    const val UNLOCK_SESSIONS_REQUIRED = 3   // sustained sessions to unlock next tier
    const val UNLOCK_MIN_ACCURACY = 0.8f

    // Streak system
    const val SHIELD_EARN_INTERVAL_DAYS = 7
    const val MAX_SHIELDS = 3

    // Rotation
    const val ROTATION_HISTORY_SIZE = 5      // remember last N datasets per category
}

/** Star thresholds shared by domain + UI. */
object StarThresholds {
    const val THREE_STAR_ACCURACY = 0.9f
    const val TWO_STAR_ACCURACY = 0.6f

    fun starsFor(accuracy: Float): Int = when {
        accuracy >= THREE_STAR_ACCURACY -> 3
        accuracy >= TWO_STAR_ACCURACY -> 2
        else -> 1
    }
}
