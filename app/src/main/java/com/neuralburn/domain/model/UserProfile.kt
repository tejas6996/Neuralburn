package com.neuralburn.domain.model

/**
 * Aggregate player state. There is a single row (id = [SINGLETON_ID]) — this is
 * a local, single-user profile in Phase 1; Phase 2 swaps the backing store for
 * a per-account Firestore document.
 */
data class UserProfile(
    val totalSessions: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveDate: String? = null,        // ISO yyyy-MM-dd
    val streakShields: Int = 0,
    val unlockedThemes: List<String> = listOf("default"),
    val activeTheme: String = "default",
    val accuracyByCategory: Map<String, Float> = emptyMap(),
    val currentDifficultyByCategory: Map<String, String> = emptyMap(),
    // Tracks consecutive qualifying sessions per (category) at the current tier,
    // backing the "unlock after sustained performance across 3 sessions" rule.
    val masteryProgressByCategory: Map<String, Int> = emptyMap(),
) {
    fun difficultyFor(category: Category): Difficulty =
        Difficulty.fromName(currentDifficultyByCategory[category.name])

    fun accuracyFor(category: Category): Float =
        accuracyByCategory[category.name] ?: 0f

    companion object {
        const val SINGLETON_ID = 1
    }
}

/** Streak milestones that grant cosmetic unlocks. */
val STREAK_MILESTONES = listOf(3, 7, 14, 30, 60, 100)

/**
 * Cosmetic theme ids unlocked at specific streak milestones. The ids match
 * [com.neuralburn.core.ui.theme.AppTheme.id]. (Kept here, in the domain, so the
 * streak use case has no dependency on the presentation layer.)
 */
val THEME_UNLOCKS: Map<Int, String> = mapOf(
    30 to "inferno",
    60 to "aurora",
)
