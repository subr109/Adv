package com.example.ui.screens.library

import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
import com.example.domain.library.CatalogDraftRef
import com.example.domain.library.CourtFeesCalculator
import com.example.domain.library.LegalDraftsCatalog
import kotlinx.coroutines.launch

private const val CATALOG_DRAFTS_PREFS = "catalog_drafts_prefs"
private const val KEY_BOOKMARKS = "bookmarked_draft_ids"

private fun loadCatalogBookmarks(context: Context): Set<String> =
    context.getSharedPreferences(CATALOG_DRAFTS_PREFS, Context.MODE_PRIVATE)
        .getStringSet(KEY_BOOKMARKS, emptySet())
        ?.toSet()
        ?: emptySet()

private fun toggleCatalogBookmark(context: Context, id: String): Set<String> {
    val prefs = context.getSharedPreferences(CATALOG_DRAFTS_PREFS, Context.MODE_PRIVATE)
    val current = prefs.getStringSet(KEY_BOOKMARKS, emptySet())?.toMutableSet() ?: mutableSetOf()
    if (!current.add(id)) current.remove(id)
    prefs.edit().putStringSet(KEY_BOOKMARKS, current).apply()
    return current.toSet()
}

private fun savedDraftKey(id: String, language: AppLanguage): String = "saved_${id}_${language.name}"

private fun loadSavedCatalogDraft(context: Context, id: String, language: AppLanguage): String? =
    context.getSharedPreferences(CATALOG_DRAFTS_PREFS, Context.MODE_PRIVATE)
        .getString(savedDraftKey(id, language), null)

private fun saveCatalogDraft(context: Context, id: String, language: AppLanguage, text: String) {
    context.getSharedPreferences(CATALOG_DRAFTS_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(savedDraftKey(id, language), text)
        .apply()
}

private fun clearSavedCatalogDraft(context: Context, id: String, language: AppLanguage) {
    context.getSharedPreferences(CATALOG_DRAFTS_PREFS, Context.MODE_PRIVATE)
        .edit()
        .remove(savedDraftKey(id, language))
        .apply()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDraftsCatalogScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    advocateName: String,
    barEnrollmentNo: String,
    chamberName: String,
    primaryCourt: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val audioReader = rememberLegalAudioReader()

    var query by remember { mutableStateOf("") }
    var selectedDomainId by remember { mutableStateOf("all") }
    var selectedForumId by remember { mutableStateOf("all") }
    var selectedModeId by remember { mutableStateOf("all") }
    var bookmarksOnly by remember { mutableStateOf(false) }
    var visibleLimit by remember { mutableIntStateOf(60) }
    var bookmarkedIds by remember { mutableStateOf(loadCatalogBookmarks(context)) }
    var savedBump by remember { mutableIntStateOf(0) }

    var activeDraft by remember { mutableStateOf<CatalogDraftRef?>(null) }
    var editableBody by remember { mutableStateOf("") }
    var hasUnsavedEdits by remember { mutableStateOf(false) }

    fun openDraft(ref: CatalogDraftRef, lang: AppLanguage = language) {
        activeDraft = ref
        val saved = loadSavedCatalogDraft(context, ref.id, lang)
        editableBody = saved ?: LegalDraftsCatalog.generateEditableBody(
            ref = ref,
            language = lang,
            advocateName = advocateName,
            barEnrollmentNo = barEnrollmentNo,
            chamberName = chamberName,
            primaryCourt = primaryCourt,
        )
        hasUnsavedEdits = false
    }

    // Back handler when editing a draft returns to catalog list
    BackHandler(enabled = activeDraft != null) {
        audioReader.stop()
        activeDraft = null
    }

    val (queryResults, totalMatchCount) = remember(query, selectedDomainId, selectedForumId, selectedModeId, visibleLimit, bookmarksOnly, bookmarkedIds) {
        if (bookmarksOnly) {
            val refs = bookmarkedIds.mapNotNull { LegalDraftsCatalog.getDraftById(it) }
                .filter { ref ->
                    val q = query.trim().lowercase()
                    val mQ = q.isEmpty() || ref.titleEn.lowercase().contains(q) || ref.titleBn.contains(query.trim()) || ref.statuteRef.lowercase().contains(q)
                    val mD = selectedDomainId == "all" || LegalDraftsCatalog.domains[ref.domainIndex].id == selectedDomainId
                    val mF = selectedForumId == "all" || LegalDraftsCatalog.forums[ref.forumIndex].id == selectedForumId
                    val mM = selectedModeId == "all" || LegalDraftsCatalog.modes[ref.modeIndex].id == selectedModeId
                    mQ && mD && mF && mM
                }
            refs.take(visibleLimit) to refs.size
        } else {
            LegalDraftsCatalog.queryDrafts(
                query = query,
                domainId = selectedDomainId,
                forumId = selectedForumId,
                modeId = selectedModeId,
                offset = 0,
                limit = visibleLimit,
            )
        }
    }

    val currentDraft = activeDraft
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (currentDraft != null) {
                                currentDraft.titleFor(language)
                            } else when (language) {
                                AppLanguage.BANGLA -> "১৫,৬০০+ আইনি ড্রাফট লাইব্রেরি"
                                AppLanguage.HINDI -> "15,600+ विधिक ड्राफ्ट पुस्तकालय"
                                AppLanguage.ENGLISH -> "15,600+ Legal Drafts Library"
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (currentDraft != null) {
                                "#${currentDraft.serialNumber} • ${currentDraft.statuteRef} • Editable"
                            } else {
                                "${CourtFeesCalculator.formatInr(totalMatchCount.toLong())} / ${CourtFeesCalculator.formatInr(LegalDraftsCatalog.totalDraftCount.toLong())} Ready • Editable"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            audioReader.stop()
                            if (currentDraft != null) activeDraft = null else onBack()
                        },
                        modifier = Modifier.testTag("catalog_drafts_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (currentDraft != null) {
                        val isBm = currentDraft.id in bookmarkedIds
                        IconButton(
                            onClick = { bookmarkedIds = toggleCatalogBookmark(context, currentDraft.id) },
                            modifier = Modifier.testTag("catalog_draft_bookmark_btn"),
                        ) {
                            Icon(
                                imageVector = if (isBm) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = if (isBm) "Remove bookmark" else "Bookmark draft",
                                tint = if (isBm) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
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
            if (currentDraft == null) {
                // Directory / Search View
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .testTag("catalog_drafts_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Hero Banner
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFF4A2545), Color(0xFF7B337E))
                                        )
                                    )
                                    .padding(16.dp),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${CourtFeesCalculator.formatInr(LegalDraftsCatalog.totalDraftCount.toLong())}+ Ready & Editable Legal Drafts",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = "26 Practice Domains × 12 Templates × 10 Court Forums × 5 Editions • EN / বাংলা / हिन्दी • Save, PDF, Copy & Audio",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFF3E8FF),
                                    )
                                }
                            }
                        }
                    }

                    item {
                        LibraryLanguageBar(selected = language, onSelect = onLanguageChange)
                    }

                    // Search Bar
                    item {
                        OutlinedTextField(
                            value = query,
                            onValueChange = {
                                query = it
                                visibleLimit = 60
                            },
                            label = { Text("Search 15,600+ legal drafts") },
                            placeholder = { Text("e.g. Bail, Sale Deed, NI 138, Writ, GST, Divorce, Affidavit") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { query = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("catalog_drafts_search_input"),
                        )
                    }

                    // Domain Chips
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = bookmarksOnly,
                                    onClick = { bookmarksOnly = !bookmarksOnly },
                                    leadingIcon = { Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    label = { Text("Saved (${bookmarkedIds.size})") },
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("catalog_drafts_bookmarks_chip"),
                                )
                            }
                            item {
                                FilterChip(
                                    selected = selectedDomainId == "all" && !bookmarksOnly,
                                    onClick = {
                                        selectedDomainId = "all"
                                        bookmarksOnly = false
                                        visibleLimit = 60
                                    },
                                    label = { Text("All 26 Domains") },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                )
                            }
                            items(LegalDraftsCatalog.domains) { dom ->
                                FilterChip(
                                    selected = selectedDomainId == dom.id,
                                    onClick = {
                                        selectedDomainId = if (selectedDomainId == dom.id) "all" else dom.id
                                        visibleLimit = 60
                                    },
                                    label = { Text(dom.name.get(language), maxLines = 1) },
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("catalog_domain_${dom.id}"),
                                )
                            }
                        }
                    }

                    // Forum Chips
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedForumId == "all",
                                    onClick = { selectedForumId = "all" },
                                    label = { Text("All Forums") },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                )
                            }
                            items(LegalDraftsCatalog.forums) { fm ->
                                FilterChip(
                                    selected = selectedForumId == fm.id,
                                    onClick = {
                                        selectedForumId = if (selectedForumId == fm.id) "all" else fm.id
                                        visibleLimit = 60
                                    },
                                    label = { Text(fm.shortLabel, maxLines = 1) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                )
                            }
                        }
                    }

                    // Mode Chips
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedModeId == "all",
                                    onClick = { selectedModeId = "all" },
                                    label = { Text("All Editions") },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                )
                            }
                            items(LegalDraftsCatalog.modes) { md ->
                                FilterChip(
                                    selected = selectedModeId == md.id,
                                    onClick = {
                                        selectedModeId = if (selectedModeId == md.id) "all" else md.id
                                        visibleLimit = 60
                                    },
                                    label = { Text(md.label.get(language), maxLines = 1) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                )
                            }
                        }
                    }

                    if (queryResults.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (bookmarksOnly) "No bookmarked drafts yet. Open any draft and tap the bookmark icon to save it here."
                                    else "No drafts matched your filters. Try clearing search or changing domain/forum.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(queryResults, key = { it.id }) { ref ->
                            val isBm = ref.id in bookmarkedIds
                            val isCustomSaved = remember(ref.id, language, savedBump) {
                                loadSavedCatalogDraft(context, ref.id, language) != null
                            }
                            ElevatedCard(
                                onClick = { openDraft(ref) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("catalog_draft_card_${ref.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            LibraryBadgePill("#${ref.serialNumber}", Color(0xFF7B337E))
                                            LibraryBadgePill(ref.forumLabel, Color(0xFF1A4F8B))
                                            if (isCustomSaved) LibraryBadgePill("Saved", Color(0xFF0D9488))
                                        }
                                        IconButton(
                                            onClick = { bookmarkedIds = toggleCatalogBookmark(context, ref.id) },
                                        ) {
                                            Icon(
                                                imageVector = if (isBm) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                contentDescription = if (isBm) "Bookmarked" else "Bookmark",
                                                tint = if (isBm) Color(0xFF7B337E) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = ref.titleFor(language),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${ref.domainName.get(language)} • ${ref.statuteRef}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        if (queryResults.size < totalMatchCount) {
                            item {
                                OutlinedButton(
                                    onClick = { visibleLimit += 60 },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("catalog_load_more_btn"),
                                ) {
                                    Text("Load More (${queryResults.size} of ${CourtFeesCalculator.formatInr(totalMatchCount.toLong())} shown)")
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Note: Structured ready-to-edit legal draft templates across 26 domains, 10 forums & 5 filing editions. Review facts, court rules & applicable state amendments before filing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            } else {
                // Direct Full-Text Editable Draft View
                val isCurrentlySaved = remember(currentDraft.id, language, savedBump) {
                    loadSavedCatalogDraft(context, currentDraft.id, language) != null
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .testTag("catalog_draft_editor_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        LibraryLanguageBar(
                            selected = language,
                            onSelect = { newLang ->
                                onLanguageChange(newLang)
                                openDraft(currentDraft, newLang)
                            },
                        )
                    }

                    // Primary Actions: Export PDF / Copy / Share
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    val pdf = DraftPdfExporter.exportAndSharePdf(
                                        context = context,
                                        title = currentDraft.titleEn,
                                        body = editableBody,
                                    )
                                    scope.launch {
                                        if (pdf.isSuccess) snackbarHostState.showSnackbar("PDF exported from edited draft.")
                                        else snackbarHostState.showSnackbar("PDF error: ${pdf.exceptionOrNull()?.message.orEmpty()}")
                                    }
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("catalog_draft_pdf_btn"),
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export PDF", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    DraftPdfExporter.copyToClipboard(context, currentDraft.titleEn, editableBody)
                                    scope.launch { snackbarHostState.showSnackbar("Draft copied to clipboard.") }
                                },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("catalog_draft_copy_btn"),
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = { DraftPdfExporter.sharePlainText(context, currentDraft.titleEn, editableBody) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("catalog_draft_share_btn"),
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Save / Reset Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().testTag("catalog_draft_save_reset_row"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    saveCatalogDraft(context, currentDraft.id, language, editableBody)
                                    hasUnsavedEdits = false
                                    savedBump++
                                    scope.launch { snackbarHostState.showSnackbar("Edited draft saved on this device.") }
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("catalog_draft_save_btn"),
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (hasUnsavedEdits) "Save Draft*" else if (isCurrentlySaved) "Update Saved" else "Save Draft",
                                    maxLines = 1,
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    clearSavedCatalogDraft(context, currentDraft.id, language)
                                    editableBody = LegalDraftsCatalog.generateEditableBody(
                                        ref = currentDraft,
                                        language = language,
                                        advocateName = advocateName,
                                        barEnrollmentNo = barEnrollmentNo,
                                        chamberName = chamberName,
                                        primaryCourt = primaryCourt,
                                    )
                                    hasUnsavedEdits = false
                                    savedBump++
                                    scope.launch { snackbarHostState.showSnackbar("Draft reset to template default.") }
                                },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("catalog_draft_reset_btn"),
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = "Reset", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reset", maxLines = 1)
                            }
                        }
                    }

                    // Audio TTS
                    item {
                        AudioReadControlBar(
                            itemId = "cat_${currentDraft.id}",
                            audioReader = audioReader,
                            language = language,
                            textToRead = editableBody,
                            playLabel = "Listen Draft",
                        )
                    }

                    // Directly Editable Full Text Box
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Filled.Description, contentDescription = null, tint = Color(0xFF7B337E), modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Ready-to-Use Editable Draft (Tap anywhere to edit)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                OutlinedTextField(
                                    value = editableBody,
                                    onValueChange = {
                                        editableBody = it
                                        hasUnsavedEdits = true
                                    },
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 320.dp)
                                        .testTag("catalog_draft_editable_input"),
                                )
                            }
                        }
                    }

                    item { Spacer(Modifier.height(20.dp)) }
                }
            }
        }
    }
}
