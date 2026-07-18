package com.neuralburn.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.neuralburn.domain.model.UserProfile

/** Single-row table (id == [UserProfile.SINGLETON_ID]). */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = UserProfile.SINGLETON_ID,
    val totalSessions: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveDate: String? = null,
    val streakShields: Int = 0,
    val unlockedThemes: List<String> = listOf("default"),
    val activeTheme: String = "default",
    val accuracyByCategory: Map<String, Float> = emptyMap(),
    val currentDifficultyByCategory: Map<String, String> = emptyMap(),
    val masteryProgressByCategory: Map<String, Int> = emptyMap(),
)
