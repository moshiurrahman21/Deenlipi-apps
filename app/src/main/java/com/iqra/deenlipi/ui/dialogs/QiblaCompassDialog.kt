package com.iqra.deenlipi.ui.dialogs

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

internal fun calculateQiblaBearingDegrees(latDeg: Double, lonDeg: Double): Float {
    val kaabaLatRad = Math.toRadians(21.422487)
    val kaabaLonRad = Math.toRadians(39.826206)
    val userLatRad = Math.toRadians(latDeg)
    val deltaLonRad = kaabaLonRad - Math.toRadians(lonDeg)
    val y = sin(deltaLonRad) * cos(kaabaLatRad)
    val x = cos(userLatRad) * sin(kaabaLatRad) -
        sin(userLatRad) * cos(kaabaLatRad) * cos(deltaLonRad)
    val bearing = Math.toDegrees(atan2(y, x))
    return (((bearing % 360.0) + 360.0) % 360.0).toFloat()
}

internal fun calculateDistanceToKaabaKm(latDeg: Double, lonDeg: Double): Int {
    val r = 6371.0
    val dLat = Math.toRadians(21.422487 - latDeg)
    val dLon = Math.toRadians(39.826206 - lonDeg)
    val a = sin(dLat / 2).pow(2) +
        cos(Math.toRadians(latDeg)) * cos(Math.toRadians(21.422487)) * sin(dLon / 2).pow(2)
    return (2 * r * asin(sqrt(a))).roundToInt()
}

private fun bearingDirectionLabelBn(deg: Float): String = when (((deg + 22.5f).toInt() / 45) % 8) {
    0 -> "উত্তর"
    1 -> "উত্তর-পূর্ব"
    2 -> "পূর্ব"
    3 -> "দক্ষিণ-পূর্ব"
    4 -> "দক্ষিণ"
    5 -> "দক্ষিণ-পশ্চিম"
    6 -> "পশ্চিম"
    else -> "উত্তর-পশ্চিম"
}

private fun shortestAngleDiff(targetDeg: Float, currentDeg: Float): Float {
    return ((targetDeg - currentDeg + 540f) % 360f) - 180f
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaCompassDialog(
    districtName: String = "ঢাকা",
    latitude: Double = 23.8103,
    longitude: Double = 90.4125,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val qiblaBearing = remember(latitude, longitude) {
        calculateQiblaBearingDegrees(latitude, longitude)
    }
    val distanceKm = remember(latitude, longitude) {
        calculateDistanceToKaabaKm(latitude, longitude)
    }

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var hasLiveSensor by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        var sensorManager: SensorManager? = null
        var listener: SensorEventListener? = null
        runCatching {
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            sensorManager = sm
            val rotSensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            val accelSensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val magSensor = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasMag = false
            var smoothedSin = 0.0
            var smoothedCos = 1.0
            var initialized = false

            val eventListener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val rotationMatrix = FloatArray(9)
                    val orientation = FloatArray(3)
                    var valid = false
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            valid = true
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasMag = true
                        }
                    }
                    if (!valid && hasGravity && hasMag) {
                        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            valid = true
                        }
                    }
                    if (valid) {
                        val rawRad = orientation[0].toDouble()
                        if (!initialized) {
                            smoothedSin = sin(rawRad)
                            smoothedCos = cos(rawRad)
                            initialized = true
                        } else {
                            smoothedSin = smoothedSin * 0.8 + sin(rawRad) * 0.2
                            smoothedCos = smoothedCos * 0.8 + cos(rawRad) * 0.2
                        }
                        val deg = ((Math.toDegrees(atan2(smoothedSin, smoothedCos)) + 360.0) % 360.0).toFloat()
                        deviceAzimuth = deg
                        hasLiveSensor = true
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            listener = eventListener
            if (rotSensor != null) {
                sm.registerListener(eventListener, rotSensor, SensorManager.SENSOR_DELAY_UI)
            } else if (accelSensor != null && magSensor != null) {
                sm.registerListener(eventListener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sm.registerListener(eventListener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }
        }
        onDispose {
            runCatching {
                if (listener != null) {
                    sensorManager?.unregisterListener(listener)
                }
            }
        }
    }

    val rawNeedleTarget = if (hasLiveSensor) {
        ((qiblaBearing - deviceAzimuth) % 360f + 360f) % 360f
    } else {
        qiblaBearing
    }
    var continuousNeedleAngle by remember { mutableFloatStateOf(qiblaBearing) }
    continuousNeedleAngle += shortestAngleDiff(rawNeedleTarget, continuousNeedleAngle)

    var continuousDialAngle by remember { mutableFloatStateOf(0f) }
    val rawDialTarget = if (hasLiveSensor) ((-deviceAzimuth) % 360f + 360f) % 360f else 0f
    continuousDialAngle += shortestAngleDiff(rawDialTarget, continuousDialAngle)

    val animatedNeedleRotation by animateFloatAsState(
        targetValue = continuousNeedleAngle,
        animationSpec = tween(260),
        label = "qibla_rotation"
    )
    val animatedDialRotation by animateFloatAsState(
        targetValue = continuousDialAngle,
        animationSpec = tween(260),
        label = "qibla_dial_rotation"
    )
    val isAligned = hasLiveSensor && abs(shortestAngleDiff(qiblaBearing, deviceAzimuth)) <= 6f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val safeInsets = com.iqra.deenlipi.ui.components.rememberSafeDialogInsets()
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = safeInsets.top, bottom = safeInsets.bottom)
                .testTag("qibla_compass_dialog"),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CompassCalibration,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "কিবলা কম্পাস",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$districtName · কাবার দিকনির্দেশনা",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "বন্ধ করুন")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Summary Info Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "কিবলার কোণ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${BengaliFormat.number(qiblaBearing.roundToInt())}°",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                            Text(
                                text = bearingDirectionLabelBn(qiblaBearing),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "কাবা শরীফের দূরত্ব",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${BengaliFormat.number(distanceKm)} কি.মি.",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$districtName থেকে",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Spacious Interactive Compass Outer Dial
                Box(
                    modifier = Modifier
                        .size(254.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    DeepEmerald.copy(alpha = if (isAligned) 0.28f else 0.14f)
                                )
                            )
                        )
                        .border(
                            width = if (isAligned) 4.dp else 3.dp,
                            color = if (isAligned) PrimaryGreen else SoftGold.copy(alpha = 0.7f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Rotating Cardinal Dial (rotates opposite device azimuth when compass sensor is live)
                    Box(
                        modifier = Modifier
                            .size(244.dp)
                            .rotate(animatedDialRotation)
                    ) {
                        Text(
                            text = "উ (N)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                        )
                        Text(
                            text = "দ (S)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                        )
                        Text(
                            text = "প (W)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 10.dp)
                        )
                        Text(
                            text = "পূ (E)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 10.dp)
                        )
                    }

                    // Rotating Qibla Needle pointing towards Kaaba
                    Box(
                        modifier = Modifier
                            .size(196.dp)
                            .rotate(animatedNeedleRotation),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🕋", fontSize = 28.sp)
                            Icon(
                                imageVector = Icons.Filled.Navigation,
                                contentDescription = "কিবলা সূচক",
                                tint = if (isAligned) PrimaryGreen else SoftGold,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    // Center Hub
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(DeepEmerald)
                            .border(2.dp, SoftGold, CircleShape)
                    )
                }

                // Live Alignment Status Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PrimaryGreen.copy(alpha = if (isAligned) 0.18f else 0.1f),
                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when {
                            isAligned -> "কিবলা বরাবর সঠিক দিকে আছেন! (${BengaliFormat.number(qiblaBearing.roundToInt())}°)"
                            hasLiveSensor -> "লাইভ কম্পাস সক্রিয় — মোবাইল সমতল রেখে 🕋 সূচকের দিকে ঘুরুন"
                            else -> "মোবাইল সমতল স্থানে রাখুন। উত্তর দিক (উ) মিলিয়ে ${BengaliFormat.number(qiblaBearing.roundToInt())}° কোণে কিবলা নির্ধারণ করুন।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isAligned) FontWeight.Bold else FontWeight.Medium,
                        color = PrimaryGreen,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }

                // Calibration Note
                Text(
                    text = "$districtName থেকে কাবার দিক: ${BengaliFormat.number(qiblaBearing.roundToInt())}° (${bearingDirectionLabelBn(qiblaBearing)}) • সঠিক রিডিংয়ের জন্য ধাতব বস্তু ও চুম্বক থেকে দূরে রেখে ফোনটি '8' আকৃতিতে ঘুরিয়ে ক্যালিব্রেট করুন।",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}
