package com.example.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.domain.library.ConstitutionData
import com.example.domain.library.CriminalLawSubsection
import com.example.domain.library.DraftTemplatesData
import com.example.domain.library.LawBooksData
import com.example.domain.library.NewCriminalLawsData

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdvocateLibraryHubScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onOpenNewLaws: () -> Unit,
    onOpenBooks: () -> Unit,
    onOpenVakalatnama: () -> Unit,
    onOpenNotary: () -> Unit,
    onOpenConstitution: () -> Unit,
    onOpenDirectory: () -> Unit = {},
    onOpenCriminalSubsection: (CriminalLawSubsection) -> Unit = {},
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
                                                AppLanguage.BANGLA -> "সম্পূর্ণ অফলাইন আইন ভান্ডার"
                                                AppLanguage.HINDI -> "संपूर्ण ऑफ़लाइन विधि संग्रह"
                                                AppLanguage.ENGLISH -> "Complete Offline Legal Library"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        )
                                        Text(
                                            text = "BNS • BNSS • BSA ↔ IPC • CrPC • IEA",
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
                                        Icons.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = Color(0xFFDCE6F4),
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = when (language) {
                                            AppLanguage.BANGLA -> "প্রতিটি ধারা, রায় ও সংবিধান বাংলা, ইংরেজি ও হিন্দিতে পড়ুন এবং অডিও আকারে শুনুন।"
                                            AppLanguage.HINDI -> "हर धारा, निर्णय और संविधान अंग्रेज़ी, बांग्ला व हिन्दी में पढ़ें और ऑडियो में सुनें।"
                                            AppLanguage.ENGLISH -> "Read & listen aloud to sections, judgments, books, and Constitution in English, Bengali & Hindi."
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

                // Flagship: Searchable Bilingual Indian Law & Legal Code Directory
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.Search,
                        accentColor = Color(0xFF0F6B78),
                        badgeText = "Bilingual EN/BN • JSON Import",
                        title = when (language) {
                            AppLanguage.BANGLA -> "ভারতীয় আইন ডিরেক্টরি (BNS, BNSS, BSA, সংবিধান)"
                            AppLanguage.HINDI -> "भारतीय विधि निर्देशिका (BNS, BNSS, BSA, संविधान)"
                            AppLanguage.ENGLISH -> "Indian Law & Legal Code Directory"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "সার্চ করুন IPC/BNS/Article, মূল আইন ও সহজ ব্যাখ্যা, উপধারা, বুকমার্ক, WhatsApp/PDF শেয়ার ও JSON ইমপোর্ট।"
                            AppLanguage.HINDI -> "खोजें IPC/BNS/Article, मूल कानून व सरल व्याख्या, उपधारा, बुकमार्क, PDF शेयर व JSON इम्पोर्ट।"
                            AppLanguage.ENGLISH -> "Smart search (BNS 103, IPC 302, চুরি), hierarchy, bookmarks, PDF share, dark/light & JSON bulk import."
                        },
                        testTag = "library_card_directory",
                        onClick = onOpenDirectory,
                    )
                }

                // Indian Criminal Law Library (6 Acts + Comparison + Judgments + Search + Admin)
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_criminal_law_section"),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LibraryBadgePill(
                                text = "Firestore • 6 Acts • 13-Tab Sections",
                                color = Color(0xFF1A4F8B),
                            )
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "ভারতীয় ফৌজদারি আইন লাইব্রেরি (সম্পূর্ণ ৬টি আইন)"
                                    AppLanguage.HINDI -> "भारतीय दंड विधि पुस्तकालय (6 अधिनियम)"
                                    AppLanguage.ENGLISH -> "Indian Criminal Law Library (6 Acts)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "BNS (১–৩৫৮), BNSS (১–৫৩১), BSA (১–১৭০), IPC (১–৫১১), CrPC (১–৪৮৪), IEA (১–১৬৭), তুলনা, রায়, সার্চ ও Admin ইমপোর্ট।"
                                    AppLanguage.HINDI -> "BNS (1–358), BNSS (1–531), BSA (1–170), IPC (1–511), CrPC (1–484), IEA (1–167), तुलना, निर्णय, खोज व Admin।"
                                    AppLanguage.ENGLISH -> "Verified Bare Act + সহজ বাংলা ব্যাখ্যা, Old vs New comparison, Landmark Judgments, Search & Admin staged import."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                CriminalLawSubsection.entries.forEach { sub ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onOpenCriminalSubsection(sub) },
                                        label = { Text(sub.label, maxLines = 1) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("library_crim_${sub.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 1: BNS / BNSS / BSA <-> IPC / CrPC / IEA
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.Gavel,
                        accentColor = Color(0xFF1A4F8B),
                        badgeText = "${NewCriminalLawsData.allSections.size}+ Sections & Judgments",
                        title = when (language) {
                            AppLanguage.BANGLA -> "নতুন আইন: BNS / BNSS / BSA ↔ IPC / CrPC / IEA"
                            AppLanguage.HINDI -> "नए कानून: BNS / BNSS / BSA ↔ IPC / CrPC / IEA"
                            AppLanguage.ENGLISH -> "BNS / BNSS / BSA ↔ IPC / CrPC / IEA"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "সমস্ত ধারা, উপধারা, শাস্তির বিবরণ, ক্রস-রেফারেন্স ও সুপ্রিম কোর্টের রায় + অডিও।"
                            AppLanguage.HINDI -> "सभी धाराएँ, उपधाराएँ, दंड विवरण, क्रॉस-रेफरेंस एवं सर्वोच्च न्यायालय निर्णय + ऑडियो।"
                            AppLanguage.ENGLISH -> "Sub-sections, IPC/CrPC/IEA mapping, offence status, landmark judgments & audio."
                        },
                        testTag = "library_card_new_laws",
                        onClick = onOpenNewLaws,
                    )
                }

                // Section 2: Law Books & Guides
                item {
                    LibraryHubCard(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        accentColor = Color(0xFF2E6B4F),
                        badgeText = "${LawBooksData.chapters.size} Books & Guides",
                        title = when (language) {
                            AppLanguage.BANGLA -> "আইন সংক্রান্ত বই ও ব্যবহারিক গাইড"
                            AppLanguage.HINDI -> "विधि पुस्तकें एवं व्यावहारिक गाइड"
                            AppLanguage.ENGLISH -> "Law Books & Practice Guides"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "CPC, তামাদি আইন, NI Act 138, জমি/মিউটেশন, চুক্তি, পারিবারিক, ক্রেতা সুরক্ষা ও MACT।"
                            AppLanguage.HINDI -> "CPC, परिसीमा, NI Act 138, भूमि/म्यूटेशन, संविदा, पारिवारिक, उपभोक्ता एवं MACT।"
                            AppLanguage.ENGLISH -> "CPC, Limitation, NI Act 138, Property/Mutation, Contract, Family, Consumer & MACT."
                        },
                        testTag = "library_card_books",
                        onClick = onOpenBooks,
                    )
                }

                // Section 3: Vakalatnama Section
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.HistoryEdu,
                        accentColor = Color(0xFF8C5D19),
                        badgeText = "${DraftTemplatesData.vakalatnamaTemplates.size} Case Templates",
                        title = when (language) {
                            AppLanguage.BANGLA -> "ওকালতনামা ড্রাফট (Vakalatnama Maker)"
                            AppLanguage.HINDI -> "वकालतनामा ड्राफ्ट (Vakalatnama Maker)"
                            AppLanguage.ENGLISH -> "Vakalatnama Draft Maker"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "সিভিল, ক্রিমিনাল, জামিন, হাইকোর্ট রিট, পারিবারিক, NI 138, MACT ও রাজস্ব ওকালতনামা PDF।"
                            AppLanguage.HINDI -> "दीवानी, फौजदारी, जमानत, रिट, पारिवारिक, NI 138, MACT व राजस्व वकालतनामा PDF।"
                            AppLanguage.ENGLISH -> "Ready-to-fill Civil, Criminal, Bail, Writ, Family, NI 138, Consumer, MACT & PDF export."
                        },
                        testTag = "library_card_vakalatnama",
                        onClick = onOpenVakalatnama,
                    )
                }

                // Section 4: Notary Section
                item {
                    LibraryHubCard(
                        icon = Icons.Filled.Description,
                        accentColor = Color(0xFF6A3D9A),
                        badgeText = "${DraftTemplatesData.notaryTemplates.size} Notary Drafts",
                        title = when (language) {
                            AppLanguage.BANGLA -> "নোটারি ড্রাফট (Affidavit, GPA, Rent, Bond)"
                            AppLanguage.HINDI -> "नोटरी ड्राफ्ट (शपथपत्र, GPA, किराया, बंधपत्र)"
                            AppLanguage.ENGLISH -> "Notary Drafts & Affidavits"
                        },
                        subtitle = when (language) {
                            AppLanguage.BANGLA -> "নাম পরিবর্তন, হারানো নথি, ঠিকানা, আয়, জন্মতারিখ, বিবাহ, GPA/SPA, ভাড়ার চুক্তি ও ওয়ারিশান।"
                            AppLanguage.HINDI -> "नाम परिवर्तन, दस्तावेज गुमशुदगी, पता, आय, जन्मतिथि, विवाह, GPA/SPA, किराया व वारिस।"
                            AppLanguage.ENGLISH -> "Name Change, Lost Doc, Address, Income, DOB, Marriage, GPA/SPA, Rent, Legal Heir & Bond."
                        },
                        testTag = "library_card_notary",
                        onClick = onOpenNotary,
                    )
                }

                // Section 5: Bharatiya Updated Sangbidhan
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
                            text = "Note: Offline reference summaries & editable draft templates for practicing advocates. Always verify final statutory notifications and local court format rules before filing.",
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
