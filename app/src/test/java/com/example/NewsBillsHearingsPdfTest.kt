package com.example

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.stringsFor
import com.example.core.util.AppDate
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.NotificationChannelType
import com.example.documents.CasePdfExporter
import com.example.domain.bills.BillsCatalogData
import com.example.domain.bills.LiveBillFeedResult
import com.example.domain.bills.LiveBillUpdateItem
import com.example.domain.news.LegalNewsCategory
import com.example.domain.news.LegalNewsFeedResult
import com.example.domain.news.LegalNewsItem
import com.example.domain.news.LegalNewsRepository
import com.example.ui.ChamberDashboardData
import com.example.ui.screens.BillsScreen
import com.example.ui.screens.CasesListScreen
import com.example.ui.screens.DiaryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.ImportantLinksScreen
import com.example.ui.screens.LegalNewsScreen
import com.example.ui.theme.AdvocateDeskTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NewsBillsHearingsPdfTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleClient() = ClientEntity(
        id = "cl_1",
        chamberId = "ch_1",
        fullName = "Ramesh Chatterjee",
        phone = "+919876543210",
        whatsappNumber = "+919876543210",
        email = "ramesh@example.com",
        createdAt = 1L,
        updatedAt = 1L,
    )

    private fun sampleCase(id: String = "cs_1", nextDate: String = "2026-12-28") = CaseEntity(
        id = id,
        chamberId = "ch_1",
        clientId = "cl_1",
        cnr = "WBCC010012342026",
        caseNumber = "142",
        caseYear = "2026",
        state = "West Bengal",
        district = "Kolkata",
        caseTitle = "Chatterjee vs State",
        caseType = "CRM",
        courtName = "Calcutta High Court",
        courtNumber = "Court 12",
        judgeName = "Hon. Justice Roy",
        nextHearingDate = nextDate,
        stage = "Hearing",
        acts = "BNS 318",
        createdAt = 1L,
        updatedAt = 1L,
    )

    @Test
    fun `parseRssXml parses Google News items strips source and decodes entities`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/">
              <channel>
                <item>
                  <title>Supreme Court Upholds Bail &amp; Liberty Norms - LiveLaw</title>
                  <link>https://www.livelaw.in/top-stories/sc-bail-123</link>
                  <pubDate>Fri, 25 Dec 2026 08:00:00 GMT</pubDate>
                  <description><![CDATA[<p>Bench clarified &ldquo;bail is the rule&rdquo;.</p><img src="https://www.livelaw.in/img/sc.jpg"/>]]></description>
                  <source url="https://www.livelaw.in">LiveLaw</source>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val items = LegalNewsRepository.parseRssXml(
            xml = xml,
            defaultSource = "Google News",
            category = LegalNewsCategory.SUPREME_COURT,
        )

        assertEquals(1, items.size)
        val item = items.first()
        assertEquals("Supreme Court Upholds Bail & Liberty Norms", item.title)
        assertEquals("LiveLaw", item.source)
        assertEquals("https://www.livelaw.in/top-stories/sc-bail-123", item.link)
        assertEquals("https://www.livelaw.in/img/sc.jpg", item.imageUrl)
        assertFalse(item.summary.contains("<p>"))
    }

    @Test
    fun `formatRelativeTime produces concise labels`() {
        val now = 10_000_000L
        assertEquals("Just now", LegalNewsRepository.formatRelativeTime(now - 30_000L, now))
        assertEquals("5 min ago", LegalNewsRepository.formatRelativeTime(now - 5 * 60_000L, now))
        assertEquals("3 hrs ago", LegalNewsRepository.formatRelativeTime(now - 3 * 3_600_000L, now))
    }

    @Test
    fun `BillsCatalogData covers last 10 years 2016 to 2025 and 31 A to Z states`() {
        val years = BillsCatalogData.parliamentBillsLast10Years.map { it.year }.toSet()
        for (year in 2016..2025) {
            assertTrue("Missing Parliament bills for year $year", years.contains(year))
        }
        val states = BillsCatalogData.stateBillsDirectory
        assertEquals(31, states.size)
        assertEquals("Andhra Pradesh", states.first().name)
        assertEquals("West Bengal", states.last().name)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `CasePdfExporter copyPdfToUri copies bytes and writes under exports directory`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val client = sampleClient()
        val c1 = sampleCase("cs_1", "2026-12-28")
        val c2 = sampleCase("cs_2", "2026-12-30").copy(caseTitle = "Das vs Union", caseNumber = "205")
        val h1 = HearingEntity(
            id = "h_1",
            chamberId = "ch_1",
            caseId = "cs_1",
            hearingDate = "2026-12-28",
            courtName = "Calcutta High Court",
            purpose = "Final Hearing",
            createdAt = 1L,
            updatedAt = 1L,
        )

        val exportsDir = java.io.File(context.cacheDir, "exports").apply { mkdirs() }
        val srcPdf = java.io.File(exportsDir, "sample.pdf").apply {
            writeBytes("%PDF-1.4\n%%EOF\n".toByteArray(Charsets.US_ASCII))
        }
        val destPdf = java.io.File(context.cacheDir, "copied.pdf")
        val copied = CasePdfExporter.copyPdfToUri(
            context = context,
            pdfFile = srcPdf,
            targetUri = android.net.Uri.fromFile(destPdf),
        )
        assertTrue(copied)
        assertEquals("%PDF-1.4\n%%EOF\n", destPdf.readText(Charsets.US_ASCII))

        // On Robolectric JVM without native libpdfium, android.graphics.pdf.PdfDocument reports "document is closed!".
        // When running with real native PdfDocument support, assert both single & bulk PDFs render non-empty %PDF files.
        val singleResult = runCatching {
            CasePdfExporter.buildSingleCasePdf(
                context = context,
                caseEntity = c1,
                client = client,
                parties = emptyList(),
                hearings = listOf(h1),
                orders = emptyList(),
                notes = emptyList(),
                advocateName = "Subrata Roy",
                chamberName = "Roy Chambers",
            )
        }
        val err = singleResult.exceptionOrNull()
        if (err == null) {
            val singleFile = singleResult.getOrThrow()
            assertTrue(singleFile.exists() && singleFile.length() > 500L)
            assertEquals("exports", singleFile.parentFile?.name)
            assertEquals("%PDF", singleFile.readBytes().take(4).toByteArray().toString(Charsets.US_ASCII))

            val allFile = CasePdfExporter.buildAllCasesPdf(
                context = context,
                cases = listOf(c1, c2),
                clients = listOf(client),
                hearings = listOf(h1),
                advocateName = "Subrata Roy",
                chamberName = "Roy Chambers",
            )
            assertTrue(allFile.exists() && allFile.length() > 500L)
            assertEquals("%PDF", allFile.readBytes().take(4).toByteArray().toString(Charsets.US_ASCII))
        } else {
            assertTrue(
                "Unexpected error from CasePdfExporter: ${err.message}",
                err is IllegalStateException && err.message?.contains("closed") == true,
            )
        }
    }

    @Test
    fun `HomeDashboardScreen does not show todays or next hearings section`() {
        val today = AppDate.today().toIsoString()
        val cs = sampleCase("cs_1", today)
        val h = HearingEntity(
            id = "h_1",
            chamberId = "ch_1",
            caseId = "cs_1",
            hearingDate = today,
            courtName = "Calcutta High Court",
            purpose = "Argument",
            createdAt = 1L,
            updatedAt = 1L,
        )
        val data = ChamberDashboardData(
            cases = listOf(cs),
            clients = listOf(sampleClient()),
            hearings = listOf(h),
            todayIso = today,
        )

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    HomeDashboardScreen(
                        state = data,
                        onOpenCase = {},
                        onOpenAddCase = {},
                        onOpenQuickNote = {},
                        onOpenScanDoc = {},
                        onOpenAddAppointment = {},
                        onOpenDiary = {},
                        onToggleTask = {},
                        onAddTask = { _, _ -> },
                        onOpenBengaliCalendar = {},
                        onOpenAgeCalculator = {},
                        onOpenLibrary = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        // Hearing cards/lists must NOT be rendered on Home page (moved to Hearings tab).
        assertTrue(composeRule.onAllNodesWithText("No hearings today").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Next Hearings").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Argument").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `CasesListScreen exposes export all and per-case PDF buttons`() {
        var singleExported: String? = null
        var allExported = false
        val cs = sampleCase("cs_42")

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    CasesListScreen(
                        cases = listOf(cs),
                        clients = listOf(sampleClient()),
                        onOpenCase = {},
                        onOpenAddCase = {},
                        onExportCasePdf = { singleExported = it.id },
                        onExportAllCasesPdf = { allExported = true },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("export_all_cases_pdf_btn").assertIsDisplayed().performClick()
        assertTrue(allExported)

        composeRule.onNodeWithTag("case_card_pdf_cs_42").assertIsDisplayed().performClick()
        assertEquals("cs_42", singleExported)
    }

    @Test
    fun `DiaryScreen month dot moves from old date to new nextHearingDate`() {
        val today = AppDate.today()
        val oldDate = today.copy(dayOfMonth = 5).toIsoString()
        val newDate = today.copy(dayOfMonth = 20).toIsoString()
        val cs = sampleCase("cs_1", nextDate = newDate)
        val staleOldHearing = HearingEntity(
            id = "h_old",
            chamberId = "ch_1",
            caseId = "cs_1",
            hearingDate = oldDate,
            courtName = "Calcutta High Court",
            purpose = "Old Date",
            businessRecorded = "",
            createdAt = 1L,
            updatedAt = 1L,
        )
        val activeNewHearing = HearingEntity(
            id = "h_new",
            chamberId = "ch_1",
            caseId = "cs_1",
            hearingDate = newDate,
            courtName = "Calcutta High Court",
            purpose = "New Date",
            businessRecorded = "",
            createdAt = 2L,
            updatedAt = 2L,
        )

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    DiaryScreen(
                        hearings = listOf(staleOldHearing, activeNewHearing),
                        cases = listOf(cs),
                        clashes = emptyList(),
                        defaultEscalationChannel = NotificationChannelType.PUSH,
                        onOpenCase = {},
                        onAddAppointment = { _, _, _, _, _ -> },
                        onAddHearingNote = { _, _, _, _, _ -> },
                        onScheduleReminders = { _, _, _ -> },
                    )
                }
            }
        }
        composeRule.onNodeWithTag("diary_mode_month").performClick()
        composeRule.waitForIdle()

        assertTrue(
            "Old hearing date must not retain calendar dot after nextHearingDate moved",
            composeRule.onAllNodesWithTag("diary_dot_$oldDate", useUnmergedTree = true).fetchSemanticsNodes().isEmpty(),
        )
        assertTrue(
            "New hearing date must show calendar dot",
            composeRule.onAllNodesWithTag("diary_dot_$newDate", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
        )
    }

    @Test
    fun `LegalNewsScreen renders category chips and fetched articles`() {
        var linksClicked = false
        val stubResult = LegalNewsFeedResult(
            items = listOf(
                LegalNewsItem(
                    id = "n_1",
                    title = "Calcutta HC Clarifies Anticipatory Bail Scope",
                    link = "https://www.livelaw.in/example",
                    source = "LiveLaw",
                    summary = "Important order on BNS bail procedure.",
                    publishedAtMillis = System.currentTimeMillis() - 60_000L,
                    publishedLabel = "1 min ago",
                    category = LegalNewsCategory.LATEST,
                )
            ),
            fetchedAtMillis = System.currentTimeMillis(),
        )

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    LegalNewsScreen(
                        onOpenImportantLinks = { linksClicked = true },
                        fetcher = { stubResult },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Calcutta HC Clarifies Anticipatory Bail Scope").assertIsDisplayed()
        composeRule.onNodeWithTag("news_cat_supreme_court").assertIsDisplayed()
        composeRule.onNodeWithTag("news_category_row")
            .performScrollToNode(hasTestTag("news_important_links_btn"))
        composeRule.onNodeWithTag("news_important_links_btn").performClick()
        assertTrue(linksClicked)
    }

    @Test
    fun `ImportantLinksScreen filters portals by search query`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    ImportantLinksScreen(onBack = {})
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("important_links_search_input").performTextInput("Supreme Court")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("important_link_sci").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("important_link_gst").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `BillsScreen switches between State Wise, Parliament 10-year catalog, and Live Updates`() {
        val stubLive = LiveBillFeedResult(
            items = listOf(
                LiveBillUpdateItem(
                    id = "lb_1",
                    title = "Lok Sabha Passes Finance Amendment Bill",
                    link = "https://prsindia.org/billtrack",
                    source = "PRS India",
                    summary = "Passed with amendments.",
                    publishedLabel = "2 hrs",
                    publishedAtMillis = System.currentTimeMillis(),
                )
            ),
            fetchedAtMillis = System.currentTimeMillis(),
        )

        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    BillsScreen(
                        liveParliamentFetcher = { stubLive },
                        liveStateFetcher = { stubLive },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bills_hero_parliament_card").assertIsDisplayed()
        composeRule.onNodeWithTag("state_bill_row_state_andhra_pradesh").assertIsDisplayed()

        composeRule.onNodeWithTag("bills_tab_parliament").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bills_year_2025").assertIsDisplayed()
        composeRule.onNodeWithText("The Income-Tax Bill, 2025").assertIsDisplayed()

        composeRule.onNodeWithTag("bills_tab_live").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Lok Sabha Passes Finance Amendment Bill").assertIsDisplayed()
    }
}
