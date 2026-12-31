package com.iqra.deenlipi.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.CloudChatMessage
import com.iqra.deenlipi.services.CloudMemberDawahLog
import com.iqra.deenlipi.services.CloudMosque
import com.iqra.deenlipi.services.CloudMosqueCampaign
import com.iqra.deenlipi.services.CloudMosqueCheckin
import com.iqra.deenlipi.services.CloudMosqueMember
import com.iqra.deenlipi.services.CloudMosqueNotice
import com.iqra.deenlipi.services.CloudPrivateContact
import com.iqra.deenlipi.services.DawahRijalulFajrService
import com.iqra.deenlipi.services.MosqueCloudRepository
import com.iqra.deenlipi.services.MosqueCommunityProfile
import com.iqra.deenlipi.services.MosqueCommunityService
import com.iqra.deenlipi.services.NetworkConnectivityObserver
import com.iqra.deenlipi.services.QrCodeUtility
import com.iqra.deenlipi.services.ReminderService
import com.iqra.deenlipi.services.RijalulFajrPhotoCardService
import com.iqra.deenlipi.ui.components.CreateMosqueCampaignDialog
import com.iqra.deenlipi.ui.components.MosqueCampaignChallengeSection
import com.iqra.deenlipi.ui.dialogs.PhotoCropDialog
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.workers.SyncWorker
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val IMAM_TITLE_PRESETS = listOf("খতিব ও ইমাম", "পেশ ইমাম", "ইমাম", "মসজিদ জিম্মাদার")
private val MEMBER_TITLE_PRESETS = listOf("মুসল্লি", "প্রতিনিধি", "হালকা আমীর", "মুয়াজ্জিন")
private val URGENT_NOTICE_PRESETS = listOf(
    "আজ ফজর জামাত নির্ধারিত সময়ে অনুষ্ঠিত হবে — সবাই দ্রুত চলে আসুন।",
    "ফজরের পর দাওয়াহ ও নাস্তার বিশেষ আয়োজন রয়েছে।",
    "জরুরি: ফজর জামাতের সময় পরিবর্তন হয়েছে — নতুন সময় দেখে নিন।"
)

/**
 * Clean Multi-Page Live Mosque Community Portal:
 * - Scan-to-Login Mosque Entry + Clean Logout / Switch Account ID
 * - Dedicated Imam & Representative Control Panel with Urgent Push Notices
 * - Facebook Messenger-style Live Group Chat showing personal Name + Title/পদবি
 * - Live Attendance + Inline Dawah History + 1-Tap Opt-In Community Calling
 * - District & National Leaderboards + Scannable Digital QR Pass
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MosqueCommunityLiveScreen(
    todayDateKey: String = BengaliFormat.todayDateKey(),
    defaultMosqueName: String = "",
    defaultUserName: String = "",
    onOpenWallPoster: (mosqueName: String, joinCode: String, fajrTime: String) -> Unit = { _, _, _ -> },
    onOpenPhotoCardStudio: () -> Unit = {},
    onOpenBarakahFund: () -> Unit = {},
    onShowToast: (String) -> Unit = {},
    initialOverrideMosque: CloudMosque? = null,
    initialOverrideMembers: List<CloudMosqueMember> = emptyList(),
    initialOverrideMyUid: String? = null,
    initialOverrideCheckins: Map<String, CloudMosqueCheckin> = emptyMap(),
    initialOverrideCampaigns: List<CloudMosqueCampaign> = emptyList(),
    overrideOnlineState: Boolean? = null,
    localChildrenToSync: List<com.iqra.deenlipi.data.RijalulFajrChildEntity> = emptyList(),
    localPresentChildIdsToday: Set<String> = emptySet(),
    localMemberTotalPresentDays: Map<String, Int> = emptyMap(),
    initialPage: Int = 0,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var connectedCode by rememberSaveable {
        mutableStateOf(
            initialOverrideMosque?.joinCode ?: MosqueCloudRepository.getConnectedMosqueCode(context)
        )
    }
    var myUid by rememberSaveable {
        mutableStateOf(initialOverrideMyUid ?: MosqueCloudRepository.getSavedUid(context))
    }
    var myAuthUid by rememberSaveable {
        mutableStateOf(
            if (MosqueCloudRepository.isFirebaseAvailable(context)) {
                runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
            } else ""
        )
    }
    var myLoginId by rememberSaveable {
        mutableStateOf(MosqueCloudRepository.getSavedLoginId(context))
    }
    var myDisplayName by rememberSaveable {
        mutableStateOf(
            MosqueCloudRepository.getSavedDisplayName(context)
                .ifBlank { defaultUserName }
        )
    }
    var myTitleBn by rememberSaveable {
        mutableStateOf(MosqueCloudRepository.getSavedTitleBn(context))
    }
    var activePage by rememberSaveable { mutableIntStateOf(initialPage) } // 0: পেন্ডিং/হাজিরা, 1: চ্যাট, 2: নোটিশ, 3: র‍্যাঙ্কিং হাব, 4: QR, 5: সেটিংস
    var previousPage by rememberSaveable { mutableIntStateOf(if (initialPage in setOf(0, 3)) initialPage else 3) }
    var editingCampaign by remember { mutableStateOf<CloudMosqueCampaign?>(null) }
    var deletingCampaign by remember { mutableStateOf<CloudMosqueCampaign?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showSelfDeleteSelectDialog by remember { mutableStateOf(false) }
    var showSelfDeleteConfirmDialog by remember { mutableStateOf(false) }
    var selfDeletePhoneChecked by remember { mutableStateOf(true) }
    var selfDeleteAccountChecked by remember { mutableStateOf(true) }
    var selfDeletePinInput by remember { mutableStateOf("") }
    var selfDeleteError by remember { mutableStateOf<String?>(null) }
    var selfDeleteBusy by remember { mutableStateOf(false) }
    var showAddOfflineMemberDialog by remember { mutableStateOf(false) }
    var showNoticesBellDialog by remember { mutableStateOf(false) }
    var selectedDetailMember by remember { mutableStateOf<CloudMosqueMember?>(null) }
    var memberPhotoVersion by remember { mutableIntStateOf(0) }
    val localOfflineStatuses = remember(connectedCode, todayDateKey) {
        androidx.compose.runtime.mutableStateMapOf<String, String>()
    }
    var newlyCreatedIdNotice by remember { mutableStateOf<String?>(null) }
    var loginErrorMessage by remember { mutableStateOf<String?>(null) }
    var manualNetRetryTick by remember { mutableIntStateOf(0) }

    val observedOnline by remember {
        NetworkConnectivityObserver.observeIsConnected(context)
    }.collectAsState(initial = NetworkConnectivityObserver.isInternetConnected(context))
    val isOnline = overrideOnlineState ?: (observedOnline && manualNetRetryTick >= 0)

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Continues regardless; notifications appear when permission is granted */ }

    fun ensureNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderService.hasNotificationPermission(context)
        ) {
            runCatching { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
        }
    }

    LaunchedEffect(connectedCode, isOnline) {
        if (connectedCode.isNotBlank() && initialOverrideMosque == null) {
            if (isOnline) {
                SyncWorker.enqueueImmediateSync(context)
            }
            if (myAuthUid.isBlank()) {
                MosqueCloudRepository.ensureSignedIn(context).onSuccess { uid ->
                    myAuthUid = uid
                    if (myUid.isBlank()) myUid = uid
                }
            }
            MosqueCloudRepository.startUrgentNoticeMonitor(context)
            ensureNotificationPermissionIfNeeded()
        }
    }

    // Load persisted offline attendance records from Room using exact "${dateKey}_${uid}" keys
    LaunchedEffect(connectedCode, todayDateKey) {
        if (initialOverrideMosque == null) {
            val savedOffline = MosqueCloudRepository.loadLocalOfflineStatusesForDate(context, todayDateKey)
            savedOffline.forEach { (uid, status) ->
                localOfflineStatuses["${todayDateKey}_$uid"] = status
                localOfflineStatuses[uid] = status
            }
        }
    }

    val streamMosque by remember(connectedCode, initialOverrideMosque) {
        if (initialOverrideMosque != null) kotlinx.coroutines.flow.flowOf(initialOverrideMosque)
        else MosqueCloudRepository.observeMosque(context, connectedCode)
    }.collectAsState(initial = initialOverrideMosque)

    val streamMembers by remember(connectedCode, initialOverrideMembers) {
        if (initialOverrideMembers.isNotEmpty()) kotlinx.coroutines.flow.flowOf(initialOverrideMembers)
        else MosqueCloudRepository.observeMembers(context, connectedCode)
    }.collectAsState(initial = initialOverrideMembers)

    val liveMosque = initialOverrideMosque ?: streamMosque
    val liveMembers = if (initialOverrideMembers.isNotEmpty()) initialOverrideMembers else streamMembers

    val liveNotices by remember(connectedCode, initialOverrideMosque) {
        if (initialOverrideMosque != null) kotlinx.coroutines.flow.flowOf(emptyList())
        else MosqueCloudRepository.observeNotices(context, connectedCode)
    }.collectAsState(initial = emptyList())

    val liveMessages by remember(connectedCode, initialOverrideMosque) {
        if (initialOverrideMosque != null) kotlinx.coroutines.flow.flowOf(emptyList())
        else MosqueCloudRepository.observeChatMessages(context, connectedCode)
    }.collectAsState(initial = emptyList())

    val streamDawahLogs by remember(connectedCode, initialOverrideMosque) {
        if (initialOverrideMosque != null) kotlinx.coroutines.flow.flowOf(emptyList())
        else MosqueCloudRepository.observeDawahLogs(context, connectedCode)
    }.collectAsState(initial = emptyList())
    val liveDawahLogs = streamDawahLogs

    val streamCheckins by remember(connectedCode, todayDateKey, initialOverrideMosque, initialOverrideCheckins) {
        if (initialOverrideMosque != null || initialOverrideCheckins.isNotEmpty()) {
            kotlinx.coroutines.flow.flowOf(initialOverrideCheckins)
        } else {
            MosqueCloudRepository.observeCloudCheckins(context, connectedCode, todayDateKey)
        }
    }.collectAsState(initial = initialOverrideCheckins)
    val liveCheckins = if (initialOverrideCheckins.isNotEmpty()) initialOverrideCheckins else streamCheckins

    val streamCampaigns by remember(connectedCode, initialOverrideMosque, initialOverrideCampaigns) {
        if (initialOverrideMosque != null || initialOverrideCampaigns.isNotEmpty()) {
            kotlinx.coroutines.flow.flowOf(initialOverrideCampaigns)
        } else {
            MosqueCloudRepository.observeCloudCampaigns(context, connectedCode)
        }
    }.collectAsState(initial = initialOverrideCampaigns)
    val liveCampaigns = if (initialOverrideCampaigns.isNotEmpty()) initialOverrideCampaigns else streamCampaigns

    var showCreateCampaignDialog by remember { mutableStateOf(false) }

    val myMember = (if (myUid.isNotBlank()) {
        liveMembers.firstOrNull { it.uid == myUid || it.effectiveLoginId().equals(myUid, ignoreCase = true) }
    } else null) ?: (if (myAuthUid.isNotBlank()) {
        liveMembers.firstOrNull { it.authUid == myAuthUid }
    } else null)
    val resolvedMyMemberId = myMember?.uid ?: myUid
    val resolvedMyLoginId = myMember?.effectiveLoginId() ?: myLoginId.ifBlank { resolvedMyMemberId }
    val isImam = if (myMember != null) {
        myMember.role == CloudMosqueMember.ROLE_IMAM
    } else {
        liveMosque?.isImam(myAuthUid) == true
    }
    val isDeputy = if (myMember != null) {
        myMember.role == CloudMosqueMember.ROLE_DEPUTY
    } else {
        myAuthUid.isNotBlank() && liveMosque?.deputyUids?.contains(myAuthUid) == true
    }
    val isManager = isImam || isDeputy

    // Auto-sync existing local offline Rijalul Fajr members & today's attendance to Mosque server once when Imam/Deputy is online
    LaunchedEffect(connectedCode, isManager, isOnline, liveMosque?.joinCode, localChildrenToSync.size) {
        val mq = liveMosque
        if (initialOverrideMosque == null && isOnline && isManager && mq != null && localChildrenToSync.isNotEmpty()) {
            val prefs = context.getSharedPreferences("deenlipi_mosque_local_sync", Context.MODE_PRIVATE)
            val ownerCode = prefs.getString("owner_mosque_code", "") ?: ""
            if (ownerCode.isNotBlank() && ownerCode != mq.joinCode) {
                return@LaunchedEffect
            }
            if (ownerCode.isBlank()) {
                prefs.edit().putString("owner_mosque_code", mq.joinCode).apply()
            }
            val syncKey = "synced_ids_${mq.joinCode}"
            val alreadySynced = prefs.getStringSet(syncKey, emptySet())?.toMutableSet() ?: mutableSetOf()
            val existingNamesLower = liveMembers.map { it.displayName.trim().lowercase() }.toSet()
            var uploadedCount = 0
            localChildrenToSync.forEach { child ->
                val normName = child.childName.trim().lowercase()
                if (child.id !in alreadySynced && normName.isNotBlank() && normName !in existingNamesLower) {
                    val totalHistDays = (localMemberTotalPresentDays[child.id] ?: child.priorCompletedDays).coerceAtLeast(0)
                    val presentToday = child.id in localPresentChildIdsToday
                    val priorDaysBeforeToday = if (presentToday) (totalHistDays - 1).coerceAtLeast(0) else totalHistDays
                    val res = MosqueCloudRepository.addOfflineMemberByStaff(
                        context = context,
                        mosque = mq,
                        displayName = child.childName.trim(),
                        titleBn = "মুসল্লি",
                        halka = child.guardianNameAndArea.trim().take(40),
                        ageGroup = if (child.ageYears in 1..25) CloudMosqueMember.AGE_YOUTH else CloudMosqueMember.AGE_ADULT,
                        phone = MosqueCloudRepository.sanitizeMobilePhoneInput(child.guardianPhone),
                        pin = "1234",
                        markPresentNow = presentToday,
                        todayDateKey = todayDateKey,
                        priorCompletedDays = priorDaysBeforeToday
                    )
                    if (res.isSuccess) {
                        val createdMember = res.getOrNull()
                        if (createdMember != null && child.photoPath.isNotBlank()) {
                            saveMemberPhotoFromFilePath(context, createdMember.uid, child.photoPath)
                        }
                        alreadySynced.add(child.id)
                        uploadedCount++
                    }
                } else if (normName in existingNamesLower) {
                    alreadySynced.add(child.id)
                }
            }
            if (uploadedCount > 0) {
                prefs.edit().putStringSet(syncKey, alreadySynced).apply()
                onShowToast("অফলাইন খাতার ${BengaliFormat.number(uploadedCount)} জন মুসল্লি স্বয়ংক্রিয়ভাবে সার্ভারে যুক্ত হয়েছে ✓")
            }
        }
    }
    val myRole = when {
        isImam -> CloudMosqueMember.ROLE_IMAM
        isDeputy -> CloudMosqueMember.ROLE_DEPUTY
        else -> CloudMosqueMember.ROLE_MUSALLI
    }
    val resolvedMyName = myMember?.displayName?.ifBlank { myDisplayName } ?: myDisplayName.ifBlank { "মুসল্লি" }
    val resolvedMyTitle = myMember?.effectiveTitleBn() ?: myTitleBn.ifBlank {
        when (myRole) {
            CloudMosqueMember.ROLE_IMAM -> "ইমাম"
            CloudMosqueMember.ROLE_DEPUTY -> "প্রতিনিধি"
            else -> "মুসল্লি"
        }
    }

    val callableContacts by remember(connectedCode, isManager, initialOverrideMosque) {
        if (initialOverrideMosque != null) kotlinx.coroutines.flow.flowOf(emptyMap())
        else MosqueCloudRepository.observeCallableContacts(context, connectedCode, isManager)
    }.collectAsState(initial = emptyMap())

    var leaderboardMosques by remember { mutableStateOf<List<CloudMosque>>(emptyList()) }
    var leaderboardScopeDistrict by rememberSaveable { mutableStateOf(true) }
    var rankingSubView by rememberSaveable { mutableIntStateOf(0) } // 0: সেরা মসজিদ, 1: নিয়মিত মুসল্লি
    var attendanceFilter by rememberSaveable { mutableStateOf("ALL") }
    val activeCampaignPrayers = remember(liveCampaigns) {
        liveCampaigns.firstOrNull { it.isActive }?.selectedPrayers?.takeIf { it.isNotEmpty() }
            ?: listOf("fajr")
    }
    var selectedAttendancePrayer by rememberSaveable(activeCampaignPrayers) {
        mutableStateOf(activeCampaignPrayers.firstOrNull() ?: "fajr")
    }
    val effectiveAttendanceDateKey = remember(todayDateKey, selectedAttendancePrayer) {
        if (selectedAttendancePrayer == "fajr") todayDateKey else "${todayDateKey}_$selectedAttendancePrayer"
    }
    var dawahDialogMember by remember { mutableStateOf<CloudMosqueMember?>(null) }
    var titleEditMember by remember { mutableStateOf<CloudMosqueMember?>(null) }

    LaunchedEffect(activePage, leaderboardScopeDistrict, liveMosque?.district) {
        if (activePage == 3 && connectedCode.isNotBlank()) {
            val filter = if (leaderboardScopeDistrict) liveMosque?.district else null
            MosqueCloudRepository.fetchMosqueLeaderboard(context, filter).onSuccess {
                leaderboardMosques = it
            }
        }
    }

    fun copyText(text: String, toast: String) {
        runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText("Deenlipi Mosque", text))
        }
        onShowToast(toast)
    }

    fun shareText(text: String, title: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, title))
        }
    }

    fun dialPhone(phone: String) {
        val clean = phone.filter { it.isDigit() || it == '+' }
        if (clean.isBlank()) return
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }.onFailure { copyText(phone, "নম্বর কপি হয়েছে: $phone") }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val safeDialogInsets = com.iqra.deenlipi.ui.components.rememberSafeDialogInsets()
        val isDedicatedSubPage = connectedCode.isNotBlank() &&
            (activePage in setOf(1, 2, 4, 5) || (activePage == 0 && initialPage != 0))
        fun navigateToSubPage(target: Int) {
            if (activePage !in setOf(1, 2, 4, 5) && !(activePage == 0 && initialPage != 0)) {
                previousPage = activePage
            }
            activePage = target
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = safeDialogInsets.top, bottom = safeDialogInsets.bottom)
                .imePadding()
                .testTag("mosque_community_live_screen"),
            topBar = {
                if (isDedicatedSubPage) {
                    val subPageTitle = when (activePage) {
                        0 -> "হাজিরা ও অনুমোদন"
                        1 -> liveMosque?.name ?: "মসজিদ চ্যাট"
                        2 -> "মসজিদ নোটিশ"
                        4 -> "মসজিদ QR কোড"
                        else -> "সেটিংস"
                    }
                    val subPageSubtitle = when (activePage) {
                        0 -> liveMosque?.name ?: ""
                        1 -> "${BengaliFormat.number(liveMembers.size)} জন সদস্য · লাইভ চ্যাট"
                        2 -> liveMosque?.name ?: ""
                        4 -> connectedCode
                        else -> liveMosque?.name ?: ""
                    }
                    TopAppBar(
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        title = {
                            Column {
                                Text(
                                    text = subPageTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (subPageSubtitle.isNotBlank()) {
                                    Text(
                                        text = subPageSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PrimaryGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    if (activePage == initialPage) onDismiss()
                                    else activePage = previousPage
                                },
                                modifier = Modifier.testTag("mosque_subpage_back_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                } else {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = liveMosque?.name ?: "লাইভ মসজিদ পোর্টাল",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (connectedCode.isNotBlank()) {
                                Text(
                                    text = "$resolvedMyName · $resolvedMyLoginId",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = "QR বা কোডে লগইন",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("mosque_live_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    },
                    actions = {
                        PortalStatusDotChip(
                            isOnlineActive = isOnline,
                            label = if (isOnline) "অনলাইন" else "অফলাইন",
                            testTag = "mosque_portal_status_dot",
                            onClick = {
                                if (isOnline) {
                                    MosqueCloudRepository.setPortalOnlineMode(context, false)
                                    onDismiss()
                                } else {
                                    manualNetRetryTick++
                                    val ok = NetworkConnectivityObserver.isInternetConnected(context)
                                    onShowToast(
                                        if (ok) "ইন্টারনেট সংযোগ চালু হয়েছে ✓"
                                        else "ইন্টারনেট নেই • অফলাইন খাতায় ফিরতে ব্যাক চাপুন"
                                    )
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else if (connectedCode.isNotBlank()) {
                            IconButton(
                                onClick = { navigateToSubPage(2) },
                                modifier = Modifier.testTag("mosque_top_notice_btn")
                            ) {
                                Box {
                                    Icon(
                                        Icons.Default.NotificationsActive,
                                        contentDescription = "নোটিশ",
                                        tint = DeepEmerald
                                    )
                                    if (liveNotices.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .align(Alignment.TopEnd)
                                                .clip(CircleShape)
                                                .background(Color(0xFFDC2626))
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { navigateToSubPage(5) },
                                modifier = Modifier.testTag("mosque_settings_btn")
                            ) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = "সেটিংস ও প্রোফাইল",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Helpful Copyable Unique Login ID Banner immediately after registration / mosque creation
                if (!newlyCreatedIdNotice.isNullOrBlank()) {
                    val savedId = newlyCreatedIdNotice!!
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, SoftGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .testTag("mosque_new_id_notice_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "আপনার ইউনিক লগইন আইডি: $savedId",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepEmerald
                                )
                                Text(
                                    text = "লগআউট হলেও এই আইডি ও পিন দিয়ে আবার আপনার অ্যাকাউন্টে ঢুকতে পারবেন",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = {
                                copyText(savedId, "আইডি কপি হয়েছে: $savedId")
                                newlyCreatedIdNotice = null
                            }) {
                                Text("কপি", fontWeight = FontWeight.Bold, color = DeepEmerald)
                            }
                        }
                    }
                }

                if (connectedCode.isBlank()) {
                    MosquePortalLoginView(
                        defaultMosqueName = defaultMosqueName,
                        defaultUserName = myDisplayName,
                        isBusy = isBusy,
                        isOnline = isOnline,
                        loginErrorMessage = loginErrorMessage,
                        onClearError = { loginErrorMessage = null },
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        onJoinMosque = { code: String, name: String, titleBn: String, pin: String, halka: String, ageGroup: String, phone: String, sharePhone: Boolean ->
                            loginErrorMessage = null
                            scope.launch {
                                isBusy = true
                                val res = MosqueCloudRepository.joinMosqueByCode(
                                    context = context,
                                    rawJoinCode = code,
                                    displayName = name,
                                    titleBn = titleBn,
                                    halka = halka,
                                    ageGroup = ageGroup,
                                    phone = phone,
                                    sharePhoneWithMembers = sharePhone,
                                    loginPin = pin,
                                    todayDateKey = todayDateKey
                                )
                                isBusy = false
                                res.onSuccess { mq ->
                                    loginErrorMessage = null
                                    connectedCode = mq.joinCode
                                    myDisplayName = name.trim()
                                    myTitleBn = titleBn.trim()
                                    myUid = MosqueCloudRepository.getSavedUid(context)
                                    myLoginId = MosqueCloudRepository.getSavedLoginId(context)
                                    myAuthUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
                                    newlyCreatedIdNotice = myLoginId
                                    ensureNotificationPermissionIfNeeded()
                                    onShowToast("${mq.name}-এ যুক্ত হয়েছেন ✓")
                                    onDismiss()
                                }.onFailure { err ->
                                    val msg = err.message ?: "ভুল মসজিদ কোড বা তথ্য! আবার যাচাই করুন।"
                                    loginErrorMessage = msg
                                    onShowToast(msg)
                                }
                            }
                        },
                        onLoginWithUniqueId = { code, identifier, pin ->
                            loginErrorMessage = null
                            scope.launch {
                                isBusy = true
                                val res = if (MosqueCloudRepository.isLikelyPhoneNumber(identifier)) {
                                    MosqueCloudRepository.loginWithPhoneAndPin(
                                        context = context,
                                        rawJoinCode = code,
                                        rawPhone = identifier,
                                        rawPin = pin
                                    )
                                } else {
                                    MosqueCloudRepository.loginWithUniqueMemberId(
                                        context = context,
                                        rawJoinCode = code,
                                        rawMemberId = identifier,
                                        rawPin = pin
                                    )
                                }
                                isBusy = false
                                res.onSuccess { (mq, restored) ->
                                    loginErrorMessage = null
                                    connectedCode = mq.joinCode
                                    myDisplayName = restored.displayName
                                    myTitleBn = restored.effectiveTitleBn()
                                    myUid = restored.uid
                                    myLoginId = restored.effectiveLoginId()
                                    myAuthUid = restored.authUid
                                    newlyCreatedIdNotice = null
                                    ensureNotificationPermissionIfNeeded()
                                    onShowToast("স্বাগতম ${restored.displayName} ✓")
                                    onDismiss()
                                }.onFailure { err ->
                                    val msg = err.message ?: "ভুল মসজিদ কোড, আইডি বা পিন! সঠিক তথ্য দিয়ে চেষ্টা করুন।"
                                    loginErrorMessage = msg
                                    onShowToast(msg)
                                }
                            }
                        },
                        onCreateMosque = { name, district, jamaat, imamName, imamTitle, pin, phone, sharePhone, customCode, elapsedDays, targetDays ->
                            loginErrorMessage = null
                            scope.launch {
                                isBusy = true
                                val res = MosqueCloudRepository.createMosqueOnline(
                                    context = context,
                                    mosqueName = name,
                                    district = district,
                                    fajrJamaatTime = jamaat,
                                    imamDisplayName = imamName,
                                    imamTitleBn = imamTitle,
                                    imamPhone = phone,
                                    sharePhoneWithMembers = sharePhone,
                                    customJoinCode = customCode,
                                    loginPin = pin,
                                    todayDateKey = todayDateKey,
                                    campaignDaysElapsed = elapsedDays,
                                    campaignTargetDays = targetDays
                                )
                                isBusy = false
                                res.onSuccess { mq ->
                                    loginErrorMessage = null
                                    connectedCode = mq.joinCode
                                    myDisplayName = imamName.trim()
                                    myTitleBn = imamTitle.trim()
                                    myUid = MosqueCloudRepository.getSavedUid(context)
                                    myLoginId = MosqueCloudRepository.getSavedLoginId(context)
                                    myAuthUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
                                    newlyCreatedIdNotice = myLoginId
                                    ensureNotificationPermissionIfNeeded()
                                    onShowToast("${mq.name} চালু হয়েছে · কোড: ${mq.joinCode}")
                                    onDismiss()
                                }.onFailure { err ->
                                    val msg = err.message ?: "মসজিদ তৈরি করা যায়নি! তথ্য যাচাই করুন।"
                                    loginErrorMessage = msg
                                    onShowToast(msg)
                                }
                            }
                        },
                        onShowToast = onShowToast
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                    ) {
                    // Clean 2-Pill Floating Switcher (চ্যাট · র‍্যাঙ্কিং; Notice icon sits cleanly in TopAppBar)
                    if (!isDedicatedSubPage) {
                        val tabItems = listOf(
                            Triple(1, Icons.Default.Forum, "চ্যাট"),
                            Triple(3, Icons.Default.EmojiEvents, "র‍্যাঙ্কিং")
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                tabItems.forEach { (pageId, iconVec, labelBn) ->
                                    val selected = activePage == pageId
                                    Surface(
                                        onClick = {
                                            if (pageId in setOf(1, 2)) navigateToSubPage(pageId) else activePage = pageId
                                        },
                                        shape = RoundedCornerShape(99.dp),
                                        color = if (selected) DeepEmerald else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("mosque_live_tab_$pageId")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box {
                                                Icon(
                                                    imageVector = iconVec,
                                                    contentDescription = labelBn,
                                                    tint = if (selected) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                if (pageId == 2 && liveNotices.isNotEmpty() && !selected) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .align(Alignment.TopEnd)
                                                            .clip(CircleShape)
                                                            .background(Color(0xFFDC2626))
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = labelBn,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    fun effectiveStatusForMember(m: CloudMosqueMember, dateKey: String): String? {
                        return localOfflineStatuses["${dateKey}_${m.uid}"] ?: localOfflineStatuses[m.uid]
                    }

                    fun isMemberPresentEffective(m: CloudMosqueMember, dateKey: String): Boolean {
                        return when (effectiveStatusForMember(m, dateKey)) {
                            CloudMosqueMember.STATUS_PRESENT, CloudMosqueMember.STATUS_PRESENT_LATE -> true
                            CloudMosqueMember.STATUS_ABSENT -> false
                            else -> m.isPresentOn(dateKey)
                        }
                    }

                    fun isMemberPendingEffective(m: CloudMosqueMember, dateKey: String): Boolean {
                        val ov = effectiveStatusForMember(m, dateKey)
                        return if (ov != null) {
                            ov == CloudMosqueMember.STATUS_PENDING
                        } else {
                            m.isPendingOn(dateKey) || liveCheckins[m.uid]?.confirmationStatus == CloudMosqueMember.STATUS_PENDING
                        }
                    }

                    val offlineOverrideSnapshot = localOfflineStatuses.toMap()
                    val presentCount = liveMembers.count { isMemberPresentEffective(it, todayDateKey) }
                    val pendingCount = liveMembers.count { isMemberPendingEffective(it, todayDateKey) }
                    val absentCount = (liveMembers.size - presentCount).coerceAtLeast(0)

                    when (activePage) {
                        // PAGE 0: PRO ROLE-GATED ATTENDANCE DASHBOARD & OPT-IN DIRECTORY
                        0 -> {
                            var memberSearchQuery by rememberSaveable { mutableStateOf("") }
                            val callableCount = remember(liveMembers, callableContacts) {
                                liveMembers.count { !callableContacts[it.uid]?.phone.isNullOrBlank() }
                            }
                            val filteredMembers = remember(liveMembers, liveCheckins, attendanceFilter, memberSearchQuery, todayDateKey, callableContacts, offlineOverrideSnapshot) {
                                val q = memberSearchQuery.trim().lowercase()
                                liveMembers.filter { m ->
                                    val isPresEff = isMemberPresentEffective(m, todayDateKey)
                                    val isPendEff = isMemberPendingEffective(m, todayDateKey)
                                    val matchesStatus = when (attendanceFilter) {
                                        "PRESENT" -> isPresEff
                                        "PENDING" -> isPendEff
                                        "ABSENT" -> !isPresEff && !isPendEff
                                        "CALLABLE" -> !callableContacts[m.uid]?.phone.isNullOrBlank()
                                        else -> true
                                    }
                                    val matchesQuery = q.isBlank() ||
                                        m.displayName.lowercase().contains(q) ||
                                        m.halka.lowercase().contains(q) ||
                                        m.effectiveLoginId().lowercase().contains(q) ||
                                        m.effectiveTitleBn().lowercase().contains(q) ||
                                        callableContacts[m.uid]?.phone.orEmpty().contains(q)
                                    matchesStatus && matchesQuery
                                }
                            }
                            val logsByMemberToday = remember(liveDawahLogs, todayDateKey) {
                                liveDawahLogs.filter { it.dateKey == todayDateKey }.associateBy { it.uid }
                            }
                            val totalLive = liveMembers.size.coerceAtLeast(1)
                            val turnoutPct = (presentCount * 100) / totalLive

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("mosque_attendance_list"),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Ultra-Clean Compact Attendance Dashboard Hero
                                item(key = "mosque_attendance_hero") {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        shadowElevation = 2.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("mosque_attendance_hero_card")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(0xFF062C22), DeepEmerald, PrimaryGreen)
                                                    )
                                                )
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val elapsedCampaignDays = liveMosque?.effectiveCampaignDaysElapsed() ?: 0
                                            val targetCampaignDays = liveMosque?.campaignTargetDays ?: 40
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = liveMosque?.name ?: "মসজিদ",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = "${BengaliFormat.number(elapsedCampaignDays)}/${BengaliFormat.number(targetCampaignDays)} দিন",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = SoftGold,
                                                        modifier = Modifier.testTag("mosque_campaign_duration_label")
                                                    )
                                                    if (isManager) {
                                                        Surface(
                                                            onClick = { showAddOfflineMemberDialog = true },
                                                            shape = RoundedCornerShape(99.dp),
                                                            color = SoftGold,
                                                            modifier = Modifier.testTag("mosque_add_offline_member_btn")
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                            ) {
                                                                Icon(Icons.Default.PersonAdd, contentDescription = "সদস্য যোগ", tint = Color(0xFF062C22), modifier = Modifier.size(13.dp))
                                                                Text(
                                                                    text = "সদস্য",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color(0xFF062C22),
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            // Compact 4-Stat Strip: উপস্থিত · বাকি · মোট · %
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = BengaliFormat.number(presentCount),
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = SoftGold
                                                    )
                                                    Text("উপস্থিত", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                                }
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = BengaliFormat.number(absentCount),
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                    Text("বাকি", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                                }
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        text = BengaliFormat.number(liveMembers.size),
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                    Text("মোট", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(5.dp)
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(Color.White.copy(alpha = 0.2f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth((turnoutPct / 100f).coerceIn(0f, 1f))
                                                        .fillMaxHeight()
                                                        .clip(RoundedCornerShape(99.dp))
                                                        .background(SoftGold)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Clean Member Search Bar
                                item(key = "mosque_member_search_bar") {
                                    OutlinedTextField(
                                        value = memberSearchQuery,
                                        onValueChange = { memberSearchQuery = it },
                                        placeholder = {
                                            Text(
                                                text = "মুসল্লি খুঁজুন...",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = "খুঁজুন",
                                                tint = PrimaryGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        trailingIcon = {
                                            if (memberSearchQuery.isNotBlank()) {
                                                IconButton(onClick = { memberSearchQuery = "" }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "মুছুন",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("mosque_member_search_input")
                                    )
                                }

                                if (myMember != null) {
                                    item(key = "self_checkin_strip") {
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.45f)),
                                            modifier = Modifier.testTag("mosque_self_checkin_card")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "আমার হাজিরা · ${myMember.displayName}",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = "${myMember.effectiveTitleBn()} · টানা ${BengaliFormat.number(myMember.streakDays)} দিন · মোট ${BengaliFormat.number(myMember.totalPresentDays)} দিন",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(99.dp),
                                                        color = PrimaryGreen.copy(alpha = 0.12f)
                                                    ) {
                                                        Text(
                                                            text = myMember.statusLabelBn(todayDateKey),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = PrimaryGreen,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    listOf(
                                                        CloudMosqueMember.STATUS_PRESENT to "জামাতে",
                                                        CloudMosqueMember.STATUS_PRESENT_LATE to "১+ রাকাত",
                                                        CloudMosqueMember.STATUS_HOME to "বাসায়",
                                                        CloudMosqueMember.STATUS_EXCUSED to "ওযর"
                                                    ).forEach { (st, lbl) ->
                                                        val active = myMember.todayDateKey == todayDateKey && myMember.todayStatus == st
                                                        FilterChip(
                                                            selected = active,
                                                            onClick = {
                                                                scope.launch {
                                                                    MosqueCloudRepository.recordCheckIn(
                                                                        context = context,
                                                                        mosqueCode = connectedCode,
                                                                        member = myMember,
                                                                        newStatus = st,
                                                                        dateKey = todayDateKey,
                                                                        allMembersSnapshot = liveMembers,
                                                                        isStaffActor = isManager
                                                                    ).onSuccess {
                                                                        val feedback = when {
                                                                            !isOnline -> "অফলাইনে সংরক্ষিত ($lbl) — নেট এলে সিঙ্ক হবে"
                                                                            !isManager -> "হাজিরা জমা ($lbl) — অনুমোদনের অপেক্ষায়"
                                                                            else -> "হাজিরা আপডেট: $lbl"
                                                                        }
                                                                        onShowToast(feedback)
                                                                    }.onFailure { err ->
                                                                        onShowToast(err.message ?: "আপডেট ব্যর্থ হয়েছে")
                                                                    }
                                                                }
                                                            },
                                                            label = {
                                                                Text(lbl, style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                                                            },
                                                            colors = FilterChipDefaults.filterChipColors(
                                                                selectedContainerColor = DeepEmerald,
                                                                selectedLabelColor = Color.White
                                                            ),
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (activeCampaignPrayers.size > 1) {
                                    item(key = "campaign_prayer_waqt_selector") {
                                        val prayerLabels = mapOf(
                                            "fajr" to "ফজর",
                                            "dhuhr" to "যোহর",
                                            "asr" to "আসর",
                                            "maghrib" to "মাগরিব",
                                            "isha" to "ইশা"
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState())
                                                .testTag("mosque_attendance_waqt_selector"),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            activeCampaignPrayers.forEach { pKey ->
                                                val isPicked = selectedAttendancePrayer == pKey
                                                FilterChip(
                                                    selected = isPicked,
                                                    onClick = { selectedAttendancePrayer = pKey },
                                                    label = {
                                                        Text(
                                                            text = prayerLabels[pKey] ?: pKey,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = PrimaryGreen,
                                                        selectedLabelColor = Color.White
                                                    ),
                                                    modifier = Modifier.testTag("mosque_waqt_chip_$pKey")
                                                )
                                            }
                                        }
                                    }
                                }

                                item(key = "live_stats_filters") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val filters = buildList {
                                            add("ALL" to "সকল (${BengaliFormat.number(liveMembers.size)})")
                                            add("PRESENT" to "উপস্থিত (${BengaliFormat.number(presentCount)})")
                                            if (pendingCount > 0 || isManager) {
                                                add("PENDING" to "অনুমোদন (${BengaliFormat.number(pendingCount)})")
                                            }
                                            add("ABSENT" to "বাকি (${BengaliFormat.number(absentCount)})")
                                            add("CALLABLE" to "📞 কল (${BengaliFormat.number(callableCount)})")
                                        }
                                        filters.forEach { (key, label) ->
                                            FilterChip(
                                                selected = attendanceFilter == key,
                                                onClick = { attendanceFilter = key },
                                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = DeepEmerald,
                                                    selectedLabelColor = Color.White
                                                ),
                                                modifier = Modifier.testTag("mosque_filter_$key")
                                            )
                                        }
                                    }
                                }

                                if (liveCampaigns.isNotEmpty()) {
                                    item(key = "live_campaigns_overview") {
                                        MosqueCampaignChallengeSection(
                                            campaigns = liveCampaigns,
                                            members = liveMembers,
                                            todayDateKey = todayDateKey,
                                            isManager = isManager,
                                            onOpenCreateDialog = if (isManager) { { showCreateCampaignDialog = true } } else null
                                        )
                                    }
                                }

                                items(filteredMembers, key = { it.uid }) { member ->
                                    val overrideKey = "${effectiveAttendanceDateKey}_${member.uid}"
                                    val overrideStatus = localOfflineStatuses[overrideKey]
                                    val isPres = if (overrideStatus != null) {
                                        overrideStatus == CloudMosqueMember.STATUS_PRESENT ||
                                            overrideStatus == CloudMosqueMember.STATUS_PRESENT_LATE
                                    } else {
                                        member.isPresentOn(effectiveAttendanceDateKey)
                                    }
                                    val todayCheckin = liveCheckins[member.uid]
                                    val isPendingApproval = if (overrideStatus != null) {
                                        overrideStatus == CloudMosqueMember.STATUS_PENDING
                                    } else {
                                        member.isPendingOn(effectiveAttendanceDateKey) ||
                                            todayCheckin?.confirmationStatus == CloudMosqueMember.STATUS_PENDING
                                    }
                                    val isOwnRow = member.uid == resolvedMyMemberId
                                    val todayDawah = logsByMemberToday[member.uid]
                                    val memberContact = callableContacts[member.uid]
                                    val canLogDawah = isManager || isOwnRow
                                    val canMarkThisMember = isManager || isOwnRow

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isPres) PrimaryGreen.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            0.8.dp,
                                            if (isPres) PrimaryGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier.testTag("mosque_member_card_${member.uid}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                val memberPhotoBmp = remember(member.uid, memberPhotoVersion) {
                                                    val f = memberPhotoFile(context, member.uid)
                                                    if (f.exists()) runCatching { android.graphics.BitmapFactory.decodeFile(f.absolutePath) }.getOrNull() else null
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isPres) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant)
                                                        .clickable { selectedDetailMember = member },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (memberPhotoBmp != null) {
                                                        Image(
                                                            bitmap = memberPhotoBmp.asImageBitmap(),
                                                            contentDescription = member.displayName,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Text(
                                                            text = BengaliFormat.number(member.serialNumber),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isPres) Color.White else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = member.displayName,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier
                                                                .weight(1f, fill = false)
                                                                .clickable { selectedDetailMember = member }
                                                        )
                                                        RoleTitleBadge(
                                                            role = member.role,
                                                            titleBn = member.effectiveTitleBn()
                                                        )
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = if (member.isOfflineManaged) {
                                                                MaterialTheme.colorScheme.surfaceVariant
                                                            } else {
                                                                Color(0xFF16A34A).copy(alpha = 0.14f)
                                                            },
                                                            modifier = Modifier.testTag("mosque_member_mode_badge_${member.uid}")
                                                        ) {
                                                            Text(
                                                                text = if (member.isOfflineManaged) "অফলাইন" else "অনলাইন",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontSize = 9.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (member.isOfflineManaged) {
                                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                                } else {
                                                                    Color(0xFF15803D)
                                                                },
                                                                maxLines = 1,
                                                                softWrap = false,
                                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                        if (isPendingApproval) {
                                                            Surface(
                                                                shape = RoundedCornerShape(6.dp),
                                                                color = Color(0xFFFFF3CD),
                                                                border = BorderStroke(0.6.dp, Color(0xFFD97706)),
                                                                modifier = Modifier.testTag("mosque_member_pending_badge_${member.uid}")
                                                            ) {
                                                                Text(
                                                                    text = "অনুমোদন বাকি",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color(0xFF92400E),
                                                                    maxLines = 1,
                                                                    softWrap = false,
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                            val statusText = when {
                                                                isPres && !isOnline && overrideStatus != null -> "অফলাইনে উপস্থিত ✓ (নেট এলে সিঙ্ক)"
                                                                isPres -> "উপস্থিত ✓"
                                                                else -> member.statusLabelBn(todayDateKey)
                                                            }
                                                            val dawahSub = if (todayDawah != null) {
                                                                "আইডি: ${member.effectiveLoginId()} · দাওয়াত ${BengaliFormat.number(todayDawah.invitedToday)} · এল ${BengaliFormat.number(todayDawah.broughtToday)}"
                                                            } else {
                                                                "আইডি: ${member.effectiveLoginId()} · মোট ${BengaliFormat.number(member.totalPresentDays)} দিন · $statusText"
                                                            }
                                                    Text(
                                                        text = dawahSub,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                if (!memberContact?.phone.isNullOrBlank()) {
                                                    Surface(
                                                        onClick = { dialPhone(memberContact!!.phone) },
                                                        shape = RoundedCornerShape(99.dp),
                                                        color = PrimaryGreen.copy(alpha = 0.14f),
                                                        modifier = Modifier.testTag("mosque_live_call_btn_${member.uid}")
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(Icons.Default.Call, contentDescription = "কল", tint = PrimaryGreen, modifier = Modifier.size(14.dp))
                                                            Text("কল", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                                                        }
                                                    }
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (isManager && isPendingApproval) {
                                                    Button(
                                                        onClick = {
                                                            localOfflineStatuses[overrideKey] = CloudMosqueMember.STATUS_PRESENT
                                                            if (effectiveAttendanceDateKey == todayDateKey) {
                                                                localOfflineStatuses[member.uid] = CloudMosqueMember.STATUS_PRESENT
                                                            }
                                                            scope.launch {
                                                                MosqueCloudRepository.recordCheckIn(
                                                                    context = context,
                                                                    mosqueCode = connectedCode,
                                                                    member = member,
                                                                    newStatus = CloudMosqueMember.STATUS_PRESENT,
                                                                    dateKey = effectiveAttendanceDateKey,
                                                                    allMembersSnapshot = liveMembers,
                                                                    isStaffActor = true
                                                                ).onSuccess {
                                                                    onShowToast(
                                                                        if (!isOnline) "অফলাইনে অনুমোদিত — নেট এলে সিঙ্ক হবে"
                                                                        else "${member.displayName}-এর হাজিরা অনুমোদিত ✓"
                                                                    )
                                                                }.onFailure { err ->
                                                                    val isPermDenied = (err as? com.google.firebase.firestore.FirebaseFirestoreException)?.code ==
                                                                        com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED
                                                                    if (isPermDenied) {
                                                                        localOfflineStatuses.remove(overrideKey)
                                                                        if (effectiveAttendanceDateKey == todayDateKey) {
                                                                            localOfflineStatuses.remove(member.uid)
                                                                        }
                                                                        onShowToast("অনুমতি নেই: শুধু ইমাম বা প্রতিনিধি অনুমোদন দিতে পারবেন")
                                                                    } else {
                                                                        MosqueCloudRepository.queueLocalAttendanceForCloudSync(
                                                                            context = context,
                                                                            mosqueCode = connectedCode,
                                                                            memberId = member.uid,
                                                                            memberName = member.displayName,
                                                                            dateKey = effectiveAttendanceDateKey,
                                                                            status = CloudMosqueMember.STATUS_PRESENT,
                                                                            isStaffAction = true
                                                                        )
                                                                        onShowToast("অফলাইনে সংরক্ষিত — নেট এলে সিঙ্ক হবে")
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = Color(0xFFD97706),
                                                            contentColor = Color.White
                                                        ),
                                                        shape = RoundedCornerShape(10.dp),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .testTag("mosque_member_approve_btn_${member.uid}")
                                                    ) {
                                                        Text(
                                                            text = "✓ অনুমোদন",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                } else if (canMarkThisMember) {
                                                    Button(
                                                        onClick = {
                                                            val nextStatus = if (isPres) CloudMosqueMember.STATUS_ABSENT else CloudMosqueMember.STATUS_PRESENT
                                                            val recordedUiStatus = if (!isManager && nextStatus == CloudMosqueMember.STATUS_PRESENT) {
                                                                CloudMosqueMember.STATUS_PENDING
                                                            } else {
                                                                nextStatus
                                                            }
                                                            // Instant offline-first UI update
                                                            localOfflineStatuses[overrideKey] = recordedUiStatus
                                                            if (effectiveAttendanceDateKey == todayDateKey) {
                                                                localOfflineStatuses[member.uid] = recordedUiStatus
                                                            }
                                                            scope.launch {
                                                                MosqueCloudRepository.recordCheckIn(
                                                                    context = context,
                                                                    mosqueCode = connectedCode,
                                                                    member = member,
                                                                    newStatus = nextStatus,
                                                                    dateKey = effectiveAttendanceDateKey,
                                                                    allMembersSnapshot = liveMembers,
                                                                    isStaffActor = isManager
                                                                ).onSuccess {
                                                                    val feedback = when {
                                                                        !isOnline -> "অফলাইনে সংরক্ষিত — নেট এলে সিঙ্ক হবে"
                                                                        !isManager -> "অনুমোদনের অপেক্ষায় জমা হয়েছে"
                                                                        else -> "হাজিরা নিশ্চিত হয়েছে"
                                                                    }
                                                                    onShowToast(feedback)
                                                                }.onFailure { err ->
                                                                    val isPermDenied = (err as? com.google.firebase.firestore.FirebaseFirestoreException)?.code ==
                                                                        com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED
                                                                    if (isPermDenied) {
                                                                        localOfflineStatuses.remove(overrideKey)
                                                                        if (effectiveAttendanceDateKey == todayDateKey) {
                                                                            localOfflineStatuses.remove(member.uid)
                                                                        }
                                                                        onShowToast("অনুমতি নেই: হাজিরা পরিবর্তন করা যায়নি")
                                                                    } else {
                                                                        MosqueCloudRepository.queueLocalAttendanceForCloudSync(
                                                                            context = context,
                                                                            mosqueCode = connectedCode,
                                                                            memberId = member.uid,
                                                                            memberName = member.displayName,
                                                                            dateKey = effectiveAttendanceDateKey,
                                                                            status = nextStatus,
                                                                            isStaffAction = isManager
                                                                        )
                                                                        onShowToast("অফলাইনে সংরক্ষিত — নেট এলে সিঙ্ক হবে")
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = if (isPres) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant,
                                                            contentColor = if (isPres) Color.White else MaterialTheme.colorScheme.onSurface
                                                        ),
                                                        shape = RoundedCornerShape(10.dp),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .testTag("mosque_member_checkin_btn_${member.uid}")
                                                    ) {
                                                        Text(
                                                            text = if (isPres) "✓ হাজির" else if (isOwnRow) "নিজের হাজিরা দিন" else "হাজির দিন",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                } else {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = if (isPres) PrimaryGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .testTag("mosque_member_readonly_status_${member.uid}")
                                                    ) {
                                                        Text(
                                                            text = member.statusLabelBn(todayDateKey),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = if (isPres) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                        )
                                                    }
                                                }
                                                OutlinedButton(
                                                    onClick = { dawahDialogMember = member },
                                                    shape = RoundedCornerShape(10.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = if (canLogDawah) "দাওয়াত ও হিস্ট্রি" else "দাওয়াত দেখুন",
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // PAGE 1: MESSENGER-STYLE COMMUNITY CHAT (WITH PINNED URGENT NOTICE STRIP)
                        1 -> {
                            MosqueMessengerChatPage(
                                messages = liveMessages,
                                latestImportantNotice = liveNotices.firstOrNull { it.isImportant } ?: liveNotices.firstOrNull(),
                                myUid = resolvedMyMemberId,
                                myAuthUid = myAuthUid,
                                myName = resolvedMyName,
                                isManager = isManager,
                                onOpenPanel = { activePage = 2 },
                                onSendMessage = { txt: String ->
                                    scope.launch {
                                        MosqueCloudRepository.sendChatMessage(
                                            context = context,
                                            mosqueCode = connectedCode,
                                            senderName = resolvedMyName,
                                            senderRole = myRole,
                                            senderTitle = resolvedMyTitle,
                                            text = txt
                                        ).onFailure { onShowToast(it.message ?: "পাঠানো যায়নি") }
                                    }
                                },
                                onDeleteMessage = { id: String ->
                                    scope.launch { MosqueCloudRepository.deleteChatMessage(context, connectedCode, id) }
                                }
                            )
                        }

                        // PAGE 2: PURE NOTIFICATION CENTER & TARGETED ABSENT-MEMBER ALERTS
                        2 -> {
                            MosqueNoticeCenterPage(
                                members = liveMembers,
                                notices = liveNotices,
                                todayDateKey = effectiveAttendanceDateKey,
                                localOfflineStatuses = localOfflineStatuses,
                                isManager = isManager,
                                onPostNotice = { txt: String, isUrgent: Boolean ->
                                    scope.launch {
                                        MosqueCloudRepository.postNotice(
                                            context = context,
                                            mosqueCode = connectedCode,
                                            authorName = resolvedMyName,
                                            authorTitle = resolvedMyTitle,
                                            message = txt,
                                            isImportant = isUrgent,
                                            dateLabel = todayDateKey
                                        ).onSuccess {
                                            onShowToast(if (isUrgent) "জরুরি নোটিশ ও অ্যালার্ট পাঠানো হয়েছে" else "নোটিশ প্রকাশিত হয়েছে")
                                        }.onFailure { err ->
                                            onShowToast(err.message ?: "পাঠানো যায়নি")
                                        }
                                    }
                                },
                                onDeleteNotice = { id: String ->
                                    scope.launch { MosqueCloudRepository.deleteNotice(context, connectedCode, id) }
                                },
                                onShareNotice = { msg: String ->
                                    val p = MosqueCommunityProfile(
                                        mosqueName = liveMosque?.name ?: "",
                                        joinCode = connectedCode,
                                        fajrJamaatTime = liveMosque?.fajrJamaatTime ?: "৫:১৫"
                                    )
                                    shareText(MosqueCommunityService.buildWhatsAppNoticeMessage(p, msg), "মসজিদ ঘোষণা")
                                }
                            )
                        }

                        // PAGE 5: DEDICATED SETTINGS, MEMBER MANAGEMENT & CAMPAIGNS PAGE (opened via TopAppBar Settings icon)
                        5 -> {
                            MosqueRoleControlPanelPage(
                                mosque = liveMosque,
                                members = liveMembers,
                                notices = liveNotices,
                                campaigns = liveCampaigns,
                                todayDateKey = todayDateKey,
                                myMember = myMember,
                                myLoginId = resolvedMyLoginId,
                                myName = resolvedMyName,
                                myTitle = resolvedMyTitle,
                                myRole = myRole,
                                isImam = isImam,
                                isManager = isManager,
                                myExistingContact = callableContacts[resolvedMyMemberId],
                                onCopyLoginId = { copyText(resolvedMyLoginId, "আপনার ইউনিক আইডি কপি হয়েছে: $resolvedMyLoginId") },
                                onPostNotice = { txt: String, isUrgent: Boolean ->
                                    scope.launch {
                                        MosqueCloudRepository.postNotice(
                                            context = context,
                                            mosqueCode = connectedCode,
                                            authorName = resolvedMyName,
                                            authorTitle = resolvedMyTitle,
                                            message = txt,
                                            isImportant = isUrgent,
                                            dateLabel = todayDateKey
                                        ).onSuccess {
                                            onShowToast(if (isUrgent) "জরুরি নোটিশ ও অ্যালার্ট পাঠানো হয়েছে" else "নোটিশ প্রকাশিত হয়েছে")
                                        }.onFailure { err ->
                                            onShowToast(err.message ?: "পাঠানো যায়নি")
                                        }
                                    }
                                },
                                onDeleteNotice = { id: String ->
                                    scope.launch { MosqueCloudRepository.deleteNotice(context, connectedCode, id) }
                                },
                                onShareNotice = { msg: String ->
                                    val p = MosqueCommunityProfile(
                                        mosqueName = liveMosque?.name ?: "",
                                        joinCode = connectedCode,
                                        fajrJamaatTime = liveMosque?.fajrJamaatTime ?: "৫:১৫"
                                    )
                                    shareText(MosqueCommunityService.buildWhatsAppNoticeMessage(p, msg), "মসজিদ ঘোষণা")
                                },
                                onSyncJamaat = { newTime: String ->
                                    scope.launch {
                                        MosqueCloudRepository.updateMosqueJamaatTime(context, connectedCode, newTime)
                                            .onSuccess { onShowToast("ফজর জামাত সময় সবার ফোনে সিঙ্ক হয়েছে") }
                                            .onFailure { onShowToast(it.message ?: "আপডেট ব্যর্থ হয়েছে") }
                                    }
                                },
                                onUpdateMosqueName = { newMosqueName: String, onResult: (Result<String>) -> Unit ->
                                    scope.launch {
                                        val res = MosqueCloudRepository.updateMosqueName(context, connectedCode, newMosqueName)
                                        res.onSuccess { updated -> onShowToast("মসজিদের নাম আপডেট হয়েছে: $updated ✓") }
                                            .onFailure { onShowToast(it.message ?: "মসজিদের নাম আপডেট করা যায়নি") }
                                        onResult(res)
                                    }
                                },
                                onChangeOwnPin = { currentPin: String, newPin: String, onResult: (Result<Unit>) -> Unit ->
                                    val me = myMember
                                    if (me == null) {
                                        val err = IllegalStateException("প্রোফাইল পাওয়া যায়নি")
                                        onShowToast(err.message ?: "প্রোফাইল পাওয়া যায়নি")
                                        onResult(Result.failure(err))
                                    } else {
                                        scope.launch {
                                            val res = MosqueCloudRepository.changeOwnMemberPin(
                                                context = context,
                                                mosqueCode = connectedCode,
                                                member = me,
                                                currentPinRaw = currentPin,
                                                newPinRaw = newPin
                                            )
                                            res.onSuccess {
                                                onShowToast("নিরাপদে আপনার লগইন পিন পরিবর্তন হয়েছে ✓")
                                            }.onFailure { err ->
                                                onShowToast(err.message ?: "পিন পরিবর্তন করা যায়নি")
                                            }
                                            onResult(res)
                                        }
                                    }
                                },
                                onAppointRole = { targetMember, newRole ->
                                    val mq = liveMosque ?: return@MosqueRoleControlPanelPage
                                    scope.launch {
                                        MosqueCloudRepository.appointMemberRole(
                                            context = context,
                                            mosque = mq,
                                            actorMember = myMember,
                                            targetMember = targetMember,
                                            newRole = newRole
                                        ).onSuccess {
                                            val roleLabel = when (newRole) {
                                                CloudMosqueMember.ROLE_IMAM -> "ইমাম"
                                                CloudMosqueMember.ROLE_DEPUTY -> "প্রতিনিধি"
                                                else -> "মুসল্লি"
                                            }
                                            onShowToast("${targetMember.displayName} এখন $roleLabel হিসেবে নির্ধারিত ✓")
                                        }.onFailure { err ->
                                            onShowToast(err.message ?: "দায়িত্ব পরিবর্তন করা যায়নি")
                                        }
                                    }
                                },
                                onEditMemberTitle = { m -> titleEditMember = m },
                                onSaveMyProfile = { nameDraft, titleDraft, phoneDraft, shareCalls ->
                                    scope.launch {
                                        MosqueCloudRepository.updateMemberProfileAndTitle(
                                            context = context,
                                            mosqueCode = connectedCode,
                                            targetUid = resolvedMyMemberId,
                                            displayName = nameDraft,
                                            titleBn = titleDraft,
                                            halka = myMember?.halka ?: ""
                                        ).onSuccess {
                                            myDisplayName = nameDraft.trim()
                                            myTitleBn = titleDraft.trim()
                                        }
                                        MosqueCloudRepository.updateMyContactAndCallVisibility(
                                            context = context,
                                            mosqueCode = connectedCode,
                                            phone = phoneDraft,
                                            guardianNote = titleDraft,
                                            shareWithMembers = shareCalls
                                        ).onSuccess {
                                            onShowToast("ব্যক্তিগত প্রোফাইল ও কল সেটিংস সেভ হয়েছে")
                                        }
                                    }
                                },
                                onOpenCreateCampaign = {
                                    editingCampaign = null
                                    showCreateCampaignDialog = true
                                },
                                onEditCampaign = { camp ->
                                    editingCampaign = camp
                                    showCreateCampaignDialog = true
                                },
                                onDeleteCampaign = { camp ->
                                    deletingCampaign = camp
                                },
                                onOpenQrPage = { navigateToSubPage(4) },
                                onOpenPhotoCardStudio = onOpenPhotoCardStudio,
                                onOpenBarakahFund = onOpenBarakahFund,
                                onRequestLogout = { showLogoutDialog = true },
                                onRequestDeleteData = {
                                    selfDeletePhoneChecked = true
                                    selfDeleteAccountChecked = true
                                    selfDeletePinInput = ""
                                    selfDeleteError = null
                                    showSelfDeleteSelectDialog = true
                                }
                            )
                        }

                        // PAGE 3: DUAL LIVE LEADERBOARD (Attendance & Approvals unified in main হাজিরা tab — zero duplication)
                        3 -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilterChip(
                                            selected = rankingSubView == 0,
                                            onClick = { rankingSubView = 0 },
                                            label = { Text("সেরা মসজিদ", style = MaterialTheme.typography.labelMedium) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = DeepEmerald,
                                                selectedLabelColor = Color.White
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilterChip(
                                            selected = rankingSubView == 1,
                                            onClick = { rankingSubView = 1 },
                                            label = { Text("নিয়মিত মুসল্লি", style = MaterialTheme.typography.labelMedium) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = DeepEmerald,
                                                selectedLabelColor = Color.White
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                if (rankingSubView == 0) {
                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(
                                                selected = leaderboardScopeDistrict,
                                                onClick = { leaderboardScopeDistrict = true },
                                                label = { Text(liveMosque?.district?.ifBlank { "নিজ জেলা" } ?: "নিজ জেলা", style = MaterialTheme.typography.labelSmall) }
                                            )
                                            FilterChip(
                                                selected = !leaderboardScopeDistrict,
                                                onClick = { leaderboardScopeDistrict = false },
                                                label = { Text("সারাদেশ", style = MaterialTheme.typography.labelSmall) }
                                            )
                                        }
                                    }

                                    items(leaderboardMosques, key = { it.joinCode }) { mq ->
                                        val rankIdx = leaderboardMosques.indexOf(mq) + 1
                                        val isMine = mq.joinCode == connectedCode
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isMine) PrimaryGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(0.8.dp, if (isMine) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(if (rankIdx == 1) SoftGold else MaterialTheme.colorScheme.surfaceVariant),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "#${BengaliFormat.number(rankIdx)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = DeepEmerald
                                                    )
                                                }
                                                val mqTodayKey = BengaliFormat.todayDateKey()
                                                val mqPresent = if (mq.todayDateKey == mqTodayKey) mq.presentTodayCount else 0
                                                val mqTurnoutPct = if (mq.memberCount > 0) ((mqPresent * 100) / mq.memberCount).coerceIn(0, 100) else 0
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(mq.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(
                                                        text = mq.district.ifBlank { "বাংলাদেশ" },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    LinearProgressIndicator(
                                                        progress = { (mqTurnoutPct / 100f).coerceIn(0f, 1f) },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(4.dp)
                                                            .clip(RoundedCornerShape(99.dp)),
                                                        color = PrimaryGreen
                                                    )
                                                }
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        text = "${BengaliFormat.number(mqPresent)} জন",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PrimaryGreen
                                                    )
                                                    Text(
                                                        text = "উপস্থিত",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    val rankedMembers = liveMembers.sortedWith(
                                        compareByDescending<CloudMosqueMember> { it.streakDays }
                                            .thenByDescending { it.totalPresentDays }
                                    )
                                    items(rankedMembers, key = { it.uid }) { m ->
                                        val pos = rankedMembers.indexOf(m) + 1
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(0.8.dp, if (pos <= 3) SoftGold.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(30.dp)
                                                        .clip(CircleShape)
                                                        .background(if (pos == 1) SoftGold else MaterialTheme.colorScheme.surfaceVariant),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(BengaliFormat.number(pos), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = DeepEmerald)
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Text(m.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                                                        RoleTitleBadge(role = m.role, titleBn = m.effectiveTitleBn())
                                                    }
                                                    Text("ক্রমিক #${BengaliFormat.number(m.serialNumber)} · মোট ${BengaliFormat.number(m.totalPresentDays)} দিন", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Text(
                                                    text = "টানা ${BengaliFormat.number(m.streakDays)} দিন",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PrimaryGreen
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // PAGE 4: SCANNABLE DIGITAL MOSQUE QR PASS
                        4 -> {
                            val mosque = liveMosque
                            val qrBmp = remember(connectedCode) {
                                QrCodeUtility.generateQrBitmap(QrCodeUtility.buildMosqueQrPayload(connectedCode), 420)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.55f)),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = mosque?.name ?: "মসজিদ QR পাস",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "নতুন সাথীরা এই QR স্ক্যান করে সরাসরি লগইন করতে পারবেন",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        if (qrBmp != null) {
                                            Surface(
                                                shape = RoundedCornerShape(18.dp),
                                                color = Color.White,
                                                border = BorderStroke(1.dp, DeepEmerald.copy(alpha = 0.25f))
                                            ) {
                                                Image(
                                                    bitmap = qrBmp.asImageBitmap(),
                                                    contentDescription = "মসজিদ QR কোড",
                                                    modifier = Modifier
                                                        .size(220.dp)
                                                        .padding(12.dp)
                                                        .testTag("mosque_live_qr_image")
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = PrimaryGreen.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = "মসজিদ আইডি: $connectedCode",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryGreen,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                            )
                                        }
                                        Button(
                                            onClick = {
                                                val highResQr = QrCodeUtility.generateQrBitmap(
                                                    QrCodeUtility.buildMosqueQrPayload(connectedCode),
                                                    1024
                                                ) ?: qrBmp
                                                if (highResQr != null) {
                                                    val saved = saveMosqueQrToGallery(
                                                        context = context,
                                                        qrBitmap = highResQr,
                                                        joinCode = connectedCode
                                                    )
                                                    onShowToast(
                                                        if (saved) "QR কোড গ্যালারিতে ডাউনলোড হয়েছে ✓"
                                                        else "QR ডাউনলোড করা যায়নি"
                                                    )
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("mosque_qr_download_btn")
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("QR ডাউনলোড করুন", fontWeight = FontWeight.Bold)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    val p = MosqueCommunityProfile(
                                                        mosqueName = mosque?.name ?: "",
                                                        joinCode = connectedCode,
                                                        fajrJamaatTime = mosque?.fajrJamaatTime ?: "৫:১৫"
                                                    )
                                                    copyText(MosqueCommunityService.buildInviteText(p), "কোড ও ইনভাইট কপি হয়েছে")
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("কোড কপি", style = MaterialTheme.typography.labelMedium)
                                            }
                                            Button(
                                                onClick = {
                                                    onOpenWallPoster(
                                                        mosque?.name ?: defaultMosqueName,
                                                        connectedCode,
                                                        mosque?.fajrJamaatTime ?: "৫:১৫"
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("দেয়াল পোস্টার", style = MaterialTheme.typography.labelMedium)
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
        }
    }

    // Create / Edit Mosque Prayer Campaign Dialog (Imam & Representative)
    if (showCreateCampaignDialog && connectedCode.isNotBlank()) {
        val editTarget = editingCampaign
        CreateMosqueCampaignDialog(
            members = liveMembers,
            todayDateKey = todayDateKey,
            editingCampaign = editTarget,
            onCreate = { title, selectedPrayers, participantIds, targetDays, rewardSummary ->
                scope.launch {
                    val startKey = editTarget?.startDateKey?.ifBlank { todayDateKey } ?: todayDateKey
                    val endDateKey = com.iqra.deenlipi.services.DawahRijalulFajrService.shiftDateKey(startKey, targetDays)
                    MosqueCloudRepository.saveCloudCampaign(
                        context = context,
                        mosqueCode = connectedCode,
                        title = title,
                        startDateKey = startKey,
                        endDateKey = endDateKey,
                        selectedPrayers = selectedPrayers,
                        participantIds = participantIds,
                        targetDays = targetDays,
                        rewardSummary = rewardSummary,
                        existingId = editTarget?.id
                    ).onSuccess {
                        showCreateCampaignDialog = false
                        editingCampaign = null
                        onShowToast(if (editTarget != null) "ক্যাম্পেইন আপডেট হয়েছে ✓" else "নতুন নামাজ ক্যাম্পেইন চালু হয়েছে ✓")
                    }.onFailure { err ->
                        onShowToast(err.message ?: "ক্যাম্পেইন সেভ করা যায়নি")
                    }
                }
            },
            onDismiss = {
                showCreateCampaignDialog = false
                editingCampaign = null
            }
        )
    }

    // Confirm Campaign Delete Dialog
    deletingCampaign?.let { campToDelete ->
        AlertDialog(
            onDismissRequest = { deletingCampaign = null },
            title = { Text("ক্যাম্পেইন মুছবেন?", fontWeight = FontWeight.Bold) },
            text = { Text("“${campToDelete.title}” ক্যাম্পেইনটি মুছে ফেলতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        deletingCampaign = null
                        scope.launch {
                            MosqueCloudRepository.deleteCloudCampaign(
                                context = context,
                                mosqueCode = connectedCode,
                                campaignId = campToDelete.id
                            ).onSuccess {
                                onShowToast("ক্যাম্পেইন মুছে ফেলা হয়েছে ✓")
                            }.onFailure { err ->
                                onShowToast(err.message ?: "ক্যাম্পেইন মোছা যায়নি")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("মুছুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCampaign = null }) {
                    Text("বাতিল")
                }
            }
        )
    }

    // Highlighted Urgent Mosque Notices Bell Modal
    if (showNoticesBellDialog) {
        AlertDialog(
            onDismissRequest = { showNoticesBellDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color(0xFFDC2626))
                    Text("মসজিদের গুরুত্বপূর্ণ নোটিশ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (liveNotices.isEmpty()) {
                        Text(
                            text = "বর্তমানে কোনো নতুন নোটিশ নেই। ইমাম বা প্রতিনিধি নোটিশ দিলে এখানে লাল ব্যাজসহ দেখা যাবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        liveNotices.take(15).forEach { notice ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (notice.isImportant) Color(0xFFFEF2F2) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (notice.isImportant) Color(0xFFDC2626).copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${notice.authorName} · ${notice.authorTitle.ifBlank { "ইমাম/প্রতিনিধি" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (notice.isImportant) Color(0xFFB91C1C) else PrimaryGreen
                                    )
                                    Text(
                                        text = notice.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNoticesBellDialog = false }) { Text("বন্ধ করুন") }
            }
        )
    }

    // Member Profile, Attendance History, Edit & Delete Full-Screen Page
    selectedDetailMember?.let { detailTarget ->
        val latestMember = liveMembers.firstOrNull { it.uid == detailTarget.uid } ?: detailTarget
        val latestContact = callableContacts[latestMember.uid]
        val memberDawahHistory = remember(liveDawahLogs, latestMember.uid) {
            liveDawahLogs.filter { it.uid == latestMember.uid }.sortedByDescending { it.dateKey }
        }
        MosqueMemberDetailPage(
            mosqueCode = connectedCode,
            mosque = liveMosque,
            member = latestMember,
            allMembers = liveMembers,
            contactPhone = latestContact?.phone.orEmpty(),
            isManager = isManager,
            isFounder = latestMember.uid == liveMosque?.adminMemberId || latestMember.authUid == liveMosque?.adminUid,
            todayDateKey = todayDateKey,
            dawahHistory = memberDawahHistory,
            onCallPhone = { p -> dialPhone(p) },
            onCopyId = { id -> copyText(id, "আইডি কপি হয়েছে: $id") },
            onSaveEdit = { newName, newTitle, newVillage, newPhone ->
                scope.launch {
                    MosqueCloudRepository.updateMemberDetailsByStaff(
                        context = context,
                        mosqueCode = connectedCode,
                        targetUid = latestMember.uid,
                        displayName = newName,
                        titleBn = newTitle,
                        villageOrArea = newVillage,
                        phone = newPhone
                    ).onSuccess {
                        onShowToast("${newName}-এর তথ্য আপডেট হয়েছে ✓")
                    }.onFailure { err ->
                        onShowToast(err.message ?: "আপডেট করা যায়নি")
                    }
                }
            },
            onDeleteMember = {
                val mq = liveMosque ?: return@MosqueMemberDetailPage
                scope.launch {
                    MosqueCloudRepository.deleteMemberByStaff(context, mq, latestMember)
                        .onSuccess {
                            selectedDetailMember = null
                            onShowToast("${latestMember.displayName}-কে তালিকা থেকে মুছে ফেলা হয়েছে")
                        }.onFailure { err ->
                            onShowToast(err.message ?: "মুছে ফেলা যায়নি")
                        }
                }
            },
            onPhotoUpdated = {
                memberPhotoVersion++
                onShowToast("${latestMember.displayName}-এর ছবি আপডেট হয়েছে ✓")
            },
            onDismiss = { selectedDetailMember = null }
        )
    }

    // Dedicated Full-Screen Interactive Page for Adding Offline / Net-less Musalli (Imam & Representative)
    if (showAddOfflineMemberDialog && liveMosque != null) {
        AddOfflineMemberDialog(
            onAdd = { name: String, titleBn: String, villageOrArea: String, ageGroup: String, phone: String, pin: String, markPresent: Boolean, priorDays: Int ->
                if (isBusy) return@AddOfflineMemberDialog
                showAddOfflineMemberDialog = false
                val mq = liveMosque!!
                scope.launch {
                    isBusy = true
                    val res = MosqueCloudRepository.addOfflineMemberByStaff(
                        context = context,
                        mosque = mq,
                        displayName = name,
                        titleBn = titleBn,
                        halka = villageOrArea,
                        ageGroup = ageGroup,
                        phone = phone,
                        pin = pin,
                        markPresentNow = markPresent,
                        todayDateKey = todayDateKey,
                        priorCompletedDays = priorDays
                    )
                    isBusy = false
                    res.onSuccess { added ->
                        onShowToast("${added.displayName} যুক্ত হয়েছেন · আইডি: ${added.effectiveLoginId()} (পিন: ${pin.ifBlank { "1234" }})")
                    }.onFailure { err ->
                        onShowToast(err.message ?: "সদস্য যুক্ত করা যায়নি")
                    }
                }
            },
            onDismiss = { showAddOfflineMemberDialog = false }
        )
    }

    // Ultra-Clean Minimalist Logout Dialog (short labels, airy spacing, zero clutter)
    if (showLogoutDialog) {
        Dialog(onDismissRequest = { showLogoutDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mosque_logout_confirm_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = "মসজিদ থেকে বের হবেন?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (resolvedMyLoginId.isNotBlank()) {
                        var idCopiedRecently by remember { mutableStateOf(false) }
                        LaunchedEffect(idCopiedRecently) {
                            if (idCopiedRecently) {
                                kotlinx.coroutines.delay(1500L)
                                idCopiedRecently = false
                            }
                        }
                        Surface(
                            onClick = {
                                copyText(resolvedMyLoginId, "আইডি কপি হয়েছে: $resolvedMyLoginId")
                                idCopiedRecently = true
                            },
                            shape = RoundedCornerShape(99.dp),
                            color = if (idCopiedRecently) PrimaryGreen else SoftGold.copy(alpha = 0.18f),
                            border = BorderStroke(
                                0.8.dp,
                                if (idCopiedRecently) PrimaryGreen else SoftGold.copy(alpha = 0.7f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (idCopiedRecently) "কপিড ✓" else "আইডি: $resolvedMyLoginId",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (idCopiedRecently) Color.White else DeepEmerald
                                )
                                Icon(
                                    imageVector = if (idCopiedRecently) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = if (idCopiedRecently) "কপিড" else "কপি",
                                    tint = if (idCopiedRecently) Color.White else PrimaryGreen,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            MosqueCloudRepository.clearConnection(context, resetAuthIdentity = false)
                            connectedCode = ""
                            showLogoutDialog = false
                            onShowToast("মসজিদ থেকে লগআউট সম্পন্ন")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("mosque_logout_switch_mosque_btn")
                    ) {
                        Text("অন্য মসজিদে যান", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            MosqueCloudRepository.clearConnection(context, resetAuthIdentity = true)
                            connectedCode = ""
                            myUid = ""
                            myLoginId = ""
                            myDisplayName = ""
                            myTitleBn = ""
                            showLogoutDialog = false
                            onShowToast("সম্পূর্ণ লগআউট হয়েছে")
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("mosque_logout_reset_id_btn")
                    ) {
                        Text("সম্পূর্ণ লগআউট", fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(
                        onClick = { showLogoutDialog = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("বাতিল", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    // Step 1: Selective Data Deletion Dialog (checkboxes + mandatory PIN)
    if (showSelfDeleteSelectDialog && liveMosque != null && myMember != null) {
        AlertDialog(
            onDismissRequest = { if (!selfDeleteBusy) showSelfDeleteSelectDialog = false },
            title = { Text("কোন ডেটা মুছবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selfDeletePhoneChecked = !selfDeletePhoneChecked
                                selfDeleteError = null
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selfDeletePhoneChecked,
                            onCheckedChange = {
                                selfDeletePhoneChecked = it
                                selfDeleteError = null
                            }
                        )
                        Text("মোবাইল নম্বর", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selfDeleteAccountChecked = !selfDeleteAccountChecked
                                selfDeleteError = null
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selfDeleteAccountChecked,
                            onCheckedChange = {
                                selfDeleteAccountChecked = it
                                selfDeleteError = null
                            }
                        )
                        Text("প্রোফাইল ও অ্যাকাউন্ট", style = MaterialTheme.typography.bodyMedium)
                    }
                    OutlinedTextField(
                        value = selfDeletePinInput,
                        onValueChange = {
                            selfDeletePinInput = it.filter(Char::isDigit).take(6)
                            selfDeleteError = null
                        },
                        label = { Text("গোপন পিন (৪-৬ সংখ্যা) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_delete_pin_input")
                    )
                    if (!selfDeleteError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = selfDeleteError!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            !selfDeletePhoneChecked && !selfDeleteAccountChecked ->
                                selfDeleteError = "কমপক্ষে একটি অপশন নির্বাচন করুন"
                            selfDeletePinInput.length !in 4..6 ->
                                selfDeleteError = "সঠিক ৪–৬ সংখ্যার গোপন পিন দিন"
                            else -> {
                                selfDeleteError = null
                                showSelfDeleteSelectDialog = false
                                showSelfDeleteConfirmDialog = true
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("mosque_delete_submit_step1_btn")
                ) {
                    Text("সাবমিট")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSelfDeleteSelectDialog = false }) { Text("বাতিল") }
            }
        )
    }

    // Step 2: Final Confirmation Alert before permanent deletion
    if (showSelfDeleteConfirmDialog && liveMosque != null && myMember != null) {
        val summaryText = buildList {
            if (selfDeletePhoneChecked) add("মোবাইল নম্বর")
            if (selfDeleteAccountChecked) add("প্রোফাইল ও অ্যাকাউন্ট")
        }.joinToString(", ")
        AlertDialog(
            onDismissRequest = { if (!selfDeleteBusy) showSelfDeleteConfirmDialog = false },
            title = { Text("নিশ্চিত করুন", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "নির্বাচিত ডেটা ($summaryText) স্থায়ীভাবে মুছে যাবে। আপনি কি নিশ্চিত?",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        selfDeleteBusy = true
                        scope.launch {
                            val delRes = MosqueCloudRepository.deleteOwnMemberAccountAndData(
                                context = context,
                                mosque = liveMosque!!,
                                myMember = myMember,
                                confirmPinRaw = selfDeletePinInput,
                                deletePhone = selfDeletePhoneChecked,
                                deleteAccount = selfDeleteAccountChecked
                            )
                            selfDeleteBusy = false
                            delRes.onSuccess { msg ->
                                if (selfDeleteAccountChecked) {
                                    connectedCode = ""
                                    myUid = ""
                                    myLoginId = ""
                                    myDisplayName = ""
                                    myTitleBn = ""
                                }
                                showSelfDeleteConfirmDialog = false
                                onShowToast(msg)
                            }.onFailure { err ->
                                showSelfDeleteConfirmDialog = false
                                selfDeleteError = err.message ?: "ডেটা মুছতে সমস্যা হয়েছে"
                                showSelfDeleteSelectDialog = true
                                onShowToast(selfDeleteError!!)
                            }
                        }
                    },
                    enabled = !selfDeleteBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("mosque_delete_confirm_final_btn")
                ) {
                    Text(if (selfDeleteBusy) "মুছা হচ্ছে..." else "হ্যাঁ, মুছে ফেলুন")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSelfDeleteConfirmDialog = false },
                    enabled = !selfDeleteBusy
                ) { Text("বাতিল") }
            }
        )
    }

    // Clean Role & Title Assignment Dialog (Dropdown-based — zero horizontal chip clutter)
    val titleTarget = titleEditMember
    if (titleTarget != null) {
        val isFounderTarget = titleTarget.role == CloudMosqueMember.ROLE_IMAM && (
            titleTarget.serialNumber == 1 ||
                (liveMosque?.adminMemberId?.isNotBlank() == true && titleTarget.uid == liveMosque?.adminMemberId) ||
                titleTarget.uid == liveMosque?.adminUid
            )
        var draftRole by remember(titleTarget.uid) { mutableStateOf(titleTarget.role) }
        var roleMenuExpanded by remember(titleTarget.uid) { mutableStateOf(false) }
        var draftTitle by remember(titleTarget.uid) { mutableStateOf(titleTarget.effectiveTitleBn()) }
        var titleMenuExpanded by remember(titleTarget.uid) { mutableStateOf(false) }
        val roleOptions = listOf(
            CloudMosqueMember.ROLE_IMAM to "ইমাম (পূর্ণ নিয়ন্ত্রণ)",
            CloudMosqueMember.ROLE_DEPUTY to "প্রতিনিধি (হাজিরা ও অনুমোদন)",
            CloudMosqueMember.ROLE_MUSALLI to "মুসল্লি (সাধারণ সদস্য)"
        )
        val titleOptions = (MEMBER_TITLE_PRESETS + IMAM_TITLE_PRESETS).distinct()

        AlertDialog(
            onDismissRequest = { titleEditMember = null },
            title = {
                Text(
                    text = "${titleTarget.displayName} · দায়িত্ব ও পদবি",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!isFounderTarget && isImam) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val currentRoleLabel = roleOptions.firstOrNull { it.first == draftRole }?.second ?: "মুসল্লি"
                            OutlinedTextField(
                                value = currentRoleLabel,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("দায়িত্ব / পারমিশন") },
                                trailingIcon = {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "রোল তালিকা")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { roleMenuExpanded = true }
                                    .testTag("mosque_edit_role_dropdown")
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { roleMenuExpanded = true }
                            )
                            DropdownMenu(
                                expanded = roleMenuExpanded,
                                onDismissRequest = { roleMenuExpanded = false }
                            ) {
                                roleOptions.forEach { (roleKey, roleLabel) ->
                                    DropdownMenuItem(
                                        text = { Text(roleLabel) },
                                        onClick = {
                                            draftRole = roleKey
                                            if (roleKey == CloudMosqueMember.ROLE_DEPUTY && draftTitle == "মুসল্লি") {
                                                draftTitle = "প্রতিনিধি"
                                            } else if (roleKey == CloudMosqueMember.ROLE_IMAM && draftTitle == "মুসল্লি") {
                                                draftTitle = "ইমাম"
                                            } else if (roleKey == CloudMosqueMember.ROLE_MUSALLI && draftTitle == "প্রতিনিধি") {
                                                draftTitle = "মুসল্লি"
                                            }
                                            roleMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = draftTitle,
                            onValueChange = { draftTitle = it.take(50) },
                            label = { Text("পদবি নির্বাচন বা লিখুন") },
                            trailingIcon = {
                                IconButton(onClick = { titleMenuExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "পদবি তালিকা")
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mosque_edit_title_dropdown")
                        )
                        DropdownMenu(
                            expanded = titleMenuExpanded,
                            onDismissRequest = { titleMenuExpanded = false }
                        ) {
                            titleOptions.forEach { preset ->
                                DropdownMenuItem(
                                    text = { Text(preset) },
                                    onClick = {
                                        draftTitle = preset
                                        titleMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mq = liveMosque
                        scope.launch {
                            var roleOk = true
                            if (!isFounderTarget && isImam && mq != null && draftRole != titleTarget.role) {
                                val roleRes = MosqueCloudRepository.appointMemberRole(
                                    context = context,
                                    mosque = mq,
                                    actorMember = myMember,
                                    targetMember = titleTarget,
                                    newRole = draftRole
                                )
                                roleOk = roleRes.isSuccess
                                roleRes.onFailure { err ->
                                    onShowToast(err.message ?: "দায়িত্ব পরিবর্তন করা যায়নি")
                                }
                            }
                            if (draftTitle != titleTarget.effectiveTitleBn()) {
                                MosqueCloudRepository.updateMemberProfileAndTitle(
                                    context = context,
                                    mosqueCode = connectedCode,
                                    targetUid = titleTarget.uid,
                                    displayName = titleTarget.displayName,
                                    titleBn = draftTitle,
                                    halka = titleTarget.halka
                                )
                            }
                            if (roleOk) {
                                onShowToast("${titleTarget.displayName}-এর দায়িত্ব ও পদবি আপডেট হয়েছে ✓")
                            }
                            titleEditMember = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { titleEditMember = null }) { Text("বাতিল") }
            }
        )
    }

    // Per-Member Dawah Target / Invited / Brought / Next-Day Target + Full History Dialog
    val targetMember = dawahDialogMember
    if (targetMember != null) {
        val memberHistory = liveDawahLogs
            .filter { it.uid == targetMember.uid }
            .sortedByDescending { it.dateKey }
        val todayRec = memberHistory.firstOrNull { it.dateKey == todayDateKey }
        val canEdit = isManager || targetMember.uid == myUid
        CloudMemberDawahDialog(
            memberName = "${targetMember.displayName} (${targetMember.effectiveTitleBn()})",
            todayDateKey = todayDateKey,
            initialTarget = todayRec?.todayTarget ?: 2,
            initialInvited = todayRec?.invitedToday ?: 0,
            initialBrought = todayRec?.broughtToday ?: 0,
            initialNextTarget = todayRec?.nextDayTarget ?: (todayRec?.todayTarget ?: 2),
            history = memberHistory,
            canEdit = canEdit,
            onSave = { tgt, inv, brt, nextTgt ->
                scope.launch {
                    MosqueCloudRepository.saveMemberDawahLog(
                        context = context,
                        mosqueCode = connectedCode,
                        targetUid = targetMember.uid,
                        memberName = targetMember.displayName,
                        dateKey = todayDateKey,
                        todayTarget = tgt,
                        invitedToday = inv,
                        broughtToday = brt,
                        nextDayTarget = nextTgt
                    ).onSuccess {
                        dawahDialogMember = null
                        onShowToast("${targetMember.displayName}-এর দাওয়াত হিসাব সেভ হয়েছে")
                    }
                }
            },
            onDismiss = { dawahDialogMember = null }
        )
    }
    }
}

@Composable
fun RoleTitleBadge(
    role: String,
    titleBn: String
) {
    val isImam = role == CloudMosqueMember.ROLE_IMAM
    val isDeputy = role == CloudMosqueMember.ROLE_DEPUTY
    val bg = when {
        isImam -> SoftGold.copy(alpha = 0.28f)
        isDeputy -> PrimaryGreen.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
    val fg = when {
        isImam -> DeepEmerald
        isDeputy -> PrimaryGreen
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = bg
    ) {
        Text(
            text = titleBn,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun MosquePortalLoginView(
    defaultMosqueName: String,
    defaultUserName: String,
    isBusy: Boolean,
    isOnline: Boolean = true,
    loginErrorMessage: String? = null,
    onClearError: () -> Unit = {},
    modifier: Modifier = Modifier,
    onJoinMosque: (code: String, name: String, titleBn: String, pin: String, halka: String, ageGroup: String, phone: String, sharePhone: Boolean) -> Unit,
    onLoginWithUniqueId: (code: String, memberId: String, pin: String) -> Unit = { _, _, _ -> },
    onCreateMosque: (name: String, district: String, jamaat: String, imamName: String, imamTitle: String, pin: String, phone: String, sharePhone: Boolean, customCode: String, elapsedDays: Int, targetDays: Int) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var modeTab by rememberSaveable { mutableIntStateOf(0) } // 0: Join (QR/Code), 1: Create Mosque (Imam), 2: Unique ID Re-login
    var localValidationError by remember { mutableStateOf<String?>(null) }

    var joinCode by rememberSaveable { mutableStateOf("") }
    var memberName by rememberSaveable { mutableStateOf(defaultUserName) }
    var memberTitle by rememberSaveable { mutableStateOf("মুসল্লি") }
    var joinPin by rememberSaveable { mutableStateOf("1234") }
    var memberHalka by rememberSaveable { mutableStateOf("") }
    var memberPhone by rememberSaveable { mutableStateOf("") }
    var shareMemberPhone by rememberSaveable { mutableStateOf(true) }
    var memberAgeGroup by rememberSaveable { mutableStateOf(CloudMosqueMember.AGE_YOUTH) }

    var reclaimMosqueCode by rememberSaveable { mutableStateOf("") }
    var reclaimMemberId by rememberSaveable { mutableStateOf("") }
    var reclaimPin by rememberSaveable { mutableStateOf("") }

    var createMosqueName by rememberSaveable { mutableStateOf("") }
    var createDistrict by rememberSaveable { mutableStateOf("ফরিদপুর সদর") }
    var createJamaat by rememberSaveable { mutableStateOf("") }
    var createImamName by rememberSaveable { mutableStateOf(defaultUserName) }
    var createImamTitle by rememberSaveable { mutableStateOf("পেশ ইমাম") }
    var createImamPin by rememberSaveable { mutableStateOf("1234") }
    var createImamPhone by rememberSaveable { mutableStateOf("") }
    var shareImamPhone by rememberSaveable { mutableStateOf(true) }
    var createCustomCode by rememberSaveable { mutableStateOf("") }
    var createCampaignElapsedDays by rememberSaveable { mutableStateOf("") }
    var createCampaignTargetDays by rememberSaveable { mutableStateOf("40") }
    var pendingQrCameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    var showLiveQrScanner by remember { mutableStateOf(false) }
    var existingLinkedMemberWarning by remember { mutableStateOf<CloudMosqueMember?>(null) }
    var isCheckingExistingLink by remember { mutableStateOf(false) }
    val portalScope = rememberCoroutineScope()

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showLiveQrScanner = true
        } else {
            onShowToast("ক্যামেরা অনুমতি দেওয়া হয়নি — গ্যালারি QR ব্যবহার করুন")
        }
    }

    fun openLiveQrScanner() {
        val granted = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (granted) {
            showLiveQrScanner = true
        } else {
            cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    if (showLiveQrScanner) {
        com.iqra.deenlipi.ui.dialogs.LiveQrScannerDialog(
            onCodeDetected = { decoded ->
                showLiveQrScanner = false
                joinCode = decoded
                reclaimMosqueCode = decoded
                onShowToast("QR স্ক্যান সফল: $decoded ✓")
            },
            onDismiss = { showLiveQrScanner = false }
        )
    }

    existingLinkedMemberWarning?.let { existing ->
        AlertDialog(
            onDismissRequest = { existingLinkedMemberWarning = null },
            title = { Text("আগের আইডি পাওয়া গেছে", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "এই ফোনে আগেই '${existing.displayName}' (${existing.effectiveLoginId()}) এই মসজিদে যুক্ত আছেন।\n\n" +
                        "• আগের আইডিতে ঢুকতে 'লগইন' ট্যাব ব্যবহার করুন।\n" +
                        "• নতুন আলাদা সদস্য যুক্ত করতে ইমাম/প্রতিনিধির পোর্টাল থেকে '+ নতুন মুসল্লি যুক্ত করুন' ব্যবহার করুন।\n" +
                        "• আপনি কি আগের প্রোফাইলটির নাম আপডেট করতে চান?",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        reclaimMosqueCode = joinCode
                        reclaimMemberId = existing.effectiveLoginId()
                        existingLinkedMemberWarning = null
                        onClearError()
                        modeTab = 2
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                ) {
                    Text("লগইনে যান", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            existingLinkedMemberWarning = null
                            onJoinMosque(
                                joinCode,
                                memberName,
                                "মুসল্লি",
                                joinPin,
                                "",
                                CloudMosqueMember.AGE_ADULT,
                                memberPhone,
                                memberPhone.isNotBlank()
                            )
                        }
                    ) { Text("তবুও আপডেট") }
                    TextButton(onClick = { existingLinkedMemberWarning = null }) { Text("বাতিল") }
                }
            }
        )
    }

    val qrGalleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val decoded = QrCodeUtility.decodeMosqueCodeFromUri(context, uri)
            if (decoded != null) {
                joinCode = decoded
                reclaimMosqueCode = decoded
                onShowToast("QR স্ক্যান সফল: $decoded")
            } else {
                onShowToast("ছবিতে বৈধ মসজিদ QR পাওয়া যায়নি")
            }
        }
    }

    val qrCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val path = pendingQrCameraPath
        pendingQrCameraPath = null
        if (ok && !path.isNullOrBlank()) {
            val file = File(path)
            if (file.exists()) {
                val decoded = QrCodeUtility.decodeMosqueCodeFromUri(context, Uri.fromFile(file))
                runCatching { file.delete() }
                if (decoded != null) {
                    joinCode = decoded
                    reclaimMosqueCode = decoded
                    onShowToast("QR স্ক্যান সফল: $decoded")
                } else {
                    onShowToast("QR পড়া যায়নি — পরিষ্কার ছবি তুলুন")
                }
            }
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Portal Header Hero
        Surface(
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(Color(0xFF062C22), DeepEmerald, PrimaryGreen)))
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SoftGold.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Mosque, contentDescription = null, tint = SoftGold, modifier = Modifier.size(26.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "মসজিদ পোর্টাল লগইন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "যেকোনো মসজিদের QR স্ক্যান করে বা কোড দিয়ে যুক্ত হোন",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
            }
        }

        // Clean Compact Pill Switcher (Minimalist — no heavy text or cluttered tabs)
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    Triple(0, "নতুন মুসল্লি", "mosque_connect_tab_join"),
                    Triple(2, "লগইন", "mosque_connect_tab_reclaim"),
                    Triple(1, "নতুন মসজিদ", "mosque_connect_tab_create")
                ).forEach { (tabIdx, tabLabel, tabTag) ->
                    val selected = modeTab == tabIdx
                    Surface(
                        onClick = { modeTab = tabIdx },
                        shape = RoundedCornerShape(99.dp),
                        color = if (selected) DeepEmerald else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag(tabTag)
                    ) {
                        Text(
                            text = tabLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        if (modeTab == 0) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, PrimaryGreen.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    // Quick QR Scan Strip (Camera + Gallery)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { openLiveQrScanner() },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mosque_qr_scan_camera_btn")
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("QR স্ক্যান", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                qrGalleryPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mosque_qr_scan_gallery_btn")
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("গ্যালারি QR", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = { joinCode = MosqueCloudRepository.sanitizeJoinCode(it) },
                        label = { Text("মসজিদ কোড *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_join_code_input")
                    )
                    OutlinedTextField(
                        value = memberName,
                        onValueChange = { memberName = it },
                        label = { Text("আপনার নাম *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_join_name_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = memberPhone,
                            onValueChange = { memberPhone = MosqueCloudRepository.sanitizeMobilePhoneInput(it) },
                            label = { Text("মোবাইল নম্বর *") },
                            placeholder = { Text("017XXXXXXXX") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .testTag("mosque_join_phone_input")
                        )
                        OutlinedTextField(
                            value = joinPin,
                            onValueChange = { joinPin = it.filter(Char::isDigit).take(6) },
                            label = { Text("পিন (৪-৬) *") },
                            placeholder = { Text("গোপন পিন") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.85f)
                                .testTag("mosque_join_pin_input")
                        )
                    }
                    Button(
                        onClick = {
                            when {
                                joinCode.trim().length < 4 -> {
                                    val msg = "সঠিক মসজিদ কোড দিন"
                                    localValidationError = msg
                                    onShowToast(msg)
                                }
                                memberName.trim().isBlank() -> {
                                    val msg = "আপনার নাম লিখুন"
                                    localValidationError = msg
                                    onShowToast(msg)
                                }
                                MosqueCloudRepository.normalizeBdPhoneKey(memberPhone).isBlank() -> {
                                    val msg = "সঠিক মোবাইল নম্বর দিন (যেমন: 017XXXXXXXX)"
                                    localValidationError = msg
                                    onShowToast(msg)
                                }
                                joinPin.filter(Char::isDigit).length !in 4..6 -> {
                                    val msg = "৪–৬ সংখ্যার গোপন পিন দিন"
                                    localValidationError = msg
                                    onShowToast(msg)
                                }
                                else -> {
                                    localValidationError = null
                                    isCheckingExistingLink = true
                                    portalScope.launch {
                                        val existing = MosqueCloudRepository.findExistingLinkedMember(context, joinCode)
                                        isCheckingExistingLink = false
                                        if (existing != null) {
                                            existingLinkedMemberWarning = existing
                                        } else {
                                            onJoinMosque(
                                                joinCode,
                                                memberName,
                                                "মুসল্লি",
                                                joinPin,
                                                "",
                                                CloudMosqueMember.AGE_ADULT,
                                                memberPhone,
                                                true
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !isBusy && !isCheckingExistingLink && isOnline,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mosque_join_submit_btn")
                    ) {
                        Text(if (isCheckingExistingLink) "যাচাই হচ্ছে..." else "প্রবেশ করুন", fontWeight = FontWeight.Bold)
                    }
                    val joinShownError = localValidationError ?: loginErrorMessage
                    if (!joinShownError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = joinShownError,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        } else if (modeTab == 2) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, PrimaryGreen.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "কুইক লগইন",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepEmerald
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { openLiveQrScanner() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("QR স্ক্যান", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = {
                                qrGalleryPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("গ্যালারি QR", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    OutlinedTextField(
                        value = reclaimMosqueCode,
                        onValueChange = { reclaimMosqueCode = MosqueCloudRepository.sanitizeJoinCode(it) },
                        label = { Text("মসজিদ কোড") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_reclaim_code_input")
                    )
                    OutlinedTextField(
                        value = reclaimMemberId,
                        onValueChange = { input ->
                            val clean = input.trim().take(20)
                            reclaimMemberId = if (clean.startsWith("+") || clean.any { it in '০'..'৯' }) clean else clean.uppercase()
                        },
                        label = { Text("মোবাইল নম্বর (অথবা সদস্য আইডি)") },
                        placeholder = { Text("017XXXXXXXX বা DL8252") },
                        supportingText = {
                            Text(
                                "সুরক্ষার জন্য গোপন পিন ছাড়া নম্বর দেখেও কেউ লগইন করতে পারবে না",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_reclaim_member_id_input")
                    )
                    OutlinedTextField(
                        value = reclaimPin,
                        onValueChange = { reclaimPin = it.filter(Char::isDigit).take(6) },
                        label = { Text("পিন") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_reclaim_pin_input")
                    )
                    Button(
                        onClick = { onLoginWithUniqueId(reclaimMosqueCode, reclaimMemberId, reclaimPin) },
                        enabled = !isBusy && isOnline,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mosque_reclaim_submit_btn")
                    ) {
                        Text("লগইন করুন", fontWeight = FontWeight.Bold)
                    }
                    if (!loginErrorMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mosque_login_error_banner")
                        ) {
                            Text(
                                text = loginErrorMessage,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    var showForgotDialog by remember { mutableStateOf(false) }
                    TextButton(
                        onClick = { showForgotDialog = true },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("mosque_login_forgot_btn")
                    ) {
                        Text("আইডি বা পিন ভুলে গেছেন?", color = DeepEmerald, fontWeight = FontWeight.SemiBold)
                    }
                    if (showForgotDialog) {
                        AlertDialog(
                            onDismissRequest = { showForgotDialog = false },
                            title = { Text("আইডি বা পিন পুনরুদ্ধার", fontWeight = FontWeight.Bold) },
                            text = {
                                Text(
                                    text = "আপনার মসজিদের ইমাম বা প্রধান অ্যাডমিনের কাছ থেকে সদস্য প্রোফাইলে থাকা আপনার ইউনিক আইডি (যেমন: DL1042) দেখে নিতে পারেন অথবা নতুন সদস্য হিসেবে যুক্ত হয়ে পুরোনো হাজিরা সিঙ্ক করতে পারেন।",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        showForgotDialog = false
                                        onClearError()
                                        modeTab = 0
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                                ) { Text("নতুন কোডে যুক্ত হোন") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showForgotDialog = false }) { Text("ঠিক আছে") }
                            }
                        )
                    }
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = createMosqueName,
                        onValueChange = { createMosqueName = it },
                        label = { Text("মসজিদের নাম") },
                        placeholder = { Text("যেমন: বাখুন্ডা বাজার জামে মসজিদ") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_create_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = createDistrict,
                            onValueChange = { createDistrict = it },
                            label = { Text("জেলা / এলাকা", maxLines = 1, softWrap = false) },
                            placeholder = { Text("যেমন: ফরিদপুর") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = createJamaat,
                            onValueChange = { createJamaat = it },
                            label = { Text("জামাত", maxLines = 1, softWrap = false) },
                            placeholder = { Text("৫:১৫") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = createImamName,
                        onValueChange = { createImamName = it },
                        label = { Text("ইমামের ব্যক্তিগত নাম") },
                        placeholder = { Text("যেমন: মাওলানা আব্দুল্লাহ") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_create_imam_name_input")
                    )
                    var imamTitleMenuExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = createImamTitle,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("ইমামের পদবি") },
                            trailingIcon = {
                                Icon(
                                    imageVector = if (imamTitleMenuExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "পদবি নির্বাচন করুন",
                                    tint = DeepEmerald
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mosque_create_imam_title_input")
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { imamTitleMenuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = imamTitleMenuExpanded,
                            onDismissRequest = { imamTitleMenuExpanded = false }
                        ) {
                            IMAM_TITLE_PRESETS.forEach { preset ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = preset,
                                            fontWeight = if (createImamTitle == preset) FontWeight.Bold else FontWeight.Normal,
                                            color = if (createImamTitle == preset) PrimaryGreen else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        createImamTitle = preset
                                        imamTitleMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = createImamPhone,
                            onValueChange = { createImamPhone = MosqueCloudRepository.sanitizeMobilePhoneInput(it) },
                            label = { Text("মোবাইল") },
                            placeholder = { Text("017XXXXXXXX") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = createCustomCode,
                            onValueChange = { createCustomCode = MosqueCloudRepository.sanitizeJoinCode(it) },
                            label = { Text("কোড") },
                            placeholder = { Text("যেমন: BKM402") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = createCampaignElapsedDays,
                            onValueChange = { createCampaignElapsedDays = it.filter(Char::isDigit).take(3) },
                            label = { Text("কত দিন চলছে?", maxLines = 1, softWrap = false) },
                            placeholder = { Text("০ বা ১৫") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mosque_create_elapsed_days_input")
                        )
                        OutlinedTextField(
                            value = createCampaignTargetDays,
                            onValueChange = { createCampaignTargetDays = it.filter(Char::isDigit).take(3) },
                            label = { Text("মোট লক্ষ্য", maxLines = 1, softWrap = false) },
                            suffix = { Text("দিন", style = MaterialTheme.typography.labelSmall) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mosque_create_target_days_input")
                        )
                    }
                    OutlinedTextField(
                        value = createImamPin,
                        onValueChange = { createImamPin = it.filter(Char::isDigit).take(6) },
                        label = { Text("ইমাম লগইন পিন (৪-৬ সংখ্যা)") },
                        placeholder = { Text("যেমন: 1234") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_create_pin_input")
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "মসজিদ সাথীরা কল দিতে পারবে",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Switch(
                                checked = shareImamPhone,
                                onCheckedChange = { shareImamPhone = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryGreen)
                            )
                        }
                    }
                    Button(
                        onClick = {
                            when {
                                createMosqueName.trim().isBlank() -> {
                                    val msg = "মসজিদের নাম লিখুন"
                                    localValidationError = msg
                                    onShowToast(msg)
                                }
                                createImamName.trim().isBlank() -> {
                                    val msg = "ইমামের নাম লিখুন"
                                    localValidationError = msg
                                    onShowToast(msg)
                                }
                                createImamPin.filter(Char::isDigit).length !in 4..6 -> {
                                    val msg = "৪–৬ সংখ্যার পিন দিন"
                                    localValidationError = msg
                                    onShowToast(msg)
                                }
                                else -> {
                                    localValidationError = null
                                    onCreateMosque(
                                        createMosqueName,
                                        createDistrict,
                                        createJamaat,
                                        createImamName,
                                        createImamTitle,
                                        createImamPin,
                                        createImamPhone,
                                        shareImamPhone,
                                        createCustomCode,
                                        createCampaignElapsedDays.toIntOrNull() ?: 0,
                                        (createCampaignTargetDays.toIntOrNull() ?: 40).coerceAtLeast(7)
                                    )
                                }
                            }
                        },
                        enabled = !isBusy && isOnline,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("mosque_create_submit_btn")
                    ) {
                        Text("মসজিদ ও QR চালু করুন", fontWeight = FontWeight.Bold)
                    }
                    val createShownError = localValidationError ?: loginErrorMessage
                    if (!createShownError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = createShownError,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MosqueMessengerChatPage(
    messages: List<CloudChatMessage>,
    latestImportantNotice: CloudMosqueNotice?,
    myUid: String,
    myAuthUid: String = "",
    myName: String = "",
    isManager: Boolean,
    onOpenPanel: () -> Unit,
    onSendMessage: (String) -> Unit,
    onDeleteMessage: (String) -> Unit
) {
    var chatDraft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val timeFmt = remember { SimpleDateFormat("hh:mm a", Locale.US) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            runCatching { listState.animateScrollToItem(messages.lastIndex) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (messages.isEmpty()) {
                item(key = "chat_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(PrimaryGreen.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Forum, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(24.dp))
                        }
                        Text(
                            text = "মসজিদ গ্রুপ চ্যাট",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                items(messages, key = { "msg_${it.id}" }) { msg ->
                    val normMe = myName.trim().replace(Regex("\\s+"), " ")
                    val normSender = msg.senderName.trim().replace(Regex("\\s+"), " ")
                    val isSameNameAsMe = normMe.isBlank() || normSender.equals(normMe, ignoreCase = true)
                    val isMine = (myUid.isNotBlank() && msg.senderUid == myUid) ||
                        (myAuthUid.isNotBlank() && msg.senderUid == myAuthUid && isSameNameAsMe)
                    val timeStr = if (msg.createdAt > 0L) timeFmt.format(Date(msg.createdAt)) else ""

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        if (!isMine) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryGreen.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = msg.senderName.trim().firstOrNull()?.toString() ?: "ম",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepEmerald
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        Surface(
                            shape = RoundedCornerShape(
                                topStart = if (isMine) 14.dp else 4.dp,
                                topEnd = if (isMine) 4.dp else 14.dp,
                                bottomStart = 14.dp,
                                bottomEnd = 14.dp
                            ),
                            color = if (isMine) DeepEmerald else MaterialTheme.colorScheme.surface,
                            shadowElevation = 0.5.dp,
                            border = if (isMine) null else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                if (!isMine) {
                                    val senderLabel = msg.senderName.trim().ifBlank { "মুসল্লি" }
                                    val titleSuffix = msg.senderTitle.trim()
                                        .takeIf { it.isNotBlank() && it != senderLabel }
                                        ?.let { " · $it" }
                                        .orEmpty()
                                    Text(
                                        text = "$senderLabel$titleSuffix",
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            lineHeight = 19.sp
                                        ),
                                        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier.padding(bottom = 1.dp)
                                    ) {
                                        if (timeStr.isNotBlank()) {
                                            Text(
                                                text = timeStr,
                                                fontSize = 8.5.sp,
                                                lineHeight = 10.sp,
                                                maxLines = 1,
                                                color = if (isMine) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (isManager) {
                                            IconButton(
                                                onClick = { onDeleteMessage(msg.id) },
                                                modifier = Modifier.size(15.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = "মুছুন",
                                                    tint = if (isMine) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(11.dp)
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
        }

        // Clean Messenger Pill Composer — root Scaffold already keeps it strictly above 3-button nav bar & keyboard
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = chatDraft,
                    onValueChange = { chatDraft = it },
                    placeholder = { Text("মেসেজ লিখুন...", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mosque_chat_input")
                )
                Surface(
                    onClick = {
                        if (chatDraft.isNotBlank()) {
                            onSendMessage(chatDraft.trim())
                            chatDraft = ""
                        }
                    },
                    shape = CircleShape,
                    color = DeepEmerald,
                    modifier = Modifier
                        .size(46.dp)
                        .testTag("mosque_chat_send_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "পাঠান",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MosqueRoleControlPanelPage(
    mosque: CloudMosque?,
    members: List<CloudMosqueMember>,
    notices: List<CloudMosqueNotice>,
    campaigns: List<CloudMosqueCampaign> = emptyList(),
    todayDateKey: String = BengaliFormat.todayDateKey(),
    myMember: CloudMosqueMember?,
    myLoginId: String,
    myName: String,
    myTitle: String,
    myRole: String,
    isImam: Boolean,
    isManager: Boolean,
    myExistingContact: CloudPrivateContact?,
    onCopyLoginId: () -> Unit,
    onPostNotice: (message: String, isImportant: Boolean) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onShareNotice: (String) -> Unit,
    onSyncJamaat: (String) -> Unit,
    onAppointRole: (CloudMosqueMember, String) -> Unit,
    onEditMemberTitle: (CloudMosqueMember) -> Unit,
    onSaveMyProfile: (name: String, titleBn: String, phone: String, shareCalls: Boolean) -> Unit,
    onOpenCreateCampaign: () -> Unit = {},
    onEditCampaign: ((CloudMosqueCampaign) -> Unit)? = null,
    onDeleteCampaign: ((CloudMosqueCampaign) -> Unit)? = null,
    onOpenQrPage: () -> Unit = {},
    onOpenPhotoCardStudio: () -> Unit = {},
    onOpenBarakahFund: () -> Unit = {},
    onUpdateMosqueName: (String, (Result<String>) -> Unit) -> Unit = { _, cb -> cb(Result.success("")) },
    onChangeOwnPin: (currentPin: String, newPin: String, onResult: (Result<Unit>) -> Unit) -> Unit = { _, _, cb -> cb(Result.success(Unit)) },
    onRequestLogout: () -> Unit,
    onRequestDeleteData: () -> Unit = {}
) {
    var jamaatDraft by remember(mosque?.fajrJamaatTime) {
        mutableStateOf(mosque?.fajrJamaatTime ?: "৫:১৫")
    }
    var mosqueNameDraft by remember(mosque?.name) {
        mutableStateOf(mosque?.name ?: "")
    }
    var mosqueNameExpanded by rememberSaveable { mutableStateOf(false) }
    var mosqueNameSaving by remember { mutableStateOf(false) }
    var mosqueNameStatusMsg by remember { mutableStateOf<String?>(null) }
    var mosqueNameStatusIsError by remember { mutableStateOf(false) }
    var pinExpanded by rememberSaveable { mutableStateOf(false) }
    var pinSaving by remember { mutableStateOf(false) }
    var pinStatusMsg by remember { mutableStateOf<String?>(null) }
    var pinStatusIsError by remember { mutableStateOf(false) }
    var currentPinInput by remember { mutableStateOf("") }
    var newPinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }
    var pinValidationError by remember { mutableStateOf<String?>(null) }
    var nameDraft by remember(myName) { mutableStateOf(myName) }
    val autoAssignedTitle = myTitle.ifBlank {
        when (myRole) {
            CloudMosqueMember.ROLE_IMAM -> "ইমাম"
            CloudMosqueMember.ROLE_DEPUTY -> "প্রতিনিধি"
            else -> "মুসল্লি"
        }
    }
    var phoneDraft by remember(myExistingContact?.phone) { mutableStateOf(myExistingContact?.phone ?: "") }
    var shareCalls by remember(myExistingContact?.shareWithMembers) {
        mutableStateOf(myExistingContact?.shareWithMembers ?: true)
    }

    var profileEditExpanded by rememberSaveable { mutableStateOf(false) }
    var rolesExpanded by rememberSaveable { mutableStateOf(false) }
    var campaignsExpanded by rememberSaveable { mutableStateOf(false) }
    var jamaatExpanded by rememberSaveable { mutableStateOf(false) }
    var memberSearchQuery by rememberSaveable { mutableStateOf("") }

    val panelContext = LocalContext.current
    val avatarPrefs = remember { panelContext.getSharedPreferences("deenlipi_mosque_avatars", Context.MODE_PRIVATE) }
    val avatarKey = "avatar_${myLoginId.ifBlank { "me" }}"
    var myAvatarPath by remember(avatarKey) { mutableStateOf(avatarPrefs.getString(avatarKey, "") ?: "") }
    var showAvatarSourceDialog by remember { mutableStateOf(false) }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCropFilePath by remember { mutableStateOf<String?>(null) }
    var pendingCameraPath by remember { mutableStateOf<String?>(null) }

    val avatarGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingCropUri = uri
        }
    }
    val avatarCameraLauncher = rememberLauncherForActivityResult(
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
        PhotoCropDialog(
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
                    myAvatarPath = croppedPath
                    avatarPrefs.edit().putString(avatarKey, croppedPath).apply()
                }
            },
            onDismiss = {
                pendingCropUri = null
                pendingCropFilePath = null
            }
        )
    }

    if (showAvatarSourceDialog) {
        AlertDialog(
            onDismissRequest = { showAvatarSourceDialog = false },
            title = { Text("প্রোফাইল ছবি নির্বাচন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showAvatarSourceDialog = false
                            val target = RijalulFajrPhotoCardService.createCameraCaptureUri(panelContext)
                            if (target != null) {
                                pendingCameraPath = target.second.absolutePath
                                runCatching { avatarCameraLauncher.launch(target.first) }.onFailure {
                                    pendingCameraPath = null
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ক্যামেরা")
                    }
                    Button(
                        onClick = {
                            showAvatarSourceDialog = false
                            runCatching {
                                avatarGalleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("গ্যালারি")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAvatarSourceDialog = false }) { Text("বন্ধ") }
            }
        )
    }

    val manageableMembers = remember(members, myMember?.uid, memberSearchQuery) {
        val q = memberSearchQuery.trim().lowercase()
        members
            .filter { it.uid != myMember?.uid }
            .filter { m ->
                q.isBlank() ||
                    m.displayName.lowercase().contains(q) ||
                    m.effectiveLoginId().lowercase().contains(q) ||
                    m.halka.lowercase().contains(q) ||
                    m.effectiveTitleBn().lowercase().contains(q)
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mosque_role_control_panel"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Clean Modern Profile Hero Card
        item(key = "panel_role_hero") {
            val avatarBmp = remember(myAvatarPath) {
                if (myAvatarPath.isNotBlank()) runCatching { android.graphics.BitmapFactory.decodeFile(myAvatarPath) }.getOrNull() else null
            }
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF04221B), DeepEmerald, PrimaryGreen)
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.size(84.dp)) {
                        Surface(
                            onClick = { showAvatarSourceDialog = true },
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.8.dp, SoftGold.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("mosque_profile_avatar_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (avatarBmp != null) {
                                    Image(
                                        bitmap = avatarBmp.asImageBitmap(),
                                        contentDescription = "প্রোফাইল ছবি",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        if (isManager) Icons.Default.AdminPanelSettings else Icons.Default.Badge,
                                        contentDescription = "ছবি যোগ করুন",
                                        tint = SoftGold,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = SoftGold,
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.BottomEnd)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.PhotoCamera,
                                    contentDescription = null,
                                    tint = Color(0xFF04221B),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = myName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = SoftGold.copy(alpha = 0.22f),
                            border = BorderStroke(0.7.dp, SoftGold.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = when (myRole) {
                                    CloudMosqueMember.ROLE_IMAM -> "ইমাম অ্যাডমিন"
                                    CloudMosqueMember.ROLE_DEPUTY -> "প্রতিনিধি"
                                    else -> "মুসল্লি"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SoftGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (myLoginId.isNotBlank()) {
                            Surface(
                                onClick = onCopyLoginId,
                                shape = RoundedCornerShape(99.dp),
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = myLoginId,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = "কপি",
                                        tint = SoftGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Categorized Quick Tools Strip (QR · ফটো কার্ড · তহবিল)
        item(key = "panel_quick_tools_strip") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onOpenQrPage,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mosque_live_qr_shortcut_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.QrCode2, contentDescription = "QR কোড", tint = PrimaryGreen, modifier = Modifier.size(22.dp))
                        Text("QR কোড", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
                Surface(
                    onClick = onOpenPhotoCardStudio,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mosque_live_photo_card_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = "ফটো কার্ড", tint = PrimaryGreen, modifier = Modifier.size(22.dp))
                        Text("ফটো কার্ড", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
                Surface(
                    onClick = onOpenBarakahFund,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mosque_panel_barakah_fund_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = "বরকত তহবিল", tint = PrimaryGreen, modifier = Modifier.size(22.dp))
                        Text("তহবিল", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }

        // 3. Collapsible: My Profile & Call Settings
        item(key = "panel_my_profile") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { profileEditExpanded = !profileEditExpanded }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("প্রোফাইল ও কল সেটিংস", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("নাম ও মোবাইল নম্বর পরিবর্তন", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            if (profileEditExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedVisibility(visible = profileEditExpanded) {
                        Column(
                            modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            OutlinedTextField(
                                value = nameDraft,
                                onValueChange = { nameDraft = it },
                                label = { Text("ব্যক্তিগত নাম") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PrimaryGreen.copy(alpha = 0.08f),
                                border = BorderStroke(0.6.dp, PrimaryGreen.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "পদবি: $autoAssignedTitle (ইমাম বা প্রতিনিধি দায়িত্ব দিলে স্বয়ংক্রিয়ভাবে আপডেট হবে)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryGreen,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            OutlinedTextField(
                                value = phoneDraft,
                                onValueChange = { phoneDraft = MosqueCloudRepository.sanitizeMobilePhoneInput(it) },
                                label = { Text("মোবাইল নম্বর (১১ ডিজিট)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "মসজিদ সাথীরা কল দিতে পারবে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Switch(
                                    checked = shareCalls,
                                    onCheckedChange = { shareCalls = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryGreen)
                                )
                            }
                            Button(
                                onClick = {
                                    onSaveMyProfile(nameDraft, autoAssignedTitle, phoneDraft, shareCalls)
                                    profileEditExpanded = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 4. Collapsible & Searchable: Representative / Role Management (Managers only)
        if (isManager && members.size > 1) {
            item(key = "panel_roles_accordion") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { rolesExpanded = !rolesExpanded }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .testTag("mosque_settings_roles_header"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("প্রতিনিধি ও দায়িত্ব পরিচালনা", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${BengaliFormat.number(members.size)} জন সদস্য · সার্চ করে দায়িত্ব দিন", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(
                                if (rolesExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(visible = rolesExpanded) {
                            Column(
                                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                OutlinedTextField(
                                    value = memberSearchQuery,
                                    onValueChange = { memberSearchQuery = it },
                                    placeholder = { Text("নাম বা আইডি দিয়ে খুঁজুন...", style = MaterialTheme.typography.bodySmall) },
                                    leadingIcon = {
                                        Icon(Icons.Default.Search, contentDescription = "খুঁজুন", tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                                    },
                                    trailingIcon = {
                                        if (memberSearchQuery.isNotBlank()) {
                                            IconButton(onClick = { memberSearchQuery = "" }) {
                                                Icon(Icons.Default.Close, contentDescription = "মুছুন", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("mosque_settings_member_search_input")
                                )
                                if (manageableMembers.isEmpty()) {
                                    Text(
                                        text = "কোনো সদস্য পাওয়া যায়নি",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                } else {
                                    manageableMembers.forEach { m ->
                                        val isThisImam = m.role == CloudMosqueMember.ROLE_IMAM
                                        val isThisDeputy = m.role == CloudMosqueMember.ROLE_DEPUTY
                                        val isFounder = mosque != null && (m.uid == mosque.adminMemberId || m.uid == mosque.adminUid || (m.role == CloudMosqueMember.ROLE_IMAM && m.serialNumber == 1))
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                            modifier = Modifier.testTag("mosque_role_manage_card_${m.uid}")
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Text(m.displayName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                                            RoleTitleBadge(role = m.role, titleBn = m.effectiveTitleBn())
                                                        }
                                                        Text(
                                                            text = m.effectiveLoginId() + if (m.halka.isNotBlank()) " · ${m.halka}" else "",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = PrimaryGreen
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = { onEditMemberTitle(m) },
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(Icons.Default.Edit, contentDescription = "পদবি", tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                // Clean member row: role & title assignment moved into the Edit dialog dropdowns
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

        // 5. Collapsible: Mosque Prayer Campaigns (with Edit & Delete!)
        item(key = "panel_campaigns_section") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { campaignsExpanded = !campaignsExpanded }
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("mosque_settings_campaigns_header"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("মসজিদ ক্যাম্পেইন ও চ্যালেঞ্জ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${BengaliFormat.number(campaigns.size)}টি চালু · তৈরি, এডিট ও ডিলিট", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            if (campaignsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedVisibility(visible = campaignsExpanded) {
                        Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            Spacer(modifier = Modifier.height(10.dp))
                            MosqueCampaignChallengeSection(
                                campaigns = campaigns,
                                members = members,
                                todayDateKey = todayDateKey,
                                isManager = isManager,
                                onOpenCreateDialog = if (isManager) onOpenCreateCampaign else null,
                                onEditCampaign = if (isManager) onEditCampaign else null,
                                onDeleteCampaign = if (isManager) onDeleteCampaign else null
                            )
                        }
                    }
                }
            }
        }

        // 6. Collapsible: Fajr Jamaat Time Sync (Managers only)
        if (isManager) {
            item(key = "imam_jamaat_sync") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { jamaatExpanded = !jamaatExpanded }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Mosque, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ফজর জামাতের সময়", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("বর্তমান সময়: $jamaatDraft", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(
                                if (jamaatExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(visible = jamaatExpanded) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = jamaatDraft,
                                    onValueChange = { jamaatDraft = it },
                                    label = { Text("ফজর জামাতের সময়") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        onSyncJamaat(jamaatDraft)
                                        jamaatExpanded = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("সিঙ্ক")
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6B. Mosque Name Edit (Strictly Imam or Representative)
        if (isManager && mosque != null) {
            item(key = "panel_mosque_name_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { mosqueNameExpanded = !mosqueNameExpanded }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("মসজিদের নাম পরিবর্তন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(mosque.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(
                                if (mosqueNameExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(visible = mosqueNameExpanded) {
                            Column(
                                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = mosqueNameDraft,
                                        onValueChange = {
                                            if (it.length <= 100) mosqueNameDraft = it
                                            mosqueNameStatusMsg = null
                                        },
                                        label = { Text("মসজিদের নতুন নাম") },
                                        singleLine = true,
                                        enabled = !mosqueNameSaving,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("mosque_name_edit_input")
                                    )
                                    Button(
                                        onClick = {
                                            if (mosqueNameDraft.trim().length >= 2 && !mosqueNameSaving) {
                                                mosqueNameSaving = true
                                                mosqueNameStatusMsg = null
                                                onUpdateMosqueName(mosqueNameDraft.trim()) { res ->
                                                    mosqueNameSaving = false
                                                    res.onSuccess { updated ->
                                                        mosqueNameStatusIsError = false
                                                        mosqueNameStatusMsg = "মসজিদের নাম পরিবর্তন হয়েছে: $updated ✓"
                                                    }.onFailure { err ->
                                                        mosqueNameStatusIsError = true
                                                        mosqueNameStatusMsg = err.message ?: "মসজিদের নাম পরিবর্তন করা যায়নি"
                                                    }
                                                }
                                            }
                                        },
                                        enabled = mosqueNameDraft.trim().length >= 2 && !mosqueNameSaving,
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("mosque_name_edit_save_btn")
                                    ) {
                                        Text(if (mosqueNameSaving) "..." else "সেভ")
                                    }
                                }
                                if (mosqueNameStatusMsg != null) {
                                    Text(
                                        text = mosqueNameStatusMsg!!,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (mosqueNameStatusIsError) MaterialTheme.colorScheme.error else PrimaryGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6C. Self Login PIN Change (SHA-256 pinVault atomic revocation — zero plaintext storage)
        if (myMember != null) {
            item(key = "panel_change_pin_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { pinExpanded = !pinExpanded }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("লগইন পিন পরিবর্তন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("আইডি: ${myMember.effectiveLoginId()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(
                                if (pinExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(visible = pinExpanded) {
                            Column(
                                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = currentPinInput,
                                    onValueChange = { if (it.length <= 8) currentPinInput = it },
                                    label = { Text("বর্তমান পিন") },
                                    singleLine = true,
                                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = newPinInput,
                                    onValueChange = { if (it.length <= 8) newPinInput = it },
                                    label = { Text("নতুন পিন (৪–৮ সংখ্যা)") },
                                    singleLine = true,
                                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = confirmPinInput,
                                    onValueChange = { if (it.length <= 8) confirmPinInput = it },
                                    label = { Text("নতুন পিন পুনরায় লিখুন") },
                                    singleLine = true,
                                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (pinValidationError != null) {
                                    Text(
                                        text = pinValidationError!!,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                if (pinStatusMsg != null) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (pinStatusIsError) MaterialTheme.colorScheme.error.copy(alpha = 0.1f) else PrimaryGreen.copy(alpha = 0.12f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = pinStatusMsg!!,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (pinStatusIsError) MaterialTheme.colorScheme.error else PrimaryGreen,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        val c = currentPinInput.trim()
                                        val n = newPinInput.trim()
                                        val cf = confirmPinInput.trim()
                                        when {
                                            c.length < 4 -> {
                                                pinValidationError = "সঠিক বর্তমান পিন দিন"
                                                pinStatusMsg = null
                                            }
                                            n.length < 4 -> {
                                                pinValidationError = "নতুন পিন কমপক্ষে ৪ সংখ্যার হতে হবে"
                                                pinStatusMsg = null
                                            }
                                            n != cf -> {
                                                pinValidationError = "নতুন পিন দুটি মিলেনি"
                                                pinStatusMsg = null
                                            }
                                            c == n -> {
                                                pinValidationError = "নতুন পিন আগের পিন থেকে আলাদা হতে হবে"
                                                pinStatusMsg = null
                                            }
                                            !pinSaving -> {
                                                pinValidationError = null
                                                pinStatusMsg = null
                                                pinSaving = true
                                                onChangeOwnPin(c, n) { res ->
                                                    pinSaving = false
                                                    res.onSuccess {
                                                        pinStatusIsError = false
                                                        pinStatusMsg = "আপনার লগইন পিন নিরাপদে পরিবর্তন হয়েছে ✓ (পুরোনো পিন আর কাজ করবে না)"
                                                        currentPinInput = ""
                                                        newPinInput = ""
                                                        confirmPinInput = ""
                                                    }.onFailure { err ->
                                                        pinStatusIsError = true
                                                        pinStatusMsg = err.message ?: "পিন পরিবর্তন করা যায়নি"
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    enabled = !pinSaving,
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("mosque_pin_change_save_btn")
                                ) {
                                    Text(if (pinSaving) "আপডেট হচ্ছে..." else "নিরাপদে পিন পরিবর্তন করুন", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Dedicated Logout Button
        item(key = "panel_logout_card") {
            OutlinedButton(
                onClick = onRequestLogout,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("mosque_panel_logout_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("লগআউট", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }

        // 8. Short bottom Data Deletion Button (Google Play compliance: selective + PIN-verified + confirmation)
        item(key = "panel_delete_data_card") {
            TextButton(
                onClick = onRequestDeleteData,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mosque_self_delete_account_btn")
            ) {
                Text(
                    text = "ডেটা মুছে ফেলুন",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun CloudMemberDawahDialog(
    memberName: String,
    todayDateKey: String,
    initialTarget: Int,
    initialInvited: Int,
    initialBrought: Int,
    initialNextTarget: Int,
    history: List<CloudMemberDawahLog>,
    canEdit: Boolean,
    onSave: (todayTarget: Int, invitedToday: Int, broughtToday: Int, nextDayTarget: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var tgt by remember { mutableStateOf(initialTarget.toString()) }
    var inv by remember { mutableStateOf(initialInvited.toString()) }
    var brt by remember { mutableStateOf(initialBrought.toString()) }
    var nextTgt by remember { mutableStateOf(initialNextTarget.toString()) }

    val totalInvitedAll = history.sumOf { it.invitedToday }
    val totalBroughtAll = history.sumOf { it.broughtToday }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(memberName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "মোট দাওয়াত: ${BengaliFormat.number(totalInvitedAll)} · এনেছে: ${BengaliFormat.number(totalBroughtAll)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryGreen
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (canEdit) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tgt,
                            onValueChange = { tgt = it.filter(Char::isDigit).take(3) },
                            label = { Text("আজকের লক্ষ্য") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = inv,
                            onValueChange = { inv = it.filter(Char::isDigit).take(3) },
                            label = { Text("দাওয়াত দিল") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = brt,
                            onValueChange = { brt = it.filter(Char::isDigit).take(3) },
                            label = { Text("এনেছে") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = nextTgt,
                            onValueChange = { nextTgt = it.filter(Char::isDigit).take(3) },
                            label = { Text("কাল লক্ষ্য") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (history.isNotEmpty()) {
                    HorizontalDivider()
                    Text("তারিখভিত্তিক ইতিহাস", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    history.take(10).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(row.dateKey, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "লক্ষ্য ${BengaliFormat.number(row.todayTarget)} · দিল ${BengaliFormat.number(row.invitedToday)} · এল ${BengaliFormat.number(row.broughtToday)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (canEdit) {
                Button(
                    onClick = {
                        onSave(
                            tgt.toIntOrNull() ?: 0,
                            inv.toIntOrNull() ?: 0,
                            brt.toIntOrNull() ?: 0,
                            nextTgt.toIntOrNull() ?: 0
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("সেভ")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বন্ধ") }
        }
    )
}

@Composable
fun NoInternetPortalCard(
    onSwitchToOffline: () -> Unit,
    onRetry: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("no_internet_portal_card")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.WifiOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ইন্টারনেট সংযোগ নেই",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "অনলাইন পোর্টাল ব্যবহার করতে নেট প্রয়োজন। অফলাইন খাতায় সুইচ করতে পারেন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSwitchToOffline,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("অফলাইন খাতা", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("পুনরায় চেষ্টা", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private val DESIGNATION_DROPDOWN_OPTIONS = listOf(
    "মুসল্লি",
    "হালকা আমীর",
    "প্রতিনিধি",
    "মুয়াজ্জিন",
    "ইমাম",
    "কমিটি সদস্য",
    "ছাত্র / কিশোর"
)

private val ABSENT_REMINDER_TEMPLATES = listOf(
    "আজকে ফজরে আপনার উপস্থিতি পেলাম না, আশা করি ভালো আছেন—ইনশাআল্লাহ আগামীকাল মসজিদে দেখা হবে।",
    "আজকে মসজিদে আসতে পারেননি কেন? কোনো সমস্যা হলে জানাবেন, আগামীকাল ফজরে অপেক্ষায় থাকব।",
    "প্রিয় সাথী, ফজরের জামাতে আপনাকে খুব মিস করেছি—আগামীকাল একসাথে জামাতে দাঁড়াই ইনশাআল্লাহ।"
)

@Composable
fun MosqueNoticeCenterPage(
    members: List<CloudMosqueMember>,
    notices: List<CloudMosqueNotice>,
    todayDateKey: String,
    localOfflineStatuses: Map<String, String> = emptyMap(),
    isManager: Boolean,
    onPostNotice: (message: String, isImportant: Boolean) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onShareNotice: (String) -> Unit
) {
    var noticeDraft by remember { mutableStateOf("") }
    var isUrgentAlert by remember { mutableStateOf(true) }
    var absentMessageDraft by remember { mutableStateOf(ABSENT_REMINDER_TEMPLATES.first()) }
    val selectedAbsentUids = remember { androidx.compose.runtime.mutableStateMapOf<String, Boolean>() }

    val absentMembers = remember(members, todayDateKey, localOfflineStatuses) {
        members.filter { m ->
            val overrideStatus = localOfflineStatuses[m.uid]
            val isPres = when (overrideStatus) {
                CloudMosqueMember.STATUS_PRESENT, CloudMosqueMember.STATUS_PRESENT_LATE -> true
                CloudMosqueMember.STATUS_ABSENT -> false
                else -> m.isPresentOn(todayDateKey)
            }
            !isPres
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mosque_notice_center_page"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isManager) {
            // 1. General / Urgent Notice Composer
            item(key = "notice_center_composer") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(18.dp))
                            Text(
                                text = "নতুন নোটিশ ও অ্যালার্ট পাঠান",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            URGENT_NOTICE_PRESETS.forEach { preset ->
                                FilterChip(
                                    selected = noticeDraft == preset,
                                    onClick = { noticeDraft = preset },
                                    label = {
                                        Text(
                                            text = preset.take(26) + if (preset.length > 26) "..." else "",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = noticeDraft,
                            onValueChange = { noticeDraft = it },
                            label = { Text("নোটিশ বার্তা লিখুন") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mosque_notice_center_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "সবার ফোনে জরুরি নোটিফিকেশন পাঠান",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Switch(
                                checked = isUrgentAlert,
                                onCheckedChange = { isUrgentAlert = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryGreen)
                            )
                        }
                        Button(
                            onClick = {
                                if (noticeDraft.isNotBlank()) {
                                    onPostNotice(noticeDraft.trim(), isUrgentAlert)
                                    noticeDraft = ""
                                }
                            },
                            enabled = noticeDraft.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mosque_notice_center_send_btn")
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("নোটিশ প্রকাশ করুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 2. Targeted Absent-Member Notification Card
            item(key = "notice_center_absent_targets") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("mosque_absent_notice_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "অনুপস্থিত মুসল্লিদের বার্তা (${BengaliFormat.number(absentMembers.size)} জন)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "যাদের আজ উপস্থিতি নেই, তাদের সিলেক্ট করে উৎসাহমূলক বার্তা পাঠান",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (absentMembers.isNotEmpty()) {
                                val allSelected = absentMembers.all { selectedAbsentUids[it.uid] == true }
                                TextButton(
                                    onClick = {
                                        val nextVal = !allSelected
                                        absentMembers.forEach { selectedAbsentUids[it.uid] = nextVal }
                                    },
                                    modifier = Modifier.testTag("mosque_absent_select_all_btn")
                                ) {
                                    Text(if (allSelected) "সব বাদ" else "সব সিলেক্ট", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        if (absentMembers.isEmpty()) {
                            Text(
                                text = "মাশাআল্লাহ! আজ সবাই উপস্থিত হয়েছেন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                absentMembers.forEach { member ->
                                    val checked = selectedAbsentUids[member.uid] == true
                                    FilterChip(
                                        selected = checked,
                                        onClick = { selectedAbsentUids[member.uid] = !checked },
                                        label = { Text(member.displayName, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepEmerald,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("mosque_absent_chip_${member.uid}")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ABSENT_REMINDER_TEMPLATES.forEachIndexed { idx, tpl ->
                                    FilterChip(
                                        selected = absentMessageDraft == tpl,
                                        onClick = { absentMessageDraft = tpl },
                                        label = { Text("টেমপ্লেট ${BengaliFormat.number(idx + 1)}", style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = absentMessageDraft,
                                onValueChange = { absentMessageDraft = it },
                                label = { Text("অনুপস্থিতদের জন্য বার্তা") },
                                minLines = 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mosque_absent_message_input")
                            )

                            val selectedList = absentMembers.filter { selectedAbsentUids[it.uid] == true }
                            Button(
                                onClick = {
                                    val names = selectedList.joinToString(", ") { it.displayName }
                                    val fullMsg = "বিশেষ বার্তা ($names): ${absentMessageDraft.trim()}"
                                    onPostNotice(fullMsg, true)
                                    selectedAbsentUids.clear()
                                },
                                enabled = selectedList.isNotEmpty() && absentMessageDraft.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mosque_absent_send_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (selectedList.isEmpty()) "অনুপস্থিত মুসল্লি সিলেক্ট করুন" else "${BengaliFormat.number(selectedList.size)} জনকে নোটিফিকেশন পাঠান",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Published Notices History Toggle (History Icon -> expands last 10 notices)
        item(key = "notice_center_list_header") {
            var historyExpanded by rememberSaveable { mutableStateOf(false) }
            val recentNotices = remember(notices) { notices.take(10) }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { historyExpanded = !historyExpanded }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("mosque_notice_history_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "নোটিশ হিস্ট্রি",
                            tint = DeepEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "নোটিশ হিস্ট্রি (${BengaliFormat.number(recentNotices.size)}/${BengaliFormat.number(notices.size)})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (historyExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedVisibility(visible = historyExpanded) {
                        Column(
                            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            if (recentNotices.isEmpty()) {
                                Text(
                                    text = "এখনও কোনো নোটিশ প্রকাশিত হয়নি।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                recentNotices.forEach { notice ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (notice.isImportant) SoftGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        border = BorderStroke(
                                            width = if (notice.isImportant) 1.dp else 0.6.dp,
                                            color = if (notice.isImportant) SoftGold else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${notice.authorName} · ${notice.authorTitle}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DeepEmerald
                                                )
                                                Text(
                                                    text = notice.dateLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = notice.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                IconButton(onClick = { onShareNotice(notice.message) }, modifier = Modifier.size(28.dp)) {
                                                    Icon(Icons.Default.Share, contentDescription = "শেয়ার", tint = PrimaryGreen, modifier = Modifier.size(15.dp))
                                                }
                                                if (isManager) {
                                                    IconButton(onClick = { onDeleteNotice(notice.id) }, modifier = Modifier.size(28.dp)) {
                                                        Icon(Icons.Default.DeleteOutline, contentDescription = "মুছুন", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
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
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOfflineMemberDialog(
    onAdd: (name: String, titleBn: String, villageOrArea: String, ageGroup: String, phone: String, pin: String, markPresent: Boolean, priorDays: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var titleBn by remember { mutableStateOf(DESIGNATION_DROPDOWN_OPTIONS.first()) }
    var designationExpanded by remember { mutableStateOf(false) }
    var villageOrArea by remember { mutableStateOf("") }
    var ageGroup by remember { mutableStateOf(CloudMosqueMember.AGE_YOUTH) }
    var phone by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("1234") }
    var priorDaysInput by remember { mutableStateOf("0") }
    var markPresent by remember { mutableStateOf(true) }
    var selectedPhotoPath by remember { mutableStateOf("") }
    var pendingCameraPath by remember { mutableStateOf<String?>(null) }
    var submitted by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = RijalulFajrPhotoCardService.savePickedPhotoToAppStorage(context, uri, "mosque_member")
            if (!saved.isNullOrBlank()) selectedPhotoPath = saved
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val path = pendingCameraPath
        pendingCameraPath = null
        if (ok && !path.isNullOrBlank()) {
            selectedPhotoPath = path
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("add_offline_member_full_page"),
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("নতুন মুসল্লি যুক্ত করুন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("অফলাইন ও অনলাইন একীভূত হাজিরা তালিকা", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("add_offline_member_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Photo Picker Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val previewBmp = remember(selectedPhotoPath) {
                            if (selectedPhotoPath.isNotBlank()) {
                                runCatching { android.graphics.BitmapFactory.decodeFile(selectedPhotoPath) }.getOrNull()
                            } else null
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(PrimaryGreen.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (previewBmp != null) {
                                Image(
                                    bitmap = previewBmp.asImageBitmap(),
                                    contentDescription = "মুসল্লির ছবি",
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(26.dp))
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                val target = RijalulFajrPhotoCardService.createCameraCaptureUri(context)
                                if (target != null) {
                                    pendingCameraPath = target.second.absolutePath
                                    runCatching { cameraLauncher.launch(target.first) }
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_offline_member_camera_btn")
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ক্যামেরা", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_offline_member_gallery_btn")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("গ্যালারি", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // Name Input
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("মুসল্লির নাম *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_offline_member_name_input")
                )

                // Designation Dropdown Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = titleBn,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("পদবি নির্বাচন করুন") },
                        trailingIcon = {
                            IconButton(
                                onClick = { designationExpanded = !designationExpanded },
                                modifier = Modifier.testTag("add_offline_member_designation_dropdown_btn")
                            ) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "পদবি তালিকা")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = designationExpanded,
                        onDismissRequest = { designationExpanded = false }
                    ) {
                        DESIGNATION_DROPDOWN_OPTIONS.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, fontWeight = if (option == titleBn) FontWeight.Bold else FontWeight.Normal) },
                                onClick = {
                                    titleBn = option
                                    designationExpanded = false
                                }
                            )
                        }
                    }
                }

                // Village / Mahalla (replaces Halqa)
                OutlinedTextField(
                    value = villageOrArea,
                    onValueChange = { villageOrArea = it },
                    label = { Text("গ্রাম / মহল্লা") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_offline_member_village_input")
                )

                // Mobile (11 digits) & PIN Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = MosqueCloudRepository.sanitizeMobilePhoneInput(it) },
                        label = { Text("মোবাইল নম্বর (১১ ডিজিট)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("পিন (৪ ডিজিট)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }

                // Historical / Prior Attendance Days
                OutlinedTextField(
                    value = priorDaysInput,
                    onValueChange = { priorDaysInput = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("পূর্বের হাজিরা (কত দিন আগে থেকে শুরু করেছেন)") },
                    supportingText = { Text("আগে থেকে নিয়মিত পড়ে থাকলে সেই দিন সংখ্যা দিন (ডিফল্ট: ০)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_offline_member_prior_days_input")
                )

                // Age Group Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = ageGroup == CloudMosqueMember.AGE_YOUTH,
                        onClick = { ageGroup = CloudMosqueMember.AGE_YOUTH },
                        label = { Text("কিশোর / যুবক", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Color.White),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = ageGroup == CloudMosqueMember.AGE_ADULT,
                        onClick = { ageGroup = CloudMosqueMember.AGE_ADULT },
                        label = { Text("প্রাপ্তবয়স্ক", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Color.White),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Mark Present Toggle
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("আজকের হাজিরা এখনই উপস্থিত দিন", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Switch(
                            checked = markPresent,
                            onCheckedChange = { markPresent = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryGreen)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (!submitted && name.isNotBlank()) {
                            submitted = true
                            onAdd(
                                name.trim(),
                                titleBn.trim(),
                                villageOrArea.trim(),
                                ageGroup,
                                phone,
                                pin,
                                markPresent,
                                priorDaysInput.toIntOrNull() ?: 0
                            )
                        }
                    },
                    enabled = !submitted && name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("add_offline_member_submit_btn")
                ) {
                    Text("মুসল্লি যুক্ত করুন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MosqueMemberDetailPage(
    mosqueCode: String,
    mosque: CloudMosque?,
    member: CloudMosqueMember,
    contactPhone: String,
    isManager: Boolean,
    isFounder: Boolean,
    todayDateKey: String,
    dawahHistory: List<CloudMemberDawahLog>,
    allMembers: List<CloudMosqueMember> = emptyList(),
    onCallPhone: (String) -> Unit,
    onCopyId: (String) -> Unit,
    onSaveEdit: (name: String, titleBn: String, villageOrArea: String, phone: String) -> Unit,
    onDeleteMember: () -> Unit,
    onPhotoUpdated: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val detailScope = rememberCoroutineScope()
    var isEditing by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var editName by remember(member.displayName) { mutableStateOf(member.displayName) }
    var editTitle by remember(member.titleBn) { mutableStateOf(member.effectiveTitleBn()) }
    var designationExpanded by remember { mutableStateOf(false) }
    var editVillage by remember(member.halka) { mutableStateOf(member.halka) }
    var editPhone by remember(contactPhone) { mutableStateOf(contactPhone) }
    var localPhotoTick by remember(member.uid) { mutableIntStateOf(0) }
    var pendingCameraPath by remember { mutableStateOf<String?>(null) }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCropFilePath by remember { mutableStateOf<String?>(null) }

    val memberPhotoBmp = remember(member.uid, localPhotoTick) {
        val f = memberPhotoFile(context, member.uid)
        if (f.exists()) runCatching { android.graphics.BitmapFactory.decodeFile(f.absolutePath) }.getOrNull() else null
    }
    val memberGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingCropUri = uri
            pendingCropFilePath = null
        }
    }
    val memberCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val path = pendingCameraPath
        pendingCameraPath = null
        if (ok && !path.isNullOrBlank()) {
            pendingCropFilePath = path
            pendingCropUri = null
        }
    }

    if (pendingCropUri != null || pendingCropFilePath != null) {
        PhotoCropDialog(
            sourceUri = pendingCropUri,
            sourceFilePath = pendingCropFilePath,
            onCroppedFileReady = { croppedPath ->
                pendingCropUri = null
                pendingCropFilePath = null
                if (saveMemberPhotoFromFilePath(context, member.uid, croppedPath)) {
                    localPhotoTick++
                    onPhotoUpdated()
                }
            },
            onDismiss = {
                pendingCropUri = null
                pendingCropFilePath = null
            }
        )
    }

    var checkinHistory by remember { mutableStateOf<List<CloudMosqueCheckin>>(emptyList()) }
    var isLoadingHistory by remember { mutableStateOf(true) }
    var selectedEditDateKey by remember { mutableStateOf<String?>(null) }
    var isSavingPastDate by remember { mutableStateOf(false) }

    LaunchedEffect(mosqueCode, member.uid) {
        isLoadingHistory = true
        MosqueCloudRepository.fetchMemberCheckinHistory(context, mosqueCode, member.uid, limit = 180)
            .onSuccess { checkinHistory = it }
        isLoadingHistory = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("mosque_member_detail_page"),
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(member.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("মুসল্লি প্রোফাইল ও হাজিরা হিস্ট্রি", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("mosque_member_detail_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    },
                    actions = {
                        if (isManager) {
                            IconButton(
                                onClick = { isEditing = !isEditing },
                                modifier = Modifier.testTag("mosque_member_edit_btn")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "সম্পাদনা", tint = DeepEmerald)
                            }
                            if (!isFounder) {
                                IconButton(
                                    onClick = { showDeleteConfirm = true },
                                    modifier = Modifier.testTag("mosque_member_delete_btn")
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "মুছুন", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Profile Card
                item(key = "detail_hero") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = DeepEmerald,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(SoftGold.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (memberPhotoBmp != null) {
                                        Image(
                                            bitmap = memberPhotoBmp.asImageBitmap(),
                                            contentDescription = member.displayName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text(
                                            text = BengaliFormat.number(member.serialNumber),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = SoftGold
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(member.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(
                                        text = "${member.effectiveTitleBn()}" + if (member.halka.isNotBlank()) " · ${member.halka}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftGold
                                    )
                                    Text(
                                        text = "আইডি: ${member.effectiveLoginId()} · ${if (member.isOfflineManaged) "অফলাইন সদস্য" else "অনলাইন সদস্য"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                                IconButton(onClick = { onCopyId(member.effectiveLoginId()) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "আইডি কপি", tint = SoftGold, modifier = Modifier.size(18.dp))
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(BengaliFormat.number(member.totalPresentDays), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = SoftGold)
                                    Text("মোট উপস্থিত দিন", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(BengaliFormat.number(member.streakDays), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("টানা ধারাবাহিকতা", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    val target = mosque?.campaignTargetDays ?: 40
                                    val pct = ((member.totalPresentDays * 100) / target.coerceAtLeast(1)).coerceIn(0, 100)
                                    Text("${BengaliFormat.number(pct)}%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("লক্ষ্য ${BengaliFormat.number(target)} দিন", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                }
                            }

                            if (isManager) {
                                var showStaffResetPinDialog by remember { mutableStateOf(false) }
                                var staffNewPinInput by remember { mutableStateOf("") }
                                var staffResetBusy by remember { mutableStateOf(false) }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val target = RijalulFajrPhotoCardService.createCameraCaptureUri(context)
                                            if (target != null) {
                                                pendingCameraPath = target.second.absolutePath
                                                runCatching { memberCameraLauncher.launch(target.first) }
                                            }
                                        },
                                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.65f)),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("mosque_member_photo_camera_btn")
                                    ) {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = SoftGold, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("ক্যামেরা ছবি", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                memberGalleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            }
                                        },
                                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.65f)),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("mosque_member_photo_gallery_btn")
                                    ) {
                                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = SoftGold, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("গ্যালারি ছবি", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (!isFounder) {
                                    OutlinedButton(
                                        onClick = {
                                            staffNewPinInput = ""
                                            showStaffResetPinDialog = true
                                        },
                                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.65f)),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("mosque_member_reset_pin_btn")
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = SoftGold, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("সদস্যের লগইন পিন রিসেট করুন", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (showStaffResetPinDialog) {
                                    AlertDialog(
                                        onDismissRequest = { if (!staffResetBusy) showStaffResetPinDialog = false },
                                        title = { Text("পিন রিসেট করুন", fontWeight = FontWeight.Bold) },
                                        text = {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    "${member.displayName} (${member.effectiveLoginId()})-এর জন্য নতুন ৪–৮ সংখ্যার পিন দিন:",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                                OutlinedTextField(
                                                    value = staffNewPinInput,
                                                    onValueChange = { if (it.length <= 8) staffNewPinInput = it },
                                                    label = { Text("নতুন পিন (যেমন: 1234)") },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        },
                                        confirmButton = {
                                            Button(
                                                enabled = !staffResetBusy && staffNewPinInput.trim().length >= 4,
                                                onClick = {
                                                    staffResetBusy = true
                                                    detailScope.launch {
                                                        MosqueCloudRepository.resetMemberPinByStaff(
                                                            context = context,
                                                            mosqueCode = mosqueCode,
                                                            targetMember = member,
                                                            newPinRaw = staffNewPinInput
                                                        ).onSuccess { setPin ->
                                                            android.widget.Toast.makeText(
                                                                context,
                                                                "${member.displayName}-এর নতুন পিন সেট হয়েছে: $setPin ✓",
                                                                android.widget.Toast.LENGTH_LONG
                                                            ).show()
                                                            showStaffResetPinDialog = false
                                                        }.onFailure { err ->
                                                            android.widget.Toast.makeText(
                                                                context,
                                                                err.message ?: "পিন রিসেট করা যায়নি",
                                                                android.widget.Toast.LENGTH_LONG
                                                            ).show()
                                                        }
                                                        staffResetBusy = false
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                                            ) {
                                                Text(if (staffResetBusy) "..." else "পিন সেট করুন")
                                            }
                                        },
                                        dismissButton = {
                                            TextButton(
                                                enabled = !staffResetBusy,
                                                onClick = { showStaffResetPinDialog = false }
                                            ) { Text("বাতিল") }
                                        }
                                    )
                                }
                            }

                            if (contactPhone.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { onCallPhone(contactPhone) },
                                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("কল করুন: $contactPhone", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Inline Edit Panel (Imam & Representative)
                if (isManager && isEditing) {
                    item(key = "detail_edit_form") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mosque_member_edit_form")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("সদস্যের তথ্য সম্পাদনা করুন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepEmerald)
                                OutlinedTextField(
                                    value = editName,
                                    onValueChange = { editName = it },
                                    label = { Text("মুসল্লির নাম *") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = editTitle,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("পদবি নির্বাচন করুন") },
                                        trailingIcon = {
                                            IconButton(onClick = { designationExpanded = !designationExpanded }) {
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = "পদবি")
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    DropdownMenu(
                                        expanded = designationExpanded,
                                        onDismissRequest = { designationExpanded = false }
                                    ) {
                                        DESIGNATION_DROPDOWN_OPTIONS.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option) },
                                                onClick = {
                                                    editTitle = option
                                                    designationExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = editVillage,
                                    onValueChange = { editVillage = it },
                                    label = { Text("গ্রাম / মহল্লা") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = editPhone,
                                    onValueChange = { editPhone = MosqueCloudRepository.sanitizeMobilePhoneInput(it) },
                                    label = { Text("মোবাইল নম্বর (১১ ডিজিট)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { isEditing = false },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("বাতিল") }
                                    Button(
                                        onClick = {
                                            if (editName.isNotBlank()) {
                                                onSaveEdit(editName.trim(), editTitle.trim(), editVillage.trim(), editPhone)
                                                isEditing = false
                                            }
                                        },
                                        enabled = editName.isNotBlank(),
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("mosque_member_edit_save_btn")
                                    ) { Text("সেভ করুন", fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }
                }

                // Unlocked Past-Date Attendance Editor (All mosques, Imam & Representative only)
                if (isManager) {
                    item(key = "detail_past_calendar_editor") {
                        val statusByDate = remember(checkinHistory) {
                            checkinHistory
                                .filter { MosqueCloudRepository.isBaseDailyDateKey(it.dateKey) }
                                .groupBy { it.dateKey }
                                .mapValues { (_, rows) -> rows.maxByOrNull { it.updatedAt } }
                        }
                        val calendarDateKeys = remember(todayDateKey) {
                            (39 downTo 0).map { offset ->
                                DawahRijalulFajrService.shiftDateKey(todayDateKey, -offset)
                            }
                        }
                        val monthNameForKey = remember {
                            { dk: String ->
                                val parts = dk.split("-")
                                val dNum = parts.getOrNull(2)?.toIntOrNull() ?: 1
                                val mNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
                                val mShort = when (mNum) {
                                    1 -> "জানু"
                                    2 -> "ফেব্রু"
                                    3 -> "মার্চ"
                                    4 -> "এপ্রি"
                                    5 -> "মে"
                                    6 -> "জুন"
                                    7 -> "জুলা"
                                    8 -> "আগ"
                                    9 -> "সেপ্টে"
                                    10 -> "অক্টো"
                                    11 -> "নভে"
                                    12 -> "ডিসে"
                                    else -> ""
                                }
                                "${BengaliFormat.number(dNum)} $mShort"
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.8.dp, PrimaryGreen.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mosque_member_past_calendar_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "পূর্বের হাজিরা ঠিক করুন (গত ৪০ দিন আনলক)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepEmerald
                                )
                                Text(
                                    text = "যেকোনো তারিখে ট্যাপ করে উপস্থিত, ওযর বা অনুপস্থিত দিন—হিসাব ও ধারাবাহিকতা স্বয়ংক্রিয়ভাবে ঠিক হয়ে যাবে।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                calendarDateKeys.chunked(7).forEach { weekKeys ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        weekKeys.forEach { dk ->
                                            val rowRec = statusByDate[dk]
                                            val isPresent = rowRec != null &&
                                                rowRec.confirmationStatus == "CONFIRMED" &&
                                                (rowRec.status == CloudMosqueMember.STATUS_PRESENT || rowRec.status == CloudMosqueMember.STATUS_PRESENT_LATE)
                                            val isExcused = rowRec != null &&
                                                rowRec.confirmationStatus == "CONFIRMED" &&
                                                rowRec.status == CloudMosqueMember.STATUS_EXCUSED
                                            val isPending = rowRec != null && rowRec.confirmationStatus == "PENDING"
                                            val isSelected = selectedEditDateKey == dk
                                            val dayNum = dk.takeLast(2).toIntOrNull() ?: 0
                                            val bgColor = when {
                                                isPresent -> PrimaryGreen.copy(alpha = 0.22f)
                                                isExcused -> SoftGold.copy(alpha = 0.28f)
                                                isPending -> Color(0xFFF59E0B).copy(alpha = 0.18f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                            }
                                            val txtColor = when {
                                                isPresent -> DeepEmerald
                                                isExcused -> Color(0xFF92400E)
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                            Surface(
                                                onClick = { selectedEditDateKey = if (isSelected) null else dk },
                                                shape = RoundedCornerShape(8.dp),
                                                color = bgColor,
                                                border = BorderStroke(
                                                    width = if (isSelected) 1.5.dp else if (dk == todayDateKey) 1.dp else 0.5.dp,
                                                    color = when {
                                                        isSelected -> DeepEmerald
                                                        dk == todayDateKey -> SoftGold
                                                        isPresent -> PrimaryGreen.copy(alpha = 0.5f)
                                                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                                    }
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(38.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxSize(),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        text = BengaliFormat.number(dayNum),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = if (isPresent || isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = txtColor
                                                    )
                                                    if (isPresent) {
                                                        Text("✓", style = MaterialTheme.typography.labelSmall, color = PrimaryGreen, fontWeight = FontWeight.Bold, lineHeight = 8.sp)
                                                    } else if (isExcused) {
                                                        Text("ও", style = MaterialTheme.typography.labelSmall, color = Color(0xFF92400E), fontWeight = FontWeight.Bold, lineHeight = 8.sp)
                                                    }
                                                }
                                            }
                                        }
                                        repeat(7 - weekKeys.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                                if (selectedEditDateKey != null) {
                                    val targetDk = selectedEditDateKey!!
                                    val applyStatus: (String, String) -> Unit = { cloudStatus, labelBn ->
                                        if (!isSavingPastDate) {
                                            isSavingPastDate = true
                                            detailScope.launch {
                                                MosqueCloudRepository.recordCheckIn(
                                                    context = context,
                                                    mosqueCode = mosqueCode,
                                                    member = member,
                                                    newStatus = cloudStatus,
                                                    dateKey = targetDk,
                                                    allMembersSnapshot = allMembers.ifEmpty { listOf(member) },
                                                    isStaffActor = true
                                                ).onSuccess {
                                                    val reconRes = MosqueCloudRepository.reconcileMemberStatsFromCheckins(
                                                        context = context,
                                                        mosqueCode = mosqueCode,
                                                        memberUid = member.uid,
                                                        todayDateKey = todayDateKey
                                                    )
                                                    MosqueCloudRepository.fetchMemberCheckinHistory(context, mosqueCode, member.uid, limit = 180)
                                                        .onSuccess { checkinHistory = it }
                                                    val summary = reconRes.getOrNull()?.let { (tot, stk) ->
                                                        " · মোট ${BengaliFormat.number(tot)} / টানা ${BengaliFormat.number(stk)} দিন"
                                                    }.orEmpty()
                                                    android.widget.Toast.makeText(
                                                        context,
                                                        "${monthNameForKey(targetDk)}: $labelBn সেভ হয়েছে ✓$summary",
                                                        android.widget.Toast.LENGTH_SHORT
                                                    ).show()
                                                }.onFailure { err ->
                                                    android.widget.Toast.makeText(
                                                        context,
                                                        err.message ?: "হাজিরা আপডেট করা যায়নি",
                                                        android.widget.Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                                isSavingPastDate = false
                                            }
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "নির্বাচিত তারিখ: ${monthNameForKey(targetDk)} ($targetDk)",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Button(
                                                    enabled = !isSavingPastDate,
                                                    onClick = { applyStatus(CloudMosqueMember.STATUS_PRESENT, "উপস্থিত") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("উপস্থিত", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                                }
                                                OutlinedButton(
                                                    enabled = !isSavingPastDate,
                                                    onClick = { applyStatus(CloudMosqueMember.STATUS_EXCUSED, "ওযর") },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("ওযর", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                                }
                                                OutlinedButton(
                                                    enabled = !isSavingPastDate,
                                                    onClick = { applyStatus(CloudMosqueMember.STATUS_ABSENT, "অনুপস্থিত") },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("অনুপস্থিত", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Attendance History Section
                item(key = "detail_history_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "হাজিরার হিস্ট্রি (সর্বশেষ ১৮০ দিন)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (isManager && !isLoadingHistory && checkinHistory.isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    detailScope.launch {
                                        MosqueCloudRepository.reconcileMemberStatsFromCheckins(
                                            context = context,
                                            mosqueCode = mosqueCode,
                                            memberUid = member.uid
                                        ).onSuccess { (exactTotal, exactStreak) ->
                                            android.widget.Toast.makeText(
                                                context,
                                                "হিসাব যাচাই সম্পন্ন: মোট ${BengaliFormat.number(exactTotal)} দিন · টানা ${BengaliFormat.number(exactStreak)} দিন ✓",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }.onFailure { err ->
                                            android.widget.Toast.makeText(
                                                context,
                                                err.message ?: "হিসাব যাচাই করা যায়নি",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("mosque_member_reconcile_stats_btn")
                            ) {
                                Text(
                                    text = "হিসাব যাচাই",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepEmerald
                                )
                            }
                        }
                    }
                }

                if (isLoadingHistory) {
                    item(key = "detail_history_loading") {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = PrimaryGreen)
                        }
                    }
                } else if (checkinHistory.isEmpty()) {
                    item(key = "detail_history_empty") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "এখনও হাজিরার বিস্তারিত রেকর্ড পাওয়া যায়নি।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(checkinHistory, key = { "hist_${it.id}_${it.dateKey}" }) { rec ->
                        val isPresRec = rec.status == CloudMosqueMember.STATUS_PRESENT || rec.status == CloudMosqueMember.STATUS_PRESENT_LATE
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = rec.dateKey,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isPresRec) PrimaryGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = when {
                                            rec.confirmationStatus == "OFFLINE_PENDING" -> "অফলাইনে সেভ ✓"
                                            isPresRec -> "উপস্থিত ✓"
                                            rec.status == CloudMosqueMember.STATUS_PENDING -> "অনুমোদন বাকি"
                                            else -> "অনুপস্থিত"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPresRec) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Dawah History Section
                if (dawahHistory.isNotEmpty()) {
                    item(key = "detail_dawah_header") {
                        Text(
                            text = "দাওয়াহ হিস্ট্রি (${BengaliFormat.number(dawahHistory.size)})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(dawahHistory.take(14), key = { "dh_${it.id}" }) { log ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(log.dateKey, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "লক্ষ্য ${BengaliFormat.number(log.todayTarget)} · দাওয়াত ${BengaliFormat.number(log.invitedToday)} · এনেছে ${BengaliFormat.number(log.broughtToday)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepEmerald
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("মুসল্লি মুছে ফেলবেন?", fontWeight = FontWeight.Bold) },
            text = { Text("${member.displayName}-কে এই মসজিদের তালিকা থেকে স্থায়ীভাবে মুছে ফেলতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteMember()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("মুছে ফেলুন") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("বাতিল") }
            }
        )
    }
}

private fun memberPhotoFile(context: Context, memberUid: String): File {
    val dir = File(context.filesDir, "member_photos")
    if (!dir.exists()) dir.mkdirs()
    val safeUid = memberUid.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "member" }
    return File(dir, "$safeUid.jpg")
}

private fun saveMemberPhotoFromUri(context: Context, memberUid: String, uri: Uri): Boolean {
    return runCatching {
        val tempPath = RijalulFajrPhotoCardService.savePickedPhotoToAppStorage(context, uri, "member_tmp")
            ?: return false
        val src = File(tempPath)
        val dest = memberPhotoFile(context, memberUid)
        src.copyTo(dest, overwrite = true)
        runCatching { src.delete() }
        dest.exists() && dest.length() > 0L
    }.getOrDefault(false)
}

private fun saveMemberPhotoFromFilePath(context: Context, memberUid: String, sourcePath: String): Boolean {
    return runCatching {
        val src = File(sourcePath)
        if (!src.exists()) return false
        val dest = memberPhotoFile(context, memberUid)
        if (src.canonicalPath != dest.canonicalPath) {
            src.copyTo(dest, overwrite = true)
        }
        dest.exists() && dest.length() > 0L
    }.getOrDefault(false)
}

private fun saveMosqueQrToGallery(context: Context, qrBitmap: Bitmap, joinCode: String): Boolean {
    return runCatching {
        val safeCode = joinCode.replace(Regex("[^A-Za-z0-9]"), "").ifBlank { "MOSQUE" }
        val fileName = "Deenlipi_QR_${safeCode}_${System.currentTimeMillis()}.png"
        val paddedSize = qrBitmap.width + 120
        val padded = Bitmap.createBitmap(paddedSize, paddedSize, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(padded)
        canvas.drawColor(android.graphics.Color.WHITE)
        canvas.drawBitmap(qrBitmap, 60f, 60f, null)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Deenlipi")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                padded.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: return false
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            padded.recycle()
            true
        } else {
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "Deenlipi"
            )
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, fileName)
            outFile.outputStream().use { out ->
                padded.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            padded.recycle()
            outFile.exists() && outFile.length() > 0L
        }
    }.getOrDefault(false)
}
