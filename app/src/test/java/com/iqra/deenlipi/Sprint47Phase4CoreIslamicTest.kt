package com.iqra.deenlipi

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.media3.session.MediaSessionService
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.DhikrEntity
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.services.AppSoundFeedbackService
import com.iqra.deenlipi.services.DeenlipiAudioController
import com.iqra.deenlipi.services.DeenlipiMediaPlaybackService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.ui.screens.DigitalTasbihScreen
import com.iqra.deenlipi.ui.screens.IslamicQuizHubScreen
import com.iqra.deenlipi.ui.screens.QuranReaderScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint47Phase4CoreIslamicTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun quranSajdahDataset_matchesAll15VerifiedTilawatLocationsAndRendersBadge() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val expected = listOf(
            7 to 206, 13 to 15, 16 to 50, 17 to 109, 19 to 58,
            22 to 18, 22 to 77, 25 to 60, 27 to 26, 32 to 15,
            38 to 24, 41 to 38, 53 to 62, 84 to 21, 96 to 19
        )
        assertEquals(14, QuranService.SAJDAH_SURAH_NUMBERS.size)
        expected.forEach { (surahNum, ayahNum) ->
            assertTrue("Expected Sajdah Surah $surahNum", QuranService.isSajdahSurah(surahNum))
            assertTrue("Expected Sajdah Ayah $surahNum:$ayahNum", QuranService.isSajdahAyah(surahNum, ayahNum))
            val detail = QuranService.loadSurah(context, surahNum)
            assertNotNull(detail)
            val ayah = detail!!.ayahs.firstOrNull { it.numberInSurah == ayahNum }
            assertNotNull(ayah)
            assertTrue("JSON sajda flag expected for $surahNum:$ayahNum", ayah!!.sajda)
        }

        // Verify Surah 96 renders Sajdah badge on Ayah 19
        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                QuranReaderScreen(
                    surahNumber = 96,
                    initialAyahNumber = 19,
                    bookmarks = emptyList(),
                    goal = QuranGoalEntity(arabicFontSize = 24f, bengaliFontSize = 15f, showTranslation = true),
                    onBack = {},
                    onNavigateSurah = { _, _ -> },
                    onToggleBookmark = { _, _, _, _ -> },
                    onRecordRead = { _, _, _, _ -> },
                    onUpdateDisplaySettings = { _, _, _ -> }
                )
            }
        }
        composeRule.onNodeWithTag("ayah_sajdah_badge_96_19", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun quranAyahAudio_unifiedOntoMedia3ControllerUpdatesStateSynchronously() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val controller = Robolectric.buildService(DeenlipiMediaPlaybackService::class.java).create()
        val binder = controller.get().onBind(Intent(MediaSessionService.SERVICE_INTERFACE))
        Shadows.shadowOf(context as Application).setComponentNameAndServiceForBindService(
            ComponentName(context, DeenlipiMediaPlaybackService::class.java),
            binder
        )
        try {
            val surah1 = QuranService.loadSurah(context, 1)!!
            DeenlipiAudioController.playQuranAyahSequence(context, surah1, startAyahIndex = 2, autoAdvance = false)
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            val snap = DeenlipiAudioController.uiState.value
            assertTrue(snap.hasActiveTrack)
            assertEquals(1, snap.surahNumber)
            assertEquals(surah1.ayahs[2].numberInSurah, snap.ayahNumber)
            assertTrue(snap.trackId.startsWith("quran_ayah_1_"))
        } finally {
            DeenlipiAudioController.stopPlayback(context, clearBookmark = true)
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            controller.destroy()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun digitalTasbih_neverSwitchesDhikrAutomaticallyOnTapsOrTargetCompletion() {
        val dhikrs = listOf(
            DhikrEntity(
                id = "default_subhanallah",
                nameBn = "সুবহানাল্লাহ",
                arabicText = "سُبْحَانَ اللّٰهِ",
                pronunciationBn = "সুবহানাল্লাহ",
                meaningBn = "আল্লাহ পবিত্র।",
                targetCount = 2,
                currentCount = 0
            ),
            DhikrEntity(
                id = "default_alhamdulillah",
                nameBn = "আলহামদুলিল্লাহ",
                arabicText = "اَلْحَمْدُ لِلّٰهِ",
                pronunciationBn = "আলহামদুলিল্লাহ",
                meaningBn = "সকল প্রশংসা আল্লাহর।",
                targetCount = 33,
                currentCount = 0
            )
        )
        var incrementCalls = 0
        var activeId: String? = "default_subhanallah"

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                DigitalTasbihScreen(
                    dhikrs = dhikrs,
                    activeDhikrId = activeId,
                    tasbihSessions = emptyList(),
                    onSelectDhikr = { activeId = it },
                    onIncrementDhikr = { d, _ ->
                        incrementCalls++
                        // Verify incremented item is always SubhanAllah
                        assertEquals("default_subhanallah", d.id)
                    },
                    onDecrementDhikr = {},
                    onResetDhikr = { _, _ -> },
                    onSaveCustomDhikr = { _, _, _, _, _ -> },
                    onDeleteCustomDhikr = {},
                    onBack = {},
                    initialSoundEnabled = false,
                    initialHapticEnabled = false
                )
            }
        }

        val wheel = composeRule.onNodeWithTag("tasbih_large_counter_button")
        wheel.performClick()
        wheel.performClick()
        wheel.performClick()

        assertEquals(3, incrementCalls)
        assertEquals("default_subhanallah", activeId)
        composeRule.onNodeWithText("তাসবীহ · সুবহানাল্লাহ").assertIsDisplayed()
    }

    @Test
    fun islamicQuiz_soundTogglePersistsPreferenceCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppSoundFeedbackService.setQuizSoundEnabled(context, true)
        assertTrue(AppSoundFeedbackService.isQuizSoundEnabled(context))

        composeRule.setContent {
            DeenlipiTheme(darkTheme = false) {
                IslamicQuizHubScreen(
                    currentStreakDays = 4,
                    totalXp = 220,
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithTag("quiz_sound_toggle_btn").performClick()
        assertFalse(AppSoundFeedbackService.isQuizSoundEnabled(context))

        composeRule.onNodeWithTag("quiz_sound_toggle_btn").performClick()
        assertTrue(AppSoundFeedbackService.isQuizSoundEnabled(context))
    }
}
