package com.iqra.deenlipi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.AcademyLesson
import com.iqra.deenlipi.services.AppSoundFeedbackService
import com.iqra.deenlipi.services.IslamicAcademyService
import com.iqra.deenlipi.services.QuizOption
import com.iqra.deenlipi.services.QuizQuestion
import com.iqra.deenlipi.ui.theme.CardWhite
import com.iqra.deenlipi.ui.theme.DangerRed
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.OffWhite
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.QuranArabicFontFamily
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.ui.theme.SupportAmber

private enum class LessonPhase {
    SLIDES,
    QUIZ,
    COMPLETED
}

@Composable
fun InteractiveLessonScreen(
    lesson: AcademyLesson,
    arabicFontStyleId: String = "INDOPAK",
    quizSoundEnabled: Boolean = true,
    quizVoiceEnabled: Boolean = true,
    quizHapticEnabled: Boolean = true,
    taskCompletionSoundEnabled: Boolean = true,
    onLessonCompleted: (scorePercent: Int, xpEarned: Int) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var phase by remember { mutableStateOf(LessonPhase.SLIDES) }
    var currentSlideIndex by remember { mutableIntStateOf(0) }
    var currentQuizIndex by remember { mutableIntStateOf(0) }
    var selectedOptionId by remember { mutableStateOf<String?>(null) }
    var isAnswerChecked by remember { mutableStateOf(false) }
    var correctAnswersCount by remember { mutableIntStateOf(0) }
    var showCompletionDialog by remember { mutableStateOf(false) }
    var finalScorePercent by remember { mutableIntStateOf(100) }
    var finalXpEarned by remember { mutableIntStateOf(lesson.xpReward) }

    val totalSlides = lesson.slides.size
    val totalQuizzes = lesson.quizQuestions.size
    val totalSteps = totalSlides + totalQuizzes

    val currentStepNumber = when (phase) {
        LessonPhase.SLIDES -> currentSlideIndex + 1
        LessonPhase.QUIZ -> totalSlides + currentQuizIndex + 1
        LessonPhase.COMPLETED -> totalSteps
    }
    val progressFraction = (currentStepNumber.toFloat() / totalSteps.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("interactive_lesson_screen")
    ) {
        // --- Top Bar ---
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("lesson_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = lesson.titleBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${BengaliFormat.number(currentStepNumber)} / ${BengaliFormat.number(totalSteps)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .testTag("lesson_progress_bar"),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
            }
        }

        // --- Phase Content ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
        ) {
            when (phase) {
                LessonPhase.SLIDES -> {
                    val slide = lesson.slides.getOrNull(currentSlideIndex)
                    if (slide != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lesson_slide_card"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = slide.titleBn,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    if (!slide.arabicText.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.6f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = com.iqra.deenlipi.services.QuranService.formatArabicForHafeziDisplay(slide.arabicText),
                                                style = com.iqra.deenlipi.ui.theme.arabicTextStyle(
                                                    fontSize = 24.sp,
                                                    lineHeightMultiplier = 1.95f
                                                ),
                                                color = SoftGold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp)
                                                    .testTag("lesson_arabic_text")
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = slide.contentBn,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            lineHeight = 26.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("lesson_slide_content")
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Key Takeaway Card
                                    Surface(
                                        color = PrimaryGreen.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.3f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lesson_takeaway_card")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lightbulb,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = "মূল শিক্ষা",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = slide.keyTakeawayBn,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Citation Card
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lesson_citation_card")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MenuBook,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "দলিল: ${slide.citationBn}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                LessonPhase.QUIZ -> {
                    val question = lesson.quizQuestions.getOrNull(currentQuizIndex)
                    if (question != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_card"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "অনুশীলনী ${BengaliFormat.number(currentQuizIndex + 1)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = question.promptBn,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            lineHeight = 26.sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("quiz_prompt")
                                    )
                                }
                            }

                            // Options List
                            question.options.forEach { option ->
                                val isSelected = selectedOptionId == option.id
                                val isOptionCorrect = option.isCorrect
                                val showCorrection = isAnswerChecked

                                val optionBorderColor = when {
                                    showCorrection && isOptionCorrect -> PrimaryGreen
                                    showCorrection && isSelected && !isOptionCorrect -> DangerRed
                                    isSelected -> PrimaryGreen
                                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                }

                                val optionBgColor = when {
                                    showCorrection && isOptionCorrect -> PrimaryGreen.copy(alpha = 0.12f)
                                    showCorrection && isSelected && !isOptionCorrect -> DangerRed.copy(alpha = 0.12f)
                                    isSelected -> PrimaryGreen.copy(alpha = 0.08f)
                                    else -> MaterialTheme.colorScheme.surface
                                }

                                Surface(
                                    color = optionBgColor,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(if (isSelected || showCorrection) 2.dp else 1.dp, optionBorderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = !isAnswerChecked) {
                                            selectedOptionId = option.id
                                        }
                                        .testTag("quiz_option_${option.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .border(2.dp, optionBorderColor, CircleShape)
                                                .background(if (isSelected) optionBorderColor else Color.Transparent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = CardWhite,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = option.textBn,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            // Feedback card once checked
                            if (isAnswerChecked) {
                                val selectedOpt = question.options.find { it.id == selectedOptionId }
                                val isCorrect = selectedOpt?.isCorrect == true

                                Surface(
                                    color = if (isCorrect) PrimaryGreen.copy(alpha = 0.15f) else SupportAmber.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (isCorrect) PrimaryGreen else SupportAmber),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_feedback_card")
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = if (isCorrect) "মাশাআল্লাহ! সঠিক উত্তর!" else "সঠিক উত্তরটি দেখে নিন:",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCorrect) PrimaryGreen else SupportAmber
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = question.explanationBn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "সূত্র: ${question.citationBn}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                LessonPhase.COMPLETED -> {
                    // Placeholder while dialog is shown
                }
            }
        }

        // --- Bottom Navigation Actions ---
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (phase) {
                    LessonPhase.SLIDES -> {
                        OutlinedButton(
                            onClick = {
                                if (currentSlideIndex > 0) currentSlideIndex--
                            },
                            enabled = currentSlideIndex > 0,
                            modifier = Modifier.testTag("lesson_prev_btn")
                        ) {
                            Icon(Icons.Default.NavigateBefore, contentDescription = null)
                            Text("পূর্ববর্তী")
                        }

                        Button(
                            onClick = {
                                if (currentSlideIndex < totalSlides - 1) {
                                    currentSlideIndex++
                                } else {
                                    if (lesson.quizQuestions.isNotEmpty()) {
                                        phase = LessonPhase.QUIZ
                                        currentQuizIndex = 0
                                        selectedOptionId = null
                                        isAnswerChecked = false
                                    } else {
                                        phase = LessonPhase.COMPLETED
                                        finalScorePercent = 100
                                        finalXpEarned = lesson.xpReward
                                        onLessonCompleted(finalScorePercent, finalXpEarned)
                                        showCompletionDialog = true
                                        AppSoundFeedbackService.playTaskCompletionSound(context, taskCompletionSoundEnabled)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier.testTag("lesson_next_btn")
                        ) {
                            val label = if (currentSlideIndex < totalSlides - 1) "পরবর্তী" else "অনুশীলনী শুরু করুন"
                            Text(label)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.NavigateNext, contentDescription = null)
                        }
                    }

                    LessonPhase.QUIZ -> {
                        if (!isAnswerChecked) {
                            Button(
                                onClick = {
                                    val currentQuestion = lesson.quizQuestions[currentQuizIndex]
                                    val opt = currentQuestion.options.find { it.id == selectedOptionId }
                                    if (opt?.isCorrect == true) {
                                        correctAnswersCount++
                                        AppSoundFeedbackService.playQuizCorrect(
                                            context = context,
                                            soundEnabled = quizSoundEnabled,
                                            hapticEnabled = quizHapticEnabled,
                                            spokenAlhamdulillahEnabled = quizVoiceEnabled
                                        )
                                    } else {
                                        AppSoundFeedbackService.playQuizIncorrect(
                                            context = context,
                                            soundEnabled = quizSoundEnabled,
                                            hapticEnabled = quizHapticEnabled
                                        )
                                    }
                                    isAnswerChecked = true
                                },
                                enabled = selectedOptionId != null,
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_check_btn")
                            ) {
                                Text("উত্তর যাচাই করুন")
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (currentQuizIndex < totalQuizzes - 1) {
                                        currentQuizIndex++
                                        selectedOptionId = null
                                        isAnswerChecked = false
                                    } else {
                                        // Lesson Complete! Calculate score & XP
                                        val score = if (totalQuizzes > 0) {
                                            (correctAnswersCount * 100) / totalQuizzes
                                        } else {
                                            100
                                        }
                                        val xp = if (score >= 80) {
                                            IslamicAcademyService.XP_PER_PERFECT_LESSON
                                        } else {
                                            IslamicAcademyService.XP_PER_STANDARD_LESSON
                                        }
                                        finalScorePercent = score
                                        finalXpEarned = xp
                                        phase = LessonPhase.COMPLETED
                                        onLessonCompleted(score, xp)
                                        showCompletionDialog = true
                                        AppSoundFeedbackService.playTaskCompletionSound(context, taskCompletionSoundEnabled)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_continue_btn")
                            ) {
                                val label = if (currentQuizIndex < totalQuizzes - 1) "পরবর্তী প্রশ্ন" else "ফলাফল দেখুন"
                                Text(label)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.NavigateNext, contentDescription = null)
                            }
                        }
                    }

                    LessonPhase.COMPLETED -> {
                        Button(
                            onClick = onClose,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bottom_lesson_finish_btn")
                        ) {
                            Text("একাডেমিতে ফিরে যান")
                        }
                    }
                }
            }
        }
    }

    // --- Completion Dialog ---
    if (showCompletionDialog) {
        Dialog(onDismissRequest = onClose) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_completion_dialog"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DeepEmerald)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(SoftGold.copy(alpha = 0.2f))
                            .border(2.dp, SoftGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "আলহামদুলিল্লাহ!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = SoftGold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "আপনি '${lesson.titleBn}' পাঠটি সফলভাবে সম্পন্ন করেছেন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OffWhite,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Rewards Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Surface(
                            color = CardWhite.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("lesson_xp_reward_badge")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "নূর XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftGold
                                )
                                Text(
                                    text = "+${BengaliFormat.number(finalXpEarned)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OffWhite
                                )
                            }
                        }

                        Surface(
                            color = CardWhite.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "সঠিকতা",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftGold
                                )
                                Text(
                                    text = "${BengaliFormat.number(finalScorePercent)}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OffWhite
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = {
                            showCompletionDialog = false
                            onClose()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_finish_btn")
                    ) {
                        Text(
                            text = "একাডেমিতে ফিরে যান",
                            color = DeepEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

