DINLIPI — SELECTED FEATURE PROTOTYPE
===================================

Files
-----
Dinlipi_Selected_Feature_Prototype.html
  A standalone interactive HTML prototype derived from the user's uploaded
  Dinlipi v2 HTML prototype. Open it in a modern desktop or mobile browser.

Design
------
The original Emerald/Gold design system, phone preview, card language,
Tasbih graphics, breathing dial, 99 Names presentation, and five-tab
navigation were retained as the visual reference.

The five bottom tabs are:
1. Home (হোম)
2. Ibadah (ইবাদত)
3. Quran (কুরআন)
4. Life (জীবন)
5. Deen (দ্বীন)

The Menu is a secondary utility screen, not a sixth bottom tab.

Feature selection shown in this prototype
-----------------------------------------
KEEP / INTEGRATE
- Home prayer overview, daily reflection, quick actions, progress overview.
- Ibadah: one Tasbih feature with selectable counter/bead/ring/tap modes,
  Adhkar, fasting tracker, Salah tracker.
- Quran: Digital Quran, Hafezi reader preview, Noorani Qaida preview,
  Khatm plan, Surah index, audio-library entry point.
- Life: custom routine, daily goals, focus timer, breathing exercise,
  one detailed Muhasabah flow.
- Deen: Prophet stories/timeline, 99 Names learning, quiz, dua and hadith.
- Secondary utilities: Qibla, Zakat calculator, location, settings and backup.

MERGE
- Tasbih modes are one feature with different display modes.
- Detailed Muhasabah is kept in Life; the duplicate detailed diary card
  was removed from Menu. The Menu shortcut routes to Life > Muhasabah.
- Progress is represented through the Home progress heatmap/summary rather
  than a duplicate primary progress tab.
- Quran reading modes are presented within one Quran tab.

NOT SHOWN AS PRIMARY NAVIGATION
- Separate Garden screens, separate Progress screen, and extra Profile screen.
  These were not added as extra bottom tabs in this prototype. Existing
  production data/services must not be deleted just because a screen is
  not shown here.

Prototype interaction
---------------------
- Five bottom tabs and their sub-tabs are clickable.
- Tasbih modes and counters are interactive; counter/theme and a few notes
  persist in browser local storage where supported.
- Surah index includes the 114 Surah metadata taken from the uploaded
  Android source's Surah JSON assets. The modal reader is only a visual
  prototype; full Quran text should continue to use the project's source data.
- Hafezi and Noorani screens demonstrate the UI. Native PDF rendering and
  the complete Qaida content are not implemented in this HTML prototype.
- Prayer times, dates, user profile, progress, location and fasting figures
  are demo values. The prototype does not use GPS, a prayer-time API, a live
  Hijri calendar service, or live audio playback.

Accuracy and release notes
--------------------------
- Some source prototype text that implied unverified religious virtues,
  global counters, exact medical benefits or automatic content verification
  was replaced with cautious demo/verification notes.
- The 4-7-8 feature is presented as a general relaxation exercise, not as
  Sunnah or an Islamic act of worship. Users should stop if uncomfortable.
- Quran, Hadith, dua, 99 Names, Prophet-history and quiz content still require
  proper source verification and qualified review before production release.
- The Hafezi PDF was present in the uploaded Android source archive; this
  HTML file does not embed or distribute that PDF. Edition and license must
  be checked before release.

How to open
-----------
1. Download the HTML file.
2. Open it with Chrome, Edge, Firefox or another modern browser.
3. For best font appearance, keep internet access available so Google Fonts
   can load Hind Siliguri and Amiri. System fallback fonts are used otherwise.
4. Click the five bottom tabs, then the sub-tabs and action cards.

Important
---------
This is a UI/UX review prototype, not the final Android application. It does
not modify the uploaded Android source or its Room database. The existing
Kotlin/Compose project, Room version 16 database and user records must be
preserved during real implementation.
