package com.neuralburn.domain.repository

import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.Dataset
import com.neuralburn.domain.model.Question
import kotlinx.coroutines.flow.Flow

/**
 * Source of study sets + their questions.
 *
 * Phase 1: backed by Room (seeded on first launch).
 * Phase 2: swap the implementation for a Firestore-backed one with a local
 * cache + offline fallback — callers depend only on this interface.
 */
interface DatasetRepository {

    /** Seed the local store on first launch (no-op if already seeded). */
    suspend fun ensureSeeded()

    /** Categories that currently have at least one dataset. */
    fun observeAvailableCategories(): Flow<List<Category>>

    /**
     * Returns the next dataset for [category] honouring the rotation rule:
     * never repeat a set until every other set in the category has been shown.
     * Returns null only if the category has no datasets at all.
     */
    suspend fun getNextDataset(category: Category): Dataset?

    suspend fun getDatasetById(datasetId: String): Dataset?

    /** Generated/authored questions for a dataset. */
    suspend fun getQuestions(datasetId: String): List<Question>

    /**
     * Marks a dataset as shown (increments timesShown, records timestamp) so the
     * rotation query can exclude it next time.
     */
    suspend fun markDatasetShown(datasetId: String, shownAtMillis: Long)
}
