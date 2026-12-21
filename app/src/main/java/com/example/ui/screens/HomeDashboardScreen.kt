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
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.domain.ClashDetector
import com.example.domain.IndiaCourtDirectory
import com.example.ui.ChamberDashboardData
import com.example.ui.components.CaseStatusBadge
import com.example.ui.components.ClashAlertCard
import com.example.ui.components.CnrMonospaceChip
import com.example.ui.components.EmptyStateCard
import com.example.core.util.AppDate
import com.example.ui.components.SectionHeader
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
    onAddTask: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val today = remember { AppDate.today().toIsoString() }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    val todayHearings = state.hearings.filter { it.hearingDate == today }
    val upcomingHearings = state.hearings.filter { it.hearingDate > today }.take(5)
    val pendingTasks = state.tasks.filter { !it.isCompleted }
    val caseMap = state.cases.associateBy { it.id }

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
                            DashboardStatPill("${state.cases.size}", strings.myCases)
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

        // Today's Hearings
        item {
            SectionHeader(
                title = "${strings.todayHearings} ($today)",
                actionLabel = strings.navDiary,
                onAction = onOpenDiary,
            )
        }
        if (todayHearings.isEmpty()) {
            item {
                EmptyStateCard(icon = Icons.Filled.Gavel, message = strings.noHearingsToday)
            }
        } else {
            items(todayHearings, key = { it.id }) { hearing ->
                HearingCardItem(
                    hearing = hearing,
                    linkedCase = hearing.caseId?.let { caseMap[it] },
                    onClick = { hearing.caseId?.let(onOpenCase) },
                )
            }
        }

        // Next Hearings
        if (upcomingHearings.isNotEmpty()) {
            item {
                SectionHeader(title = strings.upcomingHearings)
            }
            items(upcomingHearings, key = { it.id }) { hearing ->
                HearingCardItem(
                    hearing = hearing,
                    linkedCase = hearing.caseId?.let { caseMap[it] },
                    onClick = { hearing.caseId?.let(onOpenCase) },
                )
            }
        }

        // Pending Tasks
        item {
            SectionHeader(
                title = strings.pendingTasks,
                actionLabel = "+ Task",
                onAction = { showAddTaskDialog = true },
            )
        }
        if (state.tasks.isEmpty()) {
            item {
                EmptyStateCard(icon = Icons.Filled.Schedule, message = strings.noDataYet)
            }
        } else {
            items(state.tasks.take(6), key = { it.id }) { task ->
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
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
                                text = "Due: ${task.dueDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Add Task") },
            text = {
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    label = { Text("Task Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("quick_task_title_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (taskTitle.isNotBlank()) {
                            onAddTask(taskTitle.trim())
                            showAddTaskDialog = false
                        }
                    },
                    enabled = taskTitle.isNotBlank(),
                    modifier = Modifier.testTag("save_quick_task_btn"),
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) { Text(strings.cancel) }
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
                        text = hearing.hearingDate.takeLast(5),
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
