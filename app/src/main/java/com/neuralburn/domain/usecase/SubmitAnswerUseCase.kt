package com.neuralburn.domain.usecase

import com.neuralburn.domain.model.Question
import com.neuralburn.domain.model.QuestionResult
import com.neuralburn.domain.model.ScoreInput
import com.neuralburn.domain.model.ScoreResult
import javax.inject.Inject

/**
 * Grades a single answer and scores it. Pure + synchronous — the ViewModel owns
 * the per-question timer and combo state and feeds them in.
 */
class SubmitAnswerUseCase @Inject constructor(
    private val calculateScore: CalculateScoreUseCase,
) {
    data class Result(
        val questionResult: QuestionResult,
        val score: ScoreResult,
        val isCorrect: Boolean,
    )

    operator fun invoke(
        question: Question,
        userAnswer: String,
        responseTimeMs: Long,
        timeLimitMs: Long,
        previousCombo: Int,
    ): Result {
        val correct = question.isAnswerCorrect(userAnswer)
        val score = calculateScore(
            ScoreInput(
                isCorrect = correct,
                responseTimeMs = responseTimeMs,
                timeLimitMs = timeLimitMs,
                previousCombo = previousCombo,
                difficulty = question.difficulty,
            ),
        )
        val result = QuestionResult(
            questionId = question.id,
            userAnswer = userAnswer,
            isCorrect = correct,
            responseTimeMs = responseTimeMs,
            pointsAwarded = score.pointsAwarded,
            comboAfter = score.newCombo,
        )
        return Result(result, score, correct)
    }

    companion object {
        val ZERO_SCORE = ScoreResult.ZERO
    }
}
