package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.domain.IndiaCourtDirectory

@Composable
internal fun FormSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable ColumnScope.() -> Unit,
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
internal fun PartiesModeSection(
    isStateMode: Boolean,
    onModeChange: (Boolean) -> Unit,
    statePartyName: String,
    onStatePartyNameChange: (String) -> Unit,
    petitioners: List<String>,
    onPetitionerChange: (Int, String) -> Unit,
    onAddPetitioner: () -> Unit,
    onRemovePetitioner: (Int) -> Unit,
    respondents: List<String>,
    onRespondentChange: (Int, String) -> Unit,
    onAddRespondent: () -> Unit,
    onRemoveRespondent: (Int) -> Unit,
    titlePreview: String,
) {
    val strings = LocalAppStrings.current
    FormSectionCard(
        icon = Icons.Filled.Groups,
        title = if (isStateMode) "${strings.caseModeState} & ${strings.accusedSectionLabel}" else strings.partiesSectionTitle,
    ) {
        Text(
            text = strings.caseModeLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilterChip(
                selected = !isStateMode,
                onClick = { onModeChange(false) },
                label = { Text(strings.caseModePetitioner) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("case_mode_petitioner"),
            )
            FilterChip(
                selected = isStateMode,
                onClick = { onModeChange(true) },
                label = { Text(strings.caseModeState) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("case_mode_state"),
            )
        }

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

        if (isStateMode) {
            Text(
                text = strings.statePartySectionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            OutlinedTextField(
                value = statePartyName,
                onValueChange = onStatePartyNameChange,
                label = { Text(strings.caseModeState) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("state_party_input"),
            )
        } else {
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
                        onValueChange = { onPetitionerChange(index, it) },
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
                            onClick = { onRemovePetitioner(index) },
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
                onClick = onAddPetitioner,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("add_petitioner_btn"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.addPetitioner)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        Text(
            text = if (isStateMode) strings.accusedSectionLabel else strings.respondentSectionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold,
        )
        val opposingFieldLabel = if (isStateMode) strings.accusedNameLabel else strings.respondentNameLabel
        val opposingRemoveLabel = if (isStateMode) "Remove Accused" else "Remove Respondent"

        respondents.forEachIndexed { index, value ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { onRespondentChange(index, it) },
                    label = {
                        Text(
                            if (respondents.size == 1) opposingFieldLabel
                            else "$opposingFieldLabel ${index + 1}"
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("respondent_input_$index"),
                )
                if (respondents.size > 1) {
                    IconButton(
                        onClick = { onRemoveRespondent(index) },
                        modifier = Modifier.testTag("remove_respondent_$index"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "$opposingRemoveLabel ${index + 1}",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
        OutlinedButton(
            onClick = onAddRespondent,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("add_respondent_btn"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isStateMode) strings.addAccused else strings.addRespondent)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CourtLocationSection(
    selectedState: String,
    onSelectState: (String) -> Unit,
    selectedDistrict: String,
    districtsForSelectedState: List<String>,
    onSelectDistrict: (String) -> Unit,
    customDistrict: String,
    onCustomDistrictChange: (String) -> Unit,
    selectedCourt: String,
    courtsForSelectedDistrict: List<String>,
    onSelectCourt: (String) -> Unit,
    customCourt: String,
    onCustomCourtChange: (String) -> Unit,
    courtroomOptions: List<String>,
    courtNumber: String,
    onCourtNumberChange: (String) -> Unit,
    customCourtNumber: String,
    onCustomCourtNumberChange: (String) -> Unit,
    courtRoomExpanded: Boolean,
    onCourtRoomExpandedChange: (Boolean) -> Unit,
) {
    val strings = LocalAppStrings.current
    var stateExpanded by remember { mutableStateOf(false) }
    var districtExpanded by remember { mutableStateOf(false) }
    var courtExpanded by remember { mutableStateOf(false) }

    FormSectionCard(
        icon = Icons.Filled.AccountBalance,
        title = strings.courtLocationSectionTitle,
    ) {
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
                            onSelectState(stateName)
                            stateExpanded = false
                        },
                    )
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = districtExpanded,
            onExpandedChange = { if (selectedState.isNotBlank()) districtExpanded = !districtExpanded },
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
                            onSelectDistrict(district)
                            districtExpanded = false
                        },
                    )
                }
            }
        }

        if (selectedDistrict == IndiaCourtDirectory.OTHER_OPTION) {
            OutlinedTextField(
                value = customDistrict,
                onValueChange = onCustomDistrictChange,
                label = { Text("Enter District Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_district_input"),
            )
        }

        ExposedDropdownMenuBox(
            expanded = courtExpanded,
            onExpandedChange = { if (selectedDistrict.isNotBlank()) courtExpanded = !courtExpanded },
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
                            onSelectCourt(court)
                            courtExpanded = false
                        },
                    )
                }
            }
        }

        if (selectedCourt == IndiaCourtDirectory.OTHER_OPTION) {
            OutlinedTextField(
                value = customCourt,
                onValueChange = onCustomCourtChange,
                label = { Text("Enter Court Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_court_input"),
            )
        }

        if (courtroomOptions.isNotEmpty()) {
            ExposedDropdownMenuBox(
                expanded = courtRoomExpanded,
                onExpandedChange = { onCourtRoomExpandedChange(!courtRoomExpanded) },
            ) {
                OutlinedTextField(
                    value = courtNumber,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(strings.courtNoLabel) },
                    placeholder = { Text("Select Courtroom / Bench") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courtRoomExpanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                        .testTag("court_room_dropdown"),
                )
                ExposedDropdownMenu(
                    expanded = courtRoomExpanded,
                    onDismissRequest = { onCourtRoomExpandedChange(false) },
                    modifier = Modifier.heightIn(max = 320.dp),
                ) {
                    courtroomOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onCourtNumberChange(option)
                                onCourtRoomExpandedChange(false)
                            },
                        )
                    }
                }
            }

            if (courtNumber == IndiaCourtDirectory.OTHER_OPTION) {
                OutlinedTextField(
                    value = customCourtNumber,
                    onValueChange = onCustomCourtNumberChange,
                    label = { Text("Enter Courtroom / Bench Manually") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_court_number_input"),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CaseRegistrationSection(
    policeCaseNumber: String,
    onPoliceCaseNumberChange: (String) -> Unit,
    selectedCaseType: String,
    onOpenCaseTypeDialog: () -> Unit,
    customCaseType: String,
    onCustomCaseTypeChange: (String) -> Unit,
    caseNumber: String,
    onCaseNumberChange: (String) -> Unit,
    selectedYear: String,
    onSelectYear: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var yearExpanded by remember { mutableStateOf(false) }

    FormSectionCard(
        icon = Icons.Filled.Gavel,
        title = strings.caseRegistrationSectionTitle,
    ) {
        OutlinedTextField(
            value = policeCaseNumber,
            onValueChange = onPoliceCaseNumberChange,
            label = { Text(strings.policeCaseNumberLabel) },
            placeholder = { Text("e.g. PS Case 145/2025 or FIR No.") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("police_case_number_input"),
        )

        Box(modifier = Modifier.fillMaxWidth()) {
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
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(onClick = onOpenCaseTypeDialog)
                    .testTag("case_type_dropdown"),
            )
        }

        if (selectedCaseType == IndiaCourtDirectory.OTHER_OPTION) {
            OutlinedTextField(
                value = customCaseType,
                onValueChange = onCustomCaseTypeChange,
                label = { Text("Enter Custom Case Type") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("custom_case_type_input"),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = caseNumber,
                onValueChange = onCaseNumberChange,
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
                                onSelectYear(yr)
                                yearExpanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}
