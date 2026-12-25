package com.example.domain.library

import android.net.Uri
import com.example.core.i18n.AppLanguage

enum class CentralActStatus(
    val key: String,
    val labelEn: String,
    val labelBn: String,
    val labelHi: String,
) {
    IN_FORCE("IN_FORCE", "In Force", "বলবৎ আইন", "प्रवृत्त"),
    SPENT("SPENT", "Spent Act (*)", "মেয়াদোত্তীর্ণ (*)", "व्यतीत (*)"),
    STRUCK_DOWN("STRUCK_DOWN", "Struck Down (SC)", "সুপ্রিম কোর্টে বাতিল", "सुप्रीम कोर्ट द्वारा रद्द"),
    REPEALED("REPEALED", "Repealed", "বাতিলকৃত আইন", "निरसित"),
    ;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.BANGLA -> labelBn
        AppLanguage.HINDI -> labelHi
    }

    companion object {
        fun fromKey(raw: String): CentralActStatus =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: IN_FORCE
    }
}

enum class CentralActCategory(
    val key: String,
    val labelEn: String,
    val labelBn: String,
    val labelHi: String,
    val defaultPurposeEn: String,
    val defaultPurposeBn: String,
    val defaultPurposeHi: String,
    val defaultJudgmentNoteEn: String,
    val defaultJudgmentNoteBn: String,
    val defaultJudgmentNoteHi: String,
) {
    CRIMINAL_SECURITY(
        key = "CRIMINAL_SECURITY",
        labelEn = "Criminal & Security",
        labelBn = "ফৌজদারি ও নিরাপত্তা",
        labelHi = "आपराधिक एवं सुरक्षा",
        defaultPurposeEn = "Governs criminal offences, enforcement powers, public order, narcotics, anti-corruption, or national security procedures under Central law.",
        defaultPurposeBn = "কেন্দ্রীয় আইনের অধীনে ফৌজদারি অপরাধ, তদন্ত ও প্রয়োগ ক্ষমতা, জনশৃঙ্খলা, মাদক, দুর্নীতি দমন বা জাতীয় নিরাপত্তা প্রক্রিয়া নিয়ন্ত্রণ করে।",
        defaultPurposeHi = "केंद्रीय विधि के अंतर्गत आपराधिक अपराधों, जांच शक्तियों, लोक व्यवस्था, मादक पदार्थ, भ्रष्टाचार निरोध या राष्ट्रीय सुरक्षा प्रक्रियाओं को नियंत्रित करता है।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Courts apply strict statutory interpretation and Article 20/21 safeguards for penal and security statutes; verify latest Supreme Court/High Court rulings on India Code or eSCR.",
        defaultJudgmentNoteBn = "এই আইনের জন্য আলাদা কোনো নির্দিষ্ট রায়ের সারসংক্ষেপ এখনও যুক্ত করা হয়নি। দণ্ডমূলক ও নিরাপত্তা আইনে আদালত অনুচ্ছেদ ২০ ও ২১-এর সাংবিধানিক সুরক্ষা মেনে কঠোর ব্যাখ্যা প্রয়োগ করে; সর্বশেষ রায় eSCR বা India Code-এ যাচাই করুন।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी कोई विशिष्ट निर्णय सार संलग्न नहीं है। दंड एवं सुरक्षा विधियों में न्यायालय अनुच्छेद 20 व 21 के संरक्षण सहित कठोर व्याख्या लागू करते हैं; नवीनतम निर्णय eSCR या India Code पर सत्यापित करें।",
    ),
    CIVIL_PROPERTY_COURTS(
        key = "CIVIL_PROPERTY_COURTS",
        labelEn = "Civil, Property & Courts",
        labelBn = "দেওয়ানি, সম্পত্তি ও আদালত",
        labelHi = "दीवानी, संपत्ति एवं न्यायालय",
        defaultPurposeEn = "Regulates civil rights, property transfers, contracts, tenancy, court jurisdiction, tribunals, dispute resolution, or legal practice.",
        defaultPurposeBn = "দেওয়ানি অধিকার, সম্পত্তি হস্তান্তর, চুক্তি, ভাড়াটিয়া, আদালতের এখতিয়ার, ট্রাইব্যুনাল, বিরোধ নিষ্পত্তি বা আইন পেশা পরিচালনা নিয়ন্ত্রণ করে।",
        defaultPurposeHi = "दीवानी अधिकारों, संपत्ति अंतरण, संविदा, किराएदारी, न्यायालय क्षेत्राधिकार, अधिकरण, विवाद समाधान या विधि व्यवसाय को नियंत्रित करता है।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Civil & property enactments are read harmoniously with the CPC, Limitation Act, and Specific Relief Act; check latest HC/SC rulings before filing.",
        defaultJudgmentNoteBn = "এই আইনের জন্য নির্দিষ্ট কোনো রায়ের সারসংক্ষেপ এখনও যুক্ত হয়নি। দেওয়ানি ও সম্পত্তি আইন সাধারণত CPC, Limitation Act ও Specific Relief Act-এর সঙ্গে সামঞ্জস্য রেখে ব্যাখ্যা করা হয়; দাখিলের আগে সর্বশেষ রায় যাচাই করুন।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी विशिष्ट निर्णय सार संलग्न नहीं है। दीवानी व संपत्ति कानून CPC, परिसीमा और विनिर्दिष्ट अनुतोष अधिनियम के सामंजस्य में पढ़े जाते हैं; वाद दायर करने से पहले नवीनतम निर्णय देखें।",
    ),
    FAMILY_PERSONAL(
        key = "FAMILY_PERSONAL",
        labelEn = "Family & Personal Law",
        labelBn = "পারিবারিক ও ব্যক্তিগত আইন",
        labelHi = "पारिवारिक एवं व्यक्तिगत विधि",
        defaultPurposeEn = "Covers marriage, divorce, maintenance, guardianship, adoption, succession, gender rights, or family welfare protections.",
        defaultPurposeBn = "বিবাহ, বিবাহবিচ্ছেদ, ভরণপোষণ, অভিভাবকত্ব, দত্তক, উত্তরাধিকার, লিঙ্গ-অধিকার বা পারিবারিক সুরক্ষা সংক্রান্ত বিধান নিয়ন্ত্রণ করে।",
        defaultPurposeHi = "विवाह, तलाक, भरण-पोषण, संरक्षकता, गोद लेने, उत्तराधिकार, लैंगिक अधिकार या परिवार कल्याण संरक्षण से संबंधित प्रावधान नियंत्रित करता है।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Courts interpret personal and family laws consistently with Articles 14, 15, and 21 (equality, dignity, and best interest of the child).",
        defaultJudgmentNoteBn = "এই আইনের জন্য নির্দিষ্ট কোনো রায়ের সারসংক্ষেপ এখনও যুক্ত হয়নি। আদালত পারিবারিক ও ব্যক্তিগত আইনকে অনুচ্ছেদ ১৪, ১৫ ও ২১ (সমতা, মর্যাদা ও শিশুর সর্বোত্তম স্বার্থ)-এর আলোকে ব্যাখ্যা করে।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी विशिष्ट निर्णय सार संलग्न नहीं है। न्यायालय व्यक्तिगत एवं पारिवारिक विधियों की व्याख्या अनुच्छेद 14, 15 और 21 (समानता, गरिमा और बालक के सर्वोत्तम हित) के अनुरूप करते हैं।",
    ),
    TAX_BANKING_FINANCE(
        key = "TAX_BANKING_FINANCE",
        labelEn = "Tax, Banking & Finance",
        labelBn = "কর, ব্যাংকিং ও অর্থনীতি",
        labelHi = "कर, बैंकिंग एवं वित्त",
        defaultPurposeEn = "Governs Union taxation, GST, customs/excise, banking regulation, securities, insurance, fiscal management, or financial recovery frameworks.",
        defaultPurposeBn = "কেন্দ্রীয় কর, GST, শুল্ক/আবগারি, ব্যাংকিং নিয়ন্ত্রণ, সিকিউরিটিজ, বিমা, রাজস্ব ব্যবস্থাপনা বা আর্থিক পুনরুদ্ধার কাঠামো নিয়ন্ত্রণ করে।",
        defaultPurposeHi = "केंद्रीय कराधान, GST, सीमा/उत्पाद शुल्क, बैंकिंग विनियमन, प्रतिभूति, बीमा, राजकोषीय प्रबंधन या वित्तीय वसूली व्यवस्था नियंत्रित करता है।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Fiscal and taxing statutes follow strict construction rules under Article 265 (no tax without authority of law) alongside RBI/SEBI/CBIC circulars.",
        defaultJudgmentNoteBn = "এই আইনের জন্য নির্দিষ্ট কোনো রায়ের সারসংক্ষেপ এখনও যুক্ত হয়নি। কর ও অর্থ সংক্রান্ত আইন অনুচ্ছেদ ২৬৫ (আইনের কর্তৃত্ব ছাড়া কর নয়) এবং RBI/SEBI/CBIC বিজ্ঞপ্তি অনুযায়ী কঠোরভাবে ব্যাখ্যা করা হয়।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी विशिष्ट निर्णय सार संलग्न नहीं है। कर और वित्तीय विधियों की व्याख्या अनुच्छेद 265 (विधि के प्राधिकार के बिना कोई कर नहीं) तथा RBI/SEBI/CBIC परिपत्रों के साथ कठोर रूप से होती है।",
    ),
    CORPORATE_COMMERCIAL_IP(
        key = "CORPORATE_COMMERCIAL_IP",
        labelEn = "Corporate, Trade & IP",
        labelBn = "কর্পোরেট, বাণিজ্য ও মেধাস্বত্ব",
        labelHi = "कॉर्पोरेट, व्यापार एवं बौद्धिक संपदा",
        defaultPurposeEn = "Regulates companies, partnerships, commercial trade, intellectual property, consumer standards, industrial boards, or statutory enterprises.",
        defaultPurposeBn = "কোম্পানি, অংশীদারিত্ব, বাণিজ্য, মেধাস্বত্ব (IP), ক্রেতা মানদণ্ড, শিল্প বোর্ড বা রাষ্ট্রায়ত্ত প্রতিষ্ঠান সংক্রান্ত নিয়ম পরিচালনা করে।",
        defaultPurposeHi = "कंपनियों, साझेदारी, वाणिज्यिक व्यापार, बौद्धिक संपदा, उपभोक्ता मानक, औद्योगिक बोर्ड या सांविधिक उपक्रमों को विनियमित करता है।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Commercial and IP disputes are subject to statutory timelines, Commercial Courts procedures, and relevant tribunal appellate hierarchies.",
        defaultJudgmentNoteBn = "এই আইনের জন্য নির্দিষ্ট কোনো রায়ের সারসংক্ষেপ এখনও যুক্ত হয়নি। বাণিজ্যিক ও মেধাস্বত্ব বিরোধ নির্দিষ্ট সময়সীমা, Commercial Courts পদ্ধতি এবং সংশ্লিষ্ট ট্রাইব্যুনালের আপিল কাঠামোর অধীন।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी विशिष्ट निर्णय सार संलग्न नहीं है। वाणिज्यिक और बौद्धिक संपदा विवाद वैधानिक समय-सीमा, वाणिज्यिक न्यायालय प्रक्रिया और संबंधित अधिकरण के अपीलीय ढांचे के अधीन होते हैं।",
    ),
    LABOUR_EMPLOYMENT(
        key = "LABOUR_EMPLOYMENT",
        labelEn = "Labour & Employment",
        labelBn = "শ্রম ও কর্মসংস্থান",
        labelHi = "श्रम एवं रोजगार",
        defaultPurposeEn = "Establishes worker protections, wages, workplace safety, social security benefits, trade union rights, or industrial dispute mechanisms.",
        defaultPurposeBn = "শ্রমিক সুরক্ষা, মজুরি, কর্মক্ষেত্রের নিরাপত্তা, সামাজিক সুরক্ষা সুবিধা, ট্রেড ইউনিয়ন অধিকার বা শিল্প বিরোধ নিষ্পত্তির কাঠামো নির্ধারণ করে।",
        defaultPurposeHi = "श्रमिक सुरक्षा, मजदूरी, कार्यस्थल सुरक्षा, सामाजिक सुरक्षा लाभ, ट्रेड यूनियन अधिकार या औद्योगिक विवाद समाधान तंत्र स्थापित करता है।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Indian courts apply beneficial/purposive interpretation to welfare and labour legislation to safeguard workers' statutory entitlements.",
        defaultJudgmentNoteBn = "এই আইনের জন্য নির্দিষ্ট কোনো রায়ের সারসংক্ষেপ এখনও যুক্ত হয়নি। শ্রমিক কল্যাণমূলক আইনে আদালত শ্রমিকদের আইনগত অধিকার রক্ষায় কল্যাণমুখী (beneficial) ব্যাখ্যা প্রয়োগ করে।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी विशिष्ट निर्णय सार संलग्न नहीं है। श्रम एवं कल्याणकारी कानूनों में न्यायालय श्रमिकों के वैधानिक अधिकारों की रक्षा हेतु कल्याणकारी व्याख्या अपनाते हैं।",
    ),
    ENVIRONMENT_ENERGY(
        key = "ENVIRONMENT_ENERGY",
        labelEn = "Environment & Energy",
        labelBn = "পরিবেশ ও শক্তি",
        labelHi = "पर्यावरण एवं ऊर्जा",
        defaultPurposeEn = "Protects ecology, forests, wildlife, air/water quality, disaster management, or regulates electricity, coal, oil, gas, and atomic energy.",
        defaultPurposeBn = "পরিবেশ, অরণ্য, বন্যপ্রাণী, বায়ু/জল দূষণ নিয়ন্ত্রণ, দুর্যোগ ব্যবস্থাপনা অথবা বিদ্যুৎ, কয়লা, তেল, গ্যাস ও পারমাণবিক শক্তি নিয়ন্ত্রণ করে।",
        defaultPurposeHi = "पारिस्थितिकी, वन, वन्यजीव, वायु/जल गुणवत्ता, आपदा प्रबंधन या विद्युत, कोयला, तेल, गैस एवं परमाणु ऊर्जा को नियंत्रित करता है।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Environmental statutes are read alongside Article 21, the Precautionary Principle, Polluter Pays Principle, and Sustainable Development doctrine.",
        defaultJudgmentNoteBn = "এই আইনের জন্য নির্দিষ্ট কোনো রায়ের সারসংক্ষেপ এখনও যুক্ত হয়নি। পরিবেশগত আইন অনুচ্ছেদ ২১, সতর্কতামূলক নীতি (Precautionary Principle), দূষণকারীর ক্ষতিপূরণ ও টেকসই উন্নয়ন নীতির আলোকে পড়া হয়।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी विशिष्ट निर्णय सार संलग्न नहीं है। पर्यावरण विधियों को अनुच्छेद 21, एहतियाती सिद्धांत, प्रदूषक भुगतान सिद्धांत और सतत विकास सिद्धांत के साथ पढ़ा जाता है।",
    ),
    EDUCATION_HEALTH_CULTURE(
        key = "EDUCATION_HEALTH_CULTURE",
        labelEn = "Education, Health & Culture",
        labelBn = "শিক্ষা, স্বাস্থ্য ও সংস্কৃতি",
        labelHi = "शिक्षा, स्वास्थ्य एवं संस्कृति",
        defaultPurposeEn = "Creates or governs universities, national institutes, medical/regulatory councils, public health, heritage, press, and cultural bodies.",
        defaultPurposeBn = "বিশ্ববিদ্যালয়, জাতীয় প্রতিষ্ঠান, চিকিৎসা/নিয়ামক পরিষদ, জনস্বাস্থ্য, ঐতিহ্য, সংবাদমাধ্যম ও সাংস্কৃতিক সংস্থা গঠন বা পরিচালনা করে।",
        defaultPurposeHi = "विश्वविद्यालयों, राष्ट्रीय संस्थानों, चिकित्सा/विनियामक परिषदों, जनस्वास्थ्य, विरासत, प्रेस व सांस्कृतिक निकायों का गठन व संचालन करता है।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Statutory councils and educational/health institutions are bound by principles of natural justice, fairness, and Article 14/19(1)(g)/21.",
        defaultJudgmentNoteBn = "এই আইনের জন্য নির্দিষ্ট কোনো রায়ের সারসংক্ষেপ এখনও যুক্ত হয়নি। শিক্ষা, স্বাস্থ্য ও নিয়ামক সংস্থাগুলি প্রাকৃতিক ন্যায়বিচার এবং অনুচ্ছেদ ১৪, ১৯(১)(গ) ও ২১-এর নীতি মেনে চলতে বাধ্য।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी विशिष्ट निर्णय सार संलग्न नहीं है। शैक्षणिक, स्वास्थ्य एवं विनियामक संस्थाएं प्राकृतिक न्याय और अनुच्छेद 14, 19(1)(छ) व 21 के सिद्धांतों से बंधी होती हैं।",
    ),
    TRANSPORT_TELECOM_TECH(
        key = "TRANSPORT_TELECOM_TECH",
        labelEn = "Transport, Telecom & Tech",
        labelBn = "পরিবহন, টেলিকম ও প্রযুক্তি",
        labelHi = "परिवहन, दूरसंचार एवं तकनीक",
        defaultPurposeEn = "Regulates railways, aviation, roads, ports, shipping, telecom, broadcasting, postal services, passports, immigration, or digital systems.",
        defaultPurposeBn = "রেল, বিমান চলাচল, সড়ক, বন্দর, নৌপরিবহন, টেলিকম, সম্প্রচার, ডাক, পাসপোর্ট, অভিবাসন বা ডিজিটাল ব্যবস্থা নিয়ন্ত্রণ করে।",
        defaultPurposeHi = "रेलवे, विमानन, सड़क, बंदरगाह, नौपरिवहन, दूरसंचार, प्रसारण, डाक, पासपोर्ट, आव्रजन या डिजिटल प्रणालियों को नियंत्रित करता है।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Verify delegated rules, safety notifications, and sector regulator orders alongside the parent Central Act.",
        defaultJudgmentNoteBn = "এই আইনের জন্য নির্দিষ্ট কোনো রায়ের সারসংক্ষেপ এখনও যুক্ত হয়নি। মূল কেন্দ্রীয় আইনের পাশাপাশি সংশ্লিষ্ট বিধিমালা, নিরাপত্তা বিজ্ঞপ্তি ও নিয়ন্ত্রক সংস্থার আদেশ যাচাই করুন।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी विशिष्ट निर्णय सार संलग्न नहीं है। मूल केंद्रीय अधिनियम के साथ संबंधित नियमों, सुरक्षा अधिसूचनाओं और नियामक आदेशों की जांच करें।",
    ),
    CONSTITUTIONAL_GOVERNANCE_DEFENCE(
        key = "CONSTITUTIONAL_GOVERNANCE_DEFENCE",
        labelEn = "Governance, States & Defence",
        labelBn = "শাসন, রাজ্য ও প্রতিরক্ষা",
        labelHi = "शासन, राज्य एवं रक्षा",
        defaultPurposeEn = "Relates to Parliament, elections, state/UT reorganisation, armed forces, federal governance, transparency, or welfare commissions.",
        defaultPurposeBn = "সংসদ, নির্বাচন, রাজ্য/কেন্দ্রশাসিত অঞ্চল পুনর্গঠন, সশস্ত্র বাহিনী, যুক্তরাষ্ট্রীয় শাসন, স্বচ্ছতা বা কল্যাণ কমিশন সংক্রান্ত আইন।",
        defaultPurposeHi = "संसद, निर्वाचन, राज्य/केंद्रशासित प्रदेश पुनर्गठन, सशस्त्र बल, संघीय शासन, पारदर्शिता या कल्याण आयोग से संबंधित अधिनियम।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Constitutional validity and federal distribution of powers are tested under the Seventh Schedule and Basic Structure doctrine.",
        defaultJudgmentNoteBn = "এই আইনের জন্য নির্দিষ্ট কোনো রায়ের সারসংক্ষেপ এখনও যুক্ত হয়নি। সাংবিধানিক বৈধতা ও ক্ষমতা বণ্টন সপ্তম তফসিল এবং মূল কাঠামো (Basic Structure) নীতির আলোকে বিচার করা হয়।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी विशिष्ट निर्णय सार संलग्न नहीं है। संवैधानिक वैधता एवं शक्ति विभाजन सातवीं अनुसूची और मूल संरचना सिद्धांत के आधार पर परखा जाता है।",
    ),
    REPEALED_SPENT(
        key = "REPEALED_SPENT",
        labelEn = "Repealed / Spent / Struck Down",
        labelBn = "বাতিল / মেয়াদোত্তীর্ণ / রদকৃত",
        labelHi = "निरसित / व्यतीत / रद्द",
        defaultPurposeEn = "Historical or spent Central enactment marked in the official alphabetical list as Spent (*), Repealed, or Struck Down by the Supreme Court.",
        defaultPurposeBn = "সরকারি বর্ণানুক্রমিক তালিকায় মেয়াদোত্তীর্ণ (*), বাতিলকৃত অথবা সুপ্রিম কোর্টে রদকৃত হিসেবে চিহ্নিত ঐতিহাসিক কেন্দ্রীয় আইন।",
        defaultPurposeHi = "आधिकारिक वर्णमाला सूची में व्यतीत (*), निरसित या सर्वोच्च न्यायालय द्वारा रद्द के रूप में चिह्नित ऐतिहासिक केंद्रीय अधिनियम।",
        defaultJudgmentNoteEn = "Check the PDF footnote and repealing/saving clause (Section 6, General Clauses Act, 1897) before relying on any historical provision for past transactions or pending proceedings.",
        defaultJudgmentNoteBn = "অতীত লেনদেন বা বিচারাধীন মামলার ক্ষেত্রে কোনো পুরোনো বিধান ব্যবহারের আগে PDF পাদটীকা এবং General Clauses Act, 1897-এর ধারা ৬ (saving clause) যাচাই করুন।",
        defaultJudgmentNoteHi = "पूर्व लेनदेन या लंबित मामलों में किसी पुराने प्रावधान का उपयोग करने से पहले PDF पादटिप्पणी और सामान्य खंड अधिनियम, 1897 की धारा 6 (व्यावृत्ति खंड) अवश्य जांचें।",
    ),
    OTHER_CENTRAL_ACTS(
        key = "OTHER_CENTRAL_ACTS",
        labelEn = "Other Central Acts",
        labelBn = "অন্যান্য কেন্দ্রীয় আইন",
        labelHi = "अन्य केंद्रीय अधिनियम",
        defaultPurposeEn = "Specialized Central Act indexed in the official Alphabetical List of Central Acts (India Code / Legislative Department).",
        defaultPurposeBn = "সরকারি কেন্দ্রীয় আইনের বর্ণানুক্রমিক তালিকায় (India Code / Legislative Department) অন্তর্ভুক্ত বিশেষ কেন্দ্রীয় আইন।",
        defaultPurposeHi = "आधिकारिक केंद्रीय अधिनियम सूची (India Code / विधायी विभाग) में सूचीबद्ध विशेष केंद्रीय अधिनियम।",
        defaultJudgmentNoteEn = "No specific landmark judgment digest is pinned for this entry yet. Always consult the latest bare act text, state amendments, and official notifications on India Code before citing in court.",
        defaultJudgmentNoteBn = "এই আইনের জন্য নির্দিষ্ট কোনো রায়ের সারসংক্ষেপ এখনও যুক্ত হয়নি। আদালতে উদ্ধৃতির আগে সর্বদা India Code-এ মূল আইন, সংশোধনী ও সরকারি বিজ্ঞপ্তি যাচাই করুন।",
        defaultJudgmentNoteHi = "इस अधिनियम के लिए अभी विशिष्ट निर्णय सार संलग्न नहीं है। न्यायालय में उद्धृत करने से पहले India Code पर नवीनतम मूल पाठ, संशोधन व अधिसूचना सत्यापित करें।",
    ),
    ;

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.BANGLA -> labelBn
        AppLanguage.HINDI -> labelHi
    }

    fun defaultPurpose(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> defaultPurposeEn
        AppLanguage.BANGLA -> defaultPurposeBn
        AppLanguage.HINDI -> defaultPurposeHi
    }

    fun defaultJudgmentNote(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> defaultJudgmentNoteEn
        AppLanguage.BANGLA -> defaultJudgmentNoteBn
        AppLanguage.HINDI -> defaultJudgmentNoteHi
    }

    companion object {
        fun fromKey(raw: String): CentralActCategory =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: OTHER_CENTRAL_ACTS
    }
}

data class CentralActJudgment(
    val caseName: String,
    val court: String,
    val year: String,
    val citationNote: String,
    val holdingEn: String,
    val holdingBn: String,
    val holdingHi: String,
) {
    fun holding(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> holdingEn
        AppLanguage.BANGLA -> holdingBn
        AppLanguage.HINDI -> holdingHi
    }
}

data class CentralActEnrichment(
    val summaryEn: String,
    val summaryBn: String,
    val summaryHi: String,
    val keyFocusEn: String,
    val keyFocusBn: String,
    val keyFocusHi: String,
    val judgments: List<CentralActJudgment> = emptyList(),
)

data class CentralActEntry(
    val sno: Int,
    val letter: String,
    val name: String,
    val year: Int,
    val actNo: String,
    val status: CentralActStatus,
    val category: CentralActCategory,
    val footnote: String = "",
    val enrichment: CentralActEnrichment? = null,
) {
    val id: String get() = "central_act_$sno"

    val hasJudgmentDigest: Boolean get() = !enrichment?.judgments.isNullOrEmpty()

    val citationLabel: String
        get() = "Act No. $actNo of $year"

    val indiaCodeSearchUrl: String
        get() = "https://www.indiacode.nic.in/handle/123456789/1362/simple-search?query=" +
            Uri.encode("$name $year")

    fun explanationText(language: AppLanguage): String {
        val e = enrichment
        if (e != null) {
            return when (language) {
                AppLanguage.ENGLISH -> e.summaryEn
                AppLanguage.BANGLA -> e.summaryBn
                AppLanguage.HINDI -> e.summaryHi
            }
        }
        val statusText = status.label(language)
        val purpose = category.defaultPurpose(language)
        val footnoteLine = if (footnote.isNotBlank()) " $footnote" else ""
        return when (language) {
            AppLanguage.ENGLISH ->
                "$name ($citationLabel) is indexed as S.No $sno in the official Alphabetical List of Central Acts. Status: $statusText. $purpose$footnoteLine"
            AppLanguage.BANGLA ->
                "$name (আইন নং $actNo, বছর $year) সরকারি কেন্দ্রীয় আইনের তালিকায় ক্রমিক নং $sno হিসাবে নথিভুক্ত। অবস্থান: $statusText। $purpose$footnoteLine"
            AppLanguage.HINDI ->
                "$name (अधिनियम सं. $actNo, वर्ष $year) आधिकारिक केंद्रीय अधिनियम सूची में क्रम सं. $sno पर दर्ज है। स्थिति: $statusText। $purpose$footnoteLine"
        }
    }

    fun keyFocusText(language: AppLanguage): String {
        val e = enrichment
        if (e != null) {
            return when (language) {
                AppLanguage.ENGLISH -> e.keyFocusEn
                AppLanguage.BANGLA -> e.keyFocusBn
                AppLanguage.HINDI -> e.keyFocusHi
            }
        }
        return when (language) {
            AppLanguage.ENGLISH ->
                "Category: ${category.labelEn} • Indexed Year: $year • Act No.: $actNo • Verify full bare act sections, rules, and amendments on India Code."
            AppLanguage.BANGLA ->
                "বিভাগ: ${category.labelBn} • বছর: $year • আইন নং: $actNo • পূর্ণ ধারা, বিধি ও সংশোধনী India Code-এ যাচাই করুন।"
            AppLanguage.HINDI ->
                "श्रेणी: ${category.labelHi} • वर्ष: $year • अधिनियम सं.: $actNo • पूर्ण धाराएँ, नियम व संशोधन India Code पर सत्यापित करें।"
        }
    }

    fun judgmentSummaryForAudio(language: AppLanguage): String {
        val jList = enrichment?.judgments.orEmpty()
        if (jList.isEmpty()) return category.defaultJudgmentNote(language)
        return jList.joinToString(" ") { j ->
            when (language) {
                AppLanguage.ENGLISH -> "${j.caseName} (${j.court}, ${j.year}): ${j.holdingEn}"
                AppLanguage.BANGLA -> "${j.caseName} (${j.court}, ${j.year}): ${j.holdingBn}"
                AppLanguage.HINDI -> "${j.caseName} (${j.court}, ${j.year}): ${j.holdingHi}"
            }
        }
    }

    fun fullAudioScript(language: AppLanguage): String {
        val titleLine = when (language) {
            AppLanguage.ENGLISH -> "Serial number $sno. $name. $citationLabel. Status: ${status.labelEn}."
            AppLanguage.BANGLA -> "ক্রমিক নম্বর $sno। $name। আইন নম্বর $actNo, সাল $year। অবস্থান: ${status.labelBn}।"
            AppLanguage.HINDI -> "क्रम संख्या $sno। $name। अधिनियम संख्या $actNo, वर्ष $year। स्थिति: ${status.labelHi}।"
        }
        val expHeading = when (language) {
            AppLanguage.ENGLISH -> "Explanation:"
            AppLanguage.BANGLA -> "ব্যাখ্যা:"
            AppLanguage.HINDI -> "व्याख्या:"
        }
        val jdgHeading = when (language) {
            AppLanguage.ENGLISH -> "Judgment & Legal Note:"
            AppLanguage.BANGLA -> "রায় ও আইনি নোট:"
            AppLanguage.HINDI -> "निर्णय एवं विधिक टिप्पणी:"
        }
        val foot = if (footnote.isNotBlank()) " Footnote: $footnote" else ""
        return "$titleLine $expHeading ${explanationText(language)}$foot $jdgHeading ${judgmentSummaryForAudio(language)}"
    }

    fun matchesQuery(rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        if (sno.toString() == q || "#$sno" == q) return true
        val haystack = buildString {
            append(sno).append(' ')
            append(name).append(' ')
            append(year).append(' ')
            append("act ").append(actNo).append(' ')
            append(category.labelEn).append(' ')
            append(category.labelBn).append(' ')
            append(category.labelHi).append(' ')
            append(status.labelEn).append(' ')
            append(footnote).append(' ')
            enrichment?.let { e ->
                append(e.summaryEn).append(' ')
                append(e.summaryBn).append(' ')
                append(e.summaryHi).append(' ')
                e.judgments.forEach { j ->
                    append(j.caseName).append(' ')
                    append(j.holdingEn).append(' ')
                }
            }
        }.lowercase()
        return q.split(Regex("\\s+")).filter { it.isNotBlank() }.all { token ->
            haystack.contains(token)
        }
    }
}
