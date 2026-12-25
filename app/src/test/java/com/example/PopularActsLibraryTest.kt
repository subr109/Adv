package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.core.i18n.AppLanguage
import com.example.domain.library.BnsReferenceRepository
import com.example.domain.library.IpcReferenceRepository
import com.example.domain.library.PopularActMeta
import com.example.domain.library.PopularActRouteType
import com.example.domain.library.PopularActsCatalog
import com.example.domain.library.PopularActsRepository
import com.example.ui.screens.library.AdvocateLibraryHubScreen
import com.example.ui.screens.library.PopularActReaderScreen
import com.example.ui.screens.library.PopularActsScreen
import com.example.ui.theme.AdvocateDeskTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PopularActsLibraryTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `catalog contains all 13 popular acts in screenshot order`() {
        val codes = PopularActsCatalog.acts.map { it.code }
        assertEquals(
            listOf("BNSS", "BNS", "BSA", "CPC", "CrPC", "IEA", "IPC", "NDPS", "PMLA", "POCSO", "RTI", "SC/ST", "UAPA"),
            codes,
        )
        assertEquals(PopularActRouteType.BNS, PopularActsCatalog.findByCode("BNS")?.routeType)
        assertEquals(PopularActRouteType.IPC, PopularActsCatalog.findByCode("IPC")?.routeType)
        assertEquals(3488, PopularActsCatalog.totalEntriesAcrossAllActs)
    }

    @Test
    fun `all 13 datasets load completely with mandatory trilingual explanations and references`() {
        val context = RuntimeEnvironment.getApplication()

        PopularActsCatalog.acts.forEach { meta ->
            when (meta.routeType) {
                PopularActRouteType.BNS -> {
                    val bns = BnsReferenceRepository.loadDataset(context)
                    assertEquals(meta.sectionCount, bns.sections.size)
                }
                PopularActRouteType.IPC -> {
                    val ipc = IpcReferenceRepository.loadDataset(context)
                    assertEquals(meta.sectionCount, ipc.sections.size)
                }
                PopularActRouteType.GENERIC -> {
                    val ds = PopularActsRepository.loadDataset(context, meta.id)
                    assertNotNull("Failed to load ${meta.id}", ds)
                    requireNotNull(ds)
                    assertEquals("Count mismatch for ${meta.code}", meta.sectionCount, ds.sections.size)
                    val chapterCodes = ds.chapters.map { it.code }.toSet()
                    val seen = mutableSetOf<String>()
                    ds.sections.forEach { sec ->
                        assertTrue("${meta.code} duplicate section ${sec.section}", seen.add(sec.section))
                        assertTrue("${meta.code} ${sec.section} invalid chapter ${sec.chapter}", chapterCodes.contains(sec.chapter))
                        assertTrue("${meta.code} ${sec.section} blank title", sec.title.isNotBlank())
                        assertTrue("${meta.code} ${sec.section} blank EN", sec.en.isNotBlank())
                        assertTrue("${meta.code} ${sec.section} blank BN", sec.bn.isNotBlank())
                        assertTrue("${meta.code} ${sec.section} blank HI", sec.hi.isNotBlank())
                        assertTrue("${meta.code} ${sec.section} blank reference", sec.reference.isNotBlank())
                    }
                }
            }
        }
    }

    @Test
    fun `search finds key sections across all 11 generic popular acts`() {
        val context = RuntimeEnvironment.getApplication()
        val checks = listOf(
            "bnss_2023" to "173",
            "bnss_2023" to "482",
            "bsa_2023" to "63",
            "cpc_1908" to "151",
            "cpc_1908" to "O.39 R.1",
            "crpc_1973" to "41A",
            "crpc_1973" to "438",
            "iea_1872" to "65B",
            "ndps_1985" to "50",
            "pmla_2002" to "45",
            "pocso_2012" to "19",
            "rti_2005" to "8",
            "scst_1989" to "18",
            "uapa_1967" to "43D",
        )
        checks.forEach { (actId, query) ->
            val ds = requireNotNull(PopularActsRepository.loadDataset(context, actId))
            val results = PopularActsRepository.filterSections(ds, query)
            assertTrue("Expected $actId to match $query", results.any { it.section.equals(query, ignoreCase = true) })
        }
    }

    @Test
    fun `popular act bookmarks toggle and persist per act`() {
        val context = RuntimeEnvironment.getApplication()
        val actId = "bsa_2023"
        if (PopularActsRepository.getBookmarks(context, actId).contains("63")) {
            PopularActsRepository.toggleBookmark(context, actId, "63")
        }
        assertTrue(PopularActsRepository.toggleBookmark(context, actId, "63").contains("63"))
        assertTrue(PopularActsRepository.getBookmarks(context, actId).contains("63"))
        assertFalse(PopularActsRepository.toggleBookmark(context, actId, "63").contains("63"))
    }

    @Test
    fun `hub card opens popular acts callback`() {
        var openedPopular = false
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                AdvocateLibraryHubScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                    onOpenPopularActs = { openedPopular = true },
                    onOpenCentralActs = {},
                    onOpenBooks = {},
                    onOpenVakalatnama = {},
                    onOpenNotary = {},
                    onOpenConstitution = {},
                )
            }
        }
        composeRule.onNodeWithTag("library_hub_list").performScrollToNode(hasTestTag("library_card_popular_acts"))
        composeRule.onNodeWithTag("library_card_popular_acts").assertIsDisplayed().performClick()
        assertTrue(openedPopular)
    }

    @Test
    fun `popular acts screen displays all 13 cards and triggers search more acts`() {
        var selected: PopularActMeta? = null
        var openedMore = false
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                PopularActsScreen(
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                    onSelectAct = { selected = it },
                    onOpenCentralActs = { openedMore = true },
                )
            }
        }

        PopularActsCatalog.acts.forEach { meta ->
            val tag = "popular_act_card_${meta.code.lowercase().replace("/", "")}"
            composeRule.onNodeWithTag("popular_acts_list").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).assertIsDisplayed()
        }

        composeRule.onNodeWithTag("popular_acts_search_more_btn").assertIsDisplayed().performClick()
        assertTrue(openedMore)

        composeRule.onNodeWithTag("popular_acts_list").performScrollToNode(hasTestTag("popular_acts_search_input"))
        composeRule.onNodeWithTag("popular_acts_search_input").performTextInput("POCSO")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("popular_act_card_pocso").assertIsDisplayed().performClick()
        assertEquals("POCSO", selected?.code)
    }

    @Test
    fun `popular act reader searches bsa 63 and opens mandatory reference sheet`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                PopularActReaderScreen(
                    actId = "bsa_2023",
                    language = AppLanguage.ENGLISH,
                    onLanguageChange = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithTag("popular_tab_chapters").performClick()
        composeRule.onNodeWithTag("popular_chapters_list").assertIsDisplayed()
        composeRule.onNodeWithTag("popular_tab_sections").performClick()

        composeRule.onNodeWithTag("popular_sec_search_input").assertIsDisplayed().performTextInput("63")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("popular_sections_list").performScrollToNode(hasTestTag("popular_sec_card_63"))
        composeRule.onNodeWithTag("popular_sec_card_63").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("popular_sec_detail_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("popular_sec_reference_card").assertIsDisplayed()
    }
}
