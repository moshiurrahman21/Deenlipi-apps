# Dinlipi (দিনলিপি) — Database Schema, Migration & Backup/Restore Audit (Sprint 2.9)

- **Branch:** `sprint/2.9-audio-content-integrity-production-qa`
- **Audit Date:** 2026-11-11
- **Database Name:** `dinlipi_local.db`
- **Room Schema Version:** `11` (`app/schemas/com.example.data.DinlipiDatabase/1.json` .. `11.json`)
- **Backup Format Version:** `AppConfig.BACKUP_SCHEMA_VERSION = 11` (backwards-compatible restore across versions `1..11`)

---

## 1. Non-Destructive Room Policy & Entities Overview

- `DinlipiDatabase.getInstance(...)` explicitly forbids `fallbackToDestructiveMigration()` (preserving all local user data across every upgrade).
- All `26` Room `@Entity` tables verified against `11.json`:
  - `app_settings`, `deeds`, `habits`, `habit_logs`, `goals`, `tasks`, `routines`, `routine_logs`, `reviews`, `savings_goals`, `savings_deposits`, `prayer_records`, `sunnah_records`, `quran_bookmarks`, `quran_history`, `quran_last_read`, `quran_goals`, `after_prayer_amal_logs`, `dhikrs`, `tasbih_sessions`, `morning_evening_adhkar_logs`, `garden_plants`, `garden_activities`, `focus_sessions`, `active_focus_session`, `quran_daily_ayah_progress`.

---

## 2. Full Migration Chain (`1 -> 11`)

Every single migration object is registered in `DinlipiDatabase.getInstance(...)`:

| Migration | Schema Changes | Destructive Ops? |
|---|---|---|
| `MIGRATION_1_2` | Added `darkThemeEnabled` (`INTEGER NOT NULL DEFAULT 0`) to `app_settings` | None |
| `MIGRATION_2_3` | Created `prayer_records` & `sunnah_records` with unique `(date, prayerKey)` / `(date, sunnahKey)` indices | None |
| `MIGRATION_3_4` | Created `quran_bookmarks`, `quran_history`, `quran_last_read`, `quran_goals` | None |
| `MIGRATION_4_5` | Added `prayer_records.note`, prayer/amal notification columns on `app_settings`, created `after_prayer_amal_logs` | None |
| `MIGRATION_5_6` | Created `dhikrs`, `tasbih_sessions`, and `morning_evening_adhkar_logs` | None |
| `MIGRATION_6_7` | Added garden columns to `app_settings`, created `garden_plants` & `garden_activities` (`dedupKey` unique index) | None |
| `MIGRATION_7_8` | Added focus goal/notification columns on `app_settings`, created `focus_sessions` (`dedupKey` unique) & `active_focus_session` | None |
| `MIGRATION_8_9` | Added wellbeing & Pomodoro settings to `app_settings`, `sessionPhase`/`pomodoroCycleCount` on `active_focus_session`, created `quran_daily_ayah_progress` | None |
| `MIGRATION_9_10` | Added `tasbihCompletionSoundEnabled`, `quranArabicFontStyle`, `lastAudioType`, `lastAudioTrackId`, `lastAudioReciterId`, `lastAudioSurahNumber`, `lastAudioPositionMs` to `app_settings` | None |
| `MIGRATION_10_11` | **Sprint 2.9:** Added `useGpsCoordinates` (`INTEGER NOT NULL DEFAULT 0`), `gpsLatitude` (`REAL`), `gpsLongitude` (`REAL`) to `app_settings` | None |

### Automated Migration Verification Coverage
- **Direct v10 -> v11:** `Sprint29RobolectricTest.roomMigration_10to11_preservesAllUserRowsAndAppliesGpsDefaults` creates an authentic v10 SQLite schema, seeds settings (`quranArabicFontStyle = "HAFIZI"`, audio resume state), bookmarks, and focus sessions, and upgrades solely via `MIGRATION_10_11`.
- **Chained Historical Upgrades:** `Sprint25GardenRobolectricTest`, `Sprint26FocusRobolectricTest`, `Sprint27RobolectricTest`, and `Sprint28RobolectricTest` all register `MIGRATION_10_11` cleanly alongside earlier migrations (`6->11` and `7->11`).

---

## 3. Concurrency, Race Condition & Backup Hardening (Sprint 2.9)

### 3.1 Concurrent `app_settings` Write Race Eliminated ([`DinlipiRepository.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/data/repositories/DinlipiRepository.kt))
- **Defect Discovered:** `DinlipiViewModel.persistLastAudioPlayback` executes `repository.updateSettings` on `Dispatchers.IO`, while user toggles (theme, GPS location, notifications, reminders) execute on `Main` via `viewModelScope.launch`. Without serialization, two overlapping read-modify-write cycles could clobber unrelated fields.
- **Fix Applied:** Added a `settingsMutex = Mutex()` inside `DinlipiRepository` and wrapped `updateSettings(transform)` inside `settingsMutex.withLock { ... }`.
- **Test Verification:** `Sprint29RobolectricTest.repository_concurrentSettingsMutexAndDeduplicatedRestoreWorkSafely` runs 10 concurrent audio progress writes on `Dispatchers.IO` alongside UI/GPS writes on `Dispatchers.Default` and verifies zero lost updates.

### 3.2 Backup Validation & Idempotent Restore Hardening ([`BackupRestoreService.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/services/BackupRestoreService.kt))
1. **Schema Range Updated:** Accepts `schemaVersion in 1..11` (supporting older exports seamlessly).
2. **GPS Bounds & Finiteness Validation:** `validateAndPreviewBackup` rejects any non-finite or out-of-range coordinates (`gpsLatitude !in -90.0..90.0` or `gpsLongitude !in -180.0..180.0`) and invalid audio Surah (`!in 1..114`) / negative playback offsets (`< 0L`).
3. **Consistency Sanitization on Restore:** `applyRestore` coerces `useGpsCoordinates = false` and clears `gpsLatitude`/`gpsLongitude` if `useGpsCoordinates = true` lacks finite valid coordinates.
4. **Unique-Constraint Deduplication on Restore:** Added `.distinctBy` across every table inside `replaceAllDataTransaction(...)` (`deeds`, `habits`, `habitLogs`, `goals`, `tasks`, `routines`, `routineLogs`, `reviews`, `savingsGoals`, `savingsDeposits`, `prayerRecords`, `sunnahRecords`, `quranBookmarks`, `quranHistory`, `afterPrayerAmalLogs`, `dhikrs`, `tasbihSessions`, `morningEveningAdhkarLogs`, `gardenPlants`, `gardenActivities`, `focusSessions`, `quranDailyAyahProgress`), preventing `SQLiteConstraintException` on malformed/duplicated backups or repeated restores.

### 3.3 Android Auto-Backup & Device Transfer Rules Hardened
- Replaced template `TODO` comments in [`backup_rules.xml`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/res/xml/backup_rules.xml) and [`data_extraction_rules.xml`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/res/xml/data_extraction_rules.xml) with explicit `<include domain="database" path="dinlipi_local.db" />` and `<include domain="sharedpref" path="." />` across both `<cloud-backup>` and `<device-transfer>`, referenced properly in [`AndroidManifest.xml`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/AndroidManifest.xml).
- Ephemeral UI-only fields (`wellbeingLastLimitNotifiedDate`, `wellbeingBannerDismissedDate`) remain sanitized across JSON exports/restores.

