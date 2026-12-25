package com.example.ui.screens.library

import android.content.Context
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HistoryEdu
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.audio.rememberLegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.core.util.AppDate
import com.example.documents.DraftPdfExporter
import com.example.domain.library.DraftCategory
import com.example.domain.library.DraftFieldKey
import com.example.domain.library.DraftTemplate
import com.example.domain.library.DraftTemplatesData
import kotlinx.coroutines.launch

private const val DRAFT_PREFS_NAME = "legal_drafts_saved_prefs"

private fun draftPrefsKey(templateId: String, language: AppLanguage): String =
    "saved_${templateId}_${language.code}"

private fun loadSavedDraft(context: Context, templateId: String, language: AppLanguage): String? =
    context.getSharedPreferences(DRAFT_PREFS_NAME, Context.MODE_PRIVATE)
        .getString(draftPrefsKey(templateId, language), null)
        ?.takeIf { it.isNotBlank() }

private fun saveCustomDraft(context: Context, templateId: String, language: AppLanguage, content: String) {
    context.getSharedPreferences(DRAFT_PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(draftPrefsKey(templateId, language), content)
        .apply()
}

private fun clearSavedDraft(context: Context, templateId: String, language: AppLanguage) {
    context.getSharedPreferences(DRAFT_PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .remove(draftPrefsKey(templateId, language))
        .apply()
}

private fun hasSavedDraft(context: Context, templateId: String, language: AppLanguage): Boolean =
    loadSavedDraft(context, templateId, language) != null

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DraftBuilderScreen(
    category: DraftCategory,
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

    val templates = remember(category) { DraftTemplatesData.byCategory(category) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTemplate by remember { mutableStateOf<DraftTemplate?>(null) }
    val fieldValues = remember { mutableStateMapOf<DraftFieldKey, String>() }
    var editableDraftText by remember { mutableStateOf("") }
    var hasUnsavedEdits by remember { mutableStateOf(false) }
    var isDirectEditMode by remember { mutableStateOf(true) }
    var savedVersionBump by remember { mutableStateOf(0) }

    val filteredTemplates = remember(templates, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) templates
        else templates.filter {
            it.title.matches(searchQuery) ||
                it.subtitle.matches(searchQuery) ||
                it.courtTag.lowercase().contains(q)
        }
    }

    fun populateDefaultsForTemplate(tpl: DraftTemplate) {
        fieldValues.clear()
        val todayDmy = AppDate.today().toDisplayString()
        fieldValues[DraftFieldKey.DATE_DMY] = todayDmy
        fieldValues[DraftFieldKey.CASE_YEAR] = AppDate.currentYear().toString()
        if (advocateName.isNotBlank()) fieldValues[DraftFieldKey.ADVOCATE_NAME] = advocateName
        if (barEnrollmentNo.isNotBlank()) fieldValues[DraftFieldKey.BAR_ENROLLMENT] = barEnrollmentNo
        if (chamberName.isNotBlank()) fieldValues[DraftFieldKey.CHAMBER_NAME] = chamberName
        if (primaryCourt.isNotBlank()) {
            fieldValues[DraftFieldKey.COURT_NAME] = primaryCourt
        } else {
            tpl.fields.firstOrNull { it.key == DraftFieldKey.COURT_NAME }?.placeholder?.takeIf { it.isNotBlank() }?.let {
                fieldValues[DraftFieldKey.COURT_NAME] = it
            }
        }
        tpl.fields.firstOrNull { it.key == DraftFieldKey.CASE_TYPE_NO }?.placeholder?.takeIf { it.isNotBlank() }?.let {
            fieldValues[DraftFieldKey.CASE_TYPE_NO] = it
        }
        tpl.fields.firstOrNull { it.key == DraftFieldKey.PLACE }?.placeholder?.takeIf { it.isNotBlank() }?.let {
            fieldValues[DraftFieldKey.PLACE] = it
        }
    }

    fun selectTemplate(tpl: DraftTemplate, lang: AppLanguage = language) {
        populateDefaultsForTemplate(tpl)
        val saved = loadSavedDraft(context, tpl.id, lang)
        editableDraftText = saved ?: tpl.renderBody(fieldValues.toMap(), lang)
        hasUnsavedEdits = false
        isDirectEditMode = true
        selectedTemplate = tpl
    }

    fun switchLanguageKeepingSafety(newLang: AppLanguage) {
        onLanguageChange(newLang)
        selectedTemplate?.let { tpl ->
            val saved = loadSavedDraft(context, tpl.id, newLang)
            editableDraftText = saved ?: tpl.renderBody(fieldValues.toMap(), newLang)
            hasUnsavedEdits = false
        }
    }

    val screenTitle = when (language) {
        AppLanguage.BANGLA -> category.titleBn
        AppLanguage.HINDI -> category.titleHi
        AppLanguage.ENGLISH -> category.titleEn
    }
    val accentColor = if (category == DraftCategory.VAKALATNAMA) Color(0xFF8C5D19) else Color(0xFF6A3D9A)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = selectedTemplate?.title?.get(language) ?: screenTitle,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (selectedTemplate != null) {
                                "Ready-to-Use & Editable • Edit text directly or via fields"
                            } else {
                                "${templates.size} ready-to-use editable drafts • Date: dd/MM/yyyy"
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
                            if (selectedTemplate != null) {
                                selectedTemplate = null
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier.testTag("draft_back_btn"),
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
            val activeTpl = selectedTemplate
            if (activeTpl == null) {
                // Template Browser List
                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        LibraryLanguageBar(selected = language, onSelect = ::switchLanguageKeepingSafety)
                    }
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = {
                                Text(
                                    if (category == DraftCategory.VAKALATNAMA) "Search Vakalatnama type" else "Search Notary affidavit / deed"
                                )
                            },
                            placeholder = {
                                Text(
                                    if (category == DraftCategory.VAKALATNAMA) "e.g. Bail, Civil, Family, NI 138" else "e.g. Name Change, Rent, GPA, Heir"
                                )
                            },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("draft_search_input"),
                        )
                    }
                    items(filteredTemplates, key = { it.id }) { tpl ->
                        val isSaved = remember(tpl.id, language, savedVersionBump) {
                            hasSavedDraft(context, tpl.id, language)
                        }
                        ElevatedCard(
                            onClick = { selectTemplate(tpl) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("draft_tpl_${tpl.id}"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = if (category == DraftCategory.VAKALATNAMA) {
                                        Icons.Filled.HistoryEdu
                                    } else {
                                        Icons.Filled.Description
                                    },
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(26.dp),
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        LibraryBadgePill(tpl.courtTag, accentColor)
                                        LibraryBadgePill("Ready • Editable", Color(0xFF0D9488))
                                        if (isSaved) {
                                            LibraryBadgePill("Saved", Color(0xFF2563EB))
                                        }
                                    }
                                    Text(tpl.title.get(language), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = tpl.subtitle.get(language),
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
            } else {
                // Interactive Ready-to-Use Editable Draft Editor + Form Fields + Export Actions
                val isCurrentlySaved = remember(activeTpl.id, language, savedVersionBump) {
                    hasSavedDraft(context, activeTpl.id, language)
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp).testTag("draft_editor_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        LibraryLanguageBar(selected = language, onSelect = ::switchLanguageKeepingSafety)
                    }

                    // Mode Toggle: Direct Full-Text Editor vs Form Fields
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = isDirectEditMode,
                                onClick = { isDirectEditMode = true },
                                leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Direct Edit Draft", maxLines = 1) },
                                modifier = Modifier.weight(1f).testTag("draft_mode_direct_btn"),
                            )
                            FilterChip(
                                selected = !isDirectEditMode,
                                onClick = { isDirectEditMode = false },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Fill Fields", maxLines = 1) },
                                modifier = Modifier.weight(1f).testTag("draft_mode_fields_btn"),
                            )
                        }
                    }

                    // Primary Export / Copy / Share Actions
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    val result = DraftPdfExporter.exportAndSharePdf(
                                        context = context,
                                        title = activeTpl.title.en,
                                        body = editableDraftText,
                                    )
                                    scope.launch {
                                        if (result.isSuccess) {
                                            snackbarHostState.showSnackbar("PDF generated from your edited draft.")
                                        } else {
                                            snackbarHostState.showSnackbar("Could not create PDF: ${result.exceptionOrNull()?.message.orEmpty()}")
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("draft_export_pdf_btn"),
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export PDF", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    DraftPdfExporter.copyToClipboard(context, activeTpl.title.en, editableDraftText)
                                    scope.launch { snackbarHostState.showSnackbar("Edited draft copied to clipboard.") }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("draft_copy_btn"),
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy draft", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = {
                                    DraftPdfExporter.sharePlainText(context, activeTpl.title.en, editableDraftText)
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("draft_share_btn"),
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share draft", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Save Custom Draft & Reset Template Controls
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().testTag("draft_save_reset_row"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    saveCustomDraft(context, activeTpl.id, language, editableDraftText)
                                    hasUnsavedEdits = false
                                    savedVersionBump++
                                    scope.launch { snackbarHostState.showSnackbar("Custom draft saved on this device.") }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("draft_save_btn"),
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (hasUnsavedEdits) "Save Draft*" else if (isCurrentlySaved) "Update Saved" else "Save Draft", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    clearSavedDraft(context, activeTpl.id, language)
                                    populateDefaultsForTemplate(activeTpl)
                                    editableDraftText = activeTpl.renderBody(fieldValues.toMap(), language)
                                    hasUnsavedEdits = false
                                    savedVersionBump++
                                    scope.launch { snackbarHostState.showSnackbar("Draft reset to standard template.") }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("draft_reset_btn"),
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = "Reset template", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reset", maxLines = 1)
                            }
                        }
                    }

                    // Audio Read-Aloud for reviewing the draft aloud
                    item {
                        AudioReadControlBar(
                            itemId = "draft_${activeTpl.id}",
                            audioReader = audioReader,
                            language = language,
                            textToRead = editableDraftText,
                            playLabel = "Listen Draft",
                        )
                    }

                    if (!isDirectEditMode) {
                        // Structured Field Editor
                        item {
                            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = "Fill Case / Party Details",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    activeTpl.fields.forEach { spec ->
                                        OutlinedTextField(
                                            value = fieldValues[spec.key].orEmpty(),
                                            onValueChange = { newValue ->
                                                fieldValues[spec.key] = newValue
                                                editableDraftText = activeTpl.renderBody(fieldValues.toMap(), language)
                                                hasUnsavedEdits = true
                                            },
                                            label = { Text(spec.label) },
                                            placeholder = { Text(spec.placeholder) },
                                            singleLine = !spec.multiline,
                                            minLines = if (spec.multiline) 2 else 1,
                                            maxLines = if (spec.multiline) 4 else 1,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("draft_field_${spec.key.name.lowercase()}"),
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            editableDraftText = activeTpl.renderBody(fieldValues.toMap(), language)
                                            hasUnsavedEdits = true
                                            isDirectEditMode = true
                                        },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("draft_apply_fields_btn"),
                                    ) {
                                        Text("Apply to Editable Draft")
                                    }
                                }
                            }
                        }
                    }

                    // Directly Editable Full-Text Legal Draft Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("draft_preview_card"),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Editable Ready-to-Use Draft",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                    )
                                    LibraryBadgePill(
                                        text = if (isCurrentlySaved && !hasUnsavedEdits) "Saved" else "Tap to edit",
                                        color = if (isCurrentlySaved && !hasUnsavedEdits) Color(0xFF2563EB) else Color(0xFF0D9488),
                                    )
                                }
                                OutlinedTextField(
                                    value = editableDraftText,
                                    onValueChange = {
                                        editableDraftText = it
                                        hasUnsavedEdits = true
                                    },
                                    minLines = 14,
                                    textStyle = TextStyle(
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("draft_editable_body_input"),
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
