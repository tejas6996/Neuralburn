package com.neuralburn.domain.usecase

import com.neuralburn.domain.generation.QuestionSynthesizer
import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.GameConstants
import com.neuralburn.domain.model.LogicType
import com.neuralburn.domain.model.Question
import com.neuralburn.domain.model.QuestionType
import com.neuralburn.domain.repository.DatasetRepository
import javax.inject.Inject
import kotlin.math.ceil
import kotlin.random.Random

/**
 * Assembles a quiz round of [GameConstants.QUESTIONS_PER_ROUND] questions for a
 * dataset at a target difficulty.
 *
 * Authored questions (the high-quality anchor bank) are combined with questions
 * synthesised from the study items, then selected to honour the design quotas:
 *
 *  - ≥ 30% NEGATION
 *  - ≥ 20% DISTRACTOR
 *  - ≥ 15% INFERENCE
 *
 * Quotas are best-effort: if the pool lacks enough of a logic type (small
 * datasets), the round is filled from what's available rather than failing.
 */
class GenerateRoundUseCase @Inject constructor(
    private val datasetRepository: DatasetRepository,
    private val synthesizer: QuestionSynthesizer,
) {

    suspend operator fun invoke(
        datasetId: String,
        targetDifficulty: Difficulty,
        count: Int = GameConstants.QUESTIONS_PER_ROUND,
        seed: Long? = null,
    ): List<Question> {
        val dataset = datasetRepository.getDatasetById(datasetId) ?: return emptyList()
        val authored = datasetRepository.getQuestions(datasetId)
        val random = if (seed != null) Random(seed) else Random.Default

        val synthesized = synthesizer.synthesize(dataset, targetDifficulty, random, limit = 40)
        val pool = (authored + synthesized).filter { it.isWellFormed() }.distinctBy { it.text }

        return selectRound(pool, count, random)
    }

    /** Quota-aware selection. */
    private fun selectRound(pool: List<Question>, count: Int, random: Random): List<Question> {
        if (pool.size <= count) return pool.shuffled(random)

        val minNegation = ceil(0.30 * count).toInt()
        val minDistractor = ceil(0.20 * count).toInt()
        val minInference = ceil(0.15 * count).toInt()

        val selected = LinkedHashSet<Question>()
        val byLogic = pool.groupBy { it.logicType }

        // 1) Satisfy quotas first.
        takeInto(selected, byLogic[LogicType.NEGATION].orEmpty(), minNegation, count, random)
        takeInto(selected, byLogic[LogicType.DISTRACTOR].orEmpty(), minDistractor, count, random)
        takeInto(selected, byLogic[LogicType.INFERENCE].orEmpty(), minInference, count, random)

        // 2) Fill the remainder from the whole pool.
        pool.shuffled(random).forEach { if (selected.size < count) selected.add(it) }

        return selected.toList().shuffled(random)
    }

    private fun takeInto(
        target: LinkedHashSet<Question>,
        from: List<Question>,
        quota: Int,
        cap: Int,
        random: Random,
    ) {
        var added = 0
        from.shuffled(random).forEach {
            if (added >= quota || target.size >= cap) return
            if (target.add(it)) added++
        }
    }

    private fun Question.isWellFormed(): Boolean = when (type) {
        QuestionType.TRUE_FALSE -> options.size == 2 && correctAnswer in options
        QuestionType.SEQUENCE -> options.size >= 3 && correctAnswer.isNotBlank()
        QuestionType.FILL_BLANK, QuestionType.MCQ, QuestionType.NEGATION ->
            options.size >= 2 && correctAnswer in options && options.distinct().size == options.size
    }
}
