package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.core.i18n.AppLanguage
import com.example.domain.library.IpcReferenceRepository
import com.example.domain.library.IpcSectionFlag
import com.example.ui.screens.library.AdvocateLibraryHubScreen
import com.example.ui.screens.library.IpcReferenceScreen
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
class IpcReferenceLibraryTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `ipc dataset loads all 26 chapters 575 entries and 12 state amendments`() {
        val context = RuntimeEnvironment.getApplication()
        val dataset = IpcReferenceRepository.loadDataset(context)

        assertEquals(26, dataset.chapters.size)
        assertEquals(575, dataset.sections.size)
        assertEquals(12, dataset.stateAmendments.size)
        assertEquals("06/10/1860", dataset.assentDate)
        assertEquals("01/07/2024", dataset.replacedByDate)

        // Every integer section 1..511 exists with no duplicates
        val keys = dataset.sections.map { it.section }.toSet()
        assertEquals(575, keys.size)
        for (n in 1..511) {
            assertTrue("Missing IPC section $n", keys.contains(n.toString()))
        }

        // Every entry has non-empty EN, BN, HI briefs and titles
        dataset.sections.forEach { sec ->
            assertTrue("Title blank for IPC ${sec.section}", sec.title.isNotBlank())
            assertTrue("EN blank for IPC ${sec.section}", sec.briefEn.isNotBlank())
            assertTrue("BN blank for IPC ${sec.section}", sec.briefBn.isNotBlank())
            assertTrue("HI blank for IPC ${sec.section}", sec.briefHi.isNotBlank())
        }

        // Verify key BNS 2023 cross-references
        val sec302 = dataset.sections.first { it.section == "302" }
        assertTrue(sec302.bns.contains("103"))
        val sec420 = dataset.sections.first { it.section == "420" }
        assertTrue(sec420.bns.contains("318"))
        val sec498A = dataset.sections.first { it.section == "498A" }
        assertTrue(sec498A.bns.contains("85"))

        // Verify judicial note flags and repealed flags exist
        assertTrue(dataset.sections.first { it.section == "124A" }.flags.contains(IpcSectionFlag.JUDICIAL_NOTE))
        assertTrue(dataset.sections.first { it.section == "377" }.flags.contains(IpcSectionFlag.JUDICIAL_NOTE))
        assertTrue(dataset.sections.first { it.section == "497" }.flags.contains(IpcSectionFlag.JUDICIAL_NOTE))
        assertTrue(dataset.sections.first { it.section == "15" }.flags.contains(IpcSectionFlag.REPEALED))
        assertTrue(dataset.sections.first { it.section == "13" }.flags.contains(IpcSectionFlag.OMITTED))
    }

    @Test
    fun `ipc search matches section numbers lettered sections bns and multilingual keywords`() {
        val context = RuntimeEnvironment.getApplication()
        val dataset = IpcReferenceRepository.loadDataset(context)

        assertTrue(IpcReferenceRepository.filterSections(dataset, query = "302").any { it.section == "302" })
        assertTrue(IpcReferenceRepository.filterSections(dataset, query = "498A").any { it.section == "498A" })
        assertTrue(IpcReferenceRepository.filterSections(dataset, query = "376DB").any { it.section == "376DB" })
        assertTrue(IpcReferenceRepository.filterSections(dataset, query = "171-I").any { it.section == "171-I" })
        assertTrue(IpcReferenceRepository.filterSections(dataset, query = "BNS 103").any { it.section == "302" })
        assertTrue(IpcReferenceRepository.filterSections(dataset, query = "খুন").any { it.section == "302" })
        assertTrue(IpcReferenceRepository.filterSections(dataset, query = "हत्या").any { it.section == "302" })
    }

    @Test
    fun `ipc bookmarks toggle cleanly`() {
        val context = RuntimeEnvironment.getApplication()
        if (IpcReferenceRepository.getBookmarks(context).contains("498A")) {
            IpcReferenceRepository.toggleBookmark(context, "498A")
        }
        assertTrue(IpcReferenceRepository.toggleBookmark(context, "498A").contains("498A"))
        assertTrue(IpcReferenceRepository.getBookmarks(context).contains("498A"))
        assertFalse(IpcReferenceRepository.toggleBookmark(context, "498A").contains("498A"))
    }

    @Test
    fun `ipc opens via popular acts screen after hub card removal`() {
        var openedIpc = false
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                com.example.ui.screens.library.PopularActsScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                    onSelectAct = { if (it.id == "ipc_1860") openedIpc = true },
                    onOpenCentralActs = {},
                )
            }
        }
        composeRule.onNodeWithTag("popular_acts_list").performScrollToNode(hasTestTag("popular_act_card_ipc"))
        composeRule.onNodeWithTag("popular_act_card_ipc").assertIsDisplayed().performClick()
        assertTrue(openedIpc)
    }

    @Test
    fun `ipc screen switches tabs searches 302 and opens detail sheet`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                IpcReferenceScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithTag("ipc_info_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("ipc_tab_state_amend").performClick()
        composeRule.onNodeWithTag("ipc_state_amend_list").assertIsDisplayed()
        composeRule.onNodeWithTag("ipc_tab_chapters").performClick()
        composeRule.onNodeWithTag("ipc_chapters_list").assertIsDisplayed()

        composeRule.onNodeWithTag("ipc_tab_sections").performClick()
        composeRule.onNodeWithTag("ipc_search_input").assertIsDisplayed().performTextInput("302")
        composeRule.onNodeWithTag("ipc_sections_list").performScrollToNode(hasTestTag("ipc_sec_card_302"))
        composeRule.onNodeWithTag("ipc_sec_card_302").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("ipc_sec_detail_sheet").assertIsDisplayed()
    }
}
