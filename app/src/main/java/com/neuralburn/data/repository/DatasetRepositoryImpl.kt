package com.neuralburn.data.repository

import com.neuralburn.core.util.DispatcherProvider
import com.neuralburn.data.local.dao.DatasetDao
import com.neuralburn.data.local.dao.ShownDatasetDao
import com.neuralburn.data.local.entity.ShownDatasetEntity
import com.neuralburn.data.mapper.toDomain
import com.neuralburn.data.mapper.toEntity
import com.neuralburn.data.seed.SeedData
import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.Dataset
import com.neuralburn.domain.model.GameConstants
import com.neuralburn.domain.model.Question
import com.neuralburn.domain.repository.DatasetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatasetRepositoryImpl @Inject constructor(
    private val datasetDao: DatasetDao,
    private val shownDao: ShownDatasetDao,
    private val dispatchers: DispatcherProvider,
) : DatasetRepository {

    override suspend fun ensureSeeded() = withContext(dispatchers.io) {
        if (datasetDao.count() > 0) return@withContext
        val seeds = SeedData.datasets()
        datasetDao.insertDatasets(seeds.map { it.dataset.toEntity() })
        datasetDao.insertQuestions(seeds.flatMap { it.questions }.map { it.toEntity() })
    }

    override fun observeAvailableCategories(): Flow<List<Category>> =
        datasetDao.observeCategories().map { names -> names.mapNotNull { Category.fromName(it) } }

    /**
     * Rotation rule: never repeat a set until every other set in the category
     * has been shown.
     *
     * 1. Exclude the last [GameConstants.ROTATION_HISTORY_SIZE] shown ids.
     * 2. If that leaves no candidates the category is exhausted → clear its
     *    history and reset, but still avoid showing the *same* set twice in a
     *    row when more than one exists.
     * 3. Among candidates prefer the least-shown, then the oldest; ids break
     *    ties so the choice is deterministic (and unit-testable).
     */
    override suspend fun getNextDataset(category: Category): Dataset? = withContext(dispatchers.io) {
        val all = datasetDao.getByCategory(category.name)
        if (all.isEmpty()) return@withContext null

        val recent = shownDao.recentShownIds(category.name, GameConstants.ROTATION_HISTORY_SIZE)
        val recentSet = recent.toSet()

        var candidates = all.filter { it.id !in recentSet }
        if (candidates.isEmpty()) {
            shownDao.clearCategory(category.name)
            val lastShownId = recent.firstOrNull()
            candidates = if (all.size > 1 && lastShownId != null) {
                all.filter { it.id != lastShownId }
            } else {
                all
            }
        }

        candidates
            .sortedWith(compareBy({ it.timesShown }, { it.lastShownTimestamp }, { it.id }))
            .first()
            .toDomain()
    }

    override suspend fun getDatasetById(datasetId: String): Dataset? = withContext(dispatchers.io) {
        datasetDao.getById(datasetId)?.toDomain()
    }

    override suspend fun getQuestions(datasetId: String): List<Question> = withContext(dispatchers.io) {
        datasetDao.getQuestions(datasetId).map { it.toDomain() }
    }

    override suspend fun markDatasetShown(datasetId: String, shownAtMillis: Long) = withContext(dispatchers.io) {
        val entity = datasetDao.getById(datasetId) ?: return@withContext
        datasetDao.markShown(datasetId, shownAtMillis)
        shownDao.insert(
            ShownDatasetEntity(datasetId = datasetId, category = entity.category, shownAt = shownAtMillis),
        )
        shownDao.trim(entity.category, GameConstants.ROTATION_HISTORY_SIZE)
    }
}
