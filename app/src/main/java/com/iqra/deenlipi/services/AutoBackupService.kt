package com.iqra.deenlipi.services

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import com.iqra.deenlipi.config.BengaliFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AutoBackupStatus(
    val autoSaveEnabled: Boolean = true,
    val linkedTargetUri: String = "",
    val linkedTargetName: String = "",
    val isDriveProvider: Boolean = false,
    val lastAutoSaveEpochMs: Long = 0L,
    val localSnapshotExists: Boolean = false
) {
    fun formattedLastSyncBn(): String {
        if (lastAutoSaveEpochMs <= 0L) return "এখনো সিঙ্ক হয়নি"
        val sdf = SimpleDateFormat("d MMM, h:mm a", Locale("bn", "BD")).apply {
            timeZone = BengaliFormat.dhakaTimeZone
        }
        return BengaliFormat.toBengaliDigits(sdf.format(Date(lastAutoSaveEpochMs)))
    }
}

/**
 * Zero-permission, privacy-preserving Auto-Save backup coordinator:
 * 1) Always maintains a rolling local JSON snapshot in app files (automatically included in Android OS Google Auto Backup).
 * 2) When the user links a persistent SAF file once (in Google Drive OR Phone storage via CreateDocument),
 *    persists read/write URI permission and automatically updates that exact file silently in the background
 *    whenever user data changes — zero OAuth prompts, zero extra Play Store permissions, zero data loss.
 */
object AutoBackupService {

    private const val PREFS_NAME = "deenlipi_auto_backup_prefs"
    private const val KEY_AUTO_SAVE_ENABLED = "auto_save_enabled"
    private const val KEY_LINKED_URI = "linked_saf_uri"
    private const val KEY_LINKED_NAME = "linked_saf_name"
    private const val KEY_LAST_SYNC_MS = "last_auto_save_ms"
    private const val LOCAL_BACKUP_DIR = "auto_backup"
    private const val LOCAL_BACKUP_FILE = "deenlipi_latest_backup.json"

    fun getStatus(context: Context): AutoBackupStatus {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val uriStr = prefs.getString(KEY_LINKED_URI, "").orEmpty()
        val name = prefs.getString(KEY_LINKED_NAME, "").orEmpty()
        val enabled = prefs.getBoolean(KEY_AUTO_SAVE_ENABLED, true)
        val lastMs = prefs.getLong(KEY_LAST_SYNC_MS, 0L)
        val localFile = getLocalSnapshotFile(context)
        val isDrive = uriStr.contains("com.google.android.apps.docs", ignoreCase = true) ||
            uriStr.contains("drive", ignoreCase = true)
        return AutoBackupStatus(
            autoSaveEnabled = enabled,
            linkedTargetUri = uriStr,
            linkedTargetName = name,
            isDriveProvider = isDrive,
            lastAutoSaveEpochMs = lastMs,
            localSnapshotExists = localFile.exists() && localFile.length() > 10L
        )
    }

    fun setAutoSaveEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO_SAVE_ENABLED, enabled)
            .apply()
    }

    fun linkPersistentBackupUri(context: Context, uri: Uri): AutoBackupStatus {
        // Persist read+write access across reboots when provider supports it (Google Drive SAF & Local Storage)
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        }
        val displayName = resolveDisplayName(context, uri).ifBlank { "deenlipi_auto_backup.json" }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO_SAVE_ENABLED, true)
            .putString(KEY_LINKED_URI, uri.toString())
            .putString(KEY_LINKED_NAME, displayName)
            .apply()
        return getStatus(context)
    }

    fun clearLinkedBackupUri(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_LINKED_URI)
            .remove(KEY_LINKED_NAME)
            .apply()
    }

    fun getLocalSnapshotFile(context: Context): File {
        val dir = File(context.filesDir, LOCAL_BACKUP_DIR).apply { mkdirs() }
        return File(dir, LOCAL_BACKUP_FILE)
    }

    fun readLocalSnapshotJson(context: Context): String? {
        val file = getLocalSnapshotFile(context)
        return if (file.exists() && file.length() > 10L) {
            runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
        } else {
            null
        }
    }

    /**
     * Writes the latest backup JSON to both the local rolling snapshot and (if linked) the
     * user's persistent Google Drive / Phone SAF file. Safe to call frequently; never throws.
     */
    suspend fun performAutoSave(context: Context, backupJson: String, forceEvenIfDisabled: Boolean = false): Result<AutoBackupStatus> =
        withContext(Dispatchers.IO) {
            runCatching {
                val status = getStatus(context)
                if (!forceEvenIfDisabled && !status.autoSaveEnabled) {
                    return@runCatching status
                }
                if (backupJson.isBlank()) {
                    return@runCatching status
                }

                // 1. Atomic write to local auto-backup snapshot (covered by Android OS Auto Backup too)
                val targetLocal = getLocalSnapshotFile(context)
                val tmpLocal = File(targetLocal.parentFile, "$LOCAL_BACKUP_FILE.tmp")
                tmpLocal.writeText(backupJson, Charsets.UTF_8)
                if (!tmpLocal.renameTo(targetLocal)) {
                    targetLocal.writeText(backupJson, Charsets.UTF_8)
                    tmpLocal.delete()
                }

                // 2. Write to linked persistent SAF file (Google Drive or chosen local folder) if configured
                if (status.linkedTargetUri.isNotBlank()) {
                    val uri = Uri.parse(status.linkedTargetUri)
                    runCatching {
                        context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                            out.write(backupJson.toByteArray(Charsets.UTF_8))
                            out.flush()
                        } ?: context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(backupJson.toByteArray(Charsets.UTF_8))
                            out.flush()
                        }
                    }
                }

                val now = System.currentTimeMillis()
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(KEY_LAST_SYNC_MS, now)
                    .apply()
                getStatus(context)
            }
        }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')
            ?: "deenlipi_auto_backup.json"
    }
}
