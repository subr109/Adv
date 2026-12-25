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
import com.example.domain.library.IpcChapter
import com.example.domain.library.IpcSectionEntry
import com.example.domain.library.IpcSectionFlag

internal const val IPC_INDIA_CODE_URL =
    "https://www.indiacode.nic.in/handle/123456789/2263"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IpcSectionDetailSheet(
    entry: IpcSectionEntry,
    chapter: IpcChapter?,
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
    val isAlert = entry.flags.contains(IpcSectionFlag.REPEALED) ||
        entry.flags.contains(IpcSectionFlag.OMITTED) ||
        entry.flags.contains(IpcSectionFlag.JUDICIAL_NOTE)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("ipc_sec_detail_sheet"),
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
                        LibraryBadgePill(text = "IPC ${entry.section}", color = Color(0xFF6B5368))
                        if (entry.bns.isNotBlank()) {
                            LibraryBadgePill(text = entry.bns, color = Color(0xFF1A4F8B))
                        }
                        entry.flags.forEach { flag ->
                            LibraryBadgePill(text = flag.label(language), color = ipcFlagColorFor(flag))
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
                    if (entry.punishment.isNotBlank()) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "শাস্তি / শ্রেণি: ${entry.punishment}"
                                AppLanguage.HINDI -> "दंड / श्रेणी: ${entry.punishment}"
                                AppLanguage.ENGLISH -> "Punishment / Type: ${entry.punishment}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("ipc_sec_sheet_bookmark_btn"),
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

            if (entry.note.isNotBlank() || isAlert) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (entry.flags.contains(IpcSectionFlag.REPEALED) || entry.flags.contains(IpcSectionFlag.OMITTED)) {
                            Color(0x1FB3261E)
                        } else {
                            Color(0x1F8C5D19)
                        },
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
                            contentDescription = "Legal note",
                            tint = if (entry.flags.contains(IpcSectionFlag.REPEALED) || entry.flags.contains(IpcSectionFlag.OMITTED)) {
                                Color(0xFFB3261E)
                            } else {
                                Color(0xFF8C5D19)
                            },
                            modifier = Modifier.size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = when {
                                    entry.flags.contains(IpcSectionFlag.REPEALED) -> "Repealed Provision"
                                    entry.flags.contains(IpcSectionFlag.OMITTED) -> "Omitted Provision"
                                    entry.flags.contains(IpcSectionFlag.JUDICIAL_NOTE) -> "Judicial / Constitutional Note"
                                    entry.flags.contains(IpcSectionFlag.STATE_AMEND) -> "State Amendment Note"
                                    else -> "Reference Note"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (entry.flags.contains(IpcSectionFlag.REPEALED) || entry.flags.contains(IpcSectionFlag.OMITTED)) {
                                    Color(0xFFB3261E)
                                } else {
                                    Color(0xFF8C5D19)
                                },
                            )
                            Text(
                                text = entry.note.ifBlank {
                                    "See official Bare Act PDF and State Amendments tab for exact legislative history."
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
                appendLine("The Indian Penal Code (IPC), 1860 — Section ${entry.section}")
                appendLine("Title: ${entry.title}")
                appendLine("Chapter ${entry.chapter}: ${chapter?.titleEn.orEmpty()}")
                if (entry.bns.isNotBlank()) {
                    appendLine("BNS 2023 Mapping: ${entry.bns}")
                }
                if (entry.punishment.isNotBlank()) {
                    appendLine("Punishment / Category: ${entry.punishment}")
                }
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
                appendLine("Source: Act No. 45 of 1860 | Assent: 06/10/1860 | Replaced by BNS 2023 w.e.f. 01/07/2024")
                appendLine("India Code: $IPC_INDIA_CODE_URL")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        DraftPdfExporter.copyToClipboard(context, "IPC Section ${entry.section}", shareText)
                        onMessage("Copied IPC Section ${entry.section}")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ipc_sec_copy_btn"),
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy", maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        DraftPdfExporter.exportAndSharePdf(
                            context = context,
                            title = "IPC 1860 — Section ${entry.section}: ${entry.title}",
                            body = shareText,
                        ).onSuccess {
                            onMessage("Exported PDF for IPC Section ${entry.section}")
                        }.onFailure { err ->
                            onMessage("PDF export failed: ${err.message}")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ipc_sec_pdf_btn"),
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF", maxLines = 1)
                }
            }

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(IPC_INDIA_CODE_URL))
                    runCatching { context.startActivity(intent) }
                        .onFailure { onMessage("No browser available to open India Code link.") }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("ipc_sec_indiacode_btn"),
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "India Code মূল IPC বেয়ার অ্যাক্ট দেখুন"
                        AppLanguage.HINDI -> "India Code मूल IPC बेयर एक्ट देखें"
                        AppLanguage.ENGLISH -> "Open Official IPC Bare Act (India Code)"
                    },
                    maxLines = 1,
                )
            }

            Text(
                text = when (language) {
                    AppLanguage.BANGLA -> "সতর্কতা: ০১/০৭/২০২৪ থেকে নতুন অপরাধে BNS ২০২৩ কার্যকর। আদালতে দাখিলের আগে মূল বেয়ার অ্যাক্ট ও রাজ্য সংশোধনী যাচাই করুন।"
                    AppLanguage.HINDI -> "सूचना: 01/07/2024 से नए अपराधों पर BNS 2023 लागू है। न्यायालय में दाखिल करने से पहले मूल बेयर एक्ट व राज्य संशोधन सत्यापित करें।"
                    AppLanguage.ENGLISH -> "Disclaimer: Quick reference guide (Sections 1–511 + lettered sections). Verify official Bare Act, judicial rulings & state amendments before court filing."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

internal fun ipcFlagColorFor(flag: IpcSectionFlag): Color = when (flag) {
    IpcSectionFlag.HIGH_IMPACT -> Color(0xFF1A4F8B)
    IpcSectionFlag.STATE_AMEND -> Color(0xFF0F6B78)
    IpcSectionFlag.JUDICIAL_NOTE -> Color(0xFF8C5D19)
    IpcSectionFlag.REPEALED -> Color(0xFFB3261E)
    IpcSectionFlag.OMITTED -> Color(0xFF6B5368)
}
