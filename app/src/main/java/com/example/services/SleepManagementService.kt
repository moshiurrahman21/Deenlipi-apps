package com.example.services

import android.content.Context
import android.util.Log
import com.example.config.BengaliFormat
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.Locale

data class SleepSessionLog(
    val dateKey: String, // YYYY-MM-DD
    val bedtime24: String, // e.g. "22:30"
    val wakeTime24: String, // e.g. "04:45"
    val durationMinutes: Int,
    val completedSunnahs: List<String> = emptyList(),
    val notes: String? = null,
    val recordedAtMillis: Long = System.currentTimeMillis()
) {
    val durationFormattedBn: String
        get() {
            val hours = durationMinutes / 60
            val minutes = durationMinutes % 60
            return if (hours > 0) {
                "${BengaliFormat.number(hours)} ঘণ্টা ${BengaliFormat.number(minutes)} মিনিট"
            } else {
                "${BengaliFormat.number(minutes)} মিনিট"
            }
        }

    val bedtimeBn: String
        get() = BengaliFormat.formatTime24ToBn12(bedtime24)

    val wakeTimeBn: String
        get() = BengaliFormat.formatTime24ToBn12(wakeTime24)
}

data class SunnahSleepPrinciple(
    val id: String,
    val titleBn: String,
    val descriptionBn: String,
    val hadithSourceBn: String
)

object SleepManagementService {
    private const val TAG = "SleepManagementService"
    private const val PREFS_NAME = "dinlipi_sleep_mgmt_prefs"
    private const val KEY_SLEEP_LOGS_JSON = "sleep_logs_json"

    // Grounding disclaimer: transparently explains this is schedule & behavioral tracking, no fake EEG claims
    const val SLEEP_CYCLE_DISCLAIMER_BN =
        "দিনলিপি কোনো বাহ্যিক হার্ডওয়্যার বা পরিধানযোগ্য সেন্সর ছাড়া ইইজি (EEG) বা গভীর ঘুমের ভুয়া দাবি করে না। এটি আপনার শয়ন ও জাগরণের সময়, মোট পরিমাপ এবং রাসূলুল্লাহ (সা.)-এর সুন্নাহ ঘুমের অভ্যাসের সহীহ পথনির্দেশনা।"

    val verifiedSunnahSleepPrinciples: List<SunnahSleepPrinciple> = listOf(
        SunnahSleepPrinciple(
            id = "early_sleep_after_isha",
            titleBn = "ইশার পর অহেতুক আড্ডা না দিয়ে দ্রুত ঘুমানো",
            descriptionBn = "রাসূলুল্লাহ (সা.) ইশার পূর্বে ঘুমানো এবং ইশার পর অযথা কথাবার্তা বলা অপছন্দ করতেন।",
            hadithSourceBn = "সহীহ বুখারী: ৫৬৮, সহীহ মুসলিম: ৬৪৭"
        ),
        SunnahSleepPrinciple(
            id = "wudu_before_sleep",
            titleBn = "ঘুমানোর পূর্বে উত্তমরূপে অজু করা",
            descriptionBn = "যখন তুমি ঘুমাতে যাবে তখন নামাজের অজুর মতো পূর্ণ অজু করে নেবে।",
            hadithSourceBn = "সহীহ বুখারী: ২৪৭, সহীহ মুসলিম: ২৭১০"
        ),
        SunnahSleepPrinciple(
            id = "dust_bed",
            titleBn = "বিছানায় যাওয়ার পর তা তিনবার ঝেড়ে নেওয়া",
            descriptionBn = "বিছানায় শোয়ার পূর্বে চাদর বা কাপড় দিয়ে বিছানা তিনবার ঝেড়ে নেওয়ার নির্দেশ দিয়েছেন।",
            hadithSourceBn = "সহীহ বুখারী: ৬৩২০, সহীহ মুসলিম: ২৭১৪"
        ),
        SunnahSleepPrinciple(
            id = "right_side_posture",
            titleBn = "ডান কাতে শোয়া ও ডান হাত ডান গালের নিচে রাখা",
            descriptionBn = "রাসূলুল্লাহ (সা.) ডান কাতে শুয়ে ডান হাত গালের নিচে রাখতেন।",
            hadithSourceBn = "সহীহ বুখারী: ৬৩১৪, সহীহ মুসলিম: ২৭১১"
        ),
        SunnahSleepPrinciple(
            id = "surah_mulk_and_three_quls",
            titleBn = "সূরা আল-মুলক ও তিন কুল পাঠ করে শরীরে ফুঁ দেওয়া",
            descriptionBn = "রাসূলুল্লাহ (সা.) প্রতি রাতে দুই হাত একত্রিত করে সূরা ইখলাস, ফালাক ও নাস পড়ে সারা শরীরে হাত বুলিয়ে নিতেন এবং সূরা মুলক পাঠ করতেন।",
            hadithSourceBn = "সহীহ বুখারী: ৫০১৭, তিরমিযী: ২৮৯১"
        ),
        SunnahSleepPrinciple(
            id = "sleep_dua",
            titleBn = "ঘুমানোর মাসনূন দুআ পাঠ করা",
            descriptionBn = "উচ্চারণ: 'বিসমিকা আল্লাহুম্মা আমুতু ওয়া আহয়া' (হে আল্লাহ! আপনারই নামে আমি মারা যাই এবং জীবিত হই)।",
            hadithSourceBn = "সহীহ বুখারী: ৬৩২৪, সহীহ মুসলিম: ২৭১১"
        )
    )

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, SleepSessionLog::class.java)
    private val adapter = moshi.adapter<List<SleepSessionLog>>(listType)

    fun calculateDurationMinutes(bedtime24: String, wakeTime24: String): Int {
        val bedParts = bedtime24.split(":")
        val wakeParts = wakeTime24.split(":")
        if (bedParts.size < 2 || wakeParts.size < 2) return 0
        val bedH = bedParts[0].toIntOrNull() ?: return 0
        val bedM = bedParts[1].toIntOrNull() ?: return 0
        val wakeH = wakeParts[0].toIntOrNull() ?: return 0
        val wakeM = wakeParts[1].toIntOrNull() ?: return 0

        val bedTotalM = bedH * 60 + bedM
        val wakeTotalM = wakeH * 60 + wakeM

        return if (wakeTotalM >= bedTotalM) {
            wakeTotalM - bedTotalM
        } else {
            // Over midnight (e.g. 23:00 to 05:00)
            (1440 - bedTotalM) + wakeTotalM
        }
    }

    fun getSleepLogs(context: Context): List<SleepSessionLog> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_SLEEP_LOGS_JSON, null) ?: return emptyList()
        return try {
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing sleep logs: ${e.message}", e)
            emptyList()
        }
    }

    fun saveSleepLogs(context: Context, logs: List<SleepSessionLog>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = adapter.toJson(logs)
        prefs.edit().putString(KEY_SLEEP_LOGS_JSON, json).apply()
    }

    fun recordSleep(
        context: Context,
        dateKey: String,
        bedtime24: String,
        wakeTime24: String,
        completedSunnahs: List<String>,
        notes: String? = null
    ) {
        val duration = calculateDurationMinutes(bedtime24, wakeTime24)
        val newLog = SleepSessionLog(
            dateKey = dateKey,
            bedtime24 = bedtime24,
            wakeTime24 = wakeTime24,
            durationMinutes = duration,
            completedSunnahs = completedSunnahs,
            notes = notes?.ifBlank { null }
        )
        val existing = getSleepLogs(context).filterNot { it.dateKey == dateKey }.toMutableList()
        existing.add(0, newLog)
        saveSleepLogs(context, existing)
    }

    fun getTodayOrLatestSleep(context: Context, todayDateKey: String): SleepSessionLog? {
        val logs = getSleepLogs(context)
        return logs.find { it.dateKey == todayDateKey } ?: logs.firstOrNull()
    }
}
