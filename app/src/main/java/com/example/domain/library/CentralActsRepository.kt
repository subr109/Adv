package com.example.domain.library

import android.content.Context
import org.json.JSONObject

object CentralActsRepository {
    private const val ASSET_FILE = "central_acts_891.json"
    private const val PREFS_NAME = "central_acts_prefs"
    private const val KEY_BOOKMARKS = "bookmarks_csv"

    @Volatile
    private var cachedActs: List<CentralActEntry>? = null

    @Volatile
    var sourceTitle: String = "Alphabetical List of Central Acts"
        private set

    @Volatile
    var sourcePageCount: Int = 19
        private set

    fun loadActs(context: Context): List<CentralActEntry> {
        cachedActs?.let { return it }
        synchronized(this) {
            cachedActs?.let { return it }
            val raw = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = parseActsJson(raw)
            cachedActs = parsed
            return parsed
        }
    }

    fun parseActsJson(raw: String): List<CentralActEntry> {
        val root = JSONObject(raw)
        sourceTitle = root.optString("sourceTitle", "Alphabetical List of Central Acts")
        sourcePageCount = root.optInt("pageCount", 19)
        val arr = root.getJSONArray("acts")
        val list = ArrayList<CentralActEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val sno = obj.getInt("sno")
            list.add(
                CentralActEntry(
                    sno = sno,
                    letter = obj.optString("letter", "A"),
                    name = obj.optString("name", "").trim(),
                    year = obj.optInt("year", 0),
                    actNo = obj.optString("actNo", "").trim(),
                    status = CentralActStatus.fromKey(obj.optString("status", "IN_FORCE")),
                    category = CentralActCategory.fromKey(obj.optString("category", "OTHER_CENTRAL_ACTS")),
                    footnote = obj.optString("footnote", ""),
                    enrichment = CentralActJudgmentsData.bySno[sno],
                )
            )
        }
        return list
    }

    fun filterActs(
        acts: List<CentralActEntry>,
        query: String = "",
        letter: String? = null,
        category: CentralActCategory? = null,
        status: CentralActStatus? = null,
        onlyWithJudgment: Boolean = false,
        onlyBookmarked: Boolean = false,
        bookmarks: Set<Int> = emptySet(),
    ): List<CentralActEntry> {
        return acts.filter { act ->
            if (letter != null && !act.letter.equals(letter, ignoreCase = true)) return@filter false
            if (category != null && act.category != category) return@filter false
            if (status != null && act.status != status) return@filter false
            if (onlyWithJudgment && !act.hasJudgmentDigest) return@filter false
            if (onlyBookmarked && !bookmarks.contains(act.sno)) return@filter false
            act.matchesQuery(query)
        }
    }

    fun availableLetters(acts: List<CentralActEntry>): List<String> =
        acts.map { it.letter }.distinct().sorted()

    fun getBookmarks(context: Context): Set<Int> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BOOKMARKS, "")
            .orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    fun toggleBookmark(context: Context, sno: Int): Set<Int> {
        val current = getBookmarks(context).toMutableSet()
        if (!current.add(sno)) {
            current.remove(sno)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BOOKMARKS, current.sorted().joinToString(","))
            .apply()
        return current
    }
}
