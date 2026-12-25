package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.core.i18n.AppLanguage
import com.example.domain.library.BnsReferenceRepository
import com.example.domain.library.BnsSectionFlag
import com.example.ui.screens.library.AdvocateLibraryHubScreen
import com.example.ui.screens.library.BnsReferenceScreen
import com.example.ui.theme.AdvocateDeskTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BnsReferenceLibraryTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `bns dataset loads all 358 sections across 20 chapters with trilingual content`() {
        val context = RuntimeEnvironment.getApplication()
        val dataset = BnsReferenceRepository.loadDataset(context)

        assertEquals(358, dataset.sections.size)
        assertEquals((1..358).toList(), dataset.sections.map { it.section })
        assertEquals(20, dataset.chapters.size)
        assertEquals(29, dataset.ipcMappings.size)
        assertEquals(4, dataset.references.size)
        assertEquals("01/07/2024", dataset.effectiveDate)
        assertEquals("25/12/2023", dataset.assentDate)

        // Every section has non-empty EN, BN, HI briefs and titles
        dataset.sections.forEach { sec ->
            assertTrue("Title blank for S.${sec.section}", sec.title.isNotBlank())
            assertTrue("EN blank for S.${sec.section}", sec.briefEn.isNotBlank())
            assertTrue("BN blank for S.${sec.section}", sec.briefBn.isNotBlank())
            assertTrue("HI blank for S.${sec.section}", sec.briefHi.isNotBlank())
        }

        // Section 106(2) On Hold warning
        val sec106 = dataset.sections.first { it.section == 106 }
        assertTrue(sec106.flags.contains(BnsSectionFlag.ON_HOLD))
        assertTrue(sec106.note.contains("S.O. 850(E)"))

        // Community service sections referenced on PDF page 3
        listOf(4, 202, 209, 226, 303, 355, 356).forEach { sNo ->
            val sec = dataset.sections.first { it.section == sNo }
            assertTrue("Expected COMMUNITY_SERVICE on S.$sNo", sec.flags.contains(BnsSectionFlag.COMMUNITY_SERVICE))
        }

        // Key newly introduced sections referenced in PDF
        listOf(69, 103, 111, 112, 113, 152, 304).forEach { sNo ->
            val sec = dataset.sections.first { it.section == sNo }
            assertTrue("Expected NEW flag on S.$sNo", sec.flags.contains(BnsSectionFlag.NEW))
        }

        // Range note explicitly clarifies 358 vs 380
        assertTrue(dataset.rangeNote(AppLanguage.ENGLISH).contains("358"))
        assertTrue(dataset.rangeNote(AppLanguage.BANGLA).contains("৩৫৮"))
    }

    @Test
    fun `bns search matches ipc numbers section numbers and multilingual keywords`() {
        val context = RuntimeEnvironment.getApplication()
        val dataset = BnsReferenceRepository.loadDataset(context)

        assertTrue(BnsReferenceRepository.filterSections(dataset, query = "302").any { it.section == 103 })
        assertTrue(BnsReferenceRepository.filterSections(dataset, query = "420").any { it.section == 318 })
        assertTrue(BnsReferenceRepository.filterSections(dataset, query = "498").any { it.section == 85 })
        assertTrue(BnsReferenceRepository.filterSections(dataset, query = "106").any { it.section == 106 })
        assertTrue(BnsReferenceRepository.filterSections(dataset, query = "ছিনতাই").any { it.section == 304 })
        assertTrue(BnsReferenceRepository.filterSections(dataset, query = "झपटमारी").any { it.section == 304 })
        assertTrue(BnsReferenceRepository.filterSections(dataset, query = "380").none { it.section == 380 })
    }

    @Test
    fun `bns bookmarks toggle cleanly`() {
        val context = RuntimeEnvironment.getApplication()
        if (BnsReferenceRepository.getBookmarks(context).contains(103)) {
            BnsReferenceRepository.toggleBookmark(context, 103)
        }
        assertTrue(BnsReferenceRepository.toggleBookmark(context, 103).contains(103))
        assertTrue(BnsReferenceRepository.getBookmarks(context).contains(103))
        assertFalse(BnsReferenceRepository.toggleBookmark(context, 103).contains(103))
    }

    @Test
    fun `bns opens via popular acts screen after hub card removal`() {
        var openedBns = false
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                com.example.ui.screens.library.PopularActsScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                    onSelectAct = { if (it.id == "bns_2023") openedBns = true },
                    onOpenCentralActs = {},
                )
            }
        }
        composeRule.onNodeWithTag("popular_acts_list").performScrollToNode(hasTestTag("popular_act_card_bns"))
        composeRule.onNodeWithTag("popular_act_card_bns").assertIsDisplayed().performClick()
        assertTrue(openedBns)
    }

    @Test
    fun `bns screen searches 106 opens detail sheet and switches tabs`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                BnsReferenceScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithTag("bns_range_info_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("bns_tab_mapping").performClick()
        composeRule.onNodeWithTag("bns_mapping_list").assertIsDisplayed()
        composeRule.onNodeWithTag("bns_tab_sources").performClick()
        composeRule.onNodeWithTag("bns_sources_list").assertIsDisplayed()

        // Switch back to Sections tab, search 106, and open detail sheet
        composeRule.onNodeWithTag("bns_tab_sections").performClick()
        composeRule.onNodeWithTag("bns_search_input").assertIsDisplayed().performTextInput("106")
        composeRule.onNodeWithTag("bns_sections_list").performScrollToNode(hasTestTag("bns_sec_card_106"))
        composeRule.onNodeWithTag("bns_sec_card_106").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("bns_sec_detail_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("bns_sec_copy_btn").performScrollTo().assertIsDisplayed()
    }
}
