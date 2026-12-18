package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.i18n.LocalAppStrings
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.CaseStatus
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.CourtDataSource
import com.example.domain.CnrValidationResult
import com.example.domain.CnrValidator
import com.example.domain.CourtCasePayload
import com.example.domain.CourtFetchResult
import com.example.domain.EcourtsWebViewCourtProvider
import com.example.ui.components.CaseStatusBadge
import com.example.ui.components.CnrMonospaceChip
import com.example.ui.components.EmptyStateCard
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun CasesListScreen(
    cases: List<CaseEntity>,
    clients: List<ClientEntity>,
    onOpenCase: (String) -> Unit,
    onOpenAddCase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<CaseStatus?>(null) }
    var selectedCourtFilter by remember { mutableStateOf<String?>(null) }
    var selectedTagFilter by remember { mutableStateOf<String?>(null) }

    val courts = remember(cases) { cases.map { it.courtName }.filter { it.isNotBlank() }.distinct().sorted() }
    val tags = remember(cases) {
        cases.flatMap { it.tags.split(",") }.map { it.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val clientMap = remember(clients) { clients.associateBy { it.id } }

    val filteredCases = remember(cases, searchQuery, statusFilter, selectedCourtFilter, selectedTagFilter) {
        val q = searchQuery.trim().lowercase()
        cases.filter { cs ->
            val matchesStatus = statusFilter == null || cs.status == statusFilter!!.name
            val matchesCourt = selectedCourtFilter == null || cs.courtName == selectedCourtFilter
            val matchesTag = selectedTagFilter == null || cs.tags.contains(selectedTagFilter!!, ignoreCase = true)
            val clientName = cs.clientId?.let { clientMap[it]?.fullName }.orEmpty()
            val matchesSearch = q.isEmpty() ||
                cs.cnr.lowercase().contains(q) ||
                cs.caseTitle.lowercase().contains(q) ||
                cs.caseNumber.lowercase().contains(q) ||
                cs.courtName.lowercase().contains(q) ||
                cs.caseType.lowercase().contains(q) ||
                cs.tags.lowercase().contains(q) ||
                clientName.lowercase().contains(q)
            matchesStatus && matchesCourt && matchesTag && matchesSearch
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchCasesHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("cases_search_input"),
            )

            // Status filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { statusFilter = null },
                        label = { Text("${strings.filterAll} (${cases.size})") },
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == CaseStatus.PENDING,
                        onClick = { statusFilter = CaseStatus.PENDING },
                        label = { Text(strings.filterPending) },
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == CaseStatus.DISPOSED,
                        onClick = { statusFilter = CaseStatus.DISPOSED },
                        label = { Text(strings.filterDisposed) },
                    )
                }
                item {
                    FilterChip(
                        selected = statusFilter == CaseStatus.ARCHIVED,
                        onClick = { statusFilter = CaseStatus.ARCHIVED },
                        label = { Text(strings.filterArchived) },
                    )
                }
                items(courts) { court ->
                    FilterChip(
                        selected = selectedCourtFilter == court,
                        onClick = { selectedCourtFilter = if (selectedCourtFilter == court) null else court },
                        label = { Text(court, maxLines = 1) },
                    )
                }
                items(tags) { tag ->
                    FilterChip(
                        selected = selectedTagFilter == tag,
                        onClick = { selectedTagFilter = if (selectedTagFilter == tag) null else tag },
                        label = { Text("#$tag") },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (filteredCases.isEmpty()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(icon = Icons.Filled.Gavel, message = strings.noDataYet)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredCases, key = { it.id }) { cs ->
                        CaseCardRow(
                            caseEntity = cs,
                            clientName = cs.clientId?.let { clientMap[it]?.fullName },
                            onClick = { onOpenCase(cs.id) },
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenAddCase,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_case_fab"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = strings.addCase)
        }
    }
}

@Composable
private fun CaseCardRow(
    caseEntity: CaseEntity,
    clientName: String?,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("case_card_${caseEntity.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CnrMonospaceChip(cnr = caseEntity.cnr)
                CaseStatusBadge(statusName = caseEntity.status)
            }
            Text(
                text = caseEntity.caseTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${caseEntity.caseType} ${if (caseEntity.caseNumber.isNotBlank()) "• ${caseEntity.caseNumber}" else ""} — ${caseEntity.courtName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (caseEntity.nextHearingDate.isNotBlank()) "Next: ${caseEntity.nextHearingDate}" else "Date not set",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                if (!clientName.isNullOrBlank()) {
                    Text(
                        text = clientName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCaseByCnrScreen(
    clients: List<ClientEntity>,
    thirdPartyApiEnabled: Boolean,
    thirdPartyApiBaseUrl: String,
    thirdPartyApiKey: String,
    onSaveThirdPartyApi: (Boolean, String, String) -> Unit,
    onFetchThirdPartyApi: suspend (String) -> CourtFetchResult,
    onBack: () -> Unit,
    onSaveCase: (
        cnr: String,
        caseNumber: String,
        caseTitle: String,
        caseType: String,
        courtName: String,
        courtNumber: String,
        judgeName: String,
        nextHearingDate: String,
        stage: String,
        acts: String,
        tags: String,
        status: CaseStatus,
        clientId: String?,
        source: CourtDataSource,
        payload: CourtCasePayload?,
    ) -> Unit,
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var cnrInput by remember { mutableStateOf("") }
    val cnrValidation = remember(cnrInput) { CnrValidator.validate(cnrInput) }
    var caseNumber by remember { mutableStateOf("") }
    var caseTitle by remember { mutableStateOf("") }
    var caseType by remember { mutableStateOf("Civil / Criminal") }
    var courtName by remember { mutableStateOf("") }
    var courtNumber by remember { mutableStateOf("") }
    var judgeName by remember { mutableStateOf("") }
    var nextHearingDate by remember { mutableStateOf(LocalDate.now().plusDays(7).toString()) }
    var stage by remember { mutableStateOf("") }
    var acts by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(CaseStatus.PENDING) }
    var selectedClientId by remember { mutableStateOf<String?>(null) }
    var dataSource by remember { mutableStateOf(CourtDataSource.MANUAL) }
    var fetchedPayload by remember { mutableStateOf<CourtCasePayload?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isFetchingApi by remember { mutableStateOf(false) }
    var showEcourtsWebView by remember { mutableStateOf(false) }
    var showApiConfigDialog by remember { mutableStateOf(false) }
    var clientDropdownExpanded by remember { mutableStateOf(false) }

    fun applyPayload(p: CourtCasePayload) {
        fetchedPayload = p
        dataSource = p.source
        if (p.caseNumber.isNotBlank()) caseNumber = p.caseNumber
        if (p.caseTitle.isNotBlank()) caseTitle = p.caseTitle
        if (p.caseType.isNotBlank()) caseType = p.caseType
        if (p.courtName.isNotBlank()) courtName = p.courtName
        if (p.courtNumber.isNotBlank()) courtNumber = p.courtNumber
        if (p.judgeName.isNotBlank()) judgeName = p.judgeName
        if (p.nextHearingDate.isNotBlank()) nextHearingDate = p.nextHearingDate
        if (p.stage.isNotBlank()) stage = p.stage
        if (p.acts.isNotBlank()) acts = p.acts
        status = p.status
        statusMessage = "Loaded details via ${p.source.label}. Review and tap Save."
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.addCaseByCnr) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = cnrInput,
                onValueChange = { cnrInput = CnrValidator.normalize(it).take(16) },
                label = { Text(strings.cnrInputLabel) },
                supportingText = {
                    when (cnrValidation) {
                        is CnrValidationResult.Valid -> Text(
                            "${strings.cnrValid}: ${cnrValidation.parsed.stateCode}-${cnrValidation.parsed.establishmentCode}-${cnrValidation.parsed.courtCode} (${cnrValidation.parsed.year})",
                            color = MaterialTheme.colorScheme.primary,
                        )
                        is CnrValidationResult.Invalid -> Text(
                            if (cnrInput.isEmpty()) strings.cnrHelper else cnrValidation.reason
                        )
                    }
                },
                isError = cnrInput.isNotEmpty() && cnrValidation is CnrValidationResult.Invalid,
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cnr_input_field"),
            )

            if (cnrInput.isEmpty()) {
                FilterChip(
                    selected = false,
                    onClick = { cnrInput = "WBKOL10023452025".take(16).let { "WBKO010023452025" } },
                    label = { Text("Fill Sample CNR: WBKO010023452025") },
                    modifier = Modifier.testTag("fill_sample_cnr_chip"),
                )
            }

            // Pluggable CourtDataProvider actions
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.medium,
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("CNR Fetch Providers", style = MaterialTheme.typography.labelLarge)
                        FilterChip(
                            selected = thirdPartyApiEnabled,
                            onClick = { showApiConfigDialog = true },
                            label = { Text(if (thirdPartyApiEnabled) "API: Enabled" else "Configure API") },
                            modifier = Modifier.testTag("configure_api_inline_chip"),
                        )
                    }
                    Button(
                        onClick = { showEcourtsWebView = true },
                        enabled = cnrValidation is CnrValidationResult.Valid,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("fetch_ecourts_webview_btn"),
                    ) {
                        Icon(Icons.Filled.Language, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.fetchFromEcourtsWebView)
                    }
                    OutlinedButton(
                        onClick = {
                            if (!thirdPartyApiEnabled) {
                                showApiConfigDialog = true
                            } else {
                                scope.launch {
                                    isFetchingApi = true
                                    when (val res = onFetchThirdPartyApi(cnrInput)) {
                                        is CourtFetchResult.Success -> applyPayload(res.payload)
                                        is CourtFetchResult.Disabled -> statusMessage = res.message
                                        is CourtFetchResult.Failure -> statusMessage = res.reason
                                        is CourtFetchResult.RequiresInteractiveWebView -> showEcourtsWebView = true
                                    }
                                    isFetchingApi = false
                                }
                            }
                        },
                        enabled = cnrValidation is CnrValidationResult.Valid && !isFetchingApi,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("fetch_third_party_btn"),
                    ) {
                        if (isFetchingApi) {
                            CircularProgressIndicator(modifier = Modifier.height(18.dp).width(18.dp))
                        } else {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (thirdPartyApiEnabled) strings.fetchFromThirdPartyApi
                            else "${strings.fetchFromThirdPartyApi} (Tap to Enable)"
                        )
                    }
                    if (statusMessage != null) {
                        Text(statusMessage!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Manual / Editable Fields (Always usable offline!)
            OutlinedTextField(
                value = caseTitle,
                onValueChange = { caseTitle = it },
                label = { Text(strings.caseTitleLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("case_title_input"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = caseNumber,
                    onValueChange = { caseNumber = it },
                    label = { Text("Case No.") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = caseType,
                    onValueChange = { caseType = it },
                    label = { Text(strings.caseTypeLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedTextField(
                value = courtName,
                onValueChange = { courtName = it },
                label = { Text(strings.courtNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("case_court_input"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = courtNumber,
                    onValueChange = { courtNumber = it },
                    label = { Text(strings.courtNoLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = judgeName,
                    onValueChange = { judgeName = it },
                    label = { Text(strings.judgeNameLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nextHearingDate,
                    onValueChange = { nextHearingDate = it },
                    label = { Text(strings.nextHearingDateLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = stage,
                    onValueChange = { stage = it },
                    label = { Text(strings.stageLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedTextField(
                value = acts,
                onValueChange = { acts = it },
                label = { Text(strings.actsLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = tags,
                onValueChange = { tags = it },
                label = { Text(strings.tagsLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            // Client Link Dropdown
            ExposedDropdownMenuBox(
                expanded = clientDropdownExpanded,
                onExpandedChange = { clientDropdownExpanded = !clientDropdownExpanded },
            ) {
                val selectedName = clients.firstOrNull { it.id == selectedClientId }?.fullName ?: "None"
                OutlinedTextField(
                    value = selectedName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(strings.linkedClientLabel) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientDropdownExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(
                    expanded = clientDropdownExpanded,
                    onDismissRequest = { clientDropdownExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("None") },
                        onClick = { selectedClientId = null; clientDropdownExpanded = false },
                    )
                    clients.forEach { client ->
                        DropdownMenuItem(
                            text = { Text("${client.fullName} (${client.phone})") },
                            onClick = { selectedClientId = client.id; clientDropdownExpanded = false },
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val normalized = (cnrValidation as CnrValidationResult.Valid).parsed.normalized
                    onSaveCase(
                        normalized,
                        caseNumber.trim(),
                        caseTitle.trim(),
                        caseType.trim(),
                        courtName.trim(),
                        courtNumber.trim(),
                        judgeName.trim(),
                        nextHearingDate.trim(),
                        stage.trim(),
                        acts.trim(),
                        tags.trim(),
                        status,
                        selectedClientId,
                        dataSource,
                        fetchedPayload,
                    )
                },
                enabled = cnrValidation is CnrValidationResult.Valid,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_case_button"),
            ) {
                Text(strings.saveCaseLocally)
            }
        }
    }

    if (showEcourtsWebView) {
        EcourtsWebViewDialog(
            cnr = cnrInput,
            onDismiss = { showEcourtsWebView = false },
            onPayloadExtracted = { payload ->
                showEcourtsWebView = false
                applyPayload(payload)
            },
        )
    }

    if (showApiConfigDialog) {
        var en by remember { mutableStateOf(true) }
        var url by remember { mutableStateOf(thirdPartyApiBaseUrl) }
        var key by remember { mutableStateOf(thirdPartyApiKey) }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showApiConfigDialog = false },
            title = { Text("Enable 3rd-Party Court API") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Adapter Enabled")
                        androidx.compose.material3.Switch(checked = en, onCheckedChange = { en = it })
                    }
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("API Base URL") }, singleLine = true)
                    OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("API Key / Token") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveThirdPartyApi(en, url, key)
                    showApiConfigDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showApiConfigDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EcourtsWebViewDialog(
    cnr: String,
    onDismiss: () -> Unit,
    onPayloadExtracted: (CourtCasePayload) -> Unit,
) {
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var extractionError by remember { mutableStateOf<String?>(null) }
    var pageLoading by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Official eCourts Portal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "CNR $cnr auto-filled where supported. Solve CAPTCHA, search, then tap Import.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = {
                            clipboard.setText(androidx.compose.ui.text.AnnotatedString(cnr))
                        }) { Text("Copy") }
                        OutlinedButton(onClick = onDismiss) { Text("Close") }
                    }
                }

                if (pageLoading) {
                    androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                if (extractionError != null) {
                    Text(
                        text = extractionError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }

                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    pageLoading = false
                                    view?.evaluateJavascript(EcourtsWebViewCourtProvider.buildPrefillCnrJs(cnr), null)
                                }
                            }
                            loadUrl("https://services.ecourts.gov.in/ecourts_home/index.php?p=casestatus/index")
                            webViewRef = this
                        }
                    },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            webViewRef?.evaluateJavascript(EcourtsWebViewCourtProvider.buildPrefillCnrJs(cnr), null)
                        },
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Fill CNR")
                    }
                    Button(
                        onClick = {
                            webViewRef?.evaluateJavascript(EcourtsWebViewCourtProvider.EXTRACT_CASE_TEXT_JS) { result ->
                                val unescaped = org.json.JSONTokener(result ?: "\"\"").nextValue() as? String ?: ""
                                val parsed = EcourtsWebViewCourtProvider.parseExtractedPageText(cnr, unescaped)
                                if (parsed != null) {
                                    onPayloadExtracted(parsed)
                                } else {
                                    extractionError = "Could not detect case table on current page. Ensure search results are visible or use Manual Entry."
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) {
                        Text("Import Case Fields from Page")
                    }
                }
            }
        }
    }
}
