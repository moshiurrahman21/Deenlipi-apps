package com.example.services

import android.content.ComponentName
import android.content.Context
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.config.BengaliFormat
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AudioPlaybackUiState(
    val hasActiveTrack: Boolean = false,
    val contentType: AudioContentType = AudioContentType.QURAN_SURAH,
    val trackId: String = "",
    val titleBn: String = "",
    val subtitleBn: String = "",
    val attributionNoteBn: String = "",
    val surahNumber: Int = 1,
    val reciterId: String = "alafasy",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessageBn: String? = null
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val formattedPositionBn: String get() = DinlipiAudioController.formatDurationMsBn(positionMs)
    val formattedDurationBn: String get() = DinlipiAudioController.formatDurationMsBn(durationMs)
}

/**
 * Shared singleton controller synchronizing Media3 background service state with Compose screens,
 * mini-player bar, and persistent last-listening bookmark in Room.
 */
object DinlipiAudioController {

    private val scope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }

    private val _uiState = MutableStateFlow(AudioPlaybackUiState())
    val uiState: StateFlow<AudioPlaybackUiState> = _uiState.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var attachedListenerController: MediaController? = null
    private var positionTickerJob: Job? = null
    private var lastPersistedMillis: Long = 0L

    private var persistCallback: ((AudioContentType, String, String, Int, Long) -> Unit)? = null

    fun setPersistCallback(callback: ((AudioContentType, String, String, Int, Long) -> Unit)?) {
        persistCallback = callback
    }

    fun restoreSavedStateIfIdle(
        lastAudioType: String,
        lastAudioTrackId: String,
        lastAudioReciterId: String,
        lastAudioSurahNumber: Int,
        lastAudioPositionMs: Long,
        surahs: List<SurahMeta>
    ) {
        if (_uiState.value.hasActiveTrack || lastAudioType.isBlank()) return
        val contentType = AudioContentType.fromId(lastAudioType)
        when (contentType) {
            AudioContentType.QURAN_SURAH -> {
                val surah = surahs.firstOrNull { it.number == lastAudioSurahNumber } ?: return
                val reciter = DinlipiAudioCatalog.findReciter(lastAudioReciterId)
                _uiState.update {
                    it.copy(
                        hasActiveTrack = true,
                        contentType = AudioContentType.QURAN_SURAH,
                        trackId = "quran_${reciter.id}_${surah.number}",
                        titleBn = "সূরা ${surah.nameBn}",
                        subtitleBn = "${reciter.nameBn} • ${surah.meaningBn}",
                        attributionNoteBn = reciter.attributionNoteBn,
                        surahNumber = surah.number,
                        reciterId = reciter.id,
                        isPlaying = false,
                        isBuffering = false,
                        positionMs = lastAudioPositionMs.coerceAtLeast(0L)
                    )
                }
            }
            AudioContentType.ISLAMIC_NASHEED -> {
                val track = DinlipiAudioCatalog.findNasheed(lastAudioTrackId) ?: return
                _uiState.update {
                    it.copy(
                        hasActiveTrack = true,
                        contentType = AudioContentType.ISLAMIC_NASHEED,
                        trackId = track.id,
                        titleBn = track.titleBn,
                        subtitleBn = "${track.artistBn} • ${track.categoryBn}",
                        attributionNoteBn = track.attributionNoteBn,
                        surahNumber = 1,
                        reciterId = track.artistEn,
                        isPlaying = false,
                        isBuffering = false,
                        positionMs = lastAudioPositionMs.coerceAtLeast(0L),
                        durationMs = track.durationSeconds * 1000L
                    )
                }
            }
        }
    }

    fun playQuranSurah(
        context: Context,
        surah: SurahMeta,
        allSurahs: List<SurahMeta>,
        reciterId: String,
        startPositionMs: Long = 0L
    ) {
        val orderedSurahs = allSurahs.ifEmpty { listOf(surah) }
        val startIndex = orderedSurahs.indexOfFirst { it.number == surah.number }.coerceAtLeast(0)
        val reciter = DinlipiAudioCatalog.findReciter(reciterId)
        val items = orderedSurahs.map { DinlipiAudioCatalog.buildQuranMediaItem(it, reciter) }

        _uiState.update {
            it.copy(
                hasActiveTrack = true,
                contentType = AudioContentType.QURAN_SURAH,
                trackId = "quran_${reciter.id}_${surah.number}",
                titleBn = "সূরা ${surah.nameBn}",
                subtitleBn = "${reciter.nameBn} • ${surah.meaningBn}",
                attributionNoteBn = reciter.attributionNoteBn,
                surahNumber = surah.number,
                reciterId = reciter.id,
                isBuffering = true,
                positionMs = startPositionMs.coerceAtLeast(0L),
                durationMs = 0L,
                errorMessageBn = null
            )
        }

        withController(context) { controller ->
            controller.setMediaItems(items, startIndex, startPositionMs.coerceAtLeast(0L))
            controller.prepare()
            controller.play()
        }
        persistCurrentStateNow()
    }

    fun playNasheedTrack(
        context: Context,
        track: NasheedTrack,
        playlist: List<NasheedTrack> = DinlipiAudioCatalog.NASHEED_TRACKS,
        startPositionMs: Long = 0L
    ) {
        val ordered = playlist.ifEmpty { listOf(track) }
        val startIndex = ordered.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        val items = ordered.map { DinlipiAudioCatalog.buildNasheedMediaItem(it) }

        _uiState.update {
            it.copy(
                hasActiveTrack = true,
                contentType = AudioContentType.ISLAMIC_NASHEED,
                trackId = track.id,
                titleBn = track.titleBn,
                subtitleBn = "${track.artistBn} • ${track.categoryBn}",
                attributionNoteBn = track.attributionNoteBn,
                surahNumber = 1,
                reciterId = track.artistEn,
                isBuffering = true,
                positionMs = startPositionMs.coerceAtLeast(0L),
                durationMs = track.durationSeconds * 1000L,
                errorMessageBn = null
            )
        }

        withController(context) { controller ->
            controller.setMediaItems(items, startIndex, startPositionMs.coerceAtLeast(0L))
            controller.prepare()
            controller.play()
        }
        persistCurrentStateNow()
    }

    fun togglePlayPause(context: Context, allSurahs: List<SurahMeta> = emptyList()) {
        val controller = mediaController?.takeIf { it.isConnected }
        val snap = _uiState.value
        if (controller == null || controller.mediaItemCount == 0) {
            if (!snap.hasActiveTrack) return
            when (snap.contentType) {
                AudioContentType.QURAN_SURAH -> {
                    val surah = allSurahs.firstOrNull { it.number == snap.surahNumber } ?: return
                    playQuranSurah(context, surah, allSurahs, snap.reciterId, snap.positionMs)
                }
                AudioContentType.ISLAMIC_NASHEED -> {
                    val track = DinlipiAudioCatalog.findNasheed(snap.trackId) ?: return
                    playNasheedTrack(context, track, DinlipiAudioCatalog.NASHEED_TRACKS, snap.positionMs)
                }
            }
            return
        }
        if (controller.isPlaying) {
            controller.pause()
            persistCurrentStateNow()
        } else {
            // Re-prepare cleanly if transitioning out of error/IDLE or ENDED without switching reciter/surah
            if (snap.errorMessageBn != null || controller.playbackState == Player.STATE_IDLE) {
                _uiState.update { it.copy(errorMessageBn = null, isBuffering = true) }
                val resumePos = snap.positionMs.coerceAtLeast(0L)
                if (resumePos > 0L) {
                    controller.seekTo(resumePos)
                }
                controller.prepare()
                controller.play()
                return
            }
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(0L)
            }
            controller.play()
        }
    }

    fun retryCurrentTrack(context: Context, allSurahs: List<SurahMeta> = emptyList()) {
        val snap = _uiState.value
        if (!snap.hasActiveTrack) return
        val controller = mediaController?.takeIf { it.isConnected }
        if (controller != null && controller.mediaItemCount > 0) {
            _uiState.update { it.copy(errorMessageBn = null, isBuffering = true) }
            val resumePos = snap.positionMs.coerceAtLeast(0L)
            if (resumePos > 0L) controller.seekTo(resumePos)
            controller.prepare()
            controller.play()
        } else {
            when (snap.contentType) {
                AudioContentType.QURAN_SURAH -> {
                    val surah = allSurahs.firstOrNull { it.number == snap.surahNumber } ?: return
                    playQuranSurah(context, surah, allSurahs, snap.reciterId, snap.positionMs)
                }
                AudioContentType.ISLAMIC_NASHEED -> {
                    val track = DinlipiAudioCatalog.findNasheed(snap.trackId) ?: return
                    playNasheedTrack(context, track, DinlipiAudioCatalog.NASHEED_TRACKS, snap.positionMs)
                }
            }
        }
    }

    fun pauseIfPlaying() {
        val controller = mediaController?.takeIf { it.isConnected } ?: return
        if (controller.isPlaying) {
            controller.pause()
            persistCurrentStateNow()
        }
    }

    fun seekTo(positionMs: Long) {
        val safePos = positionMs.coerceAtLeast(0L)
        _uiState.update { it.copy(positionMs = safePos) }
        mediaController?.takeIf { it.isConnected }?.seekTo(safePos)
        persistCurrentStateNow()
    }

    fun skipToNext(context: Context, allSurahs: List<SurahMeta> = emptyList()) {
        val controller = mediaController?.takeIf { it.isConnected }
        if (controller != null && controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            if (controller.playbackState == Player.STATE_IDLE) {
                controller.prepare()
            }
            controller.play()
            return
        }
        val snap = _uiState.value
        if (snap.contentType == AudioContentType.QURAN_SURAH && allSurahs.isNotEmpty()) {
            val nextNum = (snap.surahNumber + 1).coerceAtMost(114)
            allSurahs.firstOrNull { it.number == nextNum }?.let { nextSurah ->
                playQuranSurah(context, nextSurah, allSurahs, snap.reciterId, 0L)
            }
        }
    }

    fun skipToPrevious(context: Context, allSurahs: List<SurahMeta> = emptyList()) {
        val controller = mediaController?.takeIf { it.isConnected }
        if (controller != null) {
            if (controller.currentPosition > 5_000L || !controller.hasPreviousMediaItem()) {
                controller.seekTo(0L)
                return
            }
            controller.seekToPreviousMediaItem()
            if (controller.playbackState == Player.STATE_IDLE) {
                controller.prepare()
            }
            controller.play()
            return
        }
        val snap = _uiState.value
        if (snap.contentType == AudioContentType.QURAN_SURAH && allSurahs.isNotEmpty()) {
            val prevNum = (snap.surahNumber - 1).coerceAtLeast(1)
            allSurahs.firstOrNull { it.number == prevNum }?.let { prevSurah ->
                playQuranSurah(context, prevSurah, allSurahs, snap.reciterId, 0L)
            }
        }
    }

    fun stopAndDismiss() {
        persistCurrentStateNow()
        mediaController?.takeIf { it.isConnected }?.let {
            it.stop()
            it.clearMediaItems()
        }
        stopPositionTicker()
        _uiState.value = AudioPlaybackUiState()
    }

    fun releaseController() {
        stopPositionTicker()
        val future = controllerFuture
        controllerFuture = null
        mediaController = null
        attachedListenerController = null
        if (future != null) {
            MediaController.releaseFuture(future)
        }
    }

    private fun withController(context: Context, action: (MediaController) -> Unit) {
        val existing = mediaController
        if (existing != null && existing.isConnected) {
            action(existing)
            return
        }
        if (existing != null && !existing.isConnected) {
            mediaController = null
            attachedListenerController = null
            controllerFuture = null
        }

        val appContext = context.applicationContext
        val future = controllerFuture ?: MediaController.Builder(
            appContext,
            SessionToken(appContext, ComponentName(appContext, DinlipiMediaPlaybackService::class.java))
        ).setListener(object : MediaController.Listener {
            override fun onDisconnected(controller: MediaController) {
                stopPositionTicker()
                persistCurrentStateNow()
                if (mediaController === controller) {
                    mediaController = null
                    attachedListenerController = null
                    controllerFuture = null
                }
                _uiState.update { it.copy(isPlaying = false, isBuffering = false) }
            }
        }).buildAsync().also { controllerFuture = it }

        future.addListener({
            runCatching {
                val controller = future.get()
                if (!controller.isConnected) {
                    controllerFuture = null
                    error("MediaSession disconnected")
                }
                if (mediaController !== controller) {
                    mediaController = controller
                }
                if (attachedListenerController !== controller) {
                    attachedListenerController = controller
                    attachPlayerListener(controller)
                    if (controller.currentMediaItem != null) {
                        syncFromController(controller)
                        if (controller.isPlaying) startPositionTicker(controller)
                    }
                }
                action(controller)
            }.onFailure { err ->
                controllerFuture = null
                mediaController = null
                attachedListenerController = null
                _uiState.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessageBn = "অডিও সার্ভিস চালু করা যায়নি। আবার চেষ্টা করুন।"
                    )
                }
            }
        }, ContextCompat.getMainExecutor(appContext))
    }

    @OptIn(UnstableApi::class)
    fun formatPlaybackErrorBn(error: PlaybackException): String {
        val httpCause = error.cause as? HttpDataSource.InvalidResponseCodeException
        if (httpCause != null) {
            return when (httpCause.responseCode) {
                404 -> "অডিও ফাইলটি এই মুহূর্তে পাওয়া যায়নি (৪০৪)। অনুগ্রহ করে পুনরায় চেষ্টা করুন।"
                403 -> "সার্ভার অ্যাক্সেস সীমিত করেছে (৪০৩)। কিছুক্ষণ পর পুনরায় চেষ্টা করুন।"
                429 -> "সার্ভারে অতিরিক্ত অনুরোধ গেছে (৪২৯)। অল্প বিরতি নিয়ে পুনরায় চেষ্টা করুন।"
                in 500..599 -> "অডিও সার্ভারে সাময়িক সমস্যা হচ্ছে (${httpCause.responseCode})। কিছুক্ষণ পর চেষ্টা করুন।"
                else -> "অডিও লোডে সার্ভার ত্রুটি (${httpCause.responseCode})। অনুগ্রহ করে পুনরায় চেষ্টা করুন।"
            }
        }
        return when (error.errorCode) {
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                "ইন্টারনেট সংযোগ পাওয়া যাচ্ছে না। নেটওয়ার্ক চালু করে পুনরায় চেষ্টা করুন।"
            PlaybackException.ERROR_CODE_DECODING_FAILED,
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED ->
                "অডিও ফরম্যাটটি এই ডিভাইসে প্লে করা যাচ্ছে না।"
            else ->
                "অডিও স্ট্রিম লোড হয়নি। অনুগ্রহ করে ইন্টারনেট সংযোগ পরীক্ষা করে পুনরায় চেষ্টা করুন।"
        }
    }

    private fun attachPlayerListener(controller: MediaController) {
        controller.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                syncFromController(controller)
                if (isPlaying) {
                    startPositionTicker(controller)
                } else {
                    stopPositionTicker()
                    persistCurrentStateNow()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                syncFromController(controller)
                if (playbackState == Player.STATE_ENDED) {
                    stopPositionTicker()
                    persistCurrentStateNow()
                }
            }

            override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                syncFromController(controller)
                persistCurrentStateNow()
            }

            override fun onPlayerError(error: PlaybackException) {
                stopPositionTicker()
                _uiState.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessageBn = formatPlaybackErrorBn(error)
                    )
                }
            }
        })
    }

    private fun syncFromController(controller: MediaController) {
        val item = controller.currentMediaItem
        val extras = item?.mediaMetadata?.extras
        val duration = controller.duration.takeIf { it > 0L } ?: _uiState.value.durationMs
        val pos = controller.currentPosition.coerceAtLeast(0L)
        val buffering = controller.playbackState == Player.STATE_BUFFERING

        _uiState.update { current ->
            if (item == null) {
                current.copy(isPlaying = false, isBuffering = false)
            } else {
                val typeId = extras?.getString(DinlipiAudioCatalog.EXTRA_CONTENT_TYPE)
                    ?: current.contentType.id
                current.copy(
                    hasActiveTrack = true,
                    contentType = AudioContentType.fromId(typeId),
                    trackId = extras?.getString(DinlipiAudioCatalog.EXTRA_TRACK_ID) ?: item.mediaId,
                    titleBn = extras?.getString(DinlipiAudioCatalog.EXTRA_TITLE_BN)
                        ?: item.mediaMetadata.title?.toString()
                        ?: current.titleBn,
                    subtitleBn = extras?.getString(DinlipiAudioCatalog.EXTRA_SUBTITLE_BN)
                        ?: item.mediaMetadata.artist?.toString()
                        ?: current.subtitleBn,
                    attributionNoteBn = extras?.getString(DinlipiAudioCatalog.EXTRA_ATTRIBUTION_BN)
                        ?: current.attributionNoteBn,
                    surahNumber = extras?.getInt(DinlipiAudioCatalog.EXTRA_SURAH_NUMBER, current.surahNumber)
                        ?: current.surahNumber,
                    reciterId = extras?.getString(DinlipiAudioCatalog.EXTRA_RECITER_ID)
                        ?: current.reciterId,
                    isPlaying = controller.isPlaying,
                    isBuffering = buffering,
                    positionMs = pos,
                    durationMs = duration,
                    errorMessageBn = null
                )
            }
        }
    }

    private fun startPositionTicker(controller: MediaController) {
        positionTickerJob?.cancel()
        positionTickerJob = scope.launch {
            while (isActive && controller.isPlaying) {
                val pos = controller.currentPosition.coerceAtLeast(0L)
                val dur = controller.duration.takeIf { it > 0L } ?: _uiState.value.durationMs
                _uiState.update {
                    it.copy(
                        positionMs = pos,
                        durationMs = dur,
                        isBuffering = controller.playbackState == Player.STATE_BUFFERING
                    )
                }
                val now = System.currentTimeMillis()
                if (now - lastPersistedMillis >= 5_000L) {
                    lastPersistedMillis = now
                    persistCurrentStateNow()
                }
                delay(500L)
            }
        }
    }

    private fun stopPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = null
    }

    private fun persistCurrentStateNow() {
        val s = _uiState.value
        if (!s.hasActiveTrack) return
        persistCallback?.invoke(
            s.contentType,
            s.trackId,
            s.reciterId,
            s.surahNumber,
            s.positionMs
        )
    }

    fun formatDurationMsBn(ms: Long): String {
        val totalSeconds = (ms.coerceAtLeast(0L) / 1000L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        val secStr = seconds.toString().padStart(2, '0')
        val minStr = minutes.toString().padStart(2, '0')
        return if (hours > 0L) {
            BengaliFormat.toBengaliDigits("$hours:$minStr:$secStr")
        } else {
            BengaliFormat.toBengaliDigits("$minStr:$secStr")
        }
    }
}

