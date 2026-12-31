# DINLIPI — NATIVE DESIGN SYSTEM MAPPING
**Source Reference:** `design_reference/Dinlipi_Selected_Feature_Prototype.html` (CSS Variables)

---

## 1. Color System Mapping

| CSS Variable | HTML Prototype Value | Jetpack Compose Token | Usage in Android App |
| :--- | :--- | :--- | :--- |
| `--primary` | `#0B4F31` | `Color(0xFF0B4F31)` | Primary Brand Emerald, Key Action Buttons, Active Tabs |
| `--primary-light` | `#155E3D` | `Color(0xFF155E3D)` | Gradient end, Card header highlights |
| `--accent` | `#198754` | `Color(0xFF198754)` | Success badges, checkmark badges |
| `--gold` | `#C59B27` | `Color(0xFFC59B27)` | Islamic Spiritual Gold, Next Waqt countdown ring |
| `--gold-light` | `#F0C94D` | `Color(0xFFF0C94D)` | Star indicators, active bead glow |
| `--surface` | `#F7F9F8` | `Color(0xFFF7F9F8)` | App background in Light Mode |
| `--surface2` | `#EEF3F0` | `Color(0xFFEEF3F0)` | Subtle pill background, heatmaps level 0 |
| `--card` | `#FFFFFF` | `Color(0xFFFFFFFF)` | Card container in Light Mode |
| `--border` | `#D8E8E0` | `Color(0xFFD8E8E0)` | Clean card hairline border (1.0 dp) |
| `--text` | `#1A2E24` | `Color(0xFF1A2E24)` | High-contrast dark green body text |
| `--text2` | `#4A6358` | `Color(0xFF4A6358)` | Secondary supporting labels |
| `--text3` | `#7A9A8A` | `Color(0xFF7A9A8A)` | Muted timestamps, inactive icons |
| `--night` | `#0F1512` | `Color(0xFF0F1512)` | Deep Night Background in Dark Mode |
| `--night2` | `#182820` | `Color(0xFF182820)` | Bottom navigation & header in Dark Mode |
| `--night3` | `#1F3328` | `Color(0xFF1F3328)` | Elevated surfaces in Dark Mode |
| `--night-card` | `#1A2E24` | `Color(0xFF1A2E24)` | Card containers in Dark Mode |
| `--night-text` | `#E8F5EE` | `Color(0xFFE8F5EE)` | Primary text in Dark Mode |
| `--night-text2` | `#9AC4AE` | `Color(0xFF9AC4AE)` | Secondary text in Dark Mode |

---

## 2. Typography Hierarchy

| Style Role | Font Family | Size | Weight | Compose Typography Token |
| :--- | :--- | :--- | :--- | :--- |
| **Hero Waqt Timer** | *Hind Siliguri* | 26.sp | Bold | `headlineMedium` / custom `26.sp` |
| **Section Header** | *Hind Siliguri* | 18.sp | Bold | `titleLarge` |
| **Card Title** | *Hind Siliguri* | 15.sp | SemiBold | `titleMedium` |
| **Body Primary** | *Hind Siliguri* | 13.sp | Normal | `bodyMedium` |
| **Secondary Label** | *Hind Siliguri* | 11.sp | Medium | `labelMedium` |
| **Micro Caption** | *Hind Siliguri* | 10.sp | Normal | `labelSmall` |
| **Quran Arabic (Indo-Pak)** | *IndoPak Nastaleeq* | 24.sp–28.sp | Regular | `arabicTextStyle(INDOPAK)` |
| **Quran Arabic (Uthmani)** | *Uthmanic Hafs* | 22.sp–26.sp | Regular | `arabicTextStyle(UTHMANI)` |

---

## 3. Shapes & Corner Radii

- **Phone Shell Preview:** `40.dp` / `48.dp` (for preview mode)
- **Standard Cards:** `RoundedCornerShape(18.dp)`
- **Compact Hero Cards:** `RoundedCornerShape(16.dp)`
- **Pill Buttons / Chips:** `RoundedCornerShape(50)` (Fully rounded pill)
- **Modals / Bottom Sheets:** `RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)`
- **Tasbih Clicker / Buttons:** `RoundedCornerShape(56.dp)` / `CircleShape`

---

## 4. Reusable Native Compose Component Specifications

1. **`DinlipiPillButton`**:
   - Background: `PrimaryGreen` when active, `Surface2` when inactive.
   - Text color: `White` when active, `Text2` when inactive.
   - Padding: `horizontal = 14.dp, vertical = 7.dp`.

2. **`DinlipiCard`**:
   - Container color: `CardWhite` (Light) / `DarkCard` (Dark).
   - Border: `1.dp, BorderLight` (Light) / `1.dp, DarkCardBorder` (Dark).
   - Shape: `RoundedCornerShape(18.dp)`.

3. **`CircularBreathingDial`**:
   - Native Canvas drawing 360° sweep angle starting at -90° (12 o'clock top center).
   - Smooth sweep gradient: `PrimaryGreen` to `AccentGreen` to `SoftGold`.
   - Pulsing central halo with `animateFloatAsState`.

4. **`BeadTasbihCanvas`**:
   - 3D gradient radial bead drawing with top-to-bottom sliding transition.
   - Active bead enlarged to 66.dp with golden radial highlight.

5. **`MetallicTallyCounter`**:
   - Deep emerald body container (`220.dp × 270.dp`) with metallic gradient.
   - 5-digit LCD screen (`০০০০০`) in Courier/Monospace styled font.
   - Big metallic thumb clicker button with haptic vibration feedback.
