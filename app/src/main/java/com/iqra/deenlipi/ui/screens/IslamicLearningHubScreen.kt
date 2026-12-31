package com.iqra.deenlipi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AcademyProgressEntity
import com.iqra.deenlipi.services.AcademyUserStats
import com.iqra.deenlipi.services.AppSoundFeedbackService
import com.iqra.deenlipi.services.BankQuizQuestion
import com.iqra.deenlipi.services.IslamicQuizBankService
import com.iqra.deenlipi.services.QuizCategory
import com.iqra.deenlipi.services.QuizLevel
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.SoftGold
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun IslamicLearningHubScreen(
    academyStats: AcademyUserStats,
    academyProgress: List<AcademyProgressEntity>,
    todayDateKey: String,
    onOpenAcademyLesson: (String) -> Unit = {},
    onOpenFullAcademy: () -> Unit = {},
    onOpenProphetLifestyle: () -> Unit = {},
    initialSubTab: Int = 0,
    showSubTabs: Boolean = true,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var selectedSubTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab.coerceIn(0, 2)) }
    var progress by remember { mutableStateOf(IslamicQuizBankService.loadProgress(context)) }
    var selectedCategory by remember { mutableStateOf<QuizCategory?>(null) }
    var selectedLevel by remember { mutableStateOf<QuizLevel?>(null) }
    var sessionHearts by remember { mutableIntStateOf(5) }
    var sessionXpEarned by remember { mutableIntStateOf(0) }
    var isQuizSoundEnabled by remember { mutableStateOf(AppSoundFeedbackService.isQuizSoundEnabled(context)) }

    // Active interactive Quiz session state
    var activeQuizList by remember { mutableStateOf<List<BankQuizQuestion>?>(null) }
    var activeQuizTitle by remember { mutableStateOf("") }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var sessionScore by remember { mutableIntStateOf(0) }
    var sessionFinished by remember { mutableStateOf(false) }

    val dayOfYear = remember { Calendar.getInstance(BengaliFormat.dhakaTimeZone).get(Calendar.DAY_OF_YEAR) }

    fun startQuizSession(title: String, questions: List<BankQuizQuestion>) {
        if (questions.isEmpty()) return
        activeQuizTitle = title
        activeQuizList = questions
        currentIndex = 0
        selectedOption = null
        sessionScore = 0
        sessionHearts = 5
        sessionFinished = false
    }

    // Full Interactive Quiz Session View (Unified Duolingo-style step-by-step feedback)
    val runningList = activeQuizList
    if (runningList != null) {
        InteractiveBankQuizSession(
            titleBn = activeQuizTitle,
            questions = runningList,
            currentIndex = currentIndex,
            selectedOption = selectedOption,
            sessionScore = sessionScore,
            sessionFinished = sessionFinished,
            isSoundEnabled = isQuizSoundEnabled,
            onToggleSound = {
                val next = !isQuizSoundEnabled
                isQuizSoundEnabled = next
                AppSoundFeedbackService.setQuizSoundEnabled(context, next)
            },
            onSelectOption = { idx ->
                if (selectedOption == null) {
                    selectedOption = idx
                    val q = runningList[currentIndex]
                    val isCorrect = idx == q.correctIndex
                    if (isCorrect) {
                        sessionScore++
                        sessionXpEarned += 15
                        AppSoundFeedbackService.playQuizCorrect(
                            context = context,
                            soundEnabled = isQuizSoundEnabled,
                            spokenAlhamdulillahEnabled = isQuizSoundEnabled
                        )
                    } else {
                        if (sessionHearts > 0) sessionHearts--
                        AppSoundFeedbackService.playQuizIncorrect(
                            context = context,
                            soundEnabled = isQuizSoundEnabled
                        )
                    }
                    progress = IslamicQuizBankService.recordAnswer(context, q.id, isCorrect)
                }
            },
            onNext = {
                if (currentIndex + 1 < runningList.size) {
                    currentIndex++
                    selectedOption = null
                } else {
                    sessionFinished = true
                }
            },
            onRestart = {
                currentIndex = 0
                selectedOption = null
                sessionScore = 0
                sessionHearts = 5
                sessionFinished = false
            },
            onExit = { activeQuizList = null }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("islamic_learning_hub_screen")
    ) {
        if (onBack != null) {
            TopAppBar(
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        text = "ইসলামিক কুইজ ও জ্ঞান হাব",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val next = !isQuizSoundEnabled
                            isQuizSoundEnabled = next
                            AppSoundFeedbackService.setQuizSoundEnabled(context, next)
                        },
                        modifier = Modifier.testTag("quiz_sound_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isQuizSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = if (isQuizSoundEnabled) "সাউন্ড চালু" else "সাউন্ড বন্ধ",
                            tint = if (isQuizSoundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }

        if (showSubTabs) {
            val subTabs = listOf(
                "কুইজ হাব (${BengaliFormat.number(IslamicQuizBankService.allQuestions.size)})",
                "নবীদের সিলসিলা",
                "সীরাত ও সুন্নাহ"
            )
            TabRow(
                selectedTabIndex = selectedSubTab.coerceIn(0, subTabs.size - 1),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                subTabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedSubTab == idx,
                        onClick = { selectedSubTab = idx },
                        modifier = Modifier.testTag("learning_subtab_$idx"),
                        text = {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (selectedSubTab == idx) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }

        when (selectedSubTab) {
            0 -> {
                val filteredQuestions = remember(selectedCategory, selectedLevel) {
                    IslamicQuizBankService.filterQuestions(selectedCategory, selectedLevel)
                }
                val revisionQuestions = remember(progress) {
                    IslamicQuizBankService.getRevisionQuestions(context)
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("quiz_hub_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Unified Duolingo-Style Daily Goal, Streak, XP & Quick Daily Quiz Hero
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = DeepEmerald),
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = SoftGold.copy(alpha = 0.22f),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.EmojiEvents,
                                                    contentDescription = null,
                                                    tint = SoftGold,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = "দৈনিক ইসলামিক কুইজ",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = SoftGold
                                            )
                                            Text(
                                                text = "${BengaliFormat.number(IslamicQuizBankService.allQuestions.size)} প্রশ্ন • ${BengaliFormat.number(progress.correctIds.size)} আয়ত্ত",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = SoftGold.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Star, contentDescription = null, tint = SoftGold, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "${BengaliFormat.number(academyStats.totalXp + sessionXpEarned)} XP",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SoftGold
                                                )
                                            }
                                        }
                                        Surface(
                                            color = SoftGold.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = SoftGold, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "${BengaliFormat.number(progress.streakDays)} দিন",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SoftGold
                                                )
                                            }
                                        }
                                    }
                                }

                                // Daily Learning Goal Bar
                                val goalPct = (progress.todayAnsweredCount.toFloat() / progress.dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "আজকের লক্ষ্য: ${BengaliFormat.number(progress.todayAnsweredCount)} / ${BengaliFormat.number(progress.dailyGoal)} প্রশ্ন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    LinearProgressIndicator(
                                        progress = { goalPct },
                                        color = SoftGold,
                                        trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            startQuizSession("আজকের দৈনিক কুইজ", IslamicQuizBankService.getDailyQuiz(dayOfYear, 5))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = DeepEmerald),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("start_daily_quiz_btn")
                                    ) {
                                        Text("দৈনিক কুইজ শুরু", fontWeight = FontWeight.Bold)
                                    }
                                    if (revisionQuestions.isNotEmpty()) {
                                        OutlinedButton(
                                            onClick = {
                                                startQuizSession("ভুল উত্তর রিভিশন কুইজ", revisionQuestions)
                                            },
                                            border = BorderStroke(1.dp, SoftGold),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.testTag("start_revision_quiz_btn")
                                        ) {
                                            Text(
                                                text = "রিভিশন (${BengaliFormat.number(revisionQuestions.size)})",
                                                color = SoftGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Difficulty Level Filter
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedLevel == null,
                                onClick = { selectedLevel = null },
                                label = { Text("সব স্তর", maxLines = 1, softWrap = false) }
                            )
                            QuizLevel.entries.forEach { lvl ->
                                FilterChip(
                                    selected = selectedLevel == lvl,
                                    onClick = { selectedLevel = if (selectedLevel == lvl) null else lvl },
                                    label = { Text(lvl.labelBn.substringBefore(" ("), maxLines = 1, softWrap = false) },
                                    modifier = Modifier.testTag("quiz_level_${lvl.id}")
                                )
                            }
                        }
                    }

                    // 3. Start Filtered Quiz CTA
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedCategory?.titleBn ?: "সকল বিভাগের প্রশ্নব্যাংক",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${BengaliFormat.number(filteredQuestions.size)}টি প্রশ্ন প্রস্তুত",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = {
                                        startQuizSession(
                                            selectedCategory?.titleBn ?: "পূর্ণাঙ্গ ইসলামিক কুইজ",
                                            filteredQuestions.take(10)
                                        )
                                    },
                                    enabled = filteredQuestions.isNotEmpty(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("start_filtered_quiz_btn")
                                ) {
                                    Text("কুইজ দিন →")
                                }
                            }
                        }
                    }

                    // 4. All 15 Topic-wise Progress Cards
                    item {
                        Text(
                            text = "১৫টি বিষয়ভিত্তিক অগ্রগতি",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    items(QuizCategory.entries, key = { it.id }) { cat ->
                        val (mastered, total) = IslamicQuizBankService.categoryProgress(cat, progress)
                        val isSelected = selectedCategory == cat
                        val progressFraction = (mastered.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val progressPct = (progressFraction * 100).toInt()
                        val (catIcon, catColor) = quizCategoryVisual(cat, MaterialTheme.colorScheme.primary)

                        Card(
                            onClick = {
                                val qs = IslamicQuizBankService.filterQuestions(cat, selectedLevel)
                                startQuizSession(cat.titleBn, qs)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) catColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_category_card_${cat.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = catColor.copy(alpha = 0.14f),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = catIcon,
                                            contentDescription = null,
                                            tint = catColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = cat.titleBn,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(99.dp),
                                            color = catColor.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = "${BengaliFormat.number(mastered)}/${BengaliFormat.number(total)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = catColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        LinearProgressIndicator(
                                            progress = { progressFraction },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = catColor,
                                            trackColor = catColor.copy(alpha = 0.15f)
                                        )
                                        Text(
                                            text = "${BengaliFormat.number(progressPct)}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "শুরু করুন",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "প্রতিটি প্রশ্নে পবিত্র কুরআন ও সহীহ হাদিসের নির্ভরযোগ্য সূত্র যুক্ত রয়েছে।",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            1 -> {
                ProphetsGenealogyScreen(
                    showTopBar = false,
                    onStartProphetQuiz = {
                        val qs = IslamicQuizBankService.filterQuestions(QuizCategory.PROPHETS, null)
                        selectedSubTab = 0
                        startQuizSession(QuizCategory.PROPHETS.titleBn, qs)
                    },
                    onBack = { selectedSubTab = 0 }
                )
            }

            else -> {
                // Prophet ﷺ 24-Hour Lifestyle & Seerah embedded entry (no duplicate inner TopAppBar)
                ProphetLifestyleScreen(
                    todayDateKey = todayDateKey,
                    showTopBar = false,
                    onBack = { selectedSubTab = 0 }
                )
            }
        }
    }
}

@Composable
private fun InteractiveBankQuizSession(
    titleBn: String,
    questions: List<BankQuizQuestion>,
    currentIndex: Int,
    selectedOption: Int?,
    sessionScore: Int,
    sessionFinished: Boolean,
    isSoundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .testTag("quiz_session_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(titleBn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "প্রশ্ন ${BengaliFormat.number(currentIndex + 1)} / ${BengaliFormat.number(questions.size)} • স্কোর: ${BengaliFormat.number(sessionScore)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("quiz_session_sound_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (isSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = if (isSoundEnabled) "কুইজ সাউন্ড বন্ধ করুন" else "কুইজ সাউন্ড চালু করুন",
                        tint = if (isSoundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন")
                }
            }
        }

        if (sessionFinished) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DeepEmerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SoftGold, modifier = Modifier.size(44.dp))
                    Text("মাশাআল্লাহ! কুইজ সম্পন্ন হয়েছে", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SoftGold)
                    Text(
                        text = "আপনার স্কোর: ${BengaliFormat.number(sessionScore)} / ${BengaliFormat.number(questions.size)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "ভুল উত্তরগুলো স্বয়ংক্রিয়ভাবে রিভিশন তালিকায় সংরক্ষিত হয়েছে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onRestart, modifier = Modifier.weight(1f)) { Text("আবার খেলুন") }
                OutlinedButton(onClick = onExit, modifier = Modifier.weight(1f)) { Text("ফিরে যান") }
            }
            return
        }

        val q = questions[currentIndex]
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        androidx.compose.runtime.LaunchedEffect(currentIndex, selectedOption) {
            if (selectedOption != null) {
                listState.animateScrollToItem(1)
            } else {
                listState.scrollToItem(0)
            }
        }
        LinearProgressIndicator(
            progress = { ((currentIndex + 1).toFloat() / questions.size).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .testTag("quiz_session_list"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${q.category.titleBn} • ${q.level.labelBn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = q.questionBn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        q.optionsBn.forEachIndexed { idx, opt ->
                            val bg = when {
                                selectedOption == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                idx == q.correctIndex -> MaterialTheme.colorScheme.primaryContainer
                                idx == selectedOption -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            }
                            Surface(
                                onClick = { onSelectOption(idx) },
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedOption != null && idx == q.correctIndex) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_opt_$idx")
                            ) {
                                Text(
                                    text = "${BengaliFormat.number(idx + 1)}. $opt",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (selectedOption != null) {
                val isCorrect = selectedOption == q.correctIndex
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCorrect) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isCorrect) "✓ মাশাআল্লাহ! সঠিক উত্তর" else "✗ ভুল উত্তর — রিভিশনে সংরক্ষিত হয়েছে",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = q.explanationBn, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "সূত্র: ${q.referenceBn}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(
                                onClick = onNext,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_btn")
                            ) {
                                Text(if (currentIndex + 1 < questions.size) "পরবর্তী প্রশ্ন →" else "ফলাফল দেখুন →")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun quizCategoryVisual(cat: QuizCategory, defaultPrimary: Color): Pair<ImageVector, Color> = when (cat) {
    QuizCategory.QURAN -> Icons.AutoMirrored.Filled.MenuBook to defaultPrimary
    QuizCategory.HADITH -> Icons.Default.MenuBook to Color(0xFF0F766E)
    QuizCategory.PROPHETS -> Icons.Default.Star to Color(0xFFB45309)
    QuizCategory.SEERAH -> Icons.Default.AutoAwesome to defaultPrimary
    QuizCategory.SAHABA -> Icons.Default.History to Color(0xFF0369A1)
    QuizCategory.SALAH_PURITY -> Icons.Default.Schedule to Color(0xFF047857)
    QuizCategory.FASTING_RAMADAN -> Icons.Default.NightsStay to Color(0xFF4F46E5)
    QuizCategory.ZAKAT_SADAQAH -> Icons.Default.Favorite to Color(0xFFBE123C)
    QuizCategory.DUA_DHIKR -> Icons.Default.AutoAwesome to Color(0xFF7C3AED)
    QuizCategory.ISLAMIC_HISTORY -> Icons.Default.History to Color(0xFF92400E)
    QuizCategory.AQEEDAH -> Icons.Default.Verified to defaultPrimary
    QuizCategory.DAILY_SUNNAH -> Icons.Default.WbSunny to Color(0xFFD97706)
    QuizCategory.FIVE_PILLARS -> Icons.Default.Shield to Color(0xFF0F766E)
    QuizCategory.HALAL_HARAM -> Icons.Default.CheckCircle to Color(0xFF0369A1)
    QuizCategory.KIDS_BEGINNERS -> Icons.Default.School to Color(0xFF059669)
}
