package com.example.ui.screens

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.BengaliFormat
import com.example.data.QuranBookmarkEntity
import com.example.data.QuranGoalEntity
import com.example.services.Ayah
import com.example.services.InspirationQuote
import com.example.services.QuoteCategory
import com.example.services.QuranService
import com.example.services.SurahDetail
import com.example.services.SurahMeta
import com.example.ui.dialogs.ShareCardDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.LightGreen
import com.example.ui.theme.LightGreenBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.QuranArabicFontFamily
import com.example.ui.theme.QuranArabicScriptStyle
import com.example.ui.theme.SoftGold
import com.example.ui.theme.arabicTextStyle
import com.example.ui.theme.quranFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranReaderScreen(
    surahNumber: Int,
    initialAyahNumber: Int = 1,
    bookmarks: List<QuranBookmarkEntity>,
    goal: QuranGoalEntity,
    onBack: () -> Unit,
    onNavigateSurah: (Int, Int) -> Unit,
    onToggleBookmark: (surahNumber: Int, ayahNumber: Int, surahNameBn: String, note: String) -> Unit,
    onRecordRead: (surahNumber: Int, ayahNumber: Int, surahNameBn: String, surahNameAr: String) -> Unit,
    onUpdateDisplaySettings: (arabicFontSize: Float, bengaliFontSize: Float, showTranslation: Boolean) -> Unit,
    todayReadAyahNumbers: Set<Int> = emptySet(),
    arabicFontStyleId: String = QuranArabicScriptStyle.INDOPAK.id,
    onSelectArabicFontStyle: (String) -> Unit = {},
    onPauseBackgroundAudio: () -> Unit = {},
    onOpenFullAudioLibrary: () -> Unit = {},
    isGlobalAudioPlaying: Boolean = false,
    onOpenHafeziPdf: ((targetPage: Int) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var surahDetail by remember(surahNumber) {
        mutableStateOf<SurahDetail?>(null)
    }

    LaunchedEffect(surahNumber) {
        surahDetail = QuranService.loadSurah(context, surahNumber)
    }

    BackHandler {
        onBack()
    }

    // Settings & reader UX state (Sprint 3.22: Full-Screen, Quick Translation & Word Meaning toggles)
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showGoToDialog by remember { mutableStateOf(false) }
    var isFullScreen by remember { mutableStateOf(false) }
    var showWordMeaning by remember { mutableStateOf(false) }
    var tempArabicSize by remember(goal.arabicFontSize) { mutableStateOf(goal.arabicFontSize) }
    var tempBengaliSize by remember(goal.bengaliFontSize) { mutableStateOf(goal.bengaliFontSize) }
    var tempShowTranslation by remember(goal.showTranslation) { mutableStateOf(goal.showTranslation) }

    // Bookmark note dialog state
    var bookmarkDialogAyah by remember { mutableStateOf<Ayah?>(null) }
    var bookmarkNoteText by remember { mutableStateOf("") }

    // Audio playback state
    var isAudioBarVisible by remember { mutableStateOf(false) }
    var currentPlayingAyahIndex by remember { mutableIntStateOf(-1) }
    var isAudioPlaying by remember { mutableStateOf(false) }
    var isAudioBuffering by remember { mutableStateOf(false) }
    var ayahAudioErrorBn by remember { mutableStateOf<String?>(null) }
    var autoAdvance by remember { mutableStateOf(true) }

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    var activeFocusRequest by remember { mutableStateOf<AudioFocusRequest?>(null) }
    val legacyFocusListener = remember {
        AudioManager.OnAudioFocusChangeListener { change ->
            if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                runCatching {
                    if (mediaPlayer?.isPlaying == true) {
                        mediaPlayer?.pause()
                        isAudioPlaying = false
                    }
                }
            }
        }
    }

    fun abandonAyahAudioFocus() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activeFocusRequest?.let { req -> audioManager?.abandonAudioFocusRequest(req) }
                activeFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                audioManager?.abandonAudioFocus(legacyFocusListener)
            }
        }
    }

    fun requestAyahAudioFocus(): Boolean {
        val am = audioManager ?: return true
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setOnAudioFocusChangeListener(legacyFocusListener)
                .build()
            activeFocusRequest = req
            am.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(
                legacyFocusListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    // Prevent simultaneous playback if user starts global background Media3 player
    LaunchedEffect(isGlobalAudioPlaying) {
        if (isGlobalAudioPlaying && isAudioPlaying) {
            runCatching { mediaPlayer?.pause() }
            isAudioPlaying = false
            abandonAyahAudioFocus()
        }
    }

    val listState = rememberLazyListState()
    val latestTodayReadAyahs by rememberUpdatedState(todayReadAyahNumbers)
    var shareCardQuote by remember { mutableStateOf<InspirationQuote?>(null) }

    // Scroll to initial Ayah once loaded
    LaunchedEffect(surahDetail, initialAyahNumber) {
        val s = surahDetail ?: return@LaunchedEffect
        if (initialAyahNumber > 1 && s.ayahs.isNotEmpty()) {
            val targetIdx = (initialAyahNumber - 1).coerceIn(0, s.ayahs.size - 1)
            // +1 because item 0 is the Surah Header / Bismillah
            listState.animateScrollToItem(targetIdx + 1)
        }
    }

    // Genuine visible-Ayah reading dwell tracker (~1.4s dwell prevents flick-cheating;
    // DB unique daily key prevents double-counting when revisiting or scrolling back-and-forth)
    LaunchedEffect(listState, surahDetail?.number) {
        val detail = surahDetail ?: return@LaunchedEffect
        val recordedInView = mutableSetOf<Int>()
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.mapNotNull { info ->
                detail.ayahs.getOrNull(info.index - 1)?.numberInSurah
            }
        }.collectLatest { visibleAyahNumbers ->
            if (visibleAyahNumbers.isEmpty()) return@collectLatest
            delay(1400L)
            visibleAyahNumbers.forEach { ayahNum ->
                val alreadyCountedToday = ayahNum in latestTodayReadAyahs
                if (!alreadyCountedToday && recordedInView.add(ayahNum)) {
                    onRecordRead(detail.number, ayahNum, detail.nameBn, detail.nameAr)
                }
            }
            val furthestVisible = visibleAyahNumbers.lastOrNull()
            if (furthestVisible != null) {
                recordedInView.add(furthestVisible)
                onRecordRead(detail.number, furthestVisible, detail.nameBn, detail.nameAr)
            }
        }
    }

    // Clean up MediaPlayer on dispose
    DisposableEffect(Unit) {
        onDispose {
            abandonAyahAudioFocus()
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    fun playAyahAudio(ayahIdx: Int) {
        val detail = surahDetail ?: return
        if (ayahIdx !in detail.ayahs.indices) return
        onPauseBackgroundAudio()
        requestAyahAudioFocus()

        currentPlayingAyahIndex = ayahIdx
        isAudioBarVisible = true
        isAudioBuffering = true
        isAudioPlaying = false
        ayahAudioErrorBn = null

        mediaPlayer?.release()
        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
        }
        mediaPlayer = player

        val ayah = detail.ayahs[ayahIdx]
        val audioUrl = QuranService.getAudioUrl(detail.number, ayah.numberInSurah)

        try {
            player.setDataSource(audioUrl)
            player.setOnPreparedListener { mp ->
                isAudioBuffering = false
                isAudioPlaying = true
                ayahAudioErrorBn = null
                mp.start()

                // Record reading position
                onRecordRead(detail.number, ayah.numberInSurah, detail.nameBn, detail.nameAr)

                // Scroll to currently playing Ayah
                scope.launch {
                    listState.animateScrollToItem(ayahIdx + 1)
                }
            }
            player.setOnCompletionListener {
                isAudioPlaying = false
                if (autoAdvance && ayahIdx + 1 < detail.ayahs.size) {
                    playAyahAudio(ayahIdx + 1)
                } else {
                    abandonAyahAudioFocus()
                }
            }
            player.setOnErrorListener { _, _, _ ->
                isAudioBuffering = false
                isAudioPlaying = false
                ayahAudioErrorBn = "আয়াতের অডিও লোড হয়নি। ইন্টারনেট পরীক্ষা করে পুনরায় চেষ্টা করুন।"
                abandonAyahAudioFocus()
                true
            }
            player.prepareAsync()
        } catch (e: Exception) {
            isAudioBuffering = false
            isAudioPlaying = false
            ayahAudioErrorBn = "আয়াতের অডিও চালু করা যায়নি।"
            abandonAyahAudioFocus()
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer
        if (player == null || ayahAudioErrorBn != null) {
            val targetIdx = if (currentPlayingAyahIndex >= 0) currentPlayingAyahIndex else 0
            playAyahAudio(targetIdx)
            return
        }

        if (player.isPlaying) {
            player.pause()
            isAudioPlaying = false
            abandonAyahAudioFocus()
        } else {
            onPauseBackgroundAudio()
            requestAyahAudioFocus()
            player.start()
            isAudioPlaying = true
        }
    }

    fun stopAudio() {
        abandonAyahAudioFocus()
        runCatching { mediaPlayer?.stop() }
        mediaPlayer?.release()
        mediaPlayer = null
        isAudioPlaying = false
        isAudioBuffering = false
        ayahAudioErrorBn = null
        isAudioBarVisible = false
        currentPlayingAyahIndex = -1
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // --- Top Bar (hidden during Full-Screen Distraction-Free Reading) ---
            if (!isFullScreen) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier.testTag("quran_reader_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "ফিরে যান",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.padding(start = 4.dp)) {
                                    Text(
                                        text = surahDetail?.let { "${BengaliFormat.number(it.number)}. ${it.nameBn}" } ?: "কুরআন পাঠ",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = surahDetail?.let { "${it.meaningBn} • ${it.revelationTypeBn} • ${BengaliFormat.number(it.totalAyahs)} আয়াত" } ?: "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Audio toggle button
                                IconButton(
                                    onClick = {
                                        if (isAudioBarVisible) {
                                            stopAudio()
                                        } else {
                                            isAudioBarVisible = true
                                            if (currentPlayingAyahIndex < 0) {
                                                playAyahAudio(0)
                                            } else {
                                                playAyahAudio(currentPlayingAyahIndex)
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("quran_audio_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VolumeUp,
                                        contentDescription = "তেলাওয়াত শুনুন",
                                        tint = if (isAudioBarVisible) SoftGold else MaterialTheme.colorScheme.primary
                                    )
                                }

                                // Direct Go To Surah/Ayah navigation button
                                IconButton(
                                    onClick = { showGoToDialog = true },
                                    modifier = Modifier.testTag("quran_go_to_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = "সরাসরি সূরা ও আয়াত নির্বাচন",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                // Mode switch to 15-Line Hafezi Mus'haf (PDF)
                                onOpenHafeziPdf?.let { openPdf ->
                                    OutlinedButton(
                                        onClick = {
                                            val targetPage = com.example.services.HafeziPageMapping.getStartPageForSurah(surahNumber)
                                            openPdf(targetPage)
                                        },
                                        modifier = Modifier
                                            .padding(start = 2.dp)
                                            .testTag("quran_reader_switch_to_pdf_btn"),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text(
                                            text = "মুসহাফ PDF",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Font settings button
                                IconButton(
                                    onClick = { showSettingsDialog = true },
                                    modifier = Modifier.testTag("quran_font_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FormatSize,
                                        contentDescription = "ফন্ট সাইজ ও সেটিংস",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Compact Quick Reading Controls (Translation, Word Meaning, Full-Screen)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = goal.showTranslation,
                                onClick = {
                                    onUpdateDisplaySettings(
                                        goal.arabicFontSize,
                                        goal.bengaliFontSize,
                                        !goal.showTranslation
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (goal.showTranslation) "অনুবাদ: চালু" else "অনুবাদ: বন্ধ",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("quran_quick_translation_toggle")
                            )
                            FilterChip(
                                selected = showWordMeaning,
                                onClick = { showWordMeaning = !showWordMeaning },
                                label = {
                                    Text(
                                        text = if (showWordMeaning) "শব্দার্থ: চালু" else "শব্দার্থ",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("quran_quick_word_meaning_toggle")
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            FilterChip(
                                selected = isFullScreen,
                                onClick = { isFullScreen = true },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Fullscreen,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = "পূর্ণ স্ক্রিন",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("quran_reader_fullscreen_btn")
                            )
                        }
                    }
                }
            }

            // --- Main Content / Ayahs LazyColumn ---
            val detail = surahDetail
            if (detail == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("ayah_lazy_column"),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    // Header: Surah Name in Arabic & Bismillah
                    item {
                        SurahHeaderCard(
                            surah = detail,
                            arabicFontStyleId = arabicFontStyleId,
                            onOpenFullAudioLibrary = onOpenFullAudioLibrary
                        )
                    }

                    itemsIndexed(detail.ayahs) { index, ayah ->
                        val isPlaying = currentPlayingAyahIndex == index
                        val isBookmarked = bookmarks.any { it.surahNumber == detail.number && it.ayahNumber == ayah.numberInSurah }
                        val isReadToday = ayah.numberInSurah in todayReadAyahNumbers

                        AyahCard(
                            ayah = ayah,
                            surahNumber = detail.number,
                            surahNameBn = detail.nameBn,
                            arabicFontSize = goal.arabicFontSize,
                            arabicFontStyleId = arabicFontStyleId,
                            bengaliFontSize = goal.bengaliFontSize,
                            showTranslation = goal.showTranslation,
                            showWordMeaning = showWordMeaning,
                            isPlaying = isPlaying,
                            isBookmarked = isBookmarked,
                            isReadToday = isReadToday,
                            onPlayClick = { playAyahAudio(index) },
                            onBookmarkClick = {
                                if (isBookmarked) {
                                    onToggleBookmark(detail.number, ayah.numberInSurah, detail.nameBn, "")
                                } else {
                                    bookmarkDialogAyah = ayah
                                    bookmarkNoteText = ""
                                }
                            },
                            onShareClick = {
                                shareCardQuote = InspirationQuote(
                                    id = "ayah_${detail.number}_${ayah.numberInSurah}",
                                    arabicText = QuranService.formatAyahArabicForDisplay(detail.number, ayah.numberInSurah, ayah.textAr),
                                    bengaliText = ayah.textBn,
                                    sourceBn = "সূরা ${detail.nameBn}: আয়াত ${BengaliFormat.number(ayah.numberInSurah)}",
                                    category = QuoteCategory.QURAN
                                )
                            },
                            onReadAction = {
                                onRecordRead(detail.number, ayah.numberInSurah, detail.nameBn, detail.nameAr)
                            }
                        )
                    }

                    // Surah navigation buttons at bottom
                    item {
                        SurahFooterNavigation(
                            currentSurahNumber = detail.number,
                            onNavigateSurah = { newSurah ->
                                stopAudio()
                                onNavigateSurah(newSurah, 1)
                            }
                        )
                    }
                }
            }

            // --- Persistent Audio Recitation Bar ---
            if (isAudioBarVisible && surahDetail != null) {
                val detailSurah = surahDetail!!
                val currentAyahNumber = if (currentPlayingAyahIndex in detailSurah.ayahs.indices) {
                    detailSurah.ayahs[currentPlayingAyahIndex].numberInSurah
                } else 1

                AudioPlayerBottomBar(
                    surahNameBn = detailSurah.nameBn,
                    ayahNumber = currentAyahNumber,
                    totalAyahs = detailSurah.totalAyahs,
                    isPlaying = isAudioPlaying,
                    isBuffering = isAudioBuffering,
                    errorMessageBn = ayahAudioErrorBn,
                    autoAdvance = autoAdvance,
                    onPlayPause = { togglePlayPause() },
                    onPrevious = {
                        if (currentPlayingAyahIndex > 0) {
                            playAyahAudio(currentPlayingAyahIndex - 1)
                        }
                    },
                    onNext = {
                        if (currentPlayingAyahIndex + 1 < detailSurah.ayahs.size) {
                            playAyahAudio(currentPlayingAyahIndex + 1)
                        }
                    },
                    onToggleAutoAdvance = { autoAdvance = !autoAdvance },
                    onClose = { stopAudio() }
                )
            }
        }

        // Full-Screen Exit Floating Pill (only visible when Full-Screen reading is active)
        if (isFullScreen) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clickable { isFullScreen = false }
                    .testTag("quran_reader_exit_fullscreen_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FullscreenExit,
                        contentDescription = "পূর্ণ স্ক্রিন বন্ধ",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "সাধারণ ভিউ",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Reference-Image Inspired Floating Quick Arabic Font +/- Controls (Right Edge)
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp)
            ) {
                IconButton(
                    onClick = {
                        val nextSize = (goal.arabicFontSize + 2f).coerceAtMost(42f)
                        onUpdateDisplaySettings(nextSize, goal.bengaliFontSize, goal.showTranslation)
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("quran_font_plus_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "আরবি ফন্ট বড় করুন",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                HorizontalDivider(
                    modifier = Modifier.width(20.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                IconButton(
                    onClick = {
                        val nextSize = (goal.arabicFontSize - 2f).coerceAtLeast(20f)
                        onUpdateDisplaySettings(nextSize, goal.bengaliFontSize, goal.showTranslation)
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("quran_font_minus_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "আরবি ফন্ট ছোট করুন",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    // --- Font & Display Settings Dialog ---
    if (showSettingsDialog) {
        var tempFontStyleId by remember(arabicFontStyleId) { mutableStateOf(arabicFontStyleId) }
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = {
                Text(
                    text = "পঠন ও ফন্ট সাইজ সেটিংস",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "আরবি লিপি শৈলী (Script Style):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuranArabicScriptStyle.entries.forEach { style ->
                            val selected = tempFontStyleId == style.id
                            FilterChip(
                                selected = selected,
                                onClick = { tempFontStyleId = style.id },
                                label = {
                                    Text(
                                        text = style.labelBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "আরবি ফন্ট সাইজ: ${tempArabicSize.toInt()} sp",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = tempArabicSize,
                        onValueChange = { tempArabicSize = it },
                        valueRange = 20f..42f,
                        steps = 11
                    )
                    Text(
                        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        style = arabicTextStyle(
                            fontSize = tempArabicSize.sp,
                            styleId = tempFontStyleId,
                            lineHeightMultiplier = 2.0f
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "বাংলা ফন্ট সাইজ: ${tempBengaliSize.toInt()} sp",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = tempBengaliSize,
                        onValueChange = { tempBengaliSize = it },
                        valueRange = 13f..24f,
                        steps = 11
                    )
                    Text(
                        text = "শুরু করছি আল্লাহর নামে যিনি পরম করুণাময়, অতি দয়ালু।",
                        fontSize = tempBengaliSize.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "বাংলা অনুবাদ প্রদর্শন করুন",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = tempShowTranslation,
                            onCheckedChange = { tempShowTranslation = it }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectArabicFontStyle(tempFontStyleId)
                        onUpdateDisplaySettings(tempArabicSize, tempBengaliSize, tempShowTranslation)
                        showSettingsDialog = false
                    }
                ) {
                    Text("সংরক্ষণ করুন", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // --- Direct Go To Surah and Ayah Dialog ---
    if (showGoToDialog) {
        val allSurahs = remember { QuranService.getSurahsMeta(context) }
                GoToSurahAyahDialog(
                    allSurahs = allSurahs,
                    initialSurahNumber = surahNumber,
                    initialAyahNumber = initialAyahNumber,
                    arabicFontStyleId = arabicFontStyleId,
                    onDismiss = { showGoToDialog = false },
            onNavigate = { targetSurah, targetAyah ->
                showGoToDialog = false
                if (targetSurah == surahNumber) {
                    val targetIdx = (targetAyah - 1).coerceAtLeast(0)
                    scope.launch {
                        listState.animateScrollToItem(targetIdx + 1)
                    }
                } else {
                    stopAudio()
                    onNavigateSurah(targetSurah, targetAyah)
                }
            }
        )
    }

    // --- Bookmark with Note Dialog ---
    bookmarkDialogAyah?.let { ayah ->
        val s = surahDetail ?: return@let
        AlertDialog(
            onDismissRequest = { bookmarkDialogAyah = null },
            title = {
                Text(
                    text = "বুকমার্কে যোগ করুন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${s.nameBn} — আয়াত ${BengaliFormat.number(ayah.numberInSurah)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = bookmarkNoteText,
                        onValueChange = { bookmarkNoteText = it },
                        label = { Text("নোট (ঐচ্ছিক)") },
                        placeholder = { Text("যেমন: খতমে তেলাওয়াতের বিরতি") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onToggleBookmark(s.number, ayah.numberInSurah, s.nameBn, bookmarkNoteText.trim())
                        bookmarkDialogAyah = null
                    }
                ) {
                    Text("বুকমার্ক করুন", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { bookmarkDialogAyah = null }) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (shareCardQuote != null) {
        ShareCardDialog(
            initialQuote = shareCardQuote,
            onDismiss = { shareCardQuote = null }
        )
    }
}

@Composable
private fun SurahHeaderCard(
    surah: SurahDetail,
    arabicFontStyleId: String = QuranArabicScriptStyle.INDOPAK.id,
    onOpenFullAudioLibrary: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = surah.nameAr,
                style = arabicTextStyle(
                    fontSize = 30.sp,
                    styleId = arabicFontStyleId,
                    lineHeightMultiplier = 1.9f
                ),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = if (arabicFontStyleId == QuranArabicScriptStyle.UTHMANI.id) FontWeight.Normal else FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${surah.nameBn} (${surah.meaningBn})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${surah.revelationTypeBn} • ${BengaliFormat.number(surah.totalAyahs)} আয়াত",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "আরবি: উসমানী হাফস (তানযীল) • বাংলা অনুবাদ: মাওলানা মুহিউদ্দীন খান",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            if (surah.number == 1) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "কুফী/হাফস মুসহাফ রীতি অনুযায়ী 'বিসমিল্লাহির রাহমানির রাহীম' সূরা ফাতিহার ১নং আয়াত হিসেবে অন্তর্ভুক্ত।",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onOpenFullAudioLibrary,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "অডিও লাইব্রেরিতে সম্পূর্ণ সূরা শুনুন",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Standalone Bismillah banner ONLY for Surahs 2..114 excluding At-Tawbah (Surah 9).
            // Surah Al-Fatiha (1) already contains Bismillah as Ayah 1:1 itself.
            if (QuranService.shouldShowHeaderBismillah(surah.number)) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = SoftGold.copy(alpha = 0.3f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                    style = arabicTextStyle(
                        fontSize = 25.sp,
                        styleId = arabicFontStyleId,
                        lineHeightMultiplier = 1.95f
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = if (arabicFontStyleId == QuranArabicScriptStyle.UTHMANI.id) FontWeight.Normal else FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AyahCard(
    ayah: Ayah,
    surahNumber: Int,
    surahNameBn: String,
    arabicFontSize: Float,
    arabicFontStyleId: String = QuranArabicScriptStyle.INDOPAK.id,
    bengaliFontSize: Float,
    showTranslation: Boolean,
    showWordMeaning: Boolean = false,
    isPlaying: Boolean,
    isBookmarked: Boolean,
    isReadToday: Boolean = false,
    onPlayClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onShareClick: () -> Unit,
    onReadAction: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable { onReadAction() },
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isPlaying) 1.5.dp else 1.dp,
            color = if (isPlaying) SoftGold else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Ayah Top Bar: Number badge, reference, and quick actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Ayah number badge
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.6f)),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = BengaliFormat.number(ayah.numberInSurah),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "আয়াত ${BengaliFormat.number(ayah.numberInSurah)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (isReadToday) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = PrimaryGreen.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "✓ পঠিত",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (ayah.sajda) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = SoftGold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "সিজদাহ",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Play single Ayah button (accessible >= 44dp touch target)
                    IconButton(
                        onClick = onPlayClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "তেলাওয়াত শুনুন",
                            tint = if (isPlaying) SoftGold else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Bookmark button
                    IconButton(
                        onClick = onBookmarkClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "বুকমার্ক",
                            tint = if (isBookmarked) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Share single Ayah visual card button
                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("ayah_share_btn_${ayah.numberInSurah}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "আয়াত শেয়ার কার্ড তৈরি করুন",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Arabic Uthmani / Clear Naskh text with diacritics (RTL)
            val displayArabicText = remember(surahNumber, ayah.numberInSurah, ayah.textAr) {
                QuranService.formatAyahArabicForDisplay(surahNumber, ayah.numberInSurah, ayah.textAr)
            }
            Text(
                text = displayArabicText,
                style = arabicTextStyle(
                    fontSize = arabicFontSize.sp,
                    styleId = arabicFontStyleId,
                    lineHeightMultiplier = 2.0f
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Right,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            // Optional Verified Word-by-Word Bengali Meaning (Reference-Image Inspired RTL Chips)
            if (showWordMeaning) {
                val wordPairs = remember(surahNumber, ayah.numberInSurah) {
                    getVerifiedWordByWordMeanings(surahNumber, ayah.numberInSurah)
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (wordPairs.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        wordPairs.forEach { (wordAr, meaningBn) ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = wordAr,
                                        style = arabicTextStyle(
                                            fontSize = 18.sp,
                                            styleId = arabicFontStyleId,
                                            lineHeightMultiplier = 1.6f
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = meaningBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "শব্দে-শব্দে অর্থ (বর্তমানে সূরা ফাতিহা ও ইখলাসে উপলব্ধ — অন্যান্য সূরার আলেম-যাচাইকৃত শব্দার্থ ক্রমান্বয়ে যুক্ত হচ্ছে)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
            }

            // Bengali Translation (Muhiuddin Khan)
            if (showTranslation && ayah.textBn.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = ayah.textBn,
                    fontSize = bengaliFontSize.sp,
                    lineHeight = (bengaliFontSize * 1.5f).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun getVerifiedWordByWordMeanings(surahNumber: Int, ayahNumber: Int): List<Pair<String, String>> {
    return when (surahNumber) {
        1 -> when (ayahNumber) {
            1 -> listOf("بِسْمِ" to "নামে", "اللَّهِ" to "আল্লাহর", "الرَّحْمَٰنِ" to "পরম করুণাময়", "الرَّحِيمِ" to "অতি দয়ালু")
            2 -> listOf("الْحَمْدُ" to "সকল প্রশংসা", "لِلَّهِ" to "আল্লাহর জন্য", "رَبِّ" to "প্রতিপালক", "الْعَالَمِينَ" to "সকল জগতের")
            3 -> listOf("الرَّحْمَٰنِ" to "পরম করুণাময়", "الرَّحِيمِ" to "অতি দয়ালু")
            4 -> listOf("مَالِكِ" to "মালিক/অধিপতি", "يَوْمِ" to "দিনের", "الدِّينِ" to "বিচার/প্রতিদান")
            5 -> listOf("إِيَّاكَ" to "কেবল আপনারই", "نَعْبُدُ" to "আমরা ইবাদত করি", "وَإِيَّاكَ" to "এবং কেবল আপনারই", "نَسْتَعِينُ" to "সাহায্য চাই")
            6 -> listOf("اهْدِنَا" to "আমাদের পথ দেখান", "الصِّرَاطَ" to "পথ", "الْمُسْتَقِيمَ" to "সরল-সঠিক")
            7 -> listOf("صِرَاطَ" to "পথ", "الَّذِينَ" to "তাদের", "أَنْعَمْتَ" to "অনুগ্রহ করেছেন", "عَلَيْهِمْ" to "তাদের উপর", "غَيْرِ" to "নয়", "الْمَغْضُوبِ" to "ক্রোধভাজন", "وَلَا" to "এবং নয়", "الضَّالِّينَ" to "পথভ্রষ্ট")
            else -> emptyList()
        }
        112 -> when (ayahNumber) {
            1 -> listOf("قُلْ" to "বলুন", "هُوَ" to "তিনি", "اللَّهُ" to "আল্লাহ", "أَحَدٌ" to "এক ও অদ্বিতীয়")
            2 -> listOf("اللَّهُ" to "আল্লাহ", "الصَّمَدُ" to "অমুখাপেক্ষী")
            3 -> listOf("لَمْ" to "না", "يَلِدْ" to "জন্ম দিয়েছেন", "وَلَمْ" to "এবং না", "يُولَدْ" to "জন্মগ্রহণ করেছেন")
            4 -> listOf("وَلَمْ" to "এবং না", "يَكُنْ" to "আছেন", "لَهُ" to "তাঁর", "كُفُوًا" to "সমতুল্য", "أَحَدٌ" to "কেউ")
            else -> emptyList()
        }
        else -> emptyList()
    }
}

@Composable
private fun AudioPlayerBottomBar(
    surahNameBn: String,
    ayahNumber: Int,
    totalAyahs: Int,
    isPlaying: Boolean,
    isBuffering: Boolean,
    errorMessageBn: String? = null,
    autoAdvance: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleAutoAdvance: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            if (!errorMessageBn.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = errorMessageBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onPlayPause) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "পুনরায় চেষ্টা করুন",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "মিশারী রাশিদ আল-আফাসী",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$surahNameBn • আয়াত ${BengaliFormat.number(ayahNumber)} / ${BengaliFormat.number(totalAyahs)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Auto-advance indicator
                    Surface(
                        color = if (autoAdvance) SoftGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.clickable { onToggleAutoAdvance() }
                    ) {
                        Text(
                            text = if (autoAdvance) "ধারাবাহিক চালু" else "ধারাবাহিক বন্ধ",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (autoAdvance) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "প্লেয়ার বন্ধ করুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Player control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevious) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "আগের আয়াত",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(enabled = !isBuffering) { onPlayPause() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "বিরতি" else "চালান",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                IconButton(onClick = onNext) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "পরের আয়াত",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun SurahFooterNavigation(
    currentSurahNumber: Int,
    onNavigateSurah: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (currentSurahNumber > 1) {
            OutlinedButton(
                onClick = { onNavigateSurah(currentSurahNumber - 1) },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "পূর্ববর্তী সূরা",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        } else {
            Spacer(modifier = Modifier.width(1.dp))
        }

        if (currentSurahNumber < 114) {
            OutlinedButton(
                onClick = { onNavigateSurah(currentSurahNumber + 1) },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = "পরবর্তী সূরা",
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun GoToSurahAyahDialog(
    allSurahs: List<SurahMeta>,
    initialSurahNumber: Int,
    initialAyahNumber: Int,
    arabicFontStyleId: String = QuranArabicScriptStyle.INDOPAK.id,
    onDismiss: () -> Unit,
    onNavigate: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSurah by remember {
        mutableStateOf(allSurahs.firstOrNull { it.number == initialSurahNumber } ?: allSurahs.first())
    }
    var ayahInputText by remember { mutableStateOf(initialAyahNumber.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val filteredSurahs = remember(searchQuery, allSurahs) {
        if (searchQuery.isBlank()) allSurahs
        else {
            val q = searchQuery.trim().lowercase()
            allSurahs.filter {
                it.number.toString().contains(q) ||
                BengaliFormat.number(it.number).contains(q) ||
                it.nameBn.lowercase().contains(q) ||
                it.nameEn.lowercase().contains(q) ||
                it.transliterationBn.lowercase().contains(q) ||
                it.nameAr.contains(q)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "সূরা ও আয়াত নির্বাচন",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "সূরা খুঁজুন (নাম বা নম্বর দিয়ে):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("যেমন: বাকারা, ২, বা ইয়াসীন") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Scrollable Surah list preview (compact height)
                Text(
                    text = "নির্বাচিত: ${selectedSurah.number}. ${selectedSurah.nameBn} (${selectedSurah.nameAr})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(4.dp)
                ) {
                    LazyColumn {
                        items(filteredSurahs.size) { idx ->
                            val s = filteredSurahs[idx]
                            val isSelected = s.number == selectedSurah.number
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedSurah = s
                                        ayahInputText = "1"
                                        errorMessage = null
                                    }
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${BengaliFormat.number(s.number)}. ${s.nameBn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = s.nameAr,
                                    style = arabicTextStyle(
                                        fontSize = 15.sp,
                                        styleId = arabicFontStyleId,
                                        lineHeightMultiplier = 1.9f
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "আয়াত নম্বর (১ থেকে ${BengaliFormat.number(selectedSurah.totalAyahs)}):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = ayahInputText,
                    onValueChange = {
                        ayahInputText = it
                        errorMessage = null
                    },
                    placeholder = { Text("১") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val ayahNum = ayahInputText.trim().toIntOrNull()
                    if (ayahNum == null || ayahNum < 1 || ayahNum > selectedSurah.totalAyahs) {
                        errorMessage = "দয়া করে ১ থেকে ${selectedSurah.totalAyahs}-এর মধ্যে সঠিক আয়াত নম্বর দিন।"
                    } else {
                        onNavigate(selectedSurah.number, ayahNum)
                    }
                }
            ) {
                Text("যাও", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
