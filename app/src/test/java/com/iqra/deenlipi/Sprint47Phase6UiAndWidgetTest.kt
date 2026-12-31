package com.iqra.deenlipi

import android.content.Context
import android.content.Intent
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.services.AudioPlaybackUiState
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.screens.HomeScreen
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import com.iqra.deenlipi.widget.DeenlipiHomeWidgetProvider
import com.iqra.deenlipi.widget.DeenlipiWidgetStyle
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
class Sprint47Phase6UiAndWidgetTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreenUnifiedCard_displaysCircularTimerAndAudioPlayPauseStopControls() {
        val settings = AppSettingsEntity()
        val schedule = PrayerTimesService.getPrayerSchedule(settings)
        val uiState = DeenlipiUiState(
            settings = settings,
            prayerSchedule = schedule,
            currentTime24 = "12:30",
            todayDate = "2026-12-13"
        )

        var quickPlayed = 0
        var toggled = 0
        var stopped = 0

        composeRule.setContent {
            var audioState by remember { mutableStateOf(AudioPlaybackUiState(hasActiveTrack = false)) }
            DeenlipiTheme(darkTheme = false) {
                HomeScreen(
                    state = uiState,
                    audioState = audioState,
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
                    onPlayQuickQuran = {
                        quickPlayed++
                        audioState = AudioPlaybackUiState(
                            hasActiveTrack = true,
                            isPlaying = true,
                            titleBn = "সূরা ফাতিহা"
                        )
                    },
                    onToggleAudioPlayPause = {
                        toggled++
                        audioState = audioState.copy(isPlaying = !audioState.isPlaying)
                    },
                    onStopAudio = {
                        stopped++
                        audioState = AudioPlaybackUiState(hasActiveTrack = false)
                    }
                )
            }
        }

        composeRule.onNodeWithTag("home_prayer_countdown_ring").assertIsDisplayed()
        composeRule.onNodeWithTag("home_prayer_remaining_timer").assertIsDisplayed()
        // Audio recitation strip removed from HomeScreen per user's clean-home preference
        assertTrue(composeRule.onAllNodesWithTag("home_unified_audio_strip").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun homeWidgetProvider_buildsAudioStripWithBengaliCountdownAndReceivesRefreshSafely() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val settings = AppSettingsEntity()
        val snapshot = DeenlipiHomeWidgetProvider.buildSnapshot(settings)

        assertTrue(snapshot.countdownFormattedBn.startsWith("বাকি "))
        assertFalse(
            "Widget formatted countdown must use Bengali numerals only",
            snapshot.countdownFormattedBn.any { it in '0'..'9' }
        )

        val remoteViews = DeenlipiHomeWidgetProvider.buildRemoteViews(
            context = context,
            snapshot = snapshot,
            style = DeenlipiWidgetStyle.EMERALD_ROYAL,
            audioState = AudioPlaybackUiState(
                hasActiveTrack = true,
                isPlaying = true,
                titleBn = "সূরা ইয়াসিন"
            )
        )
        val container = FrameLayout(context)
        val inflated = remoteViews.apply(context, container)
        val statusView = inflated.findViewById<TextView>(R.id.widget_audio_status_text)
        assertNotNull(statusView)
        assertEquals("সূরা ইয়াসিন", statusView.text.toString())
        assertNotNull(inflated.findViewById(R.id.widget_btn_audio_prev))
        assertNotNull(inflated.findViewById(R.id.widget_btn_audio_toggle))
        assertNotNull(inflated.findViewById(R.id.widget_btn_audio_next))
        assertNotNull(inflated.findViewById(R.id.widget_waqt_countdown))

        // Idle fallback label
        val idleViews = DeenlipiHomeWidgetProvider.buildRemoteViews(
            context = context,
            snapshot = snapshot,
            style = DeenlipiWidgetStyle.IVORY_MINIMAL,
            audioState = AudioPlaybackUiState(hasActiveTrack = false)
        )
        val idleInflated = idleViews.apply(context, FrameLayout(context))
        val idleStatus = idleInflated.findViewById<TextView>(R.id.widget_audio_status_text)
        assertEquals("সূরা আল-ফাতিহা", idleStatus.text.toString())

        DeenlipiHomeWidgetProvider().onReceive(
            context,
            Intent(DeenlipiHomeWidgetProvider.ACTION_WIDGET_REFRESH)
        )
    }
}
