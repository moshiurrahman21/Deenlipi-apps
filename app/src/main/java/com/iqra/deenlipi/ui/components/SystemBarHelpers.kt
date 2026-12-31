package com.iqra.deenlipi.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color as AndroidColor
import android.os.Build
import android.view.View
import android.view.ViewTreeObserver
import android.view.WindowManager
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

@Immutable
data class SafeDialogInsets(
    val top: Dp,
    val bottom: Dp
)

/**
 * Computes exact live top (status bar / cutout) and bottom (3-button / gesture nav bar)
 * insets for full-screen Compose Dialogs across BOTH older Android versions
 * (e.g. Xiaomi Mi A1 / Android 9) AND edge-to-edge Android 15/16 HyperOS devices
 * (e.g. Redmi Note 13 Pro).
 *
 * - Keyboard CLOSED: bottom equals the exact 3-button / gesture nav-bar height so content sits
 *   strictly above a solid matching bar strip (just like WhatsApp & Messenger).
 * - Keyboard OPEN: bottom drops to 0.dp so imePadding() lifts the composer tightly right above
 *   the keyboard with zero wasted gap.
 */
@Composable
fun rememberSafeDialogInsets(): SafeDialogInsets {
    val context = LocalContext.current
    val density = LocalDensity.current
    val view = LocalView.current
    val activity = remember(context) { findHostActivity(context) }

    var liveTopPx by remember { mutableIntStateOf(0) }
    var liveNavBottomPx by remember { mutableIntStateOf(0) }
    var liveImeBottomPx by remember { mutableIntStateOf(0) }

    val composeImeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()

    SideEffect {
        val dialogWindow = (view.parent as? DialogWindowProvider)?.window
        if (dialogWindow != null) {
            WindowCompat.setDecorFitsSystemWindows(dialogWindow, false)
            @Suppress("DEPRECATION")
            dialogWindow.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                dialogWindow.isNavigationBarContrastEnforced = false
            }
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT < 35) {
                dialogWindow.navigationBarColor = AndroidColor.TRANSPARENT
                dialogWindow.statusBarColor = AndroidColor.TRANSPARENT
            }
        }
    }

    DisposableEffect(view, activity) {
        fun computeInsets() {
            val localInsets = ViewCompat.getRootWindowInsets(view)
            val decorView = activity?.window?.decorView
            val hostInsets = decorView?.let { ViewCompat.getRootWindowInsets(it) }

            val localTop = maxOf(
                localInsets?.getInsets(WindowInsetsCompat.Type.statusBars())?.top ?: 0,
                localInsets?.getInsets(WindowInsetsCompat.Type.displayCutout())?.top ?: 0
            )
            val hostTop = maxOf(
                hostInsets?.getInsets(WindowInsetsCompat.Type.statusBars())?.top ?: 0,
                hostInsets?.getInsets(WindowInsetsCompat.Type.displayCutout())?.top ?: 0
            )

            val localNav = maxOf(
                localInsets?.getInsets(WindowInsetsCompat.Type.navigationBars())?.bottom ?: 0,
                localInsets?.getInsets(WindowInsetsCompat.Type.tappableElement())?.bottom ?: 0
            )
            val hostNav = maxOf(
                hostInsets?.getInsets(WindowInsetsCompat.Type.navigationBars())?.bottom ?: 0,
                hostInsets?.getInsets(WindowInsetsCompat.Type.tappableElement())?.bottom ?: 0
            )

            val localIme = localInsets?.getInsets(WindowInsetsCompat.Type.ime())?.bottom ?: 0
            val hostIme = hostInsets?.getInsets(WindowInsetsCompat.Type.ime())?.bottom ?: 0

            val (dialogSpansTop, dialogSpansBottom) = if (
                decorView != null && view.isAttachedToWindow && view.height > 0 && decorView.height > 0
            ) {
                val dlgLoc = IntArray(2)
                val hostLoc = IntArray(2)
                view.getLocationOnScreen(dlgLoc)
                decorView.getLocationOnScreen(hostLoc)
                val topOverlap = dlgLoc[1] <= hostLoc[1] + 6
                val bottomOverlap = (dlgLoc[1] + view.height) >= (hostLoc[1] + decorView.height - 6)
                topOverlap to bottomOverlap
            } else {
                // Before layout completes, assume full-screen coverage on Android 11+ (HyperOS edge-to-edge)
                val edge = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                edge to edge
            }

            liveTopPx = when {
                localTop > 0 -> localTop
                dialogSpansTop && hostTop > 0 -> hostTop
                else -> 0
            }
            liveNavBottomPx = when {
                localNav > 0 -> localNav
                dialogSpansBottom && hostNav > 0 -> hostNav
                else -> 0
            }
            liveImeBottomPx = maxOf(localIme, hostIme)
        }

        val listener = androidx.core.view.OnApplyWindowInsetsListener { v, insets ->
            computeInsets()
            ViewCompat.onApplyWindowInsets(v, insets)
        }
        val layoutListener = ViewTreeObserver.OnGlobalLayoutListener {
            computeInsets()
        }
        val attachListener = object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                ViewCompat.requestApplyInsets(v)
                computeInsets()
            }
            override fun onViewDetachedFromWindow(v: View) = Unit
        }

        ViewCompat.setOnApplyWindowInsetsListener(view, listener)
        view.viewTreeObserver.addOnGlobalLayoutListener(layoutListener)
        view.addOnAttachStateChangeListener(attachListener)
        if (view.isAttachedToWindow) {
            ViewCompat.requestApplyInsets(view)
        }
        computeInsets()

        onDispose {
            ViewCompat.setOnApplyWindowInsetsListener(view, null)
            if (view.viewTreeObserver.isAlive) {
                view.viewTreeObserver.removeOnGlobalLayoutListener(layoutListener)
            }
            view.removeOnAttachStateChangeListener(attachListener)
        }
    }

    val imeDp = maxOf(composeImeBottom, with(density) { liveImeBottomPx.toDp() })
    val topDp = with(density) { liveTopPx.toDp() }
    val bottomDp = if (imeDp > 0.dp) 0.dp else with(density) { liveNavBottomPx.toDp() }
    return SafeDialogInsets(top = topDp, bottom = bottomDp)
}

@Composable
fun rememberSafeDialogBottomPadding(): Dp = rememberSafeDialogInsets().bottom

private tailrec fun findHostActivity(context: Context): Activity? = when (context) {
    is Activity -> context
    is ContextWrapper -> findHostActivity(context.baseContext)
    else -> null
}
