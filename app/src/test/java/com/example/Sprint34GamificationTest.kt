package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.data.FocusSessionEntity
import com.example.data.HabitEntity
import com.example.data.HabitLogEntity
import com.example.data.MorningEveningAdhkarLogEntity
import com.example.data.PrayerRecordEntity
import com.example.data.QuranDailyAyahProgressEntity
import com.example.data.ReviewEntity
import com.example.data.SavingsDepositEntity
import com.example.data.TasbihSessionEntity
import com.example.services.FocusCategory
import com.example.services.FocusSessionStatus
import com.example.services.GamificationService
import com.example.services.JannahGardenService
import com.example.services.JourneyHeartStatus
import com.example.services.LifeGrowthService
import com.example.services.NoorLevel
import com.example.services.ShareCardInput
import com.example.services.ShareCardType
import com.example.state.DinlipiUiState
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.DinlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint34GamificationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun noorLevels_mapPointThresholdsAccurately() {
        assertEquals(NoorLevel.SEEKER, NoorLevel.forPoints(0))
        assertEquals(NoorLevel.SEEKER, NoorLevel.forPoints(149))
        assertEquals(NoorLevel.STEADY, NoorLevel.forPoints(150))
        assertEquals(NoorLevel.DEVOTED, NoorLevel.forPoints(400))
        assertEquals(NoorLevel.LUMINOUS, NoorLevel.forPoints(800))
        assertEquals(NoorLevel.IHSAN, NoorLevel.forPoints(1500))
        assertEquals(NoorLevel.IHSAN, NoorLevel.forPoints(4000))
        assertEquals(NoorLevel.SEEKER, NoorLevel.forPoints(-50))
    }

    @Test
    fun gamificationEngine_isNonPunitiveAcrossMissedDaysAndComputesMissionsAccurately() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val yesterday = BengaliFormat.lastNDates(2, now).first()

        val prayers = listOf(
            PrayerRecordEntity(id = "p1", date = today, prayerKey = "fajr", status = "COMPLETED", isJamaat = true),
            PrayerRecordEntity(id = "p2", date = today, prayerKey = "dhuhr", status = "COMPLETED"),
            PrayerRecordEntity(id = "p3", date = today, prayerKey = "asr", status = "COMPLETED"),
            PrayerRecordEntity(id = "p4", date = yesterday, prayerKey = "isha", status = "MISSED")
        )
        val ayahs = listOf(
            QuranDailyAyahProgressEntity(id = "q1", dateKey = today, surahNumber = 1, ayahNumber = 1)
        )
        val adhkar = listOf(
            MorningEveningAdhkarLogEntity(id = "a1", date = today, period = "MORNING", adhkarId = "adh_1", completed = true)
        )
        val tasbih = listOf(
            TasbihSessionEntity(
                id = "t1",
                dhikrId = "dhikr_subhanallah",
                dhikrNameBn = "সুবহানাল্লাহ",
                date = today,
                count = 330,
                target = 33
            )
        )
        val habit = HabitEntity(id = "h1", title = "নফল পড়া", dailyTarget = 1)
        val habitLogs = listOf(
            HabitLogEntity(id = "hl1", habitId = "h1", date = today, count = 1)
        )
        val focusSessions = listOf(
            FocusSessionEntity(
                id = "f1",
                category = FocusCategory.STUDY.id,
                topicTitle = "পড়া",
                plannedDurationMinutes = 25,
                actualDurationSeconds = 1500,
                startedAtMillis = now - 1600_000,
                endedAtMillis = now,
                dateKey = today,
                status = FocusSessionStatus.COMPLETED
            )
        )
        val deposits = listOf(
            SavingsDepositEntity(id = "sd1", savingsGoalId = "sg1", date = today, amount = 50.0, note = "সদকা"),
            SavingsDepositEntity(id = "sd2", savingsGoalId = "sg1", date = today, amount = 50.0, note = "সদকা"),
            SavingsDepositEntity(id = "sd3", savingsGoalId = "sg1", date = today, amount = 50.0, note = "সদকা")
        )
        val reviews = listOf(
            ReviewEntity(
                id = "r1",
                date = today,
                goodDone = "নামাজ",
                toCorrect = "অলসতা",
                timeUsedProperly = "হ্যাঁ",
                importantTasksFinished = "হ্যাঁ",
                improveTomorrow = "ফজর"
            ),
            ReviewEntity(
                id = "r2",
                date = yesterday,
                goodDone = "কুরআন",
                toCorrect = "সময়",
                timeUsedProperly = "হ্যাঁ",
                importantTasksFinished = "আংশিক",
                improveTomorrow = "জিকির"
            ),
            ReviewEntity(
                id = "r3",
                date = "2026-01-01",
                goodDone = "দান",
                toCorrect = "রাগ",
                timeUsedProperly = "হ্যাঁ",
                importantTasksFinished = "হ্যাঁ",
                improveTomorrow = "সদকা"
            )
        )

        val summaryToday = GamificationService.computeSummary(
            todayDate = today,
            prayerRecords = prayers,
            quranDailyAyahProgress = ayahs,
            morningEveningAdhkarLogs = adhkar,
            tasbihSessions = tasbih,
            habits = listOf(habit),
            habitLogs = habitLogs,
            focusSessions = focusSessions,
            savingsDeposits = deposits,
            reviews = reviews,
            journeyHeart = JourneyHeartStatus(
                dots30Days = emptyList(),
                completedDaysCount = 20,
                currentStreak = 7,
                bestStreak = 7,
                progressPercent = 67,
                glowIntensity = 0.7f
            ),
            nowMillis = now
        )

        assertTrue(summaryToday.deenPoints > 0)
        assertTrue(summaryToday.lifeDisciplinePoints > 0)
        assertEquals(summaryToday.deenPoints + summaryToday.lifeDisciplinePoints, summaryToday.totalNoorPoints)
        assertEquals(5, summaryToday.dailyMissions.size)
        assertEquals(5, summaryToday.completedDailyCount)
        assertEquals(4, summaryToday.weeklyMissions.size)
        assertEquals(8, summaryToday.milestones.size)
        assertTrue(summaryToday.todayEarnedPoints > 0)
        assertTrue(summaryToday.milestones.first { it.id == "milestone_first_prayer" }.unlocked)
        assertTrue(summaryToday.milestones.first { it.id == "milestone_7_day_streak" }.unlocked)
        assertTrue(summaryToday.milestones.first { it.id == "milestone_30_day_journey" }.unlocked)
        assertTrue(summaryToday.milestones.first { it.id == "milestone_tasbih_100" }.unlocked)
        assertTrue(summaryToday.milestones.first { it.id == "milestone_sadaqah" }.unlocked)
        assertTrue(summaryToday.milestones.first { it.id == "milestone_muhasabah" }.unlocked)
        assertTrue(summaryToday.disclaimerBn.contains("কোনো অ্যাপ নির্ধারণ করে না"))

        // Evaluate 10 days later with ZERO new logs -> cumulative Noor score MUST NOT decrease
        val futureMillis = now + 10L * 86_400_000L
        val futureDate = BengaliFormat.todayDateKey(futureMillis)
        val summaryFuture = GamificationService.computeSummary(
            todayDate = futureDate,
            prayerRecords = prayers,
            quranDailyAyahProgress = ayahs,
            morningEveningAdhkarLogs = adhkar,
            tasbihSessions = tasbih,
            habits = listOf(habit),
            habitLogs = habitLogs,
            focusSessions = focusSessions,
            savingsDeposits = deposits,
            reviews = reviews,
            journeyHeart = JourneyHeartStatus(
                dots30Days = emptyList(),
                completedDaysCount = 20,
                currentStreak = 0,
                bestStreak = 7,
                progressPercent = 67,
                glowIntensity = 0.4f
            ),
            nowMillis = futureMillis
        )
        assertEquals(summaryToday.totalNoorPoints, summaryFuture.totalNoorPoints)
        assertEquals(summaryToday.deenPoints, summaryFuture.deenPoints)
        assertEquals(summaryToday.lifeDisciplinePoints, summaryFuture.lifeDisciplinePoints)
        assertEquals(0, summaryFuture.todayEarnedPoints)
    }

    @Test
    fun jannahGardenAndLifeGrowth_remainStrictlySeparatedFromGamificationAndHabits() {
        assertTrue(JannahGardenService.isEligibleDhikrId("jannah_dhikr_subhanallah_azim"))
        assertTrue(JannahGardenService.isEligibleDhikrId("jannah_dhikr_subhanallah"))
        assertTrue(JannahGardenService.isEligibleDhikrId("jannah_dhikr_alhamdulillah"))
        assertTrue(JannahGardenService.isEligibleDhikrId("jannah_dhikr_lailaha_illallah"))
        assertTrue(JannahGardenService.isEligibleDhikrId("jannah_dhikr_allahu_akbar"))

        assertFalse(JannahGardenService.isEligibleDhikrId("habit_gym"))
        assertFalse(JannahGardenService.isEligibleDhikrId("gamification_noor"))
        assertFalse(JannahGardenService.isEligibleDhikrId("focus_session"))
        assertFalse(JannahGardenService.isEligibleDhikrId("task_done"))

        val emptyJannah = JannahGardenService.buildJannahPlantStates(emptyList(), emptyList())
        assertTrue(emptyJannah.all { !it.isPlanted && it.recordedCount == 0 })

        val lifePlants = LifeGrowthService.buildLifeGrowthStates(
            quranHistory = emptyList(),
            prayerRecords = emptyList(),
            sunnahRecords = emptyList(),
            morningEveningAdhkarLogs = emptyList(),
            afterPrayerAmalLogs = emptyList(),
            tasbihSessions = emptyList(),
            habitLogs = listOf(HabitLogEntity(id = "hl", habitId = "h1", date = "2026-11-12", count = 1)),
            savingsDeposits = emptyList(),
            deeds = emptyList(),
            routineLogs = emptyList(),
            tasks = emptyList(),
            goals = emptyList(),
            persistedPlants = emptyList(),
            focusSessions = emptyList()
        )
        assertTrue(lifePlants.any { it.activityCount > 0 })
        assertTrue(emptyJannah.none { it.isPlanted })
    }

    @Test
    fun homeGamificationCard_rendersAndNavigatesInDarkNarrowScreenWithAccessibilityScale() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val summary = GamificationService.computeSummary(
            todayDate = today,
            prayerRecords = listOf(
                PrayerRecordEntity(id = "p1", date = today, prayerKey = "fajr", status = "COMPLETED")
            ),
            nowMillis = now
        )
        val baseState = DinlipiUiState(
            isInitialized = true,
            todayDate = today,
            todayReadableBn = "আজ",
            currentTime24 = "12:00",
            settings = AppSettingsEntity(darkThemeEnabled = true, userName = "সায়েম"),
            gamificationSummary = summary
        )

        var homeClicked = false
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(density = LocalDensity.current.density, fontScale = 1.3f)
            ) {
                DinlipiTheme(darkTheme = true) {
                    Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                        HomeScreen(
                            state = baseState,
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
                            onGoToGamification = { homeClicked = true }
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("home_lazy_list").performScrollToNode(hasTestTag("home_gamification_card"))
        composeRule.onNodeWithTag("home_gamification_card").assertIsDisplayed().performClick()
        assertTrue(homeClicked)
    }

    @Test
    fun progressGamificationSubTab_navigatesMissionsAndSeparatesGardenButtons() {
        val now = System.currentTimeMillis()
        val today = BengaliFormat.todayDateKey(now)
        val summary = GamificationService.computeSummary(todayDate = today, nowMillis = now)
        val state = DinlipiUiState(
            isInitialized = true,
            todayDate = today,
            todayReadableBn = "আজ",
            currentTime24 = "12:00",
            settings = AppSettingsEntity(darkThemeEnabled = false, userName = "সায়েম"),
            gamificationSummary = summary
        )

        var openedJannah = false
        var openedLife = false
        var navigatedTarget: Pair<Int, Int>? = null

        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(density = LocalDensity.current.density, fontScale = 1.3f)
            ) {
                DinlipiTheme(darkTheme = false) {
                    Box(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                        ProgressScreen(
                            state = state,
                            selectedSubTab = 2,
                            onSelectSubTab = {},
                            buildShareCardInput = {
                                ShareCardInput(
                                    type = ShareCardType.STREAK,
                                    userName = "সায়েম",
                                    includeName = true,
                                    currentStreak = 0,
                                    bestStreak = 0,
                                    completedDays30 = 0,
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
                            onSaveReview = { _, _, _, _, _, _, _, _ -> },
                            onDeleteReview = {},
                            onShowToast = {},
                            onOpenLifeGarden = { openedLife = true },
                            onOpenJannahGarden = { openedJannah = true },
                            onNavigateToModule = { tab, sub -> navigatedTarget = tab to sub }
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("progress_subtab_0").assertExists()
        composeRule.onNodeWithTag("progress_subtab_1").assertExists()
        composeRule.onNodeWithTag("progress_subtab_2").assertExists()
        composeRule.onNodeWithTag("progress_subtab_3").assertDoesNotExist()

        composeRule.onNodeWithTag("gamification_hero_card").assertIsDisplayed()

        composeRule.onNodeWithTag("gamification_list").performScrollToNode(hasTestTag("gamification_jannah_garden_btn"))
        composeRule.onNodeWithTag("gamification_jannah_garden_btn").performClick()
        assertTrue(openedJannah)

        composeRule.onNodeWithTag("gamification_list").performScrollToNode(hasTestTag("gamification_life_garden_btn"))
        composeRule.onNodeWithTag("gamification_life_garden_btn").performClick()
        assertTrue(openedLife)

        composeRule.onNodeWithTag("gamification_list").performScrollToNode(hasTestTag("mission_go_daily_prayers"))
        composeRule.onNodeWithTag("mission_go_daily_prayers").performClick()
        assertEquals(2 to 0, navigatedTarget)

        composeRule.onNodeWithTag("gamification_list").performScrollToNode(hasTestTag("gamification_disclaimer_card"))
        composeRule.onNodeWithTag("gamification_disclaimer_card").assertIsDisplayed()
    }
}
