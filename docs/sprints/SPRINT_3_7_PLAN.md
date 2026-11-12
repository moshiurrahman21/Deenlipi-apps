# Sprint 3.7 Plan & Autonomous Implementation Prompt — Complete App Integration & Full Regression QA

**Sprint:** 3.7  
**Title:** Complete App Integration & Full Regression QA  
**Branch:** `sprint/3.7-integration-qa` (branched from `v3.6-stable` / `b2087084b20954527feb7fb6bea675461bb65a81`)  
**Target Tag / Backup:** `v3.7-stable` / `dinlipi-sprint-3.7-stable.zip`  
**Database Version Target:** `14` (Preserve schema v14; verify full migration chain `v1 -> v14`)

---

## 1. Autonomous Audit Findings

Cross-module inspection of `MainActivity.kt`, `ReminderService.kt`, `DinlipiViewModel.kt`, `GardenScreen.kt`, `HomeScreen.kt`, `AmalScreen.kt`, `DinlipiDatabase.kt`, `BackupRestoreService.kt`, and `AndroidManifest.xml` identified the following integration gaps:

1. **Pending Nudge SubTab Precision (`ReminderService.kt`, `HomeScreen.kt`, `MainActivity.kt`):**
   - `PendingNudgeItem` only carried `targetTabIndex` (without `targetSubTabIndex`), so tapping "এখনই সম্পন্ন করুন →" on a pending Task or Habit could land on the previously active sub-tab instead of `জীবন > কাজ` (`1, 1`) or `আমল > অভ্যাস` (`2, 2`).
2. **Notification Tap Deep-Linking (`AndroidManifest.xml`, `ReminderService.kt`, `MainActivity.kt`):**
   - Notification `PendingIntent` instances used `requestCode = 0` with no target route/tab extras, and `MainActivity` did not handle `launchMode="singleTop"` / `onNewIntent`. Tapping Prayer, Adhkar, Garden, Focus, or Wellbeing notifications did not navigate to the corresponding feature screen.
3. **Garden Module Navigation Guard (`MainActivity.kt`):**
   - `GardenScreen`'s `onNavigateToModule` callback in `MainActivity.kt` should explicitly clear `activeFullScreen = null` in addition to setting tab/subtab so module transitions never remain occluded.
4. **Post-Restore & Post-Reset State Synchronization (`DinlipiViewModel.kt`, `MainActivity.kt`):**
   - After `confirmRestoreBackup(context)` or `resetAllData(context)`, stale in-memory `_wellbeingState`, `_focusPhaseCueEvent`, `_showOverlayNudge`, and `autoCompletedUuidGuard` should be reset, and saved audio bookmarks from restored settings should re-hydrate into `DinlipiAudioController` cleanly.
5. **Full `v1 -> v14` Migration Chain Test Gap (`DinlipiDatabase.kt`):**
   - While partial upgrades (`v6 -> v14`, `v11 -> v14`, `v12 -> v14`, `v13 -> v14`) were tested per sprint, end-to-end SQLite migration from `v1` (`1.json`) through all 13 migrations (`MIGRATION_1_2`..`MIGRATION_13_14`) needed automated verification.

---

## 2. Acceptance Criteria & Planned Changes

1. Fix all 4 integration issues above without changing Room DB version `14` or breaking any existing callback signatures/test tags.
2. Add `app/src/test/java/com/example/Sprint37IntegrationQaTest.kt` verifying:
   - Full `v1 -> v14` Room SQLite migration chain (`ALL_MIGRATIONS`) preserving v1 user records across all legacy tables.
   - Complete v14 backup/restore round-trip covering all entities (Prayers, Sunnah, AfterPrayerAmal, Dhikr, Tasbih, Adhkar, Quran Bookmarks/History/LastRead/Goal/DailyAyah, Gardens, FocusSessions, FavoriteDuas, RamadanLogs, Reviews with mood & gratitude, Settings), malformed input rejection, and privacy isolation (`ShareCardInput`).
   - Notification `Intent` deep-link extraction (`Prayer`, `Morning/Evening Adhkar`, `Garden`, `Focus`, `Wellbeing`), plus `PendingNudgeItem` tab + subtab targeting.
   - Domain guardrails: strict separation of Jannah Garden vs Life Growth Garden, non-punitive Gamification, Islamic primary-source citation discipline, Audio `dismissMiniPlayer()` vs `stopPlayback()` vs `reconnectIfServiceRunning()`.
   - Cross-theme (`Light` + `Dark`), small-screen (`320dp`), and large-font (`1.3f`) Compose UI QA across core integrated screens.
3. Pass sequential verification (`:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`), self-review git diff, and create `v3.7-stable` + external ZIP/manifest/SHA-256 + Physical Device Manual QA checklist.

