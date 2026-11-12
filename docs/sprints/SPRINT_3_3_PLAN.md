# Sprint 3.3 Implementation Plan — Masnun Dua Library & Amal Integration

**Branch:** `sprint/3.3-masnun-dua-library` (branched from `v3.2-stable` at `8a49430dde8acfde26dee9e617fd2fe2afdb8bbf`)  
**Scope Rule:** Focus exclusively on Masnun Dua Library, verified offline content, favorites persistence, and safe Add-to-Amal integration with customizable daily targets.

---

## 1. Objectives & Requirements

1. **Remove Unfinished Placeholder:** Replace `VerifiedContentPlaceholderCard("দৈনিক মাসনূন দোয়া (স্কিমা: /content/dua)")` in `AmalScreen.kt` (`IslamicCornerSubScreen`) with a real, interactive entry card launching `MasnunDuaScreen` (`"dua_library"`), plus a compact shortcut in `HomeScreen.kt` (`DailyAmalShortcutsCard`).
2. **Primary-Source-Verified Offline Masnun Dua Catalog (`MasnunDuaService.kt`):**
   - Strictly include only Duas verified against `docs/ISLAMIC_CONTENT_AUDIT.md` or verified primary Hadith compilations (`Sahih al-Bukhari`, `Sahih Muslim`, `Sunan Abi Dawud`, `Jami at-Tirmidhi`, `Sunan Ibn Majah`, `Sunan an-Nasa'i`, `Al-Quran`). Exclude any `Da'if` narration.
   - Cover 9 structured categories:
     1. সকাল ও সন্ধ্যা (`morning_evening`)
     2. ঘুম ও জাগরণ (`sleep_waking`)
     3. সালাত ও মসজিদ (`prayer_mosque`)
     4. খাদ্য ও পানীয় (`food_drink`)
     5. ঘর ও সফর (`home_travel`)
     6. পবিত্রতা ও প্রাকৃতিক দোয়া (`purity_nature`)
     7. বিপদ ও মানসিক প্রশান্তি (`distress_peace`)
     8. ইস্তেগফার ও তাসবিহ (`istighfar_tasbih`)
     9. দুনিয়া, আখিরাত ও রিযিক (`dunya_akhirah`)
   - Separate Arabic script (`arabicText`), Bengali pronunciation guide (`pronunciationBn`), Bengali translation/meaning (`meaningBn`), occasion/context (`occasionBn`), Hadith/Quran reference (`referenceBn`), Hadith grade (`hadithGradingBn`), and recommended daily target (`recommendedDailyTarget`).
3. **Search, Category Filter & Favorites Persistence:**
   - Instant client-side search across title, Arabic, pronunciation, meaning, reference, and category.
   - Filter chips for `সব`, `পছন্দের`, and all 9 categories.
   - Room-backed `FavoriteDuaEntity` (`favorite_duas` table) so favorites persist across restarts and backup/restore.
4. **Add Dua to Amal List + Configurable Daily Target:**
   - Add any Dua to the user's `HabitEntity` Amal list with selectable targets (`১`, `৩`, `৭`, `৩৩`, or custom positive integer `১..৯৯৯`).
   - Add nullable indexed column `sourceDuaId: String?` on `habits` table (`HabitEntity`).
   - Prevent duplicate habits for the same `sourceDuaId`: if an active habit linked to that `sourceDuaId` already exists, report `AlreadyLinked` (or offer updating its daily target without creating duplicate rows).
   - Deleting a habit removes only the `HabitEntity` + `HabitLogEntity` rows — it never removes or alters the Dua in `MasnunDuaService` or `FavoriteDuaEntity`.
5. **Non-Destructive Database & Backup Upgrade (`v11 -> v12`):**
   - Increment Room database `version = 12` (`exportSchema = true`, generating `app/schemas/com.example.data.DinlipiDatabase/12.json`).
   - Implement non-destructive `MIGRATION_11_12`: `ALTER TABLE habits ADD COLUMN sourceDuaId TEXT`, `CREATE INDEX IF NOT EXISTS index_habits_sourceDuaId ON habits(sourceDuaId)`, and `CREATE TABLE IF NOT EXISTS favorite_duas (duaId TEXT NOT NULL, createdAt INTEGER NOT NULL, PRIMARY KEY(duaId))`.
   - Bump `AppConfig.BACKUP_SCHEMA_VERSION = 12` and support restoring schema versions `1..12` in `BackupRestoreService.kt` cleanly.
6. **UI/UX & Theme Parity:**
   - Dedicated `MasnunDuaScreen.kt` respecting Light & Dark themes, `arabicTextStyle`, Bengali typography, responsive narrow widths (`320dp`), and large font scale.
   - Subtle `"মাসনূন দোয়া"` badge on Dua-linked habits in `AmalScreen.kt` (`HabitTrackerSubScreen`).

---

## 2. Verification Plan (`Sprint33MasnunDuaTest.kt`)

1. **Catalog Integrity Tests:** All 27 Duas have non-blank `id`, `titleBn`, `arabicText`, `pronunciationBn`, `meaningBn`, `referenceBn`, `hadithGradingBn`, positive `recommendedDailyTarget`, unique `id`s, zero `দুর্বল`/`যঈফ`/`জাল` gradings, and coverage of all 9 categories.
2. **Search & Filter Tests:** Bengali keyword search, Arabic/reference search, category filtering, and favorites-only filtering.
3. **Room Migration `11 -> 12` Test:** Seed a `v11` SQLite DB with existing `habits`, `habit_logs`, `goals`, `app_settings`; run `MIGRATION_11_12` + open `DinlipiDatabase` v12; confirm zero data loss, `sourceDuaId == null` on legacy habits, and full read/write on `favorite_duas` and `sourceDuaId`.
4. **Backup/Restore Backward Compatibility Test:** Import a `v11` JSON backup (no `favoriteDuas` / `sourceDuaId`) and a `v12` backup into v12 DB cleanly.
5. **Repository Integration Tests:** Add Dua with custom target, duplicate prevention (`AlreadyLinked` vs target update), persistence across repository reload, deleting linked habit leaves Dua Library & Favorites untouched, and existing Amal habits preserved.
6. **Compose UI Tests (Light & Dark Themes, 320dp & Large Font Scale):** Render `MasnunDuaScreen`, test search filter, category chip switch, favorite toggle, Dua details modal, and Add-to-Amal target configuration dialog.

