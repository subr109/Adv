package com.example.ui.screens.library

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.audio.rememberLegalAudioReader
import com.example.core.i18n.AppLanguage
import com.example.domain.library.ConstitutionArticle
import com.example.domain.library.ConstitutionData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConstitutionScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val audioReader = rememberLegalAudioReader()
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Articles, 1 = Amendments
    var query by remember { mutableStateOf("") }
    var selectedPart by remember { mutableStateOf("All") }
    var activeArticle by remember { mutableStateOf<ConstitutionArticle?>(null) }

    val filteredArticles = remember(query, selectedPart) {
        ConstitutionData.searchArticles(query, selectedPart)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "ভারতীয় সংবিধান (আপডেটেড)"
                                AppLanguage.HINDI -> "भारतीय संविधान (अद्यतन)"
                                AppLanguage.ENGLISH -> "Constitution of India"
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Text(
                            text = "Updated up to 106th Amendment (2023) • EN / BN / HI",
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
                        modifier = Modifier.testTag("constitution_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TabRow(
                selectedTabIndex = activeTab,
                modifier = Modifier.widthIn(max = 720.dp),
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Articles (${ConstitutionData.articles.size})") },
                    modifier = Modifier.testTag("const_tab_articles"),
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Amendments (${ConstitutionData.amendments.size})") },
                    modifier = Modifier.testTag("const_tab_amendments"),
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    LibraryLanguageBar(selected = language, onSelect = onLanguageChange)
                }

                if (activeTab == 0) {
                    item {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            label = { Text("Search Article or Constitutional topic") },
                            placeholder = { Text("e.g. 14, 19, 21, 32, 226, Preamble, রিট") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { query = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("const_search_input"),
                        )
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ConstitutionData.parts) { part ->
                                FilterChip(
                                    selected = selectedPart == part,
                                    onClick = { selectedPart = part },
                                    label = { Text(part, maxLines = 1) },
                                    modifier = Modifier.minimumInteractiveComponentSize(),
                                )
                            }
                        }
                    }

                    items(filteredArticles, key = { it.id }) { art ->
                        ElevatedCard(
                            onClick = { activeArticle = art },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("const_art_${art.id}"),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        LibraryBadgePill(art.articleNo, Color(0xFF9C2F39))
                                        LibraryBadgePill(art.part.substringAfter("• ").trim(), MaterialTheme.colorScheme.secondary)
                                    }
                                    Icon(
                                        Icons.Filled.VolumeUp,
                                        contentDescription = "Audio available",
                                        tint = Color(0xFF9C2F39),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Text(art.title.get(language), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = art.summary.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                } else {
                    items(ConstitutionData.amendments, key = { it.number }) { amd ->
                        ElevatedCard(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LibraryBadgePill("${amd.number} Amendment", Color(0xFF9C2F39))
                                    LibraryBadgePill(amd.year, MaterialTheme.colorScheme.secondary)
                                }
                                Text(amd.title.get(language), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(amd.impact.get(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                AudioReadControlBar(
                                    itemId = "amd_${amd.number}",
                                    audioReader = audioReader,
                                    language = language,
                                    textToRead = "${amd.number} Amendment, ${amd.year}. ${amd.title.get(language)}. ${amd.impact.get(language)}",
                                    playLabel = "Listen",
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    activeArticle?.let { art ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                audioReader.stop()
                activeArticle = null
            },
            sheetState = sheetState,
        ) {
            val speech = remember(art, language) {
                "${art.articleNo}. ${art.title.get(language)}. ${art.details.get(language)}" +
                    if (art.landmarkCase.isNotBlank()) " Landmark case: ${art.landmarkCase}." else ""
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LibraryLanguageBar(selected = language, onSelect = onLanguageChange)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = Color(0xFF9C2F39))
                    LibraryBadgePill(art.articleNo, Color(0xFF9C2F39))
                    LibraryBadgePill(art.part, MaterialTheme.colorScheme.secondary)
                }
                Text(art.title.get(language), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                AudioReadControlBar(
                    itemId = art.id,
                    audioReader = audioReader,
                    language = language,
                    textToRead = speech,
                )
                Text(
                    text = art.details.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.18f,
                )
                if (art.landmarkCase.isNotBlank()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Landmark Case: ${art.landmarkCase}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
