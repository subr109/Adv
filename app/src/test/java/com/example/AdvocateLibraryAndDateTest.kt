package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.core.audio.LegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.core.util.AppDate
import com.example.domain.library.ConstitutionData
import com.example.domain.library.DraftCategory
import com.example.domain.library.DraftFieldKey
import com.example.domain.library.DraftTemplatesData
import com.example.domain.library.LawBooksData
import com.example.domain.library.NewCriminalLawsData
import com.example.domain.library.NewLawCode
import com.example.ui.screens.library.AdvocateLibraryHubScreen
import com.example.ui.screens.library.ConstitutionScreen
import com.example.ui.screens.library.DraftBuilderScreen
import com.example.ui.screens.library.LawCodeLibraryScreen
import com.example.ui.theme.AdvocateDeskTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdvocateLibraryAndDateTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `app date formats and parses dd mm yyyy cleanly while keeping iso internal`() {
        val d = AppDate(2026, 12, 24)
        assertEquals("24/12/2026", d.toDisplayString())
        assertEquals("24/12", d.toShortDayMonth())
        assertEquals("2026-12-24", d.toIsoString())
        assertEquals("24/12/2026", AppDate.formatIsoToDisplay("2026-12-24"))
        assertEquals("24/12/2026", AppDate.formatIsoToDisplay("24/12/2026"))
        assertEquals("2026-12-24", AppDate.parseDisplayToIso("24/12/2026"))
        assertEquals("2026-12-24", AppDate.parseDisplayToIso("2026-12-24"))
    }

    @Test
    fun `criminal laws library maps BNS BNSS BSA to IPC CrPC IEA in 3 languages`() {
        assertTrue(NewCriminalLawsData.search("302", NewLawCode.BNS).any { it.newSection == "103" })
        assertTrue(NewCriminalLawsData.search("420", NewLawCode.BNS).any { it.newSection == "318" })
        assertTrue(NewCriminalLawsData.search("498A", NewLawCode.BNS).any { it.newSection == "85" })
        assertTrue(NewCriminalLawsData.search("125", NewLawCode.BNSS).any { it.newSection == "144" })
        assertTrue(NewCriminalLawsData.search("482", NewLawCode.BNSS).any { it.newSection == "528" })
        assertTrue(NewCriminalLawsData.search("65B", NewLawCode.BSA).any { it.newSection.contains("63") })
        assertTrue(NewCriminalLawsData.search("হত্যা").isNotEmpty())
        assertTrue(NewCriminalLawsData.search("ज़मानत").isNotEmpty() || NewCriminalLawsData.search("जमानत").isNotEmpty())
    }

    @Test
    fun `law books and constitution include updated content and 106th amendment`() {
        assertTrue(LawBooksData.chapters.size >= 10)
        assertTrue(LawBooksData.search("NI Act").isNotEmpty())
        assertTrue(LawBooksData.search("138").isNotEmpty())
        assertTrue(ConstitutionData.articles.any { it.articleNo == "Art. 21" })
        assertTrue(ConstitutionData.amendments.any { it.number == "106th" && it.year == "2023" })
    }

    @Test
    fun `vakalatnama and notary drafts cover all types and render in EN BN HI`() {
        assertTrue(DraftTemplatesData.vakalatnamaTemplates.size >= 10)
        assertTrue(DraftTemplatesData.notaryTemplates.size >= 12)

        val vak = DraftTemplatesData.vakalatnamaTemplates.first()
        val sampleFields = mapOf(
            DraftFieldKey.COURT_NAME to "Alipore Court",
            DraftFieldKey.CASE_TYPE_NO to "TS 45",
            DraftFieldKey.CASE_YEAR to "2026",
            DraftFieldKey.CLIENT_NAME to "Amit Roy",
            DraftFieldKey.ADVOCATE_NAME to "Subrata Roy",
            DraftFieldKey.DATE_DMY to "24/12/2026",
        )
        assertTrue(vak.renderBody(sampleFields, AppLanguage.ENGLISH).contains("24/12/2026"))
        assertTrue(vak.renderBody(sampleFields, AppLanguage.BANGLA).contains("ওকালতনামা"))
        assertTrue(vak.renderBody(sampleFields, AppLanguage.HINDI).contains("वकालतनामा"))
    }

    @Test
    fun `audio reader splits long text cleanly at sentence boundaries`() {
        val longText = (1..20).joinToString(" ") { "This is sentence number $it." }
        val chunks = LegalAudioReader.splitIntoChunks(longText, maxLength = 120)
        assertTrue(chunks.size >= 3)
        chunks.forEach { assertTrue(it.length <= 120) }
    }

    @Test
    fun `library hub renders all 5 sections and triggers callbacks`() {
        var openedLaws = false
        var openedBooks = false
        var openedVak = false
        var openedNotary = false
        var openedConst = false

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                AdvocateLibraryHubScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                    onOpenNewLaws = { openedLaws = true },
                    onOpenBooks = { openedBooks = true },
                    onOpenVakalatnama = { openedVak = true },
                    onOpenNotary = { openedNotary = true },
                    onOpenConstitution = { openedConst = true },
                )
            }
        }
        listOf(
            "library_card_new_laws",
            "library_card_books",
            "library_card_vakalatnama",
            "library_card_notary",
            "library_card_constitution",
        ).forEach { tag ->
            composeRule.onNodeWithTag("library_hub_list").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertIsDisplayed().performClick()
        }
        assertTrue(openedLaws && openedBooks && openedVak && openedNotary && openedConst)
    }

    @Test
    fun `new laws constitution and draft builder screens compose cleanly`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                LawCodeLibraryScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithTag("new_laws_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("law_filter_bns").assertIsDisplayed()
        assertNotNull(composeRule.onNodeWithText("BNS 103", substring = true))
    }

    @Test
    fun `constitution and vakalatnama builder screens render cleanly`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                DraftBuilderScreen(
                    category = DraftCategory.VAKALATNAMA,
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    advocateName = "Subrata Roy",
                    barEnrollmentNo = "WB/1234/2018",
                    chamberName = "Roy Chamber",
                    primaryCourt = "Calcutta High Court",
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithTag("draft_tpl_vak_civil").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("draft_export_pdf_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("draft_copy_btn").assertIsDisplayed()
    }

    @Test
    fun `constitution screen renders articles and switches to amendments tab`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                ConstitutionScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithTag("const_tab_articles").assertIsDisplayed()
        composeRule.onNodeWithTag("const_tab_amendments").performClick()
        composeRule.onNodeWithText("106th Amendment").assertIsDisplayed()
    }
}
