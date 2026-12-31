package com.iqra.deenlipi.services

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class BengaliTranslationEdition(
    val id: String,
    val titleBn: String,
    val publisherBn: String,
    val quranComResourceId: Int? // null = built-in offline Muhiuddin Khan
)

data class BengaliTafsirEdition(
    val slug: String,
    val titleBn: String,
    val authorBn: String
)

/**
 * Manages authentic Bengali Quran translations (for dual side-by-side translation display)
 * and 4 authentic Bengali Tafsir editions with permanent on-device per-Surah offline caching.
 */
object QuranTafsirAndTranslationService {

    const val BUILT_IN_TRANSLATION_ID = "builtin_muhiuddin_khan"
    const val SECONDARY_NONE = "none"

    val primaryBuiltInTranslation = BengaliTranslationEdition(
        id = BUILT_IN_TRANSLATION_ID,
        titleBn = "মাওলানা মুহিউদ্দীন খান",
        publisherBn = "অফলাইন বিল্ট-ইন",
        quranComResourceId = null
    )

    val optionalSecondaryTranslations: List<BengaliTranslationEdition> = listOf(
        BengaliTranslationEdition(
            id = "taisirul_quran",
            titleBn = "তায়সীরুল কুরআন",
            publisherBn = "তাওহীদ পাবলিকেশন",
            quranComResourceId = 161
        ),
        BengaliTranslationEdition(
            id = "bayaan_foundation",
            titleBn = "রাওয়ায়ে আল-বায়ান",
            publisherBn = "বায়ান ফাউন্ডেশন",
            quranComResourceId = 162
        ),
        BengaliTranslationEdition(
            id = "abu_bakr_zakaria",
            titleBn = "ড. আবু বকর মুহাম্মাদ যাকারিয়া",
            publisherBn = "বাদশাহ ফাহাদ কমপ্লেক্স",
            quranComResourceId = 213
        ),
        BengaliTranslationEdition(
            id = "mujibur_rahman",
            titleBn = "শাইখ মুজিবুর রহমান",
            publisherBn = "দারুসসালাম পাবলিকেশন",
            quranComResourceId = 163
        )
    )

    val bengaliTafsirEditions: List<BengaliTafsirEdition> = listOf(
        BengaliTafsirEdition(
            slug = "bn-tafseer-ibn-e-kaseer",
            titleBn = "তাফসীর ইবনে কাছীর (বাংলা)",
            authorBn = "তাওহীদ পাবলিকেশন"
        ),
        BengaliTafsirEdition(
            slug = "bn-tafsir-ahsanul-bayaan",
            titleBn = "তাফসীর আহসানুল বয়ান",
            authorBn = "বায়ান ফাউন্ডেশন"
        ),
        BengaliTafsirEdition(
            slug = "bn-tafsir-abu-bakr-zakaria",
            titleBn = "তাফসীর ড. আবু বকর যাকারিয়া",
            authorBn = "বাদশাহ ফাহাদ কুরআন কমপ্লেক্স"
        ),
        BengaliTafsirEdition(
            slug = "bn-tafisr-fathul-majid",
            titleBn = "তাফসীর ফাতহুল মাজীদ",
            authorBn = "আব্দুর রহমান বিন হাসান আলে-শায়খ"
        )
    )

    private const val PREFS_NAME = "deenlipi_quran_tafsir_prefs"
    private const val KEY_SECONDARY_TRANSLATION_ID = "secondary_translation_id"
    private const val KEY_TAFSIR_FONT_SP = "tafsir_font_size_sp"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSecondaryTranslationId(context: Context): String {
        return prefs(context).getString(KEY_SECONDARY_TRANSLATION_ID, SECONDARY_NONE) ?: SECONDARY_NONE
    }

    fun setSecondaryTranslationId(context: Context, id: String) {
        prefs(context).edit().putString(KEY_SECONDARY_TRANSLATION_ID, id).apply()
    }

    fun getSecondaryEdition(context: Context): BengaliTranslationEdition? {
        val id = getSecondaryTranslationId(context)
        return optionalSecondaryTranslations.firstOrNull { it.id == id }
    }

    fun getTafsirFontSizeSp(context: Context): Float {
        return prefs(context).getFloat(KEY_TAFSIR_FONT_SP, 15.5f).coerceIn(13f, 24f)
    }

    fun setTafsirFontSizeSp(context: Context, sp: Float) {
        prefs(context).edit().putFloat(KEY_TAFSIR_FONT_SP, sp.coerceIn(13f, 24f)).apply()
    }

    /**
     * Converts Deenlipi's Bangladeshi Imdadia Hafezi ayah numbering into standard
     * Tanzil/Quran.com numbering (Surah 1 starts Ayah 1 at Alhamdulillah = standard Ayah 2).
     */
    fun toStandardApiAyahNumber(surahNumber: Int, ayahNumberInSurah: Int): Int {
        return if (surahNumber == 1) {
            (ayahNumberInSurah + 1).coerceIn(2, 7)
        } else {
            ayahNumberInSurah.coerceAtLeast(1)
        }
    }

    private fun tafsirCacheFile(context: Context, slug: String, surahNumber: Int): File {
        val dir = File(context.applicationContext.filesDir, "quran_tafsir_cache/$slug")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "$surahNumber.json")
    }

    private fun translationCacheFile(context: Context, editionId: String, surahNumber: Int): File {
        val dir = File(context.applicationContext.filesDir, "quran_translation_cache/$editionId")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "$surahNumber.json")
    }

    fun isTafsirSurahCached(context: Context, slug: String, surahNumber: Int): Boolean {
        val file = tafsirCacheFile(context, slug, surahNumber)
        return file.exists() && file.length() > 10L
    }

    fun isTranslationSurahCached(context: Context, editionId: String, surahNumber: Int): Boolean {
        val file = translationCacheFile(context, editionId, surahNumber)
        return file.exists() && file.length() > 10L
    }

    /**
     * Loads a Surah's Bengali Tafsir map (standard ayah number -> clean plain text)
     * from offline disk cache first, downloading from jsDelivr CDN when online if missing.
     */
    suspend fun loadTafsirForSurah(
        context: Context,
        edition: BengaliTafsirEdition,
        surahNumber: Int,
        allowNetworkDownload: Boolean = true
    ): Result<Map<Int, String>> = withContext(Dispatchers.IO) {
        val cacheFile = tafsirCacheFile(context, edition.slug, surahNumber)
        if (cacheFile.exists() && cacheFile.length() > 10L) {
            val cachedRaw = runCatching { cacheFile.readText(Charsets.UTF_8) }.getOrNull()
            if (!cachedRaw.isNullOrBlank()) {
                val parsed = parseTafsirSurahJson(cachedRaw)
                if (parsed.isNotEmpty()) {
                    return@withContext Result.success(parsed)
                }
            }
        }

        if (!allowNetworkDownload) {
            return@withContext Result.failure(IllegalStateException("এই সূরার তাফসীর অফলাইনে ডাউনলোড করা নেই।"))
        }

        val url = "https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/${edition.slug}/$surahNumber.json"
        val rawJson = fetchUrlText(url)
            ?: return@withContext Result.failure(IllegalStateException("ইন্টারনেট সংযোগ পাওয়া যায়নি। অনলাইনে এসে ১ বার ডাউনলোড করলে পরে অফলাইনে পড়তে পারবেন।"))

        val parsed = parseTafsirSurahJson(rawJson)
        if (parsed.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("তাফসীরের তথ্য পড়া যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"))
        }

        runCatching { cacheFile.writeText(rawJson, Charsets.UTF_8) }
        Result.success(parsed)
    }

    /**
     * Loads a secondary Bengali translation map (standard 1-based ayah index -> clean plain text)
     * from offline disk cache first, downloading from Quran.com v4 API when online if missing.
     */
    suspend fun loadSecondaryTranslationForSurah(
        context: Context,
        edition: BengaliTranslationEdition,
        surahNumber: Int,
        allowNetworkDownload: Boolean = true
    ): Result<Map<Int, String>> = withContext(Dispatchers.IO) {
        val resourceId = edition.quranComResourceId
            ?: return@withContext Result.success(emptyMap())

        val cacheFile = translationCacheFile(context, edition.id, surahNumber)
        if (cacheFile.exists() && cacheFile.length() > 10L) {
            val cachedRaw = runCatching { cacheFile.readText(Charsets.UTF_8) }.getOrNull()
            if (!cachedRaw.isNullOrBlank()) {
                val parsed = parseQuranComTranslationJson(cachedRaw)
                if (parsed.isNotEmpty()) {
                    return@withContext Result.success(parsed)
                }
            }
        }

        if (!allowNetworkDownload) {
            return@withContext Result.failure(IllegalStateException("অনুবাদটি অফলাইনে সংরক্ষিত নেই।"))
        }

        val url = "https://api.quran.com/api/v4/quran/translations/$resourceId?chapter_number=$surahNumber"
        val rawJson = fetchUrlText(url)
            ?: return@withContext Result.failure(IllegalStateException("ইন্টারনেট সংযোগ না থাকায় বাড়তি অনুবাদ লোড করা যায়নি।"))

        val parsed = parseQuranComTranslationJson(rawJson)
        if (parsed.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("অনুবাদ লোড করা যায়নি।"))
        }

        runCatching { cacheFile.writeText(rawJson, Charsets.UTF_8) }
        Result.success(parsed)
    }

    /**
     * Parses BOTH spa5k/tafsir_api JSON formats safely:
     * - Top-level array: `[{"ayah": 1, "surah": 1, "text": "..."}]`
     * - Object wrapper: `{"ayahs": [{"ayah": 1, "surah": 1, "text": "..."}]}`
     */
    internal fun parseTafsirSurahJson(rawJson: String): Map<Int, String> {
        val trimmed = rawJson.trim()
        val array = runCatching {
            when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                trimmed.startsWith("{") -> JSONObject(trimmed).optJSONArray("ayahs")
                else -> null
            }
        }.getOrNull() ?: return emptyMap()

        val result = linkedMapOf<Int, String>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val ayahNo = obj.optInt("ayah", i + 1)
            val text = cleanHtmlToPlainText(obj.optString("text", ""))
            if (ayahNo > 0 && text.isNotBlank()) {
                val existing = result[ayahNo]
                result[ayahNo] = if (existing.isNullOrBlank()) text else "$existing\n\n$text"
            }
        }
        return result
    }

    /**
     * Parses Quran.com v4 `/quran/translations/{id}?chapter_number={s}` response:
     * `{"translations": [{"resource_id": 161, "text": "..."}, ...]}`
     */
    internal fun parseQuranComTranslationJson(rawJson: String): Map<Int, String> {
        val array = runCatching {
            JSONObject(rawJson.trim()).optJSONArray("translations")
        }.getOrNull() ?: return emptyMap()

        val result = linkedMapOf<Int, String>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val text = cleanHtmlToPlainText(obj.optString("text", ""))
            if (text.isNotBlank()) {
                result[i + 1] = text
            }
        }
        return result
    }

    private val supTagRegex = Regex("""<sup[^>]*>.*?</sup>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val breakTagRegex = Regex("""<(br\s*/?|/p|/div|/h[1-6])>""", RegexOption.IGNORE_CASE)
    private val anyHtmlTagRegex = Regex("""<[^>]+>""")
    private val multiBlankLinesRegex = Regex("""\n{3,}""")

    internal fun cleanHtmlToPlainText(raw: String): String {
        if (raw.isBlank()) return ""
        return raw
            .replace(supTagRegex, "")
            .replace(breakTagRegex, "\n")
            .replace(anyHtmlTagRegex, "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("\r\n", "\n")
            .replace(multiBlankLinesRegex, "\n\n")
            .trim()
    }

    private fun fetchUrlText(urlStr: String): String? {
        return runCatching {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12_000
                readTimeout = 18_000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "DeenlipiAndroid/1.1")
            }
            try {
                if (conn.responseCode in 200..299) {
                    conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } else {
                    null
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}
