package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.BarakahTransactionEntity
import com.iqra.deenlipi.data.InterestPurificationEntity
import com.iqra.deenlipi.data.QarzHasanaEntity
import kotlin.math.roundToInt

data class BarakahPresetOption(
    val labelBn: String,
    val iconEmoji: String,
    val isUnnecessaryDefault: Boolean = false
)

data class BarakahSummary(
    val netBalance: Double,
    val totalIncome: Double,
    val totalExpense: Double,
    val necessaryExpense: Double,
    val unnecessaryExpense: Double,
    val totalSadaqah: Double,
    val sadaqahPercentOfIncome: Double,
    val needRatioPct: Int,
    val sadaqahRatioPct: Int,
    val israfRatioPct: Int,
    val qarzReceivableRemaining: Double,
    val qarzPayableRemaining: Double,
    val pendingPurificationAmount: Double
)

data class BarakahZakatResult(
    val netWealth: Double,
    val zakatPayable: Double,
    val meetsSilverNisabEstimate: Boolean
)

/**
 * Domain service for Barakah Ledger: halal budgeting, Qarz-e-Hasana tracking,
 * Hijri-aware Zakat estimation, and doubtful income / bank interest purification.
 */
object BarakahService {
    const val TX_INCOME = "INCOME"
    const val TX_EXPENSE = "EXPENSE"
    const val TX_SADAQAH = "SADAQAH"

    const val QARZ_GIVEN = "GIVEN"
    const val QARZ_TAKEN = "TAKEN"

    // Reference silver Nisab benchmark (~595g in BDT; users verify local market value)
    const val ESTIMATED_SILVER_NISAB_BDT = 95_000.0

    val expensePresets: List<BarakahPresetOption> = listOf(
        BarakahPresetOption("বাজার-সদাই", "🛒"),
        BarakahPresetOption("বাসা ভাড়া ও বিল", "🏠"),
        BarakahPresetOption("যাতায়াত", "🚌"),
        BarakahPresetOption("চিকিৎসা", "💊"),
        BarakahPresetOption("পরিবার ও হক", "👪"),
        BarakahPresetOption("বাইরের নাস্তা", "☕", isUnnecessaryDefault = true)
    )

    val incomePresets: List<BarakahPresetOption> = listOf(
        BarakahPresetOption("মাসিক বেতন", "💼"),
        BarakahPresetOption("ব্যবসার মুনাফা", "🏪"),
        BarakahPresetOption("ফ্রিল্যান্সিং", "💻"),
        BarakahPresetOption("হাদিয়া বা বোনাস", "🎁")
    )

    val sadaqahPresets: List<BarakahPresetOption> = listOf(
        BarakahPresetOption("মসজিদ দান", "🕌"),
        BarakahPresetOption("এতিম ও গরিব সহায়তা", "🤲"),
        BarakahPresetOption("আত্মীয়স্বজনের সাহায্য", "💚"),
        BarakahPresetOption("শীতবস্ত্র / দাওয়াহ তহবিল", "❄️")
    )

    val qarzPresets: List<BarakahPresetOption> = listOf(
        BarakahPresetOption("সহকর্মী", "🤝"),
        BarakahPresetOption("বন্ধু বা প্রতিবেশী", "🤝"),
        BarakahPresetOption("আত্মীয়স্বজন", "🤝")
    )

    fun presetsForType(typeKey: String): List<BarakahPresetOption> = when (typeKey) {
        TX_INCOME -> incomePresets
        TX_SADAQAH -> sadaqahPresets
        "QARZ" -> qarzPresets
        else -> expensePresets
    }

    fun currentMonthKey(todayDateKey: String = BengaliFormat.todayDateKey()): String {
        return if (todayDateKey.length >= 7) todayDateKey.substring(0, 7) else "2026-01"
    }

    fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
        val parts = monthKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 1
        var totalMonths = y * 12 + (m - 1) + deltaMonths
        if (totalMonths < 0) totalMonths = 0
        val newY = totalMonths / 12
        val newM = (totalMonths % 12) + 1
        return String.format(java.util.Locale.US, "%04d-%02d", newY, newM)
    }

    fun formatMonthYearBn(monthKey: String): String {
        val parts = monthKey.split("-")
        val y = parts.getOrNull(0) ?: ""
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 1
        val monthNames = listOf(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
        )
        val name = monthNames.getOrElse((m - 1).coerceIn(0, 11)) { "" }
        return if (y.isNotBlank()) "$name ${BengaliFormat.toBengaliDigits(y)}" else name
    }

    fun filterTransactionsByMonth(
        transactions: List<BarakahTransactionEntity>,
        monthKey: String?
    ): List<BarakahTransactionEntity> {
        if (monthKey.isNullOrBlank()) return transactions
        return transactions.filter { it.dateKey.startsWith(monthKey) }
    }

    fun computeSummary(
        transactions: List<BarakahTransactionEntity>,
        qarzEntries: List<QarzHasanaEntity>,
        purifications: List<InterestPurificationEntity>,
        monthKey: String? = null
    ): BarakahSummary {
        val scoped = filterTransactionsByMonth(transactions, monthKey)
        var income = 0.0
        var totalExp = 0.0
        var necessaryExp = 0.0
        var unnecessaryExp = 0.0
        var sadaqah = 0.0

        for (tx in scoped) {
            when (tx.type) {
                TX_INCOME -> income += tx.amount
                TX_EXPENSE -> {
                    totalExp += tx.amount
                    if (tx.isUnnecessary) unnecessaryExp += tx.amount else necessaryExp += tx.amount
                }
                TX_SADAQAH -> sadaqah += tx.amount
            }
        }

        val netBalance = (income - totalExp - sadaqah).coerceAtLeast(0.0)
        val sadaqahPctIncome = if (income > 0.0) ((sadaqah / income) * 1000.0).roundToInt() / 10.0 else 0.0

        val totalOut = (necessaryExp + sadaqah + unnecessaryExp)
        val (needPct, sadPct, israfPct) = if (totalOut <= 0.0) {
            Triple(0, 0, 0)
        } else {
            val n = ((necessaryExp / totalOut) * 100.0).roundToInt().coerceIn(0, 100)
            val s = ((sadaqah / totalOut) * 100.0).roundToInt().coerceIn(0, 100 - n)
            val i = (100 - n - s).coerceAtLeast(0)
            Triple(n, s, i)
        }

        var receivable = 0.0
        var payable = 0.0
        for (q in qarzEntries) {
            val rem = (q.totalAmount - q.paidAmount).coerceAtLeast(0.0)
            if (q.direction == QARZ_GIVEN) receivable += rem else payable += rem
        }

        val pendingPurify = purifications
            .filter { !it.cleared }
            .sumOf { it.amount }

        return BarakahSummary(
            netBalance = netBalance,
            totalIncome = income,
            totalExpense = totalExp,
            necessaryExpense = necessaryExp,
            unnecessaryExpense = unnecessaryExp,
            totalSadaqah = sadaqah,
            sadaqahPercentOfIncome = sadaqahPctIncome,
            needRatioPct = needPct,
            sadaqahRatioPct = sadPct,
            israfRatioPct = israfPct,
            qarzReceivableRemaining = receivable,
            qarzPayableRemaining = payable,
            pendingPurificationAmount = pendingPurify
        )
    }

    fun computeZakat(
        cashAndBank: Double,
        goldAndBusinessAssets: Double,
        shortTermDebts: Double = 0.0
    ): BarakahZakatResult {
        val net = (cashAndBank.coerceAtLeast(0.0) +
            goldAndBusinessAssets.coerceAtLeast(0.0) -
            shortTermDebts.coerceAtLeast(0.0)).coerceAtLeast(0.0)
        val zakat = net * 0.025
        return BarakahZakatResult(
            netWealth = net,
            zakatPayable = zakat,
            meetsSilverNisabEstimate = net >= ESTIMATED_SILVER_NISAB_BDT
        )
    }
}
