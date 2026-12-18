package com.example

import com.example.data.local.entity.HearingEntity
import com.example.domain.ClashDetector
import com.example.domain.CnrValidationResult
import com.example.domain.CnrValidator
import com.example.domain.EcourtsWebViewCourtProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CnrAndClashUnitTest {

    @Test
    fun `valid 16-char CNR passes and parses components`() {
        val result = CnrValidator.validate("wbcc-01-004512-2024")
        assertTrue(result is CnrValidationResult.Valid)
        val parsed = (result as CnrValidationResult.Valid).parsed
        assertEquals("WBCC010045122024", parsed.normalized)
        assertEquals("WB", parsed.stateCode)
        assertEquals("CC", parsed.establishmentCode)
        assertEquals("01", parsed.courtCode)
        assertEquals("004512", parsed.serialNumber)
        assertEquals(2024, parsed.year)
    }

    @Test
    fun `invalid CNR length or pattern fails cleanly`() {
        assertTrue(CnrValidator.validate("WBCC012024") is CnrValidationResult.Invalid)
        assertTrue(CnrValidator.validate("12CC010045122024") is CnrValidationResult.Invalid)
        assertTrue(CnrValidator.validate("WBCC010045121890") is CnrValidationResult.Invalid)
    }

    @Test
    fun `clash detector flags overlapping hearings in different courts`() {
        val now = 1000L
        val h1 = HearingEntity(
            id = "1",
            chamberId = "c1",
            caseId = "case1",
            hearingDate = "2026-12-18",
            startTimeMinutes = 630, // 10:30
            durationMinutes = 60,
            courtName = "City Civil Court",
            createdAt = now,
            updatedAt = now,
        )
        val h2 = HearingEntity(
            id = "2",
            chamberId = "c1",
            caseId = "case2",
            hearingDate = "2026-12-18",
            startTimeMinutes = 660, // 11:00
            durationMinutes = 45,
            courtName = "Calcutta High Court",
            createdAt = now,
            updatedAt = now,
        )
        val h3SameCourt = HearingEntity(
            id = "3",
            chamberId = "c1",
            caseId = "case3",
            hearingDate = "2026-12-18",
            startTimeMinutes = 645,
            durationMinutes = 30,
            courtName = "City Civil Court",
            createdAt = now,
            updatedAt = now,
        )
        val appointment = HearingEntity(
            id = "4",
            chamberId = "c1",
            caseId = null,
            hearingDate = "2026-12-18",
            startTimeMinutes = 645,
            durationMinutes = 30,
            courtName = "Chamber",
            isPersonalAppointment = true,
            appointmentTitle = "Client meet",
            createdAt = now,
            updatedAt = now,
        )

        val clashes = ClashDetector.detectClashes(listOf(h1, h2, h3SameCourt, appointment))
        assertEquals(2, clashes.size)
        assertTrue(clashes.all { it.isTimeOverlap })
    }

    @Test
    fun `clash detector marks non-overlapping different courts as non-time-overlap`() {
        val now = 1000L
        val morning = HearingEntity("1", "c1", "a", "2026-12-19", 600, 30, "Court A", createdAt = now, updatedAt = now)
        val afternoon = HearingEntity("2", "c1", "b", "2026-12-19", 840, 30, "Court B", createdAt = now, updatedAt = now)
        val clashes = ClashDetector.detectClashes(listOf(morning, afternoon))
        assertEquals(1, clashes.size)
        assertFalse(clashes.first().isTimeOverlap)
    }

    @Test
    fun `ecourts page text extractor parses key case fields`() {
        val sampleJson = """
            {
              "title": "eCourts Services",
              "text": "Case Type: Title Suit\nFiling Date: 14-03-2024\nFirst Hearing Date: 22-04-2024\nNext Hearing Date: 2026-12-20\nCase Stage: Evidence\nCourt Number and Judge: Bench IV - Sri R. K. Basu\nUnder Act(s): Specific Relief Act\nCase Status: Case Pending\nPetitioner and Advocate: Subrata Chatterjee\nRespondent and Advocate: Dipankar Ghosh"
            }
        """.trimIndent()
        val parsed = EcourtsWebViewCourtProvider.parseExtractedPageText("WBCC010045122024", sampleJson)
        assertNotNull(parsed)
        assertEquals("Title Suit", parsed!!.caseType)
        assertEquals("Evidence", parsed.stage)
        assertEquals("2024-03-14", parsed.filingDate)
        assertEquals("2026-12-20", parsed.nextHearingDate)
        assertEquals(2, parsed.parties.size)
        assertTrue(EcourtsWebViewCourtProvider.buildPrefillCnrJs("wbcc010045122024").contains("WBCC010045122024"))
    }
}
