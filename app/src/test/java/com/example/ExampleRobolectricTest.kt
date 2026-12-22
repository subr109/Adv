package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AdvocateDatabase
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.ChamberEntity
import com.example.data.preferences.AppSettingsState
import com.example.data.repository.AdvocateRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun `fresh launch shows clean Login with Google screen with no restore button or OTP form`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("login_with_google_btn").assertIsDisplayed()
        composeRule.onNodeWithText("Sign up with Google").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("onboarding_google_drive_restore_btn").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("onboarding_otp_input").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("send_otp_button").fetchSemanticsNodes().isEmpty())

        // Language chips switch cleanly on Login screen
        composeRule.onNodeWithTag("login_lang_bn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("login_lang_en").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `version update detection requires re-login while preserving state`() {
        val fresh = AppSettingsState()
        assertTrue(fresh.requiresLogin(currentVersionCode = 1))
        assertFalse(fresh.isUpdateReLogin(currentVersionCode = 1))

        val loggedInV1 = AppSettingsState(
            onboardingCompleted = true,
            lastLoggedInVersionCode = 1,
            isLoggedOut = false,
            googleAccountEmail = "advocate@example.com",
        )
        assertFalse(loggedInV1.requiresLogin(currentVersionCode = 1))
        assertFalse(loggedInV1.isUpdateReLogin(currentVersionCode = 1))

        // After app update to version 2 -> prompts login with update banner
        assertTrue(loggedInV1.requiresLogin(currentVersionCode = 2))
        assertTrue(loggedInV1.isUpdateReLogin(currentVersionCode = 2))

        // After manual logout on same version -> prompts normal login
        val loggedOutV1 = loggedInV1.copy(isLoggedOut = true)
        assertTrue(loggedOutV1.requiresLogin(currentVersionCode = 1))
        assertFalse(loggedOutV1.isUpdateReLogin(currentVersionCode = 1))
    }

    @Test
    fun `auto client sync deduplicates mobile and unlimited next hearings preserve history`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AdvocateDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = AdvocateRepository(context, db)
        val now = System.currentTimeMillis()
        val cid = "ch_sync"
        db.chamberDao().upsertChamber(ChamberEntity(cid, "Sync Chamber", "High Court", createdAt = now, updatedAt = now))

        val clientId1 = repo.resolveOrSyncClientForCase(
            chamberId = cid,
            requestedClientId = null,
            suggestedName = "Ramesh Das",
            primaryMobile = "+91 9830012345",
            secondaryMobile = "9830099999",
            actorId = "u1",
            actorName = "Adv. Sen",
        )
        val clientId2 = repo.resolveOrSyncClientForCase(
            chamberId = cid,
            requestedClientId = null,
            suggestedName = "Ramesh Das",
            primaryMobile = "9830012345",
            secondaryMobile = "",
            actorId = "u1",
            actorName = "Adv. Sen",
        )
        assertEquals(clientId1, clientId2)
        val clients = db.clientDao().observeClients(cid).first()
        assertEquals(1, clients.size)
        assertTrue(clients.first().notes.contains("9830099999"))

        val initialCase = CaseEntity(
            id = "case_1",
            chamberId = cid,
            clientId = clientId1,
            cnr = "",
            caseTitle = "Ramesh Das vs State",
            caseType = "Bail",
            caseNumber = "101",
            caseYear = "2026",
            courtName = "City Sessions Court",
            primaryMobile = "+91 9830012345",
            nextHearingDate = "2026-12-20",
            stage = "Appearance",
            createdAt = now,
            updatedAt = now,
        )
        repo.upsertCaseWithAutoHearing(
            caseEntity = initialCase,
            actorId = "u1",
            actorName = "Adv. Sen",
            petitioners = listOf("Ramesh Das"),
            respondents = listOf("State"),
        )

        val editedCase = initialCase.copy(
            caseTitle = "Ramesh Das & Anr vs State",
            stage = "Arguments",
            updatedAt = now + 100,
        )
        repo.upsertCaseWithAutoHearing(
            caseEntity = editedCase,
            actorId = "u1",
            actorName = "Adv. Sen",
            petitioners = listOf("Ramesh Das", "Suresh Das"),
            respondents = listOf("State"),
        )
        val reloadedAfterEdit = db.caseDao().observeCase(cid, "case_1").first()
        assertEquals("Ramesh Das & Anr vs State", reloadedAfterEdit?.caseTitle)
        assertEquals(now, reloadedAfterEdit?.createdAt)
        val partiesAfterEdit = db.caseDao().observeParties(cid, "case_1").first()
        assertEquals(3, partiesAfterEdit.size)

        repo.addNextHearingForCase(
            caseEntity = reloadedAfterEdit!!,
            nextDate = "2027-01-05",
            startTimeMinutes = 630,
            courtName = "City Sessions Court",
            courtNumber = "4",
            judgeName = "Hon. Judge A",
            purpose = "Evidence",
            businessRecorded = "Case diary submitted, adjourned.",
            actorId = "u1",
            actorName = "Adv. Sen",
        )
        val afterFirstAdj = db.caseDao().observeCase(cid, "case_1").first()!!
        assertEquals("2027-01-05", afterFirstAdj.nextHearingDate)
        assertEquals("Evidence", afterFirstAdj.stage)

        repo.addNextHearingForCase(
            caseEntity = afterFirstAdj,
            nextDate = "2027-01-22",
            startTimeMinutes = 690,
            courtName = "City Sessions Court",
            courtNumber = "4",
            judgeName = "Hon. Judge A",
            purpose = "Orders",
            businessRecorded = "Arguments heard in full.",
            actorId = "u1",
            actorName = "Adv. Sen",
        )
        val afterSecondAdj = db.caseDao().observeCase(cid, "case_1").first()!!
        assertEquals("2027-01-22", afterSecondAdj.nextHearingDate)
        assertEquals("Orders", afterSecondAdj.stage)

        val history = db.hearingDao().observeHearingsForCase(cid, "case_1").first()
        assertEquals(3, history.size)
        val dec20 = history.first { it.hearingDate == "2026-12-20" }
        val jan05 = history.first { it.hearingDate == "2027-01-05" }
        assertEquals("2027-01-05", dec20.nextDateSet)
        assertEquals("Case diary submitted, adjourned.", dec20.businessRecorded)
        assertEquals("2027-01-22", jan05.nextDateSet)
        assertEquals("Arguments heard in full.", jan05.businessRecorded)

        db.close()
    }
}
