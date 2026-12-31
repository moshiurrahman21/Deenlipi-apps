package com.iqra.deenlipi

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AcademyProgressEntity
import com.iqra.deenlipi.data.BarakahTransactionEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.FavoriteDuaEntity
import com.iqra.deenlipi.data.PrayerRecordEntity
import com.iqra.deenlipi.data.QuranBookmarkEntity
import com.iqra.deenlipi.data.RamadanDayLogEntity
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import com.iqra.deenlipi.data.TaskEntity
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.DawahRijalulFajrService
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.services.SampleDataTracker
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.components.FirstLaunchOnboardingDialog
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.screens.ProfileScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint45SampleDataSystemTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var database: DeenlipiDatabase
    private lateinit var repository: DeenlipiRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        SampleDataTracker.clearTrackedExtras(context)
        SampleDataTracker.clearDismissedPrompts(context)
        database = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DeenlipiRepository(database.dao())
    }

    @After
    fun tearDown() {
        database.close()
        SampleDataTracker.clearTrackedExtras(context)
        SampleDataTracker.clearDismissedPrompts(context)
    }

    @Test
    fun loadDemoData_populatesAllDataDrivenFeaturesAndIsIdempotent() = runBlocking {
        repository.ensureInitialized()
        repository.loadDemoData(context)
        // Calling twice must be idempotent without crashing or duplicating unique items
        repository.loadDemoData(context)

        val dao = database.dao()
        assertTrue(dao.getAllDeedsOnce().any { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllHabitsOnce().count { SampleDataTracker.isDemoId(it.id) } >= 3)
        assertTrue(dao.getAllHabitLogsOnce().any { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllGoalsOnce().count { SampleDataTracker.isDemoId(it.id) } >= 2)
        assertTrue(dao.getAllTasksOnce().count { SampleDataTracker.isDemoId(it.id) } >= 4)
        assertTrue(dao.getAllRoutinesOnce().count { SampleDataTracker.isDemoId(it.id) } >= 3)
        assertTrue(dao.getAllReviewsOnce().count { SampleDataTracker.isDemoId(it.id) } >= 3)
        assertTrue(dao.getAllBarakahTransactionsOnce().count { SampleDataTracker.isDemoId(it.id) } >= 4)
        assertTrue(dao.getAllQarzHasanaOnce().count { SampleDataTracker.isDemoId(it.id) } >= 2)
        assertTrue(dao.getAllInterestPurificationsOnce().any { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllSavingsGoalsOnce().any { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllSavingsDepositsOnce().any { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllPrayerRecordsOnce().count { SampleDataTracker.isDemoId(it.id) } >= 20)
        assertTrue(dao.getAllSunnahRecordsOnce().any { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllAmalLogsOnce().any { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllMorningEveningAdhkarLogsOnce().any { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllTasbihSessionsOnce().count { SampleDataTracker.isDemoId(it.id) } >= 3)
        assertTrue(dao.getAllFocusSessionsOnce().count { SampleDataTracker.isDemoId(it.id) } >= 4)
        assertTrue(dao.getAllQuranBookmarksOnce().count { SampleDataTracker.isDemoId(it.id) } >= 3)
        assertTrue(dao.getAllQuranHistoryOnce().count { SampleDataTracker.isDemoId(it.id) } >= 3)
        assertTrue(dao.getAllQuranDailyAyahProgressOnce().any { SampleDataTracker.isDemoId(it.id) })
        assertNotNull(dao.getQuranLastReadOnce())
        assertTrue(dao.getAllFavoriteDuasOnce().size >= 3)
        assertTrue(dao.getAllRamadanDayLogsOnce().size >= 5)
        assertTrue(dao.getAllAcademyProgressOnce().size >= 2)

        val children = dao.getAllRijalulFajrChildrenOnce()
        val attendances = dao.getAllRijalulFajrAttendancesOnce()
        assertEquals(4, children.count { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllDawahContactsOnce().count { SampleDataTracker.isDemoId(it.id) } >= 3)
        assertTrue(dao.getAllDawahChecklistsOnce().count { SampleDataTracker.isDemoId(it.id) } >= 2)

        // Verify authentic 40-day hero AND streak-reset demonstration inside Rijalul Fajr sample data
        val today = BengaliFormat.todayDateKey()
        val heroChild = children.first { it.id == "demo_rf_child_4" }
        val heroHistory = DawahRijalulFajrService.computeMemberHistory(heroChild, attendances, today)
        assertTrue("Sample hero should reach 40/40 for instant certificate preview", heroHistory.progress.currentStreakDays >= 40)
        assertTrue(heroHistory.progress.hasCompletedGoal)

        val resetChild = children.first { it.id == "demo_rf_child_3" }
        val resetHistory = DawahRijalulFajrService.computeMemberHistory(resetChild, attendances, today)
        assertTrue("Sample reset member should demonstrate streak reset", resetHistory.progress.streakResetCount >= 1)
        assertEquals(2, resetHistory.progress.currentStreakDays)
    }

    @Test
    fun clearSampleData_surgicallyRemovesAllDemoRecordsWithoutTouchingRealUserData() = runBlocking {
        repository.ensureInitialized()
        val dao = database.dao()
        val today = BengaliFormat.todayDateKey()

        // Seed REAL user records BEFORE loading sample data
        dao.upsertPrayerRecord(
            PrayerRecordEntity(
                id = "real_prayer_fajr",
                date = today,
                prayerKey = "fajr",
                status = "COMPLETED",
                isJamaat = true,
                note = "আমার নিজের ফজর"
            )
        )
        dao.upsertBarakahTransaction(
            BarakahTransactionEntity(
                id = "real_tx_1",
                type = "INCOME",
                title = "আমার আসল বেতন",
                categoryTag = "বেতন",
                amount = 50000.0,
                dateKey = today
            )
        )
        dao.upsertRijalulFajrChild(
            RijalulFajrChildEntity(
                id = "real_child_1",
                campaignId = "default_rijalul_fajr_campaign",
                childName = "আমার আসল মুসল্লি",
                ageYears = 11
            )
        )
        dao.upsertTask(
            TaskEntity(
                id = "real_task_1",
                title = "আমার নিজের কাজ",
                deadline = today
            )
        )
        dao.upsertFavoriteDua(FavoriteDuaEntity(duaId = "asbahna_mulk"))
        dao.upsertQuranBookmark(
            QuranBookmarkEntity(
                id = "real_qbm_1",
                surahNumber = 2,
                ayahNumber = 255,
                surahNameBn = "আল-বাকারা",
                note = "আমার আসল বুকমার্ক"
            )
        )
        dao.upsertRamadanDayLog(
            RamadanDayLogEntity(
                dateKey = today,
                ramadanDayNumber = 5,
                fastingCompleted = true,
                note = "আমার নিজের রোজার নোট"
            )
        )
        dao.upsertAcademyProgress(
            AcademyProgressEntity(
                lessonId = "lesson_1_1_tawheed",
                unitId = "unit_1_aqeedah",
                isUnlocked = true,
                isCompleted = true,
                scorePercent = 100,
                xpEarned = 50
            )
        )

        // Load sample data -> must NOT overwrite real user rows
        repository.loadDemoData(context)
        assertEquals("আমার নিজের ফজর", dao.getAllPrayerRecordsOnce().first { it.date == today && it.prayerKey == "fajr" }.note)
        assertEquals("আমার আসল বুকমার্ক", dao.getAllQuranBookmarksOnce().first { it.surahNumber == 2 && it.ayahNumber == 255 }.note)
        assertEquals("আমার নিজের রোজার নোট", dao.getAllRamadanDayLogsOnce().first { it.dateKey == today }.note)

        // Surgically clear sample data
        repository.clearSampleData(context)

        // Zero sample records left across all tables
        assertTrue(dao.getAllDeedsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllHabitsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllGoalsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllTasksOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllRoutinesOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllReviewsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllBarakahTransactionsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllQarzHasanaOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllInterestPurificationsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllSavingsGoalsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllPrayerRecordsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllSunnahRecordsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllAmalLogsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllMorningEveningAdhkarLogsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllTasbihSessionsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllFocusSessionsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllQuranBookmarksOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllQuranHistoryOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllQuranDailyAyahProgressOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllRijalulFajrChildrenOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllRijalulFajrAttendancesOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllDawahContactsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertTrue(dao.getAllDawahChecklistsOnce().none { SampleDataTracker.isDemoId(it.id) })
        assertNull(dao.getQuranLastReadOnce())

        // 100% of real user records MUST survive intact!
        assertEquals(listOf("real_prayer_fajr"), dao.getAllPrayerRecordsOnce().map { it.id })
        assertEquals(listOf("real_tx_1"), dao.getAllBarakahTransactionsOnce().map { it.id })
        assertEquals(listOf("real_child_1"), dao.getAllRijalulFajrChildrenOnce().map { it.id })
        assertEquals(listOf("real_task_1"), dao.getAllTasksOnce().map { it.id })
        assertEquals(listOf("asbahna_mulk"), dao.getAllFavoriteDuasOnce().map { it.duaId })
        assertEquals(listOf("real_qbm_1"), dao.getAllQuranBookmarksOnce().map { it.id })
        assertEquals(listOf(today), dao.getAllRamadanDayLogsOnce().map { it.dateKey })
        assertEquals(listOf("lesson_1_1_tawheed"), dao.getAllAcademyProgressOnce().map { it.lessonId })
    }

    @Test
    fun sampleDataFeatureBanner_loadsAndConfirmsClearCleanly() {
        var hasSample by mutableStateOf(false)
        var loadCalled = false
        var clearCalled = false

        composeRule.setContent {
            DeenlipiTheme {
                SampleDataFeatureBanner(
                    feature = SampleDataFeature.BARAKAH,
                    hasSampleData = hasSample,
                    isFeatureEmpty = !hasSample,
                    sampleRecordCount = if (hasSample) 42 else 0,
                    onLoadSampleData = {
                        loadCalled = true
                        hasSample = true
                    },
                    onClearSampleData = {
                        clearCalled = true
                        hasSample = false
                    }
                )
            }
        }

        // Empty state invites user to view sample data
        composeRule.onNodeWithTag("sample_data_prompt_card_barakah").assertIsDisplayed()
        composeRule.onNodeWithTag("sample_data_load_btn_barakah").performClick()
        assertTrue(loadCalled)

        // Active state displays banner and 1-tap clear with confirmation dialog
        composeRule.onNodeWithTag("sample_data_active_banner_barakah").assertIsDisplayed()
        composeRule.onNodeWithTag("sample_data_clear_btn_barakah").performClick()
        composeRule.onNodeWithTag("sample_data_confirm_clear_btn").assertIsDisplayed().performClick()
        assertTrue(clearCalled)
        assertFalse(hasSample)
    }

    @Test
    fun sampleDataFeatureBanner_dismissPersistsPreference() {
        composeRule.setContent {
            DeenlipiTheme {
                SampleDataFeatureBanner(
                    feature = SampleDataFeature.HOME,
                    hasSampleData = false,
                    isFeatureEmpty = true,
                    onLoadSampleData = {},
                    onClearSampleData = {}
                )
            }
        }

        composeRule.onNodeWithTag("sample_data_dismiss_btn_home").performClick()
        assertTrue(SampleDataTracker.isPromptDismissed(context, SampleDataFeature.HOME))
        composeRule.onNodeWithTag("sample_data_prompt_card_home").assertDoesNotExist()
    }

    @Test
    fun onboardingDialog_passesSelectedSampleDataOption() {
        var capturedSampleFlag = false

        composeRule.setContent {
            DeenlipiTheme {
                FirstLaunchOnboardingDialog(
                    onComplete = { _, _, _, _ -> },
                    onCompleteWithSampleOption = { _, _, _, _, loadSample ->
                        capturedSampleFlag = loadSample
                    }
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_sample_data_switch").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_start_button").performScrollTo().performClick()
        assertTrue(capturedSampleFlag)
    }

    @Test
    fun profileScreen_exposesSampleDataLoadAndSurgicalClearControls() {
        var cleared = false

        composeRule.setContent {
            DeenlipiTheme {
                ProfileScreen(
                    state = DeenlipiUiState(),
                    backupPreview = null,
                    onUpdateSettings = {},
                    onExportBackupJson = {},
                    onPreviewRestoreJson = {},
                    onConfirmRestore = {},
                    onCancelRestorePreview = {},
                    onLoadDemoData = {},
                    onResetAllData = {},
                    onTriggerOverlayTest = {},
                    onShowToast = {},
                    hasSampleData = true,
                    sampleRecordCount = 55,
                    onClearSampleData = { cleared = true }
                )
            }
        }

        composeRule.onNodeWithTag("profile_lazy_list")
            .performScrollToNode(hasTestTag("profile_sample_data_card"))
        composeRule.onNodeWithTag("profile_load_sample_data_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("clear_sample_data_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("sample_data_confirm_clear_btn").assertIsDisplayed().performClick()
        assertTrue(cleared)
    }
}
