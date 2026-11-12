# Dinlipi (দিনলিপি) — Islamic Content, Hadith & Adhkar Integrity Audit (Sprint 2.9)

- **Branch:** `sprint/2.9-audio-content-integrity-production-qa`
- **Audit Date:** 2026-11-11
- **Status Legend:** `Verified` (primary reference checked), `Corrected in Sprint 2.9` (fixed inaccurate attribution/text), `Requires scholar review` (nuanced hadith grading / fiqh variation disclosed honestly), `Reflection` (explicitly non-hadith personal contemplation).

---

## 1. Philosophy & Accuracy Guardrails

Dinlipi strictly enforces `AppConfig` spiritual guardrails:
- **No fabricated hadith numbers, promises, or rewards.**
- **Explicit non-spiritual scoring disclaimers:** `AppConfig.SCALE_DISCLAIMER`, `HEART_DISCLAIMER`, `CHARTS_DISCLAIMER`, and `JannahGardenService.JANNAH_DISCLAIMER_BN` ("কোনো আমল কবুল হওয়ার বা জান্নাতের বাস্তব অবস্থার হিসাব নয়").
- Verified by `ExampleRobolectricTest` and `Sprint29UnitTest`.

---

## 2. Smart Tasbih Suggestions Audit ([`VerifiedZikrCatalog.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/services/VerifiedZikrCatalog.kt))

| ID | Title (Bn) | Target | Primary Source Citation | Grading & Scholarly Disclosure | Audit Status |
|---|---|---|---|---|---|
| `subhanallah` | সুবহানাল্লাহ | `33` | সহিহ মুসলিম (৫৯৭) | সহীহ | `Verified` |
| `alhamdulillah` | আলহামদুলিল্লাহ | `33` | সহিহ মুসলিম (৫৯৭) | সহীহ | `Verified` |
| `allahuakbar` | আল্লাহু আকবার | `34` | সহিহ মুসলিম (৫৯৬) | সহীহ (`কা‘ব ইবনে উজরা রা.` বর্ণনায় `৩৩+৩৩+৩৪=১০০`; `৫৯৭` নং হাদিসে ৩৩×৩ + তাহলীল = ১০০) | `Corrected in Sprint 2.9` *(was mis-cited as 597 despite target 34)* |
| `astaghfirullah` | আস্তাগফিরুল্লাহ | `100` | সহিহ মুসলিম (২৭০২) | সহীহ | `Verified` |
| `subhanallahi_wa_bihamdihi` | সুবহানাল্লাহি ওয়া বিহামদিহি | `100` | সহিহ বুখারি (৬৪০৫, ৬৬৮২) | সহীহ | `Verified` |
| `la_ilaha_illallah_wahdahu` | তাহলিল (তাওহিদের জিকির) | `100` | সহিহ বুখারি (৩২৯৩) | সহীহ | `Verified` |
| `la_hawla` | হাওকালা (আল্লাহর ওপর ভরসা) | `33` | সহিহ বুখারি (৪২০৫) | সহীহ *(গুনাহ মাফ/জান্নাতের ভান্ডার সংক্রান্ত বর্ণনা সহীহ; ৩৩টি অ্যাপের সুবিধার্থে প্রদত্ত ডিফল্ট লক্ষ্য)* | `Verified` |
| `hasbunallah` | হাসবুনাল্লাহু ওয়া নি‘মাল ওয়াকিল | `33` | সহিহ বুখারি (৪৫৬৩) | সহীহ | `Verified` |
| `salawat_ibrahimi_short` | দরুদ শরিফ (সাল্লাল্লাহু আলাইহি ওয়াসাল্লাম) | `100` | সহিহ বুখারি (৩৩৭০) থেকে সংক্ষিপ্ত | সহীহ (দরূদে ইবরাহিমীর মূল অংশ) | `Verified` |
| `ya_hayyu_ya_qayyum` | বিপদ ও উদ্বেগে আশ্রয়ের দোয়া | `33` | জামে আত-তিরমিযী (৩৫২৪) | হাসান (ইমাম আনাস রা. থেকে — দারুসসালাম/আল-আলবানী) | `Corrected in Sprint 2.9` *(removed unverified claim comparing it to "Ism al-A'zam / Greatest Name"; UI now renders `hadithGradingBn`)* |

---

## 3. After-Prayer Amal & Morning/Evening Adhkar Audit ([`AfterPrayerAmalService.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/services/AfterPrayerAmalService.kt))

### 3.1 After-Prayer Verified Amal List (`verifiedAmalList`)

| ID | Title (Bn) | Reference Cited | Scholarly Grading & Nuance | Sprint 2.9 Audit Change / Status |
|---|---|---|---|---|
| `astaghfirullah_salam` | ইস্তিগফার ও সালামের দোয়া | সহীহ মুসলিম (৫৯১) | সহীহ | `Verified` |
| `ayatul_kursi` | আয়াতুল কুরসী (`২:২৫৫`) | সুনান আন-নাসায়ী কুবরা (৯৮৪৮); সহীহ আত-তারগীব (১৫৯৫) | সহীহ (শাইখ আলবানী ও ইবন হিব্বান — ইবনুল জাওযীর দুর্বলতা মত পরবর্তী মুহাদ্দিসীনে প্রত্যাখ্যাত) | `Corrected in Sprint 2.9` *(disclosed scholarly chain note transparently)* |
| `tasbih_fatima` | তাসবিহে ফাতিমা (`৩৩+৩৩+৩৩+১`) | সহীহ মুসলিম (৫৯৭) | সহীহ | `Verified` |
| `muawwidhat` | মুআউবিযাত (সূরা ইখলাস, ফালাক ও নাস) | আবু দাউদ (১৫২৩); নাসাঈ (১৩৩৬); তিরমিযী (২৯০৩) | সহীহ (আবু দাউদ ১৫২৩; তিরমিযী ও নাসাঈতে মুআউবিযাত/মুআউবিযাতাইন; সকাল-সন্ধ্যায় ৩ বারের তিরমিযী ৩৫৭৫ সনদে মতপার্থক্যসহ প্রচলিত) | `Corrected in Sprint 2.9` *(replaced truncated `...` ellipsis with full complete Arabic texts of Surahs 112, 113, and 114)* |
| `allahumma_ainni` | ইবাদতের তাওফীক প্রার্থনার দোয়া | আবু দাউদ (১৫২২); মুসনাদে আহমদ (২২১১৯) | সহীহ | `Verified` |
| `la_ilaha_illallah_wahdahu` | তাওহীদ ও সার্বভৌমিকতার ঘোষণা | সহীহ বুখারী (৮৪৪); সহীহ মুসলিম (৫৯৩) | সহীহ | `Verified` |

### 3.2 Morning & Evening Adhkar Shortcuts

- `sayyidul_istighfar_{morning,evening}`: **সহীহ বুখারী (৬৩০৬)** — সহীহ (`Verified`).
- `asbahna_wa_asbahal_mulk` / `amsayna_wa_amsal_mulk`: **সহীহ মুসলিম (২৭২৩)** — সহীহ (`Verified`).
- `bismillahillazi_la_yadurru_{morning,evening}` (`৩ বার`): **আবু দাউদ (৫০৮৮); তিরমিযী (৩৩৮৮)** — সহীহ (`Verified`).
- `subhanallahi_wa_bihamdihi_100_{morning,evening}` (`১০০ বার`): **সহীহ মুসলিম (২৬৯২)** — সহীহ (`Verified`).

---

## 4. Jannah Garden Archetypes Audit ([`GardenService.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/services/GardenService.kt))

Strict gate (`isEligibleDhikrId`): only `4` + `1` = `5` curated authentic Paradise-planting narrations contribute to Jannah Garden:

| Archetype ID | Zikr Arabic | References Cited | Scholarly Grading & Disclosure | Status |
|---|---|---|---|---|
| `jannah_plant_palm_azim` | `سُبْحَانَ اللَّهِ الْعَظِيمِ وَبِحَمْدِهِ` | তিরমিযী (৩৪৬৪, ৩৪৬৫); ইবনে হিব্বান (৮২৬); আল-হাকিম (১৮৪৩) | হাসান সহীহ গরীব / সহীহ (৩৪৬৫ একক সনদ আলোচিত হলেও ৩৪৬৪-সহ সমর্থনকারী সনদে সহীহ — explicit note in `scholarlyNotesBn`) | `Verified` (`Requires scholar review` note transparent in UI) |
| `jannah_plant_subhanallah` | `سُبْحَانَ اللَّهِ` | ইবনে মাজাহ (৩৮০৭); তিরমিযী (৩৪৬২) | সহীহ লিগাইরিহি / সহীহ (আলবানী — সমর্থনকারী শাহেদ সনদসহ; একক রাবি আলোচনা `scholarlyNotesBn`-এ উল্লিখিত) | `Verified` |
| `jannah_plant_alhamdulillah` | `الْحَمْدُ لِلَّهِ` | ইবনে মাজাহ (৩৮০৭); তিরমিযী (৩৪৬২) | সহীহ (সমর্থনকারী সনদসহ) | `Verified` |
| `jannah_plant_lailaha_illallah` | `لَا إِلَٰهَ إِلَّا اللَّهُ` | ইবনে মাজাহ (৩৮০৭); তিরমিযী (৩৪৬২) | সহীহ (আবু হুরায়রা রা. ও ইবন মাসউদ রা. সূত্রে সমর্থিত) | `Verified` |
| `jannah_plant_allahu_akbar` | `اللَّهُ أَكْبَرُ` | ইবনে মাজাহ (৩৮০৭); তিরমিযী (৩৪৬২) | সহীহ (সমর্থনকারী সনদসহ) | `Verified` |

---

## 5. Inspiration Share Card Quotes ([`IslamicInspirationShareService.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/services/IslamicInspirationShareService.kt))

- **Quran Ayahs (`5`):**
  - `quran_1`: সূরা আশ-শারহ্ (`৯৪:৫`) — `فَإِنَّ مَعَ الْعُسْرِ يُسْرًا` (`Verified`)
  - `quran_2`: সূরা আল-বাকারা (`২:১৫৩`) — `إِنَّ اللَّهَ مَعَ الصَّابِرِينَ` (`Verified`)
  - `quran_3`: সূরা আল-বাকারা (`২:২৮৬`) — `لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا` (`Verified`)
  - `quran_4`: সূরা আত-তালাক (`৬৫:৩`) — `وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ` (`Verified`)
  - `quran_5`: সূরা আর-রাদ (`১৩:২৮`) — `أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ` (`Verified`)
- **Hadith Quotes (`4`):**
  - `hadith_1`: সহীহ বুখারী (`৬৪৬৪`) — `أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ` (`Verified`)
  - `hadith_2`: সহীহ মুসলিম (`২২৩`) — `الطَّهُورُ شَطْرُ الإِيمَانِ` (`Verified`)
  - `hadith_3`: সহীহ বুখারী (`৫০২৭`) — `خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ` (`Verified`)
  - `hadith_4`: সুনান আবু দাউদ (`৪৮১১`) — `مَنْ لاَ يَشْكُرُ النَّاسَ لاَ يَشْكُرُ اللَّهَ` (`Verified` — সহীহ, আলবানী / তিরমিযী ১৯৫৪; explicit label `হাদিসের বাণী`)
- **Reflections (`3`):** `reflection_1..3` — explicitly categorized as `QuoteCategory.REFLECTION` ("দিনলিপি আত্মউন্নয়ন চিন্তা"), never disguised as Quran/Hadith (`Verified`).

---

## 6. Masnun Dua Library ([`MasnunDuaService.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/services/MasnunDuaService.kt))

28 offline verified Masnun Duas & Adhkar across 9 categories (`সকাল ও সন্ধ্যা`, `ঘুম ও জাগরণ`, `সালাত ও মসজিদ`, `খাদ্য ও পানীয়`, `ঘর ও সফর`, `পবিত্রতা ও প্রাকৃতিক দোয়া`, `বিপদ ও প্রশান্তি`, `ইস্তেগফার ও তাসবিহ`, `ইলম, রিযিক ও কল্যাণ`). All items exclude `Da'if` narrations:

- `asbahna_mulk` / `amsayna_mulk`: সহীহ মুসলিম (`২৭২৩`) — `সহীহ` (`Verified`)
- `bismillahillazi_la_yadurru`: সুনান আবু দাউদ (`৫০৮৮`), জামে আত-তিরমিযী (`৩৩৮৮`) — `সহীহ` (`Verified`)
- `before_sleep` / `waking_up`: সহীহ বুখারী (`৬৩২৪`) — `সহীহ` (`Verified`)
- `astaghfirullah_salam`: সহীহ মুসলিম (`৫৯১`) — `সহীহ` (`Verified`)
- `allahumma_ainni`: সুনান আবু দাউদ (`১৫২২`) — `সহীহ` (`Verified`)
- `entering_mosque` / `leaving_mosque`: সহীহ মুসলিম (`৭১৩`) — `সহীহ` (`Verified`)
- `before_eating`: সুনান আবু দাউদ (`৩৭৬৭`), জামে আত-তিরমিযী (`১৮৫৮`) — `সহীহ` (`Verified`)
- `forgot_bismillah_eating`: জামে আত-তিরমিযী (`১৮৫৮`) — `সহীহ` (`Verified`)
- `after_eating_bukhari`: সহীহ বুখারী (`৫৪৫৮`) — `সহীহ` (`Verified`)
- `after_eating_majah`: সুনান ইবনে মাজাহ (`৩২৮৫`), জামে আত-তিরমিযী (`৩৪৫৮`) — `হাসান` (`Verified`)
- `leaving_home`: সুনান আবু দাউদ (`৫০৯৫`), জামে আত-তিরমিযী (`৩৪২৬`) — `সহীহ` (`Verified`) (Note: Abu Dawud 5096 entering-home Dua excluded due to `Da'if` grading)
- `travel_dua`: সহীহ মুসলিম (`১৩৪২`) — `সহীহ` (`Verified`)
- `entering_washroom`: সহীহ বুখারী (`১৪২`), সহীহ মুসলিম (`৩৭৫`) — `সহীহ` (`Verified`)
- `leaving_washroom`: সুনান আবু দাউদ (`৩০`), জামে আত-তিরমিযী (`৭`), সুনান ইবনে মাজাহ (`৩০০`) — `সহীহ` (`Verified`)
- `beneficial_rain`: সহীহ বুখারী (`১০৩২`), সুনান আন-নাসাঈ (`১৫২৩`) — `সহীহ` (`Verified`)
- `distress_karb`: সহীহ বুখারী (`৬৩৪৬`), সহীহ মুসলিম (`২৭৩০`) — `সহীহ` (`Verified`)
- `worry_grief`: সহীহ বুখারী (`৬৩৬৯`) — `সহীহ` (`Verified`)
- `ya_hayyu_ya_qayyum`: জামে আত-তিরমিযী (`৩৫২৪`) — `হাসান` (`Verified`)
- `hasbunallah`: সহীহ বুখারী (`৪৫৬৩`) — `সহীহ` (`Verified`)
- `sayyidul_istighfar`: সহীহ বুখারী (`৬৩০৬`) — `সহীহ` (`Verified`)
- `la_hawla`: সহীহ বুখারী (`৪২০৫`) — `সহীহ` (`Verified`)
- `la_ilaha_illallah_wahdahu`: সহীহ বুখারী (`৩২৯৩`) — `সহীহ` (`Verified`)
- `salawat_ibrahimi_short`: সহীহ বুখারী (`৩৩৭০`) — `সহীহ` (`Verified`)
- `ilm_rizq_amal`: সুনান ইবনে মাজাহ (`৯২৫`) — `সহীহ (দারুসসালাম)` (`Verified`)
- `rabbana_fid_dunya`: সূরা আল-বাকারা (`২:২০১`), সহীহ বুখারী (`৪৫২২`, `৬৩৮৯`) — `কুরআনের দোয়া / সহীহ` (`Verified`)

