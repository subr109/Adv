package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.CasePartyEntity
import com.example.data.local.entity.CaseStatus
import com.example.data.local.entity.ClientEntity
import com.example.documents.PdfScannerHelper
import com.example.documents.PendingPdfAttachment
import androidx.compose.runtime.LaunchedEffect
import com.example.core.util.AppDate
import com.example.domain.IndiaCourtDirectory

/**
 * Holds mutable Compose form state as class properties rather than 25+ local delegated variables
 * in one composable, keeping recomposition clean and avoiding Kotlin K2 FIR DFA slowdowns.
 */
@Stable
private class AddCaseFormHolder(
    existingCase: CaseEntity?,
    existingParties: List<CasePartyEntity>,
) {
    private val initIsStateMode: Boolean =
        existingParties.any { it.role.equals("ACCUSED", ignoreCase = true) } ||
            existingParties.firstOrNull { it.role.equals("PETITIONER", ignoreCase = true) }
                ?.name?.trim().equals("State", ignoreCase = true) ||
            existingCase?.caseTitle?.startsWith("State vs ", ignoreCase = true) == true

    private val initStateName: String = existingCase?.state.orEmpty()
    private val initDistrictList: List<String> =
        if (initStateName.isBlank()) emptyList() else IndiaCourtDirectory.districtsForState(initStateName)
    private val rawDistrict: String = existingCase?.district.orEmpty()
    private val initDistrictIsCustom: Boolean =
        rawDistrict.isNotBlank() && !initDistrictList.contains(rawDistrict)

    private val initCourtList: List<String> =
        if (rawDistrict.isBlank()) emptyList() else IndiaCourtDirectory.courtsForDistrict(initStateName, rawDistrict)
    private val rawCourt: String = existingCase?.courtName.orEmpty()
    private val initCourtIsCustom: Boolean =
        rawCourt.isNotBlank() && !initCourtList.contains(rawCourt)

    private val initCourtroomOptions: List<String> = IndiaCourtDirectory.courtroomOptionsForCourt(rawCourt)
    private val rawCourtNumber: String = existingCase?.courtNumber.orEmpty()
    private val initBenchIsCustom: Boolean =
        initCourtroomOptions.isNotEmpty() &&
            rawCourtNumber.isNotBlank() &&
            !initCourtroomOptions.contains(rawCourtNumber)

    private val rawCaseType: String = existingCase?.caseType.orEmpty()
    private val initTypeIsCustom: Boolean =
        rawCaseType.isNotBlank() && !IndiaCourtDirectory.caseTypes.contains(rawCaseType)

    var isStateMode by mutableStateOf(initIsStateMode)
    var statePartyName by mutableStateOf(
        existingParties.firstOrNull { it.role.equals("PETITIONER", ignoreCase = true) }
            ?.name?.takeIf { it.isNotBlank() && initIsStateMode } ?: "State"
    )

    val petitioners = mutableStateListOf<String>().apply {
        val fromParties = existingParties.filter { it.role.equals("PETITIONER", ignoreCase = true) }
            .map { it.name }.filter { it.isNotBlank() }
        when {
            initIsStateMode -> add("")
            fromParties.isNotEmpty() -> addAll(fromParties)
            existingCase != null && existingCase.caseTitle.contains(" vs ", ignoreCase = true) ->
                add(existingCase.caseTitle.substringBefore(" vs ").trim())
            existingCase != null && existingCase.caseTitle.isNotBlank() -> add(existingCase.caseTitle)
            else -> add("")
        }
    }

    val respondents = mutableStateListOf<String>().apply {
        val fromParties = existingParties.filter {
            it.role.equals("RESPONDENT", ignoreCase = true) ||
                it.role.equals("ACCUSED", ignoreCase = true)
        }.map { it.name }.filter { it.isNotBlank() }
        when {
            fromParties.isNotEmpty() -> addAll(fromParties)
            existingCase != null && existingCase.caseTitle.contains(" vs ", ignoreCase = true) ->
                add(existingCase.caseTitle.substringAfter(" vs ").trim())
            else -> add("")
        }
    }

    var selectedState by mutableStateOf(initStateName)
    var selectedDistrict by mutableStateOf(if (initDistrictIsCustom) IndiaCourtDirectory.OTHER_OPTION else rawDistrict)
    var customDistrict by mutableStateOf(if (initDistrictIsCustom) rawDistrict else "")
    var selectedCourt by mutableStateOf(if (initCourtIsCustom) IndiaCourtDirectory.OTHER_OPTION else rawCourt)
    var customCourt by mutableStateOf(if (initCourtIsCustom) rawCourt else "")
    var courtNumber by mutableStateOf(if (initBenchIsCustom) IndiaCourtDirectory.OTHER_OPTION else rawCourtNumber)
    var customCourtNumber by mutableStateOf(if (initBenchIsCustom) rawCourtNumber else "")
    var courtRoomExpanded by mutableStateOf(false)

    var policeCaseNumber by mutableStateOf(existingCase?.policeCaseNumber.orEmpty())
    var selectedCaseType by mutableStateOf(if (initTypeIsCustom) IndiaCourtDirectory.OTHER_OPTION else rawCaseType)
    var customCaseType by mutableStateOf(if (initTypeIsCustom) rawCaseType else "")
    var showCaseTypeDialog by mutableStateOf(false)
    var caseNumber by mutableStateOf(existingCase?.caseNumber.orEmpty())
    var selectedYear by mutableStateOf(
        existingCase?.caseYear?.takeIf { it.isNotBlank() }
            ?: AppDate.currentYear().coerceIn(2000, 2100).toString()
    )

    var primaryMobile by mutableStateOf(existingCase?.primaryMobile.orEmpty())
    var secondaryMobile by mutableStateOf(existingCase?.secondaryMobile.orEmpty())
    var judgeName by mutableStateOf(existingCase?.judgeName.orEmpty())
    var nextHearingDate by mutableStateOf(
        existingCase?.nextHearingDate?.takeIf { it.isNotBlank() }?.let { AppDate.formatIsoToDisplay(it) }
            ?: AppDate.today().plusDays(7).toDisplayString()
    )
    var stage by mutableStateOf(existingCase?.stage.orEmpty())
    var acts by mutableStateOf(existingCase?.acts.orEmpty())
    var tags by mutableStateOf(existingCase?.tags.orEmpty())
    var status by mutableStateOf(
        existingCase?.status?.let { runCatching { CaseStatus.valueOf(it) }.getOrNull() }
            ?: CaseStatus.PENDING
    )
    var selectedClientId by mutableStateOf(existingCase?.clientId)
    var validationError by mutableStateOf<String?>(null)
    var selectedPdfFolder by mutableStateOf(PdfScannerHelper.DEFAULT_FOLDERS.first())
    val attachedPdfs = mutableStateListOf<PendingPdfAttachment>()
    private var partiesHydrated: Boolean = existingParties.isNotEmpty()
    private var userModifiedParties: Boolean = false

    fun markPartiesModified() {
        userModifiedParties = true
    }

    fun hydratePartiesIfNeeded(parties: List<CasePartyEntity>) {
        if (partiesHydrated || userModifiedParties || parties.isEmpty()) return
        partiesHydrated = true
        val stateMode = parties.any { it.role.equals("ACCUSED", ignoreCase = true) } ||
            parties.firstOrNull { it.role.equals("PETITIONER", ignoreCase = true) }
                ?.name?.trim().equals("State", ignoreCase = true)
        isStateMode = stateMode
        val petNames = parties.filter { it.role.equals("PETITIONER", ignoreCase = true) }
            .map { it.name }.filter { it.isNotBlank() }
        val resNames = parties.filter {
            it.role.equals("RESPONDENT", ignoreCase = true) ||
                it.role.equals("ACCUSED", ignoreCase = true)
        }.map { it.name }.filter { it.isNotBlank() }

        if (stateMode) {
            statePartyName = petNames.firstOrNull() ?: "State"
        } else if (petNames.isNotEmpty()) {
            petitioners.clear()
            petitioners.addAll(petNames)
        }
        if (resNames.isNotEmpty()) {
            respondents.clear()
            respondents.addAll(resNames)
        }
    }

    val districtsForSelectedState: List<String>
        get() = if (selectedState.isBlank()) emptyList() else IndiaCourtDirectory.districtsForState(selectedState)

    val courtsForSelectedDistrict: List<String>
        get() = if (selectedDistrict.isBlank()) emptyList()
        else IndiaCourtDirectory.courtsForDistrict(selectedState, selectedDistrict)

    val resolvedDistrict: String
        get() = if (selectedDistrict == IndiaCourtDirectory.OTHER_OPTION) customDistrict.trim() else selectedDistrict

    val resolvedCourt: String
        get() = if (selectedCourt == IndiaCourtDirectory.OTHER_OPTION) customCourt.trim() else selectedCourt

    val courtroomOptions: List<String>
        get() = IndiaCourtDirectory.courtroomOptionsForCourt(resolvedCourt)

    val resolvedCourtNumber: String
        get() = if (courtroomOptions.isNotEmpty() && courtNumber == IndiaCourtDirectory.OTHER_OPTION) {
            customCourtNumber.trim()
        } else {
            courtNumber.trim()
        }

    val resolvedCaseType: String
        get() = if (selectedCaseType == IndiaCourtDirectory.OTHER_OPTION) customCaseType.trim() else selectedCaseType

    val titlePreview: String
        get() {
            val petSide = if (isStateMode) listOf(statePartyName.trim().ifBlank { "State" }) else petitioners
            return IndiaCourtDirectory.composeCaseTitle(petSide, respondents, fallback = "")
        }

    fun selectState(stateName: String) {
        if (selectedState != stateName) {
            selectedState = stateName
            selectedDistrict = ""
            customDistrict = ""
            selectedCourt = ""
            customCourt = ""
            courtNumber = ""
            customCourtNumber = ""
            courtRoomExpanded = false
        }
        validationError = null
    }

    fun selectDistrict(district: String) {
        if (selectedDistrict != district) {
            selectedDistrict = district
            customDistrict = ""
            selectedCourt = ""
            customCourt = ""
            courtNumber = ""
            customCourtNumber = ""
            courtRoomExpanded = false
        }
        validationError = null
    }

    fun selectCourt(court: String) {
        val changed = selectedCourt != court
        selectedCourt = court
        if (court != IndiaCourtDirectory.OTHER_OPTION) customCourt = ""
        if (changed) {
            courtNumber = ""
            customCourtNumber = ""
        }
        validationError = null
        courtRoomExpanded = IndiaCourtDirectory.courtroomOptionsForCourt(court).isNotEmpty()
    }

    fun validate(): Triple<List<String>, List<String>, String?> {
        val cleanPet = if (isStateMode) {
            listOf(statePartyName.trim().ifBlank { "State" })
        } else {
            petitioners.map { it.trim() }.filter { it.isNotBlank() }
        }
        val cleanRes = respondents.map { it.trim() }.filter { it.isNotBlank() }
        val error = when {
            isStateMode && cleanRes.isEmpty() -> "Please enter at least one Accused name."
            !isStateMode && cleanPet.isEmpty() && cleanRes.isEmpty() ->
                "Please enter at least one Petitioner or Respondent name."
            selectedState.isBlank() -> "Please select a State."
            resolvedDistrict.isBlank() -> "Please select or enter a District."
            resolvedCourt.isBlank() -> "Please select or enter a Court."
            resolvedCaseType.isBlank() -> "Please choose a Case Type."
            nextHearingDate.isNotBlank() && AppDate.parseFlexible(nextHearingDate.trim()) == null ->
                "Please enter Next Hearing Date in DD/MM/YYYY format."
            else -> null
        }
        return Triple(cleanPet, cleanRes, error)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCaseScreen(
    clients: List<ClientEntity>,
    existingCase: CaseEntity? = null,
    existingParties: List<CasePartyEntity> = emptyList(),
    onBack: () -> Unit,
    onSaveCase: (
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
        courtNumber: String,
        judgeName: String,
        nextHearingDate: String,
        stage: String,
        acts: String,
        tags: String,
        status: CaseStatus,
        clientId: String?,
        pendingPdfs: List<PendingPdfAttachment>,
        isStateMode: Boolean,
    ) -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val isEditing = existingCase != null
    val form = remember(existingCase?.id) { AddCaseFormHolder(existingCase, existingParties) }
    LaunchedEffect(existingParties) {
        form.hydratePartiesIfNeeded(existingParties)
    }

    val multiPdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (form.attachedPdfs.none { it.uri == uri }) {
                val (name, sizeBytes) = PdfScannerHelper.readDisplayInfo(context, uri)
                form.attachedPdfs.add(
                    PendingPdfAttachment(uri, name, sizeBytes, form.selectedPdfFolder)
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) strings.editCase else strings.addCase, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("add_case_back_btn")) {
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PartiesModeSection(
                isStateMode = form.isStateMode,
                onModeChange = { stateMode ->
                    form.markPartiesModified()
                    form.isStateMode = stateMode
                    if (stateMode && form.statePartyName.isBlank()) form.statePartyName = "State"
                },
                statePartyName = form.statePartyName,
                onStatePartyNameChange = { form.markPartiesModified(); form.statePartyName = it },
                petitioners = form.petitioners,
                onPetitionerChange = { idx, value -> form.markPartiesModified(); form.petitioners[idx] = value },
                onAddPetitioner = { form.markPartiesModified(); form.petitioners.add("") },
                onRemovePetitioner = { idx -> form.markPartiesModified(); form.petitioners.removeAt(idx) },
                respondents = form.respondents,
                onRespondentChange = { idx, value -> form.markPartiesModified(); form.respondents[idx] = value },
                onAddRespondent = { form.markPartiesModified(); form.respondents.add("") },
                onRemoveRespondent = { idx -> form.markPartiesModified(); form.respondents.removeAt(idx) },
                titlePreview = form.titlePreview,
            )

            CourtLocationSection(
                selectedState = form.selectedState,
                onSelectState = form::selectState,
                selectedDistrict = form.selectedDistrict,
                districtsForSelectedState = form.districtsForSelectedState,
                onSelectDistrict = form::selectDistrict,
                customDistrict = form.customDistrict,
                onCustomDistrictChange = { form.customDistrict = it },
                selectedCourt = form.selectedCourt,
                courtsForSelectedDistrict = form.courtsForSelectedDistrict,
                onSelectCourt = form::selectCourt,
                customCourt = form.customCourt,
                onCustomCourtChange = { form.customCourt = it },
                courtroomOptions = form.courtroomOptions,
                courtNumber = form.courtNumber,
                onCourtNumberChange = { option ->
                    form.courtNumber = option
                    if (option != IndiaCourtDirectory.OTHER_OPTION) form.customCourtNumber = ""
                },
                customCourtNumber = form.customCourtNumber,
                onCustomCourtNumberChange = { form.customCourtNumber = it },
                courtRoomExpanded = form.courtRoomExpanded,
                onCourtRoomExpandedChange = { form.courtRoomExpanded = it },
            )

            CaseRegistrationSection(
                policeCaseNumber = form.policeCaseNumber,
                onPoliceCaseNumberChange = { form.policeCaseNumber = it },
                selectedCaseType = form.selectedCaseType,
                onOpenCaseTypeDialog = { form.showCaseTypeDialog = true },
                customCaseType = form.customCaseType,
                onCustomCaseTypeChange = { form.customCaseType = it },
                caseNumber = form.caseNumber,
                onCaseNumberChange = { form.caseNumber = it },
                selectedYear = form.selectedYear,
                onSelectYear = { form.selectedYear = it },
            )

            ContactNumbersSection(
                primaryMobile = form.primaryMobile,
                onPrimaryMobileChange = { form.primaryMobile = it },
                secondaryMobile = form.secondaryMobile,
                onSecondaryMobileChange = { form.secondaryMobile = it },
            )

            HearingDetailsSection(
                status = form.status,
                onStatusChange = { form.status = it },
                showInlineCourtNumber = form.courtroomOptions.isEmpty(),
                courtNumber = form.courtNumber,
                onCourtNumberChange = { form.courtNumber = it },
                judgeName = form.judgeName,
                onJudgeNameChange = { form.judgeName = it },
                nextHearingDate = form.nextHearingDate,
                onNextHearingDateChange = { form.nextHearingDate = it },
                stage = form.stage,
                onStageChange = { form.stage = it },
                acts = form.acts,
                onActsChange = { form.acts = it },
                tags = form.tags,
                onTagsChange = { form.tags = it },
                clients = clients,
                selectedClientId = form.selectedClientId,
                onSelectClientId = { form.selectedClientId = it },
            )

            PdfAttachmentsSection(
                selectedPdfFolder = form.selectedPdfFolder,
                onSelectPdfFolder = { form.selectedPdfFolder = it },
                attachedPdfs = form.attachedPdfs,
                onRemovePdf = { idx -> form.attachedPdfs.removeAt(idx) },
                onPickPdfs = { multiPdfPicker.launch(arrayOf("application/pdf")) },
            )

            form.validationError?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            Button(
                onClick = {
                    val (cleanPet, cleanRes, error) = form.validate()
                    form.validationError = error
                    if (error == null) {
                        onSaveCase(
                            cleanPet, cleanRes, form.selectedState, form.resolvedDistrict,
                            form.resolvedCourt, form.policeCaseNumber.trim(), form.resolvedCaseType,
                            form.caseNumber.trim(), form.selectedYear, form.primaryMobile.trim(),
                            form.secondaryMobile.trim(), form.resolvedCourtNumber, form.judgeName.trim(),
                            AppDate.parseDisplayToIso(form.nextHearingDate.trim()).orEmpty(), form.stage.trim(), form.acts.trim(),
                            form.tags.trim(), form.status, form.selectedClientId,
                            form.attachedPdfs.toList(), form.isStateMode,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_case_button"),
            ) {
                Text(
                    if (isEditing) strings.updateCase else strings.saveCaseLocally,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (form.showCaseTypeDialog) {
        CaseTypePickerDialog(
            selectedType = form.selectedCaseType,
            onDismiss = { form.showCaseTypeDialog = false },
            onSelect = { type ->
                form.selectedCaseType = type
                if (type != IndiaCourtDirectory.OTHER_OPTION) form.customCaseType = ""
                form.validationError = null
                form.showCaseTypeDialog = false
            },
        )
    }
}
