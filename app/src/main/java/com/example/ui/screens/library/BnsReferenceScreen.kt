package com.example.ui.screens.library

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.domain.library.BnsChapter
import com.example.domain.library.BnsIpcMapping
import com.example.domain.library.BnsReferenceDataset
import com.example.domain.library.BnsReferenceRepository
import com.example.domain.library.BnsSectionEntry
import com.example.domain.library.BnsSectionFlag
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BnsReferenceScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val dataset = remember { BnsReferenceRepository.loadDataset(context) }
    var bookmarks by remember { mutableStateOf(BnsReferenceRepository.getBookmarks(context)) }
    var selectedTab by remember { mutableIntStateOf(0) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedChapter by remember { mutableStateOf<Int?>(null) }
    var selectedFlag by remember { mutableStateOf<BnsSectionFlag?>(null) }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var activeSection by remember { mutableStateOf<BnsSectionEntry?>(null) }

    val audioReader = remember { LegalAudioReader(context) }
    val isSpeaking by audioReader.isSpeaking.collectAsState()
    val activeAudioItemId by audioReader.activeItemId.collectAsState()

    DisposableEffect(Unit) {
        onDispose { audioReader.shutdown() }
    }

    val chapterMap = remember(dataset) { dataset.chapters.associateBy { it.number } }

    val filteredSections = remember(
        dataset,
        searchQuery,
        selectedChapter,
        selectedFlag,
        onlyBookmarked,
        bookmarks,
    ) {
        BnsReferenceRepository.filterSections(
            dataset = dataset,
            query = searchQuery,
            chapter = selectedChapter,
            flag = selectedFlag,
            onlyBookmarked = onlyBookmarked,
            bookmarks = bookmarks,
        )
    }

    val screenTitle = when (language) {
        AppLanguage.BANGLA -> "ভারতীয় ন্যায় সংহিতা (১–৩৫৮)"
        AppLanguage.HINDI -> "भारतीय न्याय संहिता (1–358)"
        AppLanguage.ENGLISH -> "BNS 2023 Reference (1–358)"
    }
    val screenSubtitle = "${dataset.actCitation} • Effective: ${dataset.effectiveDate}"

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("bns_ref_back_btn")) {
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
                        modifier = Modifier.testTag("bns_tab_sections"),
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "IPC → BNS"
                                    AppLanguage.HINDI -> "IPC → BNS"
                                    AppLanguage.ENGLISH -> "IPC → BNS Map"
                                },
                                maxLines = 1,
                            )
                        },
                        modifier = Modifier.testTag("bns_tab_mapping"),
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "অধ্যায় ও উৎস"
                                    AppLanguage.HINDI -> "अध्याय व स्रोत"
                                    AppLanguage.ENGLISH -> "Chapters & Sources"
                                },
                                maxLines = 1,
                            )
                        },
                        modifier = Modifier.testTag("bns_tab_sources"),
                    )
                }

                when (selectedTab) {
                    0 -> BnsSectionsTab(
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
                        onToggleBookmark = { secNo ->
                            bookmarks = BnsReferenceRepository.toggleBookmark(context, secNo)
                        },
                        onToggleAudio = { sec ->
                            val chTitle = chapterMap[sec.chapter]?.title(language).orEmpty()
                            audioReader.togglePlay(sec.id, sec.audioScript(language, chTitle), language)
                        },
                        onOpenSection = { activeSection = it },
                    )
                    1 -> BnsIpcMappingTab(
                        dataset = dataset,
                        language = language,
                        onOpenMapping = { mapping ->
                            val targetNo = extractFirstSectionNumber(mapping.bns)
                            val found = targetNo?.let { num -> dataset.sections.firstOrNull { it.section == num } }
                            if (found != null) {
                                activeSection = found
                            } else {
                                searchQuery = mapping.ipc
                                selectedTab = 0
                            }
                        },
                    )
                    2 -> BnsChaptersAndSourcesTab(
                        dataset = dataset,
                        language = language,
                        onJumpToChapter = { chapterNo ->
                            selectedChapter = chapterNo
                            selectedFlag = null
                            onlyBookmarked = false
                            searchQuery = ""
                            selectedTab = 0
                        },
                        onOpenUrl = { url ->
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }.onFailure {
                                scope.launch { snackbarHostState.showSnackbar("No browser available to open link.") }
                            }
                        },
                    )
                }
            }
        }
    }

    val sheetEntry = activeSection
    if (sheetEntry != null) {
        BnsSectionDetailSheet(
            entry = sheetEntry,
            chapter = chapterMap[sheetEntry.chapter],
            language = language,
            onLanguageChange = onLanguageChange,
            isBookmarked = bookmarks.contains(sheetEntry.section),
            onToggleBookmark = {
                bookmarks = BnsReferenceRepository.toggleBookmark(context, sheetEntry.section)
            },
            audioReader = audioReader,
            onMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            onDismiss = { activeSection = null },
        )
    }
}

@Composable
private fun BnsSectionsTab(
    dataset: BnsReferenceDataset,
    chapterMap: Map<Int, BnsChapter>,
    filteredSections: List<BnsSectionEntry>,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedChapter: Int?,
    onSelectChapter: (Int?) -> Unit,
    selectedFlag: BnsSectionFlag?,
    onSelectFlag: (BnsSectionFlag?) -> Unit,
    onlyBookmarked: Boolean,
    onToggleOnlyBookmarked: () -> Unit,
    bookmarks: Set<Int>,
    isSpeaking: Boolean,
    activeAudioItemId: String?,
    onToggleBookmark: (Int) -> Unit,
    onToggleAudio: (BnsSectionEntry) -> Unit,
    onOpenSection: (BnsSectionEntry) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("bns_sections_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp, top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "bns_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LibraryLanguageBar(selected = language, onSelect = onLanguageChange)

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0x181A4F8B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bns_range_info_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = Color(0xFF1A4F8B),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = dataset.rangeNote(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "BNS ধারা, IPC নম্বর, শিরোনাম বা শব্দ খুঁজুন..."
                                AppLanguage.HINDI -> "BNS धारा, IPC नंबर, शीर्षक या शब्द खोजें..."
                                AppLanguage.ENGLISH -> "Search BNS 1–358, IPC (e.g. 302, 420), or keyword..."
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
                        .testTag("bns_search_input"),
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
                                .testTag("bns_filter_all"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = onlyBookmarked,
                            onClick = onToggleOnlyBookmarked,
                            leadingIcon = { Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Saved (${bookmarks.size})") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("bns_filter_saved"),
                        )
                    }
                    items(BnsSectionFlag.entries) { flag ->
                        val isSel = selectedFlag == flag
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectFlag(if (isSel) null else flag) },
                            label = { Text(flag.label(language), maxLines = 1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("bns_flag_${flag.key.lowercase()}"),
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(dataset.chapters) { ch ->
                        val isSel = selectedChapter == ch.number
                        FilterChip(
                            selected = isSel,
                            onClick = { onSelectChapter(if (isSel) null else ch.number) },
                            label = { Text("Ch.${ch.number} (${ch.start}–${ch.end})", maxLines = 1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("bns_ch_chip_${ch.number}"),
                        )
                    }
                }

                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "${filteredSections.size}টি ধারা দেখাচ্ছে • মোট ৩৫৮টি ধারা (২০টি অধ্যায়)"
                        AppLanguage.HINDI -> "${filteredSections.size} धाराएं दिख रही हैं • कुल 358 धाराएं (20 अध्याय)"
                        AppLanguage.ENGLISH -> "Showing ${filteredSections.size} of ${dataset.sections.size} sections • 20 Chapters"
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
                            AppLanguage.BANGLA -> "কোনো ধারা পাওয়া যায়নি। মনে রাখবেন, BNS ২০২৩-এ কেবল ১–৩৫৮ ধারা রয়েছে।"
                            AppLanguage.HINDI -> "कोई धारा नहीं मिली। ध्यान दें, BNS 2023 में केवल धारा 1–358 हैं।"
                            AppLanguage.ENGLISH -> "No matching section found. Note: BNS 2023 officially contains Sections 1–358 only."
                        },
                        modifier = Modifier.padding(18.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        } else {
            items(filteredSections, key = { it.section }) { sec ->
                BnsSectionCard(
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
private fun BnsSectionCard(
    entry: BnsSectionEntry,
    chapter: BnsChapter?,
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
            .testTag("bns_sec_card_${entry.section}"),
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
                LibraryBadgePill(text = "BNS ${entry.section}", color = Color(0xFF1A4F8B))
                LibraryBadgePill(text = entry.ipcLabel(language), color = Color(0xFF6A3D9A))
                entry.flags.take(2).forEach { flag ->
                    LibraryBadgePill(text = flag.label(language), color = flagColorFor(flag))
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
                text = "Ch. ${entry.chapter}: ${chapter?.title(language).orEmpty()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = entry.brief(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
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
                            .testTag("bns_sec_audio_${entry.section}"),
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
                    modifier = Modifier.testTag("bns_sec_bookmark_${entry.section}"),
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
private fun BnsIpcMappingTab(
    dataset: BnsReferenceDataset,
    language: AppLanguage,
    onOpenMapping: (BnsIpcMapping) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("bns_mapping_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "PDF পৃষ্ঠা ৪ অনুযায়ী ২৯টি গুরুত্বপূর্ণ পুরোনো IPC → নতুন BNS মিল। কোনো সারিতে ট্যাপ করলে সংশ্লিষ্ট BNS ধারার বিস্তারিত খুলবে।"
                        AppLanguage.HINDI -> "PDF पृष्ठ 4 के अनुसार 29 प्रमुख पुरानी IPC → नई BNS तुलना। किसी भी पंक्ति पर टैप करें और संबंधित BNS धारा देखें।"
                        AppLanguage.ENGLISH -> "29 key old IPC → new BNS mappings from your PDF reference guide. Tap any row to open the matching BNS section."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }
        items(dataset.ipcMappings) { mapping ->
            ElevatedCard(
                onClick = { onOpenMapping(mapping) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bns_map_row_${mapping.ipc}_${mapping.bns}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LibraryBadgePill(text = "IPC ${mapping.ipc}", color = Color(0xFF6B5368))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "maps to",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            LibraryBadgePill(text = "BNS ${mapping.bns}", color = Color(0xFF1A4F8B))
                        }
                        Text(
                            text = mapping.topic(language),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BnsChaptersAndSourcesTab(
    dataset: BnsReferenceDataset,
    language: AppLanguage,
    onJumpToChapter: (Int) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("bns_sources_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x1FB3261E)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = null,
                        tint = Color(0xFFB3261E),
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "ধারা ১০৬(২) স্থগিত আছে (S.O. 850(E))"
                                AppLanguage.HINDI -> "धारा 106(2) स्थगित है (S.O. 850(E))"
                                AppLanguage.ENGLISH -> "Section 106(2) Status: On Hold"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB3261E),
                        )
                        Text(
                            text = "Assent: ${dataset.assentDate} | Effective: ${dataset.effectiveDate}. MHA Notification S.O. 850(E) dated 23/02/2024 withheld Section 106(2) (reconfirmed by PIB release dated 10/12/2024). Section 106(1) IS in force.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = when (language) {
                    AppLanguage.BANGLA -> "২০টি অধ্যায় (ধারা ১–৩৫৮)"
                    AppLanguage.HINDI -> "20 अध्याय (धारा 1–358)"
                    AppLanguage.ENGLISH -> "All 20 Chapters (Sections 1–358)"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        items(dataset.chapters) { ch ->
            ElevatedCard(
                onClick = { onJumpToChapter(ch.number) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bns_ch_card_${ch.number}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LibraryBadgePill(text = "Ch. ${ch.number}", color = Color(0xFF1A4F8B))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ch.title(language),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = ch.rangeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = when (language) {
                    AppLanguage.BANGLA -> "সরকারি ও যাচাইযোগ্য রেফারেন্স"
                    AppLanguage.HINDI -> "आधिकारिक व सत्यापित संदर्भ"
                    AppLanguage.ENGLISH -> "Official & Verified References"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }

        items(dataset.references) { ref ->
            OutlinedButton(
                onClick = { onOpenUrl(ref.url) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = ref.label,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun extractFirstSectionNumber(raw: String): Int? =
    Regex("\\d+").find(raw)?.value?.toIntOrNull()
