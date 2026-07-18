package com.neuralburn.domain.usecase

import com.neuralburn.core.util.DateUtils
import com.neuralburn.domain.model.GameConstants
import com.neuralburn.domain.model.STREAK_MILESTONES
import com.neuralburn.domain.model.THEME_UNLOCKS
import com.neuralburn.domain.model.UserProfile
import java.time.LocalDate
import javax.inject.Inject

/** Outcome of a streak update — the new profile plus what to celebrate. */
data class StreakUpdate(
    val profile: UserProfile,
    val milestoneReached: Int? = null,
    val shieldEarned: Boolean = false,
    val shieldConsumed: Boolean = false,
    val themeUnlocked: String? = null,
    val streakIncreased: Boolean = false,
)

/**
 * Applies the daily-streak rules when a round is completed on [today]:
 *
 *  - Same day as last activity   → no change (already counted today).
 *  - Exactly the next day        → streak + 1.
 *  - One missed day + a shield   → consume a shield, streak + 1 (protected).
 *  - Otherwise (gap too big)     → streak resets to 1.
 *
 * A shield is earned each time the streak crosses a 7-day boundary (capped at
 * [GameConstants.MAX_SHIELDS]). Milestones grant cosmetic theme unlocks.
 */
class UpdateStreakUseCase @Inject constructor() {

    operator fun invoke(profile: UserProfile, today: LocalDate): StreakUpdate {
        val last = DateUtils.parseOrNull(profile.lastActiveDate)

        // Already played today — nothing changes.
        if (last != null && last == today) {
            return StreakUpdate(profile = profile, streakIncreased = false)
        }

        var shields = profile.streakShields
        var shieldConsumed = false

        val newStreak: Int
        if (last == null) {
            newStreak = 1
        } else {
            when (val gap = DateUtils.daysBetween(last, today)) {
                1L -> newStreak = profile.currentStreak + 1
                2L -> if (shields > 0) {
                    // One missed day, protected by a shield.
                    shields -= 1
                    shieldConsumed = true
                    newStreak = profile.currentStreak + 1
                } else {
                    newStreak = 1
                }
                else -> newStreak = if (gap <= 0L) profile.currentStreak.coerceAtLeast(1) else 1
            }
        }

        // Earn a shield each time we land exactly on a 7-day boundary.
        var shieldEarned = false
        if (newStreak > 0 && newStreak % GameConstants.SHIELD_EARN_INTERVAL_DAYS == 0 &&
            shields < GameConstants.MAX_SHIELDS && newStreak > profile.currentStreak
        ) {
            shields += 1
            shieldEarned = true
        }

        val milestoneReached = STREAK_MILESTONES.firstOrNull { it == newStreak && newStreak > profile.currentStreak }

        // Unlock a theme if this milestone grants one and it isn't already owned.
        val themeForMilestone = milestoneReached?.let { THEME_UNLOCKS[it] }
        val newThemes = if (themeForMilestone != null && themeForMilestone !in profile.unlockedThemes) {
            profile.unlockedThemes + themeForMilestone
        } else {
            profile.unlockedThemes
        }

        val updated = profile.copy(
            currentStreak = newStreak,
            longestStreak = maxOf(profile.longestStreak, newStreak),
            lastActiveDate = DateUtils.format(today),
            streakShields = shields,
            unlockedThemes = newThemes,
        )

        return StreakUpdate(
            profile = updated,
            milestoneReached = milestoneReached,
            shieldEarned = shieldEarned,
            shieldConsumed = shieldConsumed,
            themeUnlocked = if (themeForMilestone != null && themeForMilestone !in profile.unlockedThemes) themeForMilestone else null,
            streakIncreased = newStreak > profile.currentStreak,
        )
    }
}
