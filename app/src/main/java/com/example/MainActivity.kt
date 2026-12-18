package com.example

import android.app.KeyguardManager
import android.content.Context
import android.hardware.biometrics.BiometricPrompt
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.stringsFor
import com.example.documents.PdfScannerHelper
import com.example.ui.AdvocateViewModel
import com.example.ui.components.AddAppointmentDialog
import com.example.ui.components.AddNoteDialog
import com.example.ui.screens.AddCaseByCnrScreen
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.CaseDetailScreen
import com.example.ui.screens.CasesListScreen
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.DiaryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AdvocateDeskTheme

private enum class MainTab { HOME, CASES, DIARY, CLIENTS, SETTINGS }

private sealed class AppSubRoute {
    data object None : AppSubRoute()
    data object AddCase : AppSubRoute()
    data class CaseDetail(val caseId: String) : AppSubRoute()
}

class MainActivity : ComponentActivity() {
    private val viewModel: AdvocateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
            val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
            val strings = remember(state.settings.language) { stringsFor(state.settings.language) }

            AdvocateDeskTheme(
                darkTheme = state.settings.darkMode,
                language = state.settings.language,
            ) {
                CompositionLocalProvider(LocalAppStrings provides strings) {
                    when {
                        !state.settings.onboardingCompleted -> {
                            OnboardingScreen(
                                currentLanguage = state.settings.language,
                                onLanguageChange = viewModel::setLanguage,
                                onComplete = viewModel::completeOnboarding,
                            )
                        }
                        state.settings.isAppLockEnabled && !isUnlocked -> {
                            AppLockScreen(
                                biometricEnabled = state.settings.biometricEnabled,
                                onVerifyPin = viewModel::verifyPin,
                                onBiometricSuccess = viewModel::markUnlocked,
                                onRequestBiometric = { triggerBiometricPrompt(viewModel::markUnlocked) },
                            )
                        }
                        else -> {
                            AdvocateDeskMainShell(
                                viewModel = viewModel,
                                snackbarMessage = snackbarMessage,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun triggerBiometricPrompt(onSuccess: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            if (!km.isDeviceSecure) return
            val prompt = BiometricPrompt.Builder(this)
                .setTitle("Unlock AdvocateDesk")
                .setSubtitle("Verify identity to access chamber diary")
                .setNegativeButton("Use PIN", mainExecutor) { _, _ -> }
                .build()
            prompt.authenticate(
                CancellationSignal(),
                mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        onSuccess()
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdvocateDeskMainShell(
    viewModel: AdvocateViewModel,
    snackbarMessage: String?,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var subRoute by remember { mutableStateOf<AppSubRoute>(AppSubRoute.None) }
    var showQuickNoteDialog by remember { mutableStateOf(false) }
    var showQuickAppointmentDialog by remember { mutableStateOf(false) }
    var pendingScanUri by remember { mutableStateOf<Uri?>(null) }

    val quickCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingScanUri
        val targetCaseId = state.cases.firstOrNull()?.id
        if (success && uri != null && targetCaseId != null) {
            viewModel.scanImagesToPdf(targetCaseId, "QuickScan", "Scanned PDFs", "quickscan", listOf(uri))
        }
    }

    val quickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        val targetCaseId = state.cases.firstOrNull()?.id
        if (uris.isNotEmpty() && targetCaseId != null) {
            viewModel.scanImagesToPdf(targetCaseId, "QuickScan", "Scanned PDFs", "quickscan", uris)
        }
    }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            viewModel.clearSnackbar()
        }
    }

    if (subRoute != AppSubRoute.None) {
        BackHandler { subRoute = AppSubRoute.None }
        when (val route = subRoute) {
            AppSubRoute.AddCase -> {
                AddCaseByCnrScreen(
                    clients = state.clients,
                    thirdPartyApiEnabled = state.settings.thirdPartyApiEnabled,
                    thirdPartyApiBaseUrl = state.settings.thirdPartyApiBaseUrl,
                    thirdPartyApiKey = state.settings.thirdPartyApiKey,
                    onSaveThirdPartyApi = viewModel::setThirdPartyApiConfig,
                    onFetchThirdPartyApi = viewModel::fetchFromThirdPartyApi,
                    onBack = { subRoute = AppSubRoute.None },
                    onSaveCase = { cnr, num, title, type, court, courtNo, judge, nextDate, stage, acts, tags, status, clientId, src, payload ->
                        viewModel.saveCase(
                            cnr = cnr,
                            caseNumber = num,
                            caseTitle = title,
                            caseType = type,
                            courtName = court,
                            courtNumber = courtNo,
                            judgeName = judge,
                            nextHearingDate = nextDate,
                            stage = stage,
                            acts = acts,
                            tags = tags,
                            status = status,
                            clientId = clientId,
                            source = src,
                            payload = payload,
                            onSaved = { savedId ->
                                subRoute = AppSubRoute.CaseDetail(savedId)
                            },
                        )
                    },
                )
            }
            is AppSubRoute.CaseDetail -> {
                val caseEntity by viewModel.observeCase(route.caseId).collectAsStateWithLifecycle(initialValue = null)
                val parties by viewModel.observeCaseParties(route.caseId).collectAsStateWithLifecycle(initialValue = emptyList())
                val hearings by viewModel.observeCaseHearings(route.caseId).collectAsStateWithLifecycle(initialValue = emptyList())
                val orders by viewModel.observeCaseOrders(route.caseId).collectAsStateWithLifecycle(initialValue = emptyList())
                val notes by viewModel.observeCaseNotes(route.caseId).collectAsStateWithLifecycle(initialValue = emptyList())
                val docs by viewModel.observeCaseDocuments(route.caseId).collectAsStateWithLifecycle(initialValue = emptyList())
                val linkedClient = state.clients.firstOrNull { it.id == caseEntity?.clientId }

                CaseDetailScreen(
                    caseEntity = caseEntity,
                    client = linkedClient,
                    parties = parties,
                    hearings = hearings,
                    orders = orders,
                    notes = notes,
                    documents = docs,
                    defaultEscalationChannel = state.settings.defaultEscalationChannel,
                    thirdPartyApiEnabled = state.settings.thirdPartyApiEnabled,
                    onFetchThirdPartyApi = viewModel::fetchFromThirdPartyApi,
                    onRefreshFromPayload = viewModel::refreshCaseFromPayload,
                    onShowMessage = viewModel::showMessage,
                    onBack = { subRoute = AppSubRoute.None },
                    onDeleteCase = { viewModel.deleteCase(route.caseId) },
                    onAddNote = { title, content, pinned ->
                        viewModel.addNote(route.caseId, null, title, content, pinned)
                    },
                    onDeleteNote = viewModel::deleteNote,
                    onScanImagesToPdf = { title, folder, tags, uris ->
                        viewModel.scanImagesToPdf(route.caseId, title, folder, tags, uris)
                    },
                    onUploadDocumentUri = { folder, tags, uri ->
                        viewModel.uploadDocumentUri(route.caseId, folder, tags, uri)
                    },
                    onOpenDocument = { doc -> viewModel.openDocumentIntent(context, doc) },
                    onDeleteDocument = viewModel::deleteDocument,
                    onScheduleReminders = viewModel::scheduleRemindersForHearing,
                )
            }
            AppSubRoute.None -> Unit
        }
        return
    }

    val navItems = listOf(
        Triple(MainTab.HOME, strings.navHome, Icons.Filled.Home),
        Triple(MainTab.CASES, strings.navCases, Icons.Filled.Gavel),
        Triple(MainTab.DIARY, strings.navDiary, Icons.Filled.CalendarMonth),
        Triple(MainTab.CLIENTS, strings.navClients, Icons.Filled.People),
        Triple(MainTab.SETTINGS, strings.navSettings, Icons.Filled.Settings),
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        val titleText = when (activeTab) {
                            MainTab.HOME -> strings.appName
                            MainTab.CASES -> strings.myCases
                            MainTab.DIARY -> strings.courtDiary
                            MainTab.CLIENTS -> strings.clientsTitle
                            MainTab.SETTINGS -> strings.settingsTitle
                        }
                        Text(titleText, fontWeight = FontWeight.Bold)
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        navItems.forEach { (tab, label, icon) ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            Row(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (useRail) {
                    NavigationRail {
                        navItems.forEach { (tab, label, icon) ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (activeTab) {
                        MainTab.HOME -> HomeDashboardScreen(
                            state = state,
                            onOpenCase = { id -> subRoute = AppSubRoute.CaseDetail(id) },
                            onOpenAddCase = { subRoute = AppSubRoute.AddCase },
                            onOpenQuickNote = { showQuickNoteDialog = true },
                            onOpenScanDoc = {
                                if (state.cases.isEmpty()) {
                                    viewModel.showMessage("Add a case first to attach scanned PDFs.")
                                } else {
                                    runCatching {
                                        val (uri, _) = PdfScannerHelper.createTempCameraUri(context)
                                        pendingScanUri = uri
                                        quickCameraLauncher.launch(uri)
                                    }.onFailure {
                                        quickPhotoLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                }
                            },
                            onOpenAddAppointment = { showQuickAppointmentDialog = true },
                            onOpenDiary = { activeTab = MainTab.DIARY },
                            onToggleTask = viewModel::toggleTask,
                        )
                        MainTab.CASES -> CasesListScreen(
                            cases = state.cases,
                            clients = state.clients,
                            onOpenCase = { id -> subRoute = AppSubRoute.CaseDetail(id) },
                            onOpenAddCase = { subRoute = AppSubRoute.AddCase },
                        )
                        MainTab.DIARY -> DiaryScreen(
                            hearings = state.hearings,
                            cases = state.cases,
                            clashes = state.clashes,
                            defaultEscalationChannel = state.settings.defaultEscalationChannel,
                            onOpenCase = { id -> subRoute = AppSubRoute.CaseDetail(id) },
                            onAddAppointment = { title, date, startMins, loc, notes ->
                                viewModel.addHearingOrAppointment(null, date, startMins, loc, notes, true, title)
                            },
                            onAddHearingNote = viewModel::addNote,
                            onScheduleReminders = viewModel::scheduleRemindersForHearing,
                        )
                        MainTab.CLIENTS -> ClientsScreen(
                            clients = state.clients,
                            cases = state.cases,
                            onSaveClient = viewModel::saveClient,
                            onDeleteClient = viewModel::deleteClient,
                            onOpenCase = { id -> subRoute = AppSubRoute.CaseDetail(id) },
                        )
                        MainTab.SETTINGS -> SettingsScreen(
                            state = state,
                            onLanguageChange = viewModel::setLanguage,
                            onDarkModeChange = viewModel::setDarkMode,
                            onSetPin = viewModel::setAppLockPin,
                            onBiometricToggle = viewModel::setBiometricEnabled,
                            onEscalationChannelChange = viewModel::setEscalationChannel,
                            onSaveThirdPartyApi = viewModel::setThirdPartyApiConfig,
                            onUpdateProfile = viewModel::updateProfile,
                            onExportBackup = { viewModel.exportBackupAndShare(context) },
                            onRestoreBackup = { uri -> viewModel.restoreBackupFromUri(context, uri) },
                            onResetAllData = viewModel::resetAllData,
                        )
                    }
                }
            }
        }
    }

    if (showQuickNoteDialog) {
        val defaultCaseId = state.cases.firstOrNull()?.id
        if (defaultCaseId == null) {
            showQuickNoteDialog = false
            viewModel.showMessage("Add a case first to save a note.")
        } else {
            AddNoteDialog(
                onDismiss = { showQuickNoteDialog = false },
                onSave = { title, content, pinned ->
                    viewModel.addNote(defaultCaseId, null, title, content, pinned)
                    showQuickNoteDialog = false
                },
            )
        }
    }

    if (showQuickAppointmentDialog) {
        AddAppointmentDialog(
            onDismiss = { showQuickAppointmentDialog = false },
            onSave = { title, date, startMins, loc, notes ->
                viewModel.addHearingOrAppointment(null, date, startMins, loc, notes, true, title)
                showQuickAppointmentDialog = false
            },
        )
    }
}
