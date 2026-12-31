package com.iqra.deenlipi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.RijalulFajrChildEntity
import com.iqra.deenlipi.services.DailyDawahLogEntry
import com.iqra.deenlipi.services.MosqueCommunityProfile
import com.iqra.deenlipi.services.MosqueNoticeItem
import com.iqra.deenlipi.services.RijalulFajrChildProgress
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SupportAmber

/**
 * Minimalist Quick Dawah Counter & Daily History Card (Zero heavy form required).
 */
@Composable
fun QuickDailyDawahCard(
    todayLog: DailyDawahLogEntry,
    history: List<DailyDawahLogEntry>,
    members: List<RijalulFajrChildEntity>,
    onAdjustSummary: (target: Int, invited: Int, attended: Int) -> Unit,
    onQuickAddMemberDawah: (memberId: String, memberName: String, addInvited: Int, addAttended: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMemberIdx by remember(members) { mutableIntStateOf(0) }
    var memberDropdownOpen by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("rijalul_quick_dawah_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "সহজ দাওয়াত হিসাব",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (history.isNotEmpty()) {
                    TextButton(
                        onClick = { showHistory = !showHistory },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("quick_dawah_history_toggle")
                    ) {
                        Text(
                            text = if (showHistory) "ইতিহাস লুকান" else "ইতিহাস (${BengaliFormat.number(history.size)})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3 Compact Stepper Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MinimalStepperTile(
                    label = "লক্ষ্য",
                    value = todayLog.targetCount,
                    accent = MaterialTheme.colorScheme.onSurface,
                    tagPrefix = "quick_dawah_target",
                    onDecrement = {
                        onAdjustSummary(
                            (todayLog.targetCount - 1).coerceAtLeast(0),
                            todayLog.totalInvitedCount,
                            todayLog.totalAttendedCount
                        )
                    },
                    onIncrement = {
                        onAdjustSummary(
                            todayLog.targetCount + 1,
                            todayLog.totalInvitedCount,
                            todayLog.totalAttendedCount
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                MinimalStepperTile(
                    label = "দাওয়াত",
                    value = todayLog.totalInvitedCount,
                    accent = PrimaryGreen,
                    tagPrefix = "quick_dawah_invited",
                    onDecrement = {
                        onAdjustSummary(
                            todayLog.targetCount,
                            (todayLog.totalInvitedCount - 1).coerceAtLeast(0),
                            todayLog.totalAttendedCount
                        )
                    },
                    onIncrement = {
                        onAdjustSummary(
                            todayLog.targetCount,
                            todayLog.totalInvitedCount + 1,
                            todayLog.totalAttendedCount
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                MinimalStepperTile(
                    label = "এসেছে",
                    value = todayLog.totalAttendedCount,
                    accent = SupportAmber,
                    tagPrefix = "quick_dawah_attended",
                    onDecrement = {
                        onAdjustSummary(
                            todayLog.targetCount,
                            todayLog.totalInvitedCount,
                            (todayLog.totalAttendedCount - 1).coerceAtLeast(0)
                        )
                    },
                    onIncrement = {
                        onAdjustSummary(
                            todayLog.targetCount,
                            todayLog.totalInvitedCount,
                            todayLog.totalAttendedCount + 1
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Fast 1-Tap Per-Member Quick Dawah Row
            if (members.isNotEmpty()) {
                val chosen = members.getOrElse(selectedMemberIdx.coerceIn(0, members.lastIndex)) { members.first() }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { memberDropdownOpen = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = chosen.childName,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        DropdownMenu(
                            expanded = memberDropdownOpen,
                            onDismissRequest = { memberDropdownOpen = false }
                        ) {
                            members.forEachIndexed { idx, m ->
                                DropdownMenuItem(
                                    text = { Text("${BengaliFormat.number(idx + 1)}. ${m.childName}", maxLines = 1) },
                                    onClick = {
                                        selectedMemberIdx = idx
                                        memberDropdownOpen = false
                                    }
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { onQuickAddMemberDawah(chosen.id, chosen.childName, 1, 0) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("quick_member_dawah_add_btn")
                    ) {
                        Text("+১ দাওয়াত", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = { onQuickAddMemberDawah(chosen.id, chosen.childName, 0, 1) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("quick_member_attended_add_btn")
                    ) {
                        Text("+১ এল", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                    }
                }
            }

            // Compact Today's Member Tallies
            if (todayLog.memberEntries.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    todayLog.memberEntries.forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = PrimaryGreen.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = "${entry.memberName.substringBefore(" ")}: ${BengaliFormat.number(entry.invitedCount)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryGreen,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Clean Expandable Daily History
            if (showHistory && history.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    history.take(7).forEach { log ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = log.dateKey,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "লক্ষ্য ${BengaliFormat.number(log.targetCount)} · দাওয়াত ${BengaliFormat.number(log.totalInvitedCount)} · এল ${BengaliFormat.number(log.totalAttendedCount)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalStepperTile(
    label: String,
    value: Int,
    accent: Color,
    tagPrefix: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("${tagPrefix}_dec")
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "কমান", modifier = Modifier.size(14.dp))
                }
                Text(
                    text = BengaliFormat.number(value),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.testTag("${tagPrefix}_val")
                )
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("${tagPrefix}_inc")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "বাড়ান", modifier = Modifier.size(14.dp), tint = PrimaryGreen)
                }
            }
        }
    }
}

/**
 * Minimalist Inside-Mosque Regular Musalli Leaderboard Card (Top-3 Podium + Ranked List).
 */
@Composable
fun RegularMusalliLeaderboardCard(
    rankedProgress: List<RijalulFajrChildProgress>,
    onOpen40DayCard: (RijalulFajrChildProgress) -> Unit,
    modifier: Modifier = Modifier
) {
    if (rankedProgress.isEmpty()) return

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("rijalul_leaderboard_card")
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = "নিয়মিত মুসল্লি র‍্যাঙ্কিং",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${BengaliFormat.number(rankedProgress.size)} জন",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Minimal Top-3 Podium Strip
            val topThree = rankedProgress.take(3)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                topThree.forEachIndexed { idx, p ->
                    val isFirst = idx == 0
                    Surface(
                        onClick = { onOpen40DayCard(p) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isFirst) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = when (idx) {
                                    0 -> "🥇 ১ম"
                                    1 -> "🥈 ২য়"
                                    else -> "🥉 ৩য়"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isFirst) SoftGold else PrimaryGreen
                            )
                            Text(
                                text = p.child.childName.substringBefore(" "),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isFirst) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "টানা ${BengaliFormat.number(p.currentStreakDays)} দিন",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isFirst) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Clean Ranked Rows (Top 5)
            rankedProgress.take(5).forEachIndexed { idx, p ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(if (idx == 0) SoftGold.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = BengaliFormat.number(idx + 1),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (idx == 0) DeepEmerald else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = p.child.childName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${p.rankTierBn} · মোট ${BengaliFormat.number(p.totalPresentDays)}/${BengaliFormat.number(p.goalDays)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onOpen40DayCard(p) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.Default.Badge,
                            contentDescription = "৪০-দিন কার্ড",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Minimalist Mosque Community Hub Card: Mosque Code, Jamaat Time, Consistency %, Wall Poster & Notice Board.
 */
@Composable
fun MosqueCommunityHubCard(
    profile: MosqueCommunityProfile,
    presentToday: Int,
    totalMembers: Int,
    consistencyPct: Int,
    notices: List<MosqueNoticeItem>,
    onUpdateProfile: (MosqueCommunityProfile) -> Unit,
    onAddNotice: (String) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onShareNotice: (String) -> Unit,
    onCopyInvite: () -> Unit,
    onOpenWallPoster: () -> Unit,
    onOpenLivePortal: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var noticeDraft by remember { mutableStateOf("") }
    var editingMosque by remember { mutableStateOf(false) }
    var mosqueDraft by remember(profile.mosqueName) { mutableStateOf(profile.mosqueName) }
    var jamaatDraft by remember(profile.fajrJamaatTime) { mutableStateOf(profile.fajrJamaatTime) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("rijalul_mosque_community_card")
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
                    Icon(Icons.Default.Mosque, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(20.dp))
                    Column {
                        Text(
                            text = profile.mosqueName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "কোড: ${profile.joinCode} · জামাত ${profile.fajrJamaatTime}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (onOpenLivePortal != null) {
                    Surface(
                        onClick = onOpenLivePortal,
                        shape = RoundedCornerShape(99.dp),
                        color = DeepEmerald,
                        modifier = Modifier.testTag("rijalul_tab2_live_community_btn")
                    ) {
                        Text(
                            text = "লাইভ পোর্টাল →",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SoftGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                TextButton(
                    onClick = { editingMosque = !editingMosque },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(if (editingMosque) "বন্ধ" else "এডিট", style = MaterialTheme.typography.labelSmall)
                }
            }

            // Mosque Consistency Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "মসজিদ ধারাবাহিকতা",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${BengaliFormat.number(consistencyPct)}% (${BengaliFormat.number(presentToday)}/${BengaliFormat.number(totalMembers)} জন)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                }
                LinearProgressIndicator(
                    progress = { (consistencyPct / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = PrimaryGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            if (editingMosque) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = mosqueDraft,
                        onValueChange = { mosqueDraft = it },
                        label = { Text("মসজিদ") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                    OutlinedTextField(
                        value = jamaatDraft,
                        onValueChange = { jamaatDraft = it },
                        label = { Text("ফজর") },
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                Button(
                    onClick = {
                        onUpdateProfile(profile.copy(mosqueName = mosqueDraft, fajrJamaatTime = jamaatDraft))
                        editingMosque = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("সংরক্ষণ করুন", style = MaterialTheme.typography.labelMedium)
                }
            }

            // 2 Clean Action Buttons: Wall Poster + Invite
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenWallPoster,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mosque_open_wall_poster_btn")
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("দেয়াল পোস্টার", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = onCopyInvite,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mosque_copy_invite_btn")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("কোড শেয়ার", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                }
            }

            // Concise Notice List (above composer so newly added notices stay clearly inside viewport)
            notices.take(3).forEach { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.message,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.authorLabel} · ${item.dateLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onShareNotice(item.message) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "শেয়ার", modifier = Modifier.size(15.dp), tint = PrimaryGreen)
                        }
                        IconButton(
                            onClick = { onDeleteNotice(item.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "মুছুন", modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            // Minimal Notice Broadcast Composer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = noticeDraft,
                    onValueChange = { noticeDraft = it },
                    placeholder = { Text("মসজিদের নোটিশ লিখুন...", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mosque_notice_input")
                )
                Button(
                    onClick = {
                        if (noticeDraft.isNotBlank()) {
                            onAddNotice(noticeDraft.trim())
                            noticeDraft = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("mosque_notice_send_btn")
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = "নোটিশ", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
