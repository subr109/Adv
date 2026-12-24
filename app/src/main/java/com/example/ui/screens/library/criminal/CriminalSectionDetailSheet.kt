package com.example.ui.screens.library.criminal

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.audio.LegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.documents.DraftPdfExporter
import com.example.domain.library.CriminalLawDataset
import com.example.domain.library.LegalSectionRecord
import com.example.ui.screens.library.AudioReadControlBar
import com.example.ui.screens.library.LibraryBadgePill

private val SECTION_DETAIL_TABS = listOf(
    "Original Bare Act",
    "Sub-sections & Clauses",
    "Simplified English",
    "সহজ বাংলা ব্যাখ্যা",
    "Ingredients",
    "Punishment",
    "Exceptions & Defences",
    "Illustrations",
    "Landmark Judgments",
    "Old vs New Comparison",
    "Related Sections",
    "Amendment History",
    "Official Sources",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CriminalSectionDetailSheet(
    section: LegalSectionRecord,
    dataset: CriminalLawDataset,
    audioReader: LegalAudioReader,
    onJumpToSection: (LegalSectionRecord) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var selectedTab by remember(section.id) { mutableIntStateOf(0) }

    val act = remember(dataset, section.actId) { dataset.actById(section.actId) }
    val chapter = remember(dataset, section.chapterId) { dataset.chapterById(section.chapterId) }
    val subsections = remember(dataset, section.id) { dataset.subsectionsFor(section.id) }
    val engExps = remember(dataset, section.id) { dataset.explanationsFor(section.id) }
    val bnExps = remember(dataset, section.id) { dataset.bengaliExplanationsFor(section.id) }
    val mappings = remember(dataset, section.id) {
        dataset.mappingsFor(section.id, section.actId, section.sectionNumber)
    }
    val judgments = remember(dataset, section.id) { dataset.judgmentsFor(section.id) }
    val amendments = remember(dataset, section.id, section.actId) {
        dataset.amendmentsFor(section.actId, section.id)
    }
    val sources = remember(dataset, section.id, section.actId) {
        dataset.sourcesFor(section.actId, section.id)
    }

    val isVerified = section.verificationStatus.equals("verified", ignoreCase = true)
    val accent = actColorFor(section.actCode)

    val shareText = remember(section, engExps, bnExps) {
        buildString {
            appendLine("${section.actCode} Section ${section.sectionNumber} — ${section.titleEn}")
            if (section.titleBn.isNotBlank()) appendLine(section.titleBn)
            appendLine("Verification: ${section.verificationStatus.uppercase()} | Status: ${section.status.uppercase()}")
            appendLine()
            appendLine("[Official Bare Act Text]")
            appendLine(section.bareActText)
            if (engExps.isNotEmpty()) {
                appendLine()
                appendLine("[Simplified English Explanation — Editorial]")
                engExps.forEach { appendLine(it.simplifiedEnglish) }
            }
            if (bnExps.isNotEmpty()) {
                appendLine()
                appendLine("[সহজ বাংলা ব্যাখ্যা — Editorial]")
                bnExps.forEach { appendLine(it.bengaliExplanation) }
            }
            if (section.punishmentSummary.isNotBlank()) {
                appendLine()
                appendLine("Punishment: ${section.punishmentSummary}")
            }
            appendLine()
            append("Source: ${section.sourceUrl.ifBlank { "https://www.indiacode.nic.in/" }}")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header block
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "${act?.title ?: section.actCode}${chapter?.let { " › ${it.chapterNumber}" }.orEmpty()}",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "${section.actCode} Sec. ${section.sectionNumber} — ${section.titleEn}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            if (section.titleBn.isNotBlank()) {
                Text(
                    text = section.titleBn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LibraryBadgePill(
                    text = if (isVerified) "Verified" else "Unverified / Pending Import",
                    color = if (isVerified) Color(0xFF2E6B4F) else Color(0xFF9E5A16),
                )
                if (section.cognizableStatus.isNotBlank()) {
                    LibraryBadgePill(section.cognizableStatus, Color(0xFF1A4F8B))
                }
                if (section.bailableStatus.isNotBlank()) {
                    LibraryBadgePill(
                        section.bailableStatus,
                        if (section.bailableStatus.equals("Bailable", true)) Color(0xFF2E6B4F) else Color(0xFFA22C34),
                    )
                }
                LibraryBadgePill("v${section.version}", Color(0xFF5D4C86))
            }

            // Copy / Share / PDF actions
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        DraftPdfExporter.copyToClipboard(context, "${section.actCode} ${section.sectionNumber}", shareText)
                        onMessage("Copied ${section.actCode} Sec. ${section.sectionNumber}")
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_detail_copy_btn"),
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Copy", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        DraftPdfExporter.sharePlainText(context, "${section.actCode} Sec. ${section.sectionNumber}", shareText)
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_detail_share_btn"),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Share", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        DraftPdfExporter.exportAndSharePdf(context, "${section.actCode}_${section.sectionNumber}", shareText)
                            .onFailure { onMessage("PDF export failed: ${it.message}") }
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_detail_pdf_btn"),
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PDF", maxLines = 1)
                }
            }

            AudioReadControlBar(
                itemId = "crim_${section.id}_$selectedTab",
                audioReader = audioReader,
                language = if (selectedTab == 3) AppLanguage.BANGLA else AppLanguage.ENGLISH,
                textToRead = when (selectedTab) {
                    2 -> engExps.joinToString(" ") { it.simplifiedEnglish }.ifBlank { section.bareActText }
                    3 -> bnExps.joinToString(" ") { it.bengaliExplanation }.ifBlank { section.titleBn }
                    else -> "${section.actCode} Section ${section.sectionNumber}. ${section.titleEn}. ${section.bareActText}"
                },
            )
        }

        // 13 Scrollable Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 16.dp,
            modifier = Modifier.fillMaxWidth().testTag("crim_detail_tabs"),
        ) {
            SECTION_DETAIL_TABS.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = "${idx + 1}. $label",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("crim_tab_$idx"),
                )
            }
        }

        // Tab Body
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (selectedTab) {
                0 -> { // Original Bare Act
                    Surface(
                        color = if (isVerified) Color(0xFF2E6B4F).copy(alpha = 0.1f) else Color(0xFF9E5A16).copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isVerified) Icons.Filled.Verified else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (isVerified) Color(0xFF2E6B4F) else Color(0xFF9E5A16),
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (isVerified) {
                                    "Official statutory text (kept strictly separate from explanations). Last verified: ${section.lastVerifiedDate.ifBlank { "Recorded" }}"
                                } else {
                                    "Unverified / summary placeholder. Import verbatim Bare Act text from India Code via Admin Panel."
                                },
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    InfoCard(title = "Original Bare Act Text", body = section.bareActText)
                    if (section.provisos.isNotEmpty()) {
                        InfoListCard(title = "Provisos", items = section.provisos)
                    }
                    if (section.explanationsText.isNotEmpty()) {
                        InfoListCard(title = "Statutory Explanations", items = section.explanationsText)
                    }
                    if (section.applicability.isNotBlank()) {
                        InfoCard(title = "Applicability & Legal Conditions", body = section.applicability)
                    }
                }
                1 -> { // Sub-sections & Clauses
                    if (subsections.isEmpty()) {
                        EmptyTabNotice("No sub-sections imported yet for this section. Import via Admin JSON/CSV staged loader.")
                    } else {
                        subsections.forEach { ss ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LibraryBadgePill(ss.label, accent)
                                    Text(ss.textEn, style = MaterialTheme.typography.bodyMedium)
                                    if (ss.textBn.isNotBlank()) {
                                        Text(ss.textBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    ss.clauses.forEach { cl ->
                                        Text("• $cl", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> { // Simplified English
                    if (engExps.isEmpty()) {
                        EmptyTabNotice("No simplified English explanation added yet. Add it in Admin & Cloud Sync.")
                    } else {
                        engExps.forEach { e ->
                            InfoCard(
                                title = "Simplified English (Editorial — Not Bare Act)",
                                body = e.simplifiedEnglish,
                                footer = "${e.verificationStatus.uppercase()} • ${e.editorialNote}",
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            )
                        }
                    }
                }
                3 -> { // সহজ বাংলা ব্যাখ্যা
                    if (bnExps.isEmpty()) {
                        EmptyTabNotice("এখনও সহজ বাংলা ব্যাখ্যা যুক্ত হয়নি। Admin প্যানেল থেকে যুক্ত করুন।")
                    } else {
                        bnExps.forEach { b ->
                            InfoCard(
                                title = "সহজ বাংলা ব্যাখ্যা (মূল আইন নয়)",
                                body = b.bengaliExplanation,
                                footer = "${b.verificationStatus.uppercase()} • ${b.translatorNote}",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                            )
                        }
                    }
                }
                4 -> { // Ingredients
                    if (section.ingredients.isEmpty()) {
                        EmptyTabNotice("No essential ingredients recorded yet.")
                    } else {
                        InfoListCard("Essential Ingredients", section.ingredients)
                    }
                }
                5 -> { // Punishment
                    InfoCard(
                        title = "Punishment & Fine",
                        body = section.punishmentSummary.ifBlank { "Procedural / non-penal provision or pending verified import." },
                    )
                    InfoCard(
                        title = "Offence Classification",
                        body = "Cognizable: ${section.cognizableStatus.ifBlank { "Unverified" }}\n" +
                            "Bailable: ${section.bailableStatus.ifBlank { "Unverified" }}\n" +
                            "Compoundable: ${section.compoundableStatus.ifBlank { "Unverified" }}\n" +
                            "Triable By: ${section.triableBy.ifBlank { "Unverified" }}",
                    )
                    if (section.punishmentTags.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            section.punishmentTags.forEach { LibraryBadgePill(it, Color(0xFF4F5D75)) }
                        }
                    }
                }
                6 -> { // Exceptions & Defences
                    InfoCard(
                        title = "Exceptions & Available Defences",
                        body = section.exceptionsDefences.ifBlank { "No statutory exceptions/defences recorded yet." },
                    )
                }
                7 -> { // Illustrations
                    if (section.illustrations.isEmpty()) {
                        EmptyTabNotice("No statutory illustrations imported yet.")
                    } else {
                        InfoListCard("Statutory Illustrations", section.illustrations)
                    }
                }
                8 -> { // Landmark Judgments
                    if (judgments.isEmpty()) {
                        EmptyTabNotice("No verified judgments linked to this section yet. Link authentic SC/HC citations via Admin panel.")
                    } else {
                        judgments.forEach { j ->
                            JudgmentCompactCard(j, onOpenUrl = { url -> openExternalUrl(context, url, onMessage) })
                        }
                    }
                }
                9 -> { // Old vs New Comparison
                    if (mappings.isEmpty()) {
                        EmptyTabNotice("No cross-reference mapping linked yet.")
                    } else {
                        mappings.forEach { m ->
                            MappingCompactCard(m)
                        }
                    }
                }
                10 -> { // Related Sections
                    val related = section.relatedSectionIds.mapNotNull { dataset.sectionById(it) }
                    if (related.isEmpty()) {
                        EmptyTabNotice("No related sections linked yet.")
                    } else {
                        related.forEach { rel ->
                            OutlinedButton(
                                onClick = { onJumpToSection(rel) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            ) {
                                Text("${rel.actCode} Sec. ${rel.sectionNumber} — ${rel.titleEn}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                11 -> { // Amendment History
                    if (amendments.isEmpty()) {
                        EmptyTabNotice("No amendment records recorded for this section.")
                    } else {
                        amendments.forEach { am ->
                            InfoCard(
                                title = "${am.amendmentTitle} (${am.amendmentDate})",
                                body = am.summary,
                                footer = am.gazetteRef,
                            )
                        }
                    }
                }
                12 -> { // Official Sources
                    if (section.sourceUrl.isNotBlank()) {
                        SourceLinkCard("Section Primary Source", section.sourceUrl, section.lastVerifiedDate) {
                            openExternalUrl(context, section.sourceUrl, onMessage)
                        }
                    }
                    sources.forEach { src ->
                        SourceLinkCard(src.sourceName, src.url, src.lastVerifiedDate) {
                            openExternalUrl(context, src.url, onMessage)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    body: String,
    footer: String = "",
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyMedium)
            if (footer.isNotBlank()) {
                Text(footer, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun InfoListCard(title: String, items: List<String>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            items.forEachIndexed { idx, line ->
                Text("${idx + 1}. $line", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun EmptyTabNotice(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
fun SourceLinkCard(
    title: String,
    url: String,
    verifiedDate: String,
    onOpen: () -> Unit,
) {
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (verifiedDate.isNotBlank()) {
                    Text("Verified: $verifiedDate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open source", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

fun openExternalUrl(context: android.content.Context, rawUrl: String, onMessage: (String) -> Unit) {
    val safe = rawUrl.trim()
    if (!safe.startsWith("https://") && !safe.startsWith("http://")) {
        onMessage("Invalid source URL")
        return
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
    }.onFailure {
        onMessage("No browser available to open $safe")
    }
}

fun actColorFor(actCode: String): Color = when (actCode.uppercase()) {
    "BNS" -> Color(0xFF1A4F8B)
    "BNSS" -> Color(0xFF2E6B4F)
    "BSA" -> Color(0xFF8C5D19)
    "IPC" -> Color(0xFF5D4C86)
    "CRPC" -> Color(0xFF3E6568)
    "IEA" -> Color(0xFF8F3D4B)
    else -> Color(0xFF456280)
}
