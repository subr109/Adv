package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.stringsFor
import com.example.core.util.AppDate
import com.example.domain.AgeCalculator
import com.example.domain.BengaliCalendarEngine
import com.example.domain.CalendarEventType
import com.example.ui.ChamberDashboardData
import com.example.ui.screens.AgeCalculatorScreen
import com.example.ui.screens.BengaliCalendarScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.theme.AdvocateDeskTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CalendarAndAgeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `bengali calendar converts boundary years 1900 to 2100 cleanly`() {
        val d1900 = AppDate(1900, 1, 1)
        val d2026 = AppDate(2026, 4, 15)
        val d2100 = AppDate(2100, 12, 31)

        val b1900 = BengaliCalendarEngine.toBengaliDate(d1900)
        val b2026 = BengaliCalendarEngine.toBengaliDate(d2026)
        val b2100 = BengaliCalendarEngine.toBengaliDate(d2100)

        assertEquals(1306, b1900.year)
        assertTrue(b1900.day in 1..32)

        assertEquals(1433, b2026.year)
        assertEquals(0, b2026.monthIndex) // Boishakh
        assertTrue(b2026.day in 1..3)

        assertEquals(1507, b2100.year)
        assertTrue(b2100.day in 1..32)

        assertEquals("১৪৩৩", BengaliCalendarEngine.toBengaliDigits(1433))
    }

    @Test
    fun `year 2026 contains govt holidays, amavasyas, purnimas, and major festivals`() {
        val events = BengaliCalendarEngine.getEventsForYear(2026).values.flatten()
        val amavasyaCount = events.count { it.type == CalendarEventType.AMAVASYA }
        val purnimaCount = events.count { it.type == CalendarEventType.PURNIMA }

        assertTrue("Expected >= 11 Amavasyas in 2026, got $amavasyaCount", amavasyaCount >= 11)
        assertTrue("Expected >= 11 Purnimas in 2026, got $purnimaCount", purnimaCount >= 11)

        assertTrue(events.any { it.titleEn.contains("Republic Day") && it.type == CalendarEventType.GOVT_HOLIDAY })
        assertTrue(events.any { it.titleEn.contains("Independence Day") && it.type == CalendarEventType.GOVT_HOLIDAY })
        assertTrue(events.any { it.titleEn.contains("Christmas") && it.type == CalendarEventType.GOVT_HOLIDAY })
        assertTrue(events.any { it.titleEn.contains("Good Friday") && it.type == CalendarEventType.GOVT_HOLIDAY })
        assertTrue(events.any { it.titleEn.contains("Pohela Boishakh") })
        assertTrue(events.any { it.titleEn.contains("Durga Puja") })
        assertTrue(events.any { it.titleEn.contains("Kali Puja") })

        val durgaResults = BengaliCalendarEngine.searchEventsInYear(2026, "Durga")
        assertTrue(durgaResults.isNotEmpty())
        val bnSearch = BengaliCalendarEngine.searchEventsInYear(2026, "পূর্ণিমা")
        assertTrue(bnSearch.isNotEmpty())

        val nextAmavasya = BengaliCalendarEngine.findNextEvent(AppDate(2026, 12, 1), CalendarEventType.AMAVASYA)
        assertNotNull(nextAmavasya)
        assertTrue(nextAmavasya!!.date > AppDate(2026, 12, 1))
    }

    @Test
    fun `age calculator computes exact age, leap day, and rejects invalid dates`() {
        assertEquals(AppDate(1990, 8, 15), AgeCalculator.parseFlexibleDate("15/08/1990"))
        assertEquals(AppDate(1990, 8, 15), AgeCalculator.parseFlexibleDate("1990-08-15"))
        assertNull(AgeCalculator.parseFlexibleDate("32/01/2000"))
        assertNull(AgeCalculator.parseFlexibleDate("15/08/1899"))
        assertNull(AgeCalculator.parseFlexibleDate("15/08/2101"))

        val result = AgeCalculator.calculate(AppDate(1990, 8, 15), AppDate(2026, 12, 24))
        assertNotNull(result)
        assertEquals(36, result!!.years)
        assertEquals(4, result.months)
        assertEquals(9, result.days)
        assertEquals(3, result.milestones.size)
        assertTrue(result.milestones.first { it.years == 18 }.isReached)
        assertTrue(result.milestones.first { it.years == 21 }.isReached)
        assertTrue(!result.milestones.first { it.years == 60 }.isReached)

        // Leap day DOB in non-leap year still computes next birthday cleanly
        val leapRes = AgeCalculator.calculate(AppDate(2000, 2, 29), AppDate(2026, 3, 1))
        assertNotNull(leapRes)
        assertEquals(AppDate(2027, 2, 28), leapRes!!.nextBirthdayDate)

        // Future DOB returns null
        assertNull(AgeCalculator.calculate(AppDate(2030, 1, 1), AppDate(2026, 12, 24)))
    }

    @Test
    fun `home screen renders calendar and age calculator cards and fires callbacks`() {
        var openedCalendar = false
        var openedAge = false

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    HomeDashboardScreen(
                        state = ChamberDashboardData(todayIso = "2026-12-24"),
                        onOpenCase = {},
                        onOpenAddCase = {},
                        onOpenQuickNote = {},
                        onOpenScanDoc = {},
                        onOpenAddAppointment = {},
                        onOpenDiary = {},
                        onToggleTask = {},
                        onOpenBengaliCalendar = { openedCalendar = true },
                        onOpenAgeCalculator = { openedAge = true },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("home_bengali_calendar_card").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("home_age_calculator_card").assertIsDisplayed().performClick()
        assertTrue(openedCalendar)
        assertTrue(openedAge)
    }

    @Test
    fun `calendar screen renders dual month header and supports one-tap year jump`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                BengaliCalendarScreen(
                    onBack = {},
                    initialDate = AppDate(2026, 12, 24),
                )
            }
        }

        composeRule.onNodeWithText("December 2026").assertIsDisplayed()
        composeRule.onNodeWithTag("calendar_quick_jump_row")
            .performScrollToNode(hasTestTag("calendar_jump_p10y"))
        composeRule.onNodeWithTag("calendar_jump_p10y").performClick()
        composeRule.onNodeWithText("December 2036").assertIsDisplayed()
        composeRule.onNodeWithTag("calendar_quick_jump_row")
            .performScrollToNode(hasTestTag("calendar_jump_m10y"))
        composeRule.onNodeWithTag("calendar_jump_m10y").performClick()
        composeRule.onNodeWithText("December 2026").assertIsDisplayed()
    }

    @Test
    fun `age calculator screen displays hero result card`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                AgeCalculatorScreen(onBack = {})
            }
        }

        composeRule.onNodeWithTag("age_dob_input").assertIsDisplayed()
        composeRule.onNodeWithTag("age_result_hero").assertIsDisplayed()
        composeRule.onNodeWithText("EXACT AGE").assertIsDisplayed()
    }
}
