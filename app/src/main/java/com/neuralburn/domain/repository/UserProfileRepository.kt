package com.neuralburn.domain.repository

import com.neuralburn.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    fun observeProfile(): Flow<UserProfile>
    suspend fun getProfile(): UserProfile
    suspend fun upsertProfile(profile: UserProfile)
}
