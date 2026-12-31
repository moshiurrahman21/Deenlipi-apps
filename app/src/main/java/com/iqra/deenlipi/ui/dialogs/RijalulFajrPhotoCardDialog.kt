package com.iqra.deenlipi.ui.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.services.RijalulCardMode
import com.iqra.deenlipi.services.RijalulCardTheme
import com.iqra.deenlipi.services.RijalulFajrPhotoCardService
import com.iqra.deenlipi.services.RijalulPhotoCardInput
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RijalulFajrPhotoCardDialog(
    initialInput: RijalulPhotoCardInput,
    onDismiss: () -> Unit,
    onSavePhotoPath: ((String) -> Unit)? = null,
    onShowToast: (String) -> Unit = { }
) {
    val context = LocalContext.current

    var modeId by rememberSaveable(initialInput.mode.id) { mutableStateOf(initialInput.mode.id) }
    val mode = remember(modeId) {
        RijalulCardMode.entries.firstOrNull { it.id == modeId } ?: RijalulCardMode.DAILY_HERO
    }
    var userPickedThemeManually by rememberSaveable(initialInput.mode.id) { mutableStateOf(false) }
    var themeId by rememberSaveable(initialInput.mode.id, initialInput.theme.id) {
        mutableStateOf(
            if (initialInput.mode == RijalulCardMode.CERTIFICATE_40 && initialInput.theme == RijalulCardTheme.EMERALD_NOOR) {
                RijalulCardTheme.IVORY_MINIMAL.id
            } else {
                initialInput.theme.id
            }
        )
    }
    val theme = remember(themeId) {
        RijalulCardTheme.entries.firstOrNull { it.id == themeId } ?: RijalulCardTheme.IVORY_MINIMAL
    }

    var personName by rememberSaveable(initialInput.personName, initialInput.mode.id) { mutableStateOf(initialInput.personName) }
    var mosqueName by rememberSaveable(initialInput.mosqueName) {
        mutableStateOf(RijalulFajrPhotoCardService.getSavedMosqueName(context, initialInput.mosqueName))
    }
    var daysText by rememberSaveable(initialInput.currentDays, initialInput.personName) { mutableStateOf(initialInput.currentDays.toString()) }
    var goalText by rememberSaveable(initialInput.goalDays) { mutableStateOf(initialInput.goalDays.toString()) }
    var congregationText by rememberSaveable(initialInput.congregationCount, initialInput.mode.id) {
        mutableStateOf(if (initialInput.congregationCount > 0) initialInput.congregationCount.toString() else "")
    }
    var fajrTimeText by rememberSaveable(initialInput.fajrTimeText) {
        mutableStateOf(RijalulFajrPhotoCardService.getSavedFajrTime(context, initialInput.fajrTimeText))
    }
    var mosqueCodeText by rememberSaveable(initialInput.mosqueCode) {
        mutableStateOf(initialInput.mosqueCode.ifBlank { "RF-40" })
    }
    var invitationText by rememberSaveable(initialInput.invitationText, initialInput.mode.id) { mutableStateOf(initialInput.invitationText) }
    var organizerText by rememberSaveable(initialInput.guardianOrTeam) { mutableStateOf(initialInput.guardianOrTeam) }
    var imamName by rememberSaveable(initialInput.imamName) {
        mutableStateOf(RijalulFajrPhotoCardService.getSavedImamName(context, initialInput.imamName))
    }
    var issuerAuthority by rememberSaveable(initialInput.issuerAuthority) {
        mutableStateOf(RijalulFajrPhotoCardService.getSavedIssuerAuthority(context, initialInput.issuerAuthority))
    }
    var photoPath by rememberSaveable(initialInput.photoPath, initialInput.mode.id) { mutableStateOf(initialInput.photoPath) }
    var showLampGrid by rememberSaveable { mutableStateOf(initialInput.showLampGrid) }
    var showExtraCustomize by rememberSaveable { mutableStateOf(false) }
    var pendingCameraPath by rememberSaveable { mutableStateOf<String?>(null) }

    fun persistReusableFields() {
        RijalulFajrPhotoCardService.saveMosqueName(context, mosqueName)
        RijalulFajrPhotoCardService.saveFajrTime(context, fajrTimeText)
        RijalulFajrPhotoCardService.saveImamName(context, imamName)
        RijalulFajrPhotoCardService.saveIssuerAuthority(context, issuerAuthority)
    }

    fun handleIncomingPhotoUri(uri: Uri) {
        val preserveWide = mode == RijalulCardMode.GROUP_FAJR || mode == RijalulCardMode.DAWAH_INVITE
        val savedPath = if (preserveWide) {
            RijalulFajrPhotoCardService.savePickedGroupPhotoToAppStorage(
                context = context,
                uri = uri,
                keyPrefix = "card_wide_${mode.id.lowercase()}"
            )
        } else {
            RijalulFajrPhotoCardService.savePickedPhotoToAppStorage(
                context = context,
                uri = uri,
                keyPrefix = "card_${personName.ifBlank { "hero" }}"
            )
        }
        if (savedPath != null) {
            photoPath = savedPath
            if (!preserveWide) {
                onSavePhotoPath?.invoke(savedPath)
            }
        } else {
            val msg = "ছবি লোড করা যায়নি"
            onShowToast(msg)
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    val saveGalleryAction = rememberGallerySaveAction { msg ->
        onShowToast(msg)
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handleIncomingPhotoUri(uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capturedPath = pendingCameraPath
        pendingCameraPath = null
        if (success && !capturedPath.isNullOrBlank()) {
            val file = File(capturedPath)
            if (file.exists() && file.length() > 0L) {
                handleIncomingPhotoUri(Uri.fromFile(file))
                runCatching { file.delete() }
            }
        }
    }

    val currentInput = remember(
        mode,
        theme,
        personName,
        mosqueName,
        daysText,
        goalText,
        congregationText,
        fajrTimeText,
        mosqueCodeText,
        invitationText,
        organizerText,
        imamName,
        issuerAuthority,
        photoPath,
        showLampGrid
    ) {
        val currentDays = daysText.toIntOrNull()?.coerceAtLeast(0) ?: initialInput.currentDays
        val goalDays = goalText.toIntOrNull()?.coerceIn(7, 365) ?: initialInput.goalDays
        val congCount = congregationText.toIntOrNull()?.coerceIn(0, 9999) ?: 0
        RijalulPhotoCardInput(
            mode = mode,
            theme = theme,
            personName = personName,
            mosqueName = mosqueName,
            currentDays = currentDays,
            goalDays = goalDays,
            streakDays = if (currentDays == initialInput.currentDays) initialInput.streakDays else currentDays,
            invitationText = invitationText,
            fajrTimeText = fajrTimeText,
            guardianOrTeam = organizerText,
            photoPath = photoPath,
            dateLabelBn = initialInput.dateLabelBn,
            showLampGrid = showLampGrid,
            campaignTitle = initialInput.campaignTitle,
            imamName = imamName,
            issuerAuthority = issuerAuthority,
            rankNumber = initialInput.rankNumber,
            rankTierBn = initialInput.rankTierBn,
            congregationCount = congCount,
            serialNumber = initialInput.serialNumber,
            mosqueCode = mosqueCodeText
        )
    }

    val previewBitmap = remember(currentInput) {
        RijalulFajrPhotoCardService.renderCardBitmap(context, currentInput)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true)
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .testTag("rijalul_photo_card_dialog"),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = "ফটো কার্ড স্টুডিও",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (mode) {
                                    RijalulCardMode.GROUP_FAJR -> "দলগত ফজর জামাত কার্ড"
                                    RijalulCardMode.DAWAH_INVITE -> "ফজরের সাদর দাওয়াতি কার্ড"
                                    RijalulCardMode.ATTENDANCE_40_CARD -> "৪০-দিন ডিজিটাল হাজিরা ও QR কার্ড"
                                    RijalulCardMode.FB_PROFILE_FRAME -> "ফেসবুক প্রোফাইল ফ্রেম"
                                    RijalulCardMode.MOSQUE_WALL_POSTER -> "মসজিদ দেয়াল পোস্টার ও QR"
                                    RijalulCardMode.CERTIFICATE_40 -> "প্রিন্ট-যোগ্য এ৪ সম্মাননা সনদ"
                                    RijalulCardMode.DAILY_HERO -> "দৈনিক ফজর অগ্রগতি কার্ড"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("rijalul_photo_card_close_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
            ) {
                // Scrollable Card Preview & Restrained Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 4 Clean Card Modes
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RijalulCardMode.entries
                            .filter { it != RijalulCardMode.CERTIFICATE_40 }
                            .forEach { cardMode ->
                            val selected = mode == cardMode
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    modeId = cardMode.id
                                    if (!userPickedThemeManually) {
                                        themeId = when (cardMode) {
                                            RijalulCardMode.CERTIFICATE_40, RijalulCardMode.DAWAH_INVITE -> RijalulCardTheme.IVORY_MINIMAL.id
                                            RijalulCardMode.GROUP_FAJR, RijalulCardMode.ATTENDANCE_40_CARD, RijalulCardMode.FB_PROFILE_FRAME, RijalulCardMode.MOSQUE_WALL_POSTER -> RijalulCardTheme.EMERALD_NOOR.id
                                            RijalulCardMode.DAILY_HERO -> initialInput.theme.id
                                        }
                                    }
                                    val isDefaultQuote = invitationText in RijalulFajrPhotoCardService.CALL_TO_ACTION_PRESETS ||
                                        invitationText in RijalulFajrPhotoCardService.INVITE_PRESETS ||
                                        invitationText in RijalulFajrPhotoCardService.GROUP_FAJR_MOTIVATION_PRESETS ||
                                        invitationText.isBlank()
                                    if (isDefaultQuote) {
                                        invitationText = when (cardMode) {
                                            RijalulCardMode.DAWAH_INVITE -> RijalulFajrPhotoCardService.INVITE_PRESETS.first()
                                            RijalulCardMode.GROUP_FAJR -> RijalulFajrPhotoCardService.GROUP_FAJR_MOTIVATION_PRESETS.first()
                                            else -> RijalulFajrPhotoCardService.CALL_TO_ACTION_PRESETS.first()
                                        }
                                    }
                                },
                                label = {
                                    Text(
                                        text = cardMode.labelBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepEmerald,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("card_mode_${cardMode.id}")
                            )
                        }
                    }

                    // Crisp Live Preview
                    val previewAspect = (previewBitmap.width.toFloat() / previewBitmap.height.toFloat()).coerceIn(0.65f, 1.5f)
                    val isCertMode = mode == RijalulCardMode.CERTIFICATE_40
                    Surface(
                        shape = RoundedCornerShape(if (isCertMode) 8.dp else 14.dp),
                        shadowElevation = 4.dp,
                        border = BorderStroke(
                            width = 0.8.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth(if (isCertMode) 0.70f else 0.78f)
                            .aspectRatio(previewAspect)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        Image(
                            bitmap = previewBitmap.asImageBitmap(),
                            contentDescription = "রিজালুল ফজর কার্ড প্রিভিউ",
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.High,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("rijalul_photo_card_preview")
                        )
                    }

                    // Theme Swatches Row (6 curated palettes)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RijalulCardTheme.entries.forEach { swatch ->
                            val isSelected = theme == swatch
                            val bgCol = Color(android.graphics.Color.parseColor(swatch.bgBottomHex))
                            val accentCol = Color(android.graphics.Color.parseColor(swatch.accentHex))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(bgCol)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        themeId = swatch.id
                                        userPickedThemeManually = true
                                    }
                                    .testTag("card_theme_${swatch.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = swatch.titleBn,
                                        tint = accentCol,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Clean 1-Tap Photo Actions: Direct Camera + Gallery + Clear
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                val target = RijalulFajrPhotoCardService.createCameraCaptureUri(context)
                                if (target != null) {
                                    pendingCameraPath = target.second.absolutePath
                                    runCatching { cameraLauncher.launch(target.first) }.onFailure {
                                        pendingCameraPath = null
                                        onShowToast("ক্যামেরা চালু করা যায়নি")
                                    }
                                } else {
                                    onShowToast("ক্যামেরা প্রস্তুত করা যায়নি")
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rijalul_card_camera_btn")
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ক্যামেরা", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rijalul_card_pick_photo_btn")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("গ্যালারি", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                        }

                        if (photoPath.isNotBlank()) {
                            TextButton(
                                onClick = { photoPath = "" },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("সরান", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    // Essential Primary Inputs (Clean, Single-Line Labels)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = personName,
                            onValueChange = { personName = it },
                            label = {
                                Text(
                                    text = if (mode == RijalulCardMode.GROUP_FAJR) "দলের নাম" else "নাম",
                                    maxLines = 1
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rijalul_card_name_input")
                        )
                        OutlinedTextField(
                            value = mosqueName,
                            onValueChange = {
                                mosqueName = it
                                RijalulFajrPhotoCardService.saveMosqueName(context, it)
                            },
                            label = { Text("মসজিদ / এলাকা", maxLines = 1) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rijalul_card_mosque_input")
                        )
                    }

                    when (mode) {
                        RijalulCardMode.GROUP_FAJR -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = daysText,
                                    onValueChange = { daysText = it.filter { ch -> ch.isDigit() }.take(3) },
                                    label = { Text("দিন", maxLines = 1) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(0.75f)
                                )
                                OutlinedTextField(
                                    value = goalText,
                                    onValueChange = { goalText = it.filter { ch -> ch.isDigit() }.take(3) },
                                    label = { Text("লক্ষ্য", maxLines = 1) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(0.75f)
                                )
                                OutlinedTextField(
                                    value = congregationText,
                                    onValueChange = { congregationText = it.filter { ch -> ch.isDigit() }.take(4) },
                                    label = { Text("উপস্থিতি (জন)", maxLines = 1) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .testTag("rijalul_card_congregation_input")
                                )
                            }
                        }

                        RijalulCardMode.DAWAH_INVITE, RijalulCardMode.MOSQUE_WALL_POSTER -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = fajrTimeText,
                                    onValueChange = {
                                        fajrTimeText = it
                                        RijalulFajrPhotoCardService.saveFajrTime(context, it)
                                    },
                                    label = { Text("ফজর জামাত", maxLines = 1) },
                                    placeholder = { Text("ভোর ৫:১৫") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.2f)
                                )
                                if (mode == RijalulCardMode.MOSQUE_WALL_POSTER) {
                                    OutlinedTextField(
                                        value = mosqueCodeText,
                                        onValueChange = { mosqueCodeText = it.take(12) },
                                        label = { Text("মসজিদ কোড", maxLines = 1) },
                                        singleLine = true,
                                        modifier = Modifier.weight(0.8f)
                                    )
                                }
                            }
                        }

                        RijalulCardMode.DAILY_HERO,
                        RijalulCardMode.ATTENDANCE_40_CARD,
                        RijalulCardMode.FB_PROFILE_FRAME,
                        RijalulCardMode.CERTIFICATE_40 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = daysText,
                                    onValueChange = { daysText = it.filter { ch -> ch.isDigit() }.take(3) },
                                    label = { Text("কত দিন", maxLines = 1) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = goalText,
                                    onValueChange = { goalText = it.filter { ch -> ch.isDigit() }.take(3) },
                                    label = { Text("লক্ষ্য দিন", maxLines = 1) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Clean Expandable Secondary Customizations (keeps dialog calm & uncluttered!)
                    Surface(
                        onClick = { showExtraCustomize = !showExtraCustomize },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (mode == RijalulCardMode.CERTIFICATE_40) {
                                    "ইমাম, কর্তৃপক্ষ ও অভিভাবক তথ্য"
                                } else {
                                    "বার্তা, আয়োজক ও অতিরিক্ত কাস্টমাইজ"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = if (showExtraCustomize) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    AnimatedVisibility(visible = showExtraCustomize) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (mode == RijalulCardMode.CERTIFICATE_40) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = imamName,
                                        onValueChange = {
                                            imamName = it
                                            RijalulFajrPhotoCardService.saveImamName(context, it)
                                        },
                                        label = { Text("ইমাম সাহেবের নাম") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("rijalul_card_imam_input")
                                    )
                                    OutlinedTextField(
                                        value = issuerAuthority,
                                        onValueChange = {
                                            issuerAuthority = it
                                            RijalulFajrPhotoCardService.saveIssuerAuthority(context, it)
                                        },
                                        label = { Text("প্রদানকারী কর্তৃপক্ষ") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("rijalul_card_issuer_input")
                                    )
                                }
                                OutlinedTextField(
                                    value = organizerText,
                                    onValueChange = { organizerText = it },
                                    label = { Text("পিতা / অভিভাবকের নাম (ঐচ্ছিক)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                val tagPresets = when (mode) {
                                    RijalulCardMode.DAWAH_INVITE -> RijalulFajrPhotoCardService.INVITE_PRESETS
                                    RijalulCardMode.GROUP_FAJR -> RijalulFajrPhotoCardService.GROUP_FAJR_MOTIVATION_PRESETS
                                    else -> RijalulFajrPhotoCardService.CALL_TO_ACTION_PRESETS
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    tagPresets.forEach { preset ->
                                        FilterChip(
                                            selected = invitationText == preset,
                                            onClick = { invitationText = preset },
                                            label = { Text(preset, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = invitationText,
                                    onValueChange = { invitationText = it },
                                    label = { Text("উদ্বুদ্ধকরণ বার্তা") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = organizerText,
                                        onValueChange = { organizerText = it },
                                        label = { Text("আয়োজক / আহ্বায়ক") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (mode != RijalulCardMode.DAWAH_INVITE) {
                                        FilterChip(
                                            selected = showLampGrid,
                                            onClick = { showLampGrid = !showLampGrid },
                                            label = { Text("৪০ ডট", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (mode == RijalulCardMode.GROUP_FAJR) {
                        OutlinedButton(
                            onClick = {
                                val caption = RijalulFajrPhotoCardService.buildGroupFajrShareCaptionBn(currentInput)
                                runCatching {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("Deenlipi Group Caption", caption))
                                }
                                val msg = "ফেসবুক পোস্ট ক্যাপশন কপি হয়েছে"
                                onShowToast(msg)
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rijalul_card_copy_caption_btn")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ফেসবুক গ্রুপ ক্যাপশন কপি করুন", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                // Pinned Sticky Bottom Save + Share Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            persistReusableFields()
                            saveGalleryAction(previewBitmap)
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("rijalul_card_save_gallery_btn")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("গ্যালারিতে সেভ", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                    }

                    Button(
                        onClick = {
                            persistReusableFields()
                            val customCaption = if (mode == RijalulCardMode.GROUP_FAJR) {
                                RijalulFajrPhotoCardService.buildGroupFajrShareCaptionBn(currentInput)
                            } else {
                                null
                            }
                            val res = RijalulFajrPhotoCardService.sharePhotoCard(
                                context = context,
                                bitmap = previewBitmap,
                                personName = personName.ifBlank { "রিজালুল ফজর সাথী" },
                                mode = mode,
                                customCaption = customCaption
                            )
                            res.onFailure { err ->
                                val msg = err.message ?: "শেয়ার করা যায়নি"
                                onShowToast(msg)
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("rijalul_card_share_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("শেয়ার করুন", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
