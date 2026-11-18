package com.example.services

import com.example.config.BengaliFormat

/**
 * Metadata and navigation mapping for the standard 15-Line Hafezi Quran Mus'haf.
 * Total PDF pages: 614
 * - Page 1: কভার / শিরোনাম (Cover / Front Title)
 * - Page 2: তিলাওয়াতের আদব ও দুআ (Adab & Dua before Tilawat)
 * - Pages 3..613: Complete 30 Paras / 114 Surahs (exactly 611 standard Hafezi pages)
 * - Page 614: খতমুল কুরআন দুআ (Dua Khatm-ul-Quran)
 */
data class HafeziPageMeta(
    val pdfPageNumber: Int,          // 1..614
    val quranPageNumber: Int?,       // 1..611 (null for cover, intro, khatam)
    val juzNumber: Int?,             // 1..30
    val juzNameBn: String?,
    val juzNameAr: String?,
    val primarySurahNumber: Int?,
    val primarySurahNameBn: String?,
    val primarySurahNameAr: String?,
    val displayTitleBn: String,
    val displaySubtitleBn: String
)

data class HafeziJuzInfo(
    val juzNumber: Int,
    val nameBn: String,
    val nameAr: String,
    val startPdfPage: Int,
    val endPdfPage: Int
)

data class HafeziSurahInfo(
    val surahNumber: Int,
    val nameBn: String,
    val nameAr: String,
    val startPdfPage: Int
)

object HafeziPageMapping {
    const val TOTAL_PDF_PAGES = 614
    const val FIRST_QURAN_PDF_PAGE = 3
    const val LAST_QURAN_PDF_PAGE = 613
    const val TOTAL_QURAN_PAGES = 611
    const val COVER_PDF_PAGE = 1
    const val INTRO_PDF_PAGE = 2
    const val KHATMUL_QURAN_PDF_PAGE = 614

    val JUZ_LIST: List<HafeziJuzInfo> = listOf(
        HafeziJuzInfo(1, "আলিফ-লাম-মীম", "الم", 3, 22),
        HafeziJuzInfo(2, "সাইয়াকূলু", "سَيَقُولُ", 23, 42),
        HafeziJuzInfo(3, "তিলকার রুসুলু", "تِلْكَ الرُّسُلُ", 43, 62),
        HafeziJuzInfo(4, "লান তানালূ / কুলুত ত্বয়ামু", "كُلُّ الطَّعَامِ", 63, 82),
        HafeziJuzInfo(5, "ওয়াল মুহসানাতু", "وَالْمُحْصَنَاتُ", 83, 102),
        HafeziJuzInfo(6, "লা ইউহিব্বুল্লাহু", "لَا يُحِبُّ اللَّهُ", 103, 122),
        HafeziJuzInfo(7, "ওয়া ইযা সামিঊ", "وَإِذَا سَمِعُوا", 123, 142),
        HafeziJuzInfo(8, "ওয়া লাও আন্নানা", "وَلَوْ أَنَّنَا", 143, 162),
        HafeziJuzInfo(9, "ক্বলাল মালাউ", "قَالَ الْمَلَأُ", 163, 182),
        HafeziJuzInfo(10, "ওয়া'লামূ", "وَاعْلَمُوا", 183, 202),
        HafeziJuzInfo(11, "ইয়া'তাযিরূনা", "يَعْتَذِرُونَ", 203, 222),
        HafeziJuzInfo(12, "ওয়া মা মিন দা-ব্বাহ", "وَمَا مِنْ دَابَّةٍ", 223, 242),
        HafeziJuzInfo(13, "ওয়া মা উবাররিউ", "وَمَا أُبَرِّئُ", 243, 262),
        HafeziJuzInfo(14, "রুবামা", "رُبَمَا", 263, 282),
        HafeziJuzInfo(15, "সুবহানাল্লাযী", "سُبْحَانَ الَّذِي", 283, 302),
        HafeziJuzInfo(16, "ক্বলা আলাম", "قَالَ أَلَمْ", 303, 322),
        HafeziJuzInfo(17, "ইক্বতারাবা", "اقْتَرَبَ", 323, 342),
        HafeziJuzInfo(18, "ক্বদ আফলাহা", "قَدْ أَفْلَحَ", 343, 362),
        HafeziJuzInfo(19, "ওয়া ক্বলাল্লাযীনা", "وَقَالَ الَّذِينَ", 363, 382),
        HafeziJuzInfo(20, "আম্মান খলাক্ব", "أَمَّنْ خَلَقَ", 383, 402),
        HafeziJuzInfo(21, "উতলু মা ঊহিয়া", "اتْلُ مَا أُوحِيَ", 403, 422),
        HafeziJuzInfo(22, "ওয়া মাই ইয়াক্বনুত", "وَمَنْ يَقْنُتْ", 423, 442),
        HafeziJuzInfo(23, "ওয়া মালিয়া", "وَمَا لِيَ", 443, 462),
        HafeziJuzInfo(24, "ফামান আজলামু", "فَمَنْ أَظْلَمُ", 463, 482),
        HafeziJuzInfo(25, "ইলাইহি ইউরাদ্দু", "إِلَيْهِ يُرَدُّ", 483, 502),
        HafeziJuzInfo(26, "হা-মীম", "حم", 503, 522),
        HafeziJuzInfo(27, "ক্বলা ফামা খত্ববুকুম", "قَالَ فَمَا خَطْبُكُمْ", 523, 542),
        HafeziJuzInfo(28, "ক্বদ সামিআল্লাহু", "قَدْ سَمِعَ اللَّهُ", 543, 562),
        HafeziJuzInfo(29, "তাবারকাল্লাযী", "تَبَارَكَ الَّذِي", 563, 582),
        HafeziJuzInfo(30, "আম্মা ইয়াতাসা-আলূন", "عَمَّ", 583, 613)
    )

    val SURAH_START_PAGES: Map<Int, Int> = mapOf(
        1 to 3, 2 to 3, 3 to 52, 4 to 79, 5 to 108, 6 to 130, 7 to 153, 8 to 179, 9 to 189, 10 to 210,
        11 to 223, 12 to 237, 13 to 251, 14 to 257, 15 to 264, 16 to 269, 17 to 284, 18 to 295, 19 to 307, 20 to 314,
        21 to 324, 22 to 334, 23 to 344, 24 to 352, 25 to 361, 26 to 369, 27 to 379, 28 to 387, 29 to 398, 30 to 406,
        31 to 413, 32 to 417, 33 to 420, 34 to 430, 35 to 436, 36 to 442, 37 to 448, 38 to 455, 39 to 460, 40 to 469,
        41 to 479, 42 to 485, 43 to 491, 44 to 498, 45 to 501, 46 to 504, 47 to 509, 48 to 513, 49 to 517, 50 to 520,
        51 to 522, 52 to 525, 53 to 528, 54 to 530, 55 to 533, 56 to 536, 57 to 539, 58 to 544, 59 to 547, 60 to 551,
        61 to 553, 62 to 555, 63 to 556, 64 to 558, 65 to 560, 66 to 562, 67 to 564, 68 to 566, 69 to 568, 70 to 570,
        71 to 572, 72 to 574, 73 to 576, 74 to 577, 75 to 579, 76 to 580, 77 to 582, 78 to 584, 79 to 585, 80 to 587,
        81 to 588, 82 to 589, 83 to 589, 84 to 591, 85 to 592, 86 to 593, 87 to 593, 88 to 594, 89 to 595, 90 to 596,
        91 to 597, 92 to 597, 93 to 598, 94 to 598, 95 to 599, 96 to 599, 97 to 600, 98 to 600, 99 to 601, 100 to 601,
        101 to 602, 102 to 602, 103 to 603, 104 to 603, 105 to 603, 106 to 604, 107 to 604, 108 to 604, 109 to 605,
        110 to 605, 111 to 605, 112 to 606, 113 to 606, 114 to 606
    )

    fun getJuzNumberForPage(pdfPage: Int): Int? {
        if (pdfPage !in FIRST_QURAN_PDF_PAGE..LAST_QURAN_PDF_PAGE) return null
        val juz = ((pdfPage - FIRST_QURAN_PDF_PAGE) / 20) + 1
        return juz.coerceIn(1, 30)
    }

    fun getJuzInfo(juzNumber: Int): HafeziJuzInfo? {
        return JUZ_LIST.getOrNull(juzNumber - 1)
    }

    fun getStartPageForJuz(juzNumber: Int): Int {
        val clamped = juzNumber.coerceIn(1, 30)
        return JUZ_LIST[clamped - 1].startPdfPage
    }

    fun getStartPageForSurah(surahNumber: Int): Int {
        return SURAH_START_PAGES[surahNumber] ?: FIRST_QURAN_PDF_PAGE
    }

    /**
     * Converts a printed 15-Line Hafezi Mushaf Quran page number (1..611)
     * into the exact 1-based PDF page number (3..613) accounting for Cover (1) & Adab (2).
     */
    fun mushafPageToPdfPage(mushafPage: Int): Int {
        val clamped = mushafPage.coerceIn(1, TOTAL_QURAN_PAGES)
        return (clamped + FIRST_QURAN_PDF_PAGE - 1).coerceIn(FIRST_QURAN_PDF_PAGE, LAST_QURAN_PDF_PAGE)
    }

    /**
     * Converts a 1-based PDF page number (1..614) into the printed Mushaf Quran page number (1..611),
     * or returns null for Cover (1), Adab/Intro (2), or Khatam Dua (614).
     */
    fun pdfPageToMushafPage(pdfPage: Int): Int? {
        if (pdfPage !in FIRST_QURAN_PDF_PAGE..LAST_QURAN_PDF_PAGE) return null
        return pdfPage - FIRST_QURAN_PDF_PAGE + 1
    }

    fun getSurahsForPage(pdfPage: Int, surahsMeta: List<SurahMeta>): List<SurahMeta> {
        if (pdfPage !in FIRST_QURAN_PDF_PAGE..LAST_QURAN_PDF_PAGE) return emptyList()
        // Surahs starting on or spanning this page
        val matching = mutableListOf<SurahMeta>()
        for (i in 1..114) {
            val start = SURAH_START_PAGES[i] ?: continue
            val nextStart = SURAH_START_PAGES[i + 1] ?: (LAST_QURAN_PDF_PAGE + 1)
            if (pdfPage in start until nextStart || start == pdfPage) {
                surahsMeta.find { it.number == i }?.let { matching.add(it) }
            }
        }
        return matching
    }

    fun getPageMetadata(pdfPage: Int, surahsMeta: List<SurahMeta>): HafeziPageMeta {
        val clampedPage = pdfPage.coerceIn(1, TOTAL_PDF_PAGES)
        if (clampedPage == COVER_PDF_PAGE) {
            return HafeziPageMeta(
                pdfPageNumber = 1,
                quranPageNumber = null,
                juzNumber = null,
                juzNameBn = null,
                juzNameAr = null,
                primarySurahNumber = null,
                primarySurahNameBn = null,
                primarySurahNameAr = null,
                displayTitleBn = "হাফেজী কুরআন মাজীদ",
                displaySubtitleBn = "১৫-লাইন মূল মুদ্রিত মুসহাফ"
            )
        }
        if (clampedPage == INTRO_PDF_PAGE) {
            return HafeziPageMeta(
                pdfPageNumber = 2,
                quranPageNumber = null,
                juzNumber = null,
                juzNameBn = null,
                juzNameAr = null,
                primarySurahNumber = null,
                primarySurahNameBn = null,
                primarySurahNameAr = null,
                displayTitleBn = "তিলাওয়াতের আদব ও দুআ",
                displaySubtitleBn = "কুরআন পাঠের পূর্বে করণীয় ও দোয়া"
            )
        }
        if (clampedPage == KHATMUL_QURAN_PDF_PAGE) {
            return HafeziPageMeta(
                pdfPageNumber = 614,
                quranPageNumber = null,
                juzNumber = 30,
                juzNameBn = "আম্মা",
                juzNameAr = "عَمَّ",
                primarySurahNumber = 114,
                primarySurahNameBn = "আন-নাস",
                primarySurahNameAr = "النَّاس",
                displayTitleBn = "খতমুল কুরআন দুআ",
                displaySubtitleBn = "কুরআন খতমের মোনাজাত ও দুআ"
            )
        }

        val quranPage = clampedPage - FIRST_QURAN_PDF_PAGE + 1 // 1..611
        val juzNum = getJuzNumberForPage(clampedPage) ?: 1
        val juzInfo = getJuzInfo(juzNum)
        val matchingSurahs = getSurahsForPage(clampedPage, surahsMeta)
        val primarySurah = matchingSurahs.firstOrNull()

        val surahTitle = if (matchingSurahs.isNotEmpty()) {
            matchingSurahs.joinToString(", ") { "সূরা ${it.nameBn}" }
        } else {
            "সূরা পাঠ"
        }

        val subtitle = "পারা ${BengaliFormat.number(juzNum)}: ${juzInfo?.nameBn ?: ""} • পৃষ্ঠা ${BengaliFormat.number(quranPage)}/${BengaliFormat.number(TOTAL_QURAN_PAGES)}"

        return HafeziPageMeta(
            pdfPageNumber = clampedPage,
            quranPageNumber = quranPage,
            juzNumber = juzNum,
            juzNameBn = juzInfo?.nameBn,
            juzNameAr = juzInfo?.nameAr,
            primarySurahNumber = primarySurah?.number,
            primarySurahNameBn = primarySurah?.nameBn,
            primarySurahNameAr = primarySurah?.nameAr,
            displayTitleBn = surahTitle,
            displaySubtitleBn = subtitle
        )
    }
}
