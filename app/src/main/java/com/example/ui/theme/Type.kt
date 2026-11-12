package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.R

// Unified crisp Bengali sans-serif font family across UI, titles, body, buttons & translations (SIL OFL)
val DinlipiBengaliFontFamily = FontFamily(
    Font(R.font.noto_sans_bengali_light, FontWeight.Light),
    Font(R.font.noto_sans_bengali_regular, FontWeight.Normal),
    Font(R.font.noto_sans_bengali_medium, FontWeight.Medium),
    Font(R.font.noto_sans_bengali_semibold, FontWeight.SemiBold),
    Font(R.font.noto_sans_bengali_bold, FontWeight.Bold)
)

// Backward-compatible alias preserved for existing imports/components
val HindSiliguriFontFamily: FontFamily = DinlipiBengaliFontFamily

// Indo-Pak / Bangladeshi Mushaf Naskh Arabic Font Family (Lateef, SIL OFL - 100% Uthmani coverage)
val IndoPakArabicFontFamily = FontFamily(
    Font(R.font.lateef_regular, FontWeight.Light),
    Font(R.font.lateef_medium, FontWeight.Normal),
    Font(R.font.lateef_medium, FontWeight.Medium),
    Font(R.font.lateef_bold, FontWeight.SemiBold),
    Font(R.font.lateef_bold, FontWeight.Bold)
)

// Clear Naskh Arabic Font Family (Scheherazade New, SIL OFL)
val ScheherazadeArabicFontFamily = FontFamily(
    Font(R.font.scheherazade_new, FontWeight.Normal),
    Font(R.font.scheherazade_new_bold, FontWeight.Bold)
)

// Classical Madani Uthmani Font Family (Amiri Quran, SIL OFL)
val AmiriQuranFontFamily = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal)
)

// Default Arabic font across Dinlipi (Indo-Pak Naskh matching the reference screenshot typography)
val QuranArabicFontFamily: FontFamily = IndoPakArabicFontFamily
val AmiriTextFontFamily: FontFamily = IndoPakArabicFontFamily
val ArabicFontFamily: FontFamily = IndoPakArabicFontFamily

enum class QuranArabicScriptStyle(val id: String, val labelBn: String, val descriptionBn: String) {
    INDOPAK("INDOPAK", "নূরানী ইন্দো-পাক (Lateef)", "স্পষ্ট হরকতযুক্ত বাংলাদেশি ও দক্ষিণ এশীয় নাসখ ফন্ট"),
    HAFIZI("HAFIZI", "স্পষ্ট নাসখ (Scheherazade)", "বাংলাদেশে জনপ্রিয় স্পষ্ট হরকতের নাসখ ফন্ট (একই উসমানী টেক্সট)"),
    UTHMANI("UTHMANI", "মাদানী উসমানী (Amiri Quran)", "সুন্দর ও প্রামাণ্য উসমানী ক্যালিগ্রাফি");

    companion object {
        fun fromId(id: String): QuranArabicScriptStyle =
            entries.firstOrNull { it.id == id } ?: UTHMANI
    }
}

fun quranFontFamily(styleId: String): FontFamily = when (QuranArabicScriptStyle.fromId(styleId)) {
    QuranArabicScriptStyle.INDOPAK -> IndoPakArabicFontFamily
    QuranArabicScriptStyle.HAFIZI -> ScheherazadeArabicFontFamily
    QuranArabicScriptStyle.UTHMANI -> AmiriQuranFontFamily
}

/**
 * Shared RTL Arabic text style with optical scaling and generous vertical line height
 * so upper/lower harakat/tashkeel and waqf marks never clip or collide in Jetpack Compose.
 */
fun arabicTextStyle(
    fontSize: TextUnit = 26.sp,
    styleId: String = QuranArabicScriptStyle.INDOPAK.id,
    lineHeightMultiplier: Float = 1.95f
): TextStyle {
    val resolvedStyle = QuranArabicScriptStyle.fromId(styleId)
    // Lateef carries larger vertical diacritic headroom, so slight optical scaling aligns legibility
    val effectiveSize = if (resolvedStyle == QuranArabicScriptStyle.INDOPAK) {
        fontSize * 1.15f
    } else {
        fontSize
    }
    return TextStyle(
        fontFamily = quranFontFamily(resolvedStyle.id),
        fontWeight = FontWeight.Normal,
        fontSize = effectiveSize,
        lineHeight = effectiveSize * lineHeightMultiplier.coerceAtLeast(1.9f),
        textDirection = TextDirection.Rtl
    )
}

val Typography = Typography(
    headlineLarge = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 33.sp
    ),
    titleLarge = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp,
        lineHeight = 29.sp
    ),
    titleMedium = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    bodySmall = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 12.5.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = DinlipiBengaliFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)
