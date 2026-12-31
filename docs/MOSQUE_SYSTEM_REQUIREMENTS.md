# Mosque Attendance & Community Management System - Requirements Document

## Overview
This document outlines the complete requirements for the Mosque Attendance & Community Management System as specified in the PRD, alongside the existing DeenLipi app capabilities.

---

## 1. Current System Capabilities (Pre-Audit)

### 1.1 Personal Muslim Attendance System (Already Implemented)
- **Prayer Tracking**: 5 daily prayers + Sunnah/Nafl tracking
- **Entities**: `PrayerRecordEntity`, `SunnahRecordEntity`, `AfterPrayerAmalLogEntity`
- **Features**: Streak tracking, consistency calculation, prayer time notifications
- **Storage**: Room SQLite (local-first)

### 1.2 Mosque Community Portal (Partially Implemented - Local + Cloud)
- **Local CRM**: `DawahRijalulFajrService.kt` - Complete Dawah CRM + Rijalul Fajr Youth system
  - 40-day Fajr challenge analytics
  - Streak tracking & leaderboard ranking
  - Campaign management (RIJALUL_FAJR, MAHALLA_DAWAH, PERSONAL_DAWAH)
  - Guardian absence messaging
  - Honor certificate generation
- **Cloud Repository**: `MosqueCloudRepository.kt` - Firebase integration
  - Anonymous Auth + Cloud Firestore + FCM Push Topics
  - Real-time listeners via callbackFlow
  - Offline-managed member support (`isOfflineManaged` flag)
- **Data Models** (Cloud):
  - `CloudMosque`, `CloudMosqueMember`, `CloudPrivateContact`
  - `CloudMosqueNotice`, `CloudChatMessage`, `CloudMemberDawahLog`
- **UI**: `MosqueCommunityLiveScreen.kt` (2964 lines) - 5 tabs:
  - Attendance, Chat, Panel, Ranking, QR
  - Scan-to-Login, Imam/Representative control panel
  - Messenger-style chat, Leaderboards, Digital QR Pass
  - Role-based access control (IMAM, DEPUTY, MUSALLI)

### 1.3 Authentication & Identity System
- **Format**: DL-XXXXXX (permanent unique user identity)
- **Storage**: `AppSettingsEntity` (local) + Anonymous Firebase Auth (cloud)
- **Login Methods**: `loginWithUniqueMemberId`, `joinMosqueByCode`, `createMosqueOnline`
- **Roles**: IMAM (full admin), DEPUTY (limited admin), MUSALLI (member)

### 1.4 Offline-First Architecture
- **Local**: Room SQLite (22 migrations, non-destructive) + SharedPreferences
- **Cloud**: Firebase Firestore with real-time listeners
- **Sync**: Real-time via Firestore callbackFlow (NO WorkManager background sync)
- **Conflict Resolution**: Not explicitly implemented - last-write-wins via Firestore

### 1.5 Supporting Services
- **Network Monitoring**: `NetworkConnectivityObserver.kt` - ConnectivityManager.NetworkCallback + Flow
- **QR Codes**: `QrCodeUtility.kt` - ISO-18004 generator/decoder (ZXing Core)
  - Format: `DEENLIPI:MOSQUE:<CODE>`
- **Widgets**: `DeenlipiHomeWidgetProvider.kt` - 4 themes, 5 quick-launch shortcuts
- **FCM**: `DeenlipiFirebaseMessagingService.kt` - Topic format: `mosque_<lowercase_code>`
- **Photo Cards**: `RijalulFajrPhotoCardService.kt` - 7 themes, social cards + A4 certificates

---

## 2. PRD Requirements (Target State)

### 2.1 Core Functional Requirements

#### Attendance Tracking
- [ ] Real-time check-in/check-out with GPS validation (PRD: mosque boundary)
- [ ] Offline-first attendance with background sync
- [ ] Multiple check-in methods: QR scan, GPS, Manual, NFC (future)
- [ ] Attendance history with export (CSV/PDF)
- [ ] Late arrival / early departure tracking

#### Member Management
- [ ] Member registration with role assignment (IMAM/DEPUTY/MUSALLI)
- [ ] Offline-managed members (paper-based communities)
- [ ] Member profiles with contact info, emergency contacts
- [ ] Bulk import/export capabilities
- [ ] Member status: Active, Inactive, Visitor, Suspended

#### Communication & Notifications
- [ ] Mosque announcements/notices (urgent + regular)
- [ ] Direct messaging between members (chat)
- [ ] Push notifications via FCM (topic-based per mosque)
- [ ] SMS/Email fallback for critical alerts
- [ ] Announcement scheduling & pinning

#### Reporting & Analytics
- [ ] Daily/Weekly/Monthly attendance reports
- [ ] Member engagement analytics
- [ ] Imam/Representative dashboard
- [ ] Export capabilities (PDF, CSV, Excel)
- [ ] Attendance trends & heatmaps

#### QR Code System
- [ ] Digital QR Pass for members
- [ ] Mosque join QR codes
- [ ] Event/check-in QR codes
- [ ] Offline QR validation capability

### 2.2 Technical Requirements

#### Architecture
- [ ] Clean Architecture (Domain/Data/Presentation layers)
- [ ] Repository pattern with offline-first strategy
- [ ] WorkManager for background sync (currently missing)
- [ ] Proper error handling & retry logic
- [ ] Comprehensive unit & integration tests

#### Database
- [ ] Room migrations for new entities (non-destructive)
- [ ] Indexes for query performance
- [ ] Proper foreign key relationships
- [ ] Data integrity constraints

#### Firebase/Cloud
- [ ] Firestore security rules (role-based)
- [ ] FCM topic management per mosque
- [ ] Cloud Functions for server-side logic (if needed)
- [ ] Backup/restore strategy

#### Performance
- [ ] Pagination for large lists
- [ ] Image caching for QR codes/photos
- [ ] Background sync scheduling
- [ ] Battery optimization

---

## 3. Gap Analysis (Current vs Target)

| Feature Area | Current State | Target State | Gap |
|--------------|--------------|--------------|-----|
| **Attendance Check-in** | Basic `recordCheckIn` in cloud repo | GPS validation, multiple methods, offline queue | Major |
| **Background Sync** | Real-time listeners only | WorkManager + exponential backoff | Major |
| **Member Management** | Basic CRUD + offline flag | Full lifecycle, bulk ops, status tracking | Moderate |
| **Notifications** | FCM topic + basic urgent monitor | Scheduling, pinning, SMS fallback, categories | Moderate |
| **Reporting** | Leaderboard only | Full analytics dashboard + exports | Major |
| **QR System** | Digital pass + join codes | Event QR, offline validation, NFC ready | Moderate |
| **Architecture** | Mixed (Service + Repository) | Clean Architecture layers | Moderate |
| **Testing** | None visible | Unit + Integration + UI tests | Major |
| **Security Rules** | Not implemented | Firestore rules per role | Major |
| **Error Handling** | Basic try/catch | Comprehensive + retry + user feedback | Moderate |

---

## 4. Non-Functional Requirements

### 4.1 Performance
- App launch < 2 seconds
- Attendance check-in < 500ms (local), < 2s (cloud)
- List scrolling 60fps with 1000+ items
- Background sync < 30s for 1000 records

### 4.2 Reliability
- 99.9% uptime for local features
- Graceful degradation when offline
- Data persistence across app updates
- Crash-free rate > 99.5%

### 4.3 Security
- No PII in logs
- Encrypted local storage for sensitive data
- Firebase Auth + Firestore rules
- Secure QR code validation

### 4.4 Usability
- Bengali + English localization
- Accessibility (TalkBack, large text)
- RTL support for Arabic content
- Offline-first UX indicators

---

## 5. Implementation Phases (From PRD)

### Phase 1: Audit & Documentation ✓ COMPLETE
- [x] Inspect existing source code
- [x] Identify current implementations
- [x] Document findings (this file + 2 others)

### Phase 2: Foundation (Requires Approval)
- [ ] Clean Architecture refactor
- [ ] Domain layer creation
- [ ] Repository pattern standardization
- [ ] WorkManager sync infrastructure
- [ ] Database migrations for new entities

### Phase 3: Core Features
- [ ] Attendance check-in with GPS
- [ ] Offline queue + background sync
- [ ] Member management UI
- [ ] Enhanced QR system

### Phase 4: Communication
- [ ] Announcement system
- [ ] Chat enhancements
- [ ] Push notification improvements
- [ ] SMS/Email integration

### Phase 5: Analytics & Reporting
- [ ] Dashboard for Imam/Deputy
- [ ] Report generation (PDF/CSV)
- [ ] Attendance trends

### Phase 6: Polish & Release
- [ ] Testing (unit/integration/UI)
- [ ] Performance optimization
- [ ] Accessibility audit
- [ ] Play Store release preparation

---

## 6. Approval Required

**This Phase 1 Audit is complete. Explicit user approval is required before beginning Phase 2.**

Please review the findings in:
1. `MOSQUE_SYSTEM_REQUIREMENTS.md` (this file)
2. `MOSQUE_SYSTEM_CURRENT_ARCHITECTURE.md` - Technical architecture details
3. `MOSQUE_SYSTEM_IMPLEMENTATION_ROADMAP.md` - Detailed implementation plan

**Do NOT proceed to Phase 2 without explicit approval.**