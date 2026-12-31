package com.iqra.deenlipi.services

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class MemberQuickDawahEntry(
    val memberId: String,
    val memberName: String,
    val invitedCount: Int = 0,
    val attendedCount: Int = 0,
    val todayTarget: Int = 0,
    val nextDayTarget: Int = 0
)

data class MemberDawahHistoryRow(
    val dateKey: String,
    val todayTarget: Int,
    val invitedCount: Int,
    val attendedCount: Int,
    val nextDayTarget: Int
)

data class DailyDawahLogEntry(
    val campaignId: String,
    val dateKey: String,
    val targetCount: Int = 5,
    val totalInvitedCount: Int = 0,
    val totalAttendedCount: Int = 0,
    val memberEntries: List<MemberQuickDawahEntry> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Lightweight, 100% offline Daily Dawah & Per-Member Quick Dawah Tracker for Rijalul Fajr:
 * - No heavy card or contact form required.
 * - Quickly tracks per-day Dawah Target (লক্ষ্য), Total Invited (দাওয়াত দিয়েছে),
 *   Total Attended (এসেছে), and per-member quick Dawah tallies with full date history.
 * - Stored in SharedPreferences JSON so Room DB version remains strictly untouched (v22).
 */
object RijalulDailyDawahLogService {

    private const val PREFS_NAME = "deenlipi_rijalul_daily_dawah_prefs"
    private const val KEY_LOGS_JSON = "daily_dawah_logs_v1"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun loadAllLogs(context: Context): MutableList<DailyDawahLogEntry> {
        val raw = prefs(context).getString(KEY_LOGS_JSON, null).orEmpty()
        if (raw.isBlank()) return mutableListOf()
        return parseLogsJson(raw).toMutableList()
    }

    private fun persistAllLogs(context: Context, logs: List<DailyDawahLogEntry>) {
        // Keep last 120 campaign-day entries cleanly bounded
        val trimmed = logs
            .sortedByDescending { it.dateKey }
            .take(120)
        prefs(context).edit()
            .putString(KEY_LOGS_JSON, serializeLogsJson(trimmed))
            .apply()
    }

    fun getLogForDate(
        context: Context,
        campaignId: String,
        dateKey: String,
        defaultTarget: Int = 5
    ): DailyDawahLogEntry {
        val existing = loadAllLogs(context).firstOrNull {
            it.campaignId == campaignId && it.dateKey == dateKey
        }
        return existing ?: DailyDawahLogEntry(
            campaignId = campaignId,
            dateKey = dateKey,
            targetCount = defaultTarget.coerceAtLeast(1)
        )
    }

    fun getHistory(
        context: Context,
        campaignId: String,
        limit: Int = 30
    ): List<DailyDawahLogEntry> {
        return loadAllLogs(context)
            .filter { it.campaignId == campaignId }
            .sortedByDescending { it.dateKey }
            .take(limit)
    }

    fun saveDailySummary(
        context: Context,
        campaignId: String,
        dateKey: String,
        targetCount: Int,
        totalInvitedCount: Int,
        totalAttendedCount: Int
    ): DailyDawahLogEntry {
        val all = loadAllLogs(context)
        val idx = all.indexOfFirst { it.campaignId == campaignId && it.dateKey == dateKey }
        val existingMembers = if (idx >= 0) all[idx].memberEntries else emptyList()
        val updated = DailyDawahLogEntry(
            campaignId = campaignId,
            dateKey = dateKey,
            targetCount = targetCount.coerceAtLeast(0),
            totalInvitedCount = totalInvitedCount.coerceAtLeast(0),
            totalAttendedCount = totalAttendedCount.coerceAtLeast(0),
            memberEntries = existingMembers,
            updatedAt = System.currentTimeMillis()
        )
        if (idx >= 0) all[idx] = updated else all.add(updated)
        persistAllLogs(context, all)
        return updated
    }

    fun recordMemberQuickDawah(
        context: Context,
        campaignId: String,
        dateKey: String,
        memberId: String,
        memberName: String,
        addInvited: Int,
        addAttended: Int,
        defaultTarget: Int = 5
    ): DailyDawahLogEntry {
        val all = loadAllLogs(context)
        val idx = all.indexOfFirst { it.campaignId == campaignId && it.dateKey == dateKey }
        val current = if (idx >= 0) all[idx] else DailyDawahLogEntry(
            campaignId = campaignId,
            dateKey = dateKey,
            targetCount = defaultTarget.coerceAtLeast(1)
        )

        val members = current.memberEntries.toMutableList()
        val mIdx = members.indexOfFirst {
            (memberId.isNotBlank() && it.memberId == memberId) ||
                it.memberName.equals(memberName.trim(), ignoreCase = true)
        }
        val cleanName = memberName.trim().ifBlank { "সদস্য" }
        val safeAddInvited = addInvited.coerceAtLeast(0)
        val safeAddAttended = addAttended.coerceAtLeast(0)

        if (mIdx >= 0) {
            val prev = members[mIdx]
            members[mIdx] = prev.copy(
                memberName = cleanName,
                invitedCount = (prev.invitedCount + safeAddInvited).coerceAtLeast(0),
                attendedCount = (prev.attendedCount + safeAddAttended).coerceAtLeast(0)
            )
        } else {
            members.add(
                MemberQuickDawahEntry(
                    memberId = memberId.ifBlank { "manual_${System.currentTimeMillis()}" },
                    memberName = cleanName,
                    invitedCount = safeAddInvited,
                    attendedCount = safeAddAttended
                )
            )
        }

        val memberInvitedSum = members.sumOf { it.invitedCount }
        val memberAttendedSum = members.sumOf { it.attendedCount }

        val updated = current.copy(
            totalInvitedCount = maxOf(current.totalInvitedCount + safeAddInvited, memberInvitedSum),
            totalAttendedCount = maxOf(current.totalAttendedCount + safeAddAttended, memberAttendedSum),
            memberEntries = members,
            updatedAt = System.currentTimeMillis()
        )
        if (idx >= 0) all[idx] = updated else all.add(updated)
        persistAllLogs(context, all)
        return updated
    }

    fun getMemberTotalQuickInvited(
        context: Context,
        campaignId: String,
        memberId: String
    ): Int {
        if (memberId.isBlank()) return 0
        return loadAllLogs(context)
            .filter { it.campaignId == campaignId }
            .sumOf { log ->
                log.memberEntries.filter { it.memberId == memberId }.sumOf { it.invitedCount }
            }
    }

    fun saveMemberDailyDawahDetail(
        context: Context,
        campaignId: String,
        dateKey: String,
        memberId: String,
        memberName: String,
        todayTarget: Int,
        invitedCount: Int,
        attendedCount: Int,
        nextDayTarget: Int,
        defaultCampaignTarget: Int = 5
    ): DailyDawahLogEntry {
        val all = loadAllLogs(context)
        val idx = all.indexOfFirst { it.campaignId == campaignId && it.dateKey == dateKey }
        val current = if (idx >= 0) all[idx] else DailyDawahLogEntry(
            campaignId = campaignId,
            dateKey = dateKey,
            targetCount = defaultCampaignTarget.coerceAtLeast(1)
        )
        val members = current.memberEntries.toMutableList()
        val mIdx = members.indexOfFirst {
            (memberId.isNotBlank() && it.memberId == memberId) ||
                it.memberName.equals(memberName.trim(), ignoreCase = true)
        }
        val entry = MemberQuickDawahEntry(
            memberId = memberId.ifBlank { "manual_${System.currentTimeMillis()}" },
            memberName = memberName.trim().ifBlank { "সদস্য" },
            invitedCount = invitedCount.coerceAtLeast(0),
            attendedCount = attendedCount.coerceAtLeast(0),
            todayTarget = todayTarget.coerceAtLeast(0),
            nextDayTarget = nextDayTarget.coerceAtLeast(0)
        )
        if (mIdx >= 0) members[mIdx] = entry else members.add(entry)
        val updated = current.copy(
            totalInvitedCount = members.sumOf { it.invitedCount },
            totalAttendedCount = members.sumOf { it.attendedCount },
            memberEntries = members,
            updatedAt = System.currentTimeMillis()
        )
        if (idx >= 0) all[idx] = updated else all.add(updated)
        persistAllLogs(context, all)
        return updated
    }

    fun getMemberDawahHistory(
        context: Context,
        campaignId: String,
        memberId: String,
        limit: Int = 30
    ): List<MemberDawahHistoryRow> {
        if (memberId.isBlank()) return emptyList()
        return loadAllLogs(context)
            .filter { it.campaignId == campaignId }
            .sortedByDescending { it.dateKey }
            .mapNotNull { log ->
                val m = log.memberEntries.firstOrNull { it.memberId == memberId } ?: return@mapNotNull null
                MemberDawahHistoryRow(
                    dateKey = log.dateKey,
                    todayTarget = m.todayTarget,
                    invitedCount = m.invitedCount,
                    attendedCount = m.attendedCount,
                    nextDayTarget = m.nextDayTarget
                )
            }
            .take(limit)
    }

    internal fun serializeLogsJson(logs: List<DailyDawahLogEntry>): String {
        val arr = JSONArray()
        logs.forEach { log ->
            val obj = JSONObject().apply {
                put("campaignId", log.campaignId)
                put("dateKey", log.dateKey)
                put("targetCount", log.targetCount)
                put("totalInvitedCount", log.totalInvitedCount)
                put("totalAttendedCount", log.totalAttendedCount)
                put("updatedAt", log.updatedAt)
                val mArr = JSONArray()
                log.memberEntries.forEach { m ->
                    mArr.put(
                        JSONObject().apply {
                            put("memberId", m.memberId)
                            put("memberName", m.memberName)
                            put("invitedCount", m.invitedCount)
                            put("attendedCount", m.attendedCount)
                            put("todayTarget", m.todayTarget)
                            put("nextDayTarget", m.nextDayTarget)
                        }
                    )
                }
                put("memberEntries", mArr)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    internal fun parseLogsJson(raw: String): List<DailyDawahLogEntry> {
        return runCatching {
            val arr = JSONArray(raw)
            val result = mutableListOf<DailyDawahLogEntry>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val mArr = obj.optJSONArray("memberEntries")
                val members = mutableListOf<MemberQuickDawahEntry>()
                if (mArr != null) {
                    for (j in 0 until mArr.length()) {
                        val mo = mArr.optJSONObject(j) ?: continue
                        members.add(
                            MemberQuickDawahEntry(
                                memberId = mo.optString("memberId", ""),
                                memberName = mo.optString("memberName", ""),
                                invitedCount = mo.optInt("invitedCount", 0),
                                attendedCount = mo.optInt("attendedCount", 0),
                                todayTarget = mo.optInt("todayTarget", 0),
                                nextDayTarget = mo.optInt("nextDayTarget", 0)
                            )
                        )
                    }
                }
                result.add(
                    DailyDawahLogEntry(
                        campaignId = obj.optString("campaignId", ""),
                        dateKey = obj.optString("dateKey", ""),
                        targetCount = obj.optInt("targetCount", 5),
                        totalInvitedCount = obj.optInt("totalInvitedCount", 0),
                        totalAttendedCount = obj.optInt("totalAttendedCount", 0),
                        memberEntries = members,
                        updatedAt = obj.optLong("updatedAt", 0L)
                    )
                )
            }
            result
        }.getOrDefault(emptyList())
    }

    fun clearForTest(context: Context) {
        prefs(context).edit().clear().commit()
    }
}
