# DINLIPI — DATABASE INTEGRITY & SAFETY PLAN
**Current Room Database Version:** 16  
**Entities Active:** 28 Entities  
**DAOs Active:** 12 DAOs  

---

## 1. Golden Rules of Database Safety

1. **ZERO SCHEMA ALTERATION FOR UI MODERNIZATION**:
   The transformation from legacy screens to the prototype interface is strictly an **architectural presentation refactor**. All required data models (`PrayerRecordEntity`, `TasbihSessionEntity`, `DhikrEntity`, `RoutineEntity`, `TaskEntity`, `HabitEntity`, `FocusSessionEntity`, `ReviewEntity`, `QuranBookmarkEntity`, `QuranLastReadEntity`, `QuranGoalEntity`, `AcademyProgressEntity`, `FavoriteDuaEntity`, `AppSettingsEntity`) are already present in Room Database v16.
   *No database version bump or migration is needed.*

2. **PRESERVE COMPLETE MIGRATION CHAIN**:
   Every migration in `DinlipiDatabase.kt` (`MIGRATION_1_2` through `MIGRATION_15_16`) must remain 100% untouched.

3. **ZERO DESTRUCTIVE MIGRATIONS**:
   `fallbackToDestructiveMigration()` must NEVER be invoked. User records, past prayer logs, and custom routines must never be wiped or replaced with dummy data.

4. **OFFLINE BACKUP AND RECOVERY**:
   The app's existing `BackupRestoreService.kt` and `DatabaseBackupHelper.kt` remain intact to export and import user databases safely via JSON/SQLite snapshots.

---

## 2. Active Entity Inventory (28 Tables Protected)

| Category | Entities Covered | Protection Strategy |
| :--- | :--- | :--- |
| **Prayer & Adhkar** | `PrayerRecordEntity`, `PrayerStreakEntity`, `DhikrEntity`, `TasbihSessionEntity`, `MorningEveningAdhkarLogEntity` | Read/write via `DinlipiDao` with existing StateFlow |
| **Quran** | `QuranBookmarkEntity`, `QuranLastReadEntity`, `QuranGoalEntity`, `QuranReadingProgressEntity` | Read/write via `QuranDao` |
| **Life & Routines** | `RoutineEntity`, `TaskEntity`, `HabitEntity`, `HabitLogEntity`, `FocusSessionEntity`, `ReviewEntity`, `MuhasabahItemEntity` | Read/write via `TaskDao`, `HabitDao`, `RoutineDao` |
| **Islamic Academy & Dua** | `AcademyProgressEntity`, `FavoriteDuaEntity`, `QuizScoreEntity`, `IslamicQuoteEntity` | Read/write via `AcademyDao`, `DuaDao` |
| **Settings & Profile** | `AppSettingsEntity`, `UserProfileEntity`, `NotificationPrefEntity` | Read/write via `SettingsDao` |

---

## 3. Pre-Deployment Database Verification Protocol
Before any APK build or release:
1. Run `./gradlew.bat testDebugUnitTest` to execute the full suite of Room DAO unit tests.
2. Verify migration test suite `DinlipiDatabaseMigrationTest.kt` passes.
3. Verify that all 299 existing tests pass cleanly without regression.
