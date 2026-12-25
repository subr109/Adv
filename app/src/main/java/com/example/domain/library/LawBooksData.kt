package com.example.domain.library

/**
 * Offline trilingual (EN / BN / HI) practical Advocate Law Books & Reference Guides.
 */
object LawBooksData {

    val chapters: List<LawBookChapter> = listOf(
        LawBookChapter(
            id = "book_cpc_essentials",
            bookTitle = LocalizedText(
                en = "Civil Procedure Code (CPC) — Suit Lifecycle Handbook",
                bn = "দেওয়ানি কার্যবিধি (CPC) — মামলার পূর্ণাঙ্গ ধাপ হ্যান্ডবুক",
                hi = "सिविल प्रक्रिया संहिता (CPC) — वाद चक्र हैंडबुक",
            ),
            category = "Civil Law",
            statute = "CPC 1908 (Order VII, VIII, XXXIX)",
            readMinutes = 6,
            keyPoints = LocalizedText(
                en = "Plaint → Summons → Written Statement (30/90 days) → Issues → Evidence → Arguments → Decree & Execution.",
                bn = "আরজি (Plaint) → সমন → জবাব (WS ৩০/৯০ দিন) → ইস্যু গঠন → সাক্ষ্য → সওয়াল → ডিক্রি ও জারি (Execution)।",
                hi = "वादपत्र → समन → लिखित कथन (30/90 दिन) → वाद-बिंदु → साक्ष्य → बहस → डिक्री एवं निष्पादन।",
            ),
            body = LocalizedText(
                en = "Key provisions every civil advocate checks first: (1) Territorial & pecuniary jurisdiction (Sections 15–20 CPC). (2) Rejection of plaint for bar of law or no cause of action (Order VII Rule 11). (3) Written statement filing deadline: 30 days extendable up to 90 days (120 days strictly in Commercial Courts). (4) Temporary injunction — Order XXXIX Rules 1 & 2 (three-fold test: prima facie case, balance of convenience, irreparable loss). (5) Amendment of pleadings (Order VI Rule 17). (6) Execution of decrees (Order XXI) and Stay of suit / Res Judicata (Sections 10 & 11).",
                bn = "প্রতিটি দেওয়ানি আইনজীবীর প্রাথমিক চেকলিস্ট: (১) আদালতের এলাকা ও আর্থিক এক্তিয়ার (ধারা ১৫–২০)। (২) আইনি বাধায় আরজি খারিজ (Order VII Rule 11)। (৩) লিখিত জবাবের সময়সীমা ৩০ দিন (সর্বোচ্চ ৯০ দিন; বাণিজ্যিক আদালতে ১২০ দিন)। (৪) অন্তর্বর্তীকালীন নিষেধাজ্ঞা (Order XXXIX Rules 1 & 2): প্রাথমিক মামলা, সুবিধার ভারসাম্য ও অপূরণীয় ক্ষতি। (৫) আরজি/জবাব সংশোধন (Order VI Rule 17)। (৬) ডিক্রি জারি (Order XXI) এবং রেস জুডিকাটা (ধারা ১১)।",
                hi = "मुख्य जांच बिंदु: (1) क्षेत्रीय व आर्थिक क्षेत्राधिकार (धारा 15–20)। (2) वादपत्र अस्वीकृति (आदेश 7 नियम 11)। (3) लिखित कथन की अवधि 30/90 दिन (वाणिज्यिक विवाद में 120 दिन)। (4) अस्थायी निषेधाज्ञा (आदेश 39 नियम 1 व 2)। (5) अभिवचन संशोधन (आदेश 6 नियम 17)। (6) डिक्री निष्पादन (आदेश 21)।",
            ),
            citations = listOf("Saleem Bhai v. State of Maharashtra (2003) 1 SCC 557", "Dalpat Kumar v. Prahlad Singh (1992) 1 SCC 719"),
        ),
        LawBookChapter(
            id = "book_limitation_act",
            bookTitle = LocalizedText(
                en = "Limitation Act 1963 — Quick Courtroom Chart",
                bn = "তামাদি আইন ১৯৬৩ — দ্রুত রেফারেন্স চার্ট",
                hi = "परिसीमा अधिनियम 1963 — त्वरित संदर्भ चार्ट",
            ),
            category = "Procedure",
            statute = "Limitation Act 1963 (Sec 3, 5, 14 & Schedule)",
            readMinutes = 4,
            keyPoints = LocalizedText(
                en = "Money/Contract: 3 yrs • Possession (title): 12 yrs • Appeals: 30–90 days • Condonation: Section 5 (not for suits!).",
                bn = "টাকা/চুক্তি: ৩ বছর • মালিকানা দখল: ১২ বছর • আপিল: ৩০–৯০ দিন • বিলম্ব মার্জনা: ধারা ৫ (মূল মামলায় প্রযোজ্য নয়!)।",
                hi = "धन/अनुबंध: 3 वर्ष • स्वत्व कब्जा: 12 वर्ष • अपील: 30–90 दिन • विलंब क्षमा: धारा 5 (वाद हेतु नहीं)।",
            ),
            body = LocalizedText(
                en = "Section 3 places a mandatory duty on the Court to dismiss time-barred suits even if limitation is not pleaded. Quick periods: Recovery of money / breach of contract / declaration / specific performance — 3 years. Possession of immovable property based on title — 12 years. Execution of decree (other than mandatory injunction) — 12 years. Review / Revision — 30 / 90 days. First Appeal to District Court — 30 days; to High Court — 90 days. Section 5 condonation of delay applies to appeals and applications, NOT to original suits. Section 14 excludes time spent prosecuting bona fide proceedings in the wrong court.",
                bn = "ধারা ৩ অনুযায়ী তামাদি (সময়োত্তীর্ণ) মামলা বিবাদী আপত্তি না তুললেও আদালত খারিজ করতে বাধ্য। সময়সীমা: টাকা আদায়/চুক্তিভঙ্গ/ঘোষণা — ৩ বছর। দলিলভিত্তিক স্থাবর সম্পত্তি দখল — ১২ বছর। ডিক্রি জারি — ১২ বছর। রিভিউ — ৩০ দিন, রিভিশন — ৯০ দিন। জেলা আদালতে আপিল — ৩০ দিন, হাইকোর্টে আপিল — ৯০ দিন। ধারা ৫-এর বিলম্ব মার্জনা কেবল আপিল ও আবেদনের ক্ষেত্রে প্রযোজ্য, মূল মামলায় নয়।",
                hi = "धारा 3 न्यायालय पर समयबाधित वाद खारिज करने का कर्तव्य डालती है। धन वसूली/अनुबंध: 3 वर्ष; अचल संपत्ति कब्जा: 12 वर्ष; डिक्री निष्पादन: 12 वर्ष; जिला न्यायालय अपील: 30 दिन; उच्च न्यायालय अपील: 90 दिन। धारा 5 अपील व आवेदन पर लागू होती है, मूल वाद पर नहीं।",
            ),
            citations = listOf("Collector, Land Acquisition v. Mst. Katiji (1987) 2 SCC 107"),
        ),
        LawBookChapter(
            id = "book_ni_act_138",
            bookTitle = LocalizedText(
                en = "NI Act Section 138 — Cheque Bounce Complete Guide",
                bn = "চেক বাউন্স মামলা (NI Act ধারা ১৩৮) — সম্পূর্ণ গাইড",
                hi = "चेक बाउंस (NI Act धारा 138) — संपूर्ण मार्गदर्शिका",
            ),
            category = "Criminal / Commercial",
            statute = "Negotiable Instruments Act 1881 (Sec 138–143A)",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "3 months validity → 30 days legal notice → 15 days payment window → 30 days to file complaint • Interim 20% (Sec 143A).",
                bn = "৩ মাস মেয়াদ → ৩০ দিনে আইনি নোটিশ → ১৫ দিন পরিশোধের সময় → পরবর্তী ৩০ দিনে মামলা • ২০% অন্তর্বর্তী ক্ষতিপূরণ (ধারা ১৪৩A)।",
                hi = "3 माह वैधता → 30 दिन नोटिस → 15 दिन भुगतान अवधि → 30 दिन में परिवाद • 20% अंतरिम मुआवजा (धारा 143A)।",
            ),
            body = LocalizedText(
                en = "Strict statutory timeline: (1) Present cheque within validity (3 months from date). (2) Bank issues Cheque Return Memo. (3) Send written statutory demand notice within 30 days of receiving memo. (4) Drawer gets 15 clear days from receipt of notice to pay. (5) If unpaid, file complaint under Sec 138 before JMFC within 30 days after expiry of 15 days. Key presumptions: Sec 118 & 139 (legally enforceable debt) — rebuttable by accused on preponderance of probabilities. Interim compensation up to 20% under Sec 143A during trial and 20% deposit pending appeal under Sec 148.",
                bn = "বাধ্যতামূলক সময়সীমা: (১) চেকের মেয়াদ ৩ মাসের মধ্যে ব্যাংকে জমা। (২) বাউন্স মেমো পাওয়ার ৩০ দিনের মধ্যে আইনি নোটিশ প্রেরণ। (৩) নোটিশ প্রাপ্তির পর ১৫ দিন পরিশোধের সুযোগ। (৪) ১৫ দিন পেরিয়ে গেলে পরবর্তী ৩০ দিনের মধ্যে ম্যাজিস্ট্রেট আদালতে অভিযোগ দাখিল। ধারা ১১৮ ও ১৩৯-এ আইনি ঋণের অনুমান থাকে। বিচার চলাকালীন ধারা ১৪৩A অনুযায়ী ২০% পর্যন্ত অন্তর্বর্তী ক্ষতিপূরণ পাওয়া যায়।",
                hi = "समय-सारिणी: (1) 3 माह में चेक प्रस्तुत करें। (2) मेमो मिलने के 30 दिन में कानूनी नोटिस। (3) प्राप्ति से 15 दिन भुगतान समय। (4) अगले 30 दिन में परिवाद दाखिल। धारा 139 में कानूनी ऋण की उपधारणा है। धारा 143A के तहत 20% अंतरिम मुआवजा मिल सकता है।",
            ),
            citations = listOf("Dashrath Rupsingh Rathod v. State of Maharashtra (2014) 9 SCC 129", "Rangappa v. Sri Mohan (2010) 11 SCC 441"),
        ),
        LawBookChapter(
            id = "book_tpa_property",
            bookTitle = LocalizedText(
                en = "Transfer of Property & Registration Essentials",
                bn = "সম্পত্তি হস্তান্তর আইন ও রেজিস্ট্রেশন নির্দেশিকা",
                hi = "संपत्ति अंतरण एवं पंजीकरण अधिनियम के मूल सिद्धांत",
            ),
            category = "Property & Land",
            statute = "TPA 1882 • Registration Act 1908",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Sale, Mortgage, Lease (>1 yr), Gift of immovable property require registered instrument (Sec 17 Reg Act).",
                bn = "স্থাবর সম্পত্তির বিক্রয়, বন্ধক, ১ বছরের বেশি লিজ ও দানপত্রের জন্য রেজিস্ট্রি দলিল বাধ্যতামূলক।",
                hi = "अचल संपत्ति के विक्रय, बंधक, 1 वर्ष से अधिक पट्टे एवं दान हेतु पंजीकृत दस्तावेज अनिवार्य।",
            ),
            body = LocalizedText(
                en = "Core sections: Sec 52 (Lis Pendens — transfer during pendency of suit binds transferee to decree). Sec 53A (Part Performance — shield, not sword; written agreement required). Sec 54 (Sale — value ≥ ₹100 requires registered deed). Sec 105–107 (Lease — year-to-year or > 1 yr requires registration). Sec 122–123 (Gift — voluntary, without consideration, accepted during donor's lifetime, attested by 2 witnesses & registered). Mutation/Khatian records revenue entries only; they do NOT confer title by themselves.",
                bn = "গুরুত্বপূর্ণ ধারা: ধারা ৫২ (Lis Pendens — মামলা চলাকালীন সম্পত্তি হস্তান্তর করলে ক্রেতা রায়ের অধীন হন)। ধারা ৫৩A (আংশিক সম্পাদন)। ধারা ৫৪ (₹১০০ বা তদূর্ধ্ব স্থাবর বিক্রয় রেজিস্ট্রি বাধ্যতামূলক)। ধারা ১২২–১২৩ (দানপত্র: ২ জন সাক্ষী, গ্রহণ ও রেজিস্ট্রি আবশ্যক)। মনে রাখুন: মিউটেশন বা খতিয়ান কেবল খাজনার রেকর্ড — তা নিজে মালিকানা প্রমাণ করে না।",
                hi = "मुख्य धाराएं: धारा 52 (लिस पेंडेंस), धारा 53A (आंशिक पालन), धारा 54 (₹100+ विक्रय पंजीकृत), धारा 122–123 (दान पत्र)। म्यूटेशन/खतौनी केवल राजस्व रिकॉर्ड है, स्वामित्व का प्रमाण नहीं।",
            ),
            citations = listOf("Suraj Lamp & Industries v. State of Haryana (2012) 1 SCC 656"),
        ),
        LawBookChapter(
            id = "book_wb_land_mutation",
            bookTitle = LocalizedText(
                en = "Land, Mutation & Partition Practice Guide (WB & District Courts)",
                bn = "জমি, মিউটেশন, খতিয়ান ও বাটোয়ারা মামলা গাইড",
                hi = "भूमि, म्यूटेशन, खतियान एवं बंटवारा वाद मार्गदर्शिका",
            ),
            category = "Property & Land",
            statute = "WBLR Act 1955 • Partition Act • Specific Relief Act",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Verify Chain Deed → RS/LR Khatian → Dag/Plot No. → Mutation → Khajna → Encumbrance / Search Report.",
                bn = "চেইন দলিল → RS/LR খতিয়ান → দাগ নম্বর → মিউটেশন → খাজনা → এনকামব্র্যান্স/সার্চ রিপোর্ট যাচাই।",
                hi = "चेन डीड → खतियान → प्लॉट/दाग नंबर → नामांतरण → लगान → सर्च रिपोर्ट जांच।",
            ),
            body = LocalizedText(
                en = "Essential checklist for land & title litigation: (1) Always verify chain of title back at least 30 years. (2) Compare CS, RS, and LR Khatian/Dag numbers and recorded shares (ansha/share fraction). (3) Check for pre-emption rights (Sec 8 WBLR Act for co-sharer / contiguous tenant where applicable). (4) In partition suits, seek Preliminary Decree (declaring shares) followed by Commissioner appointment & Final Decree. (5) For mutation disputes, appeal lies before DL&LRO / WB Land Reforms & Tenancy Tribunal (WBLRTT).",
                bn = "জমি ও মালিকানা মামলার চেকলিস্ট: (১) কমপক্ষে ৩০ বছরের চেইন দলিল যাচাই। (২) CS, RS ও LR খতিয়ান/দাগ এবং অংশ (হিস্যা) মিলিয়ে দেখা। (৩) অংশীদার বা পার্শ্ববর্তী জমির অগ্রক্রয় অধিকার (Sec 8 WBLR Act)। (৪) বাটোয়ারা মামলায় প্রাথমিক ডিক্রি (অংশ ঘোষণা) ও পরে কমিশনার নিয়োগের মাধ্যমে চূড়ান্ত ডিক্রি। (৫) মিউটেশন বিরোধে DL&LRO বা WBLRTT ট্রাইব্যুনালে আপিল।",
                hi = "भूमि वाद जांच सूची: (1) कम से कम 30 वर्ष की चेन डीड जांचें। (2) खतियान और अंश की तुलना करें। (3) बंटवारा वाद में प्रारंभिक डिक्री (अंश निर्धारण) के पश्चात अंतिम डिक्री।",
            ),
        ),
        LawBookChapter(
            id = "book_contract_act",
            bookTitle = LocalizedText(
                en = "Indian Contract Act 1872 — Formation, Breach & Remedies",
                bn = "ভারতীয় চুক্তি আইন ১৮৭২ — চুক্তি, ভঙ্গ ও প্রতিকার",
                hi = "भारतीय संविदा अधिनियम 1872 — निर्माण, भंग एवं उपचार",
            ),
            category = "Civil Law",
            statute = "Contract Act 1872 • Specific Relief Act 1963",
            readMinutes = 4,
            keyPoints = LocalizedText(
                en = "Free consent + lawful consideration + competent parties = valid contract (Sec 10). Remedies: Sec 73/74 damages & Specific Performance.",
                bn = "স্বাধীন সম্মতি + বৈধ প্রতিদান + যোগ্য পক্ষ = বৈধ চুক্তি (ধারা ১০)। প্রতিকার: ক্ষতিপূরণ (ধারা ৭৩/৭৪) ও নির্দিষ্ট কার্যসম্পাদন।",
                hi = "स्वतंत्र सहमति + वैध प्रतिफल + सक्षम पक्ष = वैध संविदा (धारा 10)। उपचार: धारा 73/74 क्षतिपूर्ति व विशिष्ट पालन।",
            ),
            body = LocalizedText(
                en = "Voidable consent (Sec 15–19): coercion, undue influence, fraud, misrepresentation, mistake. Section 23 bars agreements with unlawful object or against public policy. Section 27 bars restraint of trade (non-compete clauses after employment are generally void in India). Section 73 awards unliquidated damages for natural consequences of breach; Section 74 limits liquidated damages/penalties to reasonable compensation.",
                bn = "ভঙ্গযোগ্য সম্মতি: বলপ্রয়োগ, অন্যায় প্রভাব, প্রতারণা, মিথ্যা বর্ণনা। ধারা ২৭ অনুযায়ী চাকরি ছাড়ার পর ব্যবসায়/কাজে নিষেধাজ্ঞার শর্ত সাধারণত বাতিলযোগ্য। ধারা ৭৩-এ সাধারণ ক্ষতিপূরণ ও ধারা ৭৪-এ চুক্তিতে নির্ধারিত জরিমানার যুক্তিসঙ্গত অংশ পাওয়া যায়।",
                hi = "धारा 27 के तहत रोजगार उपरांत व्यापार पर प्रतिबंध प्रायः शून्य है। धारा 73 वास्तविक नुकसान एवं धारा 74 उचित मुआवजा निर्धारित करती है।",
            ),
        ),
        LawBookChapter(
            id = "book_family_law",
            bookTitle = LocalizedText(
                en = "Family Law Essentials — Marriage, Divorce & Maintenance",
                bn = "পারিবারিক আইন — বিবাহ, বিচ্ছেদ ও ভরণপোষণ",
                hi = "पारिवारिक विधि — विवाह, तलाक एवं भरण-पोषण",
            ),
            category = "Family Law",
            statute = "HMA 1955 • SMA 1954 • PWDVA 2005 • BNSS 144",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Mutual consent divorce (13B HMA, cooling-off waivable) • Interim maintenance (HMA 24 / BNSS 144) • Domestic Violence reliefs.",
                bn = "আপস বিবাহবিচ্ছেদ (HMA ১৩B, ৬ মাসের অপেক্ষা মওকুফযোগ্য) • ভরণপোষণ (HMA ২৪ / BNSS ১৪৪) • গার্হস্থ্য হিংসা প্রতিকার।",
                hi = "आपसी सहमति तलाक (HMA 13B) • भरण-पोषण (HMA 24 / BNSS 144) • घरेलू हिंसा अधिनियम राहत।",
            ),
            body = LocalizedText(
                en = "Under Hindu Marriage Act 1955: Sec 13 lists fault grounds (cruelty, desertion 2 yrs, adultery, unsound mind). Sec 13B governs mutual consent divorce — 6-month cooling-off period may be waived per Amardeep Singh v. Harveen Kaur (2017). Sec 24 grants interim maintenance pendente lite and litigation expenses. Protection of Women from Domestic Violence Act 2005 provides protection orders (Sec 18), residence orders (Sec 19), monetary relief (Sec 20), and custody orders (Sec 21).",
                bn = "হিন্দু বিবাহ আইন ১৯৫৫: ধারা ১৩-এ বিচ্ছেদের কারণ (নিষ্ঠুরতা, ২ বছর পরিত্যাগ ইত্যাদি)। ধারা ১৩B-তে আপস বিবাহবিচ্ছেদ — Amardeep Singh রায় অনুযায়ী ৬ মাসের অপেক্ষার সময় মওকুফ করা যায়। গার্হস্থ্য হিংসা আইন ২০০৫-এ সুরক্ষা আদেশ, বাসস্থান অধিকার ও আর্থিক সাহায্য পাওয়া যায়।",
                hi = "HMA धारा 13B के आपसी सहमति तलाक में 6 माह की अवधि Amardeep Singh निर्णय के अनुसार माफ की जा सकती है। PWDVA 2005 में निवास एवं संरक्षण आदेश का प्रावधान है।",
            ),
            citations = listOf("Amardeep Singh v. Harveen Kaur (2017) 8 SCC 746", "Rajnesh v. Neha (2021) 2 SCC 324"),
        ),
        LawBookChapter(
            id = "book_consumer_2019",
            bookTitle = LocalizedText(
                en = "Consumer Protection Act 2019 — Filing & Jurisdiction",
                bn = "ক্রেতা সুরক্ষা আইন ২০১৯ — অভিযোগ দায়ের ও এক্তিয়ার",
                hi = "उपभोक्ता संरक्षण अधिनियम 2019 — परिवाद एवं क्षेत्राधिकार",
            ),
            category = "Consumer & MACT",
            statute = "Consumer Protection Act 2019",
            readMinutes = 4,
            keyPoints = LocalizedText(
                en = "District: up to ₹50 Lakh • State: ₹50 Lakh–₹2 Cr • National: above ₹2 Cr • Limitation: 2 years.",
                bn = "জেলা ফোরাম: ₹৫০ লক্ষ পর্যন্ত • রাজ্য: ₹৫০ লক্ষ–₹২ কোটি • জাতীয়: ₹২ কোটির বেশি • সময়সীমা: ২ বছর।",
                hi = "जिला: ₹50 लाख तक • राज्य: ₹50 लाख–₹2 करोड़ • राष्ट्रीय: ₹2 करोड़ से अधिक • परिसीमा: 2 वर्ष।",
            ),
            body = LocalizedText(
                en = "Note revised pecuniary limits (2021 Rules) based on 'value of goods or services PAID as consideration': District Commission ≤ ₹50 lakh; State Commission ₹50 lakh to ₹2 crore; National Commission > ₹2 crore. Complainant can now file where they reside or personally work for gain! Covers medical negligence (paid service), banking/insurance deficiency, builder delays, and e-commerce defects. Appeal period: 45 days (State Commission), 30 days (National Commission/SC).",
                bn = "পরিশোধিত মূল্যের ভিত্তিতে এক্তিয়ার: জেলা কমিশন ₹৫০ লক্ষ পর্যন্ত, রাজ্য কমিশন ₹৫০ লক্ষ–₹২ কোটি, জাতীয় কমিশন ₹২ কোটির ওপরে। অভিযোগকারী নিজ বসবাস বা কর্মস্থলের জেলাতেই মামলা করতে পারেন। সময়সীমা ২ বছর।",
                hi = "भुगतान किए गए मूल्य के आधार पर क्षेत्राधिकार तय होता है। उपभोक्ता अपने निवास स्थान से भी शिकायत दर्ज कर सकता है। परिसीमा 2 वर्ष है।",
            ),
        ),
        LawBookChapter(
            id = "book_mact_formula",
            bookTitle = LocalizedText(
                en = "Motor Accident Claims (MACT) — Compensation Formula",
                bn = "মোটর দুর্ঘটনা ক্ষতিপূরণ (MACT) — হিসাবের সূত্র",
                hi = "मोटर दुर्घटना दावा (MACT) — मुआवजा सूत्र",
            ),
            category = "Consumer & MACT",
            statute = "Motor Vehicles Act 1988 (Amended 2019)",
            readMinutes = 4,
            keyPoints = LocalizedText(
                en = "Loss of Dependency = Annual Income × (1 + Future Prospects) × (1 − Personal Exp.) × Multiplier + Conventional Heads.",
                bn = "ক্ষতিপূরণ = বার্ষিক আয় × (১ + ভবিষ্যৎ বৃদ্ধি) × (১ − ব্যক্তিগত খরচ) × মাল্টিপ্লায়ার + প্রচলিত ভাতা।",
                hi = "आश्रित हानि = वार्षिक आय × (1 + भविष्य संभावना) × (1 − निजी खर्च) × गुणक + पारंपरिक मद।",
            ),
            body = LocalizedText(
                en = "Per National Insurance Co. v. Pranay Sethi (2017): Future prospects — salaried below 40 yrs: 50%, 40–50 yrs: 30%, 50–60 yrs: 15%; self-employed below 40: 40%, 40–50: 25%, 50–60: 10%. Multiplier per Sarla Verma (2009): 15–25 yrs = 18; 26–30 = 17; 31–35 = 16; 36–40 = 15; 41–45 = 14; 46–50 = 13; 51–55 = 11; 56–60 = 9; 61–65 = 7; >65 = 5. Conventional heads: Loss of Estate ₹15,000, Funeral ₹15,000, Consortium ₹40,000 (enhanced 10% every 3 years).",
                bn = "Pranay Sethi ও Sarla Verma রায় অনুসারে ভবিষ্যৎ আয়ের বৃদ্ধি ও বয়স অনুযায়ী মাল্টিপ্লায়ার যোগ করে মোট ক্ষতিপূরণ হিসাব করা হয়। এছাড়া Estate, Funeral এবং Consortium ভাতা প্রতি ৩ বছরে ১০% করে বৃদ্ধি পায়।",
                hi = "Pranay Sethi और Sarla Verma निर्णयों के अनुसार आयु-आधारित गुणक (Multiplier) एवं भविष्य की संभावनाएं जोड़कर मुआवजा निर्धारित किया जाता है।",
            ),
            citations = listOf("National Insurance Co. v. Pranay Sethi (2017) 16 SCC 680", "Sarla Verma v. DTC (2009) 6 SCC 121"),
        ),
        LawBookChapter(
            id = "book_advocacy_drafting",
            bookTitle = LocalizedText(
                en = "Courtroom Advocacy, Cross-Examination & Drafting Guide",
                bn = "আদালতে সওয়াল, জেরা ও খসড়া রচনার ব্যবহারিক গাইড",
                hi = "न्यायालयीन बहस, जिरह एवं प्रारूपण मार्गदर्शिका",
            ),
            category = "Advocacy Practice",
            statute = "Bar Council Rules • BSA 2023 • CPC/BNSS",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Never ask a question in cross-exam without knowing the safe answer • Lead with facts, cite exact page/annexure, close cleanly.",
                bn = "জেরায় উত্তর না জেনে ঝুঁকিপূর্ণ প্রশ্ন করবেন না • সংক্ষেপে মূল তথ্য ও দলিলের পৃষ্ঠা উল্লেখ করে যুক্তি পেশ করুন।",
                hi = "जिरह में बिना उद्देश्य के जोखिम भरा प्रश्न न पूछें • स्पष्ट तथ्यों और पृष्ठ संख्या के साथ तर्क रखें।",
            ),
            body = LocalizedText(
                en = "Golden courtroom rules: (1) Prepare a one-page Chronology of Dates (dd/mm/yyyy format) with exhibit/annexure page numbers. (2) Keep pleadings concise — plead material facts, not evidence (Order VI Rule 2 CPC). (3) In cross-examination, use short closed-ended leading questions (BSA 146) — stop immediately once the witness admits your point. (4) Always verify limitation, jurisdiction, proper court fee, and mandatory statutory notices (e.g. Sec 80 CPC / NI Act 138 / BNSS 173(4)) before filing. (5) Maintain strict client confidentiality under Bar Council Rules & DPDP Act.",
                bn = "আদালতের সোনালী নিয়ম: (১) মামলার তারিখের সংক্ষিপ্ত ক্রমপঞ্জি (dd/mm/yyyy) ও পৃষ্ঠা নম্বর আগে থেকেই তৈরি রাখুন। (২) আরজিতে কেবল মূল তথ্য লিখুন, সাক্ষ্যের বিবরণ নয়। (৩) জেরায় ছোট ও নির্দিষ্ট প্রশ্ন করুন — সাক্ষী স্বীকার করে নিলে আর বাড়তি প্রশ্ন করবেন না। (৪) ফাইলিং-এর আগে তামাদি, এক্তিয়ার, কোর্ট ফি ও নোটিশ যাচাই করুন।",
                hi = "सुनहरे नियम: (1) तिथियों का कालानुक्रम (dd/mm/yyyy) पहले तैयार रखें। (2) अभिवचनों में केवल महत्वपूर्ण तथ्य लिखें। (3) जिरह में छोटे सूचक प्रश्न पूछें। (4) दाखिल करने से पूर्व परिसीमा, क्षेत्राधिकार व कोर्ट फीस जांचें।",
            ),
        ),
    ) + LawBooksExtraPart1.chapters + LawBooksExtraPart2.chapters

    fun search(query: String, category: String? = null): List<LawBookChapter> {
        val q = query.trim().lowercase()
        return chapters.filter { ch ->
            val matchCat = category == null || category == "All" || ch.category == category
            if (!matchCat) return@filter false
            if (q.isEmpty()) return@filter true
            ch.bookTitle.matches(query) ||
                ch.keyPoints.matches(query) ||
                ch.body.matches(query) ||
                ch.statute.lowercase().contains(q) ||
                ch.category.lowercase().contains(q)
        }
    }
}
