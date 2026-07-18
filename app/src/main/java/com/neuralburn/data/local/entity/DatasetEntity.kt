package com.neuralburn.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.neuralburn.data.local.json.DatasetItemJson

/**
 * Enums are persisted as their `name` String (portable, Firestore-friendly).
 * Study items live inline as a JSON column (see Converters).
 */
@Entity(
    tableName = "datasets",
    indices = [Index("category")],
)
data class DatasetEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val items: List<DatasetItemJson>,
    val timesShown: Int = 0,
    val lastShownTimestamp: Long = 0L,
)
