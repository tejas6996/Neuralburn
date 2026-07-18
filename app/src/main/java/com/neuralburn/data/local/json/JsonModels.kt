package com.neuralburn.data.local.json

/**
 * Plain data carriers for the complex types embedded as JSON columns. Kept in the
 * data layer so the domain models stay framework-free. Serialization is handled
 * manually with android's built-in org.json in [com.neuralburn.data.local.Converters].
 */

data class DatasetItemJson(
    val id: String,
    val content: String,
    val type: String,
)

data class QuestionResultJson(
    val questionId: String,
    val userAnswer: String,
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val pointsAwarded: Int = 0,
    val comboAfter: Int = 1,
)
