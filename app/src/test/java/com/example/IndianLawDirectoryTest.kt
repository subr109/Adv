package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.domain.library.IndianLawDirectoryRepository
import com.example.ui.screens.library.IndianLawDirectoryScreen
import com.example.ui.theme.AdvocateDeskTheme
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
class IndianLawDirectoryTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `loads bundled directory json across all four acts with bilingual content`() {
        val entries = IndianLawDirectoryRepository.loadEntries(context)
        assertTrue("Expected at least 13 bundled entries, got ${entries.size}", entries.size >= 13)

        val actCodes = entries.map { it.actCode }.toSet()
        assertTrue(actCodes.containsAll(setOf("BNS", "BNSS", "BSA", "CONSTITUTION")))

        entries.forEach { entry ->
            assertTrue("Missing English title for ${entry.id}", entry.title.en.isNotBlank())
            assertTrue("Missing Bengali title for ${entry.id}", entry.title.bn.isNotBlank())
            assertTrue("Missing exact legal text for ${entry.id}", entry.exactText.en.isNotBlank())
            assertTrue("Missing simple explanation for ${entry.id}", entry.simpleExplanation.en.isNotBlank())
        }
    }

    @Test
    fun `smart search and filters match section numbers old ipc keywords and punishments`() {
        val entries = IndianLawDirectoryRepository.loadEntries(context)

        assertTrue(IndianLawDirectoryRepository.filterEntries(entries, query = "BNS 103").any { it.id == "bns_103" })
        assertTrue(IndianLawDirectoryRepository.filterEntries(entries, query = "IPC 302").any { it.id == "bns_103" })
        assertTrue(IndianLawDirectoryRepository.filterEntries(entries, query = "Article 21").any { it.id == "const_21" && it.actCode == "CONSTITUTION" })
        assertTrue(IndianLawDirectoryRepository.filterEntries(entries, query = "theft").any { it.id == "bns_303" })
        assertTrue(IndianLawDirectoryRepository.filterEntries(entries, query = "চুরি").any { it.id == "bns_303" })
        assertTrue(IndianLawDirectoryRepository.filterEntries(entries, query = "cyber").isNotEmpty())

        val communityService = IndianLawDirectoryRepository.filterEntries(
            entries,
            punishmentFilter = "Community Service",
        )
        assertTrue(communityService.any { it.id == "bns_303" })

        val bailable = IndianLawDirectoryRepository.filterEntries(
            entries,
            statusFilter = "Bailable",
        )
        assertTrue(bailable.isNotEmpty())
        assertTrue(bailable.all { it.status.bailable.equals("Bailable", ignoreCase = true) })
    }

    @Test
    fun `bulk json import validates merges and persists custom entries`() {
        val sampleArrayJson = """
            [
              {
                "id": "bns_309_test",
                "actCode": "BNS",
                "actName": { "en": "Bharatiya Nyaya Sanhita, 2023", "bn": "ভারতীয় ন্যায় সংহিতা, ২০২৩" },
                "chapter": { "en": "Chapter XVII", "bn": "অধ্যায় ১৭" },
                "number": "309",
                "kind": "Section",
                "category": "Property Offenses",
                "title": { "en": "Robbery", "bn": "ডাকাতি" },
                "exactText": { "en": "In all robbery there is either theft or extortion.", "bn": "সকল ডাকাতিতেই চুরি বা বলপূর্বক আদায় থাকে।" },
                "simpleExplanation": { "en": "Robbery is aggravated theft or extortion.", "bn": "ভয় দেখিয়ে বা আঘাত করে চুরি করা হলো ডাকাতি।" },
                "punishment": { "types": ["Imprisonment", "Fine"], "summary": { "en": "Up to 10 yrs RI + Fine", "bn": "১০ বছর পর্যন্ত সশ্রম কারাদণ্ড + জরিমানা" } },
                "status": { "bailable": "Non-Bailable", "cognizable": "Cognizable", "triableBy": "Magistrate FC" },
                "oldMapping": { "act": "IPC 1860", "section": "390 / 392", "note": { "en": "Replaces IPC 390/392", "bn": "IPC 390/392 প্রতিস্থাপন" } },
                "keywords": ["robbery", "ডাকাতি"]
              }
            ]
        """.trimIndent()

        val result = IndianLawDirectoryRepository.importJsonFromText(context, sampleArrayJson)
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull())

        val reloaded = IndianLawDirectoryRepository.loadEntries(context)
        assertTrue(reloaded.any { it.id == "bns_309_test" && it.oldMapping.section == "390 / 392" })

        val badResult = IndianLawDirectoryRepository.importJsonFromText(context, "{ not valid json")
        assertTrue(badResult.isFailure)
    }

    @Test
    fun `bookmark toggle persists offline and filters saved sections`() {
        val entries = IndianLawDirectoryRepository.loadEntries(context)
        val initial = IndianLawDirectoryRepository.getBookmarks(context)
        assertFalse(initial.contains("bns_103"))

        val afterAdd = IndianLawDirectoryRepository.toggleBookmark(context, "bns_103")
        assertTrue(afterAdd.contains("bns_103"))
        assertTrue(IndianLawDirectoryRepository.getBookmarks(context).contains("bns_103"))

        val savedOnly = IndianLawDirectoryRepository.filterEntries(
            entries = entries,
            bookmarkedOnly = true,
            bookmarks = IndianLawDirectoryRepository.getBookmarks(context),
        )
        assertEquals(1, savedOnly.size)
        assertEquals("bns_103", savedOnly.first().id)

        val afterRemove = IndianLawDirectoryRepository.toggleBookmark(context, "bns_103")
        assertFalse(afterRemove.contains("bns_103"))
    }

    @Test
    fun `directory screen supports bilingual toggle bengali search and detail sheet`() {
        var darkToggled = false
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false) {
                IndianLawDirectoryScreen(
                    isDarkMode = false,
                    onToggleDarkMode = { darkToggled = true },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Indian Law Directory").assertIsDisplayed()
        composeRule.onNodeWithTag("directory_theme_toggle_btn").performClick()
        assertTrue(darkToggled)

        composeRule.onNodeWithTag("directory_search_input").performTextInput("চুরি")
        composeRule.onNodeWithTag("directory_entry_bns_303").assertIsDisplayed()
        composeRule.onNodeWithTag("directory_entry_bns_303").performClick()

        composeRule.onNodeWithTag("directory_detail_bookmark_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("directory_detail_copy_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("directory_detail_share_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("directory_detail_pdf_btn").assertIsDisplayed()
    }
}
