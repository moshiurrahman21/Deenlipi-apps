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
        SavingsDepositEntity::class
    ],
    version = 2,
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

        fun getInstance(context: Context): DinlipiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DinlipiDatabase::class.java,
                    "dinlipi_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    // Note: Destructive migration is strictly forbidden to preserve user data
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
