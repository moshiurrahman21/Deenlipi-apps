# DINLIPI — PROTOTYPE UI MAPPING
**Source Reference:** `design_reference/Dinlipi_Selected_Feature_Prototype.html` (299,052 bytes, 4,160 lines)
**Reference Dimensions:** 393px × 820px (Phone Viewport)

---

## 1. Top-Level Shell & Navigation Architecture

### 1.1 Bottom Navigation (5 Primary Tabs)
The application strictly enforces a **5-Tab Bottom Navigation Bar**:
1. **Home (হোম)** — `tab-home`, ID: `nav-home`
2. **Ibadah (ইবাদত)** — `tab-ibadah`, ID: `nav-ibadah`
3. **Quran (কুরআন)** — `tab-quran`, ID: `nav-quran`
4. **Life (জীবন)** — `tab-life`, ID: `nav-life`
5. **Deen (দ্বীন)** — `tab-learn`, ID: `nav-learn`

*Secondary Navigation:*
- **Menu (মেনু / সেটিংস ও টুলস)** — `tab-menu`: Accessible as a secondary overlay/screen via top bar or Deen utility link. It is NOT a 6th bottom tab.

---

## 2. Screen-by-Screen Breakdown & Interactions

### Screen 1: Home (হোম — `tab-home`)
- **Top Status & Header Bar:**
  - Dynamic Hijri Date (`২৩ জমাদিউস সানি, ১৪৪৮`), Bengali + English Date, District chip (`ঢাকা`).
  - Bell / Notification icon and Profile/Settings shortcut.
- **Hero Next Waqt Card:**
  - Arabic + Bengali next prayer name (e.g. `মাগরিব · المغرب`).
  - Large digital countdown clock (e.g. `০২:২৫:১৫ বাকি আছে`).
  - Circular seconds countdown indicator (`xx সে`).
  - Horizontal 5-Waqt prayer timeline row (Fajr, Dhuhr, Asr, Maghrib, Isha) with active waqt highlight.
- **Muhasabah Daily Rating Card:**
  - 3 Face buttons: ভালো (Good), মোটামুটি (Neutral), উন্নতি করি (Needs Improvement).
  - Streak badge (`৩ দিনের স্ট্রিক 🔥`).
- **6-Tile Quick Actions Grid:**
  - 📿 তসবিহ (Directly launches Tasbih in Ibadah)
  - 🤲 দু'আ খুঁজি (Opens Masnun Dua Library)
  - 🧭 কিবলা (Opens Qibla Compass)
  - 🌙 রোজার হিসাব (Opens Fasting & Ramadan Tracker)
  - ✨ ৯৯ নাম (Opens 99 Names Challenge)
  - 🎮 ইসলামিক কুইজ (Opens Quiz Bank)
- **Amal Streak Heatmap:**
  - 21-column visual consistency grid indicating daily amal density.
- **Daily Hadith & Inspiration Card:**
  - Daily verified Hadith/Ayah in Uthmanic Arabic and Bengali translation with social share trigger.

---

### Screen 2: Ibadah (ইবাদত — `tab-ibadah`)
Top Sub-Tabs (`switchIbadahTab`):
1. **📿 তসবিহ (`ibadah-tab-tasbih`):**
   - **4 Visual Modes Strip:**
     - 📿 **বাস্তব মালা (`tasbih-view-beads`):** Realistic 3D rotating bead string with animated bead sliding effect on count.
     - 📟 **ডিজিটাল কাউন্টার (`tasbih-view-tally`):** Realistic metallic tally counter with digital LCD display (`০০০০০`), clicker button, reset, and backlight toggle.
     - 🔘 **মডার্ন রিং (`tasbih-view-dial`):** Modern circular progress ring with central count.
     - 📱 **অন্ধ ট্যাপ (`tasbih-view-blind`):** Full-screen blind tap area with haptic feedback for counting without looking.
   - **Phrase Selector Pills:** سُبْحَانَ اللَّه, اَلْحَمْدُلِلَّه, اللهُ أَكْبَر, لَا إِلَهَ إِلَّا اللَّه, أَسْتَغْفِرُ اللَّه.
   - Target selector (33, 100, 1000) and sound/vibration toggles.
2. **🌅 আযকার (`ibadah-tab-azkar`):**
   - Morning Adhkar (সকালের আজকার), Evening Adhkar (সন্ধ্যার আজকার), and general Masnun adhkar with individual tap counters and progress indicators.
3. **🌙 রোজা (`ibadah-tab-fasting`):**
   - Sehri & Iftar live countdown for current district.
   - Fasting tracker (নিয়ত, রোজা আদায়, কাজা রোজা হিসাব, আইয়ামে বীজ ও সোমবার/বৃহস্পতিবারের সুন্নাত রোজা).
4. **🕌 সালাহ (`ibadah-tab-salah`):**
   - 5-Waqt Obligatory Prayer Cards (Fajr, Dhuhr, Asr, Maghrib, Isha).
   - Fast logging buttons: `[ ✓ আদায় ]`, `[ কাজা ]`, `[ ছুটেছে ]`.
   - Jama'at toggle: `[ 👥 জামাতে ]` vs `[ 👤 একাকী ]`.
   - After-prayer authentic 6 adhkar checklist (Ayatul Kursi, Tasbih Fatimi 33-33-34, Istighfar).

---

### Screen 3: Quran (কুরআন — `tab-quran`)
Mode Switcher (`switchQuranMode`):
1. **📱 ডিজিটাল কুরআন (`digital`):**
   - 114 Surahs index with Bengali translation, transliteration, revelation place (Makki/Madani), and ayah counts.
   - Instant search by Surah name in Bengali, English, Arabic, or number.
   - Modal reading view with dual Arabic/Bengali typography.
2. **📖 ১৫-লাইন হাফেজী মুসহাফ (`hafezi`):**
   - Authentic 15-line classical Hafezi Quran view with high-res offline rendering.
   - Page navigation, Juz & Surah jump, and last read bookmark.
3. **🌟 নূরানী কুরআন ও কায়দা (`qaida`):**
   - 100% offline Noorani Qaida (29 Arabic letters, Tajweed rules, Makhraj guide).
   - Complete 114 Surahs in large Indo-Pak Nastaleeq script.
4. **🎧 তিলাওয়াত ও অডিও হাব:**
   - Multi-reciter audio player with background playback, notification controls, and Surah playlists.
5. **🎯 খতম প্ল্যানার:**
   - Daily ayah targets based on target Khatm days (e.g. 30 days = ~20 ayahs/day).

---

### Screen 4: Life (জীবন — `tab-life`)
Sub-Tabs (`switchLifeTab`):
1. **রুটিন ও সুন্নাহ (`life-tab-routine`):**
   - Time-based routine divided into 4 natural day segments:
     - ভোর ও সকাল (ফজর থেকে ইশরাক)
     - কর্মব্যস্ত দুপুর (যোহর ও আসর)
     - সন্ধ্যা ও পরিবার (মাগরিব থেকে ইশা)
     - রাতের প্রস্তুতি ও মুহাসাবাহ
   - Custom Routine Creator: `+ নতুন রুটিন` dialog (title, time, category: সকাল/দুপুর/বিকাল/রাত).
2. **দৈনিক লক্ষ্য (`life-tab-target`):**
   - Micro-amals and habits (পানীয়ের সুন্নাত, মিসওয়াক, দান-সাদাকাহ, সত্যবাদিতা) with daily targets.
3. **ফোকাস টাইমার (`life-tab-focus`):**
   - Islamic Pomodoro Focus Timer (25 min focus, 5 min break).
   - Category selector: Study (পড়াশোনা), Work (কাজ), Quran (কুরআন), Reflection (মুহাসাবাহ).
4. **৪-৭-৮ শ্বাসের ব্যায়াম 🌿 (`life-tab-breathe`):**
   - Smooth 360° breathing dial clock starting from 12 o'clock top center:
     - ৪ সেকেন্ড শ্বাস গ্রহণ (Inhale)
     - ৭ সেকেন্ড ধরে রাখা (Hold)
     - ৮ সেকেন্ড শ্বাস ত্যাগ (Exhale)
   - Central pulsing halo circle expanding and contracting synchronously.
   - Sound and cycle counters for deep relaxation.
5. **মুহাসাবাহ (`life-tab-reflect`):**
   - Detailed night accounting (ভালো কাজের তালিকা, সংশোধনযোগ্য কাজ, কৃতজ্ঞতা, ও আগামীকালের পরিকল্পনা).

---

### Screen 5: Deen (দ্বীন — `tab-learn`)
Sub-Tabs (`switchLearnTab`):
1. **📜 নবীদের ঘটনা (`learn-tab-stories`):**
   - Featured stories of Prophets (আদম আ., নূহ আ., ইব্রাহিম আ., ইউসুফ আ., মূসা আ., মুহাম্মদ ﷺ) with episodic progress bars.
2. **🌳 নবীদের সিলসিলা (`learn-tab-tree`):**
   - Sacred lineage tree and chronology of 25 Prophets from Adam (AS) to Muhammad (ﷺ).
   - Timeline cards with lineage badges (মূল আদি ধারা, মানবজাতির ২য় পিতা, ইব্রাহিমী সিলসিলা, বনী ইসরাঈল ধারা), Arabic names, and Quran mention frequency.
   - Detail modal showing biographical summary and key lessons.
3. **✨ ৯৯ নাম (`learn-tab-names`):**
   - 99 Names of Allah matrix grid with Arabic, Bengali transliteration, meaning, and virtues.
   - 30-Day Memorization Challenge View (`namesChallengeView`) with daily 3-name challenge hero card.
4. **🎮 কুইজ (`learn-tab-quiz`):**
   - Interactive quiz bank covering Seerah, Quran, Hadith, and Islamic etiquette with XP and scores.
5. **🤲 দু'আ খুঁজি (`learn-tab-dua`):**
   - 55+ Categorized Masnun Duas for real-world life situations (মানসিক অস্থিরতা, ঋণমুক্তি, রোগমুক্তি, ইত্যাদি).
6. **📚 হাদিস (`learn-tab-hadith`):**
   - Curated Sahih Hadith collections with category filtering.

---

### Secondary Menu / Utility Drawer (`tab-menu`)
- **User Profile Strip:** Name, avatar, location, overall streak.
- **🧭 কিবলা কম্পাস (Qibla Compass):** Sensor-based Kaaba direction indicator.
- **💰 যাকাত ক্যালকুলেটর (Zakat Calculator):** Nisab calculator for gold, silver, cash, and investments.
- **🏙️ জেলা নির্বাচন (District Picker):** 64 districts of Bangladesh with GPS auto-locate fallback.
- **⚙️ সেটিংস ও ডাটা ব্যাকআপ (Settings & Backup):** Theme toggle, notification alarms, and Room JSON export/import.
