package com.iqra.deenlipi.services

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.iqra.deenlipi.config.BengaliFormat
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

data class SavedAudioResumeInfo(
    val contentType: AudioContentType,
    val trackId: String,
    val titleBn: String,
    val subtitleBn: String,
    val attributionNoteBn: String,
    val surahNumber: Int,
    val reciterId: String,
    val positionMs: Long,
    val durationMs: Long = 0L,
    val isOffline: Boolean = false
) {
    val formattedPositionBn: String get() = DeenlipiAudioController.formatDurationMsBn(positionMs)
}

enum class AudioRepeatOption(
    val repeatCount: Int,
    val shortLabelBn: String,
    val fullLabelBn: String
) {
    ONCE(1, "১×", "১ বার (স্বাভাবিক)"),
    TWO(2, "২×", "২ বার রিপিট"),
    THREE(3, "৩×", "৩ বার রিপিট"),
    FOUR(4, "৪×", "৪ বার রিপিট"),
    FIVE(5, "৫×", "৫ বার রিপিট"),
    INFINITE(-1, "∞", "অবিরাম রিপিট");

    fun next(): AudioRepeatOption {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }
}

data class AudioPlaybackUiState(
    val hasActiveTrack: Boolean = false,
    val isMiniPlayerDismissed: Boolean = false,
    val contentType: AudioContentType = AudioContentType.QURAN_SURAH,
    val trackId: String = "",
    val titleBn: String = "",
    val subtitleBn: String = "",
    val attributionNoteBn: String = "",
    val surahNumber: Int = 1,
    val ayahNumber: Int = 0,
    val ayahTotal: Int = 0,
    val reciterId: String = "alafasy",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isOffline: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessageBn: String? = null,
    val resumeBookmark: SavedAudioResumeInfo? = null,
    val repeatOption: AudioRepeatOption = AudioRepeatOption.ONCE,
    val currentRepeatIteration: Int = 1
) {
    val shouldShowMiniPlayer: Boolean
        get() = hasActiveTrack && !isMiniPlayerDismissed

    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val formattedPositionBn: String get() = DeenlipiAudioController.formatDurationMsBn(positionMs)
    val formattedDurationBn: String get() = DeenlipiAudioController.formatDurationMsBn(durationMs)
}

/**
 * Shared singleton controller synchronizing Media3 background service state with Compose screens,
 * mini-player bar, and persistent last-listening bookmark in Room.
 */
object DeenlipiAudioController {

    private val scope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    private val ioScope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.IO) }

    private val _uiState = MutableStateFlow(AudioPlaybackUiState())
    val uiState: StateFlow<AudioPlaybackUiState> = _uiState.asStateFlow()

    @Volatile
    private var playbackGeneration: Long = 0L
    @Volatile
    private var autoAdvanceAyah: Boolean = true
    @Volatile
    private var completedRepeatsForCurrentItem: Int = 0
    @Volatile
    private var suppressRepeatResetOnce: Boolean = false
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var attachedListenerController: MediaController? = null
    private var positionTickerJob: Job? = null
    private var lastPersistedMillis: Long = 0L

    private var persistCallback: ((AudioContentType, String, String, Int, Long) -> Unit)? = null

    fun setPersistCallback(callback: ((AudioContentType, String, String, Int, Long) -> Unit)?) {
        persistCallback = callback
    }

    /**
     * Populates only the in-screen [SavedAudioResumeInfo] bookmark on cold launch when idle.
     * Floating mini-player stays hidden ([hasActiveTrack] = false) until user plays audio
     * or reconnects to an actively running foreground [DeenlipiMediaPlaybackService].
     */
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
        val bookmark = when (contentType) {
            AudioContentType.QURAN_SURAH -> {
                val surah = surahs.firstOrNull { it.number == lastAudioSurahNumber } ?: return
                val reciter = DeenlipiAudioCatalog.findReciter(lastAudioReciterId)
                SavedAudioResumeInfo(
                    contentType = AudioContentType.QURAN_SURAH,
                    trackId = "quran_${reciter.id}_${surah.number}",
                    titleBn = "সূরা ${surah.nameBn}",
                    subtitleBn = "${reciter.nameBn} • ${surah.meaningBn}",
                    attributionNoteBn = reciter.attributionNoteBn,
                    surahNumber = surah.number,
                    reciterId = reciter.id,
                    positionMs = lastAudioPositionMs.coerceAtLeast(0L)
                )
            }
            AudioContentType.ISLAMIC_NASHEED -> {
                val track = DeenlipiAudioCatalog.findNasheed(lastAudioTrackId) ?: return
                SavedAudioResumeInfo(
                    contentType = AudioContentType.ISLAMIC_NASHEED,
                    trackId = track.id,
                    titleBn = track.titleBn,
                    subtitleBn = "${track.artistBn} • ${track.categoryBn}",
                    attributionNoteBn = track.attributionNoteBn,
                    surahNumber = 1,
                    reciterId = track.artistEn,
                    positionMs = lastAudioPositionMs.coerceAtLeast(0L),
                    durationMs = track.durationSeconds * 1000L
                )
            }
        }
        _uiState.update { current ->
            if (current.hasActiveTrack) current else current.copy(resumeBookmark = bookmark)
        }
    }

    /**
     * Reconnects to an actively running foreground [DeenlipiMediaPlaybackService] (for instance after
     * returning from background, configuration changes, or activity recreation) without ever spawning
     * a service while idle.
     *
     * When [restoreMiniPlayer] is true (e.g., returning to the app while background playback is running),
     * a previously closed mini-player becomes visible again with live playback state. Pass false during
     * configuration changes so an explicit in-session dismiss persists across screen rotation.
     */
    fun reconnectIfServiceRunning(context: Context, restoreMiniPlayer: Boolean = true) {
        if (!DeenlipiMediaPlaybackService.isServiceRunning) {
            if (_uiState.value.hasActiveTrack) {
                syncStoppedFromService(clearBookmark = false)
            }
            return
        }
        val expectedGeneration = playbackGeneration
        withController(context, expectedGeneration = expectedGeneration) { controller ->
            if (controller.currentMediaItem != null) {
                syncFromController(controller, revealMiniPlayer = restoreMiniPlayer)
                if (controller.isPlaying) {
                    startPositionTicker(controller)
                }
            } else {
                syncStoppedFromService(clearBookmark = false)
            }
        }
    }

    /**
     * Hides ONLY the floating Mini Player UI while keeping background playback, the foreground
     * service, the system media notification, and the resume bookmark intact.
     */
    fun dismissMiniPlayer() {
        _uiState.update { current ->
            if (current.hasActiveTrack) {
                current.copy(isMiniPlayerDismissed = true)
            } else {
                current
            }
        }
    }

    fun resumeFromBookmark(context: Context, allSurahs: List<SurahMeta>) {
        val bookmark = _uiState.value.resumeBookmark ?: return
        when (bookmark.contentType) {
            AudioContentType.QURAN_SURAH -> {
                val surah = allSurahs.firstOrNull { it.number == bookmark.surahNumber } ?: return
                playQuranSurah(context, surah, allSurahs, bookmark.reciterId, bookmark.positionMs)
            }
            AudioContentType.ISLAMIC_NASHEED -> {
                val track = DeenlipiAudioCatalog.findNasheed(bookmark.trackId) ?: return
                playNasheedTrack(context, track, DeenlipiAudioCatalog.NASHEED_TRACKS, bookmark.positionMs)
            }
        }
    }

    fun dismissResumeBookmark() {
        _uiState.update { it.copy(resumeBookmark = null) }
    }

    fun setRepeatOption(option: AudioRepeatOption) {
        completedRepeatsForCurrentItem = 0
        _uiState.update { it.copy(repeatOption = option, currentRepeatIteration = 1) }
        mediaController?.let { ctrl ->
            ctrl.repeatMode = if (option == AudioRepeatOption.INFINITE) {
                Player.REPEAT_MODE_ONE
            } else {
                Player.REPEAT_MODE_OFF
            }
        }
    }

    fun cycleRepeatOption(): AudioRepeatOption {
        val next = _uiState.value.repeatOption.next()
        setRepeatOption(next)
        return next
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
        val reciter = DeenlipiAudioCatalog.findReciter(reciterId)
        val items = orderedSurahs.map { s ->
            val localFile = QuranAudioDownloadService.getLocalSurahFile(context, reciter.id, s.number)
            val localUri = if (localFile.exists() && localFile.length() > 0L) {
                android.net.Uri.fromFile(localFile).toString()
            } else null
            DeenlipiAudioCatalog.buildQuranMediaItem(s, reciter, localUri)
        }
        val opGeneration = ++playbackGeneration

        val targetLocalFile = QuranAudioDownloadService.getLocalSurahFile(context, reciter.id, surah.number)
        val isTargetOffline = targetLocalFile.exists() && targetLocalFile.length() > 0L

        _uiState.update {
            val bookmark = SavedAudioResumeInfo(
                contentType = AudioContentType.QURAN_SURAH,
                trackId = "quran_${reciter.id}_${surah.number}",
                titleBn = "সূরা ${surah.nameBn}",
                subtitleBn = if (isTargetOffline) "${reciter.nameBn} • অফলাইন • ${surah.meaningBn}" else "${reciter.nameBn} • ${surah.meaningBn}",
                attributionNoteBn = reciter.attributionNoteBn,
                surahNumber = surah.number,
                reciterId = reciter.id,
                positionMs = startPositionMs.coerceAtLeast(0L),
                isOffline = isTargetOffline
            )
            it.copy(
                hasActiveTrack = true,
                isMiniPlayerDismissed = false,
                contentType = AudioContentType.QURAN_SURAH,
                trackId = bookmark.trackId,
                titleBn = bookmark.titleBn,
                subtitleBn = bookmark.subtitleBn,
                attributionNoteBn = bookmark.attributionNoteBn,
                surahNumber = bookmark.surahNumber,
                ayahNumber = 0,
                ayahTotal = 0,
                reciterId = bookmark.reciterId,
                isOffline = isTargetOffline,
                isBuffering = true,
                positionMs = startPositionMs.coerceAtLeast(0L),
                durationMs = 0L,
                errorMessageBn = null,
                resumeBookmark = bookmark
            )
        }

        withController(context, expectedGeneration = opGeneration) { controller ->
            controller.setMediaItems(items, startIndex, startPositionMs.coerceAtLeast(0L))
            controller.prepare()
            controller.play()
        }
        persistCurrentStateNow()
    }

    fun setAutoAdvanceAyah(enabled: Boolean) {
        autoAdvanceAyah = enabled
    }

    fun playQuranAyahSequence(
        context: Context,
        detail: SurahDetail,
        startAyahIndex: Int,
        autoAdvance: Boolean = true
    ) {
        if (detail.ayahs.isEmpty()) return
        val safeIdx = startAyahIndex.coerceIn(0, detail.ayahs.lastIndex)
        autoAdvanceAyah = autoAdvance
        val items = detail.ayahs.map { ayah ->
            DeenlipiAudioCatalog.buildQuranAyahMediaItem(
                surahNumber = detail.number,
                surahNameBn = detail.nameBn,
                surahNameAr = detail.nameAr,
                totalAyahs = detail.totalAyahs,
                ayahNumberInSurah = ayah.numberInSurah
            )
        }
        val targetAyah = detail.ayahs[safeIdx]
        val bnDigits = BengaliFormat.number(targetAyah.numberInSurah)
        val totalBn = BengaliFormat.number(detail.totalAyahs)
        val reciter = DeenlipiAudioCatalog.findReciter("alafasy")
        val opGeneration = ++playbackGeneration

        _uiState.update {
            it.copy(
                hasActiveTrack = true,
                isMiniPlayerDismissed = false,
                contentType = AudioContentType.QURAN_SURAH,
                trackId = "quran_ayah_${detail.number}_${targetAyah.numberInSurah}",
                titleBn = "সূরা ${detail.nameBn} · আয়াত $bnDigits",
                subtitleBn = "${reciter.nameBn} • আয়াত $bnDigits/$totalBn",
                attributionNoteBn = reciter.attributionNoteBn,
                surahNumber = detail.number,
                ayahNumber = targetAyah.numberInSurah,
                ayahTotal = detail.totalAyahs,
                reciterId = reciter.id,
                isOffline = false,
                isBuffering = true,
                positionMs = 0L,
                durationMs = 0L,
                errorMessageBn = null
            )
        }

        withController(context, expectedGeneration = opGeneration) { controller ->
            controller.setMediaItems(items, safeIdx, 0L)
            controller.prepare()
            controller.play()
        }
    }

    fun playNasheedTrack(
        context: Context,
        track: NasheedTrack,
        playlist: List<NasheedTrack> = DeenlipiAudioCatalog.NASHEED_TRACKS,
        startPositionMs: Long = 0L
    ) {
        val ordered = playlist.ifEmpty { listOf(track) }
        val startIndex = ordered.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        val items = ordered.map { DeenlipiAudioCatalog.buildNasheedMediaItem(it) }
        val opGeneration = ++playbackGeneration

        _uiState.update {
            val bookmark = SavedAudioResumeInfo(
                contentType = AudioContentType.ISLAMIC_NASHEED,
                trackId = track.id,
                titleBn = track.titleBn,
                subtitleBn = "${track.artistBn} • ${track.categoryBn}",
                attributionNoteBn = track.attributionNoteBn,
                surahNumber = 1,
                reciterId = track.artistEn,
                positionMs = startPositionMs.coerceAtLeast(0L),
                durationMs = track.durationSeconds * 1000L
            )
            it.copy(
                hasActiveTrack = true,
                isMiniPlayerDismissed = false,
                contentType = AudioContentType.ISLAMIC_NASHEED,
                trackId = bookmark.trackId,
                titleBn = bookmark.titleBn,
                subtitleBn = bookmark.subtitleBn,
                attributionNoteBn = bookmark.attributionNoteBn,
                surahNumber = 1,
                ayahNumber = 0,
                ayahTotal = 0,
                reciterId = track.artistEn,
                isBuffering = true,
                positionMs = startPositionMs.coerceAtLeast(0L),
                durationMs = bookmark.durationMs,
                errorMessageBn = null,
                resumeBookmark = bookmark
            )
        }

        withController(context, expectedGeneration = opGeneration) { controller ->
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
                    val track = DeenlipiAudioCatalog.findNasheed(snap.trackId) ?: return
                    playNasheedTrack(context, track, DeenlipiAudioCatalog.NASHEED_TRACKS, snap.positionMs)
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
                    val track = DeenlipiAudioCatalog.findNasheed(snap.trackId) ?: return
                    playNasheedTrack(context, track, DeenlipiAudioCatalog.NASHEED_TRACKS, snap.positionMs)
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
        _uiState.update { current ->
            current.copy(
                positionMs = safePos,
                resumeBookmark = current.resumeBookmark?.copy(positionMs = safePos)
            )
        }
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

    /**
     * Fully stops audio playback, stops [DeenlipiMediaPlaybackService], removes the media notification,
     * clears active playback state, and hides the Mini Player while preserving [resumeBookmark]
     * unless [clearBookmark] is explicitly true.
     */
    fun stopPlayback(context: Context? = null, clearBookmark: Boolean = false) {
        playbackGeneration++
        stopPositionTicker()
        val controller = mediaController?.takeIf { it.isConnected }
        val livePosMs = controller?.currentPosition?.coerceAtLeast(0L)
        val current = _uiState.value
        val effectivePosMs = livePosMs ?: current.positionMs
        if (!clearBookmark && current.hasActiveTrack && current.trackId.isNotBlank()) {
            _uiState.update { it.copy(positionMs = effectivePosMs) }
            persistCurrentStateNow()
        }
        val preservedBookmark = if (clearBookmark) {
            null
        } else if (current.hasActiveTrack && current.trackId.isNotBlank()) {
            SavedAudioResumeInfo(
                contentType = current.contentType,
                trackId = current.trackId,
                titleBn = current.titleBn,
                subtitleBn = current.subtitleBn,
                attributionNoteBn = current.attributionNoteBn,
                surahNumber = current.surahNumber,
                reciterId = current.reciterId,
                positionMs = effectivePosMs,
                durationMs = current.durationMs
            )
        } else {
            current.resumeBookmark
        }
        controller?.let {
            it.stop()
            it.clearMediaItems()
        }
        releaseController()
        if (context != null) {
            runCatching {
                val appContext = context.applicationContext
                appContext.stopService(Intent(appContext, DeenlipiMediaPlaybackService::class.java))
            }
        }
        _uiState.value = AudioPlaybackUiState(resumeBookmark = preservedBookmark)
    }

    /**
     * Legacy alias preserved for call sites migrating to [stopPlayback].
     * UI close-icon actions must call [dismissMiniPlayer] instead.
     */
    fun stopAndDismiss(context: Context? = null, clearBookmark: Boolean = false) {
        stopPlayback(context = context, clearBookmark = clearBookmark)
    }

    /**
     * Synchronizes UI state when [DeenlipiMediaPlaybackService] stops playback via notification action,
     * task removal, or service destruction, preserving the last saved resume bookmark.
     */
    internal fun syncStoppedFromService(lastKnownPositionMs: Long? = null, clearBookmark: Boolean = false) {
        playbackGeneration++
        stopPositionTicker()
        _uiState.update { current ->
            val posMs = (lastKnownPositionMs ?: current.positionMs).coerceAtLeast(0L)
            val preservedBookmark = when {
                clearBookmark -> null
                current.hasActiveTrack && current.trackId.isNotBlank() -> SavedAudioResumeInfo(
                    contentType = current.contentType,
                    trackId = current.trackId,
                    titleBn = current.titleBn,
                    subtitleBn = current.subtitleBn,
                    attributionNoteBn = current.attributionNoteBn,
                    surahNumber = current.surahNumber,
                    reciterId = current.reciterId,
                    positionMs = posMs,
                    durationMs = current.durationMs
                )
                else -> current.resumeBookmark
            }
            AudioPlaybackUiState(resumeBookmark = preservedBookmark)
        }
    }

    internal fun syncPlaybackSnapshotFromService(
        isPlaying: Boolean,
        isBuffering: Boolean,
        positionMs: Long,
        durationMs: Long
    ) {
        _uiState.update { current ->
            if (!current.hasActiveTrack) {
                current
            } else {
                val safePos = positionMs.coerceAtLeast(0L)
                val safeDur = durationMs.takeIf { it > 0L } ?: current.durationMs
                current.copy(
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    positionMs = safePos,
                    durationMs = safeDur,
                    resumeBookmark = current.resumeBookmark?.copy(
                        positionMs = safePos,
                        durationMs = safeDur
                    )
                )
            }
        }
    }

    internal fun syncMediaItemFromService(
        item: MediaItem,
        positionMs: Long,
        durationMs: Long,
        isPlaying: Boolean,
        isBuffering: Boolean
    ) {
        val extras = item.mediaMetadata.extras
        val safePos = positionMs.coerceAtLeast(0L)
        _uiState.update { current ->
            val typeId = extras?.getString(DeenlipiAudioCatalog.EXTRA_CONTENT_TYPE)
                ?: current.contentType.id
            val contentType = AudioContentType.fromId(typeId)
            val trackId = extras?.getString(DeenlipiAudioCatalog.EXTRA_TRACK_ID)
                ?: item.mediaId.ifBlank { current.trackId }
            val titleBn = extras?.getString(DeenlipiAudioCatalog.EXTRA_TITLE_BN)
                ?: item.mediaMetadata.title?.toString()
                ?: current.titleBn
            val subtitleBn = extras?.getString(DeenlipiAudioCatalog.EXTRA_SUBTITLE_BN)
                ?: item.mediaMetadata.artist?.toString()
                ?: current.subtitleBn
            val attributionNoteBn = extras?.getString(DeenlipiAudioCatalog.EXTRA_ATTRIBUTION_BN)
                ?: current.attributionNoteBn
            val surahNumber = extras?.getInt(DeenlipiAudioCatalog.EXTRA_SURAH_NUMBER, current.surahNumber)
                ?: current.surahNumber
            val ayahNumber = extras?.getInt(DeenlipiAudioCatalog.EXTRA_AYAH_NUMBER, 0) ?: 0
            val ayahTotal = extras?.getInt(DeenlipiAudioCatalog.EXTRA_AYAH_TOTAL, 0) ?: 0
            val reciterId = extras?.getString(DeenlipiAudioCatalog.EXTRA_RECITER_ID)
                ?: current.reciterId
            val isOffline = extras?.getBoolean(DeenlipiAudioCatalog.EXTRA_IS_OFFLINE, false)
                ?: current.isOffline
            val safeDur = durationMs.takeIf { it > 0L } ?: current.durationMs
            val bookmark = if (trackId.isNotBlank() && ayahNumber == 0) {
                SavedAudioResumeInfo(
                    contentType = contentType,
                    trackId = trackId,
                    titleBn = titleBn,
                    subtitleBn = subtitleBn,
                    attributionNoteBn = attributionNoteBn,
                    surahNumber = surahNumber,
                    reciterId = reciterId,
                    positionMs = safePos,
                    durationMs = safeDur,
                    isOffline = isOffline
                )
            } else {
                current.resumeBookmark
            }
            current.copy(
                hasActiveTrack = true,
                contentType = contentType,
                trackId = trackId,
                titleBn = titleBn,
                subtitleBn = subtitleBn,
                attributionNoteBn = attributionNoteBn,
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                ayahTotal = ayahTotal,
                reciterId = reciterId,
                isOffline = isOffline,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                positionMs = safePos,
                durationMs = safeDur,
                errorMessageBn = null,
                resumeBookmark = bookmark
            )
        }
    }

    internal fun persistMediaSnapshotIfNeeded(
        context: Context,
        item: MediaItem,
        positionMs: Long
    ) {
        val extras = item.mediaMetadata.extras
        val snap = _uiState.value
        val typeId = extras?.getString(DeenlipiAudioCatalog.EXTRA_CONTENT_TYPE)
        val contentType = if (!typeId.isNullOrBlank()) AudioContentType.fromId(typeId) else snap.contentType
        val trackId = extras?.getString(DeenlipiAudioCatalog.EXTRA_TRACK_ID)
            ?: item.mediaId.takeIf { it.isNotBlank() }
            ?: snap.trackId
        if (trackId.isBlank()) return
        val reciterId = extras?.getString(DeenlipiAudioCatalog.EXTRA_RECITER_ID) ?: snap.reciterId
        val surahNumber = (extras?.getInt(DeenlipiAudioCatalog.EXTRA_SURAH_NUMBER, snap.surahNumber)
            ?: snap.surahNumber).coerceIn(1, 114)
        val safePos = positionMs.coerceAtLeast(0L)

        val cb = persistCallback
        if (cb != null) {
            cb.invoke(contentType, trackId, reciterId, surahNumber, safePos)
            return
        }
        val appContext = context.applicationContext
        ioScope.launch {
            runCatching {
                val dao = com.iqra.deenlipi.data.DeenlipiDatabase.getInstance(appContext).dao()
                val currentSettings = dao.getSettingsOnce() ?: com.iqra.deenlipi.data.AppSettingsEntity()
                dao.upsertSettings(
                    currentSettings.copy(
                        lastAudioType = contentType.id,
                        lastAudioTrackId = trackId,
                        lastAudioReciterId = reciterId,
                        lastAudioSurahNumber = surahNumber,
                        lastAudioPositionMs = safePos
                    )
                )
            }
        }
    }

    fun persistCurrentPositionSnapshot() {
        val controller = mediaController?.takeIf { it.isConnected }
        if (controller != null && _uiState.value.hasActiveTrack) {
            val pos = controller.currentPosition.coerceAtLeast(0L)
            _uiState.update { current ->
                current.copy(
                    positionMs = pos,
                    resumeBookmark = current.resumeBookmark?.copy(positionMs = pos)
                )
            }
        }
        persistCurrentStateNow()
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

    private fun withController(
        context: Context,
        expectedGeneration: Long? = null,
        action: (MediaController) -> Unit
    ) {
        val existing = mediaController
        if (existing != null && existing.isConnected) {
            if (expectedGeneration == null || expectedGeneration == playbackGeneration) {
                action(existing)
            }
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
            SessionToken(appContext, ComponentName(appContext, DeenlipiMediaPlaybackService::class.java))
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
                if (expectedGeneration != null && expectedGeneration != playbackGeneration) {
                    if (controllerFuture === future) {
                        controllerFuture = null
                    }
                    MediaController.releaseFuture(future)
                    return@addListener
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
                if (expectedGeneration != null && expectedGeneration != playbackGeneration) {
                    return@onFailure
                }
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
                if (playbackState == Player.STATE_ENDED) {
                    val repeatOpt = _uiState.value.repeatOption
                    if (repeatOpt.repeatCount > 1 && completedRepeatsForCurrentItem < repeatOpt.repeatCount - 1) {
                        completedRepeatsForCurrentItem++
                        suppressRepeatResetOnce = true
                        _uiState.update { it.copy(currentRepeatIteration = completedRepeatsForCurrentItem + 1) }
                        controller.seekTo(controller.currentMediaItemIndex, 0L)
                        controller.play()
                        return
                    }
                    completedRepeatsForCurrentItem = 0
                    _uiState.update { it.copy(currentRepeatIteration = 1) }
                    syncFromController(controller)
                    stopPositionTicker()
                    persistCurrentStateNow()
                } else {
                    syncFromController(controller)
                }
            }

            override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                val repeatOpt = _uiState.value.repeatOption
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO &&
                    repeatOpt.repeatCount > 1 &&
                    completedRepeatsForCurrentItem < repeatOpt.repeatCount - 1
                ) {
                    completedRepeatsForCurrentItem++
                    suppressRepeatResetOnce = true
                    _uiState.update { it.copy(currentRepeatIteration = completedRepeatsForCurrentItem + 1) }
                    val prevIndex = (controller.currentMediaItemIndex - 1).coerceAtLeast(0)
                    controller.seekTo(prevIndex, 0L)
                    controller.play()
                    return
                }
                if (suppressRepeatResetOnce) {
                    suppressRepeatResetOnce = false
                } else {
                    completedRepeatsForCurrentItem = 0
                    _uiState.update { it.copy(currentRepeatIteration = 1) }
                }

                val ayahNum = mediaItem?.mediaMetadata?.extras?.getInt(DeenlipiAudioCatalog.EXTRA_AYAH_NUMBER, 0) ?: 0
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO && ayahNum > 0 && !autoAdvanceAyah) {
                    val prevIndex = (controller.currentMediaItemIndex - 1).coerceAtLeast(0)
                    controller.seekToDefaultPosition(prevIndex)
                    controller.pause()
                }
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

    private fun syncFromController(
        controller: MediaController,
        revealMiniPlayer: Boolean = false
    ) {
        val item = controller.currentMediaItem
        val extras = item?.mediaMetadata?.extras
        val duration = controller.duration.takeIf { it > 0L } ?: _uiState.value.durationMs
        val pos = controller.currentPosition.coerceAtLeast(0L)
        val buffering = controller.playbackState == Player.STATE_BUFFERING

        _uiState.update { current ->
            if (item == null) {
                if (controller.mediaItemCount == 0) {
                    current.copy(
                        hasActiveTrack = false,
                        isMiniPlayerDismissed = false,
                        isPlaying = false,
                        isBuffering = false
                    )
                } else {
                    current.copy(isPlaying = false, isBuffering = false)
                }
            } else {
                val typeId = extras?.getString(DeenlipiAudioCatalog.EXTRA_CONTENT_TYPE)
                    ?: current.contentType.id
                val contentType = AudioContentType.fromId(typeId)
                val trackId = extras?.getString(DeenlipiAudioCatalog.EXTRA_TRACK_ID) ?: item.mediaId
                val titleBn = extras?.getString(DeenlipiAudioCatalog.EXTRA_TITLE_BN)
                    ?: item.mediaMetadata.title?.toString()
                    ?: current.titleBn
                val subtitleBn = extras?.getString(DeenlipiAudioCatalog.EXTRA_SUBTITLE_BN)
                    ?: item.mediaMetadata.artist?.toString()
                    ?: current.subtitleBn
                val attributionNoteBn = extras?.getString(DeenlipiAudioCatalog.EXTRA_ATTRIBUTION_BN)
                    ?: current.attributionNoteBn
                val surahNumber = extras?.getInt(DeenlipiAudioCatalog.EXTRA_SURAH_NUMBER, current.surahNumber)
                    ?: current.surahNumber
                val ayahNumber = extras?.getInt(DeenlipiAudioCatalog.EXTRA_AYAH_NUMBER, 0) ?: 0
                val ayahTotal = extras?.getInt(DeenlipiAudioCatalog.EXTRA_AYAH_TOTAL, 0) ?: 0
                val reciterId = extras?.getString(DeenlipiAudioCatalog.EXTRA_RECITER_ID)
                    ?: current.reciterId
                val updatedBookmark = if (trackId.isNotBlank() && ayahNumber == 0) {
                    SavedAudioResumeInfo(
                        contentType = contentType,
                        trackId = trackId,
                        titleBn = titleBn,
                        subtitleBn = subtitleBn,
                        attributionNoteBn = attributionNoteBn,
                        surahNumber = surahNumber,
                        reciterId = reciterId,
                        positionMs = pos,
                        durationMs = duration
                    )
                } else {
                    current.resumeBookmark
                }
                current.copy(
                    hasActiveTrack = true,
                    isMiniPlayerDismissed = if (revealMiniPlayer) false else current.isMiniPlayerDismissed,
                    contentType = contentType,
                    trackId = trackId,
                    titleBn = titleBn,
                    subtitleBn = subtitleBn,
                    attributionNoteBn = attributionNoteBn,
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    ayahTotal = ayahTotal,
                    reciterId = reciterId,
                    isPlaying = controller.isPlaying,
                    isBuffering = buffering,
                    positionMs = pos,
                    durationMs = duration,
                    errorMessageBn = null,
                    resumeBookmark = updatedBookmark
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
                        isBuffering = controller.playbackState == Player.STATE_BUFFERING,
                        resumeBookmark = it.resumeBookmark?.copy(
                            positionMs = pos,
                            durationMs = dur
                        )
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

