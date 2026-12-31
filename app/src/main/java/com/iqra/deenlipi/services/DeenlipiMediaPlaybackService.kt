package com.iqra.deenlipi.services

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.annotation.VisibleForTesting
import androidx.core.app.ServiceCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.iqra.deenlipi.MainActivity
import com.iqra.deenlipi.R
import com.iqra.deenlipi.widget.DeenlipiHomeWidgetProvider
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

/**
 * Background Media3 MediaSessionService providing system media notification,
 * lock screen controls, audio focus management, and cross-screen audio continuity.
 * Single-instance player guarantees only one Surah or track plays at a time.
 */
@OptIn(UnstableApi::class)
class DeenlipiMediaPlaybackService : MediaSessionService() {

    companion object {
        const val ACTION_STOP_PLAYBACK = "com.iqra.deenlipi.AUDIO_STOP_PLAYBACK"
        private const val MEDIA_SESSION_ID = "deenlipi_media_session"

        @Volatile
        var isServiceRunning: Boolean = false
            private set

        @VisibleForTesting
        internal fun setServiceRunningForTest(running: Boolean) {
            isServiceRunning = running
        }
    }

    private var mediaSession: MediaSession? = null

    private val stopSessionCommand = SessionCommand(ACTION_STOP_PLAYBACK, Bundle.EMPTY)

    private val stopCommandButton: CommandButton by lazy {
        CommandButton.Builder(CommandButton.ICON_STOP)
            .setSessionCommand(stopSessionCommand)
            .setDisplayName("বন্ধ করুন")
            .setEnabled(true)
            .build()
    }

    private val servicePlayerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            val player = mediaSession?.player ?: return
            val pos = player.currentPosition.coerceAtLeast(0L)
            val dur = player.duration.takeIf { it > 0L } ?: 0L
            DeenlipiAudioController.syncPlaybackSnapshotFromService(
                isPlaying = isPlaying,
                isBuffering = player.playbackState == Player.STATE_BUFFERING,
                positionMs = pos,
                durationMs = dur
            )
            if (!isPlaying && DeenlipiAudioController.uiState.value.hasActiveTrack) {
                player.currentMediaItem?.let { item ->
                    DeenlipiAudioController.persistMediaSnapshotIfNeeded(applicationContext, item, pos)
                }
            }
            runCatching { DeenlipiHomeWidgetProvider.refreshAllWidgets(applicationContext) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val player = mediaSession?.player ?: return
            val pos = player.currentPosition.coerceAtLeast(0L)
            val dur = player.duration.takeIf { it > 0L } ?: 0L
            DeenlipiAudioController.syncPlaybackSnapshotFromService(
                isPlaying = player.isPlaying,
                isBuffering = playbackState == Player.STATE_BUFFERING,
                positionMs = pos,
                durationMs = dur
            )
            if (playbackState == Player.STATE_ENDED && DeenlipiAudioController.uiState.value.hasActiveTrack) {
                player.currentMediaItem?.let { item ->
                    DeenlipiAudioController.persistMediaSnapshotIfNeeded(applicationContext, item, pos)
                }
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val player = mediaSession?.player ?: return
            val pos = player.currentPosition.coerceAtLeast(0L)
            val dur = player.duration.takeIf { it > 0L } ?: 0L
            if (mediaItem != null) {
                DeenlipiAudioController.syncMediaItemFromService(
                    item = mediaItem,
                    positionMs = pos,
                    durationMs = dur,
                    isPlaying = player.isPlaying,
                    isBuffering = player.playbackState == Player.STATE_BUFFERING
                )
                DeenlipiAudioController.persistMediaSnapshotIfNeeded(applicationContext, mediaItem, pos)
            }
            runCatching { DeenlipiHomeWidgetProvider.refreshAllWidgets(applicationContext) }
        }
    }

    private val sessionCallback = object : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): MediaSession.ConnectionResult {
            val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS
                .buildUpon()
                .add(stopSessionCommand)
                .build()
            return MediaSession.ConnectionResult.AcceptedResultBuilder()
                .setAvailableSessionCommands(sessionCommands)
                .setAvailablePlayerCommands(MediaSession.ConnectionResult.DEFAULT_PLAYER_COMMANDS)
                .setCustomLayout(listOf(stopCommandButton))
                .setMediaButtonPreferences(listOf(stopCommandButton))
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle
        ): ListenableFuture<SessionResult> {
            if (customCommand.customAction == ACTION_STOP_PLAYBACK) {
                handleStopFromService(session.player)
                return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
            }
            return super.onCustomCommand(session, controller, customCommand, args)
        }
    }

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        if (mediaSession != null) return

        setMediaNotificationProvider(
            DefaultMediaNotificationProvider.Builder(this)
                .build()
                .apply {
                    setSmallIcon(R.drawable.ic_notification_deenlipi)
                }
        )

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Deenlipi/1.0 (Android; Islamic Lifestyle App)")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(25_000)

        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .setUsage(C.USAGE_MEDIA)
            .build()

        val defaultDataSourceFactory = DefaultDataSource.Factory(this, httpDataSourceFactory)

        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(defaultDataSourceFactory))
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
        player.addListener(servicePlayerListener)

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val sessionActivityIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, player)
            .setId(MEDIA_SESSION_ID)
            .setSessionActivity(sessionActivityIntent)
            .setCallback(sessionCallback)
            .setCustomLayout(listOf(stopCommandButton))
            .setMediaButtonPreferences(listOf(stopCommandButton))
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_PLAYBACK) {
            val player = mediaSession?.player
            if (player != null) {
                handleStopFromService(player)
            } else {
                DeenlipiAudioController.syncStoppedFromService()
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            return START_NOT_STICKY
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    @VisibleForTesting
    internal fun currentSessionForTest(): MediaSession? = mediaSession

    private fun handleStopFromService(player: Player) {
        val currentItem = player.currentMediaItem
        val posMs = player.currentPosition.coerceAtLeast(0L)
        if (currentItem != null && DeenlipiAudioController.uiState.value.hasActiveTrack) {
            DeenlipiAudioController.persistMediaSnapshotIfNeeded(applicationContext, currentItem, posMs)
        }
        player.stop()
        player.clearMediaItems()
        DeenlipiAudioController.syncStoppedFromService(lastKnownPositionMs = posMs)
        runCatching { DeenlipiHomeWidgetProvider.refreshAllWidgets(applicationContext) }
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0 || player.playbackState == Player.STATE_ENDED) {
            stopSelf()
        } else {
            player.currentMediaItem?.let { item ->
                DeenlipiAudioController.persistMediaSnapshotIfNeeded(
                    applicationContext,
                    item,
                    player.currentPosition.coerceAtLeast(0L)
                )
            }
        }
    }

    override fun onDestroy() {
        isServiceRunning = false
        val session = mediaSession
        mediaSession = null
        val finalPlayer = session?.player
        val finalPos = finalPlayer?.currentPosition?.coerceAtLeast(0L)
        val finalItem = finalPlayer?.currentMediaItem
        val hadActiveTrack = DeenlipiAudioController.uiState.value.hasActiveTrack
        if (hadActiveTrack && finalItem != null && finalPos != null) {
            DeenlipiAudioController.persistMediaSnapshotIfNeeded(applicationContext, finalItem, finalPos)
        }
        session?.run {
            player.removeListener(servicePlayerListener)
            player.stop()
            player.clearMediaItems()
            player.release()
            release()
        }
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        if (hadActiveTrack) {
            DeenlipiAudioController.syncStoppedFromService(lastKnownPositionMs = finalPos)
        }
        super.onDestroy()
    }
}

