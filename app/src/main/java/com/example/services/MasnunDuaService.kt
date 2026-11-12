package com.example.services

enum class DuaCategory(
    val id: String,
    val labelBn: String
) {
    MORNING_EVENING("morning_evening", "সকাল ও সন্ধ্যা"),
    SLEEP_WAKING("sleep_waking", "ঘুম ও জাগরণ"),
    PRAYER_MOSQUE("prayer_mosque", "সালাত ও মসজিদ"),
    FOOD_DRINK("food_drink", "খাদ্য ও পানীয়"),
    HOME_TRAVEL("home_travel", "ঘর ও সফর"),
    PURITY_NATURE("purity_nature", "পবিত্রতা ও প্রাকৃতিক দোয়া"),
    DISTRESS_PEACE("distress_peace", "বিপদ ও প্রশান্তি"),
    ISTIGHFAR_TASBIH("istighfar_tasbih", "ইস্তেগফার ও তাসবিহ"),
    DUNYA_AKHIRAH("dunya_akhirah", "ইলম, রিযিক ও কল্যাণ")
}

data class MasnunDuaItem(
    val id: String,
    val category: DuaCategory,
    val titleBn: String,
    val arabicText: String,
    val pronunciationBn: String,
    val meaningBn: String,
    val occasionBn: String,
    val referenceBn: String,
    val hadithGradingBn: String,
    val benefitBn: String,
    val recommendedDailyTarget: Int = 1
)

object MasnunDuaService {

    val categories: List<DuaCategory> = DuaCategory.values().toList()

    /**
     * Strictly primary-source-verified Masnun Duas & Adhkar.
     * Every item cites Sahih al-Bukhari, Sahih Muslim, Sunan Abi Dawud, Jami at-Tirmidhi,
     * Sunan Ibn Majah, Sunan an-Nasa'i, or Al-Quran; weak/Da'if narrations are excluded.
     */
    val verifiedDuas: List<MasnunDuaItem> = listOf(
        // 1. সকাল ও সন্ধ্যা (Morning & Evening)
        MasnunDuaItem(
            id = "asbahna_mulk",
            category = DuaCategory.MORNING_EVENING,
            titleBn = "সকালে প্রবেশের দোয়া",
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            pronunciationBn = "আসবাহনা ওয়া আসবাহাল মুলকু লিল্লাহ, ওয়াল হামদু লিল্লাহ, লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারীকা লাহ, লাহুল মুলকু ওয়া লাহুল হামদু, ওয়া হুওয়া আলা কুল্লি শাইয়িন ক্বাদীর।",
            meaningBn = "আমরা সকালে উপনীত হয়েছি এবং আল্লাহর সমগ্র সৃষ্টিজগৎও সকালে উপনীত হয়েছে। সমস্ত প্রশংসা আল্লাহর জন্য। একমাত্র আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই, তাঁর কোনো অংশীদার নেই। রাজত্ব ও প্রশংসা তাঁরই এবং তিনি সর্ববিষয়ে সর্বশক্তিমান।",
            occasionBn = "ফজরের পর দিনের শুরুতে",
            referenceBn = "সহীহ মুসলিম, হাদিস: ২৭২৩",
            hadithGradingBn = "সহীহ",
            benefitBn = "দিনের শুরুতে আল্লাহর তাওহীদ, রাজত্ব ও কৃতজ্ঞতা স্বীকারের সুন্নাহ আমল।",
            recommendedDailyTarget = 1
        ),
        MasnunDuaItem(
            id = "amsayna_mulk",
            category = DuaCategory.MORNING_EVENING,
            titleBn = "সন্ধ্যায় প্রবেশের দোয়া",
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            pronunciationBn = "আমসাইনা ওয়া আমসাল মুলকু লিল্লাহ, ওয়াল হামদু লিল্লাহ, লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারীকা লাহ, লাহুল মুলকু ওয়া লাহুল হামদু, ওয়া হুওয়া আলা কুল্লি শাইয়িন ক্বাদীর।",
            meaningBn = "আমরা সন্ধ্যায় উপনীত হয়েছি এবং আল্লাহর সমগ্র সৃষ্টিজগৎও সন্ধ্যায় উপনীত হয়েছে। সমস্ত প্রশংসা আল্লাহর জন্য। একমাত্র আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই, তাঁর কোনো অংশীদার নেই। রাজত্ব ও প্রশংসা তাঁরই এবং তিনি সর্ববিষয়ে সর্বশক্তিমান।",
            occasionBn = "আসরের পর / সন্ধ্যায়",
            referenceBn = "সহীহ মুসলিম, হাদিস: ২৭২৩",
            hadithGradingBn = "সহীহ",
            benefitBn = "দিনের শেষে আল্লাহর সার্বভৌমত্ব স্বীকার ও রাতের কল্যাণ প্রার্থনার সুন্নাহ আমল।",
            recommendedDailyTarget = 1
        ),
        MasnunDuaItem(
            id = "bismillahillazi_la_yadurru",
            category = DuaCategory.MORNING_EVENING,
            titleBn = "সকল অনিষ্ট থেকে নিরাপত্তার দোয়া",
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            pronunciationBn = "বিসমিল্লাহিল্লাযী লা ইয়াদুররু মা‘আসমিহী শাইউন ফিল আরদ্বি ওয়ালা ফিস-সামা-ই, ওয়া হুওয়াস সামী‘উল আলীম।",
            meaningBn = "আল্লাহর নামে, যাঁর নামের বরকতে আসমান ও জমিনের কোনো কিছুই কোনো ক্ষতি করতে পারে না। আর তিনি সর্বশ্রোতা, সর্বজ্ঞ।",
            occasionBn = "সকালে ও সন্ধ্যায় ৩ বার করে",
            referenceBn = "সুনান আবু দাউদ: ৫০৮৮; জামে আত-তিরমিযী: ৩৩৮৮",
            hadithGradingBn = "সহীহ",
            benefitBn = "সকালে ও সন্ধ্যায় ৩ বার পাঠ করলে কোনো অনিষ্ট বা আকস্মিক বিপদ ক্ষতি করতে পারে না।",
            recommendedDailyTarget = 3
        ),

        // 2. ঘুম ও জাগরণ (Sleep & Waking)
        MasnunDuaItem(
            id = "before_sleep",
            category = DuaCategory.SLEEP_WAKING,
            titleBn = "ঘুমানোর দোয়া",
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            pronunciationBn = "বিসমিকা আল্লাহুম্মা আমূতু ওয়া আহইয়া।",
            meaningBn = "হে আল্লাহ! আপনার নামেই আমি মৃত্যুবরণ করি (ঘুমাই) এবং আপনার নামেই জীবিত হই (জাগ্রত হই)।",
            occasionBn = "রাতে বিছানায় শোয়ার সময়",
            referenceBn = "সহীহ বুখারী, হাদিস: ৬৩২৪",
            hadithGradingBn = "সহীহ",
            benefitBn = "নবী করীম (সা.) রাতে ঘুমানোর সময় এই দোয়া পাঠ করতেন।",
            recommendedDailyTarget = 1
        ),
        MasnunDuaItem(
            id = "waking_up",
            category = DuaCategory.SLEEP_WAKING,
            titleBn = "ঘুম থেকে ওঠার দোয়া",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            pronunciationBn = "আলহামদু লিল্লাহিল্লাযী আহইয়ানা বা‘দা মা আমাতানা ওয়া ইলাইহিন-নুশূর।",
            meaningBn = "সকল প্রশংসা সেই আল্লাহর জন্য, যিনি আমাদেরকে (ঘুমরূপ) মৃত্যুর পর পুনরায় জীবিত করলেন এবং তাঁরই দিকে পুনরুত্থান।",
            occasionBn = "সকালে ঘুম থেকে জাগার সাথে সাথে",
            referenceBn = "সহীহ বুখারী, হাদিস: ৬৩২৪",
            hadithGradingBn = "সহীহ",
            benefitBn = "নতুন দিনের জীবন ফিরে পাওয়ায় আল্লাহর শুকরিয়া ও পুনরুত্থানের স্মরণ।",
            recommendedDailyTarget = 1
        ),

        // 3. সালাত ও মসজিদ (Prayer & Mosque)
        MasnunDuaItem(
            id = "astaghfirullah_salam",
            category = DuaCategory.PRAYER_MOSQUE,
            titleBn = "নামাজের সালাম ফেরানোর পরের দোয়া",
            arabicText = "أَسْتَغْفِرُ اللَّهَ، أَسْتَغْفِرُ اللَّهَ، أَسْتَغْفِرُ اللَّهَ. اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالإِكْرَامِ",
            pronunciationBn = "আস্তাগফিরুল্লাহ (৩ বার)। আল্লাহুম্মা আনতাস-সালাম, ওয়া মিনকাস-সালাম, তাবারাকতা ইয়া যাল-জালালি ওয়াল-ইকরাম।",
            meaningBn = "আমি আল্লাহর কাছে ক্ষমা প্রার্থনা করছি (৩ বার)। হে আল্লাহ! আপনিই শান্তি, আপনার থেকেই শান্তি আসে। আপনি বরকতময়, হে মহিমাময় ও মর্যাদাবান।",
            occasionBn = "প্রতি ফরজ নামাজের সালাম ফেরানোর পর",
            referenceBn = "সহীহ মুসলিম, হাদিস: ৫৯১",
            hadithGradingBn = "সহীহ",
            benefitBn = "রাসূলুল্লাহ (সা.) নামাজ শেষে সালাম ফিরিয়ে এই দোয়া পাঠ করতেন।",
            recommendedDailyTarget = 5
        ),
        MasnunDuaItem(
            id = "allahumma_ainni",
            category = DuaCategory.PRAYER_MOSQUE,
            titleBn = "যিকির, শুকরিয়া ও সুন্দর ইবাদতের তাওফীক",
            arabicText = "اللَّهُمَّ أَعِنِّي عَلَىٰ ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
            pronunciationBn = "আল্লাহুম্মা আ‘ইন্নী আলা যিকরিকা ওয়া শুকরিকা ওয়া হুসনি ইবাদাতিকা।",
            meaningBn = "হে আল্লাহ! আমাকে সাহায্য করুন যেন আমি আপনার যিকির করতে পারি, আপনার কৃতজ্ঞতা প্রকাশ করতে পারি এবং সুন্দরভাবে আপনার ইবাদত করতে পারি।",
            occasionBn = "প্রতি নামাজের পর",
            referenceBn = "সুনান আবু দাউদ, হাদিস: ১৫২২",
            hadithGradingBn = "সহীহ",
            benefitBn = "রাসূলুল্লাহ (সা.) মু‘আয ইবনে জাবাল (রা.)-কে প্রতি নামাজের পর এটি পড়তে অসিয়ত করেছেন।",
            recommendedDailyTarget = 5
        ),
        MasnunDuaItem(
            id = "entering_mosque",
            category = DuaCategory.PRAYER_MOSQUE,
            titleBn = "মসজিদে প্রবেশের দোয়া",
            arabicText = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            pronunciationBn = "আল্লাহুম্মাফ-তাহ লী আবওয়াবা রাহমাতিকা।",
            meaningBn = "হে আল্লাহ! আমার জন্য আপনার রহমতের দরজাসমূহ খুলে দিন।",
            occasionBn = "মসজিদে ডান পা দিয়ে প্রবেশের সময়",
            referenceBn = "সহীহ মুসলিম, হাদিস: ৭১৩",
            hadithGradingBn = "সহীহ",
            benefitBn = "মসজিদে প্রবেশকালে রহমত কামনার সুন্নাহ দোয়া।",
            recommendedDailyTarget = 1
        ),
        MasnunDuaItem(
            id = "leaving_mosque",
            category = DuaCategory.PRAYER_MOSQUE,
            titleBn = "মসজিদ থেকে বের হওয়ার দোয়া",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            pronunciationBn = "আল্লাহুম্মা ইন্নী আসআলুকা মিন ফাদ্বলিকা।",
            meaningBn = "হে আল্লাহ! আমি আপনার অনুগ্রহ (হালাল রিযিক ও কল্যাণ) প্রার্থনা করছি।",
            occasionBn = "মসজিদ থেকে বাম পায়ে বের হওয়ার সময়",
            referenceBn = "সহীহ মুসলিম, হাদিস: ৭১৩",
            hadithGradingBn = "সহীহ",
            benefitBn = "ইবাদত শেষে কর্মজীবন ও হালাল রিযিকের জন্য আল্লাহর অনুগ্রহ কামনা।",
            recommendedDailyTarget = 1
        ),

        // 4. খাদ্য ও পানীয় (Food & Drink)
        MasnunDuaItem(
            id = "before_eating",
            category = DuaCategory.FOOD_DRINK,
            titleBn = "খাওয়ার শুরুর দোয়া",
            arabicText = "بِسْمِ اللَّهِ",
            pronunciationBn = "বিসমিল্লাহ।",
            meaningBn = "আল্লাহর নামে (খাওয়া শুরু করছি)।",
            occasionBn = "যেকোনো খাবার বা পানীয় গ্রহণের শুরুতে",
            referenceBn = "সুনান আবু দাউদ: ৩৭৬৭; জামে আত-তিরমিযী: ১৮৫৮",
            hadithGradingBn = "সহীহ",
            benefitBn = "আল্লাহর নামে শুরু করলে খাবারে বরকত হয় এবং শয়তান অংশীদার হতে পারে না।",
            recommendedDailyTarget = 3
        ),
        MasnunDuaItem(
            id = "forgot_bismillah_eating",
            category = DuaCategory.FOOD_DRINK,
            titleBn = "খাওয়ার শুরুতে বিসমিল্লাহ ভুলে গেলে",
            arabicText = "بِسْمِ اللَّهِ فِي أَوَّلِهِ وَآخِرِهِ",
            pronunciationBn = "বিসমিল্লাহি ফী আউওয়ালিহী ওয়া আখিরিহী।",
            meaningBn = "এর শুরুতে এবং শেষে আল্লাহর নামে।",
            occasionBn = "খাওয়ার মাঝে মনে পড়লে",
            referenceBn = "জামে আত-তিরমিযী, হাদিস: ১৮৫৮",
            hadithGradingBn = "সহীহ",
            benefitBn = "শুরুতে বিসমিল্লাহ ভুলে গেলে এটি পড়লে খাবারের বরকত ফিরে আসে।",
            recommendedDailyTarget = 1
        ),
        MasnunDuaItem(
            id = "after_eating_bukhari",
            category = DuaCategory.FOOD_DRINK,
            titleBn = "খাওয়া শেষে আল্লাহর প্রশংসার দোয়া",
            arabicText = "الْحَمْدُ لِلَّهِ كَثِيرًا طَيِّبًا مُبَارَكًا فِيهِ، غَيْرَ مَكْفِيٍّ، وَلَا مُوَدَّعٍ وَلَا مُسْتَغْنًى عَنْهُ، رَبَّنَا",
            pronunciationBn = "আলহামদু লিল্লাহি কাসীরান ত্বাইয়্যিবান মুবারাকান ফীহ, গাইরা মাকফিয়্যিন, ওয়ালা মুওয়াদ্দা‘ইন, ওয়ালা মুসতাগনান আনহু রাব্বানা।",
            meaningBn = "অজস্র, পবিত্র ও বরকতময় সমস্ত প্রশংসা আল্লাহর জন্য; এমন নয় যে এই নেয়ামত থেকে আমাদের মুখাপেক্ষিতা শেষ হয়ে গেছে বা বিদায় নেওয়া হয়েছে বা আমরা অমুখাপেক্ষী হতে পারি, হে আমাদের রব।",
            occasionBn = "খাবার শেষ করে দস্তরখান ওঠানোর সময়",
            referenceBn = "সহীহ বুখারী, হাদিস: ৫৪৫৮",
            hadithGradingBn = "সহীহ",
            benefitBn = "নবী করীম (সা.) আহার শেষে এভাবে মহান আল্লাহর শুকরিয়া আদায় করতেন।",
            recommendedDailyTarget = 3
        ),
        MasnunDuaItem(
            id = "after_eating_majah",
            category = DuaCategory.FOOD_DRINK,
            titleBn = "খাওয়া শেষে গুনাহ মাফের দোয়া",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            pronunciationBn = "আলহামদু লিল্লাহিল্লাযী আত্ব‘আমানী হাযা ওয়া রাযাক্বানীহি মিন গাইরি হাওলিম-মিন্নী ওয়ালা কুওয়াতিন।",
            meaningBn = "সমস্ত প্রশংসা সেই আল্লাহর জন্য, যিনি আমার কোনো সাধ্য ও শক্তি ছাড়াই আমাকে এটি খাওয়ালেন এবং আমাকে তা রিযিক হিসেবে দান করলেন।",
            occasionBn = "খাবার শেষ করার পর",
            referenceBn = "সুনান ইবনে মাজাহ: ৩২৮৫; জামে আত-তিরমিযী: ৩৪৫৮",
            hadithGradingBn = "হাসান",
            benefitBn = "খাবার পর এই দোয়া পাঠ করলে পূর্ববর্তী সগীরা গুনাহসমূহ ক্ষমা করে দেওয়া হয় (তিরমিযী)।",
            recommendedDailyTarget = 3
        ),

        // 5. ঘর ও সফর (Home & Travel)
        MasnunDuaItem(
            id = "leaving_home",
            category = DuaCategory.HOME_TRAVEL,
            titleBn = "ঘর থেকে বের হওয়ার দোয়া",
            arabicText = "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ، لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            pronunciationBn = "বিসমিল্লাহি তাওয়াক্কালতু আলাল্লাহ, লা হাওলা ওয়ালা কুওয়াতা ইল্লা বিল্লাহ।",
            meaningBn = "আল্লাহর নামে বের হচ্ছি, আল্লাহর ওপরই ভরসা করলাম। আল্লাহর সাহায্য ছাড়া (অনিষ্ট থেকে ফেরার ও সৎকাজের) কোনো সামর্থ্য ও শক্তি নেই।",
            occasionBn = "বাড়ি থেকে বাইরে যাওয়ার সময়",
            referenceBn = "সুনান আবু দাউদ: ৫০৯৫; জামে আত-তিরমিযী: ৩৪২৬",
            hadithGradingBn = "সহীহ",
            benefitBn = "ঘর থেকে বের হওয়ার সময় এটি পড়লে তাকে বলা হয়: তুমি হিদায়াত পেলে, তোমার জন্য যথেষ্ট হলো এবং তোমাকে রক্ষা করা হলো; ফলে শয়তান দূরে সরে যায়।",
            recommendedDailyTarget = 1
        ),
        MasnunDuaItem(
            id = "travel_dua",
            category = DuaCategory.HOME_TRAVEL,
            titleBn = "সফর বা যানবাহনে ওঠার দোয়া",
            arabicText = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ. اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا الْبِرَّ وَالتَّقْوَى وَمِنَ الْعَمَلِ مَا تَرْضَى، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ، اللَّهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ وَالْخَلِيفَةُ فِي الأَهْلِ، اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ وَعْثَاءِ السَّفَرِ وَكَآبَةِ الْمَنْظَرِ وَسُوءِ الْمُنْقَلَبِ فِي الْمَالِ وَالأَهْلِ",
            pronunciationBn = "সুবহানাল্লাযী সাখখারা লানা হাযা ওয়ামা কুন্না লাহু মুকরিনীন, ওয়া ইন্না ইলা রাব্বিনা লামুনক্বালিবূন। আল্লাহুম্মা ইন্না নাসআলুকা ফী সাফারিনা হাযাল বিররা ওয়াত-তাক্বওয়া, ওয়া মিনাল আমালি মা তারদ্বা। আল্লাহুম্মা হাউয়িন আলাইনা সাফারানা হাযা ওয়াত্ববি আন্না বু‘দাহু। আল্লাহুম্মা আনতাস-সাহিবু ফিস-সাফারি ওয়াল খালীফাতু ফিল আহল। আল্লাহুম্মা ইন্নী আ‘ঊযু বিকা মিন ওয়া‘সা-ইস সাফারি ওয়া কাআবাতিল মানযারি ওয়া সূ-ইল মুনক্বালাবি ফিল মালি ওয়াল আহল।",
            meaningBn = "মহাপবিত্র তিনি, যিনি আমাদের জন্য এ বাহনকে বশীভূত করেছেন, অথচ আমরা একে বশ করতে সক্ষম ছিলাম না। আর আমরা নিশ্চিতভাবে আমাদের রবের দিকেই প্রত্যাবর্তনকারী। হে আল্লাহ! আমরা আমাদের এ সফরে আপনার কাছে নেকি, তাকওয়া এবং আপনার সন্তুষ্টিমূলক আমল প্রার্থনা করছি। হে আল্লাহ! আমাদের জন্য এ সফর সহজ করে দিন এবং এর দূরত্ব কমিয়ে দিন। হে আল্লাহ! আপনিই সফরের সাথী এবং পরিবার-পরিজনের অভিভাবক। হে আল্লাহ! আমি সফরের কষ্ট, বিষাদময় দৃশ্য এবং সম্পদ ও পরিবারে ফিরে এসে মন্দ পরিবর্তন দেখা থেকে আপনার আশ্রয় প্রার্থনা করছি।",
            occasionBn = "ভ্রমণের শুরুতে যানবাহনে স্থির হয়ে বসে (শুরুতে ৩ বার আল্লাহু আকবার সহ)",
            referenceBn = "সহীহ মুসলিম, হাদিস: ১৩৪২",
            hadithGradingBn = "সহীহ",
            benefitBn = "যেকোনো নিরাপদ ও বরকতময় সফরের জন্য মাসনূন দোয়া।",
            recommendedDailyTarget = 1
        ),

        // 6. পবিত্রতা ও প্রাকৃতিক দোয়া (Purity & Nature)
        MasnunDuaItem(
            id = "entering_washroom",
            category = DuaCategory.PURITY_NATURE,
            titleBn = "টয়লেটে প্রবেশের দোয়া",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
            pronunciationBn = "আল্লাহুম্মা ইন্নী আ‘ঊযু বিকা মিনাল খুবুসি ওয়াল খাবা-ইস।",
            meaningBn = "হে আল্লাহ! আমি আপনার কাছে দুষ্ট পুরুষ ও দুষ্ট নারী জিনদের অনিষ্ট থেকে আশ্রয় প্রার্থনা করছি।",
            occasionBn = "বাথরুম/টয়লেটে প্রবেশের আগে",
            referenceBn = "সহীহ বুখারী: ১৪২; সহীহ মুসলিম: ৩৭৫",
            hadithGradingBn = "সহীহ",
            benefitBn = "অপবিত্র স্থানে প্রবেশের পূর্বে জিন-শয়তানের অনিষ্ট থেকে সুরক্ষার সুন্নাহ।",
            recommendedDailyTarget = 1
        ),
        MasnunDuaItem(
            id = "leaving_washroom",
            category = DuaCategory.PURITY_NATURE,
            titleBn = "টয়লেট থেকে বের হওয়ার দোয়া",
            arabicText = "غُفْرَانَكَ",
            pronunciationBn = "গুফরানাকা।",
            meaningBn = "হে আল্লাহ! আমি আপনার ক্ষমা প্রার্থনা করছি।",
            occasionBn = "টয়লেট থেকে ডান পা দিয়ে বের হওয়ার পর",
            referenceBn = "সুনান আবু দাউদ: ৩০; জামে আত-তিরমিযী: ৭; সুনান ইবনে মাজাহ: ৩০০",
            hadithGradingBn = "সহীহ",
            benefitBn = "প্রাকৃতিক প্রয়োজন পূরণের পর সুস্থতার শুকরিয়া ও সাময়িক যিকির-বিরতির জন্য ক্ষমা প্রার্থনা।",
            recommendedDailyTarget = 1
        ),
        MasnunDuaItem(
            id = "beneficial_rain",
            category = DuaCategory.PURITY_NATURE,
            titleBn = "বৃষ্টি দেখলে পাঠের দোয়া",
            arabicText = "اللَّهُمَّ صَيِّبًا نَافِعًا",
            pronunciationBn = "আল্লাহুম্মা সায়্যিবান নাফি‘আন।",
            meaningBn = "হে আল্লাহ! উপকারী ও কল্যাণকর বৃষ্টি বর্ষণ করুন।",
            occasionBn = "বৃষ্টি নামতে দেখলে",
            referenceBn = "সহীহ বুখারী: ১০৩২; সুনান আন-নাসাঈ: ১৫২৩",
            hadithGradingBn = "সহীহ",
            benefitBn = "বৃষ্টি যেন ক্ষতির বদলে রহমত ও উপকারী হয় সেজন্য নবীজী (সা.)-এর সুন্নাহ দোয়া।",
            recommendedDailyTarget = 1
        ),

        // 7. বিপদ ও প্রশান্তি (Distress & Inner Peace)
        MasnunDuaItem(
            id = "distress_karb",
            category = DuaCategory.DISTRESS_PEACE,
            titleBn = "কঠিন বিপদ ও সংকটের দোয়া",
            arabicText = "لَا إِلَهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الْأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ",
            pronunciationBn = "লা ইলাহা ইল্লাল্লাহুল আযীমুল হালীম, লা ইলাহা ইল্লাল্লাহু রাব্বুল আরশিল আযীম, লা ইলাহা ইল্লাল্লাহু রাব্বুস সামাওয়াতি ওয়া রাব্বুল আরদ্বি ওয়া রাব্বুল আরশিল কারীম।",
            meaningBn = "মহান ও পরম সহিষ্ণু আল্লাহ ছাড়া কোনো সত্য ইলাহ নেই। মহান আরশের রব আল্লাহ ছাড়া কোনো সত্য ইলাহ নেই। আসমানসমূহের রব, জমিনের রব এবং সম্মানিত আরশের রব আল্লাহ ছাড়া কোনো সত্য ইলাহ নেই।",
            occasionBn = "কঠিন সংকট বা দুশ্চিন্তার মুহূর্তে",
            referenceBn = "সহীহ বুখারী: ৬৩৪৬; সহীহ মুসলিম: ২৭৩০",
            hadithGradingBn = "সহীহ",
            benefitBn = "নবী করীম (সা.) চরম বিপদ ও মানসিক চাপের সময় এই তাওহীদমূলক দোয়া পাঠ করতেন।",
            recommendedDailyTarget = 3
        ),
        MasnunDuaItem(
            id = "worry_grief",
            category = DuaCategory.DISTRESS_PEACE,
            titleBn = "দুশ্চিন্তা, অলসতা ও ঋণ থেকে আশ্রয়ের দোয়া",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْجُبْنِ وَالْبُخْلِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ",
            pronunciationBn = "আল্লাহুম্মা ইন্নী আ‘ঊযু বিকা মিনাল হাম্মি ওয়াল হাযান, ওয়াল আজযি ওয়াল কাসাল, ওয়াল জুবনি ওয়াল বুখল, ওয়া দ্বালা‘ইদ-দাইনি ওয়া গালাবাতির-রিজাল।",
            meaningBn = "হে আল্লাহ! আমি আপনার কাছে আশ্রয় চাই দুশ্চিন্তা ও দুঃখ থেকে, অক্ষমতা ও অলসতা থেকে, কাপুরুষতা ও কৃপণতা থেকে এবং ঋণের বোঝা ও মানুষের আধিপত্য/নির্যাতন থেকে।",
            occasionBn = "সকাল-সন্ধ্যায় বা মানসিক ভারাক্রান্ত অবস্থায়",
            referenceBn = "সহীহ বুখারী, হাদিস: ৬৩৬৯",
            hadithGradingBn = "সহীহ",
            benefitBn = "নবী করীম (সা.) প্রায়ই আনাস (রা.)-এর উপস্থিতিতে এই দোয়া পড়তেন—মনকে শক্তিশালী ও চিন্তামুক্ত রাখতে অনন্য।",
            recommendedDailyTarget = 1
        ),
        MasnunDuaItem(
            id = "ya_hayyu_ya_qayyum",
            category = DuaCategory.DISTRESS_PEACE,
            titleBn = "উদ্বেগ ও সংকটে রহমতের আশ্রয়",
            arabicText = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ",
            pronunciationBn = "ইয়া হাইয়্যু ইয়া ক্বাইয়্যূমু বিরাহমাতিকা আস্তাগীস।",
            meaningBn = "হে চিরঞ্জীব, হে সর্বসত্তার ধারক! আপনার রহমতের অসিলায় আমি আপনার সাহায্য প্রার্থনা করছি।",
            occasionBn = "যেকোনো পেরেশানি বা কঠিন কাজে",
            referenceBn = "জামে আত-তিরমিযী, হাদিস: ৩৫২৪",
            hadithGradingBn = "হাসান",
            benefitBn = "নবী করীম (সা.)-এর ওপর কোনো কঠিন বিষয় বা উদ্বেগ এলে তিনি এই দোয়া পাঠ করতেন।",
            recommendedDailyTarget = 7
        ),
        MasnunDuaItem(
            id = "hasbunallah",
            category = DuaCategory.DISTRESS_PEACE,
            titleBn = "আল্লাহর ওপর পূর্ণ ভরসার দোয়া",
            arabicText = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            pronunciationBn = "হাসবুনাল্লাহু ওয়া নি‘মাল ওয়াকীল।",
            meaningBn = "আমাদের জন্য আল্লাহই যথেষ্ট এবং তিনি কতই না উত্তম কর্মবিধায়ক!",
            occasionBn = "ভয়, প্রতিকূলতা ও আল্লাহর ওপর তাওয়াক্কুল দৃঢ় করতে",
            referenceBn = "সহীহ বুখারী, হাদিস: ৪৫৬৩",
            hadithGradingBn = "সহীহ",
            benefitBn = "ইবরাহীম (আ.) এবং নবী মুহাম্মাদ (সা.) ও সাহাবীগণ (রা.) কঠিন সংকটে এই বাক্য পাঠ করেছিলেন।",
            recommendedDailyTarget = 7
        ),

        // 8. ইস্তেগফার ও তাসবিহ (Istighfar & Tasbih)
        MasnunDuaItem(
            id = "sayyidul_istighfar",
            category = DuaCategory.ISTIGHFAR_TASBIH,
            titleBn = "সাইয়্যিদুল ইস্তিগফার (ক্ষমা প্রার্থনার শ্রেষ্ঠ দোয়া)",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            pronunciationBn = "আল্লাহুম্মা আনতা রাব্বী, লা ইলাহা ইল্লা আনতা, খালাক্বতানী ওয়া আনা আবদুকা, ওয়া আনা আলা আহদিকা ওয়া ওয়া‘দিকা মাসতাত্বা‘তু, আ‘ঊযু বিকা মিন শাররি মা সানা‘তু, আবূউ লাকা বিনি‘মাতিকা আলাইয়্যা, ওয়া আবূউ বিযানবী, ফাগফির লী, ফাইন্নাহূ লা ইয়াগফিরুয যুনূবা ইল্লা আনতা।",
            meaningBn = "হে আল্লাহ! আপনিই আমার পালনকর্তা। আপনি ছাড়া কোনো সত্য উপাস্য নেই। আপনি আমাকে সৃষ্টি করেছেন এবং আমি আপনার বান্দা। আমি সাধ্যমতো আপনার অঙ্গীকার ও প্রতিশ্রুতির ওপর অটল আছি। আমি আমার কৃতকর্মের অনিষ্ট থেকে আপনার কাছে আশ্রয় চাই। আমার ওপর আপনার প্রদত্ত নেয়ামত স্বীকার করছি এবং আমার পাপও স্বীকার করছি। অতএব আমাকে ক্ষমা করুন; কেননা আপনি ছাড়া গুনাহ ক্ষমা করার আর কেউ নেই।",
            occasionBn = "সকালে ও সন্ধ্যায় দৃঢ় বিশ্বাসের সাথে",
            referenceBn = "সহীহ বুখারী, হাদিস: ৬৩০৬",
            hadithGradingBn = "সহীহ",
            benefitBn = "পূর্ণ বিশ্বাসের সাথে সকালে পড়লে এবং সন্ধ্যার আগে মারা গেলে অথবা সন্ধ্যায় পড়ে ভোরের আগে মারা গেলে জান্নাতের সুসংবাদ রয়েছে।",
            recommendedDailyTarget = 2
        ),
        MasnunDuaItem(
            id = "la_hawla",
            category = DuaCategory.ISTIGHFAR_TASBIH,
            titleBn = "জান্নাতের গুপ্তধন (হাওকালা)",
            arabicText = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            pronunciationBn = "লা হাওলা ওয়ালা কুওয়াতা ইল্লা বিল্লাহ।",
            meaningBn = "আল্লাহর সাহায্য ছাড়া অসৎ কাজ থেকে ফেরার বা সৎ কাজ করার কোনো শক্তি নেই।",
            occasionBn = "যেকোনো সময় চলতে ফিরতে",
            referenceBn = "সহীহ বুখারী, হাদিস: ৪২০৫",
            hadithGradingBn = "সহীহ",
            benefitBn = "রাসূলুল্লাহ (সা.) একে জান্নাতের ভান্ডারসমূহের একটি ভান্ডার বলে উল্লেখ করেছেন।",
            recommendedDailyTarget = 33
        ),
        MasnunDuaItem(
            id = "la_ilaha_illallah_wahdahu",
            category = DuaCategory.ISTIGHFAR_TASBIH,
            titleBn = "শত মর্যাদার তাওহীদ যিকির",
            arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            pronunciationBn = "লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারীকা লাহু, লাহুল মুলকু ওয়া লাহুল হামদু ওয়া হুওয়া আলা কুল্লি শাইয়িন ক্বাদীর।",
            meaningBn = "একমাত্র আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই, তিনি এক ও শরিকহীন। রাজত্ব ও প্রশংসা তাঁরই এবং তিনি সবকিছুর ওপর সর্বশক্তিমান।",
            occasionBn = "সকাল-সন্ধ্যায় বা দৈনিক ১০০ বার",
            referenceBn = "সহীহ বুখারী, হাদিস: ৩২৯৩",
            hadithGradingBn = "সহীহ",
            benefitBn = "দৈনিক ১০০ বার পাঠ করলে ১০টি দাস আজাদ করার সওয়াব, ১০০ নেকি লেখা, ১০০ গুনাহ মোচন ও শয়তান থেকে সারাদিনের সুরক্ষা পাওয়া যায়।",
            recommendedDailyTarget = 100
        ),
        MasnunDuaItem(
            id = "salawat_ibrahimi_short",
            category = DuaCategory.ISTIGHFAR_TASBIH,
            titleBn = "নবীজী (সা.)-এর ওপর দরুদ শরিফ",
            arabicText = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ",
            pronunciationBn = "আল্লাহুম্মা সাল্লি আলা মুহাম্মাদিন ওয়া আলা আলি মুহাম্মাদ।",
            meaningBn = "হে আল্লাহ! আপনি মুহাম্মাদ (সা.) ও তাঁর পরিবারবর্গের ওপর রহমত বর্ষণ করুন।",
            occasionBn = "সকাল-সন্ধ্যা, জুমার দিন ও দোয়ার শুরু-শেষে",
            referenceBn = "সহীহ বুখারী, হাদিস: ৩৩৭০ (দরূদে ইবরাহিমীর মূল অংশ)",
            hadithGradingBn = "সহীহ",
            benefitBn = "একবার দরুদ পাঠ করলে আল্লাহ তার ওপর দশটি রহমত নাযিল করেন (সহীহ মুসলিম: ৪০৮)।",
            recommendedDailyTarget = 33
        ),

        // 9. ইলম, রিযিক ও কল্যাণ (Knowledge, Provision & Good)
        MasnunDuaItem(
            id = "ilm_rizq_amal",
            category = DuaCategory.DUNYA_AKHIRAH,
            titleBn = "উপকারী ইলম, পবিত্র রিযিক ও কবুল আমলের দোয়া",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            pronunciationBn = "আল্লাহুম্মা ইন্নী আসআলুকা ইলমান নাফি‘আন, ওয়া রিযক্বান ত্বাইয়্যিবান, ওয়া আমালান মুতাক্বাব্বালা।",
            meaningBn = "হে আল্লাহ! আমি আপনার কাছে উপকারী জ্ঞান, পবিত্র-হালাল রিযিক এবং আপনার নিকট কবুলযোগ্য আমল প্রার্থনা করছি।",
            occasionBn = "ফজরের সালাম ফেরানোর পর",
            referenceBn = "সুনান ইবনে মাজাহ, হাদিস: ৯২৫",
            hadithGradingBn = "সহীহ (দারুসসালাম)",
            benefitBn = "উম্মে সালামাহ (রা.) বর্ণনা করেন, নবী করীম (সা.) ফজরের নামাজ শেষ করে এই দোয়া পড়তেন।",
            recommendedDailyTarget = 1
        ),
        MasnunDuaItem(
            id = "rabbana_fid_dunya",
            category = DuaCategory.DUNYA_AKHIRAH,
            titleBn = "দুনিয়া ও আখিরাতের কল্যাণের দোয়া",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            pronunciationBn = "রাব্বানা আতিনা ফিদ-দুনিয়া হাসানাতান ওয়া ফিল আখিরাতি হাসানাতান ওয়া ক্বিনা আযাবান-নার।",
            meaningBn = "হে আমাদের রব! আমাদেরকে দুনিয়াতেও কল্যাণ দান করুন এবং আখিরাতেও কল্যাণ দান করুন, আর আমাদেরকে জাহান্নামের আযাব থেকে রক্ষা করুন।",
            occasionBn = "নামাজে ও যেকোনো মুনাজাতে",
            referenceBn = "সূরা আল-বাকারা (২:২০১); সহীহ বুখারী: ৪৫২২, ৬৩৮৯",
            hadithGradingBn = "কুরআনের দোয়া / সহীহ",
            benefitBn = "আনাস (রা.) বলেন, নবী করীম (সা.) সবচেয়ে বেশি এই দোয়াটি পাঠ করতেন (বুখারী ৬৩৮৯)।",
            recommendedDailyTarget = 3
        )
    )

    fun findById(id: String): MasnunDuaItem? = verifiedDuas.firstOrNull { it.id == id }

    fun filterDuas(
        query: String = "",
        selectedCategory: DuaCategory? = null,
        favoritesOnly: Boolean = false,
        favoriteIds: Set<String> = emptySet()
    ): List<MasnunDuaItem> {
        val cleanQuery = query.trim().lowercase()
        return verifiedDuas.filter { item ->
            val matchesFavorite = !favoritesOnly || item.id in favoriteIds
            val matchesCategory = selectedCategory == null || item.category == selectedCategory
            val matchesQuery = cleanQuery.isEmpty() ||
                item.titleBn.lowercase().contains(cleanQuery) ||
                item.pronunciationBn.lowercase().contains(cleanQuery) ||
                item.meaningBn.lowercase().contains(cleanQuery) ||
                item.occasionBn.lowercase().contains(cleanQuery) ||
                item.referenceBn.lowercase().contains(cleanQuery) ||
                item.category.labelBn.lowercase().contains(cleanQuery) ||
                item.arabicText.contains(cleanQuery)
            matchesFavorite && matchesCategory && matchesQuery
        }
    }
}

