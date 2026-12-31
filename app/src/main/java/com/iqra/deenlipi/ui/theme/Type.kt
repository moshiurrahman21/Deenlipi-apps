package com.iqra.deenlipi.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.iqra.deenlipi.R

// Unified crisp Bengali sans-serif font family across UI, titles, body, buttons & translations (SIL OFL)
val DeenlipiBengaliFontFamily = FontFamily(
    Font(R.font.noto_sans_bengali_light, FontWeight.Light),
    Font(R.font.noto_sans_bengali_regular, FontWeight.Normal),
    Font(R.font.noto_sans_bengali_medium, FontWeight.Medium),
    Font(R.font.noto_sans_bengali_semibold, FontWeight.SemiBold),
    Font(R.font.noto_sans_bengali_bold, FontWeight.Bold)
)

// Backward-compatible alias preserved for existing imports/components
val HindSiliguriFontFamily: FontFamily = DeenlipiBengaliFontFamily

// Indo-Pak / Bangladeshi Imdadia Hafezi Naskh Arabic Font Family (Noorehuda — Muslim Bangla / NooreHidayat free open font)
val IndoPakArabicFontFamily = FontFamily(
    Font(R.font.imdadia_hafezi_indopak, FontWeight.Light),
    Font(R.font.imdadia_hafezi_indopak, FontWeight.Normal),
    Font(R.font.imdadia_hafezi_indopak, FontWeight.Medium),
    Font(R.font.imdadia_hafezi_indopak, FontWeight.SemiBold),
    Font(R.font.imdadia_hafezi_indopak, FontWeight.Bold)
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

// Default Arabic font across Deenlipi (Bangladeshi Imdadia Hafezi Naskh typography)
val QuranArabicFontFamily: FontFamily = IndoPakArabicFontFamily
val AmiriTextFontFamily: FontFamily = IndoPakArabicFontFamily
val ArabicFontFamily: FontFamily = IndoPakArabicFontFamily

enum class QuranArabicScriptStyle(val id: String, val labelBn: String, val descriptionBn: String) {
    INDOPAK("INDOPAK", "এমদাদিয়া হাফেজী ইন্দো-পাক (নূরেহুদা)", "মুসলিম বাংলা ও এমদাদিয়া লাইব্রেরীর হাফেজী কুরআন মানের প্রামাণ্য নূরেহুদা ফন্ট"),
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
    val effectiveSize = if (resolvedStyle == QuranArabicScriptStyle.INDOPAK) {
        fontSize * 1.05f
    } else {
        fontSize
    }
    return TextStyle(
        fontFamily = quranFontFamily(resolvedStyle.id),
        fontWeight = FontWeight.Normal,
        fontSize = effectiveSize,
        lineHeight = effectiveSize * lineHeightMultiplier.coerceAtLeast(1.9f),
        letterSpacing = 0.sp,
        textDirection = TextDirection.Rtl
    )
}

val Typography = Typography(
    headlineLarge = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 35.sp
    ),
    titleLarge = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 21.sp,
        lineHeight = 31.sp
    ),
    titleMedium = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.5.sp,
        lineHeight = 26.sp
    ),
    titleSmall = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.5.sp,
        lineHeight = 23.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 17.5.sp,
        lineHeight = 28.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 24.sp
    ),
    bodySmall = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    labelLarge = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    labelMedium = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelSmall = TextStyle(
        fontFamily = DeenlipiBengaliFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.sp
    )
)
