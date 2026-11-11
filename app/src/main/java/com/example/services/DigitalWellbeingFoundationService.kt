package com.example.services

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings

data class DigitalWellbeingFoundationStatus(
    val hasSystemUsagePermission: Boolean,
    val statusLabelBn: String,
    val privacyGuaranteeBn: String,
    val foundationScopeNoteBn: String
)

/**
 * Safe, permission-aware Digital Wellbeing Foundation.
 *
 * Design principles:
 * - Never declares unnecessary manifest permissions or silent tracking.
 * - Never claims to monitor external apps unless explicit Android Usage Access is granted.
 * - Never abuses AccessibilityService to forcibly block apps without transparent user consent.
 */
object DigitalWellbeingFoundationService {

    @Suppress("DEPRECATION")
    fun hasUsageStatsAccess(context: Context): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Throwable) {
            false
        }
    }

    fun inspectFoundationStatus(context: Context): DigitalWellbeingFoundationStatus {
        val granted = hasUsageStatsAccess(context)
        return DigitalWellbeingFoundationStatus(
            hasSystemUsagePermission = granted,
            statusLabelBn = if (granted) {
                "সিস্টেম ব্যবহার-তথ্য অনুমতি সক্রিয়"
            } else {
                "বাহ্যিক অ্যাপ পর্যবেক্ষণ নিষ্ক্রিয় (ব্যক্তিগত গোপনীয়তা সুরক্ষিত)"
            },
            privacyGuaranteeBn = "দিনলিপি আপনার স্পষ্ট অনুমতি ছাড়া অন্য কোনো অ্যাপের ব্যবহার বা স্ক্রিন-টাইম তথ্য গোপনে সংগ্রহ করে না।",
            foundationScopeNoteBn = "বর্তমান সংস্করণে শুধু নিরাপদ ভিত্তি (ফোকাস-ভিত্তিক ডিজিটাল সুস্থতা ও নীরব সিস্টেম সেটিংস শর্টকাট) যুক্ত আছে। অন্য অ্যাপের স্ক্রিন-টাইম বিশ্লেষণ ভবিষ্যতের স্প্রিন্টে ঐচ্ছিক অনুমতিসাপেক্ষে যোগ করা হবে।"
        )
    }

    fun createSoundOrDndSettingsIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_SOUND_SETTINGS)
        } else {
            Intent(Settings.ACTION_SETTINGS)
        }
    }
}

