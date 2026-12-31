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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.catalog.ProphetBranchType
import com.iqra.deenlipi.data.catalog.ProphetCatalog
import com.iqra.deenlipi.data.catalog.ProphetModel
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProphetsGenealogyScreen(
    showTopBar: Boolean = true,
    onStartProphetQuiz: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedBranch by remember { mutableStateOf<ProphetBranchType?>(null) }
    var selectedProphetForDetail by remember { mutableStateOf<ProphetModel?>(null) }

    val filteredProphets = remember(searchQuery, selectedBranch) {
        val cleanQuery = searchQuery.trim().replace("ূ", "ু").replace("ী", "ি")
        ProphetCatalog.prophets.filter { p ->
            val matchesBranch = selectedBranch == null || p.branchType == selectedBranch
            val cleanNameBn = p.nameBn.replace("ূ", "ু").replace("ী", "ি")
            val matchesQuery = searchQuery.isBlank() ||
                    cleanNameBn.contains(cleanQuery, ignoreCase = true) ||
                    p.nameBn.contains(searchQuery.trim(), ignoreCase = true) ||
                    p.nameAr.contains(searchQuery.trim(), ignoreCase = true) ||
                    p.titleBn.contains(searchQuery.trim(), ignoreCase = true)
            matchesBranch && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("prophets_genealogy_screen")
    ) {
        if (showTopBar) {
            TopAppBar(
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        text = "নবীদের সিলসিলা ও বংশলতিকা",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("prophets_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("prophets_genealogy_list"),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Hero Emerald Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(DeepEmerald, Color(0xFF0D6B41), Color(0xFF166534))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SoftGold.copy(alpha = 0.2f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = "🌳", fontSize = 22.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "নবীদের পবিত্র বংশলতিকা ও সিলসিলা",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "কুরআন ও নির্ভরযোগ্য সূত্রে বর্ণিত ২৫ জন মহান পয়গম্বরের সিলসিলা, ঐতিহাসিক বিবরণ ও শিক্ষা",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "২৫ জন রাসূল",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SoftGold.copy(alpha = 0.3f)
                            ) {
                                Text(
                                    text = "ইব্রাহিমী সিলসিলা ⭐",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (onStartProphetQuiz != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                onClick = onStartProphetQuiz,
                                shape = RoundedCornerShape(12.dp),
                                color = SoftGold,
                                modifier = Modifier.testTag("prophets_quiz_cta_btn")
                            ) {
                                Text(
                                    text = "নবীদের জীবনী নিয়ে কুইজ দিন →",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepEmerald,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Search Box
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("নবীর নাম দিয়ে খুঁজুন (যেমন: মুসা, নূহ, ইব্রাহিম...)") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("prophet_search_bar")
                )
            }

            // Branch Filter Chips
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedBranch == null,
                            onClick = { selectedBranch = null },
                            label = { Text("সকল নবী (${BengaliFormat.number(ProphetCatalog.prophets.size)})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(ProphetBranchType.values()) { branch ->
                        FilterChip(
                            selected = selectedBranch == branch,
                            onClick = { selectedBranch = if (selectedBranch == branch) null else branch },
                            label = { Text(branch.titleBn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(branch.badgeColorHex),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Timeline Items
            items(filteredProphets) { prophet ->
                ProphetTimelineItem(
                    prophet = prophet,
                    onClick = { selectedProphetForDetail = prophet }
                )
            }
        }
    }

    // Detail Dialog
    selectedProphetForDetail?.let { prophet ->
        ProphetDetailDialog(
            prophet = prophet,
            onDismiss = { selectedProphetForDetail = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProphetTimelineItem(
    prophet: ProphetModel,
    onClick: () -> Unit
) {
    val isIbrahim = prophet.id == "ibrahim"
    val isMuhammad = prophet.id == "muhammad"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("prophet_item_${prophet.id}"),
        verticalAlignment = Alignment.Top
    ) {
        // Vertical Timeline Indicator with Number Seal
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(38.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = when {
                    isMuhammad -> SoftGold
                    isIbrahim -> SoftGold.copy(alpha = 0.25f)
                    else -> Color(prophet.branchType.badgeColorHex).copy(alpha = 0.16f)
                },
                border = BorderStroke(
                    width = if (isIbrahim || isMuhammad) 2.dp else 1.5.dp,
                    color = if (isIbrahim || isMuhammad) SoftGold else Color(prophet.branchType.badgeColorHex)
                ),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = BengaliFormat.number(prophet.orderNumber),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isMuhammad) DeepEmerald else if (isIbrahim) Color(0xFF92400E) else Color(prophet.branchType.badgeColorHex)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(92.dp)
                    .background(Color(prophet.branchType.badgeColorHex).copy(alpha = 0.28f))
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Main Card
        Card(
            onClick = onClick,
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    isMuhammad -> DeepEmerald
                    isIbrahim -> MaterialTheme.colorScheme.surface
                    else -> MaterialTheme.colorScheme.surface
                }
            ),
            border = BorderStroke(
                width = if (isIbrahim || isMuhammad) 1.5.dp else 1.dp,
                color = if (isIbrahim || isMuhammad) SoftGold else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Top Row: Branch Badge + Arabic Calligraphy Pill + Chevron
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color(prophet.branchType.badgeColorHex).copy(alpha = if (isMuhammad) 0.35f else 0.12f)
                    ) {
                        Text(
                            text = prophet.branchType.titleBn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isMuhammad) SoftGold else Color(prophet.branchType.badgeColorHex),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isMuhammad) SoftGold.copy(alpha = 0.16f) else PrimaryGreen.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(prophet.nameAr),
                                style = com.iqra.deenlipi.ui.theme.arabicTextStyle(fontSize = 16.sp, lineHeightMultiplier = 1.9f),
                                fontWeight = FontWeight.Bold,
                                color = if (isMuhammad) SoftGold else PrimaryGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "বিস্তারিত",
                            tint = if (isMuhammad) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Name & Noble Title
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = prophet.nameBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isMuhammad) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = prophet.titleBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isMuhammad) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Visual metadata chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isMuhammad) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (isMuhammad) SoftGold else PrimaryGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "কুরআনে ${BengaliFormat.number(prophet.quranMentionsCount)} বার",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isMuhammad) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (prophet.scriptureBook != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isMuhammad) SoftGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = if (isMuhammad) SoftGold else PrimaryGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = prophet.scriptureBook,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isMuhammad) SoftGold else PrimaryGreen
                                )
                            }
                        }
                    }
                }

                if (isIbrahim) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SoftGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "২টি বিশ্বখ্যাত শাখা: ইসমাইলী ও ইসহাকী ধারা",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProphetDetailDialog(
    prophet: ProphetModel,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("prophet_detail_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header with Arabic Calligraphy & Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(prophet.nameAr),
                            style = com.iqra.deenlipi.ui.theme.arabicTextStyle(fontSize = 24.sp, lineHeightMultiplier = 1.9f),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${BengaliFormat.number(prophet.orderNumber)}. ${prophet.nameBn}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = prophet.titleBn,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("prophet_dialog_close_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Badges Row
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(prophet.branchType.badgeColorHex).copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = prophet.branchType.titleBn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(prophet.branchType.badgeColorHex),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PrimaryGreen.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "কুরআনে ${BengaliFormat.number(prophet.quranMentionsCount)} বার উল্লেখিত",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (prophet.scriptureBook != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SoftGold.copy(alpha = 0.2f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = SoftGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ঐশী কিতাব: ${prophet.scriptureBook}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SoftGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(14.dp))

                // Description
                Text(
                    text = "সংক্ষিপ্ত জীবনকথা ও ভূমিকা",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = prophet.briefDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Miracles & Lessons
                Text(
                    text = "প্রধান মুজিযা ও শিক্ষা",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                prophet.miraclesAndLessons.forEach { lesson ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(16.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = lesson,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quran Reference Quote
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "পবিত্র কুরআন থেকে উদ্ধৃতি",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = prophet.quranRefText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}
