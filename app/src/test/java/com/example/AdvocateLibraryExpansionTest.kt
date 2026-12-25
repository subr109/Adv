package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.core.i18n.AppLanguage
import com.example.domain.library.CompareActsRepository
import com.example.domain.library.ComparePairId
import com.example.domain.library.DraftCategory
import com.example.domain.library.RepealedActsData
import com.example.domain.library.StateActsData
import com.example.domain.library.SupremeCourtRulesData
import com.example.ui.screens.library.AdvocateLibraryHubScreen
import com.example.ui.screens.library.CompareActsDetailScreen
import com.example.ui.screens.library.CompareActsScreen
import com.example.ui.screens.library.DraftBuilderScreen
import com.example.ui.screens.library.RepealedActsScreen
import com.example.ui.screens.library.StateActsScreen
import com.example.ui.screens.library.SupremeCourtRulesScreen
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
class AdvocateLibraryExpansionTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `hub removes bns and ipc cards and shows four new reference cards`() {
        var compareClicked = false
        var scRulesClicked = false
        var stateClicked = false
        var repealedClicked = false

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                AdvocateLibraryHubScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                    onOpenCentralActs = {},
                    onOpenCompareActs = { compareClicked = true },
                    onOpenScRules = { scRulesClicked = true },
                    onOpenStateActs = { stateClicked = true },
                    onOpenRepealedActs = { repealedClicked = true },
                    onOpenBooks = {},
                    onOpenVakalatnama = {},
                    onOpenNotary = {},
                    onOpenConstitution = {},
                )
            }
        }

        // Removed cards #3 and #4 must NOT exist on hub
        composeRule.onNodeWithTag("library_card_bns_reference").assertDoesNotExist()
        composeRule.onNodeWithTag("library_card_ipc_reference").assertDoesNotExist()

        // All 4 new cards exist and fire callbacks
        composeRule.onNodeWithTag("library_hub_list").performScrollToNode(hasTestTag("library_card_compare_acts"))
        composeRule.onNodeWithTag("library_card_compare_acts").assertIsDisplayed().performClick()
        assertTrue(compareClicked)

        composeRule.onNodeWithTag("library_hub_list").performScrollToNode(hasTestTag("library_card_sc_rules"))
        composeRule.onNodeWithTag("library_card_sc_rules").assertIsDisplayed().performClick()
        assertTrue(scRulesClicked)

        composeRule.onNodeWithTag("library_hub_list").performScrollToNode(hasTestTag("library_card_state_acts"))
        composeRule.onNodeWithTag("library_card_state_acts").assertIsDisplayed().performClick()
        assertTrue(stateClicked)

        composeRule.onNodeWithTag("library_hub_list").performScrollToNode(hasTestTag("library_card_repealed_acts"))
        composeRule.onNodeWithTag("library_card_repealed_acts").assertIsDisplayed().performClick()
        assertTrue(repealedClicked)
    }

    @Test
    fun `compare acts loads all three pairs and maps ipc 302 to bns 103`() {
        val context = RuntimeEnvironment.getApplication()
        val ipcBns = CompareActsRepository.loadEntries(context, ComparePairId.IPC_BNS)
        val crpcBnss = CompareActsRepository.loadEntries(context, ComparePairId.CRPC_BNSS)
        val ieaBsa = CompareActsRepository.loadEntries(context, ComparePairId.IEA_BSA)

        assertTrue(ipcBns.size >= 358)
        assertTrue(crpcBnss.size >= 530)
        assertTrue(ieaBsa.size >= 170)
        assertTrue(ipcBns.any { it.oldSection.contains("302") && it.newSection == "103" })

        var selected: ComparePairId? = null
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompareActsScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                    onSelectPair = { selected = it },
                )
            }
        }
        composeRule.onNodeWithTag("compare_pair_card_ipc_bns").assertIsDisplayed().performClick()
        assertEquals(ComparePairId.IPC_BNS, selected)
        composeRule.onNodeWithTag("compare_pair_card_crpc_bnss").assertIsDisplayed()
        composeRule.onNodeWithTag("compare_pair_card_iea_bsa").assertIsDisplayed()
    }

    @Test
    fun `compare detail screen filters by section number`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompareActsDetailScreen(
                    pairId = ComparePairId.IPC_BNS,
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onOpenFullAct = {},
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithTag("compare_search_input").assertIsDisplayed().performTextInput("302")
        composeRule.onNodeWithTag("compare_detail_list").performScrollToNode(hasTestTag("compare_entry_ipc_bns_b103"))
        composeRule.onNodeWithTag("compare_entry_ipc_bns_b103").assertIsDisplayed()
    }

    @Test
    fun `supreme court rules has exact 9 chapters and 97 entries`() {
        assertEquals(9, SupremeCourtRulesData.chapters.size)
        assertEquals(97, SupremeCourtRulesData.entries.size)

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                SupremeCourtRulesScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithTag("sc_rules_read_start_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("sc_rules_act_detail_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("sc_rules_list").performScrollToNode(hasTestTag("sc_chapter_9"))
        composeRule.onNodeWithTag("sc_chapter_9").assertIsDisplayed()
    }

    @Test
    fun `state acts renders states uts municipal and historical`() {
        assertTrue(StateActsData.jurisdictions.any { it.id == "wb" && it.totalActsCount == 630 })
        assertTrue(StateActsData.jurisdictions.any { it.id == "dl" && it.totalActsCount == 252 })
        assertTrue(StateActsData.jurisdictions.any { it.id == "bbmp" })
        assertTrue(StateActsData.jurisdictions.any { it.id == "mb" })

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                StateActsScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithTag("state_acts_search_input").assertIsDisplayed().performTextInput("West Bengal")
        composeRule.onNodeWithTag("state_acts_list").performScrollToNode(hasTestTag("state_card_wb"))
        composeRule.onNodeWithTag("state_card_wb").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("state_acts_detail_list").assertIsDisplayed()
    }

    @Test
    fun `repealed acts searches farm and arms acts`() {
        assertTrue(RepealedActsData.entries.size >= 40)
        assertTrue(RepealedActsData.entries.any { it.title.contains("Farmers") && it.repealedBy.contains("40 of 2021") })

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                RepealedActsScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithTag("repealed_acts_search_input").assertIsDisplayed().performTextInput("Arms")
        composeRule.onNodeWithTag("repealed_acts_list").performScrollToNode(hasTestTag("repealed_card_rep_2019_48"))
        composeRule.onNodeWithTag("repealed_card_rep_2019_48").assertIsDisplayed()
    }

    @Test
    fun `draft builder provides ready to use editable draft text with save and reset`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                DraftBuilderScreen(
                    category = DraftCategory.VAKALATNAMA,
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    advocateName = "Adv. Subrata Roy",
                    barEnrollmentNo = "WB/101/2015",
                    chamberName = "High Court Chamber",
                    primaryCourt = "High Court at Calcutta",
                    onBack = {},
                )
            }
        }
        composeRule.onNodeWithTag("draft_tpl_vak_civil").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("draft_mode_direct_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("draft_save_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("draft_reset_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("draft_editor_list").performScrollToNode(hasTestTag("draft_editable_body_input"))
        composeRule.onNodeWithTag("draft_editable_body_input").assertIsDisplayed()
        composeRule.onNodeWithTag("draft_editable_body_input").performTextClearance()
        composeRule.onNodeWithTag("draft_editable_body_input").performTextInput("Custom edited Vakalatnama text")
        composeRule.onNodeWithTag("draft_editor_list").performScrollToNode(hasTestTag("draft_save_reset_row"))
        composeRule.onNodeWithTag("draft_save_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("draft_reset_btn").assertIsDisplayed().performClick()
    }
}
