package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.core.util.AppDate
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.NotificationChannelType
import com.example.data.local.entity.ReminderOffsetType
import com.example.domain.HearingClash
import com.example.notifications.WhatsAppAppPreference
import com.example.notifications.WhatsAppHearingReminderHelper
import com.example.ui.components.AddAppointmentDialog
import com.example.ui.components.AddNoteDialog
import com.example.ui.components.ClashAlertCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ReminderConfigDialog
import com.example.ui.theme.WhatsAppEmerald

enum class HearingsSegment(val label: String) {
    TODAY("Today"),
    UPCOMING("Upcoming"),
    DIARY("Calendar Diary"),
}

@Composable
fun HearingsScreen(
    hearings: List<HearingEntity>,
    cases: List<CaseEntity>,
    clients: List<ClientEntity>,
    clashes: List<HearingClash>,
    todayIso: String,
    defaultEscalationChannel: NotificationChannelType,
    advocateName: String,
    waDefaultTime: String,
    waTemplate: String,
    waAppPreference: WhatsAppAppPreference,
    onOpenCase: (String) -> Unit,
    onAddAppointment: (title: String, date: String, startMinutes: Int, location: String, notes: String) -> Unit,
    onAddHearingNote: (caseId: String, hearingId: String, title: String, content: String, isPinned: Boolean) -> Unit,
    onScheduleReminders: (HearingEntity, List<ReminderOffsetType>, NotificationChannelType) -> Unit,
    initialSegment: HearingsSegment = HearingsSegment.TODAY,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var activeSegment by remember { mutableStateOf(initialSegment) }
    var showAddAppointment by remember { mutableStateOf(false) }
    var noteTargetHearing by remember { mutableStateOf<HearingEntity?>(null) }
    var reminderTargetHearing by remember { mutableStateOf<HearingEntity?>(null) }

    val caseMap = remember(cases) { cases.associateBy { it.id } }
    val clientMap = remember(clients) { clients.associateBy { it.id } }

    // Filter out superseded hearing rows whose date no longer matches the linked case's active nextHearingDate
    val activeHearings = remember(hearings, caseMap) {
        hearings.filter { h ->
            if (h.isPersonalAppointment || h.caseId == null) {
                true
            } else {
                val linked = caseMap[h.caseId]
                linked == null || linked.nextHearingDate.isBlank() || h.hearingDate == linked.nextHearingDate
            }
        }
    }
    val todayHearings = remember(activeHearings, todayIso) {
        activeHearings.filter { it.hearingDate == todayIso }.sortedBy { it.startTimeMinutes }
    }
    val upcomingHearings = remember(activeHearings, todayIso) {
        activeHearings.filter { it.hearingDate > todayIso }.sortedWith(compareBy({ it.hearingDate }, { it.startTimeMinutes }))
    }
    val activeDatesSet = remember(activeHearings) { activeHearings.map { it.hearingDate }.toSet() }
    val activeClashes = remember(clashes, activeDatesSet) { clashes.filter { it.date in activeDatesSet } }

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            HearingsSegment.entries.forEachIndexed { idx, seg ->
                val countSuffix = when (seg) {
                    HearingsSegment.TODAY -> " (${todayHearings.size})"
                    HearingsSegment.UPCOMING -> " (${upcomingHearings.size})"
                    HearingsSegment.DIARY -> ""
                }
                SegmentedButton(
                    selected = activeSegment == seg,
                    onClick = { activeSegment = seg },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = HearingsSegment.entries.size),
                    modifier = Modifier.testTag("hearings_seg_${seg.name.lowercase()}"),
                ) {
                    Text("${seg.label}$countSuffix", maxLines = 1)
                }
            }
        }

        if (activeSegment == HearingsSegment.DIARY) {
            DiaryScreen(
                hearings = hearings,
                cases = cases,
                clashes = clashes,
                defaultEscalationChannel = defaultEscalationChannel,
                onOpenCase = onOpenCase,
                onAddAppointment = onAddAppointment,
                onAddHearingNote = onAddHearingNote,
                onScheduleReminders = onScheduleReminders,
                modifier = Modifier.weight(1f),
            )
        } else {
            val listToShow = if (activeSegment == HearingsSegment.TODAY) todayHearings else upcomingHearings
            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.testTag("hearings_list"),
                ) {
                    val relevantClashes = if (activeSegment == HearingsSegment.TODAY) {
                        activeClashes.filter { it.date == todayIso }
                    } else {
                        activeClashes.filter { it.date > todayIso }
                    }
                    if (relevantClashes.isNotEmpty()) {
                        item { ClashAlertCard(clashes = relevantClashes) }
                    }

                    item {
                        Text(
                            text = if (activeSegment == HearingsSegment.TODAY) {
                                "${strings.todayHearings} (${AppDate.formatIsoToDisplay(todayIso)})"
                            } else {
                                "${strings.upcomingHearings} (${upcomingHearings.size})"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    if (listToShow.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = if (activeSegment == HearingsSegment.TODAY) Icons.Filled.Gavel else Icons.Filled.Event,
                                message = if (activeSegment == HearingsSegment.TODAY) {
                                    strings.noHearingsToday
                                } else {
                                    "No upcoming hearings scheduled yet."
                                },
                            )
                        }
                    } else {
                        items(listToShow, key = { it.id }) { hearing ->
                            val linkedCase = hearing.caseId?.let { caseMap[it] }
                            val linkedClient = linkedCase?.clientId?.let { clientMap[it] }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                HearingCardItem(
                                    hearing = hearing,
                                    linkedCase = linkedCase,
                                    onClick = { hearing.caseId?.let(onOpenCase) },
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    if (linkedCase != null) {
                                        TextButton(
                                            onClick = {
                                                val phone = WhatsAppHearingReminderHelper.resolveClientWhatsAppPhone(linkedCase, linkedClient)
                                                val msg = WhatsAppHearingReminderHelper.buildMessageForCase(
                                                    caseEntity = linkedCase,
                                                    client = linkedClient,
                                                    hearing = hearing,
                                                    advocateName = advocateName,
                                                    defaultTimeText = waDefaultTime,
                                                    template = waTemplate,
                                                )
                                                WhatsAppHearingReminderHelper.openWhatsApp(
                                                    context = context,
                                                    phone = phone,
                                                    message = msg,
                                                    appPreference = waAppPreference,
                                                )
                                            },
                                            modifier = Modifier.testTag("hearing_wa_${hearing.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                                contentDescription = null,
                                                tint = WhatsAppEmerald,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("WhatsApp", color = WhatsAppEmerald)
                                        }
                                        TextButton(onClick = { noteTargetHearing = hearing }) {
                                            Icon(Icons.Filled.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.addNote)
                                        }
                                    }
                                    TextButton(onClick = { reminderTargetHearing = hearing }) {
                                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.remindersTitle)
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }

                FloatingActionButton(
                    onClick = { showAddAppointment = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .testTag("hearings_add_appointment_fab"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = strings.addAppointment)
                }
            }
        }
    }

    if (showAddAppointment) {
        AddAppointmentDialog(
            defaultDate = todayIso,
            onDismiss = { showAddAppointment = false },
            onSave = { title, date, startMinutes, location, notes ->
                onAddAppointment(title, date, startMinutes, location, notes)
                showAddAppointment = false
            },
        )
    }

    noteTargetHearing?.let { h ->
        AddNoteDialog(
            initialTitle = "Hearing ${AppDate.formatIsoToDisplay(h.hearingDate)}",
            onDismiss = { noteTargetHearing = null },
            onSave = { title, content, pinned ->
                h.caseId?.let { cid -> onAddHearingNote(cid, h.id, title, content, pinned) }
                noteTargetHearing = null
            },
        )
    }

    reminderTargetHearing?.let { h ->
        ReminderConfigDialog(
            defaultChannel = defaultEscalationChannel,
            onDismiss = { reminderTargetHearing = null },
            onConfirm = { offsets, channel ->
                onScheduleReminders(h, offsets, channel)
                reminderTargetHearing = null
            },
        )
    }
}
