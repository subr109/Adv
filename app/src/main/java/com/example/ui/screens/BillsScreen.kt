package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.bills.BillsCatalogData
import com.example.domain.bills.BillsLiveRepository
import com.example.domain.bills.LiveBillFeedResult
import com.example.domain.bills.LiveBillUpdateItem
import com.example.domain.bills.ParliamentBillEntry
import com.example.domain.bills.StateBillEntry
import com.example.ui.components.EmptyStateCard
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val BILLS_AUTO_REFRESH_INTERVAL_MS = 5 * 60_000L

private enum class BillsSegment(val label: String) {
    LIVE("Live Updates"),
    PARLIAMENT("2016–2026 Bills"),
    STATES("State Wise"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillsScreen(
    liveParliamentFetcher: suspend () -> LiveBillFeedResult = BillsLiveRepository::fetchLiveParliamentBills,
    liveStateFetcher: suspend (StateBillEntry) -> LiveBillFeedResult = BillsLiveRepository::fetchLiveStateBills,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var activeSegment by remember { mutableStateOf(BillsSegment.STATES) }
    var refreshTick by remember { mutableIntStateOf(0) }

    // Live parliament bill updates
    var liveLoading by remember { mutableStateOf(true) }
    var liveItems by remember { mutableStateOf<List<LiveBillUpdateItem>>(emptyList()) }
    var liveError by remember { mutableStateOf<String?>(null) }
    var liveUpdatedMillis by remember { mutableStateOf(0L) }

    // Parliament 10-year catalog filters
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var parliamentQuery by remember { mutableStateOf("") }

    // State-wise search & bottom sheet
    var stateQuery by remember { mutableStateOf("") }
    var selectedState by remember { mutableStateOf<StateBillEntry?>(null) }
    var stateLoading by remember { mutableStateOf(false) }
    var stateLiveItems by remember { mutableStateOf<List<LiveBillUpdateItem>>(emptyList()) }
    var stateLiveError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(refreshTick) {
        while (true) {
            liveLoading = liveItems.isEmpty() || refreshTick > 0
            liveError = null
            val res = runCatching { liveParliamentFetcher() }.getOrNull()
            if (res != null) {
                liveItems = res.items
                liveUpdatedMillis = res.fetchedAtMillis
                liveError = res.error
            } else {
                liveError = "Unable to reach live legislative feed."
            }
            liveLoading = false
            delay(BILLS_AUTO_REFRESH_INTERVAL_MS)
        }
    }

    LaunchedEffect(selectedState) {
        val st = selectedState ?: return@LaunchedEffect
        stateLoading = true
        stateLiveItems = emptyList()
        stateLiveError = null
        val res = runCatching { liveStateFetcher(st) }.getOrNull()
        if (res != null) {
            stateLiveItems = res.items
            stateLiveError = res.error
        } else {
            stateLiveError = "Could not load live updates for ${st.name}."
        }
        stateLoading = false
    }

    val years = remember {
        BillsCatalogData.parliamentBillsLast10Years.map { it.year }.distinct().sortedDescending()
    }
    val filteredParliamentBills = remember(selectedYear, parliamentQuery) {
        val q = parliamentQuery.trim().lowercase()
        BillsCatalogData.parliamentBillsLast10Years.filter { bill ->
            val matchesYear = selectedYear == null || bill.year == selectedYear
            val matchesSearch = q.isEmpty() ||
                bill.title.lowercase().contains(q) ||
                bill.billNumber.lowercase().contains(q) ||
                bill.ministry.lowercase().contains(q) ||
                bill.summary.lowercase().contains(q)
            matchesYear && matchesSearch
        }
    }
    val filteredStates = remember(stateQuery) {
        val q = stateQuery.trim().lowercase()
        if (q.isEmpty()) BillsCatalogData.stateBillsDirectory
        else BillsCatalogData.stateBillsDirectory.filter { it.name.lowercase().contains(q) }
    }

    val updatedLabel = remember(liveUpdatedMillis) {
        if (liveUpdatedMillis <= 0L) ""
        else "Live • " + SimpleDateFormat("hh:mm a", Locale.US).format(Date(liveUpdatedMillis))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header Row matching screenshot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bills & Ordinances",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (updatedLabel.isNotBlank()) "Track upcoming legislative changes  •  $updatedLabel"
                        else "Track upcoming legislative changes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { refreshTick++ },
                    modifier = Modifier.testTag("bills_refresh_btn"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh live bill updates")
                }
            }
        }

        // Blue Hero Parliament Bills Card matching Screenshot 3
        item {
            Card(
                onClick = { activeSegment = BillsSegment.PARLIAMENT },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bills_hero_parliament_card"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF1D4ED8), Color(0xFF2563EB))
                            )
                        )
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.2f),
                            ) {
                                Text(
                                    text = "CENTRAL GOVT.",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Text(
                                text = "Parliament Bills",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            Text(
                                text = "Last 10 years (${BillsCatalogData.parliamentBillsLast10Years.size} landmark Acts & Bills) plus live Lok Sabha & Rajya Sabha tracking.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDBEAFE),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.16f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalance,
                                contentDescription = "Parliament Bills",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(14.dp)
                                    .size(30.dp),
                            )
                        }
                    }
                }
            }
        }

        // Segmented Switcher
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                BillsSegment.entries.forEachIndexed { idx, seg ->
                    SegmentedButton(
                        selected = activeSegment == seg,
                        onClick = { activeSegment = seg },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = BillsSegment.entries.size),
                        modifier = Modifier.testTag("bills_tab_${seg.name.lowercase()}"),
                    ) {
                        Text(seg.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        when (activeSegment) {
            BillsSegment.LIVE -> {
                if (liveLoading && liveItems.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = "Loading live Parliament bill updates...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else if (liveItems.isEmpty()) {
                    item {
                        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(32.dp),
                                )
                                Text(
                                    text = liveError ?: "No live bill updates available right now.",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Button(
                                    onClick = { refreshTick++ },
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text("Retry Live Feed")
                                }
                            }
                        }
                    }
                } else {
                    items(liveItems, key = { it.id }) { update ->
                        LiveBillUpdateCard(
                            item = update,
                            onOpen = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(update.link)).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                }
                            },
                            onShare = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, update.title)
                                    putExtra(Intent.EXTRA_TEXT, "${update.title}\n${update.source}\n${update.link}")
                                }
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(sendIntent, "Share bill update").apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                }
                            },
                        )
                    }
                }
            }

            BillsSegment.PARLIAMENT -> {
                item {
                    OutlinedTextField(
                        value = parliamentQuery,
                        onValueChange = { parliamentQuery = it },
                        placeholder = { Text("Search bill name, ministry, act no...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (parliamentQuery.isNotBlank()) {
                                IconButton(onClick = { parliamentQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bills_parliament_search_input"),
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedYear == null,
                                onClick = { selectedYear = null },
                                label = { Text("All (${BillsCatalogData.parliamentBillsLast10Years.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            )
                        }
                        items(years) { year ->
                            FilterChip(
                                selected = selectedYear == year,
                                onClick = { selectedYear = if (selectedYear == year) null else year },
                                label = { Text(year.toString()) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier.testTag("bills_year_$year"),
                            )
                        }
                    }
                }
                if (filteredParliamentBills.isEmpty()) {
                    item {
                        EmptyStateCard(icon = Icons.Filled.Gavel, message = "No Parliament bills matched your search.")
                    }
                } else {
                    items(filteredParliamentBills, key = { it.id }) { bill ->
                        ParliamentBillCard(
                            bill = bill,
                            onOpen = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(bill.officialUrl)).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                }
                            },
                        )
                    }
                }
            }

            BillsSegment.STATES -> {
                item {
                    Text(
                        text = "State Wise Bills",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                item {
                    OutlinedTextField(
                        value = stateQuery,
                        onValueChange = { stateQuery = it },
                        placeholder = { Text("Search state or union territory...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (stateQuery.isNotBlank()) {
                                IconButton(onClick = { stateQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bills_state_search_input"),
                    )
                }
                if (filteredStates.isEmpty()) {
                    item {
                        EmptyStateCard(icon = Icons.Filled.AccountBalance, message = "No states matched your search.")
                    }
                } else {
                    items(filteredStates, key = { it.id }) { state ->
                        StateBillRow(
                            state = state,
                            onClick = { selectedState = state },
                        )
                    }
                }
            }
        }
    }

    selectedState?.let { state ->
        ModalBottomSheet(
            onDismissRequest = { selectedState = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(state.badgeColorHex).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = state.initial,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(state.badgeColorHex),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${state.name} Bills",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Live legislative & ordinance updates",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(state.assemblyUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("state_bills_open_portal_btn"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open Official PRS Portal")
                }

                when {
                    stateLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    stateLiveItems.isEmpty() -> {
                        Text(
                            text = stateLiveError ?: "No recent live bill news found for ${state.name}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(340.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(stateLiveItems.take(15), key = { it.id }) { update ->
                                LiveBillUpdateCard(
                                    item = update,
                                    onOpen = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(update.link)).apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                            )
                                        }
                                    },
                                    onShare = {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${update.title}\n${update.link}")
                                        }
                                        runCatching {
                                            context.startActivity(
                                                Intent.createChooser(sendIntent, "Share bill update").apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParliamentBillCard(
    bill: ParliamentBillEntry,
    onOpen: () -> Unit,
) {
    val statusColor = Color(bill.status.colorHex)
    ElevatedCard(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("parliament_bill_${bill.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = bill.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = bill.year.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = bill.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${bill.billNumber}  •  Ministry of ${bill.ministry}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = bill.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "View official source",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun LiveBillUpdateCard(
    item: LiveBillUpdateItem,
    onOpen: () -> Unit,
    onShare: () -> Unit,
) {
    ElevatedCard(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_bill_${item.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = item.source,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 8.dp),
            )
            if (item.summary.isNotBlank()) {
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = item.publishedLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share bill update",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StateBillRow(
    state: StateBillEntry,
    onClick: () -> Unit,
) {
    val badgeColor = Color(state.badgeColorHex)
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("state_bill_row_${state.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.initial,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                )
            }
            Text(
                text = state.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open ${state.name} bills",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
