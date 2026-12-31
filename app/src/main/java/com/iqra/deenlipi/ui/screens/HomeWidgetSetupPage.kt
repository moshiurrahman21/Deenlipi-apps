package com.iqra.deenlipi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.data.AppSettingsEntity
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SoftGold
import com.iqra.deenlipi.widget.DeenlipiHomeWidgetProvider
import com.iqra.deenlipi.widget.DeenlipiWidgetSnapshot
import com.iqra.deenlipi.widget.DeenlipiWidgetStyle
import com.iqra.deenlipi.widget.WidgetPinResult

/**
 * Dedicated full-screen interactive Home Screen Widget Setup & Live Preview page:
 * - Shows a faithful live preview of the actual Deenlipi Android home screen widget.
 * - Offers a 1-tap "হোম স্ক্রিনে উইজেট যুক্ত করুন" button using Android's native
 *   AppWidgetManager.requestPinAppWidget() API (Android 8.0+), plus instant refresh
 *   and a friendly 3-step manual fallback guide for launchers that restrict pinning.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeWidgetSetupPage(
    settings: AppSettingsEntity,
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit = {},
    onPinWidgetOverride: (() -> WidgetPinResult)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var activeWidgetCount by remember {
        mutableIntStateOf(DeenlipiHomeWidgetProvider.getActiveWidgetCount(context))
    }
    var selectedStyle by remember {
        mutableStateOf(DeenlipiHomeWidgetProvider.getSavedWidgetStyle(context))
    }
    var statusBannerText by remember { mutableStateOf<String?>(null) }
    var statusBannerIsSuccess by remember { mutableStateOf(true) }
    var nowTickMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1000L)
            nowTickMillis = System.currentTimeMillis()
        }
    }

    val snapshot = remember(settings, nowTickMillis) {
        DeenlipiHomeWidgetProvider.buildSnapshot(settings, nowTickMillis)
    }

    // Re-check active widget count whenever the user returns from the Android launcher pin dialog
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                activeWidgetCount = DeenlipiHomeWidgetProvider.getActiveWidgetCount(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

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
                .testTag("home_widget_setup_page"),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Widgets,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "হোম স্ক্রিন উইজেট",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "ফোনের হোম স্ক্রিনেই ওয়াক্ত, তারিখ ও শর্টকাট",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("widget_setup_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "ফিরে যান")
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
                // Status Pill
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (activeWidgetCount > 0) {
                        PrimaryGreen.copy(alpha = 0.12f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (activeWidgetCount > 0) PrimaryGreen.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("widget_active_status_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (activeWidgetCount > 0) Icons.Filled.CheckCircle else Icons.Filled.Widgets,
                            contentDescription = null,
                            tint = if (activeWidgetCount > 0) PrimaryGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (activeWidgetCount > 0) {
                                "হোম স্ক্রিনে দ্বীনলিপি উইজেট যুক্ত আছে (${BengaliFormat.number(activeWidgetCount)}টি)"
                            } else {
                                "ফোনের হোম স্ক্রিনে এখনো উইজেট যুক্ত করা হয়নি"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Clean 4-Style Theme Selector + Live Visual Preview
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "উইজেট স্টাইল বাছুন",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DeenlipiWidgetStyle.entries.forEach { style ->
                            val isSelected = selectedStyle == style
                            val chipColors = when (style) {
                                DeenlipiWidgetStyle.EMERALD_ROYAL -> Color(0xFF0B4D40) to SoftGold
                                DeenlipiWidgetStyle.IVORY_MINIMAL -> Color(0xFFFAF8F3) to DeepEmerald
                                DeenlipiWidgetStyle.MIDNIGHT_DARK -> Color(0xFF102136) to Color(0xFFE7C888)
                                DeenlipiWidgetStyle.DAWN_GOLD -> Color(0xFF293E6A) to Color(0xFFFBE0A2)
                            }
                            Surface(
                                onClick = {
                                    selectedStyle = style
                                    DeenlipiHomeWidgetProvider.saveWidgetStyle(context, style)
                                    onShowToast("${style.titleBn} স্টাইল সেট হয়েছে")
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = chipColors.first,
                                border = BorderStroke(
                                    width = if (isSelected) 2.2.dp else 1.dp,
                                    color = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("widget_style_${style.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(chipColors.second)
                                    )
                                    Text(
                                        text = style.titleBn.substringBefore(" "),
                                        color = if (style.isDark) Color.White else DeepEmerald,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    LiveWidgetPreviewCard(snapshot = snapshot, style = selectedStyle)
                }

                // 1-Tap Direct Add Button
                Button(
                    onClick = {
                        val result = onPinWidgetOverride?.invoke()
                            ?: DeenlipiHomeWidgetProvider.requestPinHomeWidget(context)
                        when (result) {
                            WidgetPinResult.PIN_REQUESTED -> {
                                statusBannerIsSuccess = true
                                statusBannerText = "হোম স্ক্রিনে যোগ করার পপআপ খোলা হয়েছে! ‘Add’ বা ‘যোগ করুন’ বাটনে ট্যাপ করলেই উইজেট বসে যাবে।"
                                onShowToast("হোম স্ক্রিনে উইজেট যুক্ত করার পপআপ খোলা হয়েছে")
                                activeWidgetCount = DeenlipiHomeWidgetProvider.getActiveWidgetCount(context)
                            }
                            WidgetPinResult.UNSUPPORTED_LAUNCHER -> {
                                statusBannerIsSuccess = false
                                statusBannerText = "আপনার ফোনের লঞ্চার সরাসরি পিন সাপোর্ট করছে না। নিচের ৩টি সহজ ধাপ অনুসরণ করে হোম স্ক্রিন থেকে উইজেটটি যুক্ত করুন।"
                                onShowToast("নিচের ৩টি সহজ ধাপে হোম স্ক্রিন থেকে উইজেট যুক্ত করুন")
                            }
                            WidgetPinResult.FAILED -> {
                                statusBannerIsSuccess = false
                                statusBannerText = "সরাসরি যুক্ত করা যায়নি। নিচের ৩টি ধাপে হোম স্ক্রিন থেকে দ্বীনলিপি উইজেটটি যুক্ত করে নিন।"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("widget_pin_now_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddToHomeScreen,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (activeWidgetCount > 0) {
                            "আরেকটি উইজেট হোম স্ক্রিনে যুক্ত করুন"
                        } else {
                            "১ ক্লিকে হোম স্ক্রিনে উইজেট যুক্ত করুন"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Refresh Active Widget button when already placed
                if (activeWidgetCount > 0) {
                    OutlinedButton(
                        onClick = {
                            DeenlipiHomeWidgetProvider.refreshAllWidgets(context)
                            onShowToast("হোম স্ক্রিন উইজেট আপডেট করা হয়েছে")
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("widget_refresh_now_btn")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("উইজেটের সময় ও তারিখ রিফ্রেশ করুন", fontWeight = FontWeight.SemiBold)
                    }
                }

                // Dynamic Feedback Banner after pressing Pin
                if (!statusBannerText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (statusBannerIsSuccess) {
                            PrimaryGreen.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (statusBannerIsSuccess) PrimaryGreen.copy(alpha = 0.4f)
                            else SoftGold.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("widget_pin_feedback_banner")
                    ) {
                        Text(
                            text = statusBannerText!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                // Clear 3-Step Visual Manual Guide + Resize Tip
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "ম্যানুয়ালি যুক্ত ও ছোট-বড় করার সহজ নিয়ম",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        WidgetGuideStepRow(
                            stepNumberBn = "১",
                            icon = Icons.Filled.TouchApp,
                            text = "ফোনের হোম স্ক্রিনের ফাঁকা জায়গায় ২ সেকেন্ড চেপে ধরুন।"
                        )
                        WidgetGuideStepRow(
                            stepNumberBn = "২",
                            icon = Icons.Filled.Widgets,
                            text = "নিচ থেকে ‘Widgets (উইজেট)’ অপশনে গিয়ে ‘দ্বীনলিপি (Deenlipi)’ খুঁজে হোম স্ক্রিনে বসিয়ে দিন।"
                        )
                        WidgetGuideStepRow(
                            stepNumberBn = "৩",
                            icon = Icons.Filled.OpenInFull,
                            text = "রিসাইজ করতে উইজেটটিতে চেপে ধরে চারপাশের হ্যান্ডেল টেনে ইচ্ছামতো ছোট-বড় করে নিন।"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun LiveWidgetPreviewCard(
    snapshot: DeenlipiWidgetSnapshot,
    style: DeenlipiWidgetStyle = DeenlipiWidgetStyle.EMERALD_ROYAL
) {
    val bgBrush = when (style) {
        DeenlipiWidgetStyle.EMERALD_ROYAL -> Brush.linearGradient(listOf(Color(0xFF063129), DeepEmerald, Color(0xFF116958)))
        DeenlipiWidgetStyle.IVORY_MINIMAL -> Brush.linearGradient(listOf(Color(0xFFFFFDF9), Color(0xFFF3EFE6)))
        DeenlipiWidgetStyle.MIDNIGHT_DARK -> Brush.linearGradient(listOf(Color(0xFF08111E), Color(0xFF102136), Color(0xFF1A3554)))
        DeenlipiWidgetStyle.DAWN_GOLD -> Brush.linearGradient(listOf(Color(0xFF101E3C), Color(0xFF293E6A), Color(0xFF9A5B2E)))
    }
    val accentColor = when (style) {
        DeenlipiWidgetStyle.EMERALD_ROYAL -> SoftGold
        DeenlipiWidgetStyle.IVORY_MINIMAL -> DeepEmerald
        DeenlipiWidgetStyle.MIDNIGHT_DARK -> Color(0xFFE7C888)
        DeenlipiWidgetStyle.DAWN_GOLD -> Color(0xFFFBE0A2)
    }
    val primaryColor = if (style.isDark) Color.White else Color(0xFF08352E)
    val mutedColor = if (style.isDark) Color.White.copy(alpha = 0.8f) else Color(0xFF475569)
    val pillBg = if (style.isDark) Color.White.copy(alpha = 0.16f) else DeepEmerald.copy(alpha = 0.08f)
    val previewIconTint = if (style.isDark) Color(0xFFFFF8E8) else DeepEmerald

    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("widget_live_preview_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = snapshot.hijriDateBn,
                            color = accentColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = snapshot.bengaliDateBn,
                            color = primaryColor,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = snapshot.gregorianDateBn,
                            color = mutedColor,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = snapshot.sunriseBn,
                            color = accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = snapshot.sunsetBn,
                            color = mutedColor,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = snapshot.locationNameBn,
                                color = primaryColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = pillBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = snapshot.waqtLineBn,
                            color = primaryColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = accentColor.copy(alpha = if (style.isDark) 0.18f else 0.12f)
                        ) {
                            Text(
                                text = snapshot.countdownFormattedBn,
                                color = accentColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .testTag("widget_preview_countdown")
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WidgetShortcutPreviewChip(Icons.AutoMirrored.Filled.MenuBook, "কুরআন", previewIconTint, primaryColor, pillBg, Modifier.weight(1f))
                    WidgetShortcutPreviewChip(Icons.Filled.AccessTime, "নামাজ", previewIconTint, primaryColor, pillBg, Modifier.weight(1f))
                    WidgetShortcutPreviewChip(Icons.Filled.WbTwilight, "ফজর", previewIconTint, primaryColor, pillBg, Modifier.weight(1f))
                    WidgetShortcutPreviewChip(Icons.Filled.Favorite, "দোয়া", previewIconTint, primaryColor, pillBg, Modifier.weight(1f))
                    WidgetShortcutPreviewChip(Icons.Filled.Widgets, "তসবীহ", previewIconTint, primaryColor, pillBg, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun WidgetShortcutPreviewChip(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    labelColor: Color,
    chipBg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = chipBg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = labelColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WidgetGuideStepRow(
    stepNumberBn: String,
    icon: ImageVector,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(PrimaryGreen.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumberBn,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp,
            modifier = Modifier.weight(1f)
        )
    }
}
