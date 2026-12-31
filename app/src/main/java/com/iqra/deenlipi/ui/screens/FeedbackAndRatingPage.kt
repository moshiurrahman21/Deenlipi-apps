package com.iqra.deenlipi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iqra.deenlipi.config.AppConfig
import com.iqra.deenlipi.services.FeedbackAndRatingService
import com.iqra.deenlipi.services.FeedbackCategory
import com.iqra.deenlipi.services.FeedbackRoute
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold

/**
 * Full-screen interactive Feedback & Rating Page (Google Play policy compliant, no review gating):
 * - Asks the user how Deenlipi feels, whether they found any bug/error, or want new features/updates.
 * - After choosing ANY star, the public Play Store rating option is always shown.
 * - A private email form (iqrauserhelp@gmail.com) is always available for bugs/feature ideas.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FeedbackAndRatingPage(
    isPeriodicPrompt: Boolean = false,
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit = {},
    onOpenPlayStoreOverride: (() -> Unit)? = null,
    onSendEmailOverride: ((FeedbackCategory, Int, String) -> Unit)? = null
) {
    val context = LocalContext.current
    var selectedStars by remember { mutableIntStateOf(0) }
    var forcePrivateForm by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(FeedbackCategory.BUG) }
    var feedbackMessage by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val activeRoute: FeedbackRoute? = when {
        forcePrivateForm -> FeedbackRoute.PRIVATE_EMAIL
        selectedStars in 1..5 -> FeedbackAndRatingService.determineRoutingOutcome(selectedStars)
        else -> null
    }
    // Google Play policy compliant (no review gating): once ANY star is chosen, the public
    // Play Store rating option is always offered, and the private feedback form is always
    // reachable. Star value only changes which card is shown first, never hides Play Store.
    val showPlayStoreCard = selectedStars in 1..5
    val showPrivateForm = forcePrivateForm || activeRoute == FeedbackRoute.PRIVATE_EMAIL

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
                .imePadding()
                .testTag("feedback_rating_page"),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = "মতামত, ভুল রিপোর্ট ও রেটিং",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "আপনার পরামর্শে দ্বীনলিপি আরও সুন্দর হবে",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("feedback_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
                        }
                    },
                    actions = {
                        if (isPeriodicPrompt) {
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("feedback_later_btn")
                            ) {
                                Text("পরে")
                            }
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
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Greeting Banner
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(DeepEmerald, PrimaryGreen)),
                                RoundedCornerShape(22.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(SoftGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = SoftGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "দ্বীনলিপি অ্যাপটি আপনার কেমন লাগছে?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "অ্যাপে কোনো ভুল-ভ্রান্তি চোখে পড়েছে কিনা, কোনো ফিচার বা আপডেট চান কিনা — নিঃসংকোচে জানান।",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                // Step 1: Interactive 5-Star Rating Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "স্টার দিয়ে আপনার অভিজ্ঞতা জানান",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (star in 1..5) {
                                val filled = star <= selectedStars
                                IconButton(
                                    onClick = {
                                        selectedStars = star
                                        forcePrivateForm = false
                                        validationError = null
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("feedback_star_$star")
                                ) {
                                    Icon(
                                        imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = "$star স্টার",
                                        tint = if (filled) Color(0xFFE6A700) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }
                        }

                        val starMeaningBn = when (selectedStars) {
                            5 -> "আলহামদুলিল্লাহ! খুবই ভালো লেগেছে"
                            4 -> "ভালো লেগেছে"
                            3 -> "মোটামুটি — আরও উন্নত করা যায়"
                            2 -> "কিছু সমস্যা আছে"
                            1 -> "ভালো লাগেনি — সমাধান চাই"
                            else -> "যেকোনো একটি স্টারে ট্যাপ করুন অথবা সরাসরি ভুল/পরামর্শ জানান"
                        }
                        Text(
                            text = starMeaningBn,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedStars >= 4) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selectedStars > 0) FontWeight.SemiBold else FontWeight.Normal,
                            textAlign = TextAlign.Center
                        )

                        // Direct shortcut for reporting a bug or requesting a feature without rating first
                        if (activeRoute == null) {
                            OutlinedButton(
                                onClick = {
                                    forcePrivateForm = true
                                    selectedCategory = FeedbackCategory.BUG
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("feedback_direct_report_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BugReport,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("অ্যাপের ভুল, সমস্যা বা নতুন ফিচার জানাতে চাই")
                            }
                        }
                    }
                }

                // Step 2A: Positive 4-5 Star Path -> Direct Play Store Rating & Review
                AnimatedVisibility(visible = showPlayStoreCard) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ),
                        border = BorderStroke(1.2.dp, PrimaryGreen.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("feedback_playstore_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (selectedStars >= 4) "জাযাকাল্লাহু খাইরান!" else "আপনার মতামতের জন্য ধন্যবাদ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                            Text(
                                text = "প্লে স্টোরে আপনার সৎ রেটিং ও রিভিউ অন্যদের সিদ্ধান্ত নিতে এবং আমাদের অ্যাপটি আরও উন্নত করতে সাহায্য করবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                            Button(
                                onClick = {
                                    if (onOpenPlayStoreOverride != null) {
                                        FeedbackAndRatingService.markPlayStoreRatingOpened(context)
                                        onOpenPlayStoreOverride()
                                    } else {
                                        FeedbackAndRatingService.openPlayStoreForRating(context)
                                    }
                                    onShowToast("প্লে স্টোরে নিয়ে যাওয়া হচ্ছে — জাযাকাল্লাহু খাইরান!")
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("feedback_go_playstore_btn")
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = SoftGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "প্লে স্টোরে রেটিং ও রিভিউ দিন",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(
                                onClick = {
                                    forcePrivateForm = true
                                    selectedCategory = FeedbackCategory.FEATURE
                                },
                                modifier = Modifier.testTag("feedback_switch_to_email_btn")
                            ) {
                                Text(
                                    text = "কোনো নতুন ফিচার বা আপডেট পরামর্শও জানাতে চাই →",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                // Step 2B: 1-3 Stars or Bug/Feature Report -> Private Direct Email to Developer (NEVER Play Store!)
                AnimatedVisibility(visible = showPrivateForm) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("feedback_private_form")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Email,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "সরাসরি ডেভেলপারকে জানান",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "আপনার বার্তা সরাসরি ${AppConfig.SUPPORT_EMAIL} এ পৌঁছাবে",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Text(
                                text = "বিষয় নির্বাচন করুন:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FeedbackCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat.labelBn, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PrimaryGreen,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("feedback_cat_${cat.id}")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = feedbackMessage,
                                onValueChange = {
                                    feedbackMessage = it
                                    validationError = null
                                },
                                label = { Text("বিস্তারিত লিখুন") },
                                placeholder = {
                                    Text("কোন অংশে ভুল বা সমস্যা হয়েছে, কেন ভালো লাগেনি, অথবা কোন নতুন ফিচার ও আপডেট চান — এখানে লিখুন...")
                                },
                                minLines = 4,
                                maxLines = 8,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("feedback_message_input")
                            )

                            if (!validationError.isNullOrBlank()) {
                                Text(
                                    text = validationError!!,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Button(
                                onClick = {
                                    val clean = feedbackMessage.trim()
                                    if (clean.length < 4) {
                                        validationError = "অনুগ্রহ করে সংক্ষেপে আপনার মতামত বা সমস্যাটি লিখুন।"
                                        return@Button
                                    }
                                    if (onSendEmailOverride != null) {
                                        FeedbackAndRatingService.markPrivateFeedbackSubmitted(context)
                                        onSendEmailOverride(selectedCategory, selectedStars, clean)
                                        onShowToast("আপনার মতামত ইমেইলে প্রস্তুত হয়েছে — জাযাকাল্লাহু খাইরান!")
                                    } else {
                                        val openedMail = FeedbackAndRatingService.sendPrivateFeedbackEmail(
                                            context = context,
                                            category = selectedCategory,
                                            ratingStars = selectedStars,
                                            message = clean
                                        )
                                        if (openedMail) {
                                            onShowToast("ইমেইল অ্যাপে আপনার বার্তা প্রস্তুত হয়েছে — পাঠিয়ে দিন!")
                                        } else {
                                            onShowToast("ইমেইল অ্যাপ পাওয়া যায়নি; বার্তাটি ক্লিপবোর্ডে কপি হয়েছে (${AppConfig.SUPPORT_EMAIL})")
                                        }
                                    }
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("feedback_send_email_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ইমেইলে ডেভেলপারকে পাঠান",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
