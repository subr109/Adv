package com.example.ui.screens.library.criminal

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.example.core.audio.rememberLegalAudioReader
import com.example.data.repository.CriminalLawRepository
import com.example.domain.library.CriminalLawSearchEngine
import com.example.domain.library.CriminalLawSearchFilter
import com.example.domain.library.CriminalLawSubsection
import com.example.domain.library.LegalSectionRecord
import com.example.ui.screens.library.LibraryBadgePill
import kotlinx.coroutines.launch

private const val PAGE_SIZE = 20

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CriminalLawHubScreen(
    initialSubsection: CriminalLawSubsection = CriminalLawSubsection.BNS_2023,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val audioReader = rememberLegalAudioReader()

    var dataset by remember { mutableStateOf(CriminalLawRepository.loadDataset(context)) }
    var activeSubsection by remember { mutableStateOf(initialSubsection) }
    var selectedSection by remember { mutableStateOf<LegalSectionRecord?>(null) }

    // Search & filter state (shared across Legal Search and Act views)
    var searchQuery by remember { mutableStateOf("") }
    var searchActFilter by remember { mutableStateOf("All") }
    var chapterFilter by remember { mutableStateOf("All") }
    var cognizableFilter by remember { mutableStateOf("All") }
    var bailableFilter by remember { mutableStateOf("All") }
    var punishmentFilter by remember { mutableStateOf("All") }
    var visibleLimit by remember { mutableIntStateOf(PAGE_SIZE) }

    val showMessage: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    val isAdminMode = activeSubsection == CriminalLawSubsection.ADMIN || CriminalLawRepository.isSignedInAdmin()
    val activeActId = activeSubsection.actId

    val filteredSections = remember(
        dataset, activeSubsection, searchQuery, searchActFilter, chapterFilter,
        cognizableFilter, bailableFilter, punishmentFilter, isAdminMode
    ) {
        CriminalLawSearchEngine.filterSections(
            dataset = dataset,
            filter = CriminalLawSearchFilter(
                query = searchQuery,
                actId = activeActId ?: searchActFilter,
                chapterId = chapterFilter,
                cognizable = cognizableFilter,
                bailable = bailableFilter,
                punishmentTag = punishmentFilter,
                includeDrafts = isAdminMode,
            ),
        )
    }

    val pagedSections = remember(filteredSections, visibleLimit) {
        filteredSections.take(visibleLimit)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Indian Criminal Law Library",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "BNS • BNSS • BSA • IPC • CrPC • IEA",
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
                        modifier = Modifier.testTag("crim_back_btn"),
                    ) {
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
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Subsection Tab Strip (All 9 requested subsections + Admin & Cloud Sync)
            ScrollableTabRow(
                selectedTabIndex = CriminalLawSubsection.entries.indexOf(activeSubsection),
                edgePadding = 12.dp,
                modifier = Modifier.fillMaxWidth().testTag("crim_subsection_tabs"),
            ) {
                CriminalLawSubsection.entries.forEach { sub ->
                    Tab(
                        selected = activeSubsection == sub,
                        onClick = {
                            activeSubsection = sub
                            chapterFilter = "All"
                            visibleLimit = PAGE_SIZE
                        },
                        text = {
                            Text(
                                text = sub.label,
                                maxLines = 1,
                                fontWeight = if (activeSubsection == sub) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("crim_sub_${sub.name.lowercase()}"),
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 860.dp)
                        .testTag("crim_content_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (activeSubsection) {
                        CriminalLawSubsection.COMPARISON -> {
                            item {
                                OldNewComparisonSection(
                                    dataset = dataset,
                                    includeDrafts = isAdminMode,
                                    onOpenSectionById = { id ->
                                        dataset.sectionById(id)?.let { selectedSection = it }
                                            ?: showMessage("Section $id pending staged import from India Code.")
                                    },
                                )
                            }
                        }

                        CriminalLawSubsection.JUDGMENTS -> {
                            item {
                                LandmarkJudgmentsSection(
                                    dataset = dataset,
                                    includeDrafts = isAdminMode,
                                    onMessage = showMessage,
                                )
                            }
                        }

                        CriminalLawSubsection.ADMIN -> {
                            item {
                                CriminalAdminPanelView(
                                    dataset = dataset,
                                    onDatasetUpdated = { dataset = it },
                                    onMessage = showMessage,
                                )
                            }
                        }

                        else -> {
                            // Act Metadata & Staged Import Coverage Card (when viewing one of the 6 Acts)
                            if (activeActId != null) {
                                val act = dataset.actById(activeActId)
                                if (act != null) {
                                    item {
                                        val imported = dataset.importedCountForAct(act.id)
                                        val ratio = if (act.totalSections > 0) imported.toFloat() / act.totalSections else 0f
                                        val accent = actColorFor(act.code)
                                        Card(
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.08f)),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LibraryBadgePill(act.actNumber, accent)
                                                    LibraryBadgePill(
                                                        if (act.era == "current") "Current Law (2024+)" else "Previous Law (Repealed)",
                                                        if (act.era == "current") Color(0xFF2E6B4F) else Color(0xFF5D4C86),
                                                    )
                                                    LibraryBadgePill("Sec. ${act.sectionRange}", Color(0xFF456280))
                                                }
                                                Text("${act.title} (${act.titleBn})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text(
                                                    "Enacted: ${act.enactmentDate} • Commenced: ${act.commencementDate}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                if (act.repealNote.isNotBlank()) {
                                                    Text(act.repealNote, style = MaterialTheme.typography.bodySmall)
                                                }
                                                LinearProgressIndicator(
                                                    progress = { ratio.coerceIn(0f, 1f) },
                                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                                )
                                                Text(
                                                    "Staged Bare Act coverage: $imported / ${act.totalSections} sections imported (import remaining from India Code via Admin & Cloud Sync)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Search Input
                            item {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = {
                                        searchQuery = it
                                        visibleLimit = PAGE_SIZE
                                    },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                            }
                                        }
                                    },
                                    placeholder = { Text("Search section, IPC/BNS, offence, case, বাংলা...") },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("crim_search_input"),
                                )
                            }

                            // Act Filter Chips (only on Legal Search tab)
                            if (activeActId == null) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        listOf("All" to "All 6 Acts", "bns_2023" to "BNS", "bnss_2023" to "BNSS", "bsa_2023" to "BSA", "ipc_1860" to "IPC", "crpc_1973" to "CrPC", "iea_1872" to "IEA")
                                            .forEach { (id, label) ->
                                                FilterChip(
                                                    selected = searchActFilter == id,
                                                    onClick = { searchActFilter = id; chapterFilter = "All" },
                                                    label = { Text(label, maxLines = 1) },
                                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                                )
                                            }
                                    }
                                }
                            }

                            // Chapter & Classification Filters
                            item {
                                val relevantChapters = remember(dataset, activeActId, searchActFilter) {
                                    val target = activeActId ?: searchActFilter
                                    dataset.chapters.filter { target == "All" || it.actId == target }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        listOf("All", "Cognizable", "Non-Cognizable").forEach { c ->
                                            FilterChip(
                                                selected = cognizableFilter == c,
                                                onClick = { cognizableFilter = c },
                                                label = { Text(if (c == "All") "Any Cognizable" else c, maxLines = 1) },
                                                modifier = Modifier.minimumInteractiveComponentSize(),
                                            )
                                        }
                                        listOf("All", "Bailable", "Non-Bailable").forEach { b ->
                                            if (b != "All") {
                                                FilterChip(
                                                    selected = bailableFilter == b,
                                                    onClick = { bailableFilter = if (bailableFilter == b) "All" else b },
                                                    label = { Text(b, maxLines = 1) },
                                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                                )
                                            }
                                        }
                                        listOf("Death", "Life Imprisonment", "Imprisonment", "Fine", "Community Service").forEach { p ->
                                            FilterChip(
                                                selected = punishmentFilter == p,
                                                onClick = { punishmentFilter = if (punishmentFilter == p) "All" else p },
                                                label = { Text(p, maxLines = 1) },
                                                modifier = Modifier.minimumInteractiveComponentSize(),
                                            )
                                        }
                                    }
                                    if (relevantChapters.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            FilterChip(
                                                selected = chapterFilter == "All",
                                                onClick = { chapterFilter = "All" },
                                                label = { Text("All Chapters", maxLines = 1) },
                                                modifier = Modifier.minimumInteractiveComponentSize(),
                                            )
                                            relevantChapters.forEach { ch ->
                                                FilterChip(
                                                    selected = chapterFilter == ch.id,
                                                    onClick = { chapterFilter = ch.id },
                                                    label = { Text("${ch.chapterNumber} (${ch.sectionRange})", maxLines = 1) },
                                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "${filteredSections.size} matching section(s)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            if (pagedSections.isEmpty()) {
                                item {
                                    EmptyTabNotice("No sections match your filter. Use Admin & Cloud Sync to import verified Bare Act sections from India Code (JSON/CSV).")
                                }
                            } else {
                                items(pagedSections, key = { it.id }) { sec ->
                                    val accent = actColorFor(sec.actCode)
                                    ElevatedCard(
                                        onClick = { selectedSection = sec },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("crim_sec_${sec.id}"),
                                    ) {
                                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                LibraryBadgePill("${sec.actCode} Sec. ${sec.sectionNumber}", accent)
                                                LibraryBadgePill(
                                                    if (sec.verificationStatus == "verified") "Verified" else "Unverified",
                                                    if (sec.verificationStatus == "verified") Color(0xFF2E6B4F) else Color(0xFF9E5A16),
                                                )
                                                if (sec.bailableStatus.isNotBlank()) {
                                                    LibraryBadgePill(sec.bailableStatus, Color(0xFF456280))
                                                }
                                            }
                                            Text(sec.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            if (sec.titleBn.isNotBlank()) {
                                                Text(sec.titleBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Text(
                                                text = sec.bareActText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                                if (filteredSections.size > visibleLimit) {
                                    item {
                                        OutlinedButton(
                                            onClick = { visibleLimit += PAGE_SIZE },
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("crim_load_more_btn"),
                                        ) {
                                            Text("Load more (${filteredSections.size - visibleLimit} remaining)")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    val activeDetail = selectedSection
    if (activeDetail != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                audioReader.stop()
                selectedSection = null
            },
            sheetState = sheetState,
        ) {
            CriminalSectionDetailSheet(
                section = activeDetail,
                dataset = dataset,
                audioReader = audioReader,
                onJumpToSection = { next -> selectedSection = next },
                onMessage = showMessage,
            )
        }
    }
}
