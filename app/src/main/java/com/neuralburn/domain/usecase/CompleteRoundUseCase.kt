package com.neuralburn.domain.usecase

import com.neuralburn.core.util.Clock
import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.GameConstants
import com.neuralburn.domain.model.QuestionResult
import com.neuralburn.domain.model.UserSession
import com.neuralburn.domain.repository.SessionRepository
import com.neuralburn.domain.repository.UserProfileRepository
import java.util.UUID
import javax.inject.Inject

/** Inputs needed to persist a finished round. */
data class RoundInput(
    val datasetId: String,
    val category: Category,
    val difficulty: Difficulty,
    val results: List<QuestionResult>,
    val timeTakenSeconds: Int,
)

/** Everything the ResultScreen needs to celebrate. */
data class RoundOutcome(
    val sessionId: String,
    val streak: StreakUpdate,
    val difficultyUnlocked: Difficulty?,
)

/**
 * Persists a completed round and folds it into the user profile:
 *   - saves the [UserSession]
 *   - updates the daily streak (+ shields, milestones, theme unlocks)
 *   - updates a smoothed per-category accuracy
 *   - advances the difficulty-unlock progress and promotes the tier after
 *     [GameConstants.UNLOCK_SESSIONS_REQUIRED] sustained qualifying sessions.
 */
class CompleteRoundUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val userProfileRepository: UserProfileRepository,
    private val updateStreak: UpdateStreakUseCase,
    private val clock: Clock,
) {
    suspend operator fun invoke(input: RoundInput): RoundOutcome {
        val results = input.results
        val accuracy = if (results.isEmpty()) 0f else results.count { it.isCorrect }.toFloat() / results.size
        val totalScore = results.sumOf { it.pointsAwarded }
        val highestCombo = results.maxOfOrNull { it.comboAfter } ?: 0

        val sessionId = UUID.randomUUID().toString()
        val session = UserSession(
            id = sessionId,
            datasetId = input.datasetId,
            category = input.category,
            timestamp = clock.nowMillis(),
            totalScore = totalScore,
            accuracy = accuracy,
            timeTakenSeconds = input.timeTakenSeconds,
            highestCombo = highestCombo,
            difficultyLevel = input.difficulty.name,
            questionResults = results,
        )
        sessionRepository.saveSession(session)

        // ---- profile update ----
        var profile = userProfileRepository.getProfile()
        val catKey = input.category.name

        // Streak first (uses the pre-round profile state).
        val streak = updateStreak(profile, clock.today())
        profile = streak.profile

        // Smoothed per-category accuracy (EMA — no need to store per-cat counts).
        val prevAcc = profile.accuracyByCategory[catKey]
        val newAcc = if (prevAcc == null) accuracy else prevAcc * 0.7f + accuracy * 0.3f

        // Difficulty unlock progression.
        val currentTier = profile.difficultyFor(input.category)
        val mastery = profile.masteryProgressByCategory.toMutableMap()
        val difficulties = profile.currentDifficultyByCategory.toMutableMap()
        var unlocked: Difficulty? = null

        val qualifies = accuracy >= GameConstants.UNLOCK_MIN_ACCURACY &&
            input.difficulty.order >= currentTier.order
        if (qualifies) {
            val progress = (mastery[catKey] ?: 0) + 1
            if (progress >= GameConstants.UNLOCK_SESSIONS_REQUIRED && currentTier.order < Difficulty.NEURALBURN.order) {
                val next = currentTier.harder()
                difficulties[catKey] = next.name
                mastery[catKey] = 0
                unlocked = next
            } else {
                mastery[catKey] = progress
                // Seed the tier entry so future rounds know the current level.
                difficulties.putIfAbsent(catKey, currentTier.name)
            }
        } else {
            mastery[catKey] = 0
            difficulties.putIfAbsent(catKey, currentTier.name)
        }

        profile = profile.copy(
            totalSessions = profile.totalSessions + 1,
            accuracyByCategory = profile.accuracyByCategory + (catKey to newAcc),
            currentDifficultyByCategory = difficulties,
            masteryProgressByCategory = mastery,
        )
        userProfileRepository.upsertProfile(profile)

        return RoundOutcome(sessionId, streak, unlocked)
    }
}
