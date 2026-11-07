# Dinlipi (দিনলিপি) — Islamic Life Management & Personal Growth App

Dinlipi (দিনলিপি) is a private, offline-first personal life-management and Islamic-growth Android application designed in Bengali for students, young people, and beginners who want to build positive daily habits and align their Deen (Islamic practice) and Dunya (daily routines, tasks, and goals) through small, consistent steps.

## User Review & Critical Decisions

> [!IMPORTANT]
> The following architectural and product choices have been confirmed from your responses and the Dinlipi master specification:

- **Confirmed Application Architecture**: **Native Jetpack Compose with Room and Material 3**. All repositories are cleanly abstracted behind domain interfaces so the local SQLite (Room) persistence layer can later be swapped for cloud backends without changing UI or ViewModel logic.
- **Confirmed Default Prayer Calculation**: **Karachi method with Hanafi Asr** (`Asia/Dhaka` timezone) as the default for Bangladesh districts, with full support for switching methods, Shafi/Hanafi Asr juristic selection, and per-prayer minute adjustments.
- **Confirmed Default Starting Habit**: **ফজরের নামাজ (Fajr prayer) with a daily target of ১ (1)** seeded only once on a brand-new database during first-launch onboarding.
- **Strict Local-First & Ethical Guardrails**: Zero accounts, zero cloud uploads, zero invented religious rulings/verses, and prominent Bengali disclaimers on the Balance Scale, Journey Heart, and Share Cards clarifying that visuals represent personal habit tracking rather than spiritual judgment.

---

## 1. Overview & Core Concept

- **What It Does**: Provides a calm, Bengali-first daily companion combining a visual self-evaluation Balance Scale ("আমার আমলের প্রতিফলন"), a 30-day consistency Journey Heart ("অগ্রযাত্রার আলো"), accurate offline Bangladesh prayer times & countdowns, customizable daily Routine timelines, Priority Tasks linked to Life Goals, an Amal Habit Tracker, a Tasbih counter, Sadaqah Savings tracking, 7/30-day Progress Charts, a private Daily Review journal, 1080×1080 shareable PNG progress cards, and respectful local reminders.
- **Target Audience / Persona**: Ordinary Bengali-speaking Muslims—students, young professionals, and beginners—seeking an encouraging, guilt-free environment to start with one small habit and build consistency over time.
- **Key Value**: Bridges spiritual habits and practical daily productivity in one peaceful, distraction-free space where missing a day never erases past effort or shames the user.

---

## 2. User Experience & Visual Design

- **Key User Flows**:
  1. **First-Launch Onboarding**: A gentle 3-step Bengali welcome sheet allowing optional user name entry, Bangladesh district selection (64 districts across 8 divisions with real coordinates, defaulting to Dhaka), and confirmation of the initial habit ("ফজরের নামাজ" — target 1/day), without requesting notification permissions upfront.
  2. **Home Dashboard (হোম)**:
     - *Pending Reminder Banner*: Dismissible top card showing the highest-priority pending task, routine item, or habit with an encouraging Bengali nudge.
     - *Visual Balance Scale ("আমার আমলের প্রতিফলন")*: Custom Compose Canvas golden balance scale with stand, beam, strings, and two pans that smoothly tilts (clamped to ±15°) based on real today counts: Left = manual good-deed entries + completed habits today (deduplicated so a habit is never double-counted); Right = manual self-improvement/correction entries ("যে অভ্যাস বদলাতে চাই"). Includes quick `+ ভালো কাজ` and `+ পরিবর্তন করতে চাই` modals, collapsible today's log with edit/delete, non-judgmental feedback, and the exact mandatory disclaimer: *"এই হিসাব শুধু নিজের অভ্যাস ও কাজের মূল্যায়নের জন্য। আল্লাহর কাছে আমলের প্রকৃত মূল্য একমাত্র আল্লাহই জানেন।"*
     - *30-Day Journey Heart ("অগ্রযাত্রার আলো")*: Custom Canvas heart with an animated golden/white radial glow blending today's completion with 30-day consistency, accompanied by a 30-dot history strip, completed days, current forgiving streak, best streak, progress percentage, symbolic disclaimer, and a quick button to launch the 30-day Share Card.
     - *Prayer Times Card (নামাজের সময়)*: Displays next prayer name, live Bengali countdown, all 5 daily prayers (Fajr, Dhuhr, Asr, Maghrib, Isha) with past times dimmed and next highlighted, district & calculation method badge, and the note *"গণনা করা সময় — স্থানীয় মসজিদের সময়সূচির সাথে মিলিয়ে নিন"*.
     - *Today's Summary (আজকের সারসংক্ষেপ)*: Top 3 important tasks for today ("অবশ্যই করণীয়" prioritized first) with instant completion checkboxes, Routine progress bar (`x/y`), Amal habit progress bar (`x/y`), and the next scheduled routine activity.
  3. **My Life (আমার জীবন)**: Three sub-tabs (`রুটিন` · `কাজ` · `লক্ষ্য`):
     - *Routine*: Custom daily timeline with start/end time validation (`end > start`), days-of-week selector, current activity badge ("এখন"), next activity dashed border, daily completion tick, and progress bar.
     - *Tasks*: Priority levels (`অবশ্যই করণীয়`, `করা উচিত`, `ঐচ্ছিক`), deadline, category, optional Goal link, and filter chips (`আজ`, `আসন্ন`, `সম্পন্ন`, `মেয়াদোত্তীর্ণ`) with Bengali counts.
     - *Goals*: 7 life categories (`দ্বীন`, `ক্যারিয়ার`, `শিক্ষা`, `আর্থিক`, `স্বাস্থ্য`, `পরিবার`, `ব্যক্তিগত উন্নয়ন`), auto-calculated progress when linked tasks exist, or manual progress slider when no tasks are linked.
  4. **Amal (আমল)**: Three sub-tabs (`অভ্যাস` · `ইসলামিক কর্নার` · `সদকা সঞ্চয়`):
     - *Habit Tracker*: `+`/`−` daily target counter per habit, 7-day dot strip, 30-day total, forgiving streak, and immediate synchronization with the Home Balance Scale and Journey Heart.
     - *Islamic Corner*: Full Prayer Times & Settings view, interactive Tasbih counter with tap ripple, haptic vibration toggle, target presets (33/99/100/custom), and persistent count, plus clearly labeled verified-content placeholders for Quran reading and Daily Dua (`"যাচাইকৃত কনটেন্ট যুক্ত করার জন্য নির্ধারিত স্থান"`).
     - *Sadaqah Savings*: Create savings targets in ৳, log deposits with dates, view deposit history and progress bar, and mark `"দান করেছি"` via confirmation dialog, with the explicit note that the app only tracks records and never collects or handles money.
  5. **Progress (অগ্রগতি)**: Three sub-tabs (`চার্ট` · `শেয়ার` · `দৈনিক রিভিউ`):
     - *Charts*: Custom Canvas 7-day bar charts (good deeds, correction entries, routine %, tasks completed), 30-day summary metrics, and goal progress bars.
     - *Share Cards*: Offscreen 1080×1080 Android `Bitmap` + `Canvas` generator rendering four emerald-and-gold card styles (`ধারাবাহিকতা`, `৩০ দিনের যাত্রা`, `চ্যালেঞ্জ`, `সাপ্তাহিক সারসংক্ষেপ`) with optional user name toggle, mandatory footer (`"ব্যক্তিগত অভ্যাস-ট্র্যাকিং, আমলের মাপ নয়"`), native Android share sheet via `FileProvider`, and save/download support.
     - *Daily Review*: Private evening reflection form covering good deeds done, habits to improve tomorrow, time usage (`হ্যাঁ`/`আংশিক`/`না`), important tasks finished, tomorrow's focus, and a private note (never exposed on share cards), with full history and edit capability.
  6. **Profile & Data Safety (প্রোফাইল)**: User name, Bangladesh district & prayer calculation method/adjustments, Reminder & Quiet Hours configuration (with polite permission explanation and test notification button), JSON Backup export, validated JSON Restore with preview & confirmation, clearly labeled `"ডেমো ডেটা লোড করুন"` (Load Demo Data), and safe `"রিসেট"` (Reset to fresh start with 1 default habit).

- **Visual Identity & Theme**:
  - *Aesthetic Direction*: Peaceful, refined Islamic geometric minimalism—calm on the eyes, generous whitespace, soft rounded cards (`16.dp`–`22.dp`), and zero visual clutter.
  - *Color Palette & Mood*:
    - `--primary-deep`: Deep Emerald (`#123B30`) for headers, active pillars, and share card canvases.
    - `--primary`: Primary Green (`#287A5B`) for primary actions, completed states, and active navigation indicators.
    - `--accent-gold`: Soft Gold (`#D7BE82`) for the Balance Scale, Journey Heart glow, 30-day dots, and crescent/geometric accents.
    - `--background`: Off White (`#F7F8F4`) main background surface.
    - `--surface-variant`: Light Green (`#E9F0E9`) for subtle card containers and filter chips.
    - `--on-surface`: Dark Text (`#24332B`) for high-contrast Bengali readability.
    - `--support-amber`: Warm Amber (`#C9774F`) for self-correction ("সংশোধনের অভ্যাস") bars and indicators.
  - *Typography & Hierarchy*: Locally bundled **Hind Siliguri** (`res/font/hind_siliguri.ttf`) with generous line height (`1.5x`) and full Bengali numeral formatting (`০১২৩৪৫৬৭৮৯`) across all counters, dates, countdowns, and percentages.
  - *Interactive Feedback & Motion*: Smooth spring-interpolated tilt on the Balance Scale, gentle radial pulse on the Journey Heart, and accessible `48.dp` minimum touch targets across all 5 bottom navigation items and action buttons.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Native Room + Repository Pattern Architecture**
  - *Chosen Approach*: Use Jetpack Room with Kotlin Coroutines/Flow encapsulated behind clean domain repositories (`DeedRepository`, `HabitRepository`, `TaskRepository`, `GoalRepository`, `RoutineRepository`, `ReviewRepository`, `SavingsRepository`, `SettingsRepository`).
  - *Why*: Ensures 100% offline reliability, ACID transactions for related writes (such as habit completions and backup restores), and clean separation so a cloud backend can be plugged in later without touching Compose screens.
  - *Alternatives Considered*: Direct DAO calls in UI or raw JSON file storage, which were rejected to prevent race conditions and maintain architectural modularity.
- **Decision 2: Deterministic Astronomical Prayer Calculation (`Asia/Dhaka`)**
  - *Chosen Approach*: Implement a dedicated astronomical calculation engine in `PrayerTimesService` following standard solar position equations (Karachi method: Fajr 18°, Isha 18° default, plus MWL, ISNA, Umm al-Qura, and Egyptian options; Hanafi shadow factor 2 vs Shafi shadow factor 1) pinned to `Asia/Dhaka` with verified coordinates for Bangladesh districts and per-prayer minute offsets.
  - *Why*: Works 100% offline with zero network dependency, handles before-Fajr, between-prayers, and after-Isha midnight rollovers deterministically, and allows unit testing against documented reference times.
- **Decision 3: Central Brand Configuration & Feature Readiness**
  - *Chosen Approach*: Centralize `APP_NAME` ("Dinlipi"), `APP_NAME_BN` ("দিনলিপি"), and `TAGLINE` in a single `AppConfig` object and keep essential Islamic and productivity features permanently free in `FeatureFlags`.
  - *Why*: Guarantees consistent branding across the top bar, onboarding, notifications, and 1080×1080 share cards.

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### Architecture & Component Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        JETPACK COMPOSE UI LAYER                             │
│  ┌───────────┐  ┌────────────┐  ┌──────────┐  ┌───────────┐  ┌───────────┐  │
│  │ হোম (Home)│  │ আমার জীবন  │  │  আমল     │  │ অগ্রগতি   │  │ প্রোফাইল  │  │
│  │ • Scale   │  │ • Routine  │  │ • Habits │  │ • Charts  │  │ • Profile │  │
│  │ • Heart   │  │ • Tasks    │  │ • Islamic│  │ • Share   │  │ • Prayer  │  │
│  │ • Prayer  │  │ • Goals    │  │   Corner │  │   Cards   │  │ • Remind  │  │
│  │ • Summary │  │            │  │ • Sadaqah│  │ • Review  │  │ • Backup  │  │
│  └─────┬─────┘  └──────┬─────┘  └────┬─────┘  └─────┬─────┘  └─────┬─────┘  │
└────────┼───────────────┼─────────────┼──────────────┼──────────────┼────────┘
         │               │             │              │              │
         ▼               ▼             ▼              ▼              ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                    VIEWMODEL & UNIFIED STATE LAYER                          │
│         DinlipiViewModel (StateFlow<DinlipiUiState> + Event Handlers)       │
└────────┬─────────────────────────────┬─────────────────────────────┬────────┘
         │                             │                             │
         ▼                             ▼                             ▼
┌─────────────────────────┐ ┌─────────────────────────┐ ┌─────────────────────┐
│   DOMAIN SERVICES       │ │   REPOSITORY INTERFACES │ │ ANDROID PLATFORM    │
│ • PrayerTimesService    │ │ • SettingsRepository    │ │ • NotificationHelper│
│   (Asia/Dhaka + 64 Dist)│ │ • DeedRepository        │ │ • AlarmScheduler    │
│ • StreakCalculator      │ │ • HabitRepository       │ │ • ShareCardRenderer │
│ • BackupRestoreService  │ │ • Task & GoalRepos      │ │   (1080x1080 PNG +  │
│   (Schema Validated)    │ │ • RoutineRepository     │ │    FileProvider)    │
│ • ReminderEngine        │ │ • Review & SavingsRepos │ │                     │
└─────────────────────────┘ └────────────┬────────────┘ └─────────────────────┘
                                         │
                                         ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                  ROOM SQLITE DATABASE (DinlipiDatabase)                     │
│  Entities: DeedEntity | HabitEntity | HabitLogEntity | GoalEntity |         │
│  TaskEntity | RoutineEntity | RoutineLogEntity | ReviewEntity |             │
│  SavingsGoalEntity | SavingsDepositEntity | AppSettingsEntity               │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Data Model & State

- **`AppSettingsEntity`**: Stores user name, onboarding status, selected Bangladesh district key, calculation method (`KARACHI`, `MWL`, `ISNA`, `UMM_AL_QURA`, `EGYPT`), Asr juristic method (`HANAFI`, `SHAFI`), per-prayer minute adjustments (`fajr`, `dhuhr`, `asr`, `maghrib`, `isha`), reminder preferences (`enabled`, `intervalMinutes`, `systemNotifEnabled`, `overlayEnabled`, `quietStart`, `quietEnd`, `dailyCap`), share card defaults (`includeName`), active challenge (`title`, `habitId`, `days`, `startDate`), and persistent Tasbih count/target.
- **`DeedEntity`**: `id` (UUID), `date` (`YYYY-MM-DD`), `type` (`GOOD` | `CORRECTION`), `title`, `createdAt`, `updatedAt`.
- **`HabitEntity` & `HabitLogEntity`**: `HabitEntity` stores `id`, `title`, `dailyTarget`, `sortOrder`, `archived`; `HabitLogEntity` enforces a unique index on `(habitId, date)` with `count`.
- **`GoalEntity` & `TaskEntity`**: `GoalEntity` stores `id`, `title`, `category`, `deadline`, `manualProgress`, `done`; `TaskEntity` stores `id`, `title`, `deadline`, `priority` (`MUST_DO`, `SHOULD_DO`, `OPTIONAL`), `category`, `goalId` (nullable FK), `done`, `doneAt`. Whenever tasks are linked to a goal, the goal's progress percentage is dynamically derived from `completedLinkedTasks / totalLinkedTasks`.
- **`RoutineEntity` & `RoutineLogEntity`**: `RoutineEntity` stores `id`, `title`, `startTime` (`HH:mm`), `endTime` (`HH:mm`), `daysOfWeek` (comma-separated 1–7), `reminderEnabled`; `RoutineLogEntity` tracks daily completion per `(routineId, date)`.
- **`ReviewEntity`**: Unique by `date` (`YYYY-MM-DD`), storing `goodDone`, `toCorrect`, `timeUsedWell` (`হ্যাঁ`/`আংশিক`/`না`), `importantTasksDone`, `improveTomorrow`, and `privateNote`.
- **`SavingsGoalEntity` & `SavingsDepositEntity`**: Tracks Sadaqah savings goal (`title`, `targetAmount`, `deadline`, `donated`) and child deposit records (`goalId`, `date`, `amount`, `note`).

### Interactive Component & State Mapping

- **Balance Scale & Habit Deduplication**: Adding/editing/deleting a `DeedEntity` or incrementing a `HabitLogEntity` to reach its `dailyTarget` immediately recomputes `goodCount = manualGoodDeedsToday + completedHabitsToday` and `correctionCount = manualCorrectionsToday`. Manual deed forms validate non-empty titles and warn if an identical habit title is already completed today.
- **30-Day Journey Heart & Forgiving Streaks**: Evaluates the last 30 local dates (`Asia/Dhaka`). A day is marked gold if at least one active habit reached its target. Missing a day resets the *current* streak counter without reducing total completed days, 30-day percentage, or best streak.
- **Backup, Restore, Demo & Reset Safety**:
  - *Export Backup*: Serializes all tables into a versioned JSON payload (`schemaVersion = 1`, `exportedAt`, `appVersion`) and lets the user save/share it.
  - *Restore Backup*: Parses and validates JSON structure, schema version, and field constraints before showing a preview summary (counts of habits, tasks, goals, reviews) and requiring user confirmation prior to atomic database replacement.
  - *Demo Data*: Populates clearly labeled `[ডেমো]` sample routines, tasks, goals, and habits only when explicitly triggered via `"ডেমো ডেটা লোড করুন"`.
  - *Reset*: Clears all tables and seeds solely the single default habit (`"ফজরের নামাজ"`, target `1`) inside a single Room transaction.
