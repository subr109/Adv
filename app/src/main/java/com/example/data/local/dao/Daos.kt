package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.CasePartyEntity
import com.example.data.local.entity.ChamberEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.DocumentEntity
import com.example.data.local.entity.DocumentVersionEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.OrderEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChamberDao {
    @Query("SELECT * FROM chambers WHERE id = :chamberId AND deleted_at IS NULL LIMIT 1")
    fun observeChamber(chamberId: String): Flow<ChamberEntity?>

    @Query("SELECT * FROM chambers WHERE id = :chamberId AND deleted_at IS NULL LIMIT 1")
    suspend fun getChamber(chamberId: String): ChamberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChamber(chamber: ChamberEntity)

    @Query("SELECT * FROM users WHERE chamber_id = :chamberId AND deleted_at IS NULL ORDER BY created_at ASC LIMIT 1")
    fun observePrimaryUser(chamberId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE chamber_id = :chamberId AND deleted_at IS NULL")
    suspend fun getUsersByChamber(chamberId: String): List<UserEntity>

    @Query("SELECT * FROM users WHERE (LOWER(email) = LOWER(:identifier) OR phone = :identifier) AND deleted_at IS NULL ORDER BY updated_at DESC LIMIT 1")
    suspend fun findUserByContact(identifier: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)
}

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients WHERE chamber_id = :chamberId AND deleted_at IS NULL ORDER BY full_name ASC")
    fun observeClients(chamberId: String): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients WHERE chamber_id = :chamberId AND deleted_at IS NULL")
    suspend fun getClientsSnapshot(chamberId: String): List<ClientEntity>

    @Query("SELECT * FROM clients WHERE id = :clientId AND chamber_id = :chamberId AND deleted_at IS NULL LIMIT 1")
    fun observeClient(chamberId: String, clientId: String): Flow<ClientEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClient(client: ClientEntity)

    @Query("UPDATE clients SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE id = :clientId AND chamber_id = :chamberId")
    suspend fun softDeleteClient(chamberId: String, clientId: String, deletedAt: Long)
}

@Dao
interface CaseDao {
    @Query("SELECT * FROM cases WHERE chamber_id = :chamberId AND deleted_at IS NULL ORDER BY CASE WHEN next_hearing_date = '' THEN 1 ELSE 0 END, next_hearing_date ASC")
    fun observeCases(chamberId: String): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE chamber_id = :chamberId AND deleted_at IS NULL")
    suspend fun getCasesSnapshot(chamberId: String): List<CaseEntity>

    @Query("SELECT * FROM cases WHERE id = :caseId AND chamber_id = :chamberId AND deleted_at IS NULL LIMIT 1")
    fun observeCase(chamberId: String, caseId: String): Flow<CaseEntity?>

    @Query("SELECT * FROM cases WHERE id = :caseId AND chamber_id = :chamberId AND deleted_at IS NULL LIMIT 1")
    suspend fun getCase(chamberId: String, caseId: String): CaseEntity?

    @Query("SELECT * FROM cases WHERE cnr = :cnr AND chamber_id = :chamberId AND deleted_at IS NULL LIMIT 1")
    suspend fun findByCnr(chamberId: String, cnr: String): CaseEntity?

    @Query("SELECT * FROM cases WHERE client_id = :clientId AND chamber_id = :chamberId AND deleted_at IS NULL ORDER BY next_hearing_date ASC")
    fun observeCasesForClient(chamberId: String, clientId: String): Flow<List<CaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCase(caseEntity: CaseEntity)

    @Query("UPDATE cases SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE id = :caseId AND chamber_id = :chamberId")
    suspend fun softDeleteCase(chamberId: String, caseId: String, deletedAt: Long)

    @Query("SELECT * FROM case_parties WHERE case_id = :caseId AND chamber_id = :chamberId AND deleted_at IS NULL")
    fun observeParties(chamberId: String, caseId: String): Flow<List<CasePartyEntity>>

    @Query("SELECT * FROM case_parties WHERE chamber_id = :chamberId AND deleted_at IS NULL")
    suspend fun getPartiesSnapshot(chamberId: String): List<CasePartyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParties(parties: List<CasePartyEntity>)

    @Query("DELETE FROM case_parties WHERE case_id = :caseId AND chamber_id = :chamberId")
    suspend fun deletePartiesForCase(chamberId: String, caseId: String)

    @Query("SELECT * FROM orders WHERE case_id = :caseId AND chamber_id = :chamberId AND deleted_at IS NULL ORDER BY order_date DESC")
    fun observeOrders(chamberId: String, caseId: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE chamber_id = :chamberId AND deleted_at IS NULL")
    suspend fun getOrdersSnapshot(chamberId: String): List<OrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrders(orders: List<OrderEntity>)
}

@Dao
interface HearingDao {
    @Query("SELECT * FROM hearings WHERE chamber_id = :chamberId AND deleted_at IS NULL ORDER BY hearing_date ASC, start_time_minutes ASC")
    fun observeHearings(chamberId: String): Flow<List<HearingEntity>>

    @Query("SELECT * FROM hearings WHERE chamber_id = :chamberId AND deleted_at IS NULL")
    suspend fun getHearingsSnapshot(chamberId: String): List<HearingEntity>

    @Query("SELECT * FROM hearings WHERE case_id = :caseId AND chamber_id = :chamberId AND deleted_at IS NULL ORDER BY hearing_date DESC")
    fun observeHearingsForCase(chamberId: String, caseId: String): Flow<List<HearingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHearing(hearing: HearingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHearings(hearings: List<HearingEntity>)

    @Query("UPDATE hearings SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE id = :hearingId AND chamber_id = :chamberId")
    suspend fun softDeleteHearing(chamberId: String, hearingId: String, deletedAt: Long)
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE chamber_id = :chamberId AND deleted_at IS NULL ORDER BY updated_at DESC")
    fun observeAllDocuments(chamberId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE case_id = :caseId AND chamber_id = :chamberId AND deleted_at IS NULL ORDER BY updated_at DESC")
    fun observeDocumentsForCase(chamberId: String, caseId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE chamber_id = :chamberId AND deleted_at IS NULL")
    suspend fun getDocumentsSnapshot(chamberId: String): List<DocumentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDocument(document: DocumentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDocumentVersion(version: DocumentVersionEntity)

    @Query("UPDATE documents SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE id = :docId AND chamber_id = :chamberId")
    suspend fun softDeleteDocument(chamberId: String, docId: String, deletedAt: Long)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE chamber_id = :chamberId AND deleted_at IS NULL ORDER BY is_pinned DESC, updated_at DESC")
    fun observeAllNotes(chamberId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE case_id = :caseId AND chamber_id = :chamberId AND deleted_at IS NULL ORDER BY is_pinned DESC, updated_at DESC")
    fun observeNotesForCase(chamberId: String, caseId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE chamber_id = :chamberId AND deleted_at IS NULL")
    suspend fun getNotesSnapshot(chamberId: String): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Query("UPDATE notes SET deleted_at = :deletedAt, updated_at = :deletedAt WHERE id = :noteId AND chamber_id = :chamberId")
    suspend fun softDeleteNote(chamberId: String, noteId: String, deletedAt: Long)
}

@Dao
interface TaskAndReminderDao {
    @Query("SELECT * FROM tasks WHERE chamber_id = :chamberId AND deleted_at IS NULL ORDER BY is_completed ASC, due_date ASC")
    fun observeTasks(chamberId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE chamber_id = :chamberId AND deleted_at IS NULL")
    suspend fun getTasksSnapshot(chamberId: String): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE chamber_id = :chamberId AND due_date != '' AND due_date < :todayIso")
    suspend fun deleteExpiredTasks(chamberId: String, todayIso: String): Int

    @Query("SELECT * FROM reminders WHERE chamber_id = :chamberId AND deleted_at IS NULL ORDER BY trigger_at_millis ASC")
    fun observeReminders(chamberId: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE chamber_id = :chamberId AND deleted_at IS NULL")
    suspend fun getRemindersSnapshot(chamberId: String): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE chamber_id = :chamberId AND case_id = :caseId AND offset_type = 'TWO_DAYS_BEFORE' AND channel = 'WHATSAPP' AND is_fired = 0")
    suspend fun deleteAutoTwoDayWhatsAppRemindersForCase(chamberId: String, caseId: String)

    @Query("SELECT * FROM audit_logs WHERE chamber_id = :chamberId AND deleted_at IS NULL ORDER BY created_at DESC LIMIT 100")
    fun observeAuditLogs(chamberId: String): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)
}
