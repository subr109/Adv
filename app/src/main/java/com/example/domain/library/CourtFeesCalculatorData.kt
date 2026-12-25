package com.example.domain.library

import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.roundToLong

enum class CourtFeeState(
    val id: String,
    val displayName: String,
    val actCitation: String,
    val maxAdValoremCap: Long?, // null = uncapped
    val rateNote: String,
) {
    WEST_BENGAL("wb", "West Bengal", "West Bengal Court-fees Act, 1970 (Sch. I)", 50_000L, "Tiered ad-valorem up to ₹50,000 max cap on standard plaints."),
    CENTRAL_1870("central", "Central (1870 Act)", "Court-fees Act, 1870 (Schedule I & II)", null, "Standard 7.5% up to ₹1K, 5% next slabs, ~1%–3% above (state-amended)."),
    DELHI("dl", "Delhi", "Court-fees Act, 1870 (as applied to NCT Delhi)", null, "Ad-valorem ~3%–4% progressive slab on money/property value; Sec. 16 refund applies."),
    MAHARASHTRA("mh", "Maharashtra", "Maharashtra Court Fees Act, 1959 (Sch. I)", 3_00_000L, "Progressive ad-valorem capped at ₹3,00,000 on civil suits."),
    UTTAR_PRADESH("up", "Uttar Pradesh", "UP Court-fees Act, 1870 (State Amended)", null, "Tiered ad-valorem ~7.5% initial descending to ~2.5% on higher claims."),
    KARNATAKA("ka", "Karnataka", "Karnataka Court Fees & Suits Valuation Act, 1958", null, "2.5%–6.67% tiered slabs under Article 1, Schedule I."),
    TAMIL_NADU("tn", "Tamil Nadu", "TN Court-fees & Suits Valuation Act, 1955 (2017 Amend.)", null, "Flat 3% ad-valorem on plaint value (simplified post-2017 amendment)."),
    GUJARAT("gj", "Gujarat", "Gujarat Court-fees Act, 2004", 75_000L, "Progressive ad-valorem capped at ₹75,000."),
    RAJASTHAN("rj", "Rajasthan", "Rajasthan Court-fees & Suits Valuation Act, 1961", null, "Progressive tiered slabs (2%–7.5% decreasing marginally)."),
    BIHAR("br", "Bihar", "Bihar Court-fees Act (1870 Amended)", 50_000L, "Tiered ad-valorem capped at ₹50,000 on civil suits."),
    KERALA("kl", "Kerala", "Kerala Court Fees & Suits Valuation Act, 1959", null, "Progressive slab ~4% up to ₹1L, ~10% mid slabs, ~8% above ₹10L."),
}

enum class CourtFeeSuitType(
    val id: String,
    val title: LocalizedText,
    val statuteTag: String,
    val isFixedOrSpecial: Boolean = false,
) {
    MONEY_RECOVERY("money", LocalizedText("Money Suit / Recovery / Damages", "টাকা আদায় / মানি স্যুট", "धन वसूली / क्षतिपूर्ति वाद"), "Order VII CPC / Sch. I"),
    TITLE_POSSESSION("title", LocalizedText("Title & Possession / Specific Perf.", "স্বত্ব, দখল ও নির্দিষ্ট কার্যসম্পাদন", "स्वत्व, कब्जा व विशिष्ट पालन"), "SRA / Suits Valuation"),
    DECLARATION_INJ("decl_inj", LocalizedText("Declaration + Consequential Relief", "ঘোষণা ও আনুষঙ্গিক প্রতিকার", "घोषणा एवं अनुवर्ती राहत"), "Sec. 7(iv)(c) CF Act"),
    PARTITION("partition", LocalizedText("Partition Suit (Joint Property)", "বাটোয়ারা মামলা (যৌথ সম্পত্তি)", "बंटवारा वाद (संयुक्त संपत्ति)"), "Sec. 7(iv)(b) / Sch. II"),
    APPEAL_CIVIL("appeal", LocalizedText("First Appeal (Civil Decree)", "প্রথম দেওয়ানি আপিল", "प्रथम दीवानी अपील"), "Sch. I Art. 1"),
    PROBATE_SUCCESSION("probate", LocalizedText("Probate / LOA / Succession Cert.", "প্রোবেট / উত্তরাধিকার সনদ", "प्रोबेट / उत्तराधिकार प्रमाणपत्र"), "Sec. 372 / Sch. I Art. 11–12"),
    CONSUMER_CPA("consumer", LocalizedText("Consumer Complaint (CPA 2019)", "ক্রেতা সুরক্ষা অভিযোগ (CPA 2019)", "उपभोक्ता परिवाद (CPA 2019)"), "CPA 2020 Filing Rules", isFixedOrSpecial = true),
    MACT_CLAIM("mact", LocalizedText("MACT Accident Claim", "মোটর দুর্ঘটনা দাবি (MACT)", "मोटर दुर्घटना दावा (MACT)"), "MV Act Rules", isFixedOrSpecial = true),
    NI_138("ni138", LocalizedText("Cheque Bounce (NI Act Sec. 138)", "চেক বাউন্স (NI Act ১৩৮)", "चेक बाउंस (NI Act 138)"), "Criminal Complaint", isFixedOrSpecial = true),
    MATRIMONIAL("matrimonial", LocalizedText("Divorce / Maintenance / DV", "বিবাহবিচ্ছেদ / খোরপোশ / DV", "तलाक / भरण-पोषण / DV"), "Sch. II Fixed Fee", isFixedOrSpecial = true),
}

data class CourtFeeSlabLine(
    val label: String,
    val amount: Long,
)

data class CourtFeeResult(
    val state: CourtFeeState,
    val suitType: CourtFeeSuitType,
    val valuation: Long,
    val estimatedFee: Long,
    val lokAdalatRefund: Long,
    val forumSuggestion: String,
    val slabs: List<CourtFeeSlabLine>,
    val note: String,
)

data class FixedCourtFeeScheduleItem(
    val id: String,
    val title: LocalizedText,
    val category: String,
    val statuteRef: String,
    val feeRange: String,
    val note: String,
)

object CourtFeesCalculator {

    fun calculate(
        state: CourtFeeState,
        suitType: CourtFeeSuitType,
        rawValuation: Long,
    ): CourtFeeResult {
        val v = rawValuation.coerceAtLeast(0L)
        val slabs = mutableListOf<CourtFeeSlabLine>()

        // 1. Consumer Protection Act 2019 (Rules, 2020 — uniform across India!)
        if (suitType == CourtFeeSuitType.CONSUMER_CPA) {
            val fee = when {
                v <= 5_00_000L -> 0L
                v <= 10_00_000L -> 200L
                v <= 20_00_000L -> 400L
                v <= 50_00_000L -> 1_000L
                v <= 1_00_00_000L -> 2_000L
                v <= 2_00_00_000L -> 2_500L
                v <= 4_00_00_000L -> 4_000L
                v <= 6_00_00_000L -> 5_000L
                v <= 8_00_00_000L -> 6_000L
                v <= 10_00_00_000L -> 7_000L
                else -> 7_500L
            }
            val forum = when {
                v <= 50_00_000L -> "District Consumer Commission (DCDRC) — up to ₹50 Lakh paid value"
                v <= 2_00_00_000L -> "State Consumer Commission (SCDRC) — ₹50 Lakh to ₹2 Crore"
                else -> "National Consumer Commission (NCDRC) — above ₹2 Crore"
            }
            slabs.add(CourtFeeSlabLine("Statutory CPA 2019 Filing Fee (Paid Consideration)", fee))
            return CourtFeeResult(
                state = state,
                suitType = suitType,
                valuation = v,
                estimatedFee = fee,
                lokAdalatRefund = 0L,
                forumSuggestion = forum,
                slabs = slabs,
                note = "Uniform across India under Consumer Protection (Consumer Disputes Redressal Commissions) Rules, 2020. Up to ₹5 lakh paid value has NIL fee.",
            )
        }

        // 2. Fixed / Special proceedings
        if (suitType == CourtFeeSuitType.NI_138) {
            val fee = if (state == CourtFeeState.MAHARASHTRA) 200L else 50L
            slabs.add(CourtFeeSlabLine("Criminal Complaint Fixed Stamp", fee))
            slabs.add(CourtFeeSlabLine("Vakalatnama & Welfare Stamp (approx.)", 30L))
            return CourtFeeResult(
                state = state,
                suitType = suitType,
                valuation = v,
                estimatedFee = fee + 30L,
                lokAdalatRefund = 0L,
                forumSuggestion = "Judicial Magistrate (JMFC) / Metropolitan Magistrate Court",
                slabs = slabs,
                note = "NI Act Sec. 138 is a criminal complaint; ad-valorem fee is NOT charged on cheque amount in most states (some local stamps vary slightly).",
            )
        }

        if (suitType == CourtFeeSuitType.MACT_CLAIM) {
            val fixedFee = when {
                v <= 10_000L -> 10L
                v <= 50_000L -> 50L
                v <= 1_00_000L -> 100L
                else -> (100L + ((v - 1_00_000L) / 1_00_000L) * 50L).coerceAtMost(2_000L)
            }
            slabs.add(CourtFeeSlabLine("MACT Claim Petition Fee (indicative state rule)", fixedFee))
            return CourtFeeResult(
                state = state,
                suitType = suitType,
                valuation = v,
                estimatedFee = fixedFee,
                lokAdalatRefund = 0L,
                forumSuggestion = "Motor Accident Claims Tribunal (MACT) — District Judge",
                slabs = slabs,
                note = "Many states exempt or charge only nominal/deferred court fees on MACT claims payable upon award disbursement.",
            )
        }

        if (suitType == CourtFeeSuitType.MATRIMONIAL) {
            val fee = when (state) {
                CourtFeeState.MAHARASHTRA -> 100L
                CourtFeeState.WEST_BENGAL -> 50L
                CourtFeeState.DELHI -> 40L
                CourtFeeState.KARNATAKA -> 200L
                else -> 50L
            }
            slabs.add(CourtFeeSlabLine("Schedule II Fixed Matrimonial Fee", fee))
            slabs.add(CourtFeeSlabLine("Process Fee & Vakalatnama (approx.)", 50L))
            return CourtFeeResult(
                state = state,
                suitType = suitType,
                valuation = v,
                estimatedFee = fee + 50L,
                lokAdalatRefund = 0L,
                forumSuggestion = "Principal Judge, Family Court / District Judge",
                slabs = slabs,
                note = "Divorce, restitution & BNSS 144 / DV Act petitions carry nominal fixed fees rather than ad-valorem fees. Legal Aid waives fees for eligible women.",
            )
        }

        if (suitType == CourtFeeSuitType.PARTITION) {
            val fee = when (state) {
                CourtFeeState.WEST_BENGAL -> 100L
                CourtFeeState.MAHARASHTRA -> 200L
                CourtFeeState.KARNATAKA -> 200L
                CourtFeeState.TAMIL_NADU -> 100L
                else -> 150L
            }
            slabs.add(CourtFeeSlabLine("Fixed Fee (Plaintiff in Joint Possession)", fee))
            return CourtFeeResult(
                state = state,
                suitType = suitType,
                valuation = v,
                estimatedFee = fee,
                lokAdalatRefund = fee,
                forumSuggestion = civilForumForValuation(v),
                slabs = slabs,
                note = "When plaintiff is in joint possession, fixed court fee applies. If excluded from possession, ad-valorem fee is calculated on plaintiff's share value.",
            )
        }

        if (suitType == CourtFeeSuitType.PROBATE_SUCCESSION) {
            val rawFee = when (state) {
                CourtFeeState.WEST_BENGAL -> computeWbProbate(v, slabs)
                CourtFeeState.MAHARASHTRA -> computeProgressive(
                    v,
                    listOf(
                        50_000L to 0.02,
                        2_50_000L to 0.04,
                        Long.MAX_VALUE to 0.075,
                    ),
                    slabs,
                ).coerceAtMost(75_000L)
                else -> {
                    val rate = if (v <= 10_000L) 0.02 else 0.03
                    val amt = (v * rate).roundToLong()
                    slabs.add(CourtFeeSlabLine("Succession / Probate Estate Duty (${rate * 100}%)", amt))
                    amt
                }
            }
            return CourtFeeResult(
                state = state,
                suitType = suitType,
                valuation = v,
                estimatedFee = rawFee,
                lokAdalatRefund = 0L,
                forumSuggestion = "District Judge / High Court (Testamentary / Probate)",
                slabs = slabs,
                note = "Estate duty / probate fee is generally paid on the net market value of the estate/debt/securities claimed; verify state caps (e.g. Maharashtra ₹75,000 cap).",
            )
        }

        // 3. Standard Ad-Valorem Civil Suits & Appeals
        val effectiveVal = if (suitType == CourtFeeSuitType.DECLARATION_INJ) v else v
        val computed = when (state) {
            CourtFeeState.WEST_BENGAL -> computeWestBengalAdValorem(effectiveVal, slabs)
            CourtFeeState.TAMIL_NADU -> {
                val f = (effectiveVal * 0.03).roundToLong()
                slabs.add(CourtFeeSlabLine("Flat 3% Ad-Valorem (TN 2017 Amendment)", f))
                f
            }
            CourtFeeState.MAHARASHTRA -> computeProgressive(
                effectiveVal,
                listOf(
                    1_000L to 0.075,
                    4_000L to 0.06,
                    15_000L to 0.05,
                    30_000L to 0.04,
                    50_000L to 0.03,
                    Long.MAX_VALUE to 0.015,
                ),
                slabs,
            )
            CourtFeeState.DELHI -> computeProgressive(
                effectiveVal,
                listOf(
                    1_000L to 0.075,
                    4_000L to 0.05,
                    15_000L to 0.04,
                    30_000L to 0.035,
                    Long.MAX_VALUE to 0.01,
                ),
                slabs,
            )
            CourtFeeState.UTTAR_PRADESH -> computeProgressive(
                effectiveVal,
                listOf(
                    1_000L to 0.075,
                    4_000L to 0.06,
                    15_000L to 0.05,
                    30_000L to 0.04,
                    Long.MAX_VALUE to 0.025,
                ),
                slabs,
            )
            CourtFeeState.KARNATAKA -> computeProgressive(
                effectiveVal,
                listOf(
                    10_000L to 0.025,
                    40_000L to 0.05,
                    50_000L to 0.0667,
                    4_00_000L to 0.06,
                    5_00_000L to 0.05,
                    Long.MAX_VALUE to 0.025,
                ),
                slabs,
            )
            CourtFeeState.GUJARAT -> computeProgressive(
                effectiveVal,
                listOf(
                    5_000L to 0.06,
                    20_000L to 0.045,
                    75_000L to 0.03,
                    Long.MAX_VALUE to 0.015,
                ),
                slabs,
            )
            CourtFeeState.RAJASTHAN -> computeProgressive(
                effectiveVal,
                listOf(
                    5_000L to 0.075,
                    20_000L to 0.05,
                    75_000L to 0.035,
                    Long.MAX_VALUE to 0.02,
                ),
                slabs,
            )
            CourtFeeState.BIHAR -> computeProgressive(
                effectiveVal,
                listOf(
                    5_000L to 0.075,
                    20_000L to 0.055,
                    75_000L to 0.04,
                    Long.MAX_VALUE to 0.02,
                ),
                slabs,
            )
            CourtFeeState.KERALA -> computeProgressive(
                effectiveVal,
                listOf(
                    15_000L to 0.04,
                    85_000L to 0.075,
                    9_00_000L to 0.10,
                    Long.MAX_VALUE to 0.08,
                ),
                slabs,
            )
            CourtFeeState.CENTRAL_1870 -> computeProgressive(
                effectiveVal,
                listOf(
                    1_000L to 0.075,
                    4_000L to 0.05,
                    15_000L to 0.04,
                    30_000L to 0.03,
                    Long.MAX_VALUE to 0.015,
                ),
                slabs,
            )
        }

        val capped = state.maxAdValoremCap?.let { cap ->
            if (computed > cap) {
                slabs.add(CourtFeeSlabLine("State Statutory Cap Applied (Max ₹$cap)", cap - computed))
                cap
            } else {
                computed
            }
        } ?: computed

        val finalFee = capped.coerceAtLeast(if (v > 0L) 10L else 0L)

        return CourtFeeResult(
            state = state,
            suitType = suitType,
            valuation = v,
            estimatedFee = finalFee,
            lokAdalatRefund = finalFee, // 100% refundable under Sec. 16 CF Act / Sec. 89 CPC
            forumSuggestion = civilForumForValuation(v),
            slabs = slabs,
            note = "${state.rateNote} Under Section 16 of the Court-fees Act, 1870 (Sec. 89 CPC / Lok Adalat / Mediation settlement), 100% of court fee is refundable. Verify exact stamp at local filing registry / SHCIL e-Court Fee portal.",
        )
    }

    private fun computeWestBengalAdValorem(v: Long, slabs: MutableList<CourtFeeSlabLine>): Long {
        if (v <= 0L) return 0L
        var remaining = v
        var total = 0L

        // WB Court-fees Act, 1970 indicative progressive slabs
        val tiers = listOf(
            Triple("First ₹1,000 (7.5%)", 1_000L, 0.075),
            Triple("Next ₹9,000 (up to ₹10K — 6.0%)", 9_000L, 0.06),
            Triple("Next ₹40,000 (up to ₹50K — 5.0%)", 40_000L, 0.05),
            Triple("Next ₹50,000 (up to ₹1L — 3.0%)", 50_000L, 0.03),
            Triple("Next ₹4,00,000 (up to ₹5L — 2.0%)", 4_00_000L, 0.02),
            Triple("Above ₹5,00,000 (1.25%)", Long.MAX_VALUE, 0.0125),
        )
        for ((label, band, rate) in tiers) {
            if (remaining <= 0L) break
            val slice = min(remaining, band)
            val amt = ceil(slice * rate).toLong()
            slabs.add(CourtFeeSlabLine(label, amt))
            total += amt
            remaining -= slice
        }
        return total
    }

    private fun computeWbProbate(v: Long, slabs: MutableList<CourtFeeSlabLine>): Long {
        if (v <= 0L) return 0L
        return computeProgressive(
            v,
            listOf(
                50_000L to 0.02,
                2_00_000L to 0.03,
                Long.MAX_VALUE to 0.04,
            ),
            slabs,
        )
    }

    private fun computeProgressive(
        v: Long,
        tiers: List<Pair<Long, Double>>,
        slabs: MutableList<CourtFeeSlabLine>,
    ): Long {
        if (v <= 0L) return 0L
        var remaining = v
        var total = 0L
        var start = 0L
        for ((band, rate) in tiers) {
            if (remaining <= 0L) break
            val slice = min(remaining, band)
            val amt = (slice * rate).roundToLong()
            val endText = if (band == Long.MAX_VALUE) "Above ₹${formatInr(start)}" else "₹${formatInr(start)}–₹${formatInr(start + slice)}"
            val pctText = "${"%.2f".format(rate * 100)}%"
            slabs.add(CourtFeeSlabLine("$endText ($pctText)", amt))
            total += amt
            remaining -= slice
            start += slice
        }
        return total
    }

    private fun civilForumForValuation(v: Long): String = when {
        v <= 60_000L -> "Civil Judge (Junior Division) — confirm state pecuniary limit"
        v <= 5_00_000L -> "Civil Judge (Junior / Senior Division) — state-specific limit"
        v <= 10_00_000L -> "Civil Judge (Senior Division) / Commercial Division"
        v <= 2_00_00_000L -> "District Judge / Commercial Court / HC Original Side (select states)"
        else -> "High Court Original Side (where applicable) / District Judge / Commercial Court"
    }

    fun formatInr(amount: Long): String {
        val s = kotlin.math.abs(amount).toString()
        if (s.length <= 3) return if (amount < 0) "-$s" else s
        val last3 = s.takeLast(3)
        var rest = s.dropLast(3)
        val chunks = mutableListOf<String>()
        while (rest.length > 2) {
            chunks.add(0, rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        if (rest.isNotEmpty()) chunks.add(0, rest)
        val formatted = chunks.joinToString(",") + "," + last3
        return if (amount < 0) "-$formatted" else formatted
    }

    val fixedSchedule: List<FixedCourtFeeScheduleItem> = listOf(
        FixedCourtFeeScheduleItem("fix_vak", LocalizedText("Vakalatnama / Memo of Appearance", "ওকালতনামা / হাজিরা মেমো", "वकालतनामा / उपस्थिति ज्ञापन"), "Common Filing", "Sch. II Art. 10", "₹10 – ₹50", "Plus Advocate Welfare Fund Stamp (state-specific ₹10–₹100)."),
        FixedCourtFeeScheduleItem("fix_aff", LocalizedText("Affidavit (Court / Notary)", "হলফনামা (আদালত / নোটারি)", "शपथपत्र (न्यायालय / नोटरी)"), "Common Filing", "Sch. II / Stamp Act", "₹10 – ₹100", "Court affidavit stamp ₹10–₹20; Notary non-judicial stamp paper ₹10–₹100."),
        FixedCourtFeeScheduleItem("fix_inj", LocalizedText("Temporary Injunction Petition", "অন্তর্বর্তী নিষেধাজ্ঞা আবেদন", "अस्थायी निषेधाज्ञा आवेदन"), "Civil Misc.", "Order XXXIX CPC", "₹10 – ₹100", "Fixed petition fee separate from main suit ad-valorem fee."),
        FixedCourtFeeScheduleItem("fix_caveat", LocalizedText("Caveat Petition (Sec. 148A CPC)", "ক্যাভিয়েট পিটিশন (১৪৮A CPC)", "कैविएट याचिका (148A CPC)"), "Civil Misc.", "Sec. 148A CPC", "₹10 – ₹500", "District Court nominal fee; High Court ₹100–₹500 depending on rules."),
        FixedCourtFeeScheduleItem("fix_cert", LocalizedText("Certified Copy Application", "সার্টিফায়েড কপি আবেদন", "प्रमाणित प्रति आवेदन"), "Registry", "Court Rules", "₹10 – ₹50 + Folio", "Additional per-page folio/xerox copying charges payable."),
        FixedCourtFeeScheduleItem("fix_bail", LocalizedText("Bail / Anticipatory Bail Petition", "জামিন / আগাম জামিন আবেদন", "ज़मानत / अग्रिम ज़मानत"), "Criminal", "BNSS 480/482/483", "₹10 – ₹50", "Nominal court stamp + Vakalatnama & welfare stamp."),
        FixedCourtFeeScheduleItem("fix_rev", LocalizedText("Criminal Revision / Quashing (528)", "ফৌজদারি রিভিশন / বাতিল", "आपराधिक पुनरीक्षण / 528"), "Criminal HC", "BNSS 438 / 528", "₹20 – ₹500", "High Court filing fee varies slightly by state rules."),
        FixedCourtFeeScheduleItem("fix_writ", LocalizedText("High Court Writ Petition (Art. 226)", "হাইকোর্ট রিট পিটিশন (২২৬)", "उच्च न्यायालय रिट (226)"), "Constitutional", "Art. 226 Constitution", "₹100 – ₹1,000", "e.g., WB/Calcutta HC ~₹100–₹500; Delhi HC ~₹500; verify per respondent."),
        FixedCourtFeeScheduleItem("fix_slp", LocalizedText("Supreme Court SLP (Civil / Criminal)", "সুপ্রিম কোর্ট SLP (সিভিল/ক্রিমিনাল)", "सर्वोच्च न्यायालय SLP"), "Supreme Court", "SC Rules 2013 Sch. III", "₹1,500 – ₹5,000", "Criminal SLP often exempt or nominal; Civil SLP starts ₹1,500–₹5,000."),
        FixedCourtFeeScheduleItem("fix_mat", LocalizedText("Divorce / Mutual Consent Petition", "বিবাহবিচ্ছেদ / আপস বিচ্ছেদ", "तलाक / आपसी सहमति याचिका"), "Family Court", "HMA 1955 / SMA 1954", "₹30 – ₹200", "Fixed Sch. II fee across Family Courts."),
        FixedCourtFeeScheduleItem("fix_rev_pet", LocalizedText("Review Petition (Civil / Writ)", "রিভিউ পিটিশন", "पुनर्विलोकन याचिका"), "Appeal / Misc", "Order XLVII CPC", "50% of Original Fee", "Filed within 30 days = half fee; after 30 days = full fee (Sch. I Art. 4–5)."),
        FixedCourtFeeScheduleItem("fix_exec", LocalizedText("Execution Petition (Order XXI)", "ডিক্রি জারি আবেদন (অর্ডার ২১)", "डिक्री निष्पादन आवेदन (21)"), "Civil Misc.", "Order XXI CPC", "₹10 – ₹250", "Fixed petition stamp; process/bailiff/sale costs separate."),
        FixedCourtFeeScheduleItem("fix_rti", LocalizedText("RTI Application (Sec. 6(1))", "তথ্য জানার আবেদন (RTI)", "सूचना का अधिकार (RTI)"), "Administrative", "RTI Rules 2012", "₹10 (BPL: Free)", "Central Govt. ₹10 IPO/online; ₹2 per A4 copy page."),
        FixedCourtFeeScheduleItem("fix_proc", LocalizedText("Summons / Process Fee (Talbana)", "সমন / প্রসেস ফি (তালবানা)", "समन / तलबाना शुल्क"), "Registry", "Court Rules", "₹10 – ₹100 / party", "Plus registered AD / speed post charges per defendant/respondent."),
    )
}
