package com.example.domain.library

import com.example.core.i18n.AppLanguage

data class LocalizedText(
    val en: String,
    val bn: String,
    val hi: String,
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> bn.ifBlank { en }
        AppLanguage.HINDI -> hi.ifBlank { en }
        AppLanguage.ENGLISH -> en
    }

    fun matches(query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return en.lowercase().contains(q) || bn.contains(query.trim()) || hi.contains(query.trim())
    }
}

enum class NewLawCode(val code: String, val fullNameEn: String, val oldCodeLabel: String) {
    BNS("BNS 2023", "Bharatiya Nyaya Sanhita, 2023", "IPC 1860"),
    BNSS("BNSS 2023", "Bharatiya Nagarik Suraksha Sanhita, 2023", "CrPC 1973"),
    BSA("BSA 2023", "Bharatiya Sakshya Adhiniyam, 2023", "IEA 1872"),
}

data class JudgmentNote(
    val caseName: String,
    val citation: String,
    val principle: LocalizedText,
)

data class LawSectionEntry(
    val id: String,
    val newCode: NewLawCode,
    val newSection: String,
    val oldCode: String, // "IPC", "CrPC", "IEA"
    val oldSection: String,
    val relatedCrossRefs: String = "", // Extra links e.g. "Relates to IPC 302 / CrPC 439"
    val subSections: String = "",      // e.g. "103(1), 103(2)"
    val category: String,
    val offenseMeta: String = "",      // e.g. "Cognizable • Non-Bailable • Sessions Court"
    val title: LocalizedText,
    val summary: LocalizedText,
    val details: LocalizedText,
    val judgments: List<JudgmentNote> = emptyList(),
)

data class LawBookChapter(
    val id: String,
    val bookTitle: LocalizedText,
    val category: String,
    val statute: String,
    val readMinutes: Int,
    val keyPoints: LocalizedText,
    val body: LocalizedText,
    val citations: List<String> = emptyList(),
)

data class ConstitutionArticle(
    val id: String,
    val articleNo: String,
    val part: String,
    val title: LocalizedText,
    val summary: LocalizedText,
    val details: LocalizedText,
    val landmarkCase: String = "",
)

data class ConstitutionAmendment(
    val number: String,
    val year: String,
    val title: LocalizedText,
    val impact: LocalizedText,
)

enum class DraftCategory(val titleEn: String, val titleBn: String, val titleHi: String) {
    VAKALATNAMA("Vakalatnama Drafts", "ওকালতনামা ড্রাফট", "वकालतनामा ड्राफ्ट"),
    NOTARY("Notary Drafts", "নোটারি ড্রাফট", "नोटरी ड्राफ्ट"),
}

enum class DraftFieldKey {
    COURT_NAME,
    CASE_TYPE_NO,
    CASE_YEAR,
    FIRST_PARTY,
    SECOND_PARTY,
    CLIENT_NAME,
    CLIENT_RELATION,
    CLIENT_AGE,
    CLIENT_ADDRESS,
    CLIENT_PHONE,
    ADVOCATE_NAME,
    BAR_ENROLLMENT,
    CHAMBER_NAME,
    DATE_DMY,
    PLACE,
    EXTRA_DETAILS,
    OLD_NAME,
    NEW_NAME,
    AMOUNT_OR_INCOME,
    DOCUMENT_NAME,
    PROPERTY_DESC,
    TENANT_NAME,
    MONTHLY_RENT,
    DURATION,
    DECEASED_NAME,
    HEIRS_LIST,
}

data class DraftFieldSpec(
    val key: DraftFieldKey,
    val label: String,
    val placeholder: String = "",
    val multiline: Boolean = false,
)

data class DraftTemplate(
    val id: String,
    val category: DraftCategory,
    val courtTag: String,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val fields: List<DraftFieldSpec>,
    val renderBody: (Map<DraftFieldKey, String>, AppLanguage) -> String,
)
