package com.example.data.repository

import android.content.Context
import com.example.data.local.AdvocateDatabase
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.CasePartyEntity
import com.example.data.local.entity.ChamberEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.DocumentEntity
import com.example.data.local.entity.DocumentVersionEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.NotificationChannelType
import com.example.data.local.entity.OrderEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.ReminderOffsetType
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.UserEntity
import com.example.domain.CourtCasePayload
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

class AdvocateRepository(
    private val context: Context,
    private val db: AdvocateDatabase,
) {
    fun observeChamber(chamberId: String): Flow<ChamberEntity?> = db.chamberDao().observeChamber(chamberId)
    fun observePrimaryUser(chamberId: String): Flow<UserEntity?> = db.chamberDao().observePrimaryUser(chamberId)
    fun observeCases(chamberId: String): Flow<List<CaseEntity>> = db.caseDao().observeCases(chamberId)
    fun observeCase(chamberId: String, caseId: String): Flow<CaseEntity?> = db.caseDao().observeCase(chamberId, caseId)
    fun observeParties(chamberId: String, caseId: String): Flow<List<CasePartyEntity>> = db.caseDao().observeParties(chamberId, caseId)
    fun observeOrders(chamberId: String, caseId: String): Flow<List<OrderEntity>> = db.caseDao().observeOrders(chamberId, caseId)
    fun observeHearings(chamberId: String): Flow<List<HearingEntity>> = db.hearingDao().observeHearings(chamberId)
    fun observeHearingsForCase(chamberId: String, caseId: String): Flow<List<HearingEntity>> = db.hearingDao().observeHearingsForCase(chamberId, caseId)
    fun observeClients(chamberId: String): Flow<List<ClientEntity>> = db.clientDao().observeClients(chamberId)
    fun observeCasesForClient(chamberId: String, clientId: String): Flow<List<CaseEntity>> = db.caseDao().observeCasesForClient(chamberId, clientId)
    fun observeAllDocuments(chamberId: String): Flow<List<DocumentEntity>> = db.documentDao().observeAllDocuments(chamberId)
    fun observeDocumentsForCase(chamberId: String, caseId: String): Flow<List<DocumentEntity>> = db.documentDao().observeDocumentsForCase(chamberId, caseId)
    fun observeAllNotes(chamberId: String): Flow<List<NoteEntity>> = db.noteDao().observeAllNotes(chamberId)
    fun observeNotesForCase(chamberId: String, caseId: String): Flow<List<NoteEntity>> = db.noteDao().observeNotesForCase(chamberId, caseId)
    fun observeTasks(chamberId: String): Flow<List<TaskEntity>> = db.taskAndReminderDao().observeTasks(chamberId)
    fun observeReminders(chamberId: String): Flow<List<ReminderEntity>> = db.taskAndReminderDao().observeReminders(chamberId)
    fun observeAuditLogs(chamberId: String): Flow<List<AuditLogEntity>> = db.taskAndReminderDao().observeAuditLogs(chamberId)

    suspend fun saveChamberAndUser(chamber: ChamberEntity, user: UserEntity) {
        db.chamberDao().upsertChamber(chamber)
        db.chamberDao().upsertUser(user)
        logAction(chamber.id, user.id, user.fullName, "PROFILE_SAVED", "User", user.id, "Updated chamber ${chamber.name}")
    }

    suspend fun upsertCaseWithAutoHearing(
        caseEntity: CaseEntity,
        actorId: String,
        actorName: String,
        payload: CourtCasePayload? = null,
        petitioners: List<String> = emptyList(),
        respondents: List<String> = emptyList(),
    ): String {
        val existingByCnr = if (caseEntity.cnr.isNotBlank()) {
            db.caseDao().findByCnr(caseEntity.chamberId, caseEntity.cnr)
        } else {
            null
        }
        val finalCase = if (existingByCnr != null && existingByCnr.id != caseEntity.id) {
            caseEntity.copy(id = existingByCnr.id, createdAt = existingByCnr.createdAt)
        } else {
            caseEntity
        }
        db.caseDao().upsertCase(finalCase)

        // Auto-add hearing entry when nextHearingDate is entered or fetched
        if (finalCase.nextHearingDate.isNotBlank()) {
            val existingHearings = db.hearingDao().getHearingsSnapshot(finalCase.chamberId)
            val alreadyListed = existingHearings.any {
                it.caseId == finalCase.id && it.hearingDate == finalCase.nextHearingDate
            }
            if (!alreadyListed) {
                val now = System.currentTimeMillis()
                db.hearingDao().upsertHearing(
                    HearingEntity(
                        id = "hr_${UUID.randomUUID().toString().take(8)}",
                        chamberId = finalCase.chamberId,
                        caseId = finalCase.id,
                        hearingDate = finalCase.nextHearingDate,
                        startTimeMinutes = 630,
                        durationMinutes = 45,
                        courtName = finalCase.courtName,
                        courtNumber = finalCase.courtNumber,
                        judgeName = finalCase.judgeName,
                        purpose = finalCase.stage.ifBlank { "Scheduled Hearing" },
                        createdAt = now,
                        updatedAt = now,
                    )
                )
            }
        }

        if (payload != null) {
            val now = System.currentTimeMillis()
            if (payload.parties.isNotEmpty()) {
                db.caseDao().upsertParties(
                    payload.parties.map {
                        CasePartyEntity(
                            id = "party_${UUID.randomUUID().toString().take(8)}",
                            chamberId = finalCase.chamberId,
                            caseId = finalCase.id,
                            name = it.name,
                            role = it.role,
                            advocateName = it.advocateName,
                            createdAt = now,
                            updatedAt = now,
                        )
                    }
                )
            }
            if (payload.orders.isNotEmpty()) {
                db.caseDao().upsertOrders(
                    payload.orders.map {
                        OrderEntity(
                            id = "ord_${UUID.randomUUID().toString().take(8)}",
                            chamberId = finalCase.chamberId,
                            caseId = finalCase.id,
                            orderDate = it.orderDate,
                            orderType = it.orderType,
                            summaryText = it.summaryText,
                            createdAt = now,
                            updatedAt = now,
                        )
                    }
                )
            }
        }

        if (petitioners.isNotEmpty() || respondents.isNotEmpty()) {
            val now = System.currentTimeMillis()
            db.caseDao().deletePartiesForCase(finalCase.chamberId, finalCase.id)
            val partyRows = buildList {
                petitioners.map { it.trim() }.filter { it.isNotBlank() }.forEach { name ->
                    add(
                        CasePartyEntity(
                            id = "party_${UUID.randomUUID().toString().take(8)}",
                            chamberId = finalCase.chamberId,
                            caseId = finalCase.id,
                            name = name,
                            role = "PETITIONER",
                            createdAt = now,
                            updatedAt = now,
                        )
                    )
                }
                respondents.map { it.trim() }.filter { it.isNotBlank() }.forEach { name ->
                    add(
                        CasePartyEntity(
                            id = "party_${UUID.randomUUID().toString().take(8)}",
                            chamberId = finalCase.chamberId,
                            caseId = finalCase.id,
                            name = name,
                            role = "RESPONDENT",
                            createdAt = now,
                            updatedAt = now,
                        )
                    )
                }
            }
            if (partyRows.isNotEmpty()) {
                db.caseDao().upsertParties(partyRows)
            }
        }

        val refLabel = listOf(finalCase.caseType, finalCase.caseNumber, finalCase.caseYear)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { finalCase.cnr }

        logAction(
            finalCase.chamberId,
            actorId,
            actorName,
            "CASE_SAVED",
            "Case",
            finalCase.id,
            "$refLabel (${finalCase.caseTitle})",
        )
        return finalCase.id
    }

    suspend fun deleteCase(chamberId: String, caseId: String, actorId: String, actorName: String) {
        val now = System.currentTimeMillis()
        db.caseDao().softDeleteCase(chamberId, caseId, now)
        logAction(chamberId, actorId, actorName, "CASE_DELETED", "Case", caseId, "Soft-deleted case")
    }

    suspend fun upsertClient(client: ClientEntity, actorId: String, actorName: String) {
        db.clientDao().upsertClient(client)
        logAction(client.chamberId, actorId, actorName, "CLIENT_SAVED", "Client", client.id, client.fullName)
    }

    suspend fun deleteClient(chamberId: String, clientId: String, actorId: String, actorName: String) {
        db.clientDao().softDeleteClient(chamberId, clientId, System.currentTimeMillis())
        logAction(chamberId, actorId, actorName, "CLIENT_DELETED", "Client", clientId, "Soft-deleted client")
    }

    suspend fun addHearingOrAppointment(hearing: HearingEntity, actorId: String, actorName: String) {
        db.hearingDao().upsertHearing(hearing)
        logAction(
            hearing.chamberId,
            actorId,
            actorName,
            if (hearing.isPersonalAppointment) "APPOINTMENT_ADDED" else "HEARING_ADDED",
            "Hearing",
            hearing.id,
            "${hearing.hearingDate} at ${hearing.courtName}",
        )
    }

    suspend fun scheduleHearingReminders(
        chamberId: String,
        caseId: String?,
        hearing: HearingEntity,
        offsets: List<ReminderOffsetType>,
        channel: NotificationChannelType,
        actorId: String,
        actorName: String,
    ) {
        val date = runCatching { LocalDate.parse(hearing.hearingDate) }.getOrNull() ?: LocalDate.now()
        val now = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()

        offsets.forEach { offset ->
            val targetDateTime = when (offset) {
                ReminderOffsetType.ONE_DAY_BEFORE -> date.minusDays(1).atTime(19, 0)
                ReminderOffsetType.MORNING_OF -> date.atTime(8, 0)
                ReminderOffsetType.ONE_HOUR_BEFORE -> {
                    val slotHour = (hearing.startTimeMinutes / 60).coerceIn(1, 23)
                    val slotMin = (hearing.startTimeMinutes % 60).coerceIn(0, 59)
                    date.atTime(slotHour, slotMin).minusHours(1)
                }
                ReminderOffsetType.CUSTOM -> date.atTime(9, 0)
            }
            val triggerMillis = targetDateTime.atZone(zone).toInstant().toEpochMilli()
            val reminder = ReminderEntity(
                id = "rem_${UUID.randomUUID().toString().take(8)}",
                chamberId = chamberId,
                caseId = caseId,
                hearingId = hearing.id,
                title = "${hearing.courtName}: ${hearing.purpose.ifBlank { hearing.appointmentTitle }}",
                triggerAtMillis = triggerMillis,
                offsetType = offset.name,
                channel = channel.name,
                isEnabled = true,
                createdAt = now,
                updatedAt = now,
            )
            db.taskAndReminderDao().upsertReminder(reminder)
            ReminderScheduler.schedule(context, reminder)
        }
        logAction(chamberId, actorId, actorName, "REMINDERS_SCHEDULED", "Hearing", hearing.id, "${offsets.size} reminders via ${channel.name}")
    }

    suspend fun addNote(note: NoteEntity, actorId: String, actorName: String) {
        db.noteDao().upsertNote(note)
        logAction(note.chamberId, actorId, actorName, "NOTE_SAVED", "Note", note.id, note.title)
    }

    suspend fun deleteNote(chamberId: String, noteId: String, actorId: String, actorName: String) {
        db.noteDao().softDeleteNote(chamberId, noteId, System.currentTimeMillis())
        logAction(chamberId, actorId, actorName, "NOTE_DELETED", "Note", noteId, "Soft-deleted note")
    }

    suspend fun addDocument(doc: DocumentEntity, actorId: String, actorName: String) {
        db.documentDao().upsertDocument(doc)
        db.documentDao().upsertDocumentVersion(
            DocumentVersionEntity(
                id = "dv_${UUID.randomUUID().toString().take(8)}",
                chamberId = doc.chamberId,
                documentId = doc.id,
                versionNumber = doc.currentVersion,
                filePath = doc.filePath,
                fileSizeBytes = doc.fileSizeBytes,
                createdAt = doc.createdAt,
                updatedAt = doc.updatedAt,
            )
        )
        logAction(doc.chamberId, actorId, actorName, "DOCUMENT_ADDED", "Document", doc.id, doc.fileName)
    }

    suspend fun deleteDocument(chamberId: String, docId: String, actorId: String, actorName: String) {
        db.documentDao().softDeleteDocument(chamberId, docId, System.currentTimeMillis())
        logAction(chamberId, actorId, actorName, "DOCUMENT_DELETED", "Document", docId, "Soft-deleted document")
    }

    suspend fun toggleTask(task: TaskEntity) {
        db.taskAndReminderDao().upsertTask(task.copy(isCompleted = !task.isCompleted, updatedAt = System.currentTimeMillis()))
    }

    suspend fun addTask(task: TaskEntity) {
        db.taskAndReminderDao().upsertTask(task)
    }

    suspend fun exportChamberBackupJson(chamberId: String, actorId: String, actorName: String): String {
        val chamber = db.chamberDao().getChamber(chamberId)
        val clients = db.clientDao().getClientsSnapshot(chamberId)
        val cases = db.caseDao().getCasesSnapshot(chamberId)
        val hearings = db.hearingDao().getHearingsSnapshot(chamberId)
        val notes = db.noteDao().getNotesSnapshot(chamberId)
        val tasks = db.taskAndReminderDao().getTasksSnapshot(chamberId)

        val root = JSONObject().apply {
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("chamberId", chamberId)
            put("chamberName", chamber?.name ?: "")
            put("clients", JSONArray().apply {
                clients.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id); put("fullName", c.fullName); put("phone", c.phone)
                        put("whatsappNumber", c.whatsappNumber); put("email", c.email); put("address", c.address)
                        put("notes", c.notes)
                    })
                }
            })
            put("cases", JSONArray().apply {
                cases.forEach { cs ->
                    put(JSONObject().apply {
                        put("id", cs.id); put("clientId", cs.clientId ?: ""); put("cnr", cs.cnr)
                        put("caseNumber", cs.caseNumber); put("caseYear", cs.caseYear)
                        put("policeCaseNumber", cs.policeCaseNumber)
                        put("state", cs.state); put("district", cs.district)
                        put("primaryMobile", cs.primaryMobile); put("secondaryMobile", cs.secondaryMobile)
                        put("caseTitle", cs.caseTitle)
                        put("caseType", cs.caseType); put("courtName", cs.courtName)
                        put("courtNumber", cs.courtNumber); put("judgeName", cs.judgeName)
                        put("nextHearingDate", cs.nextHearingDate); put("status", cs.status)
                        put("stage", cs.stage); put("acts", cs.acts); put("tags", cs.tags)
                    })
                }
            })
            put("hearings", JSONArray().apply {
                hearings.forEach { h ->
                    put(JSONObject().apply {
                        put("id", h.id); put("caseId", h.caseId ?: ""); put("hearingDate", h.hearingDate)
                        put("startTimeMinutes", h.startTimeMinutes); put("durationMinutes", h.durationMinutes)
                        put("courtName", h.courtName); put("purpose", h.purpose)
                        put("isPersonalAppointment", h.isPersonalAppointment); put("appointmentTitle", h.appointmentTitle)
                    })
                }
            })
            put("notes", JSONArray().apply {
                notes.forEach { n ->
                    put(JSONObject().apply {
                        put("id", n.id); put("caseId", n.caseId); put("title", n.title); put("content", n.content)
                    })
                }
            })
            put("tasks", JSONArray().apply {
                tasks.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id); put("caseId", t.caseId ?: ""); put("title", t.title)
                        put("dueDate", t.dueDate); put("isCompleted", t.isCompleted)
                    })
                }
            })
        }
        logAction(chamberId, actorId, actorName, "BACKUP_EXPORTED", "Chamber", chamberId, "Exported ${cases.size} cases, ${clients.size} clients")
        return root.toString(2)
    }

    suspend fun restoreChamberBackupJson(chamberId: String, jsonText: String, actorId: String, actorName: String): Int {
        val root = JSONObject(jsonText)
        val now = System.currentTimeMillis()
        var restored = 0

        root.optJSONArray("clients")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                db.clientDao().upsertClient(
                    ClientEntity(
                        id = o.getString("id"),
                        chamberId = chamberId,
                        fullName = o.getString("fullName"),
                        phone = o.optString("phone"),
                        whatsappNumber = o.optString("whatsappNumber"),
                        email = o.optString("email"),
                        address = o.optString("address"),
                        notes = o.optString("notes"),
                        createdAt = now,
                        updatedAt = now,
                    )
                )
                restored++
            }
        }
        root.optJSONArray("cases")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                db.caseDao().upsertCase(
                    CaseEntity(
                        id = o.getString("id"),
                        chamberId = chamberId,
                        clientId = o.optString("clientId").ifBlank { null },
                        cnr = o.optString("cnr"),
                        caseNumber = o.optString("caseNumber"),
                        caseYear = o.optString("caseYear"),
                        policeCaseNumber = o.optString("policeCaseNumber"),
                        state = o.optString("state"),
                        district = o.optString("district"),
                        primaryMobile = o.optString("primaryMobile"),
                        secondaryMobile = o.optString("secondaryMobile"),
                        caseTitle = o.getString("caseTitle"),
                        caseType = o.optString("caseType"),
                        courtName = o.optString("courtName"),
                        courtNumber = o.optString("courtNumber"),
                        judgeName = o.optString("judgeName"),
                        nextHearingDate = o.optString("nextHearingDate"),
                        status = o.optString("status", "PENDING"),
                        stage = o.optString("stage"),
                        acts = o.optString("acts"),
                        tags = o.optString("tags"),
                        createdAt = now,
                        updatedAt = now,
                    )
                )
                restored++
            }
        }
        root.optJSONArray("notes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                db.noteDao().upsertNote(
                    NoteEntity(
                        id = o.getString("id"),
                        chamberId = chamberId,
                        caseId = o.getString("caseId"),
                        title = o.getString("title"),
                        content = o.getString("content"),
                        createdAt = now,
                        updatedAt = now,
                    )
                )
                restored++
            }
        }
        logAction(chamberId, actorId, actorName, "BACKUP_RESTORED", "Chamber", chamberId, "Restored $restored items")
        return restored
    }

    suspend fun logAction(
        chamberId: String,
        actorId: String,
        actorName: String,
        action: String,
        entityType: String,
        entityId: String,
        details: String,
    ) {
        val now = System.currentTimeMillis()
        db.taskAndReminderDao().insertAuditLog(
            AuditLogEntity(
                id = "aud_${UUID.randomUUID().toString().take(10)}",
                chamberId = chamberId,
                actorUserId = actorId,
                actorName = actorName,
                action = action,
                entityType = entityType,
                entityId = entityId,
                details = details,
                createdAt = now,
                updatedAt = now,
            )
        )
    }
}
