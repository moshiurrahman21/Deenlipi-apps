package com.iqra.deenlipi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AcademyProgressEntity
import com.iqra.deenlipi.services.AcademyLesson
import com.iqra.deenlipi.services.AcademyUnit
import com.iqra.deenlipi.services.AcademyUserStats
import com.iqra.deenlipi.services.IslamicAcademyService
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.theme.CardWhite
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.OffWhite
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SoftGoldDark
import com.iqra.deenlipi.ui.theme.SupportAmber

enum class LessonVisualState {
    LOCKED,
    ACTIVE,
    COMPLETED,
    NEEDS_REVISION
}

@Composable
fun IslamicAcademyScreen(
    stats: AcademyUserStats,
    progressList: List<AcademyProgressEntity>,
    onOpenLesson: (lessonId: String) -> Unit,
    onBack: () -> Unit,
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {}
) {
    val allLessons = IslamicAcademyService.getAllLessons()
    val completedLessonIds = progressList.filter { it.isCompleted }.map { it.lessonId }.toSet()
    val progressMap = progressList.associateBy { it.lessonId }
    val now = System.currentTimeMillis()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("academy_screen")
    ) {
        // --- Top Bar ---
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("academy_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ফিরে যান",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ইসলামিক একাডেমি",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "সহজ ও আনন্দময় উপায়ে দ্বীন শিক্ষা",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // --- Content Roadmap ---
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("academy_roadmap_list"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                AcademyHeaderCard(stats = stats)
            }

            val isAcademyEmpty = progressList.isEmpty()
            if (hasSampleData || isAcademyEmpty) {
                item(key = "academy_sample_data_banner") {
                    SampleDataFeatureBanner(
                        feature = SampleDataFeature.ACADEMY,
                        hasSampleData = hasSampleData,
                        isFeatureEmpty = isAcademyEmpty,
                        sampleRecordCount = sampleRecordCount,
                        onLoadSampleData = onLoadSampleData,
                        onClearSampleData = onClearSampleData
                    )
                }
            }

            IslamicAcademyService.units.forEach { unit ->
                item(key = "unit_header_${unit.id}") {
                    val unitLessons = unit.lessons
                    val completedCount = unitLessons.count { completedLessonIds.contains(it.id) }
                    AcademyUnitHeader(
                        unit = unit,
                        completedCount = completedCount,
                        totalCount = unitLessons.size
                    )
                }

                unit.lessons.forEachIndexed { indexInUnit, lesson ->
                    item(key = "lesson_${lesson.id}") {
                        val progress = progressMap[lesson.id]
                        val isCompleted = progress?.isCompleted == true
                        val isNeedsRevision = isCompleted && progress.nextReviewAtMillis in 1..now

                        // Sequential unlocking logic:
                        // First lesson of unit 1 is always unlocked.
                        // For any other lesson, it is unlocked if the immediate previous lesson in allLessons is completed.
                        val lessonGlobalIndex = allLessons.indexOfFirst { it.id == lesson.id }
                        val isUnlocked = when {
                            lessonGlobalIndex <= 0 -> true
                            isCompleted -> true
                            progress?.isUnlocked == true -> true
                            else -> {
                                val prevLesson = allLessons.getOrNull(lessonGlobalIndex - 1)
                                prevLesson != null && completedLessonIds.contains(prevLesson.id)
                            }
                        }

                        val visualState = when {
                            isNeedsRevision -> LessonVisualState.NEEDS_REVISION
                            isCompleted -> LessonVisualState.COMPLETED
                            isUnlocked -> LessonVisualState.ACTIVE
                            else -> LessonVisualState.LOCKED
                        }

                        // Winding offset pattern (-36dp, 0dp, +36dp, 0dp)
                        val horizontalOffsetDp = when (indexInUnit % 4) {
                            0 -> (-36).dp
                            1 -> 0.dp
                            2 -> 36.dp
                            else -> 0.dp
                        }

                        AcademyLessonNodeItem(
                            lesson = lesson,
                            visualState = visualState,
                            scorePercent = progress?.scorePercent ?: 0,
                            offsetDp = horizontalOffsetDp,
                            onClick = {
                                if (isUnlocked) {
                                    onOpenLesson(lesson.id)
                                }
                            }
                        )
                    }
                }

                item(key = "unit_spacer_${unit.id}") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AcademyHeaderCard(stats: AcademyUserStats) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("academy_header_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DeepEmerald),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Academy Level badge
                val levelTitle = when {
                    stats.completedLessonsCount >= 7 -> "মুয়াল্লিম (উচ্চ স্তর)"
                    stats.completedLessonsCount >= 4 -> "মুতাআল্লিম (স্তর ২)"
                    stats.completedLessonsCount >= 1 -> "তালিবুল ইলম (স্তর ১)"
                    else -> "শিক্ষার্থী (সূচনা)"
                }
                Surface(
                    color = SoftGold.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("academy_level_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = levelTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SoftGold
                        )
                    }
                }

                // Total XP badge
                Surface(
                    color = CardWhite.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("academy_total_xp_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✨ ${BengaliFormat.number(stats.totalXp)} নূর XP",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = OffWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sub-badges row: Streak and Lessons completed
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("academy_streak_badge")
                ) {
                    Text(
                        text = "🔥 ${BengaliFormat.number(stats.currentStreakDays)} দিন স্ট্রিক",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OffWhite
                    )
                }

                Text(
                    text = "📚 ${BengaliFormat.number(stats.completedLessonsCount)}টি পাঠ সম্পন্ন",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OffWhite.copy(alpha = 0.9f)
                )
            }

            // Revision due badge (if applicable)
            if (stats.revisionDueCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = SupportAmber.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SupportAmber.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("academy_revision_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${BengaliFormat.number(stats.revisionDueCount)}টি পাঠের পুনরাবৃত্তি (রিভিশন) বাকি আছে",
                            style = MaterialTheme.typography.labelSmall,
                            color = OffWhite,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademyUnitHeader(
    unit: AcademyUnit,
    completedCount: Int,
    totalCount: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("academy_unit_header_${unit.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = unit.titleBn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${BengaliFormat.number(completedCount)}/${BengaliFormat.number(totalCount)} সম্পন্ন",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = unit.subtitleBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
            )
        }
    }
}

@Composable
private fun AcademyLessonNodeItem(
    lesson: AcademyLesson,
    visualState: LessonVisualState,
    scorePercent: Int,
    offsetDp: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .offset(x = offsetDp)
            .testTag("academy_lesson_node_${lesson.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Node circle button
        val backgroundColor = when (visualState) {
            LessonVisualState.COMPLETED -> DeepEmerald
            LessonVisualState.NEEDS_REVISION -> SupportAmber
            LessonVisualState.ACTIVE -> PrimaryGreen
            LessonVisualState.LOCKED -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        }

        val borderColor = when (visualState) {
            LessonVisualState.COMPLETED -> SoftGold
            LessonVisualState.NEEDS_REVISION -> SoftGold
            LessonVisualState.ACTIVE -> SoftGoldDark
            LessonVisualState.LOCKED -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        }

        val borderWidth = when (visualState) {
            LessonVisualState.ACTIVE -> 3.dp
            LessonVisualState.COMPLETED -> 2.dp
            LessonVisualState.NEEDS_REVISION -> 2.dp
            LessonVisualState.LOCKED -> 1.dp
        }

        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(backgroundColor)
                .border(borderWidth, borderColor, CircleShape)
                .clickable(enabled = visualState != LessonVisualState.LOCKED) { onClick() }
                .testTag("academy_lesson_node_btn_${lesson.id}"),
            contentAlignment = Alignment.Center
        ) {
            when (visualState) {
                LessonVisualState.COMPLETED -> {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "সম্পন্ন",
                        tint = SoftGold,
                        modifier = Modifier.size(32.dp)
                    )
                }
                LessonVisualState.NEEDS_REVISION -> {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "রিভিশন দিন",
                        tint = CardWhite,
                        modifier = Modifier.size(30.dp)
                    )
                }
                LessonVisualState.ACTIVE -> {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "শুরু করুন",
                        tint = CardWhite,
                        modifier = Modifier.size(34.dp)
                    )
                }
                LessonVisualState.LOCKED -> {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "লক করা",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Title and Reward
        Text(
            text = lesson.titleBn,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (visualState == LessonVisualState.ACTIVE) FontWeight.Bold else FontWeight.Medium,
            color = if (visualState == LessonVisualState.LOCKED) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(160.dp)
        )

        val badgeText = when (visualState) {
            LessonVisualState.COMPLETED -> "স্কোর: ${BengaliFormat.number(scorePercent)}%"
            LessonVisualState.NEEDS_REVISION -> "রিভিশন প্রয়োজন"
            LessonVisualState.ACTIVE -> "+${BengaliFormat.number(lesson.xpReward)} নূর XP"
            LessonVisualState.LOCKED -> "লক করা"
        }

        val badgeColor = when (visualState) {
            LessonVisualState.COMPLETED -> PrimaryGreen
            LessonVisualState.NEEDS_REVISION -> SupportAmber
            LessonVisualState.ACTIVE -> PrimaryGreen
            LessonVisualState.LOCKED -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        }

        Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = badgeColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

