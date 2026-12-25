package com.example.domain.library

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object PopularActsRepository {
    private const val PREFS_NAME = "popular_acts_prefs"
    private val cache = mutableMapOf<String, PopularActDataset>()

    fun loadDataset(context: Context, actId: String): PopularActDataset? {
        cache[actId]?.let { return it }
        val meta = PopularActsCatalog.findById(actId) ?: return null
        if (meta.routeType != PopularActRouteType.GENERIC) return null

        val raw = runCatching {
            context.assets.open(meta.assetFile).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull() ?: return null

        val parsed = runCatching { parseDataset(raw, actId) }.getOrNull() ?: return null
        cache[actId] = parsed
        return parsed
    }

    private fun parseDataset(raw: String, fallbackId: String): PopularActDataset {
        val root = JSONObject(raw)
        val actId = root.optString("id", fallbackId)
        val chaptersArr = root.optJSONArray("chapters") ?: JSONArray()
        val chapters = ArrayList<PopularActChapter>(chaptersArr.length())
        for (i in 0 until chaptersArr.length()) {
            val c = chaptersArr.getJSONObject(i)
            chapters.add(
                PopularActChapter(
                    code = c.optString("code"),
                    range = c.optString("range"),
                    titleEn = c.optString("titleEn"),
                    titleBn = c.optString("titleBn"),
                    titleHi = c.optString("titleHi"),
                )
            )
        }

        val sectionsArr = root.optJSONArray("sections") ?: JSONArray()
        val sections = ArrayList<PopularActSection>(sectionsArr.length())
        for (i in 0 until sectionsArr.length()) {
            val s = sectionsArr.getJSONObject(i)
            val tagsArr = s.optJSONArray("tags") ?: JSONArray()
            val tags = ArrayList<String>(tagsArr.length())
            for (t in 0 until tagsArr.length()) {
                val tag = tagsArr.optString(t).trim()
                if (tag.isNotEmpty()) tags.add(tag)
            }
            sections.add(
                PopularActSection(
                    actId = actId,
                    section = s.optString("section"),
                    chapter = s.optString("chapter"),
                    title = s.optString("title"),
                    en = s.optString("en"),
                    bn = s.optString("bn"),
                    hi = s.optString("hi"),
                    reference = s.optString("reference"),
                    crossRef = s.optString("crossRef"),
                    tags = tags,
                )
            )
        }

        return PopularActDataset(
            id = actId,
            code = root.optString("code"),
            year = root.optString("year"),
            title = root.optString("title"),
            titleBn = root.optString("titleBn"),
            titleHi = root.optString("titleHi"),
            citation = root.optString("citation"),
            effectiveDate = root.optString("effectiveDate"),
            category = root.optString("category", "Central"),
            indiaCodeUrl = root.optString("indiaCodeUrl"),
            statusNote = root.optString("statusNote"),
            chapters = chapters,
            sections = sections,
        )
    }

    fun filterSections(
        dataset: PopularActDataset,
        query: String,
        chapterCode: String? = null,
        selectedTag: String? = null,
        onlyBookmarked: Boolean = false,
        bookmarks: Set<String> = emptySet(),
    ): List<PopularActSection> {
        val chapterTitleMap = dataset.chapters.associate { it.code to it.titleEn }
        val q = query.trim().lowercase()
        val normalized = q
            .removePrefix("section ")
            .removePrefix("sec ")
            .removePrefix("s.")
            .removePrefix("s ")
            .trim()

        val filtered = dataset.sections.filter { sec ->
            val matchChap = chapterCode == null || sec.chapter == chapterCode
            val matchTag = selectedTag == null || sec.tags.any { it.equals(selectedTag, ignoreCase = true) }
            val matchBm = !onlyBookmarked || bookmarks.contains(sec.section)
            val matchQ = sec.matchesQuery(query, chapterTitleMap[sec.chapter].orEmpty())
            matchChap && matchTag && matchBm && matchQ
        }

        if (normalized.isEmpty()) return filtered

        return filtered.sortedBy { sec ->
            val s = sec.section.lowercase()
            when {
                s == normalized -> 0
                s.startsWith(normalized) -> 1
                sec.title.lowercase().startsWith(normalized) -> 2
                else -> 3
            }
        }
    }

    fun availableTags(dataset: PopularActDataset): List<String> =
        dataset.sections.flatMap { it.tags }.distinct().sortedBy { tagOrder(it) }

    private fun tagOrder(tag: String): Int = when (tag.uppercase()) {
        "HIGH_IMPACT" -> 0
        "BAIL" -> 1
        "LANDMARK_SC" -> 2
        "DIGITAL_EVIDENCE" -> 3
        "AMENDED" -> 4
        "REPEALED" -> 5
        else -> 9
    }

    fun getBookmarks(context: Context, actId: String): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet("bm_$actId", emptySet())?.toSet() ?: emptySet()
    }

    fun toggleBookmark(context: Context, actId: String, section: String): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val updated = getBookmarks(context, actId).toMutableSet()
        if (!updated.add(section)) updated.remove(section)
        prefs.edit().putStringSet("bm_$actId", updated).apply()
        return updated.toSet()
    }
}
