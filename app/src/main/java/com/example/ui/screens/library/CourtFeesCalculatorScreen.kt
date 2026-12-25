package com.example.ui.screens.library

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.audio.rememberLegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.documents.DraftPdfExporter
import com.example.domain.library.CourtFeeState
import com.example.domain.library.CourtFeeSuitType
import com.example.domain.library.CourtFeesCalculator
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourtFeesCalculatorScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val audioReader = rememberLegalAudioReader()

    var showSchedule by remember { mutableStateOf(false) }
    var selectedState by remember { mutableStateOf(CourtFeeState.WEST_BENGAL) }
    var selectedSuitType by remember { mutableStateOf(CourtFeeSuitType.MONEY_RECOVERY) }
    var valuationInput by remember { mutableStateOf("500000") }
    var scheduleQuery by remember { mutableStateOf("") }

    val parsedValuation = valuationInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val result = remember(selectedState, selectedSuitType, parsedValuation) {
        CourtFeesCalculator.calculate(selectedState, selectedSuitType, parsedValuation)
    }

    val filteredSchedule = remember(scheduleQuery) {
        val q = scheduleQuery.trim().lowercase()
        if (q.isEmpty()) {
            CourtFeesCalculator.fixedSchedule
        } else {
            CourtFeesCalculator.fixedSchedule.filter {
                it.title.matches(scheduleQuery) ||
                    it.category.lowercase().contains(q) ||
                    it.statuteRef.lowercase().contains(q) ||
                    it.note.lowercase().contains(q)
            }
        }
    }

    val summaryText = remember(result, language) {
        val sb = StringBuilder()
        sb.appendLine("COURT FEE ESTIMATION SUMMARY — ${result.state.displayName}")
        sb.appendLine("Act: ${result.state.actCitation}")
        sb.appendLine("Suit / Proceeding: ${result.suitType.title.get(language)} (${result.suitType.statuteTag})")
        sb.appendLine("Claim / Suit Valuation: ₹${CourtFeesCalculator.formatInr(result.valuation)}")
        sb.appendLine("Estimated Court Fee: ₹${CourtFeesCalculator.formatInr(result.estimatedFee)}")
        if (result.lokAdalatRefund > 0L) {
            sb.appendLine("Sec. 16 Refund (Lok Adalat / Sec. 89 CPC): ₹${CourtFeesCalculator.formatInr(result.lokAdalatRefund)}")
        }
        sb.appendLine("Suggested Forum: ${result.forumSuggestion}")
        sb.appendLine()
        sb.appendLine("Slab Breakdown:")
        result.slabs.forEach { slab ->
            sb.appendLine("• ${slab.label}: ₹${CourtFeesCalculator.formatInr(slab.amount)}")
        }
        sb.appendLine()
        sb.appendLine("Note: ${result.note}")
        sb.toString().trim()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "কোর্ট ফি ক্যালকুলেটর"
                                AppLanguage.HINDI -> "कोर्ट फीस कैलकुलेटर"
                                AppLanguage.ENGLISH -> "Court Fees Calculator"
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "11 State/Central Acts • CPA 2019 • Fixed Schedule",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            audioReader.stop()
                            onBack()
                        },
                        modifier = Modifier.testTag("cf_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("cf_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    LibraryLanguageBar(selected = language, onSelect = onLanguageChange)
                }

                // Mode Switch
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = !showSchedule,
                            onClick = { showSchedule = false },
                            leadingIcon = { Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = {
                                Text(
                                    when (language) {
                                        AppLanguage.BANGLA -> "ফি হিসাব"
                                        AppLanguage.HINDI -> "फीस गणना"
                                        AppLanguage.ENGLISH -> "Fee Calculator"
                                    },
                                    maxLines = 1,
                                )
                            },
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("cf_mode_calc"),
                        )
                        FilterChip(
                            selected = showSchedule,
                            onClick = { showSchedule = true },
                            leadingIcon = { Icon(Icons.Filled.AccountBalance, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = {
                                Text(
                                    when (language) {
                                        AppLanguage.BANGLA -> "নির্দিষ্ট ফি তালিকা"
                                        AppLanguage.HINDI -> "निश्चित फीस सूची"
                                        AppLanguage.ENGLISH -> "Fixed Schedule"
                                    },
                                    maxLines = 1,
                                )
                            },
                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("cf_mode_schedule"),
                        )
                    }
                }

                if (!showSchedule) {
                    // Result Hero Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth().testTag("cf_result_card"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFF0F3B3E), Color(0xFF1A5E63))
                                        )
                                    )
                                    .padding(18.dp),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.BANGLA -> "আনুমানিক কোর্ট ফি (${selectedState.displayName})"
                                            AppLanguage.HINDI -> "अनुमानित कोर्ट फीस (${selectedState.displayName})"
                                            AppLanguage.ENGLISH -> "Estimated Court Fee (${selectedState.displayName})"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFFC6EFEA),
                                    )
                                    Text(
                                        text = "₹ ${CourtFeesCalculator.formatInr(result.estimatedFee)}",
                                        style = MaterialTheme.typography.displaySmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.testTag("cf_estimated_fee_text"),
                                    )
                                    Text(
                                        text = result.state.actCitation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFE0F7F5),
                                    )
                                    if (result.lokAdalatRefund > 0L) {
                                        Surface(
                                            color = Color(0x33FFFFFF),
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Text(
                                                text = "Lok Adalat / Sec. 89 CPC 100% Refund: ₹${CourtFeesCalculator.formatInr(result.lokAdalatRefund)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFFFDE68A),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Forum: ${result.forumSuggestion}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.92f),
                                    )
                                }
                            }
                        }
                    }

                    // Valuation Input + Quick Chips
                    item {
                        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "মামলার দাবি / মূল্য (₹)"
                                        AppLanguage.HINDI -> "वाद / दावा मूल्य (₹)"
                                        AppLanguage.ENGLISH -> "Suit / Claim Valuation (₹)"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                OutlinedTextField(
                                    value = valuationInput,
                                    onValueChange = { raw -> valuationInput = raw.filter { it.isDigit() }.take(12) },
                                    label = { Text("Enter amount in INR (₹)") },
                                    prefix = { Text("₹ ") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    trailingIcon = {
                                        if (valuationInput.isNotEmpty()) {
                                            IconButton(onClick = { valuationInput = "" }) {
                                                Icon(Icons.Filled.Close, contentDescription = "Clear amount")
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("cf_valuation_input"),
                                )
                                val presets = listOf(
                                    "₹50K" to "50000",
                                    "₹1L" to "100000",
                                    "₹5L" to "500000",
                                    "₹10L" to "1000000",
                                    "₹25L" to "2500000",
                                    "₹50L" to "5000000",
                                    "₹1Cr" to "10000000",
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(presets) { (label, value) ->
                                        FilterChip(
                                            selected = valuationInput == value,
                                            onClick = { valuationInput = value },
                                            label = { Text(label) },
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("cf_preset_$value"),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // State / Act Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "রাজ্য / কোর্ট ফি আইন নির্বাচন করুন"
                                    AppLanguage.HINDI -> "राज्य / कोर्ट फीस अधिनियम चुनें"
                                    AppLanguage.ENGLISH -> "Select State / Court-fees Act"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CourtFeeState.entries) { st ->
                                    FilterChip(
                                        selected = selectedState == st,
                                        onClick = { selectedState = st },
                                        label = { Text(st.displayName) },
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("cf_state_${st.id}"),
                                    )
                                }
                            }
                        }
                    }

                    // Suit Type Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "মামলার ধরণ নির্বাচন করুন"
                                    AppLanguage.HINDI -> "वाद / प्रकरण प्रकार चुनें"
                                    AppLanguage.ENGLISH -> "Select Suit / Proceeding Type"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CourtFeeSuitType.entries) { st ->
                                    FilterChip(
                                        selected = selectedSuitType == st,
                                        onClick = { selectedSuitType = st },
                                        label = { Text(st.title.get(language), maxLines = 1) },
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("cf_suit_${st.id}"),
                                    )
                                }
                            }
                        }
                    }

                    // Actions: PDF, Copy, Share
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = {
                                    val pdf = DraftPdfExporter.exportAndSharePdf(
                                        context = context,
                                        title = "Court Fee Calculation - ${selectedState.displayName}",
                                        body = summaryText,
                                    )
                                    scope.launch {
                                        if (pdf.isSuccess) {
                                            snackbarHostState.showSnackbar("Court fee summary PDF created.")
                                        } else {
                                            snackbarHostState.showSnackbar("PDF export failed: ${pdf.exceptionOrNull()?.message.orEmpty()}")
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("cf_pdf_btn"),
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export PDF", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    DraftPdfExporter.copyToClipboard(context, "Court Fee Summary", summaryText)
                                    scope.launch { snackbarHostState.showSnackbar("Calculation copied to clipboard.") }
                                },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("cf_copy_btn"),
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = {
                                    DraftPdfExporter.sharePlainText(context, "Court Fee Calculation", summaryText)
                                },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("cf_share_btn"),
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Audio Summary
                    item {
                        AudioReadControlBar(
                            itemId = "cf_${selectedState.id}_${selectedSuitType.id}",
                            audioReader = audioReader,
                            language = language,
                            textToRead = "Estimated court fee for ${selectedSuitType.title.get(language)} in ${selectedState.displayName} on valuation rupees ${parsedValuation} is rupees ${result.estimatedFee}. ${result.forumSuggestion}.",
                            playLabel = "Listen Summary",
                        )
                    }

                    // Slab Breakdown Card
                    item {
                        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Slab-by-Slab Formula Breakdown",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                result.slabs.forEach { line ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = line.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = "₹${CourtFeesCalculator.formatInr(line.amount)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                                HorizontalDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("Total Estimated Court Fee", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "₹${CourtFeesCalculator.formatInr(result.estimatedFee)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Text(
                                    text = result.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    // Fixed Fee Schedule Tab
                    item {
                        OutlinedTextField(
                            value = scheduleQuery,
                            onValueChange = { scheduleQuery = it },
                            label = { Text("Search fixed court fees") },
                            placeholder = { Text("e.g. Vakalatnama, Writ, Bail, SLP, RTI") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (scheduleQuery.isNotEmpty()) {
                                    IconButton(onClick = { scheduleQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("cf_schedule_search_input"),
                        )
                    }
                    items(filteredSchedule, key = { it.id }) { item ->
                        ElevatedCard(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("cf_fix_${item.id}"),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    LibraryBadgePill(item.category, Color(0xFF0F766E))
                                    Text(
                                        text = item.feeRange,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F766E),
                                    )
                                }
                                Text(
                                    text = item.title.get(language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = item.statuteRef,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = item.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Disclaimer: Slabs are indicative references based on the Court-fees Act, 1870, State Acts, and CPA 2019 Rules (2020). Always confirm exact e-Court Fee / stamp duty with the local filing registry or SHCIL portal before submission.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
