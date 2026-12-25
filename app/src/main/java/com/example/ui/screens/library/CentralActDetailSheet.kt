package com.example.ui.screens.library

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PictureAsPdf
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
import androidx.compose.material3.Surface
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
import com.example.domain.library.CentralActEntry
import com.example.domain.library.CentralActStatus

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CentralActDetailSheet(
    act: CentralActEntry,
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
    val statusColor = when (act.status) {
        CentralActStatus.IN_FORCE -> Color(0xFF1B6B46)
        CentralActStatus.SPENT -> Color(0xFF8C5D19)
        CentralActStatus.STRUCK_DOWN -> Color(0xFFB3261E)
        CentralActStatus.REPEALED -> Color(0xFF6B5368)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("central_act_detail_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header with S.No + Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        LibraryBadgePill(text = "S.No ${act.sno}", color = Color(0xFF1A4F8B))
                        LibraryBadgePill(text = act.status.label(language), color = statusColor)
                        LibraryBadgePill(text = act.category.label(language), color = Color(0xFF0F6B78))
                    }
                    Text(
                        text = act.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = act.citationLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("central_act_sheet_bookmark_btn"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark act",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Trilingual Switcher inside Detail Sheet
            LibraryLanguageBar(
                selected = language,
                onSelect = onLanguageChange,
            )

            // Audio Read-Aloud Control Bar
            AudioReadControlBar(
                itemId = act.id,
                audioReader = audioReader,
                language = language,
                textToRead = act.fullAudioScript(language),
                playLabel = when (language) {
                    AppLanguage.BANGLA -> "ব্যাখ্যা ও রায় শুনুন"
                    AppLanguage.HINDI -> "व्याख्या व निर्णय सुनें"
                    AppLanguage.ENGLISH -> "Listen Explanation & Judgment"
                },
            )

            // PDF Footnote Banner (if present)
            if (act.footnote.isNotBlank()) {
                Surface(
                    color = statusColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "PDF পাদটীকা / সরকারি নোট"
                                AppLanguage.HINDI -> "PDF पादटिप्पणी / आधिकारिक नोट"
                                AppLanguage.ENGLISH -> "PDF Footnote / Official Note"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusColor,
                        )
                        Text(
                            text = act.footnote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Explanation Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "আইনের ব্যাখ্যা (${language.nativeName})"
                            AppLanguage.HINDI -> "अधिनियम की व्याख्या (${language.nativeName})"
                            AppLanguage.ENGLISH -> "Statutory Explanation (${language.nativeName})"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = act.explanationText(language),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                    Text(
                        text = act.keyFocusText(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Judgment Digest Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Gavel,
                            contentDescription = null,
                            tint = Color(0xFF8C5D19),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "বিচার ও গুরুত্বপূর্ণ রায় (Judgment)"
                                AppLanguage.HINDI -> "प्रमुख निर्णय एवं विधिक व्याख्या"
                                AppLanguage.ENGLISH -> "Landmark Judgment & Judicial Note"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    val judgments = act.enrichment?.judgments.orEmpty()
                    if (judgments.isNotEmpty()) {
                        judgments.forEach { j ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = j.caseName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${j.court} • ${j.year} • ${j.citationNote}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF8C5D19),
                                    )
                                    Text(
                                        text = j.holding(language),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = act.category.defaultJudgmentNote(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Copy / PDF / India Code actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val content = buildString {
                            appendLine("S.No ${act.sno}: ${act.name}")
                            appendLine("${act.citationLabel} | Status: ${act.status.label(language)}")
                            if (act.footnote.isNotBlank()) appendLine("Note: ${act.footnote}")
                            appendLine()
                            appendLine(act.explanationText(language))
                            appendLine()
                            appendLine("Judgment / Note:")
                            appendLine(act.judgmentSummaryForAudio(language))
                        }
                        DraftPdfExporter.copyToClipboard(context, act.name, content)
                        onMessage("Copied ${act.name}")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("central_act_copy_btn"),
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy", maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        val pdfText = buildString {
                            appendLine("S.No ${act.sno} — ${act.name}")
                            appendLine("Citation: ${act.citationLabel}")
                            appendLine("Status: ${act.status.label(language)}")
                            appendLine("Category: ${act.category.label(language)}")
                            if (act.footnote.isNotBlank()) appendLine("PDF Footnote: ${act.footnote}")
                            appendLine()
                            appendLine("=== EXPLANATION (${language.nativeName}) ===")
                            appendLine(act.explanationText(language))
                            appendLine()
                            appendLine("=== KEY FOCUS ===")
                            appendLine(act.keyFocusText(language))
                            appendLine()
                            appendLine("=== JUDGMENT & JUDICIAL NOTE ===")
                            appendLine(act.judgmentSummaryForAudio(language))
                            appendLine()
                            appendLine("Official Bare Act Search: ${act.indiaCodeSearchUrl}")
                        }
                        DraftPdfExporter.exportAndSharePdf(
                            context = context,
                            title = "Central Act #${act.sno}: ${act.name}",
                            body = pdfText,
                        ).onSuccess {
                            onMessage("Exported PDF for Act #${act.sno}")
                        }.onFailure { err ->
                            onMessage("PDF export failed: ${err.message}")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("central_act_pdf_btn"),
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF", maxLines = 1)
                }
            }

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(act.indiaCodeSearchUrl))
                    runCatching { context.startActivity(intent) }
                        .onFailure { onMessage("No browser available to open India Code.") }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("central_act_indiacode_btn"),
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "India Code-এ মূল আইন দেখুন"
                        AppLanguage.HINDI -> "India Code पर मूल अधिनियम देखें"
                        AppLanguage.ENGLISH -> "Open Official Bare Act on India Code"
                    },
                    maxLines = 1,
                )
            }

            Text(
                text = when (language) {
                    AppLanguage.BANGLA -> "উৎস: সংযুক্ত PDF (Alphabetical List of Central Acts, ১৯ পৃষ্ঠা, ৮৯১টি আইন)। আদালতে ব্যবহারের আগে মূল বিজ্ঞপ্তি ও সংশোধনী যাচাই করুন।"
                    AppLanguage.HINDI -> "स्रोत: संलग्न PDF (Alphabetical List of Central Acts, 19 पृष्ठ, 891 अधिनियम)। न्यायालय में उपयोग से पूर्व मूल अधिसूचना व संशोधन सत्यापित करें।"
                    AppLanguage.ENGLISH -> "Source: Attached PDF (Alphabetical List of Central Acts, 19 pages, 891 Acts). Verify current text, rules, and amendments before filing."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}
