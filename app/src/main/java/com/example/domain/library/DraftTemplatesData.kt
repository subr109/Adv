package com.example.domain.library

import com.example.core.i18n.AppLanguage

/**
 * Editable court-ready Vakalatnama (10 case types) & Notary Affidavit/Deed (12 draft types)
 * templates for AdvocateDesk. All dates default to dd/MM/yyyy format.
 */
object DraftTemplatesData {

    private fun f(map: Map<DraftFieldKey, String>, key: DraftFieldKey, fallback: String): String =
        map[key]?.trim()?.takeIf { it.isNotBlank() } ?: fallback

    private fun commonVakalatFields(defaultCourt: String, caseHint: String): List<DraftFieldSpec> = listOf(
        DraftFieldSpec(DraftFieldKey.COURT_NAME, "Court Name", defaultCourt),
        DraftFieldSpec(DraftFieldKey.CASE_TYPE_NO, "Case Type & Number", caseHint),
        DraftFieldSpec(DraftFieldKey.CASE_YEAR, "Case Year", "2026"),
        DraftFieldSpec(DraftFieldKey.FIRST_PARTY, "Petitioner / Plaintiff / Complainant", "Enter First Party Name"),
        DraftFieldSpec(DraftFieldKey.SECOND_PARTY, "Respondent / Defendant / Accused", "State / Opposite Party"),
        DraftFieldSpec(DraftFieldKey.CLIENT_NAME, "Client / Executant Full Name", "Enter Client Name"),
        DraftFieldSpec(DraftFieldKey.CLIENT_RELATION, "S/o, D/o, W/o", "Father / Spouse Name"),
        DraftFieldSpec(DraftFieldKey.CLIENT_ADDRESS, "Client Address", "Full Postal Address", multiline = true),
        DraftFieldSpec(DraftFieldKey.ADVOCATE_NAME, "Advocate Full Name", "Advocate Name"),
        DraftFieldSpec(DraftFieldKey.BAR_ENROLLMENT, "Bar Council Enrollment No.", "e.g. WB/1234/2018"),
        DraftFieldSpec(DraftFieldKey.CHAMBER_NAME, "Chamber / Phone", "Chamber Address & Mobile"),
        DraftFieldSpec(DraftFieldKey.DATE_DMY, "Date (dd/MM/yyyy)", "24/12/2026"),
        DraftFieldSpec(DraftFieldKey.PLACE, "Place", "Kolkata / District"),
    )

    private fun renderVakalatnama(
        headingEn: String,
        headingBn: String,
        headingHi: String,
        matterLine: String,
        m: Map<DraftFieldKey, String>,
        lang: AppLanguage,
    ): String {
        val court = f(m, DraftFieldKey.COURT_NAME, "[COURT NAME]")
        val caseNo = f(m, DraftFieldKey.CASE_TYPE_NO, "[CASE NO.]")
        val year = f(m, DraftFieldKey.CASE_YEAR, "2026")
        val p1 = f(m, DraftFieldKey.FIRST_PARTY, "[PETITIONER / PLAINTIFF]")
        val p2 = f(m, DraftFieldKey.SECOND_PARTY, "[RESPONDENT / ACCUSED]")
        val client = f(m, DraftFieldKey.CLIENT_NAME, "[CLIENT NAME]")
        val rel = f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")
        val addr = f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")
        val adv = f(m, DraftFieldKey.ADVOCATE_NAME, "[ADVOCATE NAME]")
        val bar = f(m, DraftFieldKey.BAR_ENROLLMENT, "[BAR ENROLLMENT NO.]")
        val chamber = f(m, DraftFieldKey.CHAMBER_NAME, "[CHAMBER / PHONE]")
        val date = f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")
        val place = f(m, DraftFieldKey.PLACE, "[PLACE]")

        return when (lang) {
            AppLanguage.BANGLA -> """
$headingBn ($headingEn)

আদালত: $court
মামলা নং: $caseNo / $year

পক্ষগণ:
$p1
বনাম
$p2

বিষয়: $matterLine

আমি/আমরা, $client, পিতা/স্বামী/মাতা: $rel, ঠিকানা: $addr, এতদ্বারা বিজ্ঞ আইনজীবী শ্রী/শ্রীমতী $adv (বার এনরোলমেন্ট নং: $bar, চেম্বার: $chamber)-কে উপরিউক্ত মামলায় আমার/আমাদের পক্ষে উপস্থিত হতে, আবেদন/জবাব/সওয়াল দাখিল করতে, সাক্ষ্য গ্রহণ ও জেরা করতে, প্রয়োজনীয় নথি তুলতে/জমা দিতে, আপিল/রিভিশন বা আপস প্রক্রিয়ায় প্রতিনিধিত্ব করতে নিযুক্ত ও ক্ষমতাপ্রদান করিলাম।

উক্ত আইনজীবী কর্তৃক সৎবিশ্বাসে কৃত সকল বৈধ কার্য আমার/আমাদের নিজের কৃত কার্য বলিয়া গণ্য ও বাধ্যতামূলক থাকিবে।

তারিখ: $date
স্থান: $place

নিয়োগকারীর স্বাক্ষর: ______________________
($client)

গৃহীত (ACCEPTED):
আইনজীবীর স্বাক্ষর ও সীল: ______________________
$adv | Enrol. No.: $bar
            """.trimIndent()

            AppLanguage.HINDI -> """
$headingHi ($headingEn)

न्यायालय: $court
वाद संख्या: $caseNo / $year

पक्षकार:
$p1
बनाम
$p2

प्रकरण: $matterLine

मैं/हम, $client, पुत्र/पुत्री/पत्नी: $rel, निवासी: $addr, एतद्द्वारा अधिवक्ता श्री/श्रीमती $adv (बार पंजीयन सं.: $bar, चैंबर: $chamber) को उपरोक्त वाद में अपनी ओर से उपस्थित होने, आवेदन/जवाब/याचिका प्रस्तुत करने, बहस, जिरह, दस्तावेज दाखिल व प्राप्त करने तथा समस्त आवश्यक विधिक कार्यवाही करने हेतु नियुक्त व अधिकृत करता/करती हूं।

उक्त अधिवक्ता द्वारा सद्भावपूर्वक किए गए समस्त वैध कार्य मेरे/हमारे द्वारा किए गए माने जाएंगे एवं मुझ पर/हम पर बाध्यकारी होंगे।

दिनांक: $date
स्थान: $place

मुवक्किल के हस्ताक्षर: ______________________
($client)

स्वीकृत (ACCEPTED):
अधिवक्ता के हस्ताक्षर व मोहर: ______________________
$adv | Enrol. No.: $bar
            """.trimIndent()

            AppLanguage.ENGLISH -> """
VAKALATNAMA — $headingEn

IN THE COURT OF: $court
CASE NO.: $caseNo of $year

$p1
                                        ... Petitioner / Plaintiff / Complainant
                    VERSUS
$p2
                                        ... Respondent / Defendant / Accused

MATTER: $matterLine

KNOW ALL TO WHOM THESE PRESENTS SHALL COME that I/We, $client, S/o, D/o, W/o $rel, residing at $addr, do hereby appoint and retain Sri/Smt. $adv, Advocate (Bar Council Enrollment No. $bar; Chamber: $chamber), to act, appear, and plead for me/us in the above-mentioned suit/case/proceeding.

I/We authorize the said Advocate to file and withdraw plaints, petitions, written statements, affidavits, replies, appeals, revisions, reviews, and execution applications; to produce and receive documents and certified copies; to examine and cross-examine witnesses; to argue, compromise, or refer the matter to Lok Adalat/Mediation where expressly instructed; to engage any other counsel if necessary; and to do all other lawful acts necessary for the proper conduct of the case.

All acts lawfully done by the said Advocate in good faith shall be binding upon me/us as if done personally.

IN WITNESS WHEREOF I/We have set my/our hand(s) this $date at $place.

Signature of Client / Executant: ______________________
($client)

ACCEPTED:
Signature & Seal of Advocate: ______________________
$adv
Bar Enrollment No.: $bar
Chamber: $chamber
            """.trimIndent()
        }
    }

    val vakalatnamaTemplates: List<DraftTemplate> = listOf(
        DraftTemplate(
            id = "vak_civil",
            category = DraftCategory.VAKALATNAMA,
            courtTag = "Civil Court",
            title = LocalizedText("Civil / Title Suit Vakalatnama", "দেওয়ানি / টাইটেল স্যুট ওকালতনামা", "दीवानी / टाइटल सूट वकालतनामा"),
            subtitle = LocalizedText("TS, Money Suit, Partition, Injunction, Specific Performance", "TS, মানি স্যুট, বাটোয়ারা, ইনজাংশন", "TS, धन वाद, बंटवारा, निषेधाज्ञा"),
            fields = commonVakalatFields("Learned Civil Judge (Jr./Sr. Div.)", "T.S. No."),
            renderBody = { m, lang -> renderVakalatnama("CIVIL / TITLE SUIT", "দেওয়ানি / টাইটেল স্যুট ওকালতনামা", "दीवानी / टाइटल सूट वकालतनामा", "Civil Suit / Title Suit / Partition / Injunction Proceeding", m, lang) },
        ),
        DraftTemplate(
            id = "vak_criminal",
            category = DraftCategory.VAKALATNAMA,
            courtTag = "Criminal Court",
            title = LocalizedText("Criminal Case (GR / CR / ST) Vakalatnama", "ফৌজদারি মামলা (GR/CR/ST) ওকালতনামা", "फौजदारी वाद (GR/CR/ST) वकालतनामा"),
            subtitle = LocalizedText("ACJM, CJM, JMFC, Sessions Trial (BNS / BNSS)", "ACJM, CJM, JMFC, সেশনস ট্রায়াল", "ACJM, CJM, JMFC, सत्र विचारण"),
            fields = commonVakalatFields("Learned A.C.J.M. / Sessions Judge", "G.R. / C.R. Case No."),
            renderBody = { m, lang -> renderVakalatnama("CRIMINAL PROCEEDING", "ফৌজদারি মামলা ওকালতনামা", "आपराधिक वाद वकालतनामा", "Criminal Case / Trial / Defence / Complainant Representation (BNS / BNSS / IPC / CrPC)", m, lang) },
        ),
        DraftTemplate(
            id = "vak_bail",
            category = DraftCategory.VAKALATNAMA,
            courtTag = "Bail / Sessions",
            title = LocalizedText("Bail / Anticipatory Bail Vakalatnama", "জামিন / আগাম জামিন ওকালতনামা", "ज़मानत / अग्रिम ज़मानत वकालतनामा"),
            subtitle = LocalizedText("BNSS 480 / 482 / 483 (CrPC 437 / 438 / 439)", "নিয়মিত ও আগাম জামিন আবেদন", "नियमित व अग्रिम जमानत याचिका"),
            fields = commonVakalatFields("Learned District & Sessions Judge", "CRM (Bail/A) No."),
            renderBody = { m, lang -> renderVakalatnama("BAIL / ANTICIPATORY BAIL", "জামিন / আগাম জামিন ওকালতনামা", "ज़मानत / अग्रिम ज़मानत वकालतनामा", "Regular / Anticipatory Bail Petition under BNSS Sec. 480/482/483 (CrPC 437/438/439)", m, lang) },
        ),
        DraftTemplate(
            id = "vak_hc_writ",
            category = DraftCategory.VAKALATNAMA,
            courtTag = "High Court",
            title = LocalizedText("High Court Writ / Appeal Vakalatnama", "হাইকোর্ট রিট / আপিল ওকালতনামা", "उच्च न्यायालय रिट / अपील वकालतनामा"),
            subtitle = LocalizedText("Art. 226 / 227, WPA, CRR, FMA, SA", "অনুচ্ছেদ ২২৬/২২৭, WPA, CRR, আপিল", "अनुच्छेद 226/227, रिट व अपील"),
            fields = commonVakalatFields("Hon'ble High Court at Calcutta", "W.P.A. / C.R.R. No."),
            renderBody = { m, lang -> renderVakalatnama("HIGH COURT WRIT / APPEAL", "হাইকোর্ট রিট / আপিল ওকালতনামা", "उच्च न्यायालय रिट / अपील वकालतनामा", "Writ Petition / Criminal Revision / Appeal before Hon'ble High Court", m, lang) },
        ),
        DraftTemplate(
            id = "vak_family",
            category = DraftCategory.VAKALATNAMA,
            courtTag = "Family Court",
            title = LocalizedText("Family / Divorce / Maintenance Vakalatnama", "পারিবারিক / বিবাহবিচ্ছেদ / খোরপোশ ওকালতনামা", "पारिवारिक / तलाक / भरण-पोषण वकालतनामा"),
            subtitle = LocalizedText("Mat Suit, HMA 13B, BNSS 144 (CrPC 125), DV Act", "MAT স্যুট, ১৩B, ১২৫/১৪৪, DV", "MAT सूट, 13B, 125/144, घरेलू हिंसा"),
            fields = commonVakalatFields("Learned Principal Judge, Family Court", "MAT / Misc Case No."),
            renderBody = { m, lang -> renderVakalatnama("FAMILY / MATRIMONIAL CASE", "পারিবারিক মামলা ওকালতনামা", "पारिवारिक वाद वकालतनामा", "Matrimonial Suit / Mutual Divorce / Maintenance (BNSS 144) / Domestic Violence Act", m, lang) },
        ),
        DraftTemplate(
            id = "vak_ni138",
            category = DraftCategory.VAKALATNAMA,
            courtTag = "NI Act 138",
            title = LocalizedText("Cheque Bounce (NI Act 138) Vakalatnama", "চেক বাউন্স (NI Act ১৩৮) ওকালতনামা", "चेक बाउंस (NI Act 138) वकालतनामा"),
            subtitle = LocalizedText("Complaint Case u/s 138 / 142 NI Act", "চেক বাউন্স অভিযোগ / আসামি পক্ষ", "धारा 138 चेक बाउंस परिवाद"),
            fields = commonVakalatFields("Learned Judicial Magistrate / Metropolitan Magistrate", "CS / Complaint No."),
            renderBody = { m, lang -> renderVakalatnama("NI ACT SEC. 138 PROCEEDING", "চেক বাউন্স ওকালতনামা", "चेक बाउंस वकालतनामा", "Complaint / Defence Proceeding under Section 138 of the Negotiable Instruments Act, 1881", m, lang) },
        ),
        DraftTemplate(
            id = "vak_consumer",
            category = DraftCategory.VAKALATNAMA,
            courtTag = "Consumer Forum",
            title = LocalizedText("Consumer Commission Vakalatnama", "ক্রেতা সুরক্ষা কমিশন ওকালতনামা", "उपभोक्ता आयोग वकालतनामा"),
            subtitle = LocalizedText("DCDRC / SCDRC / NCDRC (CPA 2019)", "জেলা / রাজ্য / জাতীয় ক্রেতা কমিশন", "जिला / राज्य / राष्ट्रीय आयोग"),
            fields = commonVakalatFields("Hon'ble District Consumer Disputes Redressal Commission", "CC No."),
            renderBody = { m, lang -> renderVakalatnama("CONSUMER COMMISSION CASE", "ক্রেতা সুরক্ষা ওকালতনামা", "उपभोक्ता आयोग वकालतनामा", "Consumer Complaint / Appeal under Consumer Protection Act, 2019", m, lang) },
        ),
        DraftTemplate(
            id = "vak_mact",
            category = DraftCategory.VAKALATNAMA,
            courtTag = "MACT Tribunal",
            title = LocalizedText("Motor Accident Claim (MACT) Vakalatnama", "মোটর দুর্ঘটনা দাবি (MACT) ওকালতনামা", "मोटर दुर्घटना दावा (MACT) वकालतनामा"),
            subtitle = LocalizedText("Motor Vehicles Act 1988 Compensation Claim", "দুর্ঘটনা ক্ষতিপূরণ ট্রাইব্যুনাল", "मोटर दुर्घटना मुआवजा दावा"),
            fields = commonVakalatFields("Learned Motor Accident Claims Tribunal", "MACC No."),
            renderBody = { m, lang -> renderVakalatnama("MACT COMPENSATION CLAIM", "MACT ওকালতনামা", "MACT दावा वकालतनामा", "Motor Accident Claim Case under the Motor Vehicles Act, 1988", m, lang) },
        ),
        DraftTemplate(
            id = "vak_revenue",
            category = DraftCategory.VAKALATNAMA,
            courtTag = "Revenue / Land",
            title = LocalizedText("Revenue / Land / Mutation Vakalatnama", "রাজস্ব / জমি / মিউটেশন ওকালতনামা", "राजस्व / भूमि / नामांतरण वकालतनामा"),
            subtitle = LocalizedText("BL&LRO, DL&LRO, SDM, WBLRTT, Revenue Court", "BL&LRO, DL&LRO, SDM, ট্রাইব্যুনাল", "तहसील, SDM, राजस्व न्यायालय"),
            fields = commonVakalatFields("Learned B.L.&L.R.O. / D.L.&L.R.O. / S.D.M.", "Misc / Mutation Case No."),
            renderBody = { m, lang -> renderVakalatnama("REVENUE / MUTATION PROCEEDING", "রাজস্ব ও মিউটেশন ওকালতনামা", "राजस्व / नामांतरण वकालतनामा", "Land Record / Mutation / Conversion / Pre-emption / Appeal Proceeding", m, lang) },
        ),
        DraftTemplate(
            id = "vak_arbitration",
            category = DraftCategory.VAKALATNAMA,
            courtTag = "Arbitration",
            title = LocalizedText("Arbitration & Commercial Tribunal Vakalatnama", "সালিসি ও বাণিজ্যিক ট্রাইব্যুনাল ওকালতনামা", "मध्यस्थता एवं वाणिज्यिक अधिकरण वकालतनामा"),
            subtitle = LocalizedText("Arbitration Act 1996, DRT, NCLT, Commercial Court", "সালিসি, DRT, NCLT, বাণিজ্যিক আদালত", "मध्यस्थता, DRT, NCLT, वाणिज्यिक न्यायालय"),
            fields = commonVakalatFields("Hon'ble Sole Arbitrator / Commercial Court / DRT", "Arb. / O.A. Case No."),
            renderBody = { m, lang -> renderVakalatnama("ARBITRATION / COMMERCIAL TRIBUNAL", "সালিসি / ট্রাইব্যুনাল ওকালতনামা", "मध्यस्थता / अधिकरण वकालतनामा", "Arbitration / Commercial Suit / DRT / Tribunal Proceeding", m, lang) },
        ),
    )

    private fun commonAffidavitFields(): List<DraftFieldSpec> = listOf(
        DraftFieldSpec(DraftFieldKey.CLIENT_NAME, "Deponent Full Name", "Full Name"),
        DraftFieldSpec(DraftFieldKey.CLIENT_RELATION, "S/o, D/o, W/o", "Father / Spouse Name"),
        DraftFieldSpec(DraftFieldKey.CLIENT_AGE, "Age (Years)", "35"),
        DraftFieldSpec(DraftFieldKey.CLIENT_ADDRESS, "Full Address", "Village/Road, PO, PS, District, PIN", multiline = true),
        DraftFieldSpec(DraftFieldKey.DATE_DMY, "Date (dd/MM/yyyy)", "24/12/2026"),
        DraftFieldSpec(DraftFieldKey.PLACE, "Place", "Kolkata / District"),
    )

    val notaryTemplates: List<DraftTemplate> = listOf(
        DraftTemplate(
            id = "not_name_change",
            category = DraftCategory.NOTARY,
            courtTag = "Affidavit",
            title = LocalizedText("Name Change / Same Person Affidavit", "নাম পরিবর্তন / একই ব্যক্তি হলফনামা", "नाम परिवर्तन / एक ही व्यक्ति शपथपत्र"),
            subtitle = LocalizedText("For spelling mismatch in Aadhaar, PAN, marksheet, passport", "নথিপত্রে নামের বানান ভুল বা পরিবর্তনের জন্য", "आधार, पैन, मार्कशीट में नाम सुधार हेतु"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.OLD_NAME, "Old / Incorrect Name", "Old Name as per document"),
                DraftFieldSpec(DraftFieldKey.NEW_NAME, "New / Correct Name", "Correct Full Name"),
                DraftFieldSpec(DraftFieldKey.EXTRA_DETAILS, "Documents Mentioned", "Aadhaar, PAN, Voter ID, Marksheet"),
            ),
            renderBody = { m, _ ->
                """
BEFORE THE NOTARY PUBLIC / EXECUTIVE MAGISTRATE AT ${f(m, DraftFieldKey.PLACE, "[PLACE]")}

AFFIDAVIT (NAME CHANGE / ONE AND THE SAME PERSON)

I, ${f(m, DraftFieldKey.CLIENT_NAME, "[NAME]")}, S/o, D/o, W/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")}, aged about ${f(m, DraftFieldKey.CLIENT_AGE, "[AGE]")} years, by faith __________, by occupation __________, residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}, do hereby solemnly affirm and declare on oath as follows:

1. That I am a permanent citizen of India and the deponent herein, fully competent to swear this affidavit.
2. That my name has been recorded as "${f(m, DraftFieldKey.OLD_NAME, "[OLD NAME]")}" in certain earlier records (${f(m, DraftFieldKey.EXTRA_DETAILS, "official documents")}), whereas my true and correct name is "${f(m, DraftFieldKey.NEW_NAME, "[NEW NAME]")}".
3. That both names "${f(m, DraftFieldKey.OLD_NAME, "[OLD NAME]")}" and "${f(m, DraftFieldKey.NEW_NAME, "[NEW NAME]")}" refer to one and the same person, i.e., myself.
4. That henceforth for all legal, official, and personal purposes, I shall be known as "${f(m, DraftFieldKey.NEW_NAME, "[NEW NAME]")}".
5. That the statements made above are true to the best of my knowledge and belief, and nothing material has been concealed therefrom.

VERIFICATION
Verified at ${f(m, DraftFieldKey.PLACE, "[PLACE]")} on this ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} that the contents of paragraphs 1 to 5 are true and correct.

Identified by me:                                       DEPONENT
Advocate: ___________________                           ___________________
                                                        (${f(m, DraftFieldKey.CLIENT_NAME, "[NAME]")})

Solemnly affirmed before me on ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")}.
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_lost_doc",
            category = DraftCategory.NOTARY,
            courtTag = "Affidavit",
            title = LocalizedText("Lost Document Affidavit", "নথিপত্র হারানোর হলফনামা", "दस्तावेज़ खोने का शपथपत्र"),
            subtitle = LocalizedText("Duplicate deed, marksheet, RC book, share certificate, ID", "দলিল, মার্কশিট, RC বা পরিচয়পত্র হারানো", "मार्कशीट, RC, डीड या पहचानपत्र खोने हेतु"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.DOCUMENT_NAME, "Lost Document Description", "Original Marksheet / RC / Deed No."),
                DraftFieldSpec(DraftFieldKey.EXTRA_DETAILS, "GD Entry / Police Station & Date", "PS Name, GDE No. & dd/MM/yyyy"),
            ),
            renderBody = { m, _ ->
                """
BEFORE THE NOTARY PUBLIC AT ${f(m, DraftFieldKey.PLACE, "[PLACE]")}

AFFIDAVIT FOR LOSS OF ORIGINAL DOCUMENT

I, ${f(m, DraftFieldKey.CLIENT_NAME, "[NAME]")}, S/o, D/o, W/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")}, aged about ${f(m, DraftFieldKey.CLIENT_AGE, "[AGE]")} years, residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}, do hereby solemnly affirm and state as under:

1. That I was the lawful holder and custodian of the original document: ${f(m, DraftFieldKey.DOCUMENT_NAME, "[DOCUMENT DETAILS]")}.
2. That the said original document has been misplaced/lost beyond recovery despite diligent search.
3. That I have lodged a General Diary / Lost Report vide ${f(m, DraftFieldKey.EXTRA_DETAILS, "[PS / GDE NO. / DATE]")}.
4. That the said document has NOT been pledged, mortgaged, sold, or transferred to any person, bank, or institution.
5. That I undertake to return the duplicate copy to the issuing authority immediately if the original document is ever traced.

Verified on ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} at ${f(m, DraftFieldKey.PLACE, "[PLACE]")}.

DEPONENT: ______________________ (${f(m, DraftFieldKey.CLIENT_NAME, "[NAME]")})
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_address",
            category = DraftCategory.NOTARY,
            courtTag = "Affidavit",
            title = LocalizedText("Address / Residence Proof Affidavit", "ঠিকানা ও বসবাসের হলফনামা", "निवास / पता प्रमाण शपथपत्र"),
            subtitle = LocalizedText("For bank KYC, passport, school admission, gas/electricity", "ব্যাংক, পাসপোর্ট, ভর্তি বা সরকারি কাজে", "बैंक, पासपोर्ट, प्रवेश हेतु"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.DURATION, "Residing Since (Years / Date)", "Last 5 years"),
            ),
            renderBody = { m, _ ->
                """
BEFORE THE NOTARY PUBLIC AT ${f(m, DraftFieldKey.PLACE, "[PLACE]")}

AFFIDAVIT OF ADDRESS / RESIDENCE

I, ${f(m, DraftFieldKey.CLIENT_NAME, "[NAME]")}, S/o, D/o, W/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")}, aged ${f(m, DraftFieldKey.CLIENT_AGE, "[AGE]")} years, do hereby solemnly affirm and declare:

1. That I have been ordinarily residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")} for the past ${f(m, DraftFieldKey.DURATION, "[DURATION]")}.
2. That the above address is my true and current residential address for all official correspondence.
3. That this affidavit is executed for submission before the concerned authority as proof of residence.

Date: ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} | Place: ${f(m, DraftFieldKey.PLACE, "[PLACE]")}
DEPONENT: ______________________
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_income",
            category = DraftCategory.NOTARY,
            courtTag = "Affidavit",
            title = LocalizedText("Annual Income Affidavit", "বার্ষিক আয়ের হলফনামা", "वार्षिक आय शपथपत्र"),
            subtitle = LocalizedText("Scholarship, court fee exemption, EWS, government scheme", "স্কলারশিপ, EWS বা সরকারি প্রকল্পের জন্য", "छात्रवृत्ति, EWS या सरकारी योजना हेतु"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.AMOUNT_OR_INCOME, "Total Annual Income (₹)", "₹ 1,20,000/-"),
                DraftFieldSpec(DraftFieldKey.EXTRA_DETAILS, "Source of Income", "Agriculture / Business / Salary"),
            ),
            renderBody = { m, _ ->
                """
BEFORE THE NOTARY PUBLIC AT ${f(m, DraftFieldKey.PLACE, "[PLACE]")}

AFFIDAVIT OF ANNUAL FAMILY INCOME

I, ${f(m, DraftFieldKey.CLIENT_NAME, "[NAME]")}, S/o, D/o, W/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")}, aged ${f(m, DraftFieldKey.CLIENT_AGE, "[AGE]")} years, residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}, solemnly declare:

1. That my total annual income from all sources (${f(m, DraftFieldKey.EXTRA_DETAILS, "occupation")}) is approximately ${f(m, DraftFieldKey.AMOUNT_OR_INCOME, "[AMOUNT]")}.
2. That I do not have any other undisclosed regular source of income.
3. That the particulars stated above are true and correct to my knowledge and belief.

Date: ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} | Place: ${f(m, DraftFieldKey.PLACE, "[PLACE]")}
DEPONENT: ______________________
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_dob",
            category = DraftCategory.NOTARY,
            courtTag = "Affidavit",
            title = LocalizedText("Date of Birth / Age Affidavit", "জন্মতারিখ / বয়সের হলফনামা", "जन्मतिथि / आयु शपथपत्र"),
            subtitle = LocalizedText("Birth certificate delayed registration & school correction", "বিলম্বিত জন্মনিবন্ধন ও বয়সের প্রমাণে", "विलंबित जन्म पंजीयन एवं आयु प्रमाण"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.EXTRA_DETAILS, "Actual Date of Birth (dd/MM/yyyy) & Birthplace", "e.g. 15/08/2005 at Kolkata"),
            ),
            renderBody = { m, _ ->
                """
BEFORE THE NOTARY PUBLIC / EXECUTIVE MAGISTRATE AT ${f(m, DraftFieldKey.PLACE, "[PLACE]")}

AFFIDAVIT OF DATE OF BIRTH

I, ${f(m, DraftFieldKey.CLIENT_NAME, "[NAME]")}, S/o, D/o, W/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")}, aged ${f(m, DraftFieldKey.CLIENT_AGE, "[AGE]")} years, residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}, solemnly affirm:

1. That the true and correct date & place of birth is: ${f(m, DraftFieldKey.EXTRA_DETAILS, "[DD/MM/YYYY & PLACE]")}.
2. That this fact has not been previously suppressed or misrepresented in any judicial record.
3. That this affidavit is made for lawful registration/correction purposes.

Date: ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} | Place: ${f(m, DraftFieldKey.PLACE, "[PLACE]")}
DEPONENT: ______________________
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_marriage",
            category = DraftCategory.NOTARY,
            courtTag = "Affidavit",
            title = LocalizedText("Joint Marriage Affidavit", "যৌথ বিবাহ হলফনামা", "संयुक्त विवाह शपथपत्र"),
            subtitle = LocalizedText("Declaration of lawful marriage by spouses", "বিবাহ নিবন্ধন ও যৌথ ঘোষণার জন্য", "विवाह पंजीकरण हेतु पति-पत्नी घोषणा"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.SECOND_PARTY, "Spouse Full Name", "Spouse Full Name"),
                DraftFieldSpec(DraftFieldKey.EXTRA_DETAILS, "Marriage Date (dd/MM/yyyy) & Place", "dd/MM/yyyy at Temple/Hall/Address"),
            ),
            renderBody = { m, _ ->
                """
BEFORE THE NOTARY PUBLIC AT ${f(m, DraftFieldKey.PLACE, "[PLACE]")}

JOINT AFFIDAVIT OF MARRIAGE

We, (1) ${f(m, DraftFieldKey.CLIENT_NAME, "[SPOUSE 1]")} (S/o, D/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[PARENT]")}, aged ${f(m, DraftFieldKey.CLIENT_AGE, "[AGE]")}), and (2) ${f(m, DraftFieldKey.SECOND_PARTY, "[SPOUSE 2]")}, both residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}, solemnly affirm jointly:

1. That both deponents are adults of sound mind and freely consented to marry each other.
2. That our marriage was solemnized on & at: ${f(m, DraftFieldKey.EXTRA_DETAILS, "[DATE & PLACE]")}.
3. That neither party had a living spouse at the time of marriage and we are living together as legally wedded husband and wife.

Date: ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} | Place: ${f(m, DraftFieldKey.PLACE, "[PLACE]")}
DEPONENT 1: ___________________    DEPONENT 2: ___________________
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_gpa",
            category = DraftCategory.NOTARY,
            courtTag = "Power of Attorney",
            title = LocalizedText("General Power of Attorney (GPA)", "সাধারণ আমমোক্তারনামা (GPA)", "सामान्य मुख्तारनामा (GPA)"),
            subtitle = LocalizedText("Authorize trusted agent for property/banking/court acts", "সম্পত্তি, ব্যাংক বা আইনি কাজের ক্ষমতা অর্পণ", "संपत्ति, बैंक या विधिक कार्य हेतु अधिकारपत्र"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.SECOND_PARTY, "Attorney / Agent Name & Address", "Attorney Full Name & Address", multiline = true),
                DraftFieldSpec(DraftFieldKey.PROPERTY_DESC, "Schedule / Scope of Powers", "Description of Property / Matters", multiline = true),
            ),
            renderBody = { m, _ ->
                """
GENERAL POWER OF ATTORNEY

THIS DEED OF GENERAL POWER OF ATTORNEY is executed on ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} at ${f(m, DraftFieldKey.PLACE, "[PLACE]")} by:
PRINCIPAL: ${f(m, DraftFieldKey.CLIENT_NAME, "[PRINCIPAL]")}, S/o, D/o, W/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")}, aged ${f(m, DraftFieldKey.CLIENT_AGE, "[AGE]")} yrs, residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}.

IN FAVOUR OF ATTORNEY: ${f(m, DraftFieldKey.SECOND_PARTY, "[ATTORNEY NAME & ADDRESS]")}.

SCOPE / SCHEDULE: ${f(m, DraftFieldKey.PROPERTY_DESC, "[PROPERTY / MATTERS]")}.

The Principal hereby authorizes the said Attorney to manage, supervise, represent before offices/courts/tribunals, sign applications, collect rents/dues, pay taxes, and do all lawful acts concerning the above Schedule. (Note: Stamp duty & registration under Registration Act 1908 are mandatory for immovable property transfer authority.)

EXECUTANT (PRINCIPAL): ___________________     ATTORNEY: ___________________
Witness 1: ___________________                 Witness 2: ___________________
Notarized at ${f(m, DraftFieldKey.PLACE, "[PLACE]")} on ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")}.
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_spa",
            category = DraftCategory.NOTARY,
            courtTag = "Power of Attorney",
            title = LocalizedText("Special Power of Attorney (SPA)", "বিশেষ আমমোক্তারনামা (SPA)", "विशेष मुख्तारनामा (SPA)"),
            subtitle = LocalizedText("Single specific transaction, registration, or court appearance", "নির্দিষ্ট একটি কাজ বা মামলার জন্য ক্ষমতা অর্পণ", "एक विशेष कार्य/पंजीकरण हेतु"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.SECOND_PARTY, "Attorney Full Name", "Agent Name"),
                DraftFieldSpec(DraftFieldKey.EXTRA_DETAILS, "Specific Authorized Act", "Exact task / deed / case no.", multiline = true),
            ),
            renderBody = { m, _ ->
                """
SPECIAL POWER OF ATTORNEY

Executed on ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} at ${f(m, DraftFieldKey.PLACE, "[PLACE]")}.

I, ${f(m, DraftFieldKey.CLIENT_NAME, "[PRINCIPAL]")}, S/o, D/o, W/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")}, residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}, appoint ${f(m, DraftFieldKey.SECOND_PARTY, "[ATTORNEY]")} as my lawful Attorney solely for the specific purpose of:

${f(m, DraftFieldKey.EXTRA_DETAILS, "[DESCRIBE SPECIFIC ACT]")}

This Special Power of Attorney stands revoked automatically upon completion of the aforesaid specific act.

PRINCIPAL: ___________________     ATTORNEY: ___________________
Witness 1: ___________________     Witness 2: ___________________
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_rent",
            category = DraftCategory.NOTARY,
            courtTag = "Agreement",
            title = LocalizedText("Rent / Leave & Licence Agreement (11 Months)", "বাড়ি ভাড়ার চুক্তিপত্র (১১ মাস)", "किराया / लीव एंड लाइसेंस अनुबंध (11 माह)"),
            subtitle = LocalizedText("Residential or shop tenancy with deposit & notice clause", "বাসা বা দোকান ভাড়ার স্ট্যান্ডার্ড চুক্তি", "आवास या दुकान किराया अनुबंध"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.TENANT_NAME, "Tenant Full Name & Address", "Tenant Name & Permanent Address", multiline = true),
                DraftFieldSpec(DraftFieldKey.PROPERTY_DESC, "Rented Premises Description", "Flat/Room/Shop No. & Address", multiline = true),
                DraftFieldSpec(DraftFieldKey.MONTHLY_RENT, "Monthly Rent & Security Deposit", "e.g. ₹10,000/month | Deposit ₹30,000"),
                DraftFieldSpec(DraftFieldKey.DURATION, "Tenancy Period", "11 Months (w.e.f. dd/MM/yyyy)"),
            ),
            renderBody = { m, _ ->
                """
RESIDENTIAL / COMMERCIAL TENANCY AGREEMENT (11 MONTHS)

Made on ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} at ${f(m, DraftFieldKey.PLACE, "[PLACE]")}.

LANDLORD / OWNER: ${f(m, DraftFieldKey.CLIENT_NAME, "[LANDLORD]")}, S/o, D/o, W/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")}, residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}.

TENANT: ${f(m, DraftFieldKey.TENANT_NAME, "[TENANT]")}.

PREMISES: ${f(m, DraftFieldKey.PROPERTY_DESC, "[PREMISES]")}.

TERMS & CONDITIONS:
1. Period: ${f(m, DraftFieldKey.DURATION, "11 months")}.
2. Rent & Deposit: ${f(m, DraftFieldKey.MONTHLY_RENT, "[RENT & DEPOSIT]")}, payable on or before the 5th day of each English calendar month.
3. Utilities: Electricity and water charges borne by Tenant as per actual meter reading.
4. No Sub-letting: Tenant shall not sub-let or make structural alterations without written consent.
5. Termination: Either party may terminate by serving 1 month's prior written notice.
6. Refund: Refundable security deposit returned upon peaceful vacant possession less unpaid dues/damages.

LANDLORD: ___________________        TENANT: ___________________
Witness 1: ___________________       Witness 2: ___________________
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_legal_heir",
            category = DraftCategory.NOTARY,
            courtTag = "Affidavit",
            title = LocalizedText("Legal Heir / Family Member Affidavit", "ওয়ারিশান / বৈধ উত্তরাধিকারী হলফনামা", "वैध उत्तराधिकारी शपथपत्र"),
            subtitle = LocalizedText("For bank claim, pension, mutation & succession formalities", "ব্যাংক, পেনশন বা মিউটেশনের উত্তরাধিকার ঘোষণা", "बैंक दावा, पेंशन एवं नामांतरण हेतु"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.DECEASED_NAME, "Deceased Person Name & Date of Death", "Late Name (DOD: dd/MM/yyyy)"),
                DraftFieldSpec(DraftFieldKey.HEIRS_LIST, "All Legal Heirs (Name, Relation, Age)", "1. ... 2. ... 3. ...", multiline = true),
            ),
            renderBody = { m, _ ->
                """
BEFORE THE NOTARY PUBLIC AT ${f(m, DraftFieldKey.PLACE, "[PLACE]")}

AFFIDAVIT OF LEGAL HEIRS

I, ${f(m, DraftFieldKey.CLIENT_NAME, "[NAME]")}, S/o, D/o, W/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")}, aged ${f(m, DraftFieldKey.CLIENT_AGE, "[AGE]")} yrs, residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}, solemnly declare:

1. That ${f(m, DraftFieldKey.DECEASED_NAME, "[DECEASED NAME & DOD]")} expired leaving behind the following surviving legal heirs:
${f(m, DraftFieldKey.HEIRS_LIST, "[LIST OF LEGAL HEIRS]")}
2. That apart from the persons listed above, there are no other surviving legal heirs of the deceased.
3. That I execute this affidavit truthfully for official/bank/revenue purposes.

Date: ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} | Place: ${f(m, DraftFieldKey.PLACE, "[PLACE]")}
DEPONENT: ______________________
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_anti_ragging",
            category = DraftCategory.NOTARY,
            courtTag = "Affidavit",
            title = LocalizedText("Anti-Ragging / Gap Year Affidavit", "অ্যান্টি-র‍্যাগিং / গ্যাপ ইয়ার হলফনামা", "एंटी-रैगिंग / गैप ईयर शपथपत्र"),
            subtitle = LocalizedText("For college/university admission & hostel compliance", "কলেজ/বিশ্ববিদ্যালয় ভর্তির জন্য", "कॉलेज / विश्वविद्यालय प्रवेश हेतु"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.EXTRA_DETAILS, "College / Institution & Gap Period", "Institution Name & Academic Year"),
            ),
            renderBody = { m, _ ->
                """
BEFORE THE NOTARY PUBLIC AT ${f(m, DraftFieldKey.PLACE, "[PLACE]")}

STUDENT AFFIDAVIT (ANTI-RAGGING / GAP YEAR)

I, ${f(m, DraftFieldKey.CLIENT_NAME, "[STUDENT NAME]")}, S/o, D/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[PARENT]")}, aged ${f(m, DraftFieldKey.CLIENT_AGE, "[AGE]")} yrs, residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}, seeking admission in ${f(m, DraftFieldKey.EXTRA_DETAILS, "[INSTITUTION & PERIOD]")}, solemnly declare:

1. That I have neither engaged in nor abetted any act of ragging or unlawful activity and shall strictly abide by UGC Regulations.
2. That during any gap period stated above, I was not involved in any criminal offence or enrolled in any other regular course.
3. That the statements above are true to my knowledge and belief.

Date: ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} | Place: ${f(m, DraftFieldKey.PLACE, "[PLACE]")}
DEPONENT (STUDENT): ___________________     GUARDIAN: ___________________
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
        DraftTemplate(
            id = "not_indemnity",
            category = DraftCategory.NOTARY,
            courtTag = "Bond / Deed",
            title = LocalizedText("Indemnity Bond", "ক্ষতিপূরণ বন্ড (Indemnity Bond)", "क्षतिपूर्ति बंधपत्र (Indemnity Bond)"),
            subtitle = LocalizedText("For duplicate share/FD/certificate/bank settlement", "ব্যাংক, ডুপ্লিকেট সার্টিফিকেট বা ক্লেম সেটেলমেন্টে", "बैंक/डुप्लीकेट प्रमाणपत्र/दावे हेतु"),
            fields = commonAffidavitFields() + listOf(
                DraftFieldSpec(DraftFieldKey.SECOND_PARTY, "In Favour Of (Bank / Authority)", "Authority / Institution Name"),
                DraftFieldSpec(DraftFieldKey.AMOUNT_OR_INCOME, "Amount / Value Involved", "₹ Amount or Instrument Details"),
            ),
            renderBody = { m, _ ->
                """
INDEMNITY BOND

This Indemnity Bond is executed on ${f(m, DraftFieldKey.DATE_DMY, "[DD/MM/YYYY]")} at ${f(m, DraftFieldKey.PLACE, "[PLACE]")} by ${f(m, DraftFieldKey.CLIENT_NAME, "[EXECUTANT]")}, S/o, D/o, W/o ${f(m, DraftFieldKey.CLIENT_RELATION, "[RELATION]")}, residing at ${f(m, DraftFieldKey.CLIENT_ADDRESS, "[ADDRESS]")}, in favour of ${f(m, DraftFieldKey.SECOND_PARTY, "[AUTHORITY/BANK]")}.

WHEREAS the Executant has requested release/re-issue relating to ${f(m, DraftFieldKey.AMOUNT_OR_INCOME, "[AMOUNT / INSTRUMENT]")}, the Executant hereby covenants and undertakes to indemnify and keep indemnified the said Authority/Bank against all losses, claims, demands, costs, or legal proceedings arising out of such release/re-issue.

EXECUTANT: ______________________
Witness 1: ______________________    Witness 2: ______________________
NOTARY PUBLIC (Seal & Signature)
                """.trimIndent()
            },
        ),
    )

    fun byCategory(category: DraftCategory): List<DraftTemplate> =
        if (category == DraftCategory.VAKALATNAMA) vakalatnamaTemplates else notaryTemplates
}
