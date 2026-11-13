# Dinlipi (দিনলিপি) — Autonomous Project Tracker

Last Updated: 2026-11-13  
Active Baseline Tag: `v3.9-stable`  
Active Branch: Moving to Sprint 3.10  
Database Schema Version: `14` (`app/schemas/com.example.data.DinlipiDatabase/14.json`)  

---

## Post Sprint 3.8 Product Completion Roadmap

| Sprint | Title | Status | Scope & Key Deliverables |
|---|---|---|---|
| 3.8 | Android Release Readiness & Final Sign-off | **Completed** | R8 minification verified, 0 lint vital fatal issues, 168/168 tests, `v3.8-stable` |
| 3.9 | UI Polish & Home Core Fixes | **Completed** | Home Time Card clickability, Seconds counter ring, Adhkar inline tap counter & target, Gentle 3-5s dismissible Home Reminder overlay with sound, Sadaqah 'জমা' label, Clean Reflection removal from UI (DB preserved), 175/175 tests, `v3.9-stable` |
| 3.10 | **Islamic Knowledge Academy (Top Priority)** | **LOCKED & IN PROGRESS** | Full Duolingo-inspired interactive learning system: Beginner->Advanced learning path, bite-sized lessons, interactive quizzes, XP, levels, daily learning missions, achievement badges, winding progress map, spaced repetition revision & offline curriculum. Room DB v15 non-destructive migration. |
| 3.11 | Quran, Dua & Eid Visual Share Cards | **Planned** | 1080x1080 social card generator for individual Ayahs, Masnun Duas, and Eid greetings with direct Facebook/gallery sharing |
| 3.12 | Quran Audio Offline Download & Storage Manager | **Planned** | Background download manager, local scoped storage cache, offline playback, storage management settings in Audio Library |
| 3.13 | Ramadan 30-Day Timetable & Food Guidance | **Planned** | 30-day Sehri/Iftar calendar for 64 districts, nutrition & hydration guidance, shareable daily countdown card |
| 3.14 | Quran PDF Mushaf Reader & Navigation | **Planned** | Offline Mushaf PDF reader via `PdfRenderer`, Surah/Para page jump navigation, zoom/pan controls |

---

## Non-Negotiable Architecture & Content Guardrails

1. **Islamic Content Integrity:** No fabricated Duas, Hadith numbers, gradings, or unverified chains. Every item must cite primary sources verified in `docs/ISLAMIC_CONTENT_AUDIT.md` or official primary compilations. Exclude `Da'if` narrations.
2. **Database & User Data Safety:** Destructive Room migrations strictly forbidden (`fallbackToDestructiveMigration` never allowed). Every schema bump exports `app/schemas/.../<ver>.json` and upgrades `BackupRestoreService` with backward compatibility for prior backup versions `1..N`.
3. **Garden Domain Separation:** Jannah Garden (Deen/Amal/Quran/Adhkar/Sadaqah rewards) and Life Growth Garden (Worldly routines/tasks/goals/focus/life growth) remain strictly distinct in models, services, and UI.
4. **Backup Preservation:** Never overwrite `v3.1-stable`, `v3.2-stable`, or any prior external ZIP/manifest in `C:\Users\mdmos\Downloads\dinlipi-backups\`.

