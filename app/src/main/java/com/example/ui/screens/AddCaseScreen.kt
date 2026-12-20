package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCaseScreen(
    clients: List<ClientEntity>,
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
    ) -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    // Dynamic petitioner & respondent lists
    val petitioners = remember { mutableStateListOf("") }
    val respondents = remember { mutableStateListOf("") }

    // Cascading State -> District -> Court
    var selectedState by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("") }
    var customDistrict by remember { mutableStateOf("") }
    var selectedCourt by remember { mutableStateOf("") }
    var customCourt by remember { mutableStateOf("") }

    var stateExpanded by remember { mutableStateOf(false) }
    var districtExpanded by remember { mutableStateOf(false) }
    var courtExpanded by remember { mutableStateOf(false) }

    // Police Case No., Case Type, Case Number, Year (2000-2050)
    var policeCaseNumber by remember { mutableStateOf("") }
    var selectedCaseType by remember { mutableStateOf("") }
    var customCaseType by remember { mutableStateOf("") }
    var showCaseTypeDialog by remember { mutableStateOf(false) }
    var caseNumber by remember { mutableStateOf("") }
    val defaultYear = remember {
        LocalDate.now().year.coerceIn(2000, 2050).toString()
    }
    var selectedYear by remember { mutableStateOf(defaultYear) }
    var yearExpanded by remember { mutableStateOf(false) }

    // Permanent & Secondary Mobile Numbers
    var primaryMobile by remember { mutableStateOf("") }
    var secondaryMobile by remember { mutableStateOf("") }

    // Optional hearing & chamber fields
    var courtNumber by remember { mutableStateOf("") }
    var judgeName by remember { mutableStateOf("") }
    var nextHearingDate by remember { mutableStateOf(LocalDate.now().plusDays(7).toString()) }
    var stage by remember { mutableStateOf("") }
    var acts by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(CaseStatus.PENDING) }
    var selectedClientId by remember { mutableStateOf<String?>(null) }
    var clientExpanded by remember { mutableStateOf(false) }

    var validationError by remember { mutableStateOf<String?>(null) }

    // Multiple case-wise PDF attachments
    var selectedPdfFolder by remember { mutableStateOf(PdfScannerHelper.DEFAULT_FOLDERS.first()) }
    val attachedPdfs = remember { mutableStateListOf<PendingPdfAttachment>() }

    val multiPdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            if (attachedPdfs.none { it.uri == uri }) {
                val (name, sizeBytes) = PdfScannerHelper.readDisplayInfo(context, uri)
                attachedPdfs.add(
                    PendingPdfAttachment(
                        uri = uri,
                        displayName = name,
                        sizeBytes = sizeBytes,
                        folderName = selectedPdfFolder,
                    )
                )
            }
        }
    }

    val districtsForSelectedState = remember(selectedState) {
        if (selectedState.isBlank()) emptyList() else IndiaCourtDirectory.districtsForState(selectedState)
    }
    val courtsForSelectedDistrict = remember(selectedState, selectedDistrict) {
        if (selectedDistrict.isBlank()) emptyList()
        else IndiaCourtDirectory.courtsForDistrict(selectedState, selectedDistrict)
    }

    val resolvedDistrict = if (selectedDistrict == IndiaCourtDirectory.OTHER_OPTION) customDistrict.trim() else selectedDistrict
    val resolvedCourt = if (selectedCourt == IndiaCourtDirectory.OTHER_OPTION) customCourt.trim() else selectedCourt
    val resolvedCaseType = if (selectedCaseType == IndiaCourtDirectory.OTHER_OPTION) customCaseType.trim() else selectedCaseType

    val titlePreview = remember(petitioners.toList(), respondents.toList()) {
        IndiaCourtDirectory.composeCaseTitle(petitioners, respondents, fallback = "")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.addCase, fontWeight = FontWeight.Bold) },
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
            // SECTION 1: Petitioners & Respondents
            FormSectionCard(
                icon = Icons.Filled.Groups,
                title = strings.partiesSectionTitle,
            ) {
                if (titlePreview.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = titlePreview,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                Text(
                    text = strings.petitionerSectionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )

                petitioners.forEachIndexed { index, value ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = value,
                            onValueChange = { petitioners[index] = it },
                            label = {
                                Text(
                                    if (petitioners.size == 1) strings.petitionerNameLabel
                                    else "${strings.petitionerNameLabel} ${index + 1}"
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("petitioner_input_$index"),
                        )
                        if (petitioners.size > 1) {
                            IconButton(
                                onClick = { petitioners.removeAt(index) },
                                modifier = Modifier.testTag("remove_petitioner_$index"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove Petitioner ${index + 1}",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { petitioners.add("") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_petitioner_btn"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addPetitioner)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = strings.respondentSectionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold,
                )

                respondents.forEachIndexed { index, value ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = value,
                            onValueChange = { respondents[index] = it },
                            label = {
                                Text(
                                    if (respondents.size == 1) strings.respondentNameLabel
                                    else "${strings.respondentNameLabel} ${index + 1}"
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("respondent_input_$index"),
                        )
                        if (respondents.size > 1) {
                            IconButton(
                                onClick = { respondents.removeAt(index) },
                                modifier = Modifier.testTag("remove_respondent_$index"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove Respondent ${index + 1}",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { respondents.add("") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_respondent_btn"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addRespondent)
                }
            }

            // SECTION 2: State -> District -> Court Cascading Dropdowns
            FormSectionCard(
                icon = Icons.Filled.AccountBalance,
                title = strings.courtLocationSectionTitle,
            ) {
                // State Dropdown
                ExposedDropdownMenuBox(
                    expanded = stateExpanded,
                    onExpandedChange = { stateExpanded = !stateExpanded },
                ) {
                    OutlinedTextField(
                        value = selectedState,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.selectStateLabel) },
                        placeholder = { Text(strings.chooseStateHint) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("state_dropdown"),
                    )
                    ExposedDropdownMenu(
                        expanded = stateExpanded,
                        onDismissRequest = { stateExpanded = false },
                        modifier = Modifier.heightIn(max = 320.dp),
                    ) {
                        IndiaCourtDirectory.states.forEach { stateName ->
                            DropdownMenuItem(
                                text = { Text(stateName) },
                                onClick = {
                                    if (selectedState != stateName) {
                                        selectedState = stateName
                                        selectedDistrict = ""
                                        customDistrict = ""
                                        selectedCourt = ""
                                        customCourt = ""
                                    }
                                    stateExpanded = false
                                    validationError = null
                                },
                            )
                        }
                    }
                }

                // State-wise District Dropdown
                ExposedDropdownMenuBox(
                    expanded = districtExpanded,
                    onExpandedChange = {
                        if (selectedState.isNotBlank()) districtExpanded = !districtExpanded
                    },
                ) {
                    OutlinedTextField(
                        value = selectedDistrict,
                        onValueChange = {},
                        readOnly = true,
                        enabled = selectedState.isNotBlank(),
                        label = { Text(strings.selectDistrictLabel) },
                        placeholder = {
                            Text(
                                if (selectedState.isBlank()) strings.selectStateFirstHint
                                else strings.chooseDistrictHint
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("district_dropdown"),
                    )
                    ExposedDropdownMenu(
                        expanded = districtExpanded,
                        onDismissRequest = { districtExpanded = false },
                        modifier = Modifier.heightIn(max = 320.dp),
                    ) {
                        districtsForSelectedState.forEach { district ->
                            DropdownMenuItem(
                                text = { Text(district) },
                                onClick = {
                                    if (selectedDistrict != district) {
                                        selectedDistrict = district
                                        customDistrict = ""
                                        selectedCourt = ""
                                        customCourt = ""
                                    }
                                    districtExpanded = false
                                    validationError = null
                                },
                            )
                        }
                    }
                }

                if (selectedDistrict == IndiaCourtDirectory.OTHER_OPTION) {
                    OutlinedTextField(
                        value = customDistrict,
                        onValueChange = { customDistrict = it },
                        label = { Text("Enter District Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_district_input"),
                    )
                }

                // District-wise Court Dropdown
                ExposedDropdownMenuBox(
                    expanded = courtExpanded,
                    onExpandedChange = {
                        if (selectedDistrict.isNotBlank()) courtExpanded = !courtExpanded
                    },
                ) {
                    OutlinedTextField(
                        value = selectedCourt,
                        onValueChange = {},
                        readOnly = true,
                        enabled = selectedDistrict.isNotBlank(),
                        label = { Text(strings.selectCourtLabel) },
                        placeholder = {
                            Text(
                                if (selectedDistrict.isBlank()) strings.selectDistrictFirstHint
                                else strings.chooseCourtHint
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courtExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("court_dropdown"),
                    )
                    ExposedDropdownMenu(
                        expanded = courtExpanded,
                        onDismissRequest = { courtExpanded = false },
                        modifier = Modifier.heightIn(max = 320.dp),
                    ) {
                        courtsForSelectedDistrict.forEach { court ->
                            DropdownMenuItem(
                                text = { Text(court) },
                                onClick = {
                                    selectedCourt = court
                                    if (court != IndiaCourtDirectory.OTHER_OPTION) customCourt = ""
                                    courtExpanded = false
                                    validationError = null
                                },
                            )
                        }
                    }
                }

                if (selectedCourt == IndiaCourtDirectory.OTHER_OPTION) {
                    OutlinedTextField(
                        value = customCourt,
                        onValueChange = { customCourt = it },
                        label = { Text("Enter Court Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_court_input"),
                    )
                }
            }

            // SECTION 3: Police Case No., Case Type, Case Number, Year (2000-2050)
            FormSectionCard(
                icon = Icons.Filled.Gavel,
                title = strings.caseRegistrationSectionTitle,
            ) {
                OutlinedTextField(
                    value = policeCaseNumber,
                    onValueChange = { policeCaseNumber = it },
                    label = { Text(strings.policeCaseNumberLabel) },
                    placeholder = { Text("e.g. PS Case 145/2025 or FIR No.") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("police_case_number_input"),
                )

                // Searchable Case Type Selector (styled as dropdown)
                androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCaseType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.caseTypeDropdownLabel) },
                        placeholder = { Text(strings.chooseCaseTypeHint) },
                        trailingIcon = {
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose case type")
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showCaseTypeDialog = true }
                            .testTag("case_type_dropdown"),
                    )
                }

                if (selectedCaseType == IndiaCourtDirectory.OTHER_OPTION) {
                    OutlinedTextField(
                        value = customCaseType,
                        onValueChange = { customCaseType = it },
                        label = { Text("Enter Custom Case Type") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_case_type_input"),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = caseNumber,
                        onValueChange = { caseNumber = it },
                        label = { Text(strings.caseNumberLabel) },
                        placeholder = { Text("e.g. 1245") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f).testTag("case_number_input"),
                    )

                    ExposedDropdownMenuBox(
                        expanded = yearExpanded,
                        onExpandedChange = { yearExpanded = !yearExpanded },
                        modifier = Modifier.weight(0.9f),
                    ) {
                        OutlinedTextField(
                            value = selectedYear,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.caseYearLabel) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("case_year_dropdown"),
                        )
                        ExposedDropdownMenu(
                            expanded = yearExpanded,
                            onDismissRequest = { yearExpanded = false },
                            modifier = Modifier.heightIn(max = 280.dp),
                        ) {
                            IndiaCourtDirectory.years.forEach { yr ->
                                DropdownMenuItem(
                                    text = { Text(yr) },
                                    onClick = {
                                        selectedYear = yr
                                        yearExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // SECTION 4: Permanent & Secondary Mobile Numbers
            FormSectionCard(
                icon = Icons.Filled.Phone,
                title = strings.contactNumbersSectionTitle,
            ) {
                OutlinedTextField(
                    value = primaryMobile,
                    onValueChange = { input ->
                        primaryMobile = input.filter { it.isDigit() || it == '+' || it == ' ' }.take(16)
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
                        secondaryMobile = input.filter { it.isDigit() || it == '+' || it == ' ' }.take(16)
                    },
                    label = { Text(strings.secondaryMobileLabel) },
                    placeholder = { Text("Alternate mobile (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("secondary_mobile_input"),
                )
            }

            // SECTION 5: Optional Hearing & Case Diary Details
            FormSectionCard(
                icon = Icons.Filled.Gavel,
                title = "Hearing & Diary Details (Optional)",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CaseStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.label) },
                        )
                    }
                }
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
                            onClick = { selectedClientId = null; clientExpanded = false },
                        )
                        clients.forEach { client ->
                            DropdownMenuItem(
                                text = { Text("${client.fullName} (${client.phone})") },
                                onClick = { selectedClientId = client.id; clientExpanded = false },
                            )
                        }
                    }
                }
            }

            // SECTION 6: Multiple Case-wise PDF Attachments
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
                            onClick = { selectedPdfFolder = folder },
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
                                    onClick = { attachedPdfs.removeAt(index) },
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
                    onClick = { multiPdfPicker.launch(arrayOf("application/pdf")) },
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

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            Button(
                onClick = {
                    val cleanPet = petitioners.map { it.trim() }.filter { it.isNotBlank() }
                    val cleanRes = respondents.map { it.trim() }.filter { it.isNotBlank() }
                    when {
                        cleanPet.isEmpty() && cleanRes.isEmpty() -> {
                            validationError = "Please enter at least one Petitioner or Respondent name."
                        }
                        selectedState.isBlank() -> {
                            validationError = "Please select a State."
                        }
                        resolvedDistrict.isBlank() -> {
                            validationError = "Please select or enter a District."
                        }
                        resolvedCourt.isBlank() -> {
                            validationError = "Please select or enter a Court."
                        }
                        resolvedCaseType.isBlank() -> {
                            validationError = "Please choose a Case Type."
                        }
                        else -> {
                            validationError = null
                            onSaveCase(
                                cleanPet,
                                cleanRes,
                                selectedState,
                                resolvedDistrict,
                                resolvedCourt,
                                policeCaseNumber.trim(),
                                resolvedCaseType,
                                caseNumber.trim(),
                                selectedYear,
                                primaryMobile.trim(),
                                secondaryMobile.trim(),
                                courtNumber.trim(),
                                judgeName.trim(),
                                nextHearingDate.trim(),
                                stage.trim(),
                                acts.trim(),
                                tags.trim(),
                                status,
                                selectedClientId,
                                attachedPdfs.toList(),
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_case_button"),
            ) {
                Text(strings.saveCaseLocally, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showCaseTypeDialog) {
        CaseTypePickerDialog(
            selectedType = selectedCaseType,
            onDismiss = { showCaseTypeDialog = false },
            onSelect = { type ->
                selectedCaseType = type
                if (type != IndiaCourtDirectory.OTHER_OPTION) customCaseType = ""
                validationError = null
                showCaseTypeDialog = false
            },
        )
    }
}

@Composable
private fun FormSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            content()
        }
    }
}

@Composable
private fun CaseTypePickerDialog(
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
