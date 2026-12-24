package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.local.entity.CaseStatus
import com.example.data.local.entity.ClientEntity
import com.example.documents.PdfScannerHelper
import com.example.documents.PendingPdfAttachment
import com.example.domain.IndiaCourtDirectory

@Composable
internal fun ContactNumbersSection(
    primaryMobile: String,
    onPrimaryMobileChange: (String) -> Unit,
    secondaryMobile: String,
    onSecondaryMobileChange: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    FormSectionCard(
        icon = Icons.Filled.Phone,
        title = strings.contactNumbersSectionTitle,
    ) {
        OutlinedTextField(
            value = primaryMobile,
            onValueChange = { input ->
                onPrimaryMobileChange(input.filter { it.isDigit() || it == '+' || it == ' ' }.take(16))
            },
            label = { Text(strings.permanentMobileLabel) },
            placeholder = { Text("+91 98XXXXXXXX") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("permanent_mobile_input"),
        )
        OutlinedTextField(
            value = secondaryMobile,
            onValueChange = { input ->
                onSecondaryMobileChange(input.filter { it.isDigit() || it == '+' || it == ' ' }.take(16))
            },
            label = { Text(strings.secondaryMobileLabel) },
            placeholder = { Text("Alternate mobile (optional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("secondary_mobile_input"),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HearingDetailsSection(
    status: CaseStatus,
    onStatusChange: (CaseStatus) -> Unit,
    showInlineCourtNumber: Boolean,
    courtNumber: String,
    onCourtNumberChange: (String) -> Unit,
    judgeName: String,
    onJudgeNameChange: (String) -> Unit,
    nextHearingDate: String,
    onNextHearingDateChange: (String) -> Unit,
    stage: String,
    onStageChange: (String) -> Unit,
    acts: String,
    onActsChange: (String) -> Unit,
    tags: String,
    onTagsChange: (String) -> Unit,
    clients: List<ClientEntity>,
    selectedClientId: String?,
    onSelectClientId: (String?) -> Unit,
) {
    val strings = LocalAppStrings.current
    var clientExpanded by remember { mutableStateOf(false) }

    FormSectionCard(
        icon = Icons.Filled.Gavel,
        title = "Hearing & Diary Details (Optional)",
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CaseStatus.entries.forEach { st ->
                FilterChip(
                    selected = status == st,
                    onClick = { onStatusChange(st) },
                    label = { Text(st.label) },
                )
            }
        }
        if (showInlineCourtNumber) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = courtNumber,
                    onValueChange = onCourtNumberChange,
                    label = { Text(strings.courtNoLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("court_number_input"),
                )
                OutlinedTextField(
                    value = judgeName,
                    onValueChange = onJudgeNameChange,
                    label = { Text(strings.judgeNameLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            OutlinedTextField(
                value = judgeName,
                onValueChange = onJudgeNameChange,
                label = { Text(strings.judgeNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = nextHearingDate,
                onValueChange = onNextHearingDateChange,
                label = { Text(strings.nextHearingDateLabel) },
                placeholder = { Text("DD/MM/YYYY") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = stage,
                onValueChange = onStageChange,
                label = { Text(strings.stageLabel) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
        OutlinedTextField(
            value = acts,
            onValueChange = onActsChange,
            label = { Text(strings.actsLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = tags,
            onValueChange = onTagsChange,
            label = { Text(strings.tagsLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        ExposedDropdownMenuBox(
            expanded = clientExpanded,
            onExpandedChange = { clientExpanded = !clientExpanded },
        ) {
            val selectedName = clients.firstOrNull { it.id == selectedClientId }?.fullName ?: "None"
            OutlinedTextField(
                value = selectedName,
                onValueChange = {},
                readOnly = true,
                label = { Text(strings.linkedClientLabel) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientExpanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
            )
            ExposedDropdownMenu(
                expanded = clientExpanded,
                onDismissRequest = { clientExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text("None") },
                    onClick = { onSelectClientId(null); clientExpanded = false },
                )
                clients.forEach { client ->
                    DropdownMenuItem(
                        text = { Text("${client.fullName} (${client.phone})") },
                        onClick = { onSelectClientId(client.id); clientExpanded = false },
                    )
                }
            }
        }
    }
}

@Composable
internal fun PdfAttachmentsSection(
    selectedPdfFolder: String,
    onSelectPdfFolder: (String) -> Unit,
    attachedPdfs: List<PendingPdfAttachment>,
    onRemovePdf: (Int) -> Unit,
    onPickPdfs: () -> Unit,
) {
    val strings = LocalAppStrings.current
    FormSectionCard(
        icon = Icons.Filled.PictureAsPdf,
        title = if (attachedPdfs.isEmpty()) {
            strings.caseDocumentsSectionTitle
        } else {
            "${strings.caseDocumentsSectionTitle} (${attachedPdfs.size})"
        },
    ) {
        Text(
            text = "Folder for next PDF(s)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PdfScannerHelper.DEFAULT_FOLDERS) { folder ->
                FilterChip(
                    selected = selectedPdfFolder == folder,
                    onClick = { onSelectPdfFolder(folder) },
                    label = { Text(folder, maxLines = 1) },
                )
            }
        }

        if (attachedPdfs.isEmpty()) {
            Text(
                text = strings.noPdfsAttachedHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            attachedPdfs.forEachIndexed { index, pdf ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("attached_pdf_item_$index"),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pdf.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${pdf.folderName} • ${PdfScannerHelper.formatFileSize(pdf.sizeBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { onRemovePdf(index) },
                            modifier = Modifier.testTag("remove_pdf_$index"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Remove ${pdf.displayName}",
                            )
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onPickPdfs,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("add_case_pdfs_btn"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (attachedPdfs.isEmpty()) strings.addPdfButton else strings.addMorePdfsButton)
        }
    }
}

@Composable
internal fun CaseTypePickerDialog(
    selectedType: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filteredTypes = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) IndiaCourtDirectory.caseTypes
        else IndiaCourtDirectory.caseTypes.filter {
            it == IndiaCourtDirectory.OTHER_OPTION || it.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Case Type") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search TS, GR, Bail, 138, Writ, MAT...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("case_type_search_input"),
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(filteredTypes) { item ->
                        val isSelected = item == selectedType
                        Surface(
                            onClick = { onSelect(item) },
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}
