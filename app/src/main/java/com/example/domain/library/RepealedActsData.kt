package com.example.domain.library

import com.example.core.i18n.AppLanguage

data class RepealedActEntry(
    val id: String,
    val title: String,
    val year: String,
    val actNo: String,
    val repealedBy: String,
    val filterGroup: String,
    val en: String,
    val bn: String,
    val hi: String,
) {
    fun explanation(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> bn.ifBlank { en }
        AppLanguage.HINDI -> hi.ifBlank { en }
        AppLanguage.ENGLISH -> en
    }

    fun matchesQuery(rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        return title.lowercase().contains(q) ||
            year.contains(q) ||
            actNo.lowercase().contains(q) ||
            repealedBy.lowercase().contains(q)
    }
}

object RepealedActsData {
    private fun r(
        id: String,
        title: String,
        year: String,
        actNo: String,
        repealedBy: String,
        group: String,
        summaryEn: String,
    ) = RepealedActEntry(
        id = id,
        title = title,
        year = year,
        actNo = actNo,
        repealedBy = repealedBy,
        filterGroup = group,
        en = summaryEn,
        bn = "এই আইনটি ($actNo) '$repealedBy' দ্বারা রহিত/প্রতিস্থাপিত হয়েছে। $summaryEn",
        hi = "यह अधिनियम ($actNo) '$repealedBy' द्वारा निरसित/प्रतिस्थापित किया गया है। $summaryEn",
    )

    private const val REP_2025 = "Act 37 of 2025 (Repealing & Amending Act, 2025)"
    private const val REP_2023 = "Act 37 of 2023 (Repealing & Amending Act, 2023)"
    private const val REP_2021 = "Act 40 of 2021 (Farm Laws Repeal Act, 2021)"
    private const val REPLACED_2024 = "Replaced w.e.f. 01/07/2024 by New Criminal Laws"

    val entries: List<RepealedActEntry> = listOf(
        // Replaced legacy principal criminal codes (contextual reference)
        r("rep_ipc_1860", "Indian Penal Code, 1860", "1860", "Act 45 of 1860", "BNS 2023 (Act 45 of 2023)", REPLACED_2024, "Replaced by Bharatiya Nyaya Sanhita, 2023 w.e.f. 01/07/2024. Still applies to offences committed before 01/07/2024."),
        r("rep_crpc_1973", "Code of Criminal Procedure, 1973", "1974", "Act 2 of 1974", "BNSS 2023 (Act 46 of 2023)", REPLACED_2024, "Replaced by Bharatiya Nagarik Suraksha Sanhita, 2023 w.e.f. 01/07/2024. Pending pre-01/07/2024 trials continue under CrPC."),
        r("rep_iea_1872", "Indian Evidence Act, 1872", "1872", "Act 1 of 1872", "BSA 2023 (Act 47 of 2023)", REPLACED_2024, "Replaced by Bharatiya Sakshya Adhiniyam, 2023 w.e.f. 01/07/2024. Still governs pre-01/07/2024 proceedings."),

        // 2023 Amendment Acts repealed by Act 37 of 2025
        r("rep_2023_36", "Central Universities (Amendment) Act, 2023", "2023", "36 of 2023", REP_2025, "Act 37 of 2025", "Amendment incorporated into the parent Central Universities Act, 2009; spent amending Act repealed."),
        r("rep_2023_12", "Cinematograph (Amendment) Act, 2023", "2023", "12 of 2023", REP_2025, "Act 37 of 2025", "Anti-piracy and certification amendments integrated into the Cinematograph Act, 1952."),
        r("rep_2023_27", "Coastal Aquaculture Authority (Amendment) Act, 2023", "2023", "27 of 2023", REP_2025, "Act 37 of 2025", "Amendments absorbed into the parent Coastal Aquaculture Authority Act, 2005."),
        r("rep_2023_09", "Competition (Amendment) Act, 2023", "2023", "9 of 2023", REP_2025, "Act 37 of 2025", "Deal-value threshold and penalty amendments incorporated into the Competition Act, 2002."),
        r("rep_2023_13", "Constitution (Scheduled Tribes) Order (Amendment) Act, 2023", "2023", "13 of 2023", REP_2025, "Act 37 of 2025", "Schedule updates already carried into the Constitution (ST) Order."),
        r("rep_2023_02", "Constitution (Scheduled Tribes) Order (Fourth Amendment) Act, 2022", "2023", "2 of 2023", REP_2025, "Act 37 of 2025", "Schedule updates absorbed into the principal Order."),
        r("rep_2023_01", "Constitution (Scheduled Tribes) Order (Second Amendment) Act, 2022", "2023", "1 of 2023", REP_2025, "Act 37 of 2025", "Schedule updates absorbed into the principal Order."),
        r("rep_2023_14", "Constitution (Scheduled Tribes) Order (Second Amendment) Act, 2023", "2023", "14 of 2023", REP_2025, "Act 37 of 2025", "Schedule updates absorbed into the principal Order."),
        r("rep_2023_19", "Government of National Capital Territory of Delhi (Amendment) Act, 2023", "2023", "19 of 2023", REP_2025, "Act 37 of 2025", "Provisions regarding NCCSA incorporated into the GNCTD Act, 1991."),
        r("rep_2023_16", "Mines and Minerals (Development and Regulation) Amendment Act, 2023", "2023", "16 of 2023", REP_2025, "Act 37 of 2025", "Critical mineral exploration amendments integrated into MMDR Act, 1957."),
        r("rep_2023_11", "Multi-State Co-operative Societies (Amendment) Act, 2023", "2023", "11 of 2023", REP_2025, "Act 37 of 2025", "Governance amendments incorporated into the 2002 principal Act."),
        r("rep_2023_17", "Offshore Areas Mineral (Development and Regulation) Amendment Act, 2023", "2023", "17 of 2023", REP_2025, "Act 37 of 2025", "Offshore mining auction amendments absorbed into the 2002 Act."),

        // 2022
        r("rep_2022_20", "Constitution (SC and ST) Orders (Second Amendment) Act, 2022", "2022", "20 of 2022", REP_2025, "Act 37 of 2025", "Order modifications carried into the principal SC/ST Orders."),
        r("rep_2022_09", "Constitution (Scheduled Tribes) Order (Amendment) Act, 2022", "2022", "9 of 2022", REP_2025, "Act 37 of 2025", "Order modifications carried into the principal ST Order."),
        r("rep_2022_10", "Delhi Municipal Corporation (Amendment) Act, 2022", "2022", "10 of 2022", REP_2025, "Act 37 of 2025", "Unification of Delhi's three civic bodies incorporated into the DMC Act, 1957."),

        // 2021
        r("rep_2021_28", "Airports Economic Regulatory Authority of India (Amendment) Act, 2021", "2021", "28 of 2021", REP_2025, "Act 37 of 2025", "Incorporated into AERA Act, 2008."),
        r("rep_2021_03", "Arbitration and Conciliation (Amendment) Act, 2021", "2021", "3 of 2021", REP_2025, "Act 37 of 2025", "Incorporated into Arbitration and Conciliation Act, 1996."),
        r("rep_2021_27", "Central Universities (Amendment) Act, 2021", "2021", "27 of 2021", REP_2025, "Act 37 of 2025", "Incorporated into Central Universities Act, 2009."),
        r("rep_2021_22", "Coconut Development Board (Amendment) Act, 2021", "2021", "22 of 2021", REP_2025, "Act 37 of 2025", "Incorporated into Coconut Development Board Act, 1979."),
        r("rep_2021_32", "Constitution (Scheduled Tribes) Order (Amendment) Act, 2021", "2021", "32 of 2021", REP_2025, "Act 37 of 2025", "Carried into the principal ST Order."),
        r("rep_2021_30", "Deposit Insurance and Credit Guarantee Corporation (Amendment) Act, 2021", "2021", "30 of 2021", REP_2025, "Act 37 of 2025", "90-day payout amendment incorporated into DICGC Act, 1961."),
        r("rep_2021_49", "Election Laws (Amendment) Act, 2021", "2021", "49 of 2021", REP_2025, "Act 37 of 2025", "Electoral roll linking amendments incorporated into RP Acts 1950/1951."),
        r("rep_2021_21", "Factoring Regulation (Amendment) Act, 2021", "2021", "21 of 2021", REP_2025, "Act 37 of 2025", "Incorporated into Factoring Regulation Act, 2011."),
        r("rep_2021_37", "General Insurance Business (Nationalisation) Amendment Act, 2021", "2021", "37 of 2021", REP_2025, "Act 37 of 2025", "Incorporated into GIBNA, 1972."),
        r("rep_2021_15", "Government of National Capital Territory of Delhi (Amendment) Act, 2021", "2021", "15 of 2021", REP_2025, "Act 37 of 2025", "Incorporated into GNCTD Act, 1991."),
        r("rep_2021_44", "High Court and Supreme Court Judges (Salaries & Conditions) Amendment Act, 2021", "2021", "44 of 2021", REP_2025, "Act 37 of 2025", "Pension clarification incorporated into Judges' Salaries Acts."),
        r("rep_2021_26", "Insolvency and Bankruptcy Code (Amendment) Act, 2021", "2021", "26 of 2021", REP_2025, "Act 37 of 2025", "Pre-packaged insolvency for MSMEs incorporated into IBC, 2016."),
        r("rep_2021_38", "National Commission for Indian System of Medicine (Amendment) Act, 2021", "2021", "38 of 2021", REP_2025, "Act 37 of 2025", "Incorporated into NCISM Act, 2020."),
        r("rep_2021_43", "National Institute of Pharmaceutical Education and Research (Amendment) Act, 2021", "2021", "43 of 2021", REP_2025, "Act 37 of 2025", "Incorporated into NIPER Act, 1998."),

        // 2020
        r("rep_2020_13", "Aircraft (Amendment) Act, 2020", "2020", "13 of 2020", REP_2025, "Act 37 of 2025", "Incorporated into Aircraft Act, 1934 (later Bharatiya Vayuyan Adhiniyam, 2024)."),
        r("rep_2020_39", "Banking Regulation (Amendment) Act, 2020", "2020", "39 of 2020", REP_2025, "Act 37 of 2025", "Co-operative bank supervision amendments integrated into Banking Regulation Act, 1949."),
        r("rep_2020_04", "Constitution (Scheduled Tribes) Order (Amendment) Act, 2020", "2020", "4 of 2020", REP_2025, "Act 37 of 2025", "Carried into the principal ST Order."),
        r("rep_2020_22", "Essential Commodities (Amendment) Act, 2020", "2020", "22 of 2020", REP_2021, "Act 40 of 2021", "Substantively repealed by the Farm Laws Repeal Act, 2021."),
        r("rep_2020_20", "Farmers (Empowerment and Protection) Agreement on Price Assurance and Farm Services Act, 2020", "2020", "20 of 2020", REP_2021, "Act 40 of 2021", "Substantively repealed in full by the Farm Laws Repeal Act, 2021."),
        r("rep_2020_21", "Farmers' Produce Trade and Commerce (Promotion and Facilitation) Act, 2020", "2020", "21 of 2020", REP_2021, "Act 40 of 2021", "Substantively repealed in full by the Farm Laws Repeal Act, 2021."),
        r("rep_2020_24", "Homoeopathy Central Council (Amendment) Act, 2020", "2020", "24 of 2020", REP_2025, "Act 37 of 2025", "Spent amending Act repealed post transition to NCH Act, 2020."),
        r("rep_2020_25", "Indian Medicine Central Council (Amendment) Act, 2020", "2020", "25 of 2020", REP_2025, "Act 37 of 2025", "Spent amending Act repealed post transition to NCISM Act, 2020."),
        r("rep_2020_01", "Insolvency and Bankruptcy Code (Amendment) Act, 2020", "2020", "1 of 2020", REP_2025, "Act 37 of 2025", "Incorporated into IBC, 2016."),
        r("rep_2020_17", "Insolvency and Bankruptcy Code (Second Amendment) Act, 2020", "2020", "17 of 2020", REP_2025, "Act 37 of 2025", "COVID suspension provisions integrated into IBC, 2016."),
        r("rep_2020_18", "Salaries and Allowances of Ministers (Amendment) Act, 2020", "2020", "18 of 2020", REP_2025, "Act 37 of 2025", "Spent temporary amendment repealed."),
        r("rep_2020_19", "Salary, Allowances and Pension of Members of Parliament (Amendment) Act, 2020", "2020", "19 of 2020", REP_2023, "Act 37 of 2023", "Repealed as spent by the Repealing and Amending Act, 2023."),

        // 2019
        r("rep_2019_14", "Aadhaar and Other Laws (Amendment) Act, 2019", "2019", "14 of 2019", REP_2023, "Act 37 of 2023", "Amendments integrated into Aadhaar Act, 2016; spent Act repealed in 2023."),
        r("rep_2019_27", "Airports Economic Regulatory Authority of India (Amendment) Act, 2019", "2019", "27 of 2019", REP_2025, "Act 37 of 2025", "Incorporated into AERA Act, 2008."),
        r("rep_2019_48", "Arms (Amendment) Act, 2019", "2019", "48 of 2019", REP_2025, "Act 37 of 2025", "Two-firearm limit and enhanced penalties integrated into the Arms Act, 1959."),
    )
}
