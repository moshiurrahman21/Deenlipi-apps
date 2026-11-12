# Sprint 3.5 Execution Plan — Complete Ramadan Special Mode

**Branch:** `sprint/3.5-ramadan-mode` (from `v3.4-stable`)  
**Goal:** Deliver a complete, authentic, astronomical-schedule-aware **Ramadan Special Mode (রমজান বিশেষ মোড)** covering live Sehri & Iftar countdowns, crescent-sighting day offset (`±২` দিন), daily fasting/worship tracking, inclusive Taraweeh tracker, 30-Juz Khatam planner, Last-10-Nights / Laylatul Qadr companion, verified Duas, Room DB `v12 -> v13`, and Backup/Restore `1..13` compatibility.

---

## 1. Non-Negotiable Guardrails
1. **No fabricated Niyyah formulas or weak (`Da'if`) Hadith:** Clearly explain Niyyah is an intention of the heart (Sahih al-Bukhari 1); include only verified authentic supplications (e.g., Abu Dawud 2357 Hassan, Tirmidhi 3513 Sahih, Bukhari 1923, Muslim 1095).
2. **Respectful Fiqh Inclusivity:** Taraweeh tracker supports flexible Rakat counts (`0..20+`, presets for 8 and 20 Rakat) and advises 5-10 min caution buffer before Fajr Adhan alongside Islamic Foundation advisory note.
3. **Non-Destructive Database Migration (`12 -> 13`):**
   - Preserve every row of existing user data.
   - Export Room schema `app/schemas/com.example.data.DinlipiDatabase/13.json`.
   - Maintain Backup/Restore backward compatibility for versions `1..13`.
4. **Preserve Existing Architecture & Domain Separation:**
   - Reuse `PrayerTimesService.computeDayPrayerEpochs` (64 districts + optional GPS coordinates) for Sehri end (Fajr) & Iftar start (Maghrib).
   - Keep `JannahGardenService` strictly tied to its 5 verified Dhikrs.

---

## 2. Implementation Scope

### A. Data Layer (`DB v12 -> v13`, Backup `13`)
- `AppConfig.kt`: `BACKUP_SCHEMA_VERSION = 13`, add `RAMADAN_ADVISORY_NOTE`.
- `Entities.kt`:
  - `AppSettingsEntity`: add `ramadanModeEnabled: Boolean = false`, `ramadanHijriDayOffset: Int = 0`.
  - Add `RamadanDayLogEntity` (`tableName = "ramadan_day_logs"`, `@PrimaryKey dateKey: String`):
    `ramadanDayNumber`, `fastingCompleted`, `sehriHad`, `iftarSupplicated`, `taraweehRakat`, `tahajjudDone`, `charityDone`, `quranJuzCompleted`, `note`, `updatedAt`.
- `DinlipiDao.kt`, `DinlipiDatabase.kt` (`MIGRATION_12_13`, `version = 13`), `BackupRestoreService.kt`, `DinlipiRepository.kt`:
  - CRUD + flows (`ramadanDayLogsFlow`, `toggleRamadanField`, `updateTaraweehRakat`, `updateQuranJuzCompleted`).

### B. Ramadan Domain Engine (`RamadanService.kt`)
- `computeRamadanCalendarInfo(nowMillis, hijriDayOffset)`: Hijri date arithmetic in `Asia/Dhaka` + local moon-sighting offset (`-2..+2`).
- `computeScheduleSummary(nowMillis, settings)`: Today Fajr (Sehri ends), Today Maghrib (Iftar), Tomorrow Fajr, active phase (`BEFORE_SEHRI`, `FASTING_TO_IFTAR`, `AFTER_IFTAR_TO_TOMORROW_SEHRI`), formatted countdown `HH:MM:SS` in Bengali digits, fasting progress fraction.
- `computeOverallStats(logs, quranGoal, quranHistory, quranDailyAyahProgress)`: fasted days, total Taraweeh sessions/rakats, charity days, Quran Khatam estimate.
- `verifiedRamadanReferences`: Primary-source Iftar dua, Laylatul Qadr dua, Sahoor virtue, Niyyah principle.

### C. ViewModel & UI Integration
- `DinlipiViewModel.kt`: Add `ramadanSummary` & `ramadanLogs` flows to `DinlipiUiState`, expose toggle/update actions.
- `RamadanScreen.kt`: Complete dedicated screen with:
  1. Live Sehri & Iftar Countdown Card + Moon-sighting day adjustment + Laylatul Qadr Odd-Night Banner (`day >= 21`).
  2. Today's Fasting, Sahoor, Iftar, Tahajjud & Sadaqah Checklist.
  3. Inclusive Taraweeh Tracker (`৮`, `১২`, `২০` presets + `±২` steppers).
  4. Ramadan Quran Khatam Tracker (integrates with `QuranGoalEntity` & links directly to Quran Reader).
  5. 30-Day Ramadan Log Summary & Calendar strip.
  6. Verified Duas & Niyyah Note + disclaimer.
- Entry points in `HomeScreen.kt` (`home_ramadan_card` when active/Ramadan month), `AmalScreen.kt` (`islamic_corner_ramadan_card`), `ProfileScreen.kt` (`profile_ramadan_switch`), and `MainActivity.kt` (`activeFullScreen == "ramadan_mode"`).

---

## 3. Planned Automated Tests (`Sprint35RamadanTest.kt`)
1. Astronomical Sehri/Iftar schedule & all 3 countdown phases + Bangladesh district vs Dhaka calculation consistency.
2. Hijri calendar conversion & `±2` crescent-sighting offset + Laylatul Qadr odd-night detection (`21, 23, 25, 27, 29`).
3. Non-destructive Room migration `12 -> 13` test preserving existing settings, habits, and favorite duas + Backup/Restore `v1..v13` compatibility.
4. Verified Islamic reference checks (no weak narrations, explicit Niyyah-in-heart note).
5. Robolectric Compose UI tests across Light & Dark themes on `RamadanScreen`, `HomeScreen` (when Ramadan mode enabled), `AmalScreen` Islamic Corner card, and `ProfileScreen` switch under `320dp` + `1.3f` font scale.

