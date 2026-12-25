package com.example.domain.library

import android.content.Context
import com.example.core.i18n.AppLanguage

enum class ComparePairId(
    val id: String,
    val oldCode: String,
    val newCode: String,
    val oldFullName: String,
    val newFullName: String,
    val oldFullNameBn: String,
    val newFullNameBn: String,
    val oldFullNameHi: String,
    val newFullNameHi: String,
    val badgeBgHex: Long,
    val badgeTextHex: Long,
    val effectiveDate: String,
    val oldActRouteId: String,
    val newActRouteId: String,
) {
    IPC_BNS(
        id = "ipc_bns",
        oldCode = "IPC",
        newCode = "BNS",
        oldFullName = "Indian Penal Code, 1860",
        newFullName = "Bharatiya Nyaya Sanhita, 2023",
        oldFullNameBn = "ভারতীয় দণ্ডবিধি, ১৮৬০",
        newFullNameBn = "ভারতীয় ন্যায় সংহিতা, ২০২৩",
        oldFullNameHi = "भारतीय दंड संहिता, 1860",
        newFullNameHi = "भारतीय न्याय संहिता, 2023",
        badgeBgHex = 0xFFE3F0FCL,
        badgeTextHex = 0xFF2563EBL,
        effectiveDate = "01/07/2024",
        oldActRouteId = "ipc_1860",
        newActRouteId = "bns_2023",
    ),
    CRPC_BNSS(
        id = "crpc_bnss",
        oldCode = "CrPC",
        newCode = "BNSS",
        oldFullName = "The Code of Criminal Procedure, 1973",
        newFullName = "Bharatiya Nagarik Suraksha Sanhita, 2023",
        oldFullNameBn = "ফৌজদারি কার্যবিধি, ১৯৭৩",
        newFullNameBn = "ভারতীয় নাগরিক সুরক্ষা সংহিতা, ২০২৩",
        oldFullNameHi = "दंड प्रक्रिया संहिता, 1973",
        newFullNameHi = "भारतीय नागरिक सुरक्षा संहिता, 2023",
        badgeBgHex = 0xFFE0F5F1L,
        badgeTextHex = 0xFF0D9488L,
        effectiveDate = "01/07/2024",
        oldActRouteId = "crpc_1973",
        newActRouteId = "bnss_2023",
    ),
    IEA_BSA(
        id = "iea_bsa",
        oldCode = "IEA",
        newCode = "BSA",
        oldFullName = "Indian Evidence Act, 1872",
        newFullName = "Bharatiya Sakshya Adhiniyam, 2023",
        oldFullNameBn = "ভারতীয় সাক্ষ্য আইন, ১৮৭২",
        newFullNameBn = "ভারতীয় সাক্ষ্য অধিনিয়ম, ২০২৩",
        oldFullNameHi = "भारतीय साक्ष्य अधिनियम, 1872",
        newFullNameHi = "भारतीय साक्ष्य अधिनियम, 2023",
        badgeBgHex = 0xFFFEF3DEL,
        badgeTextHex = 0xFFD97706L,
        effectiveDate = "01/07/2024",
        oldActRouteId = "iea_1872",
        newActRouteId = "bsa_2023",
    );

    fun localizedOldName(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> oldFullNameBn
        AppLanguage.HINDI -> oldFullNameHi
        AppLanguage.ENGLISH -> oldFullName
    }

    fun localizedNewName(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> newFullNameBn
        AppLanguage.HINDI -> newFullNameHi
        AppLanguage.ENGLISH -> newFullName
    }

    companion object {
        fun fromId(id: String): ComparePairId = entries.firstOrNull { it.id == id } ?: IPC_BNS
    }
}

enum class CompareStatus(val labelEn: String, val labelBn: String, val labelHi: String, val colorHex: Long) {
    MAPPED("Mapped", "সংশ্লিষ্ট", "संबंधित", 0xFF2563EBL),
    NEW("New Provision", "নতুন বিধান", "नया प्रावधान", 0xFF0D9488L),
    ON_HOLD("On Hold", "স্থগিত", "स्थगित", 0xFFD97706L),
    REPEALED("Omitted / Repealed", "রহিত / বাদ", "निरसित / विलोपित", 0xFFDC2626L),
    KEY("Key Section", "গুরুত্বপূর্ণ", "प्रमुख धारा", 0xFF7C3AEDL);

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> labelBn
        AppLanguage.HINDI -> labelHi
        AppLanguage.ENGLISH -> labelEn
    }
}

data class CompareEntry(
    val id: String,
    val pair: ComparePairId,
    val oldSection: String,
    val newSection: String,
    val title: String,
    val briefEn: String,
    val briefBn: String,
    val briefHi: String,
    val reference: String,
    val status: CompareStatus,
    val isHighImpact: Boolean = false,
) {
    fun brief(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> briefBn.ifBlank { briefEn }
        AppLanguage.HINDI -> briefHi.ifBlank { briefEn }
        AppLanguage.ENGLISH -> briefEn
    }

    fun audioScript(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> "${pair.oldCode} ধারা $oldSection বনাম ${pair.newCode} ধারা $newSection। $title। ${brief(language)}। রেফারেন্স: $reference।"
        AppLanguage.HINDI -> "${pair.oldCode} धारा $oldSection बनाम ${pair.newCode} धारा $newSection। $title। ${brief(language)}। संदर्भ: $reference।"
        AppLanguage.ENGLISH -> "${pair.oldCode} Section $oldSection compared with ${pair.newCode} Section $newSection. $title. $briefEn. Reference: $reference."
    }

    fun matchesQuery(rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        val cleaned = q
            .removePrefix("ipc")
            .removePrefix("bns")
            .removePrefix("crpc")
            .removePrefix("bnss")
            .removePrefix("iea")
            .removePrefix("bsa")
            .removePrefix("section")
            .removePrefix("sec")
            .removePrefix("s.")
            .trim()
        return oldSection.lowercase().contains(cleaned) ||
            newSection.lowercase().contains(cleaned) ||
            title.lowercase().contains(q) ||
            briefEn.lowercase().contains(q) ||
            briefBn.lowercase().contains(q) ||
            briefHi.lowercase().contains(q) ||
            reference.lowercase().contains(q)
    }
}

data class CompareSummaryStats(
    val pair: ComparePairId,
    val oldCount: Int,
    val newCount: Int,
)

object CompareActsRepository {
    private const val PREFS_NAME = "compare_acts_prefs"
    private val cache = mutableMapOf<ComparePairId, List<CompareEntry>>()

    fun getSummaryStats(context: Context): List<CompareSummaryStats> {
        val bnsCount = runCatching { BnsReferenceRepository.loadDataset(context).sections.size }.getOrDefault(358)
        val ipcCount = runCatching { IpcReferenceRepository.loadDataset(context).sections.size }.getOrDefault(575)
        val crpcCount = PopularActsCatalog.findById("crpc_1973")?.sectionCount ?: 533
        val bnssCount = PopularActsCatalog.findById("bnss_2023")?.sectionCount ?: 531
        val ieaCount = PopularActsCatalog.findById("iea_1872")?.sectionCount ?: 185
        val bsaCount = PopularActsCatalog.findById("bsa_2023")?.sectionCount ?: 170
        return listOf(
            CompareSummaryStats(ComparePairId.IPC_BNS, oldCount = ipcCount, newCount = bnsCount),
            CompareSummaryStats(ComparePairId.CRPC_BNSS, oldCount = crpcCount, newCount = bnssCount),
            CompareSummaryStats(ComparePairId.IEA_BSA, oldCount = ieaCount, newCount = bsaCount),
        )
    }

    fun loadEntries(context: Context, pair: ComparePairId): List<CompareEntry> {
        cache[pair]?.let { return it }
        val entries = when (pair) {
            ComparePairId.IPC_BNS -> buildIpcBns(context)
            ComparePairId.CRPC_BNSS -> buildGenericPair(context, pair, "bnss_2023", "crpc_1973")
            ComparePairId.IEA_BSA -> buildGenericPair(context, pair, "bsa_2023", "iea_1872")
        }
        cache[pair] = entries
        return entries
    }

    private fun buildIpcBns(context: Context): List<CompareEntry> {
        val bns = BnsReferenceRepository.loadDataset(context)
        val ipc = IpcReferenceRepository.loadDataset(context)
        val keyIpcSet = setOf("34", "124A", "299", "300", "302", "304", "304A", "304B", "307", "354", "375", "376", "377", "378", "379", "405", "406", "415", "420", "498A", "499", "500", "506")
        val keyBnsSet = setOf(3, 4, 69, 85, 100, 101, 103, 105, 106, 109, 111, 112, 113, 152, 303, 304, 316, 318, 351, 356)
        val result = ArrayList<CompareEntry>(bns.sections.size + 40)

        // Include all 358 BNS sections mapped to IPC
        bns.sections.forEach { sec ->
            val oldRef = sec.ipc.replace("IPC", "", ignoreCase = true).trim().ifBlank { "New" }
            val status = when {
                sec.flags.contains(BnsSectionFlag.ON_HOLD) -> CompareStatus.ON_HOLD
                sec.flags.contains(BnsSectionFlag.NEW) || oldRef.equals("New", ignoreCase = true) -> CompareStatus.NEW
                keyBnsSet.contains(sec.section) -> CompareStatus.KEY
                else -> CompareStatus.MAPPED
            }
            result.add(
                CompareEntry(
                    id = "ipc_bns_b${sec.section}",
                    pair = ComparePairId.IPC_BNS,
                    oldSection = oldRef,
                    newSection = sec.section.toString(),
                    title = sec.title,
                    briefEn = sec.briefEn,
                    briefBn = sec.briefBn,
                    briefHi = sec.briefHi,
                    reference = "BNS 2023 (Act 45 of 2023) S.${sec.section} ↔ IPC 1860 S.$oldRef" + if (sec.note.isNotBlank()) " • ${sec.note}" else "",
                    status = status,
                    isHighImpact = keyBnsSet.contains(sec.section) || status == CompareStatus.NEW || status == CompareStatus.ON_HOLD,
                )
            )
        }

        // Also append repealed/omitted or judicial-note IPC sections for completeness
        ipc.sections
            .filter {
                it.flags.contains(IpcSectionFlag.REPEALED) ||
                    it.flags.contains(IpcSectionFlag.OMITTED) ||
                    it.flags.contains(IpcSectionFlag.JUDICIAL_NOTE) ||
                    keyIpcSet.contains(it.section) && it.bns.isBlank()
            }
            .forEach { oldSec ->
                val newRef = oldSec.bns.replace("BNS", "", ignoreCase = true).trim().ifBlank { "Omitted" }
                if (newRef.equals("Omitted", ignoreCase = true) || oldSec.flags.contains(IpcSectionFlag.REPEALED) || oldSec.flags.contains(IpcSectionFlag.OMITTED)) {
                    result.add(
                        CompareEntry(
                            id = "ipc_bns_i${oldSec.section}",
                            pair = ComparePairId.IPC_BNS,
                            oldSection = oldSec.section,
                            newSection = newRef,
                            title = oldSec.title,
                            briefEn = oldSec.briefEn,
                            briefBn = oldSec.briefBn,
                            briefHi = oldSec.briefHi,
                            reference = "IPC 1860 (Act 45 of 1860) S.${oldSec.section} — ${oldSec.note.ifBlank { "Repealed/Omitted or replaced w.e.f. 01/07/2024" }}",
                            status = CompareStatus.REPEALED,
                            isHighImpact = oldSec.flags.contains(IpcSectionFlag.JUDICIAL_NOTE),
                        )
                    )
                }
            }

        return result
    }

    private fun buildGenericPair(
        context: Context,
        pair: ComparePairId,
        newActId: String,
        oldActId: String,
    ): List<CompareEntry> {
        val newDs = PopularActsRepository.loadDataset(context, newActId) ?: return emptyList()
        val oldDs = PopularActsRepository.loadDataset(context, oldActId)
        val prefix = pair.oldCode

        val result = ArrayList<CompareEntry>(newDs.sections.size + 20)
        newDs.sections.forEach { sec ->
            val oldRef = sec.crossRef
                .replace(prefix, "", ignoreCase = true)
                .replace("Section", "", ignoreCase = true)
                .trim()
                .ifBlank { "New" }
            val isNew = oldRef.equals("New", ignoreCase = true) || oldRef == "-" || sec.tags.any { it.equals("NEW", ignoreCase = true) }
            val isKey = sec.tags.any { it.equals("HIGH_IMPACT", ignoreCase = true) || it.equals("BAIL", ignoreCase = true) || it.equals("DIGITAL_EVIDENCE", ignoreCase = true) || it.equals("LANDMARK_SC", ignoreCase = true) }
            val status = when {
                sec.tags.any { it.equals("REPEALED", ignoreCase = true) } -> CompareStatus.REPEALED
                isNew -> CompareStatus.NEW
                isKey -> CompareStatus.KEY
                else -> CompareStatus.MAPPED
            }
            result.add(
                CompareEntry(
                    id = "${pair.id}_${sec.section}",
                    pair = pair,
                    oldSection = oldRef,
                    newSection = sec.section,
                    title = sec.title,
                    briefEn = sec.en,
                    briefBn = sec.bn,
                    briefHi = sec.hi,
                    reference = sec.reference.ifBlank { "${pair.newCode} 2023 S.${sec.section} ↔ ${pair.oldCode} S.$oldRef" },
                    status = status,
                    isHighImpact = isKey || isNew,
                )
            )
        }

        // Add any omitted/repealed sections from old dataset
        oldDs?.sections
            ?.filter { it.crossRef.isBlank() || it.tags.any { t -> t.equals("REPEALED", ignoreCase = true) } }
            ?.forEach { oldSec ->
                result.add(
                    CompareEntry(
                        id = "${pair.id}_old_${oldSec.section}",
                        pair = pair,
                        oldSection = oldSec.section,
                        newSection = "Omitted",
                        title = oldSec.title,
                        briefEn = oldSec.en,
                        briefBn = oldSec.bn,
                        briefHi = oldSec.hi,
                        reference = oldSec.reference.ifBlank { "${pair.oldCode} S.${oldSec.section} — No direct equivalent / omitted." },
                        status = CompareStatus.REPEALED,
                        isHighImpact = false,
                    )
                )
            }

        return result
    }

    fun getBookmarks(context: Context, pair: ComparePairId): Set<String> =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet("bm_${pair.id}", emptySet())?.toSet() ?: emptySet()

    fun toggleBookmark(context: Context, pair: ComparePairId, entryId: String): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val updated = getBookmarks(context, pair).toMutableSet()
        if (!updated.add(entryId)) updated.remove(entryId)
        prefs.edit().putStringSet("bm_${pair.id}", updated).apply()
        return updated.toSet()
    }
}
