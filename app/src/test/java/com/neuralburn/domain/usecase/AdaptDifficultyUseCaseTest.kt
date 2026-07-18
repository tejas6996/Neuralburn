package com.neuralburn.domain.usecase

import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.QuestionResult
import org.junit.Assert.assertEquals
import org.junit.Test

class AdaptDifficultyUseCaseTest {

    private val useCase = AdaptDifficultyUseCase()
    private val limitMs = 20_000L

    private fun result(correct: Boolean, responseMs: Long) =
        QuestionResult(questionId = "q", userAnswer = "a", isCorrect = correct, responseTimeMs = responseMs)

    @Test
    fun `high accuracy and fast responses promotes difficulty`() {
        val window = listOf(
            result(true, 2_000), result(true, 3_000), result(true, 2_500),
        )
        val decision = useCase(Difficulty.FOCUSED, window, limitMs)
        assertEquals(Difficulty.SHARP, decision.next)
        assertEquals(true, decision.changed)
    }

    @Test
    fun `low accuracy demotes difficulty`() {
        val window = listOf(
            result(false, 9_000), result(false, 12_000), result(true, 15_000),
        )
        val decision = useCase(Difficulty.SHARP, window, limitMs)
        assertEquals(Difficulty.FOCUSED, decision.next)
    }

    @Test
    fun `mostly right but slow holds difficulty`() {
        // 2/3 correct (0.66) but slow (ratio ~0.85) -> hold.
        val window = listOf(
            result(true, 17_000), result(true, 18_000), result(false, 16_000),
        )
        val decision = useCase(Difficulty.SHARP, window, limitMs)
        assertEquals(Difficulty.SHARP, decision.next)
        assertEquals(false, decision.changed)
    }

    @Test
    fun `mostly right and fast promotes difficulty`() {
        // 2/3 correct and fast (ratio ~0.1) -> promote.
        val window = listOf(
            result(true, 2_000), result(true, 2_500), result(false, 1_500),
        )
        val decision = useCase(Difficulty.WARM_UP, window, limitMs)
        assertEquals(Difficulty.FOCUSED, decision.next)
    }

    @Test
    fun `promotion clamps at the top tier`() {
        val window = listOf(
            result(true, 1_000), result(true, 1_000), result(true, 1_000),
        )
        val decision = useCase(Difficulty.NEURALBURN, window, limitMs)
        assertEquals(Difficulty.NEURALBURN, decision.next)
    }

    @Test
    fun `demotion clamps at the bottom tier`() {
        val window = listOf(
            result(false, 19_000), result(false, 19_000), result(false, 19_000),
        )
        val decision = useCase(Difficulty.WARM_UP, window, limitMs)
        assertEquals(Difficulty.WARM_UP, decision.next)
    }
}
