package com.iqra.deenlipi.services

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.FirebaseMessaging
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.LocalAttendanceEntity
import com.iqra.deenlipi.workers.SyncWorker
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.MessageDigest
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class CloudMosque(
    val joinCode: String,
    val name: String,
    val district: String,
    val fajrJamaatTime: String,
    val adminUid: String,
    val adminMemberId: String = "",
    val coAdminUids: List<String> = emptyList(),
    val deputyUids: List<String> = emptyList(),
    val memberCount: Int = 0,
    val todayDateKey: String = "",
    val presentTodayCount: Int = 0,
    val consistencyPct: Int = 0,
    val campaignDaysElapsed: Int = 0,
    val campaignTargetDays: Int = 40,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val fajrJamaat24: String = "",
    val dhuhrJamaat24: String = "",
    val asrJamaat24: String = "",
    val maghribJamaat24: String = "",
    val ishaJamaat24: String = "",
    val jummahJamaat24: String = ""
) {
    fun jamaat24For(waqtKey: String): String = when (waqtKey) {
        "fajr" -> fajrJamaat24
        "dhuhr" -> dhuhrJamaat24
        "asr" -> asrJamaat24
        "maghrib" -> maghribJamaat24
        "isha" -> ishaJamaat24
        "jummah" -> jummahJamaat24
        else -> ""
    }

    fun hasSyncedJamaatSchedule(): Boolean =
        fajrJamaat24.isNotBlank() || dhuhrJamaat24.isNotBlank() || asrJamaat24.isNotBlank() ||
            maghribJamaat24.isNotBlank() || ishaJamaat24.isNotBlank()
    fun effectiveCampaignDaysElapsed(nowMs: Long = System.currentTimeMillis()): Int {
        val extraDaysSinceCreation = if (createdAt > 0L && nowMs > createdAt) {
            val startKey = BengaliFormat.todayDateKey(createdAt)
            val nowKey = BengaliFormat.todayDateKey(nowMs)
            if (nowKey >= startKey) {
                DawahRijalulFajrService.daysBetween(startKey, nowKey).coerceAtLeast(0)
            } else 0
        } else 0
        // Inclusive Dhaka calendar day count: Dec 3 -> Dec 22 = 20 days (Day 1 on creation day).
        return (campaignDaysElapsed + extraDaysSinceCreation + if (createdAt > 0L) 1 else 0).coerceAtLeast(0)
    }

    fun remainingCampaignDays(nowMs: Long = System.currentTimeMillis()): Int {
        return (campaignTargetDays - effectiveCampaignDaysElapsed(nowMs)).coerceAtLeast(0)
    }

    fun isImam(uid: String?): Boolean {
        if (uid.isNullOrBlank()) return false
        return uid == adminUid || uid in coAdminUids
    }

    fun isManager(uid: String?): Boolean {
        if (uid.isNullOrBlank()) return false
        return isImam(uid) || uid in deputyUids
    }
}

data class CloudMosqueMember(
    val uid: String,
    val displayName: String,
    val titleBn: String = "",
    val halka: String = "",
    val ageGroup: String = AGE_YOUTH,
    val role: String = ROLE_MUSALLI,
    val serialNumber: Int = 1,
    val streakDays: Int = 0,
    val totalPresentDays: Int = 0,
    val lastPresentDateKey: String = "",
    val todayDateKey: String = "",
    val todayStatus: String = STATUS_ABSENT,
    val hasPhoneContact: Boolean = false,
    val joinedAt: Long = 0L,
    val updatedAt: Long = 0L,
    val memberLoginId: String = "",
    val authUid: String = "",
    val loginPin: String = "",
    val isOfflineManaged: Boolean = false,
    val hasLoginPin: Boolean = false
) {
    fun effectiveLoginId(): String = memberLoginId.trim().ifBlank { uid }

    fun effectiveTitleBn(): String = titleBn.trim().ifBlank {
        when (role) {
            ROLE_IMAM -> "ইমাম"
            ROLE_DEPUTY -> "প্রতিনিধি"
            else -> "মুসল্লি"
        }
    }

    fun isPendingOn(dateKey: String): Boolean =
        todayDateKey == dateKey && todayStatus == STATUS_PENDING

    fun isPresentOn(dateKey: String): Boolean =
        todayDateKey == dateKey && (todayStatus == STATUS_PRESENT || todayStatus == STATUS_PRESENT_LATE)

    fun statusLabelBn(dateKey: String): String {
        if (todayDateKey != dateKey) return "বাকি"
        return when (todayStatus) {
            STATUS_PENDING -> "অনুমোদন বাকি"
            STATUS_PRESENT -> "জামাতে হাজির"
            STATUS_PRESENT_LATE -> "১+ রাকাত"
            STATUS_HOME -> "বাসায় পড়েছি"
            STATUS_EXCUSED -> "ওযর"
            else -> "অনুপস্থিত"
        }
    }

    companion object {
        const val ROLE_IMAM = "IMAM"
        const val ROLE_DEPUTY = "DEPUTY"
        const val ROLE_MUSALLI = "MUSALLI"

        const val AGE_YOUTH = "YOUTH"
        const val AGE_ADULT = "ADULT"

        const val STATUS_PENDING = "PENDING"
        const val STATUS_PRESENT = "PRESENT"
        const val STATUS_PRESENT_LATE = "PRESENT_LATE"
        const val STATUS_HOME = "HOME"
        const val STATUS_EXCUSED = "EXCUSED"
        const val STATUS_ABSENT = "ABSENT"
    }
}

data class CloudPrivateContact(
    val uid: String,
    val phone: String = "",
    val guardianNote: String = "",
    val shareWithMembers: Boolean = true
)

data class CloudMosqueNotice(
    val id: String,
    val authorUid: String,
    val authorName: String,
    val authorTitle: String = "",
    val message: String,
    val isImportant: Boolean = false,
    val dateLabel: String,
    val createdAt: Long
)

data class CloudChatMessage(
    val id: String,
    val senderUid: String,
    val senderName: String,
    val senderRole: String,
    val senderTitle: String = "",
    val text: String,
    val createdAt: Long
)

data class CloudMemberDawahLog(
    val id: String,
    val uid: String,
    val memberName: String,
    val dateKey: String,
    val todayTarget: Int = 0,
    val invitedToday: Int = 0,
    val broughtToday: Int = 0,
    val nextDayTarget: Int = 0,
    val recordedByUid: String = "",
    val updatedAt: Long = 0L
)

data class CloudMosqueCheckin(
    val id: String,
    val uid: String,
    val dateKey: String,
    val status: String,
    val markedByUid: String = "",
    val submittedByUid: String = "",
    val confirmedByUid: String = "",
    val confirmationStatus: String = "CONFIRMED",
    val confirmedAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class CloudMosqueCampaign(
    val id: String,
    val title: String,
    val startDateKey: String,
    val endDateKey: String,
    val selectedPrayers: List<String> = listOf("fajr"),
    val participantIds: List<String> = emptyList(),
    val targetDays: Int = 40,
    val rewardSummary: String = "",
    val createdByUid: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

/**
 * Live Multi-Device Firebase Auth (Anonymous) + Cloud Firestore (Standard) + FCM Topic Repository
 * for Deenlipi's Mosque-Based Rijalul Fajr Community.
 *
 * Privacy Guarantee:
 * - Phone numbers are NEVER stored in the public members subcollection.
 * - Phone numbers are stored exclusively under mosques/{code}/privateContacts/{uid},
 *   readable ONLY by the owner or the mosque's Imam/Deputies via Firestore Security Rules.
 */
object MosqueCloudRepository {

    private const val PREFS_NAME = "deenlipi_mosque_cloud_v1"
    private const val KEY_CONNECTED_CODE = "connected_mosque_code"
    private const val KEY_CONNECTED_NAME = "connected_mosque_name"
    private const val KEY_MY_DISPLAY_NAME = "my_display_name"
    private const val KEY_MY_TITLE_BN = "my_title_bn"
    private const val KEY_MY_UID = "my_uid"
    private const val KEY_MY_LOGIN_ID = "my_login_id"
    private const val KEY_MY_LOGIN_PIN = "my_login_pin"
    private const val KEY_PORTAL_ONLINE_MODE = "portal_online_mode"
    private const val KEY_LAST_SEEN_NOTICE_AT = "last_seen_urgent_notice_at"

    private const val COL_MOSQUES = "mosques"
    private const val SUB_MEMBERS = "members"
    private const val SUB_AUTH_LINKS = "authLinks"
    private const val SUB_PIN_VAULT = "pinVault"
    private const val SUB_PHONE_VAULT = "phoneVault"
    private const val SUB_PRIVATE_CONTACTS = "privateContacts"
    private const val SUB_NOTICES = "notices"
    private const val SUB_CHECKINS = "checkins"
    private const val SUB_MESSAGES = "messages"
    private const val SUB_DAWAH_LOGS = "dawahLogs"
    private const val SUB_CAMPAIGNS = "campaigns"

    @Volatile
    private var globalNoticeListener: ListenerRegistration? = null
    @Volatile
    private var globalListenerCode: String = ""

    fun sanitizeJoinCode(raw: String): String =
        raw.trim().uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(12)

    fun sanitizeMemberLoginId(raw: String): String =
        raw.trim().uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(20)

    private fun normalizeDigitsToAscii(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            when (ch) {
                in '০'..'৯' -> append('0' + (ch - '০'))
                in '٠'..'٩' -> append('0' + (ch - '٠'))
                else -> append(ch)
            }
        }
    }

    fun sanitizeLoginPin(raw: String): String =
        normalizeDigitsToAscii(raw).trim().filter { it in '0'..'9' }.take(8).ifBlank { "1234" }

    /**
     * Normalizes Bangladesh/international phone numbers to a canonical digit key
     * (e.g. "+880 1712-345678" or "০১৭১২৩৪৫৬৭৮" -> "01712345678") for hashed login lookup.
     * Returns empty string if input has fewer than 10 digits.
     */
    fun normalizeBdPhoneKey(raw: String): String {
        val digits = normalizeDigitsToAscii(raw).filter { it in '0'..'9' }
        val normalized = when {
            digits.startsWith("8801") && digits.length >= 13 -> digits.removePrefix("88")
            digits.startsWith("008801") && digits.length >= 15 -> digits.removePrefix("0088")
            else -> digits
        }
        return if (normalized.length >= 10) normalized.take(15) else ""
    }

    /**
     * Returns true when a login identifier looks like a mobile number (digits only, 10+ chars)
     * rather than an alphanumeric member ID like "DL8252".
     */
    fun isLikelyPhoneNumber(raw: String): Boolean {
        val ascii = normalizeDigitsToAscii(raw).trim()
        if (ascii.any { it in 'A'..'Z' || it in 'a'..'z' }) return false
        return normalizeBdPhoneKey(ascii).length >= 10
    }

    /**
     * Generates a 64-char SHA-256 lookup token binding (mosqueCode, normalizedPhone, PIN).
     * Zero plaintext phone numbers or PINs are stored in phoneVault, and probing phone numbers
     * without knowing the user's secret PIN is cryptographically infeasible.
     */
    fun hashPhonePinVerifier(mosqueCode: String, phone: String, pin: String): String {
        val code = sanitizeJoinCode(mosqueCode)
        val phoneKey = normalizeBdPhoneKey(phone)
        if (code.length < 4 || phoneKey.isBlank()) return ""
        val cleanPin = sanitizeLoginPin(pin)
        val rawInput = "DL_PHONE_V1|$code|$phoneKey|$cleanPin"
        val digest = MessageDigest.getInstance("SHA-256").digest(rawInput.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    /**
     * Generates a 64-char SHA-256 verifier token for secret server-side Firestore Rule validation.
     * Plaintext PINs are never stored in Firestore or SharedPreferences.
     */
    fun hashPinVerifier(mosqueCode: String, memberId: String, pin: String): String {
        val code = sanitizeJoinCode(mosqueCode)
        val mId = sanitizeMemberLoginId(memberId).ifBlank { memberId.trim() }
        val cleanPin = sanitizeLoginPin(pin)
        val rawInput = "DL_PIN_V2|$code|$mId|$cleanPin"
        val digest = MessageDigest.getInstance("SHA-256").digest(rawInput.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun generateUniqueMemberId(serialHint: Int = 1): String {
        val seed = ((System.currentTimeMillis() xor (serialHint.toLong() * 2654435761L)) and 0x7FFFFFFFL)
        val fourDigits = (1000 + (seed % 9000)).toInt()
        return "DL$fourDigits"
    }

    /**
     * Strictly caps mobile number input to valid Bangladesh / international digit lengths:
     * 11 digits for local numbers (e.g. 017XXXXXXXX), or '+' + up to 13 digits (+88017XXXXXXXX).
     */
    fun sanitizeMobilePhoneInput(raw: String): String {
        val trimmed = raw.trim()
        val hasPlus = trimmed.startsWith("+")
        val digits = trimmed.filter { it.isDigit() }
        return if (hasPlus) {
            "+" + digits.take(13)
        } else {
            digits.take(11)
        }
    }

    fun generateCleanJoinCode(mosqueName: String): String {
        val letters = mosqueName.uppercase().filter { it in 'A'..'Z' }.take(3).ifBlank { "RFM" }
        val num = ((System.currentTimeMillis() xor mosqueName.hashCode().toLong()) and 0x7FFF) % 900 + 100
        return "${letters}${num}".take(8)
    }

    fun buildTopicName(joinCode: String): String =
        "mosque_${sanitizeJoinCode(joinCode).lowercase()}"

    fun isFirebaseAvailable(context: Context): Boolean {
        return runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context) != null
            } else {
                true
            }
        }.getOrDefault(false)
    }

    private fun checkInternetOrError(context: Context): Throwable? {
        return if (!NetworkConnectivityObserver.isInternetConnected(context)) {
            IllegalStateException(NetworkConnectivityObserver.OFFLINE_BENGALI_MESSAGE)
        } else null
    }

    fun isPortalOnlineMode(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_PORTAL_ONLINE_MODE, false)

    fun setPortalOnlineMode(context: Context, online: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PORTAL_ONLINE_MODE, online)
            .apply()
    }

    fun getConnectedMosqueCode(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CONNECTED_CODE, "")?.trim().orEmpty()

    fun getConnectedMosqueName(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CONNECTED_NAME, "")?.trim().orEmpty()

    fun getSavedDisplayName(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_MY_DISPLAY_NAME, "")?.trim().orEmpty()

    fun getSavedTitleBn(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_MY_TITLE_BN, "")?.trim().orEmpty()

    fun getSavedUid(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_MY_UID, "")?.trim().orEmpty()

    fun getSavedLoginId(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_MY_LOGIN_ID, "")?.trim().orEmpty()
            .ifBlank { getSavedUid(context) }

    fun getSavedLoginPin(context: Context): String = ""

    private fun saveConnection(
        context: Context,
        code: String,
        name: String,
        displayName: String,
        titleBn: String,
        uid: String,
        loginId: String = uid,
        @Suppress("UNUSED_PARAMETER") loginPin: String = ""
    ) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CONNECTED_CODE, sanitizeJoinCode(code))
            .putString(KEY_CONNECTED_NAME, name.trim())
            .putString(KEY_MY_DISPLAY_NAME, displayName.trim())
            .putString(KEY_MY_TITLE_BN, titleBn.trim())
            .putString(KEY_MY_UID, uid)
            .putString(KEY_MY_LOGIN_ID, loginId.ifBlank { uid })
            .putLong(KEY_LAST_SEEN_NOTICE_AT, System.currentTimeMillis())
            .remove(KEY_MY_LOGIN_PIN)
        editor.apply()
    }

    fun clearConnection(context: Context, resetAuthIdentity: Boolean = false) {
        val prevCode = getConnectedMosqueCode(context)
        if (prevCode.isNotBlank()) {
            unsubscribeMosqueTopic(prevCode)
        }
        stopUrgentNoticeMonitor()
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_CONNECTED_CODE)
            .remove(KEY_CONNECTED_NAME)
            .remove(KEY_MY_TITLE_BN)
        if (resetAuthIdentity) {
            editor.remove(KEY_MY_UID)
                .remove(KEY_MY_DISPLAY_NAME)
                .remove(KEY_MY_LOGIN_ID)
                .remove(KEY_MY_LOGIN_PIN)
        }
        editor.apply()
    }

    fun subscribeMosqueTopic(joinCode: String) {
        val clean = sanitizeJoinCode(joinCode)
        if (clean.length < 4) return
        runCatching { FirebaseMessaging.getInstance().subscribeToTopic(buildTopicName(clean)) }
    }

    fun unsubscribeMosqueTopic(joinCode: String) {
        val clean = sanitizeJoinCode(joinCode)
        if (clean.length < 4) return
        runCatching { FirebaseMessaging.getInstance().unsubscribeFromTopic(buildTopicName(clean)) }
    }

    suspend fun ensureSignedIn(context: Context): Result<String> {
        if (!isFirebaseAvailable(context)) {
            return Result.failure(IllegalStateException("Firebase প্রস্তুত নয়"))
        }
        return runCatching {
            val auth = Firebase.auth
            val existing = auth.currentUser
            if (existing != null) {
                existing.uid
            } else {
                val res = auth.signInAnonymously().awaitTask()
                res.user?.uid ?: error("সাইন-ইন সম্পন্ন হয়নি")
            }
        }
    }

    suspend fun createMosqueOnline(
        context: Context,
        mosqueName: String,
        district: String,
        fajrJamaatTime: String,
        imamDisplayName: String,
        imamTitleBn: String = "পেশ ইমাম",
        imamPhone: String = "",
        sharePhoneWithMembers: Boolean = true,
        customJoinCode: String = "",
        loginPin: String = "1234",
        todayDateKey: String = BengaliFormat.todayDateKey(),
        campaignDaysElapsed: Int = 0,
        campaignTargetDays: Int = 40
    ): Result<CloudMosque> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val cleanName = mosqueName.trim().take(100)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("মসজিদের নাম লিখুন"))
        val cleanDistrict = district.trim().take(60).ifBlank { "বাংলাদেশ" }
        val cleanJamaat = fajrJamaatTime.trim().take(20).ifBlank { "৫:১৫" }
        val cleanImam = imamDisplayName.trim().take(80).ifBlank { "ইমাম সাহেব" }
        val cleanTitle = imamTitleBn.trim().take(50).ifBlank { "পেশ ইমাম" }
        val cleanPhone = imamPhone.trim().take(24)
        val cleanPin = sanitizeLoginPin(loginPin)

        val authUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val code = sanitizeJoinCode(customJoinCode).takeIf { it.length in 4..12 }
            ?: generateCleanJoinCode(cleanName)
        val memberId = generateUniqueMemberId(1)
        val now = System.currentTimeMillis()

        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)
            val existing = mosqueRef.get().awaitTask()
            if (existing.exists()) {
                error("কোড '$code' আগেই ব্যবহৃত হয়েছে — অন্য কোড দিন")
            }

            val safeElapsed = campaignDaysElapsed.coerceIn(0, 3650)
            val safeTarget = campaignTargetDays.coerceIn(7, 3650)
            val mosqueData = mapOf(
                "joinCode" to code,
                "name" to cleanName,
                "district" to cleanDistrict,
                "fajrJamaatTime" to cleanJamaat,
                "adminUid" to authUid,
                "coAdminUids" to emptyList<String>(),
                "adminMemberId" to memberId,
                "deputyUids" to emptyList<String>(),
                "memberCount" to 1L,
                "todayDateKey" to todayDateKey,
                "presentTodayCount" to 1L,
                "consistencyPct" to 100L,
                "campaignDaysElapsed" to safeElapsed.toLong(),
                "campaignTargetDays" to safeTarget.toLong(),
                "createdAt" to now,
                "updatedAt" to now
            )

            val imamMemberData = mapOf(
                "uid" to memberId,
                "memberLoginId" to memberId,
                "authUid" to authUid,
                "hasLoginPin" to true,
                "isOfflineManaged" to false,
                "displayName" to cleanImam,
                "titleBn" to cleanTitle,
                "halka" to cleanTitle,
                "ageGroup" to CloudMosqueMember.AGE_ADULT,
                "role" to CloudMosqueMember.ROLE_IMAM,
                "serialNumber" to 1L,
                "streakDays" to 1L,
                "totalPresentDays" to 1L,
                "lastPresentDateKey" to todayDateKey,
                "todayDateKey" to todayDateKey,
                "todayStatus" to CloudMosqueMember.STATUS_PRESENT,
                "hasPhoneContact" to cleanPhone.isNotBlank(),
                "joinedAt" to now,
                "updatedAt" to now
            )

            val authLinkData = mapOf(
                "authUid" to authUid,
                "memberId" to memberId,
                "role" to CloudMosqueMember.ROLE_IMAM,
                "updatedAt" to now
            )
            val pinToken = hashPinVerifier(code, memberId, cleanPin)

            val batch = db.batch()
            batch.set(mosqueRef, mosqueData)
            batch.set(mosqueRef.collection(SUB_MEMBERS).document(memberId), imamMemberData)
            batch.set(mosqueRef.collection(SUB_AUTH_LINKS).document(authUid), authLinkData)
            batch.set(
                mosqueRef.collection(SUB_PIN_VAULT).document(pinToken),
                mapOf(
                    "memberId" to memberId,
                    "role" to CloudMosqueMember.ROLE_IMAM,
                    "updatedAt" to now
                )
            )
            if (cleanPhone.isNotBlank()) {
                batch.set(
                    mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(memberId),
                    mapOf(
                        "uid" to memberId,
                        "phone" to cleanPhone,
                        "guardianNote" to cleanTitle,
                        "shareWithMembers" to sharePhoneWithMembers,
                        "updatedAt" to now
                    )
                )
                val phonePinToken = hashPhonePinVerifier(code, cleanPhone, cleanPin)
                if (phonePinToken.isNotBlank()) {
                    batch.set(
                        mosqueRef.collection(SUB_PHONE_VAULT).document(phonePinToken),
                        mapOf(
                            "memberId" to memberId,
                            "role" to CloudMosqueMember.ROLE_IMAM,
                            "updatedAt" to now
                        )
                    )
                }
            }
            batch.commit().awaitTask()

            saveConnection(context, code, cleanName, cleanImam, cleanTitle, memberId, memberId, cleanPin)
            MosqueCommunityService.saveProfile(
                context,
                MosqueCommunityProfile(
                    mosqueName = cleanName,
                    district = cleanDistrict,
                    joinCode = code,
                    fajrJamaatTime = cleanJamaat,
                    role = MosqueCommunityProfile.ROLE_IMAM
                )
            )
            subscribeMosqueTopic(code)
            startUrgentNoticeMonitor(context)

            CloudMosque(
                joinCode = code,
                name = cleanName,
                district = cleanDistrict,
                fajrJamaatTime = cleanJamaat,
                adminUid = authUid,
                memberCount = 1,
                todayDateKey = todayDateKey,
                presentTodayCount = 1,
                consistencyPct = 100,
                createdAt = now,
                updatedAt = now
            )
        }
    }

    /**
     * Checks whether this device's current authUid is already bound to a live member profile
     * in the given mosque, so the UI can warn the user instead of silently renaming them.
     */
    suspend fun findExistingLinkedMember(
        context: Context,
        rawJoinCode: String
    ): CloudMosqueMember? {
        val code = sanitizeJoinCode(rawJoinCode)
        if (code.length < 4 || !NetworkConnectivityObserver.isInternetConnected(context) || !isFirebaseAvailable(context)) {
            return null
        }
        val authUid = ensureSignedIn(context).getOrNull() ?: return null
        return runCatching {
            val mosqueRef = Firebase.firestore.collection(COL_MOSQUES).document(code)
            val linkSnap = mosqueRef.collection(SUB_AUTH_LINKS).document(authUid)
                .get(com.google.firebase.firestore.Source.SERVER).awaitTask()
            val memberId = linkSnap.getString("memberId").orEmpty().trim()
            val memberSnap = if (memberId.isNotBlank()) {
                mosqueRef.collection(SUB_MEMBERS).document(memberId)
                    .get(com.google.firebase.firestore.Source.SERVER).awaitTask()
            } else {
                mosqueRef.collection(SUB_MEMBERS).document(authUid)
                    .get(com.google.firebase.firestore.Source.SERVER).awaitTask()
            }
            if (memberSnap.exists()) parseMember(memberSnap.id, memberSnap.data.orEmpty()) else null
        }.getOrNull()
    }

    suspend fun joinMosqueByCode(
        context: Context,
        rawJoinCode: String,
        displayName: String,
        titleBn: String = "মুসল্লি",
        halka: String = "",
        ageGroup: String = CloudMosqueMember.AGE_YOUTH,
        phone: String = "",
        sharePhoneWithMembers: Boolean = true,
        loginPin: String = "1234",
        todayDateKey: String = BengaliFormat.todayDateKey()
    ): Result<CloudMosque> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(rawJoinCode)
        if (code.length < 4) return Result.failure(IllegalArgumentException("সঠিক মসজিদ কোড দিন"))
        val cleanName = displayName.trim().take(80)
        if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("আপনার ব্যক্তিগত নাম লিখুন"))
        val cleanTitle = titleBn.trim().take(50).ifBlank { "মুসল্লি" }
        val cleanPhone = phone.trim().take(24)
        if (normalizeBdPhoneKey(cleanPhone).isBlank()) {
            return Result.failure(IllegalArgumentException("সঠিক মোবাইল নম্বর দিন (যেমন: 017XXXXXXXX)"))
        }
        val rawDigitsPin = normalizeDigitsToAscii(loginPin).trim().filter { it in '0'..'9' }
        if (rawDigitsPin.length !in 4..6) {
            return Result.failure(IllegalArgumentException("৪–৬ সংখ্যার গোপন পিন দিন"))
        }
        val cleanPin = rawDigitsPin

        val authUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val now = System.currentTimeMillis()

        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)
            val snap = runCatching {
                mosqueRef.get(com.google.firebase.firestore.Source.SERVER).awaitTask()
            }.getOrElse {
                mosqueRef.get().awaitTask()
            }
            if (!snap.exists()) {
                error("কোড '$code'-এ কোনো মসজিদ পাওয়া যায়নি")
            }
            val mosque = parseMosque(snap.id, snap.data.orEmpty())

            // Check if this device authUid already belongs to an existing member profile (zero duplicates!)
            val authLinkRef = mosqueRef.collection(SUB_AUTH_LINKS).document(authUid)
            val authLinkSnap = runCatching {
                authLinkRef.get(com.google.firebase.firestore.Source.SERVER).awaitTask()
            }.getOrElse {
                runCatching { authLinkRef.get().awaitTask() }.getOrNull()
            }
            val linkedMemberId = authLinkSnap?.getString("memberId").orEmpty().trim()
            val existingByAuth = if (linkedMemberId.isNotBlank()) {
                runCatching {
                    mosqueRef.collection(SUB_MEMBERS).document(linkedMemberId)
                        .get(com.google.firebase.firestore.Source.SERVER).awaitTask()
                }.getOrElse {
                    runCatching { mosqueRef.collection(SUB_MEMBERS).document(linkedMemberId).get().awaitTask() }.getOrNull()
                }?.takeIf { it.exists() }
            } else {
                runCatching {
                    mosqueRef.collection(SUB_MEMBERS).document(authUid)
                        .get(com.google.firebase.firestore.Source.SERVER).awaitTask()
                }.getOrElse {
                    runCatching { mosqueRef.collection(SUB_MEMBERS).document(authUid).get().awaitTask() }.getOrNull()
                }?.takeIf { it.exists() }
            }

            // If an orphan authLink points to a deleted member, remove it first so
            // firestore.rules allows creating a brand-new member & incrementing memberCount.
            if (existingByAuth == null && authLinkSnap?.exists() == true) {
                runCatching { authLinkRef.delete().awaitTask() }
            }

            val resolvedMemberId: String
            val resolvedRole: String

            if (existingByAuth == null) {
                val nextSerial = (mosque.memberCount + 1).coerceAtLeast(1)
                var candidateId = generateUniqueMemberId(nextSerial)
                if (runCatching { mosqueRef.collection(SUB_MEMBERS).document(candidateId).get().awaitTask().exists() }.getOrDefault(false)) {
                    candidateId = generateUniqueMemberId(nextSerial + 73)
                }
                resolvedMemberId = candidateId
                val isCreator = mosque.adminUid == authUid
                resolvedRole = if (isCreator) CloudMosqueMember.ROLE_IMAM else CloudMosqueMember.ROLE_MUSALLI
                val pinToken = hashPinVerifier(code, resolvedMemberId, cleanPin)

                val memberDocData = mapOf(
                    "uid" to resolvedMemberId,
                    "memberLoginId" to resolvedMemberId,
                    "authUid" to authUid,
                    "hasLoginPin" to true,
                    "isOfflineManaged" to false,
                    "displayName" to cleanName,
                    "titleBn" to if (isCreator && cleanTitle == "মুসল্লি") "ইমাম" else cleanTitle,
                    "halka" to halka.trim().take(40),
                    "ageGroup" to if (ageGroup == CloudMosqueMember.AGE_ADULT) CloudMosqueMember.AGE_ADULT else CloudMosqueMember.AGE_YOUTH,
                    "role" to resolvedRole,
                    "serialNumber" to nextSerial.toLong(),
                    "streakDays" to 0L,
                    "totalPresentDays" to 0L,
                    "lastPresentDateKey" to "",
                    "todayDateKey" to todayDateKey,
                    "todayStatus" to CloudMosqueMember.STATUS_ABSENT,
                    "hasPhoneContact" to cleanPhone.isNotBlank(),
                    "joinedAt" to now,
                    "updatedAt" to now
                )
                val authLinkDocData = mapOf(
                    "authUid" to authUid,
                    "memberId" to resolvedMemberId,
                    "role" to resolvedRole,
                    "updatedAt" to now
                )
                val pinVaultDocData = mapOf(
                    "memberId" to resolvedMemberId,
                    "role" to resolvedRole,
                    "updatedAt" to now
                )
                val contactDocData = if (cleanPhone.isNotBlank()) {
                    mapOf(
                        "uid" to resolvedMemberId,
                        "phone" to cleanPhone,
                        "guardianNote" to halka.trim().take(80),
                        "shareWithMembers" to sharePhoneWithMembers,
                        "updatedAt" to now
                    )
                } else null

                val batch = db.batch()
                batch.set(mosqueRef.collection(SUB_MEMBERS).document(resolvedMemberId), memberDocData)
                batch.set(mosqueRef.collection(SUB_AUTH_LINKS).document(authUid), authLinkDocData)
                batch.set(mosqueRef.collection(SUB_PIN_VAULT).document(pinToken), pinVaultDocData)
                batch.update(
                    mosqueRef,
                    mapOf(
                        "memberCount" to nextSerial.toLong(),
                        "updatedAt" to now
                    )
                )
                val phonePinToken = if (cleanPhone.isNotBlank()) {
                    hashPhonePinVerifier(code, cleanPhone, cleanPin)
                } else ""
                val phoneVaultDocData = if (phonePinToken.isNotBlank()) {
                    mapOf(
                        "memberId" to resolvedMemberId,
                        "role" to resolvedRole,
                        "updatedAt" to now
                    )
                } else null
                if (contactDocData != null) {
                    batch.set(mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(resolvedMemberId), contactDocData)
                }
                if (phoneVaultDocData != null) {
                    batch.set(mosqueRef.collection(SUB_PHONE_VAULT).document(phonePinToken), phoneVaultDocData)
                }
                try {
                    batch.commit().awaitTask()
                } catch (sec: Exception) {
                    val fsCode = (sec as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
                    if (fsCode == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        // Fallback: commit the core 3-doc identity batch (members + authLinks + pinVault)
                        // without blocking on legacy mosque document fields or concurrent memberCount races.
                        val coreBatch = db.batch()
                        coreBatch.set(mosqueRef.collection(SUB_MEMBERS).document(resolvedMemberId), memberDocData)
                        coreBatch.set(mosqueRef.collection(SUB_AUTH_LINKS).document(authUid), authLinkDocData)
                        coreBatch.set(mosqueRef.collection(SUB_PIN_VAULT).document(pinToken), pinVaultDocData)
                        try {
                            coreBatch.commit().awaitTask()
                        } catch (coreErr: Exception) {
                            val keysStr = snap.data?.keys?.sorted()?.joinToString(",").orEmpty()
                            val detail = "নতুন সদস্য যোগ ব্যর্থ [step=CORE, mosque=$code, mc=${mosque.memberCount}, link=${authLinkSnap?.exists() == true}, role=$resolvedRole, keys=$keysStr]"
                            error("$detail: ${coreErr.localizedMessage ?: coreErr.javaClass.simpleName}")
                        }
                        if (contactDocData != null) {
                            runCatching {
                                mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(resolvedMemberId)
                                    .set(contactDocData).awaitTask()
                            }
                        }
                        if (phoneVaultDocData != null) {
                            runCatching {
                                mosqueRef.collection(SUB_PHONE_VAULT).document(phonePinToken)
                                    .set(phoneVaultDocData).awaitTask()
                            }
                        }
                        runCatching {
                            mosqueRef.update(
                                mapOf(
                                    "memberCount" to nextSerial.toLong(),
                                    "updatedAt" to now
                                )
                            ).awaitTask()
                        }
                    } else {
                        error("মসজিদে যুক্ত হতে পারেননি: ${sec.localizedMessage ?: sec.javaClass.simpleName}")
                    }
                }
            } else {
                val existingMember = parseMember(existingByAuth.id, existingByAuth.data.orEmpty())
                resolvedMemberId = existingMember.uid
                resolvedRole = existingMember.role
                val memberUpdates = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "titleBn" to cleanTitle,
                    "halka" to halka.trim().take(40),
                    "hasPhoneContact" to (cleanPhone.isNotBlank() || existingMember.hasPhoneContact),
                    "authUid" to authUid,
                    "hasLoginPin" to true,
                    "isOfflineManaged" to false,
                    "updatedAt" to now
                )
                if (existingMember.loginPin.isNotBlank()) {
                    memberUpdates["loginPin"] = FieldValue.delete()
                }
                val batch = db.batch()
                batch.update(existingByAuth.reference, memberUpdates)
                batch.set(
                    mosqueRef.collection(SUB_AUTH_LINKS).document(authUid),
                    mapOf(
                        "authUid" to authUid,
                        "memberId" to resolvedMemberId,
                        "role" to resolvedRole,
                        "updatedAt" to now
                    )
                )
                if (!existingMember.hasLoginPin) {
                    val pinToken = hashPinVerifier(code, resolvedMemberId, existingMember.loginPin.ifBlank { cleanPin })
                    batch.set(
                        mosqueRef.collection(SUB_PIN_VAULT).document(pinToken),
                        mapOf(
                            "memberId" to resolvedMemberId,
                            "role" to resolvedRole,
                            "updatedAt" to now
                        )
                    )
                }
                if (cleanPhone.isNotBlank()) {
                    batch.set(
                        mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(resolvedMemberId),
                        mapOf(
                            "uid" to resolvedMemberId,
                            "phone" to cleanPhone,
                            "guardianNote" to halka.trim().take(80),
                            "shareWithMembers" to sharePhoneWithMembers,
                            "updatedAt" to now
                        )
                    )
                }
                try {
                    batch.commit().awaitTask()
                } catch (sec: Exception) {
                    val detail = "সদস্য প্রোফাইল আপডেট ব্যর্থ [branch=EXISTING, mosque=$code, id=$resolvedMemberId, role=$resolvedRole, hasPin=${existingMember.hasLoginPin}]"
                    val msg = sec.localizedMessage ?: sec.javaClass.simpleName
                    error("$detail: $msg")
                }
            }

            val resolvedTitle = if (resolvedRole == CloudMosqueMember.ROLE_IMAM && cleanTitle == "মুসল্লি") "ইমাম" else cleanTitle
            saveConnection(
                context = context,
                code = mosque.joinCode,
                name = mosque.name,
                displayName = cleanName,
                titleBn = resolvedTitle,
                uid = resolvedMemberId,
                loginId = resolvedMemberId
            )
            MosqueCommunityService.saveProfile(
                context,
                MosqueCommunityProfile(
                    mosqueName = mosque.name,
                    district = mosque.district,
                    joinCode = mosque.joinCode,
                    fajrJamaatTime = mosque.fajrJamaatTime,
                    role = if (resolvedRole == CloudMosqueMember.ROLE_IMAM || resolvedRole == CloudMosqueMember.ROLE_DEPUTY) {
                        MosqueCommunityProfile.ROLE_IMAM
                    } else {
                        MosqueCommunityProfile.ROLE_MUSALLI
                    }
                )
            )
            subscribeMosqueTopic(mosque.joinCode)
            startUrgentNoticeMonitor(context)
            mosque
        }
    }

    /**
     * Re-login using Mobile Number + secret PIN via the zero-PII SHA-256 phoneVault index.
     * Even if someone sees a member's phone number inside the mosque calling list, they CANNOT
     * log in or even probe whether the number is registered without knowing the secret PIN.
     */
    suspend fun loginWithPhoneAndPin(
        context: Context,
        rawJoinCode: String,
        rawPhone: String,
        rawPin: String
    ): Result<Pair<CloudMosque, CloudMosqueMember>> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(rawJoinCode)
        if (code.length < 4) return Result.failure(IllegalArgumentException("সঠিক মসজিদ কোড দিন"))
        val phoneKey = normalizeBdPhoneKey(rawPhone)
        if (phoneKey.isBlank()) return Result.failure(IllegalArgumentException("সঠিক মোবাইল নম্বর দিন (যেমন: 017XXXXXXXX)"))
        val cleanPin = normalizeDigitsToAscii(rawPin).trim().filter { it in '0'..'9' }
        if (cleanPin.length < 4) return Result.failure(IllegalArgumentException("৪–৬ সংখ্যার লগইন পিন দিন"))

        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val phonePinToken = hashPhonePinVerifier(code, phoneKey, cleanPin)
        if (phonePinToken.isBlank()) {
            return Result.failure(IllegalArgumentException("সঠিক মোবাইল নম্বর ও পিন দিন"))
        }

        val resolvedMemberId = runCatching {
            val snap = Firebase.firestore.collection(COL_MOSQUES).document(code)
                .collection(SUB_PHONE_VAULT).document(phonePinToken)
                .get(com.google.firebase.firestore.Source.SERVER)
                .awaitTask()
            if (snap.exists()) snap.getString("memberId")?.trim().orEmpty() else ""
        }.getOrElse { err ->
            val fsCode = (err as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
            if (fsCode == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                return Result.failure(IllegalStateException("মোবাইল লগইন রুলস এখনো সক্রিয় হয়নি। সদস্য আইডি (DLxxxx) ও পিন দিয়ে লগইন করুন।"))
            }
            return Result.failure(err)
        }

        if (resolvedMemberId.isBlank()) {
            return Result.failure(IllegalArgumentException("মোবাইল নম্বর বা পিন সঠিক নয়! আগে যুক্ত হয়ে থাকলে সদস্য আইডি (DLxxxx) ও পিন দিয়ে একবার লগইন করুন।"))
        }
        return loginWithUniqueMemberId(context, code, resolvedMemberId, cleanPin)
    }

    /**
     * Re-login / reclaim existing Imam, Deputy or Musalli profile using their Unique Member ID
     * (+ 4-digit PIN) after logout, app reinstall, or switching devices — ZERO duplicate rows!
     */
    suspend fun loginWithUniqueMemberId(
        context: Context,
        rawJoinCode: String,
        rawMemberId: String,
        rawPin: String
    ): Result<Pair<CloudMosque, CloudMosqueMember>> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(rawJoinCode)
        if (code.length < 4) return Result.failure(IllegalArgumentException("সঠিক মসজিদ কোড দিন"))
        val cleanMemberId = sanitizeMemberLoginId(rawMemberId)
        if (cleanMemberId.length < 4) return Result.failure(IllegalArgumentException("আপনার ইউনিক সদস্য আইডি দিন (যেমন: DL4829)"))
        val cleanPin = normalizeDigitsToAscii(rawPin).trim().filter { it in '0'..'9' }
        if (cleanPin.length < 4) return Result.failure(IllegalArgumentException("৪ সংখ্যার লগইন পিন দিন"))

        val authUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val now = System.currentTimeMillis()

        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)
            val snap = mosqueRef.get().awaitTask()
            if (!snap.exists()) {
                error("কোড '$code'-এ কোনো মসজিদ পাওয়া যায়নি")
            }
            val mosque = parseMosque(snap.id, snap.data.orEmpty())
            val memberRef = mosqueRef.collection(SUB_MEMBERS).document(cleanMemberId)
            val memberSnap = memberRef.get().awaitTask()
            if (!memberSnap.exists()) {
                error("এই মসজিদে আইডি '$cleanMemberId' পাওয়া যায়নি")
            }
            val member = parseMember(memberSnap.id, memberSnap.data.orEmpty())
            val storedLegacyPin = member.loginPin.trim()
            val isLegacyPlaintextAccount = storedLegacyPin.isNotBlank() && !member.hasLoginPin
            if (isLegacyPlaintextAccount && storedLegacyPin != cleanPin) {
                error("ভুল পিন! সঠিক লগইন পিন দিন")
            }

            val pinProofToken = hashPinVerifier(code, member.uid, cleanPin)
            val batch = db.batch()
            val memberUpdates = mutableMapOf<String, Any>(
                "authUid" to authUid,
                "isOfflineManaged" to false,
                "updatedAt" to now
            )
            // For non-legacy pinVault accounts, keep hasLoginPin = true in the reclaim batch.
            // For legacy plaintext accounts, Step 1 preserves loginPin so the legacy reclaim rule
            // verifies it cleanly; Step 2 migrates to pinVault & strips plaintext loginPin as owner.
            if (!isLegacyPlaintextAccount) {
                memberUpdates["hasLoginPin"] = true
            }
            val authLinkData = mutableMapOf<String, Any>(
                "authUid" to authUid,
                "memberId" to member.uid,
                "role" to member.role,
                "updatedAt" to now
            )
            if (!isLegacyPlaintextAccount) {
                authLinkData["pinProof"] = pinProofToken
            }
            batch.set(
                mosqueRef.collection(SUB_AUTH_LINKS).document(authUid),
                authLinkData
            )
            batch.update(memberRef, memberUpdates)
            val isFounder = member.uid == mosque.adminMemberId ||
                member.uid == mosque.adminUid ||
                (member.role == CloudMosqueMember.ROLE_IMAM && member.serialNumber == 1)
            if (isFounder && mosque.adminUid != authUid) {
                batch.update(
                    mosqueRef,
                    mapOf(
                        "adminUid" to authUid,
                        "coAdminUids" to (mosque.coAdminUids + authUid).distinct().take(15),
                        "updatedAt" to now
                    )
                )
            }
            try {
                batch.commit().awaitTask()
            } catch (sec: Exception) {
                val fsCode = (sec as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
                if (fsCode == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    error("ভুল পিন বা আইডি! অনুগ্রহ করে সঠিক মসজিদ কোড, ইউনিক আইডি এবং পিন যাচাই করুন।")
                } else {
                    error("লগইন সম্পন্ন হয়নি (${sec.localizedMessage ?: "নেটওয়ার্ক সমস্যা"})। আবার চেষ্টা করুন।")
                }
            }
            // Step 2: migrate legacy plaintext account to secret pinVault & wipe plaintext loginPin now that we own it
            if (isLegacyPlaintextAccount) {
                runCatching {
                    val migrateBatch = db.batch()
                    migrateBatch.set(
                        mosqueRef.collection(SUB_PIN_VAULT).document(pinProofToken),
                        mapOf(
                            "memberId" to member.uid,
                            "role" to member.role,
                            "updatedAt" to now
                        )
                    )
                    migrateBatch.update(
                        memberRef,
                        mapOf(
                            "hasLoginPin" to true,
                            "loginPin" to FieldValue.delete(),
                            "updatedAt" to now
                        )
                    )
                    migrateBatch.commit().awaitTask()
                }
            }

            // Auto-backfill zero-PII phoneVault entry so existing members seamlessly gain Mobile + PIN login
            runCatching {
                val contactSnap = mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(member.uid).get().awaitTask()
                val existingPhone = contactSnap.getString("phone")?.trim().orEmpty()
                val phonePinToken = if (existingPhone.isNotBlank()) hashPhonePinVerifier(code, existingPhone, cleanPin) else ""
                if (phonePinToken.isNotBlank()) {
                    mosqueRef.collection(SUB_PHONE_VAULT).document(phonePinToken)
                        .set(
                            mapOf(
                                "memberId" to member.uid,
                                "role" to member.role,
                                "updatedAt" to now
                            )
                        ).awaitTask()
                }
            }

            val updatedMember = member.copy(
                authUid = authUid,
                loginPin = "",
                hasLoginPin = true,
                isOfflineManaged = false,
                updatedAt = now
            )
            saveConnection(
                context = context,
                code = mosque.joinCode,
                name = mosque.name,
                displayName = updatedMember.displayName,
                titleBn = updatedMember.effectiveTitleBn(),
                uid = updatedMember.uid,
                loginId = updatedMember.effectiveLoginId()
            )
            MosqueCommunityService.saveProfile(
                context,
                MosqueCommunityProfile(
                    mosqueName = mosque.name,
                    district = mosque.district,
                    joinCode = mosque.joinCode,
                    fajrJamaatTime = mosque.fajrJamaatTime,
                    role = if (updatedMember.role == CloudMosqueMember.ROLE_IMAM || updatedMember.role == CloudMosqueMember.ROLE_DEPUTY) {
                        MosqueCommunityProfile.ROLE_IMAM
                    } else {
                        MosqueCommunityProfile.ROLE_MUSALLI
                    }
                )
            )
            subscribeMosqueTopic(mosque.joinCode)
            startUrgentNoticeMonitor(context)
            mosque to updatedMember
        }
    }

    /**
     * Allows Imam OR Representative to add a phoneless/offline Musalli directly into the live roster
     * and generates a claimable Unique Member ID + PIN so attendance can be marked on their behalf.
     */
    suspend fun addOfflineMemberByStaff(
        context: Context,
        mosque: CloudMosque,
        displayName: String,
        titleBn: String = "মুসল্লি",
        halka: String = "",
        ageGroup: String = CloudMosqueMember.AGE_YOUTH,
        phone: String = "",
        pin: String = "1234",
        markPresentNow: Boolean = false,
        todayDateKey: String = BengaliFormat.todayDateKey(),
        priorCompletedDays: Int = 0
    ): Result<CloudMosqueMember> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val cleanName = displayName.trim().take(80)
        if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("মুসল্লির নাম লিখুন"))
        val cleanTitle = titleBn.trim().take(50).ifBlank { "মুসল্লি" }
        val cleanPhone = phone.trim().take(24)
        val cleanPin = sanitizeLoginPin(pin)
        val actorAuthUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val code = sanitizeJoinCode(mosque.joinCode)
        val now = System.currentTimeMillis()

        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)
            val nextSerial = (mosque.memberCount + 1).coerceAtLeast(1)
            var newId = generateUniqueMemberId(nextSerial + 17)
            if (runCatching { mosqueRef.collection(SUB_MEMBERS).document(newId).get().awaitTask().exists() }.getOrDefault(false)) {
                newId = generateUniqueMemberId(nextSerial + 91)
            }
            val initialStatus = if (markPresentNow) CloudMosqueMember.STATUS_PRESENT else CloudMosqueMember.STATUS_ABSENT
            val priorSafe = priorCompletedDays.coerceIn(0, 3650)
            val initialStreak = priorSafe + if (markPresentNow) 1 else 0
            val pinToken = hashPinVerifier(code, newId, cleanPin)

            val batch = db.batch()
            batch.set(
                mosqueRef.collection(SUB_MEMBERS).document(newId),
                mapOf(
                    "uid" to newId,
                    "memberLoginId" to newId,
                    "authUid" to "",
                    "hasLoginPin" to true,
                    "isOfflineManaged" to true,
                    "displayName" to cleanName,
                    "titleBn" to cleanTitle,
                    "halka" to halka.trim().take(40),
                    "ageGroup" to if (ageGroup == CloudMosqueMember.AGE_ADULT) CloudMosqueMember.AGE_ADULT else CloudMosqueMember.AGE_YOUTH,
                    "role" to CloudMosqueMember.ROLE_MUSALLI,
                    "serialNumber" to nextSerial.toLong(),
                    "streakDays" to initialStreak.toLong(),
                    "totalPresentDays" to initialStreak.toLong(),
                    "lastPresentDateKey" to if (markPresentNow) todayDateKey else "",
                    "todayDateKey" to todayDateKey,
                    "todayStatus" to initialStatus,
                    "hasPhoneContact" to cleanPhone.isNotBlank(),
                    "joinedAt" to now,
                    "updatedAt" to now
                )
            )
            batch.set(
                mosqueRef.collection(SUB_PIN_VAULT).document(pinToken),
                mapOf(
                    "memberId" to newId,
                    "role" to CloudMosqueMember.ROLE_MUSALLI,
                    "updatedAt" to now
                )
            )
            if (markPresentNow) {
                batch.set(
                    mosqueRef.collection(SUB_CHECKINS).document("${todayDateKey}_$newId"),
                    mapOf(
                        "uid" to newId,
                        "dateKey" to todayDateKey,
                        "status" to initialStatus,
                        "markedByUid" to actorAuthUid,
                        "submittedByUid" to actorAuthUid,
                        "confirmedByUid" to actorAuthUid,
                        "confirmationStatus" to "CONFIRMED",
                        "confirmedAt" to now,
                        "updatedAt" to now
                    )
                )
            }
            if (cleanPhone.isNotBlank()) {
                batch.set(
                    mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(newId),
                    mapOf(
                        "uid" to newId,
                        "phone" to cleanPhone,
                        "guardianNote" to halka.trim().take(80),
                        "shareWithMembers" to true,
                        "updatedAt" to now
                    )
                )
                val phonePinToken = hashPhonePinVerifier(code, cleanPhone, cleanPin)
                if (phonePinToken.isNotBlank()) {
                    batch.set(
                        mosqueRef.collection(SUB_PHONE_VAULT).document(phonePinToken),
                        mapOf(
                            "memberId" to newId,
                            "role" to CloudMosqueMember.ROLE_MUSALLI,
                            "updatedAt" to now
                        )
                    )
                }
            }
            batch.update(
                mosqueRef,
                mapOf(
                    "memberCount" to nextSerial.toLong(),
                    "presentTodayCount" to (mosque.presentTodayCount + if (markPresentNow) 1 else 0).toLong(),
                    "todayDateKey" to todayDateKey,
                    "updatedAt" to now
                )
            )
            batch.commit().awaitTask()

            CloudMosqueMember(
                uid = newId,
                displayName = cleanName,
                titleBn = cleanTitle,
                halka = halka.trim().take(40),
                ageGroup = if (ageGroup == CloudMosqueMember.AGE_ADULT) CloudMosqueMember.AGE_ADULT else CloudMosqueMember.AGE_YOUTH,
                role = CloudMosqueMember.ROLE_MUSALLI,
                serialNumber = nextSerial,
                streakDays = initialStreak,
                totalPresentDays = initialStreak,
                lastPresentDateKey = if (markPresentNow) todayDateKey else "",
                todayDateKey = todayDateKey,
                todayStatus = initialStatus,
                hasPhoneContact = cleanPhone.isNotBlank(),
                joinedAt = now,
                updatedAt = now,
                memberLoginId = newId,
                authUid = "",
                loginPin = "",
                isOfflineManaged = true,
                hasLoginPin = true
            )
        }
    }

    suspend fun updateMemberProfileAndTitle(
        context: Context,
        mosqueCode: String,
        targetUid: String,
        displayName: String,
        titleBn: String,
        halka: String
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        val actorUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val cleanName = displayName.trim().take(80)
        if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("নাম লিখুন"))
        val cleanTitle = titleBn.trim().take(50).ifBlank { "মুসল্লি" }
        val now = System.currentTimeMillis()
        return runCatching {
            Firebase.firestore.collection(COL_MOSQUES).document(code)
                .collection(SUB_MEMBERS).document(targetUid)
                .update(
                    mapOf(
                        "displayName" to cleanName,
                        "titleBn" to cleanTitle,
                        "halka" to halka.trim().take(40),
                        "updatedAt" to now
                    )
                )
                .awaitTask()
            val savedMemberId = getSavedUid(context)
            if (targetUid == savedMemberId || targetUid == actorUid) {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_MY_DISPLAY_NAME, cleanName)
                    .putString(KEY_MY_TITLE_BN, cleanTitle)
                    .apply()
            }
        }
    }

    suspend fun updateMemberDetailsByStaff(
        context: Context,
        mosqueCode: String,
        targetUid: String,
        displayName: String,
        titleBn: String,
        villageOrArea: String,
        phone: String
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val cleanName = displayName.trim().take(80)
        if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("মুসল্লির নাম লিখুন"))
        val cleanTitle = titleBn.trim().take(50).ifBlank { "মুসল্লি" }
        val cleanArea = villageOrArea.trim().take(60)
        val cleanPhone = sanitizeMobilePhoneInput(phone)
        val now = System.currentTimeMillis()
        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)
            val batch = db.batch()
            batch.update(
                mosqueRef.collection(SUB_MEMBERS).document(targetUid),
                mapOf(
                    "displayName" to cleanName,
                    "titleBn" to cleanTitle,
                    "halka" to cleanArea,
                    "hasPhoneContact" to cleanPhone.isNotBlank(),
                    "updatedAt" to now
                )
            )
            if (cleanPhone.isNotBlank()) {
                batch.set(
                    mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(targetUid),
                    mapOf(
                        "uid" to targetUid,
                        "phone" to cleanPhone,
                        "guardianNote" to cleanArea,
                        "shareWithMembers" to true,
                        "updatedAt" to now
                    ),
                    SetOptions.merge()
                )
            }
            batch.commit().awaitTask()
        }
    }

    suspend fun deleteMemberByStaff(
        context: Context,
        mosque: CloudMosque,
        targetMember: CloudMosqueMember
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosque.joinCode)
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val isFounder = targetMember.role == CloudMosqueMember.ROLE_IMAM && (
            targetMember.serialNumber == 1 ||
                (mosque.adminMemberId.isNotBlank() && targetMember.uid == mosque.adminMemberId) ||
                targetMember.uid == mosque.adminUid
            )
        if (isFounder) {
            return Result.failure(IllegalStateException("মসজিদের মূল অ্যাডমিনকে মুছে ফেলা যাবে না"))
        }
        val now = System.currentTimeMillis()
        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)
            val batch = db.batch()
            batch.delete(mosqueRef.collection(SUB_MEMBERS).document(targetMember.uid))
            batch.update(
                mosqueRef,
                mapOf(
                    "memberCount" to (mosque.memberCount - 1).coerceAtLeast(1).toLong(),
                    "updatedAt" to now
                )
            )
            batch.commit().awaitTask()
        }
    }

    /**
     * Self-service Google Play compliant selective data/account deletion inside a mosque.
     * Verifies the caller's secret PIN server-side against pinVault BEFORE deleting anything,
     * so wrong PINs fail with PERMISSION_DENIED and zero data is removed.
     */
    suspend fun deleteOwnMemberAccountAndData(
        context: Context,
        mosque: CloudMosque,
        myMember: CloudMosqueMember,
        confirmPinRaw: String,
        deletePhone: Boolean = true,
        deleteAccount: Boolean = true
    ): Result<String> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        if (!deletePhone && !deleteAccount) {
            return Result.failure(IllegalArgumentException("কোন ডেটা মুছতে চান নির্বাচন করুন"))
        }
        val code = sanitizeJoinCode(mosque.joinCode)
        if (code.length < 4) return Result.failure(IllegalArgumentException("মসজিদ কোড সঠিক নয়"))
        val cleanPin = normalizeDigitsToAscii(confirmPinRaw).trim().filter { it in '0'..'9' }
        if (cleanPin.length !in 4..6) {
            return Result.failure(IllegalArgumentException("নিশ্চিত করতে ৪–৬ সংখ্যার গোপন পিন দিন"))
        }
        val actorUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        if (deleteAccount) {
            val isFounder = myMember.role == CloudMosqueMember.ROLE_IMAM && (
                myMember.serialNumber == 1 ||
                    (mosque.adminMemberId.isNotBlank() && myMember.uid == mosque.adminMemberId) ||
                    myMember.uid == mosque.adminUid
                )
            if (isFounder) {
                return Result.failure(
                    IllegalStateException("মূল অ্যাডমিন সরাসরি অ্যাকাউন্ট মুছতে পারবেন না। ইমেইলে (iqrauserhelp@gmail.com) অনুরোধ করুন।")
                )
            }
        }
        val now = System.currentTimeMillis()
        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)

            // Mandatory server-side PIN check via pinVault rule before removing any data
            val pinToken = hashPinVerifier(code, myMember.uid, cleanPin)
            try {
                mosqueRef.collection(SUB_AUTH_LINKS).document(actorUid)
                    .set(
                        mapOf(
                            "authUid" to actorUid,
                            "memberId" to myMember.uid,
                            "role" to myMember.role,
                            "pinProof" to pinToken,
                            "updatedAt" to now
                        )
                    ).awaitTask()
            } catch (sec: Exception) {
                val fsCode = (sec as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
                if (fsCode == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    error("ভুল পিন! সঠিক গোপন পিন দিয়ে চেষ্টা করুন।")
                } else {
                    throw sec
                }
            }

            // Read own phone before deleting contact so hashed phoneVault entry can be cleaned up
            val savedPhone = runCatching {
                mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(myMember.uid)
                    .get().awaitTask().getString("phone")?.trim().orEmpty()
            }.getOrDefault("")

            if (deletePhone || deleteAccount) {
                if (savedPhone.isNotBlank()) {
                    runCatching {
                        val phonePinToken = hashPhonePinVerifier(code, savedPhone, cleanPin)
                        if (phonePinToken.isNotBlank()) {
                            mosqueRef.collection(SUB_PHONE_VAULT).document(phonePinToken).delete().awaitTask()
                        }
                    }
                }
                runCatching {
                    mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(myMember.uid).delete().awaitTask()
                }
            }

            if (deleteAccount) {
                runCatching {
                    mosqueRef.collection(SUB_PIN_VAULT).document(pinToken).delete().awaitTask()
                }
                runCatching {
                    mosqueRef.collection(SUB_AUTH_LINKS).document(actorUid).delete().awaitTask()
                }
                mosqueRef.collection(SUB_MEMBERS).document(myMember.uid).delete().awaitTask()
                runCatching {
                    mosqueRef.update(
                        mapOf(
                            "memberCount" to (mosque.memberCount - 1).coerceAtLeast(1).toLong(),
                            "updatedAt" to now
                        )
                    ).awaitTask()
                }
                clearConnection(context, resetAuthIdentity = true)
                "অ্যাকাউন্ট ও নির্বাচিত ডেটা মুছে ফেলা হয়েছে ✓"
            } else {
                runCatching {
                    mosqueRef.collection(SUB_MEMBERS).document(myMember.uid)
                        .update(
                            mapOf(
                                "hasPhoneContact" to false,
                                "updatedAt" to now
                            )
                        ).awaitTask()
                }
                "মোবাইল নম্বর মুছে ফেলা হয়েছে ✓"
            }
        }
    }

    suspend fun fetchMemberCheckinHistory(
        context: Context,
        mosqueCode: String,
        memberUid: String,
        limit: Int = 30
    ): Result<List<CloudMosqueCheckin>> {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || memberUid.isBlank()) return Result.success(emptyList())
        return runCatching {
            val localRows = runCatching {
                val dao = DeenlipiDatabase.getInstance(context.applicationContext).dao()
                dao.getPendingSyncQueueOnce(limit = 50)
                    .filter { it.entityType == SyncWorker.ENTITY_MOSQUE_CHECKIN }
                    .mapNotNull { item ->
                        runCatching {
                            val obj = org.json.JSONObject(item.payload)
                            if (obj.optString("memberUid") == memberUid) {
                                val dk = obj.optString("dateKey")
                                CloudMosqueCheckin(
                                    id = "${dk}_$memberUid",
                                    uid = memberUid,
                                    dateKey = dk,
                                    status = obj.optString("status", CloudMosqueMember.STATUS_PRESENT),
                                    confirmationStatus = "OFFLINE_PENDING",
                                    updatedAt = item.updatedAt
                                )
                            } else null
                        }.getOrNull()
                    }
            }.getOrDefault(emptyList())

            val remoteRows = if (NetworkConnectivityObserver.isInternetConnected(context) && isFirebaseAvailable(context)) {
                runCatching {
                    Firebase.firestore.collection(COL_MOSQUES).document(code)
                        .collection(SUB_CHECKINS)
                        .whereEqualTo("uid", memberUid)
                        .limit(limit.toLong())
                        .get()
                        .awaitTask()
                        .documents
                        .map { doc ->
                            val d = doc.data.orEmpty()
                            CloudMosqueCheckin(
                                id = doc.id,
                                uid = d["uid"] as? String ?: memberUid,
                                dateKey = d["dateKey"] as? String ?: "",
                                status = d["status"] as? String ?: CloudMosqueMember.STATUS_ABSENT,
                                markedByUid = d["markedByUid"] as? String ?: "",
                                submittedByUid = d["submittedByUid"] as? String ?: "",
                                confirmedByUid = d["confirmedByUid"] as? String ?: "",
                                confirmationStatus = d["confirmationStatus"] as? String ?: "CONFIRMED",
                                updatedAt = (d["updatedAt"] as? Number)?.toLong() ?: 0L
                            )
                        }
                }.getOrDefault(emptyList())
            } else emptyList()

            val merged = LinkedHashMap<String, CloudMosqueCheckin>()
            remoteRows.forEach { if (it.dateKey.isNotBlank()) merged[it.dateKey] = it }
            localRows.forEach { if (it.dateKey.isNotBlank()) merged[it.dateKey] = it }
            merged.values.sortedByDescending { it.dateKey }.take(limit)
        }
    }

    suspend fun queueLocalAttendanceForCloudSync(
        context: Context,
        mosqueCode: String,
        memberId: String,
        memberName: String,
        dateKey: String,
        status: String?,
        isStaffAction: Boolean = true
    ) {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || memberId.isBlank() || dateKey.isBlank()) return
        val effectiveStatus = when (status?.uppercase()) {
            "PRESENT", "PRESENT_ON_TIME" -> CloudMosqueMember.STATUS_PRESENT
            "PRESENT_LATE" -> CloudMosqueMember.STATUS_PRESENT_LATE
            else -> CloudMosqueMember.STATUS_ABSENT
        }
        val now = System.currentTimeMillis()
        runCatching {
            val dao = DeenlipiDatabase.getInstance(context.applicationContext).dao()
            dao.upsertLocalAttendance(
                LocalAttendanceEntity(
                    id = "${dateKey}_$memberId",
                    dateKey = dateKey,
                    personId = memberId,
                    personName = memberName.ifBlank { "মুসল্লি" },
                    status = effectiveStatus,
                    notes = if (isStaffAction) "CONFIRMED_LOCAL" else "PENDING_LOCAL",
                    synced = false,
                    updatedAt = now
                )
            )
            val actor = runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty().ifBlank { getSavedUid(context) }
            dao.upsertSyncQueue(
                SyncWorker.enqueueCheckinSync(
                    context = context,
                    mosqueCode = code,
                    dateKey = dateKey,
                    memberUid = memberId,
                    status = effectiveStatus,
                    isStaffAction = isStaffAction,
                    submittedByUid = actor
                )
            )
            SyncWorker.enqueueImmediateSync(context)
        }
    }

    suspend fun loadLocalOfflineStatusesForDate(
        context: Context,
        dateKey: String
    ): Map<String, String> {
        return runCatching {
            val dao = DeenlipiDatabase.getInstance(context.applicationContext).dao()
            dao.getLocalAttendanceForDateOnce(dateKey)
                .filter { !it.synced }
                .associate { it.personId to it.status }
        }.getOrDefault(emptyMap())
    }

    private val BASE_DAILY_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun isBaseDailyDateKey(dateKey: String): Boolean = BASE_DAILY_DATE_REGEX.matches(dateKey.trim())

    /**
     * Computes exact unique present days and current consecutive streak from confirmed daily
     * (yyyy-MM-dd) check-in records. Excludes multi-waqt suffix keys so a single day can never
     * be double-counted.
     */
    fun computeExactStatsFromDailyCheckins(
        checkins: List<CloudMosqueCheckin>,
        todayDateKey: String = BengaliFormat.todayDateKey()
    ): Pair<Int, Int> {
        val dailyConfirmed = checkins
            .filter { isBaseDailyDateKey(it.dateKey) && it.dateKey <= todayDateKey && it.confirmationStatus == "CONFIRMED" }
            .groupBy { it.dateKey }
            .mapValues { (_, rows) -> rows.maxByOrNull { it.updatedAt }!! }

        val presentDates = dailyConfirmed
            .filter { (_, c) -> c.status == CloudMosqueMember.STATUS_PRESENT || c.status == CloudMosqueMember.STATUS_PRESENT_LATE }
            .keys
            .toSet()

        val totalPresent = presentDates.size
        if (totalPresent == 0) return 0 to 0

        // Walk backwards from today (allowing today to be pending) counting consecutive present/excused days
        var streak = 0
        var cursor = todayDateKey
        if (cursor !in presentDates && dailyConfirmed[cursor]?.status != CloudMosqueMember.STATUS_EXCUSED) {
            // If today is absent explicitly, streak is broken; if unmarked/pending, check from yesterday
            if (dailyConfirmed[cursor]?.status == CloudMosqueMember.STATUS_ABSENT) {
                return totalPresent to 0
            }
            cursor = DawahRijalulFajrService.shiftDateKey(cursor, -1)
        }
        var guard = 0
        while (guard < 365) {
            guard++
            val row = dailyConfirmed[cursor]
            when {
                cursor in presentDates -> {
                    streak++
                    cursor = DawahRijalulFajrService.shiftDateKey(cursor, -1)
                }
                row?.status == CloudMosqueMember.STATUS_EXCUSED -> {
                    cursor = DawahRijalulFajrService.shiftDateKey(cursor, -1)
                }
                else -> break
            }
        }
        return totalPresent to streak
    }

    /**
     * Uploads historical per-date local attendance records into mosques/{code}/checkins/{dateKey}_{memberUid}
     * in chunked batches so migrating from offline Room to a live mosque never loses past dates.
     * Strictly idempotent (document ID = "{dateKey}_{memberUid}").
     */
    suspend fun uploadHistoricalCheckinsBatch(
        context: Context,
        mosqueCode: String,
        memberUid: String,
        records: List<com.iqra.deenlipi.data.RijalulFajrAttendanceEntity>
    ): Result<Int> {
        if (records.isEmpty() || memberUid.isBlank()) return Result.success(0)
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4) return Result.success(0)
        if (!NetworkConnectivityObserver.isInternetConnected(context) || !isFirebaseAvailable(context)) {
            return Result.success(0)
        }
        val actorUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val now = System.currentTimeMillis()
        val uniqueRecords = records
            .filter { it.dateKey.isNotBlank() }
            .distinctBy { it.dateKey }
            .take(180)
        if (uniqueRecords.isEmpty()) return Result.success(0)

        return runCatching {
            val db = Firebase.firestore
            val checkinsCol = db.collection(COL_MOSQUES).document(code).collection(SUB_CHECKINS)
            var uploaded = 0
            uniqueRecords.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { rec ->
                    val mappedStatus = when (rec.status) {
                        DawahRijalulFajrService.ATTENDANCE_PRESENT -> CloudMosqueMember.STATUS_PRESENT
                        DawahRijalulFajrService.ATTENDANCE_EXCUSED -> CloudMosqueMember.STATUS_EXCUSED
                        else -> CloudMosqueMember.STATUS_ABSENT
                    }
                    batch.set(
                        checkinsCol.document("${rec.dateKey}_$memberUid"),
                        mapOf(
                            "uid" to memberUid,
                            "dateKey" to rec.dateKey,
                            "status" to mappedStatus,
                            "markedByUid" to actorUid,
                            "submittedByUid" to actorUid,
                            "confirmedByUid" to actorUid,
                            "confirmationStatus" to "CONFIRMED",
                            "confirmedAt" to (rec.updatedAt.takeIf { it > 0L } ?: now),
                            "updatedAt" to (rec.updatedAt.takeIf { it > 0L } ?: now)
                        ),
                        SetOptions.merge()
                    )
                    uploaded++
                }
                batch.commit().awaitTask()
            }
            uploaded
        }
    }

    /**
     * Reconciles a member's totalPresentDays & streakDays directly from unique confirmed daily
     * Firestore check-in documents (single source of truth). Never deletes historical check-in docs.
     */
    suspend fun reconcileMemberStatsFromCheckins(
        context: Context,
        mosqueCode: String,
        memberUid: String,
        todayDateKey: String = BengaliFormat.todayDateKey()
    ): Result<Pair<Int, Int>> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || memberUid.isBlank()) return Result.failure(IllegalArgumentException("অবৈধ তথ্য"))
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        return runCatching {
            val history = fetchMemberCheckinHistory(context, code, memberUid, limit = 180).getOrThrow()
            val (exactTotal, exactStreak) = computeExactStatsFromDailyCheckins(history, todayDateKey)
            val now = System.currentTimeMillis()
            val latestPresentKey = history
                .filter {
                    isBaseDailyDateKey(it.dateKey) &&
                        it.confirmationStatus == "CONFIRMED" &&
                        (it.status == CloudMosqueMember.STATUS_PRESENT || it.status == CloudMosqueMember.STATUS_PRESENT_LATE)
                }
                .maxByOrNull { it.dateKey }
                ?.dateKey
                .orEmpty()
            val patch = mutableMapOf<String, Any>(
                "totalPresentDays" to exactTotal.toLong(),
                "streakDays" to exactStreak.toLong(),
                "updatedAt" to now
            )
            if (latestPresentKey.isNotBlank()) {
                patch["lastPresentDateKey"] = latestPresentKey
            }
            Firebase.firestore.collection(COL_MOSQUES).document(code)
                .collection(SUB_MEMBERS).document(memberUid)
                .update(patch)
                .awaitTask()
            exactTotal to exactStreak
        }
    }

    suspend fun recordCheckIn(
        context: Context,
        mosqueCode: String,
        member: CloudMosqueMember,
        newStatus: String,
        dateKey: String,
        allMembersSnapshot: List<CloudMosqueMember>,
        isStaffActor: Boolean = false
    ): Result<Unit> {
        val code = sanitizeJoinCode(mosqueCode)
        val now = System.currentTimeMillis()
        val isRemovingAttendance = newStatus == CloudMosqueMember.STATUS_ABSENT
        val effectiveStatus = if (isStaffActor || isRemovingAttendance) newStatus else CloudMosqueMember.STATUS_PENDING

        // Offline-first fallback: persist locally + queue in Room SyncQueue for automatic upload
        if (!NetworkConnectivityObserver.isInternetConnected(context)) {
            return runCatching {
                val dao = DeenlipiDatabase.getInstance(context.applicationContext).dao()
                dao.upsertLocalAttendance(
                    LocalAttendanceEntity(
                        id = "${dateKey}_${member.uid}",
                        dateKey = dateKey,
                        personId = member.uid,
                        personName = member.displayName,
                        status = effectiveStatus,
                        notes = if (isStaffActor || isRemovingAttendance) "CONFIRMED_LOCAL" else "PENDING_LOCAL",
                        synced = false,
                        updatedAt = now
                    )
                )
                val actor = runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty().ifBlank { getSavedUid(context) }
                dao.upsertSyncQueue(
                    SyncWorker.enqueueCheckinSync(
                        context = context,
                        mosqueCode = code,
                        dateKey = dateKey,
                        memberUid = member.uid,
                        status = effectiveStatus,
                        isStaffAction = isStaffActor,
                        submittedByUid = actor
                    )
                )
                SyncWorker.enqueueImmediateSync(context)
            }
        }

        val actorUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }

        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)
            val memberRef = mosqueRef.collection(SUB_MEMBERS).document(member.uid)
            val checkinRef = mosqueRef.collection(SUB_CHECKINS).document("${dateKey}_${member.uid}")
            val isBaseDailyKey = isBaseDailyDateKey(dateKey)

            // Self-heal caller's own authLink before staff write so Firestore Rules always see fresh IMAM/DEPUTY role
            if (isStaffActor) {
                val mySavedId = getSavedUid(context)
                val myMemberSnap = allMembersSnapshot.firstOrNull {
                    it.authUid == actorUid || (mySavedId.isNotBlank() && it.uid == mySavedId)
                }
                if (myMemberSnap != null && myMemberSnap.authUid == actorUid) {
                    syncOwnAuthLinkRoleIfNeeded(context, code, myMemberSnap)
                }
            }

            try {
                db.runTransaction { tx ->
                    val mosqueSnap = tx.get(mosqueRef)
                    val memberSnap = tx.get(memberRef)
                    val prevCheckinSnap = tx.get(checkinRef)

                    val liveMosque = parseMosque(mosqueSnap.id, mosqueSnap.data.orEmpty())
                    val liveMember = parseMember(memberSnap.id, memberSnap.data.orEmpty())
                    val staffVerified = isStaffActor

                    val finalStatus = if (staffVerified || isRemovingAttendance) newStatus else CloudMosqueMember.STATUS_PENDING
                    val prevStatus = if (prevCheckinSnap.exists()) {
                        prevCheckinSnap.getString("status") ?: CloudMosqueMember.STATUS_ABSENT
                    } else if (liveMember.todayDateKey == dateKey) {
                        liveMember.todayStatus
                    } else {
                        CloudMosqueMember.STATUS_ABSENT
                    }
                    val prevConfirmed = if (prevCheckinSnap.exists()) {
                        prevCheckinSnap.getString("confirmationStatus") ?: "PENDING"
                    } else if (prevStatus == CloudMosqueMember.STATUS_PRESENT || prevStatus == CloudMosqueMember.STATUS_PRESENT_LATE) {
                        "CONFIRMED"
                    } else {
                        "PENDING"
                    }

                    val wasCountedPresent = (prevStatus == CloudMosqueMember.STATUS_PRESENT || prevStatus == CloudMosqueMember.STATUS_PRESENT_LATE) &&
                        prevConfirmed == "CONFIRMED"
                    val isNowPresent = staffVerified &&
                        (finalStatus == CloudMosqueMember.STATUS_PRESENT || finalStatus == CloudMosqueMember.STATUS_PRESENT_LATE)

                    val deltaPresent = if (isBaseDailyKey) {
                        when {
                            !wasCountedPresent && isNowPresent -> 1
                            wasCountedPresent && !isNowPresent -> -1
                            else -> 0
                        }
                    } else 0

                    val nextTotal = (liveMember.totalPresentDays + deltaPresent).coerceAtLeast(0)
                    val nextStreak = if (isBaseDailyKey) {
                        when {
                            // Only mutate streak when toggling today/latest day or strictly changing count
                            deltaPresent > 0 -> liveMember.streakDays + 1
                            deltaPresent < 0 -> (liveMember.streakDays - 1).coerceAtLeast(0)
                            else -> liveMember.streakDays
                        }
                    } else liveMember.streakDays
                    val nextLastPresent = if (isBaseDailyKey && isNowPresent && dateKey >= liveMember.lastPresentDateKey) {
                        dateKey
                    } else {
                        liveMember.lastPresentDateKey
                    }

                    val memberPatch = mutableMapOf<String, Any>(
                        "updatedAt" to now
                    )
                    // Only mirror base daily Fajr keys (yyyy-MM-dd) onto todayDateKey/todayStatus
                    // so multi-waqt suffix keys or past historical edits never overwrite today's live status!
                    if (isBaseDailyKey && (liveMember.todayDateKey.isBlank() || dateKey >= liveMember.todayDateKey)) {
                        memberPatch["todayDateKey"] = dateKey
                        memberPatch["todayStatus"] = finalStatus
                    }
                    if (isBaseDailyKey && (staffVerified || isRemovingAttendance) && deltaPresent != 0) {
                        memberPatch["streakDays"] = nextStreak.toLong()
                        memberPatch["totalPresentDays"] = nextTotal.toLong()
                        memberPatch["lastPresentDateKey"] = nextLastPresent
                    }
                    tx.update(memberRef, memberPatch)

                    val existingSubmitter = prevCheckinSnap.getString("submittedByUid").orEmpty().ifBlank { actorUid }
                    val isAutoConfirmed = (staffVerified || isRemovingAttendance) && finalStatus != CloudMosqueMember.STATUS_PENDING
                    val checkinData = mutableMapOf<String, Any>(
                        "uid" to member.uid,
                        "dateKey" to dateKey,
                        "status" to finalStatus,
                        "markedByUid" to actorUid,
                        "submittedByUid" to existingSubmitter,
                        "confirmationStatus" to if (isAutoConfirmed) "CONFIRMED" else "PENDING",
                        "updatedAt" to now
                    )
                    if (isAutoConfirmed) {
                        checkinData["confirmedByUid"] = actorUid
                        checkinData["confirmedAt"] = now
                    } else {
                        checkinData["confirmedByUid"] = ""
                        checkinData["confirmedAt"] = 0L
                    }
                    tx.set(checkinRef, checkinData, SetOptions.merge())

                    if (staffVerified && isBaseDailyKey && (liveMosque.todayDateKey.isBlank() || dateKey >= liveMosque.todayDateKey)) {
                        val basePresent = if (liveMosque.todayDateKey == dateKey) liveMosque.presentTodayCount else 0
                        val totalMembers = liveMosque.memberCount.coerceAtLeast(allMembersSnapshot.size).coerceAtLeast(1)
                        val nextPresentToday = (basePresent + deltaPresent).coerceIn(0, totalMembers)
                        val avgStreak = allMembersSnapshot
                            .map { if (it.uid == member.uid) nextStreak else it.streakDays }
                            .ifEmpty { listOf(nextStreak) }
                            .average()
                        val consistencyPct = MosqueCommunityService.computeMosqueConsistencyPct(
                            nextPresentToday,
                            totalMembers,
                            avgStreak
                        )
                        tx.update(
                            mosqueRef,
                            mapOf(
                                "memberCount" to totalMembers.toLong(),
                                "todayDateKey" to dateKey,
                                "presentTodayCount" to nextPresentToday.toLong(),
                                "consistencyPct" to consistencyPct.toLong(),
                                "updatedAt" to now
                            )
                        )
                    }
                    Unit
                }.awaitTask()
            } catch (err: Exception) {
                val fsCode = (err as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
                if (fsCode == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    val savedId = getSavedUid(context)
                    val myLink = runCatching {
                        mosqueRef.collection(SUB_AUTH_LINKS).document(actorUid).get().awaitTask()
                    }.getOrNull()
                    val linkRole = myLink?.getString("role") ?: "MISSING"
                    val linkMember = myLink?.getString("memberId") ?: "MISSING"
                    val mqSnap = runCatching { mosqueRef.get().awaitTask() }.getOrNull()
                    val isAdminMatch = mqSnap?.getString("adminUid") == actorUid
                    throw IllegalStateException(
                        "অনুমতি পাওয়া যায়নি (PERMISSION_DENIED)। আইডি: $savedId · লিংক: $linkMember/$linkRole · অ্যাডমিন ম্যাচ: $isAdminMatch। অনুগ্রহ করে Firebase Console-এ নতুন firestore.rules Publish করুন।"
                    )
                }
                throw err
            }
        }
    }

    suspend fun updateMosqueJamaatTime(
        context: Context,
        mosqueCode: String,
        newTime: String
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val clean = newTime.trim().take(20).ifBlank { return Result.failure(IllegalArgumentException("সময় লিখুন")) }
        return runCatching {
            Firebase.firestore.collection(COL_MOSQUES).document(code).update(
                mapOf(
                    "fajrJamaatTime" to clean,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).awaitTask()
            RijalulFajrPhotoCardService.saveFajrTime(context, clean)
        }
    }

    /**
     * Updates the mosque display name (Imam or Representative only — enforced by Firestore Rules).
     */
    suspend fun updateMosqueName(
        context: Context,
        mosqueCode: String,
        newName: String
    ): Result<String> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4) return Result.failure(IllegalArgumentException("মসজিদ কোড সঠিক নয়"))
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val cleanName = newName.trim().take(100)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("মসজিদের নাম কমপক্ষে ২ অক্ষরের হতে হবে"))
        }
        val now = System.currentTimeMillis()
        return runCatching {
            Firebase.firestore.collection(COL_MOSQUES).document(code).update(
                mapOf(
                    "name" to cleanName,
                    "updatedAt" to now
                )
            ).awaitTask()
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putString(KEY_CONNECTED_NAME, cleanName)
                .putString("cached_jamaat_name", cleanName)
                .apply()
            cleanName
        }
    }

    /**
     * Changes the signed-in user's own login PIN securely using SHA-256 verifiers in pinVault.
     * - Normalizes Bengali/Arabic/English digits to ASCII.
     * - Deletes old verifier token (immediately revoking old PIN on all devices) & writes new token atomically.
     * - Never stores or transmits plaintext PINs.
     * - Strictly restricted to the member's bound device authUid (enforced by Firestore Rules).
     */
    suspend fun changeOwnMemberPin(
        context: Context,
        mosqueCode: String,
        member: CloudMosqueMember,
        currentPinRaw: String,
        newPinRaw: String
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4) return Result.failure(IllegalArgumentException("মসজিদ কোড সঠিক নয়"))
        val oldPin = normalizeDigitsToAscii(currentPinRaw).trim().filter { it in '0'..'9' }
        val newPin = normalizeDigitsToAscii(newPinRaw).trim().filter { it in '0'..'9' }
        if (oldPin.length < 4 || oldPin.length > 8) {
            return Result.failure(IllegalArgumentException("বর্তমান পিন ৪–৮ সংখ্যার হতে হবে"))
        }
        if (newPin.length < 4 || newPin.length > 8) {
            return Result.failure(IllegalArgumentException("নতুন পিন ৪–৮ সংখ্যার হতে হবে"))
        }
        if (oldPin == newPin) {
            return Result.failure(IllegalArgumentException("নতুন পিন আগের পিন থেকে আলাদা হতে হবে"))
        }
        val actorUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        if (member.authUid.isNotBlank() && member.authUid != actorUid) {
            return Result.failure(IllegalStateException("নিরাপত্তার জন্য শুধু নিজের আইডির পিন পরিবর্তন করা যাবে"))
        }

        val oldToken = hashPinVerifier(code, member.uid, oldPin)
        val newToken = hashPinVerifier(code, member.uid, newPin)
        val now = System.currentTimeMillis()
        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)
            val batch = db.batch()
            // Revoke old PIN verifier and register new SHA-256 verifier atomically
            batch.delete(mosqueRef.collection(SUB_PIN_VAULT).document(oldToken))
            batch.set(
                mosqueRef.collection(SUB_PIN_VAULT).document(newToken),
                mapOf(
                    "memberId" to member.uid,
                    "role" to member.role,
                    "updatedAt" to now
                )
            )
            val memberUpdates = mutableMapOf<String, Any>(
                "hasLoginPin" to true,
                "authUid" to actorUid,
                "updatedAt" to now
            )
            if (member.loginPin.isNotBlank()) {
                memberUpdates["loginPin"] = FieldValue.delete()
            }
            batch.update(mosqueRef.collection(SUB_MEMBERS).document(member.uid), memberUpdates)
            batch.set(
                mosqueRef.collection(SUB_AUTH_LINKS).document(actorUid),
                mapOf(
                    "authUid" to actorUid,
                    "memberId" to member.uid,
                    "role" to member.role,
                    "updatedAt" to now
                )
            )
            batch.commit().awaitTask()
            // Keep hashed phoneVault index synchronized when member changes their own PIN
            runCatching {
                val contactSnap = mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(member.uid).get().awaitTask()
                val existingPhone = contactSnap.getString("phone")?.trim().orEmpty()
                if (existingPhone.isNotBlank()) {
                    val oldPhoneToken = hashPhonePinVerifier(code, existingPhone, oldPin)
                    val newPhoneToken = hashPhonePinVerifier(code, existingPhone, newPin)
                    val pvBatch = db.batch()
                    if (oldPhoneToken.isNotBlank()) {
                        pvBatch.delete(mosqueRef.collection(SUB_PHONE_VAULT).document(oldPhoneToken))
                    }
                    if (newPhoneToken.isNotBlank()) {
                        pvBatch.set(
                            mosqueRef.collection(SUB_PHONE_VAULT).document(newPhoneToken),
                            mapOf(
                                "memberId" to member.uid,
                                "role" to member.role,
                                "updatedAt" to now
                            )
                        )
                    }
                    pvBatch.commit().awaitTask()
                }
            }
            Unit
        }
    }

    /**
     * Allows Imam or Representative (Deputy) to issue a new login PIN for a non-founder member
     * who forgot their PIN (or a legacy member missing a pinVault verifier). Zero plaintext PINs
     * are ever stored; strictly writes a SHA-256 verifier into pinVault/{newToken}.
     */
    suspend fun resetMemberPinByStaff(
        context: Context,
        mosqueCode: String,
        targetMember: CloudMosqueMember,
        newPinRaw: String
    ): Result<String> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4) return Result.failure(IllegalArgumentException("মসজিদ কোড সঠিক নয়"))
        val newPin = normalizeDigitsToAscii(newPinRaw).trim().filter { it in '0'..'9' }
        if (newPin.length < 4 || newPin.length > 8) {
            return Result.failure(IllegalArgumentException("নতুন পিন ৪–৮ সংখ্যার হতে হবে"))
        }
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val newToken = hashPinVerifier(code, targetMember.uid, newPin)
        val now = System.currentTimeMillis()
        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)
            val batch = db.batch()
            batch.set(
                mosqueRef.collection(SUB_PIN_VAULT).document(newToken),
                mapOf(
                    "memberId" to targetMember.uid,
                    "role" to targetMember.role,
                    "updatedAt" to now
                )
            )
            batch.update(
                mosqueRef.collection(SUB_MEMBERS).document(targetMember.uid),
                mapOf(
                    "updatedAt" to now
                )
            )
            batch.commit().awaitTask()
            // Update hashed phoneVault entry for staff-reset PIN if member has a saved phone
            runCatching {
                val contactSnap = mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(targetMember.uid).get().awaitTask()
                val existingPhone = contactSnap.getString("phone")?.trim().orEmpty()
                val newPhoneToken = if (existingPhone.isNotBlank()) hashPhonePinVerifier(code, existingPhone, newPin) else ""
                if (newPhoneToken.isNotBlank()) {
                    mosqueRef.collection(SUB_PHONE_VAULT).document(newPhoneToken)
                        .set(
                            mapOf(
                                "memberId" to targetMember.uid,
                                "role" to targetMember.role,
                                "updatedAt" to now
                            )
                        ).awaitTask()
                }
            }
            newPin
        }
    }

    /**
     * Updates the full 5-waqt + Jummah 24-hour Jamaat timetable on mosques/{code} (Imam/Deputy only).
     * Connected Musallis receive it in real-time and auto-reschedule their Auto-Silent windows if enabled.
     */
    suspend fun updateMosqueJamaatSchedule(
        context: Context,
        mosqueCode: String,
        fajr24: String,
        dhuhr24: String,
        asr24: String,
        maghrib24: String,
        isha24: String,
        jummah24: String = ""
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4) return Result.failure(IllegalArgumentException("মসজিদ কোড সঠিক নয়"))
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val hhmmRegex = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
        fun cleanTime(raw: String, fallback: String): String {
            val t = raw.trim().take(5)
            return if (hhmmRegex.matches(t)) t else fallback
        }
        val f = cleanTime(fajr24, "05:15")
        val d = cleanTime(dhuhr24, "13:15")
        val a = cleanTime(asr24, "16:30")
        val m = cleanTime(maghrib24, "17:45")
        val i = cleanTime(isha24, "20:00")
        val j = jummah24.trim().take(5).let { if (hhmmRegex.matches(it)) it else "" }
        val fajrBn = BengaliFormat.formatTime24ToBn12(f).take(20)
        val now = System.currentTimeMillis()
        return runCatching {
            val patch = mutableMapOf<String, Any>(
                "fajrJamaatTime" to fajrBn,
                "fajrJamaat24" to f,
                "dhuhrJamaat24" to d,
                "asrJamaat24" to a,
                "maghribJamaat24" to m,
                "ishaJamaat24" to i,
                "updatedAt" to now
            )
            if (j.isNotBlank()) patch["jummahJamaat24"] = j
            Firebase.firestore.collection(COL_MOSQUES).document(code)
                .update(patch)
                .awaitTask()
            RijalulFajrPhotoCardService.saveFajrTime(context, fajrBn)
            saveCachedMosqueJamaatSchedule(
                context = context,
                mosqueCode = code,
                mosqueName = getConnectedMosqueName(context),
                fajr24 = f,
                dhuhr24 = d,
                asr24 = a,
                maghrib24 = m,
                isha24 = i,
                jummah24 = j
            )
        }
    }

    fun saveCachedMosqueJamaatSchedule(
        context: Context,
        mosqueCode: String,
        mosqueName: String,
        fajr24: String,
        dhuhr24: String,
        asr24: String,
        maghrib24: String,
        isha24: String,
        jummah24: String = ""
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("cached_jamaat_code", sanitizeJoinCode(mosqueCode))
            .putString("cached_jamaat_name", mosqueName)
            .putString("cached_jamaat_fajr24", fajr24)
            .putString("cached_jamaat_dhuhr24", dhuhr24)
            .putString("cached_jamaat_asr24", asr24)
            .putString("cached_jamaat_maghrib24", maghrib24)
            .putString("cached_jamaat_isha24", isha24)
            .putString("cached_jamaat_jummah24", jummah24)
            .putLong("cached_jamaat_updated_at", System.currentTimeMillis())
            .apply()
    }

    fun getCachedMosqueJamaatSchedule(context: Context): Map<String, String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return mapOf(
            "code" to (prefs.getString("cached_jamaat_code", "") ?: ""),
            "name" to (prefs.getString("cached_jamaat_name", "") ?: ""),
            "fajr" to (prefs.getString("cached_jamaat_fajr24", "") ?: ""),
            "dhuhr" to (prefs.getString("cached_jamaat_dhuhr24", "") ?: ""),
            "asr" to (prefs.getString("cached_jamaat_asr24", "") ?: ""),
            "maghrib" to (prefs.getString("cached_jamaat_maghrib24", "") ?: ""),
            "isha" to (prefs.getString("cached_jamaat_isha24", "") ?: ""),
            "jummah" to (prefs.getString("cached_jamaat_jummah24", "") ?: "")
        )
    }

    suspend fun postNotice(
        context: Context,
        mosqueCode: String,
        authorName: String,
        authorTitle: String,
        message: String,
        isImportant: Boolean = true,
        dateLabel: String = BengaliFormat.todayDateKey()
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        val cleanMsg = message.trim().take(500)
        if (cleanMsg.isBlank()) return Result.failure(IllegalArgumentException("নোটিশ লিখুন"))
        val uid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val now = System.currentTimeMillis()
        return runCatching {
            Firebase.firestore.collection(COL_MOSQUES).document(code)
                .collection(SUB_NOTICES)
                .add(
                    mapOf(
                        "authorUid" to uid,
                        "authorName" to authorName.trim().take(80).ifBlank { "ইমাম সাহেব" },
                        "authorTitle" to authorTitle.trim().take(50).ifBlank { "ইমাম / প্রতিনিধি" },
                        "message" to cleanMsg,
                        "isImportant" to isImportant,
                        "dateLabel" to dateLabel.take(32),
                        "createdAt" to now
                    )
                )
                .awaitTask()
            // Avoid notifying author's own device twice for this notice
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_LAST_SEEN_NOTICE_AT, now)
                .apply()
        }
    }

    suspend fun deleteNotice(context: Context, mosqueCode: String, noticeId: String): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        return runCatching {
            Firebase.firestore.collection(COL_MOSQUES).document(code)
                .collection(SUB_NOTICES)
                .document(noticeId)
                .delete()
                .awaitTask()
        }
    }

    suspend fun sendChatMessage(
        context: Context,
        mosqueCode: String,
        senderName: String,
        senderRole: String,
        senderTitle: String,
        text: String
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        val cleanText = text.trim().take(500)
        if (cleanText.isBlank()) return Result.failure(IllegalArgumentException("বার্তা লিখুন"))
        val uid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val safeRole = when (senderRole) {
            CloudMosqueMember.ROLE_IMAM, CloudMosqueMember.ROLE_DEPUTY -> senderRole
            else -> CloudMosqueMember.ROLE_MUSALLI
        }
        val cleanTitle = senderTitle.trim().take(50).ifBlank {
            when (safeRole) {
                CloudMosqueMember.ROLE_IMAM -> "ইমাম"
                CloudMosqueMember.ROLE_DEPUTY -> "প্রতিনিধি"
                else -> "মুসল্লি"
            }
        }
        return runCatching {
            Firebase.firestore.collection(COL_MOSQUES).document(code)
                .collection(SUB_MESSAGES)
                .add(
                    mapOf(
                        "senderUid" to uid,
                        "senderName" to senderName.trim().take(80).ifBlank { "মুসল্লি" },
                        "senderRole" to safeRole,
                        "senderTitle" to cleanTitle,
                        "text" to cleanText,
                        "createdAt" to System.currentTimeMillis()
                    )
                )
                .awaitTask()
        }
    }

    suspend fun deleteChatMessage(context: Context, mosqueCode: String, messageId: String): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        return runCatching {
            Firebase.firestore.collection(COL_MOSQUES).document(code)
                .collection(SUB_MESSAGES)
                .document(messageId)
                .delete()
                .awaitTask()
        }
    }

    suspend fun saveMemberDawahLog(
        context: Context,
        mosqueCode: String,
        targetUid: String,
        memberName: String,
        dateKey: String,
        todayTarget: Int,
        invitedToday: Int,
        broughtToday: Int,
        nextDayTarget: Int
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        val actorUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val docId = "${dateKey}_$targetUid"
        return runCatching {
            Firebase.firestore.collection(COL_MOSQUES).document(code)
                .collection(SUB_DAWAH_LOGS)
                .document(docId)
                .set(
                    mapOf(
                        "uid" to targetUid,
                        "memberName" to memberName.trim().take(80).ifBlank { "মুসল্লি" },
                        "dateKey" to dateKey.take(16),
                        "todayTarget" to todayTarget.coerceIn(0, 500).toLong(),
                        "invitedToday" to invitedToday.coerceIn(0, 500).toLong(),
                        "broughtToday" to broughtToday.coerceIn(0, 500).toLong(),
                        "nextDayTarget" to nextDayTarget.coerceIn(0, 500).toLong(),
                        "recordedByUid" to actorUid,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .awaitTask()
        }
    }

    /**
     * Allows BOTH Imam and Representative (Deputy) to appoint another non-founder member as
     * IMAM (co-admin), DEPUTY (representative), or regular MUSALLI.
     */
    suspend fun appointMemberRole(
        context: Context,
        mosque: CloudMosque,
        actorMember: CloudMosqueMember?,
        targetMember: CloudMosqueMember,
        newRole: String
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosque.joinCode)
        val actorAuthUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val canManage = mosque.isManager(actorAuthUid) ||
            actorMember?.role == CloudMosqueMember.ROLE_IMAM ||
            actorMember?.role == CloudMosqueMember.ROLE_DEPUTY
        if (!canManage) {
            return Result.failure(IllegalStateException("শুধুমাত্র ইমাম বা প্রতিনিধি পদবি/দায়িত্ব নির্ধারণ করতে পারবেন"))
        }
        val safeRole = when (newRole) {
            CloudMosqueMember.ROLE_IMAM, CloudMosqueMember.ROLE_DEPUTY -> newRole
            else -> CloudMosqueMember.ROLE_MUSALLI
        }
        val isFounder = targetMember.role == CloudMosqueMember.ROLE_IMAM && (
            targetMember.serialNumber == 1 ||
                (mosque.adminMemberId.isNotBlank() && targetMember.uid == mosque.adminMemberId) ||
                targetMember.uid == mosque.adminUid
            )
        if (isFounder && safeRole != CloudMosqueMember.ROLE_IMAM) {
            return Result.failure(IllegalStateException("প্রতিষ্ঠাতা ইমামের পদবি পরিবর্তন করা যাবে না"))
        }

        val targetAuth = targetMember.authUid.trim()
        val nextCoAdmins = if (targetAuth.isNotBlank()) {
            when (safeRole) {
                CloudMosqueMember.ROLE_IMAM -> (mosque.coAdminUids + targetAuth).distinct().take(15)
                else -> mosque.coAdminUids.filterNot { it == targetAuth }
            }
        } else mosque.coAdminUids

        val nextDeputies = if (targetAuth.isNotBlank()) {
            when (safeRole) {
                CloudMosqueMember.ROLE_DEPUTY -> (mosque.deputyUids + targetAuth).distinct().take(10)
                else -> mosque.deputyUids.filterNot { it == targetAuth }
            }
        } else mosque.deputyUids

        val defaultTitle = when (safeRole) {
            CloudMosqueMember.ROLE_IMAM -> "ইমাম"
            CloudMosqueMember.ROLE_DEPUTY -> "প্রতিনিধি"
            else -> "মুসল্লি"
        }
        val now = System.currentTimeMillis()
        return runCatching {
            val db = Firebase.firestore
            val mosqueRef = db.collection(COL_MOSQUES).document(code)
            val batch = db.batch()
            batch.update(
                mosqueRef,
                mapOf(
                    "coAdminUids" to nextCoAdmins,
                    "deputyUids" to nextDeputies,
                    "updatedAt" to now
                )
            )
            batch.update(
                mosqueRef.collection(SUB_MEMBERS).document(targetMember.uid),
                mapOf(
                    "role" to safeRole,
                    "titleBn" to defaultTitle,
                    "updatedAt" to now
                )
            )
            if (targetAuth.isNotBlank()) {
                val authLinkRef = mosqueRef.collection(SUB_AUTH_LINKS).document(targetAuth)
                val authLinkExists = runCatching { authLinkRef.get().awaitTask().exists() }.getOrDefault(false)
                if (authLinkExists || targetAuth == actorAuthUid) {
                    batch.set(
                        authLinkRef,
                        mapOf(
                            "authUid" to targetAuth,
                            "memberId" to targetMember.uid,
                            "role" to safeRole,
                            "updatedAt" to now
                        )
                    )
                }
            }
            batch.commit().awaitTask()
        }
    }

    /**
     * Self-heals the current signed-in user's own `authLinks/{myAuthUid}` document whenever
     * an Imam promotes or demotes them, ensuring Firestore Security Rules immediately recognize
     * their updated `IMAM` / `DEPUTY` / `MUSALLI` permissions without clearing cache or re-logging in.
     */
    suspend fun syncOwnAuthLinkRoleIfNeeded(
        context: Context,
        mosqueCode: String,
        myMember: CloudMosqueMember
    ) {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.isBlank() || !NetworkConnectivityObserver.isInternetConnected(context)) return
        val myAuth = ensureSignedIn(context).getOrNull().orEmpty()
        if (myAuth.isBlank()) return
        if (myMember.authUid != myAuth && myMember.uid != myAuth) return
        runCatching {
            val db = Firebase.firestore
            val linkRef = db.collection(COL_MOSQUES).document(code).collection(SUB_AUTH_LINKS).document(myAuth)
            val snap = linkRef.get().awaitTask()
            val existingRole = snap.getString("role").orEmpty()
            val existingMemberId = snap.getString("memberId").orEmpty()
            if (!snap.exists() || existingRole != myMember.role || existingMemberId != myMember.uid) {
                linkRef.set(
                    mapOf(
                        "authUid" to myAuth,
                        "memberId" to myMember.uid,
                        "role" to myMember.role,
                        "updatedAt" to System.currentTimeMillis()
                    )
                ).awaitTask()
            }
        }
    }

    suspend fun toggleDeputyRole(
        context: Context,
        mosque: CloudMosque,
        targetUid: String,
        makeDeputy: Boolean
    ): Result<Unit> = appointMemberRole(
        context = context,
        mosque = mosque,
        actorMember = null,
        targetMember = CloudMosqueMember(uid = targetUid, displayName = "সদস্য", authUid = targetUid),
        newRole = if (makeDeputy) CloudMosqueMember.ROLE_DEPUTY else CloudMosqueMember.ROLE_MUSALLI
    )

    fun observeChatMessages(context: Context, mosqueCode: String): Flow<List<CloudChatMessage>> = callbackFlow {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || !isFirebaseAvailable(context)) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }
        val reg = Firebase.firestore.collection(COL_MOSQUES).document(code)
            .collection(SUB_MESSAGES)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(60)
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    CloudChatMessage(
                        id = doc.id,
                        senderUid = d["senderUid"] as? String ?: "",
                        senderName = d["senderName"] as? String ?: "মুসল্লি",
                        senderRole = d["senderRole"] as? String ?: CloudMosqueMember.ROLE_MUSALLI,
                        senderTitle = d["senderTitle"] as? String ?: "",
                        text = d["text"] as? String ?: "",
                        createdAt = (d["createdAt"] as? Number)?.toLong() ?: 0L
                    )
                }.orEmpty().reversed()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeDawahLogs(context: Context, mosqueCode: String): Flow<List<CloudMemberDawahLog>> = callbackFlow {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || !isFirebaseAvailable(context)) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }
        val reg = Firebase.firestore.collection(COL_MOSQUES).document(code)
            .collection(SUB_DAWAH_LOGS)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(200)
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    CloudMemberDawahLog(
                        id = doc.id,
                        uid = d["uid"] as? String ?: "",
                        memberName = d["memberName"] as? String ?: "মুসল্লি",
                        dateKey = d["dateKey"] as? String ?: "",
                        todayTarget = (d["todayTarget"] as? Number)?.toInt() ?: 0,
                        invitedToday = (d["invitedToday"] as? Number)?.toInt() ?: 0,
                        broughtToday = (d["broughtToday"] as? Number)?.toInt() ?: 0,
                        nextDayTarget = (d["nextDayTarget"] as? Number)?.toInt() ?: 0,
                        recordedByUid = d["recordedByUid"] as? String ?: "",
                        updatedAt = (d["updatedAt"] as? Number)?.toLong() ?: 0L
                    )
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun fetchMosqueLeaderboard(context: Context, districtFilter: String? = null): Result<List<CloudMosque>> {
        if (!isFirebaseAvailable(context)) return Result.success(emptyList())
        checkInternetOrError(context)?.let { return Result.failure(it) }
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        return runCatching {
            val base = Firebase.firestore.collection(COL_MOSQUES)
            val snap = base.orderBy("consistencyPct", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .awaitTask()
            val all = snap.documents.mapNotNull { doc ->
                doc.data?.let { parseMosque(doc.id, it) }
            }
            val cleanDist = districtFilter?.trim().orEmpty()
            val scoped = if (cleanDist.isNotBlank()) {
                all.filter { it.district.contains(cleanDist, ignoreCase = true) }
            } else {
                all
            }
            val todayKey = BengaliFormat.todayDateKey()
            scoped.sortedWith(
                compareByDescending<CloudMosque> { mq ->
                    val p = if (mq.todayDateKey == todayKey) mq.presentTodayCount else 0
                    val c = if (mq.todayDateKey == todayKey) mq.consistencyPct else 0
                    MosqueCommunityService.computeMosqueRankingScore(p, mq.memberCount, c)
                }
                    .thenByDescending { if (it.todayDateKey == todayKey) it.presentTodayCount else 0 }
                    .thenByDescending { it.memberCount }
            )
        }
    }

    fun observeMosque(context: Context, mosqueCode: String): Flow<CloudMosque?> = callbackFlow {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || !isFirebaseAvailable(context)) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }
        val reg: ListenerRegistration = Firebase.firestore.collection(COL_MOSQUES).document(code)
            .addSnapshotListener { snap, _ ->
                if (snap != null && snap.exists()) {
                    val mq = parseMosque(snap.id, snap.data.orEmpty())
                    if (mq.hasSyncedJamaatSchedule()) {
                        saveCachedMosqueJamaatSchedule(
                            context = context.applicationContext,
                            mosqueCode = mq.joinCode,
                            mosqueName = mq.name,
                            fajr24 = mq.fajrJamaat24,
                            dhuhr24 = mq.dhuhrJamaat24,
                            asr24 = mq.asrJamaat24,
                            maghrib24 = mq.maghribJamaat24,
                            isha24 = mq.ishaJamaat24,
                            jummah24 = mq.jummahJamaat24
                        )
                    }
                    trySend(mq)
                } else {
                    trySend(null)
                }
            }
        awaitClose { reg.remove() }
    }

    fun observeMembers(context: Context, mosqueCode: String): Flow<List<CloudMosqueMember>> = callbackFlow {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || !isFirebaseAvailable(context)) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }
        val reg = Firebase.firestore.collection(COL_MOSQUES).document(code)
            .collection(SUB_MEMBERS)
            .orderBy("serialNumber", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.data?.let { parseMember(doc.id, it) }
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeNotices(context: Context, mosqueCode: String): Flow<List<CloudMosqueNotice>> = callbackFlow {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || !isFirebaseAvailable(context)) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }
        val reg = Firebase.firestore.collection(COL_MOSQUES).document(code)
            .collection(SUB_NOTICES)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    CloudMosqueNotice(
                        id = doc.id,
                        authorUid = d["authorUid"] as? String ?: "",
                        authorName = d["authorName"] as? String ?: "ইমাম সাহেব",
                        authorTitle = d["authorTitle"] as? String ?: "ইমাম / প্রতিনিধি",
                        message = d["message"] as? String ?: "",
                        isImportant = d["isImportant"] as? Boolean ?: false,
                        dateLabel = d["dateLabel"] as? String ?: "",
                        createdAt = (d["createdAt"] as? Number)?.toLong() ?: 0L
                    )
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun updateMyContactAndCallVisibility(
        context: Context,
        mosqueCode: String,
        phone: String,
        guardianNote: String = "",
        shareWithMembers: Boolean = true
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        val authUid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val memberId = getSavedUid(context).ifBlank { authUid }
        val cleanPhone = phone.trim().take(24)
        val now = System.currentTimeMillis()
        return runCatching {
            val mosqueRef = Firebase.firestore.collection(COL_MOSQUES).document(code)
            mosqueRef.collection(SUB_PRIVATE_CONTACTS).document(memberId).set(
                mapOf(
                    "uid" to memberId,
                    "phone" to cleanPhone,
                    "guardianNote" to guardianNote.trim().take(80),
                    "shareWithMembers" to shareWithMembers,
                    "updatedAt" to now
                )
            ).awaitTask()
            mosqueRef.collection(SUB_MEMBERS).document(memberId).update(
                mapOf(
                    "hasPhoneContact" to cleanPhone.isNotBlank(),
                    "updatedAt" to now
                )
            ).awaitTask()
        }
    }

    /**
     * Observes callable contacts within the mosque community:
     * - Mosque Imam/Deputies (isManager = true) see all mosque member contacts.
     * - Verified mosque members see contacts where shareWithMembers == true
     *   (statically aligned with Firestore Security Rules query constraint).
     */
    fun observeCallableContacts(
        context: Context,
        mosqueCode: String,
        isManager: Boolean
    ): Flow<Map<String, CloudPrivateContact>> = callbackFlow {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || !isFirebaseAvailable(context)) {
            trySend(emptyMap())
            awaitClose { }
            return@callbackFlow
        }
        val baseRef = Firebase.firestore.collection(COL_MOSQUES).document(code)
            .collection(SUB_PRIVATE_CONTACTS)
        val query = if (isManager) baseRef else baseRef.whereEqualTo("shareWithMembers", true)
        val reg = query.addSnapshotListener { snap, _ ->
            val map = snap?.documents?.associate { doc ->
                val d = doc.data.orEmpty()
                doc.id to CloudPrivateContact(
                    uid = doc.id,
                    phone = d["phone"] as? String ?: "",
                    guardianNote = d["guardianNote"] as? String ?: "",
                    shareWithMembers = d["shareWithMembers"] as? Boolean ?: false
                )
            }.orEmpty()
            trySend(map)
        }
        awaitClose { reg.remove() }
    }

    fun observePrivateContactsForManager(
        context: Context,
        mosqueCode: String,
        isManager: Boolean
    ): Flow<Map<String, CloudPrivateContact>> = observeCallableContacts(context, mosqueCode, isManager)

    private fun parseMosque(docId: String, d: Map<String, Any>): CloudMosque {
        @Suppress("UNCHECKED_CAST")
        val coAdmins = (d["coAdminUids"] as? List<*>)?.mapNotNull { it as? String }.orEmpty()
        @Suppress("UNCHECKED_CAST")
        val deputies = (d["deputyUids"] as? List<*>)?.mapNotNull { it as? String }.orEmpty()
        return CloudMosque(
            joinCode = (d["joinCode"] as? String)?.ifBlank { docId } ?: docId,
            name = d["name"] as? String ?: "মসজিদ",
            district = d["district"] as? String ?: "",
            fajrJamaatTime = d["fajrJamaatTime"] as? String ?: "৫:১৫",
            adminUid = d["adminUid"] as? String ?: "",
            coAdminUids = coAdmins,
            deputyUids = deputies,
            memberCount = (d["memberCount"] as? Number)?.toInt() ?: 0,
            todayDateKey = d["todayDateKey"] as? String ?: "",
            presentTodayCount = (d["presentTodayCount"] as? Number)?.toInt() ?: 0,
            consistencyPct = (d["consistencyPct"] as? Number)?.toInt() ?: 0,
            campaignDaysElapsed = (d["campaignDaysElapsed"] as? Number)?.toInt() ?: 0,
            campaignTargetDays = ((d["campaignTargetDays"] as? Number)?.toInt() ?: 40).coerceAtLeast(7),
            createdAt = (d["createdAt"] as? Number)?.toLong() ?: 0L,
            updatedAt = (d["updatedAt"] as? Number)?.toLong() ?: 0L,
            adminMemberId = d["adminMemberId"] as? String ?: "",
            fajrJamaat24 = d["fajrJamaat24"] as? String ?: "",
            dhuhrJamaat24 = d["dhuhrJamaat24"] as? String ?: "",
            asrJamaat24 = d["asrJamaat24"] as? String ?: "",
            maghribJamaat24 = d["maghribJamaat24"] as? String ?: "",
            ishaJamaat24 = d["ishaJamaat24"] as? String ?: "",
            jummahJamaat24 = d["jummahJamaat24"] as? String ?: ""
        )
    }

    fun startUrgentNoticeMonitor(context: Context) {
        val appCtx = context.applicationContext
        val code = sanitizeJoinCode(getConnectedMosqueCode(appCtx))
        if (code.length < 4 || !isFirebaseAvailable(appCtx)) {
            stopUrgentNoticeMonitor()
            return
        }
        if (globalNoticeListener != null && globalListenerCode == code) return
        stopUrgentNoticeMonitor()

        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_LAST_SEEN_NOTICE_AT)) {
            prefs.edit().putLong(KEY_LAST_SEEN_NOTICE_AT, System.currentTimeMillis()).apply()
        }

        val listener = Firebase.firestore.collection(COL_MOSQUES).document(code)
            .collection(SUB_NOTICES)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(8)
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                val myAuthUid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull().orEmpty()
                val myFallbackId = getSavedUid(appCtx)
                var lastSeen = prefs.getLong(KEY_LAST_SEEN_NOTICE_AT, 0L)
                var maxSeen = lastSeen
                val mosqueLabel = getConnectedMosqueName(appCtx).ifBlank { code }

                val newUrgent = snap.documents.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    val createdAt = (d["createdAt"] as? Number)?.toLong() ?: 0L
                    val important = d["isImportant"] as? Boolean ?: false
                    val authorUid = d["authorUid"] as? String ?: ""
                    if (createdAt > maxSeen) maxSeen = createdAt
                    if (important && createdAt > lastSeen && authorUid != myAuthUid && authorUid != myFallbackId) {
                        val aName = d["authorName"] as? String ?: "ইমাম সাহেব"
                        val aTitle = (d["authorTitle"] as? String)?.ifBlank { "ইমাম / প্রতিনিধি" } ?: "ইমাম / প্রতিনিধি"
                        val msg = d["message"] as? String ?: ""
                        Triple(aName, aTitle, msg)
                    } else null
                }

                if (maxSeen > lastSeen) {
                    prefs.edit().putLong(KEY_LAST_SEEN_NOTICE_AT, maxSeen).apply()
                }
                newUrgent.forEach { (authorName, authorTitle, msg) ->
                    if (msg.isNotBlank()) {
                        DeenlipiFirebaseMessagingService.showMosqueNoticeNotification(
                            context = appCtx,
                            title = "🕌 $mosqueLabel · $authorName ($authorTitle)",
                            body = msg
                        )
                    }
                }
            }
        globalListenerCode = code
        globalNoticeListener = listener
    }

    fun stopUrgentNoticeMonitor() {
        runCatching { globalNoticeListener?.remove() }
        globalNoticeListener = null
        globalListenerCode = ""
    }

    private fun parseMember(docId: String, d: Map<String, Any>): CloudMosqueMember {
        val role = d["role"] as? String ?: CloudMosqueMember.ROLE_MUSALLI
        val uid = (d["uid"] as? String)?.ifBlank { docId } ?: docId
        return CloudMosqueMember(
            uid = uid,
            displayName = d["displayName"] as? String ?: "মুসল্লি",
            titleBn = (d["titleBn"] as? String).orEmpty(),
            halka = d["halka"] as? String ?: "",
            ageGroup = d["ageGroup"] as? String ?: CloudMosqueMember.AGE_YOUTH,
            role = role,
            serialNumber = (d["serialNumber"] as? Number)?.toInt() ?: 1,
            streakDays = (d["streakDays"] as? Number)?.toInt() ?: 0,
            totalPresentDays = (d["totalPresentDays"] as? Number)?.toInt() ?: 0,
            lastPresentDateKey = d["lastPresentDateKey"] as? String ?: "",
            todayDateKey = d["todayDateKey"] as? String ?: "",
            todayStatus = d["todayStatus"] as? String ?: CloudMosqueMember.STATUS_ABSENT,
            hasPhoneContact = d["hasPhoneContact"] as? Boolean ?: false,
            joinedAt = (d["joinedAt"] as? Number)?.toLong() ?: 0L,
            updatedAt = (d["updatedAt"] as? Number)?.toLong() ?: 0L,
            memberLoginId = (d["memberLoginId"] as? String).orEmpty().ifBlank { uid },
            authUid = (d["authUid"] as? String).orEmpty(),
            loginPin = (d["loginPin"] as? String).orEmpty(),
            isOfflineManaged = d["isOfflineManaged"] as? Boolean ?: false,
            hasLoginPin = d["hasLoginPin"] as? Boolean ?: false
        )
    }

    fun observeCloudCheckins(context: Context, mosqueCode: String, dateKey: String): Flow<Map<String, CloudMosqueCheckin>> = callbackFlow {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || !isFirebaseAvailable(context)) {
            trySend(emptyMap())
            awaitClose { }
            return@callbackFlow
        }
        val reg = Firebase.firestore.collection(COL_MOSQUES).document(code)
            .collection(SUB_CHECKINS)
            .whereEqualTo("dateKey", dateKey)
            .addSnapshotListener { snap, _ ->
                val map = snap?.documents?.associate { doc ->
                    val d = doc.data.orEmpty()
                    val uid = d["uid"] as? String ?: ""
                    uid to CloudMosqueCheckin(
                        id = doc.id,
                        uid = uid,
                        dateKey = d["dateKey"] as? String ?: dateKey,
                        status = d["status"] as? String ?: CloudMosqueMember.STATUS_ABSENT,
                        markedByUid = d["markedByUid"] as? String ?: "",
                        submittedByUid = d["submittedByUid"] as? String ?: "",
                        confirmedByUid = d["confirmedByUid"] as? String ?: "",
                        confirmationStatus = d["confirmationStatus"] as? String ?: "CONFIRMED",
                        confirmedAt = (d["confirmedAt"] as? Number)?.toLong() ?: 0L,
                        updatedAt = (d["updatedAt"] as? Number)?.toLong() ?: 0L
                    )
                }?.filterKeys { it.isNotBlank() }.orEmpty()
                trySend(map)
            }
        awaitClose { reg.remove() }
    }

    fun observeCloudCampaigns(context: Context, mosqueCode: String): Flow<List<CloudMosqueCampaign>> = callbackFlow {
        val code = sanitizeJoinCode(mosqueCode)
        if (code.length < 4 || !isFirebaseAvailable(context)) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }
        val reg = Firebase.firestore.collection(COL_MOSQUES).document(code)
            .collection(SUB_CAMPAIGNS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                @Suppress("UNCHECKED_CAST")
                val list = snap?.documents?.mapNotNull { doc ->
                    val d = doc.data ?: return@mapNotNull null
                    CloudMosqueCampaign(
                        id = d["id"] as? String ?: doc.id,
                        title = d["title"] as? String ?: "",
                        startDateKey = d["startDateKey"] as? String ?: "",
                        endDateKey = d["endDateKey"] as? String ?: "",
                        selectedPrayers = (d["selectedPrayers"] as? List<*>)?.mapNotNull { it as? String } ?: listOf("fajr"),
                        participantIds = (d["participantIds"] as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
                        targetDays = (d["targetDays"] as? Number)?.toInt() ?: 40,
                        rewardSummary = d["rewardSummary"] as? String ?: "",
                        createdByUid = d["createdByUid"] as? String ?: "",
                        isActive = d["isActive"] as? Boolean ?: true,
                        createdAt = (d["createdAt"] as? Number)?.toLong() ?: 0L,
                        updatedAt = (d["updatedAt"] as? Number)?.toLong() ?: 0L
                    )
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun saveCloudCampaign(
        context: Context,
        mosqueCode: String,
        title: String,
        startDateKey: String,
        endDateKey: String,
        selectedPrayers: List<String>,
        participantIds: List<String>,
        targetDays: Int,
        rewardSummary: String,
        existingId: String? = null
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        val cleanTitle = title.trim().take(100)
        if (cleanTitle.isBlank()) return Result.failure(IllegalArgumentException("ক্যাম্পেইনের নাম লিখুন"))
        val cleanPrayers = selectedPrayers.distinct().filter { it in listOf("fajr", "dhuhr", "asr", "maghrib", "isha") }
            .ifEmpty { listOf("fajr") }
        val uid = ensureSignedIn(context).getOrElse { return Result.failure(it) }
        val id = existingId?.takeIf { it.isNotBlank() } ?: "cmp_${System.currentTimeMillis()}"
        val now = System.currentTimeMillis()
        return runCatching {
            Firebase.firestore.collection(COL_MOSQUES).document(code)
                .collection(SUB_CAMPAIGNS).document(id)
                .set(
                    mapOf(
                        "id" to id,
                        "title" to cleanTitle,
                        "startDateKey" to startDateKey.take(16),
                        "endDateKey" to endDateKey.take(16),
                        "selectedPrayers" to cleanPrayers,
                        "participantIds" to participantIds.distinct().take(500),
                        "targetDays" to targetDays.coerceIn(1, 365).toLong(),
                        "rewardSummary" to rewardSummary.trim().take(160),
                        "createdByUid" to uid,
                        "isActive" to true,
                        "createdAt" to now,
                        "updatedAt" to now
                    ),
                    SetOptions.merge()
                )
                .awaitTask()
        }
    }

    suspend fun deleteCloudCampaign(
        context: Context,
        mosqueCode: String,
        campaignId: String
    ): Result<Unit> {
        checkInternetOrError(context)?.let { return Result.failure(it) }
        val code = sanitizeJoinCode(mosqueCode)
        ensureSignedIn(context).getOrElse { return Result.failure(it) }
        return runCatching {
            Firebase.firestore.collection(COL_MOSQUES).document(code)
                .collection(SUB_CAMPAIGNS).document(campaignId)
                .delete()
                .awaitTask()
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result -> if (cont.isActive) cont.resume(result) }
        addOnFailureListener { exc -> if (cont.isActive) cont.resumeWithException(exc) }
        addOnCanceledListener { cont.cancel() }
    }
}
