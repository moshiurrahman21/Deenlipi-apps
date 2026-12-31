package com.iqra.deenlipi

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSessionService
import androidx.test.core.app.ApplicationProvider
import com.iqra.deenlipi.services.AudioContentType
import com.iqra.deenlipi.services.AudioPlaybackUiState
import com.iqra.deenlipi.services.DeenlipiAudioCatalog
import com.iqra.deenlipi.services.DeenlipiAudioController
import com.iqra.deenlipi.services.DeenlipiMediaPlaybackService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.SavedAudioResumeInfo
import com.iqra.deenlipi.ui.screens.AudioLibraryScreen
import com.iqra.deenlipi.ui.screens.MiniAudioPlayerBar
import com.iqra.deenlipi.ui.theme.DeenlipiTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.android.controller.ServiceController
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Sprint31AudioLifecycleTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    private fun startAndBindPlaybackService(): ServiceController<DeenlipiMediaPlaybackService> {
        val controller = Robolectric.buildService(DeenlipiMediaPlaybackService::class.java).create()
        val service = controller.get()
        val binder = service.onBind(Intent(MediaSessionService.SERVICE_INTERFACE))
        Shadows.shadowOf(context as Application).setComponentNameAndServiceForBindService(
            ComponentName(context, DeenlipiMediaPlaybackService::class.java),
            binder
        )
        return controller
    }

    private fun cleanupService(controller: ServiceController<DeenlipiMediaPlaybackService>) {
        DeenlipiAudioController.stopPlayback(context, clearBookmark = true)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        controller.destroy()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        DeenlipiAudioController.setPersistCallback(null)
        DeenlipiMediaPlaybackService.setServiceRunningForTest(false)
        DeenlipiAudioController.stopPlayback(context, clearBookmark = true)
    }

    @After
    fun tearDown() {
        DeenlipiAudioController.setPersistCallback(null)
        DeenlipiMediaPlaybackService.setServiceRunningForTest(false)
        DeenlipiAudioController.stopPlayback(context, clearBookmark = true)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun closeMiniPlayer_hidesOnlyUiAndPreservesPlaybackServiceAndBookmark() {
        val surahs = QuranService.getSurahsMeta(context)
        val kahf = surahs.first { it.number == 18 }
        val serviceController = startAndBindPlaybackService()
        try {
            DeenlipiAudioController.playQuranSurah(context, kahf, surahs, "alafasy", startPositionMs = 31_000L)
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            // Confirm initial playback state has visible Mini Player
            val activeState = DeenlipiAudioController.uiState.value
            assertTrue(activeState.hasActiveTrack)
            assertFalse(activeState.isMiniPlayerDismissed)
            assertTrue(activeState.shouldShowMiniPlayer)
            assertNotNull(activeState.resumeBookmark)
            assertEquals(31_000L, activeState.resumeBookmark?.positionMs)

            // Close Mini Player (X) — must hide ONLY UI, leaving playback, service, and bookmark intact
            DeenlipiAudioController.dismissMiniPlayer()

            val dismissedState = DeenlipiAudioController.uiState.value
            assertTrue("Active track must stay alive", dismissedState.hasActiveTrack)
            assertTrue("Mini player dismissed flag must be set", dismissedState.isMiniPlayerDismissed)
            assertFalse("Floating Mini Player must hide", dismissedState.shouldShowMiniPlayer)
            assertTrue("Playback service must remain running", DeenlipiMediaPlaybackService.isServiceRunning)
            assertEquals(18, dismissedState.resumeBookmark?.surahNumber)
            assertNotNull(dismissedState.resumeBookmark)
        } finally {
            cleanupService(serviceController)
        }
    }

    @Test
    fun stopPlayback_clearsActiveStateHidesMiniPlayerAndPreservesBookmark() {
        val surahs = QuranService.getSurahsMeta(context)
        val mulk = surahs.first { it.number == 67 }
        var persistedSurah = -1
        var persistedPos = -1L

        val serviceController = startAndBindPlaybackService()
        try {
            DeenlipiAudioController.setPersistCallback { _, _, _, surahNum, posMs ->
                persistedSurah = surahNum
                persistedPos = posMs
            }
            DeenlipiAudioController.playQuranSurah(context, mulk, surahs, "alafasy", startPositionMs = 54_000L)
            DeenlipiAudioController.dismissMiniPlayer()
            assertTrue(DeenlipiAudioController.uiState.value.hasActiveTrack)

            // Explicit Stop Audio action must clear active state, reset dismissed flag, and keep bookmark
            DeenlipiAudioController.stopPlayback(context, clearBookmark = false)
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            val stoppedState = DeenlipiAudioController.uiState.value
            assertFalse(stoppedState.hasActiveTrack)
            assertFalse(stoppedState.isPlaying)
            assertFalse(stoppedState.isBuffering)
            assertFalse(stoppedState.isMiniPlayerDismissed)
            assertFalse(stoppedState.shouldShowMiniPlayer)
            assertNotNull("Bookmark must remain after stopping audio", stoppedState.resumeBookmark)
            assertEquals(67, stoppedState.resumeBookmark?.surahNumber)
            assertEquals(54_000L, stoppedState.resumeBookmark?.positionMs)
            assertEquals(67, persistedSurah)
            assertEquals(54_000L, persistedPos)

            // Reset/Restore explicit clear still erases bookmark when requested
            DeenlipiAudioController.stopPlayback(context, clearBookmark = true)
            assertNull(DeenlipiAudioController.uiState.value.resumeBookmark)
        } finally {
            cleanupService(serviceController)
        }
    }

    @Test
    fun composeUi_closeVsStopOnMiniPlayerAndHeroCardTriggerDistinctActions() {
        val surahs = QuranService.getSurahsMeta(context)
        val yasin = surahs.first { it.number == 36 }
        var openAudioCount = 0
        var dismissCount = 0
        var stopCount = 0

        val sampleState = AudioPlaybackUiState(
            hasActiveTrack = true,
            isMiniPlayerDismissed = false,
            contentType = AudioContentType.QURAN_SURAH,
            trackId = "quran_alafasy_36",
            titleBn = "সূরা ${yasin.nameBn}",
            subtitleBn = "মিশারী রশীদ আল-আফাসী • ${yasin.meaningBn}",
            surahNumber = 36,
            reciterId = "alafasy",
            isPlaying = true,
            positionMs = 15_000L,
            durationMs = 180_000L,
            resumeBookmark = SavedAudioResumeInfo(
                contentType = AudioContentType.QURAN_SURAH,
                trackId = "quran_alafasy_36",
                titleBn = "সূরা ${yasin.nameBn}",
                subtitleBn = "মিশারী রশীদ আল-আফাসী",
                attributionNoteBn = "",
                surahNumber = 36,
                reciterId = "alafasy",
                positionMs = 15_000L,
                durationMs = 180_000L
            )
        )

        composeRule.setContent {
            DeenlipiTheme {
                MiniAudioPlayerBar(
                    audioState = sampleState,
                    onOpenAudioLibrary = { openAudioCount++ },
                    onTogglePlayPause = {},
                    onSkipNext = {},
                    onDismiss = { dismissCount++ },
                    onStop = { stopCount++ }
                )
            }
        }

        composeRule.onNodeWithTag("mini_audio_player_bar").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("অডিও সম্পূর্ণ বন্ধ করুন").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("মিনি প্লেয়ার লুকান").assertIsDisplayed()

        // Tapping Close (X) must call onDismiss ONLY, never onStop
        composeRule.onNodeWithTag("mini_audio_close_btn").performClick()
        assertEquals(1, dismissCount)
        assertEquals(0, stopCount)

        // Tapping Stop must call onStop ONLY, never onDismiss again
        composeRule.onNodeWithTag("mini_audio_stop_btn").performClick()
        assertEquals(1, dismissCount)
        assertEquals(1, stopCount)
    }

    @Test
    fun composeUi_closingMiniPlayerHidesBarWhileAudioLibraryRetainsHeroAndStopRestoresResumeCard() {
        val surahs = QuranService.getSurahsMeta(context)
        val rahman = surahs.first { it.number == 55 }
        val serviceController = startAndBindPlaybackService()
        try {
            DeenlipiAudioController.playQuranSurah(context, rahman, surahs, "alafasy", startPositionMs = 72_000L)
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            composeRule.setContent {
                val liveState by DeenlipiAudioController.uiState.collectAsStateWithLifecycle()
                DeenlipiTheme {
                    AudioLibraryScreen(
                        audioState = liveState,
                        preferredReciterId = "alafasy",
                        onSelectReciter = {},
                        onPlayQuranSurah = { _, _, _ -> },
                        onPlayNasheed = {},
                        onTogglePlayPause = {},
                        onSeekTo = {},
                        onSkipNext = {},
                        onSkipPrevious = {},
                        onStop = { DeenlipiAudioController.stopPlayback(context) },
                        onOpenSurahInReader = {},
                        onBack = {}
                    )
                    MiniAudioPlayerBar(
                        audioState = liveState,
                        onOpenAudioLibrary = {},
                        onTogglePlayPause = {},
                        onSkipNext = {},
                        onDismiss = { DeenlipiAudioController.dismissMiniPlayer() },
                        onStop = { DeenlipiAudioController.stopPlayback(context) }
                    )
                }
            }

            composeRule.onNodeWithTag("mini_audio_player_bar").assertIsDisplayed()
            composeRule.onNodeWithTag("active_audio_hero_card").assertIsDisplayed()
            composeRule.onNodeWithTag("audio_hero_stop_btn").assertIsDisplayed()
            composeRule.onNodeWithText("থামান").assertIsDisplayed()

            // Close Mini Player -> Mini Player vanishes, Hero Card stays active
            composeRule.onNodeWithTag("mini_audio_close_btn").performClick()
            composeRule.waitForIdle()
            assertTrue(composeRule.onAllNodesWithTag("mini_audio_player_bar").fetchSemanticsNodes().isEmpty())
            composeRule.onNodeWithTag("active_audio_hero_card").assertIsDisplayed()
            assertTrue(DeenlipiAudioController.uiState.value.hasActiveTrack)

            // Tap Hero Stop -> Active playback stops, Hero Card hides, ResumeAudioCard stays with position
            composeRule.onNodeWithTag("audio_hero_stop_btn").performClick()
            composeRule.waitForIdle()
            assertTrue(composeRule.onAllNodesWithTag("active_audio_hero_card").fetchSemanticsNodes().isEmpty())
            composeRule.onNodeWithTag("audio_resume_play_btn").assertIsDisplayed()
            assertEquals(55, DeenlipiAudioController.uiState.value.resumeBookmark?.surahNumber)
        } finally {
            cleanupService(serviceController)
        }
    }

    @Test
    fun backgroundReturn_revealsMiniPlayerWhileConfigChangePreservesDismissedState() {
        val surahs = QuranService.getSurahsMeta(context)
        val baqarah = surahs.first { it.number == 2 }
        val reciter = DeenlipiAudioCatalog.findReciter("alafasy")

        val serviceController = Robolectric.buildService(DeenlipiMediaPlaybackService::class.java).create()
        val service = serviceController.get()
        try {
            assertTrue(DeenlipiMediaPlaybackService.isServiceRunning)
            val session = service.currentSessionForTest()
            assertNotNull(session)
            val mediaItem = DeenlipiAudioCatalog.buildQuranMediaItem(baqarah, reciter)
            session!!.player.setMediaItem(mediaItem)

            // Bind Robolectric service binder so MediaController.Builder connects in-process to real MediaSession
            val serviceIntent = Intent(androidx.media3.session.MediaSessionService.SERVICE_INTERFACE)
            val binder = service.onBind(serviceIntent)
            Shadows.shadowOf(ApplicationProvider.getApplicationContext<Application>())
                .setComponentNameAndServiceForBindService(
                    ComponentName(context, DeenlipiMediaPlaybackService::class.java),
                    binder
                )

            // Simulate user dismissed Mini Player while audio remained active in background service
            DeenlipiAudioController.syncMediaItemFromService(
                item = mediaItem,
                positionMs = 19_500L,
                durationMs = 200_000L,
                isPlaying = true,
                isBuffering = false
            )
            DeenlipiAudioController.dismissMiniPlayer()
            assertFalse(DeenlipiAudioController.uiState.value.shouldShowMiniPlayer)

            // Same-session rotation/config-change must NOT prematurely un-dismiss Mini Player
            DeenlipiAudioController.reconnectIfServiceRunning(context, restoreMiniPlayer = false)
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            assertTrue(DeenlipiAudioController.uiState.value.isMiniPlayerDismissed)
            assertFalse(DeenlipiAudioController.uiState.value.shouldShowMiniPlayer)

            // App returning to foreground when background audio is active MUST reconnect and reveal Mini Player
            DeenlipiAudioController.reconnectIfServiceRunning(context, restoreMiniPlayer = true)
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            assertFalse(
                "Returning to app while audio service runs must reveal Mini Player again",
                DeenlipiAudioController.uiState.value.isMiniPlayerDismissed
            )
            assertTrue(DeenlipiAudioController.uiState.value.shouldShowMiniPlayer)

            // Verify MediaSession Stop custom layout is configured with STOP icon
            val customButtons = session.customLayout
            assertTrue(
                "MediaSession must expose notification Stop action button",
                customButtons.any {
                    it.icon == CommandButton.ICON_STOP &&
                        it.sessionCommand?.customAction == DeenlipiMediaPlaybackService.ACTION_STOP_PLAYBACK
                }
            )
        } finally {
            DeenlipiAudioController.releaseController()
            serviceController.destroy()
        }
        assertFalse(DeenlipiMediaPlaybackService.isServiceRunning)
    }

    @Test
    fun serviceNotificationStopAction_stopsServiceClearsPlaybackAndPersistsBookmark() {
        val surahs = QuranService.getSurahsMeta(context)
        val fatiha = surahs.first { it.number == 1 }
        val reciter = DeenlipiAudioCatalog.findReciter("alafasy")
        var persistedTrackId = ""
        var persistedPos = -1L

        DeenlipiAudioController.setPersistCallback { _, trackId, _, _, posMs ->
            persistedTrackId = trackId
            persistedPos = posMs
        }

        val serviceController = Robolectric.buildService(DeenlipiMediaPlaybackService::class.java).create()
        val service = serviceController.get()
        try {
            val firstSession = service.currentSessionForTest()
            assertNotNull(firstSession)

            // Calling onCreate again must not spawn duplicate MediaSession instance
            service.onCreate()
            assertSame(firstSession, service.currentSessionForTest())

            val item = DeenlipiAudioCatalog.buildQuranMediaItem(fatiha, reciter)
            firstSession!!.player.setMediaItem(item)
            firstSession.player.seekTo(12_000L)
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            DeenlipiAudioController.syncMediaItemFromService(
                item = item,
                positionMs = 12_000L,
                durationMs = 45_000L,
                isPlaying = true,
                isBuffering = false
            )
            DeenlipiAudioController.dismissMiniPlayer()
            assertTrue(DeenlipiAudioController.uiState.value.hasActiveTrack)

            // Simulate notification Stop action arriving at the Service
            service.onStartCommand(
                Intent(context, DeenlipiMediaPlaybackService::class.java)
                    .setAction(DeenlipiMediaPlaybackService.ACTION_STOP_PLAYBACK),
                0,
                1
            )
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            assertEquals(0, firstSession.player.mediaItemCount)
            assertEquals(Player.STATE_IDLE, firstSession.player.playbackState)
            assertTrue(Shadows.shadowOf(service).isStoppedBySelf)
            assertFalse(DeenlipiAudioController.uiState.value.hasActiveTrack)
            assertFalse(DeenlipiAudioController.uiState.value.shouldShowMiniPlayer)
            assertNotNull(DeenlipiAudioController.uiState.value.resumeBookmark)
            assertEquals("quran_alafasy_1", persistedTrackId)
            assertTrue(persistedPos >= 0L)
        } finally {
            serviceController.destroy()
        }
    }

    @Test
    fun serviceOnTaskRemoved_stopsWhenIdleAndContinuesWhenPlaying() {
        val surahs = QuranService.getSurahsMeta(context)
        val ikhlas = surahs.first { it.number == 112 }
        val reciter = DeenlipiAudioCatalog.findReciter("alafasy")

        // Case 1: Active playback (`playWhenReady = true` and item present) survives task removal
        val activeController = Robolectric.buildService(DeenlipiMediaPlaybackService::class.java).create()
        val activeService = activeController.get()
        try {
            val player = activeService.currentSessionForTest()!!.player
            player.setMediaItem(DeenlipiAudioCatalog.buildQuranMediaItem(ikhlas, reciter))
            player.playWhenReady = true
            activeService.onTaskRemoved(null)
            assertFalse(Shadows.shadowOf(activeService).isStoppedBySelf)
        } finally {
            activeController.destroy()
        }

        // Case 2: Paused / empty player stops cleanly on task removal
        val idleController = Robolectric.buildService(DeenlipiMediaPlaybackService::class.java).create()
        val idleService = idleController.get()
        try {
            idleService.onTaskRemoved(null)
            assertTrue(Shadows.shadowOf(idleService).isStoppedBySelf)
        } finally {
            idleController.destroy()
        }
    }

    @Test
    fun coldLaunchRestoreAndAsyncPlayStopRace_neverShowMiniPlayerUnexpectedly() {
        val surahs = QuranService.getSurahsMeta(context)
        val nas = surahs.first { it.number == 114 }

        // Cold launch with saved bookmark keeps Mini Player hidden
        DeenlipiAudioController.restoreSavedStateIfIdle(
            lastAudioType = "QURAN",
            lastAudioTrackId = "quran_alafasy_114",
            lastAudioReciterId = "alafasy",
            lastAudioSurahNumber = 114,
            lastAudioPositionMs = 9_500L,
            surahs = surahs
        )
        assertFalse(DeenlipiAudioController.uiState.value.hasActiveTrack)
        assertFalse(DeenlipiAudioController.uiState.value.shouldShowMiniPlayer)
        assertNotNull(DeenlipiAudioController.uiState.value.resumeBookmark)

        // Reconnect while idle stays no-op
        DeenlipiAudioController.reconnectIfServiceRunning(context, restoreMiniPlayer = true)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertFalse(DeenlipiAudioController.uiState.value.hasActiveTrack)

        // Immediate Play -> Stop before async MediaController completes must never resurrect playback
        val serviceController = startAndBindPlaybackService()
        try {
            DeenlipiAudioController.playQuranSurah(context, nas, surahs, "alafasy", 2_000L)
            DeenlipiAudioController.stopPlayback(context, clearBookmark = false)
            Shadows.shadowOf(Looper.getMainLooper()).idle()

            val finalState = DeenlipiAudioController.uiState.value
            assertFalse(finalState.hasActiveTrack)
            assertFalse(finalState.isPlaying)
            assertFalse(finalState.shouldShowMiniPlayer)
            assertEquals(2_000L, finalState.resumeBookmark?.positionMs)
        } finally {
            cleanupService(serviceController)
        }
    }
}

