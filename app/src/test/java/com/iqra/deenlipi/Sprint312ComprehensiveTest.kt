package com.iqra.deenlipi

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.services.AfterPrayerAmalService
import com.iqra.deenlipi.services.AppSoundFeedbackService
import com.iqra.deenlipi.services.InspirationQuote
import com.iqra.deenlipi.services.IslamicAcademyService
import com.iqra.deenlipi.services.IslamicInspirationShareService
import com.iqra.deenlipi.services.QuoteCategory
import com.iqra.deenlipi.services.ShareCardTemplate
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.screens.ProfileScreen
import org.junit.After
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
class Sprint312ComprehensiveTest {

    @get:Rule
    val composeRule = createComposeRule()

    @After
    fun tearDown() {
        AppSoundFeedbackService.shutdown()
    }

    // =========================================================================
    // 1. Database Migration 15 -> 16 & Data Safety Tests
    // =========================================================================
    @Test
    fun migration15To16_addsSoundSettingsColumnsWithoutDataLoss() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_15_16.db"
        context.deleteDatabase(dbName)

        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(15) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    // Create v15 app_settings
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `app_settings` (
                            `id` TEXT NOT NULL,
                            `userName` TEXT NOT NULL,
                            `districtId` TEXT NOT NULL,
                            `tasbihCompletionSoundEnabled` INTEGER NOT NULL,
                            PRIMARY KEY(`id`)
                        )
                        """.trimIndent()
                    )
                    // Insert existing user settings
                    db.execSQL(
                        """
                        INSERT INTO `app_settings` (`id`, `userName`, `districtId`, `tasbihCompletionSoundEnabled`)
                        VALUES ('default_settings', 'আব্দুল্লাহ', 'dhaka', 1)
                        """.trimIndent()
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
            })
            .build()

        val db = FrameworkSQLiteOpenHelperFactory().create(config).writableDatabase

        // Execute MIGRATION_15_16
        DeenlipiDatabase.MIGRATION_15_16.migrate(db)

        // Verify existing user data is intact
        val cursor = db.query("SELECT userName, districtId, taskCompletionSoundEnabled, quizFeedbackSoundEnabled, quizSpokenAlhamdulillahEnabled, quizFeedbackHapticEnabled FROM app_settings WHERE id = 'default_settings'")
        assertTrue("Query must return record", cursor.moveToFirst())
        assertEquals("আব্দুল্লাহ", cursor.getString(0))
        assertEquals("dhaka", cursor.getString(1))
        // Verify new columns default to 1 (true)
        assertEquals(1, cursor.getInt(2))
        assertEquals(1, cursor.getInt(3))
        assertEquals(1, cursor.getInt(4))
        assertEquals(1, cursor.getInt(5))
        cursor.close()
        db.close()
    }

    // =========================================================================
    // 2. Sound & Feedback Service Tests
    // =========================================================================
    @Test
    fun appSoundFeedbackService_gentleSoundsAndHapticSafe() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Must execute safely with enabled=true and enabled=false without throwing
        AppSoundFeedbackService.playTaskCompletionSound(context, enabled = true)
        AppSoundFeedbackService.playTaskCompletionSound(context, enabled = false)

        AppSoundFeedbackService.playQuizCorrect(context, soundEnabled = true, hapticEnabled = true, spokenAlhamdulillahEnabled = false)
        AppSoundFeedbackService.playQuizIncorrect(context, soundEnabled = true, hapticEnabled = true)
        AppSoundFeedbackService.performHapticTap(context, enabled = true)

        // TTS graceful init
        AppSoundFeedbackService.initTts(context)
        // Shutdown cleans up safely
        AppSoundFeedbackService.shutdown()
    }

    // =========================================================================
    // 3. Fajr & Maghrib 3 Quls (After-Prayer Adhkar) Tests
    // =========================================================================
    @Test
    fun afterPrayerAmal_threeQulsVerification() {
        val threeQuls = AfterPrayerAmalService.threeQulList
        assertEquals("Must contain 3 Surahs (Ikhlas, Falaq, Nas)", 3, threeQuls.size)

        // Surah Al-Ikhlas (112)
        assertEquals(112, threeQuls[0].surahNumber)
        assertTrue(threeQuls[0].titleBn.contains("ইখলাস"))
        assertTrue(threeQuls[0].fullArabicText.contains("قُلْ هُوَ اللّٰهُ اَحَدٌ"))
        assertTrue(threeQuls[0].fullArabicText.contains("وَلَمْ يَكُنْ لَّهٗ كُفُوًا اَحَدٌ"))
        assertEquals(3, threeQuls[0].targetCount)

        // Surah Al-Falaq (113)
        assertEquals(113, threeQuls[1].surahNumber)
        assertTrue(threeQuls[1].titleBn.contains("ফালাক"))
        assertTrue(threeQuls[1].fullArabicText.contains("قُلْ اَعُوْذُ بِرَبِّ الْفَلَقِ"))
        assertEquals(3, threeQuls[1].targetCount)

        // Surah An-Nas (114)
        assertEquals(114, threeQuls[2].surahNumber)
        assertTrue(threeQuls[2].titleBn.contains("নাস"))
        assertTrue(threeQuls[2].fullArabicText.contains("قُلْ اَعُوْذُ بِرَبِّ النَّاسِ"))
        assertEquals(3, threeQuls[2].targetCount)

        // Target count logic: Fajr and Maghrib should require 3 times, others 1
        assertEquals(3, AfterPrayerAmalService.getTargetCountForPrayer("muawwidhat", "fajr"))
        assertEquals(3, AfterPrayerAmalService.getTargetCountForPrayer("muawwidhat", "maghrib"))
        assertEquals(1, AfterPrayerAmalService.getTargetCountForPrayer("muawwidhat", "dhuhr"))
        assertEquals(1, AfterPrayerAmalService.getTargetCountForPrayer("muawwidhat", "asr"))
        assertEquals(1, AfterPrayerAmalService.getTargetCountForPrayer("muawwidhat", "isha"))
    }

    // =========================================================================
    // 4. Islamic Knowledge Academy 12 Units Expansion Tests
    // =========================================================================
    @Test
    fun islamicAcademy_12UnitsCompleteCurriculumIntegrity() {
        val units = IslamicAcademyService.units
        assertEquals("Must have 12 Units", 12, units.size)

        val allLessons = IslamicAcademyService.getAllLessons()
        assertTrue("Must have at least 24 lessons across 12 units", allLessons.size >= 24)

        // Verify Unit 1 through Unit 12 IDs and Titles
        assertEquals("unit_1_aqeedah", units[0].id)
        assertTrue(units[0].titleBn.contains("আকীদা"))

        assertEquals("unit_2_taharah", units[1].id)
        assertTrue(units[1].titleBn.contains("তাহারাত"))

        assertEquals("unit_3_salah", units[2].id)
        assertTrue(units[2].titleBn.contains("সালাত"))

        assertEquals("unit_4_sawm", units[3].id)
        assertTrue(units[3].titleBn.contains("সিয়াম"))

        assertEquals("unit_5_zakat", units[4].id)
        assertTrue(units[4].titleBn.contains("যাকাত"))

        assertEquals("unit_6_quran", units[5].id)
        assertTrue(units[5].titleBn.contains("কুরআন"))

        assertEquals("unit_7_dua_dhikr", units[6].id)
        assertTrue(units[6].titleBn.contains("দুআ"))

        assertEquals("unit_8_seerah", units[7].id)
        assertTrue(units[7].titleBn.contains("সীরাতুন নবী"))

        assertEquals("unit_9_adab", units[8].id)
        assertTrue(units[8].titleBn.contains("আদব"))

        assertEquals("unit_10_family_society", units[9].id)
        assertTrue(units[9].titleBn.contains("পারিবারিক"))

        assertEquals("unit_11_halal_rizq", units[10].id)
        assertTrue(units[10].titleBn.contains("হালাল রিযিক"))

        assertEquals("unit_12_tawbah_akhirah", units[11].id)
        assertTrue(units[11].titleBn.contains("তাওবা"))

        // Every lesson must have valid slides, quizzes, authentic citations and positive XP
        allLessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} must have slides", lesson.slides.isNotEmpty())
            assertTrue("Lesson ${lesson.id} must have quiz questions", lesson.quizQuestions.isNotEmpty())
            assertTrue("Lesson ${lesson.id} XP must be positive", lesson.xpReward > 0)

            lesson.slides.forEach { slide ->
                assertTrue("Slide title must not be blank", slide.titleBn.isNotBlank())
                assertTrue("Slide content must not be blank", slide.contentBn.isNotBlank())
                assertTrue("Citation must not be blank", slide.citationBn.isNotBlank())
            }

            lesson.quizQuestions.forEach { q ->
                assertTrue("Prompt must not be blank", q.promptBn.isNotBlank())
                assertTrue("Must have at least 2 options", q.options.size >= 2)
                assertTrue("Must have explanation", q.explanationBn.isNotBlank())
                assertTrue("Must have citation", q.citationBn.isNotBlank())
                val correctCount = q.options.count { it.isCorrect }
                assertEquals("Question ${q.id} must have exactly 1 correct option", 1, correctCount)
            }
        }
    }

    // =========================================================================
    // 5. Settings Screen Sound & Feedback Category Tests
    // =========================================================================
    @Test
    fun settingsScreen_soundAndFeedbackCategoryRendered() {
        var updatedSettings: AppSettingsEntity? = null

        composeRule.setContent {
            ProfileScreen(
                state = DeenlipiUiState(settings = AppSettingsEntity()),
                backupPreview = null,
                onUpdateSettings = { transform ->
                    updatedSettings = transform(AppSettingsEntity())
                },
                onExportBackupJson = {},
                onPreviewRestoreJson = {},
                onConfirmRestore = {},
                onCancelRestorePreview = {},
                onLoadDemoData = {},
                onResetAllData = {},
                onTriggerOverlayTest = {},
                onShowToast = {}
            )
        }

        // Scroll in profile_lazy_list and verify Sound & Feedback Card exists
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToNode(hasTestTag("sound_and_feedback_card"))
        composeRule.onNodeWithTag("sound_and_feedback_card").assertExists()
        composeRule.onNodeWithTag("task_completion_sound_switch", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("quiz_sound_switch", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("quiz_voice_switch", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("quiz_haptic_switch", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("test_sound_button", useUnmergedTree = true).assertExists()

        // Toggle task completion sound
        composeRule.onNodeWithTag("task_completion_sound_switch", useUnmergedTree = true).performClick()
        assertNotNull(updatedSettings)
        assertFalse(updatedSettings!!.taskCompletionSoundEnabled)
    }

    // =========================================================================
    // 6. Share Card Eid Greetings & Takbirat-e-Tashreeq Tests
    // =========================================================================
    @Test
    fun shareCards_eidGreetingsAndTakbiratTashreeqVerification() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val eidQuotes = IslamicInspirationShareService.curatedQuotes.filter { it.category == QuoteCategory.EID }
        assertTrue("Must have curated Eid cards", eidQuotes.isNotEmpty())

        // Verify Takbirat-e-Tashreeq quote exists with Dhul Hijjah 9-13 note
        val takbiratQuote = eidQuotes.firstOrNull { it.id == "eid_takbirat_tashreeq" }
        assertNotNull("Takbirat-e-Tashreeq card must exist", takbiratQuote)
        assertTrue(takbiratQuote!!.arabicText!!.contains("اللَّهُ أَكْبَرُ"))
        assertTrue(takbiratQuote.bengaliText.contains("৯ই জিলহজ ফজর থেকে ১৩ই জিলহজ আসর"))
        assertTrue(takbiratQuote.sourceBn.contains("মুসান্নাফ ইবনে আবি শাইবাহ্"))

        // Verify bitmap rendering for 1080x1080 card with custom sender name
        val bitmap = IslamicInspirationShareService.renderInspirationBitmap(
            context = context,
            quote = takbiratQuote,
            template = ShareCardTemplate.EMERALD_GOLD,
            customNote = "মুহাম্মদ মোস্তফা"
        )
        assertNotNull(bitmap)
        assertEquals(1080, bitmap.width)
        assertEquals(1080, bitmap.height)
    }
}

