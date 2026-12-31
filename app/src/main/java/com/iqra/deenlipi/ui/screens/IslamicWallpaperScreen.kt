package com.iqra.deenlipi.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.IslamicWallpaperItem
import com.iqra.deenlipi.services.IslamicWallpaperService
import com.iqra.deenlipi.services.WallpaperApplyTarget
import com.iqra.deenlipi.services.WallpaperCategory
import com.iqra.deenlipi.services.WallpaperLayoutStyle
import com.iqra.deenlipi.services.WallpaperPalette
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicWallpaperScreen(
    onBack: () -> Unit,
    onShowToast: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedCategory by rememberSaveable { mutableStateOf(WallpaperCategory.ALL) }
    var globalPaletteOverride by remember { mutableStateOf<WallpaperPalette?>(null) }
    var showArabic by rememberSaveable { mutableStateOf(true) }
    var showStyleControls by rememberSaveable { mutableStateOf(false) }
    var cloudItems by remember { mutableStateOf<List<IslamicWallpaperItem>>(emptyList()) }
    var previewItem by remember { mutableStateOf<IslamicWallpaperItem?>(null) }
    var previewPalette by remember { mutableStateOf(WallpaperPalette.AMOLED_GOLD) }
    var previewLayout by remember { mutableStateOf(WallpaperLayoutStyle.CALLIGRAPHY_HALO) }
    var showCustomCreator by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val fetched = withContext(Dispatchers.IO) {
            IslamicWallpaperService.fetchCloudWallpapers(context)
        }
        if (fetched.isNotEmpty()) {
            cloudItems = fetched
        }
    }

    val allCatalogItems = remember(cloudItems) {
        IslamicWallpaperService.CATALOG + cloudItems
    }

    val filteredItems = remember(selectedCategory, allCatalogItems) {
        IslamicWallpaperService.filterByCategory(selectedCategory, allCatalogItems)
    }

    // Release bounded thumbnail LruCache when leaving Wallpaper Studio to minimize background Bitmap RAM
    DisposableEffect(Unit) {
        onDispose {
            IslamicWallpaperService.clearThumbnailCache()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("islamic_wallpaper_screen"),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = "ইসলামিক ওয়ালপেপার",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${BengaliFormat.number(allCatalogItems.size)}টি সিনেম্যাটিক ওয়ালপেপার · অফলাইন ও ক্লাউড",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("wallpaper_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                    }
                },
                actions = {
                    Surface(
                        onClick = { showCustomCreator = true },
                        shape = RoundedCornerShape(16.dp),
                        color = DeepEmerald,
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .testTag("wallpaper_custom_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = SoftGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "নিজের তৈরি",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Single Sleek Category Pill Strip (Pinterest / Minimalist Gallery style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WallpaperCategory.entries.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    Surface(
                        onClick = { selectedCategory = cat },
                        shape = RoundedCornerShape(99.dp),
                        color = if (isSelected) DeepEmerald else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = 0.8.dp,
                            color = if (isSelected) DeepEmerald else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.testTag("wallpaper_cat_${cat.id}")
                    ) {
                        Text(
                            text = cat.labelBn,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Clean Cinematic-only gallery: no 8-color palette strip or gradient overrides

            Spacer(modifier = Modifier.height(6.dp))

            // 2-Column Responsive Portrait Wallpaper Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("wallpaper_grid")
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    val activePalette = globalPaletteOverride ?: item.defaultPalette
                    WallpaperThumbnailCard(
                        item = item,
                        palette = activePalette,
                        showArabic = showArabic,
                        onClick = {
                            previewItem = item
                            previewPalette = activePalette
                            previewLayout = item.defaultLayout
                        }
                    )
                }
            }
        }
    }

    fun showFeedback(msg: String) {
        onShowToast(msg)
        runCatching { Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
    }

    // Full-Screen Live Lock-Screen Preview & Apply Dialog
    val currentPreview = previewItem
    if (currentPreview != null) {
        WallpaperFullPreviewDialog(
            item = currentPreview,
            palette = previewPalette,
            layoutStyle = previewLayout,
            showArabic = showArabic,
            onToggleArabic = { showArabic = !showArabic },
            onSelectPalette = { previewPalette = it },
            onSelectLayout = { previewLayout = it },
            onDismiss = { previewItem = null },
            onApply = { target ->
                scope.launch {
                    val (w, h) = IslamicWallpaperService.resolveTargetWallpaperSize(context)
                    val res = withContext(Dispatchers.Default) {
                        val bmp = IslamicWallpaperService.renderWallpaperBitmap(
                            item = currentPreview,
                            palette = previewPalette,
                            layoutStyle = previewLayout,
                            width = w,
                            height = h,
                            context = context,
                            showArabic = showArabic
                        )
                        try {
                            IslamicWallpaperService.applyWallpaper(context, bmp, target)
                        } finally {
                            bmp.recycle()
                        }
                    }
                    res.onSuccess {
                        showFeedback("${target.labelBn}-এ ওয়ালপেপার সেট হয়েছে ✓")
                    }.onFailure {
                        showFeedback("ওয়ালপেপার সেট করা যায়নি: ${it.message ?: "আবার চেষ্টা করুন"}")
                    }
                }
            },
            onSave = {
                scope.launch {
                    val (w, h) = IslamicWallpaperService.resolveTargetWallpaperSize(context)
                    val res = withContext(Dispatchers.IO) {
                        val bmp = IslamicWallpaperService.renderWallpaperBitmap(
                            item = currentPreview,
                            palette = previewPalette,
                            layoutStyle = previewLayout,
                            width = w,
                            height = h,
                            context = context,
                            showArabic = showArabic
                        )
                        try {
                            IslamicWallpaperService.saveToGallery(context, bmp, currentPreview.id)
                        } finally {
                            bmp.recycle()
                        }
                    }
                    res.onSuccess {
                        showFeedback("গ্যালারিতে (Pictures/DeenLipi) সেভ হয়েছে ✓")
                    }.onFailure {
                        showFeedback("সেভ করা যায়নি: ${it.message ?: "আবার চেষ্টা করুন"}")
                    }
                }
            },
            onShare = {
                scope.launch {
                    val (w, h) = IslamicWallpaperService.resolveTargetWallpaperSize(context)
                    val uriRes = withContext(Dispatchers.IO) {
                        val bmp = IslamicWallpaperService.renderWallpaperBitmap(
                            item = currentPreview,
                            palette = previewPalette,
                            layoutStyle = previewLayout,
                            width = w,
                            height = h,
                            context = context,
                            showArabic = showArabic
                        )
                        try {
                            IslamicWallpaperService.prepareShareWallpaperUri(context, bmp)
                        } finally {
                            bmp.recycle()
                        }
                    }
                    uriRes.onSuccess { uri ->
                        IslamicWallpaperService.launchShareIntent(
                            context = context,
                            uri = uri,
                            caption = "${currentPreview.banglaHeadline} — ${currentPreview.banglaSubtitle}"
                        ).onFailure { err ->
                            showFeedback("শেয়ার করা যায়নি: ${err.message ?: "আবার চেষ্টা করুন"}")
                        }
                    }.onFailure { err ->
                        showFeedback("শেয়ার প্রস্তুত করা যায়নি: ${err.message ?: "আবার চেষ্টা করুন"}")
                    }
                }
            }
        )
    }

    // Custom Islamic Quote Wallpaper Creator
    if (showCustomCreator) {
        CustomWallpaperCreatorDialog(
            onDismiss = { showCustomCreator = false },
            onCreatePreview = { customItem, pal, lay ->
                showCustomCreator = false
                previewItem = customItem
                previewPalette = pal
                previewLayout = lay
            }
        )
    }
}

@Composable
private fun WallpaperThumbnailCard(
    item: IslamicWallpaperItem,
    palette: WallpaperPalette,
    showArabic: Boolean = true,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val thumbBitmap by produceState<Bitmap?>(initialValue = null, item.id, palette, item.defaultLayout, showArabic) {
        value = withContext(Dispatchers.Default) {
            IslamicWallpaperService.getOrRenderThumbnailBitmap(
                context = context,
                item = item,
                palette = palette,
                layoutStyle = item.defaultLayout,
                showArabic = showArabic
            )
        }
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color(palette.bgMid),
        border = BorderStroke(0.8.dp, Color(palette.accentColor).copy(alpha = 0.4f)),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 16f)
            .testTag("wallpaper_card_${item.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val bmp = thumbBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = item.banglaHeadline,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(palette.accentColor),
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Subtle style tag pill at top-left
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = Color.Black.copy(alpha = 0.42f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (item.isCinematicPhoto) "সিনেম্যাটিক" else palette.labelBn,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.5.sp,
                    color = if (item.isCinematicPhoto) SoftGold else Color.White,
                    fontWeight = if (item.isCinematicPhoto) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun WallpaperFullPreviewDialog(
    item: IslamicWallpaperItem,
    palette: WallpaperPalette,
    layoutStyle: WallpaperLayoutStyle,
    showArabic: Boolean,
    onToggleArabic: () -> Unit,
    onSelectPalette: (WallpaperPalette) -> Unit,
    onSelectLayout: (WallpaperLayoutStyle) -> Unit,
    onDismiss: () -> Unit,
    onApply: (WallpaperApplyTarget) -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    var showClockMockup by remember { mutableStateOf(true) }
    var showApplySheet by remember { mutableStateOf(false) }

    val previewBitmap by produceState<Bitmap?>(initialValue = null, item, palette, layoutStyle, showArabic) {
        value = withContext(Dispatchers.Default) {
            IslamicWallpaperService.renderWallpaperBitmap(
                item = item,
                palette = palette,
                layoutStyle = layoutStyle,
                width = 720,
                height = 1440,
                context = context,
                showArabic = showArabic
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(palette.bgTop))
                .testTag("wallpaper_full_preview_dialog")
        ) {
            val bmp = previewBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = item.banglaHeadline,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CircularProgressIndicator(
                    color = Color(palette.accentColor),
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Top bar overlay (Close + Mockup Clock toggle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier.testTag("wallpaper_preview_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "বন্ধ করুন",
                        tint = Color.White,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!item.isCinematicPhoto) {
                        Surface(
                            onClick = onToggleArabic,
                            shape = RoundedCornerShape(99.dp),
                            color = if (showArabic) DeepEmerald.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.45f),
                            modifier = Modifier.testTag("wallpaper_preview_arabic_toggle")
                        ) {
                            Text(
                                text = if (showArabic) "আরবি: চালু" else "আরবি: বন্ধ",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = { showClockMockup = !showClockMockup },
                        shape = RoundedCornerShape(99.dp),
                        color = Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier.testTag("wallpaper_clock_preview_toggle")
                    ) {
                        Text(
                            text = if (showClockMockup) "ঘড়ি: চালু" else "ঘড়ি: বন্ধ",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Realistic Lock-Screen Clock Overlay (so user sees exact safe spacing!)
            if (showClockMockup) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 56.dp)
                ) {
                    Text(
                        text = "০৫:১২",
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(if (palette.isDark) android.graphics.Color.WHITE else palette.primaryText).copy(alpha = 0.9f)
                    )
                    Text(
                        text = "ফজর · দ্বীনলিপি প্রিভিউ",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(if (palette.isDark) android.graphics.Color.WHITE else palette.secondaryText).copy(alpha = 0.72f)
                    )
                }
            }

            // Floating Bottom Controls Panel (Layout + Palette Remix + Apply/Save/Share)
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = Color.Black.copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Layout Style & Palette Remix Controls (for live Canvas wallpapers)
                    if (!item.isCinematicPhoto) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WallpaperLayoutStyle.entries.forEach { style ->
                            val selected = style == layoutStyle
                            Surface(
                                onClick = { onSelectLayout(style) },
                                shape = RoundedCornerShape(99.dp),
                                color = if (selected) SoftGold else Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.testTag("wallpaper_layout_${style.id}")
                            ) {
                                Text(
                                    text = style.labelBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color(0xFF0A241B) else Color.White,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Palette Color Dots
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WallpaperPalette.entries.forEach { pal ->
                            val selected = pal == palette
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 34.dp else 28.dp)
                                    .clip(CircleShape)
                                    .background(Color(pal.bgMid))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.2.dp,
                                        color = if (selected) SoftGold else Color(pal.accentColor).copy(alpha = 0.7f),
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectPalette(pal) }
                                    .testTag("wallpaper_preview_palette_${pal.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = pal.labelBn,
                                        tint = Color(pal.primaryText),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    }

                    // Primary Actions Row: Apply, Save, Share
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showApplySheet = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier
                                .weight(1.6f)
                                .height(46.dp)
                                .testTag("wallpaper_apply_btn")
                        ) {
                            Icon(Icons.Default.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ওয়ালপেপার সেট", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onSave,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(0.85f)
                                .height(46.dp)
                                .testTag("wallpaper_save_btn")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "সেভ", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("সেভ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = onShare,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(0.85f)
                                .height(46.dp)
                                .testTag("wallpaper_share_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "শেয়ার", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("শেয়ার", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    if (showApplySheet) {
        AlertDialog(
            onDismissRequest = { showApplySheet = false },
            title = {
                Text(
                    text = "কোথায় সেট করবেন?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ApplyTargetRow(
                        icon = Icons.Default.Home,
                        label = WallpaperApplyTarget.HOME_SCREEN.labelBn,
                        tag = "wallpaper_target_home",
                        onClick = {
                            showApplySheet = false
                            onApply(WallpaperApplyTarget.HOME_SCREEN)
                        }
                    )
                    ApplyTargetRow(
                        icon = Icons.Default.Lock,
                        label = WallpaperApplyTarget.LOCK_SCREEN.labelBn,
                        tag = "wallpaper_target_lock",
                        onClick = {
                            showApplySheet = false
                            onApply(WallpaperApplyTarget.LOCK_SCREEN)
                        }
                    )
                    ApplyTargetRow(
                        icon = Icons.Default.PhoneAndroid,
                        label = WallpaperApplyTarget.BOTH.labelBn,
                        tag = "wallpaper_target_both",
                        onClick = {
                            showApplySheet = false
                            onApply(WallpaperApplyTarget.BOTH)
                        }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showApplySheet = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
private fun ApplyTargetRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomWallpaperCreatorDialog(
    onDismiss: () -> Unit,
    onCreatePreview: (IslamicWallpaperItem, WallpaperPalette, WallpaperLayoutStyle) -> Unit
) {
    var arabicInput by remember { mutableStateOf("أَسْتَغْفِرُ اللَّهَ") }
    var banglaInput by remember { mutableStateOf("সবর করো, আল্লাহ ধৈর্যশীলদের সাথেই আছেন") }
    var subtitleInput by remember { mutableStateOf("হৃদয়ের প্রশান্তি আল্লাহর স্মরণে") }
    var refInput by remember { mutableStateOf("দ্বীনলিপি") }
    var chosenPalette by remember { mutableStateOf(WallpaperPalette.AMOLED_GOLD) }
    var chosenLayout by remember { mutableStateOf(WallpaperLayoutStyle.CALLIGRAPHY_HALO) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .testTag("wallpaper_custom_creator_dialog"),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Text(
                            text = "নিজের ওয়ালপেপার তৈরি করুন",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    }
                )
            }
        ) { inner ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = arabicInput,
                    onValueChange = { arabicInput = it },
                    label = { Text("আরবি লেখা (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = banglaInput,
                    onValueChange = { banglaInput = it },
                    label = { Text("মূল বাংলা উক্তি বা আয়াত *") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallpaper_custom_bangla_input")
                )
                OutlinedTextField(
                    value = subtitleInput,
                    onValueChange = { subtitleInput = it },
                    label = { Text("অতিরিক্ত লাইন / অর্থ (ঐচ্ছিক)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = refInput,
                    onValueChange = { refInput = it },
                    label = { Text("সূরা / হাদিস রেফারেন্স (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "কালার থিম নির্বাচন করুন",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DeepEmerald
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WallpaperPalette.entries.forEach { pal ->
                        FilterChip(
                            selected = chosenPalette == pal,
                            onClick = { chosenPalette = pal },
                            label = { Text(pal.labelBn, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text(
                    text = "ডিজাইন স্টাইল",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = DeepEmerald
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WallpaperLayoutStyle.entries.forEach { lay ->
                        FilterChip(
                            selected = chosenLayout == lay,
                            onClick = { chosenLayout = lay },
                            label = { Text(lay.labelBn, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val customItem = IslamicWallpaperItem(
                            id = "custom_${System.currentTimeMillis()}",
                            category = WallpaperCategory.ALL,
                            arabicText = arabicInput.trim(),
                            banglaHeadline = banglaInput.trim(),
                            banglaSubtitle = subtitleInput.trim(),
                            referenceBn = refInput.trim(),
                            defaultPalette = chosenPalette,
                            defaultLayout = chosenLayout
                        )
                        onCreatePreview(customItem, chosenPalette, chosenLayout)
                    },
                    enabled = banglaInput.isNotBlank() || arabicInput.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("wallpaper_custom_generate_btn")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("প্রিভিউ দেখুন ও সেট করুন", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
