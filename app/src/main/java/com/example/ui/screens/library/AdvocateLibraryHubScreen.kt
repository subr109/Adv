package com.example.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.RuleFolder
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.domain.library.CourtFeeState
import com.example.domain.library.CourtFeesCalculator
import com.example.domain.library.DraftTemplatesData
import com.example.domain.library.LawBooksData
import com.example.domain.library.LegalDraftsCatalog
import com.example.domain.library.PopularActsCatalog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvocateLibraryHubScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onOpenPopularActs: () -> Unit = {},
    onOpenCentralActs: () -> Unit,
    onOpenCompareActs: () -> Unit = {},
    onOpenScRules: () -> Unit = {},
    onOpenStateActs: () -> Unit = {},
    onOpenRepealedActs: () -> Unit = {},
    onOpenBnsReference: () -> Unit = {},
    onOpenIpcReference: () -> Unit = {},
    onOpenBooks: () -> Unit,
    onOpenDraftsCatalog: () -> Unit = {},
    onOpenCourtFeesCalculator: () -> Unit = {},
    onOpenVakalatnama: () -> Unit,
    onOpenNotary: () -> Unit,
    onOpenConstitution: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val heading = when (language) {
        AppLanguage.BANGLA -> "আইনজীবী লাইব্রেরি"
        AppLanguage.HINDI -> "अधिवक्ता पुस्तकालय"
        AppLanguage.ENGLISH -> "Advocate Library"
    }
    val subheading = when (language) {
        AppLanguage.BANGLA -> "বাংলা • English • हिन्दी  |  পড়ুন ও শুনুন (অডিও)"
        AppLanguage.HINDI -> "বাংলা • English • हिन्दी  |  पढ़ें और सुनें (ऑडियो)"
        AppLanguage.ENGLISH -> "EN • বাংলা • हिन्दी  |  Read & Listen Offline"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(heading, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = subheading,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("library_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .testTag("library_hub_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Hero Banner
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFF13273F), Color(0xFF23466E))
                                    )
                                )
                                .padding(18.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        color = Color(0x33E5C27B),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Balance,
                                            contentDescription = null,
                                            tint = Color(0xFFE5C27B),
                                            modifier = Modifier.padding(10.dp).size(26.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "ভারতের ৮৯১টি কেন্দ্রীয় আইন"
                                                AppLanguage.HINDI -> "भारत के 891 केंद्रीय अधिनियम"
                                                AppLanguage.ENGLISH -> "891 Central Acts of India"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        )
                                        Text(
                                            text = "PDF Attached List • Explanations • Judgments",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFE5C27B),
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = Color(0xFFDCE6F4),
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = when (language) {
                                            AppLanguage.BANGLA -> "প্রতিটি আইন, ব্যাখ্যা ও রায় বাংলা, ইংরেজি ও হিন্দিতে পড়ুন এবং অডিও আকারে শুনুন।"
                                            AppLanguage.HINDI -> "हर अधिनियम, व्याख्या और निर्णय हिन्दी, बांग्ला व अंग्रेज़ी में पढ़ें और ऑडियो में सुनें।"
                                            AppLanguage.ENGLISH -> "Read & listen aloud to all 891 Central Acts, explanations & judgment notes in English, Bengali & Hindi."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFDCE6F4),
                                    )
                                }
                            }
                        }
                    }
                }

                // Trilingual Switcher
                item {
                    LibraryLanguageBar(
                        selected = language,
                        onSelect = onLanguageChange,
                    )
                }

                // Flagship: Popular Acts Directory (13 Major Acts — BNSS, BNS, BSA, CPC, CrPC, IEA, IPC, NDPS, PMLA, POCSO, RTI, SC/ST, UAPA)
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.Balance,
                        accentColor = Color(0xFF0D6E6E),
                        badgeText = "13 Acts • ${PopularActsCatalog.totalEntriesAcrossAllActs} Sec. • EN/BN/HI",
                        title = when (language) {
                            AppLanguage.BANGLA -> "জনপ্রিয় আইনসমূহ (১৩টি প্রধান আইন)"
                            AppLanguage.HINDI -> "प्रमुख अधिनियम (13 बड़े कानून)"
                            AppLanguage.ENGLISH -> "Popular Acts (13 Major Acts)"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "BNSS, BNS, BSA, CPC, CrPC, IEA, IPC, NDPS, PMLA, POCSO, RTI, SC/ST ও UAPA — ব্যাখ্যা, রেফারেন্স ও অডিওসহ।"
                            AppLanguage.HINDI -> "BNSS, BNS, BSA, CPC, CrPC, IEA, IPC, NDPS, PMLA, POCSO, RTI, SC/ST व UAPA — व्याख्या, संदर्भ व ऑडियो सहित।"
                            AppLanguage.ENGLISH -> "BNSS, BNS, BSA, CPC, CrPC, IEA, IPC, NDPS, PMLA, POCSO, RTI, SC/ST & UAPA with mandatory references & audio."
                        },
                        testTag = "library_card_popular_acts",
                        onClick = onOpenPopularActs,
                    )
                }

                // Flagship: Central Acts Library (891 Acts from Attached PDF)
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.Gavel,
                        accentColor = Color(0xFF1A4F8B),
                        badgeText = "891 Central Acts • EN/BN/HI • Audio",
                        title = when (language) {
                            AppLanguage.BANGLA -> "সকল কেন্দ্রীয় আইন (৮৯১টি আইন — PDF তালিকা)"
                            AppLanguage.HINDI -> "सभी केंद्रीय अधिनियम (891 कानून — PDF सूची)"
                            AppLanguage.ENGLISH -> "Central Acts Library (891 Acts from PDF)"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "A–W বর্ণানুক্রমিক তালিকা, ব্যাখ্যা, সুপ্রিম কোর্টের রায়, পাদটীকা, বুকমার্ক, PDF শেয়ার ও অডিও সিস্টেম।"
                            AppLanguage.HINDI -> "A–W वर्णमाला सूची, व्याख्या, प्रमुख निर्णय, पादटिप्पणी, बुकमार्क, PDF शेयर एवं ऑडियो सिस्टम।"
                            AppLanguage.ENGLISH -> "Complete A–W PDF list with trilingual explanations, landmark judgments, PDF footnotes, bookmarks, share & audio TTS."
                        },
                        testTag = "library_card_central_acts",
                        onClick = onOpenCentralActs,
                    )
                }

                // Compare Acts (Old laws vs. new Sanhitas)
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.SwapHoriz,
                        accentColor = Color(0xFF2563EB),
                        badgeText = "IPC ▸ BNS • CrPC ▸ BNSS • IEA ▸ BSA",
                        title = when (language) {
                            AppLanguage.BANGLA -> "আইন তুলনা (Compare Acts)"
                            AppLanguage.HINDI -> "अधिनियम तुलना (Compare Acts)"
                            AppLanguage.ENGLISH -> "Compare Acts"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "পুরানো আইন (IPC, CrPC, IEA) বনাম নতুন সংহিতা (BNS, BNSS, BSA) পাশাপাশি তুলনা ও অডিও।"
                            AppLanguage.HINDI -> "पुराने कानून (IPC, CrPC, IEA) बनाम नई संहिताएं (BNS, BNSS, BSA) की तुलना व ऑडियो।"
                            AppLanguage.ENGLISH -> "Old laws vs. new Sanhitas side-by-side comparison with search, EN/BN/HI & audio TTS."
                        },
                        testTag = "library_card_compare_acts",
                        onClick = onOpenCompareActs,
                    )
                }

                // Supreme Court Rules, 2013
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.VerifiedUser,
                        accentColor = Color(0xFF0D9488),
                        badgeText = "9 Ch. • 97 Orders/Forms • 2013",
                        title = when (language) {
                            AppLanguage.BANGLA -> "সুপ্রিম কোর্ট রুলস, ২০১৩"
                            AppLanguage.HINDI -> "सुप्रीम कोर्ट रूल्स, 2013"
                            AppLanguage.ENGLISH -> "Supreme Court Rules, 2013"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "৯টি অধ্যায়, অর্ডার I–LVII, ৪টি তফসিল (৯৭টি এন্ট্রি), রিভিউ, SLP, অনুচ্ছেদ ৩২ ও অডিও।"
                            AppLanguage.HINDI -> "9 अध्याय, आदेश I–LVII, 4 अनुसूचियां (97 प्रविष्टियां), SLP, रिट व ऑडियो।"
                            AppLanguage.ENGLISH -> "9 Chapters, Orders I–LVII & 4 Schedules (97 entries), SLPs, Art. 32, Act Detail & audio."
                        },
                        testTag = "library_card_sc_rules",
                        onClick = onOpenScRules,
                    )
                }

                // State Acts
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.Map,
                        accentColor = Color(0xFFD97706),
                        badgeText = "States • UTs • Municipal • Historical",
                        title = when (language) {
                            AppLanguage.BANGLA -> "রাজ্য আইনসমূহ (State Acts)"
                            AppLanguage.HINDI -> "राज्य अधिनियम (State Acts)"
                            AppLanguage.ENGLISH -> "State Acts"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "সকল রাজ্য, কেন্দ্রশাসিত অঞ্চল, পৌর (BBMP) ও ঐতিহাসিক আইন তালিকা ও মূল আইন সারসংক্ষেপ।"
                            AppLanguage.HINDI -> "सभी राज्य, केंद्र शासित प्रदेश, नगरपालिका (BBMP) व ऐतिहासिक कानून सूची।"
                            AppLanguage.ENGLISH -> "Browse States, Union Territories, Municipal (BBMP) & Historical Acts with India Code index."
                        },
                        testTag = "library_card_state_acts",
                        onClick = onOpenStateActs,
                    )
                }

                // Repealed Acts
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.RuleFolder,
                        accentColor = Color(0xFFDC2626),
                        badgeText = "Act 37 of 2025 • 2023 • 2021",
                        title = when (language) {
                            AppLanguage.BANGLA -> "রহিত আইনসমূহ (Repealed Acts)"
                            AppLanguage.HINDI -> "निरसित अधिनियम (Repealed Acts)"
                            AppLanguage.ENGLISH -> "Repealed Acts"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "২০১৯–২০২৩ রহিত সংশোধনী, কৃষি আইন রহিত ২০২১ এবং ২০২৪-এ প্রতিস্থাপিত IPC/CrPC/IEA।"
                            AppLanguage.HINDI -> "2019–2023 निरसित अधिनियम, कृषि कानून निरसन 2021 व 2024 में प्रतिस्थापित संहिताएं।"
                            AppLanguage.ENGLISH -> "Searchable repealed Acts with repealing Act citations (Act 37 of 2025, 40 of 2021, 37 of 2023)."
                        },
                        testTag = "library_card_repealed_acts",
                        onClick = onOpenRepealedActs,
                    )
                }

                // 15,600+ Legal Drafts Library (Ready & Editable)
                item {
                    val draftCountFormatted = CourtFeesCalculator.formatInr(LegalDraftsCatalog.totalDraftCount.toLong()).removePrefix("₹")
                    LibraryHubCard(
                        icon = Icons.Filled.FolderCopy,
                        accentColor = Color(0xFF7B337E),
                        badgeText = "${draftCountFormatted}+ Drafts • Ready & Editable",
                        title = when (language) {
                            AppLanguage.BANGLA -> "${draftCountFormatted}+ লিগ্যাল ড্রাফট কপি (এডিটযোগ্য)"
                            AppLanguage.HINDI -> "${draftCountFormatted}+ लीगल ड्राफ्ट कॉपी (संपादन योग्य)"
                            AppLanguage.ENGLISH -> "${draftCountFormatted}+ Legal Drafts (Ready & Editable)"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "${LegalDraftsCatalog.domains.size}টি আইনি ক্ষেত্র, ১২টি ফরম্যাট ও ১০টি ফোরাম — বাংলা, ইংরেজি ও হিন্দিতে সরাসরি এডিট, সেভ ও PDF করুন।"
                            AppLanguage.HINDI -> "${LegalDraftsCatalog.domains.size} कानूनी क्षेत्र, 12 प्रारूप व 10 फोरम — हिन्दी, बांग्ला व अंग्रेज़ी में सीधे संपादित, सेव व PDF करें।"
                            AppLanguage.ENGLISH -> "${LegalDraftsCatalog.domains.size} legal domains × 12 templates × 10 forums × 5 editions — editable EN/BN/HI, Save/Reset, PDF & Audio."
                        },
                        testTag = "library_card_drafts_catalog",
                        onClick = onOpenDraftsCatalog,
                    )
                }

                // Court Fees Calculator
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.Calculate,
                        accentColor = Color(0xFF0F766E),
                        badgeText = "${CourtFeeState.entries.size} Acts • CPA 2019 • Refund",
                        title = when (language) {
                            AppLanguage.BANGLA -> "কোর্ট ফি ক্যালকুলেটর (Court Fees)"
                            AppLanguage.HINDI -> "कोर्ट फीस कैलकुलेटर (Court Fees)"
                            AppLanguage.ENGLISH -> "Court Fees Calculator"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "১১টি রাজ্য/কেন্দ্রীয় কোর্ট ফি আইন, CPA 2019 স্ল্যাব, লোক আদালত রিফান্ড ও ফিক্সড ফি তালিকা।"
                            AppLanguage.HINDI -> "11 राज्य/केंद्रीय कोर्ट फीस अधिनियम, CPA 2019 स्लैब, लोक अदालत रिफंड व फिक्स्ड फीस सूची।"
                            AppLanguage.ENGLISH -> "11 State/Central Court-fees Acts, exact CPA 2019 slabs, Sec. 16 Lok Adalat refund & Fixed Fee Schedule."
                        },
                        testTag = "library_card_court_fees",
                        onClick = onOpenCourtFeesCalculator,
                    )
                }

                // 50 Advocate Helping Books & Guides (Bengali & English)
                item {
                    LibraryHubCard(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        accentColor = Color(0xFF2E6B4F),
                        badgeText = "${LawBooksData.chapters.size} Books • বাংলা & English",
                        title = when (language) {
                            AppLanguage.BANGLA -> "${LawBooksData.chapters.size}টি আইনজীবী সহায়ক বই ও গাইড"
                            AppLanguage.HINDI -> "${LawBooksData.chapters.size} अधिवक्ता सहायक पुस्तकें व गाइड"
                            AppLanguage.ENGLISH -> "${LawBooksData.chapters.size} Advocate Helping Books (EN & বাংলা)"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "BNS, BNSS, BSA, CPC, NI 138, জমি, কর, সাইবার, আরবিট্রেশন, রিট, নোটারি ও চেম্বার গাইড — বাংলা ও ইংরেজিতে।"
                            AppLanguage.HINDI -> "BNS, BNSS, BSA, CPC, NI 138, संपत्ति, कर, साइबर, मध्यस्थता, रिट, नोटरी व चैंबर गाइड।"
                            AppLanguage.ENGLISH -> "Practical Bengali & English handbooks covering BNSS, BSA, CPC, Trial, Writs, Property, Tax, Cyber, Family & Audio."
                        },
                        testTag = "library_card_books",
                        onClick = onOpenBooks,
                    )
                }

                // Vakalatnama Section
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.HistoryEdu,
                        accentColor = Color(0xFF8C5D19),
                        badgeText = "${DraftTemplatesData.vakalatnamaTemplates.size} Ready • Editable",
                        title = when (language) {
                            AppLanguage.BANGLA -> "ওকালতনামা ড্রাফট (Ready & Editable)"
                            AppLanguage.HINDI -> "वकालतनामा ड्राफ्ट (Ready & Editable)"
                            AppLanguage.ENGLISH -> "Vakalatnama Draft Maker"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "সিভিল, ক্রিমিনাল, জামিন, রিট, পারিবারিক, NI 138 ও MACT — সরাসরি এডিট করে PDF করুন।"
                            AppLanguage.HINDI -> "दीवानी, फौजदारी, जमानत, रिट, पारिवारिक, NI 138 व MACT — सीधे संपादित कर PDF बनाएं।"
                            AppLanguage.ENGLISH -> "Ready-to-use & directly editable Civil, Criminal, Bail, Writ, Family, NI 138, MACT & PDF."
                        },
                        testTag = "library_card_vakalatnama",
                        onClick = onOpenVakalatnama,
                    )
                }

                // Notary Section
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.Description,
                        accentColor = Color(0xFF6A3D9A),
                        badgeText = "${DraftTemplatesData.notaryTemplates.size} Ready • Editable",
                        title = when (language) {
                            AppLanguage.BANGLA -> "নোটারি ড্রাফট (Ready & Editable)"
                            AppLanguage.HINDI -> "नोटरी ड्राफ्ट (Ready & Editable)"
                            AppLanguage.ENGLISH -> "Notary Drafts & Affidavits"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "নাম পরিবর্তন, হারানো নথি, ঠিকানা, আয়, GPA/SPA, ভাড়া ও ওয়ারিশান — সরাসরি এডিটযোগ্য।"
                            AppLanguage.HINDI -> "नाम परिवर्तन, दस्तावेज गुमशुदगी, पता, आय, GPA/SPA, किराया व वारिस — सीधे संपादन योग्य।"
                            AppLanguage.ENGLISH -> "Ready-to-use & directly editable Affidavits, GPA/SPA, Rent Agreement, Legal Heir & Bond."
                        },
                        testTag = "library_card_notary",
                        onClick = onOpenNotary,
                    )
                }

                // Bharatiya Updated Sangbidhan
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.AccountBalance,
                        accentColor = Color(0xFF9C2F39),
                        badgeText = "Up to 106th Amend.",
                        title = when (language) {
                            AppLanguage.BANGLA -> "ভারতীয় সংবিধান (আপডেটেড সংস্করণ)"
                            AppLanguage.HINDI -> "भारतीय संविधान (अद्यतन संस्करण)"
                            AppLanguage.ENGLISH -> "Constitution of India (Sangbidhan)"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "প্রস্তাবনা, মৌলিক অধিকার, কর্তব্য, রিট (৩২/২২৬), জরুরি অবস্থা ও ১০৬তম সংশোধনী পর্যন্ত।"
                            AppLanguage.HINDI -> "प्रस्तावना, मूल अधिकार, कर्तव्य, रिट (32/226), आपातकाल एवं 106वें संशोधन तक।"
                            AppLanguage.ENGLISH -> "Preamble, Fundamental Rights, Duties, Writs (32/226), Emergency & Amendments to 2023."
                        },
                        testTag = "library_card_constitution",
                        onClick = onOpenConstitution,
                    )
                }

                // Disclaimer Note
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Note: Central Acts index loaded from your attached 19-page PDF (891 Acts) with trilingual explanations, curated landmark judgments & audio TTS. Always verify official bare act notifications before court filing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun LibraryHubCard(
    icon: ImageVector,
    accentColor: Color,
    badgeText: String,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accentColor.copy(alpha = 0.14f),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.padding(12.dp).size(26.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                LibraryBadgePill(text = badgeText, color = accentColor)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
