package com.neuralburn.domain.model

import java.time.LocalDate

/** One bar in the weekly accuracy chart. */
data class DailyAccuracy(
    val date: LocalDate,
    val accuracyPercent: Float,   // 0..100
    val sessions: Int,
)

/** A slice of the category donut + per-category mastery row. */
data class CategoryStat(
    val category: Category,
    val sessions: Int,
    val accuracyPercent: Float,   // 0..100
    val currentDifficulty: Difficulty,
)

/** One day cell in the activity heatmap. */
data class HeatmapDay(
    val date: LocalDate,
    val sessions: Int,
)

/** Everything the Dashboard/Progress screen renders. */
data class DashboardStats(
    val totalSessions: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val streakShields: Int,
    val overallAccuracyPercent: Float,
    val weeklyAccuracy: List<DailyAccuracy>,
    val categoryBreakdown: List<CategoryStat>,
    val heatmap: List<HeatmapDay>,
    val unlockedThemes: List<String>,
) {
    companion object {
        val EMPTY = DashboardStats(0, 0, 0, 0, 0f, emptyList(), emptyList(), emptyList(), listOf("default"))
    }
}
