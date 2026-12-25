package com.example.domain.library

import android.content.Context
import com.example.core.i18n.AppLanguage

data class ScRulesChapter(
    val number: Int,
    val titleEn: String,
    val titleBn: String,
    val titleHi: String,
    val bgHex: Long,
    val accentHex: Long,
    val subParts: List<ScRulesSubPart> = emptyList(),
) {
    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> titleBn
        AppLanguage.HINDI -> titleHi
        AppLanguage.ENGLISH -> titleEn
    }
}

data class ScRulesSubPart(
    val code: String,
    val titleEn: String,
    val sectionCount: Int,
    val rangeLabel: String,
)

data class ScRulesEntry(
    val id: String,
    val chapter: Int,
    val subPartCode: String = "",
    val orderNo: String,
    val title: String,
    val en: String,
    val bn: String,
    val hi: String,
    val reference: String,
) {
    fun explanation(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> bn.ifBlank { en }
        AppLanguage.HINDI -> hi.ifBlank { en }
        AppLanguage.ENGLISH -> en
    }

    fun audioScript(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> "সুপ্রিম কোর্ট রুলস ২০১৩, $orderNo: $title। ব্যাখ্যা: $bn। রেফারেন্স: $reference।"
        AppLanguage.HINDI -> "सुप्रीम कोर्ट रूल्स 2013, $orderNo: $title। व्याख्या: $hi। संदर्भ: $reference।"
        AppLanguage.ENGLISH -> "Supreme Court Rules, 2013. $orderNo: $title. Explanation: $en. Reference: $reference."
    }

    fun matchesQuery(rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        return orderNo.lowercase().contains(q) ||
            title.lowercase().contains(q) ||
            en.lowercase().contains(q) ||
            bn.lowercase().contains(q) ||
            hi.lowercase().contains(q) ||
            reference.lowercase().contains(q)
    }
}

object SupremeCourtRulesData {
    private const val PREFS_NAME = "sc_rules_2013_prefs"
    const val OFFICIAL_CITATION = "G.S.R. 368(E), dated 27/05/2014 (w.e.f. 19/08/2014) • Art. 145 of the Constitution of India"
    const val OFFICIAL_URL = "https://www.sci.gov.in/supreme-court-rules-2013/"

    val actDetailSummary = LocalizedText(
        en = "The Supreme Court Rules, 2013 regulate the practice and procedure of the Supreme Court of India under Article 145 of the Constitution. Notified vide G.S.R. 368(E) on 27/05/2014 and effective from 19/08/2014, they replaced the Supreme Court Rules, 1966. Organized into 9 Chapters/Parts covering 57 Orders (I–LVII) and 4 Schedules (97 total statutory entries).",
        bn = "সুপ্রিম কোর্ট রুলস, ২০১৩ সংবিধানের অনুচ্ছেদ ১৪৫-এর অধীনে ভারতের সুপ্রিম কোর্টের কার্যপদ্ধতি ও অনুশীলন নিয়ন্ত্রণ করে। ২৭/০৫/২০১৪ তারিখে G.S.R. 368(E) বিজ্ঞপ্তির মাধ্যমে জারি এবং ১৯/০৮/২০১৪ থেকে কার্যকর; এটি ১৯৬৬ সালের বিধিমালা প্রতিস্থাপন করে। এতে ৯টি অধ্যায়, ৫৭টি অর্ডার (I–LVII) এবং ৪টি তফসিল (মোট ৯৭টি এন্ট্রি) রয়েছে।",
        hi = "सुप्रीम कोर्ट रूल्स, 2013 संविधान के अनुच्छेद 145 के अंतर्गत भारत के सर्वोच्च न्यायालय की प्रक्रिया और अभ्यास को विनियमित करते हैं। G.S.R. 368(E) दिनांक 27/05/2014 द्वारा अधिसूचित और 19/08/2014 से प्रभावी। इनमें 9 अध्याय, 57 आदेश (I–LVII) और 4 अनुसूचियां (कुल 97 प्रविष्टियां) हैं।",
    )

    val chapters: List<ScRulesChapter> = listOf(
        ScRulesChapter(1, "GENERAL", "সাধারণ বিধান", "सामान्य", 0xFFE3F0FCL, 0xFF2563EBL),
        ScRulesChapter(
            2, "APPELLATE JURISDICTION", "আপিল এখতিয়ার", "अपीलीय अधिकारिता", 0xFFE0F5F1L, 0xFF0D9488L,
            listOf(
                ScRulesSubPart("A", "A. General", 3, "XVI–XVIII"),
                ScRulesSubPart("B", "B. Civil Appeals", 1, "XIX"),
                ScRulesSubPart("C", "C. Criminal Appeals", 1, "XX"),
                ScRulesSubPart("D", "D. Special Leave Petitions under Art. 136", 2, "XXI–XXII"),
                ScRulesSubPart("E", "E. Appeals under Special Acts", 2, "XXIII–XXIV"),
            ),
        ),
        ScRulesChapter(
            3, "ORIGINAL JURISDICTION", "মূল এখতিয়ার", "मूल अधिकारिता", 0xFFFEF3DEL, 0xFFD97706L,
            listOf(
                ScRulesSubPart("A", "A. Original Suits", 13, "XXV–XXXVII"),
                ScRulesSubPart("B", "B. Petitions under Art. 32", 1, "XXXVIII"),
                ScRulesSubPart("C", "C. Applications for Transfer of Cases", 3, "XXXIX–XLI"),
                ScRulesSubPart("D", "D. References", 4, "XLII–XLV"),
                ScRulesSubPart("E", "E. Election Petitions", 1, "XLVI"),
            ),
        ),
        ScRulesChapter(4, "REVIEW", "পুনর্বিবেচনা (Review)", "पुनर्विलोकन", 0xFFE2F4EAL, 0xFF15803DL),
        ScRulesChapter(5, "COSTS", "খরচ (Costs)", "खर्च / व्यय", 0xFFEDE9FEL, 0xFF7C3AEDL),
        ScRulesChapter(6, "MISCELLANEOUS", "বিবিধ", "विविध", 0xFFFDECE4L, 0xFFC2410CL),
        ScRulesChapter(7, "DESTRUCTION OF RECORDS", "নথি বিনষ্টকরণ", "अभिलेखों का विनाश", 0xFFFDE8E8L, 0xFFDC2626L),
        ScRulesChapter(8, "REPEAL", "রহিতকরণ", "निरसन", 0xFFFCE7F3L, 0xFFBE185DL),
        ScRulesChapter(
            9, "SCHEDULES", "তফসিলসমূহ", "अनुसूचियां", 0xFFE3F0FCL, 0xFF2563EBL,
            listOf(
                ScRulesSubPart("S1", "First Schedule (Rules for AOR Exam)", 2, "I–II"),
                ScRulesSubPart("S2", "Second Schedule (Court Fees)", 3, "I–III"),
                ScRulesSubPart("S3", "Third Schedule (Table of Fees)", 4, "I–IV"),
                ScRulesSubPart("S4", "Fourth Schedule (Prescribed Forms)", 31, "Form 1–31"),
            ),
        ),
    )

    private fun e(
        id: String,
        ch: Int,
        sub: String,
        order: String,
        title: String,
        en: String,
        bn: String,
        hi: String,
        ref: String = "SC Rules, 2013 • $order • $OFFICIAL_CITATION",
    ) = ScRulesEntry(id = id, chapter = ch, subPartCode = sub, orderNo = order, title = title, en = en, bn = bn, hi = hi, reference = ref)

    val entries: List<ScRulesEntry> = listOf(
        // CHAPTER 1 — GENERAL (15 Orders: I–XV)
        e("sc_I", 1, "", "Order I", "Interpretation", "Short title, commencement, and definitions including Advocate-on-Record, Court, Registry, Senior Advocate, and Vacation.", "সংক্ষিপ্ত শিরোনাম, প্রবর্তন এবং অ্যাডভোকেট-অন-রেকর্ড, আদালত, রেজিস্ট্রি ও সিনিয়র অ্যাডভোকেটসহ সংজ্ঞা।", "संक्षिप्त नाम, प्रारंभ और एडवोकेट-ऑन-रिकॉर्ड, न्यायालय, रजिस्ट्री व वरिष्ठ अधिवक्ता की परिभाषाएं।"),
        e("sc_II", 1, "", "Order II", "Offices of the Court: Sittings and Vacation", "Court hours, sittings, registry working days, summer/winter vacations, and vacation judge powers.", "আদালতের কার্যসময়, রেজিস্ট্রির কাজের দিন, গ্রীষ্ম ও শীতকালীন অবকাশ এবং ভ্যাকেশন জজের ক্ষমতা।", "न्यायालय समय, रजिस्ट्री कार्यदिवस, अवकाश और अवकाशकालीन न्यायाधीश की शक्तियां।"),
        e("sc_III", 1, "", "Order III", "Officers of the Court", "Duties and powers of the Secretary General, Registrar, Additional Registrars, and Deputy Registrars.", "সেক্রেটারি জেনারেল, রেজিস্ট্রার ও ডেপুটি রেজিস্ট্রারের দায়িত্ব এবং প্রশাসনিক ক্ষমতা।", "महासचिव, रजिस्ट्रार और उप-रजिस्ट्रार के कर्तव्य व प्रशासनिक शक्तियां।"),
        e("sc_IV", 1, "", "Order IV", "Advocates", "Categories of advocates (Senior Advocates, Advocates-on-Record, other advocates), designation, appearance, and vakalatnama.", "সিনিয়র অ্যাডভোকেট, অ্যাডভোকেট-অন-রেকর্ড ও অন্যান্য আইনজীবীর শ্রেণিবিভাগ, উপস্থিতি ও ওকালতনামা।", "वरिष्ठ अधिवक्ता, एडवोकेट-ऑन-रिकॉर्ड व अन्य अधिवक्ताओं की श्रेणी, उपस्थिति और वकालतनामा।"),
        e("sc_V", 1, "", "Order V", "Business in Chambers", "Matters heard by a Judge in Chambers (single-judge chamber applications, condonation, substitution, withdrawal, defects).", "চেম্বারে একক বিচারপতি কর্তৃক নিষ্পত্তিযোগ্য আবেদনসমূহ (বিলম্ব মওকুফ, প্রতিস্থাপন, প্রত্যাহার ইত্যাদি)।", "कक्ष (चैंबर) में एकल न्यायाधीश द्वारा सुने जाने वाले मामले एवं आवेदन।"),
        e("sc_VI", 1, "", "Order VI", "Constitution of Division Courts and Powers of a Single Judge", "Bench strength (Division Benches, Constitution Benches under Art. 145(3)) and single-judge chamber jurisdiction.", "ডিভিশন বেঞ্চ ও সাংবিধানিক বেঞ্চ গঠন (অনুচ্ছেদ ১৪৫(৩)) এবং একক বিচারপতির এখতিয়ার।", "खंडपीठ एवं संविधान पीठ का गठन (अनुच्छेद 145(3)) तथा एकल न्यायाधीश की शक्तियां।"),
        e("sc_VII", 1, "", "Order VII", "Proceedings by or Against Minors or Persons of Unsound Mind", "Appointment of next friend or guardian ad litem for minors and persons of unsound mind in Supreme Court proceedings.", "নাবালক বা অপ্রকৃতিস্থ ব্যক্তির পক্ষে বা বিরুদ্ধে মামলায় নেক্সট ফ্রেন্ড বা গার্ডিয়ান অ্যাড লিটেম নিয়োগ।", "अवयस्क या अस्वस्थचित्त व्यक्ति की ओर से या विरुद्ध कार्यवाही में वाद-मित्र या संरक्षक की नियुक्ति।"),
        e("sc_VIII", 1, "", "Order VIII", "Documents", "Formatting, paper size, margins, typed/printed copies, annexures, verification, and filing standards for pleadings.", "নথিপত্রের ফরম্যাট, কাগজের মাপ, মার্জিন, অ্যানেক্সার ও দাখিলের মানদণ্ড।", "दस्तावेजों का प्रारूप, पृष्ठ आकार, हाशिए, संलग्नक व दाखिला मानक।"),
        e("sc_IX", 1, "", "Order IX", "Affidavits", "Form, swearing, notarization, verification clauses, and personal knowledge requirements for affidavits filed before SC.", "হলফনামার কাঠামো, শপথ, সত্যায়ন এবং ব্যক্তিগত জ্ঞান সংক্রান্ত বিধান।", "शपथपत्र का प्रारूप, सत्यापन और व्यक्तिगत ज्ञान संबंधी प्रावधान।"),
        e("sc_X", 1, "", "Order X", "Inspection and Search", "Inspection of case records by parties/advocates, search fees, and restrictions on confidential records.", "পক্ষ ও আইনজীবী কর্তৃক মামলার নথি পরিদর্শন, অনুসন্ধান ফি এবং গোপনীয় নথির সীমাবদ্ধতা।", "पक्षकारों व अधिवक्ताओं द्वारा अभिलेख निरीक्षण, खोज शुल्क और गोपनीय अभिलेख प्रतिबंध।"),
        e("sc_XI", 1, "", "Order XI", "Judgments, Decrees and Orders", "Pronouncement of judgments, signing of decrees and orders, clerical corrections, and certified copies.", "রায় ঘোষণা, ডিক্রি ও আদেশে স্বাক্ষর, করণিক সংশোধন এবং সার্টিফাইড কপি।", "निर्णय सुनाना, डिक्री व आदेश पर हस्ताक्षर, लिपिकीय संशोधन एवं प्रमाणित प्रतियां।"),
        e("sc_XII", 1, "", "Order XII", "Payment into and out of Court", "Deposits of security/money into Court, treasury Challans, investments, and withdrawal procedure.", "আদালতে জামানত বা অর্থ জমা, বিনিয়োগ এবং অর্থ উত্তোলনের পদ্ধতি।", "न्यायालय में राशि जमा करना, निवेश और आहरण प्रक्रिया।"),
        e("sc_XIII", 1, "", "Order XIII", "Copies", "Application, urgency charges, and issuance of certified copies of judgments, orders, pleadings, and exhibits.", "রায়, আদেশ ও নথির সার্টিফাইড কপি পাওয়ার আবেদন ও ফি।", "निर्णयों, आदेशों और अभिवचनों की प्रमाणित प्रतियां प्राप्त करने की प्रक्रिया।"),
        e("sc_XIV", 1, "", "Order XIV", "Payment of Court Fees", "Modes of paying court fees, adhesive stamps, electronic payment, and refund provisions.", "কোর্ট ফি পরিশোধের পদ্ধতি, স্ট্যাম্প, ই-পেমেন্ট এবং ফি ফেরতের নিয়ম।", "न्यायालय शुल्क भुगतान, स्टाम्प, ई-भुगतान और वापसी के नियम।"),
        e("sc_XV", 1, "", "Order XV", "Presentation of Petitions, Appeals, etc.", "Limitation check, scrutiny of defects by Registry, refiling timelines, and lodging caveats.", "মামলা দাখিল, রেজিস্ট্রির ত্রুটি পরীক্ষা, পুনরায় দাখিলের সময়সীমা ও ক্যাভিয়েট দাখিল।", "याचिका व अपील प्रस्तुति, त्रुटि जांच, पुनः दाखिला समयसीमा एवं कैविएट।"),

        // CHAPTER 2 — APPELLATE JURISDICTION (9 Orders: XVI–XXIV)
        e("sc_XVI", 2, "A", "Order XVI", "Appeals on Certificate by High Court", "Procedure for appeals admitted on High Court certificate under Articles 132, 133, and 134 of the Constitution.", "সংবিধানের অনুচ্ছেদ ১৩২, ১৩৩ ও ১৩৪-এর অধীনে হাইকোর্টের সার্টিফিকেটে আপিলের পদ্ধতি।", "अनुच्छेद 132, 133 और 134 के अंतर्गत उच्च न्यायालय के प्रमाणपत्र पर अपील।"),
        e("sc_XVII", 2, "A", "Order XVII", "Withdrawal, Non-Prosecution and Abatement", "Dismissal for default/non-prosecution, withdrawal of appeals, and abatement upon death of a party.", "আপিল প্রত্যাহার, তদারকির অভাবে খারিজ এবং পক্ষের মৃত্যুতে অ্যাবেটমেন্ট।", "अपील वापस लेना, अभियोजन अभाव में खारिजी और उपशमन (अब्बेटमेंट)।"),
        e("sc_XVIII", 2, "A", "Order XVIII", "Appeals by Indigent Persons", "Exemption from court fees and security deposit for indigent appellants under Order XVIII.", "নিঃস্ব আপিলকারীদের কোর্ট ফি ও জামানত মওকুফের বিধান।", "निर्धन अपीलार्थियों हेतु न्यायालय शुल्क व जमानत से छूट।"),
        e("sc_XIX", 2, "B", "Order XIX", "Civil Appeals", "Lodging petition of appeal, preparation of record, statement of case, and hearing in civil appeals.", "দেওয়ানি আপিল দাখিল, রেকর্ড প্রস্তুতি, স্টেটমেন্ট অব কেস ও শুনানি।", "सिविल अपील दाखिल करना, अभिलेख तैयारी, वाद-विवरण एवं सुनवाई।"),
        e("sc_XX", 2, "C", "Order XX", "Criminal Appeals", "Criminal appeals from High Court decisions (incl. death sentence confirmation), surrender proof, jail petitions, and bail.", "ফৌজদারি আপিল (মৃত্যুদণ্ডসহ), আত্মসমর্পণের প্রমাণ, জেল পিটিশন ও জামিন পদ্ধতি।", "आपराधिक अपील, आत्मसमर्पण प्रमाण, जेल याचिका और जमानत प्रक्रिया।"),
        e("sc_XXI", 2, "D", "Order XXI", "Special Leave Petitions (Civil)", "Filing SLPs under Art. 136 in civil matters: limitation (90/60 days), synopsis, list of dates, questions of law, and caveat.", "অনুচ্ছেদ ১৩৬-এর অধীনে সিভিল SLP দাখিল, তামাদি (৯০/৬০ দিন), সিনপসিস ও আইনের প্রশ্ন।", "अनुच्छेद 136 के तहत सिविल विशेष अनुमति याचिका (SLP), परिसीमा और विधि के प्रश्न।"),
        e("sc_XXII", 2, "D", "Order XXII", "Special Leave Petitions (Criminal)", "Filing criminal SLPs under Art. 136, surrender certificate requirements, bail prayers, and exemption applications.", "ফৌজদারি SLP দাখিল, আত্মসমর্পণ সনদ, জামিনের আবেদন ও অব্যাহতি প্রার্থনা।", "आपराधिक SLP, आत्मसमर्पण प्रमाणपत्र, जमानत प्रार्थना और छूट आवेदन।"),
        e("sc_XXIII", 2, "E", "Order XXIII", "Appeals under Special Acts", "Statutory appeals directly before the Supreme Court under special Acts (e.g., Consumer Protection, SEBI, TRAI, Companies, NGT).", "বিশেষ আইনের (ক্রেতা সুরক্ষা, SEBI, NGT, কোম্পানি ইত্যাদি) অধীনে সরাসরি আপিল।", "विशेष अधिनियमों (उपभोक्ता संरक्षण, SEBI, NGT, कंपनी आदि) के तहत सीधे अपील।"),
        e("sc_XXIV", 2, "E", "Order XXIV", "Appeals under Special Acts — Procedure & Paper Books", "Preparation of records, paper books, notice issuance, and disposal timelines for statutory special appeals.", "বিশেষ আইনের আপিলে পেপার বুক, নোটিশ জারি ও নিষ্পত্তির সময়সীমা।", "विशेष अपील में पेपर बुक, नोटिस तामील और निस्तारण प्रक्रिया।"),

        // CHAPTER 3 — ORIGINAL JURISDICTION (22 Orders: XXV–XLVI)
        e("sc_XXV", 3, "A", "Order XXV", "Original Suits — General", "Commencement and scope of original suits between Centre and States or States under Article 131.", "অনুচ্ছেদ ১৩১-এর অধীনে কেন্দ্র ও রাজ্যের মধ্যে মূল মোকদ্দমার প্রারম্ভ ও পরিধি।", "अनुच्छेद 131 के अंतर्गत केंद्र-राज्य व अंतर-राज्यीय मूल वाद।"),
        e("sc_XXVI", 3, "A", "Order XXVI", "Plaints", "Mandatory contents, verification, jurisdiction averments, and rejection grounds for plaints in original suits.", "মূল মোকদ্দমার আরজির বাধ্যতামূলক বিষয়বস্তু, সত্যায়ন ও প্রত্যাখ্যানের কারণ।", "मूल वाद में वादपत्र की विषयवस्तु, सत्यापन एवं अस्वीकृति आधार।"),
        e("sc_XXVII", 3, "A", "Order XXVII", "Issue and Service of Summons", "Issuance and service of summons to Union/State defendants via Attorney General/Standing Counsel.", "ইউনিয়ন বা রাজ্য বিবাদীদের ওপর সমন জারি ও তামিলের পদ্ধতি।", "केंद्र व राज्य प्रतिवादियों पर समन जारी करना एवं तामील।"),
        e("sc_XXVIII", 3, "A", "Order XXVIII", "Written Statement, Set-Off and Counter-Claim", "Filing timelines for written statements, set-off pleas, and counter-claims in original suits.", "জবাব দাখিল, সেট-অফ এবং কাউন্টার-ক্লেমের সময়সীমা ও পদ্ধতি।", "लिखित कथन, प्रतिसंतुलन व प्रतिदावा दाखिल करने की प्रक्रिया।"),
        e("sc_XXIX", 3, "A", "Order XXIX", "Discovery and Inspection", "Interrogatories, discovery of documents, affidavit of documents, and inspection orders.", "নথি উদ্ঘাটন, প্রশ্নমালা (Interrogatories) এবং পরিদর্শনের আদেশ।", "प्रकटीकरण, परिप्रश्न और दस्तावेज निरीक्षण।"),
        e("sc_XXX", 3, "A", "Order XXX", "Admissions", "Notice to admit documents or facts and judgment on admissions.", "নথি বা তথ্য স্বীকারের নোটিশ এবং স্বীকৃতির ভিত্তিতে রায়।", "तथ्यों व दस्तावेजों की स्वीकृति का नोटिस।"),
        e("sc_XXXI", 3, "A", "Order XXXI", "Summoning and Attendance of Witnesses", "Subpoenas, summons for witness testimony or document production, and expenses.", "সাক্ষীকে তলব, নথি হাজিরের সমন ও সাক্ষীর খরচ।", "गवाहों को बुलाना, उपस्थिति और व्यय।"),
        e("sc_XXXII", 3, "A", "Order XXXII", "Adjournments", "Conditions, grounds, and costs for granting adjournments in original suits.", "মুলতবির শর্ত, কারণ এবং খরচ আরোপের নিয়ম।", "स्थगन (एडजर्नमेंट) की शर्तें एवं व्यय।"),
        e("sc_XXXIII", 3, "A", "Order XXXIII", "Hearing of the Suit", "Trial sequence, opening statements, examination/cross-examination, and recording evidence.", "মোকদ্দমার শুনানি, জবানবন্দি, জেরা ও সাক্ষ্য লিপিবদ্ধকরণ।", "वाद की सुनवाई, मुख्य परीक्षा व प्रतिपरीक्षा।"),
        e("sc_XXXIV", 3, "A", "Order XXXIV", "Interim Orders & Injunctions", "Applications for interim stay, injunctions, status quo, and receivership.", "অন্তর্বর্তী স্থগিতাদেশ, নিষেধাজ্ঞা ও রিসিভার নিয়োগের আবেদন।", "अंतरिम आदेश, निषेधाज्ञा और रिसीवर नियुक्ति।"),
        e("sc_XXXV", 3, "A", "Order XXXV", "Payment into Court in Suits", "Deposit of disputed sums by defendants to satisfy or defend original suits.", "বিতর্কিত অর্থ আদালতে জমার বিধান।", "वाद में विवादित राशि न्यायालय में जमा करना।"),
        e("sc_XXXVI", 3, "A", "Order XXXVI", "Compromise and Consent Decrees", "Recording lawful compromises and passing consent decrees.", "বৈধ আপসনামা লিপিবদ্ধকরণ ও সম্মতিসূচক ডিক্রি।", "समझौता दर्ज करना और सहमति डिक्री।"),
        e("sc_XXXVII", 3, "A", "Order XXXVII", "Execution of Decrees", "Enforcement and transmission of original suit decrees to competent courts.", "মূল মোকদ্দমার ডিক্রি জারি ও কার্যকর করার পদ্ধতি।", "मूल वाद की डिक्रियों का निष्पादन।"),
        e("sc_XXXVIII", 3, "B", "Order XXXVIII", "Proceedings for Enforcement of Fundamental Rights (Art. 32)", "Habeas Corpus, Mandamus, Prohibition, Quo Warranto, Certiorari writ petitions and PILs under Article 32.", "অনুচ্ছেদ ৩২-এর অধীনে মৌলিক অধিকার রক্ষায় রিট (হেবিয়াস কর্পাস, ম্যান্ডামাস ইত্যাদি) ও জনস্বার্থ মামলা (PIL)।", "अनुच्छेद 32 के अंतर्गत मूल अधिकार प्रवर्तन हेतु रिट याचिकाएं व जनहित याचिका (PIL)।"),
        e("sc_XXXIX", 3, "C", "Order XXXIX", "Applications for Transfer under Art. 139A", "Withdrawal/transfer of cases involving identical substantial questions of law from High Courts to Supreme Court.", "একই গুরুত্বপূর্ণ আইনের প্রশ্ন জড়িত মামলা হাইকোর্ট থেকে সুপ্রিম কোর্টে স্থানান্তর (অনুচ্ছেদ ১৩৯A)।", "अनुच्छेद 139A के तहत समान विधि प्रश्नों वाले वादों का अंतरण।"),
        e("sc_XL", 3, "C", "Order XL", "Transfer Petitions (Civil — Sec. 25 CPC)", "Inter-state transfer of civil suits, matrimonial/family cases, and appeals under S.25 CPC.", "দেওয়ানি ও পারিবারিক মামলা এক রাজ্য থেকে অন্য রাজ্যে স্থানান্তর (CPC ধারা ২৫)।", "सिविल प्रक्रिया संहिता की धारा 25 के अंतर्गत अंतर-राज्यीय अंतरण याचिकाएं।"),
        e("sc_XLI", 3, "C", "Order XLI", "Transfer Petitions (Criminal — Sec. 406 CrPC / Sec. 446 BNSS)", "Inter-state transfer of criminal cases and trials for expedient ends of justice.", "ন্যায়বিচারের স্বার্থে ফৌজদারি মামলা এক রাজ্য থেকে অন্য রাজ্যে স্থানান্তর (CrPC ৪০৬ / BNSS ৪৪৬)।", "आपराधिक मामलों का अंतर-राज्यीय अंतरण (CrPC 406 / BNSS 446)।"),
        e("sc_XLII", 3, "D", "Order XLII", "Special References under Art. 143", "Presidential references seeking Supreme Court advisory opinion on questions of law or fact.", "অনুচ্ছেদ ১৪৩-এর অধীনে রাষ্ট্রপতির বিশেষ পরামর্শমূলক রেফারেন্স।", "अनुच्छेद 143 के अंतर्गत राष्ट्रपति के विशेष संदर्भ।"),
        e("sc_XLIII", 3, "D", "Order XLIII", "References under Art. 317(1)", "Inquiries into alleged misbehaviour of UPSC/State PSC Chairpersons or Members.", "অনুচ্ছেদ ৩১৭(১)-এর অধীনে UPSC/PSC সদস্যদের বিরুদ্ধে তদন্ত রেফারেন্স।", "अनुच्छेद 317(1) के अंतर्गत लोक सेवा आयोग सदस्यों संबंधी जांच।"),
        e("sc_XLIV", 3, "D", "Order XLIV", "Tax References", "Statutory tax references submitted under Direct/Indirect Tax enactments.", "কর আইন সংক্রান্ত সংবিধিবদ্ধ রেফারেন্স।", "कर कानूनों के अंतर्गत संदर्भ।"),
        e("sc_XLV", 3, "D", "Order XLV", "References under Other Enactments", "References under Competition Act, RTI Act, or other special central statutes.", "অন্যান্য কেন্দ্রীয় আইনের অধীনে সুপ্রিম কোর্টে প্রেরিত রেফারেন্স।", "अन्य केंद्रीय अधिनियमों के अंतर्गत संदर्भ।"),
        e("sc_XLVI", 3, "E", "Order XLVI", "Election Petitions (Part III, Presidential & Vice-Presidential Elections Act)", "Trial procedure, security deposit, and disposal of petitions challenging Presidential or Vice-Presidential elections.", "রাষ্ট্রপতি ও উপরাষ্ট্রপতি নির্বাচন সংক্রান্ত নির্বাচনী পিটিশনের বিচার পদ্ধতি ও জামানত।", "राष्ट्रपति एवं उपराष्ट्रपति चुनाव याचिकाओं की प्रक्रिया।"),

        // CHAPTER 4 — REVIEW (2 Orders: XLVII–XLVIII)
        e("sc_XLVII", 4, "", "Order XLVII", "Review", "Review petitions under Art. 137 within 30 days of judgment/order; circulated to the same Bench normally without oral hearing.", "অনুচ্ছেদ ১৩৭-এর অধীনে রায়ের ৩০ দিনের মধ্যে পুনর্বিবেচনা (Review) আবেদন; সাধারণত চেম্বারে সার্কুলেশনের মাধ্যমে নিষ্পত্তি।", "अनुच्छेद 137 के अंतर्गत 30 दिनों के भीतर पुनर्विलोकन याचिका।"),
        e("sc_XLVIII", 4, "", "Order XLVIII", "Curative Petitions", "Last-resort curative petitions post-review dismissal (Rupa Ashok Hurra v. Ashok Hurra, 2002) with Senior Advocate certification.", "রিভিউ খারিজের পর সর্বশেষ প্রতিকার হিসেবে কিউরেটিভ পিটিশন (রূপা অশোক হুরা রায়) ও সিনিয়র অ্যাডভোকেট সার্টিফিকেশন।", "रूपा अशोक हुर्रा निर्णय के अनुरूप क्यूरेटिव याचिका और वरिष्ठ अधिवक्ता प्रमाणन।"),

        // CHAPTER 5 — COSTS (2 Orders: XLIX–L)
        e("sc_XLIX", 5, "", "Order XLIX", "Costs", "Awarding, apportionment, and interest on litigation costs by the Supreme Court.", "মামলার খরচ নির্ধারণ, বণ্টন এবং সুদ সংক্রান্ত আদালতের ক্ষমতা।", "मुकदमेबाजी व्यय (कॉस्ट्स) का निर्धारण व आवंटन।"),
        e("sc_L", 5, "", "Order L", "Taxation of Costs", "Taxing Officer powers, bills of costs, vouchers, and review of taxation.", "ট্যাক্সিং অফিসারের ক্ষমতা, খরচের বিল যাচাই ও পুনর্বিবেচনা।", "व्यय निर्धारण अधिकारी की शक्तियां एवं बिल जांच।"),

        // CHAPTER 6 — MISCELLANEOUS (5 Orders: LI–LV)
        e("sc_LI", 6, "", "Order LI", "Notices", "Mode of issuing, serving, and proving service of notices via speed post, courier, email, or standing counsel.", "স্পিড পোস্ট, কুরিয়ার, ইমেইল বা স্ট্যান্ডিং কাউন্সেলের মাধ্যমে নোটিশ জারি ও তামিলের প্রমাণ।", "स्पीड पोस्ट, ईमेल व स्थायी अधिवक्ता के माध्यम से नोटिस तामील।"),
        e("sc_LII", 6, "", "Order LII", "Exemption & Security", "Applications seeking exemption from filing certified copies, official translation, or surrendering.", "সার্টিফাইড কপি, অনুবাদ বা আত্মসমর্পণ থেকে অব্যাহতির আবেদন।", "प्रमाणित प्रति, अनुवाद व आत्मसमर्पण से छूट के आवेदन।"),
        e("sc_LIII", 6, "", "Order LIII", "Commissions", "Issuing commissions to examine witnesses, inspect sites, or record evidence.", "সাক্ষ্য গ্রহণ বা স্থান পরিদর্শনের জন্য কমিশন নিয়োগ।", "गवाह परीक्षा व निरीक्षण हेतु आयोग (कमीशन) जारी करना।"),
        e("sc_LIV", 6, "", "Order LIV", "Service of Foreign Processes & Letters of Request", "Handling letters rogatory and foreign judicial process requests.", "বিদেশি আদালতের সমন ও লেটার অব রিকোয়েস্ট নিষ্পত্তি।", "विदेशी न्यायिक प्रक्रिया व अनुरोध पत्र।"),
        e("sc_LV", 6, "", "Order LV", "Power to Dispense and Inherent Powers", "Court's power to excuse rule compliance in the interest of justice and inherent powers (Art. 142).", "ন্যায়বিচারের স্বার্থে নিয়ম শিথিল ও অন্তর্নিহিত ক্ষমতা (অনুচ্ছেদ ১৪২)।", "न्यायहित में नियम छूट और अंतर्निहित शक्तियां (अनुच्छेद 142)।"),

        // CHAPTER 7 — DESTRUCTION OF RECORDS (1 Order: LVI)
        e("sc_LVI", 7, "", "Order LVI", "Destruction of Records", "Retention schedules, digitization/microfilming, and safe destruction of old judicial records.", "পুরানো আদালতের নথি সংরক্ষণের সময়কাল, ডিজিটাইজেশন ও বিনষ্টকরণ বিধি।", "पुराने न्यायिक अभिलेखों के संरक्षण व विनाश की प्रक्रिया।"),

        // CHAPTER 8 — REPEAL (1 Order: LVII)
        e("sc_LVII", 8, "", "Order LVII", "Repeal and Savings", "Repeals the Supreme Court Rules, 1966 while saving actions, pending filings, and directions validly made thereunder.", "১৯৬৬ সালের সুপ্রিম কোর্ট রুলস রহিতকরণ এবং পূর্ববর্তী বৈধ কার্যক্রম সংরক্ষণ।", "सुप्रीम कोर्ट रूल्स, 1966 का निरसन और पूर्ववर्ती कार्यवाहियों की बचत।"),

        // CHAPTER 9 — SCHEDULES (2 + 3 + 4 + 31 = 40 Entries)
        e("sc_S1_I", 9, "S1", "First Sch. Part I", "Advocates-on-Record Exam — Eligibility & Training", "Training period (1 year under approved AOR) and eligibility criteria to sit for the AOR Examination.", "AOR পরীক্ষার যোগ্যতা ও ১ বছরের প্রশিক্ষণের শর্ত।", "AOR परीक्षा हेतु पात्रता एवं 1 वर्ष का प्रशिक्षण।"),
        e("sc_S1_II", 9, "S1", "First Sch. Part II", "AOR Exam — Papers & Passing Marks", "Subjects (Practice & Procedure, Drafting, Professional Ethics, Leading Cases) and minimum passing standard.", "AOR পরীক্ষার বিষয়সমূহ ও ন্যূনতম উত্তীর্ণ নম্বর।", "AOR परीक्षा के विषय व उत्तीर्ण अंक।"),

        e("sc_S2_I", 9, "S2", "Second Sch. Part I", "Court Fees — Original Suits & Art. 32 Petitions", "Prescribed court fees for original suits, Art. 32 writs, and transfer petitions.", "মূল মোকদ্দমা, অনুচ্ছেদ ৩২ রিট ও ট্রান্সফার পিটিশনের কোর্ট ফি।", "मूल वाद, रिट व अंतरण याचिकाओं हेतु न्यायालय शुल्क।"),
        e("sc_S2_II", 9, "S2", "Second Sch. Part II", "Court Fees — Appeals & SLPs", "Court fees payable on civil appeals, criminal appeals (nil for jail/criminal), and SLPs.", "সিভিল আপিল ও SLP-এর কোর্ট ফি তালিকা।", "सिविल अपील व SLP पर देय न्यायालय शुल्क।"),
        e("sc_S2_III", 9, "S2", "Second Sch. Part III", "Court Fees — Miscellaneous Applications & Vakalatnama", "Fees for IAs, vakalatnama, caveats, certified copies, and inspection.", "IA, ওকালতনামা, ক্যাভিয়েট ও সার্টিফাইড কপির ফি।", "IA, वकालतनामा, कैविएट व प्रतिलिपि शुल्क।"),

        e("sc_S3_I", 9, "S3", "Third Sch. Part I", "Table of Fees — Senior Advocates", "Indicative fee schedule for Senior Advocates in taxation of party-and-party costs.", "খরচ নির্ধারণে সিনিয়র অ্যাডভোকেটদের ফি তালিকা।", "वरिष्ठ अधिवक्ताओं की शुल्क अनुसूची।"),
        e("sc_S3_II", 9, "S3", "Third Sch. Part II", "Table of Fees — Advocates-on-Record", "Taxable fees for AOR drafting, filing, conference, and hearing appearances.", "AOR-দের ড্রাফটিং, দাখিল ও শুনানির ফি।", "AOR के लिए शुल्क सारणी।"),
        e("sc_S3_III", 9, "S3", "Third Sch. Part III", "Table of Fees — Junior Advocates", "Taxable fees for briefing and assisting junior counsel.", "জুনিয়র আইনজীবীদের ফি তালিকা।", "कनिष्ठ अधिवक्ताओं हेतु शुल्क सारणी।"),
        e("sc_S3_IV", 9, "S3", "Third Sch. Part IV", "Table of Fees — Process & Copying Charges", "Schedule of copying, translation, and process charges collected by Registry.", "কপি, অনুবাদ ও প্রসেস ফি তালিকা।", "प्रतिलिपि, अनुवाद व प्रक्रिया शुल्क।"),
    ) + fourthScheduleForms()

    private fun fourthScheduleForms(): List<ScRulesEntry> {
        val titles = listOf(
            "Certificate of Service",
            "Memorandum of Appearance",
            "Notice of Appearance",
            "Notice of Motion",
            "Vakalatnama (Order IV)",
            "Notice of Filing Caveat (Order XV)",
            "Notice to Opposite Party (Caveat)",
            "Affidavit of Service",
            "Petition of Appeal (Civil)",
            "Petition of Appeal (Criminal)",
            "Special Leave Petition (Civil — Form 28 style)",
            "Special Leave Petition (Criminal)",
            "Writ Petition under Article 32 (Civil)",
            "Writ Petition — Habeas Corpus (Art. 32)",
            "Transfer Petition (Civil — S.25 CPC)",
            "Transfer Petition (Criminal)",
            "Review Petition (Order XLVII)",
            "Notice of Lodgement of Petition of Appeal",
            "Certificate to Accompany Curative Petition",
            "Plaint in Original Suit (Art. 131)",
            "Summons to Defendant in Original Suit",
            "Written Statement in Original Suit",
            "Notice of Admission of Documents",
            "Subpoena / Summons to Witness",
            "Application for Certified Copy",
            "Application for Inspection of Records",
            "Bill of Costs for Taxation",
            "Security Bond / Guarantee Form",
            "Affidavit in Support of SLP / Writ",
            "Application for Condonation of Delay",
            "Notice of Withdrawal / Compromise",
        )
        return titles.mapIndexed { idx, title ->
            val num = idx + 1
            e(
                id = "sc_S4_$num",
                ch = 9,
                sub = "S4",
                order = "Form No. $num",
                title = title,
                en = "Official Fourth Schedule prescribed form ($title) under the Supreme Court Rules, 2013 for filing before the Supreme Court Registry.",
                bn = "সুপ্রিম কোর্ট রুলস, ২০১৩-এর চতুর্থ তফসিলভুক্ত নির্ধারিত ফর্ম ($title)।",
                hi = "सुप्रीम कोर्ट रूल्स, 2013 की चतुर्थ अनुसूची के अंतर्गत निर्धारित प्रपत्र ($title)।",
                ref = "SC Rules, 2013 • Fourth Schedule • Form No. $num",
            )
        }
    }

    fun getBookmarks(context: Context): Set<String> =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet("bookmarks", emptySet())?.toSet() ?: emptySet()

    fun toggleBookmark(context: Context, id: String): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val updated = getBookmarks(context).toMutableSet()
        if (!updated.add(id)) updated.remove(id)
        prefs.edit().putStringSet("bookmarks", updated).apply()
        return updated.toSet()
    }
}
