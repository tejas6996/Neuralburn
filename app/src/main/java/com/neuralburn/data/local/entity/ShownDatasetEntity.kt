package com.neuralburn.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Rolling history backing the rotation system: the most recent shows per
 * category. The repository trims this to the last N (GameConstants.ROTATION_HISTORY_SIZE)
 * and clears a category once every dataset in it has been shown.
 */
@Entity(
    tableName = "shown_datasets",
    indices = [Index("category"), Index("shownAt")],
)
data class ShownDatasetEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val datasetId: String,
    val category: String,
    val shownAt: Long,
)
