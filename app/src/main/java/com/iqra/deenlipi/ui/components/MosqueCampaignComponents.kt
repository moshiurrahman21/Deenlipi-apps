package com.iqra.deenlipi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.CloudMosqueCampaign
import com.iqra.deenlipi.services.CloudMosqueMember
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold

private val CAMPAIGN_PRAYER_OPTIONS = listOf(
    "fajr" to "ফজর",
    "dhuhr" to "যোহর",
    "asr" to "আসর",
    "maghrib" to "মাগরিব",
    "isha" to "ইশা"
)

fun formatCampaignPrayersBn(prayers: List<String>): String {
    if (prayers.size >= 5) return "সব ৫ ওয়াক্ত"
    val map = CAMPAIGN_PRAYER_OPTIONS.toMap()
    return prayers.mapNotNull { map[it] }.ifEmpty { listOf("ফজর") }.joinToString(" · ")
}

@Composable
fun MosqueCampaignChallengeSection(
    campaigns: List<CloudMosqueCampaign>,
    members: List<CloudMosqueMember>,
    todayDateKey: String,
    isManager: Boolean,
    onOpenCreateDialog: (() -> Unit)? = null,
    onEditCampaign: ((CloudMosqueCampaign) -> Unit)? = null,
    onDeleteCampaign: ((CloudMosqueCampaign) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                Icon(Icons.Default.Flag, contentDescription = null, tint = DeepEmerald, modifier = Modifier.size(17.dp))
                Text(
                    text = "ক্যাম্পেইন",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            if (isManager && onOpenCreateDialog != null) {
                Surface(
                    onClick = onOpenCreateDialog,
                    shape = RoundedCornerShape(99.dp),
                    color = DeepEmerald,
                    modifier = Modifier.testTag("mosque_campaign_create_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = SoftGold, modifier = Modifier.size(14.dp))
                        Text(
                            text = "নতুন চ্যালেঞ্জ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (campaigns.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isManager) "কোনো ক্যাম্পেইন নেই" else "সক্রিয় ক্যাম্পেইন নেই",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else {
            campaigns.take(4).forEach { camp ->
                val participants = if (camp.participantIds.isEmpty()) {
                    members
                } else {
                    val allowed = camp.participantIds.toSet()
                    members.filter { it.uid in allowed }
                }
                val participantPresentToday = participants.count { it.isPresentOn(todayDateKey) }
                val totalParticipants = participants.size.coerceAtLeast(1)
                val todayPct = ((participantPresentToday * 100f) / totalParticipants).toInt().coerceIn(0, 100)
                val prayerLabel = formatCampaignPrayersBn(camp.selectedPrayers)

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.9.dp, SoftGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mosque_campaign_card_${camp.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = camp.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PrimaryGreen.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = prayerLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryGreen,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = "${BengaliFormat.number(participants.size)} জন · ${BengaliFormat.number(camp.targetDays)} দিন · উপস্থিত ${BengaliFormat.number(participantPresentToday)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LinearProgressIndicator(
                            progress = { (todayPct / 100f).coerceIn(0f, 1f) },
                            color = PrimaryGreen,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (camp.rewardSummary.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SoftGold, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = camp.rewardSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepEmerald,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                            if (isManager && (onEditCampaign != null || onDeleteCampaign != null)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    if (onEditCampaign != null) {
                                        IconButton(
                                            onClick = { onEditCampaign(camp) },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .testTag("mosque_campaign_edit_${camp.id}")
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "এডিট", tint = DeepEmerald, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    if (onDeleteCampaign != null) {
                                        IconButton(
                                            onClick = { onDeleteCampaign(camp) },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .testTag("mosque_campaign_delete_${camp.id}")
                                        ) {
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreateMosqueCampaignDialog(
    members: List<CloudMosqueMember>,
    todayDateKey: String,
    editingCampaign: CloudMosqueCampaign? = null,
    onCreate: (
        title: String,
        selectedPrayers: List<String>,
        participantIds: List<String>,
        targetDays: Int,
        rewardSummary: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(editingCampaign) { mutableStateOf(editingCampaign?.title ?: "ফজর ও ইশা ৪০ দিনের জামাত চ্যালেঞ্জ") }
    val selectedPrayers = remember(editingCampaign) {
        mutableStateListOf<String>().apply {
            addAll(editingCampaign?.selectedPrayers?.ifEmpty { listOf("fajr") } ?: listOf("fajr"))
        }
    }
    var includeAllMembers by remember(editingCampaign) { mutableStateOf(editingCampaign?.participantIds.isNullOrEmpty()) }
    val pickedMemberIds = remember(editingCampaign) {
        mutableStateListOf<String>().apply {
            addAll(editingCampaign?.participantIds.orEmpty())
        }
    }
    var targetDaysDraft by remember(editingCampaign) { mutableStateOf((editingCampaign?.targetDays ?: 40).toString()) }
    var rewardDraft by remember(editingCampaign) { mutableStateOf(editingCampaign?.rewardSummary ?: "মসজিদের পক্ষ থেকে বিশেষ সম্মাননা ক্রেস্ট ও বই") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("mosque_campaign_full_page"),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = if (editingCampaign != null) "ক্যাম্পেইন সম্পাদনা করুন" else "নতুন নামাজ ক্যাম্পেইন তৈরি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("mosque_campaign_back_btn")) {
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
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text("চ্যালেঞ্জের নাম") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mosque_campaign_title_input")
                )

                Text(
                    text = "কোন নামাজগুলো যুক্ত থাকবে:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedPrayers.size >= 5,
                        onClick = {
                            if (selectedPrayers.size >= 5) {
                                selectedPrayers.clear()
                                selectedPrayers.add("fajr")
                            } else {
                                selectedPrayers.clear()
                                selectedPrayers.addAll(CAMPAIGN_PRAYER_OPTIONS.map { it.first })
                            }
                        },
                        label = { Text("সব ৫ ওয়াক্ত", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Color.White),
                        modifier = Modifier.testTag("mosque_campaign_prayer_all")
                    )
                    CAMPAIGN_PRAYER_OPTIONS.forEach { (key, labelBn) ->
                        val active = key in selectedPrayers
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active && selectedPrayers.size > 1) {
                                    selectedPrayers.remove(key)
                                } else if (!active) {
                                    selectedPrayers.add(key)
                                }
                            },
                            label = { Text(labelBn, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryGreen, selectedLabelColor = Color.White),
                            modifier = Modifier.testTag("mosque_campaign_prayer_$key")
                        )
                    }
                }

                OutlinedTextField(
                    value = targetDaysDraft,
                    onValueChange = { targetDaysDraft = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("লক্ষ্য দিন (যেমন ৭, ৩০, ৪০)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mosque_campaign_days_input")
                )

                OutlinedTextField(
                    value = rewardDraft,
                    onValueChange = { rewardDraft = it.take(120) },
                    label = { Text("পুরস্কার / উৎসাহ বার্তা") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mosque_campaign_reward_input")
                )

                Text(
                    text = "অংশগ্রহণকারী নির্বাচন:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = includeAllMembers,
                        onClick = { includeAllMembers = true },
                        label = { Text("সব সদস্য (${BengaliFormat.number(members.size)})", style = MaterialTheme.typography.labelSmall) }
                    )
                    FilterChip(
                        selected = !includeAllMembers,
                        onClick = { includeAllMembers = false },
                        label = { Text("নির্দিষ্ট মুসল্লি", style = MaterialTheme.typography.labelSmall) }
                    )
                }

                if (!includeAllMembers && members.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        members.forEach { m ->
                            val picked = m.uid in pickedMemberIds
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    if (picked) pickedMemberIds.remove(m.uid) else pickedMemberIds.add(m.uid)
                                },
                                label = { Text(m.displayName, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        val days = (targetDaysDraft.toIntOrNull() ?: 40).coerceIn(1, 365)
                        val participants = if (includeAllMembers) emptyList() else pickedMemberIds.toList()
                        onCreate(
                            title.trim(),
                            selectedPrayers.toList(),
                            participants,
                            days,
                            rewardDraft.trim()
                        )
                    },
                    enabled = title.isNotBlank() && selectedPrayers.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("mosque_campaign_submit_btn")
                ) {
                    Text(
                        text = if (editingCampaign != null) "পরিবর্তন সেভ করুন" else "ক্যাম্পেইন চালু করুন",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
