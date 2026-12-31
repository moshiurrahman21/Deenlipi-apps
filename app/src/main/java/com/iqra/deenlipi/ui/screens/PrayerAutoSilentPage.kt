package com.iqra.deenlipi.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.services.CloudMosque
import com.iqra.deenlipi.services.MosqueCloudRepository
import com.iqra.deenlipi.services.PrayerAutoSilentConfig
import com.iqra.deenlipi.services.PrayerAutoSilentService
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SupportAmber
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Clean, minimalist full-screen Prayer Auto-Silent setup page.
 * Accessible prominently from Drawer, Home, Profile, and Prayer Tracker.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerAutoSilentPage(
    settings: AppSettingsEntity,
    initialConfig: PrayerAutoSilentConfig? = null,
    onDismiss: () -> Unit,
    onConfigUpdated: (PrayerAutoSilentConfig) -> Unit = {},
    onShowToast: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val connectedMosqueCode = remember { MosqueCloudRepository.getConnectedMosqueCode(context) }
    val liveMosque by remember(connectedMosqueCode) {
        if (connectedMosqueCode.isBlank()) kotlinx.coroutines.flow.flowOf(null)
        else MosqueCloudRepository.observeMosque(context, connectedMosqueCode)
    }.collectAsState(initial = null)
    val cachedSchedule = remember(liveMosque?.updatedAt) {
        MosqueCloudRepository.getCachedMosqueJamaatSchedule(context)
    }
    val myAuthUid = remember(liveMosque?.joinCode) {
        if (MosqueCloudRepository.isFirebaseAvailable(context)) {
            runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
        } else ""
    }
    val isMosqueManager = liveMosque?.isManager(myAuthUid) == true
    val mosqueDisplayName = liveMosque?.name?.ifBlank { MosqueCloudRepository.getConnectedMosqueName(context) }
        ?: MosqueCloudRepository.getConnectedMosqueName(context).ifBlank { connectedMosqueCode }
    var showJamaatEditorDialog by remember { mutableStateOf(false) }

    fun mosqueBaseTime24For(key: String): String {
        val fromLive = liveMosque?.jamaat24For(key).orEmpty()
        if (fromLive.isNotBlank()) return fromLive
        val fromCache = cachedSchedule[key].orEmpty()
        return fromCache
    }

    var config by remember(initialConfig) {
        mutableStateOf(initialConfig ?: PrayerAutoSilentService.getConfig(context))
    }

    LaunchedEffect(
        liveMosque?.updatedAt,
        liveMosque?.fajrJamaat24,
        liveMosque?.dhuhrJamaat24,
        liveMosque?.asrJamaat24,
        liveMosque?.maghribJamaat24,
        liveMosque?.ishaJamaat24
    ) {
        val mq = liveMosque ?: return@LaunchedEffect
        if (mq.hasSyncedJamaatSchedule() && config.syncWithMosque) {
            val updated = PrayerAutoSilentService.applySyncedMosqueJamaatSchedule(
                context = context,
                fajr24 = mq.fajrJamaat24,
                dhuhr24 = mq.dhuhrJamaat24,
                asr24 = mq.asrJamaat24,
                maghrib24 = mq.maghribJamaat24,
                isha24 = mq.ishaJamaat24,
                settings = settings
            )
            config = updated
            onConfigUpdated(updated)
        }
    }
    var hasDndAccess by remember {
        mutableStateOf(PrayerAutoSilentService.hasDndPolicyAccess(context))
    }
    var hasExactAlarmAccess by remember {
        mutableStateOf(com.iqra.deenlipi.services.ReminderService.canScheduleExactAlarms(context))
    }

    val resolvedTimeZone = remember(settings) {
        PrayerTimesService.resolveLocation(settings).timeZone
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasDndAccess = PrayerAutoSilentService.hasDndPolicyAccess(context)
                hasExactAlarmAccess = com.iqra.deenlipi.services.ReminderService.canScheduleExactAlarms(context)
                config = PrayerAutoSilentService.getConfig(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun saveAndSync(updated: PrayerAutoSilentConfig) {
        val normalized = if (updated.syncWithMosque) {
            val fBase = mosqueBaseTime24For("fajr").ifBlank { updated.fajrJamaat24 }
            val dBase = mosqueBaseTime24For("dhuhr").ifBlank { updated.dhuhrJamaat24 }
            val aBase = mosqueBaseTime24For("asr").ifBlank { updated.asrJamaat24 }
            val mBase = mosqueBaseTime24For("maghrib").ifBlank { updated.maghribJamaat24 }
            val iBase = mosqueBaseTime24For("isha").ifBlank { updated.ishaJamaat24 }
            val (fS, fE, _) = updated.effectiveWindowFor("fajr", fBase)
            val (dS, dE, _) = updated.effectiveWindowFor("dhuhr", dBase)
            val (aS, aE, _) = updated.effectiveWindowFor("asr", aBase)
            val (mS, mE, _) = updated.effectiveWindowFor("maghrib", mBase)
            val (iS, iE, _) = updated.effectiveWindowFor("isha", iBase)
            updated.copy(
                useCustomJamaatTimes = true,
                fajrJamaat24 = fS, fajrEnd24 = fE,
                dhuhrJamaat24 = dS, dhuhrEnd24 = dE,
                asrJamaat24 = aS, asrEnd24 = aE,
                maghribJamaat24 = mS, maghribEnd24 = mE,
                ishaJamaat24 = iS, ishaEnd24 = iE
            )
        } else {
            updated
        }
        PrayerAutoSilentService.saveConfig(context, normalized)
        PrayerAutoSilentService.syncAutoSilentAlarms(context, settings)
        val refreshed = PrayerAutoSilentService.getConfig(context)
        config = refreshed
        onConfigUpdated(refreshed)
    }

    val todayEpochs = remember(settings) {
        PrayerTimesService.computeDayPrayerEpochs(System.currentTimeMillis(), settings)
    }

    fun formatStartEndWindow(waqtKey: String): Pair<String, String> {
        val start24 = if (config.useCustomJamaatTimes) {
            config.jamaatTimeFor(waqtKey)
        } else {
            val baseEpoch = when (waqtKey) {
                "fajr" -> todayEpochs.fajrEpoch
                "dhuhr" -> todayEpochs.dhuhrEpoch
                "asr" -> todayEpochs.asrEpoch
                "maghrib" -> todayEpochs.maghribEpoch
                else -> todayEpochs.ishaEpoch
            }
            val cal = Calendar.getInstance(resolvedTimeZone).apply {
                timeInMillis = baseEpoch + config.delayAfterWaqtMinutes * 60_000L
            }
            "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
        }
        val parts = start24.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 5
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 15
        val endTotal = (h * 60 + m + config.durationMinutes) % (24 * 60)
        val end24 = "%02d:%02d".format(endTotal / 60, endTotal % 60)
        return BengaliFormat.formatTime24ToBn12(start24) to BengaliFormat.formatTime24ToBn12(end24)
    }

    fun openTimePicker24(current24: String, fallbackH: Int, fallbackM: Int, onPicked: (String) -> Unit) {
        val parts = current24.split(":")
        val curH = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: fallbackH
        val curM = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: fallbackM
        runCatching {
            TimePickerDialog(
                context,
                { _, pickedH, pickedM ->
                    onPicked("%02d:%02d".format(pickedH, pickedM))
                },
                curH,
                curM,
                false
            ).show()
        }
    }

    fun openJamaatTimePicker(waqtKey: String, current24: String) {
        openTimePicker24(current24, 13, 15) { formatted ->
            val updated = when (waqtKey) {
                "fajr" -> config.copy(fajrJamaat24 = formatted, useCustomJamaatTimes = true)
                "dhuhr" -> config.copy(dhuhrJamaat24 = formatted, useCustomJamaatTimes = true)
                "asr" -> config.copy(asrJamaat24 = formatted, useCustomJamaatTimes = true)
                "maghrib" -> config.copy(maghribJamaat24 = formatted, useCustomJamaatTimes = true)
                else -> config.copy(ishaJamaat24 = formatted, useCustomJamaatTimes = true)
            }
            saveAndSync(updated)
        }
    }

    fun openEndTimePicker(waqtKey: String, current24: String) {
        openTimePicker24(current24, 13, 45) { formatted ->
            val updated = when (waqtKey) {
                "fajr" -> config.copy(fajrEnd24 = formatted, useCustomJamaatTimes = true)
                "dhuhr" -> config.copy(dhuhrEnd24 = formatted, useCustomJamaatTimes = true)
                "asr" -> config.copy(asrEnd24 = formatted, useCustomJamaatTimes = true)
                "maghrib" -> config.copy(maghribEnd24 = formatted, useCustomJamaatTimes = true)
                else -> config.copy(ishaEnd24 = formatted, useCustomJamaatTimes = true)
            }
            saveAndSync(updated)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val safeInsets = com.iqra.deenlipi.ui.components.rememberSafeDialogInsets()
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = safeInsets.top, bottom = safeInsets.bottom)
                .testTag("prayer_auto_silent_dialog"),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Text(
                            text = "নামাজের অটো-সাইলেন্ট",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("auto_silent_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    },
                    actions = {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("auto_silent_done_btn")
                        ) {
                            Text("সম্পন্ন", fontWeight = FontWeight.Bold, color = PrimaryGreen)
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val isLoggedInToMosque = connectedMosqueCode.isNotBlank()
                val isSyncedMode = config.syncWithMosque && isLoggedInToMosque
                val clearSwitchColors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = DeepEmerald,
                    checkedBorderColor = DeepEmerald,
                    uncheckedThumbColor = Color(0xFFFFFFFF),
                    uncheckedTrackColor = Color(0xFF94A3B8),
                    uncheckedBorderColor = Color(0xFF64748B)
                )

                // 1. Minimalist High-Contrast Hero Master Toggle Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    border = if (config.enabled) {
                        BorderStroke(1.dp, SoftGold.copy(alpha = 0.55f))
                    } else {
                        BorderStroke(1.2.dp, Color(0xFFEF4444).copy(alpha = 0.55f))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (config.enabled) {
                                    Brush.linearGradient(listOf(DeepEmerald, PrimaryGreen))
                                } else {
                                    Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF334155)))
                                }
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (config.enabled) SoftGold.copy(alpha = 0.22f)
                                            else Color(0xFFEF4444).copy(alpha = 0.20f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsOff,
                                        contentDescription = null,
                                        tint = if (config.enabled) SoftGold else Color(0xFFFCA5A5),
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "অটো-সাইলেন্ট",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = if (config.enabled) SoftGold else Color(0xFFEF4444)
                                        ) {
                                            Text(
                                                text = if (config.enabled) "চালু" else "বন্ধ",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (config.enabled) DeepEmerald else Color.White,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (config.enabled) "নামাজ শেষে সাউন্ড ফিরবে" else "চালু করতে সুইচ অন করুন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Switch(
                                checked = config.enabled,
                                onCheckedChange = { wantEnable ->
                                    if (wantEnable && !PrayerAutoSilentService.hasDndPolicyAccess(context)) {
                                        PrayerAutoSilentService.openDndPolicySettings(context)
                                        onShowToast("অনুগ্রহ করে Do Not Disturb অনুমতি দিন")
                                    }
                                    saveAndSync(config.copy(enabled = wantEnable))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = DeepEmerald,
                                    checkedTrackColor = SoftGold,
                                    checkedBorderColor = SoftGold,
                                    uncheckedThumbColor = Color(0xFFF1F5F9),
                                    uncheckedTrackColor = Color(0xFF475569),
                                    uncheckedBorderColor = Color(0xFFFCA5A5)
                                ),
                                modifier = Modifier.testTag("auto_silent_master_switch")
                            )
                        }
                    }
                }

                // 2. Concise DND Permission Strip (only if missing)
                if (!hasDndAccess) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SupportAmber.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, SupportAmber.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Do Not Disturb অনুমতি প্রয়োজন",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { PrayerAutoSilentService.openDndPolicySettings(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = SupportAmber),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("auto_silent_grant_dnd_btn")
                            ) {
                                Text("অনুমতি দিন", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 2B. Optional Exact Alarm Strip (Android 12+ user-controlled, Google Play policy compliant)
                if (!hasExactAlarmAccess) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PrimaryGreen.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "মিনিট-টু-মিনিট সঠিক সময়ে অটো-সাইলেন্টের জন্য Exact Alarm অনুমতি দিন (ঐচ্ছিক)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    com.iqra.deenlipi.services.ReminderService.openExactAlarmSettings(context)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("auto_silent_grant_exact_alarm_btn")
                            ) {
                                Text("অনুমতি দিন", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 3. Compact Mosque Jamaat Sync Card (Toggle ONLY, Login-Gated — NO global edit button!)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSyncedMode) DeepEmerald.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSyncedMode) DeepEmerald.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isLoggedInToMosque) {
                            onShowToast("মসজিদ সিঙ্ক চালু করতে আগে মসজিদে লগইন করুন")
                        }
                        .testTag("auto_silent_mosque_sync_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isLoggedInToMosque) DeepEmerald.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mosque,
                                contentDescription = null,
                                tint = if (isLoggedInToMosque) DeepEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "মসজিদের জামাতে সিঙ্ক",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    !isLoggedInToMosque -> "আগে মসজিদে লগইন করুন"
                                    config.syncWithMosque -> "$mosqueDisplayName · সিঙ্ক চালু ✓"
                                    else -> "বন্ধ · নিচে ম্যানুয়াল সময়"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    !isLoggedInToMosque -> SupportAmber
                                    config.syncWithMosque -> DeepEmerald
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        Switch(
                            checked = isSyncedMode,
                            enabled = isLoggedInToMosque,
                            onCheckedChange = { enableSync ->
                                if (isLoggedInToMosque) {
                                    saveAndSync(config.copy(syncWithMosque = enableSync))
                                    onShowToast(
                                        if (enableSync) "মসজিদের জামাতের সাথে সিঙ্ক চালু ✓"
                                        else "ম্যানুয়াল সময় চালু হলো"
                                    )
                                } else {
                                    onShowToast("আগে মসজিদে লগইন করুন")
                                }
                            },
                            colors = clearSwitchColors,
                            modifier = Modifier.testTag("auto_silent_mosque_sync_switch")
                        )
                    }
                }

                // 3B. Compact Quick-Test Pill (slim row — keeps 5-waqt schedule prominent)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "৫ ওয়াক্ত সময়সূচী",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (isSyncedMode) DeepEmerald.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (isSyncedMode) "সিঙ্ক" else "ম্যানুয়াল",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSyncedMode) DeepEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (config.isCurrentlySilencedByApp) {
                        Button(
                            onClick = {
                                PrayerAutoSilentService.restoreRingerMode(context)
                                val updated = PrayerAutoSilentService.getConfig(context)
                                config = updated
                                onConfigUpdated(updated)
                                onShowToast("ফোনের সাউন্ড ফিরিয়ে দেওয়া হয়েছে")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            shape = RoundedCornerShape(99.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("auto_silent_restore_now_btn")
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "সাউন্ড ফেরত",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                val res = PrayerAutoSilentService.activateSilentNow(
                                    context = context,
                                    durationMinutes = config.durationMinutes,
                                    waqtLabelBn = "নামাজ"
                                )
                                res.onSuccess {
                                    val updated = PrayerAutoSilentService.getConfig(context)
                                    config = updated
                                    onConfigUpdated(updated)
                                    onShowToast("${BengaliFormat.number(config.durationMinutes)} মিনিটের জন্য সাইলেন্ট চালু")
                                }.onFailure {
                                    PrayerAutoSilentService.openDndPolicySettings(context)
                                    onShowToast("আগে Do Not Disturb অনুমতি দিন")
                                }
                            },
                            shape = RoundedCornerShape(99.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("auto_silent_now_btn")
                        ) {
                            Icon(Icons.Default.DoNotDisturbOn, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "টেস্ট (${BengaliFormat.number(config.durationMinutes)} মি.)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // 4. Clean Per-Waqt Schedule Cards (Mosque-Synced Individual Buffers OR Personal Manual Start/End)
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("auto_silent_mode_jamaat")
                ) {
                    val waqtItems = listOf(
                        Triple("fajr", "ফজর", Triple(config.fajrEnabled, config.fajrJamaat24, config.fajrEnd24)),
                        Triple("dhuhr", "যোহর", Triple(config.dhuhrEnabled, config.dhuhrJamaat24, config.dhuhrEnd24)),
                        Triple("asr", "আসর", Triple(config.asrEnabled, config.asrJamaat24, config.asrEnd24)),
                        Triple("maghrib", "মাগরিব", Triple(config.maghribEnabled, config.maghribJamaat24, config.maghribEnd24)),
                        Triple("isha", "ইশা", Triple(config.ishaEnabled, config.ishaJamaat24, config.ishaEnd24))
                    )
                    waqtItems.forEach { (key, labelBn, triple) ->
                        val (waqtOn, start24, end24) = triple
                        val baseMosque24 = mosqueBaseTime24For(key)
                        val (effStart24, effEnd24, durMin) = if (isSyncedMode && baseMosque24.isNotBlank()) {
                            config.effectiveWindowFor(key, baseMosque24)
                        } else {
                            Triple(start24, end24, config.durationMinutesFor(key))
                        }
                        val startBn = BengaliFormat.formatTime24ToBn12(effStart24)
                        val endBn = BengaliFormat.formatTime24ToBn12(effEnd24)
                        val beforeMin = config.beforeMinutesFor(key)
                        val afterMin = config.afterMinutesFor(key)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (config.enabled && waqtOn) PrimaryGreen.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (config.enabled && waqtOn) PrimaryGreen.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = labelBn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (isSyncedMode && baseMosque24.isNotBlank()) {
                                            Text(
                                                text = "জামাত ${BengaliFormat.formatTime24ToBn12(baseMosque24)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DeepEmerald,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = PrimaryGreen.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "${BengaliFormat.number(durMin)} মি.",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryGreen,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = waqtOn,
                                        onCheckedChange = { checked ->
                                            val updated = when (key) {
                                                "fajr" -> config.copy(fajrEnabled = checked)
                                                "dhuhr" -> config.copy(dhuhrEnabled = checked)
                                                "asr" -> config.copy(asrEnabled = checked)
                                                "maghrib" -> config.copy(maghribEnabled = checked)
                                                else -> config.copy(ishaEnabled = checked)
                                            }
                                            saveAndSync(updated)
                                        },
                                        colors = clearSwitchColors,
                                        modifier = Modifier.testTag("auto_silent_waqt_$key")
                                    )
                                }
                                if (waqtOn) {
                                    if (isSyncedMode && baseMosque24.isNotBlank()) {
                                        // Per-waqt personal pre/post buffer steppers around synced Mosque Jamaat time
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            BufferStepperPill(
                                                label = "আগে",
                                                minutes = beforeMin,
                                                onDec = {
                                                    saveAndSync(config.withBufferFor(key, (beforeMin - 1).coerceAtLeast(0), afterMin))
                                                },
                                                onInc = {
                                                    saveAndSync(config.withBufferFor(key, (beforeMin + 1).coerceAtMost(60), afterMin))
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            BufferStepperPill(
                                                label = "পরে",
                                                minutes = afterMin,
                                                onDec = {
                                                    saveAndSync(config.withBufferFor(key, beforeMin, (afterMin - 5).coerceAtLeast(5)))
                                                },
                                                onInc = {
                                                    saveAndSync(config.withBufferFor(key, beforeMin, (afterMin + 5).coerceAtMost(120)))
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Text(
                                            text = "সাইলেন্ট: $startBn – $endBn",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DeepEmerald
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                onClick = { openJamaatTimePicker(key, start24) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("auto_silent_start_$key")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("শুরু", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(startBn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                                                }
                                            }
                                            Surface(
                                                onClick = { openEndTimePicker(key, end24) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("auto_silent_end_$key")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("শেষ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(endBn, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DeepEmerald)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 7. Scheduled Daily Overnight Quiet / Auto-DND Window
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (config.overnightSilentEnabled) PrimaryGreen.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (config.overnightSilentEnabled) PrimaryGreen.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.testTag("auto_silent_overnight_card")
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bedtime,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "রাতের নির্ধারিত অটো-সাইলেন্ট",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "রাত থেকে ফজর পর্যন্ত স্বয়ংক্রিয় নীরবতা ও পুনরুদ্ধার",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = config.overnightSilentEnabled,
                                onCheckedChange = { checked ->
                                    if (checked && !PrayerAutoSilentService.hasDndPolicyAccess(context)) {
                                        PrayerAutoSilentService.openDndPolicySettings(context)
                                        onShowToast("অনুগ্রহ করে Do Not Disturb অনুমতি দিন")
                                    }
                                    saveAndSync(config.copy(overnightSilentEnabled = checked))
                                },
                                colors = clearSwitchColors,
                                modifier = Modifier.testTag("auto_silent_overnight_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    openTimePicker24(config.overnightStart24, 22, 0) { picked ->
                                        saveAndSync(config.copy(overnightStart24 = picked))
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("auto_silent_overnight_start_btn")
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "শুরু",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = BengaliFormat.formatTime24ToBn12(config.overnightStart24),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryGreen
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    openTimePicker24(config.overnightEnd24, 5, 0) { picked ->
                                        saveAndSync(config.copy(overnightEnd24 = picked))
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("auto_silent_overnight_end_btn")
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "শেষ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = BengaliFormat.formatTime24ToBn12(config.overnightEnd24),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryGreen
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (showJamaatEditorDialog && connectedMosqueCode.isNotBlank()) {
        MosqueJamaatScheduleDialog(
            mosqueName = mosqueDisplayName,
            mosque = liveMosque,
            canEdit = isMosqueManager,
            syncEnabled = config.syncWithMosque,
            onToggleSync = { enable ->
                saveAndSync(config.copy(syncWithMosque = enable))
                onShowToast(if (enable) "মসজিদ অটো-সাইলেন্ট সিঙ্ক চালু ✓" else "মসজিদ সিঙ্ক বন্ধ")
            },
            onSaveSchedule = { f, d, a, m, i, j ->
                scope.launch {
                    MosqueCloudRepository.updateMosqueJamaatSchedule(
                        context = context,
                        mosqueCode = connectedMosqueCode,
                        fajr24 = f,
                        dhuhr24 = d,
                        asr24 = a,
                        maghrib24 = m,
                        isha24 = i,
                        jummah24 = j
                    ).onSuccess {
                        if (config.syncWithMosque) {
                            val updated = PrayerAutoSilentService.applySyncedMosqueJamaatSchedule(
                                context, f, d, a, m, i, settings
                            )
                            config = updated
                            onConfigUpdated(updated)
                        }
                        showJamaatEditorDialog = false
                        onShowToast("মসজিদের জামাতের সময়সূচী আপডেট ও সিঙ্ক হয়েছে ✓")
                    }.onFailure { err ->
                        onShowToast(err.message ?: "সময়সূচী আপডেট করা যায়নি")
                    }
                }
            },
            onDismiss = { showJamaatEditorDialog = false }
        )
    }
}

@Composable
private fun BufferStepperPill(
    label: String,
    minutes: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$label:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    onClick = onDec,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("−", fontWeight = FontWeight.Bold, color = DeepEmerald)
                    }
                }
                Text(
                    text = "${BengaliFormat.number(minutes)} মি.",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = DeepEmerald
                )
                Surface(
                    onClick = onInc,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("+", fontWeight = FontWeight.Bold, color = DeepEmerald)
                    }
                }
            }
        }
    }
}

@Composable
fun MosqueJamaatScheduleDialog(
    mosqueName: String,
    mosque: CloudMosque?,
    canEdit: Boolean,
    syncEnabled: Boolean,
    onToggleSync: (Boolean) -> Unit,
    onSaveSchedule: (fajr24: String, dhuhr24: String, asr24: String, maghrib24: String, isha24: String, jummah24: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var fajr by remember(mosque?.updatedAt) { mutableStateOf(mosque?.fajrJamaat24?.ifBlank { "05:15" } ?: "05:15") }
    var dhuhr by remember(mosque?.updatedAt) { mutableStateOf(mosque?.dhuhrJamaat24?.ifBlank { "13:15" } ?: "13:15") }
    var asr by remember(mosque?.updatedAt) { mutableStateOf(mosque?.asrJamaat24?.ifBlank { "16:30" } ?: "16:30") }
    var maghrib by remember(mosque?.updatedAt) { mutableStateOf(mosque?.maghribJamaat24?.ifBlank { "17:45" } ?: "17:45") }
    var isha by remember(mosque?.updatedAt) { mutableStateOf(mosque?.ishaJamaat24?.ifBlank { "20:00" } ?: "20:00") }
    var jummah by remember(mosque?.updatedAt) { mutableStateOf(mosque?.jummahJamaat24?.ifBlank { "13:30" } ?: "13:30") }

    fun pickTime(cur24: String, onPicked: (String) -> Unit) {
        val parts = cur24.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 5
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 15
        runCatching {
            TimePickerDialog(context, { _, ph, pm -> onPicked("%02d:%02d".format(ph, pm)) }, h, m, false).show()
        }
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("জামাতের সময়সূচী ও সাইলেন্ট", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(mosqueName, style = MaterialTheme.typography.labelSmall, color = PrimaryGreen)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PrimaryGreen.copy(alpha = 0.09f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("অটো-সাইলেন্ট সিঙ্ক", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text("জামাত বদলালে ফোন অটো আপডেট হবে", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = syncEnabled, onCheckedChange = onToggleSync)
                    }
                }
                val rows = listOf(
                    Triple("ফজর জামাত", fajr) { t: String -> fajr = t },
                    Triple("যোহর জামাত", dhuhr) { t: String -> dhuhr = t },
                    Triple("আসর জামাত", asr) { t: String -> asr = t },
                    Triple("মাগরিব জামাত", maghrib) { t: String -> maghrib = t },
                    Triple("ইশা জামাত", isha) { t: String -> isha = t },
                    Triple("জুমা জামাত", jummah) { t: String -> jummah = t }
                )
                rows.forEach { (label, val24, setter) ->
                    Surface(
                        onClick = { if (canEdit) pickTime(val24, setter) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = BengaliFormat.formatTime24ToBn12(val24) + if (canEdit) " ✎" else "",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = DeepEmerald
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (canEdit) {
                Button(
                    onClick = { onSaveSchedule(fajr, dhuhr, asr, maghrib, isha, jummah) },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                    modifier = Modifier.testTag("mosque_jamaat_save_sync_btn")
                ) {
                    Text("সবাইকে সিঙ্ক করুন", fontWeight = FontWeight.Bold)
                }
            } else {
                TextButton(onClick = onDismiss) { Text("ঠিক আছে") }
            }
        },
        dismissButton = {
            if (canEdit) {
                TextButton(onClick = onDismiss) { Text("বাতিল") }
            }
        }
    )
}

@Composable
private fun SilentModeCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) PrimaryGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = modifier.testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) PrimaryGreen else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
