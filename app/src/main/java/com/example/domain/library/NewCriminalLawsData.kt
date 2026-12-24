package com.example.domain.library

/**
 * Offline trilingual (English / Bengali / Hindi) BNS-IPC, BNSS-CrPC, BSA-IEA cross-reference library
 * with sub-sections, offence metadata, cross-links between substantive & procedural laws,
 * and landmark Supreme Court judgments.
 */
object NewCriminalLawsData {

    val allSections: List<LawSectionEntry> = listOf(
        // ==================== BNS 2023 <-> IPC 1860 (and CrPC/BNSS links) ====================
        LawSectionEntry(
            id = "bns_3_5",
            newCode = NewLawCode.BNS,
            newSection = "3(5)",
            oldCode = "IPC",
            oldSection = "34",
            relatedCrossRefs = "BNS 3(1)-(9) • IPC 34-38 • CrPC 223 / BNSS 246",
            subSections = "3(5), 3(6), 3(7), 3(8)",
            category = "General Explanations",
            offenseMeta = "Rule of Joint Liability • Constructive Liability",
            title = LocalizedText(
                en = "Common Intention (Joint Liability)",
                bn = "সাধারণ অভিপ্রায় (যৌথ দায়বদ্ধতা)",
                hi = "सामान्य आशय (संयुक्त दायित्व)",
            ),
            summary = LocalizedText(
                en = "When a criminal act is done by several persons in furtherance of common intention of all, each person is liable as if done by them alone.",
                bn = "একাধিক ব্যক্তি সবার সাধারণ অভিপ্রায় পূরণের উদ্দেশ্যে কোনো অপরাধমূলক কাজ করলে, প্রত্যেকেই সমানভাবে দায়ী হবেন যেন কাজটি একাই করেছেন।",
                hi = "जब कोई आपराधिक कार्य कई व्यक्तियों द्वारा सबके सामान्य आशय को अग्रसर करने में किया जाता है, तो प्रत्येक व्यक्ति उसी तरह उत्तरदायी होता है मानो उसने अकेले किया हो।",
            ),
            details = LocalizedText(
                en = "BNS Section 3 consolidates general explanations previously scattered in IPC Sections 6–52A. Sub-section (5) reproduces IPC Section 34 word-for-word in substance. Prosecution must prove: (1) Criminal act, (2) Participation by accused, and (3) Prior meeting of minds (which may develop on the spot). Sub-sections (6)–(8) cover knowledge/intention acts, acts partly caused by effect and omission, and co-operation in multiple acts.",
                bn = "BNS ধারা ৩-এ পূর্বের IPC ধারা ৬–৫২A-এর সাধারণ ব্যাখ্যাগুলো একত্রিত করা হয়েছে। উপধারা (৫) পূর্বের IPC ধারা ৩৪-এর অনুরূপ। অভিযোগ প্রমাণের শর্ত: (১) অপরাধমূলক কাজ, (২) অভিযুক্তের অংশগ্রহণ, এবং (৩) পূর্ব-পরিকল্পনা বা সাধারণ অভিপ্রায় (ঘটনাস্থলেও তৈরি হতে পারে)। উপধারা (৬)–(৮)-এ জ্ঞান ও অভিপ্রায়ের সাথে কৃত কাজ এবং একাধিক সহযোগী কাজের দায়বদ্ধতা বলা হয়েছে।",
                hi = "BNS धारा 3 में पूर्व IPC धारा 6–52A की सामान्य व्याख्याएँ समेकित की गई हैं। उपधारा (5) पूर्व IPC धारा 34 के समान है। इसके लिए सिद्ध करना आवश्यक है: (1) आपराधिक कृत्य, (2) आरोपी की भागीदारी, और (3) पूर्व सहमति/सामान्य आशय (जो घटनास्थल पर भी बन सकता है)।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Barendra Kumar Ghosh v. King Emperor",
                    citation = "AIR 1925 PC 1",
                    principle = LocalizedText(
                        en = "They also serve who only stand and wait — active presence outside aiding commission triggers joint liability.",
                        bn = "অপরাধস্থলের বাইরে দাঁড়িয়ে পাহারা দিলেও ও সহায়তায় অংশ নিলেও সাধারণ অভিপ্রায়ে সমান দায়বদ্ধতা তৈরি হয়।",
                        hi = "अपराध में सहायता के लिए बाहर खड़े रहकर प्रतीक्षा करने वाले भी सामान्य आशय के तहत बराबर दोषी होते हैं।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bns_103",
            newCode = NewLawCode.BNS,
            newSection = "103",
            oldCode = "IPC",
            oldSection = "302",
            relatedCrossRefs = "BNS 101 (IPC 300) • BNS 103(2) Mob Lynching • BNSS 193 / CrPC 173",
            subSections = "103(1), 103(2)",
            category = "Offences Against Body",
            offenseMeta = "Cognizable • Non-Bailable • Triable by Court of Session • Death or Life + Fine",
            title = LocalizedText(
                en = "Punishment for Murder & Mob Lynching",
                bn = "হত্যার শাস্তি ও গণপিটুনি (মব লিঞ্চিং)",
                hi = "हत्या एवं मॉब लिंचिंग के लिए दंड",
            ),
            summary = LocalizedText(
                en = "Punishes murder with death or life imprisonment and fine; introduces specific punishment for murder by a group of 5+ persons (mob lynching).",
                bn = "হত্যার জন্য মৃত্যুদণ্ড বা যাবজ্জীবন কারাদণ্ড ও জরিমানার বিধান; ৫ বা ততোধিক ব্যক্তির দলবদ্ধ গণপিটুনিতে হত্যার জন্য নতুন উপধারা ১০৩(২) যুক্ত হয়েছে।",
                hi = "हत्या के लिए मृत्युदंड या आजीवन कारावास और जुर्माना; 5 या अधिक व्यक्तियों के समूह द्वारा मॉब लिंचिंग पर नई उपधारा 103(2) जोड़ी गई है।",
            ),
            details = LocalizedText(
                en = "Sub-section 103(1) corresponds to IPC 302: whoever commits murder shall be punished with death or imprisonment for life, and shall also be liable to fine. Sub-section 103(2) is NEW in BNS: when a group of five or more persons acting in concert commits murder on grounds of race, caste, community, sex, place of birth, language, personal belief, or any similar ground, each member is punishable with death or life imprisonment and fine. Read with BNS 101 (Definition of Murder, formerly IPC 300) and Exceptions 1–5 (grave & sudden provocation, exceeding right of private defence, etc.).",
                bn = "উপধারা ১০৩(১) পূর্বের IPC ধারা ৩০২-এর অনুরূপ: হত্যার শাস্তি মৃত্যুদণ্ড বা যাবজ্জীবন কারাদণ্ড এবং জরিমানা। উপধারা ১০৩(২) BNS-এ সম্পূর্ণ নতুন: জাতি, বর্ণ, সম্প্রদায়, লিঙ্গ, জন্মস্থান, ভাষা বা ব্যক্তিগত বিশ্বাসের কারণে ৫ বা ততোধিক ব্যক্তি একত্রিত হয়ে হত্যা করলে প্রত্যেক সদস্য মৃত্যুদণ্ড বা যাবজ্জীবন ও জরিমানায় দণ্ডিত হবে। BNS ধারা ১০১ (পূর্বের IPC ৩০০)-এর সংজ্ঞা ও ব্যতিক্রমসমূহের সাথে মিলিয়ে পড়তে হয়।",
                hi = "उपधारा 103(1) पूर्व IPC 302 के अनुरूप है: हत्या का दंड मृत्युदंड या आजीवन कारावास एवं जुर्माना। उपधारा 103(2) BNS में नया प्रावधान है: नस्ल, जाति, समुदाय, लिंग, जन्मस्थान, भाषा या व्यक्तिगत विश्वास के आधार पर 5 या अधिक व्यक्तियों द्वारा की गई हत्या के लिए प्रत्येक सदस्य को मृत्युदंड या आजीवन कारावास और जुर्माना।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Bachan Singh v. State of Punjab",
                    citation = "(1980) 2 SCC 684",
                    principle = LocalizedText(
                        en = "Death penalty is to be awarded only in the 'rarest of rare' cases when the alternative option is unquestionably foreclosed.",
                        bn = "মৃত্যুদণ্ড কেবলমাত্র 'বিরলতম থেকে বিরল' (Rarest of Rare) মামলায় দেওয়া যাবে যখন অন্য বিকল্প অসম্ভব।",
                        hi = "मृत्युदंड केवल 'दुर्लभतम से दुर्लभ' मामलों में ही दिया जाना चाहिए।",
                    ),
                ),
                JudgmentNote(
                    caseName = "K.M. Nanavati v. State of Maharashtra",
                    citation = "AIR 1962 SC 605",
                    principle = LocalizedText(
                        en = "Laid down the test for 'grave and sudden provocation' — reasonable man standard and no cooling-off period.",
                        bn = "'গুরুতর ও আকস্মিক উত্তেজনা' প্রমাণের মানদণ্ড নির্ধারণ করা হয় — যুক্তিসঙ্গত মানুষের প্রতিক্রিয়া এবং শান্ত হওয়ার সময় না থাকা।",
                        hi = "'गंभीर एवं अचानक प्रकोपन' की कसौटी निर्धारित की गई — सामान्य बुद्धिमान व्यक्ति का मापदंड।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bns_105",
            newCode = NewLawCode.BNS,
            newSection = "105",
            oldCode = "IPC",
            oldSection = "304",
            relatedCrossRefs = "BNS 100 (IPC 299) • BNS 106 (IPC 304A)",
            subSections = "105 Part I, 105 Part II",
            category = "Offences Against Body",
            offenseMeta = "Cognizable • Non-Bailable • Sessions Court • 5–10 yrs / Life + Fine",
            title = LocalizedText(
                en = "Culpable Homicide Not Amounting to Murder",
                bn = "হত্যা নয় এমন অপরাধমূলক নরহত্যা",
                hi = "हत्या की कोटि में न आने वाला आपराधिक मानव वध",
            ),
            summary = LocalizedText(
                en = "Covers deaths caused with intention likely to cause death (Part I: life or 5–10 yrs) or knowledge without intention (Part II: up to 10 yrs).",
                bn = "মৃত্যুর সম্ভাবনাযুক্ত অভিপ্রায়সহ নরহত্যা (প্রথম ভাগ: যাবজ্জীবন বা ৫–১০ বছর) অথবা অভিপ্রায় ছাড়াই জ্ঞানসহ মৃত্যু ঘটানো (দ্বিতীয় ভাগ: ১০ বছর পর্যন্ত)।",
                hi = "मृत्यु की संभावना वाले आशय से (भाग I: आजीवन या 5–10 वर्ष) अथवा बिना आशय केवल ज्ञान से मृत्यु (भाग II: 10 वर्ष तक)।",
            ),
            details = LocalizedText(
                en = "Direct counterpart to IPC 304. Note the minimum punishment of 5 years introduced in Part I of BNS 105. Distinguish clearly from BNS 103 (murder) by degree of probability of death, and from BNS 106 (rash/negligent act, IPC 304A) where neither intention nor knowledge of death exists.",
                bn = "পূর্বের IPC ৩০৪-এর সরাসরি প্রতিরূপ। BNS ১০৫-এর প্রথম ভাগে ন্যূনতম ৫ বছর কারাদণ্ডের বিধান যুক্ত হয়েছে। BNS ১০৩ (হত্যা)-এর সাথে মৃত্যুর সম্ভাবনার মাত্রা এবং BNS ১০৬ (অবহেলাজনিত মৃত্যু)-এর সাথে অভিপ্রায়/জ্ঞানের অনুপস্থিতির ভিত্তিতে পার্থক্য করতে হয়।",
                hi = "पूर्व IPC 304 का प्रत्यक्ष प्रतिरूप। BNS 105 के भाग I में न्यूनतम 5 वर्ष के कारावास की व्यवस्था की गई है।",
            ),
        ),
        LawSectionEntry(
            id = "bns_106",
            newCode = NewLawCode.BNS,
            newSection = "106",
            oldCode = "IPC",
            oldSection = "304A",
            relatedCrossRefs = "MACT Claims • MV Act 1988 • BNSS 173",
            subSections = "106(1), 106(2)",
            category = "Offences Against Body",
            offenseMeta = "106(1): Bailable (up to 5 yrs; doctor up to 2 yrs) • 106(2): Hit & Run (up to 10 yrs)",
            title = LocalizedText(
                en = "Causing Death by Negligence & Hit-and-Run",
                bn = "অবহেলাজনিত মৃত্যু ও হিট-অ্যান্ড-রান",
                hi = "लापरवाही से मृत्यु एवं हिट-एंड-रन",
            ),
            summary = LocalizedText(
                en = "Increases punishment for rash/negligent death up to 5 yrs (2 yrs for registered medical practitioner); adds sub-section (2) for hit-and-run up to 10 yrs.",
                bn = "অবহেলাজনিত মৃত্যুর সাজা ৫ বছর পর্যন্ত বৃদ্ধি (চিকিৎসকের ক্ষেত্রে ২ বছর); উপধারা (২)-এ হিট-অ্যান্ড-রানে ১০ বছর পর্যন্ত সাজার বিধান (কার্যকর করার সময় বিজ্ঞপ্তি সাপেক্ষ)।",
                hi = "लापरवाही से मृत्यु पर 5 वर्ष तक कारावास (चिकित्सक हेतु 2 वर्ष); उपधारा (2) में हिट-एंड-रन हेतु 10 वर्ष तक दंड।",
            ),
            details = LocalizedText(
                en = "BNS 106(1) replaces IPC 304A and specifically caps punishment for a registered medical practitioner performing a medical procedure at 2 years + fine. BNS 106(2) deals with drivers escaping without reporting a serious road accident to police/Magistrate (up to 10 yrs + fine; note Central Government notification status before invoking 106(2) in court).",
                bn = "BNS ১০৬(১) পূর্বের IPC ৩০৪A-এর স্থলাভিষিক্ত এবং নিবন্ধিত চিকিৎসকদের ক্ষেত্রে সাজা ২ বছর + জরিমানায় সীমিত করেছে। উপধারা ১০৬(২) দুর্ঘটনার পর পুলিশ বা ম্যাজিস্ট্রেটকে না জানিয়ে পালিয়ে যাওয়া চালকের ক্ষেত্রে প্রযোজ্য (আদালতে প্রয়োগের আগে কেন্দ্রীয় সরকারের বিজ্ঞপ্তি যাচাই করা জরুরি)।",
                hi = "BNS 106(1) पूर्व IPC 304A का स्थान लेता है और पंजीकृत चिकित्सकों के लिए अधिकतम 2 वर्ष की सजा निर्धारित करता है। 106(2) लागू करने से पूर्व अधिसूचना की स्थिति जांचना आवश्यक है।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Jacob Mathew v. State of Punjab",
                    citation = "(2005) 6 SCC 1",
                    principle = LocalizedText(
                        en = "To prosecute a doctor for criminal negligence, gross recklessness must be shown; independent medical board opinion recommended before arrest.",
                        bn = "চিকিৎসকের বিরুদ্ধে ফৌজদারি অবহেলার অভিযোগ আনতে চরম গাফিলতি প্রমাণ করতে হয় এবং গ্রেপ্তারের আগে স্বাধীন মেডিকেল বোর্ডের মতামত নেওয়া উচিত।",
                        hi = "चिकित्सक पर आपराधिक लापरवाही के मामले में घोर लापरवाही सिद्ध होनी चाहिए।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bns_109",
            newCode = NewLawCode.BNS,
            newSection = "109",
            oldCode = "IPC",
            oldSection = "307",
            relatedCrossRefs = "BNS 110 (IPC 308) • BNS 103 (IPC 302)",
            subSections = "109(1), 109(2)",
            category = "Offences Against Body",
            offenseMeta = "Cognizable • Non-Bailable • Sessions Court • Up to 10 yrs / Life",
            title = LocalizedText(
                en = "Attempt to Murder",
                bn = "হত্যার চেষ্টা",
                hi = "हत्या का प्रयास",
            ),
            summary = LocalizedText(
                en = "An act done with intention or knowledge that under those circumstances it would constitute murder if death occurred.",
                bn = "এমন কোনো কাজ যা করলে এবং তাতে মৃত্যু ঘটলে তা হত্যা বলে গণ্য হতো — সেই অভিপ্রায় বা জ্ঞান নিয়ে চেষ্টা করলে ধারা ১০৯ প্রযোজ্য।",
                hi = "ऐसे आशय या ज्ञान से किया गया कृत्य जिससे मृत्यु होने पर हत्या का अपराध बनता।",
            ),
            details = LocalizedText(
                en = "Corresponds to IPC 307. If hurt is caused during the attempt, punishment may extend to imprisonment for life or 10 years with fine. Sub-section (2) prescribes death or life imprisonment (for remainder of natural life) if committed by a person already under sentence of imprisonment for life.",
                bn = "পূর্বের IPC ৩০৭-এর অনুরূপ। চেষ্টার ফলে আঘাত লাগলে যাবজ্জীবন বা ১০ বছর পর্যন্ত কারাদণ্ড ও জরিমানা। উপধারা (২) অনুযায়ী যাবজ্জীবন সাজাপ্রাপ্ত ব্যক্তি এই অপরাধ করলে মৃত্যুদণ্ড বা আমৃত্যু কারাদণ্ড হতে পারে।",
                hi = "पूर्व IPC 307 के अनुरूप। चोट लगने पर आजीवन कारावास या 10 वर्ष तक सजा और जुर्माना।",
            ),
        ),
        LawSectionEntry(
            id = "bns_115",
            newCode = NewLawCode.BNS,
            newSection = "115",
            oldCode = "IPC",
            oldSection = "323",
            relatedCrossRefs = "BNS 117 (IPC 325) • BNS 118 (IPC 324/326) • BNSS 359 Compounding",
            subSections = "115(1), 115(2)",
            category = "Offences Against Body",
            offenseMeta = "Non-Cognizable • Bailable • Compoundable • Up to 1 yr or Fine ₹10,000",
            title = LocalizedText(
                en = "Voluntarily Causing Hurt",
                bn = "স্বেচ্ছায় আঘাত করা (সাধারণ মারধর)",
                hi = "स्वेच्छया उपहति (साधारण चोट) कारित करना",
            ),
            summary = LocalizedText(
                en = "Replaces IPC 321/323; punishment up to 1 year or fine up to ₹10,000 (increased from ₹1,000) or both.",
                bn = "পূর্বের IPC ৩২১/৩২৩-এর স্থলাভিষিক্ত; ১ বছর পর্যন্ত কারাদণ্ড অথবা ₹১০,০০০ পর্যন্ত জরিমানা (আগে ₹১,০০০ ছিল) বা উভয়ই।",
                hi = "पूर्व IPC 321/323 के स्थान पर; 1 वर्ष तक कारावास या ₹10,000 तक जुर्माना या दोनों।",
            ),
            details = LocalizedText(
                en = "Sub-section 115(1) defines voluntarily causing hurt; 115(2) prescribes the punishment. Compoundable by the person to whom hurt is caused under BNSS 359. For grievous hurt, see BNS 117 (IPC 325); for dangerous weapons, see BNS 118 (IPC 324/326).",
                bn = "উপধারা ১১৫(১)-এ সংজ্ঞা ও ১১৫(২)-এ শাস্তি বলা হয়েছে। এটি আপসযোগ্য (BNSS ৩৫৯)। গুরুতর আঘাতের জন্য BNS ১১৭ (IPC ৩২৫) এবং মারাত্মক অস্ত্রের জন্য BNS ১১৮ (IPC ৩২৪/৩২৬) দেখুন।",
                hi = "उपधारा 115(1) में परिभाषा और 115(2) में दंड है। यह BNSS 359 के तहत शमनीय (समझौता योग्य) है।",
            ),
        ),
        LawSectionEntry(
            id = "bns_64",
            newCode = NewLawCode.BNS,
            newSection = "64",
            oldCode = "IPC",
            oldSection = "376",
            relatedCrossRefs = "BNS 63 (IPC 375) • BNS 69 (Deceitful Promise) • BNSS 183 (CrPC 164)",
            subSections = "64(1), 64(2)",
            category = "Offences Against Women",
            offenseMeta = "Cognizable • Non-Bailable • Sessions Court • Min 10 yrs to Life",
            title = LocalizedText(
                en = "Punishment for Rape",
                bn = "ধর্ষণের শাস্তি",
                hi = "बलात्संग के लिए दंड",
            ),
            summary = LocalizedText(
                en = "Prescribes rigorous imprisonment not less than 10 years, extendable to imprisonment for life, and fine; aggravated cases under 64(2).",
                bn = "কমপক্ষে ১০ বছরের সশ্রম কারাদণ্ড (যাবজ্জীবন পর্যন্ত) ও জরিমানা; গুরুতর পরিস্থিতিতে উপধারা ৬৪(২) অনুযায়ী আমৃত্যু কারাদণ্ড।",
                hi = "कम से कम 10 वर्ष का कठोर कारावास (आजीवन तक) एवं जुर्माना; गंभीर मामलों में उपधारा 64(2)।",
            ),
            details = LocalizedText(
                en = "Replaces IPC 376. Definition of rape is now BNS 63 (formerly IPC 375). BNS 69 is a new separate section addressing sexual intercourse by deceitful means or false promise to marry (up to 10 yrs + fine). Mandatory audio-video recording of victim statement under BNSS 183 (CrPC 164).",
                bn = "পূর্বের IPC ৩৭৬-এর স্থলাভিষিক্ত। ধর্ষণের সংজ্ঞা এখন BNS ৬৩ (পূর্বের ৩৭৫)। প্রতারণামূলক প্রতিশ্রুতি/বিয়ের মিথ্যা আশ্বাসে শারীরিক সম্পর্কের জন্য নতুন ধারা BNS ৬৯ যুক্ত হয়েছে। ভুক্তভোগীর জবানবন্দি BNSS ১৮৩ (পূর্বের ১৬৪)-এ বাধ্যতামূলকভাবে রেকর্ড করা হয়।",
                hi = "पूर्व IPC 376 का प्रतिरूप। परिभाषा अब BNS 63 में है। विवाह के झूठे वादे/छल से संबंध हेतु नई धारा BNS 69 जोड़ी गई है।",
            ),
        ),
        LawSectionEntry(
            id = "bns_85",
            newCode = NewLawCode.BNS,
            newSection = "85",
            oldCode = "IPC",
            oldSection = "498A",
            relatedCrossRefs = "BNS 86 (Cruelty Definition) • BNS 80 (Dowry Death) • BNSS 35 Notice",
            subSections = "85, 86",
            category = "Offences Against Women",
            offenseMeta = "Cognizable • Non-Bailable • JMFC • Up to 3 yrs + Fine",
            title = LocalizedText(
                en = "Cruelty by Husband or Relatives",
                bn = "স্বামী বা আত্মীয়দের দ্বারা নিষ্ঠুরতা",
                hi = "पति या उसके रिश्तेदारों द्वारा क्रूरता",
            ),
            summary = LocalizedText(
                en = "Punishes physical/mental cruelty or dowry harassment against a married woman up to 3 years imprisonment and fine.",
                bn = "বিবাহিত নারীর ওপর শারীরিক বা মানসিক নিষ্ঠুরতা বা পণের দাবিতে নির্যাতনের জন্য ৩ বছর পর্যন্ত কারাদণ্ড ও জরিমানা।",
                hi = "विवाहित महिला के प्रति शारीरिक/मानसिक क्रूरता या दहेज उत्पीड़न के लिए 3 वर्ष तक कारावास एवं जुर्माना।",
            ),
            details = LocalizedText(
                en = "IPC 498A is split into two sections in BNS: Section 85 (offence & punishment) and Section 86 (definition of 'cruelty'). Because maximum imprisonment is 3 years, police must strictly follow Arnesh Kumar guidelines and issue a Notice of Appearance under BNSS Section 35(3) (formerly CrPC 41A) before arrest.",
                bn = "পূর্বের IPC ৪৯৮A-কে BNS-এ দুটি ধারায় ভাগ করা হয়েছে: ধারা ৮৫ (অপরাধ ও সাজা) এবং ধারা ৮৬ ('নিষ্ঠুরতা'-র সংজ্ঞা)। সাজা সর্বোচ্চ ৩ বছর হওয়ায় গ্রেপ্তারের আগে Arnesh Kumar নির্দেশনা অনুযায়ী BNSS ধারা ৩৫(৩) (পূর্বের ৪১A)-এর নোটিশ দেওয়া বাধ্যতামূলক।",
                hi = "पूर्व IPC 498A को BNS में दो धाराओं में बांटा गया है: धारा 85 (दंड) और धारा 86 ('क्रूरता' की परिभाषा)। गिरफ्तारी से पूर्व BNSS धारा 35(3) का नोटिस अनिवार्य है।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Arnesh Kumar v. State of Bihar",
                    citation = "(2014) 8 SCC 273",
                    principle = LocalizedText(
                        en = "No automatic arrest in offences punishable up to 7 years; police must issue Section 41A CrPC (now BNSS 35(3)) notice and record reasons.",
                        bn = "৭ বছর পর্যন্ত সাজাযোগ্য মামলায় স্বয়ংক্রিয় গ্রেপ্তার নিষিদ্ধ; আগে নোটিশ দিতে হবে এবং গ্রেপ্তারের কারণ লিপিবদ্ধ করতে হবে।",
                        hi = "7 वर्ष तक की सजा वाले अपराधों में स्वचालित गिरफ्तारी पर रोक; पूर्व नोटिस अनिवार्य।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bns_111",
            newCode = NewLawCode.BNS,
            newSection = "111",
            oldCode = "IPC",
            oldSection = "New Section",
            relatedCrossRefs = "Related to IPC 120B (BNS 61) • MCOCA-like provision",
            subSections = "111(1) to 111(7)",
            category = "Organized Crime",
            offenseMeta = "Cognizable • Non-Bailable • Min 5 yrs to Life / Death",
            title = LocalizedText(
                en = "Organised Crime (Syndicate Offences)",
                bn = "সংগঠিত অপরাধ (সিন্ডিকেট অপরাধ)",
                hi = "संगठित अपराध (सिंडिकेट अपराध)",
            ),
            summary = LocalizedText(
                en = "Brand-new BNS provision targeting continuing unlawful activity by crime syndicates (kidnapping, extortion, cybercrime, land grabbing, trafficking).",
                bn = "BNS-এর সম্পূর্ণ নতুন ধারা: অপরাধী সিন্ডিকেট কর্তৃক ধারাবাহিক অবৈধ কার্যকলাপ (অপহরণ, চাঁদাবাজি, সাইবার অপরাধ, জমি দখল, পাচার) দমনে কঠোর সাজা।",
                hi = "BNS में नया प्रावधान: अपराध सिंडिकेट द्वारा निरंतर गैरकानूनी गतिविधि (अपहरण, जबरन वसूली, साइबर अपराध आदि) पर कठोर दंड।",
            ),
            details = LocalizedText(
                en = "Covers any continuing unlawful activity (2+ charge sheets filed in preceding 10 years taken cognizance of by Court) undertaken by a member of a syndicate for economic or pecuniary benefit. Sub-sections punish commission (death/life if death results, else 5 yrs to life), abetment, harbouring, and possessing proceeds of organised crime.",
                bn = "গত ১০ বছরে আদালতে গৃহীত ২টি বা ততোধিক চার্জশিট থাকা সিন্ডিকেট কার্যকলাপকে সংগঠিত অপরাধ ধরা হয়। মৃত্যু ঘটলে মৃত্যুদণ্ড বা যাবজ্জীবন, অন্যথায় ৫ বছর থেকে যাবজ্জীবন ও জরিমানা।",
                hi = "पिछले 10 वर्षों में 2 या अधिक चार्जशीट वाले सिंडिकेट की आर्थिक लाभ हेतु गैरकानूनी गतिविधि इसमें आती है।",
            ),
        ),
        LawSectionEntry(
            id = "bns_152",
            newCode = NewLawCode.BNS,
            newSection = "152",
            oldCode = "IPC",
            oldSection = "124A (Replaced)",
            relatedCrossRefs = "Art. 19(1)(a) & 19(2) Constitution • UAPA cross-check",
            subSections = "152",
            category = "Offences Against State",
            offenseMeta = "Cognizable • Non-Bailable • Sessions Court • Life or up to 7 yrs + Fine",
            title = LocalizedText(
                en = "Acts Endangering Sovereignty, Unity & Integrity",
                bn = "ভারতের সার্বভৌমত্ব, ঐক্য ও অখণ্ডতা বিপন্নকারী কাজ",
                hi = "भारत की संप्रभुता, एकता और अखंडता को खतरे में डालने वाले कार्य",
            ),
            summary = LocalizedText(
                en = "Replaces IPC 124A (Sedition) with a narrower offence focusing on secession, armed rebellion, or subversive activities.",
                bn = "পূর্বের রাষ্ট্রদ্রোহ (IPC ১২৪A) বাতিল করে বিচ্ছিন্নতাবাদ, সশস্ত্র বিদ্রোহ বা নাশকতামূলক কাজের ওপর ভিত্তি করে নতুন ধারা ১৫২ আনা হয়েছে।",
                hi = "पूर्व राजद्रोह (IPC 124A) को हटाकर अलगाव, सशस्त्र विद्रोह व विध्वंसक गतिविधियों से संबंधित धारा 152 लाई गई है।",
            ),
            details = LocalizedText(
                en = "Explanation explicitly protects lawful criticism of Government measures or administrative actions aimed at obtaining alteration by lawful means, provided it does not excite secession or armed rebellion.",
                bn = "ব্যাখ্যায় স্পষ্ট বলা হয়েছে যে সরকারের নীতি বা প্রশাসনিক কাজের বৈধ সমালোচনা অপরাধ নয়, যতক্ষণ না তা বিচ্ছিন্নতাবাদ বা সশস্ত্র বিদ্রোহকে উসকানি দেয়।",
                hi = "स्पष्टीकरण के अनुसार कानूनी तरीकों से सरकार की नीतियों की आलोचना अपराध नहीं है।",
            ),
        ),
        LawSectionEntry(
            id = "bns_303",
            newCode = NewLawCode.BNS,
            newSection = "303",
            oldCode = "IPC",
            oldSection = "378 / 379",
            relatedCrossRefs = "BNS 304 (Snatching) • BNS 305 (Dwelling Theft)",
            subSections = "303(1), 303(2)",
            category = "Property Offences",
            offenseMeta = "Cognizable • Non-Bailable • Up to 3 yrs / Community Service (< ₹5,000 first offence)",
            title = LocalizedText(
                en = "Theft (with Community Service Reform)",
                bn = "চুরি (সামাজিক সেবামূলক সজার নতুন বিধান)",
                hi = "चोरी (सामुदायिक सेवा दंड का नया प्रावधान)",
            ),
            summary = LocalizedText(
                en = "Merges IPC 378 & 379; first-time petty theft below ₹5,000 where property is returned may be punished with community service.",
                bn = "পূর্বের IPC ৩৭৮ ও ৩৭৯ একত্রিত হয়েছে; প্রথমবার ₹৫,০০০-এর কম মূল্যের চুরি এবং সম্পত্তি ফেরত দিলে 'কমিউনিটি সার্ভিস' বা সামাজিক সেবামূলক সাজার সুযোগ।",
                hi = "पूर्व IPC 378 व 379 का विलय; पहली बार ₹5,000 से कम की चोरी में संपत्ति लौटाने पर सामुदायिक सेवा की सजा।",
            ),
            details = LocalizedText(
                en = "303(1) defines theft; 303(2) provides punishment (up to 3 years or fine or both; repeat offence 1–5 years). Separate new section BNS 304 creates 'Snatching' as a distinct offence punishable up to 3 years.",
                bn = "৩০৩(১) সংজ্ঞা ও ৩০৩(২) শাস্তি নির্ধারণ করে (পুনরাবৃত্তিতে ১–৫ বছর সাজা)। নতুন ধারা BNS ৩০৪-এ ছিনতাই (Snatching)-কে আলাদা অপরাধ হিসেবে অন্তর্ভুক্ত করা হয়েছে।",
                hi = "303(1) परिभाषा और 303(2) दंड देता है। छिनैती (Snatching) के लिए नई धारा BNS 304 जोड़ी गई है।",
            ),
        ),
        LawSectionEntry(
            id = "bns_316",
            newCode = NewLawCode.BNS,
            newSection = "316",
            oldCode = "IPC",
            oldSection = "405 / 406 / 409",
            relatedCrossRefs = "BNS 318 (IPC 420 Cheating) • Contract Act 1872",
            subSections = "316(1) to 316(5)",
            category = "Property Offences",
            offenseMeta = "Cognizable • Non-Bailable • Up to 5 yrs / 7 yrs / Life",
            title = LocalizedText(
                en = "Criminal Breach of Trust",
                bn = "অপরাধমূলক বিশ্বাসভঙ্গ",
                hi = "आपराधिक न्यासभंग",
            ),
            summary = LocalizedText(
                en = "Consolidates IPC 405–409 in one section: entrustment + dishonest misappropriation/conversion.",
                bn = "পূর্বের IPC ৪০৫–৪০৯ একটি ধারায় একত্রিত: গচ্ছিত সম্পত্তির অসাধু আত্মসাৎ বা অপব্যবহার।",
                hi = "पूर्व IPC 405–409 को एक धारा में समेकित किया गया: अमानत में बेईमानी या दुरुपयोग।",
            ),
            details = LocalizedText(
                en = "316(2) general CBT (IPC 406, now up to 5 yrs + fine). 316(3) carrier/wharfinger (IPC 407). 316(4) clerk/servant (IPC 408). 316(5) public servant/banker/merchant/agent (IPC 409, up to life or 10 yrs + fine). Courts distinguish CBT (entrustment) from Cheating (deception from inception).",
                bn = "৩১৬(২) সাধারণ বিশ্বাসভঙ্গ (৫ বছর পর্যন্ত সাজা)। ৩১৬(৫) সরকারি কর্মচারী/ব্যাংকার/এজেন্ট কর্তৃক বিশ্বাসভঙ্গ (যাবজ্জীবন বা ১০ বছর পর্যন্ত)। মনে রাখুন: বিশ্বাসভঙ্গ ও প্রতারণার (BNS ৩১৮) একসাথে চার্জ দেওয়া সাধারণত আইনসম্মত নয়।",
                hi = "316(2) सामान्य न्यासभंग (5 वर्ष तक), 316(5) लोक सेवक/बैंकर हेतु (आजीवन या 10 वर्ष)। न्यासभंग और धोखाधड़ी (BNS 318) के तत्व भिन्न हैं।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Delhi Race Club (1940) Ltd. v. State of UP",
                    citation = "2024 INSC 626",
                    principle = LocalizedText(
                        en = "Reaffirmed that criminal breach of trust and cheating cannot coexist on the very same set of facts.",
                        bn = "একই ঘটনার ভিত্তিতে অপরাধমূলক বিশ্বাসভঙ্গ এবং প্রতারণা উভয় অপরাধ একসাথে প্রয়োগ করা যায় না।",
                        hi = "एक ही तथ्यों पर आपराधिक न्यासभंग और धोखाधड़ी दोनों एक साथ नहीं चल सकते।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bns_318",
            newCode = NewLawCode.BNS,
            newSection = "318",
            oldCode = "IPC",
            oldSection = "415 / 420",
            relatedCrossRefs = "BNS 316 (IPC 406) • NI Act 138 • BNSS 35(3)",
            subSections = "318(1) to 318(4)",
            category = "Property Offences",
            offenseMeta = "Cognizable • Non-Bailable • Up to 3 / 5 / 7 yrs + Fine",
            title = LocalizedText(
                en = "Cheating & Dishonestly Inducing Delivery of Property",
                bn = "প্রতারণা ও অসাধুভাবে সম্পত্তি আদায়",
                hi = "छल एवं बेईमानी से संपत्ति परिदत्त करने के लिए उत्प्रेरित करना",
            ),
            summary = LocalizedText(
                en = "Consolidates IPC 415–420; sub-section 318(4) is the exact replacement for the widely used IPC Section 420.",
                bn = "পূর্বের IPC ৪১৫–৪২০ একত্রিত; উপধারা ৩১৮(৪) হলো বহুল ব্যবহৃত IPC ৪২০ ধারার সরাসরি প্রতিরূপ (৭ বছর পর্যন্ত সাজা + জরিমানা)।",
                hi = "पूर्व IPC 415–420 का विलय; उपधारा 318(4) पूर्व IPC धारा 420 का प्रत्यक्ष प्रतिरूप है (7 वर्ष तक सजा + जुर्माना)।",
            ),
            details = LocalizedText(
                en = "318(1) defines cheating. 318(2) general cheating (up to 3 yrs, formerly IPC 417). 318(3) cheating with knowledge of wrongful loss (up to 5 yrs, formerly IPC 418). 318(4) cheating and dishonestly inducing delivery of property (up to 7 yrs + fine, formerly IPC 420). Mere breach of contract without fraudulent intention at the inception does not attract 318(4).",
                bn = "৩১৮(১) সংজ্ঞা, ৩১৮(২) সাধারণ প্রতারণা (৩ বছর), ৩১৮(৩) ক্ষতি জানলেও প্রতারণা (৫ বছর), এবং ৩১৮(৪) সম্পত্তি আদায়ের উদ্দেশ্যে প্রতারণা (৭ বছর + জরিমানা)। চুক্তির শুরুতে প্রতারণার অভিপ্রায় না থাকলে কেবল চুক্তিভঙ্গকে ৩১৮(৪) বলা যায় না।",
                hi = "318(1) परिभाषा, 318(2) सामान्य छल (3 वर्ष), 318(3) (5 वर्ष), 318(4) संपत्ति हेतु छल (7 वर्ष + जुर्माना)।",
            ),
        ),
        LawSectionEntry(
            id = "bns_336",
            newCode = NewLawCode.BNS,
            newSection = "336",
            oldCode = "IPC",
            oldSection = "463 / 465 / 468",
            relatedCrossRefs = "BNS 338 (IPC 467 Valuable Security) • BNS 340 (IPC 471 Forged Doc)",
            subSections = "336(1) to 336(4)",
            category = "Document Offences",
            offenseMeta = "336(3): Cognizable • Non-Bailable • Up to 7 yrs + Fine",
            title = LocalizedText(
                en = "Forgery (Incl. Forgery for Purpose of Cheating)",
                bn = "জালিয়াতি (প্রতারণার উদ্দেশ্যে জাল নথি তৈরি)",
                hi = "कूट रचना (छल के प्रयोजन से फर्जी दस्तावेज बनाना)",
            ),
            summary = LocalizedText(
                en = "Covers making false documents/electronic records (IPC 463), general forgery (336(2) ↔ IPC 465), and forgery for cheating (336(3) ↔ IPC 468).",
                bn = "ভুয়া নথি বা ইলেকট্রনিক রেকর্ড তৈরি, সাধারণ জালিয়াতি (৩৩৬(২) ↔ IPC ৪৬৫), প্রতারণার উদ্দেশ্যে জালিয়াতি (৩৩৬(৩) ↔ IPC ৪৬৮) ও মানহানির উদ্দেশ্যে জালিয়াতি (৩৩৬(৪))।",
                hi = "फर्जी दस्तावेज़/इलेक्ट्रॉनिक रिकॉर्ड बनाना: सामान्य कूट रचना 336(2) और छल हेतु कूट रचना 336(3)।",
            ),
            details = LocalizedText(
                en = "Always pair with BNS 335 (making a false document, IPC 464), BNS 338 (forgery of valuable security/will, IPC 467 — up to life/10 yrs), and BNS 340 (using as genuine a forged document, IPC 471).",
                bn = "এটির সাথে BNS ৩৩৫ (ভুয়া নথি তৈরি, IPC ৪৬৪), BNS ৩৩৮ (মূল্যবান জামানত/উইল জালিয়াতি, IPC ৪৬৭) এবং BNS ৩৪০ (জাল নথি আসল হিসেবে ব্যবহার, IPC ৪৭১) মিলিয়ে দেখবেন।",
                hi = "इसे BNS 335, 338 (मूल्यवान प्रतिभूति/वसीयत) और 340 (फर्जी दस्तावेज का उपयोग) के साथ पढ़ा जाता है।",
            ),
        ),
        LawSectionEntry(
            id = "bns_351",
            newCode = NewLawCode.BNS,
            newSection = "351",
            oldCode = "IPC",
            oldSection = "503 / 506",
            relatedCrossRefs = "BNS 352 (IPC 504 Intentional Insult)",
            subSections = "351(1) to 351(4)",
            category = "Public Peace & Safety",
            offenseMeta = "Generally Non-Cognizable • Bailable • 2 yrs (351(3): up to 7 yrs)",
            title = LocalizedText(
                en = "Criminal Intimidation (Threats)",
                bn = "অপরাধমূলক ভীতিপ্রদর্শন (হুমকি)",
                hi = "आपराधिक अभित्रास (धमकी देना)",
            ),
            summary = LocalizedText(
                en = "Replaces IPC 503 & 506; threat of death, grievous hurt, or destruction of property attracts up to 7 years under sub-section 351(3).",
                bn = "পূর্বের IPC ৫০৩ ও ৫০৬-এর প্রতিরূপ; প্রাণনাশ, গুরুতর আঘাত বা সম্পত্তি ধ্বংসের হুমকি দিলে উপধারা ৩৫১(৩) অনুযায়ী ৭ বছর পর্যন্ত সাজা।",
                hi = "पूर्व IPC 503 और 506 के स्थान पर; मृत्यु/घोर उपहति की धमकी पर उपधारा 351(3) में 7 वर्ष तक दंड।",
            ),
            details = LocalizedText(
                en = "Sub-section 351(1) defines criminal intimidation. 351(2) punishment up to 2 yrs + fine. 351(3) aggravated threats (death/grievous hurt/fire) up to 7 yrs. 351(4) anonymous communication.",
                bn = "উপধারা ৩৫১(১) সংজ্ঞা, ৩৫১(২) সাধারণ হুমকি (২ বছর), ৩৫১(৩) গুরুতর হুমকি (৭ বছর), এবং ৩৫১(৪) বেনামী হুমকি (অতিরিক্ত ২ বছর)।",
                hi = "उपधारा 351(1) परिभाषा, 351(2) (2 वर्ष), 351(3) (7 वर्ष), 351(4) गुमनाम धमकी।",
            ),
        ),
        LawSectionEntry(
            id = "bns_356",
            newCode = NewLawCode.BNS,
            newSection = "356",
            oldCode = "IPC",
            oldSection = "499 / 500",
            relatedCrossRefs = "Art. 19(2) Constitution • Community Service option",
            subSections = "356(1) to 356(4)",
            category = "Defamation",
            offenseMeta = "Non-Cognizable • Bailable • Compoundable • Up to 2 yrs / Fine / Community Service",
            title = LocalizedText(
                en = "Defamation",
                bn = "মানহানি",
                hi = "मानहानि",
            ),
            summary = LocalizedText(
                en = "Merges IPC 499–502 with 10 exceptions intact; adds 'community service' as an alternative sentence.",
                bn = "পূর্বের IPC ৪৯৯–৫০২ একত্রিত (১০টি ব্যতিক্রমসহ); বিকল্প শাস্তি হিসেবে 'সামাজিক সেবা' (Community Service) যুক্ত হয়েছে।",
                hi = "पूर्व IPC 499–502 का विलय; वैकल्पिक सजा के रूप में 'सामुदायिक सेवा' जोड़ी गई है।",
            ),
            details = LocalizedText(
                en = "356(1) defines defamation with 4 explanations and 10 statutory exceptions (truth for public good, fair comment, privilege). 356(2) punishment up to 2 years simple imprisonment, or fine, or both, or community service.",
                bn = "উপধারা ৩৫৬(১)-এ মানহানির সংজ্ঞা, ৪টি ব্যাখ্যা এবং ১০টি ব্যতিক্রম (জনস্বার্থে সত্য প্রকাশ, সৎ সমালোচনা ইত্যাদি) রয়েছে।",
                hi = "उपधारा 356(1) में परिभाषा और 10 अपवाद हैं; 356(2) में 2 वर्ष तक सादा कारावास या जुर्माना या सामुदायिक सेवा।",
            ),
        ),

        // ==================== BNSS 2023 <-> CrPC 1973 (with IPC/BNS cross-notes) ====================
        LawSectionEntry(
            id = "bnss_35",
            newCode = NewLawCode.BNSS,
            newSection = "35",
            oldCode = "CrPC",
            oldSection = "41 / 41A",
            relatedCrossRefs = "Applies to IPC/BNS offences up to 7 yrs (e.g. BNS 85/318)",
            subSections = "35(1) to 35(7)",
            category = "Arrest & Bail",
            offenseMeta = "Mandatory Safeguard • DSP Permission for elderly/infirm (< 3 yrs)",
            title = LocalizedText(
                en = "When Police May Arrest Without Warrant & Notice",
                bn = "পরোয়ানা ছাড়া গ্রেপ্তার ও উপস্থিতির নোটিশ",
                hi = "बिना वारंट गिरफ्तारी और उपस्थिति का नोटिस",
            ),
            summary = LocalizedText(
                en = "Combines CrPC 41 & 41A; adds sub-section 35(7) requiring DSP-level permission before arresting infirm or 60+ persons in offences < 3 yrs.",
                bn = "পূর্বের CrPC ৪১ ও ৪১A একত্রিত; উপধারা ৩৫(৭)-এ নতুন বিধান: ৬০ বছরের বেশি বয়সী বা অসুস্থ ব্যক্তিকে ৩ বছরের কম সাজার মামলায় গ্রেপ্তারে DSP-র পূর্বানুমতি লাগবে।",
                hi = "पूर्व CrPC 41 व 41A का विलय; उपधारा 35(7) के तहत 60+ या अशक्त व्यक्ति को 3 वर्ष से कम सजा वाले मामलों में गिरफ्तारी हेतु DSP की अनुमति अनिवार्य।",
            ),
            details = LocalizedText(
                en = "BNSS 35(3) replaces CrPC 41A notice of appearance. Crucial for defending clients in BNS 85 (IPC 498A), BNS 318(4) (IPC 420), and BNS 115/117 cases. Failure to comply with 35(3) entitles accused to bail/protection as held in Arnesh Kumar and Satender Kumar Antil.",
                bn = "BNSS ৩৫(৩) পূর্বের CrPC ৪১A নোটিশের স্থলাভিষিক্ত। BNS ৮৫ (৪৯৮A), ৩১৮(৪) (৪২০) ইত্যাদি মামলায় জামিন ও সুরক্ষায় এটি অত্যন্ত গুরুত্বপূর্ণ।",
                hi = "BNSS 35(3) पूर्व CrPC 41A का स्थान लेता है। Arnesh Kumar और Satender Kumar Antil के दिशानिर्देश अभी भी लागू हैं।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Satender Kumar Antil v. CBI",
                    citation = "(2022) 10 SCC 51",
                    principle = LocalizedText(
                        en = "Categorized offences and held that violation of CrPC 41/41A (now BNSS 35) entitles the accused to bail.",
                        bn = "ধারা ৪১/৪১A (বর্তমান BNSS ৩৫) লঙ্ঘিত হলে অভিযুক্ত ব্যক্তি জামিন পাওয়ার অধিকারী হন।",
                        hi = "धारा 41/41A (अब BNSS 35) के उल्लंघन पर आरोपी जमानत का हकदार होता है।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bnss_105",
            newCode = NewLawCode.BNSS,
            newSection = "105",
            oldCode = "CrPC",
            oldSection = "New Section",
            relatedCrossRefs = "Search & Seizure • BSA 63 Electronic Evidence",
            subSections = "105",
            category = "Investigation",
            offenseMeta = "Mandatory Audio-Video Recording • 48-hr Forwarding to Magistrate",
            title = LocalizedText(
                en = "Recording of Search & Seizure by Audio-Video",
                bn = "তল্লাশি ও জব্দের বাধ্যতামূলক অডিও-ভিডিও রেকর্ডিং",
                hi = "तलाशी एवं जब्ती की अनिवार्य ऑडियो-वीडियो रिकॉर्डिंग",
            ),
            summary = LocalizedText(
                en = "Requires police to videograph searches/seizures (preferably on mobile phone) and forward the recording within 48 hours to the Magistrate.",
                bn = "তল্লাশি ও জব্দ তালিকা তৈরির প্রক্রিয়া বাধ্যতামূলকভাবে অডিও-ভিডিও রেকর্ড করে ৪৮ ঘণ্টার মধ্যে ম্যাজিস্ট্রেটের কাছে পাঠাতে হবে।",
                hi = "तलाशी और जब्ती की कार्यवाही की ऑडियो-वीडियो रिकॉर्डिंग करके 48 घंटे के भीतर मजिस्ट्रेट को भेजना अनिवार्य है।",
            ),
            details = LocalizedText(
                en = "Protects against planted recovery in NDPS, Arms Act, and BNS theft/robbery/murder trials. During cross-examination of the IO, advocates should verify compliance with BNSS 105 and electronic certificate under BSA 63.",
                bn = "জেরা (Cross-examination)-র সময় আইনজীবীরা BNSS ১০৫ মানা হয়েছে কিনা এবং BSA ৬৩ সার্টিফিকেট সংযুক্ত আছে কিনা তা যাচাই করবেন।",
                hi = "जिरह के दौरान अधिवक्ता BNSS 105 के अनुपालन और BSA 63 प्रमाणपत्र की जांच करें।",
            ),
        ),
        LawSectionEntry(
            id = "bnss_144",
            newCode = NewLawCode.BNSS,
            newSection = "144",
            oldCode = "CrPC",
            oldSection = "125",
            relatedCrossRefs = "Family Law • PWDVA 2005 • Hindu Marriage Act 24/25",
            subSections = "144(1) to 144(5)",
            category = "Maintenance",
            offenseMeta = "Summary Remedy • Family Court / JMFC • Interim Maintenance",
            title = LocalizedText(
                en = "Order for Maintenance of Wives, Children & Parents",
                bn = "স্ত্রী, সন্তান ও পিতা-মাতার ভরণপোষণ",
                hi = "पत्नी, संतान एवं माता-पिता के भरण-पोषण का आदेश",
            ),
            summary = LocalizedText(
                en = "Direct replacement of CrPC Section 125 for speedy monthly maintenance & interim maintenance.",
                bn = "পূর্বের CrPC ১২৫ ধারার সরাসরি প্রতিরূপ; স্ত্রী, নাবালক/অক্ষম সন্তান এবং বৃদ্ধ পিতা-মাতার দ্রুত মাসিক ও অন্তর্বর্তীকালীন ভরণপোষণ।",
                hi = "पूर्व CrPC धारा 125 का प्रत्यक्ष प्रतिरूप; मासिक एवं अंतरिम भरण-पोषण का त्वरित उपाय।",
            ),
            details = LocalizedText(
                en = "Includes divorced wife who has not remarried. Under Rajnesh v. Neha guidelines, both parties must file comprehensive Assets & Liabilities affidavits. Interim maintenance application is normally decided within 60 days.",
                bn = "পুনর্বিবাহ না করা তালাকপ্রাপ্তা স্ত্রীও অন্তর্ভুক্ত। Rajnesh v. Neha রায় অনুযায়ী উভয় পক্ষকে সম্পদ ও দায়ের হলফনামা (Assets & Liabilities Affidavit) জমা দিতে হয়।",
                hi = "Rajnesh v. Neha निर्णय के अनुसार दोनों पक्षों को अपनी संपत्ति और देनदारियों का शपथपत्र दाखिल करना होता है।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Rajnesh v. Neha",
                    citation = "(2021) 2 SCC 324",
                    principle = LocalizedText(
                        en = "Mandatory disclosure affidavits; maintenance payable from the date of filing the application; overlapping jurisdictions must be adjusted.",
                        bn = "সম্পদ ও আয়ের হলফনামা বাধ্যতামূলক; আবেদন করার তারিখ থেকেই ভরণপোষণ প্রদেয় হবে।",
                        hi = "संपत्ति शपथपत्र अनिवार्य; भरण-पोषण आवेदन दाखिल करने की तिथि से देय होगा।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bnss_173",
            newCode = NewLawCode.BNSS,
            newSection = "173",
            oldCode = "CrPC",
            oldSection = "154",
            relatedCrossRefs = "Zero FIR • e-FIR • Preliminary Enquiry (3–7 yrs) • BNS Offences",
            subSections = "173(1) to 173(4)",
            category = "FIR & Investigation",
            offenseMeta = "Mandatory FIR • Zero FIR • e-FIR signed within 3 days",
            title = LocalizedText(
                en = "Information in Cognizable Cases (FIR, Zero FIR & e-FIR)",
                bn = "ধর্তব্য অপরাধে তথ্য (FIR, জিরো FIR ও ই-FIR)",
                hi = "संज्ञेय मामलों में सूचना (FIR, जीरो FIR एवं ई-FIR)",
            ),
            summary = LocalizedText(
                en = "Replaces CrPC 154; gives statutory recognition to Zero FIR (irrespective of area) and e-FIR (signed within 3 days), plus preliminary enquiry for 3–7 yr offences.",
                bn = "পূর্বের CrPC ১৫৪-এর স্থলাভিষিক্ত; জিরো FIR এবং ই-FIR (৩ দিনের মধ্যে স্বাক্ষর) আইনি স্বীকৃতি পেয়েছে। ৩–৭ বছর সাজাযোগ্য অপরাধে DSP-র অনুমতিক্রমে ১৪ দিনের প্রাথমিক তদন্তের সুযোগ।",
                hi = "पूर्व CrPC 154 के स्थान पर; जीरो FIR और ई-FIR को कानूनी मान्यता, तथा 3–7 वर्ष की सजा वाले मामलों में प्रारंभिक जांच का विकल्प।",
            ),
            details = LocalizedText(
                en = "Sub-section 173(4) replaces CrPC 154(3): if police refuse to lodge FIR, informant may approach the SP/DCP before filing a Magistrate application under BNSS 175(3) (formerly CrPC 156(3)).",
                bn = "উপধারা ১৭৩(৪) পূর্বের ১৫৪(৩)-এর প্রতিরূপ: থানা FIR না নিলে SP-র কাছে লিখিত অভিযোগ করে তারপর BNSS ১৭৫(৩) (পূর্বের ১৫৬(৩))-এ ম্যাজিস্ট্রেটের কাছে আবেদন করা যায়।",
                hi = "उपधारा 173(4) पूर्व 154(3) के समान है; पुलिस द्वारा मना करने पर SP को आवेदन देकर BNSS 175(3) में न्यायालय जाया जा सकता है।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Lalita Kumari v. Govt. of UP",
                    citation = "(2014) 2 SCC 1",
                    principle = LocalizedText(
                        en = "Registration of FIR is mandatory if information discloses commission of a cognizable offence.",
                        bn = "তথ্য থেকে ধর্তব্য অপরাধ প্রকাশ পেলে FIR নথিভুক্ত করা পুলিশের জন্য বাধ্যতামূলক।",
                        hi = "संज्ञेय अपराध की सूचना प्राप्त होने पर FIR दर्ज करना अनिवार्य है।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bnss_187",
            newCode = NewLawCode.BNSS,
            newSection = "187",
            oldCode = "CrPC",
            oldSection = "167",
            relatedCrossRefs = "Default Bail (60/90 days) • Police Remand in tranches",
            subSections = "187(1) to 187(11)",
            category = "Investigation",
            offenseMeta = "Default Bail Indefeasible Right • Staggered 15-day Police Custody",
            title = LocalizedText(
                en = "Procedure When Investigation Cannot Be Completed in 24 Hours (Remand & Default Bail)",
                bn = "২৪ ঘণ্টায় তদন্ত শেষ না হলে রিমান্ড ও ডিফল্ট জামিন",
                hi = "24 घंटे में जांच पूरी न होने पर रिमांड एवं डिफ़ॉल्ट ज़मानत",
            ),
            summary = LocalizedText(
                en = "Replaces CrPC 167; preserves 60/90-day default bail while allowing 15-day police custody in parts during the first 40 or 60 days.",
                bn = "পূর্বের CrPC ১৬৭-এর স্থলাভিষিক্ত; ৬০/৯০ দিনের ডিফল্ট জামিন অক্ষুণ্ণ রেখে প্রথম ৪০ বা ৬০ দিনের মধ্যে ধাপে ধাপে ১৫ দিনের পুলিশ হেফাজতের অনুমতি।",
                hi = "पूर्व CrPC 167 के स्थान पर; 60/90 दिनों की डिफ़ॉल्ट जमानत बरकरार और प्रारंभिक 40/60 दिनों में किश्तों में 15 दिन की पुलिस रिमांड।",
            ),
            details = LocalizedText(
                en = "Default bail right accrues if charge sheet is not filed within 60 days (offences < 10 yrs) or 90 days (death, life, or ≥ 10 yrs). Must file a written default bail application before charge sheet is filed.",
                bn = "১০ বছরের কম সাজার ক্ষেত্রে ৬০ দিনে এবং মৃত্যু/যাবজ্জীবন/১০ বছরের বেশি সাজার ক্ষেত্রে ৯০ দিনে চার্জশিট না দিলে ডিফল্ট জামিনের অধিকার জন্মে।",
                hi = "60 या 90 दिनों में चार्जशीट दाखिल न होने पर आरोपी को डिफ़ॉल्ट जमानत का अधिकार प्राप्त होता है।",
            ),
        ),
        LawSectionEntry(
            id = "bnss_480_482",
            newCode = NewLawCode.BNSS,
            newSection = "480 / 482 / 483",
            oldCode = "CrPC",
            oldSection = "437 / 438 / 439",
            relatedCrossRefs = "Bail in BNS Non-Bailable Offences • Art. 21 Liberty",
            subSections = "480, 482(1)-(4), 483(1)-(3)",
            category = "Arrest & Bail",
            offenseMeta = "Regular Bail & Anticipatory Bail • First-time undertrial 1/3rd rule (BNSS 479)",
            title = LocalizedText(
                en = "Regular Bail & Anticipatory Bail",
                bn = "নিয়মিত জামিন ও আগাম জামিন",
                hi = "नियमित ज़मानत एवं अग्रिम ज़मानत",
            ),
            summary = LocalizedText(
                en = "BNSS 480 = CrPC 437 (Magistrate bail), BNSS 482 = CrPC 438 (Anticipatory bail), BNSS 483 = CrPC 439 (Sessions/HC special powers).",
                bn = "BNSS ৪৮০ = CrPC ৪৩৭ (ম্যাজিস্ট্রেট জামিন), BNSS ৪৮২ = CrPC ৪৩৮ (আগাম জামিন), BNSS ৪৮৩ = CrPC ৪৩৯ (সেশনস ও হাইকোর্টের বিশেষ জামিন ক্ষমতা)।",
                hi = "BNSS 480 = CrPC 437, BNSS 482 = CrPC 438 (अग्रिम जमानत), BNSS 483 = CrPC 439 (सत्र/उच्च न्यायालय जमानत)।",
            ),
            details = LocalizedText(
                en = "Note BNSS 479 (formerly CrPC 436A): first-time offenders who have undergone 1/3rd of maximum sentence as undertrial may be released on bond (exceptions apply for life/death & multiple cases). Anticipatory bail under BNSS 482 is governed by Sushila Aggarwal (no artificial time limit unless warranted).",
                bn = "বিশেষ দ্রষ্টব্য BNSS ৪৭৯: প্রথমবারের অভিযুক্ত বিচারাধীন বন্দি সর্বোচ্চ সাজার এক-তৃতীয়াংশ জেল খাটলে বন্ডে মুক্তি পেতে পারেন। আগাম জামিনে Sushila Aggarwal রায় অনুসারে সাধারণত নির্দিষ্ট সময়সীমা আরোপ করা হয় না।",
                hi = "BNSS 479 के अनुसार प्रथम बार के विचाराधीन बंदी अधिकतम सजा का एक-तिहाई पूर्ण करने पर मुचलके पर रिहा हो सकते हैं।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Sushila Aggarwal v. State (NCT of Delhi)",
                    citation = "(2020) 5 SCC 1",
                    principle = LocalizedText(
                        en = "Protection of anticipatory bail need not ordinarily be limited to a fixed period; it can continue till end of trial.",
                        bn = "আগাম জামিনের সুরক্ষা সাধারণত কোনো নির্দিষ্ট সময়ের মধ্যে সীমাবদ্ধ রাখা জরুরি নয়; বিচার শেষ হওয়া পর্যন্ত তা বহাল থাকতে পারে।",
                        hi = "अग्रिम ज़मानत की सुरक्षा सामान्यतः मुकदमे के अंत तक जारी रह सकती है।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bnss_528",
            newCode = NewLawCode.BNSS,
            newSection = "528",
            oldCode = "CrPC",
            oldSection = "482",
            relatedCrossRefs = "Quashing of FIR / BNS Proceedings • Art. 226/227 Constitution",
            subSections = "528",
            category = "High Court Powers",
            offenseMeta = "High Court Only • Quashing & Securing Ends of Justice",
            title = LocalizedText(
                en = "Inherent Powers of High Court (Quashing)",
                bn = "হাইকোর্টের অন্তর্নিহিত ক্ষমতা (FIR বাতিল)",
                hi = "उच्च न्यायालय की अंतर्निहित शक्तियां (FIR निरस्तीकरण)",
            ),
            summary = LocalizedText(
                en = "Exact replacement of CrPC Section 482 empowering High Courts to quash abusive criminal proceedings and secure ends of justice.",
                bn = "পূর্বের CrPC ৪৮২-এর সরাসরি প্রতিরূপ; ন্যায়বিচার নিশ্চিত করতে ও আইনের অপব্যবহার রোধে FIR বা মামলা বাতিল করার হাইকোর্টের ক্ষমতা।",
                hi = "पूर्व CrPC 482 का प्रत्यक्ष प्रतिरूप; न्याय के उद्देश्यों की पूर्ति और प्रक्रिया के दुरुपयोग को रोकने की उच्च न्यायालय की शक्ति।",
            ),
            details = LocalizedText(
                en = "Invoked to quash FIR/charge sheet where no prima facie offence is made out, allegations are civil disputes given criminal colour, or parties settle private non-heinous disputes (Gian Singh v. State of Punjab).",
                bn = "যেখানে কোনো প্রাথমিক অপরাধ প্রমাণিত হয় না, দেওয়ানি বিরোধকে ফৌজদারি রূপ দেওয়া হয়েছে, বা পক্ষদ্বয় আপস করেছে — সেখানে এই ধারা প্রয়োগ করা হয়।",
                hi = "जहां प्रथम दृष्टया कोई अपराध नहीं बनता या दीवानी विवाद को आपराधिक रंग दिया गया हो, वहां यह धारा प्रयुक्त होती है।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "State of Haryana v. Bhajan Lal",
                    citation = "1992 Supp (1) SCC 335",
                    principle = LocalizedText(
                        en = "Laid down 7 illustrative categories for quashing FIRs under inherent powers.",
                        bn = "FIR বাতিল করার ৭টি গুরুত্বপূর্ণ নির্দেশক মানদণ্ড নির্ধারণ করা হয়।",
                        hi = "FIR निरस्त करने के 7 प्रमुख आधार निर्धारित किए गए।",
                    ),
                ),
            ),
        ),

        // ==================== BSA 2023 <-> IEA 1872 (with IPC/BNS & CrPC/BNSS cross-notes) ====================
        LawSectionEntry(
            id = "bsa_22_23",
            newCode = NewLawCode.BSA,
            newSection = "22 / 23",
            oldCode = "IEA",
            oldSection = "24–27",
            relatedCrossRefs = "Applies to BNS Trials & BNSS 180/183 Statements",
            subSections = "22, 23(1), 23(2) & Proviso",
            category = "Confessions & Admissions",
            offenseMeta = "Bar on Police Confession • Recovery Fact Exception",
            title = LocalizedText(
                en = "Confession to Police & Discovery of Fact",
                bn = "পুলিশের কাছে স্বীকারোক্তি ও তথ্য উদ্ঘাটন (রিকভারি)",
                hi = "पुलिस के समक्ष संस्वीकृति एवं तथ्य की बरामदगी",
            ),
            summary = LocalizedText(
                en = "Confession made to police is inadmissible (BSA 23(1) ↔ IEA 25), except so much of information as leads distinctly to discovery of a fact (Proviso ↔ IEA 27).",
                bn = "পুলিশের কাছে দেওয়া স্বীকারোক্তি সাক্ষ্য হিসেবে অগ্রহণযোগ্য (BSA ২৩(১) ↔ IEA ২৫); তবে ওই তথ্যের ভিত্তিতে কোনো বস্তু/তথ্য উদ্ধার হলে কেবল সেই অংশটুকু প্রাসঙ্গিক (IEA ২৭)।",
                hi = "पुलिस को दी गई संस्वीकृति अमान्य है (BSA 23(1) ↔ IEA 25), सिवाय उस अंश के जिससे कोई नया तथ्य बरामद हो (IEA 27)।",
            ),
            details = LocalizedText(
                en = "BSA 22 consolidates IEA 24, 28, and 29. BSA 23(1) = IEA 25; BSA 23(2) = IEA 26; Proviso to 23(2) = IEA 27. Note: only the exact statement leading to discovery of a material object from a place exclusively known to the accused is admissible.",
                bn = "BSA ২২-এ পূর্বের IEA ২৪, ২৮ ও ২৯ একত্রিত। কেবলমাত্র অভিযুক্তের একক জ্ঞাত স্থান থেকে উদ্ধারের সাথে সরাসরি যুক্ত বক্তব্যটুকুই সাক্ষ্যে গ্রহণযোগ্য।",
                hi = "केवल उतना ही कथन ग्राह्य है जो आरोपी के विशिष्ट ज्ञान से किसी भौतिक वस्तु की बरामदगी की ओर ले जाए।",
            ),
        ),
        LawSectionEntry(
            id = "bsa_26",
            newCode = NewLawCode.BSA,
            newSection = "26",
            oldCode = "IEA",
            oldSection = "32",
            relatedCrossRefs = "Critical in BNS 103 (Murder) & BNS 80 (Dowry Death)",
            subSections = "26(a) to 26(h)",
            category = "Dying Declaration",
            offenseMeta = "Exception to Hearsay • Substantive Evidence",
            title = LocalizedText(
                en = "Dying Declaration & Statements of Dead Persons",
                bn = "মৃত্যুকালীন জবানবন্দি ও মৃত ব্যক্তির বক্তব্য",
                hi = "मृत्युकालीन कथन एवं मृत व्यक्ति के बयान",
            ),
            summary = LocalizedText(
                en = "Direct replacement of IEA Section 32; clause 26(a) makes statements regarding cause of death admissible as substantive evidence.",
                bn = "পূর্বের IEA ৩২-এর প্রতিরূপ; দফা ২৬(a) অনুযায়ী মৃত্যুর কারণ সংক্রান্ত মৃত ব্যক্তির বক্তব্য মূল সাক্ষ্য হিসেবে গ্রহণযোগ্য।",
                hi = "पूर्व IEA धारा 32 का प्रत्यक्ष प्रतिरूप; खंड 26(a) में मृत्यु के कारण संबंधी बयान सारवान साक्ष्य होता है।",
            ),
            details = LocalizedText(
                en = "Must inspire full confidence of being voluntary, truthful, and recorded in a fit state of mind (not necessarily by Magistrate, though Magistrate-recorded carries high weight).",
                bn = "মৃত্যুকালীন জবানবন্দি স্বেচ্ছায় ও সুস্থ মানসিক অবস্থায় দেওয়া হতে হবে; ম্যাজিস্ট্রেটের রেকর্ডকৃত হলে এর গুরুত্ব সর্বাধিক হয়।",
                hi = "कथन स्वैच्छिक, सत्य एवं स्वस्थ मानसिक स्थिति में होना चाहिए; मजिस्ट्रेट द्वारा दर्ज बयान अधिक विश्वसनीय माना जाता है।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Laxman v. State of Maharashtra",
                    citation = "(2002) 6 SCC 710",
                    principle = LocalizedText(
                        en = "Absence of a doctor's fitness certificate alone does not invalidate a dying declaration if the recorder is satisfied the declarant was fit.",
                        bn = "চিকিৎসকের ফিটনেস সার্টিফিকেট না থাকলেও যদি রেকর্ডকারী নিশ্চিত হন যে ব্যক্তি সুস্থ ছিলেন, তবে মৃত্যুকালীন জবানবন্দি বাতিল হয় না।",
                        hi = "डॉक्टर के प्रमाणपत्र के अभाव मात्र से मृत्युकालीन कथन अमान्य नहीं होता यदि दर्जकर्ता संतुष्ट हो।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bsa_61_63",
            newCode = NewLawCode.BSA,
            newSection = "61 / 63",
            oldCode = "IEA",
            oldSection = "65B",
            relatedCrossRefs = "CCTV, WhatsApp, Call Records, Emails • Schedule Certificate",
            subSections = "61, 63(1)-(5), Schedule",
            category = "Electronic Evidence",
            offenseMeta = "Primary Parity (61) • Mandatory Hash & Dual Certificate (63)",
            title = LocalizedText(
                en = "Admissibility of Electronic & Digital Records",
                bn = "ইলেকট্রনিক ও ডিজিটাল প্রমাণের গ্রহণযোগ্যতা (সার্টিফিকেট)",
                hi = "इलेक्ट्रॉनिक एवं डिजिटल अभिलेखों की ग्राह्यता",
            ),
            summary = LocalizedText(
                en = "Expands IEA 65B: gives electronic records equal legal status to paper documents (BSA 61) and mandates the Schedule certificate with hash value (BSA 63).",
                bn = "পূর্বের IEA ৬৫B-এর আধুনিক সংস্করণ: ইলেকট্রনিক রেকর্ডকে কাগজের নথির সমান মর্যাদা (BSA ৬১) ও হ্যাশ ভ্যালুসহ নির্ধারিত ফর্মে সার্টিফিকেট বাধ্যতামূলক (BSA ৬৩)।",
                hi = "पूर्व IEA 65B का अद्यतन रूप: डिजिटल रिकॉर्ड को कागजी दस्तावेज के बराबर दर्जा (BSA 61) और हैश वैल्यू सहित अनिवार्य प्रमाणपत्र (BSA 63)।",
            ),
            details = LocalizedText(
                en = "In BSA 63(4), the certificate format is explicitly prescribed in the Schedule — Part A signed by the person in charge of the device and Part B signed by an expert, mentioning the hash value algorithm (e.g. SHA-256). Crucial objection point in cybercrime, murder CCTV, and NI Act/WhatsApp cases.",
                bn = "BSA ৬৩(৪)-এর তফসিলে (Schedule) সার্টিফিকেটের নির্দিষ্ট ফর্ম দেওয়া আছে — পার্ট A (ডিভাইস পরিচালকের স্বাক্ষর) এবং পার্ট B (বিশেষজ্ঞের স্বাক্ষর ও SHA-256 হ্যাশ ভ্যালু)। CCTV বা হোয়াটসঅ্যাপ প্রমাণে এই সার্টিফিকেট ছাড়া আপত্তি তোলা যায়।",
                hi = "BSA 63(4) की अनुसूची में भाग A (उपकरण प्रभारी) व भाग B (विशेषज्ञ एवं हैश वैल्यू) प्रमाणपत्र का स्पष्ट प्रारूप दिया गया है।",
            ),
            judgments = listOf(
                JudgmentNote(
                    caseName = "Arjun Panditrao Khotkar v. Kailash Kushanrao Gorantyal",
                    citation = "(2020) 7 SCC 1",
                    principle = LocalizedText(
                        en = "Certificate under Section 65B(4) (now BSA 63(4)) is a mandatory condition precedent for admitting secondary electronic evidence.",
                        bn = "সেকেন্ডারি ইলেকট্রনিক প্রমাণ গ্রহণের জন্য ৬৫B(৪) (বর্তমান BSA ৬৩(৪)) সার্টিফিকেট বাধ্যতামূলক শর্ত।",
                        hi = "द्वितीयक इलेक्ट्रॉनिक साक्ष्य की ग्राह्यता के लिए धारा 65B(4) (अब BSA 63(4)) का प्रमाणपत्र अनिवार्य है।",
                    ),
                ),
            ),
        ),
        LawSectionEntry(
            id = "bsa_104_105",
            newCode = NewLawCode.BSA,
            newSection = "104 / 105",
            oldCode = "IEA",
            oldSection = "101 / 102",
            relatedCrossRefs = "Applies across Civil Suits, BNS Trials & NI Act 138",
            subSections = "104, 105, 106, 109",
            category = "Burden of Proof",
            offenseMeta = "Civil & Criminal Trials • Onus of Proof",
            title = LocalizedText(
                en = "Burden of Proof & On Whom Burden Lies",
                bn = "প্রমাণের ভার (Burden of Proof)",
                hi = "साबित करने का भार (Burden of Proof)",
            ),
            summary = LocalizedText(
                en = "He who asserts a fact must prove it (BSA 104 ↔ IEA 101); burden lies on the party who would fail if no evidence were given (BSA 105 ↔ IEA 102).",
                bn = "যিনি কোনো তথ্য দাবি করেন, তাকেই তা প্রমাণ করতে হয় (BSA ১০৪ ↔ IEA ১০১); কোনো সাক্ষ্য না দিলে যে পক্ষ হেরে যাবে, প্রমাণের ভার তার ওপর (BSA ১০৫ ↔ IEA ১০২)।",
                hi = "जो व्यक्ति तथ्य का अभिकथन करता है उसे ही सिद्ध करना होगा (BSA 104); साक्ष्य न देने पर जो पक्ष हारेगा, भार उसी पर होगा (BSA 105)।",
            ),
            details = LocalizedText(
                en = "Remember the golden courtroom distinction: legal burden of proof (BSA 104) never shifts, whereas evidentiary onus (BSA 105) shifts as evidence is led. In criminal trials, prosecution bears the burden beyond reasonable doubt, while accused claiming an exception (self-defence, insanity) invokes BSA 108 (IEA 105).",
                bn = "আইনগত প্রমাণের ভার (BSA ১০৪) কখনো বদলায় না, কিন্তু সাক্ষ্যগত দায় (BSA ১০৫) পর্যায়ক্রমে বদলায়। ফৌজদারি মামলায় আত্মরক্ষা বা উন্মত্ততার ব্যতিক্রম দাবি করলে প্রমাণ ভার BSA ১০৮ অনুযায়ী অভিযুক্তের ওপর পড়ে।",
                hi = "कानूनी भार (BSA 104) कभी नहीं बदलता, परंतु साक्ष्यिक दायित्व (BSA 105) साक्ष्य के अनुसार स्थानांतरित होता रहता है।",
            ),
        ),
        LawSectionEntry(
            id = "bsa_121",
            newCode = NewLawCode.BSA,
            newSection = "121",
            oldCode = "IEA",
            oldSection = "115",
            relatedCrossRefs = "Civil Title Suits • Tenancy • Promissory Estoppel",
            subSections = "121, 122",
            category = "Estoppel",
            offenseMeta = "Civil Evidence Rule • Tenant Estoppel (BSA 122)",
            title = LocalizedText(
                en = "Estoppel & Tenant's Estoppel",
                bn = "প্রতিবন্ধ (Estoppel) ও ভাড়াটিয়ার প্রতিবন্ধ",
                hi = "विबंध (Estoppel) एवं किरायेदार का विबंध",
            ),
            summary = LocalizedText(
                en = "A person who causes another to believe a thing is true and act upon it cannot later deny the truth of that thing.",
                bn = "কোনো ব্যক্তি অন্য কাউকে কোনো বিষয় সত্য বলে বিশ্বাস করিয়ে তার ভিত্তিতে কাজ করালে, পরে সেই ব্যক্তি তা অস্বীকার করতে পারবেন না।",
                hi = "यदि किसी व्यक्ति ने दूसरे को किसी बात के सत्य होने का विश्वास दिलाकर उस पर कार्य कराया हो, तो वह बाद में उससे मुकर नहीं सकता।",
            ),
            details = LocalizedText(
                en = "Replaces IEA 115. Paired with BSA 122 (IEA 116): a tenant during continuance of tenancy cannot deny the landlord's title at the beginning of tenancy — vital in eviction suits.",
                bn = "পূর্বের IEA ১১৫-এর প্রতিরূপ। BSA ১২২ (IEA ১১৬) অনুযায়ী ভাড়াটিয়া ভাড়া চলাকালীন বাড়িওয়ালার মালিকানা অস্বীকার করতে পারেন না — উচ্ছেদ মামলায় এটি অত্যন্ত গুরুত্বপূর্ণ।",
                hi = "BSA 122 (पूर्व IEA 116) के अनुसार किरायेदार, किरायेदारी के दौरान मकान मालिक के स्वामित्व से इनकार नहीं कर सकता।",
            ),
        ),
        LawSectionEntry(
            id = "bsa_140_148",
            newCode = NewLawCode.BSA,
            newSection = "140–149",
            oldCode = "IEA",
            oldSection = "135–146",
            relatedCrossRefs = "Trial Advocacy • Cross-Examination • BNSS Witness Rules",
            subSections = "142 (Order), 146 (Leading Qs), 149 (Cross-Exam)",
            category = "Witness Examination",
            offenseMeta = "Examination-in-Chief • Cross-Examination • Re-Examination",
            title = LocalizedText(
                en = "Examination & Cross-Examination of Witnesses",
                bn = "সাক্ষীদের জবানবন্দি ও জেরা (Cross-Examination)",
                hi = "साक्षियों की परीक्षा एवं प्रतिपरीक्षा (जिरह)",
            ),
            summary = LocalizedText(
                en = "Governs examination-in-chief, cross-examination (leading questions allowed under BSA 146 ↔ IEA 143), and testing witness credibility (BSA 149 ↔ IEA 146).",
                bn = "মুখ্য জবানবন্দি, জেরা (ইঙ্গিতমূলক প্রশ্ন BSA ১৪৬ অনুযায়ী অনুমোদিত) এবং সাক্ষীর সত্যতা ও বিশ্বাসযোগ্যতা যাচাই করার নিয়ম (BSA ১৪৯)।",
                hi = "मुख्य परीक्षा, जिरह (सूचक प्रश्न BSA 146 के तहत अनुमत) एवं साक्षी की विश्वसनीयता की जांच (BSA 149)।",
            ),
            details = LocalizedText(
                en = "Cross-examination need not be confined strictly to facts stated in examination-in-chief (BSA 143 ↔ IEA 138). Contradicting a witness with prior written statement (FIR/161/BNSS 180) is governed by BSA 148 (IEA 145). Indecent/scandalous questions are prohibited under BSA 154–155.",
                bn = "জেরা কেবল মুখ্য জবানবন্দির তথ্যেই সীমাবদ্ধ নয় (BSA ১৪৩)। পূর্বের লিখিত বক্তব্য বা FIR/১৬১ জবানবন্দির সাথে অমিল দেখানোর নিয়ম BSA ১৪৮ (IEA ১৪৫)-এ রয়েছে।",
                hi = "पूर्व लिखित बयान (FIR/BNSS 180) से विरोधाभास दिखाने की प्रक्रिया BSA 148 (पूर्व IEA 145) द्वारा संचालित होती है।",
            ),
        ),
    )

    fun search(
        query: String,
        codeFilter: NewLawCode? = null,
    ): List<LawSectionEntry> {
        val q = query.trim().lowercase()
        return allSections.filter { entry ->
            val matchesCode = codeFilter == null || entry.newCode == codeFilter
            if (!matchesCode) return@filter false
            if (q.isEmpty()) return@filter true
            entry.newSection.lowercase().contains(q) ||
                entry.oldSection.lowercase().contains(q) ||
                entry.oldCode.lowercase().contains(q) ||
                entry.newCode.code.lowercase().contains(q) ||
                entry.relatedCrossRefs.lowercase().contains(q) ||
                entry.subSections.lowercase().contains(q) ||
                entry.category.lowercase().contains(q) ||
                entry.title.matches(query) ||
                entry.summary.matches(query) ||
                entry.details.matches(query) ||
                entry.judgments.any { it.caseName.lowercase().contains(q) || it.citation.lowercase().contains(q) }
        }
    }
}
