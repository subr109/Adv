package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.CasePartyEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.DocumentEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.NotificationChannelType
import com.example.data.local.entity.OrderEntity
import com.example.data.local.entity.ReminderOffsetType
import com.example.documents.PdfScannerHelper
import com.example.domain.CourtCasePayload
import com.example.domain.CourtFetchResult
import com.example.ui.components.AddNoteDialog
import com.example.ui.components.CaseStatusBadge
import com.example.ui.components.CnrMonospaceChip
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ReminderConfigDialog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDetailScreen(
    caseEntity: CaseEntity?,
    client: ClientEntity?,
    parties: List<CasePartyEntity>,
    hearings: List<HearingEntity>,
    orders: List<OrderEntity>,
    notes: List<NoteEntity>,
    documents: List<DocumentEntity>,
    defaultEscalationChannel: NotificationChannelType,
    thirdPartyApiEnabled: Boolean,
    onFetchThirdPartyApi: suspend (String) -> CourtFetchResult,
    onRefreshFromPayload: (CaseEntity, CourtCasePayload) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    onDeleteCase: () -> Unit,
    onAddNote: (title: String, content: String, isPinned: Boolean) -> Unit,
    onDeleteNote: (String) -> Unit,
    onScanImagesToPdf: (title: String, folder: String, tags: String, uris: List<Uri>) -> Unit,
    onUploadDocumentUri: (folder: String, tags: String, uri: Uri) -> Unit,
    onOpenDocument: (DocumentEntity) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onScheduleReminders: (HearingEntity, List<ReminderOffsetType>, NotificationChannelType) -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddNote by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showRefreshChooser by remember { mutableStateOf(false) }
    var showEcourtsWebView by remember { mutableStateOf(false) }
    var docSearch by remember { mutableStateOf("") }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onScanImagesToPdf("Scanned_${caseEntity?.caseNumber ?: "Page"}", "Scanned PDFs", "scan,court", listOf(uri))
        }
    }

    val photoScanLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onScanImagesToPdf("Bundle_${caseEntity?.caseNumber ?: "Doc"}", "Scanned PDFs", "scan,pdf", uris)
        }
    }

    val fileUploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onUploadDocumentUri("Pleadings", "uploaded", uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = caseEntity?.caseTitle ?: "Case Detail",
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (caseEntity != null) {
                        IconButton(
                            onClick = { showRefreshChooser = true },
                            modifier = Modifier.testTag("refresh_cnr_btn"),
                        ) {
                            Icon(Icons.Filled.Sync, contentDescription = "Fetch Latest CNR Status")
                        }
                    }
                    if (hearings.isNotEmpty()) {
                        IconButton(onClick = { showReminderDialog = true }) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = strings.remindersTitle)
                        }
                    }
                    if (caseEntity != null) {
                        IconButton(onClick = {
                            onDeleteCase()
                            onBack()
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = strings.delete)
                        }
                    }
                },
            )
        }
    ) { padding ->
        if (caseEntity == null) {
            EmptyStateCard(
                icon = Icons.Filled.Description,
                message = strings.noDataYet,
                modifier = Modifier.padding(padding).padding(16.dp),
            )
            return@Scaffold
        }

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            val tabs = listOf(
                strings.tabInfo,
                strings.tabParties,
                strings.tabHistory,
                strings.tabOrders,
                strings.tabNotes,
                strings.tabDocs,
            )
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label) },
                        modifier = Modifier.testTag("case_tab_$idx"),
                    )
                }
            }

            when (selectedTab) {
                // INFO TAB
                0 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            CnrMonospaceChip(cnr = caseEntity.cnr)
                            CaseStatusBadge(statusName = caseEntity.status)
                        }
                    }
                    item { InfoRow("Case Number", caseEntity.caseNumber.ifBlank { "-" }) }
                    item { InfoRow("Case Type", caseEntity.caseType) }
                    item { InfoRow("Court & Bench", "${caseEntity.courtName} ${caseEntity.courtNumber}".trim()) }
                    item { InfoRow("Judge", caseEntity.judgeName.ifBlank { "-" }) }
                    item { InfoRow("Next Hearing", caseEntity.nextHearingDate.ifBlank { "Not Scheduled" }) }
                    item { InfoRow("Stage / Purpose", caseEntity.stage.ifBlank { "-" }) }
                    item { InfoRow("Acts & Sections", caseEntity.acts.ifBlank { "-" }) }
                    item { InfoRow("Tags", caseEntity.tags.ifBlank { "-" }) }
                    item { InfoRow("Linked Client", client?.let { "${it.fullName} (${it.phone})" } ?: "Unlinked") }
                    item { InfoRow("Data Source", caseEntity.dataSource) }
                }

                // PARTIES TAB
                1 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (parties.isEmpty()) {
                        item {
                            InfoRow("Petitioner Advocate", caseEntity.petitionerAdvocate.ifBlank { "-" })
                            Spacer(Modifier.height(8.dp))
                            InfoRow("Respondent Advocate", caseEntity.respondentAdvocate.ifBlank { "-" })
                        }
                    } else {
                        items(parties, key = { it.id }) { party ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(party.role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(party.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (party.advocateName.isNotBlank()) {
                                        Text("Counsel: ${party.advocateName}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // HEARING HISTORY TAB
                2 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (hearings.isEmpty()) {
                        item { EmptyStateCard(icon = Icons.Filled.Description, message = strings.noDataYet) }
                    } else {
                        items(hearings, key = { it.id }) { h ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(h.hearingDate, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${h.courtName} • ${h.purpose}", style = MaterialTheme.typography.bodyMedium)
                                    if (h.businessRecorded.isNotBlank()) {
                                        Text(h.businessRecorded, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                // ORDERS TAB
                3 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (orders.isEmpty()) {
                        item { EmptyStateCard(icon = Icons.Filled.Description, message = strings.noDataYet) }
                    } else {
                        items(orders, key = { it.id }) { o ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${o.orderDate} • ${o.orderType}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(o.summaryText, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                // NOTES TAB
                4 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Button(
                            onClick = { showAddNote = true },
                            modifier = Modifier.fillMaxWidth().testTag("case_add_note_btn"),
                        ) {
                            Icon(Icons.Filled.NoteAdd, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.addNoteTitle)
                        }
                    }
                    if (notes.isEmpty()) {
                        item { EmptyStateCard(icon = Icons.Filled.NoteAdd, message = strings.noDataYet) }
                    } else {
                        items(notes, key = { it.id }) { n ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (n.isPinned) {
                                                Icon(Icons.Filled.PushPin, contentDescription = "Pinned", modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                            }
                                            Text(n.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        }
                                        Text(n.content, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    IconButton(onClick = { onDeleteNote(n.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = strings.delete)
                                    }
                                }
                            }
                        }
                    }
                }

                // DOCUMENTS TAB (Camera Scan to PDF, Photo-to-PDF, Upload File, Search by name/tags)
                5 -> {
                    val filteredDocs = remember(documents, docSearch) {
                        val q = docSearch.trim().lowercase()
                        if (q.isEmpty()) documents else documents.filter {
                            it.fileName.lowercase().contains(q) ||
                                it.title.lowercase().contains(q) ||
                                it.tags.lowercase().contains(q) ||
                                it.folderName.lowercase().contains(q)
                        }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val (uri, _) = PdfScannerHelper.createTempCameraUri(context)
                                            pendingCameraUri = uri
                                            cameraLauncher.launch(uri)
                                        },
                                        modifier = Modifier.weight(1f).testTag("camera_scan_pdf_btn"),
                                    ) {
                                        Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Camera PDF", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            photoScanLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Images→PDF", maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { fileUploadLauncher.launch(arrayOf("application/pdf", "image/*", "*/*")) },
                                    modifier = Modifier.fillMaxWidth().testTag("upload_doc_btn"),
                                ) {
                                    Icon(Icons.Filled.UploadFile, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.uploadFile)
                                }
                                OutlinedTextField(
                                    value = docSearch,
                                    onValueChange = { docSearch = it },
                                    placeholder = { Text(strings.searchDocsHint) },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        if (filteredDocs.isEmpty()) {
                            item { EmptyStateCard(icon = Icons.Filled.Folder, message = strings.noDataYet) }
                        } else {
                            items(filteredDocs, key = { it.id }) { doc ->
                                Card(
                                    onClick = { onOpenDocument(doc) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(doc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                "${doc.folderName} • ${(doc.fileSizeBytes / 1024).coerceAtLeast(1)} KB • #${doc.tags}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        IconButton(onClick = { onDeleteDocument(doc.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = strings.delete)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddNote) {
        AddNoteDialog(
            onDismiss = { showAddNote = false },
            onSave = { title, content, pinned ->
                onAddNote(title, content, pinned)
                showAddNote = false
            },
        )
    }

    if (showReminderDialog && hearings.isNotEmpty()) {
        ReminderConfigDialog(
            defaultChannel = defaultEscalationChannel,
            onDismiss = { showReminderDialog = false },
            onConfirm = { offsets, channel ->
                onScheduleReminders(hearings.first(), offsets, channel)
                showReminderDialog = false
            },
        )
    }

    if (showRefreshChooser) {
        caseEntity?.let { currentCase ->
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showRefreshChooser = false },
                title = { Text("Refresh CNR ${currentCase.cnr}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                showRefreshChooser = false
                                showEcourtsWebView = true
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Text(strings.fetchFromEcourtsWebView)
                        }
                        OutlinedButton(
                            onClick = {
                                showRefreshChooser = false
                                scope.launch {
                                    when (val res = onFetchThirdPartyApi(currentCase.cnr)) {
                                        is CourtFetchResult.Success -> onRefreshFromPayload(currentCase, res.payload)
                                        is CourtFetchResult.Disabled -> onShowMessage(res.message)
                                        is CourtFetchResult.Failure -> onShowMessage(res.reason)
                                        is CourtFetchResult.RequiresInteractiveWebView -> showEcourtsWebView = true
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Text(if (thirdPartyApiEnabled) strings.fetchFromThirdPartyApi else "${strings.fetchFromThirdPartyApi} (Off)")
                        }
                    }
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = { showRefreshChooser = false }) { Text(strings.cancel) }
                },
            )
        }
    }

    if (showEcourtsWebView) {
        caseEntity?.let { currentCase ->
            EcourtsWebViewDialog(
                cnr = currentCase.cnr,
                onDismiss = { showEcourtsWebView = false },
                onPayloadExtracted = { payload ->
                    showEcourtsWebView = false
                    onRefreshFromPayload(currentCase, payload)
                },
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}
