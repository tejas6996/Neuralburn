package com.neuralburn.domain.model

/**
 * A quiz question generated for a dataset.
 *
 * @param options for SEQUENCE questions these are the shuffled tokens the user
 *   reorders; [correctAnswer] is the comma-joined correct order.
 * @param isTrick whether the question uses misdirection (drives the trick badge
 *   and counts toward the design quotas).
 */
data class Question(
    val id: String,
    val datasetId: String,
    val text: String,
    val type: QuestionType,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val difficulty: Difficulty,
    val isTrick: Boolean,
    val logicType: LogicType,
) {
    /** Case/space-insensitive comparison so "True " == "true". */
    fun isAnswerCorrect(answer: String): Boolean =
        answer.trim().equals(correctAnswer.trim(), ignoreCase = true)
}
