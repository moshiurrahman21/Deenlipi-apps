package com.example.services

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.config.AppConfig

enum class QuoteCategory(val labelBn: String) {
    QURAN("কুরআনের বাণী"),
    HADITH("হাদিসের বাণী"),
    DUA("মাসনূন দুআ"),
    EID("ঈদ ও উৎসব"),
    RAMADAN("পবিত্র রমজান"),
    REFLECTION("আত্মচিন্তা ও অনুপ্রেরণা")
}

data class InspirationQuote(
    val id: String,
    val arabicText: String? = null,
    val bengaliText: String,
    val sourceBn: String,
    val category: QuoteCategory,
    val transliteration: String? = null
)

enum class ShareCardTemplate(val id: String, val titleBn: String) {
    EMERALD_GOLD("EMERALD_GOLD", "মর্যাদাপূর্ণ রাজকীয় (সবুজ-সোনালী)"),
    WARM_CREAM("WARM_CREAM", "উষ্ণ সাদা ও স্নিগ্ধ সবুজ"),
    DARK_CALLIGRAPHY("DARK_CALLIGRAPHY", "গভীর রজনী ক্যালিগ্রাফি"),
    GEOMETRIC("GEOMETRIC", "ইসলামিক জ্যামিতিক নকশা"),
    DAWN_GRADIENT("DAWN_GRADIENT", "ভোরের আলো (প্রশান্ত আকাশ)")
}

object IslamicInspirationShareService {

    val curatedQuotes: List<InspirationQuote> = listOf(
        InspirationQuote(
            id = "quran_1",
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا",
            bengaliText = "নিশ্চয় কষ্টের সাথেই স্বস্তি রয়েছে।",
            sourceBn = "সূরা আশ-শারহ্: ৫",
            category = QuoteCategory.QURAN
        ),
        InspirationQuote(
            id = "quran_2",
            arabicText = "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
            bengaliText = "নিশ্চয় আল্লাহ ধৈর্যশীলদের সাথে আছেন।",
            sourceBn = "সূরা আল-বাকারা: ১৫৩",
            category = QuoteCategory.QURAN
        ),
        InspirationQuote(
            id = "quran_3",
            arabicText = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            bengaliText = "আল্লাহ কারো ওপর এমন কোনো বোঝা চাপিয়ে দেন না যা তার সাধ্যাতীত।",
            sourceBn = "সূরা আল-বাকারা: ২৮৬",
            category = QuoteCategory.QURAN
        ),
        InspirationQuote(
            id = "quran_4",
            arabicText = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
            bengaliText = "যে আল্লাহর উপর ভরসা করে, তার জন্য তিনিই যথেষ্ট।",
            sourceBn = "সূরা আত-তালাক: ৩",
            category = QuoteCategory.QURAN
        ),
        InspirationQuote(
            id = "quran_5",
            arabicText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            bengaliText = "জেনে রেখো, আল্লাহর স্মরণেই হৃদয়সমূহ প্রশান্ত হয়।",
            sourceBn = "সূরা আর-রাদ: ২৮",
            category = QuoteCategory.QURAN
        ),
        InspirationQuote(
            id = "hadith_1",
            arabicText = "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            bengaliText = "আল্লাহর কাছে সর্বাধিক প্রিয় আমল তা-ই, যা নিয়মিত করা হয়—যদিও তা পরিমাণে কম হয়।",
            sourceBn = "সহীহ বুখারী: ৬৪৬৪",
            category = QuoteCategory.HADITH
        ),
        InspirationQuote(
            id = "hadith_2",
            arabicText = "الطَّهُورُ شَطْرُ الإِيمَانِ",
            bengaliText = "পবিত্রতা ঈমানের অর্ধেক।",
            sourceBn = "সহীহ মুসলিম: ২২৩",
            category = QuoteCategory.HADITH
        ),
        InspirationQuote(
            id = "hadith_3",
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            bengaliText = "তোমাদের মধ্যে সর্বোত্তম ব্যক্তি সে, যে নিজে কুরআন শিখে এবং অন্যকে শেখায়।",
            sourceBn = "সহীহ বুখারী: ৫০২৭",
            category = QuoteCategory.HADITH
        ),
        InspirationQuote(
            id = "hadith_4",
            arabicText = "مَنْ لاَ يَشْكُرُ النَّاسَ لاَ يَشْكُرُ اللَّهَ",
            bengaliText = "যে মানুষের প্রতি কৃতজ্ঞতা প্রকাশ করে না, সে আল্লাহর প্রতিও কৃতজ্ঞ হতে পারে না।",
            sourceBn = "সুনান আবু দাউদ: ৪৮১১",
            category = QuoteCategory.HADITH
        ),
        InspirationQuote(
            id = "reflection_1",
            arabicText = null,
            bengaliText = "আজকের প্রতিটি ছোট ভালো অভ্যাস কালকের সুন্দর ও অর্থবহ জীবনের ভিত্তি।",
            sourceBn = "দিনলিপি আত্মউন্নয়ন চিন্তা",
            category = QuoteCategory.REFLECTION
        ),
        InspirationQuote(
            id = "reflection_2",
            arabicText = null,
            bengaliText = "ব্যস্ততায় নয়, সঠিক অগ্রাধিকার ও আল্লাহর স্মরণের প্রশান্তিতেই জীবনের আসল বরকত।",
            sourceBn = "দিনলিপি আত্মউন্নয়ন চিন্তা",
            category = QuoteCategory.REFLECTION
        ),
        InspirationQuote(
            id = "reflection_3",
            arabicText = null,
            bengaliText = "নিয়মিত ছোট পদক্ষেপে অটল থাকা বড় কিন্তু অনিয়মিত প্রচেষ্টার চেয়ে বহুগুণ শ্রেষ্ঠ।",
            sourceBn = "দিনলিপি আত্মউন্নয়ন চিন্তা",
            category = QuoteCategory.REFLECTION
        ),
        InspirationQuote(
            id = "eid_sahabi",
            arabicText = "تَقَبَّلَ اللَّهُ مِنَّا وَمِنْكُمْ",
            bengaliText = "আল্লাহ আমাদের ও আপনাদের নেক আমলসমূহ কবুল করুন। পবিত্র ঈদের বরকতময় শুভেচ্ছা!",
            sourceBn = "সহীহ আত-তারগীব: ৯৫৪ (সাহাবিদের সুন্নাহ অভিবাদন)",
            category = QuoteCategory.EID,
            transliteration = "তাক্বাব্বালাল্লাহু মিন্না ওয়া মিনকুম"
        ),
        InspirationQuote(
            id = "eid_takbirat_tashreeq",
            arabicText = "اللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ لَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ وَلِلَّهِ الْحَمْدُ",
            bengaliText = "আল্লাহ মহান, আল্লাহ মহান; আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই; আল্লাহ মহান, আল্লাহ মহান; এবং সমস্ত প্রশংসা আল্লাহর।\n(তাকবীরাত-এ-তাশরীক: ৯ই জিলহজ ফজর থেকে ১৩ই জিলহজ আসর পর্যন্ত প্রত্যেক ফরজ নামাজের পর পাঠ করা ওয়াজিব)",
            sourceBn = "মুসান্নাফ ইবনে আবি শাইবাহ্: ৫৬৯৮ (সহীহ সনদে তাকবীর)",
            category = QuoteCategory.EID,
            transliteration = "আল্লাহু আকবার, আল্লাহু আকবার, লা ইলাহা ইল্লাল্লাহু, ওয়াল্লাহু আকবার, আল্লাহু আকবার, ওয়া লিল্লাহিল হামদ"
        ),
        InspirationQuote(
            id = "eid_fitr_greeting",
            arabicText = null,
            bengaliText = "পবিত্র ঈদ-উল-ফিতর মুবারক! আল্লাহ তাআলা আমাদের এক মাসের সিয়াম, কিয়াম ও সকল নেক আমল কবুল করুন এবং পরিবারে শান্তি ও বরকত দান করুন।",
            sourceBn = "দিনলিপি ঈদ-উল-ফিতর শুভেচ্ছা বার্তা",
            category = QuoteCategory.EID
        ),
        InspirationQuote(
            id = "eid_adha_greeting",
            arabicText = null,
            bengaliText = "পবিত্র ঈদ-উল-আযহা মুবারক! আত্মত্যাগ ও তাকওয়ার এই মহিমান্বিত উৎসবে আল্লাহ আপনার কোরবানি ও নেক আমলসমূহ কবুল করুন।",
            sourceBn = "দিনলিপি ঈদ-উল-আযহা শুভেচ্ছা বার্তা",
            category = QuoteCategory.EID
        ),
        InspirationQuote(
            id = "eid_general_greeting",
            arabicText = null,
            bengaliText = "ঈদ মুবারক! আল্লাহ তাআলা আপনার ও আপনার পরিবারের জীবনে অফুরন্ত রহমত, মাগফিরাত ও চিরন্তন শান্তি বর্ষণ করুন।",
            sourceBn = "দিনলিপি ঈদ শুভেচ্ছা বার্তা",
            category = QuoteCategory.EID
        ),
        InspirationQuote(
            id = "dua_curated_1",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            bengaliText = "হে আমাদের রব! আমাদের দুনিয়াতে কল্যাণ দিন এবং আখিরাতেও কল্যাণ দিন এবং আমাদেরকে জাহান্নামের আযাব থেকে রক্ষা করুন।",
            sourceBn = "সূরা আল-বাকারা: ২০১ / সহীহ বুখারী: ৪৫২২",
            category = QuoteCategory.DUA,
            transliteration = "রাব্বানা আতিনা ফিদ-দুনয়া হাসানাতাওঁ ওয়া ফিল আখিরাতি হাসানাতাওঁ ওয়া কিনা আযাবান নার"
        ),
        InspirationQuote(
            id = "dua_curated_2",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا طَيِّبًا وَعَمَلًا مُتَقَبَّلًا",
            bengaliText = "হে আল্লাহ! আমি আপনার কাছে উপকারী জ্ঞান, পবিত্র রিযিক এবং কবুলযোগ্য আমল প্রার্থনা করছি।",
            sourceBn = "সুনান ইবনে মাজাহ: ৯২৫",
            category = QuoteCategory.DUA,
            transliteration = "আল্লাহুম্মা ইন্নি আসআলুকা ইলমান নাফি'আ, ওয়া রিজকান ত্বাইয়্যিবা, ওয়া আমালাম মুতাক্বাব্বালা"
        ),
        InspirationQuote(
            id = "ramadan_mubarak_baqarah_185",
            arabicText = "شَهْرُ رَمَضَانَ الَّذِي أُنزِلَ فِيهِ الْقُرْآنُ هُدًى لِّلنَّاسِ وَبَيِّنَاتٍ مِّنَ الْهُدَىٰ وَالْفُرْقَانِ",
            bengaliText = "রমজান মাস, যাতে কুরআন অবতীর্ণ করা হয়েছে—মানুষের জন্য হেদায়েত এবং হেদায়েতের স্পষ্ট নিদর্শন ও সত্য-মিথ্যার পার্থক্যকারী হিসেবে।",
            sourceBn = "সূরা আল-বাকারা: ১৮৫",
            category = QuoteCategory.RAMADAN,
            transliteration = "শাহরু রামাদানাল্লাযী উনযিলা ফীহিল কুরআন"
        ),
        InspirationQuote(
            id = "ramadan_laylatul_qadr_dua",
            arabicText = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            bengaliText = "হে আল্লাহ! নিশ্চয়ই আপনি ক্ষমাশীল, ক্ষমা করতে ভালোবাসেন; অতএব আমাকে ক্ষমা করে দিন।",
            sourceBn = "জামে আত-তিরমিযী: ৩৫১৩, সুনান ইবনে মাজাহ: ৩৮৫০ (সহীহ)",
            category = QuoteCategory.RAMADAN,
            transliteration = "আল্লাহুম্মা ইন্নাকা আফউউন তুহিব্বুল আফওয়া ফা’ফু আন্নী"
        ),
        InspirationQuote(
            id = "ramadan_fasting_shield",
            arabicText = "الصِّيَامُ جُنَّةٌ",
            bengaliText = "রোজা হলো (জাহান্নাম ও পাপ থেকে বাঁচার) ঢালস্বরূপ।",
            sourceBn = "সহীহ বুখারী: ১৮৯৪, সহীহ মুসলিম: ১১৫১",
            category = QuoteCategory.RAMADAN,
            transliteration = "আস-সিয়ামু জুন্নাহ"
        )
    )

    fun getDailyQuote(dayOfYear: Int): InspirationQuote {
        val index = (dayOfYear.coerceAtLeast(0)) % curatedQuotes.size
        return curatedQuotes[index]
    }

    fun renderInspirationBitmap(
        context: Context,
        quote: InspirationQuote,
        template: ShareCardTemplate,
        customNote: String? = null
    ): Bitmap {
        val size = 1080
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bengaliTypeface = try {
            ResourcesCompat.getFont(context, R.font.noto_sans_bengali_regular) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }

        val arabicTypeface = try {
            ResourcesCompat.getFont(context, R.font.lateef_medium) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }

        when (template) {
            ShareCardTemplate.EMERALD_GOLD -> drawEmeraldGold(canvas, size, quote, customNote, bengaliTypeface, arabicTypeface)
            ShareCardTemplate.WARM_CREAM -> drawWarmCream(canvas, size, quote, customNote, bengaliTypeface, arabicTypeface)
            ShareCardTemplate.DARK_CALLIGRAPHY -> drawDarkCalligraphy(canvas, size, quote, customNote, bengaliTypeface, arabicTypeface)
            ShareCardTemplate.GEOMETRIC -> drawGeometric(canvas, size, quote, customNote, bengaliTypeface, arabicTypeface)
            ShareCardTemplate.DAWN_GRADIENT -> drawDawnGradient(canvas, size, quote, customNote, bengaliTypeface, arabicTypeface)
        }

        return bitmap
    }

    private fun drawEmeraldGold(
        canvas: Canvas,
        size: Int,
        quote: InspirationQuote,
        customNote: String?,
        bnTf: Typeface,
        arTf: Typeface
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, size.toFloat(), size.toFloat(),
                intArrayOf(Color.parseColor("#0A4D3C"), Color.parseColor("#008F68"), Color.parseColor("#062B21")),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

        // Borders
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#66D7BE82")
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(48f, 48f, 1032f, 1032f), 36f, 36f, borderPaint)

        // Inner Card
        val innerCard = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#22000000")
        }
        canvas.drawRoundRect(RectF(84f, 180f, 996f, 880f), 32f, 32f, innerCard)

        drawHeader(canvas, "#D7BE82", "#E8F0EA", bnTf)
        drawQuoteContent(
            canvas = canvas,
            quote = quote,
            textColor = Color.parseColor("#FFFFFF"),
            arabicColor = Color.parseColor("#D7BE82"),
            sourceColor = Color.parseColor("#D7BE82"),
            categoryColor = Color.parseColor("#A8E5D1"),
            customNote = customNote,
            bnTf = bnTf,
            arTf = arTf
        )
        drawFooter(canvas, "#D7BE82", bnTf)
    }

    private fun drawWarmCream(
        canvas: Canvas,
        size: Int,
        quote: InspirationQuote,
        customNote: String?,
        bnTf: Typeface,
        arTf: Typeface
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F9F9F6")
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#33008F68")
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(48f, 48f, 1032f, 1032f), 36f, 36f, borderPaint)

        val innerCard = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#FFFFFF")
        }
        canvas.drawRoundRect(RectF(84f, 180f, 996f, 880f), 32f, 32f, innerCard)

        drawHeader(canvas, "#0A4D3C", "#5C756D", bnTf)
        drawQuoteContent(
            canvas = canvas,
            quote = quote,
            textColor = Color.parseColor("#1B2E28"),
            arabicColor = Color.parseColor("#0A4D3C"),
            sourceColor = Color.parseColor("#8E6E34"),
            categoryColor = Color.parseColor("#008F68"),
            customNote = customNote,
            bnTf = bnTf,
            arTf = arTf
        )
        drawFooter(canvas, "#0A4D3C", bnTf)
    }

    private fun drawDarkCalligraphy(
        canvas: Canvas,
        size: Int,
        quote: InspirationQuote,
        customNote: String?,
        bnTf: Typeface,
        arTf: Typeface
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, size.toFloat(),
                intArrayOf(Color.parseColor("#0D1412"), Color.parseColor("#13211D")),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#44D7BE82")
            strokeWidth = 2f
        }
        canvas.drawRoundRect(RectF(48f, 48f, 1032f, 1032f), 24f, 24f, borderPaint)

        drawHeader(canvas, "#D7BE82", "#A6B8B0", bnTf)
        drawQuoteContent(
            canvas = canvas,
            quote = quote,
            textColor = Color.parseColor("#EAF0EC"),
            arabicColor = Color.parseColor("#F5E4B2"),
            sourceColor = Color.parseColor("#D7BE82"),
            categoryColor = Color.parseColor("#7CD2B4"),
            customNote = customNote,
            bnTf = bnTf,
            arTf = arTf
        )
        drawFooter(canvas, "#8F815C", bnTf)
    }

    private fun drawGeometric(
        canvas: Canvas,
        size: Int,
        quote: InspirationQuote,
        customNote: String?,
        bnTf: Typeface,
        arTf: Typeface
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0E3328")
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

        // Draw geometric diamond accents
        val diamondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#22D7BE82")
            strokeWidth = 2f
        }
        for (i in 0..10) {
            val offset = i * 110f
            canvas.drawRect(RectF(offset - 40f, offset - 40f, offset + 40f, offset + 40f), diamondPaint)
            canvas.drawRect(RectF(size - offset - 40f, offset - 40f, size - offset + 40f, offset + 40f), diamondPaint)
        }

        drawHeader(canvas, "#D7BE82", "#C7D4CF", bnTf)
        drawQuoteContent(
            canvas = canvas,
            quote = quote,
            textColor = Color.parseColor("#FFFFFF"),
            arabicColor = Color.parseColor("#ECD79D"),
            sourceColor = Color.parseColor("#D7BE82"),
            categoryColor = Color.parseColor("#73D2B5"),
            customNote = customNote,
            bnTf = bnTf,
            arTf = arTf
        )
        drawFooter(canvas, "#D7BE82", bnTf)
    }

    private fun drawDawnGradient(
        canvas: Canvas,
        size: Int,
        quote: InspirationQuote,
        customNote: String?,
        bnTf: Typeface,
        arTf: Typeface
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, size.toFloat(),
                intArrayOf(Color.parseColor("#1B4D3E"), Color.parseColor("#446B5A"), Color.parseColor("#C4A769")),
                floatArrayOf(0f, 0.65f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

        drawHeader(canvas, "#FFFFFF", "#F0EDE4", bnTf)
        drawQuoteContent(
            canvas = canvas,
            quote = quote,
            textColor = Color.parseColor("#FFFFFF"),
            arabicColor = Color.parseColor("#FFEFA6"),
            sourceColor = Color.parseColor("#FFF8DC"),
            categoryColor = Color.parseColor("#E6F5EC"),
            customNote = customNote,
            bnTf = bnTf,
            arTf = arTf
        )
        drawFooter(canvas, "#FFFFFF", bnTf)
    }

    fun buildInspirationShareCaption(quote: InspirationQuote, customNote: String? = null): String {
        return buildString {
            append("• ${quote.category.labelBn} •\n")
            if (!quote.arabicText.isNullOrBlank()) {
                append("${quote.arabicText}\n\n")
            }
            if (!quote.transliteration.isNullOrBlank()) {
                append("উচ্চারণ: ${quote.transliteration}\n\n")
            }
            val formattedBengali = if ((quote.category == QuoteCategory.EID || quote.category == QuoteCategory.RAMADAN) && quote.arabicText == null) {
                quote.bengaliText
            } else {
                "“${quote.bengaliText}”"
            }
            append("$formattedBengali\n")
            append("— ${quote.sourceBn}\n")
            val cleanNote = customNote?.trim()
            if (!cleanNote.isNullOrBlank()) {
                val label = if (quote.category == QuoteCategory.EID || quote.category == QuoteCategory.RAMADAN) "শুভেচ্ছান্তে" else "ব্যক্তিগত অনুভূতি"
                append("\n$label: $cleanNote\n")
            }
            append("\n${AppConfig.APP_NAME_BN} · ${AppConfig.APP_NAME}\n")
            append("${AppConfig.SHARE_CARD_BRAND_TAGLINE_BN}\n")
            append(AppConfig.SHARE_CARD_INVITE_BN)
        }
    }

    private fun drawHeader(canvas: Canvas, primaryColor: String, subColor: String, tf: Typeface) {
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(primaryColor)
            textSize = 46f
            typeface = Typeface.create(tf, Typeface.BOLD)
        }
        canvas.drawText("${AppConfig.APP_NAME_BN} · ${AppConfig.APP_NAME}", 100f, 120f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(subColor)
            textSize = 23f
            typeface = tf
        }
        canvas.drawText("প্রতিদিনের অনুপ্রেরণা ও আত্মশুদ্ধির সঙ্গী", 100f, 156f, subPaint)
    }

    private fun drawFooter(canvas: Canvas, color: String, tf: Typeface) {
        val parsedColor = Color.parseColor(color)
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = parsedColor
            alpha = 55
            strokeWidth = 2f
        }
        canvas.drawLine(160f, 882f, 920f, 882f, dividerPaint)

        val taglinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = parsedColor
            textSize = 23f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(tf, Typeface.BOLD)
        }
        canvas.drawText(AppConfig.SHARE_CARD_BRAND_TAGLINE_BN, 540f, 922f, taglinePaint)

        val invitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = parsedColor
            alpha = 215
            textSize = 21f
            textAlign = Paint.Align.CENTER
            typeface = tf
        }
        canvas.drawText(AppConfig.SHARE_CARD_INVITE_BN, 540f, 958f, invitePaint)
    }

    private fun drawQuoteContent(
        canvas: Canvas,
        quote: InspirationQuote,
        textColor: Int,
        arabicColor: Int,
        sourceColor: Int,
        categoryColor: Int,
        customNote: String?,
        bnTf: Typeface,
        arTf: Typeface
    ) {
        var currentY = 250f

        // Category Tag
        val categoryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = categoryColor
            textSize = 30f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(bnTf, Typeface.BOLD)
        }
        canvas.drawText("• ${quote.category.labelBn} •", 540f, currentY, categoryPaint)
        currentY += 60f

        // Arabic text if available
        if (!quote.arabicText.isNullOrBlank()) {
            val arPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = arabicColor
                textSize = 42f
                textAlign = Paint.Align.CENTER
                typeface = arTf
            }
            drawWrappedText(canvas, quote.arabicText, 540f, currentY, 820f, arPaint, 80f)
            val lineCount = estimateLineCount(quote.arabicText, 820f, arPaint)
            currentY += lineCount * 80f + 24f
        }

        // Transliteration if available (e.g. for Masnun Duas)
        if (!quote.transliteration.isNullOrBlank()) {
            val trPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                alpha = 210
                textSize = 28f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(bnTf, Typeface.ITALIC)
            }
            val trText = "উচ্চারণ: ${quote.transliteration}"
            drawWrappedText(canvas, trText, 540f, currentY, 820f, trPaint, 42f)
            val trLines = estimateLineCount(trText, 820f, trPaint)
            currentY += trLines * 42f + 20f
        }

        // Bengali translation / text
        val bnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 36f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(bnTf, Typeface.BOLD)
        }
        val quoteTextWithQuotes = if ((quote.category == QuoteCategory.EID || quote.category == QuoteCategory.RAMADAN) && quote.arabicText == null) {
            quote.bengaliText
        } else {
            "“${quote.bengaliText}”"
        }
        drawWrappedText(canvas, quoteTextWithQuotes, 540f, currentY, 800f, bnPaint, 52f)
        val bnLines = estimateLineCount(quoteTextWithQuotes, 800f, bnPaint)
        currentY += bnLines * 52f + 36f

        // Source / Reference
        val srcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = sourceColor
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = bnTf
        }
        canvas.drawText("— ${quote.sourceBn}", 540f, currentY, srcPaint)
        currentY += 48f

        // Optional custom reflection note or Eid/Ramadan greeting sender
        if (!customNote.isNullOrBlank()) {
            val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                alpha = 200
                textSize = 26f
                textAlign = Paint.Align.CENTER
                typeface = bnTf
            }
            val notePrefix = if (quote.category == QuoteCategory.EID || quote.category == QuoteCategory.RAMADAN) "শুভেচ্ছান্তে:" else "দিনলিপি নোট:"
            drawWrappedText(canvas, "$notePrefix $customNote", 540f, currentY, 780f, notePaint, 40f)
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        cx: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ) {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()

        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "${currentLine} $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine.append(if (currentLine.isEmpty()) "" else " ").append(word)
            } else {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine.toString())
                }
                currentLine = StringBuilder(word)
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine.toString())
        }

        var y = startY
        for (line in lines) {
            canvas.drawText(line, cx, y, paint)
            y += lineHeight
        }
    }

    private fun estimateLineCount(text: String, maxWidth: Float, paint: Paint): Int {
        val words = text.split(" ")
        var lines = 0
        var currentLine = StringBuilder()

        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "${currentLine} $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine.append(if (currentLine.isEmpty()) "" else " ").append(word)
            } else {
                lines++
                currentLine = StringBuilder(word)
            }
        }
        if (currentLine.isNotEmpty()) lines++
        return lines.coerceAtLeast(1)
    }
}
