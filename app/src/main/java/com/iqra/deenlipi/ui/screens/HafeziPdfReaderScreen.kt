package com.iqra.deenlipi.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.HafeziPageMapping
import com.iqra.deenlipi.services.HafeziPageTurnSound
import com.iqra.deenlipi.services.HafeziPdfRendererService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.SurahMeta
import com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle
import com.iqra.deenlipi.ui.theme.arabicTextStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private data class HafeziAyahHighlightState(
    val surahNumber: Int,
    val surahNameBn: String,
    val ayahNumber: Int,
    val pdfPage: Int,
    val approxVerticalFraction: Float
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HafeziPdfReaderScreen(
    initialPage: Int? = null,
    arabicFontStyleId: String = QuranArabicScriptStyle.INDOPAK.id,
    onBack: () -> Unit,
    onSwitchToDigitalReader: (surahNumber: Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val isDark = isSystemInDarkTheme()

    val surahsMeta = remember { QuranService.getSurahsMeta(context) }

    // Keyed on initialPage so jumping to a new Surah/page never retains stale page state
    var currentPage by rememberSaveable(initialPage) {
        mutableIntStateOf(
            (initialPage ?: HafeziPdfRendererService.getLastReadPage(context))
                .coerceIn(1, HafeziPageMapping.TOTAL_PDF_PAGES)
        )
    }

    LaunchedEffect(initialPage) {
        if (initialPage != null) {
            currentPage = initialPage.coerceIn(1, HafeziPageMapping.TOTAL_PDF_PAGES)
        }
    }

    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var adjacentBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var renderError by remember { mutableStateOf<String?>(null) }
    var reloadTrigger by remember { mutableIntStateOf(0) }

    var showJumpDialog by remember { mutableStateOf(false) }
    var activeAyahHighlight by remember { mutableStateOf<HafeziAyahHighlightState?>(null) }
    var showWuduNotice by remember { mutableStateOf(true) }
    var isBookmarked by remember { mutableStateOf(HafeziPdfRendererService.isBookmarked(context, currentPage)) }
    var pageSoundEnabled by remember { mutableStateOf(HafeziPageTurnSound.isSoundEnabled(context)) }
    var showControls by rememberSaveable { mutableStateOf(true) }

    // Auto-clear temporary Surah+Ayah jump highlight after ~2.2 seconds
    LaunchedEffect(activeAyahHighlight) {
        if (activeAyahHighlight != null) {
            delay(2200L)
            activeAyahHighlight = null
        }
    }

    // Gently auto-hide the Wudu Adab notice after 4.5 seconds (or tap to dismiss immediately)
    LaunchedEffect(Unit) {
        delay(4500L)
        showWuduNotice = false
    }

    // Zoom and pan state
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    // Authentic Arabic RTL Conical Corner Page-Curl State (+1 = next page left-to-right, -1 = prev page right-to-left)
    val curlProgress = remember { Animatable(0f) }
    var curlDirection by remember { mutableIntStateOf(0) }
    var isAnimatingTurn by remember { mutableStateOf(false) }
    var curlAnimJob by remember { mutableStateOf<Job?>(null) }

    // Managed prefetch job to prevent redundant background work on fast flipping
    var prefetchJob by remember { mutableStateOf<Job?>(null) }

    fun triggerAnimatedPageTurn(delta: Int) {
        val target = (currentPage + delta).coerceIn(1, HafeziPageMapping.TOTAL_PDF_PAGES)
        if (target == currentPage || isAnimatingTurn) return
        if (pageSoundEnabled) {
            HafeziPageTurnSound.playSoftPageTurn(context)
        }
        // If bitmap is unavailable (e.g. headless test or zoomed), commit immediately
        if (renderedBitmap == null || scale > 1.05f) {
            currentPage = target
            return
        }
        val direction = if (target > currentPage) 1 else -1
        curlAnimJob?.cancel()
        curlAnimJob = scope.launch {
            isAnimatingTurn = true
            curlDirection = direction
            adjacentBitmap = HafeziPdfRendererService.getCachedPageBitmap(target)
            if (adjacentBitmap == null) {
                val targetW = context.resources.displayMetrics.widthPixels
                val targetH = context.resources.displayMetrics.heightPixels
                adjacentBitmap = HafeziPdfRendererService.renderPage(context, target, targetW, targetH)
            }
            curlProgress.snapTo(0f)
            curlProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
            val preRendered = adjacentBitmap
            if (preRendered != null) {
                renderedBitmap = preRendered
            }
            currentPage = target
            curlProgress.snapTo(0f)
            curlDirection = 0
            adjacentBitmap = null
            isAnimatingTurn = false
        }
    }

    // Page metadata for header and display
    val pageMeta = remember(currentPage, surahsMeta) {
        HafeziPageMapping.getPageMetadata(currentPage, surahsMeta)
    }

    // Save last-read page and update bookmark state on page change
    LaunchedEffect(currentPage) {
        HafeziPdfRendererService.setLastReadPage(context, currentPage)
        isBookmarked = HafeziPdfRendererService.isBookmarked(context, currentPage)
        // Reset zoom on page flip
        scale = 1f
        offset = Offset.Zero
    }

    // Load PDF page bitmap with background prefetch and cancellation watchdog
    LaunchedEffect(currentPage, reloadTrigger) {
        prefetchJob?.cancel()
        isLoading = true
        renderError = null
        try {
            // Target dimensions for sharp, memory-safe rendering
            val targetW = context.resources.displayMetrics.widthPixels
            val targetH = context.resources.displayMetrics.heightPixels

            val bmp = kotlinx.coroutines.withTimeoutOrNull(15000L) {
                HafeziPdfRendererService.renderPage(context, currentPage, targetW, targetH)
            }
            if (bmp != null) {
                renderedBitmap = bmp
                // Prefetch adjacent pages in background without blocking current page display
                prefetchJob = scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    HafeziPdfRendererService.prefetchAdjacent(context, currentPage, targetW, targetH)
                }
            } else {
                renderError = "পৃষ্ঠাটি লোড হতে দেরি হচ্ছে বা রেন্ডার করা যায়নি।"
            }
        } catch (e: Throwable) {
            renderError = "রেন্ডারিং ত্রুটি: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    // Clean up prefetch & curl animation on exit
    DisposableEffect(Unit) {
        onDispose {
            prefetchJob?.cancel()
            curlAnimJob?.cancel()
        }
    }

    // Crisp full-page white paper canvas in light mode to match cleaned white Mushaf margins
    val mushafBgColor = if (isDark) Color(0xFF131518) else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mushafBgColor)
            .testTag("hafezi_pdf_reader_screen")
    ) {
        // --- 1. Main Mushaf Page Canvas Layer (Full Responsive Area with Realistic Interactive Page-Curl) ---
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(scale, currentPage) {
                    if (scale > 1.05f) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 3.5f)
                            if (scale > 1f) {
                                val maxPanX = (size.width * (scale - 1f)) / 2f
                                val maxPanY = (size.height * (scale - 1f)) / 2f
                                offset = Offset(
                                    x = (offset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                    y = (offset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                                )
                            } else {
                                offset = Offset.Zero
                            }
                        }
                    } else {
                        var dragAccumX = 0f
                        detectHorizontalDragGestures(
                            onDragStart = {
                                if (!isAnimatingTurn) {
                                    dragAccumX = 0f
                                    curlDirection = 0
                                    adjacentBitmap = null
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                if (isAnimatingTurn) return@detectHorizontalDragGestures
                                change.consume()
                                dragAccumX += dragAmount
                                val widthPx = size.width.toFloat().coerceAtLeast(1f)
                                // Authentic Arabic RTL Mushaf flip:
                                // Drag LEFT -> RIGHT (+dragX) peels bottom-left corner to turn to NEXT page (+1)
                                // Drag RIGHT -> LEFT (-dragX) unrolls PREVIOUS page (-1) back from the right spine
                                val desiredDir = when {
                                    dragAccumX > 6f && currentPage < HafeziPageMapping.TOTAL_PDF_PAGES -> 1
                                    dragAccumX < -6f && currentPage > 1 -> -1
                                    else -> 0
                                }
                                if (desiredDir != 0) {
                                    if (curlDirection != desiredDir) {
                                        curlDirection = desiredDir
                                        val targetPg = (currentPage + desiredDir).coerceIn(1, HafeziPageMapping.TOTAL_PDF_PAGES)
                                        adjacentBitmap = HafeziPdfRendererService.getCachedPageBitmap(targetPg)
                                        if (adjacentBitmap == null) {
                                            scope.launch {
                                                val targetW = context.resources.displayMetrics.widthPixels
                                                val targetH = context.resources.displayMetrics.heightPixels
                                                val bmp = HafeziPdfRendererService.renderPage(context, targetPg, targetW, targetH)
                                                if (curlDirection == desiredDir) {
                                                    adjacentBitmap = bmp
                                                }
                                            }
                                        }
                                    }
                                    val fraction = (kotlin.math.abs(dragAccumX) / (widthPx * 0.82f)).coerceIn(0f, 1f)
                                    scope.launch { curlProgress.snapTo(fraction) }
                                } else {
                                    scope.launch { curlProgress.snapTo(0f) }
                                }
                            },
                            onDragEnd = {
                                if (isAnimatingTurn) return@detectHorizontalDragGestures
                                val activeDir = curlDirection
                                val currentFraction = curlProgress.value
                                val shouldCommit = activeDir != 0 && currentFraction >= 0.20f
                                curlAnimJob?.cancel()
                                curlAnimJob = scope.launch {
                                    isAnimatingTurn = true
                                    if (shouldCommit) {
                                        if (pageSoundEnabled) {
                                            HafeziPageTurnSound.playSoftPageTurn(context)
                                        }
                                        val targetPg = (currentPage + activeDir).coerceIn(1, HafeziPageMapping.TOTAL_PDF_PAGES)
                                        curlProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                                        )
                                        val preRendered = adjacentBitmap
                                        if (preRendered != null) {
                                            renderedBitmap = preRendered
                                        }
                                        currentPage = targetPg
                                    } else {
                                        curlProgress.animateTo(
                                            targetValue = 0f,
                                            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                                        )
                                    }
                                    curlProgress.snapTo(0f)
                                    curlDirection = 0
                                    adjacentBitmap = null
                                    isAnimatingTurn = false
                                }
                            },
                            onDragCancel = {
                                if (isAnimatingTurn) return@detectHorizontalDragGestures
                                scope.launch {
                                    curlProgress.animateTo(0f, tween(160))
                                    curlDirection = 0
                                    adjacentBitmap = null
                                }
                            }
                        )
                    }
                }
                .pointerInput(scale) {
                    detectTapGestures(
                        onTap = {
                            showControls = !showControls
                        },
                        onDoubleTap = {
                            if (scale > 1.05f) {
                                scale = 1f
                                offset = Offset.Zero
                            } else {
                                scale = 2.2f
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading && renderedBitmap == null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "পৃষ্ঠা ${BengaliFormat.number(currentPage)} লোড হচ্ছে...",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "১৫-লাইনের হাফেজী কুরআন মুসহাফ প্রস্তুত হচ্ছে...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                renderError != null && renderedBitmap == null -> {
                    Card(
                        modifier = Modifier
                            .padding(24.dp)
                            .testTag("hafezi_pdf_error_card"),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "পৃষ্ঠাটি লোড করা যায়নি",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = renderError ?: "অজানা ত্রুটি ঘটেছে।",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { reloadTrigger++ },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("পুনরায় চেষ্টা করুন")
                            }
                        }
                    }
                }
                renderedBitmap != null -> {
                    val activeCurl = curlProgress.value
                    val isCurling = curlDirection != 0 && activeCurl > 0.002f && scale <= 1.05f

                    if (isCurling) {
                        // Authentic RTL Arabic Book Conical Corner Page-Curl (matching real physical Mushaf):
                        // Forward (+1): p sweeps 0 -> 1 peeling CURRENT page from BOTTOM-LEFT corner across to RIGHT spine,
                        //               revealing NEXT page underneath on the left.
                        // Backward (-1): p sweeps 1 -> 0 unrolling PREVIOUS page back from RIGHT spine across to LEFT.
                        val p = if (curlDirection > 0) activeCurl else (1f - activeCurl)
                        val underBmp = if (curlDirection > 0) adjacentBitmap else renderedBitmap
                        val overBmp = if (curlDirection > 0) renderedBitmap else adjacentBitmap

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("hafezi_pdf_curl_layer")
                        ) {
                            // Layer 1: Underlying revealed leaf (shown on the LEFT side of the moving diagonal fold)
                            if (underBmp != null) {
                                Image(
                                    bitmap = underBmp.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(if (isDark) Color(0xFF1A1E22) else Color(0xFFFAF8F2))
                                )
                            }

                            // Layer 2: Top leaf clipped cleanly along the realistic tilted corner-fold crease (RIGHT side)
                            if (overBmp != null) {
                                Image(
                                    bitmap = overBmp.asImageBitmap(),
                                    contentDescription = "হাফেজী কুরআন পৃষ্ঠা ${pageMeta.pdfPageNumber}",
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .drawWithContent {
                                            val w = size.width
                                            val h = size.height
                                            // Corner starts peeling diagonally from bottom-left (p=0..0.35),
                                            // then straightens into a graceful tilted leaf sweep across to right spine
                                            val bottomFoldX = (w * (p * 1.12f)).coerceIn(0f, w)
                                            val tiltAmount = w * (0.28f * (1f - p * 0.78f)) * sin(p * PI).toFloat().coerceAtLeast(0.14f)
                                            val topFoldX = (bottomFoldX - tiltAmount).coerceIn(0f, w)
                                            val rightLeafPath = Path().apply {
                                                moveTo(topFoldX, 0f)
                                                lineTo(w, 0f)
                                                lineTo(w, h)
                                                lineTo(bottomFoldX, h)
                                                close()
                                            }
                                            clipPath(rightLeafPath) {
                                                this@drawWithContent.drawContent()
                                            }
                                        }
                                        .testTag("hafezi_pdf_page_image")
                                )
                            }

                            // Layer 3: Real-Physics Conical Paper Backsheet Flap + Cast Shadows on Both Sides of Crease
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val bottomFoldX = (w * (p * 1.12f)).coerceIn(0f, w)
                                val archFactor = sin(p * PI).toFloat().coerceIn(0f, 1f)
                                val tiltAmount = w * (0.28f * (1f - p * 0.78f)) * archFactor.coerceAtLeast(0.14f)
                                val topFoldX = (bottomFoldX - tiltAmount).coerceIn(0f, w)

                                // Curled back-of-paper flap sweeps to the right of the fold crease
                                val baseFlapWidth = (w * (0.14f + 0.24f * archFactor)).coerceIn(14f, w * 0.42f)
                                val bottomFlapRight = (bottomFoldX + baseFlapWidth).coerceAtMost(w + 24f)
                                val topFlapRight = (topFoldX + baseFlapWidth * (0.68f + 0.32f * p)).coerceAtMost(w + 24f)
                                val leftShadowWidth = (w * 0.10f * archFactor).coerceIn(8f, w * 0.14f)
                                val rightShadowWidth = (w * 0.09f * archFactor).coerceIn(8f, w * 0.12f)

                                // 1) Soft cast shadow onto the revealed underlying leaf (LEFT of fold crease)
                                val leftShadowPath = Path().apply {
                                    moveTo((topFoldX - leftShadowWidth).coerceAtLeast(0f), 0f)
                                    lineTo(topFoldX, 0f)
                                    lineTo(bottomFoldX, h)
                                    lineTo((bottomFoldX - leftShadowWidth).coerceAtLeast(0f), h)
                                    close()
                                }
                                drawPath(
                                    path = leftShadowPath,
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.24f * archFactor),
                                            Color.Black.copy(alpha = 0.38f * archFactor)
                                        ),
                                        startX = (minOf(topFoldX, bottomFoldX) - leftShadowWidth).coerceAtLeast(0f),
                                        endX = maxOf(topFoldX, bottomFoldX).coerceAtLeast(1f)
                                    )
                                )

                                // 2) Soft drop shadow cast underneath the curled flap onto the remaining page (RIGHT of flap)
                                val underFlapShadowPath = Path().apply {
                                    moveTo(topFlapRight, 0f)
                                    lineTo((topFlapRight + rightShadowWidth).coerceAtMost(w), 0f)
                                    lineTo((bottomFlapRight + rightShadowWidth).coerceAtMost(w), h)
                                    lineTo(bottomFlapRight, h)
                                    close()
                                }
                                drawPath(
                                    path = underFlapShadowPath,
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.30f * archFactor),
                                            Color.Black.copy(alpha = 0.10f * archFactor),
                                            Color.Transparent
                                        ),
                                        startX = minOf(topFlapRight, bottomFlapRight),
                                        endX = (maxOf(topFlapRight, bottomFlapRight) + rightShadowWidth).coerceAtMost(w)
                                    )
                                )

                                // 3) Curled white/parchment back-of-leaf polygon with cylindrical 3D paper shading
                                val curledFlapPath = Path().apply {
                                    moveTo(topFoldX, 0f)
                                    lineTo(topFlapRight, 0f)
                                    quadraticTo(
                                        x1 = (topFlapRight + bottomFlapRight) * 0.5f + (12f * archFactor),
                                        y1 = h * 0.5f,
                                        x2 = bottomFlapRight,
                                        y2 = h
                                    )
                                    lineTo(bottomFoldX, h)
                                    close()
                                }
                                val paperBackColors = if (isDark) {
                                    listOf(
                                        Color(0xFF1A1E24),
                                        Color(0xFF2D333C),
                                        Color(0xFF39414C),
                                        Color(0xFF232830)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFDAD5C8),
                                        Color(0xFFFDFCFA),
                                        Color(0xFFFFFFFF),
                                        Color(0xFFE9E4D8)
                                    )
                                }
                                drawPath(
                                    path = curledFlapPath,
                                    brush = Brush.horizontalGradient(
                                        colors = paperBackColors,
                                        startX = minOf(topFoldX, bottomFoldX),
                                        endX = maxOf(topFlapRight, bottomFlapRight).coerceAtLeast(minOf(topFoldX, bottomFoldX) + 1f)
                                    )
                                )

                                // Crisp paper fold highlight line along the curl spine
                                drawLine(
                                    color = if (isDark) Color.Black.copy(alpha = 0.65f) else Color(0xFFBDB6A6).copy(alpha = 0.8f),
                                    start = Offset(topFoldX, 0f),
                                    end = Offset(bottomFoldX, h),
                                    strokeWidth = 2.2f
                                )
                            }
                        }
                    } else {
                        Image(
                            bitmap = renderedBitmap!!.asImageBitmap(),
                            contentDescription = "হাফেজী কুরআন পৃষ্ঠা ${pageMeta.pdfPageNumber}",
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.High,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offset.x,
                                    translationY = offset.y
                                )
                                .testTag("hafezi_pdf_page_image")
                        )
                    }

                    // Subtle loading overlay while switching pages rapidly
                    if (isLoading && !isCurling) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 72.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "পৃষ্ঠা লোড হচ্ছে...",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 1.4 Dignified Wudu Adab Notice Banner (auto-dismisses or tap to close) ---
        AnimatedVisibility(
            visible = showWuduNotice,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = if (showControls) 66.dp else 14.dp, start = 14.dp, end = 14.dp)
        ) {
            Surface(
                onClick = { showWuduNotice = false },
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF063326).copy(alpha = 0.95f),
                border = BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.7f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hafezi_wudu_adab_notice")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "অজু ছাড়া কুরআন স্পর্শ করা যাবে না",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFEF3C7)
                        )
                        Text(
                            text = "পবিত্র অবস্থায় আরবি কুরআন তিলাওয়াত ও স্পর্শ করুন (لَا يَمَسُّهُ إِلَّا الْمُطَهَّرُونَ)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "বন্ধ করুন",
                        tint = Color(0xFFFEF3C7),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // --- 1.5 Temporary Surah + Ayah Jump Highlight Overlay (~2.2s pulse) ---
        val highlight = activeAyahHighlight
        AnimatedVisibility(
            visible = highlight != null && highlight.pdfPage == currentPage,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(550)),
            modifier = Modifier.fillMaxSize()
        ) {
            if (highlight != null) {
                val topWeight = highlight.approxVerticalFraction.coerceIn(0.10f, 0.80f)
                val bottomWeight = (1f - topWeight - 0.10f).coerceAtLeast(0.08f)
                Column(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.weight(topWeight))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .background(
                                color = Color(0xFFF59E0B).copy(alpha = 0.24f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = Color(0xFF0F3D2E).copy(alpha = 0.94f),
                            shape = RoundedCornerShape(99.dp),
                            border = BorderStroke(1.2.dp, Color(0xFFFBBF24)),
                            shadowElevation = 6.dp,
                            modifier = Modifier.testTag("hafezi_ayah_highlight_banner")
                        ) {
                            Text(
                                text = "✓ সূরা ${highlight.surahNameBn} · আয়াত ${BengaliFormat.number(highlight.ayahNumber)} (পৃষ্ঠা ${BengaliFormat.number(highlight.pdfPage)})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFEF3C7),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(bottomWeight))
                }
            }
        }

        // --- 2. Floating Discreet Page Indicator Watermark (when controls are hidden) ---
        AnimatedVisibility(
            visible = !showControls && renderedBitmap != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Surface(
                onClick = { showControls = true },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = "পৃষ্ঠা ${BengaliFormat.number(currentPage)} / ${BengaliFormat.number(HafeziPageMapping.TOTAL_PDF_PAGES)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        // --- 3. Top Overlay Controls ---
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("hafezi_pdf_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান"
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = pageMeta.displayTitleBn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = pageMeta.displaySubtitleBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Mode switch to Digital Text Reader
                    OutlinedButton(
                        onClick = {
                            val targetSurah = pageMeta.primarySurahNumber ?: 1
                            onSwitchToDigitalReader(targetSurah)
                        },
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("switch_to_digital_reader_btn"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TextFields,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ডিজিটাল টেক্সট",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Soft paper page-turn sound toggle
                    IconButton(
                        onClick = {
                            val next = !pageSoundEnabled
                            pageSoundEnabled = next
                            HafeziPageTurnSound.setSoundEnabled(context, next)
                            if (next) HafeziPageTurnSound.playSoftPageTurn(context)
                        },
                        modifier = Modifier.testTag("hafezi_pdf_sound_btn")
                    ) {
                        Icon(
                            imageVector = if (pageSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = if (pageSoundEnabled) "পৃষ্ঠা উল্টানোর সাউন্ড চালু" else "সাউন্ড বন্ধ",
                            tint = if (pageSoundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Bookmark toggle
                    IconButton(
                        onClick = {
                            val newState = HafeziPdfRendererService.toggleBookmark(context, currentPage)
                            isBookmarked = newState
                        },
                        modifier = Modifier.testTag("hafezi_pdf_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isBookmarked) "বুকমার্ক সরানো" else "বুকমার্ক করুন",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Full-screen / Distraction-free toggle button
                    IconButton(
                        onClick = { showControls = false },
                        modifier = Modifier.testTag("hafezi_pdf_fullscreen_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AspectRatio,
                            contentDescription = "ফুলস্ক্রিন মোড"
                        )
                    }

                    // Page jump dialog
                    IconButton(
                        onClick = { showJumpDialog = true },
                        modifier = Modifier.testTag("hafezi_pdf_jump_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FindInPage,
                            contentDescription = "পৃষ্ঠা খুঁজুন"
                        )
                    }
                }
            }
        }

        // --- 4. Floating Zoom Controls ---
        if (showControls || scale > 1.05f) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = if (showControls) 124.dp else 24.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                tonalElevation = 6.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            scale = (scale - 0.25f).coerceAtLeast(1.0f)
                            if (scale <= 1.0f) offset = Offset.Zero
                        },
                        enabled = scale > 1.0f,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.ZoomOut, contentDescription = "জুম কমান", modifier = Modifier.size(20.dp))
                    }
                    IconButton(
                        onClick = {
                            scale = 1.0f
                            offset = Offset.Zero
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "ফিট টু উইডথ / রিসেট", modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = {
                            scale = (scale + 0.25f).coerceAtMost(3.5f)
                        },
                        enabled = scale < 3.5f,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "জুম বাড়ান", modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Zoom percentage pill when zoomed in
        if (scale > 1.05f) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = if (showControls) 64.dp else 16.dp, end = 16.dp),
                color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.8f),
                shape = CircleShape
            ) {
                Text(
                    text = "${(scale * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // --- 5. Bottom Overlay Navigation Controls ---
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    // Page slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "১",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = currentPage.toFloat(),
                            onValueChange = { newVal ->
                                currentPage = newVal.toInt().coerceIn(1, HafeziPageMapping.TOTAL_PDF_PAGES)
                            },
                            valueRange = 1f..HafeziPageMapping.TOTAL_PDF_PAGES.toFloat(),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                .testTag("hafezi_pdf_page_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = BengaliFormat.number(HafeziPageMapping.TOTAL_PDF_PAGES),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Stepper Bar: << (-10), < (পূর্ববর্তী + Page Curl), [পৃষ্ঠা X / ৬১১], > (পরবর্তী + Page Curl), >> (+10)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { triggerAnimatedPageTurn(-10) },
                                enabled = currentPage > 1 && !isAnimatingTurn,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("hafezi_pdf_prev10_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FastRewind,
                                    contentDescription = "১০ পৃষ্ঠা আগে",
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Previous page button (animated page-curl)
                            OutlinedButton(
                                onClick = { triggerAnimatedPageTurn(-1) },
                                enabled = currentPage > 1 && !isAnimatingTurn,
                                modifier = Modifier.testTag("hafezi_pdf_prev_btn"),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("পূর্ববর্তী", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        // Clickable page pill
                        Surface(
                            onClick = { showJumpDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("hafezi_pdf_page_pill")
                        ) {
                            Text(
                                text = "পৃষ্ঠা ${BengaliFormat.number(currentPage)} / ${BengaliFormat.number(HafeziPageMapping.TOTAL_PDF_PAGES)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Next page button (animated page-curl)
                            Button(
                                onClick = { triggerAnimatedPageTurn(1) },
                                enabled = currentPage < HafeziPageMapping.TOTAL_PDF_PAGES && !isAnimatingTurn,
                                modifier = Modifier.testTag("hafezi_pdf_next_btn"),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("পরবর্তী", style = MaterialTheme.typography.labelSmall)
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            IconButton(
                                onClick = { triggerAnimatedPageTurn(10) },
                                enabled = currentPage < HafeziPageMapping.TOTAL_PDF_PAGES && !isAnimatingTurn,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("hafezi_pdf_next10_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FastForward,
                                    contentDescription = "১০ পৃষ্ঠা পরে",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Jump Dialog ---
    if (showJumpDialog) {
        HafeziJumpDialog(
            currentPage = currentPage,
            surahsMeta = surahsMeta,
            bookmarkedPages = HafeziPdfRendererService.getBookmarkedPages(context),
            arabicFontStyleId = arabicFontStyleId,
            onDismiss = { showJumpDialog = false },
            onSelectPage = { selectedPage ->
                currentPage = selectedPage
                activeAyahHighlight = null
                showJumpDialog = false
            },
            onSelectSurahAyah = { selectedPage, surah, ayahNum, approxVerticalFraction ->
                currentPage = selectedPage
                activeAyahHighlight = HafeziAyahHighlightState(
                    surahNumber = surah.number,
                    surahNameBn = surah.nameBn,
                    ayahNumber = ayahNum,
                    pdfPage = selectedPage,
                    approxVerticalFraction = approxVerticalFraction
                )
                showJumpDialog = false
            }
        )
    }
}

/**
 * Dialog for jumping directly to any Surah (+ optional Ayah number with 2s visual highlight),
 * Page number, Juz (পারা), or Bookmark.
 */
@Composable
fun HafeziJumpDialog(
    currentPage: Int,
    surahsMeta: List<SurahMeta>,
    bookmarkedPages: Set<Int>,
    arabicFontStyleId: String = QuranArabicScriptStyle.INDOPAK.id,
    onDismiss: () -> Unit,
    onSelectPage: (Int) -> Unit,
    onSelectSurahAyah: ((pdfPage: Int, surah: SurahMeta, ayahNumber: Int, approxVerticalFraction: Float) -> Unit)? = null
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Surah (+ Ayah + Quick Page), 1=Page, 2=Juz, 3=Bookmarks
    val tabTitles = listOf("সূরা (১১৪)", "পৃষ্ঠা", "পারা (৩০)", "বুকমার্ক (${BengaliFormat.number(bookmarkedPages.size)})")

    var inputPageText by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var quickPageQuery by remember { mutableStateOf("") }
    var ayahNumberInput by remember { mutableStateOf("0") }
    var selectedSurahForAyah by remember { mutableStateOf<SurahMeta?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxSize(0.85f)
                .testTag("hafezi_jump_dialog_surface"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "মুসহাফ সূচিপত্র ও পৃষ্ঠা খুঁজুন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                // Tab Selector
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 12.dp,
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    tabTitles.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            modifier = Modifier.testTag("jump_tab_$idx"),
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }

                // Tab Content
                when (selectedTab) {
                    0 -> {
                        // DEFAULT TAB 0: 114 Surahs Search FIRST + side-by-side Quick Page Number Jump
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("সূরা খুঁজুন...", style = MaterialTheme.typography.bodySmall) },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .testTag("jump_surah_search_input")
                                )

                                OutlinedTextField(
                                    value = quickPageQuery,
                                    onValueChange = { quickPageQuery = it.take(4) },
                                    placeholder = { Text("পৃষ্ঠা", style = MaterialTheme.typography.bodySmall) },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Go
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onGo = {
                                            val page = parseBengaliOrEnglishNumber(quickPageQuery)
                                            if (page != null && page in 1..HafeziPageMapping.TOTAL_PDF_PAGES) {
                                                onSelectPage(page)
                                            }
                                        }
                                    ),
                                    trailingIcon = {
                                        val parsedQuick = parseBengaliOrEnglishNumber(quickPageQuery)
                                        if (parsedQuick != null && parsedQuick in 1..HafeziPageMapping.TOTAL_PDF_PAGES) {
                                            IconButton(
                                                onClick = { onSelectPage(parsedQuick) },
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .testTag("jump_quick_page_go_btn")
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.ArrowForward,
                                                    contentDescription = "পৃষ্ঠায় যান",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.85f)
                                        .testTag("jump_quick_page_input")
                                )
                            }

                            // Clean Surah List — tapping any Surah opens a crisp Ayah Popup (default 0 = Surah start)
                            var ayahPopupSurah by remember { mutableStateOf<SurahMeta?>(null) }
                            var ayahPopupInput by remember { mutableStateOf("0") }
                            var ayahPopupError by remember { mutableStateOf<String?>(null) }

                            val filtered = remember(searchQuery, surahsMeta) {
                                if (searchQuery.isBlank()) surahsMeta else {
                                    val q = searchQuery.trim().lowercase()
                                    surahsMeta.filter {
                                        it.number.toString() == q ||
                                        BengaliFormat.number(it.number) == q ||
                                        it.nameBn.lowercase().contains(q) ||
                                        it.transliterationBn.lowercase().contains(q) ||
                                        it.nameAr.contains(q)
                                    }
                                }
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("jump_surah_list"),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filtered) { surah ->
                                    val startPage = HafeziPageMapping.getStartPageForSurah(surah.number)
                                    Card(
                                        onClick = {
                                            ayahPopupSurah = surah
                                            ayahPopupInput = "0"
                                            ayahPopupError = null
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("jump_surah_item_${surah.number}"),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.primaryContainer,
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = BengaliFormat.number(surah.number),
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "সূরা ${surah.nameBn}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${surah.revelationTypeBn} • ${BengaliFormat.number(surah.totalAyahs)} আয়াত • পৃষ্ঠা ${BengaliFormat.number(startPage)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = QuranService.formatArabicForHafeziDisplay(surah.nameAr, arabicFontStyleId),
                                                style = arabicTextStyle(fontSize = 20.sp, styleId = arabicFontStyleId),
                                                fontWeight = if (arabicFontStyleId == QuranArabicScriptStyle.UTHMANI.id) FontWeight.Normal else FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            ayahPopupSurah?.let { chosenSurah ->
                                fun submitSurahAyahPopup() {
                                    val trimmed = ayahPopupInput.trim()
                                    val parsed = if (trimmed.isBlank()) 0 else parseBengaliOrEnglishNumber(trimmed)
                                    if (parsed == null || parsed < 0) {
                                        ayahPopupError = "সঠিক আয়াত সংখ্যা লিখুন (০ থেকে ${BengaliFormat.number(chosenSurah.totalAyahs)})"
                                        return
                                    }
                                    if (parsed > chosenSurah.totalAyahs) {
                                        ayahPopupError = "সূরা ${chosenSurah.nameBn}-এ মোট ${BengaliFormat.number(chosenSurah.totalAyahs)}টি আয়াত আছে। এর বেশি দেওয়া যাবে না।"
                                        return
                                    }
                                    ayahPopupSurah = null
                                    if (parsed == 0) {
                                        onSelectPage(HafeziPageMapping.getStartPageForSurah(chosenSurah.number))
                                    } else {
                                        val loc = HafeziPageMapping.estimateLocationForSurahAyah(
                                            surahNumber = chosenSurah.number,
                                            ayahNumber = parsed,
                                            totalAyahs = chosenSurah.totalAyahs
                                        )
                                        if (onSelectSurahAyah != null) {
                                            onSelectSurahAyah(loc.pdfPage, chosenSurah, parsed, loc.approxVerticalFraction)
                                        } else {
                                            onSelectPage(loc.pdfPage)
                                        }
                                    }
                                }

                                androidx.compose.material3.AlertDialog(
                                    onDismissRequest = { ayahPopupSurah = null },
                                    modifier = Modifier.testTag("hafezi_surah_ayah_popup"),
                                    title = {
                                        Text(
                                            text = "সূরা ${chosenSurah.nameBn}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    text = {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "কত নম্বর আয়াতে যেতে চান? (০ দিলে সূরার শুরুতে যাবে · মোট ${BengaliFormat.number(chosenSurah.totalAyahs)} আয়াত)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            OutlinedTextField(
                                                value = ayahPopupInput,
                                                onValueChange = { raw ->
                                                    ayahPopupInput = raw.filter { it.isDigit() || it in '০'..'৯' }.take(4)
                                                    ayahPopupError = null
                                                },
                                                label = { Text("আয়াত নম্বর (০ = শুরু)") },
                                                isError = ayahPopupError != null,
                                                supportingText = ayahPopupError?.let { errMsg ->
                                                    { Text(errMsg, color = MaterialTheme.colorScheme.error) }
                                                },
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Number,
                                                    imeAction = ImeAction.Go
                                                ),
                                                keyboardActions = KeyboardActions(onGo = { submitSurahAyahPopup() }),
                                                singleLine = true,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("jump_ayah_input")
                                            )
                                        }
                                    },
                                    confirmButton = {
                                        Button(
                                            onClick = { submitSurahAyahPopup() },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.testTag("jump_surah_ayah_go_btn")
                                        ) {
                                            Text("চলুন / দেখুন", fontWeight = FontWeight.Bold)
                                        }
                                    },
                                    dismissButton = {
                                        androidx.compose.material3.TextButton(onClick = { ayahPopupSurah = null }) {
                                            Text("বাতিল")
                                        }
                                    }
                                )
                            }
                        }
                    }
                    1 -> {
                        // Direct Page Number Input — supports both PDF Page (1..614) & Printed Mushaf Page (2..611)
                        var useMushafPageMode by remember { mutableStateOf(false) }
                        val minPage = if (useMushafPageMode) HafeziPageMapping.FIRST_QURAN_PDF_PAGE else 1
                        val maxPage = if (useMushafPageMode) HafeziPageMapping.LAST_QURAN_PDF_PAGE else HafeziPageMapping.TOTAL_PDF_PAGES
                        val minPageBn = BengaliFormat.number(minPage)
                        val maxPageBn = BengaliFormat.number(maxPage)

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "নির্দিষ্ট পৃষ্ঠা নম্বরে যান",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            // Toggle between PDF Page (1..614) and Printed Mushaf Page (2..611)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        useMushafPageMode = false
                                        inputError = null
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (!useMushafPageMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.testTag("jump_mode_pdf_btn")
                                ) {
                                    Text(
                                        text = "PDF (১–${BengaliFormat.number(HafeziPageMapping.TOTAL_PDF_PAGES)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (!useMushafPageMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    onClick = {
                                        useMushafPageMode = true
                                        inputError = null
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (useMushafPageMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.testTag("jump_mode_mushaf_btn")
                                ) {
                                    Text(
                                        text = "মুসহাফ (${BengaliFormat.number(HafeziPageMapping.FIRST_QURAN_PDF_PAGE)}–${BengaliFormat.number(HafeziPageMapping.LAST_QURAN_PDF_PAGE)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (useMushafPageMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (useMushafPageMode) {
                                    "মুসহাফের মুদ্রিত $minPageBn–$maxPageBn পৃষ্ঠা (PDF নম্বরের সাথে সরাসরি মিল)"
                                } else {
                                    "১ থেকে $maxPageBn পর্যন্ত পৃষ্ঠা নম্বর লিখুন (২–৬১১ কুরআন)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            fun submitJump() {
                                val page = parseBengaliOrEnglishNumber(inputPageText)
                                if (page != null && page in 1..maxPage) {
                                    val resolvedPdfPage = if (useMushafPageMode) {
                                        HafeziPageMapping.mushafPageToPdfPage(page)
                                    } else {
                                        page
                                    }
                                    onSelectPage(resolvedPdfPage)
                                } else {
                                    inputError = "অনুগ্রহ করে $minPageBn থেকে $maxPageBn এর মধ্যে সঠিক নম্বর দিন।"
                                }
                            }

                            OutlinedTextField(
                                value = inputPageText,
                                onValueChange = {
                                    inputPageText = it
                                    inputError = null
                                },
                                label = { Text(if (useMushafPageMode) "মুসহাফ পৃষ্ঠা নম্বর" else "পৃষ্ঠা নম্বর") },
                                placeholder = { Text("যেমন: ৪৫ বা 45") },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Go
                                ),
                                keyboardActions = KeyboardActions(
                                    onGo = { submitJump() }
                                ),
                                isError = inputError != null,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("jump_page_input")
                            )

                            if (inputError != null) {
                                Text(
                                    text = inputError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Button(
                                onClick = { submitJump() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("jump_page_submit_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("পৃষ্ঠায় যান", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    2 -> {
                        // 30 Paras / Juz List
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("jump_juz_list"),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(HafeziPageMapping.JUZ_LIST) { juz ->
                                Card(
                                    onClick = { onSelectPage(juz.startPdfPage) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("jump_juz_item_${juz.juzNumber}"),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (currentPage in juz.startPdfPage..juz.endPdfPage)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "পারা ${BengaliFormat.number(juz.juzNumber)}: ${juz.nameBn}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "পৃষ্ঠা ${BengaliFormat.number(juz.startPdfPage)} - ${BengaliFormat.number(juz.endPdfPage)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = QuranService.formatArabicForHafeziDisplay(juz.nameAr, arabicFontStyleId),
                                            style = arabicTextStyle(fontSize = 20.sp, styleId = arabicFontStyleId),
                                            fontWeight = if (arabicFontStyleId == QuranArabicScriptStyle.UTHMANI.id) FontWeight.Normal else FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        // Bookmarked Pages
                        if (bookmarkedPages.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.BookmarkBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(56.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "এখনও কোনো হাফেজী পৃষ্ঠা বুকমার্ক করেননি।",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            val sortedBookmarks = remember(bookmarkedPages) { bookmarkedPages.sorted() }
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("jump_bookmark_list"),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(sortedBookmarks) { bPage ->
                                    val bMeta = HafeziPageMapping.getPageMetadata(bPage, surahsMeta)
                                    Card(
                                        onClick = { onSelectPage(bPage) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("jump_bookmark_item_$bPage"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = bMeta.displayTitleBn,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = bMeta.displaySubtitleBn,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(
                                                    text = "পৃষ্ঠা ${BengaliFormat.number(bPage)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseBengaliOrEnglishNumber(raw: String): Int? {
    val englishDigits = raw.trim().map { char ->
        when (char) {
            '০' -> '0'
            '১' -> '1'
            '২' -> '2'
            '৩' -> '3'
            '৪' -> '4'
            '৫' -> '5'
            '৬' -> '6'
            '৭' -> '7'
            '৮' -> '8'
            '৯' -> '9'
            else -> char
        }
    }.joinToString("")
    return englishDigits.toIntOrNull()
}
