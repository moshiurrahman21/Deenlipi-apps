package com.example.services

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.security.MessageDigest

enum class QuranEditionType(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val localFileName: String,
    val estimatedSizeMb: Double,
    val expectedSha256: String?,
    val sourceAttributionBn: String,
    val licenseNoteBn: String
) {
    HAFEZI_15_LINE(
        id = "hafezi_15_line",
        titleBn = "১৫-লাইন হাফেজী কুরআন (PDF মুসহাফ)",
        subtitleBn = "ইমদাদিয়া স্ট্যান্ডার্ড ১৫-লাইন মুসহাফ লেআউট • ৬১৪ পৃষ্ঠা",
        localFileName = "quran_hafezi_15line.pdf",
        estimatedSizeMb = 15.0,
        expectedSha256 = "6131a461d40be6e385f2f9c0b9ffd14c6a27a496f6e475ff4cf1256926957d58",
        sourceAttributionBn = "প্রজেক্টে সংযুক্ত ১৫-লাইন হাফেজী কুরআন মুসহাফ (সম্পূর্ণ অফলাইন)",
        licenseNoteBn = "ব্যক্তিগত তিলাওয়াত ও অফলাইন পাঠের জন্য প্রজেক্ট অ্যাসেট হিসেবে সংরক্ষিত"
    ),
    NOORANI_EDITION(
        id = "noorani_edition",
        titleBn = "নূরানী কুরআন (ইন্দো-পাক স্পষ্ট লিপি)",
        subtitleBn = "স্পষ্ট হরকত ও ওয়াকফ চিহ্নযুক্ত নূরানী লিপি ও অনুমোদিত PDF সাপোর্ট",
        localFileName = "quran_noorani_edition.pdf",
        estimatedSizeMb = 22.0,
        expectedSha256 = null,
        sourceAttributionBn = "ইন্দো-পাক নূরানী লিপি (Lateef SIL OFL + তানযীল উসমানী টেক্সট) / ব্যবহারকারীর অনুমোদিত নূরানী PDF",
        licenseNoteBn = "কপিরাইট সুরক্ষার স্বার্থে অনুমতি ছাড়া কোনো মুদ্রিত নূরানী PDF অ্যাপে বান্ডেল করা হয়নি; আপনি আপনার বৈধ নূরানী PDF যুক্ত করে অফলাইনে পড়তে পারেন অথবা বিল্ট-ইন নূরানী লিপিতে পড়তে পারেন।"
    )
}

data class QuranEditionStatus(
    val edition: QuranEditionType,
    val isInstalledOffline: Boolean,
    val isIntegrityVerified: Boolean,
    val fileSizeBytes: Long,
    val sha256Short: String?,
    val lastReadPage: Int,
    val bookmarkCount: Int
)

sealed class QuranImportResult {
    data class Success(val fileSizeBytes: Long, val sha256: String) : QuranImportResult()
    data class Failure(val reasonBn: String) : QuranImportResult()
}

/**
 * Unified offline Quran edition manager with SHA-256 verification, PDF magic-header validation,
 * corruption detection, and separate per-edition state (Hafizi 15-Line vs Noorani Edition).
 *
 * Strictly enforces copyright safety: never embeds or downloads unauthorized copyrighted PDFs.
 */
object QuranEditionManager {

    private const val PREFS_NAME = "dinlipi_quran_editions_prefs"
    private const val MIN_VALID_PDF_BYTES = 100_000L // 100 KB sanity floor for a Mushaf PDF

    fun getLocalFile(context: Context, edition: QuranEditionType): File =
        File(context.filesDir, edition.localFileName)

    /**
     * Checks whether a file starts with the standard PDF magic header "%PDF-".
     */
    fun hasValidPdfHeader(file: File): Boolean {
        if (!file.exists() || file.length() < 8L) return false
        return runCatching {
            FileInputStream(file).use { fis ->
                val header = ByteArray(5)
                val read = fis.read(header)
                read == 5 &&
                    header[0] == '%'.code.toByte() &&
                    header[1] == 'P'.code.toByte() &&
                    header[2] == 'D'.code.toByte() &&
                    header[3] == 'F'.code.toByte() &&
                    header[4] == '-'.code.toByte()
            }
        }.getOrDefault(false)
    }

    /**
     * Computes lowercase SHA-256 hex digest of any file or input stream.
     */
    fun computeSha256(file: File): String? {
        if (!file.exists()) return null
        return runCatching {
            FileInputStream(file).use { computeSha256(it) }
        }.getOrNull()
    }

    fun computeSha256(input: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        var bytesRead: Int
        while (input.read(buffer).also { bytesRead = it } != -1) {
            digest.update(buffer, 0, bytesRead)
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * Verifies offline file existence, minimum size, PDF magic header, and SHA-256 checksum (if known).
     */
    suspend fun verifyEditionIntegrity(
        context: Context,
        edition: QuranEditionType
    ): QuranEditionStatus = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val file = getLocalFile(context, edition)

        // For bundled Hafizi Quran, copy from asset if not yet installed
        if (edition == QuranEditionType.HAFEZI_15_LINE && (!file.exists() || file.length() < 10_000_000L)) {
            HafeziPdfRendererService.ensureRenderer(context)
        }

        val exists = file.exists() && file.length() >= MIN_VALID_PDF_BYTES
        val validHeader = exists && hasValidPdfHeader(file)
        val computedHash = if (validHeader) computeSha256(file) else null
        val hashMatches = when {
            !validHeader || computedHash == null -> false
            edition.expectedSha256 != null -> computedHash.equals(edition.expectedSha256, ignoreCase = true)
            else -> {
                val storedHash = prefs.getString("sha256_${edition.id}", null)
                storedHash == null || storedHash.equals(computedHash, ignoreCase = true)
            }
        }

        val lastRead = if (edition == QuranEditionType.HAFEZI_15_LINE) {
            HafeziPdfRendererService.getLastReadPage(context)
        } else {
            prefs.getInt("last_read_${edition.id}", 1)
        }
        val bookmarkCount = if (edition == QuranEditionType.HAFEZI_15_LINE) {
            HafeziPdfRendererService.getBookmarkedPages(context).size
        } else {
            (prefs.getStringSet("bookmarks_${edition.id}", emptySet()) ?: emptySet()).size
        }

        QuranEditionStatus(
            edition = edition,
            isInstalledOffline = exists,
            isIntegrityVerified = validHeader && hashMatches,
            fileSizeBytes = if (file.exists()) file.length() else 0L,
            sha256Short = computedHash?.take(12)?.uppercase(),
            lastReadPage = lastRead,
            bookmarkCount = bookmarkCount
        )
    }

    /**
     * Imports a user-provided authorized Noorani Quran PDF safely with atomic copy,
     * PDF header validation, and SHA-256 persistence (never re-copies if already stored).
     */
    suspend fun importAuthorizedNooraniPdf(
        context: Context,
        sourceUri: Uri,
        onProgress: (Float) -> Unit = {}
    ): QuranImportResult = withContext(Dispatchers.IO) {
        val targetFile = getLocalFile(context, QuranEditionType.NOORANI_EDITION)
        val tempFile = File(context.filesDir, "${QuranEditionType.NOORANI_EDITION.localFileName}.tmp")
        try {
            if (tempFile.exists()) tempFile.delete()
            val resolver = context.contentResolver
            val totalBytes = runCatching {
                resolver.openAssetFileDescriptor(sourceUri, "r")?.use { it.length } ?: -1L
            }.getOrDefault(-1L)

            val digest = MessageDigest.getInstance("SHA-256")
            var copied = 0L

            resolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        copied += read
                        if (totalBytes > 0L) {
                            onProgress((copied.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                    output.flush()
                }
            } ?: return@withContext QuranImportResult.Failure("নির্বাচিত ফাইলটি পড়া যায়নি।")

            if (copied < MIN_VALID_PDF_BYTES || !hasValidPdfHeader(tempFile)) {
                tempFile.delete()
                return@withContext QuranImportResult.Failure("ফাইলটি বৈধ কুরআন PDF নয় বা ফাইলটি ক্ষতিগ্রস্ত (Corrupted)।")
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            val sha256 = digest.digest().joinToString("") { "%02x".format(it) }
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putString("sha256_${QuranEditionType.NOORANI_EDITION.id}", sha256)
                .putLong("size_${QuranEditionType.NOORANI_EDITION.id}", targetFile.length())
                .apply()

            onProgress(1f)
            QuranImportResult.Success(fileSizeBytes = targetFile.length(), sha256 = sha256)
        } catch (e: Exception) {
            tempFile.delete()
            QuranImportResult.Failure("আমদানি ব্যর্থ হয়েছে: ${e.message ?: "অজানা ত্রুটি"}")
        }
    }

    fun getEditionLastReadPage(context: Context, edition: QuranEditionType): Int {
        if (edition == QuranEditionType.HAFEZI_15_LINE) {
            return HafeziPdfRendererService.getLastReadPage(context)
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt("last_read_${edition.id}", 1)
    }

    fun setEditionLastReadPage(context: Context, edition: QuranEditionType, page: Int) {
        if (edition == QuranEditionType.HAFEZI_15_LINE) {
            HafeziPdfRendererService.setLastReadPage(context, page)
            return
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt("last_read_${edition.id}", page.coerceAtLeast(1)).apply()
    }
}
