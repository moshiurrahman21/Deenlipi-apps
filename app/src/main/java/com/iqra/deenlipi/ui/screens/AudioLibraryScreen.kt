package com.iqra.deenlipi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Copyright
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.AudioContentType
import com.iqra.deenlipi.services.AudioPlaybackUiState
import com.iqra.deenlipi.services.AudioRepeatOption
import com.iqra.deenlipi.services.DeenlipiAudioCatalog
import com.iqra.deenlipi.services.DeenlipiAudioController
import com.iqra.deenlipi.services.DownloadedAudioItem
import com.iqra.deenlipi.services.DownloadProgressState
import com.iqra.deenlipi.services.NasheedTrack
import com.iqra.deenlipi.services.QuranAudioDownloadService
import com.iqra.deenlipi.services.QuranService
import com.iqra.deenlipi.services.SavedAudioResumeInfo
import com.iqra.deenlipi.services.SurahMeta
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.OffWhite
import com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.arabicTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AudioLibraryScreen(
    audioState: AudioPlaybackUiState,
    preferredReciterId: String,
    arabicFontStyleId: String = QuranArabicScriptStyle.INDOPAK.id,
    initialTab: Int = 0,
    onSelectReciter: (String) -> Unit,
    onPlayQuranSurah: (SurahMeta, List<SurahMeta>, String) -> Unit,
    onPlayNasheed: (NasheedTrack) -> Unit,
    onTogglePlayPause: () -> Unit,
    onRetry: () -> Unit = onTogglePlayPause,
    onSeekTo: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onStop: () -> Unit = {},
    onOpenSurahInReader: (Int) -> Unit,
    onOpenAttribution: () -> Unit = {},
    onBack: () -> Unit,
    onResumeBookmark: () -> Unit = {},
    onDismissBookmark: () -> Unit = {}
) {
    val context = LocalContext.current
    val surahs = remember { QuranService.getSurahsMeta(context) }
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var searchQuery by remember { mutableStateOf("") }
    var showStorageDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<DownloadedAudioItem?>(null) }

    val downloadStates by QuranAudioDownloadService.downloadStates.collectAsStateWithLifecycle()
    val storageSummary by QuranAudioDownloadService.storageSummary.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        QuranAudioDownloadService.refreshStorageSummary(context)
    }

    val activeReciter = DeenlipiAudioCatalog.findReciter(
        if (audioState.hasActiveTrack && audioState.contentType == AudioContentType.QURAN_SURAH) {
            audioState.reciterId
        } else {
            preferredReciterId
        }
    )

    val filteredSurahs = remember(surahs, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) surahs
        else surahs.filter { s ->
            s.nameBn.lowercase().contains(q) ||
                s.nameEn.lowercase().contains(q) ||
                s.meaningBn.lowercase().contains(q) ||
                s.number.toString() == q ||
                BengaliFormat.number(s.number) == q
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("audio_library_screen")
    ) {
        // Top Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("audio_library_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ফিরে যান",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "কুরআন তিলাওয়াত",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "১১৪ সূরা · অফলাইন ও অনলাইন",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { showStorageDialog = true },
                    modifier = Modifier.testTag("audio_storage_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Storage,
                        contentDescription = "সংরক্ষণাগার",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onOpenAttribution,
                    modifier = Modifier.testTag("audio_attribution_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Copyright,
                        contentDescription = "কপিরাইট ও লাইসেন্স তথ্য",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .testTag("audio_quran_lazy_list"),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
                if (audioState.hasActiveTrack) {
                    item(key = "active_hero_quran") {
                        ActiveAudioHeroCard(
                            audioState = audioState,
                            onTogglePlayPause = onTogglePlayPause,
                            onRetry = onRetry,
                            onSeekTo = onSeekTo,
                            onSkipNext = onSkipNext,
                            onSkipPrevious = onSkipPrevious,
                            onStop = onStop
                        )
                    }
                } else if (audioState.resumeBookmark != null) {
                    item(key = "resume_bookmark_quran") {
                        ResumeAudioCard(
                            bookmark = audioState.resumeBookmark,
                            onResume = onResumeBookmark,
                            onDismiss = onDismissBookmark
                        )
                    }
                }
                item {
                    var isQariDropdownExpanded by remember { mutableStateOf(false) }
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (isQariDropdownExpanded) SoftGold.copy(alpha = 0.7f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Compact single-row toggle-down bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isQariDropdownExpanded = !isQariDropdownExpanded }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("audio_qari_dropdown"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.GraphicEq,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ক্বারী: ${activeReciter.nameBn}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${activeReciter.styleBn} • অনলাইন ও অফলাইন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = DeepEmerald.copy(alpha = 0.1f),
                                    modifier = Modifier
                                        .clickable { showStorageDialog = true }
                                        .testTag("audio_storage_summary_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudDone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = storageSummary.formattedTotalSizeBn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (isQariDropdownExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isQariDropdownExpanded) "তালিকা বন্ধ করুন" else "ক্বারী পরিবর্তন করুন",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            AnimatedVisibility(visible = isQariDropdownExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp)
                                        .padding(bottom = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                    DeenlipiAudioCatalog.RECITERS.forEach { reciter ->
                                        val isChosen = reciter.id == activeReciter.id
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isChosen) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                            else Color.Transparent,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    onSelectReciter(reciter.id)
                                                    isQariDropdownExpanded = false
                                                    if (audioState.hasActiveTrack &&
                                                        audioState.contentType == AudioContentType.QURAN_SURAH &&
                                                        audioState.isPlaying
                                                    ) {
                                                        surahs.firstOrNull { it.number == audioState.surahNumber }?.let { s ->
                                                            onPlayQuranSurah(s, surahs, reciter.id)
                                                        }
                                                    }
                                                }
                                                .testTag("audio_qari_option_${reciter.id}")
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
                                                        text = reciter.nameBn,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isChosen) MaterialTheme.colorScheme.primary
                                                        else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = reciter.styleBn,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (isChosen) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "নির্বাচিত",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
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

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("সূরা খুঁজুন (নাম বা নম্বর)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "মুছুন")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (filteredSurahs.isEmpty()) {
                    item(key = "empty_surah_search") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "কোনো সূরা খুঁজে পাওয়া যায়নি",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(filteredSurahs, key = { it.number }) { surah ->
                    val isThisCurrent = audioState.hasActiveTrack &&
                        audioState.contentType == AudioContentType.QURAN_SURAH &&
                        audioState.surahNumber == surah.number
                    val isThisPlaying = isThisCurrent && audioState.isPlaying

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isThisCurrent) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isThisCurrent) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("audio_surah_item_${surah.number}")
                            .clickable {
                                if (isThisCurrent) onTogglePlayPause()
                                else onPlayQuranSurah(surah, surahs, activeReciter.id)
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isThisCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = BengaliFormat.number(surah.number),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isThisCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${surah.nameBn} (${surah.meaningBn})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(surah.nameAr, arabicFontStyleId),
                                        style = arabicTextStyle(
                                            fontSize = 17.sp,
                                            styleId = arabicFontStyleId,
                                            lineHeightMultiplier = 1.9f
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "• ${BengaliFormat.number(surah.totalAyahs)} আয়াত",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onOpenSurahInReader(surah.number) }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = "কুরআনে পড়ুন",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            val dlKey = QuranAudioDownloadService.getTrackKey(activeReciter.id, surah.number)
                            val dlState = downloadStates[dlKey] ?: DownloadProgressState.Idle
                            val isDownloaded = remember(downloadStates, storageSummary, activeReciter.id, surah.number) {
                                QuranAudioDownloadService.isSurahDownloaded(context, activeReciter.id, surah.number)
                            }

                            when {
                                dlState is DownloadProgressState.Downloading -> {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clickable {
                                                QuranAudioDownloadService.cancelDownload(activeReciter.id, surah.number)
                                            }
                                            .testTag("download_progress_${surah.number}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            progress = { (dlState.progressPercent / 100f).coerceIn(0f, 1f) },
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            text = "${dlState.progressPercent}%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                isDownloaded -> {
                                    IconButton(
                                        onClick = {
                                            itemToDelete = storageSummary.items.firstOrNull { it.reciterId == activeReciter.id && it.surahNumber == surah.number }
                                                ?: DownloadedAudioItem(
                                                    reciterId = activeReciter.id,
                                                    reciterNameBn = activeReciter.nameBn,
                                                    surahNumber = surah.number,
                                                    surahNameBn = surah.nameBn,
                                                    surahNameAr = surah.nameAr,
                                                    fileSizeBytes = QuranAudioDownloadService.getLocalSurahFile(context, activeReciter.id, surah.number).length(),
                                                    formattedSizeBn = QuranAudioDownloadService.formatBytesBn(
                                                        QuranAudioDownloadService.getLocalSurahFile(context, activeReciter.id, surah.number).length()
                                                    ),
                                                    file = QuranAudioDownloadService.getLocalSurahFile(context, activeReciter.id, surah.number)
                                                )
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("downloaded_badge_${surah.number}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudDone,
                                            contentDescription = "অফলাইনে সংরক্ষিত",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                else -> {
                                    IconButton(
                                        onClick = {
                                            QuranAudioDownloadService.startDownload(context, activeReciter.id, surah.number)
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("download_btn_${surah.number}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowCircleDown,
                                            contentDescription = "অফলাইনে শুনুন - ডাউনলোড করুন",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable {
                                        if (isThisCurrent) onTogglePlayPause()
                                        else onPlayQuranSurah(surah, surahs, activeReciter.id)
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isThisCurrent && audioState.isBuffering) {
                                        CircularProgressIndicator(
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isThisPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (isThisPlaying) "বিরতি" else "চালু করুন",
                                            tint = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showStorageDialog) {
            AudioStorageManagerDialog(
                onDismiss = { showStorageDialog = false },
                onPlaySurah = { reciterId, surahNumber ->
                    surahs.firstOrNull { it.number == surahNumber }?.let { s ->
                        onPlayQuranSurah(s, surahs, reciterId)
                        showStorageDialog = false
                    }
                }
            )
        }

        itemToDelete?.let { item ->
            AlertDialog(
                onDismissRequest = { itemToDelete = null },
                title = { Text("অডিও মুছবেন?") },
                text = {
                    Text("${item.surahNameBn} (${item.reciterNameBn}) এর অফলাইন অডিও ফাইলটি মুছে ফেলতে চান? এতে ${item.formattedSizeBn} মেমোরি খালি হবে।")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            QuranAudioDownloadService.deleteDownloadedSurah(context, item.reciterId, item.surahNumber)
                            itemToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("মুছে ফেলুন")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { itemToDelete = null }) {
                        Text("বাতিল")
                    }
                }
            )
        }
    }
}

@Composable
private fun ResumeAudioCard(
    bookmark: SavedAudioResumeInfo,
    onResume: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("audio_resume_bookmark_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (bookmark.contentType == AudioContentType.QURAN_SURAH) {
                            Icons.AutoMirrored.Filled.MenuBook
                        } else {
                            Icons.Default.MusicNote
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "সর্বশেষ শোনা অবস্থান (${bookmark.formattedPositionBn})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = bookmark.titleBn,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = bookmark.subtitleBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Button(
                onClick = onResume,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("audio_resume_play_btn")
            ) {
                Text("চালান", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(32.dp)
                    .testTag("audio_resume_dismiss_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "সর্বশেষ অবস্থান লুকান",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ActiveAudioHeroCard(
    audioState: AudioPlaybackUiState,
    onTogglePlayPause: () -> Unit,
    onRetry: () -> Unit = onTogglePlayPause,
    onSeekTo: (Long) -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onStop: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DeepEmerald),
        modifier = modifier
            .fillMaxWidth()
            .testTag("active_audio_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OffWhite.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = audioState.contentType.labelBn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SoftGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (audioState.isOffline) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SoftGold.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = null,
                                    tint = SoftGold,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "অফলাইন",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftGold
                                )
                            }
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (audioState.isBuffering) {
                        Text(
                            text = "বাফারিং...",
                            style = MaterialTheme.typography.labelSmall,
                            color = OffWhite.copy(alpha = 0.9f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OffWhite.copy(alpha = 0.16f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onStop() }
                            .testTag("audio_hero_stop_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "অডিও সম্পূর্ণ বন্ধ করুন",
                                tint = OffWhite,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "থামান",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OffWhite
                            )
                        }
                    }
                }
            }

            Text(
                text = audioState.titleBn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OffWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = audioState.subtitleBn,
                style = MaterialTheme.typography.bodySmall,
                color = OffWhite.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (audioState.errorMessageBn != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = OffWhite.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = audioState.errorMessageBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = OffWhite,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onRetry,
                            modifier = Modifier.testTag("audio_hero_retry_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "পুনরায় চেষ্টা", tint = SoftGold)
                        }
                    }
                }
            }

            val totalMs = audioState.durationMs.coerceAtLeast(1L)
            Slider(
                value = if (audioState.durationMs > 0L) (audioState.positionMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f) else 0f,
                onValueChange = { fraction ->
                    if (audioState.durationMs > 0L) {
                        onSeekTo((fraction * audioState.durationMs).toLong())
                    }
                },
                colors = SliderDefaults.colors(
                    thumbColor = SoftGold,
                    activeTrackColor = SoftGold,
                    inactiveTrackColor = OffWhite.copy(alpha = 0.25f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = audioState.formattedPositionBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = OffWhite.copy(alpha = 0.9f)
                )
                Text(
                    text = if (audioState.durationMs > 0L) audioState.formattedDurationBn else "--:--",
                    style = MaterialTheme.typography.labelSmall,
                    color = OffWhite.copy(alpha = 0.9f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onSkipPrevious) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "পূর্ববর্তী",
                        tint = OffWhite,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Surface(
                    shape = CircleShape,
                    color = SoftGold,
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("audio_hero_play_pause_btn")
                        .clickable { onTogglePlayPause() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (audioState.isBuffering) {
                            CircularProgressIndicator(
                                color = DeepEmerald,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "বিরতি" else "চালু",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                IconButton(onClick = onSkipNext) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "পরবর্তী",
                        tint = OffWhite,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                val isRepeatActive = audioState.repeatOption != AudioRepeatOption.ONCE
                Surface(
                    onClick = { DeenlipiAudioController.cycleRepeatOption() },
                    shape = RoundedCornerShape(99.dp),
                    color = if (isRepeatActive) SoftGold else OffWhite.copy(alpha = 0.16f),
                    modifier = Modifier.testTag("audio_hero_repeat_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (audioState.repeatOption == AudioRepeatOption.INFINITE) {
                                Icons.Default.RepeatOne
                            } else {
                                Icons.Default.Repeat
                            },
                            contentDescription = audioState.repeatOption.fullLabelBn,
                            tint = if (isRepeatActive) DeepEmerald else OffWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = audioState.repeatOption.shortLabelBn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isRepeatActive) DeepEmerald else OffWhite
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact persistent mini-player bar shown across tabs when background audio is active or paused,
 * unless the user temporarily hides it via [onDismiss].
 */
@Composable
fun MiniAudioPlayerBar(
    audioState: AudioPlaybackUiState,
    onOpenAudioLibrary: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onRetry: () -> Unit = onTogglePlayPause,
    onSkipNext: () -> Unit,
    onDismiss: () -> Unit,
    onStop: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!audioState.shouldShowMiniPlayer) return

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("mini_audio_player_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { audioState.progressFraction },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAudioLibrary() }
                    .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (audioState.contentType == AudioContentType.QURAN_SURAH) {
                                Icons.AutoMirrored.Filled.MenuBook
                            } else {
                                Icons.Default.MusicNote
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = audioState.titleBn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = audioState.errorMessageBn ?: audioState.subtitleBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (audioState.errorMessageBn != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { if (audioState.errorMessageBn != null) onRetry() else onTogglePlayPause() },
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("mini_audio_play_pause_btn")
                ) {
                    if (audioState.isBuffering) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else if (audioState.errorMessageBn != null) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "পুনরায় চেষ্টা করুন",
                            tint = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (audioState.isPlaying) "বিরতি" else "চালু করুন",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                val miniRepeatActive = audioState.repeatOption != AudioRepeatOption.ONCE
                Surface(
                    onClick = { DeenlipiAudioController.cycleRepeatOption() },
                    shape = RoundedCornerShape(99.dp),
                    color = if (miniRepeatActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent,
                    modifier = Modifier.testTag("mini_audio_repeat_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (audioState.repeatOption == AudioRepeatOption.INFINITE) {
                                Icons.Default.RepeatOne
                            } else {
                                Icons.Default.Repeat
                            },
                            contentDescription = audioState.repeatOption.fullLabelBn,
                            tint = if (miniRepeatActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        if (miniRepeatActive) {
                            Text(
                                text = audioState.repeatOption.shortLabelBn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onSkipNext,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "পরবর্তী",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onStop,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("mini_audio_stop_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "অডিও সম্পূর্ণ বন্ধ করুন",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("mini_audio_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "মিনি প্লেয়ার লুকান",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

