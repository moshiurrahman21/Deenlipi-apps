package com.iqra.deenlipi.services

import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import java.util.Locale

enum class AudioContentType(val id: String, val labelBn: String) {
    QURAN_SURAH("QURAN", "কুরআন তিলাওয়াত"),
    ISLAMIC_NASHEED("NASHEED", "সুললিত আযান (ওপেন লাইসেন্স)");

    companion object {
        fun fromId(id: String): AudioContentType =
            entries.firstOrNull { it.id == id } ?: QURAN_SURAH
    }
}

enum class AudioAuditStatus(val id: String, val labelBn: String) {
    VERIFIED_OPEN("VERIFIED_OPEN", "যাচাইকৃত ওপেন লাইসেন্স"),
    VERIFIED_SHARE_ALIKE("VERIFIED_SHARE_ALIKE", "যাচাইকৃত ShareAlike (অপরিবর্তিত স্ট্রিমিং)"),
    UNVERIFIED("UNVERIFIED", "অযাচাইকৃত / পৃথকীকৃত")
}

data class QuranReciterOption(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val styleBn: String,
    val basePath: String,
    val sourceName: String,
    val sourcePageUrl: String,
    val attributionNoteBn: String
) {
    fun buildSurahUrl(surahNumber: Int): String {
        val safeSurah = surahNumber.coerceIn(1, 114)
        return String.format(Locale.US, "%s/%03d.mp3", basePath.trimEnd('/'), safeSurah)
    }
}

data class QuranAudioEntry(
    val reciterId: String,
    val reciterNameBn: String,
    val surahNumber: Int,
    val surahNameBn: String,
    val surahNameEn: String,
    val streamUrl: String
)

data class QuranCatalogValidationResult(
    val reciterCount: Int,
    val surahCount: Int,
    val totalEntries: Int,
    val uniqueUrlCount: Int,
    val errors: List<String>
) {
    val isValid: Boolean get() = errors.isEmpty() && totalEntries == reciterCount * surahCount
}

data class NasheedTrack(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val originalFilename: String,
    val artistBn: String,
    val artistEn: String,
    val creatorCredit: String,
    val categoryBn: String,
    val durationSeconds: Int,
    val durationVerified: Boolean,
    val licenseLabel: String,
    val licenseUrl: String,
    val sourcePageUrl: String,
    val streamUrl: String,
    val modificationNoticeBn: String,
    val attributionNoteBn: String,
    val auditStatus: AudioAuditStatus,
    val auditNotesBn: String = ""
)

object DeenlipiAudioCatalog {

    val RECITERS: List<QuranReciterOption> = listOf(
        QuranReciterOption(
            id = "alafasy",
            nameBn = "শাইখ মিশারি রশিদ আল-আফাসি",
            nameEn = "Mishary Rashid Alafasy",
            styleBn = "সুললিত মুরাত্তাল",
            basePath = "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee",
            sourceName = "QuranicAudio.com (Hafs 'an Asim Murattal)",
            sourcePageUrl = "https://quranicaudio.com/quran/5",
            attributionNoteBn = "ক্বারী: শাইখ মিশারি রশিদ আল-আফাসি · হাফস 'আন আসিম (মুরাত্তাল)"
        ),
        QuranReciterOption(
            id = "yasser_dosari",
            nameBn = "শাইখ ইয়াসির আল-দোসরি",
            nameEn = "Yasser Al-Dosari",
            styleBn = "হৃদয়স্পর্শী হারামাইন তেলাওয়াত",
            basePath = "https://download.quranicaudio.com/quran/yasser_ad-dussary",
            sourceName = "QuranicAudio.com (Hafs 'an Asim Murattal)",
            sourcePageUrl = "https://quranicaudio.com/quran/104",
            attributionNoteBn = "ক্বারী: শাইখ ইয়াসির আল-দোসরি · হাফস 'আন আসিম (মুরাত্তাল)"
        ),
        QuranReciterOption(
            id = "maher_muaiqly",
            nameBn = "শাইখ মাহের আল-মুয়াইকলি",
            nameEn = "Maher Al-Muaiqly",
            styleBn = "মধুর ও প্রশান্ত কণ্ঠ",
            basePath = "https://download.quranicaudio.com/quran/maher_256",
            sourceName = "QuranicAudio.com (Hafs 'an Asim Murattal)",
            sourcePageUrl = "https://quranicaudio.com/quran/65",
            attributionNoteBn = "ক্বারী: শাইখ মাহের আল-মুয়াইকলি · হাফস 'আন আসিম (মুরাত্তাল)"
        ),
        QuranReciterOption(
            id = "nasser_qatami",
            nameBn = "শাইখ নাসের আল-কাতামি",
            nameEn = "Nasser Al-Qatami",
            styleBn = "আবেগঘন ও সুললিত কণ্ঠ",
            basePath = "https://download.quranicaudio.com/quran/nasser_bin_ali_alqatami",
            sourceName = "QuranicAudio.com (Hafs 'an Asim Murattal)",
            sourcePageUrl = "https://quranicaudio.com/quran/118",
            attributionNoteBn = "ক্বারী: শাইখ নাসের আল-কাতামি · হাফস 'আন আসিম (মুরাত্তাল)"
        ),
        QuranReciterOption(
            id = "sudais",
            nameBn = "শাইখ আবদুর রহমান আস-সুদাইস",
            nameEn = "Abdul Rahman Al-Sudais",
            styleBn = "মসজিদুল হারাম (মক্কা)",
            basePath = "https://download.quranicaudio.com/quran/abdurrahmaan_as-sudays",
            sourceName = "QuranicAudio.com (Hafs 'an Asim Murattal)",
            sourcePageUrl = "https://quranicaudio.com/quran/3",
            attributionNoteBn = "ক্বারী: শাইখ আবদুর রহমান আস-সুদাইস · হাফস 'আন আসিম (মুরাত্তাল)"
        ),
        QuranReciterOption(
            id = "bandar_baleela",
            nameBn = "শাইখ বন্দর বালিলাহ",
            nameEn = "Bandar Baleela",
            styleBn = "মিষ্টি ও সুস্পষ্ট হারামাইন কণ্ঠ",
            basePath = "https://server6.mp3quran.net/balilah",
            sourceName = "MP3Quran.net (Hafs 'an Asim Murattal)",
            sourcePageUrl = "https://mp3quran.net/eng/balilah",
            attributionNoteBn = "ক্বারী: শাইখ বন্দর বালিলাহ · হাফস 'আন আসিম (মুরাত্তাল)"
        ),
        QuranReciterOption(
            id = "husary",
            nameBn = "শাইখ মাহমুদ খলিল আল-হুসারি",
            nameEn = "Mahmoud Khalil Al-Husary",
            styleBn = "তাজবিদ ও শিক্ষা উপযোগী",
            basePath = "https://download.quranicaudio.com/quran/mahmood_khaleel_al-husaree",
            sourceName = "QuranicAudio.com (Hafs 'an Asim Murattal)",
            sourcePageUrl = "https://quranicaudio.com/quran/6",
            attributionNoteBn = "ক্বারী: শাইখ মাহমুদ খলিল আল-হুসারি · হাফস 'আন আসিম (মুরাত্তাল)"
        ),
        QuranReciterOption(
            id = "abdul_basit",
            nameBn = "শাইখ আব্দুল বাসিত আব্দুস সামাদ",
            nameEn = "Abdul Basit Abdus Samad",
            styleBn = "ধীরস্থির মুরাত্তাল",
            basePath = "https://download.quranicaudio.com/quran/abdul_basit_murattal",
            sourceName = "QuranicAudio.com (Hafs 'an Asim Murattal)",
            sourcePageUrl = "https://quranicaudio.com/quran/1",
            attributionNoteBn = "ক্বারী: শাইখ আব্দুল বাসিত আব্দুস সামাদ · হাফস 'আন আসিম (মুরাত্তাল)"
        )
    )

    /**
     * Curated production tracks whose Wikimedia Commons creator, license, and description were audited.
     * Per copyright-safety and user preference, all Nasheed songs have been removed — leaving only
     * verified open-licensed Adhan calls streamed unmodified from canonical HTTPS URLs.
     */
    val NASHEED_TRACKS: List<NasheedTrack> = listOf(
        NasheedTrack(
            id = "adhan_aaqib_azeez",
            titleBn = "সুললিত আযান (হৃদয়স্পর্শী কণ্ঠ)",
            titleEn = "The Adhan — Call to Prayer",
            originalFilename = "The_Adhan_-_Muslim_Call_to_Prayer_-_Aaqib_Azeez.mp3",
            artistBn = "আকিব আজিজ (আপলোড: Atcovi)",
            artistEn = "Aaqib Azeez (Uploader: User:Atcovi)",
            creatorCredit = "Aaqib Azeez / Wikimedia User:Atcovi (Own Work, 2020-12-23)",
            categoryBn = "আযান",
            durationSeconds = 90,
            durationVerified = false,
            licenseLabel = "CC BY-SA 4.0",
            licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0/",
            sourcePageUrl = "https://commons.wikimedia.org/wiki/File:The_Adhan_-_Muslim_Call_to_Prayer_-_Aaqib_Azeez.mp3",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/7/7d/The_Adhan_-_Muslim_Call_to_Prayer_-_Aaqib_Azeez.mp3",
            modificationNoticeBn = "অপরিবর্তিত (সরাসরি মূল অডিও স্ট্রিম)",
            attributionNoteBn = "মুয়াজ্জিন: Aaqib Azeez (Commons: Atcovi) · লাইসেন্স: CC BY-SA 4.0",
            auditStatus = AudioAuditStatus.VERIFIED_SHARE_ALIKE,
            auditNotesBn = "MPEG1 Layer III ১২৮ kbps (আনুমানিক ৯০.৫ সেকেন্ড); সম্পূর্ণ শ্রবণ যাচাই শারীরিক ডিভাইসে মুলতুবি।"
        ),
        NasheedTrack(
            id = "adhan_maahur_saeed",
            titleBn = "মাকাম মাহুর আযান",
            titleEn = "Azaan Maahur",
            originalFilename = "AzaanMaahur.ogg",
            artistBn = "সাঈদ হাতামজাদেহ ভার্মাজিয়ার",
            artistEn = "Saeed Hatamzadeh-Varmazyar",
            creatorCredit = "Saeed Hatamzadeh-Varmazyar (Commons Own Work, 2015-10-10)",
            categoryBn = "আযান",
            durationSeconds = 168,
            durationVerified = true,
            licenseLabel = "CC BY-SA 4.0",
            licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0/",
            sourcePageUrl = "https://commons.wikimedia.org/wiki/File:AzaanMaahur.ogg",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/a/ae/AzaanMaahur.ogg",
            modificationNoticeBn = "অপরিবর্তিত (সরাসরি মূল অডিও স্ট্রিম)",
            attributionNoteBn = "মুয়াজ্জিন: Saeed Hatamzadeh-Varmazyar · লাইসেন্স: CC BY-SA 4.0 · উৎস: Wikimedia Commons",
            auditStatus = AudioAuditStatus.VERIFIED_SHARE_ALIKE,
            auditNotesBn = "১৬৮.০০ সেকেন্ডের স্ব-রেকর্ডকৃত আযান (মাকাম মাহুর)।"
        )
    )

    /**
     * Tracks isolated from the production audio library during Sprint 2.9 QA audit due to content mismatch,
     * omitted/ambiguous authorship, or unverified audio contents. Do NOT surface in playable production UI.
     */
    val QUARANTINED_UNVERIFIED_TRACKS: List<NasheedTrack> = listOf(
        NasheedTrack(
            id = "nasheed_praise_before_dawn",
            titleBn = "সাহরির আহ্বান ও প্রশংসা [পৃথকীকৃত]",
            titleEn = "Praise God Before Dawn",
            originalFilename = "Praise_God_before_dawn.wav",
            artistBn = "User:Yyaabb",
            artistEn = "User:Yyaabb",
            creatorCredit = "Wikimedia User:Yyaabb (2022-08-22)",
            categoryBn = "অযাচাইকৃত",
            durationSeconds = 0,
            durationVerified = false,
            licenseLabel = "UNVERIFIED (সন্দেহমুক্ত শ্রবণ যাচাই অসম্পূর্ণ)",
            licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0/",
            sourcePageUrl = "https://commons.wikimedia.org/wiki/File:Praise_God_before_dawn.wav",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/9/96/Praise_God_before_dawn.wav",
            modificationNoticeBn = "প্রোডাকশন লাইব্রেরিতে নিষ্ক্রিয়",
            attributionNoteBn = "পৃথকীকৃত: মানব শ্রবণ ও বাদ্যযন্ত্রমুক্তি যাচাই বাকি (১৭ মেগাবাইট WAV)",
            auditStatus = AudioAuditStatus.UNVERIFIED,
            auditNotesBn = "১) কোডে স্রষ্টা User:Yyaabb-এর বদলে ভুলভাবে 'উম্মাহ ভয়েস আর্কাইভ' লেখা ছিল; ২) 'Islamic heritage special in yemen' বর্ণনায় বাদ্যযন্ত্র আছে কি না তা শ্রবণ যাচাই ছাড়া অনিশ্চিত; ৩) ১৭.০৫ মেগাবাইট আনকম্প্রেসড WAV।"
        ),
        NasheedTrack(
            id = "adhan_call_to_worship",
            titleBn = "ইবাদতের আহ্বান [পৃথকীকৃত]",
            titleEn = "Islamic Call to Worship",
            originalFilename = "Islamic_call_to_worship.oga",
            artistBn = "User:Mahfoudou",
            artistEn = "User:Mahfoudou",
            creatorCredit = "Wikimedia User:Mahfoudou (2017-11-23)",
            categoryBn = "অযাচাইকৃত",
            durationSeconds = 210,
            durationVerified = true,
            licenseLabel = "UNVERIFIED (বিষয়বস্তু অসামঞ্জস্য)",
            licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0/",
            sourcePageUrl = "https://commons.wikimedia.org/wiki/File:Islamic_call_to_worship.oga",
            streamUrl = "https://upload.wikimedia.org/wikipedia/commons/d/d2/Islamic_call_to_worship.oga",
            modificationNoticeBn = "প্রোডাকশন লাইব্রেরিতে নিষ্ক্রিয়",
            attributionNoteBn = "পৃথকীকৃত: বিবরণে 'نظرة عن تعريف الأذان ومشروعيّته' (আযান বিষয়ক আলোচনা) — ক্লাসিক আযান নয়",
            auditStatus = AudioAuditStatus.UNVERIFIED,
            auditNotesBn = "১) মূল আরবি বিবরণে এটি আযানের সংজ্ঞা ও শরিয়াহ ভিত্তির আলোচনা (সম্ভবত লেকচার), অথচ অ্যাপে 'ক্লাসিক আযান' শিরোনাম ছিল; ২) স্রষ্টা User:Mahfoudou-কে ক্রেডিট দেওয়া হয়নি।"
        )
    )

    fun allQuranAudioEntries(surahs: List<SurahMeta>): List<QuranAudioEntry> {
        if (surahs.isEmpty()) return emptyList()
        return RECITERS.flatMap { reciter ->
            surahs.map { surah ->
                QuranAudioEntry(
                    reciterId = reciter.id,
                    reciterNameBn = reciter.nameBn,
                    surahNumber = surah.number,
                    surahNameBn = surah.nameBn,
                    surahNameEn = surah.nameEn,
                    streamUrl = reciter.buildSurahUrl(surah.number)
                )
            }
        }
    }

    fun validateQuranCatalog(surahs: List<SurahMeta>): QuranCatalogValidationResult {
        val errors = mutableListOf<String>()
        if (surahs.size != 114) {
            errors.add("Expected 114 surahs in metadata, found ${surahs.size}")
        }
        val entries = allQuranAudioEntries(surahs)
        val seenUrls = mutableSetOf<String>()
        val seenReciterSurah = mutableSetOf<String>()

        entries.forEach { entry ->
            if (entry.surahNumber !in 1..114) {
                errors.add("Invalid surah number ${entry.surahNumber} for reciter ${entry.reciterId}")
            }
            if (entry.surahNameBn.isBlank() || entry.surahNameEn.isBlank()) {
                errors.add("Blank surah name at ${entry.reciterId}:${entry.surahNumber}")
            }
            if (!entry.streamUrl.startsWith("https://")) {
                errors.add("Non-HTTPS stream URL at ${entry.reciterId}:${entry.surahNumber}: ${entry.streamUrl}")
            }
            val expectedSuffix = String.format(Locale.US, "/%03d.mp3", entry.surahNumber)
            if (!entry.streamUrl.endsWith(expectedSuffix)) {
                errors.add("Mismatched surah padding in URL ${entry.streamUrl} (expected $expectedSuffix)")
            }
            val key = "${entry.reciterId}:${entry.surahNumber}"
            if (!seenReciterSurah.add(key)) {
                errors.add("Duplicate reciter-surah entry $key")
            }
            if (!seenUrls.add(entry.streamUrl)) {
                errors.add("Duplicate audio URL ${entry.streamUrl}")
            }
        }

        RECITERS.forEach { r ->
            if (!r.basePath.startsWith("https://")) {
                errors.add("Reciter ${r.id} has non-HTTPS basePath")
            }
        }

        return QuranCatalogValidationResult(
            reciterCount = RECITERS.size,
            surahCount = surahs.size,
            totalEntries = entries.size,
            uniqueUrlCount = seenUrls.size,
            errors = errors
        )
    }

    fun findReciter(reciterId: String): QuranReciterOption =
        RECITERS.firstOrNull { it.id == reciterId } ?: RECITERS.first()

    fun findNasheed(trackId: String): NasheedTrack? =
        NASHEED_TRACKS.firstOrNull { it.id == trackId }

    fun buildQuranMediaItem(
        surah: SurahMeta,
        reciter: QuranReciterOption,
        localUri: String? = null
    ): MediaItem {
        val isOffline = !localUri.isNullOrBlank()
        val extras = Bundle().apply {
            putString(EXTRA_CONTENT_TYPE, AudioContentType.QURAN_SURAH.id)
            putString(EXTRA_TRACK_ID, "quran_${reciter.id}_${surah.number}")
            putInt(EXTRA_SURAH_NUMBER, surah.number)
            putString(EXTRA_RECITER_ID, reciter.id)
            putString(EXTRA_TITLE_BN, "সূরা ${surah.nameBn}")
            putString(
                EXTRA_SUBTITLE_BN,
                if (isOffline) "${reciter.nameBn} • অফলাইন • ${surah.meaningBn}"
                else "${reciter.nameBn} • ${surah.meaningBn}"
            )
            putString(EXTRA_ATTRIBUTION_BN, reciter.attributionNoteBn)
            putBoolean(EXTRA_IS_OFFLINE, isOffline)
        }
        val metadata = MediaMetadata.Builder()
            .setTitle("সূরা ${surah.nameBn} (${surah.nameAr})")
            .setArtist(reciter.nameBn)
            .setAlbumTitle("আল-কুরআনুল কারিম · দ্বীনলিপি")
            .setAlbumArtist("দ্বীনলিপি")
            .setArtworkUri(android.net.Uri.parse("android.resource://com.iqra.deenlipi/drawable/ic_deenlipi_logo"))
            .setExtras(extras)
            .build()
        return MediaItem.Builder()
            .setMediaId("quran_${reciter.id}_${surah.number}")
            .setUri(localUri ?: reciter.buildSurahUrl(surah.number))
            .setMediaMetadata(metadata)
            .build()
    }

    fun buildQuranAyahMediaItem(
        surahNumber: Int,
        surahNameBn: String,
        surahNameAr: String,
        totalAyahs: Int,
        ayahNumberInSurah: Int
    ): MediaItem {
        val bnDigits = com.iqra.deenlipi.config.BengaliFormat.number(ayahNumberInSurah)
        val totalBn = com.iqra.deenlipi.config.BengaliFormat.number(totalAyahs)
        val reciter = findReciter("alafasy")
        val trackId = "quran_ayah_${surahNumber}_$ayahNumberInSurah"
        val extras = Bundle().apply {
            putString(EXTRA_CONTENT_TYPE, AudioContentType.QURAN_SURAH.id)
            putString(EXTRA_TRACK_ID, trackId)
            putInt(EXTRA_SURAH_NUMBER, surahNumber)
            putInt(EXTRA_AYAH_NUMBER, ayahNumberInSurah)
            putInt(EXTRA_AYAH_TOTAL, totalAyahs)
            putString(EXTRA_RECITER_ID, reciter.id)
            putString(EXTRA_TITLE_BN, "সূরা $surahNameBn · আয়াত $bnDigits")
            putString(EXTRA_SUBTITLE_BN, "${reciter.nameBn} • আয়াত $bnDigits/$totalBn")
            putString(EXTRA_ATTRIBUTION_BN, reciter.attributionNoteBn)
            putBoolean(EXTRA_IS_OFFLINE, false)
        }
        val metadata = MediaMetadata.Builder()
            .setTitle("সূরা $surahNameBn ($surahNameAr) · আয়াত $bnDigits")
            .setArtist(reciter.nameBn)
            .setAlbumTitle("আল-কুরআনুল কারিম · দ্বীনলিপি")
            .setAlbumArtist("দ্বীনলিপি")
            .setArtworkUri(android.net.Uri.parse("android.resource://com.iqra.deenlipi/drawable/ic_deenlipi_logo"))
            .setExtras(extras)
            .build()
        return MediaItem.Builder()
            .setMediaId(trackId)
            .setUri(QuranService.getAudioUrl(surahNumber, ayahNumberInSurah))
            .setMediaMetadata(metadata)
            .build()
    }

    fun buildNasheedMediaItem(track: NasheedTrack): MediaItem {
        val extras = Bundle().apply {
            putString(EXTRA_CONTENT_TYPE, AudioContentType.ISLAMIC_NASHEED.id)
            putString(EXTRA_TRACK_ID, track.id)
            putInt(EXTRA_SURAH_NUMBER, 1)
            putString(EXTRA_RECITER_ID, track.artistEn)
            putString(EXTRA_TITLE_BN, track.titleBn)
            putString(EXTRA_SUBTITLE_BN, "${track.artistBn} • ${track.categoryBn}")
            putString(EXTRA_ATTRIBUTION_BN, track.attributionNoteBn)
        }
        val metadata = MediaMetadata.Builder()
            .setTitle(track.titleBn)
            .setArtist(track.artistBn)
            .setAlbumTitle("দ্বীনলিপি ইসলামিক অডিও")
            .setAlbumArtist("দ্বীনলিপি")
            .setArtworkUri(android.net.Uri.parse("android.resource://com.iqra.deenlipi/drawable/ic_deenlipi_logo"))
            .setExtras(extras)
            .build()
        return MediaItem.Builder()
            .setMediaId(track.id)
            .setUri(track.streamUrl)
            .setMediaMetadata(metadata)
            .build()
    }

    const val EXTRA_CONTENT_TYPE = "deenlipi_audio_type"
    const val EXTRA_TRACK_ID = "deenlipi_track_id"
    const val EXTRA_SURAH_NUMBER = "deenlipi_surah_number"
    const val EXTRA_AYAH_NUMBER = "deenlipi_ayah_number"
    const val EXTRA_AYAH_TOTAL = "deenlipi_ayah_total"
    const val EXTRA_RECITER_ID = "deenlipi_reciter_id"
    const val EXTRA_TITLE_BN = "deenlipi_title_bn"
    const val EXTRA_SUBTITLE_BN = "deenlipi_subtitle_bn"
    const val EXTRA_ATTRIBUTION_BN = "deenlipi_attribution_bn"
    const val EXTRA_IS_OFFLINE = "deenlipi_is_offline"
}
