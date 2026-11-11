package com.example.services

import android.media.AudioManager
import android.media.ToneGenerator

data class VerifiedZikrSuggestion(
    val id: String,
    val nameBn: String,
    val arabicText: String,
    val pronunciationBn: String,
    val meaningBn: String,
    val recommendedTarget: Int,
    val referenceBn: String,
    val hadithGradingBn: String = "সহীহ"
)

object VerifiedZikrCatalog {

    val SUGGESTIONS: List<VerifiedZikrSuggestion> = listOf(
        VerifiedZikrSuggestion(
            id = "subhanallah",
            nameBn = "সুবহানাল্লাহ",
            arabicText = "سُبْحَانَ اللَّهِ",
            pronunciationBn = "সুবহানাল্লাহ",
            meaningBn = "আল্লাহ সর্বপ্রকার ত্রুটি থেকে পবিত্র।",
            recommendedTarget = 33,
            referenceBn = "সহিহ মুসলিম (৫৯৭)"
        ),
        VerifiedZikrSuggestion(
            id = "alhamdulillah",
            nameBn = "আলহামদুলিল্লাহ",
            arabicText = "الْحَمْدُ لِلَّهِ",
            pronunciationBn = "আলহামদুলিল্লাহ",
            meaningBn = "সকল প্রশংসা একমাত্র আল্লাহর জন্য।",
            recommendedTarget = 33,
            referenceBn = "সহিহ মুসলিম (৫৯৭)"
        ),
        VerifiedZikrSuggestion(
            id = "allahuakbar",
            nameBn = "আল্লাহু আকবার",
            arabicText = "اللَّهُ أَكْبَرُ",
            pronunciationBn = "আল্লাহু আকবার",
            meaningBn = "আল্লাহ সবচেয়ে মহান।",
            recommendedTarget = 34,
            referenceBn = "সহিহ মুসলিম (৫৯৬)",
            hadithGradingBn = "সহীহ (কা‘ব ইবনে উজরা রা.-এর হাদিসে ৩৩+৩৩+৩৪ = ১০০; আর ৫৯৭ নং হাদিসে ৩৩ করে ৯৯ + তাহলীল = ১০০)"
        ),
        VerifiedZikrSuggestion(
            id = "astaghfirullah",
            nameBn = "আস্তাগফিরুল্লাহ",
            arabicText = "أَسْتَغْفِرُ اللَّهَ",
            pronunciationBn = "আস্তাগফিরুল্লাহ",
            meaningBn = "আমি আল্লাহর নিকট ক্ষমা প্রার্থনা করছি।",
            recommendedTarget = 100,
            referenceBn = "সহিহ মুসলিম (২৭০২)",
            hadithGradingBn = "সহীহ"
        ),
        VerifiedZikrSuggestion(
            id = "subhanallahi_wa_bihamdihi",
            nameBn = "সুবহানাল্লাহি ওয়া বিহামদিহি",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            pronunciationBn = "সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আজিম",
            meaningBn = "আল্লাহর প্রশংসাসহ তাঁর পবিত্রতা ঘোষণা করছি; মহান আল্লাহ পবিত্র।",
            recommendedTarget = 100,
            referenceBn = "সহিহ বুখারি (৬৪০৫, ৬৬৮২)",
            hadithGradingBn = "সহীহ"
        ),
        VerifiedZikrSuggestion(
            id = "la_ilaha_illallah_wahdahu",
            nameBn = "তাহলিল (তাওহিদের জিকির)",
            arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            pronunciationBn = "লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারিকা লাহু, লাহুল মুলকু ওয়া লাহুল হামদু ওয়া হুয়া আলা কুল্লি শাইয়িন কাদির",
            meaningBn = "আল্লাহ ছাড়া কোনো সত্য ইলাহ নেই, তিনি এক ও শরিকহীন; রাজত্ব ও প্রশংসা তাঁরই, তিনি সর্ববিষয়ে ক্ষমতাবান।",
            recommendedTarget = 100,
            referenceBn = "সহিহ বুখারি (৩২৯৩)",
            hadithGradingBn = "সহীহ"
        ),
        VerifiedZikrSuggestion(
            id = "la_hawla",
            nameBn = "হাওকালা (আল্লাহর ওপর ভরসা)",
            arabicText = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            pronunciationBn = "লা হাওলা ওয়া লা কুওয়াতা ইল্লা বিল্লাহ",
            meaningBn = "আল্লাহর সাহায্য ছাড়া অসৎ কাজ থেকে ফেরার বা সৎ কাজ করার কোনো শক্তি নেই।",
            recommendedTarget = 33,
            referenceBn = "সহিহ বুখারি (৪২০৫)",
            hadithGradingBn = "সহীহ"
        ),
        VerifiedZikrSuggestion(
            id = "hasbunallah",
            nameBn = "হাসবুনাল্লাহু ওয়া নি‘মাল ওয়াকিল",
            arabicText = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            pronunciationBn = "হাসবুনাল্লাহু ওয়া নি‘মাল ওয়াকিল",
            meaningBn = "আমাদের জন্য আল্লাহই যথেষ্ট এবং তিনি কতই না উত্তম কর্মবিধায়ক।",
            recommendedTarget = 33,
            referenceBn = "সহিহ বুখারি (৪৫৬৩)",
            hadithGradingBn = "সহীহ"
        ),
        VerifiedZikrSuggestion(
            id = "salawat_ibrahimi_short",
            nameBn = "দরুদ শরিফ (সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম)",
            arabicText = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ",
            pronunciationBn = "আল্লাহুম্মা সাল্লি আলা মুহাম্মাদিন ওয়া আলা আলি মুহাম্মাদ",
            meaningBn = "হে আল্লাহ! আপনি মুহাম্মাদ (সা.) ও তাঁর পরিবারবর্গের ওপর রহমত বর্ষণ করুন।",
            recommendedTarget = 100,
            referenceBn = "সহিহ বুখারি (৩৩৭০) থেকে সংক্ষিপ্ত",
            hadithGradingBn = "সহীহ (দরূদে ইবরাহিমীর মূল অংশ)"
        ),
        VerifiedZikrSuggestion(
            id = "ya_hayyu_ya_qayyum",
            nameBn = "বিপদ ও উদ্বেগে আশ্রয়ের দোয়া",
            arabicText = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ",
            pronunciationBn = "ইয়া হাইয়ু ইয়া কাইয়ুমু বিরাহমাতিকা আস্তাগিস",
            meaningBn = "হে চিরঞ্জীব, হে সর্বসত্তার ধারক! আপনার রহমতের অসিলায় সাহায্য প্রার্থনা করছি।",
            recommendedTarget = 33,
            referenceBn = "জামে আত-তিরমিযী (৩৫২৪)",
            hadithGradingBn = "হাসান (ইমাম আনাস রা. থেকে — দারুসসালাম/আল-আলবানী)"
        )
    )

    fun filterSuggestions(query: String): List<VerifiedZikrSuggestion> {
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) return SUGGESTIONS
        return SUGGESTIONS.filter { item ->
            item.nameBn.lowercase().contains(clean) ||
                item.pronunciationBn.lowercase().contains(clean) ||
                item.meaningBn.lowercase().contains(clean) ||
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

