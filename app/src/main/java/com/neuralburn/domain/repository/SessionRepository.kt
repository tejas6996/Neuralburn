package com.neuralburn.domain.repository

import com.neuralburn.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    suspend fun saveSession(session: UserSession): String
    suspend fun getSession(sessionId: String): UserSession?
    fun observeRecentSessions(limit: Int): Flow<List<UserSession>>
    fun observeAllSessions(): Flow<List<UserSession>>

    /** Sessions on/after [sinceMillis], newest first — used for charts. */
    suspend fun getSessionsSince(sinceMillis: Long): List<UserSession>
}
