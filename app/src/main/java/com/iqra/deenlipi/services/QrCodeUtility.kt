package com.iqra.deenlipi.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter

/**
 * Pure Kotlin ISO-18004 QR Code Generator & Decoder backed by ZXing Core (100% offline, ~400KB).
 * Powers scannable Mosque Community QR codes (DEENLIPI:MOSQUE:<CODE>) and instant QR Join decoding.
 */
object QrCodeUtility {

    private const val PREFIX_MOSQUE = "DEENLIPI:MOSQUE:"

    fun buildMosqueQrPayload(joinCode: String): String =
        PREFIX_MOSQUE + MosqueCloudRepository.sanitizeJoinCode(joinCode)

    fun extractMosqueCodeFromPayload(rawText: String?): String? {
        val text = rawText?.trim().orEmpty()
        if (text.isBlank()) return null
        val extracted = when {
            text.startsWith(PREFIX_MOSQUE, ignoreCase = true) ->
                text.substring(PREFIX_MOSQUE.length)
            text.contains("deenlipi://mosque/", ignoreCase = true) ->
                text.substringAfter("deenlipi://mosque/").substringBefore("?").substringBefore("/")
            else -> text
        }
        val clean = MosqueCloudRepository.sanitizeJoinCode(extracted)
        return clean.takeIf { it.length in 4..12 }
    }

    fun generateQrBitmap(
        content: String,
        sizePx: Int = 512,
        fgColor: Int = Color.parseColor("#082E26"),
        bgColor: Int = Color.WHITE
    ): Bitmap? {
        val clean = content.trim()
        if (clean.isBlank()) return null
        return runCatching {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val matrix = QRCodeWriter().encode(clean, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val pixels = IntArray(sizePx * sizePx)
            for (y in 0 until sizePx) {
                val offset = y * sizePx
                for (x in 0 until sizePx) {
                    pixels[offset + x] = if (matrix.get(x, y)) fgColor else bgColor
                }
            }
            Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
            }
        }.getOrNull()
    }

    fun decodeQrFromBitmap(bitmap: Bitmap): String? {
        return runCatching {
            // Downscale very large photos cleanly so ZXing decoding is instantaneous & memory-safe
            val maxEdge = 1024
            val working = if (bitmap.width > maxEdge || bitmap.height > maxEdge) {
                val scale = minOf(maxEdge.toFloat() / bitmap.width, maxEdge.toFloat() / bitmap.height)
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (bitmap.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                bitmap
            }
            val w = working.width
            val h = working.height
            val pixels = IntArray(w * h)
            working.getPixels(pixels, 0, w, 0, 0, w, h)
            if (working !== bitmap) working.recycle()

            val source = RGBLuminanceSource(w, h, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            MultiFormatReader().decode(binaryBitmap).text
        }.getOrNull()
    }

    fun decodeMosqueCodeFromUri(context: Context, uri: Uri): String? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            var sampleSize = 1
            val maxEdge = 1024
            if (bounds.outWidth > maxEdge || bounds.outHeight > maxEdge) {
                var halfW = bounds.outWidth / 2
                var halfH = bounds.outHeight / 2
                while ((halfW / sampleSize) >= maxEdge || (halfH / sampleSize) >= maxEdge) {
                    sampleSize *= 2
                }
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bmp = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null
            val raw = decodeQrFromBitmap(bmp)
            bmp.recycle()
            extractMosqueCodeFromPayload(raw)
        }.getOrNull()
    }

    /**
     * Decodes a Mosque QR payload directly from a CameraX YUV_420_888 Y-plane buffer
     * (handles 0/90/180/270 sensor rotation cleanly with zero Bitmap allocation).
     */
    fun decodeMosqueCodeFromYPlane(
        yBytes: ByteArray,
        width: Int,
        height: Int,
        rowStride: Int,
        rotationDegrees: Int
    ): String? {
        if (width <= 0 || height <= 0 || yBytes.isEmpty()) return null
        return runCatching {
            val tight = if (rowStride == width) {
                yBytes
            } else {
                val out = ByteArray(width * height)
                for (row in 0 until height) {
                    val srcPos = row * rowStride
                    val dstPos = row * width
                    if (srcPos + width <= yBytes.size) {
                        System.arraycopy(yBytes, srcPos, out, dstPos, width)
                    }
                }
                out
            }

            // Try natural orientation first, then rotated 90 degrees if needed
            val source = if (rotationDegrees == 90 || rotationDegrees == 270) {
                val rotated = ByteArray(width * height)
                for (y in 0 until height) {
                    for (x in 0 until width) {
                        rotated[x * height + (height - y - 1)] = tight[y * width + x]
                    }
                }
                PlanarYUVLuminanceSource(rotated, height, width, 0, 0, height, width, false)
            } else {
                PlanarYUVLuminanceSource(tight, width, height, 0, 0, width, height, false)
            }

            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val text = MultiFormatReader().decode(binaryBitmap).text
            extractMosqueCodeFromPayload(text)
        }.getOrNull()
    }
}
