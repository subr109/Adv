package com.example.domain.library

import com.example.core.i18n.AppLanguage

enum class BnsSectionFlag(
    val key: String,
    val labelEn: String,
    val labelBn: String,
    val labelHi: String,
) {
    NEW("NEW", "New in BNS", "নতুন ধারা", "नई धारा"),
    COMMUNITY_SERVICE("COMMUNITY_SERVICE", "Community Service", "সমাজসেবা শাস্তি", "सामुदायिक सेवा"),
    ON_HOLD("ON_HOLD", "S.106(2) On Hold", "১০৬(২) স্থগিত", "106(2) स्थगित"),
    ENHANCED("ENHANCED", "Updated / Enhanced", "সংশোধিত / বর্ধিত", "संशोधित / वर्धित"),
    KEY_MAP("KEY_MAP", "Key IPC Map", "গুরুত্বপূর্ণ IPC মিল", "मुख्य IPC मिलान"),
    ;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.BANGLA -> labelBn
        AppLanguage.HINDI -> labelHi
    }

    companion object {
        fun fromKey(raw: String): BnsSectionFlag? =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) }
    }
}

data class BnsChapter(
    val number: Int,
    val start: Int,
    val end: Int,
    val titleEn: String,
    val titleBn: String,
    val titleHi: String,
) {
    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.BANGLA -> titleBn
        AppLanguage.HINDI -> titleHi
    }

    val rangeLabel: String
        get() = if (start == end) "S.$start" else "S.$start–$end"
}

data class BnsIpcMapping(
    val ipc: String,
    val bns: String,
    val topicEn: String,
    val topicBn: String,
    val topicHi: String,
) {
    fun topic(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> topicEn
        AppLanguage.BANGLA -> topicBn
        AppLanguage.HINDI -> topicHi
    }
}

data class BnsOfficialReference(
    val label: String,
    val url: String,
)

data class BnsSectionEntry(
    val section: Int,
    val chapter: Int,
    val title: String,
    val ipc: String,
    val briefEn: String,
    val briefBn: String,
    val briefHi: String,
    val flags: List<BnsSectionFlag>,
    val note: String,
) {
    val id: String get() = "bns_sec_$section"

    fun brief(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> briefEn
        AppLanguage.BANGLA -> briefBn
        AppLanguage.HINDI -> briefHi
    }

    fun ipcLabel(language: AppLanguage): String = when {
        ipc.equals("NEW", ignoreCase = true) -> when (language) {
            AppLanguage.BANGLA -> "নতুন (IPC-তে ছিল না)"
            AppLanguage.HINDI -> "नया (IPC में नहीं था)"
            AppLanguage.ENGLISH -> "New in BNS"
        }
        ipc.isBlank() -> "—"
        else -> "IPC $ipc"
    }

    fun audioScript(language: AppLanguage, chapterTitle: String): String {
        val header = when (language) {
            AppLanguage.ENGLISH -> "BNS Section $section. $title. Chapter $chapter: $chapterTitle."
            AppLanguage.BANGLA -> "ভারতীয় ন্যায় সংহিতা ধারা $section। $title। অধ্যায় $chapter: $chapterTitle।"
            AppLanguage.HINDI -> "भारतीय न्याय संहिता धारा $section। $title। अध्याय $chapter: $chapterTitle।"
        }
        val ipcPart = when (language) {
            AppLanguage.ENGLISH -> "IPC mapping: ${ipcLabel(language)}."
            AppLanguage.BANGLA -> "পুরোনো IPC মিল: ${ipcLabel(language)}।"
            AppLanguage.HINDI -> "पुरानी IPC तुलना: ${ipcLabel(language)}।"
        }
        val notePart = if (note.isNotBlank()) " Note: $note" else ""
        return "$header $ipcPart ${brief(language)}$notePart"
    }

    fun matchesQuery(rawQuery: String, chapterTitle: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        val cleaned = q
            .removePrefix("bns")
            .removePrefix("section")
            .removePrefix("sec")
            .removePrefix("s.")
            .trim()
        if (cleaned.isNotEmpty() && cleaned == section.toString()) return true
        val haystack = buildString {
            append("bns ").append(section).append(' ')
            append("ipc ").append(ipc).append(' ')
            append(title).append(' ')
            append(chapterTitle).append(' ')
            append(briefEn).append(' ')
            append(briefBn).append(' ')
            append(briefHi).append(' ')
            append(note).append(' ')
            flags.forEach { append(it.labelEn).append(' ') }
        }.lowercase()
        return q.split(Regex("\\s+")).filter { it.isNotBlank() }.all { token ->
            haystack.contains(token)
        }
    }
}

data class BnsReferenceDataset(
    val actTitle: String,
    val actTitleBn: String,
    val actTitleHi: String,
    val actCitation: String,
    val assentDate: String,
    val effectiveDate: String,
    val requestedRangeNoteEn: String,
    val requestedRangeNoteBn: String,
    val requestedRangeNoteHi: String,
    val chapters: List<BnsChapter>,
    val ipcMappings: List<BnsIpcMapping>,
    val references: List<BnsOfficialReference>,
    val sections: List<BnsSectionEntry>,
) {
    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> actTitle
        AppLanguage.BANGLA -> actTitleBn
        AppLanguage.HINDI -> actTitleHi
    }

    fun rangeNote(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> requestedRangeNoteEn
        AppLanguage.BANGLA -> requestedRangeNoteBn
        AppLanguage.HINDI -> requestedRangeNoteHi
    }

    fun chapterFor(number: Int): BnsChapter? = chapters.firstOrNull { it.number == number }
}
