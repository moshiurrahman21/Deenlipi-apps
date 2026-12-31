package com.iqra.deenlipi.services

import android.content.Context
import com.iqra.deenlipi.config.BengaliFormat

data class LifestyleTimeSegment(
    val id: String,
    val periodBn: String,
    val approxTimeBn: String,
    val titleBn: String,
    val summaryBn: String,
    val practices: List<SunnahPracticeDetail>
)

data class SunnahPracticeDetail(
    val id: String,
    val titleBn: String,
    val descriptionBn: String,
    val arabicDuaText: String? = null,
    val hadithSourceBn: String
)

data class DailySunnahChecklistItem(
    val id: String,
    val titleBn: String,
    val periodLabelBn: String,
    val hadithCitationBn: String
)

object ProphetLifestyleService {

    private const val PREFS_NAME = "deenlipi_prophet_lifestyle_prefs"
    private const val KEY_CHECKED_PREFIX = "sunnah_checked_"

    val lifestyleSegments: List<LifestyleTimeSegment> = listOf(
        LifestyleTimeSegment(
            id = "late_night_tahajjud",
            periodBn = "রাতের শেষ তৃতীয়াংশ",
            approxTimeBn = "রাত ০৩:৩০ – ভোর ০৫:০০",
            titleBn = "তাহাজ্জুদ, মোনাজাত ও ভোরের প্রস্তুতি",
            summaryBn = "রাসূলুল্লাহ (সা.) রাতের শেষাংশে জাগ্রত হয়ে ইবাদত, কুরআন তেলাওয়াত এবং আল্লাহর দরবারে রোনাজারিতে সময় কাটাতেন।",
            practices = listOf(
                SunnahPracticeDetail(
                    id = "p1",
                    titleBn = "জাগ্রত হয়ে মিসওয়াক ও অজু করা",
                    descriptionBn = "রাসূলুল্লাহ (সা.) রাতে ঘুম থেকে ওঠার পর সর্বপ্রথম মিসওয়াক করতেন এবং উত্তমরূপে অজু করতেন।",
                    hadithSourceBn = "সহীহ বুখারী: ২৪৫, সহীহ মুসলিম: ২৫৫"
                ),
                SunnahPracticeDetail(
                    id = "p2",
                    titleBn = "আকাশের দিকে তাকিয়ে সূরা আল-ইমরানের শেষ দশ আয়াত তেলাওয়াত",
                    descriptionBn = "ঘুম থেকে জেগে আকাশের দিকে দৃষ্টিপাত করে সূরা আলে ইমরানের শেষ আয়াতসমূহ তেলাওয়াত করতেন ও ঘুম ভাঙার দুআ পড়তেন।",
                    arabicDuaText = "اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُوْرُ",
                    hadithSourceBn = "সহীহ বুখারী: ৪৫৬৯, ৬৩১২"
                ),
                SunnahPracticeDetail(
                    id = "p3",
                    titleBn = "তাহাজ্জুদ ও বিতর নামাজ আদায়",
                    descriptionBn = "তিনি দীর্ঘ রুকু-সিজদাসহ প্রশান্তির সাথে বিতরসহ এগারো বা তেরো রাকাত তাহাজ্জুদ আদায় করতেন।",
                    hadithSourceBn = "সহীহ বুখারী: ১১২০, সহীহ মুসলিম: ৭৩৮"
                ),
                SunnahPracticeDetail(
                    id = "p4",
                    titleBn = "সেহরি ও ইস্তিগফারের সময়",
                    descriptionBn = "ভোরের পূর্বে সামান্য কিছু আহার বা সেহরি গ্রহণ এবং বেশি বেশি ক্ষমা প্রার্থনা (ইস্তিগফার) করতেন।",
                    hadithSourceBn = "সহীহ বুখারী: ৬২৬, সহীহ মুসলিম: ১০৯৭"
                )
            )
        ),
        LifestyleTimeSegment(
            id = "fajr_and_morning",
            periodBn = "ফজর ও সকাল",
            approxTimeBn = "ভোর ০৫:০০ – সকাল ০৭:৩০",
            titleBn = "ফজর, মাসনূন জিকির ও সূর্যোদয়",
            summaryBn = "ফজরের সুন্নত ঘরে আদায়, মসজিদে জামাত এবং সূর্যোদয় পর্যন্ত মসজিদে বসে মাসনূন জিকিরে নিমগ্ন থাকা।",
            practices = listOf(
                SunnahPracticeDetail(
                    id = "p5",
                    titleBn = "ফজরের দুই রাকাত সুন্নত ঘরে আদায়",
                    descriptionBn = "ফজরের দুই রাকাত সুন্নতের গুরুত্ব দিয়ে তিনি ঘরে তা সংক্ষেপে কিন্তু একনিষ্ঠভাবে আদায় করতেন।",
                    hadithSourceBn = "সহীহ বুখারী: ১১৫৯, সহীহ মুসলিম: ৭২৪"
                ),
                SunnahPracticeDetail(
                    id = "p6",
                    titleBn = "জামাতে ফজরের ফরজ নামাজ আদায়",
                    descriptionBn = "মসজিদে সাহাবিদের নিয়ে ফজরের দীর্ঘ কিরাতসহ জামাতে নামাজ আদায় করতেন।",
                    hadithSourceBn = "সহীহ মুসলিম: ৬৫৬"
                ),
                SunnahPracticeDetail(
                    id = "p7",
                    titleBn = "সূর্যোদয় পর্যন্ত জিকির ও তাসবীহ",
                    descriptionBn = "ফজরের পর তিনি নিজের জায়নামাজে সূর্যোদয় পর্যন্ত বসে সকালের জিকির ও আল্লাহর তাসবীহ পাঠ করতেন।",
                    arabicDuaText = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ ، سُبْحَانَ اللّٰهِ الْعَظِيْمِ",
                    hadithSourceBn = "সহীহ মুসলিম: ৭০৭, সহীহ বুখারী: ৬৪০৬"
                ),
                SunnahPracticeDetail(
                    id = "p8",
                    titleBn = "ইশরাক ও চাশতের (সালাতুদ দুহা) নামাজ",
                    descriptionBn = "সূর্য কিছুটা উচ্চে উঠলে চাশতের দুই বা চার রাকাত নফল নামাজ আদায় করতেন।",
                    hadithSourceBn = "সহীহ মুসলিম: ৭২০"
                )
            )
        ),
        LifestyleTimeSegment(
            id = "day_community_and_work",
            periodBn = "সকাল থেকে দুপুর",
            approxTimeBn = "সকাল ০৭:৩০ – দুপুর ০১:০০",
            titleBn = "দাওয়াত, পরিবারে সহযোগিতা ও জনসেবা",
            summaryBn = "মানুষের খোঁজখবর নেওয়া, হালাল উপার্জন, পরিবারের কাজে অংশ নেওয়া এবং দুপুরের খাবারের পর কায়লুলা।",
            practices = listOf(
                SunnahPracticeDetail(
                    id = "p9",
                    titleBn = "সাহাবিদের খোঁজখবর নেওয়া ও সুপরামর্শ দান",
                    descriptionBn = "তিনি সমাজের মানুষের অভাব-অভিযোগ শুনতেন এবং হাসি মুখে তাদের সাথে কুশল বিনিময় করতেন।",
                    hadithSourceBn = "সহীহ বুখারী: ৬০"
                ),
                SunnahPracticeDetail(
                    id = "p10",
                    titleBn = "পরিবারের কাজে সক্রিয় সহযোগিতা",
                    descriptionBn = "আম্মাজান আয়েশা (রা.) বলেন: তিনি নিজের জুতো সেলাই করতেন, কাপড় তালি দিতেন এবং পারিবারিক কাজে অংশ নিতেন।",
                    hadithSourceBn = "সহীহ বুখারী: ৬৭৬, মুসনাদে আহমাদ: ২৪২৪০"
                ),
                SunnahPracticeDetail(
                    id = "p11",
                    titleBn = "দুপুরের কায়লুলা (সামান্য বিশ্রাম)",
                    descriptionBn = "দুপুরের খাবারের পর কিছু সময়ের জন্য কায়লুলা বা বিশ্রাম নিতেন, যা রাতের তাহাজ্জুদে শক্তি জোগাতো।",
                    hadithSourceBn = "সহীহ বুখারী: ৬২৮১, সহীহ মুসলিম: ১৮০২"
                )
            )
        ),
        LifestyleTimeSegment(
            id = "midday_to_afternoon",
            periodBn = "দুপুর ও বিকেল",
            approxTimeBn = "দুপুর ০১:০০ – বিকেল ০৫:১৫",
            titleBn = "জোহর, আসর ও সমাজের দুর্বলদের সান্নিধ্য",
            summaryBn = "জোহরের সুন্নত ও ফরজ নামাজ, আসরের নামাজ এবং মেহমান ও দরিদ্রদের আহার প্রদান।",
            practices = listOf(
                SunnahPracticeDetail(
                    id = "p12",
                    titleBn = "জোহরের চার রাকাত পূর্ববর্তী সুন্নত ও ফরজ",
                    descriptionBn = "তিনি জোহরের পূর্বে চার রাকাত সুন্নত কখনোই ছাড়তেন না এবং সাহাবিদের নিয়ে জামাত করতেন।",
                    hadithSourceBn = "সহীহ বুখারী: ১১৮২"
                ),
                SunnahPracticeDetail(
                    id = "p13",
                    titleBn = "আসরের নামাজ যথাসময়ে আদায়",
                    descriptionBn = "আসরের নামাজের ওপর বিশেষ গুরুত্ব দিতেন এবং সতর্ক করতেন যাতে আসর কখনো ছুটে না যায়।",
                    hadithSourceBn = "সহীহ বুখারী: ৫৫৩"
                )
            )
        ),
        LifestyleTimeSegment(
            id = "evening_and_night",
            periodBn = "সন্ধ্যা ও রাত্রি",
            approxTimeBn = "সন্ধ্যা ০৫:১৫ – রাত ১০:০০",
            titleBn = "মাগরিব, পরিবারের সান্নিধ্য, ইশা ও শয়ন",
            summaryBn = "মাগরিবের পর সন্ধ্যার জিকির, পরিবারকে সুন্দর সময় দান, ইশার পর তাড়াতাড়ি ঘুমাতে যাওয়া।",
            practices = listOf(
                SunnahPracticeDetail(
                    id = "p14",
                    titleBn = "মাগরিব ও সন্ধ্যার মাসনূন জিকির",
                    descriptionBn = "দিনের সমাপ্তিতে আল্লাহ তাআলার শোকর ও হেফাজতে থাকার জন্য সন্ধ্যার মাসনূন জিকির করতেন।",
                    hadithSourceBn = "সহীহ বুখারী: ৩২৭৯, সহীহ মুসলিম: ২০১৩"
                ),
                SunnahPracticeDetail(
                    id = "p15",
                    titleBn = "পরিবারের সাথে সহৃদয় আচরণ ও খাবার গ্রহণ",
                    descriptionBn = "তিনি সবার সেরা স্বামী ছিলেন; স্ত্রীদের সাথে গল্প করতেন ও বিসমিল্লাহ বলে ডান হাতে পানাহার করতেন।",
                    arabicDuaText = "بِسْمِ اللّٰهِ وَعَلَىٰ بَرَكَةِ اللّٰهِ",
                    hadithSourceBn = "সুনানে তিরমিযী: ১৯৫৬, সহীহ বুখারী: ৫৩৭৬"
                ),
                SunnahPracticeDetail(
                    id = "p16",
                    titleBn = "ইশার পর দ্রুত ঘুমানো ও শয়নের সুন্নাহ",
                    descriptionBn = "ইশার পর অপ্রয়োজনীয় আড্ডা পরিহার করে অজু অবস্থায় ডান কাতে ঘুমাতেন এবং ঘুমানোর দোয়া পাঠ করতেন।",
                    arabicDuaText = "اَللّٰهُمَّ بِاسْمِكَ أَمُوْتُ وَأَحْيَا",
                    hadithSourceBn = "সহীহ বুখারী: ৫৬৮, ৬৩২৪"
                )
            )
        )
    )

    val dailySunnahChecklist: List<DailySunnahChecklistItem> = listOf(
        DailySunnahChecklistItem("s1", "ঘুম থেকে জেগে মুখে হাত বোলানো ও ঘুম ভাঙার দুআ", "ভোর", "সহীহ বুখারী: ১৮৩, ৬৩১২"),
        DailySunnahChecklistItem("s2", "ওজু ও নামাজের পূর্বে মিসওয়াক ব্যবহার", "সকাল", "সহীহ বুখারী: ৮৮৭"),
        DailySunnahChecklistItem("s3", "ফজরের পর বসে সকালের মাসনূন জিকির পাঠ", "সকাল", "সহীহ মুসলিম: ৭০৭"),
        DailySunnahChecklistItem("s4", "হাসিমুখে কথা বলা ও কারো সাথে দেখা হলে সালাম দেওয়া", "সারাদিন", "সুনানে তিরমিযী: ১৯৫৬, বুখারী: ১২"),
        DailySunnahChecklistItem("s5", "ডান হাতে পানাহার করা ও খাবার শেষে শোকর আদায়", "দুপুর", "সহীহ মুসলিম: ২০২০"),
        DailySunnahChecklistItem("s6", "পরিবারের কাজে বা অন্যের উপকারে কিছু সহযোগিতা করা", "বিকেল", "সহীহ বুখারী: ৬৭৬"),
        DailySunnahChecklistItem("s7", "মাগরিবের পর সন্ধ্যার হেফাজতের জিকির পাঠ", "সন্ধ্যা", "সহীহ বুখারী: ৩২৭৯"),
        DailySunnahChecklistItem("s8", "অজু অবস্থায় ডান কাতে শোয়া ও ঘুমানোর দুআ পাঠ", "রাত", "সহীহ বুখারী: ২৪৭, ৬৩২৪")
    )

    fun isSunnahChecked(context: Context, dateKey: String, sunnahId: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean("${KEY_CHECKED_PREFIX}${dateKey}_${sunnahId}", false)
    }

    fun toggleSunnah(context: Context, dateKey: String, sunnahId: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = "${KEY_CHECKED_PREFIX}${dateKey}_${sunnahId}"
        val next = !prefs.getBoolean(key, false)
        prefs.edit().putBoolean(key, next).apply()
        return next
    }

    fun getCompletedCount(context: Context, dateKey: String): Int {
        return dailySunnahChecklist.count { isSunnahChecked(context, dateKey, it.id) }
    }
}
