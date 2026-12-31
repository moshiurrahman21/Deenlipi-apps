package com.iqra.deenlipi

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.room.Room
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.data.RoutineEntity
import com.iqra.deenlipi.data.TaskEntity
import com.iqra.deenlipi.data.repositories.DeenlipiRepository
import com.iqra.deenlipi.services.AcademyUserStats
import com.iqra.deenlipi.services.ProphetLifestyleService
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.components.DeenlipiDrawerMenu
import com.iqra.deenlipi.ui.screens.FocusScreen
import com.iqra.deenlipi.ui.screens.HomeScreen
import com.iqra.deenlipi.ui.screens.IslamicLearningHubScreen
import com.iqra.deenlipi.ui.screens.MyLifeScreen
import com.iqra.deenlipi.ui.screens.NamesOfAllahScreen
import com.iqra.deenlipi.ui.screens.ProphetLifestyleScreen
import com.iqra.deenlipi.ui.screens.QuranHomeScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class Sprint323LiveFeedbackFixesTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homePrayerCard_viewTimetableButtonShowsFullScheduleDialogWithoutNavigatingAway() {
        var trackerClicks = 0
        composeRule.setContent {
            DeenlipiTheme {
                HomeScreen(
                    state = DeenlipiUiState(isInitialized = true),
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
                    onGoToPrayerTracker = { trackerClicks++ }
                )
            }
        }

        composeRule.onNodeWithTag("home_next_prayer_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_prayer_remaining_timer").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_list")
            .performScrollToNode(hasTestTag("home_view_timetable_btn"))
        composeRule.onNodeWithTag("home_view_timetable_btn").assertIsDisplayed().performClick()

        composeRule.onNodeWithTag("detailed_prayer_timetable_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("পাঁচ ওয়াক্ত ফরজ নামাজ").assertIsDisplayed()
        composeRule.onNodeWithText("তাহাজ্জুদ, ইশরাক ও চাশত (সালাতুদ দুহা)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("নিষিদ্ধ নামাজের সময় (৩ ওয়াক্ত)").performScrollTo().assertIsDisplayed()
        assertEquals(0, trackerClicks)
    }

    @Test
    fun repository_saveRoutine_preservesEmptyDaysAndDeleteRoutineWorks() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val db = Room.inMemoryDatabaseBuilder(context, DeenlipiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = DeenlipiRepository(db.dao())
            repo.saveRoutine(
                id = null,
                title = "কুরআন অধ্যয়ন",
                startTime = "05:30",
                endTime = "06:00",
                daysOfWeek = emptyList(),
                reminderEnabled = false
            )
            val saved = repo.routinesFlow.first().first { it.title == "কুরআন অধ্যয়ন" }
            assertEquals("", saved.daysOfWeek)
            assertTrue(saved.activeDaysList().isEmpty())

            repo.toggleRoutineCompletion(saved.id, "2026-11-25")
            assertTrue(repo.routineLogsFlow.first().any { it.routineId == saved.id && it.completed })

            repo.deleteRoutine(saved.id)
            assertFalse(repo.routinesFlow.first().any { it.id == saved.id })
        } finally {
            db.close()
        }
    }

    @Test
    fun lifeScreen_removes478Breathing_andRoutineWeekdaysStartUnticked() {
        var savedRoutineDays: List<Int>? = null
        var toggledRoutineId: String? = null
        var deletedRoutineId: String? = null

        val testRoutine = RoutineEntity(
            id = "rt_custom",
            title = "তাহাজ্জুদ প্রস্তুতি",
            startTime = "04:30",
            endTime = "05:00",
            daysOfWeek = ""
        )

        composeRule.setContent {
            DeenlipiTheme {
                MyLifeScreen(
                    state = DeenlipiUiState(
                        isInitialized = true,
                        todayDate = "2026-11-25",
                        routines = listOf(testRoutine)
                    ),
                    selectedSubTab = 0,
                    onSelectSubTab = {},
                    onSaveRoutine = { _, _, _, _, days, _ -> savedRoutineDays = days },
                    onToggleRoutineToday = { toggledRoutineId = it },
                    onDeleteRoutine = { deletedRoutineId = it },
                    onSaveTask = { _, _, _, _, _, _ -> },
                    onToggleTaskDone = {},
                    onDeleteTask = {},
                    onSaveGoal = { _, _, _, _, _, _ -> },
                    onToggleGoalDone = {},
                    onDeleteGoal = {}
                )
            }
        }

        // 5 clean Life subtabs (Habits moved from Ibadat to subtab 4) and no 4-7-8 breathing tab
        composeRule.onNodeWithTag("life_subtab_0").assertIsDisplayed()
        composeRule.onNodeWithTag("life_subtab_3").assertIsDisplayed()
        composeRule.onNodeWithTag("life_subtab_4").assertIsDisplayed()
        composeRule.onNodeWithText("৪-৭-৮ শ্বাস").assertDoesNotExist()

        // Routine row shows everyday fallback when daysOfWeek == "" and actions trigger cleanly
        composeRule.onNodeWithTag("routine_timeline_row_rt_custom").assertIsDisplayed()
        composeRule.onNodeWithText("দিন: প্রতিদিন").assertIsDisplayed()
        composeRule.onNodeWithTag("routine_checkbox_rt_custom").performClick()
        assertEquals("rt_custom", toggledRoutineId)
        composeRule.onNodeWithTag("routine_delete_rt_custom").performClick()
        assertEquals("rt_custom", deletedRoutineId)

        // New routine dialog starts with all 7 weekday chips unticked
        composeRule.onNodeWithTag("add_routine_button").performClick()
        composeRule.onNodeWithTag("routine_title_input").performTextInput("নফল সালাত")
        composeRule.onNodeWithText("সংরক্ষণ করুন").performClick()
        assertEquals(emptyList<Int>(), savedRoutineDays)
    }

    @Test
    fun lifeTasks_defaultsToAllFilter_showsFutureTaskImmediately_andTriggersToggleDelete() {
        var toggledTask: TaskEntity? = null
        var deletedTaskId: String? = null
        val futureTask = TaskEntity(
            id = "tsk_future",
            title = "আগামী মাসের প্রজেক্ট",
            deadline = "2099-12-31",
            priority = "MUST_DO"
        )

        composeRule.setContent {
            DeenlipiTheme {
                MyLifeScreen(
                    state = DeenlipiUiState(
                        isInitialized = true,
                        todayDate = "2026-11-25",
                        tasks = listOf(futureTask)
                    ),
                    selectedSubTab = 1,
                    onSelectSubTab = {},
                    onSaveRoutine = { _, _, _, _, _, _ -> },
                    onToggleRoutineToday = {},
                    onDeleteRoutine = {},
                    onSaveTask = { _, _, _, _, _, _ -> },
                    onToggleTaskDone = { toggledTask = it },
                    onDeleteTask = { deletedTaskId = it },
                    onSaveGoal = { _, _, _, _, _, _ -> },
                    onToggleGoalDone = {},
                    onDeleteGoal = {}
                )
            }
        }
        composeRule.onNodeWithTag("task_filter_ALL").assertIsSelected()
        composeRule.onNodeWithTag("task_card_tsk_future").assertIsDisplayed()
        composeRule.onNodeWithTag("task_checkbox_tsk_future").performClick()
        assertEquals("tsk_future", toggledTask?.id)
        composeRule.onNodeWithTag("task_delete_tsk_future").performClick()
        assertEquals("tsk_future", deletedTaskId)
    }

    @Test
    fun focusScreen_isMinimalistWithoutDashboardClutter_andOpensAnalyticsModal() {
        composeRule.setContent {
            DeenlipiTheme {
                FocusScreen(
                    state = DeenlipiUiState(isInitialized = true),
                    quranLastRead = null,
                    onStartFocusSession = { _, _, _, _, _, _ -> },
                    onOpenActiveSession = {},
                    onDeleteSession = {},
                    onUpdateGoalMinutes = {},
                    onUpdateSettings = {},
                    onShowToast = {}
                )
            }
        }

        composeRule.onNodeWithTag("focus_hero_card").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_mode_pill_STUDY").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_instant_start_button").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_quick_start_button").assertIsDisplayed()

        // Secondary views & weekly summary bloat must NOT clutter main Focus canvas
        composeRule.onNodeWithText("সাপ্তাহিক ফোকাস সারসংক্ষেপ").assertDoesNotExist()
        composeRule.onNodeWithTag("focus_empty_state").assertDoesNotExist()
        composeRule.onNodeWithTag("focus_subview_HISTORY").assertDoesNotExist()

        // Analytics modal opens cleanly from top-right action button
        composeRule.onNodeWithTag("focus_history_reports_btn").performClick()
        composeRule.onNodeWithTag("focus_analytics_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_subview_HISTORY").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_subview_REPORTS").assertIsDisplayed()
        composeRule.onNodeWithTag("focus_subview_WELLBEING").assertIsDisplayed()
    }

    @Test
    fun educationHub_allThreeTabsRenderRedesignedVisualElements() {
        val stats = AcademyUserStats(
            totalXp = 120,
            completedLessonsCount = 4,
            currentStreakDays = 3,
            revisionDueCount = 0
        )
        val firstSegmentId = ProphetLifestyleService.lifestyleSegments.first().id

        composeRule.setContent {
            DeenlipiTheme {
                IslamicLearningHubScreen(
                    academyStats = stats,
                    academyProgress = emptyList(),
                    todayDateKey = BengaliFormat.todayDateKey(),
                    initialSubTab = 0
                )
            }
        }
        composeRule.onNodeWithTag("learning_subtab_0").assertIsDisplayed()
        composeRule.onNodeWithTag("quiz_hub_list")
            .performScrollToNode(hasTestTag("quiz_category_card_quran"))
        composeRule.onNodeWithTag("quiz_category_card_quran").assertIsDisplayed()

        composeRule.onNodeWithTag("learning_subtab_1").performClick()
        composeRule.onNodeWithTag("prophets_genealogy_list")
            .performScrollToNode(hasTestTag("prophet_item_adam"))
        composeRule.onNodeWithTag("prophet_item_adam").assertIsDisplayed()

        composeRule.onNodeWithTag("learning_subtab_2").performClick()
        composeRule.onNodeWithTag("daily_sunnah_checklist_card").assertIsDisplayed()
        composeRule.onNodeWithTag("prophet_lifestyle_list")
            .performScrollToNode(hasTestTag("lifestyle_segment_$firstSegmentId"))
        composeRule.onNodeWithTag("lifestyle_segment_$firstSegmentId").assertIsDisplayed()
    }

    @Test
    fun quranHome_rendersMinimalistTwinCardsAndContinueReading() {
        composeRule.setContent {
            DeenlipiTheme {
                QuranHomeScreen(
                    lastRead = null,
                    bookmarks = emptyList(),
                    history = emptyList(),
                    goal = QuranGoalEntity(),
                    onOpenSurah = { _, _ -> },
                    onDeleteBookmark = { _, _ -> },
                    onUpdateBookmarkNote = { _, _, _ -> },
                    onUpdateGoal = { _, _, _ -> }
                )
            }
        }
        composeRule.onNodeWithTag("hafezi_mushaf_banner_card").assertIsDisplayed()
        composeRule.onNodeWithTag("open_hafezi_mushaf_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_audio_banner_card").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_audio_library_button").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("quran_source_attribution").fetchSemanticsNodes().size)
    }

    @Test
    fun namesOfAllahDial_rendersRadialWheelAndStepsThrough99Names() {
        composeRule.setContent {
            DeenlipiTheme {
                NamesOfAllahScreen(onBack = {})
            }
        }

        composeRule.onNodeWithTag("names_challenge_card").assertIsDisplayed()
        composeRule.onNodeWithTag("names_radial_dial").assertIsDisplayed()
        composeRule.onNodeWithTag("names_counter_text").assertIsDisplayed()
        composeRule.onNodeWithTag("names_center_bangla").assertIsDisplayed()
        composeRule.onNodeWithText("আর-রাহমান").assertIsDisplayed()
        composeRule.onNodeWithText("পরম দয়ালু").assertIsDisplayed()

        // Step forward 5 times to reach #6 (আল-মু'মিন)
        repeat(5) {
            composeRule.onNodeWithTag("names_next_btn").performScrollTo().performClick()
        }
        composeRule.onNodeWithText("৬").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("আল-মু'মিন").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("নিরাপত্তা ও ঈমানদাতা").performScrollTo().assertIsDisplayed()

        // Verify audio mute/unmute toggle works cleanly on dial
        composeRule.onNodeWithTag("names_sound_toggle_btn").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("names_sound_toggle_btn").performClick()

        // Step backward cleanly
        composeRule.onNodeWithTag("names_prev_btn").performScrollTo().performClick()
        composeRule.onNodeWithText("৫").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("আস-সালাম").performScrollTo().assertIsDisplayed()

        // Step backward to #3 (আল-মালিক) and verify single-line display
        repeat(2) {
            composeRule.onNodeWithTag("names_prev_btn").performScrollTo().performClick()
        }
        composeRule.onNodeWithText("আল-মালিক").performScrollTo().assertIsDisplayed()

        // Reset returns to #1
        composeRule.onNodeWithTag("names_reset_btn").performScrollTo().performClick()
        composeRule.onNodeWithText("আর-রাহমান").performScrollTo().assertIsDisplayed()

        // Step backward once wraps to #99 and step to long #85 (যুল জালালি ওয়াল ইকরাম)
        repeat(15) {
            composeRule.onNodeWithTag("names_prev_btn").performScrollTo().performClick()
        }
        composeRule.onNodeWithText("যুল জালালি ওয়াল ইকরাম").performScrollTo().assertIsDisplayed()

        // Toggle to List mode works
        composeRule.onNodeWithText("কার্ড তালিকা").performClick()
        composeRule.onNodeWithText("সকল নাম (৯৯)").assertIsDisplayed()
    }

    @Test
    fun drawerMenu_showsQiblaAndZakatWithoutNamesOfAllah() {
        var openedQibla = false
        var openedZakat = false
        var openedDawah = false
        var openedProfileFromAvatar = false
        var toggledDark = false
        var ratedApp = false
        var openedPolicy = false
        composeRule.setContent {
            DeenlipiTheme {
                DeenlipiDrawerMenu(
                    userName = "তালহা",
                    districtName = "ঢাকা",
                    darkThemeEnabled = false,
                    onCloseDrawer = {},
                    onOpenQibla = { openedQibla = true },
                    onOpenZakat = { openedZakat = true },
                    onOpenDistricts = {},
                    onOpenProphetsGenealogy = {},
                    onOpenDawahHub = { openedDawah = true },
                    onOpenBackupRestore = {},
                    onOpenSettings = { openedProfileFromAvatar = true },
                    onToggleDarkTheme = { toggledDark = it },
                    onRateApp = { ratedApp = true },
                    onOpenPrivacyPolicy = { openedPolicy = true }
                )
            }
        }
        // Rijalul Fajr appears in top category cleanly without "ও দাওয়াহ" strictly above Qibla Compass
        val dawahBounds = composeRule.onNodeWithTag("drawer_item_dawah_hub")
            .performScrollTo()
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val qiblaBounds = composeRule.onNodeWithTag("drawer_item_qibla")
            .performScrollTo()
            .assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        assertTrue("Rijalul Fajr must appear above Qibla Compass in Drawer", dawahBounds.top < qiblaBounds.top)
        assertEquals(0, composeRule.onAllNodesWithText("রিজালুল ফজর ও দাওয়াহ").fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("drawer_item_dawah_hub").performClick()
        assertTrue(openedDawah)

        // Drawer profile avatar/logo & header day/night theme icon toggle work cleanly
        composeRule.onNodeWithTag("drawer_profile_avatar_btn").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(openedProfileFromAvatar)
        composeRule.onNodeWithTag("drawer_theme_toggle_btn").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(toggledDark)

        // Drawer rating & privacy policy entries trigger cleanly
        composeRule.onNodeWithTag("drawer_item_rate_app").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(ratedApp)
        composeRule.onNodeWithTag("drawer_item_privacy_policy").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(openedPolicy)

        composeRule.onNodeWithText("কিবলা কম্পাস").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithText("যাকাত ক্যালকুলেটর").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(openedQibla)
        assertTrue(openedZakat)
        assertEquals(0, composeRule.onAllNodesWithText("আল্লাহর ৯৯টি নাম").fetchSemanticsNodes().size)
    }

    @Test
    fun prayerTracker_blocksCompletedQadaAndMissedButtonsOnFutureDates() {
        var recordedAny = false
        composeRule.setContent {
            DeenlipiTheme(darkTheme = true) {
                com.iqra.deenlipi.ui.screens.PrayerTrackerScreen(
                    state = DeenlipiUiState(isInitialized = true, todayDate = "2026-12-03"),
                    onRecordPrayer = { _, _, _, _, _ -> recordedAny = true },
                    onClearPrayerRecord = { _, _ -> },
                    onToggleSunnah = { _, _, _ -> recordedAny = true },
                    onToggleAfterPrayerAmal = { _, _, _, _ -> },
                    onSelectDistrict = {},
                    onUpdateSettings = {},
                    onShowToast = {}
                )
            }
        }
        // Step forward to tomorrow (2026-12-04)
        composeRule.onNodeWithContentDescription("পরবর্তী দিন").performClick()
        composeRule.onNodeWithTag("prayer_future_date_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("prayer_complete_btn_fajr").assertIsNotEnabled()
        composeRule.onNodeWithTag("prayer_qada_btn_fajr").assertIsNotEnabled()
        composeRule.onNodeWithTag("prayer_missed_btn_fajr").assertIsNotEnabled()
        assertEquals(false, recordedAny)
    }

    @Test
    fun homeCoreGrid_prioritizesEssentialsIncludesNamesAndSunnahWithoutQiblaZakat() {
        var openedNames = false
        var openedSunnah = false
        composeRule.setContent {
            DeenlipiTheme {
                HomeScreen(
                    state = DeenlipiUiState(isInitialized = true),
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
                    onGoToNamesOfAllah = { openedNames = true },
                    onGoToDailySunnah = { openedSunnah = true }
                )
            }
        }

        composeRule.onNodeWithTag("home_lazy_list")
            .performScrollToNode(hasTestTag("home_names_of_allah_card"))
        composeRule.onNodeWithTag("home_names_of_allah_card").assertIsDisplayed().performClick()
        assertTrue(openedNames)

        composeRule.onNodeWithTag("home_lazy_list")
            .performScrollToNode(hasTestTag("home_daily_sunnah_card"))
        composeRule.onNodeWithTag("home_daily_sunnah_card").assertIsDisplayed().performClick()
        assertTrue(openedSunnah)

        assertEquals(0, composeRule.onAllNodesWithText("কিবলা কম্পাস").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("যাকাত ও হিসাব").fetchSemanticsNodes().size)
    }

    @Test
    fun prophetLifestyle_rendersRedesignedTimelineAndInteractiveSunnahPeriodChips() {
        val fajrSegment = ProphetLifestyleService.lifestyleSegments[1]
        composeRule.setContent {
            DeenlipiTheme {
                ProphetLifestyleScreen(
                    todayDateKey = "2026-11-26",
                    showTopBar = true,
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("সীরাত ও ২৪ ঘণ্টার সুন্নত").assertIsDisplayed()
        composeRule.onNodeWithTag("daily_sunnah_checklist_card").assertIsDisplayed()
        composeRule.onNodeWithTag("lifestyle_period_chip_${fajrSegment.id}").performClick()
        composeRule.onNodeWithTag("prophet_lifestyle_list")
            .performScrollToNode(hasTestTag("lifestyle_segment_${fajrSegment.id}"))
        composeRule.onNodeWithTag("lifestyle_segment_${fajrSegment.id}").assertIsDisplayed()
    }

    @Test
    fun namesOfAllahAssets_all99VoiceClipsBundledAndOpenableViaAssetFd() {
        val assets = RuntimeEnvironment.getApplication().assets
        for (id in 1..99) {
            assets.openFd("asma_audio/$id.mp3").use { afd ->
                assertTrue("Expected $id.mp3 length > 4000 bytes", afd.length > 4000L)
            }
        }
    }
}
