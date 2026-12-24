package com.example.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.core.util.AppDate
import com.example.data.local.entity.CaseEntity
import com.example.domain.IndiaCourtDirectory

private val TIME_SLOT_OPTIONS = listOf(
    10 * 60 + 30 to "10:30 AM",
    11 * 60 + 30 to "11:30 AM",
    14 * 60 to "2:00 PM",
    15 * 60 + 30 to "3:30 PM",
)

private val HEARING_PURPOSE_CHIPS = listOf(
    "Evidence",
    "Arguments",
    "Orders",
    "Bail Hearing",
    "Appearance",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNextHearingDialog(
    caseEntity: CaseEntity,
    onDismiss: () -> Unit,
    onConfirm: (
        nextDate: String,
        startTimeMinutes: Int,
        courtName: String,
        courtNumber: String,
        judgeName: String,
        purpose: String,
        businessRecorded: String,
    ) -> Unit,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val today = remember { AppDate.today() }

    var nextDate by remember {
        mutableStateOf(
            (AppDate.parseFlexible(caseEntity.nextHearingDate)?.let { currentNext ->
                if (currentNext > today) currentNext.plusDays(14) else today.plusDays(7)
            } ?: today.plusDays(7)).toDisplayString()
        )
    }
    var selectedTimeMins by remember { mutableIntStateOf(10 * 60 + 30) }
    var purpose by remember { mutableStateOf(caseEntity.stage) }
    var businessRecorded by remember { mutableStateOf("") }
    val courtroomOptions = remember(caseEntity.courtName) {
        IndiaCourtDirectory.courtroomOptionsForCourt(caseEntity.courtName)
    }
    val initialIsCustomRoom = courtroomOptions.isNotEmpty() &&
        caseEntity.courtNumber.isNotBlank() &&
        !courtroomOptions.contains(caseEntity.courtNumber)
    var courtRoom by remember {
        mutableStateOf(if (initialIsCustomRoom) IndiaCourtDirectory.OTHER_OPTION else caseEntity.courtNumber)
    }
    var customCourtRoom by remember {
        mutableStateOf(if (initialIsCustomRoom) caseEntity.courtNumber else "")
    }
    var courtRoomExpanded by remember { mutableStateOf(false) }
    var judgeName by remember { mutableStateOf(caseEntity.judgeName) }
    val resolvedCourtRoom = if (courtroomOptions.isNotEmpty() && courtRoom == IndiaCourtDirectory.OTHER_OPTION) {
        customCourtRoom.trim()
    } else {
        courtRoom.trim()
    }

    val parsedNextDate = remember(nextDate) {
        AppDate.parseFlexible(nextDate.trim())
    }
    val isDateValid = parsedNextDate != null

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.EventRepeat, contentDescription = null) },
        title = { Text(strings.addNextHearingDate) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (caseEntity.nextHearingDate.isNotBlank()) {
                    Text(
                        text = "Current date: ${AppDate.formatIsoToDisplay(caseEntity.nextHearingDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                OutlinedTextField(
                    value = nextDate,
                    onValueChange = { nextDate = it },
                    label = { Text(strings.nextHearingDateLabel) },
                    placeholder = { Text("DD/MM/YYYY") },
                    singleLine = true,
                    isError = nextDate.isNotBlank() && !isDateValid,
                    supportingText = if (nextDate.isNotBlank() && !isDateValid) {
                        { Text("Use DD/MM/YYYY format") }
                    } else null,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val seed = parsedNextDate ?: today
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        AppDate.of(year, month + 1, day)?.let { picked ->
                                            nextDate = picked.toDisplayString()
                                        }
                                    },
                                    seed.year,
                                    seed.month - 1,
                                    seed.dayOfMonth,
                                ).show()
                            },
                            modifier = Modifier.testTag("next_hearing_date_picker_btn"),
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = "Pick next hearing date")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("next_hearing_date_input"),
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val quickDates = listOf(
                        "Today" to today,
                        "+7d" to today.plusDays(7),
                        "+14d" to today.plusDays(14),
                        "+1m" to today.plusMonths(1),
                    )
                    items(quickDates) { (label, date) ->
                        FilterChip(
                            selected = parsedNextDate == date,
                            onClick = { nextDate = date.toDisplayString() },
                            label = { Text(label) },
                        )
                    }
                }

                Text(
                    text = "Hearing Time",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TIME_SLOT_OPTIONS) { (mins, label) ->
                        FilterChip(
                            selected = selectedTimeMins == mins,
                            onClick = { selectedTimeMins = mins },
                            label = { Text(label) },
                        )
                    }
                }

                OutlinedTextField(
                    value = purpose,
                    onValueChange = { purpose = it },
                    label = { Text(strings.stageLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("next_hearing_purpose_input"),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(HEARING_PURPOSE_CHIPS) { chip ->
                        FilterChip(
                            selected = purpose.equals(chip, ignoreCase = true),
                            onClick = { purpose = chip },
                            label = { Text(chip) },
                        )
                    }
                }

                OutlinedTextField(
                    value = businessRecorded,
                    onValueChange = { businessRecorded = it },
                    label = { Text(strings.hearingHistoryNoteLabel) },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("next_hearing_note_input"),
                )

                if (courtroomOptions.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = courtRoomExpanded,
                        onExpandedChange = { courtRoomExpanded = !courtRoomExpanded },
                    ) {
                        OutlinedTextField(
                            value = courtRoom,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.courtNoLabel) },
                            placeholder = { Text("Select Courtroom / Bench") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = courtRoomExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("dialog_court_room_dropdown"),
                        )
                        ExposedDropdownMenu(
                            expanded = courtRoomExpanded,
                            onDismissRequest = { courtRoomExpanded = false },
                        ) {
                            courtroomOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        courtRoom = option
                                        if (option != IndiaCourtDirectory.OTHER_OPTION) customCourtRoom = ""
                                        courtRoomExpanded = false
                                    },
                                )
                            }
                        }
                    }
                    if (courtRoom == IndiaCourtDirectory.OTHER_OPTION) {
                        OutlinedTextField(
                            value = customCourtRoom,
                            onValueChange = { customCourtRoom = it },
                            label = { Text("Enter Courtroom / Bench Manually") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    OutlinedTextField(
                        value = judgeName,
                        onValueChange = { judgeName = it },
                        label = { Text("Judge") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = courtRoom,
                            onValueChange = { courtRoom = it },
                            label = { Text(strings.courtNoLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = judgeName,
                            onValueChange = { judgeName = it },
                            label = { Text("Judge") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val iso = parsedNextDate?.toIsoString() ?: return@Button
                    onConfirm(
                        iso,
                        selectedTimeMins,
                        caseEntity.courtName,
                        resolvedCourtRoom,
                        judgeName.trim(),
                        purpose.trim().ifBlank { "Hearing" },
                        businessRecorded.trim(),
                    )
                },
                enabled = isDateValid,
                modifier = Modifier.height(48.dp).testTag("confirm_next_hearing_btn"),
            ) {
                Icon(Icons.Filled.EventRepeat, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text(strings.cancel)
            }
        },
    )
}
