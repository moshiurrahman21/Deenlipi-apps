# Mosque Attendance & Community Management System - Current Architecture

## Overview
Technical architecture documentation of the existing Mosque Community features in DeenLipi, based on Phase 1 Audit.

---

## 1. High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                        DEENLIPI ANDROID APP                         │
├─────────────────────────────────────────────────────────────────────┤
│  PRESENTATION LAYER                                                 │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │ MosqueCommunityLiveScreen.kt (2964 lines)                  │   │
│  │  ├── AttendanceTab (Check-in, History, Stats)              │   │
│  │  ├── ChatTab (Messenger-style, Real-time)                  │   │
│  │  ├── PanelTab (Imam/Deputy Controls)                       │   │
│  │  ├── RankingTab (Leaderboards)                             │   │
│  │  └── QRTab (Digital Pass, Scan-to-Join)                    │   │
│  └─────────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────────┤
│  SERVICE LAYER (Mixed - Not Clean Architecture)                    │
│  ┌──────────────────┐  ┌──────────────────┐  ┌────────────────┐   │
│  │ MosqueCloudRepo  │  │ MosqueCommunity  │  │ DawahRijalul   │   │
│  │ (Firestore/FCM)  │  │ Service (Prefs)  │  │ FajrService    │   │
│  └────────┬─────────┘  └────────┬─────────┘  └───────┬────────┘   │
│           │                     │                     │           │
│           └─────────────────────┼─────────────────────┘           │
│                                 ▼                                 │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │                    DATA LAYER                                │   │
│  │  ┌─────────────────┐    ┌──────────────────────────────┐   │   │
│  │  │ Room Database   │    │ SharedPreferences            │   │   │
│  │  │ (DeenlipiDB v22)│    │ (MosqueCommunityService)     │   │   │
│  │  │ 22 Migrations   │    │ Local-first profile/notices  │   │   │
│  │  └─────────────────┘    └──────────────────────────────┘   │   │
│  └─────────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────────┤
│  INFRASTRUCTURE                                                     │
│  ┌─────────────┐ ┌──────────────┐ ┌─────────────┐ ┌────────────┐  │
│  │ FCM Service │ │ Network Obs  │ │ QR Utility  │ │ Photo Card │  │
│  └─────────────┘ └──────────────┘ └─────────────┘ └────────────┘  │
└─────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────┐
│                      FIREBASE BACKEND                               │
│  ┌─────────────┐  ┌──────────────────┐  ┌────────────────────────┐ │
│  │ Auth (Anon) │  │ Firestore DB     │  │ FCM (Topics)           │ │
│  │             │  │                  │  │ mosque_<code> topics   │ │
│  └─────────────┘  └──────────────────┘  └────────────────────────┘ │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 2. Detailed Component Analysis

### 2.1 MosqueCloudRepository.kt (1610 lines) - PRIMARY CLOUD LAYER

**Responsibilities:**
- Firebase Anonymous Authentication
- Cloud Firestore CRUD operations
- Real-time listeners via `callbackFlow`
- FCM topic subscription management
- Offline-managed member handling

**Key Data Classes:**
```kotlin
data class CloudMosque(
    val mosqueCode: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val imamId: String,
    val createdAt: Long,
    val updatedAt: Long
)

data class CloudMosqueMember(
    val memberId: String,        // DL-XXXXXX format
    val mosqueCode: String,
    val name: String,
    val role: MemberRole,        // IMAM, DEPUTY, MUSALLI
    val phone: String?,
    val isOfflineManaged: Boolean,
    val joinedAt: Long,
    val lastCheckIn: Long?,
    val totalCheckIns: Int
)

enum class MemberRole { IMAM, DEPUTY, MUSALLI }

data class CloudMosqueNotice(
    val noticeId: String,
    val mosqueCode: String,
    val title: String,
    val content: String,
    val isUrgent: Boolean,
    val authorId: String,
    val authorName: String,
    val createdAt: Long,
    val expiresAt: Long?
)

data class CloudChatMessage(
    val messageId: String,
    val mosqueCode: String,
    val senderId: String,
    val senderName: String,
    val senderRole: MemberRole,
    val content: String,
    val timestamp: Long,
    val replyToMessageId: String?
)
```

**Key Methods:**
| Method | Purpose | Sync Type |
|--------|---------|-----------|
| `createMosqueOnline()` | Create new mosque in Firestore | Online only |
| `joinMosqueByCode()` | Join existing mosque | Online only |
| `loginWithUniqueMemberId()` | Auth + fetch profile | Online first |
| `recordCheckIn()` | Attendance check-in | Online + local cache |
| `observeMosque()` | Real-time mosque data | Firestore listener |
| `observeMembers()` | Real-time member list | Firestore listener |
| `observeNotices()` | Real-time notices | Firestore listener |
| `observeChatMessages()` | Real-time chat | Firestore listener |
| `subscribeToMosqueTopic()` | FCM push notifications | FCM |
| `unsubscribeFromMosqueTopic()` | Leave mosque notifications | FCM |

**Permission Helper:**
```kotlin
fun CloudMosqueMember.isManager(): Boolean = 
    role == MemberRole.IMAM || role == MemberRole.DEPUTY
```

**Architectural Notes:**
- ❌ No WorkManager for background sync
- ❌ No explicit conflict resolution (last-write-wins)
- ❌ No retry logic with exponential backoff
- ✅ Real-time via `callbackFlow` + Firestore listeners
- ✅ Offline-managed member support (`isOfflineManaged` flag)
- ✅ Role-based access control baked into data model

---

### 2.2 MosqueCommunityService.kt - LOCAL-FIRST PERSISTENCE

**Responsibilities:**
- Local mosque community profile (SharedPreferences)
- Local notices storage
- Join code generation (6-char alphanumeric)
- Consistency calculation for attendance
- Offline fallback when Firebase unavailable

**Key Methods:**
```kotlin
// Profile Management
fun saveCommunityProfile(profile: MosqueCommunityProfile)
fun getCommunityProfile(): MosqueCommunityProfile?
fun clearCommunityProfile()

// Notices (Local)
fun saveLocalNotices(notices: List<LocalNotice>)
fun getLocalNotices(): List<LocalNotice>
fun addLocalNotice(notice: LocalNotice)

// Join Code
fun generateJoinCode(): String  // 6-char: A-Z, 0-9
fun validateJoinCode(code: String): Boolean

// Consistency
fun calculateConsistency(checkInDates: Set<Long>): Float
```

**Data Model:**
```kotlin
data class MosqueCommunityProfile(
    val mosqueCode: String,
    val mosqueName: String,
    val memberId: String,        // DL-XXXXXX
    val memberName: String,
    val role: String,            // "IMAM", "DEPUTY", "MUSALLI"
    val joinedAt: Long
)

data class LocalNotice(
    val id: String,
    val title: String,
    val content: String,
    val isUrgent: Boolean,
    val timestamp: Long
)
```

**Architectural Notes:**
- ✅ Pure local-first, no network dependency
- ✅ Used as fallback/cache for cloud data
- ❌ No automatic sync with cloud (manual only)
- ❌ Limited query capabilities (SharedPreferences)

---

### 2.3 DawahRijalulFajrService.kt - LOCAL DAWAH CRM

**Responsibilities:**
- Dawah campaign management (3 types)
- Rijalul Fajr 40-day Fajr challenge
- Youth attendance tracking
- Guardian absence messaging
- Honor certificate generation
- Leaderboard & streak analytics

**Entities (Room):**
```kotlin
@Entity(tableName = "dawah_campaigns")
data class DawahCampaignEntity(...)

@Entity(tableName = "rijalul_fajr_children")
data class RijalulFajrChildEntity(...)

@Entity(tableName = "rijalul_fajr_attendance")
data class RijalulFajrAttendanceEntity(...)

@Entity(tableName = "dawah_contacts")
data class DawahContactEntity(...)

@Entity(tableName = "dawah_daily_checklist")
data class DawahDailyChecklistEntity(...)
```

**Key Features:**
- 40-day streak tracking with auto-reset
- Daily/Weekly/Monthly leaderboards
- Guardian notification for absent children
- Certificate generation (PDF via PhotoCardService)
- Campaign types: RIJALUL_FAJR, MAHALLA_DAWAH, PERSONAL_DAWAH

**Architectural Notes:**
- ✅ Fully local Room-based
- ✅ Complex analytics (streaks, consistency, rankings)
- ❌ No cloud sync for Dawah data
- ❌ Separate from MosqueCloudRepository (data silo)

---

### 2.4 DeenlipiDatabase.kt + DeenlipiDao.kt - ROOM LAYER

**Database Version:** 22 (22 migrations)
**Migration Strategy:** Non-destructive only (`fallbackToDestructiveMigration()` NOT called)
**Schema Export:** Enabled (`exportSchema = true`)

**Key Entities (Mosque-Related):**
- `DawahCampaignEntity`
- `RijalulFajrChildEntity`
- `RijalulFajrAttendanceEntity`
- `DawahContactEntity`
- `DawahDailyChecklistEntity`

**Personal Entities (for context):**
- `PrayerRecordEntity`, `SunnahRecordEntity`
- `AfterPrayerAmalLogEntity`, `HabitEntity`
- `GoalEntity`, `TaskEntity`, `RoutineEntity`
- `QuranReadingEntity`, `TasbihSessionEntity`
- `FocusSessionEntity`, `FinancialTransactionEntity`

**DAO Capabilities:**
- Flow-based observables (`Flow<List<T>>`)
- Transaction support (`@Transaction`)
- Bulk operations (insert/update/delete lists)
- Complex queries (joins, aggregations, date ranges)
- Sample data cleanup methods

---

### 2.5 NetworkConnectivityObserver.kt

**Implementation:**
```kotlin
class NetworkConnectivityObserver @Inject constructor(
    private val context: Context
) {
    private val connectivityManager = 
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    
    val isOnline: MutableStateFlow<Boolean> = MutableStateFlow(true)
    
    // Uses NetworkCallback + Flow.distinctUntilChanged()
}
```

**Capabilities:**
- Real-time connectivity state via `StateFlow<Boolean>`
- `ConnectivityManager.NetworkCallback` (API 24+)
- DistinctUntilChanged prevents duplicate emissions
- Used by UI to show offline indicators

**Limitations:**
- No network quality detection (slow/poor)
- No automatic retry triggering
- Boolean only (online/offline)

---

### 2.6 QrCodeUtility.kt

**Implementation:** Pure Kotlin + ZXing Core (no Android dependencies)
**Format:** `DEENLIPI:MOSQUE:<6_CHAR_CODE>`
**Capabilities:**
- Generate QR bitmap (configurable size, error correction)
- Decode QR from bitmap
- No network required

---

### 2.7 DeenlipiFirebaseMessagingService.kt

**FCM Topic Format:** `mosque_<lowercase_mosque_code>`
**Handles:**
- Remote message reception
- Notification display (urgent vs regular)
- Topic subscription management
- Data payload parsing for mosque events

---

### 2.8 RijalulFajrPhotoCardService.kt (2692 lines)

**Output Formats:**
- Social cards: 1080x1350 (Instagram/Facebook)
- A4 certificates: 1654x2339 (300 DPI)
**Themes:** 7 (Emerald, Ivory, Midnight, Dawn, etc.)
**Card Types:** Daily Hero, Group Photo, Dawah Invite, 40-Day Attendance, FB Frame, Mosque Poster, 40-Day Certificate

---

## 3. Data Flow Diagrams

### 3.1 Attendance Check-In Flow (Current)

```
User taps "Check In"
       │
       ▼
MosqueCommunityLiveScreen.recordCheckIn()
       │
       ├──────────────────┬──────────────────┐
       ▼                  ▼                  ▼
Cloud:                Local:             UI:
recordCheckIn()       (none)           Optimistic update
  │                                               │
  ▼                                               ▼
Firestore          (no local attendance    Show success/
write               entity exists!)         error toast
  │
  ▼
onSuccess → refresh observeMembers()
```

**Issues:**
- No local attendance entity → can't check in offline
- No queue for failed writes
- No GPS validation

---

### 3.2 Real-Time Data Sync (Current)

```
Firestore                    App
   │                          │
   ├─ Snapshot Listener ────► │ callbackFlow.emit()
   │                          │
   ▼                          ▼
(Cloud)                 UI collects Flow
                          │
                          ▼
                     Recompose UI
```

**Issues:**
- No local persistence of cloud data (except notices in SharedPrefs)
- App restart = full re-fetch from Firestore
- No background sync when app killed

---

### 3.3 Offline Member Management

```
Imam adds "Offline Member"
       │
       ▼
addOfflineMemberByStaff(name, phone)
       │
       ▼
Firestore: CloudMosqueMember(isOfflineManaged=true)
       │
       ▼
Member gets DL-XXXXXX ID but NO Firebase Auth
       │
       ▼
Can check-in via Imam's device only
       │
       ▼
recordCheckIn(offlineMemberId) → increments totalCheckIns
```

**Design:** Clever workaround for paper-based communities

---

## 4. Security Model (Current)

### 4.1 Authentication
- **Firebase Anonymous Auth** - auto-generated UID per device
- **Custom ID**: DL-XXXXXX (generated server-side, stored in member doc)
- **Linking**: Anonymous UID ↔ DL-XXXXXX mapping in Firestore

### 4.2 Authorization (Current - App-Level Only)
```kotlin
// In MosqueCloudRepository
fun CloudMosqueMember.isManager(): Boolean = 
    role == MemberRole.IMAM || role == MemberRole.DEPUTY

// UI checks before allowing actions:
if (currentMember.isManager()) {
    showImamPanel()
}
```

### 4.3 Firestore Security Rules
**❌ NOT IMPLEMENTED** - Currently relies on app-level checks only

---

## 5. Identified Architectural Limitations

### 5.1 Critical (Blockers for Scale)

| # | Limitation | Impact | Effort to Fix |
|---|------------|--------|---------------|
| 1 | **No WorkManager background sync** | Data loss when offline; no retry | High |
| 2 | **No Firestore security rules** | Security vulnerability | Medium |
| 3 | **No local attendance entity** | Can't check in offline | Medium |
| 4 | **No conflict resolution** | Data corruption risk | High |
| 5 | **Dawah data siloed** | Can't sync Dawah to cloud | High |

### 5.2 Major (Technical Debt)

| # | Limitation | Impact | Effort to Fix |
|---|------------|--------|---------------|
| 6 | **Mixed Service/Repository pattern** | Inconsistent data access | Medium |
| 7 | **No Clean Architecture layers** | Hard to test/maintain | High |
| 8 | **SharedPreferences for notices** | Limited queries, no pagination | Low |
| 9 | **No pagination in Firestore queries** | OOM risk with large mosques | Medium |
| 10 | **Single large Screen file (2964 lines)** | Hard to maintain/test | Medium |

### 5.3 Moderate (Quality)

| # | Limitation | Impact | Effort to Fix |
|---|------------|--------|---------------|
| 11 | **No comprehensive error handling** | Poor UX on failures | Medium |
| 12 | **No unit/integration tests** | Regression risk | High |
| 13 | **No network quality detection** | Can't adapt UX | Low |
| 14 | **Hardcoded strings in some places** | Localization issues | Low |
| 15 | **PhotoCardService too large (2692 lines)** | SRP violation | Medium |

---

## 6. Dependency Graph

```
MosqueCommunityLiveScreen
    │
    ├─► MosqueCloudRepository
    │       ├─► FirebaseAuth (Anonymous)
    │       ├─► FirebaseFirestore
    │       ├─► FirebaseMessaging (FCM)
    │       └─► NetworkConnectivityObserver
    │
    ├─► MosqueCommunityService (SharedPrefs)
    │
    ├─► DawahRijalulFajrService
    │       └─► DeenlipiDatabase (Room)
    │              └─► DeenlipiDao
    │
    ├─► QrCodeUtility (ZXing)
    │
    └─► RijalulFajrPhotoCardService
            └─► Canvas/Bitmap APIs
```

---

## 7. Firebase Data Model (Firestore)

### Collections Structure
```
mosques/{mosqueCode}
    ├─ name, address, lat, lng, imamId, createdAt, updatedAt
    │
    ├─ members/{memberId}
    │     ├─ memberId, mosqueCode, name, role, phone
    │     ├─ isOfflineManaged, joinedAt, lastCheckIn, totalCheckIns
    │     └─ fcmToken (for direct messages)
    │
    ├─ notices/{noticeId}
    │     ├─ title, content, isUrgent, authorId, authorName
    │     ├─ createdAt, expiresAt, pinned
    │
    ├─ chatMessages/{messageId}
    │     ├─ senderId, senderName, senderRole, content
    │     ├─ timestamp, replyToMessageId
    │
    └─ dawahLogs/{logId} (CloudMemberDawahLog)
          ├─ memberId, campaignType, date, details
```

---

## 8. Build Configuration

### Gradle (app/build.gradle.kts)
```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")  // 4.5.0
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin") // 2.0.1
}

dependencies {
    // Firebase BOM 34.17.0
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.messaging)
    // implementation(libs.firebase.ai)          // COMMENTED OUT
    // implementation(libs.firebase.appCheck)    // COMMENTED OUT
    // implementation(libs.firebase.crashlytics) // COMMENTED OUT
    // implementation(libs.firebase.perf)        // COMMENTED OUT
    // implementation(libs.firebase.analytics)   // COMMENTED OUT
}
```

### Version Catalog (gradle/libs.versions.toml)
```toml
[versions]
firebaseBom = "34.17.0"
googleServices = "4.5.0"
# ... other versions

[libraries]
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-firestore = { group = "com.google.firebase", name = "firebase-firestore" }
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }
firebase-messaging = { group = "com.google.firebase", name = "firebase-messaging" }
# ... commented out libs
```

---

## 9. Summary for Phase 2 Planning

### What Works Well (Keep)
1. ✅ Real-time Firestore listeners via callbackFlow
2. ✅ Offline-managed member design (clever solution)
3. ✅ Role-based data model (IMAM/DEPUTY/MUSALLI)
4. ✅ QR code system (local generation + cloud codes)
5. ✅ FCM topic-per-mosque for notifications
6. ✅ Comprehensive local Dawah CRM (Rijalul Fajr)
7. ✅ Non-destructive Room migrations (22 versions)
8. ✅ Photo card generation for certificates

### What Needs Refactoring (Phase 2)
1. 🔧 Add WorkManager background sync infrastructure
2. 🔧 Create local attendance entity + offline queue
3. 🔧 Implement Firestore security rules
4. 🔧 Extract Clean Architecture layers (Domain/Data/Presentation)
5. 🔧 Unify Dawah CRM with cloud sync
6. 🔧 Add conflict resolution strategy
6. 🔧 Break up MosqueCommunityLiveScreen
7. 🔧 Add comprehensive error handling + retry logic
8. 🔧 Implement pagination for all lists

### New Entities Needed (Phase 2-3)
1. `LocalAttendanceEntity` - for offline check-ins
2. `SyncQueueEntity` - for background sync operations
3. `MosqueSettingsEntity` - mosque-level config
4. `NotificationPreferencesEntity` - per-user settings
5. Extended `CloudMosqueMember` - status, emergency contacts