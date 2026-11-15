package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.config.BengaliFormat
import com.example.data.DhikrEntity
import com.example.data.TasbihSessionEntity
import com.example.services.JannahGardenService
import com.example.services.TasbihCompletionCueHelper
import com.example.services.VerifiedZikrCatalog
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.QuranArabicFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.arabicTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DigitalTasbihScreen(
    dhikrs: List<DhikrEntity>,
    activeDhikrId: String?,
    tasbihSessions: List<TasbihSessionEntity>,
    onSelectDhikr: (String) -> Unit,
    onIncrementDhikr: (DhikrEntity, Int) -> Unit,
    onDecrementDhikr: (DhikrEntity) -> Unit,
    onResetDhikr: (DhikrEntity, Int) -> Unit,
    onSaveCustomDhikr: (nameBn: String, arabicText: String, pronunciationBn: String, meaningBn: String, targetCount: Int) -> Unit,
    onDeleteCustomDhikr: (String) -> Unit,
    onBack: () -> Unit,
    initialSoundEnabled: Boolean = true,
    initialHapticEnabled: Boolean = true,
    arabicFontStyleId: String = "INDOPAK",
    onUpdateDhikrTarget: (DhikrEntity, Int) -> Unit = { _, _ -> },
    onToggleSoundEnabled: (Boolean) -> Unit = {},
    onToggleHapticEnabled: (Boolean) -> Unit = {}
) {
    val view = LocalView.current
    var isHapticEnabled by remember(initialHapticEnabled) { mutableStateOf(initialHapticEnabled) }
    var isSoundEnabled by remember(initialSoundEnabled) { mutableStateOf(initialSoundEnabled) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showAddCustomDialog by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    val activeDhikr = dhikrs.firstOrNull { it.id == activeDhikrId }
        ?: dhikrs.firstOrNull()
        ?: DhikrEntity(id = "default", nameBn = "সুবহানাল্লাহ", arabicText = "سُبْحَانَ اللَّهِ", targetCount = 33)

    var currentTarget by remember(activeDhikr.id) { mutableIntStateOf(activeDhikr.targetCount) }
    val progress = if (currentTarget > 0) {
        (activeDhikr.currentCount.toFloat() / currentTarget).coerceIn(0f, 1f)
    } else 0f

    var tapTrigger by remember { mutableStateOf(false) }
    val buttonScale by animateFloatAsState(
        targetValue = if (tapTrigger) 0.94f else 1f,
        animationSpec = tween(durationMillis = 80),
        label = "tasbihTapAnimation",
        finishedListener = { tapTrigger = false }
    )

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
                        text = "ডিজিটাল তাসবীহ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "দৈনিক জিকির ও আল্লাহর স্মরণ",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold
                    )
                }

                // History button
                IconButton(onClick = { showHistoryDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "তাসবীহ হিস্ট্রি",
                        tint = SoftGold
                    )
                }

                // Add Custom Dhikr button
                IconButton(
                    onClick = { showAddCustomDialog = true },
                    modifier = Modifier.testTag("tasbih_add_dhikr")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "নতুন জিকির যোগ করুন",
                        tint = Color.White
                    )
                }
            }
        }

        // --- Body Content ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dhikr Selector Bar (Horizontal chips)
            Text(
                text = "জিকির নির্বাচন করুন:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(dhikrs) { dhikr ->
                    val isSelected = dhikr.id == activeDhikr.id
                    Surface(
                        color = if (isSelected) DeepEmerald else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) SoftGold else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .clickable {
                                if (dhikr.id != activeDhikr.id) {
                                    onSelectDhikr(dhikr.id)
                                    currentTarget = dhikr.targetCount
                                }
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = dhikr.nameBn,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) SoftGold else MaterialTheme.colorScheme.onSurface
                            )
                            if (dhikr.isCustom) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "মুছে ফেলুন",
                                    tint = if (isSelected) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onDeleteCustomDhikr(dhikr.id) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Active Dhikr Details Card
            val linkedJannahArchetype = JannahGardenService.findArchetypeByDhikrId(activeDhikr.id)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (activeDhikr.arabicText.isNotBlank()) {
                        Text(
                            text = activeDhikr.arabicText,
                            style = arabicTextStyle(
                                fontSize = 26.sp,
                                styleId = arabicFontStyleId,
                                lineHeightMultiplier = 1.95f
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    Text(
                        text = activeDhikr.nameBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    if (activeDhikr.meaningBn.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeDhikr.meaningBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (linkedJannahArchetype != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "জান্নাতের বাগান সংযুক্ত · ${linkedJannahArchetype.referenceBn.substringBefore(";")}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Target Count Selector (33, 99, 100, Unlimited, Custom)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(33, 99, 100, 0).forEach { target ->
                    val isSelected = currentTarget == target
                    val label = if (target == 0) "সীমাহীন" else BengaliFormat.number(target)
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) SoftGold else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .clickable {
                                currentTarget = target
                                onUpdateDhikrTarget(activeDhikr, target)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                val isCustomActive = currentTarget !in setOf(33, 99, 100, 0)
                Surface(
                    color = if (isCustomActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isCustomActive) SoftGold else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .testTag("tasbih_custom_target_chip")
                        .clickable { showCustomTargetDialog = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isCustomActive) "কাস্টম (${BengaliFormat.number(currentTarget)})" else "কাস্টম",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isCustomActive) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCustomActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val performCountTap = {
                tapTrigger = true
                val prevCount = activeDhikr.currentCount
                val nextCount = prevCount + 1
                val hitMilestone = currentTarget > 0 && nextCount % currentTarget == 0
                if (isHapticEnabled) {
                    view.performHapticFeedback(
                        if (hitMilestone) HapticFeedbackConstants.LONG_PRESS
                        else HapticFeedbackConstants.CLOCK_TICK
                    )
                }
                if (TasbihCompletionCueHelper.shouldPlayCompletionCue(
                        previousCount = prevCount,
                        newCount = nextCount,
                        targetCount = currentTarget,
                        soundEnabled = isSoundEnabled
                    )
                ) {
                    TasbihCompletionCueHelper.playGentleCompletionTone()
                }
                onIncrementDhikr(activeDhikr, currentTarget)
            }

            // --- Touch-Anywhere Interactive Counter Surface ---
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { performCountTap() }
                    .testTag("tasbih_touch_anywhere_surface"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "স্ক্রিনের যেকোনো স্থানে স্পর্শ করে গণনা করুন",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Large Central Interactive Counter Button
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .scale(buttonScale)
                            .background(
                                color = DeepEmerald,
                                shape = CircleShape
                            )
                            .border(
                                border = BorderStroke(6.dp, SoftGold.copy(alpha = 0.85f)),
                                shape = CircleShape
                            )
                            .testTag("tasbih_large_counter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = BengaliFormat.number(activeDhikr.currentCount),
                                fontSize = 58.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftGold
                            )
                            if (currentTarget > 0) {
                                Text(
                                    text = "লক্ষ্য: ${BengaliFormat.number(currentTarget)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            } else {
                                Text(
                                    text = "গণনা চলছে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "চাপুন",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftGold.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Control Action Buttons: Reset, Undo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Undo Button
                OutlinedButton(
                    onClick = {
                        if (isHapticEnabled) {
                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        }
                        onDecrementDhikr(activeDhikr)
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.4f))
                ) {
                    Icon(imageVector = Icons.Default.Undo, contentDescription = null, tint = PrimaryGreen)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("পূর্ববর্তী (-১)", color = PrimaryGreen)
                }

                // Reset Button
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFC44D4D).copy(alpha = 0.5f))
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = Color(0xFFC44D4D))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("রিসেট (০)", color = Color(0xFFC44D4D))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Feedback Toggles: Haptics & Completion Sound
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Vibration,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "কম্পন (হ্যাপটিক ফিডব্যাক)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Switch(
                            checked = isHapticEnabled,
                            onCheckedChange = {
                                isHapticEnabled = it
                                onToggleHapticEnabled(it)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryGreen)
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "লক্ষ্য পূরণে মৃদু শব্দ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "প্রতি লক্ষ্য সম্পন্ন হলে একবার মৃদু সংকেত",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isSoundEnabled,
                            onCheckedChange = {
                                isSoundEnabled = it
                                onToggleSoundEnabled(it)
                            },
                            modifier = Modifier.testTag("tasbih_sound_toggle"),
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryGreen)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Personal Reflection Disclaimer
            Text(
                text = "দিনলিপি তাসবীহ ব্যক্তিগত মনঃসংযোগ ও অভ্যাসের সহায়ক। কোনো আধ্যাত্মিক হিসাব বা মর্যাদার দাবি করে না।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }

    // --- Reset Confirmation Dialog ---
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    text = "গণনা রিসেট করবেন?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "বর্তমান সেশনের গণনা (${BengaliFormat.number(activeDhikr.currentCount)}) সংরক্ষিত হয়ে ০ তে ফিরে যাবে।",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetDhikr(activeDhikr, currentTarget)
                        showResetDialog = false
                    }
                ) {
                    Text("হ্যাঁ, রিসেট করুন", color = Color(0xFFC44D4D), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // --- Custom Target Dialog ---
    if (showCustomTargetDialog) {
        var customTargetText by remember {
            mutableStateOf(if (currentTarget > 0) currentTarget.toString() else "100")
        }
        var targetError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = {
                Text(
                    text = "কাস্টম তাসবীহ লক্ষ্য",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customTargetText,
                        onValueChange = { customTargetText = it; targetError = null },
                        label = { Text("লক্ষ্যের সংখ্যা (যেমন: 70, 100, 313)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasbih_custom_target_input")
                    )
                    if (targetError != null) {
                        Text(
                            text = targetError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customTargetText.trim().toIntOrNull()
                        if (parsed == null || parsed !in 1..100000) {
                            targetError = "১ থেকে ১০০,০০০ এর মধ্যে সংখ্যা লিখুন"
                        } else {
                            currentTarget = parsed
                            onUpdateDhikrTarget(activeDhikr, parsed)
                            showCustomTargetDialog = false
                        }
                    }
                ) {
                    Text("নির্ধারণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomTargetDialog = false }) { Text("বাতিল") }
            }
        )
    }

    // --- Add Custom Dhikr Dialog with Curated Verified Suggestions ---
    if (showAddCustomDialog) {
        var suggestionSearch by remember { mutableStateOf("") }
        var nameInput by remember { mutableStateOf("") }
        var arabicInput by remember { mutableStateOf("") }
        var pronunciationInput by remember { mutableStateOf("") }
        var meaningInput by remember { mutableStateOf("") }
        var targetInput by remember { mutableStateOf("33") }
        var customError by remember { mutableStateOf<String?>(null) }

        val suggestions = remember(suggestionSearch) {
            VerifiedZikrCatalog.filterSuggestions(suggestionSearch)
        }

        AlertDialog(
            onDismissRequest = { showAddCustomDialog = false },
            title = {
                Text(
                    text = "নতুন জিকির যোগ করুন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "সহিহ ও প্রসিদ্ধ জিকির থেকে বেছে নিন (অথবা নিচে নিজে লিখুন):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = suggestionSearch,
                        onValueChange = { suggestionSearch = it },
                        placeholder = { Text("প্রস্তাবিত জিকির খুঁজুন...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zikr_suggestion_search_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        suggestions.take(5).forEach { suggestion ->
                            val isChosen = nameInput == suggestion.nameBn && arabicInput == suggestion.arabicText
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isChosen) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("zikr_suggestion_item_${suggestion.id}")
                                    .clickable {
                                        nameInput = suggestion.nameBn
                                        arabicInput = suggestion.arabicText
                                        pronunciationInput = suggestion.pronunciationBn
                                        meaningInput = suggestion.meaningBn
                                        targetInput = suggestion.recommendedTarget.toString()
                                        customError = null
                                    }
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
                                            text = suggestion.nameBn,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = suggestion.arabicText,
                                            style = arabicTextStyle(
                                                fontSize = 15.sp,
                                                styleId = arabicFontStyleId,
                                                lineHeightMultiplier = 1.9f
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${suggestion.referenceBn} • ${suggestion.hadithGradingBn} • লক্ষ্য: ${BengaliFormat.number(suggestion.recommendedTarget)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isChosen) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "নির্বাচিত",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider()

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it; customError = null },
                        label = { Text("জিকিরের নাম *") },
                        placeholder = { Text("যেমন: সুবহানাল্লাহ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = arabicInput,
                        onValueChange = { arabicInput = it },
                        label = { Text("আরবি টেক্সট (ঐচ্ছিক)") },
                        placeholder = { Text("سُبْحَانَ اللَّهِ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pronunciationInput,
                        onValueChange = { pronunciationInput = it },
                        label = { Text("বাংলা উচ্চারণ (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = meaningInput,
                        onValueChange = { meaningInput = it },
                        label = { Text("বাংলা অর্থ (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { targetInput = it },
                        label = { Text("লক্ষ্য সংখ্যা (যেমন: ৩৩ বা ১০০)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (customError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = customError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = nameInput.trim()
                        if (cleanName.isBlank()) {
                            customError = "দয়া করে জিকিরের নাম লিখুন।"
                            return@Button
                        }
                        val target = targetInput.trim().toIntOrNull() ?: 33
                        onSaveCustomDhikr(cleanName, arabicInput.trim(), pronunciationInput.trim(), meaningInput.trim(), target)
                        showAddCustomDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCustomDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // --- Tasbih History Dialog ---
    if (showHistoryDialog) {
        val today = BengaliFormat.todayDateKey()
        val todaySessions = tasbihSessions.filter { it.date == today }
        val todayTotal = todaySessions.sumOf { it.count }
        val allTimeTotal = tasbihSessions.sumOf { it.count }

        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = {
                Text(
                    text = "তাসবীহ হিস্ট্রি ও সারসংক্ষেপ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Summary Card
                    Surface(
                        color = PrimaryGreen.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("আজকের মোট", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${BengaliFormat.number(todayTotal)} বার",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("সর্বমোট গণনা", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${BengaliFormat.number(allTimeTotal)} বার",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "সাম্প্রতিক সেশনসমূহ:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (tasbihSessions.isEmpty()) {
                        Text(
                            text = "এখনো কোনো সেশন সংরক্ষিত হয়নি।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        tasbihSessions.take(15).forEach { session ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = session.dhikrNameBn,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = session.date,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "+${BengaliFormat.number(session.count)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) {
                    Text("বন্ধ করুন", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
