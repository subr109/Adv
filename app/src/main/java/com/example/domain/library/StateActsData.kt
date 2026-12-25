package com.example.domain.library

import com.example.core.i18n.AppLanguage

enum class JurisdictionType(val labelEn: String, val labelBn: String, val labelHi: String, val bgHex: Long, val accentHex: Long) {
    STATE("STATE", "রাজ্য", "राज्य", 0xFFE3F0FCL, 0xFF2563EBL),
    UNION_TERRITORY("UNION TERRITORY", "কেন্দ্রশাসিত অঞ্চল", "केंद्र शासित प्रदेश", 0xFFE0F5F1L, 0xFF0D9488L),
    MUNICIPAL("MUNICIPAL", "পৌরসভা", "नगरपालिका", 0xFFFEF3DEL, 0xFFD97706L),
    HISTORICAL("HISTORICAL", "ঐতিহাসিক", "ऐतिहासिक", 0xFFEDE9FEL, 0xFF7C3AEDL);

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> labelBn
        AppLanguage.HINDI -> labelHi
        AppLanguage.ENGLISH -> labelEn
    }
}

data class KeyStateAct(
    val title: String,
    val year: String,
    val citation: String,
    val en: String,
    val bn: String,
    val hi: String,
) {
    fun brief(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> bn.ifBlank { en }
        AppLanguage.HINDI -> hi.ifBlank { en }
        AppLanguage.ENGLISH -> en
    }
}

data class StateJurisdiction(
    val id: String,
    val name: String,
    val type: JurisdictionType,
    val totalActsCount: Int,
    val indiaCodeUrl: String,
    val keyActs: List<KeyStateAct>,
) {
    fun matchesQuery(rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        return name.lowercase().contains(q) ||
            type.labelEn.lowercase().contains(q) ||
            keyActs.any { it.title.lowercase().contains(q) || it.citation.lowercase().contains(q) }
    }
}

object StateActsData {
    private fun act(
        title: String,
        year: String,
        citation: String,
        en: String,
        bn: String = en,
        hi: String = en,
    ) = KeyStateAct(title, year, citation, en, bn, hi)

    private const val IC = "https://www.indiacode.nic.in/"

    val jurisdictions: List<StateJurisdiction> = listOf(
        // STATES
        StateJurisdiction("ap", "Andhra Pradesh", JurisdictionType.STATE, 757, IC, listOf(
            act("Andhra Pradesh Land Grabbing (Prohibition) Act", "1982", "Act 12 of 1982", "Prohibits land grabbing and sets up Special Courts for speedy trial."),
            act("Andhra Pradesh Panchayat Raj Act", "1994", "Act 13 of 1994", "Establishes three-tier Panchayati Raj governance in rural areas."),
            act("Andhra Pradesh Rights in Land and Pattadar Pass Books Act", "1971", "Act 26 of 1971", "Governs land records, mutation, and Pattadar pass books."),
        )),
        StateJurisdiction("ar", "Arunachal Pradesh", JurisdictionType.STATE, 80, IC, listOf(
            act("Arunachal Pradesh Panchayati Raj Act", "1997", "Act 5 of 2001", "Constitutes Gram, Anchal, and Zilla Parishad institutions."),
            act("Arunachal Pradesh Lokayukta Act", "2014", "Act 7 of 2014", "Establishes Lokayukta to inquire into corruption allegations against public servants."),
        )),
        StateJurisdiction("as", "Assam", JurisdictionType.STATE, 409, IC, listOf(
            act("Assam Land and Revenue Regulation", "1886", "Reg. 1 of 1886", "Core legislation governing land revenue, settlement, and patta rights in Assam."),
            act("Assam Panchayat Act", "1994", "Act 18 of 1994", "Regulates Gaon Panchayats, Anchalik Panchayats, and Zilla Parishads."),
            act("Assam Repealing Act", "2020", "Act 12 of 2020", "Repeals outdated state enactments including Assam Madrassa Education Act."),
        )),
        StateJurisdiction("br", "Bihar", JurisdictionType.STATE, 766, IC, listOf(
            act("Bihar Tenancy Act", "1885", "Act 8 of 1885", "Governs landlord-tenant relations and raiyat rights in agricultural land."),
            act("Bihar Prohibition and Excise Act", "2016", "Act 20 of 2016", "Enforces complete prohibition on manufacture, trade, and consumption of liquor."),
            act("Bihar Right to Public Services Act", "2011", "Act 4 of 2011", "Guarantees time-bound delivery of notified public services."),
        )),
        StateJurisdiction("cg", "Chhattisgarh", JurisdictionType.STATE, 257, IC, listOf(
            act("Chhattisgarh Land Revenue Code", "1959", "Act 20 of 1959", "Comprehensive code governing land tenure, mutation, and revenue courts."),
            act("Chhattisgarh Rent Control Act", "2011", "Act 19 of 2012", "Regulates rent agreements, eviction grounds, and Rent Controllers."),
        )),
        StateJurisdiction("ga", "Goa", JurisdictionType.STATE, 322, IC, listOf(
            act("Goa, Daman and Diu Agricultural Tenancy Act", "1964", "Act 7 of 1964", "Protects agricultural tenants and regulates land cultivation rights."),
            act("Goa Panchayat Raj Act", "1994", "Act 14 of 1994", "Establishes Village Panchayats and Zilla Panchayats in Goa."),
        )),
        StateJurisdiction("gj", "Gujarat", JurisdictionType.STATE, 523, IC, listOf(
            act("Gujarat Land Revenue Code", "1879", "Bom. Act 5 of 1879", "Governs revenue administration, survey, and land conversion in Gujarat."),
            act("Gujarat Control of Terrorism and Organised Crime Act (GUJCTOC)", "2015", "Act 24 of 2019", "Provides special powers to combat organised crime and terrorism."),
            act("Gujarat Tenancy and Agricultural Lands Act", "1948", "Bom. Act 67 of 1948", "Regulates agricultural tenancy and tillers' ownership rights."),
        )),
        StateJurisdiction("hr", "Haryana", JurisdictionType.STATE, 745, IC, listOf(
            act("Haryana Panchayati Raj Act", "1994", "Act 11 of 1994", "Governs Gram Panchayats, Panchayat Samitis, and Zilla Parishads."),
            act("Haryana Urban (Control of Rent and Eviction) Act", "1973", "Act 11 of 1973", "Balances rights of landlords and tenants in urban properties."),
        )),
        StateJurisdiction("hp", "Himachal Pradesh", JurisdictionType.STATE, 242, IC, listOf(
            act("Himachal Pradesh Tenancy and Land Reforms Act", "1972", "Act 8 of 1974", "Contains Section 118 restrictions on non-agriculturist land transfers."),
            act("Himachal Pradesh Panchayati Raj Act", "1994", "Act 4 of 1994", "Provides framework for rural local self-government."),
        )),
        StateJurisdiction("jh", "Jharkhand", JurisdictionType.STATE, 327, IC, listOf(
            act("Chota Nagpur Tenancy (CNT) Act", "1908", "Ben. Act 6 of 1908", "Protects tribal land ownership and restricts transfer of raiyati land."),
            act("Santhal Parganas Tenancy (SPT) Act", "1949", "Bihar Act 14 of 1949", "Restricts alienation of tribal and non-tribal agricultural land in Santhal Parganas."),
        )),
        StateJurisdiction("ka", "Karnataka", JurisdictionType.STATE, 334, IC, listOf(
            act("Karnataka Land Reforms Act", "1961", "Act 10 of 1962", "Governs tenancy reforms, ceiling limits, and agricultural land rights."),
            act("Karnataka Land Revenue Act", "1964", "Act 12 of 1964", "Regulates survey, record of rights, mutation, and revenue appeals."),
            act("Karnataka Rent Act", "1999", "Act 34 of 2001", "Modernises residential and commercial tenancy regulation in Karnataka."),
        )),
        StateJurisdiction("kl", "Kerala", JurisdictionType.STATE, 231, IC, listOf(
            act("Kerala Land Reforms Act", "1963", "Act 1 of 1964", "Landmark legislation conferring ownership on cultivating tenants and kudikidappukars."),
            act("Kerala Buildings (Lease and Rent Control) Act", "1965", "Act 2 of 1965", "Governs fair rent, eviction petitions, and Rent Control Courts."),
            act("Kerala Panchayat Raj Act", "1994", "Act 13 of 1994", "Empowers local self-government institutions across Kerala."),
        )),
        StateJurisdiction("mp", "Madhya Pradesh", JurisdictionType.STATE, 927, IC, listOf(
            act("Madhya Pradesh Land Revenue Code", "1959", "Act 20 of 1959", "Principal statute governing revenue courts, mutation, diversion, and bhumiswami rights."),
            act("Madhya Pradesh Accommodation Control Act", "1961", "Act 41 of 1961", "Regulates landlord-tenant disputes and standard rent."),
        )),
        StateJurisdiction("mh", "Maharashtra", JurisdictionType.STATE, 698, IC, listOf(
            act("Maharashtra Rent Control Act", "1999", "Act 18 of 2000", "Unifies tenancy and standard rent laws across Maharashtra."),
            act("Maharashtra Control of Organised Crime Act (MCOCA)", "1999", "Act 30 of 1999", "Special statute combating organised crime syndicates."),
            act("Maharashtra Land Revenue Code", "1966", "Act 41 of 1966", "Governs land records (7/12 extract), mutation, and revenue appeals."),
            act("Maharashtra Stamp Act", "1958", "Bom. Act 60 of 1958", "Prescribes stamp duty on conveyances, leases, and legal instruments."),
        )),
        StateJurisdiction("mn", "Manipur", JurisdictionType.STATE, 261, IC, listOf(
            act("Manipur Land Revenue and Land Reforms Act", "1960", "Act 33 of 1960", "Regulates land revenue, settlement, and land rights in valley areas."),
            act("Manipur Panchayati Raj Act", "1994", "Act 26 of 1994", "Provides framework for rural local bodies in Manipur."),
        )),
        StateJurisdiction("ml", "Meghalaya", JurisdictionType.STATE, 776, IC, listOf(
            act("Meghalaya Transfer of Land (Regulation) Act", "1971", "Act 1 of 1972", "Restricts transfer of land in Meghalaya to protect tribal interests."),
            act("Meghalaya Residents Safety and Security Act", "2016", "Act 10 of 2016", "Establishes verification framework for tenants and facilitation centres."),
        )),
        StateJurisdiction("mz", "Mizoram", JurisdictionType.STATE, 227, IC, listOf(
            act("Mizoram Land Revenue Act", "2013", "Act 5 of 2013", "Consolidates land revenue administration and Land Settlement Certificates."),
            act("Mizoram Liquor (Prohibition) Act", "2019", "Act 8 of 2019", "Regulates prohibition of alcohol in Mizoram."),
        )),
        StateJurisdiction("nl", "Nagaland", JurisdictionType.STATE, 240, IC, listOf(
            act("Nagaland Municipal Act", "2023", "Act 4 of 2023", "Establishes urban local bodies and municipal governance framework."),
            act("Nagaland Communitisation of Public Institutions and Services Act", "2002", "Act 2 of 2002", "Devolves management of public services to local village communities."),
        )),
        StateJurisdiction("od", "Odisha", JurisdictionType.STATE, 861, IC, listOf(
            act("Odisha Land Reforms Act", "1960", "Act 16 of 1960", "Governs tenancy rights, land ceilings, and protection of SC/ST land."),
            act("Odisha Mutation Manual & Survey Settlement Act", "1958", "Act 3 of 1959", "Regulates record-of-rights (RoR), land survey, and mutation proceedings."),
        )),
        StateJurisdiction("pb", "Punjab", JurisdictionType.STATE, 987, IC, listOf(
            act("Punjab Land Revenue Act", "1887", "Act 17 of 1887", "Core code for jamabandi, mutation, partition, and revenue officers."),
            act("Punjab Rent Act", "1995", "Act 13 of 2012", "Reforms urban tenancy agreements and fast-track eviction."),
        )),
        StateJurisdiction("rj", "Rajasthan", JurisdictionType.STATE, 1190, IC, listOf(
            act("Rajasthan Tenancy Act", "1955", "Act 3 of 1955", "Governs khatedari rights, agricultural leases, and tenancy disputes."),
            act("Rajasthan Land Revenue Act", "1956", "Act 15 of 1956", "Regulates land records, survey, mutation, and revenue hierarchy."),
            act("Rajasthan Rent Control Act", "2001", "Act 1 of 2003", "Establishes Rent Tribunals and Appellate Rent Tribunals."),
        )),
        StateJurisdiction("sk", "Sikkim", JurisdictionType.STATE, 115, IC, listOf(
            act("Sikkim Panchayat Act", "1993", "Act 6 of 1993", "Constitutes Gram and Zilla Panchayats in Sikkim."),
            act("Sikkim Anti Drugs Act", "2006", "Act 2 of 2006", "Controls abuse and trafficking of controlled substances."),
        )),
        StateJurisdiction("tn", "Tamil Nadu", JurisdictionType.STATE, 1077, IC, listOf(
            act("Tamil Nadu Regulation of Rights and Responsibilities of Landlords and Tenants Act", "2017", "Act 42 of 2017", "Mandates written tenancy agreements and establishes Rent Courts."),
            act("Tamil Nadu Patta Pass Book Act", "1983", "Act 4 of 1986", "Governs issuance and correction of patta land records."),
            act("Tamil Nadu Panchayats Act", "1994", "Act 21 of 1994", "Establishes three-tier rural local governance."),
        )),
        StateJurisdiction("tg", "Telangana", JurisdictionType.STATE, 319, IC, listOf(
            act("Telangana Rights in Land and Pattadar Pass Books Act", "2020", "Act 9 of 2020", "Digitizes land records and streamlines mutation and registration."),
            act("Telangana Panchayat Raj Act", "2018", "Act 5 of 2018", "Governs Gram Panchayats, Mandal Parishads, and Zilla Parishads."),
        )),
        StateJurisdiction("tr", "Tripura", JurisdictionType.STATE, 83, IC, listOf(
            act("Tripura Land Revenue and Land Reforms Act", "1960", "Act 43 of 1960", "Governs land settlement, mutation, and protection of tribal land.", "ত্রিপুরা ভূমি রাজস্ব ও ভূমি সংস্কার আইন, ১৯৬০।", "त्रिपुरा भूमि राजस्व और भूमि सुधार अधिनियम, 1960।"),
            act("Tripura Panchayats Act", "1993", "Act 7 of 1993", "Constitutes Panchayati Raj bodies across non-ADC areas."),
        )),
        StateJurisdiction("up", "Uttar Pradesh", JurisdictionType.STATE, 944, IC, listOf(
            act("Uttar Pradesh Revenue Code", "2006", "Act 8 of 2012", "Replaces UPZA&LR Act; governs khatauni, mutation, demarcation, and revenue appeals."),
            act("Uttar Pradesh Regulation of Urban Premises Tenancy Act", "2021", "Act 16 of 2021", "Establishes Rent Authority and caps security deposits."),
            act("Uttar Pradesh Gangsters and Anti-Social Activities (Prevention) Act", "1986", "Act 7 of 1986", "Special criminal statute targeting organised gang activities."),
        )),
        StateJurisdiction("uk", "Uttarakhand", JurisdictionType.STATE, 150, IC, listOf(
            act("Uniform Civil Code of Uttarakhand", "2024", "Act 3 of 2024", "Codifies uniform laws on marriage, divorce, succession, and live-in relationships."),
            act("Uttarakhand Zamindari Abolition and Land Reforms Act", "1950", "Adapted", "Governs agricultural land tenure and transfer restrictions."),
        )),
        StateJurisdiction("wb", "West Bengal", JurisdictionType.STATE, 630, IC, listOf(
            act("West Bengal Land Reforms Act", "1955", "W.B. Act 10 of 1956", "Core Act governing raiyats, bargadars, mutation, conversion (S.4C), and pre-emption (S.8).", "পশ্চিমবঙ্গ ভূমি সংস্কার আইন, ১৯৫৫ — রায়ত, বর্গাদার, মিউটেশন, কনভার্শন (ধারা ৪C) ও প্রি-এম্পশন (ধারা ৮)।", "पश्चिम बंगाल भूमि सुधार अधिनियम, 1955 — रैयत, बर्गदार, नामांतरण और पूर्वक्रय।"),
            act("West Bengal Premises Tenancy Act", "1997", "W.B. Act 37 of 1997", "Regulates landlord-tenant rights, fair rent, and eviction suits in West Bengal.", "পশ্চিমবঙ্গ গৃহভাড়া আইন, ১৯৯৭ — ভাড়াটিয়া ও বাড়িওয়ালার অধিকার, ন্যায্য ভাড়া ও উচ্ছেদ।", "पश्चिम बंगाल परिसर किराया अधिनियम, 1997।"),
            act("West Bengal Estates Acquisition Act", "1953", "W.B. Act 1 of 1954", "Abolished intermediary zamindari estates and vested excess lands in the State.", "জমিদারি প্রথা উচ্ছেদ ও অতিরিক্ত জমি রাষ্ট্রে ন্যস্তকরণ আইন।", "पश्चिम बंगाल संपदा अधिग्रहण अधिनियम, 1953।"),
            act("West Bengal Panchayat Act", "1973", "W.B. Act 41 of 1973", "Constitutes Gram Panchayat, Panchayat Samiti, and Zilla Parishad in WB.", "পশ্চিমবঙ্গে ত্রিস্তরীয় পঞ্চায়েত ব্যবস্থা পরিচালনা আইন।", "पश्चिम बंगाल पंचायत अधिनियम, 1973।"),
            act("West Bengal Municipal Act", "1993", "W.B. Act 22 of 1993", "Governs municipal administration, building plans, and property tax.", "পৌর প্রশাসন, ভবন নির্মাণ অনুমোদন ও সম্পত্তি কর আইন।", "पश्चिम बंगाल नगरपालिका अधिनियम, 1993।"),
        )),

        // UNION TERRITORIES
        StateJurisdiction("an", "Andaman & Nicobar Islands", JurisdictionType.UNION_TERRITORY, 13, IC, listOf(
            act("Andaman and Nicobar Islands Land Revenue and Land Reforms Regulation", "1966", "Reg. 2 of 1966", "Governs land revenue, allotment, and tenancy rights in the islands."),
        )),
        StateJurisdiction("ch", "Chandigarh", JurisdictionType.UNION_TERRITORY, 47, IC, listOf(
            act("Capital of Punjab (Development and Regulation) Act", "1952", "Act 27 of 1952", "Core urban planning, building regulation, and estate control law for Chandigarh."),
        )),
        StateJurisdiction("dn", "Dadra & Nagar Haveli", JurisdictionType.UNION_TERRITORY, 12, IC, listOf(
            act("Dadra and Nagar Haveli Land Reforms Regulation", "1971", "Reg. 3 of 1971", "Regulates agricultural tenancy and land ceilings in Dadra & Nagar Haveli."),
        )),
        StateJurisdiction("dd", "Daman & Diu", JurisdictionType.UNION_TERRITORY, 29, IC, listOf(
            act("Goa, Daman and Diu Land Revenue Code", "1968", "Act 9 of 1969", "Governs revenue administration and land records in Daman & Diu."),
        )),
        StateJurisdiction("dl", "Delhi (NCT)", JurisdictionType.UNION_TERRITORY, 252, IC, listOf(
            act("Delhi Rent Control Act", "1958", "Act 59 of 1958", "Governs protected tenancies, standard rent, and eviction petitions in Delhi."),
            act("Delhi Land Reforms Act", "1954", "Act 8 of 1954", "Regulates bhumidhari rights and agricultural land consolidation in NCT Delhi."),
            act("Delhi Municipal Corporation Act", "1957", "Act 66 of 1957", "Establishes unified Municipal Corporation of Delhi (amended 2022)."),
        )),
        StateJurisdiction("jk", "Jammu & Kashmir", JurisdictionType.UNION_TERRITORY, 443, IC, listOf(
            act("Jammu and Kashmir Land Revenue Act", "Svt. 1996", "Act 12 of 1996", "Primary revenue law for records of rights, mutation, and partition in J&K."),
            act("Jammu and Kashmir Reorganisation Act", "2019", "Act 34 of 2019", "Reorganised the erstwhile State into UTs of J&K and Ladakh w.e.f. 31/10/2019."),
        )),
        StateJurisdiction("la", "Ladakh", JurisdictionType.UNION_TERRITORY, 5, IC, listOf(
            act("Ladakh Autonomous Hill Development Councils Act", "1997", "Adapted 2020", "Governs Leh and Kargil Autonomous Hill Development Councils."),
        )),
        StateJurisdiction("ld", "Lakshadweep", JurisdictionType.UNION_TERRITORY, 5, IC, listOf(
            act("Laccadive, Minicoy and Amindivi Islands Land Revenue and Tenancy Regulation", "1965", "Reg. 6 of 1965", "Governs land revenue and tenancy across Lakshadweep islands."),
        )),
        StateJurisdiction("py", "Puducherry", JurisdictionType.UNION_TERRITORY, 27, IC, listOf(
            act("Puducherry Buildings (Lease and Rent Control) Act", "1969", "Act 5 of 1969", "Regulates building leases, fair rent, and eviction in Puducherry."),
        )),

        // MUNICIPAL
        StateJurisdiction("bbmp", "Bengaluru (BBMP)", JurisdictionType.MUNICIPAL, 13, IC, listOf(
            act("Bruhat Bengaluru Mahanagara Palike (BBMP) Act", "2020", "Kar. Act 53 of 2020", "Dedicated municipal legislation for Bengaluru covering property tax, zoning, and ward governance."),
            act("Karnataka Municipal Corporations Act", "1976", "Kar. Act 14 of 1977", "Foundational framework governing municipal corporations across Karnataka."),
        )),

        // HISTORICAL
        StateJurisdiction("mb", "Madhya Bharat", JurisdictionType.HISTORICAL, 31, IC, listOf(
            act("Madhya Bharat Land Revenue and Tenancy Act", "Svt. 2007", "Act 66 of 1950", "Pre-1956 historical enactment applicable prior to the MP Land Revenue Code, 1959."),
            act("Madhya Bharat Accommodation Control Act", "1955", "Act 23 of 1955", "Historical tenancy enactment preceding the 1961 MP Accommodation Control Act."),
        )),
    )

    val totalIndexedCount: Int get() = jurisdictions.sumOf { it.totalActsCount }
}
