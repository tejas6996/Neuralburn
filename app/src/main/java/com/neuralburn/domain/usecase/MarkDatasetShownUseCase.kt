package com.neuralburn.domain.usecase

import com.neuralburn.core.util.Clock
import com.neuralburn.domain.repository.DatasetRepository
import javax.inject.Inject

/**
 * Records that a dataset was actually studied (drives rotation). Called when the
 * Study Phase completes — not when the dataset is merely fetched — so a set the
 * user backed out of isn't counted as "shown".
 */
class MarkDatasetShownUseCase @Inject constructor(
    private val datasetRepository: DatasetRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(datasetId: String) {
        datasetRepository.markDatasetShown(datasetId, clock.nowMillis())
    }
}
