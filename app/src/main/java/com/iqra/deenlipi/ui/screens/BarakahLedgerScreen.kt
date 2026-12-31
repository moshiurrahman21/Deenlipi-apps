package com.iqra.deenlipi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.BarakahTransactionEntity
import com.iqra.deenlipi.data.InterestPurificationEntity
import com.iqra.deenlipi.data.QarzHasanaEntity
import com.iqra.deenlipi.data.SavingsDepositEntity
import com.iqra.deenlipi.data.SavingsGoalEntity
import com.iqra.deenlipi.services.BarakahService
import com.iqra.deenlipi.services.BarakahSummary
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.ui.components.DeenlipiDatePickerField
import com.iqra.deenlipi.ui.components.SampleDataFeatureBanner
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.MutedText
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SupportAmber
import kotlin.math.roundToInt

/**
 * Clean, user-friendly Barakah Financial Ledger screen integrating:
 * - Halal income / expense / sadaqah budgeting with Israf awareness
 * - Privacy eye toggle & ergonomic 3-second preset entry sheet
 * - Qarz-e-Hasana (interest-free loan) tracking & partial repayment
 * - Instant 2.5% Zakat watch, Sadaqah goals, and interest purification
 */
@Composable
fun BarakahLedgerScreen(
    transactions: List<BarakahTransactionEntity>,
    qarzEntries: List<QarzHasanaEntity>,
    purifications: List<InterestPurificationEntity>,
    savingsGoals: List<SavingsGoalEntity>,
    savingsDeposits: List<SavingsDepositEntity>,
    todayDateKey: String = BengaliFormat.todayDateKey(),
    onOpenDrawer: () -> Unit = {},
    onAddTransaction: (
        type: String,
        title: String,
        categoryTag: String,
        iconEmoji: String,
        amount: Double,
        isUnnecessary: Boolean
    ) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onAddQarzHasana: (personName: String, direction: String, totalAmount: Double, dueDateText: String, note: String) -> Unit,
    onRecordQarzRepayment: (id: String, payAmount: Double) -> Unit,
    onDeleteQarzHasana: (String) -> Unit,
    onAddInterestPurification: (sourceTitle: String, amount: Double) -> Unit,
    onClearAllPendingPurifications: () -> Unit,
    onDeletePurification: (String) -> Unit,
    onSaveSavingsGoal: (id: String?, title: String, targetAmount: Double, deadline: String) -> Unit,
    onAddSavingsDeposit: (goalId: String, amount: Double, note: String) -> Unit,
    onMarkSavingsGoalDonated: (SavingsGoalEntity) -> Unit,
    onDeleteSavingsGoal: (String) -> Unit,
    onOpenBackupSettings: (() -> Unit)? = null,
    hasSampleData: Boolean = false,
    sampleRecordCount: Int = 0,
    onLoadSampleData: () -> Unit = {},
    onClearSampleData: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedMonthKey by rememberSaveable { mutableStateOf(BarakahService.currentMonthKey(todayDateKey)) }
    var isBalanceHidden by rememberSaveable { mutableStateOf(false) }
    var activeSegment by rememberSaveable { mutableIntStateOf(0) } // 0=লেনদেন, 1=করযে হাসানা, 2=যাকাত ও শোধন
    var txFilter by rememberSaveable { mutableStateOf("ALL") } // ALL, INCOME, EXPENSE, SADAQAH

    var showEntryDialog by remember { mutableStateOf(false) }
    var entryInitialType by remember { mutableStateOf(BarakahService.TX_EXPENSE) }
    var showPurifyDialog by remember { mutableStateOf(false) }
    var showSavingsGoalDialog by remember { mutableStateOf(false) }
    var showBackupInfoDialog by remember { mutableStateOf(false) }
    var depositForGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    val monthTransactions = remember(transactions, selectedMonthKey) {
        BarakahService.filterTransactionsByMonth(transactions, selectedMonthKey)
    }
    val summary = remember(transactions, qarzEntries, purifications, selectedMonthKey) {
        BarakahService.computeSummary(
            transactions = transactions,
            qarzEntries = qarzEntries,
            purifications = purifications,
            monthKey = selectedMonthKey
        )
    }

    fun formatMoney(amount: Double): String {
        return if (isBalanceHidden) "৳ •••••" else BengaliFormat.currency(amount)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("barakah_ledger_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        // 1. Quiet Header with Month Stepper, Backup Safety & Privacy Eye
        item {
            BarakahHeaderBar(
                monthLabelBn = BarakahService.formatMonthYearBn(selectedMonthKey),
                isBalanceHidden = isBalanceHidden,
                onOpenDrawer = onOpenDrawer,
                onPrevMonth = { selectedMonthKey = BarakahService.shiftMonthKey(selectedMonthKey, -1) },
                onNextMonth = { selectedMonthKey = BarakahService.shiftMonthKey(selectedMonthKey, 1) },
                onTogglePrivacy = { isBalanceHidden = !isBalanceHidden },
                onBackupClick = { showBackupInfoDialog = true }
            )
        }

        // 2. Signature Deenlipi Emerald & Gold Vault Balance Card
        item {
            BarakahVaultCard(
                summary = summary,
                formatMoney = ::formatMoney
            )
        }

        // 3. Ergonomic 3-Button Thumb-Zone Quick Actions
        item {
            BarakahQuickActionRow(
                onQuickIncome = {
                    entryInitialType = BarakahService.TX_INCOME
                    showEntryDialog = true
                },
                onQuickExpense = {
                    entryInitialType = BarakahService.TX_EXPENSE
                    showEntryDialog = true
                },
                onQuickSadaqah = {
                    entryInitialType = BarakahService.TX_SADAQAH
                    showEntryDialog = true
                }
            )
        }

        // 4. Clean 3-Option Segment Switcher
        item {
            BarakahSegmentSwitcher(
                selectedIndex = activeSegment,
                onSelect = { activeSegment = it }
            )
        }

        val isBarakahEmpty = transactions.isEmpty() &&
            qarzEntries.isEmpty() &&
            purifications.isEmpty() &&
            savingsGoals.isEmpty()
        if (hasSampleData || isBarakahEmpty) {
            item(key = "barakah_sample_data_banner") {
                SampleDataFeatureBanner(
                    feature = SampleDataFeature.BARAKAH,
                    hasSampleData = hasSampleData,
                    isFeatureEmpty = isBarakahEmpty,
                    sampleRecordCount = sampleRecordCount,
                    onLoadSampleData = onLoadSampleData,
                    onClearSampleData = onClearSampleData
                )
            }
        }

        // 5. Segmented Sub-View Content
        when (activeSegment) {
            0 -> {
                item {
                    BarakahRatioCard(summary = summary)
                }
                item {
                    BarakahTransactionFilterRow(
                        selectedFilter = txFilter,
                        onSelectFilter = { txFilter = it }
                    )
                }
                item {
                    val filtered = remember(monthTransactions, txFilter) {
                        if (txFilter == "ALL") monthTransactions
                        else monthTransactions.filter { it.type == txFilter }
                    }
                    UnifiedTransactionListCard(
                        transactions = filtered,
                        formatMoney = ::formatMoney,
                        onDelete = onDeleteTransaction,
                        onEmptyAdd = {
                            entryInitialType = BarakahService.TX_EXPENSE
                            showEntryDialog = true
                        }
                    )
                }
            }

            1 -> {
                item {
                    QarzHasanaSummaryAndAction(
                        receivableRemaining = summary.qarzReceivableRemaining,
                        payableRemaining = summary.qarzPayableRemaining,
                        formatMoney = ::formatMoney,
                        onAddNewQarz = {
                            entryInitialType = "QARZ"
                            showEntryDialog = true
                        }
                    )
                }
                item {
                    QarzHasanaListSection(
                        entries = qarzEntries,
                        formatMoney = ::formatMoney,
                        onRecordRepayment = onRecordQarzRepayment,
                        onDelete = onDeleteQarzHasana
                    )
                }
            }

            else -> {
                item {
                    BarakahZakatWatchCard(formatMoney = ::formatMoney)
                }
                item {
                    InterestPurificationCard(
                        purifications = purifications,
                        pendingAmount = summary.pendingPurificationAmount,
                        formatMoney = ::formatMoney,
                        onAddPurification = { showPurifyDialog = true },
                        onClearAllPending = onClearAllPendingPurifications,
                        onDeleteItem = onDeletePurification
                    )
                }
                item {
                    IntegratedSadaqahGoalsSection(
                        goals = savingsGoals,
                        deposits = savingsDeposits,
                        formatMoney = ::formatMoney,
                        onAddGoal = { showSavingsGoalDialog = true },
                        onDepositClick = { depositForGoal = it },
                        onMarkDonated = onMarkSavingsGoalDonated,
                        onDeleteGoal = onDeleteSavingsGoal
                    )
                }
            }
        }
    }

    if (showEntryDialog) {
        BarakahQuickEntryDialog(
            initialType = entryInitialType,
            onDismiss = { showEntryDialog = false },
            onSaveTransaction = { type, title, tag, icon, amt, isUnnecessary ->
                onAddTransaction(type, title, tag, icon, amt, isUnnecessary)
                showEntryDialog = false
            },
            onSaveQarz = { person, dir, amt, due, note ->
                onAddQarzHasana(person, dir, amt, due, note)
                activeSegment = 1
                showEntryDialog = false
            }
        )
    }

    if (showPurifyDialog) {
        SimplePurificationDialog(
            onDismiss = { showPurifyDialog = false },
            onConfirm = { source, amt ->
                onAddInterestPurification(source, amt)
                showPurifyDialog = false
            }
        )
    }

    if (showSavingsGoalDialog) {
        SimpleSadaqahGoalDialog(
            onDismiss = { showSavingsGoalDialog = false },
            onSave = { title, target, deadline ->
                onSaveSavingsGoal(null, title, target, deadline)
                showSavingsGoalDialog = false
            }
        )
    }

    depositForGoal?.let { goal ->
        SimpleGoalDepositDialog(
            goalTitle = goal.title,
            onDismiss = { depositForGoal = null },
            onConfirm = { amount ->
                onAddSavingsDeposit(goal.id, amount, "")
                depositForGoal = null
            }
        )
    }

    if (showBackupInfoDialog) {
        AlertDialog(
            onDismissRequest = { showBackupInfoDialog = false },
            title = {
                Text(
                    text = "বারাকাহ হিসাব সুরক্ষা ও ব্যাকআপ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "• আপনার সব আয়-ব্যয়, করযে হাসানা, যাকাত ও সদকা সঞ্চয়ের হিসাব কেবল আপনার ফোনের অফলাইন ডেটাবেসে থাকে।",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• অ্যাপ ডিলিট বা আনইনস্টল করলে ফোনের লোকাল ডেটা মুছে যায় (যদি না ফোনে Google Auto Backup চালু থাকে)।",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• ১০০% নিশ্চয়তার জন্য প্রোফাইলের 'ব্যাকআপ ডাউনলোড' দিয়ে একটি JSON ফাইল গুগল ড্রাইভ বা মেমোরিতে সংরক্ষণ করুন—নতুন করে অ্যাপ ইনস্টল করলে ১ ক্লিকেই সব হিসাব ফিরে পাবেন।",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                if (onOpenBackupSettings != null) {
                    Button(onClick = {
                        showBackupInfoDialog = false
                        onOpenBackupSettings()
                    }) {
                        Text("ব্যাকআপ ও রিস্টোরে যান")
                    }
                } else {
                    Button(onClick = { showBackupInfoDialog = false }) {
                        Text("বুঝেছি")
                    }
                }
            },
            dismissButton = {
                if (onOpenBackupSettings != null) {
                    TextButton(onClick = { showBackupInfoDialog = false }) {
                        Text("বন্ধ করুন")
                    }
                }
            }
        )
    }
}

@Composable
private fun BarakahHeaderBar(
    monthLabelBn: String,
    isBalanceHidden: Boolean,
    onOpenDrawer: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTogglePrivacy: () -> Unit,
    onBackupClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "মেনু",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column {
                Text(
                    text = "বারাকাহ",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "হালাল হিসাব ও করযে হাসানা",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    IconButton(onClick = onPrevMonth, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "আগের মাস",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = monthLabelBn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    IconButton(onClick = onNextMonth, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "পরের মাস",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBackupClick)
                    .testTag("barakah_backup_info_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Backup,
                        contentDescription = "ব্যাকআপ ও সুরক্ষা",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onTogglePrivacy)
                    .testTag("barakah_privacy_toggle")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isBalanceHidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (isBalanceHidden) "ব্যালেন্স দেখান" else "ব্যালেন্স লুকান",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BarakahVaultCard(
    summary: BarakahSummary,
    formatMoney: (Double) -> String
) {
    val softGoldText = Color(0xFFE8CA7D)
    val creamText = Color(0xFFF7F4EA)
    val sageLight = Color(0xFFB4E0C2)

    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.42f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("barakah_vault_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(DeepEmerald, Color(0xFF17281F))
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "নিট হালাল ব্যালেন্স",
                        style = MaterialTheme.typography.labelMedium,
                        color = creamText.copy(alpha = 0.85f)
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(50)
                    ) {
                        val sadPctStr = if (summary.sadaqahPercentOfIncome % 1.0 == 0.0) {
                            BengaliFormat.number(summary.sadaqahPercentOfIncome.toInt())
                        } else {
                            BengaliFormat.toBengaliDigits(summary.sadaqahPercentOfIncome.toString())
                        }
                        Text(
                            text = "সদকা $sadPctStr% ✦",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = softGoldText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = formatMoney(summary.netBalance),
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = creamText,
                        modifier = Modifier.testTag("barakah_net_balance")
                    )
                    if (summary.pendingPurificationAmount > 0.0) {
                        Text(
                            text = "শোধন বাকি: ${formatMoney(summary.pendingPurificationAmount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = softGoldText
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "মোট আয়",
                            style = MaterialTheme.typography.labelSmall,
                            color = creamText.copy(alpha = 0.75f)
                        )
                        Text(
                            text = formatMoney(summary.totalIncome),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = sageLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "মোট ব্যয়",
                            style = MaterialTheme.typography.labelSmall,
                            color = creamText.copy(alpha = 0.75f)
                        )
                        Text(
                            text = formatMoney(summary.totalExpense),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = creamText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "দান-সদকা",
                            style = MaterialTheme.typography.labelSmall,
                            color = creamText.copy(alpha = 0.75f)
                        )
                        Text(
                            text = formatMoney(summary.totalSadaqah),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = softGoldText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarakahQuickActionRow(
    onQuickIncome: () -> Unit,
    onQuickExpense: () -> Unit,
    onQuickSadaqah: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onQuickIncome,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("barakah_add_income_btn")
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("আয়", fontWeight = FontWeight.Bold, maxLines = 1)
        }

        Button(
            onClick = onQuickExpense,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1.2f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("barakah_add_expense_btn")
        ) {
            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("ব্যয় লিখুন", fontWeight = FontWeight.Bold, maxLines = 1)
        }

        OutlinedButton(
            onClick = onQuickSadaqah,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("barakah_add_sadaqah_btn")
        ) {
            Text("🤲 সদকা", fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun BarakahSegmentSwitcher(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val tabs = listOf("লেনদেন", "করযে হাসানা", "যাকাত ও শোধন")
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { idx, title ->
                val selected = selectedIndex == idx
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    shadowElevation = if (selected) 1.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(idx) }
                        .testTag("barakah_segment_$idx")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarakahRatioCard(summary: BarakahSummary) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
                Text(
                    text = "খরচের ভারসাম্য (মিতব্যয়িতা)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                val statusLabel = when {
                    summary.totalExpense <= 0.0 && summary.totalSadaqah <= 0.0 -> "হিসাব শুরু করুন"
                    summary.israfRatioPct <= 15 -> "মিতব্যয়ী ভারসাম্য ✓"
                    else -> "অপ্রয়োজনীয় ব্যয় বেশি"
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (summary.israfRatioPct > 15) SupportAmber else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Continuous Multi-Segment Pill Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (summary.needRatioPct > 0) {
                    Box(
                        modifier = Modifier
                            .weight(summary.needRatioPct.toFloat())
                            .height(10.dp)
                            .background(PrimaryGreen)
                    )
                }
                if (summary.sadaqahRatioPct > 0) {
                    Box(
                        modifier = Modifier
                            .weight(summary.sadaqahRatioPct.toFloat())
                            .height(10.dp)
                            .background(SoftGold)
                    )
                }
                if (summary.israfRatioPct > 0) {
                    Box(
                        modifier = Modifier
                            .weight(summary.israfRatioPct.toFloat())
                            .height(10.dp)
                            .background(SupportAmber)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RatioLegendDot(color = PrimaryGreen, label = "প্রয়োজন ${BengaliFormat.number(summary.needRatioPct)}%")
                RatioLegendDot(color = SoftGold, label = "সদকা ${BengaliFormat.number(summary.sadaqahRatioPct)}%")
                RatioLegendDot(color = SupportAmber, label = "অপ্রয়োজনীয় ${BengaliFormat.number(summary.israfRatioPct)}%")
            }
        }
    }
}

@Composable
private fun RatioLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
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
private fun BarakahTransactionFilterRow(
    selectedFilter: String,
    onSelectFilter: (String) -> Unit
) {
    val options = listOf(
        "ALL" to "সব",
        BarakahService.TX_INCOME to "আয়",
        BarakahService.TX_EXPENSE to "ব্যয়",
        BarakahService.TX_SADAQAH to "সদকা"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "সাম্প্রতিক হিসাব",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { (key, label) ->
                val selected = selectedFilter == key
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectFilter(key) }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UnifiedTransactionListCard(
    transactions: List<BarakahTransactionEntity>,
    formatMoney: (Double) -> String,
    onDelete: (String) -> Unit,
    onEmptyAdd: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (transactions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "এই মাসে এখনো কোনো হিসাব লেখা হয়নি",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "বাজার খরচ, বেতন বা সদকা লিখতে নিচের বাটনে ট্যাপ করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onEmptyAdd) {
                    Text("+ প্রথম হিসাব লিখুন", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                transactions.forEachIndexed { idx, tx ->
                    val sign = if (tx.type == BarakahService.TX_INCOME) "+" else "−"
                    val amtColor = when (tx.type) {
                        BarakahService.TX_INCOME -> MaterialTheme.colorScheme.primary
                        BarakahService.TX_SADAQAH -> SoftGold
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (tx.isUnnecessary) MaterialTheme.colorScheme.tertiaryContainer
                                        else MaterialTheme.colorScheme.primaryContainer
                                    )
                            ) {
                                Text(text = tx.iconEmoji, fontSize = 16.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subtitle = if (tx.isUnnecessary) {
                                    "অপ্রয়োজনীয় • ${BengaliFormat.formatReadableDateBn(tx.dateKey)}"
                                } else {
                                    "${tx.categoryTag} • ${BengaliFormat.formatReadableDateBn(tx.dateKey)}"
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (tx.isUnnecessary) SupportAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$sign ${formatMoney(tx.amount)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = amtColor
                            )
                            IconButton(
                                onClick = { onDelete(tx.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "মুছে ফেলুন",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    if (idx < transactions.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}

@Composable
private fun QarzHasanaSummaryAndAction(
    receivableRemaining: Double,
    payableRemaining: Double,
    formatMoney: (Double) -> String,
    onAddNewQarz: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "আমি পাবো (পাওনা)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatMoney(receivableRemaining),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "দিতে হবে (দায়)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatMoney(payableRemaining),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = SoftGold
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onAddNewQarz,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .testTag("barakah_add_qarz_btn")
        ) {
            Text(
                text = "+ নতুন করযে হাসানা (বিনা সুদে ধার) লিখুন",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun QarzHasanaListSection(
    entries: List<QarzHasanaEntity>,
    formatMoney: (Double) -> String,
    onRecordRepayment: (String, Double) -> Unit,
    onDelete: (String) -> Unit
) {
    if (entries.isEmpty()) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "আয়াতুল দাইন (সূরা বাকারা ২:২৮২)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = SoftGold
                )
                Text(
                    text = "কাউকে বিনা সুদে ধার দিলে বা নিলে এখানে লিখে রাখুন — কখনো হিসাব ভুল হবে না।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        entries.forEach { entry ->
            val remaining = (entry.totalAmount - entry.paidAmount).coerceAtLeast(0.0)
            val progress = if (entry.totalAmount <= 0.0) 1f else (entry.paidAmount / entry.totalAmount).toFloat().coerceIn(0f, 1f)
            val isGiven = entry.direction == BarakahService.QARZ_GIVEN

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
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
                                text = entry.personName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (entry.dueDateText.isNotBlank()) {
                                Text(
                                    text = "পরিশোধের সময়: ${entry.dueDateText}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            color = if (isGiven) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (isGiven) "আমি পাবো" else "দিতে হবে",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isGiven) MaterialTheme.colorScheme.primary else SupportAmber,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }

                        IconButton(onClick = { onDelete(entry.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "মুছে ফেলুন",
                                tint = SupportAmber,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = "বাকি: ${formatMoney(remaining)} / মোট: ${formatMoney(entry.totalAmount)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    LinearProgressIndicator(
                        progress = { progress },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )

                    if (remaining > 0.01 && !entry.settled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onRecordRepayment(entry.id, minOf(500.0, remaining)) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 34.dp)
                            ) {
                                Text("+৳৫০০", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onRecordRepayment(entry.id, remaining) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 34.dp)
                            ) {
                                Text("সম্পূর্ণ পরিশোধ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Text(
                            text = "✓ সম্পূর্ণ পরিশোধিত",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarakahZakatWatchCard(formatMoney: (Double) -> String) {
    var cashStr by rememberSaveable { mutableStateOf("") }
    var goldBizStr by rememberSaveable { mutableStateOf("") }
    var debtStr by rememberSaveable { mutableStateOf("") }

    val result = BarakahService.computeZakat(
        cashAndBank = cashStr.toDoubleOrNull() ?: 0.0,
        goldAndBusinessAssets = goldBizStr.toDoubleOrNull() ?: 0.0,
        shortTermDebts = debtStr.toDoubleOrNull() ?: 0.0
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                Column {
                    Text("সহজ যাকাত হিসাব (২.৫%)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "রূপার আনুমানিক নেসাব: ~${BengaliFormat.currency(BarakahService.ESTIMATED_SILVER_NISAB_BDT)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (result.netWealth > 0.0) {
                    Surface(
                        color = if (result.meetsSilverNisabEstimate) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (result.meetsSilverNisabEstimate) "নেসাব পূর্ণ ✓" else "নেসাবের নিচে",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (result.meetsSilverNisabEstimate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cashStr,
                    onValueChange = { cashStr = it },
                    label = { Text("নগদ / ব্যাংক (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = goldBizStr,
                    onValueChange = { goldBizStr = it },
                    label = { Text("সোনা / ব্যবসার মাল") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = debtStr,
                onValueChange = { debtStr = it },
                label = { Text("স্বল্পমেয়াদী ঋণ বাদ (ঐচ্ছিক)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("বার্ষিক প্রদেয় যাকাত (২.৫%)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = formatMoney(result.zakatPayable),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun InterestPurificationCard(
    purifications: List<InterestPurificationEntity>,
    pendingAmount: Double,
    formatMoney: (Double) -> String,
    onAddPurification: () -> Unit,
    onClearAllPending: () -> Unit,
    onDeleteItem: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                Text("অনাকাঙ্ক্ষিত সুদ ও সন্দেহ শোধন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Surface(
                    color = if (pendingAmount > 0.0) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (pendingAmount > 0.0) "বাকি: ${formatMoney(pendingAmount)}" else "শোধিত ✓",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (pendingAmount > 0.0) SupportAmber else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "ব্যাংকের অযাচিত সুদ নিজের ভোগে বা যাকাতে নয় — সওয়াবের নিয়ত ছাড়াই গরিবের কল্যাণে দিয়ে হালাল সম্পদ পবিত্র রাখুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            purifications.take(3).forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${if (item.cleared) "✓ " else "• "}${item.sourceTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (item.cleared) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatMoney(item.amount),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { onDeleteItem(item.id) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "মুছুন", modifier = Modifier.size(14.dp))
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onAddPurification,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+ অংক যোগ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                if (pendingAmount > 0.0) {
                    Button(
                        onClick = onClearAllPending,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("✓ শোধন সম্পন্ন", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun IntegratedSadaqahGoalsSection(
    goals: List<SavingsGoalEntity>,
    deposits: List<SavingsDepositEntity>,
    formatMoney: (Double) -> String,
    onAddGoal: () -> Unit,
    onDepositClick: (SavingsGoalEntity) -> Unit,
    onMarkDonated: (SavingsGoalEntity) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                    Text("সদকা সঞ্চয় লক্ষ্য", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(AppConfig.SADAQAH_DISCLAIMER, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onAddGoal) {
                    Text("+ নতুন লক্ষ্য", fontWeight = FontWeight.Bold)
                }
            }

            if (goals.isEmpty()) {
                Text(
                    text = "প্রতিদিন বা প্রতি সপ্তাহে সামান্য অর্থ সদকার জন্য জমিয়ে রাখার লক্ষ্য সেট করতে পারেন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                goals.forEach { goal ->
                    val savedSum = deposits.filter { it.savingsGoalId == goal.id }.sumOf { it.amount }
                    val progress = if (goal.targetAmount <= 0.0) 0f else (savedSum / goal.targetAmount).toFloat().coerceIn(0f, 1f)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(goal.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "জমা: ${formatMoney(savedSum)} / লক্ষ্য: ${formatMoney(goal.targetAmount)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { onDeleteGoal(goal.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "মুছুন", tint = SupportAmber, modifier = Modifier.size(16.dp))
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        if (!goal.donated) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onDepositClick(goal) },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 34.dp)
                                ) {
                                    Text("জমা দিন", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { onMarkDonated(goal) },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 34.dp)
                                ) {
                                    Text("দান করেছি", fontSize = 12.sp)
                                }
                            }
                        } else {
                            Text("✓ দান সম্পন্ন হয়েছে", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BarakahQuickEntryDialog(
    initialType: String,
    onDismiss: () -> Unit,
    onSaveTransaction: (type: String, title: String, tag: String, icon: String, amount: Double, isUnnecessary: Boolean) -> Unit,
    onSaveQarz: (person: String, direction: String, amount: Double, dueDate: String, note: String) -> Unit
) {
    var selectedType by remember { mutableStateOf(initialType) }
    var amountStr by remember { mutableStateOf("") }
    var noteStr by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🪙") }
    var isUnnecessary by remember { mutableStateOf(false) }
    var qarzDirection by remember { mutableStateOf(BarakahService.QARZ_GIVEN) }
    var qarzDueDate by remember { mutableStateOf("") }

    val types = listOf(
        BarakahService.TX_EXPENSE to "ব্যয়",
        BarakahService.TX_INCOME to "আয়",
        BarakahService.TX_SADAQAH to "সদকা",
        "QARZ" to "করয"
    )
    val presets = remember(selectedType) { BarakahService.presetsForType(selectedType) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("সহজে নতুন হিসাব যোগ করুন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        types.forEach { (key, label) ->
                            val active = selectedType == key
                            Surface(
                                color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable { selectedType = key }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("টাকার পরিমাণ (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "১ ট্যাপে পছন্দ করুন:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = noteStr == preset.labelBn,
                            onClick = {
                                noteStr = preset.labelBn
                                selectedEmoji = preset.iconEmoji
                                if (selectedType == BarakahService.TX_EXPENSE) {
                                    isUnnecessary = preset.isUnnecessaryDefault
                                }
                            },
                            label = { Text("${preset.iconEmoji} ${preset.labelBn}", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = noteStr,
                    onValueChange = { noteStr = it },
                    label = {
                        Text(if (selectedType == "QARZ") "ব্যক্তির নাম" else "সংক্ষিপ্ত বিবরণ (যেমন: বাজার/বেতন)")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedType == BarakahService.TX_EXPENSE) {
                    Surface(
                        color = if (isUnnecessary) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { isUnnecessary = !isUnnecessary }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("অপ্রয়োজনীয় ব্যয় (ইসরাফ)?", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = if (isUnnecessary) "হ্যাঁ" else "না",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isUnnecessary) SupportAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (selectedType == "QARZ") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = qarzDirection == BarakahService.QARZ_GIVEN,
                            onClick = { qarzDirection = BarakahService.QARZ_GIVEN },
                            label = { Text("আমি দিয়েছি (পাবো)") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = qarzDirection == BarakahService.QARZ_TAKEN,
                            onClick = { qarzDirection = BarakahService.QARZ_TAKEN },
                            label = { Text("আমি নিয়েছি (দায়)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    DeenlipiDatePickerField(
                        label = "ফেরতের সম্ভাব্য তারিখ",
                        selectedDateKey = qarzDueDate,
                        onDateSelected = { qarzDueDate = it },
                        optional = true,
                        placeholder = "ক্যালেন্ডার থেকে তারিখ বাছাই করুন",
                        fieldTag = "barakah_qarz_due_date_picker"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (amt <= 0.0) return@Button
                    if (selectedType == "QARZ") {
                        val dueFormattedBn = if (qarzDueDate.isNotBlank()) {
                            BengaliFormat.formatReadableDateBn(qarzDueDate)
                        } else {
                            ""
                        }
                        onSaveQarz(
                            noteStr.ifBlank { "পরিচিতজন" },
                            qarzDirection,
                            amt,
                            dueFormattedBn,
                            ""
                        )
                    } else {
                        val defaultTag = when (selectedType) {
                            BarakahService.TX_INCOME -> "হালাল আয়"
                            BarakahService.TX_SADAQAH -> "সদকা"
                            else -> if (isUnnecessary) "অপ্রয়োজনীয়" else "প্রয়োজন"
                        }
                        val defaultEmoji = when (selectedType) {
                            BarakahService.TX_INCOME -> "💼"
                            BarakahService.TX_SADAQAH -> "🤲"
                            else -> if (isUnnecessary) "☕" else "🛒"
                        }
                        val finalEmoji = if (selectedEmoji == "🪙") defaultEmoji else selectedEmoji
                        onSaveTransaction(
                            selectedType,
                            noteStr.ifBlank { defaultTag },
                            defaultTag,
                            finalEmoji,
                            amt,
                            isUnnecessary
                        )
                    }
                }
            ) {
                Text("সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun SimplePurificationDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double) -> Unit
) {
    var source by remember { mutableStateOf("ব্যাংক সেভিংস সুদ") }
    var amtStr by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("সুদ / সন্দেহ শোধন যোগ করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it },
                    label = { Text("উৎসের বিবরণ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amtStr,
                    onValueChange = { amtStr = it },
                    label = { Text("টাকার পরিমাণ (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amtStr.toDoubleOrNull() ?: 0.0
                if (amt > 0.0) onConfirm(source, amt)
            }) {
                Text("যোগ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun SimpleSadaqahGoalDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var targetStr by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন সদকা সঞ্চয় লক্ষ্য", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("লক্ষ্যের নাম (যেমন: শীতবস্ত্র তহবিল)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { targetStr = it },
                    label = { Text("লক্ষ্যমাত্রা (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                DeenlipiDatePickerField(
                    label = "সম্ভাব্য তারিখ",
                    selectedDateKey = deadline,
                    onDateSelected = { deadline = it },
                    optional = true,
                    placeholder = "তারিখ বাছাই করুন (ঐচ্ছিক)",
                    fieldTag = "barakah_sadaqah_goal_date_picker"
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val t = targetStr.toDoubleOrNull() ?: 0.0
                val formattedDeadline = if (deadline.isNotBlank()) {
                    BengaliFormat.formatReadableDateBn(deadline)
                } else {
                    ""
                }
                if (title.isNotBlank() && t > 0.0) onSave(title.trim(), t, formattedDeadline)
            }) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun SimpleGoalDepositDialog(
    goalTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var amtStr by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$goalTitle — জমা দিন", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = amtStr,
                onValueChange = { amtStr = it },
                label = { Text("টাকার পরিমাণ (৳)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = {
                val a = amtStr.toDoubleOrNull() ?: 0.0
                if (a > 0.0) onConfirm(a)
            }) {
                Text("জমা করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}
