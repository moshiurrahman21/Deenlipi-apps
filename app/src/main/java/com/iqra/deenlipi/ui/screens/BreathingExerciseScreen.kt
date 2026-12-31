package com.iqra.deenlipi.ui.screens

import android.graphics.Paint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.services.AppSoundFeedbackService
import com.iqra.deenlipi.services.BreathingCuePhase
import com.iqra.deenlipi.ui.components.DeenlipiRecordingWatermark
import com.iqra.deenlipi.ui.theme.MutedText
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BreathingExerciseScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var viewMode by remember { mutableStateOf("dial") } // "dial" | "circle"
    var isRunning by remember { mutableStateOf(false) }
    var isSoundEnabled by remember { mutableStateOf(true) }
    var totalElapsedMs by remember { mutableLongStateOf(0L) }
    var currentCycle by remember { mutableIntStateOf(0) }
    val totalCycles = 4
    val cycleDurationMs = 19000L // 4s inhale + 7s hold + 8s exhale

    // High frequency 60fps loop for smooth rotation, scaling, and crisp 0s/4s/11s/19s sound cues
    LaunchedEffect(isRunning, isSoundEnabled) {
        if (isRunning) {
            var lastTime = System.currentTimeMillis()
            var lastPhaseSignaled = when {
                totalElapsedMs < 4000L -> {
                    AppSoundFeedbackService.playBreathingPhaseCue(context, BreathingCuePhase.INHALE_START, isSoundEnabled)
                    0
                }
                totalElapsedMs < 11000L -> {
                    AppSoundFeedbackService.playBreathingPhaseCue(context, BreathingCuePhase.HOLD_START, isSoundEnabled)
                    1
                }
                else -> {
                    AppSoundFeedbackService.playBreathingPhaseCue(context, BreathingCuePhase.EXHALE_START, isSoundEnabled)
                    2
                }
            }
            while (isRunning) {
                delay(16) // ~60fps
                val now = System.currentTimeMillis()
                val delta = now - lastTime
                lastTime = now

                totalElapsedMs += delta
                if (totalElapsedMs >= cycleDurationMs) {
                    AppSoundFeedbackService.playBreathingPhaseCue(
                        context,
                        BreathingCuePhase.CYCLE_COMPLETE,
                        isSoundEnabled
                    )
                    totalElapsedMs = 0L
                    currentCycle++
                    if (currentCycle >= totalCycles) {
                        isRunning = false
                        currentCycle = 0
                        lastPhaseSignaled = -1
                    } else {
                        lastPhaseSignaled = 0
                    }
                } else {
                    val phaseNow = when {
                        totalElapsedMs < 4000L -> 0
                        totalElapsedMs < 11000L -> 1
                        else -> 2
                    }
                    if (phaseNow != lastPhaseSignaled) {
                        lastPhaseSignaled = phaseNow
                        val cue = when (phaseNow) {
                            0 -> BreathingCuePhase.INHALE_START
                            1 -> BreathingCuePhase.HOLD_START
                            else -> BreathingCuePhase.EXHALE_START
                        }
                        AppSoundFeedbackService.playBreathingPhaseCue(context, cue, isSoundEnabled)
                    }
                }
            }
        }
    }

    // Determine current phase & timing
    val currentPhase: Int // 0: Inhale (4s), 1: Hold (7s), 2: Exhale (8s)
    val secondsLeft: Int
    val phaseProgress: Float // 0f to 1f within the current phase

    if (totalElapsedMs < 4000L) {
        currentPhase = 0
        secondsLeft = ceil((4000L - totalElapsedMs) / 1000f).toInt().coerceAtLeast(1)
        phaseProgress = (totalElapsedMs / 4000f).coerceIn(0f, 1f)
    } else if (totalElapsedMs < 11000L) {
        currentPhase = 1
        secondsLeft = ceil((11000L - totalElapsedMs) / 1000f).toInt().coerceAtLeast(1)
        phaseProgress = ((totalElapsedMs - 4000L) / 7000f).coerceIn(0f, 1f)
    } else {
        currentPhase = 2
        secondsLeft = ceil((cycleDurationMs - totalElapsedMs) / 1000f).toInt().coerceAtLeast(1)
        phaseProgress = ((totalElapsedMs - 11000L) / 8000f).coerceIn(0f, 1f)
    }

    val phaseName = when (currentPhase) {
        0 -> "শ্বাস নিন"
        1 -> "ধরে রাখুন"
        else -> "ধীরে ছাড়ুন"
    }

    val phaseColor = when (currentPhase) {
        0 -> PrimaryGreen
        1 -> SoftGold
        else -> Color(0xFF0284C7)
    }

    val phaseHint = when (currentPhase) {
        0 -> "নাক দিয়ে ধীরে গভীর শ্বাস নিন (ফুসফুস ভরে)"
        1 -> "শ্বাস ফুসফুসে ধরে রাখুন (স্থির থাকুন)"
        else -> "মুখ দিয়ে ধীরে ধীরে সম্পূর্ণ বাতাস ছাড়ুন"
    }

    // Needle angle: Starts at 12 o'clock (0 degrees / -90 in math) and sweeps 360 degrees
    val clockAngle = (totalElapsedMs.toFloat() / cycleDurationMs) * 360f

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("breathing_exercise_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Badge & Sound Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.size(36.dp))
                    Surface(
                        color = PrimaryGreen.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "🌿 ৪-৭-৮ ব্রিদিং এক্সারসাইজ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(
                        onClick = { isSoundEnabled = !isSoundEnabled },
                        modifier = Modifier.size(36.dp).testTag("breathing_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (isSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = if (isSoundEnabled) "শব্দ বন্ধ করুন" else "শব্দ চালু করুন",
                            tint = if (isSoundEnabled) PrimaryGreen else MutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "শ্বাসের ব্যায়াম",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(4.dp))
                DeenlipiRecordingWatermark(darkSurface = false)

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = phaseName,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = phaseColor
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "শুরু, ৪ সে., ৭ সে. ও ৮ সে. শেষে মৃদু শব্দ সংকেত",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Mode Switcher Pills: Dial vs Pulsing Circle
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        Surface(
                            color = if (viewMode == "dial") PrimaryGreen else Color.Transparent,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.clickable { viewMode = "dial" }
                        ) {
                            Text(
                                text = "⏱️ ডায়াল",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (viewMode == "dial") Color.White else MutedText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            color = if (viewMode == "circle") PrimaryGreen else Color.Transparent,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.clickable { viewMode = "circle" }
                        ) {
                            Text(
                                text = "🌿 সার্কেল",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (viewMode == "circle") Color.White else MutedText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (viewMode == "dial") {
                    Box(
                        modifier = Modifier.size(260.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(260.dp)) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = size.width / 2f - 12.dp.toPx()

                            // Dial Background Circle
                            drawCircle(
                                color = Color(0xFF0F1822),
                                radius = radius,
                                center = center
                            )
                            drawCircle(
                                color = Color(0xFF2A3B4C),
                                radius = radius,
                                center = center,
                                style = Stroke(width = 3.dp.toPx())
                            )

                            // Sector 1: শ্বাস নিন (Inhale) 4s / 19s = 75.8 deg (starts at -90deg, 12 o'clock)
                            drawArc(
                                color = PrimaryGreen.copy(alpha = 0.18f),
                                startAngle = -90f,
                                sweepAngle = 75.8f,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2, radius * 2)
                            )

                            // Sector 2: ধরে রাখুন (Hold) 7s / 19s = 132.6 deg
                            drawArc(
                                color = SoftGold.copy(alpha = 0.18f),
                                startAngle = -90f + 75.8f,
                                sweepAngle = 132.6f,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2, radius * 2)
                            )

                            // Sector 3: শ্বাস ছাড়ুন (Exhale) 8s / 19s = 151.6 deg
                            drawArc(
                                color = Color(0xFF38BDF8).copy(alpha = 0.18f),
                                startAngle = -90f + 75.8f + 132.6f,
                                sweepAngle = 151.6f,
                                useCenter = true,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2, radius * 2)
                            )

                            // Ticks at 12 marks
                            for (i in 0 until 12) {
                                val a = (i * 30f) * (PI.toFloat() / 180f)
                                val tickR1 = radius - 8.dp.toPx()
                                val tickR2 = radius - 16.dp.toPx()
                                val p1 = Offset(center.x + tickR1 * sin(a), center.y - tickR1 * cos(a))
                                val p2 = Offset(center.x + tickR2 * sin(a), center.y - tickR2 * cos(a))
                                drawLine(
                                    color = if (i == 0) PrimaryGreen else Color(0xFF4B637B),
                                    start = p1,
                                    end = p2,
                                    strokeWidth = if (i == 0) 3.dp.toPx() else 1.5.dp.toPx()
                                )
                            }

                            // Sector Text Labels using native Canvas Paint
                            val textPaint = Paint().apply {
                                color = android.graphics.Color.WHITE
                                textAlign = Paint.Align.CENTER
                                textSize = 11.sp.toPx()
                                isFakeBoldText = true
                                isAntiAlias = true
                            }
                            val subPaint = Paint().apply {
                                color = android.graphics.Color.LTGRAY
                                textAlign = Paint.Align.CENTER
                                textSize = 9.sp.toPx()
                                isAntiAlias = true
                            }

                            // Sector 1: Top-Right
                            drawContext.canvas.nativeCanvas.drawText("শ্বাস নিন", center.x + 46.dp.toPx(), center.y - 52.dp.toPx(), textPaint)
                            drawContext.canvas.nativeCanvas.drawText("৪ সেকেন্ড", center.x + 46.dp.toPx(), center.y - 38.dp.toPx(), subPaint)

                            // Sector 2: Bottom-Right
                            drawContext.canvas.nativeCanvas.drawText("ধরে রাখুন", center.x + 48.dp.toPx(), center.y + 54.dp.toPx(), textPaint)
                            drawContext.canvas.nativeCanvas.drawText("৭ সেকেন্ড", center.x + 48.dp.toPx(), center.y + 68.dp.toPx(), subPaint)

                            // Sector 3: Left
                            drawContext.canvas.nativeCanvas.drawText("শ্বাস ছাড়ুন", center.x - 52.dp.toPx(), center.y - 2.dp.toPx(), textPaint)
                            drawContext.canvas.nativeCanvas.drawText("৮ সেকেন্ড", center.x - 52.dp.toPx(), center.y + 12.dp.toPx(), subPaint)

                            // ROTATING NEEDLE: Starts at 12 o'clock (-90 deg or 0 deg clockwise from top)
                            val radAngle = clockAngle * (PI.toFloat() / 180f)
                            val needleLength = radius - 24.dp.toPx()
                            val needleTip = Offset(
                                center.x + needleLength * sin(radAngle),
                                center.y - needleLength * cos(radAngle)
                            )

                            // Draw needle line
                            drawLine(
                                color = Color.White,
                                start = center,
                                end = needleTip,
                                strokeWidth = 3.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            // Tip glowing circle
                            drawCircle(
                                color = Color.White,
                                radius = 5.dp.toPx(),
                                center = needleTip
                            )
                            drawCircle(
                                color = phaseColor.copy(alpha = 0.5f),
                                radius = 9.dp.toPx(),
                                center = needleTip
                            )

                            // Center Hub
                            drawCircle(
                                color = phaseColor,
                                radius = 13.dp.toPx(),
                                center = center
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 4.dp.toPx(),
                                center = center
                            )
                        }

                        // Real-time counter under center hub
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 58.dp)
                        ) {
                            Text(
                                text = "$secondsLeft",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    // ────────────────────────────────────────────────────────────
                    // VIEW 2: PULSING CIRCLE (SMOOTH EXPANSION, HOLD, CONTRACTION)
                    // ────────────────────────────────────────────────────────────
                    val circleScale = when (currentPhase) {
                        0 -> 1.0f + 0.38f * phaseProgress // Inhale: 1.0 -> 1.38
                        1 -> 1.38f // Hold: 1.38
                        else -> 1.38f - 0.38f * phaseProgress // Exhale: 1.38 -> 1.0
                    }

                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .clickable { isRunning = !isRunning },
                        contentAlignment = Alignment.Center
                    ) {
                        // Halo Ring
                        Surface(
                            color = phaseColor.copy(alpha = 0.25f),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(190.dp)
                                .scale(circleScale * 1.1f)
                        ) {}

                        // Core Circle
                        Surface(
                            color = phaseColor,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(134.dp)
                                .scale(circleScale),
                            shadowElevation = 8.dp
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (!isRunning) "শুরু করুন" else phaseName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "$secondsLeft",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Text(
                                    text = if (!isRunning) "ট্যাপ করুন" else "${currentPhase + 1}নং ধাপ",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Cycle Status
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "চক্র: ${currentCycle + 1} / $totalCycles",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = phaseHint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRunning) "বিরতি দিন" else "ব্যায়াম শুরু করুন",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            isRunning = false
                            totalElapsedMs = 0L
                            currentCycle = 0
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text(
                            text = "রিসেট",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Sunnah Guidance Card
                Surface(
                    color = SoftGold.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "🤲 সুন্নাহ মনঃসংযোগ:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "শ্বাস নেওয়ার সময় আল্লাহর নিয়ামত উপলব্ধি করুন, ধরে রাখার সময় মনে মনে বলুন \"আল্লাহু\" বা \"আসতাগফিরুল্লাহ\" এবং ছাড়ার সময় বলুন \"হাসবুনাল্লাহু ওয়া নি'মাল ওয়াকীল\"।",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
