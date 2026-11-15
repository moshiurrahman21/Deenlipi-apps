package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.services.GardenType
import com.example.services.GrowthStage
import com.example.services.JannahGardenService
import com.example.services.JannahPlantDisplayState
import com.example.services.LifeGrowthPlantState
import com.example.services.LifeGrowthService
import com.example.services.PlantVisualType
import com.example.services.ReminderService
import com.example.state.DinlipiUiState
import com.example.ui.theme.DarkPrimaryGreen
import com.example.ui.theme.DarkSoftGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.QuranArabicFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftGoldDark
import com.example.ui.theme.arabicTextStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class CanvasPlantRenderItem(
    val id: String,
    val titleBn: String,
    val visualType: PlantVisualType,
    val stage: GrowthStage
)

@Composable
fun GardenScreen(
    state: DinlipiUiState,
    initialGardenType: GardenType = GardenType.JANNAH,
    onRecordVerifiedJannahDhikr: (dhikrId: String) -> Unit,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onNavigateToModule: (tabIndex: Int, subTabIndex: Int) -> Unit,
    onSyncLifeSnapshot: () -> Unit,
    onShowToast: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDark = state.settings.darkThemeEnabled

    var selectedGarden by remember(initialGardenType) { mutableStateOf(initialGardenType) }
    var selectedJannahPlantId by remember { mutableStateOf<String?>(null) }
    var selectedLifePlantId by remember { mutableStateOf<String?>(null) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var expandedScholarlyIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateSettings { it.copy(gardenReminderEnabled = true) }
            onShowToast("বাগানের মৃদু রিমাইন্ডার চালু হয়েছে")
        } else {
            onUpdateSettings { it.copy(gardenReminderEnabled = false) }
            onShowToast("নোটিফিকেশন অনুমতি না দেওয়ায় রিমাইন্ডার চালু করা যায়নি")
        }
    }

    LaunchedEffect(selectedGarden, state.lifeGrowthPlants) {
        if (selectedGarden == GardenType.LIFE) {
            onSyncLifeSnapshot()
        }
    }

    val plantedJannahTrees = remember(state.jannahPlants) {
        state.jannahPlants.filter { it.isPlanted }
    }
    val activeLifePlants = remember(state.lifeGrowthPlants) {
        state.lifeGrowthPlants.filter { it.isModuleImplemented && it.activityCount > 0 }
    }

    // Keep selection valid
    val selectedJannahState = remember(state.jannahPlants, selectedJannahPlantId) {
        state.jannahPlants.find { it.archetype.plantId == selectedJannahPlantId }
            ?: plantedJannahTrees.firstOrNull()
    }
    val selectedLifeState = remember(state.lifeGrowthPlants, selectedLifePlantId) {
        state.lifeGrowthPlants.find { it.plantId == selectedLifePlantId }
            ?: activeLifePlants.firstOrNull()
    }

    val goldAccent = if (isDark) DarkSoftGold else SoftGoldDark
    val emeraldAccent = if (isDark) DarkPrimaryGreen else PrimaryGreen

    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val isCompactHeight = screenHeightDp < 580

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("garden_screen")
    ) {
        // --- Header ---
        Surface(
            color = if (isDark) Color(0xFF0A241B) else DeepEmerald,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = if (isCompactHeight) 2.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান",
                            tint = Color.White
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "আমার বাগান",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ছোট ছোট ভালো কাজ, সুন্দর জীবনের পথে",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGold,
                            maxLines = 2
                        )
                    }

                    IconButton(
                        onClick = { showInfoDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("garden_info_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "বাগানের উদ্দেশ্য ও তথ্য",
                            tint = SoftGold
                        )
                    }

                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("garden_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "বাগান সেটিংস",
                            tint = Color.White
                        )
                    }
                }

                // --- Segmented Garden Selector ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = if (isCompactHeight) 4.dp else 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GardenType.entries.forEach { garden ->
                        val isSelected = selectedGarden == garden
                        Surface(
                            color = if (isSelected) SoftGold else Color.White.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) SoftGold else Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable {
                                    selectedGarden = garden
                                    onUpdateSettings { it.copy(preferredGarden = garden.id) }
                                }
                                .testTag("garden_tab_${garden.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (garden == GardenType.JANNAH) Icons.Default.Park else Icons.Default.Spa,
                                    contentDescription = null,
                                    tint = if (isSelected) DeepEmerald else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = garden.titleBn,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) DeepEmerald else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        val stickyCanvasHeight = if (isCompactHeight) 95.dp else 195.dp

        // --- Sticky Garden Visual Canvas (Remains pinned while list below scrolls) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("garden_sticky_visual_container")
        ) {
            if (selectedGarden == GardenType.JANNAH) {
                val renderItems = remember(plantedJannahTrees) {
                    plantedJannahTrees.map {
                        CanvasPlantRenderItem(
                            id = it.archetype.plantId,
                            titleBn = it.archetype.pronunciationBn,
                            visualType = it.archetype.visualType,
                            stage = it.stage
                        )
                    }
                }
                GardenSceneCanvas(
                    gardenType = GardenType.JANNAH,
                    plants = renderItems,
                    selectedPlantId = selectedJannahState?.archetype?.plantId,
                    animationEnabled = state.settings.gardenAnimationEnabled,
                    isDark = isDark,
                    canvasHeight = stickyCanvasHeight,
                    onSelectPlant = { selectedJannahPlantId = it }
                )
            } else {
                val renderItems = remember(activeLifePlants) {
                    activeLifePlants.map {
                        CanvasPlantRenderItem(
                            id = it.plantId,
                            titleBn = it.titleBn,
                            visualType = it.visualType,
                            stage = it.stage
                        )
                    }
                }
                GardenSceneCanvas(
                    gardenType = GardenType.LIFE,
                    plants = renderItems,
                    selectedPlantId = selectedLifeState?.plantId,
                    animationEnabled = state.settings.gardenAnimationEnabled,
                    isDark = isDark,
                    canvasHeight = stickyCanvasHeight,
                    onSelectPlant = { selectedLifePlantId = it }
                )
            }
        }

        // --- Scrollable Main Body ---
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("garden_lazy_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedGarden == GardenType.JANNAH) {
                // 1. Respectful Symbolic Disclaimer
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (isDark) 0.55f else 0.25f)
                        ),
                        border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = goldAccent,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = JannahGardenService.JANNAH_DISCLAIMER_BN,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // 3. Empty State or Plant Selector Chips + Selected Detail
                if (plantedJannahTrees.isEmpty()) {
                    item {
                        GardenEmptyStateCard(
                            titleBn = "প্রথম প্রামাণ্য জিকিরের মাধ্যমে বাগান শুরু করুন",
                            messageBn = "আজ থেকেই শুরু হোক তোমার ছোট ছোট ভালো কাজের যাত্রা।",
                            actionLabelBn = "নিচে প্রথম জিকির পাঠ করুন",
                            onAction = {
                                val firstId = JannahGardenService.verifiedArchetypes.first().relatedDhikrId
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                onRecordVerifiedJannahDhikr(firstId)
                                selectedJannahPlantId = JannahGardenService.verifiedArchetypes.first().plantId
                            }
                        )
                    }
                } else {
                    item {
                        Text(
                            text = "রোপিত প্রতীকী বৃক্ষসমূহ (${BengaliFormat.number(plantedJannahTrees.size)} টি):",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(plantedJannahTrees) { item ->
                                val isSelected = selectedJannahState?.archetype?.plantId == item.archetype.plantId
                                Surface(
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) SoftGold else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 44.dp)
                                        .clickable { selectedJannahPlantId = item.archetype.plantId }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${item.archetype.plantTitleBn} (${BengaliFormat.number(item.recordedCount)})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    selectedJannahState?.let { detail ->
                        item {
                            JannahPlantDetailCard(
                                state = detail,
                                goldAccent = goldAccent,
                                emeraldAccent = emeraldAccent
                            )
                        }
                    }
                }

                // 4. Verified Adhkar Practice Section
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "প্রামাণ্য জিকির ও হাদিসের তথ্য",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "নির্ভরযোগ্য হাদিসের আলোকে নির্ধারিত জিকিরসমূহ। প্রতিটি জিকির সঠিকভাবে পাঠ করে নথিভুক্ত করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(state.jannahPlants, key = { it.archetype.plantId }) { plantItem ->
                    val plantId = plantItem.archetype.plantId
                    val isExpanded = plantId in expandedScholarlyIds
                    JannahVerifiedDhikrCard(
                        plantState = plantItem,
                        isExpanded = isExpanded,
                        goldAccent = goldAccent,
                        emeraldAccent = emeraldAccent,
                        onToggleExpand = {
                            expandedScholarlyIds = if (isExpanded) {
                                expandedScholarlyIds - plantId
                            } else {
                                expandedScholarlyIds + plantId
                            }
                        },
                        onSelectTree = { selectedJannahPlantId = plantId },
                        onCompleteDhikr = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            onRecordVerifiedJannahDhikr(plantItem.archetype.relatedDhikrId)
                            selectedJannahPlantId = plantId
                        }
                    )
                }
            } else {
                // === LIFE GROWTH GARDEN ===
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        ),
                        border = BorderStroke(1.dp, emeraldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFlorist,
                                contentDescription = null,
                                tint = emeraldAccent,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = LifeGrowthService.LIFE_GROWTH_DISCLAIMER_BN,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (activeLifePlants.isEmpty()) {
                    item {
                        GardenEmptyStateCard(
                            titleBn = "এখনও কোনো কার্যক্রম যুক্ত হয়নি",
                            messageBn = "আজ থেকেই শুরু হোক তোমার ছোট ছোট ভালো কাজের যাত্রা।",
                            actionLabelBn = "কুরআন বা অভ্যাস শুরু করুন",
                            onAction = {
                                onBack()
                                onNavigateToModule(2, 1) // Quran Home
                            }
                        )
                    }
                } else {
                    selectedLifeState?.let { detail ->
                        item {
                            LifePlantDetailCard(
                                state = detail,
                                goldAccent = goldAccent,
                                emeraldAccent = emeraldAccent,
                                onOpenModule = {
                                    onBack()
                                    onNavigateToModule(detail.targetTabIndex, detail.targetSubTabIndex)
                                }
                            )
                        }
                    }
                }

                // Category List
                item {
                    Text(
                        text = "জীবন উন্নয়নের সকল শাখা",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "আপনার কুরআন, নামাজ, অভ্যাস, পরিকল্পনা ও সদকার প্রকৃত কাজের ওপর ভিত্তি করে চারাগুলো বিকশিত হয়।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(state.lifeGrowthPlants, key = { it.plantId }) { plant ->
                    LifeGrowthCategoryCard(
                        plant = plant,
                        isSelected = selectedLifeState?.plantId == plant.plantId,
                        goldAccent = goldAccent,
                        emeraldAccent = emeraldAccent,
                        onClick = {
                            selectedLifePlantId = plant.plantId
                        },
                        onOpenModule = {
                            onBack()
                            onNavigateToModule(plant.targetTabIndex, plant.targetSubTabIndex)
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // --- Garden Authenticity & Philosophy Info Dialog ---
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text(
                    text = "দুটি পৃথক বাগানের ধারণা",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "১. জান্নাতের বাগান (প্রতীকী স্মরণ):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = emeraldAccent
                    )
                    Text(
                        text = "শুধুমাত্র যেসব প্রামাণ্য হাদিসে নির্দিষ্ট জিকিরের মাধ্যমে জান্নাতে বৃক্ষ রোপিত হওয়ার কথা এসেছে, সেই জিকিরগুলো মনে করিয়ে দেওয়ার জন্য এই অংশ। অ্যাপের কোনো ডিজিটাল গাছ জান্নাতের বাস্তব হিসাব বা আমল কবুল হওয়ার নিশ্চয়তা নয়।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    Text(
                        text = "২. জীবনের বাগান (আত্মউন্নয়ন):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = emeraldAccent
                    )
                    Text(
                        text = "কুরআন পাঠ, নামাজ, অভ্যাস, দৈনিক পরিকল্পনা, জ্ঞানার্জন ও সদকার ধারাবাহিকতার একটি শান্তিপূর্ণ প্রতীকী চিত্র। কোনো দিন বিরতি পড়লেও আপনার গাছ ভেঙে যাবে না বা মুছে যাবে না।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("বুঝেছি", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // --- Garden Settings Dialog ---
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = {
                Text(
                    text = "বাগান সেটিংস",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "মৃদু পাতার অ্যানিমেশন",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "গাছগুলোর হালকা বাতাসে দোলার অ্যানিমেশন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.settings.gardenAnimationEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(gardenAnimationEnabled = enabled) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = emeraldAccent
                            )
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "দৈনিক মৃদু স্মরণ (ঐচ্ছিক)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "বিকেল ৫:৩০ টায় একটি শান্তিপূর্ণ স্মরণ: \"${JannahGardenService.GARDEN_GENTLE_REMINDER_BN}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.settings.gardenReminderEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !ReminderService.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onUpdateSettings { it.copy(gardenReminderEnabled = enabled) }
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = emeraldAccent
                            )
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("সম্পন্ন", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

// ============================================================================
// Custom Compose Canvas Garden Visualization
// ============================================================================
@Composable
private fun GardenSceneCanvas(
    gardenType: GardenType,
    plants: List<CanvasPlantRenderItem>,
    selectedPlantId: String?,
    animationEnabled: Boolean,
    isDark: Boolean,
    canvasHeight: Dp = 195.dp,
    onSelectPlant: (String) -> Unit
) {
    val swayProgress = if (animationEnabled && plants.isNotEmpty()) {
        val transition = rememberInfiniteTransition(label = "gardenSway")
        val angle by transition.animateFloat(
            initialValue = -2.2f,
            targetValue = 2.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "leafSwayAngle"
        )
        angle
    } else {
        0f
    }

    val skyColors = when {
        gardenType == GardenType.JANNAH && isDark -> listOf(Color(0xFF0A221A), Color(0xFF12382B), Color(0xFF1A4636))
        gardenType == GardenType.JANNAH -> listOf(Color(0xFFE7F2EC), Color(0xFFF3EFE1), Color(0xFFFFFBF2))
        isDark -> listOf(Color(0xFF10241C), Color(0xFF173629), Color(0xFF1E4433))
        else -> listOf(Color(0xFFEAF3EE), Color(0xFFF6F6EE), Color(0xFFFCFBF7))
    }

    val hillBackColor = when {
        isDark -> Color(0xFF173D2D)
        gardenType == GardenType.JANNAH -> Color(0xFFCFE4D5)
        else -> Color(0xFFD6E8DB)
    }
    val hillFrontColor = when {
        isDark -> Color(0xFF123023)
        gardenType == GardenType.JANNAH -> Color(0xFFB7D6C0)
        else -> Color(0xFFC1DEC9)
    }
    val archFrameColor = if (isDark) DarkSoftGold.copy(alpha = 0.25f) else SoftGoldDark.copy(alpha = 0.35f)
    val crescentColor = if (isDark) DarkSoftGold.copy(alpha = 0.55f) else SoftGold.copy(alpha = 0.7f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = if (plants.isEmpty()) {
                    "${gardenType.titleBn}: শূন্য বাগান"
                } else {
                    "${gardenType.titleBn}: ${BengaliFormat.number(plants.size)} টি বৃক্ষ"
                }
            }
            .testTag("garden_canvas_card"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, if (isDark) Color(0xFF2B4D3D) else SoftGold.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(canvasHeight)
                .background(Brush.verticalGradient(skyColors))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Subtle Islamic arch silhouette frame
                val archPath = Path().apply {
                    moveTo(w * 0.05f, h)
                    lineTo(w * 0.05f, h * 0.32f)
                    quadraticTo(w * 0.5f, -h * 0.05f, w * 0.95f, h * 0.32f)
                    lineTo(w * 0.95f, h)
                }
                drawPath(
                    path = archPath,
                    color = archFrameColor,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                )

                // Crescent / Sun accent
                if (gardenType == GardenType.JANNAH) {
                    val cx = w * 0.84f
                    val cy = h * 0.22f
                    drawCircle(color = crescentColor, radius = 16.dp.toPx(), center = Offset(cx, cy))
                    drawCircle(
                        color = skyColors.first(),
                        radius = 13.5.dp.toPx(),
                        center = Offset(cx + 6.dp.toPx(), cy - 4.dp.toPx())
                    )
                } else {
                    drawCircle(
                        color = crescentColor.copy(alpha = 0.4f),
                        radius = 22.dp.toPx(),
                        center = Offset(w * 0.84f, h * 0.22f)
                    )
                }

                // Rolling background meadow hills
                val backHill = Path().apply {
                    moveTo(0f, h * 0.72f)
                    quadraticTo(w * 0.35f, h * 0.58f, w * 0.7f, h * 0.70f)
                    quadraticTo(w * 0.88f, h * 0.75f, w, h * 0.66f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(backHill, color = hillBackColor)

                val frontHill = Path().apply {
                    moveTo(0f, h * 0.80f)
                    quadraticTo(w * 0.45f, h * 0.71f, w, h * 0.80f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(frontHill, color = hillFrontColor)

                // Empty meadow markers when 0 plants
                if (plants.isEmpty()) {
                    val slotXs = listOf(0.28f, 0.5f, 0.72f)
                    slotXs.forEach { rx ->
                        drawOval(
                            color = Color(0xFF5D4C38).copy(alpha = if (isDark) 0.55f else 0.35f),
                            topLeft = Offset(w * rx - 18.dp.toPx(), h * 0.84f),
                            size = Size(36.dp.toPx(), 10.dp.toPx())
                        )
                    }
                } else {
                    // Position plants cleanly with generous horizontal spacing
                    val visible = plants.take(6)
                    val count = visible.size
                    visible.forEachIndexed { idx, plant ->
                        val fractionX = (idx + 1f) / (count + 1f)
                        val px = w * fractionX
                        val py = h * if (idx % 2 == 0) 0.84f else 0.79f
                        val isSelected = plant.id == selectedPlantId

                        // Soil base + gentle selection halo
                        if (isSelected) {
                            drawCircle(
                                color = SoftGold.copy(alpha = 0.28f),
                                radius = 34.dp.toPx(),
                                center = Offset(px, py - 24.dp.toPx())
                            )
                        }
                        drawOval(
                            color = Color(0xFF4A3B2C).copy(alpha = if (isDark) 0.65f else 0.40f),
                            topLeft = Offset(px - 16.dp.toPx(), py - 4.dp.toPx()),
                            size = Size(32.dp.toPx(), 8.dp.toPx())
                        )

                        rotate(degrees = swayProgress * (if (idx % 2 == 0) 1f else -0.8f), pivot = Offset(px, py)) {
                            drawBotanicalPlant(
                                visualType = plant.visualType,
                                stage = plant.stage,
                                baseX = px,
                                baseY = py,
                                isDark = isDark
                            )
                        }
                    }
                }
            }

            // Interactive tap targets over the canvas for planted items
            if (plants.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    plants.take(6).forEach { plant ->
                        val isSelected = plant.id == selectedPlantId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(175.dp)
                                .clickable { onSelectPlant(plant.id) }
                                .semantics {
                                    contentDescription = "${plant.titleBn}, ${plant.stage.labelBn}"
                                },
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            if (isSelected) {
                                Surface(
                                    color = DeepEmerald.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.5.dp, SoftGold)
                                ) {
                                    Text(
                                        text = plant.titleBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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

private fun DrawScope.drawBotanicalPlant(
    visualType: PlantVisualType,
    stage: GrowthStage,
    baseX: Float,
    baseY: Float,
    isDark: Boolean
) {
    val trunkColor = if (isDark) Color(0xFF8C6B4B) else Color(0xFF6B4C35)
    val leafPrimary = when (visualType) {
        PlantVisualType.DATE_PALM -> Color(0xFF1F7A52)
        PlantVisualType.PARADISE_OLIVE -> Color(0xFF4C8A5B)
        PlantVisualType.PARADISE_POMEGRANATE -> Color(0xFF287D55)
        PlantVisualType.PARADISE_FIG -> Color(0xFF33875F)
        PlantVisualType.QURAN_CEDAR -> Color(0xFF0E6B50)
        PlantVisualType.PRAYER_OAK -> Color(0xFF227A4E)
        PlantVisualType.ADHKAR_JASMINE -> Color(0xFF2F8B69)
        PlantVisualType.HABIT_BAMBOO -> Color(0xFF3E915B)
        PlantVisualType.CHARITY_ROSE -> Color(0xFF2A7D56)
        PlantVisualType.PLANNING_CYPRESS -> Color(0xFF19684B)
        else -> Color(0xFF2A855C)
    }
    val leafHighlight = leafPrimary.copy(alpha = 0.85f)
    val goldFruit = Color(0xFFD7BE82)
    val flowerAccent = when (visualType) {
        PlantVisualType.CHARITY_ROSE, PlantVisualType.PARADISE_POMEGRANATE -> Color(0xFFD97268)
        PlantVisualType.ADHKAR_JASMINE -> Color(0xFFF5F3E6)
        else -> goldFruit
    }

    when (stage) {
        GrowthStage.DORMANT -> return
        GrowthStage.SEED -> {
            // Tiny golden-green shoot emerging from mound
            drawLine(
                color = leafPrimary,
                start = Offset(baseX, baseY),
                end = Offset(baseX, baseY - 14.dp.toPx()),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = goldFruit,
                radius = 4.dp.toPx(),
                center = Offset(baseX, baseY - 15.dp.toPx())
            )
        }
        GrowthStage.SPROUT -> {
            val stemTopY = baseY - 30.dp.toPx()
            drawLine(
                color = leafPrimary,
                start = Offset(baseX, baseY),
                end = Offset(baseX, stemTopY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Two fresh leaves
            drawOval(
                color = leafPrimary,
                topLeft = Offset(baseX - 15.dp.toPx(), stemTopY - 2.dp.toPx()),
                size = Size(14.dp.toPx(), 7.dp.toPx())
            )
            drawOval(
                color = leafHighlight,
                topLeft = Offset(baseX + 1.dp.toPx(), stemTopY + 3.dp.toPx()),
                size = Size(14.dp.toPx(), 7.dp.toPx())
            )
        }
        GrowthStage.GROWING, GrowthStage.MATURE, GrowthStage.FLOWERING, GrowthStage.FRUITFUL, GrowthStage.LUSH_ORCHARD, GrowthStage.ETERNAL_BLOSSOM -> {
            val tier = stage.visualTier
            val isMature = tier >= 4
            val isAdvanced = tier >= 5
            val heightPx = when {
                tier >= 7 -> 90.dp.toPx()
                tier >= 5 -> 84.dp.toPx()
                isMature -> 78.dp.toPx()
                else -> 52.dp.toPx()
            }
            val topY = baseY - heightPx

            if (visualType == PlantVisualType.DATE_PALM) {
                // Curved palm trunk
                val trunkPath = Path().apply {
                    moveTo(baseX - 3.dp.toPx(), baseY)
                    quadraticTo(baseX + 6.dp.toPx(), baseY - heightPx * 0.5f, baseX, topY)
                    lineTo(baseX + 4.dp.toPx(), topY)
                    quadraticTo(baseX + 11.dp.toPx(), baseY - heightPx * 0.5f, baseX + 4.dp.toPx(), baseY)
                    close()
                }
                drawPath(trunkPath, color = trunkColor)

                // Palm fronds
                val frondCount = when {
                    tier >= 7 -> 8
                    tier >= 5 -> 7
                    isMature -> 6
                    else -> 4
                }
                val frondLen = when {
                    tier >= 7 -> 36.dp.toPx()
                    tier >= 5 -> 34.dp.toPx()
                    isMature -> 32.dp.toPx()
                    else -> 22.dp.toPx()
                }
                for (i in 0 until frondCount) {
                    val angleDeg = -155f + (i * (130f / (frondCount - 1).coerceAtLeast(1)))
                    val rad = angleDeg * (PI / 180f)
                    val endX = baseX + (frondLen * cos(rad)).toFloat()
                    val endY = topY + (frondLen * sin(rad)).toFloat() + 10.dp.toPx()
                    val ctrlX = baseX + (frondLen * 0.55f * cos(rad)).toFloat()
                    val ctrlY = topY + (frondLen * 0.45f * sin(rad)).toFloat() - 6.dp.toPx()
                    val frond = Path().apply {
                        moveTo(baseX + 2.dp.toPx(), topY)
                        quadraticTo(ctrlX, ctrlY, endX, endY)
                    }
                    drawPath(
                        path = frond,
                        color = if (i % 2 == 0) leafPrimary else leafHighlight,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 4.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }
                if (isMature) {
                    // Clusters of golden dates beneath crown
                    drawCircle(color = goldFruit, radius = 3.5.dp.toPx(), center = Offset(baseX - 5.dp.toPx(), topY + 7.dp.toPx()))
                    drawCircle(color = goldFruit, radius = 3.5.dp.toPx(), center = Offset(baseX + 7.dp.toPx(), topY + 7.dp.toPx()))
                }
                if (isAdvanced) {
                    drawCircle(color = goldFruit, radius = 4.dp.toPx(), center = Offset(baseX + 1.dp.toPx(), topY + 12.dp.toPx()))
                    drawCircle(color = flowerAccent, radius = 3.dp.toPx(), center = Offset(baseX - 8.dp.toPx(), topY + 14.dp.toPx()))
                }
            } else {
                // Organic trunk
                drawRoundRect(
                    color = trunkColor,
                    topLeft = Offset(baseX - 3.5.dp.toPx(), topY + 14.dp.toPx()),
                    size = Size(7.dp.toPx(), heightPx - 14.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
                val crownR = when {
                    tier >= 7 -> 28.dp.toPx()
                    tier >= 5 -> 26.dp.toPx()
                    isMature -> 24.dp.toPx()
                    else -> 16.dp.toPx()
                }
                drawCircle(color = leafPrimary, radius = crownR, center = Offset(baseX, topY + 6.dp.toPx()))
                drawCircle(color = leafHighlight, radius = crownR * 0.72f, center = Offset(baseX - crownR * 0.55f, topY + 12.dp.toPx()))
                drawCircle(color = leafHighlight, radius = crownR * 0.72f, center = Offset(baseX + crownR * 0.55f, topY + 12.dp.toPx()))

                if (isMature) {
                    drawCircle(color = flowerAccent, radius = 3.dp.toPx(), center = Offset(baseX - 9.dp.toPx(), topY + 2.dp.toPx()))
                    drawCircle(color = flowerAccent, radius = 3.dp.toPx(), center = Offset(baseX + 8.dp.toPx(), topY + 10.dp.toPx()))
                    drawCircle(color = goldFruit, radius = 2.5.dp.toPx(), center = Offset(baseX + 1.dp.toPx(), topY - 8.dp.toPx()))
                }
                if (isAdvanced) {
                    drawCircle(color = goldFruit, radius = 3.5.dp.toPx(), center = Offset(baseX - 14.dp.toPx(), topY + 14.dp.toPx()))
                    drawCircle(color = flowerAccent, radius = 3.dp.toPx(), center = Offset(baseX + 13.dp.toPx(), topY + 2.dp.toPx()))
                    drawCircle(color = goldFruit, radius = 3.dp.toPx(), center = Offset(baseX + 2.dp.toPx(), topY + 16.dp.toPx()))
                }
            }
        }
    }
}

// ============================================================================
// Empty State & Plant Detail Cards
// ============================================================================
@Composable
private fun GardenEmptyStateCard(
    titleBn: String,
    messageBn: String,
    actionLabelBn: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("garden_empty_state"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Spa,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = titleBn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = messageBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = actionLabelBn,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JannahPlantDetailCard(
    state: JannahPlantDisplayState,
    goldAccent: Color,
    emeraldAccent: Color
) {
    val a = state.archetype
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("jannah_plant_detail_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = a.plantTitleBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${state.stage.labelBn} · নথিভুক্ত পাঠ: ${BengaliFormat.number(state.recordedCount)} বার",
                        style = MaterialTheme.typography.labelMedium,
                        color = emeraldAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    color = goldAccent.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "প্রতীকী",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = goldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = a.arabicText,
                style = arabicTextStyle(
                    fontSize = 24.sp,
                    lineHeightMultiplier = 1.95f
                ),
                color = emeraldAccent,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = a.meaningBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "সূত্র: ${a.referenceBn}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "মান: ${a.hadithGradingBn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (state.recentActivities.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "সাম্প্রতিক ইতিহাস:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.recentActivities.take(5).forEach { act ->
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${act.activityDate} (+${BengaliFormat.number(act.activityCount)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JannahVerifiedDhikrCard(
    plantState: JannahPlantDisplayState,
    isExpanded: Boolean,
    goldAccent: Color,
    emeraldAccent: Color,
    onToggleExpand: () -> Unit,
    onSelectTree: () -> Unit,
    onCompleteDhikr: () -> Unit
) {
    val a = plantState.archetype
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectTree() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (plantState.isPlanted) emeraldAccent.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = a.plantTitleBn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = a.plantSubtitleBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = if (plantState.isPlanted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (plantState.isPlanted) "${BengaliFormat.number(plantState.recordedCount)} বার" else "নতুন",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (plantState.isPlanted) emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Original Arabic Dhikr
            Text(
                text = a.arabicText,
                style = arabicTextStyle(
                    fontSize = 23.sp,
                    lineHeightMultiplier = 1.95f
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "উচ্চারণ: ${a.pronunciationBn}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "অর্থ: ${a.meaningBn}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onCompleteDhikr,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("jannah_complete_${a.relatedDhikrId}")
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "জিকিরটি পাঠ করেছি (+১)",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Expandable Hadith Reference & Scholarly Nuance
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "হাদিস ও সনদের তথ্য",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = goldAccent
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "হাদিসের বিস্তারিত দেখুন",
                    tint = goldAccent,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "পাঠের সংখ্যা: ${a.establishedCountNoteBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "সূত্র: ${a.referenceBn}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "মান: ${a.hadithGradingBn}",
                            style = MaterialTheme.typography.bodySmall,
                            color = emeraldAccent
                        )
                        Text(
                            text = a.scholarlyNotesBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LifePlantDetailCard(
    state: LifeGrowthPlantState,
    goldAccent: Color,
    emeraldAccent: Color,
    onOpenModule: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("life_plant_detail_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, emeraldAccent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.titleBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = state.subtitleBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = state.stage.labelBn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = emeraldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.stage.descriptionBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.recentDetailBn,
                style = MaterialTheme.typography.labelMedium,
                color = goldAccent,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenModule,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("এই কার্যক্রমে যান", fontWeight = FontWeight.SemiBold)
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
private fun LifeGrowthCategoryCard(
    plant: LifeGrowthPlantState,
    isSelected: Boolean,
    goldAccent: Color,
    emeraldAccent: Color,
    onClick: () -> Unit,
    onOpenModule: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = plant.isModuleImplemented) { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (plant.isModuleImplemented) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            }
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) goldAccent else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (plant.activityCount > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (plant.activityCount > 0) Icons.Default.Park else Icons.Default.Spa,
                        contentDescription = null,
                        tint = if (plant.activityCount > 0) emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plant.titleBn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = plant.pendingMessageBn ?: plant.recentDetailBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (plant.isModuleImplemented) {
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        color = if (plant.activityCount > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (plant.activityCount > 0) plant.stage.labelBn else "শুরু হয়নি",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (plant.activityCount > 0) emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "খুলুন →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = emeraldAccent,
                        modifier = Modifier
                            .clickable { onOpenModule() }
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                    )
                }
            } else {
                Surface(
                    color = goldAccent.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "আসন্ন",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = goldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

