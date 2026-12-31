package com.iqra.deenlipi

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AcademyProgressEntity
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.services.AcademyUserStats
import com.iqra.deenlipi.services.BackupRestoreService
import com.iqra.deenlipi.services.DeenlipiBackupPayload
import com.iqra.deenlipi.services.IslamicAcademyService
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.screens.HomeScreen
import com.iqra.deenlipi.ui.screens.InteractiveLessonScreen
import com.iqra.deenlipi.ui.screens.IslamicAcademyScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint310IslamicAcademyTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun curriculumDataIntegrity_allUnitsLessonsAndCitationsValid() {
        val units = IslamicAcademyService.units
        assertEquals(12, units.size)

        val allLessons = IslamicAcademyService.getAllLessons()
        assertEquals(25, allLessons.size)

        // Verify first 3 units
        assertEquals("unit_1_aqeedah", units[0].id)
        assertEquals("unit_2_taharah", units[1].id)
        assertEquals("unit_3_salah", units[2].id)

        allLessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} must have slides", lesson.slides.isNotEmpty())
            assertTrue("Lesson ${lesson.id} must have quizzes", lesson.quizQuestions.isNotEmpty())
            assertTrue("Lesson ${lesson.id} XP must be positive", lesson.xpReward > 0)

            lesson.slides.forEach { slide ->
                assertTrue("Slide title must not be blank", slide.titleBn.isNotBlank())
                assertTrue("Slide content must not be blank", slide.contentBn.isNotBlank())
                assertTrue("Key takeaway must not be blank", slide.keyTakeawayBn.isNotBlank())
                assertTrue("Citation must contain Quran or Hadith reference", slide.citationBn.isNotBlank())
            }

            lesson.quizQuestions.forEach { question ->
                assertTrue("Question prompt must not be blank", question.promptBn.isNotBlank())
                assertTrue("Must have at least 2 options", question.options.size >= 2)
                val correctCount = question.options.count { it.isCorrect }
                assertEquals("Question '${question.id}' must have exactly 1 correct option", 1, correctCount)
                assertTrue("Explanation must not be blank", question.explanationBn.isNotBlank())
                assertTrue("Citation must not be blank", question.citationBn.isNotBlank())
            }
        }
    }

    @Test
    fun spacedRepetitionAlgorithm_calculatesCorrectReviewIntervals() {
        val baseTime = 1700000000000L
        val oneDayMs = 24L * 60L * 60L * 1000L

        // Rep 0 and 1 -> 1 day interval
        assertEquals(baseTime + 1 * oneDayMs, IslamicAcademyService.getNextReviewTimeMillis(0, baseTime))
        assertEquals(baseTime + 1 * oneDayMs, IslamicAcademyService.getNextReviewTimeMillis(1, baseTime))

        // Rep 2 -> 3 days interval
        assertEquals(baseTime + 3 * oneDayMs, IslamicAcademyService.getNextReviewTimeMillis(2, baseTime))

        // Rep 3 -> 7 days interval
        assertEquals(baseTime + 7 * oneDayMs, IslamicAcademyService.getNextReviewTimeMillis(3, baseTime))

        // Rep 4 -> 14 days interval
        assertEquals(baseTime + 14 * oneDayMs, IslamicAcademyService.getNextReviewTimeMillis(4, baseTime))

        // Rep 5+ -> 30 days interval
        assertEquals(baseTime + 30 * oneDayMs, IslamicAcademyService.getNextReviewTimeMillis(5, baseTime))
        assertEquals(baseTime + 30 * oneDayMs, IslamicAcademyService.getNextReviewTimeMillis(10, baseTime))
    }

    @Test
    fun userStatsComputation_accuratelyReflectsProgress() {
        val now = System.currentTimeMillis()
        val sampleProgress = listOf(
            AcademyProgressEntity(
                lessonId = "lesson_1_1_tawheed",
                unitId = "unit_1_aqeedah",
                isCompleted = true,
                xpEarned = 25,
                nextReviewAtMillis = now + 100000L
            ),
            AcademyProgressEntity(
                lessonId = "lesson_1_2_shirk",
                unitId = "unit_1_aqeedah",
                isCompleted = true,
                xpEarned = 20,
                nextReviewAtMillis = now - 5000L // revision due!
            ),
            AcademyProgressEntity(
                lessonId = "lesson_1_3_asmaul_husna",
                unitId = "unit_1_aqeedah",
                isCompleted = false,
                xpEarned = 0
            )
        )

        val stats = IslamicAcademyService.computeUserStats(sampleProgress)
        assertEquals(45, stats.totalXp)
        assertEquals(2, stats.completedLessonsCount)
        assertEquals(1, stats.currentStreakDays)
        assertEquals(1, stats.revisionDueCount)
    }

    @Test
    fun databaseMigration_14_to_15_createsAcademyProgressTable_andPreservesData() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "sprint310_mig_14_15_${System.nanoTime()}.db"
        context.deleteDatabase(dbName)

        val helper = object : SQLiteOpenHelper(context, dbName, null, 14) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `reviews` (`date` TEXT NOT NULL, `moodLevel` INTEGER NOT NULL DEFAULT 0, `gratitudeNote` TEXT NOT NULL DEFAULT '', PRIMARY KEY(`date`))")
                db.execSQL("INSERT INTO `reviews` (`date`, `moodLevel`, `gratitudeNote`) VALUES ('2026-11-13', 5, 'আলহামদুলিল্লাহ')")
            }
            override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {}
        }
        val writableDb = helper.writableDatabase

        // Wrap into SupportSQLiteDatabase to run Room Migration
        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(15) {
                override fun onCreate(db: SupportSQLiteDatabase) {}
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()
        val supportDb = FrameworkSQLiteOpenHelperFactory().create(config).writableDatabase

        // Execute MIGRATION_14_15
        DeenlipiDatabase.MIGRATION_14_15.migrate(supportDb)

        // Verify previous review data is intact
        val cursorReview = supportDb.query("SELECT moodLevel, gratitudeNote FROM reviews WHERE date = '2026-11-13'")
        assertTrue(cursorReview.moveToFirst())
        assertEquals(5, cursorReview.getInt(0))
        assertEquals("আলহামদুলিল্লাহ", cursorReview.getString(1))
        cursorReview.close()

        // Verify academy_progress table was created and can store data
        supportDb.execSQL(
            """
            INSERT INTO `academy_progress` 
            (`lessonId`, `unitId`, `isUnlocked`, `isCompleted`, `scorePercent`, `xpEarned`, `completedAtMillis`, `nextReviewAtMillis`, `repetitionsCount`, `updatedAt`) 
            VALUES ('lesson_1_1_tawheed', 'unit_1_aqeedah', 1, 1, 100, 25, 1700000000000, 1700086400000, 1, 1700000000000)
            """.trimIndent()
        )

        val cursorAcademy = supportDb.query("SELECT lessonId, scorePercent, xpEarned FROM academy_progress WHERE lessonId = 'lesson_1_1_tawheed'")
        assertTrue(cursorAcademy.moveToFirst())
        assertEquals("lesson_1_1_tawheed", cursorAcademy.getString(0))
        assertEquals(100, cursorAcademy.getInt(1))
        assertEquals(25, cursorAcademy.getInt(2))
        cursorAcademy.close()

        supportDb.close()
        writableDb.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun backupRestore_schemaV15_roundTripSucceeds() {
        val payload = DeenlipiBackupPayload(
            schemaVersion = 15,
            settings = AppSettingsEntity(id = "default_settings", userName = "তালিব"),
            academyProgress = listOf(
                AcademyProgressEntity(
                    lessonId = "lesson_1_1_tawheed",
                    unitId = "unit_1_aqeedah",
                    isUnlocked = true,
                    isCompleted = true,
                    scorePercent = 100,
                    xpEarned = 25
                )
            )
        )

        val moshi = com.squareup.moshi.Moshi.Builder()
            .addLast(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
            .build()
        val adapter = moshi.adapter(DeenlipiBackupPayload::class.java)

        val json = adapter.toJson(payload)
        assertTrue(json.contains("lesson_1_1_tawheed"))
        assertTrue(json.contains("\"schemaVersion\":15") || json.contains("\"schemaVersion\": 15"))

        val previewResult = BackupRestoreService.validateAndPreviewBackup(json)
        assertTrue(previewResult.isSuccess)
        val preview = previewResult.getOrThrow()
        assertEquals(15, preview.payload.schemaVersion)
        assertEquals(1, preview.payload.academyProgress.size)
        assertEquals("lesson_1_1_tawheed", preview.payload.academyProgress[0].lessonId)
    }

    @Test
    fun ui_islamicAcademyScreen_displaysRoadmapUnitsAndNodes() {
        var openedLessonId: String? = null
        var backPressed = false

        val sampleStats = AcademyUserStats(
            totalXp = 45,
            completedLessonsCount = 2,
            currentStreakDays = 1,
            revisionDueCount = 1
        )
        val sampleProgress = listOf(
            AcademyProgressEntity(
                lessonId = "lesson_1_1_tawheed",
                unitId = "unit_1_aqeedah",
                isUnlocked = true,
                isCompleted = true,
                scorePercent = 100,
                xpEarned = 25
            )
        )

        composeRule.setContent {
            DeenlipiTheme {
                IslamicAcademyScreen(
                    stats = sampleStats,
                    progressList = sampleProgress,
                    onOpenLesson = { openedLessonId = it },
                    onBack = { backPressed = true }
                )
            }
        }

        composeRule.onNodeWithTag("academy_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("academy_header_card").assertIsDisplayed()
        composeRule.onNodeWithTag("academy_total_xp_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("academy_level_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("academy_revision_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("academy_unit_header_unit_1_aqeedah").assertIsDisplayed()

        // Unlocked first lesson node can be clicked
        composeRule.onNodeWithTag("academy_lesson_node_btn_lesson_1_1_tawheed").performClick()
        assertEquals("lesson_1_1_tawheed", openedLessonId)

        // Back button functions
        composeRule.onNodeWithTag("academy_back_btn").performClick()
        assertTrue(backPressed)
    }

    @Test
    fun ui_interactiveLessonScreen_slideAndQuizCompletionFlow() {
        val lesson = IslamicAcademyService.units[0].lessons[0]
        var completedScore = 0
        var completedXp = 0
        var closed = false

        composeRule.setContent {
            DeenlipiTheme {
                InteractiveLessonScreen(
                    lesson = lesson,
                    onLessonCompleted = { score, xp ->
                        completedScore = score
                        completedXp = xp
                    },
                    onClose = { closed = true }
                )
            }
        }

        composeRule.onNodeWithTag("interactive_lesson_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("lesson_slide_card").assertIsDisplayed()
        composeRule.onNodeWithTag("lesson_takeaway_card").assertExists()
        composeRule.onNodeWithTag("lesson_citation_card").assertExists()

        // Navigate through slides
        for (i in 0 until lesson.slides.size) {
            composeRule.onNodeWithTag("lesson_next_btn").performClick()
        }

        // Now in Quiz phase
        composeRule.onNodeWithTag("quiz_card").assertIsDisplayed()
        composeRule.onNodeWithTag("quiz_prompt").assertIsDisplayed()

        // Select the correct option for first question
        val firstQuestion = lesson.quizQuestions[0]
        val correctOpt = firstQuestion.options.first { it.isCorrect }
        composeRule.onNodeWithTag("quiz_option_${correctOpt.id}").performClick()

        // Check answer
        composeRule.onNodeWithTag("quiz_check_btn").performClick()
        composeRule.onNodeWithTag("quiz_feedback_card").assertExists()

        // Continue to finish remaining questions if any
        composeRule.onNodeWithTag("quiz_continue_btn").performClick()

        // If there's a second question, complete it too
        if (lesson.quizQuestions.size > 1) {
            val secondQuestion = lesson.quizQuestions[1]
            val secondCorrect = secondQuestion.options.first { it.isCorrect }
            composeRule.onNodeWithTag("quiz_option_${secondCorrect.id}").performClick()
            composeRule.onNodeWithTag("quiz_check_btn").performClick()
            composeRule.onNodeWithTag("quiz_continue_btn").performClick()
        }

        // Assert completion dialog is shown and rewards awarded
        composeRule.onNodeWithTag("lesson_completion_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("lesson_xp_reward_badge").assertIsDisplayed()
        assertEquals(100, completedScore)
        assertEquals(IslamicAcademyService.XP_PER_PERFECT_LESSON, completedXp)

        // Finish and close
        composeRule.onNodeWithTag("lesson_finish_btn").performClick()
        assertTrue(closed)
    }

    @Test
    fun ui_homeScreen_displaysIslamicAcademyShortcutCard() {
        var openedAcademy = false

        val sampleState = DeenlipiUiState(
            isInitialized = true,
            todayDate = "2026-11-13",
            todayReadableBn = "১৩ নভেম্বর, ২০২৬",
            settings = AppSettingsEntity(darkThemeEnabled = false)
        )

        composeRule.setContent {
            DeenlipiTheme {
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
                    onGoToIslamicAcademy = { openedAcademy = true }
                )
            }
        }

        composeRule.onNodeWithTag("home_lazy_list")
            .performScrollToNode(hasTestTag("home_islamic_academy_card"))
        composeRule.onNodeWithTag("home_islamic_academy_card").assertIsDisplayed()

        composeRule.onNodeWithTag("home_academy_start_btn").performClick()

        assertTrue(openedAcademy)
    }
}

