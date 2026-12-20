package com.example

import com.example.domain.IndiaCourtDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IndiaCourtDirectoryTest {

    @Test
    fun `year dropdown covers 2000 to 2050 inclusive`() {
        assertEquals(51, IndiaCourtDirectory.years.size)
        assertEquals("2000", IndiaCourtDirectory.years.first())
        assertEquals("2050", IndiaCourtDirectory.years.last())
        assertTrue(IndiaCourtDirectory.years.contains("2026"))
        assertFalse(IndiaCourtDirectory.years.contains("1999"))
        assertFalse(IndiaCourtDirectory.years.contains("2051"))
    }

    @Test
    fun `states contain districts and districts contain courts`() {
        assertTrue(IndiaCourtDirectory.states.contains("West Bengal"))
        assertTrue(IndiaCourtDirectory.states.contains("Maharashtra"))
        assertTrue(IndiaCourtDirectory.states.contains("Delhi"))

        val wbDistricts = IndiaCourtDirectory.districtsForState("West Bengal")
        assertTrue(wbDistricts.contains("Kolkata"))
        assertTrue(wbDistricts.contains("South 24 Parganas"))
        assertTrue(wbDistricts.contains(IndiaCourtDirectory.OTHER_OPTION))

        val kolkataCourts = IndiaCourtDirectory.courtsForDistrict("West Bengal", "Kolkata")
        assertTrue(kolkataCourts.any { it.contains("City Civil Court") })
        assertTrue(kolkataCourts.any { it.contains("Calcutta High Court") })
    }

    @Test
    fun `case title composes single and multiple petitioners and respondents`() {
        assertEquals(
            "Amit Roy vs State of WB",
            IndiaCourtDirectory.composeCaseTitle(listOf("Amit Roy"), listOf("State of WB")),
        )
        assertEquals(
            "Amit Roy & Anr. vs State of WB & Ors.",
            IndiaCourtDirectory.composeCaseTitle(
                listOf("Amit Roy", "Suman Roy"),
                listOf("State of WB", "OC Ballygunge", "IO"),
            ),
        )
    }

    @Test
    fun `case reference formats short type number and year`() {
        assertEquals(
            "TS 145/2026",
            IndiaCourtDirectory.formatCaseReference("Title Suit (TS)", "145", "2026"),
        )
        assertEquals(
            "CRR 89/2024",
            IndiaCourtDirectory.formatCaseReference("Criminal Revision (CRR)", "89", "2024"),
        )
    }
}
