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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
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
     * Strict 3-page LRU cache to prevent memory bloat and Out-Of-Memory (OOM) issues.
     * When evicted, bitmaps are recycled immediately.
     */
    private val pageBitmapCache = object : LruCache<Int, Bitmap>(3) {
        override fun entryRemoved(evicted: Boolean, key: Int, oldValue: Bitmap, newValue: Bitmap?) {
            super.entryRemoved(evicted, key, oldValue, newValue)
            if (evicted && oldValue !== newValue && !oldValue.isRecycled) {
                oldValue.recycle()
            }
        }
    }

    /**
     * Initializes or verifies the PdfRenderer.
     * Copies the PDF from assets to internal storage if not already present or if incomplete.
     */
    suspend fun ensureRenderer(context: Context): Int = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (renderer != null && pfd != null) {
                return@withLock cachedTotalPages
            }

            try {
                val targetFile = File(context.filesDir, LOCAL_FILE_NAME)
                var expectedAssetLength = 0L
                try {
                    context.assets.open(ASSET_FILE_NAME).use { input ->
                        expectedAssetLength = input.available().toLong()
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Cannot determine asset length, will proceed with standard copy", e)
                }

                if (!targetFile.exists() || targetFile.length() == 0L || (expectedAssetLength > 0 && targetFile.length() != expectedAssetLength)) {
                    Log.i(TAG, "Copying $ASSET_FILE_NAME to ${targetFile.absolutePath}...")
                    context.assets.open(ASSET_FILE_NAME).use { input ->
                        FileOutputStream(targetFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                }

                val descriptor = ParcelFileDescriptor.open(targetFile, ParcelFileDescriptor.MODE_READ_ONLY)
                val pdfRenderer = PdfRenderer(descriptor)
                pfd = descriptor
                renderer = pdfRenderer
                cachedTotalPages = pdfRenderer.pageCount.coerceAtLeast(HafeziPageMapping.TOTAL_PDF_PAGES)
                Log.i(TAG, "PdfRenderer opened successfully. Page count: $cachedTotalPages")
                cachedTotalPages
            } catch (e: Throwable) {
                Log.e(TAG, "Failed to initialize native PdfRenderer: ${e.message}", e)
                // Fallback page count so the app UI remains operable even in mock/Robolectric tests
                cachedTotalPages = HafeziPageMapping.TOTAL_PDF_PAGES
                cachedTotalPages
            }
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
            // Double check cache under lock
            synchronized(pageBitmapCache) {
                val existing = pageBitmapCache.get(clampedPage)
                if (existing != null && !existing.isRecycled) {
                    return@withLock existing
                }
            }

            val r = renderer ?: run {
                ensureRenderer(context)
                renderer
            } ?: return@withLock null

            val pageIndex = clampedPage - 1
            if (pageIndex < 0 || pageIndex >= r.pageCount) {
                return@withLock null
            }

            var pdfPage: PdfRenderer.Page? = null
            try {
                pdfPage = r.openPage(pageIndex)

                val originalWidth = pdfPage.width.toFloat()
                val originalHeight = pdfPage.height.toFloat()

                // Calculate proportional scale to fit width cleanly
                val renderWidth: Int
                val renderHeight: Int
                if (targetWidth > 0 && targetHeight > 0) {
                    val scaleX = targetWidth / originalWidth
                    val scaleY = targetHeight / originalHeight
                    val scale = minOf(scaleX, scaleY).coerceIn(1.0f, 3.5f)
                    renderWidth = (originalWidth * scale).toInt().coerceAtLeast(1)
                    renderHeight = (originalHeight * scale).toInt().coerceAtLeast(1)
                } else {
                    renderWidth = (originalWidth * 2f).toInt().coerceAtLeast(1)
                    renderHeight = (originalHeight * 2f).toInt().coerceAtLeast(1)
                }

                val bitmap = Bitmap.createBitmap(renderWidth, renderHeight, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)

                pdfPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                synchronized(pageBitmapCache) {
                    pageBitmapCache.put(clampedPage, bitmap)
                }

                bitmap
            } catch (e: Throwable) {
                Log.e(TAG, "Error rendering page $clampedPage: ${e.message}", e)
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
        if (next <= cachedTotalPages) {
            renderPage(context, next, targetWidth, targetHeight)
        }
        if (prev >= 1) {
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
