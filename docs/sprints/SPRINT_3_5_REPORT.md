# Sprint 3.5 Final Report — Complete Ramadan Special Mode

**Sprint:** 3.5  
**Title:** Complete Ramadan Special Mode (Astronomical Sehri/Iftar Countdown, Hijri Adjustment, Ramadan Checklist, Taraweeh & 30-Juz Khatam Tracker)  
**Branch:** `sprint/3.5-ramadan-mode` (branched from `v3.4-stable`)  
**Backup Branch / Tag:** `dinlipi-sprint-3.5-stable` / `v3.5-stable`  
**Room Database Version:** `13` (`MIGRATION_12_13`, `app/schemas/com.example.data.DinlipiDatabase/13.json`)  
**Backup Schema Version:** `13` (backward-compatible with schemas `1..13`)

---

## 1. Sprint Objective & Delivered Scope

1. **Ramadan Domain Engine & Hijri Calendar (`RamadanService.kt`):**
   - Implemented deterministic tabular Hijri conversion (`gregorianToHijri`, `computeRamadanCalendarInfo`) with user-configurable moon-sighting offset (`ramadanHijriDayOffset` clamped to `-2..+2`).
   - Added automatic Ramadan window detection plus Last-10-Nights (`21..30`) and Odd-Night / Laylatul Qadr (`21, 23, 25, 27, 29`) indicators.
   - Reused `PrayerTimesService.computeDayPrayerEpochs` to calculate 3-phase daily **Sehri & Iftar Countdown** (`BEFORE_SEHRI`, `FASTING_TO_IFTAR`, `AFTER_IFTAR_TO_TOMORROW_SEHRI`) formatted cleanly in Bengali (`BengaliFormat.formatCountdownBn`).
   - Added aggregate `RamadanOverallStats` (fasting days, total Taraweeh rakats, Juz completed out of 30, Tahajjud nights, Sadaqah days, Laylatul Qadr odd nights) and 4 verified primary-source references (`Abu Dawud 2357 Hasan`, `Jami at-Tirmidhi 3513 Sahih`, `Sahih al-Bukhari 1923 & Sahih Muslim 1095 Sahih`, `Sahih al-Bukhari 1 & Sahih Muslim 1907 Sahih` — excluding `Da'if` narrations and fabricated formulas).

2. **Non-Destructive Room Persistence (`v12 -> v13`) & Backup Compatibility:**
   - Added `ramadanModeEnabled` and `ramadanHijriDayOffset` to `AppSettingsEntity` (`Entities.kt`) and new `RamadanDayLogEntity` (`tableName = "ramadan_day_logs"`).
   - Exported `ALL_MIGRATIONS` and implemented `MIGRATION_12_13` in `DinlipiDatabase.kt`, generating `app/schemas/com.example.data.DinlipiDatabase/13.json` (`75,456` bytes).
   - Updated `DinlipiDao.kt` (`observeAllRamadanDayLogs`, `getAllRamadanDayLogsOnce`, `upsertRamadanDayLog`, `insertRamadanDayLogs`, `clearRamadanDayLogs`, `replaceAllDataTransaction`), `DinlipiRepository.kt`, and `BackupRestoreService.kt` (`BACKUP_SCHEMA_VERSION = 13`, bounds validation for offset/rakat/juz, backward compatibility with v1..v12 payloads).
   - Standardized migration tests (`Sprint25`..`Sprint29`, `Sprint33`) to run `.addMigrations(*DinlipiDatabase.ALL_MIGRATIONS)`.

3. **ViewModel & UI Integration (`DinlipiViewModel.kt`, `RamadanScreen.kt`, `HomeScreen.kt`, `AmalScreen.kt`, `ProfileScreen.kt`, `MainActivity.kt`):**
   - Added reactive `ramadanCalendar`, `ramadanSchedule`, `ramadanLogs`, and `ramadanStats` state + user actions (`toggleRamadanMode`, `adjustRamadanHijriOffset`, `toggleRamadanChecklistField`, `setRamadanTaraweehRakat`, `setRamadanJuzCompleted`).
   - Built `RamadanScreen.kt` with mode toggle, Hijri `±1` offset controls, Sehri/Iftar phase hero card, Last-10-Nights highlight, daily Ramadan Amal checklist (রোজা, সেহরি, ইফতার দোয়া, তাহাজ্জুদ, সাদাকাহ), inclusive Taraweeh selector (`0..20` including `8/12/20` + stepper), `30`-Juz Khatam progress grid, and primary-source Ramadan guidance cards.
   - Wired entry points in `HomeScreen` (`home_ramadan_card`), `AmalScreen` (`islamic_corner_ramadan_card`), `ProfileScreen` (`profile_ramadan_switch`), and `MainActivity` full-screen route `"ramadan_mode"`.

---

## 2. Files Added & Modified

### Added Files
- `docs/sprints/SPRINT_3_5_PLAN.md`
- `docs/sprints/SPRINT_3_5_REPORT.md`
- `app/schemas/com.example.data.DinlipiDatabase/13.json`
- `app/src/main/java/com/example/services/RamadanService.kt`
- `app/src/main/java/com/example/ui/screens/RamadanScreen.kt`
- `app/src/test/java/com/example/Sprint35RamadanTest.kt`

### Modified Files
- `app/src/main/java/com/example/config/AppConfig.kt`
- `app/src/main/java/com/example/data/Entities.kt`
- `app/src/main/java/com/example/data/DinlipiDao.kt`
- `app/src/main/java/com/example/data/DinlipiDatabase.kt`
- `app/src/main/java/com/example/data/repositories/DinlipiRepository.kt`
- `app/src/main/java/com/example/services/BackupRestoreService.kt`
- `app/src/main/java/com/example/state/DinlipiViewModel.kt`
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt`
- `app/src/main/java/com/example/ui/screens/AmalScreen.kt`
- `app/src/main/java/com/example/ui/screens/ProfileScreen.kt`
- `app/src/main/java/com/example/MainActivity.kt`
- `app/src/test/java/com/example/Sprint25GardenRobolectricTest.kt`
- `app/src/test/java/com/example/Sprint26FocusRobolectricTest.kt`
- `app/src/test/java/com/example/Sprint27RobolectricTest.kt`
- `app/src/test/java/com/example/Sprint28RobolectricTest.kt`
- `app/src/test/java/com/example/Sprint29RobolectricTest.kt`
- `app/src/test/java/com/example/Sprint33MasnunDuaTest.kt`
- `docs/AUTONOMOUS_PROJECT_TRACKER.md`
- `docs/DEVELOPMENT_PROGRESS.md`

---

## 3. Automated Verification & Quality Gate Results

Command executed after final edit:
`.\gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --console=plain`

- **Unit & Robolectric Compose UI Tests (`:app:testDebugUnitTest`):** **19 XML suites, 153/153 tests passed** (`0` failures, `0` errors, `0` skipped), including all 7 tests in `Sprint35RamadanTest`:
  - Astronomical Sehri/Iftar 3-phase countdown & Bengali time formatting
  - Hijri calendar offset (`±2`), Last-10-Nights & Laylatul Qadr flags, primary-source grading integrity
  - ViewModel & Repository CRUD for Ramadan mode, offset adjustment, checklist fields, Taraweeh rakats, and Khatam Juz grid
  - Non-destructive Room migration `12 -> 13` preserving `app_settings` + schema v13 backup & v12 backward compatibility
  - Dark Theme + narrow `320dp` + `1.3f` font scale Compose UI tests across `RamadanScreen`, `HomeScreen`, `AmalScreen`, and `ProfileScreen`
- **Android Lint (`:app:lintDebug`):** **0 errors, 166 warnings** (0 regressions)
- **Debug APK (`:app:assembleDebug`):** `app/build/outputs/apk/debug/app-debug.apk` (**26,381,453 bytes**)

### Verification Scope Notes
- Physical Android device / emulator runtime testing and signed R8 release build verification remain scheduled for Sprint 3.7 / 3.8.

---

## 4. Next Planned Sprint
- **Sprint 3.6 — Reflection, Wellbeing & Life Improvement** (`sprint/3.6-reflection-wellbeing` branched from `v3.5-stable`).
