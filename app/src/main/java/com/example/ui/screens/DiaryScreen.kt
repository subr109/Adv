package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.NotificationChannelType
import com.example.data.local.entity.ReminderOffsetType
import com.example.domain.HearingClash
import com.example.ui.components.AddAppointmentDialog
import com.example.ui.components.AddNoteDialog
import com.example.ui.components.ClashAlertCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ReminderConfigDialog
import com.example.ui.theme.ClashAlertFg
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

enum class DiaryViewMode { DAY, WEEK, MONTH }

@Composable
fun DiaryScreen(
    hearings: List<HearingEntity>,
    cases: List<CaseEntity>,
    clashes: List<HearingClash>,
    defaultEscalationChannel: NotificationChannelType,
    onOpenCase: (String) -> Unit,
    onAddAppointment: (title: String, date: String, startMinutes: Int, location: String, notes: String) -> Unit,
    onAddHearingNote: (caseId: String, hearingId: String, title: String, content: String, isPinned: Boolean) -> Unit,
    onScheduleReminders: (HearingEntity, List<ReminderOffsetType>, NotificationChannelType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    var viewMode by remember { mutableStateOf(DiaryViewMode.DAY) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showAddAppointment by remember { mutableStateOf(false) }
    var noteTargetHearing by remember { mutableStateOf<HearingEntity?>(null) }
    var reminderTargetHearing by remember { mutableStateOf<HearingEntity?>(null) }

    val caseMap = remember(cases) { cases.associateBy { it.id } }
    val clashDates = remember(clashes) { clashes.map { it.date }.toSet() }
    val hearingDates = remember(hearings) { hearings.map { it.hearingDate }.toSet() }

    val visibleHearings = remember(hearings, viewMode, selectedDate) {
        when (viewMode) {
            DiaryViewMode.DAY -> hearings.filter { it.hearingDate == selectedDate.toString() }
            DiaryViewMode.WEEK -> {
                val startOfWeek = selectedDate.with(DayOfWeek.MONDAY)
                val endOfWeek = startOfWeek.plusDays(6)
                hearings.filter {
                    val d = runCatching { LocalDate.parse(it.hearingDate) }.getOrNull()
                    d != null && !d.isBefore(startOfWeek) && !d.isAfter(endOfWeek)
                }
            }
            DiaryViewMode.MONTH -> {
                val ym = YearMonth.from(selectedDate)
                hearings.filter { it.hearingDate.startsWith(ym.toString()) }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Day / Week / Month Switcher
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        DiaryViewMode.DAY to strings.viewDay,
                        DiaryViewMode.WEEK to strings.viewWeek,
                        DiaryViewMode.MONTH to strings.viewMonth,
                    ).forEachIndexed { idx, (mode, label) ->
                        SegmentedButton(
                            selected = viewMode == mode,
                            onClick = { viewMode = mode },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                            modifier = Modifier.testTag("diary_mode_${mode.name.lowercase()}"),
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            // Date Navigator
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = {
                        selectedDate = when (viewMode) {
                            DiaryViewMode.DAY -> selectedDate.minusDays(1)
                            DiaryViewMode.WEEK -> selectedDate.minusWeeks(1)
                            DiaryViewMode.MONTH -> selectedDate.minusMonths(1)
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous")
                    }
                    TextButton(onClick = { selectedDate = LocalDate.now() }) {
                        val headerText = when (viewMode) {
                            DiaryViewMode.DAY -> selectedDate.toString()
                            DiaryViewMode.WEEK -> {
                                val s = selectedDate.with(DayOfWeek.MONDAY)
                                "$s — ${s.plusDays(6)}"
                            }
                            DiaryViewMode.MONTH -> "${selectedDate.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${selectedDate.year}"
                        }
                        Text(headerText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = {
                        selectedDate = when (viewMode) {
                            DiaryViewMode.DAY -> selectedDate.plusDays(1)
                            DiaryViewMode.WEEK -> selectedDate.plusWeeks(1)
                            DiaryViewMode.MONTH -> selectedDate.plusMonths(1)
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
                    }
                }
            }

            // Month Mini Grid when in Month view
            if (viewMode == DiaryViewMode.MONTH) {
                item {
                    MonthGridCard(
                        yearMonth = YearMonth.from(selectedDate),
                        selectedDate = selectedDate,
                        hearingDates = hearingDates,
                        clashDates = clashDates,
                        onSelectDate = {
                            selectedDate = it
                            viewMode = DiaryViewMode.DAY
                        },
                    )
                }
            }

            // Clash Banner
            val relevantClashes = clashes.filter { clash ->
                when (viewMode) {
                    DiaryViewMode.DAY -> clash.date == selectedDate.toString()
                    else -> visibleHearings.any { it.hearingDate == clash.date }
                }
            }
            if (relevantClashes.isNotEmpty()) {
                item { ClashAlertCard(clashes = relevantClashes) }
            }

            if (visibleHearings.isEmpty()) {
                item { EmptyStateCard(icon = Icons.Filled.CalendarToday, message = strings.noHearingsToday) }
            } else {
                items(visibleHearings, key = { it.id }) { hearing ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        HearingCardItem(
                            hearing = hearing,
                            linkedCase = hearing.caseId?.let { caseMap[it] },
                            onClick = { hearing.caseId?.let(onOpenCase) },
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            if (hearing.caseId != null) {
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
        }

        FloatingActionButton(
            onClick = { showAddAppointment = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_appointment_fab"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = strings.addAppointment)
        }
    }

    if (showAddAppointment) {
        AddAppointmentDialog(
            defaultDate = selectedDate.toString(),
            onDismiss = { showAddAppointment = false },
            onSave = { title, date, startMinutes, location, notes ->
                onAddAppointment(title, date, startMinutes, location, notes)
                showAddAppointment = false
            },
        )
    }

    noteTargetHearing?.let { h ->
        AddNoteDialog(
            initialTitle = "Hearing ${h.hearingDate}",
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

@Composable
private fun MonthGridCard(
    yearMonth: YearMonth,
    selectedDate: LocalDate,
    hearingDates: Set<String>,
    clashDates: Set<String>,
    onSelectDate: (LocalDate) -> Unit,
) {
    val firstDay = yearMonth.atDay(1)
    val startOffset = firstDay.dayOfWeek.value - 1 // Mon=0 .. Sun=6
    val totalDays = yearMonth.lengthOfMonth()
    val cells = (0 until startOffset).map { null } + (1..totalDays).map { yearMonth.atDay(it) }
    val weeks = cells.chunked(7)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                    Text(
                        text = d,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            weeks.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (idx in 0 until 7) {
                        val date = week.getOrNull(idx)
                        if (date == null) {
                            Spacer(Modifier.weight(1f).height(44.dp))
                        } else {
                            val dateStr = date.toString()
                            val hasHearing = hearingDates.contains(dateStr)
                            val hasClash = clashDates.contains(dateStr)
                            val isSelected = date == selectedDate
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { onSelectDate(date) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${date.dayOfMonth}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    )
                                    if (hasClash || hasHearing) {
                                        Spacer(Modifier.height(2.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (hasClash) ClashAlertFg else MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
