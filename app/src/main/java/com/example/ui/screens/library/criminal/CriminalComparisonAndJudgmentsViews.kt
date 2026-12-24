package com.example.ui.screens.library.criminal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.domain.library.CriminalLawDataset
import com.example.domain.library.CriminalLawSearchEngine
import com.example.domain.library.LegalJudgmentRecord
import com.example.domain.library.LegalMappingRecord
import com.example.domain.library.MappingCardinality
import com.example.domain.library.MappingChangeType
import com.example.domain.library.MappingPairType
import com.example.ui.screens.library.LibraryBadgePill

@Composable
fun OldNewComparisonSection(
    dataset: CriminalLawDataset,
    includeDrafts: Boolean,
    onOpenSectionById: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var pairFilter by remember { mutableStateOf("All") }
    var changeFilter by remember { mutableStateOf("All") }
    var cardinalityFilter by remember { mutableStateOf("All") }

    val results = remember(dataset, query, pairFilter, changeFilter, cardinalityFilter, includeDrafts) {
        CriminalLawSearchEngine.filterMappings(
            dataset = dataset,
            query = query,
            pairFilter = pairFilter,
            changeFilter = changeFilter,
            cardinalityFilter = cardinalityFilter,
            includeDrafts = includeDrafts,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search IPC 302, BNS 103, 41A, 65B, চুরি...") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("crim_comp_search_input"),
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("All" to "All Pairs", "IPC_BNS" to "IPC ↔ BNS", "CrPC_BNSS" to "CrPC ↔ BNSS", "IEA_BSA" to "IEA ↔ BSA")
                .forEach { (code, label) ->
                    FilterChip(
                        selected = pairFilter == code,
                        onClick = { pairFilter = code },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("crim_comp_pair_$code"),
                    )
                }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("All", "unchanged", "modified", "newly_introduced", "deleted", "partially_incorporated")
                .forEach { code ->
                    val label = if (code == "All") "All Changes" else MappingChangeType.fromCode(code).label
                    FilterChip(
                        selected = changeFilter == code,
                        onClick = { changeFilter = code },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    )
                }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("All" to "Any Cardinality", "one_to_one" to "1 : 1", "one_to_many" to "1 : Many", "many_to_one" to "Many : 1")
                .forEach { (code, label) ->
                    FilterChip(
                        selected = cardinalityFilter == code,
                        onClick = { cardinalityFilter = code },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    )
                }
        }

        Text(
            text = "${results.size} mapping(s) • Never assumes identical section numbers mean identical provisions",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (results.isEmpty()) {
            EmptyTabNotice("No mappings match your filter. Add more IPC/CrPC/IEA ↔ BNS/BNSS/BSA links via Admin & Cloud Sync.")
        } else {
            results.forEach { m ->
                MappingCompactCard(
                    mapping = m,
                    onOpenOld = m.oldSectionId.takeIf { it.isNotBlank() }?.let { id -> { onOpenSectionById(id) } },
                    onOpenNew = m.newSectionId.takeIf { it.isNotBlank() }?.let { id -> { onOpenSectionById(id) } },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MappingCompactCard(
    mapping: LegalMappingRecord,
    onOpenOld: (() -> Unit)? = null,
    onOpenNew: (() -> Unit)? = null,
) {
    val changeLabel = MappingChangeType.fromCode(mapping.changeType).label
    val cardLabel = MappingCardinality.fromCode(mapping.relationCardinality).label
    val pairLabel = MappingPairType.fromCode(mapping.pairType).label
    val changeColor = when (mapping.changeType) {
        "newly_introduced" -> Color(0xFF2E6B4F)
        "deleted" -> Color(0xFFA22C34)
        "unchanged" -> Color(0xFF1A4F8B)
        else -> Color(0xFF8C5D19)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth().testTag("crim_mapping_${mapping.id}"),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LibraryBadgePill(pairLabel, Color(0xFF456280))
                LibraryBadgePill(changeLabel, changeColor)
                LibraryBadgePill(cardLabel, Color(0xFF5D4C86))
                LibraryBadgePill(
                    if (mapping.verificationStatus == "verified") "Verified" else "Unverified",
                    if (mapping.verificationStatus == "verified") Color(0xFF2E6B4F) else Color(0xFF9E5A16),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, tint = changeColor, modifier = Modifier.size(20.dp))
                Text(
                    text = "${mapping.oldActId.substringBefore("_").uppercase()} ${mapping.oldSectionNumber.ifBlank { "—" }}  ↔  ${mapping.newActId.substringBefore("_").uppercase()} ${mapping.newSectionNumber.ifBlank { "—" }}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (mapping.oldProvisionSummary.isNotBlank()) {
                Text("Old: ${mapping.oldProvisionSummary}", style = MaterialTheme.typography.bodySmall)
            }
            if (mapping.newProvisionSummary.isNotBlank()) {
                Text("New: ${mapping.newProvisionSummary}", style = MaterialTheme.typography.bodySmall)
            }
            HorizontalDivider()
            Text(mapping.changeExplanationEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (mapping.changeExplanationBn.isNotBlank()) {
                Text(mapping.changeExplanationBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            if (mapping.punishmentProcedureChanges.isNotBlank()) {
                Text("Changes in punishment/procedure: ${mapping.punishmentProcedureChanges}", style = MaterialTheme.typography.labelSmall)
            }
            if (onOpenOld != null || onOpenNew != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    onOpenOld?.let {
                        OutlinedButton(onClick = it, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text("Open Old", maxLines = 1)
                        }
                    }
                    onOpenNew?.let {
                        OutlinedButton(onClick = it, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text("Open New", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LandmarkJudgmentsSection(
    dataset: CriminalLawDataset,
    includeDrafts: Boolean,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var eraFilter by remember { mutableStateOf("All") }
    var actFilter by remember { mutableStateOf("All") }

    val results = remember(dataset, query, eraFilter, actFilter, includeDrafts) {
        CriminalLawSearchEngine.filterJudgments(
            dataset = dataset,
            query = query,
            eraFilter = eraFilter,
            actCodeFilter = actFilter,
            includeDrafts = includeDrafts,
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search case name, citation, court, ratio...") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("crim_judgment_search_input"),
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("All" to "All Eras", "old_law" to "Old Law Rulings", "new_law" to "New Law (2024+)")
                .forEach { (code, label) ->
                    FilterChip(
                        selected = eraFilter == code,
                        onClick = { eraFilter = code },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    )
                }
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("All", "BNS", "BNSS", "BSA", "IPC", "CrPC", "IEA").forEach { code ->
                FilterChip(
                    selected = actFilter == code,
                    onClick = { actFilter = code },
                    label = { Text(code, maxLines = 1) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                )
            }
        }
        Text("${results.size} verified judgment(s)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (results.isEmpty()) {
            EmptyTabNotice("No judgments match your query. Add verified SC/HC judgments from Admin & Cloud Sync.")
        } else {
            results.forEach { j ->
                JudgmentCompactCard(j, onOpenUrl = { url -> openExternalUrl(context, url, onMessage) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JudgmentCompactCard(
    judgment: LegalJudgmentRecord,
    onOpenUrl: (String) -> Unit,
) {
    val isOld = judgment.lawEra == "old_law"
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("crim_judgment_${judgment.id}"),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LibraryBadgePill(
                    text = if (isOld) "Old Law Judgment" else "New Law Judgment",
                    color = if (isOld) Color(0xFF5D4C86) else Color(0xFF2E6B4F),
                )
                judgment.relatedActCodes.forEach { LibraryBadgePill(it, actColorFor(it)) }
                LibraryBadgePill(
                    if (judgment.verificationStatus == "verified") "Verified" else "Unverified",
                    if (judgment.verificationStatus == "verified") Color(0xFF2E6B4F) else Color(0xFF9E5A16),
                )
            }
            Text(judgment.caseName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                "${judgment.citation} • ${judgment.courtName} • ${judgment.judgmentDate}" +
                    judgment.caseNumber.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (judgment.facts.isNotBlank()) Text("Facts: ${judgment.facts}", style = MaterialTheme.typography.bodySmall)
            if (judgment.legalIssues.isNotBlank()) Text("Issues: ${judgment.legalIssues}", style = MaterialTheme.typography.bodySmall)
            Text("Decision: ${judgment.decision}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text("Ratio: ${judgment.ratioPrinciple}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            if (judgment.ratioPrincipleBn.isNotBlank()) {
                Text(judgment.ratioPrincipleBn, style = MaterialTheme.typography.bodySmall)
            }
            if (judgment.relevantParagraphs.isNotBlank()) {
                Text("Relevant Paras: ${judgment.relevantParagraphs}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (judgment.officialSourceUrl.isNotBlank()) {
                OutlinedButton(
                    onClick = { onOpenUrl(judgment.officialSourceUrl) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Official Judgment Source", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
