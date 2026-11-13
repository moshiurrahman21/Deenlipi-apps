# DINLIPI — SPRINT 3.11 SPECIFICATION & EXECUTION PLAN
## Quran, Masnun Dua & Eid Visual Social Share Cards

**Sprint:** 3.11  
**Target Baseline:** `v3.10-stable` (183/183 tests, DB v15)  
**Branch:** `sprint/3.11-share-cards`  

---

## 1. Objectives & Scope
Sprint 3.11 delivers comprehensive social sharing capabilities for authentic Islamic content across the Dinlipi app. Users can generate high-resolution 1080x1080 square visual share cards for:
1. **Any Quran Ayah:** Directly from `QuranReaderScreen` with Arabic Uthmani/IndoPak calligraphy, Bengali translation, Surah name and Ayah reference.
2. **Any Masnun Dua:** Directly from `MasnunDuaScreen` with Arabic calligraphy, Bengali pronunciation, meaning, and authentic primary source reference.
3. **Eid & Islamic Occasions:** Dedicated Eid Mubarak greetings, Takbirat, and personalized sender names ("শুভেচ্ছান্তে: ...").
4. **Standalone Card Generator:** Accessible from Islamic Corner (`AmalScreen`) and `HomeScreen`.

---

## 2. Technical Architecture & Design Decisions

### A. Core Model Enhancements (`IslamicInspirationShareService.kt`)
- Extend `QuoteCategory`:
  - `QURAN("কুরআনের বাণী")`
  - `HADITH("হাদিসের বাণী")`
  - `DUA("মাসনূন দুআ")`
  - `EID("ঈদ ও বিশেষ উপলক্ষ")`
  - `REFLECTION("আত্মচিন্তা ও অনুপ্রেরণা")`
- Extend `InspirationQuote`:
  - `transliteration: String? = null` (for Duas).
  - Add verified authentic Eid quotes & Takbirat into `curatedQuotes`:
    1. "تَقَبَّلَ اللَّهُ مِنَّا وَمِنْكُمْ" — সহীহ আত-তারগীব: ৯৫৪
    2. "اللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ لَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ وَلِلَّهِ الْحَمْدُ" — মুসান্নাফ ইবনে আবি শাইবাহ্: ৫৬৯৮
    3. "ঈদ মুবারক! আল্লাহ তাআলা আপনার জীবনে অফুরন্ত রহমত, বরকত ও শান্তি বর্ষণ করুন।" — দিনলিপি শুভেচ্ছা
- Canvas rendering improvements in `drawQuoteContent`:
  - Format transliteration cleanly if present.
  - Contextual sender label for Eid cards ("শুভেচ্ছান্তে: $customNote").

### B. UI & Interactive Share Dialog (`ShareCardDialog.kt`)
- Category filter row (`FilterChip` for all categories).
- Dynamically includes custom `initialQuote` in selection list.
- Dynamic custom note label/placeholder (Personal note vs Sender name for Eid).
- Live 1080x1080 1:1 preview with 5 Islamic design templates (`EMERALD_GOLD`, `WARM_CREAM`, `DARK_CALLIGRAPHY`, `GEOMETRIC`, `DAWN_GRADIENT`).
- 1-tap "ছবি শেয়ার করুন" (via Android Sharesheet / FileProvider).
- 1-tap "গ্যালারিতে সংরক্ষণ" (via MediaStore Pictures/Dinlipi).

### C. Screen Integration
1. **`QuranReaderScreen.kt`:**
   - Ayah item share button (`ayah_share_btn_${ayah.numberInSurah}`).
   - Opens `ShareCardDialog` populated with that Ayah.
2. **`MasnunDuaScreen.kt`:**
   - Dua card share button (`dua_share_${dua.id}`) in library list and details dialog.
   - Opens `ShareCardDialog` populated with that Dua.
3. **`AmalScreen.kt`:**
   - Islamic Corner card generator shortcut (`amal_share_card_entry`).

---

## 3. Database & Schema Invariants
- No database schema modification is required for this sprint. Room schema remains at version 15 (`app/schemas/com.example.data.DinlipiDatabase/15.json`), preserving zero data disruption.

---

## 4. Quality Gates & Verification Plan
1. **Gate 1:** Automated Robolectric & Unit test suite (`Sprint311ShareCardsTest.kt` + existing 183 tests -> 190+ tests total).
2. **Gate 2:** `.\gradlew.bat :app:lintDebug --console=plain` (0 errors).
3. **Gate 3:** `.\gradlew.bat :app:assembleDebug --console=plain` (Verify APK size & SHA-256).
4. **Gate 4:** `.\gradlew.bat :app:lintVitalRelease --console=plain` (0 fatal issues).
5. **Release & External Backup:** Tag `v3.11-stable`, branch `dinlipi-sprint-3.11-stable`, ZIP archive and manifest in `C:\Users\mdmos\Downloads\dinlipi-backups\`.

