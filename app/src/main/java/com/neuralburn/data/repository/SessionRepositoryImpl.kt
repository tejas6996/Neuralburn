package com.neuralburn.data.repository

import com.neuralburn.core.util.DispatcherProvider
import com.neuralburn.data.local.dao.SessionDao
import com.neuralburn.data.mapper.toDomain
import com.neuralburn.data.mapper.toEntity
import com.neuralburn.domain.model.UserSession
import com.neuralburn.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao,
    private val dispatchers: DispatcherProvider,
) : SessionRepository {

    override suspend fun saveSession(session: UserSession): String = withContext(dispatchers.io) {
        sessionDao.insert(session.toEntity())
        session.id
    }

    override suspend fun getSession(sessionId: String): UserSession? = withContext(dispatchers.io) {
        sessionDao.getById(sessionId)?.toDomain()
    }

    override fun observeRecentSessions(limit: Int): Flow<List<UserSession>> =
        sessionDao.observeRecent(limit).map { list -> list.map { it.toDomain() } }

    override fun observeAllSessions(): Flow<List<UserSession>> =
        sessionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getSessionsSince(sinceMillis: Long): List<UserSession> = withContext(dispatchers.io) {
        sessionDao.getSince(sinceMillis).map { it.toDomain() }
    }
}
