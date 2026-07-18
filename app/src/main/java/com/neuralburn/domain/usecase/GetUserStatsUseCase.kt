package com.neuralburn.domain.usecase

import com.neuralburn.core.util.Clock
import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.CategoryStat
import com.neuralburn.domain.model.DailyAccuracy
import com.neuralburn.domain.model.DashboardStats
import com.neuralburn.domain.model.HeatmapDay
import com.neuralburn.domain.model.UserProfile
import com.neuralburn.domain.model.UserSession
import com.neuralburn.domain.repository.SessionRepository
import com.neuralburn.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/**
 * Builds everything the Progress/Dashboard screen renders by combining the
 * session history with the cached profile. Reactive: re-emits whenever a new
 * session is saved or the profile changes.
 */
class GetUserStatsUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val userProfileRepository: UserProfileRepository,
    private val clock: Clock,
) {
    private val zone: ZoneId = ZoneId.systemDefault()

    operator fun invoke(): Flow<DashboardStats> =
        combine(
            sessionRepository.observeAllSessions(),
            userProfileRepository.observeProfile(),
        ) { sessions, profile ->
            build(sessions, profile)
        }

    private fun build(sessions: List<UserSession>, profile: UserProfile): DashboardStats {
        val today = clock.today()

        val overall = if (sessions.isEmpty()) 0f
        else sessions.map { it.accuracy }.average().toFloat() * 100f

        return DashboardStats(
            totalSessions = profile.totalSessions.coerceAtLeast(sessions.size),
            currentStreak = profile.currentStreak,
            longestStreak = profile.longestStreak,
            streakShields = profile.streakShields,
            overallAccuracyPercent = overall,
            weeklyAccuracy = weeklyAccuracy(sessions, today),
            categoryBreakdown = categoryBreakdown(sessions, profile),
            heatmap = heatmap(sessions, today, days = 84),
            unlockedThemes = profile.unlockedThemes,
        )
    }

    private fun dateOf(session: UserSession): LocalDate =
        Instant.ofEpochMilli(session.timestamp).atZone(zone).toLocalDate()

    private fun weeklyAccuracy(sessions: List<UserSession>, today: LocalDate): List<DailyAccuracy> {
        val byDay = sessions.groupBy { dateOf(it) }
        return (6 downTo 0).map { offset ->
            val day = today.minusDays(offset.toLong())
            val daySessions = byDay[day].orEmpty()
            val acc = if (daySessions.isEmpty()) 0f
            else daySessions.map { it.accuracy }.average().toFloat() * 100f
            DailyAccuracy(date = day, accuracyPercent = acc, sessions = daySessions.size)
        }
    }

    private fun categoryBreakdown(sessions: List<UserSession>, profile: UserProfile): List<CategoryStat> {
        val byCat = sessions.groupBy { it.category }
        return Category.entries.mapNotNull { category ->
            val catSessions = byCat[category].orEmpty()
            if (catSessions.isEmpty() && profile.accuracyFor(category) == 0f) return@mapNotNull null
            val acc = if (catSessions.isEmpty()) profile.accuracyFor(category) * 100f
            else catSessions.map { it.accuracy }.average().toFloat() * 100f
            CategoryStat(
                category = category,
                sessions = catSessions.size,
                accuracyPercent = acc,
                currentDifficulty = profile.difficultyFor(category),
            )
        }
    }

    private fun heatmap(sessions: List<UserSession>, today: LocalDate, days: Int): List<HeatmapDay> {
        val byDay = sessions.groupBy { dateOf(it) }
        return (days - 1 downTo 0).map { offset ->
            val day = today.minusDays(offset.toLong())
            HeatmapDay(date = day, sessions = byDay[day].orEmpty().size)
        }
    }
}
