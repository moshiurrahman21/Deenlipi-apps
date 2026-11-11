package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val HindSiliguriFontFamily = FontFamily(
    Font(R.font.hind_siliguri, FontWeight.Normal),
    Font(R.font.hind_siliguri_medium, FontWeight.Medium),
    Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold)
)

// Authentic Uthmani/Hafs Quran Arabic Font Family (Amiri Quran)
val QuranArabicFontFamily = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal)
)

// Hafizi / Indo-Pak inspired clear Naskh Arabic Font Family (Scheherazade New, SIL OFL)
val ScheherazadeArabicFontFamily = FontFamily(
    Font(R.font.scheherazade_new, FontWeight.Normal),
    Font(R.font.scheherazade_new_bold, FontWeight.Bold)
)

// Balanced Classical Amiri Text Font Family for UI/Quotes/Adhkar headings (SIL OFL)
val AmiriTextFontFamily = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

val ArabicFontFamily: FontFamily = QuranArabicFontFamily

enum class QuranArabicScriptStyle(val id: String, val labelBn: String, val descriptionBn: String) {
    UTHMANI("UTHMANI", "মাদানী উসমানী (Amiri Quran)", "সুন্দর ও প্রামাণ্য উসমানী ক্যালিগ্রাফি"),
    HAFIZI("HAFIZI", "স্পষ্ট নাসখ (Scheherazade)", "বাংলাদেশে জনপ্রিয় স্পষ্ট হরকতের নাসখ ফন্ট (একই উসমানী টেক্সট)");

    companion object {
        fun fromId(id: String): QuranArabicScriptStyle =
            entries.firstOrNull { it.id == id } ?: UTHMANI
    }
}

fun quranFontFamily(styleId: String): FontFamily = when (QuranArabicScriptStyle.fromId(styleId)) {
    QuranArabicScriptStyle.UTHMANI -> QuranArabicFontFamily
    QuranArabicScriptStyle.HAFIZI -> ScheherazadeArabicFontFamily
}

/**
 * Shared RTL Arabic text style with generous vertical line height so upper/lower
 * harakat/tashkeel marks never clip in Jetpack Compose.
 */
fun arabicTextStyle(
    fontSize: androidx.compose.ui.unit.TextUnit = 26.sp,
    styleId: String = QuranArabicScriptStyle.UTHMANI.id,
    lineHeightMultiplier: Float = 1.95f
): TextStyle = TextStyle(
    fontFamily = quranFontFamily(styleId),
    fontWeight = FontWeight.Normal,
    fontSize = fontSize,
    lineHeight = fontSize * lineHeightMultiplier.coerceAtLeast(1.9f),
    textDirection = androidx.compose.ui.text.style.TextDirection.Rtl
)

val Typography = Typography(
    headlineLarge = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 33.sp
    ),
    titleLarge = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 29.sp
    ),
    titleMedium = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 25.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    bodySmall = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)
