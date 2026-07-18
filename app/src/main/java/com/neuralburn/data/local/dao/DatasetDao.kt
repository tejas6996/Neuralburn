package com.neuralburn.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.neuralburn.data.local.entity.DatasetEntity
import com.neuralburn.data.local.entity.QuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DatasetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDatasets(datasets: List<DatasetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Query("SELECT * FROM datasets WHERE id = :id")
    suspend fun getById(id: String): DatasetEntity?

    @Query("SELECT * FROM datasets WHERE category = :category")
    suspend fun getByCategory(category: String): List<DatasetEntity>

    @Query("SELECT * FROM questions WHERE datasetId = :datasetId")
    suspend fun getQuestions(datasetId: String): List<QuestionEntity>

    @Query("SELECT DISTINCT category FROM datasets ORDER BY category")
    fun observeCategories(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM datasets")
    suspend fun count(): Int

    @Query("UPDATE datasets SET timesShown = timesShown + 1, lastShownTimestamp = :shownAt WHERE id = :id")
    suspend fun markShown(id: String, shownAt: Long)
}
