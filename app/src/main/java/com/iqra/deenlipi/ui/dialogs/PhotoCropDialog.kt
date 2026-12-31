package com.iqra.deenlipi.ui.dialogs

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Interactive, zero-dependency circular/square Photo Cropper dialog.
 * Supports pinch-to-zoom, drag-to-reposition, zoom slider, and 90° rotation,
 * outputting a crisp 720x720 JPEG saved locally.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoCropDialog(
    sourceUri: Uri? = null,
    sourceFilePath: String? = null,
    onCroppedFileReady: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var rotationDegrees by remember { mutableIntStateOf(0) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    var isSaving by remember { mutableStateOf(false) }

    val loadedBitmap by produceState<Bitmap?>(initialValue = null, sourceUri, sourceFilePath) {
        value = withContext(Dispatchers.IO) {
            decodeSourceBitmap(context, sourceUri, sourceFilePath)
        }
    }

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = Color(0xFF0A0F0D),
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .testTag("photo_crop_dialog"),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Text(
                            text = "ছবি ক্রপ ও অ্যাডজাস্ট করুন",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { if (!isSaving) onDismiss() }) {
                            Icon(Icons.Default.Close, contentDescription = "বাতিল", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                rotationDegrees = (rotationDegrees + 90) % 360
                                offsetX = 0f
                                offsetY = 0f
                            },
                            modifier = Modifier.testTag("photo_crop_rotate_btn")
                        ) {
                            Icon(Icons.Default.RotateRight, contentDescription = "ঘোরান", tint = SoftGold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0E1714))
                )
            }
        ) { inner ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = loadedBitmap
                    if (bmp == null) {
                        CircularProgressIndicator(color = SoftGold)
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clipToBounds()
                                .background(Color.Black)
                                .onSizeChanged { viewportSize = it }
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val newScale = (scale * zoom).coerceIn(1f, 3.5f)
                                        scale = newScale
                                        val maxPan = (viewportSize.width * (newScale - 1f) / 2f) + viewportSize.width * 0.35f
                                        offsetX = (offsetX + pan.x).coerceIn(-maxPan, maxPan)
                                        offsetY = (offsetY + pan.y).coerceIn(-maxPan, maxPan)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "ক্রপ প্রিভিউ",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        translationX = offsetX
                                        translationY = offsetY
                                        rotationZ = rotationDegrees.toFloat()
                                    }
                            )

                            // Circular avatar mask overlay with soft golden guide ring
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            ) {
                                val r = min(size.width, size.height) * 0.45f
                                drawRect(Color.Black.copy(alpha = 0.56f))
                                drawCircle(
                                    color = Color.Transparent,
                                    radius = r,
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    blendMode = BlendMode.Clear
                                )
                                drawCircle(
                                    color = SoftGold,
                                    radius = r,
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                            }
                        }
                    }
                }

                // Bottom Zoom Slider + Confirm Button
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0E1714))
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "জুম",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Slider(
                            value = scale,
                            onValueChange = { scale = it },
                            valueRange = 1f..3.5f,
                            colors = SliderDefaults.colors(
                                thumbColor = SoftGold,
                                activeTrackColor = PrimaryGreen
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = {
                            val bmp = loadedBitmap ?: return@Button
                            isSaving = true
                            scope.launch {
                                val savedPath = withContext(Dispatchers.IO) {
                                    renderCroppedSquareToFile(
                                        context = context,
                                        source = bmp,
                                        viewportSize = viewportSize,
                                        userScale = scale,
                                        offsetX = offsetX,
                                        offsetY = offsetY,
                                        rotationDegrees = rotationDegrees
                                    )
                                }
                                isSaving = false
                                if (savedPath != null) {
                                    onCroppedFileReady(savedPath)
                                } else {
                                    onDismiss()
                                }
                            }
                        },
                        enabled = loadedBitmap != null && !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("photo_crop_confirm_btn")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ক্রপ করে সেভ করুন", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun decodeSourceBitmap(context: Context, uri: Uri?, filePath: String?): Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        } else if (!filePath.isNullOrBlank()) {
            BitmapFactory.decodeFile(filePath, bounds)
        }
        var sample = 1
        val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxDim / (sample * 2) >= 1440) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        } else if (!filePath.isNullOrBlank()) {
            BitmapFactory.decodeFile(filePath, opts)
        } else {
            null
        }
    }.getOrNull()
}

private fun renderCroppedSquareToFile(
    context: Context,
    source: Bitmap,
    viewportSize: IntSize,
    userScale: Float,
    offsetX: Float,
    offsetY: Float,
    rotationDegrees: Int
): String? {
    return runCatching {
        val outSize = 720
        val outBmp = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outBmp)
        canvas.drawColor(android.graphics.Color.BLACK)

        val vp = viewportSize.width.coerceAtLeast(1).toFloat()
        val vpToOut = outSize / vp

        // Match ContentScale.Crop base scale inside square viewport
        val baseScale = maxOf(outSize.toFloat() / source.width, outSize.toFloat() / source.height)
        val matrix = Matrix().apply {
            postTranslate(-source.width / 2f, -source.height / 2f)
            postRotate(rotationDegrees.toFloat())
            postScale(baseScale * userScale, baseScale * userScale)
            postTranslate(outSize / 2f + offsetX * vpToOut, outSize / 2f + offsetY * vpToOut)
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, matrix, paint)

        val dir = File(context.filesDir, "cropped_photos").apply { mkdirs() }
        val outFile = File(dir, "crop_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            outBmp.compress(Bitmap.CompressFormat.JPEG, 90, fos)
        }
        outBmp.recycle()
        outFile.absolutePath
    }.getOrNull()
}
