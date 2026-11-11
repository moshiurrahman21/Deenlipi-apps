# Dinlipi Audio Catalog URL Validation Report

- **Run Timestamp:** 2026-11-11T19:49:40+06:00
- **Strategy:** HTTP HEAD by default + small-range GET (`bytes=0-2047`) on representative Surahs & all Wikimedia tracks (zero full-file downloads).
- **Quran Recitation URLs:** 342 / 342 OK (0 failed)
- **Wikimedia Commons URLs:** 6 / 6 OK (0 failed)

## 1. Quran Reciters Summary (114 Surahs Each)

| Reciter ID | Reciter Name | Verified (200/206) | Failed | Content-Type | Sample Magic Header (S1, S2, S18, S36, S55, S67, S78, S114) |
|---|---|---|---|---|---|
| `alafasy` | Mishary Rashid Alafasy | 114 / 114 | 0 | `audio/mpeg` | S1=MP3/ID3v2, S2=MP3/ID3v2, S18=MP3/ID3v2, S36=MP3/ID3v2, S55=MP3/ID3v2, S67=MP3/ID3v2, S78=MP3/ID3v2, S114=MP3/ID3v2 |
| `husary` | Mahmoud Khalil Al-Husary | 114 / 114 | 0 | `audio/mpeg` | S1=MP3/ID3v2, S2=MP3/ID3v2, S18=MP3/ID3v2, S36=MP3/ID3v2, S55=MP3/ID3v2, S67=MP3/ID3v2, S78=MP3/ID3v2, S114=MP3/ID3v2 |
| `abdul_basit` | Abdul Basit Abdus Samad | 114 / 114 | 0 | `audio/mpeg` | S1=MP3/ID3v2, S2=MP3/ID3v2, S18=MP3/ID3v2, S36=MP3/ID3v2, S55=MP3/ID3v2, S67=MP3/ID3v2, S78=MP3/ID3v2, S114=MP3/ID3v2 |

## 2. Failed Quran URLs (if any)

None — all 342 Quran recitation URLs returned HTTP 200/206 with audio/mpeg headers.

## 3. Wikimedia Commons Audio Tracks (Range GET `0-2047`)

| Track ID | Status | Outcome | Content-Type | Bytes | Magic Header |
|---|---|---|---|---|---|
| `nasheed_alhamdulillah_jawad` | 206 | OK_PARTIAL | `audio/x-flac` | 18607724 | `FLAC/fLaC` |
| `nasheed_masnavi_ramazan` | 206 | OK_PARTIAL | `application/ogg` | 2292118 | `OGG/OggS` |
| `nasheed_praise_before_dawn` | 206 | OK_PARTIAL | `audio/x-wav` | 17045582 | `WAV/RIFF` |
| `adhan_aaqib_azeez` | 206 | OK_PARTIAL | `audio/mpeg` | 1448294 | `MP3/MPEG-Sync` |
| `adhan_maahur_saeed` | 206 | OK_PARTIAL | `application/ogg` | 2289817 | `OGG/OggS` |
| `adhan_call_to_worship` | 206 | OK_PARTIAL | `application/ogg` | 1295539 | `OGG/OggS` |

## 4. Sample Surah Size Monotonicity & Content Check (Selected Surahs)

> **Honesty Note:** HTTP 200 + `audio/mpeg` + MP3 header confirms reachable, non-empty MP3 streams at canonical QuranicAudio paths, NOT full perceptual human listening of all 342 files. See `AUDIO_LICENSE_AUDIT.md` & Sprint 2.9 QA checklist for manual playback scope.

| Reciter | Surah 1 Bytes | Surah 2 (longest) Bytes | Surah 108 (shortest) Bytes | Surah 114 Bytes |
|---|---|---|---|---|
| `alafasy` | 839808 | 120888301 | 401536 | 811136 |
| `husary` | 919680 | 191328384 | 530560 | 917632 |
| `abdul_basit` | 1132672 | 232575104 | 444544 | 827520 |
