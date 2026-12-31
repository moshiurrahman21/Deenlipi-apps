package com.iqra.deenlipi.services

import android.content.Context
import androidx.annotation.VisibleForTesting
import com.iqra.deenlipi.config.BengaliFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

sealed class DownloadProgressState {
    object Idle : DownloadProgressState()
    data class Downloading(
        val progressPercent: Int,
        val bytesDownloaded: Long,
        val totalBytes: Long
    ) : DownloadProgressState()
    data class Completed(val fileSize: Long) : DownloadProgressState()
    data class Error(val messageBn: String) : DownloadProgressState()
}

data class DownloadedAudioItem(
    val reciterId: String,
    val reciterNameBn: String,
    val surahNumber: Int,
    val surahNameBn: String,
    val surahNameAr: String,
    val fileSizeBytes: Long,
    val formattedSizeBn: String,
    val file: File
)

data class AudioStorageSummary(
    val totalBytes: Long = 0L,
    val downloadedSurahCount: Int = 0,
    val formattedTotalSizeBn: String = "০ KB",
    val items: List<DownloadedAudioItem> = emptyList()
)

/**
 * Service managing background downloading, local caching, offline playback verification,
 * and device storage management for Quran recitation audio files.
 */
object QuranAudioDownloadService {

    private val scope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.IO) }

    private val _downloadStates = MutableStateFlow<Map<String, DownloadProgressState>>(emptyMap())
    val downloadStates: StateFlow<Map<String, DownloadProgressState>> = _downloadStates.asStateFlow()

    private val _storageSummary = MutableStateFlow(AudioStorageSummary())
    val storageSummary: StateFlow<AudioStorageSummary> = _storageSummary.asStateFlow()

    private val activeJobs = ConcurrentHashMap<String, Job>()

    @Volatile
    private var customStreamOpener: ((String) -> InputStream)? = null

    @VisibleForTesting
    fun setCustomStreamOpenerForTest(opener: ((String) -> InputStream)?) {
        customStreamOpener = opener
    }

    @VisibleForTesting
    fun resetForTest() {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
        _downloadStates.value = emptyMap()
        _storageSummary.value = AudioStorageSummary()
        customStreamOpener = null
    }

    fun getTrackKey(reciterId: String, surahNumber: Int): String = "${reciterId}_${surahNumber}"

    fun getDownloadState(reciterId: String, surahNumber: Int): DownloadProgressState {
        return _downloadStates.value[getTrackKey(reciterId, surahNumber)] ?: DownloadProgressState.Idle
    }

    fun getAudioStorageDir(context: Context): File {
        val dir = context.getExternalFilesDir("quran_audio") ?: File(context.filesDir, "quran_audio")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getSurahFileName(reciterId: String, surahNumber: Int): String {
        val safeSurah = surahNumber.coerceIn(1, 114)
        return String.format(Locale.US, "%s_%03d.mp3", reciterId.trim(), safeSurah)
    }

    fun getLocalSurahFile(context: Context, reciterId: String, surahNumber: Int): File {
        return File(getAudioStorageDir(context), getSurahFileName(reciterId, surahNumber))
    }

    fun isSurahDownloaded(context: Context, reciterId: String, surahNumber: Int): Boolean {
        val file = getLocalSurahFile(context, reciterId, surahNumber)
        return file.exists() && file.isFile && file.length() > 0L
    }

    fun formatBytesBn(bytes: Long): String {
        if (bytes <= 0L) return "০ KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> "${BengaliFormat.toBengaliDigits(String.format(Locale.US, "%.1f", gb))} GB"
            mb >= 1.0 -> "${BengaliFormat.toBengaliDigits(String.format(Locale.US, "%.1f", mb))} MB"
            else -> "${BengaliFormat.toBengaliDigits(String.format(Locale.US, "%.0f", kb.coerceAtLeast(1.0)))} KB"
        }
    }

    fun refreshStorageSummary(context: Context) {
        val storageDir = getAudioStorageDir(context)
        val files = storageDir.listFiles() ?: emptyArray()
        var totalBytes = 0L
        val items = mutableListOf<DownloadedAudioItem>()
        val surahs = try {
            QuranService.getSurahsMeta(context)
        } catch (_: Exception) {
            emptyList()
        }

        for (file in files) {
            if (file.isFile && file.name.endsWith(".mp3") && file.length() > 0L) {
                totalBytes += file.length()
                val parts = file.nameWithoutExtension.split("_")
                if (parts.size >= 2) {
                    val surahNumber = parts.last().toIntOrNull() ?: 1
                    val reciterId = parts.dropLast(1).joinToString("_")
                    val reciter = DeenlipiAudioCatalog.findReciter(reciterId)
                    val surahMeta = surahs.firstOrNull { it.number == surahNumber }

                    items.add(
                        DownloadedAudioItem(
                            reciterId = reciter.id,
                            reciterNameBn = reciter.nameBn,
                            surahNumber = surahNumber,
                            surahNameBn = surahMeta?.nameBn ?: "সূরা নম্বর ${BengaliFormat.number(surahNumber)}",
                            surahNameAr = surahMeta?.nameAr ?: "",
                            fileSizeBytes = file.length(),
                            formattedSizeBn = formatBytesBn(file.length()),
                            file = file
                        )
                    )
                }
            }
        }

        items.sortBy { it.surahNumber }

        _storageSummary.value = AudioStorageSummary(
            totalBytes = totalBytes,
            downloadedSurahCount = items.size,
            formattedTotalSizeBn = formatBytesBn(totalBytes),
            items = items
        )
    }

    fun startDownload(
        context: Context,
        reciterId: String,
        surahNumber: Int,
        onComplete: ((Boolean) -> Unit)? = null
    ): Job {
        val key = getTrackKey(reciterId, surahNumber)
        val existingJob = activeJobs[key]
        if (existingJob != null && existingJob.isActive) {
            return existingJob
        }

        val reciter = DeenlipiAudioCatalog.findReciter(reciterId)
        val downloadUrl = reciter.buildSurahUrl(surahNumber)
        val targetFile = getLocalSurahFile(context, reciterId, surahNumber)
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")

        _downloadStates.update { current ->
            current + (key to DownloadProgressState.Downloading(
                progressPercent = 0,
                bytesDownloaded = 0L,
                totalBytes = 0L
            ))
        }

        val job = scope.launch {
            var input: InputStream? = null
            var output: FileOutputStream? = null
            var connection: HttpURLConnection? = null
            var success = false

            try {
                if (tempFile.exists()) {
                    tempFile.delete()
                }

                val opener = customStreamOpener
                val (stream, totalLength) = if (opener != null) {
                    val s = opener(downloadUrl)
                    val len = s.available().toLong().coerceAtLeast(0L)
                    Pair(s, len)
                } else {
                    val url = URL(downloadUrl)
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        connectTimeout = 15_000
                        readTimeout = 25_000
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "Deenlipi/1.0 (Android; Offline Quran Recitations)")
                    }
                    connection = conn
                    conn.connect()
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        throw IllegalStateException("সার্ভার থেকে অডিও পাওয়া যায়নি (HTTP $code)")
                    }
                    val length = conn.contentLength.toLong()
                    Pair(conn.inputStream, length)
                }

                input = stream
                output = FileOutputStream(tempFile)

                val buffer = ByteArray(8 * 1024)
                var bytesRead: Int
                var totalBytesRead = 0L
                var lastReportedPercent = 0

                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                    totalBytesRead += bytesRead

                    val percent = if (totalLength > 0L) {
                        ((totalBytesRead * 100) / totalLength).toInt().coerceIn(0, 99)
                    } else 0

                    if (percent != lastReportedPercent || totalBytesRead % (64 * 1024) == 0L) {
                        lastReportedPercent = percent
                        _downloadStates.update { current ->
                            current + (key to DownloadProgressState.Downloading(
                                progressPercent = percent,
                                bytesDownloaded = totalBytesRead,
                                totalBytes = totalLength
                            ))
                        }
                    }
                }

                output.flush()
                output.close()
                output = null
                input.close()
                input = null

                if (targetFile.exists()) {
                    targetFile.delete()
                }

                if (tempFile.renameTo(targetFile)) {
                    success = true
                    _downloadStates.update { current ->
                        current + (key to DownloadProgressState.Completed(targetFile.length()))
                    }
                    refreshStorageSummary(context)
                } else {
                    throw IllegalStateException("ফাইল সংরক্ষণ সম্পন্ন করা যায়নি")
                }
            } catch (e: Exception) {
                if (tempFile.exists()) {
                    tempFile.delete()
                }
                _downloadStates.update { current ->
                    current + (key to DownloadProgressState.Error(
                        e.message ?: "ইন্টারনেট সংযোগ বা ডাউনলোড ত্রুটি"
                    ))
                }
            } finally {
                try {
                    output?.close()
                } catch (_: Exception) {}
                try {
                    input?.close()
                } catch (_: Exception) {}
                connection?.disconnect()
                activeJobs.remove(key)
                try {
                    onComplete?.invoke(success)
                } catch (_: Exception) {}
            }
        }

        activeJobs[key] = job
        return job
    }

    fun cancelDownload(reciterId: String, surahNumber: Int) {
        val key = getTrackKey(reciterId, surahNumber)
        activeJobs.remove(key)?.cancel()
        _downloadStates.update { current ->
            current - key
        }
    }

    fun deleteDownloadedSurah(context: Context, reciterId: String, surahNumber: Int): Boolean {
        cancelDownload(reciterId, surahNumber)
        val file = getLocalSurahFile(context, reciterId, surahNumber)
        val deleted = if (file.exists()) file.delete() else true
        val key = getTrackKey(reciterId, surahNumber)
        _downloadStates.update { current ->
            current - key
        }
        refreshStorageSummary(context)
        return deleted
    }

    fun deleteAllDownloadedSurahs(context: Context): Int {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()

        val dir = getAudioStorageDir(context)
        var count = 0
        dir.listFiles()?.forEach { file ->
            if (file.isFile && (file.name.endsWith(".mp3") || file.name.endsWith(".tmp"))) {
                if (file.delete()) {
                    count++
                }
            }
        }
        _downloadStates.value = emptyMap()
        refreshStorageSummary(context)
        return count
    }
}

