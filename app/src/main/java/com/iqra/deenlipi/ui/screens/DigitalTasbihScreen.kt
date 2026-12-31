package com.iqra.deenlipi.ui.screens

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import com.iqra.deenlipi.ui.components.DeenlipiRecordingWatermark
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.DhikrEntity
import com.iqra.deenlipi.data.TasbihSessionEntity
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.services.SampleDataTracker
import com.iqra.deenlipi.services.TasbihCompletionCueHelper
import com.iqra.deenlipi.services.VerifiedZikrCatalog
import com.iqra.deenlipi.ui.components.SampleDataClearConfirmDialog
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.arabicTextStyle
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield
import java.util.Locale

private class TasbihAudioPlayerState(private val context: Context) {
    var isTtsReady by mutableStateOf(false)
        private set

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var prePreparedPath: String? = null
    private var prePreparedPlayer: MediaPlayer? = null
    private val retiringPlayers = mutableListOf<MediaPlayer>()
    private var activeClipDone: CompletableDeferred<Unit>? = null
    private var activeClipDurationMs: Long = 1400L

    private fun ensureTtsFallback() {
        if (tts != null) return
        runCatching {
            val appCtx = context.applicationContext ?: context
            tts = TextToSpeech(appCtx) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.setSpeechRate(0.90f)
                    isTtsReady = true
                }
            }
        }
    }

    private fun createPreparedAssetPlayer(assetPath: String): MediaPlayer? {
        return runCatching {
            val afd = context.assets.openFd(assetPath)
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                prepare()
            }
        }.getOrNull()
    }

    fun prewarmAsset(dhikr: DhikrEntity) {
        val assetPath = VerifiedZikrCatalog.resolveAudioAssetPath(dhikr) ?: return
        if (prePreparedPath == assetPath && prePreparedPlayer != null) return
        runCatching { prePreparedPlayer?.release() }
        prePreparedPath = assetPath
        prePreparedPlayer = createPreparedAssetPlayer(assetPath)
    }

    fun speak(dhikr: DhikrEntity, allowSmoothTailOverlap: Boolean = false) {
        val prevMp = mediaPlayer
        if (allowSmoothTailOverlap && prevMp != null) {
            // Let the already-fading tail finish its final ~90ms fade-out cleanly in parallel
            activeClipDone?.complete(Unit)
            activeClipDone = null
            mediaPlayer = null
            retiringPlayers.add(prevMp)
            prevMp.setOnCompletionListener { finished ->
                retiringPlayers.remove(finished)
                runCatching { finished.release() }
            }
        } else {
            stop(keepPrePrepared = true)
        }

        val assetPath = VerifiedZikrCatalog.resolveAudioAssetPath(dhikr)
        if (assetPath != null) {
            val playedAsset = runCatching {
                val mp = if (prePreparedPath == assetPath && prePreparedPlayer != null) {
                    prePreparedPlayer!!.also {
                        prePreparedPlayer = null
                        prePreparedPath = null
                    }
                } else {
                    createPreparedAssetPlayer(assetPath) ?: return@runCatching false
                }
                val deferred = CompletableDeferred<Unit>()
                val durMs = mp.duration.toLong().coerceIn(600L, 14_000L)
                activeClipDurationMs = durMs
                activeClipDone = deferred
                mp.setOnCompletionListener { finishedMp ->
                    deferred.complete(Unit)
                    runCatching { finishedMp.release() }
                    if (mediaPlayer === finishedMp) mediaPlayer = null
                    if (activeClipDone === deferred) activeClipDone = null
                }
                mp.setOnErrorListener { erroredMp, _, _ ->
                    deferred.complete(Unit)
                    runCatching { erroredMp.release() }
                    if (mediaPlayer === erroredMp) mediaPlayer = null
                    if (activeClipDone === deferred) activeClipDone = null
                    true
                }
                mediaPlayer = mp
                mp.start()
                // Pre-prepare next beat immediately for gapless flowing circle loop
                prewarmAsset(dhikr)
                true
            }.getOrDefault(false)
            if (playedAsset) return
        }

        // Graceful TTS fallback only for user-typed custom dhikrs without bundled recitation
        ensureTtsFallback()
        val engine = tts ?: return
        if (!isTtsReady) return
        runCatching {
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            val arSa = Locale.forLanguageTag("ar-SA")
            val arGeneric = Locale.forLanguageTag("ar")
            val bnBd = Locale.forLanguageTag("bn-BD")
            val cleanName = VerifiedZikrCatalog.cleanDisplayName(dhikr.nameBn)
            val spokenText = when {
                dhikr.arabicText.isNotBlank() && engine.isLanguageAvailable(arSa) >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = arSa
                    dhikr.arabicText
                }
                dhikr.arabicText.isNotBlank() && engine.isLanguageAvailable(arGeneric) >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = arGeneric
                    dhikr.arabicText
                }
                else -> {
                    if (engine.isLanguageAvailable(bnBd) >= TextToSpeech.LANG_AVAILABLE) {
                        engine.language = bnBd
                    }
                    dhikr.pronunciationBn.ifBlank { cleanName }
                }
            }
            activeClipDurationMs = 1500L
            engine.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "tasbih_${dhikr.id}")
        }
    }

    /**
     * Waits right until the smooth fade-out tail begins (~90ms before EOF) so consecutive autoplay
     * recitations blend continuously like a flowing circular chant with zero abrupt cut or dead air.
     */
    suspend fun awaitReadyForSeamlessNextBeat() {
        val pending = activeClipDone
        val dur = activeClipDurationMs
        if (pending != null && dur > 500L) {
            val leadMs = (dur - 95L).coerceAtLeast(380L)
            withTimeoutOrNull(leadMs) {
                pending.await()
            }
        } else {
            delay(1150L)
        }
    }

    fun stop(keepPrePrepared: Boolean = false) {
        activeClipDone?.complete(Unit)
        activeClipDone = null
        runCatching { tts?.stop() }
        runCatching {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        mediaPlayer = null
        retiringPlayers.forEach { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        retiringPlayers.clear()
        if (!keepPrePrepared) {
            runCatching { prePreparedPlayer?.release() }
            prePreparedPlayer = null
            prePreparedPath = null
        }
    }

    fun release() {
        stop(keepPrePrepared = false)
        runCatching { tts?.shutdown() }
        tts = null
    }
}

@Composable
private fun rememberTasbihAudioPlayer(): TasbihAudioPlayerState {
    val context = LocalContext.current
    val player = remember(context) { TasbihAudioPlayerState(context) }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    return player
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DigitalTasbihScreen(
    dhikrs: List<DhikrEntity>,
    activeDhikrId: String?,
    tasbihSessions: List<TasbihSessionEntity>,
    onSelectDhikr: (String) -> Unit,
    onIncrementDhikr: (DhikrEntity, Int) -> Unit,
    onDecrementDhikr: (DhikrEntity) -> Unit,
    onResetDhikr: (DhikrEntity, Int) -> Unit,
    onSaveCustomDhikr: (nameBn: String, arabicText: String, pronunciationBn: String, meaningBn: String, targetCount: Int) -> Unit,
    onDeleteCustomDhikr: (String) -> Unit,
    onBack: () -> Unit,
    initialSoundEnabled: Boolean = true,
    initialHapticEnabled: Boolean = true,
    arabicFontStyleId: String = "INDOPAK",
    onUpdateDhikrTarget: (DhikrEntity, Int) -> Unit = { _, _ -> },
    onToggleSoundEnabled: (Boolean) -> Unit = {},
    onToggleHapticEnabled: (Boolean) -> Unit = {},
    hasSampleData: Boolean = false,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {},
    volumeDownTick: Int = 0
) {
    val view = LocalView.current
    val audioPlayer = rememberTasbihAudioPlayer()

    var isHapticEnabled by remember(initialHapticEnabled) { mutableStateOf(initialHapticEnabled) }
    var isSoundEnabled by remember(initialSoundEnabled) { mutableStateOf(initialSoundEnabled) }
    var isAutoPlaying by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("সব") }
    var showResetDialog by remember { mutableStateOf(false) }
    var showAddCustomDialog by remember { mutableStateOf(false) }
    var showZikrPickerDialog by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    val tasbihContext = LocalContext.current
    var tasbihSampleDismissed by remember {
        mutableStateOf(SampleDataTracker.isPromptDismissed(tasbihContext, SampleDataFeature.TASBIH))
    }
    var showTasbihClearSampleDialog by remember { mutableStateOf(false) }
    val tasbihPrefs = remember(tasbihContext) {
        tasbihContext.getSharedPreferences("deenlipi_tasbih_prefs", Context.MODE_PRIVATE)
    }
    var showVolumeOnboardingTip by remember {
        mutableStateOf(!tasbihPrefs.getBoolean("tasbih_vol_tip_seen", false))
    }
    var lastHandledVolumeTick by remember { mutableIntStateOf(volumeDownTick) }

    val fallbackDhikr = remember {
        DhikrEntity(
            id = "default",
            nameBn = "সুবহানাল্লাহ",
            arabicText = "سُبْحَانَ اللّٰهِ",
            pronunciationBn = "সুবহানাল্লাহ",
            meaningBn = "আল্লাহ সর্বপ্রকার ত্রুটি থেকে পবিত্র।",
            targetCount = 33
        )
    }

    val filteredDhikrs = remember(dhikrs, selectedCategory) {
        if (selectedCategory == "সব") dhikrs
        else {
            val matches = dhikrs.filter { VerifiedZikrCatalog.resolveCategory(it) == selectedCategory }
            matches.ifEmpty { dhikrs }
        }
    }

    var pinnedDhikrId by rememberSaveable {
        mutableStateOf(
            activeDhikrId
                ?: dhikrs.firstOrNull { it.id == "default_subhanallah" || it.id == "subhanallah" }?.id
                ?: dhikrs.firstOrNull()?.id
                ?: "default"
        )
    }
    LaunchedEffect(activeDhikrId) {
        if (!activeDhikrId.isNullOrBlank()) {
            pinnedDhikrId = activeDhikrId
        }
    }

    val activeDhikr = dhikrs.firstOrNull { it.id == pinnedDhikrId }
        ?: dhikrs.firstOrNull { it.id == activeDhikrId }
        ?: filteredDhikrs.firstOrNull()
        ?: dhikrs.firstOrNull()
        ?: fallbackDhikr

    val cleanTitleBn = remember(activeDhikr.id, activeDhikr.nameBn) {
        VerifiedZikrCatalog.cleanDisplayName(activeDhikr.nameBn)
    }
    val cleanPronunciationBn = remember(activeDhikr.id, activeDhikr.pronunciationBn, cleanTitleBn) {
        VerifiedZikrCatalog.cleanDisplayName(activeDhikr.pronunciationBn.ifBlank { cleanTitleBn })
    }
    val cleanMeaningBn = remember(activeDhikr.id, activeDhikr.meaningBn) {
        activeDhikr.meaningBn
            .replace("জান্নাতের বাগান", "")
            .trim()
            .ifBlank { "আল্লাহর পবিত্রতা ও প্রশংসা।" }
    }
    val activeCategoryBn = remember(activeDhikr.id, activeDhikr.isCustom, cleanTitleBn) {
        VerifiedZikrCatalog.resolveCategory(activeDhikr)
    }

    var currentTarget by remember(activeDhikr.id, activeDhikr.targetCount) {
        mutableIntStateOf(activeDhikr.targetCount)
    }

    val isLimitReached = currentTarget > 0 && activeDhikr.currentCount >= currentTarget
    val circleStepCount = remember(currentTarget) {
        when {
            currentTarget in 1..36 -> currentTarget
            currentTarget > 36 -> 36
            else -> 33
        }
    }

    val dialProgress by animateFloatAsState(
        targetValue = when {
            currentTarget > 0 -> (activeDhikr.currentCount.toFloat() / currentTarget.toFloat()).coerceIn(0f, 1f)
            else -> ((activeDhikr.currentCount % 33).toFloat() / 33f)
        },
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "tasbihDialProgress"
    )

    val wheelRotationDeg by animateFloatAsState(
        targetValue = run {
            val stepDeg = 360f / circleStepCount.toFloat()
            val activeStepIndex = when {
                activeDhikr.currentCount <= 0 -> 0f
                currentTarget > 0 -> {
                    val capped = activeDhikr.currentCount.coerceAtMost(currentTarget)
                    ((capped - 1).toFloat() / currentTarget.toFloat()) * circleStepCount.toFloat()
                }
                else -> (activeDhikr.currentCount - 1).toFloat()
            }
            -activeStepIndex * stepDeg
        },
        animationSpec = tween(durationMillis = if (isAutoPlaying) 520 else 360, easing = FastOutSlowInEasing),
        label = "tasbihRadialRotation"
    )

    var tapTrigger by remember { mutableStateOf(false) }
    val orbScale by animateFloatAsState(
        targetValue = if (tapTrigger) 0.94f else 1f,
        animationSpec = tween(durationMillis = 80),
        label = "tasbihOrbPulse",
        finishedListener = { tapTrigger = false }
    )

    LaunchedEffect(activeDhikr.id, isSoundEnabled) {
        if (isSoundEnabled) audioPlayer.prewarmAsset(activeDhikr)
    }

    fun performSingleCount(speakClip: Boolean, smoothOverlap: Boolean = false) {
        pinnedDhikrId = activeDhikr.id
        if (currentTarget > 0 && activeDhikr.currentCount >= currentTarget) {
            isAutoPlaying = false
            return
        }
        tapTrigger = true
        val prevCount = activeDhikr.currentCount
        val nextCount = prevCount + 1
        val reachedTargetNow = currentTarget > 0 && nextCount >= currentTarget

        if (isHapticEnabled) {
            view.performHapticFeedback(
                if (reachedTargetNow) HapticFeedbackConstants.LONG_PRESS
                else HapticFeedbackConstants.CLOCK_TICK
            )
        }
        if (speakClip && isSoundEnabled) {
            audioPlayer.speak(activeDhikr, allowSmoothTailOverlap = smoothOverlap)
        }
        if (TasbihCompletionCueHelper.shouldPlayCompletionCue(
                previousCount = prevCount,
                newCount = nextCount,
                targetCount = currentTarget,
                soundEnabled = isSoundEnabled
            )
        ) {
            TasbihCompletionCueHelper.playGentleCompletionTone()
        }
        onIncrementDhikr(activeDhikr, currentTarget)
        if (reachedTargetNow) {
            isAutoPlaying = false
        }
    }

    val latestActiveDhikr by rememberUpdatedState(activeDhikr)

    LaunchedEffect(volumeDownTick) {
        if (volumeDownTick > lastHandledVolumeTick) {
            lastHandledVolumeTick = volumeDownTick
            performSingleCount(speakClip = true)
            if (showVolumeOnboardingTip) {
                showVolumeOnboardingTip = false
                tasbihPrefs.edit().putBoolean("tasbih_vol_tip_seen", true).apply()
            }
        }
    }
    val latestCurrentTarget by rememberUpdatedState(currentTarget)

    // Seamless circular auto-play loop: repeats the active Dhikr continuously until target or manual pause,
    // never switching automatically to another Dhikr.
    LaunchedEffect(isAutoPlaying, activeDhikr.id, isSoundEnabled) {
        if (!isAutoPlaying) return@LaunchedEffect
        while (kotlin.coroutines.coroutineContext.isActive && isAutoPlaying) {
            val current = latestActiveDhikr
            val target = latestCurrentTarget
            if (target > 0 && current.currentCount >= target) {
                isAutoPlaying = false
                break
            }
            yield()
            if (isSoundEnabled) {
                audioPlayer.speak(current, allowSmoothTailOverlap = true)
                audioPlayer.awaitReadyForSeamlessNextBeat()
            } else {
                delay(900L)
            }
            if (isAutoPlaying) {
                performSingleCount(speakClip = false)
            }
        }
    }

    val dialBgOuter = Color(0xFF061A14)
    val dialBgGlow = Color(0xFF0E3428)
    val dialGold = Color(0xFFF0B429)
    val mutedSage = Color(0xFF8FA89F)
    val dialSurfaceBg = Color(0xFF072219)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(dialBgGlow, dialBgOuter),
                    radius = 960f
                )
            )
    ) {
        val screenMinHeight = maxHeight
        val screenMaxWidth = maxWidth
        val dialDiameter = minOf(
            screenMaxWidth * 0.80f,
            (screenMinHeight - 245.dp).coerceAtLeast(180.dp)
        ).coerceIn(180.dp, 320.dp)

        Column(modifier = Modifier.fillMaxSize()) {
            // --- Clean Minimalist Top App Bar (Fixed / Sticky at Top) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        isAutoPlaying = false
                        audioPlayer.stop()
                        onBack()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ফিরে যান",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ডিজিটাল তসবীহ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                DeenlipiRecordingWatermark(
                    darkSurface = true,
                    modifier = Modifier.padding(end = 2.dp)
                )
                IconButton(onClick = { showHistoryDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "তাসবীহ হিস্ট্রি",
                        tint = dialGold
                    )
                }
                IconButton(
                    onClick = {
                        isAutoPlaying = false
                        showAddCustomDialog = true
                    },
                    modifier = Modifier.testTag("tasbih_add_dhikr")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "নতুন আমল যোগ করুন",
                        tint = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            if (showTasbihClearSampleDialog) {
                SampleDataClearConfirmDialog(
                    onConfirm = {
                        showTasbihClearSampleDialog = false
                        onClearSampleData()
                    },
                    onDismiss = { showTasbihClearSampleDialog = false }
                )
            }

            // --- Single Clean Minimalist Active Zikr Selector Pill (replaces 2 stacked tab rows) ---
            Surface(
                color = Color(0xFF134836).copy(alpha = 0.78f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, dialGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .clickable {
                        isAutoPlaying = false
                        showZikrPickerDialog = true
                    }
                    .testTag("tasbih_selector_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$activeCategoryBn · $cleanTitleBn",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "জিকির পরিবর্তন",
                        tint = dialGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- NamesOfAllah-Style Counter Header & Gold Hairline Progress ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                append("$activeCategoryBn · ")
                            }
                            withStyle(SpanStyle(color = dialGold, fontWeight = FontWeight.ExtraBold)) {
                                append(if (currentTarget > 0) "${BengaliFormat.number(currentTarget)} বার" else "অসীম")
                            }
                        },
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.testTag("tasbih_counter_header")
                    ) {
                        Text(
                            text = BengaliFormat.number(activeDhikr.currentCount),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = dialGold
                        )
                        Text(
                            text = if (currentTarget > 0) " / ${BengaliFormat.number(currentTarget)}" else " / ∞",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = mutedSage
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(dialProgress.coerceIn(0f, 1f))
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(dialGold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // --- Radial Tasbih Dial & 33-Dot Glowing Circle (Exact NamesOfAllah DNA) ---
            val inactivePaint = remember {
                android.graphics.Paint().apply {
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                    color = Color(0xFF93ACA4).toArgb()
                }
            }
            val activeSlotPaint = remember {
                android.graphics.Paint().apply {
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                    color = Color(0xFFF0B429).toArgb()
                    isFakeBoldText = true
                }
            }

            Box(
                modifier = Modifier
                    .size(dialDiameter)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        performSingleCount(speakClip = true)
                    }
                    .testTag("tasbih_beads_view"),
                contentAlignment = Alignment.Center
            ) {
                val activeStepIndex = when {
                    activeDhikr.currentCount <= 0 -> 0
                    currentTarget > 0 -> ((activeDhikr.currentCount.coerceAtMost(currentTarget) - 1) * circleStepCount) / currentTarget
                    else -> (activeDhikr.currentCount - 1) % circleStepCount
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rMax = size.minDimension / 2f
                    val rOuterRing = rMax * 0.94f
                    val rInnerRing = rMax * 0.64f
                    val rMidText = (rOuterRing + rInnerRing) * 0.5f
                    val rDotsRing = rMax * 0.555f
                    val maxBandW = (rOuterRing - rInnerRing) * 0.86f
                    val stepDeg = 360f / circleStepCount.toFloat()

                    // Soft radial center emerald glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF154D3B).copy(alpha = 0.7f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = rDotsRing * 1.15f
                        ),
                        radius = rDotsRing * 1.15f,
                        center = Offset(cx, cy)
                    )

                    // Concentric hairline gold rings
                    drawCircle(
                        color = dialGold.copy(alpha = 0.28f),
                        radius = rOuterRing,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = dialGold.copy(alpha = 0.25f),
                        radius = rInnerRing,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Glowing Dot Progress Ring (exact count dots up to 36, or normalized 33 dots)
                    val totalDots = if (currentTarget in 1..36) currentTarget else 33
                    val litDots = when {
                        activeDhikr.currentCount <= 0 -> 0
                        currentTarget > 0 -> ((activeDhikr.currentCount.toFloat() / currentTarget.toFloat()) * totalDots.toFloat())
                            .toInt()
                            .coerceIn(1, totalDots)
                        else -> ((activeDhikr.currentCount - 1) % totalDots) + 1
                    }
                    val dotDeg = 360f / totalDots.toFloat()
                    for (dIdx in 0 until totalDots) {
                        val deg = -90f + (dIdx + 1) * dotDeg
                        val rad = Math.toRadians(deg.toDouble())
                        val dx = cx + (rDotsRing * kotlin.math.cos(rad)).toFloat()
                        val dy = cy + (rDotsRing * kotlin.math.sin(rad)).toFloat()
                        if (dIdx < litDots) {
                            drawCircle(
                                color = dialGold.copy(alpha = 0.28f),
                                radius = 5.5.dp.toPx(),
                                center = Offset(dx, dy)
                            )
                            drawCircle(
                                color = dialGold,
                                radius = 3.2.dp.toPx(),
                                center = Offset(dx, dy)
                            )
                        } else {
                            drawCircle(
                                color = Color(0xFF28473D),
                                radius = 2.4.dp.toPx(),
                                center = Offset(dx, dy)
                            )
                        }
                    }

                    // Rotating Numeral / Step Spokes around outer radial ring
                    val spokeTextSize = (rMax * 0.068f).coerceIn(12f, 24f)
                    val canvas = drawContext.canvas.nativeCanvas
                    for (i in 0 until circleStepCount) {
                        val rawDeg = i * stepDeg + wheelRotationDeg
                        val normDeg = ((rawDeg % 360f) + 360f) % 360f
                        val distFromTop = kotlin.math.min(normDeg, 360f - normDeg)
                        if (distFromTop < 2.2f && i == activeStepIndex) continue

                        val stepDisplayNum = if (currentTarget > circleStepCount) {
                            ((i + 1) * currentTarget) / circleStepCount
                        } else {
                            i + 1
                        }
                        val label = BengaliFormat.number(stepDisplayNum)
                        inactivePaint.textSize = spokeTextSize
                        val measured = inactivePaint.measureText(label)
                        if (measured > maxBandW && measured > 0f) {
                            inactivePaint.textSize = (spokeTextSize * (maxBandW / measured)).coerceAtLeast(9f)
                        }
                        val fm = inactivePaint.fontMetrics
                        val baseOffset = -(fm.ascent + fm.descent) / 2f

                        canvas.save()
                        canvas.translate(cx, cy)
                        if (normDeg in 0f..180f) {
                            canvas.rotate(normDeg - 90f)
                            canvas.drawText(label, rMidText, baseOffset, inactivePaint)
                        } else {
                            canvas.rotate(normDeg + 90f)
                            canvas.drawText(label, -rMidText, baseOffset, inactivePaint)
                        }
                        canvas.restore()
                    }

                    // Stationary 12-o'clock Gold Bracket & Active Count Label
                    val slotW = (rMax * 0.145f).coerceIn(22.dp.toPx(), 32.dp.toPx())
                    val slotTop = cy - rOuterRing - 2.dp.toPx()
                    val slotBottom = cy - rInnerRing + 2.dp.toPx()
                    drawRoundRect(
                        color = dialSurfaceBg,
                        topLeft = Offset(cx - slotW / 2f, slotTop),
                        size = Size(slotW, slotBottom - slotTop),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                    drawRoundRect(
                        color = dialGold,
                        topLeft = Offset(cx - slotW / 2f, slotTop),
                        size = Size(slotW, slotBottom - slotTop),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                        style = Stroke(width = 1.35.dp.toPx())
                    )

                    val activeBracketLabel = BengaliFormat.number(activeDhikr.currentCount.coerceAtLeast(1))
                    activeSlotPaint.textSize = (spokeTextSize * 1.15f)
                    val aMeasured = activeSlotPaint.measureText(activeBracketLabel)
                    if (aMeasured > maxBandW && aMeasured > 0f) {
                        activeSlotPaint.textSize = (activeSlotPaint.textSize * (maxBandW / aMeasured)).coerceAtLeast(10f)
                    }
                    val aFm = activeSlotPaint.fontMetrics
                    val aBaseOffset = -(aFm.ascent + aFm.descent) / 2f
                    canvas.save()
                    canvas.translate(cx, cy)
                    canvas.rotate(90f)
                    canvas.drawText(activeBracketLabel, -rMidText, aBaseOffset, activeSlotPaint)
                    canvas.restore()

                    // Stationary Top Gold Downward Pointer (▼)
                    val triSize = 6.dp.toPx()
                    val pointerY = slotTop - 2.dp.toPx()
                    val pointerPath = Path().apply {
                        moveTo(cx, pointerY + triSize)
                        lineTo(cx - triSize * 0.8f, pointerY - triSize * 0.45f)
                        lineTo(cx + triSize * 0.8f, pointerY - triSize * 0.45f)
                        close()
                    }
                    drawPath(path = pointerPath, color = dialGold)
                }

                // Center Glowing Arabic & Bengali Pronunciation Tap Orb inside the 33-dot circle
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth(0.50f)
                        .scale(orbScale)
                        .clip(CircleShape)
                        .clickable { performSingleCount(speakClip = true) }
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                        .testTag("tasbih_large_counter_button"),
                    contentAlignment = Alignment.Center
                ) {
                    val maxW = with(LocalDensity.current) { maxWidth.toPx() }.coerceAtLeast(1f)
                    val textMeasurer = rememberTextMeasurer()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (activeDhikr.arabicText.isNotBlank()) {
                            AnimatedContent(
                                targetState = activeDhikr.id,
                                transitionSpec = {
                                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = tween(220)))
                                        .togetherWith(fadeOut(tween(140)))
                                },
                                label = "tasbih_center_arabic"
                            ) {
                                Text(
                                    text = QuranService.formatArabicForHafeziDisplay(
                                        activeDhikr.arabicText,
                                        arabicFontStyleId
                                    ),
                                    style = arabicTextStyle(
                                        fontSize = when {
                                            dialDiameter < 220.dp && activeDhikr.arabicText.length > 35 -> 14.sp
                                            dialDiameter < 220.dp -> 18.sp
                                            activeDhikr.arabicText.length > 42 -> 18.sp
                                            else -> 23.sp
                                        },
                                        styleId = arabicFontStyleId,
                                        lineHeightMultiplier = 1.55f
                                    ),
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        val fittedTitleSize = remember(cleanPronunciationBn, maxW) {
                            var candidate = 14f
                            while (candidate > 9f) {
                                val res = textMeasurer.measure(
                                    text = AnnotatedString(cleanPronunciationBn),
                                    style = TextStyle(fontSize = candidate.sp, fontWeight = FontWeight.Bold),
                                    maxLines = 2
                                )
                                if (!res.didOverflowWidth && res.size.width <= maxW) break
                                candidate -= 0.5f
                            }
                            candidate.sp
                        }
                        Text(
                            text = cleanPronunciationBn,
                            fontSize = fittedTitleSize,
                            lineHeight = (fittedTitleSize.value * 1.2f).sp,
                            fontWeight = FontWeight.Bold,
                            color = dialGold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isLimitReached) "সম্পন্ন ✓" else "ট্যাপ করে গুনুন",
                            fontSize = 10.sp,
                            color = if (isLimitReached) Color(0xFF4ADE80) else mutedSage,
                            fontWeight = if (isLimitReached) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // --- Clutter-Free Meaning Footer (Matching NamesOfAllahScreen "অর্থ") ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "অর্থ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = mutedSage
                )
                AnimatedContent(
                    targetState = activeDhikr.id,
                    transitionSpec = { fadeIn(tween(240)).togetherWith(fadeOut(tween(140))) },
                    label = "tasbih_meaning"
                ) {
                    Text(
                        text = cleanMeaningBn,
                        fontSize = 17.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("tasbih_meaning_text")
                    )
                }
                if (isLimitReached) {
                    Surface(
                        color = Color(0xFF14532D),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0xFF4ADE80).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clickable { showResetDialog = true }
                            .testTag("tasbih_limit_reached_badge")
                    ) {
                        Text(
                            text = "নির্ধারিত ${BengaliFormat.number(currentTarget)} বার পূর্ণ ✓ (রিসেট করতে ট্যাপ করুন)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDCFCE7),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // --- Compact Audio + Autoplay + Controls Row (NamesOfAllah-Style) ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = if (isSoundEnabled) "শব্দ চালু" else "শব্দ বন্ধ",
                    tint = if (isSoundEnabled) dialGold else mutedSage,
                    modifier = Modifier.size(18.dp)
                )
                Switch(
                    checked = isSoundEnabled,
                    onCheckedChange = { enabled ->
                        isSoundEnabled = enabled
                        if (!enabled) audioPlayer.stop()
                        onToggleSoundEnabled(enabled)
                    },
                    modifier = Modifier
                        .scale(0.78f)
                        .testTag("tasbih_sound_toggle"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = dialGold,
                        checkedTrackColor = dialGold.copy(alpha = 0.35f)
                    )
                )

                Spacer(modifier = Modifier.width(4.dp))

                OutlinedButton(
                    onClick = {
                        isAutoPlaying = false
                        if (isHapticEnabled) {
                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        }
                        onDecrementDhikr(activeDhikr)
                    },
                    border = BorderStroke(1.dp, dialGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(99.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Undo, contentDescription = "একটি কমান", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("-১", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (isLimitReached) {
                            onResetDhikr(activeDhikr, currentTarget)
                            isAutoPlaying = true
                        } else {
                            val nextAuto = !isAutoPlaying
                            isAutoPlaying = nextAuto
                            if (!nextAuto) audioPlayer.stop()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = dialGold,
                        contentColor = dialBgOuter
                    ),
                    shape = RoundedCornerShape(99.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                    modifier = Modifier.testTag("tasbih_autoplay_btn")
                ) {
                    Icon(
                        imageVector = if (isAutoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isAutoPlaying) "বিরতি" else "অটো প্লে",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        isAutoPlaying = false
                        showResetDialog = true
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("tasbih_reset_footer_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "রিসেট",
                        tint = Color(0xFFFF8A80)
                    )
                }

                IconButton(
                    onClick = {
                        val nextHaptic = !isHapticEnabled
                        isHapticEnabled = nextHaptic
                        onToggleHapticEnabled(nextHaptic)
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = "কম্পন",
                        tint = if (isHapticEnabled) Color.White else mutedSage.copy(alpha = 0.45f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // One-time Volume-Down onboarding tip / subtle hint placed below primary controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                if (showVolumeOnboardingTip) {
                    Surface(
                        onClick = {
                            showVolumeOnboardingTip = false
                            tasbihPrefs.edit().putBoolean("tasbih_vol_tip_seen", true).apply()
                        },
                        color = dialGold.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.8.dp, dialGold.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("tasbih_volume_onboarding_tip")
                    ) {
                        Text(
                            text = "↓ ফোনের ভলিউম ডাউন (-) বাটন চেপেও তাসবিহ গোনা যাবে · বুঝেছি ✓",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = dialGold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Text(
                        text = "↓ ভলিউম (-) বাটনেও গোনা যাবে",
                        fontSize = 10.sp,
                        color = mutedSage.copy(alpha = 0.85f),
                        modifier = Modifier.testTag("tasbih_volume_down_hint")
                    )
                }
            }

            if (hasSampleData || (tasbihSessions.isEmpty() && !tasbihSampleDismissed)) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFF103A2C).copy(alpha = 0.88f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, dialGold.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (hasSampleData) {
                                "নমুনা ডেটা চালু — বুঝে নিলে ১ ট্যাপে মুছুন"
                            } else {
                                "তাসবিহ সেশন বুঝতে নমুনা ডেটা দেখবেন?"
                            },
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.weight(1f)
                        )
                        if (hasSampleData) {
                            TextButton(
                                onClick = { showTasbihClearSampleDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("sample_data_clear_btn_tasbih")
                            ) {
                                Text("মুছুন", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = dialGold)
                            }
                        } else {
                            TextButton(
                                onClick = onLoadSampleData,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("sample_data_load_btn_tasbih")
                            ) {
                                Text("হ্যাঁ, দেখুন", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = dialGold)
                            }
                            TextButton(
                                onClick = {
                                    tasbihSampleDismissed = true
                                    SampleDataTracker.dismissPrompt(tasbihContext, SampleDataFeature.TASBIH)
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("sample_data_dismiss_btn_tasbih")
                            ) {
                                Text("না", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // --- Target Limit Selector Pills (৩৩, ৩৪, ১০০, কাস্টম, সীমাহীন) ---
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(33, 34, 100, 0).forEach { target ->
                    val isSelected = currentTarget == target
                    val label = if (target == 0) "সীমাহীন" else "${BengaliFormat.number(target)} বার"
                    Surface(
                        color = if (isSelected) PrimaryGreen else Color.White.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (isSelected) dialGold else dialGold.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .testTag("tasbih_target_chip_$target")
                            .clickable {
                                currentTarget = target
                                isAutoPlaying = false
                                onUpdateDhikrTarget(activeDhikr, target)
                            }
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                val isCustomActive = currentTarget !in setOf(33, 34, 100, 0)
                Surface(
                    color = if (isCustomActive) PrimaryGreen else Color.White.copy(alpha = 0.06f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (isCustomActive) dialGold else dialGold.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .testTag("tasbih_custom_target_chip")
                        .clickable { showCustomTargetDialog = true }
                ) {
                    Text(
                        text = if (isCustomActive) "কাস্টম (${BengaliFormat.number(currentTarget)})" else "কাস্টম",
                        fontSize = 11.sp,
                        fontWeight = if (isCustomActive) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
        }
    }

    // --- Categorized Zikr Switcher Dialog (Opened from the clean single pill) ---
    if (showZikrPickerDialog) {
        AlertDialog(
            onDismissRequest = { showZikrPickerDialog = false },
            title = {
                Text(
                    text = "জিকির নির্বাচন করুন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(VerifiedZikrCatalog.CATEGORIES_BN) { idx, category ->
                            val isChosen = selectedCategory == category
                            Surface(
                                color = if (isChosen) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .testTag("tasbih_category_$idx")
                                    .clickable { selectedCategory = category }
                            ) {
                                Text(
                                    text = category,
                                    fontSize = 11.sp,
                                    fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    filteredDhikrs.forEach { dhikr ->
                        val isSelected = dhikr.id == activeDhikr.id
                        val pillName = VerifiedZikrCatalog.cleanDisplayName(dhikr.nameBn)
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tasbih_dhikr_pill_${dhikr.id}")
                                .clickable {
                                    isAutoPlaying = false
                                    audioPlayer.stop()
                                    pinnedDhikrId = dhikr.id
                                    onSelectDhikr(dhikr.id)
                                    currentTarget = dhikr.targetCount
                                    showZikrPickerDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pillName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${VerifiedZikrCatalog.resolveCategory(dhikr)} · লক্ষ্য ${if (dhikr.targetCount > 0) BengaliFormat.number(dhikr.targetCount) else "সীমাহীন"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (dhikr.isCustom) {
                                    IconButton(
                                        onClick = {
                                            isAutoPlaying = false
                                            onDeleteCustomDhikr(dhikr.id)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "মুছে ফেলুন",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showZikrPickerDialog = false
                        showAddCustomDialog = true
                    }
                ) {
                    Text("+ নতুন আমল")
                }
            },
            dismissButton = {
                TextButton(onClick = { showZikrPickerDialog = false }) { Text("বন্ধ") }
            }
        )
    }

    // --- Reset Confirmation Dialog ---
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    text = "গণনা রিসেট করবেন?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "বর্তমান সেশনের গণনা (${BengaliFormat.number(activeDhikr.currentCount)}) সংরক্ষিত হয়ে ০ তে ফিরে যাবে।",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isAutoPlaying = false
                        audioPlayer.stop()
                        onResetDhikr(activeDhikr, currentTarget)
                        showResetDialog = false
                    }
                ) {
                    Text("হ্যাঁ, রিসেট করুন", color = Color(0xFFC44D4D), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("বাতিল") }
            }
        )
    }

    // --- Custom Target Dialog ---
    if (showCustomTargetDialog) {
        var customTargetText by remember {
            mutableStateOf(if (currentTarget > 0) currentTarget.toString() else "100")
        }
        var targetError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = {
                Text(
                    text = "কাস্টম তাসবীহ লিমিট",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customTargetText,
                        onValueChange = { customTargetText = it; targetError = null },
                        label = { Text("লক্ষ্যের সংখ্যা (যেমন: 33, 70, 100)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasbih_custom_target_input")
                    )
                    if (targetError != null) {
                        Text(
                            text = targetError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customTargetText.trim().toIntOrNull()
                        if (parsed == null || parsed !in 1..100000) {
                            targetError = "১ থেকে ১০০,০০০ এর মধ্যে সংখ্যা লিখুন"
                        } else {
                            currentTarget = parsed
                            isAutoPlaying = false
                            onUpdateDhikrTarget(activeDhikr, parsed)
                            showCustomTargetDialog = false
                        }
                    }
                ) {
                    Text("নির্ধারণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomTargetDialog = false }) { Text("বাতিল") }
            }
        )
    }

    // --- Add New Amol / Zikr Dialog with Categorized Suggestions ---
    if (showAddCustomDialog) {
        var suggestionSearch by remember { mutableStateOf("") }
        var nameInput by remember { mutableStateOf("") }
        var arabicInput by remember { mutableStateOf("") }
        var pronunciationInput by remember { mutableStateOf("") }
        var meaningInput by remember { mutableStateOf("") }
        var targetInput by remember { mutableStateOf("33") }
        var customError by remember { mutableStateOf<String?>(null) }

        val suggestions = remember(suggestionSearch) {
            VerifiedZikrCatalog.filterSuggestions(suggestionSearch)
        }

        AlertDialog(
            onDismissRequest = { showAddCustomDialog = false },
            title = {
                Text(
                    text = "নতুন আমল ও জিকির যোগ করুন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "অডিওসহ সহীহ জিকির বেছে নিন (অথবা নিচে নিজে লিখুন):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = suggestionSearch,
                        onValueChange = { suggestionSearch = it },
                        placeholder = { Text("জিকির খুঁজুন (সুবহানাল্লাহ, আস্তাগফিরুল্লাহ...)") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zikr_suggestion_search_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        suggestions.take(5).forEach { suggestion ->
                            val isChosen = nameInput == suggestion.nameBn && arabicInput == suggestion.arabicText
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isChosen) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("zikr_suggestion_item_${suggestion.id}")
                                    .clickable {
                                        nameInput = suggestion.nameBn
                                        arabicInput = suggestion.arabicText
                                        pronunciationInput = suggestion.pronunciationBn
                                        meaningInput = suggestion.meaningBn
                                        targetInput = suggestion.recommendedTarget.toString()
                                        customError = null
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${suggestion.categoryBn} • ${suggestion.nameBn}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = suggestion.arabicText,
                                            style = arabicTextStyle(
                                                fontSize = 15.sp,
                                                styleId = arabicFontStyleId,
                                                lineHeightMultiplier = 1.8f
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = suggestion.meaningBn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isChosen) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "নির্বাচিত",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it; customError = null },
                        label = { Text("জিকিরের নাম *") },
                        placeholder = { Text("যেমন: আস্তাগফিরুল্লাহ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = arabicInput,
                        onValueChange = { arabicInput = it },
                        label = { Text("আরবি টেক্সট") },
                        placeholder = { Text("أَسْتَغْفِرُ اللَّهَ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pronunciationInput,
                        onValueChange = { pronunciationInput = it },
                        label = { Text("বাংলা উচ্চারণ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = meaningInput,
                        onValueChange = { meaningInput = it },
                        label = { Text("বাংলা অর্থ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { targetInput = it },
                        label = { Text("লিমিট সংখ্যা (যেমন: ৩৩ বা ১০০)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (customError != null) {
                        Text(
                            text = customError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = nameInput.trim()
                        if (cleanName.isBlank()) {
                            customError = "দয়া করে জিকিরের নাম লিখুন।"
                            return@Button
                        }
                        val target = targetInput.trim().toIntOrNull() ?: 33
                        onSaveCustomDhikr(
                            cleanName,
                            arabicInput.trim(),
                            pronunciationInput.trim(),
                            meaningInput.trim(),
                            target
                        )
                        showAddCustomDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCustomDialog = false }) { Text("বাতিল") }
            }
        )
    }

    // --- Tasbih History Dialog ---
    if (showHistoryDialog) {
        val today = BengaliFormat.todayDateKey()
        val todaySessions = tasbihSessions.filter { it.date == today }
        val todayTotal = todaySessions.sumOf { it.count }
        val allTimeTotal = tasbihSessions.sumOf { it.count }

        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = {
                Text(
                    text = "তাসবীহ হিস্ট্রি ও সারসংক্ষেপ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Surface(
                        color = PrimaryGreen.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("আজকের মোট", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${BengaliFormat.number(todayTotal)} বার",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("সর্বমোট গণনা", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${BengaliFormat.number(allTimeTotal)} বার",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "সাম্প্রতিক সেশনসমূহ:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (tasbihSessions.isEmpty()) {
                        Text(
                            text = "এখনো কোনো সেশন সংরক্ষিত হয়নি।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        tasbihSessions.take(15).forEach { session ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = VerifiedZikrCatalog.cleanDisplayName(session.dhikrNameBn),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = session.date,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "+${BengaliFormat.number(session.count)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("বন্ধ করুন", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
