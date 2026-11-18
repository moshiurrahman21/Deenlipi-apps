package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextFields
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.config.BengaliFormat
import com.example.services.HafeziPageMapping
import com.example.services.HafeziPdfRendererService
import com.example.services.QuranService
import com.example.services.SurahMeta
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HafeziPdfReaderScreen(
    initialPage: Int? = null,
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
    var isLoading by remember { mutableStateOf(true) }
    var renderError by remember { mutableStateOf<String?>(null) }
    var reloadTrigger by remember { mutableIntStateOf(0) }

    var showJumpDialog by remember { mutableStateOf(false) }
    var isBookmarked by remember { mutableStateOf(HafeziPdfRendererService.isBookmarked(context, currentPage)) }
    var showControls by rememberSaveable { mutableStateOf(true) }

    // Zoom and pan state
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    // Swipe tracking threshold
    var totalDragX by remember { mutableFloatStateOf(0f) }
    val swipeThresholdPx = with(density) { 48.dp.toPx() }

    // Managed prefetch job to prevent redundant background work on fast flipping
    var prefetchJob by remember { mutableStateOf<Job?>(null) }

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

    // Clean up prefetch on exit
    DisposableEffect(Unit) {
        onDispose {
            prefetchJob?.cancel()
        }
    }

    // Natural eye-comfort Islamic Mushaf background
    val mushafBgColor = if (isDark) Color(0xFF131518) else Color(0xFFFAF7EE)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mushafBgColor)
            .testTag("hafezi_pdf_reader_screen")
    ) {
        // --- 1. Main Mushaf Page Canvas Layer (Full Responsive Area) ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(scale) {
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
                        detectHorizontalDragGestures(
                            onDragStart = { totalDragX = 0f },
                            onDragEnd = {
                                if (totalDragX < -swipeThresholdPx) {
                                    // Swiped Right-to-Left: Next Page
                                    if (currentPage < HafeziPageMapping.TOTAL_PDF_PAGES) {
                                        currentPage++
                                    }
                                } else if (totalDragX > swipeThresholdPx) {
                                    // Swiped Left-to-Right: Previous Page
                                    if (currentPage > 1) {
                                        currentPage--
                                    }
                                }
                                totalDragX = 0f
                            },
                            onDragCancel = { totalDragX = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                totalDragX += dragAmount
                                change.consume()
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
                    Image(
                        bitmap = renderedBitmap!!.asImageBitmap(),
                        contentDescription = "হাফেজী কুরআন পৃষ্ঠা ${pageMeta.pdfPageNumber}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                            .testTag("hafezi_pdf_page_image")
                    )

                    // Subtle loading overlay while switching pages rapidly
                    if (isLoading) {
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

        // --- 2. Floating Discreet Page Indicator Watermark (when controls are hidden) ---
        AnimatedVisibility(
            visible = !showControls && renderedBitmap != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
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

                    // Prev, Page indicator, Next
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Previous page button
                        OutlinedButton(
                            onClick = {
                                if (currentPage > 1) currentPage--
                            },
                            enabled = currentPage > 1,
                            modifier = Modifier.testTag("hafezi_pdf_prev_btn"),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("পূর্ববর্তী", style = MaterialTheme.typography.labelMedium)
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
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        // Next page button
                        Button(
                            onClick = {
                                if (currentPage < HafeziPageMapping.TOTAL_PDF_PAGES) currentPage++
                            },
                            enabled = currentPage < HafeziPageMapping.TOTAL_PDF_PAGES,
                            modifier = Modifier.testTag("hafezi_pdf_next_btn"),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("পরবর্তী", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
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
            onDismiss = { showJumpDialog = false },
            onSelectPage = { selectedPage ->
                currentPage = selectedPage
                showJumpDialog = false
            }
        )
    }
}

/**
 * Dialog for jumping directly to any Page number, Juz (পারা), Surah, or Bookmark.
 */
@Composable
fun HafeziJumpDialog(
    currentPage: Int,
    surahsMeta: List<SurahMeta>,
    bookmarkedPages: Set<Int>,
    onDismiss: () -> Unit,
    onSelectPage: (Int) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Page, 1=Juz, 2=Surah, 3=Bookmarks
    val tabTitles = listOf("পৃষ্ঠা", "পারা (৩০)", "সূরা (১১৪)", "বুকমার্ক (${BengaliFormat.number(bookmarkedPages.size)})")

    var inputPageText by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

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
                        // Direct Page Number Input — supports both PDF Page (1..614) & Printed Mushaf Page (1..611)
                        var useMushafPageMode by remember { mutableStateOf(false) }
                        val maxPage = if (useMushafPageMode) HafeziPageMapping.TOTAL_QURAN_PAGES else HafeziPageMapping.TOTAL_PDF_PAGES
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

                            // Toggle between PDF Page (1..614) and Printed Mushaf Page (1..611)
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
                                        text = "PDF (১–৬১৪)",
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
                                        text = "মুসহাফ (১–৬১১)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (useMushafPageMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (useMushafPageMode) {
                                    "মুসহাফের ১–$maxPageBn পৃষ্ঠা (পৃষ্ঠা ১ = PDF ৩)"
                                } else {
                                    "১ থেকে $maxPageBn পর্যন্ত পৃষ্ঠা নম্বর লিখুন"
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
                                    inputError = "অনুগ্রহ করে ১ থেকে $maxPageBn এর মধ্যে সঠিক নম্বর দিন।"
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
                    1 -> {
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
                                            text = juz.nameAr,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        // 114 Surahs List with Search
                        Column(modifier = Modifier.fillMaxSize()) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("সূরার নাম বা নম্বর খুঁজুন...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("jump_surah_search_input")
                            )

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
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filtered) { surah ->
                                    val startPage = HafeziPageMapping.getStartPageForSurah(surah.number)
                                    Card(
                                        onClick = { onSelectPage(startPage) },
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
                                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                                                Column {
                                                    Text(
                                                        text = "সূরা ${surah.nameBn}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "${surah.revelationTypeBn} • ${BengaliFormat.number(surah.totalAyahs)} আয়াত • পৃষ্ঠা ${BengaliFormat.number(startPage)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Text(
                                                text = surah.nameAr,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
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
