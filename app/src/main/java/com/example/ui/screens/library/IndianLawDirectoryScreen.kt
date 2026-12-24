package com.example.ui.screens.library

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.audio.rememberLegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.documents.DraftPdfExporter
import com.example.domain.library.DirectoryLanguageMode
import com.example.domain.library.IndianLawDirectoryEntry
import com.example.domain.library.IndianLawDirectoryRepository
import kotlinx.coroutines.launch

private val ACT_FILTERS = listOf("All", "BNS", "BNSS", "BSA", "CONSTITUTION")
private val PUNISHMENT_FILTERS = listOf(
    "All",
    "Death",
    "Life Imprisonment",
    "Imprisonment",
    "Fine",
    "Community Service",
    "Writ Remedy",
)
private val STATUS_FILTERS = listOf("All", "Bailable", "Non-Bailable", "Cognizable", "Non-Cognizable")

private const val BULK_IMPORT_SCHEMA_SAMPLE = """{
  "schemaVersion": "1.0",
  "entries": [
    {
      "id": "bns_309",
      "actCode": "BNS",
      "actName": { "en": "Bharatiya Nyaya Sanhita, 2023", "bn": "ভারতীয় ন্যায় সংহিতা, ২০২৩" },
      "chapter": { "en": "Chapter XVII — Property", "bn": "অধ্যায় ১৭ — সম্পত্তি" },
      "number": "309",
      "kind": "Section",
      "category": "Property Offenses",
      "title": { "en": "Robbery", "bn": "ডাকাতি / ছিনতাই" },
      "exactText": { "en": "...", "bn": "..." },
      "simpleExplanation": { "en": "...", "bn": "..." },
      "subSections": [
        { "label": "309(1)", "text": { "en": "...", "bn": "..." }, "clauses": [] }
      ],
      "explanations": [],
      "illustrations": [],
      "punishment": { "types": ["Imprisonment", "Fine"], "summary": { "en": "...", "bn": "..." } },
      "status": { "bailable": "Non-Bailable", "cognizable": "Cognizable", "triableBy": "Magistrate FC" },
      "oldMapping": { "act": "IPC 1860", "section": "390 / 392", "note": { "en": "...", "bn": "..." } },
      "keywords": ["robbery", "ছিনতাই"],
      "landmarkJudgment": ""
    }
  ]
}"""

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IndianLawDirectoryScreen(
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onBack: () -> Unit,
    initialLanguageMode: DirectoryLanguageMode = DirectoryLanguageMode.BOTH,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val audioReader = rememberLegalAudioReader()

    var allEntries by remember { mutableStateOf(IndianLawDirectoryRepository.loadEntries(context)) }
    var bookmarks by remember { mutableStateOf(IndianLawDirectoryRepository.getBookmarks(context)) }
    var langMode by remember { mutableStateOf(initialLanguageMode) }
    var query by remember { mutableStateOf("") }
    var actFilter by remember { mutableStateOf("All") }
    var categoryFilter by remember { mutableStateOf("All") }
    var punishmentFilter by remember { mutableStateOf("All") }
    var statusFilter by remember { mutableStateOf("All") }
    var bookmarkedOnly by remember { mutableStateOf(false) }
    var showAdvancedFilters by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<IndianLawDirectoryEntry?>(null) }

    val categories = remember(allEntries) {
        listOf("All") + allEntries.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val filteredEntries = remember(
        allEntries, query, actFilter, categoryFilter, punishmentFilter, statusFilter, bookmarkedOnly, bookmarks
    ) {
        IndianLawDirectoryRepository.filterEntries(
            entries = allEntries,
            query = query,
            actFilter = actFilter,
            categoryFilter = categoryFilter,
            punishmentFilter = punishmentFilter,
            statusFilter = statusFilter,
            bookmarkedOnly = bookmarkedOnly,
            bookmarks = bookmarks,
        )
    }

    val activeAdvancedCount = listOf(categoryFilter, punishmentFilter, statusFilter).count { it != "All" }

    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: throw IllegalStateException("Could not read selected file.")
        }.fold(
            onSuccess = { jsonText ->
                val result = IndianLawDirectoryRepository.importJsonFromText(context, jsonText)
                result.fold(
                    onSuccess = { count ->
                        allEntries = IndianLawDirectoryRepository.loadEntries(context)
                        scope.launch {
                            snackbarHostState.showSnackbar("Imported $count section(s) into Indian Law Directory.")
                        }
                    },
                    onFailure = { err ->
                        scope.launch {
                            snackbarHostState.showSnackbar("Import failed: ${err.message ?: "Invalid JSON format"}")
                        }
                    },
                )
            },
            onFailure = { err ->
                scope.launch {
                    snackbarHostState.showSnackbar("Could not open JSON file: ${err.message ?: "Read error"}")
                }
            },
        )
    }

    fun toggleBookmarkWithFeedback(entry: IndianLawDirectoryEntry) {
        val wasSaved = bookmarks.contains(entry.id)
        bookmarks = IndianLawDirectoryRepository.toggleBookmark(context, entry.id)
        scope.launch {
            snackbarHostState.showSnackbar(
                if (wasSaved) "Removed ${entry.actCode} ${entry.number} from Saved"
                else "Saved ${entry.actCode} ${entry.number} for offline reference"
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Indian Law Directory",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${allEntries.size} sections • ${bookmarks.size} saved • EN/BN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            audioReader.stop()
                            onBack()
                        },
                        modifier = Modifier.testTag("directory_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier.testTag("directory_theme_toggle_btn"),
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (isDarkMode) "Switch to light mode" else "Switch to dark mode",
                        )
                    }
                    IconButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier.testTag("directory_import_json_btn"),
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = "Bulk import JSON")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp)
                    .testTag("directory_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Bilingual Mode Switcher
                item {
                    BilingualModeBar(
                        selected = langMode,
                        onSelect = { langMode = it },
                    )
                }

                // Smart Search Bar
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("directory_search_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { query = "" },
                                    modifier = Modifier.testTag("directory_search_clear_btn"),
                                ) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = "Search BNS 103, IPC 302, Article 21, theft, চুরি...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }

                // Act Tabs + Saved Chip + Advanced Filters Toggle
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ACT_FILTERS.forEach { act ->
                            val label = if (act == "CONSTITUTION") "Constitution" else act
                            FilterChip(
                                selected = actFilter == act,
                                onClick = { actFilter = act },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("directory_act_${act.lowercase()}"),
                            )
                        }
                        FilterChip(
                            selected = bookmarkedOnly,
                            onClick = { bookmarkedOnly = !bookmarkedOnly },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (bookmarkedOnly) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text("Saved (${bookmarks.size})", maxLines = 1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("directory_filter_saved"),
                        )
                        FilterChip(
                            selected = showAdvancedFilters || activeAdvancedCount > 0,
                            onClick = { showAdvancedFilters = !showAdvancedFilters },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.FilterList,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = if (activeAdvancedCount > 0) "Filters ($activeAdvancedCount)" else "Filters",
                                    maxLines = 1,
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("directory_toggle_filters"),
                        )
                    }
                }

                // Expandable Category / Punishment / Status Filter Panel
                item {
                    AnimatedVisibility(visible = showAdvancedFilters) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Category, Punishment & Status",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (activeAdvancedCount > 0) {
                                        TextButton(
                                            onClick = {
                                                categoryFilter = "All"
                                                punishmentFilter = "All"
                                                statusFilter = "All"
                                            },
                                            modifier = Modifier.testTag("directory_clear_adv_filters"),
                                        ) {
                                            Text("Reset")
                                        }
                                    }
                                }

                                Text("Category", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    categories.forEach { cat ->
                                        FilterChip(
                                            selected = categoryFilter == cat,
                                            onClick = { categoryFilter = cat },
                                            label = { Text(cat, maxLines = 1) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("directory_cat_${cat.lowercase().replace(" ", "_")}"),
                                        )
                                    }
                                }

                                Text("Punishment Type", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    PUNISHMENT_FILTERS.forEach { p ->
                                        FilterChip(
                                            selected = punishmentFilter == p,
                                            onClick = { punishmentFilter = p },
                                            label = { Text(p, maxLines = 1) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("directory_pun_${p.lowercase().replace(" ", "_")}"),
                                        )
                                    }
                                }

                                Text("Bail & Cognizable Status", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    STATUS_FILTERS.forEach { st ->
                                        FilterChip(
                                            selected = statusFilter == st,
                                            onClick = { statusFilter = st },
                                            label = { Text(st, maxLines = 1) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("directory_status_${st.lowercase()}"),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Result summary header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${filteredEntries.size} matching provision(s)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (query.isNotBlank() || actFilter != "All" || bookmarkedOnly || activeAdvancedCount > 0) {
                            TextButton(
                                onClick = {
                                    query = ""
                                    actFilter = "All"
                                    categoryFilter = "All"
                                    punishmentFilter = "All"
                                    statusFilter = "All"
                                    bookmarkedOnly = false
                                },
                                modifier = Modifier.testTag("directory_reset_all_btn"),
                            ) {
                                Text("Clear all")
                            }
                        }
                    }
                }

                // Empty State
                if (filteredEntries.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Gavel,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp),
                                )
                                Text(
                                    text = if (bookmarkedOnly && bookmarks.isEmpty()) {
                                        "No saved sections yet"
                                    } else {
                                        "No matching sections found"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Try searching 'BNS 103', 'IPC 302', 'Article 21', 'theft', 'চুরি', or import additional sections via JSON.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                OutlinedButton(
                                    onClick = {
                                        query = ""
                                        actFilter = "All"
                                        categoryFilter = "All"
                                        punishmentFilter = "All"
                                        statusFilter = "All"
                                        bookmarkedOnly = false
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text("Reset Filters")
                                }
                            }
                        }
                    }
                } else {
                    items(filteredEntries, key = { it.id }) { entry ->
                        DirectoryEntryCard(
                            entry = entry,
                            langMode = langMode,
                            isBookmarked = bookmarks.contains(entry.id),
                            onToggleBookmark = { toggleBookmarkWithFeedback(entry) },
                            onClick = { selectedEntry = entry },
                        )
                    }
                }

                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }

    // Detail ModalBottomSheet
    val currentDetail = selectedEntry
    if (currentDetail != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                audioReader.stop()
                selectedEntry = null
            },
            sheetState = sheetState,
        ) {
            DirectoryEntryDetailSheet(
                entry = currentDetail,
                langMode = langMode,
                onLangModeChange = { langMode = it },
                isBookmarked = bookmarks.contains(currentDetail.id),
                audioReader = audioReader,
                onToggleBookmark = { toggleBookmarkWithFeedback(currentDetail) },
                onCopy = {
                    DraftPdfExporter.copyToClipboard(
                        context,
                        "${currentDetail.actCode} ${currentDetail.number}",
                        currentDetail.formatShareText(langMode),
                    )
                    scope.launch {
                        snackbarHostState.showSnackbar("Copied ${currentDetail.actCode} ${currentDetail.number}")
                    }
                },
                onShare = {
                    DraftPdfExporter.sharePlainText(
                        context,
                        "${currentDetail.actCode} ${currentDetail.number} — ${currentDetail.title.en}",
                        currentDetail.formatShareText(langMode),
                    )
                },
                onExportPdf = {
                    val res = DraftPdfExporter.exportAndSharePdf(
                        context,
                        "${currentDetail.actCode} ${currentDetail.number} — ${currentDetail.title.en}",
                        currentDetail.formatShareText(langMode),
                    )
                    res.onFailure { err ->
                        scope.launch {
                            snackbarHostState.showSnackbar("PDF export failed: ${err.message ?: "Error"}")
                        }
                    }
                },
            )
        }
    }

    // Bulk JSON Import + Schema Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Bulk Import Legal JSON", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Import any JSON file matching schema v1.0 (either {\"entries\": [...]} or a raw JSON array). Imported sections merge offline with the built-in directory.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = BULK_IMPORT_SCHEMA_SAMPLE,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            modifier = Modifier.padding(10.dp),
                            maxLines = 14,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            DraftPdfExporter.copyToClipboard(
                                context,
                                "Indian Law Directory JSON Schema",
                                BULK_IMPORT_SCHEMA_SAMPLE,
                            )
                            scope.launch {
                                snackbarHostState.showSnackbar("JSON schema template copied to clipboard")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("directory_copy_schema_btn"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Copy JSON Schema Template")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showImportDialog = false
                        jsonPickerLauncher.launch(arrayOf("application/json", "text/plain"))
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("directory_choose_json_file_btn"),
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Select JSON File")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showImportDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Close")
                }
            },
        )
    }
}

@Composable
private fun BilingualModeBar(
    selected: DirectoryLanguageMode,
    onSelect: (DirectoryLanguageMode) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val entries = listOf(
            DirectoryLanguageMode.ENGLISH to "directory_lang_en",
            DirectoryLanguageMode.BENGALI to "directory_lang_bn",
            DirectoryLanguageMode.BOTH to "directory_lang_both",
        )
        entries.forEach { (mode, tag) ->
            FilterChip(
                selected = selected == mode,
                onClick = { onSelect(mode) },
                label = {
                    Text(
                        text = mode.label,
                        fontWeight = if (selected == mode) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag(tag),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DirectoryEntryCard(
    entry: IndianLawDirectoryEntry,
    langMode: DirectoryLanguageMode,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
) {
    val accent = actAccentColor(entry.actCode)
    val shortRef = when {
        entry.number.startsWith("Article", ignoreCase = true) ->
            entry.number.replaceFirst(Regex("^Article\\s*", RegexOption.IGNORE_CASE), "Art. ")
        entry.kind.equals("Article", ignoreCase = true) -> "Art. ${entry.number}"
        else -> "${entry.actCode} ${entry.number}"
    }

    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("directory_entry_${entry.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f).padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LibraryBadgePill(text = shortRef, color = accent)
                    if (entry.oldMapping.section.isNotBlank()) {
                        LibraryBadgePill(
                            text = "↔ ${entry.oldMapping.act.substringBefore(" ")} ${entry.oldMapping.section}",
                            color = Color(0xFF5D4C86),
                        )
                    }
                    if (entry.status.bailable.isNotBlank()) {
                        val statusColor = if (entry.status.bailable.equals("Bailable", ignoreCase = true)) {
                            Color(0xFF2E6B4F)
                        } else if (entry.status.bailable.equals("Non-Bailable", ignoreCase = true)) {
                            Color(0xFFA22C34)
                        } else {
                            Color(0xFF456280)
                        }
                        LibraryBadgePill(text = entry.status.bailable, color = statusColor)
                    }
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("directory_bookmark_${entry.id}"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark section",
                        tint = if (isBookmarked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                modifier = Modifier.padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = entry.title.get(langMode),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = entry.simpleExplanation.get(langMode),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (langMode == DirectoryLanguageMode.BOTH) 5 else 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = entry.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${entry.subSections.size} sub-sec • ${entry.status.cognizable.ifBlank { entry.kind }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DirectoryEntryDetailSheet(
    entry: IndianLawDirectoryEntry,
    langMode: DirectoryLanguageMode,
    onLangModeChange: (DirectoryLanguageMode) -> Unit,
    isBookmarked: Boolean,
    audioReader: com.example.core.audio.LegalAudioReader,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onExportPdf: () -> Unit,
) {
    val accent = actAccentColor(entry.actCode)
    val ttsLanguage = if (langMode == DirectoryLanguageMode.BENGALI) AppLanguage.BANGLA else AppLanguage.ENGLISH
    val speechBody = remember(entry, langMode) {
        buildString {
            append("${entry.actCode} ${entry.number}. ${entry.title.get(ttsLangToMode(ttsLanguage))}. ")
            append(entry.simpleExplanation.get(ttsLangToMode(ttsLanguage)))
            append(". Punishment: ${entry.punishment.summary.get(ttsLangToMode(ttsLanguage))}")
        }
    }

    LaunchedEffect(entry.id) {
        audioReader.clearMessage()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hierarchy breadcrumb
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "${entry.actName.get(if (langMode == DirectoryLanguageMode.BENGALI) DirectoryLanguageMode.BENGALI else DirectoryLanguageMode.ENGLISH)}  ›  ${entry.chapter.get(if (langMode == DirectoryLanguageMode.BENGALI) DirectoryLanguageMode.BENGALI else DirectoryLanguageMode.ENGLISH)}",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
            )
            val headingRef = if (entry.number.startsWith(entry.kind, ignoreCase = true)) {
                entry.number
            } else {
                "${entry.kind} ${entry.number}"
            }
            Text(
                text = "$headingRef — ${entry.title.get(langMode)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }

        // Bilingual toggle inside sheet
        BilingualModeBar(selected = langMode, onSelect = onLangModeChange)

        // Old Mapping Comparison Card
        if (entry.oldMapping.section.isNotBlank()) {
            Surface(
                color = Color(0xFF5D4C86).copy(alpha = 0.11f),
                border = BorderStroke(0.5.dp, Color(0xFF5D4C86).copy(alpha = 0.35f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                        contentDescription = null,
                        tint = Color(0xFF5D4C86),
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${entry.actCode} ${entry.number}  ↔  ${entry.oldMapping.act} ${entry.oldMapping.section}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5D4C86),
                        )
                        if (entry.oldMapping.note.en.isNotBlank()) {
                            Text(
                                text = entry.oldMapping.note.get(langMode),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // Action Bar: Bookmark / Copy / Share / PDF
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onToggleBookmark,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("directory_detail_bookmark_btn"),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(if (isBookmarked) "Saved" else "Save", maxLines = 1)
            }
            OutlinedButton(
                onClick = onCopy,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("directory_detail_copy_btn"),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Copy", maxLines = 1)
            }
            OutlinedButton(
                onClick = onShare,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("directory_detail_share_btn"),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Share", maxLines = 1)
            }
            OutlinedButton(
                onClick = onExportPdf,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("directory_detail_pdf_btn"),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("PDF", maxLines = 1)
            }
        }

        // Audio Read-Aloud Control
        AudioReadControlBar(
            itemId = "dir_${entry.id}",
            audioReader = audioReader,
            language = ttsLanguage,
            textToRead = speechBody,
        )

        // Status & Punishment Grid
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Classification & Punishment", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (entry.status.bailable.isNotBlank()) {
                        LibraryBadgePill(entry.status.bailable, if (entry.status.bailable.equals("Bailable", true)) Color(0xFF2E6B4F) else Color(0xFFA22C34))
                    }
                    if (entry.status.cognizable.isNotBlank()) {
                        LibraryBadgePill(entry.status.cognizable, Color(0xFF1A4F8B))
                    }
                    if (entry.status.triableBy.isNotBlank()) {
                        LibraryBadgePill("Triable: ${entry.status.triableBy}", Color(0xFF6B5326))
                    }
                    entry.punishment.types.forEach { pt ->
                        LibraryBadgePill(pt, Color(0xFF4F5D75))
                    }
                }
                Text(
                    text = entry.punishment.summary.get(langMode),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        // Exact Legal Text
        DetailSectionBlock(
            title = "Exact Legal Text (মূল আইন)",
            body = entry.exactText.get(langMode),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        )

        // Simplified Explanation
        DetailSectionBlock(
            title = "Simplified Explanation (সহজ ব্যাখ্যা)",
            body = entry.simpleExplanation.get(langMode),
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        )

        // Sub-sections & Clauses Tree
        if (entry.subSections.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Sub-sections (উপধারা) & Clauses",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                entry.subSections.forEach { ss ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            LibraryBadgePill(text = ss.label, color = accent)
                            Text(text = ss.text.get(langMode), style = MaterialTheme.typography.bodyMedium)
                            if (ss.clauses.isNotEmpty()) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                                ss.clauses.forEach { cl ->
                                    Text(
                                        text = "• ${cl.label} ${cl.text.get(langMode)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Explanations
        if (entry.explanations.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Explanations (ব্যাখ্যা)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                entry.explanations.forEachIndexed { idx, ex ->
                    DetailSectionBlock(
                        title = "Explanation ${idx + 1}",
                        body = ex.get(langMode),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    )
                }
            }
        }

        // Illustrations
        if (entry.illustrations.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Illustrations (উদাহরণ)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                entry.illustrations.forEachIndexed { idx, ill ->
                    DetailSectionBlock(
                        title = "Illustration ${idx + 1}",
                        body = ill.get(langMode),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    )
                }
            }
        }

        // Landmark Judgment
        if (entry.landmarkJudgment.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF8C5D19).copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Landmark Judgment",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8C5D19),
                    )
                    Text(text = entry.landmarkJudgment, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun DetailSectionBlock(
    title: String,
    body: String,
    containerColor: Color,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun ttsLangToMode(lang: AppLanguage): DirectoryLanguageMode = when (lang) {
    AppLanguage.BANGLA -> DirectoryLanguageMode.BENGALI
    else -> DirectoryLanguageMode.ENGLISH
}

private fun actAccentColor(actCode: String): Color = when (actCode.uppercase()) {
    "BNS" -> Color(0xFF1A4F8B)
    "BNSS" -> Color(0xFF2E6B4F)
    "BSA" -> Color(0xFF8C5D19)
    "CONSTITUTION" -> Color(0xFF9C2F39)
    else -> Color(0xFF456280)
}
