package com.neuralburn.domain.model

/** A single study card shown exactly once during the Study Phase. */
data class DatasetItem(
    val id: String,
    val content: String,
    val type: DatasetItemType,
)

/**
 * A study set. Shown once per session (during study), then locked — questions
 * are answered from memory.
 *
 * [timesShown] and [lastShownTimestamp] back the rotation system (never repeat
 * a set within a category until the others have been seen).
 */
data class Dataset(
    val id: String,
    val title: String,
    val category: Category,
    val difficulty: Difficulty,
    val items: List<DatasetItem>,
    val timesShown: Int = 0,
    val lastShownTimestamp: Long = 0L,
)
