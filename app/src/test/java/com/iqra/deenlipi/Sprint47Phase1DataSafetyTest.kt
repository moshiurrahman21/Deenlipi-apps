package com.iqra.deenlipi

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.LocalAttendanceEntity
import com.iqra.deenlipi.data.MosqueSettingsEntity
import com.iqra.deenlipi.data.SyncQueueEntity
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.MosqueCloudRepository
import com.iqra.deenlipi.services.NetworkConnectivityObserver
import com.iqra.deenlipi.workers.SyncWorker
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint47Phase1DataSafetyTest {

    @Test
    fun roomMigration_22to25_preservesExistingDataAndCreatesMosqueSyncTables() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "sprint47_mig_22_25_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        try {
            val schemaFile = listOf(
                java.io.File("schemas/com.iqra.deenlipi.data.DeenlipiDatabase/22.json"),
                java.io.File("app/schemas/com.iqra.deenlipi.data.DeenlipiDatabase/22.json")
            ).firstOrNull { it.exists() } ?: error("22.json schema file not found")
            val schemaRoot = org.json.JSONObject(schemaFile.readText()).getJSONObject("database")
            val entitiesJson = schemaRoot.getJSONArray("entities")

            val v22Helper = object : SQLiteOpenHelper(context, dbName, null, 22) {
                override fun onCreate(db: SQLiteDatabase) {
                    for (i in 0 until entitiesJson.length()) {
                        val ent = entitiesJson.getJSONObject(i)
                        val tableName = ent.getString("tableName")
                        val createSql = ent.getString("createSql").replace("\${TABLE_NAME}", tableName)
                        db.execSQL(createSql)
                        val indices = ent.optJSONArray("indices") ?: continue
                        for (j in 0 until indices.length()) {
                            val idxSql = indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", tableName)
                            db.execSQL(idxSql)
                        }
                    }
                    db.execSQL("INSERT INTO `app_settings` (`id`, `userName`, `onboardingCompleted`, `districtId`, `calculationMethod`, `asrMethod`, `fajrOffsetMin`, `dhuhrOffsetMin`, `asrOffsetMin`, `maghribOffsetMin`, `ishaOffsetMin`, `reminderEnabled`, `reminderEveryMin`, `systemNotifEnabled`, `inAppOverlayEnabled`, `quietStart`, `quietEnd`, `dailyReminderCap`, `remindersSentTodayDate`, `remindersSentTodayCount`, `dismissedBannerDate`, `shareIncludeName`, `challengeTitle`, `challengeHabitId`, `challengeDays`, `challengeStartDate`, `tasbihCount`, `tasbihTarget`, `tasbihPhrase`, `tasbihVibration`, `darkThemeEnabled`, `prayerNotifEnabled`, `prayerPrepNotifEnabled`, `prayerPrepMinutesBefore`, `morningAmalNotifEnabled`, `eveningAmalNotifEnabled`, `gardenAnimationEnabled`, `gardenReminderEnabled`, `preferredGarden`, `focusDailyGoalMinutes`, `focusCompletionNotifEnabled`, `wellbeingEnabled`, `wellbeingDailyLimitMinutes`, `wellbeingLimitReminderEnabled`, `wellbeingLastLimitNotifiedDate`, `wellbeingBannerDismissedDate`, `pomodoroEnabled`, `pomodoroFocusMinutes`, `pomodoroShortBreakMinutes`, `pomodoroLongBreakMinutes`, `pomodoroSessionsBeforeLongBreak`, `pomodoroAutoStartBreak`, `pomodoroSoundEnabled`, `pomodoroVibrationEnabled`, `pomodoroBreakReminderEnabled`, `tasbihCompletionSoundEnabled`, `taskCompletionSoundEnabled`, `quizFeedbackSoundEnabled`, `quizSpokenAlhamdulillahEnabled`, `quizFeedbackHapticEnabled`, `quranArabicFontStyle`, `lastAudioType`, `lastAudioTrackId`, `lastAudioReciterId`, `lastAudioSurahNumber`, `lastAudioPositionMs`, `useGpsCoordinates`, `gpsLatitude`, `gpsLongitude`, `ramadanModeEnabled`, `ramadanHijriDayOffset`, `profileAvatarPath`, `createdAt`, `updatedAt`) VALUES ('default_settings', 'সাইফুল্লাহ', 1, 'dhaka', 'KARACHI', 'HANAFI', 0, 0, 0, 0, 0, 1, 30, 1, 1, '22:00', '05:00', 3, '', 0, '', 1, '', '', 7, '', 0, 33, 'সুবহানাল্লাহ', 1, 0, 1, 0, 15, 1, 1, 0, 0, 'JANNAH', 60, 1, 0, 180, 1, '', '', 0, 25, 5, 15, 4, 0, 1, 1, 1, 1, 1, 1, 1, 1, 'INDOPAK', '', '', 'alafasy', 1, 0, 0, NULL, NULL, 0, 0, '', 1000, 1000)")
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }
            v22Helper.writableDatabase.close()

            val db = Room.databaseBuilder(context, DeenlipiDatabase::class.java, dbName)
                .addMigrations(*DeenlipiDatabase.ALL_MIGRATIONS)
                .allowMainThreadQueries()
                .build()

            try {
                val dao = db.dao()
                assertEquals(25, db.openHelper.readableDatabase.version)
                val settings = dao.getSettingsOnce()
                assertNotNull(settings)
                assertEquals("সাইফুল্লাহ", settings?.userName)

                dao.upsertMosqueSettings(MosqueSettingsEntity(mosqueName = "নূর মসজিদ", joinCode = "NMR102"))
                dao.upsertLocalAttendance(
                    LocalAttendanceEntity(dateKey = "2026-12-13", personId = "DL1042", personName = "তারেক", status = "PRESENT")
                )
                dao.upsertSyncQueue(
                    SyncQueueEntity(entityType = "mosqueCheckin", entityId = "2026-12-13_DL1042", payload = "{}")
                )

                assertEquals("নূর মসজিদ", dao.getMosqueSettingsOnce()?.mosqueName)
                assertEquals(1, dao.getAllLocalAttendanceOnce().size)
                assertEquals(1, dao.getPendingSyncQueueOnce().size)
            } finally {
                db.close()
            }
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun backupRestore_preservesMosqueSettingsLocalAttendanceAndPendingSyncQueue() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = db.dao()
            dao.upsertSettings(AppSettingsEntity(userName = "হাসিব"))
            dao.upsertMosqueSettings(MosqueSettingsEntity(mosqueName = "বায়তুল করিম", joinCode = "BKM402"))
            dao.upsertLocalAttendance(
                LocalAttendanceEntity(
                    id = "2026-12-13_DL2001",
                    dateKey = "2026-12-13",
                    personId = "DL2001",
                    personName = "আদনান",
                    status = "PRESENT",
                    synced = false
                )
            )
            dao.upsertSyncQueue(
                SyncQueueEntity(
                    id = "sync_1",
                    entityType = SyncWorker.ENTITY_MOSQUE_CHECKIN,
                    entityId = "2026-12-13_DL2001",
                    payload = "{\"mosqueId\":\"BKM402\",\"dateKey\":\"2026-12-13\",\"memberUid\":\"DL2001\"}",
                    status = SyncWorker.STATUS_PENDING
                )
            )

            val json = BackupRestoreService.exportBackupJson(dao)
            val preview = BackupRestoreService.validateAndPreviewBackup(json).getOrThrow()
            assertEquals(AppConfig.BACKUP_SCHEMA_VERSION, preview.payload.schemaVersion)
            assertEquals("বায়তুল করিম", preview.payload.mosqueSettings?.mosqueName)
            assertEquals(1, preview.payload.localAttendance.size)
            assertEquals(1, preview.payload.syncQueue.size)

            // Simulate legacy v15 backup restore: MUST NOT delete existing mosque_settings, local_attendance, or PENDING sync_queue
            val legacyV15Payload = preview.payload.copy(
                schemaVersion = 15,
                mosqueSettings = null,
                localAttendance = emptyList(),
                syncQueue = emptyList()
            )
            BackupRestoreService.applyRestore(dao, legacyV15Payload)

            assertEquals("বায়তুল করিম", dao.getMosqueSettingsOnce()?.mosqueName)
            assertEquals(1, dao.getAllLocalAttendanceOnce().size)
            assertEquals(1, dao.getPendingSyncQueueOnce().size)

            // Full v16 restore also round-trips cleanly
            BackupRestoreService.applyRestore(dao, preview.payload)
            assertEquals("বায়তুল করিম", dao.getMosqueSettingsOnce()?.mosqueName)
            assertEquals("আদনান", dao.getAllLocalAttendanceOnce().first().personName)
            assertEquals("sync_1", dao.getAllSyncQueueOnce().first().id)
        } finally {
            db.close()
        }
    }

    @Test
    fun syncWorkerPayloadParser_andPinHashing_behaveSafely() {
        val queued = SyncWorker.enqueueCheckinSync(
            context = ApplicationProvider.getApplicationContext(),
            mosqueCode = "bkm402",
            dateKey = "2026-12-13",
            memberUid = "DL4829",
            status = "PRESENT",
            isStaffAction = true,
            submittedByUid = "auth_abc"
        )
        val parsed = SyncWorker.parsePayloadMap(queued.payload)
        assertEquals("BKM402", parsed["mosqueId"])
        assertEquals("2026-12-13", parsed["dateKey"])
        assertEquals("DL4829", parsed["memberUid"])
        assertEquals(true, parsed["isStaffAction"])

        val h1 = MosqueCloudRepository.hashPinVerifier("BKM402", "DL4829", "4321")
        val h2 = MosqueCloudRepository.hashPinVerifier("bkm402", "dl4829", "4321")
        val hWrong = MosqueCloudRepository.hashPinVerifier("BKM402", "DL4829", "9999")
        assertEquals(64, h1.length)
        assertEquals(h1, h2)
        assertNotEquals(h1, hWrong)

        assertFalse(NetworkConnectivityObserver.hasValidatedInternetCapabilities(null))
    }
}
