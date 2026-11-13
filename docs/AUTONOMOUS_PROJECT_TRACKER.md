# Dinlipi (দিনলিপি) — Autonomous Project Tracker

Last Updated: 2026-11-13  
Active Baseline Tag: `v3.8-stable`  
Active Branch: `sprint/3.8-release-readiness` / `dinlipi-sprint-3.8-stable`  
Database Schema Version: `14` (`app/schemas/com.example.data.DinlipiDatabase/14.json`)  

---

## Sprint Roadmap & Status Ledger

| Sprint | Title | Status | Branch / Tag | External Backup | Notes |
|---|---|---|---|---|---|
| 3.0 | Bengali & Arabic Typography, Quran Integrity, Theme & Contrast | Completed (Baseline) | `5b47d1e3a5dcdc30aee37111e77e4aca188c17f6` | Covered in 3.1/3.2 | Verified baseline prior to autonomous loop |
| 3.1 | Audio Player Lifecycle Correction (Close vs Stop, Reconnect) | Completed (Baseline) | `v3.1-stable` | Verified in `dinlipi-backups/` | 130+ tests reported |
| 3.2 | Goal Setting Plus (+) UI Visibility, Dark/Light Contrast & CRUD Tests | Completed | `sprint/3.2-goal-setting-ui-fix` / `v3.2-stable` (`8a49430`) | `dinlipi-sprint-3.2-stable.zip` (SHA-256 verified) | Backfilled in `docs/sprints/SPRINT_3_2_REPORT.md` |
| 3.3 | Masnun Dua Library & Amal Integration (DB v11→v12) | Completed | `sprint/3.3-masnun-dua-library` / `v3.3-stable` | `dinlipi-sprint-3.3-stable.zip` | 28 verified Duas, 9 categories, 141/141 tests, 0 lint errors |
| 3.4 | Dinlipi Gamification System (Noor Tiers, Missions, Milestones + Strict Jannah vs Life Growth Separation) | Completed | `sprint/3.4-gamification-system` / `v3.4-stable` | `dinlipi-sprint-3.4-stable.zip` | 5 Noor tiers, 5 daily + 4 weekly missions, 8 milestones, 146/146 tests, 0 lint errors |
| 3.5 | Complete Ramadan Special Mode | Completed | `sprint/3.5-ramadan-mode` / `v3.5-stable` | `dinlipi-sprint-3.5-stable.zip` | Astronomical Sehri/Iftar countdown, `±2` Hijri offset, Taraweeh & 30-Juz Khatam, DB v13, 153/153 tests, 0 lint errors |
| 3.6 | Reflection, Wellbeing & Life Improvement | Completed | `sprint/3.6-reflection-wellbeing` / `v3.6-stable` | `dinlipi-sprint-3.6-stable.zip` | Guided Daily Muhasabah, mood/gratitude analytics, Digital Wellbeing synergy, task/habit conversion, DB v14, 158/158 tests, 0 lint errors |
| 3.7 | Complete App Integration & Full Regression QA | Completed | `sprint/3.7-integration-qa` / `v3.7-stable` | `dinlipi-sprint-3.7-stable.zip` | Full migration chain v1..v14, notification deep-links, subtab targets, 164/164 tests, 0 lint errors |
| 3.8 | Android Release Readiness & Final Sign-off | **Completed** | `sprint/3.8-release-readiness` / `v3.8-stable` | `dinlipi-sprint-3.8-stable.zip` | R8 minification verified, 0 lint vital fatal issues, 168/168 tests, release signing guide ready |

---

## Non-Negotiable Architecture & Content Guardrails

1. **Islamic Content Integrity:** No fabricated Duas, Hadith numbers, gradings, or unverified chains. Every item must cite primary sources verified in `docs/ISLAMIC_CONTENT_AUDIT.md` or official primary compilations. Exclude `Da'if` narrations.
2. **Database & User Data Safety:** Destructive Room migrations strictly forbidden (`fallbackToDestructiveMigration` never allowed). Every schema bump exports `app/schemas/.../<ver>.json` and upgrades `BackupRestoreService` with backward compatibility for prior backup versions `1..N`.
3. **Garden Domain Separation:** Jannah Garden (Deen/Amal/Quran/Adhkar/Sadaqah rewards) and Life Growth Garden (Worldly routines/tasks/goals/focus/life growth) remain strictly distinct in models, services, and UI.
4. **Backup Preservation:** Never overwrite `v3.1-stable`, `v3.2-stable`, or any prior external ZIP/manifest in `C:\Users\mdmos\Downloads\dinlipi-backups\`.

