package com.example.domain.bills

import com.example.domain.news.LegalNewsCategory
import com.example.domain.news.LegalNewsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Fetches live Indian Parliament & State Assembly bill/ordinance updates via real HTTPS RSS feeds.
 */
object BillsLiveRepository {

    private fun googleBillsRss(query: String): String =
        "https://news.google.com/rss/search?q=$query&hl=en-IN&gl=IN&ceid=IN:en"

    suspend fun fetchLiveParliamentBills(): LiveBillFeedResult =
        fetchForQuery("India+Parliament+Bill+OR+Ordinance+Lok+Sabha+OR+Rajya+Sabha")

    suspend fun fetchLiveStateBills(state: StateBillEntry): LiveBillFeedResult =
        fetchForQuery(state.searchQuery)

    private suspend fun fetchForQuery(query: String): LiveBillFeedResult = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val result = LegalNewsRepository.fetchSingleFeed(
            url = googleBillsRss(query),
            defaultSource = "Legislative Feed",
            category = LegalNewsCategory.LATEST,
        )
        result.fold(
            onSuccess = { newsItems ->
                LiveBillFeedResult(
                    items = newsItems
                        .sortedByDescending { it.publishedAtMillis }
                        .take(35)
                        .map { item ->
                            LiveBillUpdateItem(
                                id = item.id,
                                title = item.title,
                                link = item.link,
                                source = item.source,
                                summary = item.summary,
                                publishedLabel = LegalNewsRepository.formatRelativeTime(item.publishedAtMillis, now),
                                publishedAtMillis = item.publishedAtMillis,
                            )
                        },
                    fetchedAtMillis = now,
                    error = null,
                )
            },
            onFailure = { err ->
                LiveBillFeedResult(
                    items = emptyList(),
                    fetchedAtMillis = now,
                    error = err.message ?: "Unable to reach live legislative feed right now.",
                )
            },
        )
    }
}
