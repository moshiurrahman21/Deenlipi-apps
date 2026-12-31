package com.iqra.deenlipi.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.QuranBookmarkEntity
import com.iqra.deenlipi.data.QuranDailyAyahProgressEntity
import com.iqra.deenlipi.data.QuranGoalEntity
import com.iqra.deenlipi.services.ActiveFocusStatus
import com.iqra.deenlipi.services.FocusCategory
import com.iqra.deenlipi.services.FocusSessionPhase
import com.iqra.deenlipi.services.FocusSessionStatus
import com.iqra.deenlipi.services.FocusTimerEngine
import com.iqra.deenlipi.services.FocusTimerSnapshot
import com.iqra.deenlipi.services.QuranDailyProgressSummary
import com.iqra.deenlipi.services.QuranProgressService
import com.iqra.deenlipi.ui.theme.DarkPrimaryGreen
import com.iqra.deenlipi.ui.theme.DarkSoftGold
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SoftGoldDark

@Composable
fun FocusSessionScreen(
    snapshot: FocusTimerSnapshot?,
    darkThemeEnabled: Boolean,
    quranBookmarks: List<QuranBookmarkEntity>,
    quranGoal: QuranGoalEntity,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onFinishEarly: () -> Unit,
    onFinalize: (status: String, reflectionNote: String) -> Unit,
    onToggleQuranBookmark: (surahNumber: Int, ayahNumber: Int, surahNameBn: String, note: String) -> Unit,
    onRecordQuranRead: (surahNumber: Int, ayahNumber: Int, surahNameBn: String, surahNameAr: String) -> Unit,
    onUpdateQuranDisplaySettings: (arabicFontSize: Float, bengaliFontSize: Float, showTranslation: Boolean) -> Unit,
    onBackToDashboard: () -> Unit,
    quranDailySummary: QuranDailyProgressSummary? = null,
    quranDailyProgressEntries: List<QuranDailyAyahProgressEntity> = emptyList(),
    pomodoroEnabled: Boolean = false,
    onSaveAndStartBreak: (reflectionNote: String) -> Unit = {},
    onExtendBreak: () -> Unit = {},
    onSkipOrFinishBreak: (startNextFocus: Boolean) -> Unit = {},
    arabicFontStyleId: String = com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle.INDOPAK.id,
    onSelectArabicFontStyle: (String) -> Unit = {},
    onPauseBackgroundAudio: () -> Unit = {},
    onOpenFullAudioLibrary: () -> Unit = {},
    isGlobalAudioPlaying: Boolean = false
) {
    val isDark = darkThemeEnabled
    val emeraldAccent = if (isDark) DarkPrimaryGreen else PrimaryGreen
    val goldAccent = if (isDark) DarkSoftGold else SoftGoldDark

    if (snapshot == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "কোনো চলমান ফোকাস সেশন নেই",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onBackToDashboard) {
                Text("ফোকাস ড্যাশবোর্ডে ফিরুন")
            }
        }
        return
    }

    val active = snapshot.activeSession
    val category = FocusCategory.fromId(active.category)
    val isBreakPhase = FocusSessionPhase.isBreak(active.sessionPhase)
    val isAwaitingCompletion = active.status == ActiveFocusStatus.AWAITING_COMPLETION || snapshot.hasReachedTarget
    val isPaused = active.status == ActiveFocusStatus.PAUSED

    var showQuranReader by rememberSaveable(active.sessionUuid) {
        mutableStateOf(!isBreakPhase && category == FocusCategory.QURAN)
    }
    var currentSurahNumber by rememberSaveable(active.sessionUuid) {
        mutableIntStateOf(active.relatedSurahNumber ?: 1)
    }
    var currentAyahNumber by rememberSaveable(active.sessionUuid) {
        mutableIntStateOf(active.relatedAyahNumber ?: 1)
    }
    var showCancelConfirmDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (!isBreakPhase && !isAwaitingCompletion && showQuranReader && category == FocusCategory.QURAN) {
            // Switch back from Quran Reader to Timer view first
            showQuranReader = false
        } else if (!isAwaitingCompletion) {
            // Safely keep running/paused session alive in background while navigating back
            onBackToDashboard()
        } else if (isBreakPhase) {
            onSkipOrFinishBreak(false)
        }
    }

    if (isBreakPhase) {
        FocusPomodoroBreakScreen(
            snapshot = snapshot,
            isAwaitingCompletion = isAwaitingCompletion,
            isPaused = isPaused,
            isDark = isDark,
            emeraldAccent = emeraldAccent,
            goldAccent = goldAccent,
            onPause = onPause,
            onResume = onResume,
            onExtendBreak = onExtendBreak,
            onSkipBreak = { onSkipOrFinishBreak(false) },
            onStartNextFocus = { onSkipOrFinishBreak(true) },
            onBackToDashboard = onBackToDashboard
        )
        return
    }

    if (isAwaitingCompletion) {
        FocusCompletionReflectionScreen(
            category = category,
            topicTitle = active.topicTitle,
            plannedMinutes = (snapshot.plannedSeconds / 60).coerceAtLeast(1),
            actualSeconds = if (snapshot.hasReachedTarget && active.status != ActiveFocusStatus.PAUSED) {
                snapshot.plannedSeconds
            } else {
                snapshot.elapsedSeconds
            },
            emeraldAccent = emeraldAccent,
            goldAccent = goldAccent,
            quranDailySummary = quranDailySummary,
            showStartBreakOption = pomodoroEnabled || active.pomodoroCycleCount > 0,
            onSaveWithNote = { note ->
                onFinalize(FocusSessionStatus.COMPLETED, note)
            },
            onFinishWithoutNote = {
                onFinalize(FocusSessionStatus.COMPLETED, "")
            },
            onSaveAndStartBreak = onSaveAndStartBreak
        )
        return
    }

    if (category == FocusCategory.QURAN && showQuranReader) {
        val todaySurahReadSet = remember(quranDailyProgressEntries, currentSurahNumber) {
            QuranProgressService.todayReadAyahsForSurah(
                entries = quranDailyProgressEntries,
                surahNumber = currentSurahNumber
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("quran_focus_reader_mode")
        ) {
            // Compact distraction-free top timer bar over authentic QuranReaderScreen
            Surface(
                color = if (isDark) Color(0xFF0A241B) else DeepEmerald,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = SoftGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = SoftGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = FocusTimerEngine.formatClockBn(snapshot.remainingSeconds),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = active.topicTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (quranDailySummary != null) {
                            Text(
                                text = "আজ ${BengaliFormat.number(quranDailySummary.completedAyahs)}/${BengaliFormat.number(quranDailySummary.targetAyahs)} আয়াত · বাকি ${BengaliFormat.number(quranDailySummary.remainingAyahs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = if (isPaused) onResume else onPause,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (isPaused) "পুনরায় শুরু" else "বিরতি",
                            tint = Color.White
                        )
                    }

                    TextButton(
                        onClick = { showQuranReader = false },
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("টাইমার", color = SoftGold, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                QuranReaderScreen(
                    surahNumber = currentSurahNumber,
                    initialAyahNumber = currentAyahNumber,
                    bookmarks = quranBookmarks,
                    goal = quranGoal,
                    onBack = { showQuranReader = false },
                    onNavigateSurah = { newSurah, newAyah ->
                        currentSurahNumber = newSurah
                        currentAyahNumber = newAyah
                    },
                    onToggleBookmark = onToggleQuranBookmark,
                    onRecordRead = onRecordQuranRead,
                    onUpdateDisplaySettings = onUpdateQuranDisplaySettings,
                    todayReadAyahNumbers = todaySurahReadSet,
                    arabicFontStyleId = arabicFontStyleId,
                    onSelectArabicFontStyle = onSelectArabicFontStyle,
                    onPauseBackgroundAudio = onPauseBackgroundAudio,
                    onOpenFullAudioLibrary = onOpenFullAudioLibrary,
                    isGlobalAudioPlaying = isGlobalAudioPlaying
                )
            }
        }
        return
    }

    // Standard Distraction-Free Focus Timer Screen
    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.progressFraction,
        animationSpec = tween(durationMillis = 450),
        label = "focus_ring_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("focus_timer_screen")
    ) {
        // Minimal Header
        Surface(
            color = if (isDark) Color(0xFF0A241B) else DeepEmerald,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToDashboard,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ড্যাশবোর্ডে ফিরুন",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.titleBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = active.topicTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (isPaused) "বিরতিতে" else "চলমান",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SoftGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Interactive Circular Focus Ring (tap circle to Pause / Resume)
            Box(
                modifier = Modifier.size(248.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape)
                        .clickable { if (isPaused) onResume() else onPause() }
                        .testTag("focus_timer_ring_toggle")
                )
                val trackColor = if (isDark) Color(0xFF203C31) else Color(0xFFDCE8DF)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 14.dp.toPx()
                    val pad = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (isPaused) goldAccent else emeraldAccent,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isPaused) "বিরতিতে" else "মনোযোগ",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isPaused) goldAccent else emeraldAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = FocusTimerEngine.formatClockBn(snapshot.remainingSeconds),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.testTag("focus_timer_countdown")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${FocusTimerEngine.formatDurationFromSecondsBn(snapshot.elapsedSeconds)} অতিবাহিত",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Icon(
                        imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = null,
                        tint = if (isPaused) goldAccent else emeraldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (category == FocusCategory.QURAN) {
                OutlinedButton(
                    onClick = { showQuranReader = true },
                    border = BorderStroke(1.dp, goldAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = goldAccent
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "মনোযোগী কুরআন পাঠ খুলুন",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Primary Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = if (isPaused) onResume else onPause,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPaused) emeraldAccent else goldAccent,
                            contentColor = if (isPaused) MaterialTheme.colorScheme.onPrimary else DeepEmerald
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("focus_pause_resume_button")
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPaused) "পুনরায় শুরু" else "বিরতি",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onFinishEarly,
                        border = BorderStroke(1.dp, emeraldAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("focus_finish_early_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = emeraldAccent
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "সমাপ্ত করুন",
                            fontWeight = FontWeight.Bold,
                            color = emeraldAccent
                        )
                    }
                }

                TextButton(
                    onClick = { showCancelConfirmDialog = true },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("focus_cancel_session_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "সেশন বাতিল করুন",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showCancelConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showCancelConfirmDialog = false },
            title = { Text("ফোকাস সেশন বাতিল করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "এতে কোনো সমস্যা নেই — কাজ বা প্রয়োজনের কারণে বিরতি হতেই পারে। বাতিল করা সেশন আপনার সম্পন্ন-পরিসংখ্যানে গণনা করা হবে না।",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelConfirmDialog = false
                        onFinalize(FocusSessionStatus.CANCELLED, "")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                ) {
                    Text("হ্যাঁ, বাতিল করুন", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirmDialog = false }) {
                    Text("চালিয়ে যান", fontWeight = FontWeight.Bold, color = emeraldAccent)
                }
            }
        )
    }
}

@Composable
private fun FocusPomodoroBreakScreen(
    snapshot: FocusTimerSnapshot,
    isAwaitingCompletion: Boolean,
    isPaused: Boolean,
    isDark: Boolean,
    emeraldAccent: Color,
    goldAccent: Color,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onExtendBreak: () -> Unit,
    onSkipBreak: () -> Unit,
    onStartNextFocus: () -> Unit,
    onBackToDashboard: () -> Unit
) {
    val active = snapshot.activeSession
    val isLongBreak = active.sessionPhase == FocusSessionPhase.LONG_BREAK
    val breakTitle = if (isLongBreak) "দীর্ঘ শান্তির বিরতি" else "সংক্ষিপ্ত বিরতি"
    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.progressFraction,
        animationSpec = tween(durationMillis = 450),
        label = "break_ring_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("focus_break_screen")
    ) {
        Surface(
            color = if (isDark) Color(0xFF0E2C22) else DeepEmerald,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToDashboard,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ড্যাশবোর্ডে ফিরুন",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = breakTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (active.pomodoroCycleCount > 0) {
                        Text(
                            text = "পোমোডোরো পর্ব ${BengaliFormat.number(active.pomodoroCycleCount)} পরবর্তী বিশ্রাম",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGold
                        )
                    }
                }
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = when {
                            isAwaitingCompletion -> "সম্পন্ন"
                            isPaused -> "থামানো"
                            else -> "বিরতি"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SoftGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isAwaitingCompletion) {
                    "বিরতির সময় শেষ হয়েছে। চাইলে পরবর্তী ফোকাস শুরু করুন বা আরও কিছুক্ষণ বিশ্রাম নিন।"
                } else {
                    "চোখ, দেহ ও মনকে প্রশান্তি দিন — বিরতির সময় ফোকাস পরিসংখ্যানে গণনা হয় না।"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = if (isDark) Color(0xFF1F382F) else Color(0xFFD9EAE3)
                val breakArcColor = if (isAwaitingCompletion) goldAccent else Color(0xFF2E8B7A)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 12.dp.toPx()
                    val pad = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = breakArcColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isAwaitingCompletion) "বিরতি সম্পন্ন" else "বিশ্রামের সময়",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = FocusTimerEngine.formatClockBn(snapshot.remainingSeconds),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.testTag("break_timer_countdown")
                    )
                }
            }

            // Break Actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isAwaitingCompletion) {
                    Button(
                        onClick = onStartNextFocus,
                        colors = ButtonDefaults.buttonColors(containerColor = emeraldAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("break_start_next_focus_button")
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("পরবর্তী ফোকাস শুরু করুন", fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExtendBreak,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("break_extend_button")
                        ) {
                            Text("+৫ মি. বাড়ান", fontWeight = FontWeight.SemiBold, color = emeraldAccent)
                        }
                        OutlinedButton(
                            onClick = onSkipBreak,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("break_finish_return_button")
                        ) {
                            Text("ফিরে যান", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = if (isPaused) onResume else onPause,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPaused) emeraldAccent else goldAccent,
                                contentColor = if (isPaused) Color.White else DeepEmerald
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 50.dp)
                                .testTag("break_pause_resume_button")
                        ) {
                            Icon(
                                imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isPaused) "চালু করুন" else "বিরতি থামান", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onExtendBreak,
                            border = BorderStroke(1.dp, emeraldAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 50.dp)
                                .testTag("break_extend_button")
                        ) {
                            Text("+৫ মি.", fontWeight = FontWeight.Bold, color = emeraldAccent)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onStartNextFocus,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("break_start_next_focus_button")
                        ) {
                            Text("সরাসরি পরবর্তী ফোকাস", fontWeight = FontWeight.SemiBold, color = emeraldAccent)
                        }
                        TextButton(
                            onClick = onSkipBreak,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("break_skip_button")
                        ) {
                            Text("বিরতি বাদ দিন", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Healthy & Respectful Suggestions (Optional spiritual note, never forced)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "স্বাস্থ্যকর বিরতির পরামর্শ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FocusTimerEngine.breakSuggestions.forEach { item ->
                        Column {
                            Text(
                                text = "• ${item.titleBn}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = emeraldAccent
                            )
                            Text(
                                text = item.detailBn,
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

@Composable
private fun FocusCompletionReflectionScreen(
    category: FocusCategory,
    topicTitle: String,
    plannedMinutes: Int,
    actualSeconds: Int,
    emeraldAccent: Color,
    goldAccent: Color,
    quranDailySummary: QuranDailyProgressSummary? = null,
    showStartBreakOption: Boolean = false,
    onSaveWithNote: (String) -> Unit,
    onFinishWithoutNote: () -> Unit,
    onSaveAndStartBreak: (String) -> Unit = {}
) {
    var noteText by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag("focus_completion_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
            border = BorderStroke(1.5.dp, goldAccent.copy(alpha = 0.6f)),
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "সম্পন্ন",
                    tint = emeraldAccent,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "আলহামদুলিল্লাহ, ফোকাস সম্পন্ন হয়েছে",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "সময়কে কল্যাণকর কাজে ব্যয় করার চেষ্টা প্রশংসনীয়।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FocusDetailRow("ক্যাটাগরি", category.titleBn, emeraldAccent)
                if (topicTitle.isNotBlank()) {
                    FocusDetailRow("বিষয়", topicTitle, MaterialTheme.colorScheme.onSurface)
                }
                FocusDetailRow("পরিকল্পিত সময়", "${BengaliFormat.number(plannedMinutes)} মি.", MaterialTheme.colorScheme.onSurface)
                FocusDetailRow("প্রকৃত মনোযোগ", FocusTimerEngine.formatDurationFromSecondsBn(actualSeconds), emeraldAccent)
                if (category == FocusCategory.QURAN && quranDailySummary != null) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    FocusDetailRow(
                        "আজকের কুরআন পাঠ",
                        "${BengaliFormat.number(quranDailySummary.completedAyahs)} / ${BengaliFormat.number(quranDailySummary.targetAyahs)} আয়াত",
                        goldAccent
                    )
                    Text(
                        text = "তিলাওয়াতকৃত আয়াত ও ফোকাস সময় পৃথকভাবে সংরক্ষিত হয়।",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FocusDetailRow("অবস্থা", "সম্পন্ন", emeraldAccent)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "আপনি কী সম্পন্ন করেছেন?",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = noteText,
            onValueChange = { if (it.length <= 500) noteText = it },
            placeholder = { Text("সংক্ষিপ্ত নোট লিখুন (ঐচ্ছিক)...") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("focus_completion_note_input")
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { onSaveWithNote(noteText) },
            colors = ButtonDefaults.buttonColors(containerColor = emeraldAccent),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .testTag("focus_save_session_button")
        ) {
            Text(
                text = "নোটসহ সংরক্ষণ করুন",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        if (showStartBreakOption) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onSaveAndStartBreak(noteText) },
                border = BorderStroke(1.dp, goldAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("focus_save_and_break_button")
            ) {
                Text(
                    text = "সংরক্ষণ করে বিরতি নিন",
                    fontWeight = FontWeight.Bold,
                    color = emeraldAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onFinishWithoutNote,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("focus_finish_without_note_button")
        ) {
            Text(
                text = "নোট ছাড়া শেষ করুন",
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun FocusDetailRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

