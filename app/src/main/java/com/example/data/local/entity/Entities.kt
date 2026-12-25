package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ChamberRole(val label: String) {
    SENIOR_ADVOCATE("Senior Advocate"),
    JUNIOR_ADVOCATE("Junior Advocate"),
    CLERK("Clerk"),
    INTERN("Intern"),
    CLIENT("Client");

    fun canDeleteRecords(): Boolean = this == SENIOR_ADVOCATE
    fun canManageSettings(): Boolean = this == SENIOR_ADVOCATE || this == JUNIOR_ADVOCATE
    fun canEditCases(): Boolean = this != CLIENT && this != INTERN
}

enum class CaseStatus(val label: String) {
    PENDING("Pending"),
    DISPOSED("Disposed"),
    ARCHIVED("Archived"),
}

enum class CourtDataSource(val label: String) {
    ECOURTS_WEBVIEW("eCourts WebView"),
    THIRD_PARTY_API("3rd-Party API"),
    MANUAL("Manual Entry"),
}

enum class ReminderOffsetType(val label: String, val defaultHour: Int) {
    TWO_DAYS_BEFORE("2 days before", 9),
    ONE_DAY_BEFORE("1 day before", 19),
    MORNING_OF("Morning of hearing", 8),
    ONE_HOUR_BEFORE("1 hour before", 9),
    CUSTOM("Custom", 9),
}

enum class NotificationChannelType(val label: String) {
    PUSH("Push Notification"),
    SMS("SMS Escalation"),
    WHATSAPP("WhatsApp Escalation"),
}

@Entity(tableName = "chambers")
data class ChamberEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "primary_court") val primaryCourt: String,
    @ColumnInfo(name = "registration_no") val registrationNo: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "users",
    indices = [Index(value = ["chamber_id"])],
)
data class UserEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "full_name") val fullName: String,
    val phone: String = "",
    val email: String = "",
    @ColumnInfo(name = "bar_enrollment_no") val barEnrollmentNo: String = "",
    @ColumnInfo(name = "primary_court") val primaryCourt: String = "",
    @ColumnInfo(name = "practice_areas") val practiceAreas: String = "",
    @ColumnInfo(name = "signature_path") val signaturePath: String? = null,
    val role: String = ChamberRole.SENIOR_ADVOCATE.name,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "clients",
    indices = [Index(value = ["chamber_id"])],
)
data class ClientEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "full_name") val fullName: String,
    val phone: String,
    @ColumnInfo(name = "whatsapp_number") val whatsappNumber: String = "",
    val email: String = "",
    val address: String = "",
    val notes: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "cases",
    indices = [
        Index(value = ["chamber_id"]),
        Index(value = ["cnr"]),
        Index(value = ["next_hearing_date"]),
        Index(value = ["client_id"]),
    ],
)
data class CaseEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "client_id") val clientId: String? = null,
    val cnr: String = "",
    @ColumnInfo(name = "case_number") val caseNumber: String = "",
    @ColumnInfo(name = "case_year") val caseYear: String = "",
    @ColumnInfo(name = "police_case_number") val policeCaseNumber: String = "",
    val state: String = "",
    val district: String = "",
    @ColumnInfo(name = "primary_mobile") val primaryMobile: String = "",
    @ColumnInfo(name = "secondary_mobile") val secondaryMobile: String = "",
    @ColumnInfo(name = "case_title") val caseTitle: String,
    @ColumnInfo(name = "case_type") val caseType: String,
    @ColumnInfo(name = "court_name") val courtName: String,
    @ColumnInfo(name = "court_number") val courtNumber: String = "",
    @ColumnInfo(name = "judge_name") val judgeName: String = "",
    @ColumnInfo(name = "filing_date") val filingDate: String = "",
    @ColumnInfo(name = "first_hearing_date") val firstHearingDate: String = "",
    @ColumnInfo(name = "next_hearing_date") val nextHearingDate: String = "",
    val status: String = CaseStatus.PENDING.name,
    val stage: String = "",
    val acts: String = "",
    val tags: String = "",
    @ColumnInfo(name = "petitioner_advocate") val petitionerAdvocate: String = "",
    @ColumnInfo(name = "respondent_advocate") val respondentAdvocate: String = "",
    @ColumnInfo(name = "data_source") val dataSource: String = CourtDataSource.MANUAL.name,
    @ColumnInfo(name = "last_synced_at") val lastSyncedAt: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "case_parties",
    indices = [Index(value = ["chamber_id"]), Index(value = ["case_id"])],
)
data class CasePartyEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "case_id") val caseId: String,
    val name: String,
    val role: String, // PETITIONER, RESPONDENT, APPELLANT, ACCUSED, COMPLAINANT
    @ColumnInfo(name = "advocate_name") val advocateName: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "hearings",
    indices = [
        Index(value = ["chamber_id"]),
        Index(value = ["case_id"]),
        Index(value = ["hearing_date"]),
    ],
)
data class HearingEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "case_id") val caseId: String? = null,
    @ColumnInfo(name = "hearing_date") val hearingDate: String, // YYYY-MM-DD
    @ColumnInfo(name = "start_time_minutes") val startTimeMinutes: Int = 630, // 10:30 AM
    @ColumnInfo(name = "duration_minutes") val durationMinutes: Int = 45,
    @ColumnInfo(name = "court_name") val courtName: String,
    @ColumnInfo(name = "court_number") val courtNumber: String = "",
    @ColumnInfo(name = "judge_name") val judgeName: String = "",
    val purpose: String = "",
    @ColumnInfo(name = "business_recorded") val businessRecorded: String = "",
    @ColumnInfo(name = "next_date_set") val nextDateSet: String = "",
    @ColumnInfo(name = "is_personal_appointment") val isPersonalAppointment: Boolean = false,
    @ColumnInfo(name = "appointment_title") val appointmentTitle: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "orders",
    indices = [Index(value = ["chamber_id"]), Index(value = ["case_id"])],
)
data class OrderEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "case_id") val caseId: String,
    @ColumnInfo(name = "hearing_id") val hearingId: String? = null,
    @ColumnInfo(name = "order_date") val orderDate: String,
    @ColumnInfo(name = "order_type") val orderType: String,
    @ColumnInfo(name = "summary_text") val summaryText: String,
    @ColumnInfo(name = "pdf_path") val pdfPath: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "documents",
    indices = [Index(value = ["chamber_id"]), Index(value = ["case_id"])],
)
data class DocumentEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "case_id") val caseId: String,
    val title: String,
    @ColumnInfo(name = "file_name") val fileName: String,
    @ColumnInfo(name = "mime_type") val mimeType: String,
    @ColumnInfo(name = "file_path") val filePath: String,
    @ColumnInfo(name = "file_size_bytes") val fileSizeBytes: Long,
    val tags: String = "",
    @ColumnInfo(name = "folder_name") val folderName: String = "General",
    @ColumnInfo(name = "current_version") val currentVersion: Int = 1,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "document_versions",
    indices = [Index(value = ["chamber_id"]), Index(value = ["document_id"])],
)
data class DocumentVersionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "document_id") val documentId: String,
    @ColumnInfo(name = "version_number") val versionNumber: Int,
    @ColumnInfo(name = "file_path") val filePath: String,
    @ColumnInfo(name = "file_size_bytes") val fileSizeBytes: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "notes",
    indices = [Index(value = ["chamber_id"]), Index(value = ["case_id"]), Index(value = ["hearing_id"])],
)
data class NoteEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "case_id") val caseId: String,
    @ColumnInfo(name = "hearing_id") val hearingId: String? = null,
    val title: String,
    val content: String,
    @ColumnInfo(name = "is_pinned") val isPinned: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "tasks",
    indices = [Index(value = ["chamber_id"]), Index(value = ["case_id"])],
)
data class TaskEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "case_id") val caseId: String? = null,
    val title: String,
    @ColumnInfo(name = "due_date") val dueDate: String,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean = false,
    @ColumnInfo(name = "assigned_to_user_id") val assignedToUserId: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "reminders",
    indices = [Index(value = ["chamber_id"]), Index(value = ["trigger_at_millis"])],
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "case_id") val caseId: String? = null,
    @ColumnInfo(name = "hearing_id") val hearingId: String? = null,
    val title: String,
    @ColumnInfo(name = "trigger_at_millis") val triggerAtMillis: Long,
    @ColumnInfo(name = "offset_type") val offsetType: String,
    val channel: String = NotificationChannelType.PUSH.name,
    @ColumnInfo(name = "is_enabled") val isEnabled: Boolean = true,
    @ColumnInfo(name = "is_fired") val isFired: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)

@Entity(
    tableName = "audit_logs",
    indices = [Index(value = ["chamber_id"])],
)
data class AuditLogEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chamber_id") val chamberId: String,
    @ColumnInfo(name = "actor_user_id") val actorUserId: String,
    @ColumnInfo(name = "actor_name") val actorName: String,
    val action: String,
    @ColumnInfo(name = "entity_type") val entityType: String,
    @ColumnInfo(name = "entity_id") val entityId: String,
    val details: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null,
)
