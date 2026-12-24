package com.example

import com.example.domain.IndiaCourtDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IndiaCourtDirectoryTest {

    @Test
    fun `year dropdown covers 2000 to 2100 inclusive`() {
        assertEquals(101, IndiaCourtDirectory.years.size)
        assertEquals("2000", IndiaCourtDirectory.years.first())
        assertEquals("2100", IndiaCourtDirectory.years.last())
        assertTrue(IndiaCourtDirectory.years.contains("2026"))
        assertTrue(IndiaCourtDirectory.years.contains("2050"))
        assertTrue(IndiaCourtDirectory.years.contains("2100"))
        assertFalse(IndiaCourtDirectory.years.contains("1999"))
        assertFalse(IndiaCourtDirectory.years.contains("2101"))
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

    @Test
    fun `kakdwip court returns requested courtroom and bench options`() {
        val south24Courts = IndiaCourtDirectory.courtsForDistrict("West Bengal", "South 24 Parganas")
        assertTrue(south24Courts.contains(IndiaCourtDirectory.KAKDWIP_COURT_NAME))

        val options = IndiaCourtDirectory.courtroomOptionsForCourt("Kakdwip Court")
        assertEquals(
            listOf(
                "A.C.J.M Court",
                "J.M Court",
                "A.D.J -1 Court",
                "A.D.J -2 Court",
                "Civil Judge (Jr. Division)",
                "A.C.J.M- Cum Civil Judge (Sr. Division)",
                "S.D.M Court",
                IndiaCourtDirectory.OTHER_OPTION,
            ),
            options,
        )
        assertTrue(IndiaCourtDirectory.courtroomOptionsForCourt("Alipore District & Sessions Judge Court").isEmpty())
    }
}
