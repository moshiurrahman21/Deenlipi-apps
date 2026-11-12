package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.config.AppConfig
import com.example.config.BengaliFormat
import com.example.data.ReviewEntity
import com.example.services.DailyReflectionSnapshot
import com.example.services.DayChartMetric
import com.example.services.DigitalWellbeingDashboardState
import com.example.services.DigitalWellbeingFoundationService
import com.example.services.ReflectionMoodOption
import com.example.services.ReflectionWellbeingService
import com.example.services.ShareCardInput
import com.example.services.ShareCardRenderer
import com.example.services.ShareCardType
import com.example.state.DinlipiUiState
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DarkText
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.LightGreen
import com.example.ui.theme.LightGreenBorder
import com.example.ui.theme.MutedText
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SupportAmber
import com.example.ui.theme.SupportAmberLight

@Composable
fun ProgressScreen(
    state: DinlipiUiState,
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    buildShareCardInput: (ShareCardType) -> ShareCardInput,
    onToggleShareIncludeName: (Boolean) -> Unit,
    onUpdateChallenge: (title: String, days: Int) -> Unit,
    onSaveReview: (
        id: String?,
        date: String,
        goodDone: String,
        toCorrect: String,
        timeUsedProperly: String,
        importantTasksFinished: String,
        improveTomorrow: String,
        privateNote: String
    ) -> Unit,
    onDeleteReview: (String) -> Unit,
    onShowToast: (String) -> Unit,
    onOpenLifeGarden: () -> Unit = {},
    onOpenJannahGarden: () -> Unit = {},
    onNavigateToModule: (Int, Int) -> Unit = { _, _ -> },
    wellbeingState: DigitalWellbeingDashboardState = DigitalWellbeingFoundationService.emptyDashboardState(),
    onSaveReviewEnhanced: ((
        id: String?,
        date: String,
        goodDone: String,
        toCorrect: String,
        timeUsedProperly: String,
        importantTasksFinished: String,
        improveTomorrow: String,
        privateNote: String,
        moodLevel: Int,
        gratitudeNote: String
    ) -> Unit)? = null,
    onConvertImprovementToTask: (String) -> Unit = {},
    onConvertImprovementToHabit: (String) -> Unit = {}
) {
    val subTabs = listOf("চার্ট", "শেয়ার", "দৈনিক রিভিউ", "মিশন ও অর্জন")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab.coerceIn(0, subTabs.lastIndex),
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            subTabs.forEachIndexed { index, label ->
                Tab(
                    selected = selectedSubTab == index,
                    onClick = { onSelectSubTab(index) },
                    modifier = Modifier.testTag("progress_subtab_$index"),
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (selectedSubTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        when (selectedSubTab) {
            0 -> ChartsSubScreen(state = state, onOpenLifeGarden = onOpenLifeGarden)
            1 -> ShareCardsSubScreen(
                state = state,
                buildShareCardInput = buildShareCardInput,
                onToggleShareIncludeName = onToggleShareIncludeName,
                onUpdateChallenge = onUpdateChallenge,
                onShowToast = onShowToast
            )
            2 -> DailyReviewSubScreen(
                state = state,
                wellbeingState = wellbeingState,
                onSaveReview = { id, date, g, c, time, tasks, imp, note, mood, gratitude ->
                    if (onSaveReviewEnhanced != null) {
                        onSaveReviewEnhanced(id, date, g, c, time, tasks, imp, note, mood, gratitude)
                    } else {
                        onSaveReview(id, date, g, c, time, tasks, imp, note)
                    }
                },
                onDeleteReview = onDeleteReview,
                onConvertImprovementToTask = onConvertImprovementToTask,
                onConvertImprovementToHabit = onConvertImprovementToHabit,
                onOpenWellbeingSettings = { onNavigateToModule(1, 3) }
            )
            else -> GamificationSubScreen(
                state = state,
                onNavigateToModule = onNavigateToModule,
                onOpenJannahGarden = onOpenJannahGarden,
                onOpenLifeGarden = onOpenLifeGarden
            )
        }
    }
}

@Composable
private fun ChartsSubScreen(
    state: DinlipiUiState,
    onOpenLifeGarden: () -> Unit
) {
    val metrics = state.chart7Days
    val totalGood7 = metrics.sumOf { it.goodCount }
    val totalCorrection7 = metrics.sumOf { it.correctionCount }
    val activeLifePlants = state.lifeGrowthPlants.filter { it.isModuleImplemented && it.activityCount > 0 }
    val totalLifeActivities = activeLifePlants.sumOf { it.activityCount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Compact Life Growth Overview Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenLifeGarden() }
                    .testTag("progress_life_garden_overview")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Spa,
                                contentDescription = "জীবনের বাগান",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "জীবনের উন্নতির বাগান",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (activeLifePlants.isNotEmpty()) {
                                "সক্রিয় শাখা: ${BengaliFormat.number(activeLifePlants.size)} টি · মোট নথিভুক্ত কাজ: ${BengaliFormat.number(totalLifeActivities)}"
                            } else {
                                "আপনার কুরআন, নামাজ ও অভ্যাসের সম্মিলিত প্রতীকী চিত্র"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = onOpenLifeGarden) {
                        Text("বাগান দেখুন →", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 30-Day Summary Header Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = DeepEmerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "৩০ দিনের সারসংক্ষেপ",
                        style = MaterialTheme.typography.titleLarge,
                        color = SoftGold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${BengaliFormat.number(state.journeyHeart.progressPercent)}%",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OffWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text("গড় অভ্যাস সম্পন্ন", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                        }
                        Column {
                            Text(
                                text = BengaliFormat.number(totalGood7),
                                style = MaterialTheme.typography.headlineMedium,
                                color = OffWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text("৭ দিনে ভালো কাজ", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                        }
                        Column {
                            Text(
                                text = BengaliFormat.number(totalCorrection7),
                                style = MaterialTheme.typography.headlineMedium,
                                color = OffWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text("৭ দিনে সংশোধনের নোট", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                        }
                    }
                }
            }
        }

        // 7-Day Bar Chart: Good Deeds vs Correction Entries
        item {
            SevenDayBarChartCard(
                titleBn = "বিগত ৭ দিনের ভালো কাজ ও সংশোধনের অভ্যাস",
                subtitleBn = "সবুজ = ভালো কাজ · অ্যাম্বার = সংশোধনের অভ্যাস",
                metrics = metrics,
                mode = "DEEDS"
            )
        }

        // 7-Day Bar Chart: Routine Completion %
        item {
            SevenDayBarChartCard(
                titleBn = "বিগত ৭ দিনের রুটিন সম্পন্ন করার হার (%)",
                subtitleBn = "দৈনিক রুটিন অনুসরণের ধারাবাহিকতা",
                metrics = metrics,
                mode = "ROUTINE"
            )
        }

        // 7-Day Bar Chart: Tasks Completed
        item {
            SevenDayBarChartCard(
                titleBn = "বিগত ৭ দিনে সম্পন্ন করা কাজ",
                subtitleBn = "প্রতিদিন সম্পন্ন হওয়া কাজের সংখ্যা",
                metrics = metrics,
                mode = "TASKS"
            )
        }

        // Goal Progress List
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "লক্ষ্যসমূহের অগ্রগতি",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (state.goalsWithProgress.isEmpty()) {
                        Text(
                            text = "কোনো লক্ষ্য যুক্ত করা হয়নি।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        state.goalsWithProgress.forEach { gw ->
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(gw.goal.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "${BengaliFormat.number(gw.computedProgressPercent)}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (gw.computedProgressPercent / 100f).coerceIn(0f, 1f) },
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = AppConfig.CHARTS_DISCLAIMER,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SevenDayBarChartCard(
    titleBn: String,
    subtitleBn: String,
    metrics: List<DayChartMetric>,
    mode: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = titleBn,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitleBn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            val maxVal = when (mode) {
                "ROUTINE" -> 100f
                "TASKS" -> (metrics.maxOfOrNull { it.tasksDoneCount } ?: 1).coerceAtLeast(3).toFloat()
                else -> (metrics.maxOfOrNull { maxOf(it.goodCount, it.correctionCount) } ?: 1).coerceAtLeast(4).toFloat()
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                if (metrics.isEmpty()) return@Canvas
                val slotWidth = size.width / metrics.size
                val chartHeight = size.height - 8f

                metrics.forEachIndexed { index, m ->
                    val centerX = slotWidth * index + slotWidth / 2f
                    when (mode) {
                        "DEEDS" -> {
                            val barW = (slotWidth * 0.28f).coerceAtMost(24f)
                            val goodH = ((m.goodCount / maxVal) * chartHeight).coerceAtLeast(6f)
                            val corrH = ((m.correctionCount / maxVal) * chartHeight).coerceAtLeast(6f)

                            drawRoundRect(
                                color = Color(0xFF287A5B),
                                topLeft = Offset(centerX - barW - 2f, chartHeight - goodH),
                                size = Size(barW, goodH),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            drawRoundRect(
                                color = Color(0xFFC9774F),
                                topLeft = Offset(centerX + 2f, chartHeight - corrH),
                                size = Size(barW, corrH),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                        "ROUTINE" -> {
                            val barW = (slotWidth * 0.42f).coerceAtMost(32f)
                            val h = ((m.routinePercent / maxVal) * chartHeight).coerceAtLeast(6f)
                            drawRoundRect(
                                color = Color(0xFF287A5B),
                                topLeft = Offset(centerX - barW / 2f, chartHeight - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                        else -> {
                            val barW = (slotWidth * 0.42f).coerceAtMost(32f)
                            val h = ((m.tasksDoneCount / maxVal) * chartHeight).coerceAtLeast(6f)
                            drawRoundRect(
                                color = Color(0xFFD7BE82),
                                topLeft = Offset(centerX - barW / 2f, chartHeight - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                metrics.forEach { m ->
                    val valLabel = when (mode) {
                        "ROUTINE" -> "${BengaliFormat.number(m.routinePercent)}%"
                        "TASKS" -> BengaliFormat.number(m.tasksDoneCount)
                        else -> "${BengaliFormat.number(m.goodCount)}/${BengaliFormat.number(m.correctionCount)}"
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(m.shortLabelBn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(valLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShareCardsSubScreen(
    state: DinlipiUiState,
    buildShareCardInput: (ShareCardType) -> ShareCardInput,
    onToggleShareIncludeName: (Boolean) -> Unit,
    onUpdateChallenge: (title: String, days: Int) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedType by remember { mutableStateOf(ShareCardType.STREAK) }
    var showChallengeDialog by remember { mutableStateOf(false) }

    val cardInput = remember(
        selectedType,
        state.settings.userName,
        state.settings.shareIncludeName,
        state.settings.challengeTitle,
        state.settings.challengeDays,
        state.journeyHeart,
        state.chart7Days
    ) {
        buildShareCardInput(selectedType)
    }

    val renderedBitmap = remember(cardInput) {
        ShareCardRenderer.renderCardBitmap(context, cardInput)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "অগ্রগতি শেয়ার কার্ড (১০৮০×১০৮০ PNG)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ShareCardType.entries.forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(type.titleBn) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "কার্ডে আমার নাম দেখান",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Switch(
                            checked = state.settings.shareIncludeName,
                            onCheckedChange = onToggleShareIncludeName
                        )
                    }

                    if (selectedType == ShareCardType.CHALLENGE) {
                        TextButton(onClick = { showChallengeDialog = true }) {
                            Text("চ্যালেঞ্জের নাম ও দিন পরিবর্তন করুন", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Live 1080x1080 Bitmap Preview
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                Image(
                    bitmap = renderedBitmap.asImageBitmap(),
                    contentDescription = "শেয়ার কার্ড প্রিভিউ: ${selectedType.titleBn}",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Share & Download Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        ShareCardRenderer.shareBitmapCard(context, renderedBitmap)
                            .onFailure { onShowToast("শেয়ার করতে সমস্যা হয়েছে: ${it.localizedMessage}") }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("share_card_send_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("শেয়ার করুন")
                }

                OutlinedButton(
                    onClick = {
                        ShareCardRenderer.saveBitmapToGallery(context, renderedBitmap)
                            .onSuccess { msg -> onShowToast(msg) }
                            .onFailure { err -> onShowToast("সংরক্ষণ ব্যর্থ: ${err.localizedMessage}") }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("share_card_download_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ডাউনলোড PNG", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    if (showChallengeDialog) {
        var cTitle by remember { mutableStateOf(state.settings.challengeTitle) }
        var cDaysStr by remember { mutableStateOf(state.settings.challengeDays.toString()) }

        AlertDialog(
            onDismissRequest = { showChallengeDialog = false },
            title = { Text("চ্যালেঞ্জ সেটিংস") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = cTitle,
                        onValueChange = { cTitle = it },
                        label = { Text("চ্যালেঞ্জের নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cDaysStr,
                        onValueChange = { cDaysStr = it },
                        label = { Text("মোট দিন (যেমন ৭, ২১, ৩০)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val d = (cDaysStr.toIntOrNull() ?: 30).coerceIn(1, 365)
                        onUpdateChallenge(cTitle.ifBlank { "৩০ দিনের আমল চ্যালেঞ্জ" }, d)
                        showChallengeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChallengeDialog = false }) { Text("বাতিল") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyReviewSubScreen(
    state: DinlipiUiState,
    wellbeingState: DigitalWellbeingDashboardState,
    onSaveReview: (
        id: String?,
        date: String,
        goodDone: String,
        toCorrect: String,
        timeUsedProperly: String,
        importantTasksFinished: String,
        improveTomorrow: String,
        privateNote: String,
        moodLevel: Int,
        gratitudeNote: String
    ) -> Unit,
    onDeleteReview: (String) -> Unit,
    onConvertImprovementToTask: (String) -> Unit,
    onConvertImprovementToHabit: (String) -> Unit,
    onOpenWellbeingSettings: () -> Unit
) {
    val todayReview = state.reviews.find { it.date == state.todayDate }
    var editingReview by remember(todayReview) { mutableStateOf(todayReview) }

    var goodDone by remember(editingReview) { mutableStateOf(editingReview?.goodDone ?: "") }
    var toCorrect by remember(editingReview) { mutableStateOf(editingReview?.toCorrect ?: "") }
    var timeUsed by remember(editingReview) { mutableStateOf(editingReview?.timeUsedProperly ?: "হ্যাঁ") }
    var tasksFinished by remember(editingReview) { mutableStateOf(editingReview?.importantTasksFinished ?: "হ্যাঁ") }
    var improveTomorrow by remember(editingReview) { mutableStateOf(editingReview?.improveTomorrow ?: "") }
    var privateNote by remember(editingReview) { mutableStateOf(editingReview?.privateNote ?: "") }
    var moodLevel by remember(editingReview) { mutableStateOf(editingReview?.moodLevel ?: 0) }
    var gratitudeNote by remember(editingReview) { mutableStateOf(editingReview?.gratitudeNote ?: "") }

    val dailySnapshot = remember(
        state.todayDate,
        state.prayerRecords,
        state.habits,
        state.habitLogs,
        state.tasks,
        state.focusSessions,
        wellbeingState
    ) {
        ReflectionWellbeingService.computeDailySnapshot(
            todayDateKey = state.todayDate,
            prayerRecords = state.prayerRecords,
            habits = state.habits,
            habitLogs = state.habitLogs,
            tasks = state.tasks,
            focusSessions = state.focusSessions,
            wellbeingState = wellbeingState
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("daily_review_lazy_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DailyReflectionSnapshotCard(
                snapshot = dailySnapshot,
                onOpenWellbeingSettings = onOpenWellbeingSettings
            )
        }

        item {
            ReflectionAnalyticsCard(analytics = state.reflectionAnalytics)
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "দৈনিক আত্মসমালোচনা (মুহাসাবা)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "সম্পূর্ণ ব্যক্তিগত ও গোপনীয় · মোট রিভিউ: ${BengaliFormat.number(state.reviews.size)} টি",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "আজকের মানসিক ও আত্মিক অবস্থা (ঐচ্ছিক)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReflectionMoodOption.entries.forEach { option ->
                            val selected = moodLevel == option.level
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    moodLevel = if (selected) 0 else option.level
                                },
                                label = { Text(option.shortBn) },
                                modifier = Modifier.testTag("reflection_mood_${option.level}")
                            )
                        }
                    }
                    ReflectionMoodOption.fromLevel(moodLevel)?.let { chosen ->
                        Text(
                            text = "নির্বাচিত অনুভূতি: ${chosen.labelBn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = goodDone,
                        onValueChange = { goodDone = it },
                        label = { Text("১. আজ কী কী ভালো কাজ করেছি?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("review_good_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = gratitudeNote,
                        onValueChange = { gratitudeNote = it },
                        label = { Text("২. আজকের শুকরিয়া (আলহামদুলিল্লাহ)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("review_gratitude_input")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ReflectionWellbeingService.gratitudeQuickChips.forEach { chip ->
                            FilterChip(
                                selected = gratitudeNote == chip,
                                onClick = {
                                    gratitudeNote = if (gratitudeNote.isBlank()) chip else "$gratitudeNote · $chip"
                                },
                                label = {
                                    Text(
                                        text = chip,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = toCorrect,
                        onValueChange = { toCorrect = it },
                        label = { Text("৩. কোন অভ্যাস বা ভুল আগামীকাল সংশোধন করতে চাই?") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("৪. আজ সময়ের সঠিক ব্যবহার করেছি কি?", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("হ্যাঁ", "আংশিক", "না").forEach { opt ->
                            FilterChip(
                                selected = timeUsed == opt,
                                onClick = { timeUsed = opt },
                                label = { Text(opt) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("৫. আজকের গুরুত্বপূর্ণ কাজগুলো শেষ করেছি কি?", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("হ্যাঁ", "আংশিক", "না").forEach { opt ->
                            FilterChip(
                                selected = tasksFinished == opt,
                                onClick = { tasksFinished = opt },
                                label = { Text(opt) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = improveTomorrow,
                        onValueChange = { improveTomorrow = it },
                        label = { Text("৬. আগামীকাল কোন একটি বিষয়ে উন্নতি করব?") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("review_improve_input")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ReflectionWellbeingService.improvementQuickTemplates.forEach { template ->
                            FilterChip(
                                selected = improveTomorrow == template,
                                onClick = { improveTomorrow = template },
                                label = {
                                    Text(
                                        text = template,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onConvertImprovementToTask(improveTomorrow) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("convert_improvement_task_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("আগামীকালের কাজে যোগ", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onConvertImprovementToHabit(improveTomorrow) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("convert_improvement_habit_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("অভ্যাসে পরিণত করুন", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = privateNote,
                        onValueChange = { privateNote = it },
                        label = { Text("৭. ব্যক্তিগত নোট (ঐচ্ছিক — শেয়ার কার্ডে কখনোই দেখানো হয় না)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            onSaveReview(
                                editingReview?.id,
                                editingReview?.date ?: state.todayDate,
                                goodDone,
                                toCorrect,
                                timeUsed,
                                tasksFinished,
                                improveTomorrow,
                                privateNote,
                                moodLevel,
                                gratitudeNote
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_review_button")
                    ) {
                        Text("রিভিউ সংরক্ষণ করুন")
                    }
                }
            }
        }

        item {
            VerifiedReflectionGuidanceCard()
        }

        if (state.reviews.isNotEmpty()) {
            item {
                Text(
                    text = "পূর্ববর্তী রিভিউসমূহ (${BengaliFormat.number(state.reviews.size)})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }

            items(state.reviews, key = { it.id }) { rev ->
                val revMood = ReflectionMoodOption.fromLevel(rev.moodLevel)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = BengaliFormat.formatReadableDateBn(rev.date),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (revMood != null) {
                                    Text(
                                        text = "অনুভূতি: ${revMood.labelBn}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = { editingReview = rev }) {
                                    Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = MaterialTheme.colorScheme.onSurface)
                                }
                                IconButton(onClick = { onDeleteReview(rev.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "মুছে ফেলুন", tint = SupportAmber)
                                }
                            }
                        }
                        if (rev.goodDone.isNotBlank()) {
                            Text("ভালো কাজ: ${rev.goodDone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        if (rev.gratitudeNote.isNotBlank()) {
                            Text("শুকরিয়া: ${rev.gratitudeNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        if (rev.toCorrect.isNotBlank()) {
                            Text("সংশোধন: ${rev.toCorrect}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text(
                            "সময়ের ব্যবহার: ${rev.timeUsedProperly} · গুরুত্বপূর্ণ কাজ: ${rev.importantTasksFinished}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (rev.improveTomorrow.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("আগামীকালের লক্ষ্য: ${rev.improveTomorrow}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            TextButton(
                                onClick = { onConvertImprovementToTask(rev.improveTomorrow) }
                            ) {
                                Text("কাজে যোগ করুন →")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyReflectionSnapshotCard(
    snapshot: DailyReflectionSnapshot,
    onOpenWellbeingSettings: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reflection_daily_snapshot_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "আজকের বাস্তব প্রতিচ্ছবি",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = onOpenWellbeingSettings,
                    modifier = Modifier.testTag("reflection_open_wellbeing_button")
                ) {
                    Text("ডিজিটাল সুস্থতা →")
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("ফরজ নামাজ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${BengaliFormat.number(snapshot.fardPrayersDone)} / ৫",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("অভ্যাস ও কাজ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${BengaliFormat.number(snapshot.habitsDoneToday)}/${BengaliFormat.number(snapshot.totalActiveHabits)} · ${BengaliFormat.number(snapshot.tasksDoneToday)} কাজ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("ফোকাস সেশন", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${BengaliFormat.number(snapshot.focusMinutesToday)} মিনিট",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (snapshot.isScreenLimitExceeded) {
                        SupportAmberLight.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("স্ক্রিন-টাইম", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (snapshot.wellbeingEnabled) {
                                "${BengaliFormat.number(snapshot.screenTimeMinutesToday)} / ${BengaliFormat.number(snapshot.wellbeingLimitMinutes)} মি."
                            } else {
                                "ঐচ্ছিক অনুমোদন"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (snapshot.isScreenLimitExceeded) SupportAmber else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReflectionAnalyticsCard(
    analytics: com.example.services.ReflectionAnalyticsSummary
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reflection_analytics_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "আত্মসমালোচনা ও সুস্থতার ধারা",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "বর্তমান ধারা: ${BengaliFormat.number(analytics.currentStreakDays)} দিন · সর্বোচ্চ: ${BengaliFormat.number(analytics.longestStreakDays)} দিন · গত ৭ দিনে: ${BengaliFormat.number(analytics.last7DaysReviewCount)} টি",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val moodText = if (analytics.ratedReviewsCount > 0) {
                val rounded = ((analytics.averageMoodLevel * 10f).toInt() / 10f)
                "$rounded / ৫ (${BengaliFormat.number(analytics.ratedReviewsCount)} দিনের গড়)"
            } else {
                "এখনও রেটিং দেওয়া হয়নি"
            }
            Text(
                text = "সময়ের সঠিক ব্যবহার: ${BengaliFormat.number(analytics.timeUsedYesPercent)}% · মানসিক প্রশান্তি: $moodText",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun VerifiedReflectionGuidanceCard() {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reflection_guidance_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "আত্মসমালোচনা ও শুকরিয়ার দলিলভিত্তিক নির্দেশনা",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            ReflectionWellbeingService.verifiedGuidanceList.forEach { item ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.titleBn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "“${item.textBn}”",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.sourceBn} (${item.gradeBn})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun GamificationSubScreen(
    state: DinlipiUiState,
    onNavigateToModule: (Int, Int) -> Unit,
    onOpenJannahGarden: () -> Unit,
    onOpenLifeGarden: () -> Unit
) {
    val summary = state.gamificationSummary

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("gamification_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Noor Level Hero Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gamification_hero_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "স্তর ${BengaliFormat.toBengaliDigits(summary.level.tier.toString())} · ${summary.level.titleBn}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = summary.level.subtitleBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = BengaliFormat.toBengaliDigits(summary.totalNoorPoints.toString()),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "নূর পয়েন্ট",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { summary.levelProgressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val nextLabel = if (summary.level.nextLevelPoints != null) {
                        "পরবর্তী স্তরে যেতে আরও ${BengaliFormat.toBengaliDigits(summary.pointsToNextLevel.toString())} নূর · আজ অর্জিত +${BengaliFormat.toBengaliDigits(summary.todayEarnedPoints.toString())}"
                    } else {
                        "সর্বোচ্চ স্তরে পৌঁছেছেন আলহামদুলিল্লাহ · আজ অর্জিত +${BengaliFormat.toBengaliDigits(summary.todayEarnedPoints.toString())}"
                    }
                    Text(
                        text = nextLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Deen vs Life Discipline Points Breakdown
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "দ্বীন ও ইবাদত",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${BengaliFormat.toBengaliDigits(summary.deenPoints.toString())} নূর",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "সালাত, কুরআন ও জিকির",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "জীবন ও শৃঙ্খলা",
                            style = MaterialTheme.typography.labelMedium,
                            color = SupportAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${BengaliFormat.toBengaliDigits(summary.lifeDisciplinePoints.toString())} নূর",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "অভ্যাস, কাজ, ফোকাস ও রিভিউ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Separate Garden Shortcuts (Strict Separation: Jannah vs Life Growth)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "বাগানসমূহ (পৃথকভাবে সংরক্ষিত)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenJannahGarden,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gamification_jannah_garden_btn")
                        ) {
                            Icon(Icons.Default.Spa, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("জান্নাতের বাগান", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenLifeGarden,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gamification_life_garden_btn")
                        ) {
                            Icon(Icons.Default.Park, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("জীবনের বাগান", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // 4. Daily Missions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "আজকের মিশন (${BengaliFormat.toBengaliDigits(summary.completedDailyCount.toString())}/${BengaliFormat.toBengaliDigits(summary.dailyMissions.size.toString())})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "সঞ্চয়মুখী · বাদ পড়লে কমে না",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        items(summary.dailyMissions, key = { "daily_${it.id}" }) { mission ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = if (mission.isCompleted) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                } else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mission_card_${mission.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${mission.domainLabelBn} · ${mission.titleBn}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = mission.subtitleBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (mission.isCompleted) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "সম্পন্ন",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = "+${BengaliFormat.toBengaliDigits(mission.rewardNoorPoints.toString())}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SupportAmber
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { mission.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (mission.isCompleted) MaterialTheme.colorScheme.primary else SupportAmber,
                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "অগ্রগতি: ${BengaliFormat.toBengaliDigits(mission.current.toString())}/${BengaliFormat.toBengaliDigits(mission.target.toString())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!mission.isCompleted) {
                            TextButton(
                                onClick = { onNavigateToModule(mission.targetTabIndex, mission.targetSubTabIndex) },
                                modifier = Modifier.testTag("mission_go_${mission.id}")
                            ) {
                                Text("এগিয়ে যান →", style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            Text(
                                text = "সম্পন্ন ✓",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 5. Weekly Missions
        item {
            Text(
                text = "সাপ্তাহিক লক্ষ্য (${BengaliFormat.toBengaliDigits(summary.completedWeeklyCount.toString())}/${BengaliFormat.toBengaliDigits(summary.weeklyMissions.size.toString())})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        items(summary.weeklyMissions, key = { "weekly_${it.id}" }) { mission ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weekly_mission_card_${mission.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${mission.domainLabelBn} · ${mission.titleBn}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = mission.subtitleBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (mission.isCompleted) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "সম্পন্ন",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { mission.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${BengaliFormat.toBengaliDigits(mission.current.toString())}/${BengaliFormat.toBengaliDigits(mission.target.toString())} (+${BengaliFormat.toBengaliDigits(mission.rewardNoorPoints.toString())} নূর)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 6. Achievement Milestones
        item {
            Text(
                text = "অর্জন ও মাইলফলক (${BengaliFormat.toBengaliDigits(summary.unlockedMilestonesCount.toString())}/${BengaliFormat.toBengaliDigits(summary.milestones.size.toString())})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        items(summary.milestones, key = { "milestone_${it.id}" }) { milestone ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = if (milestone.unlocked) BorderStroke(1.dp, SoftGold.copy(alpha = 0.7f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("milestone_card_${milestone.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (milestone.unlocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (milestone.unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (milestone.unlocked) SupportAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${milestone.titleBn} · ${milestone.domainLabelBn}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = milestone.descriptionBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { milestone.progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (milestone.unlocked) SupportAmber else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${BengaliFormat.toBengaliDigits(milestone.currentProgress.toString())}/${BengaliFormat.toBengaliDigits(milestone.requiredProgress.toString())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 7. Ethical Disclaimer
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gamification_disclaimer_card")
            ) {
                Text(
                    text = summary.disclaimerBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}
