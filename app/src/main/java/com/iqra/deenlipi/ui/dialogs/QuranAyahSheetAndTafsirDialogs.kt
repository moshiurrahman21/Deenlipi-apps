package com.iqra.deenlipi.ui.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.iqra.deenlipi.services.Ayah
import com.iqra.deenlipi.services.BengaliTafsirEdition
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.QuranTafsirAndTranslationService
import com.iqra.deenlipi.services.SurahDetail
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.arabicTextStyle
import kotlinx.coroutines.launch

/**
 * Clean, responsive Ayah Action Bottom Sheet triggered on tapping an Ayah (or its menu),
 * offering Audio, Bookmark, Tafsir, Copy, Share Text, Share Image Card, Mushaf PDF, and Dual Translation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyahActionBottomSheet(
    surah: SurahDetail,
    ayah: Ayah,
    secondaryTranslationTitleBn: String?,
    secondaryTranslationText: String?,
    isBookmarked: Boolean,
    hasPrevAyah: Boolean,
    hasNextAyah: Boolean,
    canOpenMushafPdf: Boolean,
    onSelectPrevAyah: () -> Unit,
    onSelectNextAyah: () -> Unit,
    onPlayAudio: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenTafsir: () -> Unit,
    onShareAsImage: () -> Unit,
    onOpenMushafPdf: () -> Unit,
    onOpenTranslationChooser: () -> Unit,
    onActionFeedback: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun buildPlainShareText(): String {
        val arabic = QuranService.formatAyahArabicForDisplay(surah.number, ayah.numberInSurah, ayah.textAr)
        return buildString {
            append(arabic)
            append("\n\n")
            if (ayah.textBn.isNotBlank()) {
                append("${QuranTafsirAndTranslationService.primaryBuiltInTranslation.titleBn}:\n")
                append(ayah.textBn)
            }
            if (!secondaryTranslationText.isNullOrBlank() && !secondaryTranslationTitleBn.isNullOrBlank()) {
                append("\n\n$secondaryTranslationTitleBn:\n")
                append(secondaryTranslationText)
            }
            append("\n\n— সূরা ${surah.nameBn}, আয়াত ${BengaliFormat.number(ayah.numberInSurah)} (দ্বীনলিপি অ্যাপ)")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.testTag("ayah_action_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row: Surah + Ayah reference + Prev/Next arrows
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = PrimaryGreen,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .width(4.dp)
                            .height(22.dp)
                    ) {}
                    Text(
                        text = "${surah.nameBn} ${BengaliFormat.number(surah.number)}:${BengaliFormat.number(ayah.numberInSurah)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = onSelectPrevAyah,
                        enabled = hasPrevAyah,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (hasPrevAyah) 0.7f else 0.25f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "পূর্ববর্তী আয়াত",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (hasPrevAyah) 1f else 0.35f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = onSelectNextAyah,
                        enabled = hasNextAyah,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (hasNextAyah) 0.7f else 0.25f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "পরবর্তী আয়াত",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (hasNextAyah) 1f else 0.35f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // 3x3 clean human-crafted action grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AyahActionTile(
                    icon = Icons.Default.PlayArrow,
                    label = "তিলাওয়াত শুনুন",
                    tag = "ayah_sheet_play_btn",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onPlayAudio()
                        onDismiss()
                    }
                )
                AyahActionTile(
                    icon = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    label = if (isBookmarked) "বুকমার্ক সরান" else "বুকমার্ক",
                    tag = "ayah_sheet_bookmark_btn",
                    tint = if (isBookmarked) SoftGold else PrimaryGreen,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onToggleBookmark()
                        onDismiss()
                    }
                )
                AyahActionTile(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    label = "তাফসীর দেখুন",
                    tag = "ayah_sheet_tafsir_btn",
                    highlight = true,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onOpenTafsir()
                        onDismiss()
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AyahActionTile(
                    icon = Icons.Default.ContentCopy,
                    label = "কপি করুন",
                    tag = "ayah_sheet_copy_btn",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Quran Ayah", buildPlainShareText()))
                        onActionFeedback("আয়াত ও অনুবাদ কপি হয়েছে")
                        onDismiss()
                    }
                )
                AyahActionTile(
                    icon = Icons.Default.Share,
                    label = "শেয়ার করুন",
                    tag = "ayah_sheet_share_text_btn",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, buildPlainShareText())
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(sendIntent, "আয়াত শেয়ার করুন"))
                        }
                        onDismiss()
                    }
                )
                AyahActionTile(
                    icon = Icons.Default.Image,
                    label = "ছবি হিসেবে শেয়ার",
                    tag = "ayah_sheet_share_image_btn",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        onShareAsImage()
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AyahActionTile(
                    icon = Icons.Default.Translate,
                    label = "অনুবাদ পছন্দ",
                    tag = "ayah_sheet_translation_btn",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onDismiss()
                        onOpenTranslationChooser()
                    }
                )
                if (canOpenMushafPdf) {
                    AyahActionTile(
                        icon = Icons.Default.MenuBook,
                        label = "মুসহাফ মোড",
                        tag = "ayah_sheet_mushaf_btn",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onDismiss()
                            onOpenMushafPdf()
                        }
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun AyahActionTile(
    icon: ImageVector,
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    tint: Color = PrimaryGreen,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (highlight) PrimaryGreen.copy(alpha = 0.11f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = 1.dp,
            color = if (highlight) PrimaryGreen.copy(alpha = 0.38f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        ),
        modifier = modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Full-screen Bengali Tafsir Reader Dialog showcasing 4 authentic Bengali Tafsir editions
 * (Tafsir Ibn Kathir, Ahsanul Bayaan, Dr. Abu Bakr Zakaria, Fathul Majid) with 1-tap offline caching.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranTafsirViewerDialog(
    surah: SurahDetail,
    initialAyahNumber: Int,
    arabicFontStyleId: String,
    secondaryTranslationTitleBn: String?,
    secondaryTranslationMap: Map<Int, String>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentAyahNo by remember(initialAyahNumber) { mutableStateOf(initialAyahNumber) }
    val currentAyah = remember(surah, currentAyahNo) {
        surah.ayahs.firstOrNull { it.numberInSurah == currentAyahNo } ?: surah.ayahs.first()
    }
    val currentIdx = remember(surah, currentAyah) {
        surah.ayahs.indexOfFirst { it.numberInSurah == currentAyah.numberInSurah }.coerceAtLeast(0)
    }

    var isArabicExpanded by remember { mutableStateOf(true) }
    var expandedSlug by remember { mutableStateOf(QuranTafsirAndTranslationService.bengaliTafsirEditions.first().slug) }
    var tafsirFontSp by remember { mutableFloatStateOf(QuranTafsirAndTranslationService.getTafsirFontSizeSp(context)) }

    val loadedTafsirMaps = remember { mutableStateMapOf<String, Map<Int, String>>() }
    val loadingSlugs = remember { mutableStateMapOf<String, Boolean>() }
    val errorSlugs = remember { mutableStateMapOf<String, String>() }
    val cachedSlugs = remember { mutableStateMapOf<String, Boolean>() }

    fun refreshCacheFlags() {
        QuranTafsirAndTranslationService.bengaliTafsirEditions.forEach { ed ->
            cachedSlugs[ed.slug] = QuranTafsirAndTranslationService.isTafsirSurahCached(context, ed.slug, surah.number)
        }
    }

    fun loadEdition(edition: BengaliTafsirEdition) {
        if (loadingSlugs[edition.slug] == true) return
        loadingSlugs[edition.slug] = true
        errorSlugs.remove(edition.slug)
        scope.launch {
            val result = QuranTafsirAndTranslationService.loadTafsirForSurah(
                context = context,
                edition = edition,
                surahNumber = surah.number,
                allowNetworkDownload = true
            )
            loadingSlugs[edition.slug] = false
            result.onSuccess { map ->
                loadedTafsirMaps[edition.slug] = map
                cachedSlugs[edition.slug] = true
            }.onFailure { err ->
                errorSlugs[edition.slug] = err.message ?: "তাফসীর লোড করা যায়নি।"
            }
        }
    }

    LaunchedEffect(surah.number) {
        refreshCacheFlags()
        // Automatically load Tafsir Ibn Kathir (or first cached edition) cleanly
        val firstEdition = QuranTafsirAndTranslationService.bengaliTafsirEditions.first()
        loadEdition(firstEdition)
    }

    val standardApiAyah = QuranTafsirAndTranslationService.toStandardApiAyahNumber(surah.number, currentAyah.numberInSurah)
    val secondaryText = secondaryTranslationMap[standardApiAyah]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("quran_tafsir_viewer_dialog"),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = "${surah.nameBn}, আয়াত: ${BengaliFormat.number(currentAyah.numberInSurah)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "তাফসীর (অফলাইন সংরক্ষণযোগ্য)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("tafsir_close_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    },
                    actions = {
                        // Font size stepper
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "অ-",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable {
                                            tafsirFontSp = (tafsirFontSp - 1.5f).coerceAtLeast(13f)
                                            QuranTafsirAndTranslationService.setTafsirFontSizeSp(context, tafsirFontSp)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                                Text(
                                    text = "অ+",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable {
                                            tafsirFontSp = (tafsirFontSp + 1.5f).coerceAtMost(24f)
                                            QuranTafsirAndTranslationService.setTafsirFontSizeSp(context, tafsirFontSp)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            },
            bottomBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (currentIdx > 0) {
                                    currentAyahNo = surah.ayahs[currentIdx - 1].numberInSurah
                                }
                            },
                            enabled = currentIdx > 0,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("আগের আয়াত", style = MaterialTheme.typography.labelMedium)
                        }
                        Text(
                            text = "${BengaliFormat.number(currentAyah.numberInSurah)} / ${BengaliFormat.number(surah.totalAyahs)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Button(
                            onClick = {
                                if (currentIdx + 1 < surah.ayahs.size) {
                                    currentAyahNo = surah.ayahs[currentIdx + 1].numberInSurah
                                }
                            },
                            enabled = currentIdx + 1 < surah.ayahs.size,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Text("পরের আয়াত", style = MaterialTheme.typography.labelMedium)
                            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Collapsible Arabic + Translation Reference Card
                item(key = "tafsir_ayah_card") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isArabicExpanded = !isArabicExpanded }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "আরবি, অর্থ",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = if (isArabicExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null
                                )
                            }
                            AnimatedVisibility(visible = isArabicExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    val displayAr = QuranService.formatArabicForHafeziDisplay(
                                        QuranService.formatAyahArabicForDisplay(
                                            surah.number,
                                            currentAyah.numberInSurah,
                                            currentAyah.textAr,
                                            arabicFontStyleId
                                        ),
                                        arabicFontStyleId
                                    )
                                    Text(
                                        text = displayAr,
                                        style = arabicTextStyle(fontSize = 24.sp, styleId = arabicFontStyleId, lineHeightMultiplier = 1.95f),
                                        textAlign = TextAlign.Right,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = QuranTafsirAndTranslationService.primaryBuiltInTranslation.titleBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = currentAyah.textBn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontSize = tafsirFontSp.sp,
                                        lineHeight = (tafsirFontSp * 1.55f).sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!secondaryText.isNullOrBlank() && !secondaryTranslationTitleBn.isNullOrBlank()) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                        Text(
                                            text = secondaryTranslationTitleBn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = secondaryText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontSize = tafsirFontSp.sp,
                                            lineHeight = (tafsirFontSp * 1.55f).sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4 Authentic Bengali Tafsir Cards (Ibn Kathir, Ahsanul Bayaan, Abu Bakr Zakaria, Fathul Majid)
                QuranTafsirAndTranslationService.bengaliTafsirEditions.forEach { edition ->
                    item(key = "tafsir_edition_${edition.slug}") {
                        val isExpanded = expandedSlug == edition.slug
                        val isLoading = loadingSlugs[edition.slug] == true
                        val isCached = cachedSlugs[edition.slug] == true
                        val errorText = errorSlugs[edition.slug]
                        val tafsirMap = loadedTafsirMaps[edition.slug]
                        val tafsirText = tafsirMap?.get(standardApiAyah)

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isExpanded) PrimaryGreen.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("tafsir_card_${edition.slug}")
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (isExpanded) {
                                                expandedSlug = ""
                                            } else {
                                                expandedSlug = edition.slug
                                                if (tafsirMap == null) {
                                                    loadEdition(edition)
                                                }
                                            }
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = edition.titleBn,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (isCached) {
                                                "${edition.authorBn} · অফলাইনে সংরক্ষিত"
                                            } else {
                                                "${edition.authorBn} · ডাউনলোড করা নেই"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCached) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        } else if (isCached) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "অফলাইনে সংরক্ষিত",
                                                tint = PrimaryGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            IconButton(
                                                onClick = {
                                                    expandedSlug = edition.slug
                                                    loadEdition(edition)
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Download,
                                                    contentDescription = "ডাউনলোড করুন",
                                                    tint = PrimaryGreen,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = null
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = isExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        when {
                                            isLoading -> {
                                                Row(
                                                    modifier = Modifier.padding(vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                                    Text(
                                                        text = "সূরা ${surah.nameBn}-এর তাফসীর ডাউনলোড ও সংরক্ষণ হচ্ছে...",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            !errorText.isNullOrBlank() -> {
                                                Text(
                                                    text = errorText,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                                OutlinedButton(onClick = { loadEdition(edition) }) {
                                                    Text("পুনরায় চেষ্টা করুন")
                                                }
                                            }
                                            !tafsirText.isNullOrBlank() -> {
                                                Text(
                                                    text = tafsirText,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontSize = tafsirFontSp.sp,
                                                    lineHeight = (tafsirFontSp * 1.65f).sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            tafsirMap != null -> {
                                                Text(
                                                    text = "এই আয়াতের তাফসীর পূর্ববর্তী বা পরবর্তী আয়াতের সাথে সংযুক্ত থাকতে পারে।",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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

/**
 * Clean dialog allowing users to choose an optional second Bengali Quran translation
 * shown right beneath Maulana Muhiuddin Khan's offline built-in translation.
 */
@Composable
fun DualTranslationChooserDialog(
    selectedSecondaryId: String,
    surahNumber: Int,
    onSelectSecondaryId: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "দ্বিতীয় বাংলা অনুবাদ (ঐচ্ছিক)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "মূল অফলাইন অনুবাদ: ${QuranTafsirAndTranslationService.primaryBuiltInTranslation.titleBn}। এর পাশাপাশি আরেকটি প্রামাণ্য বাংলা অনুবাদ একসাথে দেখতে নিচের যেকোনো একটি নির্বাচন করুন:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val isNone = selectedSecondaryId == QuranTafsirAndTranslationService.SECONDARY_NONE
                Surface(
                    onClick = { onSelectSecondaryId(QuranTafsirAndTranslationService.SECONDARY_NONE) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isNone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, if (isNone) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("শুধু একটি অনুবাদ (বন্ধ)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Text("কেবল মাওলানা মুহিউদ্দীন খান-এর অনুবাদ দেখাবে", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (isNone) Text("✓", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                    }
                }

                QuranTafsirAndTranslationService.optionalSecondaryTranslations.forEach { edition ->
                    val selected = selectedSecondaryId == edition.id
                    val cached = QuranTafsirAndTranslationService.isTranslationSurahCached(context, edition.id, surahNumber)
                    Surface(
                        onClick = { onSelectSecondaryId(edition.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, if (selected) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.testTag("secondary_translation_option_${edition.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(edition.titleBn, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (cached) "${edition.publisherBn} · অফলাইনে সংরক্ষিত" else "${edition.publisherBn} · ১ বার লোড হলে অফলাইনে থাকবে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (cached) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) Text("✓", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("সম্পন্ন")
            }
        }
    )
}
