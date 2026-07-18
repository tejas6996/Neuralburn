package com.neuralburn.data.repository

import com.neuralburn.domain.model.Category
import com.neuralburn.util.FakeDatasetDao
import com.neuralburn.util.FakeShownDatasetDao
import com.neuralburn.util.TestDispatcherProvider
import com.neuralburn.util.datasetEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DatasetRotationTest {

    private lateinit var datasetDao: FakeDatasetDao
    private lateinit var shownDao: FakeShownDatasetDao
    private lateinit var repository: DatasetRepositoryImpl
    private var clock = 0L

    @Before
    fun setUp() {
        datasetDao = FakeDatasetDao()
        shownDao = FakeShownDatasetDao()
        repository = DatasetRepositoryImpl(
            datasetDao = datasetDao,
            shownDao = shownDao,
            dispatchers = TestDispatcherProvider(UnconfinedTestDispatcher()),
        )
    }

    private suspend fun seed(vararg ids: String, category: Category = Category.LOGIC) {
        datasetDao.insertDatasets(ids.map { datasetEntity(it, category.name) })
    }

    private suspend fun pickAndShow(category: Category = Category.LOGIC): String {
        val dataset = repository.getNextDataset(category)!!
        repository.markDatasetShown(dataset.id, ++clock)
        return dataset.id
    }

    @Test
    fun `returns null when category has no datasets`() = runTest {
        assertNull(repository.getNextDataset(Category.MATH))
    }

    @Test
    fun `shows every dataset once before repeating any`() = runTest {
        seed("d1", "d2", "d3")
        val firstCycle = listOf(pickAndShow(), pickAndShow(), pickAndShow())
        assertEquals("all three datasets shown exactly once", setOf("d1", "d2", "d3"), firstCycle.toSet())
    }

    @Test
    fun `never shows the same dataset twice in a row across many rounds`() = runTest {
        seed("d1", "d2", "d3", "d4")
        var previous: String? = null
        repeat(20) {
            val current = pickAndShow()
            assertNotEquals("same dataset shown back-to-back", previous, current)
            previous = current
        }
    }

    @Test
    fun `rotation is fair over multiple full cycles`() = runTest {
        seed("d1", "d2", "d3")
        val counts = mutableMapOf<String, Int>()
        repeat(30) {
            val id = pickAndShow()
            counts[id] = (counts[id] ?: 0) + 1
        }
        // Each of the 3 should be shown ~10 times; assert reasonably balanced.
        counts.values.forEach { assertTrue("balanced rotation: $counts", it in 8..12) }
        assertEquals(3, counts.size)
    }

    @Test
    fun `single dataset category always returns that dataset`() = runTest {
        seed("solo", category = Category.SCIENCE)
        repeat(5) {
            assertEquals("solo", pickAndShow(Category.SCIENCE))
        }
    }
}
