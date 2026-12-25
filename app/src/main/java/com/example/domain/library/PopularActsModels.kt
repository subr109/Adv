package com.example.domain.library

import com.example.core.i18n.AppLanguage

enum class PopularActRouteType {
    GENERIC,
    BNS,
    IPC,
}

data class PopularActMeta(
    val id: String,
    val code: String,
    val year: String,
    val badgeBgHex: Long,
    val badgeTextHex: Long,
    val title: String,
    val titleBn: String,
    val titleHi: String,
    val citation: String,
    val effectiveDate: String,
    val sectionCount: Int,
    val category: String,
    val assetFile: String,
    val indiaCodeUrl: String,
    val statusNote: String,
    val routeType: PopularActRouteType = PopularActRouteType.GENERIC,
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> titleBn.ifBlank { title }
        AppLanguage.HINDI -> titleHi.ifBlank { title }
        AppLanguage.ENGLISH -> title
    }

    fun subtitleCountLabel(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> "$sectionCount ধারা · কেন্দ্রীয়"
        AppLanguage.HINDI -> "$sectionCount धाराएं · केंद्रीय"
        AppLanguage.ENGLISH -> "$sectionCount Sections · $category"
    }

    fun matchesQuery(rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        return code.lowercase().contains(q) ||
            year.contains(q) ||
            title.lowercase().contains(q) ||
            titleBn.lowercase().contains(q) ||
            titleHi.lowercase().contains(q) ||
            citation.lowercase().contains(q) ||
            category.lowercase().contains(q)
    }
}

object PopularActsCatalog {
    /**
     * All 13 Popular Central Acts in the exact order shown in the reference screenshot.
     * BNS (358) and IPC (575) reuse their existing rich JSON datasets directly.
     */
    val acts: List<PopularActMeta> = listOf(
        PopularActMeta(
            id = "bnss_2023",
            code = "BNSS",
            year = "2023",
            badgeBgHex = 0xFFE3F0FCL,
            badgeTextHex = 0xFF2563EBL,
            title = "The Bharatiya Nagarik Suraksha Sanhita, 2023",
            titleBn = "ভারতীয় নাগরিক সুরক্ষা সংহিতা, ২০২৩",
            titleHi = "भारतीय नागरिक सुरक्षा संहिता, 2023",
            citation = "Act No. 46 of 2023",
            effectiveDate = "01/07/2024",
            sectionCount = 531,
            category = "Central",
            assetFile = "popular_acts/bnss_2023.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/21633",
            statusNote = "In force since 01/07/2024. Replaces CrPC, 1973 (531 Sections, 39 Chapters).",
        ),
        PopularActMeta(
            id = "bns_2023",
            code = "BNS",
            year = "2023",
            badgeBgHex = 0xFFE0F5F1L,
            badgeTextHex = 0xFF0D9488L,
            title = "The Bharatiya Nyaya Sanhita, 2023",
            titleBn = "ভারতীয় ন্যায় সংহিতা, ২০২৩",
            titleHi = "भारतीय न्याय संहिता, 2023",
            citation = "Act No. 45 of 2023",
            effectiveDate = "01/07/2024",
            sectionCount = 358,
            category = "Central",
            assetFile = "bns_2023_sections.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/bitstream/123456789/20062/1/a202345.pdf",
            statusNote = "In force since 01/07/2024 (358 Sections, 20 Ch.; S.106(2) on hold).",
            routeType = PopularActRouteType.BNS,
        ),
        PopularActMeta(
            id = "bsa_2023",
            code = "BSA",
            year = "2023",
            badgeBgHex = 0xFFFEF3DEL,
            badgeTextHex = 0xFFD97706L,
            title = "The Bharatiya Sakshya Adhiniyam, 2023",
            titleBn = "ভারতীয় সাক্ষ্য অধিনিয়ম, ২০২৩",
            titleHi = "भारतीय साक्ष्य अधिनियम, 2023",
            citation = "Act No. 47 of 2023",
            effectiveDate = "01/07/2024",
            sectionCount = 170,
            category = "Central",
            assetFile = "popular_acts/bsa_2023.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/21636",
            statusNote = "In force since 01/07/2024. Replaces Indian Evidence Act, 1872 (170 Sections, 12 Ch.).",
        ),
        PopularActMeta(
            id = "cpc_1908",
            code = "CPC",
            year = "1908",
            badgeBgHex = 0xFFE2F4EAL,
            badgeTextHex = 0xFF15803DL,
            title = "The Code of Civil Procedure, 1908",
            titleBn = "দেওয়ানি কার্যবিধি, ১৯০৮",
            titleHi = "सिविल प्रक्रिया संहिता, 1908",
            citation = "Act No. 5 of 1908",
            effectiveDate = "01/01/1909",
            sectionCount = 758,
            category = "Central",
            assetFile = "popular_acts/cpc_1908.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/2191",
            statusNote = "In force. Includes all 158 Sections + 600 Rules across Orders I–LI.",
        ),
        PopularActMeta(
            id = "crpc_1973",
            code = "CrPC",
            year = "1974",
            badgeBgHex = 0xFFEDE9FEL,
            badgeTextHex = 0xFF7C3AEDL,
            title = "The Code of Criminal Procedure, 1973",
            titleBn = "ফৌজদারি কার্যবিধি, ১৯৭৩",
            titleHi = "दंड प्रक्रिया संहिता, 1973",
            citation = "Act No. 2 of 1974",
            effectiveDate = "01/04/1974",
            sectionCount = 533,
            category = "Central",
            assetFile = "popular_acts/crpc_1973.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/",
            statusNote = "Replaced by BNSS w.e.f. 01/07/2024; still applies to pre-01/07/2024 trials (533 entries).",
        ),
        PopularActMeta(
            id = "iea_1872",
            code = "IEA",
            year = "1872",
            badgeBgHex = 0xFFFDE8E8L,
            badgeTextHex = 0xFFDC2626L,
            title = "The Indian Evidence Act, 1872",
            titleBn = "ভারতীয় সাক্ষ্য আইন, ১৮৭২",
            titleHi = "भारतीय साक्ष्य अधिनियम, 1872",
            citation = "Act No. 1 of 1872",
            effectiveDate = "01/09/1872",
            sectionCount = 185,
            category = "Central",
            assetFile = "popular_acts/iea_1872.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/1572",
            statusNote = "Replaced by BSA w.e.f. 01/07/2024; governs pre-01/07/2024 matters (185 entries).",
        ),
        PopularActMeta(
            id = "ipc_1860",
            code = "IPC",
            year = "1860",
            badgeBgHex = 0xFFFCE7F3L,
            badgeTextHex = 0xFFBE185DL,
            title = "The Indian Penal Code, 1860",
            titleBn = "ভারতীয় দণ্ডবিধি, ১৮৬০",
            titleHi = "भारतीय दंड संहिता, 1860",
            citation = "Act No. 45 of 1860",
            effectiveDate = "01/01/1862",
            sectionCount = 575,
            category = "Central",
            assetFile = "ipc_1860_sections.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/2263",
            statusNote = "Replaced by BNS w.e.f. 01/07/2024 (575 entries incl. lettered & state amendments).",
            routeType = PopularActRouteType.IPC,
        ),
        PopularActMeta(
            id = "ndps_1985",
            code = "NDPS",
            year = "1985",
            badgeBgHex = 0xFFFDECE4L,
            badgeTextHex = 0xFFC2410CL,
            title = "The Narcotic Drugs and Psychotropic Substances Act, 1985",
            titleBn = "মাদকদ্রব্য ও সাইকোট্রপিক পদার্থ আইন, ১৯৮৫",
            titleHi = "स्वापक औषधि और मनःप्रभावी पदार्थ अधिनियम, 1985",
            citation = "Act No. 61 of 1985",
            effectiveDate = "14/11/1985",
            sectionCount = 128,
            category = "Central",
            assetFile = "popular_acts/ndps_1985.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/1359",
            statusNote = "In force. Includes 128 statutory entries across 7 Chapters (incl. S.32A note).",
        ),
        PopularActMeta(
            id = "pmla_2002",
            code = "PMLA",
            year = "2003",
            badgeBgHex = 0xFFE3F0FCL,
            badgeTextHex = 0xFF2563EBL,
            title = "The Prevention of Money Laundering Act, 2002",
            titleBn = "অর্থ পাচার প্রতিরোধ আইন, ২০০২",
            titleHi = "धन-शोधन निवारण अधिनियम, 2002",
            citation = "Act No. 15 of 2003",
            effectiveDate = "01/07/2005",
            sectionCount = 79,
            category = "Central",
            assetFile = "popular_acts/pmla_2002.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/2004",
            statusNote = "In force (79 entries, 10 Chapters). Upheld with notes in Vijay Madanlal Choudhary (2022).",
        ),
        PopularActMeta(
            id = "pocso_2012",
            code = "POCSO",
            year = "2012",
            badgeBgHex = 0xFFE0F5F1L,
            badgeTextHex = 0xFF0D9488L,
            title = "The Protection of Children from Sexual Offences Act, 2012",
            titleBn = "যৌন অপরাধ থেকে শিশু সুরক্ষা আইন, ২০১২",
            titleHi = "लैंगिक अपराधों से बालकों का संरक्षण अधिनियम, 2012",
            citation = "Act No. 32 of 2012",
            effectiveDate = "14/11/2012",
            sectionCount = 47,
            category = "Central",
            assetFile = "popular_acts/pocso_2012.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/2108",
            statusNote = "In force (amended 2019). Includes all 47 entries across 9 Chapters.",
        ),
        PopularActMeta(
            id = "rti_2005",
            code = "RTI",
            year = "2005",
            badgeBgHex = 0xFFFEF3DEL,
            badgeTextHex = 0xFFD97706L,
            title = "The Right to Information Act, 2005",
            titleBn = "তথ্য জানার অধিকার আইন, ২০০৫",
            titleHi = "सूचना का अधिकार अधिनियम, 2005",
            citation = "Act No. 22 of 2005",
            effectiveDate = "12/10/2005",
            sectionCount = 31,
            category = "Central",
            assetFile = "popular_acts/rti_2005.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/2063",
            statusNote = "In force (amended 2019). All 31 Sections across 6 Chapters.",
        ),
        PopularActMeta(
            id = "scst_1989",
            code = "SC/ST",
            year = "1989",
            badgeBgHex = 0xFFE2F4EAL,
            badgeTextHex = 0xFF15803DL,
            title = "The Scheduled Castes and the Scheduled Tribes (Prevention of Atrocities) Act, 1989",
            titleBn = "তফসিলি জাতি ও উপজাতি (অত্যাচার প্রতিরোধ) আইন, ১৯৮৯",
            titleHi = "अनुसूचित जाति और अनुसूचित जनजाति (अत्याचार निवारण) अधिनियम, 1989",
            citation = "Act No. 33 of 1989",
            effectiveDate = "30/01/1990",
            sectionCount = 26,
            category = "Central",
            assetFile = "popular_acts/scst_1989.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/1665",
            statusNote = "In force (amended 2015 & 2018). All 26 entries across 6 Chapters.",
        ),
        PopularActMeta(
            id = "uapa_1967",
            code = "UAPA",
            year = "1967",
            badgeBgHex = 0xFFEDE9FEL,
            badgeTextHex = 0xFF7C3AEDL,
            title = "The Unlawful Activities (Prevention) Act, 1967",
            titleBn = "বেআইনি কার্যকলাপ (প্রতিরোধ) আইন, ১৯৬৭",
            titleHi = "विधिविरुद्ध क्रियाकलाप (निवारण) अधिनियम, 1967",
            citation = "Act No. 37 of 1967",
            effectiveDate = "30/12/1967",
            sectionCount = 67,
            category = "Central",
            assetFile = "popular_acts/uapa_1967.json",
            indiaCodeUrl = "https://www.indiacode.nic.in/handle/123456789/1458",
            statusNote = "In force (amended 2004, 2008, 2012 & 2019). All 67 entries across 7 Chapters.",
        ),
    )

    fun findById(id: String): PopularActMeta? = acts.firstOrNull { it.id == id }
    fun findByCode(code: String): PopularActMeta? = acts.firstOrNull { it.code.equals(code, ignoreCase = true) }

    val totalEntriesAcrossAllActs: Int get() = acts.sumOf { it.sectionCount }
}

data class PopularActChapter(
    val code: String,
    val range: String,
    val titleEn: String,
    val titleBn: String,
    val titleHi: String,
) {
    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> titleBn.ifBlank { titleEn }
        AppLanguage.HINDI -> titleHi.ifBlank { titleEn }
        AppLanguage.ENGLISH -> titleEn
    }
}

data class PopularActSection(
    val actId: String,
    val section: String,
    val chapter: String,
    val title: String,
    val en: String,
    val bn: String,
    val hi: String,
    val reference: String,
    val crossRef: String = "",
    val tags: List<String> = emptyList(),
) {
    val itemId: String get() = "${actId}_sec_$section"

    fun explanation(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> bn.ifBlank { en }
        AppLanguage.HINDI -> hi.ifBlank { en }
        AppLanguage.ENGLISH -> en
    }

    fun audioScript(language: AppLanguage, actCode: String, chapterTitle: String): String = when (language) {
        AppLanguage.BANGLA -> "$actCode ধারা $section. $title. অধ্যায় $chapter: $chapterTitle. ব্যাখ্যা: $bn. রেফারেন্স: $reference."
        AppLanguage.HINDI -> "$actCode धारा $section. $title. अध्याय $chapter: $chapterTitle. व्याख्या: $hi. संदर्भ: $reference."
        AppLanguage.ENGLISH -> "$actCode Section $section. $title. Chapter $chapter: $chapterTitle. Explanation: $en. Reference: $reference."
    }

    fun matchesQuery(rawQuery: String, chapterTitle: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        val cleaned = q
            .removePrefix("section ")
            .removePrefix("sec ")
            .removePrefix("s.")
            .removePrefix("s ")
            .trim()
        return section.lowercase().contains(cleaned) ||
            section.lowercase() == q ||
            title.lowercase().contains(q) ||
            en.lowercase().contains(q) ||
            bn.lowercase().contains(q) ||
            hi.lowercase().contains(q) ||
            reference.lowercase().contains(q) ||
            crossRef.lowercase().contains(q) ||
            chapterTitle.lowercase().contains(q) ||
            tags.any { it.lowercase().contains(q) }
    }
}

data class PopularActDataset(
    val id: String,
    val code: String,
    val year: String,
    val title: String,
    val titleBn: String,
    val titleHi: String,
    val citation: String,
    val effectiveDate: String,
    val category: String,
    val indiaCodeUrl: String,
    val statusNote: String,
    val chapters: List<PopularActChapter>,
    val sections: List<PopularActSection>,
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> titleBn.ifBlank { title }
        AppLanguage.HINDI -> titleHi.ifBlank { title }
        AppLanguage.ENGLISH -> title
    }
}

fun popularTagLabel(tag: String, language: AppLanguage): String = when (tag.uppercase()) {
    "HIGH_IMPACT" -> when (language) {
        AppLanguage.BANGLA -> "গুরুত্বপূর্ণ"
        AppLanguage.HINDI -> "महत्वपूर्ण"
        AppLanguage.ENGLISH -> "Key"
    }
    "LANDMARK_SC" -> when (language) {
        AppLanguage.BANGLA -> "সুপ্রিম কোর্ট রায়"
        AppLanguage.HINDI -> "SC निर्णय"
        AppLanguage.ENGLISH -> "SC Ruling"
    }
    "BAIL" -> when (language) {
        AppLanguage.BANGLA -> "জামিন"
        AppLanguage.HINDI -> "जमानत"
        AppLanguage.ENGLISH -> "Bail"
    }
    "DIGITAL_EVIDENCE" -> when (language) {
        AppLanguage.BANGLA -> "ডিজিটাল"
        AppLanguage.HINDI -> "डिजिटल"
        AppLanguage.ENGLISH -> "Digital"
    }
    "AMENDED" -> when (language) {
        AppLanguage.BANGLA -> "সংশোধিত"
        AppLanguage.HINDI -> "संशोधित"
        AppLanguage.ENGLISH -> "Amended"
    }
    "REPEALED" -> when (language) {
        AppLanguage.BANGLA -> "রহিত"
        AppLanguage.HINDI -> "निरसित"
        AppLanguage.ENGLISH -> "Repealed"
    }
    else -> tag.replace('_', ' ')
}
