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
import com.example.cloud.DriveUnauthorizedException
import com.example.cloud.GoogleDriveSyncClient
import com.example.core.util.AppDate
import com.example.core.util.AppUpdateInfo
import com.example.documents.CasePdfExporter
import com.example.documents.DraftPdfExporter
import com.example.documents.PdfScannerHelper
import com.example.documents.PendingPdfAttachment
import com.example.domain.ClashDetector
import com.example.domain.HearingClash
import com.example.domain.IndiaCourtDirectory
import com.example.notifications.WhatsAppAppPreference
import com.example.notifications.WhatsAppHearingReminderHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

enum class OtpStep {
    ENTER_CONTACT,
    ENTER_OTP,
}

data class OtpChallengeState(
    val step: OtpStep = OtpStep.ENTER_CONTACT,
    val identifier: String = "",
    val displayName: String = "",
    val issuedOtpHint: String = "",
    val isVerifying: Boolean = false,
    val errorMessage: String? = null,
)

data class DriveSyncUiState(
    val isSyncing: Boolean = false,
    val statusMessage: String = "",
    val lastError: String? = null,
    val needsReauth: Boolean = false,
)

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
    val todayIso: String = AppDate.today().toIsoString(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class AdvocateViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AdvocateDeskApp
    private val prefs = app.preferences
    private val repo = app.repository

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _driveSyncState = MutableStateFlow(DriveSyncUiState())
    val driveSyncState: StateFlow<DriveSyncUiState> = _driveSyncState.asStateFlow()

    private val _otpState = MutableStateFlow(OtpChallengeState())
    val otpState: StateFlow<OtpChallengeState> = _otpState.asStateFlow()

    private val _todayIso = MutableStateFlow(AppDate.today().toIsoString())

    // Kept strictly in memory — never logged or written to disk.
    @Volatile
    private var currentAccessToken: String? = null
    private var autoSyncJob: Job? = null
    private var pendingOtpHash: String? = null
    private var pendingOtpExpiresAtMillis: Long = 0L
    private var pendingOtpAttemptsRemaining: Int = 5
    private val secureRandom = SecureRandom()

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
            combine(coreFlow, secondaryFlow, _todayIso) { core, extra, todayIso ->
                val activeTasks = extra.c.filter { it.dueDate.isBlank() || it.dueDate >= todayIso }
                core.copy(
                    notes = extra.a,
                    documents = extra.b,
                    tasks = activeTasks,
                    reminders = extra.d,
                    auditLogs = extra.e,
                    todayIso = todayIso,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ChamberDashboardData())

    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

    private val activeChamberIdFlow: Flow<String> = prefs.settingsFlow
        .map { it.activeChamberId }
        .distinctUntilChanged()

    init {
        viewModelScope.launch {
            activeChamberIdFlow
                .filter { it.isNotBlank() }
                .collectLatest { cid ->
                    withContext(Dispatchers.IO) {
                        repo.purgeExpiredTasks(cid)
                    }
                }
        }
    }

    fun purgeExpiredTasks() {
        val currentToday = AppDate.today().toIsoString()
        _todayIso.value = currentToday
        val cid = uiState.value.settings.activeChamberId
        if (cid.isBlank()) return
        viewModelScope.launch {
            val removed = withContext(Dispatchers.IO) {
                repo.purgeExpiredTasks(cid, currentToday)
            }
            if (removed > 0) {
                scheduleAutoDriveSync()
            }
        }
    }

    fun observeCase(caseId: String): Flow<CaseEntity?> =
        activeChamberIdFlow.flatMapLatest { cid -> repo.observeCase(cid, caseId) }

    fun observeCaseParties(caseId: String): Flow<List<CasePartyEntity>> =
        activeChamberIdFlow.flatMapLatest { cid -> repo.observeParties(cid, caseId) }

    fun observeCaseHearings(caseId: String): Flow<List<HearingEntity>> =
        activeChamberIdFlow.flatMapLatest { cid -> repo.observeHearingsForCase(cid, caseId) }

    fun observeCaseOrders(caseId: String): Flow<List<OrderEntity>> =
        activeChamberIdFlow.flatMapLatest { cid -> repo.observeOrders(cid, caseId) }

    fun observeCaseNotes(caseId: String): Flow<List<NoteEntity>> =
        activeChamberIdFlow.flatMapLatest { cid -> repo.observeNotesForCase(cid, caseId) }

    fun observeCaseDocuments(caseId: String): Flow<List<DocumentEntity>> =
        activeChamberIdFlow.flatMapLatest { cid -> repo.observeDocumentsForCase(cid, caseId) }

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

    fun clearDriveReauthFlag() {
        _driveSyncState.value = _driveSyncState.value.copy(needsReauth = false)
    }

    fun clearDriveStatus() {
        _driveSyncState.value = _driveSyncState.value.copy(statusMessage = "", lastError = null)
    }

    fun setDriveStatusMessage(message: String) {
        _driveSyncState.value = DriveSyncUiState(
            isSyncing = true,
            statusMessage = message,
        )
    }

    fun setDriveError(message: String) {
        _driveSyncState.value = DriveSyncUiState(
            isSyncing = false,
            lastError = message,
        )
        showMessage(message)
    }

    fun setAccessTokenSilently(token: String) {
        currentAccessToken = token
        _driveSyncState.value = _driveSyncState.value.copy(needsReauth = false, lastError = null)
    }

    fun dismissWhatsNew() {
        viewModelScope.launch {
            prefs.dismissWhatsNew()
        }
    }

    fun logoutAccount() {
        currentAccessToken = null
        autoSyncJob?.cancel()
        pendingOtpHash = null
        pendingOtpExpiresAtMillis = 0L
        _otpState.value = OtpChallengeState()
        viewModelScope.launch {
            prefs.logoutKeepingData()
            _driveSyncState.value = DriveSyncUiState()
            showMessage("Logged out. Your cases and notes stay safely stored.")
        }
    }

    private fun normalizeOtpIdentifier(raw: String): Pair<String, Boolean>? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        if (trimmed.contains("@")) {
            val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")
            return if (emailRegex.matches(trimmed)) trimmed.lowercase() to true else null
        }
        val digitsOnly = trimmed.replace(Regex("[^0-9]"), "")
        return if (digitsOnly.length in 10..15) digitsOnly to false else null
    }

    private fun hashOtpCode(identifier: String, code: String): String {
        val salted = "AdvocateDeskOTP::$identifier::$code"
        val digest = MessageDigest.getInstance("SHA-256").digest(salted.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun sendOtp(displayName: String, rawContact: String) {
        val normalized = normalizeOtpIdentifier(rawContact)
        if (normalized == null) {
            _otpState.value = _otpState.value.copy(
                errorMessage = "Please enter a valid 10-digit mobile number or email address."
            )
            return
        }
        val (identifier, _) = normalized
        val otpCode = (secureRandom.nextInt(900000) + 100000).toString()
        pendingOtpHash = hashOtpCode(identifier, otpCode)
        pendingOtpExpiresAtMillis = System.currentTimeMillis() + 5 * 60 * 1000L
        pendingOtpAttemptsRemaining = 5
        _otpState.value = OtpChallengeState(
            step = OtpStep.ENTER_OTP,
            identifier = identifier,
            displayName = displayName.trim(),
            issuedOtpHint = otpCode,
            isVerifying = false,
            errorMessage = null,
        )
    }

    fun resendOtp() {
        val current = _otpState.value
        if (current.identifier.isBlank()) {
            resetOtpToContactStep()
            return
        }
        sendOtp(current.displayName, current.identifier)
    }

    fun resetOtpToContactStep() {
        pendingOtpHash = null
        pendingOtpExpiresAtMillis = 0L
        pendingOtpAttemptsRemaining = 5
        _otpState.value = OtpChallengeState(
            step = OtpStep.ENTER_CONTACT,
            identifier = _otpState.value.identifier,
            displayName = _otpState.value.displayName,
        )
    }

    fun verifyOtpAndLogin(enteredOtp: String) {
        val current = _otpState.value
        val expectedHash = pendingOtpHash
        if (current.step != OtpStep.ENTER_OTP || expectedHash == null) {
            _otpState.value = current.copy(errorMessage = "Please request an OTP first.")
            return
        }
        if (System.currentTimeMillis() > pendingOtpExpiresAtMillis) {
            pendingOtpHash = null
            _otpState.value = current.copy(
                issuedOtpHint = "",
                errorMessage = "OTP expired. Tap Resend OTP to generate a new code."
            )
            return
        }
        val cleanOtp = enteredOtp.trim()
        if (cleanOtp.length != 6 || !cleanOtp.all(Char::isDigit)) {
            _otpState.value = current.copy(errorMessage = "Please enter the 6-digit OTP code.")
            return
        }
        if (hashOtpCode(current.identifier, cleanOtp) != expectedHash) {
            pendingOtpAttemptsRemaining--
            if (pendingOtpAttemptsRemaining <= 0) {
                pendingOtpHash = null
                _otpState.value = current.copy(
                    issuedOtpHint = "",
                    errorMessage = "Too many incorrect attempts. Tap Resend OTP to get a new code."
                )
            } else {
                _otpState.value = current.copy(
                    errorMessage = "Incorrect OTP ($pendingOtpAttemptsRemaining attempts left)."
                )
            }
            return
        }

        _otpState.value = current.copy(isVerifying = true, errorMessage = null)
        viewModelScope.launch {
            runCatching {
                val prevSettings = uiState.value.settings
                val currentVer = AppUpdateInfo.currentVersionCode
                val isEmail = current.identifier.contains("@")
                val existingUserByContact = withContext(Dispatchers.IO) {
                    app.database.chamberDao().findUserByContact(current.identifier)
                }
                val isReturningSameChamber = existingUserByContact != null ||
                    (prevSettings.activeChamberId.isNotBlank() &&
                        (prevSettings.isUpdateReLogin(currentVer) ||
                            prevSettings.displayLoginContact.equals(current.identifier, ignoreCase = true) ||
                            prevSettings.displayLoginContact.isBlank()))
                val isUpdateLogin = isReturningSameChamber && prevSettings.isUpdateReLogin(currentVer)

                val chamberId = existingUserByContact?.chamberId
                    ?: if (isReturningSameChamber && prevSettings.activeChamberId.isNotBlank()) {
                        prevSettings.activeChamberId
                    } else {
                        "chamber_${UUID.randomUUID().toString().take(8)}"
                    }
                val userId = existingUserByContact?.id
                    ?: if (isReturningSameChamber && prevSettings.activeUserId.isNotBlank()) {
                        prevSettings.activeUserId
                    } else {
                        "user_${UUID.randomUUID().toString().take(8)}"
                    }
                val resolvedName = current.displayName
                    .ifBlank { existingUserByContact?.fullName.orEmpty() }
                    .ifBlank { prevSettings.loginDisplayName }
                    .ifBlank {
                        if (isEmail) current.identifier.substringBefore("@") else "Advocate"
                    }

                val now = System.currentTimeMillis()
                val existingChamber = withContext(Dispatchers.IO) {
                    app.database.chamberDao().getChamber(chamberId)
                }
                val existingUsers = withContext(Dispatchers.IO) {
                    app.database.chamberDao().getUsersByChamber(chamberId)
                }
                val chamber = existingChamber ?: ChamberEntity(
                    id = chamberId,
                    name = "Chambers of $resolvedName",
                    primaryCourt = "District Court",
                    registrationNo = "",
                    createdAt = now,
                    updatedAt = now,
                )
                val baseUser = existingUsers.firstOrNull { it.id == userId } ?: existingUsers.firstOrNull()
                val user = if (baseUser != null) {
                    baseUser.copy(
                        fullName = baseUser.fullName.ifBlank { resolvedName },
                        email = if (isEmail) current.identifier else baseUser.email,
                        phone = if (!isEmail) current.identifier else baseUser.phone,
                        updatedAt = now,
                    )
                } else {
                    UserEntity(
                        id = userId,
                        chamberId = chamberId,
                        fullName = resolvedName,
                        email = if (isEmail) current.identifier else "",
                        phone = if (!isEmail) current.identifier else "",
                        primaryCourt = chamber.primaryCourt,
                        practiceAreas = "Civil, Criminal, NI Act 138",
                        role = ChamberRole.SENIOR_ADVOCATE.name,
                        createdAt = now,
                        updatedAt = now,
                    )
                }
                repo.saveChamberAndUser(chamber, user)
                prefs.completeOtpSession(
                    chamberId = chamberId,
                    userId = user.id,
                    identifier = current.identifier,
                    displayName = user.fullName,
                    currentVersionCode = currentVer,
                    showWhatsNew = isUpdateLogin,
                )
                pendingOtpHash = null
                pendingOtpExpiresAtMillis = 0L
                _otpState.value = OtpChallengeState()
                _isUnlocked.value = true
                showMessage(
                    if (isUpdateLogin) {
                        "Welcome back! App updated — all your cases and notes are preserved."
                    } else {
                        "Logged in as ${user.fullName}"
                    }
                )
            }.onFailure { err ->
                _otpState.value = current.copy(
                    isVerifying = false,
                    errorMessage = "Login failed: ${err.message ?: "Unknown error"}"
                )
            }
        }
    }

    /**
     * Unified Advocate Login backed by Google Drive as the app's cloud server.
     * - Automatically loads/merges existing cloud cases, notes, hearings, tasks, and PDFs.
     * - Preserves all local chamber data when updating the app.
     * - Creates a fresh workspace if the Google account has no data yet.
     * - Triggers the "What's New" dialog when logging in after an app update.
     */
    fun onGoogleDriveLogin(
        accessToken: String,
        fallbackEmail: String = "",
        fallbackName: String = "",
    ) {
        currentAccessToken = accessToken
        viewModelScope.launch {
            val prevSettings = uiState.value.settings
            val currentVer = AppUpdateInfo.currentVersionCode
            val isDifferentAccount = fallbackEmail.isNotBlank() &&
                prevSettings.googleAccountEmail.isNotBlank() &&
                !prevSettings.googleAccountEmail.equals(fallbackEmail, ignoreCase = true)
            val isUpdateLogin = !isDifferentAccount && prevSettings.isUpdateReLogin(currentVer)
            _driveSyncState.value = DriveSyncUiState(
                isSyncing = true,
                statusMessage = if (isUpdateLogin) "Updating & syncing your cases..." else "Signing in & loading your chamber...",
            )
            runCatching {
                val userInfo = withContext(Dispatchers.IO) {
                    runCatching { GoogleDriveSyncClient.fetchUserInfo(accessToken) }.getOrNull()
                }
                val email = fallbackEmail.ifBlank { userInfo?.email.orEmpty() }
                    .ifBlank { if (!isDifferentAccount) prevSettings.googleAccountEmail else "" }
                val name = fallbackName.ifBlank { userInfo?.name.orEmpty() }
                    .ifBlank { if (!isDifferentAccount) prevSettings.googleAccountName else "" }

                val remoteMeta = withContext(Dispatchers.IO) {
                    GoogleDriveSyncClient.findAppDataFile(accessToken, GoogleDriveSyncClient.SYNC_FILE_NAME)
                }

                // Isolate local chamber if a different Google email signs in
                var chamberId = if (isDifferentAccount) "" else prevSettings.activeChamberId
                var userId = if (isDifferentAccount) "" else prevSettings.activeUserId
                var userName = if (isDifferentAccount) name else uiState.value.currentUser?.fullName?.ifBlank { name }.orEmpty()
                var mergedRemoteCount = 0

                if (remoteMeta != null) {
                    val mergeResult = performMergeFromDrive(
                        accessToken = accessToken,
                        remoteFileId = remoteMeta.id,
                        fallbackChamberId = chamberId,
                        fallbackUserId = userId,
                        fallbackName = name,
                    )
                    chamberId = mergeResult.chamberId
                    userId = mergeResult.userId
                    userName = mergeResult.userName
                    mergedRemoteCount = mergeResult.restoredCount
                }

                // If neither local nor cloud had a chamber yet, create one from Google profile
                val now = System.currentTimeMillis()
                if (chamberId.isBlank()) {
                    chamberId = "chamber_${UUID.randomUUID().toString().take(8)}"
                }
                if (userId.isBlank()) {
                    userId = "user_${UUID.randomUUID().toString().take(8)}"
                }
                if (userName.isBlank()) {
                    userName = name.ifBlank { email.substringBefore("@").ifBlank { "Advocate" } }
                }

                val existingChamber = withContext(Dispatchers.IO) {
                    app.database.chamberDao().getChamber(chamberId)
                }
                val existingUsers = withContext(Dispatchers.IO) {
                    app.database.chamberDao().getUsersByChamber(chamberId)
                }
                if (existingChamber == null || existingUsers.isEmpty()) {
                    val chamber = existingChamber ?: ChamberEntity(
                        id = chamberId,
                        name = "Chambers of $userName",
                        primaryCourt = "District Court",
                        registrationNo = "",
                        createdAt = now,
                        updatedAt = now,
                    )
                    val user = existingUsers.firstOrNull() ?: UserEntity(
                        id = userId,
                        chamberId = chamberId,
                        fullName = userName,
                        email = email,
                        primaryCourt = chamber.primaryCourt,
                        practiceAreas = "Civil, Criminal, NI Act 138",
                        role = ChamberRole.SENIOR_ADVOCATE.name,
                        createdAt = now,
                        updatedAt = now,
                    )
                    repo.saveChamberAndUser(chamber, user)
                }

                // Push merged state (+ missing PDFs) back to Drive so server is always up to date
                val savedFileId = performUploadToDriveForChamber(
                    accessToken = accessToken,
                    chamberId = chamberId,
                    actorId = userId,
                    actorName = userName,
                    existingFileId = remoteMeta?.id ?: prevSettings.driveSyncFileId.ifBlank { null },
                )

                prefs.restoreCloudSession(
                    chamberId = chamberId,
                    userId = userId,
                    accountEmail = email,
                    accountName = userName,
                    driveFileId = savedFileId,
                    syncedAtMillis = System.currentTimeMillis(),
                    currentVersionCode = currentVer,
                    showWhatsNew = isUpdateLogin,
                )
                _isUnlocked.value = true
                _driveSyncState.value = DriveSyncUiState(
                    isSyncing = false,
                    statusMessage = "Synced with Google Drive",
                )
                when {
                    isUpdateLogin -> showMessage("Welcome back! App updated — all your cases and notes are preserved.")
                    mergedRemoteCount > 0 -> showMessage("Logged in! Your cases and notes are synced.")
                    else -> showMessage("Logged in to AdvocateDesk")
                }
            }.onFailure { err ->
                handleDriveError(err)
            }
        }
    }

    fun syncNowToGoogleDrive(tokenOverride: String? = null, silent: Boolean = false) {
        val state = uiState.value
        if (!state.settings.isGoogleDriveConnected && tokenOverride == null) {
            if (!silent) showMessage("Please log in with Google to sync.")
            return
        }
        val cid = state.settings.activeChamberId
        if (cid.isBlank()) return
        val token = tokenOverride ?: currentAccessToken
        if (token.isNullOrBlank()) {
            _driveSyncState.value = _driveSyncState.value.copy(needsReauth = true)
            return
        }
        currentAccessToken = token
        viewModelScope.launch {
            if (!silent) {
                _driveSyncState.value = DriveSyncUiState(isSyncing = true, statusMessage = "Syncing to Google Drive...")
            } else {
                _driveSyncState.value = _driveSyncState.value.copy(isSyncing = true, lastError = null)
            }
            runCatching {
                val fileId = performUploadToDriveForChamber(
                    accessToken = token,
                    chamberId = cid,
                    actorId = state.settings.activeUserId,
                    actorName = state.currentUser?.fullName ?: "Advocate",
                    existingFileId = state.settings.driveSyncFileId.ifBlank { null },
                )
                val now = System.currentTimeMillis()
                prefs.updateDriveSyncStatus(fileId, now)
                _driveSyncState.value = DriveSyncUiState(
                    isSyncing = false,
                    statusMessage = "Synced to Google Drive",
                )
                if (!silent) showMessage("All cases & PDFs synced to Google Drive")
            }.onFailure { err ->
                handleDriveError(err, silent = silent)
            }
        }
    }

    private fun scheduleAutoDriveSync() {
        if (!uiState.value.settings.isGoogleDriveConnected) return
        autoSyncJob?.cancel()
        autoSyncJob = viewModelScope.launch {
            delay(2000L)
            syncNowToGoogleDrive(silent = true)
        }
    }

    private data class DriveMergeResult(
        val chamberId: String,
        val userId: String,
        val userName: String,
        val restoredCount: Int,
    )

    private suspend fun performUploadToDriveForChamber(
        accessToken: String,
        chamberId: String,
        actorId: String,
        actorName: String,
        existingFileId: String?,
    ): String {
        return withContext(Dispatchers.IO) {
            repo.purgeExpiredTasks(chamberId)
            val json = repo.exportChamberBackupJson(chamberId, actorId, actorName)
            val resolvedFileId = existingFileId ?: GoogleDriveSyncClient.findAppDataFile(
                accessToken,
                GoogleDriveSyncClient.SYNC_FILE_NAME,
            )?.id
            val savedId = GoogleDriveSyncClient.uploadJson(
                accessToken = accessToken,
                existingFileId = resolvedFileId,
                fileName = GoogleDriveSyncClient.SYNC_FILE_NAME,
                jsonBody = json,
            )
            // Upload missing PDF files to Drive appDataFolder
            val docs = repo.getDocumentsSnapshot(chamberId)
            if (docs.isNotEmpty()) {
                val remoteDocs = GoogleDriveSyncClient.listDocumentFiles(accessToken)
                docs.forEach { doc ->
                    val localFile = File(doc.filePath)
                    if (localFile.exists() && localFile.length() > 0L) {
                        val driveName = GoogleDriveSyncClient.driveDocFileName(doc.id)
                        if (!remoteDocs.containsKey(driveName)) {
                            GoogleDriveSyncClient.uploadDocumentFile(
                                accessToken = accessToken,
                                docId = doc.id,
                                file = localFile,
                                mimeType = doc.mimeType,
                            )
                        }
                    }
                }
            }
            savedId
        }
    }

    private suspend fun performMergeFromDrive(
        accessToken: String,
        remoteFileId: String,
        fallbackChamberId: String,
        fallbackUserId: String,
        fallbackName: String,
    ): DriveMergeResult {
        return withContext(Dispatchers.IO) {
            val json = GoogleDriveSyncClient.downloadJson(accessToken, remoteFileId)
                ?: throw IllegalStateException("Could not load data from Google Drive")
            val root = JSONObject(json)
            val resolvedChamberId = fallbackChamberId
                .ifBlank { root.optString("chamberId") }
                .ifBlank { "chamber_${UUID.randomUUID().toString().take(8)}" }
            val usersArr = root.optJSONArray("users")
            val resolvedUserId = fallbackUserId
                .ifBlank { usersArr?.optJSONObject(0)?.optString("id").orEmpty() }
                .ifBlank { "user_${UUID.randomUUID().toString().take(8)}" }
            val resolvedUserName = usersArr?.optJSONObject(0)?.optString("fullName")?.takeIf { it.isNotBlank() }
                ?: fallbackName.ifBlank { "Advocate" }

            val count = repo.restoreChamberBackupJson(
                chamberId = resolvedChamberId,
                jsonText = json,
                actorId = resolvedUserId,
                actorName = resolvedUserName,
            )
            // Download any PDF files missing locally into the confined chamber docs directory
            val docs = repo.getDocumentsSnapshot(resolvedChamberId)
            if (docs.isNotEmpty()) {
                val remoteDocs = GoogleDriveSyncClient.listDocumentFiles(accessToken)
                val baseDir = File(app.filesDir, "chambers/$resolvedChamberId/docs")
                docs.forEach { doc ->
                    val localFile = File(doc.filePath)
                    if (!localFile.exists() || localFile.length() == 0L) {
                        val driveFileId = remoteDocs[GoogleDriveSyncClient.driveDocFileName(doc.id)]
                        if (driveFileId != null) {
                            GoogleDriveSyncClient.downloadDocumentFile(
                                accessToken = accessToken,
                                driveFileId = driveFileId,
                                allowedBaseDir = baseDir,
                                targetFile = localFile,
                            )
                        }
                    }
                }
            }
            DriveMergeResult(
                chamberId = resolvedChamberId,
                userId = resolvedUserId,
                userName = resolvedUserName,
                restoredCount = count,
            )
        }
    }

    private fun handleDriveError(err: Throwable, silent: Boolean = false) {
        if (err is DriveUnauthorizedException) {
            currentAccessToken = null
            _driveSyncState.value = DriveSyncUiState(
                isSyncing = false,
                needsReauth = true,
                lastError = "Google sign-in needed to continue syncing.",
            )
            if (!silent) showMessage("Please sign in to Google Drive again.")
        } else {
            val msg = err.message ?: "Google Drive sync error"
            _driveSyncState.value = DriveSyncUiState(
                isSyncing = false,
                lastError = msg,
            )
            if (!silent) showMessage(msg)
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
            prefs.completeOnboarding(
                chamberId = chamberId,
                userId = userId,
                dpdpAccepted = dpdpAccepted,
                pin = pin,
                currentVersionCode = AppUpdateInfo.currentVersionCode,
            )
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
            scheduleAutoDriveSync()
        }
    }

    fun saveCase(
        existingId: String? = null,
        petitioners: List<String>,
        respondents: List<String>,
        stateName: String,
        districtName: String,
        courtName: String,
        policeCaseNumber: String,
        caseType: String,
        caseNumber: String,
        caseYear: String,
        primaryMobile: String,
        secondaryMobile: String,
        courtNumber: String = "",
        judgeName: String = "",
        nextHearingDate: String = "",
        stage: String = "",
        acts: String = "",
        tags: String = "",
        status: CaseStatus = CaseStatus.PENDING,
        clientId: String? = null,
        pendingPdfs: List<PendingPdfAttachment> = emptyList(),
        isStateMode: Boolean = false,
        onSaved: (String) -> Unit = {},
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val now = System.currentTimeMillis()
            val cid = state.settings.activeChamberId
            val actorId = state.settings.activeUserId
            val actorName = state.currentUser?.fullName ?: "Advocate"
            val id = existingId ?: "case_${UUID.randomUUID().toString().take(8)}"
            val existingCase = if (existingId != null) {
                uiState.value.cases.firstOrNull { it.id == existingId }
            } else {
                null
            }
            val cleanPetitioners = petitioners.map { it.trim() }.filter { it.isNotBlank() }
            val cleanRespondents = respondents.map { it.trim() }.filter { it.isNotBlank() }
            val composedTitle = IndiaCourtDirectory.composeCaseTitle(
                petitioners = cleanPetitioners,
                respondents = cleanRespondents,
                fallback = IndiaCourtDirectory.formatCaseReference(caseType, caseNumber, caseYear)
                    .ifBlank { "New Case" },
            )
            // Automatically create/sync client entry from the case mobile number so it shows in Clients tab
            val suggestedClientName = if (isStateMode) {
                cleanRespondents.firstOrNull() ?: composedTitle
            } else {
                cleanPetitioners.firstOrNull() ?: composedTitle
            }
            val resolvedClientId = repo.resolveOrSyncClientForCase(
                chamberId = cid,
                requestedClientId = clientId ?: existingCase?.clientId,
                suggestedName = suggestedClientName,
                primaryMobile = primaryMobile,
                secondaryMobile = secondaryMobile,
                actorId = actorId,
                actorName = actorName,
            )
            val entity = CaseEntity(
                id = id,
                chamberId = cid,
                clientId = resolvedClientId,
                cnr = existingCase?.cnr.orEmpty(),
                caseNumber = caseNumber.trim(),
                caseYear = caseYear.trim(),
                policeCaseNumber = policeCaseNumber.trim(),
                state = stateName.trim(),
                district = districtName.trim(),
                primaryMobile = primaryMobile.trim(),
                secondaryMobile = secondaryMobile.trim(),
                caseTitle = composedTitle,
                caseType = caseType.trim().ifBlank { "General Case" },
                courtName = courtName.trim().ifBlank { "District Court" },
                courtNumber = courtNumber.trim(),
                judgeName = judgeName.trim(),
                filingDate = existingCase?.filingDate.orEmpty(),
                firstHearingDate = existingCase?.firstHearingDate.orEmpty(),
                nextHearingDate = nextHearingDate.trim(),
                status = status.name,
                stage = stage.trim(),
                acts = acts.trim(),
                tags = tags.trim(),
                petitionerAdvocate = existingCase?.petitionerAdvocate.orEmpty(),
                respondentAdvocate = existingCase?.respondentAdvocate.orEmpty(),
                dataSource = CourtDataSource.MANUAL.name,
                lastSyncedAt = now,
                createdAt = existingCase?.createdAt ?: now,
                updatedAt = now,
            )
            val savedId = repo.upsertCaseWithAutoHearing(
                caseEntity = entity,
                actorId = actorId,
                actorName = actorName,
                petitioners = cleanPetitioners,
                respondents = cleanRespondents,
                respondentRole = if (isStateMode) "ACCUSED" else "RESPONDENT",
            )
            val waScheduled = if (state.settings.waAutoReminderEnabled && entity.nextHearingDate.isNotBlank()) {
                repo.scheduleAutoTwoDayWhatsAppReminder(
                    chamberId = cid,
                    caseId = savedId,
                    advocateName = actorName,
                    defaultTimeText = state.settings.waDefaultHearingTime,
                    template = state.settings.waReminderTemplate,
                    appPreference = state.settings.waAppPreference,
                    actorId = actorId,
                    actorName = actorName,
                )
            } else {
                false
            }
            val waSuffix = if (waScheduled) " • 2-day WhatsApp alert set" else ""
            if (pendingPdfs.isNotEmpty()) {
                var addedCount = 0
                pendingPdfs.forEach { pdf ->
                    val imported = withContext(Dispatchers.IO) {
                        PdfScannerHelper.importDocumentUri(app, cid, savedId, pdf.uri)
                    }
                    if (imported != null) {
                        val (file, origName, mime) = imported
                        val ts = System.currentTimeMillis()
                        repo.addDocument(
                            DocumentEntity(
                                id = "doc_${UUID.randomUUID().toString().take(8)}",
                                chamberId = cid,
                                caseId = savedId,
                                title = origName,
                                fileName = origName,
                                mimeType = mime,
                                filePath = file.absolutePath,
                                fileSizeBytes = file.length(),
                                tags = "pdf,${pdf.folderName.lowercase()}",
                                folderName = pdf.folderName.ifBlank { "Pleadings" },
                                createdAt = ts,
                                updatedAt = ts,
                            ),
                            actorId,
                            actorName,
                        )
                        addedCount++
                    }
                }
                if (addedCount > 0) {
                    showMessage("Case ${if (existingId != null) "updated" else "saved"} with $addedCount PDF${if (addedCount == 1) "" else "s"}$waSuffix")
                } else {
                    showMessage("${if (existingId != null) "Case details updated" else "Case saved"}$waSuffix")
                }
            } else {
                showMessage("${if (existingId != null) "Case details updated" else "Case saved"}$waSuffix")
            }
            scheduleAutoDriveSync()
            onSaved(savedId)
        }
    }

    fun addNextHearingForCase(
        caseEntity: CaseEntity,
        nextDate: String,
        startTimeMinutes: Int,
        courtName: String,
        courtNumber: String,
        judgeName: String,
        purpose: String,
        businessRecorded: String,
    ) {
        viewModelScope.launch {
            val state = uiState.value
            val actorName = state.currentUser?.fullName ?: "Advocate"
            repo.addNextHearingForCase(
                caseEntity = caseEntity,
                nextDate = nextDate.trim(),
                startTimeMinutes = startTimeMinutes,
                courtName = courtName.trim(),
                courtNumber = courtNumber.trim(),
                judgeName = judgeName.trim(),
                purpose = purpose.trim(),
                businessRecorded = businessRecorded.trim(),
                actorId = state.settings.activeUserId,
                actorName = actorName,
            )
            val waScheduled = if (state.settings.waAutoReminderEnabled) {
                repo.scheduleAutoTwoDayWhatsAppReminder(
                    chamberId = state.settings.activeChamberId,
                    caseId = caseEntity.id,
                    advocateName = actorName,
                    defaultTimeText = state.settings.waDefaultHearingTime,
                    template = state.settings.waReminderTemplate,
                    appPreference = state.settings.waAppPreference,
                    actorId = state.settings.activeUserId,
                    actorName = actorName,
                )
            } else {
                false
            }
            val displayDate = AppDate.formatIsoToDisplay(nextDate.trim())
            showMessage(
                if (waScheduled) "Next hearing added: $displayDate • 2-day WhatsApp alert set"
                else "Next hearing date added: $displayDate"
            )
            scheduleAutoDriveSync()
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
            scheduleAutoDriveSync()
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
            scheduleAutoDriveSync()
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
            showMessage("Client deleted")
            scheduleAutoDriveSync()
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
            scheduleAutoDriveSync()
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
            scheduleAutoDriveSync()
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
            scheduleAutoDriveSync()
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
                scheduleAutoDriveSync()
            } else {
                showMessage("Could not generate PDF from image")
            }
        }
    }

    fun uploadDocumentUris(caseId: String, folderName: String, tags: String, uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val state = uiState.value
            val cid = state.settings.activeChamberId
            val actorId = state.settings.activeUserId
            val actorName = state.currentUser?.fullName ?: "Advocate"
            var uploadedCount = 0
            var lastName = ""
            uris.forEach { uri ->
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
                            folderName = folderName.ifBlank { "Pleadings" },
                            createdAt = now,
                            updatedAt = now,
                        ),
                        actorId,
                        actorName,
                    )
                    uploadedCount++
                    lastName = origName
                }
            }
            when {
                uploadedCount == 1 -> {
                    showMessage("Added $lastName")
                    scheduleAutoDriveSync()
                }
                uploadedCount > 1 -> {
                    showMessage("Added $uploadedCount documents to this case")
                    scheduleAutoDriveSync()
                }
                else -> showMessage("Could not import selected file(s)")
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
            showMessage("Document removed")
            scheduleAutoDriveSync()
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
        viewModelScope.launch {
            repo.toggleTask(task)
            scheduleAutoDriveSync()
        }
    }

    fun addQuickTask(caseId: String?, title: String, dueDate: String = AppDate.today().toIsoString()) {
        val parsed = AppDate.parseFlexible(dueDate.trim())
        val today = AppDate.today()
        if (parsed == null) {
            showMessage("Please select a valid date (DD/MM/YYYY).")
            return
        }
        if (parsed < today) {
            showMessage("Past dates are automatically expired. Choose today or a future date.")
            return
        }
        viewModelScope.launch {
            val state = uiState.value
            val now = System.currentTimeMillis()
            repo.addTask(
                TaskEntity(
                    id = "tsk_${UUID.randomUUID().toString().take(8)}",
                    chamberId = state.settings.activeChamberId,
                    caseId = caseId,
                    title = title.trim(),
                    dueDate = parsed.toIsoString(),
                    assignedToUserId = state.settings.activeUserId,
                    createdAt = now,
                    updatedAt = now,
                )
            )
            showMessage("Task scheduled for ${parsed.toDisplayString()}")
            scheduleAutoDriveSync()
        }
    }

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefs.setLanguage(lang) }
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { prefs.setDarkMode(enabled) }
    fun setAppLockPin(pin: String?) = viewModelScope.launch {
        prefs.setAppLockPin(pin)
        showMessage(if (pin.isNullOrBlank()) "App Lock disabled" else "4-digit PIN lock saved")
    }
    fun setBiometricEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setBiometricEnabled(enabled) }
    fun setCopyScreenshotProtectionEnabled(enabled: Boolean) = viewModelScope.launch {
        DraftPdfExporter.copyProtectionEnabled = enabled
        prefs.setCopyScreenshotProtectionEnabled(enabled)
        showMessage(
            if (enabled) "Screenshot & copy protection enabled" else "Screenshot & copy protection disabled"
        )
    }
    fun setEscalationChannel(channel: NotificationChannelType) = viewModelScope.launch { prefs.setEscalationChannel(channel) }
    fun setWaAutoReminderEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setWaAutoReminderEnabled(enabled)
        showMessage(if (enabled) "Auto 2-day WhatsApp alert enabled" else "Auto 2-day WhatsApp alert paused")
    }
    fun setWaAppPreference(preference: WhatsAppAppPreference) = viewModelScope.launch {
        prefs.setWaAppPreference(preference)
        showMessage("Linked WhatsApp set to ${preference.label}")
    }
    fun setWaDefaultHearingTime(timeText: String) = viewModelScope.launch {
        prefs.setWaDefaultHearingTime(timeText)
    }
    fun setWaReminderTemplate(template: String) = viewModelScope.launch {
        prefs.setWaReminderTemplate(template)
        showMessage("WhatsApp hearing template saved")
    }
    fun resetWaReminderTemplate() = viewModelScope.launch {
        prefs.setWaReminderTemplate(WhatsAppHearingReminderHelper.DEFAULT_TEMPLATE)
        prefs.setWaDefaultHearingTime(WhatsAppHearingReminderHelper.DEFAULT_TIME_TEXT)
        showMessage("Default hearing template restored")
    }

    fun toggleNewsBookmark(articleId: String) = viewModelScope.launch {
        prefs.toggleNewsBookmark(articleId)
    }

    fun exportSingleCasePdf(
        context: Context,
        caseEntity: CaseEntity,
        onReady: (File, String) -> Unit,
    ) {
        viewModelScope.launch {
            runCatching {
                val state = uiState.value
                val chamberId = state.settings.activeChamberId
                val file = withContext(Dispatchers.IO) {
                    val client = state.clients.firstOrNull { it.id == caseEntity.clientId }
                    val parties = repo.getPartiesForCaseSnapshot(chamberId, caseEntity.id)
                    val hearings = repo.getHearingsForCaseSnapshot(chamberId, caseEntity.id)
                    val orders = repo.getOrdersForCaseSnapshot(chamberId, caseEntity.id)
                    val notes = repo.getNotesForCaseSnapshot(chamberId, caseEntity.id)
                    CasePdfExporter.buildSingleCasePdf(
                        context = context,
                        caseEntity = caseEntity,
                        client = client,
                        parties = parties,
                        hearings = hearings,
                        orders = orders,
                        notes = notes,
                        advocateName = state.currentUser?.fullName.orEmpty(),
                        chamberName = state.chamber?.name.orEmpty(),
                    )
                }
                onReady(file, file.name)
            }.onFailure {
                showMessage("Could not generate case PDF: ${it.message}")
            }
        }
    }

    fun exportAllCasesPdf(
        context: Context,
        onReady: (File, String) -> Unit,
    ) {
        viewModelScope.launch {
            runCatching {
                val state = uiState.value
                if (state.cases.isEmpty()) {
                    showMessage("No cases to export yet.")
                    return@launch
                }
                val file = withContext(Dispatchers.IO) {
                    CasePdfExporter.buildAllCasesPdf(
                        context = context,
                        cases = state.cases,
                        clients = state.clients,
                        hearings = state.hearings,
                        advocateName = state.currentUser?.fullName.orEmpty(),
                        chamberName = state.chamber?.name.orEmpty(),
                    )
                }
                onReady(file, file.name)
            }.onFailure {
                showMessage("Could not export all cases PDF: ${it.message}")
            }
        }
    }

    fun exportBackupAndShare(context: Context) {
        viewModelScope.launch {
            runCatching {
                val state = uiState.value
                val json = withContext(Dispatchers.IO) {
                    repo.exportChamberBackupJson(
                        state.settings.activeChamberId,
                        state.settings.activeUserId,
                        state.currentUser?.fullName ?: "Advocate",
                    )
                }
                val dir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
                val outFile = File(dir, "advocatedesk_backup_${AppDate.today().toIsoString()}.json")
                withContext(Dispatchers.IO) { outFile.writeText(json) }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Export AdvocateDesk Backup"))
            }.onFailure {
                showMessage("Could not export backup: ${it.message}")
            }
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
