package com.iqra.deenlipi.ui.screens

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.catalog.NameOfAllah
import com.iqra.deenlipi.data.catalog.NamesOfAllahCatalog
import com.iqra.deenlipi.ui.components.DeenlipiRecordingWatermark
import com.iqra.deenlipi.ui.theme.DarkText
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.MutedText
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield
import java.util.Locale

private class NamesAudioPlayerState(private val context: Context) {
    var isTtsReady by mutableStateOf(false)
        private set

    private val hasBundledClips: Boolean = runCatching {
        context.assets.openFd("asma_audio/1.mp3").use { true }
    }.getOrDefault(false)

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var activeClipDone: CompletableDeferred<Unit>? = null
    private var activeClipDurationMs: Long = 1000L

    private fun ensureTtsFallback() {
        if (hasBundledClips || tts != null) return
        runCatching {
            val appCtx = context.applicationContext ?: context
            tts = TextToSpeech(appCtx) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.setSpeechRate(0.88f)
                    isTtsReady = true
                }
            }
        }
    }

    fun speak(name: NameOfAllah) {
        stop()
        // Play exact pre-sliced voice clip from assets/asma_audio/<id>.mp3
        val playedAsset = runCatching {
            val afd = context.assets.openFd("asma_audio/${name.id}.mp3")
            val mp = MediaPlayer()
            val deferred = CompletableDeferred<Unit>()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.prepare()
            val durMs = mp.duration.toLong().coerceIn(500L, 2800L)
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
            true
        }.getOrDefault(false)
        if (playedAsset) return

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
            val bnGeneric = Locale.forLanguageTag("bn")
            val spokenText = when {
                engine.isLanguageAvailable(arSa) >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = arSa
                    name.arabic
                }
                engine.isLanguageAvailable(arGeneric) >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = arGeneric
                    name.arabic
                }
                engine.isLanguageAvailable(bnBd) >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = bnBd
                    name.bangla
                }
                engine.isLanguageAvailable(bnGeneric) >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = bnGeneric
                    name.bangla
                }
                else -> name.bangla
            }
            engine.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "asma_${name.id}")
        }
    }

    suspend fun awaitCurrentClipFinished() {
        val pending = activeClipDone
        if (pending != null) {
            val boundMs = (activeClipDurationMs + 500L).coerceIn(800L, 3500L)
            withTimeoutOrNull(boundMs) {
                pending.await()
            }
        } else {
            delay(1300L)
        }
    }

    fun stop() {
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
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
    }
}

@Composable
private fun rememberNamesAudioPlayer(): NamesAudioPlayerState {
    val context = LocalContext.current
    val player = remember(context) { NamesAudioPlayerState(context) }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    return player
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NamesOfAllahScreen(
    onBack: () -> Unit
) {
    var selectedMode by remember { mutableStateOf("challenge") } // "challenge" or "list"
    val names = NamesOfAllahCatalog.names
    val audioPlayer = rememberNamesAudioPlayer()

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        text = "আসমাউল হুসনা",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান"
                        )
                    }
                },
                actions = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(modifier = Modifier.padding(3.dp)) {
                            Surface(
                                color = if (selectedMode == "challenge") PrimaryGreen else Color.Transparent,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.clickable { selectedMode = "challenge" }
                            ) {
                                Text(
                                    text = "ডায়াল মোড",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = if (selectedMode == "challenge") Color.White else MutedText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                color = if (selectedMode == "list") PrimaryGreen else Color.Transparent,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.clickable { selectedMode = "list" }
                            ) {
                                Text(
                                    text = "কার্ড তালিকা",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = if (selectedMode == "list") Color.White else MutedText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (selectedMode == "challenge") {
                NamesChallengeView(names = names, audioPlayer = audioPlayer)
            } else {
                NamesListView(names = names, audioPlayer = audioPlayer)
            }
        }
    }
}

/**
 * Radial Clock / Tasbih Dial replica matching the Asma-ul-Husna 99-Names animation.
 */
@Composable
private fun NamesChallengeView(
    names: List<NameOfAllah>,
    audioPlayer: NamesAudioPlayerState
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var cumulativeStep by remember { mutableIntStateOf(0) }
    var isAutoPlaying by remember { mutableStateOf(false) }
    var isSoundEnabled by remember { mutableStateOf(true) }
    var speakNonce by remember { mutableIntStateOf(0) }
    var lastSpokenIndex by remember { mutableIntStateOf(-1) }
    var lastSpokenNonce by remember { mutableIntStateOf(0) }

    val totalCount = names.size.coerceAtLeast(1)
    val stepDeg = 360f / totalCount

    fun stepTo(nextIdx: Int) {
        val wrapped = ((nextIdx % totalCount) + totalCount) % totalCount
        val rawDelta = wrapped - currentIndex
        val shortestDelta = when {
            rawDelta > totalCount / 2 -> rawDelta - totalCount
            rawDelta < -totalCount / 2 -> rawDelta + totalCount
            else -> rawDelta
        }
        currentIndex = wrapped
        cumulativeStep += shortestDelta
    }

    val currentName = names.getOrElse(currentIndex) { names.first() }

    // Pronounce each Name of Allah aloud via loudspeaker when stepped/played
    LaunchedEffect(currentIndex, isSoundEnabled, audioPlayer.isTtsReady, speakNonce) {
        if (!isSoundEnabled) {
            audioPlayer.stop()
            return@LaunchedEffect
        }
        if (currentIndex != lastSpokenIndex || speakNonce != lastSpokenNonce) {
            lastSpokenIndex = currentIndex
            lastSpokenNonce = speakNonce
            audioPlayer.speak(currentName)
        }
    }

    // Smooth auto-advance reel loop synced cleanly to each clip's actual spoken length
    LaunchedEffect(isAutoPlaying, currentIndex, isSoundEnabled) {
        if (isAutoPlaying) {
            yield()
            if (isSoundEnabled) {
                audioPlayer.awaitCurrentClipFinished()
                delay(420L)
            } else {
                delay(1200L)
            }
            if (currentIndex < totalCount - 1) {
                stepTo(currentIndex + 1)
            } else {
                isAutoPlaying = false
            }
        }
    }
    val dialBgOuter = Color(0xFF061A14)
    val dialBgGlow = Color(0xFF0E3428)
    val dialGold = Color(0xFFF0B429)
    val mutedSage = Color(0xFF8FA89F)

    val wheelRotationDeg by animateFloatAsState(
        targetValue = -cumulativeStep * stepDeg,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "asma_wheel_rotation"
    )
    val headerProgress by animateFloatAsState(
        targetValue = (currentIndex + 1).toFloat() / totalCount.toFloat(),
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "asma_progress_bar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(dialBgGlow, dialBgOuter),
                    radius = 900f
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("names_challenge_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Exact Video Header + N / ৯৯ Counter + Gold Hairline Progress
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                            append("আল্লাহর ")
                        }
                        withStyle(SpanStyle(color = dialGold, fontWeight = FontWeight.ExtraBold)) {
                            append("৯৯")
                        }
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                            append("টি নাম")
                        }
                    },
                    fontSize = 18.sp
                )

                DeenlipiRecordingWatermark(darkSurface = true)

                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.testTag("names_counter_text")
                ) {
                    Text(
                        text = BengaliFormat.number(currentIndex + 1),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = dialGold
                    )
                    Text(
                        text = " / ${BengaliFormat.number(totalCount)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = mutedSage
                    )
                }
            }

            // Thin horizontal hairline progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(headerProgress.coerceIn(0f, 1f))
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(dialGold)
                )
            }
        }

        // Radial 99-Names Wheel + 33-Dot Inner Tasbih Ring + Stationary 12-o'clock Gold Pointer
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
                .fillMaxWidth(0.88f)
                .aspectRatio(1f)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val dx = offset.x - size.width / 2f
                        val dy = offset.y - size.height / 2f
                        val distSq = dx * dx + dy * dy
                        val innerThreshold = (size.width * 0.24f) * (size.width * 0.24f)
                        if (distSq <= innerThreshold) {
                            isAutoPlaying = !isAutoPlaying
                        } else if (dx >= 0f) {
                            stepTo(currentIndex + 1)
                        } else {
                            stepTo(currentIndex - 1)
                        }
                    }
                }
                .testTag("names_radial_dial"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val rMax = size.minDimension / 2f
                val rOuterRing = rMax * 0.94f
                val rInnerRing = rMax * 0.575f
                val rMidText = (rOuterRing + rInnerRing) * 0.5f
                val rDotsRing = rMax * 0.505f
                val maxTextBandWidth = (rOuterRing - rInnerRing) * 0.88f

                // Soft central emerald glow behind center name
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF154D3B).copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = rDotsRing * 1.15f
                    ),
                    radius = rDotsRing * 1.15f,
                    center = Offset(cx, cy)
                )

                // Outer & inner concentric hairline circles
                drawCircle(
                    color = dialGold.copy(alpha = 0.26f),
                    radius = rOuterRing,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = dialGold.copy(alpha = 0.24f),
                    radius = rInnerRing,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Inner 33-Dot Tasbih Progress Ring (resets every 33 names, fills clockwise)
                val litDotsCount = (currentIndex % 33) + 1
                val dotStepDeg = 360f / 33f
                for (dotIdx in 0 until 33) {
                    val deg = -90f + (dotIdx + 1) * dotStepDeg
                    val rad = Math.toRadians(deg.toDouble())
                    val dx = cx + (rDotsRing * kotlin.math.cos(rad)).toFloat()
                    val dy = cy + (rDotsRing * kotlin.math.sin(rad)).toFloat()
                    val isLit = dotIdx < litDotsCount
                    if (isLit) {
                        drawCircle(
                            color = dialGold.copy(alpha = 0.26f),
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

                // Draw rotating 99 Bengali spokes around the radial band
                val baseSpokeSize = (rMax * 0.044f).coerceIn(10f, 22f)
                val canvas = drawContext.canvas.nativeCanvas
                for (i in names.indices) {
                    val rawDeg = i * stepDeg + wheelRotationDeg
                    val normDeg = ((rawDeg % 360f) + 360f) % 360f
                    val distFromTop = kotlin.math.min(normDeg, 360f - normDeg)
                    // Skip slot behind 12-o'clock stationary highlight bracket so active text stays razor sharp
                    if (distFromTop < 1.6f && i == currentIndex) continue

                    val label = names[i].bangla
                    inactivePaint.textSize = baseSpokeSize
                    val measured = inactivePaint.measureText(label)
                    if (measured > maxTextBandWidth && measured > 0f) {
                        inactivePaint.textSize = (baseSpokeSize * (maxTextBandWidth / measured)).coerceAtLeast(8.5f)
                    }
                    val fm = inactivePaint.fontMetrics
                    val baselineOffset = -(fm.ascent + fm.descent) / 2f

                    canvas.save()
                    canvas.translate(cx, cy)
                    if (normDeg in 0f..180f) {
                        canvas.rotate(normDeg - 90f)
                        canvas.drawText(label, rMidText, baselineOffset, inactivePaint)
                    } else {
                        canvas.rotate(normDeg + 90f)
                        canvas.drawText(label, -rMidText, baselineOffset, inactivePaint)
                    }
                    canvas.restore()
                }

                // Stationary 12-o'clock Gold Highlight Bracket & Active Spoke Name
                val slotWidth = (rMax * 0.115f).coerceIn(18.dp.toPx(), 26.dp.toPx())
                val slotTop = cy - rOuterRing - 2.dp.toPx()
                val slotBottom = cy - rInnerRing + 2.dp.toPx()
                drawRoundRect(
                    color = Color(0xFF072219),
                    topLeft = Offset(cx - slotWidth / 2f, slotTop),
                    size = Size(slotWidth, slotBottom - slotTop),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawRoundRect(
                    color = dialGold,
                    topLeft = Offset(cx - slotWidth / 2f, slotTop),
                    size = Size(slotWidth, slotBottom - slotTop),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(width = 1.25.dp.toPx())
                )

                // Active vertical name centered inside the 12-o'clock bracket
                val activeBaseSize = (baseSpokeSize * 1.15f)
                activeSlotPaint.textSize = activeBaseSize
                val activeMeasured = activeSlotPaint.measureText(currentName.bangla)
                if (activeMeasured > maxTextBandWidth && activeMeasured > 0f) {
                    activeSlotPaint.textSize = (activeBaseSize * (maxTextBandWidth / activeMeasured)).coerceAtLeast(9.5f)
                }
                val activeFm = activeSlotPaint.fontMetrics
                val activeBaselineOffset = -(activeFm.ascent + activeFm.descent) / 2f
                canvas.save()
                canvas.translate(cx, cy)
                canvas.rotate(90f)
                canvas.drawText(currentName.bangla, -rMidText, activeBaselineOffset, activeSlotPaint)
                canvas.restore()

                // Stationary Top Gold Downward Triangle Pointer (▼)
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

            // Center Gold Name Display (Strictly single-line auto-fit inside the 33-dot ring)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val maxWidthPx = with(LocalDensity.current) { maxWidth.toPx() }.coerceAtLeast(1f)
                val textMeasurer = rememberTextMeasurer()
                AnimatedContent(
                    targetState = currentName,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.94f, animationSpec = tween(240)))
                            .togetherWith(fadeOut(tween(160)))
                    },
                    label = "center_allah_name"
                ) { target ->
                    val fittedFontSizeSp = remember(target.id, maxWidthPx) {
                        var candidate = 21f
                        while (candidate > 9f) {
                            val result = textMeasurer.measure(
                                text = AnnotatedString(target.bangla),
                                style = TextStyle(
                                    fontSize = candidate.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                            if (!result.didOverflowWidth && result.size.width <= maxWidthPx) {
                                break
                            }
                            candidate -= 0.5f
                        }
                        candidate.sp
                    }
                    Text(
                        text = target.bangla,
                        fontSize = fittedFontSizeSp,
                        lineHeight = (fittedFontSizeSp.value * 1.15f).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = dialGold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.testTag("names_center_bangla")
                    )
                }
            }
        }

        // Bottom "অর্থ" Meaning Footer (Exact match to video layout)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "অর্থ",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = mutedSage
            )
            AnimatedContent(
                targetState = currentName,
                transitionSpec = {
                    fadeIn(tween(280)).togetherWith(fadeOut(tween(180)))
                },
                label = "bottom_allah_meaning"
            ) { target ->
                Text(
                    text = target.meaningBn,
                    fontSize = 23.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("names_bottom_meaning")
                )
            }
            Text(
                text = "${currentName.arabic} • ${currentName.english}",
                fontSize = 11.sp,
                color = mutedSage.copy(alpha = 0.78f),
                textAlign = TextAlign.Center
            )
        }

        // Compact Interactive Controls Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            IconButton(
                onClick = {
                    val nextEnabled = !isSoundEnabled
                    isSoundEnabled = nextEnabled
                    if (nextEnabled) {
                        speakNonce++
                    } else {
                        audioPlayer.stop()
                    }
                },
                modifier = Modifier
                    .size(38.dp)
                    .testTag("names_sound_toggle_btn")
            ) {
                Icon(
                    imageVector = if (isSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = if (isSoundEnabled) "শব্দ বন্ধ করুন" else "শব্দ চালু করুন",
                    tint = if (isSoundEnabled) dialGold else mutedSage
                )
            }

            OutlinedButton(
                onClick = { stepTo(currentIndex - 1) },
                border = BorderStroke(1.dp, dialGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(99.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("names_prev_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "পূর্ববর্তী",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Button(
                onClick = {
                    val nextPlay = !isAutoPlaying
                    isAutoPlaying = nextPlay
                    if (nextPlay && isSoundEnabled) {
                        speakNonce++
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = dialGold,
                    contentColor = dialBgOuter
                ),
                shape = RoundedCornerShape(99.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier.testTag("names_play_pause_btn")
            ) {
                Icon(
                    imageVector = if (isAutoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isAutoPlaying) "বিরতি" else "অটো প্লে",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = { stepTo(currentIndex + 1) },
                border = BorderStroke(1.dp, dialGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(99.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("names_next_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "পরবর্তী",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = {
                    isAutoPlaying = false
                    stepTo(0)
                    if (isSoundEnabled) speakNonce++
                },
                modifier = Modifier
                    .size(38.dp)
                    .testTag("names_reset_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "রিসেট",
                    tint = mutedSage
                )
            }
        }
    }
}

/**
 * Categorized List View with Study Cards
 */
@Composable
private fun NamesListView(
    names: List<NameOfAllah>,
    audioPlayer: NamesAudioPlayerState
) {
    var selectedCategory by remember { mutableStateOf("all") }

    val categories = listOf(
        "all" to "সকল নাম (৯৯)",
        "rahmat" to "রহমত ও দয়া",
        "power" to "ক্ষমতা ও কুদরত",
        "rizq" to "রিযিক ও বরকত",
        "forgive" to "ক্ষমা ও মার্জনা",
        "shifa" to "শিফা ও শান্তি"
    )

    val filteredNames = if (selectedCategory == "all") {
        names
    } else {
        names.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Category Pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { (key, label) ->
                val isSelected = selectedCategory == key
                Surface(
                    color = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.clickable { selectedCategory = key }
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Grid of Name Cards
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredNames) { name ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.clickable { audioPlayer.speak(name) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = PrimaryGreen.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "নং ${BengaliFormat.number(name.id)}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "উচ্চারণ শুনুন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(name.arabic),
                            style = com.iqra.deenlipi.ui.theme.arabicTextStyle(
                                fontSize = 24.sp,
                                styleId = com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle.INDOPAK.id,
                                lineHeightMultiplier = 1.9f
                            ),
                            color = SoftGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = name.bangla,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = name.meaningBn,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
