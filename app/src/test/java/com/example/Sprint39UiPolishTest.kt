package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.data.ReviewEntity
import com.example.data.SavingsDepositEntity
import com.example.data.SavingsGoalEntity
import com.example.services.AfterPrayerAmalService
import com.example.services.DailyPrayerSchedule
import com.example.services.PendingNudgeItem
import com.example.services.ShareCardInput
import com.example.services.ShareCardType
import com.example.state.DinlipiUiState
import com.example.ui.components.InAppReminderOverlayDialog
import com.example.ui.screens.AmalScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MorningEveningAdhkarScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.DinlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint39UiPolishTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeTimeCard_clickNavigatesToPrayerTracker() {
        var navigatedToPrayerTracker = false

        val baseState = DinlipiUiState(
            isInitialized = true,
            todayDate = "2026-11-13",
            todayReadableBn = "১৩ নভেম্বর, ২০২৬",
            settings = AppSettingsEntity(darkThemeEnabled = false)
        )
        val testSchedule = baseState.prayerSchedule.copy(
            nextPrayerNameBn = "যোহর",
            nextPrayerTimeBn12 = "১২:১৫ PM",
            countdownSeconds = 2715
        )
        val state = baseState.copy(prayerSchedule = testSchedule)

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                HomeScreen(
                    state = state,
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
                    onGoToPrayerTracker = {
                        navigatedToPrayerTracker = true
                    }
                )
            }
        }

        // Home Next Prayer card should be visible and clickable
        composeRule.onNodeWithTag("home_next_prayer_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_next_prayer_card").performClick()
        assertTrue(navigatedToPrayerTracker)
    }

    @Test
    fun circularTimeIndicator_displaysLiveSecondsCounter() {
        val totalSeconds = 45 * 60 + 23 // 2723 seconds => 23 seconds remainder
        val baseState = DinlipiUiState(
            isInitialized = true,
            todayDate = "2026-11-13",
            todayReadableBn = "১৩ নভেম্বর, ২০২৬",
            settings = AppSettingsEntity(darkThemeEnabled = true)
        )
        val testSchedule = baseState.prayerSchedule.copy(
            nextPrayerNameBn = "আসর",
            nextPrayerTimeBn12 = "৩:৪৫ PM",
            countdownSeconds = totalSeconds.toLong()
        )
        val state = baseState.copy(prayerSchedule = testSchedule)

        composeRule.setContent {
            DinlipiTheme(darkTheme = true) {
                HomeScreen(
                    state = state,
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
                    onGoToPrayerTracker = {}
                )
            }
        }

        // Ring should exist and display remaining seconds in Bengali ("২৩ সে")
        composeRule.onNodeWithTag("home_prayer_countdown_ring").assertIsDisplayed()
        val expectedSecondsText = "${BengaliFormat.number(23)} সে"
        composeRule.onNodeWithText(expectedSecondsText).assertIsDisplayed()
    }

    @Test
    fun morningEveningAdhkar_inlineCounterCardTracksAndAutoCompletes() {
        var completedDate = ""
        var completedPeriod = ""
        var completedId = ""
        var toggledState = false

        val morningMillis = java.util.Calendar.getInstance(BengaliFormat.dhakaTimeZone).apply {
            set(2026, java.util.Calendar.NOVEMBER, 13, 8, 0, 0)
        }.timeInMillis

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                MorningEveningAdhkarScreen(
                    initialPeriod = "MORNING",
                    todayDate = "2026-11-13",
                    adhkarLogs = emptyList(),
                    nowMillis = morningMillis,
                    onToggleAdhkar = { date, period, id, done ->
                        completedDate = date
                        completedPeriod = period
                        completedId = id
                        toggledState = done
                    },
                    onBack = {}
                )
            }
        }

        // Index 0 is sayyidul_istighfar (count 1)
        // Click next button twice to reach item with target 3 (bismillahillazi_la_yadurru_morning)
        composeRule.onNodeWithTag("adhkar_nav_next_btn").performScrollTo().performClick() // to index 1
        composeRule.onNodeWithTag("adhkar_nav_next_btn").performScrollTo().performClick() // to index 2 (count = 3)

        val targetItem = AfterPrayerAmalService.morningAdhkarShortcuts[2]
        assertEquals(3, targetItem.count)

        // Scroll to inline counter card and verify interactive controls
        composeRule.onNodeWithTag("adhkar_inline_counter_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("adhkar_inline_count_text").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("adhkar_inline_count_text").assertTextContains(BengaliFormat.number(0), substring = true)

        // Tap 1
        composeRule.onNodeWithTag("adhkar_inline_tap_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("adhkar_inline_count_text").assertTextContains(BengaliFormat.number(1), substring = true)
        assertEquals("", completedId)

        // Tap 2
        composeRule.onNodeWithTag("adhkar_inline_tap_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("adhkar_inline_count_text").assertTextContains(BengaliFormat.number(2), substring = true)

        // Reset
        composeRule.onNodeWithTag("adhkar_inline_reset_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("adhkar_inline_count_text").assertTextContains(BengaliFormat.number(0), substring = true)

        // Tap 3 times to hit target of 3
        composeRule.onNodeWithTag("adhkar_inline_tap_btn").performScrollTo().performClick() // 1
        composeRule.onNodeWithTag("adhkar_inline_tap_btn").performScrollTo().performClick() // 2
        composeRule.onNodeWithTag("adhkar_inline_tap_btn").performScrollTo().performClick() // 3 -> triggers completion

        assertEquals(targetItem.id, completedId)
        assertEquals("2026-11-13", completedDate)
        assertEquals("MORNING", completedPeriod)
        assertTrue(toggledState)
    }

    @Test
    fun inAppReminderOverlay_rendersNonBlockingDismissibleFloatingCard() {
        var actedNow = false
        var snoozed = false

        val testNudge = PendingNudgeItem(
            titleBn = "আমলের অনুস্মারক",
            subtitleBn = "সকালের আমল",
            motivationalMessageBn = "আজকের সকালের মাসনুন দোয়া ও আজকার পড়া হয়েছে কি?",
            targetTabIndex = 2,
            targetSubTabIndex = 0
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                InAppReminderOverlayDialog(
                    pendingItem = testNudge,
                    autoDismissSeconds = 10,
                    onDoNow = { actedNow = true },
                    onSnooze = { snoozed = true }
                )
            }
        }

        // Overlay floating surface and action buttons
        composeRule.onNodeWithTag("in_app_reminder_overlay_card").assertIsDisplayed()
        composeRule.onNodeWithTag("overlay_do_now_button").assertIsDisplayed()
        composeRule.onNodeWithTag("overlay_snooze_button").assertIsDisplayed()
        composeRule.onNodeWithTag("overlay_close_btn").assertIsDisplayed()

        composeRule.onNodeWithTag("overlay_do_now_button").performClick()
        assertTrue(actedNow)

        composeRule.onNodeWithTag("overlay_snooze_button").performClick()
        assertTrue(snoozed)

        snoozed = false
        composeRule.onNodeWithTag("overlay_close_btn").performClick()
        assertTrue(snoozed)
    }

    @Test
    fun sadaqahSavingsDepositButton_displaysConciseLabel() {
        val testGoal = SavingsGoalEntity(
            id = "g1",
            title = "মসজিদ ফান্ড",
            targetAmount = 5000.0,
            deadline = "2026-12-31",
            donated = false
        )

        val state = DinlipiUiState(
            isInitialized = true,
            todayDate = "2026-11-13",
            todayReadableBn = "১৩ নভেম্বর, ২০২৬",
            savingsGoals = listOf(testGoal),
            savingsDeposits = listOf(
                SavingsDepositEntity(
                    id = "d1",
                    savingsGoalId = "g1",
                    date = "2026-11-13",
                    amount = 500.0,
                    note = "জুম্মার সদকা"
                )
            ),
            settings = AppSettingsEntity(darkThemeEnabled = false)
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                AmalScreen(
                    state = state,
                    selectedSubTab = 4, // Sadaqah subtab (0: নামাজ, 1: কুরআন, 2: অভ্যাস, 3: ইসলামিক কর্নার, 4: সদকা সঞ্চয়)
                    onSelectSubTab = {},
                    onRecordPrayer = { _, _, _, _, _ -> },
                    onClearPrayerRecord = { _, _ -> },
                    onToggleSunnah = { _, _, _ -> },
                    onUpdateSettings = { it },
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

        // Deposit button on the goal card must have text "জমা"
        composeRule.onNodeWithText("জমা").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun reflectionUi_isNotPresentOnHomeScreen_andDataIntact() {
        val sampleState = DinlipiUiState(
            isInitialized = true,
            todayDate = "2026-11-13",
            todayReadableBn = "১৩ নভেম্বর, ২০২৬",
            reviews = listOf(
                ReviewEntity(
                    id = "r1",
                    date = "2026-11-13",
                    goodDone = "কুরআন তিলাওয়াত",
                    toCorrect = "বিলম্ব",
                    timeUsedProperly = "হ্যাঁ",
                    importantTasksFinished = "হ্যাঁ",
                    improveTomorrow = "দ্রুত ঘুমানো",
                    privateNote = "ব্যক্তিগত নোট"
                )
            ),
            settings = AppSettingsEntity(darkThemeEnabled = false)
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                HomeScreen(
                    state = sampleState,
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
                    onGoToReflection = {}
                )
            }
        }

        // Verify HomeScreen has NO home_reflection_card
        composeRule.onNodeWithTag("home_reflection_card").assertDoesNotExist()

        // Verify user reviews data entity remains intact
        assertEquals(1, sampleState.reviews.size)
        assertEquals("কুরআন তিলাওয়াত", sampleState.reviews.first().goodDone)
    }

    @Test
    fun reflectionUi_isNotPresentOnProgressScreen_gamificationResidesAtTab2() {
        val sampleState = DinlipiUiState(
            isInitialized = true,
            todayDate = "2026-11-13",
            todayReadableBn = "১৩ নভেম্বর, ২০২৬",
            settings = AppSettingsEntity(darkThemeEnabled = false)
        )

        composeRule.setContent {
            DinlipiTheme(darkTheme = false) {
                ProgressScreen(
                    state = sampleState,
                    selectedSubTab = 2,
                    onSelectSubTab = {},
                    buildShareCardInput = {
                        ShareCardInput(
                            type = ShareCardType.STREAK,
                            userName = "সায়েম",
                            includeName = true,
                            currentStreak = 1,
                            bestStreak = 1,
                            completedDays30 = 1,
                            dots30 = emptyList(),
                            challengeTitle = "",
                            challengeCompletedDays = 0,
                            challengeTotalDays = 30,
                            weeklyHabitsCompleted = 0,
                            weeklyTasksCompleted = 0,
                            dateLabelBn = "আজ"
                        )
                    },
                    onToggleShareIncludeName = {},
                    onUpdateChallenge = { _, _ -> },
                    onShowToast = {}
                )
            }
        }

        // Verify ProgressScreen has only 3 subtabs ("চার্ট", "শেয়ার", "মিশন ও অর্জন")
        composeRule.onNodeWithTag("progress_subtab_0").assertIsDisplayed() // চার্ট
        composeRule.onNodeWithTag("progress_subtab_1").assertIsDisplayed() // শেয়ার
        composeRule.onNodeWithTag("progress_subtab_2").assertIsDisplayed() // মিশন ও অর্জন
        composeRule.onNodeWithTag("progress_subtab_3").assertDoesNotExist() // Reflection tab removed
        composeRule.onNodeWithTag("daily_review_lazy_list").assertDoesNotExist()

        // Gamification sub-screen is displayed on subtab 2
        composeRule.onNodeWithTag("gamification_list").assertIsDisplayed()
    }
}
