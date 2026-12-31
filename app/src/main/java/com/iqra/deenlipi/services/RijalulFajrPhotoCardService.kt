package com.iqra.deenlipi.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.iqra.deenlipi.R
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.config.BengaliFormat
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

enum class RijalulCardMode(val id: String, val labelBn: String) {
    DAILY_HERO("DAILY_HERO", "দৈনিক ফজর"),
    GROUP_FAJR("GROUP_FAJR", "গ্রুপ ফটো"),
    DAWAH_INVITE("DAWAH_INVITE", "দাওয়াত কার্ড"),
    ATTENDANCE_40_CARD("ATTENDANCE_40_CARD", "৪০-দিন কার্ড"),
    FB_PROFILE_FRAME("FB_PROFILE_FRAME", "FB ফ্রেম"),
    MOSQUE_WALL_POSTER("MOSQUE_WALL_POSTER", "দেয়াল পোস্টার"),
    CERTIFICATE_40("CERTIFICATE_40", "৪০-দিন সনদ")
}

enum class RijalulCardTheme(
    val id: String,
    val titleBn: String,
    val bgTopHex: String,
    val bgBottomHex: String,
    val surfaceTintHex: String,
    val accentHex: String,
    val primaryTextHex: String,
    val mutedTextHex: String
) {
    IVORY_MINIMAL(
        id = "IVORY_MINIMAL",
        titleBn = "কটন আইভরি",
        bgTopHex = "#FAF7F1",
        bgBottomHex = "#F0E9DC",
        surfaceTintHex = "#FFFFFFFF",
        accentHex = "#144535",
        primaryTextHex = "#17231F",
        mutedTextHex = "#5A6B63"
    ),
    EMERALD_NOOR(
        id = "EMERALD_NOOR",
        titleBn = "দীপ এমেরাল্ড",
        bgTopHex = "#0D2820",
        bgBottomHex = "#153D31",
        surfaceTintHex = "#14FFFFFF",
        accentHex = "#DEC185",
        primaryTextHex = "#FAF8F3",
        mutedTextHex = "#BFD5CC"
    ),
    SAGE_PARCHMENT(
        id = "SAGE_PARCHMENT",
        titleBn = "ভোরের স্নিগ্ধতা",
        bgTopHex = "#EEF3EE",
        bgBottomHex = "#DFEAE0",
        surfaceTintHex = "#F7FBF7",
        accentHex = "#184E3C",
        primaryTextHex = "#162620",
        mutedTextHex = "#53685F"
    ),
    MIDNIGHT_DAWN(
        id = "MIDNIGHT_DAWN",
        titleBn = "ফজর নীলিমা",
        bgTopHex = "#121C2E",
        bgBottomHex = "#1B2C47",
        surfaceTintHex = "#14FFFFFF",
        accentHex = "#E2B86F",
        primaryTextHex = "#F8FAFC",
        mutedTextHex = "#B6C5DC"
    ),
    SAND_STONE(
        id = "SAND_STONE",
        titleBn = "মদিনা স্যান্ড",
        bgTopHex = "#241D17",
        bgBottomHex = "#372C23",
        surfaceTintHex = "#14FFFFFF",
        accentHex = "#E4C48C",
        primaryTextHex = "#FCF8F2",
        mutedTextHex = "#D2C3B2"
    ),
    ANDALUS_MAROON(
        id = "ANDALUS_MAROON",
        titleBn = "আন্দালুসিয়ান",
        bgTopHex = "#291318",
        bgBottomHex = "#3D1D24",
        surfaceTintHex = "#14FFFFFF",
        accentHex = "#DFBF84",
        primaryTextHex = "#FAF5EC",
        mutedTextHex = "#D7C1C5"
    )
}

data class RijalulPhotoCardInput(
    val mode: RijalulCardMode = RijalulCardMode.DAILY_HERO,
    val theme: RijalulCardTheme = RijalulCardTheme.EMERALD_NOOR,
    val personName: String = "রিজালুল ফজর সাথী",
    val mosqueName: String = "মহল্লা জামে মসজিদ",
    val currentDays: Int = 1,
    val goalDays: Int = 40,
    val streakDays: Int = 1,
    val invitationText: String = RijalulFajrPhotoCardService.CALL_TO_ACTION_PRESETS.first(),
    val fajrTimeText: String = "",
    val guardianOrTeam: String = "",
    val photoPath: String = "",
    val dateLabelBn: String = BengaliFormat.todayDateKey(),
    val showLampGrid: Boolean = true,
    val campaignTitle: String = "রিজালুল ফজর ৪০ দিন চ্যালেঞ্জ",
    val imamName: String = "",
    val issuerAuthority: String = "",
    val rankNumber: Int = 0,
    val rankTierBn: String = "",
    val congregationCount: Int = 0,
    val serialNumber: Int = 0,
    val mosqueCode: String = ""
)

/**
 * Renders 1080x1350 (4:5 portrait) PNG social cards for Rijalul Fajr daily sharing & invites,
 * plus 1654x2339 (200 DPI A4 Portrait) formal Mosque honor certificates ready for gallery saving and print.
 */
object RijalulFajrPhotoCardService {

    const val CARD_WIDTH = 1080
    const val CARD_HEIGHT = 1350
    const val CERT_WIDTH = 1654
    const val CERT_HEIGHT = 2339

    private const val PREFS_NAME = "deenlipi_rijalul_prefs"
    private const val KEY_SAVED_MOSQUE_NAME = "saved_mosque_name"
    private const val KEY_SAVED_FAJR_TIME = "saved_fajr_time"
    private const val KEY_SAVED_IMAM_NAME = "saved_imam_name"
    private const val KEY_SAVED_ISSUER_AUTHORITY = "saved_issuer_authority"

    private val PLACEHOLDER_MOSQUES = setOf(
        "",
        "মহল্লা জামে মসজিদ",
        "আমাদের মহল্লা মসজিদ",
        "আমার মহল্লা / জামে মসজিদ",
        "মহল্লা মসজিদ ও আশপাশ"
    )

    fun getSavedMosqueName(context: Context, fallback: String = ""): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_SAVED_MOSQUE_NAME, "")?.trim().orEmpty()
        if (saved.isNotBlank()) return saved
        val cleanFallback = fallback.trim()
        return cleanFallback.ifBlank { "মহল্লা জামে মসজিদ" }
    }

    fun saveMosqueName(context: Context, mosqueName: String) {
        val clean = mosqueName.trim()
        if (clean.isBlank() || clean in PLACEHOLDER_MOSQUES) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SAVED_MOSQUE_NAME, clean)
            .apply()
    }

    fun getSavedFajrTime(context: Context, fallback: String = ""): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_SAVED_FAJR_TIME, "")?.trim().orEmpty()
        return saved.ifBlank { fallback.trim() }
    }

    fun saveFajrTime(context: Context, fajrTime: String) {
        val clean = fajrTime.trim()
        if (clean.isBlank()) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SAVED_FAJR_TIME, clean)
            .apply()
    }

    fun getSavedImamName(context: Context, fallback: String = ""): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_SAVED_IMAM_NAME, "")?.trim().orEmpty()
        return saved.ifBlank { fallback.trim() }
    }

    fun saveImamName(context: Context, imamName: String) {
        val clean = imamName.trim()
        if (clean.isBlank()) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SAVED_IMAM_NAME, clean)
            .apply()
    }

    fun getSavedIssuerAuthority(context: Context, fallback: String = ""): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_SAVED_ISSUER_AUTHORITY, "")?.trim().orEmpty()
        return saved.ifBlank { fallback.trim() }
    }

    fun saveIssuerAuthority(context: Context, authority: String) {
        val clean = authority.trim()
        if (clean.isBlank()) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SAVED_ISSUER_AUTHORITY, clean)
            .apply()
    }

    val CALL_TO_ACTION_PRESETS: List<String> = listOf(
        "আমি শুরু করেছি — আপনি কি আসছেন?",
        "আমাদের এলাকায় শুরু হয়েছে • রিজালুল ফজর",
        "আলহামদুলিল্লাহ, আজকের ফজর সম্পন্ন!",
        "আগামীকাল ফজরে মসজিদে দেখা হবে ইনশাআল্লাহ",
        "৪০ দিন জামাতে ফজর চ্যালেঞ্জে অংশ নিলাম"
    )

    val INVITE_PRESETS: List<String> = listOf(
        "আপনার এলাকায় শুরু হয়েছে রিজালুল ফজর — কাল ফজরে সাথে চলুন",
        "নামাজের দাওয়াত: ভোরের বরকতময় জামাতে আমাদের সাথী হোন",
        "আমি শুরু করেছি, আপনার সন্তানকেও ফজরের জামাতে পাঠান",
        "ভোরের স্নিগ্ধ বাতাসে মসজিদের পথে একসাথে চলি"
    )

    val GROUP_FAJR_MOTIVATION_PRESETS: List<String> = listOf(
        "আলহামদুলিল্লাহ — আজকের ফজরের জামাতে আমরা একসাথে",
        "আমাদের মহল্লায় চলমান ৪০ দিনের রিজালুল ফজর কর্মসূচি",
        "আগামীকাল ফজরে মসজিদে আপনার অপেক্ষায় থাকব ইনশাআল্লাহ",
        "ভোরের জামাতে একসাথে দাঁড়ানোই আমাদের প্রকৃত শক্তি"
    )

    fun buildGroupFajrShareCaptionBn(input: RijalulPhotoCardInput): String {
        val safeMosque = input.mosqueName.trim().ifBlank { "আমাদের মহল্লা জামে মসজিদ" }
        val safeDays = input.currentDays.coerceAtLeast(1)
        val safeGoal = input.goalDays.coerceIn(7, 365)
        val countPart = if (input.congregationCount > 0) {
            "আজকের ফজরের জামাতে উপস্থিত ${BengaliFormat.number(input.congregationCount)} জন সাথী।"
        } else {
            "আলহামদুলিল্লাহ, আজকের ফজরের জামাতে আমাদের দলগত অংশগ্রহণ।"
        }
        val quote = input.invitationText.trim().ifBlank { GROUP_FAJR_MOTIVATION_PRESETS.first() }
        return buildString {
            appendLine("$quote")
            appendLine()
            appendLine("মসজিদ: $safeMosque")
            appendLine("চলমান কর্মসূচি: দিন ${BengaliFormat.number(safeDays)}/${BengaliFormat.number(safeGoal)} · $countPart")
            appendLine("আপনার এলাকাতেও শুরু করুন ৪০ দিনের রিজালুল ফজর।")
            appendLine()
            append("#রিজালুল_ফজর #ফজর_জামাত #দ্বীনলিপি #Deenlipi")
        }.trim()
    }

    fun createCameraCaptureUri(context: Context): Pair<Uri, File>? {
        return runCatching {
            val dir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
            val photoFile = File(dir, "capture_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            uri to photoFile
        }.getOrNull()
    }

    /**
     * Saves a group or horizontal photo preserving its full wide landscape aspect ratio
     * (up to 1440px along the longer edge, EXIF-rotated upright) so everyone in a mosque
     * group photo remains clearly visible without square cropping.
     */
    fun savePickedGroupPhotoToAppStorage(context: Context, uri: Uri, keyPrefix: String): String? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

            var sampleSize = 1
            while (max(boundsOpts.outWidth, boundsOpts.outHeight) / sampleSize > 1800) {
                sampleSize *= 2
            }

            val orientation = runCatching {
                context.contentResolver.openInputStream(uri)?.use { exifStream ->
                    ExifInterface(exifStream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

            val rotationDeg = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawDecoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val upright = if (rotationDeg != 0f) {
                val rotMatrix = Matrix().apply { postRotate(rotationDeg) }
                Bitmap.createBitmap(rawDecoded, 0, 0, rawDecoded.width, rawDecoded.height, rotMatrix, true).also {
                    if (it !== rawDecoded) rawDecoded.recycle()
                }
            } else {
                rawDecoded
            }

            val maxEdge = 1440
            val finalBmp = if (upright.width > maxEdge || upright.height > maxEdge) {
                val ratio = minOf(maxEdge.toFloat() / upright.width, maxEdge.toFloat() / upright.height)
                val targetW = (upright.width * ratio).toInt().coerceAtLeast(1)
                val targetH = (upright.height * ratio).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(upright, targetW, targetH, true).also {
                    if (it !== upright) upright.recycle()
                }
            } else {
                upright
            }

            val dir = File(context.filesDir, "rijalul_photos").apply { mkdirs() }
            val safeKey = keyPrefix.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "group" }
            val outFile = File(dir, "${safeKey}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { out ->
                finalBmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            finalBmp.recycle()
            outFile.absolutePath
        } catch (_: Throwable) {
            null
        }
    }

    fun savePickedPhotoToAppStorage(context: Context, uri: Uri, keyPrefix: String): String? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

            var sampleSize = 1
            while (boundsOpts.outWidth / sampleSize > 1200 && boundsOpts.outHeight / sampleSize > 1200) {
                sampleSize *= 2
            }

            val orientation = runCatching {
                context.contentResolver.openInputStream(uri)?.use { exifStream ->
                    ExifInterface(exifStream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

            val rotationDeg = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawDecoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val decoded = if (rotationDeg != 0f) {
                val rotMatrix = Matrix().apply { postRotate(rotationDeg) }
                Bitmap.createBitmap(rawDecoded, 0, 0, rawDecoded.width, rawDecoded.height, rotMatrix, true).also {
                    if (it !== rawDecoded) rawDecoded.recycle()
                }
            } else {
                rawDecoded
            }

            val croppedSquare = centerCropSquare(decoded, targetSize = 720)
            if (croppedSquare !== decoded) {
                decoded.recycle()
            }

            val dir = File(context.filesDir, "rijalul_photos").apply { mkdirs() }
            val safeKey = keyPrefix.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "profile" }
            val outFile = File(dir, "${safeKey}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { out ->
                croppedSquare.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            croppedSquare.recycle()
            outFile.absolutePath
        } catch (_: Throwable) {
            null
        }
    }

    private fun centerCropSquare(src: Bitmap, targetSize: Int): Bitmap {
        val side = minOf(src.width, src.height).coerceAtLeast(1)
        val xOff = (src.width - side) / 2
        val yOff = (src.height - side) / 2
        val square = Bitmap.createBitmap(src, xOff, yOff, side, side)
        if (side == targetSize) return square
        val scaled = Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
        if (scaled !== square) {
            square.recycle()
        }
        return scaled
    }

    fun renderCardBitmap(context: Context, input: RijalulPhotoCardInput): Bitmap {
        return when (input.mode) {
            RijalulCardMode.CERTIFICATE_40 -> renderA4CertificateBitmap(context, input)
            RijalulCardMode.GROUP_FAJR -> renderGroupFajrCard(context, input)
            RijalulCardMode.DAWAH_INVITE -> renderDawahInviteCard(context, input)
            RijalulCardMode.ATTENDANCE_40_CARD -> renderAttendance40Card(context, input)
            RijalulCardMode.FB_PROFILE_FRAME -> renderFbProfileFrameCard(context, input)
            RijalulCardMode.MOSQUE_WALL_POSTER -> renderMosqueWallPosterCard(context, input)
            RijalulCardMode.DAILY_HERO -> renderDailyHeroCard(context, input)
        }
    }

    /**
     * Handcrafted Editorial Group Photo Card (1080x1350):
     * Generous wide horizontal group photo matting window (944x550px) with zero text overlaid
     * on faces, crisp architectural hairline framing, 3-column hairline stats, and refined typography.
     */
    private fun renderGroupFajrCard(context: Context, input: RijalulPhotoCardInput): Bitmap {
        val w = CARD_WIDTH.toFloat()
        val h = CARD_HEIGHT.toFloat()
        val cx = w / 2f
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fontRegular = loadBengaliFont(context)
        val fontBold = Typeface.create(fontRegular, Typeface.BOLD)

        val bgTop = Color.parseColor(input.theme.bgTopHex)
        val bgBottom = Color.parseColor(input.theme.bgBottomHex)
        val surfaceTint = Color.parseColor(input.theme.surfaceTintHex)
        val accent = Color.parseColor(input.theme.accentHex)
        val textPrimary = Color.parseColor(input.theme.primaryTextHex)
        val textMuted = Color.parseColor(input.theme.mutedTextHex)
        val hairlineColor = Color.argb(58, Color.red(accent), Color.green(accent), Color.blue(accent))

        // 1. Serene editorial paper / matte gradient background
        canvas.drawRect(
            0f, 0f, w, h,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, h, bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
        )

        // 2. Crisp Editorial Hairline Border & Corner Brackets
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = hairlineColor
            strokeWidth = 1.8f
        }
        canvas.drawRect(44f, 44f, w - 44f, h - 44f, borderPaint)
        drawEditorialCornerBrackets(canvas, 44f, 44f, w - 44f, h - 44f, accent)

        // 3. Clean Magazine Masthead (Left: Eyebrow + Mosque Name, Right: Date Pill)
        val safeMosque = input.mosqueName.trim().ifBlank { "মহল্লা জামে মসজিদ" }
        val eyebrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 22f
            textAlign = Paint.Align.LEFT
            typeface = fontBold
            letterSpacing = 0.06f
        }
        canvas.drawText("রিজালুল ফজর · দলগত ফজর জামাত", 72f, 110f, eyebrowPaint)

        val mosquePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 40f
            textAlign = Paint.Align.LEFT
            typeface = fontBold
        }
        val ellipsizedMosque = TextUtils.ellipsize(safeMosque, mosquePaint, 670f, TextUtils.TruncateAt.END).toString()
        canvas.drawText(ellipsizedMosque, 72f, 162f, mosquePaint)

        // Clean right-aligned date chip
        val dateText = input.dateLabelBn.ifBlank { BengaliFormat.todayDateKey() }
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 21f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        val datePillRect = RectF(w - 284f, 108f, w - 72f, 156f)
        canvas.drawRoundRect(
            datePillRect,
            24f,
            24f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(22, Color.red(accent), Color.green(accent), Color.blue(accent))
            }
        )
        canvas.drawRoundRect(datePillRect, 24f, 24f, borderPaint)
        canvas.drawText(dateText, datePillRect.centerX(), datePillRect.centerY() + 7f, datePaint)

        // Subtle horizontal separator
        val sepPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = hairlineColor
            strokeWidth = 1.5f
        }
        canvas.drawLine(72f, 192f, w - 72f, 192f, sepPaint)

        // 4. Wide Horizontal Group Photo Frame (936x550px landscape — clear faces, zero clutter!)
        val photoRect = RectF(72f, 222f, w - 72f, 772f)
        val loadedPhoto = loadSafePhotoBitmap(input.photoPath)
        if (loadedPhoto != null) {
            drawRoundedCenterCropPhoto(canvas, loadedPhoto, photoRect, cornerRadius = 22f)
            loadedPhoto.recycle()
        } else {
            // Minimalist architectural placeholder when user hasn't picked group photo yet
            canvas.drawRoundRect(
                photoRect,
                22f,
                22f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = surfaceTint
                    style = Paint.Style.FILL
                }
            )
            drawMinimalMosqueSilhouette(canvas, photoRect.centerX(), photoRect.centerY() - 18f, accent, scale = 1.35f)
            canvas.drawText(
                "ফজর জামাতের দলগত ছবি যুক্ত করুন",
                photoRect.centerX(),
                photoRect.centerY() + 104f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    textSize = 26f
                    textAlign = Paint.Align.CENTER
                    typeface = fontRegular
                }
            )
        }
        // Subtle editorial matte border around photo
        canvas.drawRoundRect(
            photoRect,
            22f,
            22f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = Color.argb(90, Color.red(accent), Color.green(accent), Color.blue(accent))
                strokeWidth = 2f
            }
        )

        // 5. Structured 3-Column Editorial Stat Bar (clean hairline dividers, zero pill soup)
        val safeGoal = input.goalDays.coerceIn(7, 365)
        val safeDays = input.currentDays.coerceAtLeast(1)
        val statsTop = 812f
        val statsBottom = 944f
        val statsRect = RectF(72f, statsTop, w - 72f, statsBottom)
        canvas.drawRoundRect(
            statsRect,
            18f,
            18f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceTint }
        )
        canvas.drawRoundRect(statsRect, 18f, 18f, borderPaint)

        val colW = statsRect.width() / 3f
        val c1x = statsRect.left + colW * 0.5f
        val c2x = statsRect.left + colW * 1.5f
        val c3x = statsRect.left + colW * 2.5f
        canvas.drawLine(statsRect.left + colW, statsTop + 26f, statsRect.left + colW, statsBottom - 26f, sepPaint)
        canvas.drawLine(statsRect.left + colW * 2f, statsTop + 26f, statsRect.left + colW * 2f, statsBottom - 26f, sepPaint)

        val statValPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 38f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        val statLblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 21f
            textAlign = Paint.Align.CENTER
            typeface = fontRegular
        }

        val col1Val = "${BengaliFormat.number(safeDays)} / ${BengaliFormat.number(safeGoal)}"
        val col2Val = if (input.congregationCount > 0) {
            "${BengaliFormat.number(input.congregationCount)} জন"
        } else {
            "${BengaliFormat.number(input.streakDays.coerceAtLeast(1))} দিন"
        }
        val col2Lbl = if (input.congregationCount > 0) "আজকের উপস্থিতি" else "টানা ধারাবাহিকতা"
        val teamTitle = input.guardianOrTeam.trim().ifBlank { input.personName.trim().ifBlank { "রিজালুল ফজর" } }
        val col3Val = TextUtils.ellipsize(teamTitle, TextPaint(statValPaint).apply { textSize = 27f }, colW - 24f, TextUtils.TruncateAt.END).toString()

        canvas.drawText(col1Val, c1x, statsTop + 62f, statValPaint)
        canvas.drawText("ধারাবাহিক দিন", c1x, statsTop + 102f, statLblPaint)

        canvas.drawText(col2Val, c2x, statsTop + 62f, statValPaint)
        canvas.drawText(col2Lbl, c2x, statsTop + 102f, statLblPaint)

        canvas.drawText(col3Val, c3x, statsTop + 60f, Paint(statValPaint).apply { textSize = 27f })
        canvas.drawText("আয়োজক / দল", c3x, statsTop + 102f, statLblPaint)

        // 6. Subtle 40-Day Progress Bead Bar (optional)
        val quoteTopY = if (input.showLampGrid) {
            drawLampGrid(
                canvas = canvas,
                completedCount = safeDays,
                totalLamps = safeGoal.coerceAtMost(40),
                centerX = cx,
                usableWidth = 820f,
                startY = 986f,
                dotRadius = if (safeGoal > 20) 9.5f else 12f,
                rowGap = 32f,
                accent = accent,
                muted = textMuted
            )
            1068f
        } else {
            1016f
        }

        // 7. Editorial Brass Accent Rule & Pull-Quote
        canvas.drawLine(
            cx - 34f,
            quoteTopY,
            cx + 34f,
            quoteTopY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                strokeWidth = 3f
            }
        )
        val quoteText = input.invitationText.trim().ifBlank { GROUP_FAJR_MOTIVATION_PRESETS.first() }
        val quoteTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 33f
            typeface = fontBold
        }
        drawCenteredStaticLayout(canvas, "“$quoteText”", quoteTp, 860, 110f, quoteTopY + 26f, maxLines = 2)

        // 8. Discrete Editorial Colophon Footer
        canvas.drawText(
            "${AppConfig.APP_NAME_BN} · ${AppConfig.APP_NAME}",
            cx,
            1264f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 22f
                textAlign = Paint.Align.CENTER
                typeface = fontRegular
                letterSpacing = 0.08f
            }
        )

        return bitmap
    }

    /**
     * Handcrafted Bespoke Editorial Dawah Invitation Card (1080x1350):
     * Inspired by architectural print invitations — restrained fine lines, graceful Mihrab
     * outline, adaptive wide horizontal or circular portrait framing, and serene typography.
     */
    private fun renderDawahInviteCard(context: Context, input: RijalulPhotoCardInput): Bitmap {
        val w = CARD_WIDTH.toFloat()
        val h = CARD_HEIGHT.toFloat()
        val cx = w / 2f
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fontRegular = loadBengaliFont(context)
        val fontBold = Typeface.create(fontRegular, Typeface.BOLD)

        val bgTop = Color.parseColor(input.theme.bgTopHex)
        val bgBottom = Color.parseColor(input.theme.bgBottomHex)
        val surfaceTint = Color.parseColor(input.theme.surfaceTintHex)
        val accent = Color.parseColor(input.theme.accentHex)
        val textPrimary = Color.parseColor(input.theme.primaryTextHex)
        val textMuted = Color.parseColor(input.theme.mutedTextHex)
        val hairlineColor = Color.argb(60, Color.red(accent), Color.green(accent), Color.blue(accent))

        // 1. Clean cotton-paper / matte editorial backdrop
        canvas.drawRect(
            0f, 0f, w, h,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, h, bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
        )

        // 2. Whisper-thin Architectural Double Frame & Pointed Mihrab Arch
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = hairlineColor
            strokeWidth = 1.8f
        }
        canvas.drawRect(44f, 44f, w - 44f, h - 44f, framePaint)
        canvas.drawRect(58f, 58f, w - 58f, h - 58f, Paint(framePaint).apply {
            color = Color.argb(34, Color.red(accent), Color.green(accent), Color.blue(accent))
            strokeWidth = 1.2f
        })
        drawEditorialCornerBrackets(canvas, 44f, 44f, w - 44f, h - 44f, accent)
        drawMihrabBackdrop(canvas, accent, isCertificate = false)

        // 3. Calligraphic Eyebrow
        canvas.drawText(
            "حَيَّ عَلَى الصَّلَاةِ",
            cx,
            134f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 36f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )
        canvas.drawText(
            "ফজরের জামাতে সাদর আমন্ত্রণ",
            cx,
            178f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 23f
                textAlign = Paint.Align.CENTER
                typeface = fontRegular
                letterSpacing = 0.06f
            }
        )

        // 4. Adaptive Visual Focal Block (Wide Horizontal Photo vs Circular Portrait vs Minimal Mosque Crest)
        val loadedPhoto = loadSafePhotoBitmap(input.photoPath)
        val isWidePhoto = loadedPhoto != null && loadedPhoto.width > loadedPhoto.height * 1.15f
        val contentStartY: Float

        if (loadedPhoto != null && isWidePhoto) {
            val wideRect = RectF(104f, 218f, w - 104f, 626f)
            drawRoundedCenterCropPhoto(canvas, loadedPhoto, wideRect, cornerRadius = 22f)
            loadedPhoto.recycle()
            canvas.drawRoundRect(
                wideRect,
                22f,
                22f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = Color.argb(105, Color.red(accent), Color.green(accent), Color.blue(accent))
                    strokeWidth = 2f
                }
            )
            contentStartY = 696f
        } else if (loadedPhoto != null) {
            val cy = 382f
            val r = 136f
            drawCircularPortrait(canvas, loadedPhoto, cx, cy, r)
            loadedPhoto.recycle()
            canvas.drawCircle(
                cx, cy, r + 4f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = accent
                    strokeWidth = 3.5f
                }
            )
            canvas.drawCircle(
                cx, cy, r + 15f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = hairlineColor
                    strokeWidth = 1.5f
                }
            )
            contentStartY = 598f
        } else {
            // Pure Typographic & Architectural Crest (zero clutter, high-end stationery feel)
            drawRubElHizbEmblem(canvas, cx, 366f, radius = 92f, accent = accent)
            drawMinimalMosqueSilhouette(canvas, cx, 382f, accent = accent, scale = 0.72f)
            contentStartY = 556f
        }

        // 5. Main Editorial Invitation Headline
        val headlineTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = if (isWidePhoto) 46f else 52f
            typeface = fontBold
        }
        val safeName = input.personName.trim()
        val headlineText = if (safeName.isNotBlank() && safeName != "আমি" && safeName != "রিজালুল ফজর সাথী") {
            "প্রিয় $safeName,\nআগামীকাল ফজরে একসাথে চলুন"
        } else {
            "আগামীকাল ফজরের জামাতে\nআপনার অপেক্ষায় থাকব"
        }
        drawCenteredStaticLayout(canvas, headlineText, headlineTp, 840, 120f, contentStartY, maxLines = 2)

        // Centered brass hairline accent
        val ruleY = contentStartY + (if (isWidePhoto) 142f else 156f)
        canvas.drawLine(
            cx - 42f,
            ruleY,
            cx + 42f,
            ruleY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                strokeWidth = 3f
            }
        )

        // 6. Refined Venue & Fajr Time Detail Card
        val safeMosque = input.mosqueName.trim().ifBlank { "মহল্লা জামে মসজিদ" }
        val safeGoal = input.goalDays.coerceIn(7, 365)
        val infoTop = ruleY + 34f
        val infoBottom = infoTop + 144f
        val infoRect = RectF(104f, infoTop, w - 104f, infoBottom)
        canvas.drawRoundRect(
            infoRect,
            18f,
            18f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceTint }
        )
        canvas.drawRoundRect(infoRect, 18f, 18f, framePaint)

        val hasTime = input.fajrTimeText.isNotBlank()
        val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 30f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 21f
            textAlign = Paint.Align.CENTER
            typeface = fontRegular
        }

        if (hasTime) {
            val midX = infoRect.centerX()
            val leftCenter = infoRect.left + infoRect.width() * 0.25f
            val rightCenter = infoRect.left + infoRect.width() * 0.75f
            canvas.drawLine(midX, infoTop + 28f, midX, infoBottom - 28f, framePaint)

            canvas.drawText(
                TextUtils.ellipsize(safeMosque, valPaint, infoRect.width() * 0.44f, TextUtils.TruncateAt.END).toString(),
                leftCenter,
                infoTop + 66f,
                valPaint
            )
            canvas.drawText("মসজিদ / স্থান", leftCenter, infoTop + 106f, lblPaint)

            canvas.drawText(
                TextUtils.ellipsize(input.fajrTimeText.trim(), valPaint, infoRect.width() * 0.44f, TextUtils.TruncateAt.END).toString(),
                rightCenter,
                infoTop + 66f,
                valPaint
            )
            canvas.drawText("ফজরের জামাত", rightCenter, infoTop + 106f, lblPaint)
        } else {
            canvas.drawText(
                TextUtils.ellipsize(safeMosque, valPaint, infoRect.width() - 60f, TextUtils.TruncateAt.END).toString(),
                cx,
                infoTop + 64f,
                valPaint
            )
            canvas.drawText(
                "রিজালুল ফজর · ${BengaliFormat.number(safeGoal)} দিনের ফজর জামাত কর্মসূচি",
                cx,
                infoTop + 108f,
                lblPaint
            )
        }

        // 7. Personal Message & Inviter Signature
        val msgTop = infoBottom + 34f
        val inviteQuote = input.invitationText.trim().ifBlank { INVITE_PRESETS.first() }
        val quoteTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 29f
            typeface = fontRegular
        }
        drawCenteredStaticLayout(canvas, "“$inviteQuote”", quoteTp, 820, 130f, msgTop, maxLines = 2)

        if (input.guardianOrTeam.isNotBlank()) {
            val inviterPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 25f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
            val inviterLine = TextUtils.ellipsize(
                "আহ্বানে: ${input.guardianOrTeam.trim()}",
                inviterPaint,
                780f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(inviterLine, cx, 1206f, inviterPaint)
        }

        // 8. Minimal Colophon Footer
        canvas.drawText(
            "${AppConfig.APP_NAME_BN} · ${AppConfig.APP_NAME} · ${input.dateLabelBn}",
            cx,
            1264f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 21f
                textAlign = Paint.Align.CENTER
                typeface = fontRegular
            }
        )

        return bitmap
    }

    private fun renderDailyHeroCard(context: Context, input: RijalulPhotoCardInput): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fontRegular = loadBengaliFont(context)
        val fontBold = Typeface.create(fontRegular, Typeface.BOLD)

        val bgTop = Color.parseColor(input.theme.bgTopHex)
        val bgBottom = Color.parseColor(input.theme.bgBottomHex)
        val surfaceTint = Color.parseColor(input.theme.surfaceTintHex)
        val accent = Color.parseColor(input.theme.accentHex)
        val textPrimary = Color.parseColor(input.theme.primaryTextHex)
        val textMuted = Color.parseColor(input.theme.mutedTextHex)
        val hairlineColor = Color.argb(58, Color.red(accent), Color.green(accent), Color.blue(accent))

        // 1. Clean vertical editorial gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, CARD_HEIGHT.toFloat(),
                bgTop, bgBottom, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bgPaint)

        // 2. Subtle Architectural Mihrab & Editorial Hairline Frame
        drawMihrabBackdrop(canvas, accent, isCertificate = false)

        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = hairlineColor
            strokeWidth = 2f
        }
        canvas.drawRect(44f, 44f, CARD_WIDTH - 44f, CARD_HEIGHT - 44f, framePaint)
        drawEditorialCornerBrackets(canvas, 44f, 44f, CARD_WIDTH - 44f, CARD_HEIGHT - 44f, accent)

        // 3. Minimal Editorial Eyebrow Pill
        val headerLabel = "رِجَالُ الْفَجْر · রিজালুল ফজর"
        val pillWidth = 520f
        val pillTop = 98f
        val pillRect = RectF(540f - pillWidth / 2f, pillTop, 540f + pillWidth / 2f, pillTop + 54f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(24, Color.red(accent), Color.green(accent), Color.blue(accent))
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(pillRect, 27f, 27f, pillPaint)
        canvas.drawRoundRect(pillRect, 27f, 27f, framePaint)

        val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        canvas.drawText(headerLabel, 540f, pillTop + 36f, pillTextPaint)

        // 4. Centered Circular Portrait Medallion
        val cx = 540f
        val cy = 356f
        val avatarRadius = 152f

        val loadedPhoto = loadSafePhotoBitmap(input.photoPath)
        if (loadedPhoto != null) {
            drawCircularPortrait(canvas, loadedPhoto, cx, cy, avatarRadius)
            loadedPhoto.recycle()
        } else {
            val circleFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = surfaceTint
                style = Paint.Style.FILL
            }
            canvas.drawCircle(cx, cy, avatarRadius, circleFill)

            val initial = input.personName.trim().firstOrNull()?.toString() ?: "ফ"
            val initialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 118f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
            val fm = initialPaint.fontMetrics
            val textY = cy - (fm.ascent + fm.descent) / 2f
            canvas.drawText(initial, cx, textY, initialPaint)
        }

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accent
            strokeWidth = 4.5f
        }
        canvas.drawCircle(cx, cy, avatarRadius + 4f, ringPaint)
        canvas.drawCircle(cx, cy, avatarRadius + 16f, framePaint)

        val safeGoal = input.goalDays.coerceIn(7, 365)
        val safeDays = input.currentDays.coerceAtLeast(0)

        // 5. Person Name, Mosque & Optional Rank
        val safeName = input.personName.trim().ifBlank { "রিজালুল ফজর সাথী" }
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 54f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        val ellipsizedName = TextUtils.ellipsize(safeName, namePaint, 860f, TextUtils.TruncateAt.END).toString()
        canvas.drawText(ellipsizedName, 540f, 588f, namePaint)

        val safeMosque = input.mosqueName.trim().ifBlank { "মহল্লা জামে মসজিদ" }
        val mosquePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = fontRegular
        }
        val ellipsizedMosque = TextUtils.ellipsize(safeMosque, mosquePaint, 860f, TextUtils.TruncateAt.END).toString()
        canvas.drawText(ellipsizedMosque, 540f, 638f, mosquePaint)

        if (input.rankNumber > 0) {
            val cleanTier = input.rankTierBn.replace(Regex("[^\\p{L}\\p{N}\\p{M}\\s·-]"), "").trim()
            val rankText = "র‍্যাঙ্ক #${BengaliFormat.number(input.rankNumber)}" +
                if (cleanTier.isNotBlank()) " · $cleanTier" else ""
            val rankPillW = 440f
            val rankRect = RectF(540f - rankPillW / 2f, 662f, 540f + rankPillW / 2f, 700f)
            canvas.drawRoundRect(
                rankRect,
                19f,
                19f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(26, Color.red(accent), Color.green(accent), Color.blue(accent))
                }
            )
            canvas.drawText(
                rankText,
                540f,
                688f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    textSize = 22f
                    textAlign = Paint.Align.CENTER
                    typeface = fontBold
                }
            )
        }

        // 6. Clean Center Metric Panel
        val centerTop = if (input.rankNumber > 0) 726f else 694f
        val centerBottom = 1018f
        val centerBox = RectF(96f, centerTop, CARD_WIDTH - 96f, centerBottom)
        canvas.drawRoundRect(centerBox, 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceTint })
        canvas.drawRoundRect(centerBox, 24f, 24f, framePaint)

        val bigStatPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 66f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        val daysHeadline = "${BengaliFormat.number(safeDays)} / ${BengaliFormat.number(safeGoal)} দিন ফজর"
        canvas.drawText(daysHeadline, 540f, centerTop + 88f, bigStatPaint)

        val streakSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 27f
            textAlign = Paint.Align.CENTER
            typeface = fontRegular
        }
        val streakLabel = if (safeDays >= safeGoal) {
            "৪০ দিনের ধারাবাহিক লক্ষ্য সম্পন্ন"
        } else {
            "ধারাবাহিক স্ট্রিক: ${BengaliFormat.number(input.streakDays)} দিন"
        }
        canvas.drawText(streakLabel, 540f, centerTop + 138f, streakSubPaint)

        if (input.showLampGrid) {
            drawLampGrid(
                canvas = canvas,
                completedCount = safeDays,
                totalLamps = safeGoal.coerceAtMost(40),
                centerX = CARD_WIDTH / 2f,
                usableWidth = 680f,
                startY = centerTop + 194f,
                dotRadius = if (safeGoal > 20) 10.5f else 13f,
                rowGap = 36f,
                accent = accent,
                muted = textMuted
            )
        }

        // 7. Editorial Call-To-Action Quote
        val quoteTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 33f
            typeface = fontBold
        }
        val quoteText = input.invitationText.trim().ifBlank { CALL_TO_ACTION_PRESETS.first() }
        drawCenteredStaticLayout(canvas, "“$quoteText”", quoteTp, 820, 130f, 1066f, maxLines = 2)

        // 8. Organizer & Discrete Footer
        if (input.guardianOrTeam.isNotBlank()) {
            val teamPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 25f
                textAlign = Paint.Align.CENTER
                typeface = fontRegular
            }
            val teamLine = TextUtils.ellipsize(
                "আয়োজনে: ${input.guardianOrTeam.trim()}",
                teamPaint,
                800f,
                TextUtils.TruncateAt.END
            ).toString()
            canvas.drawText(teamLine, 540f, 1200f, teamPaint)
        }

        canvas.drawText(
            "${AppConfig.APP_NAME_BN} · ${AppConfig.APP_NAME} · ${input.dateLabelBn}",
            540f,
            1260f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 22f
                textAlign = Paint.Align.CENTER
                typeface = fontRegular
            }
        )

        return bitmap
    }

    private fun loadBengaliFont(context: Context): Typeface {
        return try {
            ResourcesCompat.getFont(context, R.font.noto_sans_bengali_regular) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
    }

    private fun drawEditorialCornerBrackets(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        accent: Int
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accent
            strokeWidth = 3f
        }
        val len = 28f
        // Top-left
        canvas.drawLine(left, top, left + len, top, p)
        canvas.drawLine(left, top, left, top + len, p)
        // Top-right
        canvas.drawLine(right, top, right - len, top, p)
        canvas.drawLine(right, top, right, top + len, p)
        // Bottom-left
        canvas.drawLine(left, bottom, left + len, bottom, p)
        canvas.drawLine(left, bottom, left, bottom - len, p)
        // Bottom-right
        canvas.drawLine(right, bottom, right - len, bottom, p)
        canvas.drawLine(right, bottom, right, bottom - len, p)
    }

    private fun drawRubElHizbEmblem(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        accent: Int
    ) {
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(120, Color.red(accent), Color.green(accent), Color.blue(accent))
            strokeWidth = 2.2f
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(14, Color.red(accent), Color.green(accent), Color.blue(accent))
        }
        val half = radius * 0.72f
        val rect = RectF(cx - half, cy - half, cx + half, cy + half)
        canvas.drawRect(rect, fillPaint)
        canvas.drawRect(rect, strokePaint)
        canvas.save()
        canvas.rotate(45f, cx, cy)
        canvas.drawRect(rect, fillPaint)
        canvas.drawRect(rect, strokePaint)
        canvas.restore()
        canvas.drawCircle(cx, cy, radius * 0.56f, strokePaint)
    }

    private fun drawMinimalMosqueSilhouette(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        accent: Int,
        scale: Float = 1f
    ) {
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(46, Color.red(accent), Color.green(accent), Color.blue(accent))
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(135, Color.red(accent), Color.green(accent), Color.blue(accent))
            strokeWidth = 2.4f
        }
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)

        // Central pointed dome
        val dome = Path().apply {
            moveTo(-54f, 18f)
            cubicTo(-54f, -24f, -22f, -44f, 0f, -60f)
            cubicTo(22f, -44f, 54f, -24f, 54f, 18f)
            close()
        }
        canvas.drawPath(dome, fillPaint)
        canvas.drawPath(dome, strokePaint)

        // Two slender minarets
        val leftMinaret = RectF(-82f, -40f, -68f, 38f)
        val rightMinaret = RectF(68f, -40f, 82f, 38f)
        canvas.drawRect(leftMinaret, fillPaint)
        canvas.drawRect(leftMinaret, strokePaint)
        canvas.drawRect(rightMinaret, fillPaint)
        canvas.drawRect(rightMinaret, strokePaint)

        // Base plinth
        val base = RectF(-94f, 18f, 94f, 40f)
        canvas.drawRoundRect(base, 4f, 4f, fillPaint)
        canvas.drawRoundRect(base, 4f, 4f, strokePaint)

        // Spire
        canvas.drawLine(0f, -60f, 0f, -76f, strokePaint)
        canvas.drawCircle(0f, -80f, 4.5f, strokePaint)
        canvas.restore()
    }

    private fun drawRoundedCenterCropPhoto(
        canvas: Canvas,
        bitmap: Bitmap,
        dest: RectF,
        cornerRadius: Float
    ) {
        val scaleX = dest.width() / bitmap.width.toFloat().coerceAtLeast(1f)
        val scaleY = dest.height() / bitmap.height.toFloat().coerceAtLeast(1f)
        val scale = max(scaleX, scaleY)
        val matrix = Matrix().apply {
            postTranslate(-bitmap.width / 2f, -bitmap.height / 2f)
            postScale(scale, scale)
            postTranslate(dest.centerX(), dest.centerY())
        }
        val shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
            setLocalMatrix(matrix)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.shader = shader
            isFilterBitmap = true
        }
        canvas.drawRoundRect(dest, cornerRadius, cornerRadius, paint)
    }

    /**
     * Renders a crisp 200 DPI A4 Portrait (1654x2339, 1:1.414) formal Mosque certificate
     * suitable for direct gallery download and clean A4 print output.
     */
    private fun renderA4CertificateBitmap(context: Context, input: RijalulPhotoCardInput): Bitmap {
        val w = CERT_WIDTH.toFloat()
        val h = CERT_HEIGHT.toFloat()
        val cx = w / 2f
        val bitmap = Bitmap.createBitmap(CERT_WIDTH, CERT_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fontRegular = try {
            ResourcesCompat.getFont(context, R.font.noto_sans_bengali_regular) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        val fontBold = Typeface.create(fontRegular, Typeface.BOLD)

        val bgTop = Color.parseColor(input.theme.bgTopHex)
        val bgBottom = Color.parseColor(input.theme.bgBottomHex)
        val surfaceTint = Color.parseColor(input.theme.surfaceTintHex)
        val accent = Color.parseColor(input.theme.accentHex)
        val goldAccent = if (input.theme == RijalulCardTheme.IVORY_MINIMAL || input.theme == RijalulCardTheme.SAGE_PARCHMENT) {
            Color.parseColor("#A8833D")
        } else {
            accent
        }
        val textPrimary = Color.parseColor(input.theme.primaryTextHex)
        val textMuted = Color.parseColor(input.theme.mutedTextHex)

        // 1. Clean A4 parchment/theme gradient + gentle center luminosity
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, h, bgTop, bgBottom, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        val haloGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx,
                640f,
                760f,
                Color.argb(24, Color.red(goldAccent), Color.green(goldAccent), Color.blue(goldAccent)),
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, 640f, 760f, haloGlow)

        // 2. Soft Architectural Mihrab Watermark
        val mihrabPath = Path().apply {
            val left = 195f
            val right = w - 195f
            val topTip = 245f
            val shoulderY = 660f
            val bottomY = h - 180f
            moveTo(left, bottomY)
            lineTo(left, shoulderY)
            cubicTo(left, shoulderY - 220f, cx - 260f, topTip + 75f, cx, topTip)
            cubicTo(cx + 260f, topTip + 75f, right, shoulderY - 220f, right, shoulderY)
            lineTo(right, bottomY)
            close()
        }
        canvas.drawPath(
            mihrabPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.argb(8, Color.red(accent), Color.green(accent), Color.blue(accent))
            }
        )
        canvas.drawPath(
            mihrabPath,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.argb(22, Color.red(goldAccent), Color.green(goldAccent), Color.blue(goldAccent))
            }
        )

        // 3. Double Ornamental Border & Corner Rosettes
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accent
            strokeWidth = 6f
        }
        canvas.drawRect(72f, 72f, w - 72f, h - 72f, outerBorder)

        val innerGoldBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = goldAccent
            strokeWidth = 2.5f
        }
        canvas.drawRect(94f, 94f, w - 94f, h - 94f, innerGoldBorder)

        val hairlineBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(55, Color.red(goldAccent), Color.green(goldAccent), Color.blue(goldAccent))
            strokeWidth = 1.5f
        }
        canvas.drawRect(110f, 110f, w - 110f, h - 110f, hairlineBorder)
        drawA4CornerOrnaments(canvas, w, h, accent, goldAccent)

        // 4. Official Mosque Letterhead & Title
        val bismillahPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldAccent
            textSize = 34f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        canvas.drawText("بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", cx, 196f, bismillahPaint)

        val safeMosque = input.mosqueName.trim().ifBlank { "মহল্লা জামে মসজিদ" }
        val mosquePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 44f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        canvas.drawText(
            TextUtils.ellipsize(safeMosque, mosquePaint, 1220f, TextUtils.TruncateAt.END).toString(),
            cx,
            262f,
            mosquePaint
        )

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldAccent
            strokeWidth = 2.5f
        }
        canvas.drawLine(450f, 294f, cx - 22f, 294f, dividerPaint)
        canvas.drawLine(cx + 22f, 294f, w - 450f, 294f, dividerPaint)
        val diamond = Path().apply {
            moveTo(cx, 284f)
            lineTo(cx + 10f, 294f)
            lineTo(cx, 304f)
            lineTo(cx - 10f, 294f)
            close()
        }
        canvas.drawPath(diamond, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = goldAccent; style = Paint.Style.FILL })

        val safeGoal = input.goalDays.coerceIn(7, 365)
        val safeDays = input.currentDays.coerceAtLeast(0)
        val certTitle = if (safeDays >= safeGoal) "সম্মাননা ও কৃতিত্ব সনদ" else "কৃতিত্ব ও উৎসাহ সনদ"
        val certTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 64f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        canvas.drawText(certTitle, cx, 374f, certTitlePaint)

        val safeCampaign = input.campaignTitle.trim().ifBlank { "${BengaliFormat.number(safeGoal)} দিন রিজালুল ফজর কর্মসূচি" }
        val campPillRect = RectF(cx - 380f, 404f, cx + 380f, 456f)
        canvas.drawRoundRect(
            campPillRect,
            26f,
            26f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(24, Color.red(goldAccent), Color.green(goldAccent), Color.blue(goldAccent))
            }
        )
        canvas.drawRoundRect(
            campPillRect,
            26f,
            26f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.argb(120, Color.red(goldAccent), Color.green(goldAccent), Color.blue(goldAccent))
            }
        )
        val campPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 25f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        canvas.drawText(
            TextUtils.ellipsize(safeCampaign, campPaint, 710f, TextUtils.TruncateAt.END).toString(),
            cx,
            439f,
            campPaint
        )

        // 5. Crisp Centered Portrait Frame
        val photoCy = 656f
        val photoRadius = 164f
        val loadedPhoto = loadSafePhotoBitmap(input.photoPath)
        if (loadedPhoto != null) {
            drawCircularPortrait(canvas, loadedPhoto, cx, photoCy, photoRadius)
            loadedPhoto.recycle()
        } else {
            canvas.drawCircle(
                cx,
                photoCy,
                photoRadius,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = surfaceTint
                    style = Paint.Style.FILL
                }
            )
            val safeInitial = input.personName.trim().firstOrNull()?.toString() ?: "ফ"
            val initPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 132f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
            val ifm = initPaint.fontMetrics
            canvas.drawText(safeInitial, cx, photoCy - (ifm.ascent + ifm.descent) / 2f, initPaint)
        }
        canvas.drawCircle(
            cx,
            photoCy,
            photoRadius + 4f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = goldAccent
                strokeWidth = 6f
            }
        )
        canvas.drawCircle(
            cx,
            photoCy,
            photoRadius + 16f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = Color.argb(110, Color.red(accent), Color.green(accent), Color.blue(accent))
                strokeWidth = 2.5f
            }
        )

        // Crest badge below portrait
        val crestLabel = if (input.rankNumber > 0) {
            "★ র‍্যাঙ্ক #${BengaliFormat.number(input.rankNumber)} ★"
        } else {
            "★ রিজালুল ফজর ★"
        }
        val crestRect = RectF(cx - 145f, 804f, cx + 145f, 846f)
        canvas.drawRoundRect(
            crestRect,
            21f,
            21f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        )
        canvas.drawRoundRect(
            crestRect,
            21f,
            21f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = goldAccent
            }
        )
        canvas.drawText(
            crestLabel,
            cx,
            833f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 22f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )

        // 6. Recipient Name & Metadata
        canvas.drawText(
            "এই মর্মে সাদর সম্মাননা ও প্রত্যয়ন প্রদান করা হচ্ছে যে,",
            cx,
            906f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 28f
                textAlign = Paint.Align.CENTER
                typeface = fontRegular
            }
        )
        val safeName = input.personName.trim().ifBlank { "রিজালুল ফজর বন্ধু" }
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 70f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        canvas.drawText(
            TextUtils.ellipsize(safeName, namePaint, 1240f, TextUtils.TruncateAt.END).toString(),
            cx,
            986f,
            namePaint
        )
        canvas.drawLine(490f, 1012f, w - 490f, 1012f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(135, Color.red(goldAccent), Color.green(goldAccent), Color.blue(goldAccent))
            strokeWidth = 2.5f
        })

        val metaParts = buildList {
            if (input.guardianOrTeam.isNotBlank()) add("পিতা / অভিভাবক: ${input.guardianOrTeam.trim()}")
            if (input.rankTierBn.isNotBlank()) add("সম্মাননা স্তর: ${input.rankTierBn.trim()}")
        }
        if (metaParts.isNotEmpty()) {
            val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 26f
                textAlign = Paint.Align.CENTER
                typeface = fontRegular
            }
            canvas.drawText(
                TextUtils.ellipsize(metaParts.joinToString("   ·   "), metaPaint, 1220f, TextUtils.TruncateAt.END).toString(),
                cx,
                1052f,
                metaPaint
            )
        }

        // 7. Citation Card + 3-Stat Strip + Progress Bead Grid
        val boxTop = 1094f
        val boxBottom = if (input.showLampGrid) 1600f else 1480f
        val citationBox = RectF(164f, boxTop, w - 164f, boxBottom)
        canvas.drawRoundRect(
            citationBox,
            30f,
            30f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceTint }
        )
        canvas.drawRoundRect(
            citationBox,
            30f,
            30f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                color = Color.argb(120, Color.red(goldAccent), Color.green(goldAccent), Color.blue(goldAccent))
            }
        )

        val certBody = if (safeDays >= safeGoal) {
            "তিনি $safeMosque-এ আয়োজিত ${BengaliFormat.number(safeGoal)} দিনের ‘রিজালুল ফজর’ ফজর জামাত কর্মসূচিতে সময়নিষ্ঠ ও আন্তরিক উপস্থিতির মাধ্যমে পূর্ণ ${BengaliFormat.number(safeDays)} দিন সফলভাবে সম্পন্ন করে অনুকরণীয় দৃষ্টান্ত স্থাপন করেছেন।"
        } else {
            "তিনি $safeMosque-এ ‘রিজালুল ফজর’ ফজরের জামাত কর্মসূচিতে ${BengaliFormat.number(safeDays)}/${BengaliFormat.number(safeGoal)} দিন নিয়মিত অংশগ্রহণ করে প্রশংসনীয় নিষ্ঠা ও ধারাবাহিকতার পরিচয় দিয়েছেন।"
        }
        val bodyTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 31f
            typeface = fontRegular
        }
        drawCenteredStaticLayout(canvas, certBody, bodyTp, 1180, 237f, boxTop + 44f, maxLines = 3)

        val statsTop = boxTop + 210f
        canvas.drawLine(
            240f,
            statsTop,
            w - 240f,
            statsTop,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(55, Color.red(goldAccent), Color.green(goldAccent), Color.blue(goldAccent))
                strokeWidth = 2f
            }
        )

        val colXs = listOf(410f, cx, 1244f)
        val colVals = listOf(
            "${BengaliFormat.number(safeDays)}/${BengaliFormat.number(safeGoal)} দিন",
            "${BengaliFormat.number(input.streakDays)} দিন",
            if (safeDays >= safeGoal) "লক্ষ্য সম্পন্ন" else "${BengaliFormat.number((safeDays * 100 / safeGoal).coerceIn(0, 100))}%"
        )
        val colLabels = listOf("অর্জিত ফজর উপস্থিতি", "টানা ধারাবাহিকতা", "অগ্রগতি অবস্থা")
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 35f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 22f
            textAlign = Paint.Align.CENTER
            typeface = fontRegular
        }
        for (i in 0..2) {
            canvas.drawText(colVals[i], colXs[i], statsTop + 62f, valPaint)
            canvas.drawText(colLabels[i], colXs[i], statsTop + 98f, lblPaint)
            if (i < 2) {
                val sepX = (colXs[i] + colXs[i + 1]) / 2f
                canvas.drawLine(
                    sepX,
                    statsTop + 26f,
                    sepX,
                    statsTop + 104f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(55, Color.red(goldAccent), Color.green(goldAccent), Color.blue(goldAccent))
                        strokeWidth = 2f
                    }
                )
            }
        }

        if (input.showLampGrid) {
            drawLampGrid(
                canvas = canvas,
                completedCount = safeDays,
                totalLamps = safeGoal.coerceAtMost(40),
                centerX = cx,
                usableWidth = 1040f,
                startY = statsTop + 168f,
                dotRadius = if (safeGoal > 20) 13f else 16f,
                rowGap = 44f,
                accent = accent,
                muted = textMuted
            )
        }

        // 8. Prayer / Dua Blessing Line
        val duaY = boxBottom + 78f
        val duaTp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 29f
            typeface = fontBold
        }
        drawCenteredStaticLayout(
            canvas = canvas,
            text = "মহান আল্লাহ তাআলা তাঁর নামাজ, ইলম ও নেক আমল কবুল করুন এবং দ্বীনের পথে অবিচল রাখুন — আমীন।",
            paint = duaTp,
            widthPx = 1180,
            leftX = 237f,
            topY = duaY,
            maxLines = 2
        )

        // 9. Official Sunburst Honor Seal & Dual Signature Footer
        val imamSafe = input.imamName.trim().ifBlank { "ইমাম ও খতিব সাহেব" }
        val authoritySafe = input.issuerAuthority.trim().ifBlank { safeMosque }
        val sigLineY = 2016f
        val sigLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(140, Color.red(accent), Color.green(accent), Color.blue(accent))
            strokeWidth = 2.5f
        }
        val sigNamePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 31f
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }
        val sigRolePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 23f
            textAlign = Paint.Align.CENTER
            typeface = fontRegular
        }

        val leftSigX = 390f
        canvas.drawLine(200f, sigLineY, 580f, sigLineY, sigLinePaint)
        canvas.drawText(
            TextUtils.ellipsize(imamSafe, sigNamePaint, 380f, TextUtils.TruncateAt.END).toString(),
            leftSigX,
            sigLineY - 22f,
            sigNamePaint
        )
        canvas.drawText("ইমাম ও খতিব", leftSigX, sigLineY + 38f, sigRolePaint)

        drawSunburstHonorSeal(canvas, cx, 1966f, accent, goldAccent, fontBold)

        val rightSigX = 1264f
        canvas.drawLine(1074f, sigLineY, 1454f, sigLineY, sigLinePaint)
        canvas.drawText(
            TextUtils.ellipsize(authoritySafe, sigNamePaint, 380f, TextUtils.TruncateAt.END).toString(),
            rightSigX,
            sigLineY - 22f,
            sigNamePaint
        )
        canvas.drawText("প্রদানকারী কর্তৃপক্ষ", rightSigX, sigLineY + 38f, sigRolePaint)

        // 10. Minimalist Issue Date Strip (No print instruction clutter)
        canvas.drawText(
            "ইস্যু তারিখ: ${input.dateLabelBn}   ·   ${AppConfig.APP_NAME_BN} (${AppConfig.APP_NAME})",
            cx,
            2184f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 23f
                textAlign = Paint.Align.CENTER
                typeface = fontRegular
            }
        )

        return bitmap
    }

    private fun drawA4CornerOrnaments(
        canvas: Canvas,
        w: Float,
        h: Float,
        accent: Int,
        goldAccent: Int
    ) {
        val corners = listOf(
            Pair(110f, 110f),
            Pair(w - 110f, 110f),
            Pair(110f, h - 110f),
            Pair(w - 110f, h - 110f)
        )
        val strokeGold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = goldAccent
            strokeWidth = 3f
        }
        val fillAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = accent
        }
        corners.forEachIndexed { idx, (x, y) ->
            val dx = if (idx % 2 == 0) 1f else -1f
            val dy = if (idx < 2) 1f else -1f
            val arcRect = RectF(
                if (dx > 0) x - 34f else x - 34f,
                if (dy > 0) y - 34f else y - 34f,
                x + 34f,
                y + 34f
            )
            val startAngle = when (idx) {
                0 -> 0f
                1 -> 90f
                2 -> 270f
                else -> 180f
            }
            canvas.drawArc(arcRect, startAngle, 90f, false, strokeGold)
            canvas.drawLine(x, y, x + dx * 68f, y, strokeGold)
            canvas.drawLine(x, y, x, y + dy * 68f, strokeGold)
            canvas.drawCircle(x + dx * 18f, y + dy * 18f, 6f, fillAccent)
        }
    }

    private fun drawSunburstHonorSeal(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        accent: Int,
        goldAccent: Int,
        fontBold: Typeface
    ) {
        val outerGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(26, Color.red(goldAccent), Color.green(goldAccent), Color.blue(goldAccent))
            style = Paint.Style.FILL
        }
        val sealStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldAccent
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldAccent
            strokeWidth = 2.5f
        }
        canvas.drawCircle(cx, cy, 88f, outerGlow)
        for (i in 0 until 24) {
            val angle = i * (2.0 * PI / 24.0)
            val rIn = 74f
            val rOut = if (i % 2 == 0) 90f else 82f
            canvas.drawLine(
                cx + (rIn * cos(angle)).toFloat(),
                cy + (rIn * sin(angle)).toFloat(),
                cx + (rOut * cos(angle)).toFloat(),
                cy + (rOut * sin(angle)).toFloat(),
                rayPaint
            )
        }
        canvas.drawCircle(cx, cy, 74f, sealStroke)
        canvas.drawCircle(cx, cy, 58f, sealStroke)
        canvas.drawText(
            "★",
            cx,
            cy - 6f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 38f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )
        canvas.drawText(
            "সত্যায়িত সনদ",
            cx,
            cy + 28f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 18f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )
    }

    private fun drawMihrabBackdrop(canvas: Canvas, accent: Int, isCertificate: Boolean) {
        val archPath = Path().apply {
            val left = 112f
            val right = CARD_WIDTH - 112f
            val topTip = if (isCertificate) 168f else 182f
            val shoulderY = if (isCertificate) 390f else 420f
            val bottomY = if (isCertificate) 1218f else 1200f
            moveTo(left, bottomY)
            lineTo(left, shoulderY)
            cubicTo(left, shoulderY - 120f, 360f, topTip + 48f, 540f, topTip)
            cubicTo(720f, topTip + 48f, right, shoulderY - 120f, right, shoulderY)
            lineTo(right, bottomY)
            close()
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(12, Color.red(accent), Color.green(accent), Color.blue(accent))
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(28, Color.red(accent), Color.green(accent), Color.blue(accent))
            strokeWidth = 2f
        }
        canvas.drawPath(archPath, fillPaint)
        canvas.drawPath(archPath, strokePaint)
    }

    private fun drawLampGrid(
        canvas: Canvas,
        completedCount: Int,
        totalLamps: Int,
        centerX: Float = CARD_WIDTH / 2f,
        usableWidth: Float = 680f,
        startY: Float,
        dotRadius: Float = 12f,
        rowGap: Float = 36f,
        accent: Int,
        muted: Int
    ) {
        val safeTotal = totalLamps.coerceIn(7, 40)
        val cols = if (safeTotal <= 20) safeTotal else (safeTotal + 1) / 2
        val effectiveDotRadius = if (cols > 15) dotRadius.coerceAtMost(14f) else dotRadius
        val stepX = if (cols > 1) usableWidth / (cols - 1) else 0f
        val leftX = centerX - usableWidth / 2f

        val litPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            style = Paint.Style.FILL
        }
        val unlitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, Color.red(muted), Color.green(muted), Color.blue(muted))
            style = Paint.Style.FILL
        }

        for (i in 0 until safeTotal) {
            val row = i / cols
            val col = i % cols
            val cx = leftX + col * stepX
            val cy = startY + row * rowGap
            val isLit = i < completedCount
            canvas.drawCircle(cx, cy, effectiveDotRadius, if (isLit) litPaint else unlitPaint)
        }
    }

    private fun drawCenteredStaticLayout(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        widthPx: Int,
        leftX: Float,
        topY: Float,
        maxLines: Int
    ) {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(6f, 1.0f)
            .setMaxLines(maxLines)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()
        canvas.save()
        canvas.translate(leftX, topY)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun loadSafePhotoBitmap(photoPath: String): Bitmap? {
        if (photoPath.isBlank()) return null
        val file = File(photoPath)
        if (!file.exists() || !file.isFile) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sampleSize = 1
            val maxEdge = 1080
            if (bounds.outWidth > maxEdge || bounds.outHeight > maxEdge) {
                var halfW = bounds.outWidth / 2
                var halfH = bounds.outHeight / 2
                while ((halfW / sampleSize) >= maxEdge || (halfH / sampleSize) >= maxEdge) {
                    sampleSize *= 2
                }
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }

    private fun drawCircularPortrait(
        canvas: Canvas,
        bitmap: Bitmap,
        cx: Float,
        cy: Float,
        radius: Float
    ) {
        val side = minOf(bitmap.width, bitmap.height).toFloat().coerceAtLeast(1f)
        val scale = (radius * 2f) / side
        val matrix = Matrix().apply {
            postTranslate(-bitmap.width / 2f, -bitmap.height / 2f)
            postScale(scale, scale)
            postTranslate(cx, cy)
        }
        val shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
            setLocalMatrix(matrix)
        }
        val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.shader = shader
        }
        canvas.drawCircle(cx, cy, radius, photoPaint)
    }

    /**
     * Minimalist 40-Day Digital Attendance & QR ID Card (1080x1350):
     * Crisp identity header, deterministic QR check-in block, clean 8x5 40-day stamp grid, zero text clutter.
     */
    private fun renderAttendance40Card(context: Context, input: RijalulPhotoCardInput): Bitmap {
        val w = CARD_WIDTH.toFloat()
        val h = CARD_HEIGHT.toFloat()
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fontRegular = loadBengaliFont(context)
        val fontBold = Typeface.create(fontRegular, Typeface.BOLD)
        val bgTop = Color.parseColor(input.theme.bgTopHex)
        val bgBottom = Color.parseColor(input.theme.bgBottomHex)
        val surfaceTint = Color.parseColor(input.theme.surfaceTintHex)
        val accent = Color.parseColor(input.theme.accentHex)
        val textPrimary = Color.parseColor(input.theme.primaryTextHex)
        val textMuted = Color.parseColor(input.theme.mutedTextHex)
        val hairline = Color.argb(60, Color.red(accent), Color.green(accent), Color.blue(accent))

        canvas.drawRect(
            0f, 0f, w, h,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, h, bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
        )
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = hairline
            strokeWidth = 2f
        }
        canvas.drawRect(44f, 44f, w - 44f, h - 44f, borderPaint)
        drawEditorialCornerBrackets(canvas, 44f, 44f, w - 44f, h - 44f, accent)

        // Header eyebrow + optional serial pill
        canvas.drawText(
            "রিজালুল ফজর · ৪০-দিন হাজিরা কার্ড",
            78f,
            116f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 24f
                typeface = fontBold
            }
        )
        if (input.serialNumber > 0) {
            val serialPill = RectF(w - 220f, 84f, w - 78f, 132f)
            canvas.drawRoundRect(
                serialPill, 24f, 24f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(28, Color.red(accent), Color.green(accent), Color.blue(accent))
                }
            )
            canvas.drawRoundRect(serialPill, 24f, 24f, borderPaint)
            canvas.drawText(
                "ক্রমিক #${BengaliFormat.number(input.serialNumber)}",
                serialPill.centerX(),
                serialPill.centerY() + 8f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    textSize = 21f
                    textAlign = Paint.Align.CENTER
                    typeface = fontBold
                }
            )
        }

        // Identity + QR Row
        val identityRect = RectF(78f, 156f, w - 78f, 368f)
        canvas.drawRoundRect(
            identityRect, 24f, 24f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceTint }
        )
        canvas.drawRoundRect(identityRect, 24f, 24f, borderPaint)

        val avatarCx = identityRect.left + 84f
        val avatarCy = identityRect.centerY()
        val loadedPhoto = loadSafePhotoBitmap(input.photoPath)
        if (loadedPhoto != null) {
            drawCircularPortrait(canvas, loadedPhoto, avatarCx, avatarCy, 56f)
            loadedPhoto.recycle()
        } else {
            canvas.drawCircle(
                avatarCx, avatarCy, 56f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(28, Color.red(accent), Color.green(accent), Color.blue(accent))
                }
            )
            val initial = input.personName.trim().take(1).ifBlank { "র" }
            canvas.drawText(
                initial, avatarCx, avatarCy + 16f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    textSize = 44f
                    textAlign = Paint.Align.CENTER
                    typeface = fontBold
                }
            )
        }
        canvas.drawCircle(
            avatarCx, avatarCy, 58f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = accent
                strokeWidth = 3f
            }
        )

        val textLeft = identityRect.left + 166f
        val maxNameW = identityRect.right - textLeft - 196f
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 40f
            typeface = fontBold
        }
        val safeName = TextUtils.ellipsize(
            input.personName.trim().ifBlank { "রিজালুল ফজর সাথী" },
            namePaint,
            maxNameW,
            TextUtils.TruncateAt.END
        ).toString()
        canvas.drawText(safeName, textLeft, identityRect.top + 86f, namePaint)

        val mosquePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 25f
            typeface = fontRegular
        }
        val safeMosque = TextUtils.ellipsize(
            input.mosqueName.trim().ifBlank { "মহল্লা জামে মসজিদ" },
            mosquePaint,
            maxNameW,
            TextUtils.TruncateAt.END
        ).toString()
        canvas.drawText(safeMosque, textLeft, identityRect.top + 132f, mosquePaint)

        val safeCode = input.mosqueCode.trim().ifBlank { "RF-40" }
        canvas.drawText(
            "আইডি: $safeCode · ${input.dateLabelBn.ifBlank { BengaliFormat.todayDateKey() }}",
            textLeft,
            identityRect.top + 172f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 21f
                typeface = fontBold
            }
        )

        // Crisp QR Matrix on right side of identity card
        val qrSize = 152f
        val qrRect = RectF(
            identityRect.right - qrSize - 26f,
            identityRect.centerY() - qrSize / 2f,
            identityRect.right - 26f,
            identityRect.centerY() + qrSize / 2f
        )
        drawDeterministicQrMatrix(
            canvas = canvas,
            seed = "DEENLIPI-ATT-${input.mosqueName}-${input.personName}-${input.serialNumber}",
            rect = qrRect,
            fgColor = Color.parseColor("#0B332A"),
            bgColor = Color.WHITE
        )

        // Progress Bar + Minimalist Milestone Label
        val goal = input.goalDays.coerceIn(7, 40)
        val completed = input.currentDays.coerceIn(0, goal)
        val pct = ((completed.toFloat() / goal.toFloat()) * 100f).toInt().coerceIn(0, 100)
        val tierLabel = when {
            completed >= 40 -> "রিজালুল ফজর হিরো"
            completed >= 30 -> "নিয়মিত সাথী"
            completed >= 15 -> "দৃঢ়পদ"
            completed >= 7 -> "ভোরের আলো"
            else -> "অগ্রযাত্রী"
        }
        canvas.drawText(
            tierLabel,
            78f,
            436f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 28f
                typeface = fontBold
            }
        )
        canvas.drawText(
            "${BengaliFormat.number(completed)} / ${BengaliFormat.number(goal)} দিন (${BengaliFormat.number(pct)}%)",
            w - 78f,
            436f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 28f
                textAlign = Paint.Align.RIGHT
                typeface = fontBold
            }
        )

        val barRect = RectF(78f, 456f, w - 78f, 474f)
        canvas.drawRoundRect(
            barRect, 9f, 9f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(44, Color.red(textMuted), Color.green(textMuted), Color.blue(textMuted)) }
        )
        if (completed > 0) {
            val fillRight = barRect.left + (barRect.width() * (completed.toFloat() / goal.toFloat())).coerceAtLeast(18f)
            canvas.drawRoundRect(
                RectF(barRect.left, barRect.top, fillRight, barRect.bottom),
                9f, 9f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
            )
        }

        // Spacious 8x5 40-Day Digital Stamp Grid
        val cols = 8
        val totalCells = goal.coerceAtLeast(40)
        val rows = (totalCells + cols - 1) / cols
        val gridLeft = 78f
        val gridTop = 516f
        val gridGap = 16f
        val cellW = (w - 156f - gridGap * (cols - 1)) / cols
        val cellH = 114f
        val isLightTheme = Color.luminance(bgTop) > 0.5f
        val stampTextOn = if (isLightTheme) Color.WHITE else bgTop

        val stampOnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        val stampOffPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceTint }
        val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = fontBold
        }

        for (i in 0 until totalCells) {
            val r = i / cols
            val c = i % cols
            val left = gridLeft + c * (cellW + gridGap)
            val top = gridTop + r * (cellH + gridGap)
            val cellRect = RectF(left, top, left + cellW, top + cellH)
            val stamped = i < completed
            canvas.drawRoundRect(cellRect, 18f, 18f, if (stamped) stampOnPaint else stampOffPaint)
            if (!stamped) {
                canvas.drawRoundRect(cellRect, 18f, 18f, borderPaint)
            }
            cellTextPaint.color = if (stamped) stampTextOn else textMuted
            cellTextPaint.textSize = if (stamped) 38f else 28f
            canvas.drawText(
                if (stamped) "✓" else BengaliFormat.number(i + 1),
                cellRect.centerX(),
                cellRect.centerY() + 12f,
                cellTextPaint
            )
        }

        // Minimalist Footer
        val footerY = h - 94f
        canvas.drawLine(78f, footerY - 38f, w - 78f, footerY - 38f, borderPaint)
        canvas.drawText(
            "দ্বীনলিপি · রিজালুল ফজর",
            78f,
            footerY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 24f
                typeface = fontBold
            }
        )
        canvas.drawText(
            if (input.fajrTimeText.isNotBlank()) "ফজর জামাত: ${input.fajrTimeText}" else "নিয়মিত ফজরের সাথী",
            w - 78f,
            footerY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 22f
                textAlign = Paint.Align.RIGHT
                typeface = fontRegular
            }
        )
        return bitmap
    }

    /**
     * Minimalist Luxury Facebook Profile Frame Card (1080x1350):
     * Calm centered circular gold frame, zero clutter, concise 2-line identity below.
     */
    private fun renderFbProfileFrameCard(context: Context, input: RijalulPhotoCardInput): Bitmap {
        val w = CARD_WIDTH.toFloat()
        val h = CARD_HEIGHT.toFloat()
        val cx = w / 2f
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fontRegular = loadBengaliFont(context)
        val fontBold = Typeface.create(fontRegular, Typeface.BOLD)
        val bgTop = Color.parseColor(input.theme.bgTopHex)
        val bgBottom = Color.parseColor(input.theme.bgBottomHex)
        val surfaceTint = Color.parseColor(input.theme.surfaceTintHex)
        val accent = Color.parseColor(input.theme.accentHex)
        val textPrimary = Color.parseColor(input.theme.primaryTextHex)
        val textMuted = Color.parseColor(input.theme.mutedTextHex)
        val hairline = Color.argb(56, Color.red(accent), Color.green(accent), Color.blue(accent))

        canvas.drawRect(
            0f, 0f, w, h,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, h, bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
        )
        drawMihrabBackdrop(canvas, accent, isCertificate = false)
        canvas.drawRect(
            44f, 44f, w - 44f, h - 44f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = hairline
                strokeWidth = 2f
            }
        )
        drawEditorialCornerBrackets(canvas, 44f, 44f, w - 44f, h - 44f, accent)

        // Minimal top tag
        canvas.drawText(
            "রিজালুল ফজর বাংলাদেশ",
            cx,
            136f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 28f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
                letterSpacing = 0.08f
            }
        )

        // Centered Circular Profile Portrait + Double Luxury Ring
        val ringCy = 520f
        val photoRadius = 278f
        canvas.drawCircle(
            cx, ringCy, photoRadius + 24f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = Color.argb(90, Color.red(accent), Color.green(accent), Color.blue(accent))
                strokeWidth = 4f
            }
        )
        canvas.drawCircle(
            cx, ringCy, photoRadius + 10f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = accent
                strokeWidth = 10f
            }
        )

        val loadedPhoto = loadSafePhotoBitmap(input.photoPath)
        if (loadedPhoto != null) {
            drawCircularPortrait(canvas, loadedPhoto, cx, ringCy, photoRadius)
            loadedPhoto.recycle()
        } else {
            canvas.drawCircle(
                cx, ringCy, photoRadius,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceTint }
            )
            drawMinimalMosqueSilhouette(canvas, cx, ringCy - 12f, accent, scale = 1.45f)
            canvas.drawText(
                "আপনার ছবি যুক্ত করুন",
                cx,
                ringCy + 112f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    textSize = 26f
                    textAlign = Paint.Align.CENTER
                    typeface = fontRegular
                }
            )
        }

        // Crisp Signature Emblem Pill on bottom edge of ring
        val pillRect = RectF(cx - 260f, ringCy + photoRadius - 32f, cx + 260f, ringCy + photoRadius + 46f)
        val isLight = Color.luminance(bgTop) > 0.5f
        canvas.drawRoundRect(
            pillRect, 40f, 40f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        )
        canvas.drawText(
            "ফজরের জামাতে আমি আছি",
            cx,
            pillRect.centerY() + 12f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isLight) Color.WHITE else bgTop
                textSize = 32f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )

        // Clean 2-line Identity below ring
        val safeName = input.personName.trim().ifBlank { "রিজালুল ফজর সাথী" }
        val safeMosque = input.mosqueName.trim().ifBlank { "মহল্লা জামে মসজিদ" }
        canvas.drawText(
            safeName,
            cx,
            960f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 48f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )
        canvas.drawText(
            safeMosque,
            cx,
            1022f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 30f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )
        if (input.currentDays > 0) {
            canvas.drawText(
                "চলমান ফজর: ${BengaliFormat.number(input.currentDays)} / ${BengaliFormat.number(input.goalDays)} দিন",
                cx,
                1084f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    textSize = 26f
                    textAlign = Paint.Align.CENTER
                    typeface = fontRegular
                }
            )
        }

        // Minimal Footer
        canvas.drawText(
            "দ্বীনলিপি অ্যাপ",
            cx,
            h - 92f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 23f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )
        return bitmap
    }

    /**
     * Minimalist Print-Ready Mosque Gate Wall Poster (1080x1350):
     * Clean Arabic title, Mosque Name, Jamaat time pill, large scannable QR block, concise Hadith.
     */
    private fun renderMosqueWallPosterCard(context: Context, input: RijalulPhotoCardInput): Bitmap {
        val w = CARD_WIDTH.toFloat()
        val h = CARD_HEIGHT.toFloat()
        val cx = w / 2f
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fontRegular = loadBengaliFont(context)
        val fontBold = Typeface.create(fontRegular, Typeface.BOLD)
        val bgTop = Color.parseColor(input.theme.bgTopHex)
        val bgBottom = Color.parseColor(input.theme.bgBottomHex)
        val surfaceTint = Color.parseColor(input.theme.surfaceTintHex)
        val accent = Color.parseColor(input.theme.accentHex)
        val textPrimary = Color.parseColor(input.theme.primaryTextHex)
        val textMuted = Color.parseColor(input.theme.mutedTextHex)
        val hairline = Color.argb(65, Color.red(accent), Color.green(accent), Color.blue(accent))

        canvas.drawRect(
            0f, 0f, w, h,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, 0f, h, bgTop, bgBottom, Shader.TileMode.CLAMP)
            }
        )
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = hairline
            strokeWidth = 2.4f
        }
        canvas.drawRect(44f, 44f, w - 44f, h - 44f, borderPaint)
        canvas.drawRect(60f, 60f, w - 60f, h - 60f, borderPaint)
        drawEditorialCornerBrackets(canvas, 44f, 44f, w - 44f, h - 44f, accent)

        // Header
        canvas.drawText(
            "رِجَالُ الْفَجْرِ",
            cx,
            154f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 46f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.SERIF
            }
        )
        canvas.drawText(
            "৪০ দিন ফজরের জামাত",
            cx,
            234f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 54f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )

        val safeMosque = input.mosqueName.trim().ifBlank { "মহল্লা জামে মসজিদ" }
        val mosquePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 34f
            textAlign = Paint.Align.LEFT
            typeface = fontBold
        }
        drawCenteredStaticLayout(canvas, safeMosque, mosquePaint, (w - 180f).toInt(), 90f, 266f, 2)

        // Jamaat Time Pill
        val timeLabel = if (input.fajrTimeText.isNotBlank()) {
            "ফজর জামাত · ${input.fajrTimeText}"
        } else {
            "প্রতিদিন ফজরের জামাত"
        }
        val pillW = 460f
        val timePill = RectF(cx - pillW / 2f, 362f, cx + pillW / 2f, 434f)
        canvas.drawRoundRect(
            timePill, 36f, 36f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(28, Color.red(accent), Color.green(accent), Color.blue(accent))
            }
        )
        canvas.drawRoundRect(timePill, 36f, 36f, borderPaint)
        canvas.drawText(
            timeLabel,
            cx,
            timePill.centerY() + 11f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textPrimary
                textSize = 30f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )

        // High-Contrast Scannable QR Centerpiece
        val qrOuter = RectF(cx - 172f, 486f, cx + 172f, 830f)
        canvas.drawRoundRect(
            qrOuter, 28f, 28f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        )
        val safeCode = input.mosqueCode.trim().ifBlank { "RF40" }
        drawDeterministicQrMatrix(
            canvas = canvas,
            seed = QrCodeUtility.buildMosqueQrPayload(safeCode),
            rect = RectF(qrOuter.left + 22f, qrOuter.top + 22f, qrOuter.right - 22f, qrOuter.bottom - 22f),
            fgColor = Color.parseColor("#082E26"),
            bgColor = Color.WHITE
        )

        canvas.drawText(
            "মসজিদে এসে স্ক্যান করুন · কোড: $safeCode",
            cx,
            888f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 27f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )

        // Concise Hadith Box (Minimal 2 lines)
        val quoteRect = RectF(92f, 938f, w - 92f, 1142f)
        canvas.drawRoundRect(
            quoteRect, 22f, 22f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceTint }
        )
        canvas.drawRoundRect(quoteRect, 22f, 22f, borderPaint)

        val quoteText = input.invitationText.trim().takeIf {
            it.isNotBlank() && it != CALL_TO_ACTION_PRESETS.first()
        } ?: "“টানা ৪০ দিন তাকবীরে উলার সাথে জামাতে নামাজ আদায়ে জাহান্নাম ও নিফাক থেকে মুক্তি।” — জামে তিরমিযী"
        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 27f
            typeface = fontRegular
        }
        drawCenteredStaticLayout(canvas, quoteText, quotePaint, (quoteRect.width() - 64f).toInt(), quoteRect.left + 32f, quoteRect.top + 48f, 3)

        // Minimal Footer
        canvas.drawText(
            "দ্বীনলিপি · মসজিদ কমিউনিটি",
            cx,
            h - 94f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 24f
                textAlign = Paint.Align.CENTER
                typeface = fontBold
            }
        )
        return bitmap
    }

    /**
     * Draws a real ISO-18004 scannable QR code natively on Canvas via ZXing (100% offline),
     * falling back cleanly to a deterministic 15x15 matrix if encoding ever fails.
     */
    fun drawDeterministicQrMatrix(
        canvas: Canvas,
        seed: String,
        rect: RectF,
        fgColor: Int,
        bgColor: Int
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor }
        canvas.drawRoundRect(rect, 14f, 14f, bgPaint)
        val qrBmp = QrCodeUtility.generateQrBitmap(
            content = seed,
            sizePx = rect.width().toInt().coerceIn(128, 512),
            fgColor = fgColor,
            bgColor = bgColor
        )
        if (qrBmp != null) {
            val pad = rect.width() * 0.05f
            val dst = RectF(rect.left + pad, rect.top + pad, rect.right - pad, rect.bottom - pad)
            canvas.drawBitmap(qrBmp, null, dst, Paint(Paint.FILTER_BITMAP_FLAG))
            qrBmp.recycle()
            return
        }
        val cells = 15
        val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fgColor }

        val pad = rect.width() * 0.08f
        val step = (rect.width() - pad * 2f) / cells
        var hash = -2128831035
        for (ch in seed) {
            hash = hash xor ch.code
            hash *= 16777619
        }

        fun isFinder(r: Int, c: Int): Boolean =
            (r < 5 && c < 5) || (r < 5 && c >= cells - 5) || (r >= cells - 5 && c < 5)

        fun finderFill(r: Int, c: Int): Boolean {
            val lr = if (r < 5) r else r - (cells - 5)
            val lc = if (c < 5) c else c - (cells - 5)
            return lr == 0 || lr == 4 || lc == 0 || lc == 4 || (lr == 2 && lc == 2)
        }

        for (r in 0 until cells) {
            for (c in 0 until cells) {
                val on = if (isFinder(r, c)) {
                    finderFill(r, c)
                } else {
                    val v = (hash xor ((r * 31 + c * 17) * -1640531527)) * 1597334677
                    (v and 3) == 0 || (v and 5) == 5
                }
                if (on) {
                    val x = rect.left + pad + c * step
                    val y = rect.top + pad + r * step
                    canvas.drawRoundRect(
                        RectF(x, y, x + step * 0.92f, y + step * 0.92f),
                        step * 0.18f,
                        step * 0.18f,
                        fgPaint
                    )
                }
            }
        }
    }

    fun sharePhotoCard(
        context: Context,
        bitmap: Bitmap,
        personName: String,
        mode: RijalulCardMode,
        customCaption: String? = null
    ): Result<Unit> {
        val caption = customCaption?.takeIf { it.isNotBlank() } ?: when (mode) {
            RijalulCardMode.DAILY_HERO -> "রিজালুল ফজর · $personName আজকের ফজরের জামাতে অংশ নিয়েছেন।"
            RijalulCardMode.GROUP_FAJR -> "আলহামদুলিল্লাহ — আজকের ফজরের জামাতে আমাদের দলগত অংশগ্রহণ। #রিজালুল_ফজর #দ্বীনলিপি"
            RijalulCardMode.DAWAH_INVITE -> "ফজরের জামাতে সাদর আমন্ত্রণ — আগামীকাল ফজরে মসজিদে দেখা হবে ইনশাআল্লাহ।"
            RijalulCardMode.ATTENDANCE_40_CARD -> "রিজালুল ফজর ৪০-দিন ডিজিটাল হাজিরা কার্ড — $personName। #রিজালুল_ফজর #দ্বীনলিপি"
            RijalulCardMode.FB_PROFILE_FRAME -> "ফজরের জামাতে আমি আছি — $personName। #রিজালুল_ফজর #দ্বীনলিপি"
            RijalulCardMode.MOSQUE_WALL_POSTER -> "৪০ দিন ফজরের জামাত চ্যালেঞ্জ — মসজিদ দেয়াল পোস্টার। #রিজালুল_ফজর #দ্বীনলিপি"
            RijalulCardMode.CERTIFICATE_40 -> "আলহামদুলিল্লাহ! রিজালুল ফজর ৪০ দিনের ফজর চ্যালেঞ্জে সম্মাননা সনদ অর্জন করেছেন $personName।"
        }
        return ShareCardRenderer.shareBitmapCard(context, bitmap, caption)
    }
}
