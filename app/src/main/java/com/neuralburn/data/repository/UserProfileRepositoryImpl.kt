package com.neuralburn.data.repository

import com.neuralburn.core.util.DispatcherProvider
import com.neuralburn.data.local.dao.UserProfileDao
import com.neuralburn.data.mapper.toDomain
import com.neuralburn.data.mapper.toEntity
import com.neuralburn.domain.model.UserProfile
import com.neuralburn.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProfileRepositoryImpl @Inject constructor(
    private val profileDao: UserProfileDao,
    private val dispatchers: DispatcherProvider,
) : UserProfileRepository {

    override fun observeProfile(): Flow<UserProfile> =
        profileDao.observe().map { it?.toDomain() ?: UserProfile() }

    override suspend fun getProfile(): UserProfile = withContext(dispatchers.io) {
        profileDao.get()?.toDomain() ?: UserProfile()
    }

    override suspend fun upsertProfile(profile: UserProfile) = withContext(dispatchers.io) {
        profileDao.upsert(profile.toEntity())
    }
}
