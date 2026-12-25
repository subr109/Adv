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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.domain.IndiaCourtDirectory
import com.example.notifications.WhatsAppAppPreference
import com.example.notifications.WhatsAppHearingReminderHelper
import com.example.ui.components.AddNextHearingDialog
import com.example.ui.components.AddNoteDialog
import com.example.ui.components.CaseStatusBadge
import com.example.ui.components.CnrMonospaceChip
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ReminderConfigDialog
import com.example.ui.components.rememberDirectCaller
import com.example.ui.theme.WhatsAppEmerald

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
    onBack: () -> Unit,
    onEditCase: () -> Unit,
    onDeleteCase: () -> Unit,
    onAddNextHearing: (
        nextDate: String,
        startTimeMinutes: Int,
        courtName: String,
        courtNumber: String,
        judgeName: String,
        purpose: String,
        businessRecorded: String,
    ) -> Unit,
    onAddNote: (title: String, content: String, isPinned: Boolean) -> Unit,
    onDeleteNote: (String) -> Unit,
    onScanImagesToPdf: (title: String, folder: String, tags: String, uris: List<Uri>) -> Unit,
    onUploadDocumentUris: (folder: String, tags: String, uris: List<Uri>) -> Unit,
    onOpenDocument: (DocumentEntity) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onScheduleReminders: (HearingEntity, List<ReminderOffsetType>, NotificationChannelType) -> Unit,
    advocateName: String = "",
    waDefaultTime: String = WhatsAppHearingReminderHelper.DEFAULT_TIME_TEXT,
    waTemplate: String = WhatsAppHearingReminderHelper.DEFAULT_TEMPLATE,
    waAppPreference: WhatsAppAppPreference = WhatsAppAppPreference.AUTO,
    waAutoReminderEnabled: Boolean = true,
    onExportPdf: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val placeDirectCall = rememberDirectCaller()
    val callableNumber = caseEntity?.let {
        it.primaryMobile.ifBlank { it.secondaryMobile.ifBlank { client?.phone.orEmpty() } }
    }.orEmpty()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddNote by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showNextHearingDialog by remember { mutableStateOf(false) }
    var showWhatsAppPreviewDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var docSearch by remember { mutableStateOf("") }
    var selectedDocFolder by remember { mutableStateOf(PdfScannerHelper.DEFAULT_FOLDERS.first()) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onScanImagesToPdf("Scanned_${caseEntity?.caseNumber ?: "Page"}", selectedDocFolder, "scan,court", listOf(uri))
        }
    }

    val photoScanLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onScanImagesToPdf("Bundle_${caseEntity?.caseNumber ?: "Doc"}", selectedDocFolder, "scan,pdf", uris)
        }
    }

    val multiPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onUploadDocumentUris(selectedDocFolder, "pdf,${selectedDocFolder.lowercase()}", uris)
        }
    }

    val multiFileUploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onUploadDocumentUris(selectedDocFolder, "uploaded,${selectedDocFolder.lowercase()}", uris)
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
                    if (callableNumber.isNotBlank()) {
                        IconButton(
                            onClick = { placeDirectCall(callableNumber) },
                            modifier = Modifier.testTag("case_detail_call_btn"),
                        ) {
                            Icon(
                                Icons.Filled.Call,
                                contentDescription = strings.callNow,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    if (caseEntity != null) {
                        IconButton(
                            onClick = onEditCase,
                            modifier = Modifier.testTag("edit_case_btn"),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = strings.editCase)
                        }
                    }
                    if (hearings.isNotEmpty()) {
                        IconButton(onClick = { showReminderDialog = true }) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = strings.remindersTitle)
                        }
                    }
                    if (caseEntity != null) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_case_btn"),
                        ) {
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
                        val refBadge = IndiaCourtDirectory.formatCaseReference(
                            caseType = caseEntity.caseType,
                            caseNumber = caseEntity.caseNumber,
                            caseYear = caseEntity.caseYear,
                        ).ifBlank { caseEntity.cnr.ifBlank { "CASE" } }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            CnrMonospaceChip(cnr = refBadge)
                            CaseStatusBadge(statusName = caseEntity.status)
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (callableNumber.isNotBlank()) {
                                    Button(
                                        onClick = { placeDirectCall(callableNumber) },
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("case_info_call_btn"),
                                    ) {
                                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.callNow, maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = onEditCase,
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("case_info_edit_btn"),
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.editCase, maxLines = 1)
                                }
                            }
                            OutlinedButton(
                                onClick = { showNextHearingDialog = true },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_next_hearing_btn"),
                            ) {
                                Icon(Icons.Filled.EventRepeat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.addNextHearingDate, maxLines = 1)
                            }
                            Button(
                                onClick = { showWhatsAppPreviewDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WhatsAppEmerald,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("case_info_whatsapp_btn"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Send WhatsApp Hearing Notice", maxLines = 1)
                            }
                            if (waAutoReminderEnabled && caseEntity.nextHearingDate.isNotBlank()) {
                                Text(
                                    text = "Auto 2-day WhatsApp alert enabled (09:00 AM before hearing)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WhatsAppEmerald,
                                )
                            }
                            if (onExportPdf != null) {
                                OutlinedButton(
                                    onClick = onExportPdf,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("case_info_pdf_btn"),
                                ) {
                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Download Case PDF", maxLines = 1)
                                }
                            }
                        }
                    }
                    item { InfoRow("Case Type", caseEntity.caseType.ifBlank { "-" }) }
                    item {
                        val numberYear = listOf(caseEntity.caseNumber, caseEntity.caseYear)
                            .filter { it.isNotBlank() }
                            .joinToString(" / ")
                        InfoRow("Case Number & Year", numberYear.ifBlank { "-" })
                    }
                    item { InfoRow("Police Case / FIR No.", caseEntity.policeCaseNumber.ifBlank { "-" }) }
                    item { InfoRow("State", caseEntity.state.ifBlank { "-" }) }
                    item { InfoRow("District", caseEntity.district.ifBlank { "-" }) }
                    item { InfoRow("Court & Bench", "${caseEntity.courtName} ${caseEntity.courtNumber}".trim().ifBlank { "-" }) }
                    item {
                        InfoRow(
                            label = "Permanent Mobile",
                            value = caseEntity.primaryMobile.ifBlank { "-" },
                            onCallClick = caseEntity.primaryMobile.takeIf { it.isNotBlank() }?.let { num ->
                                { placeDirectCall(num) }
                            },
                            callContentDescription = "Call permanent mobile",
                            callTestTag = "call_primary_mobile_btn",
                        )
                    }
                    item {
                        InfoRow(
                            label = "Secondary Mobile",
                            value = caseEntity.secondaryMobile.ifBlank { "-" },
                            onCallClick = caseEntity.secondaryMobile.takeIf { it.isNotBlank() }?.let { num ->
                                { placeDirectCall(num) }
                            },
                            callContentDescription = "Call secondary mobile",
                            callTestTag = "call_secondary_mobile_btn",
                        )
                    }
                    item { InfoRow("Judge", caseEntity.judgeName.ifBlank { "-" }) }
                    item { InfoRow("Next Hearing", caseEntity.nextHearingDate.takeIf { it.isNotBlank() }?.let { com.example.core.util.AppDate.formatIsoToDisplay(it) } ?: "Not Scheduled") }
                    item { InfoRow("Stage / Purpose", caseEntity.stage.ifBlank { "-" }) }
                    item { InfoRow("Acts & Sections", caseEntity.acts.ifBlank { "-" }) }
                    item { InfoRow("Tags", caseEntity.tags.ifBlank { "-" }) }
                    item {
                        InfoRow(
                            label = "Linked Client",
                            value = client?.let { "${it.fullName} (${it.phone})" } ?: "Unlinked",
                            onCallClick = client?.phone?.takeIf { it.isNotBlank() }?.let { num ->
                                { placeDirectCall(num) }
                            },
                            callContentDescription = "Call linked client",
                            callTestTag = "call_linked_client_btn",
                        )
                    }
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
                    item {
                        Button(
                            onClick = { showNextHearingDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("history_add_next_hearing_btn"),
                        ) {
                            Icon(Icons.Filled.EventRepeat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.addNextHearingDate)
                        }
                    }
                    if (hearings.isEmpty()) {
                        item { EmptyStateCard(icon = Icons.Filled.Description, message = strings.noDataYet) }
                    } else {
                        items(hearings, key = { it.id }) { h ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(com.example.core.util.AppDate.formatIsoToDisplay(h.hearingDate), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        listOf(h.courtName, h.courtNumber, h.purpose).filter { it.isNotBlank() }.joinToString(" • "),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    if (h.businessRecorded.isNotBlank()) {
                                        Text(
                                            h.businessRecorded,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (h.nextDateSet.isNotBlank()) {
                                        Text(
                                            "Next date given: ${com.example.core.util.AppDate.formatIsoToDisplay(h.nextDateSet)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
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
                                    Text("${com.example.core.util.AppDate.formatIsoToDisplay(o.orderDate)} • ${o.orderType}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(PdfScannerHelper.DEFAULT_FOLDERS) { folder ->
                                        FilterChip(
                                            selected = selectedDocFolder == folder,
                                            onClick = { selectedDocFolder = folder },
                                            label = { Text(folder, maxLines = 1) },
                                        )
                                    }
                                }
                                Button(
                                    onClick = { multiPdfLauncher.launch(arrayOf("application/pdf")) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("add_multiple_pdfs_btn"),
                                ) {
                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        if (documents.isEmpty()) strings.addPdfButton
                                        else "${strings.addMorePdfsButton} (${documents.size} saved)"
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                val (uri, _) = PdfScannerHelper.createTempCameraUri(context)
                                                pendingCameraUri = uri
                                                cameraLauncher.launch(uri)
                                            }.onFailure {
                                                photoScanLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("camera_scan_pdf_btn"),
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
                                        modifier = Modifier.weight(1f).height(48.dp),
                                    ) {
                                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Images→PDF", maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { multiFileUploadLauncher.launch(arrayOf("application/pdf", "image/*", "*/*")) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("upload_doc_btn"),
                                ) {
                                    Icon(Icons.Filled.UploadFile, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("${strings.uploadFile} (Multiple)")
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
                                        Icon(
                                            imageVector = if (doc.mimeType.contains("pdf", ignoreCase = true)) {
                                                Icons.Filled.PictureAsPdf
                                            } else {
                                                Icons.Filled.Description
                                            },
                                            contentDescription = null,
                                            tint = if (doc.mimeType.contains("pdf", ignoreCase = true)) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            },
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(doc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            val docMeta = buildString {
                                                append(doc.folderName)
                                                append(" • ")
                                                append(PdfScannerHelper.formatFileSize(doc.fileSizeBytes))
                                                if (doc.tags.isNotBlank()) append(" • #${doc.tags}")
                                            }
                                            Text(
                                                docMeta,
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
        val targetHearing = hearings.firstOrNull { it.hearingDate == caseEntity?.nextHearingDate }
            ?: hearings.first()
        ReminderConfigDialog(
            defaultChannel = defaultEscalationChannel,
            onDismiss = { showReminderDialog = false },
            onConfirm = { offsets, channel ->
                onScheduleReminders(targetHearing, offsets, channel)
                showReminderDialog = false
            },
        )
    }

    if (showNextHearingDialog && caseEntity != null) {
        AddNextHearingDialog(
            caseEntity = caseEntity,
            onDismiss = { showNextHearingDialog = false },
            onConfirm = { nextDate, startMins, courtName, courtNo, judge, purpose, business ->
                onAddNextHearing(nextDate, startMins, courtName, courtNo, judge, purpose, business)
                showNextHearingDialog = false
            },
        )
    }

    if (showWhatsAppPreviewDialog && caseEntity != null) {
        val targetHearing = remember(hearings, caseEntity.nextHearingDate) {
            hearings.firstOrNull { it.hearingDate == caseEntity.nextHearingDate } ?: hearings.firstOrNull()
        }
        val waPhone = remember(caseEntity, client) {
            WhatsAppHearingReminderHelper.resolveClientWhatsAppPhone(caseEntity, client)
        }
        val normalizedPhone = remember(waPhone) {
            WhatsAppHearingReminderHelper.normalizeWhatsAppPhone(waPhone)
        }
        val initialMessage = remember(caseEntity, client, targetHearing, advocateName, waDefaultTime, waTemplate) {
            WhatsAppHearingReminderHelper.buildMessageForCase(
                caseEntity = caseEntity,
                client = client,
                hearing = targetHearing,
                advocateName = advocateName,
                defaultTimeText = waDefaultTime,
                template = waTemplate,
            )
        }
        var messageText by remember(initialMessage) { mutableStateOf(initialMessage) }

        AlertDialog(
            onDismissRequest = { showWhatsAppPreviewDialog = false },
            title = { Text("WhatsApp Hearing Notice") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (normalizedPhone.isNotBlank()) {
                            "To: +$normalizedPhone"
                        } else {
                            "No client phone saved — WhatsApp will let you pick a contact."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        label = { Text("Message preview") },
                        minLines = 8,
                        maxLines = 14,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wa_preview_message_input"),
                    )
                    Text(
                        text = "Opens your linked WhatsApp chat pre-filled for one-tap send.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        WhatsAppHearingReminderHelper.openWhatsApp(
                            context = context,
                            phone = waPhone,
                            message = messageText,
                            appPreference = waAppPreference,
                        )
                        showWhatsAppPreviewDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppEmerald,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("wa_preview_send_btn"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Send")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showWhatsAppPreviewDialog = false },
                    modifier = Modifier.height(48.dp),
                ) {
                    Text(strings.cancel)
                }
            },
        )
    }

    if (showDeleteConfirm && caseEntity != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Case?") },
            text = { Text("Are you sure you want to remove \"${caseEntity.caseTitle}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteCase()
                        onBack()
                    },
                    modifier = Modifier.testTag("confirm_delete_case_btn"),
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(strings.cancel) }
            },
        )
    }

}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    onCallClick: (() -> Unit)? = null,
    callContentDescription: String = "Call",
    callTestTag: String? = null,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = if (onCallClick != null) 4.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
            if (onCallClick != null) {
                IconButton(
                    onClick = onCallClick,
                    modifier = if (callTestTag != null) Modifier.testTag(callTestTag) else Modifier,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = callContentDescription,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
