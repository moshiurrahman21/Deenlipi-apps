package com.iqra.deenlipi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.AppSoundFeedbackService
import com.iqra.deenlipi.services.IslamicAcademyService
import com.iqra.deenlipi.services.QuizOption
import com.iqra.deenlipi.services.QuizQuestion
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold

@Composable
fun IslamicQuizHubScreen(
    currentStreakDays: Int = 3,
    totalXp: Int = 180,
    academyProgress: List<com.iqra.deenlipi.data.AcademyProgressEntity> = emptyList(),
    completedLessonsCount: Int = 0,
    revisionDueCount: Int = 0,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("islamic_quiz_hub_screen")
    ) {
        IslamicLearningHubScreen(
            academyStats = com.iqra.deenlipi.services.AcademyUserStats(
                totalXp = totalXp,
                completedLessonsCount = completedLessonsCount,
                currentStreakDays = currentStreakDays,
                revisionDueCount = revisionDueCount
            ),
            academyProgress = academyProgress,
            todayDateKey = com.iqra.deenlipi.config.BengaliFormat.todayDateKey(),
            showSubTabs = false,
            initialSubTab = 0,
            onBack = onBack
        )
    }
}

@Composable
private fun LegacyQuizCategoriesDashboardDeprecated(
    currentStreakDays: Int,
    totalXp: Int,
    userHearts: Int,
    onStartCategory: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("islamic_quiz_hub_screen")
    ) {
        // Top Dopamine Status Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "ফিরে যান",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Flame Streak Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, Color(0xFFF59E0B))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${BengaliFormat.number(currentStreakDays)} দিন",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309)
                        )
                    }
                }

                // Hearts Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFEE2E2),
                    border = BorderStroke(1.dp, Color(0xFFEF4444))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = BengaliFormat.number(userHearts),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF991B1B)
                        )
                    }
                }

                // XP Level Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(1.dp, SoftGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⚡", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${BengaliFormat.number(totalXp)} XP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftGold
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))

                // Hero Daily Challenge Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepEmerald),
                    border = BorderStroke(1.5.dp, SoftGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartCategory("daily_challenge") }
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SoftGold.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔥", fontSize = 28.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SoftGold,
                                modifier = Modifier.padding(bottom = 4.dp)
                            ) {
                                Text(
                                    text = "আজকের দৈনিক চ্যালেঞ্জ",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepEmerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "ধারাবাহিকতা বজায় রাখুন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "৫টি গুরুত্বপূর্ণ প্রশ্ন · বোনাস +৫০ XP",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }

                        Button(
                            onClick = { onStartCategory("daily_challenge") },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = DeepEmerald)
                        ) {
                            Text("শুরু", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "বিষয়ভিত্তিক ইসলামিক কুইজ",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            val categories = listOf(
                QuizCategoryItem("aqeedah", "ঈমান ও তাওহীদ", "আল্লাহর একত্ববাদ ও মূল আকীদা", "🕋", 15),
                QuizCategoryItem("salah", "নামাজ ও তাহারাত", "সালাতের আহকাম, ওয়াক্ত ও পবিত্রতা", "🕌", 18),
                QuizCategoryItem("quran", "পবিত্র কুরআন", "সূরার সংখ্যা, আয়াত ও কুরআন বিজ্ঞান", "📖", 20),
                QuizCategoryItem("prophets", "নবীদের জীবনগাথা", "২৫ জন নবীর শিক্ষা ও মুজিযা", "📜", 25),
                QuizCategoryItem("ramadan", "সিয়াম ও রমাদান", "রোজার বিধান, তারাবীহ ও লাইলাতুল কদর", "🌙", 12),
                QuizCategoryItem("dua_sunnah", "দু'আ ও নিত্য আমল", "প্রতিদিনের মাসনূন দু'আ ও সুন্নাত", "🤲", 16)
            )

            items(categories) { cat ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartCategory(cat.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrimaryGreen.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat.icon, fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cat.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = cat.subtitle,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "শুরু করুন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DuolingoQuizPlayer(
    categoryTitle: String,
    questions: List<QuizQuestion>,
    userHearts: Int,
    onHeartLost: () -> Unit,
    onXpEarned: (Int) -> Unit,
    onStreakIncrement: () -> Unit,
    onFinishQuiz: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionId by remember { mutableStateOf<String?>(null) }
    var isAnswerChecked by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    var showVictoryDialog by remember { mutableStateOf(false) }

    val currentQ = questions.getOrNull(currentIndex)
    val progress = if (questions.isNotEmpty()) (currentIndex + 1).toFloat() / questions.size else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Duolingo Progress & Hearts Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "বন্ধ করুন")
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Smooth Progress Bar
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = PrimaryGreen.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Heart Counter
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = BengaliFormat.number(userHearts),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626),
                        fontSize = 14.sp
                    )
                }
            }
        }

        if (currentQ != null) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "প্রশ্ন ${BengaliFormat.number(currentIndex + 1)} / ${BengaliFormat.number(questions.size)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = currentQ.promptBn,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 28.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // 4 Duolingo 3D Choice Buttons
                items(currentQ.options) { option ->
                    val isSelected = selectedOptionId == option.id
                    val isCorrect = option.isCorrect

                    val btnColor = when {
                        isAnswerChecked && isCorrect -> Color(0xFFDCFCE7)
                        isAnswerChecked && isSelected && !isCorrect -> Color(0xFFFEE2E2)
                        isSelected -> PrimaryGreen.copy(alpha = 0.12f)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    val borderColor = when {
                        isAnswerChecked && isCorrect -> Color(0xFF22C55E)
                        isAnswerChecked && isSelected && !isCorrect -> Color(0xFFEF4444)
                        isSelected -> PrimaryGreen
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = btnColor),
                        border = BorderStroke(if (isSelected || isAnswerChecked) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable(enabled = !isAnswerChecked) {
                                selectedOptionId = option.id
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.textBn,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            if (isAnswerChecked && isCorrect) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF15803D),
                                    modifier = Modifier.size(24.dp)
                                )
                            } else if (isAnswerChecked && isSelected && !isCorrect) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = Color(0xFFB91C1C),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            // Bottom Dopamine Action & Feedback Banner
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (isAnswerChecked) {
                        val isCorrect = currentQ.options.find { it.id == selectedOptionId }?.isCorrect == true
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isCorrect) "🎉" else "💡", fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isCorrect) "আলহামদুলিল্লাহ! সঠিক উত্তর!" else "সঠিক উত্তরটি লক্ষ্য করুন:",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) Color(0xFF15803D) else Color(0xFFB91C1C)
                                )
                                Text(
                                    text = currentQ.explanationBn,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (currentIndex < questions.size - 1) {
                                    currentIndex++
                                    selectedOptionId = null
                                    isAnswerChecked = false
                                } else {
                                    showVictoryDialog = true
                                    onXpEarned(correctCount * 10 + 25)
                                    onStreakIncrement()
                                    AppSoundFeedbackService.playTaskCompletionSound(context, true)
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (currentQ.options.find { it.id == selectedOptionId }?.isCorrect == true) PrimaryGreen else Color(0xFF475569)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text(
                                text = if (currentIndex < questions.size - 1) "পরবর্তী প্রশ্ন" else "ফলাফল দেখুন 🌟",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                if (selectedOptionId != null) {
                                    isAnswerChecked = true
                                    val isCorrect = currentQ.options.find { it.id == selectedOptionId }?.isCorrect == true
                                    if (isCorrect) {
                                        correctCount++
                                        AppSoundFeedbackService.playQuizCorrect(context, soundEnabled = true, hapticEnabled = true)
                                    } else {
                                        onHeartLost()
                                        AppSoundFeedbackService.playQuizIncorrect(context, soundEnabled = true, hapticEnabled = true)
                                    }
                                }
                            },
                            enabled = selectedOptionId != null,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text("যাচাই করুন", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Celebration Victory Dialog
    if (showVictoryDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = onFinishQuiz) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.dp, SoftGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🌟 🎉 🌟", fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "মাশাআল্লাহ! কুইজ সম্পন্ন!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "সঠিক হয়েছে: ${BengaliFormat.number(correctCount)} / ${BengaliFormat.number(questions.size)}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("বোনাস অর্জন", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                            Text("+${BengaliFormat.number(correctCount * 10 + 25)} XP ⚡", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SoftGold)
                            Text("🔥 ধারাবাহিকতা রক্ষা হয়েছে", fontSize = 12.sp, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onFinishQuiz,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("আলহামদুলিল্লাহ (পরবর্তী লেভেল)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class QuizCategoryItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: String,
    val count: Int
)

private fun getCategoryTitle(catId: String): String {
    return when (catId) {
        "daily_challenge" -> "আজকের দৈনিক চ্যালেঞ্জ"
        "aqeedah" -> "ঈমান ও তাওহীদ"
        "salah" -> "নামাজ ও তাহারাত"
        "quran" -> "পবিত্র কুরআন"
        "prophets" -> "নবীদের জীবনগাথা"
        "ramadan" -> "সিয়াম ও রমাদান"
        else -> "দু'আ ও নিত্য আমল"
    }
}

private fun getQuestionsForCategory(catId: String): List<QuizQuestion> {
    // Collect from IslamicAcademyService authentic question pool
    val allUnits = IslamicAcademyService.units
    val pool = allUnits.flatMap { it.lessons }.flatMap { it.quizQuestions }
    return if (pool.size >= 5) {
        val seed = catId.hashCode()
        pool.shuffled(java.util.Random(seed.toLong())).take(5)
    } else {
        listOf(
            QuizQuestion(
                id = "sample_1",
                promptBn = "পবিত্র কুরআনে মোট কতটি সূরা রয়েছে?",
                options = listOf(
                    QuizOption("opt_1", "১১৪টি", true),
                    QuizOption("opt_2", "১১২টি", false),
                    QuizOption("opt_3", "১১০টি", false),
                    QuizOption("opt_4", "১১৬টি", false)
                ),
                explanationBn = "পবিত্র কুরআনে মোট ১১৪টি সূরা রয়েছে। প্রথম সূরা ফাতিহা এবং শেষ সূরা নাস।",
                citationBn = "আল-কুরআন"
            ),
            QuizQuestion(
                id = "sample_2",
                promptBn = "ইসলামের দ্বিতীয় স্তম্ভ কোনটি?",
                options = listOf(
                    QuizOption("opt_1", "নামাজ (সালাত)", true),
                    QuizOption("opt_2", "রোজা (সিয়াম)", false),
                    QuizOption("opt_3", "যাকাত", false),
                    QuizOption("opt_4", "হজ", false)
                ),
                explanationBn = "ইসলামের পাঁচটি স্তম্ভের মধ্যে তাওহীদের সাক্ষ্যের পর দ্বিতীয় স্তম্ভ হলো পাঁচ ওয়াক্ত নামাজ প্রতিষ্ঠা করা।",
                citationBn = "সহীহ বুখারী: ৮"
            )
        )
    }
}
