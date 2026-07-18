package com.neuralburn.domain.model

/** Dataset topic. */
enum class Category(val displayName: String) {
    LOGIC("Logic"),
    MATH("Math"),
    MEMORY("Memory"),
    LANGUAGE("Language"),
    SCIENCE("Science"),
    TRIVIA("Trivia");

    companion object {
        fun fromName(value: String?): Category? = entries.firstOrNull { it.name == value }
    }
}

/**
 * Difficulty tiers, ordered from easiest to hardest. [order] is the canonical
 * rank used by the DDA algorithm; [step] / [harder] / [easier] move between tiers.
 */
enum class Difficulty(val displayName: String, val order: Int) {
    WARM_UP("Warm-Up", 0),
    FOCUSED("Focused", 1),
    SHARP("Sharp", 2),
    RUTHLESS("Ruthless", 3),
    NEURALBURN("NeuralBurn", 4);

    fun harder(): Difficulty = step(+1)
    fun easier(): Difficulty = step(-1)

    fun step(delta: Int): Difficulty {
        val target = (order + delta).coerceIn(0, entries.size - 1)
        return entries.first { it.order == target }
    }

    companion object {
        fun fromName(value: String?): Difficulty =
            entries.firstOrNull { it.name == value } ?: WARM_UP

        fun fromOrder(order: Int): Difficulty {
            val clamped = order.coerceIn(0, entries.size - 1)
            return entries.first { it.order == clamped }
        }
    }
}

/** Classifies a study-card so question generation can pick the right trap. */
enum class DatasetItemType { FACT, RULE, PATTERN, SEQUENCE, DEFINITION }

/** Question presentation format. */
enum class QuestionType { MCQ, TRUE_FALSE, FILL_BLANK, SEQUENCE, NEGATION }

/**
 * Cognitive strategy a question exercises. Used both for analytics and to
 * enforce the question-design quotas (negation/distractor/inference mix).
 */
enum class LogicType { DIRECT_RECALL, INFERENCE, NEGATION, DISTRACTOR, PATTERN }
