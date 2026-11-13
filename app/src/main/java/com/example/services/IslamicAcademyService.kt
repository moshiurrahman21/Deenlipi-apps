package com.example.services

import com.example.data.AcademyProgressEntity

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

    // --- Verified Authentic Islamic Curriculum Dataset ---
    val units: List<AcademyUnit> = listOf(
        // Unit 1: ঈমান ও আকীদা (Faith & Creed)
        AcademyUnit(
            id = "unit_1_aqeedah",
            titleBn = "ইউনিট ১: ঈমান ও আকীদা",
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
                            citationBn = "সূরা আল-ফাতিহা: ৫; সহীহ বুখারী: ৭৩৭২"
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
                            keyTakeawayBn = "শিরক সবচেয়ে বড় জুলুম এবং ক্ষমার অযোগ্য মহাপাপ যদি তওবা ছাড়া মারা যায়।",
                            citationBn = "সূরা লুকমান: ১৩; সূরা আন-নিসা: ৪৮"
                        ),
                        LessonSlide(
                            titleBn = "শিরকের প্রকারভেদ",
                            contentBn = "শিরক প্রধানত দুই প্রকার:\n১. শিরকে আকবার (বড় শিরক): যা ইসলাম থেকে বহিষ্কার করে (যেমন মূর্তিপূজা বা মৃত ব্যক্তির কাছে সন্তান/সাহায্য চাওয়া)।\n২. শিরকে আসগার (ছোট শিরক): যা নেক আমল নষ্ট করে (যেমন রিয়া বা মানুষকে দেখানোর উদ্দেশ্যে নামাজ সুন্দর করা)।",
                            keyTakeawayBn = "মানুষকে দেখানোর উদ্দেশ্যে ইবাদত করা ছোট শিরক (রিয়া)।",
                            citationBn = "মুসনাদে আহমাদ: ২৩৬৮০ (সহীহ); সহীহ মুসলিম: ১৩৩"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_1_2_1",
                            promptBn = "কোন পাপের ব্যাপারে আল্লাহ বলেছেন তওবা ছাড়া তিনি তা ক্ষমা করবেন না?",
                            options = listOf(
                                QuizOption("opt_1", "মিথ্যা বলা", false),
                                QuizOption("opt_2", "শিরক", true),
                                QuizOption("opt_3", "অলসতা", false),
                                QuizOption("opt_4", "অপব্যয়", false)
                            ),
                            explanationBn = "সূরা আন-নিসার ৪৮ আয়াতে স্পষ্টভাবে বলা হয়েছে আল্লাহ শিরকের পাপ ক্ষমা করবেন না, এ ছাড়া অন্য পাপ যাকে ইচ্ছা ক্ষমা করবেন।",
                            citationBn = "সূরা আন-নিসা: ৪৮"
                        ),
                        QuizQuestion(
                            id = "q_1_2_2",
                            promptBn = "মানুষকে দেখিয়ে প্রশংসা পাওয়ার জন্য ইবাদত করাকে কী বলা হয়?",
                            options = listOf(
                                QuizOption("opt_1", "রিয়া (ছোট শিরক)", true),
                                QuizOption("opt_2", "ইখলাস", false),
                                QuizOption("opt_3", "ইহসান", false)
                            ),
                            explanationBn = "রাসূলুল্লাহ (ﷺ) রিয়াকে ছোট শিরক হিসেবে সবচেয়ে বেশি ভয় করতেন।",
                            citationBn = "মুসনাদে আহমাদ: ২৩৬৮০"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_1_3_asmaul_husna",
                    unitId = "unit_1_aqeedah",
                    titleBn = "আল্লাহর সুন্দরতম নাম (আসমাউল হুসনা)",
                    orderIndex = 3,
                    nodeType = LessonNodeType.CHECKPOINT,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "আসমাউল হুসনার মর্যাদা",
                            arabicText = "وَلِلَّهِ الْأَسْمَاءُ الْحُسْنَىٰ فَادْعُوهُ بِهَا",
                            contentBn = "আল্লাহর জন্য রয়েছে সুন্দরতম নামসমূহ, সুতরাং তোমরা তাঁকে সেসব নামেই ডাকবে। আল্লাহর গুণবাচক নাম জানা ও সে অনুযায়ী জীবন গড়া জান্নাতের পথ।",
                            keyTakeawayBn = "আল্লাহর ৯৯টি নামের জ্ঞান ও সে অনুযায়ী বিশ্বাস জান্নাত লাভের মাধ্যম।",
                            citationBn = "সূরা আল-আ'রাফ: ১৮০; সহীহ বুখারী: ২৭৩৬"
                        ),
                        LessonSlide(
                            titleBn = "কয়েকটি প্রধান নাম ও তাৎপর্য",
                            contentBn = "১. আর-রাহমান: পরম দয়ালু যার রহমত সমগ্র সৃষ্টির জন্য।\n২. আর-রাহীম: পরম করুণাময় যাঁর বিশেষ রহমত শুধুমাত্র মুমিনদের জন্য।\n৩. আল-মালিক: সার্বভৌম অধিপতি ও প্রকৃত বাদশাহ।\n৪. আল-ক্বুদ্দূস: সমস্ত ত্রুটি-বিচ্যুতি থেকে সম্পূর্ণ নিষ্কলুষ ও পবিত্র।",
                            keyTakeawayBn = "দোয়া করার সময় আল্লাহর উপযুক্ত নামের ওসীলা নিয়ে প্রার্থনা করা সুন্নাত।",
                            citationBn = "সহীহ মুসলিম: ২৬৭৭"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_1_3_1",
                            promptBn = "'আর-রাহমান' ও 'আর-রাহীম' নাম দুটির মধ্যে প্রধান পার্থক্য কী?",
                            options = listOf(
                                QuizOption("opt_1", "কোনো পার্থক্য নেই", false),
                                QuizOption("opt_2", "রহমান সবার জন্য সাধারণ, রাহীম মুমিনদের জন্য বিশেষ দয়া", true),
                                QuizOption("opt_3", "রহমান ফেরেশতাদের জন্য", false)
                            ),
                            explanationBn = "ইমাম ইবনুল কাইয়্যিম (রহ.) উল্লেখ করেছেন, আর-রাহমান হলো আল্লাহর সত্ত্বাগত গুণ যা সকল সৃষ্টির ওপর বিস্তৃত, আর-রাহীম হলো কর্মগত দয়া যা মুমিনদের জন্য পরকালে নির্দিষ্ট।",
                            citationBn = "তাফসীরে ইবনে কাসীর: সূরা ফাতিহা"
                        )
                    )
                )
            )
        ),

        // Unit 2: তাহরাত ও সালাত (Purity & Prayer)
        AcademyUnit(
            id = "unit_2_salah",
            titleBn = "ইউনিট ২: তাহরাত ও সালাত",
            subtitleBn = "ওযুর ফরজ-সুন্নাত, নামাজের রুকন ও সাজদাহ সাহু",
            orderIndex = 2,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_2_1_wudu",
                    unitId = "unit_2_salah",
                    titleBn = "ওযুর সুন্নাত ও ফরজ বিধান",
                    orderIndex = 1,
                    nodeType = LessonNodeType.LESSON,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "ওযুর ৪টি ফরজ",
                            arabicText = "يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ",
                            contentBn = "কুরআনের নির্দেশ অনুযায়ী ওযুর ৪টি অঙ্গ ধৌত করা ফরজ:\n১. সমস্ত মুখমণ্ডল একবার ধোয়া।\n২. দুই হাত কনুইসহ ধোয়া।\n৩. মাথার চারভাগের একভাগ (বা পুরো মাথা) মাসেহ করা।\n৪. দুই পা টাখনু বা গিরাসহ ধোয়া।",
                            keyTakeawayBn = "এই ৪টি অংশের কোনো একটি চুল পরিমাণ শুকনা থাকলে ওযু হবে না।",
                            citationBn = "সূরা আল-মায়িদাহ: ৬; সহীহ মুসলিম: ২২৬"
                        ),
                        LessonSlide(
                            titleBn = "ওযুর গুরুত্বপূর্ণ সুন্নাতসমূহ",
                            contentBn = "বিসমিল্লাহ বলে শুরু করা, মেসওয়াক করা, কব্জি পর্যন্ত হাত ধোয়া, কুলি করা ও নাকে পানি দিয়ে পরিষ্কার করা, সমস্ত মাথা মাসেহ করা, এবং অঙ্গগুলো ৩ বার করে ধোয়া।",
                            keyTakeawayBn = "সুন্নাত মেনে ওযু করলে গুনাহ মাফ হয় এবং সালাতের একাগ্রতা বৃদ্ধি পায়।",
                            citationBn = "সহীহ বুখারী: ১৫৯, ১৬০"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_2_1_1",
                            promptBn = "পবিত্র কুরআনে উল্লেখিত ওযুর ফরজ কয়টি?",
                            options = listOf(
                                QuizOption("opt_1", "৩টি", false),
                                QuizOption("opt_2", "৪টি", true),
                                QuizOption("opt_3", "৫টি", false),
                                QuizOption("opt_4", "৭টি", false)
                            ),
                            explanationBn = "সূরা মায়িদাহর ৬ নম্বর আয়াতে ওযুর চারটি মৌলিক অঙ্গ ধোয়ার নির্দেশ দেওয়া হয়েছে।",
                            citationBn = "সূরা আল-মায়িদাহ: ৬"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_2_2_salah_pillars",
                    unitId = "unit_2_salah",
                    titleBn = "সালাতের রুকন ও ওয়াজিবাত",
                    orderIndex = 2,
                    nodeType = LessonNodeType.LESSON,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "সালাতের রুকন (স্তম্ভ)",
                            arabicText = "صَلُّوا كَمَا رَأَيْتُمُونِي أُصَلِّي",
                            contentBn = "রুকন হলো নামাজের অভ্যন্তরীণ অপরিহার্য অংশ। যেমন: তাকবীরে তাহরীমা, দাঁড়িয়ে কিরাত পড়া, রুকু করা, কওমা (রুকু থেকে সোজা হয়ে দাঁড়ানো), সিজদা করা এবং শেষ বৈঠক। কোনো রুকন ভুলবশত বাদ গেলেও নামাজ হয় না, পুনরায় তা আদায় করতে হয়।",
                            keyTakeawayBn = "রুকন ছুটে গেলে শুধু সাহু সিজদা দিলে নামাজ পূর্ণ হয় না, রুকন আদায় বাধ্যতামূলক।",
                            citationBn = "সহীহ বুখারী: ৬৩১, ৭৫৭"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_2_2_1",
                            promptBn = "কোনটি সালাতের রুকন যা বাদ গেলে নামাজ বাতিল হয়ে যায়?",
                            options = listOf(
                                QuizOption("opt_1", "সূরা ফাতিহা ও রুকু করা", true),
                                QuizOption("opt_2", "হাত বাঁধা", false),
                                QuizOption("opt_3", "সানা পাঠ করা", false)
                            ),
                            explanationBn = "রুকু, সিজদা ও কিরাত নামাজের অবিচ্ছেদ্য রুকন।",
                            citationBn = "সহীহ বুখারী: ৭৫৭"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_2_3_sajda_sahu",
                    unitId = "unit_2_salah",
                    titleBn = "সাজদাহ সাহুর নিয়ম ও ভুল সংশোধন",
                    orderIndex = 3,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "সাজদাহ সাহু কখন আবশ্যক?",
                            contentBn = "নামাজের কোনো ওয়াজিব ভুলে ছুটে গেলে, কোনো রুকন বিলম্বে আদায় করলে বা রাকাত সংখ্যায় সন্দেহ হলে সাজদাহ সাহু দিতে হয়। শেষ বৈঠকে তাশাহহুদ পড়ে ডানে সালাম ফিরিয়ে দুইটি সিজদা দিয়ে পুনরায় তাশাহহুদ, দরুদ ও দোয়া মাছুরা পড়ে সালাম ফিরাতে হয়।",
                            keyTakeawayBn = "সাজদাহ সাহু হলো নামাজের অনিচ্ছাকৃত ভুলের সহজ ক্ষতিপূরণ ব্যবস্থা।",
                            citationBn = "সহীহ বুখারী: ৪০১, ৪০২; সহীহ মুসলিম: ৫৭১"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_2_3_1",
                            promptBn = "নামাজের ৩ নাকি ৪ রাকাত হয়েছে—এ বিষয়ে সন্দেহ হলে কী করবেন?",
                            options = listOf(
                                QuizOption("opt_1", "নামাজ ভেঙে নতুন করে শুরু করবেন", false),
                                QuizOption("opt_2", "কম সংখ্যাকে নিশ্চিত ধরে (৩ রাকাত) চতুর্থ রাকাত পড়ে সাজদাহ সাহু দেবেন", true),
                                QuizOption("opt_3", "অতিরিক্ত রাকাত না পড়েই সালাম ফিরিয়ে নেবেন", false)
                            ),
                            explanationBn = "রাসূলুল্লাহ (ﷺ) নির্দেশ দিয়েছেন সন্দেহ দূর করে নিশ্চিত সর্বনিম্ন সংখ্যার ওপর ভিত্তি করে নামাজ পূর্ণ করতে এবং দুটি সিজদা সাহু দিতে।",
                            citationBn = "সহীহ মুসলিম: ৫৭১"
                        )
                    )
                )
            )
        ),

        // Unit 3: কুরআন ও তাজবীদ বেসিক (Quran & Tajweed)
        AcademyUnit(
            id = "unit_3_tajweed",
            titleBn = "ইউনিট ৩: কুরআন ও তাজবীদ বেসিক",
            subtitleBn = "নুন সাকিন, তানভীন ও মাখরাজের মৌলিক নিয়ম",
            orderIndex = 3,
            lessons = listOf(
                AcademyLesson(
                    id = "lesson_3_1_noon_sakin",
                    unitId = "unit_3_tajweed",
                    titleBn = "নুন সাকিন ও তানভীনের ৪ নিয়ম",
                    orderIndex = 1,
                    nodeType = LessonNodeType.START,
                    xpReward = 20,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "নুন সাকিন ও তানভীনের নিয়ম",
                            contentBn = "কুরআন বিশুদ্ধভাবে পড়ার জন্য নুন সাকিন (نْ) ও তানভীনের (ً ٍ ٌ) ৪টি নিয়ম জানা আবশ্যক:\n১. ইযহার (স্পষ্ট করে পড়া): কণ্ঠনালীর ৬ হরফ (ء هـ ع ح غ خ) আসলে গুন্নাহ ছাড়া পড়া।\n২. ইদগাম (মিলিয়ে পড়া): ي ر م ل و ن আসলে মিলিয়ে পড়া।\n৩. ইকলাব (পরিবর্তন করা): ب আসলে মীম (م) দ্বারা পরিবর্তন করে গুন্নাহসহ পড়া।\n৪. ইখফা (লুকিয়ে গুন্নাহ করা): বাকি ১৫ হরফে নাকের বাঁশিতে লুকিয়ে গুন্নাহ করা।",
                            keyTakeawayBn = "তাজবীদের এই ৪টি নিয়ম বিশুদ্ধ তিলাওয়াতের চাবিকাঠি।",
                            citationBn = "আল-জাযারিয়্যাহ (তাজবীদ শাস্ত্রের মূল গ্রন্থ)"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_3_1_1",
                            promptBn = "নুন সাকিন বা তানভীনের পর 'বা' (ب) আসলে কী করতে হয়?",
                            options = listOf(
                                QuizOption("opt_1", "ইযহার (স্পষ্ট)", false),
                                QuizOption("opt_2", "ইকলাব (মীম দিয়ে পরিবর্তন করে গুন্নাহ)", true),
                                QuizOption("opt_3", "ইদগাম (মিলিয়ে পড়া)", false)
                            ),
                            explanationBn = "নুন সাকিন বা তানভীনের পর 'বা' আসলে ইকলাব হয়, অর্থাৎ নুনকে মীমে রূপান্তরিত করে গুন্নাহসহ পড়তে হয়। যেমন: مِنْ بَعْدِ (মিম-বা'দি)।",
                            citationBn = "মুকাদ্দিমাতুল জাযারিয়্যাহ"
                        )
                    )
                ),
                AcademyLesson(
                    id = "lesson_3_2_makhraj",
                    unitId = "unit_3_tajweed",
                    titleBn = "মাখরাজ ও তিলাওয়াতের আদব",
                    orderIndex = 2,
                    nodeType = LessonNodeType.MILESTONE,
                    xpReward = 25,
                    slides = listOf(
                        LessonSlide(
                            titleBn = "মাখরাজ পরিচিতি",
                            arabicText = "وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا",
                            contentBn = "আরবি হরফ উচ্চারণের স্থানকে মাখরাজ বলে। মোট ১৭টি প্রধান মাখরাজ রয়েছে। কণ্ঠনালী, জিহ্বা, ঠোঁট, নাকের বাঁশি ও মুখের খালি জায়গা থেকে আরবি হরফ উচ্চারিত হয়।",
                            keyTakeawayBn = "ধীরস্থির ও বিশুদ্ধ উচ্চারণে কুরআন পড়া আল্লাহর নির্দেশ।",
                            citationBn = "সূরা আল-মুযযাম্মিল: ৪; সহীহ বুখারী: ৫০২৭"
                        )
                    ),
                    quizQuestions = listOf(
                        QuizQuestion(
                            id = "q_3_2_1",
                            promptBn = "পবিত্র কুরআন তিলাওয়াত করার নির্দেশ সম্পর্কে মহান আল্লাহ কী বলেছেন?",
                            options = listOf(
                                QuizOption("opt_1", "যত দ্রুত সম্ভব পড়তে", false),
                                QuizOption("opt_2", "ধীরস্থিরভাবে বিশুদ্ধ উচ্চারণে তারতীলের সাথে পড়তে", true),
                                QuizOption("opt_3", "শব্দ না করে পড়তে", false)
                            ),
                            explanationBn = "সূরা আল-মুযযাম্মিলের ৪ নম্বর আয়াতে আল্লাহ স্পষ্টভাবে 'তারতীলের সাথে' অর্থাৎ ধীরস্থিরভাবে উচ্চারণের হক আদায় করে তিলাওয়াত করতে বলেছেন।",
                            citationBn = "সূরা আল-মুযযাম্মিল: ৪"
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

