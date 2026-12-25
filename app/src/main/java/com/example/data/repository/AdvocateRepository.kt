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
import com.example.core.util.AppDate
import com.example.domain.CourtCasePayload
import com.example.notifications.ReminderScheduler
import com.example.notifications.WhatsAppAppPreference
import com.example.notifications.WhatsAppHearingReminderHelper
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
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
        respondentRole: String = "RESPONDENT",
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
        val previousCase = db.caseDao().getCase(finalCase.chamberId, finalCase.id)
        db.caseDao().upsertCase(finalCase)

        // Keep calendar hearing indicator synced to the active nextHearingDate:
        // when nextHearingDate changes, move/clean up the old unrecorded hearing row.
        val prevNextDate = previousCase?.nextHearingDate.orEmpty()
        val newNextDate = finalCase.nextHearingDate
        if (newNextDate != prevNextDate) {
            val allHearings = db.hearingDao().getHearingsSnapshot(finalCase.chamberId)
            val oldDateHearings = if (prevNextDate.isNotBlank()) {
                allHearings.filter {
                    it.caseId == finalCase.id &&
                        !it.isPersonalAppointment &&
                        it.hearingDate == prevNextDate &&
                        it.businessRecorded.isBlank()
                }
            } else {
                emptyList()
            }
            val now = System.currentTimeMillis()
            if (newNextDate.isNotBlank()) {
                val existingOnNew = allHearings.any {
                    it.caseId == finalCase.id && !it.isPersonalAppointment && it.hearingDate == newNextDate
                }
                if (existingOnNew) {
                    // Remove stale unrecorded hearing on the old date so only the new date shows
                    oldDateHearings.forEach { old ->
                        db.hearingDao().softDeleteHearing(finalCase.chamberId, old.id, now)
                    }
                } else if (oldDateHearings.isNotEmpty()) {
                    // Move the primary old unrecorded hearing to the new date and clean duplicates
                    val keeper = oldDateHearings.first()
                    db.hearingDao().upsertHearing(
                        keeper.copy(
                            hearingDate = newNextDate,
                            courtName = finalCase.courtName,
                            courtNumber = finalCase.courtNumber,
                            judgeName = finalCase.judgeName,
                            purpose = finalCase.stage.ifBlank { keeper.purpose.ifBlank { "Scheduled Hearing" } },
                            updatedAt = now,
                        )
                    )
                    oldDateHearings.drop(1).forEach { dup ->
                        db.hearingDao().softDeleteHearing(finalCase.chamberId, dup.id, now)
                    }
                } else {
                    db.hearingDao().upsertHearing(
                        HearingEntity(
                            id = "hr_${UUID.randomUUID().toString().take(8)}",
                            chamberId = finalCase.chamberId,
                            caseId = finalCase.id,
                            hearingDate = newNextDate,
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
            } else {
                // Next hearing date was cleared — drop stale unrecorded row on the old date
                oldDateHearings.forEach { old ->
                    db.hearingDao().softDeleteHearing(finalCase.chamberId, old.id, now)
                }
            }
        } else if (newNextDate.isNotBlank()) {
            val existingHearings = db.hearingDao().getHearingsSnapshot(finalCase.chamberId)
            val alreadyListed = existingHearings.any {
                it.caseId == finalCase.id && !it.isPersonalAppointment && it.hearingDate == newNextDate
            }
            if (!alreadyListed) {
                val now = System.currentTimeMillis()
                db.hearingDao().upsertHearing(
                    HearingEntity(
                        id = "hr_${UUID.randomUUID().toString().take(8)}",
                        chamberId = finalCase.chamberId,
                        caseId = finalCase.id,
                        hearingDate = newNextDate,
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
                            role = respondentRole,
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

    suspend fun resolveOrSyncClientForCase(
        chamberId: String,
        requestedClientId: String?,
        suggestedName: String,
        primaryMobile: String,
        secondaryMobile: String,
        actorId: String,
        actorName: String,
    ): String? {
        val cleanPrimary = primaryMobile.trim()
        val cleanSecondary = secondaryMobile.trim()
        if (cleanPrimary.isBlank() && cleanSecondary.isBlank()) {
            return requestedClientId
        }
        val effectivePhone = cleanPrimary.ifBlank { cleanSecondary }
        val normalizedTarget = normalizePhoneKey(effectivePhone)
        val clients = db.clientDao().getClientsSnapshot(chamberId)
        val now = System.currentTimeMillis()

        val matchedClient = when {
            requestedClientId != null -> clients.firstOrNull { it.id == requestedClientId }
            else -> clients.firstOrNull {
                val p = normalizePhoneKey(it.phone)
                val w = normalizePhoneKey(it.whatsappNumber)
                (normalizedTarget.isNotEmpty() && (p == normalizedTarget || w == normalizedTarget))
            }
        }

        if (matchedClient != null) {
            val updatedNotes = if (cleanSecondary.isNotBlank() && !matchedClient.notes.contains(cleanSecondary)) {
                listOf(matchedClient.notes.trim(), "Secondary: $cleanSecondary")
                    .filter { it.isNotBlank() }
                    .joinToString("\n")
            } else {
                matchedClient.notes
            }
            val updatedPhone = if (cleanPrimary.isNotBlank()) cleanPrimary else matchedClient.phone
            val shouldUpdate = updatedPhone != matchedClient.phone || updatedNotes != matchedClient.notes
            if (shouldUpdate) {
                db.clientDao().upsertClient(
                    matchedClient.copy(
                        phone = updatedPhone,
                        whatsappNumber = matchedClient.whatsappNumber.ifBlank { updatedPhone },
                        notes = updatedNotes,
                        updatedAt = now,
                    )
                )
            }
            return matchedClient.id
        }

        val newClient = ClientEntity(
            id = "cli_${UUID.randomUUID().toString().take(8)}",
            chamberId = chamberId,
            fullName = suggestedName.trim().ifBlank { "Client ($effectivePhone)" },
            phone = effectivePhone,
            whatsappNumber = effectivePhone,
            notes = if (cleanPrimary.isNotBlank() && cleanSecondary.isNotBlank()) "Secondary: $cleanSecondary" else "",
            createdAt = now,
            updatedAt = now,
        )
        db.clientDao().upsertClient(newClient)
        logAction(chamberId, actorId, actorName, "CLIENT_AUTO_CREATED", "Client", newClient.id, "${newClient.fullName} ($effectivePhone)")
        return newClient.id
    }

    private fun normalizePhoneKey(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.length > 10) digits.takeLast(10) else digits
    }

    suspend fun addNextHearingForCase(
        caseEntity: CaseEntity,
        nextDate: String,
        startTimeMinutes: Int,
        courtName: String,
        courtNumber: String,
        judgeName: String,
        purpose: String,
        businessRecorded: String,
        actorId: String,
        actorName: String,
    ) {
        val now = System.currentTimeMillis()
        val existingForCase = db.hearingDao().getHearingsSnapshot(caseEntity.chamberId)
            .filter { it.caseId == caseEntity.id && !it.isPersonalAppointment }
            .sortedByDescending { it.hearingDate }

        // If the user is simply rescheduling the active date without recording business,
        // move that unrecorded hearing row instead of leaving a ghost indicator on the old date.
        val matchingOldUnrecorded = existingForCase.filter {
            it.hearingDate == caseEntity.nextHearingDate &&
                it.hearingDate != nextDate &&
                it.businessRecorded.isBlank()
        }
        val alreadyOnNew = existingForCase.any { it.hearingDate == nextDate }
        if (businessRecorded.isBlank() && matchingOldUnrecorded.isNotEmpty() && !alreadyOnNew) {
            val moved = matchingOldUnrecorded.first()
            db.hearingDao().upsertHearing(
                moved.copy(
                    hearingDate = nextDate,
                    startTimeMinutes = startTimeMinutes,
                    courtName = courtName.ifBlank { caseEntity.courtName },
                    courtNumber = courtNumber.ifBlank { caseEntity.courtNumber },
                    judgeName = judgeName.ifBlank { caseEntity.judgeName },
                    purpose = purpose.ifBlank { caseEntity.stage.ifBlank { "Next Hearing" } },
                    updatedAt = now,
                )
            )
            matchingOldUnrecorded.drop(1).forEach { dup ->
                db.hearingDao().softDeleteHearing(caseEntity.chamberId, dup.id, now)
            }
        } else {
            // Record what happened on the previous/today's hearing if note was entered
            val prevHearing = existingForCase.firstOrNull { it.hearingDate <= nextDate }
                ?: existingForCase.firstOrNull()
            if (prevHearing != null && (businessRecorded.isNotBlank() || prevHearing.nextDateSet.isBlank())) {
                val combinedBusiness = listOf(prevHearing.businessRecorded.trim(), businessRecorded.trim())
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString("\n")
                db.hearingDao().upsertHearing(
                    prevHearing.copy(
                        businessRecorded = combinedBusiness,
                        nextDateSet = nextDate,
                        updatedAt = now,
                    )
                )
            }

            // Append a new hearing row (or update existing one on that date) so full history grows
            val existingNew = existingForCase.firstOrNull { it.hearingDate == nextDate }
            val newHearing = (existingNew ?: HearingEntity(
                id = "hr_${UUID.randomUUID().toString().take(8)}",
                chamberId = caseEntity.chamberId,
                caseId = caseEntity.id,
                hearingDate = nextDate,
                startTimeMinutes = startTimeMinutes,
                durationMinutes = 45,
                courtName = courtName.ifBlank { caseEntity.courtName },
                courtNumber = courtNumber.ifBlank { caseEntity.courtNumber },
                judgeName = judgeName.ifBlank { caseEntity.judgeName },
                purpose = purpose.ifBlank { caseEntity.stage.ifBlank { "Next Hearing" } },
                createdAt = now,
                updatedAt = now,
            )).copy(
                startTimeMinutes = startTimeMinutes,
                courtName = courtName.ifBlank { caseEntity.courtName },
                courtNumber = courtNumber.ifBlank { caseEntity.courtNumber },
                judgeName = judgeName.ifBlank { caseEntity.judgeName },
                purpose = purpose.ifBlank { caseEntity.stage.ifBlank { "Next Hearing" } },
                updatedAt = now,
            )
            db.hearingDao().upsertHearing(newHearing)
        }

        // Update case's active next hearing date and stage
        db.caseDao().upsertCase(
            caseEntity.copy(
                nextHearingDate = nextDate,
                stage = purpose.ifBlank { caseEntity.stage },
                courtName = courtName.ifBlank { caseEntity.courtName },
                courtNumber = courtNumber.ifBlank { caseEntity.courtNumber },
                judgeName = judgeName.ifBlank { caseEntity.judgeName },
                updatedAt = now,
            )
        )

        logAction(
            caseEntity.chamberId,
            actorId,
            actorName,
            "NEXT_HEARING_ADDED",
            "Case",
            caseEntity.id,
            "Next date $nextDate (${purpose.ifBlank { "Hearing" }})",
        )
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
        val date = AppDate.parseIso(hearing.hearingDate) ?: AppDate.today()
        val now = System.currentTimeMillis()

        offsets.forEach { offset ->
            val triggerMillis = when (offset) {
                ReminderOffsetType.TWO_DAYS_BEFORE -> date.minusDays(2).toEpochMillisAt(9, 0)
                ReminderOffsetType.ONE_DAY_BEFORE -> date.minusDays(1).toEpochMillisAt(19, 0)
                ReminderOffsetType.MORNING_OF -> date.toEpochMillisAt(8, 0)
                ReminderOffsetType.ONE_HOUR_BEFORE -> {
                    val slotHour = (hearing.startTimeMinutes / 60).coerceIn(1, 23)
                    val slotMin = (hearing.startTimeMinutes % 60).coerceIn(0, 59)
                    val targetTotalMins = (slotHour * 60 + slotMin - 60).coerceAtLeast(0)
                    date.toEpochMillisAt(targetTotalMins / 60, targetTotalMins % 60)
                }
                ReminderOffsetType.CUSTOM -> date.toEpochMillisAt(9, 0)
            }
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

    /**
     * Automatically replaces & schedules a 2-day-before 9:00 AM WhatsApp reminder
     * with the pre-filled hearing notice template for the linked client.
     */
    suspend fun scheduleAutoTwoDayWhatsAppReminder(
        chamberId: String,
        caseId: String,
        advocateName: String,
        defaultTimeText: String,
        template: String,
        appPreference: WhatsAppAppPreference,
        actorId: String,
        actorName: String,
    ): Boolean {
        val caseEntity = db.caseDao().getCasesSnapshot(chamberId).firstOrNull { it.id == caseId } ?: return false
        val hearingDateIso = caseEntity.nextHearingDate.trim()
        val hearingDate = AppDate.parseFlexible(hearingDateIso) ?: return false
        val today = AppDate.today()
        if (hearingDate < today) return false

        val client = caseEntity.clientId?.let { cid ->
            db.clientDao().getClientsSnapshot(chamberId).firstOrNull { it.id == cid }
        }
        val matchingHearing = db.hearingDao().getHearingsSnapshot(chamberId)
            .filter { it.caseId == caseId && !it.isPersonalAppointment }
            .sortedByDescending { it.hearingDate }
            .firstOrNull { it.hearingDate == hearingDate.toIsoString() }

        // Remove older unfired auto 2-day WhatsApp reminders for this case so reschedules stay clean.
        val existingStale = db.taskAndReminderDao().getRemindersSnapshot(chamberId)
            .filter {
                it.caseId == caseId &&
                    it.offsetType == ReminderOffsetType.TWO_DAYS_BEFORE.name &&
                    it.channel == NotificationChannelType.WHATSAPP.name &&
                    !it.isFired
            }
        existingStale.forEach { ReminderScheduler.cancel(context, it.id) }
        db.taskAndReminderDao().deleteAutoTwoDayWhatsAppRemindersForCase(chamberId, caseId)

        val message = WhatsAppHearingReminderHelper.buildMessageForCase(
            caseEntity = caseEntity,
            client = client,
            hearing = matchingHearing,
            advocateName = advocateName,
            defaultTimeText = defaultTimeText,
            template = template,
        )
        val phone = WhatsAppHearingReminderHelper.resolveClientWhatsAppPhone(caseEntity, client)
        val triggerDate = hearingDate.minusDays(2)
        val now = System.currentTimeMillis()
        val computedTrigger = triggerDate.toEpochMillisAt(9, 0)
        // Only auto-fire AlarmManager immediately if the 2-day window is still upcoming (or today within active hearing window).
        val shouldScheduleAlarm = computedTrigger > now || hearingDate >= today
        if (!shouldScheduleAlarm) return false

        val reminder = ReminderEntity(
            id = "rem_wa2_${caseId.takeLast(8)}_${hearingDate.toIsoString()}",
            chamberId = chamberId,
            caseId = caseId,
            hearingId = matchingHearing?.id,
            title = "WhatsApp Notice (2d): ${caseEntity.caseTitle}",
            triggerAtMillis = if (computedTrigger > now) computedTrigger else now + 60_000L,
            offsetType = ReminderOffsetType.TWO_DAYS_BEFORE.name,
            channel = NotificationChannelType.WHATSAPP.name,
            isEnabled = true,
            isFired = false,
            createdAt = now,
            updatedAt = now,
        )
        db.taskAndReminderDao().upsertReminder(reminder)
        // Only push immediate AlarmManager trigger if the 2-day mark is in the future (avoid surprising immediate buzz when adding today's/tomorrow's case; Home card shows those immediately!).
        if (computedTrigger > now) {
            ReminderScheduler.schedule(
                context = context,
                reminder = reminder,
                whatsappPhone = phone,
                whatsappMessage = message,
                appPreference = appPreference,
            )
        }
        logAction(
            chamberId,
            actorId,
            actorName,
            "WA_2DAY_REMINDER_AUTO_SET",
            "Case",
            caseId,
            "Hearing ${hearingDate.toDisplayString()} • Alert ${triggerDate.toDisplayString()} 09:00 AM",
        )
        return true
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

    suspend fun purgeExpiredTasks(chamberId: String, todayIso: String = AppDate.today().toIsoString()): Int {
        if (chamberId.isBlank()) return 0
        return db.taskAndReminderDao().deleteExpiredTasks(chamberId, todayIso)
    }

    suspend fun getDocumentsSnapshot(chamberId: String): List<DocumentEntity> {
        if (chamberId.isBlank()) return emptyList()
        return db.documentDao().getDocumentsSnapshot(chamberId)
    }

    suspend fun getPartiesForCaseSnapshot(chamberId: String, caseId: String): List<CasePartyEntity> {
        if (chamberId.isBlank() || caseId.isBlank()) return emptyList()
        return db.caseDao().getPartiesSnapshot(chamberId).filter { it.caseId == caseId }
    }

    suspend fun getOrdersForCaseSnapshot(chamberId: String, caseId: String): List<OrderEntity> {
        if (chamberId.isBlank() || caseId.isBlank()) return emptyList()
        return db.caseDao().getOrdersSnapshot(chamberId).filter { it.caseId == caseId }
    }

    suspend fun getNotesForCaseSnapshot(chamberId: String, caseId: String): List<NoteEntity> {
        if (chamberId.isBlank() || caseId.isBlank()) return emptyList()
        return db.noteDao().getNotesSnapshot(chamberId).filter { it.caseId == caseId }
    }

    suspend fun getHearingsForCaseSnapshot(chamberId: String, caseId: String): List<HearingEntity> {
        if (chamberId.isBlank() || caseId.isBlank()) return emptyList()
        return db.hearingDao().getHearingsSnapshot(chamberId).filter { it.caseId == caseId && !it.isPersonalAppointment }
    }

    suspend fun exportChamberBackupJson(chamberId: String, actorId: String, actorName: String): String {
        val chamber = db.chamberDao().getChamber(chamberId)
        val users = db.chamberDao().getUsersByChamber(chamberId)
        val clients = db.clientDao().getClientsSnapshot(chamberId)
        val cases = db.caseDao().getCasesSnapshot(chamberId)
        val hearings = db.hearingDao().getHearingsSnapshot(chamberId)
        val notes = db.noteDao().getNotesSnapshot(chamberId)
        val tasks = db.taskAndReminderDao().getTasksSnapshot(chamberId)
        val parties = db.caseDao().getPartiesSnapshot(chamberId)
        val orders = db.caseDao().getOrdersSnapshot(chamberId)
        val documents = db.documentDao().getDocumentsSnapshot(chamberId)

        val root = JSONObject().apply {
            put("version", 2)
            put("exportedAt", System.currentTimeMillis())
            put("chamberId", chamberId)
            put("chamberName", chamber?.name ?: "")
            if (chamber != null) {
                put("chamber", JSONObject().apply {
                    put("id", chamber.id)
                    put("name", chamber.name)
                    put("primaryCourt", chamber.primaryCourt)
                    put("registrationNo", chamber.registrationNo)
                })
            }
            put("users", JSONArray().apply {
                users.forEach { u ->
                    put(JSONObject().apply {
                        put("id", u.id)
                        put("fullName", u.fullName)
                        put("phone", u.phone)
                        put("email", u.email)
                        put("barEnrollmentNo", u.barEnrollmentNo)
                        put("primaryCourt", u.primaryCourt)
                        put("practiceAreas", u.practiceAreas)
                        put("role", u.role)
                    })
                }
            })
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
                        put("courtName", h.courtName); put("courtNumber", h.courtNumber)
                        put("judgeName", h.judgeName); put("purpose", h.purpose)
                        put("businessRecorded", h.businessRecorded); put("nextDateSet", h.nextDateSet)
                        put("isPersonalAppointment", h.isPersonalAppointment); put("appointmentTitle", h.appointmentTitle)
                    })
                }
            })
            put("parties", JSONArray().apply {
                parties.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id); put("caseId", p.caseId); put("name", p.name)
                        put("role", p.role); put("advocateName", p.advocateName)
                    })
                }
            })
            put("notes", JSONArray().apply {
                notes.forEach { n ->
                    put(JSONObject().apply {
                        put("id", n.id); put("caseId", n.caseId); put("hearingId", n.hearingId ?: "")
                        put("title", n.title); put("content", n.content); put("isPinned", n.isPinned)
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
            put("orders", JSONArray().apply {
                orders.forEach { o ->
                    put(JSONObject().apply {
                        put("id", o.id); put("caseId", o.caseId); put("orderDate", o.orderDate)
                        put("orderType", o.orderType); put("summaryText", o.summaryText)
                    })
                }
            })
            put("documents", JSONArray().apply {
                documents.forEach { d ->
                    put(JSONObject().apply {
                        put("id", d.id); put("caseId", d.caseId); put("title", d.title)
                        put("fileName", d.fileName); put("mimeType", d.mimeType)
                        put("fileSizeBytes", d.fileSizeBytes); put("tags", d.tags)
                        put("folderName", d.folderName); put("currentVersion", d.currentVersion)
                    })
                }
            })
        }
        logAction(chamberId, actorId, actorName, "BACKUP_EXPORTED", "Chamber", chamberId, "Exported ${cases.size} cases, ${clients.size} clients, ${documents.size} documents")
        return root.toString(2)
    }

    suspend fun restoreChamberBackupJson(chamberId: String, jsonText: String, actorId: String, actorName: String): Int {
        val root = JSONObject(jsonText)
        val now = System.currentTimeMillis()
        val todayIso = AppDate.today().toIsoString()
        var restored = 0

        root.optJSONObject("chamber")?.let { ch ->
            db.chamberDao().upsertChamber(
                ChamberEntity(
                    id = chamberId,
                    name = ch.optString("name").ifBlank { root.optString("chamberName").ifBlank { "My Chamber" } },
                    primaryCourt = ch.optString("primaryCourt"),
                    registrationNo = ch.optString("registrationNo"),
                    createdAt = now,
                    updatedAt = now,
                )
            )
            restored++
        }
        root.optJSONArray("users")?.let { arr ->
            for (i in 0 until arr.length()) {
                val u = arr.getJSONObject(i)
                db.chamberDao().upsertUser(
                    UserEntity(
                        id = u.optString("id").ifBlank { actorId },
                        chamberId = chamberId,
                        fullName = u.optString("fullName").ifBlank { actorName },
                        phone = u.optString("phone"),
                        email = u.optString("email"),
                        barEnrollmentNo = u.optString("barEnrollmentNo"),
                        primaryCourt = u.optString("primaryCourt"),
                        practiceAreas = u.optString("practiceAreas"),
                        role = u.optString("role", "SENIOR_ADVOCATE"),
                        createdAt = now,
                        updatedAt = now,
                    )
                )
                restored++
            }
        }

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
        root.optJSONArray("parties")?.let { arr ->
            val partyList = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        CasePartyEntity(
                            id = o.getString("id"),
                            chamberId = chamberId,
                            caseId = o.getString("caseId"),
                            name = o.getString("name"),
                            role = o.optString("role", "PETITIONER"),
                            advocateName = o.optString("advocateName"),
                            createdAt = now,
                            updatedAt = now,
                        )
                    )
                }
            }
            if (partyList.isNotEmpty()) {
                db.caseDao().upsertParties(partyList)
                restored += partyList.size
            }
        }
        root.optJSONArray("hearings")?.let { arr ->
            val hearingList = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        HearingEntity(
                            id = o.getString("id"),
                            chamberId = chamberId,
                            caseId = o.optString("caseId").ifBlank { null },
                            hearingDate = o.getString("hearingDate"),
                            startTimeMinutes = o.optInt("startTimeMinutes", 630),
                            durationMinutes = o.optInt("durationMinutes", 45),
                            courtName = o.optString("courtName"),
                            courtNumber = o.optString("courtNumber"),
                            judgeName = o.optString("judgeName"),
                            purpose = o.optString("purpose"),
                            businessRecorded = o.optString("businessRecorded"),
                            nextDateSet = o.optString("nextDateSet"),
                            isPersonalAppointment = o.optBoolean("isPersonalAppointment", false),
                            appointmentTitle = o.optString("appointmentTitle"),
                            createdAt = now,
                            updatedAt = now,
                        )
                    )
                }
            }
            if (hearingList.isNotEmpty()) {
                db.hearingDao().upsertHearings(hearingList)
                restored += hearingList.size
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
                        hearingId = o.optString("hearingId").ifBlank { null },
                        title = o.getString("title"),
                        content = o.getString("content"),
                        isPinned = o.optBoolean("isPinned", false),
                        createdAt = now,
                        updatedAt = now,
                    )
                )
                restored++
            }
        }
        root.optJSONArray("tasks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val dueDate = o.optString("dueDate")
                // Auto-skip tasks whose date has already passed
                if (dueDate.isNotBlank() && dueDate < todayIso) continue
                db.taskAndReminderDao().upsertTask(
                    TaskEntity(
                        id = o.getString("id"),
                        chamberId = chamberId,
                        caseId = o.optString("caseId").ifBlank { null },
                        title = o.getString("title"),
                        dueDate = dueDate,
                        isCompleted = o.optBoolean("isCompleted", false),
                        createdAt = now,
                        updatedAt = now,
                    )
                )
                restored++
            }
        }
        root.optJSONArray("orders")?.let { arr ->
            val orderList = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        OrderEntity(
                            id = o.getString("id"),
                            chamberId = chamberId,
                            caseId = o.getString("caseId"),
                            orderDate = o.optString("orderDate"),
                            orderType = o.optString("orderType"),
                            summaryText = o.optString("summaryText"),
                            createdAt = now,
                            updatedAt = now,
                        )
                    )
                }
            }
            if (orderList.isNotEmpty()) {
                db.caseDao().upsertOrders(orderList)
                restored += orderList.size
            }
        }
        root.optJSONArray("documents")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val docId = o.getString("id")
                val caseId = o.getString("caseId")
                val safeDocId = docId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "doc" }
                val safeFileName = o.optString("fileName", "$safeDocId.pdf")
                    .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                val targetDir = com.example.documents.PdfScannerHelper.chamberDocsDir(context, chamberId, caseId)
                val localFile = java.io.File(targetDir, "${safeDocId}_$safeFileName")
                db.documentDao().upsertDocument(
                    DocumentEntity(
                        id = docId,
                        chamberId = chamberId,
                        caseId = caseId,
                        title = o.optString("title", safeFileName),
                        fileName = o.optString("fileName", safeFileName),
                        mimeType = o.optString("mimeType", "application/pdf"),
                        filePath = localFile.absolutePath,
                        fileSizeBytes = o.optLong("fileSizeBytes", 0L),
                        tags = o.optString("tags"),
                        folderName = o.optString("folderName", "Pleadings"),
                        currentVersion = o.optInt("currentVersion", 1),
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
