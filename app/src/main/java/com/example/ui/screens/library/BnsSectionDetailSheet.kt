package com.example.ui.screens.library

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.audio.LegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.documents.DraftPdfExporter
import com.example.domain.library.BnsChapter
import com.example.domain.library.BnsSectionEntry
import com.example.domain.library.BnsSectionFlag

internal const val BNS_INDIA_CODE_PDF_URL =
    "https://www.indiacode.nic.in/bitstream/123456789/20062/1/a202345.pdf"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BnsSectionDetailSheet(
    entry: BnsSectionEntry,
    chapter: BnsChapter?,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    audioReader: LegalAudioReader,
    onMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val chapterTitle = chapter?.title(language) ?: "Chapter ${entry.chapter}"
    val hasOnHold = entry.flags.contains(BnsSectionFlag.ON_HOLD)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("bns_sec_detail_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        LibraryBadgePill(text = "BNS ${entry.section}", color = Color(0xFF1A4F8B))
                        LibraryBadgePill(text = entry.ipcLabel(language), color = Color(0xFF6A3D9A))
                        entry.flags.forEach { flag ->
                            LibraryBadgePill(text = flag.label(language), color = flagColorFor(flag))
                        }
                    }
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Ch. ${entry.chapter}: $chapterTitle" +
                            (chapter?.let { " (${it.rangeLabel})" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bns_sec_sheet_bookmark_btn"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Save section",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            LibraryLanguageBar(selected = language, onSelect = onLanguageChange)

            AudioReadControlBar(
                itemId = entry.id,
                audioReader = audioReader,
                language = language,
                textToRead = entry.audioScript(language, chapterTitle),
                playLabel = when (language) {
                    AppLanguage.BANGLA -> "ধারাটি শুনুন"
                    AppLanguage.HINDI -> "धारा सुनें"
                    AppLanguage.ENGLISH -> "Listen Section"
                },
            )

            if (hasOnHold || entry.note.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (hasOnHold) Color(0x1FB3261E) else Color(0x1F8C5D19),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = "Legal notice",
                            tint = if (hasOnHold) Color(0xFFB3261E) else Color(0xFF8C5D19),
                            modifier = Modifier.size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (hasOnHold) {
                                    when (language) {
                                        AppLanguage.BANGLA -> "সতর্কতা: ধারা ১০৬(২) এখনো কার্যকর হয়নি"
                                        AppLanguage.HINDI -> "चेतावनी: धारा 106(2) अभी लागू नहीं है"
                                        AppLanguage.ENGLISH -> "Important: Section 106(2) Is On Hold"
                                    }
                                } else {
                                    when (language) {
                                        AppLanguage.BANGLA -> "রেফারেন্স নোট"
                                        AppLanguage.HINDI -> "संदर्भ नोट"
                                        AppLanguage.ENGLISH -> "Reference Note"
                                    }
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (hasOnHold) Color(0xFFB3261E) else Color(0xFF8C5D19),
                            )
                            Text(
                                text = entry.note.ifBlank {
                                    "MHA Notification S.O. 850(E), dated 23/02/2024 keeps Section 106(2) withheld; Section 106(1) is in force from 01/07/2024."
                                },
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "সংক্ষিপ্ত ব্যাখ্যা (বাংলা)"
                        AppLanguage.HINDI -> "संक्षिप्त व्याख्या (हिन्दी)"
                        AppLanguage.ENGLISH -> "Brief Summary (English)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = entry.brief(language),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            // Secondary language previews for quick cross-reference
            AppLanguage.entries.filter { it != language }.forEach { other ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = other.nativeName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = entry.brief(other),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            val shareText = buildString {
                appendLine("Bharatiya Nyaya Sanhita (BNS), 2023 — Section ${entry.section}")
                appendLine("Title: ${entry.title}")
                appendLine("Chapter ${entry.chapter}: ${chapter?.titleEn.orEmpty()}")
                appendLine("IPC Mapping: ${entry.ipcLabel(AppLanguage.ENGLISH)}")
                if (entry.flags.isNotEmpty()) {
                    appendLine("Tags: ${entry.flags.joinToString(", ") { it.labelEn }}")
                }
                if (entry.note.isNotBlank()) {
                    appendLine("Note: ${entry.note}")
                }
                appendLine()
                appendLine("[English] ${entry.briefEn}")
                appendLine()
                appendLine("[বাংলা] ${entry.briefBn}")
                appendLine()
                appendLine("[हिन्दी] ${entry.briefHi}")
                appendLine()
                appendLine("Source: Act 45 of 2023 | Effective: 01/07/2024 (S.O. 850(E), 23/02/2024)")
                appendLine("India Code: $BNS_INDIA_CODE_PDF_URL")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        DraftPdfExporter.copyToClipboard(context, "BNS Section ${entry.section}", shareText)
                        onMessage("Copied BNS Section ${entry.section}")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("bns_sec_copy_btn"),
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy", maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        DraftPdfExporter.exportAndSharePdf(
                            context = context,
                            title = "BNS 2023 — Section ${entry.section}: ${entry.title}",
                            body = shareText,
                        ).onSuccess {
                            onMessage("Exported PDF for BNS Section ${entry.section}")
                        }.onFailure { err ->
                            onMessage("PDF export failed: ${err.message}")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("bns_sec_pdf_btn"),
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF", maxLines = 1)
                }
            }

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BNS_INDIA_CODE_PDF_URL))
                    runCatching { context.startActivity(intent) }
                        .onFailure { onMessage("No browser available to open India Code PDF.") }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("bns_sec_indiacode_btn"),
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "India Code মূল BNS PDF দেখুন"
                        AppLanguage.HINDI -> "India Code मूल BNS PDF देखें"
                        AppLanguage.ENGLISH -> "Open Official BNS Bare Act (India Code)"
                    },
                    maxLines = 1,
                )
            }

            Text(
                text = when (language) {
                    AppLanguage.BANGLA -> "সতর্কতা: এটি দ্রুত রেফারেন্স গাইড (ধারা ১–৩৫৮)। আদালতে দাখিলের আগে সরকারি গেজেট ও মূল আইন যাচাই করুন।"
                    AppLanguage.HINDI -> "सूचना: यह त्वरित संदर्भ गाइड (धारा 1–358) है। न्यायालय में दाखिल करने से पहले आधिकारिक राजपत्र सत्यापित करें।"
                    AppLanguage.ENGLISH -> "Disclaimer: Quick reference guide covering BNS 2023 Sections 1–358. Verify official bare act & Gazette notifications before court filing."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

internal fun flagColorFor(flag: BnsSectionFlag): Color = when (flag) {
    BnsSectionFlag.NEW -> Color(0xFF0F6B78)
    BnsSectionFlag.COMMUNITY_SERVICE -> Color(0xFF1B6B46)
    BnsSectionFlag.ON_HOLD -> Color(0xFFB3261E)
    BnsSectionFlag.ENHANCED -> Color(0xFF8C5D19)
    BnsSectionFlag.KEY_MAP -> Color(0xFF6A3D9A)
}
