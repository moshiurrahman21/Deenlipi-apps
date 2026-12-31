package com.iqra.deenlipi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.MorningEveningAdhkarLogEntity
import com.iqra.deenlipi.services.AfterPrayerAmalService
import com.iqra.deenlipi.services.AmalAvailabilityService
import com.iqra.deenlipi.services.MorningEveningAdhkarItem
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.arabicTextStyle

@Composable
fun MorningEveningAdhkarScreen(
    initialPeriod: String = "MORNING", // "MORNING", "EVENING", or "AFTER_PRAYER"
    todayDate: String = BengaliFormat.todayDateKey(),
    adhkarLogs: List<MorningEveningAdhkarLogEntity>,
    arabicFontStyleId: String = "INDOPAK",
    nowMillis: Long = System.currentTimeMillis(),
    onToggleAdhkar: (date: String, period: String, adhkarId: String, completed: Boolean) -> Unit,
    onBack: () -> Unit = {},
    embeddedMode: Boolean = false
) {
    var selectedTab by remember(initialPeriod) {
        mutableIntStateOf(
            when (initialPeriod) {
                "EVENING" -> 1
                "AFTER_PRAYER" -> 2
                else -> 0
            }
        )
    }

    val currentPeriod = when (selectedTab) {
        1 -> "EVENING"
        2 -> "AFTER_PRAYER"
        else -> "MORNING"
    }

    var selectedAfterPrayerWaqt by remember { mutableStateOf("dhuhr") }

    val afterPrayerItems = remember(selectedAfterPrayerWaqt) {
        val raw = if (selectedAfterPrayerWaqt == "all") {
            AfterPrayerAmalService.verifiedAmalList
        } else {
            AfterPrayerAmalService.amalsForPrayer(selectedAfterPrayerWaqt)
        }
        raw.map { amal ->
            MorningEveningAdhkarItem(
                id = amal.id,
                period = "AFTER_PRAYER",
                titleBn = amal.titleBn,
                arabicText = amal.arabicText,
                pronunciationBn = amal.pronunciationBn,
                meaningBn = amal.meaningBn,
                count = AfterPrayerAmalService.getTargetCountForPrayer(amal.id, selectedAfterPrayerWaqt),
                reference = amal.reference,
                benefitBn = amal.benefitBn
            )
        }
    }

    val items: List<MorningEveningAdhkarItem> = when (selectedTab) {
        1 -> AfterPrayerAmalService.eveningAdhkarShortcuts
        2 -> afterPrayerItems
        else -> AfterPrayerAmalService.morningAdhkarShortcuts
    }

    val availability = when (selectedTab) {
        0 -> AmalAvailabilityService.isMorningAdhkarAvailable(nowMillis)
        1 -> AmalAvailabilityService.isEveningAdhkarAvailable(nowMillis)
        else -> AmalAvailabilityService.AvailabilityResult(isAvailable = true)
    }

    // Expandable List View state: first item starts expanded for instant reading & counter access
    var expandedItemId by remember(selectedTab, items) {
        mutableStateOf(items.firstOrNull()?.id)
    }
    val inlineTapCounts = remember { mutableStateMapOf<String, Int>() }

    val completedCount = items.count { item ->
        adhkarLogs.any { it.date == todayDate && it.period == currentPeriod && it.adhkarId == item.id && it.completed }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- Top Bar ---
        Surface(
            color = if (embeddedMode) MaterialTheme.colorScheme.surface else DeepEmerald,
            shadowElevation = if (embeddedMode) 0.dp else 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!embeddedMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "ফিরে যান",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "সকাল-সন্ধ্যা ও নামাজের আমল",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = BengaliFormat.formatReadableDateBn(todayDate),
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftGold
                            )
                        }
                    }
                }

                // 3-Tab Unified Adhkar Header: সকাল · সন্ধ্যা · নামাজের পর
                val tabLabels = listOf("সকাল", "সন্ধ্যা", "নামাজের পর")
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = if (embeddedMode) MaterialTheme.colorScheme.surface else DeepEmerald,
                    contentColor = if (embeddedMode) MaterialTheme.colorScheme.primary else SoftGold,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = if (embeddedMode) MaterialTheme.colorScheme.primary else SoftGold,
                            height = 3.dp
                        )
                    }
                ) {
                    tabLabels.forEachIndexed { idx, label ->
                        val selected = selectedTab == idx
                        Tab(
                            selected = selected,
                            onClick = { selectedTab = idx },
                            modifier = Modifier.testTag("adhkar_tab_$idx"),
                            text = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (embeddedMode) {
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        if (selected) SoftGold else Color.White.copy(alpha = 0.72f)
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }

        // --- Scrollable Expandable List View ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Availability Banner (Morning / Evening window guidance)
            if (!availability.isAvailable) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = availability.reasonBn ?: AmalAvailabilityService.UNAVAILABLE_MESSAGE_BN,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            availability.availableWindowBn?.let { window ->
                                Text(
                                    text = "আমলের সময়: $window",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Waqt Selector Chips for Post-Prayer Amal (Dhuhr / Asr / Isha / All — Fajr & Maghrib are in Morning/Evening)
            if (selectedTab == 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "dhuhr" to "যোহর",
                        "asr" to "আসর",
                        "isha" to "ইশা",
                        "all" to "সব ওয়াক্ত"
                    ).forEach { (wKey, wLabel) ->
                        val active = selectedAfterPrayerWaqt == wKey
                        Surface(
                            onClick = { selectedAfterPrayerWaqt = wKey },
                            shape = RoundedCornerShape(99.dp),
                            color = if (active) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("adhkar_after_waqt_$wKey")
                        ) {
                            Text(
                                text = wLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
            }

            // Compact Progress Header
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (selectedTab) {
                            1 -> "সন্ধ্যার আযকার"
                            2 -> "ফরজ নামাজের পরের সুন্নাহ আমল"
                            else -> "সকালের আযকার"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = PrimaryGreen.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "সম্পন্ন ${BengaliFormat.number(completedCount)}/${BengaliFormat.number(items.size)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Clean Expandable List View Items
            items.forEachIndexed { index, item ->
                val isCompleted = adhkarLogs.any {
                    it.date == todayDate && it.period == currentPeriod && it.adhkarId == item.id && it.completed
                }
                val isExpanded = expandedItemId == item.id
                val targetCount = item.count.coerceAtLeast(1)
                val currentTap = if (isCompleted) targetCount else (inlineTapCounts["${currentPeriod}_${item.id}"] ?: 0)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("adhkar_list_item_${item.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCompleted) {
                            PrimaryGreen.copy(alpha = 0.06f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isExpanded) 1.2.dp else 0.8.dp,
                        color = when {
                            isCompleted -> PrimaryGreen.copy(alpha = 0.55f)
                            isExpanded -> SoftGold.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 2.dp else 0.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Compact Expandable Row Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedItemId = if (isExpanded) null else item.id
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // 1-Tap Completion Check Circle
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCompleted) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable {
                                        if (!isCompleted) {
                                            inlineTapCounts["${currentPeriod}_${item.id}"] = targetCount
                                            onToggleAdhkar(todayDate, currentPeriod, item.id, true)
                                        } else {
                                            inlineTapCounts["${currentPeriod}_${item.id}"] = 0
                                            onToggleAdhkar(todayDate, currentPeriod, item.id, false)
                                        }
                                    }
                                    .testTag("adhkar_check_${item.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "সম্পন্ন",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = BengaliFormat.number(index + 1),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.titleBn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = if (isExpanded) 2 else 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isCompleted) {
                                        "সম্পন্ন হয়েছে ✓ · ${BengaliFormat.number(targetCount)} বার"
                                    } else {
                                        "পড়ুন: ${BengaliFormat.number(targetCount)} বার · বিস্তারিত দেখতে ট্যাপ করুন"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCompleted) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (isExpanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Smooth Downward Expandable Content
                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                // Arabic Text
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = item.arabicText,
                                        style = arabicTextStyle(
                                            styleId = arabicFontStyleId,
                                            fontSize = 22.sp
                                        ).copy(lineHeight = 36.sp),
                                        textAlign = TextAlign.End,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    )
                                }

                                // Pronunciation
                                Text(
                                    text = "উচ্চারণ: ${item.pronunciationBn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                // Meaning
                                Text(
                                    text = "অর্থ: ${item.meaningBn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Reference & Benefit
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "সূত্র: ${item.reference}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DeepEmerald
                                        )
                                        if (item.benefitBn.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = item.benefitBn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                // Inline Tap Counter (for multi-count adhkar)
                                if (targetCount > 1) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("adhkar_inline_counter_card")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    text = "জিকির গণনা",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "${BengaliFormat.number(currentTap)} / ${BengaliFormat.number(targetCount)}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.testTag("adhkar_inline_count_text")
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                IconButton(
                                                    onClick = {
                                                        inlineTapCounts["${currentPeriod}_${item.id}"] = 0
                                                        if (isCompleted) {
                                                            onToggleAdhkar(todayDate, currentPeriod, item.id, false)
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .testTag("adhkar_inline_reset_btn")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Refresh,
                                                        contentDescription = "রিসেট",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                FilledTonalButton(
                                                    onClick = {
                                                        val next = (currentTap + 1).coerceAtMost(targetCount)
                                                        inlineTapCounts["${currentPeriod}_${item.id}"] = next
                                                        if (next >= targetCount && !isCompleted) {
                                                            onToggleAdhkar(todayDate, currentPeriod, item.id, true)
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                    modifier = Modifier.testTag("adhkar_inline_tap_btn")
                                                ) {
                                                    Text(
                                                        text = "+১ গুনুন",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Complete / Undo Button
                                if (isCompleted) {
                                    OutlinedButton(
                                        onClick = {
                                            inlineTapCounts["${currentPeriod}_${item.id}"] = 0
                                            onToggleAdhkar(todayDate, currentPeriod, item.id, false)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("adhkar_toggle_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("সম্পন্ন হয়েছে ✓ (আনডু করুন)", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            inlineTapCounts["${currentPeriod}_${item.id}"] = targetCount
                                            onToggleAdhkar(todayDate, currentPeriod, item.id, true)
                                            // Smoothly auto-expand next incomplete item
                                            val nextItem = items.drop(index + 1).firstOrNull { cand ->
                                                adhkarLogs.none {
                                                    it.date == todayDate && it.period == currentPeriod && it.adhkarId == cand.id && it.completed
                                                }
                                            }
                                            if (nextItem != null) expandedItemId = nextItem.id
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("adhkar_toggle_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("সম্পন্ন চিহ্নিত করুন ✓", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
