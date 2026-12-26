package com.example

import android.accounts.Account
import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import android.hardware.biometrics.BiometricPrompt
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cloud.GoogleDriveSyncClient
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.stringsFor
import com.example.core.util.AppUpdateInfo
import com.example.documents.CasePdfExporter
import com.example.documents.DraftPdfExporter
import com.example.documents.PdfScannerHelper
import com.example.ui.AdvocateViewModel
import com.example.ui.DriveSyncUiState
import com.example.ui.components.AddAppointmentDialog
import com.example.ui.components.AddNoteDialog
import com.example.ui.components.ScanCasePickerDialog
import com.example.ui.components.ScanUploadSource
import com.example.ui.components.WhatsNewDialog
import com.example.domain.library.DraftCategory
import com.example.domain.library.PopularActRouteType
import com.example.ui.screens.AddCaseScreen
import com.example.ui.screens.AgeCalculatorScreen
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.BengaliCalendarScreen
import com.example.ui.screens.CaseDetailScreen
import com.example.ui.screens.CasesListScreen
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.HearingsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.ImportantLinksScreen
import com.example.ui.screens.LegalNewsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PdfReadyActionDialog
import com.example.ui.screens.SettingsScreen
import com.example.domain.library.ComparePairId
import java.io.File
import com.example.ui.screens.library.AdvocateLibraryHubScreen
import com.example.ui.screens.library.BnsReferenceScreen
import com.example.ui.screens.library.CompareActsDetailScreen
import com.example.ui.screens.library.CompareActsScreen
import com.example.ui.screens.library.IpcReferenceScreen
import com.example.ui.screens.library.CentralActsLibraryScreen
import com.example.ui.screens.library.ConstitutionScreen
import com.example.ui.screens.library.CourtFeesCalculatorScreen
import com.example.ui.screens.library.DraftBuilderScreen
import com.example.ui.screens.library.LawBooksScreen
import com.example.ui.screens.library.LegalDraftsCatalogScreen
import com.example.ui.screens.library.PopularActReaderScreen
import com.example.ui.screens.library.PopularActsScreen
import com.example.ui.screens.library.RepealedActsScreen
import com.example.ui.screens.library.StateActsScreen
import com.example.ui.screens.library.SupremeCourtRulesScreen
import com.example.ui.theme.AdvocateDeskTheme
import androidx.compose.runtime.rememberCoroutineScope
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class MainTab { HOME, CASES, HEARINGS, NEWS, CLIENTS, SETTINGS }

private sealed class AppSubRoute {
    data object None : AppSubRoute()
    data object AddCase : AppSubRoute()
    data object BengaliCalendar : AppSubRoute()
    data object AgeCalculator : AppSubRoute()
    data object ImportantLinks : AppSubRoute()
    data object AdvocateLibrary : AppSubRoute()
    data object LibraryPopularActs : AppSubRoute()
    data class LibraryPopularActReader(val actId: String) : AppSubRoute()
    data object LibraryCentralActs : AppSubRoute()
    data object LibraryCompareActs : AppSubRoute()
    data class LibraryCompareDetail(val pairId: String) : AppSubRoute()
    data object LibraryScRules : AppSubRoute()
    data object LibraryStateActs : AppSubRoute()
    data object LibraryRepealedActs : AppSubRoute()
    data object LibraryBnsReference : AppSubRoute()
    data object LibraryIpcReference : AppSubRoute()
    data object LibraryBooks : AppSubRoute()
    data object LibraryDraftsCatalog : AppSubRoute()
    data object LibraryCourtFees : AppSubRoute()
    data object LibraryVakalatnama : AppSubRoute()
    data object LibraryNotary : AppSubRoute()
    data object LibraryConstitution : AppSubRoute()
    data class CaseDetail(val caseId: String) : AppSubRoute()
    data class EditCase(val caseId: String) : AppSubRoute()
}

class MainActivity : ComponentActivity() {
    private val viewModel: AdvocateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable screenshot & screen-recording protection immediately from first frame.
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val driveSyncState by viewModel.driveSyncState.collectAsStateWithLifecycle()
            val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
            val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
            val strings = remember(state.settings.language) { stringsFor(state.settings.language) }
            val lifecycleOwner = LocalLifecycleOwner.current

            val coroutineScope = rememberCoroutineScope()
            var pendingDriveAction by remember { mutableStateOf<DriveAuthAction?>(null) }
            var pendingAccountEmail by remember { mutableStateOf("") }
            var pendingAccountName by remember { mutableStateOf("") }

            val driveAuthLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartIntentSenderForResult()
            ) { result ->
                val action = pendingDriveAction ?: DriveAuthAction.LOGIN
                val email = pendingAccountEmail
                val name = pendingAccountName
                pendingDriveAction = null
                val intentData = result.data
                if (result.resultCode == Activity.RESULT_OK && intentData != null) {
                    runCatching {
                        val authResult = Identity.getAuthorizationClient(this)
                            .getAuthorizationResultFromIntent(intentData)
                        val token = authResult.accessToken
                        if (!token.isNullOrBlank()) {
                            handleDriveToken(viewModel, token, action, email, name)
                        } else {
                            viewModel.setDriveError("Google Drive permission returned no access token. Please try again.")
                        }
                    }.onFailure { err ->
                        Log.w("Auth", "getAuthorizationResultFromIntent failed", err)
                        viewModel.setDriveError(formatGoogleAuthError(err))
                    }
                } else if (action != DriveAuthAction.SILENT_REFRESH) {
                    // Inspect intentData even when resultCode != RESULT_OK to surface real Play Services error codes
                    val extractedError = intentData?.let { data ->
                        runCatching {
                            Identity.getAuthorizationClient(this).getAuthorizationResultFromIntent(data)
                            null
                        }.exceptionOrNull()
                    }
                    if (extractedError != null) {
                        Log.w("Auth", "Authorization non-OK with error", extractedError)
                        viewModel.setDriveError(formatGoogleAuthError(extractedError))
                    } else {
                        viewModel.setDriveError(
                            if (email.isNotBlank()) {
                                "Google Drive permission was not granted for $email. Please tap again and tap Allow."
                            } else {
                                "Google sign-in was cancelled. Make sure a Google account is signed in on this device and try again."
                            }
                        )
                    }
                }
            }

            fun requestGoogleDriveAuth(
                action: DriveAuthAction,
                accountEmail: String = state.settings.googleAccountEmail,
                accountName: String = state.settings.googleAccountName,
            ) {
                if (action != DriveAuthAction.SILENT_REFRESH) {
                    viewModel.setDriveStatusMessage("Requesting Drive permission...")
                }
                val builder = AuthorizationRequest.builder()
                    .setRequestedScopes(
                        listOf(Scope(GoogleDriveSyncClient.SCOPE_DRIVE_APPDATA))
                    )
                if (accountEmail.isNotBlank()) {
                    builder.setAccount(Account(accountEmail, "com.google"))
                }
                val request = builder.build()

                Identity.getAuthorizationClient(this)
                    .authorize(request)
                    .addOnSuccessListener { authResult ->
                        if (authResult.hasResolution()) {
                            if (action == DriveAuthAction.SILENT_REFRESH) {
                                viewModel.clearDriveReauthFlag()
                                return@addOnSuccessListener
                            }
                            pendingDriveAction = action
                            pendingAccountEmail = accountEmail
                            pendingAccountName = accountName
                            val pendingIntent = authResult.pendingIntent
                            if (pendingIntent != null) {
                                runCatching {
                                    driveAuthLauncher.launch(
                                        IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                                    )
                                }.onFailure { err ->
                                    pendingDriveAction = null
                                    Log.w("Auth", "IntentSender launch failed", err)
                                    viewModel.setDriveError(formatGoogleAuthError(err))
                                }
                            } else {
                                pendingDriveAction = null
                                viewModel.setDriveError("Could not start Google Drive permission prompt.")
                            }
                        } else {
                            val token = authResult.accessToken
                            if (!token.isNullOrBlank()) {
                                handleDriveToken(viewModel, token, action, accountEmail, accountName)
                            } else if (action != DriveAuthAction.SILENT_REFRESH) {
                                viewModel.setDriveError("No Google Drive access token received. Please try again.")
                            }
                        }
                    }
                    .addOnFailureListener { err ->
                        Log.w("Auth", "AuthorizationClient.authorize failed", err)
                        if (action != DriveAuthAction.SILENT_REFRESH) {
                            viewModel.setDriveError(formatGoogleAuthError(err))
                        }
                    }
            }

            fun startGoogleSignUpFlow() {
                viewModel.setDriveStatusMessage("Choose your Google account...")
                coroutineScope.launch {
                    val activity = this@MainActivity.findActivity() ?: this@MainActivity
                    val credentialManager = CredentialManager.create(activity)
                    val serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID

                    if (serverClientId.isBlank()) {
                        viewModel.setDriveError("Google OAuth client ID is missing in firebase-applet-config.json.")
                        return@launch
                    }

                    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId).build()
                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(signInOption)
                        .build()

                    try {
                        val response = credentialManager.getCredential(
                            context = activity,
                            request = request,
                        )
                        val credential = response.credential
                        if (credential is CustomCredential &&
                            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                        ) {
                            val googleId = GoogleIdTokenCredential.createFrom(credential.data)
                            val email = googleId.id.trim()
                            val displayName = googleId.displayName.orEmpty().trim()
                            if (email.isBlank()) {
                                viewModel.setDriveError("Selected Google account did not provide an email.")
                            } else {
                                requestGoogleDriveAuth(
                                    action = DriveAuthAction.LOGIN,
                                    accountEmail = email,
                                    accountName = displayName,
                                )
                            }
                        } else {
                            viewModel.setDriveError("Unsupported credential type returned. Please choose a Google account.")
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: GetCredentialCancellationException) {
                        Log.w("Auth", "Credential picker cancelled", e)
                        viewModel.setDriveError("Google account selection was cancelled. Tap 'Sign up with Google' to choose an email.")
                    } catch (e: NoCredentialException) {
                        Log.w("Auth", "No Google account available", e)
                        viewModel.setDriveError("No Google account found on this device. Please add a Google account in device Settings.")
                    } catch (e: GetCredentialException) {
                        Log.w("Auth", "CredentialManager failed", e)
                        viewModel.setDriveError("Google sign-in failed: ${e.message ?: e.javaClass.simpleName}")
                    } catch (e: Exception) {
                        Log.w("Auth", "Unexpected Google sign-in error", e)
                        viewModel.setDriveError("Google sign-in failed: ${e.message ?: "Unknown error"}")
                    }
                }
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.purgeExpiredTasks()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(driveSyncState.needsReauth, state.settings.isGoogleDriveConnected) {
                if (state.settings.isGoogleDriveConnected && driveSyncState.needsReauth) {
                    requestGoogleDriveAuth(DriveAuthAction.SILENT_REFRESH)
                }
            }

            LaunchedEffect(state.settings.copyScreenshotProtectionEnabled) {
                val enabled = state.settings.copyScreenshotProtectionEnabled
                DraftPdfExporter.copyProtectionEnabled = enabled
                if (enabled) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            AdvocateDeskTheme(
                darkTheme = state.settings.darkMode,
                language = state.settings.language,
            ) {
                CompositionLocalProvider(LocalAppStrings provides strings) {
                    val currentVer = AppUpdateInfo.currentVersionCode
                    val needsLogin = state.settings.requiresLogin(currentVer)
                    val isUpdateReLogin = state.settings.isUpdateReLogin(currentVer)

                    when {
                        needsLogin -> {
                            val otpState by viewModel.otpState.collectAsStateWithLifecycle()
                            OnboardingScreen(
                                currentLanguage = state.settings.language,
                                onLanguageChange = viewModel::setLanguage,
                                otpState = otpState,
                                isUpdateReLogin = isUpdateReLogin,
                                savedContact = state.settings.displayLoginContact,
                                savedAccountName = state.settings.loginDisplayName.ifBlank { state.settings.googleAccountName },
                                onSendOtp = viewModel::sendOtp,
                                onVerifyOtp = viewModel::verifyOtpAndLogin,
                                onResendOtp = viewModel::resendOtp,
                                onChangeContact = viewModel::resetOtpToContactStep,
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
                                driveSyncState = driveSyncState,
                                snackbarMessage = snackbarMessage,
                                onLoginGoogleDrive = { startGoogleSignUpFlow() },
                                onSyncGoogleDriveNow = { requestGoogleDriveAuth(DriveAuthAction.SYNC_NOW) },
                            )
                            if (state.settings.pendingWhatsNewVersionCode == currentVer) {
                                WhatsNewDialog(onDismiss = viewModel::dismissWhatsNew)
                            }
                        }
                    }
                }
            }
        }
    }

    private enum class DriveAuthAction {
        LOGIN,
        SYNC_NOW,
        SILENT_REFRESH,
    }

    private fun handleDriveToken(
        viewModel: AdvocateViewModel,
        token: String,
        action: DriveAuthAction,
        accountEmail: String = "",
        accountName: String = "",
    ) {
        when (action) {
            DriveAuthAction.LOGIN -> viewModel.onGoogleDriveLogin(
                accessToken = token,
                fallbackEmail = accountEmail,
                fallbackName = accountName,
            )
            DriveAuthAction.SYNC_NOW -> viewModel.syncNowToGoogleDrive(tokenOverride = token)
            DriveAuthAction.SILENT_REFRESH -> viewModel.setAccessTokenSilently(token)
        }
    }

    private fun Context?.findActivity(): Activity? {
        var ctx = this
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    private fun formatGoogleAuthError(err: Throwable): String {
        val code = (err as? ApiException)?.statusCode
        return when (code) {
            CommonStatusCodes.DEVELOPER_ERROR ->
                "Google Sign-In configuration incomplete (error 10). The Android app SHA-1 certificate must be registered in Google Cloud / Firebase."
            CommonStatusCodes.NETWORK_ERROR ->
                "Network error during Google Sign-In. Please check your internet connection."
            CommonStatusCodes.SIGN_IN_REQUIRED ->
                "No Google account signed in on this device. Please add a Google account in device Settings."
            CommonStatusCodes.CANCELED ->
                "Google Sign-In was cancelled. Please try again."
            CommonStatusCodes.TIMEOUT ->
                "Google Sign-In timed out. Please try again."
            12500 ->
                "Google Sign-In failed (code 12500). Ensure Google Play services is updated and the app SHA-1 is registered."
            12501 ->
                "Google Sign-In was cancelled."
            16 ->
                "Google Sign-In could not find a valid account or configuration (code 16)."
            else ->
                if (code != null) {
                    "Google Sign-In failed (code $code): ${err.message.orEmpty()}"
                } else {
                    "Google Sign-In failed: ${err.message ?: "Unknown error"}"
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
    driveSyncState: DriveSyncUiState,
    snackbarMessage: String?,
    onLoginGoogleDrive: () -> Unit,
    onSyncGoogleDriveNow: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var subRoute by remember { mutableStateOf<AppSubRoute>(AppSubRoute.None) }
    var showQuickNoteDialog by remember { mutableStateOf(false) }
    var showQuickAppointmentDialog by remember { mutableStateOf(false) }
    var showScanCasePicker by remember { mutableStateOf(false) }
    var selectedScanCaseId by remember { mutableStateOf<String?>(null) }
    var pendingScanUri by remember { mutableStateOf<Uri?>(null) }
    var readyPdfFile by remember { mutableStateOf<Pair<File, String>?>(null) }
    var pendingSavePdfFile by remember { mutableStateOf<File?>(null) }
    var caseSearchFocusTrigger by remember { mutableIntStateOf(0) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val file = pendingSavePdfFile
        pendingSavePdfFile = null
        if (uri != null && file != null) {
            val saved = CasePdfExporter.copyPdfToUri(context, file, uri)
            if (saved) {
                viewModel.showMessage("PDF saved to device")
            } else {
                viewModel.showMessage("Could not save PDF to selected location.")
            }
        }
    }

    val quickCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingScanUri
        val targetCaseId = selectedScanCaseId
        if (success && uri != null && targetCaseId != null) {
            viewModel.scanImagesToPdf(targetCaseId, "QuickScan", "Scanned PDFs", "quickscan", listOf(uri))
        }
        selectedScanCaseId = null
        pendingScanUri = null
    }

    val quickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        val targetCaseId = selectedScanCaseId
        if (uris.isNotEmpty() && targetCaseId != null) {
            viewModel.scanImagesToPdf(targetCaseId, "QuickScan", "Scanned PDFs", "quickscan", uris)
        }
        selectedScanCaseId = null
    }

    val quickPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val targetCaseId = selectedScanCaseId
        if (uris.isNotEmpty() && targetCaseId != null) {
            viewModel.uploadDocumentUris(targetCaseId, "Scanned PDFs", "quickupload", uris)
        }
        selectedScanCaseId = null
    }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            snackbarHostState.showSnackbar(snackbarMessage)
            viewModel.clearSnackbar()
        }
    }

    if (subRoute != AppSubRoute.None) {
        BackHandler {
            subRoute = when (val current = subRoute) {
                is AppSubRoute.EditCase -> AppSubRoute.CaseDetail(current.caseId)
                is AppSubRoute.LibraryPopularActReader -> AppSubRoute.LibraryPopularActs
                is AppSubRoute.LibraryCompareDetail -> AppSubRoute.LibraryCompareActs
                AppSubRoute.LibraryPopularActs,
                AppSubRoute.LibraryCentralActs,
                AppSubRoute.LibraryCompareActs,
                AppSubRoute.LibraryScRules,
                AppSubRoute.LibraryStateActs,
                AppSubRoute.LibraryRepealedActs,
                AppSubRoute.LibraryBnsReference,
                AppSubRoute.LibraryIpcReference,
                AppSubRoute.LibraryBooks,
                AppSubRoute.LibraryDraftsCatalog,
                AppSubRoute.LibraryCourtFees,
                AppSubRoute.LibraryVakalatnama,
                AppSubRoute.LibraryNotary,
                AppSubRoute.LibraryConstitution -> AppSubRoute.AdvocateLibrary
                else -> AppSubRoute.None
            }
        }
        when (val route = subRoute) {
            AppSubRoute.AddCase -> {
                AddCaseScreen(
                    clients = state.clients,
                    onBack = { subRoute = AppSubRoute.None },
                    onSaveCase = { petitioners, respondents, stateName, districtName, courtName, policeNo, caseType, caseNo, year, primaryMob, secondaryMob, courtNo, judge, nextDate, stage, acts, tags, status, clientId, pendingPdfs, isStateMode ->
                        viewModel.saveCase(
                            petitioners = petitioners,
                            respondents = respondents,
                            stateName = stateName,
                            districtName = districtName,
                            courtName = courtName,
                            policeCaseNumber = policeNo,
                            caseType = caseType,
                            caseNumber = caseNo,
                            caseYear = year,
                            primaryMobile = primaryMob,
                            secondaryMobile = secondaryMob,
                            courtNumber = courtNo,
                            judgeName = judge,
                            nextHearingDate = nextDate,
                            stage = stage,
                            acts = acts,
                            tags = tags,
                            status = status,
                            clientId = clientId,
                            pendingPdfs = pendingPdfs,
                            isStateMode = isStateMode,
                            onSaved = { savedId ->
                                subRoute = AppSubRoute.CaseDetail(savedId)
                            },
                        )
                    },
                )
            }
            is AppSubRoute.EditCase -> {
                val caseEntity by viewModel.observeCase(route.caseId).collectAsStateWithLifecycle(initialValue = null)
                val parties by viewModel.observeCaseParties(route.caseId).collectAsStateWithLifecycle(initialValue = emptyList())
                val existing = caseEntity
                if (existing != null) {
                    AddCaseScreen(
                        clients = state.clients,
                        existingCase = existing,
                        existingParties = parties,
                        onBack = { subRoute = AppSubRoute.CaseDetail(route.caseId) },
                        onSaveCase = { petitioners, respondents, stateName, districtName, courtName, policeNo, caseType, caseNo, year, primaryMob, secondaryMob, courtNo, judge, nextDate, stage, acts, tags, status, clientId, pendingPdfs, isStateMode ->
                            viewModel.saveCase(
                                existingId = route.caseId,
                                petitioners = petitioners,
                                respondents = respondents,
                                stateName = stateName,
                                districtName = districtName,
                                courtName = courtName,
                                policeCaseNumber = policeNo,
                                caseType = caseType,
                                caseNumber = caseNo,
                                caseYear = year,
                                primaryMobile = primaryMob,
                                secondaryMobile = secondaryMob,
                                courtNumber = courtNo,
                                judgeName = judge,
                                nextHearingDate = nextDate,
                                stage = stage,
                                acts = acts,
                                tags = tags,
                                status = status,
                                clientId = clientId,
                                pendingPdfs = pendingPdfs,
                                isStateMode = isStateMode,
                                onSaved = { savedId ->
                                    subRoute = AppSubRoute.CaseDetail(savedId)
                                },
                            )
                        },
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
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
                    onBack = { subRoute = AppSubRoute.None },
                    onEditCase = { subRoute = AppSubRoute.EditCase(route.caseId) },
                    onDeleteCase = { viewModel.deleteCase(route.caseId) },
                    onAddNextHearing = { nextDate, startTimeMinutes, courtName, courtNumber, judgeName, purpose, businessRecorded ->
                        caseEntity?.let { currentCase ->
                            viewModel.addNextHearingForCase(
                                caseEntity = currentCase,
                                nextDate = nextDate,
                                startTimeMinutes = startTimeMinutes,
                                courtName = courtName,
                                courtNumber = courtNumber,
                                judgeName = judgeName,
                                purpose = purpose,
                                businessRecorded = businessRecorded,
                            )
                        }
                    },
                    onAddNote = { title, content, pinned ->
                        viewModel.addNote(route.caseId, null, title, content, pinned)
                    },
                    onDeleteNote = viewModel::deleteNote,
                    onScanImagesToPdf = { title, folder, tags, uris ->
                        viewModel.scanImagesToPdf(route.caseId, title, folder, tags, uris)
                    },
                    onUploadDocumentUris = { folder, tags, uris ->
                        viewModel.uploadDocumentUris(route.caseId, folder, tags, uris)
                    },
                    onOpenDocument = { doc -> viewModel.openDocumentIntent(context, doc) },
                    onDeleteDocument = viewModel::deleteDocument,
                    onScheduleReminders = viewModel::scheduleRemindersForHearing,
                    advocateName = state.currentUser?.fullName.orEmpty(),
                    waDefaultTime = state.settings.waDefaultHearingTime,
                    waTemplate = state.settings.waReminderTemplate,
                    waAppPreference = state.settings.waAppPreference,
                    waAutoReminderEnabled = state.settings.waAutoReminderEnabled,
                    onExportPdf = {
                        caseEntity?.let { currentCase ->
                            viewModel.exportSingleCasePdf(context, currentCase) { file, _ ->
                                readyPdfFile = file to "Case PDF Ready"
                            }
                        }
                    },
                )
            }
            AppSubRoute.BengaliCalendar -> {
                BengaliCalendarScreen(
                    onBack = { subRoute = AppSubRoute.None },
                )
            }
            AppSubRoute.AgeCalculator -> {
                AgeCalculatorScreen(
                    onBack = { subRoute = AppSubRoute.None },
                )
            }
            AppSubRoute.ImportantLinks -> {
                ImportantLinksScreen(
                    onBack = { subRoute = AppSubRoute.None },
                )
            }
            AppSubRoute.AdvocateLibrary -> {
                AdvocateLibraryHubScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.None },
                    onOpenPopularActs = { subRoute = AppSubRoute.LibraryPopularActs },
                    onOpenCentralActs = { subRoute = AppSubRoute.LibraryCentralActs },
                    onOpenCompareActs = { subRoute = AppSubRoute.LibraryCompareActs },
                    onOpenScRules = { subRoute = AppSubRoute.LibraryScRules },
                    onOpenStateActs = { subRoute = AppSubRoute.LibraryStateActs },
                    onOpenRepealedActs = { subRoute = AppSubRoute.LibraryRepealedActs },
                    onOpenBnsReference = { subRoute = AppSubRoute.LibraryBnsReference },
                    onOpenIpcReference = { subRoute = AppSubRoute.LibraryIpcReference },
                    onOpenBooks = { subRoute = AppSubRoute.LibraryBooks },
                    onOpenDraftsCatalog = { subRoute = AppSubRoute.LibraryDraftsCatalog },
                    onOpenCourtFeesCalculator = { subRoute = AppSubRoute.LibraryCourtFees },
                    onOpenVakalatnama = { subRoute = AppSubRoute.LibraryVakalatnama },
                    onOpenNotary = { subRoute = AppSubRoute.LibraryNotary },
                    onOpenConstitution = { subRoute = AppSubRoute.LibraryConstitution },
                )
            }
            AppSubRoute.LibraryPopularActs -> {
                PopularActsScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                    onSelectAct = { meta ->
                        subRoute = when (meta.routeType) {
                            PopularActRouteType.BNS -> AppSubRoute.LibraryBnsReference
                            PopularActRouteType.IPC -> AppSubRoute.LibraryIpcReference
                            PopularActRouteType.GENERIC -> AppSubRoute.LibraryPopularActReader(meta.id)
                        }
                    },
                    onOpenCentralActs = { subRoute = AppSubRoute.LibraryCentralActs },
                )
            }
            is AppSubRoute.LibraryPopularActReader -> {
                PopularActReaderScreen(
                    actId = route.actId,
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.LibraryPopularActs },
                )
            }
            AppSubRoute.LibraryCentralActs -> {
                CentralActsLibraryScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryCompareActs -> {
                CompareActsScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                    onSelectPair = { pair -> subRoute = AppSubRoute.LibraryCompareDetail(pair.id) },
                )
            }
            is AppSubRoute.LibraryCompareDetail -> {
                CompareActsDetailScreen(
                    pairId = ComparePairId.fromId(route.pairId),
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onOpenFullAct = { actId ->
                        subRoute = when (actId) {
                            "bns_2023" -> AppSubRoute.LibraryBnsReference
                            "ipc_1860" -> AppSubRoute.LibraryIpcReference
                            else -> AppSubRoute.LibraryPopularActReader(actId)
                        }
                    },
                    onBack = { subRoute = AppSubRoute.LibraryCompareActs },
                )
            }
            AppSubRoute.LibraryScRules -> {
                SupremeCourtRulesScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryStateActs -> {
                StateActsScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryRepealedActs -> {
                RepealedActsScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryBnsReference -> {
                BnsReferenceScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryIpcReference -> {
                IpcReferenceScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryBooks -> {
                LawBooksScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryDraftsCatalog -> {
                LegalDraftsCatalogScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    advocateName = state.currentUser?.fullName.orEmpty(),
                    barEnrollmentNo = state.currentUser?.barEnrollmentNo.orEmpty(),
                    chamberName = state.chamber?.name.orEmpty(),
                    primaryCourt = state.currentUser?.primaryCourt.orEmpty(),
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryCourtFees -> {
                CourtFeesCalculatorScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryVakalatnama -> {
                DraftBuilderScreen(
                    category = DraftCategory.VAKALATNAMA,
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    advocateName = state.currentUser?.fullName.orEmpty(),
                    barEnrollmentNo = state.currentUser?.barEnrollmentNo.orEmpty(),
                    chamberName = state.chamber?.name.orEmpty(),
                    primaryCourt = state.currentUser?.primaryCourt.orEmpty(),
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryNotary -> {
                DraftBuilderScreen(
                    category = DraftCategory.NOTARY,
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    advocateName = state.currentUser?.fullName.orEmpty(),
                    barEnrollmentNo = state.currentUser?.barEnrollmentNo.orEmpty(),
                    chamberName = state.chamber?.name.orEmpty(),
                    primaryCourt = state.currentUser?.primaryCourt.orEmpty(),
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.LibraryConstitution -> {
                ConstitutionScreen(
                    language = state.settings.language,
                    onLanguageChange = viewModel::setLanguage,
                    onBack = { subRoute = AppSubRoute.AdvocateLibrary },
                )
            }
            AppSubRoute.None -> Unit
        }
        return
    }

    val phoneNavItems = listOf(
        Triple(MainTab.HOME, strings.navHome, Icons.Filled.Home),
        Triple(MainTab.CASES, strings.navCases, Icons.Filled.Gavel),
        Triple(MainTab.HEARINGS, "Hearings", Icons.Filled.CalendarMonth),
        Triple(MainTab.NEWS, "News", Icons.AutoMirrored.Filled.Article),
        Triple(MainTab.CLIENTS, strings.navClients, Icons.Filled.People),
    )
    val railNavItems = phoneNavItems + listOf(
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
                            MainTab.HEARINGS -> "Hearings"
                            MainTab.NEWS -> "Legal News"
                            MainTab.CLIENTS -> strings.clientsTitle
                            MainTab.SETTINGS -> strings.settingsTitle
                        }
                        Text(titleText, fontWeight = FontWeight.Bold)
                    },
                    actions = {
                        if (!useRail) {
                            IconButton(
                                onClick = { activeTab = MainTab.SETTINGS },
                                modifier = Modifier.testTag("top_settings_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = strings.navSettings,
                                    tint = if (activeTab == MainTab.SETTINGS) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        phoneNavItems.forEach { (tab, label, icon) ->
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
                        railNavItems.forEach { (tab, label, icon) ->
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
                                    showScanCasePicker = true
                                }
                            },
                            onOpenAddAppointment = { showQuickAppointmentDialog = true },
                            onOpenDiary = { activeTab = MainTab.HEARINGS },
                            onToggleTask = viewModel::toggleTask,
                            onAddTask = { title, dueDate -> viewModel.addQuickTask(null, title, dueDate) },
                            onOpenBengaliCalendar = { subRoute = AppSubRoute.BengaliCalendar },
                            onOpenAgeCalculator = { subRoute = AppSubRoute.AgeCalculator },
                            onOpenLibrary = { subRoute = AppSubRoute.AdvocateLibrary },
                            onOpenCaseSearch = {
                                caseSearchFocusTrigger++
                                activeTab = MainTab.CASES
                            },
                        )
                        MainTab.CASES -> CasesListScreen(
                            cases = state.cases,
                            clients = state.clients,
                            documentCountsByCase = remember(state.documents) {
                                state.documents.groupingBy { it.caseId }.eachCount()
                            },
                            onOpenCase = { id -> subRoute = AppSubRoute.CaseDetail(id) },
                            onOpenAddCase = { subRoute = AppSubRoute.AddCase },
                            onExportCasePdf = { cs ->
                                viewModel.exportSingleCasePdf(context, cs) { file, _ ->
                                    readyPdfFile = file to "Case PDF Ready"
                                }
                            },
                            onExportAllCasesPdf = {
                                viewModel.exportAllCasesPdf(context) { file, _ ->
                                    readyPdfFile = file to "All Cases PDF Ready"
                                }
                            },
                            focusSearchTrigger = caseSearchFocusTrigger,
                        )
                        MainTab.HEARINGS -> HearingsScreen(
                            hearings = state.hearings,
                            cases = state.cases,
                            clients = state.clients,
                            clashes = state.clashes,
                            todayIso = state.todayIso,
                            defaultEscalationChannel = state.settings.defaultEscalationChannel,
                            advocateName = state.currentUser?.fullName.orEmpty(),
                            waDefaultTime = state.settings.waDefaultHearingTime,
                            waTemplate = state.settings.waReminderTemplate,
                            waAppPreference = state.settings.waAppPreference,
                            onOpenCase = { id -> subRoute = AppSubRoute.CaseDetail(id) },
                            onAddAppointment = { title, date, startMins, loc, notes ->
                                viewModel.addHearingOrAppointment(null, date, startMins, loc, notes, true, title)
                            },
                            onAddHearingNote = viewModel::addNote,
                            onScheduleReminders = viewModel::scheduleRemindersForHearing,
                        )
                        MainTab.NEWS -> LegalNewsScreen(
                            bookmarkedIds = state.settings.bookmarkedNewsIds,
                            onToggleBookmark = viewModel::toggleNewsBookmark,
                            onOpenImportantLinks = { subRoute = AppSubRoute.ImportantLinks },
                            waAppPreference = state.settings.waAppPreference,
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
                            driveSyncState = driveSyncState,
                            onLanguageChange = viewModel::setLanguage,
                            onDarkModeChange = viewModel::setDarkMode,
                            onSetPin = viewModel::setAppLockPin,
                            onBiometricToggle = viewModel::setBiometricEnabled,
                            onCopyScreenshotProtectionToggle = viewModel::setCopyScreenshotProtectionEnabled,
                            onEscalationChannelChange = viewModel::setEscalationChannel,
                            onUpdateProfile = viewModel::updateProfile,
                            onExportBackup = { viewModel.exportBackupAndShare(context) },
                            onRestoreBackup = { uri -> viewModel.restoreBackupFromUri(context, uri) },
                            onLoginGoogleDrive = onLoginGoogleDrive,
                            onSyncGoogleDriveNow = onSyncGoogleDriveNow,
                            onLogout = viewModel::logoutAccount,
                            onWaAutoReminderToggle = viewModel::setWaAutoReminderEnabled,
                            onWaAppPreferenceChange = viewModel::setWaAppPreference,
                            onWaDefaultTimeSave = viewModel::setWaDefaultHearingTime,
                            onWaTemplateSave = viewModel::setWaReminderTemplate,
                            onWaTemplateReset = viewModel::resetWaReminderTemplate,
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

    if (showScanCasePicker) {
        ScanCasePickerDialog(
            cases = state.cases,
            onDismiss = { showScanCasePicker = false },
            onSelectCaseAndSource = { targetCaseId, source ->
                showScanCasePicker = false
                selectedScanCaseId = targetCaseId
                when (source) {
                    ScanUploadSource.CAMERA -> {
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
                    ScanUploadSource.IMAGES -> {
                        quickPhotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    ScanUploadSource.PDF_FILES -> {
                        quickPdfLauncher.launch(arrayOf("application/pdf"))
                    }
                }
            },
        )
    }

    readyPdfFile?.let { (file, dialogTitle) ->
        PdfReadyActionDialog(
            title = dialogTitle,
            fileName = file.name,
            onSaveToDevice = {
                pendingSavePdfFile = file
                savePdfLauncher.launch(file.name)
                readyPdfFile = null
            },
            onSharePdf = {
                CasePdfExporter.sharePdfFile(context, file, dialogTitle)
                readyPdfFile = null
            },
            onDismiss = { readyPdfFile = null },
        )
    }
}
