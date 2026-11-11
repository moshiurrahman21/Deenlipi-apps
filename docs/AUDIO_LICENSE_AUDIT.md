# Dinlipi (দিনলিপি) — Audio, Font & External Media Licensing Audit (Sprint 2.9)

- **Branch:** `sprint/2.9-audio-content-integrity-production-qa`
- **Audit Date:** 2026-11-11
- **Status Classifications Used:**
  - `Verified` — Live metadata/header/checksum verified against upstream source in Sprint 2.9.
  - `Isolated / Quarantined` — Removed from production UI due to attribution/content mismatch.
  - `Requires physical-device QA` — Stream headers and formats verified, but full end-to-end human playback on Android hardware has not yet been performed (no emulator/device attached).
  - `Requires scholar/legal review` — Explicit redistribution review needed if behavior changes from on-demand streaming to offline bundling.

---

## 1. Executive Summary

During Sprint 2.9, all external audio URLs (`342` Quran recitation streams + `6` Wikimedia Commons audio tracks), bundled Arabic/Bengali TTF font files (`9` font files in `app/src/main/res/font/`), and third-party Quran JSON datasets were audited against upstream APIs, HTTP headers, container magic bytes, and in-app attribution UI.

Key outcomes:
1. **Quran Recitations (`342 / 342` URLs Verified Online):** All `114` Surahs across `3` reciters (`alafasy`, `husary`, `abdul_basit`) on `download.quranicaudio.com` plus sample ayah-level audio on `everyayah.com` returned `HTTP 200`, `audio/mpeg`, and valid `MP3/ID3v2` container headers (`docs/AUDIO_URL_VALIDATION_REPORT.md`).
2. **Wikimedia Commons Audio Quarantine (`4` Verified Kept, `2` Quarantined):** Querying Wikimedia Commons API (`prop=revisions|imageinfo|categories`) uncovered inaccurate creator attribution (`User:Yyaabb` / `User:Mahfoudou`), an oversized 17 MB WAV, and a non-Adhan lecture description (`"نظرة عن تعريف الأذان ومشروعيّته"`) on `Islamic_call_to_worship.oga`. Those `2` tracks were moved to `DinlipiAudioCatalog.QUARANTINED_UNVERIFIED_TRACKS` and hidden from production UI.
3. **In-App Attribution UI Added:** Created [`AudioAttributionScreen.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/ui/screens/AudioAttributionScreen.kt), accessible from `AudioLibraryScreen` header/banner and `ProfileScreen` About card (`profile_attribution_button`), disclosing every reciter, Commons filename, creator, license link, ShareAlike compliance status, Quran provenance, and SIL OFL 1.1 fonts.

---

## 2. Quran Recitation Streams Audit (`QuranicAudio.com` & `EveryAyah.com`)

### 2.1 Surah-Level Recitations (`DinlipiAudioCatalog.RECITERS`)

| Reciter ID | Display Name | Upstream Host & Path Pattern | Upstream Page | Cross-Check Evidence | Status |
|---|---|---|---|---|---|
| `alafasy` | শাইখ মিশারি রশিদ আল-আফাসি (`Mishary Rashid Alafasy`) | `https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/{001..114}.mp3` | `https://quranicaudio.com/quran/5` | `api.quran.com/api/v4/chapter_recitations/7` exact byte match (`S1=839808`, `S108=401536`, `S114=811136`); `114/114` HTTP 200 | `Verified` (HTTPS URL/headers); `Requires physical-device QA` (full listen) |
| `husary` | শাইখ মাহমুদ খলিল আল-হুসারি (`Mahmoud Khalil Al-Husary`) | `https://download.quranicaudio.com/quran/mahmood_khaleel_al-husaree/{001..114}.mp3` | `https://quranicaudio.com/quran/6` | `api.quran.com/api/v4/chapter_recitations/6` cross-checked (`S1=919680`, `S2=191328384`, `S108=530560`, `S114=917632`); `114/114` HTTP 200 | `Verified` (HTTPS URL/headers); `Requires physical-device QA` |
| `abdul_basit` | শাইখ আব্দুল বাসিত আব্দুস সামাদ (`Abdul Basit Abdus Samad`) | `https://download.quranicaudio.com/quran/abdul_basit_murattal/{001..114}.mp3` | `https://quranicaudio.com/quran/1` | `api.quran.com/api/v4/chapter_recitations/2` exact byte match (`S1=1132672`, `S2=232575104`, `S108=444544`, `S114=827520`); `114/114` HTTP 200 | `Verified` (HTTPS URL/headers); `Requires physical-device QA` |

### 2.2 Ayah-Level Recitation (`QuranService.getAudioUrl`)

- **Pattern:** `https://everyayah.com/data/Alafasy_128kbps/{surah:03d}{ayah:03d}.mp3`
- **Sample Probe:** `001001.mp3` returned `HTTP 200`, `Content-Type: audio/mpeg`, `146,830` bytes.
- **License & Redistribution Boundary (`Requires scholar/legal review` if changed):**
  - Neither `QuranicAudio.com` nor `EveryAyah.com` attaches a formal Creative Commons / SPDX license descriptor to individual MP3 files; they provide free public non-commercial Quran streaming endpoints.
  - **Current Architecture:** Dinlipi streams directly over HTTPS on user tap, does **not** bundle any MP3s in the APK, does **not** mirror or resell files, and displays source + reciter attribution in-app (`AudioAttributionScreen.kt`). If Dinlipi later adds offline downloading or mirrors recitations on private CDNs, formal written permission or license confirmation from the respective recitation distributors must be obtained first.

---

## 3. Wikimedia Commons Audio Audit (Nasheed & Adhan)

All 6 URLs from Sprint 2.8 were queried against `commons.wikimedia.org/w/api.php?action=query&prop=revisions|imageinfo|categories` and fetched with `Range: bytes=0-2047` via [`scripts/validate_audio_urls.ps1`](file:///c:/Users/mdmos/Downloads/dinlipi/scripts/validate_audio_urls.ps1).

### 3.1 Playable Production Tracks (`DinlipiAudioCatalog.NASHEED_TRACKS` — 4 Tracks)

| Track ID | Original Commons Filename | Creator / Uploader | Verified License | Size / Codec / Duration | ShareAlike & Attribution Compliance | Status |
|---|---|---|---|---|---|---|
| `nasheed_alhamdulillah_jawad` | `Jawad_Syed_-_Alhamdulilah_(Vocal_Only_Nasheed).flac` | Creator: `Jawad Syed (YouTube: SyedsLife, ID Xq0NZOssd5s)` · Commons uploader: `User:999real` | `CC BY 3.0 Unported` (`https://creativecommons.org/licenses/by/3.0/`) | `18,607,724 B` · `audio/x-flac` (`FLAC/fLaC`) · `189s` (verified) | Attribution preserved (`Jawad Syed / SyedsLife`), license URL linked, no modifications applied | `Verified` (metadata/stream); `Requires physical-device QA` |
| `nasheed_masnavi_ramazan` | `MasnaviRamazaan-BaazKhaani160.ogg` | `Saeed Hatamzadeh-Varmazyar` (Commons Own Work, `2015-10-10`) | `CC BY-SA 4.0` (`https://creativecommons.org/licenses/by-sa/4.0/`) | `2,292,118 B` · `application/ogg` (`OGG/OggS`) · `298.75s` (displayed `299s`) | Unmodified direct streaming; see Section 3.3 for CC BY-SA 4.0 compliance analysis | `Verified` (metadata/stream); `Requires physical-device QA` |
| `adhan_aaqib_azeez` | `The_Adhan_-_Muslim_Call_to_Prayer_-_Aaqib_Azeez.mp3` | `Aaqib Azeez` (Uploader: `User:Atcovi`, Own Work `2020-12-23`) | `CC BY-SA 4.0` (`https://creativecommons.org/licenses/by-sa/4.0/`) | `1,448,294 B` · `audio/mpeg` (`MP3/MPEG-Sync`, 128 kbps 44.1 kHz, ~90.5s est., `durationVerified=false`) | Unmodified direct streaming; full creator + uploader + license URL shown in-app | `Verified` (metadata/stream); `Requires physical-device QA` |
| `adhan_maahur_saeed` | `AzaanMaahur.ogg` | `Saeed Hatamzadeh-Varmazyar` (Commons Own Work, `2015-10-10`) | `CC BY-SA 4.0` (`https://creativecommons.org/licenses/by-sa/4.0/`) | `2,289,817 B` · `application/ogg` (`OGG/OggS`) · `168.00s` (verified) | Unmodified direct streaming; full creator + license URL shown in-app | `Verified` (metadata/stream); `Requires physical-device QA` |

### 3.2 Quarantined Unverified Tracks (`DinlipiAudioCatalog.QUARANTINED_UNVERIFIED_TRACKS` — 2 Tracks)

| Track ID | Original Commons Filename | Upstream Metadata Found | Reason Quarantined from Production UI | Status |
|---|---|---|---|---|
| `nasheed_praise_before_dawn` | `Praise_God_before_dawn.wav` | Uploader `User:Yyaabb` (`2022-08-22`), `"Islamic heritage special in yemen"`, `17,045,582 B` uncompressed `WAV/RIFF` (`audio/x-wav`) | 1) Sprint 2.8 code misattributed creator as `"উম্মাহ ভয়েস আর্কাইভ"`; 2) Unverified instrumental content (`Requires human listening QA`); 3) 17.05 MB uncompressed WAV unsuitable for mobile streaming. | `Isolated / Quarantined` |
| `adhan_call_to_worship` | `Islamic_call_to_worship.oga` | Uploader `User:Mahfoudou` (`2017-11-23`), `1,295,539 B` (`OGG/OggS`, `210.05s`), Arabic description: `"نظرة عن تعريف الأذان ومشروعيّته"` | 1) Description translates to *"An overview on the definition of Adhan and its legitimacy"* — a talk/lecture rather than a classical Adhan recitation, contradicting the Sprint 2.8 title `"ক্লাসিক আযান তিলাওয়াত"`; 2) Original creator `User:Mahfoudou` was omitted. | `Isolated / Quarantined` |

### 3.3 CC BY-SA 4.0 ShareAlike Compliance Analysis

- Under Creative Commons Attribution-ShareAlike 4.0 International (Section 3(b)), the ShareAlike obligation applies when creating or distributing **Adapted Material** (remixes, trims, transcodes, overlays, or modifications).
- Dinlipi **does not bundle, trim, transcode, remix, or adapt** any CC BY-SA 4.0 audio files; `DinlipiMediaPlaybackService` / ExoPlayer streams the original upstream Wikimedia Commons URL verbatim (`Unmodified`).
- Full attribution required under Section 3(a) — creator/uploader identity, original work title/filename, license name + URI (`https://creativecommons.org/licenses/by-sa/4.0/`), source Commons link, and explicit unmodified notice — is surfaced both in `AudioLibraryScreen` track cards and on `AudioAttributionScreen.kt`.

---

## 4. Bundled Typography & Font Licensing (`app/src/main/res/font/`)

All bundled TrueType fonts were inspected locally via `.NET GlyphTypeface`:

| Resource ID(s) | Family & Version | Copyright / Designer Verified in TTF | License | Modification Status |
|---|---|---|---|---|
| `hind_siliguri.ttf`, `hind_siliguri_medium.ttf`, `hind_siliguri_semibold.ttf`, `hind_siliguri_bold.ttf` | Hind Siliguri | `2015 Indian Type Foundry` | `SIL Open Font License 1.1 (OFL)` | Unmodified TTF redistribution |
| `amiri_regular.ttf`, `amiri_bold.ttf`, `amiri_quran.ttf` | Amiri (`1.002`) & Amiri Quran (`1.003`) | `2010–2022, The Amiri Project Authors` | `SIL Open Font License 1.1 (OFL)` | Unmodified TTF redistribution |
| `scheherazade_new.ttf`, `scheherazade_new_bold.ttf` | Scheherazade New (`4.5`) | `1994–2026 SIL Global` | `SIL Open Font License 1.1 (OFL)` | Unmodified TTF redistribution |

- **Typography Honest-Label Fix:** In `Type.kt`, `QuranArabicScriptStyle.HAFIZI` previously labeled Scheherazade New `"বাংলাদেশে প্রচলিত হাফেজী মাজীদ"` even though it renders the exact same Uthmani JSON dataset (`ت`, `ن`, `ٱ`, madd/waqf encoding) in clear Naskh glyphs rather than an Indo-Pak/Calcutta script file. It is now transparently labeled `"স্পষ্ট নাসখ (Scheherazade)"` with description `"বাংলাদেশে জনপ্রিয় স্পষ্ট হরকতের নাসখ ফন্ট (একই উসমানী টেক্সট)"`.
- Full OFL 1.1 font notices are disclosed in [`AudioAttributionScreen.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/ui/screens/AudioAttributionScreen.kt).

---

## 5. Audio Reliability Hardening Applied (Sprint 2.9)

- [`DinlipiAudioController.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/services/DinlipiAudioController.kt):
  - Fixed `MediaController` lifecycle disconnection handling (`MediaController.Listener.onDisconnected`), stale `controllerFuture` reset, duplicate `Player.Listener` registration guard, and active state resync on reconnect.
  - Added `retryCurrentTrack(...)` so tapping retry from `Player.STATE_IDLE` after transient network failure calls `prepare() + play()` instead of calling `play()` on an unprepared idle player.
  - Added specific HTTP/network Bengali diagnostics (403/404, 429 rate-limit, 5xx, timeout/DNS).
  - Bound `releaseController()` in `DinlipiAppRoot` `DisposableEffect(Unit)`.
- [`DinlipiMediaPlaybackService.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/services/DinlipiMediaPlaybackService.kt):
  - Enforced single foreground `MediaSession` cleanup (`player.stop()`, `player.clearMediaItems()`) in `onDestroy()`.
- [`QuranReaderScreen.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/ui/screens/QuranReaderScreen.kt):
  - Resolved dual-player clash: pauses global `Media3` background player when ayah audio starts, requests `AudioManager` focus cleanly (`AudioManager.AUDIOFOCUS_GAIN_TRANSIENT` + `AUDIOFOCUS_LOSS`), prevents `STATE_IDLE` crash on `MediaPlayer` listeners, and renders inline Bengali retry banners on ayah audio error.
- [`MainActivity.kt`](file:///c:/Users/mdmos/Downloads/dinlipi/app/src/main/java/com/example/MainActivity.kt):
  - Added one-time non-blocking Android 13+ (`POST_NOTIFICATIONS`) request when initiating background audio.

