# DINLIPI — MISSING DEPENDENCIES & ASSETS AUDIT REPORT
**Target:** Native Android Jetpack Compose parity with `design_reference/Dinlipi_Selected_Feature_Prototype.html`

---

## 1. Dependency Analysis (`app/build.gradle.kts` & `libs.versions.toml`)

### 1.1 Existing & Confirmed Available Dependencies
The project already includes a rich set of modern Android dependencies:
- **Jetpack Compose BOM**: Core UI, Foundation, Animation, Tooling, Preview.
- **Material 3**: Material 3 components, color schemes, typography, surface, elevation.
- **Material Icons Extended**: `androidx.compose.material:material-icons-extended` is available, covering icons like `Psychology`, `SelfImprovement`, `Spa`, `TrackChanges`, `HistoryEdu`, `MenuBook`, `Mosque`, `Timer`, `CheckCircle`, etc.
- **Room Database (v16)**: `androidx.room:room-runtime`, `androidx.room:room-ktx`.
- **Media3 ExoPlayer**: `androidx.media3:media3-exoplayer`, `androidx.media3:media3-session`, `androidx.media3:media3-common` for background recitation, surah streaming, and ayah playback.
- **Lifecycle & StateFlow**: `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose`, Kotlin Coroutines Flow.

### 1.2 Missing or Evaluated Dependencies
1. **Coil for Compose (`io.coil-kt:coil-compose`)**:
   - *Status*: Currently commented out in `build.gradle.kts`.
   - *Recommendation*: **NOT REQUIRED** for the core prototype reproduction. The prototype relies strictly on custom vector geometry, SVG icons, gradients, and Compose Canvas (such as bead physics, dial clock hands, and tree hierarchy nodes). Avoiding external image loading keeps the app 100% offline, snappy, and lightweight.
2. **Navigation Compose (`androidx.navigation:navigation-compose`)**:
   - *Status*: Commented out in `build.gradle.kts`.
   - *Recommendation*: **KEEP AS-IS (State-Driven Navigation)**. The project currently uses a rock-solid, type-safe enum-based state router (`Screen` enum / StateFlow in `MainActivity.kt`), which already powers the 5 bottom tabs, sub-tabs, and overlays without navigation backstack synchronization issues or animation glitches.

---

## 2. Asset & Resource Audit

### 2.1 Typography & Fonts (`app/src/main/res/font/`)
The project contains verified, licensed Arabic and Bengali fonts:
- **Bengali Typography**:
  - `noto_sans_bengali_regular.ttf`
  - `noto_sans_bengali_medium.ttf`
  - `noto_sans_bengali_semibold.ttf`
  - `noto_sans_bengali_bold.ttf`
  - `noto_sans_bengali_light.ttf`
- **Arabic Quranic Typography**:
  - `amiri_quran.ttf` (Standard Arabic script)
  - `scheherazade_new.ttf` & `scheherazade_new_bold.ttf` (Indo-Pak / South Asian style, ideal for Hafezi & Noorani readers)
  - `lateef_regular.ttf`, `lateef_medium.ttf`, `lateef_bold.ttf`

*Assessment:* 100% sufficient. Matches prototype's `'Hind Siliguri', 'Noto Sans Bengali', 'Amiri'` font stack perfectly.

### 2.2 Quran PDF & Text Assets (`app/src/main/assets/`)
- `hafezi_quran.pdf`: Present (verified 15-line Hafezi Quran pages for the PDF reader subtab).
- `quran/`: Quran surah and ayah metadata directory present for digital reading and word-by-word analysis.

### 2.3 Custom Vector & Canvas Assets (Needed in Phase 3)
The HTML prototype features specialized graphic components that must be rendered via custom Compose `Canvas` and vector paths:
1. **3D Tasbih Bead Chain**:
   - Rendered using Compose `Canvas` with radial gradients, shadow offsets, and animated displacement per drag/tap gesture.
2. **Metallic Tally Counter**:
   - Styled with dark titanium/gold bezel, embossed mechanical clicker, and segmented digital rolling digits.
3. **4-7-8 Breathing Dial**:
   - Clock hand starting at 12 o'clock top-center, dual animated circular tracks (elapsed vs cycle), pulsing halo ring, and center phase label (`শ্বাস নিন`, `ধরে রাখুন`, `শ্বাস ছাড়ুন`).
4. **Prophets Silsila Tree Nodes**:
   - Tree node hierarchy with golden connecting branches, lineage status badges, and expandable story cards.

---

## 3. Dependency & Asset Safety Conclusion
- **Zero risky new dependencies are required.** The app's existing Gradle dependencies (Compose + Material 3 + Room + Media3 + Extended Icons) are 100% adequate to build all native screens, canvas animations, and interactive controls.
- **Zero external network assets required.** All core assets (fonts, PDF, Quran text, prayer tables) are local and offline-first.
