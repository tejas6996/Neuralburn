package com.neuralburn.domain.usecase

import com.neuralburn.domain.repository.UserProfileRepository
import javax.inject.Inject

/**
 * Switches the active cosmetic theme. No-ops if the theme isn't unlocked, so the
 * UI can't select something the player hasn't earned.
 */
class SetActiveThemeUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
) {
    suspend operator fun invoke(themeId: String) {
        val profile = userProfileRepository.getProfile()
        if (themeId !in profile.unlockedThemes) return
        userProfileRepository.upsertProfile(profile.copy(activeTheme = themeId))
    }
}
