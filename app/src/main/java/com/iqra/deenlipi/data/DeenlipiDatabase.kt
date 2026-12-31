package com.iqra.deenlipi.data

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
        SunnahRecordEntity::class,
        QuranBookmarkEntity::class,
        QuranHistoryEntity::class,
        QuranLastReadEntity::class,
        QuranGoalEntity::class,
        AfterPrayerAmalLogEntity::class,
        DhikrEntity::class,
        TasbihSessionEntity::class,
        MorningEveningAdhkarLogEntity::class,
        FocusSessionEntity::class,
        ActiveFocusSessionEntity::class,
        QuranDailyAyahProgressEntity::class,
        FavoriteDuaEntity::class,
        RamadanDayLogEntity::class,
        AcademyProgressEntity::class,
        BarakahTransactionEntity::class,
        QarzHasanaEntity::class,
        InterestPurificationEntity::class,
        DawahCampaignEntity::class,
        RijalulFajrChildEntity::class,
        RijalulFajrAttendanceEntity::class,
        DawahContactEntity::class,
        DawahDailyChecklistEntity::class,
        MosqueSettingsEntity::class,
        LocalAttendanceEntity::class,
        SyncQueueEntity::class
    ],
    version = 25,
    exportSchema = true
)
abstract class DeenlipiDatabase : RoomDatabase() {
    abstract fun dao(): DeenlipiDao

    companion object {
        @Volatile
        private var INSTANCE: DeenlipiDatabase? = null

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

        /**
         * Migration from version 3 to 4.
         * Safe migration adding quran_bookmarks, quran_history, quran_last_read, and quran_goals tables.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quran_bookmarks` (
                        `id` TEXT NOT NULL,
                        `surahNumber` INTEGER NOT NULL,
                        `ayahNumber` INTEGER NOT NULL,
                        `surahNameBn` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_quran_bookmarks_surahNumber_ayahNumber` 
                    ON `quran_bookmarks` (`surahNumber`, `ayahNumber`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quran_history` (
                        `id` TEXT NOT NULL,
                        `surahNumber` INTEGER NOT NULL,
                        `ayahNumber` INTEGER NOT NULL,
                        `surahNameBn` TEXT NOT NULL,
                        `readAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_quran_history_readAt` 
                    ON `quran_history` (`readAt`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quran_last_read` (
                        `id` TEXT NOT NULL,
                        `surahNumber` INTEGER NOT NULL,
                        `ayahNumber` INTEGER NOT NULL,
                        `surahNameBn` TEXT NOT NULL,
                        `surahNameAr` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quran_goals` (
                        `id` TEXT NOT NULL,
                        `dailyTargetAyahs` INTEGER NOT NULL,
                        `khatamTargetDays` INTEGER NOT NULL,
                        `khatamStartDate` TEXT NOT NULL,
                        `arabicFontSize` REAL NOT NULL,
                        `bengaliFontSize` REAL NOT NULL,
                        `showTranslation` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Migration from version 4 to 5.
         * Safe migration adding note to prayer_records, notification columns to app_settings,
         * and after_prayer_amal_logs table.
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `prayer_records` ADD COLUMN `note` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `prayerNotifEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `prayerPrepNotifEnabled` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `prayerPrepMinutesBefore` INTEGER NOT NULL DEFAULT 15")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `morningAmalNotifEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `eveningAmalNotifEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `after_prayer_amal_logs` (
                        `id` TEXT NOT NULL,
                        `date` TEXT NOT NULL,
                        `prayerKey` TEXT NOT NULL,
                        `amalId` TEXT NOT NULL,
                        `completed` INTEGER NOT NULL,
                        `count` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_after_prayer_amal_logs_date_prayerKey_amalId` 
                    ON `after_prayer_amal_logs` (`date`, `prayerKey`, `amalId`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_after_prayer_amal_logs_date_prayerKey` 
                    ON `after_prayer_amal_logs` (`date`, `prayerKey`)
                    """.trimIndent()
                )
            }
        }

        /**
         * Migration from version 5 to 6 (Sprint 2.4).
         * Safe migration adding dhikrs, tasbih_sessions, and morning_evening_adhkar_logs tables.
         */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `dhikrs` (
                        `id` TEXT NOT NULL,
                        `nameBn` TEXT NOT NULL,
                        `arabicText` TEXT NOT NULL,
                        `pronunciationBn` TEXT NOT NULL,
                        `meaningBn` TEXT NOT NULL,
                        `targetCount` INTEGER NOT NULL,
                        `currentCount` INTEGER NOT NULL,
                        `isCustom` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tasbih_sessions` (
                        `id` TEXT NOT NULL,
                        `dhikrId` TEXT NOT NULL,
                        `dhikrNameBn` TEXT NOT NULL,
                        `date` TEXT NOT NULL,
                        `count` INTEGER NOT NULL,
                        `target` INTEGER NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_tasbih_sessions_dhikrId` 
                    ON `tasbih_sessions` (`dhikrId`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_tasbih_sessions_date` 
                    ON `tasbih_sessions` (`date`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `morning_evening_adhkar_logs` (
                        `id` TEXT NOT NULL,
                        `date` TEXT NOT NULL,
                        `period` TEXT NOT NULL,
                        `adhkarId` TEXT NOT NULL,
                        `completed` INTEGER NOT NULL,
                        `completedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_morning_evening_adhkar_logs_date_period_adhkarId` 
                    ON `morning_evening_adhkar_logs` (`date`, `period`, `adhkarId`)
                    """.trimIndent()
                )
            }
        }

        /**
         * Migration from version 6 to 7 (Sprint 2.5).
         * Safe non-destructive migration adding garden_plants, garden_activities,
         * and garden preference columns on app_settings.
         */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `gardenAnimationEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `gardenReminderEnabled` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `preferredGarden` TEXT NOT NULL DEFAULT 'JANNAH'")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `garden_plants` (
                        `id` TEXT NOT NULL,
                        `gardenType` TEXT NOT NULL,
                        `plantType` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `relatedDhikrId` TEXT,
                        `totalActionsCount` INTEGER NOT NULL,
                        `growthStage` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_garden_plants_gardenType` 
                    ON `garden_plants` (`gardenType`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_garden_plants_category` 
                    ON `garden_plants` (`category`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_garden_plants_relatedDhikrId` 
                    ON `garden_plants` (`relatedDhikrId`)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `garden_activities` (
                        `id` TEXT NOT NULL,
                        `gardenType` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `activityType` TEXT NOT NULL,
                        `relatedActivityId` TEXT,
                        `activityDate` TEXT NOT NULL,
                        `activityCount` INTEGER NOT NULL,
                        `dedupKey` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_garden_activities_gardenType_activityDate` 
                    ON `garden_activities` (`gardenType`, `activityDate`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_garden_activities_category` 
                    ON `garden_activities` (`category`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_garden_activities_dedupKey` 
                    ON `garden_activities` (`dedupKey`)
                    """.trimIndent()
                )
            }
        }

        /**
         * Migration from version 7 to 8 (Sprint 2.6 — Focus & Deep Work System).
         * Safe non-destructive migration adding focus settings columns, focus_sessions, and active_focus_session.
         */
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `focusDailyGoalMinutes` INTEGER NOT NULL DEFAULT 60")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `focusCompletionNotifEnabled` INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `focus_sessions` (
                        `id` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `topicTitle` TEXT NOT NULL,
                        `relatedSurahNumber` INTEGER,
                        `relatedAyahNumber` INTEGER,
                        `relatedTaskId` TEXT,
                        `plannedDurationMinutes` INTEGER NOT NULL,
                        `actualDurationSeconds` INTEGER NOT NULL,
                        `startedAtMillis` INTEGER NOT NULL,
                        `endedAtMillis` INTEGER NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `reflectionNote` TEXT NOT NULL,
                        `dedupKey` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_focus_sessions_dateKey_status` 
                    ON `focus_sessions` (`dateKey`, `status`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_focus_sessions_category` 
                    ON `focus_sessions` (`category`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_focus_sessions_endedAtMillis` 
                    ON `focus_sessions` (`endedAtMillis`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_focus_sessions_dedupKey` 
                    ON `focus_sessions` (`dedupKey`)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `active_focus_session` (
                        `id` TEXT NOT NULL,
                        `sessionUuid` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `topicTitle` TEXT NOT NULL,
                        `relatedSurahNumber` INTEGER,
                        `relatedAyahNumber` INTEGER,
                        `relatedTaskId` TEXT,
                        `plannedDurationSeconds` INTEGER NOT NULL,
                        `accumulatedElapsedMs` INTEGER NOT NULL,
                        `segmentStartWallMs` INTEGER,
                        `segmentStartElapsedMs` INTEGER,
                        `startedAtMillis` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Migration from version 8 to 9 (Sprint 2.7 — Digital Wellbeing, Smart Pomodoro & Unique Quran Ayah Progress).
         */
        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `wellbeingEnabled` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `wellbeingDailyLimitMinutes` INTEGER NOT NULL DEFAULT 180")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `wellbeingLimitReminderEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `wellbeingLastLimitNotifiedDate` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `wellbeingBannerDismissedDate` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `pomodoroEnabled` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `pomodoroFocusMinutes` INTEGER NOT NULL DEFAULT 25")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `pomodoroShortBreakMinutes` INTEGER NOT NULL DEFAULT 5")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `pomodoroLongBreakMinutes` INTEGER NOT NULL DEFAULT 15")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `pomodoroSessionsBeforeLongBreak` INTEGER NOT NULL DEFAULT 4")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `pomodoroAutoStartBreak` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `pomodoroSoundEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `pomodoroVibrationEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `pomodoroBreakReminderEnabled` INTEGER NOT NULL DEFAULT 1")

                db.execSQL("ALTER TABLE `active_focus_session` ADD COLUMN `sessionPhase` TEXT NOT NULL DEFAULT 'FOCUS'")
                db.execSQL("ALTER TABLE `active_focus_session` ADD COLUMN `pomodoroCycleCount` INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quran_daily_ayah_progress` (
                        `id` TEXT NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `surahNumber` INTEGER NOT NULL,
                        `ayahNumber` INTEGER NOT NULL,
                        `progressType` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS `index_quran_daily_ayah_progress_dateKey_surahNumber_ayahNumber_progressType` 
                    ON `quran_daily_ayah_progress` (`dateKey`, `surahNumber`, `ayahNumber`, `progressType`)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_quran_daily_ayah_progress_dateKey_progressType` 
                    ON `quran_daily_ayah_progress` (`dateKey`, `progressType`)
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `tasbihCompletionSoundEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `quranArabicFontStyle` TEXT NOT NULL DEFAULT 'UTHMANI'")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `lastAudioType` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `lastAudioTrackId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `lastAudioReciterId` TEXT NOT NULL DEFAULT 'alafasy'")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `lastAudioSurahNumber` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `lastAudioPositionMs` INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `useGpsCoordinates` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `gpsLatitude` REAL")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `gpsLongitude` REAL")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `habits` ADD COLUMN `sourceDuaId` TEXT")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_habits_sourceDuaId` ON `habits` (`sourceDuaId`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `favorite_duas` (
                        `duaId` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`duaId`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `ramadanModeEnabled` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `ramadanHijriDayOffset` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ramadan_day_logs` (
                        `dateKey` TEXT NOT NULL,
                        `ramadanDayNumber` INTEGER,
                        `fastingCompleted` INTEGER NOT NULL DEFAULT 0,
                        `sehriHad` INTEGER NOT NULL DEFAULT 0,
                        `iftarSupplicated` INTEGER NOT NULL DEFAULT 0,
                        `taraweehRakat` INTEGER NOT NULL DEFAULT 0,
                        `tahajjudDone` INTEGER NOT NULL DEFAULT 0,
                        `charityDone` INTEGER NOT NULL DEFAULT 0,
                        `quranJuzCompleted` INTEGER NOT NULL DEFAULT 0,
                        `note` TEXT NOT NULL DEFAULT '',
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`dateKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `reviews` ADD COLUMN `moodLevel` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `reviews` ADD COLUMN `gratitudeNote` TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `academy_progress` (
                        `lessonId` TEXT NOT NULL,
                        `unitId` TEXT NOT NULL,
                        `isUnlocked` INTEGER NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `scorePercent` INTEGER NOT NULL,
                        `xpEarned` INTEGER NOT NULL,
                        `completedAtMillis` INTEGER NOT NULL,
                        `nextReviewAtMillis` INTEGER NOT NULL,
                        `repetitionsCount` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`lessonId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_academy_progress_unitId` ON `academy_progress` (`unitId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_academy_progress_isCompleted` ON `academy_progress` (`isCompleted`)")
            }
        }

        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `taskCompletionSoundEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `quizFeedbackSoundEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `quizSpokenAlhamdulillahEnabled` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `quizFeedbackHapticEnabled` INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `barakah_transactions` (
                        `id` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `categoryTag` TEXT NOT NULL,
                        `iconEmoji` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `isUnnecessary` INTEGER NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_barakah_transactions_dateKey` ON `barakah_transactions` (`dateKey`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_barakah_transactions_type` ON `barakah_transactions` (`type`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `qarz_hasana_entries` (
                        `id` TEXT NOT NULL,
                        `personName` TEXT NOT NULL,
                        `direction` TEXT NOT NULL,
                        `totalAmount` REAL NOT NULL,
                        `paidAmount` REAL NOT NULL,
                        `dueDateText` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `settled` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_qarz_hasana_entries_direction_settled` ON `qarz_hasana_entries` (`direction`, `settled`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `interest_purifications` (
                        `id` TEXT NOT NULL,
                        `sourceTitle` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `cleared` INTEGER NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_interest_purifications_cleared` ON `interest_purifications` (`cleared`)")
            }
        }

        /**
         * Migration from version 17 to 18:
         * Drops retired legacy garden_plants and garden_activities tables cleanly to remove unused background data.
         */
        val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `garden_plants`")
                db.execSQL("DROP TABLE IF EXISTS `garden_activities`")
            }
        }

        /**
         * Migration from version 18 to 19:
         * Adds persistent local profile avatar image path inside app_settings without clearing existing data.
         */
        val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `app_settings` ADD COLUMN `profileAvatarPath` TEXT NOT NULL DEFAULT ''")
            }
        }

        /**
         * Migration from version 19 to 20:
         * Adds persistent Dawah Outreach CRM, Campaigns, Daily Checklists, and Rijalul Fajr Youth tables
         * without clearing any existing user data.
         */
        val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `dawah_campaigns` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `campaignType` TEXT NOT NULL,
                        `mosqueOrArea` TEXT NOT NULL,
                        `targetDays` INTEGER NOT NULL,
                        `dailyDawahTarget` INTEGER NOT NULL,
                        `rewardSummary` TEXT NOT NULL,
                        `sponsorNote` TEXT NOT NULL,
                        `startDateKey` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_dawah_campaigns_isActive` ON `dawah_campaigns` (`isActive`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `rijalul_fajr_children` (
                        `id` TEXT NOT NULL,
                        `campaignId` TEXT NOT NULL,
                        `childName` TEXT NOT NULL,
                        `ageYears` INTEGER NOT NULL,
                        `guardianNameAndArea` TEXT NOT NULL,
                        `guardianPhone` TEXT NOT NULL,
                        `fajrBuddyName` TEXT NOT NULL,
                        `goalDays` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_rijalul_fajr_children_campaignId` ON `rijalul_fajr_children` (`campaignId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `rijalul_fajr_attendance` (
                        `id` TEXT NOT NULL,
                        `childId` TEXT NOT NULL,
                        `campaignId` TEXT NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `morningSnackGiven` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_rijalul_fajr_attendance_childId_dateKey` ON `rijalul_fajr_attendance` (`childId`, `dateKey`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_rijalul_fajr_attendance_dateKey` ON `rijalul_fajr_attendance` (`dateKey`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_rijalul_fajr_attendance_campaignId` ON `rijalul_fajr_attendance` (`campaignId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `dawah_contacts` (
                        `id` TEXT NOT NULL,
                        `campaignId` TEXT NOT NULL,
                        `personName` TEXT NOT NULL,
                        `relationOrArea` TEXT NOT NULL,
                        `dawahTopic` TEXT NOT NULL,
                        `stage` TEXT NOT NULL,
                        `followUpDateKey` TEXT NOT NULL,
                        `lastContactDateKey` TEXT NOT NULL,
                        `createdDateKey` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_dawah_contacts_stage` ON `dawah_contacts` (`stage`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_dawah_contacts_createdDateKey` ON `dawah_contacts` (`createdDateKey`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `dawah_daily_checklists` (
                        `id` TEXT NOT NULL,
                        `campaignId` TEXT NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `itemId` TEXT NOT NULL,
                        `completed` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_dawah_daily_checklists_campaignId_dateKey_itemId` ON `dawah_daily_checklists` (`campaignId`, `dateKey`, `itemId`)")
            }
        }

        val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `rijalul_fajr_children` ADD COLUMN `photoPath` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `dawah_contacts` ADD COLUMN `guardianName` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `dawah_contacts` ADD COLUMN `phoneNumber` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `dawah_contacts` ADD COLUMN `inviteTargetCount` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `dawah_contacts` ADD COLUMN `outreachCount` INTEGER NOT NULL DEFAULT 1")
            }
        }

        val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `rijalul_fajr_children` ADD COLUMN `priorCompletedDays` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `rijalul_fajr_children` ADD COLUMN `dawahTargetCount` INTEGER NOT NULL DEFAULT 5")
                db.execSQL("ALTER TABLE `dawah_contacts` ADD COLUMN `inviterChildId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_dawah_contacts_inviterChildId` ON `dawah_contacts` (`inviterChildId`)")
            }
        }

        val MIGRATION_22_23 = object : Migration(22, 23) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mosque_settings` (
                        `id` TEXT NOT NULL,
                        `mosqueName` TEXT NOT NULL,
                        `district` TEXT NOT NULL,
                        `joinCode` TEXT NOT NULL,
                        `fajrJamaatTime` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_23_24 = object : Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `local_attendance` (
                        `id` TEXT NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `personId` TEXT NOT NULL,
                        `personName` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `synced` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_local_attendance_dateKey_personId` ON `local_attendance` (`dateKey`, `personId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_attendance_dateKey` ON `local_attendance` (`dateKey`)")
            }
        }

        val MIGRATION_24_25 = object : Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sync_queue` (
                        `id` TEXT NOT NULL,
                        `entityType` TEXT NOT NULL,
                        `entityId` TEXT NOT NULL,
                        `action` TEXT NOT NULL,
                        `payload` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `retryCount` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_sync_queue_status` ON `sync_queue` (`status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_sync_queue_createdAt` ON `sync_queue` (`createdAt`)")
            }
        }

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10,
            MIGRATION_10_11,
            MIGRATION_11_12,
            MIGRATION_12_13,
            MIGRATION_13_14,
            MIGRATION_14_15,
            MIGRATION_15_16,
            MIGRATION_16_17,
            MIGRATION_17_18,
            MIGRATION_18_19,
            MIGRATION_19_20,
            MIGRATION_20_21,
            MIGRATION_21_22,
            MIGRATION_22_23,
            MIGRATION_23_24,
            MIGRATION_24_25
        )

        fun getInstance(context: Context): DeenlipiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DeenlipiDatabase::class.java,
                    "deenlipi_local.db"
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    // Note: Destructive migration is strictly forbidden to preserve user data
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
