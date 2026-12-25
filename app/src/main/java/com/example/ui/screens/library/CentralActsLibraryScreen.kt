package com.example.ui.screens.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.audio.LegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.domain.library.CentralActCategory
import com.example.domain.library.CentralActEntry
import com.example.domain.library.CentralActStatus
import com.example.domain.library.CentralActsRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CentralActsLibraryScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val allActs = remember { CentralActsRepository.loadActs(context) }
    val letters = remember(allActs) { CentralActsRepository.availableLetters(allActs) }
    var bookmarks by remember { mutableStateOf(CentralActsRepository.getBookmarks(context)) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedLetter by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<CentralActCategory?>(null) }
    var selectedStatus by remember { mutableStateOf<CentralActStatus?>(null) }
    var onlyWithJudgment by remember { mutableStateOf(false) }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var activeAct by remember { mutableStateOf<CentralActEntry?>(null) }

    val audioReader = remember { LegalAudioReader(context) }
    val isSpeaking by audioReader.isSpeaking.collectAsState()
    val activeAudioItemId by audioReader.activeItemId.collectAsState()

    DisposableEffect(Unit) {
        onDispose { audioReader.shutdown() }
    }

    val filteredActs = remember(
        allActs,
        searchQuery,
        selectedLetter,
        selectedCategory,
        selectedStatus,
        onlyWithJudgment,
        onlyBookmarked,
        bookmarks,
    ) {
        CentralActsRepository.filterActs(
            acts = allActs,
            query = searchQuery,
            letter = selectedLetter,
            category = selectedCategory,
            status = selectedStatus,
            onlyWithJudgment = onlyWithJudgment,
            onlyBookmarked = onlyBookmarked,
            bookmarks = bookmarks,
        )
    }

    val title = when (language) {
        AppLanguage.BANGLA -> "কেন্দ্রীয় আইন তালিকা (${allActs.size})"
        AppLanguage.HINDI -> "केंद्रीय अधिनियम सूची (${allActs.size})"
        AppLanguage.ENGLISH -> "Central Acts (${allActs.size} PDF)"
    }
    val subtitle = when (language) {
        AppLanguage.BANGLA -> "ব্যাখ্যা, রায় ও অডিও • বাংলা • English • हिन्दी"
        AppLanguage.HINDI -> "व्याख्या, निर्णय एवं ऑडियो • हिन्दी • English • বাংলা"
        AppLanguage.ENGLISH -> "Explanations, Judgments & Audio • EN • BN • HI"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("central_acts_back_btn")) {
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
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Trilingual Language Switcher
                    LibraryLanguageBar(selected = language, onSelect = onLanguageChange)

                    // Search Input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "আইনের নাম, বছর, Act No. বা রায় খুঁজুন..."
                                    AppLanguage.HINDI -> "अधिनियम नाम, वर्ष, सं. या निर्णय खोजें..."
                                    AppLanguage.ENGLISH -> "Search Act name, S.No, year, Act No., or judgment..."
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("central_acts_search_input"),
                    )

                    // Primary Status / View Filter Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = selectedStatus == null && !onlyWithJudgment && !onlyBookmarked && selectedCategory == null && selectedLetter == null,
                                onClick = {
                                    selectedStatus = null
                                    onlyWithJudgment = false
                                    onlyBookmarked = false
                                    selectedCategory = null
                                    selectedLetter = null
                                },
                                label = { Text("All (${allActs.size})") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("central_filter_all"),
                            )
                        }
                        item {
                            FilterChip(
                                selected = onlyWithJudgment,
                                onClick = { onlyWithJudgment = !onlyWithJudgment },
                                leadingIcon = {
                                    Icon(Icons.Filled.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = {
                                    Text(
                                        when (language) {
                                            AppLanguage.BANGLA -> "রায়সহ (Judgments)"
                                            AppLanguage.HINDI -> "निर्णय सहित"
                                            AppLanguage.ENGLISH -> "With Judgments"
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("central_filter_judgments"),
                            )
                        }
                        item {
                            FilterChip(
                                selected = onlyBookmarked,
                                onClick = { onlyBookmarked = !onlyBookmarked },
                                leadingIcon = {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text("Saved (${bookmarks.size})") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("central_filter_saved"),
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedStatus == CentralActStatus.STRUCK_DOWN,
                                onClick = {
                                    selectedStatus = if (selectedStatus == CentralActStatus.STRUCK_DOWN) null else CentralActStatus.STRUCK_DOWN
                                },
                                label = { Text(CentralActStatus.STRUCK_DOWN.label(language)) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("central_filter_struck_down"),
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedStatus == CentralActStatus.SPENT,
                                onClick = {
                                    selectedStatus = if (selectedStatus == CentralActStatus.SPENT) null else CentralActStatus.SPENT
                                },
                                label = { Text(CentralActStatus.SPENT.label(language)) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("central_filter_spent"),
                            )
                        }
                        item {
                            FilterChip(
                                selected = selectedStatus == CentralActStatus.REPEALED,
                                onClick = {
                                    selectedStatus = if (selectedStatus == CentralActStatus.REPEALED) null else CentralActStatus.REPEALED
                                },
                                label = { Text(CentralActStatus.REPEALED.label(language)) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("central_filter_repealed"),
                            )
                        }
                    }

                    // Alphabet Jump Row (A-W)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(letters) { letter ->
                            val isSel = selectedLetter == letter
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedLetter = if (isSel) null else letter },
                                label = { Text(letter, fontWeight = FontWeight.Bold) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("central_letter_$letter"),
                            )
                        }
                    }

                    // Category Domain Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(CentralActCategory.entries) { cat ->
                            val isSel = selectedCategory == cat
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedCategory = if (isSel) null else cat },
                                label = { Text(cat.label(language), maxLines = 1) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("central_cat_${cat.key.lowercase()}"),
                            )
                        }
                    }

                    // Count summary bar
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "${filteredActs.size}টি আইন দেখাচ্ছে (PDF উৎস: ১৯ পৃষ্ঠা, ৮৯১টি আইন)"
                            AppLanguage.HINDI -> "${filteredActs.size} अधिनियम दिख रहे हैं (PDF स्रोत: 19 पृष्ठ, 891 अधिनियम)"
                            AppLanguage.ENGLISH -> "Showing ${filteredActs.size} of ${allActs.size} Acts • Source: Attached 19-page PDF"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Acts List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("central_acts_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (filteredActs.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "কোনো আইন পাওয়া যায়নি। অন্য নাম, বছর বা অক্ষর দিয়ে চেষ্টা করুন।"
                                        AppLanguage.HINDI -> "कोई अधिनियम नहीं मिला। दूसरा नाम, वर्ष या अक्षर आज़माएं।"
                                        AppLanguage.ENGLISH -> "No Acts matched your filters. Try clearing filters or searching another keyword."
                                    },
                                    modifier = Modifier.padding(18.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    } else {
                        items(filteredActs, key = { it.sno }) { act ->
                            val isSaved = bookmarks.contains(act.sno)
                            val isPlayingThis = isSpeaking && activeAudioItemId == act.id
                            CentralActCard(
                                act = act,
                                language = language,
                                isBookmarked = isSaved,
                                isPlayingAudio = isPlayingThis,
                                onToggleBookmark = {
                                    bookmarks = CentralActsRepository.toggleBookmark(context, act.sno)
                                },
                                onToggleAudio = {
                                    audioReader.togglePlay(act.id, act.fullAudioScript(language), language)
                                },
                                onClick = { activeAct = act },
                            )
                        }
                    }
                }
            }
        }
    }

    val sheetAct = activeAct
    if (sheetAct != null) {
        CentralActDetailSheet(
            act = sheetAct,
            language = language,
            onLanguageChange = onLanguageChange,
            isBookmarked = bookmarks.contains(sheetAct.sno),
            onToggleBookmark = {
                bookmarks = CentralActsRepository.toggleBookmark(context, sheetAct.sno)
            },
            audioReader = audioReader,
            onMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            onDismiss = { activeAct = null },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CentralActCard(
    act: CentralActEntry,
    language: AppLanguage,
    isBookmarked: Boolean,
    isPlayingAudio: Boolean,
    onToggleBookmark: () -> Unit,
    onToggleAudio: () -> Unit,
    onClick: () -> Unit,
) {
    val statusColor = when (act.status) {
        CentralActStatus.IN_FORCE -> Color(0xFF1B6B46)
        CentralActStatus.SPENT -> Color(0xFF8C5D19)
        CentralActStatus.STRUCK_DOWN -> Color(0xFFB3261E)
        CentralActStatus.REPEALED -> Color(0xFF6B5368)
    }

    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("central_act_card_${act.sno}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LibraryBadgePill(text = "#${act.sno}", color = Color(0xFF1A4F8B))
                LibraryBadgePill(text = act.status.label(language), color = statusColor)
                if (act.hasJudgmentDigest) {
                    LibraryBadgePill(
                        text = when (language) {
                            AppLanguage.BANGLA -> "রায় আছে"
                            AppLanguage.HINDI -> "निर्णय"
                            AppLanguage.ENGLISH -> "Judgment"
                        },
                        color = Color(0xFF8C5D19),
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = act.year.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = act.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = "${act.citationLabel} • ${act.category.label(language)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = act.explanationText(language),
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
                            .testTag("central_act_audio_${act.sno}"),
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
                    modifier = Modifier.testTag("central_act_bookmark_${act.sno}"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Save act",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
