package com.example.ui.screens.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.audio.rememberLegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.documents.DraftPdfExporter
import com.example.domain.library.ScRulesChapter
import com.example.domain.library.ScRulesEntry
import com.example.domain.library.SupremeCourtRulesData
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupremeCourtRulesScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val audioReader = rememberLegalAudioReader()
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    var searchQuery by remember { mutableStateOf("") }
    var selectedChapter by remember { mutableStateOf<Int?>(null) }
    var showActDetail by remember { mutableStateOf(false) }
    var activeEntry by remember { mutableStateOf<ScRulesEntry?>(null) }
    var bookmarks by remember { mutableStateOf(SupremeCourtRulesData.getBookmarks(context)) }
    val isActBookmarked = remember(bookmarks) { bookmarks.contains("act_sc_rules_2013") }

    val allEntries = SupremeCourtRulesData.entries
    val filteredEntries = remember(searchQuery, selectedChapter) {
        allEntries.filter { entry ->
            (selectedChapter == null || entry.chapter == selectedChapter) &&
                entry.matchesQuery(searchQuery)
        }
    }
    val showingSections = searchQuery.isNotBlank() || selectedChapter != null

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ),
                title = { },
                navigationIcon = {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        IconButton(
                            onClick = {
                                audioReader.stop()
                                if (selectedChapter != null) {
                                    selectedChapter = null
                                } else {
                                    onBack()
                                }
                            },
                            modifier = Modifier.testTag("sc_rules_back_btn"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            bookmarks = SupremeCourtRulesData.toggleBookmark(context, "act_sc_rules_2013")
                        },
                        modifier = Modifier.testTag("sc_rules_bookmark_act_btn"),
                    ) {
                        Icon(
                            imageVector = if (isActBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark Act",
                        )
                    }
                    IconButton(
                        onClick = {
                            DraftPdfExporter.sharePlainText(
                                context,
                                "Supreme Court Rules, 2013",
                                "Supreme Court Rules, 2013 (9 Chapters, 97 Sections/Orders/Schedules)\n${SupremeCourtRulesData.OFFICIAL_CITATION}\n${SupremeCourtRulesData.OFFICIAL_URL}",
                            )
                        },
                        modifier = Modifier.testTag("sc_rules_share_btn"),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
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
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .testTag("sc_rules_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Hero header card matching reference screenshot
                item(key = "hero") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LibraryBadgePill("GENERAL ACT", Color(0xFF2563EB))
                            Text(
                                text = "Year: 2013",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Text(
                            text = "Supreme Court Rules, 2013",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        // 3 Stat Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ScStatBox("9", "Chapters", Modifier.weight(1f))
                            ScStatBox(allEntries.size.toString(), "Sections", Modifier.weight(1f))
                            ScStatBox("2013", "Enacted", Modifier.weight(1f))
                        }
                        // Read from start + Act Detail buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { activeEntry = allEntries.firstOrNull() },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("sc_rules_read_start_btn"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Read from start", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showActDetail = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("sc_rules_act_detail_btn"),
                            ) {
                                Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Act Detail", maxLines = 1)
                            }
                        }

                        // Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search sections in this act...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("sc_rules_search_input"),
                        )

                        LibraryLanguageBar(selected = language, onSelect = onLanguageChange)
                    }
                }

                if (!showingSections) {
                    item(key = "chapters_heading") {
                        Text(
                            text = "Chapters",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    items(SupremeCourtRulesData.chapters, key = { it.number }) { ch ->
                        val count = allEntries.count { it.chapter == ch.number }
                        ScChapterCard(
                            chapter = ch,
                            count = count,
                            language = language,
                            isDark = isDark,
                            onClick = { selectedChapter = ch.number },
                        )
                    }
                } else {
                    item(key = "results_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = selectedChapter?.let { chNo ->
                                    val c = SupremeCourtRulesData.chapters.firstOrNull { it.number == chNo }
                                    "Chapter $chNo — ${c?.title(language).orEmpty()} (${filteredEntries.size})"
                                } ?: "Matching Orders & Forms (${filteredEntries.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            if (selectedChapter != null) {
                                OutlinedButton(
                                    onClick = { selectedChapter = null },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text("All Chapters")
                                }
                            }
                        }
                    }
                    items(filteredEntries, key = { it.id }) { entry ->
                        Surface(
                            onClick = { activeEntry = entry },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth().testTag("sc_entry_${entry.id}"),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    LibraryBadgePill(entry.orderNo, Color(0xFF2563EB))
                                    IconButton(onClick = {
                                        bookmarks = SupremeCourtRulesData.toggleBookmark(context, entry.id)
                                    }) {
                                        Icon(
                                            imageVector = if (bookmarks.contains(entry.id)) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = "Bookmark",
                                            tint = if (bookmarks.contains(entry.id)) Color(0xFF2563EB) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = entry.explanation(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showActDetail) {
        ModalBottomSheet(
            onDismissRequest = { showActDetail = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .testTag("sc_rules_detail_modal"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Supreme Court Rules, 2013", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(SupremeCourtRulesData.actDetailSummary.get(language), style = MaterialTheme.typography.bodyMedium)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Official Notification & Source", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(SupremeCourtRulesData.OFFICIAL_CITATION, style = MaterialTheme.typography.bodySmall)
                        Text(SupremeCourtRulesData.OFFICIAL_URL, style = MaterialTheme.typography.bodySmall, color = Color(0xFF2563EB))
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    activeEntry?.let { entry ->
        ModalBottomSheet(
            onDismissRequest = {
                audioReader.stop()
                activeEntry = null
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .testTag("sc_entry_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LibraryBadgePill(entry.orderNo, Color(0xFF2563EB))
                Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                AudioReadControlBar(
                    itemId = entry.id,
                    audioReader = audioReader,
                    language = language,
                    textToRead = entry.audioScript(language),
                    playLabel = "Listen Rule",
                )
                Text(entry.explanation(language), style = MaterialTheme.typography.bodyMedium)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Mandatory Statutory Reference", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                        Text(entry.reference, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            DraftPdfExporter.copyToClipboard(context, entry.orderNo, "${entry.orderNo}: ${entry.title}\n\n${entry.explanation(language)}\n\nRef: ${entry.reference}")
                            scope.launch { snackbarHostState.showSnackbar("Copied ${entry.orderNo}.") }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy")
                    }
                    Button(
                        onClick = {
                            DraftPdfExporter.exportAndSharePdf(context, "SC_Rules_2013_${entry.orderNo}", "${entry.orderNo}: ${entry.title}\n\nEnglish:\n${entry.en}\n\nBengali:\n${entry.bn}\n\nHindi:\n${entry.hi}\n\nReference:\n${entry.reference}")
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share PDF")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ScStatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ScChapterCard(
    chapter: ScRulesChapter,
    count: Int,
    language: AppLanguage,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (isDark) Color(chapter.accentHex).copy(alpha = 0.16f) else Color(chapter.bgHex)
    val accent = Color(chapter.accentHex)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().testTag("sc_chapter_${chapter.number}"),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CHAPTER ${chapter.number}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                    Text(
                        text = chapter.title(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "$count Sec",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open chapter",
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (chapter.subParts.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    chapter.subParts.forEach { sp ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = sp.titleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${sp.sectionCount} Sec · ${sp.rangeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
