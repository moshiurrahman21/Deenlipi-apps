package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.config.AppConfig
import com.example.config.BengaliFormat
import com.example.data.AppSettingsEntity
import com.example.services.AppSoundFeedbackService
import com.example.services.AsrJuristicOption
import com.example.services.BackupPreviewSummary
import com.example.services.AlarmCategory
import com.example.services.CalculationMethodOption
import com.example.services.PrayerTimesService
import com.example.services.SleepManagementService
import com.example.services.SmartAlarmItem
import com.example.services.SmartAlarmService
import com.example.ui.dialogs.AlarmDismissChallengeDialog
import com.example.services.QuranAudioDownloadService
import com.example.services.ReminderService
import com.example.state.DinlipiUiState
import com.example.ui.components.DinlipiTimePickerField
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SupportAmber

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: DinlipiUiState,
    backupPreview: BackupPreviewSummary?,
    onUpdateSettings: ((AppSettingsEntity) -> AppSettingsEntity) -> Unit,
    onExportBackupJson: ((String) -> Unit) -> Unit,
    onPreviewRestoreJson: (String) -> Unit,
    onConfirmRestore: () -> Unit,
    onCancelRestorePreview: () -> Unit,
    onLoadDemoData: () -> Unit,
    onResetAllData: () -> Unit,
    onTriggerOverlayTest: () -> Unit,
    onOpenAttribution: () -> Unit = {},
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val s = state.settings

    var userNameInput by remember(s.userName) { mutableStateOf(s.userName) }
    var showDistrictDialog by remember { mutableStateOf(false) }
    var methodExpanded by remember { mutableStateOf(false) }
    var showPrayerOffsetsDialog by remember { mutableStateOf(false) }
    var activeAlarmChallenge by remember { mutableStateOf<SmartAlarmItem?>(null) }
    var showSleepRecordDialog by remember { mutableStateOf(false) }
    var showAddAlarmDialog by remember { mutableStateOf(false) }
    var alarmsRefreshTrigger by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var showBackupJsonDialog by remember { mutableStateOf<String?>(null) }
    var showPasteRestoreDialog by remember { mutableStateOf(false) }
    var showDemoConfirmDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var pendingSaveBackupJson by remember { mutableStateOf<String?>(null) }

    val createBackupFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingSaveBackupJson
        if (uri != null && json != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                onShowToast("ব্যাকআপ ফাইল সফলভাবে সংরক্ষিত হয়েছে!")
            } catch (e: Exception) {
                onShowToast("ফাইল সংরক্ষণে ত্রুটি: ${e.localizedMessage}")
            }
        }
        pendingSaveBackupJson = null
    }

    val openRestoreFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!content.isNullOrBlank()) {
                    onPreviewRestoreJson(content)
                } else {
                    onShowToast("ফাইলটি খালি")
                }
            } catch (e: Exception) {
                onShowToast("ফাইল পড়া যায়নি: ${e.localizedMessage}")
            }
        }
    }

    var pendingNotifAction by remember { mutableStateOf("system") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            when (pendingNotifAction) {
                "garden" -> {
                    onUpdateSettings { it.copy(gardenReminderEnabled = true) }
                    onShowToast("বাগানের মৃদু রিমাইন্ডার সক্রিয় হয়েছে")
                }
                "focus" -> {
                    onUpdateSettings { it.copy(focusCompletionNotifEnabled = true) }
                    onShowToast("ফোকাস সমাপ্তি নোটিফিকেশন সক্রিয় হয়েছে")
                }
                else -> {
                    onUpdateSettings { it.copy(reminderEnabled = true, systemNotifEnabled = true) }
                    onShowToast("নোটিফিকেশন অনুমতি সক্রিয় হয়েছে")
                }
            }
        } else {
            when (pendingNotifAction) {
                "garden" -> onUpdateSettings { it.copy(gardenReminderEnabled = false) }
                "focus" -> onUpdateSettings { it.copy(focusCompletionNotifEnabled = false) }
                else -> onUpdateSettings { it.copy(systemNotifEnabled = false) }
            }
            onShowToast("নোটিফিকেশন অনুমতি না দেওয়ায় শুধুমাত্র ইন-অ্যাপ ব্যানার কাজ করবে")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_lazy_list")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. User Profile Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ব্যক্তিগত প্রোফাইল",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = userNameInput,
                            onValueChange = { userNameInput = it },
                            label = { Text("আপনার নাম (ঐচ্ছিক)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_name_input")
                        )
                        Button(
                            onClick = {
                                onUpdateSettings { it.copy(userName = userNameInput.trim()) }
                                onShowToast("নাম সংরক্ষিত হয়েছে")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("সেভ")
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ভাষা: বাংলা (ডিফল্ট) · English (আসন্ন)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 1B. App Theme Settings
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ডার্ক থিম (Dark Theme)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (s.darkThemeEnabled) "ডার্ক মোড সক্রিয় (চোখের আরামদায়ক)" else "লাইট মোড সক্রিয় (ডিফল্ট)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = s.darkThemeEnabled,
                        onCheckedChange = { isDark ->
                            onUpdateSettings { it.copy(darkThemeEnabled = isDark) }
                            onShowToast(if (isDark) "ডার্ক থিম চালু হয়েছে" else "লাইট থিম চালু হয়েছে")
                        }
                    )
                }
            }
        }

        // 1C. Ramadan Special Mode Toggle
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "রমজান বিশেষ মোড (Ramadan Mode)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (s.ramadanModeEnabled) "হোম ও আমল পেইজে সেহরি-ইফতার ও খতম কার্ড সক্রিয়" else "রমজান বা নফল সিয়ামের জন্য চালু করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = s.ramadanModeEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(ramadanModeEnabled = enabled) }
                            onShowToast(if (enabled) "রমজান বিশেষ মোড চালু হয়েছে" else "রমজান বিশেষ মোড বন্ধ হয়েছে")
                        },
                        modifier = Modifier.testTag("profile_ramadan_switch")
                    )
                }
            }
        }

        // 2. Prayer Calculation Settings
        item {
            val district = PrayerTimesService.getDistrictById(s.districtId)
            val currentMethod = CalculationMethodOption.fromId(s.calculationMethod)
            val locTitle = if (state.prayerSchedule.isUsingGpsCoordinates) {
                state.prayerSchedule.locationLabelBn
            } else {
                "${district.nameBn} (${district.divisionBn} বিভাগ)"
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "নামাজের সময় ও অবস্থান সেটিংস",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.prayerSchedule.isUsingGpsCoordinates) "বর্তমান অবস্থান" else "নির্বাচিত জেলা",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                locTitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedButton(onClick = { showDistrictDialog = true }) {
                            Text("জেলা পরিবর্তন")
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = methodExpanded,
                        onExpandedChange = { methodExpanded = !methodExpanded }
                    ) {
                        OutlinedTextField(
                            value = currentMethod.nameBn,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("হিসাব পদ্ধতি (Calculation Method)") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = methodExpanded,
                            onDismissRequest = { methodExpanded = false }
                        ) {
                            CalculationMethodOption.entries.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.nameBn) },
                                    onClick = {
                                        onUpdateSettings { it.copy(calculationMethod = m.id) }
                                        methodExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "আসরের ওয়াক্ত পদ্ধতি (মাযহাব):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsrJuristicOption.entries.forEach { asr ->
                            val isSelected = s.asrMethod == asr.id
                            val description = if (asr == AsrJuristicOption.HANAFI) {
                                "দ্বিগুণ ছায়া — ইমাম আবু হানিফা (রহ.) (বাংলাদেশ ও উপমহাদেশে সর্বাধিক অনুসৃত)"
                            } else {
                                "একগুণ ছায়া — ইমাম শাফেয়ী, মালেক ও আহমদ (রহ.) (আন্তর্জাতিক স্ট্যান্ডার্ড)"
                            }

                            Surface(
                                onClick = {
                                    onUpdateSettings { it.copy(asrMethod = asr.id) }
                                    onShowToast("${asr.nameBn} সংরক্ষিত হয়েছে")
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("asr_option_${asr.id.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateSettings { it.copy(asrMethod = asr.id) }
                                            onShowToast("${asr.nameBn} সংরক্ষিত হয়েছে")
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = asr.nameBn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { showPrayerOffsetsDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("প্রতি ওয়াক্তে মিনিট সমন্বয় (+/- মিনিট)")
                    }
                }
            }
        }

        // 3. Sound & Feedback Settings (শব্দ ও প্রতিক্রিয়া)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sound_and_feedback_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "শব্দ ও প্রতিক্রিয়া (Sound & Feedback)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "আমল, পাঠ ও কুইজ সম্পন্ন হলে মৃদু শব্দ ও মার্জিত প্রতিক্রিয়া। সাইলেন্ট মুডে স্বয়ংক্রিয়ভাবে নীরব থাকবে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // 1. Task Completion Sound
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "টাস্ক সম্পন্ন করার শব্দ (Task Sound)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "আমল, লক্ষ্য বা পাঠ শেষ হলে শান্ত ইতিবাচক সুর",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = s.taskCompletionSoundEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(taskCompletionSoundEnabled = enabled) }
                            },
                            modifier = Modifier.testTag("task_completion_sound_switch")
                        )
                    }

                    // 2. Quiz Feedback Sound
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "কুইজ উত্তরের শব্দ (Quiz Sound)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "সঠিক বা ভুল উত্তর নির্বাচনে মার্জিত অডিও সংকেত",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = s.quizFeedbackSoundEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(quizFeedbackSoundEnabled = enabled) }
                            },
                            modifier = Modifier.testTag("quiz_sound_switch")
                        )
                    }

                    // 3. Spoken Voice Feedback ("আলহামদুলিল্লাহ")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "'আলহামদুলিল্লাহ' ভয়েস উচ্চারণ (Voice)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "কুইজে সঠিক উত্তর দিলে মুখে 'আলহামদুলিল্লাহ' বলা",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = s.quizSpokenAlhamdulillahEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(quizSpokenAlhamdulillahEnabled = enabled) }
                            },
                            modifier = Modifier.testTag("quiz_voice_switch")
                        )
                    }

                    // 4. Haptic Feedback
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "স্পর্শ কম্পন (Haptic Feedback)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "বাটন ক্লিক, কাউন্টার ট্যাপ ও কুইজ ফিডব্যাকে মৃদু কম্পন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = s.quizFeedbackHapticEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(quizFeedbackHapticEnabled = enabled) }
                            },
                            modifier = Modifier.testTag("quiz_haptic_switch")
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            AppSoundFeedbackService.playTaskCompletionSound(context, enabled = true)
                            AppSoundFeedbackService.performHapticTap(context, enabled = true)
                            onShowToast("শব্দ ও কম্পন পরীক্ষা সফল হয়েছে")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_sound_button")
                    ) {
                        Text("শব্দ ও প্রতিক্রিয়া পরীক্ষা করুন")
                    }
                }
            }
        }

        // 3B. Offline Quran Audio & Storage Settings
        item {
            val audioSummary by QuranAudioDownloadService.storageSummary.collectAsStateWithLifecycle()
            var showStorageDialog by remember { mutableStateOf(false) }
            var showClearAllConfirmation by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                QuranAudioDownloadService.refreshStorageSummary(context)
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("audio_storage_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "কুরআন অডিও ও মেমোরি (Storage)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ইন্টারনেট ছাড়া সরাসরি অফলাইনে শোনার জন্য সংরক্ষিত তিলাওয়াত ফাইল ব্যবস্থাপনা",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "সংরক্ষিত মেমোরি:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${audioSummary.formattedTotalSizeBn} (${BengaliFormat.number(audioSummary.downloadedSurahCount)}টি সূরা)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("profile_storage_size_text")
                                )
                            }
                            Button(
                                onClick = { showStorageDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("manage_storage_button")
                            ) {
                                Text("ব্যবস্থাপনা করুন")
                            }
                        }
                    }

                    if (audioSummary.downloadedSurahCount > 0) {
                        OutlinedButton(
                            onClick = { showClearAllConfirmation = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_clear_all_audio_btn")
                        ) {
                            Text("সকল ডাউনলোডকৃত অডিও মুছুন")
                        }
                    }

                    if (showStorageDialog) {
                        AudioStorageManagerDialog(
                            onDismiss = { showStorageDialog = false }
                        )
                    }

                    if (showClearAllConfirmation) {
                        AlertDialog(
                            onDismissRequest = { showClearAllConfirmation = false },
                            title = { Text("সকল অডিও মুছবেন?") },
                            text = {
                                Text("আপনার ডিভাইস থেকে সংরক্ষিত সকল (${audioSummary.formattedTotalSizeBn}) কুরআন অডিও ফাইল মুছে ফেলা হবে।")
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        val count = QuranAudioDownloadService.deleteAllDownloadedSurahs(context)
                                        showClearAllConfirmation = false
                                        onShowToast("${BengaliFormat.number(count)}টি সূরা সফলভাবে মোছা হয়েছে")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.testTag("profile_confirm_clear_all_btn")
                                ) {
                                    Text("মুছে ফেলুন")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showClearAllConfirmation = false }) {
                                    Text("বাতিল")
                                }
                            }
                        )
                    }
                }
            }
        }

        // 4. Reminders & Nudges Settings
        item {
            val hasPerm = ReminderService.hasNotificationPermission(context)
            val canExact = ReminderService.canScheduleExactAlarms(context)

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "রিমাইন্ডার ও মৃদু স্মরণ (Nudges)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "আপনার রুটিন, কাজ ও দৈনিক রিভিউ সময়মতো শেষ করতে মৃদু স্মরণ। বিরক্তিকর স্প্যাম প্রতিরোধে ডিফল্টভাবে বন্ধ থাকে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("রিমাইন্ডার মাস্টার সুইচ", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        Switch(
                            checked = s.reminderEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(reminderEnabled = enabled) }
                            },
                            modifier = Modifier.testTag("reminder_master_switch")
                        )
                    }

                    Text("রিমাইন্ডার বিরতি (মিনিট):", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 60, 120).forEach { mins ->
                            FilterChip(
                                selected = s.reminderEveryMin == mins,
                                onClick = { onUpdateSettings { it.copy(reminderEveryMin = mins) } },
                                label = { Text("${BengaliFormat.number(mins)} মি.") }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("সিস্টেম নোটিফিকেশন", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = if (hasPerm) "অনুমতি সক্রিয় আছে" else "অনুমতি প্রয়োজন (অ্যাপ বন্ধ থাকলেও মনে করাবে)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasPerm) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = s.systemNotifEnabled && hasPerm,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable && !hasPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    pendingNotifAction = "system"
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onUpdateSettings { it.copy(reminderEnabled = wantEnable || it.reminderEnabled, systemNotifEnabled = wantEnable) }
                                }
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ইন-অ্যাপ ফুল-স্ক্রিন ওভারলে", style = MaterialTheme.typography.bodyMedium)
                            Text("অ্যাপ খোলা থাকাকালীন মৃদু রিমাইন্ডার কার্ড", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = s.inAppOverlayEnabled,
                            onCheckedChange = { onUpdateSettings { st -> st.copy(inAppOverlayEnabled = it) } }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("বাগানের দৈনিক মৃদু স্মরণ (ঐচ্ছিক)", style = MaterialTheme.typography.bodyMedium)
                            Text("আজকের ছোট্ট ভালো কাজের জন্য দিনে ১টি প্রশান্ত স্মরণ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = s.gardenReminderEnabled,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable && !hasPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    pendingNotifAction = "garden"
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                onUpdateSettings { st -> st.copy(gardenReminderEnabled = wantEnable) }
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ফোকাস সেশন সমাপ্তি নোটিফিকেশন", style = MaterialTheme.typography.bodyMedium)
                            Text("ফোকাস সময় শেষ হলে মৃদু নোটিফিকেশন দেখাবে", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = s.focusCompletionNotifEnabled,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable && !hasPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    pendingNotifAction = "focus"
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                onUpdateSettings { st -> st.copy(focusCompletionNotifEnabled = wantEnable) }
                            }
                        )
                    }

                    Text(
                        text = "নীরব সময় (Quiet Hours): ${BengaliFormat.formatTime24ToBn12(s.quietStart)} থেকে ${BengaliFormat.formatTime24ToBn12(s.quietEnd)} · দৈনিক সর্বোচ্চ ${BengaliFormat.number(s.dailyReminderCap)} টি রিমাইন্ডার",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DinlipiTimePickerField(
                            label = "নীরব সময় শুরু",
                            selectedTime24 = s.quietStart,
                            onTimeSelected = { chosen ->
                                onUpdateSettings { st -> st.copy(quietStart = chosen) }
                                onShowToast("নীরব সময়ের শুরু আপডেট হয়েছে")
                            },
                            defaultHour = 22,
                            defaultMinute = 0,
                            fieldTag = "profile_quiet_start_picker"
                        )
                        DinlipiTimePickerField(
                            label = "নীরব সময় শেষ",
                            selectedTime24 = s.quietEnd,
                            onTimeSelected = { chosen ->
                                onUpdateSettings { st -> st.copy(quietEnd = chosen) }
                                onShowToast("নীরব সময়ের শেষ আপডেট হয়েছে")
                            },
                            defaultHour = 5,
                            defaultMinute = 0,
                            fieldTag = "profile_quiet_end_picker"
                        )
                    }
                    Surface(
                        color = if (canExact) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_exact_alarm_status_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "সঠিক সময়ে অ্যালার্ম অনুমতি",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (canExact) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = if (canExact) {
                                        "সক্রিয় (নামাজ ও ফোকাস অ্যালার্ম সঠিক সময়ে বাজবে)"
                                    } else {
                                        "সক্রিয় নয় — Android সেটিংস থেকে 'Alarms & reminders' চালু করুন"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (canExact) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            if (!canExact) {
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = { ReminderService.openExactAlarmSettings(context) },
                                    modifier = Modifier.testTag("profile_open_exact_alarm_settings_btn")
                                ) {
                                    Text("সেটিংস")
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val res = ReminderService.sendLocalNotification(
                                    context,
                                    "পরীক্ষামূলক রিমাইন্ডার",
                                    ReminderService.pickMessage()
                                )
                                res.onSuccess {
                                    onShowToast("টেস্ট নোটিফিকেশন পাঠানো হয়েছে")
                                }.onFailure {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        pendingNotifAction = "system"
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onShowToast(it.message ?: "নোটিফিকেশন পাঠানো যায়নি")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("টেস্ট নোটিফিকেশন")
                        }

                        if (com.example.BuildConfig.DEBUG) {
                            OutlinedButton(
                                onClick = onTriggerOverlayTest,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("টেস্ট ওভারলে")
                            }
                        }
                    }
                }
            }
        }

        // 3D. Smart Wake-up Alarm & Sleep Management
        item {
            val alarms = remember(alarmsRefreshTrigger) { SmartAlarmService.getAlarms(context) }
            val sleepLogs = remember(alarmsRefreshTrigger) { SleepManagementService.getSleepLogs(context) }
            val latestSleep = sleepLogs.firstOrNull()

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("smart_alarm_sleep_settings_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "স্মার্ট ওয়েক-আপ অ্যালার্ম ও ঘুম ব্যবস্থাপনা",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "সুন্নাহ দুআ, মুখমণ্ডল মর্দন রিমাইন্ডার এবং গাণিতিক সচেতনতা চ্যালেঞ্জ সমন্বিত অ্যালার্ম।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Alarms List
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        alarms.forEach { alarm ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = alarm.categoryEnum().tagBn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = alarm.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "${alarm.formattedTimeBn()} • ${if (alarm.isMathChallengeEnabled) "ম্যাথ চ্যালেঞ্জ ও দুআ" else "নরমাল অ্যালার্ম"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = alarm.isEnabled,
                                            onCheckedChange = { isChecked ->
                                                SmartAlarmService.toggleAlarm(context, alarm.id, isChecked)
                                                alarmsRefreshTrigger++
                                            }
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        IconButton(
                                            onClick = {
                                                SmartAlarmService.deleteAlarm(context, alarm.id)
                                                alarmsRefreshTrigger++
                                                onShowToast("অ্যালার্ম মুছে ফেলা হয়েছে")
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "অ্যালার্ম মুছুন",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Add Alarm & Test Alarm Challenge Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddAlarmDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_alarm_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("নতুন অ্যালার্ম")
                        }

                        OutlinedButton(
                            onClick = {
                                activeAlarmChallenge = alarms.firstOrNull() ?: SmartAlarmService.getDefaultAlarms().first()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_wake_challenge_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("টেস্ট রান")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Sleep Management Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ঘুম ও বিশ্রাম রেকর্ড (Sleep Cycle)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (latestSleep != null) {
                                Text(
                                    text = "সর্বশেষ রেকর্ড: শয়ন ${latestSleep.bedtimeBn} • জাগরণ ${latestSleep.wakeTimeBn} (${latestSleep.durationFormattedBn})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Text(
                                    text = "এখনও কোনো ঘুম রেকর্ড করা হয়নি।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = { showSleepRecordDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("record_sleep_btn")
                        ) {
                            Text("রেকর্ড")
                        }
                    }

                    // Grounding Disclaimer
                    Text(
                        text = "• ${SleepManagementService.SLEEP_CYCLE_DISCLAIMER_BN}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 4. Data Safety: Backup, Restore, Load Demo Data & Reset
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "ডেটা ব্যাকআপ, রিস্টোর ও নিরাপত্তা",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "অ্যাপ আনইনস্টল বা স্টোরেজ ক্লিয়ার করলে লোকাল ডেটা মুছে যেতে পারে। নিরাপদ থাকতে নিয়মিত JSON ব্যাকআপ সংরক্ষণ করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onExportBackupJson { json ->
                                    pendingSaveBackupJson = json
                                    createBackupFileLauncher.launch("dinlipi_backup_${state.todayDate}.json")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_backup_button")
                        ) {
                            Text("ব্যাকআপ ডাউনলোড")
                        }

                        OutlinedButton(
                            onClick = {
                                onExportBackupJson { json ->
                                    showBackupJsonDialog = json
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("ব্যাকআপ JSON দেখুন")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { openRestoreFileLauncher.launch(arrayOf("application/json", "text/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("restore_file_button")
                        ) {
                            Text("ফাইল থেকে রিস্টোর")
                        }

                        OutlinedButton(
                            onClick = { showPasteRestoreDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("JSON পেস্ট করে রিস্টোর")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (com.example.BuildConfig.DEBUG) {
                            OutlinedButton(
                                onClick = { showDemoConfirmDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("load_demo_data_button")
                            ) {
                                Text("ডেমো ডেটা লোড করুন", color = PrimaryGreen)
                            }
                        }

                        OutlinedButton(
                            onClick = { showResetConfirmDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reset_all_data_button")
                        ) {
                            Text("রিসেট (নতুন শুরু)", color = DangerRed)
                        }
                    }
                }
            }
        }

        // 5. About & Privacy Guardrails
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${AppConfig.APP_NAME_BN} (${AppConfig.APP_NAME}) · সংস্করণ ${BengaliFormat.toBengaliDigits(AppConfig.APP_VERSION)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = AppConfig.SCALE_DISCLAIMER,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = AppConfig.PRIVACY_NOTE,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onOpenAttribution,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_attribution_button")
                    ) {
                        Text("অডিও, কুরআন ও ফন্ট লাইসেন্স তথ্যসূত্র")
                    }
                }
            }
        }
    }

    if (showDistrictDialog) {
        DistrictSelectorDialog(
            currentDistrictId = s.districtId,
            onSelect = { id ->
                onUpdateSettings { it.copy(districtId = id, useGpsCoordinates = false) }
                showDistrictDialog = false
            },
            onDismiss = { showDistrictDialog = false }
        )
    }

    if (showPrayerOffsetsDialog) {
        var fajr by remember { mutableStateOf(s.fajrOffsetMin.toString()) }
        var dhuhr by remember { mutableStateOf(s.dhuhrOffsetMin.toString()) }
        var asr by remember { mutableStateOf(s.asrOffsetMin.toString()) }
        var maghrib by remember { mutableStateOf(s.maghribOffsetMin.toString()) }
        var isha by remember { mutableStateOf(s.ishaOffsetMin.toString()) }

        AlertDialog(
            onDismissRequest = { showPrayerOffsetsDialog = false },
            title = { Text("নামাজের মিনিট সমন্বয় (-১৫ থেকে +১৫)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fajr, onValueChange = { fajr = it }, label = { Text("ফজর (মিনিট)") }, singleLine = true)
                    OutlinedTextField(value = dhuhr, onValueChange = { dhuhr = it }, label = { Text("যোহর (মিনিট)") }, singleLine = true)
                    OutlinedTextField(value = asr, onValueChange = { asr = it }, label = { Text("আসর (মিনিট)") }, singleLine = true)
                    OutlinedTextField(value = maghrib, onValueChange = { maghrib = it }, label = { Text("মাগরিব (মিনিট)") }, singleLine = true)
                    OutlinedTextField(value = isha, onValueChange = { isha = it }, label = { Text("ইশা (মিনিট)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSettings {
                            it.copy(
                                fajrOffsetMin = (fajr.toIntOrNull() ?: 0).coerceIn(-30, 30),
                                dhuhrOffsetMin = (dhuhr.toIntOrNull() ?: 0).coerceIn(-30, 30),
                                asrOffsetMin = (asr.toIntOrNull() ?: 0).coerceIn(-30, 30),
                                maghribOffsetMin = (maghrib.toIntOrNull() ?: 0).coerceIn(-30, 30),
                                ishaOffsetMin = (isha.toIntOrNull() ?: 0).coerceIn(-30, 30)
                            )
                        }
                        showPrayerOffsetsDialog = false
                        onShowToast("নামাজের মিনিট সমন্বয় সংরক্ষিত হয়েছে")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPrayerOffsetsDialog = false }) { Text("বাতিল") }
            }
        )
    }

    if (showBackupJsonDialog != null) {
        val json = showBackupJsonDialog!!
        AlertDialog(
            onDismissRequest = { showBackupJsonDialog = null },
            title = { Text("দিনলিপি ব্যাকআপ JSON") },
            text = {
                OutlinedTextField(
                    value = json,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = { showBackupJsonDialog = null }) { Text("বন্ধ করুন") }
            }
        )
    }

    if (showPasteRestoreDialog) {
        var rawJson by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasteRestoreDialog = false },
            title = { Text("ব্যাকআপ JSON পেস্ট করুন") },
            text = {
                OutlinedTextField(
                    value = rawJson,
                    onValueChange = { rawJson = it },
                    label = { Text("এখানে সম্পূর্ণ JSON ব্যাকআপ পেস্ট করুন") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPasteRestoreDialog = false
                        onPreviewRestoreJson(rawJson)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("যাচাই ও প্রিভিউ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteRestoreDialog = false }) { Text("বাতিল") }
            }
        )
    }

    if (backupPreview != null) {
        AlertDialog(
            onDismissRequest = onCancelRestorePreview,
            title = { Text("রিস্টোর প্রিভিউ ও নিশ্চিতকরণ") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "সতর্কবার্তা: রিস্টোর করলে বর্তমান ডেটা প্রতিস্থাপিত হবে।",
                        color = SupportAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Text("ব্যাকআপের তারিখ: ${backupPreview.exportedDateBn}")
                    Text("• অভ্যাস: ${BengaliFormat.number(backupPreview.habitsCount)} টি")
                    Text("• কাজ: ${BengaliFormat.number(backupPreview.tasksCount)} টি")
                    Text("• লক্ষ্য: ${BengaliFormat.number(backupPreview.goalsCount)} টি")
                    Text("• রুটিন: ${BengaliFormat.number(backupPreview.routinesCount)} টি")
                    Text("• দৈনিক রিভিউ: ${BengaliFormat.number(backupPreview.reviewsCount)} টি")
                    Text("• সদকা লক্ষ্য: ${BengaliFormat.number(backupPreview.savingsCount)} টি")
                    Text("• ফোকাস সেশন: ${BengaliFormat.number(backupPreview.focusSessionsCount)} টি")
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmRestore,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("হ্যাঁ, রিস্টোর নিশ্চিত করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelRestorePreview) { Text("বাতিল") }
            }
        )
    }

    if (showDemoConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDemoConfirmDialog = false },
            title = { Text("ডেমো ডেটা লোড করবেন?") },
            text = {
                Text("এটি নমুনা রুটিন, কাজ, লক্ষ্য ও অভ্যাস যুক্ত করবে (প্রতিটি আইটেম '[ডেমো]' হিসেবে স্পষ্টভাবে চিহ্নিত থাকবে)।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDemoConfirmDialog = false
                        onLoadDemoData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("ডেমো ডেটা লোড করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDemoConfirmDialog = false }) { Text("বাতিল") }
            }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("সব ডেটা রিসেট করবেন?") },
            text = {
                Text("সতর্কবার্তা: এটি আপনার সব রুটিন, কাজ, লক্ষ্য, রিভিউ ও রেকর্ড মুছে শুধুমাত্র ১টি ডিফল্ট অভ্যাস ('ফজরের নামাজ') দিয়ে নতুন যাত্রা শুরু করবে। প্রয়োজনে আগে ব্যাকআপ ডাউনলোড করে নিন।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        onResetAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("হ্যাঁ, রিসেট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) { Text("বাতিল") }
            }
        )
    }

    if (activeAlarmChallenge != null) {
        AlarmDismissChallengeDialog(
            alarm = activeAlarmChallenge!!,
            onDismissAlarm = {
                activeAlarmChallenge = null
                onShowToast("ওয়েক-আপ অ্যালার্ম সফলভাবে সম্পন্ন হয়েছে")
            }
        )
    }

    if (showSleepRecordDialog) {
        var bedtime by remember { mutableStateOf("22:30") }
        var wakeTime by remember { mutableStateOf("04:45") }
        val checkedSunnahs = remember { mutableStateListOf<String>() }

        AlertDialog(
            onDismissRequest = { showSleepRecordDialog = false },
            title = {
                Text(
                    text = "ঘুম ও বিশ্রামের সময় রেকর্ড",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "রাসূলুল্লাহ (সা.)-এর সুন্নাহ ঘুমের অভ্যাস ও সময়সূচি নির্বাচন করুন:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    DinlipiTimePickerField(
                        label = "শোয়ার সময়",
                        selectedTime24 = bedtime,
                        onTimeSelected = { bedtime = it },
                        fieldTag = "sleep_record_bedtime_field"
                    )
                    DinlipiTimePickerField(
                        label = "জাগ্রত হওয়ার সময়",
                        selectedTime24 = wakeTime,
                        onTimeSelected = { wakeTime = it },
                        fieldTag = "sleep_record_waketime_field"
                    )
                    Text(
                        text = "সুন্নাহ ঘুমের প্রস্তুতি:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    SleepManagementService.verifiedSunnahSleepPrinciples.forEach { principle ->
                        val isChecked = checkedSunnahs.contains(principle.id)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isChecked) PrimaryGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isChecked) checkedSunnahs.remove(principle.id)
                                    else checkedSunnahs.add(principle.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Switch(
                                    checked = isChecked,
                                    onCheckedChange = {
                                        if (it) checkedSunnahs.add(principle.id)
                                        else checkedSunnahs.remove(principle.id)
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = principle.titleBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = principle.hadithSourceBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        SleepManagementService.recordSleep(
                            context = context,
                            dateKey = state.todayDate,
                            bedtime24 = bedtime.trim(),
                            wakeTime24 = wakeTime.trim(),
                            completedSunnahs = checkedSunnahs.toList()
                        )
                        alarmsRefreshTrigger++
                        showSleepRecordDialog = false
                        onShowToast("ঘুমের সময় ও সুন্নাহ সফলভাবে সংরক্ষিত হয়েছে")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSleepRecordDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (showAddAlarmDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newTime24 by remember { mutableStateOf("05:00") }
        var selectedCategory by remember { mutableStateOf(AlarmCategory.CUSTOM_ALARM) }
        var isMathEnabled by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddAlarmDialog = false },
            title = {
                Text(
                    text = "নতুন অ্যালার্ম যোগ করুন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("অ্যালার্মের শিরোনাম") },
                        placeholder = { Text("উদা: তাহাজ্জুদ / সকালের প্রস্তুতি") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    DinlipiTimePickerField(
                        label = "অ্যালার্মের সময়",
                        selectedTime24 = newTime24,
                        onTimeSelected = { newTime24 = it },
                        fieldTag = "add_alarm_time_field"
                    )

                    Text(
                        text = "ক্যাটাগরি নির্বাচন করুন:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )

                    AlarmCategory.entries.forEach { cat ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedCategory == cat) PrimaryGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = if (selectedCategory == cat) BorderStroke(1.dp, PrimaryGreen) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedCategory = cat }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = cat.titleBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ম্যাথ ও সচেতনতা চ্যালেঞ্জ",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Switch(
                            checked = isMathEnabled,
                            onCheckedChange = { isMathEnabled = it }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val title = newTitle.ifBlank { selectedCategory.tagBn }
                        val newItem = SmartAlarmItem(
                            title = title,
                            time24 = newTime24.trim(),
                            isEnabled = true,
                            isIslamicWakeUpDuaEnabled = true,
                            isMathChallengeEnabled = isMathEnabled,
                            category = selectedCategory.id
                        )
                        SmartAlarmService.upsertAlarm(context, newItem)
                        alarmsRefreshTrigger++
                        showAddAlarmDialog = false
                        onShowToast("নতুন অ্যালার্ম যুক্ত হয়েছে")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAlarmDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}
