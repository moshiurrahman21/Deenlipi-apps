package com.iqra.deenlipi.ui.dialogs

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.iqra.deenlipi.services.GallerySaveOutcome
import com.iqra.deenlipi.services.ShareCardRenderer
import com.iqra.deenlipi.ui.theme.DeepEmerald
import com.iqra.deenlipi.ui.theme.PrimaryGreen

/**
 * Shared Composable helper that handles saving bitmaps to the device Gallery with
 * Google Play-compliant pre-prompt explanation, runtime permission request (API <= 29),
 * automatic retry on permission grant/return from Settings, and App Settings redirect.
 */
@Composable
fun rememberGallerySaveAction(
    onResultMessage: (String) -> Unit
): (Bitmap) -> Unit {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var pendingBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showPermissionDialog by remember { mutableStateOf(false) }
    var needsSettingsRedirect by remember { mutableStateOf(false) }

    fun attemptSave(bitmap: Bitmap) {
        when (val outcome = ShareCardRenderer.saveBitmapToGalleryDetailed(context, bitmap)) {
            is GallerySaveOutcome.Saved -> {
                pendingBitmap = null
                showPermissionDialog = false
                needsSettingsRedirect = false
                onResultMessage(outcome.message)
            }
            is GallerySaveOutcome.NeedsPermission -> {
                pendingBitmap = bitmap
                showPermissionDialog = true
            }
            is GallerySaveOutcome.Failure -> {
                pendingBitmap = null
                showPermissionDialog = false
                onResultMessage(outcome.errorBn)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val bmp = pendingBitmap
        if (granted && bmp != null) {
            attemptSave(bmp)
        } else {
            val activity = context.findActivity()
            val canAskAgain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            needsSettingsRedirect = !canAskAgain
        }
    }

    // Auto-retry saving seamlessly when user grants Storage permission in Android Settings and returns.
    DisposableEffect(lifecycleOwner, showPermissionDialog, pendingBitmap) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && showPermissionDialog) {
                val bmp = pendingBitmap
                if (bmp != null && !ShareCardRenderer.needsLegacyGalleryWritePermission(context)) {
                    attemptSave(bmp)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (showPermissionDialog) {
        GallerySavePermissionDialog(
            needsSettingsRedirect = needsSettingsRedirect,
            onRequestPermission = {
                permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            },
            onOpenSettings = {
                val opened = ShareCardRenderer.openAppPermissionSettings(context)
                if (!opened) {
                    onResultMessage("ফোনের Settings > Apps > Deenlipi > Permissions থেকে অনুমতি দিন")
                }
            },
            onDismiss = {
                showPermissionDialog = false
                pendingBitmap = null
            }
        )
    }

    return remember {
        { bitmap: Bitmap ->
            if (ShareCardRenderer.needsLegacyGalleryWritePermission(context)) {
                pendingBitmap = bitmap
                needsSettingsRedirect = false
                showPermissionDialog = true
            } else {
                attemptSave(bitmap)
            }
        }
    }
}

@Composable
private fun GallerySavePermissionDialog(
    needsSettingsRedirect: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("gallery_permission_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = null,
                    tint = DeepEmerald
                )
                Text(
                    text = "গ্যালারিতে সেভ করার অনুমতি",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "কার্ডটি আপনার ফোনের গ্যালারিতে (Pictures/Deenlipi) সংরক্ষণের জন্য স্টোরেজ সংরক্ষণ অনুমতি প্রয়োজন।",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (needsSettingsRedirect) {
                        "পূর্বে অনুমতি বন্ধ থাকায় সরাসরি পপআপ আসেনি। নিচের ‘সেটিংস খুলুন’ বাটনে চাপ দিলে দীনলিপির পারমিশন পেজ খুলে যাবে — সেখান থেকে Storage / Files অনুমতি চালু করলেই সাথে সাথে কার্ডটি সেভ হয়ে যাবে।"
                    } else {
                        "গুগল প্লে নীতিমালা অনুযায়ী দীনলিপি আপনার ব্যক্তিগত কোনো ছবি বা ফাইল দেখে না এবং কোনো সার্ভারে আপলোড করে না — কেবল আপনার তৈরি করা কার্ডটিই গ্যালারিতে সংরক্ষণ করে।"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            if (needsSettingsRedirect) {
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("gallery_permission_settings_btn")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("সেটিংস খুলুন")
                }
            } else {
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("gallery_permission_allow_btn")
                ) {
                    Text("অনুমতি দিন")
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!needsSettingsRedirect) {
                    OutlinedButton(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("gallery_permission_settings_link_btn")
                    ) {
                        Text("সেটিংস", style = MaterialTheme.typography.labelSmall)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("বাতিল")
                }
            }
        }
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
