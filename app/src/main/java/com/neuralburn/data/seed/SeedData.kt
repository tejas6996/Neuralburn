package com.neuralburn.data.seed

import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.Dataset
import com.neuralburn.domain.model.DatasetItem
import com.neuralburn.domain.model.DatasetItemType
import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.LogicType
import com.neuralburn.domain.model.Question
import com.neuralburn.domain.model.QuestionType

/** A dataset bundled with its authored question bank. */
data class SeedDataset(
    val dataset: Dataset,
    val questions: List<Question>,
)

/**
 * First-launch seed content, transcribed from the product spec. The authored
 * questions act as the high-quality "anchor" bank; [com.neuralburn.domain.usecase.GenerateRoundUseCase]
 * synthesises extra trick questions from the dataset items to fill a round to
 * [com.neuralburn.domain.model.GameConstants.QUESTIONS_PER_ROUND].
 */
object SeedData {

    fun datasets(): List<SeedDataset> = listOf(ruleOfThree(), numberIllusions(), memoryGridAlpha())

    // ---------------------------------------------------------------- LOGIC
    private fun ruleOfThree(): SeedDataset {
        val id = "ds-logic-rule-of-three"
        val dataset = Dataset(
            id = id,
            title = "The Rule of Three",
            category = Category.LOGIC,
            difficulty = Difficulty.WARM_UP,
            items = listOf(
                DatasetItem("$id-i1", "If A implies B, and B implies C, then A implies C", DatasetItemType.RULE),
                DatasetItem("$id-i2", "The contrapositive of 'If A then B' is 'If not B then not A'", DatasetItemType.RULE),
                DatasetItem("$id-i3", "A statement and its contrapositive are always logically equivalent", DatasetItemType.FACT),
            ),
        )
        val questions = listOf(
            Question(
                id = "$id-q1",
                datasetId = id,
                text = "If 'All cats are animals' and 'All animals breathe', what MUST be true?",
                type = QuestionType.MCQ,
                options = listOf("All animals are cats", "All cats breathe", "Breathing requires being a cat", "Animals can only be cats"),
                correctAnswer = "All cats breathe",
                explanation = "This is a classic syllogism — A→B and B→C means A→C.",
                difficulty = Difficulty.WARM_UP,
                isTrick = false,
                logicType = LogicType.INFERENCE,
            ),
            Question(
                id = "$id-q2",
                datasetId = id,
                text = "The contrapositive of 'If it rains, the ground gets wet' is: 'If the ground is NOT wet, it did NOT rain.'",
                type = QuestionType.TRUE_FALSE,
                options = listOf("True", "False"),
                correctAnswer = "True",
                explanation = "Contrapositive flips and negates both parts — always logically equivalent.",
                difficulty = Difficulty.WARM_UP,
                isTrick = false,
                logicType = LogicType.DIRECT_RECALL,
            ),
            Question(
                id = "$id-q3",
                datasetId = id,
                text = "Which of these is NOT logically equivalent to 'If P then Q'?",
                type = QuestionType.NEGATION,
                options = listOf("If not Q then not P", "P only if Q", "Q is necessary for P", "If not P then not Q"),
                correctAnswer = "If not P then not Q",
                explanation = "'If not P then not Q' is the INVERSE, not the contrapositive — it is NOT logically equivalent.",
                difficulty = Difficulty.FOCUSED,
                isTrick = true,
                logicType = LogicType.NEGATION,
            ),
        )
        return SeedDataset(dataset, questions)
    }

    // ---------------------------------------------------------------- MATH
    private fun numberIllusions(): SeedDataset {
        val id = "ds-math-number-illusions"
        val dataset = Dataset(
            id = id,
            title = "Number Illusions",
            category = Category.MATH,
            difficulty = Difficulty.FOCUSED,
            items = listOf(
                DatasetItem("$id-i1", "A percentage increase of 50% followed by a 50% decrease does NOT return to the original value", DatasetItemType.FACT),
                DatasetItem("$id-i2", "0.999... (repeating) is exactly equal to 1, not approximately", DatasetItemType.FACT),
                DatasetItem("$id-i3", "Multiplying by 0.9 repeatedly never reaches 0 — it only approaches it", DatasetItemType.RULE),
            ),
        )
        val questions = listOf(
            Question(
                id = "$id-q1",
                datasetId = id,
                text = "A shirt costs \$100. Price increases 50%, then decreases 50%. Final price?",
                type = QuestionType.MCQ,
                options = listOf("\$100", "\$75", "\$90", "\$50"),
                correctAnswer = "\$75",
                explanation = "\$100 → \$150 (+50%) → \$75 (-50%). The base changes, so it's NOT symmetric.",
                difficulty = Difficulty.FOCUSED,
                isTrick = true,
                logicType = LogicType.DISTRACTOR,
            ),
            Question(
                id = "$id-q2",
                datasetId = id,
                text = "0.999... repeating is LESS than 1.",
                type = QuestionType.TRUE_FALSE,
                options = listOf("True", "False"),
                correctAnswer = "False",
                explanation = "0.999... = 1 exactly. Provable via 1/3 = 0.333..., so 3 × 1/3 = 0.999... = 1.",
                difficulty = Difficulty.SHARP,
                isTrick = true,
                logicType = LogicType.NEGATION,
            ),
        )
        return SeedDataset(dataset, questions)
    }

    // --------------------------------------------------------------- MEMORY
    private fun memoryGridAlpha(): SeedDataset {
        val id = "ds-memory-grid-alpha"
        val dataset = Dataset(
            id = id,
            title = "Memory Grid Alpha",
            category = Category.MEMORY,
            difficulty = Difficulty.SHARP,
            items = listOf(
                DatasetItem("$id-i1", "Red → Position 3", DatasetItemType.PATTERN),
                DatasetItem("$id-i2", "Blue → Position 7", DatasetItemType.PATTERN),
                DatasetItem("$id-i3", "Green → Position 1", DatasetItemType.PATTERN),
                DatasetItem("$id-i4", "Yellow → Position 5", DatasetItemType.PATTERN),
                DatasetItem("$id-i5", "Purple → Position 9", DatasetItemType.PATTERN),
            ),
        )
        val questions = listOf(
            Question(
                id = "$id-q1",
                datasetId = id,
                text = "Which color was at Position 7?",
                type = QuestionType.MCQ,
                options = listOf("Red", "Green", "Blue", "Yellow"),
                correctAnswer = "Blue",
                explanation = "Blue → Position 7. Direct recall.",
                difficulty = Difficulty.SHARP,
                isTrick = false,
                logicType = LogicType.DIRECT_RECALL,
            ),
            Question(
                id = "$id-q2",
                datasetId = id,
                text = "Which position was NOT assigned a color?",
                type = QuestionType.NEGATION,
                options = listOf("Position 3", "Position 6", "Position 9", "Position 1"),
                correctAnswer = "Position 6",
                explanation = "Positions 1,3,5,7,9 were assigned. Position 6 was never mentioned.",
                difficulty = Difficulty.RUTHLESS,
                isTrick = true,
                logicType = LogicType.NEGATION,
            ),
            Question(
                id = "$id-q3",
                datasetId = id,
                text = "Arrange these colors in order of their position (lowest to highest): Blue, Green, Purple, Red",
                type = QuestionType.SEQUENCE,
                options = listOf("Blue", "Green", "Purple", "Red"),
                correctAnswer = "Green, Red, Blue, Purple",
                explanation = "Green=1, Red=3, Blue=7, Purple=9.",
                difficulty = Difficulty.RUTHLESS,
                isTrick = false,
                logicType = LogicType.PATTERN,
            ),
        )
        return SeedDataset(dataset, questions)
    }
}
