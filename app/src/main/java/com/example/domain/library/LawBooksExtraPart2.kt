package com.example.domain.library

/**
 * Additional Advocate Helping Books #31–#50 (Constitutional, Tribunals, Corporate, Tax,
 * Special Criminal Laws, Family/Personal, Labour, Notary & Chamber Practice)
 * in rich Bengali (bn) & English (en), plus concise Hindi (hi) summaries.
 */
object LawBooksExtraPart2 {

    val chapters: List<LawBookChapter> = listOf(
        LawBookChapter(
            id = "book_31_writ_226_227",
            bookTitle = LocalizedText(
                en = "High Court Writ Jurisdiction (Articles 226 & 227)",
                bn = "হাইকোর্ট রিট এখতিয়ার গাইড (অনুচ্ছেদ ২২৬ ও ২২৭)",
                hi = "उच्च न्यायालय रिट अधिकारिता (अनुच्छेद 226 व 227)",
            ),
            category = "Constitutional",
            statute = "Constitution of India Art. 226 & 227",
            readMinutes = 6,
            keyPoints = LocalizedText(
                en = "5 Writs: Habeas Corpus, Mandamus, Prohibition, Certiorari, Quo Warranto • Alternative remedy exception (natural justice / jurisdiction).",
                bn = "৫টি রিট: হেবিয়াস কর্পাস, ম্যান্ডামাস, প্রহিবিশন, সার্টিওরারি, কো-ওয়ারেন্টো • স্বাভাবিক ন্যায়বিচার ভঙ্গে বিকল্প প্রতিকার বাধা নয়।",
                hi = "5 रिट प्रकार • प्राकृतिक न्याय उल्लंघन में वैकल्पिक उपचार बाधक नहीं।",
            ),
            body = LocalizedText(
                en = "Art. 226 empowers High Courts to enforce both Fundamental Rights and 'any other legal right' against State/public authorities. Key admissibility exceptions when an alternative statutory appeal exists (Whirlpool Corp. rule): (1) Enforcement of Fundamental Rights. (2) Violation of principles of natural justice (no hearing). (3) Order wholly without jurisdiction or vires challenge. Art. 227 confers supervisory jurisdiction over subordinate courts/tribunals to correct patent jurisdictional errors (no disputed evidence re-appreciation).",
                bn = "অনুচ্ছেদ ২২৬-এ মৌলিক অধিকার ও অন্যান্য আইনি অধিকার রক্ষায় হাইকোর্ট রিট জারি করেন। বিকল্প আপিলের সুযোগ থাকলেও যদি (১) মৌলিক অধিকার লঙ্ঘন হয়, (২) শুনানির সুযোগ না দেওয়া হয় (স্বাভাবিক ন্যায়বিচার ভঙ্গ), বা (৩) আদেশ এক্তিয়ারবহির্ভূত হয় — তবে সরাসরি রিট গ্রহণযোগ্য। অনুচ্ছেদ ২২৭ অধস্তন আদালতের গুরুতর ত্রুটি সংশোধনের জন্য।",
                hi = "Whirlpool सिद्धांत अनुसार मूल अधिकार उल्लंघन, सुनवाई अभाव या क्षेत्राधिकारहीन आदेश पर सीधे अनुच्छेद 226 में रिट ग्राह्य है।",
            ),
            citations = listOf("Whirlpool Corporation v. Registrar of Trade Marks (1998) 8 SCC 1"),
        ),
        LawBookChapter(
            id = "book_32_sc_slp_guide",
            bookTitle = LocalizedText(
                en = "Supreme Court SLP Practice (Article 136 & SC Rules)",
                bn = "সুপ্রিম কোর্ট SLP ও আপিল গাইড (অনুচ্ছেদ ১৩৬)",
                hi = "सर्वोच्च न्यायालय SLP अभ्यास (अनुच्छेद 136)",
            ),
            category = "Constitutional",
            statute = "Art. 136 • Supreme Court Rules, 2013",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Filing limit: 90 days (standard) / 60 days (death/bail refusal) • Synopsis + List of Dates mandatory • AOR filing required.",
                bn = "সময়সীমা: ৯০ দিন (সাধারণ) / ৬০ দিন (মৃত্যুদণ্ড/জামিন বাতিল) • সিনপসিস ও তারিখের তালিকা বাধ্যতামূলক • AOR দ্বারা দাখিল।",
                hi = "समयसीमा: 90 दिन (सामान्य) / 60 दिन (मृत्युदंड) • सारांश व तिथि सूची अनिवार्य • AOR द्वारा दाखिल।",
            ),
            body = LocalizedText(
                en = "Under Art. 136, the Supreme Court exercises extraordinary discretionary power to prevent grave miscarriage of justice. Checklist: (1) File within 90 days from High Court judgment (excluding certified copy time). (2) Keep Synopsis crisp (2–4 pages) framing clear Substantial Questions of Law. (3) Maintain chronological List of Dates (dd/mm/yyyy) cross-referenced to annexures. (4) Must be filed through an Advocate-on-Record (AOR) with mandatory affidavit and defect-free paper book formatting per SC Rules 2013.",
                bn = "অনুচ্ছেদ ১৩৬ অনুযায়ী হাইকোর্টের রায়ের ৯০ দিনের মধ্যে (সার্টিফায়েড কপির সময় বাদে) সুপ্রিম কোর্টে SLP দায়ের করতে হয়। সংক্ষিপ্ত সিনপসিস, গুরুত্বপূর্ণ আইনি প্রশ্ন, ধারাবাহিক তারিখের তালিকা (dd/mm/yyyy) ও অ্যাডভোকেট-অন-রেকর্ড (AOR)-এর মাধ্যমে ফাইলিং বাধ্যতামূলক।",
                hi = "उच्च न्यायालय आदेश के 90 दिन भीतर AOR के माध्यम से सारांश, विधि प्रश्न व तिथि सूची सहित SLP दाखिल करें।",
            ),
        ),
        LawBookChapter(
            id = "book_33_rti_handbook",
            bookTitle = LocalizedText(
                en = "Right to Information (RTI Act 2005) — Filing & Appeals",
                bn = "তথ্য জানার অধিকার (RTI আইন ২০০৫) — আবেদন ও আপিল",
                hi = "सूचना का अधिकार (RTI 2005) — आवेदन एवं अपील",
            ),
            category = "Constitutional",
            statute = "RTI Act 2005 Sec. 6, 7, 8, 19, 20",
            readMinutes = 4,
            keyPoints = LocalizedText(
                en = "₹10 fee (BPL free) • 30 days reply (48 hrs life/liberty!) • First Appeal 30 days • Second Appeal CIC/SIC 90 days • Penalty ₹250/day.",
                bn = "ফি ₹১০ (BPL বিনামূল্যে) • ৩০ দিনে জবাব (জীবন/স্বাধীনতায় ৪৮ ঘণ্টা) • ১ম আপিল ৩০ দিন • ২য় আপিল ৯০ দিন • জরিমানা ₹২৫০/দিন।",
                hi = "शुल्क ₹10 • 30 दिन उत्तर (जीवन/स्वतंत्रता 48 घंटे) • प्रथम अपील 30 दिन • द्वितीय अपील 90 दिन।",
            ),
            body = LocalizedText(
                en = "Smart RTI drafting wins crucial documentary evidence before litigation: Ask for specific records, file notings, memos, or certified copies — NEVER ask 'why' or hypothetical questions. Life/liberty queries require response within 48 hours. If PIO denies or stays silent beyond 30 days, file First Appeal (Sec. 19(1)) within 30 days, and Second Appeal before SIC/CIC (Sec. 19(3)) within 90 days seeking Sec. 20 daily penalty (up to ₹25,000). Check Sec. 8 exemptions carefully (third-party personal info, ongoing investigation).",
                bn = "মামলার আগে গুরুত্বপূর্ণ সরকারি নথি পেতে RTI অত্যন্ত কার্যকর। সবসময় নির্দিষ্ট ফাইল নোট, মেমো বা সার্টিফায়েড কপি চাইবেন — 'কেন' জাতীয় প্রশ্ন নয়। ৩০ দিনে জবাব না পেলে ৩০ দিনের মধ্যে প্রথম আপিল ও পরে ৯০ দিনের মধ্যে তথ্য কমিশনে দ্বিতীয় আপিল (দৈনিক ২৫০ টাকা জরিমানাসহ) করুন।",
                hi = "विशिष्ट अभिलेख व प्रमाणित प्रतियां मांगें। उत्तर न मिलने पर धारा 19(1) व 19(3) में अपील कर धारा 20 दंड की मांग करें।",
            ),
        ),
        LawBookChapter(
            id = "book_34_service_law_cat",
            bookTitle = LocalizedText(
                en = "Service Law, Suspension & Departmental Enquiry Guide",
                bn = "চাকরি ও সার্ভিস আইন, বরখাস্ত ও বিভাগীয় তদন্ত গাইড",
                hi = "सेवा विधि, निलंबन एवं विभागीय जांच गाइड",
            ),
            category = "Constitutional",
            statute = "Art. 311 • Admin. Tribunals Act 1985",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "No dismissal by subordinate authority (Art. 311(1)) • Review suspension within 90 days (Ajay Kumar Choudhary) • Supply relied documents.",
                bn = "নিম্নতর কর্মকর্তা বরখাস্ত করতে পারেন না (৩১১) • ৯০ দিনে সাসপেনশন পর্যালোচনা • অভিযোগের নথি সরবরাহ বাধ্যতামূলক।",
                hi = "कनिष्ठ अधिकारी बर्खास्त नहीं कर सकता • 90 दिन में निलंबन समीक्षा • आरोप दस्तावेज देना अनिवार्य।",
            ),
            body = LocalizedText(
                en = "Core defences for government/PSU employees: (1) Under Art. 311(2), no removal/dismissal/reduction in rank without formal chargesheet, reasonable opportunity to cross-examine witnesses, and copy of Enquiry Report before penalty (Karunakar ruling). (2) Prolonged suspension without issuing charge-memo beyond 90 days must be revoked or extended by reasoned order (Ajay Kumar Choudhary). (3) Central employees approach CAT; State employees approach SAT/High Court. Note 1-year limitation for Tribunal OAs.",
                bn = "সরকারি কর্মচারীদের সুরক্ষা: (১) অনুচ্ছেদ ৩১১(২) অনুযায়ী চার্জশিট, জেরার সুযোগ ও তদন্ত রিপোর্টের কপি না দিয়ে বরখাস্ত করা অবৈধ। (২) ৯০ দিনের বেশি চার্জশিট ছাড়া সাসপেনশন রাখা যায় না (Ajay Kumar Choudhary রায়)। (৩) ১ বছরের মধ্যে CAT/SAT-এ মূল আবেদন (OA) করতে হয়।",
                hi = "अनुच्छेद 311(2) के बिना सुनवाई बर्खास्तगी अवैध है। 90 दिन से अधिक बिना चार्जशीट निलंबन चुनौती योग्य है।",
            ),
            citations = listOf("Ajay Kumar Choudhary v. Union of India (2015) 7 SCC 291"),
        ),
        LawBookChapter(
            id = "book_35_ibc_nclt",
            bookTitle = LocalizedText(
                en = "Insolvency & Bankruptcy Code (IBC 2016) Quick Manual",
                bn = "দেউলিয়া আইন (IBC ২০১৬) ও NCLT দ্রুত ম্যানুয়াল",
                hi = "दिवाला एवं शोधन अक्षमता संहिता (IBC) मैनुअल",
            ),
            category = "Corporate & Tax",
            statute = "IBC 2016 Sec. 7, 8, 9, 10, 14 • NCLT",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Default threshold ₹1 Crore • Financial (Sec. 7) vs Operational (Sec. 9) • Sec. 8 notice (10 days) • Pre-existing dispute bars Sec. 9!",
                bn = "ন্যূনতম খেলাপি সীমা ₹১ কোটি • আর্থিক (৭) বনাম ব্যবসায়িক (৯) ঋণদাতা • পূর্ব-বিরোধ থাকলে ধারা ৯ খারিজ।",
                hi = "न्यूनतम चूक ₹1 करोड़ • धारा 7 (वित्तीय) बनाम धारा 9 (परिचालन) • पूर्व विवाद होने पर धारा 9 खारिज।",
            ),
            body = LocalizedText(
                en = "Key IBC checkpoints for NCLT advocates: (1) Minimum default threshold is ₹1 crore. (2) Operational Creditors MUST serve Form 3/4 Sec. 8 Demand Notice and wait 10 days before filing Sec. 9. (3) Best defence to Sec. 9: prove a genuine 'pre-existing dispute' via pre-notice emails/WhatsApp/quality complaints (Mobilox Innovations). (4) Once admitted, Sec. 14 Moratorium freezes all suits, execution, and SARFAESI actions against the corporate debtor. (5) Appeal to NCLAT within 30 days (+15 days max).",
                bn = "NCLT-তে IBC মামলার মূল নিয়ম: (১) ন্যূনতম বকেয়া ₹১ কোটি হতে হবে। (২) অপারেশনাল ক্রেডিটরকে আগে ধারা ৮ নোটিশ দিয়ে ১০ দিন অপেক্ষা করতে হবে। (৩) পূর্ব-বিদ্যমান বিরোধ (Pre-existing dispute) প্রমাণ করতে পারলে ধারা ৯ আবেদন খারিজ হয়। (৪) মামলা গৃহীত হলে ধারা ১৪ মোরাটোরিয়ামে অন্যান্য মামলা স্থগিত থাকে।",
                hi = "₹1 करोड़ न्यूनतम चूक सीमा है। धारा 9 में पूर्व-विद्यमान विवाद सबसे मजबूत बचाव है। NCLAT अपील अवधि 30+15 दिन है।",
            ),
            citations = listOf("Mobilox Innovations v. Kirusa Software (2018) 1 SCC 353"),
        ),
        LawBookChapter(
            id = "book_36_sarfaesi_drt",
            bookTitle = LocalizedText(
                en = "SARFAESI Act 2002 & DRT Recovery Defence Guide",
                bn = "SARFAESI আইন ২০০২ ও DRT ঋণ রিকভারি সুরক্ষা গাইড",
                hi = "SARFAESI अधिनियम 2002 एवं DRT बचाव गाइड",
            ),
            category = "Corporate & Tax",
            statute = "SARFAESI Sec. 13(2), 13(3A), 13(4), 14, 17",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "60-day objection reply (13(3A)) • Challenge 13(4) auction in DRT within 45 days (Sec. 17) • Agricultural land exempt (Sec. 31(i)).",
                bn = "১৩(২) নোটিশের ৬০ দিনে আপত্তি • ১৩(৪) দখল/নিলামের ৪৫ দিনে DRT-তে চ্যালেঞ্জ • কৃষিজমি SARFAESI-এর বাইরে।",
                hi = "60 दिन में 13(3A) आपत्ति • 45 दिन में DRT धारा 17 चुनौती • कृषि भूमि को छूट (धारा 31)।",
            ),
            body = LocalizedText(
                en = "Defending borrowers against aggressive bank auctions: (1) On receiving Sec. 13(2) demand notice (60 days), file detailed written objections under Sec. 13(3A) — bank MUST pass a reasoned reply within 15 days before issuing 13(4). (2) Challenge symbolic/physical possession or auction notice before DRT under Sec. 17 strictly within 45 days! (3) Scrutinize mandatory 30-day first sale notice publication in 2 newspapers (Rule 8(6) & 9(1)). (4) Note: genuine agricultural land is exempt under Sec. 31(i), and MSME restructuring rights must be checked.",
                bn = "ব্যাংকের নিলাম ও দখলের বিরুদ্ধে আইনি পদক্ষেপ: (১) ১৩(২) নোটিশ পেলে ৬০ দিনের মধ্যে ১৩(৩A)-এ লিখিত আপত্তি জমা দিন। (২) ১৩(৪) দখল বা নিলাম নোটিশের ৪৫ দিনের মধ্যে DRT-তে ধারা ১৭-এ চ্যালেঞ্জ করুন। (৩) ২টি পত্রিকায় ৩০ দিনের নিলাম বিজ্ঞপ্তি হয়েছে কি না যাচাই করুন। (৪) প্রকৃত কৃষিজমি ধারা ৩১(i)-এ সুরক্ষিত।",
                hi = "13(2) नोटिस पर 60 दिन में आपत्ति भेजें। 13(4) के विरुद्ध 45 दिन में DRT जाएं। 30 दिन की नीलामी सूचना जांचें।",
            ),
        ),
        LawBookChapter(
            id = "book_37_gst_disputes",
            bookTitle = LocalizedText(
                en = "GST Disputes, DRC-01 Reply & Appellate Procedure",
                bn = "GST বিরোধ, DRC-01 নোটিশের জবাব ও আপিল গাইড",
                hi = "GST विवाद, DRC-01 जवाब एवं अपील प्रक्रिया",
            ),
            category = "Corporate & Tax",
            statute = "CGST Act Sec. 16, 73, 74, 74A, 107, 129",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "10% pre-deposit for First Appeal (Sec. 107) • 3+1 month appeal limit • Check DIN/signature & Sec. 75(4) personal hearing mandatory!",
                bn = "প্রথম আপিলে ১০% প্রি-ডিপোজিট • সময়সীমা ৩+১ মাস • ব্যক্তিগত শুনানি (ধারা ৭৫(৪)) না হলে আদেশ বাতিলযোগ্য।",
                hi = "प्रथम अपील 10% जमा • अवधि 3+1 माह • धारा 75(4) व्यक्तिगत सुनवाई अनिवार्य।",
            ),
            body = LocalizedText(
                en = "Key procedural & substantive GST shields: (1) Always verify whether mandatory opportunity of personal hearing was granted before an adverse order (Sec. 75(4)) — absence renders the order vulnerable in Writ (Art. 226). (2) In ITC mismatch notices (GSTR-2A/2B vs 3B), attach tax invoices, e-way bills, lorry receipts, and bank payment proofs showing bona fide transactions. (3) First Appeal (Form APL-01) lies within 3 months (+1 month condonable) with 10% pre-deposit of disputed tax (stayed balance automatically!). (4) Watch E-way bill Sec. 129 detention notices for non-clerical mistakes.",
                bn = "GST নোটিশ ও আপিলের কৌশল: (১) প্রতিকূল আদেশের আগে ব্যক্তিগত শুনানি (ধারা ৭৫(৪)) দেওয়া হয়েছে কি না দেখুন। (২) ITC বিরোধে ইনভয়েস, ই-ওয়ে বিল ও ব্যাংক পেমেন্ট প্রমাণ দিন। (৩) ৩ মাসের (+১ মাস) মধ্যে ১০% প্রি-ডিপোজিট সহ APL-01 আপিল দায়ের করুন — বাকি দাবি স্বয়ংক্রিয়ভাবে স্থগিত থাকে।",
                hi = "प्रतिकूल आदेश से पूर्व सुनवाई (धारा 75(4)) आवश्यक है। APL-01 अपील 3+1 माह में 10% जमा कर दाखिल करें।",
            ),
        ),
        LawBookChapter(
            id = "book_38_income_tax_itat",
            bookTitle = LocalizedText(
                en = "Income Tax Assessment, Sec. 148A & ITAT Guide",
                bn = "আয়কর মূল্যায়ন, ধারা ১৪৮A ও ITAT আপিল গাইড",
                hi = "आयकर निर्धारण, धारा 148A एवं ITAT गाइड",
            ),
            category = "Corporate & Tax",
            statute = "Income Tax Act 1961 Sec. 148A, 246A, 253",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Reopening notice 148A(b) reply window 7–30 days • CIT(A) Form 35 in 30 days • ITAT Form 36 in 60 days • Stay with 20% guideline.",
                bn = "ধারা ১৪৮A জবাব ৭–৩০ দিন • CIT(A) ফর্ম ৩৫ (৩০ দিন) • ITAT ফর্ম ৩৬ (৬০ দিন) • ২০% জমা দিয়ে দাবি স্থগিত।",
                hi = "148A जवाब 7–30 दिन • CIT(A) 30 दिन • ITAT 60 दिन • 20% जमा पर स्थगन निर्देश।",
            ),
            body = LocalizedText(
                en = "Handling Income Tax disputes smoothly: (1) For reopening under Sec. 148A, check limitation (3 yrs normal; 5/10 yrs high-value escaped income), sanctioning authority approval, and request underlying adverse material before filing reply. (2) Challenge high-pitched faceless assessments via Form 35 before CIT(A) within 30 days, and seek stay of demand under Sec. 220(6) (standard 20% pre-deposit or lower where covered by binding precedent). (3) Further appeal lies to ITAT (Form 36, 60 days) and High Court on Substantial Questions of Law (Sec. 260A).",
                bn = "আয়কর মামলা পরিচালনার নিয়ম: (১) ধারা ১৪৮A নোটিশে তামাদি ও উচ্চতর কর্তৃপক্ষের অনুমোদন যাচাই করুন। (২) ৩০ দিনের মধ্যে CIT(A)-এর কাছে ফর্ম ৩৫-এ আপিল ও ধারা ২২০(৬)-এ দাবি স্থগিত চান। (৩) এরপর ৬০ দিনের মধ্যে ITAT-তে ফর্ম ৩৬-এ দ্বিতীয় আপিল করা যায়।",
                hi = "धारा 148A में परिसीमा व स्वीकृति जांचें। CIT(A) 30 दिन में एवं ITAT 60 दिन में अपील दायर करें।",
            ),
        ),
        LawBookChapter(
            id = "book_39_ipr_tm_copyright",
            bookTitle = LocalizedText(
                en = "IPR Guide — Trademark, Copyright & Passing Off",
                bn = "মেধাস্বত্ব গাইড — ট্রেডমার্ক, কপিরাইট ও পেটেন্ট",
                hi = "बौद्धिक संपदा — ट्रेडमार्क, कॉपीराइट एवं पासिंग ऑफ",
            ),
            category = "Commercial & Arb.",
            statute = "Trade Marks Act 1999 • Copyright Act 1957",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "TM valid 10 yrs (renewable forever) • Copyright life + 60 yrs • Prior honest user beats registered mark in Passing Off • John Doe orders.",
                bn = "ট্রেডমার্ক মেয়াদ ১০ বছর (নবায়নযোগ্য) • কপিরাইট জীবনকাল + ৬০ বছর • পূর্ব ব্যবহারকারীর অধিকার (Passing Off)।",
                hi = "ट्रेडमार्क 10 वर्ष • कॉपीराइट जीवन + 60 वर्ष • पूर्व उपयोगकर्ता को पासिंग ऑफ सुरक्षा।",
            ),
            body = LocalizedText(
                en = "Essential IPR remedies for Indian businesses & creators: (1) File Trademark objections reply within 30 days citing distinctiveness, user affidavit, invoices, and advertising reach. (2) Unregistered marks can still sue for 'Passing Off' proving goodwill, misrepresentation, and damage — prior user prevails! (3) Copyright arises automatically upon creation (no mandatory registration) and covers software code, books, music, videos, and graphics. (4) Seek urgent ex-parte Anton Piller (Local Commissioner seizure) or John Doe orders against counterfeiters/pirates.",
                bn = "ট্রেডমার্ক ও কপিরাইট সুরক্ষার মূল নিয়ম: (১) ৩০ দিনের মধ্যে আপত্তির জবাব দিয়ে ব্যবহারের প্রমাণ জমা দিন। (২) নিবন্ধন না থাকলেও সুনাম ও পূর্ব-ব্যবহার প্রমাণ করে 'Passing Off' মামলা করা যায়। (৩) কপিরাইট সৃষ্টিমাত্র স্বয়ংক্রিয়ভাবে জন্মায়। (৪) নকল পণ্য ও পাইরেসি রোধে জরুরি কমিশনার ও ইনজাংশন চান।",
                hi = "ट्रेडमार्क आपत्ति जवाब 30 दिन में दें। बिना पंजीकरण भी पासिंग ऑफ वाद संभव है। कॉपीराइट सृजन के साथ स्वतः मिलता है।",
            ),
        ),
        LawBookChapter(
            id = "book_40_environment_ngt",
            bookTitle = LocalizedText(
                en = "Environmental Law, NGT & Pollution Compliance",
                bn = "পরিবেশ আইন, NGT ও দূষণ নিয়ন্ত্রণ গাইড",
                hi = "पर्यावरण विधि, NGT एवं प्रदूषण अनुपालन",
            ),
            category = "Tribunals",
            statute = "NGT Act 2010 • Water/Air/EPA Acts",
            readMinutes = 4,
            keyPoints = LocalizedText(
                en = "Polluter Pays & Precautionary principles • NGT Original App. 6 months • Appeal 30 days (+60) • Absolute liability for hazardous industry.",
                bn = "দূষণকারী ক্ষতিপূরণ দেবে (Polluter Pays) • NGT আবেদন ৬ মাস • আপিল ৩০ দিন • বিপজ্জনক শিল্পে চরম দায়।",
                hi = "प्रदूषक भुगतान सिद्धांत • NGT आवेदन 6 माह • अपील 30 दिन • खतरनाक उद्योग में पूर्ण दायित्व।",
            ),
            body = LocalizedText(
                en = "Core environmental principles enforced by the National Green Tribunal (NGT) and High Courts: (1) Polluter Pays Principle, Precautionary Principle, and Public Trust Doctrine. (2) Under M.C. Mehta (Oleum Gas), hazardous enterprises bear strict & absolute liability with zero exceptions. (3) Original Application before NGT (Sec. 14) must be filed within 6 months from cause of action first arising; appeals under Sec. 16 within 30 days. Always attach lab/noise decibel readings, dated photos, and SPCB complaint proof.",
                bn = "NGT ও হাইকোর্টে পরিবেশ মামলার মূল নীতি: দূষণকারী ক্ষতিপূরণ দেবে, সতর্কতামূলক নীতি এবং পাবলিক ট্রাস্ট ডকট্রিন। ৬ মাসের মধ্যে NGT-তে মূল আবেদন ও ৩০ দিনের মধ্যে আপিল দায়ের করতে হয়। ছবি, শব্দমাত্রার রিপোর্ট ও দূষণ পর্ষদে অভিযোগের কপি সংযুক্ত করুন।",
                hi = "NGT आवेदन 6 माह व अपील 30 दिन में दायर करें। फोटो, रिपोर्ट व प्रदूषण बोर्ड शिकायत प्रति संलग्न करें।",
            ),
            citations = listOf("Vellore Citizens' Welfare Forum v. Union of India (1996) 5 SCC 647"),
        ),
        LawBookChapter(
            id = "book_41_pocso_handbook",
            bookTitle = LocalizedText(
                en = "POCSO Act 2012 — Special Court & Trial Handbook",
                bn = "POCSO আইন ২০১২ — বিশেষ আদালত ও বিচার হ্যান্ডবুক",
                hi = "POCSO अधिनियम 2012 — विशेष न्यायालय गाइड",
            ),
            category = "Special Criminal",
            statute = "POCSO Act 2012 Sec. 19, 24, 29, 33, 35",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Child identity strictly confidential • Sec. 29/30 presumption • Child-friendly recording (no repeated calling) • Medical exam & compensation.",
                bn = "শিশুর পরিচয় কঠোরভাবে গোপন • ধারা ২৯/৩০ অনুমান • শিশু-বান্ধব সাক্ষ্যগ্রহণ • অন্তর্বর্তী ক্ষতিপূরণ (৩৩(৮))।",
                hi = "बाल पहचान पूर्णतः गोपनीय • धारा 29/30 उपधारणा • बाल-सुलभ बयान • धारा 33(8) अंतरिम मुआवजा।",
            ),
            body = LocalizedText(
                en = "Mandatory rules in POCSO Special Courts: (1) Never disclose victim's name, school, parent name, or photo in pleadings/media (punishable offence). (2) Age proof MUST strictly follow Sec. 94 JJ Act priority: school matriculation/birth certificate → municipal birth register → ossification test. (3) Sec. 29 creates a reverse presumption of guilt once foundational facts are proved by prosecution. (4) Questions to child are routed through the Special Judge (Sec. 33(2)) in child-friendly atmosphere. Courts award interim rehabilitation compensation under Sec. 33(8).",
                bn = "POCSO মামলার বাধ্যতামূলক নিয়ম: (১) কোনো নথিতে বা মিডিয়ায় শিশুর নাম/পরিচয় প্রকাশ করা দণ্ডনীয় অপরাধ। (২) বয়স প্রমাণে JJ Act ধারা ৯৪ অনুসরণীয় (স্কুল/জন্মসনদ → অসিফিকেশন টেস্ট)। (৩) প্রাথমিক তথ্য প্রমাণিত হলে ধারা ২৯-এ বিপরীত অনুমান প্রযোজ্য। (৪) শিশুকে প্রশ্ন সরাসরি নয়, বিচারকের মাধ্যমে করতে হবে।",
                hi = "पीड़ित बालक की पहचान पूर्णतः गोपनीय रखें। आयु प्रमाण में JJ Act धारा 94 लागू होती है। प्रश्न न्यायाधीश के माध्यम से पूछे जाएं।",
            ),
        ),
        LawBookChapter(
            id = "book_42_ndps_guide",
            bookTitle = LocalizedText(
                en = "NDPS Act 1985 — Search, Seizure & Bail Bar (Sec. 37)",
                bn = "NDPS আইন ১৯৮৫ — তল্লাশি, জব্দ ও ধারা ৩৭ জামিন গাইড",
                hi = "NDPS अधिनियम 1985 — तलाशी, ज़ब्ती व धारा 37 ज़मानत",
            ),
            category = "Special Criminal",
            statute = "NDPS Act Sec. 37, 42, 50, 52A, 57",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Small / Intermediate / Commercial quantity • Sec. 50 personal search mandatory • Sec. 52A Magistrate sampling • Sec. 37 twin test.",
                bn = "ক্ষুদ্র / মাঝারি / বাণিজ্যিক পরিমাণ • ধারা ৫০ ব্যক্তিগত তল্লাশি • ধারা ৫২A ম্যাজিস্ট্রেট স্যাম্পলিং • ধারা ৩৭ শর্ত।",
                hi = "अल्प/मध्यम/वाणिज्यिक मात्रा • धारा 50 तलाशी अनिवार्य • धारा 52A नमूनाकरण • धारा 37 दोहरी कसौटी।",
            ),
            body = LocalizedText(
                en = "Defending or prosecuting NDPS cases revolves around strict statutory compliance: (1) Sec. 42: secret info for private premises search between sunset-sunrise must be reduced to writing & sent to superior within 72 hrs. (2) Sec. 50: accused has a legal right to be personally searched before a Gazetted Officer or Magistrate. (3) Sec. 52A: mandatory inventory & sampling before a Magistrate — field sampling lapses weaken prosecution severely! (4) Commercial quantity triggers Sec. 37 twin bar (reasonable grounds of innocence + unlikely to re-offend).",
                bn = "NDPS মামলায় আইনের কঠোর পালনই জয়-পরাজয় ঠিক করে: (১) ধারা ৪২: সূর্যাস্তের পর তল্লাশির গোপন তথ্য ৭২ ঘণ্টায় ঊর্ধ্বতন কর্মকর্তাকে লিখিত জানাতে হবে। (২) ধারা ৫০: গেজেটেড অফিসার/ম্যাজিস্ট্রেটের সামনে ব্যক্তিগত তল্লাশির অধিকার। (৩) ধারা ৫২A: ম্যাজিস্ট্রেটের সামনে স্যাম্পলিং বাধ্যতামূলক। (৪) বাণিজ্যিক পরিমাণে ধারা ৩৭-এর কঠিন জামিন শর্ত প্রযোজ্য।",
                hi = "धारा 42 (लिखित सूचना), धारा 50 (राजपत्रित अधिकारी तलाशी) और धारा 52A (मजिस्ट्रेट नमूना) का उल्लंघन सबसे मजबूत बचाव है।",
            ),
            citations = listOf("Simarnjit Singh v. State of Punjab 2023 SCC OnLine SC 906"),
        ),
        LawBookChapter(
            id = "book_43_scst_act",
            bookTitle = LocalizedText(
                en = "SC/ST (Prevention of Atrocities) Act — Bail & Trial",
                bn = "SC/ST (নির্যাতন প্রতিরোধ) আইন — জামিন ও বিচার গাইড",
                hi = "SC/ST (अत्याचार निवारण) अधिनियम — ज़मानत व विचारण",
            ),
            category = "Special Criminal",
            statute = "SC/ST Act 1989 Sec. 3, 14A, 15A, 18",
            readMinutes = 4,
            keyPoints = LocalizedText(
                en = "Sec. 18 bars anticipatory bail (unless no prima facie case!) • Mandatory victim notice (15A(3)) • Appeal within 90 days (Sec. 14A).",
                bn = "ধারা ১৮-তে আগাম জামিন বারিত (প্রাথমিক মামলা না থাকলে ব্যতিক্রম) • ভুক্তভোগীকে নোটিশ (১৫A) • আপিল ৯০ দিন (১৪A)।",
                hi = "धारा 18 में अग्रिम ज़मानत पर रोक (प्रथम दृष्टया मामला न होने पर छूट) • पीड़ित नोटिस अनिवार्य (15A)।",
            ),
            body = LocalizedText(
                en = "Critical procedural nuances in SC/ST Act cases: (1) Under Sec. 18/18A, anticipatory bail is barred EXCEPT where FIR/complaint on face fails to disclose a prima facie offence under the Act (Prathvi Raj Chauhan ruling). (2) Insult/abuse must occur 'within public view' (Hitesh Verma ruling) — private closed-room remarks differ legally. (3) Victim has statutory right to be heard on bail/proceedings (Sec. 15A(3)). (4) Any bail grant/refusal order is challengeable by statutory APPEAL (not bail revision) under Sec. 14A within 90 days.",
                bn = "SC/ST আইনের জরুরি নিয়ম: (১) প্রাথমিক অপরাধ প্রমাণিত না হলে আগাম জামিনের বাধা (ধারা ১৮) প্রযোজ্য নয়। (২) অপমানজনক মন্তব্য 'জনসমক্ষে' (within public view) হতে হবে (Hitesh Verma রায়)। (৩) জামিনের শুনানিতে ভুক্তভোগীকে নোটিশ দেওয়া বাধ্যতামূলক। (৪) জামিনের আদেশে আপিল করতে হবে ধারা ১৪A অনুযায়ী।",
                hi = "धारा 18 की रोक तभी लागू नहीं होती जब प्रथम दृष्टया अपराध न बने। अपमान 'सार्वजनिक दृष्टि' में होना आवश्यक है।",
            ),
            citations = listOf("Prathvi Raj Chauhan v. Union of India (2020) 4 SCC 727", "Hitesh Verma v. State of Uttarakhand (2020) 10 SCC 710"),
        ),
        LawBookChapter(
            id = "book_44_muslim_personal_law",
            bookTitle = LocalizedText(
                en = "Muslim Personal Law — Nikah, Mehr, Divorce & Inheritance",
                bn = "মুসলিম পারিবারিক আইন — নিকাহ, দেনমোহর, তালাক ও ফারায়েজ",
                hi = "मुस्लिम व्यक्तिगत विधि — निकाह, मेहर, तलाक एवं विरासत",
            ),
            category = "Family Law",
            statute = "Shariat Act 1937 • MWA 2019 • DMMA 1939",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Instant Triple Talaq void & criminal (2019 Act) • Khula / Mubara'at / Talaq-e-Hasan • Oral Hiba (3 conditions) • Fixed inheritance shares.",
                bn = "তাৎক্ষণিক তিন তালাক অবৈধ ও দণ্ডনীয় • খুলা ও মুবারাত • মৌখিক হেবা (৩টি শর্ত) • কোরআনিক ফারায়েজ অংশ।",
                hi = "तत्काल तीन तलाक अवैध एवं दंडनीय • खुला व मुबारत • मौखिक हिबा (3 शर्तें) • निर्धारित उत्तराधिकार।",
            ),
            body = LocalizedText(
                en = "Key principles for family & succession advocates: (1) Nikah is a civil contract; Prompt & Deferred Mehr is the wife's enforceable debt. (2) Instant Triple Talaq (Talaq-e-Biddat) is void & punishable up to 3 yrs under the 2019 Act; women may seek judicial divorce under DMMA 1939 or Khula. (3) Muslim women can claim maintenance under BNSS Sec. 144 (Mohd. Abdul Samad SC 2024 ruling). (4) Valid oral Gift (Hiba) needs: declaration, acceptance, and delivery of possession. (5) Testamentary Will (Wasiyat) is capped at 1/3rd of net estate without heirs' consent.",
                bn = "মুসলিম আইনের মূল ভিত্তি: (১) নিকাহ একটি চুক্তি এবং দেনমোহর স্ত্রীর আইনগত অধিকার। (২) তাৎক্ষণিক তিন তালাক অবৈধ ও দণ্ডনীয় অপরাধ। (৩) মুসলিম নারীও BNSS ধারা ১৪৪-এ ভরণপোষণ দাবি করতে পারেন। (৪) বৈধ হেবা (দান)-এ ঘোষণা, গ্রহণ ও দখল হস্তান্তর জরুরি। (৫) ওয়ারিশদের সম্মতি ছাড়া উইল (ওসিয়ত) সম্পত্তির ১/৩ অংশের বেশি হতে পারে না।",
                hi = "तीन तलाक (2019 अधिनियम) अवैध है। मुस्लिम महिला BNSS 144 में भरण-पोषण मांग सकती हैं। वसीयत 1/3 भाग तक सीमित है।",
            ),
        ),
        LawBookChapter(
            id = "book_45_indian_succession_probate",
            bookTitle = LocalizedText(
                en = "Succession Act — Probate, LOA & Succession Certificate",
                bn = "উত্তরাধিকার আইন — প্রোবেট, LOA ও সাকসেশন সার্টিফিকেট",
                hi = "उत्तराधिकार अधिनियम — प्रोबेट, LOA एवं प्रमाणपत्र",
            ),
            category = "Family Law",
            statute = "Indian Succession Act 1925 Sec. 59–63, 276, 372",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Succession Cert. for bank/shares/debts (372) • Probate for Wills (276) • Letters of Admin for intestate property (278) • Nominee ≠ Owner!",
                bn = "ব্যাংক/শেয়ারের জন্য সাকসেশন সার্টিফিকেট • উইলের জন্য প্রোবেট • নমিনি কেবল ট্রাস্টি, মালিক নন!",
                hi = "बैंक/शेयर हेतु उत्तराधिकार प्रमाणपत्र • वसीयत हेतु प्रोबेट • नामित व्यक्ति स्वामी नहीं, न्यासी है!",
            ),
            body = LocalizedText(
                en = "Choosing the right proceeding after a client's bereavement: (1) Succession Certificate (Sec. 372) covers ONLY movable debts, bank deposits, FDs, PF, and shares — NOT immovable land/houses. (2) Probate (Sec. 276) is granted to an Executor named in a valid Will (check mandatory Probate jurisdictions like Kolkata/Mumbai/Chennai). (3) Letters of Administration (Sec. 278) applies when no executor is named or the person died intestate. (4) Reminder: per Sarbati Devi (SC), a nominee merely collects money as trustee for lawful legal heirs.",
                bn = "মৃত্যুর পর কোন সনদ নেবেন? (১) ব্যাংক আমানত, FD ও শেয়ারের জন্য সাকসেশন সার্টিফিকেট (ধারা ৩৭২) — স্থাবর জমির জন্য নয়। (২) উইলে নির্ধারিত নির্বাহীর জন্য প্রোবেট (ধারা ২৭৬)। (৩) উইল না থাকলে বা নির্বাহী না থাকলে লেটার্স অব অ্যাডমিনিস্ট্রেশন (২৭৮)। মনে রাখুন: নমিনি কেবল টাকা তোলার প্রতিনিধি, প্রকৃত মালিক ওয়ারিশগণ।",
                hi = "चल संपत्ति/बैंक हेतु धारा 372 प्रमाणपत्र, वसीयत हेतु प्रोबेट (276), व बिना वसीयत LOA (278) लागू होता है।",
            ),
            citations = listOf("Sarbati Devi v. Usha Devi (1984) 1 SCC 424"),
        ),
        LawBookChapter(
            id = "book_46_labour_gratuity_pf",
            bookTitle = LocalizedText(
                en = "Labour Law — Gratuity, Termination, PF & ESI Claims",
                bn = "শ্রম আইন — গ্র্যাচুইটি, চাকরিচ্যুতি, PF ও ESI দাবি গাইড",
                hi = "श्रम विधि — ग्रेच्युटी, बर्खास्तगी, PF एवं ESI दावा",
            ),
            category = "Labour & Service",
            statute = "Gratuity Act 1972 • ID Act / Labour Codes • EPF",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Gratuity = (15/26) × Last Salary × Completed Years (5 yrs min) • 10% interest on delay • No retrenchment without notice pay & compensation.",
                bn = "গ্র্যাচুইটি সূত্র: (১৫/২৬) × শেষ বেতন × চাকরির বছর (ন্যূনতম ৫ বছর) • বিলম্বে ১০% সুদ।",
                hi = "ग्रेच्युटी = (15/26) × अंतिम वेतन × वर्ष (न्यूनतम 5 वर्ष) • देरी पर 10% ब्याज।",
            ),
            body = LocalizedText(
                en = "Practical guide for employees & employers: (1) Gratuity vests after 5 years continuous service (4 yrs 240 days in select rulings; waived on death/disablement). Formula: (15 × Last drawn Basic+DA × Years) ÷ 26, tax-free cap ₹20 lakh. Employer must pay within 30 days or pay 10% simple interest. (2) Retrenchment of a 'workman' requires 1-month notice/pay + 15 days average pay per completed year. (3) Unpaid PF deductions attract Sec. 7A assessment, penal damages (14B), and criminal liability under IPC/BNS breach of trust.",
                bn = "কর্মচারীদের আর্থিক অধিকার: (১) ৫ বছর চাকরির পর গ্র্যাচুইটি প্রাপ্য। সূত্র: (১৫ × শেষ মূল বেতন+DA × বছর) ÷ ২৬। ৩০ দিনে না দিলে ১০% সুদসহ আদায়যোগ্য। (২) শ্রমিক ছাঁটাইয়ে ১ মাসের নোটিশ ও ক্ষতিপূরণ আবশ্যক। (৩) বেতন থেকে PF কেটে জমা না দিলে গুরুতর ফৌজদারি ও দেওয়ানি দায় তৈরি হয়।",
                hi = "5 वर्ष सेवा पर ग्रेच्युटी देय है। 30 दिन में भुगतान न होने पर 10% ब्याज मिलता है। PF चूक पर धारा 7A कार्रवाई होती है।",
            ),
        ),
        LawBookChapter(
            id = "book_47_medical_negligence",
            bookTitle = LocalizedText(
                en = "Medical Negligence & Hospital Records Guide",
                bn = "চিকিৎসা অবহেলা মামলা ও হাসপাতাল রেকর্ড সংগ্রহ গাইড",
                hi = "चिकित्सा लापरवाही एवं अस्पताल रिकॉर्ड गाइड",
            ),
            category = "Consumer & MACT",
            statute = "CPA 2019 • Jacob Mathew • IMC Reg. 1.3.2",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Hospital MUST furnish IPD records within 72 hrs • Bolam standard • Criminal charge needs gross negligence + independent medical opinion.",
                bn = "৭২ ঘণ্টায় মেডিকেল রেকর্ড দিতে বাধ্য • ফৌজদারি মামলায় গুরুতর অবহেলা ও নিরপেক্ষ ডাক্তারি মতামত জরুরি।",
                hi = "72 घंटे में रिकॉर्ड देना अनिवार्य • आपराधिक मामले में स्वतंत्र चिकित्सा राय आवश्यक।",
            ),
            body = LocalizedText(
                en = "Medical negligence claims succeed on records, not emotion: (1) Under IMC Regulation 1.3.2, hospitals must supply full indoor case sheets, charts, consent forms, and bills within 72 hours of written request. (2) Civil/Consumer liability (CPA 2019) requires breach of reasonable duty of care causing injury — even if a rare error occurs, error of judgment ≠ negligence. (3) For criminal prosecution (BNS 106(1)), Jacob Mathew mandates 'gross negligence' and independent medical board opinion before arrest. Always check valid informed consent.",
                bn = "চিকিৎসা অবহেলার মামলায় প্রমাণ সবচেয়ে গুরুত্বপূর্ণ: (১) লিখিত আবেদনের ৭২ ঘণ্টার মধ্যে হাসপাতাল সম্পূর্ণ বেড-হেড টিকিট ও রিপোর্ট দিতে বাধ্য। (২) কেবল চিকিৎসার ফলাফল খারাপ হলেই অবহেলা হয় না — অযত্ন ও নিয়ম ভঙ্গ প্রমাণ করতে হয়। (৩) ফৌজদারি ব্যবস্থার পূর্বে নিরপেক্ষ মেডিকেল বোর্ডের মতামত জরুরি (Jacob Mathew রায়)।",
                hi = "72 घंटे में मेडिकल रिकॉर्ड प्राप्त करें। सिविल दावे में कर्तव्य उल्लंघन तथा आपराधिक दावे में घोर लापरवाही व विशेषज्ञ राय आवश्यक है।",
            ),
            citations = listOf("Jacob Mathew v. State of Punjab (2005) 6 SCC 1", "Maharaja Agrasen Hospital v. Master Rishabh Sharma (2020) 6 SCC 501"),
        ),
        LawBookChapter(
            id = "book_48_notarial_practice",
            bookTitle = LocalizedText(
                en = "Notarial Practice, Oaths, Affidavits & Apostille Guide",
                bn = "নোটারি প্র্যাকটিস, হলফনামা, শপথ ও অ্যাপোস্টিল গাইড",
                hi = "नोटरी अभ्यास, शपथपत्र एवं एपोस्टिल गाइड",
            ),
            category = "Advocacy Practice",
            statute = "Notaries Act 1952 • Oaths Act 1969",
            readMinutes = 4,
            keyPoints = LocalizedText(
                en = "Register every act in Notarial Register • Mandatory serial no., stamp & photo/ID check • Hague Apostille for overseas documents.",
                bn = "প্রতিটি নথি নোটারি রেজিস্টারে এন্ট্রি • আইডি ও ছবি যাচাই • বিদেশে ব্যবহারের নথিতে MEA অ্যাপোস্টিল।",
                hi = "नोटरी रजिस्टर में अनिवार्य प्रविष्टि • पहचान जांच • विदेश हेतु MEA एपोस्टिल।",
            ),
            body = LocalizedText(
                en = "Clean notarial & affidavit verification prevents fatal rejection in courts & embassies: (1) Every affidavit must carry clear verification distinguishing personal knowledge vs. belief from records. (2) Deponent MUST sign in physical presence of Notary/Oath Commissioner with valid photo ID (Aadhaar/PAN/Passport) and witness identification. (3) Never back-date notarial entries — maintain serial numbers, fees, and thumb impressions strictly. (4) For documents sent abroad (POA, marriage, degree), obtain State Home Dept attestation + MEA Hague Apostille.",
                bn = "সঠিক নোটারি ও হলফনামার নিয়ম: (১) হলফনামার সত্যপাঠে ব্যক্তিগত জ্ঞান ও তথ্যের উৎস স্পষ্ট লিখতে হবে। (২) বৈধ পরিচয়পত্রসহ শপথকারীর প্রত্যক্ষ উপস্থিতিতে স্বাক্ষর ও রেজিস্টার এন্ট্রি বাধ্যতামূলক। (৩) কখনো ব্যাক-ডেট করবেন না। (৪) বিদেশে পাঠানোর নথির জন্য MEA অ্যাপোস্টিল সংগ্রহ করুন।",
                hi = "शपथपत्र पर हस्ताक्षर नोटरी की उपस्थिति व वैध ID से ही कराएं। विदेश उपयोग हेतु MEA एपोस्टिल अनिवार्य है।",
            ),
        ),
        LawBookChapter(
            id = "book_49_mediation_lok_adalat",
            bookTitle = LocalizedText(
                en = "Mediation Act 2023, Lok Adalat & Legal Aid Guide",
                bn = "মধ্যস্থতা আইন ২০২৩, লোক আদালত ও আইনি সহায়তা গাইড",
                hi = "मध्यस्थता अधिनियम 2023, लोक अदालत एवं विधिक सहायता",
            ),
            category = "Advocacy Practice",
            statute = "Mediation Act 2023 • LSA Act 1987",
            readMinutes = 4,
            keyPoints = LocalizedText(
                en = "Lok Adalat award = civil decree (no appeal!) • 100% court fee refund • Strict confidentiality in mediation • DLSA free legal aid.",
                bn = "লোক আদালতের রায় দেওয়ানি ডিক্রির সমতুল্য (আপিল হয় না) • ১০০% কোর্ট ফি ফেরত • DLSA বিনামূল্যে আইনি সহায়তা।",
                hi = "लोक अदालत पंचाट अंतिम डिक्री है • 100% कोर्ट फीस वापसी • DLSA निःशुल्क विधिक सहायता।",
            ),
            body = LocalizedText(
                en = "Smart advocates use ADR to close suitable disputes faster while preserving client goodwill: (1) Under the Legal Services Authorities Act, a Lok Adalat award is final, binding, non-appealable, and entitles parties to 100% refund of court fee paid (Sec. 16 CF Act). (2) Under the Mediation Act 2023, mediated settlement agreements are enforceable like a decree within strict 120+60 day timelines and carry absolute confidentiality (cannot be used as admission if talks fail). (3) Women, children, SC/ST, senior citizens (state limits) & low-income litigants qualify for free DLSA legal aid.",
                bn = "দ্রুত ও কম খরচে বিরোধ নিষ্পত্তির পথ: (১) লোক আদালতের রায় চূড়ান্ত ও ডিক্রির সমান — এবং এতে প্রদত্ত কোর্ট ফি ১০০% ফেরত পাওয়া যায়। (২) মধ্যস্থতা আইন ২০২৩ অনুযায়ী সমঝোতা ব্যর্থ হলে আলোচনার কথা আদালতে প্রমাণ হিসেবে ব্যবহার করা যায় না। (৩) নারী, শিশু ও যোগ্য নাগরিকগণ DLSA থেকে বিনামূল্যে আইনজীবী পান।",
                hi = "लोक अदालत व मध्यस्थता से त्वरित समाधान व 100% कोर्ट फीस वापसी मिलती है। विफल वार्ता साक्ष्य रूप में प्रयुक्त नहीं होती।",
            ),
        ),
        LawBookChapter(
            id = "book_50_chamber_mgmt_ethics",
            bookTitle = LocalizedText(
                en = "Advocate Chamber Management, Fees & Bar Council Ethics",
                bn = "চেম্বার ব্যবস্থাপনা, ফি নির্ধারণ ও বার কাউন্সিল নীতিমালা",
                hi = "अधिवक्ता चैंबर प्रबंधन, शुल्क एवं बार काउंसिल आचार",
            ),
            category = "Advocacy Practice",
            statute = "Advocates Act 1961 • BCI Rules • BSA 132",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Always issue written fee memo & stage schedule • Never charge contingent/percentage fees • Strict client privilege (BSA 132) • Digital diary.",
                bn = "ধাপভিত্তিক লিখিত ফি চুক্তি রাখুন • মামলার জয়ের শতাংশ ফি নিষিদ্ধ • মক্কেলের গোপনীয়তা রক্ষা (BSA ১৩২) • ডিজিটাল ডায়েরি।",
                hi = "लिखित शुल्क पत्र रखें • प्रतिशत आधारित शुल्क निषिद्ध • मुवक्किल गोपनीयता (BSA 132) • डिजिटल डायरी।",
            ),
            body = LocalizedText(
                en = "Building a respected, stress-free legal practice: (1) Follow Bar Council of India (BCI) ethics strictly: NO contingency/percentage fees tied to suit outcome, NO advertising/soliciting, and NO appearing against a former client in the same/related matter. (2) Keep client communications strictly privileged under BSA Sec. 132 (old IEA 126). (3) Maintain a daily Case Diary with dd/mm/yyyy hearing dates, certified copy reminders, and written stage-wise engagement memos. (4) Always return original client files against signed receipt when granting Change-of-Advocate NOC.",
                bn = "সফল ও মর্যাদাপূর্ণ আইন পেশার নিয়ম: (১) মামলার জয়ের ওপর শতাংশ ভিত্তিক ফি নেওয়া বার কাউন্সিল বিধিতে সম্পূর্ণ নিষিদ্ধ। (২) মক্কেলের দেওয়া গোপন তথ্য আইনত সুরক্ষিত (BSA ধারা ১৩২)। (৩) প্রতিটি মামলার তারিখ (dd/mm/yyyy), ফি ও নথির ডিজিটাল হিসাব রাখুন। (৪) NOC দেওয়ার সময় স্বাক্ষরিত রসিদ নিয়ে মূল ফাইল হস্তান্তর করুন।",
                hi = "परिणाम-आधारित प्रतिशत शुल्क बार काउंसिल नियमों में निषिद्ध है। लिखित शुल्क समझौता व dd/mm/yyyy केस डायरी रखें।",
            ),
        ),
    )
}
