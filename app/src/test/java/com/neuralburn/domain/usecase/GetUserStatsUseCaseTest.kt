package com.neuralburn.domain.usecase

import app.cash.turbine.test
import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.QuestionResult
import com.neuralburn.domain.model.UserProfile
import com.neuralburn.domain.model.UserSession
import com.neuralburn.domain.repository.SessionRepository
import com.neuralburn.domain.repository.UserProfileRepository
import com.neuralburn.util.FixedClock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class GetUserStatsUseCaseTest {

    private val today = LocalDate.of(2026, 6, 14)
    private val noonToday = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 12 * 3_600_000L
    private val clock = FixedClock(nowMillis = noonToday, today = today)

    private val sessionsFlow = MutableStateFlow<List<UserSession>>(emptyList())
    private val profileFlow = MutableStateFlow(UserProfile())

    private val sessionRepo = object : SessionRepository {
        override suspend fun saveSession(session: UserSession) = session.id
        override suspend fun getSession(sessionId: String): UserSession? = null
        override fun observeRecentSessions(limit: Int): Flow<List<UserSession>> = sessionsFlow
        override fun observeAllSessions(): Flow<List<UserSession>> = sessionsFlow
        override suspend fun getSessionsSince(sinceMillis: Long): List<UserSession> = sessionsFlow.value
    }

    private val profileRepo = object : UserProfileRepository {
        override fun observeProfile(): Flow<UserProfile> = profileFlow
        override suspend fun getProfile(): UserProfile = profileFlow.value
        override suspend fun upsertProfile(profile: UserProfile) { profileFlow.value = profile }
    }

    private val useCase = GetUserStatsUseCase(sessionRepo, profileRepo, clock)

    private fun session(accuracy: Float) = UserSession(
        id = "s",
        datasetId = "d",
        category = Category.LOGIC,
        timestamp = clock.nowMillis(),
        totalScore = 800,
        accuracy = accuracy,
        timeTakenSeconds = 60,
        highestCombo = 4,
        difficultyLevel = "SHARP",
        questionResults = listOf(QuestionResult("q", "a", true, 1500)),
    )

    @Test
    fun `empty history yields zeroed stats with a seven day window`() = runTest {
        useCase().test {
            val stats = awaitItem()
            assertEquals(0, stats.totalSessions)
            assertEquals(0, stats.overallAccuracyPercent.toInt())
            assertEquals(7, stats.weeklyAccuracy.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `aggregates sessions and profile into dashboard stats`() = runTest {
        // Pre-set both sources so the first combined emission is already fully
        // populated — avoids asserting on combine's intermediate states.
        profileFlow.value = UserProfile(currentStreak = 5, totalSessions = 1)
        sessionsFlow.value = listOf(session(accuracy = 1.0f))

        useCase().test {
            val stats = awaitItem()
            assertEquals(5, stats.currentStreak)
            assertEquals(100, stats.overallAccuracyPercent.toInt())
            // The most recent weekly bar is today and records the session.
            val todayBar = stats.weeklyAccuracy.last()
            assertEquals(today, todayBar.date)
            assertTrue(todayBar.sessions >= 1)
            // Category breakdown surfaces LOGIC.
            assertTrue(stats.categoryBreakdown.any { it.category == Category.LOGIC })

            cancelAndIgnoreRemainingEvents()
        }
    }
}
