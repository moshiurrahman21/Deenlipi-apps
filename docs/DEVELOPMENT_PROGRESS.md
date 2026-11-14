# Dinlipi (দিনলিপি) — Development Progress Ledger

## Baseline Summary (Verified Before Sprint 3.3)

- **Sprint 3.0 & 3.1 (`5b47d1e` / `v3.1-stable`):** Typography (`NotoSerifBengali` / `HindSiliguri` / `ScheherazadeNew` / verified Arabic script rendering), Quran JSON integrity fixes, Bismillah de-duplication, Dark/Light contrast polish, Media3 foreground audio lifecycle split (`dismissMiniPlayer()` vs `stopPlayback()` vs `reconnectIfServiceRunning()`).
- **Sprint 3.2 (`8a49430dde8acfde26dee9e617fd2fe2afdb8bbf`, tag `v3.2-stable`):**
  - Fixed Goal Setting Plus (`+`) icon visibility, touch target responsiveness, and Dark/Light theme contrast in `MyLifeScreen.kt` and `AmalScreen.kt`.
  - Added automated UI/functional verification in `app/src/test/java/com/example/Sprint32GoalSettingTest.kt` (`135/135` unit/Robolectric tests passing across `16` XML suites at sprint close, `lintDebug` 0 errors, `app-debug.apk` `26,701,641` bytes).
  - External backup verified at `C:\Users\mdmos\Downloads\dinlipi-backups\dinlipi-sprint-3.2-stable.zip` (`2,690,057` bytes, `304` entries, SHA-256 `C8DF9CF830A2D1A659A5A96476A7F8FBC71A4EF0CD210F9E21D3E79A5573C360`).

## Current Sprint Execution History

- **Sprint 3.3 (`v3.3-stable`, DB `v12`, Backup Schema `12`):**
  - Replaced `/content/dua` placeholder in `AmalScreen.kt` with full interactive `MasnunDuaScreen.kt` and added Home shortcut in `HomeScreen.kt`.
  - Delivered 28 primary-source-verified Masnun Duas across 9 categories in `MasnunDuaService.kt` (audited in `docs/ISLAMIC_CONTENT_AUDIT.md`), search/category/favorites persistence (`FavoriteDuaEntity`), and duplicate-safe Add-to-Amal target configuration (`HabitEntity.sourceDuaId`).
  - Added non-destructive `MIGRATION_11_12` (`app/schemas/com.example.data.DinlipiDatabase/12.json`) and backward-compatible Backup/Restore `1..12`.
  - Verification (`141/141` tests across `17` XML suites, `lintDebug` `0 errors, 166 warnings`, `app-debug.apk` `26,069,813` bytes).
- **Sprint 3.4 (`v3.4-stable`, DB `v12`, Backup Schema `12`):**
  - Added pure non-punitive `GamificationService.kt` (5 `NoorLevel` tiers, 5 daily missions, 4 weekly missions, 8 achievement milestones, ethical disclaimer).
  - Wired reactive computation into `DinlipiViewModel.kt`, compact `HomeGamificationShortcutCard` on `HomeScreen.kt`, and `"মিশন ও অর্জন"` subtab (`index = 3`) in `ProgressScreen.kt` with strictly separated `"জান্নাতের বাগান"` and `"জীবনের বাগান"` navigation buttons.
  - Added `Sprint34GamificationTest.kt` (`146/146` tests across `18` XML suites, `lintDebug` `0 errors, 166 warnings`, `app-debug.apk` `26,367,374` bytes).
- **Sprint 3.5 (`v3.5-stable`, DB `v13`, Backup Schema `13`):**
  - Built `RamadanService.kt` (Hijri arithmetic with `±2` offset, Last-10-Nights & Laylatul Qadr markers, astronomical 3-phase Sehri/Iftar countdown, verified primary-source Ramadan guidance excluding `Da'if`).
  - Added `MIGRATION_12_13` (`app/schemas/com.example.data.DinlipiDatabase/13.json`), `RamadanDayLogEntity` (`ramadan_day_logs`), `ALL_MIGRATIONS` export in `DinlipiDatabase.kt`, and backward-compatible `BackupRestoreService` (`1..13`).
  - Delivered `RamadanScreen.kt`, `ramadan_mode` route in `MainActivity.kt`, and entry cards/switches in `HomeScreen`, `AmalScreen`, and `ProfileScreen`.
  - Verification (`153/153` tests across `19` XML suites, `lintDebug` `0 errors, 166 warnings`, `app-debug.apk` `26,381,453` bytes).
- **Sprint 3.6 (`v3.6-stable`, DB `v14`, Backup Schema `14`):**
  - Built `ReflectionWellbeingService.kt` (Muhasabah streaks/ratios/mood average, Today's Self-Check & Digital Wellbeing snapshot, gratitude/improvement templates, primary-source Quran/Hadith guidance).
  - Extended `ReviewEntity` (`moodLevel`, `gratitudeNote`), added `MIGRATION_13_14` (`app/schemas/com.example.data.DinlipiDatabase/14.json`), updated `BackupRestoreService.kt` (`1..14`), and added duplicate-safe `convertImprovementToTask`/`Habit` in `DinlipiRepository.kt`.
  - Upgraded `DailyReviewSubScreen` in `ProgressScreen.kt`, added `HomeReflectionWellbeingCard` on `HomeScreen.kt`, resolved the `Sprint36ReflectionWellbeingTest` main-looper deadlock, and verified sequentially (`158/158` tests across `20` suites, `lintDebug` `0 errors, 166 warnings`, `app-debug.apk` `26,481,451` bytes).
- **Sprint 3.7 (`v3.7-stable`, DB `v14`, Backup Schema `14`):**
  - Unified all cross-module transitions: singleTop MainActivity with `onNewIntent`, `NotificationDeepLink` with direct subtab routing in `ReminderService.kt`, subtab targeting for Pending Nudge items (`HomeScreen.kt`), overlay clearing on Garden module navigation, and full ViewModel runtime state re-sync on backup restore/fresh reset.
  - Added comprehensive `Sprint37IntegrationQaTest.kt` with 6 exhaustive suites (v1..v14 real SQLite migration chain, 28-entity full backup round-trip, notification deep-linking, domain guardrails, 320dp 1.3x font scale UI under Light and Dark themes).
  - Verified sequentially (`164/164` tests across `21` suites, `lintDebug` `0 errors, 166 warnings`, `app-debug.apk` `26,485,972` bytes).
- **Sprint 3.8 (`v3.8-stable`, DB `v14`, Backup Schema `14`):**
  - Hardened `app/proguard-rules.pro` with explicit retention for Moshi `@JsonClass` models and `*JsonAdapter` classes.
  - Executed R8 release minification (`:app:minifyReleaseWithR8`) with `isMinifyEnabled = true` and `isShrinkResources = true` — passed cleanly with 0 bytecode/reflection issues and generated production mapping outputs.
  - Executed `:app:lintVitalRelease` — passed with 0 fatal lint issues.
  - Added `Sprint38ReleaseReadinessTest.kt` verifying production manifest, Room schema completeness (1..14), privacy protection in share cards, and authentic Islamic content datasets.
  - Executed full test suite (`168/168` tests passed across `22` suites, `lintDebug` 0 errors, debug APK `26,485,972` bytes).
  - Documented release signing guide and physical device manual QA protocol. Release pipeline is fully primed for user sign-off.
- **Sprint 3.9 (`v3.9-stable`, DB `v14`, Backup Schema `14`):**
  - Completed all 6 core UI polish items: NextPrayerHomeCard click navigation to prayer tracker, circular countdown seconds indicator (`"xx সে"`), morning/evening Adhkar interactive inline tap counter (`adhkar_inline_counter_card`), gentle floating in-app reminder overlay (`in_app_reminder_overlay_card`), Sadaqah savings deposit button label (`"জমা"`), and clean reflection UI removal from Home and Progress navigation with 100% preservation of `ReviewEntity` and Room data.
  - Added `Sprint39UiPolishTest.kt` with 7 dedicated Robolectric UI/functional tests.
  - Executed full test suite (`175/175` tests passed across `23` suites, `lintDebug` 0 errors, `lintVitalRelease` 0 fatal issues, debug APK `26,485,987` bytes).
  - External backup verified at `dinlipi-sprint-3.9-stable.zip`. Locked Islamic Knowledge Academy for Sprint 3.10.
- **Sprint 3.10 (`v3.10-stable`, DB `v15`, Backup Schema `15`):**
  - Designed and delivered the **Islamic Knowledge Academy (ইসলামিক একাডেমি)**: a Duolingo-inspired gamified Islamic micro-learning system with a zig-zag winding visual roadmap across 3 Units (Aqeedah, Salah & Taharah, Quran & Tajweed).
  - Authored 8 rich interactive lessons with RTL Arabic calligraphy focus cards, verified primary-source Quran and Sahih Hadith citations, interactive quizzes with immediate feedback, and celebration dialogues with XP rewards.
  - Implemented offline spaced repetition engine (`IslamicAcademyService.kt`) with SuperMemo SM-2 interval expansion, XP level progression, streak tracking, and revision alerts.
  - Added Room schema migration `MIGRATION_14_15`, `AcademyProgressEntity` (`academy_progress` table, `15.json`), and full backup/restore serialization.
  - Connected shortcuts via `HomeIslamicAcademyCard` on `HomeScreen.kt` and `amal_academy_entry` on `AmalScreen.kt`.
  - Added `Sprint310IslamicAcademyTest.kt` (8 comprehensive automated tests).
  - Passed all Quality Gates: 183/183 unit tests passing, `lintDebug` 0 errors, `assembleDebug` (27,969,678 bytes, SHA-256: `968C20CCB4B79C834AB03C74899EE4AADAF964C8895D606DF27B1A2891BF5006`), and `lintVitalRelease` 0 fatal issues. Tagged `v3.10-stable`.
- **Sprint 3.11 (`v3.11-stable`, DB `v15`, Backup Schema `15`):**
  - Designed and implemented **Quran, Masnun Dua & Eid Visual Social Share Cards**: 1080x1080 social media share card generator with 5 customizable Islamic themes (`EMERALD_GOLD`, `WARM_CREAM`, `DARK_CALLIGRAPHY`, `GEOMETRIC`, `DAWN_GRADIENT`).
  - Added direct Ayah sharing in `QuranReaderScreen.kt` (`ayah_share_btn_${ayah.numberInSurah}`) preloading Arabic, Bengali translation, and Surah reference.
  - Added direct Dua sharing in `MasnunDuaScreen.kt` (`dua_share_${dua.id}` and `dua_detail_share_${dua.id}`) preloading Arabic, transliteration, Bengali meaning, and authentic reference.
  - Added verified authentic Eid Mubarak greetings and Takbirat of Tashreeq with customizable sender greeting notes ("শুভেচ্ছান্তে: ...").
  - Upgraded `ShareCardDialog.kt` with live preview, category filtering chips, and 1-tap social sharing (Android Sharesheet via FileProvider) and gallery export (Pictures/Dinlipi via MediaStore).
  - Added `Sprint311ShareCardsTest.kt` (8 comprehensive automated tests).
  - Passed all Quality Gates: 191/191 unit tests passing, `lintDebug` 0 errors, `assembleDebug` (27,979,256 bytes, SHA-256: `BFF8DB9EB51180F8128682BA5D7163B39475845597231F6851FB61FAEF418219`), and `lintVitalRelease` 0 fatal issues. Tagged `v3.11-stable`.




