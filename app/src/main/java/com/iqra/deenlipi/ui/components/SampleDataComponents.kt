package com.iqra.deenlipi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iqra.deenlipi.config.BengaliFormat
import com.iqra.deenlipi.services.SampleDataFeature
import com.iqra.deenlipi.services.SampleDataTracker
import com.iqra.deenlipi.ui.theme.DangerRed
import com.iqra.deenlipi.ui.theme.PrimaryGreen
import com.iqra.deenlipi.ui.theme.SupportAmber

/**
 * Drop-in contextual Sample Data invitation & active-mode clear bar.
 *
 * - When [hasSampleData] is true: displays a slim, calm active indicator with 1-tap surgical delete.
 * - When [hasSampleData] is false and the screen is empty (or [showEvenIfNonEmpty]): asks whether
 *   the user would like to explore working sample data across features, with a clean "এখন নয়" dismiss.
 */
@Composable
fun SampleDataFeatureBanner(
    feature: SampleDataFeature,
    hasSampleData: Boolean,
    isFeatureEmpty: Boolean,
    onLoadSampleData: () -> Unit,
    onClearSampleData: () -> Unit,
    modifier: Modifier = Modifier,
    sampleRecordCount: Int = 0,
    showEvenIfNonEmpty: Boolean = false,
    compact: Boolean = false
) {
    val context = LocalContext.current
    var dismissed by remember(feature.key) {
        mutableStateOf(SampleDataTracker.isPromptDismissed(context, feature))
    }
    var showClearDialog by remember { mutableStateOf(false) }
    var showInvitePopup by remember { mutableStateOf(false) }

    if (hasSampleData) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .testTag("sample_data_active_banner_${feature.key}"),
            shape = RoundedCornerShape(14.dp),
            color = SupportAmber.copy(alpha = 0.11f),
            border = BorderStroke(1.dp, SupportAmber.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = null,
                    tint = SupportAmber,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    val countSuffix = if (sampleRecordCount > 0) {
                        " (${BengaliFormat.number(sampleRecordCount)}টি)"
                    } else ""
                    Text(
                        text = "নমুনা ডেটা চালু আছে$countSuffix",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ফিচারগুলো বুঝে নিয়ে যেকোনো সময় মুছে ফেলতে পারবেন — আপনার নিজের ডেটা নিরাপদ থাকবে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { showClearDialog = true },
                    modifier = Modifier.testTag("sample_data_clear_btn_${feature.key}"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "মুছুন",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    } else if ((isFeatureEmpty || showEvenIfNonEmpty) && !dismissed) {
        // Minimal discreet corner chip that opens a one-time popup dialog (never clutters the screen!)
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = PrimaryGreen.copy(alpha = 0.08f),
                border = BorderStroke(0.8.dp, PrimaryGreen.copy(alpha = 0.25f)),
                modifier = Modifier.testTag("sample_data_prompt_card_${feature.key}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 3.dp, bottom = 3.dp)
                ) {
                    TextButton(
                        onClick = { showInvitePopup = true },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(26.dp)
                            .testTag("sample_data_load_btn_${feature.key}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "নমুনা ডেটা?",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryGreen,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    TextButton(
                        onClick = {
                            dismissed = true
                            SampleDataTracker.dismissPrompt(context, feature)
                        },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(24.dp)
                            .testTag("sample_data_dismiss_btn_${feature.key}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        if (showInvitePopup) {
            AlertDialog(
                onDismissRequest = { showInvitePopup = false },
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        tint = PrimaryGreen
                    )
                },
                title = {
                    Text(
                        text = "নমুনা ডেটা দেখতে চান?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "${feature.promptBodyBn}\n\n‘না’ দিলে এই অনুরোধটি আর দেখাবে না।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showInvitePopup = false
                            onLoadSampleData()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen, contentColor = Color.White)
                    ) {
                        Text("হ্যাঁ, দেখান", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showInvitePopup = false
                            dismissed = true
                            SampleDataTracker.dismissPrompt(context, feature)
                        }
                    ) {
                        Text("না, লাগবে না")
                    }
                }
            )
        }
    }

    if (showClearDialog) {
        SampleDataClearConfirmDialog(
            onConfirm = {
                showClearDialog = false
                onClearSampleData()
            },
            onDismiss = { showClearDialog = false }
        )
    }
}

@Composable
fun SampleDataClearConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "সব নমুনা ডেটা মুছে ফেলবেন?",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "শুধু অ্যাপের লোড করা কার্যকরী নমুনা ডেটা মুছে যাবে। আপনার নিজের যোগ করা কোনো নামাজ, রিজালুল ফজর, বারাকাহ হিসাব, কুরআন বুকমার্ক বা আমলের ডেটা মুছবে না।"
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("sample_data_confirm_clear_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerRed,
                    contentColor = Color.White
                )
            ) {
                Text("হ্যাঁ, নমুনা মুছুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
fun SampleDataLoadConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "সব ফিচারে নমুনা ডেটা লোড করবেন?",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "নামাজ, রিজালুল ফজর, দাওয়াহ, বারাকাহ খাতা, রুটিন, কাজ, লক্ষ্য, ফোকাস, কুরআন, তাসবিহ, রমজান ও একাডেমিতে কার্যকরী নমুনা ডেটা যুক্ত হবে। প্রতিটি নমুনা স্পষ্টভাবে চিহ্নিত থাকবে এবং বুঝে নিলে ১ ট্যাপেই মুছে ফেলতে পারবেন।"
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("sample_data_confirm_load_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen,
                    contentColor = Color.White
                )
            ) {
                Text("হ্যাঁ, নমুনা লোড করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
