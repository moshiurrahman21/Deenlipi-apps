# DINLIPI — PHASED IMPLEMENTATION PLAN (PROTOTYPE TO NATIVE)
**Baseline Reference:** `design_reference/Dinlipi_Selected_Feature_Prototype.html` (393px × 820px)

---

## Phase Overview

```mermaid
flowchart TD
    P0["Phase 0 & 1: Complete Audit & Mapping (DONE)"] --> P2["Phase 2: Design Tokens & Reusable UI Components"]
    P2 --> P3["Phase 3: Screen-by-Screen Native UI Implementation"]
    P3 --> P4["Phase 4: Real Service & Database StateFlow Binding"]
    P4 --> P5["Phase 5: Visual Regression Check (393x820 Baseline)"]
    P5 --> P6["Phase 6: Automated Test Suite (299/299) & APK Build"]
```

---

## Detailed Phases

### Phase 2: Design Tokens & Reusable Compose Components
- Update `ui/theme/Color.kt`, `Theme.kt`, and `Shape.kt` with tokens mapped from prototype CSS variables:
  - Emerald primary `#0B4F31`, light primary `#155E3D`, gold accent `#D4AF37`, cream card `#F8F9FA` (light) / `#1A2C24` (dark).
- Create core reusable Compose components in `ui/components/`:
  - `DinlipiPillButton.kt`: Smooth rounded chips with active emerald/gold indicator.
  - `DinlipiCard.kt`: Card with 16dp corner radius, subtle borders, and elevation.
  - `CircularBreathingDial.kt`: Native Compose Canvas 4-7-8 dial with clock hand starting at 12 o'clock top-center, dual rings, pulsing halo, and 3-phase animated text.
  - `BeadTasbihCanvas.kt`: Radial-gradient 3D tasbih beads with touch physics.
  - `MetallicTallyCounter.kt`: Mechanical brushed-metal clicker with segmented digits.

### Phase 3: Screen-by-Screen Native UI Implementation
1. **Home Screen (`ui/screens/HomeScreen.kt`)**:
   - Align layout with 393×820 prototype: Top Date/District bar, Emerald Next Prayer Card with 60-second countdown arc, 5-waqt quick checkboxes, action pills, daily inspiration card, and Jannat Garden bar.
2. **Ibadah Screen (`ui/screens/IbadahScreen.kt` / `AmalScreen.kt`)**:
   - 4-mode Tasbih switcher (`3D Beads`, `Tally Counter`, `Ring Dial`, `Blind Tap`).
   - Morning/Evening Adhkar card list.
   - Detailed 5-waqt Salah tracker (Jamat / Munfarid / Qaza).
   - Fasting Sehri / Iftar countdown card.
3. **Quran Screen (`ui/screens/QuranScreen.kt`)**:
   - Subtab switcher: `ডিজিটাল (Mus-haf)` / `হাফেজী PDF` / `নূরানী কায়দা` / `অডিও` / `খতম`.
   - Embed Media3 background audio mini-player bar.
4. **Life Screen (`ui/screens/LifeScreen.kt`)**:
   - 4 Time-based Routine segments (ভোর, দুপুর, সন্ধ্যা, রাত) with checkbox states.
   - "+ রুটিন যোগ করুন" dialog.
   - Focus Session (Pomodoro with Dhikr intervals).
   - 4-7-8 Breathing Clock (top 12 o'clock start, 4s-7s-8s cycle).
   - Muhasabah reflection checklist & journal.
5. **Deen Screen (`ui/screens/DeenScreen.kt`)**:
   - `নবীদের সিলসিলা` (Prophets' Chronology Tree from Adam AS to Muhammad SM).
   - `নবীদের ঘটনা` (Prophet biographies & lessons).
   - `৯৯ নাম` (99 Names of Allah with audio and challenge mode).
   - `কুইজ` (Categorized Islamic questions).
   - `দু'আ` (55+ Masnun Duas).
   - `হাদিস` (Daily Hadith collection).
6. **Secondary Menu & Utilities (`ui/screens/MenuScreen.kt` or dialogs)**:
   - Qibla compass, Zakat calculator, 64-district selector, database backup/export, settings.

### Phase 4: StateFlow & Service Binding
- Connect all UI inputs to existing repositories and ViewModels (`DinlipiViewModel.kt`, `PrayerTimesService.kt`, `DhikrService.kt`, `ProphetLifestyleService.kt`, `BackupRestoreService.kt`).
- Ensure reactive data updates via `collectAsStateWithLifecycle()`.
- Zero mock or fake data in production flows.

### Phase 5: Visual Regression Check
- Side-by-side comparison of Android Compose screens against the 393px × 820px baseline prototype.
- Verify spacing, card paddings, font sizes, color contrasts, dark mode, and light mode.

### Phase 6: Automated Test Suite & Build
- Run `./gradlew.bat testDebugUnitTest` to guarantee all 299 tests pass.
- Run `./gradlew.bat assembleDebug` to verify compilation and produce debug APK.
