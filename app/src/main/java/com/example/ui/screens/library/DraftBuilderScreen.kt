package com.example.ui.screens.library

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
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

    val filteredTemplates = remember(templates, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) templates
        else templates.filter {
            it.title.matches(searchQuery) ||
                it.subtitle.matches(searchQuery) ||
                it.courtTag.lowercase().contains(q)
        }
    }

    fun selectTemplate(tpl: DraftTemplate) {
        fieldValues.clear()
        val todayDmy = AppDate.today().toDisplayString()
        fieldValues[DraftFieldKey.DATE_DMY] = todayDmy
        fieldValues[DraftFieldKey.CASE_YEAR] = AppDate.currentYear().toString()
        if (advocateName.isNotBlank()) fieldValues[DraftFieldKey.ADVOCATE_NAME] = advocateName
        if (barEnrollmentNo.isNotBlank()) fieldValues[DraftFieldKey.BAR_ENROLLMENT] = barEnrollmentNo
        if (chamberName.isNotBlank()) fieldValues[DraftFieldKey.CHAMBER_NAME] = chamberName
        if (primaryCourt.isNotBlank()) fieldValues[DraftFieldKey.COURT_NAME] = primaryCourt
        selectedTemplate = tpl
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
                                "Edit fields below → Live preview & PDF export"
                            } else {
                                "${templates.size} ready-to-fill templates • Date: dd/MM/yyyy"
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
                        LibraryLanguageBar(selected = language, onSelect = onLanguageChange)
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
                                    LibraryBadgePill(tpl.courtTag, accentColor)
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
                // Interactive Draft Form + Live Preview + Export Actions
                val snapshotMap = fieldValues.toMap()
                val renderedText = activeTpl.renderBody(snapshotMap, language)

                LazyColumn(
                    modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        LibraryLanguageBar(selected = language, onSelect = onLanguageChange)
                    }

                    // Action Buttons Row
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
                                        body = renderedText,
                                    )
                                    scope.launch {
                                        if (result.isSuccess) {
                                            snackbarHostState.showSnackbar("PDF generated & ready to share/print.")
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
                                    DraftPdfExporter.copyToClipboard(context, activeTpl.title.en, renderedText)
                                    scope.launch { snackbarHostState.showSnackbar("Draft copied to clipboard.") }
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
                                    DraftPdfExporter.sharePlainText(context, activeTpl.title.en, renderedText)
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("draft_share_btn"),
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share draft", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Audio Read-Aloud for reviewing the draft aloud
                    item {
                        AudioReadControlBar(
                            itemId = "draft_${activeTpl.id}",
                            audioReader = audioReader,
                            language = language,
                            textToRead = renderedText,
                            playLabel = "Listen Draft",
                        )
                    }

                    // Editable Fields Card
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
                                        onValueChange = { fieldValues[spec.key] = it },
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
                            }
                        }
                    }

                    // Live Formatted Preview Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("draft_preview_card"),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Live Draft Preview",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                )
                                Text(
                                    text = renderedText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Serif,
                                        lineHeight = 19.sp,
                                    ),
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
