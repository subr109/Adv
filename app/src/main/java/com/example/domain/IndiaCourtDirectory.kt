package com.example.domain

/**
 * Offline directory of Indian States/UTs, state-wise districts, district-wise courts,
 * case types, and registration years (2000-2050) for AdvocateDesk's Add Case workflow.
 */
object IndiaCourtDirectory {

    const val OTHER_OPTION = "Other (Type Manually)"

    val years: List<String> = (2000..2050).map { it.toString() }

    val stateDistricts: Map<String, List<String>> = linkedMapOf(
        "Andhra Pradesh" to listOf(
            "Anantapur", "Chittoor", "East Godavari", "Eluru", "Guntur", "Kadapa",
            "Kakinada", "Krishna", "Kurnool", "Nandyal", "Nellore", "Ongole (Prakasam)",
            "Srikakulam", "Tirupati", "Vijayawada (NTR)", "Visakhapatnam", "Vizianagaram",
            "West Godavari",
        ),
        "Arunachal Pradesh" to listOf(
            "Changlang", "East Kameng", "East Siang", "Itanagar Capital Complex", "Lohit",
            "Lower Subansiri", "Papum Pare", "Tawang", "Tirap", "West Kameng", "West Siang",
        ),
        "Assam" to listOf(
            "Barpeta", "Bongaigaon", "Cachar", "Darrang", "Dhemaji", "Dhubri", "Dibrugarh",
            "Goalpara", "Golaghat", "Hailakandi", "Jorhat", "Kamrup", "Kamrup Metropolitan",
            "Karbi Anglong", "Karimganj", "Kokrajhar", "Lakhimpur", "Morigaon", "Nagaon",
            "Nalbari", "Sivasagar", "Sonitpur", "Tinsukia",
        ),
        "Bihar" to listOf(
            "Araria", "Aurangabad", "Banka", "Begusarai", "Bhagalpur", "Bhojpur", "Buxar",
            "Darbhanga", "East Champaran", "Gaya", "Gopalganj", "Jamui", "Jehanabad",
            "Kaimur", "Katihar", "Khagaria", "Kishanganj", "Madhubani", "Munger",
            "Muzaffarpur", "Nalanda", "Nawada", "Patna", "Purnia", "Rohtas", "Saharsa",
            "Samastipur", "Saran", "Siwan", "Vaishali", "West Champaran",
        ),
        "Chhattisgarh" to listOf(
            "Bastar", "Bilaspur", "Dantewada", "Dhamtari", "Durg", "Janjgir-Champa",
            "Jashpur", "Korba", "Koriya", "Mahasamund", "Raigarh", "Raipur", "Rajnandgaon",
            "Surguja",
        ),
        "Goa" to listOf("North Goa", "South Goa"),
        "Gujarat" to listOf(
            "Ahmedabad", "Amreli", "Anand", "Banaskantha", "Bharuch", "Bhavnagar", "Dahod",
            "Gandhinagar", "Jamnagar", "Junagadh", "Kachchh", "Kheda", "Mehsana", "Morbi",
            "Navsari", "Panchmahal", "Patan", "Porbandar", "Rajkot", "Sabarkantha", "Surat",
            "Surendranagar", "Vadodara", "Valsad",
        ),
        "Haryana" to listOf(
            "Ambala", "Bhiwani", "Faridabad", "Fatehabad", "Gurugram", "Hisar", "Jhajjar",
            "Jind", "Kaithal", "Karnal", "Kurukshetra", "Mahendragarh", "Nuh", "Palwal",
            "Panchkula", "Panipat", "Rewari", "Rohtak", "Sirsa", "Sonipat", "Yamunanagar",
        ),
        "Himachal Pradesh" to listOf(
            "Bilaspur", "Chamba", "Hamirpur", "Kangra", "Kinnaur", "Kullu", "Lahaul & Spiti",
            "Mandi", "Shimla", "Sirmaur", "Solan", "Una",
        ),
        "Jharkhand" to listOf(
            "Bokaro", "Chatra", "Deoghar", "Dhanbad", "Dumka", "East Singhbhum (Jamshedpur)",
            "Garhwa", "Giridih", "Godda", "Gumla", "Hazaribagh", "Jamtara", "Khunti",
            "Koderma", "Latehar", "Lohardaga", "Pakur", "Palamu", "Ramgarh", "Ranchi",
            "Sahibganj", "Seraikela Kharsawan", "Simdega", "West Singhbhum",
        ),
        "Karnataka" to listOf(
            "Bagalkot", "Ballari", "Belagavi", "Bengaluru Rural", "Bengaluru Urban", "Bidar",
            "Chamarajanagar", "Chikkaballapur", "Chikkamagaluru", "Chitradurga",
            "Dakshina Kannada (Mangaluru)", "Davanagere", "Dharwad", "Gadag", "Hassan",
            "Haveri", "Kalaburagi", "Kodagu", "Kolar", "Koppal", "Mandya", "Mysuru",
            "Raichur", "Ramanagara", "Shivamogga", "Tumakuru", "Udupi", "Uttara Kannada",
            "Vijayapura", "Yadgir",
        ),
        "Kerala" to listOf(
            "Alappuzha", "Ernakulam (Kochi)", "Idukki", "Kannur", "Kasaragod", "Kollam",
            "Kottayam", "Kozhikode", "Malappuram", "Palakkad", "Pathanamthitta",
            "Thiruvananthapuram", "Thrissur", "Wayanad",
        ),
        "Madhya Pradesh" to listOf(
            "Balaghat", "Betul", "Bhind", "Bhopal", "Chhatarpur", "Chhindwara", "Damoh",
            "Dewas", "Dhar", "Guna", "Gwalior", "Hoshangabad (Narmadapuram)", "Indore",
            "Jabalpur", "Katni", "Khandwa", "Khargone", "Mandsaur", "Morena", "Neemuch",
            "Ratlam", "Rewa", "Sagar", "Satna", "Sehore", "Seoni", "Shahdol", "Shivpuri",
            "Ujjain", "Vidisha",
        ),
        "Maharashtra" to listOf(
            "Ahmednagar", "Akola", "Amravati", "Aurangabad (Chhatrapati Sambhajinagar)",
            "Beed", "Bhandara", "Buldhana", "Chandrapur", "Dhule", "Gadchiroli", "Gondia",
            "Hingoli", "Jalgaon", "Jalna", "Kolhapur", "Latur", "Mumbai City",
            "Mumbai Suburban", "Nagpur", "Nanded", "Nandurbar", "Nashik", "Osmanabad",
            "Palghar", "Parbhani", "Pune", "Raigad", "Ratnagiri", "Sangli", "Satara",
            "Sindhudurg", "Solapur", "Thane", "Wardha", "Washim", "Yavatmal",
        ),
        "Manipur" to listOf(
            "Bishnupur", "Chandel", "Churachandpur", "Imphal East", "Imphal West",
            "Senapati", "Tamenglong", "Thoubal", "Ukhrul",
        ),
        "Meghalaya" to listOf(
            "East Garo Hills", "East Jaintia Hills", "East Khasi Hills (Shillong)",
            "Ri-Bhoi", "South Garo Hills", "West Garo Hills (Tura)", "West Jaintia Hills",
            "West Khasi Hills",
        ),
        "Mizoram" to listOf(
            "Aizawl", "Champhai", "Kolasib", "Lawngtlai", "Lunglei", "Mamit", "Saiha", "Serchhip",
        ),
        "Nagaland" to listOf(
            "Dimapur", "Kiphire", "Kohima", "Longleng", "Mokokchung", "Mon", "Peren", "Phek",
            "Tuensang", "Wokha", "Zunheboto",
        ),
        "Odisha" to listOf(
            "Angul", "Balangir", "Balasore", "Bargarh", "Bhadrak", "Boudh", "Cuttack",
            "Deogarh", "Dhenkanal", "Gajapati", "Ganjam", "Jagatsinghpur", "Jajpur",
            "Jharsuguda", "Kalahandi", "Kandhamal", "Kendrapara", "Kendujhar", "Khordha (Bhubaneswar)",
            "Koraput", "Malkangiri", "Mayurbhanj", "Nabarangpur", "Nayagarh", "Nuapada",
            "Puri", "Rayagada", "Sambalpur", "Subarnapur", "Sundargarh",
        ),
        "Punjab" to listOf(
            "Amritsar", "Barnala", "Bathinda", "Faridkot", "Fatehgarh Sahib", "Fazilka",
            "Ferozepur", "Gurdaspur", "Hoshiarpur", "Jalandhar", "Kapurthala", "Ludhiana",
            "Mansa", "Moga", "Mohali (SAS Nagar)", "Muktsar", "Pathankot", "Patiala",
            "Rupnagar", "Sangrur", "SBS Nagar (Nawanshahr)", "Tarn Taran",
        ),
        "Rajasthan" to listOf(
            "Ajmer", "Alwar", "Banswara", "Baran", "Barmer", "Bharatpur", "Bhilwara",
            "Bikaner", "Bundi", "Chittorgarh", "Churu", "Dausa", "Dholpur", "Dungarpur",
            "Ganganagar", "Hanumangarh", "Jaipur", "Jaisalmer", "Jalore", "Jhalawar",
            "Jhunjhunu", "Jodhpur", "Karauli", "Kota", "Nagaur", "Pali", "Pratapgarh",
            "Rajsamand", "Sawai Madhopur", "Sikar", "Sirohi", "Tonk", "Udaipur",
        ),
        "Sikkim" to listOf("Gangtok (East)", "Gyalshing (West)", "Mangan (North)", "Namchi (South)"),
        "Tamil Nadu" to listOf(
            "Chengalpattu", "Chennai", "Coimbatore", "Cuddalore", "Dharmapuri", "Dindigul",
            "Erode", "Kanchipuram", "Kanyakumari", "Karur", "Krishnagiri", "Madurai",
            "Nagapattinam", "Namakkal", "Nilgiris", "Perambalur", "Pudukkottai",
            "Ramanathapuram", "Salem", "Sivaganga", "Thanjavur", "Theni", "Thoothukudi",
            "Tiruchirappalli", "Tirunelveli", "Tiruppur", "Tiruvallur", "Tiruvannamalai",
            "Vellore", "Viluppuram", "Virudhunagar",
        ),
        "Telangana" to listOf(
            "Adilabad", "Bhadradri Kothagudem", "Hyderabad", "Jagtial", "Jangaon",
            "Kamareddy", "Karimnagar", "Khammam", "Mahabubnagar", "Mancherial", "Medak",
            "Medchal-Malkajgiri", "Nalgonda", "Nizamabad", "Peddapalli", "Rangareddy",
            "Sangareddy", "Siddipet", "Suryapet", "Vikarabad", "Warangal",
        ),
        "Tripura" to listOf(
            "Dhalai", "Gomati", "Khowai", "North Tripura", "Sepahijala", "South Tripura",
            "Unakoti", "West Tripura (Agartala)",
        ),
        "Uttar Pradesh" to listOf(
            "Agra", "Aligarh", "Amethi", "Amroha", "Ayodhya", "Azamgarh", "Bahraich",
            "Ballia", "Banda", "Barabanki", "Bareilly", "Basti", "Bijnor", "Budaun",
            "Bulandshahr", "Chandauli", "Deoria", "Etah", "Etawah", "Farrukhabad",
            "Fatehpur", "Firozabad", "Gautam Buddha Nagar (Noida)", "Ghaziabad", "Ghazipur",
            "Gonda", "Gorakhpur", "Hardoi", "Hathras", "Jaunpur", "Jhansi", "Kannauj",
            "Kanpur Dehat", "Kanpur Nagar", "Lakhimpur Kheri", "Lucknow", "Mathura",
            "Meerut", "Mirzapur", "Moradabad", "Muzaffarnagar", "Pilibhit", "Pratapgarh",
            "Prayagraj", "Raebareli", "Rampur", "Saharanpur", "Shahjahanpur", "Sitapur",
            "Sultanpur", "Unnao", "Varanasi",
        ),
        "Uttarakhand" to listOf(
            "Almora", "Bageshwar", "Chamoli", "Champawat", "Dehradun", "Haridwar",
            "Nainital", "Pauri Garhwal", "Pithoragarh", "Rudraprayag", "Tehri Garhwal",
            "Udham Singh Nagar", "Uttarkashi",
        ),
        "West Bengal" to listOf(
            "Alipurduar", "Bankura", "Birbhum", "Cooch Behar", "Dakshin Dinajpur",
            "Darjeeling", "Hooghly", "Howrah", "Jalpaiguri", "Jhargram", "Kalimpong",
            "Kolkata", "Malda", "Murshidabad", "Nadia", "North 24 Parganas",
            "Paschim Bardhaman", "Paschim Medinipur", "Purba Bardhaman", "Purba Medinipur",
            "Purulia", "South 24 Parganas", "Uttar Dinajpur",
        ),
        // Union Territories
        "Andaman and Nicobar Islands" to listOf("Nicobar", "North and Middle Andaman", "South Andaman (Port Blair)"),
        "Chandigarh" to listOf("Chandigarh"),
        "Dadra and Nagar Haveli and Daman and Diu" to listOf("Dadra and Nagar Haveli", "Daman", "Diu"),
        "Delhi" to listOf(
            "Central Delhi", "East Delhi", "New Delhi", "North Delhi", "North East Delhi",
            "North West Delhi", "Shahdara", "South Delhi", "South East Delhi",
            "South West Delhi", "West Delhi",
        ),
        "Jammu and Kashmir" to listOf(
            "Anantnag", "Bandipora", "Baramulla", "Budgam", "Doda", "Ganderbal", "Jammu",
            "Kathua", "Kishtwar", "Kulgam", "Kupwara", "Poonch", "Pulwama", "Rajouri",
            "Ramban", "Reasi", "Samba", "Shopian", "Srinagar", "Udhampur",
        ),
        "Ladakh" to listOf("Kargil", "Leh"),
        "Lakshadweep" to listOf("Lakshadweep"),
        "Puducherry" to listOf("Karaikal", "Mahe", "Puducherry", "Yanam"),
    )

    val states: List<String> = stateDistricts.keys.toList()

    fun districtsForState(state: String): List<String> {
        val list = stateDistricts[state].orEmpty()
        return list + OTHER_OPTION
    }

    const val KAKDWIP_COURT_NAME = "Kakdwip Court"

    val kakdwipCourtroomOptions: List<String> = listOf(
        "A.C.J.M Court",
        "J.M Court",
        "A.D.J -1 Court",
        "A.D.J -2 Court",
        "Civil Judge (Jr. Division)",
        "A.C.J.M- Cum Civil Judge (Sr. Division)",
        "S.D.M Court",
        OTHER_OPTION,
    )

    fun courtroomOptionsForCourt(courtName: String): List<String> {
        return if (
            courtName.trim().equals(KAKDWIP_COURT_NAME, ignoreCase = true) ||
            courtName.contains("Kakdwip", ignoreCase = true)
        ) {
            kakdwipCourtroomOptions
        } else {
            emptyList()
        }
    }

    private val specialDistrictCourts: Map<String, List<String>> = mapOf(
        "West Bengal|Kolkata" to listOf(
            "Calcutta High Court (Original Side)",
            "Calcutta High Court (Appellate Side)",
            "City Civil Court, Calcutta",
            "City Sessions Court, Calcutta",
            "Chief Metropolitan Magistrate (CMM) Court, Calcutta",
            "Bankshall Court, Calcutta",
            "Small Causes Court (Presidency), Calcutta",
            "Family Court, Calcutta",
            "Commercial Court, Rajarhat",
            "Special CBI Court, Calcutta",
            "West Bengal State Consumer Disputes Redressal Commission",
            "Kolkata District Consumer Forum",
            "DRT Kolkata (I / II / III)",
            "NCLT Kolkata Bench",
            "West Bengal Land Reforms & Tenancy Tribunal",
        ),
        "West Bengal|South 24 Parganas" to listOf(
            "Alipore District & Sessions Judge Court",
            "Alipore Police Court (CJM / ACJM)",
            "Civil Judge (Sr. Div.), Alipore",
            "Civil Judge (Jr. Div.), Alipore",
            "Baruipur Sub-Divisional Court",
            "Diamond Harbour Sub-Divisional Court",
            KAKDWIP_COURT_NAME,
            "Canning Court",
            "Sealdah Court (ACJM / Addl. Sessions)",
            "Family Court, South 24 Parganas",
            "South 24 Parganas District Consumer Commission",
        ),
        "West Bengal|North 24 Parganas" to listOf(
            "Barasat District & Sessions Judge Court",
            "Barasat CJM / ACJM Court",
            "Barrackpore Sub-Divisional Court",
            "Basirhat Sub-Divisional Court",
            "Bangaon Sub-Divisional Court",
            "Bidhannagar ACJM Court",
            "Civil Judge (Sr. Div.), Barasat",
            "Civil Judge (Jr. Div.), Barasat",
            "Family Court, Barasat",
            "Commercial Court, Rajarhat",
        ),
        "West Bengal|Howrah" to listOf(
            "Howrah District & Sessions Judge Court",
            "Howrah CJM / ACJM Court",
            "Uluberia Sub-Divisional Court",
            "Civil Judge (Sr. Div.), Howrah",
            "Civil Judge (Jr. Div.), Howrah",
            "Family Court, Howrah",
            "Howrah Consumer Disputes Redressal Commission",
        ),
        "West Bengal|Hooghly" to listOf(
            "Chinsurah District & Sessions Judge Court",
            "Chinsurah CJM Court",
            "Serampore Sub-Divisional Court",
            "Chandernagore Sub-Divisional Court",
            "Arambagh Sub-Divisional Court",
            "Family Court, Hooghly",
        ),
        "West Bengal|Darjeeling" to listOf(
            "Darjeeling District & Sessions Judge Court",
            "Siliguri ACJM / Addl. District Judge Court",
            "Kurseong Court",
            "Mirik Court",
            "Jalpaiguri Circuit Bench, Calcutta High Court",
        ),
        "Delhi|New Delhi" to listOf(
            "Supreme Court of India",
            "High Court of Delhi",
            "Patiala House Courts Complex",
            "Rouse Avenue Courts Complex",
            "Family Court, Patiala House",
            "NCLAT / NCLT New Delhi",
            "CAT Principal Bench, New Delhi",
            "NCDRC, New Delhi",
        ),
        "Delhi|Central Delhi" to listOf("Tis Hazari Courts Complex", "Family Court, Tis Hazari"),
        "Delhi|East Delhi" to listOf("Karkardooma Courts Complex"),
        "Delhi|Shahdara" to listOf("Karkardooma Courts Complex"),
        "Delhi|South Delhi" to listOf("Saket Courts Complex"),
        "Delhi|South East Delhi" to listOf("Saket Courts Complex"),
        "Delhi|South West Delhi" to listOf("Dwarka Courts Complex"),
        "Delhi|West Delhi" to listOf("Tis Hazari Courts Complex"),
        "Delhi|North West Delhi" to listOf("Rohini Courts Complex"),
        "Delhi|North Delhi" to listOf("Rohini Courts Complex"),
        "Maharashtra|Mumbai City" to listOf(
            "Bombay High Court (Original Side)",
            "Bombay High Court (Appellate Side)",
            "City Civil & Sessions Court, Mumbai",
            "Esplanade CMM Court",
            "Small Causes Court, Mumbai",
            "Family Court, Bandra",
            "NCLT Mumbai Bench",
        ),
        "Maharashtra|Mumbai Suburban" to listOf(
            "Dindoshi City Civil & Sessions Court",
            "Bandra Metropolitan Magistrate Court",
            "Andheri Metropolitan Magistrate Court",
            "Borivali Metropolitan Magistrate Court",
            "Family Court, Bandra",
        ),
        "Karnataka|Bengaluru Urban" to listOf(
            "High Court of Karnataka, Bengaluru",
            "City Civil & Sessions Court, Bengaluru",
            "Chief Metropolitan Magistrate Court, Bengaluru",
            "Mayo Hall Courts Complex",
            "Family Court, Bengaluru",
            "Commercial Court, Bengaluru",
        ),
        "Tamil Nadu|Chennai" to listOf(
            "Madras High Court",
            "City Civil Court, Chennai",
            "Metropolitan Magistrate Court, Egmore",
            "Metropolitan Magistrate Court, Saidapet",
            "Small Causes Court, Chennai",
            "Family Court, Chennai",
        ),
        "Telangana|Hyderabad" to listOf(
            "High Court for the State of Telangana",
            "City Civil Court, Hyderabad",
            "Metropolitan Sessions Judge Court, Nampally",
            "Family Court, Hyderabad",
        ),
    )

    private val highCourtByState: Map<String, String> = mapOf(
        "West Bengal" to "Calcutta High Court",
        "Delhi" to "High Court of Delhi",
        "Maharashtra" to "Bombay High Court",
        "Goa" to "High Court of Bombay at Goa",
        "Karnataka" to "High Court of Karnataka",
        "Tamil Nadu" to "Madras High Court",
        "Kerala" to "High Court of Kerala",
        "Telangana" to "High Court for the State of Telangana",
        "Andhra Pradesh" to "High Court of Andhra Pradesh",
        "Uttar Pradesh" to "Allahabad High Court",
        "Bihar" to "Patna High Court",
        "Gujarat" to "High Court of Gujarat",
        "Rajasthan" to "Rajasthan High Court",
        "Madhya Pradesh" to "High Court of Madhya Pradesh",
        "Assam" to "Gauhati High Court",
        "Odisha" to "High Court of Orissa",
        "Jharkhand" to "Jharkhand High Court",
        "Chhattisgarh" to "High Court of Chhattisgarh",
        "Punjab" to "Punjab and Haryana High Court",
        "Haryana" to "Punjab and Haryana High Court",
        "Chandigarh" to "Punjab and Haryana High Court",
        "Himachal Pradesh" to "High Court of Himachal Pradesh",
        "Uttarakhand" to "High Court of Uttarakhand",
        "Jammu and Kashmir" to "High Court of J&K and Ladakh",
        "Tripura" to "High Court of Tripura",
        "Manipur" to "High Court of Manipur",
        "Meghalaya" to "High Court of Meghalaya",
        "Sikkim" to "High Court of Sikkim",
    )

    fun courtsForDistrict(state: String, district: String): List<String> {
        if (district.isBlank() || district == OTHER_OPTION) {
            return listOf(OTHER_OPTION)
        }
        val key = "$state|$district"
        val custom = specialDistrictCourts[key]
        if (custom != null) return custom + OTHER_OPTION

        val hc = highCourtByState[state]
        val list = buildList {
            add("District & Sessions Court, $district")
            add("Additional District Judge (ADJ) Court, $district")
            add("Chief Judicial Magistrate (CJM) Court, $district")
            add("Additional Chief Judicial Magistrate (ACJM) Court, $district")
            add("Judicial Magistrate (JM) Court, $district")
            add("Civil Judge (Senior Division), $district")
            add("Civil Judge (Junior Division), $district")
            add("Family Court, $district")
            add("Fast Track / Special Court, $district")
            add("Commercial Court, $district")
            add("Motor Accident Claims Tribunal (MACT), $district")
            add("District Consumer Disputes Redressal Commission, $district")
            add("Labour / Industrial Court, $district")
            add("Executive Magistrate / SDM Court, $district")
            if (hc != null) add(hc)
            add(OTHER_OPTION)
        }
        return list
    }

    val caseTypes: List<String> = listOf(
        // Civil
        "Title Suit (TS)",
        "Money Suit (MS)",
        "Civil Suit (CS)",
        "Partition Suit",
        "Injunction Suit",
        "Specific Performance Suit",
        "Ejectment / Eviction Suit",
        "Execution Case (Title / Money)",
        "Title Appeal (TA)",
        "Money Appeal (MA)",
        "Civil Misc. Case (Misc. Case)",
        "Civil Revision (CO / CR)",
        "Succession Certificate Case",
        "Probate / Letters of Administration",
        "Insolvency Case",
        "Land Acquisition Reference (LAR)",
        "Commercial Suit (CS-COM)",
        "Arbitration Petition (AP / Arb.)",
        "Pre-Emption Case (Misc. L.R.)",
        // Criminal
        "G.R. Case (Police / Cognizable)",
        "C.R. Case (Complaint Case)",
        "Sessions Case (SC)",
        "Sessions Trial (ST)",
        "Bail Application (BA / B.A.)",
        "Anticipatory Bail (CRM-A / ABA)",
        "Criminal Misc. Case (Crl. Misc.)",
        "Criminal Appeal (Crl. A.)",
        "Criminal Revision (CRR)",
        "NI Act Section 138 (Cheque Bounce)",
        "Maintenance Case (125 CrPC / 144 BNSS)",
        "Domestic Violence (PWDV Act)",
        "POCSO Special Case",
        "NDPS Special Case",
        "Anti-Corruption / Vigilance Case",
        "Cyber Crime Case",
        "Arms / Explosive Act Case",
        "Traffic / Motor Vehicle Case",
        "Excise Case",
        "Warrant / Summons Trial Case",
        "Quashing Petition (482 CrPC / 528 BNSS)",
        // Writ / Constitutional / Appellate
        "Writ Petition - Civil (WPA / WP(C))",
        "Writ Petition - Criminal (WP(Crl.))",
        "Public Interest Litigation (PIL)",
        "Habeas Corpus Petition",
        "Writ Appeal (MAT / WA)",
        "First Appeal (FA / FMA)",
        "Second Appeal (SA)",
        "Contempt Petition (CPAN)",
        "Review Petition (RVW)",
        "Transfer Petition (TP)",
        "Special Leave Petition (SLP)",
        // Family & Matrimonial
        "Matrimonial Suit (MAT Suit / HMA)",
        "Divorce Petition (Contested)",
        "Mutual Consent Divorce",
        "Restitution of Conjugal Rights (RCR)",
        "Child Custody / Guardianship (G&W)",
        "Adoption Petition",
        // Tribunals & Special Forums
        "Motor Accident Claim (MACT)",
        "Consumer Complaint (CC / DCDRC)",
        "DRT / SARFAESI (OA / SA)",
        "NCLT / Insolvency (IBC)",
        "Labour / Industrial Dispute",
        "Workmen's Compensation Case",
        "Service Matter (CAT / SAT)",
        "RERA Complaint",
        "Rent Control Case",
        "Cooperative Society Dispute",
        "GST / Indirect Tax Appeal",
        "Income Tax Appeal (ITA)",
        "Electricity Act Case",
        "Land Reforms / Mutation / BL&LRO",
        "Waqf / Charity Tribunal Case",
        "Revenue / Certificate Case",
        OTHER_OPTION,
    )

    fun formatCaseReference(caseType: String, caseNumber: String, caseYear: String): String {
        val shortType = caseType.substringAfter("(").substringBefore(")").takeIf {
            caseType.contains("(") && caseType.contains(")") && it.length <= 16
        } ?: caseType.take(18)
        return when {
            caseNumber.isNotBlank() && caseYear.isNotBlank() -> "$shortType $caseNumber/$caseYear".trim()
            caseNumber.isNotBlank() -> "$shortType $caseNumber".trim()
            caseYear.isNotBlank() -> "$shortType ($caseYear)".trim()
            else -> shortType.trim()
        }
    }

    fun composeCaseTitle(
        petitioners: List<String>,
        respondents: List<String>,
        fallback: String = "Untitled Case",
    ): String {
        val pList = petitioners.map { it.trim() }.filter { it.isNotBlank() }
        val rList = respondents.map { it.trim() }.filter { it.isNotBlank() }
        val pPart = when {
            pList.isEmpty() -> ""
            pList.size == 1 -> pList.first()
            pList.size == 2 -> "${pList.first()} & Anr."
            else -> "${pList.first()} & Ors."
        }
        val rPart = when {
            rList.isEmpty() -> ""
            rList.size == 1 -> rList.first()
            rList.size == 2 -> "${rList.first()} & Anr."
            else -> "${rList.first()} & Ors."
        }
        return when {
            pPart.isNotBlank() && rPart.isNotBlank() -> "$pPart vs $rPart"
            pPart.isNotBlank() -> pPart
            rPart.isNotBlank() -> "vs $rPart"
            else -> fallback
        }
    }
}
