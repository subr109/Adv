package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.util.AppDate
import com.example.domain.AgeCalculator
import com.example.domain.BengaliCalendarEngine
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeCalculatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val today = remember { AppDate.today() }
    val minEpoch = remember { AppDate(BengaliCalendarEngine.MIN_YEAR, 1, 1).toEpochMillisAt(0, 0) }
    val maxEpoch = remember { AppDate(BengaliCalendarEngine.MAX_YEAR, 12, 31).toEpochMillisAt(23, 59) }

    var dobInput by remember { mutableStateOf("15/08/1990") }
    var asOnInput by remember { mutableStateOf(formatInputDate(today)) }

    val parsedDob = remember(dobInput) { AgeCalculator.parseFlexibleDate(dobInput) }
    val parsedAsOn = remember(asOnInput) { AgeCalculator.parseFlexibleDate(asOnInput) }

    val validationError = when {
        dobInput.isBlank() -> "Enter a Date of Birth (DD/MM/YYYY or YYYY-MM-DD)."
        parsedDob == null -> "Invalid Date of Birth. Use DD/MM/YYYY between 1900 and 2100."
        asOnInput.isBlank() -> "Enter an As-On Date (DD/MM/YYYY or YYYY-MM-DD)."
        parsedAsOn == null -> "Invalid As-On Date. Use DD/MM/YYYY between 1900 and 2100."
        parsedDob > parsedAsOn -> "Date of Birth cannot be after the As-On Date."
        else -> null
    }

    val ageResult = remember(parsedDob, parsedAsOn) {
        if (parsedDob != null && parsedAsOn != null && parsedDob <= parsedAsOn) {
            AgeCalculator.calculate(parsedDob, parsedAsOn)
        } else {
            null
        }
    }

    fun openPicker(seed: AppDate, onPicked: (AppDate) -> Unit) {
        val safeSeed = seed.copy(year = BengaliCalendarEngine.clampYear(seed.year))
        val dialog = DatePickerDialog(
            context,
            { _, year, month, day ->
                AppDate.of(year, month + 1, day)?.let(onPicked)
            },
            safeSeed.year,
            safeSeed.month - 1,
            safeSeed.dayOfMonth,
        )
        dialog.datePicker.minDate = minEpoch
        dialog.datePicker.maxDate = maxEpoch
        dialog.show()
    }

    val numberFormat = remember { NumberFormat.getIntegerInstance(Locale("en", "IN")) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Age Calculator",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "বয়স ক্যালকুলেটর (1900–2100)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("age_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { asOnInput = formatInputDate(today) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("age_reset_today_btn"),
                    ) {
                        Icon(Icons.Filled.Today, contentDescription = "Set as-on date to today", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Today")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Date Inputs Card
                item {
                    ElevatedCard(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OutlinedTextField(
                                value = dobInput,
                                onValueChange = { dobInput = it },
                                label = { Text("Date of Birth (DD/MM/YYYY)") },
                                placeholder = { Text("e.g. 15/08/1990 or 1990-08-15") },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(Icons.Filled.Cake, contentDescription = null)
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            openPicker(parsedDob ?: AppDate(1990, 8, 15)) { picked ->
                                                dobInput = formatInputDate(picked)
                                            }
                                        },
                                        modifier = Modifier.testTag("age_dob_picker_btn"),
                                    ) {
                                        Icon(Icons.Filled.CalendarMonth, contentDescription = "Pick date of birth")
                                    }
                                },
                                isError = dobInput.isNotBlank() && parsedDob == null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("age_dob_input"),
                            )

                            OutlinedTextField(
                                value = asOnInput,
                                onValueChange = { asOnInput = it },
                                label = { Text("Age As On Date (DD/MM/YYYY)") },
                                placeholder = { Text("Defaults to today") },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(Icons.Filled.Today, contentDescription = null)
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            openPicker(parsedAsOn ?: today) { picked ->
                                                asOnInput = formatInputDate(picked)
                                            }
                                        },
                                        modifier = Modifier.testTag("age_ason_picker_btn"),
                                    ) {
                                        Icon(Icons.Filled.CalendarMonth, contentDescription = "Pick as-on date")
                                    }
                                },
                                isError = asOnInput.isNotBlank() && parsedAsOn == null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("age_ason_input"),
                            )
                        }
                    }
                }

                // Error State
                if (validationError != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("age_error_banner"),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Text(
                                    text = validationError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }
                }

                // Results
                if (ageResult != null) {
                    // Hero Exact Age Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("age_result_hero"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "EXACT AGE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                    fontWeight = FontWeight.Bold,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    AgeHeroUnit(ageResult.years.toString(), "Years")
                                    AgeHeroUnit(ageResult.months.toString(), "Months")
                                    AgeHeroUnit(ageResult.days.toString(), "Days")
                                }
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f)
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "Born on ${ageResult.birthWeekday}, ${formatDisplayDate(ageResult.birthDate)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    Text(
                                        text = "বাংলা জন্মতারিখ: ${ageResult.bengaliBirthDate.formattedBn()} (${ageResult.bengaliBirthDate.formattedEn()})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    )
                                }
                            }
                        }
                    }

                    // Breakdown Grid Card
                    item {
                        ElevatedCard(
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "Total Summary",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    SummaryStatTile(
                                        label = "Total Months",
                                        value = numberFormat.format(ageResult.totalMonths),
                                        modifier = Modifier.weight(1f),
                                    )
                                    SummaryStatTile(
                                        label = "Total Weeks",
                                        value = numberFormat.format(ageResult.totalWeeks),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    SummaryStatTile(
                                        label = "Total Days",
                                        value = numberFormat.format(ageResult.totalDays),
                                        modifier = Modifier.weight(1f),
                                    )
                                    SummaryStatTile(
                                        label = "Total Hours",
                                        value = numberFormat.format(ageResult.totalHours),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                SummaryStatTile(
                                    label = "Total Minutes",
                                    value = numberFormat.format(ageResult.totalMinutes),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }

                    // Next Birthday Card
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                                ) {
                                    Icon(
                                        Icons.Filled.Cake,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(12.dp).size(26.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Next Birthday",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Text(
                                        text = "${ageResult.nextBirthdayWeekday}, ${formatDisplayDate(ageResult.nextBirthdayDate)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${ageResult.daysUntilNextBirthday}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Text(
                                        text = "days left",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                                    )
                                }
                            }
                        }
                    }

                    // Legal Milestones Card
                    item {
                        OutlinedCard(
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "Legal Age Milestones",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                ageResult.milestones.forEachIndexed { idx, milestone ->
                                    if (idx > 0) HorizontalDivider()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (milestone.isReached) {
                                                Icons.Filled.CheckCircle
                                            } else {
                                                Icons.Filled.Schedule
                                            },
                                            contentDescription = if (milestone.isReached) "Reached" else "Upcoming",
                                            tint = if (milestone.isReached) {
                                                Color(0xFF2E7D32)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = milestone.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = formatDisplayDate(milestone.targetDate),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (milestone.isReached) {
                                                Color(0xFF2E7D32).copy(alpha = 0.14f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                            },
                                        ) {
                                            Text(
                                                text = if (milestone.isReached) "Reached" else "Upcoming",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (milestone.isReached) {
                                                    Color(0xFF2E7D32)
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun AgeHeroUnit(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
        )
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatInputDate(date: AppDate): String =
    String.format(Locale.US, "%02d/%02d/%04d", date.dayOfMonth, date.month, date.year)

private fun formatDisplayDate(date: AppDate): String =
    SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(date.toCalendar().time)
