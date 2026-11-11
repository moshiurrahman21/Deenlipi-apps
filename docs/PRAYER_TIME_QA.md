# Dinlipi (দিনলিপি) — Prayer Time Engine & Location Accuracy QA (Sprint 2.9)

- **Branch:** `sprint/2.9-audio-content-integrity-production-qa`
- **Audit Date:** 2026-11-11
- **Core Files Audited:** [`PrayerTimesService.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/services/PrayerTimesService.kt), [`PrayerTrackerScreen.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/ui/screens/PrayerTrackerScreen.kt), [`HomeScreen.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/ui/screens/HomeScreen.kt), [`ProfileScreen.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/ui/screens/ProfileScreen.kt), [`Entities.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/data/Entities.kt)

---

## 1. Astronomical Solar Calculation Verification

`PrayerTimesService` computes daily prayer windows from offline astronomical solar geometry:

- **Julian Date & Solar Coordinates (`julianDate`, `sunPosition`):** Low-precision solar ephemeris computing mean anomaly $g$, mean longitude $q$, ecliptic longitude $l$, obliquity $e$, equation of time `eqTime`, and solar declination `decl`.
- **Twilight & Horizon Angles (`CalculationMethodOption`):**
  - `KARACHI` *(Bangladesh default)*: Fajr $18.0^\circ$, Isha $18.0^\circ$
  - `MWL` (Muslim World League): Fajr $18.0^\circ$, Isha $17.0^\circ$
  - `ISNA`: Fajr $15.0^\circ$, Isha $15.0^\circ$
  - `UMM_AL_QURA`: Fajr $18.5^\circ$, Isha $+90\text{ min}$ after Maghrib
  - `EGYPT`: Fajr $19.5^\circ$, Isha $17.5^\circ$
- **Sunrise / Maghrib / Dhuhr Precautions:**
  - Sunrise/Maghrib solar depression angle: $-0.833^\circ$ (standard refraction + solar semi-diameter), with $+1\text{ min}$ Maghrib precaution and $+2\text{ min}$ Dhuhr post-zenith safety offset.
- **Asr Juristic Methods (`AsrJuristicOption`):**
  - `HANAFI` *(Bangladesh default)*: Shadow factor `2` ($\text{alt} = \arctan(1 / (2 + \tan|\phi - \delta|))$)
  - `SHAFI`: Shadow factor `1` ($\text{alt} = \arctan(1 / (1 + \tan|\phi - \delta|))$)
- **User Custom Minute Offsets:** Respects `fajrOffsetMin`, `dhuhrOffsetMin`, `asrOffsetMin`, `maghribOffsetMin`, `ishaOffsetMin` on every epoch calculation (`hoursToEpoch`).

---

## 2. Sprint 2.9 Location Precision & Timezone Improvements

### Problem Fixed
Previously (`Sprint 2.3`–`2.8`), tapping GPS Auto-Detect (`অটো`) only mapped the GPS fix to one of 64 district center coordinates via `findNearestDistrict` and discarded the user's actual latitude/longitude. For users at the far eastern/western edges of large districts (or traveling outside Bangladesh), solar times could drift by several minutes and `Asia/Dhaka` (`UTC+6`) was hardcoded for all calculations.

### Sprint 2.9 Fixes
1. **Persisted Precise GPS Coordinates (Room Schema v11):**
   - Added `useGpsCoordinates: Boolean = false`, `gpsLatitude: Double? = null`, `gpsLongitude: Double? = null` to `AppSettingsEntity` (`MIGRATION_10_11`).
   - Manual district selection across `HomeScreen`, `PrayerTrackerScreen`, `AmalScreen`, and `ProfileScreen` explicitly resets `useGpsCoordinates = false`, giving users clean control between GPS mode and manual district selection.
2. **Modern Android GPS Retrieval (`PrayerTrackerScreen.detectGpsLocation`):**
   - Uses fresh cached fix (< 5 min across `FUSED_PROVIDER` [API 31+], `GPS_PROVIDER`, `NETWORK_PROVIDER`, `PASSIVE_PROVIDER`) or triggers `LocationManager.getCurrentLocation(...)` on Android 11+ (`Build.VERSION_CODES.R`) with graceful fallback to `getLastKnownLocation` and finite coordinate validation.
   - Displays exact coordinate source cleanly across `HomeScreen`, `PrayerTrackerScreen` (`LiveWaqtCountdownBanner`, `DayProgressCard`, `PrayerSettingsTab`), and `ProfileScreen` via `schedule.locationLabelBn`.
3. **Timezone & High-Latitude Safeguards (`PrayerTimesService.resolveLocation`):**
   - Coordinates inside Bangladesh (`lat in 20.3..26.7 && lon in 88.0..92.8`) deterministically use `Asia/Dhaka`.
   - Coordinates outside Bangladesh automatically evaluate using the device's `TimeZone.getDefault()` and per-day `tz.getOffset(baseMillis + 12h)` (handling DST transitions automatically).
   - Extreme latitude guard: $|\phi| > 48.5^\circ$ flags `DailyPrayerSchedule.isFallbackDemo = true` alongside clamped `acos(cosVal.coerceIn(-1.0, 1.0))` so extreme latitudes never produce `NaN` crashes while signaling approximation in UI.
   - Malformed (`NaN` / Infinite / out-of-range) GPS values safely fall back to the selected district centroid.

---

## 3. Edge-Case Verification Matrix

| Scenario | Verified Behavior | Status |
|---|---|---|
| District dataset (`districts`) | All `64` Bangladesh districts across `8` divisions with valid coordinates (`20.74°–26.33° N`, `88.24°–92.22° E`) | `Verified` |
| GPS vs District centroid solar shift | Cox's Bazar (`21.4272, 92.0058`) GPS shifts Fajr earlier than Dhaka (`23.8103, 90.4125`) | `Verified (Unit Test)` |
| Outside Bangladesh (Makkah `21.4225, 39.8262`) | Ordered `Fajr < Dhuhr < Asr < Maghrib < Isha`, `locationLabelBn = "বর্তমান অবস্থান (GPS)"` | `Verified (Unit Test)` |
| Midnight crossing (`23:30` & `03:30`) | `23:30` selects `"ফজর (আগামীকাল)"`; `03:30` selects `"ইশা (গতকাল)"` as previous waqt for ring progress | `Verified (Unit Test)` |
| Malformed / NaN GPS fallback | `Double.NaN` or `91.5°` rejects GPS override & restores district schedule (`BackupRestoreService` + `resolveLocation`) | `Verified (Unit Test)` |
| Real device GPS lock indoors/outdoors (`LocationManager.getCurrentLocation`) | Code path implemented for API 30+, physical satellite/fused radio lock untested in JVM | `Requires physical-device QA` |
| Local Masjid timetable comparison | Banner disclaimer (`AppConfig.PRAYER_DISCLAIMER`: `"গণনা করা সময় — স্থানীয় মসজিদের সময়সূচির সাথে মিলিয়ে নিন"`) visible in UI | `Verified` |

