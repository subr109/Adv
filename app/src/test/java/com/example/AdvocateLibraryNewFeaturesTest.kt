package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.core.i18n.AppLanguage
import com.example.domain.library.CourtFeeState
import com.example.domain.library.CourtFeeSuitType
import com.example.domain.library.CourtFeesCalculator
import com.example.domain.library.LawBooksData
import com.example.domain.library.LegalDraftsCatalog
import com.example.ui.screens.library.AdvocateLibraryHubScreen
import com.example.ui.screens.library.CourtFeesCalculatorScreen
import com.example.ui.screens.library.LawBooksScreen
import com.example.ui.screens.library.LegalDraftsCatalogScreen
import com.example.ui.theme.AdvocateDeskTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdvocateLibraryNewFeaturesTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `legal drafts catalog provides over 15000 unique editable drafts in three languages`() {
        assertTrue(LegalDraftsCatalog.totalDraftCount >= 15_000)
        val (_, allTotal) = LegalDraftsCatalog.queryDrafts(limit = 1)
        assertEquals(LegalDraftsCatalog.totalDraftCount, allTotal)
        assertEquals(22_200, allTotal)

        val (bailPage, bailTotal) = LegalDraftsCatalog.queryDrafts(
            query = "Bail",
            domainId = "all",
            forumId = "all",
            modeId = "all",
            offset = 0,
            limit = 20,
        )
        assertTrue(bailTotal > 0)
        assertTrue(bailPage.isNotEmpty())

        val (niPage, niTotal) = LegalDraftsCatalog.queryDrafts(
            query = "138",
            domainId = "all",
            forumId = "all",
            modeId = "all",
            offset = 0,
            limit = 20,
        )
        assertTrue(niTotal > 0)
        val sample = niPage.first()

        val enBody = LegalDraftsCatalog.generateEditableBody(
            ref = sample,
            language = AppLanguage.ENGLISH,
            advocateName = "Adv. A. Sen",
            barEnrollmentNo = "WB/123/2020",
            chamberName = "Sen Law Chambers",
            primaryCourt = "Calcutta High Court",
        )
        val bnBody = LegalDraftsCatalog.generateEditableBody(
            ref = sample,
            language = AppLanguage.BANGLA,
            advocateName = "Adv. A. Sen",
            barEnrollmentNo = "WB/123/2020",
            chamberName = "Sen Law Chambers",
            primaryCourt = "Calcutta High Court",
        )
        val hiBody = LegalDraftsCatalog.generateEditableBody(
            ref = sample,
            language = AppLanguage.HINDI,
            advocateName = "Adv. A. Sen",
            barEnrollmentNo = "WB/123/2020",
            chamberName = "Sen Law Chambers",
            primaryCourt = "Calcutta High Court",
        )
        assertTrue(enBody.contains("Adv. A. Sen"))
        assertTrue(enBody.contains("WB/123/2020"))
        assertTrue(bnBody.isNotBlank() && bnBody != enBody)
        assertTrue(hiBody.isNotBlank() && hiBody != enBody)
    }

    @Test
    fun `court fees calculator enforces wb cap cpa 2019 slabs and lok adalat refund`() {
        val wbHigh = CourtFeesCalculator.calculate(
            state = CourtFeeState.WEST_BENGAL,
            suitType = CourtFeeSuitType.MONEY_RECOVERY,
            rawValuation = 1_00_00_000L,
        )
        assertEquals(50_000L, wbHigh.estimatedFee)
        assertEquals(50_000L, wbHigh.lokAdalatRefund)

        val cpaFree = CourtFeesCalculator.calculate(
            state = CourtFeeState.CENTRAL_1870,
            suitType = CourtFeeSuitType.CONSUMER_CPA,
            rawValuation = 5_00_000L,
        )
        assertEquals(0L, cpaFree.estimatedFee)
        assertEquals(0L, cpaFree.lokAdalatRefund)

        val cpa30L = CourtFeesCalculator.calculate(
            state = CourtFeeState.MAHARASHTRA,
            suitType = CourtFeeSuitType.CONSUMER_CPA,
            rawValuation = 30_00_000L,
        )
        assertEquals(1_000L, cpa30L.estimatedFee)
        assertEquals(11, CourtFeeState.entries.size)
        assertTrue(CourtFeesCalculator.fixedSchedule.size >= 14)
    }

    @Test
    fun `advocate helping books contain 50 chapters with english and bengali content`() {
        assertEquals(50, LawBooksData.chapters.size)
        val ids = LawBooksData.chapters.map { it.id }.toSet()
        assertEquals(50, ids.size)

        LawBooksData.chapters.forEach { chapter ->
            assertTrue("Missing EN title for ${chapter.id}", chapter.bookTitle.en.isNotBlank())
            assertTrue("Missing BN title for ${chapter.id}", chapter.bookTitle.bn.isNotBlank())
            assertTrue("Missing EN keyPoints for ${chapter.id}", chapter.keyPoints.en.isNotBlank())
            assertTrue("Missing BN keyPoints for ${chapter.id}", chapter.keyPoints.bn.isNotBlank())
            assertTrue("Missing EN body for ${chapter.id}", chapter.body.en.isNotBlank())
            assertTrue("Missing BN body for ${chapter.id}", chapter.body.bn.isNotBlank())
        }
    }

    @Test
    fun `hub shows drafts catalog court fees calculator and 50 books cards`() {
        var draftsClicked = false
        var feesClicked = false
        var booksClicked = false

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                AdvocateLibraryHubScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                    onOpenCentralActs = {},
                    onOpenDraftsCatalog = { draftsClicked = true },
                    onOpenCourtFeesCalculator = { feesClicked = true },
                    onOpenBooks = { booksClicked = true },
                    onOpenVakalatnama = {},
                    onOpenNotary = {},
                    onOpenConstitution = {},
                )
            }
        }

        composeRule.onNodeWithTag("library_hub_list").performScrollToNode(hasTestTag("library_card_drafts_catalog"))
        composeRule.onNodeWithTag("library_card_drafts_catalog").assertIsDisplayed().performClick()
        assertTrue(draftsClicked)

        composeRule.onNodeWithTag("library_hub_list").performScrollToNode(hasTestTag("library_card_court_fees"))
        composeRule.onNodeWithTag("library_card_court_fees").assertIsDisplayed().performClick()
        assertTrue(feesClicked)

        composeRule.onNodeWithTag("library_hub_list").performScrollToNode(hasTestTag("library_card_books"))
        composeRule.onNodeWithTag("library_card_books").assertIsDisplayed().performClick()
        assertTrue(booksClicked)
    }

    @Test
    fun `legal drafts catalog screen searches opens edits saves and resets draft`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                LegalDraftsCatalogScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    advocateName = "Adv. Test Lawyer",
                    barEnrollmentNo = "WB/999/2021",
                    chamberName = "Test Chamber",
                    primaryCourt = "District Court",
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithTag("catalog_drafts_search_input").performTextInput("Bail")
        val firstBail = LegalDraftsCatalog.queryDrafts(
            query = "Bail",
            domainId = "all",
            forumId = "all",
            modeId = "all",
            offset = 0,
            limit = 5,
        ).first.first()

        composeRule.onNodeWithTag("catalog_drafts_list").performScrollToNode(hasTestTag("catalog_draft_card_${firstBail.id}"))
        composeRule.onNodeWithTag("catalog_draft_card_${firstBail.id}").performClick()

        composeRule.onNodeWithTag("catalog_draft_editor_list").performScrollToNode(hasTestTag("catalog_draft_editable_input"))
        composeRule.onNodeWithTag("catalog_draft_editable_input").performTextInput("\nADDED CUSTOM CLAUSE")

        composeRule.onNodeWithTag("catalog_draft_editor_list").performScrollToNode(hasTestTag("catalog_draft_save_reset_row"))
        composeRule.onNodeWithTag("catalog_draft_save_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("catalog_draft_reset_btn").assertIsDisplayed().performClick()
    }

    @Test
    fun `court fees screen updates valuation and searches fixed fee schedule`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CourtFeesCalculatorScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithTag("cf_valuation_input").performTextClearance()
        composeRule.onNodeWithTag("cf_valuation_input").performTextInput("10000000")
        composeRule.onNodeWithTag("cf_estimated_fee_text").assertIsDisplayed()

        composeRule.onNodeWithTag("cf_list").performScrollToNode(hasTestTag("cf_mode_schedule"))
        composeRule.onNodeWithTag("cf_mode_schedule").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cf_list").performScrollToNode(hasTestTag("cf_schedule_search_input"))
        composeRule.onNodeWithTag("cf_schedule_search_input").performTextInput("Vakalatnama")
        composeRule.onNodeWithTag("cf_list").performScrollToNode(hasTestTag("cf_fix_fix_vak"))
        composeRule.onNodeWithTag("cf_fix_fix_vak").assertIsDisplayed()
    }

    @Test
    fun `law books screen shows 50 books in english and bengali`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.BANGLA) {
                LawBooksScreen(
                    language = AppLanguage.BANGLA,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("50 / 50 Books • বাংলা & English • Audio").assertIsDisplayed()
        composeRule.onNodeWithTag("books_list").assertIsDisplayed()
    }
}
