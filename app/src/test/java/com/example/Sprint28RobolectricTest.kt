package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.config.AppConfig
import com.example.data.AppSettingsEntity
import com.example.data.DhikrEntity
import com.example.data.DinlipiDatabase
import com.example.data.RoutineEntity
import com.example.services.AudioContentType
import com.example.services.AudioPlaybackUiState
import com.example.services.BackupRestoreService
import com.example.services.DinlipiAudioCatalog
import com.example.services.GrowthStage
import com.example.services.IslamicInspirationShareService
import com.example.services.JannahGardenService
import com.example.services.JannahPlantDisplayState
import com.example.services.ShareCardTemplate
import com.example.state.DinlipiUiState
import com.example.ui.components.DinlipiDatePickerField
import com.example.ui.components.DinlipiTimePickerField
import com.example.ui.screens.AmalScreen
import com.example.ui.screens.AudioLibraryScreen
import com.example.ui.screens.DigitalTasbihScreen
import com.example.ui.screens.GardenScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MiniAudioPlayerBar
import com.example.ui.screens.MyLifeScreen
import com.example.ui.theme.DinlipiTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint28RobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun roomMigration_9to10_preservesDataAndAppliesAudioTypographyDefaults() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "sprint28_mig_9_10_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        try {
            val v7Helper = object : SQLiteOpenHelper(context, dbName, null, 7) {
                override fun onCreate(db: SQLiteDatabase) {
                    db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` TEXT NOT NULL, `userName` TEXT NOT NULL, `onboardingCompleted` INTEGER NOT NULL, `districtId` TEXT NOT NULL, `calculationMethod` TEXT NOT NULL, `asrMethod` TEXT NOT NULL, `fajrOffsetMin` INTEGER NOT NULL, `dhuhrOffsetMin` INTEGER NOT NULL, `asrOffsetMin` INTEGER NOT NULL, `maghribOffsetMin` INTEGER NOT NULL, `ishaOffsetMin` INTEGER NOT NULL, `reminderEnabled` INTEGER NOT NULL, `reminderEveryMin` INTEGER NOT NULL, `systemNotifEnabled` INTEGER NOT NULL, `inAppOverlayEnabled` INTEGER NOT NULL, `quietStart` TEXT NOT NULL, `quietEnd` TEXT NOT NULL, `dailyReminderCap` INTEGER NOT NULL, `remindersSentTodayDate` TEXT NOT NULL, `remindersSentTodayCount` INTEGER NOT NULL, `dismissedBannerDate` TEXT NOT NULL, `shareIncludeName` INTEGER NOT NULL, `challengeTitle` TEXT NOT NULL, `challengeHabitId` TEXT NOT NULL, `challengeDays` INTEGER NOT NULL, `challengeStartDate` TEXT NOT NULL, `tasbihCount` INTEGER NOT NULL, `tasbihTarget` INTEGER NOT NULL, `tasbihPhrase` TEXT NOT NULL, `tasbihVibration` INTEGER NOT NULL, `darkThemeEnabled` INTEGER NOT NULL, `prayerNotifEnabled` INTEGER NOT NULL, `prayerPrepNotifEnabled` INTEGER NOT NULL, `prayerPrepMinutesBefore` INTEGER NOT NULL, `morningAmalNotifEnabled` INTEGER NOT NULL, `eveningAmalNotifEnabled` INTEGER NOT NULL, `gardenAnimationEnabled` INTEGER NOT NULL, `gardenReminderEnabled` INTEGER NOT NULL, `preferredGarden` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `deeds` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `type` TEXT NOT NULL, `title` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_deeds_date_type` ON `deeds` (`date`, `type`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `habits` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `dailyTarget` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, `archived` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `habit_logs` (`id` TEXT NOT NULL, `habitId` TEXT NOT NULL, `date` TEXT NOT NULL, `count` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_habit_logs_habitId_date` ON `habit_logs` (`habitId`, `date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `goals` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `deadline` TEXT NOT NULL, `manualProgress` INTEGER NOT NULL, `done` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `tasks` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `deadline` TEXT NOT NULL, `priority` TEXT NOT NULL, `category` TEXT NOT NULL, `goalId` TEXT, `done` INTEGER NOT NULL, `doneAt` INTEGER, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_deadline` ON `tasks` (`deadline`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_goalId` ON `tasks` (`goalId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `routines` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `startTime` TEXT NOT NULL, `endTime` TEXT NOT NULL, `daysOfWeek` TEXT NOT NULL, `reminderEnabled` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `routine_logs` (`id` TEXT NOT NULL, `routineId` TEXT NOT NULL, `date` TEXT NOT NULL, `completed` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_routine_logs_routineId_date` ON `routine_logs` (`routineId`, `date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `reviews` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `goodDone` TEXT NOT NULL, `toCorrect` TEXT NOT NULL, `timeUsedProperly` TEXT NOT NULL, `importantTasksFinished` TEXT NOT NULL, `improveTomorrow` TEXT NOT NULL, `privateNote` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_reviews_date` ON `reviews` (`date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `savings_goals` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `targetAmount` REAL NOT NULL, `deadline` TEXT NOT NULL, `donated` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `savings_deposits` (`id` TEXT NOT NULL, `savingsGoalId` TEXT NOT NULL, `date` TEXT NOT NULL, `amount` REAL NOT NULL, `note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_savings_deposits_savingsGoalId` ON `savings_deposits` (`savingsGoalId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `prayer_records` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `prayerKey` TEXT NOT NULL, `status` TEXT NOT NULL, `isJamaat` INTEGER NOT NULL, `note` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_prayer_records_date_prayerKey` ON `prayer_records` (`date`, `prayerKey`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_prayer_records_date` ON `prayer_records` (`date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `sunnah_records` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `sunnahKey` TEXT NOT NULL, `completed` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_sunnah_records_date_sunnahKey` ON `sunnah_records` (`date`, `sunnahKey`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_sunnah_records_date` ON `sunnah_records` (`date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `quran_bookmarks` (`id` TEXT NOT NULL, `surahNumber` INTEGER NOT NULL, `ayahNumber` INTEGER NOT NULL, `surahNameBn` TEXT NOT NULL, `note` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_quran_bookmarks_surahNumber_ayahNumber` ON `quran_bookmarks` (`surahNumber`, `ayahNumber`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `quran_history` (`id` TEXT NOT NULL, `surahNumber` INTEGER NOT NULL, `ayahNumber` INTEGER NOT NULL, `surahNameBn` TEXT NOT NULL, `readAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_quran_history_readAt` ON `quran_history` (`readAt`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `quran_last_read` (`id` TEXT NOT NULL, `surahNumber` INTEGER NOT NULL, `ayahNumber` INTEGER NOT NULL, `surahNameBn` TEXT NOT NULL, `surahNameAr` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `quran_goals` (`id` TEXT NOT NULL, `dailyTargetAyahs` INTEGER NOT NULL, `khatamTargetDays` INTEGER NOT NULL, `khatamStartDate` TEXT NOT NULL, `arabicFontSize` REAL NOT NULL, `bengaliFontSize` REAL NOT NULL, `showTranslation` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `after_prayer_amal_logs` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `prayerKey` TEXT NOT NULL, `amalId` TEXT NOT NULL, `completed` INTEGER NOT NULL, `count` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_after_prayer_amal_logs_date_prayerKey_amalId` ON `after_prayer_amal_logs` (`date`, `prayerKey`, `amalId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_after_prayer_amal_logs_date_prayerKey` ON `after_prayer_amal_logs` (`date`, `prayerKey`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `dhikrs` (`id` TEXT NOT NULL, `nameBn` TEXT NOT NULL, `arabicText` TEXT NOT NULL, `pronunciationBn` TEXT NOT NULL, `meaningBn` TEXT NOT NULL, `targetCount` INTEGER NOT NULL, `currentCount` INTEGER NOT NULL, `isCustom` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `tasbih_sessions` (`id` TEXT NOT NULL, `dhikrId` TEXT NOT NULL, `dhikrNameBn` TEXT NOT NULL, `date` TEXT NOT NULL, `count` INTEGER NOT NULL, `target` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasbih_sessions_dhikrId` ON `tasbih_sessions` (`dhikrId`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasbih_sessions_date` ON `tasbih_sessions` (`date`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `morning_evening_adhkar_logs` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, `period` TEXT NOT NULL, `adhkarId` TEXT NOT NULL, `completed` INTEGER NOT NULL, `completedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_morning_evening_adhkar_logs_date_period_adhkarId` ON `morning_evening_adhkar_logs` (`date`, `period`, `adhkarId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `garden_plants` (`id` TEXT NOT NULL, `gardenType` TEXT NOT NULL, `plantType` TEXT NOT NULL, `category` TEXT NOT NULL, `title` TEXT NOT NULL, `relatedDhikrId` TEXT, `totalActionsCount` INTEGER NOT NULL, `growthStage` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `isActive` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_garden_plants_gardenType` ON `garden_plants` (`gardenType`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_garden_plants_category` ON `garden_plants` (`category`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_garden_plants_relatedDhikrId` ON `garden_plants` (`relatedDhikrId`)")
                    db.execSQL("CREATE TABLE IF NOT EXISTS `garden_activities` (`id` TEXT NOT NULL, `gardenType` TEXT NOT NULL, `category` TEXT NOT NULL, `activityType` TEXT NOT NULL, `relatedActivityId` TEXT, `activityDate` TEXT NOT NULL, `activityCount` INTEGER NOT NULL, `dedupKey` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_garden_activities_gardenType_activityDate` ON `garden_activities` (`gardenType`, `activityDate`)")
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_garden_activities_category` ON `garden_activities` (`category`)")
                    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_garden_activities_dedupKey` ON `garden_activities` (`dedupKey`)")

                    db.execSQL("INSERT INTO `app_settings` VALUES ('default_settings','ইউসুফ',1,'dhaka','KARACHI','HANAFI',0,0,0,0,0,0,30,0,1,'22:00','05:00',3,'',0,'',1,'','','7','',0,33,'সুবহানাল্লাহ',1,0,1,1,15,0,0,1,0,'JANNAH',1000,1000)")
                    db.execSQL("INSERT INTO `dhikrs` VALUES ('d_1','সুবহানাল্লাহ','سُبْحَانَ اللَّهِ','সুবহানাল্লাহ','আল্লাহ পবিত্র','33',14,0,1000,1000)")
                }

                override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }
            v7Helper.writableDatabase.close()

            val db = Room.databaseBuilder(context, DinlipiDatabase::class.java, dbName)
                .addMigrations(
                    DinlipiDatabase.MIGRATION_7_8,
                    DinlipiDatabase.MIGRATION_8_9,
                    DinlipiDatabase.MIGRATION_9_10,
                    DinlipiDatabase.MIGRATION_10_11,
                    DinlipiDatabase.MIGRATION_11_12
                )
                .allowMainThreadQueries()
                .build()

            try {
                val dao = db.dao()
                val settings = dao.getSettingsOnce()
                assertNotNull(settings)
                assertEquals("ইউসুফ", settings?.userName)
                assertEquals(true, settings?.tasbihCompletionSoundEnabled)
                assertEquals("UTHMANI", settings?.quranArabicFontStyle)
                assertEquals("alafasy", settings?.lastAudioReciterId)
                assertEquals(1, settings?.lastAudioSurahNumber)
                assertEquals(0L, settings?.lastAudioPositionMs)

                val exported = BackupRestoreService.exportBackupJson(dao)
                val preview = BackupRestoreService.validateAndPreviewBackup(exported)
                assertTrue(preview.isSuccess)
                assertEquals(AppConfig.BACKUP_SCHEMA_VERSION, preview.getOrNull()?.payload?.schemaVersion)
            } finally {
                db.close()
            }
        } finally {
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun composeUi_pickersOpenDialogsAndRenderReadableBanglaValues() {
        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(340.dp)) {
                    androidx.compose.foundation.layout.Column {
                        DinlipiDatePickerField(
                            label = "শেষ তারিখ",
                            selectedDateKey = "2026-11-11",
                            onDateSelected = {},
                            optional = true,
                            fieldTag = "test_date_picker"
                        )
                        DinlipiTimePickerField(
                            label = "শুরুর সময়",
                            selectedTime24 = "06:00",
                            onTimeSelected = {},
                            fieldTag = "test_time_picker"
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithTag("test_time_picker").assertIsDisplayed()
        composeRule.onNodeWithTag("test_date_picker").assertIsDisplayed().performClick()
        assertTrue(composeRule.onAllNodesWithText("নিশ্চিত করুন").fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun composeUi_audioLibraryAndMiniPlayerRenderTracksAttributionAndControls() {
        var playToggled = false
        var dismissed = false
        val activeState = AudioPlaybackUiState(
            hasActiveTrack = true,
            contentType = AudioContentType.QURAN_SURAH,
            trackId = "quran_alafasy_1",
            titleBn = "সূরা আল-ফাতিহা",
            subtitleBn = "শাইখ মিশারি রশিদ আল-আফাসি • সূচনা",
            attributionNoteBn = "উৎস: QuranicAudio (মুরাত্তাল)",
            surahNumber = 1,
            reciterId = "alafasy",
            isPlaying = true,
            positionMs = 15_000L,
            durationMs = 45_000L
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                AudioLibraryScreen(
                    audioState = activeState,
                    preferredReciterId = "alafasy",
                    onSelectReciter = {},
                    onPlayQuranSurah = { _, _, _ -> },
                    onPlayNasheed = {},
                    onTogglePlayPause = { playToggled = true },
                    onSeekTo = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    onOpenSurahInReader = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("active_audio_hero_card").assertIsDisplayed()
        composeRule.onNodeWithTag("audio_hero_play_pause_btn").performClick()
        assertTrue(playToggled)
        composeRule.onNodeWithTag("audio_tab_nasheed").performClick()
        val firstTrack = DinlipiAudioCatalog.NASHEED_TRACKS.first()
        composeRule.onNodeWithTag("audio_nasheed_lazy_list")
            .performScrollToNode(hasTestTag("audio_nasheed_item_${firstTrack.id}"))
        composeRule.onNodeWithTag("audio_nasheed_item_${firstTrack.id}").assertIsDisplayed()
    }

    @Test
    fun composeUi_miniAudioPlayerBar_triggersToggleAndDismiss() {
        var dismissed = false
        val state = AudioPlaybackUiState(
            hasActiveTrack = true,
            contentType = AudioContentType.ISLAMIC_NASHEED,
            trackId = DinlipiAudioCatalog.NASHEED_TRACKS.first().id,
            titleBn = DinlipiAudioCatalog.NASHEED_TRACKS.first().titleBn,
            subtitleBn = DinlipiAudioCatalog.NASHEED_TRACKS.first().artistBn,
            isPlaying = false,
            positionMs = 10_000L,
            durationMs = 180_000L
        )
        composeRule.setContent {
            DinlipiTheme(darkTheme = true) {
                MiniAudioPlayerBar(
                    audioState = state,
                    onOpenAudioLibrary = {},
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onDismiss = { dismissed = true }
                )
            }
        }
        composeRule.onNodeWithTag("mini_audio_player_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("mini_audio_close_btn").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun composeUi_tasbihSupportsSoundToggleCustomTargetAndVerifiedSuggestions() {
        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                DigitalTasbihScreen(
                    dhikrs = listOf(
                        DhikrEntity(
                            id = "d_subhan",
                            nameBn = "সুবহানাল্লাহ",
                            arabicText = "سُبْحَانَ اللَّهِ",
                            targetCount = 33,
                            currentCount = 5
                        )
                    ),
                    activeDhikrId = "d_subhan",
                    tasbihSessions = emptyList(),
                    onSelectDhikr = {},
                    onIncrementDhikr = { _, _ -> },
                    onDecrementDhikr = {},
                    onResetDhikr = { _, _ -> },
                    onSaveCustomDhikr = { _, _, _, _, _ -> },
                    onDeleteCustomDhikr = {},
                    onBack = {},
                    initialSoundEnabled = true
                )
            }
        }
        composeRule.onNodeWithTag("tasbih_sound_toggle").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tasbih_custom_target_chip").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tasbih_add_dhikr").performClick()
        composeRule.onNodeWithTag("zikr_suggestion_search_input").assertIsDisplayed()
    }

    @Test
    fun composeUi_gardenScreen_keepsVisualGardenPinnedWhileListScrolls() {
        val samplePlant = JannahPlantDisplayState(
            archetype = JannahGardenService.verifiedArchetypes.first(),
            recordedCount = 10,
            stage = GrowthStage.GROWING,
            isPlanted = true,
            lastUpdatedAt = 1000L,
            recentActivities = emptyList()
        )
        val allPlants = listOf(samplePlant) + JannahGardenService.verifiedArchetypes.drop(1).map {
            JannahPlantDisplayState(
                archetype = it,
                recordedCount = 0,
                stage = GrowthStage.DORMANT,
                isPlanted = false,
                lastUpdatedAt = null,
                recentActivities = emptyList()
            )
        }
        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                GardenScreen(
                    state = DinlipiUiState(jannahPlants = allPlants),
                    onRecordVerifiedJannahDhikr = {},
                    onUpdateSettings = {},
                    onNavigateToModule = { _, _ -> },
                    onSyncLifeSnapshot = {},
                    onShowToast = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("garden_sticky_visual_container").assertIsDisplayed()
        composeRule.onNodeWithTag("garden_canvas_card").assertIsDisplayed()
        composeRule.onNodeWithTag("garden_lazy_list")
            .performScrollToNode(hasTestTag("jannah_complete_${JannahGardenService.verifiedArchetypes.last().relatedDhikrId}"))
        // Pinned garden scene stays visible on screen even after scrolling down the list!
        composeRule.onNodeWithTag("garden_canvas_card").assertIsDisplayed()
    }

    @Test
    fun composeUi_responsiveSmall320dpLargeFont14x_darkMode_rendersAmalAndTasbihCleanly() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale = 1.4f)
            ) {
                DinlipiTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(320.dp)) {
                        AmalScreen(
                            state = DinlipiUiState(
                                dhikrs = listOf(
                                    DhikrEntity(id = "d1", nameBn = "সুবহানাল্লাহ", arabicText = "سُبْحَانَ اللَّهِ", currentCount = 12, targetCount = 33)
                                )
                            ),
                            selectedSubTab = 3,
                            onSelectSubTab = {},
                            onRecordPrayer = { _, _, _, _, _ -> },
                            onClearPrayerRecord = { _, _ -> },
                            onToggleSunnah = { _, _, _ -> },
                            onUpdateSettings = {},
                            onShowToast = {},
                            onSaveHabit = { _, _, _ -> },
                            onDeleteHabit = {},
                            onAdjustHabitCount = { _, _ -> },
                            onSelectDistrict = {},
                            onIncrementTasbih = {},
                            onResetTasbih = {},
                            onUpdateTasbihConfig = { _, _, _ -> },
                            onSaveSavingsGoal = { _, _, _, _ -> },
                            onAddSavingsDeposit = { _, _, _ -> },
                            onMarkSavingsGoalDonated = {},
                            onDeleteSavingsGoal = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithTag("amal_subtab_3").assertIsDisplayed()
        composeRule.onNodeWithTag("amal_subtab_0").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("islamic_corner_lazy_list")
            .performScrollToNode(hasTestTag("islamic_corner_audio_shortcut"))
        composeRule.onNodeWithTag("islamic_corner_audio_shortcut").assertIsDisplayed()
        composeRule.onNodeWithTag("islamic_corner_lazy_list")
            .performScrollToNode(hasTestTag("tasbih_card"))
        composeRule.onNodeWithTag("tasbih_card").assertIsDisplayed()
    }

    @Test
    fun composeUi_responsive600dpTabletLightMode_rendersHomeCountdownGardenAndShareCardBitmap() {
        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(600.dp)) {
                    HomeScreen(
                        state = DinlipiUiState(),
                        onBellClick = {},
                        onSettingsClick = {},
                        onDismissBannerToday = {},
                        onNavigateToPendingItem = {},
                        onSaveDeed = { _, _, _ -> },
                        onDeleteDeed = {},
                        onOpenShareCard = {},
                        onSelectDistrict = {},
                        onToggleTaskDone = {},
                        onGoToTasks = {},
                        onGoToPrayerTracker = {},
                        onGoToQuran = {},
                        onGoToMorningEveningAdhkar = {},
                        onGoToTasbih = {},
                        onGoToGarden = {},
                        onGoToFocus = {},
                        onQuickStartFocus = {}
                    )
                }
            }
        }
        composeRule.onNodeWithTag("home_prayer_countdown_ring").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_list")
            .performScrollToNode(hasTestTag("home_garden_shortcut_card"))
        composeRule.onNodeWithTag("home_garden_shortcut_card").assertIsDisplayed()

        // Verify share card bitmap renders cleanly with Dinlipi branding
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = IslamicInspirationShareService.renderInspirationBitmap(
            context = context,
            quote = IslamicInspirationShareService.curatedQuotes.first(),
            template = ShareCardTemplate.EMERALD_GOLD
        )
        assertEquals(1080, bitmap.width)
        assertEquals(1080, bitmap.height)
    }

    @Test
    fun composeUi_routineTimelineRendersConnectedTimelineNodesAt320dp() {
        val routines = listOf(
            RoutineEntity(id = "r1", title = "তাহাজ্জুদ ও দোয়া", startTime = "04:30", endTime = "05:00"),
            RoutineEntity(id = "r2", title = "পড়াশোনা", startTime = "09:00", endTime = "10:30")
        )
        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                Box(modifier = Modifier.width(320.dp)) {
                    MyLifeScreen(
                        state = DinlipiUiState(routines = routines, currentTime24 = "09:30"),
                        selectedSubTab = 0,
                        onSelectSubTab = {},
                        onSaveRoutine = { _, _, _, _, _, _ -> },
                        onToggleRoutineToday = {},
                        onDeleteRoutine = {},
                        onSaveTask = { _, _, _, _, _, _ -> },
                        onToggleTaskDone = {},
                        onDeleteTask = {},
                        onSaveGoal = { _, _, _, _, _, _ -> },
                        onToggleGoalDone = {},
                        onDeleteGoal = {},
                        onStartFocusSession = { _, _, _, _, _, _ -> },
                        onOpenActiveFocusSession = {},
                        onDeleteFocusSession = {},
                        onUpdateFocusGoalMinutes = {},
                        onUpdateSettings = {},
                        onShowToast = {}
                    )
                }
            }
        }
        composeRule.onNodeWithTag("routine_timeline_row_r1").assertIsDisplayed()
        composeRule.onNodeWithTag("routine_timeline_row_r2").assertIsDisplayed()
    }
}
