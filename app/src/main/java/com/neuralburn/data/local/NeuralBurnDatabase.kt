package com.neuralburn.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.neuralburn.data.local.dao.DatasetDao
import com.neuralburn.data.local.dao.SessionDao
import com.neuralburn.data.local.dao.ShownDatasetDao
import com.neuralburn.data.local.dao.UserProfileDao
import com.neuralburn.data.local.entity.DatasetEntity
import com.neuralburn.data.local.entity.QuestionEntity
import com.neuralburn.data.local.entity.ShownDatasetEntity
import com.neuralburn.data.local.entity.UserProfileEntity
import com.neuralburn.data.local.entity.UserSessionEntity

@Database(
    entities = [
        DatasetEntity::class,
        QuestionEntity::class,
        UserSessionEntity::class,
        UserProfileEntity::class,
        ShownDatasetEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class NeuralBurnDatabase : RoomDatabase() {
    abstract fun datasetDao(): DatasetDao
    abstract fun sessionDao(): SessionDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun shownDatasetDao(): ShownDatasetDao

    companion object {
        const val NAME = "neuralburn.db"

        /**
         * Migration scaffold. Bump the @Database version and add a Migration to
         * [ALL_MIGRATIONS] for each schema change instead of relying on
         * destructive fallback.
         *
         * Example for a future v1 → v2:
         *
         * val MIGRATION_1_2 = object : Migration(1, 2) {
         *     override fun migrate(db: SupportSQLiteDatabase) {
         *         db.execSQL("ALTER TABLE datasets ADD COLUMN authorId TEXT")
         *     }
         * }
         */
        val ALL_MIGRATIONS: Array<Migration> = arrayOf(
            // No migrations yet — v1 is the initial schema.
        )

        @Suppress("unused")
        private val MIGRATION_EXAMPLE_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Placeholder showing the intended pattern; not wired up at v1.
            }
        }
    }
}
