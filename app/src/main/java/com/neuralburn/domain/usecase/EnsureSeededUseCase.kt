package com.neuralburn.domain.usecase

import com.neuralburn.domain.repository.DatasetRepository
import javax.inject.Inject

/** Seeds the local store on first launch (idempotent). */
class EnsureSeededUseCase @Inject constructor(
    private val datasetRepository: DatasetRepository,
) {
    suspend operator fun invoke() = datasetRepository.ensureSeeded()
}
