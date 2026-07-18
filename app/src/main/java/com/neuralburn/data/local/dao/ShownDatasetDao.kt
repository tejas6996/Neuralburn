package com.neuralburn.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.neuralburn.data.local.entity.ShownDatasetEntity

@Dao
interface ShownDatasetDao {

    @Insert
    suspend fun insert(entry: ShownDatasetEntity)

    /** Most-recently-shown dataset ids for a category, newest first. */
    @Query("SELECT datasetId FROM shown_datasets WHERE category = :category ORDER BY shownAt DESC LIMIT :limit")
    suspend fun recentShownIds(category: String, limit: Int): List<String>

    @Query("DELETE FROM shown_datasets WHERE category = :category")
    suspend fun clearCategory(category: String)

    /** Keep only the newest [keep] rows for a category; drop the rest. */
    @Query(
        """
        DELETE FROM shown_datasets
        WHERE category = :category AND rowId NOT IN (
            SELECT rowId FROM shown_datasets
            WHERE category = :category
            ORDER BY shownAt DESC
            LIMIT :keep
        )
        """,
    )
    suspend fun trim(category: String, keep: Int)
}
