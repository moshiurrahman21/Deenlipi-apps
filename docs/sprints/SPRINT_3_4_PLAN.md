# Sprint 3.4 Implementation Plan — Dinlipi Gamification System (Noor, Missions, Milestones & Strict Garden Separation)

**Branch:** `sprint/3.4-gamification-system` (branched from `v3.3-stable` at `ae7e2fefa2e557470226ce5fd8c26f938f807bde`)  
**Database Version:** Remains at `12` (100% live-computed from existing persisted Room entities; zero schema disruption, 100% backup/restore compatibility).

---

## 1. Core Product & Ethical Requirements

1. **Dignified, Non-Punitive Islamic Consistency Model (`GamificationService.kt`):**
   - **Noor Score (`totalNoorPoints`):** Positive, accumulative reflection metric calculated purely from completed real actions across Prayer, Quran, Adhkar/Tasbih, Habits, Sadaqah, Routine/Tasks/Focus, and Daily Muhasabah. Missed days **never** subtract or erase earned progress.
   - **Progression Tiers (`NoorLevel`):** 5 meaningful Bengali tiers (`নবীন অভিযাত্রী`, `নিষ্ঠাবান সাধক`, `ধারাবাহিক মুমিন`, `আলোকিত পথিক`, `ইহসান অগ্রযাত্রী`) with points-to-next-level bar and separate domain scores (`Deen Score` vs `Life Discipline Score`).
   - **Explicit Islamic Ethics Disclaimer:** Clearly states that points/levels are symbolic personal encouragement only and never measure acceptance of worship (`ইবাদত কবুল হওয়া`) or spiritual status before Allah.
2. **Daily & Weekly Missions (`DailyMissionItem`, `WeeklyMissionItem`):**
   - Real-time computed from live Room data (zero fake/manual "claim" inflation):
     - **5 Daily Missions:** Fard Prayer (`>= 3` prayers), Quran Recitation (`>= 1` ayah/session today), Adhkar/Tasbih (`>= 1` morning/evening/after-prayer/tasbih today), Habit/Amal (`>= 1` completed habit today), Discipline/Focus (`>= 1` routine, task, or completed focus session today).
     - **4 Weekly Missions:** 7-Day Prayer Consistency (`>= 15` completed prayers), Weekly Quran Engagement (`>= 10` ayahs/sessions), Weekly Good Habit Days (`>= 4` active days), Sadaqah or Reflection (`>= 1` deposit, good deed, or daily review this week).
3. **Achievement Milestones (`AchievementMilestone`):**
   - 8 unlockable Bengali milestones backed strictly by persisted logs (`প্রথম সালাত`, `কুরআনের সাথী`, `৭ দিনের ধারাবাহিকতা`, `৩০ দিনের অটল যাত্রা`, `তাসবীহ শতক`, `দাতার হাত`, `গভীর মনোযোগী`, `আত্মসমালোচক`).
4. **Strict Jannah vs Life Growth Garden Separation Guard:**
   - Explicit architectural guarantee & automated test verification that:
     - `JannahGardenService` accepts ONLY the 5 authentic paradise-planting dhikr IDs (`verifiedDhikrIds`).
     - `LifeGrowthService` evaluates ONLY `GardenType.LIFE` personal growth modules and never writes `GardenType.JANNAH` records.
     - `GamificationService` never modifies or merges `JannahPlantDisplayState` with `LifeGrowthPlantState`, and cleanly links to the two distinct Gardens via separate actions when needed.
5. **UI/UX Integration (Light & Dark Themes, Narrow & Large Font Scale Safe):**
   - **ProgressScreen Subtab `3` ("মিশন ও অর্জন"):** Preserves existing tabs `0=চার্ট`, `1=শেয়ার`, `2=দৈনিক রিভিউ` intact and adds `"মিশন ও অর্জন"` rendering Noor Level Hero Card, Domain Breakdown (Deen vs Life), Daily Missions checklist, Weekly Missions progress, Achievement Milestones grid/cards, and transparent disclaimer.
   - **HomeScreen Compact Card ("আজকের মিশন ও নূর"):** Concise expandable/tappable daily gamification overview card below `DailyProgressSummaryCard` showing current tier badge, today's Daily Missions completed (`X/৫`), Noor points, and button to open the full `"মিশন ও অর্জন"` tab (`Progress` tab `3`, subtab `3`).

---

## 2. Verification Plan (`Sprint34GamificationTest.kt`)

1. **Non-Punitive & Accurate Scoring Tests:** Verify empty state = tier 1 / `0` Noor; adding real prayer/Quran/tasbih/habit/focus/sadaqah records increases respective domain scores cleanly; missing yesterday never subtracts prior total Noor points.
2. **Daily & Weekly Missions Accuracy Tests:** Verify each mission's `currentProgress`, `target`, and `isCompleted` flip accurately when real Room data matches today's / last-7-days dates (Asia/Dhaka).
3. **Milestones Unlock Tests:** Verify each milestone unlocks at its exact threshold.
4. **Strict Jannah vs Life Garden Separation Regression Tests:** Verify recording non-Jannah habits, Quran reading, prayer, focus, or gamification missions never plants or increments any `GardenType.JANNAH` tree (`isEligibleDhikrId` rejects non-Jannah IDs, `JannahGardenService` & `LifeGrowthService` keep separate state counts).
5. **Compose UI Tests (Dark & Light Themes, `320dp` width & `1.3f` fontScale):** Verify `ProgressScreen` tab `"মিশন ও অর্জন"` displays Noor tier, Daily/Weekly missions, Milestones, disclaimer, and `HomeScreen` compact card navigates via `onOpenGamification`.

