package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.core.audio.LegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.core.util.AppDate
import com.example.domain.library.CentralActStatus
import com.example.domain.library.CentralActsRepository
import com.example.domain.library.ConstitutionData
import com.example.domain.library.DraftCategory
import com.example.domain.library.DraftFieldKey
import com.example.domain.library.DraftTemplatesData
import com.example.domain.library.LawBooksData
import com.example.ui.screens.library.AdvocateLibraryHubScreen
import com.example.ui.screens.library.CentralActsLibraryScreen
import com.example.ui.screens.library.ConstitutionScreen
import com.example.ui.screens.library.DraftBuilderScreen
import com.example.ui.theme.AdvocateDeskTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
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
    fun `central acts pdf dataset loads all 891 acts with footnotes and trilingual audio`() {
        val context = RuntimeEnvironment.getApplication()
        val acts = CentralActsRepository.loadActs(context)

        assertEquals(891, acts.size)
        assertEquals((1..891).toList(), acts.map { it.sno })
        assertEquals("Aadhaar (Targeted Delivery of Financial and other subsidies, benefits and Services) Act", acts.first().name)
        assertEquals("Works of Defence Act", acts.last().name)

        // PDF struck-down footnote entries
        val imdt = acts.first { it.sno == 358 }
        assertEquals(CentralActStatus.STRUCK_DOWN, imdt.status)
        assertTrue(imdt.footnote.contains("Sarbananda Sonowal"))

        val njac = acts.first { it.sno == 574 }
        assertEquals(CentralActStatus.STRUCK_DOWN, njac.status)
        assertTrue(njac.footnote.contains("16th October, 2015"))

        val ntt = acts.first { it.sno == 583 }
        assertEquals(CentralActStatus.STRUCK_DOWN, ntt.status)
        assertTrue(ntt.footnote.contains("Madras Bar Association"))

        // Trilingual explanations + audio script enabled for BNS (79) and all acts
        val bns = acts.first { it.sno == 79 }
        assertTrue(bns.explanationText(AppLanguage.ENGLISH).contains("IPC"))
        assertTrue(bns.explanationText(AppLanguage.BANGLA).contains("ফৌজদারি"))
        assertTrue(bns.explanationText(AppLanguage.HINDI).contains("दंड"))
        assertTrue(bns.fullAudioScript(AppLanguage.BANGLA).contains("ব্যাখ্যা"))
        assertTrue(bns.fullAudioScript(AppLanguage.HINDI).contains("व्याख्या"))
        assertTrue(bns.hasJudgmentDigest)

        // Search and status filter
        assertTrue(CentralActsRepository.filterActs(acts, query = "Negotiable Instruments").any { it.sno == 588 })
        assertTrue(CentralActsRepository.filterActs(acts, query = "79").any { it.sno == 79 })
        assertEquals(3, CentralActsRepository.filterActs(acts, status = CentralActStatus.STRUCK_DOWN).size)
    }

    @Test
    fun `central acts bookmarks toggle cleanly`() {
        val context = RuntimeEnvironment.getApplication()
        val start = CentralActsRepository.getBookmarks(context)
        if (start.contains(79)) {
            CentralActsRepository.toggleBookmark(context, 79)
        }
        assertTrue(CentralActsRepository.toggleBookmark(context, 79).contains(79))
        assertTrue(CentralActsRepository.getBookmarks(context).contains(79))
        assertTrue(!CentralActsRepository.toggleBookmark(context, 79).contains(79))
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
    fun `library hub renders central acts and remaining 4 sections cleanly`() {
        var openedCentral = false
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
                    onOpenCentralActs = { openedCentral = true },
                    onOpenBooks = { openedBooks = true },
                    onOpenVakalatnama = { openedVak = true },
                    onOpenNotary = { openedNotary = true },
                    onOpenConstitution = { openedConst = true },
                )
            }
        }
        listOf(
            "library_card_central_acts",
            "library_card_books",
            "library_card_vakalatnama",
            "library_card_notary",
            "library_card_constitution",
        ).forEach { tag ->
            composeRule.onNodeWithTag("library_hub_list").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertIsDisplayed().performClick()
        }
        assertTrue(openedCentral && openedBooks && openedVak && openedNotary && openedConst)
    }

    @Test
    fun `central acts screen searches filters opens detail sheet and enables audio`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CentralActsLibraryScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithTag("central_acts_search_input").assertIsDisplayed().performTextInput("Bharatiya Nyaya")
        composeRule.onNodeWithTag("central_acts_list").performScrollToNode(hasTestTag("central_act_card_79"))
        composeRule.onNodeWithTag("central_act_card_79").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("central_act_detail_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("central_act_copy_btn").performScrollTo().assertIsDisplayed()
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
