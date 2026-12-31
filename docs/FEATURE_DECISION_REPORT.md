# DINLIPI — FEATURE DECISION REPORT (KEEP / MERGE / REMOVE)
**Principle:** User experience must match `Dinlipi_Selected_Feature_Prototype.html` exactly. Remove visual clutter from primary screens while preserving 100% of underlying Room database tables, DAOs, and services.

---

## 1. Summary of Decisions

| Category | Action | Rationale |
| :--- | :--- | :--- |
| **Tasbih (Digital & Beads)** | **MERGE** | Consolidate 3 separate tasbih interfaces into 1 unified screen under `Ibadah > Tasbih` with a 4-mode switcher (`3D Beads`, `Tally Counter`, `Modern Ring`, `Blind Tap`). Preserves `TasbihSessionEntity` & `DhikrEntity`. |
| **Prayer Tracking & Adhkar** | **MERGE** | Move 5-waqt salah tracking, Jamat vs Munfarid status, and post-prayer Adhkar into a cohesive layout under `Ibadah > Salah & Adhkar`. |
| **Muhasabah & Diary** | **MERGE** | Unified under `Life > Reflect`. The separate menu shortcut links directly to this screen. Preserves `ReviewEntity` and `MuhasabahItemEntity`. |
| **Prophets Content** | **MERGE & STRUCTURE** | Grouped under `Deen`: Tab 1 = `নবীদের সিলসিলা` (Interactive 25-Prophet Chronology Tree), Tab 2 = `নবীদের ঘটনা` (Detailed Biographical Stories & Lessons). Preserves `ProphetLifestyleService` and Seerah data. |
| **Quran Reader & PDF** | **MERGE** | Unified in `Quran` tab with a seamless mode switcher: `Digital Reader (মুসহাফ)` / `15-Line Hafezi PDF` / `Noorani Qaida` / `Audio Library` / `Khatm Planner`. Preserves `QuranLastReadEntity`, `QuranBookmarkEntity`, and `QuranGoalEntity`. |
| **Settings & District Picker** | **KEEP & RELOCATE** | Kept intact but removed from the main prayer card face. Accessible via top-bar header pill (`ঢাকা ▼`) or `Menu` drawer. |
| **Legacy Cluttered Controls** | **REMOVE FROM UI** | Redundant duplicate action buttons (e.g. 3 different entry points for tasbih in home and amal) removed in favor of the prototype's clean, unified architecture. Underlying database records remain 100% untouched. |

---

## 2. Detailed Screen-by-Screen Breakdown

### 2.1 Tab 1: Home (হোম)
- **KEPT:**
  - Dynamic Islamic & Gregorian Date Header with District selector.
  - Emerald Hero Card with next prayer countdown, 60s progress arc, and Sahri/Iftar timing.
  - 5-Waqt Salah Quick Toggle strip (Fajr, Dhuhr, Asr, Maghrib, Isha).
  - Quick Action Pills (Tasbih, Quran, Dua, Qibla).
  - Daily Inspiration Hadith / Ayah card with copy & share actions.
  - Jannat Garden (আমল বাগান) micro-progress bar.
- **MERGED:**
  - Focus session shortcut embedded as a contextual quick card.
- **REMOVED FROM HOME VIEW:**
  - Heavy multi-step settings and raw GPS coordinates (moved to Menu/Settings dialog).

### 2.2 Tab 2: Ibadah (ইবাদত)
- **KEPT:**
  - 4-Mode Interactive Tasbih (`বিডস (3D)`, `ট্যালি কাউন্টার`, `রিং ডায়াল`, `ব্লাইন্ড মোড`).
  - Morning & Evening Adhkar with progress tracking and benefits.
  - 5-Waqt Salah detailed logging (Jamat, Munfarid, Qaza).
  - Fasting & Ramadan Tracker (Sehri / Iftar countdown).
- **MERGED:**
  - Combined `AmalScreen.kt` and `PrayerTrackerScreen.kt` sub-features into prototype's subtabs (`সালাত`, `তাসবীহ`, `আযকার`, `রোজা`).
- **REMOVED FROM MAIN VIEW:**
  - Raw prayer calculation parameter tweaking forms (moved to Menu > Prayer Settings).

### 2.3 Tab 3: Quran (কুরআন)
- **KEPT:**
  - Digital Surah & Ayah Mus-haf reader with Bengali translation and transliteration.
  - 15-Line Hafezi Quran PDF viewer with pinch-to-zoom and jump-to-page.
  - Noorani Qaida basic tajweed learning cards.
  - Media3 Background Quran Audio player with reciter selection.
  - Khatm Quran reading target tracker.
- **MERGED:**
  - All Quran modalities unified under a single tab with subtab chips (`ডিজিটাল`, `হাফেজী PDF`, `নূরানী কায়দা`, `অডিও`, `খতম`).
- **PRESERVED DATA:**
  - `QuranBookmarkEntity`, `QuranLastReadEntity`, `QuranGoalEntity`.

### 2.4 Tab 4: Life (জীবন)
- **KEPT:**
  - Time-based 4 Routine Segments (ভোর ও সকাল, কর্মব্যস্ত দুপুর, সন্ধ্যা ও পরিবার, রাতের প্রস্তুতি).
  - Custom Routine Builder dialog (`+ রুটিন যোগ করুন`).
  - Daily Target & Habit Checklist.
  - Focus Session (Pomodoro timer with Islamic dhikr intervals).
  - 4-7-8 Breathing Dial (starting from top 12 o'clock, 4s inhale, 7s hold, 8s exhale with pulsing halo).
  - Evening Muhasabah (আত্মপর্যালোচনা reflection journal).
- **MERGED:**
  - Daily habits and micro-amals into the routine checklist stream.
- **PRESERVED DATA:**
  - `RoutineEntity`, `TaskEntity`, `HabitEntity`, `FocusSessionEntity`, `ReviewEntity`.

### 2.5 Tab 5: Deen (দ্বীন)
- **KEPT:**
  - 25 Prophets' Silsila (নবীদের সিলসিলা chronology tree from Adam (AS) to Muhammad (SM)).
  - Prophet Biographical Stories & Lessons (নবীদের ঘটনা).
  - 99 Names of Allah with audio pronunciation, meanings, and interactive memorization challenge.
  - Islamic Quiz Hub with categorized question bank.
  - 55+ Masnun Duas with Arabic text, pronunciation, translation, and reference.
  - Daily Hadith collections (Bukhari, Muslim, Tirmidhi).
- **MERGED:**
  - Unified into `দ্বীন` (Deen Hub) with subtab chips (`সিলসিলা`, `নবী কাহিনী`, `৯৯ নাম`, `কুইজ`, `দু'আ`, `হাদিস`).
- **PRESERVED DATA:**
  - `AcademyProgressEntity`, `FavoriteDuaEntity`, `QuizScoreEntity`.

### 2.6 Secondary Menu (মেনু ও সেটিংস)
- **KEPT:**
  - Qibla Compass.
  - Zakat Calculator.
  - 64 District Location Selector.
  - Room Database Backup & JSON Export/Import.
  - App Settings (Calculation methods, Juristic school, Dark/Light theme toggle).
- **STRUCTURE:**
  - Accessible via top-bar avatar/icon or Deen utility link. Never as a 6th bottom tab.

---

## 3. Data Protection Guarantee
No database tables, columns, or DAOs are pruned or altered. All existing models remain fully active and bound to the new Compose presentation layer.
