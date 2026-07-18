package com.neuralburn.domain.usecase

import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.ScoreInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateScoreUseCaseTest {

    private val useCase = CalculateScoreUseCase()
    private val limitMs = 20_000L

    @Test
    fun `wrong answer scores zero and resets combo`() {
        val result = useCase(
            ScoreInput(isCorrect = false, responseTimeMs = 1_000, timeLimitMs = limitMs, previousCombo = 3, difficulty = Difficulty.SHARP),
        )
        assertEquals(0, result.pointsAwarded)
        assertEquals(1, result.newCombo)
    }

    @Test
    fun `instant correct answer earns full speed bonus`() {
        // base 100 + speed 50 + diff 0, multiplier 1x (first correct).
        val result = useCase(
            ScoreInput(isCorrect = true, responseTimeMs = 0, timeLimitMs = limitMs, previousCombo = 0, difficulty = Difficulty.WARM_UP),
        )
        assertEquals(50, result.speedBonus)
        assertEquals(150, result.pointsAwarded)
        assertEquals(1, result.newCombo)
    }

    @Test
    fun `no speed bonus after the 5 second window`() {
        val result = useCase(
            ScoreInput(isCorrect = true, responseTimeMs = 6_000, timeLimitMs = limitMs, previousCombo = 0, difficulty = Difficulty.WARM_UP),
        )
        assertEquals(0, result.speedBonus)
        assertEquals(100, result.pointsAwarded)
    }

    @Test
    fun `combo ladder climbs 1x to 1_5x to 2x to 3x and caps`() {
        assertEquals(1.0f, useCase.comboMultiplier(1))
        assertEquals(1.5f, useCase.comboMultiplier(2))
        assertEquals(2.0f, useCase.comboMultiplier(3))
        assertEquals(3.0f, useCase.comboMultiplier(4))
        assertEquals(3.0f, useCase.comboMultiplier(9)) // capped
    }

    @Test
    fun `multiplier is applied to base plus bonuses`() {
        // previousCombo 1 -> newCombo 2 -> 1.5x. Slow answer (no speed bonus).
        // RUTHLESS difficulty bonus = order(3) * 10 = 30.
        val result = useCase(
            ScoreInput(isCorrect = true, responseTimeMs = 10_000, timeLimitMs = limitMs, previousCombo = 1, difficulty = Difficulty.RUTHLESS),
        )
        // (100 + 0 + 30) * 1.5 = 195
        assertEquals(2, result.newCombo)
        assertEquals(1.5f, result.multiplier)
        assertEquals(195, result.pointsAwarded)
    }

    @Test
    fun `speed bonus decays within the window`() {
        val result = useCase(
            ScoreInput(isCorrect = true, responseTimeMs = 2_500, timeLimitMs = limitMs, previousCombo = 0, difficulty = Difficulty.WARM_UP),
        )
        // Halfway through the 5s window -> ~25 bonus.
        assertTrue(result.speedBonus in 24..26)
    }
}
