# Mosque Attendance & Community Management System - Implementation Roadmap

## Overview
Detailed implementation plan for Phase 2+ based on Phase 1 Audit findings. This roadmap follows the PRD requirements and respects the existing architecture.

---

## Phase 2: Foundation & Infrastructure (Weeks 1-3)

### 2.1 Clean Architecture Refactor
**Goal:** Separate Domain, Data, and Presentation layers

#### 2.1.1 Domain Layer (New Package: `domain/`)
```
domain/
├── model/
│   ├── Mosque.kt
│   ├── MosqueMember.kt
│   ├── AttendanceRecord.kt
│   ├── Notice.kt
│   ├── ChatMessage.kt
│   └── DawahCampaign.kt
├── repository/
│   ├── MosqueRepository.kt (interface)
│   ├── AttendanceRepository.kt (interface)
│   ├── MemberRepository.kt (interface)
│   ├── NoticeRepository.kt (interface)
│   ├── ChatRepository.kt (interface)
│   └── DawahRepository.kt (interface)
├── usecase/
│   ├── mosque/
│   │   ├── CreateMosqueUseCase.kt
│   │   ├── JoinMosqueUseCase.kt
│   │   ├── GetMosqueUseCase.kt
│   │   └── UpdateMosqueUseCase.kt
│   ├── attendance/
│   │   ├── CheckInUseCase.kt
│   │   ├── CheckOutUseCase.kt
│   │   ├── GetAttendanceHistoryUseCase.kt
│   │   └── SyncAttendanceUseCase.kt
│   ├── member/
│   │   ├── AddMemberUseCase.kt
│   │   ├── UpdateMemberRoleUseCase.kt
│   │   ├── RemoveMemberUseCase.kt
│   │   └── GetMembersUseCase.kt
│   ├── notice/
│   │   ├── PostNoticeUseCase.kt
│   │   ├── UpdateNoticeUseCase.kt
│   │   ├── DeleteNoticeUseCase.kt
│   │   └── GetNoticesUseCase.kt
│   └── chat/
│       ├── SendMessageUseCase.kt
│       ├── GetMessagesUseCase.kt
│       └── MarkAsReadUseCase.kt
└── util/
    ├── Result.kt (sealed class for success/error)
    └── PagingParams.kt
```

#### 2.1.2 Data Layer Refactor
```
data/
├── local/
│   ├── dao/
│   │   ├── MosqueDao.kt
│   │   ├── AttendanceDao.kt (NEW)
│   │   ├── MemberDao.kt
│   │   ├── NoticeDao.kt
│   │   ├── ChatDao.kt
│   │   └── DawahDao.kt
│   ├── entity/
│   │   ├── LocalMosqueEntity.kt
│   │   ├── LocalAttendanceEntity.kt (NEW)
│   │   ├── LocalMemberEntity.kt
│   │   ├── LocalNoticeEntity.kt
│   │   ├── LocalChatEntity.kt
│   │   └── SyncQueueEntity.kt (NEW)
│   └── LocalDataSource.kt
├── remote/
│   ├── firestore/
│   │   ├── MosqueFirestoreSource.kt
│   │   ├── AttendanceFirestoreSource.kt (NEW)
│   │   ├── MemberFirestoreSource.kt
│   │   ├── NoticeFirestoreSource.kt
│   │   ├── ChatFirestoreSource.kt
│   │   └── DawahFirestoreSource.kt (NEW)
│   ├── fcm/
│   │   └── FcmTokenManager.kt
│   └── RemoteDataSource.kt
├── repository/
│   ├── MosqueRepositoryImpl.kt
│   ├── AttendanceRepositoryImpl.kt (NEW)
│   ├── MemberRepositoryImpl.kt
│   ├── NoticeRepositoryImpl.kt
│   ├── ChatRepositoryImpl.kt
│   └── DawahRepositoryImpl.kt (NEW)
└── sync/
    ├── SyncWorker.kt (WorkManager - NEW)
    ├── ConflictResolver.kt (NEW)
    └── SyncScheduler.kt (NEW)
```

#### 2.1.3 Database Migrations (Version 23+)
```kotlin
// Migration 23: Add LocalAttendanceEntity
val MIGRATION_22_23 = object : Migration(22, 23) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS local_attendance (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                member_id TEXT NOT NULL,
                mosque_code TEXT NOT NULL,
                check_in_time INTEGER NOT NULL,
                check_out_time INTEGER,
                latitude REAL,
                longitude REAL,
                method TEXT NOT NULL, -- 'QR', 'GPS', 'MANUAL', 'NFC'
                status TEXT NOT NULL, -- 'PENDING', 'SYNCED', 'FAILED', 'CONFLICT'
                created_at INTEGER NOT NULL,
                synced_at INTEGER
            )
        """)
        database.execSQL("CREATE INDEX IF NOT EXISTS idx_attendance_member ON local_attendance(member_id)")
        database.execSQL("CREATE INDEX IF NOT EXISTS idx_attendance_mosque ON local_attendance(mosque_code)")
        database.execSQL("CREATE INDEX IF NOT EXISTS idx_attendance_status ON local_attendance(status)")
        database.execSQL("CREATE INDEX IF NOT EXISTS idx_attendance_time ON local_attendance(check_in_time)")
    }
}

// Migration 24: Add SyncQueueEntity
val MIGRATION_23_24 = object : Migration(23, 24) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS sync_queue (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                entity_type TEXT NOT NULL, -- 'ATTENDANCE', 'MEMBER', 'NOTICE', 'CHAT', 'DAWAH'
                entity_id TEXT NOT NULL,
                operation TEXT NOT NULL, -- 'INSERT', 'UPDATE', 'DELETE'
                payload TEXT NOT NULL, -- JSON
                priority INTEGER DEFAULT 0, -- 0=normal, 1=high, 2=critical
                retry_count INTEGER DEFAULT 0,
                max_retries INTEGER DEFAULT 3,
                status TEXT NOT NULL, -- 'PENDING', 'IN_PROGRESS', 'COMPLETED', 'FAILED'
                created_at INTEGER NOT NULL,
                next_retry_at INTEGER,
                completed_at INTEGER
            )
        """)
        database.execSQL("CREATE INDEX IF NOT EXISTS idx_sync_status ON sync_queue(status)")
        database.execSQL("CREATE INDEX IF NOT EXISTS idx_sync_priority ON sync_queue(priority DESC, created_at)")
    }
}

// Migration 25: Add MosqueSettingsEntity
val MIGRATION_24_25 = object : Migration(24, 25) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS mosque_settings (
                mosque_code TEXT PRIMARY KEY,
                gps_boundary_center_lat REAL,
                gps_boundary_center_lng REAL,
                gps_boundary_radius_meters INTEGER DEFAULT 100,
                require_gps_validation INTEGER DEFAULT 1, -- boolean
                allow_offline_checkin INTEGER DEFAULT 1,
                auto_approve_offline_members INTEGER DEFAULT 0,
                notification_settings TEXT, -- JSON
                updated_at INTEGER NOT NULL
            )
        """)
    }
}
```

---

### 2.2 WorkManager Background Sync Infrastructure

#### 2.2.1 SyncWorker.kt
```kotlin
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val attendanceRepository: AttendanceRepository,
    private val memberRepository: MemberRepository,
    private val noticeRepository: NoticeRepository,
    private val chatRepository: ChatRepository,
    private val dawahRepository: DawahRepository,
    private val conflictResolver: ConflictResolver,
    private val networkMonitor: NetworkConnectivityObserver
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        // Check network
        if (!networkMonitor.isOnline.value) {
            return Result.retry()
        }

        // Process sync queue by priority
        val synced = syncQueueProcessor.processPending()
        
        // Push local changes to cloud
        pushLocalChanges()
        
        // Pull cloud changes (incremental)
        pullCloudChanges()
        
        // Resolve conflicts
        conflictResolver.resolveAll()
        
        Result.success()
    } catch (e: Exception) {
        Result.retry()
    }

    private suspend fun pushLocalChanges() { ... }
    private suspend fun pullCloudChanges() { ... }
}

object SyncScheduler {
    const val SYNC_INTERVAL_MINUTES = 15L
    const val INITIAL_DELAY_MINUTES = 1L
    
    fun schedulePeriodicSync(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()
        
        val request = PeriodicWorkRequestBuilder<SyncWorker>(
            SYNC_INTERVAL_MINUTES, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .setInitialDelay(INITIAL_DELAY_MINUTES, TimeUnit.MINUTES)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "mosque_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
    
    fun triggerImmediateSync(context: Context) {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }
}
```

#### 2.2.2 Conflict Resolution Strategy
```kotlin
sealed class ConflictResolution {
    data class LocalWins(val localData: Any) : ConflictResolution()
    data class RemoteWins(val remoteData: Any) : ConflictResolution()
    data class Merge(val mergedData: Any) : ConflictResolution()
    data class Manual(val localData: Any, val remoteData: Any) : ConflictResolution()
}

class ConflictResolver @Inject constructor(
    private val dao: SyncQueueDao
) {
    // Strategy: Last-Write-Wins with timestamp, but manual for critical data
    suspend fun resolveAttendanceConflict(
        local: LocalAttendanceEntity,
        remote: CloudAttendanceRecord
    ): ConflictResolution {
        // For attendance: merge check-in/out times, prefer local GPS
        return if (local.checkOutTime == 0L && remote.checkOutTime > 0L) {
            ConflictResolution.RemoteWins(remote)
        } else if (local.latitude != 0.0 && remote.latitude == 0.0) {
            ConflictResolution.LocalWins(local) // Local has GPS, remote doesn't
        } else {
            ConflictResolution.Merge(mergeAttendance(local, remote))
        }
    }
    
    suspend fun resolveMemberConflict(
        local: LocalMemberEntity,
        remote: CloudMosqueMember
    ): ConflictResolution {
        // Members: Manual resolution for role changes, auto-merge for profile
        return if (local.role != remote.role) {
            ConflictResolution.Manual(local, remote)
        } else {
            ConflictResolution.Merge(mergeMember(local, remote))
        }
    }
}
```

---

### 2.3 Firestore Security Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Helper functions
    function isSignedIn() {
      return request.auth != null;
    }
    
    function isMember(mosqueCode) {
      return isSignedIn() && 
        exists(/databases/$(database)/documents/mosques/$(mosqueCode)/members/$(request.auth.uid));
    }
    
    function getMemberRole(mosqueCode) {
      return get(/databases/$(database)/documents/mosques/$(mosqueCode)/members/$(request.auth.uid)).data.role;
    }
    
    function isManager(mosqueCode) {
      return isMember(mosqueCode) && 
        (getMemberRole(mosqueCode) == 'IMAM' || getMemberRole(mosqueCode) == 'DEPUTY');
    }
    
    function isImam(mosqueCode) {
      return isMember(mosqueCode) && getMemberRole(mosqueCode) == 'IMAM';
    }
    
    // Mosques collection
    match /mosques/{mosqueCode} {
      allow read: if isSignedIn();
      allow create: if isSignedIn() && request.resource.data.imamId == request.auth.uid;
      allow update: if isManager(mosqueCode);
      allow delete: if isImam(mosqueCode);
      
      // Members subcollection
      match /members/{memberId} {
        allow read: if isMember(mosqueCode);
        allow create: if isManager(mosqueCode) || 
          (request.auth.uid == memberId && request.resource.data.isOfflineManaged == false);
        allow update: if isManager(mosqueCode) || request.auth.uid == memberId;
        allow delete: if isImam(mosqueCode);
      }
      
      // Notices subcollection
      match /notices/{noticeId} {
        allow read: if isMember(mosqueCode);
        allow create: if isManager(mosqueCode);
        allow update: if isManager(mosqueCode) && request.auth.uid == resource.data.authorId;
        allow delete: if isManager(mosqueCode);
      }
      
      // Chat messages subcollection
      match /chatMessages/{messageId} {
        allow read: if isMember(mosqueCode);
        allow create: if isMember(mosqueCode) && request.auth.uid == request.resource.data.senderId;
        allow update: if false; // Messages immutable
        allow delete: if isManager(mosqueCode) || request.auth.uid == resource.data.senderId;
      }
      
      // Dawah logs subcollection
      match /dawahLogs/{logId} {
        allow read: if isMember(mosqueCode);
        allow create: if isMember(mosqueCode) && request.auth.uid == request.resource.data.memberId;
        allow update: if false;
        allow delete: if isManager(mosqueCode);
      }
    }
  }
}
```

---

## Phase 3: Core Features Implementation (Weeks 4-7)

### 3.1 Attendance Check-In with GPS Validation

#### 3.1.1 Domain Model
```kotlin
// domain/model/AttendanceRecord.kt
data class AttendanceRecord(
    val id: String?,
    val memberId: String,
    val mosqueCode: String,
    val checkInTime: Long,
    val checkOutTime: Long?,
    val latitude: Double?,
    val longitude: Double?,
    val method: CheckInMethod,
    val status: SyncStatus,
    val isWithinBoundary: Boolean,
    val boundaryDistanceMeters: Double?
)

enum class CheckInMethod { QR, GPS, MANUAL, NFC }
enum class SyncStatus { PENDING, SYNCED, FAILED, CONFLICT }
```

#### 3.1.2 GPS Boundary Validation
```kotlin
// domain/usecase/attendance/CheckInUseCase.kt
class CheckInUseCase @Inject constructor(
    private val mosqueRepository: MosqueRepository,
    private val attendanceRepository: AttendanceRepository,
    private val locationProvider: LocationProvider,
    private val networkMonitor: NetworkConnectivityObserver
) {
    operator fun invoke(
        memberId: String,
        mosqueCode: String,
        method: CheckInMethod
    ): Flow<Result<AttendanceRecord>> = flow {
        // 1. Get mosque settings (GPS boundary)
        val mosqueResult = mosqueRepository.getMosque(mosqueCode)
        if (mosqueResult.isFailure) { emit(Result.failure(mosqueResult.exception)); return@flow }
        val mosque = mosqueResult.getOrThrow()
        
        // 2. Get current location
        val location = locationProvider.getLastKnownLocation()
        
        // 3. Validate GPS boundary if required
        var isWithinBoundary = true
        var boundaryDistance: Double? = null
        
        if (mosque.settings.requireGpsValidation && location != null) {
            boundaryDistance = calculateDistance(
                location.latitude, location.longitude,
                mosque.settings.gpsBoundaryCenterLat, mosque.settings.gpsBoundaryCenterLng
            )
            isWithinBoundary = boundaryDistance <= mosque.settings.gpsBoundaryRadiusMeters
            
            if (!isWithinBoundary && !mosque.settings.allowOfflineCheckin) {
                emit(Result.failure(AttendanceException.OUTSIDE_BOUNDARY))
                return@flow
            }
        }
        
        // 4. Create attendance record
        val record = AttendanceRecord(
            id = null, // Will be assigned by DB
            memberId = memberId,
            mosqueCode = mosqueCode,
            checkInTime = System.currentTimeMillis(),
            checkOutTime = null,
            latitude = location?.latitude,
            longitude = location?.longitude,
            method = method,
            status = if (networkMonitor.isOnline.value) SyncStatus.PENDING else SyncStatus.PENDING,
            isWithinBoundary = isWithinBoundary,
            boundaryDistanceMeters = boundaryDistance
        )
        
        // 5. Save locally (always works offline)
        val saveResult = attendanceRepository.saveLocalAttendance(record)
        if (saveResult.isFailure) { emit(Result.failure(saveResult.exception)); return@flow }
        
        val savedRecord = saveResult.getOrThrow()
        
        // 6. If online, try immediate sync
        if (networkMonitor.isOnline.value) {
            val syncResult = attendanceRepository.syncAttendance(savedRecord.id!!)
            if (syncResult.isSuccess) {
                emit(Result.success(syncResult.getOrThrow()))
            } else {
                // Queue for background sync
                attendanceRepository.queueForSync(savedRecord.id!!)
                emit(Result.success(savedRecord.copy(status = SyncStatus.PENDING)))
            }
        } else {
            // Offline - queue for later
            attendanceRepository.queueForSync(savedRecord.id!!)
            emit(Result.success(savedRecord))
        }
    }
}
```

#### 3.1.3 Offline Queue & Retry Logic
```kotlin
// data/local/dao/AttendanceDao.kt
@Dao
interface AttendanceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attendance: LocalAttendanceEntity): Long
    
    @Query("SELECT * FROM local_attendance WHERE member_id = :memberId ORDER BY check_in_time DESC LIMIT :limit OFFSET :offset")
    fun getAttendanceHistory(memberId: String, limit: Int, offset: Int): Flow<PagingSource.LoadResult<Int, LocalAttendanceEntity>>
    
    @Query("SELECT * FROM local_attendance WHERE status = 'PENDING' OR status = 'FAILED' ORDER BY created_at ASC")
    fun getPendingSync(): Flow<List<LocalAttendanceEntity>>
    
    @Query("UPDATE local_attendance SET status = :status, synced_at = :syncedAt WHERE id = :id")
    suspend fun updateSyncStatus(id: Long, status: String, syncedAt: Long?)
    
    @Transaction
    suspend fun upsertAttendance(attendance: LocalAttendanceEntity) { ... }
}
```

---

### 3.2 Enhanced Member Management

#### 3.2.1 Member Status & Lifecycle
```kotlin
// domain/model/MosqueMember.kt
enum class MemberStatus { ACTIVE, INACTIVE, VISITOR, SUSPENDED, PENDING_APPROVAL }

data class MosqueMember(
    val memberId: String,
    val mosqueCode: String,
    val name: String,
    val role: MemberRole,
    val phone: String?,
    val email: String?,
    val emergencyContact: EmergencyContact?,
    val status: MemberStatus,
    val isOfflineManaged: Boolean,
    val joinedAt: Long,
    val lastCheckIn: Long?,
    val totalCheckIns: Int,
    val avatarUrl: String?
)

data class EmergencyContact(
    val name: String,
    val phone: String,
    val relationship: String
)
```

#### 3.2.2 Bulk Import/Export
```kotlin
// domain/usecase/member/BulkImportMembersUseCase.kt
class BulkImportMembersUseCase @Inject constructor(
    private val memberRepository: MemberRepository,
    private val csvParser: CsvParser
) {
    operator fun invoke(
        mosqueCode: String,
        csvInputStream: InputStream
    ): Flow<Result<BulkImportResult>> = flow {
        val parseResult = csvParser.parseMembers(csvInputStream)
        if (parseResult.isFailure) { emit(Result.failure(parseResult.exception)); return@flow }
        
        val members = parseResult.getOrThrow()
        var success = 0
        var failed = 0
        val errors = mutableListOf<BulkImportError>()
        
        for ((index, member) in members.withIndex()) {
            val result = memberRepository.addMember(mosqueCode, member.copy(
                memberId = generateMemberId(), // DL-XXXXXX
                status = MemberStatus.PENDING_APPROVAL
            ))
            
            if (result.isSuccess) success++ else {
                failed++
                errors.add(BulkImportError(index, member.name, result.exception.message))
            }
        }
        
        emit(Result.success(BulkImportResult(success, failed, errors)))
    }
}
```

---

### 3.3 Enhanced QR System

#### 3.3.1 QR Code Types
```kotlin
// domain/model/QrCode.kt
sealed class QrCodeType {
    data class MosqueJoin(val mosqueCode: String) : QrCodeType()
    data class MemberPass(val memberId: String, val mosqueCode: String) : QrCodeType()
    data class EventCheckIn(val eventId: String, val mosqueCode: String) : QrCodeType()
    data class AttendanceSession(val sessionId: String, val mosqueCode: String) : QrCodeType()
}

// Format: DEENLIPI:MOSQUE:JOIN:<CODE>
// Format: DEENLIPI:MOSQUE:PASS:<MEMBER_ID>:<CODE>
// Format: DEENLIPI:MOSQUE:EVENT:<EVENT_ID>:<CODE>
// Format: DEENLIPI:MOSQUE:SESSION:<SESSION_ID>:<CODE>
```

#### 3.3.2 Offline QR Validation
```kotlin
// domain/usecase/qr/ValidateQrCodeUseCase.kt
class ValidateQrCodeUseCase @Inject constructor(
    private val qrDecoder: QrCodeDecoder,
    private val localMemberDao: MemberDao,
    private val localMosqueDao: MosqueDao
) {
    operator fun invoke(qrBitmap: Bitmap): Result<QrValidationResult> {
        val decodeResult = qrDecoder.decode(qrBitmap)
        if (decodeResult.isFailure) return Result.failure(decodeResult.exception)
        
        val qrType = parseQrType(decodeResult.getOrThrow())
        
        return when (qrType) {
            is QrCodeType.MemberPass -> {
                // Validate against local DB (works offline)
                val member = localMemberDao.getMemberById(qrType.memberId)
                if (member != null && member.mosqueCode == qrType.mosqueCode) {
                    Result.success(QrValidationResult.Valid(member))
                } else {
                    Result.success(QrValidationResult.Invalid("Member not found locally"))
                }
            }
            is QrCodeType.MosqueJoin -> {
                val mosque = localMosqueDao.getMosqueByCode(qrType.mosqueCode)
                Result.success(if (mosque != null) QrValidationResult.Valid(mosque) 
                    else QrValidationResult.RequiresOnline("Mosque not cached locally"))
            }
            // ... other types
        }
    }
}
```

---

## Phase 4: Communication & Notifications (Weeks 8-10)

### 4.1 Enhanced Announcement System

#### 4.1.1 Notice Categories & Scheduling
```kotlin
// domain/model/Notice.kt
enum class NoticeCategory { 
    GENERAL, URGENT, EVENT, PRAYER_TIME, MAINTENANCE, DONATION, EDUCATION 
}

enum class NoticePriority { LOW, NORMAL, HIGH, CRITICAL }

data class Notice(
    val noticeId: String?,
    val mosqueCode: String,
    val title: String,
    val content: String,
    val category: NoticeCategory,
    val priority: NoticePriority,
    val isPinned: Boolean,
    val authorId: String,
    val authorName: String,
    val authorRole: MemberRole,
    val createdAt: Long,
    val expiresAt: Long?,
    val scheduledAt: Long?, // For scheduled notices
    val targetRoles: Set<MemberRole>, // Empty = all
    val attachments: List<Attachment>
)

data class Attachment(
    val type: AttachmentType,
    val url: String,
    val name: String,
    val size: Long
)

enum class AttachmentType { IMAGE, PDF, AUDIO, VIDEO, DOCUMENT }
```

#### 4.1.2 Scheduled Notices with WorkManager
```kotlin
// data/sync/NoticeSchedulerWorker.kt
@HiltWorker
class NoticeSchedulerWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val noticeRepository: NoticeRepository,
    private val fcmManager: FcmTokenManager
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        val now = System.currentTimeMillis()
        val dueNotices = noticeRepository.getScheduledNoticesDue(now)
        
        for (notice in dueNotices) {
            // Send FCM to mosque topic
            val topic = "mosque_${notice.mosqueCode.lowercase()}"
            fcmManager.sendToTopic(topic, notice.toFcmMessage())
            
            // Mark as sent
            noticeRepository.markNoticeSent(notice.noticeId!!)
        }
        
        Result.success()
    }
}
```

---

### 4.2 Chat Enhancements

#### 4.2.1 Message Types & Features
```kotlin
// domain/model/ChatMessage.kt
enum class MessageType { 
    TEXT, IMAGE, AUDIO, LOCATION, CONTACT, NOTICE_REFERENCE, POLL 
}

data class ChatMessage(
    val messageId: String?,
    val mosqueCode: String,
    val senderId: String,
    val senderName: String,
    val senderRole: MemberRole,
    val type: MessageType,
    val content: String, // Text or JSON for structured types
    val timestamp: Long,
    val replyToMessageId: String?,
    val reactions: Map<String, Set<String>>, // emoji -> set of memberIds
    val isEdited: Boolean,
    val editedAt: Long?,
    val isDeleted: Boolean
)

// Poll message content JSON:
// {
//   "question": "Best time for Jummah?",
//   "options": ["12:30", "1:00", "1:30"],
//   "votes": {"12:30": ["DL-123456", "DL-789012"], "1:00": ["DL-345678"]},
//   "allowsMultiple": false,
//   "endsAt": 1234567890000
// }
```

#### 4.2.2 Pagination & Performance
```kotlin
// domain/repository/ChatRepository.kt
interface ChatRepository {
    // Paginated messages (latest first)
    fun getMessagesPaged(
        mosqueCode: String,
        pagingParams: PagingParams
    ): PagingSource<Int, ChatMessage>
    
    // Real-time updates for active chat
    fun observeMessages(mosqueCode: String, sinceTimestamp: Long): Flow<List<ChatMessage>>
    
    // Search messages
    fun searchMessages(mosqueCode: String, query: String): Flow<List<ChatMessage>>
}
```

---

### 4.3 Multi-Channel Notifications

#### 4.3.1 Notification Preferences
```kotlin
// domain/model/NotificationPreferences.kt
data class NotificationPreferences(
    val memberId: String,
    val mosqueCode: String,
    val pushEnabled: Boolean = true,
    val urgentPushEnabled: Boolean = true,
    val chatPushEnabled: Boolean = true,
    val emailEnabled: Boolean = false,
    val emailAddress: String? = null,
    val smsEnabled: Boolean = false,
    val smsNumber: String? = null,
    val quietHoursStart: String? = "22:00", // 24h format
    val quietHoursEnd: String? = "06:00",
    val categories: Map<NoticeCategory, Boolean> = mapOf(
        NoticeCategory.URGENT to true,
        NoticeCategory.EVENT to true,
        NoticeCategory.GENERAL to true,
        NoticeCategory.PRAYER_TIME to false,
        NoticeCategory.DONATION to false
    )
)
```

#### 4.3.2 SMS/Email Fallback (Cloud Function)
```javascript
// functions/index.js - Firebase Cloud Function
exports.sendCriticalNotification = functions.firestore
  .document('mosques/{mosqueCode}/notices/{noticeId}')
  .onCreate(async (snap, context) => {
    const notice = snap.data();
    if (notice.priority !== 'CRITICAL') return;
    
    const members = await admin.firestore()
      .collection('mosques').doc(context.params.mosqueCode)
      .collection('members')
      .where('notificationPreferences.smsEnabled', '==', true)
      .get();
    
    for (const member of members.docs) {
      const prefs = member.data().notificationPreferences;
      if (prefs.smsNumber) {
        await sendSms(prefs.smsNumber, `[URGENT] ${notice.title}: ${notice.content}`);
      }
      if (prefs.emailEnabled && prefs.emailAddress) {
        await sendEmail(prefs.emailAddress, `[URGENT] ${notice.title}`, notice.content);
      }
    }
  });
```

---

## Phase 5: Analytics & Reporting (Weeks 11-13)

### 5.1 Imam/Representative Dashboard

#### 5.1.1 Dashboard Metrics
```kotlin
// domain/model/DashboardMetrics.kt
data class MosqueDashboardMetrics(
    val mosqueCode: String,
    val date: LocalDate,
    val totalMembers: Int,
    val activeMembers: Int, // checked in last 7 days
    val todayCheckIns: Int,
    val todayCheckOuts: Int,
    val currentlyPresent: Int,
    val averageDailyAttendance: Double,
    val weeklyTrend: TrendDirection,
    val monthlyTrend: TrendDirection,
    val topAttendees: List<MemberAttendanceSummary>,
    val lateArrivals: Int,
    val earlyDepartures: Int,
    val dawahCampaignsActive: Int,
    val rijalulFajrStreakAverage: Double
)

data class MemberAttendanceSummary(
    val memberId: String,
    val name: String,
    val role: MemberRole,
    val totalCheckIns: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val lastCheckIn: Long?,
    val consistencyPercentage: Double
)

enum class TrendDirection { UP, DOWN, STABLE }
```

#### 5.1.2 Report Generation
```kotlin
// domain/usecase/report/GenerateAttendanceReportUseCase.kt
class GenerateAttendanceReportUseCase @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val memberRepository: MemberRepository,
    private val pdfGenerator: PdfReportGenerator
) {
    operator fun invoke(
        mosqueCode: String,
        startDate: LocalDate,
        endDate: LocalDate,
        format: ReportFormat
    ): Flow<Result<ReportResult>> = flow {
        val records = attendanceRepository.getAttendanceInRange(mosqueCode, startDate, endDate)
        val members = memberRepository.getAllMembers(mosqueCode)
        
        val report = AttendanceReport(
            mosqueCode = mosqueCode,
            period = startDate..endDate,
            generatedAt = System.currentTimeMillis(),
            summary = calculateSummary(records, members),
            dailyBreakdown = calculateDailyBreakdown(records),
            memberDetails = calculateMemberDetails(records, members),
            charts = generateCharts(records)
        )
        
        val file = when (format) {
            ReportFormat.PDF -> pdfGenerator.generate(report)
            ReportFormat.CSV -> csvGenerator.generate(report)
            ReportFormat.EXCEL -> excelGenerator.generate(report)
        }
        
        emit(Result.success(ReportResult(file, report)))
    }
}
```

---

### 5.2 Attendance Trends & Heatmaps

#### 5.2.1 Heatmap Data
```kotlin
// domain/model/AttendanceHeatmap.kt
data class AttendanceHeatmap(
    val mosqueCode: String,
    val weekOfYear: Int,
    val year: Int,
    val hourlyData: Map<Int, Map<DayOfWeek, Int>>, // hour -> day -> count
    val dailyTotals: Map<DayOfWeek, Int>,
    val peakHour: Int,
    val peakDay: DayOfWeek
)

// Used for: "When is the mosque busiest?" visualization
```

---

## Phase 6: Polish, Testing & Release (Weeks 14-16)

### 6.1 Testing Strategy

#### 6.1.1 Unit Tests (Target: 80% coverage)
```kotlin
// test/domain/usecase/attendance/CheckInUseCaseTest.kt
class CheckInUseCaseTest {
    @Test
    fun `checkIn within boundary succeeds`() = runTest {
        // Given
        val mosque = createMosque(requireGpsValidation = true, radius = 100)
        val location = Location(23.7806, 90.4183) // Within 50m
        
        // When
        val result = useCase(memberId, mosqueCode, CheckInMethod.GPS).first()
        
        // Then
        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().isWithinBoundary)
    }
    
    @Test
    fun `checkIn outside boundary fails when offline not allowed`() = runTest {
        // Given
        val mosque = createMosque(requireGpsValidation = true, radius = 100, allowOffline = false)
        val location = Location(23.7000, 90.3000) // 10km away
        
        // When
        val result = useCase(memberId, mosqueCode, CheckInMethod.GPS).first()
        
        // Then
        assertTrue(result.isFailure)
        assertEquals(AttendanceException.OUTSIDE_BOUNDARY, result.exception)
    }
}
```

#### 6.1.2 Integration Tests
```kotlin
// androidTest/data/repository/AttendanceRepositoryImplTest.kt
@HiltAndroidTest
class AttendanceRepositoryImplTest {
    @Test
    fun `save local then sync when online`() = runTest {
        // Given offline
        networkMonitor.setOnline(false)
        
        // When check in offline
        val record = attendanceRepo.checkIn(memberId, mosqueCode, CheckInMethod.MANUAL).first().getOrThrow()
        assertEquals(SyncStatus.PENDING, record.status)
        
        // Go online
        networkMonitor.setOnline(true)
        SyncScheduler.triggerImmediateSync(context)
        
        // Then synced
        val synced = attendanceRepo.getLocalRecord(record.id!!).first()
        assertEquals(SyncStatus.SYNCED, synced.status)
    }
}
```

#### 6.1.3 UI Tests
```kotlin
// androidTest/ui/MosqueCommunityScreenTest.kt
@HiltAndroidTest
class MosqueCommunityScreenTest {
    @Test
    fun `attendance tab shows check in button`() {
        composeTestRule.setContent {
            MosqueCommunityScreen(viewModel = testViewModel)
        }
        
        composeTestRule
            .onNodeWithText("Check In")
            .assertExists()
            .assertIsEnabled()
    }
}
```

---

### 6.2 Performance Optimization

#### 6.2.1 Paging Implementation
```kotlin
// presentation/paging/AttendancePagingSource.kt
class AttendancePagingSource @Inject constructor(
    private val attendanceDao: AttendanceDao,
    private val memberId: String
) : PagingSource<Int, LocalAttendanceEntity>() {
    
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, LocalAttendanceEntity> {
        val page = params.key ?: 1
        val limit = params.loadSize
        val offset = (page - 1) * limit
        
        return try {
            val items = attendanceDao.getAttendanceHistoryPage(memberId, limit, offset)
            LoadResult.Page(
                data = items,
                prevKey = if (page > 1) page - 1 else null,
                nextKey = if (items.size == limit) page + 1 else null
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
```

#### 6.2.2 Image Caching (QR Codes, Avatars)
```kotlin
// presentation/ui/components/CachedImage.kt
@Composable
fun CachedImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    placeholder: @Composable (() -> Unit) = { Box(Modifier.fillMaxSize()) }
) {
    val painter = rememberAsyncImagePainter(
        model = url,
        placeholder = placeholder,
        error = { /* fallback */ },
        contentScale = ContentScale.Crop
    )
    Image(painter, contentDescription, modifier)
}
```

---

### 6.3 Accessibility Audit

#### 6.3.1 TalkBack Support
```kotlin
// presentation/ui/components/AccessibleButton.kt
@Composable
fun AccessibleButton(
    text: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .semantics {
                this.contentDescription = contentDescription
                if (!enabled) this.isEnabled = false
            }
            .fillMaxWidth(),
        enabled = enabled
    ) {
        Text(text)
    }
}
```

---

### 6.4 Release Checklist

| Item | Status | Owner |
|------|--------|-------|
| All unit tests passing | ☐ | Dev |
| Integration tests passing | ☐ | Dev |
| UI tests passing | ☐ | Dev |
| Performance benchmarks met | ☐ | Dev |
| Accessibility audit passed | ☐ | QA |
| Security review (Firestore rules) | ☐ | Security |
| Play Store listing updated | ☐ | PM |
| Release notes prepared | ☐ | PM |
| Rollback plan documented | ☐ | Dev |
| Crashlytics/Firebase monitoring verified | ☐ | Dev |

---

## Resource Estimation

### Team Composition
| Role | Phase 2 | Phase 3 | Phase 4 | Phase 5 | Phase 6 |
|------|---------|---------|---------|---------|---------|
| Android Lead | 1 | 1 | 1 | 0.5 | 0.5 |
| Android Dev | 1 | 2 | 2 | 1 | 1 |
| Backend (Firebase) | 0.5 | 0.5 | 1 | 0.5 | 0 |
| QA | 0 | 0.5 | 1 | 1 | 2 |
| Designer | 0 | 0.5 | 0.5 | 0.5 | 0.5 |
| PM | 0.5 | 0.5 | 0.5 | 0.5 | 1 |

### Timeline Summary
```
Phase 1: Audit & Documentation     ✓ COMPLETE (Week 0)
Phase 2: Foundation & Infra        ████████ Weeks 1-3
Phase 3: Core Features             ████████████████ Weeks 4-7
Phase 4: Communication             ████████████ Weeks 8-10
Phase 5: Analytics & Reports       ██████████ Weeks 11-13
Phase 6: Polish & Release          ████████ Weeks 14-16
────────────────────────────────────────────────────
TOTAL: ~16 weeks (4 months)
```

---

## Risk Mitigation

| Risk | Probability | Impact | Mitigation |
|------|-------------|--------|------------|
| Firebase quota limits | Medium | High | Implement caching, batch writes, monitor usage |
| Offline sync conflicts | High | High | Comprehensive conflict resolver, manual fallback |
| Large mosque performance | Medium | High | Pagination, indexing, query optimization |
| Migration data loss | Low | Critical | Non-destructive migrations, backup before each |
| Team bandwidth | Medium | Medium | Prioritize core features, defer nice-to-haves |
| Third-party API changes | Low | Medium | Abstract Firebase behind repository interfaces |

---

## Success Metrics (KPIs)

| Metric | Target | Measurement |
|--------|--------|-------------|
| Offline check-in success rate | > 99% | Analytics event |
| Background sync success rate | > 95% | WorkManager stats |
| App launch time | < 2s | Firebase Performance |
| Check-in latency (local) | < 500ms | Local timing |
| Check-in latency (cloud) | < 2s | Network timing |
| Crash-free sessions | > 99.5% | Play Console |
| User retention (30-day) | > 60% | Play Console |
| Imam/Deputy daily active use | > 80% | Custom analytics |

---

## Approval Gates

| Gate | Criteria | Approver |
|------|----------|----------|
| Phase 2 Start | This roadmap approved | Product Owner |
| Phase 3 Start | Foundation complete, tests passing | Tech Lead |
| Phase 4 Start | Core features demoed | Product Owner |
| Phase 5 Start | Communication features stable | Tech Lead |
| Phase 6 Start | Analytics working, beta tested | Product Owner |
| Release | All checklists passed, staged rollout | PM + Tech Lead |

---

## Appendix: File Structure Summary

### New Files to Create (Phase 2-3)
```
domain/
├── model/ (8 files)
├── repository/ (6 interfaces)
├── usecase/ (~25 files)
└── util/ (2 files)

data/
├── local/
│   ├── dao/ (6 files)
│   ├── entity/ (6 files + migrations)
│   └── LocalDataSource.kt
├── remote/
│   ├── firestore/ (6 files)
│   ├── fcm/ (1 file)
│   └── RemoteDataSource.kt
├── repository/ (6 impl files)
└── sync/ (3 files)

presentation/
├── ui/
│   ├── screen/ (refactored from 1 large file)
│   ├── component/ (reusable components)
│   └── paging/ (paging sources)
├── viewmodel/ (per screen)
└── navigation/ (updated)

firestore.rules (new)
functions/ (Cloud Functions for SMS/Email)
```

### Files to Refactor
- `MosqueCommunityLiveScreen.kt` → Split into 5 tab screens + components
- `MosqueCloudRepository.kt` → Split into multiple repository implementations
- `MosqueCommunityService.kt` → Migrate to Room + Repository pattern
- `DawahRijalulFajrService.kt` → Add cloud sync capability