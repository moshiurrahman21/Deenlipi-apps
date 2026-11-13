package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.BengaliFormat
import com.example.data.MorningEveningAdhkarLogEntity
import com.example.services.AfterPrayerAmalService
import com.example.services.AmalAvailabilityService
import com.example.services.MorningEveningAdhkarItem
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.QuranArabicFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.arabicTextStyle

@Composable
fun MorningEveningAdhkarScreen(
    initialPeriod: String = "MORNING", // "MORNING" or "EVENING"
    todayDate: String = BengaliFormat.todayDateKey(),
    adhkarLogs: List<MorningEveningAdhkarLogEntity>,
    arabicFontStyleId: String = "INDOPAK",
    nowMillis: Long = System.currentTimeMillis(),
    onToggleAdhkar: (date: String, period: String, adhkarId: String, completed: Boolean) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember {
        mutableIntStateOf(if (initialPeriod == "EVENING") 1 else 0)
    }

    val isMorning = selectedTab == 0
    val currentPeriod = if (isMorning) "MORNING" else "EVENING"
    val items = if (isMorning) {
        AfterPrayerAmalService.morningAdhkarShortcuts
    } else {
        AfterPrayerAmalService.eveningAdhkarShortcuts
    }

    val availability = if (isMorning) {
        AmalAvailabilityService.isMorningAdhkarAvailable(nowMillis)
    } else {
        AmalAvailabilityService.isEveningAdhkarAvailable(nowMillis)
    }

    var currentIndex by remember(selectedTab) { mutableIntStateOf(0) }
    val currentItem = items.getOrNull(currentIndex) ?: items.first()
    val inlineTapCounts = remember { mutableStateMapOf<String, Int>() }

    val completedCount = items.count { item ->
        adhkarLogs.any { it.date == todayDate && it.period == currentPeriod && it.adhkarId == item.id && it.completed }
    }

    val isCurrentCompleted = adhkarLogs.any {
        it.date == todayDate && it.period == currentPeriod && it.adhkarId == currentItem.id && it.completed
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- Top Bar ---
        Surface(
            color = DeepEmerald,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                            text = "সকাল ও সন্ধ্যার জিকির",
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

                // Tab Row
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = DeepEmerald,
                    contentColor = SoftGold,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = SoftGold,
                            height = 3.dp
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            selectedTab = 0
                            currentIndex = 0
                        },
                        text = {
                            Text(
                                text = "সকালের জিকির",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 0) SoftGold else Color.White.copy(alpha = 0.7f)
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            currentIndex = 0
                        },
                        text = {
                            Text(
                                text = "সন্ধ্যার জিকির",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 1) SoftGold else Color.White.copy(alpha = 0.7f)
                            )
                        }
                    )
                }
            }
        }

        // --- Body Content ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Availability Banner (When outside active window)
            if (!availability.isAvailable) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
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
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = availability.reasonBn ?: AmalAvailabilityService.UNAVAILABLE_MESSAGE_BN,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            availability.availableWindowBn?.let { window ->
                                Text(
                                    text = "আমলের সময়: $window",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Progress Summary & Index Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${BengaliFormat.number(items.size)} টির মধ্যে ${BengaliFormat.number(completedCount)} টি সম্পন্ন",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryGreen
                )
                Text(
                    text = "${BengaliFormat.number(currentIndex + 1)} / ${BengaliFormat.number(items.size)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Previous Amal Preview (if currentIndex > 0)
            if (currentIndex > 0) {
                val prevItem = items[currentIndex - 1]
                val prevCompleted = adhkarLogs.any {
                    it.date == todayDate && it.period == currentPeriod && it.adhkarId == prevItem.id && it.completed
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable { currentIndex -= 1 },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NavigateBefore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "পূর্ববর্তী: ${prevItem.titleBn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (prevCompleted) {
                            Text(
                                text = "✓ সম্পন্ন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // --- Current Active Adhkar Card ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (isCurrentCompleted) 1.5.dp else 1.dp,
                    color = if (isCurrentCompleted) SoftGold else MaterialTheme.colorScheme.outlineVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    // Header: Title & Count Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentItem.titleBn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = if (isCurrentCompleted) MaterialTheme.colorScheme.primary else SoftGold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "টার্গেট: ${BengaliFormat.number(currentItem.count)} বার",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrentCompleted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Arabic Text (Authentic Uthmani/Naskh with explicit RTL & >=1.95x line-height)
                    Text(
                        text = currentItem.arabicText,
                        style = arabicTextStyle(
                            fontSize = 25.sp,
                            styleId = arabicFontStyleId,
                            lineHeightMultiplier = 1.95f
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Right,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Pronunciation
                    Text(
                        text = "উচ্চারণ:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = currentItem.pronunciationBn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Meaning
                    Text(
                        text = "অর্থ:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = currentItem.meaningBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Reference & Benefit
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "সূত্র: ${currentItem.reference}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = SoftGold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = currentItem.benefitBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val targetCount = currentItem.count
                    val currentTap = if (isCurrentCompleted) targetCount else (inlineTapCounts[currentItem.id] ?: 0)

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
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "জিকির কাউন্টার",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${BengaliFormat.number(currentTap)} / ${BengaliFormat.number(targetCount)} বার",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("adhkar_inline_count_text")
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (currentTap > 0 && !isCurrentCompleted) {
                                        IconButton(
                                            onClick = {
                                                inlineTapCounts[currentItem.id] = 0
                                            },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .testTag("adhkar_inline_reset_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "রিসেট",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }

                                    FilledTonalButton(
                                        onClick = {
                                            if (availability.isAvailable) {
                                                val next = currentTap + 1
                                                if (next >= targetCount) {
                                                    inlineTapCounts[currentItem.id] = targetCount
                                                    if (!isCurrentCompleted) {
                                                        onToggleAdhkar(todayDate, currentPeriod, currentItem.id, true)
                                                    }
                                                } else {
                                                    inlineTapCounts[currentItem.id] = next
                                                }
                                            }
                                        },
                                        enabled = availability.isAvailable && !isCurrentCompleted,
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = SoftGold,
                                            contentColor = DeepEmerald
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("adhkar_inline_tap_btn")
                                    ) {
                                        Text(
                                            text = if (currentTap >= targetCount || isCurrentCompleted) "✓ সম্পন্ন" else "+১ গণনা",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Completion Action Button
                    Button(
                        onClick = {
                            if (availability.isAvailable) {
                                onToggleAdhkar(todayDate, currentPeriod, currentItem.id, !isCurrentCompleted)
                            }
                        },
                        enabled = availability.isAvailable,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCurrentCompleted) MaterialTheme.colorScheme.primary else DeepEmerald,
                            contentColor = if (isCurrentCompleted) MaterialTheme.colorScheme.onPrimary else Color.White,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("adhkar_toggle_button")
                    ) {
                        if (isCurrentCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "সম্পন্ন হয়েছে (বাতিল করতে চাপুন)",
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = if (availability.isAvailable) "সম্পন্ন করুন" else "সময় হলে সম্পন্ন করতে পারবেন",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Next Amal Preview ("পরবর্তী আমল প্রিভিউ")
            if (currentIndex + 1 < items.size) {
                val nextItem = items[currentIndex + 1]
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { currentIndex += 1 },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "পরবর্তী আমল প্রিভিউ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SoftGold
                            )
                            Text(
                                text = nextItem.titleBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.NavigateNext,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Buttons (Previous / Next)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex -= 1 },
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("adhkar_nav_prev_btn")
                ) {
                    Icon(imageVector = Icons.Default.NavigateBefore, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("পূর্ববর্তী")
                }

                Button(
                    onClick = {
                        if (currentIndex + 1 < items.size) {
                            currentIndex += 1
                        }
                    },
                    enabled = currentIndex + 1 < items.size,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("adhkar_nav_next_btn")
                ) {
                    Text("পরবর্তী")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(imageVector = Icons.Default.NavigateNext, contentDescription = null)
                }
            }
        }
    }
}
