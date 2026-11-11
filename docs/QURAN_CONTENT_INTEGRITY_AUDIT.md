# Dinlipi (দিনলিপি) — Quran Dataset, Bismillah & Typography Integrity Audit (Sprint 2.9)

- **Branch:** `sprint/2.9-audio-content-integrity-production-qa`
- **Audit Date:** 2026-11-11
- **Raw Asset Integrity Constraint:** Strictly observed — **ZERO** raw JSON files in `app/src/main/assets/quran/` were modified. All presentation fixes live purely in UI/helper presentation code (`QuranService.kt`, `QuranReaderScreen.kt`, `Type.kt`).

---

## 1. Offline Dataset Integrity Audit (`app/src/main/assets/quran/`)

Automated inspection across every offline asset file in `app/src/main/assets/quran/` (and verified by `Sprint29RobolectricTest.quranAssets_all114Surahs6236Ayahs30JuzAndAudioCatalogIntegrityAreValid`) established:

| Check Item | Verified Result | Status |
|---|---|---|
| Surah index metadata (`surahs_meta.json`) | Exact `114` Surahs (`1`..`114`), metadata ayah counts match per-Surah files `100%` | `Verified` |
| Juz metadata (`juz_meta.json`) | Exact `30` Juz (`1`..`30`), zero boundary mismatches across Surah/Ayah spans | `Verified` |
| Surah files (`surahs/1.json` .. `114.json`) | All `114` JSON files valid, parseable via Moshi `SurahDetail` | `Verified` |
| Total Ayahs across Quran | Exact `6,236` Ayahs (`number` contiguous `1..6236`; `numberInSurah` contiguous `1..totalAyahs`) | `Verified` |
| Empty or corrupted text fields | `0` blank `textAr` (Uthmani Arabic), `0` blank `textBn` (Bengali translation) | `Verified` |
| Sajdah markers (`ayah.sajda == true`) | Exact `15` Sajdah ayahs verified: `7:206`, `13:15`, `16:50`, `17:109`, `19:58`, `22:18`, `22:77`, `25:60`, `27:26`, `32:15`, `38:24`, `41:38`, `53:62`, `84:21`, `96:19` | `Verified` |

### Provenance Summary (`AudioAttributionScreen.kt`)
- **Arabic Script:** Uthmani Arabic text (`quran-uthmani` / Tanzil / AlQuran Cloud edition).
- **Bengali Translation:** Maulana Muhiuddin Khan (`bn.bengali` via AlQuran Cloud dataset).
- **Note (`Requires scholar review` for deep orthographic edge-cases):** While programmatic checks confirm `6,236` non-empty ayahs and contiguous indexing, visual diacritic inspection on physical Android OLED/LCD screens across both Amiri Quran and Scheherazade New requires device QA (`Requires physical-device QA`).

---

## 2. Bismillah Duplication Defect Found & Fixed Without Mutating Raw Assets

### Finding
1. In the raw Tanzil/AlQuran Cloud `quran-uthmani` JSON files, **Surahs `2..114` (except Surah `9`, At-Tawbah)** prepend `بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ` directly inside `ayahs[0].textAr`.
   - Specifically, **Surah 95 (At-Tin, 95:1)** and **Surah 97 (Al-Qadr, 97:1)** encode initial *Ba* with an idgham shadda (`بِّسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ...`) because of nasal assimilation when connecting across Surahs in the source edition.
2. Meanwhile, `SurahHeaderCard` in [`QuranReaderScreen.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/ui/screens/QuranReaderScreen.kt) rendered a separate Bismillah banner whenever `surah.number != 9` — including **Surah 1 (Al-Fatiha)**, where *Bismillah* **is** Ayah `1:1` itself, AND **Surahs 2..114** (where `ayahs[0].textAr` also printed a second *Bismillah* inline!).

### Non-Mutating Presentation Fix
Implemented clean presentation helpers in [`QuranService.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/services/QuranService.kt) and wired them in `QuranReaderScreen.kt`:
- `QuranService.shouldShowHeaderBismillah(surahNumber: Int)`:
  - Returns `false` for Surah `1` (Al-Fatiha: Bismillah is Ayah `1:1`) and Surah `9` (At-Tawbah: no Bismillah).
  - Returns `true` for Surahs `2..114` except `9`.
- `QuranService.formatAyahArabicForDisplay(surahNumber: Int, ayahNumberInSurah: Int, rawArabicText: String)`:
  - Leaves Surah `1:1`, Surah `9:1`, and all `ayahNumberInSurah > 1` untouched.
  - For `ayahNumberInSurah == 1` in Surahs `2..114` (excl. `9`), strips the leading Bismillah prefix using Unicode/shadda-tolerant `leadingBismillahRegex` (handling both `بِسْمِ` and idgham `بِّسْمِ` in Surahs `95` & `97`) purely for display rendering without altering the underlying raw JSON assets.

---

## 3. Quran Typography & Script Style Integrity

- **Bundled TTF Fonts (`res/font/`):**
  - `amiri_quran.ttf` (`Amiri Quran 1.003`, SIL OFL 1.1) — Default Uthmani calligraphic style (`QuranArabicScriptStyle.UTHMANI`).
  - `scheherazade_new.ttf` & `scheherazade_new_bold.ttf` (`Scheherazade New 4.5`, SIL OFL 1.1) — Clear Naskh option (`QuranArabicScriptStyle.HAFIZI` enum ID preserved for backward settings/backup compatibility).
- **Honest UI Naming Fix ([`Type.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/ui/theme/Type.kt)):**
  - Corrected misleading label `"বাংলাদেশে প্রচলিত হাফেজী মাজীদ"` to `"স্পষ্ট নাসখ (Scheherazade)"` with explicit description `"বাংলাদেশে জনপ্রিয় স্পষ্ট হরকতের নাসখ ফন্ট (একই উসমানী টেক্সট)"`, ensuring users are never misled into thinking an authentic Indo-Pak/Calcutta orthography encoding is bundled when the Uthmani text payload is shared across both font families.
- **Harf/Tashkeel Line-Height & RTL Safeguards:**
  - `arabicTextStyle(...)` enforces `TextDirection.Rtl` and `lineHeight = fontSize * lineHeightMultiplier.coerceAtLeast(1.9f)` across `QuranReaderScreen` (`2.0x`), `GoToSurahAyahDialog` (passing active `arabicFontStyleId`), `MorningEveningAdhkarScreen` (wired with `state.settings.quranArabicFontStyle`), and `DigitalTasbihScreen`.
- **Reader Audio UX & Mutual Exclusion Fix (`QuranReaderScreen.kt`):**
  - Fixed silent audio failure (now surfaces concise Bengali error message + retry UI inside `AudioPlayerBottomBar`), prevents dual-playback clash with background `Media3` player via `isGlobalAudioPlaying` / `onPauseBackgroundAudio`, and handles `AudioManager.AUDIOFOCUS_LOSS` cleanly.

