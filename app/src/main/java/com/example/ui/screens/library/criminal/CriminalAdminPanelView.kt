package com.example.ui.screens.library.criminal

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.BuildConfig
import com.example.core.util.AppDate
import com.example.data.repository.CriminalLawCsvParser
import com.example.data.repository.CriminalLawRepository
import com.example.documents.DraftPdfExporter
import com.example.domain.library.CriminalLawDataset
import com.example.domain.library.LegalAmendmentRecord
import com.example.domain.library.LegalJudgmentRecord
import com.example.domain.library.LegalMappingRecord
import com.example.domain.library.LegalOfficialSourceRecord
import com.example.domain.library.LegalSectionRecord
import com.example.ui.screens.library.LibraryBadgePill
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

@Composable
fun CriminalAdminPanelView(
    dataset: CriminalLawDataset,
    onDatasetUpdated: (CriminalLawDataset) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentEmail by remember { mutableStateOf(CriminalLawRepository.currentAdminEmail()) }
    var isCloudAdmin by remember { mutableStateOf(CriminalLawRepository.isSignedInAdmin()) }
    var isBusy by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var progressLabel by remember { mutableStateOf("") }

    var showAddSectionDialog by remember { mutableStateOf(false) }
    var showAddJudgmentDialog by remember { mutableStateOf(false) }
    var showAddMappingDialog by remember { mutableStateOf(false) }
    var showAddSourceDialog by remember { mutableStateOf(false) }

    val jsonPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isBusy = true
            progress = 0f
            progressLabel = "Reading JSON file..."
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: throw IllegalStateException("Unable to read file.")
            }.getOrNull()
            if (text == null) {
                isBusy = false
                onMessage("Could not read selected JSON file.")
                return@launch
            }
            val res = CriminalLawRepository.importJsonStaged(
                context = context,
                jsonText = text,
                sourceLabel = uri.lastPathSegment ?: "staged_import.json",
                onProgress = { done, total ->
                    progress = if (total > 0) done.toFloat() / total else 1f
                    progressLabel = "Importing JSON: $done / $total records"
                },
            )
            isBusy = false
            res.fold(
                onSuccess = { job ->
                    onDatasetUpdated(CriminalLawRepository.loadDataset(context))
                    onMessage("Imported ${job.processedRecords} records cleanly.")
                },
                onFailure = { err -> onMessage("JSON import failed: ${err.message}") },
            )
        }
    }

    val csvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isBusy = true
            progress = 0f
            progressLabel = "Parsing CSV rows..."
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: throw IllegalStateException("Unable to read file.")
            }.getOrNull()
            if (text == null) {
                isBusy = false
                onMessage("Could not read selected CSV file.")
                return@launch
            }
            val res = CriminalLawRepository.importCsvStaged(
                context = context,
                csvText = text,
                sourceLabel = uri.lastPathSegment ?: "staged_import.csv",
                onProgress = { done, total ->
                    progress = if (total > 0) done.toFloat() / total else 1f
                    progressLabel = "Importing CSV: $done / $total sections"
                },
            )
            isBusy = false
            res.fold(
                onSuccess = { job ->
                    onDatasetUpdated(CriminalLawRepository.loadDataset(context))
                    onMessage("Imported ${job.processedRecords} CSV section(s).")
                },
                onFailure = { err -> onMessage("CSV import failed: ${err.message}") },
            )
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        val label = uri.lastPathSegment ?: "official_bare_act.pdf"
        val updated = CriminalLawRepository.attachLocalPdf(context, "bns_2023", label, uri.toString())
        onDatasetUpdated(updated)
        onMessage("Attached official PDF: $label")
    }

    fun signInWithGoogleForAdmin() {
        scope.launch {
            isBusy = true
            try {
                val activity = context.findActivity() ?: throw IllegalStateException("Activity context unavailable.")
                val webClientIdRes = context.resources.getIdentifier(
                    "default_web_client_id",
                    "string",
                    context.packageName,
                )
                val webClientId = if (webClientIdRes != 0) {
                    context.getString(webClientIdRes)
                } else {
                    BuildConfig.GOOGLE_WEB_CLIENT_ID
                }
                if (webClientId.isBlank()) {
                    throw IllegalStateException("Google OAuth client ID is not configured in this build.")
                }
                val option = GetSignInWithGoogleOption.Builder(webClientId).build()
                val req = GetCredentialRequest.Builder().addCredentialOption(option).build()
                val credResp = CredentialManager.create(activity).getCredential(activity, req)
                val cred = credResp.credential
                if (cred is CustomCredential &&
                    cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleId = GoogleIdTokenCredential.createFrom(cred.data)
                    val fbCred = GoogleAuthProvider.getCredential(googleId.idToken, null)
                    FirebaseAuth.getInstance().signInWithCredential(fbCred).await()
                    currentEmail = CriminalLawRepository.currentAdminEmail()
                    isCloudAdmin = CriminalLawRepository.isSignedInAdmin()
                    onMessage(
                        if (isCloudAdmin) "Signed in as verified Cloud Admin: $currentEmail"
                        else "Signed in as $currentEmail (read-only published access)"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: GetCredentialCancellationException) {
                Log.w("Auth", "Admin Google sign-in cancelled", e)
                onMessage("Google sign-in cancelled.")
            } catch (e: GetCredentialException) {
                Log.w("Auth", "Admin CredentialManager error", e)
                onMessage("Google sign-in unavailable: ${e.message}")
            } catch (e: Exception) {
                onMessage("Sign-in failed: ${e.message}")
            } finally {
                isBusy = false
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Cloud Admin Auth & Sync Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Firebase Firestore Cloud Sync", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = if (currentEmail != null) {
                        "Signed in: $currentEmail • Role: ${if (isCloudAdmin) "Verified Admin (Write Enabled)" else "Reader (Published Only)"}"
                    } else {
                        "Optional Google Sign-In for cloud sync & admin publishing to Firestore. Offline reading & local staging work without signing in."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (currentEmail == null) {
                    Button(
                        onClick = { signInWithGoogleForAdmin() },
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("crim_admin_google_signin_btn"),
                    ) {
                        Text("Sign in with Google (Cloud Admin)")
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    isBusy = true
                                    progressLabel = "Syncing published sections..."
                                    val res = CriminalLawRepository.syncPublishedFromFirestore(context)
                                    isBusy = false
                                    res.fold(
                                        onSuccess = { count ->
                                            onDatasetUpdated(CriminalLawRepository.loadDataset(context))
                                            onMessage("Synced $count section(s) from Firestore.")
                                        },
                                        onFailure = { onMessage("Sync failed: ${it.message}") },
                                    )
                                }
                            },
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pull Cloud", maxLines = 1)
                        }
                        if (isCloudAdmin) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        isBusy = true
                                        progress = 0f
                                        val res = CriminalLawRepository.pushDatasetToFirestore(
                                            context = context,
                                            dataset = dataset,
                                            onProgress = { done, total ->
                                                progress = if (total > 0) done.toFloat() / total else 1f
                                                progressLabel = "Publishing to Firestore: $done / $total"
                                            },
                                        )
                                        isBusy = false
                                        res.fold(
                                            onSuccess = { count -> onMessage("Published $count record(s) to Firestore.") },
                                            onFailure = { onMessage("Publish failed: ${it.message}") },
                                        )
                                    }
                                },
                                enabled = !isBusy,
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_admin_publish_cloud_btn"),
                            ) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Push Cloud", maxLines = 1)
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            scope.launch {
                                withContext(NonCancellable) {
                                    FirebaseAuth.getInstance().signOut()
                                }
                                currentEmail = null
                                isCloudAdmin = false
                                onMessage("Signed out of Cloud Admin.")
                            }
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Sign out of Cloud Admin")
                    }
                }
            }
        }

        if (isBusy) {
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(progressLabel.ifBlank { "Working..." }, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Staged Import (JSON / CSV / Official PDF)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Staged Bare Act Import & Official PDFs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Import verified India Code Bare Acts in stages (JSON or CSV) with automatic progress tracking and audit logging.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { jsonPicker.launch(arrayOf("application/json", "text/plain")) },
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_admin_import_json_btn"),
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Import JSON", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { csvPicker.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain")) },
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_admin_import_csv_btn"),
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Import CSV", maxLines = 1)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            DraftPdfExporter.copyToClipboard(context, "CSV Template Header", CriminalLawCsvParser.CSV_TEMPLATE_HEADER)
                            onMessage("Copied CSV header template.")
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("CSV Header", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_admin_upload_pdf_btn"),
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Attach PDF", maxLines = 1)
                    }
                }
                if (dataset.localPdfs.isNotEmpty()) {
                    dataset.localPdfs.takeLast(3).forEach { pdf ->
                        Text("• ${pdf.title} (${pdf.addedDate})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Manual Admin CRUD Actions
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add / Edit Legal Content", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showAddSectionDialog = true },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_admin_add_section_btn"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Section", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showAddJudgmentDialog = true },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_admin_add_judgment_btn"),
                    ) {
                        Text("+ Judgment", maxLines = 1)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showAddMappingDialog = true },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_admin_add_mapping_btn"),
                    ) {
                        Text("+ Mapping", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showAddSourceDialog = true },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("crim_admin_add_source_btn"),
                    ) {
                        Text("+ Source / Amend.", maxLines = 1)
                    }
                }
            }
        }

        // Quick Verify & Publish Toggles
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Verification & Publish Queue (${dataset.sections.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                dataset.sections.take(8).forEach { sec ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${sec.actCode} ${sec.sectionNumber} — ${sec.titleEn}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LibraryBadgePill(sec.verificationStatus, if (sec.verificationStatus == "verified") Color(0xFF2E6B4F) else Color(0xFF9E5A16))
                                LibraryBadgePill(sec.status, if (sec.status == "published") Color(0xFF1A4F8B) else Color(0xFF6B6B6B))
                            }
                        }
                        TextButton(
                            onClick = {
                                val nextVerif = if (sec.verificationStatus == "verified") "unverified" else "verified"
                                val updated = CriminalLawRepository.upsertSectionAndExplanations(
                                    context = context,
                                    section = sec.copy(
                                        verificationStatus = nextVerif,
                                        lastVerifiedDate = AppDate.today().toDisplayString(),
                                        version = sec.version + 1,
                                    ),
                                    actorEmail = currentEmail ?: "Local Admin",
                                )
                                onDatasetUpdated(updated)
                                onMessage("Marked ${sec.actCode} ${sec.sectionNumber} as $nextVerif")
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(if (sec.verificationStatus == "verified") "Unverify" else "Verify")
                        }
                        TextButton(
                            onClick = {
                                val nextStatus = if (sec.status == "published") "draft" else "published"
                                val updated = CriminalLawRepository.upsertSectionAndExplanations(
                                    context = context,
                                    section = sec.copy(status = nextStatus, version = sec.version + 1),
                                    actorEmail = currentEmail ?: "Local Admin",
                                )
                                onDatasetUpdated(updated)
                                onMessage("Set ${sec.actCode} ${sec.sectionNumber} to $nextStatus")
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(if (sec.status == "published") "Hide" else "Publish")
                        }
                    }
                }
            }
        }

        // Import Jobs & Audit Logs
        if (dataset.importJobs.isNotEmpty() || dataset.auditLogs.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Import Jobs & Audit Log", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    dataset.importJobs.takeLast(5).reversed().forEach { job ->
                        Text("Import: ${job.sourceLabel} — ${job.processedRecords}/${job.totalRecords} (${job.jobStatus}) • ${job.createdDateLabel}", style = MaterialTheme.typography.labelSmall)
                    }
                    dataset.auditLogs.takeLast(8).reversed().forEach { log ->
                        Text("${log.timestampLabel} • ${log.action}: ${log.summary}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showAddSectionDialog) {
        AddSectionDialog(
            onDismiss = { showAddSectionDialog = false },
            onSave = { sec, enExp, bnExp ->
                val updated = CriminalLawRepository.upsertSectionAndExplanations(
                    context = context,
                    section = sec,
                    simplifiedEnglish = enExp,
                    bengaliExplanation = bnExp,
                    actorEmail = currentEmail ?: "Local Admin",
                )
                onDatasetUpdated(updated)
                showAddSectionDialog = false
                onMessage("Saved ${sec.actCode} Sec. ${sec.sectionNumber}")
            },
        )
    }

    if (showAddJudgmentDialog) {
        AddJudgmentDialog(
            onDismiss = { showAddJudgmentDialog = false },
            onSave = { j ->
                onDatasetUpdated(CriminalLawRepository.upsertJudgment(context, j, currentEmail ?: "Local Admin"))
                showAddJudgmentDialog = false
                onMessage("Added judgment ${j.caseName}")
            },
        )
    }

    if (showAddMappingDialog) {
        AddMappingDialog(
            onDismiss = { showAddMappingDialog = false },
            onSave = { m ->
                onDatasetUpdated(CriminalLawRepository.upsertMapping(context, m, currentEmail ?: "Local Admin"))
                showAddMappingDialog = false
                onMessage("Linked ${m.oldSectionNumber} ↔ ${m.newSectionNumber}")
            },
        )
    }

    if (showAddSourceDialog) {
        AddSourceAmendmentDialog(
            onDismiss = { showAddSourceDialog = false },
            onSave = { am, src ->
                onDatasetUpdated(CriminalLawRepository.addAmendmentAndSource(context, am, src, currentEmail ?: "Local Admin"))
                showAddSourceDialog = false
                onMessage("Saved official source / amendment record")
            },
        )
    }
}

@Composable
private fun AddSectionDialog(
    onDismiss: () -> Unit,
    onSave: (LegalSectionRecord, String, String) -> Unit,
) {
    var actId by remember { mutableStateOf("bns_2023") }
    var secNum by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var titleBn by remember { mutableStateOf("") }
    var bareText by remember { mutableStateOf("") }
    var engExp by remember { mutableStateOf("") }
    var bnExp by remember { mutableStateOf("") }
    var sourceUrl by remember { mutableStateOf("https://www.indiacode.nic.in/") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add / Edit Section", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("bns_2023" to "BNS", "bnss_2023" to "BNSS", "bsa_2023" to "BSA").forEach { (id, lbl) ->
                        FilterChip(selected = actId == id, onClick = { actId = id }, label = { Text(lbl) }, modifier = Modifier.minimumInteractiveComponentSize())
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("ipc_1860" to "IPC", "crpc_1973" to "CrPC", "iea_1872" to "IEA").forEach { (id, lbl) ->
                        FilterChip(selected = actId == id, onClick = { actId = id }, label = { Text(lbl) }, modifier = Modifier.minimumInteractiveComponentSize())
                    }
                }
                OutlinedTextField(value = secNum, onValueChange = { secNum = it }, label = { Text("Section Number") }, singleLine = true)
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }, singleLine = true)
                OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("শিরোনাম (বাংলা)") }, singleLine = true)
                OutlinedTextField(value = bareText, onValueChange = { bareText = it }, label = { Text("Exact Bare Act Text") }, minLines = 3)
                OutlinedTextField(value = engExp, onValueChange = { engExp = it }, label = { Text("Simplified English Explanation") }, minLines = 2)
                OutlinedTextField(value = bnExp, onValueChange = { bnExp = it }, label = { Text("সহজ বাংলা ব্যাখ্যা") }, minLines = 2)
                OutlinedTextField(value = sourceUrl, onValueChange = { sourceUrl = it }, label = { Text("Official Source URL") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val code = actId.substringBefore("_").uppercase()
                    val cleanNum = secNum.trim()
                    if (cleanNum.isBlank()) return@Button
                    val id = "${code.lowercase()}_${cleanNum.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"
                    onSave(
                        LegalSectionRecord(
                            id = id,
                            actId = actId,
                            actCode = code,
                            chapterId = "${code.lowercase()}_ch_1",
                            sectionNumber = cleanNum,
                            sectionOrder = cleanNum.filter { it.isDigit() }.toIntOrNull() ?: 999,
                            titleEn = titleEn.ifBlank { "Section $cleanNum" },
                            titleBn = titleBn.ifBlank { "ধারা $cleanNum" },
                            bareActText = bareText.ifBlank { "Pending verbatim Bare Act import." },
                            sourceUrl = sourceUrl.trim(),
                            lastVerifiedDate = AppDate.today().toDisplayString(),
                            verificationStatus = if (bareText.isNotBlank()) "verified" else "unverified",
                            status = "published",
                        ),
                        engExp,
                        bnExp,
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") } },
    )
}

@Composable
private fun AddJudgmentDialog(onDismiss: () -> Unit, onSave: (LegalJudgmentRecord) -> Unit) {
    var caseName by remember { mutableStateOf("") }
    var citation by remember { mutableStateOf("") }
    var court by remember { mutableStateOf("Supreme Court of India") }
    var date by remember { mutableStateOf(AppDate.today().toDisplayString()) }
    var sectionId by remember { mutableStateOf("bns_103") }
    var decision by remember { mutableStateOf("") }
    var ratio by remember { mutableStateOf("") }
    var lawEra by remember { mutableStateOf("old_law") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Verified Judgment", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = lawEra == "old_law", onClick = { lawEra = "old_law" }, label = { Text("Old Law") })
                    FilterChip(selected = lawEra == "new_law", onClick = { lawEra = "new_law" }, label = { Text("New Law") })
                }
                OutlinedTextField(value = caseName, onValueChange = { caseName = it }, label = { Text("Case Name") })
                OutlinedTextField(value = citation, onValueChange = { citation = it }, label = { Text("Citation") })
                OutlinedTextField(value = court, onValueChange = { court = it }, label = { Text("Court") })
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (dd/MM/yyyy)") })
                OutlinedTextField(value = sectionId, onValueChange = { sectionId = it }, label = { Text("Linked Section ID (e.g. bns_103)") })
                OutlinedTextField(value = decision, onValueChange = { decision = it }, label = { Text("Decision") }, minLines = 2)
                OutlinedTextField(value = ratio, onValueChange = { ratio = it }, label = { Text("Legal Ratio / Principle") }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (caseName.isBlank() || citation.isBlank()) return@Button
                    onSave(
                        LegalJudgmentRecord(
                            id = "j_${UUID.randomUUID().toString().take(8)}",
                            caseName = caseName.trim(),
                            citation = citation.trim(),
                            courtName = court.trim(),
                            judgmentDate = date.trim(),
                            lawEra = lawEra,
                            relatedActCodes = listOf(sectionId.substringBefore("_").uppercase()),
                            relatedSectionIds = listOf(sectionId.trim()),
                            facts = "Added via Admin panel — verify official PDF.",
                            decision = decision.trim().ifBlank { "Verified record pending summary." },
                            ratioPrinciple = ratio.trim().ifBlank { "Pending ratio summary." },
                            officialSourceUrl = "https://www.sci.gov.in/",
                            verificationStatus = "unverified",
                            status = "published",
                        )
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") } },
    )
}

@Composable
private fun AddMappingDialog(onDismiss: () -> Unit, onSave: (LegalMappingRecord) -> Unit) {
    var pairType by remember { mutableStateOf("IPC_BNS") }
    var oldSec by remember { mutableStateOf("") }
    var newSec by remember { mutableStateOf("") }
    var explanationEn by remember { mutableStateOf("") }
    var explanationBn by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Link Old ↔ New Provision", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("IPC_BNS" to "IPC↔BNS", "CrPC_BNSS" to "CrPC↔BNSS", "IEA_BSA" to "IEA↔BSA").forEach { (c, l) ->
                        FilterChip(selected = pairType == c, onClick = { pairType = c }, label = { Text(l) })
                    }
                }
                OutlinedTextField(value = oldSec, onValueChange = { oldSec = it }, label = { Text("Old Section No.") })
                OutlinedTextField(value = newSec, onValueChange = { newSec = it }, label = { Text("New Section No.") })
                OutlinedTextField(value = explanationEn, onValueChange = { explanationEn = it }, label = { Text("Change Explanation (EN)") }, minLines = 2)
                OutlinedTextField(value = explanationBn, onValueChange = { explanationBn = it }, label = { Text("পরিবর্তনের ব্যাখ্যা (BN)") }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val (oldAct, newAct) = when (pairType) {
                        "CrPC_BNSS" -> "crpc_1973" to "bnss_2023"
                        "IEA_BSA" -> "iea_1872" to "bsa_2023"
                        else -> "ipc_1860" to "bns_2023"
                    }
                    onSave(
                        LegalMappingRecord(
                            id = "map_${UUID.randomUUID().toString().take(8)}",
                            pairType = pairType,
                            oldActId = oldAct,
                            oldSectionNumber = oldSec.trim(),
                            newActId = newAct,
                            newSectionNumber = newSec.trim(),
                            changeType = "modified",
                            relationCardinality = "one_to_one",
                            changeExplanationEn = explanationEn.trim().ifBlank { "Cross-reference linked by Admin." },
                            changeExplanationBn = explanationBn.trim(),
                            verificationStatus = "unverified",
                            status = "published",
                        )
                    )
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text("Link") }
        },
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") } },
    )
}

@Composable
private fun AddSourceAmendmentDialog(
    onDismiss: () -> Unit,
    onSave: (LegalAmendmentRecord?, LegalOfficialSourceRecord?) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("https://www.indiacode.nic.in/") }
    var actId by remember { mutableStateOf("bns_2023") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Official Source / Amendment", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Source / Notification Title") })
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Official URL (https://...)") })
                OutlinedTextField(value = actId, onValueChange = { actId = it }, label = { Text("Act ID (e.g. bns_2023)") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank() || url.isBlank()) return@Button
                    val today = AppDate.today().toDisplayString()
                    val src = LegalOfficialSourceRecord(
                        id = "src_${UUID.randomUUID().toString().take(8)}",
                        actId = actId.trim(),
                        sourceName = title.trim(),
                        sourceType = if (url.contains("egazette")) "gazette" else if (url.contains("sci.gov")) "supreme_court" else "india_code",
                        url = url.trim(),
                        lastVerifiedDate = today,
                        status = "published",
                    )
                    onSave(null, src)
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") } },
    )
}

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
