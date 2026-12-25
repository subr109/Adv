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
import androidx.compose.material.icons.filled.MenuBook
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
import com.example.domain.library.PopularActChapter
import com.example.domain.library.PopularActDataset
import com.example.domain.library.PopularActSection
import com.example.domain.library.popularTagLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PopularActSectionSheet(
    dataset: PopularActDataset,
    section: PopularActSection,
    chapter: PopularActChapter?,
    accentColor: Color,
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
    val chapterTitle = chapter?.title(language) ?: "Chapter ${section.chapter}"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("popular_sec_detail_sheet"),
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
                        LibraryBadgePill(
                            text = "${dataset.code} ${section.section}",
                            color = accentColor,
                        )
                        if (section.crossRef.isNotBlank()) {
                            LibraryBadgePill(
                                text = section.crossRef,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        section.tags.forEach { tag ->
                            LibraryBadgePill(
                                text = popularTagLabel(tag, language),
                                color = popularTagColor(tag, accentColor),
                            )
                        }
                    }
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Ch. ${section.chapter}: $chapterTitle" +
                            (chapter?.range?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("popular_sec_sheet_bookmark_btn"),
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
                itemId = section.itemId,
                audioReader = audioReader,
                language = language,
                textToRead = section.audioScript(language, dataset.code, chapterTitle),
                playLabel = when (language) {
                    AppLanguage.BANGLA -> "ধারাটি শুনুন"
                    AppLanguage.HINDI -> "धारा सुनें"
                    AppLanguage.ENGLISH -> "Listen Section"
                },
            )

            // Primary Explanation Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "ব্যাখ্যা (বাংলা)"
                            AppLanguage.HINDI -> "व्याख्या (हिन्दी)"
                            AppLanguage.ENGLISH -> "Explanation (English)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = section.explanation(language),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            // Mandatory Statutory Reference Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("popular_sec_reference_card"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "বাধ্যতামূলক আইনি রেফারেন্স"
                                AppLanguage.HINDI -> "अनिवार्य विधिक संदर्भ"
                                AppLanguage.ENGLISH -> "Statutory Reference"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Text(
                        text = section.reference,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Text(
                        text = "Effective: ${dataset.effectiveDate} • ${dataset.citation}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                    )
                }
            }

            // Other languages for side-by-side reference
            HorizontalDivider()
            AppLanguage.entries.filter { it != language }.forEach { other ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = other.nativeName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = section.explanation(other),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Actions: Copy & Export PDF
            val exportBody = buildString {
                appendLine("${dataset.title} (${dataset.citation})")
                appendLine("${dataset.code} Section ${section.section}: ${section.title}")
                appendLine("Chapter ${section.chapter}: $chapterTitle")
                if (section.crossRef.isNotBlank()) appendLine("Cross-reference: ${section.crossRef}")
                appendLine()
                appendLine("[English] ${section.en}")
                appendLine()
                appendLine("[বাংলা] ${section.bn}")
                appendLine()
                appendLine("[हिन्दी] ${section.hi}")
                appendLine()
                appendLine("Reference: ${section.reference}")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        DraftPdfExporter.copyToClipboard(
                            context,
                            "${dataset.code}_${section.section}",
                            exportBody,
                        )
                        onMessage("Copied ${dataset.code} ${section.section}")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("popular_sec_copy_btn"),
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy")
                }

                Button(
                    onClick = {
                        DraftPdfExporter.exportAndSharePdf(
                            context = context,
                            title = "${dataset.code} Sec ${section.section}",
                            body = exportBody,
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("popular_sec_pdf_btn"),
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF")
                }
            }

            if (dataset.indiaCodeUrl.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(dataset.indiaCodeUrl))
                            context.startActivity(intent)
                        }.onFailure {
                            onMessage("Could not open browser for India Code URL.")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("popular_sec_indiacode_btn"),
                ) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when (language) {
                            AppLanguage.BANGLA -> "সরকারি Bare Act দেখুন (India Code)"
                            AppLanguage.HINDI -> "आधिकारिक Bare Act देखें (India Code)"
                            AppLanguage.ENGLISH -> "Open Official Bare Act (India Code)"
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

internal fun popularTagColor(tag: String, fallback: Color): Color = when (tag.uppercase()) {
    "HIGH_IMPACT" -> Color(0xFFB45309)
    "LANDMARK_SC" -> Color(0xFF1D4ED8)
    "BAIL" -> Color(0xFF047857)
    "DIGITAL_EVIDENCE" -> Color(0xFF0F766E)
    "AMENDED" -> Color(0xFF6D28D9)
    "REPEALED" -> Color(0xFFB91C1C)
    else -> fallback
}
