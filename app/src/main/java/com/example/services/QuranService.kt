package com.example.services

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
        return try {
            val json = context.assets.open("quran/surahs/$surahNumber.json").bufferedReader().use { it.readText() }
            surahDetailAdapter.fromJson(json)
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
        val a = String.format("%03d", ayahNumberInSurah)
        return "https://everyayah.com/data/Alafasy_128kbps/$s$a.mp3"
    }
}
