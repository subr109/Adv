package com.example.domain.library

import com.example.core.i18n.AppLanguage

enum class IpcSectionFlag(
    val key: String,
    val labelEn: String,
    val labelBn: String,
    val labelHi: String,
) {
    HIGH_IMPACT("HIGH_IMPACT", "High Impact", "গুরুত্বপূর্ণ", "प्रमुख धारा"),
    STATE_AMEND("STATE_AMEND", "State Amend.", "রাজ্য সংশোধনী", "राज्य संशोधन"),
    JUDICIAL_NOTE("JUDICIAL_NOTE", "Judicial Note", "বিচারিক নোট", "न्यायिक नोट"),
    REPEALED("REPEALED", "Repealed", "রহিত (Repealed)", "निरसित"),
    OMITTED("OMITTED", "Omitted", "বিলুপ্ত (Omitted)", "विलुप्त"),
    ;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.BANGLA -> labelBn
        AppLanguage.HINDI -> labelHi
    }

    companion object {
        fun fromKey(raw: String): IpcSectionFlag? =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) }
    }
}

data class IpcChapter(
    val code: String,
    val range: String,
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
        get() = "S.$range"
}

data class IpcStateAmendment(
    val state: String,
    val section: String,
    val act: String,
    val summary: String,
) {
    fun firstSectionKey(): String? =
        Regex("\\d+[A-Z]*(?:-[A-Z])?").find(section)?.value
}

data class IpcSectionEntry(
    val section: String,
    val chapter: String,
    val title: String,
    val briefEn: String,
    val briefBn: String,
    val briefHi: String,
    val punishment: String,
    val flags: List<IpcSectionFlag>,
    val note: String,
    val bns: String,
) {
    val id: String get() = "ipc_sec_$section"

    fun brief(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> briefEn
        AppLanguage.BANGLA -> briefBn
        AppLanguage.HINDI -> briefHi
    }

    fun bnsLabel(language: AppLanguage): String = when {
        bns.isBlank() -> when (language) {
            AppLanguage.BANGLA -> "সরাসরি BNS মিল নেই"
            AppLanguage.HINDI -> "सीधा BNS मिलान नहीं"
            AppLanguage.ENGLISH -> "No direct BNS map"
        }
        else -> bns
    }

    fun audioScript(language: AppLanguage, chapterTitle: String): String {
        val header = when (language) {
            AppLanguage.ENGLISH -> "IPC Section $section. $title. Chapter $chapter: $chapterTitle."
            AppLanguage.BANGLA -> "ভারতীয় দণ্ডবিধি ধারা $section। $title। অধ্যায় $chapter: $chapterTitle।"
            AppLanguage.HINDI -> "भारतीय दंड संहिता धारा $section। $title। अध्याय $chapter: $chapterTitle।"
        }
        val bnsPart = if (bns.isNotBlank()) {
            when (language) {
                AppLanguage.ENGLISH -> "BNS mapping: $bns."
                AppLanguage.BANGLA -> "নতুন BNS মিল: $bns।"
                AppLanguage.HINDI -> "नई BNS तुलना: $bns।"
            }
        } else ""
        val punishPart = if (punishment.isNotBlank()) {
            when (language) {
                AppLanguage.ENGLISH -> "Category or punishment: $punishment."
                AppLanguage.BANGLA -> "ধরন বা শাস্তি: $punishment।"
                AppLanguage.HINDI -> "श्रेणी या दंड: $punishment।"
            }
        } else ""
        val notePart = if (note.isNotBlank()) " Note: $note" else ""
        return listOf(header, bnsPart, punishPart, brief(language), notePart)
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }

    fun matchesQuery(rawQuery: String, chapterTitle: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        val cleaned = q
            .removePrefix("ipc")
            .removePrefix("section")
            .removePrefix("sec")
            .removePrefix("s.")
            .trim()
        val secLower = section.lowercase()
        if (cleaned.isNotEmpty() && cleaned == secLower) return true
        val haystack = buildString {
            append("ipc ").append(secLower).append(' ')
            append(bns.lowercase()).append(' ')
            append(title).append(' ')
            append(chapter).append(' ')
            append(chapterTitle).append(' ')
            append(briefEn).append(' ')
            append(briefBn).append(' ')
            append(briefHi).append(' ')
            append(punishment).append(' ')
            append(note).append(' ')
            flags.forEach { append(it.labelEn).append(' ') }
        }.lowercase()
        return q.split(Regex("\\s+")).filter { it.isNotBlank() }.all { token ->
            haystack.contains(token)
        }
    }
}

data class IpcReferenceDataset(
    val actTitle: String,
    val actTitleBn: String,
    val actTitleHi: String,
    val actCitation: String,
    val assentDate: String,
    val replacedByDate: String,
    val sourceNoteEn: String,
    val sourceNoteBn: String,
    val sourceNoteHi: String,
    val chapters: List<IpcChapter>,
    val stateAmendments: List<IpcStateAmendment>,
    val sections: List<IpcSectionEntry>,
) {
    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> actTitle
        AppLanguage.BANGLA -> actTitleBn
        AppLanguage.HINDI -> actTitleHi
    }

    fun sourceNote(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> sourceNoteEn
        AppLanguage.BANGLA -> sourceNoteBn
        AppLanguage.HINDI -> sourceNoteHi
    }

    fun chapterFor(code: String): IpcChapter? = chapters.firstOrNull { it.code == code }
}
