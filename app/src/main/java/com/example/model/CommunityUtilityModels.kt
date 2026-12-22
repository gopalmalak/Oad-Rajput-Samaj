package com.example.model

enum class SamajServiceModule(
    val hindiTitle: String,
    val englishSubtitle: String,
    val shortBadge: String
) {
    MATRIMONY(
        hindiTitle = "समाज वैवाहिक केंद्र",
        englishSubtitle = "Matrimony & Gotra Filter",
        shortBadge = "वर / वधू रिश्ते"
    ),
    JOBS_BUSINESS(
        hindiTitle = "व्यापार व रोजगार हब",
        englishSubtitle = "Jobs & Business Directory",
        shortBadge = "नौकरी व व्यापार"
    ),
    BLOOD_SOS(
        hindiTitle = "आपातकालीन रक्तदान SOS",
        englishSubtitle = "Emergency Blood Donor Network",
        shortBadge = "रक्तदाता खोजें"
    ),
    EVENTS_CONDOLENCE(
        hindiTitle = "उत्सव व शोक संदेश बोर्ड",
        englishSubtitle = "Calendar, Events & Condolence",
        shortBadge = "कैलेंडर व पगड़ी"
    ),
    EDUCATION_MENTORSHIP(
        hindiTitle = "शिक्षा व प्रशासनिक मार्गदर्शन",
        englishSubtitle = "IAS/IPS/RAS/Engineer Mentors",
        shortBadge = "करियर मेंटरशिप"
    ),
    DIGITAL_ID_CARD(
        hindiTitle = "डिजिटल पहचान पत्र",
        englishSubtitle = "Verified Digital Samaj ID Card",
        shortBadge = "QR पहचान पत्र"
    ),
    DONATION_RECEIPTS(
        hindiTitle = "पारदर्शी दान व ई-रसीद",
        englishSubtitle = "Transparent Donation & E-Receipts",
        shortBadge = "मंदिर व कोष दान"
    ),
    DHARMASHALA_BOOKING(
        hindiTitle = "धर्मशाला व छात्रावास बुकिंग",
        englishSubtitle = "Dharmashala & Student Hostel Booking",
        shortBadge = "रूम व हॉस्टल"
    ),
    LEGAL_ADMIN_AID(
        hindiTitle = "कानूनी व प्रशासनिक सहायता",
        englishSubtitle = "Legal & Police/Administrative Aid Cell",
        shortBadge = "विधिक प्रकोष्ठ"
    ),
    COMMUNITY_POLLS(
        hindiTitle = "समाज पंचायत व वोटिंग",
        englishSubtitle = "Digital Community Panchayat & Polls",
        shortBadge = "लाइव वोटिंग"
    ),
    EMERGENCY_RADAR(
        hindiTitle = "आपातकालीन लाइव रडार व रूट",
        englishSubtitle = "Two-Way Live Emergency Location & Route Tracking",
        shortBadge = "लाइव GPS मदद"
    )
}

// ============================================================================
// 1. MATRIMONY HUB MODELS (समाज वैवाहिक केंद्र)
// ============================================================================

enum class MatrimonyGender(val hindiLabel: String) {
    GROOM("वर (Groom)"),
    BRIDE("वधू (Bride)")
}

enum class ManglikStatus(val hindiLabel: String) {
    NON_MANGLIK("अमांगलिक (Non-Manglik)"),
    MANGLIK("मांगलिक (Manglik)"),
    ANSHIK("आंशिक मांगलिक (Anshik)")
}

data class MatrimonyProfile(
    val id: String,
    val fullName: String,
    val gender: MatrimonyGender,
    val age: Int,
    val heightText: String, // e.g., "5'10\""
    val gotraSelf: String, // स्वगोत्र
    val gotraNanihal: String, // ननिहाल गोत्र
    val education: String,
    val occupation: String,
    val annualIncomeLabel: String,
    val district: String,
    val state: String,
    val manglikStatus: ManglikStatus,
    val birthTimeAndPlace: String,
    val fatherNameAndOccupation: String,
    val motherName: String,
    val familyBackground: String,
    val guardianRelation: String,
    val guardianPermissionForPhone: Boolean,
    val guardianPhoneText: String,
    val avatarStyleId: Int = 1,
    val isShortlisted: Boolean = false
) {
    val candidateName: String get() = fullName
    val height: String get() = heightText
    val gotra: String get() = gotraSelf
    val maternalGotra: String get() = gotraNanihal
    val guardianPhone: String get() = guardianPhoneText
}

// ============================================================================
// 2. JOB & BUSINESS EXCHANGE MODELS (व्यापार व रोजगार हब)
// ============================================================================

enum class JobCategory(val hindiLabel: String) {
    CIVIL_ENGINEERING("सिविल / इंजीनियरिंग व निर्माण"),
    GOVT_COACHING("सरकारी परीक्षा व शिक्षा"),
    PRIVATE_SECTOR("प्राइवेट कॉर्पोरेट व IT"),
    ARTISANS_CONTRACTOR("ठेकेदारी व कुशल कारीगर")
}

data class SamajJobListing(
    val id: String,
    val titleHindi: String,
    val companyOrProjectName: String,
    val location: String,
    val category: JobCategory,
    val salaryRange: String,
    val experienceRequired: String,
    val descriptionHindi: String,
    val postedByMemberName: String,
    val postedByDesignation: String,
    val contactPhone: String,
    val timeAgo: String,
    val isApplied: Boolean = false
) {
    val businessName: String get() = companyOrProjectName
    val ownerName: String get() = postedByMemberName
    val district: String get() = location
    val details: String get() = descriptionHindi
}

typealias JobPosting = SamajJobListing

data class SamajBusinessListing(
    val id: String,
    val businessNameHindi: String,
    val categoryLabel: String,
    val ownerName: String,
    val gotra: String,
    val city: String,
    val state: String,
    val servicesDescription: String,
    val contactPhone: String,
    val whatsappAvailable: Boolean = true,
    val isVerifiedSamajEnterprise: Boolean = true,
    val establishedYear: String = "2016"
) {
    val businessName: String get() = businessNameHindi
    val category: String get() = categoryLabel
    val district: String get() = city
    val details: String get() = servicesDescription
}

typealias BusinessListing = SamajBusinessListing

// ============================================================================
// 3. EMERGENCY BLOOD DONOR NETWORK MODELS (आपातकालीन रक्तदान SOS)
// ============================================================================

enum class BloodGroup(val label: String) {
    A_POS("A+"),
    A_NEG("A-"),
    B_POS("B+"),
    B_NEG("B-"),
    O_POS("O+"),
    O_NEG("O-"),
    AB_POS("AB+"),
    AB_NEG("AB-");

    companion object {
        fun fromLabel(label: String): BloodGroup =
            entries.find { it.label.equals(label.trim(), ignoreCase = true) || it.name.equals(label.trim(), ignoreCase = true) }
                ?: O_POS
    }
}

data class BloodDonorRecord(
    val id: String,
    val donorName: String,
    val bloodGroup: BloodGroup,
    val age: Int,
    val state: String,
    val district: String,
    val cityOrVillage: String,
    val isAvailableNow: Boolean,
    val lastDonatedLabel: String,
    val emergencyPhone: String,
    val totalDonationsCount: Int = 4,
    val isCurrentUser: Boolean = false,
    val memberId: String = id,
    val tehsil: String = cityOrVillage,
    val allowCall: Boolean = true,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationUpdatedAtMillis: Long = 0L
) {
    val name: String get() = donorName
    val isAvailable: Boolean get() = isAvailableNow
    val contactPhone: String get() = emergencyPhone
}

data class BloodSosRequest(
    val id: String,
    val patientName: String,
    val hospitalName: String,
    val district: String,
    val state: String,
    val requiredBloodGroup: BloodGroup,
    val unitsNeeded: Int,
    val urgencyNote: String,
    val contactPersonName: String,
    val contactPhone: String,
    val timeAgo: String
)

// ============================================================================
// 4. EVENTS & CONDOLENCE BOARD MODELS (समाज कैलेंडर, उत्सव व शोक संदेश)
// ============================================================================

data class SamajCalendarEvent(
    val id: String,
    val titleHindi: String,
    val categoryBadge: String, // e.g., "माता जसमा जयंती", "सामूहिक विवाह सम्मेलन", "पाटण धाम यात्रा"
    val dateHindi: String,
    val timeLabel: String,
    val venueLocation: String,
    val organizerCommittee: String,
    val descriptionHindi: String,
    val rsvpCount: Int,
    val isUserRsvped: Boolean = false
)

data class CondolenceNotice(
    val id: String,
    val deceasedFullName: String,
    val ageYears: Int,
    val gotra: String,
    val villageOrWard: String,
    val district: String,
    val state: String,
    val demiseDateHindi: String,
    val uthavanaOrPagdiDateHindi: String,
    val prayerVenueHindi: String,
    val bereavedFamilyText: String,
    val contactPhone: String,
    val shraddhanjaliCount: Int,
    val hasOfferedShraddhanjali: Boolean = false
)

// ============================================================================
// 5. EDUCATION & ADMINISTRATIVE MENTORSHIP MODELS (शिक्षा एवं प्रशासनिक प्रोत्साहन)
// ============================================================================

data class SamajMentorProfile(
    val id: String,
    val fullName: String,
    val serviceCadreBadge: String, // e.g., "IAS (भारतीय प्रशासनिक सेवा)", "IPS", "RAS", "AIIMS Doctor", "IIT Engineer"
    val currentDesignation: String,
    val postingLocation: String,
    val hometownDistrict: String,
    val educationBackground: String,
    val guidanceSpecialties: List<String>,
    val bioMessageHindi: String,
    val studentsGuidedCount: Int,
    val avatarStyleId: Int = 3,
    val hasRequestedGuidance: Boolean = false
)

data class GuidanceResourceItem(
    val id: String,
    val titleHindi: String,
    val categoryBadge: String,
    val authorMentorName: String,
    val summaryPointsHindi: String,
    val targetExamLabel: String
)

// ============================================================================
// SAMPLE REPOSITORY FOR ALL 5 COMMUNITY UTILITY MODULES
// ============================================================================

object CommunityUtilitySampleRepository {

    val initialMatrimonyProfiles: List<MatrimonyProfile> = listOf(
        MatrimonyProfile(
            id = "mat_101",
            fullName = "इंजी. हर्षवर्धन सिंह ओड",
            gender = MatrimonyGender.GROOM,
            age = 27,
            heightText = "5'11\"",
            gotraSelf = "चौहान",
            gotraNanihal = "परमार",
            education = "B.Tech (Civil Engineering), MNIT जयपुर",
            occupation = "कनिष्ठ अभियंता (JEn) • जल संसाधन विभाग, राजस्थान सरकार",
            annualIncomeLabel = "₹9.5 लाख / वार्षिक (राजकीय सेवा)",
            district = "जयपुर",
            state = "राजस्थान",
            manglikStatus = ManglikStatus.NON_MANGLIK,
            birthTimeAndPlace = "14 अक्टूबर 1998 • प्रातः 06:45 • जयपुर",
            fatherNameAndOccupation = "श्री भंवरलाल ओड (सेवानिवृत्त प्रधानाचार्य)",
            motherName = "श्रीमती कमला देवी (गृहिणी)",
            familyBackground = "संयुक्त संस्कारी राजपूत परिवार, जयपुर में स्वयं का निवास एवं पैतृक भूमि।",
            guardianRelation = "पिता (Father)",
            guardianPermissionForPhone = true,
            guardianPhoneText = "+91-94140-88210",
            avatarStyleId = 1,
            isShortlisted = true
        ),
        MatrimonyProfile(
            id = "mat_102",
            fullName = "डॉ. अंजलि राठौड़ (ओड)",
            gender = MatrimonyGender.BRIDE,
            age = 25,
            heightText = "5'5\"",
            gotraSelf = "राठौड़",
            gotraNanihal = "सोलंकी",
            education = "MBBS, B.J. Medical College अहमदाबाद",
            occupation = "चिकित्सा अधिकारी (Medical Officer) • गांधीनगर",
            annualIncomeLabel = "₹11.2 लाख / वार्षिक",
            district = "अहमदाबाद",
            state = "गुजरात",
            manglikStatus = ManglikStatus.NON_MANGLIK,
            birthTimeAndPlace = "22 मार्च 2000 • रात्रि 08:15 • पाटण (गुजरात)",
            fatherNameAndOccupation = "श्री रमेशभाई ओड (सिविल कॉन्ट्रैक्टर, अहमदाबाद)",
            motherName = "श्रीमती गीताबेन ओड",
            familyBackground = "शिक्षित व प्रतिष्ठित परिवार, समाज सेवा और माता जसमा धाम ट्रस्ट से जुड़ाव।",
            guardianRelation = "पिता (केवल गोपनीय चैट से संपर्क)",
            guardianPermissionForPhone = false,
            guardianPhoneText = "अभिभावक अनुमति के बाद दृश्य",
            avatarStyleId = 3,
            isShortlisted = false
        ),
        MatrimonyProfile(
            id = "mat_103",
            fullName = "आदित्य प्रताप सिंह ओड",
            gender = MatrimonyGender.GROOM,
            age = 29,
            heightText = "6'0\"",
            gotraSelf = "सोलंकी",
            gotraNanihal = "भाटी",
            education = "MBA (Finance) + B.Com",
            occupation = "शाखा प्रबंधक (Branch Manager) • भारतीय स्टेट बैंक (SBI)",
            annualIncomeLabel = "₹14.0 लाख / वार्षिक",
            district = "उदयपुर",
            state = "राजस्थान",
            manglikStatus = ManglikStatus.ANSHIK,
            birthTimeAndPlace = "08 अगस्त 1996 • दोपहर 01:30 • उदयपुर",
            fatherNameAndOccupation = "ठाकुर रणजीत सिंह ओड (व्यापारी एवं समाज अध्यक्ष)",
            motherName = "श्रीमती सुमित्रा कंवर",
            familyBackground = "प्रतिष्ठित परिवार, दो भाई (छोटा भाई सॉफ्टवेयर इंजीनियर)।",
            guardianRelation = "पिता (Father)",
            guardianPermissionForPhone = true,
            guardianPhoneText = "+91-98292-44105",
            avatarStyleId = 2,
            isShortlisted = false
        ),
        MatrimonyProfile(
            id = "mat_104",
            fullName = "प्रिया कंवर परमार (ओड)",
            gender = MatrimonyGender.BRIDE,
            age = 24,
            heightText = "5'4\"",
            gotraSelf = "परमार",
            gotraNanihal = "चौहान",
            education = "M.Sc. (Mathematics), B.Ed. (वरिष्ठ अध्यापिका चयनित)",
            occupation = "वरिष्ठ अध्यापिका (Senior Teacher) • शिक्षा विभाग",
            annualIncomeLabel = "₹7.2 लाख / वार्षिक (राजकीय सेवा)",
            district = "हिसार",
            state = "हरियाणा",
            manglikStatus = ManglikStatus.MANGLIK,
            birthTimeAndPlace = "19 नवंबर 2001 • प्रातः 05:20 • हिसार",
            fatherNameAndOccupation = "श्री सत्यवान सिंह ओड (कृषि एवं ट्रांसपोर्ट व्यवसाय)",
            motherName = "श्रीमती संतोष देवी",
            familyBackground = "संस्कारवान एवं शिक्षित परिवार, शाकाहारी जीवनशैली।",
            guardianRelation = "बड़े भाई (केवल गुप्त चैट द्वारा संपर्क)",
            guardianPermissionForPhone = false,
            guardianPhoneText = "अभिभावक अनुमति के बाद दृश्य",
            avatarStyleId = 3,
            isShortlisted = false
        )
    )

    val initialJobListings: List<SamajJobListing> = listOf(
        SamajJobListing(
            id = "job_1",
            titleHindi = "सिविल साइट इंजीनियर एवं प्रोजेक्ट सुपरवाइजर (3 पद)",
            companyOrProjectName = "माँ जसमा इंफ्रास्ट्रक्चर एंड हाइवे प्रोजेक्ट्स प्रा. लि.",
            location = "जोधपुर व बाड़मेर (राजस्थान)",
            category = JobCategory.CIVIL_ENGINEERING,
            salaryRange = "₹35,000 – ₹55,000 / माह + आवास",
            experienceRequired = "2 से 5 वर्ष (सड़क/भवन/नहर निर्माण)",
            descriptionHindi = "ओड राजपूत समाज के युवा डिप्लोमा/B.Tech सिविल इंजीनियर्स को प्राथमिकता। सरकारी नहर एवं स्टेट हाइवे प्रोजेक्ट पर तुरंत नियुक्ति।",
            postedByMemberName = "महेंद्र सिंह ओड (डायरेक्टर)",
            postedByDesignation = "A-क्लास सरकारी कॉन्ट्रैक्टर",
            contactPhone = "+91-98290-55120",
            timeAgo = "3 घंटे पहले"
        ),
        SamajJobListing(
            id = "job_2",
            titleHindi = "RAS / SSC / रेलवे फाउंडेशन बैच हेतु गणित एवं जीके फैकल्टी",
            companyOrProjectName = "सूर्यवंश एकेडमी एवं समाज छात्रावास कोचिंग केंद्र",
            location = "जयपुर (गोपालपुरा बाईपास), राजस्थान",
            category = JobCategory.GOVT_COACHING,
            salaryRange = "₹40,000 – ₹65,000 / माह",
            experienceRequired = "1+ वर्ष शिक्षण या मुख्य परीक्षा अनुभव",
            descriptionHindi = "समाज के विद्यार्थियों को प्रतियोगी परीक्षाओं की तैयारी कराने हेतु अनुभवी शिक्षक की आवश्यकता। पार्ट-टाइम और फुल-टाइम दोनों विकल्प उपलब्ध।",
            postedByMemberName = "प्रो. राजेंद्र सिंह ओड",
            postedByDesignation = "संयोजक • शिक्षा समिति",
            contactPhone = "+91-94142-33901",
            timeAgo = "1 दिन पहले"
        ),
        SamajJobListing(
            id = "job_3",
            titleHindi = "अकाउंटेंट (Tally/GST) एवं ऑफिस एग्जीक्यूटिव",
            companyOrProjectName = "रघुवंशी मार्बल एंड ग्रेनाइट एक्सपोर्ट्स",
            location = "किशनगढ़ / अजमेर व अहमदाबाद",
            category = JobCategory.PRIVATE_SECTOR,
            salaryRange = "₹25,000 – ₹38,000 / माह",
            experienceRequired = "B.Com + Tally Prime व GST रिटर्न का ज्ञान",
            descriptionHindi = "समाज के मेहनती कॉमर्स स्नातकों के लिए शोरूम और फैक्ट्री अकाउंट्स प्रबंधन हेतु सुनहरा अवसर।",
            postedByMemberName = "सुरेंद्र सिंह ओड",
            postedByDesignation = "प्रोपराइटर",
            contactPhone = "+91-99281-77412",
            timeAgo = "2 दिन पहले"
        ),
        SamajJobListing(
            id = "job_4",
            titleHindi = "अनुभवी राजमिस्त्री, जेसीबी/पोकलेन ऑपरेटर एवं फोरमैन (12 पद)",
            companyOrProjectName = "पाटण सहस्त्रलिंग कंस्ट्रक्शन ग्रुप",
            location = "पाटण, मेहसाणा व अहमदाबाद (गुजरात)",
            category = JobCategory.ARTISANS_CONTRACTOR,
            salaryRange = "₹28,000 – ₹45,000 / माह + ओवरटाइम",
            experienceRequired = "भारी मशीनरी या भवन निर्माण में कुशल",
            descriptionHindi = "गुजरात में बड़े तालाब गहरीकरण और आवासीय टाउनशिप प्रोजेक्ट के लिए समाज के कुशल ऑपरेटर एवं फोरमैन भाइयों की आवश्यकता।",
            postedByMemberName = "जगदीशभाई ओड",
            postedByDesignation = "प्रोजेक्ट प्रमुख",
            contactPhone = "+91-98250-66321",
            timeAgo = "4 दिन पहले"
        )
    )

    val initialBusinessListings: List<SamajBusinessListing> = listOf(
        SamajBusinessListing(
            id = "biz_1",
            businessNameHindi = "माँ जसमा इंफ्रास्ट्रक्चर & अर्थमूवर्स",
            categoryLabel = "सिविल कॉन्ट्रैक्टर • सड़क, बांध एवं नहर निर्माण",
            ownerName = "ठाकुर महेंद्र सिंह ओड",
            gotra = "चौहान",
            city = "मंडोर, जोधपुर",
            state = "राजस्थान",
            servicesDescription = "PWD, जल संसाधन विभाग एवं NHAI के पंजीकृत A-क्लास ठेकेदार। समाज बंधुओं के निजी भवन निर्माण व अर्थवर्क में विशेष सहयोग।",
            contactPhone = "+91-98290-55120",
            whatsappAvailable = true,
            isVerifiedSamajEnterprise = true,
            establishedYear = "2012"
        ),
        SamajBusinessListing(
            id = "biz_2",
            businessNameHindi = "सूर्यवंशी आर्किटेक्ट्स & इंटीरियर डिजाइन स्टूडियो",
            categoryLabel = "आर्किटेक्चर, 3D नक्शा एवं वास्तु कंसल्टेंसी",
            ownerName = "आर्किटेक्ट देवेश सिंह ओड (B.Arch)",
            gotra = "राठौड़",
            city = "वैशाली नगर, जयपुर",
            state = "राजस्थान",
            servicesDescription = "आवासीय कोठी, फार्महाउस, मंदिर एवं कमर्शियल कॉम्प्लेक्स के 3D एलिवेशन व स्ट्रक्चरल डिजाइन। समाज के परिवारों हेतु 25% विशेष छूट।",
            contactPhone = "+91-94145-99102",
            whatsappAvailable = true,
            isVerifiedSamajEnterprise = true,
            establishedYear = "2018"
        ),
        SamajBusinessListing(
            id = "biz_3",
            businessNameHindi = "ओड राजपूत लीगल चैंबर्स एवं टैक्स कंसल्टेंसी",
            categoryLabel = "कानूनी सलाह, प्रॉपर्टी रजिस्ट्री एवं GST/ITR",
            ownerName = "एडवोकेट कुलदीप सिंह ओड (High Court)",
            gotra = "परमार",
            city = "इंदौर व उज्जैन",
            state = "मध्य प्रदेश",
            servicesDescription = "भूमि विवाद, रेवेन्यू केस, पारिवारिक परामर्श और व्यापार रजिस्ट्रेशन। समाज के जरूरतमंद परिवारों के लिए निःशुल्क कानूनी मार्गदर्शन।",
            contactPhone = "+91-98260-41289",
            whatsappAvailable = true,
            isVerifiedSamajEnterprise = true,
            establishedYear = "2015"
        ),
        SamajBusinessListing(
            id = "biz_4",
            businessNameHindi = "श्री राम आरोग्य मल्टीस्पेशलिटी क्लिनिक & डायग्नोस्टिक्स",
            categoryLabel = "चिकित्सा सेवा एवं पैथोलॉजी लैब",
            ownerName = "डॉ. पूनम राठौड़ (ओड) एवं डॉ. संजय ओड",
            gotra = "सोलंकी",
            city = "मणिनगर, अहमदाबाद",
            state = "गुजरात",
            servicesDescription = "जनरल मेडिसिन, स्त्री रोग परामर्श एवं संपूर्ण ब्लड जांच। ओड राजपूत समाज कार्डधारकों को परामर्श व जांच में 30% छूट।",
            contactPhone = "+91-98980-72310",
            whatsappAvailable = true,
            isVerifiedSamajEnterprise = true,
            establishedYear = "2019"
        )
    )

    val initialBloodDonors: List<BloodDonorRecord> = listOf(
        BloodDonorRecord(
            id = "donor_current",
            donorName = "ठाकुर राजवीर सिंह ओड (आप)",
            bloodGroup = BloodGroup.O_POS,
            age = 29,
            state = "राजस्थान",
            district = "जयपुर",
            cityOrVillage = "सांगानेर, जयपुर",
            isAvailableNow = true,
            lastDonatedLabel = "4 माह पूर्व (SMS अस्पताल जयपुर)",
            emergencyPhone = "+91-98290-11210",
            totalDonationsCount = 6,
            isCurrentUser = true
        ),
        BloodDonorRecord(
            id = "donor_2",
            donorName = "ठाकुर विक्रम सिंह ओड (SI पुलिस)",
            bloodGroup = BloodGroup.B_POS,
            age = 31,
            state = "राजस्थान",
            district = "उदयपुर",
            cityOrVillage = "गिर्वा, उदयपुर",
            isAvailableNow = true,
            lastDonatedLabel = "5 माह पूर्व (MB हॉस्पिटल उदयपुर)",
            emergencyPhone = "+91-94141-22309",
            totalDonationsCount = 9
        ),
        BloodDonorRecord(
            id = "donor_3",
            donorName = "देवेंद्र सिंह ओड",
            bloodGroup = BloodGroup.O_NEG,
            age = 26,
            state = "हरियाणा",
            district = "हिसार",
            cityOrVillage = "हांसी, हिसार",
            isAvailableNow = true,
            lastDonatedLabel = "6 माह पूर्व (यूनिवर्सल डोनर O-)",
            emergencyPhone = "+91-98120-44510",
            totalDonationsCount = 5
        ),
        BloodDonorRecord(
            id = "donor_4",
            donorName = "डॉ. पूनम राठौड़ (ओड)",
            bloodGroup = BloodGroup.A_POS,
            age = 30,
            state = "गुजरात",
            district = "अहमदाबाद",
            cityOrVillage = "मणिनगर, अहमदाबाद",
            isAvailableNow = true,
            lastDonatedLabel = "3 माह पूर्व (सिविल अस्पताल अहमदाबाद)",
            emergencyPhone = "+91-98980-72310",
            totalDonationsCount = 4
        ),
        BloodDonorRecord(
            id = "donor_5",
            donorName = "महेंद्र सिंह ओड",
            bloodGroup = BloodGroup.AB_POS,
            age = 35,
            state = "राजस्थान",
            district = "जोधपुर",
            cityOrVillage = "मंडोर, जोधपुर",
            isAvailableNow = true,
            lastDonatedLabel = "7 माह पूर्व (AIIMS जोधपुर)",
            emergencyPhone = "+91-98290-55120",
            totalDonationsCount = 11
        ),
        BloodDonorRecord(
            id = "donor_6",
            donorName = "आदित्य प्रताप ओड",
            bloodGroup = BloodGroup.B_NEG,
            age = 27,
            state = "उत्तर प्रदेश",
            district = "मथुरा",
            cityOrVillage = "छाता, मथुरा",
            isAvailableNow = true,
            lastDonatedLabel = "5 माह पूर्व",
            emergencyPhone = "+91-97190-88321",
            totalDonationsCount = 3
        )
    )

    val initialBloodSosRequests: List<BloodSosRequest> = listOf(
        BloodSosRequest(
            id = "sos_1",
            patientName = "श्रीमती शांति देवी ओड",
            hospitalName = "सवाई मानसिंह (SMS) अस्पताल, ट्रॉमा सेंटर",
            district = "जयपुर",
            state = "राजस्थान",
            requiredBloodGroup = BloodGroup.O_POS,
            unitsNeeded = 2,
            urgencyNote = "अति आवश्यक: आज शाम ऑपरेशन हेतु 2 यूनिट O+ रक्त की तुरंत आवश्यकता है।",
            contactPersonName = "दिनेश सिंह ओड (पुत्र)",
            contactPhone = "+91-98295-11904",
            timeAgo = "25 मिनट पहले"
        ),
        BloodSosRequest(
            id = "sos_2",
            patientName = "भंवरलाल सिंह ओड",
            hospitalName = "सिविल हॉस्पिटल, असरवा",
            district = "अहमदाबाद",
            state = "गुजरात",
            requiredBloodGroup = BloodGroup.B_POS,
            unitsNeeded = 1,
            urgencyNote = "डेंगू प्लेटलेट्स एवं 1 यूनिट B+ रक्त की आपातकालीन आवश्यकता।",
            contactPersonName = "किशोरभाई ओड",
            contactPhone = "+91-98253-90811",
            timeAgo = "2 घंटे पहले"
        )
    )

    val initialCalendarEvents: List<SamajCalendarEvent> = listOf(
        SamajCalendarEvent(
            id = "evt_1",
            titleHindi = "सती शिरोमणि माता जसमा ओडन भव्य जयंती एवं शोभायात्रा",
            categoryBadge = "माता जसमा जयंती महोत्सव",
            dateHindi = "चैत्र शुक्ल नवमी • 18 अप्रैल 2027",
            timeLabel = "प्रातः 08:15 बजे से महाआरती व प्रसादी",
            venueLocation = "माता जसमा मंदिर धाम, जयपुर एवं समस्त जिला मुख्यालय",
            organizerCommittee = "अखिल भारतीय ओड राजपूत महासभा",
            descriptionHindi = "कुलदेवी सती माता जसमा के पावन जन्मोत्सव पर भव्य कलश यात्रा, 108 दीपों की महाआरती, भजन संध्या एवं समाज प्रतिभा सम्मान समारोह।",
            rsvpCount = 428,
            isUserRsvped = true
        ),
        SamajCalendarEvent(
            id = "evt_2",
            titleHindi = "पाटण धाम (गुजरात) वार्षिक सहस्त्रलिंग सरोवर दर्शन यात्रा",
            categoryBadge = "पाटण धाम वार्षिक यात्रा",
            dateHindi = "कार्तिक पूर्णिमा • 24 नवंबर 2026",
            timeLabel = "प्रातः 06:00 बजे विशेष बस व ट्रेन प्रस्थान",
            venueLocation = "सहस्त्रलिंग तालाब एवं माता जसमा मंदिर, पाटण (गुजरात)",
            organizerCommittee = "गुजरात-राजस्थान ओड राजपूत यात्रा सेवा ट्रस्ट",
            descriptionHindi = "पाटण की ऐतिहासिक तपोभूमि पर सामूहिक कुलदेवी पूजन, इतिहास संगोष्ठी एवं धर्मशाला भूमि पूजन कार्यक्रम। यात्रियों हेतु निःशुल्क आवास व भोजन व्यवस्था।",
            rsvpCount = 312,
            isUserRsvped = false
        ),
        SamajCalendarEvent(
            id = "evt_3",
            titleHindi = "२१वां आदर्श सामूहिक विवाह सम्मेलन (अक्षय तृतीया)",
            categoryBadge = "सामूहिक विवाह सम्मेलन",
            dateHindi = "अक्षय तृतीया • 10 मई 2027",
            timeLabel = "प्रातः 09:00 बजे तोरण व पाणिग्रहण संस्कार",
            venueLocation = "महाराजा रघुवंश मैदान, मानसरोवर, जयपुर (राजस्थान)",
            organizerCommittee = "ओड राजपूत सामूहिक विवाह एवं समाज कल्याण समिति",
            descriptionHindi = "फिजूलखर्ची रोकने और समाज में समरसता बढ़ाने हेतु भव्य आदर्श सामूहिक विवाह सम्मेलन। वर-वधू पंजीकरण प्रारंभ हो चुका है।",
            rsvpCount = 540,
            isUserRsvped = false
        )
    )

    val initialCondolenceNotices: List<CondolenceNotice> = listOf(
        CondolenceNotice(
            id = "cond_1",
            deceasedFullName = "स्व. ठाकुर कल्याण सिंह जी ओड (सेवानिवृत्त तहसीलदार)",
            ageYears = 84,
            gotra = "चौहान",
            villageOrWard = "ग्राम बगरू",
            district = "जयपुर",
            state = "राजस्थान",
            demiseDateHindi = "दिनांक: 28 अक्टूबर 2026 (बैकुंठवास)",
            uthavanaOrPagdiDateHindi = "तीये की बैठक / उठावना व पगड़ी रस्म: 04 नवंबर 2026, सायं 4:00 से 5:00 बजे",
            prayerVenueHindi = "स्थान: श्री माता जसमा सामुदायिक भवन, बगरू (जिला जयपुर)",
            bereavedFamilyText = "शोकाकुल: भंवरलाल ओड, राजेंद्र सिंह ओड (पुत्र), समस्त चौहान परिवार।",
            contactPhone = "+91-94140-61209",
            shraddhanjaliCount = 164,
            hasOfferedShraddhanjali = false
        ),
        CondolenceNotice(
            id = "cond_2",
            deceasedFullName = "स्व. श्रीमती केसर बाई धर्मपत्नी स्व. श्री नारायण सिंह जी ओड",
            ageYears = 79,
            gotra = "राठौड़",
            villageOrWard = "वार्ड 14, मंडोर",
            district = "जोधपुर",
            state = "राजस्थान",
            demiseDateHindi = "दिनांक: 30 अक्टूबर 2026 (स्वर्गवास)",
            uthavanaOrPagdiDateHindi = "उठावना एवं शोक सभा: 05 नवंबर 2026, दोपहर 3:00 बजे",
            prayerVenueHindi = "स्थान: निज निवास, मंडोर रोड, जोधपुर (राजस्थान)",
            bereavedFamilyText = "शोकाकुल: महेंद्र सिंह ओड, सुरेश सिंह ओड एवं समस्त राठौड़ (ओड) परिवार।",
            contactPhone = "+91-98290-55120",
            shraddhanjaliCount = 118,
            hasOfferedShraddhanjali = true
        )
    )

    val initialMentors: List<SamajMentorProfile> = listOf(
        SamajMentorProfile(
            id = "men_1",
            fullName = "श्री चंद्रप्रताप सिंह ओड (IAS)",
            serviceCadreBadge = "IAS • भारतीय प्रशासनिक सेवा",
            currentDesignation = "संयुक्त सचिव (Joint Secretary) • ग्रामीण विकास विभाग",
            postingLocation = "नई दिल्ली / जयपुर कैडर",
            hometownDistrict = "श्रीगंगानगर, राजस्थान",
            educationBackground = "B.A. (Hons) दिल्ली विश्वविद्यालय • UPSC CSE AIR-68",
            guidanceSpecialties = listOf("UPSC/IAS रणनीति", "RAS मुख्य परीक्षा उत्तर लेखन", "साक्षात्कार (Interview) मार्गदर्शन"),
            bioMessageHindi = "ओड राजपूत समाज के प्रत्येक मेहनती विद्यार्थी में प्रशासनिक अधिकारी बनने की क्षमता है। सही रणनीति और निरंतर अभ्यास से हर लक्ष्य संभव है।",
            studentsGuidedCount = 340,
            avatarStyleId = 3
        ),
        SamajMentorProfile(
            id = "men_2",
            fullName = "श्री विक्रम सिंह ओड (IPS / पुलिस सेवा)",
            serviceCadreBadge = "पुलिस एवं सुरक्षा सेवा मेंटर",
            currentDesignation = "वरिष्ठ पुलिस अधिकारी • राजस्थान पुलिस अकादमी",
            postingLocation = "उदयपुर / जयपुर",
            hometownDistrict = "उदयपुर, राजस्थान",
            educationBackground = "M.A. (History) • राजस्थान पुलिस एवं CAPF चयनित",
            guidanceSpecialties = listOf("IPS / RPS / SI परीक्षा", "फिजिकल फिटनेस व साक्षात्कार", "कानून व संविधान"),
            bioMessageHindi = "वर्दी का गौरव और समाज की सेवा—युवाओं को पुलिस व अर्धसैनिक बलों में अधिकारी बनने हेतु निःशुल्क मार्गदर्शन।",
            studentsGuidedCount = 215,
            avatarStyleId = 2
        ),
        SamajMentorProfile(
            id = "men_3",
            fullName = "डॉ. पूनम राठौड़ (ओड) (MD)",
            serviceCadreBadge = "चिकित्सा सेवा (NEET / AIIMS मेंटर)",
            currentDesignation = "वरिष्ठ चिकित्सक • सिविल अस्पताल अहमदाबाद",
            postingLocation = "अहमदाबाद, गुजरात",
            hometownDistrict = "पाटण, गुजरात",
            educationBackground = "MBBS, MD (Medicine) • NEET-UG/PG मेंटर",
            guidanceSpecialties = listOf("NEET-UG जीवविज्ञान व केमिस्ट्री", "मेडिकल कॉलेज काउंसलिंग", "छात्राओं हेतु विशेष करियर गाइडेंस"),
            bioMessageHindi = "समाज की बेटियों और बेटों को चिकित्सा क्षेत्र (MBBS/Nursing/AIIMS) में आगे बढ़ाने के लिए हर रविवार ऑनलाइन डाउट सेशन।",
            studentsGuidedCount = 180,
            avatarStyleId = 3
        ),
        SamajMentorProfile(
            id = "men_4",
            fullName = "इंजी. राजवीर सिंह ओड (IES / AEn)",
            serviceCadreBadge = "अभियांत्रिकी सेवा (GATE / IES / AEn)",
            currentDesignation = "सहायक अभियंता (AEn) • सार्वजनिक निर्माण विभाग (PWD)",
            postingLocation = "जयपुर, राजस्थान",
            hometownDistrict = "जयपुर, राजस्थान",
            educationBackground = "B.Tech (Civil), M.Tech (Structures) • RPSC AEn टॉपर",
            guidanceSpecialties = listOf("RPSC AEn / JEn सिविल", "SSC-JE एवं GATE तैयारी", "PSU व सरकारी इंजीनियरिंग जॉब्स"),
            bioMessageHindi = "सूर्यवंशी ओड समाज की प्राचीन अभियांत्रिकी परंपरा को आधुनिक सिविल एवं टेक्निकल परीक्षाओं में शीर्ष सफलता तक पहुँचाना हमारा संकल्प है।",
            studentsGuidedCount = 290,
            avatarStyleId = 1
        )
    )

    val initialGuidanceResources: List<GuidanceResourceItem> = listOf(
        GuidanceResourceItem(
            id = "res_1",
            titleHindi = "UPSC एवं RAS प्रारंभिक व मुख्य परीक्षा की 12-माह संपूर्ण बुकलिस्ट",
            categoryBadge = "सिविल सेवा (IAS/RAS)",
            authorMentorName = "श्री चंद्रप्रताप सिंह ओड (IAS)",
            summaryPointsHindi = "NCERT कक्षा 6-12 का सार, लक्ष्मीकांत पॉलिटी, राजस्थान अध्ययन और दैनिक समाचार-पत्र नोट्स बनाने की सटीक विधि।",
            targetExamLabel = "UPSC CSE / RPSC RAS / GPSC"
        ),
        GuidanceResourceItem(
            id = "res_2",
            titleHindi = "RPSC AEn / SSC-JE सिविल इंजीनियरिंग टेक्निकल शॉर्ट नोट्स व टेस्ट प्लान",
            categoryBadge = "इंजीनियरिंग परीक्षा",
            authorMentorName = "इंजी. राजवीर सिंह ओड (AEn PWD)",
            summaryPointsHindi = "Strength of Materials, Irrigation Engineering, Soil Mechanics और पिछले 15 वर्षों के हल प्रश्न-पत्रों का विश्लेषण।",
            targetExamLabel = "SSC-JE / RPSC AEn / RRB-JE"
        ),
        GuidanceResourceItem(
            id = "res_3",
            titleHindi = "ओड राजपूत समाज मेधावी छात्रवृत्ति एवं निःशुल्क छात्रावास निर्देशिका",
            categoryBadge = "छात्रवृत्ति व हॉस्टल सहायता",
            authorMentorName = "अखिल भारतीय ओड राजपूत शिक्षा ट्रस्ट",
            summaryPointsHindi = "जयपुर, जोधपुर, उदयपुर, अहमदाबाद और दिल्ली में समाज के विद्यार्थियों हेतु छात्रावास प्रवेश प्रक्रिया व आर्थिक सहायता फॉर्म।",
            targetExamLabel = "कक्षा 10वीं/12वीं व कॉलेज/प्रतियोगी छात्र"
        )
    )
}
