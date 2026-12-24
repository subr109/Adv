package com.example.domain.library

enum class DirectoryLanguageMode(val label: String) {
    ENGLISH("English"),
    BENGALI("বাংলা"),
    BOTH("Both (EN+BN)"),
}

data class BilingualText(
    val en: String,
    val bn: String,
) {
    fun get(mode: DirectoryLanguageMode): String = when (mode) {
        DirectoryLanguageMode.ENGLISH -> en
        DirectoryLanguageMode.BENGALI -> bn.ifBlank { en }
        DirectoryLanguageMode.BOTH -> if (bn.isBlank()) en else "$en\n\n$bn"
    }

    fun matches(rawQuery: String): Boolean {
        val q = rawQuery.trim()
        if (q.isEmpty()) return true
        return en.contains(q, ignoreCase = true) || bn.contains(q, ignoreCase = true)
    }
}

data class DirectoryClause(
    val label: String,
    val text: BilingualText,
)

data class DirectorySubSection(
    val label: String,
    val text: BilingualText,
    val clauses: List<DirectoryClause> = emptyList(),
)

data class DirectoryPunishment(
    val types: List<String>,
    val summary: BilingualText,
)

data class DirectoryStatus(
    val bailable: String,
    val cognizable: String,
    val triableBy: String,
)

data class DirectoryOldMapping(
    val act: String,
    val section: String,
    val note: BilingualText,
)

data class IndianLawDirectoryEntry(
    val id: String,
    val actCode: String, // BNS, BNSS, BSA, CONSTITUTION
    val actName: BilingualText,
    val chapter: BilingualText,
    val number: String,
    val kind: String, // Section, Article
    val category: String,
    val title: BilingualText,
    val exactText: BilingualText,
    val simpleExplanation: BilingualText,
    val subSections: List<DirectorySubSection> = emptyList(),
    val explanations: List<BilingualText> = emptyList(),
    val illustrations: List<BilingualText> = emptyList(),
    val punishment: DirectoryPunishment,
    val status: DirectoryStatus,
    val oldMapping: DirectoryOldMapping,
    val keywords: List<String> = emptyList(),
    val landmarkJudgment: String = "",
) {
    fun matchesSearch(rawQuery: String): Boolean {
        val q = rawQuery.trim()
        if (q.isEmpty()) return true
        val lower = q.lowercase()
        val combinedRef = "${actCode.lowercase()} ${number.lowercase()}"
        val kindRef = "${kind.lowercase()} ${number.lowercase()}"
        val oldShortAct = oldMapping.act.substringBefore(" ").lowercase()
        val combinedOld = "${oldMapping.act.lowercase()} ${oldMapping.section.lowercase()}"
        val combinedOldShort = "$oldShortAct ${oldMapping.section.lowercase()}"
        val directMatch = combinedRef.contains(lower) ||
            kindRef.contains(lower) ||
            combinedOld.contains(lower) ||
            combinedOldShort.contains(lower) ||
            number.lowercase().contains(lower) ||
            actCode.lowercase().contains(lower) ||
            actName.matches(q) ||
            chapter.matches(q) ||
            category.lowercase().contains(lower) ||
            title.matches(q) ||
            exactText.matches(q) ||
            simpleExplanation.matches(q) ||
            punishment.types.any { it.lowercase().contains(lower) } ||
            punishment.summary.matches(q) ||
            status.bailable.lowercase().contains(lower) ||
            status.cognizable.lowercase().contains(lower) ||
            oldMapping.note.matches(q) ||
            keywords.any { it.contains(q, ignoreCase = true) } ||
            landmarkJudgment.lowercase().contains(lower) ||
            subSections.any { it.label.lowercase().contains(lower) || it.text.matches(q) }
        if (directMatch) return true

        val tokens = lower.split(Regex("\\s+")).filter { it.isNotBlank() }
        return tokens.size > 1 && tokens.all { token ->
            combinedRef.contains(token) ||
                kindRef.contains(token) ||
                combinedOld.contains(token) ||
                title.matches(token) ||
                keywords.any { it.contains(token, ignoreCase = true) } ||
                category.lowercase().contains(token) ||
                simpleExplanation.matches(token) ||
                punishment.types.any { it.lowercase().contains(token) }
        }
    }

    fun formatShareText(mode: DirectoryLanguageMode): String = buildString {
        appendLine("${actCode} ${number} — ${title.get(mode)}")
        if (oldMapping.section.isNotBlank()) {
            appendLine("Mapping: ${actCode} $number ↔ ${oldMapping.act} ${oldMapping.section}")
        }
        appendLine("Chapter/Part: ${chapter.get(mode)}")
        appendLine("Category: $category | ${status.bailable} • ${status.cognizable} • ${status.triableBy}")
        appendLine("Punishment: ${punishment.summary.get(mode)}")
        appendLine()
        appendLine("Exact Legal Text:")
        appendLine(exactText.get(mode))
        appendLine()
        appendLine("Simplified Explanation:")
        appendLine(simpleExplanation.get(mode))
        if (subSections.isNotEmpty()) {
            appendLine()
            appendLine("Sub-sections (উপধারা):")
            subSections.forEach { ss ->
                appendLine("• ${ss.label}: ${ss.text.get(mode)}")
                ss.clauses.forEach { cl ->
                    appendLine("   - ${cl.label} ${cl.text.get(mode)}")
                }
            }
        }
        if (landmarkJudgment.isNotBlank()) {
            appendLine()
            appendLine("Landmark Judgment: $landmarkJudgment")
        }
        appendLine()
        append("— Shared from AdvocateDesk Indian Law Directory")
    }
}
