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
import androidx.compose.material.icons.filled.MenuBook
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
import com.example.domain.library.PopularActChapter
import com.example.domain.library.PopularActSection
import com.example.domain.library.PopularActsCatalog
import com.example.domain.library.PopularActsRepository
import com.example.domain.library.popularTagLabel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PopularActReaderScreen(
    actId: String,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val meta = remember(actId) { PopularActsCatalog.findById(actId) }
    val dataset = remember(actId) { PopularActsRepository.loadDataset(context, actId) }
    val accentColor = remember(meta) { Color(meta?.badgeTextHex ?: 0xFF1A4F8BL) }

    var bookmarks by remember(actId) { mutableStateOf(PopularActsRepository.getBookmarks(context, actId)) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedChapter by remember { mutableStateOf<String?>(null) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var activeSection by remember { mutableStateOf<PopularActSection?>(null) }

    val audioReader = remember { LegalAudioReader(context) }
    val isSpeaking by audioReader.isSpeaking.collectAsState()
    val activeAudioItemId by audioReader.activeItemId.collectAsState()

    DisposableEffect(Unit) {
        onDispose { audioReader.shutdown() }
    }

    if (dataset == null) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(meta?.code ?: "Act Reader", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("popular_reader_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                )
            },
        ) { padding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text("Could not load statutory dataset for $actId.")
            }
        }
        return
    }

    val chapterMap = remember(dataset) { dataset.chapters.associateBy { it.code } }
    val availableTags = remember(dataset) { PopularActsRepository.availableTags(dataset) }
    val filteredSections = remember(
        dataset,
        searchQuery,
        selectedChapter,
        selectedTag,
        onlyBookmarked,
        bookmarks,
    ) {
        PopularActsRepository.filterSections(
            dataset = dataset,
            query = searchQuery,
            chapterCode = selectedChapter,
            selectedTag = selectedTag,
            onlyBookmarked = onlyBookmarked,
            bookmarks = bookmarks,
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${dataset.code} (${dataset.year})",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${dataset.citation} • Effective: ${dataset.effectiveDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("popular_reader_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            when (language) {
                                AppLanguage.BANGLA -> "ধারা (${dataset.sections.size})"
                                AppLanguage.HINDI -> "धाराएं (${dataset.sections.size})"
                                AppLanguage.ENGLISH -> "Sections (${dataset.sections.size})"
                            },
                            maxLines = 1,
                        )
                    },
                    modifier = Modifier.testTag("popular_tab_sections"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            when (language) {
                                AppLanguage.BANGLA -> "অধ্যায় (${dataset.chapters.size})"
                                AppLanguage.HINDI -> "अध्याय (${dataset.chapters.size})"
                                AppLanguage.ENGLISH -> "Chapters (${dataset.chapters.size})"
                            },
                            maxLines = 1,
                        )
                    },
                    modifier = Modifier.testTag("popular_tab_chapters"),
                )
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (selectedTab == 0) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                            .testTag("popular_sections_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item(key = "controls") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                LibraryLanguageBar(selected = language, onSelect = onLanguageChange)

                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = accentColor.copy(alpha = 0.08f),
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Info,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = dataset.localizedTitle(language),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = dataset.statusNote,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = {
                                        Text(
                                            when (language) {
                                                AppLanguage.BANGLA -> "ধারা নম্বর, বিষয় বা শব্দ খুঁজুন..."
                                                AppLanguage.HINDI -> "धारा संख्या, विषय या शब्द खोजें..."
                                                AppLanguage.ENGLISH -> "Search section, title, cross-ref or keyword..."
                                            }
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Search, contentDescription = "Search")
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(
                                                onClick = { searchQuery = "" },
                                                modifier = Modifier.testTag("popular_sec_clear_search"),
                                            ) {
                                                Icon(Icons.Filled.Clear, contentDescription = "Clear")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("popular_sec_search_input"),
                                )

                                // Filter Chips Row: All, Saved, and Act-specific tags
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    item {
                                        FilterChip(
                                            selected = !onlyBookmarked && selectedTag == null && selectedChapter == null,
                                            onClick = {
                                                onlyBookmarked = false
                                                selectedTag = null
                                                selectedChapter = null
                                            },
                                            label = { Text("All (${dataset.sections.size})") },
                                            modifier = Modifier.minimumInteractiveComponentSize(),
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = onlyBookmarked,
                                            onClick = { onlyBookmarked = !onlyBookmarked },
                                            label = { Text("Saved (${bookmarks.size})") },
                                            modifier = Modifier.minimumInteractiveComponentSize(),
                                        )
                                    }
                                    items(availableTags) { tag ->
                                        FilterChip(
                                            selected = selectedTag == tag,
                                            onClick = {
                                                selectedTag = if (selectedTag == tag) null else tag
                                            },
                                            label = { Text(popularTagLabel(tag, language)) },
                                            modifier = Modifier.minimumInteractiveComponentSize(),
                                        )
                                    }
                                }

                                if (selectedChapter != null) {
                                    val ch = chapterMap[selectedChapter]
                                    FilterChip(
                                        selected = true,
                                        onClick = { selectedChapter = null },
                                        label = {
                                            Text("Ch. $selectedChapter: ${ch?.title(language).orEmpty()}  ✕")
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    )
                                }

                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "দেখানো হচ্ছে ${filteredSections.size} / ${dataset.sections.size} টি ধারা"
                                        AppLanguage.HINDI -> "${filteredSections.size} / ${dataset.sections.size} धाराएं दिखाई जा रही हैं"
                                        AppLanguage.ENGLISH -> "Showing ${filteredSections.size} of ${dataset.sections.size} sections"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (filteredSections.isEmpty()) {
                            item(key = "empty") {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(34.dp),
                                    )
                                    Text(
                                        "No sections match your filter.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            items(filteredSections, key = { it.section }) { sec ->
                                val chapter = chapterMap[sec.chapter]
                                val chapterTitle = chapter?.title(language) ?: "Chapter ${sec.chapter}"
                                val isThisPlaying = isSpeaking && activeAudioItemId == sec.itemId
                                val isBookmarked = bookmarks.contains(sec.section)

                                PopularActSectionCard(
                                    actCode = dataset.code,
                                    section = sec,
                                    accentColor = accentColor,
                                    language = language,
                                    isPlaying = isThisPlaying,
                                    isBookmarked = isBookmarked,
                                    onOpen = { activeSection = sec },
                                    onToggleAudio = {
                                        audioReader.togglePlay(
                                            sec.itemId,
                                            sec.audioScript(language, dataset.code, chapterTitle),
                                            language,
                                        )
                                    },
                                    onToggleBookmark = {
                                        bookmarks = PopularActsRepository.toggleBookmark(
                                            context,
                                            dataset.id,
                                            sec.section,
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (bookmarks.contains(sec.section)) {
                                                    "Saved ${dataset.code} ${sec.section}"
                                                } else {
                                                    "Removed ${dataset.code} ${sec.section}"
                                                }
                                            )
                                        }
                                    },
                                )
                            }
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                            .testTag("popular_chapters_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(dataset.chapters, key = { it.code }) { chapter ->
                            val count = dataset.sections.count { it.chapter == chapter.code }
                            PopularActChapterCard(
                                chapter = chapter,
                                sectionCount = count,
                                accentColor = accentColor,
                                language = language,
                                onClick = {
                                    selectedChapter = chapter.code
                                    selectedTab = 0
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    activeSection?.let { sec ->
        PopularActSectionSheet(
            dataset = dataset,
            section = sec,
            chapter = chapterMap[sec.chapter],
            accentColor = accentColor,
            language = language,
            onLanguageChange = onLanguageChange,
            isBookmarked = bookmarks.contains(sec.section),
            onToggleBookmark = {
                bookmarks = PopularActsRepository.toggleBookmark(context, dataset.id, sec.section)
            },
            audioReader = audioReader,
            onMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            onDismiss = { activeSection = null },
        )
    }
}

@Composable
private fun PopularActSectionCard(
    actCode: String,
    section: PopularActSection,
    accentColor: Color,
    language: AppLanguage,
    isPlaying: Boolean,
    isBookmarked: Boolean,
    onOpen: () -> Unit,
    onToggleAudio: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    ElevatedCard(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("popular_sec_card_${section.section}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LibraryBadgePill(text = "$actCode ${section.section}", color = accentColor)
                    if (section.crossRef.isNotBlank()) {
                        LibraryBadgePill(
                            text = section.crossRef,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    section.tags.take(2).forEach { tag ->
                        LibraryBadgePill(
                            text = popularTagLabel(tag, language),
                            color = popularTagColor(tag, accentColor),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleAudio,
                        modifier = Modifier.testTag("popular_sec_audio_${section.section}"),
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isPlaying) "Stop audio" else "Listen aloud",
                            tint = if (isPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("popular_sec_bookmark_${section.section}"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove bookmark" else "Save section",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Text(
                text = section.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = section.explanation(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = section.reference,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PopularActChapterCard(
    chapter: PopularActChapter,
    sectionCount: Int,
    accentColor: Color,
    language: AppLanguage,
    onClick: () -> Unit,
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("popular_chapter_card_${chapter.code}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LibraryBadgePill(text = "Ch. ${chapter.code}", color = accentColor)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = chapter.title(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Range: ${chapter.range} • $sectionCount sections",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
