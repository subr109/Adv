package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import android.app.DatePickerDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.LocalAppStrings
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.TaskEntity
import com.example.domain.BengaliCalendarEngine
import com.example.domain.ClashDetector
import com.example.domain.IndiaCourtDirectory
import com.example.ui.ChamberDashboardData
import com.example.ui.components.CaseStatusBadge
import com.example.ui.components.ClashAlertCard
import com.example.ui.components.CnrMonospaceChip
import com.example.ui.components.EmptyStateCard
import com.example.core.util.AppDate
import com.example.notifications.WhatsAppHearingReminderHelper
import com.example.ui.components.SectionHeader
import com.example.ui.theme.WhatsAppEmerald
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun HomeDashboardScreen(
    state: ChamberDashboardData,
    onOpenCase: (String) -> Unit,
    onOpenAddCase: () -> Unit,
    onOpenQuickNote: () -> Unit,
    onOpenScanDoc: () -> Unit,
    onOpenAddAppointment: () -> Unit,
    onOpenDiary: () -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onAddTask: (title: String, dueDate: String) -> Unit = { _, _ -> },
    onOpenBengaliCalendar: () -> Unit = {},
    onOpenAgeCalculator: () -> Unit = {},
    onOpenLibrary: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val todayDate = remember(state.todayIso) { AppDate.parseIso(state.todayIso) ?: AppDate.today() }
    val today = remember(todayDate) { todayDate.toIsoString() }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    val caseMap = state.cases.associateBy { it.id }
    val todayHearings = remember(state.hearings, caseMap, today) {
        state.hearings.filter { h ->
            h.hearingDate == today && (
                h.isPersonalAppointment || h.caseId == null ||
                    caseMap[h.caseId]?.nextHearingDate.let { it.isNullOrBlank() || it == h.hearingDate }
                )
        }
    }
    val activeTasks = remember(state.tasks, today) {
        state.tasks
            .filter { it.dueDate.isBlank() || it.dueDate >= today }
            .sortedWith(compareBy<TaskEntity> { it.isCompleted }.thenBy { it.dueDate.ifBlank { "9999-12-31" } })
    }
    val pendingTasks = activeTasks.filter { !it.isCompleted }
    val exactCaseCount = remember(state.cases) { state.cases.distinctBy { it.id }.size }
    val clientMap = remember(state.clients) { state.clients.associateBy { it.id } }
    val dueWhatsAppCases = remember(state.cases, today) {
        state.cases
            .filter {
                it.status.equals("PENDING", ignoreCase = true) &&
                    it.nextHearingDate.isNotBlank() &&
                    (WhatsAppHearingReminderHelper.daysUntilHearing(it.nextHearingDate, today) ?: -1) in 0..2
            }
            .sortedBy { it.nextHearingDate }
            .take(5)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Editorial Chamber Hero Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_chamber_banner_1797530396911),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xCC13273F),
                                        Color(0xEB13273F),
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = state.chamber?.name ?: strings.goodMorningChamber,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${state.currentUser?.fullName ?: "Advocate"} • ${state.currentUser?.barEnrollmentNo.orEmpty()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE5C27B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            DashboardStatPill("${todayHearings.size}", strings.todayHearings)
                            DashboardStatPill("$exactCaseCount", strings.myCases)
                            DashboardStatPill("${pendingTasks.size}", strings.pendingTasks)
                        }
                    }
                }
            }
        }

        // Clash Alert Banner
        if (state.clashes.isNotEmpty()) {
            item {
                ClashAlertCard(clashes = state.clashes, onClick = onOpenDiary)
            }
        }

        // Auto 2-Day WhatsApp Hearing Notice Alerts
        if (state.settings.waAutoReminderEnabled && dueWhatsAppCases.isNotEmpty()) {
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_wa_alerts_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = WhatsAppEmerald,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "WhatsApp Hearing Alerts",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Upcoming hearings due within 2 days — tap Send to open pre-filled notice",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        dueWhatsAppCases.forEach { cs ->
                            val daysLeft = WhatsAppHearingReminderHelper.daysUntilHearing(cs.nextHearingDate, today) ?: 0
                            val badgeLabel = when (daysLeft) {
                                0 -> "Today"
                                1 -> "Tomorrow"
                                else -> "In $daysLeft days"
                            }
                            val linkedClient = cs.clientId?.let { clientMap[it] }
                            val targetHearing = state.hearings.firstOrNull {
                                it.caseId == cs.id && it.hearingDate == cs.nextHearingDate
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onOpenCase(cs.id) },
                                ) {
                                    Text(
                                        text = cs.caseTitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "$badgeLabel • ${AppDate.formatIsoToDisplay(cs.nextHearingDate)} • ${cs.courtName.ifBlank { "Court" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Button(
                                    onClick = {
                                        val phone = WhatsAppHearingReminderHelper.resolveClientWhatsAppPhone(cs, linkedClient)
                                        val msg = WhatsAppHearingReminderHelper.buildMessageForCase(
                                            caseEntity = cs,
                                            client = linkedClient,
                                            hearing = targetHearing,
                                            advocateName = state.currentUser?.fullName.orEmpty(),
                                            defaultTimeText = state.settings.waDefaultHearingTime,
                                            template = state.settings.waReminderTemplate,
                                        )
                                        WhatsAppHearingReminderHelper.openWhatsApp(
                                            context = context,
                                            phone = phone,
                                            message = msg,
                                            appPreference = state.settings.waAppPreference,
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WhatsAppEmerald,
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("home_wa_send_${cs.id}"),
                                ) {
                                    Text("Send", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Actions Row (One-hand accessible, >= 48dp touch targets)
        item {
            SectionHeader(title = strings.quickActions)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    QuickActionChip(
                        icon = Icons.Filled.AddCircle,
                        label = strings.addCase,
                        onClick = onOpenAddCase,
                        testTag = "quick_add_case",
                    )
                }
                item {
                    QuickActionChip(
                        icon = Icons.Filled.NoteAdd,
                        label = strings.addNote,
                        onClick = onOpenQuickNote,
                        testTag = "quick_add_note",
                    )
                }
                item {
                    QuickActionChip(
                        icon = Icons.Filled.DocumentScanner,
                        label = strings.scanDocument,
                        onClick = onOpenScanDoc,
                        testTag = "quick_scan_doc",
                    )
                }
                item {
                    QuickActionChip(
                        icon = Icons.Filled.Event,
                        label = strings.addAppointment,
                        onClick = onOpenAddAppointment,
                        testTag = "quick_add_appointment",
                    )
                }
            }
        }

        // Calendar (1900–2100) & Age Calculator Tool Cards on Home Page
        item {
            val todayDetails = remember(todayDate) { BengaliCalendarEngine.getDayDetails(todayDate) }
            val calendarSubtext = remember(todayDetails) {
                todayDetails.events.firstOrNull()?.titleEn
                    ?: "${todayDetails.tithi.pakshaEn} ${todayDetails.tithi.nameEn}"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ElevatedCard(
                    onClick = onOpenBengaliCalendar,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_bengali_calendar_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = "Bengali and English Calendar",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(8.dp).size(20.dp),
                                )
                            }
                            Text(
                                text = "Calendar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = todayDetails.bengaliDate.formattedBn(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "1900–2100 • $calendarSubtext",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                ElevatedCard(
                    onClick = onOpenAgeCalculator,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_age_calculator_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Cake,
                                    contentDescription = "Age Calculator",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(8.dp).size(20.dp),
                                )
                            }
                            Text(
                                text = "Age Calc",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "বয়স ক্যালকুলেটর",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Exact age & 18/21/60 yrs",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            ElevatedCard(
                onClick = onOpenLibrary,
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_advocate_library_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Balance,
                            contentDescription = "Advocate Library",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(10.dp).size(24.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Advocate Library • আইনজীবী লাইব্রেরি",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "BNS/BNSS/BSA ↔ IPC/CrPC • Books • Vakalatnama • Notary • সংবিধান • Audio",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Hearings are now shown in the dedicated Hearings tab instead of Home page.

        // Pending Tasks (date-wise; past-date tasks auto-delete)
        item {
            SectionHeader(
                title = strings.pendingTasks,
                actionLabel = "+ Task",
                onAction = { showAddTaskDialog = true },
            )
        }
        if (activeTasks.isEmpty()) {
            item {
                EmptyStateCard(icon = Icons.Filled.Schedule, message = strings.noDataYet)
            }
        } else {
            items(activeTasks, key = { it.id }) { task ->
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().testTag("task_item_${task.id}"),
                    onClick = { onToggleTask(task) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = task.isCompleted,
                            onCheckedChange = { onToggleTask(task) },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                            )
                            Text(
                                text = "Date: ${AppDate.formatIsoToDisplay(task.dueDate.ifBlank { today })}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (task.dueDate == today) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddTaskDialog) {
        var taskTitle by remember { mutableStateOf("") }
        var taskDate by remember { mutableStateOf(todayDate.toDisplayString()) }
        val parsedDate = remember(taskDate) { AppDate.parseFlexible(taskDate.trim()) }
        val isDateValid = parsedDate != null && parsedDate >= todayDate

        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Add Date-Wise Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = taskTitle,
                        onValueChange = { taskTitle = it },
                        label = { Text("Task Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("quick_task_title_input"),
                    )
                    OutlinedTextField(
                        value = taskDate,
                        onValueChange = { taskDate = it },
                        label = { Text("Task Date (DD/MM/YYYY)") },
                        placeholder = { Text("DD/MM/YYYY") },
                        singleLine = true,
                        isError = taskDate.isNotBlank() && !isDateValid,
                        supportingText = {
                            Text(
                                if (taskDate.isNotBlank() && !isDateValid) {
                                    "Choose today or a future date (DD/MM/YYYY)"
                                } else {
                                    "Task auto-deletes after this date passes."
                                }
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val seed = parsedDate?.takeIf { it >= todayDate } ?: todayDate
                                    val dialog = DatePickerDialog(
                                        context,
                                        { _, year, month, day ->
                                            AppDate.of(year, month + 1, day)?.let { picked ->
                                                taskDate = picked.toDisplayString()
                                            }
                                        },
                                        seed.year,
                                        seed.month - 1,
                                        seed.dayOfMonth,
                                    )
                                    dialog.datePicker.minDate = todayDate.toEpochMillisAt(0, 0)
                                    dialog.show()
                                },
                                modifier = Modifier.testTag("quick_task_date_picker_btn"),
                            ) {
                                Icon(Icons.Filled.CalendarMonth, contentDescription = "Pick task date")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("quick_task_date_input"),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val quickDates = listOf(
                            "Today" to todayDate,
                            "Tomorrow" to todayDate.plusDays(1),
                            "+7d" to todayDate.plusDays(7),
                        )
                        items(quickDates) { (label, date) ->
                            FilterChip(
                                selected = parsedDate == date,
                                onClick = { taskDate = date.toDisplayString() },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (taskTitle.isNotBlank() && parsedDate != null && parsedDate >= todayDate) {
                            onAddTask(taskTitle.trim(), parsedDate.toIsoString())
                            showAddTaskDialog = false
                        }
                    },
                    enabled = taskTitle.isNotBlank() && isDateValid,
                    modifier = Modifier.height(48.dp).testTag("save_quick_task_btn"),
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddTaskDialog = false },
                    modifier = Modifier.height(48.dp),
                ) { Text(strings.cancel) }
            },
        )
    }
}

@Composable
private fun DashboardStatPill(count: String, label: String) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(count, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFDCE6F4), maxLines = 1)
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.height(52.dp).testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
fun HearingCardItem(
    hearing: HearingEntity,
    linkedCase: CaseEntity?,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = linkedCase != null, onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = if (hearing.isPersonalAppointment) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                shape = RoundedCornerShape(10.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = ClashDetector.formatMinutesAsTime(hearing.startTimeMinutes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = AppDate.parseFlexible(hearing.hearingDate)?.toShortDayMonth()
                            ?: hearing.hearingDate.takeLast(5),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = linkedCase?.caseTitle ?: hearing.appointmentTitle.ifBlank { hearing.purpose },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(hearing.courtName)
                        if (hearing.courtNumber.isNotBlank()) append(" • ${hearing.courtNumber}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = hearing.purpose,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (linkedCase != null) {
                    val refLabel = IndiaCourtDirectory.formatCaseReference(
                        caseType = linkedCase.caseType,
                        caseNumber = linkedCase.caseNumber,
                        caseYear = linkedCase.caseYear,
                    ).ifBlank { linkedCase.cnr.ifBlank { "CASE" } }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        CnrMonospaceChip(cnr = refLabel)
                        CaseStatusBadge(statusName = linkedCase.status)
                    }
                }
            }
        }
    }
}
