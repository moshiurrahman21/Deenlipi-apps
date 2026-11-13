# Dinlipi (দিনলিপি) — Post Sprint 3.8 Comprehensive Product Completion Audit

**Audit Date:** 2026-11-13  
**Auditor:** Dinlipi Lead Developer, Software Architect & QA Engineer  
**Baseline Commit:** `9821a91f9d4ef9c2a56b77985d8b3e7408f72ff3`  
**Baseline Tag:** `v3.8-stable` (`dinlipi-sprint-3.8-stable`)  
**External Backup:** `C:\Users\mdmos\Downloads\dinlipi-backups\dinlipi-sprint-3.8-stable.zip` (SHA-256: `1F32CF7FAE8E69FEE27A673E48EA40F0B85A6AE5C01FA26A0337AAE2CD7A975C`)  
**Room Database Version:** `14` (all 14 schema exports `1.json`..`14.json` verified)  
**Automated Tests:** 22 XML suites, 168/168 tests passed, 0 lint errors, 0 lint vital fatal issues.

---

## 1. Executive Summary & Verification Matrix

Every user requirement from Part B of the product specification has been audited directly against the production source code, UI layouts, navigation graph, database schemas, and automated tests.

| # | Feature Requirement | Current Status | Primary Source File(s) | Proposed Sprint |
|---|---|---|---|---|
| 1 | **Home Time Card:** পুরো কার্ড ক্লিক করলে নামাজের পূর্ণ সময়সূচি ও বিস্তারিত দেখা যাবে | **PARTIALLY IMPLEMENTED** | `HomeScreen.kt:488-680` | Sprint 3.9 |
| 2 | **Circular Time Indicator:** Progress-এর পরিবর্তে বর্তমান সেকেন্ডের কাউন্টার দেখাবে | **PARTIALLY IMPLEMENTED** | `HomeScreen.kt:606-625` | Sprint 3.9 |
| 3 | **Islamic Knowledge Academy:** Duolingo-এর মতো Gamified Islamic Basic Knowledge Courses | **NOT IMPLEMENTED** | *New Feature* (`com.example.services.academy.*`) | Sprint 3.10 |
| 4 | **Quran ও Dua Share Cards:** সুন্দর ডিজাইনে Facebook-সহ অন্যান্য মাধ্যমে শেয়ার | **PARTIALLY IMPLEMENTED** | `ShareCardRenderer.kt`, `QuranReaderScreen.kt`, `MasnunDuaScreen.kt` | Sprint 3.11 |
| 5 | **Notification:** নির্দিষ্ট কাজের বিবরণ, উপযুক্ত বাংলা বার্তা ও সঠিক Screen/Task Deep Link | **COMPLETED & VERIFIED** | `ReminderService.kt`, `MainActivity.kt`, `Sprint37IntegrationQaTest.kt` | Completed (Sprint 3.7) |
| 6 | **Quran Audio:** Offline Download, Storage Management ও Offline Playback | **PARTIALLY IMPLEMENTED** | `DinlipiAudioController.kt`, `AudioLibraryScreen.kt` | Sprint 3.12 |
| 7 | **Ramadan Mode:** Countdown, Shareable Daily Countdown Card, ৩০ দিনের সেহরি-ইফতারের সময়সূচি | **PARTIALLY IMPLEMENTED** | `RamadanScreen.kt`, `RamadanService.kt` | Sprint 3.13 |
| 8 | **Ramadan Food Guidance:** সাহরি, ইফতার, পানি ও স্বাস্থ্যকর খাদ্যাভ্যাসের সাধারণ পরামর্শ | **NOT IMPLEMENTED** | `RamadanService.kt`, `RamadanScreen.kt` | Sprint 3.13 |
| 9 | **Morning & Evening Adhkar:** প্রতিটি জিকিরের পাশে Inline Counter ও Target | **PARTIALLY IMPLEMENTED** | `MorningEveningAdhkarScreen.kt:380-455` | Sprint 3.9 |
| 10 | **Home Reminder:** নির্দিষ্ট কাজের জন্য হালকা Sound ও ৩–৫ সেকেন্ডের Dismissible Overlay | **PARTIALLY IMPLEMENTED** | `SignatureVisuals.kt:978-1050`, `MainActivity.kt` | Sprint 3.9 |
| 11 | **Sadaqah Savings:** Add Button-এর লেখা শুধু 'জমা' | **PARTIALLY IMPLEMENTED** | `AmalScreen.kt:1389` | Sprint 3.9 |
| 12 | **Reflection Screen:** Home, Navigation ও সংশ্লিষ্ট UI থেকে সম্পূর্ণ Removal (ডাটা না মুছে) | **NOT IMPLEMENTED** (Still present in UI) | `HomeScreen.kt`, `ProgressScreen.kt`, `MainActivity.kt` | Sprint 3.9 |
| 13 | **Quran PDF Reader:** নির্ভরযোগ্য PDF, Offline Access এবং Surah Navigation | **NOT IMPLEMENTED** | *New Feature* (`com.example.ui.screens.QuranPdfReaderScreen.kt`) | Sprint 3.14 |
| 14 | **Eid Share Cards:** সুন্দর ঈদের শুভেচ্ছা ও ভালো বার্তা প্রচারের Card | **NOT IMPLEMENTED** | `ShareCardRenderer.kt`, `IslamicInspirationShareService.kt` | Sprint 3.11 |

---

## 2. Detailed Technical Audit Per Feature

### 1. Home Time Card
- **Current State:** `NextPrayerHomeCard` (`HomeScreen.kt`) renders the next prayer time, remaining countdown, and a district selector. However, the outer `Card` is non-clickable. Only a small text row at the bottom (`"নামাজ ট্র্যাকার ও বিস্তারিত সময়সূচী ➔ বিস্তারিত →"`) navigates to the tracker.
- **Required Changes:** Attach `.clickable { onGoToPrayerTracker() }` to the main `Card` container with accessibility semantics so tapping anywhere on the card opens the full prayer tracker and complete 5-prayer daily timetable.
- **Dependencies:** `HomeScreen.kt`, `MainActivity.kt`.
- **Database Impact:** None.
- **Testing Requirements:** Compose node click test verifying that clicking `home_next_prayer_card` triggers `onGoToPrayerTracker`.
- **Proposed Sprint:** **Sprint 3.9**.

### 2. Circular Time Indicator
- **Current State:** `home_prayer_countdown_ring` (`HomeScreen.kt:606-625`) displays `$progressPct%` (e.g. `৭৫%`) in the center of a `CircularProgressIndicator`.
- **Required Changes:** Replace the static/interval percentage text with a live current seconds counter (e.g. remaining seconds or live clock seconds formatted in Bengali digits e.g. `BengaliFormat.number(schedule.countdownSeconds % 60) + " সে"`).
- **Dependencies:** `HomeScreen.kt`, `BengaliFormat.kt`.
- **Database Impact:** None.
- **Testing Requirements:** Compose UI node test asserting the seconds text inside `home_prayer_countdown_ring`.
- **Proposed Sprint:** **Sprint 3.9**.

### 3. Islamic Knowledge Academy (Duolingo-style)
- **Current State:** Completely absent from the codebase.
- **Required Changes:** Construct a comprehensive, gamified Islamic learning module:
  - Curriculum Architecture: Beginner (Aqeedah, Taharah, Salah basics), Intermediate (Quran etiquette, Sunnah Adab, Halal/Haram), Advanced (Seerah, Fiqh of Fasting & Charity).
  - Content Grounding: Zero fabricated narrations. Every lesson and quiz question must cite authentic primary sources (Quran Surah/Ayah or Sahih Bukhari/Muslim/Tirmidhi/Abu Dawud).
  - Lesson Engine: Bite-sized flashcard-style learning slides (2-3 minutes).
  - Interactive Quiz Engine: Multiple choice, true/false, Arabic matching.
  - Gamification Synergy: XP points, lesson streak, daily learning mission, achievement badges.
  - Visual Map: Winding Duolingo-style node path showing locked, current, and completed lesson nodes.
  - Revision / Practice System: Spaced repetition for previous lessons.
  - Offline-First: All courses and questions bundled locally in verified JSON.
  - Database: Add `academy_progress` Room entities with non-destructive `MIGRATION_14_15`.
- **Dependencies:** Room Database bump to v15, KSP schemas, Compose UI animations, `BackupRestoreService` upgrade.
- **Database Impact:** New tables (`academy_course_progress`, `academy_lesson_progress`), DB schema v15.
- **Testing Requirements:** Unit tests for curriculum parsing, XP calculation, quiz evaluation, Room migration v14->v15, and Robolectric UI tests.
- **Proposed Sprint:** **Sprint 3.10**.

### 4. Quran ও Dua Share Cards
- **Current State:** `ShareCardRenderer.kt` and `IslamicInspirationShareService.kt` provide general daily quote cards and 30-day streak cards. However, `QuranReaderScreen.kt` and `MasnunDuaScreen.kt` have NO share card action buttons or templates for sharing individual Ayahs or Masnun Duas as 1080x1080 images.
- **Required Changes:**
  - Add `renderAyahShareCard(...)` and `renderDuaShareCard(...)` in `ShareCardRenderer.kt` (custom typographic layout with Arabic font, Bengali translation, Surah/Hadith citation, app watermark, high contrast).
  - Add a "শেয়ার কার্ড" icon button to `AyahCard` in `QuranReaderScreen.kt` and `DuaCard` in `MasnunDuaScreen.kt`.
  - Connect to `ShareCardDialog` for instant visual preview, direct sharing via Android Intent (Facebook, WhatsApp, etc.), and gallery saving.
- **Dependencies:** `ShareCardRenderer.kt`, `QuranReaderScreen.kt`, `MasnunDuaScreen.kt`, `ShareCardDialog.kt`.
- **Database Impact:** None.
- **Testing Requirements:** Bitmap generation tests (1080x1080) and UI button click tests.
- **Proposed Sprint:** **Sprint 3.11**.

### 5. Notification
- **Current State:** **COMPLETED & VERIFIED**. In Sprint 3.7, `NotificationDeepLink` was implemented in `ReminderService.kt` and `MainActivity.kt` with unique request codes, `singleTop` launchMode, descriptive Bengali messages, and exact subtab targets (`1, 1` for tasks, `2, 2` for habits, `1, 0` for routines, full-screen routes for Adhkar, Garden, Focus).
- **Proposed Sprint:** Completed in Sprint 3.7.

### 6. Quran Audio Offline Download & Storage Management
- **Current State:** `DinlipiAudioController.kt` streams online audio from `download.quranicaudio.com` and Wikimedia Commons. Offline download, local scoped storage saving, downloaded track indicators, and storage cleanup settings are absent.
- **Required Changes:**
  - Build `AudioDownloadManager` supporting background downloading of Surah audio to app-specific internal storage (`context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)` or `filesDir/audio`).
  - Track download state (NOT_DOWNLOADED, DOWNLOADING, DOWNLOADED) with file integrity checks.
  - Seamless fallback: play local file if downloaded; stream from network if not downloaded.
  - Add Storage Management UI in `AudioLibraryScreen`: show total disk space used by downloaded Surahs, single-tap "মুছে ফেলুন" (delete), and single-tap "ডাউনলোড" button next to each Surah.
- **Dependencies:** Android `DownloadManager` or OkHttp/coroutine file downloader, `DinlipiAudioController.kt`, `AudioLibraryScreen.kt`.
- **Database Impact:** Add download status table or SharedPreferences storage tracker.
- **Testing Requirements:** Local file resolution tests, download state transitions, storage size calculation tests.
- **Proposed Sprint:** **Sprint 3.12**.

### 7. Ramadan Mode (Full 30-Day Table & Countdown Share Card)
- **Current State:** `RamadanScreen.kt` provides today's live countdown, daily fasting/checklist logger, Taraweeh tracker, and 30-Juz Khatam tracker. However:
  1. Full 30-day Sehri & Iftar timetable for the active district is missing.
  2. Social Share Card for today's Sehri & Iftar countdown is missing.
- **Required Changes:**
  - Add `getRamadan30DayTimetable(district, hijriOffset)` in `RamadanService.kt`.
  - Add a "সম্পূর্ণ ৩০ দিনের সূচি" expandable card/dialog in `RamadanScreen.kt` displaying Day 1..30 Sehri and Iftar times.
  - Add "কাউন্টডাউন শেয়ার কার্ড" action in `RamadanScreen.kt` rendering a 1080x1080 image card with district, date, Sehri end time, and Iftar time.
- **Dependencies:** `RamadanService.kt`, `RamadanScreen.kt`, `ShareCardRenderer.kt`.
- **Database Impact:** None.
- **Testing Requirements:** 30-day schedule calculation tests across multiple districts, share card bitmap generation test.
- **Proposed Sprint:** **Sprint 3.13**.

### 8. Ramadan Food Guidance
- **Current State:** Only a brief 1-line text note exists in `RamadanService.kt:76`.
- **Required Changes:**
  - Create `RamadanNutritionGuidance` in `RamadanService.kt` with structured, medically sound, and Sunnah-aligned advice:
    1. সেহরির আদর্শ খাদ্য তালিকা (Complex carbohydrates, slow-digesting fibers, lean protein).
    2. ইফতারের স্বাস্থ্যকর খাদ্যাভ্যাস (Breaking fast with dates/water, avoiding excessively oily/fried foods).
    3. পর্যাপ্ত পানি পানের নিয়ম (2-2.5L water intake schedule between Iftar and Sehri).
    4. ডায়াবেটিস ও সাধারণ স্বাস্থ্য সতর্কতা.
  - Add a dedicated expandable UI card in `RamadanScreen.kt` ("রমজানে খাদ্যাভ্যাস ও স্বাস্থ্য পরামর্শ").
- **Dependencies:** `RamadanService.kt`, `RamadanScreen.kt`.
- **Database Impact:** None.
- **Testing Requirements:** UI display and text verification test.
- **Proposed Sprint:** **Sprint 3.13**.

### 9. Morning & Evening Adhkar Inline Counter & Target
- **Current State:** `MorningEveningAdhkarScreen.kt` uses a card pager with a single binary toggle button "পড়া হয়েছে". There is no step counter or progress towards repeated targets (e.g. 3x, 100x).
- **Required Changes:**
  - For Adhkar items with target count > 1 (e.g. ৩ বার or ১০০ বার), add an inline tap counter button right beside the item card.
  - Show progress badge: `০/৩`, `১/৩`, `২/৩`, `৩/৩` (✓ সম্পন্ন).
  - Provide haptic feedback on each tap.
  - Auto-mark complete when target count is reached, with a reset option.
- **Dependencies:** `MorningEveningAdhkarScreen.kt`, `DinlipiViewModel.kt`.
- **Database Impact:** None (stores completed status; inline count can be session/entity-backed).
- **Testing Requirements:** Compose UI tap increment tests and target completion tests.
- **Proposed Sprint:** **Sprint 3.9**.

### 10. Home Reminder Overlay & Gentle Sound
- **Current State:** `InAppReminderOverlayDialog` (`SignatureVisuals.kt:978-1050`) is currently implemented as a full-screen blocking modal dialog (`usePlatformDefaultWidth = false`).
- **Required Changes:**
  - Convert from a full-screen blocking modal into a non-intrusive, gentle floating banner/card overlay anchored at the top/bottom.
  - Add an automatic 3-5 second dismiss timer (`LaunchedEffect` delay) so the user is never interrupted if they ignore it.
  - Add a subtle notification tone / audio cue.
  - Provide 1-tap "এখনই করুন" and quick swipe/tap dismiss.
- **Dependencies:** `SignatureVisuals.kt`, `MainActivity.kt`, `DinlipiViewModel.kt`.
- **Database Impact:** None.
- **Testing Requirements:** Timer auto-dismiss test and non-blocking layout test.
- **Proposed Sprint:** **Sprint 3.9**.

### 11. Sadaqah Savings Button Label
- **Current State:** `AmalScreen.kt:1389` renders `Text("＋ জমা যোগ করুন")`.
- **Required Changes:** Update the button text to simply `Text("জমা")`.
- **Dependencies:** `AmalScreen.kt`.
- **Database Impact:** None.
- **Testing Requirements:** UI test asserting node with text `"জমা"`.
- **Proposed Sprint:** **Sprint 3.9**.

### 12. Reflection Screen Removal from UI (Preserving User Data)
- **Current State:** The Daily Reflection UI is actively rendered on the Home screen (`HomeReflectionWellbeingCard`) and as subtab 2 on the Progress screen (`DailyReviewSubScreen`).
- **Required Changes:**
  - Remove `HomeReflectionWellbeingCard` from `HomeScreen.kt`.
  - Remove `DailyReviewSubScreen` and the `"দৈনিক রিভিউ"` tab option from `ProgressScreen.kt`.
  - Remove `onGoToReflection` from `MainActivity.kt`.
  - **NON-NEGOTIABLE SAFETY:** Keep `ReviewEntity`, `reviews` table, and all DAO methods untouched in Room DB so no existing user reflection notes are ever deleted.
- **Dependencies:** `HomeScreen.kt`, `ProgressScreen.kt`, `MainActivity.kt`.
- **Database Impact:** None (schema v14 and user table remain intact).
- **Testing Requirements:** UI test asserting that "দৈনিক রিভিউ" is gone from navigation while DAO review queries still pass.
- **Proposed Sprint:** **Sprint 3.9**.

### 13. Quran PDF Mushaf Reader
- **Current State:** Completely absent from the codebase.
- **Required Changes:**
  - Integrate a reliable offline Mushaf PDF reader (e.g. using Android native `android.graphics.pdf.PdfRenderer`).
  - Provide Surah and Para (Juz) page jump index.
  - Support pinch-to-zoom, smooth vertical/horizontal page swiping, and bookmarking.
  - Allow toggling between Ayah text reader and PDF Mushaf reader.
- **Dependencies:** `PdfRenderer`, Compose Canvas/Bitmap viewer, `QuranHomeScreen.kt`.
- **Database Impact:** Optional bookmark storage in existing Quran bookmarks.
- **Testing Requirements:** PDF page rendering and index navigation tests.
- **Proposed Sprint:** **Sprint 3.14**.

### 14. Eid Share Cards
- **Current State:** Absent from the codebase.
- **Required Changes:**
  - Add Eid Ul-Fitr and Eid Ul-Adha card templates in `ShareCardRenderer.kt`.
  - Include authentic Eid Takbeerat (`الله أكبر الله أكبر لا إله إلا الله...`), Bengali Eid greetings, and Sunnah Eid etiquette.
  - Provide an entry point on Home/Amal to generate, preview, and share Eid cards.
- **Dependencies:** `ShareCardRenderer.kt`, `IslamicInspirationShareService.kt`.
- **Database Impact:** None.
- **Testing Requirements:** Bitmap rendering tests.
- **Proposed Sprint:** **Sprint 3.11**.

---

## 3. Prioritized Autonomous Sprint Roadmap

To maintain stability, avoid bloated PRs, and uphold our 100% test passing standard:

```mermaid
flowchart TD
    S38["Sprint 3.8 (v3.8-stable) - CURRENT BASELINE"] --> S39["Sprint 3.9: UI Polish & Home Core Fixes\n(Time card click, Seconds ring, Adhkar inline counter, 3-5s overlay, Sadaqah 'জমা', Clean Reflection removal)"]
    S39 --> S310["Sprint 3.10: Islamic Knowledge Academy Core\n(DB v15, Gamified Courses, Duolingo-style Path, Quizzes, XP)"]
    S310 --> S311["Sprint 3.11: Quran, Dua & Eid Visual Share Cards\n(1080x1080 Ayah, Dua, Eid social share cards)"]
    S311 --> S312["Sprint 3.12: Quran Audio Offline Download & Storage Manager\n(Download manager, local caching, storage settings)"]
    S312 --> S313["Sprint 3.13: Ramadan 30-Day Timetable & Food Guidance\n(30-day calendar, nutrition advice, countdown card)"]
    S313 --> S314["Sprint 3.14: Quran PDF Mushaf Reader & Navigation\n(PdfRenderer, Surah/Para page jump, offline Mushaf)"]
```

---

## 4. Next Immediate Autonomous Action

In accordance with instructions, **Sprint 3.9 (UI Polish & Home Core Fixes)** will begin immediately without requiring a manual user prompt. It addresses Requirements 1, 2, 9, 10, 11, and 12 cleanly with zero risk of database breakage.

