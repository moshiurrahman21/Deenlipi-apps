package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AppSettingsEntity::class,
        DeedEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        GoalEntity::class,
        TaskEntity::class,
        RoutineEntity::class,
        RoutineLogEntity::class,
        ReviewEntity::class,
        SavingsGoalEntity::class,
        SavingsDepositEntity::class,
        PrayerRecordEntity::class,
        SunnahRecordEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class DinlipiDatabase : RoomDatabase() {
    abstract fun dao(): DinlipiDao

    companion object {
        @Volatile
        private var INSTANCE: DinlipiDatabase? = null

        /**
         * Migration from version 1 to 2.
         * Safe migration strategy adding darkThemeEnabled to app_settings ensuring existing user data is NEVER deleted.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN darkThemeEnabled INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * Migration from version 2 to 3.
         * Safe migration adding prayer_records and sunnah_records tables with unique constraints.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `prayer_records` (
                        `id` TEXT NOT NULL,
                        `date` TEXT NOT NULL,
                        `prayerKey` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `isJamaat` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_prayer_records_date_prayerKey` 
                    ON `prayer_records` (`date`, `prayerKey`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_prayer_records_date` 
                    ON `prayer_records` (`date`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sunnah_records` (
                        `id` TEXT NOT NULL,
                        `date` TEXT NOT NULL,
                        `sunnahKey` TEXT NOT NULL,
                        `completed` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_sunnah_records_date_sunnahKey` 
                    ON `sunnah_records` (`date`, `sunnahKey`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_sunnah_records_date` 
                    ON `sunnah_records` (`date`)
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): DinlipiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DinlipiDatabase::class.java,
                    "dinlipi_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    // Note: Destructive migration is strictly forbidden to preserve user data
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
