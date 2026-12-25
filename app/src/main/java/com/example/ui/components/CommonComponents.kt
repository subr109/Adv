package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.local.entity.CaseStatus
import com.example.data.local.entity.NotificationChannelType
import com.example.data.local.entity.ReminderOffsetType
import com.example.domain.ClashDetector
import com.example.domain.HearingClash
import com.example.ui.theme.ClashAlertBg
import com.example.ui.theme.ClashAlertFg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusArchivedBg
import com.example.ui.theme.StatusArchivedFg
import com.example.ui.theme.StatusDisposedBg
import com.example.ui.theme.StatusDisposedFg
import com.example.core.util.AppDate
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingFg

@Composable
fun CaseStatusBadge(statusName: String, modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val (bg, fg, label) = when (runCatching { CaseStatus.valueOf(statusName) }.getOrNull()) {
        CaseStatus.DISPOSED -> Triple(StatusDisposedBg, StatusDisposedFg, strings.filterDisposed)
        CaseStatus.ARCHIVED -> Triple(StatusArchivedBg, StatusArchivedFg, strings.filterArchived)
        else -> Triple(StatusPendingBg, StatusPendingFg, strings.filterPending)
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun CnrMonospaceChip(cnr: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        Text(
            text = cnr,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ClashAlertCard(clashes: List<HearingClash>, onClick: () -> Unit = {}) {
    if (clashes.isEmpty()) return
    val strings = LocalAppStrings.current
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clash_alert_banner"),
        colors = CardDefaults.cardColors(containerColor = ClashAlertBg),
        border = BorderStroke(1.dp, ClashAlertFg.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = strings.clashWarningsTitle,
                tint = ClashAlertFg,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${strings.clashWarningsTitle} (${clashes.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = ClashAlertFg,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                val first = clashes.first()
                Text(
                    text = "${first.date}: ${first.first.courtName} (${ClashDetector.formatMinutesAsTime(first.first.startTimeMinutes)}) ↔ ${first.second.courtName} (${ClashDetector.formatMinutesAsTime(first.second.startTimeMinutes)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = ClashAlertFg,
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun EmptyStateCard(icon: ImageVector, message: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AddNoteDialog(
    initialTitle: String = "",
    onDismiss: () -> Unit,
    onSave: (title: String, content: String, isPinned: Boolean) -> Unit,
) {
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf(initialTitle) }
    var content by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addNoteTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Note Heading") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("note_title_input"),
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Observations / Arguments / Client Instruction") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("note_content_input"),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPinned, onCheckedChange = { isPinned = it })
                    Text("Pin note to top", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (content.isNotBlank()) onSave(title, content, isPinned) },
                enabled = content.isNotBlank(),
                modifier = Modifier.testTag("save_note_button"),
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
fun AddAppointmentDialog(
    defaultDate: String = AppDate.today().toIsoString(),
    onDismiss: () -> Unit,
    onSave: (title: String, date: String, startMinutes: Int, location: String, notes: String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(AppDate.formatIsoToDisplay(defaultDate)) }
    var hour by remember { mutableIntStateOf(16) }
    var location by remember { mutableStateOf("Chamber Conference") }
    var notes by remember { mutableStateOf("") }
    val parsedDate = remember(date) { AppDate.parseFlexible(date.trim()) }
    val isDateValid = parsedDate != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.personalAppointment) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Appointment Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("appointment_title_input"),
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (DD/MM/YYYY)") },
                    placeholder = { Text("DD/MM/YYYY") },
                    singleLine = true,
                    isError = date.isNotBlank() && !isDateValid,
                    supportingText = if (date.isNotBlank() && !isDateValid) {
                        { Text("Use DD/MM/YYYY format") }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10 to "10 AM", 14 to "2 PM", 16 to "4 PM", 18 to "6 PM").forEach { (h, lbl) ->
                        FilterChip(
                            selected = hour == h,
                            onClick = { hour = h },
                            label = { Text(lbl) },
                        )
                    }
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Chamber / Court Location") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Agenda") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() && parsedDate != null) onSave(title.trim(), parsedDate.toIsoString(), hour * 60, location.trim(), notes.trim()) },
                enabled = title.isNotBlank() && isDateValid,
                modifier = Modifier.testTag("save_appointment_button"),
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
fun ReminderConfigDialog(
    defaultChannel: NotificationChannelType,
    onDismiss: () -> Unit,
    onConfirm: (List<ReminderOffsetType>, NotificationChannelType) -> Unit,
) {
    val strings = LocalAppStrings.current
    val selectedOffsets = remember {
        mutableStateListOf(
            ReminderOffsetType.TWO_DAYS_BEFORE,
            ReminderOffsetType.ONE_DAY_BEFORE,
            ReminderOffsetType.MORNING_OF,
            ReminderOffsetType.ONE_HOUR_BEFORE,
        )
    }
    var channel by remember { mutableStateOf(defaultChannel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.NotificationsActive, contentDescription = null) },
        title = { Text(strings.remindersTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    ReminderOffsetType.TWO_DAYS_BEFORE to "2 days before (09:00 AM)",
                    ReminderOffsetType.ONE_DAY_BEFORE to strings.oneDayBefore,
                    ReminderOffsetType.MORNING_OF to strings.morningOf,
                    ReminderOffsetType.ONE_HOUR_BEFORE to strings.oneHourBefore,
                ).forEach { (type, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = selectedOffsets.contains(type),
                            onCheckedChange = { checked ->
                                if (checked) selectedOffsets.add(type) else selectedOffsets.remove(type)
                            },
                        )
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(strings.notificationEscalationLabel, style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NotificationChannelType.entries.forEach { ch ->
                        FilterChip(
                            selected = channel == ch,
                            onClick = { channel = ch },
                            label = { Text(ch.name) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedOffsets.toList(), channel) },
                enabled = selectedOffsets.isNotEmpty(),
                modifier = Modifier.testTag("confirm_reminders_button"),
            ) {
                Text(strings.scheduleReminders)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}
