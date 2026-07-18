package com.neuralburn.domain.usecase

import com.neuralburn.core.util.DateUtils
import com.neuralburn.domain.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class UpdateStreakUseCaseTest {

    private val useCase = UpdateStreakUseCase()
    private val today = LocalDate.of(2026, 6, 14)

    private fun daysAgo(n: Long) = DateUtils.format(today.minusDays(n))

    @Test
    fun `first ever activity starts streak at one`() {
        val update = useCase(UserProfile(), today)
        assertEquals(1, update.profile.currentStreak)
        assertEquals(1, update.profile.longestStreak)
        assertTrue(update.streakIncreased)
        assertEquals(DateUtils.format(today), update.profile.lastActiveDate)
    }

    @Test
    fun `consecutive day increments streak`() {
        val profile = UserProfile(currentStreak = 4, lastActiveDate = daysAgo(1))
        val update = useCase(profile, today)
        assertEquals(5, update.profile.currentStreak)
    }

    @Test
    fun `same day does not change streak`() {
        val profile = UserProfile(currentStreak = 5, lastActiveDate = DateUtils.format(today))
        val update = useCase(profile, today)
        assertEquals(5, update.profile.currentStreak)
        assertFalse(update.streakIncreased)
    }

    @Test
    fun `one missed day is covered by a shield`() {
        val profile = UserProfile(currentStreak = 10, lastActiveDate = daysAgo(2), streakShields = 1)
        val update = useCase(profile, today)
        assertEquals(11, update.profile.currentStreak)
        assertEquals(0, update.profile.streakShields)
        assertTrue(update.shieldConsumed)
    }

    @Test
    fun `one missed day without a shield resets streak`() {
        val profile = UserProfile(currentStreak = 10, lastActiveDate = daysAgo(2), streakShields = 0)
        val update = useCase(profile, today)
        assertEquals(1, update.profile.currentStreak)
        assertFalse(update.shieldConsumed)
    }

    @Test
    fun `multiple missed days resets streak even with shields`() {
        val profile = UserProfile(currentStreak = 10, lastActiveDate = daysAgo(3), streakShields = 2)
        val update = useCase(profile, today)
        assertEquals(1, update.profile.currentStreak)
    }

    @Test
    fun `reaching a seven day boundary earns a shield`() {
        val profile = UserProfile(currentStreak = 6, lastActiveDate = daysAgo(1), streakShields = 0)
        val update = useCase(profile, today)
        assertEquals(7, update.profile.currentStreak)
        assertTrue(update.shieldEarned)
        assertEquals(1, update.profile.streakShields)
    }

    @Test
    fun `thirty day milestone unlocks the inferno theme`() {
        val profile = UserProfile(currentStreak = 29, lastActiveDate = daysAgo(1))
        val update = useCase(profile, today)
        assertEquals(30, update.profile.currentStreak)
        assertEquals(30, update.milestoneReached)
        assertEquals("inferno", update.themeUnlocked)
        assertTrue("inferno" in update.profile.unlockedThemes)
    }

    @Test
    fun `longest streak is preserved when current is lower`() {
        val profile = UserProfile(currentStreak = 4, longestStreak = 12, lastActiveDate = daysAgo(1))
        val update = useCase(profile, today)
        assertEquals(5, update.profile.currentStreak)
        assertEquals(12, update.profile.longestStreak)
    }
}
