package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ─── Sprint 3.21 — Dinlipi Unified Minimalist Islamic Design System ───────────
// Light Theme Core: Background #FAF7EE, Primary Text #26382D, Accent #52765B
val MushafParchment       = Color(0xFFFAF7EE)   // Warm calm Mushaf background
val MushafTextPrimary     = Color(0xFF26382D)   // Deep forest green primary text
val MushafAccentGreen     = Color(0xFF52765B)   // Calm sage-emerald primary accent
val MushafGoldLine        = Color(0xFFB8964A)   // Subtle Islamic gold accent
val MushafCardBg          = Color(0xFFFFFDF8)   // Crisp warm white card surface
val MushafSurfaceVariant  = Color(0xFFF1EDE1)   // Gentle tinted parchment surface
val MushafBorderSoft      = Color(0xFFE2DCCB)   // Soft parchment hairline border

// Dark Theme Core: Background #131518, Primary Text #F3F0E8, Accent Soft Green
val MushafDarkBg          = Color(0xFF131518)   // Calm near-black background
val MushafDarkSurface     = Color(0xFF1B1E23)   // Elevated dark card surface
val MushafDarkCard        = Color(0xFF1E2227)   // Card container in dark mode
val MushafDarkTextPrimary = Color(0xFFF3F0E8)   // Warm off-white primary text
val MushafDarkTextMuted   = Color(0xFFA3ACA6)   // Calm muted secondary text
val MushafDarkAccent      = Color(0xFF73A37D)   // Soft sage-green accent in dark
val MushafDarkBorder      = Color(0xFF2B3138)   // Subtle hairline dark border
val MushafDarkGold        = Color(0xFFD5B773)   // Warm muted gold in dark mode

// ─── Backward-Compatible Semantic Aliases (Harmonized across all screens) ─────
val DeepEmerald           = Color(0xFF1F3529)   // Rich calm forest green (aligned with #26382D)
val PrimaryGreen          = MushafAccentGreen   // #52765B
val SoftGold              = Color(0xFFCBB06E)   // Refined understated gold
val SoftGoldDark          = Color(0xFFA68A47)
val OffWhite              = MushafParchment     // #FAF7EE
val LightGreen            = Color(0xFFEBEFE9)   // Calm sage tint container
val LightGreenBorder      = MushafBorderSoft    // #E2DCCB
val DarkText              = MushafTextPrimary   // #26382D
val MutedText             = Color(0xFF596C60)   // Accessible muted forest gray
val SupportAmber          = Color(0xFFB86B43)   // Calm terracotta warning accent
val SupportAmberLight     = Color(0xFFF8EDE6)
val CardWhite             = MushafCardBg        // #FFFDF8
val DangerRed             = Color(0xFFB54738)   // Forbidden-time / alert red
val ForbiddenBgLight      = Color(0xFFFDF0ED)
val ForbiddenBgDark       = Color(0xFF2B1A19)

// ─── Dark Theme Semantic Aliases ──────────────────────────────────────────────
val DarkSurface           = MushafDarkBg        // #131518
val DarkSurfaceVariant    = Color(0xFF23282E)
val DarkCard              = MushafDarkCard      // #1E2227
val DarkCardBorder        = MushafDarkBorder    // #2B3138
val DarkPrimaryGreen      = MushafDarkAccent    // #73A37D
val DarkSoftGold          = MushafDarkGold      // #D5B773
val DarkTextPrimary       = MushafDarkTextPrimary // #F3F0E8
val DarkTextSecondary     = MushafDarkTextMuted // #A3ACA6
val DarkLightGreen        = Color(0xFF213026)   // Calm dark sage container
val DarkLightGreenBorder  = MushafDarkBorder    // #2B3138
val DarkSupportAmber      = Color(0xFFD6885E)
val DarkSupportAmberLight = Color(0xFF2B201A)
val DarkDangerRed         = Color(0xFFDC7467)
val DarkDeepEmerald       = MushafDarkAccent    // #73A37D
