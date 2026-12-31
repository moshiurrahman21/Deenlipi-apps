package com.iqra.deenlipi.services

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
import com.iqra.deenlipi.R
import com.iqra.deenlipi.config.AppConfig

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
            sourceBn = "দ্বীনলিপি আত্মউন্নয়ন চিন্তা",
            category = QuoteCategory.REFLECTION
        ),
        InspirationQuote(
            id = "reflection_2",
            arabicText = null,
            bengaliText = "ব্যস্ততায় নয়, সঠিক অগ্রাধিকার ও আল্লাহর স্মরণের প্রশান্তিতেই জীবনের আসল বরকত।",
            sourceBn = "দ্বীনলিপি আত্মউন্নয়ন চিন্তা",
            category = QuoteCategory.REFLECTION
        ),
        InspirationQuote(
            id = "reflection_3",
            arabicText = null,
            bengaliText = "নিয়মিত ছোট পদক্ষেপে অটল থাকা বড় কিন্তু অনিয়মিত প্রচেষ্টার চেয়ে বহুগুণ শ্রেষ্ঠ।",
            sourceBn = "দ্বীনলিপি আত্মউন্নয়ন চিন্তা",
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
            sourceBn = "দ্বীনলিপি ঈদ-উল-ফিতর শুভেচ্ছা বার্তা",
            category = QuoteCategory.EID
        ),
        InspirationQuote(
            id = "eid_adha_greeting",
            arabicText = null,
            bengaliText = "পবিত্র ঈদ-উল-আযহা মুবারক! আত্মত্যাগ ও তাকওয়ার এই মহিমান্বিত উৎসবে আল্লাহ আপনার কোরবানি ও নেক আমলসমূহ কবুল করুন।",
            sourceBn = "দ্বীনলিপি ঈদ-উল-আযহা শুভেচ্ছা বার্তা",
            category = QuoteCategory.EID
        ),
        InspirationQuote(
            id = "eid_general_greeting",
            arabicText = null,
            bengaliText = "ঈদ মুবারক! আল্লাহ তাআলা আপনার ও আপনার পরিবারের জীবনে অফুরন্ত রহমত, মাগফিরাত ও চিরন্তন শান্তি বর্ষণ করুন।",
            sourceBn = "দ্বীনলিপি ঈদ শুভেচ্ছা বার্তা",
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

    private fun drawSubtleIslamicArch(canvas: Canvas, colorInt: Int, alphaVal: Int) {
        val archPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = colorInt
            alpha = alphaVal
            strokeWidth = 2.5f
        }
        val archPath = Path().apply {
            moveTo(150f, 835f)
            lineTo(150f, 440f)
            quadTo(150f, 250f, 540f, 185f)
            quadTo(930f, 250f, 930f, 440f)
            lineTo(930f, 835f)
        }
        canvas.drawPath(archPath, archPaint)
    }

    private fun drawSubtleGlowOrb(canvas: Canvas, cx: Float, cy: Float, radius: Float, colorHex: String) {
        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.RadialGradient(
                cx, cy, radius,
                intArrayOf(Color.parseColor(colorHex), Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, orbPaint)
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
                intArrayOf(Color.parseColor("#05221A"), Color.parseColor("#0C4334"), Color.parseColor("#041913")),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
        drawSubtleGlowOrb(canvas, 540f, 460f, 420f, "#28D7BE82")
        drawSubtleIslamicArch(canvas, Color.parseColor("#D7BE82"), 52)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#44D7BE82")
            strokeWidth = 2f
        }
        canvas.drawRoundRect(RectF(56f, 56f, 1024f, 1024f), 28f, 28f, borderPaint)

        drawHeader(canvas, "#E8D5A3", "#BFD4CC", bnTf)
        drawQuoteContent(
            canvas = canvas,
            quote = quote,
            textColor = Color.parseColor("#F5F7F5"),
            arabicColor = Color.parseColor("#F0DB9D"),
            sourceColor = Color.parseColor("#D7BE82"),
            categoryColor = Color.parseColor("#99E2C9"),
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
            shader = LinearGradient(
                0f, 0f, 0f, size.toFloat(),
                intArrayOf(Color.parseColor("#FCF9F2"), Color.parseColor("#F3EEE2")),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
        drawSubtleIslamicArch(canvas, Color.parseColor("#0A4D3C"), 26)

        // Editorial top accent bar
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0A4D3C")
        }
        canvas.drawRoundRect(RectF(56f, 56f, 1024f, 66f), 5f, 5f, accentPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#2A0A4D3C")
            strokeWidth = 2f
        }
        canvas.drawRoundRect(RectF(56f, 56f, 1024f, 1024f), 28f, 28f, borderPaint)

        drawHeader(canvas, "#0A4D3C", "#5E736B", bnTf)
        drawQuoteContent(
            canvas = canvas,
            quote = quote,
            textColor = Color.parseColor("#182924"),
            arabicColor = Color.parseColor("#0A4D3C"),
            sourceColor = Color.parseColor("#9B7A3B"),
            categoryColor = Color.parseColor("#0D7A5C"),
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
                0f, 0f, size.toFloat(), size.toFloat(),
                intArrayOf(Color.parseColor("#080E0D"), Color.parseColor("#111C19"), Color.parseColor("#070C0B")),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
        drawSubtleGlowOrb(canvas, 540f, 440f, 400f, "#2443C59E")

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#33E8D5A3")
            strokeWidth = 1.5f
        }
        canvas.drawRoundRect(RectF(56f, 56f, 1024f, 1024f), 24f, 24f, borderPaint)

        drawHeader(canvas, "#E8D5A3", "#8FA89F", bnTf)
        drawQuoteContent(
            canvas = canvas,
            quote = quote,
            textColor = Color.parseColor("#EDF2EF"),
            arabicColor = Color.parseColor("#F5E4B2"),
            sourceColor = Color.parseColor("#D7BE82"),
            categoryColor = Color.parseColor("#73D4B3"),
            customNote = customNote,
            bnTf = bnTf,
            arTf = arTf
        )
        drawFooter(canvas, "#A8986E", bnTf)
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
            shader = LinearGradient(
                0f, 0f, 0f, size.toFloat(),
                intArrayOf(Color.parseColor("#0F2D30"), Color.parseColor("#091E20")),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

        // Subtle modern 8-point geometric star crest watermark behind center
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#1ED7BE82")
            strokeWidth = 2f
        }
        canvas.save()
        canvas.drawCircle(540f, 535f, 290f, starPaint)
        canvas.drawRect(RectF(335f, 330f, 745f, 740f), starPaint)
        canvas.rotate(45f, 540f, 535f)
        canvas.drawRect(RectF(335f, 330f, 745f, 740f), starPaint)
        canvas.restore()

        drawHeader(canvas, "#E5CFA0", "#B5C9C5", bnTf)
        drawQuoteContent(
            canvas = canvas,
            quote = quote,
            textColor = Color.parseColor("#F7FAF9"),
            arabicColor = Color.parseColor("#F2DFA7"),
            sourceColor = Color.parseColor("#D7BE82"),
            categoryColor = Color.parseColor("#7ED9C2"),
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
                intArrayOf(Color.parseColor("#15343C"), Color.parseColor("#2B615A"), Color.parseColor("#BD9665")),
                floatArrayOf(0f, 0.62f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
        drawSubtleGlowOrb(canvas, 540f, 890f, 480f, "#38FFE6B3")
        drawSubtleIslamicArch(canvas, Color.parseColor("#FFFFFF"), 38)

        drawHeader(canvas, "#FFF9EC", "#E8ECE8", bnTf)
        drawQuoteContent(
            canvas = canvas,
            quote = quote,
            textColor = Color.parseColor("#FFFFFF"),
            arabicColor = Color.parseColor("#FFF0B8"),
            sourceColor = Color.parseColor("#FFF3D0"),
            categoryColor = Color.parseColor("#D6F5E8"),
            customNote = customNote,
            bnTf = bnTf,
            arTf = arTf
        )
        drawFooter(canvas, "#FFF6DE", bnTf)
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
        val parsedPrimary = Color.parseColor(primaryColor)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parsedPrimary
            textSize = 44f
            typeface = Typeface.create(tf, Typeface.BOLD)
        }
        canvas.drawText("${AppConfig.APP_NAME_BN} · ${AppConfig.APP_NAME}", 100f, 118f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(subColor)
            textSize = 22f
            typeface = tf
        }
        canvas.drawText("প্রতিদিনের অনুপ্রেরণা ও আত্মশুদ্ধির সঙ্গী", 100f, 152f, subPaint)

        // Subtle Crescent & Star Ornament Emblem on top-right
        val crestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parsedPrimary
            alpha = 40
            style = Paint.Style.FILL
        }
        canvas.drawCircle(940f, 118f, 38f, crestPaint)
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parsedPrimary
            alpha = 140
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawCircle(940f, 118f, 38f, ringPaint)

        val crescentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = parsedPrimary
            style = Paint.Style.FILL
        }
        val crescentPath = Path().apply {
            addCircle(938f, 118f, 18f, Path.Direction.CW)
        }
        val cutoutPath = Path().apply {
            addCircle(947f, 114f, 15f, Path.Direction.CW)
        }
        crescentPath.op(cutoutPath, Path.Op.DIFFERENCE)
        canvas.drawPath(crescentPath, crescentPaint)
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
        // Subtle minimalist top/bottom hairline rules (no heavy boxy corners)
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = sourceColor
            alpha = 85
            strokeWidth = 2f
        }
        canvas.drawLine(360f, 210f, 720f, 210f, rulePaint)

        val countdownDays = if (quote.id.startsWith("ramadan_countdown_")) {
            quote.id.removePrefix("ramadan_countdown_").toIntOrNull()
        } else null

        val categoryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = categoryColor
            textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(bnTf, Typeface.BOLD)
        }
        val arPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = arabicColor
            textSize = if (countdownDays != null) 38f else 44f
            textAlign = Paint.Align.CENTER
            typeface = arTf
        }
        val arLineH = if (countdownDays != null) 62f else 76f
        val trPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            alpha = 205
            textSize = 25f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(bnTf, Typeface.ITALIC)
        }
        val trLineH = 37f
        val bnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = if (countdownDays != null) 30f else 36f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(bnTf, Typeface.BOLD)
        }
        val quoteTextWithQuotes = if ((quote.category == QuoteCategory.EID || quote.category == QuoteCategory.RAMADAN) && (quote.arabicText == null || countdownDays != null)) {
            quote.bengaliText
        } else {
            "“${quote.bengaliText}”"
        }
        val bnLineH = if (countdownDays != null) 46f else 54f
        val srcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = sourceColor
            textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(bnTf, Typeface.NORMAL)
        }
        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            alpha = 200
            textSize = 24f
            textAlign = Paint.Align.CENTER
            typeface = bnTf
        }
        val noteText = if (!customNote.isNullOrBlank()) {
            val notePrefix = if (quote.category == QuoteCategory.EID || quote.category == QuoteCategory.RAMADAN) "শুভেচ্ছান্তে:" else "নোট:"
            "$notePrefix ${customNote.trim()}"
        } else null

        // Pre-measure total block height so EVERY quote (short or long) is cleanly centered vertically
        var totalHeight = 46f // category + gap
        if (countdownDays != null && countdownDays > 0) totalHeight += 176f
        if (!quote.arabicText.isNullOrBlank()) {
            totalHeight += estimateLineCount(quote.arabicText, 820f, arPaint) * arLineH + 34f
        }
        if (!quote.transliteration.isNullOrBlank()) {
            totalHeight += estimateLineCount("উচ্চারণ: ${quote.transliteration}", 800f, trPaint) * trLineH + 18f
        }
        totalHeight += estimateLineCount(quoteTextWithQuotes, 780f, bnPaint) * bnLineH + 34f
        totalHeight += 36f // source
        if (noteText != null) {
            totalHeight += estimateLineCount(noteText, 760f, notePaint) * 34f + 22f
        }

        // Center vertically inside the inner content area (230f .. 845f -> center ~538f)
        val areaTop = 236f
        val areaBottom = 840f
        val centeredStart = ((areaTop + areaBottom - totalHeight) / 2f).coerceAtLeast(areaTop)
        var currentY = centeredStart + 22f

        // Minimal Category Label
        canvas.drawText(quote.category.labelBn, 540f, currentY, categoryPaint)
        currentY += 48f

        // Special Artistic Countdown Crest when sharing Upcoming Ramadan Countdown
        if (countdownDays != null && countdownDays > 0) {
            val crestBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = arabicColor
                alpha = 28
                style = Paint.Style.FILL
            }
            val crestStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = arabicColor
                alpha = 165
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            val badgeRect = RectF(240f, currentY - 12f, 840f, currentY + 128f)
            canvas.drawRoundRect(badgeRect, 28f, 28f, crestBg)
            canvas.drawRoundRect(badgeRect, 28f, 28f, crestStroke)

            val daysPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = arabicColor
                textSize = 56f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(bnTf, Typeface.BOLD)
            }
            val daysBn = com.iqra.deenlipi.config.BengaliFormat.number(countdownDays)
            canvas.drawText("আর মাত্র $daysBn দিন", 540f, currentY + 54f, daysPaint)

            val subCountdownPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                alpha = 215
                textSize = 23f
                textAlign = Paint.Align.CENTER
                typeface = bnTf
            }
            canvas.drawText("পবিত্র মাহে রমজানের আগমনে অপেক্ষমাণ", 540f, currentY + 100f, subCountdownPaint)
            currentY += 176f
        }

        // Arabic text if available
        if (!quote.arabicText.isNullOrBlank()) {
            drawWrappedText(canvas, quote.arabicText, 540f, currentY, 820f, arPaint, arLineH)
            val lineCount = estimateLineCount(quote.arabicText, 820f, arPaint)
            currentY += lineCount * arLineH
            // Minimalist thin divider separating Arabic & Bengali translation
            canvas.drawLine(460f, currentY - 14f, 620f, currentY - 14f, rulePaint)
            currentY += 20f
        }

        // Transliteration if available
        if (!quote.transliteration.isNullOrBlank()) {
            val trText = "উচ্চারণ: ${quote.transliteration}"
            drawWrappedText(canvas, trText, 540f, currentY, 800f, trPaint, trLineH)
            currentY += estimateLineCount(trText, 800f, trPaint) * trLineH + 18f
        }

        // Bengali translation / text
        drawWrappedText(canvas, quoteTextWithQuotes, 540f, currentY, 780f, bnPaint, bnLineH)
        currentY += estimateLineCount(quoteTextWithQuotes, 780f, bnPaint) * bnLineH + 28f

        // Source / Reference
        canvas.drawText("— ${quote.sourceBn}", 540f, currentY.coerceAtMost(815f), srcPaint)
        currentY += 38f

        // Optional custom reflection note
        if (noteText != null && currentY < 835f) {
            drawWrappedText(canvas, noteText, 540f, currentY, 760f, notePaint, 34f)
        }
    }

    private fun wrapParagraphs(
        text: String,
        maxWidth: Float,
        paint: Paint
    ): List<String> {
        val allLines = mutableListOf<String>()
        for (paragraph in text.split("\n")) {
            val words = paragraph.trim().split(" ").filter { it.isNotEmpty() }
            if (words.isEmpty()) {
                allLines.add("")
                continue
            }
            var currentLine = StringBuilder()
            for (word in words) {
                val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                if (paint.measureText(testLine) <= maxWidth) {
                    if (currentLine.isNotEmpty()) currentLine.append(" ")
                    currentLine.append(word)
                } else {
                    if (currentLine.isNotEmpty()) allLines.add(currentLine.toString())
                    currentLine = StringBuilder(word)
                }
            }
            if (currentLine.isNotEmpty()) allLines.add(currentLine.toString())
        }
        return if (allLines.isEmpty()) listOf("") else allLines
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
        var y = startY
        for (line in wrapParagraphs(text, maxWidth, paint)) {
            canvas.drawText(line, cx, y, paint)
            y += lineHeight
        }
    }

    private fun estimateLineCount(text: String, maxWidth: Float, paint: Paint): Int {
        return wrapParagraphs(text, maxWidth, paint).size.coerceAtLeast(1)
    }
}
