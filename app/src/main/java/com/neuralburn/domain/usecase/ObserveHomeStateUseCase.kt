package com.neuralburn.domain.usecase

import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.UserProfile
import com.neuralburn.domain.repository.DatasetRepository
import com.neuralburn.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

data class HomeData(
    val categories: List<Category>,
    val profile: UserProfile,
)

/** Streams the data the Home screen needs: available categories + the profile. */
class ObserveHomeStateUseCase @Inject constructor(
    private val datasetRepository: DatasetRepository,
    private val userProfileRepository: UserProfileRepository,
) {
    operator fun invoke(): Flow<HomeData> =
        combine(
            datasetRepository.observeAvailableCategories(),
            userProfileRepository.observeProfile(),
        ) { categories, profile ->
            HomeData(categories = categories, profile = profile)
        }
}
