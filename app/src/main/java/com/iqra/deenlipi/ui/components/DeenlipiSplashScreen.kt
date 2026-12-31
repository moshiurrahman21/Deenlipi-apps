package com.iqra.deenlipi.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.R
import com.iqra.deenlipi.config.AppConfig
import kotlinx.coroutines.delay

/**
 * Ensures the launch splash plays gracefully once per app cold start and never replays
 * when rotating the screen or returning from an Activity result (camera/gallery/file picker).
 */
object DeenlipiSplashGuard {
    @Volatile
    var hasShownInProcess: Boolean = false
}

// Matches @color/deenlipi_splash_bg (#08352E) for a zero-flash transition from Android's cold-start window
private val SplashThemeEmerald = Color(0xFF08352E)
private val SplashBrass = Color(0xFFDFC186)
private val SplashIvory = Color(0xFFFAF8F3)
private val SplashMuted = Color(0xFFB7CFC6)

/**
 * Instant, crisp, minimalist launch splash for Deenlipi (দ্বীনলিপি):
 * - Renders at full opacity on frame 0 (no sluggish fade-in delay)
 * - Seamlessly matches native windowSplashScreenBackground (#08352E)
 * - Compact official app logo + clean "দ্বীনলিপি" wordmark
 * - Dismisses immediately once [isAppReady] is true (with only a tiny anti-flicker floor)
 */
@Composable
fun DeenlipiSplashScreen(
    isAppReady: Boolean = true,
    minimumDurationMs: Long = 220L,
    onFinished: () -> Unit
) {
    val shownAtMs = remember { System.currentTimeMillis() }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(isAppReady) {
        if (!isAppReady) return@LaunchedEffect
        val elapsed = (System.currentTimeMillis() - shownAtMs).coerceAtLeast(0L)
        val remaining = (minimumDurationMs - elapsed).coerceAtLeast(0L)
        if (remaining > 0L) {
            delay(remaining)
        }
        exitAlpha.animateTo(0f, animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing))
        DeenlipiSplashGuard.hasShownInProcess = true
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(exitAlpha.value)
            .background(SplashThemeEmerald)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (isAppReady) {
                    DeenlipiSplashGuard.hasShownInProcess = true
                    onFinished()
                }
            }
            .testTag("deenlipi_splash_screen")
    ) {
        // Centered Compact Brand Lockup (visible immediately from frame 0)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SplashThemeEmerald,
                border = BorderStroke(1.dp, SplashBrass.copy(alpha = 0.55f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(84.dp)
                    .testTag("deenlipi_splash_logo")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_deenlipi_logo),
                    contentDescription = AppConfig.APP_NAME_BN,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = AppConfig.APP_NAME_BN,
                color = SplashIvory,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("deenlipi_splash_title")
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "DEENLIPI",
                color = SplashBrass.copy(alpha = 0.9f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.5.sp,
                textAlign = TextAlign.Center
            )
        }

        // Clean Minimal Footer
        Text(
            text = "প্রতিদিনের ইবাদত · কুরআন · রিজালুল ফজর",
            color = SplashMuted.copy(alpha = 0.82f),
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp, start = 24.dp, end = 24.dp)
                .testTag("deenlipi_splash_tagline")
        )
    }
}
