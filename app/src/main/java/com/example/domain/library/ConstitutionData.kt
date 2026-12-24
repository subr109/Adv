package com.example.domain.library

/**
 * Offline trilingual (EN / BN / HI) Updated Constitution of India
 * (Bharatiya Sangbidhan / ভারতীয় সংবিধান / भारतीय संविधान) with key Articles & Amendments up to 106th.
 */
object ConstitutionData {

    val parts: List<String> = listOf(
        "All",
        "Preamble",
        "Part III • Fundamental Rights",
        "Part IV • DPSP & Duties",
        "Part V • Union & Supreme Court",
        "Part VI • States & High Courts",
        "Part XI–XX • Federal, Emergency & Amend",
    )

    val articles: List<ConstitutionArticle> = listOf(
        ConstitutionArticle(
            id = "const_preamble",
            articleNo = "Preamble",
            part = "Preamble",
            title = LocalizedText(
                en = "The Preamble (We, The People of India)",
                bn = "প্রস্তাবনা (আমরা, ভারতের জনগণ)",
                hi = "उद्देशिका / प्रस्तावना (हम, भारत के लोग)",
            ),
            summary = LocalizedText(
                en = "Declares India a Sovereign, Socialist, Secular, Democratic Republic securing Justice, Liberty, Equality, and Fraternity.",
                bn = "ভারতকে একটি সার্বভৌম, সমাজতান্ত্রিক, ধর্মনিরপেক্ষ, গণতান্ত্রিক সাধারণতন্ত্র হিসেবে ঘোষণা করে — ন্যায়, স্বাধীনতা, সাম্য ও ভ্রাতৃত্বের অঙ্গীকারসহ।",
                hi = "भारत को संपूर्ण प्रभुत्व-संपन्न, समाजवादी, पंथनिरपेक्ष, लोकतंत्रात्मक गणराज्य घोषित करती है।",
            ),
            details = LocalizedText(
                en = "WE, THE PEOPLE OF INDIA, having solemnly resolved to constitute India into a SOVEREIGN SOCIALIST SECULAR DEMOCRATIC REPUBLIC and to secure to all its citizens: JUSTICE (social, economic, political); LIBERTY (of thought, expression, belief, faith, worship); EQUALITY (of status and opportunity); and FRATERNITY (assuring dignity of the individual and unity and integrity of the Nation). Note: 'Socialist', 'Secular', and 'Integrity' were added by the 42nd Amendment Act, 1976.",
                bn = "আমরা, ভারতের জনগণ, ভারতকে একটি সার্বভৌম, সমাজতান্ত্রিক, ধর্মনিরপেক্ষ, গণতান্ত্রিক সাধারণতন্ত্র রূপে গড়ে তুলতে এবং এর সকল নাগরিকের জন্য সামাজিক, অর্থনৈতিক ও রাজনৈতিক ন্যায়বিচার; চিন্তা, মতপ্রকাশ, বিশ্বাস, ধর্ম ও উপাসনার স্বাধীনতা; মর্যাদা ও সুযোগের সমতা; এবং ব্যক্তির মর্যাদা ও জাতির ঐক্য ও সংহতি সুনিশ্চিতকারী ভ্রাতৃত্ব গড়ে তুলতে দৃঢ়সংকল্পবদ্ধ। (৪২তম সংশোধনী ১৯৭৬ দ্বারা 'সমাজতান্ত্রিক', 'ধর্মনিরপেক্ষ' ও 'সংহতি' যুক্ত হয়।)",
                hi = "हम, भारत के लोग, भारत को एक संपूर्ण प्रभुत्व-संपन्न, समाजवादी, पंथनिरपेक्ष, लोकतंत्रात्मक गणराज्य बनाने तथा समस्त नागरिकों को सामाजिक, आर्थिक और राजनीतिक न्याय; विचार, अभिव्यक्ति, विश्वास, धर्म और उपासना की स्वतंत्रता; प्रतिष्ठा और अवसर की समता तथा बंधुता सुनिश्चित करने का संकल्प लेते हैं।",
            ),
            landmarkCase = "Kesavananda Bharati v. State of Kerala (1973) — Basic Structure Doctrine",
        ),
        ConstitutionArticle(
            id = "const_14",
            articleNo = "Art. 14",
            part = "Part III • Fundamental Rights",
            title = LocalizedText(
                en = "Equality Before Law & Equal Protection",
                bn = "আইনের চোখে সমতা ও সমান আইনি সুরক্ষা",
                hi = "विधि के समक्ष समता एवं समान संरक्षण",
            ),
            summary = LocalizedText(
                en = "The State shall not deny to any person equality before the law or equal protection of laws within India. Bars arbitrariness.",
                bn = "রাষ্ট্র ভারতের সীমানার মধ্যে কোনো ব্যক্তিকে আইনের দৃষ্টিতে সমতা বা আইনের সমান সুরক্ষা থেকে বঞ্চিত করবে না।",
                hi = "राज्य भारत के राज्यक्षेत्र में किसी भी व्यक्ति को विधि के समक्ष समता या विधियों के समान संरक्षण से वंचित नहीं करेगा।",
            ),
            details = LocalizedText(
                en = "Applies to both citizens and non-citizens. Permits reasonable classification (intelligible differentia + rational nexus to object). Modern jurisprudence (E.P. Royappa, Maneka Gandhi) strikes down any arbitrary State action as violating Article 14.",
                bn = "নাগরিক ও অনাগরিক সবার জন্য প্রযোজ্য। যুক্তিসঙ্গত শ্রেণিবিন্যাস (Reasonable Classification) অনুমোদিত, কিন্তু যেকোনো স্বেচ্ছাচারী (Arbitrary) সরকারি সিদ্ধান্ত অনুচ্ছেদ ১৪ লঙ্ঘন করে বাতিলযোগ্য।",
                hi = "नागरिक एवं गैर-नागरिक दोनों पर लागू। मनमानी सरकारी कार्यवाही अनुच्छेद 14 का उल्लंघन मानी जाती है।",
            ),
            landmarkCase = "E.P. Royappa v. State of Tamil Nadu (1974)",
        ),
        ConstitutionArticle(
            id = "const_15_16",
            articleNo = "Art. 15–16",
            part = "Part III • Fundamental Rights",
            title = LocalizedText(
                en = "Prohibition of Discrimination & Equal Public Opportunity",
                bn = "বৈষম্য নিষিদ্ধকরণ ও সরকারি চাকরিতে সমান সুযোগ",
                hi = "भेदभाव का निषेध एवं लोक नियोजन में अवसर की समता",
            ),
            summary = LocalizedText(
                en = "Prohibits discrimination based on religion, race, caste, sex, or place of birth; enables reservation for SEBC/SC/ST and EWS (103rd Amendment).",
                bn = "ধর্ম, বর্ণ, জাতি, লিঙ্গ বা জন্মস্থানের ভিত্তিতে বৈষম্য নিষিদ্ধ; অনগ্রসর, SC/ST এবং EWS (১০৩তম সংশোধনী) সংরক্ষণের সাংবিধানিক ভিত্তি।",
                hi = "धर्म, मूलवंश, जाति, लिंग या जन्मस्थान के आधार पर भेदभाव निषेध; EWS आरक्षण (103वां संशोधन) सहित विशेष प्रावधान।",
            ),
            details = LocalizedText(
                en = "Articles 15(6) and 16(6) were added by the 103rd Constitutional Amendment Act, 2019 providing up to 10% reservation for Economically Weaker Sections (EWS) — upheld by the Supreme Court in Janhit Abhiyan v. Union of India (2022).",
                bn = "১০৩তম সংবিধান সংশোধনী (২০১৯) দ্বারা অনুচ্ছেদ ১৫(৬) ও ১৬(৬) যুক্ত হয়ে অর্থনৈতিকভাবে দুর্বল শ্রেণির (EWS) জন্য ১০% পর্যন্ত সংরক্ষণ দেওয়া হয়েছে।",
                hi = "103वें संविधान संशोधन (2019) द्वारा आर्थिक रूप से कमजोर वर्ग (EWS) को 10% आरक्षण का प्रावधान जोड़ा गया।",
            ),
            landmarkCase = "Indra Sawhney v. Union of India (1992) • Janhit Abhiyan (2022)",
        ),
        ConstitutionArticle(
            id = "const_19",
            articleNo = "Art. 19",
            part = "Part III • Fundamental Rights",
            title = LocalizedText(
                en = "Six Fundamental Freedoms (Speech, Assembly, Profession)",
                bn = "ছয়টি মৌলিক স্বাধীনতা (বাকস্বাধীনতা, পেশা, চলাচল ইত্যাদি)",
                hi = "छह मौलिक स्वतंत्रताएं (वाक् एवं अभिव्यक्ति, व्यवसाय आदि)",
            ),
            summary = LocalizedText(
                en = "Guarantees speech & expression, peaceful assembly, associations, movement, residence, and profession — subject to reasonable restrictions.",
                bn = "বাক ও মতপ্রকাশ, শান্তিপূর্ণ সমাবেশ, সংগঠন, অবাধ চলাচল, বসবাস এবং পেশা/ব্যবসার স্বাধীনতা — যুক্তিসঙ্গত বিধিনিষেধ সাপেক্ষে।",
                hi = "बोलने, शांतिपूर्ण सम्मेलन, संघ बनाने, आने-जाने, निवास और व्यवसाय की स्वतंत्रता।",
            ),
            details = LocalizedText(
                en = "Available exclusively to citizens. Reasonable restrictions under 19(2) include sovereignty & integrity of India, security of State, public order, decency/morality, contempt of court, defamation, and incitement to an offence. Freedom of speech includes press freedom & internet access (Anuradha Bhasin).",
                bn = "কেবলমাত্র ভারতীয় নাগরিকদের জন্য প্রযোজ্য। অনুচ্ছেদ ১৯(২) অনুযায়ী রাষ্ট্রের নিরাপত্তা, জনশৃঙ্খলা, আদালত অবমাননা ও মানহানির ক্ষেত্রে যুক্তিসঙ্গত বিধিনিষেধ আরোপ করা যায়।",
                hi = "केवल भारतीय नागरिकों को प्राप्त; अनुच्छेद 19(2) में लोक व्यवस्था, सुरक्षा, मानहानि आदि के आधार पर युक्तियुक्त प्रतिबंध।",
            ),
            landmarkCase = "Shreya Singhal v. Union of India (2015)",
        ),
        ConstitutionArticle(
            id = "const_20",
            articleNo = "Art. 20",
            part = "Part III • Fundamental Rights",
            title = LocalizedText(
                en = "Protection in Respect of Conviction for Offences",
                bn = "অপরাধে দণ্ডাদেশের ক্ষেত্রে সুরক্ষা",
                hi = "अपराधों के लिए दोषसिद्धि के संबंध में संरक्षण",
            ),
            summary = LocalizedText(
                en = "Three criminal law shields: No ex post facto law (20(1)), No double jeopardy (20(2)), and No self-incrimination (20(3)).",
                bn = "তিনটি গুরুত্বপূর্ণ ফৌজদারি সুরক্ষা: পূর্ববর্তী কার্যকলাপের নতুন শাস্তি নিষিদ্ধ (২০(১)), একই অপরাধে দুবার সাজা নয় (২০(২)), নিজের বিরুদ্ধে সাক্ষ্য দিতে বাধ্য নয় (২০(৩))।",
                hi = "तीन प्रमुख संरक्षण: भूतलक्षी कानून से सुरक्षा (20(1)), दोहरा दंड निषेध (20(2)), आत्म-अभिशंसन से सुरक्षा (20(3))।",
            ),
            details = LocalizedText(
                en = "Article 20 and Article 21 cannot be suspended even during a National Emergency (44th Amendment Act, 1978). In Selvi v. State of Karnataka, involuntary narco-analysis/polygraph/brain-mapping was held barred by Art. 20(3).",
                bn = "জাতীয় জরুরি অবস্থার সময়েও অনুচ্ছেদ ২০ ও ২১ স্থগিত করা যায় না। Selvi রায়ে জোরপূর্বক নারকো বা পলিগ্রাফ টেস্টকে অনুচ্ছেদ ২০(৩)-এর পরিপন্থী ঘোষণা করা হয়।",
                hi = "राष्ट्रीय आपातकाल में भी अनुच्छेद 20 व 21 निलंबित नहीं किए जा सकते।",
            ),
            landmarkCase = "Selvi v. State of Karnataka (2010) 7 SCC 263",
        ),
        ConstitutionArticle(
            id = "const_21",
            articleNo = "Art. 21",
            part = "Part III • Fundamental Rights",
            title = LocalizedText(
                en = "Right to Life & Personal Liberty (incl. Privacy & Speedy Trial)",
                bn = "জীবন ও ব্যক্তিগত স্বাধীনতার অধিকার (গোপনীয়তা ও দ্রুত বিচারসহ)",
                hi = "प्राण एवं दैहिक स्वतंत्रता का संरक्षण",
            ),
            summary = LocalizedText(
                en = "No person shall be deprived of life or personal liberty except according to fair, just, and reasonable procedure established by law.",
                bn = "আইন দ্বারা প্রতিষ্ঠিত ন্যায়সঙ্গত ও যুক্তিসঙ্গত পদ্ধতি ছাড়া কোনো ব্যক্তিকে তার জীবন বা ব্যক্তিগত স্বাধীনতা থেকে বঞ্চিত করা যাবে না।",
                hi = "विधि द्वारा स्थापित न्यायसंगत प्रक्रिया के अतिरिक्त किसी व्यक्ति को जीवन या दैहिक स्वतंत्रता से वंचित नहीं किया जाएगा।",
            ),
            details = LocalizedText(
                en = "Expansively interpreted to include: Right to Privacy (Puttaswamy 2017), Right to Speedy Trial, Right to Bail ('Bail is the rule, jail the exception'), Free Legal Aid (Hussainara Khatoon), Clean Environment, Livelihood, Dignity, and Health. Art. 21A guarantees free & compulsory education (6–14 yrs).",
                bn = "ব্যাপক ব্যাখ্যায় এর অন্তর্ভুক্ত: গোপনীয়তার অধিকার (Puttaswamy), দ্রুত বিচার, জামিন, বিনামূল্যে আইনি সহায়তা, দূষণমুক্ত পরিবেশ ও জীবিকার অধিকার। অনুচ্ছেদ ২১A-তে ৬–১৪ বছরের শিশুদের অবৈতনিক শিক্ষার অধিকার।",
                hi = "इसमें निजता का अधिकार (Puttaswamy), त्वरित सुनवाई, निःशुल्क विधिक सहायता एवं स्वच्छ पर्यावरण शामिल हैं।",
            ),
            landmarkCase = "Maneka Gandhi (1978) • K.S. Puttaswamy v. Union of India (2017)",
        ),
        ConstitutionArticle(
            id = "const_22",
            articleNo = "Art. 22",
            part = "Part III • Fundamental Rights",
            title = LocalizedText(
                en = "Protection Against Arrest & Detention (24-Hour Rule)",
                bn = "গ্রেপ্তার ও আটকের বিরুদ্ধে সুরক্ষা (২৪ ঘণ্টা নিয়ম)",
                hi = "गिरफ्तारी एवं निरोध से संरक्षण (24 घंटे का नियम)",
            ),
            summary = LocalizedText(
                en = "Right to be informed of grounds of arrest, consult a lawyer of choice, and be produced before nearest Magistrate within 24 hours.",
                bn = "গ্রেপ্তারের কারণ জানার অধিকার, পছন্দের আইনজীবীর পরামর্শ নেওয়ার অধিকার এবং ২৪ ঘণ্টার মধ্যে নিকটতম ম্যাজিস্ট্রেটের কাছে হাজির করার অধিকার।",
                hi = "गिरफ्तारी के कारण जानने, अपनी पसंद के अधिवक्ता से परामर्श लेने एवं 24 घंटे में मजिस्ट्रेट के समक्ष पेश किए जाने का अधिकार।",
            ),
            details = LocalizedText(
                en = "Paired with D.K. Basu guidelines and BNSS 35/36/47. Non-communication of written grounds of arrest in certain statutory arrests (Pankaj Bansal, Prabir Purkayastha) renders arrest illegal.",
                bn = "D.K. Basu নির্দেশনা ও BNSS ৩৫/৩৬/৪৭-এর সাথে মিলিয়ে প্রয়োগ করুন। লিখিত গ্রেপ্তারের কারণ না জানালে গ্রেপ্তার অবৈধ হতে পারে।",
                hi = "D.K. Basu दिशानिर्देश एवं BNSS 35/36/47 के साथ लागू।",
            ),
            landmarkCase = "D.K. Basu v. State of West Bengal (1997) 1 SCC 416",
        ),
        ConstitutionArticle(
            id = "const_32",
            articleNo = "Art. 32",
            part = "Part III • Fundamental Rights",
            title = LocalizedText(
                en = "Right to Constitutional Remedies (Supreme Court Writs)",
                bn = "সাংবিধানিক প্রতিকারের অধিকার (সুপ্রিম কোর্টে রিট)",
                hi = "संवैधानिक उपचारों का अधिकार (उच्चतम न्यायालय रिट)",
            ),
            summary = LocalizedText(
                en = "Called the 'Heart and Soul' of the Constitution by Dr. B.R. Ambedkar — empowers SC to issue 5 writs to enforce Fundamental Rights.",
                bn = "ড. বি.আর. আম্বেদকর এটিকে সংবিধানের 'হৃদয় ও আত্মা' বলেছেন — মৌলিক অধিকার রক্ষায় ৫টি রিট জারি করার ক্ষমতা।",
                hi = "डॉ. आंबेडकर ने इसे संविधान की 'आत्मा' कहा — मूल अधिकारों हेतु 5 रिट जारी करने की शक्ति।",
            ),
            details = LocalizedText(
                en = "Five Writs: (1) Habeas Corpus (produce the body), (2) Mandamus (command public duty), (3) Prohibition (stop inferior court), (4) Certiorari (quash illegal order), (5) Quo Warranto (challenge authority of public office).",
                bn = "৫টি রিট: বন্দী প্রত্যক্ষীকরণ (Habeas Corpus), পরমাদেশ (Mandamus), প্রতিষেধ (Prohibition), উৎপ্রেরণ (Certiorari) ও অধিকারপৃচ্ছা (Quo Warranto)।",
                hi = "पांच रिट: बंदी प्रत्यक्षीकरण, परमादेश, प्रतिषेध, उत्प्रेषण एवं अधिकार-पृच्छा।",
            ),
        ),
        ConstitutionArticle(
            id = "const_39a_51a",
            articleNo = "Art. 39A & 51A",
            part = "Part IV • DPSP & Duties",
            title = LocalizedText(
                en = "Equal Justice & Free Legal Aid (39A) + Fundamental Duties (51A)",
                bn = "বিনামূল্যে আইনি সহায়তা (৩৯A) ও মৌলিক কর্তব্য (৫১A)",
                hi = "निःशुल्क विधिक सहायता (39A) एवं मूल कर्तव्य (51A)",
            ),
            summary = LocalizedText(
                en = "State provides equal justice & free legal aid (NALSA/SLSA/DLSA). Art. 51A lists 11 Fundamental Duties of Indian citizens.",
                bn = "দরিদ্র ও অসহায়দের বিনামূল্যে আইনি সহায়তা (৩৯A) এবং নাগরিকদের ১১টি মৌলিক কর্তব্য (৫১A)।",
                hi = "समान न्याय व निःशुल्क विधिक सहायता (39A) तथा नागरिकों के 11 मूल कर्तव्य (51A)।",
            ),
            details = LocalizedText(
                en = "Article 39A (added by 42nd Amendment) led to the Legal Services Authorities Act 1987 (Lok Adalats & free legal counsel). Article 51A (42nd & 86th Amendments) enumerates 11 duties including respecting the Constitution, harmony, protecting environment, safeguarding public property, and education of children (6–14 yrs).",
                bn = "অনুচ্ছেদ ৩৯A থেকেই Legal Services Authorities Act ১৯৮৭ ও লোক আদালতের সৃষ্টি। অনুচ্ছেদ ৫১A-তে সংবিধান মান্য করা, পরিবেশ রক্ষা, সম্প্রীতি ও শিশু শিক্ষার ১১টি কর্তব্য রয়েছে।",
                hi = "अनुच्छेद 39A के अंतर्गत विधिक सेवा प्राधिकरण व लोक अदालत की व्यवस्था है। अनुच्छेद 51A में 11 मूल कर्तव्य वर्णित हैं।",
            ),
        ),
        ConstitutionArticle(
            id = "const_136_142",
            articleNo = "Art. 136 & 142",
            part = "Part V • Union & Supreme Court",
            title = LocalizedText(
                en = "Special Leave Petition (SLP) & Complete Justice",
                bn = "বিশেষ অনুমতি আবেদন (SLP) ও পূর্ণাঙ্গ ন্যায়বিচার (অনুচ্ছেদ ১৪২)",
                hi = "विशेष अनुमति याचिका (SLP) एवं पूर्ण न्याय (अनुच्छेद 142)",
            ),
            summary = LocalizedText(
                en = "Art. 136 grants discretionary SC appeal against any Court/Tribunal order. Art. 142 empowers SC to pass orders necessary for complete justice.",
                bn = "যে কোনো আদালত বা ট্রাইব্যুনালের আদেশের বিরুদ্ধে সুপ্রিম কোর্টে আপিল (SLP ১৩৬) এবং পূর্ণাঙ্গ ন্যায়বিচারের জন্য বিশেষ ক্ষমতা (১৪২)।",
                hi = "किसी भी न्यायालय/अधिकरण के आदेश के विरुद्ध सर्वोच्च न्यायालय में विशेष अपील (136) एवं पूर्ण न्याय करने की शक्ति (142)।",
            ),
            details = LocalizedText(
                en = "Art. 141 makes law declared by the Supreme Court binding on all courts in India. SLP filing limitation: 90 days generally (60 days where High Court refuses certificate of fitness).",
                bn = "অনুচ্ছেদ ১৪১ অনুযায়ী সুপ্রিম কোর্টের ঘোষিত আইন ভারতের সকল আদালতের ওপর বাধ্যতামূলক। SLP দাখিলের সাধারণ সময়সীমা ৯০ দিন।",
                hi = "अनुच्छेद 141 के तहत सर्वोच्च न्यायालय द्वारा घोषित विधि सभी न्यायालयों पर बाध्यकारी है।",
            ),
        ),
        ConstitutionArticle(
            id = "const_226_227",
            articleNo = "Art. 226 & 227",
            part = "Part VI • States & High Courts",
            title = LocalizedText(
                en = "High Court Writ Jurisdiction & Superintendence",
                bn = "হাইকোর্টের রিট ক্ষমতা ও তত্ত্বাবধান ক্ষমতা (২২৬ ও ২২৭)",
                hi = "उच्च न्यायालय की रिट एवं अधीक्षण शक्तियां (226 व 227)",
            ),
            summary = LocalizedText(
                en = "Art. 226 is broader than Art. 32 — enforces BOTH Fundamental Rights AND 'any other legal right'. Art. 227 grants supervisory control over lower courts.",
                bn = "অনুচ্ছেদ ২২৬, ৩২-এর চেয়েও ব্যাপক — মৌলিক অধিকার ও অন্যান্য যেকোনো আইনি অধিকার রক্ষায় রিট। ২২৭ অধস্তন আদালতের ওপর তত্ত্বাবধান ক্ষমতা।",
                hi = "अनुच्छेद 226 में मूल अधिकार व अन्य विधिक अधिकार दोनों हेतु रिट; 227 अधीनस्थ न्यायालयों पर अधीक्षण।",
            ),
            details = LocalizedText(
                en = "Note: Alternate efficacious remedy is a rule of self-restraint, not an absolute bar where order violates natural justice or lacks jurisdiction. Art. 227 is frequently invoked in civil revisional challenges to interlocutory District Court orders.",
                bn = "প্রাকৃতিক ন্যায়বিচার লঙ্ঘিত হলে বা এক্তিয়ার ছাড়া আদেশ দিলে বিকল্প প্রতিকার থাকা সত্ত্বেও ২২৬ রিট গ্রহণযোগ্য।",
                hi = "प्राकृतिक न्याय के उल्लंघन या क्षेत्राधिकार के अभाव में वैकल्पिक उपचार होने पर भी 226 में रिट सुनी जा सकती है।",
            ),
            landmarkCase = "Whirlpool Corporation v. Registrar of Trade Marks (1998)",
        ),
        ConstitutionArticle(
            id = "const_300a_368",
            articleNo = "Art. 300A & 368",
            part = "Part XI–XX • Federal, Emergency & Amend",
            title = LocalizedText(
                en = "Right to Property (300A) & Constitutional Amendment Power (368)",
                bn = "সম্পত্তির অধিকার (৩০০A) ও সংবিধান সংশোধন (৩৬৮)",
                hi = "संपत्ति का अधिकार (300A) एवं संविधान संशोधन (368)",
            ),
            summary = LocalizedText(
                en = "300A protects property as a constitutional legal right (44th Amendment). 368 governs amendments subject to Basic Structure doctrine.",
                bn = "৩০০A অনুযায়ী আইনের কর্তৃত্ব ছাড়া কাউকে সম্পত্তি থেকে বঞ্চিত করা যাবে না। ৩৬৮ অনুযায়ী সংবিধান সংশোধন করা যায়, তবে মূল কাঠামো পরিবর্তন করা যাবে না।",
                hi = "300A संपत्ति को संवैधानिक विधिक अधिकार बनाता है। 368 संशोधन प्रक्रिया बताता है जो मूल ढांचे के अधीन है।",
            ),
            details = LocalizedText(
                en = "Also remember Emergency Provisions: Art. 352 (National Emergency — armed rebellion/war), Art. 356 (President's Rule — subject to judicial review per S.R. Bommai), Art. 360 (Financial Emergency).",
                bn = "জরুরি অবস্থা: অনুচ্ছেদ ৩৫২ (জাতীয়), ৩৫৬ (রাষ্ট্রপতি শাসন — S.R. Bommai রায়ে বিচারবিভাগীয় পর্যালোচনার অধীন) ও ৩৬০ (আর্থিক)।",
                hi = "आपातकाल: अनुच्छेद 352 (राष्ट्रीय), 356 (राष्ट्रपति शासन — S.R. Bommai), 360 (वित्तीय)।",
            ),
            landmarkCase = "S.R. Bommai v. Union of India (1994) • Kesavananda Bharati (1973)",
        ),
    )

    val amendments: List<ConstitutionAmendment> = listOf(
        ConstitutionAmendment(
            number = "106th",
            year = "2023",
            title = LocalizedText(
                en = "Nari Shakti Vandan Adhiniyam (Women's Reservation)",
                bn = "নারী শক্তি বন্দন অধিনিয়ম (মহিলা সংরক্ষণ)",
                hi = "नारी शक्ति वंदन अधिनियम (महिला आरक्षण)",
            ),
            impact = LocalizedText(
                en = "Reserves 1/3rd (33%) of seats for women in Lok Sabha, State Legislative Assemblies, and Delhi Assembly (Art. 330A, 332A).",
                bn = "লোকসভা ও রাজ্য বিধানসভায় মহিলাদের জন্য ৩৩% (এক-তৃতীয়াংশ) আসন সংরক্ষণ।",
                hi = "लोकसभा एवं राज्य विधानसभाओं में महिलाओं के लिए 33% सीटें आरक्षित।",
            ),
        ),
        ConstitutionAmendment(
            number = "105th",
            year = "2021",
            title = LocalizedText(
                en = "Restoration of State Powers on SEBC Lists",
                bn = "রাজ্যগুলির OBC/SEBC তালিকা তৈরির ক্ষমতা পুনর্বহাল",
                hi = "राज्यों को SEBC/OBC सूची तैयार करने की शक्ति बहाल",
            ),
            impact = LocalizedText(
                en = "Clarified that States and UTs retain independent power to identify Socially and Educationally Backward Classes.",
                bn = "রাজ্য ও কেন্দ্রশাসিত অঞ্চলগুলোকে নিজস্ব SEBC/OBC তালিকা তৈরি করার ক্ষমতা ফিরিয়ে দেওয়া হয়েছে।",
                hi = "राज्यों और केंद्र शासित प्रदेशों को अपनी OBC सूची बनाने का अधिकार पुनः स्थापित किया गया।",
            ),
        ),
        ConstitutionAmendment(
            number = "104th",
            year = "2020",
            title = LocalizedText(
                en = "Extension of SC/ST Reservation; Ending Anglo-Indian Nomination",
                bn = "SC/ST সংরক্ষণ বৃদ্ধি ও অ্যাংলো-ইন্ডিয়ান মনোনয়ন সমাপ্তি",
                hi = "SC/ST आरक्षण का विस्तार; आंग्ल-भारतीय मनोनयन समाप्त",
            ),
            impact = LocalizedText(
                en = "Extended SC/ST seat reservation in Lok Sabha & Assemblies by 10 years (till 2030).",
                bn = "লোকসভা ও বিধানসভায় SC/ST সংরক্ষণ আরও ১০ বছর (২০৩০ পর্যন্ত) বাড়ানো হয়েছে।",
                hi = "लोकसभा व विधानसभाओं में SC/ST आरक्षण 2030 तक बढ़ाया गया।",
            ),
        ),
        ConstitutionAmendment(
            number = "103rd",
            year = "2019",
            title = LocalizedText(
                en = "10% EWS Reservation (Art. 15(6) & 16(6))",
                bn = "১০% EWS সংরক্ষণ (অর্থনৈতিকভাবে দুর্বল শ্রেণি)",
                hi = "10% EWS आरक्षण (आर्थिक रूप से कमजोर वर्ग)",
            ),
            impact = LocalizedText(
                en = "Enabled up to 10% reservation in education & public employment for Economically Weaker Sections.",
                bn = "শিক্ষা ও সরকারি চাকরিতে সাধারণ শ্রেণির অর্থনৈতিকভাবে দুর্বলদের জন্য ১০% সংরক্ষণ।",
                hi = "शिक्षा एवं सरकारी नौकरियों में आर्थिक रूप से कमजोर वर्गों हेतु 10% आरक्षण।",
            ),
        ),
        ConstitutionAmendment(
            number = "101st",
            year = "2016",
            title = LocalizedText(
                en = "Goods and Services Tax (GST)",
                bn = "পণ্য ও পরিষেবা কর (GST)",
                hi = "वस्तु एवं सेवा कर (GST)",
            ),
            impact = LocalizedText(
                en = "Inserted Art. 246A, 269A & 279A (GST Council) creating India's unified indirect tax regime.",
                bn = "একক পরোক্ষ কর ব্যবস্থা GST এবং GST কাউন্সিল গঠন।",
                hi = "एकीकृत अप्रत्यक्ष कर प्रणाली GST एवं GST परिषद का गठन।",
            ),
        ),
        ConstitutionAmendment(
            number = "86th",
            year = "2002",
            title = LocalizedText(
                en = "Right to Free & Compulsory Education (Art. 21A)",
                bn = "বিনামূল্যে ও বাধ্যতামূলক শিক্ষার অধিকার (২১A)",
                hi = "निःशुल्क एवं अनिवार्य शिक्षा का अधिकार (21A)",
            ),
            impact = LocalizedText(
                en = "Made education for children aged 6–14 years a Fundamental Right.",
                bn = "৬–১৪ বছর বয়সী শিশুদের শিক্ষাকে মৌলিক অধিকার হিসেবে স্বীকৃতি।",
                hi = "6 से 14 वर्ष के बच्चों की शिक्षा को मौलिक अधिकार बनाया गया।",
            ),
        ),
        ConstitutionAmendment(
            number = "73rd & 74th",
            year = "1992",
            title = LocalizedText(
                en = "Panchayati Raj & Municipalities",
                bn = "পঞ্চায়েতি রাজ ও পৌরসভা সংবিধান স্বীকৃতি",
                hi = "पंचायती राज एवं नगर पालिका संवैधानिक दर्जा",
            ),
            impact = LocalizedText(
                en = "Added Parts IX, IX-A and Schedules 11 & 12 strengthening grassroots local self-governance.",
                bn = "তৃণমূল স্থানীয় স্বায়ত্তশাসন শক্তিশালী করতে একাদশ ও দ্বাদশ তফসিল যুক্ত।",
                hi = "स्थानीय स्वशासन को सशक्त करने हेतु 11वीं व 12वीं अनुसूची जोड़ी गई।",
            ),
        ),
        ConstitutionAmendment(
            number = "42nd & 44th",
            year = "1976 / 1978",
            title = LocalizedText(
                en = "Mini-Constitution & Restoration of Safeguards",
                bn = "মিনি-সংবিধান (৪২তম) ও মৌলিক অধিকার সুরক্ষা (৪৪তম)",
                hi = "लघु-संविधान (42वां) एवं सुरक्षा बहाली (44वां)",
            ),
            impact = LocalizedText(
                en = "42nd added Socialist/Secular/Integrity, Art. 39A & 51A. 44th made Property Art. 300A & protected Art. 20/21 during Emergency.",
                bn = "৪২তমে ধর্মনিরপেক্ষ, ৩৯A ও ৫১A যুক্ত; ৪৪তমে জরুরি অবস্থাতেও অনুচ্ছেদ ২০/২১ সুরক্ষিত।",
                hi = "42वें ने 39A/51A जोड़ा; 44वें ने आपातकाल में अनुच्छेद 20/21 को सुरक्षित रखा।",
            ),
        ),
    )

    fun searchArticles(query: String, partFilter: String = "All"): List<ConstitutionArticle> {
        val q = query.trim().lowercase()
        return articles.filter { art ->
            val partOk = partFilter == "All" || art.part == partFilter
            if (!partOk) return@filter false
            if (q.isEmpty()) return@filter true
            art.articleNo.lowercase().contains(q) ||
                art.part.lowercase().contains(q) ||
                art.landmarkCase.lowercase().contains(q) ||
                art.title.matches(query) ||
                art.summary.matches(query) ||
                art.details.matches(query)
        }
    }
}
