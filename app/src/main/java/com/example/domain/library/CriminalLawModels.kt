package com.example.domain.library

/**
 * Domain models for the 13 Firestore collections powering the Indian Criminal Law Library
 * inside Advocate Library.
 *
 * All models keep official Bare Act text strictly separate from simplified English/Bengali
 * explanations, preserve verification metadata, and avoid storing document IDs inside
 * Firestore payload maps.
 */

enum class CriminalLawSubsection(val label: String, val actId: String? = null) {
    BNS_2023("BNS 2023", "bns_2023"),
    BNSS_2023("BNSS 2023", "bnss_2023"),
    BSA_2023("BSA 2023", "bsa_2023"),
    IPC_1860("IPC 1860", "ipc_1860"),
    CRPC_1973("CrPC 1973", "crpc_1973"),
    IEA_1872("Indian Evidence Act 1872", "iea_1872"),
    COMPARISON("Old vs New Law Comparison"),
    JUDGMENTS("Landmark Judgments"),
    SEARCH("Legal Search"),
    ADMIN("Admin & Cloud Sync"),
}

enum class MappingPairType(val code: String, val label: String) {
    IPC_BNS("IPC_BNS", "IPC 1860 ↔ BNS 2023"),
    CRPC_BNSS("CrPC_BNSS", "CrPC 1973 ↔ BNSS 2023"),
    IEA_BSA("IEA_BSA", "IEA 1872 ↔ BSA 2023");

    companion object {
        fun fromCode(raw: String): MappingPairType =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: IPC_BNS
    }
}

enum class MappingChangeType(val code: String, val label: String) {
    UNCHANGED("unchanged", "Unchanged"),
    MODIFIED("modified", "Modified"),
    NEWLY_INTRODUCED("newly_introduced", "Newly Introduced"),
    DELETED("deleted", "Deleted"),
    PARTIALLY_INCORPORATED("partially_incorporated", "Partially Incorporated");

    companion object {
        fun fromCode(raw: String): MappingChangeType =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: MODIFIED
    }
}

enum class MappingCardinality(val code: String, val label: String) {
    ONE_TO_ONE("one_to_one", "1 : 1"),
    ONE_TO_MANY("one_to_many", "1 : Many"),
    MANY_TO_ONE("many_to_one", "Many : 1");

    companion object {
        fun fromCode(raw: String): MappingCardinality =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: ONE_TO_ONE
    }
}

data class LegalActRecord(
    val id: String = "",
    val code: String = "",
    val title: String = "",
    val titleBn: String = "",
    val actNumber: String = "",
    val year: Int = 2023,
    val era: String = "current", // current | previous
    val totalSections: Int = 0,
    val sectionRange: String = "",
    val enactmentDate: String = "",
    val commencementDate: String = "",
    val repealNote: String = "",
    val indiaCodeUrl: String = "",
    val gazetteUrl: String = "",
    val status: String = "published",
    val verificationStatus: String = "verified",
)

data class LegalChapterRecord(
    val id: String = "",
    val actId: String = "",
    val chapterNumber: String = "",
    val orderIndex: Int = 0,
    val titleEn: String = "",
    val titleBn: String = "",
    val sectionRange: String = "",
    val status: String = "published",
)

data class LegalSectionRecord(
    val id: String = "",
    val actId: String = "",
    val actCode: String = "",
    val chapterId: String = "",
    val sectionNumber: String = "",
    val sectionOrder: Int = 0,
    val titleEn: String = "",
    val titleBn: String = "",
    val bareActText: String = "",
    val provisos: List<String> = emptyList(),
    val explanationsText: List<String> = emptyList(),
    val illustrations: List<String> = emptyList(),
    val ingredients: List<String> = emptyList(),
    val applicability: String = "",
    val exceptionsDefences: String = "",
    val punishmentSummary: String = "",
    val punishmentTags: List<String> = emptyList(),
    val cognizableStatus: String = "",
    val bailableStatus: String = "",
    val compoundableStatus: String = "",
    val triableBy: String = "",
    val relatedSectionIds: List<String> = emptyList(),
    val keywords: List<String> = emptyList(),
    val sourceUrl: String = "",
    val lastVerifiedDate: String = "",
    val verificationStatus: String = "unverified",
    val status: String = "published",
    val version: Int = 1,
)

data class LegalSubsectionRecord(
    val id: String = "",
    val sectionId: String = "",
    val actId: String = "",
    val label: String = "",
    val orderIndex: Int = 0,
    val textEn: String = "",
    val textBn: String = "",
    val clauses: List<String> = emptyList(),
    val status: String = "published",
)

data class LegalExplanationRecord(
    val id: String = "",
    val sectionId: String = "",
    val actId: String = "",
    val simplifiedEnglish: String = "",
    val editorialNote: String = "",
    val verificationStatus: String = "unverified",
    val status: String = "published",
)

data class LegalBengaliExplanationRecord(
    val id: String = "",
    val sectionId: String = "",
    val actId: String = "",
    val bengaliExplanation: String = "",
    val translatorNote: String = "",
    val verificationStatus: String = "unverified",
    val status: String = "published",
)

data class LegalMappingRecord(
    val id: String = "",
    val pairType: String = "IPC_BNS",
    val oldActId: String = "",
    val oldSectionNumber: String = "",
    val oldSectionId: String = "",
    val oldProvisionSummary: String = "",
    val newActId: String = "",
    val newSectionNumber: String = "",
    val newSectionId: String = "",
    val newProvisionSummary: String = "",
    val changeType: String = "modified",
    val relationCardinality: String = "one_to_one",
    val changeExplanationEn: String = "",
    val changeExplanationBn: String = "",
    val punishmentProcedureChanges: String = "",
    val verificationStatus: String = "unverified",
    val status: String = "published",
)

data class LegalJudgmentRecord(
    val id: String = "",
    val caseName: String = "",
    val citation: String = "",
    val courtName: String = "",
    val judgmentDate: String = "",
    val caseNumber: String = "",
    val lawEra: String = "old_law", // old_law | new_law
    val relatedActCodes: List<String> = emptyList(),
    val relatedSectionIds: List<String> = emptyList(),
    val facts: String = "",
    val legalIssues: String = "",
    val decision: String = "",
    val ratioPrinciple: String = "",
    val ratioPrincipleBn: String = "",
    val relevantParagraphs: String = "",
    val officialSourceUrl: String = "",
    val verificationStatus: String = "unverified",
    val status: String = "published",
)

data class LegalAmendmentRecord(
    val id: String = "",
    val actId: String = "",
    val sectionId: String = "",
    val amendmentTitle: String = "",
    val amendmentDate: String = "",
    val gazetteRef: String = "",
    val summary: String = "",
    val sourceUrl: String = "",
    val status: String = "published",
)

data class LegalOfficialSourceRecord(
    val id: String = "",
    val actId: String = "",
    val sectionId: String = "",
    val sourceName: String = "",
    val sourceType: String = "india_code", // india_code | gazette | supreme_court | high_court | official_pdf
    val url: String = "",
    val referenceNote: String = "",
    val lastVerifiedDate: String = "",
    val status: String = "published",
)

data class LegalVerificationRecord(
    val id: String = "",
    val targetCollection: String = "",
    val targetId: String = "",
    val verificationStatus: String = "unverified",
    val verifiedByEmail: String = "",
    val verifiedDate: String = "",
    val sourceUrl: String = "",
    val note: String = "",
)

data class LegalAuditLogRecord(
    val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetCollection: String = "",
    val targetId: String = "",
    val summary: String = "",
    val version: Int = 1,
    val timestampLabel: String = "",
)

data class LegalImportJobRecord(
    val id: String = "",
    val actorUid: String = "",
    val sourceLabel: String = "",
    val actId: String = "",
    val totalRecords: Int = 0,
    val processedRecords: Int = 0,
    val failedRecords: Int = 0,
    val jobStatus: String = "completed", // running | completed | failed
    val errorNote: String = "",
    val createdDateLabel: String = "",
)

data class LocalPdfAttachment(
    val id: String,
    val actId: String,
    val title: String,
    val uriString: String,
    val addedDate: String,
)

data class CriminalLawDataset(
    val acts: List<LegalActRecord> = emptyList(),
    val chapters: List<LegalChapterRecord> = emptyList(),
    val sections: List<LegalSectionRecord> = emptyList(),
    val subsections: List<LegalSubsectionRecord> = emptyList(),
    val explanations: List<LegalExplanationRecord> = emptyList(),
    val bengaliExplanations: List<LegalBengaliExplanationRecord> = emptyList(),
    val mappings: List<LegalMappingRecord> = emptyList(),
    val judgments: List<LegalJudgmentRecord> = emptyList(),
    val amendments: List<LegalAmendmentRecord> = emptyList(),
    val officialSources: List<LegalOfficialSourceRecord> = emptyList(),
    val verificationRecords: List<LegalVerificationRecord> = emptyList(),
    val auditLogs: List<LegalAuditLogRecord> = emptyList(),
    val importJobs: List<LegalImportJobRecord> = emptyList(),
    val localPdfs: List<LocalPdfAttachment> = emptyList(),
) {
    fun sectionById(sectionId: String): LegalSectionRecord? = sections.firstOrNull { it.id == sectionId }
    fun actById(actId: String): LegalActRecord? = acts.firstOrNull { it.id == actId }
    fun chapterById(chapterId: String): LegalChapterRecord? = chapters.firstOrNull { it.id == chapterId }
    fun subsectionsFor(sectionId: String): List<LegalSubsectionRecord> =
        subsections.filter { it.sectionId == sectionId }.sortedBy { it.orderIndex }
    fun explanationsFor(sectionId: String): List<LegalExplanationRecord> =
        explanations.filter { it.sectionId == sectionId }
    fun bengaliExplanationsFor(sectionId: String): List<LegalBengaliExplanationRecord> =
        bengaliExplanations.filter { it.sectionId == sectionId }
    fun mappingsFor(sectionId: String, actId: String, sectionNumber: String): List<LegalMappingRecord> =
        mappings.filter {
            it.oldSectionId == sectionId || it.newSectionId == sectionId ||
                (it.oldActId == actId && it.oldSectionNumber.equals(sectionNumber, ignoreCase = true)) ||
                (it.newActId == actId && it.newSectionNumber.equals(sectionNumber, ignoreCase = true))
        }
    fun judgmentsFor(sectionId: String): List<LegalJudgmentRecord> =
        judgments.filter { it.relatedSectionIds.contains(sectionId) }
    fun amendmentsFor(actId: String, sectionId: String): List<LegalAmendmentRecord> =
        amendments.filter { it.sectionId == sectionId || (it.actId == actId && it.sectionId.isBlank()) }
    fun sourcesFor(actId: String, sectionId: String): List<LegalOfficialSourceRecord> =
        officialSources.filter { it.sectionId == sectionId || (it.actId == actId && it.sectionId.isBlank()) }
    fun importedCountForAct(actId: String): Int =
        sections.count { it.actId == actId }
}

data class CriminalLawSearchFilter(
    val query: String = "",
    val actId: String = "All",
    val chapterId: String = "All",
    val cognizable: String = "All",
    val bailable: String = "All",
    val punishmentTag: String = "All",
    val includeDrafts: Boolean = false,
)

object CriminalLawSearchEngine {
    fun filterSections(
        dataset: CriminalLawDataset,
        filter: CriminalLawSearchFilter,
    ): List<LegalSectionRecord> {
        val q = filter.query.trim()
        val lower = q.lowercase()
        val tokens = lower.split(Regex("\\s+")).filter { it.isNotBlank() }

        return dataset.sections.filter { sec ->
            if (!filter.includeDrafts && sec.status != "published") return@filter false
            if (filter.actId != "All" && sec.actId != filter.actId) return@filter false
            if (filter.chapterId != "All" && sec.chapterId != filter.chapterId) return@filter false
            if (filter.cognizable != "All" && !sec.cognizableStatus.equals(filter.cognizable, ignoreCase = true)) {
                return@filter false
            }
            if (filter.bailable != "All" && !sec.bailableStatus.equals(filter.bailable, ignoreCase = true)) {
                return@filter false
            }
            if (filter.punishmentTag != "All" &&
                sec.punishmentTags.none { it.equals(filter.punishmentTag, ignoreCase = true) }
            ) return@filter false

            if (q.isEmpty()) return@filter true

            val engExp = dataset.explanationsFor(sec.id).joinToString(" ") { it.simplifiedEnglish }
            val bnExp = dataset.bengaliExplanationsFor(sec.id).joinToString(" ") { it.bengaliExplanation }
            val linkedMappings = dataset.mappingsFor(sec.id, sec.actId, sec.sectionNumber)
                .joinToString(" ") { "${it.oldActId} ${it.oldSectionNumber} ${it.newActId} ${it.newSectionNumber} ${it.oldProvisionSummary} ${it.newProvisionSummary}" }
            val linkedJudgments = dataset.judgmentsFor(sec.id)
                .joinToString(" ") { "${it.caseName} ${it.citation}" }
            val combinedRef = "${sec.actCode} ${sec.sectionNumber}".lowercase()

            val blob = buildString {
                append(combinedRef).append(' ')
                append(sec.titleEn).append(' ')
                append(sec.titleBn).append(' ')
                append(sec.bareActText).append(' ')
                append(sec.punishmentSummary).append(' ')
                append(sec.keywords.joinToString(" ")).append(' ')
                append(engExp).append(' ')
                append(bnExp).append(' ')
                append(linkedMappings).append(' ')
                append(linkedJudgments)
            }.lowercase()

            if (blob.contains(lower)) return@filter true
            tokens.size > 1 && tokens.all { blob.contains(it) }
        }.sortedWith(compareBy({ it.actId }, { it.sectionOrder }, { it.sectionNumber }))
    }

    fun filterJudgments(
        dataset: CriminalLawDataset,
        query: String,
        eraFilter: String = "All", // All | old_law | new_law
        actCodeFilter: String = "All",
        includeDrafts: Boolean = false,
    ): List<LegalJudgmentRecord> {
        val q = query.trim().lowercase()
        return dataset.judgments.filter { j ->
            if (!includeDrafts && j.status != "published") return@filter false
            if (eraFilter != "All" && j.lawEra != eraFilter) return@filter false
            if (actCodeFilter != "All" && j.relatedActCodes.none { it.equals(actCodeFilter, ignoreCase = true) }) {
                return@filter false
            }
            if (q.isEmpty()) return@filter true
            j.caseName.lowercase().contains(q) ||
                j.citation.lowercase().contains(q) ||
                j.courtName.lowercase().contains(q) ||
                j.ratioPrinciple.lowercase().contains(q) ||
                j.ratioPrincipleBn.contains(query.trim()) ||
                j.relatedActCodes.any { it.lowercase().contains(q) } ||
                j.relatedSectionIds.any { it.lowercase().contains(q) }
        }
    }

    fun filterMappings(
        dataset: CriminalLawDataset,
        query: String,
        pairFilter: String = "All", // All | IPC_BNS | CrPC_BNSS | IEA_BSA
        changeFilter: String = "All",
        cardinalityFilter: String = "All",
        includeDrafts: Boolean = false,
    ): List<LegalMappingRecord> {
        val q = query.trim().lowercase()
        return dataset.mappings.filter { m ->
            if (!includeDrafts && m.status != "published") return@filter false
            if (pairFilter != "All" && m.pairType != pairFilter) return@filter false
            if (changeFilter != "All" && m.changeType != changeFilter) return@filter false
            if (cardinalityFilter != "All" && m.relationCardinality != cardinalityFilter) return@filter false
            if (q.isEmpty()) return@filter true
            "${m.oldActId} ${m.oldSectionNumber}".lowercase().contains(q) ||
                "${m.newActId} ${m.newSectionNumber}".lowercase().contains(q) ||
                m.oldProvisionSummary.lowercase().contains(q) ||
                m.newProvisionSummary.lowercase().contains(q) ||
                m.changeExplanationEn.lowercase().contains(q) ||
                m.changeExplanationBn.contains(query.trim())
        }
    }
}
