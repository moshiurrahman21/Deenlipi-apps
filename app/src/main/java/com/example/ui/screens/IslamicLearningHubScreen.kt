package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.config.BengaliFormat
import com.example.data.AcademyProgressEntity
import com.example.services.AcademyUserStats
import com.example.services.BankQuizQuestion
import com.example.services.IslamicAcademyService
import com.example.services.IslamicQuizBankService
import com.example.services.QuizCategory
import com.example.services.QuizLevel
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.SoftGold
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IslamicLearningHubScreen(
    academyStats: AcademyUserStats,
    academyProgress: List<AcademyProgressEntity>,
    todayDateKey: String,
    onOpenAcademyLesson: (String) -> Unit,
    onOpenFullAcademy: () -> Unit,
    onOpenProphetLifestyle: () -> Unit
) {
    val context = LocalContext.current
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0=Quiz & Revision, 1=Academy Lessons, 2=Seerah & Sunnah
    var progress by remember { mutableStateOf(IslamicQuizBankService.loadProgress(context)) }
    var selectedCategory by remember { mutableStateOf<QuizCategory?>(null) }
    var selectedLevel by remember { mutableStateOf<QuizLevel?>(null) }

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
        sessionFinished = false
    }

    // Full Interactive Quiz Session View (Duolingo-style step-by-step feedback)
    val runningList = activeQuizList
    if (runningList != null) {
        InteractiveBankQuizSession(
            titleBn = activeQuizTitle,
            questions = runningList,
            currentIndex = currentIndex,
            selectedOption = selectedOption,
            sessionScore = sessionScore,
            sessionFinished = sessionFinished,
            onSelectOption = { idx ->
                if (selectedOption == null) {
                    selectedOption = idx
                    val q = runningList[currentIndex]
                    val isCorrect = idx == q.correctIndex
                    if (isCorrect) sessionScore++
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
        val subTabs = listOf("ইসলামিক কুইজ (${BengaliFormat.number(IslamicQuizBankService.allQuestions.size)})", "একাডেমি লেসন", "সীরাত ও সুন্নাহ")
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab,
            edgePadding = 12.dp,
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
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selectedSubTab == idx) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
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
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Daily Goal, Streak & Quick Daily Quiz Hero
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "দৈনিক ইসলামিক জ্ঞান চর্চা",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = SoftGold
                                        )
                                        Text(
                                            text = "১৫টি বিভাগ • ${BengaliFormat.number(IslamicQuizBankService.allQuestions.size)}টি প্রশ্ন • ${BengaliFormat.number(progress.correctIds.size)}টি আয়ত্ত",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                    Surface(
                                        color = SoftGold.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selectedLevel == null,
                                onClick = { selectedLevel = null },
                                label = { Text("সব স্তর") }
                            )
                            QuizLevel.entries.forEach { lvl ->
                                FilterChip(
                                    selected = selectedLevel == lvl,
                                    onClick = { selectedLevel = if (selectedLevel == lvl) null else lvl },
                                    label = { Text(lvl.labelBn.substringBefore(" (")) },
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
                        Card(
                            onClick = {
                                val qs = IslamicQuizBankService.filterQuestions(cat, selectedLevel)
                                startQuizSession(cat.titleBn, qs)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_category_card_${cat.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = cat.titleBn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${BengaliFormat.number(mastered)} / ${BengaliFormat.number(total)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (mastered.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "দ্রষ্টব্য: প্রতিটি প্রশ্নে মূল কুরআন ও হাদিসের সূত্র যুক্ত রয়েছে। চূড়ান্ত আলেম রিভিউ প্যাকেজসহ যাচাইকরণের জন্য প্রস্তুত।",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            1 -> {
                // Academy 12 Units Summary + Direct Lesson Launch
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ইসলামিক নলেজ একাডেমি",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "সম্পন্ন লেসন: ${BengaliFormat.number(academyStats.completedLessonsCount)} • মোট XP: ${BengaliFormat.number(academyStats.totalXp)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Button(onClick = onOpenFullAcademy) {
                                    Text("সব ইউনিট")
                                }
                            }
                        }
                    }
                    items(IslamicAcademyService.units, key = { it.id }) { unit ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(unit.titleBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(unit.subtitleBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                unit.lessons.forEach { lesson ->
                                    val done = academyProgress.any { it.lessonId == lesson.id && it.isCompleted }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                            .clickable { onOpenAcademyLesson(lesson.id) }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(lesson.titleBn, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        Text(
                                            text = if (done) "✓ সম্পন্ন" else "শিখুন →",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // Prophet ﷺ 24-Hour Lifestyle & Seerah embedded entry
                ProphetLifestyleScreen(
                    todayDateKey = todayDateKey,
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
            IconButton(onClick = onExit) {
                Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন")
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
