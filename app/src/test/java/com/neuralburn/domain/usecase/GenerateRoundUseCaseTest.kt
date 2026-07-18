package com.neuralburn.domain.usecase

import com.neuralburn.domain.generation.QuestionSynthesizer
import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.Dataset
import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.GameConstants
import com.neuralburn.domain.model.LogicType
import com.neuralburn.domain.model.Question
import com.neuralburn.domain.model.QuestionType
import com.neuralburn.domain.repository.DatasetRepository
import com.neuralburn.data.seed.SeedData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GenerateRoundUseCaseTest {

    private lateinit var useCase: GenerateRoundUseCase

    /** Fake repo backed by the seeded "Memory Grid Alpha" set (rich for synthesis). */
    private val seed = SeedData.datasets().first { it.dataset.category == Category.MEMORY }

    private val repo = object : DatasetRepository {
        override suspend fun ensureSeeded() = Unit
        override fun observeAvailableCategories(): Flow<List<Category>> = flowOf(listOf(Category.MEMORY))
        override suspend fun getNextDataset(category: Category): Dataset = seed.dataset
        override suspend fun getDatasetById(datasetId: String): Dataset = seed.dataset
        override suspend fun getQuestions(datasetId: String): List<Question> = seed.questions
        override suspend fun markDatasetShown(datasetId: String, shownAtMillis: Long) = Unit
    }

    @Before
    fun setUp() {
        useCase = GenerateRoundUseCase(repo, QuestionSynthesizer())
    }

    @Test
    fun `produces a full round of the configured size`() = runTest {
        val round = useCase(seed.dataset.id, Difficulty.SHARP, seed = 42L)
        assertEquals(GameConstants.QUESTIONS_PER_ROUND, round.size)
    }

    @Test
    fun `all questions are well formed`() = runTest {
        val round = useCase(seed.dataset.id, Difficulty.SHARP, seed = 7L)
        round.forEach { q ->
            when (q.type) {
                QuestionType.TRUE_FALSE -> {
                    assertEquals(2, q.options.size)
                    assertTrue(q.correctAnswer in q.options)
                }
                QuestionType.SEQUENCE -> {
                    assertTrue(q.options.size >= 3)
                    assertTrue(q.correctAnswer.isNotBlank())
                }
                else -> {
                    assertTrue("options >= 2", q.options.size >= 2)
                    assertTrue("correct present", q.correctAnswer in q.options)
                    assertEquals("no duplicate options", q.options.size, q.options.distinct().size)
                }
            }
        }
    }

    @Test
    fun `round has no duplicate questions`() = runTest {
        val round = useCase(seed.dataset.id, Difficulty.SHARP, seed = 99L)
        assertEquals(round.size, round.distinctBy { it.text }.size)
    }

    @Test
    fun `round mixes trick logic types - negation, distractor and inference`() = runTest {
        val round = useCase(seed.dataset.id, Difficulty.SHARP, seed = 1L)
        val logicTypes = round.map { it.logicType }.toSet()
        // Quotas are best-effort on small datasets, but the generator should still
        // surface a mix of trick types rather than only direct recall.
        assertTrue("expected at least one negation", LogicType.NEGATION in logicTypes)
        assertTrue("expected at least one distractor", LogicType.DISTRACTOR in logicTypes)
        assertTrue("expected at least one inference", LogicType.INFERENCE in logicTypes)
    }

    @Test
    fun `generation is deterministic for a fixed seed`() = runTest {
        val a = useCase(seed.dataset.id, Difficulty.SHARP, seed = 123L).map { it.id }
        val b = useCase(seed.dataset.id, Difficulty.SHARP, seed = 123L).map { it.id }
        assertEquals(a, b)
    }
}
