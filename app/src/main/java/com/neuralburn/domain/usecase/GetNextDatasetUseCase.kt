package com.neuralburn.domain.usecase

import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.Dataset
import com.neuralburn.domain.repository.DatasetRepository
import javax.inject.Inject

/**
 * Returns the next dataset to study for a category, applying the rotation rule.
 * Ensures the local store is seeded first so the very first launch works offline.
 */
class GetNextDatasetUseCase @Inject constructor(
    private val datasetRepository: DatasetRepository,
) {
    suspend operator fun invoke(category: Category): Dataset? {
        datasetRepository.ensureSeeded()
        return datasetRepository.getNextDataset(category)
    }
}
