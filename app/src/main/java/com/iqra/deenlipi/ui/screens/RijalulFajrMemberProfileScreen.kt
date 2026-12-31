package com.iqra.deenlipi.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.DawahContactEntity
import com.iqra.deenlipi.data.RijalulFajrAttendanceEntity
import com.iqra.deenlipi.services.DawahRijalulFajrService
import com.iqra.deenlipi.services.RijalulFajrChildProgress
import com.iqra.deenlipi.services.RijalulFajrDayLog
import com.iqra.deenlipi.services.RijalulFajrPhotoCardService
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SupportAmber
import java.io.File

private val MutedRose = Color(0xFFC24A4A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RijalulFajrMemberProfileScreen(
    progress: RijalulFajrChildProgress,
    attendances: List<RijalulFajrAttendanceEntity>,
    mosqueName: String,
    memberContacts: List<DawahContactEntity>,
    todayDateKey: String,
    onBack: () -> Unit,
    onSetAttendance: (dateKey: String, status: String?) -> Unit,
    onCallMember: () -> Unit,
    onEditMember: () -> Unit,
    onUpdatePhotoPath: (String) -> Unit,
    onOpenPhotoCard: (forceCertificate: Boolean) -> Unit,
    onAddMemberDawah: () -> Unit,
    onInvitePhotoCard: (DawahContactEntity) -> Unit,
    onFollowUpDone: (DawahContactEntity) -> Unit,
    onAdvanceStage: (DawahContactEntity) -> Unit,
    onShowToast: (String) -> Unit = {},
    canEditAttendance: Boolean = true,
    onDeleteMember: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val child = progress.child

    val memberHistory = remember(child, attendances, todayDateKey) {
        DawahRijalulFajrService.computeMemberHistory(
            child = child,
            attendanceRecords = attendances,
            todayDateKey = todayDateKey,
            calendarWindowDays = 40
        )
    }
    val liveProgress = memberHistory.progress.copy(
        rankPosition = progress.rankPosition,
        rankTierBn = progress.rankTierBn
    )
    val calendarLogs = remember(memberHistory.chronologicalLogs) {
        memberHistory.chronologicalLogs.takeLast(40)
    }
    val activeHistoryLogs = remember(memberHistory.chronologicalLogs) {
        memberHistory.chronologicalLogs
            .filter { it.status != DawahRijalulFajrService.ATTENDANCE_NOT_JOINED }
            .reversed()
    }

    var selectedDateKey by rememberSaveable(child.id) { mutableStateOf<String?>(null) }
    var showAllHistory by rememberSaveable(child.id) { mutableStateOf(false) }
    var showPhotoChooser by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pendingCameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCropFilePath by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingCropUri = uri
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val path = pendingCameraPath
        pendingCameraPath = null
        if (success && !path.isNullOrBlank()) {
            val file = File(path)
            if (file.exists() && file.length() > 0L) {
                pendingCropFilePath = path
            }
        }
    }

    if (pendingCropUri != null || pendingCropFilePath != null) {
        com.iqra.deenlipi.ui.dialogs.PhotoCropDialog(
            sourceUri = pendingCropUri,
            sourceFilePath = pendingCropFilePath,
            onCroppedFileReady = { croppedPath ->
                val oldCam = pendingCropFilePath
                pendingCropUri = null
                pendingCropFilePath = null
                if (!oldCam.isNullOrBlank() && oldCam != croppedPath) {
                    runCatching { File(oldCam).delete() }
                }
                if (croppedPath.isNotBlank()) {
                    onUpdatePhotoPath(croppedPath)
                    onShowToast("ছবি আপডেট হয়েছে")
                }
            },
            onDismiss = {
                pendingCropUri = null
                pendingCropFilePath = null
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("rijalul_member_profile_screen")
    ) {
        TopAppBar(
            windowInsets = WindowInsets(0, 0, 0, 0),
            title = {
                Text(
                    text = "মুসল্লি প্রোফাইল",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("member_profile_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                }
            },
            actions = {
                IconButton(
                    onClick = onCallMember,
                    modifier = Modifier.testTag("member_profile_call_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "কল করুন",
                        tint = if (child.guardianPhone.isNotBlank()) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (canEditAttendance) {
                    IconButton(
                        onClick = onEditMember,
                        modifier = Modifier.testTag("member_profile_edit_btn")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "এডিট")
                    }
                }
                IconButton(
                    onClick = { onOpenPhotoCard(liveProgress.hasCompletedGoal) },
                    modifier = Modifier.testTag("member_profile_card_btn")
                ) {
                    Icon(Icons.Default.Image, contentDescription = "ফটো কার্ড", tint = MaterialTheme.colorScheme.primary)
                }
                if (canEditAttendance && onDeleteMember != null) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("member_profile_delete_btn")
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "সদস্য মুছুন",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        if (showDeleteConfirm && onDeleteMember != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("মুসল্লি মুছে ফেলবেন?", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = "${child.childName}-এর নাম এই মসজিদের তালিকা থেকে মুছে ফেলতে চান?",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteConfirm = false
                            onDeleteMember()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("মুছে ফেলুন")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) { Text("বাতিল") }
                }
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .testTag("member_profile_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Calm Editorial Identity Header
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                ProfileLargeAvatar(
                                    name = child.childName,
                                    photoPath = child.photoPath,
                                    onClick = { if (canEditAttendance) showPhotoChooser = true }
                                )
                                if (canEditAttendance) {
                                    Surface(
                                        onClick = { showPhotoChooser = true },
                                        shape = CircleShape,
                                        color = DeepEmerald,
                                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
                                        modifier = Modifier
                                            .size(26.dp)
                                            .testTag("member_profile_change_photo_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.PhotoCamera,
                                                contentDescription = "ছবি বদলান",
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = child.childName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subParts = buildList {
                                    if (child.ageYears > 0) add("${BengaliFormat.number(child.ageYears)} বছর")
                                    if (liveProgress.rankPosition > 0) add("র‍্যাঙ্ক #${BengaliFormat.number(liveProgress.rankPosition)}")
                                    add(liveProgress.rankTierBn)
                                }
                                Text(
                                    text = subParts.joinToString(" · "),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                                val detailParts = buildList {
                                    add(mosqueName)
                                    if (child.guardianNameAndArea.isNotBlank()) add(child.guardianNameAndArea)
                                    if (child.fajrBuddyName.isNotBlank()) add("সাথী: ${child.fajrBuddyName}")
                                }
                                Text(
                                    text = detailParts.joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Compact Metadata & Quick Actions Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onCallMember,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (child.guardianPhone.isNotBlank()) child.guardianPhone else "নম্বর যোগ করুন",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = { onOpenPhotoCard(liveProgress.hasCompletedGoal) },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (liveProgress.hasCompletedGoal) "৪০-দিন সনদ" else "ফটো কার্ড",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        if (liveProgress.priorCompletedDays > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "শুরুর পূর্ব-সম্পন্ন: ${BengaliFormat.number(liveProgress.priorCompletedDays)} দিন (সংরক্ষিত)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 2. 40-Day Consecutive Challenge Progress & Today Quick Mark
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "৪০ দিন ধারাবাহিক চ্যালেঞ্জ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = BengaliFormat.number(liveProgress.currentStreakDays),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.testTag("member_profile_streak_value")
                                    )
                                    Text(
                                        text = " / ${BengaliFormat.number(liveProgress.goalDays)} দিন টানা",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (liveProgress.hasCompletedGoal) {
                                    PrimaryGreen.copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                }
                            ) {
                                Text(
                                    text = if (liveProgress.hasCompletedGoal) "লক্ষ্য সম্পন্ন" else liveProgress.milestoneLabelBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (liveProgress.hasCompletedGoal) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Clean minimal progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(liveProgress.progressFraction.coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(PrimaryGreen)
                            )
                        }

                        // Calm Streak Reset Banner (only if a gap broke an earlier streak)
                        if (liveProgress.lastMissedDateKey != null && liveProgress.streakResetCount > 0 && !liveProgress.hasCompletedGoal) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MutedRose.copy(alpha = 0.08f),
                                border = BorderStroke(0.6.dp, MutedRose.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("member_profile_streak_reset_notice")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = MutedRose,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${DawahRijalulFajrService.formatShortDateBn(liveProgress.lastMissedDateKey)} অনুপস্থিত থাকায় ধারাবাহিকতা ভেঙে নতুন করে শুরু হয়েছে।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // 3-Column Hairline Stats Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f))
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProfileStatCell(
                                value = "${BengaliFormat.number(liveProgress.bestStreakDays)} দিন",
                                label = "সর্বোচ্চ টানা",
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(0.8.dp)
                                    .height(28.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            )
                            ProfileStatCell(
                                value = "${BengaliFormat.number(liveProgress.totalPresentDays)} দিন",
                                label = "মোট উপস্থিত",
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(0.8.dp)
                                    .height(28.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            )
                            ProfileStatCell(
                                value = "${BengaliFormat.number(liveProgress.missedDaysCount)} / ${BengaliFormat.number(liveProgress.excusedDays)}",
                                label = "বিরতি / ওযর",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (canEditAttendance) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                            // Interactive Today Status Control (Imam & Representative only)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "আজকের হাজিরা (${DawahRijalulFajrService.formatShortDateBn(todayDateKey)})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val todaySt = liveProgress.todayStatus
                                    InteractiveStatusChip(
                                        label = "হাজির",
                                        selected = todaySt == DawahRijalulFajrService.ATTENDANCE_PRESENT,
                                        accentColor = PrimaryGreen,
                                        onClick = {
                                            val next = if (todaySt == DawahRijalulFajrService.ATTENDANCE_PRESENT) null
                                            else DawahRijalulFajrService.ATTENDANCE_PRESENT
                                            onSetAttendance(todayDateKey, next)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("member_profile_today_present_btn")
                                    )
                                    InteractiveStatusChip(
                                        label = "ওযর",
                                        selected = todaySt == DawahRijalulFajrService.ATTENDANCE_EXCUSED,
                                        accentColor = SupportAmber,
                                        onClick = {
                                            val next = if (todaySt == DawahRijalulFajrService.ATTENDANCE_EXCUSED) null
                                            else DawahRijalulFajrService.ATTENDANCE_EXCUSED
                                            onSetAttendance(todayDateKey, next)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("member_profile_today_excused_btn")
                                    )
                                    InteractiveStatusChip(
                                        label = "অনুপস্থিত",
                                        selected = todaySt == DawahRijalulFajrService.ATTENDANCE_ABSENT,
                                        accentColor = MutedRose,
                                        onClick = {
                                            val next = if (todaySt == DawahRijalulFajrService.ATTENDANCE_ABSENT) null
                                            else DawahRijalulFajrService.ATTENDANCE_ABSENT
                                            onSetAttendance(todayDateKey, next)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("member_profile_today_absent_btn")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Interactive 40-Day Visual Calendar Grid
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "৪০ দিনের উপস্থিতি বোর্ড",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "ডিসেম্বরসহ গত ৪০ দিনের যেকোনো তারিখে ট্যাপ করে হাজিরা দেখুন বা বদলান",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Compact Legend
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CalendarLegendDot(color = PrimaryGreen, label = "হাজির")
                            CalendarLegendDot(color = SupportAmber, label = "ওযর")
                            CalendarLegendDot(color = MutedRose, label = "বিরতি/মিস")
                        }

                        // 8 columns x 5 rows = 40 days
                        val rows = calendarLogs.chunked(8)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            rows.forEach { rowDays ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowDays.forEach { dayLog ->
                                        val isSelected = selectedDateKey == dayLog.dateKey
                                        DayGridCell(
                                            log = dayLog,
                                            isToday = dayLog.dateKey == todayDateKey,
                                            isSelected = isSelected,
                                            onClick = {
                                                selectedDateKey = if (isSelected) null else dayLog.dateKey
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("member_calendar_day_${dayLog.dateKey}")
                                        )
                                    }
                                    repeat(8 - rowDays.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        // Inline Interactive Day Editor Bar when a date is tapped
                        val selectedLog = calendarLogs.firstOrNull { it.dateKey == selectedDateKey }
                            ?: activeHistoryLogs.firstOrNull { it.dateKey == selectedDateKey }
                        AnimatedVisibility(visible = selectedLog != null) {
                            if (selectedLog != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("member_calendar_day_editor")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${selectedLog.shortDateBn} (${selectedLog.weekdayBn})",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = statusLabelBn(selectedLog),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = statusAccentColor(selectedLog.status),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        if (canEditAttendance) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                InteractiveStatusChip(
                                                    label = "হাজির",
                                                    selected = selectedLog.status == DawahRijalulFajrService.ATTENDANCE_PRESENT,
                                                    accentColor = PrimaryGreen,
                                                    onClick = { onSetAttendance(selectedLog.dateKey, DawahRijalulFajrService.ATTENDANCE_PRESENT) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("member_day_set_present")
                                                )
                                                InteractiveStatusChip(
                                                    label = "ওযর",
                                                    selected = selectedLog.status == DawahRijalulFajrService.ATTENDANCE_EXCUSED,
                                                    accentColor = SupportAmber,
                                                    onClick = { onSetAttendance(selectedLog.dateKey, DawahRijalulFajrService.ATTENDANCE_EXCUSED) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("member_day_set_excused")
                                                )
                                                InteractiveStatusChip(
                                                    label = "মিস",
                                                    selected = selectedLog.status == DawahRijalulFajrService.ATTENDANCE_ABSENT,
                                                    accentColor = MutedRose,
                                                    onClick = { onSetAttendance(selectedLog.dateKey, DawahRijalulFajrService.ATTENDANCE_ABSENT) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("member_day_set_absent")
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

            // 4. Streak Runs & Day-by-Day Attendance History
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "উপস্থিতি ও বিরতির হিস্ট্রি",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${BengaliFormat.number(activeHistoryLogs.size)} দিন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Streak Runs Strip (when multiple runs or at least 1 run exist)
                        if (memberHistory.streakRuns.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                memberHistory.streakRuns.forEach { run ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (run.isCurrent) {
                                            PrimaryGreen.copy(alpha = 0.1f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        },
                                        border = BorderStroke(
                                            0.6.dp,
                                            if (run.isCurrent) PrimaryGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = if (run.isCurrent) {
                                                    "চলমান ধারা · ${BengaliFormat.number(run.lengthDays)} দিন"
                                                } else {
                                                    "পূর্ববর্তী ধারা · ${BengaliFormat.number(run.lengthDays)} দিন"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (run.isCurrent) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                                            )
                                            val rangeText = if (run.brokenByDateKey != null) {
                                                "বিরতি: ${DawahRijalulFajrService.formatShortDateBn(run.brokenByDateKey)}"
                                            } else {
                                                "${DawahRijalulFajrService.formatShortDateBn(run.startDateKey)} – ${DawahRijalulFajrService.formatShortDateBn(run.endDateKey)}"
                                            }
                                            Text(
                                                text = rangeText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.sp,
                                                color = if (run.brokenByDateKey != null) MutedRose else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (activeHistoryLogs.isEmpty()) {
                            Text(
                                text = "এখনো হাজিরার কোনো রেকর্ড নেই। উপরের বাটন থেকে আজকের উপস্থিতি যুক্ত করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val visibleLogs = if (showAllHistory) activeHistoryLogs else activeHistoryLogs.take(10)
                            visibleLogs.forEachIndexed { idx, log ->
                                if (idx > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedDateKey = log.dateKey }
                                        .padding(vertical = 8.dp, horizontal = 4.dp)
                                        .testTag("member_history_row_${log.dateKey}"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(statusAccentColor(log.status))
                                        )
                                        Column {
                                            Text(
                                                text = "${log.shortDateBn} · ${log.weekdayBn}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            if (log.brokeStreak) {
                                                Text(
                                                    text = "ধারাবাহিকতা ভেঙেছে — পরদিন নতুন গণনা",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MutedRose
                                                )
                                            }
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = statusAccentColor(log.status).copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = statusLabelBn(log),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = statusAccentColor(log.status),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            if (activeHistoryLogs.size > 10) {
                                TextButton(
                                    onClick = { showAllHistory = !showAllHistory },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text(
                                        text = if (showAllHistory) {
                                            "সংক্ষিপ্ত করুন"
                                        } else {
                                            "সব ইতিহাস দেখুন (${BengaliFormat.number(activeHistoryLogs.size)} দিন)"
                                        },
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Dawah Mission & History Section
            item {
                val targetCount = child.dawahTargetCount.coerceAtLeast(1)
                val completedInvites = memberContacts.size
                val dawahFraction = (completedInvites.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "দাওয়াত মিশন ও হিস্ট্রি",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${BengaliFormat.number(completedInvites)} / ${BengaliFormat.number(targetCount)} জন",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("member_dawah_progress_count")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(dawahFraction.coerceAtLeast(if (completedInvites > 0) 0.06f else 0f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(PrimaryGreen)
                            )
                        }

                        Button(
                            onClick = onAddMemberDawah,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("member_detail_add_dawah_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("নতুন দাওয়াত যোগ ও কার্ড", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }

                        if (memberContacts.isEmpty()) {
                            Text(
                                text = "এখনো ${child.childName}-এর পক্ষ থেকে কোনো দাওয়াত এন্ট্রি করা হয়নি।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            memberContacts.forEach { contact ->
                                val isRegular = contact.stage == DawahRijalulFajrService.STAGE_REGULAR
                                val isDue = !isRegular && contact.followUpDateKey.isNotBlank() && contact.followUpDateKey <= todayDateKey
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
                                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier.testTag("member_dawah_history_item_${contact.id}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = contact.personName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${contact.relationOrArea} · ${BengaliFormat.number(contact.outreachCount)} বার",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isRegular) PrimaryGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
                                            ) {
                                                Text(
                                                    text = DawahRijalulFajrService.stageLabelBn(contact.stage),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedButton(
                                                onClick = { onInvitePhotoCard(contact) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("কার্ড", style = MaterialTheme.typography.labelSmall)
                                            }
                                            if (isDue) {
                                                OutlinedButton(
                                                    onClick = { onFollowUpDone(contact) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("খোঁজ সম্পন্ন", style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                            if (!isRegular) {
                                                Button(
                                                    onClick = { onAdvanceStage(contact) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("পরবর্তী ধাপ", style = MaterialTheme.typography.labelSmall)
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

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showPhotoChooser) {
        AlertDialog(
            onDismissRequest = { showPhotoChooser = false },
            title = { Text("প্রোফাইল ছবি নির্বাচন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            showPhotoChooser = false
                            val target = RijalulFajrPhotoCardService.createCameraCaptureUri(context)
                            if (target != null) {
                                pendingCameraPath = target.second.absolutePath
                                runCatching { cameraLauncher.launch(target.first) }.onFailure {
                                    pendingCameraPath = null
                                    onShowToast("ক্যামেরা চালু করা যায়নি")
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ক্যামেরা দিয়ে ছবি তুলুন")
                    }
                    OutlinedButton(
                        onClick = {
                            showPhotoChooser = false
                            galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("গ্যালারি থেকে নির্বাচন করুন")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoChooser = false }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun ProfileLargeAvatar(
    name: String,
    photoPath: String,
    onClick: () -> Unit
) {
    val bmp: Bitmap? = remember(photoPath) {
        if (photoPath.isNotBlank() && File(photoPath).exists()) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeFile(photoPath, opts)
            }.getOrNull()
        } else null
    }
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(PrimaryGreen.copy(alpha = 0.12f))
            .border(1.5.dp, PrimaryGreen.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = name.trim().firstOrNull()?.toString() ?: "ফ",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ProfileStatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun InteractiveStatusChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accentColor else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.dp else 0.8.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DayGridCell(
    log: RijalulFajrDayLog,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when (log.status) {
        DawahRijalulFajrService.ATTENDANCE_PRESENT -> PrimaryGreen
        DawahRijalulFajrService.ATTENDANCE_EXCUSED -> SupportAmber.copy(alpha = 0.18f)
        DawahRijalulFajrService.ATTENDANCE_ABSENT -> MutedRose.copy(alpha = 0.14f)
        DawahRijalulFajrService.ATTENDANCE_PENDING -> PrimaryGreen.copy(alpha = 0.08f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    }
    val txtColor = when (log.status) {
        DawahRijalulFajrService.ATTENDANCE_PRESENT -> Color.White
        DawahRijalulFajrService.ATTENDANCE_EXCUSED -> SupportAmber
        DawahRijalulFajrService.ATTENDANCE_ABSENT -> MutedRose
        DawahRijalulFajrService.ATTENDANCE_PENDING -> PrimaryGreen
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    }
    val borderColor = when {
        isSelected -> MaterialTheme.colorScheme.onSurface
        isToday -> PrimaryGreen
        log.status == DawahRijalulFajrService.ATTENDANCE_ABSENT -> MutedRose.copy(alpha = 0.45f)
        log.status == DawahRijalulFajrService.ATTENDANCE_EXCUSED -> SupportAmber.copy(alpha = 0.5f)
        else -> Color.Transparent
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(
                width = if (isSelected) 1.8.dp else if (isToday) 1.2.dp else 0.7.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = log.dayNumberBn,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            fontWeight = if (log.status == DawahRijalulFajrService.ATTENDANCE_PRESENT || isToday) FontWeight.Bold else FontWeight.Medium,
            color = txtColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false
        )
    }
}

private fun statusAccentColor(status: String): Color = when (status) {
    DawahRijalulFajrService.ATTENDANCE_PRESENT -> PrimaryGreen
    DawahRijalulFajrService.ATTENDANCE_EXCUSED -> SupportAmber
    DawahRijalulFajrService.ATTENDANCE_ABSENT -> MutedRose
    else -> Color(0xFF64748B)
}

private fun statusLabelBn(log: RijalulFajrDayLog): String = when (log.status) {
    DawahRijalulFajrService.ATTENDANCE_PRESENT -> if (log.streakDayNumber > 0) {
        "হাজির · দিন ${BengaliFormat.number(log.streakDayNumber)}"
    } else "হাজির"
    DawahRijalulFajrService.ATTENDANCE_EXCUSED -> "ওযর (অক্ষুণ্ণ)"
    DawahRijalulFajrService.ATTENDANCE_ABSENT -> if (log.brokeStreak) "বিরতি (রিসেট)" else "অনুপস্থিত"
    DawahRijalulFajrService.ATTENDANCE_PENDING -> "আজ অপেক্ষমাণ"
    else -> "পূর্বের দিন"
}
