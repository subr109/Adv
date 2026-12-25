package com.example.ui.screens.library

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.domain.library.IpcChapter
import com.example.domain.library.IpcReferenceDataset
import com.example.domain.library.IpcReferenceRepository
import com.example.domain.library.IpcSectionEntry
import com.example.domain.library.IpcSectionFlag
import com.example.domain.library.IpcStateAmendment
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IpcReferenceScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val dataset = remember { IpcReferenceRepository.loadDataset(context) }
    var bookmarks by remember { mutableStateOf(IpcReferenceRepository.getBookmarks(context)) }
    var selectedTab by remember { mutableIntStateOf(0) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedChapter by remember { mutableStateOf<String?>(null) }
    var selectedFlag by remember { mutableStateOf<IpcSectionFlag?>(null) }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var activeSection by remember { mutableStateOf<IpcSectionEntry?>(null) }

    val audioReader = remember { LegalAudioReader(context) }
    val isSpeaking by audioReader.isSpeaking.collectAsState()
    val activeAudioItemId by audioReader.activeItemId.collectAsState()

    DisposableEffect(Unit) {
        onDispose { audioReader.shutdown() }
    }

    val chapterMap = remember(dataset) { dataset.chapters.associateBy { it.code } }

    val filteredSections = remember(
        dataset,
        searchQuery,
        selectedChapter,
        selectedFlag,
        onlyBookmarked,
        bookmarks,
    ) {
        IpcReferenceRepository.filterSections(
            dataset = dataset,
            query = searchQuery,
            chapterCode = selectedChapter,
            flag = selectedFlag,
            onlyBookmarked = onlyBookmarked,
            bookmarks = bookmarks,
        )
    }

    val screenTitle = when (language) {
        AppLanguage.BANGLA -> "ভারতীয় দণ্ডবিধি (১–৫১১)"
        AppLanguage.HINDI -> "भारतीय दंड संहिता (1–511)"
        AppLanguage.ENGLISH -> "IPC 1860 Reference (1–511)"
    }
    val screenSubtitle = "${dataset.actCitation} • Assent: ${dataset.assentDate}"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(screenTitle, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = screenSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ipc_ref_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 780.dp),
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "ধারা (${dataset.sections.size})"
                                    AppLanguage.HINDI -> "धाराएं (${dataset.sections.size})"
                                    AppLanguage.ENGLISH -> "Sections (${dataset.sections.size})"
                                },
                                maxLines = 1,
                            )
                        },
                        modifier = Modifier.testTag("ipc_tab_sections"),
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "রাজ্য সংশোধনী"
                                    AppLanguage.HINDI -> "राज्य संशोधन"
                                    AppLanguage.ENGLISH -> "State Amend."
                                },
                                maxLines = 1,
                            )
                        },
                        modifier = Modifier.testTag("ipc_tab_state_amend"),
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "অধ্যায় (${dataset.chapters.size})"
                                    AppLanguage.HINDI -> "अध्याय (${dataset.chapters.size})"
                                    AppLanguage.ENGLISH -> "Chapters (${dataset.chapters.size})"
                                },
                                maxLines = 1,
                            )
                        },
                        modifier = Modifier.testTag("ipc_tab_chapters"),
                    )
                }

                when (selectedTab) {
                    0 -> IpcSectionsTab(
                        dataset = dataset,
                        chapterMap = chapterMap,
                        filteredSections = filteredSections,
                        language = language,
                        onLanguageChange = onLanguageChange,
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        selectedChapter = selectedChapter,
                        onSelectChapter = { selectedChapter = it },
                        selectedFlag = selectedFlag,
                        onSelectFlag = { selectedFlag = it },
                        onlyBookmarked = onlyBookmarked,
                        onToggleOnlyBookmarked = { onlyBookmarked = !onlyBookmarked },
                        bookmarks = bookmarks,
                        isSpeaking = isSpeaking,
                        activeAudioItemId = activeAudioItemId,
                        onToggleBookmark = { key ->
                            bookmarks = IpcReferenceRepository.toggleBookmark(context, key)
                        },
                        onToggleAudio = { sec ->
                            val chTitle = chapterMap[sec.chapter]?.title(language).orEmpty()
                            audioReader.togglePlay(sec.id, sec.audioScript(language, chTitle), language)
                        },
                        onOpenSection = { activeSection = it },
                    )
                    1 -> IpcStateAmendmentsTab(
                        dataset = dataset,
                        language = language,
                        onOpenAmendment = { amend ->
                            val key = amend.firstSectionKey()
                            val found = key?.let { k -> dataset.sections.firstOrNull { it.section.equals(k, ignoreCase = true) } }
                            if (found != null) {
                                activeSection = found
                            } else if (key != null) {
                                searchQuery = key
                                selectedChapter = null
                                selectedFlag = null
                                selectedTab = 0
                            }
                        },
                    )
                    2 -> IpcChaptersTab(
                        dataset = dataset,
                        language = language,
                        onJumpToChapter = { code ->
                            selectedChapter = code
                            selectedFlag = null
                            onlyBookmarked = false
                            searchQuery = ""
                            selectedTab = 0
                        },
                    )
                }
            }
        }
    }

    val sheetEntry = activeSection
    if (sheetEntry != null) {
        IpcSectionDetailSheet(
            entry = sheetEntry,
            chapter = chapterMap[sheetEntry.chapter],
            language = language,
            onLanguageChange = onLanguageChange,
            isBookmarked = bookmarks.contains(sheetEntry.section),
            onToggleBookmark = {
                bookmarks = IpcReferenceRepository.toggleBookmark(context, sheetEntry.section)
            },
            audioReader = audioReader,
            onMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            onDismiss = { activeSection = null },
        )
    }
}

@Composable
private fun IpcSectionsTab(
    dataset: IpcReferenceDataset,
    chapterMap: Map<String, IpcChapter>,
    filteredSections: List<IpcSectionEntry>,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedChapter: String?,
    onSelectChapter: (String?) -> Unit,
    selectedFlag: IpcSectionFlag?,
    onSelectFlag: (IpcSectionFlag?) -> Unit,
    onlyBookmarked: Boolean,
    onToggleOnlyBookmarked: () -> Unit,
    bookmarks: Set<String>,
    isSpeaking: Boolean,
    activeAudioItemId: String?,
    onToggleBookmark: (String) -> Unit,
    onToggleAudio: (IpcSectionEntry) -> Unit,
    onOpenSection: (IpcSectionEntry) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ipc_sections_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp, top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "ipc_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LibraryLanguageBar(selected = language, onSelect = onLanguageChange)

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0x186B5368)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ipc_info_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = Color(0xFF6B5368),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = dataset.sourceNote(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "IPC ধারা (যেমন 302, 498A), BNS বা শব্দ খুঁজুন..."
                                AppLanguage.HINDI -> "IPC धारा (जैसे 302, 498A), BNS या शब्द खोजें..."
                                AppLanguage.ENGLISH -> "Search IPC 302, 498A, BNS 103, or keyword..."
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ipc_search_input"),
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedFlag == null && !onlyBookmarked && selectedChapter == null,
                            onClick = {
                                onSelectFlag(null)
                                onSelectChapter(null)
                                if (onlyBookmarked) onToggleOnlyBookmarked()
                            },
                            label = { Text("All (${dataset.sections.size})") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ipc_filter_all"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = onlyBookmarked,
                            onClick = onToggleOnlyBookmarked,
                            leadingIcon = {
                                Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("Saved (${bookmarks.size})") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ipc_filter_saved"),
                        )
                    }
                    items(IpcSectionFlag.entries) { flag ->
                        val isSel = selectedFlag == flag
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectFlag(if (isSel) null else flag) },
                            label = { Text(flag.label(language), maxLines = 1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ipc_flag_${flag.key.lowercase()}"),
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(dataset.chapters) { ch ->
                        val isSel = selectedChapter == ch.code
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectChapter(if (isSel) null else ch.code) },
                            label = { Text("Ch.${ch.code} (${ch.range})", maxLines = 1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ipc_ch_chip_${ch.code}"),
                        )
                    }
                }

                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "${filteredSections.size}টি ধারা দেখাচ্ছে • মোট ${dataset.sections.size}টি এন্ট্রি (${dataset.chapters.size}টি অধ্যায়)"
                        AppLanguage.HINDI -> "${filteredSections.size} धाराएं दिख रही हैं • कुल ${dataset.sections.size} प्रविष्टियां (${dataset.chapters.size} अध्याय)"
                        AppLanguage.ENGLISH -> "Showing ${filteredSections.size} of ${dataset.sections.size} entries • ${dataset.chapters.size} Chapters"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (filteredSections.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "কোনো IPC ধারা পাওয়া যায়নি। অন্য ধারা নম্বর বা শব্দ দিয়ে চেষ্টা করুন।"
                            AppLanguage.HINDI -> "कोई IPC धारा नहीं मिली। अन्य धारा संख्या या शब्द से खोजें।"
                            AppLanguage.ENGLISH -> "No matching IPC section found. Try another section number (e.g. 302, 498A) or keyword."
                        },
                        modifier = Modifier.padding(18.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        } else {
            items(filteredSections, key = { it.section }) { sec ->
                IpcSectionCard(
                    entry = sec,
                    chapter = chapterMap[sec.chapter],
                    language = language,
                    isBookmarked = bookmarks.contains(sec.section),
                    isPlayingAudio = isSpeaking && activeAudioItemId == sec.id,
                    onToggleBookmark = { onToggleBookmark(sec.section) },
                    onToggleAudio = { onToggleAudio(sec) },
                    onClick = { onOpenSection(sec) },
                )
            }
        }
    }
}

@Composable
private fun IpcSectionCard(
    entry: IpcSectionEntry,
    chapter: IpcChapter?,
    language: AppLanguage,
    isBookmarked: Boolean,
    isPlayingAudio: Boolean,
    onToggleBookmark: () -> Unit,
    onToggleAudio: () -> Unit,
    onClick: () -> Unit,
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ipc_sec_card_${entry.section}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LibraryBadgePill(text = "IPC ${entry.section}", color = Color(0xFF6B5368))
                if (entry.bns.isNotBlank()) {
                    LibraryBadgePill(text = entry.bns, color = Color(0xFF1A4F8B))
                }
                entry.flags.take(2).forEach { flag ->
                    LibraryBadgePill(text = flag.label(language), color = ipcFlagColorFor(flag))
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
                text = buildString {
                    append("Ch. ${entry.chapter}: ${chapter?.title(language).orEmpty()}")
                    if (entry.punishment.isNotBlank()) {
                        append(" • ${entry.punishment}")
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = entry.brief(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleAudio,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ipc_sec_audio_${entry.section}"),
                    ) {
                        Icon(
                            imageVector = if (isPlayingAudio) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isPlayingAudio) "Stop audio" else "Listen aloud",
                            tint = if (isPlayingAudio) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = if (isPlayingAudio) "Playing (${language.nativeName})..." else language.nativeName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPlayingAudio) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("ipc_sec_bookmark_${entry.section}"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Save section",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun IpcStateAmendmentsTab(
    dataset: IpcReferenceDataset,
    language: AppLanguage,
    onOpenAmendment: (IpcStateAmendment) -> Unit,
) {
    val repealedCount = remember(dataset) {
        dataset.sections.count { it.flags.contains(IpcSectionFlag.REPEALED) || it.flags.contains(IpcSectionFlag.OMITTED) }
    }
    val judicialCount = remember(dataset) {
        dataset.sections.count { it.flags.contains(IpcSectionFlag.JUDICIAL_NOTE) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ipc_state_amend_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "PDF-এ অন্তর্ভুক্ত ১২টি রাজ্য সংশোধনী"
                            AppLanguage.HINDI -> "PDF में शामिल 12 राज्य संशोधन"
                            AppLanguage.ENGLISH -> "12 State Amendments from Attached PDF"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Also flagged: $repealedCount repealed/omitted entries & $judicialCount judicial notes (e.g. S.124A, S.303, S.309, S.375, S.377, S.497). Tap any card to open the corresponding IPC section.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        items(dataset.stateAmendments) { amend ->
            ElevatedCard(
                onClick = { onOpenAmendment(amend) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ipc_state_card_${amend.state.replace(" ", "_").lowercase()}"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LibraryBadgePill(text = amend.state, color = Color(0xFF0F6B78))
                        LibraryBadgePill(text = amend.section, color = Color(0xFF6B5368))
                    }
                    Text(
                        text = amend.act,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = amend.summary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun IpcChaptersTab(
    dataset: IpcReferenceDataset,
    language: AppLanguage,
    onJumpToChapter: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ipc_chapters_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = when (language) {
                    AppLanguage.BANGLA -> "সকল ২৬টি অধ্যায় (I–XXIII, VA, IXA, XXA সহ)"
                    AppLanguage.HINDI -> "सभी 26 अध्याय (I–XXIII, VA, IXA, XXA सहित)"
                    AppLanguage.ENGLISH -> "All 26 Chapters (I–XXIII incl. VA, IXA, XXA)"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }
        items(dataset.chapters) { ch ->
            val count = remember(dataset, ch.code) {
                dataset.sections.count { it.chapter == ch.code }
            }
            ElevatedCard(
                onClick = { onJumpToChapter(ch.code) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ipc_ch_card_${ch.code}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LibraryBadgePill(text = "Ch. ${ch.code}", color = Color(0xFF6B5368))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ch.title(language),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${ch.rangeLabel} • $count entries",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}
