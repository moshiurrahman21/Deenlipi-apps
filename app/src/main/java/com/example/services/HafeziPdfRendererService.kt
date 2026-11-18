package com.example.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.Log
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object HafeziPdfRendererService {
    private const val TAG = "HafeziPdfRenderer"
    private const val ASSET_FILE_NAME = "hafezi_quran.pdf"
    private const val LOCAL_FILE_NAME = "quran_hafezi_15line.pdf"
    private const val PREFS_NAME = "dinlipi_hafezi_pdf_prefs"
    private const val KEY_LAST_READ_PAGE = "last_read_page"
    private const val KEY_BOOKMARKS = "pdf_bookmarks"

    private val mutex = Mutex()
    private var pfd: ParcelFileDescriptor? = null
    private var renderer: PdfRenderer? = null
    private var cachedTotalPages: Int = HafeziPageMapping.TOTAL_PDF_PAGES

    /**
     * Resilient 6-page LRU cache for buttery-smooth forward/backward reading without thrashing.
     * Note: Bitmaps are intentionally NOT manually recycled on eviction. In Android 8.0+ (API 26+),
     * bitmap memory resides in native allocations managed safely by Android Garbage Collection.
     * Forcible recycling during UI transitions causes fatal "Canvas: trying to use a recycled bitmap"
     * crashes in Jetpack Compose when hardware rendering is asynchronous.
     */
    private val pageBitmapCache = LruCache<Int, Bitmap>(6)

    private fun closeRendererOnly() {
        try {
            renderer?.close()
            pfd?.close()
        } catch (e: Throwable) {
            Log.w(TAG, "Error closing internal renderer", e)
        } finally {
            renderer = null
            pfd = null
        }
    }

    fun isPdfInstalled(context: Context): Boolean {
        val targetFile = File(context.filesDir, LOCAL_FILE_NAME)
        val fileValid = targetFile.exists() && targetFile.length() > 10_000_000L
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (fileValid && !prefs.getBoolean("pdf_copied_ready", false)) {
            prefs.edit().putBoolean("pdf_copied_ready", true).apply()
        }
        return fileValid
    }

    fun isRendererReady(): Boolean {
        return renderer != null && pfd != null
    }

    /**
     * Internal un-synchronized initialization logic.
     * MUST be called under [mutex] lock to avoid race conditions.
     */
    private fun ensureRendererInternal(context: Context): Int {
        val targetFile = File(context.filesDir, LOCAL_FILE_NAME)
        if (renderer != null && pfd != null && targetFile.exists() && targetFile.length() > 10_000_000L) {
            return cachedTotalPages
        }
        if (renderer != null || pfd != null) {
            closeRendererOnly()
        }

        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val isAlreadyReady = prefs.getBoolean("pdf_copied_ready", false)

            // Only copy if file is missing, size is too small (<10MB), or flag is false
            if (!targetFile.exists() || targetFile.length() < 10_000_000L || !isAlreadyReady) {
                Log.i(TAG, "Copying $ASSET_FILE_NAME to ${targetFile.absolutePath}...")
                val tempFile = File(context.filesDir, "$LOCAL_FILE_NAME.tmp")
                if (tempFile.exists()) {
                    tempFile.delete()
                }

                context.assets.open(ASSET_FILE_NAME).use { input ->
                    FileOutputStream(tempFile).use { output ->
                        input.copyTo(output, bufferSize = 64 * 1024)
                        output.flush()
                    }
                }
                if (tempFile.exists() && tempFile.length() > 10_000_000L) {
                    if (targetFile.exists()) {
                        targetFile.delete()
                    }
                    val renamed = tempFile.renameTo(targetFile)
                    if (!renamed || !targetFile.exists() || targetFile.length() < 10_000_000L) {
                        Log.w(TAG, "Atomic renameTo failed; falling back to direct stream copy")
                        tempFile.inputStream().use { src ->
                            targetFile.outputStream().use { dst ->
                                src.copyTo(dst, bufferSize = 64 * 1024)
                                dst.flush()
                            }
                        }
                        tempFile.delete()
                    }
                    if (targetFile.exists() && targetFile.length() > 10_000_000L) {
                        prefs.edit().putBoolean("pdf_copied_ready", true).apply()
                        Log.i(TAG, "PDF successfully installed to internal storage: ${targetFile.length()} bytes")
                    } else {
                        prefs.edit().putBoolean("pdf_copied_ready", false).apply()
                        Log.w(TAG, "Target file invalid after fallback copy")
                    }
                } else {
                    prefs.edit().putBoolean("pdf_copied_ready", false).apply()
                    Log.w(TAG, "Temp file copy was incomplete: ${tempFile.length()} bytes")
                }
            }

            if (!targetFile.exists() || targetFile.length() < 10_000_000L) {
                throw IOException("Hafezi Quran PDF file is missing or incomplete: ${targetFile.absolutePath}")
            }

            val descriptor = ParcelFileDescriptor.open(targetFile, ParcelFileDescriptor.MODE_READ_ONLY)
            pfd = descriptor
            val pdfRenderer = PdfRenderer(descriptor)
            renderer = pdfRenderer
            cachedTotalPages = pdfRenderer.pageCount.coerceAtLeast(HafeziPageMapping.TOTAL_PDF_PAGES)
            Log.i(TAG, "PdfRenderer opened successfully. Page count: $cachedTotalPages")
            return cachedTotalPages
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to initialize native PdfRenderer: ${e.message}", e)
            closeRendererOnly()
            // Fallback page count so the app UI remains operable even in mock/Robolectric tests
            cachedTotalPages = HafeziPageMapping.TOTAL_PDF_PAGES
            return cachedTotalPages
        }
    }

    /**
     * Initializes or verifies the PdfRenderer.
     * Safe to call from any coroutine context.
     */
    suspend fun ensureRenderer(context: Context): Int = withContext(Dispatchers.IO) {
        mutex.withLock {
            ensureRendererInternal(context)
        }
    }

    /**
     * Renders a specific 1-indexed PDF page off the main thread.
     * Returns cached bitmap if available, otherwise renders fresh and caches it.
     */
    suspend fun renderPage(
        context: Context,
        pageNumber: Int,
        targetWidth: Int,
        targetHeight: Int
    ): Bitmap? = withContext(Dispatchers.IO) {
        val clampedPage = pageNumber.coerceIn(1, cachedTotalPages)

        // 1. Fast check in memory cache
        synchronized(pageBitmapCache) {
            val existing = pageBitmapCache.get(clampedPage)
            if (existing != null && !existing.isRecycled) {
                return@withContext existing
            }
        }

        // 2. Render under lock on background thread
        mutex.withLock {
            if (!coroutineContext.isActive) return@withLock null

            // Double check cache under lock
            synchronized(pageBitmapCache) {
                val existing = pageBitmapCache.get(clampedPage)
                if (existing != null && !existing.isRecycled) {
                    return@withLock existing
                }
            }

            val r = renderer ?: run {
                ensureRendererInternal(context)
                renderer
            } ?: return@withLock null

            val pageIndex = clampedPage - 1
            if (pageIndex < 0 || pageIndex >= r.pageCount) {
                return@withLock null
            }

            if (!coroutineContext.isActive) return@withLock null

            var pdfPage: PdfRenderer.Page? = null
            try {
                pdfPage = r.openPage(pageIndex)

                val originalWidth = pdfPage.width.toFloat()
                val originalHeight = pdfPage.height.toFloat()

                // Calculate proportional scale to fit width cleanly while respecting max safe memory
                val renderWidth: Int
                val renderHeight: Int
                val maxDim = 1600f
                if (targetWidth > 0 && targetHeight > 0) {
                    val scaleX = targetWidth / originalWidth
                    val scaleY = targetHeight / originalHeight
                    val scale = minOf(scaleX, scaleY).coerceIn(1.0f, 2.5f)
                    val rawW = originalWidth * scale
                    val rawH = originalHeight * scale
                    val downscale = if (rawW > maxDim || rawH > maxDim) {
                        maxDim / maxOf(rawW, rawH)
                    } else 1.0f
                    renderWidth = (rawW * downscale).toInt().coerceAtLeast(1)
                    renderHeight = (rawH * downscale).toInt().coerceAtLeast(1)
                } else {
                    renderWidth = originalWidth.toInt().coerceAtLeast(1)
                    renderHeight = originalHeight.toInt().coerceAtLeast(1)
                }

                if (!coroutineContext.isActive) return@withLock null

                val bitmap = try {
                    Bitmap.createBitmap(renderWidth, renderHeight, Bitmap.Config.ARGB_8888)
                } catch (oom: OutOfMemoryError) {
                    Log.w(TAG, "OOM creating bitmap for page $clampedPage, clearing cache and using fallback scale", oom)
                    synchronized(pageBitmapCache) {
                        pageBitmapCache.evictAll()
                    }
                    System.gc()
                    // PdfRenderer strictly requires ARGB_8888; do not use RGB_565 as it throws IllegalArgumentException
                    val fallbackW = (renderWidth / 2).coerceAtLeast(1)
                    val fallbackH = (renderHeight / 2).coerceAtLeast(1)
                    Bitmap.createBitmap(fallbackW, fallbackH, Bitmap.Config.ARGB_8888)
                }
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)

                pdfPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                synchronized(pageBitmapCache) {
                    pageBitmapCache.put(clampedPage, bitmap)
                }

                bitmap
            } catch (e: Throwable) {
                Log.e(TAG, "Error rendering page $clampedPage: ${e.message}", e)
                // If renderer encountered an illegal state, close and reset it so next render will recover
                if (e is IllegalStateException) {
                    closeRendererOnly()
                }
                null
            } finally {
                try {
                    pdfPage?.close()
                } catch (e: Exception) {
                    Log.w(TAG, "Error closing PdfRenderer.Page", e)
                }
            }
        }
    }

    /**
     * Prefetches adjacent pages (previous and next) in the background
     * to ensure buttery-smooth navigation.
     */
    suspend fun prefetchAdjacent(
        context: Context,
        currentPage: Int,
        targetWidth: Int,
        targetHeight: Int
    ) = withContext(Dispatchers.IO) {
        val next = currentPage + 1
        val prev = currentPage - 1
        if (coroutineContext.isActive && next <= cachedTotalPages) {
            renderPage(context, next, targetWidth, targetHeight)
        }
        if (coroutineContext.isActive && prev >= 1) {
            renderPage(context, prev, targetWidth, targetHeight)
        }
    }

    /**
     * Closes the PdfRenderer and recycles all memory bitmaps.
     */
    fun close() {
        try {
            synchronized(pageBitmapCache) {
                pageBitmapCache.evictAll()
            }
            renderer?.close()
            pfd?.close()
        } catch (e: Exception) {
            Log.w(TAG, "Error during renderer cleanup", e)
        } finally {
            renderer = null
            pfd = null
        }
    }

    // --- Persistence (Last-read page & Bookmarks) ---

    fun getLastReadPage(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_LAST_READ_PAGE, HafeziPageMapping.FIRST_QURAN_PDF_PAGE)
    }

    fun setLastReadPage(context: Context, pageNumber: Int) {
        val clamped = pageNumber.coerceIn(1, HafeziPageMapping.TOTAL_PDF_PAGES)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_LAST_READ_PAGE, clamped).apply()
    }

    fun getBookmarkedPages(context: Context): Set<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getStringSet(KEY_BOOKMARKS, emptySet()) ?: emptySet()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun toggleBookmark(context: Context, pageNumber: Int): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = getBookmarkedPages(context).toMutableSet()
        val isNowBookmarked: Boolean
        if (current.contains(pageNumber)) {
            current.remove(pageNumber)
            isNowBookmarked = false
        } else {
            current.add(pageNumber)
            isNowBookmarked = true
        }
        prefs.edit().putStringSet(KEY_BOOKMARKS, current.map { it.toString() }.toSet()).apply()
        return isNowBookmarked
    }

    fun isBookmarked(context: Context, pageNumber: Int): Boolean {
        return getBookmarkedPages(context).contains(pageNumber)
    }
}
