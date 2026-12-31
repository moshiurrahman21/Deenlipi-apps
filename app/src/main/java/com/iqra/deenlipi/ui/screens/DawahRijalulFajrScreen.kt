package com.iqra.deenlipi.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.iqra.deenlipi.data.DawahCampaignEntity
import com.iqra.deenlipi.data.DawahContactEntity
import com.iqra.deenlipi.data.DawahDailyChecklistEntity
import com.iqra.deenlipi.data.RijalulFajrAttendanceEntity
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import com.iqra.deenlipi.services.CloudMosqueMember
import com.iqra.deenlipi.services.DawahRijalulFajrService
import com.iqra.deenlipi.services.MemberDawahHistoryRow
import com.iqra.deenlipi.services.MemberQuickDawahEntry
import com.iqra.deenlipi.services.MosqueCloudRepository
import com.iqra.deenlipi.services.MosqueCommunityProfile
import com.iqra.deenlipi.services.MosqueCommunityService
import com.iqra.deenlipi.services.NetworkConnectivityObserver
import com.iqra.deenlipi.services.RijalulCardMode
import com.iqra.deenlipi.services.RijalulCardTheme
import com.iqra.deenlipi.services.RijalulDailyDawahLogService
import com.iqra.deenlipi.services.RijalulFajrChildProgress
import com.iqra.deenlipi.services.RijalulFajrPhotoCardService
import com.iqra.deenlipi.services.RijalulPhotoCardInput
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.ui.components.MosqueCommunityHubCard
import com.iqra.deenlipi.ui.components.RegularMusalliLeaderboardCard
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.dialogs.RijalulFajrPhotoCardDialog
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SupportAmber
import com.iqra.deenlipi.workers.SyncWorker
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DawahRijalulFajrScreen(
    todayDateKey: String = BengaliFormat.todayDateKey(),
    campaigns: List<DawahCampaignEntity> = emptyList(),
    children: List<RijalulFajrChildEntity> = emptyList(),
    attendances: List<RijalulFajrAttendanceEntity> = emptyList(),
    contacts: List<DawahContactEntity> = emptyList(),
    checklists: List<DawahDailyChecklistEntity> = emptyList(),
    onRegisterChild: (campaignId: String, name: String, age: Int, guardianArea: String, guardianPhone: String, buddy: String, goalDays: Int) -> Unit = { _, _, _, _, _, _, _ -> },
    onRegisterChildWithPhoto: ((campaignId: String, name: String, age: Int, guardianArea: String, guardianPhone: String, buddy: String, goalDays: Int, photoPath: String) -> Unit)? = null,
    onUpdateChild: ((childId: String, name: String, age: Int, guardianArea: String, guardianPhone: String, buddy: String, goalDays: Int, photoPath: String) -> Unit)? = null,
    onSetAttendance: (childId: String, campaignId: String, dateKey: String, status: String?) -> Unit = { _, _, _, _ -> },
    onMarkAllPresentToday: (campaignId: String, dateKey: String) -> Unit = { _, _ -> },
    onDeleteChild: (childId: String) -> Unit = {},
    onSaveDawahContact: (campaignId: String, name: String, relation: String, topic: String, stage: String, followUpDateKey: String, note: String) -> Unit = { _, _, _, _, _, _, _ -> },
    onSaveDawahContactFull: ((campaignId: String, name: String, guardianName: String, phone: String, relation: String, topic: String, stage: String, inviteTarget: Int, followUpDateKey: String, note: String) -> Unit)? = null,
    onUpdateDawahContact: ((contactId: String, name: String, guardianName: String, phone: String, relation: String, topic: String, stage: String, inviteTarget: Int, followUpDateKey: String, note: String) -> Unit)? = null,
    onAdvanceDawahStage: (contactId: String) -> Unit = {},
    onMarkFollowUpDone: (contactId: String, nextFollowUpDateKey: String) -> Unit = { _, _ -> },
    onDeleteDawahContact: (contactId: String) -> Unit = {},
    onSaveCampaign: (title: String, type: String, area: String, targetDays: Int, dailyTarget: Int, reward: String, sponsor: String) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteCampaign: (campaignId: String) -> Unit = {},
    onToggleChecklist: (campaignId: String, dateKey: String, itemId: String, completed: Boolean) -> Unit = { _, _, _, _ -> },
    onLoadSampleTemplate: (campaignId: String) -> Unit = {},
    onOpenBarakahFund: () -> Unit = {},
    onShowToast: (String) -> Unit = {},
    onBack: () -> Unit = {},
    onRegisterChildWithDetails: ((campaignId: String, name: String, age: Int, guardianArea: String, guardianPhone: String, buddy: String, goalDays: Int, photoPath: String, priorCompletedDays: Int, dawahTargetCount: Int) -> Unit)? = null,
    onUpdateChildWithTarget: ((childId: String, name: String, age: Int, guardianArea: String, guardianPhone: String, buddy: String, goalDays: Int, photoPath: String, dawahTargetCount: Int) -> Unit)? = null,
    onSaveDawahContactWithInviter: ((campaignId: String, inviterChildId: String, name: String, guardianName: String, phone: String, relation: String, topic: String, stage: String, inviteTarget: Int, followUpDateKey: String, note: String) -> Unit)? = null,
    onStartNewCampaign: ((title: String, type: String, area: String, targetDays: Int, dailyTarget: Int, reward: String, sponsor: String, carryOverFromCampaignId: String?) -> Unit)? = null,
    initialSharedPhotoPath: String? = null,
    onConsumeSharedPhoto: () -> Unit = {},
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadAllSampleData: (() -> Unit)? = null,
    onClearSampleData: () -> Unit = {},
    defaultUserName: String = ""
) {
    val context = LocalContext.current
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedCampaignId by rememberSaveable { mutableStateOf("") }
    var pendingSelectLatestCampaign by remember { mutableStateOf(false) }
    var previousCampaignIds by remember { mutableStateOf(campaigns.map { it.id }.toSet()) }
    var showCampaignDropdown by remember { mutableStateOf(false) }

    var memberSearchQuery by rememberSaveable { mutableStateOf("") }
    var attendanceStatusFilter by rememberSaveable { mutableStateOf("ALL") }
    var selectedStageFilter by rememberSaveable { mutableStateOf("ALL") }
    var quickDawahRefreshTick by remember { mutableIntStateOf(0) }
    var mosqueNotices by remember { mutableStateOf(MosqueCommunityService.getNotices(context)) }

    var showAddChildDialog by rememberSaveable { mutableStateOf(false) }
    var editingChildId by rememberSaveable { mutableStateOf<String?>(null) }
    val editingChild = remember(editingChildId, children) {
        children.firstOrNull { it.id == editingChildId }
    }
    var selectedProfileChildId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCloudMemberUid by rememberSaveable { mutableStateOf<String?>(null) }
    var cloudPhotoRefreshTick by remember { mutableIntStateOf(0) }

    var showAddDawahDialog by rememberSaveable { mutableStateOf(false) }
    var prefilledInviterChildId by rememberSaveable { mutableStateOf("") }
    var editingContactId by rememberSaveable { mutableStateOf<String?>(null) }
    val editingContact = remember(editingContactId, contacts) {
        contacts.firstOrNull { it.id == editingContactId }
    }

    var showNewCampaignDialog by rememberSaveable { mutableStateOf(false) }

    var photoCardInitialInput by remember { mutableStateOf<RijalulPhotoCardInput?>(null) }
    var photoCardChildBinding by remember { mutableStateOf<RijalulFajrChildEntity?>(null) }
    var mosquePrefRefreshTick by remember { mutableIntStateOf(0) }
    var showLiveCommunityScreen by rememberSaveable { mutableStateOf(false) }
    var showMosqueJamaatDialog by rememberSaveable { mutableStateOf(false) }
    var promptedMosqueLoginOnce by rememberSaveable { mutableStateOf(false) }
    var liveCommunityInitialPage by rememberSaveable { mutableIntStateOf(5) }
    var multiWaqtPopupMember by remember { mutableStateOf<CloudMosqueMember?>(null) }
    var showQuickChallengePopup by remember { mutableStateOf(false) }
    var deletingLocalCampaign by remember { mutableStateOf<DawahCampaignEntity?>(null) }
    var selectedAttendanceWaqt by rememberSaveable { mutableStateOf("fajr") }
    var challengeConfigTick by remember { mutableIntStateOf(0) }
    val challengePrefs = remember { context.getSharedPreferences("deenlipi_campaign_waqts", Context.MODE_PRIVATE) }
    val allWaqtOptions = remember {
        listOf(
            "fajr" to "ফজর",
            "dhuhr" to "যোহর",
            "asr" to "আসর",
            "maghrib" to "মাগরিব",
            "isha" to "ইশা"
        )
    }
    var showMarkAllConfirmDialog by remember { mutableStateOf(false) }
    var markAllUndoSnapshot by remember { mutableStateOf<Map<String, String?>?>(null) }
    var dawahTrackerMemberId by rememberSaveable { mutableStateOf<String?>(null) }
    val isInternetConnected by remember {
        NetworkConnectivityObserver.observeIsConnected(context)
    }.collectAsState(initial = NetworkConnectivityObserver.isInternetConnected(context))

    LaunchedEffect(campaigns) {
        if (pendingSelectLatestCampaign) {
            val added = campaigns.firstOrNull { it.id !in previousCampaignIds }
            if (added != null) {
                selectedCampaignId = added.id
                pendingSelectLatestCampaign = false
            }
        }
        previousCampaignIds = campaigns.map { it.id }.toSet()
    }

    val activeCampaign = remember(campaigns, selectedCampaignId) {
        campaigns.firstOrNull { it.id == selectedCampaignId }
            ?: campaigns.firstOrNull { it.isActive }
            ?: campaigns.firstOrNull()
    }
    val effectiveCampaignId = activeCampaign?.id ?: "default_rijalul_fajr_campaign"
    val defaultMosqueName = remember(activeCampaign, photoCardInitialInput, mosquePrefRefreshTick) {
        val campaignArea = activeCampaign?.mosqueOrArea
            ?.takeIf { it.isNotBlank() && it != "আমার মহল্লা / জামে মসজিদ" && it != "মহল্লা মসজিদ ও আশপাশ" }
            ?: activeCampaign?.title
            ?: "মহল্লা জামে মসজিদ"
        RijalulFajrPhotoCardService.getSavedMosqueName(context, fallback = campaignArea)
    }

    val scopedChildren = remember(children, effectiveCampaignId) {
        if (children.any { it.campaignId == effectiveCampaignId }) {
            children.filter { it.campaignId == effectiveCampaignId }
        } else {
            children
        }
    }

    val configuredWaqts = remember(effectiveCampaignId, challengeConfigTick) {
        val raw = challengePrefs.getString("waqts_$effectiveCampaignId", "fajr") ?: "fajr"
        val parsed = raw.split(",").map { it.trim() }.filter { it in listOf("fajr", "dhuhr", "asr", "maghrib", "isha") }
        parsed.ifEmpty { listOf("fajr") }
    }
    val configuredTargetDays = remember(effectiveCampaignId, activeCampaign?.targetDays, challengeConfigTick) {
        challengePrefs.getInt("days_$effectiveCampaignId", activeCampaign?.targetDays ?: 40).coerceIn(7, 365)
    }
    val activeWaqtKey = if (selectedAttendanceWaqt in configuredWaqts) selectedAttendanceWaqt else configuredWaqts.first()
    val effectiveAttendanceDateKey = if (activeWaqtKey == "fajr") todayDateKey else "${todayDateKey}_${activeWaqtKey}"

    val connectedLiveMosqueCode = remember(mosquePrefRefreshTick, showLiveCommunityScreen) {
        MosqueCloudRepository.getConnectedMosqueCode(context)
    }
    var rankingSubMode by rememberSaveable { mutableIntStateOf(0) } // 0: আমার মসজিদ, 1: সারা বাংলাদেশ / জেলা
    var mosqueLeaderboard by remember { mutableStateOf<List<com.iqra.deenlipi.services.CloudMosque>>(emptyList()) }
    LaunchedEffect(selectedSubTab, rankingSubMode, isInternetConnected, connectedLiveMosqueCode) {
        if (selectedSubTab == 2 && rankingSubMode == 1 && isInternetConnected) {
            MosqueCloudRepository.fetchMosqueLeaderboard(context, districtFilter = null)
                .onSuccess { list ->
                    mosqueLeaderboard = list.sortedWith(
                        compareByDescending<com.iqra.deenlipi.services.CloudMosque> { mq ->
                            val p = if (mq.todayDateKey == todayDateKey) mq.presentTodayCount else 0
                            val c = if (mq.todayDateKey == todayDateKey) mq.consistencyPct else 0
                            MosqueCommunityService.computeMosqueRankingScore(p, mq.memberCount, c)
                        }
                            .thenByDescending { if (it.todayDateKey == todayDateKey) it.presentTodayCount else 0 }
                            .thenByDescending { it.memberCount }
                    )
                }
        }
    }
    val unifiedScope = rememberCoroutineScope()
    val liveMosque by remember(connectedLiveMosqueCode) {
        if (connectedLiveMosqueCode.isBlank()) kotlinx.coroutines.flow.flowOf(null)
        else MosqueCloudRepository.observeMosque(context, connectedLiveMosqueCode)
    }.collectAsState(initial = null)
    val liveMembers by remember(connectedLiveMosqueCode) {
        if (connectedLiveMosqueCode.isBlank()) kotlinx.coroutines.flow.flowOf(emptyList())
        else MosqueCloudRepository.observeMembers(context, connectedLiveMosqueCode)
    }.collectAsState(initial = emptyList())
    val liveCheckins by remember(connectedLiveMosqueCode, effectiveAttendanceDateKey) {
        if (connectedLiveMosqueCode.isBlank()) kotlinx.coroutines.flow.flowOf(emptyMap())
        else MosqueCloudRepository.observeCloudCheckins(context, connectedLiveMosqueCode, effectiveAttendanceDateKey)
    }.collectAsState(initial = emptyMap())
    val liveNotices by remember(connectedLiveMosqueCode) {
        if (connectedLiveMosqueCode.isBlank()) kotlinx.coroutines.flow.flowOf(emptyList())
        else MosqueCloudRepository.observeNotices(context, connectedLiveMosqueCode)
    }.collectAsState(initial = emptyList())
    val cloudOfflineOverrides = remember(connectedLiveMosqueCode, effectiveAttendanceDateKey) {
        mutableStateMapOf<String, String>()
    }
    LaunchedEffect(connectedLiveMosqueCode, effectiveAttendanceDateKey) {
        if (connectedLiveMosqueCode.isNotBlank()) {
            val saved = MosqueCloudRepository.loadLocalOfflineStatusesForDate(context, effectiveAttendanceDateKey)
            saved.forEach { (uid, st) -> cloudOfflineOverrides["${effectiveAttendanceDateKey}_$uid"] = st }
            if (isInternetConnected) SyncWorker.enqueueImmediateSync(context)
        }
    }
    val portalMyUid = remember(mosquePrefRefreshTick, showLiveCommunityScreen) {
        MosqueCloudRepository.getSavedUid(context)
    }
    val portalMyAuthUid = remember(mosquePrefRefreshTick, showLiveCommunityScreen, liveMosque?.joinCode) {
        runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
    }
    val portalMyMember = remember(liveMembers, portalMyUid, portalMyAuthUid) {
        if (portalMyUid.isNotBlank()) {
            liveMembers.firstOrNull { it.uid == portalMyUid || it.effectiveLoginId().equals(portalMyUid, ignoreCase = true) }
        } else null
    } ?: remember(liveMembers, portalMyAuthUid) {
        if (portalMyAuthUid.isNotBlank()) liveMembers.firstOrNull { it.authUid == portalMyAuthUid } else null
    }
    val isPortalImam = if (portalMyMember != null) {
        portalMyMember.role == CloudMosqueMember.ROLE_IMAM
    } else {
        liveMosque?.isImam(portalMyAuthUid) == true
    }
    val isPortalDeputy = if (portalMyMember != null) {
        portalMyMember.role == CloudMosqueMember.ROLE_DEPUTY
    } else {
        portalMyAuthUid.isNotBlank() && liveMosque?.deputyUids?.contains(portalMyAuthUid) == true
    }
    val isPortalManager = isPortalImam || isPortalDeputy

    // Real-time Mosque Jamaat -> Auto-Silent sync whenever Imam updates any waqt time
    LaunchedEffect(
        liveMosque?.updatedAt,
        liveMosque?.fajrJamaat24,
        liveMosque?.dhuhrJamaat24,
        liveMosque?.asrJamaat24,
        liveMosque?.maghribJamaat24,
        liveMosque?.ishaJamaat24
    ) {
        val mq = liveMosque ?: return@LaunchedEffect
        if (mq.hasSyncedJamaatSchedule()) {
            val defaultSettings = com.iqra.deenlipi.data.AppSettingsEntity()
            com.iqra.deenlipi.services.PrayerAutoSilentService.applySyncedMosqueJamaatSchedule(
                context = context,
                fajr24 = mq.fajrJamaat24,
                dhuhr24 = mq.dhuhrJamaat24,
                asr24 = mq.asrJamaat24,
                maghrib24 = mq.maghribJamaat24,
                isha24 = mq.ishaJamaat24,
                settings = defaultSettings
            )
        }
    }

    // Auto-sync the user's own authLink role in Firestore the moment an Imam promotes/demotes them
    LaunchedEffect(connectedLiveMosqueCode, portalMyMember?.uid, portalMyMember?.role, isInternetConnected) {
        val me = portalMyMember
        if (connectedLiveMosqueCode.isNotBlank() && me != null && isInternetConnected) {
            MosqueCloudRepository.syncOwnAuthLinkRoleIfNeeded(context, connectedLiveMosqueCode, me)
        }
    }
    val isUnifiedCloudMode = connectedLiveMosqueCode.isNotBlank()
    val unifiedMosqueTitle = if (isUnifiedCloudMode) {
        liveMosque?.name?.ifBlank { connectedLiveMosqueCode } ?: connectedLiveMosqueCode
    } else {
        defaultMosqueName
    }
    var isSyncingLocalToMosque by remember { mutableStateOf(false) }

    fun isCloudMemberPresent(m: CloudMosqueMember): Boolean {
        val ov = cloudOfflineOverrides["${effectiveAttendanceDateKey}_${m.uid}"]
        if (ov != null) {
            return ov == CloudMosqueMember.STATUS_PRESENT || ov == CloudMosqueMember.STATUS_PRESENT_LATE
        }
        // Never display as approved/present while check-in is still PENDING approval
        if (liveCheckins[m.uid]?.confirmationStatus == CloudMosqueMember.STATUS_PENDING) return false
        if (m.isPendingOn(effectiveAttendanceDateKey)) return false
        return m.isPresentOn(effectiveAttendanceDateKey)
    }

    fun isCloudMemberPending(m: CloudMosqueMember): Boolean {
        val ov = cloudOfflineOverrides["${effectiveAttendanceDateKey}_${m.uid}"]
        return if (ov != null) {
            ov == CloudMosqueMember.STATUS_PENDING
        } else {
            m.isPendingOn(effectiveAttendanceDateKey) ||
                liveCheckins[m.uid]?.confirmationStatus == CloudMosqueMember.STATUS_PENDING
        }
    }

    val isolatedChildren = remember(scopedChildren, isUnifiedCloudMode) {
        if (isUnifiedCloudMode) emptyList() else scopedChildren
    }

    // Rank members internally for leaderboard/certificates,
    // while keeping the Attendance roster strictly sequential 1, 2, 3, 4... by registration order.
    val childProgressList = remember(isolatedChildren, attendances, effectiveAttendanceDateKey) {
        val raw = isolatedChildren.map { child ->
            DawahRijalulFajrService.computeChildProgress(child, attendances, effectiveAttendanceDateKey)
        }
        DawahRijalulFajrService.rankChildrenProgress(raw)
    }

    val attendanceOrderedProgress = remember(childProgressList) {
        childProgressList.sortedWith(compareBy<RijalulFajrChildProgress> { it.child.createdAt }.thenBy { it.child.id })
    }

    val serialByChildId = remember(attendanceOrderedProgress) {
        attendanceOrderedProgress.mapIndexed { idx, p -> p.child.id to (idx + 1) }.toMap()
    }

    val mosqueProfile = remember(defaultMosqueName, mosquePrefRefreshTick) {
        MosqueCommunityService.getProfile(context, fallbackMosque = defaultMosqueName)
    }

    val todayQuickDawahLog = remember(effectiveCampaignId, todayDateKey, quickDawahRefreshTick, activeCampaign) {
        RijalulDailyDawahLogService.getLogForDate(
            context = context,
            campaignId = effectiveCampaignId,
            dateKey = todayDateKey,
            defaultTarget = activeCampaign?.dailyDawahTarget ?: 5
        )
    }

    val quickDawahHistory = remember(effectiveCampaignId, quickDawahRefreshTick) {
        RijalulDailyDawahLogService.getHistory(context, effectiveCampaignId, limit = 14)
    }

    val inviterNameById = remember(children) {
        children.associate { it.id to it.childName }
    }
    val contactsByInviter = remember(contacts) {
        contacts.groupBy { it.inviterChildId }
    }

    val todayMemberQuickDawahById = remember(todayQuickDawahLog) {
        todayQuickDawahLog.memberEntries.associateBy { it.memberId }
    }
    val dawahTrackerMember = remember(dawahTrackerMemberId, scopedChildren) {
        scopedChildren.firstOrNull { it.id == dawahTrackerMemberId }
    }
    val dawahScope = rememberCoroutineScope()

    // Auto-sync queued offline attendance to Firestore whenever internet returns
    LaunchedEffect(isInternetConnected, connectedLiveMosqueCode) {
        if (isInternetConnected && connectedLiveMosqueCode.isNotBlank()) {
            SyncWorker.enqueueImmediateSync(context)
        }
    }

    fun setAttendanceUnified(child: RijalulFajrChildEntity, dateKey: String, status: String?) {
        // 1. Always save locally first so UI immediately reflects Present/Absent even offline
        onSetAttendance(child.id, child.campaignId, dateKey, status)
        // 2. If connected to a Mosque, queue/sync automatically to Firestore
        if (connectedLiveMosqueCode.isNotBlank()) {
            dawahScope.launch {
                MosqueCloudRepository.queueLocalAttendanceForCloudSync(
                    context = context,
                    mosqueCode = connectedLiveMosqueCode,
                    memberId = child.id,
                    memberName = child.childName,
                    dateKey = dateKey,
                    status = status,
                    isStaffAction = true
                )
            }
        }
    }

    val filteredChildProgress = remember(attendanceOrderedProgress, memberSearchQuery, attendanceStatusFilter) {
        val q = memberSearchQuery.trim().lowercase()
        attendanceOrderedProgress.filter { progress ->
            val matchesStatus = when (attendanceStatusFilter) {
                "PRESENT" -> progress.todayStatus == DawahRijalulFajrService.ATTENDANCE_PRESENT
                "ABSENT" -> progress.todayStatus != DawahRijalulFajrService.ATTENDANCE_PRESENT
                "CALLABLE" -> progress.child.guardianPhone.isNotBlank()
                else -> true
            }
            val matchesQuery = q.isBlank() ||
                progress.child.childName.lowercase().contains(q) ||
                progress.child.guardianNameAndArea.lowercase().contains(q) ||
                progress.child.fajrBuddyName.lowercase().contains(q)
            matchesStatus && matchesQuery
        }
    }

    val filteredContacts = remember(contacts, selectedStageFilter) {
        if (selectedStageFilter == "ALL") contacts
        else contacts.filter { it.stage == selectedStageFilter }
    }

    val turnoutHistory = remember(attendances, effectiveCampaignId, todayDateKey) {
        DawahRijalulFajrService.computeAttendanceHistory(
            attendanceRecords = attendances,
            campaignId = effectiveCampaignId,
            days = 14,
            todayDateKey = todayDateKey
        )
    }

    val dawahSummary = remember(contacts, activeCampaign, todayDateKey) {
        DawahRijalulFajrService.computeDawahSummary(
            contacts = contacts,
            dailyTarget = activeCampaign?.dailyDawahTarget ?: 3,
            todayDateKey = todayDateKey
        )
    }

    val fajrPresentToday = childProgressList.count {
        it.todayStatus == DawahRijalulFajrService.ATTENDANCE_PRESENT
    }

    fun copyAndNotify(text: String, toastMessage: String) {
        runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("Deenlipi Dawah", text))
        }
        onShowToast(toastMessage)
    }

    fun sharePlainText(text: String, title: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, title))
        }
    }

    fun dialOrCopyPhone(phone: String) {
        val clean = phone.filter { it.isDigit() || it == '+' }
        if (clean.isBlank()) return
        val started = runCatching {
            context.startActivity(
                Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }.isSuccess
        if (!started) {
            copyAndNotify(phone, "নম্বর কপি হয়েছে: $phone")
        }
    }

    fun openGroupPhotoCard(preloadedPhotoPath: String = "") {
        photoCardChildBinding = null
        val maxStreak = childProgressList.maxOfOrNull { it.currentStreakDays }?.coerceAtLeast(1) ?: 1
        photoCardInitialInput = RijalulPhotoCardInput(
            mode = RijalulCardMode.GROUP_FAJR,
            theme = RijalulCardTheme.EMERALD_NOOR,
            personName = activeCampaign?.title?.ifBlank { "রিজালুল ফজর দল" } ?: "রিজালুল ফজর দল",
            mosqueName = mosqueProfile.mosqueName,
            currentDays = maxStreak,
            goalDays = activeCampaign?.targetDays ?: 40,
            streakDays = maxStreak,
            invitationText = RijalulFajrPhotoCardService.GROUP_FAJR_MOTIVATION_PRESETS.first(),
            fajrTimeText = mosqueProfile.fajrJamaatTime,
            guardianOrTeam = activeCampaign?.sponsorNote ?: "",
            photoPath = preloadedPhotoPath,
            dateLabelBn = todayDateKey,
            campaignTitle = activeCampaign?.title ?: "রিজালুল ফজর ৪০ দিন চ্যালেঞ্জ",
            congregationCount = fajrPresentToday,
            mosqueCode = mosqueProfile.joinCode
        )
    }

    fun openMosqueWallPosterCard() {
        photoCardChildBinding = null
        photoCardInitialInput = RijalulPhotoCardInput(
            mode = RijalulCardMode.MOSQUE_WALL_POSTER,
            theme = RijalulCardTheme.EMERALD_NOOR,
            personName = mosqueProfile.mosqueName,
            mosqueName = mosqueProfile.mosqueName,
            currentDays = 40,
            goalDays = activeCampaign?.targetDays ?: 40,
            fajrTimeText = mosqueProfile.fajrJamaatTime,
            dateLabelBn = todayDateKey,
            mosqueCode = mosqueProfile.joinCode
        )
    }

    LaunchedEffect(initialSharedPhotoPath) {
        if (!initialSharedPhotoPath.isNullOrBlank()) {
            openGroupPhotoCard(preloadedPhotoPath = initialSharedPhotoPath)
            onConsumeSharedPhoto()
        }
    }

    fun openPhotoCardForChild(
        progress: RijalulFajrChildProgress,
        forceCertificate: Boolean = false,
        overrideMode: RijalulCardMode? = null
    ) {
        val mode = overrideMode ?: if (forceCertificate || progress.hasCompletedGoal) {
            RijalulCardMode.ATTENDANCE_40_CARD
        } else {
            RijalulCardMode.DAILY_HERO
        }
        val displayDays = if (progress.hasCompletedGoal) progress.goalDays else progress.currentStreakDays.coerceAtLeast(1)
        photoCardChildBinding = progress.child
        photoCardInitialInput = RijalulPhotoCardInput(
            mode = mode,
            theme = RijalulCardTheme.EMERALD_NOOR,
            personName = progress.child.childName,
            mosqueName = mosqueProfile.mosqueName,
            currentDays = if (mode == RijalulCardMode.ATTENDANCE_40_CARD) progress.totalPresentDays else displayDays,
            goalDays = progress.goalDays,
            streakDays = progress.currentStreakDays.coerceAtLeast(1),
            invitationText = if (progress.hasCompletedGoal) {
                "আলহামদুলিল্লাহ, রিজালুল ফজর লক্ষ্য পূর্ণ"
            } else {
                RijalulFajrPhotoCardService.CALL_TO_ACTION_PRESETS.first()
            },
            fajrTimeText = mosqueProfile.fajrJamaatTime,
            guardianOrTeam = progress.child.guardianNameAndArea.ifBlank { activeCampaign?.sponsorNote ?: "" },
            photoPath = progress.child.photoPath,
            dateLabelBn = todayDateKey,
            campaignTitle = activeCampaign?.title ?: "রিজালুল ফজর ৪০ দিন চ্যালেঞ্জ",
            rankNumber = progress.rankPosition,
            rankTierBn = progress.rankTierBn,
            serialNumber = serialByChildId[progress.child.id] ?: 0,
            mosqueCode = mosqueProfile.joinCode
        )
    }

    fun openInviteCardForPerson(
        personName: String,
        guardianName: String = "",
        inviteCount: Int = 1,
        customInvitation: String? = null
    ) {
        photoCardChildBinding = null
        photoCardInitialInput = RijalulPhotoCardInput(
            mode = RijalulCardMode.DAWAH_INVITE,
            theme = RijalulCardTheme.IVORY_MINIMAL,
            personName = personName,
            mosqueName = defaultMosqueName,
            currentDays = inviteCount.coerceAtLeast(1),
            goalDays = activeCampaign?.targetDays ?: 40,
            invitationText = customInvitation ?: RijalulFajrPhotoCardService.INVITE_PRESETS.first(),
            guardianOrTeam = guardianName,
            dateLabelBn = todayDateKey,
            campaignTitle = activeCampaign?.title ?: "রিজালুল ফজর ৪০ দিন চ্যালেঞ্জ"
        )
    }

    val selectedProfileProgress = remember(selectedProfileChildId, childProgressList) {
        childProgressList.firstOrNull { it.child.id == selectedProfileChildId }
    }
    val selectedCloudMember = remember(selectedCloudMemberUid, liveMembers) {
        if (selectedCloudMemberUid.isNullOrBlank()) null
        else liveMembers.firstOrNull { it.uid == selectedCloudMemberUid }
    }

    // STRICT LOGIN GATE: Never render an unauthenticated dashboard or duplicate offline roster when not logged into a mosque.
    if (!isUnifiedCloudMode) {
        val localPresentIdsToday = remember(attendances, effectiveAttendanceDateKey) {
            attendances
                .filter { it.dateKey == effectiveAttendanceDateKey && it.status == DawahRijalulFajrService.ATTENDANCE_PRESENT }
                .map { it.childId }
                .toSet()
        }
        MosqueCommunityLiveScreen(
            todayDateKey = todayDateKey,
            defaultMosqueName = defaultMosqueName,
            defaultUserName = defaultUserName,
            localChildrenToSync = scopedChildren,
            localPresentChildIdsToday = localPresentIdsToday,
            localMemberTotalPresentDays = childProgressList.associate { it.child.id to it.totalPresentDays },
            initialPage = 5,
            onOpenWallPoster = { mName, mCode, mFajr ->
                MosqueCommunityService.saveProfile(
                    context,
                    MosqueCommunityProfile(
                        mosqueName = mName,
                        district = mosqueProfile.district,
                        fajrJamaatTime = mFajr,
                        joinCode = mCode
                    )
                )
                mosquePrefRefreshTick++
                openMosqueWallPosterCard()
            },
            onOpenPhotoCardStudio = { openGroupPhotoCard() },
            onOpenBarakahFund = onOpenBarakahFund,
            onShowToast = onShowToast,
            onDismiss = {
                mosquePrefRefreshTick++
                if (MosqueCloudRepository.getConnectedMosqueCode(context).isBlank()) {
                    onBack()
                }
            }
        )
    } else if (selectedCloudMember != null) {
        val safeUid = selectedCloudMember.uid.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "member" }
        val photoFile = remember(safeUid, cloudPhotoRefreshTick) {
            File(File(context.filesDir, "member_photos"), "$safeUid.jpg")
        }
        val cloudPhotoPath = if (photoFile.exists()) photoFile.absolutePath else ""
        var cloudMemberHistory by remember(connectedLiveMosqueCode, selectedCloudMember.uid) {
            mutableStateOf<List<com.iqra.deenlipi.services.CloudMosqueCheckin>>(emptyList())
        }
        LaunchedEffect(connectedLiveMosqueCode, selectedCloudMember.uid, isInternetConnected) {
            if (connectedLiveMosqueCode.isNotBlank() && selectedCloudMember.uid.isNotBlank()) {
                MosqueCloudRepository.fetchMemberCheckinHistory(
                    context = context,
                    mosqueCode = connectedLiveMosqueCode,
                    memberUid = selectedCloudMember.uid,
                    limit = 180
                ).onSuccess { rows ->
                    cloudMemberHistory = rows
                }
            }
        }
        val mergedCloudAttendances = remember(attendances, children, selectedCloudMember, cloudMemberHistory, cloudOfflineOverrides.toMap(), effectiveAttendanceDateKey) {
            val byDate = linkedMapOf<String, RijalulFajrAttendanceEntity>()
            // 1. Seed with authentic per-date records from local Room (by UID or matching member name)
            val matchingLegacyChildIds = children
                .filter { it.childName.trim().equals(selectedCloudMember.displayName.trim(), ignoreCase = true) }
                .map { it.id }
                .toSet()
            attendances
                .filter { it.childId == selectedCloudMember.uid || it.childId in matchingLegacyChildIds }
                .filter { MosqueCloudRepository.isBaseDailyDateKey(it.dateKey) }
                .forEach { rec ->
                    byDate[rec.dateKey] = rec.copy(childId = selectedCloudMember.uid)
                }
            // 2. Overlay authoritative per-date Firestore checkins so historical dates (e.g. Dec 3..15) ALWAYS show accurately
            cloudMemberHistory
                .filter { MosqueCloudRepository.isBaseDailyDateKey(it.dateKey) }
                .sortedBy { it.updatedAt }
                .forEach { c ->
                    val mappedStatus = when {
                        c.confirmationStatus == "CONFIRMED" &&
                            (c.status == CloudMosqueMember.STATUS_PRESENT || c.status == CloudMosqueMember.STATUS_PRESENT_LATE) ->
                            DawahRijalulFajrService.ATTENDANCE_PRESENT
                        c.confirmationStatus == "CONFIRMED" && c.status == CloudMosqueMember.STATUS_EXCUSED ->
                            DawahRijalulFajrService.ATTENDANCE_EXCUSED
                        c.confirmationStatus == "PENDING" ->
                            DawahRijalulFajrService.ATTENDANCE_PENDING
                        else -> DawahRijalulFajrService.ATTENDANCE_ABSENT
                    }
                    byDate[c.dateKey] = RijalulFajrAttendanceEntity(
                        id = "${selectedCloudMember.uid}_${c.dateKey}",
                        campaignId = effectiveCampaignId,
                        childId = selectedCloudMember.uid,
                        dateKey = c.dateKey,
                        status = mappedStatus,
                        updatedAt = c.updatedAt
                    )
                }
            // 3. Apply live status for today's active daily key (never let stale Room PRESENT override ABSENT)
            if (MosqueCloudRepository.isBaseDailyDateKey(effectiveAttendanceDateKey)) {
                val todayPresent = isCloudMemberPresent(selectedCloudMember)
                val todayPending = isCloudMemberPending(selectedCloudMember)
                if (todayPresent) {
                    byDate[effectiveAttendanceDateKey] = RijalulFajrAttendanceEntity(
                        id = "${selectedCloudMember.uid}_$effectiveAttendanceDateKey",
                        campaignId = effectiveCampaignId,
                        childId = selectedCloudMember.uid,
                        dateKey = effectiveAttendanceDateKey,
                        status = DawahRijalulFajrService.ATTENDANCE_PRESENT,
                        updatedAt = System.currentTimeMillis()
                    )
                } else if (todayPending) {
                    byDate[effectiveAttendanceDateKey] = RijalulFajrAttendanceEntity(
                        id = "${selectedCloudMember.uid}_$effectiveAttendanceDateKey",
                        campaignId = effectiveCampaignId,
                        childId = selectedCloudMember.uid,
                        dateKey = effectiveAttendanceDateKey,
                        status = DawahRijalulFajrService.ATTENDANCE_PENDING,
                        updatedAt = System.currentTimeMillis()
                    )
                } else if (selectedCloudMember.todayDateKey == effectiveAttendanceDateKey &&
                    selectedCloudMember.todayStatus == CloudMosqueMember.STATUS_ABSENT
                ) {
                    byDate[effectiveAttendanceDateKey] = RijalulFajrAttendanceEntity(
                        id = "${selectedCloudMember.uid}_$effectiveAttendanceDateKey",
                        campaignId = effectiveCampaignId,
                        childId = selectedCloudMember.uid,
                        dateKey = effectiveAttendanceDateKey,
                        status = DawahRijalulFajrService.ATTENDANCE_ABSENT,
                        updatedAt = System.currentTimeMillis()
                    )
                }
            }
            byDate.values.sortedBy { it.dateKey }
        }
        val syntheticChild = remember(selectedCloudMember, cloudPhotoPath, effectiveCampaignId, configuredTargetDays, mergedCloudAttendances, effectiveAttendanceDateKey) {
            val baseTodayKey = if (MosqueCloudRepository.isBaseDailyDateKey(effectiveAttendanceDateKey)) effectiveAttendanceDateKey else todayDateKey
            val loggedPresentCount = mergedCloudAttendances.count {
                it.dateKey <= baseTodayKey && it.status == DawahRijalulFajrService.ATTENDANCE_PRESENT
            }
            // Prevent double-counting: cloud totalPresentDays already includes synced/logged days.
            val nonOverlappingPriorDays = (selectedCloudMember.totalPresentDays - loggedPresentCount).coerceAtLeast(0)
            val earliestRecordMs = mergedCloudAttendances.minOfOrNull { it.dateKey }?.let { dk ->
                runCatching {
                    java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
                        timeZone = BengaliFormat.dhakaTimeZone
                    }.parse(dk)?.time
                }.getOrNull()
            }
            val effectiveCreatedAt = listOfNotNull(
                selectedCloudMember.joinedAt.takeIf { it > 0L },
                earliestRecordMs?.takeIf { it > 0L }
            ).minOrNull() ?: System.currentTimeMillis()
            RijalulFajrChildEntity(
                id = selectedCloudMember.uid,
                campaignId = effectiveCampaignId,
                childName = selectedCloudMember.displayName,
                ageYears = 0,
                guardianNameAndArea = selectedCloudMember.halka.ifBlank { selectedCloudMember.effectiveTitleBn() },
                guardianPhone = "",
                fajrBuddyName = "",
                goalDays = configuredTargetDays,
                photoPath = cloudPhotoPath,
                priorCompletedDays = nonOverlappingPriorDays,
                dawahTargetCount = 1,
                createdAt = effectiveCreatedAt
            )
        }
        val cloudMemberProgress = remember(syntheticChild, mergedCloudAttendances, todayDateKey) {
            DawahRijalulFajrService.computeChildProgress(syntheticChild, mergedCloudAttendances, todayDateKey)
        }
        RijalulFajrMemberProfileScreen(
            progress = cloudMemberProgress,
            attendances = mergedCloudAttendances,
            mosqueName = unifiedMosqueTitle,
            memberContacts = emptyList(),
            todayDateKey = todayDateKey,
            canEditAttendance = isPortalManager,
            onBack = { selectedCloudMemberUid = null },
            onSetAttendance = { dateKey, status ->
                if (!isPortalManager) {
                    onShowToast("শুধু ইমাম বা প্রতিনিধি হাজিরা পরিবর্তন করতে পারবেন")
                } else {
                    val cloudStatus = when (status) {
                        DawahRijalulFajrService.ATTENDANCE_PRESENT -> CloudMosqueMember.STATUS_PRESENT
                        DawahRijalulFajrService.ATTENDANCE_EXCUSED -> CloudMosqueMember.STATUS_EXCUSED
                        else -> CloudMosqueMember.STATUS_ABSENT
                    }
                    val overrideKey = "${dateKey}_${selectedCloudMember.uid}"
                    val prevOverride = cloudOfflineOverrides[overrideKey]
                    if (dateKey == effectiveAttendanceDateKey || dateKey == todayDateKey) {
                        cloudOfflineOverrides[overrideKey] = cloudStatus
                    }
                    unifiedScope.launch {
                        MosqueCloudRepository.recordCheckIn(
                            context = context,
                            mosqueCode = connectedLiveMosqueCode,
                            member = selectedCloudMember,
                            newStatus = cloudStatus,
                            dateKey = dateKey,
                            allMembersSnapshot = liveMembers,
                            isStaffActor = true
                        ).onSuccess {
                            if (dateKey < todayDateKey) {
                                MosqueCloudRepository.reconcileMemberStatsFromCheckins(
                                    context = context,
                                    mosqueCode = connectedLiveMosqueCode,
                                    memberUid = selectedCloudMember.uid,
                                    todayDateKey = todayDateKey
                                )
                            }
                            onSetAttendance(selectedCloudMember.uid, effectiveCampaignId, dateKey, status)
                            MosqueCloudRepository.fetchMemberCheckinHistory(
                                context = context,
                                mosqueCode = connectedLiveMosqueCode,
                                memberUid = selectedCloudMember.uid,
                                limit = 180
                            ).onSuccess { rows -> cloudMemberHistory = rows }
                        }.onFailure { err ->
                            if (prevOverride != null) cloudOfflineOverrides[overrideKey] = prevOverride
                            else cloudOfflineOverrides.remove(overrideKey)
                            onShowToast(err.message ?: "হাজিরা আপডেট করা যায়নি")
                        }
                    }
                }
            },
            onCallMember = { onShowToast("সদস্য প্রোফাইল থেকে কল করুন") },
            onEditMember = { onShowToast("সেটিংস থেকে সদস্যের দায়িত্ব ও পদবি পরিবর্তন করুন") },
            onUpdatePhotoPath = { newPath ->
                runCatching {
                    val dir = File(context.filesDir, "member_photos").apply { mkdirs() }
                    val dest = File(dir, "$safeUid.jpg")
                    val src = File(newPath)
                    if (src.exists() && src.canonicalPath != dest.canonicalPath) {
                        src.copyTo(dest, overwrite = true)
                    }
                    cloudPhotoRefreshTick++
                }
            },
            onOpenPhotoCard = { forceCert ->
                openPhotoCardForChild(cloudMemberProgress, forceCertificate = forceCert)
            },
            onAddMemberDawah = { showAddDawahDialog = true },
            onInvitePhotoCard = {},
            onFollowUpDone = {},
            onAdvanceStage = {},
            onShowToast = onShowToast,
            onDeleteMember = if (isPortalManager && !(selectedCloudMember.role == CloudMosqueMember.ROLE_IMAM && selectedCloudMember.serialNumber == 1)) {
                {
                    val mq = liveMosque
                    if (mq != null) {
                        unifiedScope.launch {
                            MosqueCloudRepository.deleteMemberByStaff(
                                context = context,
                                mosque = mq,
                                targetMember = selectedCloudMember
                            ).onSuccess {
                                selectedCloudMemberUid = null
                                onShowToast("${selectedCloudMember.displayName} তালিকা থেকে মুছে ফেলা হয়েছে ✓")
                            }.onFailure { err ->
                                onShowToast(err.message ?: "মুছে ফেলা যায়নি")
                            }
                        }
                    }
                }
            } else null
        )
    } else if (selectedProfileProgress != null) {
        val memberContacts = contactsByInviter[selectedProfileProgress.child.id].orEmpty()
        RijalulFajrMemberProfileScreen(
            progress = selectedProfileProgress,
            attendances = attendances,
            mosqueName = defaultMosqueName,
            memberContacts = memberContacts,
            todayDateKey = todayDateKey,
            onBack = { selectedProfileChildId = null },
            onSetAttendance = { dateKey, status ->
                onSetAttendance(
                    selectedProfileProgress.child.id,
                    selectedProfileProgress.child.campaignId,
                    dateKey,
                    status
                )
            },
            onCallMember = {
                val p = selectedProfileProgress.child.guardianPhone.trim()
                if (p.isNotBlank()) {
                    dialOrCopyPhone(p)
                } else {
                    onShowToast("আগে মোবাইল নম্বর যুক্ত করুন")
                    editingChildId = selectedProfileProgress.child.id
                }
            },
            onEditMember = { editingChildId = selectedProfileProgress.child.id },
            onUpdatePhotoPath = { newPath ->
                val c = selectedProfileProgress.child
                if (onUpdateChildWithTarget != null) {
                    onUpdateChildWithTarget.invoke(
                        c.id, c.childName, c.ageYears, c.guardianNameAndArea,
                        c.guardianPhone, c.fajrBuddyName, c.goalDays, newPath, c.dawahTargetCount
                    )
                } else {
                    onUpdateChild?.invoke(
                        c.id, c.childName, c.ageYears, c.guardianNameAndArea,
                        c.guardianPhone, c.fajrBuddyName, c.goalDays, newPath
                    )
                }
            },
            onOpenPhotoCard = { forceCert ->
                openPhotoCardForChild(selectedProfileProgress, forceCertificate = forceCert)
            },
            onAddMemberDawah = {
                prefilledInviterChildId = selectedProfileProgress.child.id
                showAddDawahDialog = true
            },
            onInvitePhotoCard = { contact ->
                openInviteCardForPerson(
                    personName = contact.personName,
                    guardianName = selectedProfileProgress.child.childName,
                    inviteCount = contact.outreachCount
                )
            },
            onFollowUpDone = { contact ->
                onMarkFollowUpDone(contact.id, DawahRijalulFajrService.shiftDateKey(todayDateKey, 3))
            },
            onAdvanceStage = { contact ->
                onAdvanceDawahStage(contact.id)
            },
            onShowToast = onShowToast
        )
    } else {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("dawah_hub_screen")
    ) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        val headerUserName = portalMyMember?.displayName?.ifBlank { MosqueCloudRepository.getSavedDisplayName(context) }
            ?: MosqueCloudRepository.getSavedDisplayName(context)
        val headerLoginId = portalMyMember?.effectiveLoginId()?.ifBlank { MosqueCloudRepository.getSavedLoginId(context) }
            ?: MosqueCloudRepository.getSavedLoginId(context)
        val headerSubtitle = if (isUnifiedCloudMode) {
            listOf(headerUserName, headerLoginId).filter { it.isNotBlank() }.joinToString(" · ")
                .ifBlank { connectedLiveMosqueCode }
        } else {
            "মসজিদ লগইন করুন"
        }

        // Single Unified Header: Mosque Name + Logged-in User Name & ID + Notice Bell + Settings (NO green dot / NO separate Portal button)
        TopAppBar(
            windowInsets = WindowInsets(0, 0, 0, 0),
            title = {
                Column(
                    modifier = Modifier.clickable {
                        if (!isUnifiedCloudMode) {
                            liveCommunityInitialPage = 5
                            showLiveCommunityScreen = true
                        }
                    }
                ) {
                    Text(
                        text = unifiedMosqueTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = headerSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("dawah_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                }
            },
            actions = {
                IconButton(
                    onClick = {
                        liveCommunityInitialPage = 2
                        showLiveCommunityScreen = true
                    },
                    modifier = Modifier.testTag("rijalul_top_notice_btn")
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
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
                    onClick = {
                        liveCommunityInitialPage = 5
                        showLiveCommunityScreen = true
                    },
                    modifier = Modifier
                        .semantics { contentDescription = "সেটিংস" }
                        .testTag("rijalul_portal_status_dot")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "সেটিংস ও প্রোফাইল",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        // Single-Hub 3 Floating Pills: হাজিরা · দাওয়াহ · র‍্যাঙ্কিং
        val tabTitles = listOf("হাজিরা", "দাওয়াহ", "র‍্যাঙ্কিং")
        val safeSelectedSubTab = selectedSubTab.coerceIn(0, tabTitles.lastIndex)
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabTitles.forEachIndexed { idx, title ->
                    val selected = safeSelectedSubTab == idx
                    Surface(
                        onClick = { selectedSubTab = idx },
                        shape = RoundedCornerShape(99.dp),
                        color = if (selected) DeepEmerald else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dawah_tab_$idx")
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (selectedSubTab == 0 && markAllUndoSnapshot != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SupportAmber.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, SupportAmber.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("rijalul_undo_mark_all_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "সবাইকে হাজির করা হয়েছে",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = {
                            val snap = markAllUndoSnapshot.orEmpty()
                            snap.forEach { (childId, prevStatus) ->
                                onSetAttendance(childId, effectiveCampaignId, todayDateKey, prevStatus)
                            }
                            markAllUndoSnapshot = null
                            onShowToast("পূর্বের হাজিরা ফিরিয়ে আনা হয়েছে")
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("rijalul_undo_mark_all_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = DeepEmerald)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "পূর্বের অবস্থায় ফিরুন",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepEmerald
                        )
                    }
                }
            }
        }

        // Spacious Main Content List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .testTag("dawah_hub_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isDawahHubEmpty = !isUnifiedCloudMode && scopedChildren.isEmpty() && contacts.isEmpty()
            if (hasSampleData || isDawahHubEmpty) {
                item(key = "dawah_sample_data_banner") {
                    SampleDataFeatureBanner(
                        feature = SampleDataFeature.RIJALUL_FAJR_DAWAH,
                        hasSampleData = hasSampleData,
                        isFeatureEmpty = isDawahHubEmpty,
                        sampleRecordCount = sampleRecordCount,
                        onLoadSampleData = {
                            if (onLoadAllSampleData != null) {
                                onLoadAllSampleData()
                            } else {
                                onLoadSampleTemplate(effectiveCampaignId)
                            }
                        },
                        onClearSampleData = onClearSampleData
                    )
                }
            }
            // =================================================================
            // TAB 0: SINGLE UNIFIED ATTENDANCE DASHBOARD & MEMBER ROSTER
            // =================================================================
            if (selectedSubTab == 0) {
                val cloudPresentCount = if (isUnifiedCloudMode) liveMembers.count { isCloudMemberPresent(it) } else 0
                val cloudPendingMembers = if (isUnifiedCloudMode) liveMembers.filter { isCloudMemberPending(it) } else emptyList()
                val cloudAbsentCount = if (isUnifiedCloudMode) (liveMembers.size - cloudPresentCount).coerceAtLeast(0) else 0

                item(key = "attendance_dashboard_hero") {
                    val totalMembersCount = if (isUnifiedCloudMode) liveMembers.size else isolatedChildren.size
                    val presentHeroCount = if (isUnifiedCloudMode) cloudPresentCount else fajrPresentToday
                    val turnoutPct = if (totalMembersCount > 0) (presentHeroCount * 100) / totalMembersCount else 0
                    val absentHeroCount = (totalMembersCount - presentHeroCount).coerceAtLeast(0)

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF062C22), DeepEmerald, PrimaryGreen)
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = unifiedMosqueTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val waqtSummaryLabel = when {
                                            configuredWaqts.size >= 5 -> "৫ ওয়াক্ত"
                                            configuredWaqts.size == 1 -> allWaqtOptions.firstOrNull { it.first == configuredWaqts.first() }?.second ?: "ফজর"
                                            else -> "${BengaliFormat.number(configuredWaqts.size)} ওয়াক্ত"
                                        }
                                        if (!isUnifiedCloudMode || isPortalManager) {
                                            Surface(
                                                onClick = { showQuickChallengePopup = true },
                                                shape = RoundedCornerShape(99.dp),
                                                color = Color.White.copy(alpha = 0.14f),
                                                border = BorderStroke(0.7.dp, SoftGold.copy(alpha = 0.65f)),
                                                modifier = Modifier.testTag("rijalul_quick_challenge_btn")
                                            ) {
                                                Text(
                                                    text = "${BengaliFormat.number(configuredTargetDays)} দিন · $waqtSummaryLabel",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SoftGold,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        if (connectedLiveMosqueCode.isNotBlank()) {
                                            Surface(
                                                onClick = { showMosqueJamaatDialog = true },
                                                shape = RoundedCornerShape(99.dp),
                                                color = Color.White.copy(alpha = 0.14f),
                                                border = BorderStroke(0.7.dp, SoftGold.copy(alpha = 0.6f)),
                                                modifier = Modifier.testTag("rijalul_jamaat_silent_btn")
                                            ) {
                                                Text(
                                                    text = "জামাত / সাইলেন্ট",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SoftGold,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (connectedLiveMosqueCode.isNotBlank()) {
                                        Text(
                                            text = if (isInternetConnected) "সিঙ্ক ✓" else "অফলাইন",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = SoftGold,
                                            modifier = Modifier
                                                .clickable { showLiveCommunityScreen = true }
                                                .testTag("rijalul_open_live_community_btn")
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Groups,
                                            contentDescription = "মসজিদ কমিউনিটি",
                                            tint = SoftGold,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { showLiveCommunityScreen = true }
                                                .testTag("rijalul_open_live_community_btn")
                                        )
                                    }
                                }
                            }

                            // Compact 3-Stat Strip: উপস্থিত · বাকি · মোট
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = BengaliFormat.number(presentHeroCount),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = SoftGold
                                    )
                                    Text(
                                        text = "উপস্থিত",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = BengaliFormat.number(absentHeroCount),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "বাকি",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = BengaliFormat.number(totalMembersCount),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "মোট",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                            }

                            // Sleek turnout progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.5.dp)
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

                            // Crisp Action Strip (Strictly Manager-Only for Add & Mark-All when connected to Mosque)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!isUnifiedCloudMode || isPortalManager) {
                                    Surface(
                                        onClick = { showAddChildDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White,
                                        modifier = Modifier
                                            .weight(1.1f)
                                            .testTag("rijalul_add_child_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "নতুন মুসল্লি",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = DeepEmerald,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    onClick = { openGroupPhotoCard() },
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .testTag("rijalul_open_card_studio_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "গ্রুপ ফটো",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                if (!isUnifiedCloudMode || isPortalManager) {
                                    if (totalMembersCount > 0) {
                                        Surface(
                                            onClick = { showMarkAllConfirmDialog = true },
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White.copy(alpha = 0.16f),
                                            modifier = Modifier
                                                .weight(0.95f)
                                                .testTag("rijalul_mark_all_present_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "সবাই হাজির",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = SoftGold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    } else if (!isUnifiedCloudMode) {
                                        Surface(
                                            onClick = { onLoadSampleTemplate(effectiveCampaignId) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White.copy(alpha = 0.16f),
                                            modifier = Modifier
                                                .weight(0.95f)
                                                .testTag("rijalul_load_sample_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "নমুনা ডেটা",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = SoftGold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Multi-Waqt Quick Switcher Strip (shown automatically when 2+ prayers are active in challenge)
                if (configuredWaqts.size > 1) {
                    item(key = "rijalul_waqt_switcher_strip") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            allWaqtOptions.filter { it.first in configuredWaqts }.forEach { (wKey, wLabel) ->
                                val selected = activeWaqtKey == wKey
                                Surface(
                                    onClick = { selectedAttendanceWaqt = wKey },
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (selected) DeepEmerald else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.7.dp, if (selected) DeepEmerald else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                                    modifier = Modifier.testTag("rijalul_waqt_chip_$wKey")
                                ) {
                                    Text(
                                        text = wLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (isUnifiedCloudMode) {
                    // 1. Optional 1-Tap Local Data Sync Banner (preserves 100% of local Room data into THIS mosque)
                    val existingCloudNamesLower = liveMembers.map { it.displayName.trim().lowercase() }.toSet()
                    val unsyncedLocalChildren = if (isPortalManager) {
                        scopedChildren.filter { it.childName.trim().isNotBlank() && it.childName.trim().lowercase() !in existingCloudNamesLower }
                    } else emptyList()
                    if (isPortalManager && unsyncedLocalChildren.isNotEmpty() && liveMosque != null) {
                        item(key = "unified_local_sync_banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SoftGold.copy(alpha = 0.16f),
                                border = BorderStroke(0.9.dp, SoftGold.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("rijalul_sync_local_to_mosque_banner")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Cloud, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "লোকাল খাতার ${BengaliFormat.number(unsyncedLocalChildren.size)} জন মুসল্লি এই মসজিদে সিঙ্ক করুন",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DeepEmerald,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        enabled = !isSyncingLocalToMosque,
                                        onClick = {
                                            val mq = liveMosque ?: return@Button
                                            isSyncingLocalToMosque = true
                                            unifiedScope.launch {
                                                var synced = 0
                                                unsyncedLocalChildren.forEach { child ->
                                                    val childHistory = attendances.filter {
                                                        it.childId == child.id && MosqueCloudRepository.isBaseDailyDateKey(it.dateKey)
                                                    }
                                                    val presentToday = childHistory.any {
                                                        it.dateKey == todayDateKey && it.status == DawahRijalulFajrService.ATTENDANCE_PRESENT
                                                    }
                                                    val histDays = child.priorCompletedDays + childHistory
                                                        .distinctBy { it.dateKey }
                                                        .count { it.status == DawahRijalulFajrService.ATTENDANCE_PRESENT }
                                                    val priorBeforeToday = if (presentToday) (histDays - 1).coerceAtLeast(0) else histDays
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
                                                        priorCompletedDays = priorBeforeToday
                                                    )
                                                    res.onSuccess { createdMember ->
                                                        if (childHistory.isNotEmpty()) {
                                                            MosqueCloudRepository.uploadHistoricalCheckinsBatch(
                                                                context = context,
                                                                mosqueCode = mq.joinCode,
                                                                memberUid = createdMember.uid,
                                                                records = childHistory
                                                            )
                                                        }
                                                        synced++
                                                    }
                                                }
                                                isSyncingLocalToMosque = false
                                                onShowToast("${BengaliFormat.number(synced)} জন মুসল্লি মসজিদে সিঙ্ক হয়েছে ✓")
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("rijalul_sync_local_to_mosque_btn")
                                    ) {
                                        Text(if (isSyncingLocalToMosque) "..." else "সিঙ্ক", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // 2. Role-Gated Control: Pending Approvals for Imam/Representative OR Self-Check-in for Regular Musalli
                    if (isPortalManager && cloudPendingMembers.isNotEmpty()) {
                        item(key = "unified_pending_approvals_header") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SupportAmber.copy(alpha = 0.14f),
                                border = BorderStroke(0.9.dp, SupportAmber.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "অনুমোদনের অপেক্ষায় (${BengaliFormat.number(cloudPendingMembers.size)} জন)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepEmerald
                                    )
                                    cloudPendingMembers.forEach { pm ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = pm.displayName,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Button(
                                                onClick = {
                                                    unifiedScope.launch {
                                                        val overrideKey = "${effectiveAttendanceDateKey}_${pm.uid}"
                                                        val prevOverride = cloudOfflineOverrides[overrideKey]
                                                        cloudOfflineOverrides[overrideKey] = CloudMosqueMember.STATUS_PRESENT
                                                        MosqueCloudRepository.recordCheckIn(
                                                            context = context,
                                                            mosqueCode = connectedLiveMosqueCode,
                                                            member = pm,
                                                            newStatus = CloudMosqueMember.STATUS_PRESENT,
                                                            dateKey = effectiveAttendanceDateKey,
                                                            allMembersSnapshot = liveMembers,
                                                            isStaffActor = true
                                                        ).onSuccess {
                                                            onShowToast("${pm.displayName}-এর হাজিরা অনুমোদিত ✓")
                                                        }.onFailure { err ->
                                                            if (prevOverride != null) cloudOfflineOverrides[overrideKey] = prevOverride else cloudOfflineOverrides.remove(overrideKey)
                                                            onShowToast(err.message ?: "অনুমোদন সম্পন্ন হয়নি")
                                                        }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)
                                            ) {
                                                Text("অনুমোদন", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    unifiedScope.launch {
                                                        val overrideKey = "${effectiveAttendanceDateKey}_${pm.uid}"
                                                        val prevOverride = cloudOfflineOverrides[overrideKey]
                                                        cloudOfflineOverrides[overrideKey] = CloudMosqueMember.STATUS_ABSENT
                                                        MosqueCloudRepository.recordCheckIn(
                                                            context = context,
                                                            mosqueCode = connectedLiveMosqueCode,
                                                            member = pm,
                                                            newStatus = CloudMosqueMember.STATUS_ABSENT,
                                                            dateKey = effectiveAttendanceDateKey,
                                                            allMembersSnapshot = liveMembers,
                                                            isStaffActor = true
                                                        ).onSuccess {
                                                            onShowToast("${pm.displayName}-এর অনুরোধ বাতিল")
                                                        }.onFailure { err ->
                                                            if (prevOverride != null) cloudOfflineOverrides[overrideKey] = prevOverride else cloudOfflineOverrides.remove(overrideKey)
                                                            onShowToast(err.message ?: "বাতিল করা যায়নি")
                                                        }
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text("বাতিল", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (!isPortalManager && portalMyMember != null) {
                        val myPresent = isCloudMemberPresent(portalMyMember)
                        val myPending = isCloudMemberPending(portalMyMember)
                        item(key = "unified_musalli_self_checkin") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (myPresent) PrimaryGreen.copy(alpha = 0.12f) else if (myPending) SoftGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, if (myPresent) PrimaryGreen.copy(alpha = 0.45f) else SoftGold.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (myPresent) Icons.Default.Check else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = DeepEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when {
                                                myPresent -> "আপনার আজকের হাজিরা নিশ্চিত ✓"
                                                myPending -> "হাজিরা ইমাম/প্রতিনিধির অনুমোদনের অপেক্ষায়"
                                                else -> "আপনার আজকের হাজিরা জমা দিন"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepEmerald
                                        )
                                        Text(
                                            text = "অন্যদের হাজিরা শুধু ইমাম/প্রতিনিধি নিয়ন্ত্রণ করবেন",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!myPresent && !myPending) {
                                        Button(
                                            onClick = {
                                                unifiedScope.launch {
                                                    val overrideKey = "${effectiveAttendanceDateKey}_${portalMyMember.uid}"
                                                    val prevOverride = cloudOfflineOverrides[overrideKey]
                                                    cloudOfflineOverrides[overrideKey] = CloudMosqueMember.STATUS_PENDING
                                                    MosqueCloudRepository.recordCheckIn(
                                                        context = context,
                                                        mosqueCode = connectedLiveMosqueCode,
                                                        member = portalMyMember,
                                                        newStatus = CloudMosqueMember.STATUS_PRESENT,
                                                        dateKey = effectiveAttendanceDateKey,
                                                        allMembersSnapshot = liveMembers,
                                                        isStaffActor = false
                                                    ).onSuccess {
                                                        onShowToast("হাজিরা জমা হয়েছে · অনুমোদনের অপেক্ষায়")
                                                    }.onFailure { err ->
                                                        if (prevOverride != null) cloudOfflineOverrides[overrideKey] = prevOverride else cloudOfflineOverrides.remove(overrideKey)
                                                        onShowToast(err.message ?: "হাজিরা জমা হয়নি")
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                                            modifier = Modifier.testTag("rijalul_self_checkin_btn")
                                        ) {
                                            Text("হাজিরা দিন", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Filter Row & Search for Unified Mosque Members
                    if (liveMembers.isNotEmpty()) {
                        item(key = "unified_cloud_filter_row") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Triple("ALL", "সকল (${BengaliFormat.number(liveMembers.size)})", "rijalul_filter_ALL"),
                                    Triple("PRESENT", "উপস্থিত (${BengaliFormat.number(cloudPresentCount)})", "rijalul_filter_PRESENT"),
                                    Triple("ABSENT", "অনুপস্থিত (${BengaliFormat.number(cloudAbsentCount)})", "rijalul_filter_ABSENT")
                                ).forEach { (key, label, tag) ->
                                    val selected = attendanceStatusFilter == key
                                    FilterChip(
                                        selected = selected,
                                        onClick = { attendanceStatusFilter = key },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepEmerald,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag(tag)
                                    )
                                }
                            }
                        }
                    }

                    if (liveMembers.size >= 4) {
                        item(key = "unified_cloud_search") {
                            OutlinedTextField(
                                value = memberSearchQuery,
                                onValueChange = { memberSearchQuery = it },
                                placeholder = { Text("মুসল্লি খুঁজুন...", style = MaterialTheme.typography.bodySmall) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                trailingIcon = {
                                    if (memberSearchQuery.isNotBlank()) {
                                        IconButton(onClick = { memberSearchQuery = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    val filteredCloudMembers = liveMembers.filter { m ->
                        val isPres = isCloudMemberPresent(m)
                        val matchStatus = when (attendanceStatusFilter) {
                            "PRESENT" -> isPres
                            "ABSENT" -> !isPres
                            else -> true
                        }
                        val q = memberSearchQuery.trim().lowercase()
                        val matchQuery = q.isBlank() ||
                            m.displayName.lowercase().contains(q) ||
                            m.halka.lowercase().contains(q) ||
                            m.effectiveLoginId().lowercase().contains(q)
                        matchStatus && matchQuery
                    }

                    if (filteredCloudMembers.isEmpty()) {
                        item(key = "unified_cloud_empty") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (liveMembers.isEmpty()) "এই মসজিদে এখনো কেউ যুক্ত হয়নি" else "কোনো মুসল্লি পাওয়া যায়নি",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isPortalManager) {
                                        Button(
                                            onClick = { showAddChildDialog = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                        ) {
                                            Text("নতুন মুসল্লি যুক্ত করুন", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val sequentialSerialByUid = liveMembers
                            .sortedWith(compareBy<CloudMosqueMember> { it.serialNumber }.thenBy { it.joinedAt })
                            .mapIndexed { idx, m -> m.uid to (idx + 1) }
                            .toMap()
                        val orderedFilteredCloud = filteredCloudMembers.sortedBy { sequentialSerialByUid[it.uid] ?: Int.MAX_VALUE }
                        items(orderedFilteredCloud, key = { "cloud_${it.uid}" }) { member ->
                            val displaySerial = sequentialSerialByUid[member.uid] ?: 1
                            val isPres = isCloudMemberPresent(member)
                            val isPend = isCloudMemberPending(member)
                            val isMe = member.uid == portalMyMember?.uid ||
                                (portalMyUid.isNotBlank() && member.uid == portalMyUid)
                            val roleLabel = when (member.role) {
                                CloudMosqueMember.ROLE_IMAM -> "ইমাম"
                                CloudMosqueMember.ROLE_DEPUTY -> "প্রতিনিধি"
                                else -> member.effectiveTitleBn().ifBlank { "মুসল্লি" }
                            }
                            val memberPhotoBmp = remember(member.uid, cloudPhotoRefreshTick) {
                                val sUid = member.uid.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "member" }
                                val f = File(File(context.filesDir, "member_photos"), "$sUid.jpg")
                                if (f.exists()) runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull() else null
                            }
                            val waqtDoneCount = configuredWaqts.count { wKey ->
                                val dKey = if (wKey == "fajr") todayDateKey else "${todayDateKey}_$wKey"
                                val ov = cloudOfflineOverrides["${dKey}_${member.uid}"]
                                ov == CloudMosqueMember.STATUS_PRESENT ||
                                    (ov == null && member.isPresentOn(dKey)) ||
                                    attendances.any { it.childId == member.uid && it.dateKey == dKey && it.status == DawahRijalulFajrService.ATTENDANCE_PRESENT }
                            }
                            Surface(
                                onClick = { selectedCloudMemberUid = member.uid },
                                shape = RoundedCornerShape(13.dp),
                                color = when {
                                    isMe -> SoftGold.copy(alpha = 0.16f)
                                    isPres -> PrimaryGreen.copy(alpha = 0.08f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isMe) 1.4.dp else if (isPres) 1.dp else 0.7.dp,
                                    color = when {
                                        isMe -> SoftGold
                                        isPres -> PrimaryGreen.copy(alpha = 0.45f)
                                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("unified_member_card_${member.uid}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isMe) SoftGold else if (isPres) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant),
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
                                                text = BengaliFormat.number(displaySerial),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isMe) Color(0xFF04221B) else if (isPres) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = member.displayName,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (isMe) {
                                                Surface(
                                                    shape = RoundedCornerShape(99.dp),
                                                    color = DeepEmerald
                                                ) {
                                                    Text(
                                                        text = "আমি",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = SoftGold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(99.dp),
                                                color = if (member.role != CloudMosqueMember.ROLE_MUSALLI) SoftGold.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                            ) {
                                                Text(
                                                    text = roleLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = DeepEmerald,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            // Visual Prayer Waqt Status Dots (1 dot for Fajr, up to 5 dots for 5-Waqt)
                                            configuredWaqts.forEach { wKey ->
                                                val dKey = if (wKey == "fajr") todayDateKey else "${todayDateKey}_$wKey"
                                                val ov = cloudOfflineOverrides["${dKey}_${member.uid}"]
                                                val done = ov == CloudMosqueMember.STATUS_PRESENT ||
                                                    (ov == null && member.isPresentOn(dKey)) ||
                                                    attendances.any { it.childId == member.uid && it.dateKey == dKey && it.status == DawahRijalulFajrService.ATTENDANCE_PRESENT }
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(if (done) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant)
                                                )
                                            }
                                            Text(
                                                text = "${BengaliFormat.number(member.totalPresentDays)} দিন",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (isPortalManager) {
                                        Surface(
                                            onClick = {
                                                if (configuredWaqts.size > 1) {
                                                    multiWaqtPopupMember = member
                                                } else {
                                                    val nextStatus = if (isPres) CloudMosqueMember.STATUS_ABSENT else CloudMosqueMember.STATUS_PRESENT
                                                    cloudOfflineOverrides["${effectiveAttendanceDateKey}_${member.uid}"] = nextStatus
                                                    unifiedScope.launch {
                                                        MosqueCloudRepository.recordCheckIn(
                                                            context = context,
                                                            mosqueCode = connectedLiveMosqueCode,
                                                            member = member,
                                                            newStatus = nextStatus,
                                                            dateKey = effectiveAttendanceDateKey,
                                                            allMembersSnapshot = liveMembers,
                                                            isStaffActor = true
                                                        ).onFailure { err ->
                                                            cloudOfflineOverrides.remove("${effectiveAttendanceDateKey}_${member.uid}")
                                                            onShowToast(err.message ?: "হাজিরা আপডেট করা যায়নি")
                                                        }
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (if (configuredWaqts.size > 1) waqtDoneCount > 0 else isPres) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.testTag("unified_toggle_attendance_${member.uid}")
                                        ) {
                                            Text(
                                                text = if (configuredWaqts.size > 1) {
                                                    "${BengaliFormat.number(waqtDoneCount)}/${BengaliFormat.number(configuredWaqts.size)}"
                                                } else {
                                                    if (isPres) "হাজির ✓" else if (isPend) "অপেক্ষায়" else "হাজির"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (if (configuredWaqts.size > 1) waqtDoneCount > 0 else isPres) Color.White else DeepEmerald,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = if (isPres) "হাজির ✓" else if (isPend) "অপেক্ষায়" else "বাকি",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPres) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                if (childProgressList.isNotEmpty()) {
                    item(key = "attendance_status_filter_row") {
                        val absentTodayCount = (isolatedChildren.size - fajrPresentToday).coerceAtLeast(0)
                        val callableTodayCount = isolatedChildren.count { it.guardianPhone.isNotBlank() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("ALL", "সকল (${BengaliFormat.number(isolatedChildren.size)})", "rijalul_filter_ALL"),
                                Triple("PRESENT", "উপস্থিত (${BengaliFormat.number(fajrPresentToday)})", "rijalul_filter_PRESENT"),
                                Triple("ABSENT", "অনুপস্থিত (${BengaliFormat.number(absentTodayCount)})", "rijalul_filter_ABSENT"),
                                Triple("CALLABLE", "📞 কল (${BengaliFormat.number(callableTodayCount)})", "rijalul_filter_CALLABLE")
                            ).forEach { (key, label, tag) ->
                                val selected = attendanceStatusFilter == key
                                FilterChip(
                                    selected = selected,
                                    onClick = { attendanceStatusFilter = key },
                                    label = {
                                        Text(
                                            text = label,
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
                                    modifier = Modifier.testTag(tag)
                                )
                            }
                        }
                    }
                }

                if (childProgressList.size >= 4) {
                    item {
                        OutlinedTextField(
                            value = memberSearchQuery,
                            onValueChange = { memberSearchQuery = it },
                            placeholder = { Text("খুঁজুন...", style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (memberSearchQuery.isNotBlank()) {
                                    IconButton(onClick = { memberSearchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (childProgressList.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("🕌", fontSize = 30.sp)
                                Text(
                                    text = "এখনো কেউ যুক্ত হয়নি",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = { showAddChildDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                    modifier = Modifier.testTag("rijalul_empty_add_btn")
                                ) {
                                    Text("যুক্ত করুন", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                } else {
                    items(filteredChildProgress, key = { it.child.id }) { progress ->
                        val invitedByMember = contactsByInviter[progress.child.id]?.size ?: 0
                        val serialNo = serialByChildId[progress.child.id] ?: 1
                        val todayMemberDawah = todayMemberQuickDawahById[progress.child.id]
                        RijalulFajrChildCard(
                            progress = progress,
                            serialNumber = serialNo,
                            invitedCount = invitedByMember,
                            todayMemberDawah = todayMemberDawah,
                            onOpenProfile = { selectedProfileChildId = progress.child.id },
                            onOpenMemberDawah = { dawahTrackerMemberId = progress.child.id },
                            onCallMember = {
                                val phoneNum = progress.child.guardianPhone.trim()
                                if (phoneNum.isNotBlank()) {
                                    dialOrCopyPhone(phoneNum)
                                } else {
                                    onShowToast("আগে মোবাইল নম্বর যুক্ত করুন")
                                    editingChildId = progress.child.id
                                }
                            },
                            onEdit = { editingChildId = progress.child.id },
                            onOpenPhotoCard = { openPhotoCardForChild(progress, forceCertificate = progress.hasCompletedGoal) },
                            onMarkPresent = {
                                val next = if (progress.todayStatus == DawahRijalulFajrService.ATTENDANCE_PRESENT) null
                                else DawahRijalulFajrService.ATTENDANCE_PRESENT
                                setAttendanceUnified(progress.child, effectiveAttendanceDateKey, next)
                            },
                            onMarkExcused = {
                                val next = if (progress.todayStatus == DawahRijalulFajrService.ATTENDANCE_EXCUSED) null
                                else DawahRijalulFajrService.ATTENDANCE_EXCUSED
                                setAttendanceUnified(progress.child, effectiveAttendanceDateKey, next)
                            },
                            onPingGuardian = {
                                val msg = DawahRijalulFajrService.buildGuardianAbsenceMessage(
                                    childName = progress.child.childName,
                                    guardianNameAndArea = progress.child.guardianNameAndArea,
                                    mosqueName = defaultMosqueName
                                )
                                copyAndNotify(msg, "বার্তা কপি হয়েছে")
                            },
                            onDelete = { onDeleteChild(progress.child.id) }
                        )
                    }
                }
                }

                item {
                    TurnoutHistoryChartCard(history = turnoutHistory)
                }
            }

            // =================================================================
            // TAB 1: CLEAN MINIMALIST DAWAH DASHBOARD & FOLLOW-UP (NO CALCULATOR)
            // =================================================================
            if (selectedSubTab == 1) {
                item(key = "dawah_minimal_hero_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rijalul_minimal_dawah_summary")
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF062C22), DeepEmerald, PrimaryGreen)
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "দাওয়াহ",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Surface(
                                    onClick = {
                                        prefilledInviterChildId = ""
                                        showAddDawahDialog = true
                                    },
                                    shape = RoundedCornerShape(99.dp),
                                    color = SoftGold,
                                    modifier = Modifier.testTag("dawah_add_contact_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF062C22), modifier = Modifier.size(15.dp))
                                        Text("নতুন দাওয়াত", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF062C22), maxLines = 1)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = BengaliFormat.number(dawahSummary.totalOutreachCount),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = SoftGold
                                    )
                                    Text("মোট দাওয়াত", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = BengaliFormat.number(contacts.size),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text("আমন্ত্রিত", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = BengaliFormat.number(todayQuickDawahLog.totalAttendedCount),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = SoftGold
                                    )
                                    Text("আজ এনেছে", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                }
                            }
                        }
                    }
                }

                // Sleek Pill Stage Filter Row
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val allSelected = selectedStageFilter == "ALL"
                        Surface(
                            onClick = { selectedStageFilter = "ALL" },
                            shape = RoundedCornerShape(99.dp),
                            color = if (allSelected) DeepEmerald else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.7.dp, if (allSelected) DeepEmerald else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "সব (${BengaliFormat.number(contacts.size)})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        dawahSummary.stageStats.forEach { stat ->
                            val selected = selectedStageFilter == stat.stageId
                            Surface(
                                onClick = { selectedStageFilter = stat.stageId },
                                shape = RoundedCornerShape(99.dp),
                                color = if (selected) DeepEmerald else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.7.dp, if (selected) DeepEmerald else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "${stat.labelBn} (${BengaliFormat.number(stat.count)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                if (filteredContacts.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryGreen.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Groups, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(22.dp))
                                }
                                Text(
                                    text = "এখনো কোনো দাওয়াত তালিকা নেই",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    items(filteredContacts, key = { it.id }) { contact ->
                        DawahContactCard(
                            contact = contact,
                            inviterName = inviterNameById[contact.inviterChildId] ?: "",
                            todayDateKey = todayDateKey,
                            onEdit = { editingContactId = contact.id },
                            onInvitePhotoCard = {
                                openInviteCardForPerson(
                                    personName = contact.personName,
                                    guardianName = contact.guardianName,
                                    inviteCount = contact.outreachCount
                                )
                            },
                            onDialPhone = { dialOrCopyPhone(contact.phoneNumber) },
                            onAdvanceStage = { onAdvanceDawahStage(contact.id) },
                            onFollowUpDone = {
                                val nextDate = DawahRijalulFajrService.shiftDateKey(todayDateKey, 3)
                                onMarkFollowUpDone(contact.id, nextDate)
                            },
                            onDelete = { onDeleteDawahContact(contact.id) }
                        )
                    }
                }
            }

            // =================================================================
            // TAB 2: LEADERBOARD, MOSQUE COMMUNITY HUB, CERTIFICATES & CAMPAIGNS
            // =================================================================
            if (selectedSubTab == 2) {
                item(key = "dual_ranking_mode_pills") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0 to "আমার মসজিদ", 1 to "সারা বাংলাদেশ").forEach { (mode, lbl) ->
                            val sel = rankingSubMode == mode
                            Surface(
                                onClick = { rankingSubMode = mode },
                                shape = RoundedCornerShape(99.dp),
                                color = if (sel) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sel) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                if (rankingSubMode == 1) {
                    if (mosqueLeaderboard.isEmpty()) {
                        item(key = "mosque_lb_empty") {
                            Text(
                                text = if (isInternetConnected) "মসজিদ র‍্যাঙ্কিং লোড হচ্ছে..." else "ইন্টারনেট সংযোগ চালু করুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            )
                        }
                    } else {
                        items(mosqueLeaderboard.size, key = { idx -> "rank_mosque_${mosqueLeaderboard[idx].joinCode}" }) { idx ->
                            val mq = mosqueLeaderboard[idx]
                            val isMyMosque = mq.joinCode.equals(connectedLiveMosqueCode, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = if (isMyMosque) SoftGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isMyMosque) 1.4.dp else 0.7.dp,
                                    color = if (isMyMosque) SoftGold else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (idx < 3 || isMyMosque) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "#${BengaliFormat.number(idx + 1)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (idx < 3 || isMyMosque) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    val shownCount = if (isMyMosque && liveMembers.isNotEmpty()) liveMembers.size else mq.memberCount
                                    val livePresentNow = when {
                                        isMyMosque && liveMembers.isNotEmpty() -> liveMembers.count { isCloudMemberPresent(it) }
                                        mq.todayDateKey == todayDateKey -> mq.presentTodayCount
                                        else -> 0
                                    }
                                    val liveConsistencyNow = if (isMyMosque && shownCount > 0) {
                                        ((livePresentNow * 100) / shownCount).coerceIn(0, 100)
                                    } else if (mq.todayDateKey == todayDateKey) {
                                        mq.consistencyPct
                                    } else {
                                        0
                                    }
                                    val liveTurnoutPct = if (shownCount > 0) ((livePresentNow * 100) / shownCount).coerceIn(0, 100) else 0
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = mq.name,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (isMyMosque) {
                                                Surface(shape = RoundedCornerShape(99.dp), color = DeepEmerald) {
                                                    Text(
                                                        text = "আমাদের",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = SoftGold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = mq.district.ifBlank { "বাংলাদেশ" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${BengaliFormat.number(livePresentNow)} জন",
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
                    }
                } else if (isUnifiedCloudMode && liveMembers.isNotEmpty()) {
                    val rankedCloud = liveMembers.sortedWith(
                        compareByDescending<CloudMosqueMember> { it.streakDays }
                            .thenByDescending { it.totalPresentDays }
                            .thenBy { it.serialNumber }
                    )
                    items(rankedCloud.size, key = { idx -> "rank_cloud_${rankedCloud[idx].uid}" }) { idx ->
                        val m = rankedCloud[idx]
                        val isMe = m.uid == portalMyMember?.uid || (portalMyUid.isNotBlank() && m.uid == portalMyUid)
                        Surface(
                            onClick = { selectedCloudMemberUid = m.uid },
                            shape = RoundedCornerShape(13.dp),
                            color = if (isMe) SoftGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isMe) 1.4.dp else 0.7.dp,
                                color = if (isMe) SoftGold else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (idx < 3 || isMe) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#${BengaliFormat.number(idx + 1)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (idx < 3 || isMe) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = m.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isMe) {
                                            Surface(shape = RoundedCornerShape(99.dp), color = DeepEmerald) {
                                                Text(
                                                    text = "আমি",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SoftGold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "টানা ${BengaliFormat.number(m.streakDays)} দিন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${BengaliFormat.number(m.totalPresentDays)} দিন",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen
                                )
                            }
                        }
                    }
                } else if (childProgressList.isNotEmpty()) {
                    item(key = "regular_musalli_leaderboard") {
                        RegularMusalliLeaderboardCard(
                            rankedProgress = childProgressList,
                            onOpen40DayCard = { p ->
                                openPhotoCardForChild(p, overrideMode = RijalulCardMode.ATTENDANCE_40_CARD)
                            }
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ক্যাম্পেইন তালিকা",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = { showNewCampaignDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("dawah_add_campaign_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("নতুন", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                items(campaigns, key = { it.id }) { camp ->
                    val campChildren = remember(children, camp.id) {
                        children.filter { it.campaignId == camp.id }
                    }
                    val campWinners = remember(campChildren, attendances, todayDateKey) {
                        campChildren.count { c ->
                            DawahRijalulFajrService.computeChildProgress(c, attendances, todayDateKey).hasCompletedGoal
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (camp.id == effectiveCampaignId) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = camp.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (campWinners > 0) SoftGold.copy(alpha = 0.25f) else PrimaryGreen.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = if (campWinners > 0) "বিজয়ী ${BengaliFormat.number(campWinners)} জন 🏆" else if (camp.id == effectiveCampaignId) "চলমান" else "সংরক্ষিত",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        selectedCampaignId = camp.id
                                        showQuickChallengePopup = true
                                    },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("dawah_campaign_edit_${camp.id}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "এডিট", tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { deletingLocalCampaign = camp },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("dawah_campaign_delete_${camp.id}")
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "মুছুন", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = "${camp.mosqueOrArea} · ${BengaliFormat.number(camp.targetDays)} দিন · সদস্য ${BengaliFormat.number(campChildren.size)} জন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = { selectedCampaignId = camp.id },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (camp.id == effectiveCampaignId) "✓ সক্রিয় ক্যাম্পেইন" else "চালু করুন →",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    Surface(
                        onClick = onOpenBarakahFund,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "নাস্তা ও উপহার তহবিল",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text("খুলুন →", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // =================================================================
            item { Spacer(modifier = Modifier.height(76.dp)) }
        }
    }
    // Gmail-Style Floating Action Button for Direct Interactive Live Chat
    FloatingActionButton(
        onClick = {
            liveCommunityInitialPage = 1
            showLiveCommunityScreen = true
        },
        containerColor = DeepEmerald,
        contentColor = SoftGold,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(16.dp)
            .testTag("rijalul_chat_fab")
    ) {
        Icon(
            imageVector = Icons.Default.Forum,
            contentDescription = "লাইভ চ্যাট",
            modifier = Modifier.size(24.dp)
        )
    }
    }
    }

    // Instant Multi-Waqt Attendance Popup (shown when 2-5 prayers are configured)
    val popupTarget = multiWaqtPopupMember
    if (popupTarget != null && isPortalManager) {
        AlertDialog(
            onDismissRequest = { multiWaqtPopupMember = null },
            title = {
                Text(
                    text = "${popupTarget.displayName} · আজকের ওয়াক্ত",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    allWaqtOptions.filter { it.first in configuredWaqts }.forEach { (wKey, wLabel) ->
                        val dKey = if (wKey == "fajr") todayDateKey else "${todayDateKey}_$wKey"
                        val ov = cloudOfflineOverrides["${dKey}_${popupTarget.uid}"]
                        val isDone = ov == CloudMosqueMember.STATUS_PRESENT ||
                            (ov == null && popupTarget.isPresentOn(dKey)) ||
                            attendances.any { it.childId == popupTarget.uid && it.dateKey == dKey && it.status == DawahRijalulFajrService.ATTENDANCE_PRESENT }
                        Surface(
                            onClick = {
                                val nextSt = if (isDone) CloudMosqueMember.STATUS_ABSENT else CloudMosqueMember.STATUS_PRESENT
                                cloudOfflineOverrides["${dKey}_${popupTarget.uid}"] = nextSt
                                onSetAttendance(
                                    popupTarget.uid,
                                    effectiveCampaignId,
                                    dKey,
                                    if (isDone) null else DawahRijalulFajrService.ATTENDANCE_PRESENT
                                )
                                unifiedScope.launch {
                                    MosqueCloudRepository.recordCheckIn(
                                        context = context,
                                        mosqueCode = connectedLiveMosqueCode,
                                        member = popupTarget,
                                        newStatus = nextSt,
                                        dateKey = dKey,
                                        allMembersSnapshot = liveMembers,
                                        isStaffActor = true
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDone) PrimaryGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(0.9.dp, if (isDone) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(wLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (isDone) "উপস্থিত ✓" else "বাকি",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDone) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { multiWaqtPopupMember = null },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                ) {
                    Text("সম্পন্ন")
                }
            }
        )
    }

    // --- Dialogs ---
    if (showMosqueJamaatDialog && connectedLiveMosqueCode.isNotBlank()) {
        val currentSilentCfg = remember(showMosqueJamaatDialog) {
            com.iqra.deenlipi.services.PrayerAutoSilentService.getConfig(context)
        }
        var syncToggleLocal by remember(showMosqueJamaatDialog) { mutableStateOf(currentSilentCfg.syncWithMosque) }
        MosqueJamaatScheduleDialog(
            mosqueName = unifiedMosqueTitle,
            mosque = liveMosque,
            canEdit = isPortalManager,
            syncEnabled = syncToggleLocal,
            onToggleSync = { enable ->
                syncToggleLocal = enable
                val updated = currentSilentCfg.copy(syncWithMosque = enable)
                com.iqra.deenlipi.services.PrayerAutoSilentService.saveConfig(context, updated)
                val mq = liveMosque
                if (enable && mq != null && mq.hasSyncedJamaatSchedule()) {
                    com.iqra.deenlipi.services.PrayerAutoSilentService.applySyncedMosqueJamaatSchedule(
                        context = context,
                        fajr24 = mq.fajrJamaat24,
                        dhuhr24 = mq.dhuhrJamaat24,
                        asr24 = mq.asrJamaat24,
                        maghrib24 = mq.maghribJamaat24,
                        isha24 = mq.ishaJamaat24,
                        settings = com.iqra.deenlipi.data.AppSettingsEntity()
                    )
                }
                onShowToast(if (enable) "মসজিদ অটো-সাইলেন্ট সিঙ্ক চালু ✓" else "মসজিদ সিঙ্ক বন্ধ")
            },
            onSaveSchedule = { f, d, a, m, i, j ->
                unifiedScope.launch {
                    MosqueCloudRepository.updateMosqueJamaatSchedule(
                        context = context,
                        mosqueCode = connectedLiveMosqueCode,
                        fajr24 = f,
                        dhuhr24 = d,
                        asr24 = a,
                        maghrib24 = m,
                        isha24 = i,
                        jummah24 = j
                    ).onSuccess {
                        com.iqra.deenlipi.services.PrayerAutoSilentService.applySyncedMosqueJamaatSchedule(
                            context = context,
                            fajr24 = f,
                            dhuhr24 = d,
                            asr24 = a,
                            maghrib24 = m,
                            isha24 = i,
                            settings = com.iqra.deenlipi.data.AppSettingsEntity()
                        )
                        showMosqueJamaatDialog = false
                        onShowToast("মসজিদের ৫ ওয়াক্ত জামাতের সময় সিঙ্ক হয়েছে ✓")
                    }.onFailure { err ->
                        onShowToast(err.message ?: "সময়সূচী আপডেট করা যায়নি")
                    }
                }
            },
            onDismiss = { showMosqueJamaatDialog = false }
        )
    }

    if (showAddChildDialog || editingChild != null) {
        val targetEdit = editingChild
        AddOrEditRijalulFajrChildDialog(
            initialChild = targetEdit,
            defaultGoalDays = activeCampaign?.targetDays ?: 40,
            onDismiss = {
                showAddChildDialog = false
                editingChildId = null
            },
            onSave = { name, age, guardian, phone, buddy, goal, photo, priorDays, dawahTarget, openCardAfter ->
                if (isUnifiedCloudMode && targetEdit == null) {
                    val mq = liveMosque
                    if (mq != null && isPortalManager) {
                        unifiedScope.launch {
                            val res = MosqueCloudRepository.addOfflineMemberByStaff(
                                context = context,
                                mosque = mq,
                                displayName = name.trim(),
                                titleBn = "মুসল্লি",
                                halka = guardian.trim().take(40),
                                ageGroup = if (age in 1..25) CloudMosqueMember.AGE_YOUTH else CloudMosqueMember.AGE_ADULT,
                                phone = MosqueCloudRepository.sanitizeMobilePhoneInput(phone),
                                pin = "1234",
                                markPresentNow = false,
                                todayDateKey = effectiveAttendanceDateKey,
                                priorCompletedDays = priorDays
                            )
                            res.onSuccess { created ->
                                onShowToast("${created.displayName} যুক্ত হয়েছেন · আইডি: ${created.effectiveLoginId()} · পিন: 1234")
                            }.onFailure { err ->
                                onShowToast(err.message ?: "মুসল্লি যুক্ত করা যায়নি")
                            }
                        }
                    } else {
                        onShowToast("শুধু ইমাম বা প্রতিনিধি নতুন মুসল্লি যুক্ত করতে পারবেন")
                    }
                } else if (targetEdit != null) {
                    if (onUpdateChildWithTarget != null) {
                        onUpdateChildWithTarget.invoke(targetEdit.id, name, age, guardian, phone, buddy, goal, photo, dawahTarget)
                    } else {
                        onUpdateChild?.invoke(targetEdit.id, name, age, guardian, phone, buddy, goal, photo)
                    }
                } else if (onRegisterChildWithDetails != null) {
                    onRegisterChildWithDetails.invoke(effectiveCampaignId, name, age, guardian, phone, buddy, goal, photo, priorDays, dawahTarget)
                } else if (onRegisterChildWithPhoto != null) {
                    onRegisterChildWithPhoto.invoke(effectiveCampaignId, name, age, guardian, phone, buddy, goal, photo)
                } else {
                    onRegisterChild(effectiveCampaignId, name, age, guardian, phone, buddy, goal)
                }
                showAddChildDialog = false
                editingChildId = null
                if (openCardAfter) {
                    photoCardChildBinding = targetEdit
                    photoCardInitialInput = RijalulPhotoCardInput(
                        mode = RijalulCardMode.DAILY_HERO,
                        theme = RijalulCardTheme.EMERALD_NOOR,
                        personName = name.trim(),
                        mosqueName = defaultMosqueName,
                        currentDays = (priorDays + 1).coerceAtLeast(1),
                        goalDays = goal,
                        streakDays = (priorDays + 1).coerceAtLeast(1),
                        guardianOrTeam = guardian.trim(),
                        photoPath = photo,
                        dateLabelBn = todayDateKey,
                        campaignTitle = activeCampaign?.title ?: "রিজালুল ফজর ৪০ দিন চ্যালেঞ্জ"
                    )
                }
            }
        )
    }

    if (showAddDawahDialog || editingContact != null) {
        val targetEdit = editingContact
        AddOrEditDawahContactDialog(
            initialContact = targetEdit,
            defaultMosqueName = defaultMosqueName,
            defaultInviterChildId = prefilledInviterChildId,
            members = scopedChildren,
            todayDateKey = todayDateKey,
            onDismiss = {
                showAddDawahDialog = false
                editingContactId = null
                prefilledInviterChildId = ""
            },
            onSave = { name, guardian, phone, relation, topic, stage, targetCount, followKey, note, inviterId, mosqueInput, openCardAfter ->
                RijalulFajrPhotoCardService.saveMosqueName(context, mosqueInput)
                mosquePrefRefreshTick++
                if (targetEdit != null) {
                    onUpdateDawahContact?.invoke(targetEdit.id, name, guardian, phone, relation, topic, stage, targetCount, followKey, note)
                } else if (onSaveDawahContactWithInviter != null) {
                    onSaveDawahContactWithInviter.invoke(effectiveCampaignId, inviterId, name, guardian, phone, relation, topic, stage, targetCount, followKey, note)
                } else if (onSaveDawahContactFull != null) {
                    onSaveDawahContactFull.invoke(effectiveCampaignId, name, guardian, phone, relation, topic, stage, targetCount, followKey, note)
                } else {
                    onSaveDawahContact(effectiveCampaignId, name, relation, topic, stage, followKey, note)
                }
                showAddDawahDialog = false
                editingContactId = null
                val chosenInviterName = inviterNameById[inviterId] ?: guardian.trim()
                prefilledInviterChildId = ""
                if (openCardAfter) {
                    openInviteCardForPerson(
                        personName = name.trim(),
                        guardianName = chosenInviterName,
                        inviteCount = targetEdit?.outreachCount ?: 1
                    )
                }
            }
        )
    }

    if (showNewCampaignDialog) {
        NewDawahCampaignDialog(
            initialMosqueName = defaultMosqueName,
            hasExistingMembers = scopedChildren.isNotEmpty(),
            onDismiss = { showNewCampaignDialog = false },
            onSave = { title, type, area, targetDays, dailyTarget, reward, sponsor, carryOverMembers ->
                RijalulFajrPhotoCardService.saveMosqueName(context, area)
                mosquePrefRefreshTick++
                pendingSelectLatestCampaign = true
                val carryId = if (carryOverMembers) effectiveCampaignId else null
                if (onStartNewCampaign != null) {
                    onStartNewCampaign.invoke(title, type, area, targetDays, dailyTarget, reward, sponsor, carryId)
                } else {
                    onSaveCampaign(title, type, area, targetDays, dailyTarget, reward, sponsor)
                }
                showNewCampaignDialog = false
            }
        )
    }

    if (showMarkAllConfirmDialog) {
        val totalMembersCount = if (isUnifiedCloudMode) liveMembers.size else childProgressList.size
        val presentNowCount = if (isUnifiedCloudMode) liveMembers.count { isCloudMemberPresent(it) } else fajrPresentToday
        val remainingCount = (totalMembersCount - presentNowCount).coerceAtLeast(0)
        AlertDialog(
            onDismissRequest = { showMarkAllConfirmDialog = false },
            modifier = Modifier.testTag("rijalul_mark_all_confirm_dialog"),
            title = {
                Text(
                    text = "সবাইকে হাজির করবেন?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "মোট ${BengaliFormat.number(totalMembersCount)} জনের মধ্যে ${BengaliFormat.number(presentNowCount)} জন আগেই হাজির এবং ${BengaliFormat.number(remainingCount)} জন বাকি।",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isUnifiedCloudMode) {
                            if (isPortalManager) {
                                val toMark = liveMembers.filter { !isCloudMemberPresent(it) }
                                toMark.forEach { m ->
                                    cloudOfflineOverrides["${effectiveAttendanceDateKey}_${m.uid}"] = CloudMosqueMember.STATUS_PRESENT
                                }
                                unifiedScope.launch {
                                    toMark.forEach { m ->
                                        MosqueCloudRepository.recordCheckIn(
                                            context = context,
                                            mosqueCode = connectedLiveMosqueCode,
                                            member = m,
                                            newStatus = CloudMosqueMember.STATUS_PRESENT,
                                            dateKey = effectiveAttendanceDateKey,
                                            allMembersSnapshot = liveMembers,
                                            isStaffActor = true
                                        )
                                    }
                                    onShowToast("সকল মুসল্লি উপস্থিত হিসেবে সেভ হয়েছে ✓")
                                }
                            }
                        } else {
                            markAllUndoSnapshot = childProgressList.associate { it.child.id to it.todayStatus }
                            onMarkAllPresentToday(effectiveCampaignId, todayDateKey)
                        }
                        showMarkAllConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier.testTag("rijalul_mark_all_confirm_btn")
                ) {
                    Text("হ্যাঁ, সবাই হাজির")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showMarkAllConfirmDialog = false },
                    modifier = Modifier.testTag("rijalul_mark_all_cancel_btn")
                ) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (dawahTrackerMember != null) {
        val memberHistory = remember(dawahTrackerMember.id, effectiveCampaignId, quickDawahRefreshTick) {
            RijalulDailyDawahLogService.getMemberDawahHistory(context, effectiveCampaignId, dawahTrackerMember.id, limit = 30)
        }
        val todayEntry = todayMemberQuickDawahById[dawahTrackerMember.id]
        LocalMemberDawahTrackerDialog(
            memberName = dawahTrackerMember.childName,
            todayDateKey = todayDateKey,
            initialTodayTarget = todayEntry?.todayTarget?.takeIf { it > 0 } ?: dawahTrackerMember.dawahTargetCount.coerceAtLeast(1),
            initialInvited = todayEntry?.invitedCount ?: 0,
            initialAttended = todayEntry?.attendedCount ?: 0,
            initialNextTarget = todayEntry?.nextDayTarget?.takeIf { it > 0 } ?: dawahTrackerMember.dawahTargetCount.coerceAtLeast(1),
            history = memberHistory,
            onSave = { tgt, inv, att, nextTgt ->
                RijalulDailyDawahLogService.saveMemberDailyDawahDetail(
                    context = context,
                    campaignId = effectiveCampaignId,
                    dateKey = todayDateKey,
                    memberId = dawahTrackerMember.id,
                    memberName = dawahTrackerMember.childName,
                    todayTarget = tgt,
                    invitedCount = inv,
                    attendedCount = att,
                    nextDayTarget = nextTgt,
                    defaultCampaignTarget = activeCampaign?.dailyDawahTarget ?: 5
                )
                quickDawahRefreshTick++
                dawahTrackerMemberId = null
                onShowToast("${dawahTrackerMember.childName}-এর দাওয়াত হিসাব সেভ হয়েছে")
            },
            onDismiss = { dawahTrackerMemberId = null }
        )
    }

    // Super-Easy 2-Question Quick Challenge & Waqt Setup Popup
    if (showQuickChallengePopup) {
        var daysDraft by remember(configuredTargetDays) { mutableStateOf(configuredTargetDays.toString()) }
        var pickedWaqts by remember(configuredWaqts) { mutableStateOf(configuredWaqts.toSet()) }
        AlertDialog(
            onDismissRequest = { showQuickChallengePopup = false },
            title = {
                Text("চ্যালেঞ্জ ও ওয়াক্ত সেটআপ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("১. কত দিনের চ্যালেঞ্জ?", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(7, 14, 30, 40).forEach { preset ->
                            val sel = daysDraft.toIntOrNull() == preset
                            FilterChip(
                                selected = sel,
                                onClick = { daysDraft = preset.toString() },
                                label = { Text("${BengaliFormat.number(preset)} দিন", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Color.White)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = daysDraft,
                        onValueChange = { daysDraft = it.filter(Char::isDigit).take(3) },
                        label = { Text("দিন সংখ্যা") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("২. কোন ওয়াক্তে হাজিরা চলবে?", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val allFiveSelected = pickedWaqts.size >= 5
                        FilterChip(
                            selected = allFiveSelected,
                            onClick = {
                                pickedWaqts = if (allFiveSelected) setOf("fajr") else allWaqtOptions.map { it.first }.toSet()
                            },
                            label = { Text("সব ৫ ওয়াক্ত", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryGreen, selectedLabelColor = Color.White)
                        )
                        allWaqtOptions.forEach { (wKey, wLabel) ->
                            val sel = wKey in pickedWaqts
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    pickedWaqts = if (sel) {
                                        (pickedWaqts - wKey).ifEmpty { setOf("fajr") }
                                    } else {
                                        pickedWaqts + wKey
                                    }
                                },
                                label = { Text(wLabel, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Color.White)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val safeDays = (daysDraft.toIntOrNull() ?: 40).coerceIn(7, 365)
                        val orderedWaqts = allWaqtOptions.map { it.first }.filter { it in pickedWaqts }.ifEmpty { listOf("fajr") }
                        challengePrefs.edit()
                            .putInt("days_$effectiveCampaignId", safeDays)
                            .putString("waqts_$effectiveCampaignId", orderedWaqts.joinToString(","))
                            .apply()
                        if (selectedAttendanceWaqt !in orderedWaqts) {
                            selectedAttendanceWaqt = orderedWaqts.first()
                        }
                        challengeConfigTick++
                        showQuickChallengePopup = false
                        onShowToast("চ্যালেঞ্জ আপডেট হয়েছে ✓")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                ) {
                    Text("সেভ করুন", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuickChallengePopup = false }) { Text("বাতিল") }
            }
        )
    }

    // Confirm Delete Local Campaign Dialog
    deletingLocalCampaign?.let { campToDelete ->
        AlertDialog(
            onDismissRequest = { deletingLocalCampaign = null },
            title = { Text("ক্যাম্পেইন মুছবেন?", fontWeight = FontWeight.Bold) },
            text = { Text("“${campToDelete.title}” ক্যাম্পেইনটি মুছে ফেলতে চান?") },
            confirmButton = {
                Button(
                    onClick = {
                        deletingLocalCampaign = null
                        onDeleteCampaign(campToDelete.id)
                        onShowToast("ক্যাম্পেইন মুছে ফেলা হয়েছে ✓")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("মুছুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingLocalCampaign = null }) { Text("বাতিল") }
            }
        )
    }

    if (showLiveCommunityScreen) {
        val localPresentIdsToday = remember(attendances, todayDateKey) {
            attendances.filter {
                it.dateKey == todayDateKey && it.status == DawahRijalulFajrService.ATTENDANCE_PRESENT
            }.map { it.childId }.toSet()
        }
        MosqueCommunityLiveScreen(
            todayDateKey = todayDateKey,
            defaultMosqueName = defaultMosqueName,
            defaultUserName = defaultUserName,
            localChildrenToSync = scopedChildren,
            localPresentChildIdsToday = localPresentIdsToday,
            localMemberTotalPresentDays = childProgressList.associate { it.child.id to it.totalPresentDays },
            initialPage = liveCommunityInitialPage,
            onOpenWallPoster = { mName, mCode, mFajr ->
                MosqueCommunityService.saveProfile(
                    context,
                    MosqueCommunityProfile(
                        mosqueName = mName,
                        district = mosqueProfile.district,
                        joinCode = mCode,
                        fajrJamaatTime = mFajr,
                        role = mosqueProfile.role
                    )
                )
                mosquePrefRefreshTick++
                showLiveCommunityScreen = false
                photoCardChildBinding = null
                photoCardInitialInput = RijalulPhotoCardInput(
                    mode = RijalulCardMode.MOSQUE_WALL_POSTER,
                    theme = RijalulCardTheme.EMERALD_NOOR,
                    personName = mName,
                    mosqueName = mName,
                    currentDays = 40,
                    goalDays = activeCampaign?.targetDays ?: 40,
                    fajrTimeText = mFajr,
                    dateLabelBn = todayDateKey,
                    mosqueCode = mCode
                )
            },
            onOpenPhotoCardStudio = { openGroupPhotoCard() },
            onOpenBarakahFund = onOpenBarakahFund,
            onShowToast = onShowToast,
            onDismiss = {
                showLiveCommunityScreen = false
                mosquePrefRefreshTick++
            }
        )
    }

    photoCardInitialInput?.let { initialInput ->
        RijalulFajrPhotoCardDialog(
            initialInput = initialInput,
            onDismiss = {
                photoCardInitialInput = null
                photoCardChildBinding = null
                mosquePrefRefreshTick++
            },
            onSavePhotoPath = { newPhotoPath ->
                val bound = photoCardChildBinding
                if (bound != null && onUpdateChild != null) {
                    onUpdateChild.invoke(
                        bound.id,
                        bound.childName,
                        bound.ageYears,
                        bound.guardianNameAndArea,
                        bound.guardianPhone,
                        bound.fajrBuddyName,
                        bound.goalDays,
                        newPhotoPath
                    )
                }
            },
            onShowToast = onShowToast
        )
    }
}

@Composable
private fun MemberCircleAvatar(
    name: String,
    photoPath: String,
    sizeDp: Int = 44,
    onClick: (() -> Unit)? = null
) {
    val bmp: Bitmap? = remember(photoPath) {
        if (photoPath.isNotBlank() && File(photoPath).exists()) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                BitmapFactory.decodeFile(photoPath, opts)
            }.getOrNull()
        } else {
            null
        }
    }
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(PrimaryGreen.copy(alpha = 0.14f))
            .border(1.5.dp, SoftGold.copy(alpha = 0.65f), CircleShape)
            .let { if (onClick != null) it.clickable { onClick() } else it },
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
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun RijalulFajrChildCard(
    progress: RijalulFajrChildProgress,
    serialNumber: Int = 0,
    invitedCount: Int = 0,
    todayMemberDawah: MemberQuickDawahEntry? = null,
    onOpenProfile: () -> Unit = {},
    onOpenMemberDawah: () -> Unit = {},
    onCallMember: () -> Unit = {},
    onEdit: () -> Unit,
    onOpenPhotoCard: () -> Unit,
    onMarkPresent: () -> Unit,
    onMarkExcused: () -> Unit,
    onPingGuardian: () -> Unit,
    onDelete: () -> Unit
) {
    val isPresent = progress.todayStatus == DawahRijalulFajrService.ATTENDANCE_PRESENT
    val isExcused = progress.todayStatus == DawahRijalulFajrService.ATTENDANCE_EXCUSED
    val child = progress.child
    val displaySerial = if (serialNumber > 0) serialNumber else progress.rankPosition
    val rankBg = if (isPresent) PrimaryGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    val rankTextColor = if (isPresent) DeepEmerald else MaterialTheme.colorScheme.onSurfaceVariant
    val consecutiveDisplay = if (progress.hasCompletedGoal) progress.goalDays else progress.currentStreakDays
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isPresent) PrimaryGreen.copy(alpha = 0.045f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            0.7.dp,
            if (isPresent) PrimaryGreen.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ),
        modifier = Modifier.testTag("rijalul_child_card_${child.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenProfile() }
                    .testTag("rijalul_child_profile_${child.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(contentAlignment = Alignment.TopStart) {
                    MemberCircleAvatar(
                        name = child.childName,
                        photoPath = child.photoPath,
                        sizeDp = 44,
                        onClick = onOpenProfile
                    )
                    if (displaySerial > 0) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = rankBg,
                            border = BorderStroke(0.5.dp, SoftGold.copy(alpha = 0.6f)),
                            modifier = Modifier.testTag("rijalul_child_rank_${child.id}")
                        ) {
                            Text(
                                text = "#${BengaliFormat.number(displaySerial)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = rankTextColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = child.childName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = PrimaryGreen.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(99.dp),
                            modifier = Modifier.testTag("rijalul_child_progress_badge_${child.id}")
                        ) {
                            Text(
                                text = "${BengaliFormat.number(consecutiveDisplay)}/${BengaliFormat.number(progress.goalDays)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    val subtitleText = if (todayMemberDawah != null) {
                        "দাওয়াত ${BengaliFormat.number(todayMemberDawah.invitedCount)}/${BengaliFormat.number(todayMemberDawah.todayTarget)} · এল ${BengaliFormat.number(todayMemberDawah.attendedCount)} · কাল ${BengaliFormat.number(todayMemberDawah.nextDayTarget)}"
                    } else if (progress.missedDaysCount > 0 && progress.totalPresentDays != progress.currentStreakDays) {
                        "টানা ${BengaliFormat.number(progress.currentStreakDays)} · মোট ${BengaliFormat.number(progress.totalPresentDays)}"
                    } else {
                        "${progress.rankTierBn} · দাওয়াত ${BengaliFormat.number(invitedCount)}/${BengaliFormat.number(child.dawahTargetCount)}"
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onCallMember,
                    modifier = Modifier
                        .size(30.dp)
                        .testTag("rijalul_call_child_btn_${child.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "কল করুন",
                        modifier = Modifier.size(16.dp),
                        tint = if (child.guardianPhone.isNotBlank()) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("rijalul_edit_child_btn_${child.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "এডিট", modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "অপশন", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("অভিভাবক বার্তা") },
                            onClick = {
                                menuExpanded = false
                                onPingGuardian()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("মুছে ফেলুন", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            // Sleek Continuous Progress Line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.progressFraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(99.dp))
                        .background(PrimaryGreen)
                )
            }

            // Clean Action Strip (4 balanced single-line pills)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onMarkPresent,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPresent) PrimaryGreen else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        contentColor = if (isPresent) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("rijalul_present_btn_${child.id}")
                ) {
                    if (isPresent) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                    }
                    Text(
                        text = if (isPresent) "হাজির" else "হাজির দিন",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                OutlinedButton(
                    onClick = onOpenMemberDawah,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        0.8.dp,
                        if (todayMemberDawah != null && todayMemberDawah.invitedCount > 0) PrimaryGreen.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rijalul_member_dawah_btn_${child.id}")
                ) {
                    Text(
                        text = if (todayMemberDawah != null && todayMemberDawah.invitedCount > 0) {
                            "দাওয়াত ${BengaliFormat.number(todayMemberDawah.invitedCount)}"
                        } else {
                            "দাওয়াত"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryGreen,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                OutlinedButton(
                    onClick = onMarkExcused,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.8.dp, if (isExcused) SupportAmber else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("rijalul_excused_btn_${child.id}")
                ) {
                    Text(
                        text = if (isExcused) "ওযর ✓" else "ওযর",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isExcused) SupportAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                OutlinedButton(
                    onClick = onOpenPhotoCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("rijalul_child_card_btn_${child.id}")
                ) {
                    Text(
                        text = "কার্ড",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun TurnoutHistoryChartCard(
    history: List<com.iqra.deenlipi.services.RijalulFajrDayTurnout>
) {
    val maxPresent = (history.maxOfOrNull { it.presentCount } ?: 1).coerceAtLeast(1)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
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
                Text("১৪ দিনের উপস্থিতি", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = "সর্বোচ্চ ${BengaliFormat.number(history.maxOfOrNull { it.presentCount } ?: 0)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                history.forEachIndexed { idx, day ->
                    val frac = if (day.presentCount == 0) 0.08f else (day.presentCount.toFloat() / maxPresent.toFloat()).coerceIn(0.14f, 1f)
                    val isToday = idx == history.lastIndex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .fillMaxHeight(frac * 0.72f)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(if (isToday) PrimaryGreen else PrimaryGreen.copy(alpha = 0.35f))
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = day.shortLabelBn,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MosqueMorningChecklistCard(
    completedIds: Set<String>,
    onToggleItem: (String, Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("ফজর চেকলিস্ট", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            DawahRijalulFajrService.MOSQUE_MORNING_CHECKLIST.forEach { option ->
                val checked = completedIds.contains(option.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                        .clickable { onToggleItem(option.id, !checked) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(option.iconEmoji, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = option.titleBn,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleItem(option.id, it) },
                        colors = CheckboxDefaults.colors(checkedColor = PrimaryGreen)
                    )
                }
            }
        }
    }
}

@Composable
private fun DawahContactCard(
    contact: DawahContactEntity,
    inviterName: String = "",
    todayDateKey: String,
    onEdit: () -> Unit,
    onInvitePhotoCard: () -> Unit,
    onDialPhone: () -> Unit,
    onAdvanceStage: () -> Unit,
    onFollowUpDone: () -> Unit,
    onDelete: () -> Unit
) {
    val isRegular = contact.stage == DawahRijalulFajrService.STAGE_REGULAR
    val isDueToday = !isRegular && contact.followUpDateKey.isNotBlank() && contact.followUpDateKey <= todayDateKey
    val currentStageIdx = DawahRijalulFajrService.STAGE_ORDER.indexOf(contact.stage).coerceAtLeast(0)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isDueToday) SupportAmber.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = contact.personName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isDueToday) {
                            Surface(
                                color = SupportAmber.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    text = "আজ ফলো-আপ",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = SupportAmber,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    val metaParts = buildList {
                        add(contact.relationOrArea)
                        if (inviterName.isNotBlank()) add("আহ্বানে: $inviterName")
                        else if (contact.guardianName.isNotBlank()) add(contact.guardianName)
                        add("${BengaliFormat.number(contact.outreachCount)}/${BengaliFormat.number(contact.inviteTargetCount)}")
                    }
                    Text(
                        text = metaParts.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (contact.phoneNumber.isNotBlank()) {
                        IconButton(
                            onClick = onDialPhone,
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("dawah_call_btn_${contact.id}")
                        ) {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = "কল করুন",
                                tint = PrimaryGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("dawah_edit_btn_${contact.id}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "এডিট", modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "মুছুন", modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Minimalist 4-Segment Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DawahRijalulFajrService.STAGE_ORDER.forEachIndexed { idx, _ ->
                    val reached = idx <= currentStageIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (reached) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onInvitePhotoCard,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("dawah_invite_card_btn_${contact.id}")
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("কার্ড", style = MaterialTheme.typography.labelSmall)
                }
                if (isDueToday) {
                    OutlinedButton(
                        onClick = onFollowUpDone,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("খোঁজ ✓", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (!isRegular) {
                    Button(
                        onClick = onAdvanceStage,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("dawah_advance_btn_${contact.id}")
                    ) {
                        Text("পরবর্তী ধাপ", style = MaterialTheme.typography.labelSmall)
                    }
                } else {
                    Text(
                        text = "নিয়মিত ✓",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun HonorCertificatePreviewCard(
    childProgressList: List<RijalulFajrChildProgress>,
    activeCampaign: DawahCampaignEntity?,
    onOpenPhotoCertificate: (RijalulFajrChildProgress) -> Unit,
    onCopyCertificate: (String) -> Unit,
    onShareCertificate: (String) -> Unit
) {
    var selectedIdx by remember { mutableIntStateOf(0) }
    val selected = childProgressList.getOrNull(selectedIdx.coerceIn(0, (childProgressList.size - 1).coerceAtLeast(0)))

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, SoftGold.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepEmerald.copy(alpha = 0.06f),
                            SoftGold.copy(alpha = 0.12f)
                        )
                    )
                )
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text("🏆 ৪০-দিন ছবিসহ সনদ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (selected == null) {
                Text(
                    text = "হাজিরা ট্যাবে মুসল্লি যুক্ত করলে এখানে সনদ কার্ড তৈরি হবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            } else {
                if (childProgressList.size > 1) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        childProgressList.forEachIndexed { index, item ->
                            FilterChip(
                                selected = index == selectedIdx,
                                onClick = { selectedIdx = index },
                                label = { Text(item.child.childName, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                MemberCircleAvatar(
                    name = selected.child.childName,
                    photoPath = selected.child.photoPath,
                    sizeDp = 56
                )

                Text(
                    text = "${selected.child.childName} · ${BengaliFormat.number(selected.totalPresentDays)}/${BengaliFormat.number(selected.goalDays)} দিন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "${activeCampaign?.mosqueOrArea?.ifBlank { "মহল্লা মসজিদ" } ?: "মহল্লা মসজিদ"} · র‍্যাঙ্ক #${BengaliFormat.number(selected.rankPosition.coerceAtLeast(1))} · ইমাম ও কর্তৃপক্ষের স্বাক্ষরসহ সনদ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = { onOpenPhotoCertificate(selected) },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rijalul_open_cert_card_btn")
                ) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ছবিসহ সনদ তৈরি ও শেয়ার", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                val certText = DawahRijalulFajrService.buildHonorCertificateText(selected, activeCampaign)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onCopyCertificate(certText) }) {
                        Text("টেক্সট কপি", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(onClick = { onShareCertificate(certText) }) {
                        Text("টেক্সট শেয়ার", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddOrEditRijalulFajrChildDialog(
    initialChild: RijalulFajrChildEntity?,
    defaultGoalDays: Int,
    onDismiss: () -> Unit,
    onSave: (name: String, age: Int, guardianArea: String, phone: String, buddy: String, goalDays: Int, photoPath: String, priorCompletedDays: Int, dawahTargetCount: Int, openCardAfter: Boolean) -> Unit
) {
    val context = LocalContext.current
    val formKey = initialChild?.id ?: "new_member"
    var name by rememberSaveable(formKey) { mutableStateOf(initialChild?.childName ?: "") }
    var ageText by rememberSaveable(formKey) { mutableStateOf((initialChild?.ageYears ?: 10).toString()) }
    var guardianArea by rememberSaveable(formKey) { mutableStateOf(initialChild?.guardianNameAndArea ?: "") }
    var phone by rememberSaveable(formKey) { mutableStateOf(initialChild?.guardianPhone ?: "") }
    var buddy by rememberSaveable(formKey) { mutableStateOf(initialChild?.fajrBuddyName ?: "") }
    var goalText by rememberSaveable(formKey) { mutableStateOf((initialChild?.goalDays ?: defaultGoalDays).toString()) }
    var priorDaysText by rememberSaveable(formKey) { mutableStateOf((initialChild?.priorCompletedDays ?: 0).toString()) }
    var dawahTargetText by rememberSaveable(formKey) { mutableStateOf((initialChild?.dawahTargetCount ?: 5).toString()) }
    var photoPath by rememberSaveable(formKey) { mutableStateOf(initialChild?.photoPath ?: "") }
    var showMoreDetails by rememberSaveable(formKey) { mutableStateOf(false) }
    var pendingCameraPath by rememberSaveable(formKey) { mutableStateOf<String?>(null) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCropFilePath by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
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
                if (croppedPath.isNotBlank()) photoPath = croppedPath
            },
            onDismiss = {
                pendingCropUri = null
                pendingCropFilePath = null
            }
        )
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            title = { Text("ছবি নির্বাচন করুন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showPhotoSourceDialog = false
                            val target = RijalulFajrPhotoCardService.createCameraCaptureUri(context)
                            if (target != null) {
                                pendingCameraPath = target.second.absolutePath
                                runCatching { cameraLauncher.launch(target.first) }.onFailure {
                                    pendingCameraPath = null
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_child_camera_btn")
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ক্যামেরা")
                    }
                    Button(
                        onClick = {
                            showPhotoSourceDialog = false
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_pick_child_photo_btn")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("গ্যালারি")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoSourceDialog = false }) { Text("বন্ধ") }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialChild == null) "নতুন মুসল্লি" else "তথ্য এডিট",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Large Centered Circular Avatar (Tap to choose Camera or Gallery + Circular Crop)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        MemberCircleAvatar(
                            name = name.ifBlank { "ফ" },
                            photoPath = photoPath,
                            sizeDp = 88
                        ) {
                            showPhotoSourceDialog = true
                        }
                        Surface(
                            onClick = { showPhotoSourceDialog = true },
                            shape = CircleShape,
                            color = DeepEmerald,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("dialog_child_avatar_pick_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.PhotoCamera,
                                    contentDescription = "ছবি দিন",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("নাম *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_child_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = MosqueCloudRepository.sanitizeMobilePhoneInput(it) },
                    label = { Text("মোবাইল") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_child_phone_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text("বয়স") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                    OutlinedTextField(
                        value = goalText,
                        onValueChange = { goalText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("লক্ষ্য") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dawahTargetText,
                        onValueChange = { dawahTargetText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("দাওয়াত") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_child_dawah_target_input")
                    )
                }

                // Backdated prior completed days — ONLY editable on FIRST registration, LOCKED afterward
                if (initialChild == null) {
                    OutlinedTextField(
                        value = priorDaysText,
                        onValueChange = { priorDaysText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("আগের সম্পন্ন দিন") },
                        placeholder = { Text("০") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_child_prior_days_input")
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PrimaryGreen.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "পূর্ব-সম্পন্ন: ${BengaliFormat.number(initialChild.priorCompletedDays)} দিন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("dialog_child_prior_locked_label")
                            )
                        }
                    }
                }

                // Compact Collapsible Secondary Section
                Surface(
                    onClick = { showMoreDetails = !showMoreDetails },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "অতিরিক্ত তথ্য",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            imageVector = if (showMoreDetails) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = showMoreDetails) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = guardianArea,
                            onValueChange = { guardianArea = it },
                            label = { Text("অভিভাবক ও এলাকা") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = buddy,
                            onValueChange = { buddy = it },
                            label = { Text("ফজরের সাথী") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name,
                        ageText.toIntOrNull() ?: 10,
                        guardianArea,
                        phone,
                        buddy,
                        goalText.toIntOrNull() ?: 40,
                        photoPath,
                        priorDaysText.toIntOrNull()?.coerceIn(0, 365) ?: 0,
                        dawahTargetText.toIntOrNull()?.coerceIn(1, 365) ?: 5,
                        false
                    )
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                modifier = Modifier.testTag("dialog_save_child_btn")
            ) {
                Text(if (initialChild == null) "সেভ" else "আপডেট", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

/**
 * Clean, collapsible, one-step Dawah entry & instant invite card launcher dialog.
 */
@Composable
private fun AddOrEditDawahContactDialog(
    initialContact: DawahContactEntity?,
    defaultMosqueName: String = "মহল্লা জামে মসজিদ",
    defaultInviterChildId: String = "",
    members: List<RijalulFajrChildEntity> = emptyList(),
    todayDateKey: String,
    onDismiss: () -> Unit,
    onSave: (name: String, guardian: String, phone: String, relation: String, topic: String, stage: String, targetCount: Int, followUpDateKey: String, note: String, inviterChildId: String, mosqueName: String, openCardAfter: Boolean) -> Unit
) {
    var name by remember(initialContact) { mutableStateOf(initialContact?.personName ?: "") }
    var guardian by remember(initialContact) { mutableStateOf(initialContact?.guardianName ?: "") }
    var phone by remember(initialContact) { mutableStateOf(initialContact?.phoneNumber ?: "") }
    var relation by remember(initialContact) { mutableStateOf(initialContact?.relationOrArea ?: DawahRijalulFajrService.RELATION_PRESETS.first()) }
    var topic by remember(initialContact) { mutableStateOf(initialContact?.dawahTopic ?: DawahRijalulFajrService.TOPIC_PRESETS.first()) }
    var stage by remember(initialContact) { mutableStateOf(initialContact?.stage ?: DawahRijalulFajrService.STAGE_NEW) }
    var targetText by remember(initialContact) { mutableStateOf((initialContact?.inviteTargetCount ?: 3).toString()) }
    var followUpDaysOffset by remember(initialContact) { mutableIntStateOf(if (initialContact?.followUpDateKey.isNullOrBlank()) 2 else 0) }
    var note by remember(initialContact) { mutableStateOf(initialContact?.note ?: "") }
    var inviterId by remember(initialContact, defaultInviterChildId) {
        mutableStateOf(initialContact?.inviterChildId?.ifBlank { defaultInviterChildId } ?: defaultInviterChildId)
    }
    var mosqueInput by remember(defaultMosqueName) { mutableStateOf(defaultMosqueName) }
    var showMoreOptions by remember { mutableStateOf(false) }

    fun submit(openCardAfter: Boolean) {
        val followKey = when {
            initialContact != null && followUpDaysOffset == 0 -> initialContact.followUpDateKey
            followUpDaysOffset < 0 -> ""
            else -> DawahRijalulFajrService.shiftDateKey(todayDateKey, followUpDaysOffset)
        }
        onSave(
            name,
            guardian,
            phone,
            relation,
            topic,
            stage,
            targetText.toIntOrNull()?.coerceIn(1, 365) ?: 1,
            followKey,
            note,
            inviterId,
            mosqueInput,
            openCardAfter
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialContact == null) "নতুন দাওয়াত ও কার্ড" else "দাওয়াত এডিট",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("নাম *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_dawah_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = MosqueCloudRepository.sanitizeMobilePhoneInput(it) },
                        label = { Text("মোবাইল (১১ ডিজিট)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_dawah_phone_input")
                    )
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("টার্গেট") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.55f)
                            .testTag("dialog_dawah_target_input")
                    )
                }

                // Single clean horizontal stage pill bar
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DawahRijalulFajrService.STAGE_ORDER.forEach { st ->
                        FilterChip(
                            selected = stage == st,
                            onClick = { stage = st },
                            label = { Text(DawahRijalulFajrService.stageLabelBn(st), style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                        )
                    }
                }

                // Clean Collapsed Details Bar — hides dense category & follow-up choices until tapped
                Surface(
                    onClick = { showMoreOptions = !showMoreOptions },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_dawah_collapse_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val summary = "$relation · $topic"
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (showMoreOptions) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "বিস্তারিত দেখুন",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = showMoreOptions) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = guardian,
                            onValueChange = { guardian = it },
                            label = { Text("অভিভাবক / পরিচয়") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dialog_dawah_guardian_input")
                        )

                        OutlinedTextField(
                            value = mosqueInput,
                            onValueChange = { mosqueInput = it },
                            label = { Text("মসজিদ (স্বয়ংক্রিয় সেভ)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (members.isNotEmpty()) {
                            Text("দায়ী / আহ্বায়ক", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = inviterId.isBlank(),
                                    onClick = { inviterId = "" },
                                    label = { Text("টিম", style = MaterialTheme.typography.labelSmall) }
                                )
                                members.forEach { m ->
                                    FilterChip(
                                        selected = inviterId == m.id,
                                        onClick = { inviterId = m.id },
                                        label = { Text(m.childName, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                                    )
                                }
                            }
                        }

                        Text("সম্পর্ক", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DawahRijalulFajrService.RELATION_PRESETS.forEach { preset ->
                                FilterChip(
                                    selected = relation == preset,
                                    onClick = { relation = preset },
                                    label = { Text(preset, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                                )
                            }
                        }

                        Text("বিষয়", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DawahRijalulFajrService.TOPIC_PRESETS.forEach { t ->
                                FilterChip(
                                    selected = topic == t,
                                    onClick = { topic = t },
                                    label = { Text(t, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                                )
                            }
                        }

                        if (initialContact == null) {
                            Text("ফলো-আপ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(0 to "আজ", 2 to "২ দিন", 7 to "৭ দিন", -1 to "নেই").forEach { (off, label) ->
                                    FilterChip(
                                        selected = followUpDaysOffset == off,
                                        onClick = { followUpDaysOffset = off },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("নোট") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { submit(openCardAfter = false) },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.testTag("dialog_save_dawah_btn")
                ) {
                    Text(if (initialContact == null) "সেভ" else "আপডেট", style = MaterialTheme.typography.labelSmall)
                }
                Button(
                    onClick = { submit(openCardAfter = true) },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                    modifier = Modifier.testTag("dialog_save_and_card_dawah_btn")
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = SoftGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("সেভ ও কার্ড", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun NewDawahCampaignDialog(
    initialMosqueName: String = "",
    hasExistingMembers: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (title: String, type: String, area: String, targetDays: Int, dailyTarget: Int, reward: String, sponsor: String, carryOverMembers: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(DawahRijalulFajrService.CAMPAIGN_RIJALUL_FAJR) }
    var area by remember(initialMosqueName) { mutableStateOf(initialMosqueName) }
    var daysText by remember { mutableStateOf("40") }
    var dailyText by remember { mutableStateOf("3") }
    var reward by remember { mutableStateOf("") }
    var sponsor by remember { mutableStateOf("") }
    var carryOver by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন ক্যাম্পেইন চালু করুন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("ক্যাম্পেইনের নাম *") },
                    placeholder = { Text("যেমন: রিজালুল ফজর · পর্ব ২") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_campaign_name_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        DawahRijalulFajrService.CAMPAIGN_RIJALUL_FAJR,
                        DawahRijalulFajrService.CAMPAIGN_MAHALLA_DAWAH,
                        DawahRijalulFajrService.CAMPAIGN_PERSONAL_DAWAH
                    ).forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(DawahRijalulFajrService.campaignTypeLabelBn(t), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("মসজিদ / এলাকা") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = daysText,
                        onValueChange = { daysText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("দিন") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dailyText,
                        onValueChange = { dailyText = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text("দৈনিক টার্গেট") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (hasExistingMembers) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { carryOver = !carryOver }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Checkbox(
                            checked = carryOver,
                            onCheckedChange = { carryOver = it },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryGreen)
                        )
                        Text(
                            text = "আগের দলের মুসল্লিদের নতুন চক্রে নিয়ে আসুন",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = reward,
                    onValueChange = { reward = it },
                    label = { Text("পুরস্কার (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sponsor,
                    onValueChange = { sponsor = it },
                    label = { Text("আয়োজক / কর্তৃপক্ষ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        type,
                        area,
                        daysText.toIntOrNull() ?: 40,
                        dailyText.toIntOrNull() ?: 3,
                        reward,
                        sponsor,
                        carryOver
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                modifier = Modifier.testTag("dialog_save_campaign_btn")
            ) {
                Text("চালু করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun LocalMemberDawahTrackerDialog(
    memberName: String,
    todayDateKey: String,
    initialTodayTarget: Int,
    initialInvited: Int,
    initialAttended: Int,
    initialNextTarget: Int,
    history: List<MemberDawahHistoryRow>,
    onSave: (todayTarget: Int, invited: Int, attended: Int, nextDayTarget: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var todayTargetText by remember { mutableStateOf(initialTodayTarget.toString()) }
    var invitedText by remember { mutableStateOf(initialInvited.toString()) }
    var attendedText by remember { mutableStateOf(initialAttended.toString()) }
    var nextTargetText by remember { mutableStateOf(initialNextTarget.toString()) }

    val totalTargetAll = history.sumOf { it.todayTarget }
    val totalInvitedAll = history.sumOf { it.invitedCount }
    val totalAttendedAll = history.sumOf { it.attendedCount }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "$memberName · দাওয়াত হিসাব",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "মোট লক্ষ্য ${BengaliFormat.number(totalTargetAll)} · দাওয়াত ${BengaliFormat.number(totalInvitedAll)} · এনেছে ${BengaliFormat.number(totalAttendedAll)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .testTag("rijalul_member_dawah_dialog"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = todayTargetText,
                        onValueChange = { todayTargetText = it.filter(Char::isDigit).take(3) },
                        label = { Text("আজকের লক্ষ্য") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("member_dawah_today_target_input")
                    )
                    OutlinedTextField(
                        value = invitedText,
                        onValueChange = { invitedText = it.filter(Char::isDigit).take(3) },
                        label = { Text("দাওয়াত দিল") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("member_dawah_invited_input")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = attendedText,
                        onValueChange = { attendedText = it.filter(Char::isDigit).take(3) },
                        label = { Text("এনেছে") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("member_dawah_brought_input")
                    )
                    OutlinedTextField(
                        value = nextTargetText,
                        onValueChange = { nextTargetText = it.filter(Char::isDigit).take(3) },
                        label = { Text("কাল লক্ষ্য") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("member_dawah_next_target_input")
                    )
                }

                if (history.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Text(
                        text = "তারিখভিত্তিক দাওয়াত হিস্ট্রি",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    history.take(12).forEach { row ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (row.dateKey == todayDateKey) PrimaryGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = row.dateKey,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "লক্ষ্য ${BengaliFormat.number(row.todayTarget)} · দিল ${BengaliFormat.number(row.invitedCount)} · এল ${BengaliFormat.number(row.attendedCount)} · কাল ${BengaliFormat.number(row.nextDayTarget)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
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
                    onSave(
                        todayTargetText.toIntOrNull() ?: 0,
                        invitedText.toIntOrNull() ?: 0,
                        attendedText.toIntOrNull() ?: 0,
                        nextTargetText.toIntOrNull() ?: 0
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                modifier = Modifier.testTag("member_dawah_save_btn")
            ) {
                Text("সেভ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বন্ধ") }
        }
    )
}

@Composable
internal fun PortalStatusDotChip(
    isOnlineActive: Boolean,
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    val dotColor = if (isOnlineActive) Color(0xFF22C55E) else Color(0xFF9CA3AF)
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = dotColor.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.55f)),
        modifier = Modifier
            .size(28.dp)
            .semantics { contentDescription = label }
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}
