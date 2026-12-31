package com.iqra.deenlipi.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import android.Manifest
import android.media.RingtoneManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.DeedEntity
import com.iqra.deenlipi.services.BalanceScaleStatus
import com.iqra.deenlipi.services.JourneyHeartStatus
import com.iqra.deenlipi.services.PendingNudgeItem
import com.iqra.deenlipi.services.PrayerTimesService
import com.iqra.deenlipi.ui.theme.CardWhite
import com.iqra.deenlipi.ui.theme.DarkText
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.LightGreen
import com.iqra.deenlipi.ui.theme.LightGreenBorder
import com.iqra.deenlipi.ui.theme.MutedText
import com.iqra.deenlipi.ui.theme.OffWhite
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SoftGoldDark
import com.iqra.deenlipi.ui.theme.SupportAmber
import com.iqra.deenlipi.ui.theme.SupportAmberLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Signature Feature B: "আমার আমলের প্রতিফলন" — Visual Balance Scale.
 */
@Composable
fun BalanceScaleCard(
    status: BalanceScaleStatus,
    onSaveDeed: (id: String?, type: String, title: String) -> Unit,
    onDeleteDeed: (id: String) -> Unit
) {
    var showFormType by remember { mutableStateOf<String?>(null) } // "good" | "correction"
    var editingDeed by remember { mutableStateOf<DeedEntity?>(null) }
    var expandEntries by remember { mutableStateOf(false) }

    val animatedTilt by animateFloatAsState(
        targetValue = status.tiltDegrees,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale_tilt"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("balance_scale_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "আমার আমলের প্রতিফলন",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "আজকের ভালো কাজ ও সংশোধনের অভ্যাসের প্রতীকী পাল্লা",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Compact Golden Balance Scale Canvas (max 300dp wide)
            Box(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .fillMaxWidth()
                    .height(165.dp)
                    .semantics {
                        contentDescription =
                            "আমলের পাল্লা: ভালো কাজ ${BengaliFormat.number(status.goodCount)} টি, যে অভ্যাস বদলাতে চাই ${BengaliFormat.number(status.correctionCount)} টি"
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val baseBottomY = size.height - 14f
                    val pivotY = 36f
                    val beamHalfWidth = (size.width * 0.36f).coerceAtMost(115f)

                    val goldMain = Color(0xFFD7BE82)
                    val goldDark = Color(0xFFA88943)
                    val emeraldAccent = Color(0xFF123B30)

                    // Base pedestal
                    drawRoundRect(
                        color = goldDark,
                        topLeft = Offset(cx - 48f, baseBottomY - 10f),
                        size = Size(96f, 10f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = goldMain,
                        topLeft = Offset(cx - 34f, baseBottomY - 18f),
                        size = Size(68f, 9f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )

                    // Vertical pillar
                    drawLine(
                        color = goldDark,
                        start = Offset(cx, baseBottomY - 18f),
                        end = Offset(cx, pivotY - 8f),
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )

                    // Calculate beam endpoints using animatedTilt (negative angle -> left end goes down)
                    // Standard trig: left is (-beamHalfWidth, 0), rotated by -animatedTilt so negative tilt lowers left Y
                    val rad = (-animatedTilt * PI / 180.0).toFloat()
                    val dx = beamHalfWidth * cos(rad)
                    val dy = beamHalfWidth * sin(rad)

                    val leftBeamEnd = Offset(cx - dx, pivotY + dy)
                    val rightBeamEnd = Offset(cx + dx, pivotY - dy)

                    // Draw beam
                    drawLine(
                        color = goldMain,
                        start = leftBeamEnd,
                        end = rightBeamEnd,
                        strokeWidth = 6.5f,
                        cap = StrokeCap.Round
                    )

                    // Center pivot ornament
                    drawCircle(
                        color = emeraldAccent,
                        radius = 8f,
                        center = Offset(cx, pivotY)
                    )
                    drawCircle(
                        color = goldMain,
                        radius = 4f,
                        center = Offset(cx, pivotY)
                    )

                    // Hanging strings & pans (always hang vertically from beam ends)
                    val stringLength = 48f
                    val panHalfWidth = 32f

                    // Left Pan (Good Deeds - Emerald/Gold)
                    val leftPanY = leftBeamEnd.y + stringLength
                    drawLine(
                        color = goldDark,
                        start = leftBeamEnd,
                        end = Offset(leftBeamEnd.x - panHalfWidth + 4f, leftPanY),
                        strokeWidth = 2.2f
                    )
                    drawLine(
                        color = goldDark,
                        start = leftBeamEnd,
                        end = Offset(leftBeamEnd.x + panHalfWidth - 4f, leftPanY),
                        strokeWidth = 2.2f
                    )
                    val leftPanPath = Path().apply {
                        moveTo(leftBeamEnd.x - panHalfWidth, leftPanY)
                        lineTo(leftBeamEnd.x + panHalfWidth, leftPanY)
                        cubicTo(
                            leftBeamEnd.x + panHalfWidth - 6f, leftPanY + 18f,
                            leftBeamEnd.x - panHalfWidth + 6f, leftPanY + 18f,
                            leftBeamEnd.x - panHalfWidth, leftPanY
                        )
                        close()
                    }
                    drawPath(leftPanPath, color = Color(0xFF287A5B))
                    drawPath(leftPanPath, color = goldMain, style = Stroke(width = 2.5f))

                    // Right Pan (Habits to Change - Warm Amber/Gold)
                    val rightPanY = rightBeamEnd.y + stringLength
                    drawLine(
                        color = goldDark,
                        start = rightBeamEnd,
                        end = Offset(rightBeamEnd.x - panHalfWidth + 4f, rightPanY),
                        strokeWidth = 2.2f
                    )
                    drawLine(
                        color = goldDark,
                        start = rightBeamEnd,
                        end = Offset(rightBeamEnd.x + panHalfWidth - 4f, rightPanY),
                        strokeWidth = 2.2f
                    )
                    val rightPanPath = Path().apply {
                        moveTo(rightBeamEnd.x - panHalfWidth, rightPanY)
                        lineTo(rightBeamEnd.x + panHalfWidth, rightPanY)
                        cubicTo(
                            rightBeamEnd.x + panHalfWidth - 6f, rightPanY + 18f,
                            rightBeamEnd.x - panHalfWidth + 6f, rightPanY + 18f,
                            rightBeamEnd.x - panHalfWidth, rightPanY
                        )
                        close()
                    }
                    drawPath(rightPanPath, color = Color(0xFFC9774F))
                    drawPath(rightPanPath, color = goldMain, style = Stroke(width = 2.5f))
                }
            }

            // Pan Counts Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = BengaliFormat.number(status.goodCount),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ভালো কাজ",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (status.completedHabitCountToday > 0) {
                            Text(
                                text = "(${BengaliFormat.number(status.completedHabitCountToday)}টি অভ্যাসসহ)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = BengaliFormat.number(status.correctionCount),
                            style = MaterialTheme.typography.headlineMedium,
                            color = SupportAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "যে অভ্যাস বদলাতে চাই",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        editingDeed = null
                        showFormType = "good"
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_good_deed_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ভালো কাজ", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = {
                        editingDeed = null
                        showFormType = "correction"
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_correction_deed_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = SupportAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "পরিবর্তন করতে চাই",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Motivational Feedback
            Text(
                text = status.motivationalLineBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            // Collapsible Today's Entries (with Edit & Delete)
            val totalManualEntries =
                status.manualGoodDeedsToday.size + status.manualCorrectionsToday.size
            if (totalManualEntries > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { expandEntries = !expandEntries },
                    modifier = Modifier.testTag("toggle_today_deeds_button")
                ) {
                    Text(
                        text = "আজকের এন্ট্রিসমূহ (${BengaliFormat.number(totalManualEntries)})",
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = if (expandEntries) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "তালিকা দেখুন",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                AnimatedVisibility(visible = expandEntries) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (status.manualGoodDeedsToday + status.manualCorrectionsToday).forEach { deed ->
                            val isGood = deed.type == "good"
                            Surface(
                                color = if (isGood) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (isGood) MaterialTheme.colorScheme.primary else SupportAmber)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = deed.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isGood) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            editingDeed = deed
                                            showFormType = deed.type
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "সম্পাদনা",
                                            tint = if (isGood) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteDeed(deed.id) }
                                    ) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "মুছে ফেলুন",
                                            tint = SupportAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            // Mandatory Exact Disclaimer
            Text(
                text = AppConfig.SCALE_DISCLAIMER,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }

    if (showFormType != null) {
        val currentType = showFormType!!
        var titleInput by remember(editingDeed, currentType) {
            mutableStateOf(editingDeed?.title ?: "")
        }
        var errorText by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = {
                showFormType = null
                editingDeed = null
            },
            title = {
                Text(
                    text = if (currentType == "good") {
                        if (editingDeed == null) "নতুন ভালো কাজ যুক্ত করুন" else "ভালো কাজ সম্পাদনা"
                    } else {
                        if (editingDeed == null) "যে অভ্যাস পরিবর্তন করতে চাই" else "এন্ট্রি সম্পাদনা"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = {
                            titleInput = it
                            errorText = null
                        },
                        label = {
                            Text(
                                if (currentType == "good") "ভালো কাজের বিবরণ *"
                                else "যে অভ্যাস বা ভুল বদলাতে চান *"
                            )
                        },
                        singleLine = true,
                        isError = errorText != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deed_title_input")
                    )
                    if (errorText != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = errorText!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (titleInput.trim().isEmpty()) {
                            errorText = "অনুগ্রহ করে শিরোনাম লিখুন"
                        } else {
                            onSaveDeed(editingDeed?.id, currentType, titleInput.trim())
                            showFormType = null
                            editingDeed = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("save_deed_confirm_button")
                ) {
                    Text("সংরক্ষণ করুন")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showFormType = null
                        editingDeed = null
                    }
                ) {
                    Text("বাতিল")
                }
            }
        )
    }
}

/**
 * Signature Feature C: "অগ্রযাত্রার আলো" — Journey Heart (30-Day Consistency Visual).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JourneyHeartCard(
    heartStatus: JourneyHeartStatus,
    onOpenShareCard: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "heart_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journey_heart_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DeepEmerald),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "অগ্রযাত্রার আলো (৩০ দিনের যাত্রা)",
                style = MaterialTheme.typography.titleLarge,
                color = SoftGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Glowing Heart SVG-style Canvas
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .semantics {
                        contentDescription =
                            "অগ্রযাত্রার হৃদয়: ৩০ দিনে ${BengaliFormat.number(heartStatus.completedDaysCount)} দিন সম্পন্ন"
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val glow = heartStatus.glowIntensity
                    val r = (size.minDimension * 0.34f) * pulseScale

                    // Radial golden/white glow behind heart
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFF8E1).copy(alpha = 0.65f * glow),
                                Color(0xFFD7BE82).copy(alpha = 0.35f * glow),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = r * 1.9f
                        ),
                        radius = r * 1.9f,
                        center = Offset(cx, cy)
                    )

                    val heartPath = Path().apply {
                        moveTo(cx, cy + r * 0.78f)
                        cubicTo(
                            cx - r * 1.25f, cy + r * 0.12f,
                            cx - r * 0.95f, cy - r * 0.85f,
                            cx, cy - r * 0.28f
                        )
                        cubicTo(
                            cx + r * 0.95f, cy - r * 0.85f,
                            cx + r * 1.25f, cy + r * 0.12f,
                            cx, cy + r * 0.78f
                        )
                        close()
                    }

                    // Heart fill blends from dark emerald-gold to radiant gold/white as habits complete
                    drawPath(
                        path = heartPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFF6D6).copy(alpha = 0.35f + 0.65f * glow),
                                Color(0xFFD7BE82).copy(alpha = 0.45f + 0.55f * glow)
                            )
                        )
                    )
                    drawPath(
                        path = heartPath,
                        color = Color(0xFFD7BE82),
                        style = Stroke(width = 3.5f)
                    )
                }
            }

            // Stats Strip: Completed Days | Current Streak | Best Streak | Progress %
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HeartMetricPill(
                    valueBn = "${BengaliFormat.number(heartStatus.completedDaysCount)}/৩০",
                    labelBn = "সম্পন্ন দিন"
                )
                HeartMetricPill(
                    valueBn = "${BengaliFormat.number(heartStatus.currentStreak)} দিন",
                    labelBn = "চলমান ধারা"
                )
                HeartMetricPill(
                    valueBn = "${BengaliFormat.number(heartStatus.bestStreak)} দিন",
                    labelBn = "সর্বোচ্চ ধারা"
                )
                HeartMetricPill(
                    valueBn = "${BengaliFormat.number(heartStatus.progressPercent)}%",
                    labelBn = "অগ্রগতি"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 30-Dot Strip (10 dots per row x 3 rows)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                maxItemsInEachRow = 10
            ) {
                heartStatus.dots30Days.forEach { dot ->
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                if (dot.isCompleted) SoftGold
                                else OffWhite.copy(alpha = 0.16f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (dot.isCompleted) SoftGoldDark else SoftGold.copy(alpha = 0.35f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dot.dayNumberBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (dot.isCompleted) DeepEmerald else OffWhite.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            FilledTonalButton(
                onClick = onOpenShareCard,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = SoftGold,
                    contentColor = DeepEmerald
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_journey_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "আমার যাত্রা শেয়ার করুন",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = AppConfig.HEART_DISCLAIMER,
                style = MaterialTheme.typography.labelSmall,
                color = OffWhite.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HeartMetricPill(valueBn: String, labelBn: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = valueBn,
            style = MaterialTheme.typography.titleMedium,
            color = SoftGold,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = labelBn,
            style = MaterialTheme.typography.labelSmall,
            color = OffWhite.copy(alpha = 0.85f)
        )
    }
}

/**
 * First-Launch Onboarding Modal (Bengali): optional name, Bangladesh district, and 1st habit.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirstLaunchOnboardingDialog(
    onComplete: (userName: String, districtId: String, habitTitle: String, habitTarget: Int) -> Unit,
    onCompleteWithSampleOption: ((userName: String, districtId: String, habitTitle: String, habitTarget: Int, loadSampleData: Boolean) -> Unit)? = null
) {
    var name by remember { mutableStateOf("") }
    var selectedDistrictId by remember { mutableStateOf("dhaka") }
    var habitTitle by remember { mutableStateOf("ফজরের নামাজ") }
    var habitTarget by remember { mutableIntStateOf(1) }
    var districtExpanded by remember { mutableStateOf(false) }
    var includeSampleData by remember { mutableStateOf(false) }
    var isDetectingLocation by remember { mutableStateOf(false) }
    var locationHintBn by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val selectedDistrict = PrayerTimesService.getDistrictById(selectedDistrictId)

    fun runAutoLocationDetect() {
        isDetectingLocation = true
        locationHintBn = "লোকেশন শনাক্ত করা হচ্ছে…"
        com.iqra.deenlipi.services.LocationLookupService.detectCurrentLocation(
            context = context,
            mode = com.iqra.deenlipi.services.LocationDetectMode.GPS,
            scope = scope,
            onSuccess = { res ->
                isDetectingLocation = false
                selectedDistrictId = res.nearestDistrictId
                locationHintBn = "শনাক্তকৃত এলাকা: ${res.areaDisplayName} ✓"
            },
            onError = { err ->
                isDetectingLocation = false
                locationHintBn = err
            }
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            runAutoLocationDetect()
        } else {
            locationHintBn = "লোকেশন অনুমতি দেওয়া হয়নি — নিচ থেকে জেলা বেছে নিন।"
        }
    }

    Dialog(
        onDismissRequest = { /* Mandatory first-launch welcome; allow skip button inside */ },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp)
            ) {
                Text(
                    text = "আসসালামু আলাইকুম",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${AppConfig.APP_NAME_BN}-তে আপনাকে স্বাগতম",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = AppConfig.TAGLINE,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("আপনার নাম (ঐচ্ছিক)") },
                    placeholder = { Text("যেমন: আব্দুল্লাহ / রহমান") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_name_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "নামাজের সময়ের জন্য জেলা ও লোকেশন",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = districtExpanded,
                        onExpandedChange = { districtExpanded = !districtExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = "${selectedDistrict.nameBn} (${selectedDistrict.divisionBn})",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("জেলা নির্বাচন (ম্যানুয়াল)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtExpanded)
                            },
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true,
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = districtExpanded,
                            onDismissRequest = { districtExpanded = false }
                        ) {
                            PrayerTimesService.districts.forEach { district ->
                                DropdownMenuItem(
                                    text = { Text("${district.nameBn} (${district.divisionBn})") },
                                    onClick = {
                                        selectedDistrictId = district.id
                                        districtExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            if (!isDetectingLocation) {
                                if (com.iqra.deenlipi.services.LocationLookupService.hasLocationPermission(
                                        context,
                                        com.iqra.deenlipi.services.LocationDetectMode.GPS
                                    )
                                ) {
                                    runAutoLocationDetect()
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("onboarding_auto_location_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isDetectingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = "বর্তমান লোকেশন শনাক্ত করুন",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
                Text(
                    text = locationHintBn ?: "পাশের লোকেশন আইকনে ট্যাপ করলে GPS দিয়ে অটো জেলা সিলেক্ট হবে।",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (!locationHintBn.isNullOrBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 5.dp, start = 2.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = habitTitle,
                    onValueChange = { habitTitle = it },
                    label = { Text("আপনার প্রথম ছোট অভ্যাস") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "টিপস: শুরুতে মাত্র ১টি ছোট অভ্যাস দিয়ে যাত্রা শুরু করুন। কোনো অ্যাকাউন্ট বা ইন্টারনেটের প্রয়োজন নেই।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { includeSampleData = !includeSampleData },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "নমুনা ডেটা (Sample Data) দেখবেন?",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "সব ফিচার সহজে বুঝতে কার্যকরী নমুনা ডেটা লোড হবে — পরে ১ ট্যাপে মুছে ফেলতে পারবেন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = includeSampleData,
                            onCheckedChange = { includeSampleData = it },
                            modifier = Modifier.testTag("onboarding_sample_data_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (onCompleteWithSampleOption != null) {
                                onCompleteWithSampleOption("", "dhaka", "ফজরের নামাজ", 1, includeSampleData)
                            } else {
                                onComplete("", "dhaka", "ফজরের নামাজ", 1)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("onboarding_skip_button")
                    ) {
                        Text("এড়িয়ে যান")
                    }
                    Button(
                        onClick = {
                            val cleanHabit = habitTitle.ifBlank { "ফজরের নামাজ" }
                            if (onCompleteWithSampleOption != null) {
                                onCompleteWithSampleOption(name, selectedDistrictId, cleanHabit, habitTarget, includeSampleData)
                            } else {
                                onComplete(name, selectedDistrictId, cleanHabit, habitTarget)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("onboarding_start_button")
                    ) {
                        Text("শুরু করুন")
                    }
                }
            }
        }
    }
}

/**
 * Gentle 3-5s In-App Reminder Overlay ("এখনই করছি" / "পরে মনে করান").
 * Non-intrusive dismissible floating overlay with light audio cue and auto-dismiss.
 */
@Composable
fun InAppReminderOverlayDialog(
    pendingItem: PendingNudgeItem,
    onDoNow: () -> Unit,
    onSnooze: () -> Unit,
    autoDismissSeconds: Int = 4
) {
    val context = LocalContext.current
    LaunchedEffect(pendingItem) {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(context, uri)
            ringtone?.play()
        } catch (_: Throwable) {}
        delay(autoDismissSeconds * 1000L)
        onSnooze()
    }

    Dialog(
        onDismissRequest = onSnooze,
        properties = DialogProperties(
            usePlatformDefaultWidth = true,
            dismissOnClickOutside = true,
            dismissOnBackPress = true
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("in_app_reminder_overlay_card"),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primary,
            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.6f)),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = SoftGold.copy(alpha = 0.2f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "রিমাইন্ডার",
                                    tint = SoftGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = pendingItem.subtitleBn,
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    IconButton(
                        onClick = onSnooze,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("overlay_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = OffWhite.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = pendingItem.titleBn,
                    style = MaterialTheme.typography.titleLarge,
                    color = OffWhite,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = pendingItem.motivationalMessageBn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OffWhite.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSnooze,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, OffWhite.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("overlay_snooze_button")
                    ) {
                        Text(
                            text = "পরে",
                            color = OffWhite,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = onDoNow,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftGold,
                            contentColor = DeepEmerald
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("overlay_do_now_button")
                    ) {
                        Text(
                            text = "এখনই করছি",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
