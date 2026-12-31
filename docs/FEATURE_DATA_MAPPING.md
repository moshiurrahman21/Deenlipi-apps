# DINLIPI — FEATURE AND DATA MAPPING
**Mapping Strategy:** Connect every prototype UI element to existing production Kotlin classes, Room Entities, DAOs, and ViewModels. Zero fake data; zero destructive migrations.

---

## 1. Top-Level Tab 1: Home (হোম)

| Prototype UI Element | Existing Kotlin Component / Screen | Existing Room Entity / Data Source | ViewModel / Service Binding |
| :--- | :--- | :--- | :--- |
| **Top Date Header Bar** | `HomeScreen.kt:HomeHeaderBar` | `AppSettingsEntity`, `PrayerSchedule` | `DinlipiViewModel.uiState.settings`, `PrayerTimesService` |
| **Hero Next Waqt Card** | `HomeScreen.kt:NextPrayerHomeCard` | `DailyPrayerSchedule`, `currentTime24` | `state.prayerSchedule`, `state.currentTime24` |
| **Countdown Seconds Ring** | `HomeScreen.kt:NextPrayerHomeCard` (`home_prayer_countdown_ring`) | `countdownSeconds % 60` | Dynamic calculation from `state.prayerSchedule` |
| **Muhasabah 3-Face Rating** | `HomeScreen.kt:HomeMuhasabahQuickRateCard` | `JourneyHeartState`, `ReviewEntity` | `state.journeyHeart.currentStreak`, `DinlipiViewModel.saveReview` |
| **6-Action Quick Grid** | `HomeScreen.kt:HomeQuickActionsGrid` | Navigation callbacks to Tabs 2, 3, 4, 5 | Direct tab switcher in `MainActivity.kt` |
| **Amal Heatmap Grid** | `HomeScreen.kt:AmalStreakHeatmapCard` | `PrayerRecordEntity`, `HabitLogEntity` | Aggregated from `state.prayerRecords` and `state.habitLogs` |
| **Daily Hadith Card** | `HomeScreen.kt:DailyInspirationCard` | `IslamicInspirationShareService` | `IslamicInspirationShareService.curatedQuotes` |

---

## 2. Top-Level Tab 2: Ibadah (ইবাদত)

| Prototype UI Element | Existing Kotlin Component / Screen | Existing Room Entity / Data Source | ViewModel / Service Binding |
| :--- | :--- | :--- | :--- |
| **Tasbih (Beads 3D Mode)** | `DigitalTasbihScreen.kt` | `DhikrEntity`, `TasbihSessionEntity` | `DinlipiViewModel.incrementTasbih`, `AppSoundFeedbackService` |
| **Tasbih (Tally Counter Mode)** | `DigitalTasbihScreen.kt` | `TasbihSessionEntity` | `DinlipiViewModel.saveTasbihSession` |
| **Tasbih (Dial & Blind Tap)** | `DigitalTasbihScreen.kt` | `AppSettingsEntity.tasbihVibration` | `DinlipiViewModel.updateTasbihConfig` |
| **Morning/Evening Adhkar** | `MorningEveningAdhkarScreen.kt` | `MorningEveningAdhkarLogEntity` | `MorningEveningAdhkarService`, `toggleAdhkar` |
| **Fasting & Ramadan Tracker** | `RamadanScreen.kt` | `RamadanDayLogEntity`, `AppSettingsEntity` | `PrayerTimesService` (Sehri/Iftar), `DinlipiViewModel` |
| **5-Waqt Prayer Tracker** | `PrayerTrackerScreen.kt:ObligatoryPrayerCard` | `PrayerRecordEntity`, `SunnahRecordEntity` | `DinlipiViewModel.recordPrayer`, `clearPrayerRecord` |
| **After-Prayer 6 Adhkar** | `PrayerTrackerScreen.kt:AfterPrayerAmalTab` | `AfterPrayerAmalLogEntity` | `AfterPrayerAmalService.verifiedAmalList` |
| **Prayer Consistency / Stats**| `PrayerTrackerScreen.kt:PrayerHistoryTab` | `PrayerRecordEntity` | `PrayerAnalyticsService.calculateMonthlySummary` |

---

## 3. Top-Level Tab 3: Quran (কুরআন)

| Prototype UI Element | Existing Kotlin Component / Screen | Existing Room Entity / Data Source | ViewModel / Service Binding |
| :--- | :--- | :--- | :--- |
| **Digital Quran (114 Surahs)**| `QuranHomeScreen.kt`, `QuranReaderScreen.kt` | `surahs.json`, `juz.json` (assets) | `QuranService.getSurahsMeta`, `QuranReaderScreen` |
| **15-Line Hafezi PDF Mushaf** | `HafeziPdfReaderScreen.kt` | `hafezi_15line_mushaf.pdf` (assets) | `HafeziPdfRendererService.renderPageBitmap` |
| **Noorani Reader & Qaida** | `NooraniQuranScreen.kt` | `QuranEditionManager` | `QuranEditionManager.verifyEditionIntegrity` |
| **Audio Library & Recitation**| `AudioLibraryScreen.kt`, `MiniAudioPlayerBar.kt` | Media3 ExoPlayer | `DinlipiAudioController.playQuranSurah` |
| **Khatm Planner** | `QuranHomeScreen.kt:QuranGoalAndKhatamCard` | `QuranGoalEntity`, `QuranHistoryEntity` | `DinlipiViewModel.updateQuranGoal`, `QuranProgressService` |
| **Ayah Bookmarks & Notes** | `QuranHomeScreen.kt`, `QuranReaderScreen.kt` | `QuranBookmarkEntity` | `DinlipiViewModel.toggleQuranBookmark` |

---

## 4. Top-Level Tab 4: Life (জীবন)

| Prototype UI Element | Existing Kotlin Component / Screen | Existing Room Entity / Data Source | ViewModel / Service Binding |
| :--- | :--- | :--- | :--- |
| **Time-Based Routine (4 parts)**| `MyLifeScreen.kt:LifeSubTab0` | `RoutineEntity`, `RoutineLogEntity` | `DinlipiViewModel.toggleRoutineToday` |
| **+ নতুন রুটিন Custom Creator** | `MyLifeScreen.kt:AddRoutineDialog` | `RoutineEntity` (Room) | `DinlipiViewModel.saveRoutine` |
| **Daily Targets & Habits** | `MyLifeScreen.kt`, `HabitTrackerSubScreen` | `HabitEntity`, `HabitLogEntity`, `GoalEntity` | `DinlipiViewModel.saveHabit`, `adjustHabitCount` |
| **Islamic Focus Timer** | `FocusSessionScreen.kt` | `ActiveFocusSessionEntity`, `FocusSessionEntity`| `FocusTimerEngine`, `DinlipiViewModel.startFocusSession` |
| **৪-৭-৮ শ্বাসের ব্যায়াম 🌿** | `BreathingExerciseScreen.kt` | Custom State (Relaxation Engine) | 12 o'clock top-center dial, pulsing halo, haptics |
| **Detailed Muhasabah** | `MyLifeScreen.kt`, `ReviewEntity` | `ReviewEntity` (Enhanced with gratitude/mood) | `DinlipiViewModel.saveReviewEnhanced` |

---

## 5. Top-Level Tab 5: Deen (দ্বীন)

| Prototype UI Element | Existing Kotlin Component / Screen | Existing Room Entity / Data Source | ViewModel / Service Binding |
| :--- | :--- | :--- | :--- |
| **নবীদের সিলসিলা (Lineage Tree)**| New `ProphetsSilsilaScreen.kt` | Historical 25-Prophets chronology catalog | Integrated with `ProphetLifestyleService` |
| **নবীদের ঘটনা (Prophet Stories)**| `ProphetLifestyleScreen.kt` | `ProphetLifestyleService.lifestyleSegments` | `ProphetLifestyleService` daily sunnah & Seerah |
| **৯৯ নাম ও চ্যালেঞ্জ** | `NamesOfAllahScreen.kt` | `NamesOfAllahCatalog` (99 Names) | Level 1/2/3 30-Day challenge, card matrix |
| **ইসলামিক কুইজ ব্যাংক** | `IslamicAcademyScreen.kt`, `InteractiveLessonScreen.kt`| `AcademyProgressEntity`, 60-question bank | `IslamicAcademyService.getLessonById` |
| **৫৫+ মাসনূন দু'আ লাইব্রেরি** | `MasnunDuaScreen.kt` | `FavoriteDuaEntity`, `masnun_duas.json` | `MasnunDuaService.getAllDuas`, `toggleFavoriteDua` |
| **নির্বাচিত হাদিস সংগ্রহ** | `DailyInspirationCard`, `ShareCardDialog` | `IslamicInspirationShareService` | Curated Bukhari/Muslim quotes with share templates |

---

## 6. Secondary Utilities: Menu & Drawer (`tab-menu`)

| Prototype UI Element | Existing Kotlin Component / Screen | Existing Room Entity / Data Source | ViewModel / Service Binding |
| :--- | :--- | :--- | :--- |
| **কিবলা কম্পাস (Qibla)** | Qibla View in `AmalScreen` / `QiblaCompassDialog` | SensorManager / `QiblaService` | Dynamic bearing towards Kaaba (`21.4225° N, 39.8262° E`) |
| **যাকাত ক্যালকুলেটর (Zakat)** | `ZakatCalculatorDialog` | Gold/Silver Nisab constants | Computes 2.5% payable Zakat across assets |
| **জেলা নির্বাচন (Districts)** | `DistrictSelectorDialog.kt` | `BangladeshDistrict` catalog (64 districts) | `DinlipiViewModel.updateSettings.districtId` |
| **সেটিংস ও ডাটা ব্যাকআপ** | `ProfileScreen.kt` | JSON Export/Import | `BackupRestoreService.exportBackupJson/confirmRestore` |
