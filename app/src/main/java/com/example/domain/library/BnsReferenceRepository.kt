package com.example.domain.library

import android.content.Context
import org.json.JSONObject

object BnsReferenceRepository {
    private const val ASSET_FILE = "bns_2023_sections.json"
    private const val PREFS_NAME = "bns_ref_prefs"
    private const val KEY_BOOKMARKS = "bookmarks_csv"

    @Volatile
    private var cached: BnsReferenceDataset? = null

    fun loadDataset(context: Context): BnsReferenceDataset {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val raw = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = parseJson(raw)
            cached = parsed
            return parsed
        }
    }

    fun parseJson(raw: String): BnsReferenceDataset {
        val root = JSONObject(raw)

        val chaptersArr = root.getJSONArray("chapters")
        val chapters = ArrayList<BnsChapter>(chaptersArr.length())
        for (i in 0 until chaptersArr.length()) {
            val o = chaptersArr.getJSONObject(i)
            chapters.add(
                BnsChapter(
                    number = o.getInt("number"),
                    start = o.getInt("start"),
                    end = o.getInt("end"),
                    titleEn = o.getString("titleEn"),
                    titleBn = o.getString("titleBn"),
                    titleHi = o.getString("titleHi"),
                )
            )
        }

        val mapArr = root.getJSONArray("ipcMappings")
        val mappings = ArrayList<BnsIpcMapping>(mapArr.length())
        for (i in 0 until mapArr.length()) {
            val o = mapArr.getJSONObject(i)
            mappings.add(
                BnsIpcMapping(
                    ipc = o.getString("ipc"),
                    bns = o.getString("bns"),
                    topicEn = o.getString("topicEn"),
                    topicBn = o.getString("topicBn"),
                    topicHi = o.getString("topicHi"),
                )
            )
        }

        val refArr = root.getJSONArray("officialReferences")
        val refs = ArrayList<BnsOfficialReference>(refArr.length())
        for (i in 0 until refArr.length()) {
            val o = refArr.getJSONObject(i)
            refs.add(
                BnsOfficialReference(
                    label = o.getString("label"),
                    url = o.getString("url"),
                )
            )
        }

        val secArr = root.getJSONArray("sections")
        val sections = ArrayList<BnsSectionEntry>(secArr.length())
        for (i in 0 until secArr.length()) {
            val o = secArr.getJSONObject(i)
            val flagsArr = o.optJSONArray("flags")
            val flags = mutableListOf<BnsSectionFlag>()
            if (flagsArr != null) {
                for (j in 0 until flagsArr.length()) {
                    BnsSectionFlag.fromKey(flagsArr.optString(j))?.let(flags::add)
                }
            }
            sections.add(
                BnsSectionEntry(
                    section = o.getInt("section"),
                    chapter = o.getInt("chapter"),
                    title = o.getString("title"),
                    ipc = o.optString("ipc", ""),
                    briefEn = o.getString("en"),
                    briefBn = o.getString("bn"),
                    briefHi = o.getString("hi"),
                    flags = flags,
                    note = o.optString("note", ""),
                )
            )
        }

        return BnsReferenceDataset(
            actTitle = root.getString("actTitle"),
            actTitleBn = root.getString("actTitleBn"),
            actTitleHi = root.getString("actTitleHi"),
            actCitation = root.getString("actCitation"),
            assentDate = root.getString("assentDate"),
            effectiveDate = root.getString("effectiveDate"),
            requestedRangeNoteEn = root.getString("requestedRangeNote"),
            requestedRangeNoteBn = root.getString("requestedRangeNoteBn"),
            requestedRangeNoteHi = root.getString("requestedRangeNoteHi"),
            chapters = chapters,
            ipcMappings = mappings,
            references = refs,
            sections = sections,
        )
    }

    fun filterSections(
        dataset: BnsReferenceDataset,
        query: String = "",
        chapter: Int? = null,
        flag: BnsSectionFlag? = null,
        onlyBookmarked: Boolean = false,
        bookmarks: Set<Int> = emptySet(),
    ): List<BnsSectionEntry> {
        val chTitles = dataset.chapters.associate { it.number to "${it.titleEn} ${it.titleBn} ${it.titleHi}" }
        val q = query.trim().lowercase()
        val cleaned = q
            .removePrefix("bns")
            .removePrefix("section")
            .removePrefix("sec")
            .removePrefix("s.")
            .trim()
        return dataset.sections.filter { sec ->
            if (chapter != null && sec.chapter != chapter) return@filter false
            if (flag != null && !sec.flags.contains(flag)) return@filter false
            if (onlyBookmarked && !bookmarks.contains(sec.section)) return@filter false
            sec.matchesQuery(query, chTitles[sec.chapter].orEmpty())
        }.let { list ->
            if (cleaned.isEmpty()) list
            else list.sortedBy { sec ->
                when {
                    sec.section.toString() == cleaned -> 0
                    sec.ipc.lowercase().split(',', '/', '-', ' ').any { it.trim() == cleaned } -> 1
                    sec.section.toString().startsWith(cleaned) -> 2
                    else -> 3
                }
            }
        }
    }

    fun getBookmarks(context: Context): Set<Int> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BOOKMARKS, "")
            .orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    fun toggleBookmark(context: Context, sectionNo: Int): Set<Int> {
        val current = getBookmarks(context).toMutableSet()
        if (!current.add(sectionNo)) {
            current.remove(sectionNo)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BOOKMARKS, current.sorted().joinToString(","))
            .apply()
        return current
    }
}
