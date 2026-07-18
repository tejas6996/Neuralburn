package com.neuralburn.domain.model

/** Per-question record captured during a round. */
data class QuestionResult(
    val questionId: String,
    val userAnswer: String,
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val pointsAwarded: Int = 0,
    val comboAfter: Int = 1,
)

/**
 * The persisted outcome of one completed round.
 */
data class UserSession(
    val id: String,
    val datasetId: String,
    val category: Category,
    val timestamp: Long,
    val totalScore: Int,
    val accuracy: Float,
    val timeTakenSeconds: Int,
    val highestCombo: Int,
    val difficultyLevel: String,
    val questionResults: List<QuestionResult>,
) {
    val correctCount: Int get() = questionResults.count { it.isCorrect }
    val questionCount: Int get() = questionResults.size

    /** 1–3 stars based on accuracy (mirrors ResultScreen). */
    val stars: Int
        get() = when {
            accuracy >= 0.9f -> 3
            accuracy >= 0.6f -> 2
            else -> 1
        }
}
