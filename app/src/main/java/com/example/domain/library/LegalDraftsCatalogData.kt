package com.example.domain.library

import com.example.core.i18n.AppLanguage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DraftDomainSpec(
    val id: String,
    val name: LocalizedText,
    val defaultStatute: String,
    val coreTemplates: List<DraftCoreTemplate>,
)

data class DraftCoreTemplate(
    val code: String,
    val title: LocalizedText,
    val statuteRef: String,
    val reliefSummary: LocalizedText,
)

data class DraftForumSpec(
    val id: String,
    val shortLabel: String,
    val fullCourtNameEn: String,
    val fullCourtNameBn: String,
    val fullCourtNameHi: String,
    val casePrefix: String,
)

data class DraftModeSpec(
    val id: String,
    val label: LocalizedText,
    val clauseInstructionEn: String,
    val clauseInstructionBn: String,
    val clauseInstructionHi: String,
)

data class CatalogDraftRef(
    val id: String,
    val serialNumber: Int,
    val domainIndex: Int,
    val templateIndex: Int,
    val forumIndex: Int,
    val modeIndex: Int,
    val titleEn: String,
    val titleBn: String,
    val titleHi: String,
    val domainName: LocalizedText,
    val forumLabel: String,
    val modeLabel: LocalizedText,
    val statuteRef: String,
) {
    fun titleFor(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> titleBn
        AppLanguage.HINDI -> titleHi
        AppLanguage.ENGLISH -> titleEn
    }
}

/**
 * Combinatorial offline Legal Drafts Engine providing 15,600 unique, ready-to-use,
 * directly editable Indian legal draft copies across 26 practice domains, 12 core
 * templates per domain, 10 court forums, and 5 filing/execution modes.
 *
 * 26 × 12 × 10 × 5 = 15,600 unique draft IDs generated deterministically on demand
 * with minimal RAM footprint and instant filtered pagination.
 */
object LegalDraftsCatalog {

    val forums: List<DraftForumSpec> = listOf(
        DraftForumSpec("dist_civil", "District Civil", "In the Court of the Learned Civil Judge (Jr./Sr. Division)", "বিজ্ঞ দেওয়ানি জজ (জুনিয়র/সিনিয়র ডিভিশন) আদালত", "विद्वान सिविल जज (कनिष्ठ/वरिष्ठ खंड) न्यायालय", "T.S. / M.S. No."),
        DraftForumSpec("sessions_crim", "Sessions / ACJM", "In the Court of the Learned District & Sessions Judge / A.C.J.M.", "বিজ্ঞ জেলা ও দায়রা জজ / এসিজেএম আদালত", "विद्वान जिला एवं सत्र न्यायाधीश / एसीजेएम न्यायालय", "G.R. / C.R. / S.T. No."),
        DraftForumSpec("hc_orig", "High Court (Writ)", "In the Hon'ble High Court (Constitutional Writ / Original Side)", "মাননীয় হাইকোর্ট (রিট / মূল এক্তিয়ার বিভাগ)", "माननीय उच्च न्यायालय (रिट / मूल अधिकारिता)", "W.P.A. / C.S. No."),
        DraftForumSpec("hc_app", "High Court (Appeal)", "In the Hon'ble High Court (Appellate / Revisional Jurisdiction)", "মাননীয় হাইকোর্ট (আপিল / রিভিশন বিভাগ)", "माननीय उच्च न्यायालय (अपील / पुनरीक्षण)", "F.M.A. / C.R.R. No."),
        DraftForumSpec("sc_india", "Supreme Court", "In the Hon'ble Supreme Court of India (Appellate / Article 32 / 136)", "মাননীয় ভারতের সুপ্রিম কোর্ট (অনুচ্ছেদ ৩২ / ১৩৬)", "माननीय भारत का सर्वोच्च न्यायालय (अनुच्छेद 32 / 136)", "S.L.P. / W.P. No."),
        DraftForumSpec("comm_court", "Commercial Court", "In the Learned Commercial Court / Commercial Division", "বিজ্ঞ বাণিজ্যিক আদালত / কমার্শিয়াল ডিভিশন", "विद्वान वाणिज्यिक न्यायालय / प्रभाग", "Com. Suit No."),
        DraftForumSpec("family_court", "Family Court", "In the Court of the Learned Principal Judge, Family Court", "বিজ্ঞ প্রধান বিচারক, পারিবারিক আদালত", "विद्वान प्रधान न्यायाधीश, परिवार न्यायालय", "MAT / Misc. No."),
        DraftForumSpec("consumer_comm", "Consumer Commission", "Before the Hon'ble Consumer Disputes Redressal Commission", "মাননীয় ক্রেতা বিরোধ নিষ্পত্তি কমিশন", "माननीय उपभोक्ता विवाद प्रतितोष आयोग", "C.C. / F.A. No."),
        DraftForumSpec("tribunal", "Tribunal (NCLT/DRT)", "Before the Hon'ble Tribunal (DRT / NCLT / CAT / SAT / NGT / WBLRTT)", "মাননীয় ট্রাইব্যুনাল (DRT / NCLT / CAT / NGT / WBLRTT)", "माननीय अधिकरण (DRT / NCLT / CAT / NGT)", "O.A. / C.P. No."),
        DraftForumSpec("notary_rev", "Notary / Revenue", "Before the Notary Public / Sub-Registrar / Revenue Officer / Lok Adalat", "নোটারি পাবলিক / সাব-রেজিস্ট্রার / রাজস্ব কর্মকর্তা / লোক আদালত", "नोटरी पब्लिक / उप-पंजीयक / राजस्व अधिकारी / लोक अदालत", "Misc. / Deed No."),
    )

    val modes: List<DraftModeSpec> = listOf(
        DraftModeSpec(
            id = "standard",
            label = LocalizedText("Standard", "সাধারণ", "मानक"),
            clauseInstructionEn = "This is a standard primary filing / execution draft prepared strictly under the applicable statutory mandate.",
            clauseInstructionBn = "এটি প্রযোজ্য আইনের বিধান অনুসারে মূল দাখিল বা সম্পাদনের জন্য প্রস্তুতকৃত সাধারণ খসড়া।",
            clauseInstructionHi = "यह लागू वैधानिक प्रावधानों के अंतर्गत मुख्य दाखिला या निष्पादन हेतु तैयार मानक प्रारूप है।",
        ),
        DraftModeSpec(
            id = "urgent",
            label = LocalizedText("Urgent / Interim", "জরুরি / অন্তর্বর্তী", "तात्कालिक / अंतरिम"),
            clauseInstructionEn = "URGENCY CLAUSE: Grave irreparable loss and serious prejudice will be caused if urgent interim hearing/protection is not granted forthwith; dispense with advance formality where permissible.",
            clauseInstructionBn = "জরুরি ধারা: অবিলম্বে অন্তর্বর্তীকালীন শুনানি ও সুরক্ষা মঞ্জুর না হলে অপূরণীয় ক্ষতি ও ন্যায়বিচারের ব্যত্যয় ঘটিবে।",
            clauseInstructionHi = "तात्कालिक खंड: तत्काल अंतरिम सुनवाई एवं राहत प्रदान न किए जाने पर अपूरणीय क्षति होगी।",
        ),
        DraftModeSpec(
            id = "amended",
            label = LocalizedText("Amended", "সংশোধিত", "संशोधित"),
            clauseInstructionEn = "AMENDED / SUPPLEMENTARY EDITION: Incorporating subsequent material facts, updated dates, documentary annexures, and necessary amendments without changing the core nature of the proceeding.",
            clauseInstructionBn = "সংশোধিত/পরিপূরক সংস্করণ: মামলার মূল প্রকৃতি অক্ষুণ্ণ রাখিয়া পরবর্তী গুরুত্বপূর্ণ তথ্য, হালনাগাদ তারিখ ও অতিরিক্ত নথি সংযুক্ত করা হইয়াছে।",
            clauseInstructionHi = "संशोधित/पूरक संस्करण: कार्यवाही की मूल प्रकृति बदले बिना नवीनतम तथ्य एवं संलग्नक जोड़े गए हैं।",
        ),
        DraftModeSpec(
            id = "reply",
            label = LocalizedText("Reply / Objection", "জবাব / আপত্তি", "जवाब / आपत्ति"),
            clauseInstructionEn = "REPLY / WRITTEN OBJECTION MODE: Save and except what is expressly admitted herein, every allegation contrary to record is specifically denied and the answering party puts the opposite party to strict proof thereof.",
            clauseInstructionBn = "লিখিত জবাব/আপত্তি: এখানে স্পষ্টভাবে স্বীকার করা অংশ ব্যতীত বিপরীত পক্ষের সমস্ত ভিত্তিহীন অভিযোগ নির্দিষ্টভাবে অস্বীকার করা হইল।",
            clauseInstructionHi = "लिखित जवाब/आपत्ति: स्पष्ट रूप से स्वीकृत तथ्यों के अतिरिक्त सभी आरोपों का खंडन किया जाता है।",
        ),
        DraftModeSpec(
            id = "summary",
            label = LocalizedText("Concise / Short", "সংক্ষিপ্ত ফর্ম", "संक्षिप्त प्रारूप"),
            clauseInstructionEn = "CONCISE FORMAT: Crisp, court-room ready short draft focusing strictly on operative facts, statutory citation, and exact relief prayed.",
            clauseInstructionBn = "সংক্ষিপ্ত ফরম্যাট: কেবল মূল ঘটনা, আইনি ধারা ও সুনির্দিষ্ট প্রার্থনাসহ দ্রুত আদালতে পেশযোগ্য সংক্ষিপ্ত খসড়া।",
            clauseInstructionHi = "संक्षिप्त प्रारूप: केवल मुख्य तथ्यों, वैधानिक धारा एवं स्पष्ट प्रार्थना पर आधारित संक्षिप्त मसौदा।",
        ),
    )

    private fun tpl(code: String, en: String, bn: String, hi: String, statute: String, relEn: String, relBn: String, relHi: String) =
        DraftCoreTemplate(code, LocalizedText(en, bn, hi), statute, LocalizedText(relEn, relBn, relHi))

    val domains: List<DraftDomainSpec> = listOf(
        DraftDomainSpec(
            "civil_suits",
            LocalizedText("Civil Suits & Plaints", "দেওয়ানি মামলা ও আরজি", "दीवानी वाद एवं वादपत्र"),
            "CPC 1908",
            listOf(
                tpl("ts_decl", "Title & Declaration Suit", "স্বত্ব ও ঘোষণা মামলা", "स्वत्व एवं घोषणा वाद", "Sec. 34 SRA / Order VII CPC", "Declare plaintiff's absolute title and restrain interference.", "বাদীর চূড়ান্ত স্বত্ব ঘোষণা ও হস্তক্ষেপ নিষেধাজ্ঞা।", "वादी के पूर्ण स्वत्व की घोषणा एवं निषेधाज्ञा।"),
                tpl("money_rec", "Money Recovery Suit", "টাকা আদায়ের মামলা (মানি স্যুট)", "धन वसूली वाद", "Order VII CPC / Contract Act", "Pass decree for recovery of principal sum with pendente lite interest.", "আসল টাকা ও মামলাকালীন সুদসহ ডিক্রি প্রদান।", "मूलधन एवं ब्याज सहित वसूली डिक्री।"),
                tpl("partition", "Partition & Separate Possession", "বাটোয়ারা ও পৃথক দখল মামলা", "बंटवारा एवं पृथक कब्जा वाद", "Partition Act / Order XX R.18 CPC", "Pass preliminary decree declaring respective shares and appoint Commissioner.", "অংশ ঘোষণার প্রাথমিক ডিক্রি ও কমিশনার নিয়োগ।", "अंश निर्धारण की प्रारंभिक डिक्री।"),
                tpl("spec_perf", "Specific Performance Suit", "নির্দিষ্ট কার্যসম্পাদন মামলা", "विशिष्ट पालन वाद", "Sec. 10 & 16(c) SRA 1963", "Direct execution and registration of Sale Deed pursuant to agreement.", "চুক্তি অনুসারে বিক্রয় দলিল সম্পাদন ও রেজিস্ট্রির আদেশ।", "अनुबंध अनुसार विक्रय विलेख निष्पादन का आदेश।"),
                tpl("eviction", "Eviction & Mesne Profits Suit", "উচ্ছেদ ও মধ্যবর্তী মুনাফা মামলা", "बेदखली एवं मध्यवर्ती लाभ वाद", "Sec. 106 TPA / State Rent Act", "Pass eviction decree with arrears of rent and mesne profits.", "বকেয়া ভাড়া ও ক্ষতিপূরণসহ উচ্ছেদ ডিক্রি।", "बकाया किराया व लाभ सहित बेदखली डिक्री।"),
                tpl("perm_inj", "Permanent Injunction Suit", "স্থায়ী নিষেধাজ্ঞা মামলা", "स्थायी निषेधाज्ञा वाद", "Sec. 38 SRA 1963", "Permanently restrain defendants from disturbing peaceful possession.", "শান্তিপূর্ণ দখলে বিবাদীর হস্তক্ষেপ স্থায়ীভাবে নিষিদ্ধ করুন।", "शांतिपूर्ण कब्जे में हस्तक्षेप पर स्थायी रोक।"),
                tpl("mand_inj", "Mandatory Injunction Suit", "বাধ্যতামূলক নিষেধাজ্ঞা মামলা", "आदेशात्मक निषेधाज्ञा वाद", "Sec. 39 SRA 1963", "Direct removal of illegal construction / encroachment.", "অবৈধ নির্মাণ/দখল অপসারণের নির্দেশ দিন।", "अवैध निर्माण हटाने का निर्देश दें।"),
                tpl("cancel_deed", "Cancellation of Deed Suit", "দলিল বাতিলের মামলা", "विलेख निरस्तीकरण वाद", "Sec. 31 SRA 1963", "Cancel impugned forged/voidable deed and notify Sub-Registrar.", "জাল/বাতিলযোগ্য দলিল বাতিল ও সাব-রেজিস্ট্রারকে অবহিত করুন।", "विवादित विलेख निरस्त घोषित किया जाए।"),
                tpl("summary_suit", "Summary Suit (Order XXXVII)", "সংক্ষিপ্ত মানি স্যুট (অর্ডার ৩৭)", "संक्षिप्त वाद (आदेश 37)", "Order XXXVII CPC", "Grant summary decree on liquidated written instrument/cheque.", "লিখিত চুক্তি/চেকের ভিত্তিতে সংক্ষিপ্ত ডিক্রি।", "लिखित दस्तावेज/चेक पर संक्षिप्त डिक्री।"),
                tpl("damages_tort", "Defamation & Damages Suit", "মানহানি ও ক্ষতিপূরণ মামলা", "मानहानि एवं क्षतिपूर्ति वाद", "Law of Torts / CPC", "Award compensatory damages for reputational and financial injury.", "সুনাম ও আর্থিক ক্ষতির জন্য ক্ষতিপূরণ প্রদান।", "प्रतिष्ठा व आर्थिक हानि की क्षतिपूर्ति।"),
                tpl("easement", "Easement & Right of Way Suit", "পথ ও সুখাধিকার মামলা", "सुखाधिकार एवं मार्ग वाद", "Indian Easements Act 1882", "Declare uninterrupted easementary right of passage, light & air.", "অবাধ চলাচল, আলো ও বাতাসের সুখাধিকার ঘোষণা।", "निर्बाध मार्ग, प्रकाश व वायु सुखाधिकार की घोषणा।"),
                tpl("rend_acct", "Rendition of Accounts Suit", "হিসাব নিকাশ ও বণ্টন মামলা", "लेखा-जोखा वाद", "Order XX R.16 CPC", "Direct defendant to render true accounts and pay amount found due.", "সঠিক হিসাব দাখিল ও প্রাপ্য অর্থ পরিশোধের নির্দেশ।", "सत्य लेखा प्रस्तुत करने एवं देय राशि भुगतान का आदेश।"),
            ),
        ),
        DraftDomainSpec(
            "written_stmt",
            LocalizedText("Written Statements & Replies", "লিখিত জবাব ও আপত্তি", "लिखित कथन एवं जवाब"),
            "Order VIII CPC",
            listOf(
                tpl("ws_title", "Written Statement in Title Suit", "স্বত্ব মামলার লিখিত জবাব", "स्वत्व वाद में लिखित कथन", "Order VIII R.1 CPC", "Dismiss suit as barred by law, non-joinder and lack of cause of action.", "আইনি বাধা ও কারণের অভাবে মামলা খারিজের প্রার্থনা।", "विधि द्वारा वर्जित होने से वाद खारिज किया जाए।"),
                tpl("ws_money", "Written Statement in Money Suit", "মানি স্যুটের লিখিত জবাব", "धन वाद में लिखित कथन", "Order VIII CPC / Limitation Act", "Dismiss claim as time-barred and devoid of enforceable liability.", "তামাদি ও প্রমাণের অভাবে দাবি খারিজ করুন।", "समयबाधित होने से दावा निरस्त किया जाए।"),
                tpl("ws_counter", "WS with Counter-Claim", "পাল্টা দাবিসহ লিখিত জবাব", "प्रति-दावे सहित लिखित कथन", "Order VIII R.6A CPC", "Dismiss plaint and decree defendant's counter-claim with costs.", "আরজি খারিজ ও বিবাদীর পাল্টা দাবির ডিক্রি।", "वाद खारिज एवं प्रति-दावा स्वीकार किया जाए।"),
                tpl("ws_setoff", "WS with Equitable Set-Off", "সেট-অফ সহ লিখিত জবাব", "मुजराई सहित लिखित कथन", "Order VIII R.6 CPC", "Adjust legally recoverable sums against plaintiff's demand.", "বাদীর দাবির বিপরীতে প্রাপ্য অর্থ সমন্বয় করুন।", "दावे के विरुद्ध देय राशि समायोजित हो।"),
                tpl("wo_inj", "Written Objection to Injunction", "নিষেধাজ্ঞা আবেদনের আপত্তি", "निषेधाज्ञा आवेदन पर आपत्ति", "Order XXXIX R.1 & 2 CPC", "Reject ad-interim/temporary injunction for suppression of material facts.", "তথ্য গোপনের কারণে নিষেধাজ্ঞা আবেদন খারিজ।", "तथ्य छिपाने से निषेधाज्ञा प्रार्थना खारिज हो।"),
                tpl("addl_ws", "Additional Written Statement", "অতিরিক্ত লিখিত জবাব", "अतिरिक्त लिखित कथन", "Order VIII R.9 CPC", "Take subsequent defence pleadings on record pursuant to amendment.", "সংশোধিত আরজির বিপরীতে অতিরিক্ত জবাব গ্রহণ।", "संशोधन उपरांत अतिरिक्त कथन अभिलेख पर लें।"),
                tpl("reply_o7r11", "Reply to Order VII Rule 11 App.", "আরজি খারিজ আবেদনের জবাব", "आदेश 7 नियम 11 आवेदन का जवाब", "Order VII R.11 CPC", "Dismiss rejection plea as plaint discloses valid triable cause.", "বৈধ মামলার কারণ থাকায় খারিজ আবেদন নামঞ্জুর করুন।", "वैध वाद कारण होने से आवेदन खारिज हो।"),
                tpl("reply_o6r17", "Objection to Amendment Plea", "সংশোধন আবেদনের আপত্তি", "संशोधन आवेदन पर आपत्ति", "Order VI R.17 CPC", "Disallow belated post-trial amendment altering suit nature.", "বিলম্বিত ও প্রকৃতি-পরিবর্তনকারী সংশোধন নামঞ্জুর।", "विलंबित संशोधन अस्वीकार किया जाए।"),
                tpl("reply_review", "Objection to Review Petition", "রিভিউ আবেদনের আপত্তি", "पुनर्विलोकन याचिका पर आपत्ति", "Order XLVII R.1 CPC", "Dismiss review as there is no error apparent on record.", "রেকর্ডে দৃশ্যমান ত্রুটি না থাকায় রিভিউ খারিজ।", "स्पष्ट त्रुटि न होने से पुनर्विलोकन खारिज हो।"),
                tpl("reply_contempt", "Show-Cause Reply (Contempt)", "আদালত অবমাননার কারণ দর্শানো", "अवमानना कारण बताओ जवाब", "Contempt of Courts Act 1971", "Tender unconditional apology and purge alleged non-compliance.", "নিঃশর্ত ক্ষমা প্রার্থনা ও আদেশ পালনের হলফনামা।", "निःशर्त क्षमा याचना व अनुपालन कथन।"),
                tpl("ws_eviction", "Written Statement in Eviction", "উচ্ছেদ মামলার লিখিত জবাব", "बेदखली वाद में लिखित कथन", "State Rent Control Act", "Protect lawful tenancy and dismiss arbitrary eviction demand.", "বৈধ ভাড়াটিয়া অধিকার রক্ষা ও মামলা খারিজ।", "वैध किरायेदारी संरक्षण एवं वाद खारिज।"),
                tpl("ws_comm", "Commercial Suit Written Statement", "বাণিজ্যিক মামলার জবাব (১২০ দিন)", "वाणिज्यिक वाद लिखित कथन", "Commercial Courts Act 2015", "File within statutory 120-day cap with statement of truth.", "স্টেটমেন্ট অব ট্রুথ সহ ১২০ দিনের মধ্যে জবাব।", "सत्य कथन सहित 120 दिन के भीतर जवाब।"),
            ),
        ),
        DraftDomainSpec(
            "injunctions",
            LocalizedText("Injunctions & Interim Relief", "নিষেধাজ্ঞা ও অন্তর্বর্তী আবেদন", "निषेधाज्ञा एवं अंतरिम राहत"),
            "Order XXXIX CPC",
            listOf(
                tpl("temp_inj", "Temporary Injunction Application", "অন্তর্বর্তী নিষেধাজ্ঞা আবেদন", "अस्थायी निषेधाज्ञा आवेदन", "Order XXXIX R.1 & 2 CPC", "Restrain alienation or dispossession pending disposal of suit.", "মামলা নিষ্পত্তি না হওয়া পর্যন্ত হস্তান্তর/উচ্ছেদ স্থগিত।", "वाद निस्तारण तक अंतरण/बेदखली रोक।"),
                tpl("exparte_inj", "Ex-Parte Ad-Interim Injunction", "একতরফা জরুরি নিষেধাজ্ঞা", "एकपक्षीय अंतरिम निषेधाज्ञा", "Order XXXIX R.3 CPC", "Grant immediate status quo before notice due to imminent threat.", "তাৎক্ষণিক ঝুঁকিতে নোটিশ ব্যতিরেকেই স্থিতাবস্থা।", "तात्कालिक संकट में यथास्थिति आदेश।"),
                tpl("status_quo", "Status Quo Maintenance Petition", "স্থিতাবস্থা বজায় রাখার আবেদন", "यथास्थिति बनाए रखने का आवेदन", "Sec. 151 / Order XXXIX CPC", "Direct both parties to maintain status quo as to possession & nature.", "দখল ও জমির প্রকৃতিতে স্থিতাবস্থা বজায় রাখার নির্দেশ।", "कब्जे व प्रकृति पर यथास्थिति का आदेश।"),
                tpl("vacate_inj", "Application to Vacate Injunction", "নিষেধাজ্ঞা প্রত্যাহারের আবেদন", "निषेधाज्ञा निरस्त आवेदन", "Order XXXIX R.4 CPC", "Discharge injunction due to changed circumstances & suppression.", "পরিবর্তিত পরিস্থিতি ও তথ্য গোপনে আদেশ বাতিল।", "बदली परिस्थितियों में निषेधाज्ञा समाप्त।"),
                tpl("o39_r2a", "Breach of Injunction (O.39 R.2A)", "নিষেধাজ্ঞা ভঙ্গের আবেদন", "निषेधाज्ञा उल्लंघन आवेदन", "Order XXXIX R.2A CPC", "Order attachment of property / civil detention for willful violation.", "ইচ্ছাকৃত আদেশ ভঙ্গে সম্পত্তি ক্রোক/সাজা।", "जानबूझकर उल्लंघन पर कुर्की/दंड।"),
                tpl("police_help", "Police Help Implementation App.", "পুলিশি সহায়তায় আদেশ বাস্তবায়ন", "पुलिस सहायता आवेदन", "Sec. 151 CPC", "Direct Officer-in-Charge to enforce subsisting injunction order.", "বিদ্যমান নিষেধাজ্ঞা রক্ষায় থানার ওসিকে নির্দেশ।", "निषेधाज्ञा लागू कराने हेतु थानाध्यक्ष को निर्देश।"),
                tpl("local_insp", "Local Inspection Commission", "স্থানীয় পরিদর্শন কমিশনার আবেদন", "स्थानीय निरीक्षण आवेदन", "Order XXXIX R.7 CPC", "Appoint Advocate Commissioner to inspect physical possession/condition.", "সরেজমিন তদন্তের জন্য অ্যাডভোকেট কমিশনার নিয়োগ।", "मौका मुआयना हेतु आयुक्त नियुक्ति।"),
                tpl("attach_b4", "Attachment Before Judgment", "রায়ের পূর্বে সম্পত্তি ক্রোক", "निर्णय पूर्व कुर्की", "Order XXXVIII R.5 CPC", "Attach defendant's property to prevent decree frustration.", "ডিক্রি এড়ানোর চেষ্টা রোধে সম্পত্তি ক্রোক।", "डिक्री निष्फल न हो इसलिए कुर्की।"),
                tpl("receiver_app", "Appointment of Court Receiver", "রিসিভার নিয়োগের আবেদন", "रिसीवर नियुक्ति आवेदन", "Order XL R.1 CPC", "Appoint impartial Receiver to preserve disputed property/income.", "বিরোধপূর্ণ সম্পত্তি ও আয় রক্ষায় রিসিভার নিয়োগ।", "विवादित संपत्ति संरक्षण हेतु रिसीवर।"),
                tpl("stay_exec", "Stay of Execution / Proceeding", "কার্যক্রম স্থগিতের আবেদন", "निष्पादन स्थगन आवेदन", "Order XLI R.5 CPC", "Stay execution of money/eviction decree pending appeal.", "আপিল নিষ্পত্তি পর্যন্ত ডিক্রি জারি স্থগিত।", "अपील तक डिक्री निष्पादन स्थगित।"),
                tpl("sec10_stay", "Stay of Subsequent Suit (Sec. 10)", "পরবর্তী মামলা স্থগিত (ধারা ১০)", "पश्चातवर्ती वाद स्थगन", "Sec. 10 CPC", "Stay subsequently instituted suit involving identical issues.", "একই বিষয়ের পরবর্তী মামলা স্থগিত।", "समान विवाद का अगला वाद स्थगित।"),
                tpl("caveat_app", "Caveat Petition (Sec. 148A CPC)", "ক্যাভিয়েট পিটিশন (ধারা ১৪৮A)", "कैविएट याचिका (धारा 148A)", "Sec. 148A CPC", "Grant right to prior hearing before any ex-parte interim order.", "একতরফা অন্তর্বর্তী আদেশের পূর্বে শুনানির সুযোগ।", "एकपक्षीय आदेश पूर्व सुनवाई का अधिकार।"),
            ),
        ),
        DraftDomainSpec(
            "criminal_bnss",
            LocalizedText("Criminal Complaints & FIR", "ফৌজদারি অভিযোগ ও FIR", "फौजदारी परिवाद एवं FIR"),
            "BNSS 2023 / BNS 2023",
            listOf(
                tpl("fir_draft", "Written Complaint / FIR Draft", "থানায় লিখিত অভিযোগ / FIR খসড়া", "थाने में लिखित शिकायत / FIR", "Sec. 173 BNSS (CrPC 154)", "Register cognizable FIR, seize evidence and initiate investigation.", "এফআইআর রুজু ও তদন্ত শুরুর প্রার্থনা।", "FIR दर्ज कर जांच प्रारंभ करें।"),
                tpl("zero_fir", "Zero FIR Transfer Complaint", "জিরো FIR স্থানান্তর অভিযোগ", "जीरो FIR शिकायत", "Sec. 173(1) BNSS", "Record Zero FIR irrespective of territorial jurisdiction and transfer.", "এক্তিয়ার নির্বিশেষে জিরো FIR রেকর্ড ও স্থানান্তর।", "क्षेत्राधिकार बिना जीरो FIR दर्ज।"),
                tpl("sec175_3", "Magistrate FIR Direction (175(3))", "ম্যাজিস্ট্রেট তদন্ত নির্দেশ (১৭৫(৩))", "मजिस्ट्रेट FIR आदेश (175(3))", "Sec. 175(3) BNSS (CrPC 156(3))", "Direct Officer-in-Charge to lodge FIR & investigate cognizable offence.", "থানাকে FIR রুজু ও তদন্তের নির্দেশ দিন।", "थाने को FIR व जांच का निर्देश।"),
                tpl("pvt_comp", "Private Complaint (Sec. 223 BNSS)", "বেসরকারি ফৌজদারি নালিশ (২২৩)", "निजी आपराधिक परिवाद (223)", "Sec. 223 BNSS (CrPC 200)", "Take cognizance after complainant examination and issue process.", "জবানবন্দির পর আসামিদের প্রতি সমন জারি।", "संज्ञान लेकर समन जारी किया जाए।"),
                tpl("narazi", "Protest / Narazi Petition", "নারাজি আবেদন (তদন্ত আপত্তি)", "प्रोटेस्ट / आपत्ति याचिका", "Sec. 193 BNSS (CrPC 173(8))", "Reject closure/final report and order further investigation.", "চূড়ান্ত প্রতিবেদন বাতিল ও পুনরায় তদন্ত।", "अंतिम रिपोर्ट खारिज कर पुनः जांच।"),
                tpl("discharge", "Discharge Application (BNSS 250/262)", "মামলা থেকে অব্যাহতির আবেদন", "आरोपमुक्त आवेदन (डिस्चार्ज)", "Sec. 250 / 262 BNSS", "Discharge accused as materials disclose no grave suspicion.", "পর্যাপ্ত প্রমাণের অভাবে অব্যাহতি প্রদান।", "पर्याप्त साक्ष्य अभाव में आरोपमुक्त।"),
                tpl("quash_fir", "FIR Quashing Petition (BNSS 528)", "FIR বাতিলের আবেদন (হাইকোর্ট)", "FIR निरस्तीकरण याचिका (528)", "Sec. 528 BNSS (CrPC 482)", "Quash FIR/chargesheet to prevent abuse of legal process.", "আইনের অপব্যবহার রোধে FIR বাতিল।", "प्रक्रिया के दुरुपयोग हेतु FIR निरस्त।"),
                tpl("compound", "Compounding of Offence Petition", "আপস মীমাংসা আবেদন (৩৫৯ BNSS)", "शमनीय अपराध समझौता याचिका", "Sec. 359 BNSS (CrPC 320)", "Record lawful compromise and acquit accused where compoundable.", "বৈধ আপসের ভিত্তিতে খালাস প্রদান।", "समझौते के आधार पर दोषमुक्त।"),
                tpl("return_prop", "Release / Return of Seized Property", "জব্দকৃত মালামাল ফেরতের আবেদন", "जब्त संपत्ति मुक्ति आवेदन", "Sec. 497 BNSS (CrPC 451)", "Release seized vehicle/property on zimma bond pending trial.", "জিম্মানামায় জব্দ গাড়ি/মালামাল ফেরত।", "जिममेदारी पर जब्त वाहन/वस्तु मुक्ति।"),
                tpl("cyber_comp", "Cyber Fraud / IT Act Complaint", "সাইবার জালিয়াতি / IT Act অভিযোগ", "साइबर धोखाधड़ी शिकायत", "IT Act 2000 & Sec. 318 BNS", "Freeze defrauded bank accounts, trace UPI/IP logs and prosecute.", "অ্যাকাউন্ট ফ্রিজ, IP ট্র্যাক ও আইনি ব্যবস্থা।", "खाता फ्रीज कर जांच व कार्रवाई।"),
                tpl("sec94_summon", "Production of Documents (Sec. 94)", "নথি ও CCTV সংরক্ষণ আবেদন", "दस्तावेज / CCTV मांग आवेदन", "Sec. 94 BNSS (CrPC 91)", "Preserve & summon CDR, tower location and CCTV footage.", "CDR ও CCTV ফুটেজ সংরক্ষণ ও তলব।", "CDR एवं CCTV फुटेज सुरक्षित मंगाएं।"),
                tpl("witness_prot", "Witness Protection Application", "সাক্ষী সুরক্ষা আবেদন", "गवाह सुरक्षा आवेदन", "Witness Protection Scheme / BNSS", "Provide police escort / identity protection to material witness.", "গুরুত্বপূর্ণ সাক্ষীর পরিচয় গোপন ও পুলিশি নিরাপত্তা।", "मुख्य गवाह को सुरक्षा प्रदान करें।"),
            ),
        ),
        DraftDomainSpec(
            "bail_petitions",
            LocalizedText("Bail & Anticipatory Bail", "জামিন ও আগাম জামিন", "ज़मानत एवं अग्रिम ज़मानत"),
            "BNSS 480–483",
            listOf(
                tpl("reg_bail_mag", "Regular Bail (Magistrate — 480)", "নিয়মিত জামিন (ম্যাজিস্ট্রেট)", "नियमित ज़मानत (मजिस्ट्रेट)", "Sec. 480 BNSS (CrPC 437)", "Enlarge accused on bail subject to reasonable surety conditions.", "শর্তসাপেক্ষে নিয়মিত জামিন মঞ্জুর।", "शर्तों पर नियमित ज़मानत स्वीकृत।"),
                tpl("ant_bail", "Anticipatory Bail (BNSS 482)", "আগাম জামিন আবেদন (৪৮২ BNSS)", "अग्रिम ज़मानत (482 BNSS)", "Sec. 482 BNSS (CrPC 438)", "Grant pre-arrest bail in event of arrest by police.", "গ্রেপ্তারের আশঙ্কায় আগাম জামিন মঞ্জুর।", "गिरफ्तारी पूर्व अग्रिम ज़मानत।"),
                tpl("sess_bail", "Sessions / High Court Bail (483)", "দায়রা / হাইকোর্ট জামিন (৪৮৩)", "सत्र / उच्च न्यायालय ज़मानत", "Sec. 483 BNSS (CrPC 439)", "Release petitioner on bail considering custody period & merits.", "কারাবাসের মেয়াদ বিবেচনায় জামিন।", "कारावास अवधि व गुण-दोष पर ज़मानत।"),
                tpl("default_bail", "Default / Statutory Bail (187(3))", "ডিফল্ট জামিন (চার্জশিট বিলম্বে)", "डिफ़ॉल्ट ज़मानत (187(3))", "Sec. 187(3) BNSS (CrPC 167(2))", "Grant indefeasible bail on expiry of 60/90 days without chargesheet.", "৬০/৯০ দিনে চার্জশিট না হওয়ায় বাধ্যতামূলক জামিন।", "60/90 दिन बाद अनिवार्य ज़मानत।"),
                tpl("interim_bail", "Interim / Medical Bail Petition", "অন্তর্বর্তী / চিকিৎসা জামিন", "अंतरिम / चिकित्सा ज़मानत", "Sec. 480 / 483 BNSS", "Grant short-term bail for urgent surgery/bereavement.", "জরুরি চিকিৎসা/শোকানুষ্ঠানে অস্থায়ী জামিন।", "तत्काल उपचार हेतु अंतरिम ज़मानत।"),
                tpl("transit_bail", "Transit Anticipatory Bail", "ট্রানজিট আগাম জামিন", "ट्रांजिट अग्रिम ज़मानत", "Sec. 482 BNSS", "Grant limited protection to approach jurisdictional court.", "সংশ্লিষ্ট আদালতে যাওয়ার জন্য অস্থায়ী সুরক্ষা।", "संबंधित न्यायालय जाने तक सुरक्षा।"),
                tpl("cancel_bail", "Cancellation of Bail (483(3))", "জামিন বাতিলের আবেদন", "ज़मानत निरस्तीकरण आवेदन", "Sec. 483(3) BNSS", "Cancel bail for threatening witnesses and violating conditions.", "শর্তভঙ্গ ও হুমকির কারণে জামিন বাতিল।", "शर्त उल्लंघन पर ज़मानत निरस्त।"),
                tpl("relax_cond", "Modification of Bail Condition", "জামিনের শর্ত শিথিল আবেদন", "ज़मानत शर्त शिथिलीकरण", "Sec. 483 / 482 BNSS", "Relax weekly reporting / travel restriction condition.", "হাজিরা বা ভ্রমণ নিষেধাজ্ঞার শর্ত শিথিল।", "उपस्थिति या यात्रा शर्त में छूट।"),
                tpl("passport_rel", "Permission to Travel Abroad", "বিদেশ ভ্রমণ ও পাসপোর্ট অনুমতি", "विदेश यात्रा अनुमति आवेदन", "Sec. 482 / 483 BNSS", "Release impounded passport temporarily for employment/medical travel.", "কর্ম/চিকিৎসার জন্য পাসপোর্ট সাময়িক ফেরত।", "पासपोर्ट अस्थायी रूप से लौटाने का आदेश।"),
                tpl("surety_bond", "Bail Bond & Surety Affidavit", "জামিন বন্ড ও জামিনদার হলফনামা", "ज़मानत बंधपत्र व शपथपत्र", "Sec. 484–485 BNSS", "Verify solvent surety and release accused from custody.", "সচ্ছল জামিনদার যাচাই ও মুক্তি।", "जमानतदार सत्यापन एवं रिहाई।"),
                tpl("juv_bail", "Juvenile Bail Application (Sec. 12)", "নাবালক জামিন আবেদন (JJ Act ১২)", "किशोर ज़मानत आवेदन", "Sec. 12 JJ Act 2015", "Release child in conflict with law to guardian custody.", "অভিভাবকের জিম্মায় নাবালকের জামিন।", "अभिभावक की अभिरक्षा में रिहाई।"),
                tpl("ndps_bail", "NDPS Bail (Sec. 37 Twin Test)", "NDPS জামিন আবেদন (ধারা ৩৭)", "NDPS ज़मानत आवेदन", "Sec. 37 NDPS Act / BNSS 483", "Argue non-commercial quantity / procedural non-compliance.", "পদ্ধতিগত ত্রুটি ও পরিমাণের ভিত্তিতে জামিন।", "प्रक्रियागत त्रुटि के आधार पर ज़मानत।"),
            ),
        ),
        DraftDomainSpec(
            "crim_appeals",
            LocalizedText("Criminal Appeals & Revisions", "ফৌজদারি আপিল ও রিভিশন", "आपराधिक अपील एवं पुनरीक्षण"),
            "BNSS 413–442",
            listOf(
                tpl("appeal_conv", "Appeal Against Conviction", "দণ্ডাদেশের বিরুদ্ধে আপিল", "दोषसिद्धि के विरुद्ध अपील", "Sec. 415 BNSS (CrPC 374)", "Set aside judgment of conviction and acquit appellant.", "দণ্ডাদেশ বাতিল ও খালাস প্রদান।", "दोषसिद्धि निरस्त कर दोषमुक्त करें।"),
                tpl("susp_sent", "Suspension of Sentence (430)", "সাজা স্থগিত ও জামিন (৪৩০ BNSS)", "दंडादेश निलंबन (430 BNSS)", "Sec. 430 BNSS (CrPC 389)", "Suspend substantive sentence and grant bail pending appeal.", "আপিল চলাকালীন সাজা স্থগিত ও জামিন।", "अपील लंबित रहने तक सजा निलंबन।"),
                tpl("crim_rev", "Criminal Revision Petition (438)", "ফৌজদারি রিভিশন আবেদন", "आपराधिक पुनरीक्षण याचिका", "Sec. 438 / 442 BNSS (CrPC 397/401)", "Examine legality and propriety of impugned order and set aside.", "ত্রুটিপূর্ণ আদেশের বৈধতা যাচাই ও বাতিল।", "त्रुटिपूर्ण आदेश निरस्त किया जाए।"),
                tpl("appeal_acq", "Victim Appeal Against Acquittal", "খালাসের বিরুদ্ধে ভুক্তভোগীর আপিল", "दोषमुक्ति विरुद्ध पीड़ित अपील", "Proviso to Sec. 413 BNSS", "Reverse erroneous acquittal and convict accused per record.", "ভুল খালাস বাতিল করে দণ্ড প্রদান।", "दोषमुक्ति निरस्त कर दंड दिया जाए।"),
                tpl("leave_app", "Leave to Appeal (Complainant)", "আপিল অনুমতির আবেদন", "अपील अनुमति आवेदन", "Sec. 419(4) BNSS (CrPC 378(4))", "Grant special leave to challenge acquittal in complaint case.", "নালিশি মামলায় খালাসের বিরুদ্ধে বিশেষ অনুমতি।", "परिवाद मामले में अपील की अनुमति।"),
                tpl("transfer_pet", "Criminal Transfer Petition", "মামলা স্থানান্তর আবেদন", "वाद स्थानांतरण याचिका", "Sec. 447 / 448 BNSS", "Transfer trial to impartial court for fair adjudication.", "নিরপেক্ষ বিচারের স্বার্থে মামলা স্থানান্তর।", "निष्पक्ष सुनवाई हेतु स्थानांतरण।"),
                tpl("delay_cond", "Condonation of Delay (Sec. 5)", "বিলম্ব মার্জনা আবেদন (ধারা ৫)", "विलंब क्षमा आवेदन (धारा 5)", "Sec. 5 Limitation Act 1963", "Condone bona fide delay in preferring appeal/revision.", "যৌক্তিক কারণে বিলম্ব মার্জনা।", "सद्भाविक विलंब क्षमा किया जाए।"),
                tpl("addl_evid", "Additional Evidence in Appeal", "আপিলে অতিরিক্ত সাক্ষ্য গ্রহণ", "अपील में अतिरिक्त साक्ष्य", "Sec. 432 BNSS (CrPC 391)", "Permit essential newly discovered document/witness.", "নতুন প্রাপ্ত গুরুত্বপূর্ণ নথি/সাক্ষ্য গ্রহণ।", "नए महत्वपूर्ण साक्ष्य स्वीकार हों।"),
                tpl("stay_fine", "Stay of Fine / Compensation Order", "জরিমানা / ক্ষতিপূরণ স্থগিত আবেদন", "जुर्माना / मुआवजा स्थगन", "Sec. 430 BNSS / NI Act 148", "Modify/stay deposit condition citing financial hardship.", "আর্থিক অসুবিধায় জমার শর্ত শিথিল/স্থগিত।", "आर्थिक कठिनाई से जमा आदेश स्थगित।"),
                tpl("expunge_rem", "Expunge Adverse Remarks Petition", "বিরূপ মন্তব্য প্রত্যাহার আবেদন", "प्रतिकूल टिप्पणी विलोपन", "Sec. 528 BNSS", "Expunge unwarranted personal observations from order.", "আদেশ থেকে অপ্রয়োজনীয় বিরূপ মন্তব্য অপসারণ।", "आदेश से अनावश्यक टिप्पणी हटाएं।"),
                tpl("conc_sent", "Concurrent Running of Sentences", "সাজা একযোগে চলার আবেদন", "दंड साथ-साथ चलने का आवेदन", "Sec. 467 BNSS (CrPC 427)", "Direct multiple sentences to run concurrently.", "একাধিক সাজা একযোগে কার্যকর করার নির্দেশ।", "सजाएं साथ-साथ संचालित हों।"),
                tpl("remission", "Premature Release / Remission", "অকাল মুক্তি / সাজা মওকুফ আবেদন", "समय पूर्व रिहाई याचिका", "Sec. 473 BNSS / Art. 161", "Consider premature release per state remission policy.", "রাজ্য নীতি অনুসারে সাজা মওকুফের বিবেচনা।", "राज्य नीति अनुसार रिहाई विचार।"),
            ),
        ),
        DraftDomainSpec(
            "family_law",
            LocalizedText("Family, Divorce & Maintenance", "পারিবারিক, বিবাহবিচ্ছেদ ও খোরপোশ", "पारिवारिक, तलाक एवं भरण-पोषण"),
            "HMA 1955 / BNSS 144",
            listOf(
                tpl("mut_div", "Mutual Consent Divorce (13B)", "আপস বিবাহবিচ্ছেদ (ধারা ১৩B)", "आपसी सहमति तलाक (13B)", "Sec. 13B HMA 1955", "Dissolve marriage by mutual consent decree.", "পারস্পরিক সম্মতিতে বিবাহবিচ্ছেদ ডিক্রি।", "आपसी सहमति से तलाक डिक्री।"),
                tpl("waive_6m", "6-Month Cooling Period Waiver", "৬ মাসের অপেক্ষা মওকুফ আবেদন", "6 माह अवधि छूट आवेदन", "Sec. 13B(2) HMA (Amardeep Singh)", "Waive statutory 6-month waiting period.", "৬ মাসের বাধ্যতামূলক অপেক্ষার মেয়াদ মওকুফ।", "6 माह की प्रतीक्षा अवधि माफ हो।"),
                tpl("cont_div", "Contested Divorce (Cruelty)", "নিষ্ঠুরতা ভিত্তিক বিচ্ছেদ মামলা", "क्रूरता आधारित तलाक वाद", "Sec. 13(1)(ia) HMA 1955", "Dissolve marriage on grounds of mental/physical cruelty.", "মানসিক/শারীরিক নিষ্ঠুরতায় বিচ্ছেদ।", "मानसिक/शारीरिक क्रूरता पर तलाक।"),
                tpl("rcr", "Restitution of Conjugal Rights", "দাম্পত্য অধিকার পুনরুদ্ধার (ধারা ৯)", "दांपत्य अधिकार पुनर्संस्थापना", "Sec. 9 HMA 1955", "Direct respondent to resume cohabitation.", "পুনরায় দাম্পত্য জীবন শুরু করার নির্দেশ।", "पुनः सहवास का निर्देश।"),
                tpl("maint_144", "Maintenance Petition (BNSS 144)", "ভরণপোষণ / খোরপোশ মামলা (১৪৪)", "भरण-पोषण याचिका (144 BNSS)", "Sec. 144 BNSS (CrPC 125)", "Award monthly maintenance & interim support.", "মাসিক ভরণপোষণ ও অন্তর্বর্তী সাহায্য।", "मासिक व अंतरिम भरण-पोषण।"),
                tpl("int_maint", "Interim Maintenance (HMA 24)", "অন্তর্বর্তী খোরপোশ ও খরচ (২৪)", "अंतरिम भरण-पोषण (24 HMA)", "Sec. 24 HMA 1955", "Grant pendente lite alimony and litigation costs.", "মামলা চলাকালীন খরচ ও ভাতা।", "वाद लंबित रहते भत्ता व खर्च।"),
                tpl("dv_comp", "Domestic Violence Complaint (DV)", "গার্হস্থ্য হিংসা অভিযোগ (PWDVA)", "घरेलू हिंसा शिकायत (DV)", "Sec. 12, 18–22 PWDVA 2005", "Grant protection, residence & monetary orders.", "সুরক্ষা, বাসস্থান ও আর্থিক আদেশ।", "संरक्षण, निवास व आर्थिक आदेश।"),
                tpl("custody", "Child Custody & Visitation Pet.", "সন্তানের অভিভাবকত্ব ও সাক্ষাৎ", "बाल संरक्षण एवं मुलाकात", "Sec. 7/25 Guardians & Wards Act", "Determine welfare-based custody and weekend visitation.", "সন্তানের কল্যাণে অভিভাবকত্ব ও সাক্ষাৎ সূচি।", "बच्चे के हित में संरक्षण व भेंट।"),
                tpl("assets_aff", "Rajnesh v. Neha Assets Affidavit", "আয় ও সম্পদের হলফনামা", "आय एवं संपत्ति शपथपत्र", "Rajnesh v. Neha (2021) 2 SCC 324", "Mandatory disclosure of income, liabilities & expenses.", "বাধ্যতামূলক আয়, দায় ও খরচের হিসাব।", "आय, देयता एवं व्यय का अनिवार्य विवरण।"),
                tpl("sma_div", "Special Marriage Act Divorce", "বিশেষ বিবাহ আইনে বিচ্ছেদ", "विशेष विवाह अधिनियम तलाक", "Sec. 27 / 28 SMA 1954", "Dissolve civil marriage under Special Marriage Act.", "স্পেশাল ম্যারেজ অ্যাক্টে বিচ্ছেদ ডিক্রি।", "विशेष विवाह अधिनियम में तलाक।"),
                tpl("annul", "Nullity / Annulment of Marriage", "বিবাহ বাতিলের মামলা (ধারা ১১/১২)", "विवाह शून्यीकरण वाद", "Sec. 11 / 12 HMA 1955", "Declare void/voidable marriage a nullity.", "অবৈধ বিবাহ বাতিল ঘোষণা।", "अमान्य विवाह को शून्य घोषित करें।"),
                tpl("stridhan", "Return of Stridhan Application", "স্ত্রীধন পুনরুদ্ধার আবেদন", "स्त्रीधन वापसी आवेदन", "Sec. 27 HMA / Sec. 19(8) DV", "Direct return of gold ornaments & personal gifts.", "স্বর্ণালংকার ও স্ত্রীধন ফেরতের নির্দেশ।", "आभूषण व स्त्रीधन वापसी आदेश।"),
            ),
        ),
        DraftDomainSpec(
            "ni_138",
            LocalizedText("Cheque Bounce (NI Act 138)", "চেক বাউন্স (NI Act ১৩৮)", "चेक बाउंस (NI Act 138)"),
            "NI Act 1881",
            listOf(
                tpl("ni_notice", "30-Day Statutory Demand Notice", "৩০ দিনের আইনি ডিমান্ড নোটিশ", "30-दिवसीय वैधानिक नोटिस", "Sec. 138(b) NI Act", "Demand cheque amount within 15 clear days of receipt.", "১৫ দিনের মধ্যে চেকের অর্থ পরিশোধের দাবি।", "15 दिन में चेक राशि भुगतान की मांग।"),
                tpl("ni_reply", "Reply to Cheque Bounce Notice", "চেক বাউন্স নোটিশের জবাব", "चेक बाउंस नोटिस का जवाब", "Sec. 138 / 139 NI Act", "Refute enforceable debt & place security-cheque defence.", "সিকিউরিটি চেক ও দায়হীনতার জবাব।", "सुरक्षा चेक एवं दायित्वहीनता का जवाब।"),
                tpl("ni_comp", "Sec. 138 Complaint Petition", "ধারা ১৩৮ নালিশি মামলা", "धारा 138 परिवाद याचिका", "Sec. 138 & 142 NI Act", "Summon accused, convict and award double cheque amount.", "সমন, সাজা ও দ্বিগুণ ক্ষতিপূরণ।", "समन, दंड एवं दोगुना मुआवजा।"),
                tpl("ni_aff", "Pre-Summoning Evidence Affidavit", "সাক্ষ্যের হলফনামা (ধারা ১৪৫)", "साक्ष्य शपथपत्र (धारा 145)", "Sec. 145 NI Act", "Prove cheque, memo, notice, postal receipt & debt.", "চেক, মেমো, নোটিশ ও রসিদ প্রমাণ।", "चेक, मेमो, नोटिस व ऋण प्रमाण।"),
                tpl("ni_143a", "20% Interim Compensation (143A)", "২০% অন্তর্বর্তী ক্ষতিপূরণ (১৪৩A)", "20% अंतरिम मुआवजा (143A)", "Sec. 143A NI Act", "Direct accused to pay 20% interim cheque sum.", "২০% অন্তর্বর্তী ক্ষতিপূরণের নির্দেশ।", "20% अंतरिम मुआवजा भुगतान आदेश।"),
                tpl("ni_148", "20% Appellate Deposit (Sec. 148)", "আপিলে ২০% জমা আবেদন (১৪৮)", "अपील में 20% जमा (148)", "Sec. 148 NI Act", "Require minimum 20% deposit pending appeal.", "আপিল চলাকালীন ২০% জমা নিশ্চিত করুন।", "अपील लंबित रहते 20% जमा आदेश।"),
                tpl("ni_147", "Compounding Settlement (147)", "চেক বাউন্স আপস আবেদন (১৪৭)", "चेक बाउंस समझौता (147)", "Sec. 147 NI Act", "Compound offence on full/agreed settlement payment.", "সমঝোতায় অর্থ পরিশোধের পর মামলা নিষ্পত্তি।", "समझौता भुगतान पर वाद निस्तारण।"),
                tpl("ni_condone", "Delay Condonation in Sec. 138", "বিলম্ব মার্জনা (ধারা ১৪২(b))", "विलंब क्षमा (धारा 142(b))", "Proviso to Sec. 142(1)(b) NI Act", "Condone delay in filing cheque bounce complaint.", "যৌক্তিক কারণে মামলা দায়েরে বিলম্ব মার্জনা।", "परिवाद विलंब क्षमा किया जाए।"),
                tpl("ni_205", "Exemption from Personal Presence", "ব্যক্তিগত হাজিরা মওকুফ আবেদন", "व्यक्तिगत उपस्थिति छूट", "Sec. 228 BNSS (CrPC 205)", "Permit appearance through engaged advocate.", "আইনজীবীর মাধ্যমে হাজিরার অনুমতি।", "अधिवक्ता द्वारा उपस्थिति अनुमति।"),
                tpl("ni_stat", "313/351 BNSS Defence Statement", "আসামির আত্মপক্ষ সমর্থন বিবৃতি", "अभियुक्त बचाव कथन", "Sec. 351 BNSS (CrPC 313)", "Place crisp explanation rebutting statutory presumption.", "অনুমান খণ্ডনে সংক্ষিপ্ত আত্মপক্ষ বিবৃতি।", "उपधारणा खंडन हेतु संक्षिप्त कथन।"),
                tpl("ni_stop", "Stop-Payment Legal Rejoinder", "স্টপ-পেমেন্ট পাল্টা নোটিশ", "स्टॉप-पेमेंट प्रत्युत्तर नोटिस", "Sec. 138 NI Act", "Address dishonest stop-payment instructions.", "উদ্দেশ্যপ্রণোদিত স্টপ-পেমেন্টের জবাব।", "स्टॉप-पेमेंट निर्देशों पर प्रत्युत्तर।"),
                tpl("ni_dir", "Company Director Liability Note", "কোম্পানির ডিরেক্টর দায় (১৪১)", "कंपनी निदेशक दायित्व (141)", "Sec. 141 NI Act", "Plead active day-to-day charge & responsibility.", "দৈনন্দিন দায়িত্বে থাকা ডিরেক্টরের বিবরণ।", "प्रभारी निदेशक की भूमिका का कथन।"),
            ),
        ),
        DraftDomainSpec(
            "legal_notices",
            LocalizedText("Legal Notices & Replies", "আইনি নোটিশ ও জবাব", "कानूनी नोटिस एवं जवाब"),
            "Statutory Notices",
            listOf(
                tpl("ln_rec", "Money Recovery Demand Notice", "পাওনা টাকা আদায়ের নোটিশ", "धन वसूली कानूनी नोटिस", "Contract Act / Limitation Act", "Demand unpaid dues with interest within 15 days.", "১৫ দিনের মধ্যে সুদসহ পাওনা পরিশোধের দাবি।", "15 दिन में ब्याज सहित भुगतान।"),
                tpl("ln_sec80", "Sec. 80 CPC Govt. Statutory Notice", "সরকারি দপ্তরে ৮০ CPC নোটিশ", "धारा 80 CPC सरकारी नोटिस", "Sec. 80 CPC 1908", "Serve mandatory 2-month prior notice to Government.", "মামলার পূর্বে ২ মাসের বাধ্যতামূলক নোটিশ।", "वाद पूर्व 2 माह का अनिवार्य नोटिस।"),
                tpl("ln_106", "Tenancy Termination (Sec. 106 TPA)", "ভাড়াটিয়া উচ্ছেদ নোটিশ (১০৬)", "किरायेदारी समाप्ति नोटिस (106)", "Sec. 106 TPA 1882", "Terminate month-to-month lease with 15-day notice.", "১৫ দিনের নোটিশে ভাড়ার চুক্তি বাতিল।", "15 दिन नोटिस से पट्टा समाप्त।"),
                tpl("ln_defam", "Defamation Cease & Desist Notice", "মানহানি বন্ধ ও ক্ষমা চাওয়ার নোটিশ", "मानहानि रोक नोटिस", "BNS 356 / Civil Defamation", "Remove defamatory posts and tender public apology.", "মানহানিকর পোস্ট অপসারণ ও ক্ষমা প্রার্থনা।", "आपत्तिजनक सामग्री हटाएं व क्षमा।"),
                tpl("ln_breach", "Breach of Contract Notice", "চুক্তি ভঙ্গের আইনি নোটিশ", "संविदा भंग कानूनी नोटिस", "Sec. 73–74 Contract Act", "Cure breach or pay liquidated damages.", "চুক্তি পূরণ অথবা ক্ষতিপূরণ প্রদান।", "भंग सुधारें अथवा क्षतिपूर्ति दें।"),
                tpl("ln_builder", "Builder Delay / RERA Refund Notice", "ফ্ল্যাট হস্তান্তরে বিলম্ব নোটিশ", "बिल्डर देरी / रिफंड नोटिस", "RERA 2016 / CPA 2019", "Hand over possession or refund with statutory interest.", "ফ্ল্যাট হস্তান্তর অথবা সুদসহ অর্থ ফেরত।", "कब्जा सौंपें या ब्याज सहित रिफंड।"),
                tpl("ln_emp", "Wrongful Termination / Dues Notice", "অন্যায় চাকরিচ্যুতি ও বকেয়া নোটিশ", "अवैध बर्खास्तगी नोटिस", "Labour / Contract Law", "Release unpaid salary, notice pay & experience letter.", "বকেয়া বেতন ও অভিজ্ঞতা সনদ প্রদান।", "बकाया वेतन व प्रमाणपत्र जारी करें।"),
                tpl("ln_ip", "Trademark / Copyright Infringement", "ট্রেডমার্ক / কপিরাইট লঙ্ঘন নোটিশ", "ट्रेडमार्क / कॉपीराइट नोटिस", "Trade Marks Act / Copyright Act", "Cease unauthorized mark/content use immediately.", "অননুমোদিত ব্যবহার অবিলম্বে বন্ধ করুন।", "अवैध उपयोग तुरंत बंद करें।"),
                tpl("ln_arb", "Arbitration Invocation Notice (21)", "সালিসি শুরুর নোটিশ (ধারা ২১)", "मध्यस्थता आमंत्रण नोटिस (21)", "Sec. 21 Arbitration Act 1996", "Propose panel of arbitrators to resolve dispute.", "বিরোধ নিষ্পত্তিতে সালিসকারীর নাম প্রস্তাব।", "मध्यस्थ नियुक्त करने का प्रस्ताव।"),
                tpl("ln_div", "Matrimonial Legal Notice", "পারিবারিক / দাম্পত্য আইনি নোটিশ", "पारिवारिक कानूनी नोटिस", "Family Law / HMA", "Resolve marital discord amicably or face proceedings.", "আপস মীমাংসা অথবা আইনি ব্যবস্থা।", "सौहार्दपूर्ण समाधान अन्यथा कार्यवाही।"),
                tpl("ln_gen_reply", "Generic Legal Notice Reply", "সাধারণ আইনি নোটিশের জবাব", "सामान्य कानूनी नोटिस जवाब", "Applicable Civil / Commercial Law", "Deny unfounded claims and reserve full legal rights.", "ভিত্তিহীন দাবি অস্বীকার ও অধিকার সংরক্ষণ।", "आधारहीन दावों का खंडन।"),
                tpl("ln_consumer", "Pre-Complaint Consumer Notice", "ক্রেতা সুরক্ষা পূর্ব নোটিশ", "उपभोक्ता पूर्व नोटिस", "CPA 2019", "Rectify defect/deficiency within 14 days.", "১৪ দিনের মধ্যে ত্রুটি সংশোধনের দাবি।", "14 दिन में कमी दूर करने की मांग।"),
            ),
        ),
        DraftDomainSpec(
            "contracts",
            LocalizedText("Contracts & Agreements", "চুক্তিপত্র ও বাণিজ্যিক দলিল", "अनुबंध एवं वाणिज्यिक करार"),
            "Contract Act 1872",
            listOf(
                tpl("c_nda", "Non-Disclosure Agreement (NDA)", "গোপনীয়তা চুক্তি (NDA)", "गोपनीयता अनुबंध (NDA)", "Sec. 10 & 27 Contract Act", "Protect confidential business info & trade secrets.", "গোপনীয় তথ্য ও ব্যবসায়িক রহস্য সুরক্ষা।", "गोपनीय सूचना संरक्षण अनुबंध।"),
                tpl("c_mou", "Memorandum of Understanding (MoU)", "সমঝোতা স্মারক (MoU)", "समझौता ज्ञापन (MoU)", "Indian Contract Act 1872", "Set collaborative framework, milestones & exclusivity.", "সহযোগিতার কাঠামো ও লক্ষ্য নির্ধারণ।", "सहयोग ढांचा एवं लक्ष्य निर्धारित।"),
                tpl("c_service", "Service / Consultancy Agreement", "সেবা / পরামর্শ চুক্তি", "सेवा / परामर्श अनुबंध", "Contract Act / GST Act", "Define scope of work, fee milestones, IP & indemnity.", "কাজের পরিধি, পারিশ্রমিক ও দায়মুক্তি শর্ত।", "कार्य क्षेत्र, शुल्क एवं क्षतिपूर्ति।"),
                tpl("c_emp", "Employment Offer & Contract", "নিয়োগ ও চাকরির চুক্তিপত্র", "नियुक्ति एवं रोजगार अनुबंध", "Labour Codes / Contract Act", "Specify CTC, probation, confidentiality & notice period.", "বেতন, প্রবেশন ও নোটিশ মেয়াদ।", "वेतन, परिवीक्षा एवं नोटिस अवधि।"),
                tpl("c_partner", "Partnership Deed (Standard)", "অংশীদারি ব্যবসায়িক দলিল", "साझेदारी विलेख", "Indian Partnership Act 1932", "Fix profit/loss ratio, capital, banking & dissolution.", "লাভ-ক্ষতি অনুপাত, মূলধন ও বিলুপ্তির নিয়ম।", "लाभ-हानि अनुपात एवं पूंजी शर्तें।"),
                tpl("c_loan", "Private Friendly Loan Agreement", "ব্যক্তিগত ঋণ চুক্তিপত্র", "निजी ऋण अनुबंध", "Contract Act / Stamp Act", "Record loan amount, repayment schedule & security.", "ঋণের পরিমাণ, পরিশোধের সূচি ও জামানত।", "ऋण राशि व पुनर्भुगतान अनुसूची।"),
                tpl("c_prom", "Promissory Note (On Demand)", "চাহিবামাত্র প্রমিসরি নোট", "वचन पत्र (प्रोनोट)", "Sec. 4 NI Act 1881", "Unconditional undertaking to repay principal with interest.", "সুদসহ আসল পরিশোধের শর্তহীন অঙ্গীকার।", "ब्याज सहित भुगतान का वचन।"),
                tpl("c_indem", "Indemnity Bond / Undertaking", "দায়মুক্তি বন্ড / অঙ্গীকারপত্র", "क्षतिपूर्ति बंधपत्र", "Sec. 124 Contract Act", "Hold harmless against third-party claims or losses.", "তৃতীয় পক্ষের দাবি ও ক্ষতি থেকে সুরক্ষা।", "तृतीय पक्ष दावों से सुरक्षा।"),
                tpl("c_settle", "Full & Final Settlement Deed", "চূড়ান্ত আপস ও নিষ্পত্তি দলিল", "पूर्ण एवं अंतिम समझौता", "Mediation / Contract Act", "Close all pending disputes permanently upon consideration.", "প্রতিদানের বিনিময়ে সকল বিরোধ চূড়ান্ত সমাপ্তি।", "समस्त विवादों का अंतिम समापन।"),
                tpl("c_vendor", "Supply / Vendor Agreement", "সরবরাহকারী চুক্তিপত্র", "आपूर्ति / विक्रेता अनुबंध", "Sale of Goods Act 1930", "Define delivery timelines, QC, invoicing & warranty.", "সরবরাহ সময়সীমা, মান ও ওয়ারেন্টি।", "डिलीवरी समय, गुणवत्ता व वारंटी।"),
                tpl("c_fran", "Franchise / Distribution Deed", "ফ্র্যাঞ্চাইজি / ডিস্ট্রিবিউশন চুক্তি", "फ्रेंचाइजी / वितरण करार", "Contract Act / TM Act", "Grant territorial rights, royalties & brand compliance.", "এলাকাভিত্তিক অধিকার ও রয়্যালটি শর্ত।", "क्षेत्रीय अधिकार व रॉयल्टी।"),
                tpl("c_jv", "Joint Venture Agreement", "যৌথ উদ্যোগ চুক্তিপত্র (JV)", "संयुक्त उद्यम अनुबंध", "Contract Act / Companies Act", "Govern governance, voting rights & exit deadlock.", "পরিচালনা, ভোটাধিকার ও প্রস্থান নিয়ম।", "शासन, मतदान एवं निकास नियम।"),
            ),
        ),
        DraftDomainSpec(
            "conveyancing",
            LocalizedText("Property, Sale, Gift & Lease", "সম্পত্তি, বিক্রয়, দান ও ভাড়া", "संपत्ति, विक्रय, दान एवं पट्टा"),
            "TPA 1882 / Reg. Act",
            listOf(
                tpl("p_sale_ag", "Agreement for Sale (Property)", "বিক্রয় চুক্তিপত্র (বায়নানামা)", "विक्रय करार (बयाना नामा)", "Sec. 54 TPA 1882", "Record earnest money, completion period & title warranty.", "বায়নার টাকা, মেয়াদ ও নিষ্কণ্টক মালিকানা।", "बयाना राशि व स्वामित्व वारंटी।"),
                tpl("p_sale_deed", "Absolute Sale Deed (Draft)", "বিক্রয় দলিল / সাফ কবলা খসড়া", "पूर्ण विक्रय विलेख", "Sec. 54 TPA / Reg. Act", "Convey absolute right, title & possession for consideration.", "মূল্যের বিনিময়ে পূর্ণ স্বত্ব ও দখল হস্তান্তর।", "प्रतिफल पर पूर्ण स्वत्व अंतरण।"),
                tpl("p_gift", "Gift Deed (Immovable Property)", "দানপত্র দলিল (স্থাবর সম্পত্তি)", "दान पत्र (अचल संपत्ति)", "Sec. 122–123 TPA 1882", "Transfer property voluntarily without consideration.", "বিনা মূল্যে স্বেচ্ছায় ও ২ সাক্ষীসহ দান।", "बिना प्रतिफल स्वैच्छिक दान।"),
                tpl("p_res_lease", "Residential Rent / Lease Deed", "বাসাবাড়ি ভাড়ার চুক্তিপত্র", "आवासीय किराया / पट्टा विलेख", "Sec. 105–107 TPA", "11-month / long-term tenancy, deposit & lock-in.", "ভাড়ার মেয়াদ, জামানত ও খালি করার নিয়ম।", "किराया अवधि, सुरक्षा जमा व शर्तें।"),
                tpl("p_comm_lease", "Commercial Shop / Office Lease", "বাণিজ্যিক দোকান / অফিস ভাড়া", "वाणिज्यिक दुकान / ऑफिस पट्टा", "Sec. 107 TPA 1882", "Fit-out, escalation, GST, sub-letting & termination.", "ভাড়া বৃদ্ধি, GST ও চুক্তি সমাপ্তির শর্ত।", "किराया वृद्धि, GST एवं समाप्ति।"),
                tpl("p_ll", "Leave & License Agreement", "লিভ অ্যান্ড লাইসেন্স চুক্তি", "लीव एंड लाइसेंस करार", "Indian Easements Act Sec. 52", "Permissive occupation without creating tenancy rights.", "ভাড়াটিয়া স্বত্ব ব্যতীত অস্থায়ী ব্যবহারের অনুমতি।", "बिना किरायेदारी के अस्थायी अनुमति।"),
                tpl("p_rel", "Release / Relinquishment Deed", "দাবিত্যাগ / স্বত্ব ত্যাগ দলিল", "त्याग पत्र / रिलीज डीड", "Registration Act Sec. 17", "Release undivided co-sharer right in ancestral property.", "পৈতৃক সম্পত্তিতে অংশীদারের স্বত্ব ত্যাগ।", "पैतृक संपत्ति में अंश का त्याग।"),
                tpl("p_part", "Family Partition Deed", "পারিবারিক বণ্টননামা দলিল", "पारिवारिक बंटवारा विलेख", "Partition / Stamp Act", "Allocate distinct schedules by metes & bounds.", "সীমানা ও তফসিলসহ সুনির্দিষ্ট অংশ বণ্টন।", "सीमाओं सहित पृथक अंश आवंटन।"),
                tpl("p_mort", "Simple Mortgage Deed", "বন্ধকী দলিল (সিম্পল মর্টগেজ)", "साधारण बंधक विलेख", "Sec. 58 TPA 1882", "Charge immovable property as collateral for repayment.", "ঋণের জামানত হিসেবে সম্পত্তি বন্ধক।", "ऋण जमानत हेतु संपत्ति बंधक।"),
                tpl("p_dev", "Joint Development Agreement", "যৌথ নির্মাণ / ডেভেলপমেন্ট চুক্তি", "संयुक्त विकास अनुबंध", "TPA / RERA 2016", "Share built-up area between landowner & developer.", "জমি মালিক ও ডেভেলপারের মধ্যে ফ্ল্যাট বণ্টন।", "भूस्वामी व बिल्डर में क्षेत्रफल विभाजन।"),
                tpl("p_surr", "Surrender of Lease / Tenancy", "ভাড়া / ইজারা সমর্পণ দলিল", "पट्टा समर्पण विलेख", "Sec. 111(e) TPA", "Mutually surrender possession & refund deposit.", "জামানত ফেরত সাপেক্ষে দখল হস্তান্তর।", "जमा वापसी सहित कब्जा समर्पण।"),
                tpl("p_rect", "Rectification / Correction Deed", "ভুল সংশোধনী দলিল", "सुधार / शुद्धि विलेख", "Sec. 26 SRA / Reg. Act", "Correct clerical Dag/Khatian/boundary error in deed.", "দাগ/খতিয়ান/সীমানার মুদ্রণ ত্রুটি সংশোধন।", "दाग/खसरा/सीमा लिपिकीय त्रुटि सुधार।"),
            ),
        ),
        DraftDomainSpec(
            "poa",
            LocalizedText("Powers of Attorney (GPA / SPA)", "পাওয়ার অব অ্যাটর্নি (GPA / SPA)", "मुख्तारनामा (GPA / SPA)"),
            "Powers-of-Attorney Act 1882",
            listOf(
                tpl("poa_gen", "General Power of Attorney (GPA)", "সাধারণ পাওয়ার অব অ্যাটর্নি", "सामान्य मुख्तारनामा (GPA)", "Powers-of-Attorney Act 1882", "Authorize management of properties, accounts & offices.", "সম্পত্তি, ব্যাংক ও দাপ্তরিক কাজ পরিচালনার ক্ষমতা।", "संपत्ति व कार्य प्रबंधन अधिकार।"),
                tpl("poa_spec", "Special Power of Attorney (SPA)", "বিশেষ পাওয়ার অব অ্যাটর্নি", "विशेष मुख्तारनामा (SPA)", "Powers-of-Attorney Act 1882", "Authorize one defined transaction or deed registration.", "একটি নির্দিষ্ট দলিল বা কাজের জন্য ক্ষমতা।", "एक विशेष लेनदेन हेतु अधिकार।"),
                tpl("poa_court", "Litigation / Court Appearance POA", "মামলা পরিচালনার পাওয়ার অব অ্যাটর্নি", "वाद संचालन मुख्तारनामा", "Order III R.2 CPC", "Empower attorney to sign pleadings, verify & depose.", "আরজি স্বাক্ষর ও মামলা পরিচালনার ক্ষমতা।", "अभिवचन हस्ताक्षर व पैरवी अधिकार।"),
                tpl("poa_nri", "NRI Overseas Apostilled POA", "প্রবাসী (NRI) পাওয়ার অব অ্যাটর্নি", "प्रवासी भारतीय (NRI) मुख्तारनामा", "Sec. 14 Diplomatic Act / Stamp Act", "Execute abroad before Embassy/Apostille authority.", "বিদেশস্থ দূতাবাস/অ্যাপোস্টিলে সম্পাদনযোগ্য।", "विदेश में दूतावास/एपोस्टिल सत्यापित।"),
                tpl("poa_rev", "Revocation / Cancellation of POA", "পাওয়ার অব অ্যাটর্নি বাতিলপত্র", "मुख्तारनामा निरस्तीकरण", "Sec. 203 Contract Act", "Revoke earlier granted authority with public notice.", "পূর্বে প্রদত্ত ক্ষমতা বাতিল ও বিজ্ঞপ্তি।", "पूर्व प्रदत्त अधिकार निरस्त।"),
                tpl("poa_prop", "Property Management & Rent POA", "বাড়ি ও ভাড়া ব্যবস্থাপনা POA", "संपत्ति व किराया प्रबंधन POA", "POA Act 1882", "Execute leases, collect rent & pay municipal taxes.", "ভাড়া চুক্তি, আদায় ও কর পরিশোধের ক্ষমতা।", "पट्टा निष्पादन, किराया व कर भुगतान।"),
                tpl("poa_bank", "Banking & Locker Operation POA", "ব্যাংকিং ও লকার পরিচালনা POA", "बैंकिंग एवं लॉकर POA", "Banking / POA Act", "Operate specified accounts & handle financial errands.", "নির্দিষ্ট ব্যাংক হিসাব পরিচালনার অনুমতি।", "निर्धारित खाता संचालन अधिकार।"),
                tpl("poa_comp", "Corporate Board Resolution + POA", "কোম্পানি বোর্ড রেজোলিউশন ও POA", "कंपनी बोर्ड प्रस्ताव एवं POA", "Companies Act 2013", "Authorize director/officer for filings & contracts.", "কোম্পানির চুক্তি ও মামলার জন্য ক্ষমতা।", "निदेशक/अधिकारी को अधिकृत करना।"),
                tpl("poa_mut", "Mutation & Land Record POA", "মিউটেশন ও খতিয়ান কাজ POA", "नामांतरण व राजस्व कार्य POA", "POA Act / Land Revenue Rules", "Appear before BL&LRO/Tehsildar for land records.", "ভূমি অফিসে হাজির ও মিউটেশন করার ক্ষমতা।", "राजस्व कार्यालय में नामांतरण अधिकार।"),
                tpl("poa_vehicle", "Vehicle Sale / RTO Transfer POA", "গাড়ি বিক্রয় ও RTO নামজারি POA", "वाहन विक्रय व RTO हस्तांतरण", "MV Act 1988", "Process Form 29/30 & hypothecation removal.", "ফর্ম ২৯/৩০ ও নামজারি সম্পন্ন করার ক্ষমতা।", "फॉर्म 29/30 व हस्तांतरण प्रक्रिया।"),
                tpl("poa_tax", "GST / Income Tax Representation POA", "GST / আয়কর প্রতিনিধিত্ব POA", "GST / आयकर प्रतिनिधित्व POA", "CGST / IT Act 1961", "Represent assessee before tax authorities & tribunals.", "কর কর্তৃপক্ষের সামনে প্রতিনিধিত্বের ক্ষমতা।", "कर अधिकारियों के समक्ष प्रतिनिधित्व।"),
                tpl("poa_med", "Medical / Caregiver Authority", "চিকিৎসা ও পরিচর্যা অধিকারপত্র", "चिकित्सा एवं देखभाल अधिकार", "Healthcare Consent Rules", "Empower family member to manage care & insurance.", "চিকিৎসা ও বীমা পরিচালনার অনুমতি।", "उपचार व बीमा प्रबंधन अधिकार।"),
            ),
        ),
        DraftDomainSpec(
            "notary_aff",
            LocalizedText("Affidavits & Notary Drafts", "হলফনামা ও নোটারি ড্রাফট", "शपथपत्र एवं नोटरी प्रारूप"),
            "Notaries Act 1952 / Oaths Act",
            listOf(
                tpl("n_name", "Name Change / Gazette Affidavit", "নাম পরিবর্তন / গ্যাজেট হলফনামা", "नाम परिवर्तन शपथपत्र", "Notaries Act 1952", "Declare adoption of new name for all official records.", "সরকারি নথিতে নতুন নাম গ্রহণের ঘোষণা।", "नए नाम के अंगीकरण की घोषणा।"),
                tpl("n_same", "One & Same Person Affidavit", "একই ব্যক্তি প্রত্যয়ন হলফনামা", "एक ही व्यक्ति शपथपत्र", "Oaths Act 1969", "Clarify spelling variations across Aadhaar/PAN/Deeds.", "বিভিন্ন নথিতে নামের বানানগত পার্থক্য স্পষ্টকরণ।", "दस्तावेजों में नाम अंतर का स्पष्टीकरण।"),
                tpl("n_lost", "Lost Document / Certificate Aff.", "নথি হারানো হলফনামা", "खोए दस्तावेज का शपथपत्र", "Notaries Act 1952", "Affirm loss of mark-sheet/deed/RC with GD entry.", "জিডি নম্বরসহ মূল নথি হারানোর ঘোষণা।", "GD प्रविष्टि सहित खोने की घोषणा।"),
                tpl("n_addr", "Address & Residence Affidavit", "ঠিকানা ও বসবাস হলফনামা", "पता एवं निवास शपथपत्र", "Oaths Act 1969", "Certify continuous residential address.", "স্থায়ী/বর্তমান বসবাসের ঠিকানা প্রত্যয়ন।", "निवास पते का प्रमाण।"),
                tpl("n_inc", "Annual Family Income Affidavit", "বার্ষিক পারিবারিক আয় হলফনামা", "वार्षिक पारिवारिक आय शपथपत्र", "Notaries Act 1952", "Declare true income for scholarship/legal aid.", "বৃত্তি/আইনি সহায়তার জন্য আয় ঘোষণা।", "छात्रवृत्ति/सहायता हेतु आय घोषणा।"),
                tpl("n_heir", "Legal Heir / Surviving Member Aff.", "ওয়ারিশান / উত্তরাধিকার হলফনামা", "कानूनी वारिस शपथपत्र", "Succession Laws", "List surviving Class-I legal heirs after demise.", "মৃত্যুর পর বৈধ উত্তরাধিকারীদের তালিকা।", "मृतक के वैध वारिसों की सूची।"),
                tpl("n_gap", "Education / Employment Gap Aff.", "পড়াশোনা / চাকরির বিরতি হলফনামা", "शिक्षा / रोजगार अंतराल शपथपत्र", "Oaths Act 1969", "Explain bona fide gap period without adverse record.", "বিরতির যৌক্তিক কারণ ঘোষণা।", "अंतराल का सद्भाविक कारण।"),
                tpl("n_noc", "No Objection Certificate (NOC)", "অনাপত্তি পত্র (NOC হলফনামা)", "अनापत्ति प्रमाणपत्र (NOC)", "Notaries Act 1952", "Grant owner's consent for business/GST/utility.", "ব্যবসা/GST/সংযোগের জন্য মালিকের সম্মতি।", "व्यापार/GST हेतु स्वामी की सहमति।"),
                tpl("n_unmarr", "Single / Unmarried Status Aff.", "অবিবাহিত সনদ হলফনামা", "अविवाहित स्थिति शपथपत्र", "Oaths Act 1969", "Declare bachelor/single status for visa/service.", "ভিসা/চাকরির জন্য অবিবাহিত ঘোষণা।", "वीज़ा/नौकरी हेतु अविवाहित घोषणा।"),
                tpl("n_marr", "Marriage Registration Joint Aff.", "বিবাহ নিবন্ধন যৌথ হলফনামা", "विवाह पंजीकरण संयुक्त शपथपत्र", "HMA / SMA Rules", "Affirm lawful solemnization, age & consent.", "বৈধ বিবাহ, বয়স ও সম্মতির যৌথ ঘোষণা।", "वैध विवाह, आयु व सहमति घोषणा।"),
                tpl("n_dob", "Date of Birth Declaration Aff.", "জন্মতারিখ ঘোষণা হলফনামা", "जन्मतिथि घोषणा शपथपत्र", "Oaths Act 1969", "Verify accurate date of birth (dd/MM/yyyy).", "সঠিক জন্মতারিখ (dd/MM/yyyy) ঘোষণা।", "सही जन्मतिथि (dd/MM/yyyy) घोषणा।"),
                tpl("n_indem", "Duplicate Share / Bank Claim Aff.", "ব্যাংক দাবি / ডুপ্লিকেট শেয়ার হলফনামা", "बैंक दावा / डुप्लीकेट शेयर शपथपत्र", "Notaries Act 1952", "Indemnify bank/company upon release of funds.", "অর্থ/শেয়ার প্রদানে দায়মুক্তি অঙ্গীকার।", "राशि/शेयर भुगतान पर क्षतिपूर्ति।"),
            ),
        ),
        DraftDomainSpec(
            "writs",
            LocalizedText("Writs & Constitutional (226/32)", "রিট ও সাংবিধানিক (২২৬/৩২)", "रिट एवं संवैधानिक (226/32)"),
            "Constitution of India",
            listOf(
                tpl("w_mand", "Writ of Mandamus (Art. 226)", "ম্যান্ডামাস রিট (অনুচ্ছেদ ২২৬)", "परमादेश रिट (अनुच्छेद 226)", "Art. 226 Constitution", "Direct public authority to perform statutory duty.", "সরকারি কর্তৃপক্ষকে আইনি কর্তব্য পালনের নির্দেশ।", "लोक प्राधिकारी को कर्तव्य पालन निर्देश।"),
                tpl("w_cert", "Writ of Certiorari (Art. 226)", "সার্টিওরারি রিট (আদেশ বাতিল)", "उत्प्रेषण रिट", "Art. 226 Constitution", "Quash jurisdictional/perverse quasi-judicial order.", "এক্তিয়ারবহির্ভূত আদেশ বাতিল।", "त्रुटिपूर्ण आदेश निरस्तीकरण।"),
                tpl("w_hab", "Writ of Habeas Corpus", "হেবিয়াস কর্পাস (মুক্তি রিট)", "बंदी प्रत्यक्षीकरण रिट", "Art. 226 / 32 Constitution", "Produce illegally detained person forthwith.", "অবৈধভাবে আটক ব্যক্তিকে অবিলম্বে হাজির করুন।", "अवैध निरुद्ध व्यक्ति को प्रस्तुत करें।"),
                tpl("w_proh", "Writ of Prohibition", "প্রহিবিশন রিট (এক্তিয়ার রোধ)", "प्रतिषेध रिट", "Art. 226 Constitution", "Restrain inferior tribunal exceeding jurisdiction.", "অধস্তন ট্রাইব্যুনালের অতি-এক্তিয়ার রোধ।", "अधिकारातीत कार्यवाही रोकें।"),
                tpl("w_quo", "Writ of Quo Warranto", "কো-ওয়ারেন্টো রিট", "अधिकार-पृच्छा रिट", "Art. 226 Constitution", "Challenge unlawful usurpation of public office.", "অবৈধভাবে সরকারি পদে আসীন ব্যক্তিকে চ্যালেঞ্জ।", "अवैध लोक पद धारण को चुनौती।"),
                tpl("w_227", "Supervisory Petition (Art. 227)", "তত্ত্বাবধানমূলক আবেদন (২২৭)", "अधीक्षण याचिका (अनुच्छेद 227)", "Art. 227 Constitution", "Correct glaring procedural error of civil court.", "অধস্তন আদালতের গুরুতর পদ্ধতিগত ত্রুটি সংশোধন।", "अधीनस्थ न्यायालय की त्रुटि सुधार।"),
                tpl("w_pil", "Public Interest Litigation (PIL)", "জনস্বার্থ মামলা (PIL)", "जनहित याचिका (PIL)", "Art. 226 / 32 Constitution", "Redress public injury, civic rights or ecology.", "জনস্বার্থ, নাগরিক অধিকার ও পরিবেশ রক্ষা।", "जनहित, नागरिक अधिकार व पर्यावरण।"),
                tpl("w_police", "Police Inaction / Protection Writ", "পুলিশি নিষ্ক্রিয়তা ও সুরক্ষা রিট", "पुलिस निष्क्रियता / सुरक्षा रिट", "Art. 21 & 226 Constitution", "Ensure life/liberty protection & lawful enquiry.", "জীবন-নিরাপত্তা ও নিরপেক্ষ তদন্তের নির্দেশ।", "सुरक्षा एवं निष्पक्ष जांच का निर्देश।"),
                tpl("w_slp_civ", "Civil SLP Draft (Art. 136 SC)", "সিভিল SLP খসড়া (সুপ্রিম কোর্ট)", "दीवानी SLP (अनुच्छेद 136)", "Art. 136 Constitution / SC Rules", "Seek special leave against High Court decree/order.", "হাইকোর্টের আদেশের বিরুদ্ধে বিশেষ অনুমতি।", "उच्च न्यायालय आदेश विरुद्ध विशेष अनुमति।"),
                tpl("w_slp_crl", "Criminal SLP Draft (Art. 136 SC)", "ক্রিমিনাল SLP খসড়া (সুপ্রিম কোর্ট)", "फौजदारी SLP (अनुच्छेद 136)", "Art. 136 Constitution / SC Rules", "Challenge High Court conviction/bail refusal.", "হাইকোর্টের সাজা/জামিন নামঞ্জুর চ্যালেঞ্জ।", "दोषसिद्धि/ज़मानत अस्वीकृति चुनौती।"),
                tpl("w_32", "Article 32 Fundamental Rights Pet.", "অনুচ্ছেদ ৩২ মৌলিক অধিকার রিট", "अनुच्छेद 32 मूल अधिकार रिट", "Art. 32 Constitution", "Enforce violated Fundamental Rights directly in SC.", "মৌলিক অধিকার রক্ষায় সরাসরি সুপ্রিম কোর্টে রিট।", "मूल अधिकार प्रवर्तन हेतु सर्वोच्च न्यायालय।"),
                tpl("w_cont", "Contempt Writ Petition (Art. 215)", "হাইকোর্ট আদালত অবমাননা আবেদন", "उच्च न्यायालय अवमानना याचिका", "Art. 215 & Contempt Act 1971", "Punish willful disobedience of writ direction.", "রিট আদেশ অমান্যের বিরুদ্ধে ব্যবস্থা।", "रिट आदेश अवहेलना पर कार्रवाई।"),
            ),
        ),
        DraftDomainSpec(
            "consumer",
            LocalizedText("Consumer Commission (CPA 2019)", "ক্রেতা সুরক্ষা কমিশন", "उपभोक्ता आयोग (CPA 2019)"),
            "CPA 2019",
            listOf(
                tpl("con_def", "Deficiency of Service Complaint", "সেবায় ত্রুটির অভিযোগ", "सेवा में कमी परिवाद", "Sec. 35 CPA 2019", "Refund consideration with interest & mental agony.", "সুদ ও মানসিক কষ্টের ক্ষতিপূরণসহ ফেরত।", "ब्याज व मानसिक क्षतिपूर्ति सहित रिफंड।"),
                tpl("con_med", "Medical Negligence Complaint", "চিকিৎসা অবহেলার অভিযোগ", "चिकित्सा लापरवाही परिवाद", "Sec. 35 CPA 2019", "Award compensation for negligent medical care.", "চিকিৎসা অবহেলায় ক্ষতিপূরণ দাবি।", "लापरवाह उपचार पर मुआवजा।"),
                tpl("con_bld", "Builder / Flat Delay Complaint", "ফ্ল্যাট হস্তান্তরে বিলম্ব অভিযোগ", "बिल्डर देरी परिवाद", "Sec. 35 / 47 CPA 2019", "Hand over flat or refund with 9–12% interest.", "ফ্ল্যাট বা সুদসহ অর্থ ফেরত।", "फ्लैट या ब्याज सहित रिफंड।"),
                tpl("con_ins", "Insurance Claim Repudiation", "বীমা দাবি বাতিলের বিরুদ্ধে অভিযোগ", "बीमा दावा अस्वीकृति परिवाद", "Sec. 35 CPA 2019", "Set aside wrongful repudiation & release claim.", "অন্যায় বাতিল রদ ও বীমার টাকা প্রদান।", "दावा अस्वीकृति निरस्त कर भुगतान।"),
                tpl("con_bank", "Bank Fraud / Unauthorized Debit", "ব্যাংক প্রতারণা ও টাকা কাটার অভিযোগ", "बैंक धोखाधड़ी परिवाद", "Sec. 35 CPA / RBI Circular", "Re-credit unauthorized digital debit with interest.", "অবৈধভাবে কাটা টাকা সুদসহ ফেরত।", "अनधिकृत कटौती ब्याज सहित वापस।"),
                tpl("con_ecom", "E-Commerce Defective Product", "অনলাইন ক্রয়ে ত্রুটিপূর্ণ পণ্যের অভিযোগ", "ई-कॉमर्स दोषपूर्ण उत्पाद", "Sec. 35 / Product Liability", "Replace defective item & pay litigation costs.", "ত্রুটিপূর্ণ পণ্য বদল ও মামলার খরচ।", "उत्पाद बदलाव व वाद खर्च।"),
                tpl("con_veh", "Defective Vehicle / Auto Claim", "ত্রুটিপূর্ণ গাড়ির ক্ষতিপূরণ দাবি", "दोषपूर्ण वाहन दावा", "Sec. 84–86 CPA 2019", "Replace lemon vehicle / refund purchase price.", "গাড়ি প্রতিস্থাপন বা মূল্য ফেরত।", "वाहन बदलाव या मूल्य वापसी।"),
                tpl("con_app", "First Appeal to State Commission", "রাজ্য কমিশনে প্রথম আপিল", "राज्य आयोग में प्रथम अपील", "Sec. 41 CPA 2019", "Challenge District Commission order within 45 days.", "৪৫ দিনের মধ্যে জেলা কমিশনের আদেশে আপিল।", "45 दिन में जिला आयोग आदेश पर अपील।"),
                tpl("con_exec", "Consumer Execution App. (Sec. 71/72)", "কমিশনের আদেশ জারি আবেদন", "आयोग आदेश निष्पादन आवेदन", "Sec. 71–72 CPA 2019", "Enforce decree or invoke Sec. 72 penal sanction.", "আদেশ কার্যকর ও ৭২ ধারায় দণ্ড ব্যবস্থা।", "आदेश लागू व धारा 72 कार्रवाई।"),
                tpl("con_ws", "Opposite Party Written Version", "বিপরীত পক্ষের লিখিত জবাব", "विपक्षी लिखित संस्करण", "Sec. 38(3) CPA 2019", "File written version within strict 30+15 day cap.", "৩০+১৫ দিনের সময়সীমায় লিখিত জবাব।", "30+15 दिन के भीतर लिखित उत्तर।"),
                tpl("con_cond", "Condonation of Delay (Sec. 69)", "বিলম্ব মার্জনা (ধারা ৬৯)", "विलंब क्षमा (धारा 69)", "Sec. 69(2) CPA 2019", "Condone filing beyond 2-year limitation period.", "২ বছরের বেশি বিলম্বের মার্জনা।", "2 वर्ष उपरांत विलंब क्षमा।"),
                tpl("con_rev", "Consumer Review / Revision Pet.", "ক্রেতা কমিশন রিভিউ / রিভিশন", "उपभोक्ता पुनर्विलोकन याचिका", "Sec. 40 / 58 CPA 2019", "Correct apparent error on face of record.", "নথিতে স্পষ্ট ত্রুটি সংশোধন।", "अभिलेख पर स्पष्ट त्रुटि सुधार।"),
            ),
        ),
        DraftDomainSpec(
            "mact",
            LocalizedText("Motor Accident Claims (MACT)", "মোটর দুর্ঘটনা দাবি (MACT)", "मोटर दुर्घटना दावा (MACT)"),
            "MV Act 1988",
            listOf(
                tpl("m_death", "Fatal Accident Claim (Sec. 166)", "মৃত্যুজনিত ক্ষতিপূরণ দাবি (১৬৬)", "मृत्यु दावा याचिका (166)", "Sec. 166 MV Act 1988", "Award dependency loss, consortium & estate heads.", "নির্ভরশীলতা ও প্রচলিত ভাতাসহ ক্ষতিপূরণ।", "आश्रित हानि व अन्य मद मुआवजा।"),
                tpl("m_inj", "Permanent Disability Injury Claim", "আঘাত ও পঙ্গুত্ব ক্ষতিপূরণ দাবি", "स्थायी अपंगता दावा", "Sec. 166 MV Act 1988", "Claim medical bills, loss of earning & pain/suffering.", "চিকিৎসা খরচ ও আয়হানির ক্ষতিপূরণ।", "चिकित्सा व्यय व आय हानि।"),
                tpl("m_164", "No-Fault Fixed Claim (Sec. 164)", "নো-ফল্ট নির্দিষ্ট দাবি (১৬৪)", "नो-फॉल्ट निश्चित दावा (164)", "Sec. 164 MV Act (2019 Amend.)", "Claim ₹5L death / ₹2.5L grievous hurt without fault.", "₹৫ লক্ষ (মৃত্যু) / ₹২.৫ লক্ষ (গুরুতর আঘাত)।", "₹5 लाख मृत्यु / ₹2.5 लाख अपंगता।"),
                tpl("m_hit", "Hit-and-Run Solatium Claim", "হিট অ্যান্ড রান সরকারি ক্ষতিপূরণ", "हिट एंड रन दावा", "Sec. 161 MV Act", "Seek statutory solatium from Collector/GIC fund.", "অজ্ঞাত গাড়ির দুর্ঘটনায় সরকারি অনুদান।", "अज्ञात वाहन दुर्घटना में मुआवजा।"),
                tpl("m_ws_ins", "Insurer Written Statement", "বীমা কোম্পানির লিখিত জবাব", "बीमा कंपनी लिखित कथन", "Sec. 149 / 170 MV Act", "Raise policy breach, DL & contributory negligence.", "লাইসেন্স/পলিসি শর্ত ভঙ্গের আপত্তি।", "पॉलिसी व ड्राइविंग लाइसेंस आपत्ति।"),
                tpl("m_ws_own", "Owner / Driver Defence Reply", "গাড়ির মালিক / চালকের জবাব", "वाहन स्वामी / चालक जवाब", "Sec. 166 MV Act", "Establish valid policy, permit & non-negligence.", "বৈধ বীমা ও নির্দোষ চালনার প্রমাণ।", "वैध बीमा व निर्दोष होने का बचाव।"),
                tpl("m_enh", "Appeal for Enhancement (Sec. 173)", "ক্ষতিপূরণ বৃদ্ধির আপিল (১৭৩)", "मुआवजा वृद्धि अपील (173)", "Sec. 173 MV Act", "Apply correct Pranay Sethi future prospects & multiplier.", "সঠিক মাল্টিপ্লায়ারে ক্ষতিপূরণ বৃদ্ধি।", "उचित गुणक अनुसार राशि वृद्धि।"),
                tpl("m_payrec", "Pay & Recover Direction Plea", "বীমা কর্তৃক প্রদান ও আদায় আবেদন", "भुगतान एवं वसूली आदेश", "National Insurance v. Swaran Singh", "Direct insurer to satisfy award & recover from owner.", "আগে বীমা প্রদান ও পরে মালিকের নিকট আদায়।", "बीमा भुगतान एवं स्वामी से वसूली।"),
                tpl("m_with", "Award Withdrawal / FD Release", "ক্ষতিপূরণের টাকা / FD তোলার আবেদন", "मुआवजा / FD मुक्ति आवेदन", "MACT Rules", "Release matured FD for education/medical/housing.", "শিক্ষা/চিকিৎসায় FD অর্থ মুক্তি।", "शिक्षा/उपचार हेतु FD राशि मुक्ति।"),
                tpl("m_add", "Addition of Legal Heirs (O.22)", "আইনি ওয়ারিশ সংযোজন আবেদন", "कानूनी वारिस जोड़ने का आवेदन", "Order XXII CPC / MACT", "Substitute heirs upon demise of claimant/owner.", "বাদী বা মালিকের মৃত্যুতে ওয়ারিশ সংযোজন।", "मृत्यु उपरांत वारिसों का प्रतिस्थापन।"),
                tpl("m_lok", "Lok Adalat Settlement Memo", "লোক আদালতে আপস স্মারক", "लोक अदालत समझौता ज्ञापन", "LSA Act 1987", "Settle claim amicably for lump-sum award.", "এককালীন অর্থে দ্রুত আপস নিষ্পত্তি।", "एकमुश्त राशि में त्वरित समझौता।"),
                tpl("m_calc", "Multiplier Calculation Schedule", "মাল্টিপ্লায়ার ও ক্ষতিপূরণ চার্ট", "गुणक एवं मुआवजा गणना पत्र", "Sarla Verma / Pranay Sethi", "Itemized income, deduction, prospects & interest table.", "আয়, খরচ ও সুদের বিস্তারিত হিসাব।", "आय, कटौती व ब्याज की तालिका।"),
            ),
        ),
        DraftDomainSpec(
            "labour_service",
            LocalizedText("Labour, Service & Employment", "শ্রম, চাকরি ও সার্ভিস মামলা", "श्रम, सेवा एवं रोजगार"),
            "Labour Codes / Art. 311",
            listOf(
                tpl("ls_term", "Wrongful Dismissal Claim", "অন্যায় চাকরিচ্যুতি ও পুনর্বহাল", "अवैध बर्खास्तगी दावा", "Industrial Disputes Act / Code", "Reinstate workman with full back wages.", "পূর্ণ বকেয়া বেতনসহ চাকরিতে পুনর্বহাল।", "पूर्ण बकाया वेतन सहित बहाली।"),
                tpl("ls_grat", "Gratuity Recovery App. (Form N)", "গ্র্যাচুইটি আদায়ের আবেদন", "ग्रेच्युटी वसूली आवेदन", "Payment of Gratuity Act 1972", "Award unpaid gratuity with 10% statutory interest.", "১০% সুদসহ বকেয়া গ্র্যাচুইটি প্রদান।", "10% ब्याज सहित ग्रेच्युटी भुगतान।"),
                tpl("ls_wage", "Unpaid Salary / Wages Claim", "বকেয়া বেতন আদায় আবেদন", "बकाया वेतन दावा", "Payment of Wages Act", "Direct employer to disburse pending salary dues.", "বকেয়া বেতন দ্রুত পরিশোধের নির্দেশ।", "बकाया वेतन भुगतान आदेश।"),
                tpl("ls_cat", "CAT / SAT Original Application", "CAT / SAT মূল আবেদন (OA)", "CAT / SAT मूल आवेदन", "Admin. Tribunals Act 1985", "Challenge illegal transfer, seniority or promotion bar.", "অবৈধ বদলি বা পদোন্নতি বঞ্চনা চ্যালেঞ্জ।", "अवैध तबादला/पदोन्नति चुनौती।"),
                tpl("ls_susp", "Revocation of Suspension Plea", "সাময়িক বরখাস্ত বাতিল আবেদন", "निलंबन निरस्तीकरण आवेदन", "Art. 311 / Service Rules", "Lift prolonged suspension & pay subsistence allowance.", "দীর্ঘ বরখাস্ত প্রত্যাহার ও খোরাকি ভাতা।", "निलंबन समाप्त व निर्वाह भत्ता।"),
                tpl("ls_enq", "Departmental Enquiry Reply", "বিভাগীয় তদন্তের কারণ দর্শানো", "विभागीय जांच कारण बताओ जवाब", "CCA Rules / Natural Justice", "Refute charge-memo & demand relied documents.", "অভিযোগ অস্বীকার ও নথি সরবরাহের দাবি।", "आरोप खंडन व दस्तावेज मांग।"),
                tpl("ls_pf", "EPF / ESI Non-Deposit Complaint", "PF / ESI জমা না দেওয়ার অভিযোগ", "PF / ESI जमा न होने की शिकायत", "EPF Act 1952 / ESI Act 1948", "Initiate Sec. 7A enquiry and penal recovery.", "ধারা ৭A তদন্ত ও বকেয়া আদায়।", "धारा 7A जांच एवं वसूली।"),
                tpl("ls_posh", "POSH Internal Committee Complaint", "কর্মক্ষেত্রে যৌন হয়রানি (POSH)", "कार्यस्थल उत्पीड़न शिकायत (POSH)", "POSH Act 2013", "Conduct impartial IC enquiry & interim protection.", "নিরপেক্ষ তদন্ত ও অন্তর্বর্তী সুরক্ষা।", "निष्पक्ष जांच व अंतरिम सुरक्षा।"),
                tpl("ls_mat", "Maternity Benefit Claim", "মাতৃত্বকালীন ছুটির সুবিধা দাবি", "मातृत्व लाभ दावा", "Maternity Benefit Act 1961", "Release paid maternity leave & medical bonus.", "সবেতন মাতৃত্ব ছুটি ও ভাতা প্রদান।", "सवेतन मातृत्व अवकाश व बोनस।"),
                tpl("ls_pens", "Pension & Retiral Dues Writ", "পেনশন ও অবসরকালীন পাওনা রিট", "पेंशन व सेवानिवृत्ति बकाया रिट", "Art. 226 / Pension Rules", "Release withheld pension, PF & leave encashment.", "আটকে থাকা পেনশন ও ভাতা মুক্তি।", "रुकी पेंशन व बकाया भुगतान।"),
                tpl("ls_comp", "Workmen's Compensation Claim", "কর্মক্ষেত্রে দুর্ঘটনা ক্ষতিপূরণ", "कर्मचारी मुआवजा दावा", "Employees' Compensation Act 1923", "Award statutory injury/death compensation.", "আইনসম্মত দুর্ঘটনা ক্ষতিপূরণ প্রদান।", "वैधानिक दुर्घटना मुआवजा।"),
                tpl("ls_conc", "Conciliation Settlement Memo", "শ্রম সালিস সমঝোতা স্মারক", "समझौता ज्ञापन (श्रम)", "ID Act Sec. 12(3)", "Record bipartite wage/dispute settlement.", "বেতন বা বিরোধের দ্বিপাক্ষিক সমঝোতা।", "वेतन/विवाद का द्विपक्षीय समझौता।"),
            ),
        ),
        DraftDomainSpec(
            "corporate_nclt",
            LocalizedText("Corporate, NCLT & Insolvency", "কর্পোরেট, NCLT ও দেউলিয়া আইন", "कॉर्पोरेट, NCLT एवं दिवाला"),
            "Companies Act / IBC 2016",
            listOf(
                tpl("ibc_s8", "IBC Sec. 8 Operational Demand", "IBC ধারা ৮ ডিমান্ড নোটিশ", "IBC धारा 8 मांग नोटिस", "Sec. 8 IBC 2016", "Demand unpaid operational debt within 10 days.", "১০ দিনের মধ্যে ব্যবসায়িক ঋণ পরিশোধ।", "10 दिन में परिचालन ऋण भुगतान।"),
                tpl("ibc_s9", "IBC Sec. 9 Insolvency Petition", "IBC ধারা ৯ দেউলিয়া আবেদন", "IBC धारा 9 दिवाला याचिका", "Sec. 9 IBC 2016", "Initiate CIRP against defaulting corporate debtor.", "ঋণখেলাপি কোম্পানির বিরুদ্ধে CIRP শুরু।", "CIRP कार्यवाही प्रारंभ करें।"),
                tpl("ibc_s7", "IBC Sec. 7 Financial Creditor", "IBC ধারা ৭ আর্থিক ঋণদাতা আবেদন", "IBC धारा 7 वित्तीय ऋणदाता", "Sec. 7 IBC 2016", "Admit corporate insolvency for financial default.", "আর্থিক ঋণখেলাপে দেউলিয়া প্রক্রিয়া।", "वित्तीय चूक पर दिवाला प्रक्रिया।"),
                tpl("ibc_rep", "Reply — Pre-Existing Dispute", "পূর্ব-বিদ্যমান বিরোধের জবাব", "पूर्व-विद्यमान विवाद जवाब", "Sec. 8(2) & 9(5)(ii)(d) IBC", "Dismiss IBC plea citing genuine pre-existing dispute.", "পূর্ব বিরোধের ভিত্তিতে আবেদন খারিজ।", "पूर्व विवाद होने से आवेदन खारिज।"),
                tpl("co_241", "Oppression & Mismanagement (241)", "শেয়ারহোল্ডার নিপীড়ন (২৪১/২৪২)", "उत्पीड़न एवं कुप्रबंधन (241)", "Sec. 241–242 Companies Act", "Protect minority shareholders & supersede board.", "সংখ্যালঘু শেয়ারহোল্ডারদের অধিকার রক্ষা।", "अल्पमत शेयरधारकों की सुरक्षा।"),
                tpl("co_252", "Company Restoration (Sec. 252)", "বাতিল কোম্পানি পুনরুদ্ধার (২৫২)", "कंपनी पुनर्स्थापन (252)", "Sec. 252(3) Companies Act", "Restore struck-off company on RoC register.", "RoC তালিকায় কোম্পানির নাম পুনঃস্থাপন।", "RoC रजिस्टर में नाम बहाल।"),
                tpl("co_res", "Shareholder / Board Resolution", "বোর্ড ও শেয়ারহোল্ডার রেজোলিউশন", "बोर्ड / शेयरधारक प्रस्ताव", "Companies Act 2013", "Record authorized corporate decision validly.", "বৈধ কর্পোরেট সিদ্ধান্ত নথিভুক্তকরণ।", "वैध कॉर्पोरेट निर्णय अभिलेख।"),
                tpl("llp_ag", "LLP Incorporation & Deed", "LLP গঠন ও অংশীদারি চুক্তি", "LLP निर्माण एवं विलेख", "LLP Act 2008", "Define capital contribution, designated partners & exit.", "মূলধন, পার্টনার ও প্রস্থান নিয়ম।", "पूंजी, भागीदार एवं निकास।"),
                tpl("sha_ag", "Shareholders' Agreement (SHA)", "শেয়ারহোল্ডার চুক্তি (SHA)", "शेयरधारक अनुबंध (SHA)", "Companies Act / Contract Act", "Include drag-along, tag-along, RoFR & reserved matters.", "ভোটাধিকার, শেয়ার বিক্রয় ও সুরক্ষা শর্ত।", "हस्तांतरण व सुरक्षा प्रावधान।"),
                tpl("drt_sa", "SARFAESI Sec. 17 Challenge (DRT)", "SARFAESI ধারা ১৭ চ্যালেঞ্জ (DRT)", "SARFAESI धारा 17 याचिका", "Sec. 17 SARFAESI Act 2002", "Quash defective 13(2)/13(4) auction/possession notice.", "ত্রুটিপূর্ণ নিলাম ও দখল নোটিশ বাতিল।", "त्रुटिपूर्ण नीलामी नोटिस निरस्त।"),
                tpl("drt_13_3a", "Sec. 13(3A) Bank Notice Reply", "ব্যাংকের ১৩(২) নোটিশের আপত্তি", "बैंक 13(2) नोटिस पर आपत्ति", "Sec. 13(3A) SARFAESI Act", "Place legal objections to NPA classification.", "NPA ঘোষণার বিরুদ্ধে আইনি আপত্তি।", "NPA वर्गीकरण पर आपत्ति।"),
                tpl("co_comp", "Compounding of RoC Offence", "RoC জরিমানা মওকুফ আবেদন", "RoC अपराध शमन आवेदन", "Sec. 441 Companies Act", "Compound procedural compliance default.", "পদ্ধতিগত ত্রুটির আপস নিষ্পত্তি।", "प्रक्रियागत चूक का शमन।"),
            ),
        ),
        DraftDomainSpec(
            "arbitration",
            LocalizedText("Arbitration & Commercial Courts", "সালিসি ও বাণিজ্যিক আদালত", "मध्यस्थता एवं वाणिज्यिक"),
            "Arbitration Act 1996",
            listOf(
                tpl("arb_9", "Interim Relief Petition (Sec. 9)", "অন্তর্বর্তী সুরক্ষা (ধারা ৯)", "अंतरिम राहत (धारा 9)", "Sec. 9 Arbitration Act 1996", "Preserve disputed assets / bank guarantee pre-award.", "ব্যাংক গ্যারান্টি/সম্পদ সংরক্ষণ আদেশ।", "बैंक गारंटी व संपत्ति संरक्षण।"),
                tpl("arb_11", "Arbitrator Appointment (Sec. 11)", "সালিসকারী নিয়োগ আবেদন (১১)", "मध्यस्थ नियुक्ति (धारा 11)", "Sec. 11(6) Arbitration Act", "Appoint independent Sole Arbitrator by Court.", "স্বাধীন একক সালিসকারী নিয়োগ।", "स्वतंत्र मध्यस्थ की नियुक्ति।"),
                tpl("arb_soc", "Statement of Claim (Arbitration)", "সালিসি দাবির বিবৃতি (SOC)", "दावा विवरण (मध्यस्थता)", "Sec. 23 Arbitration Act", "Prove contractual loss, delay & interest claim.", "চুক্তিজনিত ক্ষতি, বিলম্ব ও সুদ দাবি।", "क्षति, विलंब व ब्याज दावा।"),
                tpl("arb_sod", "Statement of Defence & Counterclaim", "সালিসি জবাব ও পাল্টা দাবি", "बचाव कथन एवं प्रति-दावा", "Sec. 23(2A) Arbitration Act", "Deny claim & assert liquidated damages counter-claim.", "দাবি অস্বীকার ও পাল্টা ক্ষতিপূরণ দাবি।", "खंडन व प्रति-दावा प्रस्तुत।"),
                tpl("arb_16", "Jurisdiction Challenge (Sec. 16)", "এক্তিয়ার আপত্তি (ধারা ১৬)", "क्षेत्राधिकार आपत्ति (16)", "Sec. 16 Arbitration Act", "Challenge absence/invalidity of arbitration clause.", "সালিসি চুক্তির বৈধতা চ্যালেঞ্জ।", "मध्यस्थता खंड की वैधता चुनौती।"),
                tpl("arb_17", "Tribunal Interim App. (Sec. 17)", "ট্রাইব্যুনাল অন্তর্বর্তী আদেশ (১৭)", "अधिकरण अंतरिम राहत (17)", "Sec. 17 Arbitration Act", "Secure amount in dispute before Tribunal.", "বিরোধপূর্ণ অর্থ সংরক্ষণের নির্দেশ।", "विवादित राशि सुरक्षित करें।"),
                tpl("arb_29a", "Mandate Extension (Sec. 29A)", "সালিসির সময় বৃদ্ধি (ধারা ২৯A)", "समय सीमा विस्तार (29A)", "Sec. 29A Arbitration Act", "Extend time to publish reasoned Arbitral Award.", "রায় ঘোষণার সময়সীমা বৃদ্ধি।", "पंचाट हेतु समय विस्तार।"),
                tpl("arb_34", "Setting Aside Award (Sec. 34)", "রায় বাতিলের আবেদন (ধারা ৩৪)", "पंचाट निरस्तीकरण (धारा 34)", "Sec. 34 Arbitration Act", "Set aside award for patent illegality / public policy.", "আইনি ত্রুটি/জননীতির বিরুদ্ধে হওয়ায় বাতিল।", "अवैधता/लोकनीति के आधार पर निरस्त।"),
                tpl("arb_36", "Award Enforcement / Execution (36)", "সালিসি রায় জারি আবেদন (৩৬)", "पंचाट निष्पादन (धारा 36)", "Sec. 36 Arbitration Act / CPC", "Execute award as decree of Civil Court.", "দেওয়ানি ডিক্রি হিসেবে রায় কার্যকর।", "दीवानी डिक्री रूप में निष्पादन।"),
                tpl("arb_37", "Commercial Arb. Appeal (Sec. 37)", "বাণিজ্যিক সালিসি আপিল (৩৭)", "वाणिज्यिक अपील (धारा 37)", "Sec. 37 Arbitration Act", "Appeal order under Sec. 9, 16, 17 or 34.", "ধারা ৯/১৬/১৭/৩৪ আদেশের বিরুদ্ধে আপিল।", "धारा 9/16/17/34 विरुद्ध अपील।"),
                tpl("com_med", "Pre-Institution Mediation (12A)", "পূর্ব-মামলা মধ্যস্থতা আবেদন (১২A)", "वाद-पूर्व मध्यस्थता (12A)", "Sec. 12A Commercial Courts Act", "Initiate mandatory commercial mediation prior to suit.", "বাধ্যতামূলক বাণিজ্যিক মধ্যস্থতা শুরু।", "अनिवार्य वाणिज्यिक मध्यस्थता।"),
                tpl("med_set", "Mediation Settlement Agreement", "মধ্যস্থতা চূড়ান্ত সমঝোতা চুক্তি", "मध्यस्थता समझौता अनुबंध", "Mediation Act 2023", "Enforceable mediated settlement binding all parties.", "সকল পক্ষের ওপর বাধ্যতামূলক সমঝোতা।", "बाध्यकारी मध्यस्थता समझौता।"),
            ),
        ),
        DraftDomainSpec(
            "succession",
            LocalizedText("Succession, Will & Probate", "উত্তরাধিকার, উইল ও প্রোবেট", "उत्तराधिकार, वसीयत एवं प्रोबेट"),
            "Indian Succession Act 1925",
            listOf(
                tpl("s_will", "Last Will & Testament (Registered)", "শেষ উইল / ইচ্ছাপত্র", "अंतिम वसीयत (पंजीकृत)", "Sec. 59–63 Succession Act", "Bequeath self-acquired assets with 2 witnesses.", "২ জন সাক্ষীসহ সম্পত্তি বণ্টনের উইল।", "2 गवाहों सहित संपत्ति वसीयत।"),
                tpl("s_codicil", "Codicil Modifying Existing Will", "উইল সংশোধনী কোডিসিল", "वसीयत संशोधन पत्र (कोडिसिल)", "Sec. 64 Succession Act", "Amend specific bequest without revoking entire Will.", "মূল উইল অক্ষুণ্ণ রেখে নির্দিষ্ট অংশ পরিবর্তন।", "मूल वसीयत में आंशिक संशोधन।"),
                tpl("s_probate", "Probate Petition (Sec. 276)", "প্রোবেট আবেদন (ধারা ২৭৬)", "प्रोबेट याचिका (धारा 276)", "Sec. 276 Succession Act", "Grant probate of validly attested Will.", "বৈধ উইলের প্রোবেট মঞ্জুর।", "वैध वसीयत का प्रोबेट प्रदान।"),
                tpl("s_loa", "Letters of Administration (278)", "প্রশাসনিক সনদপত্র (LOA)", "प्रशासन पत्र (LOA)", "Sec. 278 Succession Act", "Grant administration rights over intestate estate.", "উইলবিহীন সম্পত্তি পরিচালনার সনদ।", "बिना वसीयत संपत्ति प्रशासन पत्र।"),
                tpl("s_cert", "Succession Certificate (Sec. 372)", "উত্তরাধিকার সনদ (ব্যাংক/শেয়ার)", "उत्तराधिकार प्रमाणपत्र (372)", "Sec. 372 Succession Act", "Release debts, bank deposits, FDs & shares.", "ব্যাংক আমানত, FD ও শেয়ার উত্তোলনের সনদ।", "बैंक जमा, FD व शेयर प्राप्ति।"),
                tpl("s_caveat", "Probate Caveat & Objection", "প্রোবেট ক্যাভিয়েট ও আপত্তি", "प्रोबेट कैविएट एवं आपत्ति", "Sec. 284 Succession Act", "Convert uncontested probate to contentious suit.", "উইলের সত্যতা চ্যালেঞ্জ ও আপত্তি।", "वसीयत सत्यता पर आपत्ति।"),
                tpl("s_fams", "Family Arrangement Memorandum", "পারিবারিক সমঝোতা স্মারক", "पारिवारिक व्यवस्था ज्ञापन", "Kale v. Dy. Director (1976)", "Record bona fide oral family partition peacefully.", "পারিবারিক শান্তিপূর্ণ সম্পত্তি বণ্টন।", "शांतिपूर्ण पारिवारिक बंटवारा।"),
                tpl("s_trust", "Private / Public Charitable Trust", "ট্রাস্ট দলিল (পারিবারিক / দাতব্য)", "न्याय / धर्मार्थ ट्रस्ट विलेख", "Indian Trusts Act 1882", "Establish trustees, objects, corpus & governance.", "ট্রাস্টি, উদ্দেশ্য ও পরিচালনা বিধি।", "न्यासी, उद्देश्य एवं संचालन।"),
                tpl("s_ren", "Renunciation of Executorship", "নির্বাহক দায়িত্ব ত্যাগের আবেদন", "निष्पादक पद त्यागपत्र", "Sec. 230 Succession Act", "Formally decline appointment as Will executor.", "উইল নির্বাহী পদ থেকে আনুষ্ঠানিক অব্যাহতি।", "निष्पादक पद से अस्वीकृति।"),
                tpl("s_inv", "Estate Inventory & Accounts (317)", "সম্পত্তির তালিকা ও হিসাব দাখিল", "संपत्ति सूची एवं लेखा (317)", "Sec. 317 Succession Act", "Submit verified estate schedule to Probate Court.", "প্রোবেট আদালতে সম্পদের হিসাব জমা।", "संपत्ति विवरण न्यायालय में जमा।"),
                tpl("s_nom", "Nomination Dispute Representation", "নমিনি বনাম ওয়ারিশ দাবি", "नामित बनाम वारिस दावा", "Sarbati Devi v. Usha Devi", "Assert legal heirs' superior title over nominee.", "নমিনি কেবল ট্রাস্টি; ওয়ারিশরাই প্রকৃত মালিক।", "नामित केवल न्यासी, वारिस स्वामी।"),
                tpl("s_heir_app", "Legal Heirship Application", "উত্তরাধিকার সনদের আবেদন", "कानूनी वारिस प्रमाणपत्र आवेदन", "State Revenue Rules", "Issue official legal heir certificate.", "সরকারি ওয়ারিশান সনদপত্র ইস্যু।", "सरकारी वारिस प्रमाणपत्र जारी।"),
            ),
        ),
        DraftDomainSpec(
            "land_revenue",
            LocalizedText("Land, Revenue & Mutation", "জমি, খতিয়ান ও মিউটেশন", "भूमि, राजस्व एवं नामांतरण"),
            "Land Reforms / Revenue Acts",
            listOf(
                tpl("lr_mut", "Mutation Application (BL&LRO)", "মিউটেশন ও নামজারি আবেদন", "नामांतरण / म्यूटेशन आवेदन", "State Land Reforms Act", "Record transferee's name in LR Khatian/RoR.", "খতিয়ান/RoR-এ ক্রেতার নাম নথিভুক্তকরণ।", "खतौनी में क्रेता नाम दर्ज।"),
                tpl("lr_corr", "RoR / Khatian Correction Plea", "খতিয়ান ও দাগ ভুল সংশোধন", "खतियान / खसरा त्रुटि सुधार", "Sec. 51B / 50 Land Act", "Rectify clerical area, name or share mistake.", "আয়তন, নাম বা অংশের ত্রুটি সংশোধন।", "क्षेत्रफल, नाम व अंश सुधार।"),
                tpl("lr_conv", "Land Classification Conversion", "জমির শ্রেণি পরিবর্তন আবেদন", "भूमि उपयोग परिवर्तन आवेदन", "Sec. 4C WBLR / Revenue Code", "Convert agricultural plot to Bastu/Commercial.", "কৃষিজমি থেকে বাস্তু/বাণিজ্যিক শ্রেণি রূপান্তর।", "कृषि से आवासीय/वाणिज्यिक परिवर्तन।"),
                tpl("lr_pre", "Pre-Emption Application (Sec. 8)", "অগ্রক্রয় আবেদন (ধারা ৮ WBLR)", "पूर्व-क्रय अधिकार आवेदन", "Sec. 8 WBLR Act 1955", "Exercise co-sharer/contiguous owner pre-emption.", "অংশীদার/পার্শ্ববর্তী মালিকের অগ্রক্রয়।", "सह-अंशधारी पूर्व-क्रय अधिकार।"),
                tpl("lr_dem", "Land Demarcation / Survey App.", "জমি মাপজোখ ও সীমানা নির্ধারণ", "भूमि सीमांकन आवेदन", "Revenue Survey Manual", "Measure plot & fix official boundary pillars.", "সরকারি আমিন দ্বারা সীমানা নির্ধারণ।", "सरकारी अमीन द्वारा सीमांकन।"),
                tpl("lr_barga", "Bargadar / Tenant Recording Plea", "বর্গাদার / রায়ত সংক্রান্ত আবেদন", "बटाईदार / काश्तकार आवेदन", "WBLR / Tenancy Act", "Protect/terminate lawful share-cropper entry.", "বর্গাদার রেকর্ড সংরক্ষণ বা বাতিল।", "बटाईदार प्रविष्टि संरक्षण/निरस्त।"),
                tpl("lr_app", "DL&LRO / Collector Appeal", "DL&LRO / কালেক্টরে আপিল", "कलेक्टर / राजस्व अपील", "Sec. 54 Land Reforms Act", "Set aside erroneous mutation/conversion order.", "ত্রুটিপূর্ণ মিউটেশন আদেশ বাতিল।", "त्रुटिपूर्ण नामांतरण आदेश निरस्त।"),
                tpl("lr_wblrtt", "Land Tribunal Original App. (OA)", "ল্যান্ড ট্রাইব্যুনাল মূল আবেদন", "भूमि अधिकरण मूल आवेदन", "WBLRTT / Revenue Tribunal", "Challenge statutory revenue appellate order.", "রাজস্ব আপিল আদেশের বিরুদ্ধে আবেদন।", "राजस्व अपील आदेश को चुनौती।"),
                tpl("lr_acq", "Land Acquisition Compensation", "জমি অধিগ্রহণ ক্ষতিপূরণ দাবি", "भूमि अधिग्रहण मुआवजा दावा", "RFCTLARR Act 2013", "Enhance market value, solatium & 12% interest.", "সঠিক বাজারদর ও অতিরিক্ত সুদসহ ক্ষতিপূরণ।", "बाजार मूल्य व ब्याज सहित मुआवजा।"),
                tpl("lr_enc", "Encroachment Removal Complaint", "সরকারি/রাস্তার দখল উচ্ছেদ আবেদন", "अतिक्रमण हटाने की शिकायत", "Public Land / Municipal Act", "Remove illegal obstruction from public pathway.", "সরকারি পথ থেকে অবৈধ দখল অপসারণ।", "लोक मार्ग से अतिक्रमण हटाएं।"),
                tpl("lr_title", "30-Year Title Search Report", "৩০ বছরের জমির সার্চ রিপোর্ট", "30-वर्षीय स्वामित्व जांच रिपोर्ट", "Conveyancing Practice", "Certify marketable, encumbrance-free title chain.", "নিষ্কণ্টক মালিকানা ও দায়মুক্ত প্রত্যয়ন।", "बाधारहित स्वामित्व प्रमाणन।"),
                tpl("lr_tax", "Khajna / Land Tax Assessment", "খাজনা নির্ধারণ ও রসিদ আবেদন", "लगान निर्धारण आवेदन", "Land Revenue Rules", "Assess updated revenue & accept arrears tax.", "বকেয়া ও হালনাগাদ খাজনা গ্রহণ।", "बकाया एवं अद्यतन लगान स्वीकृति।"),
            ),
        ),
        DraftDomainSpec(
            "tax_gst",
            LocalizedText("Tax, GST & Customs Appeals", "কর, GST ও কাস্টমস আপিল", "कर, GST एवं सीमा शुल्क"),
            "CGST Act 2017 / IT Act 1961",
            listOf(
                tpl("tx_gst_scn", "Reply to GST DRC-01 Notice", "GST DRC-01 নোটিশের জবাব", "GST DRC-01 नोटिस जवाब", "Sec. 73 / 74 CGST Act", "Reconcile GSTR-2A/2B & drop demand/penalty.", "GSTR মিলিয়ে দাবি ও জরিমানা প্রত্যাহার।", "GSTR मिलान व दंड निरस्त।"),
                tpl("tx_itc", "ITC Mismatch Reconciliation", "ITC অসঙ্গতি ব্যাখ্যা পত্র", "ITC मिलान स्पष्टीकरण", "Sec. 16(2) CGST Act", "Substantiate bona fide tax invoice & movement.", "সঠিক চালান ও সরবরাহের প্রমাণ।", "वैध चालान व आपूर्ति प्रमाण।"),
                tpl("tx_reg", "GST Registration Revocation", "বাতিল GST পুনরুদ্ধার আবেদন", "रद्द GST पंजीकरण बहाली", "Sec. 30 CGST Act", "Restore cancelled GSTIN after return filing.", "রিটার্ন দাখিল সাপেক্ষে GSTIN পুনঃস্থাপন।", "रिटर्न दाखिल पर GSTIN बहाली।"),
                tpl("tx_gst_app", "GST First Appeal (Form APL-01)", "GST প্রথম আপিল (APL-01)", "GST प्रथम अपील (APL-01)", "Sec. 107 CGST Act", "Set aside adjudication order on 10% pre-deposit.", "১০% প্রি-ডিপোজিটসহ আদেশ বাতিল।", "10% पूर्व-जमा सहित अपील।"),
                tpl("tx_eway", "E-Way Bill Penalty Challenge", "ই-ওয়ে বিল জরিমানা আপত্তি", "ई-वे बिल दंड चुनौती", "Sec. 129 CGST Act", "Release detained vehicle/goods without penalty.", "জরিমানা ব্যতীত আটক গাড়ি ও পণ্য মুক্তি।", "बिना दंड वाहन/माल मुक्ति।"),
                tpl("tx_refund", "GST Refund Claim / Reply", "GST রিফান্ড দাবি ও জবাব", "GST रिफंड दावा / जवाब", "Sec. 54 CGST Act", "Sanction export / inverted duty refund.", "রপ্তানি/অতিরিক্ত করের রিফান্ড মঞ্জুর।", "निर्यात/अतिरिक्त कर रिफंड।"),
                tpl("tx_148a", "Income Tax Sec. 148A(b) Reply", "আয়কর ধারা ১৪৮A(b) জবাব", "आयकर धारा 148A(b) जवाब", "Sec. 148A IT Act 1961", "Drop reassessment as no income escaped.", "কোনো আয় গোপন না থাকায় পুনঃমূল্যায়ন বাতিল।", "आय न छिपने से पुनर्मूल्यांकन रद्द।"),
                tpl("tx_cita", "CIT(A) Faceless Appeal (Form 35)", "CIT(A) ফেসলেস আপিল (ফর্ম ৩৫)", "CIT(A) फेसलेस अपील", "Sec. 246A IT Act 1961", "Delete arbitrary addition & penal interest.", "ভিত্তিহীন সংযোজন ও সুদ প্রত্যাহার।", "मनमानी वृद्धि व ब्याज निरस्त।"),
                tpl("tx_itat", "ITAT Second Appeal (Form 36)", "ITAT দ্বিতীয় আপিল (ফর্ম ৩৬)", "ITAT द्वितीय अपील", "Sec. 253 IT Act 1961", "Challenge CIT(A) order on substantial facts/law.", "আইন ও তথ্যের ভিত্তিতে দ্বিতীয় আপিল।", "विधि व तथ्यों पर द्वितीय अपील।"),
                tpl("tx_stay", "Stay of Tax Demand Application", "কর দাবি স্থগিত আবেদন", "कर मांग स्थगन आवेदन", "Sec. 220(6) IT Act / Sec. 112 GST", "Stay recovery upon payment of statutory threshold.", "নির্ধারিত অংশ জমা সাপেক্ষে আদায় স্থগিত।", "निर्धारित जमा पर वसूली स्थगित।"),
                tpl("tx_tds", "TDS Default Rectification (154)", "TDS ত্রুটি সংশোধন আবেদন (১৫৪)", "TDS त्रुटि सुधार (154)", "Sec. 154 IT Act 1961", "Rectify clerical PAN/Challan mismatch.", "প্যান/চালানের ভুল তথ্য সংশোধন।", "PAN/चालान मिलान सुधार।"),
                tpl("tx_cust", "Customs Seizure / Show-Cause Reply", "কাস্টমস জব্দ ও কারণ দর্শানো জবাব", "सीमा शुल्क जब्ती जवाब", "Customs Act 1962 Sec. 124", "Release lawfully imported goods & drop penalty.", "বৈধ আমদানি পণ্য মুক্তি ও জরিমানা রদ।", "वैध माल मुक्ति व दंड रद्द।"),
            ),
        ),
        DraftDomainSpec(
            "ipr_cyber",
            LocalizedText("IPR, Cyber & Data Law", "মেধাস্বত্ব, সাইবার ও ডেটা আইন", "बौद्धिक संपदा एवं साइबर"),
            "TM / Copyright / IT / DPDP",
            listOf(
                tpl("ip_tm_rep", "Trademark Objection Reply", "ট্রেডমার্ক আপত্তির জবাব", "ट्रेडमार्क आपत्ति जवाब", "Trade Marks Act Sec. 9/11", "Establish distinctiveness & overcome cited marks.", "স্বাতন্ত্র্য প্রমাণ করে নিবন্ধন অনুমোদন।", "विशिष्टता सिद्ध कर पंजीकरण।"),
                tpl("ip_tm_opp", "Trademark Notice of Opposition", "ট্রেডমার্ক বিরোধিতা নোটিশ", "ट्रेडमार्क विरोध नोटिस", "Sec. 21 Trade Marks Act", "Refuse registration of deceptively similar mark.", "অনুরূপ চিহ্নের নিবন্ধন বাতিল।", "समान चिह्न पंजीकरण अस्वीकृत।"),
                tpl("ip_pass", "Passing-Off / Infringement Suit", "ট্রেডমার্ক নকল ও পাসিং-অফ মামলা", "ट्रेडमार्क उल्लंघन वाद", "Sec. 27 / 29 TM Act", "Grant permanent injunction & rendition of accounts.", "স্থায়ী নিষেধাজ্ঞা ও লাভের হিসাব।", "स्थायी निषेधाज्ञा व लेखा।"),
                tpl("ip_copy", "Copyright Infringement Suit", "কপিরাইট লঙ্ঘন ও ক্ষতিপূরণ", "कॉपीराइट उल्लंघन वाद", "Copyright Act 1957 Sec. 55", "Restrain piracy & award statutory damages.", "পাইরেসি রোধ ও ক্ষতিপূরণ প্রদান।", "पायरेसी रोक व मुआवजा।"),
                tpl("ip_pat", "Patent Cease & Desist / Reply", "পেটেন্ট লঙ্ঘন নোটিশ ও জবাব", "पेटेंट उल्लंघन नोटिस", "Patents Act 1970", "Assert non-infringement or prior art invalidity.", "পেটেন্ট লঙ্ঘন না হওয়ার আইনি অবস্থান।", "उल्लंघन न होने का कथन।"),
                tpl("ip_lic", "IP / Software Licensing Deed", "সফটওয়্যার ও মেধাস্বত্ব লাইসেন্স", "सॉफ्टवेयर लाइसेंस अनुबंध", "Copyright / Contract Act", "Grant royalty-based limited software/brand license.", "রয়্যালটি ভিত্তিক সীমিত ব্যবহারের অনুমতি।", "रॉयल्टी आधारित सीमित लाइसेंस।"),
                tpl("cy_take", "Social Media Takedown Notice", "সোশ্যাল মিডিয়া পোস্ট অপসারণ", "सोशल मीडिया सामग्री हटाने नोटिस", "IT Intermediary Rules 2021", "Delete defamatory/impersonating URL within 24–36 hrs.", "মানহানিকর/ভুয়া অ্যাকাউন্ট দ্রুত অপসারণ।", "मानहानिकारक सामग्री हटाएं।"),
                tpl("cy_freeze", "Cyber Cell Account Unfreeze Plea", "ফ্রিজ ব্যাংক অ্যাকাউন্ট খোলার আবেদন", "बैंक खाता अनफ्रीज आवेदन", "Sec. 106 BNSS (CrPC 102)", "De-freeze innocent account marking disputed lien.", "কেবল বিরোধপূর্ণ অঙ্ক আটকে হিসাব চালু।", "केवल विवादित राशि रोककर अनफ्रीज।"),
                tpl("cy_priv", "DPDP / Data Breach Notice", "ডেটা নিরাপত্তা লঙ্ঘন নোটিশ", "डेटा उल्लंघन नोटिस", "DPDP Act 2023 / IT Act 43A", "Disclose breach scope & compensate affected users.", "ডেটা ফাঁসের বিবরণ ও ক্ষতিপূরণ।", "डेटा उल्लंघन विवरण व क्षतिपूर्ति।"),
                tpl("cy_saas", "Website Terms & Privacy Policy", "ওয়েবসাইট শর্তাবলি ও প্রাইভেসি নীতি", "वेबसाइट शर्तें एवं गोपनीयता", "IT Act / DPDP Act 2023", "Draft compliant user consent & grievance clause.", "সম্মতি ও অভিযোগ নিষ্পত্তি নীতি।", "सहमति एवं शिकायत निवारण।"),
                tpl("cy_dom", "Domain Name Dispute (INDRP)", "ডোমেইন নেম বিরোধ আবেদন", "डोमेन नाम विवाद शिकायत", "INDRP Policy", "Transfer cybersquatted .in domain to owner.", "দখলকৃত ডোমেইন প্রকৃত মালিককে হস্তান্তর।", "डोमेन वैध स्वामी को अंतरित।"),
                tpl("cy_63", "Electronic Evidence Cert. (BSA 63)", "ইলেকট্রনিক সাক্ষ্য সনদ (BSA ৬৩)", "इलेक्ट्रॉनिक साक्ष्य प्रमाणपत्र (63)", "Sec. 63 BSA 2023 (IEA 65B)", "Certify hash value, device source & integrity.", "হ্যাশ ভ্যালু ও ডিভাইস উৎস প্রত্যয়ন।", "हैश मान व स्रोत प्रमाणन।"),
            ),
        ),
        DraftDomainSpec(
            "execution_misc",
            LocalizedText("Execution, Misc & Lok Adalat", "ডিক্রি জারি, বিবিধ ও লোক আদালত", "निष्पादन, विविध एवं लोक अदालत"),
            "Order XXI CPC / Misc.",
            listOf(
                tpl("ex_21", "Execution Petition (Order XXI)", "ডিক্রি জারি আবেদন (অর্ডার ২১)", "डिक्री निष्पादन आवेदन (21)", "Order XXI R.11 CPC", "Execute money/possession decree by delivery/sale.", "দখল বা বিক্রির মাধ্যমে ডিক্রি কার্যকর।", "कब्जा/बिक्री द्वारा निष्पादन।"),
                tpl("ex_arr", "Garnishee / Bank Attachment", "ব্যাংক হিসাব ক্রোক আবেদন", "बैंक खाता कुर्की आवेदन", "Order XXI R.46A CPC", "Attach judgment debtor's bank funds to pay decree.", "দেনাদারের ব্যাংক অর্থ ক্রোক।", "ऋणी का बैंक खाता कुर्क।"),
                tpl("ex_o9r13", "Set Aside Ex-Parte Decree", "একতরফা ডিক্রি রদ (অর্ডার ৯/১৩)", "एकपक्षीय डिक्री निरस्त (9/13)", "Order IX R.13 CPC", "Restore suit citing non-service / sufficient cause.", "সমন না পাওয়ায় একতরফা ডিক্রি বাতিল।", "समन न मिलने से डिक्री निरस्त।"),
                tpl("ex_o9r9", "Suit Restoration Application", "খারিজ মামলা পুনঃস্থাপন (অর্ডার ৯/৯)", "वाद पुनर्स्थापन (9/9)", "Order IX R.9 CPC", "Restore dismissed-for-default suit with cause.", "অনুপস্থিতিতে খারিজ মামলা পুনর্জীবিতকরণ।", "खारिज वाद पुनः स्थापित करें।"),
                tpl("ex_o23r3", "Compromise Decree Petition", "আপস ডিক্রি আবেদন (অর্ডার ২৩/৩)", "समझौता डिक्री (23/3)", "Order XXIII R.3 CPC", "Record lawful settlement and draw compromise decree.", "বৈধ সমঝোতা অনুসারে ডিক্রি প্রদান।", "समझौते के अनुसार डिक्री।"),
                tpl("ex_withdraw", "Withdraw Suit with Liberty", "পুনরায় দায়েরের স্বাধীনতাসহ প্রত্যাহার", "पुनः वाद स्वतंत्रता सहित वापसी", "Order XXIII R.1(3) CPC", "Withdraw formal-defect suit with liberty to refile.", "পদ্ধতিগত ত্রুটিতে পুনরায় করার অধিকারসহ প্রত্যাহার।", "त्रुटि हेतु पुनः दाखिल की छूट।"),
                tpl("ex_o1r10", "Addition / Deletion of Party", "পক্ষ সংযোজন / বিয়োজন (অর্ডার ১/১০)", "पक्ष जोड़ना / हटाना (1/10)", "Order I R.10 CPC", "Implead necessary/proper party for full adjudication.", "সঠিক বিচারের জন্য প্রয়োজনীয় পক্ষ সংযোজন।", "आवश्यक पक्ष को जोड़ें।"),
                tpl("ex_o22", "Substitution of Legal Heirs", "মৃত পক্ষের ওয়ারিশ সংযোজন (২২)", "कानूनी वारिस प्रतिस्थापन (22)", "Order XXII R.3/4 CPC", "Bring deceased party's heirs on record within 90 days.", "৯০ দিনের মধ্যে ওয়ারিশদের নাম অন্তর্ভুক্তি।", "90 दिन में वारिस प्रतिस्थापन।"),
                tpl("ex_o11", "Interrogatories & Discovery App.", "প্রশ্নাবলি ও নথি প্রকাশ আবেদন", "परिप्रश्न एवं प्रकटीकरण आवेदन", "Order XI CPC", "Direct opposite party to disclose vital documents.", "গুরুত্বপূর্ণ নথি আদালতে প্রকাশের নির্দেশ।", "आवश्यक दस्तावेज प्रकट करें।"),
                tpl("ex_o26r9", "Handwriting / Survey Expert (O.26)", "হস্তাক্ষর / জরিপ বিশেষজ্ঞ নিয়োগ", "विशेषज्ञ आयुक्त नियुक्ति (26)", "Order XXVI R.9 / 10A CPC", "Refer disputed signature/boundary to expert.", "বিরোধপূর্ণ স্বাক্ষর বা সীমানা পরীক্ষা।", "विवादित हस्ताक्षर/सीमा जांच।"),
                tpl("ex_adj", "Adjournment Application (O.17)", "মুলতবি / সময় বৃদ্ধির আবেদন", "स्थगन आवेदन (आदेश 17)", "Order XVII R.1 CPC", "Grant short date on unavoidable bona fide ground.", "অনিবার্য কারণে পরবর্তী সংক্ষিপ্ত তারিখ।", "अपरिहार्य कारण से अगली तिथि।"),
                tpl("ex_cert", "Urgent Certified Copy App.", "জরুরি সার্টিফায়েড কপি আবেদন", "तात्कालिक प्रमाणित प्रति आवेदन", "Civil/Criminal Court Rules", "Issue certified copy of order/decree/deposition.", "আদেশ/ডিক্রি/সাক্ষ্যের সার্টিফায়েড কপি।", "आदेश/डिक्री की प्रमाणित प्रति।"),
            ),
        ),
        DraftDomainSpec(
            "banking_finance",
            LocalizedText("Banking, Loans & Guarantees", "ব্যাংকিং, ঋণ ও গ্যারান্টি", "बैंकिंग, ऋण एवं गारंटी"),
            "Banking Reg. / Recovery",
            listOf(
                tpl("bk_ots", "One-Time Settlement (OTS) Proposal", "এককালীন নিষ্পত্তি (OTS) প্রস্তাব", "एकमुश्त समझौता (OTS) प्रस्ताव", "RBI OTS Framework", "Propose lump-sum closure with waiver of penal interest.", "সুদ মওকুফসহ এককালীন ঋণ নিষ্পত্তি।", "ब्याज छूट सहित एकमुश्त भुगतान।"),
                tpl("bk_rest", "Loan Restructuring Representation", "ঋণ পুনর্গঠন আবেদন", "ऋण पुनर्गठन आवेदन", "RBI Resolution Framework", "Revise EMI tenure citing genuine hardship.", "যৌক্তিক অসুবিধায় কিস্তির মেয়াদ বৃদ্ধি।", "EMI अवधि बढ़ाने का अनुरोध।"),
                tpl("bk_cibil", "CIBIL / Credit Bureau Dispute", "CIBIL ত্রুটি সংশোধন নোটিশ", "CIBIL त्रुटि सुधार नोटिस", "CICRA 2005", "Rectify erroneous overdue/written-off remark.", "ভুল ডিফল্ট রেকর্ড সংশোধন।", "त्रुटिपूर्ण डिफ़ॉल्ट रिकॉर्ड सुधार।"),
                tpl("bk_rec", "Bank Harassment Legal Notice", "রিকভারি এজেন্ট হয়রানি নোটিশ", "रिकवरी एजेंट उत्पीड़न नोटिस", "RBI Fair Practices Code", "Stop unlawful calls/intimidation immediately.", "অবৈধ হুমকি ও ফোন কল অবিলম্বে বন্ধ।", "अवैध धमकी व कॉल तुरंत रोकें।"),
                tpl("bk_noc", "Closure NOC & Title Deed Return", "ঋণ পরিশোধ NOC ও দলিল ফেরত", "ऋण समाप्ति NOC व विलेख वापसी", "RBI 30-Day Return Circular", "Return original deeds within 30 days of closure.", "৩০ দিনের মধ্যে মূল দলিল ফেরত।", "30 दिन में मूल विलेख वापसी।"),
                tpl("bk_guar", "Deed of Personal Guarantee", "ব্যক্তিগত গ্যারান্টি দলিল", "व्यक्तिगत गारंटी विलेख", "Sec. 126 Contract Act", "Secure credit facility with co-extensive surety.", "ঋণের সুরক্ষায় ব্যক্তিগত জামানত।", "ऋण सुरक्षा हेतु व्यक्तिगत जमानत।"),
                tpl("bk_bg", "Bank Guarantee Format (PBG)", "পারফরম্যান্স ব্যাংক গ্যারান্টি", "परफॉर्मेंस बैंक गारंटी", "Contract / RBI Rules", "Guarantee contract performance up to specified cap.", "চুক্তি সম্পাদনের আর্থিক নিশ্চয়তা।", "अनुबंध पालन की बैंक गारंटी।"),
                tpl("bk_hyp", "Hypothecation Agreement", "হাইপোথিকেশন (যন্ত্র/গাড়ি) চুক্তি", "हाइपोथिकेशन अनुबंध", "Contract / MV Act", "Create floating/fixed charge over movable assets.", "স্থাবর/অস্থাবর যন্ত্রে চার্জ সৃষ্টি।", "चल संपत्ति पर प्रभार सृजन।"),
                tpl("bk_lc", "Letter of Credit Dispute Notice", "LC বিরোধ আইনি নোটিশ", "साख पत्र (LC) विवाद नोटिस", "UCP 600 / Contract Act", "Prevent fraudulent invocation of LC/BG.", "প্রতারণামূলক ব্যাংক গ্যারান্টি তোলা রোধ।", "धोखाधड़ीपूर्ण LC भुनाना रोकें।"),
                tpl("bk_drt_ws", "DRT Original App. Written Def.", "DRT মূল মামলায় লিখিত জবাব", "DRT मूल आवेदन लिखित बचाव", "RDB Act 1993", "Challenge inflated interest & unlawful accounting.", "অতিরিক্ত সুদ ও ভুল হিসাব চ্যালেঞ্জ।", "अत्यधिक ब्याज व गणना चुनौती।"),
                tpl("bk_edu", "Education Loan Subsidy Plea", "শিক্ষা ঋণ সুদ ভর্তুকি আবেদন", "शिक्षा ऋण ब्याज सब्सिडी", "CSIS / Banking Scheme", "Claim moratorium & interest subsidy credit.", "সুদ ভর্তুকি ও কিস্তির বিরতি দাবি।", "ब्याज सब्सिडी व स्थगन दावा।"),
                tpl("bk_msme", "MSME Samadhaan Delayed Payment", "MSME বকেয়া বিল আদায় (সমধান)", "MSME विलंबित भुगतान दावा", "Sec. 15–18 MSMED Act 2006", "Recover principal + 3x RBI bank rate interest.", "৩ গুণ ব্যাংক রেট সুদসহ বকেয়া আদায়।", "3 गुना ब्याज सहित बकाया वसूली।"),
            ),
        ),
        DraftDomainSpec(
            "real_estate_rera",
            LocalizedText("RERA & Real Estate", "RERA ও আবাসন বিরোধ", "रेरा एवं रियल एस्टेट"),
            "RERA Act 2016",
            listOf(
                tpl("re_comp", "RERA Delay Possession Complaint", "ফ্ল্যাট বিলম্বের RERA অভিযোগ", "कब्जा देरी रेरा शिकायत", "Sec. 18 & 31 RERA 2016", "Deliver possession with delay interest till handover.", "হস্তান্তর পর্যন্ত বিলম্ব সুদসহ দখল।", "कब्जा व विलंब ब्याज।"),
                tpl("re_ref", "RERA Refund with Interest Plea", "RERA সুদসহ অর্থ ফেরত আবেদন", "ब्याज सहित रेरा रिफंड", "Sec. 18(1) RERA 2016", "Refund entire paid amount with MCLR+2% interest.", "MCLR+২% সুদসহ সম্পূর্ণ অর্থ ফেরত।", "ब्याज सहित संपूर्ण राशि वापसी।"),
                tpl("re_def", "Structural Defect (5-Yr) Notice", "৫ বছরের নির্মাণ ত্রুটি নোটিশ", "5-वर्षीय निर्माण दोष नोटिस", "Sec. 14(3) RERA 2016", "Rectify defects free of cost within 30 days.", "৩০ দিনের মধ্যে বিনা খরচে ত্রুটি মেরামত।", "30 दिन में निःशुल्क सुधार।"),
                tpl("re_app", "Appeal to REAT Tribunal", "REAT ট্রাইব্যুনালে আপিল", "REAT अधिकरण में अपील", "Sec. 44 RERA 2016", "Appeal RERA Authority order within 60 days.", "৬০ দিনের মধ্যে ট্রাইব্যুনালে আপিল।", "60 दिन में अपील याचिका।"),
                tpl("re_exec", "RERA Order Execution (Sec. 40)", "RERA আদেশ কার্যকর আবেদন", "रेरा आदेश निष्पादन (40)", "Sec. 40 RERA 2016", "Recover dues as arrears of land revenue.", "ভূমি রাজস্ব বকেয়া হিসেবে অর্থ আদায়।", "भू-राजस्व बकाया रूप में वसूली।"),
                tpl("re_allot", "Allotment Cancellation Challenge", "অবৈধ ফ্ল্যাট বাতিল চ্যালেঞ্জ", "अवैध आवंटन रद्द चुनौती", "Sec. 11(5) RERA 2016", "Restore booking without forfeiture penalty.", "জরিমানা ব্যতীত বুকিং পুনঃস্থাপন।", "बिना कटौती बुकिंग बहाल।"),
                tpl("re_cc", "Lack of Occupancy Cert. Plea", "CC/OC ছাড়া হস্তান্তর আপত্তি", "OC बिना कब्जा आपत्ति", "Sec. 11(4)(b) RERA", "Direct promoter to obtain statutory OC/CC.", "বাধ্যতামূলক OC/CC গ্রহণের নির্দেশ।", "अनिवार्य OC/CC प्राप्ति आदेश।"),
                tpl("re_soc", "Housing Society Registration", "আবাসন সমবায় / সমিতি গঠন", "आवासीय सोसाइटी पंजीकरण", "State Apt. Ownership Act", "Form resident association & transfer common areas.", "ফ্ল্যাট মালিক সমিতি ও কমন এরিয়া হস্তান্তর।", "सोसाइटी गठन व क्षेत्र हस्तांतरण।"),
                tpl("re_maint", "Maintenance Charge Dispute", "রক্ষণাবেক্ষণ চার্জ বিরোধ নোটিশ", "रखरखाव शुल्क विवाद", "Apartment Ownership Act", "Demand transparent audited maintenance accounts.", "নিরীক্ষিত রক্ষণাবেক্ষণ হিসাব দাবি।", "ऑडिटेड रखरखाव लेखा मांग।"),
                tpl("re_park", "Illegal Parking Sale Objection", "বেআইনি পার্কিং বিক্রয় আপত্তি", "अवैध पार्किंग बिक्री आपत्ति", "RERA / Nahalchand Ruling", "Prevent separate sale of open/stilt parking.", "ওপেন/স্টিল্ট পার্কিং পৃথক বিক্রয় রোধ।", "पार्किंग अलग बिक्री रोक।"),
                tpl("re_alt", "Allottee Association Joint Plea", "ক্রেতা সমিতির যৌথ অভিযোগ", "आवंटी संघ संयुक्त शिकायत", "Sec. 31 RERA 2016", "Enforce common amenities & clubhouse commitments.", "কমন সুবিধা ও ক্লাবহাউস প্রতিশ্রুতি বাস্তবায়ন।", "सामान्य सुविधाएं लागू करें।"),
                tpl("re_bba", "Builder-Buyer Agreement Review", "বিল্ডার চুক্তি সংশোধন খসড়া", "बिल्डर-क्रेता करार समीक्षा", "Model RERA Agreement Rules", "Balance one-sided penalty & force majeure clauses.", "একতরফা জরিমানা শর্ত সংশোধন।", "एकतरफा शर्तों का संतुलन।"),
            ),
        ),
        DraftDomainSpec(
            "environment_pub",
            LocalizedText("Environment, NGT & Civic", "পরিবেশ, NGT ও পৌর আইন", "पर्यावरण, NGT एवं नागरिक"),
            "NGT Act 2010 / Municipal",
            listOf(
                tpl("ev_ngt", "NGT Environmental Complaint (OA)", "NGT পরিবেশ দূষণ অভিযোগ", "NGT पर्यावरण शिकायत", "Sec. 14 & 18 NGT Act 2010", "Stop air/water/noise pollution & levy compensation.", "বায়ু/জল/শব্দ দূষণ বন্ধ ও ক্ষতিপূরণ।", "प्रदूषण रोक व क्षतिपूर्ति।"),
                tpl("ev_tree", "Illegal Tree Felling Complaint", "অবৈধ গাছ কাটার অভিযোগ", "अवैध वृक्ष कटाई शिकायत", "Forest / Trees Protection Act", "Halt unauthorized felling & prosecute violators.", "অবৈধ গাছ কাটা রোধ ও ব্যবস্থা।", "अवैध कटाई रोक व कार्रवाई।"),
                tpl("ev_wet", "Wetland / Pond Filling Notice", "জলাভূমি / পুকুর ভরাট রোধ", "जल निकाय / तालाब भराव रोक", "Wetlands Rules / Fisheries Act", "Restore unlawfully filled waterbody immediately.", "ভরাটকৃত পুকুর পূর্বাবস্থায় ফেরত।", "तालाब को पूर्व रूप में लाएं।"),
                tpl("ev_noise", "Loudspeaker / Noise Complaint", "শব্দদূষণ অভিযোগ (পুলিশ/PCB)", "ध्वनि प्रदूषण शिकायत", "Noise Pollution Rules 2000", "Enforce night decibel limits immediately.", "রাত্রিকালীন শব্দসীমা কার্যকর করুন।", "रात्रि ध्वनि सीमा लागू करें।"),
                tpl("ev_mun", "Unauthorized Construction Plea", "বেআইনি নির্মাণ বন্ধ (পৌরসভা)", "अवैध निर्माण रोक शिकायत", "State Municipal Act", "Inspect plan violation & pass demolition order.", "অনুমোদনহীন নির্মাণ তদন্ত ও ভাঙার আদেশ।", "नक्शा उल्लंघन जांच व ध्वस्तीकरण।"),
                tpl("ev_trade", "Trade License Dispute / Reply", "ট্রেড লাইসেন্স আপত্তি / জবাব", "ट्रेड लाइसेंस विवाद जवाब", "Municipal Corp. Act", "Issue/renew lawful trade license without delay.", "বিলম্ব ব্যতীত বৈধ লাইসেন্স ইস্যু/নবায়ন।", "वैध लाइसेंस जारी/नवीनीकरण।"),
                tpl("ev_prop", "Property Tax Assessment Appeal", "পৌর সম্পত্তি কর মূল্যায়ন আপিল", "संपत्ति कर मूल्यांकन अपील", "Municipal Assessment Rules", "Reduce arbitrary annual valuation assessment.", "অযৌক্তিক কর মূল্যায়ন কমানো।", "मनमाना कर मूल्यांकन कम करें।"),
                tpl("ev_rti1", "RTI First Application (Sec. 6(1))", "তথ্য জানার আবেদন (RTI ৬(১))", "सूचना का अधिकार (RTI 6(1))", "Sec. 6(1) RTI Act 2005", "Furnish certified public records within 30 days.", "৩০ দিনের মধ্যে সরকারি তথ্য প্রদান।", "30 दिन में प्रमाणित सूचना।"),
                tpl("ev_rti2", "RTI First Appeal (Sec. 19(1))", "RTI প্রথম আপিল (১৯(১))", "RTI प्रथम अपील (19(1))", "Sec. 19(1) RTI Act 2005", "Challenge deemed refusal / incomplete reply.", "অসম্পূর্ণ বা তথ্য না পাওয়ার আপিল।", "अपूर्ण/अस्वीकृत सूचना पर अपील।"),
                tpl("ev_rti3", "RTI Second Appeal (CIC / SIC)", "RTI দ্বিতীয় আপিল (কমিশন)", "RTI द्वितीय अपील (आयोग)", "Sec. 19(3) RTI Act 2005", "Direct disclosure & impose Sec. 20 daily penalty.", "তথ্য প্রকাশ ও ২৫০ টাকা/দিন জরিমানা।", "सूचना व धारा 20 दंड आदेश।"),
                tpl("ev_wat", "Water / Electricity Disconnection", "জল/বিদ্যুৎ বিচ্ছিন্নকরণ চ্যালেঞ্জ", "जल/बिजली कनेक्शन विवाद", "Electricity Act 2003 / Art. 21", "Restore essential utility pending bill dispute.", "বিল বিরোধ চলাকালীন সংযোগ পুনঃস্থাপন।", "विवाद लंबित रहते कनेक्शन बहाल।"),
                tpl("ev_lok", "Public Utility Lok Adalat Plea", "জনপরিষেবা লোক আদালত (PLA)", "स्थायी लोक अदालत आवेदन", "Sec. 22C LSA Act 1987", "Resolve telecom/hospital/transport/utility claim.", "জনপরিষেবা বিরোধের দ্রুত সমাধান।", "लोक सेवा विवाद का त्वरित निपटारा।"),
            ),
        ),
        DraftDomainSpec(
            "election_coop",
            LocalizedText("Elections, Societies & Trusts", "নির্বাচন, সমিতি ও ট্রাস্ট", "चुनाव, सोसाइटी एवं ट्रस्ट"),
            "RPA / Societies Act",
            listOf(
                tpl("el_pet", "Election Petition (Corrupt Prac.)", "নির্বাচন বাতিলের মামলা", "चुनाव याचिका", "RPA 1951 / Panchayat Act", "Declare void election & order fresh count/poll.", "ভুল নির্বাচন বাতিল ও পুনর্গণনা।", "चुनाव निरस्त व पुनर्मतगणना।"),
                tpl("el_nom", "Nomination Rejection Objection", "মনোনয়নপত্র বাতিলের আপত্তি", "नामांकन निरस्तीकरण आपत्ति", "Election Rules", "Review improper rejection of valid nomination.", "বৈধ মনোনয়ন বাতিল পুনর্বিবেচনা।", "वैध नामांकन की पुनर्विवेचना।"),
                tpl("el_rec", "Recounting Application", "ভোট পুনর্গণনার আবেদন", "मत पुनर्गणना आवेदन", "Conduct of Elections Rules", "Order transparent recount of disputed ballots.", "বিরোধপূর্ণ ব্যালটের স্বচ্ছ পুনর্গণনা।", "विवादित मतों की पुनर्गणना।"),
                tpl("el_soc", "Society Registration (MOA & Rules)", "সমিতি নিবন্ধন ও গঠনতন্ত্র", "सोसाइटी पंजीकरण (MOA)", "Societies Registration Act 1860", "Register NGO/club with governing body & bylaws.", "ক্লাব/এনজিও নিবন্ধন ও বিধিমালা।", "NGO/समिति का पंजीकरण।"),
                tpl("el_agm", "AGM Notice & Meeting Minutes", "বার্ষিক সাধারণ সভা (AGM) কার্যবিবরণী", "वार्षिक आम बैठक (AGM) कार्यवृत्त", "Societies / Coop Act", "Record quorum, audit approval & election.", "কোরাম, হিসাব অনুমোদন ও নির্বাচন।", "कोरम, लेखा अनुमोदन व चुनाव।"),
                tpl("el_sec8", "Section 8 Non-Profit Resolution", "সেকশন ৮ এনজিও রেজোলিউশন", "धारा 8 गैर-लाभकारी प्रस्ताव", "Sec. 8 Companies Act 2013", "Approve charitable objects without dividend.", "লাভবিহীন দাতব্য উদ্দেশ্য অনুমোদন।", "गैर-लाभकारी धर्मार्थ उद्देश्य।"),
                tpl("el_coop", "Co-operative Dispute (Registrar)", "সমবায় সমিতি বিরোধ আবেদন", "सहकारी समिति विवाद आवेदन", "State Co-op Societies Act", "Resolve membership/flat transfer/election dispute.", "সদস্যপদ ও নির্বাচন বিরোধ নিষ্পত্তি।", "सदस्यता/चुनाव विवाद निपटान।"),
                tpl("el_80g", "12A / 80G Tax Exemption Note", "12A / 80G কর ছাড় আবেদন বিবরণ", "12A / 80G कर छूट आवेदन", "Income Tax Act 1961", "Document genuine charitable activities & objects.", "দাতব্য কার্যক্রমের বিবরণ ও প্রত্যয়ন।", "धर्मार्थ गतिविधियों का विवरण।"),
                tpl("el_tr_am", "Trust Deed Amendment / Supp.", "ট্রাস্ট দলিল সংশোধনী খসড়া", "ट्रस्ट विलेख संशोधन", "Trusts Act / Stamp Act", "Record appointment/retirement of trustees.", "ট্রাস্টি নিয়োগ বা অবসর নথিভুক্তি।", "न्यासी नियुक्ति/सेवानिवृत्ति।"),
                tpl("el_wakf", "Waqf Tribunal Petition", "ওয়াকফ ট্রাইব্যুনাল আবেদন", "वक्फ अधिकरण याचिका", "Waqf Act (Amended)", "Challenge unauthorized transfer/survey entry.", "অবৈধ হস্তান্তর বা জরিপ চ্যালেঞ্জ।", "अवैध अंतरण/सर्वे चुनौती।"),
                tpl("el_enc", "Club / Association Show-Cause", "সমিতি সদস্য শোকজ নোটিশ", "समिति सदस्य कारण बताओ", "Association Bylaws", "Seek explanation prior to disciplinary step.", "শৃঙ্খলা ভঙ্গের কারণ দর্শানো।", "अनुशासनात्मक कारण बताओ।"),
                tpl("el_csr", "CSR Partnership Agreement", "CSR অনুদান ও অংশীদারি চুক্তি", "CSR भागीदारी अनुबंध", "Sec. 135 Companies Act", "Specify project milestones, reporting & utilization.", "প্রকল্পের লক্ষ্য ও ব্যয়ের হিসাব।", "परियोजना लक्ष्य व उपयोग रिपोर्ट।"),
            ),
        ),
        DraftDomainSpec(
            "immigration_pass",
            LocalizedText("Passport, Visa & Immigration", "পাসপোর্ট, ভিসা ও অভিবাসন", "पासपोर्ट, वीज़ा एवं आव्रजन"),
            "Passports Act 1967",
            listOf(
                tpl("im_noc", "Pending Case Passport NOC", "মামলা চলাকালীন পাসপোর্ট NOC", "पासपोर्ट हेतु न्यायालय NOC", "Passports Act Sec. 6(2)(f)", "Permit passport issuance/renewal for 10 years.", "১০ বছরের জন্য পাসপোর্ট ইস্যু/নবায়ন অনুমতি।", "पासपोर्ट जारी/नवीनीकरण अनुमति।"),
                tpl("im_writ", "Passport Hold / Impound Writ", "পাসপোর্ট স্থগিত চ্যালেঞ্জ রিট", "पासपोर्ट ज़ब्ती चुनौती रिट", "Art. 21 & 226 Constitution", "Set aside arbitrary impounding without hearing.", "শুনানি ব্যতীত পাসপোর্ট আটক বাতিল।", "सुनवाई बिना पासपोर्ट रोक निरस्त।"),
                tpl("im_spon", "Visa Financial Sponsorship Letter", "ভিসা স্পনসরশিপ প্রত্যয়ন", "वीज़ा प्रायोजन पत्र", "Immigration Documentation", "Undertake travel, stay & medical expense cover.", "ভ্রমণ, থাকা ও চিকিৎসা খরচের দায়িত্ব।", "यात्रा, ठहरने व चिकित्सा जिम्मेदारी।"),
                tpl("im_inv", "Business / Tourist Invitation", "ভিসা আমন্ত্রণ পত্র", "वीज़ा आमंत्रण पत्र", "Consular Rules", "Confirm purpose of visit & return assurance.", "সফরের উদ্দেশ্য ও প্রত্যাবর্তনের নিশ্চয়তা।", "यात्रा उद्देश्य व वापसी आश्वासन।"),
                tpl("im_oci", "OCI / Lineage Verification Aff.", "OCI ও বংশপরিচয় হলফনামা", "OCI व वंश सत्यापन शपथपत्र", "Citizenship Act 1955", "Substantiate Indian origin & lineage records.", "ভারতীয় বংশোদ্ভূত পরিচয় প্রমাণ।", "भारतीय मूल का प्रमाण।"),
                tpl("im_cons", "Minor Passport Annexure-D/C", "নাবালক পাসপোর্ট অভিভাবক সম্মতি", "नाबालिग पासपोर्ट सहमति", "Passport Rules", "Consent of single/both parents for minor travel.", "নাবালকের পাসপোর্টে পিতা-মাতার সম্মতি।", "माता-पिता की सहमति घोषणा।"),
                tpl("im_name", "Passport Name Correction Aff.", "পাসপোর্ট নাম সংশোধন হলফনামা", "पासपोर्ट नाम सुधार शपथपत्र", "Passports Act / Gazette", "Align surname/given name with Aadhaar & PAN.", "আধার/প্যান অনুযায়ী নামের সামঞ্জস্য।", "आधार/पैन अनुसार नाम सुधार।"),
                tpl("im_loc", "Look Out Circular (LOC) Quash", "লুক আউট সার্কুলার (LOC) বাতিল", "लुक आउट सर्कुलर निरस्त", "Art. 21 & 226 Constitution", "Quash indefinite LOC impairing right to travel.", "ভ্রমণ অধিকারে বাধা সৃষ্টিকারী LOC বাতিল।", "अनिश्चित LOC निरस्तीकरण।"),
                tpl("im_emp", "Overseas Employment NOC", "বিদেশে চাকরির অনাপত্তি পত্র", "विदेश रोजगार NOC", "Emigration Rules", "Employer consent and sabbatical assurance.", "নিয়োগকর্তার সম্মতি ও ছুটি নিশ্চিতকরণ।", "नियोक्ता सहमति प्रमाणन।"),
                tpl("im_marr", "Apostilled Marriage Proof Aff.", "বিদেশে বৈধ বিবাহ প্রত্যয়ন", "एपोस्टिल विवाह प्रमाण शपथपत्र", "HMA / Apostille Rules", "Confirm valid marriage for dependent visa.", "ডিপেন্ডেন্ট ভিসার জন্য বিবাহ প্রমাণ।", "आश्रित वीज़ा हेतु विवाह प्रमाण।"),
                tpl("im_ren", "Citizenship / Surrender Aff.", "নাগরিকত্ব সমর্পণ ঘোষণা", "नागरिकता त्याग घोषणा", "Citizenship Act Sec. 8", "Record surrender of Indian passport post-naturalization.", "বিদেশি নাগরিকত্বের পর পাসপোর্ট জমা।", "विदेशी नागरिकता बाद पासपोर्ट समर्पण।"),
                tpl("im_frro", "FRRO Visa Extension Application", "FRRO ভিসা মেয়াদ বৃদ্ধি আবেদন", "FRRO वीज़ा विस्तार आवेदन", "Foreigners Act Rules", "Extend medical/business/dependent stay in India.", "চিকিৎসা/ব্যবসার কারণে অবস্থানের মেয়াদ বৃদ্ধি।", "प्रवास अवधि विस्तार अनुरोध।"),
            ),
        ),
        DraftDomainSpec(
            "transport_mv",
            LocalizedText("Traffic, Challan & Transport", "ট্রাফিক চালান ও পরিবহন", "यातायात, चालान एवं परिवहन"),
            "Motor Vehicles Act 1988",
            listOf(
                tpl("mv_chal", "Lok Adalat Challan Contest", "ট্রাফিক চালান মওকুফ আবেদন", "चालान निस्तारण आवेदन", "MV Act 1988 / LSA Act", "Compound/reduce disproportionate traffic challan.", "চালান আপস নিষ্পত্তি বা জরিমানা হ্রাস।", "चालान समझौता/जुर्माना कमी।"),
                tpl("mv_rel", "Seized Vehicle Release (497 BNSS)", "আটক গাড়ি ছাড়ানোর আবেদন", "ज़ब्त वाहन मुक्ति आवेदन", "Sec. 497 BNSS / MV Act", "Release commercial/private vehicle on bond.", "বন্ডে আটককৃত গাড়ি ফেরত।", "बंधपत्र पर वाहन मुक्ति।"),
                tpl("mv_sale", "Vehicle Delivery & Sale Receipt", "গাড়ি বিক্রয় ও হস্তান্তর রসিদ", "वाहन विक्रय एवं सुपुर्दगी रसीद", "MV Act Form 29/30", "Record exact date/time (dd/MM/yyyy) of delivery.", "হস্তান্তরের সঠিক তারিখ ও সময় লিপিবদ্ধ।", "सुपुर्दगी तिथि/समय अभिलेख।"),
                tpl("mv_hyp", "Hypothecation Removal Letter", "গাড়ির লোন মুক্তি (HP বাতিল)", "वाहन ऋण मुक्ति (HP हटाना)", "Form 35 MV Rules", "Remove lender endorsement from RC.", "RC বই থেকে ব্যাংকের নাম প্রত্যাহার।", "RC से बैंक प्रभार हटाना।"),
                tpl("mv_dl", "Driving License Suspension Appeal", "ড্রাইভিং লাইসেন্স স্থগিত আপিল", "ड्राइविंग लाइसेंस बहाली अपील", "Sec. 19 MV Act", "Restore DL after hearing & bona fide plea.", "শুনানির পর লাইসেন্স পুনঃস্থাপন।", "सुनवाई उपरांत लाइसेंस बहाल।"),
                tpl("mv_perm", "Transport Permit Transfer App.", "পারমিট হস্তান্তর আবেদন (RTA)", "परमिट हस्तांतरण आवेदन", "Sec. 82 MV Act", "Transfer stage/contract carriage permit legally.", "বৈধভাবে পরিবহন পারমিট স্থানান্তর।", "वैध परमिट हस्तांतरण।"),
                tpl("mv_theft", "Vehicle Theft Insurance Claim", "গাড়ি চুরি বীমা দাবি পত্র", "वाहन चोरी बीमा दावा", "Insurance / FIR Rules", "Release IDV value on non-traceable report.", "আনট্রেস রিপোর্টের ভিত্তিতে IDV দাবি।", "न मिलने की रिपोर्ट पर IDV दावा।"),
                tpl("mv_rc", "Duplicate RC Loss Affidavit", "হারানো RC বই হলফনামা", "खोई RC का शपथपत्र", "Form 26 MV Rules", "Apply duplicate RC with police GD copy.", "GD কপিসহ ডুপ্লিকেট RC আবেদন।", "GD प्रति सहित डुप्लीकेट RC।"),
                tpl("mv_scrap", "Vehicle Scrapping Undertaking", "গাড়ি স্ক্র্যাপ অঙ্গীকারনামা", "वाहन स्क्रैप शपथपत्र", "MV Scrapping Rules", "Cancel registration & certify no pending dues.", "নিবন্ধন বাতিল ও বকেয়াহীন প্রত্যয়ন।", "पंजीकरण रद्द व बकाया नहीं।"),
                tpl("mv_ins", "Cashless Repair Ombudsman Plea", "বীমা অম্বুডসম্যান অভিযোগ", "बीमा लोकपाल शिकायत", "Insurance Ombudsman Rules", "Direct full reimbursement of garage repair bill.", "গ্যারেজ মেরামত বিল পূর্ণ পরিশোধ।", "मरम्मत बिल पूर्ण भुगतान।"),
                tpl("mv_tax", "Road Tax Refund Application", "রোড ট্যাক্স রিফান্ড আবেদন", "रोड टैक्स रिफंड आवेदन", "State MV Taxation Act", "Refund proportionate tax on NOC/inter-state shift.", "অন্য রাজ্যে স্থানান্তরে কর রিফান্ড।", "स्थानांतरण पर कर वापसी।"),
                tpl("mv_over", "Overload Challan Defence Reply", "ওভারলোডিং চালান জবাব", "ओवरलोडिंग चालान जवाब", "Sec. 194 MV Act", "Challenge defective weighbridge calibration.", "ত্রুটিপূর্ণ ওজন যন্ত্রের আপত্তি।", "त्रुटिपूर्ण तुला माप आपत्ति।"),
            ),
        ),
        DraftDomainSpec(
            "media_defam",
            LocalizedText("Media, Press & Defamation", "গণমাধ্যম, প্রেস ও মানহানি", "मीडिया, प्रेस एवं मानहानि"),
            "BNS 356 / Press Council",
            listOf(
                tpl("md_def", "Criminal Defamation Complaint", "ফৌজদারি মানহানি মামলা (BNS ৩৫৬)", "आपराधिक मानहानि परिवाद", "Sec. 356 BNS (IPC 499/500)", "Summon & prosecute publisher of false imputation.", "মিথ্যা প্রচারকারীর বিরুদ্ধে সমন ও বিচার।", "झूठे आरोप पर समन व दंड।"),
                tpl("md_civ", "Civil Defamation Damages Plaint", "দেওয়ানি মানহানি ক্ষতিপূরণ মামলা", "दीवानी मानहानि क्षतिपूर्ति", "Tort Law / CPC", "Award exemplary damages & apology publication.", "ক্ষতিপূরণ ও প্রকাশ্য ক্ষমা প্রকাশ।", "क्षतिपूर्ति एवं क्षमा प्रकाशन।"),
                tpl("md_pci", "Press Council Complaint", "প্রেস কাউন্সিলে অভিযোগ", "प्रेस परिषद शिकायत", "Press Council Act 1978", "Censure unethical yellow journalism report.", "অনৈতিক সাংবাদিকতার বিরুদ্ধে ব্যবস্থা।", "अनैतिक पत्रकारिता विरुद्ध कार्रवाई।"),
                tpl("md_ap", "Public Apology & Corrigendum", "প্রকাশ্য ক্ষমা ও সংশোধনী খসড়া", "सार्वजनिक क्षमा व शुद्धिपत्र", "Settlement Terms", "Publish unconditional retraction on same prominence.", "একই গুরুত্বসহ নিঃশর্ত সংশোধনী প্রকাশ।", "समान प्रमुखता से शुद्धिपत्र।"),
                tpl("md_griev", "OTT / Digital News Grievance", "ডিজিটাল নিউজ অভিযোগ (IT Rules)", "डिजिटल समाचार शिकायत", "IT Rules 2021 Part III", "Correct defamatory/misleading broadcast content.", "ভ্রান্ত সম্প্রচার সংশোধনের দাবি।", "भ्रामक प्रसारण सुधार।"),
                tpl("md_gag", "Pre-Publication Injunction Plea", "প্রকাশ-পূর্ব নিষেধাজ্ঞা আবেদন", "प्रकाशन-पूर्व निषेधाज्ञा", "Order XXXIX CPC", "Restrain malicious publication causing irreparable harm.", "অপূরণীয় ক্ষতির পূর্বে প্রকাশনা স্থগিত।", "अपूरणीय क्षति पूर्व रोक।"),
                tpl("md_mod", "Model / Artist Talent Release", "মডেল / শিল্পী চুক্তি ও সম্মতিপত্র", "मॉडल / कलाकार सहमति पत्र", "Copyright / Contract Act", "Grant defined media usage rights & compensation.", "প্রচারস্বত্ব ও পারিশ্রমিক নির্ধারণ।", "मीडिया उपयोग अधिकार व शुल्क।"),
                tpl("md_pub", "Book Publishing Agreement", "বই প্রকাশনা চুক্তিপত্র", "पुस्तक प्रकाशन अनुबंध", "Copyright Act 1957", "Fix royalty %, ISBN, print run & reversion clause.", "রয়্যালটি %, মুদ্রণ ও স্বত্ব শর্ত।", "रॉयल्टी व प्रकाशन शर्तें।"),
                tpl("md_inf", "Influencer / Brand Endorsement", "ব্র্যান্ড ও ইনফ্লুয়েন্সার চুক্তি", "ब्रांड विज्ञापन अनुबंध", "ASCI / CPA 2019", "Define deliverables, ASCI disclosure & exclusivity.", "বিজ্ঞাপনী ঘোষণা ও শর্ত নির্ধারণ।", "विज्ञापन प्रकटीकरण व शर्तें।"),
                tpl("md_r2f", "Right to Be Forgotten Petition", "রাইট টু বি ফরগটেন আবেদন", "भूलने का अधिकार याचिका", "Art. 21 Constitution", "De-index acquitted criminal record from search.", "খালাসপ্রাপ্ত মামলার তথ্য সার্চ থেকে অপসারণ।", "दोषमुक्त अभिलेख डी-इंडेक्स करें।"),
                tpl("md_film", "Script / Screenplay NDA & Option", "স্ক্রিপ্ট / চিত্রনাট্য NDA ও অপশন", "पटकथा NDA व विकल्प करार", "Copyright / Contract Act", "Protect story idea and grant option window.", "গল্পের স্বত্ব সুরক্ষা ও সময়সীমা।", "कथा सुरक्षा व विकल्प अवधि।"),
                tpl("md_censor", "CBFC / Certification Appeal", "চলচ্চিত্র সেন্সর আপিল আবেদন", "फिल्म प्रमाणन अपील", "Cinematograph Act 1952", "Review arbitrary film certification cuts.", "অযৌক্তিক কর্তন পুনর্বিবেচনা।", "मनमानी कटौती पुनर्विचार।"),
            ),
        ),
        DraftDomainSpec(
            "senior_women",
            LocalizedText("Senior Citizen & Child/Women", "প্রবীণ, নারী ও শিশু সুরক্ষা", "वरिष्ठ नागरिक, महिला एवं बाल"),
            "MWPSC / POCSO / JJ",
            listOf(
                tpl("sw_maint", "Senior Citizen Maintenance (2007)", "পিতামাতার ভরণপোষণ আবেদন", "वरिष्ठ नागरिक भरण-पोषण", "Sec. 5 MWPSC Act 2007", "Award monthly maintenance & peaceful residence.", "মাসিক ভাতা ও শান্তিপূর্ণ বাসস্থান।", "मासिक भत्ता व सुरक्षित निवास।"),
                tpl("sw_rev", "Cancel Gift Deed (Sec. 23 MWPSC)", "দানপত্র বাতিল (প্রবীণ সুরক্ষা ২৩)", "दान पत्र निरस्त (धारा 23)", "Sec. 23 MWPSC Act 2007", "Declare conditional gift void for neglect.", "অবহেলার কারণে শর্তযুক্ত দানপত্র বাতিল।", "उपेक्षा के कारण दान पत्र रद्द।"),
                tpl("sw_evict", "Evict Abusive Relative (Tribunal)", "অত্যাচারী আত্মীয় উচ্ছেদ আবেদন", "दुर्व्यवहार करने पर बेदखली", "MWPSC Rules / Art. 21", "Restore dignified residence of senior citizens.", "প্রবীণদের মর্যাদাপূর্ণ বাসস্থান পুনরুদ্ধার।", "वरिष्ठ नागरिकों का निवास बहाल।"),
                tpl("sw_pocso", "POCSO Support & Interim Relief", "POCSO ভুক্তভোগী অন্তর্বর্তী ক্ষতিপূরণ", "POCSO अंतरिम मुआवजा", "Sec. 33(8) POCSO Act", "Sanction immediate medical & rehabilitation grant.", "চিকিৎসা ও পুনর্বাসন অনুদান।", "चिकित्सा व पुनर्वास सहायता।"),
                tpl("sw_dv_res", "DV Shared Household Residence", "যৌথ বাসস্থানের অধিকার (ধারা ১৯)", "साझा निवास अधिकार (19 DV)", "Sec. 19 PWDVA 2005", "Restrain dispossession from shared household.", "যৌথ বাড়ি থেকে উচ্ছেদ নিষিদ্ধ।", "साझा घर से बेदखली रोक।"),
                tpl("sw_498a", "Cruelty / Dowry Demand Complaint", "পণ ও নির্যাতন অভিযোগ (BNS ৮৫)", "दहेज व क्रूरता शिकायत (85)", "Sec. 85 BNS (IPC 498A)", "Investigate cruelty & recover stridhan.", "নির্যাতন তদন্ত ও স্ত্রীধন উদ্ধার।", "क्रूरता जांच व स्त्रीधन वापसी।"),
                tpl("sw_acid", "Victim Compensation Scheme App.", "ভুক্তভোগী ক্ষতিপূরণ তহবিল আবেদন", "पीड़ित मुआवजा कोष आवेदन", "Sec. 396 BNSS (CrPC 357A)", "Disburse DLSA/SLSA victim compensation.", "DLSA/SLSA তহবিল থেকে ক্ষতিপূরণ।", "DLSA/SLSA मुआवजा भुगतान।"),
                tpl("sw_guard", "Legal Guardian (Divyangjan/Mental)", "প্রতিবন্ধী অভিভাবকত্ব সনদ", "दिव्यांग संरक्षकता प्रमाणपत्र", "National Trust / RPwD Act", "Appoint caring family member as legal guardian.", "পরিবারের সদস্যকে বৈধ অভিভাবক নিয়োগ।", "परिवार सदस्य को संरक्षक नियुक्ति।"),
                tpl("sw_adopt", "Adoption Consent / CARA Note", "দত্তক সম্মতি ও CARA নথি", "दत्तक ग्रहण सहमति पत्र", "JJ Act / HAMA 1956", "Record lawful adoption formalities.", "আইনসম্মত দত্তক প্রক্রিয়া নথিভুক্তি।", "वैध दत्तक प्रक्रिया अभिलेख।"),
                tpl("sw_child_lab", "Child Rights Rescue Complaint", "শিশু অধিকার রক্ষা অভিযোগ", "बाल अधिकार बचाव शिकायत", "CPCR / JJ Act 2015", "Produce child before CWC for care & protection.", "CWC-তে শিশু সুরক্ষা ও পুনর্বাসন।", "CWC में संरक्षण व पुनर्वास।"),
                tpl("sw_zero", "Women Helpline / Zero-Delay Memo", "নারী সুরক্ষা জরুরি পুলিশ স্মারক", "महिला सुरक्षा तत्काल ज्ञापन", "BNSS Sec. 173 / 183", "Record magistrate statement with female officer.", "মহিলা কর্মকর্তার উপস্থিতিতে জবানবন্দি।", "महिला अधिकारी समक्ष बयान।"),
                tpl("sw_alimony", "Permanent Alimony Joint Memo", "স্থায়ী খোরপোশ ও সমঝোতা স্মারক", "स्थायी निर्वाह भत्ता समझौता", "Sec. 25 HMA 1955", "Record lump-sum alimony & closure of all cases.", "এককালীন ভাতা ও সকল মামলা নিষ্পত্তি।", "एकमुश्त भत्ता व समस्त वाद बंद।"),
            ),
        ),
        DraftDomainSpec(
            "tender_govt",
            LocalizedText("Government, Tenders & Contracts", "সরকারি টেন্ডার ও ঠিকাদারি", "सरकारी निविदा एवं ठेके"),
            "Art. 299 / Contract Act",
            listOf(
                tpl("tg_bill", "Pending Govt. Contractor Bill", "সরকারি ঠিকাদার বকেয়া বিল দাবি", "सरकारी ठेकेदार बकाया बिल", "Contract Act / Art. 226", "Release admitted certified work bills with interest.", "অনুমোদিত কাজের বকেয়া বিল সুদসহ প্রদান।", "स्वीकृत कार्य बिल ब्याज सहित।"),
                tpl("tg_emd", "EMD / Security Deposit Refund", "EMD ও জামানত ফেরত আবেদন", "EMD / जमानत वापसी आवेदन", "Tender Conditions", "Return earnest money & performance deposit.", "কাজ শেষে জামানতের অর্থ ফেরত।", "कार्य पूर्ण होने पर जमा वापसी।"),
                tpl("tg_blk", "Blacklisting Show-Cause Reply", "ব্ল্যাকলিস্টিং নোটিশের জবাব", "काली सूची नोटिस का जवाब", "Natural Justice / Art. 14", "Set aside disproportionate debarment action.", "অযৌক্তিক নিষেধাজ্ঞা বাতিল।", "अनुचित ब्लैकलिस्टिंग रद्द।"),
                tpl("tg_rep", "Tender Disqualification Challenge", "টেন্ডার বাতিল চ্যালেঞ্জ আবেদন", "निविदा अयोग्यता चुनौती", "Art. 14 & 226 Constitution", "Re-evaluate technical bid fairly & objectively.", "প্রযুক্তিগত বিড নিরপেক্ষ পুনর্মূল্যায়ন।", "तकनीकी बोली का निष्पक्ष मूल्यांकन।"),
                tpl("tg_eot", "Extension of Time (EoT) Letter", "কাজের সময়সীমা বৃদ্ধি (EoT)", "कार्य अवधि विस्तार पत्र", "Public Works Contract", "Grant delay extension without liquidated damages.", "জরিমানা ব্যতীত কাজের মেয়াদ বৃদ্ধি।", "बिना दंड समय सीमा विस्तार।"),
                tpl("tg_esc", "Price Escalation Claim Notice", "মূল্যবৃদ্ধি ক্ষতিপূরণ দাবি", "मूल्य वृद्धि दावा नोटिस", "Contract Escalation Clause", "Approve statutory raw-material cost escalation.", "কাঁচামালের মূল্যবৃদ্ধির বকেয়া প্রদান।", "कच्चे माल की लागत वृद्धि भुगतान।"),
                tpl("tg_grie", "GeM Portal Dispute Resolution", "GeM পোর্টাল বিরোধ নিষ্পত্তি", "GeM पोर्टल विवाद समाधान", "GeM GTC Rules", "Resolve invoice acceptance / cancellation issue.", "চালান অনুমোদন ও বাতিল বিরোধ সমাধান।", "चालान स्वीकृति विवाद समाधान।"),
                tpl("tg_lic", "Excise / Bar / Shop License Plea", "সরকারি লাইসেন্স নবায়ন আবেদন", "सरकारी लाइसेंस नवीनीकरण", "State Licensing Rules", "Renew compliant license without arbitrary refusal.", "বৈধ লাইসেন্স সময়মতো নবায়ন।", "वैध लाइसेंस समय पर नवीनीकरण।"),
                tpl("tg_comp", "Forest / Mining Clearance Note", "খনিজ / পরিবেশ ছাড়পত্র স্মারক", "खनन / पर्यावरण स्वीकृति", "MMDR / EPA Rules", "Process pending statutory clearance transparently.", "অপেক্ষমাণ ছাড়পত্র দ্রুত নিষ্পত্তি।", "लंबित स्वीकृति का निस्तारण।"),
                tpl("tg_ld", "Waiver of Liquidated Damages", "জরিমানা মওকুফ আবেদন (LD)", "हर्जाना (LD) माफी आवेदन", "Sec. 74 Contract Act", "Waive LD where zero actual loss occurred.", "প্রকৃত ক্ষতি না হওয়ায় জরিমানা মওকুফ।", "वास्तविक हानि बिना दंड माफ।"),
                tpl("tg_arb", "Govt. Contract Arb. Notice", "সরকারি চুক্তি সালিসি নোটিশ", "सरकारी ठेका मध्यस्थता नोटिस", "Sec. 21 Arbitration Act", "Refer work disputes to independent Arbitrator.", "কাজের বিরোধ স্বাধীন সালিসিতে প্রেরণ।", "विवाद स्वतंत्र मध्यस्थ को भेजें।"),
                tpl("tg_s80", "Statutory Notice to Collector/Dept.", "কালেক্টর / দপ্তরে ৮০ CPC নোটিশ", "कलेक्टर को धारा 80 नोटिस", "Sec. 80 CPC", "Serve 60-day prior notice before civil claim.", "মামলার ৬০ দিন পূর্বে বাধ্যতামূলক নোটিশ।", "वाद पूर्व 60 दिन का नोटिस।"),
            ),
        ),
        DraftDomainSpec(
            "med_health",
            LocalizedText("Medical, Health & Insurance", "চিকিৎসা, স্বাস্থ্য ও বীমা", "चिकित्सा, स्वास्थ्य एवं बीमा"),
            "CPA / Clinical Est. Act",
            listOf(
                tpl("mh_rec", "Hospital Records Demand (72h)", "মেডিকেল রেকর্ড তলব (৭২ ঘণ্টা)", "मेडिकल रिकॉर्ड मांग (72h)", "IMC Reg. 1.3.2", "Furnish complete IPD case sheet & bills.", "সম্পূর্ণ কেস শিট ও বিলের কপি প্রদান।", "संपूर्ण केस शीट व बिल दें।"),
                tpl("mh_neg", "Medical Council Ethics Complaint", "মেডিকেল কাউন্সিলে অভিযোগ", "चिकित्सा परिषद शिकायत", "NMC / State Medical Council", "Enquire into gross negligence & consent lapse.", "চিকিৎসা অবহেলার তদন্ত ও ব্যবস্থা।", "लापरवाही की जांच व कार्रवाई।"),
                tpl("mh_tpa", "TPA Mediclaim Rejection Reply", "মেডিক্লেইম বাতিল প্রতিবাদ পত্র", "मेडिक्लेम अस्वीकृति जवाब", "IRDAI Policyholder Reg.", "Release cashless/reimbursement claim promptly.", "মেডিক্লেইম অর্থ দ্রুত পরিশোধ।", "क्लेम राशि शीघ्र भुगतान।"),
                tpl("mh_omb", "Health Insurance Ombudsman Plea", "বীমা অম্বুডসম্যান আবেদন (স্বাস্থ্য)", "स्वास्थ्य बीमा लोकपाल याचिका", "IRDAI Ombudsman Rules", "Direct insurer to settle disallowed expenses.", "বাতিলকৃত বিলের অর্থ পরিশোধের নির্দেশ।", "अस्वीकृत व्यय का भुगतान आदेश।"),
                tpl("mh_bill", "Inflated Hospital Billing Dispute", "অতিরিক্ত হাসপাতাল বিল আপত্তি", "अत्यधिक अस्पताल बिल विवाद", "Clinical Establishments Act", "Audit & refund excessive un-notified charges.", "অযৌক্তিক বাড়তি বিল ফেরত।", "अधिक बिल की जांच व वापसी।"),
                tpl("mh_cons", "Informed Surgery Consent Draft", "অস্ত্রোপচার অবহিত সম্মতিপত্র", "शल्यचिकित्सा सहमति पत्र", "Medical Ethics Rules", "Record clear risk disclosure & patient consent.", "ঝুঁকি অবহিতকরণ ও রোগীর সম্মতি।", "जोखिम जानकारी व रोगी सहमति।"),
                tpl("mh_dth", "Death Certificate Correction", "মৃত্যুসনদ সংশোধন আবেদন", "मृत्यु प्रमाणपत्र सुधार", "RBD Act 1969 Sec. 15", "Rectify clerical spelling/date error (dd/MM/yyyy).", "নাম বা তারিখের ত্রুটি সংশোধন।", "नाम/तिथि लिपिकीय त्रुटि सुधार।"),
                tpl("mh_brth", "Birth Certificate Correction", "জন্মসনদ সংশোধন ও সংযোজন", "जन्म प्रमाणपत्र सुधार", "RBD Act 1969 Sec. 15", "Insert child name or rectify parent's spelling.", "নাম সংযোজন বা বানান সংশোধন।", "नाम जोड़ना या वर्तनी सुधार।"),
                tpl("mh_pharm", "Drug Quality / Adverse Complaint", "ত্রুটিপূর্ণ ওষুধের অভিযোগ", "दोषपूर्ण दवा शिकायत", "Drugs & Cosmetics Act 1940", "Sample & inspect suspected adulterated batch.", "ভেজাল ওষুধের নমুনা পরীক্ষা।", "संदिग्ध दवा की जांच।"),
                tpl("mh_will", "Advance Medical Directive (Living)", "অ্যাডভান্স মেডিকেল ডিরেক্টিভ", "अग्रिम चिकित्सा निर्देश", "Common Cause (SC 2023)", "Appoint healthcare surrogate for end-of-life care.", "জরুরি চিকিৎসার সিদ্ধান্তে প্রতিনিধি।", "चिकित्सा निर्णय हेतु प्रतिनिधि।"),
                tpl("mh_org", "Organ / Tissue Consent Form", "অঙ্গদান সম্মতিপত্র খসড়া", "अंगदान सहमति पत्र", "THOA 1994", "Record voluntary family authorization.", "স্বেচ্ছায় পরিবারের অঙ্গদান সম্মতি।", "स्वैच्छिक पारिवारिक सहमति।"),
                tpl("mh_dis", "Disability Cert. Appeal (RPwD)", "প্রতিবন্ধী সনদ আপিল আবেদন", "दिव्यांगता प्रमाणपत्र अपील", "RPwD Act 2016", "Conduct independent appellate medical assessment.", "নিরপেক্ষ মেডিকেল বোর্ডের পুনর্মূল্যায়ন।", "निष्पक्ष मेडिकल बोर्ड जांच।"),
            ),
        ),
        DraftDomainSpec(
            "education_acad",
            LocalizedText("Education, Exam & University", "শিক্ষা, পরীক্ষা ও বিশ্ববিদ্যালয়", "शिक्षा, परीक्षा एवं विश्वविद्यालय"),
            "UGC / Art. 226",
            listOf(
                tpl("ed_reval", "Answer-Sheet RTI / Re-evaluation", "উত্তরপত্র RTI ও পুনর্মূল্যায়ন", "उत्तरपुस्तिका RTI व पुनर्मूल्यांकन", "RTI Act / CBSE Aditya Bandopadhyay", "Inspect evaluated answer scripts promptly.", "মূল্যায়িত উত্তরপত্রের কপি প্রদান।", "मूल्यांकित उत्तरपुस्तिका दिखाएं।"),
                tpl("ed_mark", "Marksheet Name / DOB Correction", "মার্কশিট নাম / জন্মতারিখ সংশোধন", "मार्कशीट नाम / जन्मतिथि सुधार", "Jigya Yadav v. CBSE (2021)", "Rectify school/board record per public documents.", "সরকারি নথি অনুযায়ী মার্কশিট সংশোধন।", "अभिलेख अनुसार सुधार करें।"),
                tpl("ed_fee", "College Fee Refund Application", "কলেজ ভর্তি ফি ফেরত আবেদন", "कॉलेज शुल्क वापसी आवेदन", "UGC Fee Refund Guidelines", "Refund tuition/caution deposit on seat withdrawal.", "ভর্তি বাতিলে টিউশন ফি ও ডিপোজিট ফেরত।", "सीट छोड़ने पर शुल्क वापसी।"),
                tpl("ed_orig", "Return of Withheld Original Docs", "আটকে রাখা মূল সনদ ফেরত", "रोके गए मूल दस्तावेज वापसी", "UGC / AICTE Mandate", "Release 10th/12th/Degree certificates unconditionally.", "শর্তহীনভাবে সকল মূল সার্টিফিকেট ফেরত।", "बिना शर्त मूल प्रमाणपत्र लौटाएं।"),
                tpl("ed_rag", "Anti-Ragging Urgent Complaint", "র‍্যাগিং বিরোধী জরুরি অভিযোগ", "रैगिंग विरोधी तत्काल शिकायत", "UGC Anti-Ragging Reg.", "Initiate immediate enquiry & hostel protection.", "তাৎক্ষণিক তদন্ত ও ছাত্র নিরাপত্তা।", "तत्काल जांच व सुरक्षा।"),
                tpl("ed_exp", "Rustication / Exam Debar Appeal", "বহিষ্কার ও পরীক্ষা নিষেধাজ্ঞা আপিল", "निष्कासन / परीक्षा रोक अपील", "Natural Justice / Art. 226", "Permit provisional exam appearance pending enquiry.", "তদন্ত চলাকালীন পরীক্ষার অনুমতি।", "जांच तक परीक्षा अनुमति।"),
                tpl("ed_sch", "Scholarship Disbursal Grievance", "বৃত্তির টাকা না পাওয়ার অভিযোগ", "छात्रवृत्ति भुगतान शिकायत", "DBT / Grievance Portal", "Clear pending sanctioned scholarship credit.", "অনুমোদিত বৃত্তির অর্থ প্রদান।", "स्वीकृत छात्रवृत्ति जारी करें।"),
                tpl("ed_adm", "Reservation / Seat Denial Writ", "ভর্তি ও সংরক্ষণ বঞ্চনা রিট", "प्रवेश व आरक्षण वंचना रिट", "Art. 15 & 226 Constitution", "Honor merit rank & statutory category quota.", "মেধা তালিকা ও সংরক্ষণ কোটা রক্ষা।", "मेधा व आरक्षण कोटा लागू।"),
                tpl("ed_emp", "Teacher / Faculty Salary Dues", "শিক্ষক / কর্মচারী বকেয়া বেতন", "शिक्षक बकाया वेतन मांग", "State Education Act", "Disburse approved grant-in-aid salary.", "অনুমোদিত বকেয়া বেতন প্রদান।", "स्वीकृत वेतन भुगतान।"),
                tpl("ed_mig", "Migration / Transfer Delay Plea", "মাইগ্রেশন ও TC বিলম্ব অভিযোগ", "माइग्रेशन / TC विलंब शिकायत", "Board / University Rules", "Issue TC/Migration within 7 working days.", "৭ কর্মদিবসে TC ও মাইগ্রেশন প্রদান।", "7 दिन में TC/माइग्रेशन दें।"),
                tpl("ed_plag", "Plagiarism Allegation Reply", "গবেষণাপত্র অভিযোগের জবাব", "शोध चोरी आरोप जवाब", "UGC Academic Integrity Reg.", "Submit cited source proof & committee appeal.", "উৎস প্রমাণসহ আপিল দাখিল।", "स्रोत प्रमाण सहित अपील।"),
                tpl("ed_aff", "Student Hostel & Conduct Aff.", "ছাত্রাবাস ও আচরণ হলফনামা", "छात्रावास व आचरण शपथपत्र", "University Admission Rules", "Affirm good conduct and anti-ragging compliance.", "সদাচরণ ও নিয়ম পালনের হলফনামা।", "सदाचरण व नियम पालन।"),
            ),
        ),
        DraftDomainSpec(
            "telecom_util",
            LocalizedText("Telecom, E-Commerce & Utilities", "টেলিকম, অনলাইন ও বিদ্যুৎ", "दूरसंचार, ई-कॉमर्स एवं बिजली"),
            "Electricity / Telecom",
            listOf(
                tpl("tu_elec", "Excess Electricity Bill Dispute", "অতিরিক্ত বিদ্যুৎ বিল অভিযোগ", "अत्यधिक बिजली बिल विवाद", "Electricity Act 2003 Sec. 42(5)", "Test defective meter & revise average billing.", "মিটার পরীক্ষা ও সঠিক বিল পুনর্নির্ধারণ।", "मीटर जांच व बिल संशोधन।"),
                tpl("tu_theft", "Sec. 126 / 135 Assessment Reply", "বিদ্যুৎ ১২৬/১৩৫ নোটিশের জবাব", "बिजली धारा 126/135 जवाब", "Electricity Act 2003", "Challenge provisional assessment & seek hearing.", "খসড়া মূল্যায়ন চ্যালেঞ্জ ও শুনানি।", "अनंतिम निर्धारण को चुनौती।"),
                tpl("tu_new", "New Electricity Connection Plea", "নতুন বিদ্যুৎ সংযোগ আবেদন", "नया बिजली कनेक्शन आवेदन", "Sec. 43 Electricity Act 2003", "Install domestic meter for lawful occupier.", "বৈধ দখলদারের নামে নতুন মিটার সংযোগ।", "वैध कब्जेदार को मीटर कनेक्शन।"),
                tpl("tu_sim", "SIM Swap / Telecom Fraud Notice", "সিম সোয়াপ ও টেলিকম প্রতারণা", "सिम स्वैप धोखाधड़ी नोटिस", "TRAI / IT Act", "Block fraudulent SIM & supply KYC logs.", "ভুয়া সিম বন্ধ ও KYC রেকর্ড সংরক্ষণ।", "फर्जी सिम बंद व KYC दें।"),
                tpl("tu_dnd", "Spam / DND Violation Complaint", "স্প্যাম ও DND ভঙ্গের অভিযোগ", "स्पैम / DND उल्लंघन शिकायत", "TRAI TCCCP Reg.", "Disconnect rogue telemarketer headers.", "অবৈধ টেলিমার্কেটিং নম্বর বন্ধ।", "अवैध कॉलिंग नंबर बंद करें।"),
                tpl("tu_air", "Flight Cancellation / Refund", "ফ্লাইট বাতিল ও ক্ষতিপূরণ দাবি", "उड़ान रद्दीकरण रिफंड दावा", "DGCA Passenger Charter", "Refund ticket + statutory delay compensation.", "টিকিট রিফান্ড ও বিলম্ব ক্ষতিপূরণ।", "टिकट वापसी व मुआवजा।"),
                tpl("tu_bag", "Lost / Damaged Baggage Claim", "হারানো লাগেজ ক্ষতিপূরণ দাবি", "खोए सामान का दावा", "Carriage by Air Act 1972", "Settle airline liability per Montreal Convention.", "বিমান সংস্থার ক্ষতিপূরণ দাবি।", "एयरलाइन क्षतिपूर्ति दावा।"),
                tpl("tu_rail", "Railway Refund / Accident Claim", "রেলওয়ে টিকিট ও দুর্ঘটনা দাবি", "रेलवे रिफंड / दुर्घटना दावा", "RCT Act 1987", "Award compensation for untoward railway incident.", "রেল দুর্ঘটনায় ক্ষতিপূরণ প্রদান।", "रेल दुर्घटना मुआवजा।"),
                tpl("tu_post", "Lost Parcel / Courier Deficiency", "কুরিয়ার / ডাক পার্সেল হারানো", "कूरियर पार्सल हानि दावा", "Consumer / Carriers Act", "Reimburse declared value & shipping fee.", "ঘোষিত মূল্য ও খরচ ফেরত।", "घोषित मूल्य व शुल्क वापसी।"),
                tpl("tu_upi", "UPI Wrong Transfer Reversal", "ভুল UPI ট্রান্সফার ফেরত দাবি", "गलत UPI ट्रांसफर वापसी", "NPCI / RBI Guidelines", "Request beneficiary bank reversal coordination.", "প্রাপক ব্যাংকের মাধ্যমে অর্থ ফেরত।", "लाभार्थी बैंक से धन वापसी।"),
                tpl("tu_gas", "PNG / LPG Billing Grievance", "গ্যাস বিল ও সংযোগ অভিযোগ", "गैस बिल व कनेक्शन शिकायत", "PNGRB / CPA 2019", "Correct estimated meter reading & refund excess.", "ভুল রিডিং সংশোধন ও অতিরিক্ত ফেরত।", "मीटर रीडिंग सुधार व वापसी।"),
                tpl("tu_isp", "Broadband Downtime Refund", "ব্রডব্যান্ড সংযোগ বিচ্ছিন্নতা দাবি", "ब्रॉडबैंड सेवा बाधित दावा", "TRAI QoS Rules", "Refund pro-rata tariff & terminate contract.", "আনুপাতিক বিল ফেরত ও চুক্তি সমাপ্তি।", "आनुपातिक शुल्क वापसी।"),
            ),
        ),
        DraftDomainSpec(
            "chamber_office",
            LocalizedText("Advocate Chamber & Practice", "আইনজীবীর চেম্বার ও পেশাগত", "अधिवक्ता चैंबर एवं अभ्यास"),
            "Bar Council Rules",
            listOf(
                tpl("ch_eng", "Client Fee & Engagement Letter", "মক্কেলের ফি ও চুক্তিপত্র", "मुवक्किल शुल्क व अनुबंध पत्र", "Bar Council Rules", "Define stage-wise professional fee & expenses.", "ধাপভিত্তিক পেশাগত ফি ও খরচ নির্ধারণ।", "चरणबद्ध शुल्क व व्यय शर्तें।"),
                tpl("ch_noc", "Advocate Change NOC Letter", "আইনজীবী পরিবর্তনের NOC", "अधिवक्ता परिवर्तन NOC", "Order III R.4 CPC", "Grant smooth consent to engage new counsel.", "নতুন আইনজীবী নিয়োগে অনাপত্তি।", "नए अधिवक्ता हेतु अनापत्ति।"),
                tpl("ch_ret", "Annual Corporate Retainer Deed", "বার্ষিক কর্পোরেট রিটেইনার চুক্তি", "वार्षिक कॉर्पोरेट रिटेनर करार", "Contract Act / Bar Rules", "Cover monthly advisory, notice drafting & opinions.", "মাসিক পরামর্শ ও নোটিশ খসড়া চুক্তি।", "मासिक सलाह एवं नोटिस प्रारूप।"),
                tpl("ch_op", "Formal Legal Opinion Format", "আনুষ্ঠানিক আইনি মতামত (Opinion)", "औपचारिक विधिक राय", "Chamber Practice", "Structure facts, issues, law, analysis & conclusion.", "তথ্য, আইন, বিশ্লেষণ ও চূড়ান্ত মতামত।", "तथ्य, विधि, विश्लेषण व निष्कर्ष।"),
                tpl("ch_conf", "Case Briefing & Conference Note", "মামলা ব্রিফিং ও মিটিং নোট", "वाद ब्रीफिंग एवं बैठक नोट", "BSA Sec. 132 Privilege", "Record privileged client instructions & dates.", "গোপনীয় নির্দেশনা ও তারিখ (dd/MM/yyyy)।", "गोपनीय निर्देश एवं तिथियां।"),
                tpl("ch_chron", "Court Chronology / Date Sheet", "মামলার তারিখের ক্রমপঞ্জি", "वाद तिथियों का कालानुक्रम", "dd/MM/yyyy Filing Format", "List chronological events with annexure pages.", "পৃষ্ঠা নম্বরসহ তারিখের ধারাবাহিক তালিকা।", "पृष्ठ संख्या सहित तिथि क्रम।"),
                tpl("ch_bill", "Professional Fee Memo / Invoice", "পেশাগত ফি বিল ও রসিদ", "व्यावसायिक शुल्क बिल", "GST / Bar Practice", "Itemize appearance, drafting & clerkage fees.", "হাজিরা, ড্রাফটিং ও খরচ বিবরণ।", "उपस्थिति, ड्राफ्टिंग व खर्च।"),
                tpl("ch_file", "Case File Handover Receipt", "মূল নথি ও ফাইল হস্তান্তর রসিদ", "मूल दस्तावेज हस्तांतरण रसीद", "Chamber Ethics", "Acknowledge return of original client papers.", "মূল নথি ফেরতের স্বাক্ষরিত রসিদ।", "मूल कागजात वापसी रसीद।"),
                tpl("ch_jun", "Junior Advocate Joining Letter", "জুনিয়র আইনজীবী যোগদান পত্র", "कनिष्ठ अधिवक्ता कार्यग्रहण", "Chamber Management", "Outline mentorship, court duties & confidentiality.", "দায়িত্ব ও গোপনীয়তার নিয়মাবলি।", "दायित्व एवं गोपनीयता शर्तें।"),
                tpl("ch_clk", "Advocate Clerk Authorization", "মুহুরি / ক্লার্ক পরিচয় ও ক্ষমতা", "अधिवक्ता क्लर्क प्राधिकार", "High Court Clerk Rules", "Authorize registered clerk for filing & inspection.", "ফাইলিং ও নথি পরীক্ষার জন্য অনুমোদন।", "दाखिला व निरीक्षण प्राधिकार।"),
                tpl("ch_aid", "Legal Aid Panel Application", "আইনি সহায়তা প্যানেল আবেদন", "विधिक सहायता पैनल आवेदन", "LSA Act 1987", "Apply to DLSA/SLSA panel advocate roster.", "DLSA/SLSA প্যানেলে অন্তর্ভুক্তির আবেদন।", "DLSA/SLSA पैनल हेतु आवेदन।"),
                tpl("ch_syn", "Synopsis & List of Dates (SC/HC)", "সিনপসিস ও তারিখের তালিকা", "सारांश एवं तिथि सूची", "SC Rules 2013 / HC Rules", "Summarize key controversy & impugned order facts.", "মূল বিরোধ ও আদেশের সংক্ষিপ্ত সার।", "मुख्य विवाद का संक्षिप्त सार।"),
            ),
        ),
    )

    val totalDraftCount: Int = domains.size * 12 * forums.size * modes.size // 37 × 12 × 10 × 5 = 22,200

    private fun buildRef(dIdx: Int, tIdx: Int, fIdx: Int, mIdx: Int): CatalogDraftRef {
        val d = domains[dIdx]
        val t = d.coreTemplates[tIdx]
        val f = forums[fIdx]
        val m = modes[mIdx]
        val serial = (dIdx * 600) + (tIdx * 50) + (fIdx * 5) + mIdx + 1
        return CatalogDraftRef(
            id = "d_${dIdx}_${tIdx}_${fIdx}_${mIdx}",
            serialNumber = serial,
            domainIndex = dIdx,
            templateIndex = tIdx,
            forumIndex = fIdx,
            modeIndex = mIdx,
            titleEn = "${t.title.en} — ${f.shortLabel} (${m.label.en})",
            titleBn = "${t.title.bn} — ${f.shortLabel} (${m.label.bn})",
            titleHi = "${t.title.hi} — ${f.shortLabel} (${m.label.hi})",
            domainName = d.name,
            forumLabel = f.shortLabel,
            modeLabel = m.label,
            statuteRef = t.statuteRef,
        )
    }

    /**
     * Fast lazy search & filter across all 15,600 deterministic drafts.
     * Stops collecting once `limit` matches are gathered so UI rendering stays instant.
     */
    fun queryDrafts(
        query: String = "",
        domainId: String? = null,
        forumId: String? = null,
        modeId: String? = null,
        offset: Int = 0,
        limit: Int = 80,
    ): Pair<List<CatalogDraftRef>, Int> {
        val q = query.trim().lowercase()
        val domainIndices = if (domainId == null || domainId == "all") {
            domains.indices.toList()
        } else {
            val idx = domains.indexOfFirst { it.id == domainId }
            if (idx >= 0) listOf(idx) else emptyList()
        }
        val forumIndices = if (forumId == null || forumId == "all") {
            forums.indices.toList()
        } else {
            val idx = forums.indexOfFirst { it.id == forumId }
            if (idx >= 0) listOf(idx) else emptyList()
        }
        val modeIndices = if (modeId == null || modeId == "all") {
            modes.indices.toList()
        } else {
            val idx = modes.indexOfFirst { it.id == modeId }
            if (idx >= 0) listOf(idx) else emptyList()
        }

        val page = ArrayList<CatalogDraftRef>(limit)
        var totalMatches = 0

        for (dIdx in domainIndices) {
            val d = domains[dIdx]
            val domainMatchesQ = q.isEmpty() ||
                d.name.en.lowercase().contains(q) ||
                d.name.bn.contains(query.trim()) ||
                d.name.hi.contains(query.trim()) ||
                d.defaultStatute.lowercase().contains(q)

            for (tIdx in d.coreTemplates.indices) {
                val t = d.coreTemplates[tIdx]
                val tplMatchesQ = domainMatchesQ ||
                    t.title.en.lowercase().contains(q) ||
                    t.title.bn.contains(query.trim()) ||
                    t.title.hi.contains(query.trim()) ||
                    t.statuteRef.lowercase().contains(q) ||
                    t.reliefSummary.en.lowercase().contains(q)

                for (fIdx in forumIndices) {
                    val f = forums[fIdx]
                    val forumMatchesQ = tplMatchesQ ||
                        f.shortLabel.lowercase().contains(q) ||
                        f.fullCourtNameEn.lowercase().contains(q)
                    if (!forumMatchesQ) continue

                    for (mIdx in modeIndices) {
                        val m = modes[mIdx]
                        if (q.isNotEmpty() && !tplMatchesQ &&
                            !m.label.en.lowercase().contains(q) &&
                            !f.shortLabel.lowercase().contains(q)
                        ) {
                            continue
                        }
                        if (totalMatches >= offset && page.size < limit) {
                            page.add(buildRef(dIdx, tIdx, fIdx, mIdx))
                        }
                        totalMatches++
                    }
                }
            }
        }
        return page to totalMatches
    }

    fun getDraftById(id: String): CatalogDraftRef? {
        val parts = id.split("_")
        if (parts.size != 5 || parts[0] != "d") return null
        val d = parts[1].toIntOrNull() ?: return null
        val t = parts[2].toIntOrNull() ?: return null
        val f = parts[3].toIntOrNull() ?: return null
        val m = parts[4].toIntOrNull() ?: return null
        if (d !in domains.indices || t !in domains[d].coreTemplates.indices || f !in forums.indices || m !in modes.indices) {
            return null
        }
        return buildRef(d, t, f, m)
    }

    fun todayDmy(): String = SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH).format(Date())

    /**
     * Generates a complete, court-ready, directly editable legal draft body in EN / BN / HI.
     */
    fun generateEditableBody(
        ref: CatalogDraftRef,
        language: AppLanguage,
        advocateName: String,
        barEnrollmentNo: String,
        chamberName: String,
        primaryCourt: String,
    ): String {
        val d = domains[ref.domainIndex]
        val t = d.coreTemplates[ref.templateIndex]
        val f = forums[ref.forumIndex]
        val m = modes[ref.modeIndex]
        val date = todayDmy()
        val adv = advocateName.ifBlank { "Advocate Full Name" }
        val bar = barEnrollmentNo.ifBlank { "WB/0000/2020" }
        val chm = chamberName.ifBlank { "Chamber Address, Contact No. & Email" }
        val place = primaryCourt.substringAfterLast(",").trim().ifBlank { "Kolkata / District" }

        return when (language) {
            AppLanguage.BANGLA -> """
${f.fullCourtNameBn}
মামলা / রেফারেন্স নং: ${f.casePrefix} ______ / ${date.takeLast(4)}
ড্রাফট নং: #${ref.serialNumber}  |  ধরণ: ${m.label.bn}

বিষয়: ${t.title.bn}
আইনি ধারা: ${t.statuteRef}

পক্ষগণ:
[বাদী / আবেদনকারী / অভিযোগকারীর নাম],
পিতা/স্বামী/মাতা: [সম্পর্কের নাম],
ঠিকানা: [পূর্ণ ঠিকানা]
                                        ... আবেদনকারী / বাদী
                    বনাম
[বিবাদী / প্রতিপক্ষ / আসামির নাম],
ঠিকানা: [পূর্ণ ঠিকানা]
                                        ... প্রতিপক্ষ / বিবাদী

মহাশয়/মহামান্য আদালত,
বিনীত নিবেদন এই যে:

১. আবেদনকারী একজন আইনানুগ নাগরিক এবং উপরিউক্ত বিষয়ে আপনার বিজ্ঞ আদালতে উপস্থিত হওয়ার পূর্ণ অধিকার সংরক্ষণ করেন।

২. ${m.clauseInstructionBn}

৩. মূল ঘটনার বিবরণ:
   (ক) [ঘটনা বা চুক্তির তারিখ (dd/MM/yyyy): __________]
   (খ) [প্রধান ঘটনা, বিরোধের সূত্র ও নথির সংক্ষিপ্ত বিবরণ এখানে লিখুন]
   (গ) [সংযুক্ত প্রমাণপত্র / Annexure-A, B, C এর তালিকা উল্লেখ করুন]

৪. আইনি ভিত্তি ও তামাদি: বর্তমান আবেদনটি ${t.statuteRef}-এর আওতায় সম্পূর্ণ আইনানুগ, সময়সীমার মধ্যে (তামাদি বহির্ভূত নয়) এবং অত্র আদালতের এক্তিয়ারভুক্ত।

৫. প্রার্থনা (Prayer):
   অতএব, মহামান্য আদালতের নিকট বিনীত প্রার্থনা যে, ন্যায়বিচারের স্বার্থে নিম্নলিখিত আদেশ মঞ্জুর করুন:
   (ক) ${t.reliefSummary.bn}
   (খ) মামলার খরচ ও আনুষঙ্গিক অন্যান্য প্রতিকার প্রদান করুন।

সত্যপাঠ (Verification):
আমি, উপরিউক্ত আবেদনকারী, ঘোষণা করিতেছি যে, অনুচ্ছেদ ১ হইতে ৫ পর্যন্ত বর্ণিত সকল তথ্য আমার জ্ঞান ও বিশ্বাসমতে সত্য।

তারিখ: $date
স্থান: $place

আবেদনকারীর স্বাক্ষর: ______________________

প্রস্তুতকারক ও উপস্থাপনকারী:
$adv
বার কাউন্সিল এনরোলমেন্ট নং: $bar
চেম্বার: $chm
            """.trimIndent()

            AppLanguage.HINDI -> """
${f.fullCourtNameHi}
वाद / संदर्भ संख्या: ${f.casePrefix} ______ / ${date.takeLast(4)}
ड्राफ्ट संख्या: #${ref.serialNumber}  |  प्रारूप: ${m.label.hi}

विषय: ${t.title.hi}
वैधानिक धारा: ${t.statuteRef}

पक्षकार:
[वादी / याचिकाकर्ता / परिवादी का नाम],
पुत्र/पुत्री/पत्नी: [संबंध],
पता: [पूर्ण पता]
                                        ... याचिकाकर्ता / वादी
                    बनाम
[प्रतिवादी / विपक्षी / अभियुक्त का नाम],
पता: [पूर्ण पता]
                                        ... प्रतिवादी / विपक्षी

महोदय / माननीय न्यायालय,
सविनय निवेदन है कि:

1. याचिकाकर्ता भारत का कानून-पालन करने वाला नागरिक है और इस कार्यवाही को प्रस्तुत करने हेतु पूर्णतः सक्षम है।

2. ${m.clauseInstructionHi}

3. मुख्य तथ्यों का विवरण:
   (क) [घटना / करार तिथि (dd/MM/yyyy): __________]
   (ख) [विवाद के प्रमुख तथ्य एवं संदर्भित दस्तावेजों का विवरण यहां संपादित करें]
   (ग) [संलग्नक सूची: Annexure-A, B, C]

4. विधिक आधार एवं परिसीमा: यह याचिका ${t.statuteRef} के अंतर्गत पूर्णतः पोषणीय, परिसीमा के भीतर तथा इस माननीय न्यायालय के क्षेत्राधिकार में है।

5. प्रार्थना (Prayer):
   अतः माननीय न्यायालय से विनम्र प्रार्थना है कि:
   (क) ${t.reliefSummary.hi}
   (ख) वाद व्यय एवं अन्य न्यायोचित राहत प्रदान की जाए।

सत्यापन (Verification):
मैं, उपरोक्त याचिकाकर्ता, सत्यापित करता/करती हूं कि अनुच्छेद 1 से 5 तक वर्णित तथ्य मेरे ज्ञान व विश्वास के अनुसार सत्य हैं।

दिनांक: $date
स्थान: $place

याचिकाकर्ता के हस्ताक्षर: ______________________

द्वारा प्रस्तुत:
$adv
बार पंजीयन सं.: $bar
चैंबर: $chm
            """.trimIndent()

            AppLanguage.ENGLISH -> """
${f.fullCourtNameEn.uppercase(Locale.ENGLISH)}
CASE / REF. NO.: ${f.casePrefix} ______ of ${date.takeLast(4)}
CATALOG ID: #${ref.serialNumber} (${ref.id})  |  EDITION: ${m.label.en.uppercase(Locale.ENGLISH)}

SUBJECT: ${t.title.en.uppercase(Locale.ENGLISH)}
STATUTORY PROVISION: ${t.statuteRef}

BETWEEN:
[Name of Petitioner / Plaintiff / Complainant / Executant],
S/o, D/o, W/o: [Parent / Spouse Name], Aged about [__] years,
Residing at: [Full Postal Address, PIN]
                                        ... Petitioner / Plaintiff / First Party
                    VERSUS
[Name of Respondent / Defendant / Opposite Party / Accused],
Residing at / Office at: [Full Postal Address, PIN]
                                        ... Respondent / Defendant / Second Party

MOST RESPECTFULLY SHOWETH:

1. That the Petitioner / Plaintiff is a law-abiding citizen of India and has full locus standi to institute and prosecute the present ${t.title.en} before this Hon'ble Forum.

2. ${m.clauseInstructionEn}

3. BRIEF MATERIAL FACTS:
   (a) On [dd/MM/yyyy], [insert core transaction, agreement, incident or order giving rise to cause of action].
   (b) Copies of supporting documents, notices, receipts, and records are annexed hereto and collectively marked as Annexure "A" to "C".
   (c) Despite repeated bona fide requests / statutory notice dated [dd/MM/yyyy], the Opposite Party has failed, neglected, or refused to comply with its lawful obligations.

4. CAUSE OF ACTION, JURISDICTION & LIMITATION:
   The cause of action arose on [dd/MM/yyyy] and is continuing within the territorial and pecuniary jurisdiction of this Hon'ble Forum. The present proceeding is filed within the prescribed statutory period of limitation under ${t.statuteRef}.

5. PRAYER / RELIEF SOUGHT:
   In view of the facts and circumstances stated hereinabove, it is most respectfully prayed that this Hon'ble Court / Authority may be pleased to:
   (a) ${t.reliefSummary.en}
   (b) Award costs of the present proceeding in favour of the Petitioner / Plaintiff.
   (c) Pass such other or further order(s) as this Hon'ble Forum may deem fit and proper in the interest of justice.

VERIFICATION:
I, the above-named Petitioner / Plaintiff / Deponent, do hereby verify that the contents of paragraphs 1 to 5 are true and correct to the best of my knowledge, belief, and information derived from records.

Date: $date
Place: $place

Signature of Party / Deponent: ______________________

DRAFTED & FILED BY:
$adv
Advocate | Bar Council Enrolment No.: $bar
Chamber: $chm
Court: $primaryCourt
            """.trimIndent()
        }
    }
}
