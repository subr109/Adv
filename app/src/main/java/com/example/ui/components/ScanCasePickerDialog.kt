package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CaseEntity
import com.example.domain.IndiaCourtDirectory

enum class ScanUploadSource { CAMERA, IMAGES, PDF_FILES }

@Composable
fun ScanCasePickerDialog(
    cases: List<CaseEntity>,
    onDismiss: () -> Unit,
    onSelectCaseAndSource: (caseId: String, source: ScanUploadSource) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedCaseId by remember(cases) { mutableStateOf<String?>(null) }

    val filteredCases = remember(cases, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            cases
        } else {
            cases.filter { cs ->
                cs.caseTitle.lowercase().contains(q) ||
                    cs.caseNumber.lowercase().contains(q) ||
                    cs.caseYear.lowercase().contains(q) ||
                    cs.courtName.lowercase().contains(q) ||
                    cs.caseType.lowercase().contains(q)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.DocumentScanner, contentDescription = null) },
        title = { Text("Choose Case for PDF") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Select which uploaded case should receive the scanned or selected PDF.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (cases.size > 4) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search your cases...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("scan_case_search_input"),
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filteredCases, key = { it.id }) { cs ->
                        val isSelected = selectedCaseId == cs.id
                        val refLabel = IndiaCourtDirectory.formatCaseReference(
                            caseType = cs.caseType,
                            caseNumber = cs.caseNumber,
                            caseYear = cs.caseYear,
                        ).ifBlank { cs.cnr.ifBlank { "CASE" } }

                        Card(
                            onClick = { selectedCaseId = cs.id },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scan_picker_case_${cs.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cs.caseTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "$refLabel • ${cs.courtName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                val activeSelectedId = selectedCaseId
                if (activeSelectedId != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Upload Method",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Button(
                        onClick = { onSelectCaseAndSource(activeSelectedId, ScanUploadSource.CAMERA) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("scan_source_camera_btn"),
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Scan with Camera")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onSelectCaseAndSource(activeSelectedId, ScanUploadSource.IMAGES) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("scan_source_images_btn"),
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Photos", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onSelectCaseAndSource(activeSelectedId, ScanUploadSource.PDF_FILES) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("scan_source_pdf_btn"),
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("PDF File", maxLines = 1)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text("Cancel")
            }
        },
    )
}
