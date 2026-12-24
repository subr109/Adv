package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.util.AppDate
import com.example.domain.AgeCalculator
import com.example.domain.BengaliCalendarEngine
import com.example.domain.BengaliDate
import com.example.domain.CalendarEvent
import com.example.domain.CalendarEventType
import java.text.SimpleDateFormat
import java.util.Locale

private enum class CalendarFilter(val label: String, val type: CalendarEventType?) {
    ALL("All", null),
    GOVT_HOLIDAY("Govt Holiday", CalendarEventType.GOVT_HOLIDAY),
    AMAVASYA("Amavasya", CalendarEventType.AMAVASYA),
    PURNIMA("Purnima", CalendarEventType.PURNIMA),
    FESTIVAL("Festival", CalendarEventType.FESTIVAL),
}

private data class CalendarDayCell(
    val date: AppDate,
    val bengaliDate: BengaliDate,
    val events: List<CalendarEvent>,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BengaliCalendarScreen(
    onBack: () -> Unit,
    initialDate: AppDate = remember { AppDate.today() },
    modifier: Modifier = Modifier,
) {
    val today = remember { AppDate.today() }
    val clampedInitial = remember(initialDate) { clampCalendarDate(initialDate) }

    var displayYear by remember { mutableIntStateOf(clampedInitial.year) }
    var displayMonth by remember { mutableIntStateOf(clampedInitial.month) }
    var selectedDate by remember { mutableStateOf(clampedInitial) }
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(CalendarFilter.ALL) }
    var showYearPicker by remember { mutableStateOf(false) }

    fun jumpToDate(target: AppDate) {
        val clamped = clampCalendarDate(target)
        displayYear = clamped.year
        displayMonth = clamped.month
        selectedDate = clamped
    }

    fun shiftMonths(delta: Int) {
        val seed = AppDate.of(displayYear, displayMonth, 1) ?: today
        val shifted = seed.plusMonths(delta)
        val clampedYear = BengaliCalendarEngine.clampYear(shifted.year)
        val clampedMonth = when {
            shifted.year < BengaliCalendarEngine.MIN_YEAR -> 1
            shifted.year > BengaliCalendarEngine.MAX_YEAR -> 12
            else -> shifted.month
        }
        val day = selectedDate.dayOfMonth.coerceAtMost(
            AppDate.of(clampedYear, clampedMonth, 1)?.lengthOfMonth() ?: 28
        )
        displayYear = clampedYear
        displayMonth = clampedMonth
        selectedDate = AppDate.of(clampedYear, clampedMonth, day) ?: selectedDate
    }

    fun shiftYears(delta: Int) {
        val targetYear = BengaliCalendarEngine.clampYear(displayYear + delta)
        val day = selectedDate.dayOfMonth.coerceAtMost(
            AppDate.of(targetYear, displayMonth, 1)?.lengthOfMonth() ?: 28
        )
        displayYear = targetYear
        selectedDate = AppDate.of(targetYear, displayMonth, day) ?: selectedDate
    }

    val monthFirst = remember(displayYear, displayMonth) {
        AppDate.of(displayYear, displayMonth, 1) ?: AppDate(displayYear, displayMonth, 1)
    }
    val englishMonthLabel = remember(monthFirst) {
        SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(monthFirst.toCalendar().time)
    }
    val bengaliMonthSpan = remember(displayYear, displayMonth) {
        BengaliCalendarEngine.getBengaliMonthSpanLabel(displayYear, displayMonth)
    }
    val bengaliYearRange = remember(displayYear) {
        BengaliCalendarEngine.getBengaliYearRangeLabel(displayYear)
    }

    // Offset Sunday=0..Saturday=6 for the first day of the month
    val leadingEmptyCells = remember(monthFirst) {
        val iso = monthFirst.dayOfWeekIso() // Mon=1 .. Sun=7
        if (iso == 7) 0 else iso
    }

    val dayCells = remember(displayYear, displayMonth) {
        val daysInMonth = monthFirst.lengthOfMonth()
        (1..daysInMonth).map { day ->
            val d = AppDate.of(displayYear, displayMonth, day) ?: monthFirst
            CalendarDayCell(
                date = d,
                bengaliDate = BengaliCalendarEngine.toBengaliDate(d),
                events = BengaliCalendarEngine.getEventsForDate(d),
            )
        }
    }

    val monthEvents = remember(displayYear, displayMonth, activeFilter) {
        val all = BengaliCalendarEngine.getEventsForMonth(displayYear, displayMonth)
        val filterType = activeFilter.type
        if (filterType == null) all else all.filter { it.type == filterType }
    }

    val selectedDetails = remember(selectedDate) {
        BengaliCalendarEngine.getDayDetails(selectedDate)
    }

    val parsedSearchDate = remember(searchQuery) {
        if (searchQuery.trim().length >= 8) AgeCalculator.parseFlexibleDate(searchQuery) else null
    }
    val searchResults = remember(searchQuery, displayYear) {
        if (searchQuery.trim().length >= 2 && parsedSearchDate == null) {
            BengaliCalendarEngine.searchEventsInYear(displayYear, searchQuery).take(12)
        } else {
            emptyList()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Calendar 1900–2100",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "বাংলা ও ইংরেজি পঞ্জিকা",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("calendar_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { jumpToDate(today) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("calendar_today_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Today,
                            contentDescription = "Jump to today",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Today", fontWeight = FontWeight.SemiBold)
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 1. Dual English & Bengali Month Header Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                IconButton(
                                    onClick = { shiftMonths(-1) },
                                    enabled = !(displayYear == BengaliCalendarEngine.MIN_YEAR && displayMonth == 1),
                                    modifier = Modifier.testTag("calendar_prev_month_btn"),
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Previous month",
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .minimumInteractiveComponentSize()
                                        .clickable { showYearPicker = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("calendar_year_picker_trigger"),
                                ) {
                                    Text(
                                        text = englishMonthLabel,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = bengaliMonthSpan,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Tap to pick year ($displayYear • $bengaliYearRange)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                                    )
                                }

                                IconButton(
                                    onClick = { shiftMonths(1) },
                                    enabled = !(displayYear == BengaliCalendarEngine.MAX_YEAR && displayMonth == 12),
                                    modifier = Modifier.testTag("calendar_next_month_btn"),
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Next month",
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Search Date or Event Card
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search date (DD/MM/YYYY) or event") },
                        placeholder = { Text("e.g. 15/08/1947, Durga, Purnima, অমাবস্যা") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calendar_search_input"),
                    )

                    if (parsedSearchDate != null) {
                        Spacer(Modifier.height(8.dp))
                        val formattedTarget = SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH)
                            .format(parsedSearchDate.toCalendar().time)
                        val bTarget = BengaliCalendarEngine.toBengaliDate(parsedSearchDate)
                        Button(
                            onClick = {
                                jumpToDate(parsedSearchDate)
                                searchQuery = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("calendar_jump_date_btn"),
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Jump to $formattedTarget (${bTarget.formattedBn()})")
                        }
                    } else if (searchQuery.trim().length >= 2) {
                        Spacer(Modifier.height(8.dp))
                        if (searchResults.isEmpty()) {
                            Text(
                                text = "No events matching \"$searchQuery\" in $displayYear. Try another year or enter DD/MM/YYYY.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                        } else {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = "Matches in $displayYear (${searchResults.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                    searchResults.forEach { ev ->
                                        EventRowItem(
                                            event = ev,
                                            onClick = {
                                                jumpToDate(ev.date)
                                                searchQuery = ""
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. One-Tap Past / Future Jump Bar
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calendar_quick_jump_row"),
                    ) {
                        val jumps = listOf(
                            Triple("-10y", "calendar_jump_m10y") { shiftYears(-10) },
                            Triple("-1y", "calendar_jump_m1y") { shiftYears(-1) },
                            Triple("-1m", "calendar_jump_m1m") { shiftMonths(-1) },
                            Triple("Today", "calendar_jump_today") { jumpToDate(today) },
                            Triple("+1m", "calendar_jump_p1m") { shiftMonths(1) },
                            Triple("+1y", "calendar_jump_p1y") { shiftYears(1) },
                            Triple("+10y", "calendar_jump_p10y") { shiftYears(10) },
                            Triple("Year", "calendar_jump_year_dialog") { showYearPicker = true },
                        )
                        items(jumps) { (label, tag, action) ->
                            Surface(
                                onClick = action,
                                shape = RoundedCornerShape(12.dp),
                                color = if (label == "Today") {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                                    .testTag(tag),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (label == "Today") {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Quick Event Jump Chips (Next Amavasya / Purnima / Holiday)
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        item {
                            QuickEventJumpChip(
                                icon = Icons.Filled.Brightness2,
                                label = "Next Amavasya",
                                tint = Color(0xFF3949AB),
                                testTag = "calendar_next_amavasya_btn",
                                onClick = {
                                    BengaliCalendarEngine.findNextEvent(
                                        selectedDate,
                                        CalendarEventType.AMAVASYA,
                                    )?.let { jumpToDate(it.date) }
                                },
                            )
                        }
                        item {
                            QuickEventJumpChip(
                                icon = Icons.Filled.Brightness7,
                                label = "Next Purnima",
                                tint = Color(0xFFB7791F),
                                testTag = "calendar_next_purnima_btn",
                                onClick = {
                                    BengaliCalendarEngine.findNextEvent(
                                        selectedDate,
                                        CalendarEventType.PURNIMA,
                                    )?.let { jumpToDate(it.date) }
                                },
                            )
                        }
                        item {
                            QuickEventJumpChip(
                                icon = Icons.Filled.Flag,
                                label = "Next Holiday",
                                tint = MaterialTheme.colorScheme.error,
                                testTag = "calendar_next_holiday_btn",
                                onClick = {
                                    BengaliCalendarEngine.findNextEvent(
                                        selectedDate,
                                        CalendarEventType.GOVT_HOLIDAY,
                                    )?.let { jumpToDate(it.date) }
                                },
                            )
                        }
                    }
                }

                // 5. Filter Chips
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(CalendarFilter.entries) { filter ->
                            FilterChip(
                                selected = activeFilter == filter,
                                onClick = { activeFilter = filter },
                                label = { Text(filter.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("calendar_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }

                // 6. Dual English & Bengali Calendar Grid
                item {
                    ElevatedCard(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                        ) {
                            // Weekday Header Row
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (i in 0..6) {
                                    val isSunday = i == 0
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = BengaliCalendarEngine.WEEKDAYS_SHORT_EN[i],
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSunday) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                        Text(
                                            text = BengaliCalendarEngine.WEEKDAYS_SHORT_BN[i],
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = if (isSunday) {
                                                MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                            },
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(6.dp))

                            // Weeks Grid
                            val totalSlots = leadingEmptyCells + dayCells.size
                            val weekCount = (totalSlots + 6) / 7
                            for (week in 0 until weekCount) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    for (col in 0..6) {
                                        val slotIndex = week * 7 + col
                                        val dayIndex = slotIndex - leadingEmptyCells
                                        if (dayIndex !in dayCells.indices) {
                                            Spacer(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(54.dp),
                                            )
                                        } else {
                                            val cell = dayCells[dayIndex]
                                            val isSelected = cell.date == selectedDate
                                            val isToday = cell.date == today
                                            val isSunday = col == 0
                                            val hasGovtHoliday = cell.events.any { it.type == CalendarEventType.GOVT_HOLIDAY }
                                            val dotTypes = cell.events
                                                .map { it.type }
                                                .filter { activeFilter.type == null || it == activeFilter.type }
                                                .distinct()
                                                .take(3)

                                            val bgColor = when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                hasGovtHoliday && (activeFilter.type == null || activeFilter == CalendarFilter.GOVT_HOLIDAY) ->
                                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                                                isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                                else -> Color.Transparent
                                            }
                                            val border = when {
                                                isToday && !isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                                else -> null
                                            }
                                            val textColor = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                isSunday || hasGovtHoliday -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                            val bnColor = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                                isSunday || hasGovtHoliday -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = bgColor,
                                                border = border,
                                                onClick = { selectedDate = cell.date },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(54.dp)
                                                    .testTag("calendar_day_${cell.date.dayOfMonth}"),
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(vertical = 4.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    Text(
                                                        text = cell.date.dayOfMonth.toString(),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                        color = textColor,
                                                        maxLines = 1,
                                                    )
                                                    Text(
                                                        text = BengaliCalendarEngine.toBengaliDigits(cell.bengaliDate.day),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontSize = 10.sp,
                                                        color = bnColor,
                                                        maxLines = 1,
                                                    )
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                        modifier = Modifier.height(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        dotTypes.forEach { evType ->
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(5.dp)
                                                                    .clip(CircleShape)
                                                                    .background(
                                                                        if (isSelected) {
                                                                            MaterialTheme.colorScheme.onPrimary
                                                                        } else {
                                                                            eventTypeColor(evType)
                                                                        }
                                                                    ),
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (week < weekCount - 1) Spacer(Modifier.height(2.dp))
                            }

                            Spacer(Modifier.height(10.dp))
                            // Legend Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LegendDot(eventTypeColor(CalendarEventType.GOVT_HOLIDAY), "Holiday")
                                LegendDot(eventTypeColor(CalendarEventType.AMAVASYA), "Amavasya")
                                LegendDot(eventTypeColor(CalendarEventType.PURNIMA), "Purnima")
                                LegendDot(eventTypeColor(CalendarEventType.FESTIVAL), "Festival")
                            }
                        }
                    }
                }

                // 7. Selected Day Details Card
                item {
                    val fullEnglishDate = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.ENGLISH)
                        .format(selectedDetails.englishDate.toCalendar().time)
                    val tithi = selectedDetails.tithi

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calendar_selected_day_card"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = fullEnglishDate,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${selectedDetails.bengaliDate.formattedBn()}  •  ${selectedDetails.bengaliDate.formattedEn()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )

                            val tithiTint = when {
                                tithi.isAmavasya -> Color(0xFF3949AB)
                                tithi.isPurnima -> Color(0xFFB7791F)
                                tithi.isEkadashi -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.secondary
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = tithiTint.copy(alpha = 0.14f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = when {
                                            tithi.isAmavasya -> Icons.Filled.Brightness2
                                            tithi.isPurnima -> Icons.Filled.Brightness7
                                            else -> Icons.Filled.EventAvailable
                                        },
                                        contentDescription = null,
                                        tint = tithiTint,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${tithi.pakshaBn} ${tithi.nameBn}  •  ${tithi.pakshaEn} ${tithi.nameEn}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = tithiTint,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }

                            if (selectedDetails.events.isNotEmpty()) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                                selectedDetails.events.forEach { ev ->
                                    EventRowItem(event = ev, onClick = {})
                                }
                            } else {
                                Text(
                                    text = "No major holiday or festival listed on this date.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // 8. Month Events & Holidays List
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${activeFilter.label} Events • $englishMonthLabel",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${monthEvents.size} items",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (monthEvents.isEmpty()) {
                    item {
                        OutlinedCard(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No ${activeFilter.label.lowercase()} events in $englishMonthLabel.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                } else {
                    items(monthEvents, key = { "${it.date.toIsoString()}_${it.titleEn}_${it.type.name}" }) { ev ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (ev.date == selectedDate) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                            ),
                            onClick = { jumpToDate(ev.date) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            EventRowItem(event = ev, onClick = { jumpToDate(ev.date) })
                        }
                    }
                }

                item {
                    Text(
                        text = "Note: Lunar tithi, Amavasya, Purnima & festivals are calculated astronomically (~06:00 IST / Lahiri ayanamsa). Islamic holidays are approximate (±1 day) depending on moon sighting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                    )
                }
            }
        }
    }

    if (showYearPicker) {
        YearPickerDialog(
            currentYear = displayYear,
            onDismiss = { showYearPicker = false },
            onSelectYear = { pickedYear ->
                val targetYear = BengaliCalendarEngine.clampYear(pickedYear)
                val day = selectedDate.dayOfMonth.coerceAtMost(
                    AppDate.of(targetYear, displayMonth, 1)?.lengthOfMonth() ?: 28
                )
                displayYear = targetYear
                selectedDate = AppDate.of(targetYear, displayMonth, day) ?: selectedDate
                showYearPicker = false
            },
        )
    }
}

@Composable
private fun QuickEventJumpChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.28f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EventRowItem(
    event: CalendarEvent,
    onClick: () -> Unit,
) {
    val typeColor = eventTypeColor(event.type)
    val bDate = remember(event.date) { BengaliCalendarEngine.toBengaliDate(event.date) }
    val enShort = remember(event.date) {
        SimpleDateFormat("dd MMM", Locale.ENGLISH).format(event.date.toCalendar().time)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            color = typeColor.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = enShort,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = typeColor,
                )
                Text(
                    text = "${BengaliCalendarEngine.toBengaliDigits(bDate.day)} ${bDate.monthNameBn.take(4)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = typeColor.copy(alpha = 0.9f),
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = event.titleEn,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = event.titleBn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (event.description.isNotBlank()) {
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                )
            }
        }
        Surface(
            color = typeColor.copy(alpha = 0.14f),
            shape = RoundedCornerShape(8.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = when (event.type) {
                        CalendarEventType.GOVT_HOLIDAY -> Icons.Filled.Flag
                        CalendarEventType.AMAVASYA -> Icons.Filled.Brightness2
                        CalendarEventType.PURNIMA -> Icons.Filled.Brightness7
                        CalendarEventType.FESTIVAL -> Icons.Filled.Celebration
                        CalendarEventType.OBSERVANCE -> Icons.Filled.EventAvailable
                    },
                    contentDescription = event.type.labelEn,
                    tint = typeColor,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = event.type.labelEn.substringBefore(" "),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = typeColor,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun eventTypeColor(type: CalendarEventType): Color = when (type) {
    CalendarEventType.GOVT_HOLIDAY -> MaterialTheme.colorScheme.error
    CalendarEventType.AMAVASYA -> Color(0xFF3949AB)
    CalendarEventType.PURNIMA -> Color(0xFFB7791F)
    CalendarEventType.FESTIVAL -> MaterialTheme.colorScheme.primary
    CalendarEventType.OBSERVANCE -> MaterialTheme.colorScheme.tertiary
}

@Composable
private fun YearPickerDialog(
    currentYear: Int,
    onDismiss: () -> Unit,
    onSelectYear: (Int) -> Unit,
) {
    val allYears = remember { (BengaliCalendarEngine.MIN_YEAR..BengaliCalendarEngine.MAX_YEAR).toList() }
    var filterText by remember { mutableStateOf("") }
    val visibleYears = remember(filterText) {
        val q = filterText.trim()
        if (q.isBlank()) allYears
        else allYears.filter { yr ->
            yr.toString().contains(q) || BengaliCalendarEngine.getBengaliYearRangeLabel(yr).contains(q)
        }
    }
    val gridState = rememberLazyGridState()
    LaunchedEffect(Unit) {
        val idx = allYears.indexOf(currentYear).coerceAtLeast(0)
        gridState.scrollToItem((idx - 6).coerceAtLeast(0))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Select Year (1900–2100)", fontWeight = FontWeight.Bold)
                Text(
                    text = "English & Bengali year (বঙ্গাব্দ)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = filterText,
                    onValueChange = { filterText = it },
                    label = { Text("Search year (e.g. 1971, 2026, ১৪৩৩)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calendar_year_search_input"),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val quickYears = listOf(1900, 1947, 1971, 2000, 2026, 2050, 2075, 2100)
                    items(quickYears) { yr ->
                        FilterChip(
                            selected = yr == currentYear,
                            onClick = { onSelectYear(yr) },
                            label = { Text(yr.toString()) },
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        )
                    }
                }
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                ) {
                    items(visibleYears, key = { it }) { yr ->
                        val isSelected = yr == currentYear
                        val bnRange = BengaliCalendarEngine.getBengaliYearRangeLabel(yr)
                        Surface(
                            onClick = { onSelectYear(yr) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .testTag("calendar_pick_year_$yr"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = yr.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                Text(
                                    text = bnRange,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("Close")
            }
        },
    )
}

private fun clampCalendarDate(date: AppDate): AppDate {
    val year = BengaliCalendarEngine.clampYear(date.year)
    val month = date.month.coerceIn(1, 12)
    val maxDay = AppDate.of(year, month, 1)?.lengthOfMonth() ?: 28
    val day = date.dayOfMonth.coerceIn(1, maxDay)
    return AppDate.of(year, month, day) ?: AppDate(year, month, 1)
}
