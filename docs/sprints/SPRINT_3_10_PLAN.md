# SPRINT 3.10 IMPLEMENTATION PLAN
## Islamic Knowledge Academy — Duolingo-Inspired Gamified Islamic Learning System

- **Project:** Dinlipi (দিনলিপি) — Modern Islamic Productivity & Daily Lifestyle Android Application
- **Sprint:** 3.10 — Islamic Knowledge Academy
- **Branch:** `sprint/3.10-islamic-academy` (branched from `v3.9-stable`)
- **Baseline Version:** `v3.9-stable` (Commit `daecf52`, 175 tests passing)
- **Target Tag:** `v3.10-stable`
- **Database Version Target:** v15 (Non-destructive Room migration 14 -> 15)
- **Author/Lead:** Autonomous Lead Developer, Software Architect, QA Engineer & Release Manager
- **Date:** 2026-11-13

---

## 1. OBJECTIVES & PRODUCT REQUIREMENTS

The Islamic Knowledge Academy is designed as a premier, interactive, Duolingo-inspired learning environment embedded inside Dinlipi:

1. **Learning Path Roadmap (Winding Map):**
   - Visual path with unit headers, checkpoint milestones, and interactive lesson nodes.
   - Visual states: `LOCKED` (grayed out with lock icon), `ACTIVE` (pulsing/accent gold border), `COMPLETED` (emerald green with star rating), `NEEDS_REVISION` (amber revision badge).
2. **Bite-Sized Lessons & Micro-Learning:**
   - 3-5 learning content slides per lesson (concise, clear, grounded in Quran & Sahih Hadith).
   - Interactive exercises: Single choice, True/False, and Ayah/Dua sequence arrangement.
   - Non-punitive learning: gentle explanations on incorrect attempts, retry until mastery.
3. **Gamification & Rewards Integration:**
   - XP awarded on lesson completion, feeding into the app's existing `NoorLevel` system.
   - Academy daily learning streak tracking.
4. **Spaced Repetition & Offline Revision:**
   - Completed lessons calculate `nextReviewAtMillis` based on spaced repetition intervals.
   - 100% offline curriculum packaged within the app; zero network calls required.
5. **Database v15 Architecture:**
   - Non-destructive Room migration `MIGRATION_14_15` introducing `academy_user_progress` table.
   - Schema export `15.json` and backward-compatible `BackupRestoreService` (1..15).

---

## 2. CURRICULUM ARCHITECTURE & AUTHENTIC CITATIONS

### Unit 1: ঈমান ও আকীদা (Faith & Creed)
- Lesson 1.1: তাওহীদের পরিচয় ও তিনটি মৌলিক শাখা (তাওহীদুর রুবূবিয়্যাহ, উলূহিয়্যাহ ও আসমা ওয়াস-সিফাত) — সূরা আল-ইখলাস ১-৪; সহীহ বুখারী ৭৩৭২।
- Lesson 1.2: শিরকের পরিচয়, প্রকারভেদ ও ভয়াবহতা — সূরা আন-নিসা ৪৮; সহীহ মুসলিম ১৩৩।
- Lesson 1.3: আসমাউল হুসনা ও আল্লাহর গুণবাচক নামের গুরুত্ব — সূরা আল-আ'রাফ ১৮০; সহীহ বুখারী ২৭৩৬।

### Unit 2: তাহরাত ও সালাত (Purity & Prayer)
- Lesson 2.1: ওযুর সুন্নাত ও ফরজ নিয়ম — সূরা আল-মায়িদাহ ৬; সহীহ মুসলিম ২২৬।
- Lesson 2.2: সালাতের রুকন ও ওয়াজিবাত — সহীহ বুখারী ৭৫৭ (সালাতে ভুলকারীর হাদিস)।
- Lesson 2.3: সাজদাহ সাহু ও সালাতে ভুল সংশোধনের পদ্ধতি — সহীহ বুখারী ৪০১, ৪০২; সহীহ মুসলিম ৫৭১।

### Unit 3: কুরআন ও তাজবীদ বেসিক (Quran & Tajweed)
- Lesson 3.1: নুন সাকিন ও তানভীনের ৪টি মৌলিক নিয়ম (ইযহার, ইদগাম, ইকলাব, ইখফা)।
- Lesson 3.2: মাখরাজ পরিচিতি ও তিলাওয়াতের আদব — সূরা আল-মুযযাম্মিল ৪; সহীহ বুখারী ৫০২৭।

---

## 3. ARCHITECTURE & IMPLEMENTATION PHASES

- **Phase 1: Domain Models, Authentic Curriculum & Services**
  - Create `app/src/main/java/com/example/services/IslamicAcademyService.kt`:
    - Data models: `AcademyUnit`, `AcademyLesson`, `LessonSlide`, `QuizQuestion`, `QuizOption`, `QuestionType`.
    - Authentic structured offline curriculum dataset.
    - Spaced repetition algorithm and XP calculations.
- **Phase 2: Room Database Migration 14 -> 15**
  - Create `app/src/main/java/com/example/data/AcademyProgressEntity.kt`.
  - Update `DinlipiDao.kt` with academy progress queries (`getAllAcademyProgress()`, `getProgressByLessonId()`, `upsertAcademyProgress()`).
  - Create `MIGRATION_14_15` in `DinlipiDatabase.kt`.
  - Update `BackupRestoreService.kt` to serialize/deserialize academy progress (`v15`).
  - Run schema generation for `app/schemas/com.example.data.DinlipiDatabase/15.json`.
- **Phase 3: ViewModel State & Repository Operations**
  - Wire academy progress state into `DinlipiViewModel.kt` and `DinlipiUiState`.
  - Expose functions: `completeAcademyLesson(lessonId, scorePercent, xpEarned)`.
- **Phase 4: Compose UI Implementation**
  - Create `app/src/main/java/com/example/ui/screens/IslamicAcademyScreen.kt`:
    - Header with Academy Level, Streak, Total XP.
    - Duolingo-inspired interactive winding roadmap with node connections and unit dividers.
  - Create `app/src/main/java/com/example/ui/screens/InteractiveLessonScreen.kt`:
    - Slide carousel / step-by-step progress indicator.
    - Card learning mode with authentic text and references.
    - Interactive question cards with immediate feedback animations and haptic hints.
    - Lesson complete summary dialog with XP award badge.
  - Add Home Screen shortcut card: `HomeIslamicAcademyCard` on `HomeScreen.kt`.
  - Wire navigation route in `MainActivity.kt`: `"academy"` and `"academy_lesson"`.
- **Phase 5: Automated Testing & Verification**
  - Create `app/src/test/java/com/example/Sprint310IslamicAcademyTest.kt`:
    - Unit tests for curriculum dataset integrity, question validation, and authentic citations.
    - Spaced repetition interval calculations.
    - Room DB migration 14 -> 15 test on real SQLite.
    - Backup/Restore roundtrip test for schema v15.
    - Compose UI test for roadmap node rendering, lesson completion, and XP progression.
  - Run Quality Gates:
    1. `:app:testDebugUnitTest`
    2. `:app:lintDebug`
    3. `:app:assembleDebug`
    4. `:app:lintVitalRelease`
- **Phase 6: Sprint 3.10 Completion, Tagging & Backup**
  - Write `docs/sprints/SPRINT_3_10_REPORT.md` (all 20 sections).
  - Update `docs/DEVELOPMENT_PROGRESS.md` and `docs/AUTONOMOUS_PROJECT_TRACKER.md`.
  - Git commit, create branch `dinlipi-sprint-3.10-stable` and tag `v3.10-stable`.
  - Create external ZIP `dinlipi-sprint-3.10-stable.zip` and manifest.

