# Dinlipi (দিনলিপি) — Islamic Life Management & Personal Growth App

> **"ছোট পদক্ষেপ। ধারাবাহিকতা। আত্মউন্নয়ন। সুন্দর জীবন।"**

**Dinlipi (দিনলিপি)** is a private, local-first Android application built with **Kotlin, Jetpack Compose, Material 3, and Room SQLite** for Bengali-speaking Muslims who want to connect their **Deen** (Islamic habits, prayer times, tasbih, sadaqah savings) and **Dunya** (daily routines, tasks, life goals, and daily reflection) through small, consistent steps.

---

## Key Features Implemented

1. **হোম (Home Dashboard)**
   - **Gentle Pending Reminder Banner**: Dismissible daily nudge showing the top pending task, habit, or routine.
   - **আমার আমলের প্রতিফলন (Visual Balance Scale)**: Compact golden Compose Canvas balance scale that tilts smoothly (`±15°` max) based on real user entries (`ভালো কাজ` + completed habits vs. `যে অভ্যাস বদলাতে চাই`) with automatic deduplication so completed habits are never double-counted, collapsible today's log with edit/delete, and the mandatory humility disclaimer.
   - **অগ্রযাত্রার আলো (30-Day Journey Heart)**: Animated golden-glow heart visual with a 30-dot history strip, completed days, forgiving current streak, best streak, progress percentage, and quick access to the 30-day share card.
   - **নামাজের সময়সূচি (Prayer Times Card)**: Offline astronomical calculation (`Asia/Dhaka` timezone) for all **64 districts across 8 divisions of Bangladesh** (default: Karachi method, Hanafi Asr), with per-prayer minute adjustments, live countdown, and midnight rollover to tomorrow's Fajr.
   - **আজকের সারসংক্ষেপ (Today's Summary)**: Top 3 priority tasks with quick-complete checkboxes, Routine & Amal progress bars, and next scheduled routine activity.

2. **আমার জীবন (My Life)** — Sub-tabs: `রুটিন · কাজ · লক্ষ্য`
   - **Routine Timeline**: Customizable daily schedule with start/end validation (`end > start`), days-of-week selector, `"এখন"` (current) highlight, `"পরবর্তী"` dashed border, and daily completion ticks.
   - **Priority Tasks**: Filter by `আজ`, `আসন্ন`, `সম্পন্ন`, and `মেয়াদোত্তীর্ণ` with Bengali counts, priority badges (`অবশ্যই করণীয়`, `করা উচিত`, `ঐচ্ছিক`), and optional Goal linking.
   - **Life Goals**: 7 categories (`দ্বীন`, `ক্যারিয়ার`, `শিক্ষা`, `আর্থিক`, `স্বাস্থ্য`, `পরিবার`, `ব্যক্তিগত উন্নয়ন`) with automatic progress calculation from linked tasks.

3. **আমল (Amal)** — Sub-tabs: `অভ্যাস · ইসলামিক কর্নার · সদকা সঞ্চয়`
   - **Habit Tracker**: Starts with 1 default habit (`ফজরের নামাজ`) on a brand-new database; supports custom habits with `+`/`−` daily target counters, 7-day dots, 30-day counts, and forgiving streaks.
   - **Islamic Corner**: Interactive Digital Tasbih counter with haptic vibration, phrase presets, and target counts; full Prayer Times view; and clearly marked verified-content placeholders for Quran (`/content/quran`) and Daily Dua (`/content/dua`) without any invented verses or Hadith.
   - **Sadaqah Savings Tracker**: Track personal charity savings goals and deposits with a confirmation dialog before marking `"দান করেছি"`.

4. **অগ্রগতি (Progress)** — Sub-tabs: `চার্ট · শেয়ার · দৈনিক রিভিউ`
   - **Charts**: Custom Canvas 7-day bar charts (good deeds, correction entries, routine %, completed tasks), 30-day summary, and goal progress bars.
   - **1080×1080 PNG Share Cards**: Native Android `Bitmap` + `Canvas` generator for 4 card types (`ধারাবাহিকতা`, `৩০ দিনের যাত্রা`, `চ্যালেঞ্জ`, `সাপ্তাহিক সারসংক্ষেপ`) with optional user name toggle, mandatory footer (`"ব্যক্তিগত অভ্যাস-ট্র্যাকিং, আমলের মাপ নয়"`), native share sheet via `FileProvider`, and gallery download.
   - **Daily Review (দৈনিক রিভিউ)**: Private evening reflection journal with edit/delete history.

5. **প্রোফাইল ও ডেটা নিরাপত্তা (Profile & Data Safety)**
   - Versioned JSON **Backup Export**, schema-validated **JSON Restore** with preview confirmation, clearly labeled **`[ডেমো]` Demo Data Loader**, and safe **Reset**.

---

## Prerequisites & Build Commands

- **JDK**: Java 17+ (compile target Java 11)
- **Android SDK**: API 36 (`minSdk = 24`, `targetSdk = 36`)
- **Build System**: Gradle (Kotlin DSL)

### Run Unit Tests
```bash
gradle :app:testDebugUnitTest
```

### Build Debug APK
```bash
gradle assembleDebug
```
Output APK location when built:
`app/build/outputs/apk/debug/app-debug.apk`
