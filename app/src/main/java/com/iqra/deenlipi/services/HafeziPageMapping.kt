package com.iqra.deenlipi.services

import com.iqra.deenlipi.config.BengaliFormat

/**
 * Metadata and navigation mapping for the standard 15-Line Emdadia Hafezi Quran Mus'haf.
 * Total PDF pages: 614
 * - Page 1: কভার / শিরোনাম (Cover / Front Title)
 * - Pages 2..611: Complete 30 Paras / 114 Surahs (printed page numbers ٢..٦١١ match PDF 2..611 1:1)
 * - Page 612: খতমুল কুরআন দুআ (Dua Khatm-ul-Quran)
 * - Pages 613..614: সূচী-পত্র (Printed Surah Index Part 1 & Part 2)
 */
data class HafeziPageMeta(
    val pdfPageNumber: Int,          // 1..614
    val quranPageNumber: Int?,       // 2..611 (null for cover, khatam, index)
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
    const val COVER_PDF_PAGE = 1
    const val FIRST_QURAN_PDF_PAGE = 2
    const val LAST_QURAN_PDF_PAGE = 611
    const val TOTAL_QURAN_PAGES = 610
    const val KHATMUL_QURAN_PDF_PAGE = 612
    const val INDEX_PART1_PDF_PAGE = 613
    const val INDEX_PART2_PDF_PAGE = 614

    val JUZ_LIST: List<HafeziJuzInfo> = listOf(
        HafeziJuzInfo(1, "আলিফ-লাম-মীম", "الم", 2, 22),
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
        HafeziJuzInfo(29, "তাবারকাল্লাযী", "تَبَارَكَ الَّذِي", 563, 586),
        HafeziJuzInfo(30, "আম্মা ইয়াতাসা-আলূন", "عَمَّ", 587, 611)
    )

    val SURAH_START_PAGES: Map<Int, Int> = mapOf(
        1 to 2, 2 to 3, 3 to 51, 4 to 78, 5 to 107, 6 to 129, 7 to 152, 8 to 178, 9 to 188, 10 to 209,
        11 to 222, 12 to 236, 13 to 250, 14 to 256, 15 to 262, 16 to 268, 17 to 283, 18 to 294, 19 to 306, 20 to 313,
        21 to 323, 22 to 332, 23 to 343, 24 to 351, 25 to 360, 26 to 367, 27 to 377, 28 to 386, 29 to 397, 30 to 405,
        31 to 412, 32 to 416, 33 to 419, 34 to 429, 35 to 435, 36 to 441, 37 to 446, 38 to 453, 39 to 459, 40 to 468,
        41 to 478, 42 to 484, 43 to 490, 44 to 496, 45 to 499, 46 to 503, 47 to 507, 48 to 512, 49 to 516, 50 to 519,
        51 to 521, 52 to 524, 53 to 527, 54 to 529, 55 to 532, 56 to 535, 57 to 538, 58 to 543, 59 to 546, 60 to 550,
        61 to 552, 62 to 554, 63 to 555, 64 to 557, 65 to 559, 66 to 561, 67 to 563, 68 to 565, 69 to 568, 70 to 570,
        71 to 572, 72 to 574, 73 to 577, 74 to 579, 75 to 581, 76 to 583, 77 to 585, 78 to 587, 79 to 588, 80 to 590,
        81 to 591, 82 to 592, 83 to 593, 84 to 595, 85 to 596, 86 to 597, 87 to 598, 88 to 598, 89 to 599, 90 to 601,
        91 to 601, 92 to 602, 93 to 603, 94 to 603, 95 to 604, 96 to 604, 97 to 605, 98 to 605, 99 to 606, 100 to 606,
        101 to 607, 102 to 607, 103 to 608, 104 to 608, 105 to 608, 106 to 609, 107 to 609, 108 to 609, 109 to 609, 110 to 610,
        111 to 610, 112 to 610, 113 to 611, 114 to 611
    )

    fun getJuzNumberForPage(pdfPage: Int): Int? {
        if (pdfPage !in FIRST_QURAN_PDF_PAGE..LAST_QURAN_PDF_PAGE) return null
        return JUZ_LIST.firstOrNull { pdfPage in it.startPdfPage..it.endPdfPage }?.juzNumber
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

    data class HafeziAyahLocation(
        val pdfPage: Int,
        val approxVerticalFraction: Float
    )

    /**
     * Maps a (surahNumber, ayahNumber) pair onto the 15-Line Emdadia Hafezi Mushaf PDF page
     * along with an approximate vertical reading band fraction (0.12..0.86) for visual indication.
     */
    fun estimateLocationForSurahAyah(
        surahNumber: Int,
        ayahNumber: Int,
        totalAyahs: Int
    ): HafeziAyahLocation {
        val startPage = getStartPageForSurah(surahNumber)
        val nextSurahStart = SURAH_START_PAGES[surahNumber + 1]
        val endPage = when {
            nextSurahStart == null -> LAST_QURAN_PDF_PAGE
            nextSurahStart <= startPage -> startPage
            else -> (nextSurahStart - 1).coerceAtLeast(startPage)
        }
        if (ayahNumber <= 1 || totalAyahs <= 1) {
            return HafeziAyahLocation(pdfPage = startPage, approxVerticalFraction = 0.14f)
        }
        val clampedAyah = ayahNumber.coerceIn(1, totalAyahs)
        val progress = (clampedAyah - 1).toFloat() / totalAyahs.toFloat()
        val pageSpan = (endPage - startPage + 1).coerceAtLeast(1)
        val exactPageFloat = startPage + progress * pageSpan
        val targetPage = exactPageFloat.toInt().coerceIn(startPage, endPage)
        val fracWithinPage = (exactPageFloat - targetPage).coerceIn(0f, 1f)
        val verticalFraction = (0.12f + fracWithinPage * 0.74f).coerceIn(0.12f, 0.86f)
        return HafeziAyahLocation(
            pdfPage = targetPage,
            approxVerticalFraction = verticalFraction
        )
    }

    /**
     * Converts a printed 15-Line Emdadia Hafezi Mushaf page number (2..611)
     * directly to its 1-based PDF page number (2..611).
     */
    fun mushafPageToPdfPage(mushafPage: Int): Int {
        return mushafPage.coerceIn(FIRST_QURAN_PDF_PAGE, LAST_QURAN_PDF_PAGE)
    }

    /**
     * Converts a 1-based PDF page number (1..614) into the printed Mushaf page number (2..611),
     * or returns null for Cover (1), Khatam Dua (612), or Index pages (613..614).
     */
    fun pdfPageToMushafPage(pdfPage: Int): Int? {
        if (pdfPage !in FIRST_QURAN_PDF_PAGE..LAST_QURAN_PDF_PAGE) return null
        return pdfPage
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
                pdfPageNumber = COVER_PDF_PAGE,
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
        if (clampedPage == KHATMUL_QURAN_PDF_PAGE) {
            return HafeziPageMeta(
                pdfPageNumber = KHATMUL_QURAN_PDF_PAGE,
                quranPageNumber = null,
                juzNumber = 30,
                juzNameBn = "আম্মা ইয়াতাসা-আলূন",
                juzNameAr = "عَمَّ",
                primarySurahNumber = 114,
                primarySurahNameBn = "আন-নাস",
                primarySurahNameAr = "النَّاس",
                displayTitleBn = "খতমুল কুরআন দুআ",
                displaySubtitleBn = "কুরআন খতমের মোনাজাত ও দুআ"
            )
        }
        if (clampedPage == INDEX_PART1_PDF_PAGE || clampedPage == INDEX_PART2_PDF_PAGE) {
            val partLabel = if (clampedPage == INDEX_PART1_PDF_PAGE) "১ম ভাগ" else "২য় ভাগ"
            val rangeLabel = if (clampedPage == INDEX_PART1_PDF_PAGE) "সূরা ১–৫৬ পৃষ্ঠা তালিকা" else "সূরা ৫৭–১১৪ পৃষ্ঠা তালিকা"
            return HafeziPageMeta(
                pdfPageNumber = clampedPage,
                quranPageNumber = null,
                juzNumber = null,
                juzNameBn = null,
                juzNameAr = null,
                primarySurahNumber = null,
                primarySurahNameBn = null,
                primarySurahNameAr = null,
                displayTitleBn = "সূচী-পত্র ($partLabel)",
                displaySubtitleBn = rangeLabel
            )
        }

        val quranPage = clampedPage // 2..611 (printed 1:1 on Emdadia Mushaf)
        val juzNum = getJuzNumberForPage(clampedPage) ?: 1
        val juzInfo = getJuzInfo(juzNum)
        val matchingSurahs = getSurahsForPage(clampedPage, surahsMeta)
        val primarySurah = matchingSurahs.firstOrNull()

        val surahTitle = if (matchingSurahs.isNotEmpty()) {
            matchingSurahs.joinToString(", ") { "সূরা ${it.nameBn}" }
        } else {
            "সূরা পাঠ"
        }

        val subtitle = "পারা ${BengaliFormat.number(juzNum)}: ${juzInfo?.nameBn ?: ""} • পৃষ্ঠা ${BengaliFormat.number(quranPage)}/${BengaliFormat.number(LAST_QURAN_PDF_PAGE)}"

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
