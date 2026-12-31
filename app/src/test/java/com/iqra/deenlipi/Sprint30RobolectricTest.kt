package com.iqra.deenlipi

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.AudioContentType
import com.iqra.deenlipi.services.AudioPlaybackUiState
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.DeenlipiAudioController
import com.iqra.deenlipi.services.DeenlipiBackupPayload
import com.iqra.deenlipi.services.DeenlipiMediaPlaybackService
import com.iqra.deenlipi.services.PrayerAnalyticsService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.ReminderService
import com.iqra.deenlipi.services.SavedAudioResumeInfo
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.screens.AudioLibraryScreen
import com.iqra.deenlipi.ui.screens.MiniAudioPlayerBar
import com.iqra.deenlipi.ui.screens.MyLifeScreen
import com.iqra.deenlipi.ui.screens.PrayerTrackerScreen
import com.iqra.deenlipi.ui.screens.ProfileScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle
import com.iqra.deenlipi.ui.theme.arabicTextStyle
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint30RobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun quranAssets_all114SurahsTextBnFreeOfHtmlEntitiesAndCorruption() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val htmlEntityRegex = Regex("&(quot|amp|lt|gt|apos|#\\d+|#x[0-9a-fA-F]+);")
        var totalAyahs = 0

        for (surahNumber in 1..114) {
            val detail = QuranService.loadSurah(context, surahNumber)
            assertNotNull("Failed to load Surah $surahNumber", detail)
            detail!!.ayahs.forEach { ayah ->
                totalAyahs++
                assertTrue("Blank textAr at $surahNumber:${ayah.numberInSurah}", ayah.textAr.isNotBlank())
                assertTrue("Blank textBn at $surahNumber:${ayah.numberInSurah}", ayah.textBn.isNotBlank())
                assertFalse(
                    "HTML entity found in textBn at $surahNumber:${ayah.numberInSurah}: ${ayah.textBn}",
                    htmlEntityRegex.containsMatchIn(ayah.textBn)
                )
                assertFalse(
                    "Replacement char found in textBn at $surahNumber:${ayah.numberInSurah}",
                    ayah.textBn.contains('\uFFFD')
                )
            }
        }
        assertEquals(6236, totalAyahs)
    }

    @Test
    fun audioController_restoreSavedStateIfIdleAndStopAndDismissLifecycle() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val surahs = QuranService.getSurahsMeta(context)

        // Start cleanly from idle state
        DeenlipiAudioController.stopAndDismiss(context, clearBookmark = true)
        assertFalse(DeenlipiMediaPlaybackService.isServiceRunning)

        DeenlipiAudioController.restoreSavedStateIfIdle(
            lastAudioType = "QURAN",
            lastAudioTrackId = "quran_alafasy_18",
            lastAudioReciterId = "alafasy",
            lastAudioSurahNumber = 18,
            lastAudioPositionMs = 45_000L,
            surahs = surahs
        )

        val restoredState = DeenlipiAudioController.uiState.value
        assertFalse("Floating player must stay hidden on cold launch", restoredState.hasActiveTrack)
        assertNotNull(restoredState.resumeBookmark)
        assertEquals(18, restoredState.resumeBookmark?.surahNumber)
        assertEquals(45_000L, restoredState.resumeBookmark?.positionMs)

        // Safe no-op when service isn't running
        DeenlipiAudioController.reconnectIfServiceRunning(context)
        assertFalse(DeenlipiAudioController.uiState.value.hasActiveTrack)

        // stopAndDismiss preserves bookmark by default and clears when requested
        DeenlipiAudioController.stopAndDismiss(context, clearBookmark = false)
        assertNotNull(DeenlipiAudioController.uiState.value.resumeBookmark)

        DeenlipiAudioController.stopAndDismiss(context, clearBookmark = true)
        assertNull(DeenlipiAudioController.uiState.value.resumeBookmark)
    }

    @Test
    fun repository_overnightRoutinePreservesCreatedAtZeroTargetDhikrAndV5RestoreReseedsDefaults() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val dao = db.dao()
            val repo = DeenlipiRepository(dao)
            repo.ensureInitialized()

            // Overnight routine + createdAt preservation on edit
            repo.saveRoutine(
                id = "r_tahajjud",
                title = "তাহাজ্জুদ",
                startTime = "23:30",
                endTime = "01:15",
                daysOfWeek = listOf(1, 5),
                reminderEnabled = true
            )
            val created = dao.getAllRoutinesOnce().first { it.id == "r_tahajjud" }
            val originalCreatedAt = created.createdAt

            Thread.sleep(5)
            repo.saveRoutine(
                id = "r_tahajjud",
                title = "তাহাজ্জুদ ও মুনাজাত",
                startTime = "23:30",
                endTime = "01:15",
                daysOfWeek = listOf(1, 5),
                reminderEnabled = false
            )
            val updated = dao.getAllRoutinesOnce().first { it.id == "r_tahajjud" }
            assertEquals("তাহাজ্জুদ ও মুনাজাত", updated.title)
            assertEquals(originalCreatedAt, updated.createdAt)
            assertTrue(updated.updatedAt >= originalCreatedAt)

            // Unlimited targetCount = 0 dhikr is accepted cleanly
            repo.saveDhikr(
                id = "d_unlimited",
                nameBn = "দরুদ শরীফ",
                arabicText = "صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ",
                pronunciationBn = "",
                meaningBn = "",
                targetCount = 0
            )
            val savedDhikr = dao.getDhikrById("d_unlimited")
            assertNotNull(savedDhikr)
            assertEquals(0, savedDhikr?.targetCount)

            // Legacy v5 restore with empty dhikrs automatically reseeds default dhikrs
            val legacyV5Payload = DeenlipiBackupPayload(
                schemaVersion = 5,
                settings = AppSettingsEntity(userName = "হাসান"),
                dhikrs = emptyList()
            )
            BackupRestoreService.applyRestore(dao, legacyV5Payload)
            assertTrue("Default dhikrs must be reseeded on legacy restore", dao.getAllDhikrsOnce().isNotEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun reminderService_dailyReminderQuotaEnforcesCapAndResetsNextDay() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("deenlipi_notif_cap_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        assertTrue(ReminderService.tryConsumeDailyReminderQuota(context, dailyCap = 2, todayKey = "2026-11-12"))
        assertTrue(ReminderService.tryConsumeDailyReminderQuota(context, dailyCap = 2, todayKey = "2026-11-12"))
        assertFalse(ReminderService.tryConsumeDailyReminderQuota(context, dailyCap = 2, todayKey = "2026-11-12"))

        // Resets cleanly on the next day
        assertTrue(ReminderService.tryConsumeDailyReminderQuota(context, dailyCap = 2, todayKey = "2026-11-13"))
    }

    @Test
    fun composeUi_miniPlayerHiddenWhenIdleWithBookmarkAndResumeCardShownInAudioLibrary() {
        var resumedClicked = false
        var dismissedClicked = false

        val idleWithBookmark = AudioPlaybackUiState(
            hasActiveTrack = false,
            resumeBookmark = SavedAudioResumeInfo(
                contentType = AudioContentType.QURAN_SURAH,
                trackId = "quran_alafasy_36",
                titleBn = "সূরা ইয়াসিন",
                subtitleBn = "শাইখ মিশারি রশিদ আল-আফাসি • ইয়াসিন",
                attributionNoteBn = "",
                surahNumber = 36,
                reciterId = "alafasy",
                positionMs = 65_000L
            )
        )

        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                Box {
                    MiniAudioPlayerBar(
                        audioState = idleWithBookmark,
                        onOpenAudioLibrary = {},
                        onTogglePlayPause = {},
                        onSkipNext = {},
                        onDismiss = {}
                    )
                    AudioLibraryScreen(
                        audioState = idleWithBookmark,
                        preferredReciterId = "alafasy",
                        arabicFontStyleId = QuranArabicScriptStyle.INDOPAK.id,
                        onSelectReciter = {},
                        onPlayQuranSurah = { _, _, _ -> },
                        onPlayNasheed = {},
                        onTogglePlayPause = {},
                        onSeekTo = {},
                        onSkipNext = {},
                        onSkipPrevious = {},
                        onOpenSurahInReader = {},
                        onBack = {},
                        onResumeBookmark = { resumedClicked = true },
                        onDismissBookmark = { dismissedClicked = true }
                    )
                }
            }
        }

        // Mini bar must stay hidden while hasActiveTrack is false
        assertTrue(composeRule.onAllNodesWithTag("mini_audio_player_bar").fetchSemanticsNodes().isEmpty())

        // Resume bookmark card is displayed in Quran tab and triggers callbacks
        composeRule.onNodeWithTag("audio_resume_bookmark_card").assertIsDisplayed()
        composeRule.onNodeWithTag("audio_resume_play_btn").performClick()
        assertTrue(resumedClicked)
        composeRule.onNodeWithTag("audio_resume_dismiss_btn").performClick()
        assertTrue(dismissedClicked)

        // Adhan tab removed cleanly (Audio Library is strictly Quran recitation only + Attribution button)
        assertTrue(composeRule.onAllNodesWithTag("audio_tab_nasheed").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("audio_attribution_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("audio_library_screen").assertIsDisplayed()
    }

    @Test
    fun composeUi_darkMode320dpHighFontScale_goalsAddButtonPrayerCalendarAndProfileExactAlarm() {
        val currentMonth = SimpleDateFormat("yyyy-MM", Locale.US).apply {
            timeZone = com.iqra.deenlipi.config.BengaliFormat.dhakaTimeZone
        }.format(Date())
        val expectedCurrentBn = PrayerAnalyticsService.formatYearMonthBn(currentMonth)
        val expectedPrevBn = PrayerAnalyticsService.formatYearMonthBn(
            PrayerAnalyticsService.shiftYearMonth(currentMonth, -1)
        )

        val settings = AppSettingsEntity(
            darkThemeEnabled = true,
            quranArabicFontStyle = QuranArabicScriptStyle.INDOPAK.id
        )
        val state = DeenlipiUiState(
            isInitialized = true,
            settings = settings,
            prayerSchedule = PrayerTimesService.getPrayerSchedule(settings)
        )

        // 1. Goals tab at 320dp + 1.3f fontScale displays add_goal_button and opens dialog cleanly
        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                CompositionLocalProvider(LocalDensity provides Density(density = 2f, fontScale = 1.3f)) {
                    Box(modifier = Modifier.width(320.dp)) {
                        MyLifeScreen(
                            state = state,
                            selectedSubTab = 2,
                            onSelectSubTab = {},
                            onSaveRoutine = { _, _, _, _, _, _ -> },
                            onToggleRoutineToday = {},
                            onDeleteRoutine = {},
                            onSaveTask = { _, _, _, _, _, _ -> },
                            onToggleTaskDone = {},
                            onDeleteTask = {},
                            onSaveGoal = { _, _, _, _, _, _ -> },
                            onToggleGoalDone = {},
                            onDeleteGoal = {}
                        )
                    }
                }
            }
        }
        composeRule.onNodeWithTag("add_goal_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("goal_title_input").assertIsDisplayed()
    }

    @Test
    fun composeUi_darkMode320dp_prayerCalendarMonthNavigationAndProfileTypography() {
        val currentMonth = SimpleDateFormat("yyyy-MM", Locale.US).apply {
            timeZone = com.iqra.deenlipi.config.BengaliFormat.dhakaTimeZone
        }.format(Date())
        val expectedCurrentBn = PrayerAnalyticsService.formatYearMonthBn(currentMonth)
        val expectedPrevBn = PrayerAnalyticsService.formatYearMonthBn(
            PrayerAnalyticsService.shiftYearMonth(currentMonth, -1)
        )
        assertNotEquals(expectedCurrentBn, expectedPrevBn)

        val settings = AppSettingsEntity(
            darkThemeEnabled = true,
            quranArabicFontStyle = QuranArabicScriptStyle.INDOPAK.id
        )
        val state = DeenlipiUiState(
            isInitialized = true,
            settings = settings,
            prayerSchedule = PrayerTimesService.getPrayerSchedule(settings)
        )

        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                val styleCheck = arabicTextStyle(styleId = QuranArabicScriptStyle.INDOPAK.id)
                assertTrue(styleCheck.fontSize.value > 26f)
                Box(modifier = Modifier.width(320.dp).height(800.dp)) {
                    PrayerTrackerScreen(
                        state = state,
                        onRecordPrayer = { _, _, _, _, _ -> },
                        onClearPrayerRecord = { _, _ -> },
                        onToggleSunnah = { _, _, _ -> },
                        onToggleAfterPrayerAmal = { _, _, _, _ -> },
                        onSelectDistrict = {},
                        onUpdateSettings = {},
                        onShowToast = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("prayer_history_icon_btn").performClick()
        composeRule.onNodeWithText("ক্যালেন্ডার").performClick()
        composeRule.onNodeWithTag("prayer_calendar_month_label").assertTextEquals(expectedCurrentBn)
        composeRule.onNodeWithTag("prayer_calendar_day_1").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_calendar_prev_month").performClick()
        composeRule.onNodeWithTag("prayer_calendar_month_label").assertTextEquals(expectedPrevBn)
    }

    @Config(sdk = [34], qualifiers = "w320dp-h800dp")
    @Test
    fun composeUi_profileScreenHidesExactAlarmAndSleepCardsWhilePreservingBackup() {
        val state = DeenlipiUiState(
            isInitialized = true,
            settings = AppSettingsEntity(darkThemeEnabled = true)
        )
        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                Box(modifier = Modifier.width(320.dp)) {
                    ProfileScreen(
                        state = state,
                        backupPreview = null,
                        onUpdateSettings = {},
                        onExportBackupJson = {},
                        onPreviewRestoreJson = {},
                        onConfirmRestore = {},
                        onCancelRestorePreview = {},
                        onLoadDemoData = {},
                        onResetAllData = {},
                        onTriggerOverlayTest = {},
                        onOpenAttribution = {},
                        onShowToast = {}
                    )
                }
            }
        }
        composeRule.onNodeWithTag("profile_lazy_list")
            .performScrollToNode(hasTestTag("export_backup_button"))
        composeRule.onNodeWithTag("export_backup_button").assertIsDisplayed()
        org.junit.Assert.assertTrue(
            composeRule.onAllNodesWithTag("profile_exact_alarm_status_card").fetchSemanticsNodes().isEmpty()
        )
        org.junit.Assert.assertTrue(
            composeRule.onAllNodesWithTag("smart_alarm_sleep_settings_card").fetchSemanticsNodes().isEmpty()
        )
    }
}

