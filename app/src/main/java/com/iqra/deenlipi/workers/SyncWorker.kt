package com.iqra.deenlipi.workers

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.iqra.deenlipi.data.DeenlipiDatabase
import com.iqra.deenlipi.data.SyncQueueEntity
import com.iqra.deenlipi.services.NetworkConnectivityObserver
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Offline-first WorkManager synchronization worker between local Room [SyncQueueEntity]
 * and validated Firestore subcollections under mosques/{mosqueId}.
 *
 * - Waits for confirmed validated internet before attempting writes.
 * - Awaits every Firestore Task cleanly before marking Room queue items COMPLETED.
 * - Retains failed items for WorkManager exponential backoff retries without data loss.
 * - Never writes private personal worship/dhikr records to deny-all root Firestore collections.
 */
class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (!NetworkConnectivityObserver.isInternetConnected(applicationContext)) {
            return Result.retry()
        }

        val db = DeenlipiDatabase.getInstance(applicationContext)
        val dao = db.dao()
        val pendingItems = dao.getPendingSyncQueueOnce(limit = 50)
        if (pendingItems.isEmpty()) {
            return Result.success()
        }

        val firestore = runCatching { FirebaseFirestore.getInstance() }.getOrNull()
            ?: return Result.retry()
        val authUid = ensureSignedInUid()
        if (authUid.isBlank()) {
            return Result.retry()
        }

        var hasTransientFailure = false
        for (item in pendingItems) {
            try {
                val synced = processItem(item, firestore, db, authUid)
                val nowEpoch = System.currentTimeMillis()
                dao.updateSyncQueueStatus(
                    id = item.id,
                    status = if (synced) STATUS_COMPLETED else STATUS_SKIPPED_LOCAL,
                    retryCount = item.retryCount,
                    updatedAt = nowEpoch
                )
            } catch (e: Exception) {
                Log.w(TAG, "Sync failed for queue item ${item.id} (${item.entityType}): ${e.message}")
                val nextRetry = item.retryCount + 1
                val nextStatus = if (nextRetry >= MAX_RETRIES) STATUS_FAILED else STATUS_PENDING
                if (nextStatus == STATUS_PENDING) {
                    hasTransientFailure = true
                }
                dao.updateSyncQueueStatus(
                    id = item.id,
                    status = nextStatus,
                    retryCount = nextRetry,
                    updatedAt = System.currentTimeMillis()
                )
            }
        }

        return if (hasTransientFailure) Result.retry() else Result.success()
    }

    private suspend fun ensureSignedInUid(): String {
        val auth = runCatching { FirebaseAuth.getInstance() }.getOrNull() ?: return ""
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }?.let { return it }
        return runCatching {
            auth.signInAnonymously().awaitTask().user?.uid.orEmpty()
        }.getOrDefault("")
    }

    private suspend fun processItem(
        item: SyncQueueEntity,
        firestore: FirebaseFirestore,
        db: DeenlipiDatabase,
        authUid: String
    ): Boolean {
        val data = parsePayloadMap(item.payload)
        return when (item.entityType) {
            ENTITY_MOSQUE_CHECKIN -> {
                val mosqueId = data.stringOr("mosqueId", "")
                    .trim()
                    .uppercase()
                val dateKey = data.stringOr("dateKey", "")
                val memberUid = data.stringOr("memberUid", "")
                val rawStatus = data.stringOr("status", "PENDING").uppercase()
                val isStaffAction = data.booleanOr("isStaffAction", false)

                if (mosqueId.length < 4 || dateKey.isBlank() || memberUid.isBlank()) {
                    // Malformed queue record cannot ever succeed; avoid infinite retry poison pill
                    return false
                }

                val isRemovingAttendance = rawStatus == "ABSENT"
                val safeStatus = when {
                    isRemovingAttendance -> "ABSENT"
                    isStaffAction -> if (rawStatus in VALID_ATTENDANCE_STATUSES) rawStatus else "PRESENT"
                    else -> "PENDING"
                }
                val confirmationStatus = if ((isStaffAction || isRemovingAttendance) && safeStatus != "PENDING") "CONFIRMED" else "PENDING"
                val checkinId = "${dateKey}_$memberUid"
                val nowMs = System.currentTimeMillis()

                if (item.action == ACTION_DELETE) {
                    firestore.collection("mosques").document(mosqueId)
                        .collection("checkins").document(checkinId)
                        .delete()
                        .awaitTask()
                } else {
                    val mosqueRef = firestore.collection("mosques").document(mosqueId)
                    val memberRef = mosqueRef.collection("members").document(memberUid)
                    val checkinRef = mosqueRef.collection("checkins").document(checkinId)
                    val isBaseDailyKey = Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateKey.trim())
                    val submittedBy = data.stringOr("submittedByUid", authUid).ifBlank { authUid }

                    firestore.runTransaction { tx ->
                        val prevCheckinSnap = tx.get(checkinRef)
                        val memberSnap = if (isBaseDailyKey && memberUid.isNotBlank()) tx.get(memberRef) else null

                        val prevStatus = if (prevCheckinSnap.exists()) {
                            prevCheckinSnap.getString("status") ?: "ABSENT"
                        } else {
                            "ABSENT"
                        }
                        val prevConfirmed = if (prevCheckinSnap.exists()) {
                            prevCheckinSnap.getString("confirmationStatus") ?: "PENDING"
                        } else {
                            "PENDING"
                        }
                        val wasCountedPresent = (prevStatus == "PRESENT" || prevStatus == "PRESENT_LATE") &&
                            prevConfirmed == "CONFIRMED"
                        val isNowPresent = confirmationStatus == "CONFIRMED" &&
                            (safeStatus == "PRESENT" || safeStatus == "PRESENT_LATE")

                        val payload = mutableMapOf<String, Any>(
                            "uid" to memberUid,
                            "dateKey" to dateKey,
                            "status" to safeStatus,
                            "markedByUid" to authUid,
                            "submittedByUid" to (prevCheckinSnap.getString("submittedByUid").orEmpty().ifBlank { submittedBy }),
                            "confirmationStatus" to confirmationStatus,
                            "updatedAt" to nowMs
                        )
                        if (confirmationStatus == "CONFIRMED") {
                            payload["confirmedByUid"] = authUid
                            payload["confirmedAt"] = nowMs
                        } else {
                            payload["confirmedByUid"] = ""
                            payload["confirmedAt"] = 0L
                        }
                        tx.set(checkinRef, payload, SetOptions.merge())

                        if (memberSnap != null && memberSnap.exists()) {
                            val currentDateKey = memberSnap.getString("todayDateKey").orEmpty()
                            val currentTotal = (memberSnap.getLong("totalPresentDays") ?: 0L).toInt()
                            val currentStreak = (memberSnap.getLong("streakDays") ?: 0L).toInt()
                            val currentLastPresent = memberSnap.getString("lastPresentDateKey").orEmpty()
                            val deltaPresent = when {
                                !wasCountedPresent && isNowPresent -> 1
                                wasCountedPresent && !isNowPresent -> -1
                                else -> 0
                            }
                            val memberPatch = mutableMapOf<String, Any>("updatedAt" to nowMs)
                            if (currentDateKey.isBlank() || dateKey >= currentDateKey) {
                                memberPatch["todayDateKey"] = dateKey
                                memberPatch["todayStatus"] = safeStatus
                            }
                            if (deltaPresent != 0) {
                                memberPatch["totalPresentDays"] = (currentTotal + deltaPresent).coerceAtLeast(0).toLong()
                                memberPatch["streakDays"] = (currentStreak + deltaPresent).coerceAtLeast(0).toLong()
                                if (isNowPresent && dateKey >= currentLastPresent) {
                                    memberPatch["lastPresentDateKey"] = dateKey
                                }
                            }
                            tx.update(memberRef, memberPatch)
                        }
                        Unit
                    }.awaitTask()
                }

                // Mark matching local_attendance row synced once Firestore confirms
                val localRows = db.dao().getLocalAttendanceForDateOnce(dateKey)
                localRows.firstOrNull { it.personId == memberUid }?.let { local ->
                    db.dao().upsertLocalAttendance(local.copy(synced = true, updatedAt = nowMs))
                }
                true
            }

            ENTITY_MOSQUE_DAWAH_LOG -> {
                val mosqueId = data.stringOr("mosqueId", "").trim().uppercase()
                val targetUid = data.stringOr("targetUid", "")
                val dateKey = data.stringOr("dateKey", "")
                if (mosqueId.length < 4 || targetUid.isBlank() || dateKey.isBlank()) {
                    return false
                }
                val docId = "${dateKey}_$targetUid"
                val nowMs = System.currentTimeMillis()
                firestore.collection("mosques").document(mosqueId)
                    .collection("dawahLogs").document(docId)
                    .set(
                        mapOf(
                            "uid" to targetUid,
                            "memberName" to data.stringOr("memberName", "মুসল্লি").take(80),
                            "dateKey" to dateKey.take(16),
                            "todayTarget" to data.intOr("todayTarget", 0).coerceIn(0, 500).toLong(),
                            "invitedToday" to data.intOr("invitedToday", 0).coerceIn(0, 500).toLong(),
                            "broughtToday" to data.intOr("broughtToday", 0).coerceIn(0, 500).toLong(),
                            "nextDayTarget" to data.intOr("nextDayTarget", 0).coerceIn(0, 500).toLong(),
                            "recordedByUid" to authUid,
                            "updatedAt" to nowMs
                        ),
                        SetOptions.merge()
                    )
                    .awaitTask()
                true
            }

            // Personal worship entities remain strictly private/local per Deenlipi privacy rules
            // and do not attempt writes to deny-all root Firestore collections.
            "prayerRecord", "sunnahRecord", "dhikr", "focusSession", "task" -> false

            else -> false
        }
    }

    companion object {
        private const val TAG = "SyncWorker"
        const val WORK_NAME = "sync_worker"
        const val PERIODIC_WORK_NAME = "sync_worker_periodic"
        const val PERIODIC_INTERVAL_MS = 15 * 60 * 1000L
        const val MAX_RETRIES = 5

        const val STATUS_PENDING = "PENDING"
        const val STATUS_COMPLETED = "COMPLETED"
        const val STATUS_FAILED = "FAILED"
        const val STATUS_SKIPPED_LOCAL = "LOCAL_ONLY"

        const val ACTION_INSERT = "INSERT"
        const val ACTION_UPDATE = "UPDATE"
        const val ACTION_DELETE = "DELETE"
        const val ACTION_UPSERT = "UPSERT"

        const val ENTITY_MOSQUE_CHECKIN = "mosqueCheckin"
        const val ENTITY_MOSQUE_DAWAH_LOG = "mosqueDawahLog"

        private val VALID_ATTENDANCE_STATUSES = setOf(
            "PENDING", "PRESENT", "PRESENT_LATE", "HOME", "EXCUSED", "ABSENT"
        )

        internal fun parsePayloadMap(payload: String): Map<String, Any?> {
            if (payload.isBlank()) return emptyMap()
            return runCatching {
                val obj = JSONObject(payload)
                val out = LinkedHashMap<String, Any?>(obj.length())
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    out[key] = if (obj.isNull(key)) null else obj.get(key)
                }
                out
            }.getOrDefault(emptyMap())
        }

        private fun Map<String, Any?>.stringOr(key: String, default: String): String =
            (this[key] as? String) ?: this[key]?.toString() ?: default

        private fun Map<String, Any?>.intOr(key: String, default: Int): Int = when (val v = this[key]) {
            is Number -> v.toInt()
            is String -> v.toIntOrNull() ?: default
            else -> default
        }

        private fun Map<String, Any?>.booleanOr(key: String, default: Boolean): Boolean = when (val v = this[key]) {
            is Boolean -> v
            is String -> v.toBooleanStrictOrNull() ?: default
            is Number -> v.toInt() != 0
            else -> default
        }

        fun enqueueCheckinSync(
            context: Context,
            mosqueCode: String,
            dateKey: String,
            memberUid: String,
            status: String,
            isStaffAction: Boolean,
            submittedByUid: String = ""
        ): SyncQueueEntity {
            val id = "checkin_${mosqueCode.trim().uppercase()}_${dateKey}_$memberUid"
            val payload = JSONObject().apply {
                put("mosqueId", mosqueCode.trim().uppercase())
                put("dateKey", dateKey)
                put("memberUid", memberUid)
                put("status", status)
                put("isStaffAction", isStaffAction)
                put("submittedByUid", submittedByUid)
            }.toString()
            return SyncQueueEntity(
                id = id,
                entityType = ENTITY_MOSQUE_CHECKIN,
                entityId = "${dateKey}_$memberUid",
                action = ACTION_UPSERT,
                payload = payload,
                status = STATUS_PENDING
            )
        }

        private fun networkConstraints(): Constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        fun enqueueSyncWorker(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<SyncWorker>(
                PERIODIC_INTERVAL_MS,
                TimeUnit.MILLISECONDS
            )
                .setConstraints(networkConstraints())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(
                    PERIODIC_WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    workRequest
                )
        }

        fun enqueueImmediateSync(context: Context) {
            val workRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(networkConstraints())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .setInputData(Data.Builder().putInt("retryCount", 0).build())
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(
                    WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    workRequest
                )
        }

        private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
            addOnSuccessListener { result -> if (cont.isActive) cont.resume(result) }
            addOnFailureListener { exc -> if (cont.isActive) cont.resumeWithException(exc) }
            addOnCanceledListener { cont.cancel() }
        }
    }
}
