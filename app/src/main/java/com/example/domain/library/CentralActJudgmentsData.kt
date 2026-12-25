package com.example.domain.library

/**
 * Curated trilingual explanations and authentic Supreme Court landmark judgment digests
 * keyed by S.No in the attached Alphabetical List of Central Acts PDF (891 Acts).
 * Zero fabricated citations: court & year reflect widely known reported precedents.
 */
object CentralActJudgmentsData {

    val bySno: Map<Int, CentralActEnrichment> = mapOf(
        // 1. Aadhaar Act, 2016
        1 to CentralActEnrichment(
            summaryEn = "Provides statutory backing for Aadhaar unique identity numbers and targeted delivery of government subsidies, benefits, and services funded from the Consolidated Fund of India.",
            summaryBn = "আধার (Aadhaar) ইউনিক আইডেন্টিটি নম্বর এবং সরকারি ভর্তুকি, সুবিধা ও পরিষেবা সরাসরি প্রাপকের কাছে পৌঁছে দেওয়ার আইনি ভিত্তি প্রদান করে।",
            summaryHi = "आधार विशिष्ट पहचान संख्या तथा भारत की संचित निधि से वित्तपोषित सरकारी सब्सिडी, लाभ और सेवाओं के लक्षित वितरण को वैधानिक आधार देता है।",
            keyFocusEn = "Biometric/demographic privacy safeguards, Section 7 subsidy delivery, authentication limits, and UIDAI authority.",
            keyFocusBn = "বায়োমেট্রিক/ব্যক্তিগত তথ্যের সুরক্ষা, ধারা ৭ ভর্তুকি, প্রমাণীকরণের সীমা ও UIDAI কর্তৃপক্ষ।",
            keyFocusHi = "बायोमेट्रिक/व्यक्तिगत डेटा सुरक्षा, धारा 7 सब्सिडी, प्रमाणीकरण सीमाएँ और UIDAI प्राधिकरण।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Justice K.S. Puttaswamy (Retd.) vs Union of India (Aadhaar Judgment)",
                    court = "Supreme Court of India (5-Judge Bench)",
                    year = "2018",
                    citationNote = "Constitution Bench Judgment",
                    holdingEn = "Upheld the constitutional validity of the Aadhaar Act for targeted subsidies under Section 7 while striking down Section 57's private-company mandatory use and Section 33(2) disclosures without judicial oversight.",
                    holdingBn = "ধারা ৭-এ সরকারি ভর্তুকির জন্য আধার আইনের বৈধতা বহাল রেখেছে, তবে বেসরকারি সংস্থার জন্য বাধ্যতামূলক ব্যবহার (ধারা ৫৭) এবং বিচারিক নজরদারি ছাড়া তথ্য প্রকাশের কিছু অংশ বাতিল করেছে।",
                    holdingHi = "धारा 7 में सरकारी सब्सिडी हेतु आधार अधिनियम को वैध ठहराया, परंतु निजी कंपनियों द्वारा अनिवार्य उपयोग (धारा 57) को रद्द कर दिया।",
                ),
            ),
        ),
        // 9. Advocates Act, 1961
        9 to CentralActEnrichment(
            summaryEn = "Unifies the legal profession in India, establishes the Bar Council of India and State Bar Councils, regulates enrollment, right to practice, and professional misconduct inquiries.",
            summaryBn = "ভারতে আইন পেশাকে একীভূত করে, বার কাউন্সিল অব ইন্ডিয়া ও রাজ্য বার কাউন্সিল গঠন করে এবং আইনজীবীদের তালিকাভুক্তি, ওকালতির অধিকার ও পেশাগত শৃঙ্খলা নিয়ন্ত্রণ করে।",
            summaryHi = "भारत में विधि व्यवसाय को एकीकृत करता है, बार काउंसिल ऑफ इंडिया व राज्य बार काउंसिल गठित करता है और नामांकन व व्यावसायिक आचरण नियंत्रित करता है।",
            keyFocusEn = "Sections 24 (enrollment), 29–30 (right to practice), 35 (misconduct discipline).",
            keyFocusBn = "ধারা ২৪ (তালিকাভুক্তি), ২৯–৩০ (মামলা লড়ার অধিকার), ৩৫ (অসদাচরণের তদন্ত)।",
            keyFocusHi = "धारा 24 (नामांकन), 29–30 (वकालत का अधिकार), 35 (कदाचार जांच)।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Ex-Capt. Harish Uppal vs Union of India",
                    court = "Supreme Court of India",
                    year = "2002",
                    citationNote = "Constitution Bench",
                    holdingEn = "Held that lawyers have no right to go on strike or call for a boycott of courts, as it violates litigants' fundamental right to speedy justice.",
                    holdingBn = "রায় দিয়েছে যে আইনজীবীদের ধর্মঘট বা আদালত বয়কটের অধিকার নেই, কারণ এটি বিচারপ্রার্থীদের দ্রুত বিচার পাওয়ার মৌলিক অধিকার ক্ষুণ্ন করে।",
                    holdingHi = "ठहराया कि अधिवक्ताओं को हड़ताल या न्यायालय बहिष्कार का अधिकार नहीं है क्योंकि इससे त्वरित न्याय का अधिकार प्रभावित होता है।",
                ),
            ),
        ),
        // 38. Arbitration and Conciliation Act, 1996
        38 to CentralActEnrichment(
            summaryEn = "Modern framework for domestic arbitration, international commercial arbitration, conciliation, and enforcement of foreign arbitral awards with minimal court interference.",
            summaryBn = "দেশীয় সালিশি, আন্তর্জাতিক বাণিজ্যিক সালিশি, সমঝোতা এবং বিদেশি সালিশি রায় কার্যকর করার আধুনিক আইন, যেখানে আদালতের হস্তক্ষেপ ন্যূনতম।",
            summaryHi = "घरेलू मध्यस्थता, अंतरराष्ट्रीय वाणिज्यिक मध्यस्थता, सुलह और विदेशी पंचाटों के प्रवर्तन हेतु आधुनिक विधि।",
            keyFocusEn = "Sections 8, 9 (interim relief), 11 (appointment), 34 (setting aside award), 37 (appeals).",
            keyFocusBn = "ধারা ৮, ৯ (অন্তর্বর্তীকালীন প্রতিকার), ১১ (সালিশকারী নিয়োগ), ৩৪ (রায় বাতিল), ৩৭ (আপিল)।",
            keyFocusHi = "धारा 8, 9 (अंतरिम राहत), 11 (नियुक्ति), 34 (पंचाट अपास्त करना), 37 (अपील)।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Vidya Drolia vs Durga Trading Corporation",
                    court = "Supreme Court of India",
                    year = "2020",
                    citationNote = "3-Judge Bench",
                    holdingEn = "Laid down the four-fold test for non-arbitrability (disputes involving rights in rem, sovereignty, public interest, or exclusive statutory tribunals) and clarified Section 8/11 referral scope.",
                    holdingBn = "কোন বিরোধগুলি সালিশি-অযোগ্য তা নির্ধারণের চার-দফা মানদণ্ড স্থির করেছে এবং ধারা ৮ ও ১১-এর আওতা স্পষ্ট করেছে।",
                    holdingHi = "मध्यस्थता-अयोग्य विवादों के लिए चार-स्तरीय परीक्षण निर्धारित किया और धारा 8/11 के क्षेत्र को स्पष्ट किया।",
                ),
            ),
        ),
        // 78. Bharatiya Nagarik Suraksha Sanhita, 2023 (BNSS)
        78 to CentralActEnrichment(
            summaryEn = "Replaces the Code of Criminal Procedure, 1973 (CrPC) with updated criminal procedure rules including Zero FIR, e-FIR, mandatory videography during searches, forensic investigation mandates, and time-bound trial/judgment timelines.",
            summaryBn = "CrPC, 1973-এর পরিবর্তে নতুন ফৌজদারি কার্যবিধি — Zero FIR, e-FIR, তল্লাশির সময় বাধ্যতামূলক ভিডিওগ্রাফি, ফরেনসিক তদন্ত ও সময়সীমাবদ্ধ বিচার ও রায়ের বিধান যুক্ত হয়েছে।",
            summaryHi = "CrPC, 1973 के स्थान पर नई दंड प्रक्रिया संहिता — Zero FIR, e-FIR, तलाशी की अनिवार्य वीडियोग्राफी, फोरेंसिक जांच व समयबद्ध सुनवाई/निर्णय।",
            keyFocusEn = "531 Sections: FIR (S.173), arrest & bail, maintenance (S.144), inherent powers (S.528), audio-video evidence & digital trials.",
            keyFocusBn = "৫৩১টি ধারা: FIR (১৭৩), গ্রেপ্তার ও জামিন, ভরণপোষণ (১৪৪), অন্তর্নিহিত ক্ষমতা (৫২৮) ও ডিজিটাল বিচার।",
            keyFocusHi = "531 धाराएँ: FIR (173), गिरफ्तारी व जमानत, भरण-पोषण (144), अंतर्निहित शक्ति (528) और डिजिटल सुनवाई।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Lalita Kumari vs Government of Uttar Pradesh",
                    court = "Supreme Court of India (5-Judge Bench)",
                    year = "2013",
                    citationNote = "Foundational precedent on mandatory FIR (old S.154 CrPC / now S.173 BNSS)",
                    holdingEn = "Held that registration of an FIR is mandatory if information discloses commission of a cognizable offence; preliminary inquiry is permissible only in limited categories.",
                    holdingBn = "আমলযোগ্য অপরাধের তথ্য পেলে FIR নথিভুক্ত করা বাধ্যতামূলক; কেবল সীমিত ক্ষেত্রেই প্রাথমিক অনুসন্ধান অনুমোদিত।",
                    holdingHi = "संज्ञेय अपराध की सूचना प्राप्त होने पर FIR दर्ज करना अनिवार्य है; प्रारंभिक जांच केवल सीमित मामलों में ही अनुमत है।",
                ),
            ),
        ),
        // 79. Bharatiya Nyaya Sanhita, 2023 (BNS)
        79 to CentralActEnrichment(
            summaryEn = "Replaces the Indian Penal Code, 1860 (IPC) as India's primary substantive criminal law, introducing offences like organised crime, mob lynching, snatching, and community service as a punishment.",
            summaryBn = "IPC, 1860-এর পরিবর্তে ভারতের মূল ফৌজদারি আইন — সংগঠিত অপরাধ, গণপিটুনি, ছিনতাই এবং শাস্তি হিসাবে সমাজসেবার (Community Service) নতুন বিধান যুক্ত হয়েছে।",
            summaryHi = "IPC, 1860 के स्थान पर भारत का मुख्य दंड कानून — संगठित अपराध, मॉब लिंचिंग, झपटमारी व सामुदायिक सेवा दंड के नए प्रावधान।",
            keyFocusEn = "358 Sections: Murder (S.103), culpable homicide, cruelty (S.85), cheating (S.318), theft (S.303), criminal conspiracy.",
            keyFocusBn = "৩৫৮টি ধারা: হত্যা (১০৩), নৃশংসতা (৮৫), প্রতারণা (৩১৮), চুরি (৩০৩), অপরাধমূলক ষড়যন্ত্র।",
            keyFocusHi = "358 धाराएँ: हत्या (103), क्रूरता (85), धोखाधड़ी (318), चोरी (303) और आपराधिक षड्यंत्र।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Bachan Singh vs State of Punjab",
                    court = "Supreme Court of India (5-Judge Bench)",
                    year = "1980",
                    citationNote = "Sentencing precedent on murder (old S.302 IPC / now S.103 BNS)",
                    holdingEn = "Established the 'rarest of rare' doctrine: life imprisonment is the rule and the death penalty is the exception, balancing aggravating and mitigating circumstances.",
                    holdingBn = "হত্যার ক্ষেত্রে 'বিরলের মধ্যে বিরলতম' (rarest of rare) নীতি প্রতিষ্ঠা করেছে — যাবজ্জীবন সাধারণ নিয়ম, মৃত্যুদণ্ড ব্যতিক্রম।",
                    holdingHi = "मृत्युदंड पर 'दुर्लभतम से दुर्लभ' सिद्धांत स्थापित किया — आजीवन कारावास सामान्य नियम है और मृत्युदंड अपवाद।",
                ),
            ),
        ),
        // 80. Bharatiya Sakshya Adhiniyam, 2023 (BSA)
        80 to CentralActEnrichment(
            summaryEn = "Replaces the Indian Evidence Act, 1872 (IEA), formally recognizing electronic and digital records as primary documentary evidence with standardized admissibility certification.",
            summaryBn = "Indian Evidence Act, 1872-এর পরিবর্তে নতুন সাক্ষ্য আইন — ইলেকট্রনিক ও ডিজিটাল রেকর্ডকে আনুষ্ঠানিকভাবে প্রাথমিক দলিলি সাক্ষ্য হিসাবে স্বীকৃতি ও শংসাপত্র পদ্ধতি নির্ধারণ করেছে।",
            summaryHi = "भारतीय साक्ष्य अधिनियम, 1872 के स्थान पर नई साक्ष्य विधि — इलेक्ट्रॉनिक व डिजिटल अभिलेखों को प्राथमिक दस्तावेज़ी साक्ष्य की मान्यता देता है।",
            keyFocusEn = "170 Sections: Electronic evidence admissibility (S.63), confessions, dying declarations, burden of proof, privilege.",
            keyFocusBn = "১৭০টি ধারা: ইলেকট্রনিক সাক্ষ্য (ধারা ৬৩), স্বীকারোক্তি, মৃত্যুকালীন জবানবন্দি, প্রমাণের ভার।",
            keyFocusHi = "170 धाराएँ: इलेक्ट्रॉनिक साक्ष्य (धारा 63), संस्वीकृति, मृत्युकालीन कथन और सबूत का भार।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Arjun Panditrao Khotkar vs Kailash Kushanrao Gorantyal",
                    court = "Supreme Court of India (3-Judge Bench)",
                    year = "2020",
                    citationNote = "Electronic records certificate (old S.65B IEA / now S.63 BSA)",
                    holdingEn = "Clarified that a statutory certificate is a mandatory condition precedent for admitting secondary electronic evidence, unless the original device itself is produced in court.",
                    holdingBn = "মূল ডিভাইস আদালতে পেশ না করলে সেকেন্ডারি ইলেকট্রনিক সাক্ষ্য গ্রহণের জন্য আইনানুগ সার্টিফিকেট বাধ্যতামূলক।",
                    holdingHi = "मूल उपकरण प्रस्तुत न किए जाने पर द्वितीयक इलेक्ट्रॉनिक साक्ष्य के लिए वैधानिक प्रमाणपत्र अनिवार्य है।",
                ),
            ),
        ),
        // 126. Central Goods and Services Tax Act, 2017
        126 to CentralActEnrichment(
            summaryEn = "Levies and collects Central GST on intra-State supplies of goods and services across India as part of the unified indirect tax regime introduced by the 101st Constitutional Amendment.",
            summaryBn = "১০১তম সংবিধান সংশোধনীর মাধ্যমে প্রবর্তিত একক পরোক্ষ কর ব্যবস্থায় আন্তঃরাজ্য পণ্য ও পরিষেবা সরবরাহের ওপর কেন্দ্রীয় GST আরোপ ও আদায় নিয়ন্ত্রণ করে।",
            summaryHi = "101वें संविधान संशोधन द्वारा लागू एकीकृत अप्रत्यक्ष कर प्रणाली के अंतर्गत राज्य के भीतर माल व सेवाओं की आपूर्ति पर केंद्रीय GST लागू करता है।",
            keyFocusEn = "Input tax credit, registration, assessment, e-way bill compliance, adjudication, and appeals.",
            keyFocusBn = "ইনপুট ট্যাক্স ক্রেডিট, রেজিস্ট্রেশন, মূল্যায়ন, ই-ওয়ে বিল ও আপিল পদ্ধতি।",
            keyFocusHi = "इनपुट टैक्स क्रेडिट, पंजीकरण, कर निर्धारण, ई-वे बिल और अपील प्रक्रिया।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Union of India vs Mohit Minerals Pvt. Ltd.",
                    court = "Supreme Court of India",
                    year = "2022",
                    citationNote = "GST Council & Cooperative Federalism",
                    holdingEn = "Held that recommendations of the GST Council have persuasive value in cooperative federalism and are not strictly binding upon Parliament or State Legislatures.",
                    holdingBn = "রায় দিয়েছে যে GST কাউন্সিলের সুপারিশ যুক্তরাষ্ট্রীয় কাঠামোয় নির্দেশমূলক (persuasive), সংসদ বা বিধানসভার ওপর বাধ্যতামূলক নয়।",
                    holdingHi = "ठहराया कि GST परिषद की सिफारिशें सहकारी संघवाद में प्रेरक प्रकृति की हैं और संसद या राज्य विधानमंडल पर बाध्यकारी नहीं हैं।",
                ),
            ),
        ),
        // 174. Code of Civil Procedure, 1908 (CPC)
        174 to CentralActEnrichment(
            summaryEn = "Primary procedural law governing civil suits, pleadings, jurisdiction, temporary injunctions, decrees, execution, appeals, review, and revision in Indian civil courts.",
            summaryBn = "ভারতের দেওয়ানি আদালতে মামলা দায়ের, আর্জি/জবাব, এখতিয়ার, অন্তর্বর্তীকালীন নিষেধাজ্ঞা, ডিক্রি, ডিক্রি জারি, আপিল, রিভিউ ও রিভিশন পরিচালনার মূল কার্যবিধি।",
            summaryHi = "भारत के दीवानी न्यायालयों में वाद, अभिवचन, क्षेत्राधिकार, अस्थायी निषेधाज्ञा, डिक्री, निष्पादन, अपील, पुनर्विलोकन व पुनरीक्षण की मुख्य प्रक्रिया संहिता।",
            keyFocusEn = "Sections 9–11 (jurisdiction, res judicata), Order 7 Rule 11 (rejection), Order 39 (injunctions), Section 151.",
            keyFocusBn = "ধারা ৯–১১ (এখতিয়ার, রেস জুডিকাটা), অর্ডার ৭ রুল ১১, অর্ডার ৩৯ (নিষেধাজ্ঞা), ধারা ১৫১।",
            keyFocusHi = "धारा 9–11 (क्षेत्राधिकार, पूर्व न्याय), आदेश 7 नियम 11, आदेश 39 (निषेधाज्ञा), धारा 151।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Salem Advocate Bar Association vs Union of India",
                    court = "Supreme Court of India",
                    year = "2005",
                    citationNote = "CPC Amendments & Section 89 ADR",
                    holdingEn = "Upheld the validity of the 1999/2002 CPC amendments, clarified written statement timelines under Order 8 Rule 1 as directory in exceptional cases, and strengthened ADR under Section 89.",
                    holdingBn = "CPC সংশোধনীর বৈধতা বহাল রেখেছে এবং ধারা ৮৯-এর অধীনে বিকল্প বিরোধ নিষ্পত্তি (ADR) ব্যবস্থা জোরদার করেছে।",
                    holdingHi = "CPC संशोधनों को वैध ठहराया, असाधारण मामलों में लिखित कथन समय-सीमा को निर्देशात्मक माना और धारा 89 ADR को सुदृढ़ किया।",
                ),
            ),
        ),
        // 187. Companies Act, 2013
        187 to CentralActEnrichment(
            summaryEn = "Governs incorporation, governance, directors' duties, shareholder rights, corporate social responsibility (CSR), mergers, NCLT/NCLAT adjudication, and winding up of companies.",
            summaryBn = "কোম্পানি গঠন, কর্পোরেট সুশাসন, পরিচালকদের দায়িত্ব, শেয়ারহোল্ডারদের অধিকার, CSR, একীভূতকরণ, NCLT/NCLAT বিচার ও কোম্পানি অবসায়ন নিয়ন্ত্রণ করে।",
            summaryHi = "कंपनियों के निगमन, शासन, निदेशकों के कर्तव्य, शेयरधारक अधिकार, CSR, विलय, NCLT/NCLAT न्यायनिर्णयन व समापन को नियंत्रित करता है।",
            keyFocusEn = "Independent directors, CSR (S.135), oppression & mismanagement (S.241–242), SFIO, NCLT jurisdiction.",
            keyFocusBn = "স্বাধীন পরিচালক, CSR (ধারা ১৩৫), নিপীড়ন ও অব্যবস্থাপনা (২৪১–২৪২), NCLT এখতিয়ার।",
            keyFocusHi = "स्वतंत्र निदेशक, CSR (धारा 135), उत्पीड़न व कुप्रबंधन (241–242), NCLT क्षेत्राधिकार।",
        ),
        // 195. Consumer Protection Act, 2019
        195 to CentralActEnrichment(
            summaryEn = "Protects consumer rights against unfair trade practices, defective goods, deficient services, and e-commerce violations through District, State, and National Commissions plus CCPA.",
            summaryBn = "অসাধু বাণিজ্য, ত্রুটিপূর্ণ পণ্য, নিম্নমানের পরিষেবা ও ই-কমার্স অনিয়মের বিরুদ্ধে জেলা, রাজ্য ও জাতীয় ক্রেতা কমিশন এবং CCPA-এর মাধ্যমে ক্রেতা অধিকার রক্ষা করে।",
            summaryHi = "अनुचित व्यापार, दोषपूर्ण वस्तुओं, त्रुटिपूर्ण सेवाओं और ई-कॉमर्स उल्लंघनों से जिला, राज्य व राष्ट्रीय आयोगों तथा CCPA द्वारा उपभोक्ता संरक्षण प्रदान करता है।",
            keyFocusEn = "Product liability, e-commerce rules, mediation cells, pecuniary jurisdiction, unfair contracts.",
            keyFocusBn = "পণ্য দায়বদ্ধতা, ই-কমার্স বিধি, মধ্যস্থতা সেল, আর্থিক এখতিয়ার ও অন্যায্য চুক্তি।",
            keyFocusHi = "उत्पाद दायित्व, ई-कॉमर्स नियम, मध्यस्थता प्रकोष्ठ, आर्थिक क्षेत्राधिकार और अनुचित अनुबंध।",
        ),
        // 200. Copyright Act, 1957
        200 to CentralActEnrichment(
            summaryEn = "Protects original literary, dramatic, musical, artistic works, cinematograph films, sound recordings, and computer programs along with moral rights and fair dealing exceptions.",
            summaryBn = "মৌলিক সাহিত্য, নাটক, সংগীত, শিল্পকর্ম, চলচ্চিত্র, সাউন্ড রেকর্ডিং ও কম্পিউটার প্রোগ্রামের কপিরাইট এবং নৈতিক অধিকার ও ন্যায্য ব্যবহারের (fair dealing) সুরক্ষা দেয়।",
            summaryHi = "मौलिक साहित्यिक, नाट्य, संगीतात्मक, कलात्मक कृतियों, फिल्मों, ध्वनि रिकॉर्डिंग और कंप्यूटर प्रोग्रामों का कॉपीराइट संरक्षित करता है।",
            keyFocusEn = "Registration (optional for rights), fair dealing (S.52), infringement injunctions & statutory remedies.",
            keyFocusBn = "কপিরাইট সুরক্ষা, ন্যায্য ব্যবহার (ধারা ৫২), লঙ্ঘনের নিষেধাজ্ঞা ও ক্ষতিপূরণ।",
            keyFocusHi = "स्वत्व अधिकार, उचित व्यवहार (धारा 52), उल्लंघन निषेधाज्ञा और उपचार।",
        ),
        // 260. Dowry Prohibition Act, 1961
        260 to CentralActEnrichment(
            summaryEn = "Prohibits giving, taking, or demanding dowry in connection with marriage and treats dowry demands as cognizable, non-bailable offences.",
            summaryBn = "বিবাহ উপলক্ষ্যে পণ দেওয়া, নেওয়া বা দাবি করা নিষিদ্ধ করে এবং পণ দাবিকে আমলযোগ্য ও অজামিনযোগ্য অপরাধ হিসাবে গণ্য করে।",
            summaryHi = "विवाह के संदर्भ में दहेज देने, लेने या मांगने को निषिद्ध करता है और इसे संज्ञेय व गैर-जमानती अपराध मानता है।",
            keyFocusEn = "Sections 2 (definition), 3 (penalty for giving/taking), 4 (demand penalty), 6 (return to woman).",
            keyFocusBn = "ধারা ২ (সংজ্ঞা), ৩ (দেওয়া-নেওয়ার শাস্তি), ৪ (দাবির শাস্তি), ৬ (স্ত্রীর কাছে ফেরত)।",
            keyFocusHi = "धारा 2 (परिभाषा), 3 (देने-लेने का दंड), 4 (मांग का दंड), 6 (महिला को लौटाना)।",
        ),
        // 282. Environment (Protection) Act, 1986
        282 to CentralActEnrichment(
            summaryEn = "Umbrella legislation enacted after the Bhopal Gas tragedy empowering the Central Government to set emission/effluent standards, restrict polluting industries, and protect environmental quality.",
            summaryBn = "ভোপাল গ্যাস দুর্ঘটনার পর প্রণীত কেন্দ্রীয় পরিবেশ আইন — দূষণ মানদণ্ড নির্ধারণ, ক্ষতিকারক শিল্প নিয়ন্ত্রণ ও পরিবেশ রক্ষায় কেন্দ্রীয় সরকারকে বিশেষ ক্ষমতা দেয়।",
            summaryHi = "भोपाल गैस त्रासदी के पश्चात अधिनियमित व्यापक पर्यावरण कानून — प्रदूषण मानक तय करने व पर्यावरण संरक्षण के लिए केंद्र को अधिकार देता है।",
            keyFocusEn = "Section 3 (directions), Section 5 (closure orders), EIA rules, hazardous waste rules.",
            keyFocusBn = "ধারা ৩ (নির্দেশনা), ধারা ৫ (কারখানা বন্ধের আদেশ), EIA বিধি ও বর্জ্য নিয়ন্ত্রণ।",
            keyFocusHi = "धारा 3 (निर्देश), धारा 5 (बंद करने के आदेश), EIA नियम व अपशिष्ट नियंत्रण।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "M.C. Mehta vs Union of India (Oleum Gas Leak)",
                    court = "Supreme Court of India (5-Judge Bench)",
                    year = "1986",
                    citationNote = "Absolute Liability Doctrine",
                    holdingEn = "Established the Principle of Absolute Liability for enterprises engaged in hazardous or inherently dangerous activities, without the exceptions available under strict liability.",
                    holdingBn = "বিপজ্জনক শিল্প প্রতিষ্ঠানের ক্ষেত্রে 'পরম দায়বদ্ধতা' (Absolute Liability) নীতি প্রতিষ্ঠা করেছে — কোনো ব্যতিক্রম প্রযোজ্য নয়।",
                    holdingHi = "खतरनाक उद्योगों के लिए बिना किसी अपवाद के 'पूर्ण दायित्व' (Absolute Liability) का सिद्धांत स्थापित किया।",
                ),
            ),
        ),
        // 352. Hindu Marriage Act, 1955
        352 to CentralActEnrichment(
            summaryEn = "Codifies marriage conditions, solemnization, restitution of conjugal rights, judicial separation, divorce grounds (mutual and contested), permanent alimony, and child custody among Hindus, Buddhists, Jains, and Sikhs.",
            summaryBn = "হিন্দু, বৌদ্ধ, জৈন ও শিখদের বিবাহের শর্ত, বৈবাহিক অধিকার পুনরুদ্ধার, বিচারিক পৃথকীকরণ, বিবাহবিচ্ছেদ (পারস্পরিক ও একতরফা), স্থায়ী খোরপোশ ও সন্তানের অভিভাবকত্ব নিয়ন্ত্রণ করে।",
            summaryHi = "हिंदुओं, बौद्धों, जैनियों व सिखों में विवाह शर्तों, दाम्पत्य अधिकार पुनस्र्थापना, न्यायिक पृथक्करण, तलाक, स्थायी गुजारा भत्ता और संतान अभिरक्षा को विनियमित करता है।",
            keyFocusEn = "Sections 5 (conditions), 9 (RCR), 13 (divorce), 13B (mutual consent), 24–25 (alimony), 26 (custody).",
            keyFocusBn = "ধারা ৫, ৯ (পুনরুদ্ধার), ১৩ (বিচ্ছেদ), ১৩বি (পারস্পরিক সম্মতি), ২৪–২৫ (খোরপোশ), ২৬ (অভিভাবকত্ব)।",
            keyFocusHi = "धारा 5, 9, 13 (तलाक), 13B (आपसी सहमति), 24–25 (गुजारा भत्ता), 26 (अभिरक्षा)।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Amardeep Singh vs Harveen Kaur",
                    court = "Supreme Court of India",
                    year = "2017",
                    citationNote = "Section 13B(2) Cooling-off Period",
                    holdingEn = "Held that the 6-month statutory cooling-off period for mutual consent divorce under Section 13B(2) is directory, not mandatory, and can be waived where reconciliation is impossible.",
                    holdingBn = "পারস্পরিক সম্মতিতে বিবাহবিচ্ছেদে (ধারা ১৩বি(২)) ৬ মাসের অপেক্ষাকাল বাধ্যতামূলক নয়; মীমাংসার সম্ভাবনা না থাকলে আদালত তা মওকুফ করতে পারে।",
                    holdingHi = "आपसी सहमति से तलाक में धारा 13B(2) की 6 महीने की प्रतीक्षा अवधि अनिवार्य नहीं है; सुलह असंभव होने पर न्यायालय इसे माफ कर सकता है।",
                ),
            ),
        ),
        // 354. Hindu Succession Act, 1956
        354 to CentralActEnrichment(
            summaryEn = "Governs intestate succession and coparcenary property rights among Hindus, including equal birthright of daughters after the 2005 Amendment.",
            summaryBn = "হিন্দুদের উইলবিহীন উত্তরাধিকার ও যৌথ পরিবারের সম্পত্তিতে অধিকার নিয়ন্ত্রণ করে — ২০০৫ সংশোধনীর পর কন্যারাও পুত্রদের সমান জন্মগত উত্তরাধিকারী।",
            summaryHi = "हिंदुओं में निर्वसीयती उत्तराधिकार और सहदायिकी संपत्ति अधिकार नियंत्रित करता है — 2005 संशोधन के बाद पुत्रियों को समान जन्मसिद्ध अधिकार प्राप्त है।",
            keyFocusEn = "Section 6 (daughters as coparceners), Class I & II heirs, Section 14 (woman's absolute property).",
            keyFocusBn = "ধারা ৬ (কন্যাদের সমানাধিকার), প্রথম ও দ্বিতীয় শ্রেণির ওয়ারিশ, ধারা ১৪ (নারীর পূর্ণ মালিকানা)।",
            keyFocusHi = "धारा 6 (पुत्री का सहदायिकी अधिकार), वर्ग I व II उत्तराधिकारी, धारा 14 (महिला की पूर्ण संपत्ति)।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Vineeta Sharma vs Rakesh Sharma",
                    court = "Supreme Court of India (3-Judge Bench)",
                    year = "2020",
                    citationNote = "Section 6 Equal Coparcenary Rights",
                    holdingEn = "Held that daughters acquire coparcenary rights by birth under amended Section 6 regardless of whether the father was alive on 9 September 2005.",
                    holdingBn = "সংশোধিত ধারা ৬ অনুযায়ী কন্যারা জন্মসূত্রে সমান অংশীদার — ৯ সেপ্টেম্বর ২০০৫-এ পিতা জীবিত ছিলেন কি না তা বিচার্য নয়।",
                    holdingHi = "पुत्रियों को संशोधित धारा 6 के तहत जन्म से सहदायिकी अधिकार मिलता है, चाहे 9 सितंबर 2005 को पिता जीवित रहे हों या नहीं।",
                ),
            ),
        ),
        // 358. Illegal Migrants (Determination by Tribunals) Act, 1983 (PDF Footnote 1)
        358 to CentralActEnrichment(
            summaryEn = "Historical Act applicable to Assam that shifted the burden of proving nationality for alleged illegal migrants. Struck down entirely by the Supreme Court (PDF Footnote 1).",
            summaryBn = "আসামের জন্য প্রণীত ঐতিহাসিক আইন যা নাগরিকত্ব প্রমাণের ভার পরিবর্তন করেছিল। সুপ্রিম কোর্টে সম্পূর্ণ বাতিল ঘোষিত (PDF পাদটীকা ১)।",
            summaryHi = "असम हेतु अधिनियमित ऐतिहासिक कानून जिसे सर्वोच्च न्यायालय ने पूर्णतः असंवैधानिक घोषित कर रद्द कर दिया (PDF पादटिप्पणी 1)।",
            keyFocusEn = "Status: Struck down as unconstitutional in December 2006 (PDF Footnote 1).",
            keyFocusBn = "অবস্থান: ডিসেম্বর ২০০৬-এ সুপ্রিম কোর্ট কর্তৃক বাতিল।",
            keyFocusHi = "स्थिति: दिसंबर 2006 में सर्वोच्च न्यायालय द्वारा रद्द।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Sarbananda Sonowal vs Union of India",
                    court = "Supreme Court of India",
                    year = "2006",
                    citationNote = "Cited directly in attached PDF (Page 8, Footnote 1)",
                    holdingEn = "Struck down the IMDT Act as unconstitutional for violating Article 355 (Union's duty to protect States against external aggression and internal disturbance) and creating an unreasonable classification under Article 14.",
                    holdingBn = "অনুচ্ছেদ ৩৫৫ ও ১৪ লঙ্ঘনের কারণে সুপ্রিম কোর্ট IMDT আইনটিকে অসাংবিধানিক বলে বাতিল ঘোষণা করে।",
                    holdingHi = "अनुच्छेद 355 एवं 14 के उल्लंघन के कारण सर्वोच्च न्यायालय ने IMDT अधिनियम को असंवैधानिक घोषित कर रद्द कर दिया।",
                ),
            ),
        ),
        // 364. Income-tax Act, 1961
        364 to CentralActEnrichment(
            summaryEn = "Primary direct taxation statute of India governing computation, assessment, deductions, TDS/TCS, reassessment, penalties, and appeals on income tax.",
            summaryBn = "ভারতের প্রধান প্রত্যক্ষ কর আইন — আয়কর হিসাব, মূল্যায়ন, ছাড়, TDS/TCS, পুনর্মূল্যায়ন, জরিমানা ও আপিল প্রক্রিয়া নিয়ন্ত্রণ করে।",
            summaryHi = "भारत का मुख्य प्रत्यक्ष कर कानून — आयकर गणना, निर्धारण, कटौती, TDS/TCS, पुनर्निर्धारण, दंड एवं अपील नियंत्रित करता है।",
            keyFocusEn = "Heads of income, Chapter VI-A deductions, reassessment (S.147–148), ITAT & HC appeals.",
            keyFocusBn = "আয়ের খাত, অধ্যায় VI-A ছাড়, পুনর্মূল্যায়ন (১৪৭–১৪৮), ITAT ও হাইকোর্ট আপিল।",
            keyFocusHi = "आय के शीर्ष, अध्याय VI-A कटौती, पुनर्निर्धारण (147–148), ITAT व उच्च न्यायालय अपील।",
        ),
        // 372. Indian Contract Act, 1872
        372 to CentralActEnrichment(
            summaryEn = "Foundational law governing formation, free consent, void/voidable agreements, breach remedies, indemnity, guarantee, bailment, pledge, and agency contracts.",
            summaryBn = "চুক্তি গঠন, স্বাধীন সম্মতি, বাতিল ও বাতিলযোগ্য চুক্তি, চুক্তিভঙ্গের ক্ষতিপূরণ, ক্ষতিপূরণের অঙ্গীকার, জামানত ও এজেন্সি সংক্রান্ত মূল আইন।",
            summaryHi = "संविदा निर्माण, स्वतंत्र सहमति, शून्य/शून्यकरणीय करार, संविदा भंग उपचार, क्षतिपूर्ति, प्रत्याभूति, उपनिधान, गिरवी व अभिकरण का मूल कानून।",
            keyFocusEn = "Sections 10 (valid contract), 23 (lawful object), 27 (restraint of trade), 56 (frustration), 73–74 (damages).",
            keyFocusBn = "ধারা ১০, ২৩ (বৈধ উদ্দেশ্য), ২৭, ৫৬ (অসম্ভবতা), ৭৩–৭৪ (ক্ষতিপূরণ)।",
            keyFocusHi = "धारा 10, 23, 27, 56 (नैराश्य सिद्धांत), 73–74 (नुकसान भरपाई)।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Mohori Bibee vs Dharmodas Ghose",
                    court = "Privy Council",
                    year = "1903",
                    citationNote = "Minor's Agreement (Section 11)",
                    holdingEn = "Held that a contract entered into by a minor is void ab initio (void from the very beginning), not merely voidable.",
                    holdingBn = "নাবালকের সঙ্গে সম্পাদিত যেকোনো চুক্তি শুরু থেকেই সম্পূর্ণ বাতিল (void ab initio)।",
                    holdingHi = "अवयस्क द्वारा किया गया समझौता प्रारंभ से ही शून्य (void ab initio) होता है।",
                ),
            ),
        ),
        // 411. Information Technology Act, 2000
        411 to CentralActEnrichment(
            summaryEn = "Governs electronic commerce, digital signatures, intermediary safe harbour, data protection negligence, cyber crimes, hacking, identity theft, and cyber appellate remedies.",
            summaryBn = "ই-কমার্স, ডিজিটাল স্বাক্ষর, ইন্টারমিডিয়ারি সুরক্ষা, সাইবার অপরাধ, হ্যাকিং, পরিচয় চুরি এবং সাইবার ক্ষতিপূরণ নিয়ন্ত্রণ করে।",
            summaryHi = "ई-कॉमर्स, डिजिटल हस्ताक्षर, मध्यवर्ती सुरक्षा, साइबर अपराध, हैकिंग, पहचान चोरी व साइबर उपचार नियंत्रित करता है।",
            keyFocusEn = "Sections 43 (compensation), 66/66C/66D (cyber offences), 67 (obscene content), 79 (intermediary safe harbour).",
            keyFocusBn = "ধারা ৪৩, ৬৬/৬৬সি/৬৬ডি (সাইবার অপরাধ), ৬৭, ৭৯ (ইন্টারমিডিয়ারি সুরক্ষা)।",
            keyFocusHi = "धारा 43, 66/66C/66D (साइबर अपराध), 67 और 79 (मध्यवर्ती संरक्षण)।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Shreya Singhal vs Union of India",
                    court = "Supreme Court of India",
                    year = "2015",
                    citationNote = "Free Speech Online (Section 66A & Section 79)",
                    holdingEn = "Struck down Section 66A as unconstitutional for vagueness and overbreadth under Article 19(1)(a), and read down Section 79(3)(b) to require a court or government order for takedowns.",
                    holdingBn = "অনুচ্ছেদ ১৯(১)(ক) লঙ্ঘনের কারণে ধারা ৬৬এ বাতিল করেছে এবং ধারা ৭৯-এ কনটেন্ট অপসারণের জন্য আদালত বা সরকারি আদেশ বাধ্যতামূলক করেছে।",
                    holdingHi = "अनुच्छेद 19(1)(क) के तहत धारा 66A को असंवैधानिक घोषित कर रद्द किया तथा धारा 79(3)(b) में न्यायालय/सरकारी आदेश की आवश्यकता स्पष्ट की।",
                ),
            ),
        ),
        // 416. Insolvency and Bankruptcy Code, 2016
        416 to CentralActEnrichment(
            summaryEn = "Time-bound consolidated framework for corporate insolvency resolution (CIRP), liquidation, and bankruptcy of individuals/partnerships before NCLT and DRT.",
            summaryBn = "NCLT ও DRT-এর মাধ্যমে কোম্পানি, ব্যক্তি ও অংশীদারিত্ব প্রতিষ্ঠানের দেউলিয়াপনা সমাধান ও অবসায়নের সময়সীমাবদ্ধ আইন।",
            summaryHi = "NCLT व DRT के समक्ष कंपनियों, व्यक्तियों और साझेदारी फर्मों के दिवाला समाधान एवं परिसमापन हेतु समयबद्ध संहिता।",
            keyFocusEn = "Sections 7, 9, 10 (initiation), 14 (moratorium), 29A (ineligibility), CoC commercial wisdom.",
            keyFocusBn = "ধারা ৭, ৯, ১০, ১৪ (মরাটোরিয়াম), ২৯এ এবং CoC-এর বাণিজ্যিক সিদ্ধান্ত।",
            keyFocusHi = "धारा 7, 9, 10, 14 (स्थगन), 29A और ऋणदाता समिति (CoC) का वाणिज्यिक विवेक।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Swiss Ribbons Pvt. Ltd. vs Union of India",
                    court = "Supreme Court of India",
                    year = "2019",
                    citationNote = "Constitutional Validity of IBC",
                    holdingEn = "Upheld the constitutional validity of the IBC in its entirety, emphasizing that its primary purpose is revival and resolution of corporate debtors rather than liquidation.",
                    holdingBn = "IBC-এর সম্পূর্ণ সাংবিধানিক বৈধতা বহাল রেখেছে এবং বলেছে এর মূল লক্ষ্য অবসায়ন নয়, বরং কোম্পানির পুনরুজ্জীবন ও সমাধান।",
                    holdingHi = "IBC की पूर्ण संवैधानिक वैधता बरकरार रखी और कहा कि इसका प्राथमिक उद्देश्य परिसमापन नहीं बल्कि पुनरुद्धार व समाधान है।",
                ),
            ),
        ),
        // 472. Limitation Act, 1963
        472 to CentralActEnrichment(
            summaryEn = "Prescribes statutory time limits for filing civil suits, appeals, and applications, along with rules on condonation of delay, exclusion of time, and acknowledgment of debt.",
            summaryBn = "দেওয়ানি মামলা, আপিল ও আবেদন দায়েরের সময়সীমা, বিলম্ব মওকুফ (ধারা ৫), সময় বাদ দেওয়া এবং ঋণের স্বীকৃতির নিয়ম নির্ধারণ করে।",
            summaryHi = "दीवानी वाद, अपील व आवेदन दायर करने की समय-सीमा, विलंब माफी (धारा 5), समय का अपवर्जन व ऋण स्वीकृति के नियम तय करता है।",
            keyFocusEn = "Section 3 (bar of limitation), Section 5 (sufficient cause), Section 14 (bona fide court), Section 18 (acknowledgment).",
            keyFocusBn = "ধারা ৩ (তামাদি বাধা), ধারা ৫ (উপযুক্ত কারণ), ধারা ১৪, ধারা ১৮ (স্বীকৃতি)।",
            keyFocusHi = "धारा 3, धारा 5 (पर्याप्त कारण), धारा 14 और धारा 18 (स्वीकृति)।",
        ),
        // 481. Mediation Act, 2023
        481 to CentralActEnrichment(
            summaryEn = "Institutionalizes voluntary, online, and community mediation in India with enforceable mediated settlement agreements and confidentiality guarantees.",
            summaryBn = "ভারতে স্বেচ্ছা-মধ্যস্থতা, অনলাইন ও কমিউনিটি মধ্যস্থতাকে প্রাতিষ্ঠানিক রূপ দেয় এবং মধ্যস্থতা চুক্তির গোপনীয়তা ও আইনি কার্যকরযোগ্যতা নিশ্চিত করে।",
            summaryHi = "भारत में स्वैच्छिक, ऑनलाइन एवं सामुदायिक मध्यस्थता को संस्थागत रूप देता है और समझौतों की गोपनीयता व प्रवर्तनीयता सुनिश्चित करता है।",
            keyFocusEn = "Time-bound mediation (120+60 days), Mediation Council of India, mediated settlement enforcement.",
            keyFocusBn = "সময়বদ্ধ মধ্যস্থতা (১২০+৬০ দিন), Mediation Council of India ও চুক্তি কার্যকরকরণ।",
            keyFocusHi = "समयबद्ध मध्यस्थता (120+60 दिन), भारतीय मध्यस्थता परिषद और समझौता प्रवर्तन।",
        ),
        // 526. Motor Vehicles Act, 1988
        526 to CentralActEnrichment(
            summaryEn = "Regulates licensing, registration, traffic offences, third-party insurance, and compensation claims before Motor Accidents Claims Tribunals (MACT).",
            summaryBn = "ড্রাইভিং লাইসেন্স, গাড়ির রেজিস্ট্রেশন, ট্রাফিক অপরাধ, থার্ড-পার্টি বিমা এবং MACT-তে দুর্ঘটনার ক্ষতিপূরণ দাবি নিয়ন্ত্রণ করে।",
            summaryHi = "ड्राइविंग लाइसेंस, वाहन पंजीकरण, यातायात अपराध, तृतीय-पक्ष बीमा और MACT मुआवजा दावों को विनियमित करता है।",
            keyFocusEn = "MACT claims (S.166), structured compensation, hit-and-run relief, mandatory insurance.",
            keyFocusBn = "MACT দাবি (ধারা ১৬৬), ক্ষতিপূরণ হিসাব, হিট-অ্যান্ড-রান ও বাধ্যতামূলক বিমা।",
            keyFocusHi = "MACT दावे (धारा 166), मुआवजा गणना, हिट-एंड-रन राहत व अनिवार्य बीमा।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "National Insurance Co. Ltd. vs Pranay Sethi",
                    court = "Supreme Court of India (5-Judge Bench)",
                    year = "2017",
                    citationNote = "Standardized MACT Compensation",
                    holdingEn = "Standardized future-prospects percentages and conventional heads (loss of estate, consortium, funeral expenses) for just and uniform motor accident compensation.",
                    holdingBn = "সড়ক দুর্ঘটনার ক্ষতিপূরণে ভবিষ্যৎ আয়ের শতাংশ এবং প্রচলিত খাতগুলির (estate, consortium, অন্ত্যেষ্টি) অভিন্ন মানদণ্ড স্থির করেছে।",
                    holdingHi = "मोटर दुर्घटना मुआवजे में भविष्य की संभावनाओं और पारंपरिक मदों (कंसोर्टियम, अंतिम संस्कार आदि) हेतु एकसमान मानक तय किए।",
                ),
            ),
        ),
        // 537. Narcotic Drugs and Psychotropic Substances Act, 1985 (PDF Footnote)
        537 to CentralActEnrichment(
            summaryEn = "Stringent legislation prohibiting cultivation, manufacture, possession, sale, transport, and consumption of narcotic drugs and psychotropic substances with strict bail conditions under Section 37.",
            summaryBn = "মাদকদ্রব্য ও সাইকোট্রপিক পদার্থের চাষ, উৎপাদন, রাখা, বিক্রি ও পরিবহন কঠোরভাবে নিষিদ্ধ করে এবং ধারা ৩৭-এ কঠোর জামিনের শর্ত আরোপ করে।",
            summaryHi = "मादक पदार्थों व मनःप्रभावी तत्वों के उत्पादन, कब्जे, बिक्री व परिवहन पर कठोर प्रतिबंध लगाता है और धारा 37 में सख्त जमानत शर्तें रखता है।",
            keyFocusEn = "Small/intermediate/commercial quantities, S.37 bail bar, S.42/50 search safeguards; S.32-A struck down in part (PDF Footnote).",
            keyFocusBn = "বাণিজ্যিক পরিমাণ, ধারা ৩৭ জামিন বাধা, ধারা ৪২/৫০ তল্লাশি সুরক্ষা; PDF পাদটীকা অনুযায়ী ধারা ৩২-এ আংশিক বাতিল।",
            keyFocusHi = "वाणिज्यिक मात्रा, धारा 37 जमानत, धारा 42/50 तलाशी संरक्षण; PDF पादटिप्पणी अनुसार धारा 32-A आंशिक रद्द।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Dadu @ Tulsidas vs State of Maharashtra",
                    court = "Supreme Court of India",
                    year = "2000",
                    citationNote = "Referenced by PDF Page 12 Footnote (S.32-A)",
                    holdingEn = "Declared Section 32-A unconstitutional to the extent it completely took away the appellate court's power to suspend the sentence of a convict under the NDPS Act.",
                    holdingBn = "NDPS আইনে দণ্ডিত ব্যক্তির সাজা স্থগিত রাখার আদালতের ক্ষমতা কেড়ে নেওয়া অংশে ধারা ৩২-এ অসাংবিধানিক ঘোষণা করা হয়েছে।",
                    holdingHi = "NDPS अधिनियम के तहत दोषी की सजा निलंबित करने की न्यायालय की शक्ति छीनने की सीमा तक धारा 32-A को असंवैधानिक घोषित किया।",
                ),
            ),
        ),
        // 574. National Judicial Appointments Commission Act, 2014 (PDF Footnote 1)
        574 to CentralActEnrichment(
            summaryEn = "Attempted to replace the judicial Collegium system for appointing Supreme Court and High Court judges. Struck down entirely by the Supreme Court (PDF Footnote 1).",
            summaryBn = "সুপ্রিম কোর্ট ও হাইকোর্টের বিচারপতি নিয়োগে কলেজিয়াম ব্যবস্থার বিকল্প আনার আইন। সুপ্রিম কোর্ট কর্তৃক সম্পূর্ণ বাতিল (PDF পাদটীকা ১)।",
            summaryHi = "सर्वोच्च व उच्च न्यायालय के न्यायाधीशों की नियुक्ति हेतु कॉलेजियम प्रणाली के स्थान पर लाया गया अधिनियम, जो सुप्रीम कोर्ट द्वारा रद्द कर दिया गया।",
            keyFocusEn = "Status: Struck down on 16 October 2015 (PDF Page 13, Footnote 1).",
            keyFocusBn = "অবস্থান: ১৬ অক্টোবর ২০১৫ তারিখে সুপ্রিম কোর্টে বাতিল।",
            keyFocusHi = "स्थिति: 16 अक्टूबर 2015 को सर्वोच्च न्यायालय द्वारा रद्द।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Supreme Court Advocates-on-Record Association & Anr. vs Union of India",
                    court = "Supreme Court of India (5-Judge Bench)",
                    year = "2015",
                    citationNote = "Cited directly in attached PDF (Page 13, Footnote 1)",
                    holdingEn = "Struck down the 99th Amendment and the NJAC Act as violating judicial independence, which forms part of the Constitution's Basic Structure, thereby restoring the Collegium system.",
                    holdingBn = "বিচার বিভাগের স্বাধীনতা (সংবিধানের মূল কাঠামো) লঙ্ঘনের কারণে NJAC আইন ও ৯৯তম সংশোধনী বাতিল করে কলেজিয়াম ব্যবস্থা পুনর্বহাল করেছে।",
                    holdingHi = "न्यायपालिका की स्वतंत्रता (मूल संरचना) के उल्लंघन के कारण NJAC अधिनियम व 99वें संशोधन को रद्द कर कॉलेजियम प्रणाली बहाल की।",
                ),
            ),
        ),
        // 583. National Tax Tribunal Act, 2005 (PDF Footnote 2)
        583 to CentralActEnrichment(
            summaryEn = "Sought to establish a National Tax Tribunal transferring High Court tax appellate jurisdiction. Struck down by the Supreme Court (PDF Footnote 2).",
            summaryBn = "হাইকোর্টের কর আপিল এখতিয়ার সরিয়ে ন্যাশনাল ট্যাক্স ট্রাইব্যুনাল গঠনের আইন। সুপ্রিম কোর্টে বাতিল ঘোষিত (PDF পাদটীকা ২)।",
            summaryHi = "उच्च न्यायालयों का कर अपीलीय क्षेत्राधिकार राष्ट्रीय कर अधिकरण को देने हेतु बनाया गया अधिनियम — सर्वोच्च न्यायालय द्वारा रद्द।",
            keyFocusEn = "Status: Struck down on 25 September 2014 (PDF Page 13, Footnote 2).",
            keyFocusBn = "অবস্থান: ২৫ সেপ্টেম্বর ২০১৪ তারিখে সুপ্রিম কোর্টে বাতিল।",
            keyFocusHi = "स्थिति: 25 सितंबर 2014 को सर्वोच्च न्यायालय द्वारा रद्द।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Madras Bar Association vs Union of India & Anr.",
                    court = "Supreme Court of India (5-Judge Bench)",
                    year = "2014",
                    citationNote = "Cited directly in attached PDF (Page 13, Footnote 2)",
                    holdingEn = "Struck down the NTT Act as unconstitutional because a tribunal cannot substitute the core judicial review and appellate powers of High Courts without matching independence guarantees.",
                    holdingBn = "সমান স্বাধীনতা ও সুরক্ষা ছাড়া হাইকোর্টের মূল বিচারিক ক্ষমতা ট্রাইব্যুনালে হস্তান্তর করা যায় না — তাই NTT আইন বাতিল করা হয়েছে।",
                    holdingHi = "समान स्वतंत्रता के बिना उच्च न्यायालय की न्यायिक शक्तियाँ अधिकरण को नहीं सौंपी जा सकतीं — अतः NTT अधिनियम रद्द किया गया।",
                ),
            ),
        ),
        // 588. Negotiable Instruments Act, 1881
        588 to CentralActEnrichment(
            summaryEn = "Governs promissory notes, bills of exchange, and cheques — notably Section 138 cheque bounce criminal liability, statutory notice timelines, and interim compensation.",
            summaryBn = "প্রমিসরি নোট, বিনিময় বিল ও চেক নিয়ন্ত্রণ করে — বিশেষত ধারা ১৩৮ চেক বাউন্স মামলা, আইনি নোটিশের সময়সীমা ও অন্তর্বর্তীকালীন ক্ষতিপূরণ।",
            summaryHi = "वचन पत्र, विनिमय बिल और चेक नियंत्रित करता है — विशेषकर धारा 138 चेक बाउंस, वैधानिक नोटिस समय-सीमा व अंतरिम मुआवजा।",
            keyFocusEn = "Section 138 (15-day notice, 30-day complaint), Section 139 (presumption), Section 143A (20% interim relief).",
            keyFocusBn = "ধারা ১৩৮ (১৫ দিন নোটিশ, ৩০ দিন মামলা), ধারা ১৩৯, ধারা ১৪৩এ (২০% অন্তর্বর্তীকালীন)।",
            keyFocusHi = "धारा 138 (15 दिन नोटिस, 30 दिन शिकायत), धारा 139, धारा 143A (20% अंतरिम राहत)।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "In Re: Expeditious Trial of Cases under Section 138 NI Act",
                    court = "Supreme Court of India (5-Judge Bench)",
                    year = "2021",
                    citationNote = "Suo Motu Writ on Cheque Bounce Backlog",
                    holdingEn = "Directed conversion of summary to summons trial only with recorded reasons, allowed affidavit evidence for formal witnesses, and clarified Section 202 inquiry scope.",
                    holdingBn = "ধারা ১৩৮ মামলার দ্রুত নিষ্পত্তিতে লিখিত কারণ ছাড়া সামারি ট্রায়াল বদল না করা এবং আনুষ্ঠানিক সাক্ষ্যে হলফনামা গ্রহণের নির্দেশ দিয়েছে।",
                    holdingHi = "धारा 138 मामलों के त्वरित निस्तारण हेतु कारण दर्ज किए बिना समरी ट्रायल न बदलने और शपथपत्र साक्ष्य की अनुमति के निर्देश दिए।",
                ),
            ),
        ),
        // 658. Prevention of Corruption Act, 1988
        658 to CentralActEnrichment(
            summaryEn = "Consolidates anti-corruption law governing bribery, criminal misconduct, and disproportionate assets of public servants, with sanction and trial rules before Special Judges.",
            summaryBn = "সরকারি কর্মচারীদের ঘুষ, অপরাধমূলক অসদাচরণ ও আয়-বহির্ভূত সম্পত্তি সংক্রান্ত দুর্নীতি দমন আইন এবং বিশেষ আদালতে বিচারের বিধান।",
            summaryHi = "लोक सेवकों की रिश्वत, आपराधिक कदाचार व आय से अधिक संपत्ति से संबंधित भ्रष्टाचार निरोधक कानून।",
            keyFocusEn = "Section 7 (bribe), 13 (misconduct), 17A (prior approval), 19 (prosecution sanction).",
            keyFocusBn = "ধারা ৭ (ঘুষ), ১৩ (অসদাচরণ), ১৭এ (পূর্বানুমোদন), ১৯ (বিচার অনুমোদন)।",
            keyFocusHi = "धारा 7, 13, 17A (पूर्व अनुमोदन) और 19 (अभियोजन स्वीकृति)।",
        ),
        // 661. Prevention of Money Laundering Act, 2003 (2002)
        661 to CentralActEnrichment(
            summaryEn = "Empowers attachment, freezing, and confiscation of proceeds of crime and criminalizes laundering of tainted money arising from scheduled offences.",
            summaryBn = "তালিকাভুক্ত অপরাধ থেকে অর্জিত কালো টাকা/সম্পদ বাজেয়াপ্ত করা ও মানি লন্ডারিং প্রতিরোধে বিশেষ তদন্ত ও বিচারের ক্ষমতা দেয়।",
            summaryHi = "अनुसूचित अपराधों से अर्जित अपराध की आय की कुर्की, जब्ती और धन-शोधन के अभियोजन हेतु केंद्रीय अधिनियम।",
            keyFocusEn = "Section 3 (offence), 19 (arrest grounds), 45 (twin conditions for bail), 50 (statements).",
            keyFocusBn = "ধারা ৩, ১৯ (গ্রেপ্তারের কারণ), ৪৫ (জামিনের দ্বৈত শর্ত), ৫০ (জবানবন্দি)।",
            keyFocusHi = "धारा 3, 19 (गिरफ्तारी के आधार), 45 (जमानत की दोहरी शर्तें) व 50।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Vijay Madanlal Choudhary vs Union of India",
                    court = "Supreme Court of India (3-Judge Bench)",
                    year = "2022",
                    citationNote = "PMLA Constitutional Validity",
                    holdingEn = "Upheld key PMLA provisions including attachment, arrest, and Section 45 twin bail conditions, while clarifying that ECIR is an internal document not equivalent to an FIR.",
                    holdingBn = "সম্পদ বাজেয়াপ্তকরণ, গ্রেপ্তার ও ধারা ৪৫-এর দ্বৈত শর্ত বহাল রেখেছে এবং জানিয়েছে ECIR কোনো FIR নয়।",
                    holdingHi = "कुर्की, गिरफ्तारी और धारा 45 की दोहरी शर्तों को वैध ठहराया और स्पष्ट किया कि ECIR, FIR के समतुल्य नहीं है।",
                ),
            ),
        ),
        // 677. POCSO Act, 2012
        677 to CentralActEnrichment(
            summaryEn = "Child-friendly legislation protecting minors under 18 from sexual assault, sexual harassment, and pornography with Special Courts, mandatory reporting, and strict confidentiality.",
            summaryBn = "১৮ বছরের কম বয়সি শিশুদের যৌন নির্যাতন ও হয়রানি থেকে সুরক্ষার বিশেষ আইন — বিশেষ আদালত, বাধ্যতামূলক রিপোর্টিং ও পরিচয় গোপনীয়তা।",
            summaryHi = "18 वर्ष से कम आयु के बच्चों को यौन अपराधों व उत्पीड़न से सुरक्षा देने हेतु विशेष न्यायालय व गोपनीयता प्रावधानों वाला कानून।",
            keyFocusEn = "Child-friendly testimony, Special Courts, presumption (S.29), identity protection (S.23), mandatory reporting (S.19).",
            keyFocusBn = "শিশুবান্ধব সাক্ষ্যগ্রহণ, বিশেষ আদালত, ধারা ২৯ অনুমান ও পরিচয় সুরক্ষা (ধারা ২৩)।",
            keyFocusHi = "बाल-सुलभ साक्ष्य, विशेष न्यायालय, धारा 29 उपधारणा व पहचान संरक्षण (धारा 23)।",
        ),
        // 681. Protection of Women from Domestic Violence Act, 2005
        681 to CentralActEnrichment(
            summaryEn = "Provides swift civil remedies — protection orders, residence orders, monetary relief, custody orders, and compensation — to women facing domestic violence in a shared household.",
            summaryBn = "পারিবারিক সহিংসতার শিকার নারীদের দ্রুত দেওয়ানি প্রতিকার — সুরক্ষা আদেশ, বাসস্থানের অধিকার, আর্থিক সহায়তা, সন্তানের হেফাজত ও ক্ষতিপূরণ।",
            summaryHi = "घरेलू हिंसा से पीड़ित महिलाओं को संरक्षण आदेश, निवास अधिकार, आर्थिक सहायता, अभिरक्षा व मुआवजा जैसे त्वरित दीवानी उपचार प्रदान करता है।",
            keyFocusEn = "Sections 12 (application), 17 (shared household), 18 (protection), 19 (residence), 20 (monetary relief).",
            keyFocusBn = "ধারা ১২, ১৭ (যৌথ বাসস্থান), ১৮ (সুরক্ষা), ১৯ (বাসস্থান আদেশ), ২০ (আর্থিক সহায়তা)।",
            keyFocusHi = "धारा 12, 17 (साझा गृहस्थी), 18, 19 (निवास आदेश) व 20 (आर्थिक राहत)।",
        ),
        // 716. Real Estate (Regulation and Development) Act, 2016 (RERA)
        716 to CentralActEnrichment(
            summaryEn = "Regulates real estate projects and agents, mandates 70% escrow accounts for buyer funds, timely delivery, transparent carpet area disclosures, and RERA/REAT dispute resolution.",
            summaryBn = "আবাসন প্রকল্প ও এজেন্টদের নিয়ন্ত্রণ করে — ক্রেতার ৭০% অর্থ এসক্রো অ্যাকাউন্টে রাখা, সময়মতো হস্তান্তর, কার্পেট এরিয়া স্বচ্ছতা ও RERA/REAT বিচারব্যবস্থা।",
            summaryHi = "रियल एस्टेट परियोजनाओं व एजेंटों को विनियमित करता है — 70% एस्क्रो खाता, समय पर कब्जा, कारपेट एरिया पारदर्शिता व RERA/REAT निस्तारण।",
            keyFocusEn = "Mandatory registration, interest for delayed possession (S.18), defect liability (5 years), RERA appeal.",
            keyFocusBn = "বাধ্যতামূলক রেজিস্ট্রেশন, বিলম্বে সুদ (ধারা ১৮), ৫ বছরের ত্রুটি দায়বদ্ধতা।",
            keyFocusHi = "अनिवार्य पंजीकरण, विलंब ब्याज (धारा 18), 5 वर्षीय दोष दायित्व व अपील।",
        ),
        // 753. Right to Information Act, 2005
        753 to CentralActEnrichment(
            summaryEn = "Empowers citizens to request information from public authorities within 30 days (48 hours for life/liberty), strengthening accountability via PIOs, First Appeals, and Information Commissions.",
            summaryBn = "নাগরিকদের সরকারি দপ্তর থেকে ৩০ দিনের মধ্যে (জীবন/স্বাধীনতার ক্ষেত্রে ৪৮ ঘণ্টা) তথ্য পাওয়ার অধিকার দেয় — PIO, প্রথম আপিল ও তথ্য কমিশনের মাধ্যমে।",
            summaryHi = "नागरिकों को लोक प्राधिकरणों से 30 दिनों में (जीवन/स्वतंत्रता हेतु 48 घंटे) सूचना प्राप्त करने का अधिकार देता है।",
            keyFocusEn = "Sections 6 (application), 7 (30-day timeline), 8 (exemptions), 19 (appeals), 20 (penalties).",
            keyFocusBn = "ধারা ৬ (আবেদন), ৭ (৩০ দিন), ৮ (ছাড়), ১৯ (আপিল), ২০ (জরিমানা)।",
            keyFocusHi = "धारा 6, 7 (30 दिन), 8 (छूट), 19 (अपील) व 20 (जुर्माना)।",
        ),
        // 770. SC/ST (Prevention of Atrocities) Act, 1989
        770 to CentralActEnrichment(
            summaryEn = "Prevents atrocities and caste-based offences against members of Scheduled Castes and Scheduled Tribes with Special Courts, victim compensation, and anticipatory bail restrictions.",
            summaryBn = "তফসিলি জাতি ও উপজাতিদের বিরুদ্ধে নির্যাতন ও বর্ণভিত্তিক অপরাধ প্রতিরোধে বিশেষ আদালত, ক্ষতিপূরণ ও আগাম জামিনে বিধিনিষেধ আরোপ করে।",
            summaryHi = "अनुसूचित जाति एवं जनजाति के विरुद्ध अत्याचार रोकने हेतु विशेष न्यायालय, पीड़ित मुआवजा व अग्रिम जमानत प्रतिबंध लागू करता है।",
            keyFocusEn = "Section 3 (atrocities), Section 18/18A (anticipatory bail bar), victim rights & Special Courts.",
            keyFocusBn = "ধারা ৩, ধারা ১৮/১৮এ (আগাম জামিন বাধা) ও বিশেষ আদালত।",
            keyFocusHi = "धारा 3, धारा 18/18A (अग्रिम जमानत प्रतिबंध) और विशेष न्यायालय।",
        ),
        // 777. SARFAESI Act, 2002
        777 to CentralActEnrichment(
            summaryEn = "Allows banks and financial institutions to enforce security interests and auction non-performing collateral without court intervention after mandatory Section 13(2) demand notice.",
            summaryBn = "ব্যাংক ও আর্থিক প্রতিষ্ঠানকে ধারা ১৩(২) নোটিশের পর আদালতের হস্তক্ষেপ ছাড়াই বন্ধকী সম্পত্তি দখল ও নিলামের ক্ষমতা দেয়।",
            summaryHi = "बैंकों व वित्तीय संस्थानों को धारा 13(2) नोटिस के बाद न्यायालय के हस्तक्षेप के बिना प्रतिभूति संपत्ति प्रवर्तन व नीलामी की शक्ति देता है।",
            keyFocusEn = "Sections 13(2) (60-day notice), 13(4) (possession), 14 (DM/CMM assistance), 17 (DRT appeal).",
            keyFocusBn = "ধারা ১৩(২) (৬০ দিন নোটিশ), ১৩(৪) (দখল), ১৪ (DM/CMM সহায়তা), ১৭ (DRT আপিল)।",
            keyFocusHi = "धारा 13(2) (60 दिन नोटिस), 13(4), 14 (DM/CMM सहायता) और 17 (DRT अपील)।",
        ),
        // 799. Specific Relief Act, 1963
        799 to CentralActEnrichment(
            summaryEn = "Governs equitable civil remedies: recovery of possession, specific performance of contracts (general rule since 2018 amendment), cancellation of instruments, declaratory decrees, and injunctions.",
            summaryBn = "দখল পুনরুদ্ধার, চুক্তির নির্দিষ্ট কার্যসম্পাদন (২০১৮ সংশোধনীর পর সাধারণ নিয়ম), দলিল বাতিল, ঘোষণামূলক ডিক্রি ও নিষেধাজ্ঞা সংক্রান্ত আইন।",
            summaryHi = "कब्जा पुनर्प्राप्ति, संविदा का विनिर्दिष्ट पालन, विलेख निरस्तीकरण, घोषणात्मक डिक्री और निषेधाज्ञा हेतु विधि।",
            keyFocusEn = "Sections 5–6 (possession), 10–20 (specific performance & substituted performance), 34 (declaration), 36–42 (injunctions).",
            keyFocusBn = "ধারা ৫–৬ (দখল), ১০–২০ (নির্দিষ্ট কার্যসম্পাদন), ৩৪ (ঘোষণামূলক), ৩৬–৪২ (নিষেধাজ্ঞা)।",
            keyFocusHi = "धारा 5–6, 10–20 (विनिर्दिष्ट पालन), 34 (घोषणा) व 36–42 (निषेधाज्ञा)।",
        ),
        // 846. Transfer of Property Act, 1882
        846 to CentralActEnrichment(
            summaryEn = "Core law governing transfer of immovable property inter vivos — sale, mortgage, lease, exchange, gift, actionable claims, lis pendens, and part performance.",
            summaryBn = "স্থাবর সম্পত্তি হস্তান্তরের মূল আইন — বিক্রয়, বন্ধক, ইজারা, বিনিময়, দান, lis pendens এবং আংশিক কার্যসম্পাদন (S.53A)।",
            keyFocusEn = "Section 52 (lis pendens), 53A (part performance), 54 (sale), 58 (mortgage), 105 (lease), 122 (gift).",
            keyFocusBn = "ধারা ৫২ (lis pendens), ৫৩এ, ৫৪ (বিক্রয়), ৫৮ (বন্ধক), ১০৫ (ইজারা), ১২২ (দান)।",
            keyFocusHi = "धारा 52, 53A, 54 (विक्रय), 58 (बंधक), 105 (पट्टा) व 122 (दान)।",
            summaryHi = "अचल संपत्ति के अंतरण — विक्रय, बंधक, पट्टा, विनिमय, दान, वाद-लंबित सिद्धांत और भागिक पालन (धारा 53A) का मूल कानून।",
        ),
        // 867. Unlawful Activities (Prevention) Act, 1967 (UAPA)
        867 to CentralActEnrichment(
            summaryEn = "India's primary anti-terrorism and anti-secession statute providing designation of unlawful associations/terrorist organisations, attachment powers, and strict bail rules.",
            summaryBn = "ভারতের প্রধান সন্ত্রাসবাদ ও বিচ্ছিন্নতাবাদ বিরোধী আইন — বেআইনি সংগঠন ঘোষণা, সম্পদ বাজেয়াপ্তকরণ ও কঠোর জামিনের বিধান।",
            summaryHi = "भारत का मुख्य आतंकवाद निरोधी अधिनियम — गैर-कानूनी संगठनों की घोषणा, संपत्ति जब्ती व सख्त जमानत प्रावधान।",
            keyFocusEn = "Sections 15–18 (terrorist acts), 43D(5) (bail restriction), 45 (prosecution sanction).",
            keyFocusBn = "ধারা ১৫–১৮, ৪৩ডি(৫) (জামিন বিধিনিষেধ), ৪৫ (অনুমোদন)।",
            keyFocusHi = "धारा 15–18, 43D(5) (जमानत प्रतिबंध) और 45 (अभियोजन स्वीकृति)।",
            judgments = listOf(
                CentralActJudgment(
                    caseName = "Union of India vs K.A. Najeeb",
                    court = "Supreme Court of India (3-Judge Bench)",
                    year = "2021",
                    citationNote = "Long Incarceration & Article 21 Bail",
                    holdingEn = "Held that statutory bail restrictions under Section 43D(5) do not oust constitutional courts' power to grant bail where prolonged incarceration violates the right to speedy trial under Article 21.",
                    holdingBn = "দীর্ঘ কারাবাসের ফলে অনুচ্ছেদ ২১-এর দ্রুত বিচারের অধিকার লঙ্ঘিত হলে ধারা ৪৩ডি(৫)-এর বাধা সত্ত্বেও সাংবিধানিক আদালত জামিন দিতে পারে।",
                    holdingHi = "दीर्घ कारावास से अनुच्छेद 21 के त्वरित सुनवाई अधिकार के उल्लंघन पर संवैधानिक न्यायालय धारा 43D(5) के बावजूद जमानत दे सकते हैं।",
                ),
            ),
        ),
    )
}
