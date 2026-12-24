package com.example.ui.screens.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.audio.rememberLegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.domain.library.LawSectionEntry
import com.example.domain.library.NewCriminalLawsData
import com.example.domain.library.NewLawCode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LawCodeLibraryScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val audioReader = rememberLegalAudioReader()
    var query by remember { mutableStateOf("") }
    var selectedCode by remember { mutableStateOf<NewLawCode?>(null) }
    var activeEntry by remember { mutableStateOf<LawSectionEntry?>(null) }

    val filtered = remember(query, selectedCode) {
        NewCriminalLawsData.search(query, selectedCode)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("BNS / BNSS / BSA ↔ IPC / CrPC / IEA", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = "${filtered.size} sections • Tap any section to read & listen",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            audioReader.stop()
                            onBack()
                        },
                        modifier = Modifier.testTag("new_laws_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    LibraryLanguageBar(selected = language, onSelect = onLanguageChange)
                }

                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Search BNS/IPC/CrPC/BSA section or judgment") },
                        placeholder = { Text("e.g. 302, 103, 420, 498A, 65B, 482, হত্যা") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("new_laws_search_input"),
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCode == null,
                                onClick = { selectedCode = null },
                                label = { Text("All (${NewCriminalLawsData.allSections.size})") },
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("law_filter_all"),
                            )
                        }
                        items(NewLawCode.entries) { code ->
                            FilterChip(
                                selected = selectedCode == code,
                                onClick = { selectedCode = code },
                                label = { Text("${code.name} ↔ ${code.oldCodeLabel.substringBefore(" ")}") },
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("law_filter_${code.name.lowercase()}"),
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        OutlinedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No matching sections found for \"$query\". Try searching 103, 302, 420, 498A, 125, 482, or 65B.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { entry ->
                        val accent = when (entry.newCode) {
                            NewLawCode.BNS -> Color(0xFF1A4F8B)
                            NewLawCode.BNSS -> Color(0xFF2E6B4F)
                            NewLawCode.BSA -> Color(0xFF6A3D9A)
                        }
                        ElevatedCard(
                            onClick = { activeEntry = entry },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("law_section_${entry.id}"),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        LibraryBadgePill(
                                            text = "${entry.newCode.name} ${entry.newSection}",
                                            color = accent,
                                        )
                                        LibraryBadgePill(
                                            text = "↔ ${entry.oldCode} ${entry.oldSection}",
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                    Icon(
                                        Icons.Filled.VolumeUp,
                                        contentDescription = "Audio available",
                                        tint = accent.copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Text(
                                    text = entry.title.get(language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = entry.summary.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (entry.subSections.isNotBlank()) {
                                    Text(
                                        text = "Sub-sections: ${entry.subSections}" +
                                            if (entry.judgments.isNotEmpty()) " • ${entry.judgments.size} Judgment(s)" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    activeEntry?.let { entry ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                audioReader.stop()
                activeEntry = null
            },
            sheetState = sheetState,
        ) {
            val fullSpeechText = remember(entry, language) {
                buildString {
                    append("${entry.newCode.fullNameEn}, Section ${entry.newSection}. ")
                    append("Corresponding to ${entry.oldCode} ${entry.oldSection}. ")
                    append(entry.title.get(language)).append(". ")
                    append(entry.details.get(language)).append(". ")
                    entry.judgments.forEach { j ->
                        append("Landmark judgment: ${j.caseName}, ${j.citation}. ${j.principle.get(language)}. ")
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LibraryLanguageBar(selected = language, onSelect = onLanguageChange)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LibraryBadgePill("${entry.newCode.name} ${entry.newSection}", Color(0xFF1A4F8B))
                    LibraryBadgePill("↔ ${entry.oldCode} ${entry.oldSection}", MaterialTheme.colorScheme.secondary)
                }

                Text(
                    text = entry.title.get(language),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )

                if (entry.offenseMeta.isNotBlank()) {
                    Text(
                        text = entry.offenseMeta,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                AudioReadControlBar(
                    itemId = entry.id,
                    audioReader = audioReader,
                    language = language,
                    textToRead = fullSpeechText,
                )

                if (entry.subSections.isNotBlank() || entry.relatedCrossRefs.isNotBlank()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (entry.subSections.isNotBlank()) {
                                Text(
                                    text = "Sub-sections (উপধারা): ${entry.subSections}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            if (entry.relatedCrossRefs.isNotBlank()) {
                                Text(
                                    text = "Cross-Refs: ${entry.relatedCrossRefs}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                Text(
                    text = entry.details.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.15f,
                )

                if (entry.judgments.isNotEmpty()) {
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "গুরুত্বপূর্ণ রায় (Landmark Judgments)"
                                AppLanguage.HINDI -> "प्रमुख निर्णय (Landmark Judgments)"
                                AppLanguage.ENGLISH -> "Landmark Judgments"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    entry.judgments.forEach { j ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(j.caseName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(j.citation, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(j.principle.get(language), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
