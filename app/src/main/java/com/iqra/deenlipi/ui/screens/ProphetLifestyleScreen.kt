package com.iqra.deenlipi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.LifestyleTimeSegment
import com.iqra.deenlipi.services.ProphetLifestyleService
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import kotlinx.coroutines.launch

private data class SegmentVisualStyle(
    val shortTitleBn: String,
    val emoji: String,
    val accent: Color,
    val icon: ImageVector
)

private fun segmentStyle(segment: LifestyleTimeSegment): SegmentVisualStyle = when (segment.id) {
    "late_night_tahajjud" -> SegmentVisualStyle(
        shortTitleBn = "তাহাজ্জুদ ও ভোর",
        emoji = "🌙",
        accent = Color(0xFF4F46E5),
        icon = Icons.Default.NightsStay
    )
    "fajr_and_morning" -> SegmentVisualStyle(
        shortTitleBn = "ফজর ও সকাল",
        emoji = "🌅",
        accent = Color(0xFF0D9488),
        icon = Icons.Default.WbSunny
    )
    "day_community_and_work" -> SegmentVisualStyle(
        shortTitleBn = "দাওয়াত ও পরিবার",
        emoji = "☀️",
        accent = Color(0xFFD97706),
        icon = Icons.Default.WbSunny
    )
    "midday_to_afternoon" -> SegmentVisualStyle(
        shortTitleBn = "জোহর ও আসর",
        emoji = "🌤️",
        accent = Color(0xFF047857),
        icon = Icons.Default.Schedule
    )
    else -> SegmentVisualStyle(
        shortTitleBn = "সন্ধ্যা ও শয়ন",
        emoji = "✨",
        accent = Color(0xFF7C3AED),
        icon = Icons.Default.NightsStay
    )
}

private fun checklistPeriodColor(periodLabelBn: String): Color = when {
    periodLabelBn.contains("ভোর") || periodLabelBn.contains("সকাল") -> Color(0xFF0D9488)
    periodLabelBn.contains("দুপুর") || periodLabelBn.contains("বিকেল") -> Color(0xFFD97706)
    periodLabelBn.contains("সন্ধ্যা") || periodLabelBn.contains("রাত") -> Color(0xFF6D28D9)
    else -> Color(0xFF047857)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProphetLifestyleScreen(
    todayDateKey: String,
    showTopBar: Boolean = true,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val segments = ProphetLifestyleService.lifestyleSegments

    var refreshTrigger by remember { mutableIntStateOf(0) }
    var expandedSegmentId by remember { mutableStateOf<String?>(segments.firstOrNull()?.id) }
    var isChecklistExpanded by remember { mutableStateOf(true) }

    val completedSunnahCount = remember(refreshTrigger, todayDateKey) {
        ProphetLifestyleService.getCompletedCount(context, todayDateKey)
    }
    val totalSunnahCount = ProphetLifestyleService.dailySunnahChecklist.size
    val progressFraction = (completedSunnahCount.toFloat() / totalSunnahCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val completionPercent = (progressFraction * 100f).toInt()

    // Segment cards start at index 4 inside the LazyColumn (Hero=0, Strip=1, Checklist=2, SectionHeader=3)
    val segmentListStartIndex = 4

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("prophet_lifestyle_screen")
    ) {
        if (showTopBar) {
            TopAppBar(
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        text = "সীরাত ও ২৪ ঘণ্টার সুন্নত",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("prophet_lifestyle_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .testTag("prophet_lifestyle_list"),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Item 0: Hero Banner with Live Sunnah Completion Seal
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.55f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF06231B), Color(0xFF0E4A39))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = SoftGold.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = SoftGold,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "সীরাত ও সুন্নাহ • ২৪ ঘণ্টা",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SoftGold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${BengaliFormat.number(completedSunnahCount)}/${BengaliFormat.number(totalSunnahCount)}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SoftGold
                                        )
                                        Text(
                                            text = "আজকের সুন্নাহ",
                                            fontSize = 9.sp,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(SoftGold)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "“নিশ্চয় তোমাদের জন্য আল্লাহর রাসূলের মধ্যে রয়েছে উত্তম আদর্শ।”",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "— সূরা আল-আহযাব: ২১ • ভোরের তাহাজ্জুদ থেকে রাতের শয়ন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftGold.copy(alpha = 0.92f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Item 1: Interactive 24-Hour Quick Period Navigation Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "দৈনিক ৫টি প্রহরের সুন্নাহ সূচি",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(segments) { idx, seg ->
                            val visual = segmentStyle(seg)
                            val isSelected = expandedSegmentId == seg.id
                            val bg by animateColorAsState(
                                targetValue = if (isSelected) visual.accent else MaterialTheme.colorScheme.surface,
                                animationSpec = tween(220),
                                label = "period_pill_bg"
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bg,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) visual.accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier
                                    .clickable {
                                        expandedSegmentId = seg.id
                                        scope.launch {
                                            listState.animateScrollToItem(segmentListStartIndex + idx)
                                        }
                                    }
                                    .testTag("lifestyle_period_chip_${seg.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = visual.emoji, fontSize = 14.sp)
                                    Column {
                                        Text(
                                            text = visual.shortTitleBn,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "${BengaliFormat.number(seg.practices.size)} আমল",
                                            fontSize = 9.sp,
                                            color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Item 2: Elevated Daily Sunnah Completion Checklist Scorecard
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_sunnah_checklist_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isChecklistExpanded = !isChecklistExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = PrimaryGreen.copy(alpha = 0.14f),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "আজকের সুন্নাহ আমল চেকলিস্ট",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${BengaliFormat.number(completedSunnahCount)}/${BengaliFormat.number(totalSunnahCount)} সম্পন্ন • সহীহ হাদিসভিত্তিক",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (completedSunnahCount == totalSunnahCount) PrimaryGreen else MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${BengaliFormat.number(completionPercent)}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (completedSunnahCount == totalSunnahCount) Color.White else PrimaryGreen,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Icon(
                                    imageVector = if (isChecklistExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isChecklistExpanded) "সংকুচিত করুন" else "প্রসারিত করুন",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = if (completedSunnahCount == totalSunnahCount) SoftGold else PrimaryGreen,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        AnimatedVisibility(visible = isChecklistExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                if (completedSunnahCount == totalSunnahCount && totalSunnahCount > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = PrimaryGreen.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "✨ মাশাআল্লাহ! আজকের সবগুলো সুন্নাহ আমল সম্পন্ন হয়েছে",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                ProphetLifestyleService.dailySunnahChecklist.forEach { item ->
                                    val isChecked = ProphetLifestyleService.isSunnahChecked(context, todayDateKey, item.id)
                                    val periodColor = checklistPeriodColor(item.periodLabelBn)
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isChecked) {
                                            PrimaryGreen.copy(alpha = 0.11f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (isChecked) PrimaryGreen.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                ProphetLifestyleService.toggleSunnah(context, todayDateKey, item.id)
                                                refreshTrigger++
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
                                                color = if (isChecked) PrimaryGreen else MaterialTheme.colorScheme.surface,
                                                border = if (isChecked) null else BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                if (isChecked) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = item.titleBn,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = periodColor.copy(alpha = 0.14f)
                                                    ) {
                                                        Text(
                                                            text = item.periodLabelBn,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = periodColor,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = item.hadithCitationBn,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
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

            // Item 3: Section Heading for 24-Hour Prophetic Timeline
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "রাসূলুল্লাহ ﷺ-এর ২৪ ঘণ্টার সময় বিভাজন",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "প্রতিটি প্রহর স্পর্শ করে সীরাত ও সহীহ হাদিসভিত্তিক সুন্নাহ জানুন",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Items 4+: Timeline-Connected Color-Coded Segment Cards
            itemsIndexed(segments, key = { _, seg -> seg.id }) { idx, segment ->
                val isExpanded = expandedSegmentId == segment.id
                val visual = segmentStyle(segment)
                val accentColor = visual.accent

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lifestyle_segment_${segment.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (isExpanded) 1.4.dp else 1.dp,
                        color = if (isExpanded) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 3.dp else 0.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedSegmentId = if (isExpanded) null else segment.id
                                }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Period Numbered + Icon Timeline Node
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isExpanded) accentColor else accentColor.copy(alpha = 0.13f)
                                    )
                                    .border(
                                        1.dp,
                                        accentColor.copy(alpha = if (isExpanded) 0.8f else 0.3f),
                                        RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = visual.icon,
                                    contentDescription = null,
                                    tint = if (isExpanded) Color.White else accentColor,
                                    modifier = Modifier.size(23.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = accentColor.copy(alpha = 0.13f),
                                        shape = RoundedCornerShape(99.dp)
                                    ) {
                                        Text(
                                            text = "${BengaliFormat.number(idx + 1)}. ${segment.periodBn}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                                        shape = RoundedCornerShape(99.dp)
                                    ) {
                                        Text(
                                            text = "${BengaliFormat.number(segment.practices.size)} সুন্নাহ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = segment.titleBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = segment.approxTimeBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor
                                )
                                Text(
                                    text = segment.summaryBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(
                                onClick = { expandedSegmentId = if (isExpanded) null else segment.id }
                            ) {
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isExpanded) "সংকুচিত করুন" else "প্রসারিত করুন",
                                    tint = accentColor
                                )
                            }
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider(color = accentColor.copy(alpha = 0.22f))
                                segment.practices.forEachIndexed { pIndex, practice ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f),
                                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = accentColor.copy(alpha = 0.16f),
                                                    modifier = Modifier.size(22.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = BengaliFormat.number(pIndex + 1),
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = accentColor
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = practice.titleBn,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = accentColor.copy(alpha = 0.8f),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }

                                            Text(
                                                text = practice.descriptionBn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            if (!practice.arabicDuaText.isNullOrBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = SoftGold.copy(alpha = 0.12f),
                                                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.4f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(practice.arabicDuaText),
                                                        style = com.iqra.deenlipi.ui.theme.arabicTextStyle(
                                                            fontSize = 19.sp,
                                                            styleId = com.iqra.deenlipi.ui.theme.QuranArabicScriptStyle.INDOPAK.id,
                                                            lineHeightMultiplier = 1.9f
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        textAlign = TextAlign.End,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                                    )
                                                }
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = accentColor.copy(alpha = 0.12f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Verified,
                                                        contentDescription = null,
                                                        tint = accentColor,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = "সূত্র: ${practice.hadithSourceBn}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface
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

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
