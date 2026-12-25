package com.example.domain.library

import android.content.Context
import org.json.JSONObject

object IpcReferenceRepository {
    private const val ASSET_FILE = "ipc_1860_sections.json"
    private const val PREFS_NAME = "ipc_ref_prefs"
    private const val KEY_BOOKMARKS = "bookmarks_csv"

    @Volatile
    private var cached: IpcReferenceDataset? = null

    fun loadDataset(context: Context): IpcReferenceDataset {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val raw = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = parseJson(raw)
            cached = parsed
            return parsed
        }
    }

    fun parseJson(raw: String): IpcReferenceDataset {
        val root = JSONObject(raw)

        val chaptersArr = root.getJSONArray("chapters")
        val chapters = ArrayList<IpcChapter>(chaptersArr.length())
        for (i in 0 until chaptersArr.length()) {
            val o = chaptersArr.getJSONObject(i)
            chapters.add(
                IpcChapter(
                    code = o.getString("code"),
                    range = o.getString("range"),
                    titleEn = o.getString("titleEn"),
                    titleBn = o.getString("titleBn"),
                    titleHi = o.getString("titleHi"),
                )
            )
        }

        val stateArr = root.getJSONArray("stateAmendments")
        val stateAmendments = ArrayList<IpcStateAmendment>(stateArr.length())
        for (i in 0 until stateArr.length()) {
            val o = stateArr.getJSONObject(i)
            stateAmendments.add(
                IpcStateAmendment(
                    state = o.getString("state"),
                    section = o.getString("section"),
                    act = o.getString("act"),
                    summary = o.getString("summary"),
                )
            )
        }

        val secArr = root.getJSONArray("sections")
        val sections = ArrayList<IpcSectionEntry>(secArr.length())
        for (i in 0 until secArr.length()) {
            val o = secArr.getJSONObject(i)
            val flagsArr = o.optJSONArray("flags")
            val flags = mutableListOf<IpcSectionFlag>()
            if (flagsArr != null) {
                for (j in 0 until flagsArr.length()) {
                    IpcSectionFlag.fromKey(flagsArr.optString(j))?.let(flags::add)
                }
            }
            sections.add(
                IpcSectionEntry(
                    section = o.getString("section"),
                    chapter = o.getString("chapter"),
                    title = o.getString("title"),
                    briefEn = o.getString("en"),
                    briefBn = o.getString("bn"),
                    briefHi = o.getString("hi"),
                    punishment = o.optString("punishment", ""),
                    flags = flags,
                    note = o.optString("note", ""),
                    bns = o.optString("bns", ""),
                )
            )
        }

        return IpcReferenceDataset(
            actTitle = root.getString("actTitle"),
            actTitleBn = root.getString("actTitleBn"),
            actTitleHi = root.getString("actTitleHi"),
            actCitation = root.getString("actCitation"),
            assentDate = root.getString("assentDate"),
            replacedByDate = root.getString("replacedByDate"),
            sourceNoteEn = root.getString("sourceNoteEn"),
            sourceNoteBn = root.getString("sourceNoteBn"),
            sourceNoteHi = root.getString("sourceNoteHi"),
            chapters = chapters,
            stateAmendments = stateAmendments,
            sections = sections,
        )
    }

    fun filterSections(
        dataset: IpcReferenceDataset,
        query: String = "",
        chapterCode: String? = null,
        flag: IpcSectionFlag? = null,
        onlyBookmarked: Boolean = false,
        bookmarks: Set<String> = emptySet(),
    ): List<IpcSectionEntry> {
        val chTitles = dataset.chapters.associate { it.code to "${it.titleEn} ${it.titleBn} ${it.titleHi}" }
        val q = query.trim().lowercase()
        val cleaned = q
            .removePrefix("ipc")
            .removePrefix("section")
            .removePrefix("sec")
            .removePrefix("s.")
            .trim()
        return dataset.sections.filter { sec ->
            if (chapterCode != null && sec.chapter != chapterCode) return@filter false
            if (flag != null && !sec.flags.contains(flag)) return@filter false
            if (onlyBookmarked && !bookmarks.contains(sec.section)) return@filter false
            sec.matchesQuery(query, chTitles[sec.chapter].orEmpty())
        }.let { list ->
            if (cleaned.isEmpty()) list
            else list.sortedBy { sec ->
                when {
                    sec.section.lowercase() == cleaned -> 0
                    sec.bns.lowercase().contains(cleaned) -> 1
                    sec.section.lowercase().startsWith(cleaned) -> 2
                    else -> 3
                }
            }
        }
    }

    fun getBookmarks(context: Context): Set<String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BOOKMARKS, "")
            .orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun toggleBookmark(context: Context, sectionKey: String): Set<String> {
        val current = getBookmarks(context).toMutableSet()
        if (!current.add(sectionKey)) {
            current.remove(sectionKey)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BOOKMARKS, current.sorted().joinToString(","))
            .apply()
        return current
    }
}
