package com.example.domain.library

/**
 * Additional Advocate Helping Books #11–#30 (Criminal, BNS/BNSS/BSA, Civil & Property Practice)
 * in rich Bengali (bn) & English (en), plus concise Hindi (hi) summaries.
 */
object LawBooksExtraPart1 {

    val chapters: List<LawBookChapter> = listOf(
        LawBookChapter(
            id = "book_11_fir_zero_fir",
            bookTitle = LocalizedText(
                en = "FIR, Zero FIR & Preliminary Enquiry (BNSS 173)",
                bn = "FIR, জিরো FIR ও প্রাথমিক তদন্ত গাইড (BNSS ১৭৩)",
                hi = "FIR, जीरो FIR एवं प्रारंभिक जांच (BNSS 173)",
            ),
            category = "Criminal / BNSS",
            statute = "BNSS 2023 Sec. 173 & 175(3)",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Mandatory FIR for cognizable offences • Zero FIR anywhere • Preliminary enquiry (3–7 yrs) within 14 days • e-FIR signed in 3 days.",
                bn = "আমলযোগ্য অপরাধে FIR বাধ্যতামূলক • যেকোনো থানায় জিরো FIR • ১৪ দিনের প্রাথমিক তদন্ত • ই-FIR ৩ দিনে স্বাক্ষর।",
                hi = "संज्ञेय अपराध में FIR अनिवार्य • कहीं भी जीरो FIR • 14 दिन में प्रारंभिक जांच • ई-FIR 3 दिन में हस्ताक्षर।",
            ),
            body = LocalizedText(
                en = "Under Section 173 BNSS (replacing CrPC 154), police must register an FIR whenever information discloses a cognizable offence, irrespective of jurisdiction (Zero FIR). For offences punishable between 3 and 7 years, the officer may conduct a preliminary enquiry with DSP approval within 14 days to ascertain a prima facie case. Electronic complaints (e-FIR) must be signed within 3 days to be formally recorded. If police refuse registration, apply to the SP under Sec. 173(4) and then seek Magistrate direction under Sec. 175(3) BNSS supported by affidavit.",
                bn = "BNSS ধারা ১৭৩ (পূর্বের CrPC ১৫৪) অনুযায়ী আমলযোগ্য অপরাধের খবর পেলে এলাকার সীমা নির্বিশেষে পুলিশ FIR বা জিরো FIR করতে বাধ্য। ৩ থেকে ৭ বছর সাজার ক্ষেত্রে DSP-এর অনুমতিতে ১৪ দিনের প্রাথমিক তদন্ত করা যায়। অনলাইনে করা ই-FIR ৩ দিনের মধ্যে স্বাক্ষর করতে হয়। থানা FIR না নিলে প্রথমে ধারা ১৭৩(৪)-এ SP-র নিকট আবেদন ও পরে হলফনামাসহ ধারা ১৭৫(৩)-এ ম্যাজিস্ট্রেটের নির্দেশ প্রার্থনা করুন।",
                hi = "BNSS धारा 173 के तहत क्षेत्राधिकार बिना जीरो FIR दर्ज करनी होगी। 3–7 वर्ष सजा वाले मामलों में DSP अनुमति से 14 दिन की प्रारंभिक जांच संभव है। अस्वीकृति पर धारा 173(4) में SP एवं धारा 175(3) में मजिस्ट्रेट से आवेदन करें।",
            ),
            citations = listOf("Lalita Kumari v. Govt. of UP (2014) 2 SCC 1"),
        ),
        LawBookChapter(
            id = "book_12_arrest_rights",
            bookTitle = LocalizedText(
                en = "Arrest Rights, Notice of Appearance & DK Basu Guide",
                bn = "গ্রেপ্তারের অধিকার, নোটিশ ও DK Basu নির্দেশিকা",
                hi = "गिरफ्तारी अधिकार, नोटिस एवं DK Basu निर्देश",
            ),
            category = "Criminal / BNSS",
            statute = "BNSS Sec. 35, 47, 48 • Art. 22",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Sec. 35(3) notice for ≤7 yr offences • Written grounds of arrest • Inform relative immediately • Produce before Magistrate within 24 hrs.",
                bn = "৭ বছর বা কম সাজায় ধারা ৩৫(৩) নোটিশ বাধ্যতামূলক • গ্রেপ্তারের লিখিত কারণ • আত্মীয়কে খবর • ২৪ ঘণ্টায় আদালতে হাজির।",
                hi = "≤7 वर्ष अपराध में धारा 35(3) नोटिस • लिखित कारण • परिजन को सूचना • 24 घंटे में मजिस्ट्रेट समक्ष पेशी।",
            ),
            body = LocalizedText(
                en = "Every defence advocate must audit arrest memos against BNSS Sections 35, 36, 47, and 48: (1) Mandatory notice of appearance (Sec. 35(3) BNSS / Arnesh Kumar rule) for offences punishable up to 7 years unless arrest is strictly necessary and recorded in writing. (2) Arrest memo must bear exact date/time (dd/mm/yyyy), name of arresting officer, and signature of family member/respectable witness. (3) Grounds of arrest must be communicated in writing. (4) Medical examination every 48 hrs in custody. (5) Production before Magistrate strictly within 24 hours excluding journey time (Art. 22(2)).",
                bn = "গ্রেপ্তার সংক্রান্ত প্রতিটি মামলায় আইনজীবীর চেকলিস্ট: (১) ৭ বছর বা কম সাজার অপরাধে কারণ না লিখে গ্রেপ্তার করা যাবে না — ধারা ৩৫(৩) নোটিশ দিতে হবে (Arnesh Kumar নীতি)। (২) অ্যারেস্ট মেমোতে সঠিক তারিখ (dd/mm/yyyy), সময় ও সাক্ষীর স্বাক্ষর থাকতে হবে। (৩) গ্রেপ্তারের লিখিত কারণ জানাতে হবে। (৪) প্রতি ৪৮ ঘণ্টায় মেডিকেল পরীক্ষা। (৫) ২৪ ঘণ্টার মধ্যে ম্যাজিস্ট্রেটের সামনে হাজির বাধ্যতামূলক।",
                hi = "7 वर्ष तक सजा वाले अपराधों में धारा 35(3) नोटिस अनिवार्य है (Arnesh Kumar सिद्धांत)। गिरफ्तारी मेमो, लिखित कारण, परिजन सूचना एवं 24 घंटे में पेशी जांचें।",
            ),
            citations = listOf("D.K. Basu v. State of West Bengal (1997) 1 SCC 416", "Arnesh Kumar v. State of Bihar (2014) 8 SCC 273"),
        ),
        LawBookChapter(
            id = "book_13_bail_playbook",
            bookTitle = LocalizedText(
                en = "Bail & Anticipatory Bail Playbook (BNSS 480–483)",
                bn = "জামিন ও আগাম জামিন কৌশল গাইড (BNSS ৪৮০–৪৮৩)",
                hi = "ज़मानत एवं अग्रिम ज़मानत गाइड (BNSS 480–483)",
            ),
            category = "Criminal / BNSS",
            statute = "BNSS Sec. 478, 480, 482, 483, 479",
            readMinutes = 6,
            keyPoints = LocalizedText(
                en = "Bail is the rule, jail is the exception • Check triple test (flight, tampering, influencing) • First-time offender 1/3rd rule (BNSS 479).",
                bn = "জামিনই নিয়ম, কারাগার ব্যতিক্রম • পালানোর ঝুঁকি, প্রমাণ নষ্ট ও প্রভাব যাচাই • প্রথমবার অপরাধীর ১/৩ মেয়াদ নিয়ম (BNSS ৪৭৯)।",
                hi = "ज़मानत नियम है, जेल अपवाद • ट्रिपल टेस्ट जांचें • पहली बार अपराधी 1/3 अवधि नियम (BNSS 479)।",
            ),
            body = LocalizedText(
                en = "Structure every bail argument around: (1) Nature & gravity of accusation vs. actual role ascribed. (2) Period of custody undergone & stage of investigation (chargesheet filed?). (3) Triple Test: zero flight risk, no tampering with evidence, no influencing witnesses. (4) Parity with similarly placed co-accused already granted bail. (5) Special protections: woman, sick, infirm, or under 16 (proviso to BNSS 480). (6) Under BNSS 479, first-time undertrials completing 1/3rd of maximum sentence (1/2 for others) qualify for statutory bail release (excluding life/death offences).",
                bn = "জামিনের যুক্তি সাজানোর মূল স্তম্ভ: (১) অভিযোগের গুরুত্ব ও আসামির প্রকৃত ভূমিকা। (২) কারাবাসের মেয়াদ ও তদন্তের বর্তমান ধাপ (চার্জশিট হয়েছে কি না)। (৩) ট্রিপল টেস্ট: পালানোর ভয় নেই, প্রমাণ নষ্ট হবে না, সাক্ষী প্রভাবিত হবে না। (৪) সমপর্যায়ের সহ-আসামি জামিন পেলে সমতা (Parity)। (৫) BNSS ধারা ৪৭৯ অনুযায়ী প্রথমবারের বিচারাধীন বন্দি সর্বোচ্চ সাজার ১/৩ অংশ ভোগ করলে জামিনযোগ্য হন।",
                hi = "ज़मानत तर्क: भूमिका की गंभीरता, कारावास अवधि, ट्रिपल टेस्ट, समानता (Parity), एवं BNSS धारा 479 के तहत 1/3 अवधि पूर्ण होने पर राहत।",
            ),
            citations = listOf("Satender Kumar Antil v. CBI (2022) 10 SCC 51", "Sushila Aggarwal v. State (2020) 5 SCC 1"),
        ),
        LawBookChapter(
            id = "book_14_chargesheet_discharge",
            bookTitle = LocalizedText(
                en = "Chargesheet, Supply of Copies & Discharge (BNSS 230/250)",
                bn = "চার্জশিট, কপি সরবরাহ ও অব্যাহতি (Discharge) গাইড",
                hi = "चार्जशीट, प्रतियां एवं आरोपमुक्ति (BNSS 230/250)",
            ),
            category = "Criminal / BNSS",
            statute = "BNSS Sec. 193, 230, 250, 262",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Chargesheet within 60/90 days • Free copies in 14 days (BNSS 230) • Discharge petition within 60 days from committal/supply.",
                bn = "৬০/৯০ দিনে চার্জশিট • ১৪ দিনে বিনামূল্যে নথির কপি (BNSS ২৩০) • ৬০ দিনের মধ্যে অব্যাহতি আবেদন।",
                hi = "60/90 दिन में चार्जशीट • 14 दिन में निःशुल्क प्रतियां • 60 दिन में आरोपमुक्ति आवेदन।",
            ),
            body = LocalizedText(
                en = "Once the final report under Sec. 193 BNSS is filed, immediately verify: (1) Whether forensic/electronic reports are complete or further investigation is reserved under Sec. 193(9). (2) Claim complete copies of FIR, statements, seizure list, medical reports, and electronic records within 14 days under Sec. 230 BNSS. (3) Before framing of charge, file Discharge Application (Sec. 250 for Sessions within 60 days; Sec. 262 for Magistrate warrant cases). Argue absence of 'grave suspicion' — mere suspicion cannot force a full trial.",
                bn = "ধারা ১৯৩ BNSS-এ চার্জশিট জমা পড়ার পর করণীয়: (১) ফরেনসিক ও ডিজিটাল রিপোর্ট সম্পূর্ণ কি না দেখুন। (২) ধারা ২৩০ BNSS অনুযায়ী ১৪ দিনের মধ্যে FIR, জবানবন্দি, জব্দ তালিকা ও মেডিকেল রিপোর্টের বিনামূল্যে কপি গ্রহণ করুন। (৩) চার্জ গঠনের পূর্বে দায়রা মামলায় ৬০ দিনের মধ্যে ধারা ২৫০ এবং ম্যাজিস্ট্রেট মামলায় ধারা ২৬২-তে অব্যাহতি (Discharge) আবেদন করুন।",
                hi = "धारा 230 के तहत समस्त दस्तावेजों की प्रतियां लें एवं आरोप तय होने से पूर्व धारा 250/262 में आरोपमुक्ति आवेदन प्रस्तुत करें।",
            ),
            citations = listOf("Union of India v. Prafulla Kumar Samal (1979) 3 SCC 4"),
        ),
        LawBookChapter(
            id = "book_15_electronic_evidence_bsa63",
            bookTitle = LocalizedText(
                en = "Electronic & Digital Evidence Guide (BSA Sec. 63)",
                bn = "ইলেকট্রনিক ও ডিজিটাল সাক্ষ্য সনদ গাইড (BSA ধারা ৬৩)",
                hi = "इलेक्ट्रॉनिक एवं डिजिटल साक्ष्य (BSA धारा 63)",
            ),
            category = "Evidence / BSA",
            statute = "BSA 2023 Sec. 61–63 (IEA 65B)",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Hash value mandatory • Both device owner (Part A) & expert (Part B) certification • Covers WhatsApp, CCTV, CDR, email & servers.",
                bn = "হ্যাশ ভ্যালু বাধ্যতামূলক • ডিভাইস মালিক (পার্ট A) ও বিশেষজ্ঞ (পার্ট B) সনদ • WhatsApp, CCTV, CDR ও ইমেইলে প্রযোজ্য।",
                hi = "हैश वैल्यू अनिवार्य • भाग A (स्वामी) व भाग B (विशेषज्ञ) प्रमाणपत्र • WhatsApp, CCTV, CDR पर लागू।",
            ),
            body = LocalizedText(
                en = "Section 63 BSA replaces Section 65B of the Indian Evidence Act with stricter authenticity requirements. Any secondary electronic record — WhatsApp chats, call recordings, CCTV clips, PDFs, emails, bank CSV logs — is inadmissible unless accompanied by the Schedule Certificate signed by (Part A) the person in lawful control of the device AND (Part B) an expert certifying the cryptographic hash value (SHA-256 / MD5). Always preserve original devices and verify timestamp integrity.",
                bn = "BSA ধারা ৬৩ পূর্বের ৬৫B ধারার আধুনিক সংস্করণ। WhatsApp চ্যাট, কল রেকর্ডিং, CCTV ফুটেজ, ইমেইল বা ডিজিটাল প্রিন্টআউট আদালতে গ্রহণযোগ্য করতে হলে নির্দিষ্ট ফরম্যাটে সনদ বাধ্যতামূলক — পার্ট A-তে ডিভাইসের দায়িত্বে থাকা ব্যক্তির স্বাক্ষর এবং পার্ট B-তে হ্যাশ ভ্যালু (SHA-256) প্রত্যয়নকারী বিশেষজ্ঞের স্বাক্ষর থাকতে হবে।",
                hi = "BSA धारा 63 के तहत डिजिटल साक्ष्य (WhatsApp, CCTV, कॉल रिकॉर्ड) के साथ हैश मान सहित दो-भागीय प्रमाणपत्र अनिवार्य है।",
            ),
            citations = listOf("Arjun Panditrao Khotkar v. Kailash Kushanrao Gorantyal (2020) 7 SCC 1"),
        ),
        LawBookChapter(
            id = "book_16_confession_dying_decl",
            bookTitle = LocalizedText(
                en = "Confessions, Discovery (BSA 23) & Dying Declarations",
                bn = "স্বীকারোক্তি, উদ্ধার বিবৃতি ও মৃত্যুকালীন জবানবন্দি (BSA)",
                hi = "संस्वीकृति, बरामदगी एवं मृत्युकालिक कथन (BSA)",
            ),
            category = "Evidence / BSA",
            statute = "BSA 2023 Sec. 22–26",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Police confession inadmissible (BSA 23(1)) • Only discovered physical fact is admissible (23(2) proviso) • Dying declaration needs fitness & reliability.",
                bn = "পুলিশের কাছে স্বীকারোক্তি অগ্রহণযোগ্য • কেবল উদ্ধারকৃত তথ্য প্রযোজ্য • মৃত্যুকালীন জবানবন্দিতে মানসিক সক্ষমতা যাচাই জরুরি।",
                hi = "पुलिस संस्वीकृति अग्राह्य • केवल बरामदगी तथ्य ग्राह्य • मृत्युकालिक कथन में स्वस्थ चित्तता आवश्यक।",
            ),
            body = LocalizedText(
                en = "Key cross-examination weapons in criminal trials: (1) Confessions before a police officer (BSA Sec. 23(1), old IEA 25) or while in police custody (old IEA 26) are completely barred unless recorded before a Magistrate under BNSS Sec. 183. (2) Under the discovery proviso (old IEA 27), ONLY the exact words distinctly leading to discovery of a concealed physical fact are admissible — never the entire incriminating story. (3) For Dying Declarations (BSA Sec. 26(a), old IEA 32(1)), probe mental fitness certificate from the treating doctor, inconsistencies across multiple statements, and possibility of tutoring.",
                bn = "ফৌজদারি বিচারে জেরার শক্তিশালী অস্ত্র: (১) পুলিশের সামনে করা স্বীকারোক্তি (BSA ধারা ২৩(১)) আদালতে গ্রহণযোগ্য নয় — কেবল ম্যাজিস্ট্রেটের কাছে ধারা ১৮৩ BNSS-এ রেকর্ডকৃত জবানবন্দি বৈধ। (২) হেফাজতে দেওয়া তথ্যের কেবল সেই অংশই গ্রহণযোগ্য যা থেকে সরাসরি কোনো বস্তু উদ্ধার হয়েছে (পূর্বের ২৭ ধারা)। (৩) মৃত্যুকালীন জবানবন্দির ক্ষেত্রে রোগীর মানসিক সক্ষমতার ডাক্তারি সনদ ও বক্তব্যের অসঙ্গতি জেরায় তুলে ধরুন।",
                hi = "पुलिस के समक्ष संस्वीकृति अग्राह्य है। केवल वस्तु बरामदगी तक सीमित भाग ग्राह्य है। मृत्युकालिक कथन में चिकित्सकीय फिटनेस जांचें।",
            ),
            citations = listOf("Pulukuri Kottaya v. King Emperor (1947) PC 67", "Laxman v. State of Maharashtra (2002) 6 SCC 710"),
        ),
        LawBookChapter(
            id = "book_17_cross_exam_criminal",
            bookTitle = LocalizedText(
                en = "Criminal Trial — Chief & Cross-Examination Art",
                bn = "ফৌজদারি বিচারে সাক্ষ্য ও জেরা করার শিল্প",
                hi = "आपराधिक विचारण में मुख्य परीक्षा एवं जिरह कला",
            ),
            category = "Evidence / BSA",
            statute = "BSA Sec. 142–168 • BNSS 351",
            readMinutes = 6,
            keyPoints = LocalizedText(
                en = "Prove omissions & contradictions (BSA 148) • Confront IO separately • Don't over-cross hostile/weak witnesses • Prepare Sec. 351 BNSS reply.",
                bn = "বক্তব্যের অসঙ্গতি ও বাদ পড়া তথ্য (Contradiction/Omission) চিহ্নিত করুন • তদন্তকারী কর্মকর্তাকে আলাদাভাবে প্রশ্ন করুন।",
                hi = "विरोधाभास व चूक (BSA 148) सिद्ध करें • जांच अधिकारी से सटीक जिरह करें • धारा 351 BNSS तैयार रखें।",
            ),
            body = LocalizedText(
                en = "Practical trial sequence for criminal advocates: (1) Compare deposition line-by-line against FIR and BNSS Sec. 180 (CrPC 161) police statement. (2) Mark material omissions/contradictions to the witness first (BSA Sec. 148), then put the exact contradiction to the Investigating Officer (IO) during his cross-examination. (3) Test site map, lighting, distance, delay in FIR, independent public witnesses, and chain of custody of forensic samples. (4) Put definite defence suggestions — failure to suggest may weaken your defence argument at final stage.",
                bn = "ফৌজদারি ট্রায়ালে সফল জেরার নিয়ম: (১) আদালতের সাক্ষ্যকে FIR ও পুলিশের কাছে দেওয়া বিবৃতির (BNSS ১৮০) সাথে লাইন ধরে মেলান। (২) অসঙ্গতি ও বাদ পড়া তথ্য প্রথমে সাক্ষীকে ধরে পরে তদন্তকারী কর্মকর্তাকে (IO) জেরায় নিশ্চিত করুন। (৩) ঘটনাস্থলের আলো, দূরত্ব, FIR বিলম্ব ও নিরপেক্ষ সাক্ষীর অনুপস্থিতি তুলে ধরুন। (৪) শেষে আপনার মূল ডিফেন্স সাজেশন অবশ্যই রেকর্ডে আনুন।",
                hi = "गवाह के बयान की FIR व धारा 180 बयान से तुलना करें, विरोधाभास IO से प्रमाणित कराएं तथा बचाव सुझाव अवश्य दर्ज करें।",
            ),
        ),
        LawBookChapter(
            id = "book_18_quashing_bnss528",
            bookTitle = LocalizedText(
                en = "Quashing of FIR & Inherent Powers (BNSS 528)",
                bn = "FIR বাতিল ও হাইকোর্টের অন্তর্নিহিত ক্ষমতা (BNSS ৫২৮)",
                hi = "FIR निरस्तीकरण एवं अंतर्निहित शक्तियां (BNSS 528)",
            ),
            category = "Criminal / BNSS",
            statute = "BNSS Sec. 528 (CrPC 482)",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Bhajan Lal 7 grounds • Civil dispute given criminal colour • Compromise quashing for non-heinous offences • Interim 'no coercive step'.",
                bn = "ভজন লাল মামলার ৭টি ভিত্তি • দেওয়ানি বিরোধকে ফৌজদারি রূপ • আপসযোগ্য/ব্যক্তিগত বিরোধ বাতিল • অন্তর্বর্তী সুরক্ষা।",
                hi = "भजनलाल के 7 आधार • दीवानी विवाद का आपराधिक रूप • समझौते पर निरस्तीकरण • अंतरिम सुरक्षा।",
            ),
            body = LocalizedText(
                en = "Apply Bhajan Lal (1992) categories when moving High Court under Sec. 528 BNSS: (1) Allegations taken at face value disclose no offence. (2) Purely civil/commercial breach cloaked as cheating (BNS 318). (3) Statutory bar (e.g., lack of sanction or private complaint mandate). (4) Manifest mala fide / vendetta proceedings. (5) Private disputes settled amicably (matrimonial, cheque, property) — file joint compromise affidavit citing Gian Singh (2012). Avoid asking the High Court to conduct a mini-trial over disputed facts.",
                bn = "BNSS ধারা ৫২৮ (পূর্বের ৪৮২ CrPC) এর অধীনে FIR বাতিলের মূল ভিত্তি: (১) অভিযোগ সত্য ধরলেও কোনো অপরাধ প্রমাণিত হয় না। (২) দেওয়ানি বা ব্যবসায়িক বিরোধকে প্রতারণার মামলা বানানো হয়েছে। (৩) আইনি অনুমোদন বা প্রক্রিয়ার অভাব। (৪) প্রতিহিংসামূলক মামলা। (৫) পারিবারিক বা ব্যক্তিগত বিরোধ আপস হলে যৌথ হলফনামায় বাতিল আবেদন করুন।",
                hi = "भजनलाल निर्णय के आधार पर जहां अपराध न बने, दीवानी विवाद हो या पक्षकारों में समझौता हो, धारा 528 BNSS में FIR निरस्त कराई जा सकती है।",
            ),
            citations = listOf("State of Haryana v. Bhajan Lal 1992 Supp (1) SCC 335", "Gian Singh v. State of Punjab (2012) 10 SCC 303"),
        ),
        LawBookChapter(
            id = "book_19_crim_appeal_revision",
            bookTitle = LocalizedText(
                en = "Criminal Appeals, Suspension of Sentence & Revision",
                bn = "ফৌজদারি আপিল, সাজা স্থগিত ও রিভিশন গাইড",
                hi = "आपराधिक अपील, दंड निलंबन एवं पुनरीक्षण",
            ),
            category = "Criminal / BNSS",
            statute = "BNSS Sec. 413–442",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Appeal against conviction (BNSS 415) • Victim appeal right (413 proviso) • Suspension & bail pending appeal (430) • Limitation 30–60 days.",
                bn = "সাজার বিরুদ্ধে আপিল (BNSS ৪১৫) • ভুক্তভোগীর আপিল অধিকার • আপিল চলাকালীন সাজা স্থগিত ও জামিন (৪৩০)।",
                hi = "दोषसिद्धि अपील (415) • पीड़ित अपील अधिकार • दंड निलंबन व ज़मानत (430) • अवधि 30–60 दिन।",
            ),
            body = LocalizedText(
                en = "Post-judgment criminal remedies: (1) Appeal against conviction lies to Sessions Court (Magistrate orders) or High Court (Sessions orders / ≥7 yrs) under BNSS Sec. 415. (2) Move Suspension of Sentence + Bail under Sec. 430 BNSS highlighting fixed short sentence or strong arguable points. (3) Victim holds independent right to appeal acquittal under proviso to Sec. 413 BNSS without leave! (4) Against interlocutory-barring/final procedural illegality where no appeal lies, file Criminal Revision under Sec. 438/442 BNSS within 90 days.",
                bn = "রায়ের পর ফৌজদারি প্রতিকার: (১) ম্যাজিস্ট্রেটের সাজার বিরুদ্ধে দায়রা আদালতে এবং দায়রা আদালতের সাজার বিরুদ্ধে হাইকোর্টে আপিল (BNSS ৪১৫)। (২) আপিল নিষ্পত্তি না হওয়া পর্যন্ত ধারা ৪৩০-এ সাজা স্থগিত ও জামিন চান। (৩) ভুক্তভোগী ধারা ৪১৩ অনুযায়ী খালাসের বিরুদ্ধে সরাসরি আপিল করতে পারেন। (৪) আপিল না থাকলে ৯০ দিনের মধ্যে রিভিশন (৪৩৮/৪৪২) দায়ের করুন।",
                hi = "दोषसिद्धि पर धारा 415 में अपील व धारा 430 में सजा निलंबन मांगें। अपील न होने पर 90 दिन में धारा 438/442 में पुनरीक्षण करें।",
            ),
        ),
        LawBookChapter(
            id = "book_20_cyber_crime_it_act",
            bookTitle = LocalizedText(
                en = "Cyber Crime, UPI Fraud & IT Act 2000 Litigation",
                bn = "সাইবার অপরাধ, UPI জালিয়াতি ও IT Act ২০০০ গাইড",
                hi = "साइबर अपराध, UPI धोखाधड़ी एवं IT अधिनियम",
            ),
            category = "Cyber & Tech",
            statute = "IT Act 2000 Sec. 43, 66C, 66D, 67 • BNS 318",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Call 1930 immediately • Report at cybercrime.gov.in • Bank freeze lien release via BNSS 497/106 • Preserve screenshots with BSA 63 cert.",
                bn = "তাৎক্ষণিক ১৯৩০ হেল্পলাইন • cybercrime.gov.in অভিযোগ • ফ্রিজ ব্যাংক হিসাব মুক্তিতে BNSS ৪৯৭/১০৬ আবেদন।",
                hi = "तत्काल 1930 पर कॉल करें • cybercrime.gov.in शिकायत • खाता अनफ्रीज हेतु BNSS 497/106 आवेदन।",
            ),
            body = LocalizedText(
                en = "Step-by-step action for online financial fraud & account freezes: (1) Victims must call 1930 within the golden hour and file on cybercrime.gov.in to place debit holds across UPI/bank hops. (2) Preserve SMS, UTR numbers, URLs, emails, and transaction PDFs with a Sec. 63 BSA certificate. (3) For innocent traders/citizens whose entire bank account is frozen by another state's Cyber Cell, petition the jurisdictional Magistrate under BNSS Sec. 106/497 (or High Court Art. 226) asking to limit the freeze strictly to the disputed transaction amount only (lien marking).",
                bn = "অনলাইন জালিয়াতি ও ব্যাংক ফ্রিজের সমাধান: (১) প্রতারিত হলে দ্রুত ১৯৩০ নম্বরে কল ও cybercrime.gov.in-এ অভিযোগ করুন। (২) UTR, স্ক্রিনশট ও ইমেইল BSA ৬৩ সনদসহ সংরক্ষণ করুন। (৩) নিরীহ কোনো ব্যবসায়ীর পুরো ব্যাংক অ্যাকাউন্ট ফ্রিজ হলে আদালতের কাছে কেবল বিরোধপূর্ণ টাকার অংশ লিয়েন রেখে বাকি হিসাব খুলে দেওয়ার আবেদন করুন।",
                hi = "साइबर धोखाधड़ी पर 1930 में तत्काल शिकायत करें। यदि निर्दोष खाता फ्रीज हो तो केवल विवादित राशि पर लियन रख अनफ्रीज करने का आदेश मांगें।",
            ),
        ),
        LawBookChapter(
            id = "book_21_plaint_o7r11",
            bookTitle = LocalizedText(
                en = "Plaint Drafting & Order VII Rule 11 Rejection Guide",
                bn = "আরজি (Plaint) রচনা ও অর্ডার ৭ রুল ১১ খারিজ গাইড",
                hi = "वादपत्र प्रारूपण एवं आदेश 7 नियम 11 गाइड",
            ),
            category = "Civil Law",
            statute = "CPC Order VI, Order VII R.1–11",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Plead facts, not evidence • Court sees ONLY plaint averments on O.7 R.11 • 6 rejection grounds (no cause, under-valued, barred by law).",
                bn = "আরজিতে কেবল মূল তথ্য লিখুন • Order 7 Rule 11-এ আদালত কেবল আরজিই দেখেন, বিবাদীর জবাব নয়।",
                hi = "अभिवचन में केवल तथ्य लिखें • आदेश 7 नियम 11 में केवल वादपत्र देखा जाता है, लिखित कथन नहीं।",
            ),
            body = LocalizedText(
                en = "Drafting checklist to make a plaint rejection-proof: (1) Clearly establish jurisdiction (territorial + pecuniary), valuation, and exact court fee paid. (2) State the exact date (dd/mm/yyyy) when cause of action first arose and how the suit is within limitation. (3) Include a clear Prayer with consequential reliefs (avoid bare declaration barred under Sec. 34 SRA). (4) When defending against Order VII Rule 11, remind the Court that defence pleas in Written Statement are wholly irrelevant at that stage — only plaint + annexed documents matter.",
                bn = "আরজিকে ত্রুটিমুক্ত করার নিয়ম: (১) আদালতের এলাকা, আর্থিক এক্তিয়ার ও কোর্ট ফি স্পষ্টভাবে উল্লেখ করুন। (২) মামলার কারণ প্রথম কবে উৎপত্তি হলো (dd/mm/yyyy) এবং কেন তা তামাদি নয় তা লিখুন। (৩) ঘোষণার সাথে আনুষঙ্গিক প্রতিকার চাইতে ভুলবেন না (ধারা ৩৪ SRA)। (৪) Order 7 Rule 11 মোকাবিলায় বলুন যে বিবাদীর জবাব এ পর্যায়ে বিবেচ্য নয়।",
                hi = "वादपत्र में क्षेत्राधिकार, मूल्यांकन, वाद-कारण तिथि (dd/mm/yyyy) व अनुवर्ती राहत स्पष्ट लिखें। आदेश 7 नियम 11 में केवल वादपत्र पठनीय है।",
            ),
            citations = listOf("Dahiben v. Arvindbhai Kalyanji Bhanusali (2020) 7 SCC 366"),
        ),
        LawBookChapter(
            id = "book_22_injunction_o39",
            bookTitle = LocalizedText(
                en = "Temporary & Mandatory Injunction Handbook (O. XXXIX)",
                bn = "অন্তর্বর্তী ও বাধ্যতামূলক নিষেধাজ্ঞা হ্যান্ডবুক",
                hi = "अस्थायी एवं आदेशात्मक निषेधाज्ञा हैंडबुक",
            ),
            category = "Civil Law",
            statute = "CPC Order XXXIX R.1–5 • SRA 38–39",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "3 Golden Tests: Prima Facie Case • Balance of Convenience • Irreparable Injury • File affidavit + photographs + tax/deed proof.",
                bn = "৩টি সোনালি পরীক্ষা: প্রাথমিক মামলা • সুবিধার ভারসাম্য • অপূরণীয় ক্ষতি • ছবি, খাজনা ও দলিল সংযুক্ত করুন।",
                hi = "3 कसौटियां: प्रथम दृष्टया मामला • सुविधा संतुलन • अपूरणीय क्षति • साक्ष्य संलग्न करें।",
            ),
            body = LocalizedText(
                en = "To win an urgent injunction (status quo or restraining third-party creation of rights): (1) Establish Prima Facie Title/Possession through registered deed, tax receipts, electricity bill, and dated photographs. (2) Prove Balance of Convenience favours maintaining existing possession. (3) Show Irreparable Injury that monetary damages cannot compensate. For Ex-Parte ad-interim orders (Rule 3), comply strictly with same-day dispatch of plaint copy/affidavit to opposite party by registered post, otherwise the injunction may be vacated immediately.",
                bn = "জরুরি নিষেধাজ্ঞা পেতে হলে তিনটি বিষয় প্রমাণ করুন: প্রাথমিক স্বত্ব/দখল, সুবিধার ভারসাম্য ও অপূরণীয় ক্ষতি। একতরফা অন্তর্বর্তী আদেশ (Rule 3) পেলে সেদিনই বিবাদীকে আরজি ও হলফনামার কপি রেজিস্ট্রি ডাকে পাঠিয়ে কমপ্লায়েন্স রিপোর্ট জমা দিতে ভুলবেন না।",
                hi = "एकपक्षीय अंतरिम आदेश (नियम 3) मिलने पर उसी दिन प्रतिवादी को नोटिस व प्रति भेजकर अनुपालन दाखिल करें।",
            ),
            citations = listOf("Gujarat Bottling Co. v. Coca Cola (1995) 5 SCC 545"),
        ),
        LawBookChapter(
            id = "book_23_specific_relief",
            bookTitle = LocalizedText(
                en = "Specific Relief Act 1963 (2018 Amendment Guide)",
                bn = "নির্দিষ্ট প্রতিকার আইন ১৯৬৩ (২০১৮ সংশোধনী গাইড)",
                hi = "विशिष्ट अनुतोष अधिनियम 1963 (2018 संशोधन)",
            ),
            category = "Civil Law",
            statute = "SRA 1963 Sec. 6, 10, 14, 16, 20A, 31, 34",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Specific performance now a rule, not discretion • Readiness & willingness (Sec. 16(c)) • Sec. 6 summary recovery of possession (6 months).",
                bn = "নির্দিষ্ট কার্যসম্পাদন এখন সাধারণ নিয়ম • প্রস্তুত ও ইচ্ছুক থাকার প্রমাণ (১৬(c)) • ধারা ৬ দখল পুনরুদ্ধার (৬ মাস)।",
                hi = "विशिष्ट पालन अब सामान्य नियम है • तत्परता व इच्छा (धारा 16(c)) आवश्यक • धारा 6 कब्जा वापसी 6 माह।",
            ),
            body = LocalizedText(
                en = "The 2018 Amendment transformed Specific Performance from discretionary to mandatory subject to statutory exceptions (Sec. 10 & 14). Still crucial: plaintiff must strictly plead AND prove continuous 'readiness and willingness' (financial capacity + conduct) under Sec. 16(c). For unlawful forcible dispossession, file a summary suit under Sec. 6 within 6 months without needing to prove title (no appeal lies, only revision). Infrastructure projects cannot be stalled by injunctions (Sec. 20A & 41(ha)).",
                bn = "২০১৮ সালের সংশোধনীর পর নির্দিষ্ট কার্যসম্পাদন এখন আদালতের সাধারণ নিয়ম। তবে বাদীকে ধারা ১৬(c) অনুযায়ী সর্বদা চুক্তি পালনে প্রস্তুত ও আর্থিকভাবে সক্ষম থাকার প্রমাণ দিতে হবে। জোরপূর্বক বেদখল হলে ৬ মাসের মধ্যে ধারা ৬-এ মালিকানা প্রমাণ ছাড়াই দখল ফেরতের মামলা করা যায়।",
                hi = "2018 संशोधन के बाद विशिष्ट पालन सामान्य नियम है। धारा 16(c) के तहत निरंतर तत्परता सिद्ध करना आवश्यक है।",
            ),
        ),
        LawBookChapter(
            id = "book_24_execution_o21",
            bookTitle = LocalizedText(
                en = "Execution of Decrees & Garnishee Orders (Order XXI)",
                bn = "ডিক্রি জারি ও ব্যাংক ক্রোক গাইড (অর্ডার ২১ CPC)",
                hi = "डिक्री निष्पादन एवं गार्निशी आदेश (आदेश 21)",
            ),
            category = "Civil Law",
            statute = "CPC Order XXI R.11, 32, 35, 46A, 97",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "12-year execution limitation • Fast-track bank attachment (Garnishee) • Police help for delivery • Disposal target 6 months (SC guideline).",
                bn = "ডিক্রি জারির সময়সীমা ১২ বছর • দ্রুত ব্যাংক ক্রোক (Garnishee) • দখল হস্তান্তরে পুলিশি সাহায্য • ৬ মাসে নিষ্পত্তি নির্দেশনা।",
                hi = "12 वर्ष परिसीमा • बैंक खाता कुर्की (गार्निशी) • कब्जे हेतु पुलिस सहायता • 6 माह निपटान लक्ष्य।",
            ),
            body = LocalizedText(
                en = "Obtaining a decree is half the battle; executing it efficiently secures the client's fruit of litigation. Check: (1) File Execution Petition under Order XXI Rule 11(2) with certified decree copy and exact updated interest calculation. (2) For money decrees, seek bank account / salary / third-party debt attachment (Garnishee order, Rule 46A) — far faster than auctioning land. (3) For immovable property, apply for Writ of Delivery of Possession (Rule 35) with police break-open power if resisted. Note mandatory 2-year notice rule (Rule 22) when filed >2 yrs after decree.",
                bn = "ডিক্রি পাওয়ার পর তা কার্যকর করাই আসল সাফল্য। টাকার ডিক্রিতে জমি নিলামের চেয়ে দেনাদারের ব্যাংক অ্যাকাউন্ট বা বেতন ক্রোক (Garnishee, Rule 46A) অনেক দ্রুত কাজ করে। স্থাবর সম্পত্তিতে দখল বুঝে পেতে Rule 35-এ পুলিশি সহায়তা চাইতে পারেন। ডিক্রির ২ বছর পর জারি করলে বিবাদীকে নোটিশ দেওয়া বাধ্যতামূলক।",
                hi = "धन डिक्री में भूमि नीलामी की अपेक्षा बैंक खाता/वेतन कुर्की (गार्निशी आदेश) अधिक प्रभावी है। 2 वर्ष उपरांत नोटिस अनिवार्य है।",
            ),
            citations = listOf("Rahul S. Shah v. Jinendra Kumar Gandhi (2021) 6 SCC 418"),
        ),
        LawBookChapter(
            id = "book_25_commercial_courts",
            bookTitle = LocalizedText(
                en = "Commercial Courts Act 2015 — Strict Deadlines Guide",
                bn = "বাণিজ্যিক আদালত আইন ২০১৫ — কঠোর সময়সীমা গাইড",
                hi = "वाणिज्यिक न्यायालय अधिनियम 2015 — समयसीमा गाइड",
            ),
            category = "Commercial & Arb.",
            statute = "Commercial Courts Act Sec. 2(1)(c), 12A, O.VIII",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Specified value ≥ ₹3 Lakh • Mandatory Pre-Institution Mediation (12A) • Strict 120-day Written Statement cap (NO condonation!).",
                bn = "দাবির মূল্য ≥ ₹৩ লক্ষ • বাধ্যতামূলক পূর্ব-মধ্যস্থতা (ধারা ১২A) • লিখিত জবাব ১২০ দিন (মওকুফযোগ্য নয়!)।",
                hi = "मूल्य ≥ ₹3 लाख • अनिवार्य वाद-पूर्व मध्यस्थता (12A) • लिखित कथन 120 दिन (कोई छूट नहीं!)।",
            ),
            body = LocalizedText(
                en = "Missing a Commercial Court deadline is fatal. Core rules: (1) Applies to specified commercial disputes valued ≥ ₹3 lakh. (2) Pre-Institution Mediation under Sec. 12A is mandatory unless urgent interim relief is contemplated (Patil Automation ruling). (3) Written Statement MUST be filed within 30 days, extendable up to a strict outer limit of 120 days from service of summons — after day 120, right to file WS is forfeited automatically! (4) Every pleading requires a Statement of Truth (Order VI Rule 15A) and full disclosure of documents (Order XI).",
                bn = "বাণিজ্যিক আদালতে সময়সীমা না মানলে মারাত্মক ক্ষতি হয়। (১) দাবির মূল্য ₹৩ লক্ষ বা তার বেশি হতে হবে। (২) জরুরি অন্তর্বর্তী প্রার্থনা না থাকলে ধারা ১২A অনুযায়ী পূর্ব-মধ্যস্থতা বাধ্যতামূলক। (৩) সমন পাওয়ার ১২০ দিনের মধ্যে লিখিত জবাব জমা না দিলে সেই অধিকার চিরতরে বাতিল হয়। (৪) প্রতিটি আরজি/জবাবে স্টেটমেন্ট অব ট্রুথ আবশ্যক।",
                hi = "वाणिज्यिक वाद में धारा 12A मध्यस्थता अनिवार्य है (तत्काल अंतरिम राहत छोड़कर)। 120 दिन बाद लिखित कथन अधिकार समाप्त हो जाता है।",
            ),
            citations = listOf("SCG Contracts India v. K.S. Chamankar (2019) 12 SCC 210", "Patil Automation v. Rakheja Engineers (2022) 10 SCC 1"),
        ),
        LawBookChapter(
            id = "book_26_arbitration_handbook",
            bookTitle = LocalizedText(
                en = "Arbitration & Conciliation Act 1996 — Practical Manual",
                bn = "সালিসি ও মীমাংসা আইন ১৯৯৬ — ব্যবহারিক ম্যানুয়াল",
                hi = "मध्यस्थता एवं सुलह अधिनियम 1996 — मार्गदर्शिका",
            ),
            category = "Commercial & Arb.",
            statute = "Arbitration Act Sec. 9, 11, 16, 21, 29A, 34, 37",
            readMinutes = 6,
            keyPoints = LocalizedText(
                en = "Notice Sec. 21 triggers limitation • Award timeline 12+6 months (29A) • Challenge Sec. 34 within 3 months (+30 days max!).",
                bn = "ধারা ২১ নোটিশে সালিসি শুরু • রায়ের সময় ১২+৬ মাস (২৯A) • রায় বাতিলের আবেদন (৩৪) ৩ মাস + সর্বোচ্চ ৩০ দিন।",
                hi = "धारा 21 से शुरुआत • पंचाट अवधि 12+6 माह (29A) • धारा 34 चुनौती 3 माह + अधिकतम 30 दिन।",
            ),
            body = LocalizedText(
                en = "Complete Arbitration lifecycle: (1) Always issue a formal Sec. 21 invocation notice clearly detailing disputes to stop limitation. (2) Seek urgent interim preservation of assets/bank guarantees under Sec. 9 before the Court (or Sec. 17 before Tribunal). (3) Unilateral appointment of arbitrator by an interested party is invalid (Perkins Eastman ruling) — apply to High Court under Sec. 11(6). (4) Award challenge under Sec. 34 MUST be filed within 3 months (+30 days strictly; Sec. 5 Limitation Act does NOT apply!). (5) Enforcement follows CPC execution under Sec. 36.",
                bn = "সালিসি মামলার পূর্ণ ধাপ: (১) তামাদি আটকাতে ধারা ২১ নোটিশ দিয়ে বিরোধ শুরু করুন। (২) জরুরি সুরক্ষায় আদালতের কাছে ধারা ৯ আবেদন করুন। (৩) একতরফাভাবে কোনো পক্ষ সালিসকারী নিয়োগ করতে পারে না — ধারা ১১(৬)-এ হাইকোর্টে যান। (৪) রায় বাতিলের আবেদন (ধারা ৩৪) ৩ মাস (+সর্বোচ্চ ৩০ দিন)-এর মধ্যে দাখিল করা বাধ্যতামূলক।",
                hi = "धारा 21 नोटिस भेजें। एकपक्षीय मध्यस्थ नियुक्ति अमान्य है। धारा 34 चुनौती 3 माह + अधिकतम 30 दिन में ही दाखिल हो सकती है।",
            ),
            citations = listOf("Perkins Eastman Architects v. HSCC (2020) 20 SCC 760"),
        ),
        LawBookChapter(
            id = "book_27_rent_eviction",
            bookTitle = LocalizedText(
                en = "Rent Control, Tenancy & Eviction Practice Guide",
                bn = "বাড়িভাড়া আইন, ভাড়াটিয়া ও উচ্ছেদ মামলা গাইড",
                hi = "किराया नियंत्रण एवं बेदखली वाद मार्गदर्शिका",
            ),
            category = "Property & Land",
            statute = "WBPT Act 1997 • TPA Sec. 106 & 111",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Distinguish statutory tenant vs. TPA tenant • Mandatory notice before filing • Default deposit rule (e.g. WBPT Sec. 7) • Bona fide need.",
                bn = "আইনি ভাড়াটিয়া বনাম সাধারণ লিজ পার্থক্য • উচ্ছেদের পূর্বে নোটিশ • বকেয়া ভাড়া জমার নিয়ম (WBPT ধারা ৭)।",
                hi = "किरायेदारी प्रकार पहचानें • बेदखली पूर्व नोटिस • बकाया किराया जमा नियम • सद्भाविक आवश्यकता।",
            ),
            body = LocalizedText(
                en = "Before filing or defending an eviction suit, determine which statute applies: State Rent Control Act (e.g., West Bengal Premises Tenancy Act 1997 based on rent cap & residential/commercial status) OR Transfer of Property Act (Sec. 106 15-day notice). Under Rent Acts, eviction is allowed only on specified grounds: default in rent, reasonable/bona fide requirement of landlord, sub-letting without consent, nuisance, or illegal structural addition. Tenant defendants must deposit admitted arrears & current monthly rent promptly to avoid defence being struck out (e.g. Sec. 7(3) WBPT).",
                bn = "উচ্ছেদ মামলায় প্রথমে দেখুন কোন আইন প্রযোজ্য — রাজ্যের বাড়িভাড়া আইন (যেমন WBPT Act 1997) নাকি সম্পত্তি হস্তান্তর আইন (ধারা ১০৬)। ভাড়া খেলাপি, মালিকের ব্যক্তিগত প্রয়োজন, অনুমতি ছাড়া সাব-লেট বা বেআইনি নির্মাণের ভিত্তিতে উচ্ছেদ হয়। ভাড়াটিয়া পক্ষকে বকেয়া ও চলতি ভাড়া আদালতে জমা না দিলে জবাব বাতিল (Strike out) হতে পারে।",
                hi = "किराया नियंत्रण अधिनियम में केवल निर्दिष्ट आधारों (चूक, व्यक्तिगत आवश्यकता, उप-किराया) पर बेदखली होती है। किरायेदार समय पर किराया जमा रखें।",
            ),
        ),
        LawBookChapter(
            id = "book_28_easement_adverse",
            bookTitle = LocalizedText(
                en = "Easements, Boundary Disputes & Adverse Possession",
                bn = "সুখাধিকার, সীমানা বিরোধ ও বিরুদ্ধ দখল গাইড",
                hi = "सुखाधिकार, सीमा विवाद एवं प्रतिकूल कब्जा गाइड",
            ),
            category = "Property & Land",
            statute = "Easements Act 1882 • Limitation Art. 65",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "20-yr uninterrupted easement (30 yrs vs Govt.) • Adverse possession needs 12 yrs nec vi, nec clam, nec precario • Can be sword & shield.",
                bn = "২০ বছর অবাধ ব্যবহারে সুখাধিকার • ১২ বছর প্রকাশ্য বিরুদ্ধ দখল • সীমানা বিরোধে আমিন/কমিশনার জরিপ।",
                hi = "20 वर्ष निर्बाध सुखाधिकार • 12 वर्ष खुला प्रतिकूल कब्जा • सीमा विवाद में आयोग सर्वे।",
            ),
            body = LocalizedText(
                en = "Property boundary & passage litigation rules: (1) Right of way / light / air by prescription requires peaceful, open, uninterrupted enjoyment as of right for 20 years (30 years against Government). (2) Easement of necessity arises when a landlocked plot has zero alternative access. (3) Adverse possession requires strict pleading & proof of hostile, open, continuous possession for 12 years (30 yrs vs Govt.) to the true owner's knowledge — mere long permissive stay NEVER ripens into adverse title. Per Ravinder Kaur Grewal (2019), a perfected adverse possessor may sue as plaintiff too.",
                bn = "রাস্তা, আলো-বাতাস ও সীমানা বিরোধের আইন: (১) ২০ বছর (সরকারি জমিতে ৩০ বছর) নিরবচ্ছিন্ন ও প্রকাশ্য ব্যবহারে সুখাধিকার তৈরি হয়। (২) ১২ বছর প্রকাশ্য ও প্রতিকূল দখল (মালিকের অগোচরে নয় এবং অনুমতিমূলক নয়) প্রমাণ করতে পারলে বিরুদ্ধ দখলের দাবি প্রতিষ্ঠিত হয়।",
                hi = "20 वर्ष के निर्बाध उपयोग से सुखाधिकार बनता है। 12 वर्ष का खुला, निरंतर व प्रतिकूल कब्जा ही स्वामित्व देता है।",
            ),
            citations = listOf("Ravinder Kaur Grewal v. Manjit Kaur (2019) 8 SCC 729"),
        ),
        LawBookChapter(
            id = "book_29_deed_drafting_verify",
            bookTitle = LocalizedText(
                en = "Sale Deed, Gift Deed, Will & POA Verification Guide",
                bn = "বিক্রয় দলিল, দানপত্র, উইল ও POA যাচাই গাইড",
                hi = "विक्रय, दान पत्र, वसीयत एवं POA सत्यापन",
            ),
            category = "Property & Land",
            statute = "TPA 1882 • Registration Act • Stamp Act",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Verify stamp duty & market value • Two attesting witnesses mandatory for Gift & Will • GPA/SA/Will does NOT convey ownership.",
                bn = "স্ট্যাম্প ডিউটি ও বাজারমূল্য যাচাই • দানপত্র ও উইলে ২ সাক্ষী বাধ্যতামূলক • কেবল GPA/SA-তে মালিকানা হস্তান্তর হয় না।",
                hi = "स्टाम्प शुल्क जांचें • दान व वसीयत में 2 गवाह अनिवार्य • GPA/SA से स्वामित्व नहीं मिलता।",
            ),
            body = LocalizedText(
                en = "Always inspect before advising a buyer or litigant: (1) Under Suraj Lamp (2012), General Power of Attorney (GPA) + Agreement for Sale + unregistered Will do NOT transfer title to immovable property — only a registered Conveyance/Sale Deed does. (2) A Gift Deed must be signed by donor, attested by minimum 2 witnesses, accepted during donor's lifetime, and registered (even for love/affection). (3) A Will needs 2 attesting witnesses (optional registration), no stamp duty, and is revocable anytime; check testator's sound disposing mind.",
                bn = "দলিল যাচাইয়ের জরুরি টিপস: (১) Suraj Lamp রায় অনুযায়ী কেবল GPA বা বায়নানামা দিয়ে জমির মালিকানা হস্তান্তর হয় না — রেজিস্ট্রিকৃত বিক্রয় দলিল আবশ্যক। (২) দানপত্রে দাতা, গ্রহীতার গ্রহণ, ২ জন সাক্ষী ও রেজিস্ট্রি জরুরি। (৩) উইলে ২ জন সাক্ষী বাধ্যতামূলক (রেজিস্ট্রি ঐচ্ছিক এবং স্ট্যাম্প ফি লাগে না)।",
                hi = "Suraj Lamp निर्णय अनुसार केवल GPA से स्वामित्व अंतरित नहीं होता। दान व वसीयत दोनों में 2 गवाह अनिवार्य हैं।",
            ),
            citations = listOf("Suraj Lamp & Industries v. State of Haryana (2012) 1 SCC 656"),
        ),
        LawBookChapter(
            id = "book_30_title_search_checklist",
            bookTitle = LocalizedText(
                en = "30-Year Title Search Report & Due Diligence Manual",
                bn = "৩০ বছরের টাইটেল সার্চ রিপোর্ট ও যাচাই ম্যানুয়াল",
                hi = "30-वर्षीय स्वामित्व जांच (सर्च रिपोर्ट) मैनुअल",
            ),
            category = "Property & Land",
            statute = "Registration Act • RERA • Municipal Rules",
            readMinutes = 5,
            keyPoints = LocalizedText(
                en = "Trace 30-yr chain deeds • Check EC (Non-Encumbrance) • Match Plot/Dag/Khatian/Survey • Verify conversion, plan sanction & OC/CC.",
                bn = "৩০ বছরের চেইন দলিল • এনকামব্র্যান্স (EC) সার্চ • দাগ/খতিয়ান মিল • কনভার্সন, প্ল্যান অনুমোদন ও OC/CC যাচাই।",
                hi = "30 वर्ष चेन डीड • EC जांच • खसरा/दाग मिलान • नक्शा स्वीकृति एवं OC/CC जांच।",
            ),
            body = LocalizedText(
                en = "Complete property buyer due-diligence checklist: (1) Mother deed & unbroken 30-year chain of title deeds (plus certified copies if any link missing). (2) Sub-Registrar Encumbrance Certificate (EC / Index-II) for past 13–30 years. (3) Revenue records: CS/RS/LR Khatian, Plot/Dag no., Mutation & updated tax receipt. (4) Check land classification (agricultural vs. converted Bastu), Barga/tenancy status, and pending acquisition/ceiling notices. (5) For flats: RERA registration, sanctioned building plan, Completion/Occupancy Certificate (CC/OC), and Society NOC.",
                bn = "জমি বা ফ্ল্যাট কেনার আগে আবশ্যিক চেকলিস্ট: (১) ৩০ বছরের অবিচ্ছিন্ন চেইন দলিল। (২) সাব-রেজিস্ট্রার অফিসের ১৩–৩০ বছরের সার্চ/EC রিপোর্ট। (৩) CS/RS/LR খতিয়ান, দাগ, মিউটেশন ও হালনাগাদ খাজনা রসিদ। (৪) জমির শ্রেণি (বাস্তু/কৃষি) ও বর্গা/অধিগ্রহণ নেই নিশ্চিত করুন। (৫) ফ্ল্যাটের ক্ষেত্রে RERA নম্বর, প্ল্যান অনুমোদন ও CC/OC যাচাই করুন।",
                hi = "30 वर्ष की चेन डीड, EC प्रमाणपत्र, खतियान/खसरा, भूमि उपयोग परिवर्तन, RERA पंजीकरण व CC/OC की जांच करें।",
            ),
        ),
    )
}
