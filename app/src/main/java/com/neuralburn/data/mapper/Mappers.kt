package com.neuralburn.data.mapper

import com.neuralburn.data.local.entity.DatasetEntity
import com.neuralburn.data.local.entity.QuestionEntity
import com.neuralburn.data.local.entity.UserProfileEntity
import com.neuralburn.data.local.entity.UserSessionEntity
import com.neuralburn.data.local.json.DatasetItemJson
import com.neuralburn.data.local.json.QuestionResultJson
import com.neuralburn.domain.model.Category
import com.neuralburn.domain.model.Dataset
import com.neuralburn.domain.model.DatasetItem
import com.neuralburn.domain.model.DatasetItemType
import com.neuralburn.domain.model.Difficulty
import com.neuralburn.domain.model.LogicType
import com.neuralburn.domain.model.Question
import com.neuralburn.domain.model.QuestionResult
import com.neuralburn.domain.model.QuestionType
import com.neuralburn.domain.model.UserProfile
import com.neuralburn.domain.model.UserSession

/** Null-safe enum parsing with a default. */
private inline fun <reified T : Enum<T>> parseEnum(name: String, default: T): T =
    runCatching { enumValueOf<T>(name) }.getOrDefault(default)

// ---- DatasetItem ----
fun DatasetItemJson.toDomain() = DatasetItem(
    id = id,
    content = content,
    type = parseEnum(type, DatasetItemType.FACT),
)

fun DatasetItem.toJson() = DatasetItemJson(id = id, content = content, type = type.name)

// ---- Dataset ----
fun DatasetEntity.toDomain() = Dataset(
    id = id,
    title = title,
    category = Category.fromName(category) ?: Category.TRIVIA,
    difficulty = Difficulty.fromName(difficulty),
    items = items.map { it.toDomain() },
    timesShown = timesShown,
    lastShownTimestamp = lastShownTimestamp,
)

fun Dataset.toEntity() = DatasetEntity(
    id = id,
    title = title,
    category = category.name,
    difficulty = difficulty.name,
    items = items.map { it.toJson() },
    timesShown = timesShown,
    lastShownTimestamp = lastShownTimestamp,
)

// ---- Question ----
fun QuestionEntity.toDomain() = Question(
    id = id,
    datasetId = datasetId,
    text = text,
    type = parseEnum(type, QuestionType.MCQ),
    options = options,
    correctAnswer = correctAnswer,
    explanation = explanation,
    difficulty = Difficulty.fromName(difficulty),
    isTrick = isTrick,
    logicType = parseEnum(logicType, LogicType.DIRECT_RECALL),
)

fun Question.toEntity() = QuestionEntity(
    id = id,
    datasetId = datasetId,
    text = text,
    type = type.name,
    options = options,
    correctAnswer = correctAnswer,
    explanation = explanation,
    difficulty = difficulty.name,
    isTrick = isTrick,
    logicType = logicType.name,
)

// ---- QuestionResult ----
fun QuestionResultJson.toDomain() = QuestionResult(
    questionId = questionId,
    userAnswer = userAnswer,
    isCorrect = isCorrect,
    responseTimeMs = responseTimeMs,
    pointsAwarded = pointsAwarded,
    comboAfter = comboAfter,
)

fun QuestionResult.toJson() = QuestionResultJson(
    questionId = questionId,
    userAnswer = userAnswer,
    isCorrect = isCorrect,
    responseTimeMs = responseTimeMs,
    pointsAwarded = pointsAwarded,
    comboAfter = comboAfter,
)

// ---- UserSession ----
fun UserSessionEntity.toDomain() = UserSession(
    id = id,
    datasetId = datasetId,
    category = Category.fromName(category) ?: Category.TRIVIA,
    timestamp = timestamp,
    totalScore = totalScore,
    accuracy = accuracy,
    timeTakenSeconds = timeTakenSeconds,
    highestCombo = highestCombo,
    difficultyLevel = difficultyLevel,
    questionResults = questionResults.map { it.toDomain() },
)

fun UserSession.toEntity() = UserSessionEntity(
    id = id,
    datasetId = datasetId,
    category = category.name,
    timestamp = timestamp,
    totalScore = totalScore,
    accuracy = accuracy,
    timeTakenSeconds = timeTakenSeconds,
    highestCombo = highestCombo,
    difficultyLevel = difficultyLevel,
    questionResults = questionResults.map { it.toJson() },
)

// ---- UserProfile ----
fun UserProfileEntity.toDomain() = UserProfile(
    totalSessions = totalSessions,
    currentStreak = currentStreak,
    longestStreak = longestStreak,
    lastActiveDate = lastActiveDate,
    streakShields = streakShields,
    unlockedThemes = unlockedThemes,
    activeTheme = activeTheme,
    accuracyByCategory = accuracyByCategory,
    currentDifficultyByCategory = currentDifficultyByCategory,
    masteryProgressByCategory = masteryProgressByCategory,
)

fun UserProfile.toEntity() = UserProfileEntity(
    id = UserProfile.SINGLETON_ID,
    totalSessions = totalSessions,
    currentStreak = currentStreak,
    longestStreak = longestStreak,
    lastActiveDate = lastActiveDate,
    streakShields = streakShields,
    unlockedThemes = unlockedThemes,
    activeTheme = activeTheme,
    accuracyByCategory = accuracyByCategory,
    currentDifficultyByCategory = currentDifficultyByCategory,
    masteryProgressByCategory = masteryProgressByCategory,
)
