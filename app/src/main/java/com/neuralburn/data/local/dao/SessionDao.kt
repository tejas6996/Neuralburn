package com.neuralburn.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.neuralburn.data.local.entity.UserSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: UserSessionEntity)

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getById(id: String): UserSessionEntity?

    @Query("SELECT * FROM sessions ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<UserSessionEntity>>

    @Query("SELECT * FROM sessions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<UserSessionEntity>>

    @Query("SELECT * FROM sessions WHERE timestamp >= :sinceMillis ORDER BY timestamp DESC")
    suspend fun getSince(sinceMillis: Long): List<UserSessionEntity>
}
