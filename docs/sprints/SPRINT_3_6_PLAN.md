# Sprint 3.6 Plan — Reflection, Wellbeing & Life Improvement

**Sprint:** 3.6  
**Branch:** `sprint/3.6-reflection-wellbeing` (from `v3.5-stable`)  
**Target Tag / Backup:** `v3.6-stable` / `dinlipi-sprint-3.6-stable.zip`  
**Database Target Version:** `14` (`MIGRATION_13_14`, non-destructive)  
**Backup Schema Version:** `14` (backward-compatible with `1..14`)

---

## 1. Objectives

1. **Daily Reflection & Muhasabah Analytics (`ReflectionWellbeingService.kt`):**
   - Compute deterministic review consistency (`currentStreakDays`, `longestStreakDays`, `last7DaysReviewCount`), `সময়ের সঠিক ব্যবহার` (`timeUsedYesPercent`), `গুরুত্বপূর্ণ কাজ সমাপ্তি` (`tasksFinishedYesPercent`), and optional Mood/Spiritual Energy average (`averageMoodLevel` across rated reviews).
   - Provide today's honest integrated snapshot (`DailyReflectionSnapshot`: Fard prayers, Habit completion, Tasks done, Focus minutes, and Digital Wellbeing status) before the user completes Muhasabah.
   - Curate quick-fill Bengali templates for **শুকরিয়া (Gratitude)** and **আগামীকালের উন্নতি (Life Improvement)** plus verified primary-source Islamic guidance (`সুরা আল-হাশর ৫৯:১৮`, `সুরা ইবরাহিম ১৪:৭`, `সহিহ মুসলিম ২৯৯৯ — সহিহ`) with zero ungraded/Da'if content.

2. **Schema Evolution (`v13 -> v14`) & Backup Compatibility:**
   - Extend `ReviewEntity` (`Entities.kt`) with `moodLevel: Int = 0` (`0` = unselected legacy, `1..5` rated) and `gratitudeNote: String = ""`.
   - Add `MIGRATION_13_14` in `DinlipiDatabase.kt` and append to `ALL_MIGRATIONS`.
   - Bump `AppConfig.BACKUP_SCHEMA_VERSION = 14` and support `1..14` with bounds validation in `BackupRestoreService.kt`.
   - Strictly preserve share privacy: `ShareCardInput` / `buildShareCardInput` must NEVER include `privateNote`, `gratitudeNote`, or `moodLevel`.

3. **Actionable Life Improvement & Wellbeing UI (`ProgressScreen.kt`, `HomeScreen.kt`, `DinlipiViewModel.kt`, `MainActivity.kt`):**
   - Upgrade `DailyReviewSubScreen` in `ProgressScreen.kt` with:
     - Today's Self-Check & Digital Wellbeing summary card (+ 1-tap navigation to `জীবন > ফোকাস` wellbeing settings).
     - Weekly Muhasabah & Wellbeing analytics summary card (streak, ratio, average mood).
     - Mood/Spiritual Energy selector (`1..5`), Gratitude (`শুকরিয়া`) field with quick chips, Improvement quick templates, and 1-tap **"আগামীকালের কাজে যোগ করুন"** (`convertImprovementToTask`) & **"অভ্যাসে পরিণত করুন"** (`convertImprovementToHabit`) actions (with duplicate guards).
     - Preserves all existing review test tags (`review_good_input`, `save_review_button`) and all history edit/delete controls.
   - Add compact `HomeReflectionWellbeingCard` (`home_reflection_card`) on `HomeScreen` routing directly to `Progress` -> `দৈনিক রিভিউ`.

4. **Verification Plan (`Sprint36ReflectionWellbeingTest.kt`):**
   - Pure unit tests for analytics, streaks, mood average, tomorrow date calculation, template integrity, and Islamic citation grading rules.
   - Room `13 -> 14` migration test preserving legacy v13 reviews + v14 backup & v13 backward-compatible restore.
   - ViewModel / Repository test verifying `saveReview` with mood & gratitude, `convertImprovementToTask`, duplicate prevention, and `buildShareCardInput` privacy isolation.
   - Robolectric Compose UI test in Dark Theme + narrow `320dp` + `1.3f` font scale covering `HomeScreen` shortcut and `ProgressScreen` `DailyReviewSubScreen`.

