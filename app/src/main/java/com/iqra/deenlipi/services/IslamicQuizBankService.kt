package com.iqra.deenlipi.services

import android.content.Context
import com.iqra.deenlipi.config.BengaliFormat

enum class QuizCategory(val id: String, val titleBn: String) {
    QURAN("quran", "কুরআন বিষয়ক জ্ঞান"),
    HADITH("hadith", "হাদিস বিষয়ক জ্ঞান"),
    PROPHETS("prophets", "নবী-রাসূলদের জীবনী"),
    SEERAH("seerah", "রাসূলুল্লাহ ﷺ-এর সীরাত"),
    SAHABA("sahaba", "সাহাবিদের জীবন"),
    SALAH_PURITY("salah_purity", "নামাজ ও পবিত্রতা"),
    FASTING_RAMADAN("fasting_ramadan", "রোজা ও রমজান"),
    ZAKAT_SADAQAH("zakat_sadaqah", "যাকাত ও সদকা"),
    DUA_DHIKR("dua_dhikr", "দোয়া ও যিকির"),
    ISLAMIC_HISTORY("islamic_history", "ইসলামিক ইতিহাস"),
    AQEEDAH("aqeedah", "ইসলামের মৌলিক আকিদা"),
    DAILY_SUNNAH("daily_sunnah", "দৈনন্দিন জীবনের সুন্নাহ"),
    FIVE_PILLARS("five_pillars", "ইসলামের পাঁচটি স্তম্ভ"),
    HALAL_HARAM("halal_haram", "হালাল ও হারাম"),
    KIDS_BEGINNERS("kids_beginners", "শিশু ও নতুন শিক্ষার্থী")
}

enum class QuizLevel(val id: String, val labelBn: String) {
    BEGINNER("beginner", "প্রাথমিক (Beginner)"),
    INTERMEDIATE("intermediate", "মাধ্যমিক (Intermediate)"),
    ADVANCED("advanced", "উচ্চতর (Advanced)")
}

data class BankQuizQuestion(
    val id: String,
    val category: QuizCategory,
    val level: QuizLevel,
    val questionBn: String,
    val optionsBn: List<String>,
    val correctIndex: Int,
    val explanationBn: String,
    val referenceBn: String,
    val alimReviewPending: Boolean = true
)

data class QuizProgressSnapshot(
    val answeredIds: Set<String>,
    val correctIds: Set<String>,
    val wrongRevisionIds: Set<String>,
    val todayAnsweredCount: Int,
    val dailyGoal: Int,
    val streakDays: Int
)

/**
 * Expanded Research-Backed Islamic Learning Question Bank:
 * 60 authentic, non-repetitive questions spanning all 15 categories and 3 difficulty levels,
 * with persistent wrong-answer revision queue, daily goal, topic-wise progress, and streak.
 */
object IslamicQuizBankService {

    private const val PREFS_NAME = "deenlipi_quiz_bank_prefs"

    val allQuestions: List<BankQuizQuestion> = listOf(
        // 1. কুরআন বিষয়ক জ্ঞান (4)
        BankQuizQuestion(
            id = "qr_01", category = QuizCategory.QURAN, level = QuizLevel.BEGINNER,
            questionBn = "পবিত্র কুরআনে মোট কতটি সূরা রয়েছে?",
            optionsBn = listOf("১১০টি", "১১৪টি", "১২০টি", "১০৪টি"),
            correctIndex = 1,
            explanationBn = "পবিত্র কুরআনে মোট ১১৪টি সূরা এবং ৩০টি পারা (জুজ) রয়েছে।",
            referenceBn = "আল-কুরআন (সূরা আল-ফাতিহা থেকে সূরা আন-নাস)"
        ),
        BankQuizQuestion(
            id = "qr_02", category = QuizCategory.QURAN, level = QuizLevel.BEGINNER,
            questionBn = "পবিত্র কুরআনের কোন সূরার শুরুতে বিসমিল্লাহির রাহমানির রাহীম নেই?",
            optionsBn = listOf("সূরা আল-ফাতিহা", "সূরা আল-বাকারা", "সূরা আত-তাওবাহ (সূরা ৯)", "সূরা আল-ইখলাস"),
            correctIndex = 2,
            explanationBn = "সূরা আত-তাওবাহ (৯ নং সূরা)-এর শুরুতে বিসমিল্লাহ নেই। অন্যদিকে সূরা আন-নামলে বিসমিল্লাহ দুইবার এসেছে।",
            referenceBn = "আল-কুরআন, সূরা আত-তাওবাহ (৯) ও সূরা আন-নামল (২৭:৩০)"
        ),
        BankQuizQuestion(
            id = "qr_03", category = QuizCategory.QURAN, level = QuizLevel.INTERMEDIATE,
            questionBn = "কুরআনের দীর্ঘতম সূরা এবং ক্ষুদ্রতম সূরা কোনটি?",
            optionsBn = listOf("আল-ইমরান ও আন-নাস", "আল-বাকারা ও আল-কাউসার", "আন-নিসা ও আল-ইখলাস", "আল-আরাফ ও আল-আসর"),
            correctIndex = 1,
            explanationBn = "সূরা আল-বাকারা ২৮৬ আয়াতবিশিষ্ট দীর্ঘতম সূরা এবং সূরা আল-কাউসার ৩ আয়াতবিশিষ্ট ক্ষুদ্রতম সূরা।",
            referenceBn = "আল-কুরআন, সূরা আল-বাকারা (২) ও সূরা আল-কাউসার (১০৮)"
        ),
        BankQuizQuestion(
            id = "qr_04", category = QuizCategory.QURAN, level = QuizLevel.ADVANCED,
            questionBn = "সূরা আল-ফাতিহায় বিসমিল্লাহর আয়াত-সংখ্যা প্রসঙ্গে কুফী (হাফস) মুসহাফের রীতি কী?",
            optionsBn = listOf("বিসমিল্লাহ সূরা ফাতিহার ১নং আয়াত হিসেবে গণ্য (মোট ৭ আয়াত)", "মোট ৮ আয়াত", "বিসমিল্লাহ গণনা হয় না এবং মোট ৬ আয়াত", "কোনো নির্দিষ্ট রীতি নেই"),
            correctIndex = 0,
            explanationBn = "কুফী/হাফস রীতিতে বিসমিল্লাহ ১নং আয়াত এবং 'সিরাতাল্লাযীনা...' সম্পূর্ণটি ৭নং আয়াত। তবে সকল রীতিতেই সূরা ফাতিহার মোট আয়াত ৭টি।",
            referenceBn = "ইলমুল কিরাআত ও কুফী/হাফস মুসহাফ রীতি"
        ),

        // 2. হাদিস বিষয়ক জ্ঞান (4)
        BankQuizQuestion(
            id = "hd_01", category = QuizCategory.HADITH, level = QuizLevel.BEGINNER,
            questionBn = "সহীহ বুখারীর প্রথম হাদিসটির মূল শিক্ষা কী?",
            optionsBn = listOf("নামাজের রাকাত সংখ্যা", "সকল আমল নিয়্যতের ওপর নির্ভরশীল", "যাকাতের নিসাব", "হজের ফরজ"),
            correctIndex = 1,
            explanationBn = "ইমাম বুখারী (রহ.) 'ইন্নামাল আ’মালু বিন-নিয়্যাত'—অর্থাৎ সকল আমল নিয়্যতের ওপর নির্ভরশীল—এই হাদিস দিয়ে সহীহ বুখারী শুরু করেছেন।",
            referenceBn = "সহীহ বুখারী, হাদিস: ১; সহীহ মুসলিম: ১৯০৭"
        ),
        BankQuizQuestion(
            id = "hd_02", category = QuizCategory.HADITH, level = QuizLevel.BEGINNER,
            questionBn = "‘মুত্তাফাকুন আলাইহি’ বলতে কোন দুই গ্রন্থের ঐকমত্যকে বোঝায়?",
            optionsBn = listOf("আবু দাউদ ও তিরমিযী", "সহীহ বুখারী ও সহীহ মুসলিম", "ইবনে মাজাহ ও নাসাঈ", "মুসনাদে আহমাদ ও মুয়াত্তা"),
            correctIndex = 1,
            explanationBn = "যে হাদিস ইমাম বুখারী ও ইমাম মুসলিম উভয়েই একই সাহাবী থেকে তাঁদের সহীহ গ্রন্থে বর্ণনা করেছেন, তাকে মুত্তাফাকুন আলাইহি বলা হয়।",
            referenceBn = "উসূলুল হাদিস (মুকাদ্দিমা ইবনুস সালাহ)"
        ),
        BankQuizQuestion(
            id = "hd_03", category = QuizCategory.HADITH, level = QuizLevel.INTERMEDIATE,
            questionBn = "হাদিসের মূল বক্তব্যকে ‘মতন’ বলা হলে, বর্ণনাকারীদের ধারাবাহিক শৃঙ্খলকে কী বলা হয়?",
            optionsBn = listOf("তাফসীর", "সনদ / ইসনাদ", "ইজমা", "কিয়াস"),
            correctIndex = 1,
            explanationBn = "বর্ণনাকারীদের পরম্পরাকে সনদ বা ইসনাদ এবং নবীজী ﷺ-এর মূল বাণী বা কাজকে মতন বলা হয়।",
            referenceBn = "উসূলুল হাদিস (তাইসীরু মুসতালাহিল হাদিস)"
        ),
        BankQuizQuestion(
            id = "hd_04", category = QuizCategory.HADITH, level = QuizLevel.ADVANCED,
            questionBn = "সর্বাধিক হাদিস বর্ণনাকারী সাহাবী কে ছিলেন?",
            optionsBn = listOf("আবু হুরায়রা (রা.)", "উমর ইবনুল খাত্তাব (রা.)", "বিলাল ইবনে রাবাহ (রা.)", "খালিদ ইবনে ওয়ালিদ (রা.)"),
            correctIndex = 0,
            explanationBn = "আবু হুরায়রা (রা.) সর্বাধিক (৫,৩৭৪টি বর্ণনা) হাদিস বর্ণনা করেছেন; রাসূলুল্লাহ ﷺ তাঁর স্মৃতিশক্তির জন্য বিশেষ দোয়া করেছিলেন।",
            referenceBn = "সহীহ বুখারী: ১১৯; সিয়ারু আ’লামিন নুবালা"
        ),

        // 3. নবী-রাসূলদের জীবনী (4)
        BankQuizQuestion(
            id = "pr_01", category = QuizCategory.PROPHETS, level = QuizLevel.BEGINNER,
            questionBn = "পবিত্র কুরআনে কতজন নবী-রাসূলের নাম সরাসরি উল্লেখ রয়েছে?",
            optionsBn = listOf("১৫ জন", "২০ জন", "২৫ জন", "৪০ জন"),
            correctIndex = 2,
            explanationBn = "পবিত্র কুরআনে ২৫ জন নবী-রাসূলের নাম স্পষ্টভাবে উল্লেখ রয়েছে, যদিও মোট নবী-রাসূলের সংখ্যা আরও অনেক বেশি।",
            referenceBn = "আল-কুরআন (সূরা আল-আনআম ৮৩–৮৬ ও অন্যান্য সূরা)"
        ),
        BankQuizQuestion(
            id = "pr_02", category = QuizCategory.PROPHETS, level = QuizLevel.BEGINNER,
            questionBn = "কোন নবীকে ‘খলীলুল্লাহ’ (আল্লাহর অন্তরঙ্গ বন্ধু) বলা হয়?",
            optionsBn = listOf("হযরত মূসা (আ.)", "হযরত ইবরাহীম (আ.)", "হযরত ইউসুফ (আ.)", "হযরত দাউদ (আ.)"),
            correctIndex = 1,
            explanationBn = "আল্লাহ তাআলা কুরআনে হযরত ইবরাহীম (আ.)-কে নিজের খলীল হিসেবে উল্লেখ করেছেন।",
            referenceBn = "সূরা আন-নিসা (৪:১২৫)"
        ),
        BankQuizQuestion(
            id = "pr_03", category = QuizCategory.PROPHETS, level = QuizLevel.INTERMEDIATE,
            questionBn = "কোন নবীকে ‘কালীমুল্লাহ’ (যাঁর সাথে আল্লাহ সরাসরি কথা বলেছেন) বলা হয়?",
            optionsBn = listOf("হযরত নূহ (আ.)", "হযরত ঈসা (আ.)", "হযরত মূসা (আ.)", "হযরত সুলাইমান (আ.)"),
            correctIndex = 2,
            explanationBn = "তূর পাহাড়ে আল্লাহ তাআলা হযরত মূসা (আ.)-এর সাথে সরাসরি কথা বলেছিলেন।",
            referenceBn = "সূরা আন-নিসা (৪:১৬৪)"
        ),
        BankQuizQuestion(
            id = "pr_04", category = QuizCategory.PROPHETS, level = QuizLevel.ADVANCED,
            questionBn = "‘উলুল আযম’ (দৃঢ়প্রতিজ্ঞ ৫ জন শ্রেষ্ঠ রাসূল) কারা?",
            optionsBn = listOf(
                "নূহ, ইবরাহীম, মূসা, ঈসা ও মুহাম্মাদ (আলাইহিমুস সালাম)",
                "আদম, ইদরীস, হূদ, সালিহ ও লূত (আ.)",
                "দাউদ, সুলাইমান, আইয়ূব, ইউনুস ও যাকারিয়া (আ.)",
                "ইউসুফ, ইয়াকূব, ইসহাক, ইসমাঈল ও শুআইব (আ.)"
            ),
            correctIndex = 0,
            explanationBn = "সূরা আহযাব (৩৩:৭) ও সূরা শূরা (৪২:১৩)-এ এই পাঁচজন মহান রাসূলকে বিশেষভাবে উল্লেখ করা হয়েছে।",
            referenceBn = "সূরা আল-আহযাব (৩৩:৭); সূরা আশ-শূরা (৪২:১৩)"
        ),

        // 4. রাসূলুল্লাহ ﷺ-এর সীরাত (4)
        BankQuizQuestion(
            id = "sr_01", category = QuizCategory.SEERAH, level = QuizLevel.BEGINNER,
            questionBn = "রাসূলুল্লাহ ﷺ-এর ওপর সর্বপ্রথম কোন সূরার প্রথম ৫টি আয়াত নাযিল হয়?",
            optionsBn = listOf("সূরা আল-ফাতিহা", "সূরা আল-আলাক", "সূরা আল-মুদ্দাসসির", "সূরা আল-বাকারা"),
            correctIndex = 1,
            explanationBn = "হেরা গুহায় জিবরীল (আ.) সর্বপ্রথম সূরা আল-আলাকের প্রথম ৫টি আয়াত ('ইকরা বিসমি রাব্বিকাল্লাযী খালাক...') নিয়ে আগমন করেন।",
            referenceBn = "সহীহ বুখারী, হাদিস: ৩; সহীহ মুসলিম: ১৬০"
        ),
        BankQuizQuestion(
            id = "sr_02", category = QuizCategory.SEERAH, level = QuizLevel.BEGINNER,
            questionBn = "নবুওয়তের পূর্বে সত্যবাদিতা ও আমানতদারিতার জন্য মক্কাবাসী রাসূলুল্লাহ ﷺ-কে কী উপাধি দিয়েছিল?",
            optionsBn = listOf("আল-ফারূক", "আস-সাদিক ও আল-আমীন", "আসাদুল্লাহ", "যুন্নূরাইন"),
            correctIndex = 1,
            explanationBn = "নবীজী ﷺ-এর অতুলনীয় সততা ও বিশ্বস্ততার কারণে মক্কার সবাই তাঁকে আল-আমীন (বিশ্বস্ত) ও আস-সাদিক (সত্যবাদী) বলে ডাকত।",
            referenceBn = "সহীহ বুখারী: ৪৭৭০; আর-রাহীকুল মাখতূম"
        ),
        BankQuizQuestion(
            id = "sr_03", category = QuizCategory.SEERAH, level = QuizLevel.INTERMEDIATE,
            questionBn = "মদীনায় হিজরতের সময় রাসূলুল্লাহ ﷺ-এর সফরসঙ্গী সাহাবী কে ছিলেন?",
            optionsBn = listOf("উমর (রা.)", "আবু বকর সিদ্দীক (রা.)", "আলী (রা.)", "উসমান (রা.)"),
            correctIndex = 1,
            explanationBn = "হযরত আবু বকর (রা.) হিজরতের সফরে সাওর গুহায় নবীজী ﷺ-এর একান্ত সঙ্গী ছিলেন, যার প্রশংসা কুরআনে এসেছে।",
            referenceBn = "সূরা আত-তাওবাহ (৯:৪০); সহীহ বুখারী: ৩৯০৬"
        ),
        BankQuizQuestion(
            id = "sr_04", category = QuizCategory.SEERAH, level = QuizLevel.ADVANCED,
            questionBn = "বিদায় হজের ঐতিহাসিক খুতবায় রাসূলুল্লাহ ﷺ কোন মৌলিক মানবাধিকার ঘোষণা করেছিলেন?",
            optionsBn = listOf(
                "সকল মানুষের জান-মাল ও সম্মান পবিত্র এবং তাকওয়া ছাড়া কোনো বর্ণগত শ্রেষ্ঠত্ব নেই",
                "শুধু আরবদের শ্রেষ্ঠত্ব",
                "যুদ্ধই একমাত্র নীতি",
                "সম্পদের কোনো অধিকার নেই"
            ),
            correctIndex = 0,
            explanationBn = "বিদায় হজের ভাষণে নবীজী ﷺ মানুষের জীবন, সম্পদ ও সম্মানের পবিত্রতা এবং বর্ণবৈষম্যের অবসান ঘোষণা করেন।",
            referenceBn = "সহীহ বুখারী: ১৭৩৯; সহীহ মুসলিম: ১২১৮; মুসনাদে আহমাদ: ২৩৪৮৯"
        ),

        // 5. সাহাবিদের জীবন (4)
        BankQuizQuestion(
            id = "sh_01", category = QuizCategory.SAHABA, level = QuizLevel.BEGINNER,
            questionBn = "ইসলামের প্রথম খলীফা কে ছিলেন?",
            optionsBn = listOf("উমর (রা.)", "আবু বকর সিদ্দীক (রা.)", "উসমান (রা.)", "আলী (রা.)"),
            correctIndex = 1,
            explanationBn = "হযরত আবু বকর সিদ্দীক (রা.) ছিলেন প্রাপ্তবয়স্ক পুরুষদের মধ্যে প্রথম ইসলাম গ্রহণকারী এবং ইসলামের প্রথম খলীফা।",
            referenceBn = "সহীহ বুখারী: ৩৬৬৮"
        ),
        BankQuizQuestion(
            id = "sh_02", category = QuizCategory.SAHABA, level = QuizLevel.BEGINNER,
            questionBn = "ইসলামের প্রথম মুয়াযযিন কে ছিলেন?",
            optionsBn = listOf("বিলাল ইবনে রাবাহ (রা.)", "সালমান ফারসী (রা.)", "যাইদ ইবনে হারিসা (রা.)", "মুআয ইবনে জাবাল (রা.)"),
            correctIndex = 0,
            explanationBn = "হযরত বিলাল (রা.) ইসলামের প্রথম মুয়াযযিন ছিলেন; রাসূলুল্লাহ ﷺ তাঁর কণ্ঠস্বরের প্রশংসা করতেন।",
            referenceBn = "সহীহ বুখারী: ৬০৪; সুনান আবু দাউদ: ৪৯৯"
        ),
        BankQuizQuestion(
            id = "sh_03", category = QuizCategory.SAHABA, level = QuizLevel.INTERMEDIATE,
            questionBn = "কোন সাহাবীকে ‘যুন্নূরাইন’ (দুই নূরের অধিকারী) বলা হয়?",
            optionsBn = listOf("আলী (রা.)", "উসমান ইবনে আফফান (রা.)", "তালহা (রা.)", "যুবাইর (রা.)"),
            correctIndex = 1,
            explanationBn = "হযরত উসমান (রা.)-এর সাথে পর্যায়ক্রমে রাসূলুল্লাহ ﷺ-এর দুই কন্যা রুকাইয়্যাহ ও উম্মে কুলসূম (রা.)-এর বিবাহ হওয়ায় তাঁকে যুন্নূরাইন বলা হয়।",
            referenceBn = "সিয়ারু আ’লামিন নুবালা; সহীহ বুখারী: ৩৬৯৮"
        ),
        BankQuizQuestion(
            id = "sh_04", category = QuizCategory.SAHABA, level = QuizLevel.ADVANCED,
            questionBn = "হযরত উমর (রা.)-কে ‘আল-ফারূক’ উপাধি দেওয়ার কারণ কী?",
            optionsBn = listOf("তিনি খুব ধনী ছিলেন", "তাঁর ইসলাম গ্রহণে সত্য ও মিথ্যার স্পষ্ট পার্থক্য প্রকাশ পায়", "তিনি কবি ছিলেন", "তিনি ব্যবসায়ী ছিলেন"),
            correctIndex = 1,
            explanationBn = "সত্য ও মিথ্যার মধ্যে সুস্পষ্ট পার্থক্যকারী হওয়ার কারণে হযরত উমর (রা.)-কে আল-ফারূক বলা হয়।",
            referenceBn = "সহীহ বুখারী: ৩৮৬৩; তাবাকাত ইবনে সা’দ"
        ),

        // 6. নামাজ ও পবিত্রতা (4)
        BankQuizQuestion(
            id = "sp_01", category = QuizCategory.SALAH_PURITY, level = QuizLevel.BEGINNER,
            questionBn = "কুরআনে উল্লেখিত অজুর ফরজ কয়টি?",
            optionsBn = listOf("৩টি", "৪টি (মুখমণ্ডল ধোয়া, কনুইসহ হাত ধোয়া, মাথা মাসাহ ও টাখনুসহ পা ধোয়া)", "৬টি", "৭টি"),
            correctIndex = 1,
            explanationBn = "সূরা আল-মায়েদা (৫:৬)-এ অজুর ৪টি মৌলিক ফরজ অঙ্গ স্পষ্টভাবে বর্ণিত হয়েছে।",
            referenceBn = "সূরা আল-মায়েদা (৫:৬)"
        ),
        BankQuizQuestion(
            id = "sp_02", category = QuizCategory.SALAH_PURITY, level = QuizLevel.BEGINNER,
            questionBn = "সহীহ মুসলিম (৮৩১) অনুযায়ী দিনে কয়টি সময়ে নামাজ আদায় নিষিদ্ধ?",
            optionsBn = listOf("২টি সময়", "৩টি সময় (সূর্যোদয়, ঠিক মধ্যাহ্ন ও সূর্যাস্ত)", "৪টি সময়", "কোনো নিষিদ্ধ সময় নেই"),
            correctIndex = 1,
            explanationBn = "উকবা ইবনে আমির (রা.) বর্ণনা করেন, সূর্যোদয়, ঠিক মধ্যাহ্ন (জাওয়াল) ও সূর্যাস্ত—এই তিন সময়ে নামাজ নিষিদ্ধ।",
            referenceBn = "সহীহ মুসলিম, হাদিস: ৮৩১"
        ),
        BankQuizQuestion(
            id = "sp_03", category = QuizCategory.SALAH_PURITY, level = QuizLevel.INTERMEDIATE,
            questionBn = "জামাতে নামাজ আদায় করলে একাকী নামাজের তুলনায় কত গুণ বেশি সওয়াব পাওয়া যায়?",
            optionsBn = listOf("১০ গুণ", "২৭ গুণ (অপর বর্ণনায় ২৫ গুণ)", "৫ গুণ", "সমান"),
            correctIndex = 1,
            explanationBn = "সহীহ বুখারী (৬৪৫) ও মুসলিমে (৬৫০) জামাতে নামাজ ২৭ গুণ শ্রেষ্ঠ বলা হয়েছে।",
            referenceBn = "সহীহ বুখারী: ৬৪৫; সহীহ মুসলিম: ৬৫০"
        ),
        BankQuizQuestion(
            id = "sp_04", category = QuizCategory.SALAH_PURITY, level = QuizLevel.ADVANCED,
            questionBn = "আসরের ওয়াক্ত নির্ধারণে হানাফি ও শাফেয়ী মাযহাবের মূল পার্থক্য কী?",
            optionsBn = listOf(
                "ছায়ার দৈর্ঘ্য: হানাফিতে দ্বিগুণ ছায়া (২ গুণ), শাফেয়ীতে একগুণ ছায়া (১ গুণ)",
                "কোনো পার্থক্য নেই",
                "হানাফিতে সূর্যাস্তের পর",
                "শাফেয়ীতে ফজরের আগে"
            ),
            correctIndex = 0,
            explanationBn = "মূল ছায়া ব্যতীত কোনো বস্তুর ছায়া একগুণ হলে শাফেয়ী/জমহূর মতে এবং দ্বিগুণ হলে ইমাম আবু হানীফা (রহ.)-এর মতে আসরের ওয়াক্ত শুরু হয়।",
            referenceBn = "আল-ফিকহুল ইসলামী ওয়া আদিল্লাতুহু"
        ),

        // 7. রোজা ও রমজান (4)
        BankQuizQuestion(
            id = "rm_01", category = QuizCategory.FASTING_RAMADAN, level = QuizLevel.BEGINNER,
            questionBn = "কোন হিজরি সনে রমজানের রোজা ফরজ করা হয়?",
            optionsBn = listOf("১ম হিজরি", "২য় হিজরি", "৫ম হিজরি", "৮ম হিজরি"),
            correctIndex = 1,
            explanationBn = "২য় হিজরি সনের শাবান মাসে সূরা বাকারার ১৮৩ নং আয়াতের মাধ্যমে রমজানের রোজা ফরজ হয়।",
            referenceBn = "সূরা আল-বাকারা (২:১৮৩); যাদুল মা’আদ"
        ),
        BankQuizQuestion(
            id = "rm_02", category = QuizCategory.FASTING_RAMADAN, level = QuizLevel.BEGINNER,
            questionBn = "ভুলবশত রোজা অবস্থায় কিছু খেয়ে বা পান করে ফেললে রোজার কী অবস্থা হবে?",
            optionsBn = listOf("রোজা ভেঙে যাবে", "রোজা ভাঙবে না, আল্লাহই তাকে খাইয়েছেন", "কাফফারা দিতে হবে", "পুনরায় নিয়ত করতে হবে"),
            correctIndex = 1,
            explanationBn = "রাসূলুল্লাহ ﷺ বলেছেন: যে ব্যক্তি ভুলে খেয়ে বা পান করে ফেলল, সে যেন তার রোজা পূর্ণ করে; কারণ আল্লাহই তাকে খাইয়েছেন ও পান করিয়েছেন।",
            referenceBn = "সহীহ বুখারী: ১৯৩৩; সহীহ মুসলিম: ১১৫৫"
        ),
        BankQuizQuestion(
            id = "rm_03", category = QuizCategory.FASTING_RAMADAN, level = QuizLevel.INTERMEDIATE,
            questionBn = "লাইলাতুল কদর রমজানের কোন রাতগুলোতে অনুসন্ধান করার নির্দেশ রয়েছে?",
            optionsBn = listOf("প্রথম দশকের রাতে", "শেষ দশকের বেজোড় রাতগুলোতে (২১, ২৩, ২৫, ২৭, ২৯)", "শুধু ১৫তম রাতে", "শুধু প্রথম রাতে"),
            correctIndex = 1,
            explanationBn = "রাসূলুল্লাহ ﷺ রমজানের শেষ দশকের বেজোড় রাতগুলোতে লাইলাতুল কদর অন্বেষণ করার নির্দেশ দিয়েছেন।",
            referenceBn = "সহীহ বুখারী: ২০১৭; সহীহ মুসলিম: ১১৬৯"
        ),
        BankQuizQuestion(
            id = "rm_04", category = QuizCategory.FASTING_RAMADAN, level = QuizLevel.ADVANCED,
            questionBn = "সাহরীর ক্ষেত্রে হাদিসের স্পষ্ট নির্দেশনা কী?",
            optionsBn = listOf("সাহরী না খাওয়া উত্তম", "সাহরী খাওয়া সুন্নাহ ও এতে বরকত রয়েছে", "সাহরী ফরজ", "শুধু পানি খাওয়া নিষিদ্ধ"),
            correctIndex = 1,
            explanationBn = "রাসূলুল্লাহ ﷺ বলেছেন: তোমরা সাহরী খাও, কারণ সাহরীতে বরকত রয়েছে।",
            referenceBn = "সহীহ বুখারী: ১৯২৩; সহীহ মুসলিম: ১০৯৫"
        ),

        // 8. যাকাত ও সদকা (4)
        BankQuizQuestion(
            id = "zk_01", category = QuizCategory.ZAKAT_SADAQAH, level = QuizLevel.BEGINNER,
            questionBn = "নিসাব পরিমাণ সম্পদ পূর্ণ এক চন্দ্রবছর অতিক্রম করলে শতকরা কত ভাগ যাকাত ফরজ হয়?",
            optionsBn = listOf("৫%", "২.৫% (চল্লিশ ভাগের এক ভাগ)", "১০%", "১%"),
            correctIndex = 1,
            explanationBn = "স্বর্ণ, রৌপ্য, নগদ অর্থ ও ব্যবসায়িক পণ্যের ওপর নিসাব পূর্ণ হয়ে এক বছর অতিবাহিত হলে ২.৫% যাকাত আদায় ফরজ।",
            referenceBn = "সহীহ বুখারী: ১৪৫৪; সুনান আবু দাউদ: ১৫৭২"
        ),
        BankQuizQuestion(
            id = "zk_02", category = QuizCategory.ZAKAT_SADAQAH, level = QuizLevel.BEGINNER,
            questionBn = "পবিত্র কুরআনে যাকাত ব্যয়ের মোট কয়টি খাত নির্দিষ্ট করে দেওয়া হয়েছে?",
            optionsBn = listOf("৪টি", "৬টি", "৮টি", "১০টি"),
            correctIndex = 2,
            explanationBn = "সূরা আত-তাওবাহ (৯:৬০)-এ ফকীর, মিসকীনসহ মোট ৮টি খাতে যাকাত ব্যয়ের নির্দেশ রয়েছে।",
            referenceBn = "সূরা আত-তাওবাহ (৯:৬০)"
        ),
        BankQuizQuestion(
            id = "zk_03", category = QuizCategory.ZAKAT_SADAQAH, level = QuizLevel.INTERMEDIATE,
            questionBn = "হাদিসে ‘সদকায়ে জারিয়াহ’ বলতে কী বোঝানো হয়েছে?",
            optionsBn = listOf("শুধু রমজানের দান", "এমন কল্যাণকর কাজ যার সওয়াব মৃত্যুর পরও চলমান থাকে", "ঋণ প্রদান", "এককালীন খাবার"),
            correctIndex = 1,
            explanationBn = "সদকায়ে জারিয়াহ, উপকারী ইলম এবং নেক সন্তানের দোয়া—এই তিনটির সওয়াব মৃত্যুর পরও অব্যাহত থাকে।",
            referenceBn = "সহীহ মুসলিম, হাদিস: ১৬৩১"
        ),
        BankQuizQuestion(
            id = "zk_04", category = QuizCategory.ZAKAT_SADAQAH, level = QuizLevel.ADVANCED,
            questionBn = "স্বর্ণ ও রৌপ্যের প্রচলিত যাকাতের নিসাব কতটুকু?",
            optionsBn = listOf("সাড়ে ৭ ভরি স্বর্ণ অথবা সাড়ে ৫২ ভরি রৌপ্য", "১ ভরি স্বর্ণ", "২০ ভরি স্বর্ণ", "১০০ ভরি রৌপ্য"),
            correctIndex = 0,
            explanationBn = "২০ মিসকাল (প্রায় ৮৭.৪৮ গ্রাম বা সাড়ে ৭ ভরি) স্বর্ণ অথবা ২০০ দিরহাম (প্রায় ৬১২.৩৬ গ্রাম বা সাড়ে ৫২ ভরি) রৌপ্য যাকাতের নিসাব।",
            referenceBn = "সুনান আবু দাউদ: ১৫৭৩; আল-ফিকহুল ইসলামী"
        ),

        // 9. দোয়া ও যিকির (4)
        BankQuizQuestion(
            id = "dd_01", category = QuizCategory.DUA_DHIKR, level = QuizLevel.BEGINNER,
            questionBn = "ক্ষমা প্রার্থনার শ্রেষ্ঠ দোয়া বা ‘সাইয়্যিদুল ইস্তিগফার’ কোন হাদিস গ্রন্থে বর্ণিত হয়েছে?",
            optionsBn = listOf("সহীহ বুখারী (হাদিস ৬৩০৬)", "ইবনে মাজাহ", "কোনো হাদিসে নেই", "মুয়াত্তা"),
            correctIndex = 0,
            explanationBn = "শাদ্দাদ ইবনে আওস (রা.) থেকে সহীহ বুখারীতে (৬৩০৬) সাইয়্যিদুল ইস্তিগফার বর্ণিত হয়েছে।",
            referenceBn = "সহীহ বুখারী, হাদিস: ৬৩০৬"
        ),
        BankQuizQuestion(
            id = "dd_02", category = QuizCategory.DUA_DHIKR, level = QuizLevel.BEGINNER,
            questionBn = "কোন যিকিরটিকে রাসূলুল্লাহ ﷺ ‘জান্নাতের ভান্ডারসমূহের একটি ভান্ডার’ বলেছেন?",
            optionsBn = listOf("লা হাওলা ওয়ালা কুওয়াতা ইল্লা বিল্লাহ", "বিসমিল্লাহ", "মাশাআল্লাহ", "ইন শা আল্লাহ"),
            correctIndex = 0,
            explanationBn = "আবু মূসা আশআরী (রা.)-কে নবীজী ﷺ বলেছিলেন, 'লা হাওলা ওয়ালা কুওয়াতা ইল্লা বিল্লাহ' হলো জান্নাতের ভান্ডার।",
            referenceBn = "সহীহ বুখারী: ৪২০৫; সহীহ মুসলিম: ২৭০৪"
        ),
        BankQuizQuestion(
            id = "dd_03", category = QuizCategory.DUA_DHIKR, level = QuizLevel.INTERMEDIATE,
            questionBn = "নবীজী ﷺ-এর ওপর একবার দরুদ পাঠ করলে আল্লাহ বান্দার ওপর কতবার রহমত বর্ষণ করেন?",
            optionsBn = listOf("১ বার", "৫ বার", "১০ বার", "৩ বার"),
            correctIndex = 2,
            explanationBn = "রাসূলুল্লাহ ﷺ বলেছেন: যে আমার ওপর একবার দরুদ পড়বে, আল্লাহ তার ওপর দশবার রহমত নাযিল করবেন।",
            referenceBn = "সহীহ মুসলিম, হাদিস: ৪০৮"
        ),
        BankQuizQuestion(
            id = "dd_04", category = QuizCategory.DUA_DHIKR, level = QuizLevel.ADVANCED,
            questionBn = "কোন দুটি বাক্য জিহ্বায় হালকা, মীযানের পাল্লায় ভারী এবং রহমানের নিকট অতি প্রিয়?",
            optionsBn = listOf(
                "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম",
                "আল্লাহু আকবার ওয়া লিল্লাহিল হামদ",
                "আস্তাগফিরুল্লাহ ওয়া আতূবু ইলাইহ",
                "হাসবুনাল্লাহু ওয়া নি’মাল ওয়াকীল"
            ),
            correctIndex = 0,
            explanationBn = "সহীহ বুখারীর সর্বশেষ হাদিসে এই দুটি মহান তাসবীহের কথা উল্লেখ রয়েছে।",
            referenceBn = "সহীহ বুখারী: ৬৪০৬, ৭৫৬৩; সহীহ মুসলিম: ২৬৯৪"
        ),

        // 10. ইসলামিক ইতিহাস (4)
        BankQuizQuestion(
            id = "ih_01", category = QuizCategory.ISLAMIC_HISTORY, level = QuizLevel.BEGINNER,
            questionBn = "ইসলামের ইতিহাসে প্রথম সম্মুখ যুদ্ধ ‘বদর যুদ্ধ’ কত হিজরিতে সংঘটিত হয়?",
            optionsBn = listOf("১ম হিজরি", "২য় হিজরির ১৭ রমজান", "৫ম হিজরি", "৮ম হিজরি"),
            correctIndex = 1,
            explanationBn = "২য় হিজরির ১৭ রমজান ৩১৩ জন সাহাবী নিয়ে ঐতিহাসিক বদর যুদ্ধ সংঘটিত হয়।",
            referenceBn = "সূরা আল-ইমরান (৩:১২৩); সহীহ বুখারী: ৩৯৫৬"
        ),
        BankQuizQuestion(
            id = "ih_02", category = QuizCategory.ISLAMIC_HISTORY, level = QuizLevel.BEGINNER,
            questionBn = "মক্কা বিজয় কত হিজরিতে হয়েছিল?",
            optionsBn = listOf("৬ষ্ঠ হিজরি", "৮ম হিজরির রমজান মাসে", "১০ম হিজরি", "৩য় হিজরি"),
            correctIndex = 1,
            explanationBn = "৮ম হিজরির রমজান মাসে রক্তপাতহীনভাবে মক্কা বিজিত হয় এবং নবীজী ﷺ সাধারণ ক্ষমা ঘোষণা করেন।",
            referenceBn = "সহীহ বুখারী: ৪২৭৬"
        ),
        BankQuizQuestion(
            id = "ih_03", category = QuizCategory.ISLAMIC_HISTORY, level = QuizLevel.INTERMEDIATE,
            questionBn = "কোন খলীফার আমলে প্রথম হিজরি সন প্রবর্তিত হয়?",
            optionsBn = listOf("আবু বকর (রা.)", "উমর ইবনুল খাত্তাব (রা.)", "উসমান (রা.)", "আলী (রা.)"),
            correctIndex = 1,
            explanationBn = "হযরত উমর (রা.) সাহাবীদের পরামর্শক্রমে নবীজী ﷺ-এর হিজরতকে ভিত্তি ধরে হিজরি ক্যালেন্ডার প্রবর্তন করেন।",
            referenceBn = "ফাতহুল বারী (ইবনে হাজার); আল-বিদায়া ওয়ান নিহায়া"
        ),
        BankQuizQuestion(
            id = "ih_04", category = QuizCategory.ISLAMIC_HISTORY, level = QuizLevel.ADVANCED,
            questionBn = "কোন সাহাবীর নেতৃত্বে পবিত্র কুরআন প্রথম গ্রন্থাকারে (মুসহাফ) সংকলন করা হয়?",
            optionsBn = listOf("যাইদ ইবনে সাবিত (রা.)", "মুআয ইবনে জাবাল (রা.)", "আবু দারদা (রা.)", "আবদুল্লাহ ইবনে উমর (রা.)"),
            correctIndex = 0,
            explanationBn = "হযরত আবু বকর (রা.)-এর নির্দেশে ওহী লেখক যাইদ ইবনে সাবিত (রা.) অত্যন্ত সতর্কতার সাথে কুরআন একত্রিত করেন।",
            referenceBn = "সহীহ বুখারী, হাদিস: ৪৯৮৬"
        ),

        // 11. ইসলামের মৌলিক আকিদা (4)
        BankQuizQuestion(
            id = "aq_01", category = QuizCategory.AQEEDAH, level = QuizLevel.BEGINNER,
            questionBn = "ঈমানের মৌলিক রুকন (বিশ্বাসের মূল স্তম্ভ) কয়টি?",
            optionsBn = listOf("৪টি", "৫টি", "৬টি", "৭টি"),
            correctIndex = 2,
            explanationBn = "ঈমানের ৬টি রুকন: আল্লাহ, ফেরেশতা, আসমানী কিতাব, রাসূলগণ, শেষ দিবস (আখিরাত) এবং তাকদীরের ভালো-মন্দের প্রতি বিশ্বাস।",
            referenceBn = "সহীহ মুসলিম, হাদিস: ৮ (হাদিসে জিবরীল)"
        ),
        BankQuizQuestion(
            id = "aq_02", category = QuizCategory.AQEEDAH, level = QuizLevel.BEGINNER,
            questionBn = "আল্লাহর সবচেয়ে বড় অক্ষমণীয় গুনাহ কোনটি (তাওবা ছাড়া মারা গেলে)?",
            optionsBn = listOf("আল্লাহর সাথে শিরক (অংশীদার স্থাপন) করা", "মিথ্যা বলা", "রাগ করা", "কৃপণতা করা"),
            correctIndex = 0,
            explanationBn = "আল্লাহ তাআলা শিরকের গুনাহ ক্ষমা করেন না (তাওবা ব্যতীত মারা গেলে), তবে এর নিচের যেকোনো গুনাহ যাকে ইচ্ছা ক্ষমা করেন।",
            referenceBn = "সূরা আন-নিসা (৪:৪৮)"
        ),
        BankQuizQuestion(
            id = "aq_03", category = QuizCategory.AQEEDAH, level = QuizLevel.INTERMEDIATE,
            questionBn = "‘ইহসান’ বলতে হাদিসে জিবরীলে কী বোঝানো হয়েছে?",
            optionsBn = listOf(
                "এমনভাবে আল্লাহর ইবাদত করা যেন তুমি তাঁকে দেখছ, আর না দেখলেও তিনি তোমাকে দেখছেন",
                "শুধু দান করা",
                "বেশি ভ্রমণ করা",
                "নীরব থাকা"
            ),
            correctIndex = 0,
            explanationBn = "ইহসান হলো দ্বীনের সর্বোচ্চ স্তর—আল্লাহর সার্বক্ষণিক পর্যবেক্ষণের অনুভূতি নিয়ে ইবাদত ও জীবনযাপন করা।",
            referenceBn = "সহীহ বুখারী: ৫০; সহীহ মুসলিম: ৮"
        ),
        BankQuizQuestion(
            id = "aq_04", category = QuizCategory.AQEEDAH, level = QuizLevel.ADVANCED,
            questionBn = "আসমানী প্রধান চারটি কিতাব কোন চারজন রাসূলের ওপর নাযিল হয়েছে?",
            optionsBn = listOf(
                "তাওরাত (মূসা), যাবূর (দাউদ), ইঞ্জীল (ঈসা) ও কুরআন (মুহাম্মাদ ﷺ)",
                "তাওরাত (ইবরাহীম), যাবূর (ইউসুফ), ইঞ্জীল (নূহ), কুরআন (মুহাম্মাদ ﷺ)",
                "তাওরাত (দাউদ), যাবূর (মূসা), ইঞ্জীল (ইয়াহইয়া), কুরআন (মুহাম্মাদ ﷺ)",
                "শুধু দুটি কিতাব"
            ),
            correctIndex = 0,
            explanationBn = "আল্লাহ তাআলা মূসা (আ.)-কে তাওরাত, দাউদ (আ.)-কে যাবূর, ঈসা (আ.)-কে ইঞ্জীল এবং সর্বশেষ নবী মুহাম্মাদ ﷺ-কে পবিত্র কুরআন দান করেছেন।",
            referenceBn = "সূরা আন-নিসা (৪:১৬৩); সূরা আল-মায়েদা (৫:৪৬–৪৮)"
        ),

        // 12. দৈনন্দিন জীবনের সুন্নাহ (4)
        BankQuizQuestion(
            id = "sn_01", category = QuizCategory.DAILY_SUNNAH, level = QuizLevel.BEGINNER,
            questionBn = "খাওয়ার শুরুতে বিসমিল্লাহ বলতে ভুলে গেলে এবং মাঝে মনে পড়লে কী বলতে হয়?",
            optionsBn = listOf("আলহামদুলিল্লাহ", "বিসমিল্লাহি ফী আউওয়ালিহী ওয়া আখিরিহী", "সুবহানাল্লাহ", "কিছুই বলতে হয় না"),
            correctIndex = 1,
            explanationBn = "খাওয়ার মাঝে মনে পড়লে 'বিসমিল্লাহি ফী আউওয়ালিহী ওয়া আখিরিহী' (শুরুতে ও শেষে আল্লাহর নামে) বলা সুন্নাহ।",
            referenceBn = "জামে আত-তিরমিযী: ১৮৫৮; সুনান আবু দাউদ: ৩৭৬৭ (সহীহ)"
        ),
        BankQuizQuestion(
            id = "sn_02", category = QuizCategory.DAILY_SUNNAH, level = QuizLevel.BEGINNER,
            questionBn = "রাতে ঘুমানোর সময় কোন কাত হয়ে শোয়া রাসূলুল্লাহ ﷺ-এর সুন্নাহ?",
            optionsBn = listOf("বাম কাত হয়ে", "ডান কাত হয়ে (অজু অবস্থায়)", "উপুড় হয়ে", "কোনো নিয়ম নেই"),
            correctIndex = 1,
            explanationBn = "নবীজী ﷺ অজু করে ডান কাত হয়ে ঘুমানোর নির্দেশ দিয়েছেন এবং উপুড় হয়ে শুতে নিষেধ করেছেন।",
            referenceBn = "সহীহ বুখারী: ২৪৭; সহীহ মুসলিম: ২৭১০"
        ),
        BankQuizQuestion(
            id = "sn_03", category = QuizCategory.DAILY_SUNNAH, level = QuizLevel.INTERMEDIATE,
            questionBn = "অজু, পোশাক পরিধান ও ভালো কাজে কোন দিক থেকে শুরু করা সুন্নাহ?",
            optionsBn = listOf("বাম দিক থেকে", "ডান দিক থেকে", "যেকোনো দিক", "নিচ থেকে"),
            correctIndex = 1,
            explanationBn = "আয়েশা (রা.) বলেন: নবীজী ﷺ জুতো পরা, চুল আঁচড়ানো, পবিত্রতা অর্জন এবং সকল সম্মানজনক কাজে ডান দিক থেকে শুরু করতে ভালোবাসতেন।",
            referenceBn = "সহীহ বুখারী: ১৬৮; সহীহ মুসলিম: ২৬৮"
        ),
        BankQuizQuestion(
            id = "sn_04", category = QuizCategory.DAILY_SUNNAH, level = QuizLevel.ADVANCED,
            questionBn = "মুসলিম ভাইয়ের সাথে সাক্ষাতে হাসিমুখে কথা বলাকে হাদিসে কী বলা হয়েছে?",
            optionsBn = listOf("সাধারণ ভদ্রতা", "সদকা (দান)", "ওয়াজিব", "মাকরূহ"),
            correctIndex = 1,
            explanationBn = "রাসূলুল্লাহ ﷺ বলেছেন: তোমার ভাইয়ের মুখের দিকে মুচকি হাসাও তোমার জন্য সদকা।",
            referenceBn = "জামে আত-তিরমিযী, হাদিস: ১৯৫৬ (সহীহ)"
        ),

        // 13. ইসলামের পাঁচটি স্তম্ভ (4)
        BankQuizQuestion(
            id = "fp_01", category = QuizCategory.FIVE_PILLARS, level = QuizLevel.BEGINNER,
            questionBn = "ইসলামের পাঁচটি স্তম্ভের প্রথম স্তম্ভ কোনটি?",
            optionsBn = listOf("নামাজ", "কালিমায়ে শাহাদাত (তাওহীদ ও রিসালাতের সাক্ষ্য)", "রোজা", "যাকাত"),
            correctIndex = 1,
            explanationBn = "ইসলামের ভিত্তি ৫টি বিষয়ের ওপর: শাহাদাত, সালাত, যাকাত, হজ ও রমজানের রোজা।",
            referenceBn = "সহীহ বুখারী: ৮; সহীহ মুসলিম: ১৬"
        ),
        BankQuizQuestion(
            id = "fp_02", category = QuizCategory.FIVE_PILLARS, level = QuizLevel.BEGINNER,
            questionBn = "সামর্থ্যবান মুসলিমের ওপর জীবনে কতবার হজ করা ফরজ?",
            optionsBn = listOf("প্রতি বছর", "জীবনে একবার", "তিনবার", "দশ বছরে একবার"),
            correctIndex = 1,
            explanationBn = "শারীরিক ও আর্থিকভাবে সামর্থ্যবান মুসলিমের ওপর জীবনে একবার হজ করা ফরজ।",
            referenceBn = "সূরা আল-ইমরান (৩:৯৭); সহীহ মুসলিম: ১৩৩৭"
        ),
        BankQuizQuestion(
            id = "fp_03", category = QuizCategory.FIVE_PILLARS, level = QuizLevel.INTERMEDIATE,
            questionBn = "কিয়ামতের দিন বান্দার কাছ থেকে সর্বপ্রথম কোন আমলের হিসাব নেওয়া হবে?",
            optionsBn = listOf("ব্যবসা-বাণিজ্য", "সালাত (নামাজ)", "সফর", "ঘুম"),
            correctIndex = 1,
            explanationBn = "কিয়ামতের দিন বান্দার সর্বপ্রথম হিসাব হবে নামাজের; নামাজ ঠিক হলে বাকি আমলও সফল হবে।",
            referenceBn = "সুনান আবু দাউদ: ৮৬৪; জামে আত-তিরমিযী: ৪১৩ (সহীহ)"
        ),
        BankQuizQuestion(
            id = "fp_04", category = QuizCategory.FIVE_PILLARS, level = QuizLevel.ADVANCED,
            questionBn = "ইসলামের স্তম্ভগুলোর মধ্যে কোনটি আর্থিক ও সামাজিক ভারসাম্য প্রতিষ্ঠা করে?",
            optionsBn = listOf("যাকাত", "শুধু তিলাওয়াত", "ইতিকাফ", "মিসওয়াক"),
            correctIndex = 0,
            explanationBn = "যাকাত ধনীদের সম্পদে দরিদ্র ও অভাবীদের নির্ধারিত অধিকার নিশ্চিত করে সমাজে অর্থনৈতিক ন্যায়বিচার প্রতিষ্ঠা করে।",
            referenceBn = "সূরা আয-যারিয়াত (৫১:১৯); সহীহ বুখারী: ১৩৯৫"
        ),

        // 14. হালাল ও হারাম (4)
        BankQuizQuestion(
            id = "hh_01", category = QuizCategory.HALAL_HARAM, level = QuizLevel.BEGINNER,
            questionBn = "ইসলামে সুদ (রিবা) লেনদেনের বিধান কী?",
            optionsBn = listOf("মুবাহ", "সম্পূর্ণ হারাম ও কবীরা গুনাহ", "মাকরূহ", "ব্যবসায়িক লাভের মতো"),
            correctIndex = 1,
            explanationBn = "আল্লাহ তাআলা ক্রয়-বিক্রয়কে হালাল করেছেন এবং সুদকে সম্পূর্ণ হারাম করেছেন।",
            referenceBn = "সূরা আল-বাকারা (২:২৭৫); সহীহ মুসলিম: ১৫৯৮"
        ),
        BankQuizQuestion(
            id = "hh_02", category = QuizCategory.HALAL_HARAM, level = QuizLevel.BEGINNER,
            questionBn = "কোনো মুসলিমের অনুপস্থিতিতে তার দোষ-ত্রুটি চর্চা করা (গীবত)-কে কুরআনে কিসের সাথে তুলনা করা হয়েছে?",
            optionsBn = listOf("মৃত ভাইয়ের গোশত খাওয়ার সাথে", "সাধারণ গল্পের সাথে", "সময়ের অপচয়ের সাথে", "ভুলের সাথে"),
            correctIndex = 0,
            explanationBn = "সূরা আল-হুজুরাত (৪৯:১২)-এ গীবতকে নিজের মৃত ভাইয়ের গোশত ভক্ষণের মতো জঘন্য কাজ বলা হয়েছে।",
            referenceBn = "সূরা আল-হুজুরাত (৪৯:১২)"
        ),
        BankQuizQuestion(
            id = "hh_03", category = QuizCategory.HALAL_HARAM, level = QuizLevel.INTERMEDIATE,
            questionBn = "হালাল ও হারামের মধ্যবর্তী সন্দেহজনক (মুশতাবিহাত) বিষয়ে হাদিসের নির্দেশনা কী?",
            optionsBn = listOf("নির্দ্বিধায় গ্রহণ করা", "সন্দেহজনক বিষয় পরিহার করা যেন দ্বীন ও সম্মান নিরাপদ থাকে", "কেবল রাতে করা", "অন্যের ওপর চাপানো"),
            correctIndex = 1,
            explanationBn = "যে ব্যক্তি সন্দেহজনক বিষয়গুলো থেকে বেঁচে থাকল, সে তার দ্বীন ও সম্মানকে পবিত্র রাখল।",
            referenceBn = "সহীহ বুখারী: ৫২; সহীহ মুসলিম: ১৫৯৯"
        ),
        BankQuizQuestion(
            id = "hh_04", category = QuizCategory.HALAL_HARAM, level = QuizLevel.ADVANCED,
            questionBn = "হালাল উপার্জনের সাথে দোয়া কবুলের সম্পর্ক কী?",
            optionsBn = listOf("কোনো সম্পর্ক নেই", "হালাল খাদ্য ও উপার্জন দোয়া কবুলের অন্যতম প্রধান শর্ত", "শুধু ভাষা ঠিক থাকলেই হয়", "ধনী হলেই দোয়া কবুল হয়"),
            correctIndex = 1,
            explanationBn = "সহীহ মুসলিমে বর্ণিত হয়েছে: যার খাদ্য, পানীয় ও পোশাক হারাম, তার দোয়া কীভাবে কবুল হবে?",
            referenceBn = "সহীহ মুসলিম, হাদিস: ১০১৫"
        ),

        // 15. শিশু ও নতুন শিক্ষার্থী (4)
        BankQuizQuestion(
            id = "kb_01", category = QuizCategory.KIDS_BEGINNERS, level = QuizLevel.BEGINNER,
            questionBn = "কোনো ভালো কাজ শুরু করার আগে আমাদের কী বলতে হয়?",
            optionsBn = listOf("বিসমিল্লাহির রাহমানির রাহীম", "আস্তাগফিরুল্লাহ", "ইন্না লিল্লাহ", "শুভ সকাল"),
            correctIndex = 0,
            explanationBn = "আল্লাহর নামে (বিসমিল্লাহ বলে) যেকোনো ভালো কাজ শুরু করলে তাতে বরকত হয়।",
            referenceBn = "সহীহ বুখারী: ৫৩৭৬ (খাওয়ার শুরুতে বিসমিল্লাহ)"
        ),
        BankQuizQuestion(
            id = "kb_02", category = QuizCategory.KIDS_BEGINNERS, level = QuizLevel.BEGINNER,
            questionBn = "দুইজন মুসলিম একে অপরের সাথে দেখা হলে প্রথমে কী বলবে?",
            optionsBn = listOf("হ্যালো", "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ", "ভালো আছো?", "বিদায়"),
            correctIndex = 1,
            explanationBn = "সালামের প্রসার ঘটালে পরস্পরের মধ্যে ভালোবাসা সৃষ্টি হয়; এর অর্থ: আপনার ওপর শান্তি ও আল্লাহর রহমত বর্ষিত হোক।",
            referenceBn = "সহীহ মুসলিম, হাদিস: ৫৪"
        ),
        BankQuizQuestion(
            id = "kb_03", category = QuizCategory.KIDS_BEGINNERS, level = QuizLevel.BEGINNER,
            questionBn = "আল্লাহর নেয়ামত পেলে বা খাবার শেষ করলে কৃতজ্ঞতা জানিয়ে কী বলতে হয়?",
            optionsBn = listOf("আলহামদুলিল্লাহ", "সুবহানাল্লাহ", "আস্তাগফিরুল্লাহ", "লা হাওলা"),
            correctIndex = 0,
            explanationBn = "আলহামদুলিল্লাহ অর্থ সকল প্রশংসা একমাত্র আল্লাহর জন্য—শুকরিয়া আদায় করলে আল্লাহ নেয়ামত বাড়িয়ে দেন।",
            referenceBn = "সূরা ইবরাহীম (১৪:৭); সহীহ মুসলিম: ২৭৩৪"
        ),
        BankQuizQuestion(
            id = "kb_04", category = QuizCategory.KIDS_BEGINNERS, level = QuizLevel.INTERMEDIATE,
            questionBn = "পৃথিবীতে আল্লাহর পর আমাদের সবচেয়ে বেশি সদ্ব্যবহার ও সম্মান পাওয়ার অধিকার কার?",
            optionsBn = listOf("বন্ধুদের", "মা-বাবার (বিশেষত মায়ের)", "প্রতিবেশীর", "অপরিচিতের"),
            correctIndex = 1,
            explanationBn = "এক সাহাবী জিজ্ঞেস করলে নবীজী ﷺ তিনবার বললেন 'তোমার মা', অতঃপর চতুর্থবার বললেন 'তোমার বাবা'।",
            referenceBn = "সহীহ বুখারী: ৫৯৭১; সহীহ মুসলিম: ২৫৪৮"
        )
    )

    fun filterQuestions(
        category: QuizCategory? = null,
        level: QuizLevel? = null
    ): List<BankQuizQuestion> {
        return allQuestions.filter { q ->
            (category == null || q.category == category) &&
                (level == null || q.level == level)
        }
    }

    fun getDailyQuiz(dayOfYear: Int, count: Int = 5): List<BankQuizQuestion> {
        if (allQuestions.isEmpty()) return emptyList()
        val start = ((dayOfYear.coerceAtLeast(1) - 1) * count) % allQuestions.size
        return (0 until count.coerceAtMost(allQuestions.size)).map { offset ->
            allQuestions[(start + offset) % allQuestions.size]
        }
    }

    fun getRevisionQuestions(context: Context): List<BankQuizQuestion> {
        val wrongIds = loadProgress(context).wrongRevisionIds
        return allQuestions.filter { it.id in wrongIds }
    }

    fun loadProgress(context: Context): QuizProgressSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = BengaliFormat.todayDateKey()
        val answered = prefs.getStringSet("answered_ids", emptySet()) ?: emptySet()
        val correct = prefs.getStringSet("correct_ids", emptySet()) ?: emptySet()
        val wrong = prefs.getStringSet("wrong_ids", emptySet()) ?: emptySet()
        val todayCount = prefs.getInt("today_count_$today", 0)
        val dailyGoal = prefs.getInt("daily_goal", 5)
        val streak = prefs.getInt("streak_days", 0)
        return QuizProgressSnapshot(
            answeredIds = answered,
            correctIds = correct,
            wrongRevisionIds = wrong,
            todayAnsweredCount = todayCount,
            dailyGoal = dailyGoal,
            streakDays = streak
        )
    }

    fun recordAnswer(context: Context, questionId: String, isCorrect: Boolean): QuizProgressSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = BengaliFormat.todayDateKey()
        val yesterday = BengaliFormat.dateKeyForOffsetDays(-1)

        val answered = (prefs.getStringSet("answered_ids", emptySet()) ?: emptySet()).toMutableSet()
        val correct = (prefs.getStringSet("correct_ids", emptySet()) ?: emptySet()).toMutableSet()
        val wrong = (prefs.getStringSet("wrong_ids", emptySet()) ?: emptySet()).toMutableSet()

        answered.add(questionId)
        if (isCorrect) {
            correct.add(questionId)
            wrong.remove(questionId) // Mastered -> remove from revision queue!
        } else {
            wrong.add(questionId)
        }

        val todayCount = prefs.getInt("today_count_$today", 0) + 1
        val lastActiveDate = prefs.getString("last_active_date", "") ?: ""
        var streak = prefs.getInt("streak_days", 0)
        if (lastActiveDate != today) {
            streak = if (lastActiveDate == yesterday) streak + 1 else 1
        }

        prefs.edit()
            .putStringSet("answered_ids", answered)
            .putStringSet("correct_ids", correct)
            .putStringSet("wrong_ids", wrong)
            .putInt("today_count_$today", todayCount)
            .putString("last_active_date", today)
            .putInt("streak_days", streak)
            .apply()

        return loadProgress(context)
    }

    fun categoryProgress(category: QuizCategory, progress: QuizProgressSnapshot): Pair<Int, Int> {
        val catQs = allQuestions.filter { it.category == category }
        val mastered = catQs.count { it.id in progress.correctIds }
        return Pair(mastered, catQs.size)
    }
}
