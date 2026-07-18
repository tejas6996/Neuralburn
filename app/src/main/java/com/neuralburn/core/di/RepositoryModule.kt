package com.neuralburn.core.di

import com.neuralburn.data.repository.DatasetRepositoryImpl
import com.neuralburn.data.repository.SessionRepositoryImpl
import com.neuralburn.data.repository.UserProfileRepositoryImpl
import com.neuralburn.domain.repository.DatasetRepository
import com.neuralburn.domain.repository.SessionRepository
import com.neuralburn.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds repository interfaces to their Room-backed implementations. Swapping in
 * the Phase 2 Firestore implementations is a one-line change here.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDatasetRepository(impl: DatasetRepositoryImpl): DatasetRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    @Singleton
    abstract fun bindUserProfileRepository(impl: UserProfileRepositoryImpl): UserProfileRepository
}
