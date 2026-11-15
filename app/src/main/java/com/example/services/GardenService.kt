package com.example.services

import com.example.data.AfterPrayerAmalLogEntity
import com.example.data.DeedEntity
import com.example.data.DhikrEntity
import com.example.data.FocusSessionEntity
import com.example.data.GardenActivityEntity
import com.example.data.GardenPlantEntity
import com.example.data.GoalEntity
import com.example.data.HabitLogEntity
import com.example.data.MorningEveningAdhkarLogEntity
import com.example.data.PrayerRecordEntity
import com.example.data.QuranHistoryEntity
import com.example.data.RoutineLogEntity
import com.example.data.SavingsDepositEntity
import com.example.data.SunnahRecordEntity
import com.example.data.TasbihSessionEntity
import com.example.data.TaskEntity

enum class GardenType(val id: String, val titleBn: String) {
    JANNAH("JANNAH", "জান্নাতের বাগান"),
    LIFE("LIFE", "জীবনের বাগান")
}

enum class GrowthStage(
    val id: String,
    val labelBn: String,
    val descriptionBn: String,
    val visualTier: Int
) {
    DORMANT("DORMANT", "প্রস্তুত চারাভূমি", "এখনও কোনো কার্যক্রম নথিভুক্ত হয়নি", 0),
    SEED("SEED", "বীজ স্তর", "প্রথম পদক্ষেপ রোপিত হয়েছে", 1),
    SPROUT("SPROUT", "চারা স্তর", "ছোট সবুজ কুঁড়ি মেলে ধরছে", 2),
    GROWING("GROWING", "বর্ধনশীল স্তর", "নিয়মিত যত্নে শাখা-প্রশাখা বাড়ছে", 3),
    MATURE("MATURE", "পরিপূর্ণ বৃক্ষ", "ধারাবাহিক প্রচেষ্টার পূর্ণ রূপ", 4),
    FLOWERING("FLOWERING", "পুষ্পিত স্তর", "ধারাবাহিকতার স্নিগ্ধ মুকুল ও ফুল", 5),
    FRUITFUL("FRUITFUL", "ফলবান বৃক্ষ", "মিষ্টি ও সুস্বাদু ফলের প্রাচুর্য", 6),
    LUSH_ORCHARD("LUSH_ORCHARD", "সমৃদ্ধ কানন", "দীর্ঘদিনের নিরবচ্ছিন্ন সাধনা ও স্নিগ্ধ ছায়া", 7),
    ETERNAL_BLOSSOM("ETERNAL_BLOSSOM", "চিরসবুজ বাগান", "অনন্য ধারাবাহিকতা ও শ্রেষ্ঠত্বের স্তর", 8);

    companion object {
        fun fromId(id: String): GrowthStage =
            entries.find { it.id == id } ?: SEED
    }
}

enum class PlantVisualType(val id: String) {
    // Jannah Garden symbolic species
    DATE_PALM("DATE_PALM"),
    PARADISE_EVERGREEN("PARADISE_EVERGREEN"),
    PARADISE_OLIVE("PARADISE_OLIVE"),
    PARADISE_POMEGRANATE("PARADISE_POMEGRANATE"),
    PARADISE_FIG("PARADISE_FIG"),

    // Life Growth Garden symbolic species
    QURAN_CEDAR("QURAN_CEDAR"),
    PRAYER_OAK("PRAYER_OAK"),
    ADHKAR_JASMINE("ADHKAR_JASMINE"),
    HABIT_BAMBOO("HABIT_BAMBOO"),
    CHARITY_ROSE("CHARITY_ROSE"),
    PLANNING_CYPRESS("PLANNING_CYPRESS"),
    GOAL_TREE("GOAL_TREE"),
    STUDY_FERN("STUDY_FERN"),
    FOCUS_LOTUS("FOCUS_LOTUS");

    companion object {
        fun fromId(id: String): PlantVisualType =
            entries.find { it.id == id } ?: PARADISE_EVERGREEN
    }
}

/**
 * Verified authentic Jannah dhikr archetype.
 * Only narrations explicitly mentioning planting a tree / date-palm in Paradise are included here.
 */
data class JannahDhikrArchetype(
    val plantId: String,
    val relatedDhikrId: String,
    val plantTitleBn: String,
    val plantSubtitleBn: String,
    val visualType: PlantVisualType,
    val arabicText: String,
    val pronunciationBn: String,
    val meaningBn: String,
    val establishedCountNoteBn: String,
    val referenceBn: String,
    val hadithGradingBn: String,
    val scholarlyNotesBn: String
)

data class JannahPlantDisplayState(
    val archetype: JannahDhikrArchetype,
    val recordedCount: Int,
    val stage: GrowthStage,
    val isPlanted: Boolean,
    val lastUpdatedAt: Long?,
    val recentActivities: List<GardenActivityEntity>
)

data class LifeGrowthPlantState(
    val plantId: String,
    val categoryKey: String,
    val titleBn: String,
    val subtitleBn: String,
    val visualType: PlantVisualType,
    val activityCount: Int,
    val stage: GrowthStage,
    val isModuleImplemented: Boolean,
    val pendingMessageBn: String? = null,
    val targetTabIndex: Int,
    val targetSubTabIndex: Int = 0,
    val recentDetailBn: String
)

object JannahGardenService {

    const val JANNAH_DISCLAIMER_BN =
        "এই বাগানটি নির্দিষ্ট প্রামাণ্য জিকিরের কথা স্মরণ করানোর একটি প্রতীকী উপস্থাপনা। এটি জান্নাতের বাস্তব অবস্থা বা আমল কবুল হওয়ার হিসাব নয়।"

    const val GARDEN_GENTLE_REMINDER_BN =
        "আজকের ছোট্ট ভালো কাজটি কি সম্পন্ন হয়েছে?"

    val verifiedArchetypes: List<JannahDhikrArchetype> = listOf(
        JannahDhikrArchetype(
            plantId = "jannah_plant_palm_azim",
            relatedDhikrId = "jannah_dhikr_subhanallah_azim",
            plantTitleBn = "প্রতীকী খেজুর বৃক্ষ",
            plantSubtitleBn = "সুবহানাল্লাহিল আজীম ওয়া বিহামদিহী",
            visualType = PlantVisualType.DATE_PALM,
            arabicText = "سُبْحَانَ اللَّهِ الْعَظِيمِ وَبِحَمْدِهِ",
            pronunciationBn = "সুবহানাল্লাহিল আজীম ওয়া বিহামদিহী",
            meaningBn = "মহা-মহিমাময় আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি।",
            establishedCountNoteBn = "হাদিসে নির্দিষ্ট বড় সংখ্যা বেঁধে দেওয়া হয়নি; প্রতিবার পাঠেই এই ফজিলতের উল্লেখ রয়েছে।",
            referenceBn = "জামে আত-তিরমিযী, হাদিস: ৩৪৬৪ ও ৩৪৬৫; সহীহ ইবনে হিব্বান: ৮২৬; আল-হাকিম: ১৮৪৩",
            hadithGradingBn = "সহীহ (শাইখ আলবানী — সিলসিলা সহীহাহ: ৬৪, সহীহুল জামে: ৬৪৩২); ইমাম তিরমিযী ৩৪৬৪-কে 'হাসান সহীহ গরীব' বলেছেন।",
            scholarlyNotesBn = "নোট: তিরমিযী ৩৪৬৫-এর একক সনদ নিয়ে আলোচনা থাকলেও ৩৪৬৪-সহ একাধিক সমর্থনকারী সনদে বর্ণনাটি সহীহ হিসেবে প্রমাণিত।"
        ),
        JannahDhikrArchetype(
            plantId = "jannah_plant_subhanallah",
            relatedDhikrId = "jannah_dhikr_subhanallah",
            plantTitleBn = "তাসবীহ বৃক্ষ (সুবহানাল্লাহ)",
            plantSubtitleBn = "গিরাসুল জান্নাহ (বাকিয়াতুস সালিহাত)",
            visualType = PlantVisualType.PARADISE_EVERGREEN,
            arabicText = "سُبْحَانَ اللَّهِ",
            pronunciationBn = "সুবহানাল্লাহ",
            meaningBn = "আল্লাহ সকল ত্রুটি থেকে মহা-পবিত্র।",
            establishedCountNoteBn = "প্রতিটি বাক্যে একটি বৃক্ষ রোপিত হওয়ার সুসংবাদ এসেছে (হাদিসে কোনো বিশেষ সংখ্যা নির্ধারিত নেই)।",
            referenceBn = "সুনান ইবনে মাজাহ, হাদিস: ৩৮০৭; জামে আত-তিরমিযী, হাদিস: ৩৪৬২",
            hadithGradingBn = "সহীহ (শাইখ আলবানী — সহীহ ইবনে মাজাহ: ৩০৮৪, সহীহুত তারগীব: ১৫৪৯, সিলসিলা সহীহাহ: ১০৫)।",
            scholarlyNotesBn = "মতপার্থক্য ও বিশ্লেষণ: তিরমিযী ৩৪৬২ ও ইবনে মাজাহ ৩৮০৭-এর একক সনদে কোনো কোনো রাবি নিয়ে দারুসসালামসহ কিছু গবেষক মন্তব্য করলেও একাধিক শক্তিশালী সমর্থনকারী সনদের (শাহেদ) কারণে শাইখ আলবানী (রহ.) একে সহীহ ও সুপ্রতিষ্ঠিত সাব্যস্ত করেছেন।"
        ),
        JannahDhikrArchetype(
            plantId = "jannah_plant_alhamdulillah",
            relatedDhikrId = "jannah_dhikr_alhamdulillah",
            plantTitleBn = "তাহমীদ বৃক্ষ (আলহামদুলিল্লাহ)",
            plantSubtitleBn = "গিরাসুল জান্নাহ (কৃতজ্ঞতার জিকির)",
            visualType = PlantVisualType.PARADISE_OLIVE,
            arabicText = "الْحَمْدُ لِلَّهِ",
            pronunciationBn = "আলহামদুলিল্লাহ",
            meaningBn = "সকল প্রশংসা ও কৃতজ্ঞতা কেবল আল্লাহর জন্য।",
            establishedCountNoteBn = "প্রতিটি বাক্যে একটি বৃক্ষ রোপিত হওয়ার সুসংবাদ এসেছে।",
            referenceBn = "সুনান ইবনে মাজাহ, হাদিস: ৩৮০৭; জামে আত-তিরমিযী, হাদিস: ৩৪৬২",
            hadithGradingBn = "সহীহ (একাধিক সমর্থনকারী সনদে শাইখ আলবানী কর্তৃক সত্যায়িত — সহীহ ইবনে মাজাহ: ৩০৮৪)।",
            scholarlyNotesBn = "ইবনে মাজাহ ৩৮০৭ ও তিরমিযী ৩৪৬২-এর চারটি বাক্যের প্রতিটির জন্য আলাদাভাবে এই ফজিলতের উল্লেখ রয়েছে; একক সনদের রাবি সংক্রান্ত আলোচনা সমর্থনকারী সূত্রে উত্তীর্ণ।"
        ),
        JannahDhikrArchetype(
            plantId = "jannah_plant_lailaha_illallah",
            relatedDhikrId = "jannah_dhikr_lailaha_illallah",
            plantTitleBn = "তাওহীদ বৃক্ষ (লা ইলাহা ইল্লাল্লাহ)",
            plantSubtitleBn = "গিরাসুল জান্নাহ (তাওহীদের সাক্ষ্য)",
            visualType = PlantVisualType.PARADISE_POMEGRANATE,
            arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ",
            pronunciationBn = "লা ইলাহা ইল্লাল্লাহ",
            meaningBn = "আল্লাহ ছাড়া সত্য কোনো উপাস্য নেই।",
            establishedCountNoteBn = "প্রতিটি বাক্যে একটি বৃক্ষ রোপিত হওয়ার সুসংবাদ এসেছে।",
            referenceBn = "সুনান ইবনে মাজাহ, হাদিস: ৩৮০৭; জামে আত-তিরমিযী, হাদিস: ৩৪৬২",
            hadithGradingBn = "সহীহ (শাইখ আলবানী — সিলসিলা সহীহাহ: ১০৫, সহীহ ইবনে মাজাহ: ৩০৮৪)।",
            scholarlyNotesBn = "হযরত আবু হুরায়রা (রা.) ও আব্দুল্লাহ ইবনে মাসউদ (রা.)-এর সূত্রে বর্ণিত; একাধিক সনদের সমষ্টিতে গ্রহণযোগ্য ও সহীহ।"
        ),
        JannahDhikrArchetype(
            plantId = "jannah_plant_allahu_akbar",
            relatedDhikrId = "jannah_dhikr_allahu_akbar",
            plantTitleBn = "তাকবীর বৃক্ষ (আল্লাহু আকবার)",
            plantSubtitleBn = "গিরাসুল জান্নাহ (আল্লাহর মহত্ত্ব ঘোষণা)",
            visualType = PlantVisualType.PARADISE_FIG,
            arabicText = "اللَّهُ أَكْبَرُ",
            pronunciationBn = "আল্লাহু আকবার",
            meaningBn = "আল্লাহ সর্বশ্রেষ্ঠ ও মহান।",
            establishedCountNoteBn = "প্রতিটি বাক্যে একটি বৃক্ষ রোপিত হওয়ার সুসংবাদ এসেছে।",
            referenceBn = "সুনান ইবনে মাজাহ, হাদিস: ৩৮০৭; জামে আত-তিরমিযী, হাদিস: ৩৪৬২",
            hadithGradingBn = "সহীহ (শাইখ আলবানী — সহীহ ইবনে মাজাহ: ৩০৮৪, সহীহুল জামে: ২৬১৩)।",
            scholarlyNotesBn = "একক সনদ নিয়ে কোনো কোনো গবেষকের মন্তব্য থাকলেও সমর্থনকারী সনদের ভিত্তিতে মূল বর্ণনাটি সহীহ।"
        )
    )

    val verifiedDhikrIds: Set<String> = verifiedArchetypes.map { it.relatedDhikrId }.toSet()

    fun findArchetypeByDhikrId(dhikrId: String?): JannahDhikrArchetype? {
        if (dhikrId.isNullOrBlank()) return null
        return verifiedArchetypes.firstOrNull { it.relatedDhikrId == dhikrId }
    }

    fun findArchetypeByPlantId(plantId: String?): JannahDhikrArchetype? {
        if (plantId.isNullOrBlank()) return null
        return verifiedArchetypes.firstOrNull { it.plantId == plantId }
    }

    /**
     * Explicit strict gate: ONLY verified Jannah-linked dhikr IDs can contribute to Jannah Garden.
     * Generic tasbih counters, custom dhikrs, Quran, prayer logs, or habits MUST return false.
     */
    fun isEligibleDhikrId(dhikrId: String?): Boolean =
        !dhikrId.isNullOrBlank() && dhikrId in verifiedDhikrIds

    fun calculateSymbolicStage(recordedCount: Int): GrowthStage = when {
        recordedCount <= 0 -> GrowthStage.DORMANT
        recordedCount <= 2 -> GrowthStage.SEED
        recordedCount <= 9 -> GrowthStage.SPROUT
        recordedCount <= 32 -> GrowthStage.GROWING
        recordedCount <= 150 -> GrowthStage.MATURE
        recordedCount <= 350 -> GrowthStage.FLOWERING
        recordedCount <= 750 -> GrowthStage.FRUITFUL
        recordedCount <= 1500 -> GrowthStage.LUSH_ORCHARD
        else -> GrowthStage.ETERNAL_BLOSSOM
    }

    fun buildJannahPlantStates(
        persistedPlants: List<GardenPlantEntity>,
        activities: List<GardenActivityEntity>
    ): List<JannahPlantDisplayState> {
        val plantsByDhikr = persistedPlants
            .filter { it.gardenType == GardenType.JANNAH.id && !it.relatedDhikrId.isNullOrBlank() }
            .associateBy { it.relatedDhikrId!! }

        val activitiesByCategory = activities
            .filter { it.gardenType == GardenType.JANNAH.id }
            .groupBy { it.category }

        return verifiedArchetypes.map { archetype ->
            val persisted = plantsByDhikr[archetype.relatedDhikrId]
            val catActivities = (activitiesByCategory[archetype.plantId] ?: emptyList())
                .sortedByDescending { it.createdAt }
            val activitySum = catActivities.sumOf { it.activityCount }
            val count = maxOf(persisted?.totalActionsCount ?: 0, activitySum)
            JannahPlantDisplayState(
                archetype = archetype,
                recordedCount = count,
                stage = calculateSymbolicStage(count),
                isPlanted = count > 0,
                lastUpdatedAt = persisted?.updatedAt ?: catActivities.firstOrNull()?.createdAt,
                recentActivities = catActivities.take(10)
            )
        }
    }
}

object LifeGrowthService {

    const val LIFE_GROWTH_DISCLAIMER_BN =
        "এটি আপনার দৈনন্দিন ভালো অভ্যাস ও আত্মউন্নয়নের প্রতীকী প্রতিফলন মাত্র। কোনো দিন বাদ পড়লে আপনার অর্জিত কোনো গাছ নষ্ট হয় না।"

    fun calculateStage(count: Int): GrowthStage = when {
        count <= 0 -> GrowthStage.DORMANT
        count <= 2 -> GrowthStage.SEED
        count <= 6 -> GrowthStage.SPROUT
        count <= 14 -> GrowthStage.GROWING
        count <= 35 -> GrowthStage.MATURE
        count <= 75 -> GrowthStage.FLOWERING
        count <= 150 -> GrowthStage.FRUITFUL
        count <= 300 -> GrowthStage.LUSH_ORCHARD
        else -> GrowthStage.ETERNAL_BLOSSOM
    }

    fun buildLifeGrowthStates(
        quranHistory: List<QuranHistoryEntity>,
        prayerRecords: List<PrayerRecordEntity>,
        sunnahRecords: List<SunnahRecordEntity>,
        morningEveningAdhkarLogs: List<MorningEveningAdhkarLogEntity>,
        afterPrayerAmalLogs: List<AfterPrayerAmalLogEntity>,
        tasbihSessions: List<TasbihSessionEntity>,
        habitLogs: List<HabitLogEntity>,
        savingsDeposits: List<SavingsDepositEntity>,
        deeds: List<DeedEntity>,
        routineLogs: List<RoutineLogEntity>,
        tasks: List<TaskEntity>,
        goals: List<GoalEntity>,
        persistedPlants: List<GardenPlantEntity>,
        focusSessions: List<FocusSessionEntity> = emptyList()
    ): List<LifeGrowthPlantState> {
        val persistedByCategory = persistedPlants
            .filter { it.gardenType == GardenType.LIFE.id }
            .associateBy { it.category }

        fun resolvedStage(category: String, currentCount: Int): GrowthStage {
            val computed = calculateStage(currentCount)
            val saved = persistedByCategory[category]?.let { GrowthStage.fromId(it.growthStage) }
            // Non-punitive: never shrink below persisted stage if currentCount > 0; if 0 real activities, never fake growth
            return if (currentCount <= 0) {
                GrowthStage.DORMANT
            } else if (saved != null && saved.visualTier > computed.visualTier) {
                saved
            } else {
                computed
            }
        }

        val quranCount = quranHistory.size
        val completedPrayers = prayerRecords.count { it.status == "COMPLETED" }
        val completedSunnah = sunnahRecords.count { it.completed }
        val prayerCount = completedPrayers + completedSunnah

        val adhkarCount = morningEveningAdhkarLogs.count { it.completed } +
            afterPrayerAmalLogs.count { it.completed } +
            tasbihSessions.size

        val habitCount = habitLogs.count { it.count > 0 }
        val charityCount = savingsDeposits.size + deeds.count { it.type == "good" }
        val studyDoneCount = tasks.count {
            it.done && (it.category.contains("শিক্ষা") || it.category.contains("পড়া"))
        } + goals.count {
            it.done && (it.category.contains("শিক্ষা") || it.category.contains("পড়া"))
        }
        val planningCount = routineLogs.count { it.completed } +
            tasks.count { it.done && !it.category.contains("শিক্ষা") && !it.category.contains("পড়া") }
        val goalsCount = goals.count { it.done }

        val completedFocus = focusSessions.filter { it.status == FocusSessionStatus.COMPLETED }
        val focusCount = completedFocus.size
        val focusMinutes = completedFocus.sumOf { it.actualDurationSeconds.coerceAtLeast(0) } / 60

        return listOf(
            LifeGrowthPlantState(
                plantId = "life_plant_quran",
                categoryKey = "QURAN",
                titleBn = "কুরআন তিলাওয়াত চারা",
                subtitleBn = "দৈনিক কুরআন পাঠ ও তিলাওয়াত",
                visualType = PlantVisualType.QURAN_CEDAR,
                activityCount = quranCount,
                stage = resolvedStage("QURAN", quranCount),
                isModuleImplemented = true,
                targetTabIndex = 2,
                targetSubTabIndex = 1,
                recentDetailBn = if (quranCount > 0) "নথিভুক্ত তিলাওয়াত সেশন: $quranCount বার" else "প্রথম সূরা পাঠ শুরু করুন"
            ),
            LifeGrowthPlantState(
                plantId = "life_plant_prayer",
                categoryKey = "PRAYER",
                titleBn = "সালাত ও নিয়মানুবর্তিতা",
                subtitleBn = "ফরজ ও সুন্নাহ নামাজের ধারাবাহিকতা",
                visualType = PlantVisualType.PRAYER_OAK,
                activityCount = prayerCount,
                stage = resolvedStage("PRAYER", prayerCount),
                isModuleImplemented = true,
                targetTabIndex = 2,
                targetSubTabIndex = 0,
                recentDetailBn = if (prayerCount > 0) "আদায় করা ফরজ: $completedPrayers, সুন্নাহ: $completedSunnah" else "নামাজ ট্র্যাকারে প্রথম ওয়াক্ত রেকর্ড করুন"
            ),
            LifeGrowthPlantState(
                plantId = "life_plant_adhkar",
                categoryKey = "ADHKAR",
                titleBn = "জিকির ও দোয়া লতা",
                subtitleBn = "সকাল-সন্ধ্যা ও নামাজোত্তর আমল",
                visualType = PlantVisualType.ADHKAR_JASMINE,
                activityCount = adhkarCount,
                stage = resolvedStage("ADHKAR", adhkarCount),
                isModuleImplemented = true,
                targetTabIndex = 2,
                targetSubTabIndex = 3,
                recentDetailBn = if (adhkarCount > 0) "সম্পন্ন জিকির ও আমল: $adhkarCount বার" else "সকাল-সন্ধ্যার জিকির বা তাসবীহ শুরু করুন"
            ),
            LifeGrowthPlantState(
                plantId = "life_plant_habit",
                categoryKey = "HABITS",
                titleBn = "সুন্দর অভ্যাস চারা",
                subtitleBn = "দৈনন্দিন ভালো অভ্যাসের চর্চা",
                visualType = PlantVisualType.HABIT_BAMBOO,
                activityCount = habitCount,
                stage = resolvedStage("HABITS", habitCount),
                isModuleImplemented = true,
                targetTabIndex = 2,
                targetSubTabIndex = 2,
                recentDetailBn = if (habitCount > 0) "অভ্যাস লগ: $habitCount বার" else "যেকোনো একটি ভালো অভ্যাস সম্পন্ন করুন"
            ),
            LifeGrowthPlantState(
                plantId = "life_plant_charity",
                categoryKey = "CHARITY",
                titleBn = "সদকা ও পরোপকার",
                subtitleBn = "গোপন সদকা ও উত্তম আচরণ",
                visualType = PlantVisualType.CHARITY_ROSE,
                activityCount = charityCount,
                stage = resolvedStage("CHARITY", charityCount),
                isModuleImplemented = true,
                targetTabIndex = 2,
                targetSubTabIndex = 4,
                recentDetailBn = if (charityCount > 0) "সঞ্চয় ও ভালো কাজ: $charityCount টি" else "সদকা সঞ্চয় বা ভালো কাজ যুক্ত করুন"
            ),
            LifeGrowthPlantState(
                plantId = "life_plant_planning",
                categoryKey = "PLANNING",
                titleBn = "দৈনিক পরিকল্পনা ও রুটিন",
                subtitleBn = "সময়ের সঠিক ব্যবহার ও সুশৃঙ্খল রুটিন",
                visualType = PlantVisualType.PLANNING_CYPRESS,
                activityCount = planningCount,
                stage = resolvedStage("PLANNING", planningCount),
                isModuleImplemented = true,
                targetTabIndex = 1,
                targetSubTabIndex = 0,
                recentDetailBn = if (planningCount > 0) "সম্পন্ন রুটিন ও কাজ: $planningCount টি" else "দৈনিক রুটিন বা কাজ সম্পন্ন করুন"
            ),
            LifeGrowthPlantState(
                plantId = "life_plant_study",
                categoryKey = "STUDY",
                titleBn = "জ্ঞান ও শিক্ষা বৃক্ষ",
                subtitleBn = "পড়াশোনা ও দক্ষতা অর্জন",
                visualType = PlantVisualType.STUDY_FERN,
                activityCount = studyDoneCount,
                stage = resolvedStage("STUDY", studyDoneCount),
                isModuleImplemented = true,
                targetTabIndex = 1,
                targetSubTabIndex = 1,
                recentDetailBn = if (studyDoneCount > 0) "শিক্ষামূলক কাজ/লক্ষ্য সম্পন্ন: $studyDoneCount টি" else "শিক্ষা ক্যাটাগরির কাজ সম্পন্ন করুন"
            ),
            LifeGrowthPlantState(
                plantId = "life_plant_goals",
                categoryKey = "GOALS",
                titleBn = "জীবনের লক্ষ্য অর্জন",
                subtitleBn = "দীর্ঘমেয়াদি ব্যক্তিগত উন্নয়ন",
                visualType = PlantVisualType.GOAL_TREE,
                activityCount = goalsCount,
                stage = resolvedStage("GOALS", goalsCount),
                isModuleImplemented = true,
                targetTabIndex = 1,
                targetSubTabIndex = 2,
                recentDetailBn = if (goalsCount > 0) "অর্জিত লক্ষ্য: $goalsCount টি" else "একটি ব্যক্তিগত লক্ষ্য সম্পন্ন করুন"
            ),
            LifeGrowthPlantState(
                plantId = "life_plant_focus",
                categoryKey = "FOCUS",
                titleBn = "মনোযোগ (ফোকাস) পদ্ম",
                subtitleBn = "গভীর মনোযোগ ও ফোকাস সেশন",
                visualType = PlantVisualType.FOCUS_LOTUS,
                activityCount = focusCount,
                stage = resolvedStage("FOCUS", focusCount),
                isModuleImplemented = true,
                pendingMessageBn = null,
                targetTabIndex = 1,
                targetSubTabIndex = 3,
                recentDetailBn = if (focusCount > 0) {
                    "সম্পন্ন ফোকাস: $focusCount বার ($focusMinutes মি.)"
                } else {
                    "প্রথম ফোকাস ও গভীর মনোযোগ সেশন শুরু করুন"
                }
            )
        )
    }
}

