package com.iqra.deenlipi.services

import android.content.Context
import com.iqra.deenlipi.config.BengaliFormat
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class MosqueCommunityProfile(
    val mosqueName: String = "মহল্লা জামে মসজিদ",
    val district: String = "ফরিদপুর",
    val joinCode: String = "RF-40",
    val fajrJamaatTime: String = "৫:১৫",
    val role: String = ROLE_IMAM
) {
    companion object {
        const val ROLE_IMAM = "IMAM"
        const val ROLE_MUSALLI = "MUSALLI"
    }
}

data class MosqueNoticeItem(
    val id: String = UUID.randomUUID().toString(),
    val authorLabel: String,
    val message: String,
    val dateLabel: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class MosqueStandingItem(
    val name: String,
    val area: String,
    val presentToday: Int,
    val registeredCount: Int,
    val consistencyPct: Int,
    val isCurrentMosque: Boolean = false
)

/**
 * Local-first, privacy-safe Mosque Community Hub persistence (SharedPreferences JSON, zero DB migration).
 * Structured for seamless drop-in sync with Firebase Firestore + FCM once google-services.json is configured.
 */
object MosqueCommunityService {

    private const val PREFS_NAME = "deenlipi_mosque_community_v1"
    private const val KEY_MOSQUE_NAME = "mosque_name"
    private const val KEY_DISTRICT = "district"
    private const val KEY_JOIN_CODE = "join_code"
    private const val KEY_JAMAAT_TIME = "fajr_jamaat_time"
    private const val KEY_ROLE = "user_role"
    private const val KEY_NOTICES_JSON = "notices_json"

    fun getProfile(context: Context, fallbackMosque: String = ""): MosqueCommunityProfile {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedMosque = prefs.getString(KEY_MOSQUE_NAME, "")?.trim().orEmpty()
        val effectiveMosque = savedMosque.ifBlank {
            RijalulFajrPhotoCardService.getSavedMosqueName(context, fallbackMosque)
        }
        val savedCode = prefs.getString(KEY_JOIN_CODE, "")?.trim().orEmpty()
        val code = savedCode.ifBlank { generateJoinCode(effectiveMosque) }
        val savedJamaat = prefs.getString(KEY_JAMAAT_TIME, "")?.trim().orEmpty()
            .ifBlank { RijalulFajrPhotoCardService.getSavedFajrTime(context, "৫:১৫") }
        return MosqueCommunityProfile(
            mosqueName = effectiveMosque,
            district = prefs.getString(KEY_DISTRICT, "ফরিদপুর")?.trim().orEmpty().ifBlank { "ফরিদপুর" },
            joinCode = code,
            fajrJamaatTime = savedJamaat.ifBlank { "৫:১৫" },
            role = prefs.getString(KEY_ROLE, MosqueCommunityProfile.ROLE_IMAM)
                ?: MosqueCommunityProfile.ROLE_IMAM
        )
    }

    fun saveProfile(context: Context, profile: MosqueCommunityProfile): MosqueCommunityProfile {
        val cleanName = profile.mosqueName.trim().ifBlank { "মহল্লা জামে মসজিদ" }
        val cleanCode = profile.joinCode.trim().uppercase().take(12).ifBlank { generateJoinCode(cleanName) }
        val cleanJamaat = profile.fajrJamaatTime.trim().ifBlank { "৫:১৫" }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MOSQUE_NAME, cleanName)
            .putString(KEY_DISTRICT, profile.district.trim().ifBlank { "ফরিদপুর" })
            .putString(KEY_JOIN_CODE, cleanCode)
            .putString(KEY_JAMAAT_TIME, cleanJamaat)
            .putString(KEY_ROLE, profile.role)
            .apply()
        RijalulFajrPhotoCardService.saveMosqueName(context, cleanName)
        RijalulFajrPhotoCardService.saveFajrTime(context, cleanJamaat)
        return getProfile(context, cleanName)
    }

    fun generateJoinCode(mosqueName: String): String {
        val letters = mosqueName.filter { it in 'A'..'Z' || it in 'a'..'z' }.uppercase().take(3)
        val prefix = letters.ifBlank { "RF" }
        val suffix = ((mosqueName.hashCode() and 0x7FFF) % 89) + 10
        return "$prefix-$suffix"
    }

    fun getNotices(context: Context): List<MosqueNoticeItem> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_NOTICES_JSON, "")
            .orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val msg = o.optString("message", "").trim()
                    if (msg.isNotBlank()) {
                        add(
                            MosqueNoticeItem(
                                id = o.optString("id", UUID.randomUUID().toString()),
                                authorLabel = o.optString("authorLabel", "ইমাম / প্রতিনিধি"),
                                message = msg,
                                dateLabel = o.optString("dateLabel", BengaliFormat.todayDateKey()),
                                createdAt = o.optLong("createdAt", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }.sortedByDescending { it.createdAt }
        }.getOrDefault(emptyList())
    }

    fun addNotice(
        context: Context,
        message: String,
        authorLabel: String = "ইমাম / প্রতিনিধি",
        dateLabel: String = BengaliFormat.todayDateKey()
    ): List<MosqueNoticeItem> {
        val clean = message.trim()
        if (clean.isBlank()) return getNotices(context)
        val updated = (listOf(
            MosqueNoticeItem(
                authorLabel = authorLabel.trim().ifBlank { "ইমাম / প্রতিনিধি" },
                message = clean,
                dateLabel = dateLabel
            )
        ) + getNotices(context)).take(20)
        persistNotices(context, updated)
        return updated
    }

    fun deleteNotice(context: Context, id: String): List<MosqueNoticeItem> {
        val updated = getNotices(context).filterNot { it.id == id }
        persistNotices(context, updated)
        return updated
    }

    private fun persistNotices(context: Context, notices: List<MosqueNoticeItem>) {
        val arr = JSONArray()
        notices.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("authorLabel", n.authorLabel)
                    put("message", n.message)
                    put("dateLabel", n.dateLabel)
                    put("createdAt", n.createdAt)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NOTICES_JSON, arr.toString())
            .apply()
    }

    fun computeMosqueConsistencyPct(presentToday: Int, totalMembers: Int, avgStreakDays: Double): Int {
        if (totalMembers <= 0) return 0
        val turnoutRatio = (presentToday.toDouble() / totalMembers.toDouble()).coerceIn(0.0, 1.0)
        val streakRatio = (avgStreakDays / 40.0).coerceIn(0.0, 1.0)
        return ((turnoutRatio * 0.65 + streakRatio * 0.35) * 100.0).toInt().coerceIn(0, 100)
    }

    /**
     * Multi-factor fair Mosque Ranking Score (0.0 .. 100.0):
     * 1) Active attendance volume (0..45 pts, log-scaled): rewards large active jamaats (e.g., 300/500 beats 5/5).
     * 2) Smoothed turnout rate (0..30 pts): present / (totalMembers + 8) prevents tiny 2/3 mosques from inflating 100%.
     * 3) Confidence-weighted consistency (0..25 pts): consistencyPct * (totalMembers / (totalMembers + 6)).
     */
    fun computeMosqueRankingScore(presentToday: Int, totalMembers: Int, consistencyPct: Int): Double {
        val safePresent = presentToday.coerceAtLeast(0)
        val safeTotal = totalMembers.coerceAtLeast(safePresent).coerceAtLeast(0)
        if (safePresent == 0 || safeTotal == 0) return 0.0
        val volumePts = (kotlin.math.ln(1.0 + safePresent) / kotlin.math.ln(1.0 + 300.0)).coerceIn(0.0, 1.0) * 45.0
        val smoothedTurnoutPts = (safePresent.toDouble() / (safeTotal.toDouble() + 8.0)).coerceIn(0.0, 1.0) * 30.0
        val memberConfidence = (safeTotal.toDouble() / (safeTotal.toDouble() + 6.0)).coerceIn(0.0, 1.0)
        val consistencyPts = (consistencyPct.coerceIn(0, 100) / 100.0) * memberConfidence * 25.0
        return ((volumePts + smoothedTurnoutPts + consistencyPts) * 10.0).toInt() / 10.0
    }

    fun buildWhatsAppNoticeMessage(profile: MosqueCommunityProfile, noticeText: String): String {
        return buildString {
            appendLine("🕌 ${profile.mosqueName}")
            appendLine("⏰ ফজর জামাত: ${profile.fajrJamaatTime}")
            appendLine()
            appendLine(noticeText.trim())
            appendLine()
            append("— দ্বীনলিপি · রিজালুল ফজর (কোড: ${profile.joinCode})")
        }.trim()
    }

    fun buildInviteText(profile: MosqueCommunityProfile): String {
        return buildString {
            appendLine("🌅 রিজালুল ফজর — ${profile.mosqueName}")
            appendLine("ফজর জামাত: ভোর ${profile.fajrJamaatTime}")
            appendLine("মসজিদ কোড: ${profile.joinCode}")
            append("দ্বীনলিপি অ্যাপে আমাদের মসজিদের ফজর জামাতে যুক্ত হোন।")
        }.trim()
    }
}
