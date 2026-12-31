package com.iqra.deenlipi.services

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.iqra.deenlipi.R
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.config.BengaliFormat
import java.io.File
import java.io.FileOutputStream

sealed class GallerySaveOutcome {
    data class Saved(val message: String, val fileName: String) : GallerySaveOutcome()
    data class NeedsPermission(val reasonBn: String) : GallerySaveOutcome()
    data class Failure(val errorBn: String) : GallerySaveOutcome()
}

enum class ShareCardType(val id: String, val titleBn: String) {
    STREAK("STREAK", "ধারাবাহিকতা"),
    JOURNEY_30("JOURNEY_30", "৩০ দিনের যাত্রা"),
    CHALLENGE("CHALLENGE", "চ্যালেঞ্জ"),
    WEEKLY("WEEKLY", "সাপ্তাহিক সারসংক্ষেপ")
}

data class ShareCardInput(
    val type: ShareCardType,
    val userName: String,
    val includeName: Boolean,
    val currentStreak: Int,
    val bestStreak: Int,
    val completedDays30: Int,
    val dots30: List<Boolean>,
    val challengeTitle: String,
    val challengeCompletedDays: Int,
    val challengeTotalDays: Int,
    val weeklyHabitsCompleted: Int,
    val weeklyTasksCompleted: Int,
    val dateLabelBn: String
)

/**
 * Generates 1080x1080 PNG share cards inspired by Unseen Bangladesh visual storytelling cards.
 * Privacy-safe: never includes deed weights, religious status claims, or private review notes.
 */
object ShareCardRenderer {

    fun renderCardBitmap(context: Context, input: ShareCardInput): Bitmap {
        val size = 1080
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val customTypeface = try {
            ResourcesCompat.getFont(context, R.font.noto_sans_bengali_regular) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }

        // 1. Deep Emerald Gradient Background (#123B30 -> #1D5744 -> #0E2E25)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, size.toFloat(), size.toFloat(),
                intArrayOf(
                    Color.parseColor("#123B30"),
                    Color.parseColor("#1D5944"),
                    Color.parseColor("#0D2B22")
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

        // 2. Subtle Islamic Geometric Border & Corner Crescent Accents (#D7BE82)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#55D7BE82")
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(48f, 48f, 1032f, 1032f), 42f, 42f, borderPaint)

        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#28D7BE82")
            strokeWidth = 2f
        }
        canvas.drawRoundRect(RectF(64f, 64f, 1016f, 1016f), 32f, 32f, innerBorderPaint)

        // Subtle golden crescent at top-right
        val crescentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#33D7BE82")
        }
        canvas.drawCircle(920f, 150f, 52f, crescentPaint)
        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#164637")
        }
        canvas.drawCircle(940f, 136f, 44f, maskPaint)

        // 3. Header: Brand Name & Tagline
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D7BE82")
            textSize = 48f
            typeface = Typeface.create(customTypeface, Typeface.BOLD)
        }
        canvas.drawText("${AppConfig.APP_NAME_BN} · ${AppConfig.APP_NAME}", 104f, 145f, brandPaint)

        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCE9F0E9")
            textSize = 26f
            typeface = customTypeface
        }
        canvas.drawText(AppConfig.TAGLINE, 104f, 190f, subHeaderPaint)

        // 4. Center Content Card Area
        val centerCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#22FFFFFF")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(96f, 240f, 984f, 840f), 36f, 36f, centerCardPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F7F8F4")
            textSize = 42f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(customTypeface, Typeface.BOLD)
        }
        val bigStatPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D7BE82")
            textSize = 96f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(customTypeface, Typeface.BOLD)
        }
        val bodyCenterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E9F0E9")
            textSize = 34f
            textAlign = Paint.Align.CENTER
            typeface = customTypeface
        }

        when (input.type) {
            ShareCardType.STREAK -> {
                canvas.drawText("অগ্রযাত্রার ধারাবাহিকতা", 540f, 330f, titlePaint)
                drawGlowingHeartOnCanvas(canvas, 540f, 470f, 85f)
                val streakText = "${BengaliFormat.number(input.currentStreak)} দিন টানা"
                canvas.drawText(streakText, 540f, 670f, bigStatPaint)
                val bestText = "সর্বোচ্চ ধারাবাহিকতা: ${BengaliFormat.number(input.bestStreak)} দিন"
                canvas.drawText(bestText, 540f, 745f, bodyCenterPaint)
            }

            ShareCardType.JOURNEY_30 -> {
                canvas.drawText("৩০ দিনের আত্মউন্নয়ন যাত্রা", 540f, 320f, titlePaint)
                val statText = "${BengaliFormat.number(input.completedDays30)} / ৩০ দিন সম্পন্ন"
                canvas.drawText(statText, 540f, 420f, bigStatPaint.apply { textSize = 72f })

                // Draw 30-dot grid (10 columns x 3 rows)
                val cols = 10
                val startX = 225f
                val startY = 500f
                val spacingX = 70f
                val spacingY = 72f
                val activeDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#D7BE82")
                    style = Paint.Style.FILL
                }
                val inactiveDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#44E9F0E9")
                    style = Paint.Style.FILL
                }
                for (i in 0 until 30) {
                    val col = i % cols
                    val row = i / cols
                    val cx = startX + col * spacingX
                    val cy = startY + row * spacingY
                    val completed = input.dots30.getOrElse(i) { false }
                    canvas.drawCircle(cx, cy, 20f, if (completed) activeDotPaint else inactiveDotPaint)
                }
                canvas.drawText("প্রতিটি ছোট পদক্ষেপই মূল্যবান", 540f, 755f, bodyCenterPaint)
            }

            ShareCardType.CHALLENGE -> {
                canvas.drawText(input.challengeTitle.ifBlank { "আমল ও অভ্যাস চ্যালেঞ্জ" }, 540f, 330f, titlePaint)
                val completed = input.challengeCompletedDays
                val total = input.challengeTotalDays.coerceAtLeast(1)
                canvas.drawText(
                    "${BengaliFormat.number(completed)} দিন সম্পন্ন",
                    540f,
                    480f,
                    bigStatPaint.apply { textSize = 84f }
                )
                // Progress bar
                val barLeft = 180f
                val barRight = 900f
                val barTop = 550f
                val barBottom = 594f
                val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#33E9F0E9")
                }
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#D7BE82")
                }
                canvas.drawRoundRect(RectF(barLeft, barTop, barRight, barBottom), 22f, 22f, trackPaint)
                val fraction = (completed.toFloat() / total.toFloat()).coerceIn(0.04f, 1f)
                canvas.drawRoundRect(
                    RectF(barLeft, barTop, barLeft + (barRight - barLeft) * fraction, barBottom),
                    22f,
                    22f,
                    fillPaint
                )
                canvas.drawText(
                    "লক্ষ্যমাত্রা: ${BengaliFormat.number(total)} দিন · আসুন একসাথে ভালো অভ্যাসে যুক্ত হই",
                    540f,
                    690f,
                    bodyCenterPaint
                )
            }

            ShareCardType.WEEKLY -> {
                canvas.drawText("সাপ্তাহিক অগ্রগতি সারসংক্ষেপ", 540f, 330f, titlePaint)
                canvas.drawText(
                    "অভ্যাস সম্পন্ন: ${BengaliFormat.number(input.weeklyHabitsCompleted)} বার",
                    540f,
                    465f,
                    bigStatPaint.apply { textSize = 62f }
                )
                canvas.drawText(
                    "গুরুত্বপূর্ণ কাজ সম্পন্ন: ${BengaliFormat.number(input.weeklyTasksCompleted)} টি",
                    540f,
                    565f,
                    bigStatPaint.apply { textSize = 56f }
                )
                canvas.drawText(
                    "বর্তমান ধারাবাহিকতা: ${BengaliFormat.number(input.currentStreak)} দিন",
                    540f,
                    685f,
                    bodyCenterPaint
                )
            }
        }

        // Optional User Name & Date
        val metaLine = if (input.includeName && input.userName.isNotBlank()) {
            "${input.userName.trim()} · ${input.dateLabelBn}"
        } else {
            input.dateLabelBn
        }
        canvas.drawText(metaLine, 540f, 805f, bodyCenterPaint.apply { textSize = 28f })

        // 5. Mandatory Privacy/Humility Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D7BE82")
            textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = customTypeface
        }
        canvas.drawText(AppConfig.SHARE_CARD_FOOTER, 540f, 945f, footerPaint)

        return bitmap
    }

    private fun drawGlowingHeartOnCanvas(canvas: Canvas, cx: Float, cy: Float, scale: Float) {
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#44D7BE82")
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, scale * 1.25f, glowPaint)

        val heartPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D7BE82")
            style = Paint.Style.FILL
        }
        val path = Path().apply {
            moveTo(cx, cy + scale * 0.65f)
            cubicTo(
                cx - scale * 1.1f, cy + scale * 0.1f,
                cx - scale * 0.9f, cy - scale * 0.75f,
                cx, cy - scale * 0.25f
            )
            cubicTo(
                cx + scale * 0.9f, cy - scale * 0.75f,
                cx + scale * 1.1f, cy + scale * 0.1f,
                cx, cy + scale * 0.65f
            )
            close()
        }
        canvas.drawPath(path, heartPaint)
    }

    fun shareBitmapCard(
        context: Context,
        bitmap: Bitmap,
        shareText: String = "${AppConfig.APP_NAME_BN} (${AppConfig.APP_NAME}) — ${AppConfig.SHARE_CARD_BRAND_TAGLINE_BN}"
    ): Result<Unit> {
        return try {
            val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
            val file = File(dir, "deenlipi_share_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "শেয়ার কার্ড পাঠান").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun needsLegacyGalleryWritePermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return false
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) != PackageManager.PERMISSION_GRANTED
    }

    fun openAppPermissionSettings(context: Context): Boolean {
        return try {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun saveBitmapToGalleryDetailed(context: Context, bitmap: Bitmap): GallerySaveOutcome {
        if (needsLegacyGalleryWritePermission(context)) {
            return GallerySaveOutcome.NeedsPermission("গ্যালারিতে কার্ড সেভ করতে স্টোরেজ অনুমতি প্রয়োজন")
        }
        val fileName = "Deenlipi_${System.currentTimeMillis()}.png"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Deenlipi")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val imageUri = resolver.insert(collection, contentValues)
                    ?: return GallerySaveOutcome.Failure("গ্যালারিতে ফাইল তৈরি করা যায়নি")
                try {
                    resolver.openOutputStream(imageUri)?.use { out ->
                        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                            throw IllegalStateException("ছবি কম্প্রেস ব্যর্থ হয়েছে")
                        }
                    } ?: throw IllegalStateException("গ্যালারিতে লেখার স্ট্রিম পাওয়া যায়নি")
                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(imageUri, contentValues, null, null)
                } catch (writeErr: SecurityException) {
                    runCatching { resolver.delete(imageUri, null, null) }
                    return GallerySaveOutcome.NeedsPermission("গ্যালারিতে সংরক্ষণের অনুমতি প্রয়োজন")
                } catch (writeErr: Exception) {
                    runCatching { resolver.delete(imageUri, null, null) }
                    return GallerySaveOutcome.Failure(writeErr.localizedMessage ?: "গ্যালারিতে সংরক্ষণ করা যায়নি")
                }
            } else {
                @Suppress("DEPRECATION")
                val picturesDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "Deenlipi"
                ).apply { mkdirs() }
                val outFile = File(picturesDir, fileName)
                FileOutputStream(outFile).use { out ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        throw IllegalStateException("ছবি কম্প্রেস ব্যর্থ হয়েছে")
                    }
                }
                MediaScannerConnection.scanFile(
                    context.applicationContext,
                    arrayOf(outFile.absolutePath),
                    arrayOf("image/png"),
                    null
                )
            }
            GallerySaveOutcome.Saved("গ্যালারিতে সফলভাবে সংরক্ষিত হয়েছে (Pictures/Deenlipi/$fileName)", fileName)
        } catch (_: SecurityException) {
            GallerySaveOutcome.NeedsPermission("গ্যালারিতে কার্ড সেভ করতে স্টোরেজ অনুমতি প্রয়োজন")
        } catch (e: Exception) {
            GallerySaveOutcome.Failure(e.localizedMessage ?: "গ্যালারিতে সংরক্ষণ করা যায়নি")
        }
    }

    fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Result<String> {
        return when (val outcome = saveBitmapToGalleryDetailed(context, bitmap)) {
            is GallerySaveOutcome.Saved -> Result.success(outcome.message)
            is GallerySaveOutcome.NeedsPermission -> Result.failure(SecurityException(outcome.reasonBn))
            is GallerySaveOutcome.Failure -> Result.failure(IllegalStateException(outcome.errorBn))
        }
    }
}
