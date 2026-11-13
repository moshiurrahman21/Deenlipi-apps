# Sprint 3.9 Plan — UI Polish, Home Time Card, Adhkar Inline Counter & Gentle Reminder Overlay

**Sprint:** 3.9  
**Title:** UI Polish, Home Time Card Full Schedule Clickability, Circular Seconds Counter, Adhkar Inline Counter, 3-5s Gentle Reminder Overlay, Sadaqah Button Label & Clean Reflection Screen UI Removal  
**Branch:** `sprint/3.9-ui-polish-core-fixes` (branched from `v3.8-stable` / `9821a91f9d4ef9c2a56b77985d8b3e7408f72ff3`)  
**Baseline:** `v3.8-stable` (`168/168` tests passing, `0` lint errors, DB `v14`, Backup Schema `14`)

---

## 1. Scope & Implementation Tasks

1. **Home Time Card (Requirement 1):**
   - In `HomeScreen.kt`, make the entire `NextPrayerHomeCard` container clickable (`.clickable { onGoToPrayerTracker() }`) with accessibility semantics, allowing 1-tap navigation to the full prayer tracker and daily timetable.
2. **Circular Time Indicator (Requirement 2):**
   - In `HomeScreen.kt`, update `home_prayer_countdown_ring` so that instead of displaying interval percentage, it renders the live current countdown seconds (e.g. `BengaliFormat.number((schedule.countdownSeconds % 60).toInt()) + " সে"`).
3. **Morning & Evening Adhkar Inline Counter & Target (Requirement 9):**
   - In `MorningEveningAdhkarScreen.kt`, provide an interactive inline counter on each Dhikr card showing `currentCount / targetCount` (e.g. `০/৩`, `১/৩`, `২/৩`, `৩/৩`). Tapping increments with haptic vibration, and auto-completes when target is reached with a reset option.
4. **Gentle 3-5s Dismissible Home Reminder Overlay (Requirement 10):**
   - In `SignatureVisuals.kt` and `MainActivity.kt`, transform `InAppReminderOverlayDialog` from a full-screen blocking modal dialog into a gentle, non-intrusive floating card overlay.
   - Include a 4-second auto-dismiss timer (`delay(4000L)`) so users are never annoyed or locked.
   - Play a gentle system audio cue / sound upon showing.
5. **Sadaqah Savings Button Label (Requirement 11):**
   - In `AmalScreen.kt:1389`, change button text from `"＋ জমা যোগ করুন"` to simply `"জমা"`.
6. **Reflection Screen UI Removal with Zero Data Loss (Requirement 12):**
   - Remove `HomeReflectionWellbeingCard` from `HomeScreen.kt`.
   - Remove `DailyReviewSubScreen` from `ProgressScreen.kt` subtabs (preserving Balance Scale, Journey Heart, Analytics, and Gamification).
   - Remove `onGoToReflection` hooks from `MainActivity.kt`.
   - **Data Safety:** Preserve `ReviewEntity`, `reviews` table, and all Room DAO queries intact.
7. **Verification & Tests:**
   - Create `app/src/test/java/com/example/Sprint39UiPolishTest.kt` verifying all 6 features.
   - Run full regression suites (`:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`).

