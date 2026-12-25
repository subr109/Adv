package com.example.domain.bills

enum class BillStatus(val label: String, val colorHex: Long) {
    ENACTED("Enacted / Passed", 0xFF15803D),
    PASSED_BOTH("Passed Both Houses", 0xFF0D9488),
    PENDING_RS("Pending in Rajya Sabha", 0xFFD97706),
    PENDING_LS("Pending in Lok Sabha", 0xFF2563EB),
    COMMITTEE("Referred to Committee", 0xFF7C3AED),
    ORDINANCE("Ordinance", 0xFFDC2626),
    WITHDRAWN("Withdrawn / Repealed", 0xFF64748B),
}

data class ParliamentBillEntry(
    val id: String,
    val title: String,
    val year: Int,
    val billNumber: String,
    val ministry: String,
    val status: BillStatus,
    val summary: String,
    val officialUrl: String,
)

data class StateBillEntry(
    val id: String,
    val name: String,
    val initial: String,
    val badgeColorHex: Long,
    val assemblyUrl: String,
    val searchQuery: String,
)

data class LiveBillUpdateItem(
    val id: String,
    val title: String,
    val link: String,
    val source: String,
    val summary: String,
    val publishedLabel: String,
    val publishedAtMillis: Long,
)

data class LiveBillFeedResult(
    val items: List<LiveBillUpdateItem>,
    val fetchedAtMillis: Long,
    val error: String? = null,
)
