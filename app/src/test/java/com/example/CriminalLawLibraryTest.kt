package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.CriminalLawCsvParser
import com.example.data.repository.CriminalLawRepository
import com.example.domain.library.CriminalLawSearchEngine
import com.example.domain.library.CriminalLawSearchFilter
import com.example.domain.library.CriminalLawSubsection
import com.example.domain.library.LegalSectionRecord
import com.example.ui.screens.library.criminal.CriminalLawHubScreen
import com.example.ui.theme.AdvocateDeskTheme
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
class CriminalLawLibraryTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `all six Indian criminal law acts load with verified statutory ranges`() {
        val dataset = CriminalLawRepository.loadDataset(context)
        assertEquals(6, dataset.acts.size)
        val byId = dataset.acts.associateBy { it.id }

        assertEquals(358, byId["bns_2023"]?.totalSections)
        assertEquals(531, byId["bnss_2023"]?.totalSections)
        assertEquals(170, byId["bsa_2023"]?.totalSections)
        assertEquals(511, byId["ipc_1860"]?.totalSections)
        assertEquals(484, byId["crpc_1973"]?.totalSections)
        assertEquals(167, byId["iea_1872"]?.totalSections)

        dataset.acts.forEach { act ->
            assertTrue(act.indiaCodeUrl.startsWith("https://www.indiacode.nic.in"))
        }
    }

    @Test
    fun `mappings support many_to_one and newly_introduced and judgments distinguish law era`() {
        val dataset = CriminalLawRepository.loadDataset(context)
        assertTrue(dataset.mappings.any { it.relationCardinality == "many_to_one" && it.newSectionNumber == "303" })
        assertTrue(dataset.mappings.any { it.relationCardinality == "many_to_one" && it.newSectionNumber == "35" })
        assertTrue(dataset.mappings.any { it.changeType == "newly_introduced" && it.newSectionNumber == "111" })

        val judgments = CriminalLawSearchEngine.filterJudgments(dataset, query = "", eraFilter = "old_law")
        assertTrue(judgments.isNotEmpty())
        assertTrue(judgments.all { it.lawEra == "old_law" })
        assertTrue(judgments.any { it.caseName.contains("Bachan Singh") && it.relatedSectionIds.contains("bns_103") })
    }

    @Test
    fun `bilingual search and filters match section numbers bengali keywords and punishments`() {
        val dataset = CriminalLawRepository.loadDataset(context)

        val murderHits = CriminalLawSearchEngine.filterSections(dataset, CriminalLawSearchFilter(query = "IPC 302"))
        assertTrue(murderHits.any { it.id == "bns_103" })

        val theftBn = CriminalLawSearchEngine.filterSections(dataset, CriminalLawSearchFilter(query = "চুরি"))
        assertTrue(theftBn.any { it.id == "bns_303" })

        val csHits = CriminalLawSearchEngine.filterSections(dataset, CriminalLawSearchFilter(punishmentTag = "Community Service"))
        assertTrue(csHits.any { it.id == "bns_303" })
    }

    @Test
    fun `staged csv import parses quoted rows and tracks progress cleanly`() = runBlocking {
        val csv = """
            ${CriminalLawCsvParser.CSV_TEMPLATE_HEADER}
            bns_318,bns_2023,BNS,bns_ch_17,318,Cheating,প্রতারণা,"Summary pending verbatim import.","Cheating involves dishonest inducement.","প্রতারণার সহজ ব্যাখ্যা।","Up to 3 yrs or fine","Imprisonment;Fine",Cognizable,Non-Bailable,Compoundable,Any Magistrate,"cheating;420",https://www.indiacode.nic.in/,unverified,published
        """.trimIndent()

        val progressCalls = mutableListOf<Pair<Int, Int>>()
        val res = CriminalLawRepository.importCsvStaged(context, csv, "test_batch.csv") { done, total ->
            progressCalls.add(done to total)
        }
        assertTrue(res.isSuccess)
        assertEquals(1, res.getOrNull()?.processedRecords)
        assertTrue(progressCalls.isNotEmpty())

        val reloaded = CriminalLawRepository.loadDataset(context)
        assertTrue(reloaded.sections.any { it.id == "bns_318" })
        assertTrue(reloaded.bengaliExplanations.any { it.sectionId == "bns_318" })
    }

    @Test
    fun `admin upsert records audit log and verification history`() {
        val updated = CriminalLawRepository.upsertSectionAndExplanations(
            context = context,
            section = LegalSectionRecord(
                id = "bns_106_test",
                actId = "bns_2023",
                actCode = "BNS",
                chapterId = "bns_ch_6",
                sectionNumber = "106",
                sectionOrder = 106,
                titleEn = "Causing death by negligence",
                titleBn = "অবহেলায় মৃত্যু ঘটানো",
                bareActText = "Pending verbatim Bare Act import from India Code.",
                verificationStatus = "unverified",
                status = "published",
            ),
            simplifiedEnglish = "Covers negligent death provisions.",
            bengaliExplanation = "অবহেলাজনিত মৃত্যুর বিধান।",
            actorEmail = "sroy22000@gmail.com",
        )
        assertTrue(updated.sections.any { it.id == "bns_106_test" })
        assertTrue(updated.auditLogs.any { it.targetId == "bns_106_test" })
        assertTrue(updated.verificationRecords.any { it.targetId == "bns_106_test" })
    }

    @Test
    fun `criminal law hub opens section 13-tab detail sheet and navigates subsections`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false) {
                CriminalLawHubScreen(
                    initialSubsection = CriminalLawSubsection.BNS_2023,
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Indian Criminal Law Library").assertIsDisplayed()
        composeRule.onNodeWithTag("crim_content_list").performScrollToNode(hasTestTag("crim_sec_bns_103"))
        composeRule.onNodeWithTag("crim_sec_bns_103").assertIsDisplayed()
        composeRule.onNodeWithTag("crim_sec_bns_103").performClick()
        composeRule.onNodeWithTag("crim_detail_tabs").assertIsDisplayed()
        composeRule.onNodeWithTag("crim_detail_copy_btn").assertIsDisplayed()
    }
}
