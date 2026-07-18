package com.neuralburn.core.di

import android.content.Context
import androidx.room.Room
import com.neuralburn.data.local.NeuralBurnDatabase
import com.neuralburn.data.local.dao.DatasetDao
import com.neuralburn.data.local.dao.SessionDao
import com.neuralburn.data.local.dao.ShownDatasetDao
import com.neuralburn.data.local.dao.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NeuralBurnDatabase =
        Room.databaseBuilder(context, NeuralBurnDatabase::class.java, NeuralBurnDatabase.NAME)
            .addMigrations(*NeuralBurnDatabase.ALL_MIGRATIONS)
            // Phase 1 only: replace with real migrations before shipping schema changes.
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideDatasetDao(db: NeuralBurnDatabase): DatasetDao = db.datasetDao()
    @Provides fun provideSessionDao(db: NeuralBurnDatabase): SessionDao = db.sessionDao()
    @Provides fun provideUserProfileDao(db: NeuralBurnDatabase): UserProfileDao = db.userProfileDao()
    @Provides fun provideShownDatasetDao(db: NeuralBurnDatabase): ShownDatasetDao = db.shownDatasetDao()
}
