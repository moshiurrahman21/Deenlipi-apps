package com.example.services

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.core.os.bundleOf
import java.util.Locale

enum class AudioContentType(val id: String, val labelBn: String) {
    QURAN_SURAH("QURAN", "কুরআন তিলাওয়াত"),
    ISLAMIC_NASHEED("NASHEED", "ইসলামিক নাশিদ ও গজল");

    companion object {
        fun fromId(id: String): AudioContentType =
            entries.firstOrNull { it.id == id } ?: QURAN_SURAH
    }
}

data class QuranReciterOption(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val styleBn: String,
    val basePath: String,
    val attributionNoteBn: String
) {
    fun buildSurahUrl(surahNumber: Int): String {
        val safeSurah = surahNumber.coerceIn(1, 114)
        return String.format(Locale.US, "%s/%03d.mp3", basePath.trimEnd('/'), safeSurah)
    }
}

data class NasheedTrack(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val artistBn: String,
    val artistEn: String,
    val categoryBn: String,
    val durationSeconds: Int,
    val licenseLabel: String,
    val attributionNoteBn: String,
    val streamUrl: String
)

object DinlipiAudioCatalog {

    val RECITERS: List<QuranReciterOption> = listOf(
        QuranReciterOption(
            id = "alafasy",
            nameBn = "শাইখ মিশারি রশিদ আল-আফাসি",
            nameEn = "Mishary Rashid Alafasy",
            styleBn = "সুললিত মুরাত্তাল",
            basePath = "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee",
            attributionNoteBn = "উৎস: QuranicAudio (মুরাত্তাল)"
        ),
        QuranReciterOption(
            id = "husary",
            nameBn = "শাইখ মাহমুদ খলিল আল-হুসারি",
            nameEn = "Mahmoud Khalil Al-Husary",
            styleBn = "তাজবিদ ও শিক্ষা উপযোগী",
            basePath = "https://download.quranicaudio.com/quran/mahmood_khaleel_al-husaree",
            attributionNoteBn = "উৎস: QuranicAudio (মুরাত্তাল)"
        ),
        QuranReciterOption(
            id = "abdul_basit",
            nameBn = "শাইখ আব্দুল বাসিত আব্দুস সামাদ",
            nameEn = "Abdul Basit Abdus Samad",
            styleBn = "ধীরস্থির মুরাত্তাল",
            basePath = "https://download.quranicaudio.com/quran/abdul_basit_murattal",
            attributionNoteBn = "উৎস: QuranicAudio (মুরাত্তাল)"
        )
    )

    val NASHEED_TRACKS: List<NasheedTrack> = listOf(
        NasheedTrack(
            id = "nasheed_alhamdulillah_jawad",
            titleBn = "আলহামদুলিল্লাহ (ভোকাল নাশিদ)",
            titleEn = "Alhamdulilah (Vocal Only Nasheed)",
            artistBn = "জাওয়াদ সাঈদ",
            artistEn = "Jawad Syed",
            categoryBn = "হামদ ও নাশিদ",
            durationSeconds = 189,
            licenseLabel = "CC BY 3.0 Unported",
            attributionNoteBn = "শিল্পী: Jawad Syed · লাইসেন্স: CC BY 3.0 (Wikimedia Commons)",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/9/90/Jawad_Syed_-_Alhamdulilah_%28Vocal_Only_Nasheed%29.flac"
        ),
        NasheedTrack(
            id = "nasheed_masnavi_ramazan",
            titleBn = "মসনবী-এ-রমযান (শান্ত আবৃত্তি)",
            titleEn = "Masnavi Ramazaan",
            artistBn = "সাঈদ হাতামজাদেহ ভার্মাজিয়ার",
            artistEn = "Saeed Hatamzadeh Varmazyar",
            categoryBn = "আধ্যাত্মিক আবৃত্তি",
            durationSeconds = 298,
            licenseLabel = "CC BY-SA 4.0",
            attributionNoteBn = "শিল্পী: Saeed Hatamzadeh Varmazyar · লাইসেন্স: CC BY-SA 4.0 (Wikimedia Commons)",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/d/d7/MasnaviRamazaan-BaazKhaani160.ogg"
        ),
        NasheedTrack(
            id = "nasheed_praise_before_dawn",
            titleBn = "সাহরির আহ্বান ও প্রশংসা",
            titleEn = "Praise God Before Dawn",
            artistBn = "উম্মাহ ভয়েস আর্কাইভ",
            artistEn = "Yyaabb (Wikimedia Archive)",
            categoryBn = "ভোরের মুনাজাত",
            durationSeconds = 193,
            licenseLabel = "CC BY-SA 4.0",
            attributionNoteBn = "রেকর্ডিং: Yyaabb · লাইসেন্স: CC BY-SA 4.0 (Wikimedia Commons)",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/9/96/Praise_God_before_dawn.wav"
        ),
        NasheedTrack(
            id = "adhan_aaqib_azeez",
            titleBn = "সুললিত আযান (হৃদয়স্পর্শী কণ্ঠ)",
            titleEn = "The Adhan — Call to Prayer",
            artistBn = "আকিব আজিজ",
            artistEn = "Aaqib Azeez",
            categoryBn = "আযান",
            durationSeconds = 86,
            licenseLabel = "CC BY-SA 4.0",
            attributionNoteBn = "মুয়াজ্জিন: Aaqib Azeez · লাইসেন্স: CC BY-SA 4.0 (Wikimedia Commons)",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/7/7d/The_Adhan_-_Muslim_Call_to_Prayer_-_Aaqib_Azeez.mp3"
        ),
        NasheedTrack(
            id = "adhan_maahur_saeed",
            titleBn = "মাকাম মাহুর আযান",
            titleEn = "Azaan Maahur",
            artistBn = "সাঈদ হাতামজাদেহ ভার্মাজিয়ার",
            artistEn = "Saeed Hatamzadeh Varmazyar",
            categoryBn = "আযান",
            durationSeconds = 168,
            licenseLabel = "CC BY-SA 4.0",
            attributionNoteBn = "মুয়াজ্জিন: Saeed Hatamzadeh Varmazyar · লাইসেন্স: CC BY-SA 4.0 (Wikimedia Commons)",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/a/ae/AzaanMaahur.ogg"
        ),
        NasheedTrack(
            id = "adhan_call_to_worship",
            titleBn = "ইবাদতের আহ্বান (ক্লাসিক আযান)",
            titleEn = "Islamic Call to Worship",
            artistBn = "ওপেন আর্কাইভ কালেকশন",
            artistEn = "Wikimedia Commons Audio",
            categoryBn = "আযান",
            durationSeconds = 210,
            licenseLabel = "CC BY-SA 4.0",
            attributionNoteBn = "উৎস: Wikimedia Commons · লাইসেন্স: CC BY-SA 4.0",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/d/d2/Islamic_call_to_worship.oga"
        )
    )

    fun findReciter(reciterId: String): QuranReciterOption =
        RECITERS.firstOrNull { it.id == reciterId } ?: RECITERS.first()

    fun findNasheed(trackId: String): NasheedTrack? =
        NASHEED_TRACKS.firstOrNull { it.id == trackId }

    fun buildQuranMediaItem(surah: SurahMeta, reciter: QuranReciterOption): MediaItem {
        val extras = bundleOf(
            EXTRA_CONTENT_TYPE to AudioContentType.QURAN_SURAH.id,
            EXTRA_TRACK_ID to "quran_${reciter.id}_${surah.number}",
            EXTRA_SURAH_NUMBER to surah.number,
            EXTRA_RECITER_ID to reciter.id,
            EXTRA_TITLE_BN to "সূরা ${surah.nameBn}",
            EXTRA_SUBTITLE_BN to "${reciter.nameBn} • ${surah.meaningBn}",
            EXTRA_ATTRIBUTION_BN to reciter.attributionNoteBn
        )
        val metadata = MediaMetadata.Builder()
            .setTitle("সূরা ${surah.nameBn} (${surah.nameAr})")
            .setArtist(reciter.nameBn)
            .setAlbumTitle("আল-কুরআনুল কারিম")
            .setExtras(extras)
            .build()
        return MediaItem.Builder()
            .setMediaId("quran_${reciter.id}_${surah.number}")
            .setUri(reciter.buildSurahUrl(surah.number))
            .setMediaMetadata(metadata)
            .build()
    }

    fun buildNasheedMediaItem(track: NasheedTrack): MediaItem {
        val extras = bundleOf(
            EXTRA_CONTENT_TYPE to AudioContentType.ISLAMIC_NASHEED.id,
            EXTRA_TRACK_ID to track.id,
            EXTRA_SURAH_NUMBER to 1,
            EXTRA_RECITER_ID to track.artistEn,
            EXTRA_TITLE_BN to track.titleBn,
            EXTRA_SUBTITLE_BN to "${track.artistBn} • ${track.categoryBn}",
            EXTRA_ATTRIBUTION_BN to track.attributionNoteBn
        )
        val metadata = MediaMetadata.Builder()
            .setTitle(track.titleBn)
            .setArtist(track.artistBn)
            .setAlbumTitle("দিনলিপি ইসলামিক অডিও")
            .setExtras(extras)
            .build()
        return MediaItem.Builder()
            .setMediaId(track.id)
            .setUri(track.streamUrl)
            .setMediaMetadata(metadata)
            .build()
    }

    const val EXTRA_CONTENT_TYPE = "dinlipi_audio_type"
    const val EXTRA_TRACK_ID = "dinlipi_track_id"
    const val EXTRA_SURAH_NUMBER = "dinlipi_surah_number"
    const val EXTRA_RECITER_ID = "dinlipi_reciter_id"
    const val EXTRA_TITLE_BN = "dinlipi_title_bn"
    const val EXTRA_SUBTITLE_BN = "dinlipi_subtitle_bn"
    const val EXTRA_ATTRIBUTION_BN = "dinlipi_attribution_bn"
}

