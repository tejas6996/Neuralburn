package com.neuralburn.domain.generation

import com.neuralburn.domain.model.Dataset
import com.neuralburn.domain.model.DatasetItem
import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.LogicType
import com.neuralburn.domain.model.Question
import com.neuralburn.domain.model.QuestionType
import javax.inject.Inject
import kotlin.random.Random

/**
 * Synthesises trick questions from a dataset's study items so a round can be
 * filled to length and the design quotas met even when authored questions run
 * out. Questions are generated *from* the items (never shown verbatim during the
 * quiz), exercising recall, negation, distractors, inference and patterns.
 *
 * Everything is deterministic given the supplied [Random], which keeps it
 * unit-testable.
 *
 * NOTE: this is a heuristic generator, not an NLP engine. It is strongest on
 * structured "Subject → Value" / numeric items (the MEMORY/PATTERN sets) and
 * degrades gracefully to token-based fill-blank / true-false for prose facts.
 */
class QuestionSynthesizer @Inject constructor() {

    /** A parsed "Subject → … N" style item. */
    private data class Parsed(val item: DatasetItem, val subject: String, val number: Int?)

    fun synthesize(
        dataset: Dataset,
        difficulty: Difficulty,
        random: Random,
        limit: Int,
    ): List<Question> {
        val parsed = dataset.items.map { parse(it) }
        val numeric = parsed.filter { it.number != null }

        val out = mutableListOf<Question>()
        out += negationItemQuestions(dataset, parsed, difficulty, random)
        out += trueFalseQuestions(dataset, parsed, difficulty, random)
        out += fillBlankQuestions(dataset, parsed, difficulty, random)
        out += distractorQuestions(dataset, parsed, difficulty, random)
        if (numeric.size >= 3) {
            sequenceQuestion(dataset, numeric, difficulty)?.let { out += it }
            out += inferenceQuestions(dataset, numeric, difficulty, random)
        }

        return out.distinctBy { it.text }.shuffled(random).take(limit)
    }

    // ----------------------------------------------------------- generators

    /** "Which of these was NOT part of the set?" — fabricated correct answer. */
    private fun negationItemQuestions(
        dataset: Dataset,
        parsed: List<Parsed>,
        difficulty: Difficulty,
        random: Random,
    ): List<Question> {
        if (parsed.size < 3) return emptyList()
        val real = parsed.map { it.subject }.distinct()
        if (real.size < 3) return emptyList()
        val fabricated = fabricateSubject(real, random)
        val options = (real.shuffled(random).take(3) + fabricated).shuffled(random)
        return listOf(
            Question(
                id = genId(dataset.id, "neg-item", fabricated),
                datasetId = dataset.id,
                text = "Which of these was NOT part of \"${dataset.title}\"?",
                type = QuestionType.NEGATION,
                options = options,
                correctAnswer = fabricated,
                explanation = "\"$fabricated\" never appeared in the set — the others did.",
                difficulty = difficulty,
                isTrick = true,
                logicType = LogicType.NEGATION,
            ),
        )
    }

    /** True/False that is never trivially true: false variants mutate a value. */
    private fun trueFalseQuestions(
        dataset: Dataset,
        parsed: List<Parsed>,
        difficulty: Difficulty,
        random: Random,
    ): List<Question> {
        return parsed.mapNotNull { p ->
            val makeFalse = random.nextBoolean()
            val (statement, answer, why) = if (makeFalse) {
                val mutated = mutate(p, parsed, random) ?: return@mapNotNull null
                Triple(mutated, "False", "The original was \"${p.item.content}\".")
            } else {
                Triple(p.item.content, "True", "Stated directly in the set.")
            }
            Question(
                id = genId(dataset.id, "tf", statement),
                datasetId = dataset.id,
                text = "True or False: \"$statement\"",
                type = QuestionType.TRUE_FALSE,
                options = listOf("True", "False"),
                correctAnswer = answer,
                explanation = why,
                difficulty = difficulty,
                isTrick = makeFalse,
                logicType = if (makeFalse) LogicType.DISTRACTOR else LogicType.DIRECT_RECALL,
            )
        }
    }

    /** Hide the most logically important token (number first, else longest word). */
    private fun fillBlankQuestions(
        dataset: Dataset,
        parsed: List<Parsed>,
        difficulty: Difficulty,
        random: Random,
    ): List<Question> {
        return parsed.mapNotNull { p ->
            val token = importantToken(p.item.content) ?: return@mapNotNull null
            val blanked = p.item.content.replaceFirst(token, "_____")
            if (blanked == p.item.content) return@mapNotNull null
            val distractors = distractorTokens(token, parsed, random)
            if (distractors.size < 3) return@mapNotNull null
            val options = (distractors.take(3) + token).shuffled(random)
            Question(
                id = genId(dataset.id, "blank", p.item.id),
                datasetId = dataset.id,
                text = "Fill in the blank: \"$blanked\"",
                type = QuestionType.FILL_BLANK,
                options = options,
                correctAnswer = token,
                explanation = "The full statement was \"${p.item.content}\".",
                difficulty = difficulty,
                isTrick = false,
                logicType = LogicType.DIRECT_RECALL,
            )
        }
    }

    /** Subtly-wrong variants around one true statement. */
    private fun distractorQuestions(
        dataset: Dataset,
        parsed: List<Parsed>,
        difficulty: Difficulty,
        random: Random,
    ): List<Question> {
        return parsed.mapNotNull { p ->
            val wrong = generateSequence { mutate(p, parsed, random) }
                .filterNotNull()
                .distinct()
                .take(3)
                .toList()
            if (wrong.size < 3) return@mapNotNull null
            val options = (wrong + p.item.content).shuffled(random)
            Question(
                id = genId(dataset.id, "distract", p.item.id),
                datasetId = dataset.id,
                text = "Which statement is EXACTLY correct?",
                type = QuestionType.MCQ,
                options = options,
                correctAnswer = p.item.content,
                explanation = "Only \"${p.item.content}\" matches the set; the others were subtly altered.",
                difficulty = difficulty,
                isTrick = true,
                logicType = LogicType.DISTRACTOR,
            )
        }
    }

    /** Reconstruct order of subjects by their numeric value. */
    private fun sequenceQuestion(
        dataset: Dataset,
        numeric: List<Parsed>,
        difficulty: Difficulty,
    ): Question? {
        val ordered = numeric.sortedBy { it.number }.map { it.subject }
        if (ordered.size < 3) return null
        return Question(
            id = genId(dataset.id, "seq", ordered.joinToString()),
            datasetId = dataset.id,
            text = "Arrange in order (lowest value to highest): ${numeric.map { it.subject }.sorted().joinToString(", ")}",
            type = QuestionType.SEQUENCE,
            options = numeric.map { it.subject }.sorted(),
            correctAnswer = ordered.joinToString(", "),
            explanation = "Correct order by value: ${ordered.joinToString(", ")}.",
            difficulty = difficulty,
            isTrick = false,
            logicType = LogicType.PATTERN,
        )
    }

    /** Inferred facts not stated directly (extremes, gaps). */
    private fun inferenceQuestions(
        dataset: Dataset,
        numeric: List<Parsed>,
        difficulty: Difficulty,
        random: Random,
    ): List<Question> {
        val sorted = numeric.sortedBy { it.number }
        val lowest = sorted.first()
        val highest = sorted.last()
        val subjects = numeric.map { it.subject }
        val out = mutableListOf<Question>()

        out += Question(
            id = genId(dataset.id, "inf-high", highest.subject),
            datasetId = dataset.id,
            text = "Which had the HIGHEST value in the set?",
            type = QuestionType.MCQ,
            options = subjects.shuffled(random).take(4).let { opts ->
                if (highest.subject in opts) opts else (opts.dropLast(1) + highest.subject)
            }.shuffled(random),
            correctAnswer = highest.subject,
            explanation = "${highest.subject} = ${highest.number}, the maximum.",
            difficulty = difficulty,
            isTrick = false,
            logicType = LogicType.INFERENCE,
        )
        out += Question(
            id = genId(dataset.id, "inf-low", lowest.subject),
            datasetId = dataset.id,
            text = "Which had the LOWEST value in the set?",
            type = QuestionType.MCQ,
            options = subjects.shuffled(random).take(4).let { opts ->
                if (lowest.subject in opts) opts else (opts.dropLast(1) + lowest.subject)
            }.shuffled(random),
            correctAnswer = lowest.subject,
            explanation = "${lowest.subject} = ${lowest.number}, the minimum.",
            difficulty = difficulty,
            isTrick = false,
            logicType = LogicType.INFERENCE,
        )
        return out
    }

    // ----------------------------------------------------------- helpers

    private fun parse(item: DatasetItem): Parsed {
        val subject = item.content.substringBefore("→", item.content)
            .substringBefore(":", item.content.substringBefore("→", item.content))
            .trim()
            .ifBlank { item.content.take(24).trim() }
        return Parsed(item, subject, extractNumber(item.content))
    }

    private fun extractNumber(text: String): Int? =
        Regex("-?\\d+").find(text)?.value?.toIntOrNull()

    /** Builds a false variant by changing the number, else swapping a subject. */
    private fun mutate(p: Parsed, all: List<Parsed>, random: Random): String? {
        val n = p.number
        if (n != null) {
            val delta = listOf(-2, -1, 1, 2, 3).filter { n + it != n && n + it >= 0 }.random(random)
            return p.item.content.replaceFirst(n.toString(), (n + delta).toString())
        }
        // Non-numeric: swap this subject's predicate with another item's.
        val other = all.filter { it.subject != p.subject && it.item.content.contains("→") }.randomOrNull(random)
        if (other != null && p.item.content.contains("→")) {
            val newPredicate = other.item.content.substringAfter("→").trim()
            return "${p.subject} → $newPredicate"
        }
        return null
    }

    private fun fabricateSubject(real: List<String>, random: Random): String {
        val pool = listOf("Orange", "Cyan", "Magenta", "Indigo", "Teal", "Crimson", "Amber", "Violet")
        pool.shuffled(random).forEach { if (it !in real) return it }
        // Fall back to a guaranteed-unique label.
        return "Unknown-${random.nextInt(100, 999)}"
    }

    private fun importantToken(text: String): String? {
        extractNumber(text)?.let { return it.toString() }
        return Regex("[A-Za-z]{4,}").findAll(text).map { it.value }.maxByOrNull { it.length }
    }

    private fun distractorTokens(correct: String, all: List<Parsed>, random: Random): List<String> {
        val correctNum = correct.toIntOrNull()
        if (correctNum != null) {
            return listOf(correctNum - 2, correctNum - 1, correctNum + 1, correctNum + 2, correctNum + 4)
                .filter { it >= 0 && it != correctNum }
                .distinct()
                .map { it.toString() }
                .shuffled(random)
        }
        return all.flatMap { Regex("[A-Za-z]{4,}").findAll(it.item.content).map { m -> m.value }.toList() }
            .filter { !it.equals(correct, ignoreCase = true) }
            .distinct()
            .shuffled(random)
    }

    private fun genId(datasetId: String, kind: String, seed: String): String =
        "$datasetId-gen-$kind-${seed.hashCode()}"
}
