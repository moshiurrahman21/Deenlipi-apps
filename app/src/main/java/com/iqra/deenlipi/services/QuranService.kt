package com.iqra.deenlipi.services

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class SurahMeta(
    val number: Int,
    val nameAr: String,
    val nameBn: String,
    val nameEn: String,
    val transliterationBn: String,
    val meaningBn: String,
    val totalAyahs: Int,
    val revelationType: String,
    val revelationTypeBn: String,
    val startPage: Int,
    val startJuz: Int
)

@JsonClass(generateAdapter = true)
data class JuzMeta(
    val juzNumber: Int,
    val nameAr: String,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int,
    val startSurahNameBn: String,
    val endSurahNameBn: String
)

@JsonClass(generateAdapter = true)
data class Ayah(
    val number: Int,
    val numberInSurah: Int,
    val textAr: String,
    val textBn: String,
    val juz: Int,
    val page: Int,
    val sajda: Boolean
)

@JsonClass(generateAdapter = true)
data class SurahDetail(
    val number: Int,
    val nameAr: String,
    val nameBn: String,
    val nameEn: String,
    val transliterationBn: String,
    val meaningBn: String,
    val totalAyahs: Int,
    val revelationType: String,
    val revelationTypeBn: String,
    val startPage: Int,
    val ayahs: List<Ayah>
)

object QuranService {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val surahsMetaAdapter = moshi.adapter<List<SurahMeta>>(
        Types.newParameterizedType(List::class.java, SurahMeta::class.java)
    )

    private val juzMetaAdapter = moshi.adapter<List<JuzMeta>>(
        Types.newParameterizedType(List::class.java, JuzMeta::class.java)
    )

    private val surahDetailAdapter = moshi.adapter(SurahDetail::class.java)

    @Volatile
    private var cachedSurahsMeta: List<SurahMeta>? = null

    @Volatile
    private var cachedJuzMeta: List<JuzMeta>? = null

    private val cachedSurahDetails = java.util.concurrent.ConcurrentHashMap<Int, SurahDetail>()

    /**
     * Verified 15 Tilawat Sajdah locations in the Holy Quran (Surah number -> Sajdah Ayah number(s)).
     * Surahs: 7:206, 13:15, 16:50, 17:109, 19:58, 22:18 & 22:77, 25:60, 27:26, 32:15, 38:24, 41:38, 53:62, 84:21, 96:19.
     */
    val SAJDAH_AYAH_BY_SURAH: Map<Int, Set<Int>> = mapOf(
        7 to setOf(206),
        13 to setOf(15),
        16 to setOf(50),
        17 to setOf(109),
        19 to setOf(58),
        22 to setOf(18, 77),
        25 to setOf(60),
        27 to setOf(26),
        32 to setOf(15),
        38 to setOf(24),
        41 to setOf(38),
        53 to setOf(62),
        84 to setOf(21),
        96 to setOf(19)
    )

    val SAJDAH_SURAH_NUMBERS: Set<Int> get() = SAJDAH_AYAH_BY_SURAH.keys

    fun isSajdahSurah(surahNumber: Int): Boolean = SAJDAH_AYAH_BY_SURAH.containsKey(surahNumber)

    fun isSajdahAyah(surahNumber: Int, ayahNumberInSurah: Int): Boolean =
        SAJDAH_AYAH_BY_SURAH[surahNumber]?.contains(ayahNumberInSurah) == true

    fun peekCachedSurah(surahNumber: Int): SurahDetail? = cachedSurahDetails[surahNumber]

    fun getSurahsMeta(context: Context): List<SurahMeta> {
        cachedSurahsMeta?.let { return it }
        return synchronized(this) {
            cachedSurahsMeta ?: run {
                val json = context.assets.open("quran/surahs_meta.json").bufferedReader().use { it.readText() }
                val parsed = surahsMetaAdapter.fromJson(json) ?: emptyList()
                cachedSurahsMeta = parsed
                parsed
            }
        }
    }

    fun getJuzMeta(context: Context): List<JuzMeta> {
        cachedJuzMeta?.let { return it }
        return synchronized(this) {
            cachedJuzMeta ?: run {
                val json = context.assets.open("quran/juz_meta.json").bufferedReader().use { it.readText() }
                val parsed = juzMetaAdapter.fromJson(json) ?: emptyList()
                cachedJuzMeta = parsed
                parsed
            }
        }
    }

    fun loadSurah(context: Context, surahNumber: Int): SurahDetail? {
        cachedSurahDetails[surahNumber]?.let { return it }
        return try {
            val json = context.assets.open("quran/surahs/$surahNumber.json").bufferedReader().use { it.readText() }
            surahDetailAdapter.fromJson(json)?.also { cachedSurahDetails[surahNumber] = it }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Reciter: Mishary Rashid Al-Afasy (128kbps) from EveryAyah CDN.
     * URL pattern: https://everyayah.com/data/Alafasy_128kbps/{surah:03d}{ayah:03d}.mp3
     */
    fun getAudioUrl(surahNumber: Int, ayahNumberInSurah: Int): String {
        val s = String.format("%03d", surahNumber)
        // Bangladeshi Imdadia numbering starts Ayah 1 at Alhamdulillah, whereas EveryAyah numbers Bismillah as 001001 and combined 6+7 as 001007.
        val audioAyah = if (surahNumber == 1) (ayahNumberInSurah + 1).coerceIn(2, 7) else ayahNumberInSurah
        val a = String.format("%03d", audioAyah)
        return "https://everyayah.com/data/Alafasy_128kbps/$s$a.mp3"
    }

    /**
     * Header Bismillah banner is shown unnumbered above Ayah 1 for Surahs 1..114 EXCEPT At-Tawbah (9),
     * matching the Bangladeshi Imdadia Library Hafezi Quran convention (where Ayah 1 of Fatiha is Alhamdulillah).
     */
    fun shouldShowHeaderBismillah(surahNumber: Int): Boolean =
        surahNumber != 9

    private val leadingBismillahRegex = Regex(
        """^\s*ب[\u064E\u0650\u0651\u0652]*س[\u0652]*م[\u0650]*\s+[ٱا]لل[\u0651\u064E\u0670]*ه[\u0650]*\s+[ٱا]لر[\u0651\u064E]*ح[\u0652]*م[\u064E\u0670]*ن[\u0650]*\s+[ٱا]لر[\u0651\u064E]*ح[\u0650]*يم[\u0650]*\s+"""
    )

    private val duplicateWaqfRegex = Regex("([\\u06D6-\\u06DC])\\s*\\1+")

    /**
     * Normalizes Madani/Uthmani combining marks and fallback-prone ligatures into authentic
     * Bangladeshi Imdadia Hafezi IndoPak Unicode so Noorehuda renders crisp cursive ligatures,
     * crescent jazms, and clean khara zabar / ulta pesh with zero double harakat or glyph fallback.
     */
    fun formatArabicForHafeziDisplay(
        rawArabicText: String,
        styleId: String = "INDOPAK"
    ): String {
        val cleaned = rawArabicText
            .replace(duplicateWaqfRegex, "$1")
            .replace("\u200B", "")
            .replace("\u200F", "")
            .replace("\uFEFF", "")
        if (styleId != "INDOPAK") return cleaned
        return cleaned
            .replace('\u0671', '\u0627') // Uthmani Alif Wasla -> standard Alif
            .replace("\uFDFA", "صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ")
            .replace('\u06E1', '\u0652') // Uthmani dotless head of khah -> crescent IndoPak jazm
            .replace('\u06E4', '\u0653') // Uthmani high madda -> standard combining maddah above
            .replace("\u064E\u0670", "\u0670") // Prevent double zabar when Fatha precedes Khara Zabar
            .replace('\u06E5', '\u0657') // Uthmani small waw -> IndoPak Ulta Pesh
            .replace("\u06E2", "") // Remove stray cross-surah Uthmani iqlab high meem
    }

    /**
     * Formats Ayah Arabic text purely for UI presentation without mutating verified raw JSON files.
     * In the underlying Tanzil/AlQuran-Cloud Uthmani dataset, Surahs 2..114 (except 9) prepend Bismillah
     * inside Ayah 1 (while Ayah 1's Bengali translation omits Bismillah because the Surah header already prints it).
     */
    fun formatAyahArabicForDisplay(
        surahNumber: Int,
        ayahNumberInSurah: Int,
        rawArabicText: String,
        styleId: String = "INDOPAK"
    ): String {
        val baseText = if (ayahNumberInSurah != 1 || surahNumber == 1 || surahNumber == 9) {
            rawArabicText
        } else {
            val stripped = rawArabicText.replaceFirst(leadingBismillahRegex, "")
            stripped.ifBlank { rawArabicText }
        }.replace(duplicateWaqfRegex, "$1")
        if (styleId != "INDOPAK") return baseText
        return baseText
            .replace('\u06E1', '\u0652')
            .replace('\u06E4', '\u0653')
            .replace("\u064E\u0670", "\u0670")
    }
}
