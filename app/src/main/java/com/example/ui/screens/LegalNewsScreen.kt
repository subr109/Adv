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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.news.LegalNewsCategory
import com.example.domain.news.LegalNewsFeedResult
import com.example.domain.news.LegalNewsItem
import com.example.domain.news.LegalNewsRepository
import com.example.notifications.WhatsAppAppPreference
import com.example.notifications.WhatsAppHearingReminderHelper
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.WhatsAppEmerald
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val NEWS_AUTO_REFRESH_INTERVAL_MS = 5 * 60_000L

@Composable
fun LegalNewsScreen(
    bookmarkedIds: Set<String> = emptySet(),
    onToggleBookmark: (String) -> Unit = {},
    onOpenImportantLinks: () -> Unit = {},
    waAppPreference: WhatsAppAppPreference = WhatsAppAppPreference.AUTO,
    fetcher: suspend (LegalNewsCategory) -> LegalNewsFeedResult = LegalNewsRepository::fetchLiveNews,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(LegalNewsCategory.LATEST) }
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showBookmarksOnly by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }

    var isLoading by remember { mutableStateOf(true) }
    var feedItems by remember { mutableStateOf<List<LegalNewsItem>>(emptyList()) }
    var lastUpdatedMillis by remember { mutableStateOf(0L) }
    var feedError by remember { mutableStateOf<String?>(null) }

    // Fetch live news immediately on category switch / manual refresh and auto-refresh every 5 min
    LaunchedEffect(selectedCategory, refreshTick) {
        while (true) {
            isLoading = feedItems.isEmpty() || refreshTick > 0
            feedError = null
            val res = runCatching { fetcher(selectedCategory) }.getOrNull()
            if (res != null) {
                feedItems = res.items
                lastUpdatedMillis = res.fetchedAtMillis
                feedError = if (res.items.isEmpty() && res.errors.isNotEmpty()) {
                    "Could not reach live legal news feeds. Check internet and retry."
                } else {
                    null
                }
            } else {
                feedError = "Unable to load live news right now."
            }
            isLoading = false
            delay(NEWS_AUTO_REFRESH_INTERVAL_MS)
        }
    }

    val visibleItems = remember(feedItems, searchQuery, showBookmarksOnly, bookmarkedIds) {
        val q = searchQuery.trim().lowercase()
        feedItems.filter { item ->
            val matchesBookmark = !showBookmarksOnly || bookmarkedIds.contains(item.id)
            val matchesSearch = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.source.lowercase().contains(q) ||
                item.summary.lowercase().contains(q)
            matchesBookmark && matchesSearch
        }
    }

    val lastUpdatedLabel = remember(lastUpdatedMillis) {
        if (lastUpdatedMillis <= 0L) ""
        else "Live • Updated " + SimpleDateFormat("hh:mm a", Locale.US).format(Date(lastUpdatedMillis))
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header Action Row matching screenshot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Legal News",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (lastUpdatedLabel.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(Color(0xFF16A34A), CircleShape)
                        )
                        Text(
                            text = lastUpdatedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            IconButton(
                onClick = { searchExpanded = !searchExpanded },
                modifier = Modifier.testTag("news_search_toggle_btn"),
            ) {
                Icon(
                    imageVector = if (searchExpanded) Icons.Filled.Close else Icons.Filled.Search,
                    contentDescription = "Search legal news",
                )
            }
            IconButton(
                onClick = { refreshTick++ },
                modifier = Modifier.testTag("news_refresh_btn"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Refresh live legal news",
                )
            }
            IconButton(
                onClick = { showBookmarksOnly = !showBookmarksOnly },
                modifier = Modifier.testTag("news_bookmarks_btn"),
            ) {
                Icon(
                    imageVector = if (showBookmarksOnly) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = "Show bookmarked news",
                    tint = if (showBookmarksOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        if (searchExpanded) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search judgments, High Courts, sources...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("news_search_input"),
            )
        }

        // Category Chips + Important Links shortcut
        LazyRow(
            modifier = Modifier.testTag("news_category_row"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(LegalNewsCategory.entries) { category ->
                val selected = selectedCategory == category
                FilterChip(
                    selected = selected,
                    onClick = {
                        if (selectedCategory != category) {
                            selectedCategory = category
                            feedItems = emptyList()
                            isLoading = true
                        }
                    },
                    label = { Text(category.label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.testTag("news_cat_${category.name.lowercase()}"),
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = onOpenImportantLinks,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text("Important Links", maxLines = 1) },
                    modifier = Modifier.testTag("news_important_links_btn"),
                )
            }
        }

        when {
            isLoading && feedItems.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Fetching live ${selectedCategory.label.lowercase()}...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            feedError != null && feedItems.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ElevatedCard(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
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
                                modifier = Modifier.size(36.dp),
                            )
                            Text(
                                text = feedError.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Button(
                                onClick = { refreshTick++ },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("news_retry_btn"),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Retry Live Feed")
                            }
                        }
                    }
                }
            }
            visibleItems.isEmpty() -> {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = if (showBookmarksOnly) Icons.Filled.BookmarkBorder else Icons.Filled.Gavel,
                        message = if (showBookmarksOnly) {
                            "No saved legal news bookmarks yet."
                        } else {
                            "No articles matched your filter."
                        },
                    )
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("news_grid"),
                ) {
                    items(visibleItems, key = { it.id }) { article ->
                        LegalNewsCard(
                            item = article,
                            isBookmarked = bookmarkedIds.contains(article.id),
                            onOpen = {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.link)).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                }
                            },
                            onToggleBookmark = { onToggleBookmark(article.id) },
                            onWhatsAppShare = {
                                val text = "${article.title}\nSource: ${article.source}\n${article.link}"
                                WhatsAppHearingReminderHelper.openWhatsApp(
                                    context = context,
                                    phone = "",
                                    message = text,
                                    appPreference = waAppPreference,
                                )
                            },
                            onSystemShare = {
                                val text = "${article.title}\n${article.source}\n${article.link}"
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, article.title)
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(sendIntent, "Share legal news").apply {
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

@Composable
private fun LegalNewsCard(
    item: LegalNewsItem,
    isBookmarked: Boolean,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
    onWhatsAppShare: () -> Unit,
    onSystemShare: () -> Unit,
) {
    ElevatedCard(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("news_card_${item.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (item.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                )
            } else {
                val (c1, c2) = categoryGradient(item.category)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .background(Brush.linearGradient(listOf(c1, c2)))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = item.category.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Gavel,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = item.source,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.summary.isNotBlank()) {
                    Text(
                        text = item.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 4.dp, bottom = 4.dp),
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
                    maxLines = 1,
                )
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("news_bookmark_${item.id}"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark article",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onWhatsAppShare,
                    modifier = Modifier.testTag("news_wa_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "Share on WhatsApp",
                        tint = WhatsAppEmerald,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onSystemShare,
                    modifier = Modifier.testTag("news_share_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share article",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

private fun categoryGradient(cat: LegalNewsCategory): Pair<Color, Color> = when (cat) {
    LegalNewsCategory.LATEST -> Color(0xFF13273F) to Color(0xFF2563EB)
    LegalNewsCategory.SUPREME_COURT -> Color(0xFF1E3A5F) to Color(0xFFB48C3E)
    LegalNewsCategory.HIGH_COURTS -> Color(0xFF0F766E) to Color(0xFF0284C7)
    LegalNewsCategory.JUDGMENTS -> Color(0xFF4C1D95) to Color(0xFF7C3AED)
    LegalNewsCategory.CONSUMER_CASES -> Color(0xFFB45309) to Color(0xFFD97706)
    LegalNewsCategory.AIBE_RECRUITMENTS -> Color(0xFF15803D) to Color(0xFF0D9488)
}
