package com.example.ui.screens.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import com.example.domain.library.CompareActsRepository
import com.example.domain.library.CompareEntry
import com.example.domain.library.ComparePairId
import com.example.domain.library.CompareStatus
import com.example.domain.library.CompareSummaryStats
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareActsScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onSelectPair: (ComparePairId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val stats = remember { CompareActsRepository.getSummaryStats(context) }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ),
                title = {
                    Column {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "আইন তুলনা (Compare Acts)"
                                AppLanguage.HINDI -> "अधिनियम तुलना (Compare Acts)"
                                AppLanguage.ENGLISH -> "Compare Acts"
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "পুরানো আইন বনাম নতুন সংহিতা"
                                AppLanguage.HINDI -> "पुराने कानून बनाम नई संहिताएं"
                                AppLanguage.ENGLISH -> "Old laws vs. new Sanhitas"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("compare_acts_back_btn"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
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
                    .widthIn(max = 760.dp)
                    .testTag("compare_acts_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "lang") {
                    LibraryLanguageBar(selected = language, onSelect = onLanguageChange)
                }

                items(stats, key = { it.pair.id }) { item ->
                    ComparePairCard(
                        stats = item,
                        language = language,
                        isDark = isDark,
                        onClick = { onSelectPair(item.pair) },
                    )
                }

                item(key = "note") {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "০১/০৭/২০২৪ তারিখ থেকে IPC, CrPC ও IEA-এর পরিবর্তে BNS, BNSS ও BSA কার্যকর হয়েছে। পুরানো বিচারাধীন মামলার ক্ষেত্রে পূর্ববর্তী আইন প্রযোজ্য।"
                                AppLanguage.HINDI -> "01/07/2024 से IPC, CrPC और IEA के स्थान पर BNS, BNSS व BSA लागू हुए हैं। पुराने लंबित मामलों में पूर्व कानून लागू रहते हैं।"
                                AppLanguage.ENGLISH -> "BNS, BNSS & BSA replaced IPC, CrPC & IEA w.e.f. 01/07/2024. Pending pre-01/07/2024 trials continue under the previous codes. Counts reflect loaded reference entries."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparePairCard(
    stats: CompareSummaryStats,
    language: AppLanguage,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val pair = stats.pair
    val badgeBg = if (isDark) Color(pair.badgeTextHex).copy(alpha = 0.2f) else Color(pair.badgeBgHex)
    val badgeFg = if (isDark) Color(pair.badgeTextHex).copy(alpha = 0.95f) else Color(pair.badgeTextHex)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("compare_pair_card_${pair.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(color = badgeBg, shape = RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.SwapHoriz,
                    contentDescription = "${pair.oldCode} to ${pair.newCode}",
                    tint = badgeFg,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = pair.oldCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = badgeFg,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = pair.newCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                    )
                }
                Text(
                    text = "${pair.localizedOldName(language)} → ${pair.localizedNewName(language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${stats.oldCount} old sections · ${stats.newCount} new sections",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium,
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open comparison",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareActsDetailScreen(
    pairId: ComparePairId,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onOpenFullAct: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val audioReader = rememberLegalAudioReader()

    val entries = remember(pairId) { CompareActsRepository.loadEntries(context, pairId) }
    var bookmarks by remember(pairId) { mutableStateOf(CompareActsRepository.getBookmarks(context, pairId)) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var activeEntry by remember { mutableStateOf<CompareEntry?>(null) }
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val accent = Color(pairId.badgeTextHex)

    val filtered = remember(entries, searchQuery, selectedFilter, bookmarks) {
        val base = entries.filter { e ->
            val matchFilter = when (selectedFilter) {
                "KEY" -> e.isHighImpact
                "NEW" -> e.status == CompareStatus.NEW
                "REPEALED" -> e.status == CompareStatus.REPEALED
                "BM" -> bookmarks.contains(e.id)
                else -> true
            }
            matchFilter && e.matchesQuery(searchQuery)
        }
        val q = searchQuery.trim().lowercase()
            .removePrefix(pairId.oldCode.lowercase())
            .removePrefix(pairId.newCode.lowercase())
            .removePrefix("section")
            .removePrefix("sec")
            .trim()
        if (q.isEmpty()) base
        else base.sortedBy { e ->
            when {
                e.newSection.lowercase() == q || e.oldSection.lowercase() == q -> 0
                e.oldSection.lowercase().split(',', '/', '-', ' ').any { it.trim() == q } -> 1
                e.newSection.lowercase().startsWith(q) || e.oldSection.lowercase().startsWith(q) -> 2
                else -> 3
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ),
                title = {
                    Column {
                        Text(
                            text = "${pairId.oldCode} ▸ ${pairId.newCode}",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Text(
                            text = "${filtered.size} entries · Effective ${pairId.effectiveDate}",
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
                        modifier = Modifier.testTag("compare_detail_back_btn"),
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
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .testTag("compare_detail_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "header") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search ${pairId.oldCode} / ${pairId.newCode} section or keyword...") },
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
                            modifier = Modifier.fillMaxWidth().testTag("compare_search_input"),
                        )

                        LibraryLanguageBar(selected = language, onSelect = onLanguageChange)

                        // Quick Jump to Full Act Readers
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onOpenFullAct(pairId.oldActRouteId) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("compare_open_old_btn"),
                            ) {
                                Text("Open ${pairId.oldCode}", maxLines = 1)
                            }
                            Button(
                                onClick = { onOpenFullAct(pairId.newActRouteId) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("compare_open_new_btn"),
                            ) {
                                Text("Open ${pairId.newCode}", maxLines = 1)
                            }
                        }

                        // Filter Chips
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                "ALL" to "All (${entries.size})",
                                "KEY" to "Key",
                                "NEW" to "New",
                                "REPEALED" to "Omitted/Repealed",
                                "BM" to "Saved (${bookmarks.size})",
                            ).forEach { (key, label) ->
                                FilterChip(
                                    selected = selectedFilter == key,
                                    onClick = { selectedFilter = key },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("compare_filter_$key"),
                                )
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            text = "No matching comparison entries found.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 32.dp),
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { entry ->
                        CompareEntryCard(
                            entry = entry,
                            language = language,
                            isDark = isDark,
                            accent = accent,
                            isBookmarked = bookmarks.contains(entry.id),
                            onToggleBookmark = {
                                bookmarks = CompareActsRepository.toggleBookmark(context, pairId, entry.id)
                            },
                            onClick = { activeEntry = entry },
                        )
                    }
                }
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
                    .testTag("compare_detail_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color(pairId.badgeBgHex).copy(alpha = if (isDark) 0.22f else 1f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(pairId.oldCode, style = MaterialTheme.typography.labelSmall, color = accent)
                            Text("Sec. ${entry.oldSection}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = accent)
                    Surface(
                        color = accent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(pairId.newCode, style = MaterialTheme.typography.labelSmall, color = accent)
                            Text("Sec. ${entry.newSection}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                LibraryBadgePill(entry.status.label(language), Color(entry.status.colorHex))

                Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                AudioReadControlBar(
                    itemId = entry.id,
                    audioReader = audioReader,
                    language = language,
                    textToRead = entry.audioScript(language),
                    playLabel = "Listen Comparison",
                )

                Text(
                    text = entry.brief(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Mandatory Statutory Reference", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = accent)
                        Text(entry.reference, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val txt = "${pairId.oldCode} S.${entry.oldSection} ↔ ${pairId.newCode} S.${entry.newSection}\n${entry.title}\n\n${entry.brief(language)}\n\nReference: ${entry.reference}"
                            DraftPdfExporter.copyToClipboard(context, "Compare ${pairId.oldCode}-${pairId.newCode}", txt)
                            scope.launch { snackbarHostState.showSnackbar("Copied comparison.") }
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("compare_copy_btn"),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy")
                    }
                    Button(
                        onClick = {
                            val txt = "${pairId.oldCode} S.${entry.oldSection} ↔ ${pairId.newCode} S.${entry.newSection}\n${entry.title}\n\nEnglish:\n${entry.briefEn}\n\nBengali:\n${entry.briefBn}\n\nHindi:\n${entry.briefHi}\n\nReference:\n${entry.reference}"
                            DraftPdfExporter.exportAndSharePdf(context, "${pairId.oldCode}_${entry.oldSection}_vs_${pairId.newCode}_${entry.newSection}", txt)
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("compare_pdf_btn"),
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
private fun CompareEntryCard(
    entry: CompareEntry,
    language: AppLanguage,
    isDark: Boolean,
    accent: Color,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("compare_entry_${entry.id}"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "${entry.pair.oldCode} ${entry.oldSection}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 1,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Surface(
                        color = accent.copy(alpha = if (isDark) 0.24f else 0.12f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "${entry.pair.newCode} ${entry.newSection}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 1,
                        )
                    }
                    LibraryBadgePill(entry.status.label(language), Color(entry.status.colorHex))
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark",
                        tint = if (isBookmarked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = entry.brief(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
