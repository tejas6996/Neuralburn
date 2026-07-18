package com.neuralburn.core.di

import com.neuralburn.core.util.Clock
import com.neuralburn.core.util.DefaultDispatcherProvider
import com.neuralburn.core.util.DispatcherProvider
import com.neuralburn.core.util.SystemClock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider = DefaultDispatcherProvider()

    @Provides
    @Singleton
    fun provideClock(): Clock = SystemClock()
}
