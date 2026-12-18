package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AdvocateDeskApp
import com.example.core.i18n.AppLanguage
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.CasePartyEntity
import com.example.data.local.entity.CaseStatus
import com.example.data.local.entity.ChamberEntity
import com.example.data.local.entity.ChamberRole
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.CourtDataSource
import com.example.data.local.entity.DocumentEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.NotificationChannelType
import com.example.data.local.entity.OrderEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.ReminderOffsetType
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.UserEntity
import com.example.data.preferences.AppSettingsState
import com.example.documents.PdfScannerHelper
import com.example.domain.ClashDetector
import com.example.domain.CourtCasePayload
import com.example.domain.CourtFetchResult
import com.example.domain.EcourtsWebViewCourtProvider
import com.example.domain.HearingClash
import com.example.domain.ManualCourtDataProvider
import com.example.domain.ThirdPartyCourtApiProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.util.UUID

data class ChamberDashboardData(
    val settings: AppSettingsState = AppSettingsState(),
    val chamber: ChamberEntity? = null,
    val currentUser: UserEntity? = null,
    val cases: List<CaseEntity> = emptyList(),
    val clients: List<ClientEntity> = emptyList(),
    val hearings: List<HearingEntity> = emptyList(),
    val clashes: List<HearingClash> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val documents: List<DocumentEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class AdvocateViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AdvocateDeskApp
    private val prefs = app.preferences
    private val repo = app.repository

    val ecourtsProvider = EcourtsWebViewCourtProvider()
    val manualProvider = ManualCourtDataProvider()
    val thirdPartyProvider = ThirdPartyCourtApiProvider(
        isEnabled = { uiState.value.settings.thirdPartyApiEnabled },
        baseUrlProvider = { uiState.value.settings.thirdPartyApiBaseUrl },
        apiKeyProvider = { uiState.value.settings.thirdPartyApiKey },
    )

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val uiState: StateFlow<ChamberDashboardData> = prefs.settingsFlow
        .flatMapLatest { settings ->
            val cid = settings.activeChamberId
            val coreFlow = combine(
                repo.observeChamber(cid),
                repo.observePrimaryUser(cid),
                repo.observeCases(cid),
                repo.observeClients(cid),
                repo.observeHearings(cid),
            ) { chamber, user, cases, clients, hearings ->
                ChamberDashboardData(
                    settings = settings,
                    chamber = chamber,
                    currentUser = user,
                    cases = cases,
                    clients = clients,
                    hearings = hearings,
                    clashes = ClashDetector.detectClashes(hearings),
                )
            }
            val secondaryFlow = combine(
                repo.observeAllNotes(cid),
                repo.observeAllDocuments(cid),
                repo.observeTasks(cid),
                repo.observeReminders(cid),
                repo.observeAuditLogs(cid),
            ) { notes, docs, tasks, reminders, logs ->
                Tuple5(notes, docs, tasks, reminders, logs)
            }
            combine(coreFlow, secondaryFlow) { core, extra ->
                core.copy(
                    notes = extra.a,
                    documents = extra.b,
                    tasks = extra.c,
                    reminders = extra.d,
                    auditLogs = extra.e,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChamberDashboardData())

    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

    fun observeCase(caseId: String): Flow<CaseEntity?> =
        repo.observeCase(uiState.value.settings.activeChamberId, caseId)

    fun observeCaseParties(caseId: String): Flow<List<CasePartyEntity>> =
        repo.observeParties(uiState.value.settings.activeChamberId, caseId)

    fun observeCaseHearings(caseId: String): Flow<List<HearingEntity>> =
        repo.observeHearingsForCase(uiState.value.settings.activeChamberId, caseId)

    fun observeCaseOrders(caseId: String): Flow<List<OrderEntity>> =
        repo.observeOrders(uiState.value.settings.activeChamberId, caseId)

    fun observeCaseNotes(caseId: String): Flow<List<NoteEntity>> =
        repo.observeNotesForCase(uiState.value.settings.activeChamberId, caseId)

    fun observeCaseDocuments(caseId: String): Flow<List<DocumentEntity>> =
        repo.observeDocumentsForCase(uiState.value.settings.activeChamberId, caseId)

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun verifyPin(pin: String): Boolean {
        val ok = prefs.verifyPin(pin, uiState.value.settings.pinHash)
        if (ok) _isUnlocked.value = true
        return ok
    }

    fun markUnlocked() {
        _isUnlocked.value = true
    }

    fun resetAllData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                app.database.clearAllTables()
            }
            prefs.clearAllPreferences()
            _isUnlocked.value = false
        }
    }

    fun completeOnboarding(
        fullName: String,
        phoneOrEmail: String,
        barEnrollment: String,
        primaryCourt: String,
        practiceAreas: String,
        chamberName: String,
        signatureUri: Uri?,
        pin: String?,
        dpdpAccepted: Boolean,
    ) {
        viewModelScope.launch {
            val chamberId = "chamber_${UUID.randomUUID().toString().take(8)}"
            val userId = "user_${UUID.randomUUID().toString().take(8)}"
            val now = System.currentTimeMillis()
            val sigPath = signatureUri?.let {
                withContext(Dispatchers.IO) { PdfScannerHelper.copySignatureImage(app, chamberId, it) }
            }
            val chamber = ChamberEntity(
                id = chamberId,
                name = chamberName.ifBlank { "Chambers of $fullName" },
                primaryCourt = primaryCourt.ifBlank { "High Court / District Court" },
                registrationNo = barEnrollment,
                createdAt = now,
                updatedAt = now,
            )
            val isEmail = phoneOrEmail.contains("@")
            val user = UserEntity(
                id = userId,
                chamberId = chamberId,
                fullName = fullName,
                phone = if (isEmail) "" else phoneOrEmail,
                email = if (isEmail) phoneOrEmail else "",
                barEnrollmentNo = barEnrollment,
                primaryCourt = primaryCourt,
                practiceAreas = practiceAreas,
                signaturePath = sigPath,
                role = ChamberRole.SENIOR_ADVOCATE.name,
                createdAt = now,
                updatedAt = now,
            )
            repo.saveChamberAndUser(chamber, user)
            prefs.completeOnboarding(chamberId, userId, dpdpAccepted, pin)
            _isUnlocked.value = true
        }
    }

    fun updateProfile(
        fullName: String,
        barEnrollment: String,
        primaryCourt: String,
        practiceAreas: String,
        chamberName: String,
        signatureUri: Uri?,
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val now = System.currentTimeMillis()
            val cid = state.settings.activeChamberId
            val sigPath = if (signatureUri != null) {
                withContext(Dispatchers.IO) { PdfScannerHelper.copySignatureImage(app, cid, signatureUri) }
            } else {
                state.currentUser?.signaturePath
            }
            val chamber = (state.chamber ?: ChamberEntity(cid, chamberName, primaryCourt, barEnrollment, now, now)).copy(
                name = chamberName,
                primaryCourt = primaryCourt,
                registrationNo = barEnrollment,
                updatedAt = now,
            )
            val user = (state.currentUser ?: UserEntity(state.settings.activeUserId, cid, fullName, createdAt = now, updatedAt = now)).copy(
                fullName = fullName,
                barEnrollmentNo = barEnrollment,
                primaryCourt = primaryCourt,
                practiceAreas = practiceAreas,
                signaturePath = sigPath,
                updatedAt = now,
            )
            repo.saveChamberAndUser(chamber, user)
            showMessage("Profile saved")
        }
    }

    suspend fun fetchFromThirdPartyApi(cnr: String): CourtFetchResult = thirdPartyProvider.fetchByCnr(cnr)

    fun refreshCaseFromPayload(existing: CaseEntity, payload: CourtCasePayload) {
        viewModelScope.launch {
            val state = uiState.value
            val now = System.currentTimeMillis()
            val updated = existing.copy(
                caseNumber = payload.caseNumber.ifBlank { existing.caseNumber },
                caseTitle = payload.caseTitle.ifBlank { existing.caseTitle },
                caseType = payload.caseType.ifBlank { existing.caseType },
                courtName = payload.courtName.ifBlank { existing.courtName },
                courtNumber = payload.courtNumber.ifBlank { existing.courtNumber },
                judgeName = payload.judgeName.ifBlank { existing.judgeName },
                filingDate = payload.filingDate.ifBlank { existing.filingDate },
                firstHearingDate = payload.firstHearingDate.ifBlank { existing.firstHearingDate },
                nextHearingDate = payload.nextHearingDate.ifBlank { existing.nextHearingDate },
                status = payload.status.name,
                stage = payload.stage.ifBlank { existing.stage },
                acts = payload.acts.ifBlank { existing.acts },
                petitionerAdvocate = payload.petitionerAdvocate.ifBlank { existing.petitionerAdvocate },
                respondentAdvocate = payload.respondentAdvocate.ifBlank { existing.respondentAdvocate },
                dataSource = payload.source.name,
                lastSyncedAt = now,
                updatedAt = now,
            )
            repo.upsertCaseWithAutoHearing(
                updated,
                state.settings.activeUserId,
                state.currentUser?.fullName ?: "Advocate",
                payload,
            )
            showMessage("Case synced via ${payload.source.label}")
        }
    }

    fun saveCase(
        existingId: String? = null,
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
        payload: CourtCasePayload? = null,
        onSaved: (String) -> Unit = {},
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val now = System.currentTimeMillis()
            val id = existingId ?: "case_${UUID.randomUUID().toString().take(8)}"
            val entity = CaseEntity(
                id = id,
                chamberId = state.settings.activeChamberId,
                clientId = clientId,
                cnr = cnr,
                caseNumber = caseNumber,
                caseTitle = caseTitle.ifBlank { "Case $cnr" },
                caseType = caseType.ifBlank { "Civil / Criminal" },
                courtName = courtName.ifBlank { "District Court" },
                courtNumber = courtNumber,
                judgeName = judgeName,
                filingDate = payload?.filingDate.orEmpty(),
                firstHearingDate = payload?.firstHearingDate.orEmpty(),
                nextHearingDate = nextHearingDate,
                status = status.name,
                stage = stage,
                acts = acts,
                tags = tags,
                petitionerAdvocate = payload?.petitionerAdvocate.orEmpty(),
                respondentAdvocate = payload?.respondentAdvocate.orEmpty(),
                dataSource = source.name,
                lastSyncedAt = now,
                createdAt = now,
                updatedAt = now,
            )
            val savedId = repo.upsertCaseWithAutoHearing(
                entity,
                state.settings.activeUserId,
                state.currentUser?.fullName ?: "Advocate",
                payload,
            )
            onSaved(savedId)
        }
    }

    fun deleteCase(caseId: String) {
        viewModelScope.launch {
            val state = uiState.value
            repo.deleteCase(
                state.settings.activeChamberId,
                caseId,
                state.settings.activeUserId,
                state.currentUser?.fullName ?: "Advocate",
            )
            showMessage("Case moved to archive/deleted")
        }
    }

    fun saveClient(
        existingId: String? = null,
        fullName: String,
        phone: String,
        whatsapp: String,
        email: String,
        address: String,
        notes: String,
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val now = System.currentTimeMillis()
            val client = ClientEntity(
                id = existingId ?: "cli_${UUID.randomUUID().toString().take(8)}",
                chamberId = state.settings.activeChamberId,
                fullName = fullName,
                phone = phone,
                whatsappNumber = whatsapp.ifBlank { phone },
                email = email,
                address = address,
                notes = notes,
                createdAt = now,
                updatedAt = now,
            )
            repo.upsertClient(client, state.settings.activeUserId, state.currentUser?.fullName ?: "Advocate")
            showMessage("Client saved")
        }
    }

    fun deleteClient(clientId: String) {
        viewModelScope.launch {
            val state = uiState.value
            repo.deleteClient(
                state.settings.activeChamberId,
                clientId,
                state.settings.activeUserId,
                state.currentUser?.fullName ?: "Advocate",
            )
        }
    }

    fun addHearingOrAppointment(
        caseId: String?,
        date: String,
        startTimeMinutes: Int,
        courtName: String,
        purpose: String,
        isPersonalAppointment: Boolean,
        appointmentTitle: String,
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val now = System.currentTimeMillis()
            val hearing = HearingEntity(
                id = "hr_${UUID.randomUUID().toString().take(8)}",
                chamberId = state.settings.activeChamberId,
                caseId = caseId,
                hearingDate = date,
                startTimeMinutes = startTimeMinutes,
                durationMinutes = 45,
                courtName = courtName.ifBlank { if (isPersonalAppointment) "Chamber" else "Court" },
                purpose = purpose,
                isPersonalAppointment = isPersonalAppointment,
                appointmentTitle = appointmentTitle,
                createdAt = now,
                updatedAt = now,
            )
            repo.addHearingOrAppointment(
                hearing,
                state.settings.activeUserId,
                state.currentUser?.fullName ?: "Advocate",
            )
            showMessage("Added to Court Diary")
        }
    }

    fun scheduleRemindersForHearing(
        hearing: HearingEntity,
        offsets: List<ReminderOffsetType>,
        channel: NotificationChannelType,
    ) {
        viewModelScope.launch {
            val state = uiState.value
            repo.scheduleHearingReminders(
                chamberId = state.settings.activeChamberId,
                caseId = hearing.caseId,
                hearing = hearing,
                offsets = offsets,
                channel = channel,
                actorId = state.settings.activeUserId,
                actorName = state.currentUser?.fullName ?: "Advocate",
            )
            showMessage("Scheduled ${offsets.size} reminders (${channel.label})")
        }
    }

    fun addNote(caseId: String, hearingId: String? = null, title: String, content: String, isPinned: Boolean = false) {
        viewModelScope.launch {
            val state = uiState.value
            val now = System.currentTimeMillis()
            repo.addNote(
                NoteEntity(
                    id = "note_${UUID.randomUUID().toString().take(8)}",
                    chamberId = state.settings.activeChamberId,
                    caseId = caseId,
                    hearingId = hearingId,
                    title = title.ifBlank { "Case Note" },
                    content = content,
                    isPinned = isPinned,
                    createdAt = now,
                    updatedAt = now,
                ),
                state.settings.activeUserId,
                state.currentUser?.fullName ?: "Advocate",
            )
            showMessage("Note saved")
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            val state = uiState.value
            repo.deleteNote(
                state.settings.activeChamberId,
                noteId,
                state.settings.activeUserId,
                state.currentUser?.fullName ?: "Advocate",
            )
        }
    }

    fun scanImagesToPdf(caseId: String, title: String, folderName: String, tags: String, uris: List<Uri>) {
        viewModelScope.launch {
            val state = uiState.value
            val cid = state.settings.activeChamberId
            val file = withContext(Dispatchers.IO) {
                PdfScannerHelper.createPdfFromImageUris(
                    context = app,
                    chamberId = cid,
                    caseId = caseId,
                    imageUris = uris,
                    outputFileName = "${title.ifBlank { "scan" }}_${System.currentTimeMillis()}.pdf",
                )
            }
            if (file != null) {
                val now = System.currentTimeMillis()
                repo.addDocument(
                    DocumentEntity(
                        id = "doc_${UUID.randomUUID().toString().take(8)}",
                        chamberId = cid,
                        caseId = caseId,
                        title = title.ifBlank { file.name },
                        fileName = file.name,
                        mimeType = "application/pdf",
                        filePath = file.absolutePath,
                        fileSizeBytes = file.length(),
                        tags = tags,
                        folderName = folderName.ifBlank { "Scanned PDFs" },
                        createdAt = now,
                        updatedAt = now,
                    ),
                    state.settings.activeUserId,
                    state.currentUser?.fullName ?: "Advocate",
                )
                showMessage("PDF created: ${file.name}")
            } else {
                showMessage("Could not generate PDF from image")
            }
        }
    }

    fun uploadDocumentUri(caseId: String, folderName: String, tags: String, uri: Uri) {
        viewModelScope.launch {
            val state = uiState.value
            val cid = state.settings.activeChamberId
            val imported = withContext(Dispatchers.IO) {
                PdfScannerHelper.importDocumentUri(app, cid, caseId, uri)
            }
            if (imported != null) {
                val (file, origName, mime) = imported
                val now = System.currentTimeMillis()
                repo.addDocument(
                    DocumentEntity(
                        id = "doc_${UUID.randomUUID().toString().take(8)}",
                        chamberId = cid,
                        caseId = caseId,
                        title = origName,
                        fileName = origName,
                        mimeType = mime,
                        filePath = file.absolutePath,
                        fileSizeBytes = file.length(),
                        tags = tags,
                        folderName = folderName.ifBlank { "General" },
                        createdAt = now,
                        updatedAt = now,
                    ),
                    state.settings.activeUserId,
                    state.currentUser?.fullName ?: "Advocate",
                )
                showMessage("Uploaded $origName")
            }
        }
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch {
            val state = uiState.value
            repo.deleteDocument(
                state.settings.activeChamberId,
                docId,
                state.settings.activeUserId,
                state.currentUser?.fullName ?: "Advocate",
            )
        }
    }

    fun openDocumentIntent(context: Context, doc: DocumentEntity) {
        val file = File(doc.filePath)
        if (!file.exists()) {
            showMessage("Document file not found locally.")
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, doc.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, doc.title)) }
            .onFailure { showMessage("No viewer installed for ${doc.mimeType}") }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch { repo.toggleTask(task) }
    }

    fun addQuickTask(caseId: String?, title: String) {
        viewModelScope.launch {
            val state = uiState.value
            val now = System.currentTimeMillis()
            repo.addTask(
                TaskEntity(
                    id = "tsk_${UUID.randomUUID().toString().take(8)}",
                    chamberId = state.settings.activeChamberId,
                    caseId = caseId,
                    title = title,
                    dueDate = LocalDate.now().toString(),
                    assignedToUserId = state.settings.activeUserId,
                    createdAt = now,
                    updatedAt = now,
                )
            )
        }
    }

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefs.setLanguage(lang) }
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { prefs.setDarkMode(enabled) }
    fun setAppLockPin(pin: String?) = viewModelScope.launch {
        prefs.setAppLockPin(pin)
        showMessage(if (pin.isNullOrBlank()) "App Lock disabled" else "4-digit PIN lock saved")
    }
    fun setBiometricEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setBiometricEnabled(enabled) }
    fun setEscalationChannel(channel: NotificationChannelType) = viewModelScope.launch { prefs.setEscalationChannel(channel) }
    fun setThirdPartyApiConfig(enabled: Boolean, baseUrl: String, apiKey: String) = viewModelScope.launch {
        prefs.setThirdPartyApiConfig(enabled, baseUrl, apiKey)
        showMessage("API Adapter settings updated")
    }

    fun exportBackupAndShare(context: Context) {
        viewModelScope.launch {
            val state = uiState.value
            val json = withContext(Dispatchers.IO) {
                repo.exportChamberBackupJson(
                    state.settings.activeChamberId,
                    state.settings.activeUserId,
                    state.currentUser?.fullName ?: "Advocate",
                )
            }
            val dir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "advocatedesk_backup_${LocalDate.now()}.json")
            withContext(Dispatchers.IO) { outFile.writeText(json) }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Export AdvocateDesk Backup"))
        }
    }

    fun restoreBackupFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val state = uiState.value
            val json = withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
            }
            if (json.isNullOrBlank()) {
                showMessage("Backup file is empty.")
                return@launch
            }
            runCatching {
                repo.restoreChamberBackupJson(
                    state.settings.activeChamberId,
                    json,
                    state.settings.activeUserId,
                    state.currentUser?.fullName ?: "Advocate",
                )
            }.onSuccess { count ->
                showMessage("Restored $count records from backup")
            }.onFailure {
                showMessage("Invalid backup JSON: ${it.message}")
            }
        }
    }
}
