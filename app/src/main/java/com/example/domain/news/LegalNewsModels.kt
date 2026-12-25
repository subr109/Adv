package com.example.domain.news

enum class LegalNewsCategory(
    val label: String,
    val googleQuery: String,
    val includeDirectFeeds: Boolean = false,
) {
    LATEST(
        label = "Latest News",
        googleQuery = "India+legal+news+court+judgment",
        includeDirectFeeds = true,
    ),
    SUPREME_COURT(
        label = "Supreme Court",
        googleQuery = "Supreme+Court+of+India+ruling+OR+hearing",
        includeDirectFeeds = false,
    ),
    HIGH_COURTS(
        label = "High Courts",
        googleQuery = "High+Court+India+Bombay+OR+Calcutta+OR+Delhi+OR+Patna+OR+Madras",
        includeDirectFeeds = false,
    ),
    JUDGMENTS(
        label = "Judgments",
        googleQuery = "India+judgment+verdict+Supreme+Court+OR+High+Court",
        includeDirectFeeds = false,
    ),
    CONSUMER_CASES(
        label = "Consumer Cases",
        googleQuery = "NCDRC+OR+consumer+court+India+compensation+order",
        includeDirectFeeds = false,
    ),
    AIBE_RECRUITMENTS(
        label = "AIBE & Recruitments",
        googleQuery = "AIBE+OR+judicial+services+OR+civil+judge+recruitment+India",
        includeDirectFeeds = false,
    ),
}

data class LegalNewsItem(
    val id: String,
    val title: String,
    val link: String,
    val source: String,
    val summary: String,
    val publishedAtMillis: Long,
    val publishedLabel: String,
    val imageUrl: String = "",
    val category: LegalNewsCategory = LegalNewsCategory.LATEST,
)

data class LegalNewsFeedResult(
    val items: List<LegalNewsItem>,
    val fetchedAtMillis: Long,
    val errors: List<String> = emptyList(),
)

data class ImportantLinkGroup(
    val title: String,
    val links: List<ImportantLinkItem>,
)

data class ImportantLinkItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String,
    val accentHex: Long,
)

object ImportantLinksCatalog {
    val groups: List<ImportantLinkGroup> = listOf(
        ImportantLinkGroup(
            title = "Court Portals",
            links = listOf(
                ImportantLinkItem("sci", "Supreme Court of India", "Official website of the Apex Court", "https://www.sci.gov.in/", 0xFF2563EB),
                ImportantLinkItem("hc", "High Courts of India", "Official portals of all state High Courts", "https://ecourts.gov.in/ecourts_home/index.php?p=dist_court/highcourt", 0xFF0D9488),
                ImportantLinkItem("dc", "District Courts", "E-Courts services for district level", "https://services.ecourts.gov.in/ecourtindia_v6/", 0xFF7C3AED),
                ImportantLinkItem("vc", "Virtual Courts", "Live virtual court hearings and case status", "https://vcourts.gov.in/virtualcourt/", 0xFF0891B2),
                ImportantLinkItem("ecomm", "E-Committee Supreme Court", "Judicial technology & e-governance initiatives", "https://ecommitteesci.gov.in/", 0xFF4F46E5),
            ),
        ),
        ImportantLinkGroup(
            title = "Government Resources",
            links = listOf(
                ImportantLinkItem("indiacode", "India Code", "Digital Repository of all Central and State Acts", "https://www.indiacode.nic.in/", 0xFF16A34A),
                ImportantLinkItem("sansad", "Digital Sansad", "Parliament of India official portal", "https://sansad.in/ls", 0xFFD97706),
                ImportantLinkItem("gazette", "Gazette of India", "Official public journal of the Government", "https://egazette.gov.in/", 0xFFE11D48),
                ImportantLinkItem("lawmin", "Ministry of Law and Justice", "Nodal ministry for legal affairs & legislation", "https://lawmin.gov.in/", 0xFFEA580C),
                ImportantLinkItem("njdg", "National Judicial Data Grid (NJDG)", "Real-time case data of courts across India", "https://njdg.ecourts.gov.in/njdg_v3/", 0xFF0D9488),
            ),
        ),
        ImportantLinkGroup(
            title = "Legal Bodies",
            links = listOf(
                ImportantLinkItem("bci", "Bar Council of India", "Regulatory body for legal profession", "https://www.barcouncilofindia.org/", 0xFF2563EB),
                ImportantLinkItem("nalsa", "National Legal Services Authority", "Free legal aid & legal services scheme", "https://nalsa.gov.in/", 0xFF15803D),
                ImportantLinkItem("slsa", "State Legal Services Authorities", "Legal aid authorities for every state & UT", "https://nalsa.gov.in/services/legal-aid/state-legal-services-authorities", 0xFF7C3AED),
                ImportantLinkItem("nhrc", "Human Rights Commission", "National Human Rights Commission of India", "https://nhrc.nic.in/", 0xFF0284C7),
            ),
        ),
        ImportantLinkGroup(
            title = "Case Services & Filing",
            links = listOf(
                ImportantLinkItem("efiling", "E-Filing", "File case documents online", "https://efiling.ecourts.gov.in/", 0xFF2563EB),
                ImportantLinkItem("epay", "E-Pay", "eCourts digital payments for court fees", "https://pay.ecourts.gov.in/epay/", 0xFF16A34A),
                ImportantLinkItem("forms", "Forms of Advocates", "Downloadable advocate registration forms", "https://www.barcouncilofindia.org/info/downloads", 0xFFCA8A04),
                ImportantLinkItem("jsearch", "Judgment Search", "Search judgments of Supreme Court & High Courts", "https://judgments.ecourts.gov.in/", 0xFF7C3AED),
                ImportantLinkItem("digiscr", "Digital Supreme Court Reports", "Official digitised Supreme Court Reports (SCR)", "https://digiscr.sci.gov.in/", 0xFFE11D48),
            ),
        ),
        ImportantLinkGroup(
            title = "Other Resources",
            links = listOf(
                ImportantLinkItem("tihar", "Tihar Jail", "Official website of Tihar Prisons, Delhi", "https://tiharprisons.delhi.gov.in/", 0xFF475569),
                ImportantLinkItem("prs", "PRS Legislative Research", "Parliament & State Bill tracking and summaries", "https://prsindia.org/billtrack", 0xFF1D4ED8),
            ),
        ),
    )
}
