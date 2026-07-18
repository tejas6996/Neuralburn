package com.neuralburn.util

import com.neuralburn.core.util.Clock
import com.neuralburn.core.util.DispatcherProvider
import com.neuralburn.data.local.dao.DatasetDao
import com.neuralburn.data.local.dao.ShownDatasetDao
import com.neuralburn.data.local.entity.DatasetEntity
import com.neuralburn.data.local.entity.QuestionEntity
import com.neuralburn.data.local.entity.ShownDatasetEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate
import java.time.ZoneId

/** Routes every dispatcher to a single test dispatcher. */
class TestDispatcherProvider(private val dispatcher: CoroutineDispatcher) : DispatcherProvider {
    override val main: CoroutineDispatcher get() = dispatcher
    override val io: CoroutineDispatcher get() = dispatcher
    override val default: CoroutineDispatcher get() = dispatcher
}

/** Deterministic clock for streak/rotation tests. */
class FixedClock(
    private var nowMillis: Long = 0L,
    private var today: LocalDate = LocalDate.of(2026, 1, 1),
) : Clock {
    override fun nowMillis(): Long = nowMillis
    override fun today(): LocalDate = today
    fun set(millis: Long, date: LocalDate) { nowMillis = millis; today = date }
    fun advanceDay() { today = today.plusDays(1); nowMillis += 86_400_000L }
}

/** In-memory [DatasetDao]. */
class FakeDatasetDao : DatasetDao {
    private val datasets = linkedMapOf<String, DatasetEntity>()
    private val questions = mutableListOf<QuestionEntity>()

    override suspend fun insertDatasets(datasets: List<DatasetEntity>) {
        datasets.forEach { this.datasets[it.id] = it }
    }

    override suspend fun insertQuestions(questions: List<QuestionEntity>) {
        this.questions += questions
    }

    override suspend fun getById(id: String): DatasetEntity? = datasets[id]

    override suspend fun getByCategory(category: String): List<DatasetEntity> =
        datasets.values.filter { it.category == category }

    override suspend fun getQuestions(datasetId: String): List<QuestionEntity> =
        questions.filter { it.datasetId == datasetId }

    override fun observeCategories(): Flow<List<String>> =
        flowOf(datasets.values.map { it.category }.distinct())

    override suspend fun count(): Int = datasets.size

    override suspend fun markShown(id: String, shownAt: Long) {
        val existing = datasets[id] ?: return
        datasets[id] = existing.copy(
            timesShown = existing.timesShown + 1,
            lastShownTimestamp = shownAt,
        )
    }
}

/** In-memory [ShownDatasetDao] mirroring the real trim/clear semantics. */
class FakeShownDatasetDao : ShownDatasetDao {
    private val rows = mutableListOf<ShownDatasetEntity>()
    private var nextId = 1L

    override suspend fun insert(entry: ShownDatasetEntity) {
        rows += entry.copy(rowId = nextId++)
    }

    override suspend fun recentShownIds(category: String, limit: Int): List<String> =
        rows.filter { it.category == category }
            .sortedByDescending { it.shownAt }
            .take(limit)
            .map { it.datasetId }

    override suspend fun clearCategory(category: String) {
        rows.removeAll { it.category == category }
    }

    override suspend fun trim(category: String, keep: Int) {
        val keepIds = rows.filter { it.category == category }
            .sortedByDescending { it.shownAt }
            .take(keep)
            .map { it.rowId }
            .toSet()
        rows.removeAll { it.category == category && it.rowId !in keepIds }
    }
}

fun datasetEntity(id: String, category: String, timesShown: Int = 0): DatasetEntity =
    DatasetEntity(
        id = id,
        title = id,
        category = category,
        difficulty = "WARM_UP",
        items = emptyList(),
        timesShown = timesShown,
        lastShownTimestamp = 0L,
    )

val systemZone: ZoneId = ZoneId.systemDefault()
