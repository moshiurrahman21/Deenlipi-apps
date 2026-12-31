package com.iqra.deenlipi.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.core.content.FileProvider
import com.iqra.deenlipi.services.AutoBackupService
import com.iqra.deenlipi.services.RijalulFajrPhotoCardService
import com.iqra.deenlipi.ui.components.DeenlipiUserAvatar
import com.iqra.deenlipi.ui.components.savePickedAvatarToInternalStorage
import com.iqra.deenlipi.ui.dialogs.PhotoCropDialog
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.SoftGold
import java.io.File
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.services.AppSoundFeedbackService
import com.iqra.deenlipi.services.AsrJuristicOption
import com.iqra.deenlipi.services.BackupPreviewSummary
import com.iqra.deenlipi.services.CalculationMethodOption
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.services.QuranAudioDownloadService
import com.iqra.deenlipi.services.ReminderService
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.state.DeenlipiUiState
import com.iqra.deenlipi.ui.components.DeenlipiTimePickerField
import com.iqra.deenlipi.ui.components.SampleDataClearConfirmDialog
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.components.SampleDataLoadConfirmDialog
import com.iqra.deenlipi.ui.theme.DangerRed
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SupportAmber

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: DeenlipiUiState,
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
    onOpenPrivacyPolicy: () -> Unit = {},
    onOpenTermsOfService: () -> Unit = {},
    onShowToast: (String) -> Unit,
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onClearSampleData: () -> Unit = {},
    onOpenHomeWidget: () -> Unit = {},
    onOpenAutoSilent: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val s = state.settings

    var userNameInput by remember(s.userName) { mutableStateOf(s.userName) }
    var showDistrictDialog by remember { mutableStateOf(false) }
    var methodExpanded by remember { mutableStateOf(false) }
    var showPrayerOffsetsDialog by remember { mutableStateOf(false) }
    var showBackupJsonDialog by remember { mutableStateOf<String?>(null) }
    var showPasteRestoreDialog by remember { mutableStateOf(false) }
    var showDemoConfirmDialog by remember { mutableStateOf(false) }
    var showClearSampleConfirmDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var pendingSaveBackupJson by remember { mutableStateOf<String?>(null) }
    var showAdvancedBackupOptions by remember { mutableStateOf(false) }
    var isPrayerSettingsExpanded by remember { mutableStateOf(false) }
    var isReminderSettingsExpanded by remember { mutableStateOf(false) }
    var showAvatarSourceDialog by remember { mutableStateOf(false) }
    var pendingAvatarCameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCropAvatarUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCropAvatarFilePath by remember { mutableStateOf<String?>(null) }
    var autoBackupStatus by remember { mutableStateOf(AutoBackupService.getStatus(context)) }

    val linkAutoBackupFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val linkedStatus = AutoBackupService.linkPersistentBackupUri(context, uri)
            autoBackupStatus = linkedStatus
            onExportBackupJson { json ->
                coroutineScope.launch {
                    val res = AutoBackupService.performAutoSave(context, json, forceEvenIfDisabled = true)
                    autoBackupStatus = res.getOrNull() ?: AutoBackupService.getStatus(context)
                    val targetLabel = if (autoBackupStatus.isDriveProvider) "Google Drive" else "নির্বাচিত ফোল্ডার"
                    onShowToast("$targetLabel-এ অটো-সেভ ফাইল যুক্ত ও প্রথম ব্যাকআপ সম্পন্ন হয়েছে")
                }
            }
        }
    }

    val createBackupFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingSaveBackupJson
        if (uri != null && json != null) {
            try {
                AutoBackupService.linkPersistentBackupUri(context, uri)
                context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                } ?: context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                coroutineScope.launch {
                    val res = AutoBackupService.performAutoSave(context, json, forceEvenIfDisabled = true)
                    autoBackupStatus = res.getOrNull() ?: AutoBackupService.getStatus(context)
                }
                onShowToast("ব্যাকআপ সফলভাবে সংরক্ষিত ও অটো-সেভ সক্রিয় হয়েছে")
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

    val pickAvatarLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            pendingCropAvatarFilePath = null
            pendingCropAvatarUri = uri
        }
    }

    val captureAvatarLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val path = pendingAvatarCameraPath
        pendingAvatarCameraPath = null
        if (success && !path.isNullOrBlank()) {
            val file = File(path)
            if (file.exists() && file.length() > 0L) {
                pendingCropAvatarUri = null
                pendingCropAvatarFilePath = path
            }
        }
    }

    var pendingNotifAction by remember { mutableStateOf("system") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            when (pendingNotifAction) {
                "morning_dua" -> {
                    onUpdateSettings { it.copy(morningAmalNotifEnabled = true) }
                    onShowToast("সকালের মাসনূন দোয়া ও তসবীহ রিমাইন্ডার সক্রিয় হয়েছে")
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
                "morning_dua" -> onUpdateSettings { it.copy(morningAmalNotifEnabled = false) }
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
        // 1. Modern Deep Emerald-Gold Hero Identity Card
        item {
            val districtNameBn = PrayerTimesService.getDistrictById(s.districtId).nameBn
            val todayPrayerCount = state.prayerRecords.count { it.date == state.todayDate && it.status != "MISSED" }.coerceIn(0, 5)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.42f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Rich Deep Emerald Header Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(DeepEmerald, PrimaryGreen, Color(0xFF0A4D3C))
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                DeenlipiUserAvatar(
                                    avatarPath = s.profileAvatarPath,
                                    userName = userNameInput.ifBlank { s.userName },
                                    size = 96.dp,
                                    borderColor = SoftGold,
                                    modifier = Modifier
                                        .clickable { showAvatarSourceDialog = true }
                                        .testTag("profile_avatar_preview")
                                )
                                Surface(
                                    onClick = { showAvatarSourceDialog = true },
                                    shape = CircleShape,
                                    color = SoftGold,
                                    border = BorderStroke(2.dp, DeepEmerald),
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("profile_pick_image_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = "ছবি সিলেক্ট ও ক্রপ",
                                            tint = DeepEmerald,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = userNameInput.ifBlank { s.userName }.ifBlank { "মুসাফির" },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = SoftGold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = districtNameBn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = SoftGold.copy(alpha = 0.22f),
                                    border = BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = SoftGold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "${BengaliFormat.number(state.journeyHeart.currentStreak)} দিন স্ট্রিক",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = Color.White.copy(alpha = 0.14f),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Mosque,
                                            contentDescription = null,
                                            tint = SoftGold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "আজ ${BengaliFormat.number(todayPrayerCount)}/৫ নামাজ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Clean Name Input & Avatar Controls
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = userNameInput,
                                onValueChange = { userNameInput = it },
                                label = { Text("আপনার নাম") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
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
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("সেভ", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (s.profileAvatarPath.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    runCatching { File(s.profileAvatarPath).delete() }
                                    onUpdateSettings { it.copy(profileAvatarPath = "") }
                                    onShowToast("ছবি সরানো হয়েছে")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("profile_remove_image_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "ছবি সরান",
                                    tint = DangerRed,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("প্রোফাইল ছবি সরান", style = MaterialTheme.typography.labelSmall, color = DangerRed)
                            }
                        }
                    }
                }
            }
        }

        // 2. Essential Quick Modes (Dark Theme + Ramadan combined cleanly)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ডার্ক থিম",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (s.darkThemeEnabled) "চোখের আরামদায়ক অন্ধকার থিম চালু" else "স্বাভাবিক লাইট থিম চালু",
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
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    // Multi-palette Theme Color Picker (instant live preview, zero restart)
                    val themeCtx = LocalContext.current
                    val activePalette by com.iqra.deenlipi.ui.theme.DeenlipiThemePrefs.paletteFlow.collectAsStateWithLifecycle(
                        initialValue = remember { com.iqra.deenlipi.ui.theme.DeenlipiThemePrefs.load(themeCtx) }
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "অ্যাপের রঙ (থিম)",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "পছন্দের যেকোনো শান্ত রঙ বেছে নিন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            com.iqra.deenlipi.ui.theme.DeenlipiAppPalette.entries.forEach { pal ->
                                val selected = pal == activePalette
                                Surface(
                                    onClick = {
                                        com.iqra.deenlipi.ui.theme.DeenlipiThemePrefs.setPalette(themeCtx, pal)
                                        onShowToast("${pal.titleBn} থিম চালু হয়েছে ✓")
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) Color(pal.previewSurfaceHex) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) Color(pal.previewPrimaryHex) else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("theme_palette_${pal.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(pal.previewPrimaryHex))
                                                    .border(1.dp, Color.White, CircleShape)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(pal.previewAccentHex))
                                                    .border(1.dp, Color.White, CircleShape)
                                            )
                                        }
                                        Text(
                                            text = pal.titleBn.substringAfter(" "),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color(pal.previewPrimaryHex) else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "রমজান বিশেষ মোড",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (s.ramadanModeEnabled) "সেহরি-ইফতার ও খতম ট্র্যাকার সক্রিয়" else "রমজান বা নফল সিয়ামের জন্য",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = s.ramadanModeEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(ramadanModeEnabled = enabled) }
                                onShowToast(if (enabled) "রমজান মোড চালু হয়েছে" else "রমজান মোড বন্ধ হয়েছে")
                            },
                            modifier = Modifier.testTag("profile_ramadan_switch")
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenHomeWidget() }
                            .testTag("profile_home_widget_btn"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "হোম স্ক্রিন উইজেট",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "১ ক্লিকে ফোনের হোম স্ক্রিনে ওয়াক্ত, তারিখ ও শর্টকাট বসান",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "সেটআপ →",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAutoSilent() }
                            .testTag("profile_auto_silent_btn"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "নামাজের অটো-সাইলেন্ট",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "জামাতের সময় ফোন নিজেই সাইলেন্ট হবে",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "সেটআপ →",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Google Drive & Persistent Auto-Save Backup Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.9.dp, PrimaryGreen.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_backup_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "অটো-সেভ ও ডেটা ব্যাকআপ",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PrimaryGreen.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "গুগল অটো-ব্যাকআপ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Text(
                        text = "আপনার ফোনের অ্যান্ড্রয়েড গুগল ব্যাকআপ চালু থাকলে ডেটা স্বয়ংক্রিয়ভাবে নিরাপদ থাকে। পাশাপাশি একবার Google Drive বা ফোন স্টোরেজে ফাইল যুক্ত করলে প্রতিটি পরিবর্তনে নিজেই অটো-সেভ হবে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Auto-Save Toggle & Live Status Row
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "স্বয়ংক্রিয় ব্যাকআপ (Auto-Save)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "সর্বশেষ সেভ: ${autoBackupStatus.formattedLastSyncBn()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = autoBackupStatus.autoSaveEnabled,
                                    onCheckedChange = { enabled ->
                                        AutoBackupService.setAutoSaveEnabled(context, enabled)
                                        autoBackupStatus = AutoBackupService.getStatus(context)
                                        if (enabled) {
                                            onExportBackupJson { json ->
                                                coroutineScope.launch {
                                                    val res = AutoBackupService.performAutoSave(context, json)
                                                    autoBackupStatus = res.getOrNull() ?: AutoBackupService.getStatus(context)
                                                }
                                            }
                                            onShowToast("অটো-সেভ ব্যাকআপ চালু হয়েছে")
                                        } else {
                                            onShowToast("অটো-সেভ ব্যাকআপ বন্ধ করা হয়েছে")
                                        }
                                    },
                                    modifier = Modifier.testTag("auto_save_backup_switch")
                                )
                            }
                            if (autoBackupStatus.linkedTargetUri.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val locPrefix = if (autoBackupStatus.isDriveProvider) "Google Drive" else "ফোন"
                                    Text(
                                        text = "যুক্ত ফাইল ($locPrefix): ${autoBackupStatus.linkedTargetName.ifBlank { "deenlipi_auto_backup.json" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PrimaryGreen,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = {
                                            AutoBackupService.clearLinkedBackupUri(context)
                                            autoBackupStatus = AutoBackupService.getStatus(context)
                                            onShowToast("যুক্ত অটো-সেভ ফাইল বিচ্ছিন্ন করা হয়েছে")
                                        },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                    ) {
                                        Text("বিচ্ছিন্ন", style = MaterialTheme.typography.labelSmall, color = DangerRed)
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        linkAutoBackupFileLauncher.launch("deenlipi_auto_backup.json")
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auto_save_link_file_btn")
                                ) {
                                    Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Drive / ফোনে অটো-সেভ ফাইল যুক্ত করুন", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onExportBackupJson { json ->
                                    pendingSaveBackupJson = json
                                    createBackupFileLauncher.launch("deenlipi_backup_${state.todayDate}.json")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepEmerald,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_backup_button")
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ফাইলে সেভ", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = { openRestoreFileLauncher.launch(arrayOf("application/json", "text/*")) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("restore_file_button")
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("রিস্টোর", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            onExportBackupJson { json ->
                                runCatching {
                                    val dir = File(context.cacheDir, "share_backups").apply { mkdirs() }
                                    val outFile = File(dir, "deenlipi_backup_${state.todayDate}.json")
                                    outFile.writeText(json, Charsets.UTF_8)
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        outFile
                                    )
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        putExtra(Intent.EXTRA_SUBJECT, "Deenlipi Backup ${state.todayDate}")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Google Drive বা অন্য অ্যাপে সংরক্ষণ করুন")
                                            .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                    )
                                }.onFailure {
                                    onShowToast("ব্যাকআপ শেয়ার করা যায়নি")
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("অন্য অ্যাপ / Drive-এ সরাসরি পাঠান", style = MaterialTheme.typography.labelMedium)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAdvancedBackupOptions = !showAdvancedBackupOptions }
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "অন্যান্য ব্যাকআপ ও রিসেট",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            imageVector = if (showAdvancedBackupOptions) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedBackupOptions) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (autoBackupStatus.localSnapshotExists) {
                                OutlinedButton(
                                    onClick = {
                                        val localJson = AutoBackupService.readLocalSnapshotJson(context)
                                        if (!localJson.isNullOrBlank()) {
                                            onPreviewRestoreJson(localJson)
                                        } else {
                                            onShowToast("অটো-ব্যাকআপ স্ন্যাপশট পাওয়া যায়নি")
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("restore_local_autosave_btn")
                                ) {
                                    Text("সর্বশেষ অটো-সেভ স্ন্যাপশট রিস্টোর", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onExportBackupJson { json -> showBackupJsonDialog = json } },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("JSON দেখুন", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { showPasteRestoreDialog = true },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("JSON পেস্ট", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        if (hasSampleData) {
                                            showClearSampleConfirmDialog = true
                                        } else {
                                            showDemoConfirmDialog = true
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("load_demo_data_button")
                                ) {
                                    Text(
                                        text = if (hasSampleData) "নমুনা ডেটা মুছুন" else "নমুনা ডেটা দেখুন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (hasSampleData) SupportAmber else MaterialTheme.colorScheme.primary
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showResetConfirmDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reset_all_data_button")
                                ) {
                                    Text("নতুন শুরু (রিসেট)", style = MaterialTheme.typography.labelSmall, color = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3B. Always-accessible Sample Data Management Card
        item(key = "profile_sample_data_card") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_sample_data_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "নমুনা ডেটা মোড (Sample Data)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (hasSampleData) {
                                    "সব ফিচারে ${BengaliFormat.number(sampleRecordCount)}টি কার্যকরী নমুনা ডেটা চালু আছে। বুঝে নিলে ১ ট্যাপে মুছে দিন।"
                                } else {
                                    "নামাজ, রিজালুল ফজর, বারাকাহ, রুটিন, কুরআন ও অগ্রগতি বুঝতে কার্যকরী নমুনা ডেটা দেখতে পারেন।"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showDemoConfirmDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_load_sample_data_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Text("নমুনা ডেটা দেখুন", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                        }
                        if (hasSampleData) {
                            OutlinedButton(
                                onClick = { showClearSampleConfirmDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("clear_sample_data_button"),
                                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f))
                            ) {
                                Text("শুধু নমুনা মুছুন", style = MaterialTheme.typography.labelMedium, color = DangerRed, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        // 4. Secondary Settings Group (Cleanly Collapsible)
        item {
            Text(
                text = "সেটিংস ও নিয়ন্ত্রণ",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        // 4A. Collapsible Prayer Calculation Settings
        item {
            val district = PrayerTimesService.getDistrictById(s.districtId)
            val currentMethod = CalculationMethodOption.fromId(s.calculationMethod)
            val currentAsr = AsrJuristicOption.fromId(s.asrMethod)
            val locTitle = if (state.prayerSchedule.isUsingGpsCoordinates) {
                state.prayerSchedule.locationLabelBn
            } else {
                "${district.nameBn} (${district.divisionBn})"
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isPrayerSettingsExpanded = !isPrayerSettingsExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "নামাজের সময় ও জেলা",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$locTitle · ${currentAsr.nameBn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (isPrayerSettingsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    AnimatedVisibility(visible = isPrayerSettingsExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(locTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                OutlinedButton(onClick = { showDistrictDialog = true }) {
                                    Text("জেলা পরিবর্তন", style = MaterialTheme.typography.labelSmall)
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
                                    label = { Text("হিসাব পদ্ধতি") },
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
                                text = "আসর ওয়াক্ত (মাযহাব):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AsrJuristicOption.entries.forEach { asr ->
                                    val isSelected = s.asrMethod == asr.id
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
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = asr.nameBn,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = { showPrayerOffsetsDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("ওয়াক্তের মিনিট সমন্বয় (+/-)")
                            }
                        }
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

        // 4B. Collapsible Reminders & Notifications
        item {
            val hasPerm = ReminderService.hasNotificationPermission(context)

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isReminderSettingsExpanded = !isReminderSettingsExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "নোটিফিকেশন ও মৃদু স্মরণ",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${if (s.reminderEnabled) "চালু" else "বন্ধ"} · নীরব: ${BengaliFormat.formatTime24ToBn12(s.quietStart)}–${BengaliFormat.formatTime24ToBn12(s.quietEnd)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (isReminderSettingsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    AnimatedVisibility(visible = isReminderSettingsExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("রিমাইন্ডার সুইচ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Switch(
                                    checked = s.reminderEnabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateSettings { it.copy(reminderEnabled = enabled) }
                                    },
                                    modifier = Modifier.testTag("reminder_master_switch")
                                )
                            }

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
                                        text = if (hasPerm) "অনুমতি সক্রিয়" else "অনুমতি প্রয়োজন",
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
                                Text("সকালের দোয়া ও তসবীহ স্মরণ", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = s.morningAmalNotifEnabled,
                                    onCheckedChange = { wantEnable ->
                                        if (wantEnable && !hasPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            pendingNotifAction = "morning_dua"
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                        onUpdateSettings { st -> st.copy(morningAmalNotifEnabled = wantEnable) }
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("ফোকাস সমাপ্তি নোটিফিকেশন", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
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

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                DeenlipiTimePickerField(
                                    label = "নীরব শুরু",
                                    selectedTime24 = s.quietStart,
                                    onTimeSelected = { chosen ->
                                        onUpdateSettings { st -> st.copy(quietStart = chosen) }
                                        onShowToast("নীরব শুরু আপডেট হয়েছে")
                                    },
                                    defaultHour = 22,
                                    defaultMinute = 0,
                                    fieldTag = "profile_quiet_start_picker"
                                )
                                DeenlipiTimePickerField(
                                    label = "নীরব শেষ",
                                    selectedTime24 = s.quietEnd,
                                    onTimeSelected = { chosen ->
                                        onUpdateSettings { st -> st.copy(quietEnd = chosen) }
                                        onShowToast("নীরব শেষ আপডেট হয়েছে")
                                    },
                                    defaultHour = 5,
                                    defaultMinute = 0,
                                    fieldTag = "profile_quiet_end_picker"
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val res = ReminderService.sendLocalNotification(
                                            context,
                                            "দৈনিক স্মরণ",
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
                                    Text("টেস্ট নোটিফিকেশন", style = MaterialTheme.typography.labelSmall)
                                }

                                if (com.iqra.deenlipi.BuildConfig.DEBUG) {
                                    OutlinedButton(
                                        onClick = onTriggerOverlayTest,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("টেস্ট ওভারলে", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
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
                }
            }
        }

        // 5B. Support, Legal & Open-Source Licenses (separate LazyColumn item for smooth 320dp/1.3x scrolling)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "সহায়তা, নীতিমালা ও লাইসেন্স",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, android.net.Uri.parse(AppConfig.PLAY_STORE_MARKET_URI))
                                    )
                                }.onFailure {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, android.net.Uri.parse(AppConfig.PLAY_STORE_WEB_URL))
                                        )
                                    }
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_rate_app_btn")
                        ) {
                            Text("রেটিং দিন", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = android.net.Uri.parse("mailto:${AppConfig.SUPPORT_EMAIL}")
                                        putExtra(Intent.EXTRA_SUBJECT, "দ্বীনলিপি (Deenlipi) ফিডব্যাক")
                                    }
                                    context.startActivity(emailIntent)
                                }.onFailure {
                                    onShowToast("ইমেইল: ${AppConfig.SUPPORT_EMAIL}")
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_feedback_btn")
                        ) {
                            Text("ফিডব্যাক", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenPrivacyPolicy,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_privacy_policy_btn")
                        ) {
                            Text("গোপনীয়তা নীতি", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenTermsOfService,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_terms_btn")
                        ) {
                            Text("শর্তাবলি", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenAttribution,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_attribution_button")
                    ) {
                        Text("ক্রেডিট ও লাইসেন্স তথ্য", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }

    if (pendingCropAvatarUri != null || !pendingCropAvatarFilePath.isNullOrBlank()) {
        val rawCameraPath = pendingCropAvatarFilePath
        PhotoCropDialog(
            sourceUri = pendingCropAvatarUri,
            sourceFilePath = rawCameraPath,
            onCroppedFileReady = { croppedPath ->
                val savedPath = savePickedAvatarToInternalStorage(
                    context = context,
                    sourceUri = Uri.fromFile(File(croppedPath)),
                    previousPath = s.profileAvatarPath
                )
                runCatching { File(croppedPath).delete() }
                if (!rawCameraPath.isNullOrBlank()) {
                    runCatching { File(rawCameraPath).delete() }
                }
                pendingCropAvatarUri = null
                pendingCropAvatarFilePath = null
                if (!savedPath.isNullOrBlank()) {
                    onUpdateSettings { it.copy(profileAvatarPath = savedPath) }
                    onShowToast("প্রোফাইল ছবি সফলভাবে ক্রপ ও সংরক্ষিত হয়েছে")
                } else {
                    onShowToast("ছবি প্রক্রিয়াজাত করা যায়নি, অন্য একটি ছবি চেষ্টা করুন")
                }
            },
            onDismiss = {
                if (!rawCameraPath.isNullOrBlank()) {
                    runCatching { File(rawCameraPath).delete() }
                }
                pendingCropAvatarUri = null
                pendingCropAvatarFilePath = null
            }
        )
    }

    if (showAvatarSourceDialog) {
        AlertDialog(
            onDismissRequest = { showAvatarSourceDialog = false },
            title = { Text("প্রোফাইল ছবি নির্বাচন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            showAvatarSourceDialog = false
                            val target = RijalulFajrPhotoCardService.createCameraCaptureUri(context)
                            if (target != null) {
                                pendingAvatarCameraPath = target.second.absolutePath
                                runCatching { captureAvatarLauncher.launch(target.first) }.onFailure {
                                    pendingAvatarCameraPath = null
                                    onShowToast("ক্যামেরা চালু করা যায়নি")
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_avatar_camera_btn")
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ক্যামেরা দিয়ে ছবি তুলুন")
                    }
                    OutlinedButton(
                        onClick = {
                            showAvatarSourceDialog = false
                            pickAvatarLauncher.launch("image/*")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_avatar_gallery_btn")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("গ্যালারি থেকে নির্বাচন করুন")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAvatarSourceDialog = false }) { Text("বাতিল") }
            }
        )
    }

    if (showDistrictDialog) {
        DistrictSelectorDialog(
            currentDistrictId = s.districtId,
            onSelect = { id ->
                com.iqra.deenlipi.services.LocationLookupService.clearSavedAreaName(context)
                onUpdateSettings { it.copy(districtId = id, useGpsCoordinates = false) }
                showDistrictDialog = false
            },
            onSelectAutoLocation = { distId, lat, lon, areaLabel ->
                com.iqra.deenlipi.services.LocationLookupService.saveAreaName(context, areaLabel)
                onUpdateSettings {
                    it.copy(
                        districtId = distId,
                        useGpsCoordinates = true,
                        gpsLatitude = lat,
                        gpsLongitude = lon
                    )
                }
                showDistrictDialog = false
                onShowToast("লোকেশন আপডেট হয়েছে: $areaLabel")
            },
            onStatusMessage = { msg -> onShowToast(msg) },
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
            title = { Text("দ্বীনলিপি ব্যাকআপ JSON") },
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
        SampleDataLoadConfirmDialog(
            onConfirm = {
                showDemoConfirmDialog = false
                onLoadDemoData()
            },
            onDismiss = { showDemoConfirmDialog = false }
        )
    }

    if (showClearSampleConfirmDialog) {
        SampleDataClearConfirmDialog(
            onConfirm = {
                showClearSampleConfirmDialog = false
                onClearSampleData()
            },
            onDismiss = { showClearSampleConfirmDialog = false }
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
}
