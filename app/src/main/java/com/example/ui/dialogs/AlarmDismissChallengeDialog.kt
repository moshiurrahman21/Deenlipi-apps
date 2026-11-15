package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.config.BengaliFormat
import com.example.services.SmartAlarmItem
import com.example.services.SmartAlarmService
import com.example.services.TasbihCompletionCueHelper
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.QuranArabicFontFamily
import com.example.ui.theme.SoftGold
import kotlin.random.Random

data class MathChallenge(
    val num1: Int,
    val num2: Int,
    val isAddition: Boolean
) {
    val correctAnswer: Int
        get() = if (isAddition) num1 + num2 else num1 - num2

    val questionTextBn: String
        get() = if (isAddition) {
            "${BengaliFormat.number(num1)} + ${BengaliFormat.number(num2)} = কত?"
        } else {
            "${BengaliFormat.number(num1)} - ${BengaliFormat.number(num2)} = কত?"
        }
}

@Composable
fun AlarmDismissChallengeDialog(
    alarm: SmartAlarmItem,
    onDismissAlarm: () -> Unit
) {
    val context = LocalContext.current

    // Generate two simple arithmetic challenges
    var challenge1 by remember {
        mutableStateOf(
            MathChallenge(
                num1 = Random.nextInt(12, 35),
                num2 = Random.nextInt(5, 18),
                isAddition = true
            )
        )
    }
    var challenge2 by remember {
        mutableStateOf(
            MathChallenge(
                num1 = Random.nextInt(25, 50),
                num2 = Random.nextInt(6, 20),
                isAddition = false
            )
        )
    }

    var answer1Text by remember { mutableStateOf("") }
    var answer2Text by remember { mutableStateOf("") }
    var isWipedFaceConfirmed by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showEmergencyConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Trigger gentle wake-up audio tone
        TasbihCompletionCueHelper.playGentleCompletionTone()
    }

    Dialog(
        onDismissRequest = { /* Modal: require completion or emergency skip */ },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 16.dp)
                .testTag("alarm_dismiss_challenge_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Pill
                Surface(
                    color = DeepEmerald,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = alarm.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SoftGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Wake-up Dua Section (Islamic Sunnah)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ঘুম ভাঙার মাসনূন দুআ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = SmartAlarmService.WAKE_UP_DUA_ARABIC,
                            fontFamily = QuranArabicFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = SmartAlarmService.WAKE_UP_DUA_TRANSLITERATION,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "“${SmartAlarmService.WAKE_UP_DUA_MEANING}”",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "— ${SmartAlarmService.WAKE_UP_DUA_SOURCE}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Step 1: Sunnah Face Wiping Action Confirmation
                Surface(
                    color = if (isWipedFaceConfirmed) PrimaryGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isWipedFaceConfirmed) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isWipedFaceConfirmed) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isWipedFaceConfirmed) Icons.Default.Check else Icons.Default.SelfImprovement,
                                    contentDescription = null,
                                    tint = if (isWipedFaceConfirmed) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "সুন্নাহ পালন: দুই হাত দিয়ে মুখমণ্ডল মর্দন",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = SmartAlarmService.SUNNAH_FACE_WIPE_REMINDER,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { isWipedFaceConfirmed = !isWipedFaceConfirmed },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isWipedFaceConfirmed) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isWipedFaceConfirmed) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("alarm_sunnah_wipe_confirm_btn")
                        ) {
                            Text(if (isWipedFaceConfirmed) "সম্পন্ন" else "করেছি")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Step 2: Math Wake-up Challenge
                if (alarm.isMathChallengeEnabled) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = SoftGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "সচেতনতার চ্যালেঞ্জ: ২টি সহজ হিসাব সমাধান করুন",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Question 1
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "১. ${challenge1.questionTextBn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1.2f)
                                )
                                OutlinedTextField(
                                    value = answer1Text,
                                    onValueChange = {
                                        answer1Text = it
                                        errorMessage = null
                                    },
                                    placeholder = { Text("উত্তর") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .testTag("alarm_math_input_1")
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Question 2
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "২. ${challenge2.questionTextBn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1.2f)
                                )
                                OutlinedTextField(
                                    value = answer2Text,
                                    onValueChange = {
                                        answer2Text = it
                                        errorMessage = null
                                    },
                                    placeholder = { Text("উত্তর") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .testTag("alarm_math_input_2")
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dismiss / Action Buttons
                Button(
                    onClick = {
                        if (!isWipedFaceConfirmed) {
                            errorMessage = "দয়া করে মুখমণ্ডল মর্দন করে সুন্নাহ পালন নিশ্চিত করুন।"
                            return@Button
                        }
                        if (alarm.isMathChallengeEnabled) {
                            val ans1 = parseBengaliOrEnglishNumber(answer1Text)
                            val ans2 = parseBengaliOrEnglishNumber(answer2Text)
                            if (ans1 != challenge1.correctAnswer || ans2 != challenge2.correctAnswer) {
                                errorMessage = "হিসাব সঠিক হয়নি, অনুগ্রহ করে পুনরায় চেষ্টা করুন।"
                                return@Button
                            }
                        }
                        onDismissAlarm()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("alarm_dismiss_success_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("জাগ্রত হয়েছি · অ্যালার্ম বন্ধ করুন", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Accessibility & Emergency Dismiss
                TextButton(
                    onClick = { showEmergencyConfirm = true },
                    modifier = Modifier.testTag("alarm_emergency_dismiss_btn")
                ) {
                    Text(
                        text = "জরুরি বা অ্যাক্সেসিবিলিটি স্কিপ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showEmergencyConfirm) {
        Dialog(onDismissRequest = { showEmergencyConfirm = false }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "অ্যালার্ম সরাসরি বন্ধ করতে চান?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "জরুরি অবস্থা বা সমস্যার ক্ষেত্রে চ্যালেঞ্জ ছাড়াই অ্যালার্ম বন্ধ করা যাবে।",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showEmergencyConfirm = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("না, ফিরে যাই")
                        }
                        Button(
                            onClick = {
                                showEmergencyConfirm = false
                                onDismissAlarm()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("হ্যাঁ, বন্ধ করুন")
                        }
                    }
                }
            }
        }
    }
}

private fun parseBengaliOrEnglishNumber(input: String): Int? {
    val clean = input.trim()
    val englishDigits = clean.map { ch ->
        when (ch) {
            '০' -> '0'
            '১' -> '1'
            '২' -> '2'
            '৩' -> '3'
            '৪' -> '4'
            '৫' -> '5'
            '৬' -> '6'
            '৭' -> '7'
            '৮' -> '8'
            '৯' -> '9'
            else -> ch
        }
    }.joinToString("")
    return englishDigits.toIntOrNull()
}
