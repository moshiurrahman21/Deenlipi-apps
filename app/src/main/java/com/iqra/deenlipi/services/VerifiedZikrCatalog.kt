package com.iqra.deenlipi.services

import android.media.AudioManager
import android.media.ToneGenerator
import com.iqra.deenlipi.data.DhikrEntity

data class VerifiedZikrSuggestion(
    val id: String,
    val nameBn: String,
    val arabicText: String,
    val pronunciationBn: String,
    val meaningBn: String,
    val recommendedTarget: Int,
    val referenceBn: String,
    val hadithGradingBn: String = "সহীহ",
    val categoryBn: String = "তাসবীহ",
    val audioAssetFile: String = ""
)

object VerifiedZikrCatalog {

    val CATEGORIES_BN: List<String> = listOf(
        "সব",
        "তাসবীহ",
        "ইস্তিগফার",
        "তাওহীদ ও ভরসা",
        "দরূদ ও দোয়া",
        "নিজস্ব"
    )

    val SUGGESTIONS: List<VerifiedZikrSuggestion> = listOf(
        VerifiedZikrSuggestion(
            id = "subhanallah",
            nameBn = "সুবহানাল্লাহ",
            arabicText = "سُبْحَانَ اللّٰهِ",
            pronunciationBn = "সুবহানাল্লাহ",
            meaningBn = "আল্লাহ সর্বপ্রকার ত্রুটি থেকে পবিত্র।",
            recommendedTarget = 33,
            referenceBn = "সহিহ মুসলিম (৫৯৭)",
            categoryBn = "তাসবীহ",
            audioAssetFile = "subhanallah.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "alhamdulillah",
            nameBn = "আলহামদুলিল্লাহ",
            arabicText = "اَلْحَمْدُ لِلّٰهِ",
            pronunciationBn = "আলহামদুলিল্লাহ",
            meaningBn = "সকল প্রশংসা একমাত্র আল্লাহর জন্য।",
            recommendedTarget = 33,
            referenceBn = "সহিহ মুসলিম (৫৯৭)",
            categoryBn = "তাসবীহ",
            audioAssetFile = "alhamdulillah.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "allahuakbar",
            nameBn = "আল্লাহু আকবার",
            arabicText = "اَللّٰهُ أَكْبَرُ",
            pronunciationBn = "আল্লাহু আকবার",
            meaningBn = "আল্লাহ সবচেয়ে মহান।",
            recommendedTarget = 34,
            referenceBn = "সহিহ মুসলিম (৫৯৬)",
            hadithGradingBn = "সহীহ (কা‘ব ইবনে উজরা রা.-এর হাদিসে ৩৩+৩৩+৩৪ = ১০০; আর ৫৯৭ নং হাদিসে ৩৩ করে ৯৯ + তাহলীল = ১০০)",
            categoryBn = "তাসবীহ",
            audioAssetFile = "allahuakbar.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "astaghfirullah",
            nameBn = "আসতাগফিরুল্লাহ",
            arabicText = "أَسْتَغْفِرُ اللّٰهَ",
            pronunciationBn = "আসতাগফিরুল্লাহ",
            meaningBn = "আমি আল্লাহর নিকট ক্ষমা প্রার্থনা করছি।",
            recommendedTarget = 100,
            referenceBn = "সহিহ মুসলিম (২৭০২)",
            hadithGradingBn = "সহীহ",
            categoryBn = "ইস্তিগফার",
            audioAssetFile = "astaghfirullah.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "astaghfirullah_wa_atubu",
            nameBn = "আসতাগফিরুল্লাহা ওয়া আতূবু ইলাইহি",
            arabicText = "أَسْتَغْفِرُ اللّٰهَ وَأَتُوْبُ إِلَيْهِ",
            pronunciationBn = "আসতাগফিরুল্লাহা ওয়া আতূবু ইলাইহি",
            meaningBn = "আমি আল্লাহর কাছে ক্ষমা চাই এবং তাঁরই দিকে তাওবা করে ফিরে আসছি।",
            recommendedTarget = 100,
            referenceBn = "সহিহ বুখারি (৬৩০৭)",
            hadithGradingBn = "সহীহ",
            categoryBn = "ইস্তিগফার",
            audioAssetFile = "astaghfirullah_atubu.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "subhanallahi_wa_bihamdihi",
            nameBn = "সুবহানাল্লাহি ওয়া বিহামদিহি",
            arabicText = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ",
            pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহি",
            meaningBn = "আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি।",
            recommendedTarget = 100,
            referenceBn = "সহিহ মুসলিম (২৬৯২)",
            hadithGradingBn = "সহীহ",
            categoryBn = "তাসবীহ",
            audioAssetFile = "subhanallahi_wa_bihamdihi.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "subhanallahi_wa_bihamdihi_azim",
            nameBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম",
            arabicText = "سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ، سُبْحَانَ اللّٰهِ الْعَظِيْمِ",
            pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম",
            meaningBn = "আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি; মহান আল্লাহ সুমহান ও পবিত্র।",
            recommendedTarget = 33,
            referenceBn = "সহিহ বুখারি (৬৪০৫, ৬৬৮২) · সহিহ মুসলিম (২৬৯৪)",
            hadithGradingBn = "সহীহ (মুত্তাফাকুন আলাইহি)",
            categoryBn = "তাসবীহ",
            audioAssetFile = "subhanallahi_azim.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "la_ilaha_illallah",
            nameBn = "লা ইলাহা ইল্লাল্লাহ",
            arabicText = "لَا إِلٰهَ إِلَّا اللّٰهُ",
            pronunciationBn = "লা ইলাহা ইল্লাল্লাহ",
            meaningBn = "আল্লাহ ছাড়া সত্য কোনো ইলাহ নেই।",
            recommendedTarget = 100,
            referenceBn = "জামে আত-তিরমিযী (৩৩৮৩)",
            hadithGradingBn = "হাসান",
            categoryBn = "তাওহীদ ও ভরসা",
            audioAssetFile = "la_ilaha_illallah.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "la_ilaha_illallah_wahdahu",
            nameBn = "তাহলিল (তাওহীদের শ্রেষ্ঠ জিকির)",
            arabicText = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلٰى كُلِّ شَيْءٍ قَدِيْرٌ",
            pronunciationBn = "লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারীকা লাহু, লাহুল মুলকু ওয়া লাহুল হামদু ওয়া হুওয়া আলা কুল্লি শাইয়িন কাদীর",
            meaningBn = "আল্লাহ ছাড়া কোনো সত্য ইলাহ নেই, তিনি এক ও শরিকহীন; রাজত্ব ও প্রশংসা তাঁরই, তিনি সর্ববিষয়ে ক্ষমতাবান।",
            recommendedTarget = 100,
            referenceBn = "সহিহ বুখারি (৩২৯৩) · সহিহ মুসলিম (২৬৯১)",
            hadithGradingBn = "সহীহ (মুত্তাফাকুন আলাইহি)",
            categoryBn = "তাওহীদ ও ভরসা",
            audioAssetFile = "tahlil_wahdahu.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "la_hawla",
            nameBn = "হাওকালা (লা হাওলা ওয়া লা কুউওয়াতা...)",
            arabicText = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ",
            pronunciationBn = "লা হাওলা ওয়া লা কুউওয়াতা ইল্লা বিল্লাহ",
            meaningBn = "আল্লাহর সাহায্য ছাড়া অসৎ কাজ থেকে ফেরার বা সৎ কাজ করার কোনো শক্তি নেই।",
            recommendedTarget = 33,
            referenceBn = "সহিহ বুখারি (৪২০৫) · সহিহ মুসলিম (২৭০৪)",
            hadithGradingBn = "সহীহ (মুত্তাফাকুন আলাইহি)",
            categoryBn = "তাওহীদ ও ভরসা",
            audioAssetFile = "la_hawla.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "hasbunallah",
            nameBn = "হাসবুনাল্লাহু ওয়া নি‘মাল ওয়াকীল",
            arabicText = "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيْلُ",
            pronunciationBn = "হাসবুনাল্লাহু ওয়া নি‘মাল ওয়াকীল",
            meaningBn = "আমাদের জন্য আল্লাহই যথেষ্ট এবং তিনি কতই না উত্তম কর্মবিধায়ক।",
            recommendedTarget = 33,
            referenceBn = "সূরা আলে ইমরান (৩:১৭৩) · সহিহ বুখারি (৪৫৬৩)",
            hadithGradingBn = "কুরআন ও সহীহ",
            categoryBn = "তাওহীদ ও ভরসা",
            audioAssetFile = "hasbunallah.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "salawat_ibrahimi_short",
            nameBn = "দরুদ শরিফ (সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম)",
            arabicText = "اَللّٰهُمَّ صَلِّ وَسَلِّمْ عَلٰى نَبِيِّنَا مُحَمَّدٍ",
            pronunciationBn = "আল্লাহুম্মা সাল্লি ওয়া সাল্লিম আলা নাবিয়্যিনা মুহাম্মাদ",
            meaningBn = "হে আল্লাহ! আমাদের নবী মুহাম্মাদ (সা.)-এর ওপর রহমত ও শান্তি বর্ষণ করুন।",
            recommendedTarget = 100,
            referenceBn = "মুজামুল কাবীর তাবারানী (হিসনুল মুসলিম)",
            hadithGradingBn = "সহীহ",
            categoryBn = "দরূদ ও দোয়া",
            audioAssetFile = "durood.mp3"
        ),
        VerifiedZikrSuggestion(
            id = "ya_hayyu_ya_qayyum",
            nameBn = "বিপদ ও উদ্বেগে আশ্রয়ের দোয়া",
            arabicText = "يَا حَيُّ يَا قَيُّوْمُ بِرَحْمَتِكَ أَسْتَغِيْثُ",
            pronunciationBn = "ইয়া হাইয়ু ইয়া কাইয়ূমু বিরাহমাতিকা আসতাগীস",
            meaningBn = "হে চিরঞ্জীব, হে সর্বসত্তার ধারক! আপনার রহমতের অসিলায় সাহায্য প্রার্থনা করছি।",
            recommendedTarget = 33,
            referenceBn = "জামে আত-তিরমিযী (৩৫২৪)",
            hadithGradingBn = "হাসান (হিসনুল মুসলিম)",
            categoryBn = "দরূদ ও দোয়া",
            audioAssetFile = "ya_hayyu_ya_qayyum.mp3"
        )
    )

    fun cleanDisplayName(rawName: String): String {
        val stripped = rawName
            .replace("(জান্নাতের বাগান)", "")
            .replace("জান্নাতের বাগান", "")
            .trim()
        return if (stripped == "সুবহানাল্লাহিল আজীম ওয়া বিহামদিহী") {
            "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম"
        } else {
            stripped.ifBlank { rawName.trim() }
        }
    }

    fun resolveCategory(dhikr: DhikrEntity): String {
        if (dhikr.isCustom) return "নিজস্ব"
        val cleanName = cleanDisplayName(dhikr.nameBn)
        val matched = SUGGESTIONS.firstOrNull {
            it.id == dhikr.id || it.nameBn == cleanName
        }
        if (matched != null) return matched.categoryBn
        return when {
            dhikr.id.contains("istighfar") || cleanName.contains("আস্তাগফিরু") -> "ইস্তিগফার"
            dhikr.id.contains("tahlil") || dhikr.id.contains("hawqala") || cleanName.contains("লা ইলাহা") || cleanName.contains("হাওলা") || cleanName.contains("হাসবুন") -> "তাওহীদ ও ভরসা"
            dhikr.id.contains("durood") || cleanName.contains("দরুদ") || cleanName.contains("দরূদ") || cleanName.contains("আশ্রয়") -> "দরূদ ও দোয়া"
            else -> "তাসবীহ"
        }
    }

    fun resolveAudioAssetPath(dhikr: DhikrEntity): String? {
        val id = dhikr.id.lowercase()
        val name = cleanDisplayName(dhikr.nameBn)
        val ar = dhikr.arabicText
        val file = when {
            id == "default_subhanallah" || id == "subhanallah" || name == "সুবহানাল্লাহ" -> "subhanallah.mp3"
            id == "default_alhamdulillah" || id == "alhamdulillah" || name == "আলহামদুলিল্লাহ" -> "alhamdulillah.mp3"
            id == "default_allahuakbar" || id == "allahuakbar" || name == "আল্লাহু আকবার" -> "allahuakbar.mp3"
            id == "default_istighfar" || id == "astaghfirullah" || name == "আস্তাগফিরুল্লাহ" || name == "আসতাগফিরুল্লাহ" -> "astaghfirullah.mp3"
            id == "astaghfirullah_wa_atubu" || name.contains("আতূবু") -> "astaghfirullah_atubu.mp3"
            id == "jannah_dhikr_subhanallah_azim" || id == "subhanallahi_wa_bihamdihi_azim" ||
                name.contains("আজীম") || name.contains("আযীম") || name.contains("আজিম") || ar.contains("الْعَظِيم") || ar.contains("الْعَظِيْم") -> "subhanallahi_azim.mp3"
            id == "default_subhanallahi_bihamdihi" || id == "subhanallahi_wa_bihamdihi" || name.contains("বিহামদিহি") -> "subhanallahi_wa_bihamdihi.mp3"
            id == "la_ilaha_illallah_wahdahu" || name.contains("ওয়াহদাহু") || name.contains("তাহলিল") || ar.contains("وَحْدَهُ") -> "tahlil_wahdahu.mp3"
            id == "default_tahlil" || id == "la_ilaha_illallah" || name.contains("লা ইলাহা ইল্লাল্লাহ") -> "la_ilaha_illallah.mp3"
            id == "default_hawqala" || id == "la_hawla" || name.contains("হাওলা") -> "la_hawla.mp3"
            id == "hasbunallah" || name.contains("হাসবুনাল্লাহ") -> "hasbunallah.mp3"
            id == "default_durood" || id == "salawat_ibrahimi_short" || name.contains("দরুদ") || name.contains("দরূদ") || ar.contains("صَلِّ") -> "durood.mp3"
            id == "ya_hayyu_ya_qayyum" || name.contains("হাইয়ু") || ar.contains("يَا حَيُّ") -> "ya_hayyu_ya_qayyum.mp3"
            else -> null
        }
        return file?.let { "tasbih_audio/$it" }
    }

    private fun normalizeBengaliSearch(text: String): String {
        return text.trim().lowercase()
            .replace("স্ত", "সত")
            .replace("য", "জ")
            .replace("ী", "ি")
            .replace("ূ", "ু")
    }

    fun filterSuggestions(query: String): List<VerifiedZikrSuggestion> {
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) return SUGGESTIONS
        val normQuery = normalizeBengaliSearch(clean)
        return SUGGESTIONS.filter { item ->
            item.nameBn.lowercase().contains(clean) ||
                item.pronunciationBn.lowercase().contains(clean) ||
                item.meaningBn.lowercase().contains(clean) ||
                normalizeBengaliSearch(item.nameBn).contains(normQuery) ||
                normalizeBengaliSearch(item.pronunciationBn).contains(normQuery) ||
                item.arabicText.contains(clean)
        }
    }
}

object TasbihCompletionCueHelper {
    /**
     * Plays a single gentle completion chime ONLY when incrementing across a positive target boundary.
     * Prevents repeated alarms on recomposition, back navigation, or unlimited (target <= 0) counting.
     */
    fun shouldPlayCompletionCue(
        previousCount: Int,
        newCount: Int,
        targetCount: Int,
        soundEnabled: Boolean
    ): Boolean {
        if (!soundEnabled || targetCount <= 0) return false
        if (newCount <= previousCount || newCount <= 0) return false
        return newCount % targetCount == 0
    }

    fun playGentleCompletionTone() {
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
            tone.startTone(ToneGenerator.TONE_PROP_ACK, 240)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(
                { runCatching { tone.release() } },
                350L
            )
        }
    }
}

