package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AdvocateDatabase
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.ChamberEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AdvocateDesk", appName)
    }

    @Test
    fun `multi-tenant chamber isolation and soft delete work in Room`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AdvocateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val now = System.currentTimeMillis()
        db.chamberDao().upsertChamber(ChamberEntity("ch_a", "Chamber A", "High Court", createdAt = now, updatedAt = now))
        db.chamberDao().upsertChamber(ChamberEntity("ch_b", "Chamber B", "District Court", createdAt = now, updatedAt = now))

        db.caseDao().upsertCase(
            CaseEntity(
                id = "c_a1",
                chamberId = "ch_a",
                cnr = "WBCC010000012025",
                caseTitle = "Alpha vs Beta",
                caseType = "CS",
                courtName = "Calcutta HC",
                createdAt = now,
                updatedAt = now,
            )
        )
        db.caseDao().upsertCase(
            CaseEntity(
                id = "c_b1",
                chamberId = "ch_b",
                cnr = "DLHC010000022025",
                caseTitle = "Gamma vs Delta",
                caseType = "WP",
                courtName = "Delhi HC",
                createdAt = now,
                updatedAt = now,
            )
        )

        val casesA = db.caseDao().observeCases("ch_a").first()
        val casesB = db.caseDao().observeCases("ch_b").first()
        assertEquals(1, casesA.size)
        assertEquals("Alpha vs Beta", casesA.first().caseTitle)
        assertEquals(1, casesB.size)
        assertEquals("Gamma vs Delta", casesB.first().caseTitle)

        db.caseDao().softDeleteCase("ch_a", "c_a1", now + 10)
        val casesAAfterDelete = db.caseDao().observeCases("ch_a").first()
        assertTrue(casesAAfterDelete.isEmpty())
        db.close()
    }

    @Test
    fun `fresh onboarding has zero demo data and switches tabs and language`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_name_input").performScrollTo().performTextInput("Adv. Test")
        composeRule.onNodeWithTag("dpdp_consent_checkbox").performScrollTo().performClick()
        composeRule.onNodeWithTag("complete_onboarding_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("nav_cases").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(composeRule.onAllNodesWithTag("clash_alert_banner").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("nav_cases").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_case_fab").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lang_bn").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `add case screen removes CNR and supports multiple petitioners and respondents`() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("onboarding_name_input").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("nav_cases").fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithTag("nav_cases").fetchSemanticsNodes().isEmpty()) {
            runCatching {
                composeRule.onNodeWithTag("onboarding_name_input").performScrollTo().performTextInput("Adv. Roy")
                composeRule.onNodeWithTag("dpdp_consent_checkbox").performScrollTo().performClick()
                composeRule.onNodeWithTag("complete_onboarding_button").performScrollTo().performClick()
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("nav_cases").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_cases").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_case_fab").performClick()
        composeRule.waitForIdle()

        // CNR input and fetch controls are gone
        assertTrue(composeRule.onAllNodesWithTag("cnr_input_field").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("fetch_ecourts_webview_btn").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("fetch_third_party_btn").fetchSemanticsNodes().isEmpty())

        // Dynamic petitioner and respondent buttons work
        composeRule.onNodeWithTag("petitioner_input_0").performScrollTo().performTextInput("Petitioner One")
        composeRule.onNodeWithTag("add_petitioner_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("petitioner_input_1").performScrollTo().performTextInput("Petitioner Two")

        composeRule.onNodeWithTag("respondent_input_0").performScrollTo().performTextInput("Respondent One")
        composeRule.onNodeWithTag("add_respondent_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("respondent_input_1").performScrollTo().performTextInput("Respondent Two")

        // New dropdowns and fields exist
        composeRule.onNodeWithTag("state_dropdown").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("district_dropdown").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("court_dropdown").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("police_case_number_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("case_type_dropdown").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("case_number_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("case_year_dropdown").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("permanent_mobile_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("secondary_mobile_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("add_case_pdfs_btn").performScrollTo().assertIsDisplayed()
    }
}
