package com.example.domain.library

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Offline repository for the Indian Law & Legal Code Directory.
 * Loads bundled JSON from assets/indian_law_directory.json, merges any user bulk-imported
 * JSON files stored in app-private storage, and persists bookmarks offline.
 */
object IndianLawDirectoryRepository {
    private const val ASSET_FILE = "indian_law_directory.json"
    private const val IMPORTED_FILE = "imported_indian_law_directory.json"
    private const val PREFS_NAME = "indian_law_directory_prefs"
    private const val KEY_BOOKMARKS = "bookmarked_entry_ids"

    fun loadEntries(context: Context): List<IndianLawDirectoryEntry> {
        val map = linkedMapOf<String, IndianLawDirectoryEntry>()
        // 1. Bundled asset dataset
        runCatching {
            context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull()?.let { raw ->
            parseJson(raw).getOrNull()?.forEach { map[it.id] = it }
        }
        // 2. User bulk-imported entries (overrides matching IDs or appends new sections)
        val importedFile = File(context.filesDir, IMPORTED_FILE)
        if (importedFile.exists()) {
            runCatching { importedFile.readText(Charsets.UTF_8) }.getOrNull()?.let { raw ->
                parseJson(raw).getOrNull()?.forEach { map[it.id] = it }
            }
        }
        return map.values.toList()
    }

    /** Validates and persists bulk-imported JSON entries, returning count imported. */
    fun importJsonFromText(context: Context, jsonText: String): Result<Int> {
        val parsed = parseJson(jsonText)
        val newEntries = parsed.getOrElse { return Result.failure(it) }
        if (newEntries.isEmpty()) {
            return Result.failure(IllegalArgumentException("No valid entries found in the selected JSON file."))
        }
        return runCatching {
            val existingImported = File(context.filesDir, IMPORTED_FILE).takeIf { it.exists() }?.let {
                runCatching { parseJson(it.readText(Charsets.UTF_8)).getOrNull() }.getOrNull()
            }.orEmpty()
            val merged = linkedMapOf<String, IndianLawDirectoryEntry>()
            existingImported.forEach { merged[it.id] = it }
            newEntries.forEach { merged[it.id] = it }
            val outObj = JSONObject().apply {
                put("schemaVersion", "1.0")
                put("entries", serializeEntries(merged.values.toList()))
            }
            File(context.filesDir, IMPORTED_FILE).writeText(outObj.toString(2), Charsets.UTF_8)
            newEntries.size
        }
    }

    fun getBookmarks(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_BOOKMARKS, emptySet()).orEmpty().toSet()
    }

    fun toggleBookmark(context: Context, entryId: String): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val next = getBookmarks(context).toMutableSet()
        if (!next.add(entryId)) next.remove(entryId)
        prefs.edit().putStringSet(KEY_BOOKMARKS, next).apply()
        return next
    }

    fun filterEntries(
        entries: List<IndianLawDirectoryEntry>,
        query: String = "",
        actFilter: String = "All",
        categoryFilter: String = "All",
        punishmentFilter: String = "All",
        statusFilter: String = "All",
        bookmarkedOnly: Boolean = false,
        bookmarks: Set<String> = emptySet(),
    ): List<IndianLawDirectoryEntry> {
        return entries.filter { entry ->
            if (bookmarkedOnly && !bookmarks.contains(entry.id)) return@filter false
            if (actFilter != "All" && !entry.actCode.equals(actFilter, ignoreCase = true)) return@filter false
            if (categoryFilter != "All" && !entry.category.equals(categoryFilter, ignoreCase = true)) return@filter false
            if (punishmentFilter != "All" &&
                entry.punishment.types.none { it.equals(punishmentFilter, ignoreCase = true) }
            ) return@filter false
            if (statusFilter != "All") {
                val matchesStatus = entry.status.bailable.equals(statusFilter, ignoreCase = true) ||
                    entry.status.cognizable.equals(statusFilter, ignoreCase = true)
                if (!matchesStatus) return@filter false
            }
            entry.matchesSearch(query)
        }
    }

    /** Pure JSON parser usable from both Android runtime and unit tests. */
    fun parseJson(raw: String): Result<List<IndianLawDirectoryEntry>> = runCatching {
        val trimmed = raw.trim()
        val array = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            val root = JSONObject(trimmed)
            root.optJSONArray("entries") ?: throw IllegalArgumentException("Missing 'entries' array in JSON.")
        }
        val list = mutableListOf<IndianLawDirectoryEntry>()
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            val id = o.optString("id").ifBlank { "${o.optString("actCode")}_${o.optString("number")}_$i" }
            val actCode = o.optString("actCode").ifBlank { continue }
            val number = o.optString("number").ifBlank { continue }

            val subSections = mutableListOf<DirectorySubSection>()
            o.optJSONArray("subSections")?.let { ssArr ->
                for (j in 0 until ssArr.length()) {
                    val ss = ssArr.getJSONObject(j)
                    val clauses = mutableListOf<DirectoryClause>()
                    ss.optJSONArray("clauses")?.let { clArr ->
                        for (k in 0 until clArr.length()) {
                            val cl = clArr.getJSONObject(k)
                            clauses.add(DirectoryClause(cl.optString("label"), cl.optBilingual("text")))
                        }
                    }
                    subSections.add(DirectorySubSection(ss.optString("label"), ss.optBilingual("text"), clauses))
                }
            }

            val punishmentObj = o.optJSONObject("punishment")
            val pTypes = mutableListOf<String>()
            punishmentObj?.optJSONArray("types")?.let { tArr ->
                for (j in 0 until tArr.length()) pTypes.add(tArr.getString(j))
            }

            val statusObj = o.optJSONObject("status")
            val oldObj = o.optJSONObject("oldMapping")
            val keywords = mutableListOf<String>()
            o.optJSONArray("keywords")?.let { kArr ->
                for (j in 0 until kArr.length()) keywords.add(kArr.getString(j))
            }

            list.add(
                IndianLawDirectoryEntry(
                    id = id,
                    actCode = actCode,
                    actName = o.optBilingual("actName"),
                    chapter = o.optBilingual("chapter"),
                    number = number,
                    kind = o.optString("kind", "Section"),
                    category = o.optString("category", "General"),
                    title = o.optBilingual("title"),
                    exactText = o.optBilingual("exactText"),
                    simpleExplanation = o.optBilingual("simpleExplanation"),
                    subSections = subSections,
                    explanations = o.optBilingualList("explanations"),
                    illustrations = o.optBilingualList("illustrations"),
                    punishment = DirectoryPunishment(
                        types = pTypes,
                        summary = punishmentObj?.optBilingual("summary") ?: BilingualText("", ""),
                    ),
                    status = DirectoryStatus(
                        bailable = statusObj?.optString("bailable", "").orEmpty(),
                        cognizable = statusObj?.optString("cognizable", "").orEmpty(),
                        triableBy = statusObj?.optString("triableBy", "").orEmpty(),
                    ),
                    oldMapping = DirectoryOldMapping(
                        act = oldObj?.optString("act", "").orEmpty(),
                        section = oldObj?.optString("section", "").orEmpty(),
                        note = oldObj?.optBilingual("note") ?: BilingualText("", ""),
                    ),
                    keywords = keywords,
                    landmarkJudgment = o.optString("landmarkJudgment", ""),
                )
            )
        }
        list
    }

    private fun serializeEntries(entries: List<IndianLawDirectoryEntry>): JSONArray = JSONArray().apply {
        entries.forEach { e ->
            put(JSONObject().apply {
                put("id", e.id)
                put("actCode", e.actCode)
                put("actName", e.actName.toJson())
                put("chapter", e.chapter.toJson())
                put("number", e.number)
                put("kind", e.kind)
                put("category", e.category)
                put("title", e.title.toJson())
                put("exactText", e.exactText.toJson())
                put("simpleExplanation", e.simpleExplanation.toJson())
                put("subSections", JSONArray().apply {
                    e.subSections.forEach { ss ->
                        put(JSONObject().apply {
                            put("label", ss.label)
                            put("text", ss.text.toJson())
                            put("clauses", JSONArray().apply {
                                ss.clauses.forEach { cl ->
                                    put(JSONObject().apply {
                                        put("label", cl.label)
                                        put("text", cl.text.toJson())
                                    })
                                }
                            })
                        })
                    }
                })
                put("explanations", JSONArray().apply { e.explanations.forEach { put(it.toJson()) } })
                put("illustrations", JSONArray().apply { e.illustrations.forEach { put(it.toJson()) } })
                put("punishment", JSONObject().apply {
                    put("types", JSONArray(e.punishment.types))
                    put("summary", e.punishment.summary.toJson())
                })
                put("status", JSONObject().apply {
                    put("bailable", e.status.bailable)
                    put("cognizable", e.status.cognizable)
                    put("triableBy", e.status.triableBy)
                })
                put("oldMapping", JSONObject().apply {
                    put("act", e.oldMapping.act)
                    put("section", e.oldMapping.section)
                    put("note", e.oldMapping.note.toJson())
                })
                put("keywords", JSONArray(e.keywords))
                put("landmarkJudgment", e.landmarkJudgment)
            })
        }
    }

    private fun BilingualText.toJson(): JSONObject = JSONObject().apply {
        put("en", en)
        put("bn", bn)
    }

    private fun JSONObject.optBilingual(key: String): BilingualText {
        val obj = optJSONObject(key)
        return if (obj != null) {
            BilingualText(obj.optString("en", ""), obj.optString("bn", ""))
        } else {
            BilingualText(optString(key, ""), "")
        }
    }

    private fun JSONObject.optBilingualList(key: String): List<BilingualText> {
        val arr = optJSONArray(key) ?: return emptyList()
        val list = mutableListOf<BilingualText>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i)
            if (obj != null) list.add(BilingualText(obj.optString("en", ""), obj.optString("bn", "")))
        }
        return list
    }
}
