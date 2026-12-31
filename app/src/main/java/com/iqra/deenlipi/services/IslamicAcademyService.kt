package com.iqra.deenlipi.services

import com.iqra.deenlipi.data.AcademyProgressEntity

enum class LessonNodeType {
    START,
    LESSON,
    CHECKPOINT,
    MILESTONE
}

enum class QuestionType {
    SINGLE_CHOICE,
    TRUE_FALSE,
    ORDER_MATCHING
}

data class QuizOption(
    val id: String,
    val textBn: String,
    val isCorrect: Boolean
)

data class QuizQuestion(
    val id: String,
    val promptBn: String,
    val options: List<QuizOption>,
    val explanationBn: String,
    val citationBn: String
)

data class LessonSlide(
    val titleBn: String,
    val arabicText: String? = null,
    val contentBn: String,
    val keyTakeawayBn: String,
    val citationBn: String
)

data class AcademyLesson(
    val id: String,
    val unitId: String,
    val titleBn: String,
    val orderIndex: Int,
    val nodeType: LessonNodeType,
    val xpReward: Int,
    val slides: List<LessonSlide>,
    val quizQuestions: List<QuizQuestion>
)

data class AcademyUnit(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val orderIndex: Int,
    val lessons: List<AcademyLesson>
)

data class AcademyUserStats(
    val totalXp: Int,
    val completedLessonsCount: Int,
    val currentStreakDays: Int,
    val revisionDueCount: Int
)

object IslamicAcademyService {

    const val XP_PER_PERFECT_LESSON = 25
    const val XP_PER_STANDARD_LESSON = 15

    // --- Verified Authentic Islamic Curriculum Dataset (12 Units) ---
    val units: List<AcademyUnit> = listOf(
        // =========================================================================
        // Unit 1: তাওহীদ, ঈমান ও মূল আকীদা
        // =========================================================================
        AcademyUnit(
            id = "unit_1_aqeedah",
            titleBn = "ইউনিট ১: তাওহীদ, ঈমান ও মূল আকীদা",
            subtitleBn = "তাওহীদ, শিরক বর্জন ও সুন্দরতম আসমাউল হুসনা",
            orderIndex = 1,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_1_1_tawheed",
                    unitId = "unit_1_aqeedah",
                    titleBn = "তাওহীদের পরিচয় ও শাখা",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "তাওহীদ কী?",
                            arabicText = "قُلْ هُوَ اللَّهُ أَحَدٌ",
                            contentBn = "তাওহীদ অর্থ আল্লাহকে তাঁর সত্ত্বা, গুণাবলী, সৃষ্টি ও উপাসনায় একক ও অদ্বিতীয় বলে বিশ্বাস ও স্বীকার করা। ইসলামের মূল ভিত্তি হলো লা ইলাহা ইল্লাল্লাহ।",
                            keyTakeawayBn = "আল্লাহর কোনো অংশীদার নেই, তিনি একক ও অমুখাপেক্ষী।",
                            citationBn = "সূরা আল-ইখলাস: ১-৪; সহীহ বুখারী: ৭৩৭২"
                        ),
                        LessonSlide(
                            titleBn = "তাওহীদের ৩টি শাখা",
                            arabicText = "رَّبُّ السَّمَاوَاتِ وَالْأَرْضِ وَمَا بَيْنَهُمَا",
                            contentBn = "১. তাওহীদুর রুবূবিয়্যাহ: সৃষ্টি, পালন ও পরিচালনায় আল্লাহকে একক মানা।\n২. তাওহীদুর উলূহিয়্যাহ: সকল ইবাদত (নামাজ, দোয়া, কোরবানি) একমাত্র আল্লাহর জন্য নিবেদন করা।\n৩. তাওহীদুল আসমা ওয়াস-সিফাত: কুরআনে ও সহীহ হাদিসে বর্ণিত আল্লাহর নাম ও গুণাবলীতে পূর্ণ বিশ্বাস রাখা।",
                            keyTakeawayBn = "বিশ্বাস এবং আমল—উভয় ক্ষেত্রেই আল্লাহর একত্ববাদ প্রতিষ্ঠা আবশ্যক।",
                            citationBn = "সূরা মারইয়াম: ৬৫; তাফসীরে ইবনে কাসীর"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_1_1_1",
                            promptBn = "সকল প্রকার ইবাদত শুধুমাত্র আল্লাহর জন্য নিবেদন করার নাম কী?",
                            options = listOf(
                                QuizOption("opt_1", "তাওহীদুর রুবূবিয়্যাহ", false),
                                QuizOption("opt_2", "তাওহীদুর উলূহিয়্যাহ", true),
                                QuizOption("opt_3", "তাওহীদুল আসমা ওয়াস-সিফাত", false),
                                QuizOption("opt_4", "তাসাউফ", false)
                            ),
                            explanationBn = "তাওহীদুর উলূহিয়্যাহ বা তাওহীদুল ইবাদাহ হলো নামাজ, দোয়া, সিজদা ও সকল ইবাদত একমাত্র আল্লাহর জন্য করা।",
                            citationBn = "সূরা আল-ফাতিহা: ৪; সহীহ বুখারী: ৭৩৭২"
                        ),
                        QuizQuestion(
                            id = "q_1_1_2",
                            promptBn = "আল্লাহ ছাড়া অন্য কাউকে মহাবিশ্বের নিয়ন্ত্রক বিশ্বাস করা কোন তাওহীদের লঙ্ঘন?",
                            options = listOf(
                                QuizOption("opt_1", "তাওহীদুর রুবূবিয়্যাহ", true),
                                QuizOption("opt_2", "তাওহীদুর উলূহিয়্যাহ", false),
                                QuizOption("opt_3", "কোনোটিই নয়", false)
                            ),
                            explanationBn = "সৃষ্টি করা ও পরিচালনার একক ক্ষমতার মালিক আল্লাহ—এটি রুবূবিয়্যাহর অংশ।",
                            citationBn = "সূরা আল-আ'রাফ: ৫৪"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_1_2_shirk",
                    unitId = "unit_1_aqeedah",
                    titleBn = "শিরকের পরিচয় ও ভয়াবহতা",
                    orderIndex = 2,
                    nodeType = LessonNodeType.LESSON,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "শিরক কী?",
                            arabicText = "إِنَّ الشِّرْكَ لَظُلْمٌ عَظِيمٌ",
                            contentBn = "আল্লাহর কোনো হক, গুণ বা ইবাদতের অংশ অন্য কাউকে অংশীদার করাকে শিরক বলে। এটি ইসলামের সবচেয়ে বড় অপরাধ।",
                            keyTakeawayBn = "তওবা ছাড়া শিরকের গুনাহ আল্লাহ ক্ষমা করেন না।",
                            citationBn = "সূরা লুকমান: ১৩; সূরা আন-নিসা: ৪৮"
                        ),
                        LessonSlide(
                            titleBn = "শিরকের প্রকারভেদ",
                            arabicText = "قُلْ إِنَّمَا أَنَا بَشَرٌ مِّثْلُكُمْ يُوحَىٰ إِلَيَّ",
                            contentBn = "১. শিরকে আকবর (বড় শিরক): মূর্তিপূজা, মৃত বা পীরের কাছে সন্তান/রিযিক চাওয়া, যা ইসলাম থেকে বের করে দেয়।\n২. শিরকে আসগর (ছোট শিরক): লোকদেখানো আমল (রিয়া) বা আল্লাহ ছাড়া অন্যের নামে কসম খাওয়া।",
                            keyTakeawayBn = "আমল বিশুদ্ধ রাখতে লোকদেখানো মনোভাব পরিহার করা ওয়াজিব।",
                            citationBn = "মুসনাদে আহমদ: ২৭৭৪২; সহীহ বুখারী: ৪৯২০"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_1_2_1",
                            promptBn = "লোকদেখানো ইবাদত (রিয়া) কোন ধরনের শিরকের অন্তর্ভুক্ত?",
                            options = listOf(
                                QuizOption("opt_1", "শিরকে আকবর (বড় শিরক)", false),
                                QuizOption("opt_2", "শিরকে আসগর (ছোট শিরক)", true),
                                QuizOption("opt_3", "তাওহীদ", false)
                            ),
                            explanationBn = "রাসূলুল্লাহ (সা.) লোকদেখানো আমল বা রিয়াকে শিরকে আসগর বা গোপন শিরক হিসেবে অভিহিত করেছেন।",
                            citationBn = "মুসনাদে আহমদ: ২৭৭৪২"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_1_3_asmaul_husna",
                    unitId = "unit_1_aqeedah",
                    titleBn = "সুন্দরতম আসমাউল হুসনা",
                    orderIndex = 3,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "আল্লাহর নামসমূহ জানা",
                            arabicText = "وَلِلَّهِ الْأَسْمَاءُ الْحُسْنَىٰ فَادْعُوهُ بِهَا",
                            contentBn = "আল্লাহ তাআলার ৯৯টি সুন্দর নাম রয়েছে। যে ব্যক্তি এগুলোর অর্থ বুঝে বিশ্বাস স্থাপন করবে এবং জীবনে প্রতিফলন ঘটাবে, সে জান্নাতে প্রবেশ করবে।",
                            keyTakeawayBn = "আল্লাহর আসমাউল হুসনার অসীলায় দুআ করা অত্যন্ত বরকতময়।",
                            citationBn = "সূরা আল-আ'রাফ: ১৮০; সহীহ বুখারী: ২৭৩৬"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_1_3_1",
                            promptBn = "আল্লাহর সুন্দরতম নামসমূহের মর্যাদা সম্পর্কে সহীহ হাদিসে কী বলা হয়েছে?",
                            options = listOf(
                                QuizOption("opt_1", "যে এগুলো আত্মস্থ করবে সে জান্নাতে প্রবেশ করবে", true),
                                QuizOption("opt_2", "এগুলো জানা নিষিদ্ধ", false),
                                QuizOption("opt_3", "কেবল আলেমরা পড়বে", false)
                            ),
                            explanationBn = "সহীহ বুখারীর ২৭৩৬ নম্বর হাদিসে রাসূলুল্লাহ (সা.) বলেছেন: 'নিশ্চয় আল্লাহর ৯৯টি নাম রয়েছে, যে ব্যক্তি এগুলো আয়ত্ত করবে সে জান্নাতে যাবে।'",
                            citationBn = "সহীহ বুখারী: ২৭৩৬; সহীহ মুসলিম: ২৬৭৭"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 2: তাহারাত, ওযু, গোসল ও নামাজের শর্তাবলী
        // =========================================================================
        AcademyUnit(
            id = "unit_2_taharah",
            titleBn = "ইউনিট ২: তাহারাত, ওযু, গোসল ও নামাজের শর্তাবলী",
            subtitleBn = "শারীরিক ও আত্মিক পবিত্রতা এবং নামাজের পূর্বপ্রস্তুতি",
            orderIndex = 2,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_2_1_wudu",
                    unitId = "unit_2_taharah",
                    titleBn = "ওযুর ফরজ ও সুন্নাহ বিধান",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "ওযুর ৪টি ফরজ",
                            arabicText = "يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ",
                            contentBn = "১. সমস্ত মুখমণ্ডল একবার ধোয়া।\n২. উভয় হাত কনুইসহ একবার ধোয়া।\n৩. মাথার চারভাগের একভাগ মাসেহ করা।\n৪. উভয় পা টাখনুসহ একবার ধোয়া।\n(সুন্নাহ মোতাবেক ৩ বার করে ধোয়া উত্তম)।",
                            keyTakeawayBn = "ওযুর একটি অঙ্গের সামান্য অংশ শুকনো থাকলেও নামাজ শুদ্ধ হবে না।",
                            citationBn = "সূরা আল-মায়েদা: ৬; সহীহ বুখারী: ১৫৯"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_2_1_1",
                            promptBn = "পবিত্র কুরআনের সূরা আল-মায়েদার ৬ নম্বর আয়াত অনুযায়ী ওযুর ফরজ কয়টি?",
                            options = listOf(
                                QuizOption("opt_1", "৩টি", false),
                                QuizOption("opt_2", "৪টি", true),
                                QuizOption("opt_3", "৫টি", false),
                                QuizOption("opt_4", "৬টি", false)
                            ),
                            explanationBn = "সূরা আল-মায়েদার ৬ আয়াতে ৪টি অঙ্গ ধোয়া ও মাসেহ করার স্পষ্ট বিধান এসেছে: মুখমণ্ডল, দুই হাত কনুইসহ, মাথা মাসেহ এবং দুই পা টাখনুসহ ধোয়া।",
                            citationBn = "সূরা আল-মায়েদা: ৬"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_2_2_ghusl",
                    unitId = "unit_2_taharah",
                    titleBn = "গোসলের ফরজ ও সুন্নাহ পদ্ধতি",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "ফরজ গোসলের ৩টি কাজ",
                            arabicText = "وَإِن كُنتُمْ جُنُبًا فَاطَّهَّرُوا",
                            contentBn = "১. কুলি করা যাতে মুখের সর্বত্র পানি পৌঁছায়।\n২. নাকের ভেতরে নরম অংশ পর্যন্ত পানি টেনে পরিষ্কার করা।\n৩. সমস্ত শরীর এমনভাবে ধোয়া যেন একটি পশমের গোড়াও শুকনো না থাকে।",
                            keyTakeawayBn = "পবিত্রতা ঈমানের অঙ্গ এবং নামাজের অপরিহার্য শর্ত।",
                            citationBn = "সূরা আল-মায়েদা: ৬; সহীহ বুখারী: ২৪৮; সহীহ মুসলিম: ৩১৬"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_2_2_1",
                            promptBn = "ফরজ গোসলে শরীরের কোন অংশে পানি পৌঁছানো আবশ্যক?",
                            options = listOf(
                                QuizOption("opt_1", "কেবল হাত ও মুখ", false),
                                QuizOption("opt_2", "সমস্ত শরীরের প্রতিটি অংশ ও লোমকূপ", true),
                                QuizOption("opt_3", "কেবল মাথায়", false)
                            ),
                            explanationBn = "ফরজ গোসলে সমস্ত শরীরে পানি প্রবাহিত করে ধৌত করা ফরজ। সামান্যতম স্থান শুকনো থাকলে অপবিত্রতা দূর হয় না।",
                            citationBn = "সহীহ বুখারী: ২৪৮"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 3: পাঁচ ওয়াক্ত সালাত, রুকু-সিজদা ও মাসনূন কিরাত
        // =========================================================================
        AcademyUnit(
            id = "unit_3_salah",
            titleBn = "ইউনিট ৩: পাঁচ ওয়াক্ত সালাত, রুকু-সিজদা ও মাসনূন কিরাত",
            subtitleBn = "নামাজের সঠিক ওয়াক্ত, রুকু, সিজদা ও একাগ্রতা",
            orderIndex = 3,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_3_1_times",
                    unitId = "unit_3_salah",
                    titleBn = "পাঁচ ওয়াক্ত নামাজের ওয়াক্ত ও জামাতের গুরুত্ব",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "ওয়াক্তমতো সালাত",
                            arabicText = "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا",
                            contentBn = "নিশ্চয় নামাজ মুমিনদের ওপর নির্দিষ্ট সময়ে ফরজ করা হয়েছে। ফজর, যোহর, আসর, মাগরিব ও এশা—প্রতিটি ওয়াক্তের সূচনা ও সমাপ্তির নির্দিষ্ট সীমা রয়েছে।",
                            keyTakeawayBn = "আল্লাহর কাছে সর্বাধিক প্রিয় আমল হলো সময়মতো নামাজ আদায় করা।",
                            citationBn = "সূরা আন-নিসা: ১০৩; সহীহ বুখারী: ৫২৭"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_3_1_1",
                            promptBn = "সহীহ বুখারীর ৫২৭ নম্বর হাদিস অনুযায়ী আল্লাহর কাছে সবচেয়ে প্রিয় আমল কোনটি?",
                            options = listOf(
                                QuizOption("opt_1", "সময়মতো সালাত আদায় করা", true),
                                QuizOption("opt_2", "রোজা রাখা", false),
                                QuizOption("opt_3", "ব্যবসা করা", false)
                            ),
                            explanationBn = "আব্দুল্লাহ ইবনে মাসউদ (রা.) রাসূলুল্লাহ (সা.)-কে জিজ্ঞেস করেছিলেন, আল্লাহর কাছে সবচেয়ে প্রিয় আমল কোনটি? তিনি বললেন: ওয়াক্তমতো নামাজ পড়া।",
                            citationBn = "সহীহ বুখারী: ৫২৭"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_3_2_actions",
                    unitId = "unit_3_salah",
                    titleBn = "নামাজের রুকু ও সিজদার মাসনূন আদব",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "ধীরস্থির রুকু ও সিজদা",
                            arabicText = "صَلُّوا كَمَا رَأَيْتُمُونِي أُصَلِّي",
                            contentBn = "রুকুতে পিঠ সোজা রাখা এবং সিজদায় কপাল, নাক, দুই হাত, দুই হাঁটু ও দুই পায়ের আঙ্গুল জমিনে স্থির রাখা ওয়াজিব। তাড়াহুড়ো করে রুকু-সিজদা করলে নামাজ অসম্পূর্ণ থাকে।",
                            keyTakeawayBn = "সিজদায় বান্দা আল্লাহর সবচেয়ে নিকটবর্তী হয়, তাই সিজদায় বেশি বেশি দুআ করা উচিত।",
                            citationBn = "সহীহ বুখারী: ৬৩১; সহীহ মুসলিম: ৪৮২"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_3_2_1",
                            promptBn = "বান্দা কখন তার প্রতিপালক আল্লাহর সবচেয়ে নিকটবর্তী হয়?",
                            options = listOf(
                                QuizOption("opt_1", "রুকু অবস্থায়", false),
                                QuizOption("opt_2", "সিজদা অবস্থায়", true),
                                QuizOption("opt_3", "বসা অবস্থায়", false)
                            ),
                            explanationBn = "সহীহ মুসলিমের ৪৮২ নম্বর হাদিসে রাসূলুল্লাহ (সা.) বলেছেন: 'বান্দা সিজদারত অবস্থায় তার রবের সবচেয়ে নিকটবর্তী হয়, অতএব তোমরা সিজদায় বেশি বেশি দুআ করো।'",
                            citationBn = "সহীহ মুসলিম: ৪৮২"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 4: সিয়াম ও মাহে রমাদানের বিধিবিধান
        // =========================================================================
        AcademyUnit(
            id = "unit_4_sawm",
            titleBn = "ইউনিট ৪: সিয়াম ও মাহে রমাদানের বিধিবিধান",
            subtitleBn = "সিয়ামের মূল উদ্দেশ্য, তাকওয়া অর্জন ও লাইলাতুল কদর",
            orderIndex = 4,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_4_1_sawm_rules",
                    unitId = "unit_4_sawm",
                    titleBn = "সিয়ামের গুরুত্ব ও ফরজ বিধান",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "সিয়ামের উদ্দেশ্য তাকওয়া",
                            arabicText = "يَا أَيُّهَا الَّذِينَ آمَنُوا كُتِبَ عَلَيْكُمُ الصِّيَامُ كَمَا كُتِبَ عَلَى الَّذِينَ مِن قَبْلِكُمْ لَعَلَّكُمْ تَتَّقُونَ",
                            contentBn = "সুবহে সাদিক থেকে সূর্যাস্ত পর্যন্ত নিয়তসহ সকল পানাহার, স্ত্রী সহবাস ও পাপাচার থেকে বিরত থাকার নাম সিয়াম। সিয়ামের মূল লক্ষ্য অন্তরে আল্লাহর ভয় ও তাকওয়া অর্জন।",
                            keyTakeawayBn = "যে ব্যক্তি মিথ্যা কথা ও মন্দ কাজ ছাড়ল না, তার পানাহার ত্যাগ করায় আল্লাহর কোনো প্রয়োজন নেই।",
                            citationBn = "সূরা আল-বাকারা: ১৮৩; সহীহ বুখারী: ১৯০৩"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_4_1_1",
                            promptBn = "সূরা আল-বাকারার ১৮৩ নম্বর আয়াত অনুসারে সিয়াম ফরজের মূল উদ্দেশ্য কী?",
                            options = listOf(
                                QuizOption("opt_1", "ওজন কমানো", false),
                                QuizOption("opt_2", "তাকওয়া (আল্লাহভীতি) অর্জন করা", true),
                                QuizOption("opt_3", "কেবল উপোস থাকা", false)
                            ),
                            explanationBn = "আল্লাহ তাআলা বলেছেন: 'তোমাদের ওপর রোজা ফরজ করা হয়েছে যেমন তোমাদের পূর্ববর্তীদের ওপর করা হয়েছিল, যাতে তোমরা তাকওয়া অর্জন করতে পারো।'",
                            citationBn = "সূরা আল-বাকারা: ১৮৩"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_4_2_laylatul_qadr",
                    unitId = "unit_4_sawm",
                    titleBn = "লাইলাতুল কদর ও ইতিকাফ",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "হাজার মাসের চেয়ে শ্রেষ্ঠ রাত",
                            arabicText = "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ",
                            contentBn = "রমাদানের শেষ দশকের বিজোড় রাতগুলোতে লাইলাতুল কদর তালাশ করার নির্দেশ রয়েছে। এই রাতের ইবাদত এক হাজার মাসের (৮৩ বছর ৪ মাস) ইবাদতের চেয়েও শ্রেষ্ঠ।",
                            keyTakeawayBn = "দুআ: 'আল্লাহুম্মা ইন্নাকা 'আফুউবুন তুহিব্বুল 'আফওয়া ফা'ফু 'আন্নী'।",
                            citationBn = "সূরা আল-কদর: ৩; জামে তিরমিযী: ৩৫১৩; সহীহ বুখারী: ২০২০"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_4_2_1",
                            promptBn = "রাসূলুল্লাহ (সা.) রমাদানের শেষ দশকে কোন রাতগুলোতে শবে কদর খুঁজতে বলেছেন?",
                            options = listOf(
                                QuizOption("opt_1", "প্রথম দশকের রাতে", false),
                                QuizOption("opt_2", "শেষ দশকের বিজোড় রাতগুলোতে", true),
                                QuizOption("opt_3", "কেবল ১৫ রমাদানে", false)
                            ),
                            explanationBn = "সহীহ বুখারীর ২০২০ নম্বর হাদিসে নবীজী (সা.) বলেছেন: 'তোমরা রমাদানের শেষ দশকের বিজোড় রাতগুলোতে লাইলাতুল কদর অনুসন্ধান করো।'",
                            citationBn = "সহীহ বুখারী: ২০২০"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 5: যাকাত, সাদাকাহ ও আত্মশুদ্ধি
        // =========================================================================
        AcademyUnit(
            id = "unit_5_zakat",
            titleBn = "ইউনিট ৫: যাকাত, সাদাকাহ ও আত্মশুদ্ধি",
            subtitleBn = "সম্পদের পবিত্রতা, নিসাব এবং অসহায়ের অধিকার",
            orderIndex = 5,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_5_1_zakat_rules",
                    unitId = "unit_5_zakat",
                    titleBn = "যাকাতের নিসাব ও বণ্টনের খাত",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "যাকাত ইসলামের অন্যতম রুকন",
                            arabicText = "وَأَقِيمُوا الصَّلَاةَ وَآتُوا الزَّكَاةَ",
                            contentBn = "সাড়ে সাত ভরি স্বর্ণ বা সাড়ে বাহান্ন ভরি রৌপ্য বা সমমূল্যের উদ্বৃত্ত সম্পদ এক বছর পূর্ণ থাকলে ২.৫% হারে যাকাত দেওয়া ফরজ। কুরআন মাজিদে যাকাত ব্যয়ের ৮টি খাত নির্দিষ্ট করা হয়েছে।",
                            keyTakeawayBn = "যাকাত ধনী ব্যক্তির অনুগ্রহ নয়, বরং ধনীর সম্পদে দরিদ্রের নির্ধারিত পাওনা হক।",
                            citationBn = "সূরা আত-তাওবাহ: ৬০; সহীহ বুখারী: ১৩৯৫"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_5_1_1",
                            promptBn = "সূরা আত-তাওবার ৬০ নম্বর আয়াত অনুসারে যাকাত বণ্টনের খাত কয়টি?",
                            options = listOf(
                                QuizOption("opt_1", "৫টি", false),
                                QuizOption("opt_2", "৬টি", false),
                                QuizOption("opt_3", "৮টি", true),
                                QuizOption("opt_4", "১০টি", false)
                            ),
                            explanationBn = "আল্লাহ তাআলা পবিত্র কুরআনের সূরা আত-তাওবার ৬০ নম্বর আয়াতে যাকাত ব্যয়ের সুনির্দিষ্ট ৮টি খাত নির্ধারণ করে দিয়েছেন।",
                            citationBn = "সূরা আত-তাওবাহ: ৬০"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_5_2_sadaqah",
                    unitId = "unit_5_zakat",
                    titleBn = "সাদাকাহর বরকত ও দানশীলতা",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "সাদাকাহ সম্পদে কমতি আনে না",
                            arabicText = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ",
                            contentBn = "দান-সাদাকাহ মানুষের বালা-মুসিবত দূর করে, পাপের আগুন নিভিয়ে দেয় এবং সম্পদে বরকত বৃদ্ধি করে। এমনকি একজন মুসলিম ভাইয়ের সাথে হাসিমুখে সাক্ষাৎ করাও একটি সাদাকাহ।",
                            keyTakeawayBn = "গোপন সাদাকাহ আল্লাহর ক্রোধ নিভিয়ে দেয়।",
                            citationBn = "সহীহ মুসলিম: ২৫৮৮; জামে তিরমিযী: ১৯৫৬"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_5_2_1",
                            promptBn = "সহীহ মুসলিমের ২৫৮৮ নম্বর হাদিস অনুযায়ী সাদাকাহ দিলে সম্পদের কী হয়?",
                            options = listOf(
                                QuizOption("opt_1", "সম্পদ কমে যায়", false),
                                QuizOption("opt_2", "সম্পদে কমতি হয় না বরং বরকত বাড়ে", true),
                                QuizOption("opt_3", "সম্পদ অপচয় হয়", false)
                            ),
                            explanationBn = "রাসূলুল্লাহ (সা.) স্পষ্টভাবে শপথ করে বলেছেন: 'সাদাকাহর কারণে কোনো বান্দার ধনসম্পদ হ্রাস পায় না।'",
                            citationBn = "সহীহ মুসলিম: ২৫৮৮; জামে তিরমিযী: ২৩২৫"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 6: পবিত্র কুরআনের মর্যাদা ও মূল শিক্ষা
        // =========================================================================
        AcademyUnit(
            id = "unit_6_quran",
            titleBn = "ইউনিট ৬: পবিত্র কুরআনের মর্যাদা ও মূল শিক্ষা",
            subtitleBn = "তাজবীদ, সহীহ তিলাওয়াত ও কুরআনী চিন্তাভাবনা",
            orderIndex = 6,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_6_1_tajweed_rules",
                    unitId = "unit_6_quran",
                    titleBn = "নুন সাকিন ও তানভীনের মৌলিক নিয়ম",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "নুন সাকিন ও তানভীনের ৪টি বিধান",
                            arabicText = "وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا",
                            contentBn = "১. ইজহার (স্পষ্ট করে পড়া)\n২. ইদগাম (মিলিয়ে গুন্নাহসহ পড়া)\n৩. ইকলাব (মীম দিয়ে পরিবর্তন করে পড়া)\n৪. ইখফা (নাকের বাঁশিতে লুকিয়ে গুন্নাহ করা)।",
                            keyTakeawayBn = "তাজবীদের নিয়ম মেনে বিশুদ্ধ উচ্চারণে কুরআন পড়া অপরিহার্য দায়িত্ব।",
                            citationBn = "সূরা আল-মুযযাম্মিল: ৪; মুকাদ্দিমাতুল জাযারিয়্যাহ"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_6_1_1",
                            promptBn = "নুন সাকিন বা তানভীনের পর 'বা' (ب) হরফ আসলে কোন নিয়মটি কার্যকর হয়?",
                            options = listOf(
                                QuizOption("opt_1", "ইজহার", false),
                                QuizOption("opt_2", "ইকলাব (মীম দিয়ে পরিবর্তন)", true),
                                QuizOption("opt_3", "ইদগাম", false)
                            ),
                            explanationBn = "নুন সাকিন বা তানভীনের পর 'বা' আসলে ইকলাব হয়, অর্থাৎ নুনকে মীমে রূপান্তরিত করে গুন্নাহসহ পড়তে হয়। যেমন: مِنْ بَعْدِ।",
                            citationBn = "মুকাদ্দিমাতুল জাযারিয়্যাহ"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_6_2_tadabbur",
                    unitId = "unit_6_quran",
                    titleBn = "কুরআন অনুধাবন ও জীবনের বাস্তবায়ন",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "কুরআনে গভীর চিন্তা (তাদাব্বুর)",
                            arabicText = "كِتَابٌ أَنزَلْنَاهُ إِلَيْكَ مُبَارَكٌ لِّيَدَّبَّرُوا آيَاتِهِ",
                            contentBn = "কুরআন কেবল তিলাওয়াতের জন্য নয়, বরং এর অর্থ বোঝা ও ব্যক্তিগত জীবনে প্রয়োগ করার জন্যই নাজিল হয়েছে। শ্রেষ্ঠ মানুষ সে, যে নিজে কুরআন শেখে এবং অপরকে শেখায়।",
                            keyTakeawayBn = "প্রতিদিন অন্তত এক আয়াত অর্থসহ পাঠ ও অনুধাবন করা উচিত।",
                            citationBn = "সূরা সাদ: ২৯; সহীহ বুখারী: ৫০২৭"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_6_2_1",
                            promptBn = "সহীহ বুখারীর ৫০২৭ নম্বর হাদিস অনুযায়ী তোমাদের মধ্যে সর্বোত্তম ব্যক্তি কে?",
                            options = listOf(
                                QuizOption("opt_1", "যে নিজে কুরআন শিখে এবং অন্যকে শেখায়", true),
                                QuizOption("opt_2", "যে সবচেয়ে ধনী", false),
                                QuizOption("opt_3", "যে বেশি শক্তিমান", false)
                            ),
                            explanationBn = "উসমান (রা.) বর্ণনা করেন, নবী করীম (সা.) বলেছেন: 'তোমাদের মধ্যে সর্বোত্তম সে ব্যক্তি, যে নিজে কুরআন শিখে এবং অন্যকে শেখায়।'",
                            citationBn = "সহীহ বুখারী: ৫০২৭"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 7: দৈনন্দিন মাসনূন দুআ ও যিকির
        // =========================================================================
        AcademyUnit(
            id = "unit_7_dua_dhikr",
            titleBn = "ইউনিট ৭: দৈনন্দিন মাসনূন দুআ ও যিকির",
            subtitleBn = "সকাল-সন্ধ্যার জিকির, ইস্তিগফার ও সুরক্ষামূলক আমল",
            orderIndex = 7,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_7_1_daily_duas",
                    unitId = "unit_7_dua_dhikr",
                    titleBn = "সকাল-সন্ধ্যার সুরক্ষামূলক দুআ",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "যিকিরের সুরক্ষা কবচ",
                            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ",
                            contentBn = "সকাল ও সন্ধ্যায় ৩ বার 'বিসমিল্লাহিল্লাযী লা ইয়াদুররু...' এবং ৩ কুল (ইখলাস, ফালাক, নাস) পাঠ করলে সারাদিন যাবতীয় ক্ষতি, বিষাক্ত কীট ও জাদু-টোনা থেকে আল্লাহ তাকে নিরাপত্তা দান করেন।",
                            keyTakeawayBn = "আল্লাহর যিকিরই মুমিনের সবচেয়ে শক্তিশালী ঢাল।",
                            citationBn = "সুনান আবু দাউদ: ৫০৮৮; জামে তিরমিযী: ৩৩৮৮"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_7_1_1",
                            promptBn = "সকাল ও সন্ধ্যায় 'বিসমিল্লাহিল্লাযী লা ইয়াদুররু...' কতবার পাঠের সুন্নাহ রয়েছে?",
                            options = listOf(
                                QuizOption("opt_1", "১ বার", false),
                                QuizOption("opt_2", "৩ বার", true),
                                QuizOption("opt_3", "৭ বার", false)
                            ),
                            explanationBn = "সহীহ সনদের হাদিসে সকাল ও সন্ধ্যায় ৩ বার করে এই দোয়াটি পাঠ করার নির্দেশ এসেছে।",
                            citationBn = "সুনান আবু দাউদ: ৫০৮৮; তিরমিযী: ৩৩৮৮"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_7_2_istighfar_dhikr",
                    unitId = "unit_7_dua_dhikr",
                    titleBn = "সাইয়্যিদুল ইস্তিগফার ও তাসবীহে ফাতিমা",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "ক্ষমা প্রার্থনার শ্রেষ্ঠ দোয়া",
                            arabicText = "اللَّهُمَّ أَنْتَ رَبِّيْ لَا اِلٰهَ إِلَّا أَنْتَ خَلَقْتَنِيْ وَأَنَا عَبْدُكَ",
                            contentBn = "সাইয়্যিদুল ইস্তিগফার হলো ক্ষমার সর্বোচ্চ মর্যাদাপূর্ণ দুআ। যে ব্যক্তি দিনে পূর্ণ বিশ্বাসের সাথে এটি পাঠ করবে এবং সন্ধ্যার আগে মারা যাবে, সে জান্নাতি হবে।",
                            keyTakeawayBn = "নিয়মিত ইস্তিগফার অন্তরের মলিনতা দূর করে এবং রিযিকে বরকত আনে।",
                            citationBn = "সহীহ বুখারী: ৬৩০৬"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_7_2_1",
                            promptBn = "সাইয়্যিদুল ইস্তিগফার বিশ্বাসের সাথে পাঠকারী ব্যক্তি মারা গেলে তার কী মর্যাদা ঘোষিত হয়েছে?",
                            options = listOf(
                                QuizOption("opt_1", "সে জান্নাতি হবে", true),
                                QuizOption("opt_2", "সম্পদশালী হবে", false),
                                QuizOption("opt_3", "রোগমুক্ত থাকবে", false)
                            ),
                            explanationBn = "সহীহ বুখারীর ৬৩০৬ নম্বর হাদিসে শাদ্দাদ ইবনে আউস (রা.) হতে বর্ণিত, নবীজী (সা.) বলেছেন যে ব্যক্তি সকাল বা সন্ধ্যায় সাইয়্যিদুল ইস্তিগফার পাঠ করবে এবং মারা যাবে, সে জান্নাতে প্রবেশ করবে।",
                            citationBn = "সহীহ বুখারী: ৬৩০৬"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 8: সীরাতুন নবী (সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম)
        // =========================================================================
        AcademyUnit(
            id = "unit_8_seerah",
            titleBn = "ইউনিট ৮: সীরাতুন নবী (সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম)",
            subtitleBn = "নবীজীর জীবনচরিত, হিজরত ও অনুপম চারিত্রিক আদর্শ",
            orderIndex = 8,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_8_1_prophet_life",
                    unitId = "unit_8_seerah",
                    titleBn = "নবুওয়াত লাভ ও হিজরতের প্রেক্ষাপট",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "হেরা গুহা থেকে হিজরত",
                            arabicText = "اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ",
                            contentBn = "৪০ বছর বয়সে হেরা গুহায় সূরা আলাকের প্রথম ৫ আয়াত নাজিলের মাধ্যমে নবুওয়াতের সূচনা হয়। মক্কায় দীর্ঘ ১৩ বছর চরম নির্যাতন সহ্য করে আল্লাহর নির্দেশে মদিনায় হিজরত করেন।",
                            keyTakeawayBn = "দ্বীনের পথে চরম প্রতিকূলতায়ও অটল থাকার শ্রেষ্ঠ দৃষ্টান্ত সীরাতুন নবী।",
                            citationBn = "সহীহ বুখারী: ৩; সহীহ মুসলিম: ১৬০"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_8_1_1",
                            promptBn = "হেরা গুহায় জিবরাঈল (আ.)-এর মাধ্যমে সর্বপ্রথম কোন সূরার প্রথম ৫ আয়াত নাজিল হয়েছিল?",
                            options = listOf(
                                QuizOption("opt_1", "সূরা আল-ফাতিহা", false),
                                QuizOption("opt_2", "সূরা আল-আলাক", true),
                                QuizOption("opt_3", "সূরা আল-মুদ্দাসসির", false)
                            ),
                            explanationBn = "সহীহ বুখারীর ৩ নম্বর হাদিস অনুযায়ী নবুওয়াতের শুরুতে হেরা গুহায় সূরা আল-আলাকের ১-৫ আয়াত নাজিল হয়।",
                            citationBn = "সহীহ বুখারী: ৩"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_8_2_prophet_character",
                    unitId = "unit_8_seerah",
                    titleBn = "রাসুলুল্লাহ (ﷺ)-এর অনুপম চরিত্র ও দয়া",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "বিশ্বজগতের রহমত",
                            arabicText = "وَمَا أَرْسَلْنَاكَ إِلَّا رَحْمَةً لِّلْعَالَمِينَ",
                            contentBn = "রাসূলুল্লাহ (সা.) ছিলেন সর্বকালের শ্রেষ্ঠ বিনয়ী, সত্যবাদী ও পরম দয়ালু। তাঁর চরিত্র সম্পর্কে আম্মাজান আয়েশা (রা.) বলেন: 'তাঁর চরিত্র ছিল স্বয়ং আল-কুরআন।' তিনি শত্রুদেরও ক্ষমা করে দিয়েছিলেন।",
                            keyTakeawayBn = "রাসূলের সুন্নাহ ও চরিত্রই মুমিনের জীবনের সর্বোত্তম আদর্শ।",
                            citationBn = "সূরা আল-আম্বিয়া: ১০৭; সূরা আল-ক্বলম: ৪; সহীহ মুসলিম: ৭৪৬"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_8_2_1",
                            promptBn = "আম্মাজান আয়েশা (রা.) রাসূলুল্লাহ (সা.)-এর চরিত্র সম্পর্কে কী বলেছিলেন?",
                            options = listOf(
                                QuizOption("opt_1", "তাঁর চরিত্র ছিল স্বয়ং কুরআন", true),
                                QuizOption("opt_2", "তিনি খুব কঠোর ছিলেন", false),
                                QuizOption("opt_3", "তিনি একা থাকতেন", false)
                            ),
                            explanationBn = "সহীহ মুসলিমের ৭৪৬ নম্বর হাদিসে আয়েশা (রা.) বলেন: 'নিশ্চয় আল্লাহর নবীর চরিত্র ছিল স্বয়ং কুরআন।' অর্থাৎ কুরআনের প্রতিটি উত্তম গুণ তাঁর জীবনে মূর্ত ছিল।",
                            citationBn = "সহীহ মুসলিম: ৭৪৬"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 9: সুন্নাহ শিষ্টাচার ও উত্তম চরিত্র (আদব ও আখলাক)
        // =========================================================================
        AcademyUnit(
            id = "unit_9_adab",
            titleBn = "ইউনিট ৯: সুন্নাহ শিষ্টাচার ও উত্তম চরিত্র (আদব ও আখলাক)",
            subtitleBn = "সত্যবাদিতা, বিনয়, সালামের বিস্তার ও জিহ্বার হেফাজত",
            orderIndex = 9,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_9_1_truth_honesty",
                    unitId = "unit_9_adab",
                    titleBn = "সত্যবাদিতা ও আমানতদারী",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "সত্যবাদিতা মুক্তির পথ",
                            arabicText = "عَلَيْكُمْ بِالصِّدْقِ فَإِنَّ الصِّدْقَ يَهْدِي إِلَى الْبِرِّ",
                            contentBn = "সত্যবাদিতা মানুষকে পুণ্যের পথে পরিচালিত করে এবং পুণ্য জান্নাতে নিয়ে যায়। অপরদিকে মিথ্যা মানুষকে পাপাচারের দিকে নেয় যা জাহান্নামের দিকে টানে।",
                            keyTakeawayBn = "মুমিন কখনো অভ্যাসগত মিথ্যাবাদী হতে পারে না।",
                            citationBn = "সহীহ বুখারী: ৬০৯৪; সহীহ মুসলিম: ২৬০৭"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_9_1_1",
                            promptBn = "সহীহ বুখারীর ৬০৯৪ নম্বর হাদিস অনুসারে সত্যবাদিতা মানুষকে কোথায় নিয়ে যায়?",
                            options = listOf(
                                QuizOption("opt_1", "পুণ্যের পথ ও জান্নাতে", true),
                                QuizOption("opt_2", "অহংকারে", false),
                                QuizOption("opt_3", "বিপদে", false)
                            ),
                            explanationBn = "আব্দুল্লাহ ইবনে মাসউদ (রা.) বর্ণনা করেন, রাসূলুল্লাহ (সা.) বলেছেন: 'তোমরা অবশ্যই সত্য অবলম্বন করো, কেননা সত্যবাদিতা পুণ্যের পথ দেখায় আর পুণ্য জান্নাতে পৌঁছায়।'",
                            citationBn = "সহীহ বুখারী: ৬০৯৪"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_9_2_humility_speech",
                    unitId = "unit_9_adab",
                    titleBn = "বিনয় ও জিহ্বার হেফাজত",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "কথা বলার শিষ্টাচার",
                            arabicText = "مَن كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
                            contentBn = "যে ব্যক্তি আল্লাহ ও পরকালে বিশ্বাস রাখে, সে যেন ভালো কথা বলে অথবা চুপ থাকে। জিহ্বার হেফাজতকারীকে রাসূলুল্লাহ (সা.) জান্নাতের নিশ্চয়তা দিয়েছেন। গীবত ও পরনিন্দা হারাম।",
                            keyTakeawayBn = "অপ্রয়োজনীয় বা অনর্থক কথাবার্তা পরিহার করা সুন্দর ইসলামের অংশ।",
                            citationBn = "সহীহ বুখারী: ৬০১৮; জামে তিরমিযী: ২৩১৭"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_9_2_1",
                            promptBn = "সহীহ বুখারীর ৬০১৮ নম্বর হাদিস অনুযায়ী মুমিনের কথার ক্ষেত্রে কী মূলনীতি দেওয়া হয়েছে?",
                            options = listOf(
                                QuizOption("opt_1", "সবসময় তর্ক করা", false),
                                QuizOption("opt_2", "উত্তম কথা বলা অথবা নীরব থাকা", true),
                                QuizOption("opt_3", "গোপন কথা ফাঁস করা", false)
                            ),
                            explanationBn = "নবীজী (সা.) বলেছেন: 'যে ব্যক্তি আল্লাহ ও শেষ দিবসে বিশ্বাস রাখে, সে যেন ভালো কথা বলে অথবা চুপ থাকে।'",
                            citationBn = "সহীহ বুখারী: ৬০১৮"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 10: পারিবারিক অধিকার ও সমাজের হক
        // =========================================================================
        AcademyUnit(
            id = "unit_10_family_society",
            titleBn = "ইউনিট ১০: পারিবারিক অধিকার ও সমাজের হক",
            subtitleBn = "পিতা-মাতার খেদমত, দাম্পত্য অধিকার ও প্রতিবেশীর প্রতি সদাচরণ",
            orderIndex = 10,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_10_1_parents_relatives",
                    unitId = "unit_10_family_society",
                    titleBn = "পিতা-মাতার খেদমত ও আত্মীয়তার বন্ধন",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "পিতা-মাতার প্রতি সদাচরণ",
                            arabicText = "وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا",
                            contentBn = "আল্লাহর ইবাদতের পরেই পিতা-মাতার সাথে উত্তম আচরণের তাগিদ দেওয়া হয়েছে। তাঁদের সাথে 'উফ' শব্দটিও বলা নিষেধ। আত্মীয়তার সম্পর্ক ছিন্নকারী জান্নাতে প্রবেশ করবে না।",
                            keyTakeawayBn = "পিতার সন্তুষ্টিতে আল্লাহর সন্তুষ্টি, পিতার অসন্তুষ্টিতে আল্লাহর অসন্তুষ্টি।",
                            citationBn = "সূরা আল-ইসরা: ২৩; সহীহ বুখারী: ৫৯৭১; জামে তিরমিযী: ১৮৯৯"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_10_1_1",
                            promptBn = "সূরা আল-ইসরার ২৩ নম্বর আয়াত অনুযায়ী পিতা-মাতার বার্ধক্যে তাদের সাথে কী রূপ আচরণ নিষেধ করা হয়েছে?",
                            options = listOf(
                                QuizOption("opt_1", "'উফ' শব্দ করা বা ধমক দেওয়া", true),
                                QuizOption("opt_2", "ঔষধ খাওয়ানো", false),
                                QuizOption("opt_3", "খেদমত করা", false)
                            ),
                            explanationBn = "আল্লাহ বলেছেন: 'তাদের একজন বা উভয়ে বার্ধক্যে পৌঁছালে তাদের 'উফ' বলো না এবং তাদের ধমক দিও না, বরং সম্মানজনক কথা বলো।'",
                            citationBn = "সূরা আল-ইসরা: ২৩"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_10_2_neighbors_muslims",
                    unitId = "unit_10_family_society",
                    titleBn = "প্রতিবেশীর হক ও সামাজিক দায়িত্ব",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "প্রতিবেশীর অধিকার রক্ষা",
                            arabicText = "مَا زَالَ جِبْرِيلُ يُوصِينِي بِالْجَارِ حَتَّى ظَنَنْتُ أَنَّهُ سَيُوَرِّثُهُ",
                            contentBn = "জিবরাঈল (আ.) রাসূলুল্লাহ (সা.)-কে প্রতিবেশীর ব্যাপারে এত বেশি তাগিদ দিয়েছিলেন যে তিনি ভেবেছিলেন প্রতিবেশীকে উত্তরাধিকারী বানিয়ে দেওয়া হবে। ক্ষুধার্ত প্রতিবেশীকে অভুক্ত রেখে নিজে পেট পুরে খাওয়া মুমিনের কাজ নয়।",
                            keyTakeawayBn = "প্রতিবেশীকে কষ্ট দেয় এমন ব্যক্তি জান্নাতে প্রবেশ করবে না।",
                            citationBn = "সহীহ বুখারী: ৬০১৪; সহীহ মুসলিম: ৪৬"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_10_2_1",
                            promptBn = "সহীহ বুখারীর ৬০১৪ নম্বর হাদিসে জিবরাঈল (আ.) কোন ব্যক্তির হকের ব্যাপারে বারবার তাগিদ দিয়েছিলেন?",
                            options = listOf(
                                QuizOption("opt_1", "প্রতিবেশীর হকের ব্যাপারে", true),
                                QuizOption("opt_2", "অচেনা পথিকের", false),
                                QuizOption("opt_3", "শত্রুর", false)
                            ),
                            explanationBn = "নবীজী (সা.) বলেন: 'জিবরাঈল আমাকে অনবরত প্রতিবেশীর হকের ব্যাপারে উপদেশ দিতে থাকেন, এমনকি আমার ধারণা হলো তিনি প্রতিবেশীকে ওয়ারিশ বানিয়ে দেবেন।'",
                            citationBn = "সহীহ বুখারী: ৬০১৪"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 11: হালাল রিযিক ও লেনদেনের আদব
        // =========================================================================
        AcademyUnit(
            id = "unit_11_halal_rizq",
            titleBn = "ইউনিট ১১: হালাল রিযিক ও লেনদেনের আদব",
            subtitleBn = "হালাল উপার্জনের বাধ্যবাধকতা, সুদের বর্জন ও সৎ ব্যবসা",
            orderIndex = 11,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_11_1_halal_earning",
                    unitId = "unit_11_halal_rizq",
                    titleBn = "হালাল উপার্জনের গুরুত্ব ও সুদের ভয়াবহতা",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "হালাল জীবিকা ফরজ",
                            arabicText = "يَا أَيُّهَا الرُّسُلُ كُلُوا مِنَ الطَّيِّبَاتِ وَاعْمَلُوا صَالِحًا",
                            contentBn = "হারাম উপার্জিত খাদ্যে গঠিত শরীরের কোনো দুআ বা ইবাদত কবুল হয় না। ইসলামে সুদ (রিবা) সম্পূর্ণ হারাম ও কবিরা গুনাহ, যার বিরুদ্ধে আল্লাহ ও তাঁর রাসূল যুদ্ধের ঘোষণা দিয়েছেন।",
                            keyTakeawayBn = "অল্প হালাল রিযিক বরকতময়, কিন্তু প্রচুর হারাম সম্পদ ধ্বংসের কারণ।",
                            citationBn = "সূরা আল-মুমিনুন: ৫১; সূরা আল-বাকারা: ২৭৮-২৭৯; সহীহ মুসলিম: ১০১৫"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_11_1_1",
                            promptBn = "সূরা আল-বাকারার ২৭৯ নম্বর আয়াত অনুসারে সুদের সাথে সম্পৃক্তদের বিরুদ্ধে কার পক্ষ থেকে যুদ্ধের ঘোষণা রয়েছে?",
                            options = listOf(
                                QuizOption("opt_1", "আল্লাহ ও তাঁর রাসূলের পক্ষ থেকে", true),
                                QuizOption("opt_2", "কেবল শাসকের পক্ষ থেকে", false),
                                QuizOption("opt_3", "কোনো যুদ্ধ নেই", false)
                            ),
                            explanationBn = "আল্লাহ পবিত্র কুরআনে বলেছেন: 'যদি তোমরা সুদ পরিহার না করো, তবে আল্লাহ ও তাঁর রাসূলের পক্ষ থেকে যুদ্ধের জন্য প্রস্তুত হও।'",
                            citationBn = "সূরা আল-বাকারা: ২৭৮-২৭৯"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_11_2_business_ethics",
                    unitId = "unit_11_halal_rizq",
                    titleBn = "সততাপূর্ণ ব্যবসা ও ঋণ পরিশোধের আদব",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "সৎ ব্যবসায়ীর বিশেষ মর্যাদা",
                            arabicText = "التَّاجِرُ الصَّدُوقُ الأَمِينُ مَعَ النَّبِيِّينَ وَالصِّدِّيقِينَ وَالشُّهَدَاءِ",
                            contentBn = "যে ব্যবসায়ী সত্যবাদী, আমানতদার ও মাপে কম দেয় না, কিয়ামতের দিন সে নবী, সিদ্দিক ও শহীদগণের সাথে থাকবে। সামর্থ্য থাকা সত্ত্বেও পাওনাদারের ঋণ পরিশোধে গড়িমসি করা জুলুম।",
                            keyTakeawayBn = "ব্যবসায় ভেজাল মেশানো বা ত্রুটি গোপন করা বিশ্বাসঘাতকতা।",
                            citationBn = "জামে তিরমিযী: ১২০৯; সহীহ বুখারী: ২২৮৭"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_11_2_1",
                            promptBn = "তিরমিযী শরীফের ১২০৯ নম্বর হাদিস অনুসারে সৎ ও বিশ্বস্ত ব্যবসায়ী কিয়ামতে কার সাথে থাকবে?",
                            options = listOf(
                                QuizOption("opt_1", "নবী, সত্যবাদী ও শহীদগণের সাথে", true),
                                QuizOption("opt_2", "ধনী ব্যক্তিদের সাথে", false),
                                QuizOption("opt_3", "সাধারণ মানুষের পেছনে", false)
                            ),
                            explanationBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'সত্যবাদী ও বিশ্বস্ত ব্যবসায়ী কিয়ামতের দিন নবী, সিদ্দিকীন এবং শহীদগণের সাথে অবস্থান করবে।'",
                            citationBn = "জামে তিরমিযী: ১২০৯"
                        )
                    )
                )
            )
        ),

        // =========================================================================
        // Unit 12: তাওবা, ইস্তিগফার ও পরকালীন প্রস্তুতি
        // =========================================================================
        AcademyUnit(
            id = "unit_12_tawbah_akhirah",
            titleBn = "ইউনিট ১২: তাওবা, ইস্তিগফার ও পরকালীন প্রস্তুতি",
            subtitleBn = "খাঁটি তাওবার শর্তাবলী, মৃত্যুর প্রস্তুতি ও জান্নাত-জাহান্নাম",
            orderIndex = 12,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_12_1_true_tawbah",
                    unitId = "unit_12_tawbah_akhirah",
                    titleBn = "খাঁটি তাওবার শর্ত ও ক্ষমার আশ্বাস",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "তাওবাতুন নাসূহা (খাঁটি তাওবা)",
                            arabicText = "يَا أَيُّهَا الَّذِينَ آمَنُوا تُوبُوا إِلَى اللَّهِ تَوْبَةً نَّصُوحًا",
                            contentBn = "খাঁটি তাওবার ৩টি মূল শর্ত:\n১. কৃত পাপের জন্য গভীরভাবে লজ্জিত ও অনুতপ্ত হওয়া।\n২. তাৎক্ষণিকভাবে পাপকাজ সম্পূর্ণরূপে বর্জন করা।\n৩. ভবিষ্যতে আর কখনো এই পাপে না জড়ানোর দৃঢ় সংকল্প করা।\n(মানুষের অধিকার ক্ষুণ্ণ হলে তার হক ফেরত দিতে হবে)।",
                            keyTakeawayBn = "আল্লাহ বান্দার তাওবায় মরুভূমিতে উট হারিয়ে ফিরে পাওয়ার চেয়েও অধিক খুশি হন।",
                            citationBn = "সূরা আত-তাহরীম: ৮; সহীহ মুসলিম: ২৭৪৭"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_12_1_1",
                            promptBn = "খাঁটি তাওবার অপরিহার্য শর্তসমূহের মধ্যে কোনটি অন্তর্ভুক্ত?",
                            options = listOf(
                                QuizOption("opt_1", "পাপের ওপর অটল থাকা", false),
                                QuizOption("opt_2", "অনুতপ্ত হওয়া, পাপ ত্যাগ করা ও পুনরায় না করার সংকল্প করা", true),
                                QuizOption("opt_3", "কেবল মুখে তওবা বলা কিন্তু কাজ চালিয়ে যাওয়া", false)
                            ),
                            explanationBn = "ইসলামী শরীয়তে খাঁটি তাওবার শর্ত হলো অন্তরে অনুশোচনা, তাত্ক্ষণিকভাবে পাপ বর্জন এবং ভবিষ্যতে তা না করার দৃঢ় অঙ্গীকার।",
                            citationBn = "সূরা আত-তাহরীম: ৮; সহীহ মুসলিম: ২৭৪৭"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_12_2_death_hereafter",
                    unitId = "unit_12_tawbah_akhirah",
                    titleBn = "মৃত্যুর স্মরণ ও পরকালীন জবাবদিহিতা",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 30,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "মৃত্যু ও কবরের প্রস্তুতি",
                            arabicText = "كُلُّ نَفْسٍ ذَائِقَةُ الْمَوْتِ",
                            contentBn = "প্রতিটি প্রাণীকেই মৃত্যুর স্বাদ গ্রহণ করতে হবে। বুদ্ধিমান ব্যক্তি সে, যে নিজের আত্মাকে নিয়ন্ত্রণে রাখে এবং মৃত্যুর পরবর্তী জীবনের জন্য নেক আমল সঞ্চয় করে। দুনিয়া আখিরাতের শস্যক্ষেত্র।",
                            keyTakeawayBn = "স্বাদ ধ্বংসকারী মৃত্যুকে বেশি বেশি স্মরণ করো।",
                            citationBn = "সূরা আলে-ইমরান: ১৮৫; জামে তিরমিযী: ২৩০৭, ২৪৫৯"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_12_2_1",
                            promptBn = "তিরমিযী শরীফের ২৪৫৯ নম্বর হাদিস অনুযায়ী প্রকৃত বুদ্ধিমান ব্যক্তি কে?",
                            options = listOf(
                                QuizOption("opt_1", "যে নিজের নফসকে নিয়ন্ত্রণ করে এবং মৃত্যুর পরের জীবনের জন্য কাজ করে", true),
                                QuizOption("opt_2", "যে কেবল দুনিয়ার ধনসম্পদ জমায়", false),
                                QuizOption("opt_3", "যে আরাম-আয়েশে মত্ত থাকে", false)
                            ),
                            explanationBn = "রাসূলুল্লাহ (সা.) বলেছেন: 'বুদ্ধিমান সে, যে নিজের প্রবৃত্তিকে বশীভূত রাখে এবং মৃত্যুর পরবর্তী জীবনের জন্য আমল করে।'",
                            citationBn = "জামে তিরমিযী: ২৪৫৯"
                        )
                    )
                )
            )
        )
    )

    fun getAllLessons(): List<AcademyLesson> = units.flatMap { it.lessons }

    fun getLessonById(id: String): AcademyLesson? = getAllLessons().find { it.id == id }

    fun getNextReviewTimeMillis(repetitions: Int, currentMillis: Long = System.currentTimeMillis()): Long {
        val intervalDays = when (repetitions) {
            0, 1 -> 1L
            2 -> 3L
            3 -> 7L
            4 -> 14L
            else -> 30L
        }
        return currentMillis + (intervalDays * 24L * 60L * 60L * 1000L)
    }

    fun computeUserStats(progressList: List<AcademyProgressEntity>): AcademyUserStats {
        val completed = progressList.filter { it.isCompleted }
        val totalXp = completed.sumOf { it.xpEarned }
        val now = System.currentTimeMillis()
        val dueCount = completed.count { it.nextReviewAtMillis in 1..now }

        return AcademyUserStats(
            totalXp = totalXp,
            completedLessonsCount = completed.size,
            currentStreakDays = if (completed.isNotEmpty()) 1 else 0,
            revisionDueCount = dueCount
        )
    }
}
