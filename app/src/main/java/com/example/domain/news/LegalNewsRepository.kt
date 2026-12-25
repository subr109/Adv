package com.example.domain.news

import android.text.Html
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * Fetches live Indian legal news from real public HTTPS RSS feeds (Google News India Legal,
 * LiveLaw, Bar & Bench, and Verdictum). No fabricated articles are ever injected.
 */
object LegalNewsRepository {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private const val LIVELAW_RSS = "https://www.livelaw.in/rss/feed"
    private const val BARANDBENCH_RSS = "https://www.barandbench.com/stories.rss"
    private const val VERDICTUM_RSS = "https://www.verdictum.in/rss"

    private fun googleNewsRssUrl(query: String): String =
        "https://news.google.com/rss/search?q=$query&hl=en-IN&gl=IN&ceid=IN:en"

    suspend fun fetchLiveNews(category: LegalNewsCategory): LegalNewsFeedResult = withContext(Dispatchers.IO) {
        val urls = buildList {
            add("Google News" to googleNewsRssUrl(category.googleQuery))
            if (category.includeDirectFeeds) {
                add("LiveLaw" to LIVELAW_RSS)
                add("Bar & Bench" to BARANDBENCH_RSS)
                add("Verdictum" to VERDICTUM_RSS)
            }
        }
        val errors = mutableListOf<String>()
        val results = coroutineScope {
            urls.map { (sourceLabel, url) ->
                async {
                    fetchSingleFeed(url = url, defaultSource = sourceLabel, category = category)
                }
            }.awaitAll()
        }

        val combined = mutableListOf<LegalNewsItem>()
        results.forEachIndexed { idx, res ->
            res.onSuccess { list -> combined.addAll(list) }
                .onFailure { err -> errors.add("${urls[idx].first}: ${err.message ?: "unavailable"}") }
        }

        val now = System.currentTimeMillis()
        val deduped = combined
            .filter { it.title.isNotBlank() && it.link.startsWith("http") }
            .distinctBy { normalizeKey(it.title) }
            .sortedByDescending { it.publishedAtMillis }
            .take(60)
            .map { item -> item.copy(publishedLabel = formatRelativeTime(item.publishedAtMillis, now)) }

        LegalNewsFeedResult(
            items = deduped,
            fetchedAtMillis = now,
            errors = errors,
        )
    }

    internal fun fetchSingleFeed(
        url: String,
        defaultSource: String,
        category: LegalNewsCategory,
    ): Result<List<LegalNewsItem>> = runCatching {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Android) AdvocateDesk/1.1")
            .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            val xml = resp.body?.string().orEmpty()
            parseRssXml(xml = xml, defaultSource = defaultSource, category = category)
        }
    }

    fun parseRssXml(
        xml: String,
        defaultSource: String,
        category: LegalNewsCategory,
        nowMillis: Long = System.currentTimeMillis(),
    ): List<LegalNewsItem> {
        if (xml.isBlank()) return emptyList()
        val items = mutableListOf<LegalNewsItem>()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var insideItem = false
        var title = ""
        var link = ""
        var description = ""
        var pubDate = ""
        var source = defaultSource
        var imageUrl = ""

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.orEmpty().lowercase(Locale.US)
                    when {
                        tag == "item" || tag == "entry" -> {
                            insideItem = true
                            title = ""
                            link = ""
                            description = ""
                            pubDate = ""
                            source = defaultSource
                            imageUrl = ""
                        }
                        insideItem && tag == "title" -> {
                            title = cleanHtmlText(readSafeText(parser))
                        }
                        insideItem && tag == "link" -> {
                            val href = parser.getAttributeValue(null, "href").orEmpty()
                            val text = readSafeText(parser).trim()
                            link = href.ifBlank { text }
                        }
                        insideItem && (tag == "description" || tag == "summary" || tag == "content:encoded" || tag == "content") -> {
                            val raw = readSafeText(parser)
                            if (imageUrl.isBlank()) {
                                imageUrl = extractFirstImageUrl(raw)
                            }
                            if (description.isBlank()) {
                                description = cleanHtmlText(raw).take(260)
                            }
                        }
                        insideItem && (tag == "pubdate" || tag == "published" || tag == "updated" || tag == "dc:date") -> {
                            pubDate = readSafeText(parser).trim()
                        }
                        insideItem && tag == "source" -> {
                            val s = cleanHtmlText(readSafeText(parser))
                            if (s.isNotBlank()) source = s
                        }
                        insideItem && (tag == "media:content" || tag == "media:thumbnail" || tag == "enclosure") -> {
                            val candidate = parser.getAttributeValue(null, "url").orEmpty()
                            if (imageUrl.isBlank() && candidate.startsWith("http")) {
                                imageUrl = candidate
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.orEmpty().lowercase(Locale.US)
                    if (insideItem && (tag == "item" || tag == "entry")) {
                        insideItem = false
                        // Google News titles often end with " - Source Name"
                        val splitSource = extractGoogleNewsTrailingSource(title)
                        val cleanTitle = splitSource.first
                        val resolvedSource = if (source == defaultSource && splitSource.second.isNotBlank()) {
                            splitSource.second
                        } else {
                            source
                        }
                        if (cleanTitle.isNotBlank() && link.isNotBlank()) {
                            val millis = parseDateMillis(pubDate).takeIf { it > 0L } ?: nowMillis
                            items.add(
                                LegalNewsItem(
                                    id = stableId("$cleanTitle|$link"),
                                    title = cleanTitle,
                                    link = link.trim(),
                                    source = resolvedSource,
                                    summary = description.takeIf { !it.equals(cleanTitle, ignoreCase = true) }.orEmpty(),
                                    publishedAtMillis = millis,
                                    publishedLabel = formatRelativeTime(millis, nowMillis),
                                    imageUrl = imageUrl,
                                    category = category,
                                )
                            )
                        }
                    }
                }
            }
            event = parser.next()
        }
        return items
    }

    private fun readSafeText(parser: XmlPullParser): String {
        val sb = StringBuilder()
        var next = parser.next()
        if (next == XmlPullParser.TEXT) {
            sb.append(parser.text.orEmpty())
            parser.nextTag()
        }
        return sb.toString()
    }

    private fun extractFirstImageUrl(html: String): String {
        val match = Regex("""<img[^>]+src=["'](https?://[^"']+)["']""", RegexOption.IGNORE_CASE)
            .find(html)
        return match?.groupValues?.getOrNull(1).orEmpty()
    }

    private fun extractGoogleNewsTrailingSource(rawTitle: String): Pair<String, String> {
        val idx = rawTitle.lastIndexOf(" - ")
        if (idx in 15 until rawTitle.length - 2) {
            val tail = rawTitle.substring(idx + 3).trim()
            if (tail.length in 2..40) {
                return rawTitle.substring(0, idx).trim() to tail
            }
        }
        return rawTitle.trim() to ""
    }

    private fun cleanHtmlText(raw: String): String {
        if (raw.isBlank()) return ""
        val decoded = runCatching {
            Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString()
        }.getOrElse {
            raw.replace(Regex("<[^>]*>"), " ")
        }
        return decoded.replace(Regex("\\s+"), " ").trim()
    }

    internal fun parseDateMillis(raw: String): Long {
        if (raw.isBlank()) return 0L
        val patterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss z",
            "EEE, d MMM yyyy HH:mm:ss Z",
            "EEE, d MMM yyyy HH:mm:ss z",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd HH:mm:ss",
        )
        for (pattern in patterns) {
            val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                if (pattern.contains("'Z'")) timeZone = TimeZone.getTimeZone("UTC")
                isLenient = true
            }
            val parsed = runCatching { sdf.parse(raw.trim())?.time }.getOrNull()
            if (parsed != null && parsed > 0L) return parsed
        }
        return 0L
    }

    fun formatRelativeTime(publishedMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diff = (nowMillis - publishedMillis).coerceAtLeast(0L)
        val mins = diff / 60_000L
        val hrs = mins / 60L
        val days = hrs / 24L
        return when {
            mins < 2L -> "Just now"
            mins < 60L -> "$mins min ago"
            hrs == 1L -> "1 hr ago"
            hrs < 24L -> "$hrs hrs ago"
            days == 1L -> "Yesterday"
            days < 7L -> "$days days ago"
            else -> SimpleDateFormat("dd/MM/yyyy", Locale.US).format(java.util.Date(publishedMillis))
        }
    }

    private fun normalizeKey(title: String): String =
        title.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "").take(60)

    private fun stableId(seed: String): String {
        val md = MessageDigest.getInstance("MD5").digest(seed.toByteArray())
        return md.take(6).joinToString("") { "%02x".format(it) }
    }
}
