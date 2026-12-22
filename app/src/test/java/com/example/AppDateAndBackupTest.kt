package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.util.AppDate
import com.example.data.local.AdvocateDatabase
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.ChamberEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.repository.AdvocateRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppDateAndBackupTest {

    @Test
    fun `AppDate parses validates and computes calendar boundaries`() {
        val valid = AppDate.parseIso("2024-02-29")
        assertNotNull(valid)
        assertEquals(29, valid!!.lengthOfMonth())
        assertEquals("2024-02-29", valid.toIsoString())
        assertEquals("2024-02", valid.toYearMonthKey())
        assertEquals("2024-03-01", valid.plusDays(1).toIsoString())
        assertEquals("2024-02-26", valid.startOfWeekMonday().toIsoString())
        assertEquals(4, valid.dayOfWeekIso()) // Thursday

        assertNull(AppDate.parseIso("2023-02-29"))
        assertNull(AppDate.parseIso("not-a-date"))
        assertNull(AppDate.parseIso("2026-13-01"))
    }

    @Test
    fun `backup export and restore preserves clients cases parties hearings notes and tasks`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sourceDb = Room.inMemoryDatabaseBuilder(context, AdvocateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val targetDb = Room.inMemoryDatabaseBuilder(context, AdvocateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val sourceRepo = AdvocateRepository(context, sourceDb)
        val targetRepo = AdvocateRepository(context, targetDb)
        val now = System.currentTimeMillis()
        val cid = "ch_backup"

        sourceDb.chamberDao().upsertChamber(ChamberEntity(cid, "Backup Chamber", "Kakdwip Court", createdAt = now, updatedAt = now))
        val clientId = sourceRepo.resolveOrSyncClientForCase(
            chamberId = cid,
            requestedClientId = null,
            suggestedName = "Raja Mondal",
            primaryMobile = "9830012345",
            secondaryMobile = "9830054321",
            actorId = "u1",
            actorName = "Adv. Roy",
        )
        sourceRepo.upsertCaseWithAutoHearing(
            caseEntity = CaseEntity(
                id = "case_state_1",
                chamberId = cid,
                clientId = clientId,
                caseTitle = "State vs Raja Mondal",
                caseType = "G.R. Case (Police / Cognizable)",
                caseNumber = "42",
                caseYear = "2026",
                courtName = "Kakdwip Court",
                courtNumber = "A.C.J.M Court",
                judgeName = "Hon. ACJM",
                primaryMobile = "9830012345",
                nextHearingDate = "2026-12-28",
                stage = "Bail Hearing",
                createdAt = now,
                updatedAt = now,
            ),
            actorId = "u1",
            actorName = "Adv. Roy",
            petitioners = listOf("State"),
            respondents = listOf("Raja Mondal"),
            respondentRole = "ACCUSED",
        )
        sourceRepo.addHearingOrAppointment(
            HearingEntity(
                id = "hr_appt_1",
                chamberId = cid,
                caseId = null,
                hearingDate = "2026-12-29",
                startTimeMinutes = 960,
                courtName = "Chamber",
                purpose = "Conference",
                isPersonalAppointment = true,
                appointmentTitle = "Client Briefing",
                createdAt = now,
                updatedAt = now,
            ),
            actorId = "u1",
            actorName = "Adv. Roy",
        )
        sourceRepo.addNote(
            NoteEntity(
                id = "note_1",
                chamberId = cid,
                caseId = "case_state_1",
                title = "Submission",
                content = "Check FIR copy",
                isPinned = true,
                createdAt = now,
                updatedAt = now,
            ),
            actorId = "u1",
            actorName = "Adv. Roy",
        )
        val today = AppDate.today()
        val tomorrow = today.plusDays(1)
        sourceRepo.addTask(
            TaskEntity(
                id = "task_1",
                chamberId = cid,
                caseId = "case_state_1",
                title = "Collect certified order",
                dueDate = tomorrow.toIsoString(),
                isCompleted = false,
                createdAt = now,
                updatedAt = now,
            )
        )
        sourceRepo.addTask(
            TaskEntity(
                id = "task_expired",
                chamberId = cid,
                caseId = "case_state_1",
                title = "Expired task",
                dueDate = today.minusDays(2).toIsoString(),
                isCompleted = false,
                createdAt = now,
                updatedAt = now,
            )
        )

        val backupJson = sourceRepo.exportChamberBackupJson(cid, "u1", "Adv. Roy")
        val restoredCount = targetRepo.restoreChamberBackupJson("ch_restored", backupJson, "u2", "Adv. Roy")
        assertTrue(restoredCount >= 8)

        assertEquals(1, targetDb.clientDao().observeClients("ch_restored").first().size)
        assertEquals(1, targetDb.caseDao().observeCases("ch_restored").first().size)
        val restoredParties = targetDb.caseDao().observeParties("ch_restored", "case_state_1").first()
        assertEquals(2, restoredParties.size)
        assertTrue(restoredParties.any { it.role == "ACCUSED" && it.name == "Raja Mondal" })
        val restoredHearings = targetDb.hearingDao().observeHearings("ch_restored").first()
        assertEquals(2, restoredHearings.size)
        assertTrue(restoredHearings.any { it.courtNumber == "A.C.J.M Court" && it.judgeName == "Hon. ACJM" })
        val restoredNotes = targetDb.noteDao().observeAllNotes("ch_restored").first()
        assertEquals(1, restoredNotes.size)
        assertTrue(restoredNotes.first().isPinned)
        val restoredTasks = targetDb.taskAndReminderDao().observeTasks("ch_restored").first()
        assertEquals(1, restoredTasks.size)
        assertEquals("Collect certified order", restoredTasks.first().title)
        assertNotNull(targetDb.chamberDao().getChamber("ch_restored"))

        sourceDb.close()
        targetDb.close()
    }

    @Test
    fun `one case with multiple hearings still counts as exactly one case`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AdvocateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = AdvocateRepository(context, db)
        val now = System.currentTimeMillis()
        val cid = "ch_count"
        val baseCase = CaseEntity(
            id = "case_single",
            chamberId = cid,
            caseTitle = "State vs Test Accused",
            caseType = "G.R. Case",
            caseNumber = "101",
            caseYear = "2026",
            courtName = "Kakdwip Court",
            nextHearingDate = "2026-12-22",
            stage = "Appearance",
            createdAt = now,
            updatedAt = now,
        )
        repo.upsertCaseWithAutoHearing(baseCase, "u1", "Adv. Roy")

        repeat(5) { idx ->
            val current = db.caseDao().getCase(cid, "case_single")!!
            repo.addNextHearingForCase(
                caseEntity = current,
                nextDate = "2027-0${idx + 1}-15",
                startTimeMinutes = 630,
                courtName = "Kakdwip Court",
                courtNumber = "A.C.J.M Court",
                judgeName = "Hon. ACJM",
                purpose = "Hearing ${idx + 1}",
                businessRecorded = "Adjourned",
                actorId = "u1",
                actorName = "Adv. Roy",
            )
        }

        val allCases = repo.observeCases(cid).first()
        val allHearings = repo.observeHearingsForCase(cid, "case_single").first()
        assertEquals(1, allCases.size)
        assertEquals(6, allHearings.size)
        assertEquals("2027-05-15", allCases.first().nextHearingDate)

        db.close()
    }

    @Test
    fun `purgeExpiredTasks deletes only past-date tasks and keeps today and future tasks`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AdvocateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = AdvocateRepository(context, db)
        val now = System.currentTimeMillis()
        val cid = "ch_tasks"
        val today = AppDate.today()

        repo.addTask(TaskEntity("t_past", cid, null, "Old Task", today.minusDays(1).toIsoString(), createdAt = now, updatedAt = now))
        repo.addTask(TaskEntity("t_today", cid, null, "Today Task", today.toIsoString(), createdAt = now, updatedAt = now))
        repo.addTask(TaskEntity("t_future", cid, null, "Future Task", today.plusDays(3).toIsoString(), createdAt = now, updatedAt = now))

        val deletedCount = repo.purgeExpiredTasks(cid, today.toIsoString())
        assertEquals(1, deletedCount)

        val remaining = repo.observeTasks(cid).first()
        assertEquals(2, remaining.size)
        assertTrue(remaining.any { it.id == "t_today" })
        assertTrue(remaining.any { it.id == "t_future" })

        db.close()
    }
}
