package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.CaseStatus
import com.example.data.local.entity.ClientEntity
import com.example.domain.IndiaCourtDirectory
import com.example.ui.components.CaseStatusBadge
import com.example.ui.components.CnrMonospaceChip
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.rememberDirectCaller

@Composable
fun CasesListScreen(
    cases: List<CaseEntity>,
    clients: List<ClientEntity>,
    documentCountsByCase: Map<String, Int> = emptyMap(),
    onOpenCase: (String) -> Unit,
    onOpenAddCase: () -> Unit,
    onExportCasePdf: (CaseEntity) -> Unit = {},
    onExportAllCasesPdf: () -> Unit = {},
    focusSearchTrigger: Int = 0,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val placeDirectCall = rememberDirectCaller()
    val searchFocusRequester = remember { FocusRequester() }
    var searchQuery by remember { mutableStateOf("") }
    LaunchedEffect(focusSearchTrigger) {
        if (focusSearchTrigger > 0) {
            runCatching { searchFocusRequester.requestFocus() }
        }
    }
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
                cs.caseTitle.lowercase().contains(q) ||
                cs.caseNumber.lowercase().contains(q) ||
                cs.caseYear.lowercase().contains(q) ||
                cs.policeCaseNumber.lowercase().contains(q) ||
                cs.state.lowercase().contains(q) ||
                cs.district.lowercase().contains(q) ||
                cs.courtName.lowercase().contains(q) ||
                cs.caseType.lowercase().contains(q) ||
                cs.primaryMobile.lowercase().contains(q) ||
                cs.secondaryMobile.lowercase().contains(q) ||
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
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp)
                    .focusRequester(searchFocusRequester)
                    .testTag("cases_search_input"),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${filteredCases.size} case${if (filteredCases.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onExportAllCasesPdf,
                    enabled = cases.isNotEmpty(),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("export_all_cases_pdf_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PictureAsPdf,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Export All Cases PDF", maxLines = 1)
                }
            }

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
                        val linkedClient = cs.clientId?.let { clientMap[it] }
                        CaseCardRow(
                            caseEntity = cs,
                            clientName = linkedClient?.fullName,
                            clientPhone = linkedClient?.phone,
                            documentCount = documentCountsByCase[cs.id] ?: 0,
                            onCall = placeDirectCall,
                            onDownloadPdf = { onExportCasePdf(cs) },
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
    clientPhone: String?,
    documentCount: Int,
    onCall: (String) -> Unit,
    onDownloadPdf: () -> Unit,
    onClick: () -> Unit,
) {
    val callableNumber = remember(caseEntity.primaryMobile, caseEntity.secondaryMobile, clientPhone) {
        caseEntity.primaryMobile.ifBlank { caseEntity.secondaryMobile.ifBlank { clientPhone.orEmpty() } }
    }
    val refBadge = remember(caseEntity.caseType, caseEntity.caseNumber, caseEntity.caseYear, caseEntity.cnr) {
        IndiaCourtDirectory.formatCaseReference(
            caseType = caseEntity.caseType,
            caseNumber = caseEntity.caseNumber,
            caseYear = caseEntity.caseYear,
        ).ifBlank { caseEntity.cnr.ifBlank { "CASE" } }
    }
    val locationLine = remember(caseEntity.courtName, caseEntity.district, caseEntity.state) {
        listOf(caseEntity.courtName, caseEntity.district, caseEntity.state)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
    }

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
                CnrMonospaceChip(cnr = refBadge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CaseStatusBadge(statusName = caseEntity.status)
                    IconButton(
                        onClick = onDownloadPdf,
                        modifier = Modifier.testTag("case_card_pdf_${caseEntity.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = "Download case PDF",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (callableNumber.isNotBlank()) {
                        IconButton(
                            onClick = { onCall(callableNumber) },
                            modifier = Modifier.testTag("case_card_call_${caseEntity.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = "Call client",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
            Text(
                text = caseEntity.caseTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (caseEntity.policeCaseNumber.isNotBlank()) {
                Text(
                    text = "Police Case: ${caseEntity.policeCaseNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = locationLine,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (caseEntity.nextHearingDate.isNotBlank()) "Next: ${com.example.core.util.AppDate.formatIsoToDisplay(caseEntity.nextHearingDate)}" else "Date not set",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (documentCount > 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PictureAsPdf,
                                    contentDescription = "$documentCount documents",
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "$documentCount PDF${if (documentCount == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    val rightTag = caseEntity.primaryMobile.ifBlank { clientName.orEmpty() }
                    if (rightTag.isNotBlank()) {
                        Text(
                            text = rightTag,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PdfReadyActionDialog(
    title: String,
    fileName: String,
    onSaveToDevice: () -> Unit,
    onSharePdf: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.PictureAsPdf,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PDF ready: $fileName",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Choose whether to save this PDF to your device or share/open it in a PDF viewer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onSharePdf,
                    modifier = Modifier.height(48.dp).testTag("pdf_dialog_share_btn"),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Share")
                }
                Button(
                    onClick = onSaveToDevice,
                    modifier = Modifier.height(48.dp).testTag("pdf_dialog_save_btn"),
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp),
            ) {
                Text("Close")
            }
        },
    )
}

