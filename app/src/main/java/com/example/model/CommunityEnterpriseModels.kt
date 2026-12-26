package com.example.model

// ============================================================================
// 6. VERIFIED DIGITAL SAMAJ ID CARD MODELS (डिजिटल पहचान पत्र)
// ============================================================================

data class DigitalSamajIdCardMeta(
    val membershipIdNumber: String = "OAD-2026-98210",
    val issueDateHindi: String = "01 जनवरी 2026",
    val validityLabelHindi: String = "आजीवन सत्यापित सदस्य (Lifetime Verified)",
    val issuingAuthorityHindi: String = "अखिल भारतीय ओड राजपूत महासभा एवं श्री पाटन धाम ट्रस्ट",
    val authorizedSignatoryHindi: String = "राष्ट्रीय महामंत्री एवं मुख्य ट्रस्टी",
    val qrVerificationToken: String = "OADRAJPUT://VERIFY/OAD-2026-98210/SURYAVANSH"
)

// ============================================================================
// 7. TRANSPARENT DONATION & DIGITAL RECEIPT MODELS (डिजिटल दान एवं ई-रसीद)
// ============================================================================

data class DonationCauseItem(
    val id: String,
    val titleHindi: String,
    val categoryBadgeHindi: String,
    val trustOrTempleNameHindi: String,
    val locationHindi: String,
    val descriptionHindi: String,
    val targetAmountInr: Long,
    val raisedAmountInr: Long,
    val donorsCount: Int,
    val officialUpiId: String,
    val taxExemptionBadge: String = "80G कर-मुक्त एवं ऑडिटेड कोष"
) {
    val progressFraction: Float
        get() = if (targetAmountInr <= 0L) 0f else (raisedAmountInr.toFloat() / targetAmountInr.toFloat()).coerceIn(0f, 1f)

    val progressPercentage: Int
        get() = (progressFraction * 100f).toInt().coerceIn(0, 100)
}

data class DigitalDonationReceipt(
    val receiptNumber: String,
    val causeId: String,
    val causeTitleHindi: String,
    val trustNameHindi: String,
    val donorNameHindi: String,
    val donorGotraHindi: String,
    val donorLocationHindi: String,
    val amountInr: Int,
    val paymentMethodLabel: String, // e.g. "Google Pay (UPI)", "PhonePe (UPI)", "Paytm (UPI)", "Official QR Scan"
    val transactionRefId: String,
    val dateTimeHindi: String,
    val sankalpNoteHindi: String
)

// ============================================================================
// 8. DHARMASHALA & STUDENT HOSTEL BOOKING MODELS (धर्मशाला एवं छात्रावास बुकिंग)
// ============================================================================

enum class StayFacilityCategory(val hindiLabel: String) {
    ALL("सभी (All)"),
    DHARMASHALA("तीर्थ व समाज धर्मशाला"),
    STUDENT_HOSTEL("छात्र / छात्रा छात्रावास (Hostel)")
}

data class DharmashalaStayListing(
    val id: String,
    val nameHindi: String,
    val category: StayFacilityCategory,
    val cityHindi: String,
    val stateHindi: String,
    val landmarkAddressHindi: String,
    val amenitiesHindi: List<String>,
    val nominalTariffHindi: String,
    val tariffPerUnitInr: Int,
    val availableRoomsOrBeds: Int,
    val wardenOrManagerHindi: String,
    val contactPhone: String,
    val specialRuleHindi: String,
    val isVerifiedSamajTrust: Boolean = true
)

data class DharmashalaBookingRecord(
    val bookingRefId: String,
    val facilityId: String,
    val facilityNameHindi: String,
    val cityStateHindi: String,
    val guestNameHindi: String,
    val checkInDateHindi: String,
    val checkOutDateHindi: String,
    val guestsOrBedsCount: Int,
    val purposeHindi: String,
    val totalEstimatedFeeLabel: String,
    val statusBadgeHindi: String = "बुकिंग कन्फर्म ✓ (समिति स्वीकृत)",
    val roomType: String = "परिवार AC/Non-AC कक्ष ($guestsOrBedsCount कक्ष/बेड)"
) {
    val bhavanName: String get() = facilityNameHindi
    val checkInDate: String get() = checkInDateHindi
    val checkOutDate: String get() = checkOutDateHindi
    val applicantName: String get() = guestNameHindi
    val status: String get() = statusBadgeHindi
}

typealias DharmashalaBooking = DharmashalaBookingRecord

// ============================================================================
// 9. LEGAL & POLICE/ADMINISTRATIVE AID CELL MODELS (कानूनी व प्रशासनिक सहायता प्रकोष्ठ)
// ============================================================================

enum class LegalAidCategory(val hindiLabel: String, val shortBadge: String) {
    PROPERTY_LAND("भूमि, राजस्व व संपत्ति विवाद", "भूमि व राजस्व"),
    GOVT_SCHEMES_CONSUMER("सरकारी योजनाएं, जाति प्रमाण-पत्र व उपभोक्ता", "सरकारी योजना"),
    FAMILY_COUNSELING("पारिवारिक सुलह व वैवाहिक परामर्श", "पारिवारिक सुलह"),
    POLICE_ADMIN_HELP("पुलिस, एफआईआर व प्रशासनिक मार्गदर्शन", "पुलिस व प्रशासन")
}

data class LegalAidAdvisorProfile(
    val id: String,
    val fullNameHindi: String,
    val designationBadgeHindi: String, // e.g., "उच्च न्यायालय अधिवक्ता", "सेवानिवृत्त DSP", "तहसीलदार / राजस्व विशेषज्ञ"
    val category: LegalAidCategory,
    val courtOrDepartmentHindi: String,
    val cityStateHindi: String,
    val experienceYears: Int,
    val expertiseTopicsHindi: List<String>,
    val freeConsultationWindowHindi: String,
    val helplinePhone: String,
    val familiesHelpedCount: Int,
    val avatarStyleId: Int = 1,
    val hasRequestedConsultation: Boolean = false
)

// ============================================================================
// 10. DIGITAL COMMUNITY PANCHAYAT & POLLS MODELS (समाज विचार-मंथन व वोटिंग)
// ============================================================================

data class SamajPollOption(
    val optionId: String,
    val optionTextHindi: String,
    val votesCount: Int
)

data class SamajPanchayatPoll(
    val id: String,
    val titleHindi: String,
    val categoryBadgeHindi: String,
    val proposedByCommitteeHindi: String,
    val deadlineLabelHindi: String,
    val descriptionHindi: String,
    val options: List<SamajPollOption>,
    val selectedOptionId: String? = null,
    val elderConsensusSummaryHindi: String,
    val votedUserIds: Set<String> = if (selectedOptionId != null) setOf("usr_current_01") else emptySet()
) {
    val question: String get() = titleHindi
    val totalVotes: Int
        get() = options.sumOf { it.votesCount }.coerceAtLeast(1)
}

typealias PollRecord = SamajPanchayatPoll


// ============================================================================
// SAMPLE REPOSITORY FOR THE 6 ADVANCED COMMUNITY ENTERPRISE MODULES
// ============================================================================

object CommunityEnterpriseSampleRepository {

    val initialDonationCauses: List<DonationCauseItem> = listOf(
        DonationCauseItem(
            id = "cause_patan_mandir",
            titleHindi = "पाटन धाम माता जसमा मंदिर स्वर्ण शिखर एवं यात्री निवास विस्तार कोष",
            categoryBadgeHindi = "🏛️ पाटन धाम मंदिर विकास",
            trustOrTempleNameHindi = "श्री सती शिरोमणि माता जसमा ओडन मंदिर ट्रस्ट, पाटण (गुजरात)",
            locationHindi = "सहस्रलिंग तालाब परिसर, पाटण (गुजरात)",
            descriptionHindi = "कुलदेवी माता जसमा के मुख्य गर्भगृह कलश, अन्नक्षेत्र भोजनालय एवं 100 कमरों के वातानुकूलित यात्री निवास के निर्माण हेतु पारदर्शी सहयोग।",
            targetAmountInr = 50_00_000L,
            raisedAmountInr = 38_75_500L,
            donorsCount = 1428,
            officialUpiId = "maajasma.patandham@sbi"
        ),
        DonationCauseItem(
            id = "cause_samuhik_vivah",
            titleHindi = "अखिल भारतीय ओड राजपूत आदर्श सामूहिक विवाह सम्मेलन कोष 2026",
            categoryBadgeHindi = "🤝 सामूहिक विवाह कोष",
            trustOrTempleNameHindi = "ओड राजपूत सामूहिक विवाह आयोजन महासमिति",
            locationHindi = "जयपुर / जोधपुर / अहमदाबाद संभाग",
            descriptionHindi = "समाज में दहेज-मुक्त व फिजूलखर्ची-रहित आदर्श विवाहों को प्रोत्साहित करने एवं आर्थिक रूप से कमजोर परिवारों की कन्याओं के कन्यादान हेतु कोष।",
            targetAmountInr = 25_00_000L,
            raisedAmountInr = 19_40_000L,
            donorsCount = 865,
            officialUpiId = "oadvivahkosh@icici"
        ),
        DonationCauseItem(
            id = "cause_upsc_scholarship",
            titleHindi = "सूर्यवंशी मेधावी छात्र-छात्रा IAS/RAS एवं इंजीनियरिंग छात्रवृत्ति फंड",
            categoryBadgeHindi = "🎓 शिक्षा व छात्रवृत्ति फंड",
            trustOrTempleNameHindi = "ओड राजपूत शिक्षा एवं प्रतिभा प्रोत्साहन फाउंडेशन",
            locationHindi = "नई दिल्ली / जयपुर / कोटा / गांधीनगर",
            descriptionHindi = "UPSC, RAS, GPSC, IIT-JEE और NEET की तैयारी कर रहे समाज के मेधावी विद्यार्थियों की कोचिंग फीस, पुस्तकें व हॉस्टल व्यय हेतु पारदर्शी फंड।",
            targetAmountInr = 30_00_000L,
            raisedAmountInr = 22_85_000L,
            donorsCount = 972,
            officialUpiId = "oadshikshafund@hdfcbank"
        ),
        DonationCauseItem(
            id = "cause_emergency_medical",
            titleHindi = "समाज आपातकालीन चिकित्सा एवं अनाथ परिवार संबल कोष",
            categoryBadgeHindi = "🏥 आपातकालीन सहायता कोष",
            trustOrTempleNameHindi = "ओड राजपूत जनकल्याण एवं सेवा ट्रस्ट",
            locationHindi = "संपूर्ण भारत (अखिल भारतीय स्तर)",
            descriptionHindi = "गंभीर बीमारी या दुर्घटना से पीड़ित समाज बंधुओं के तत्काल इलाज और शोकाकुल निराश्रित परिवारों की आर्थिक सुरक्षा हेतु।",
            targetAmountInr = 15_00_000L,
            raisedAmountInr = 11_60_000L,
            donorsCount = 619,
            officialUpiId = "oadsewakosh@sbi"
        )
    )

    val initialDonationReceipts: List<DigitalDonationReceipt> = listOf(
        DigitalDonationReceipt(
            receiptNumber = "OAD-RCPT-2026-8841",
            causeId = "cause_patan_mandir",
            causeTitleHindi = "पाटन धाम माता जसमा मंदिर स्वर्ण शिखर एवं यात्री निवास विस्तार कोष",
            trustNameHindi = "श्री सती शिरोमणि माता जसमा ओडन मंदिर ट्रस्ट, पाटण",
            donorNameHindi = "कुंवर राजेंद्र सिंह ओड",
            donorGotraHindi = "राठौड़ (सूर्यवंश)",
            donorLocationHindi = "जयपुर, राजस्थान",
            amountInr = 5100,
            paymentMethodLabel = "Google Pay (UPI Verified)",
            transactionRefId = "UPI-609184729512",
            dateTimeHindi = "18 अक्टूबर 2026 • प्रातः 10:25",
            sankalpNoteHindi = "कुलदेवी माता जसमा के चरणों में परिवार की सुख-समृद्धि एवं समाज उत्थान हेतु सादर समर्पित।"
        )
    )

    val initialDharmashalaListings: List<DharmashalaStayListing> = listOf(
        DharmashalaStayListing(
            id = "stay_patan_1",
            nameHindi = "श्री सती माता जसमा ओडन भव्य धर्मशाला एवं यात्री निवास",
            category = StayFacilityCategory.DHARMASHALA,
            cityHindi = "पाटण",
            stateHindi = "गुजरात",
            landmarkAddressHindi = "रानी की वाव एवं सहस्रलिंग तालाब मार्ग, पाटण धाम",
            amenitiesHindi = listOf("AC / Non-AC कक्ष", "निःशुल्क अन्नक्षेत्र प्रसाद", "24x7 गर्म जल", "सुरक्षित पार्किंग", "मंदिर दर्शन पास"),
            nominalTariffHindi = "₹300 / प्रति दिन (परिवार कक्ष)",
            tariffPerUnitInr = 300,
            availableRoomsOrBeds = 18,
            wardenOrManagerHindi = "श्री करसनभाई ओड (प्रबंधक)",
            contactPhone = "+919825044110",
            specialRuleHindi = "ओड राजपूत डिजिटल आईडी कार्ड दिखाने पर प्राथमिकता एवं विशेष छूट।"
        ),
        DharmashalaStayListing(
            id = "stay_pushkar_2",
            nameHindi = "सूर्यवंशी ओड राजपूत समाज धर्मशाला, पुष्कर राज",
            category = StayFacilityCategory.DHARMASHALA,
            cityHindi = "पुष्कर (अजमेर)",
            stateHindi = "राजस्थान",
            landmarkAddressHindi = "ब्रह्मा मंदिर परिक्रमा मार्ग, वराह घाट के पास, पुष्कर",
            amenitiesHindi = listOf("परिवार सुइट कक्ष", "सत्संग भवन", "शुद्ध राजस्थानी भोजनालय", "तीर्थ पुरोहित मार्गदर्शन"),
            nominalTariffHindi = "₹250 / प्रति दिन",
            tariffPerUnitInr = 250,
            availableRoomsOrBeds = 12,
            wardenOrManagerHindi = "ठाकुर भंवर सिंह ओड",
            contactPhone = "+919414066201",
            specialRuleHindi = "कार्तिक पूर्णिमा मेले हेतु 15 दिन पूर्व बुकिंग अनिवार्य।"
        ),
        DharmashalaStayListing(
            id = "stay_haridwar_3",
            nameHindi = "अखिल भारतीय ओड क्षत्रिय गंगा आश्रम एवं धर्मशाला",
            category = StayFacilityCategory.DHARMASHALA,
            cityHindi = "हरिद्वार",
            stateHindi = "उत्तराखंड",
            landmarkAddressHindi = "सप्तऋषि आश्रम मार्ग, भूपतवाला, हर की पैड़ी से 2 किमी",
            amenitiesHindi = listOf("गंगा दर्शन बालकनी", "AC कक्ष", "लिफ्ट सुविधा", "सात्विक भोजनालय", "बस/कार पार्किंग"),
            nominalTariffHindi = "₹350 / प्रति दिन",
            tariffPerUnitInr = 350,
            availableRoomsOrBeds = 14,
            wardenOrManagerHindi = "श्री महेंद्र सिंह ओड",
            contactPhone = "+919756011890",
            specialRuleHindi = "तीर्थ यात्रियों एवं बुजुर्गों के लिए ग्राउंड फ्लोर कक्ष आरक्षित।"
        ),
        DharmashalaStayListing(
            id = "stay_jaipur_hostel_4",
            nameHindi = "महाराजा सगर ओड राजपूत आदर्श छात्र एवं छात्रा छात्रावास (Hostel)",
            category = StayFacilityCategory.STUDENT_HOSTEL,
            cityHindi = "जयपुर",
            stateHindi = "राजस्थान",
            landmarkAddressHindi = "गोपालपुरा बाईपास / त्रिवेणी नगर (IAS/RAS कोचिंग हब के पास)",
            amenitiesHindi = listOf("24x7 वातानुकूलित लाइब्रेरी", "हाई-स्पीड Wi-Fi", "पौष्टिक मेस (3 समय भोजन)", "CCTV व बायोमेट्रिक सुरक्षा", "साप्ताहिक IAS/RAS टेस्ट"),
            nominalTariffHindi = "₹2,200 / प्रति माह (भोजन व लाइब्रेरी सहित)",
            tariffPerUnitInr = 2200,
            availableRoomsOrBeds = 9,
            wardenOrManagerHindi = "प्रो. दलपत सिंह ओड (वार्डन)",
            contactPhone = "+919414288900",
            specialRuleHindi = "UPSC, RAS, SSC-JE व कॉलेज विद्यार्थियों हेतु मेरिट आधारित प्रवेश।"
        ),
        DharmashalaStayListing(
            id = "stay_ujjain_5",
            nameHindi = "श्री महाकाल ओड राजपूत समाज विश्रांति गृह, उज्जैन",
            category = StayFacilityCategory.DHARMASHALA,
            cityHindi = "उज्जैन",
            stateHindi = "मध्य प्रदेश",
            landmarkAddressHindi = "महाकाल लोक कॉरिडोर गेट नं. 2 के समीप, इंदौर रोड, उज्जैन",
            amenitiesHindi = listOf("परिवार कक्ष", "महाकाल भस्म आरती मार्गदर्शन", "गर्म जल व लॉकर", "स्वच्छ कैंटीन"),
            nominalTariffHindi = "₹300 / प्रति दिन",
            tariffPerUnitInr = 300,
            availableRoomsOrBeds = 10,
            wardenOrManagerHindi = "श्री विक्रम सिंह ओड (उज्जैन)",
            contactPhone = "+919826055432",
            specialRuleHindi = "परिवार सहित दर्शनार्थियों हेतु विशेष सुविधा।"
        ),
        DharmashalaStayListing(
            id = "stay_kota_hostel_6",
            nameHindi = "सती जसमा ओड राजपूत इंजीनियरिंग एवं मेडिकल विद्यार्थी हॉस्टल",
            category = StayFacilityCategory.STUDENT_HOSTEL,
            cityHindi = "कोटा",
            stateHindi = "राजस्थान",
            landmarkAddressHindi = "तलवंडी / राजीव गांधी नगर, प्रमुख IIT/NEET कोचिंग संस्थानों के पास",
            amenitiesHindi = listOf("शांत अध्ययन कक्ष", "पौष्टिक घर जैसा भोजन", "डॉक्टर ऑन-कॉल", "अभिभावक अतिथि कक्ष"),
            nominalTariffHindi = "₹2,500 / प्रति माह (सब कुछ शामिल)",
            tariffPerUnitInr = 2500,
            availableRoomsOrBeds = 7,
            wardenOrManagerHindi = "इंजी. सोहनलाल ओड",
            contactPhone = "+919413377123",
            specialRuleHindi = "अनाथ एवं बीपीएल मेधावी विद्यार्थियों के लिए 100% निःशुल्क।"
        )
    )

    val initialDharmashalaBookings: List<DharmashalaBookingRecord> = listOf(
        DharmashalaBookingRecord(
            bookingRefId = "BK-PATAN-7042",
            facilityId = "stay_patan_1",
            facilityNameHindi = "श्री सती माता जसमा ओडन भव्य धर्मशाला एवं यात्री निवास",
            cityStateHindi = "पाटण, गुजरात",
            guestNameHindi = "कुंवर राजेंद्र सिंह ओड (परिवार सहित)",
            checkInDateHindi = "14 नवंबर 2026",
            checkOutDateHindi = "16 नवंबर 2026",
            guestsOrBedsCount = 2,
            purposeHindi = "कुलदेवी माता जसमा दर्शन एवं वार्षिक पूजा",
            totalEstimatedFeeLabel = "₹600 (2 दिन • समाज सदस्य रियायती दर)"
        )
    )

    val initialLegalAdvisors: List<LegalAidAdvisorProfile> = listOf(
        LegalAidAdvisorProfile(
            id = "leg_1",
            fullNameHindi = "एडवोकेट प्रताप सिंह ओड (High Court)",
            designationBadgeHindi = "वरिष्ठ अधिवक्ता • राजस्थान उच्च न्यायालय",
            category = LegalAidCategory.PROPERTY_LAND,
            courtOrDepartmentHindi = "राजस्थान हाई कोर्ट, जोधपुर एवं जयपुर पीठ",
            cityStateHindi = "जोधपुर / जयपुर, राजस्थान",
            experienceYears = 19,
            expertiseTopicsHindi = listOf("कृषि व पैतृक भूमि विवाद", "रजिस्ट्री व नामांतरण (Mutation)", "राजस्व मंडल अपील"),
            freeConsultationWindowHindi = "प्रतिदिन सायं 5:00 से 7:00 बजे (समाज बंधुओं हेतु निःशुल्क परामर्श)",
            helplinePhone = "+919414133009",
            familiesHelpedCount = 410,
            avatarStyleId = 1
        ),
        LegalAidAdvisorProfile(
            id = "leg_2",
            fullNameHindi = "श्री रणवीर सिंह ओड (सेवानिवृत्त DSP)",
            designationBadgeHindi = "सेवानिवृत्त उप पुलिस अधीक्षक (Retd. DSP)",
            category = LegalAidCategory.POLICE_ADMIN_HELP,
            courtOrDepartmentHindi = "पुलिस प्रशासन एवं नागरिक सुरक्षा प्रकोष्ठ",
            cityStateHindi = "उदयपुर / अहमदाबाद संभाग",
            experienceYears = 32,
            expertiseTopicsHindi = listOf("FIR व पुलिस प्रक्रिया मार्गदर्शन", "साइबर ठगी से बचाव", "झूठे मुकदमों में विधिक बचाव"),
            freeConsultationWindowHindi = "प्रातः 10:00 से दोपहर 1:00 बजे एवं आपातकालीन हेल्पलाइन",
            helplinePhone = "+919829077551",
            familiesHelpedCount = 530,
            avatarStyleId = 2
        ),
        LegalAidAdvisorProfile(
            id = "leg_3",
            fullNameHindi = "एडवोकेट सुमित्रा चौहान (ओड) (LL.M.)",
            designationBadgeHindi = "पारिवारिक न्यायालय एवं महिला विधिक सलाहकार",
            category = LegalAidCategory.FAMILY_COUNSELING,
            courtOrDepartmentHindi = "पारिवारिक न्यायालय एवं समाज मध्यस्थता केंद्र",
            cityStateHindi = "अहमदाबाद / गांधीनगर, गुजरात",
            experienceYears = 14,
            expertiseTopicsHindi = listOf("पारिवारिक सुलह व पंचायती समझौता", "महिला सुरक्षा व अधिकार", "विवाह पंजीकरण"),
            freeConsultationWindowHindi = "सोमवार से शनिवार • दोपहर 2:00 से 5:00 बजे",
            helplinePhone = "+919825299104",
            familiesHelpedCount = 285,
            avatarStyleId = 3
        ),
        LegalAidAdvisorProfile(
            id = "leg_4",
            fullNameHindi = "श्री हरगोविंद ओड (सेवानिवृत्त तहसीलदार)",
            designationBadgeHindi = "राजस्व एवं सरकारी योजना विशेषज्ञ",
            category = LegalAidCategory.GOVT_SCHEMES_CONSUMER,
            courtOrDepartmentHindi = "राजस्व एवं सामाजिक न्याय विभाग",
            cityStateHindi = "हिसार (हरियाणा) / श्रीगंगानगर",
            experienceYears = 28,
            expertiseTopicsHindi = listOf("ओड राजपूत जाति व मूल निवास प्रमाण-पत्र", "छात्रवृत्ति व EWS/OBC दस्तावेज", "किसान व आवास योजनाएं"),
            freeConsultationWindowHindi = "प्रातः 11:00 से सायं 4:00 बजे",
            helplinePhone = "+919416088321",
            familiesHelpedCount = 690,
            avatarStyleId = 1
        )
    )

    val initialPanchayatPolls: List<SamajPanchayatPoll> = listOf(
        SamajPanchayatPoll(
            id = "poll_1",
            titleHindi = "समाज के विवाह समारोहों में डीजे (DJ) व अनावश्यक आतिशबाजी/दिखावे पर पूर्ण नियंत्रण कर उस राशि को बच्चों की शिक्षा कोष में लगाने पर आपका क्या मत है?",
            categoryBadgeHindi = "⚖️ सामाजिक सुधार प्रस्ताव #1",
            proposedByCommitteeHindi = "अखिल भारतीय ओड राजपूत पंच-पटेल एवं समाज सुधार समिति",
            deadlineLabelHindi = "वोटिंग जारी • 4,820+ सत्यापित वोट",
            descriptionHindi = "युवाओं की उच्च शिक्षा और सादगीपूर्ण राजपूती संस्कारों को बढ़ावा देने हेतु राष्ट्रीय कार्यकारिणी द्वारा प्रस्तावित जनमत।",
            options = listOf(
                SamajPollOption("opt_1a", "✅ पूर्ण सहमत — सादगीपूर्ण विवाह व शिक्षा कोष में सहयोग हो", 3890),
                SamajPollOption("opt_1b", "⚖️ आंशिक सहमत — पारंपरिक ढोल/शहनाई रहे, केवल फिजूलखर्ची रुके", 780),
                SamajPollOption("opt_1c", "🤔 परिवार की स्वेच्छा पर छोड़ा जाए", 162)
            ),
            selectedOptionId = "opt_1a",
            elderConsensusSummaryHindi = "80% से अधिक समाज बंधुओं का स्पष्ट मत है कि विवाह में दिखावे के स्थान पर शिक्षा व छात्रावास निर्माण को प्राथमिकता दी जाए।"
        ),
        SamajPanchayatPoll(
            id = "poll_2",
            titleHindi = "वर्ष 2026-27 का 'अखिल भारतीय ओड राजपूत महासम्मेलन एवं युवा प्रतिभा सम्मान समारोह' किस शहर में आयोजित किया जाना चाहिए?",
            categoryBadgeHindi = "🚩 महासम्मेलन स्थान चयन #2",
            proposedByCommitteeHindi = "राष्ट्रीय महासम्मेलन आयोजन मंडल",
            deadlineLabelHindi = "वोटिंग जारी • 3,410+ सत्यापित वोट",
            descriptionHindi = "जिस शहर को सर्वाधिक मत प्राप्त होंगे, वहीं आगामी राष्ट्रीय अधिवेशन एवं 100+ मेधावी छात्र सम्मान समारोह आयोजित होगा।",
            options = listOf(
                SamajPollOption("opt_2a", "🏛️ पाटण धाम (गुजरात) — कुलदेवी माता जसमा मंदिर परिसर", 1640),
                SamajPollOption("opt_2b", "🏰 जयपुर (राजस्थान) — विद्याधर नगर स्टेडियम", 1120),
                SamajPollOption("opt_2c", "🏛️ नई दिल्ली — तालकटोरा स्टेडियम", 430),
                SamajPollOption("opt_2d", "🛕 उज्जैन / इंदौर (मध्य प्रदेश)", 225)
            ),
            selectedOptionId = null,
            elderConsensusSummaryHindi = "पाटण धाम (गुजरात) और जयपुर (राजस्थान) के बीच सर्वाधिक उत्साह देखा जा रहा है।"
        ),
        SamajPanchayatPoll(
            id = "poll_3",
            titleHindi = "मृत्युभोज (नुक्ता) को पूर्णतः बंद कर केवल 'तीये की बैठक व पगड़ी रस्म' एवं गायत्री यज्ञ/गौशाला सेवा तक सीमित करने के नियम का आप समर्थन करते हैं?",
            categoryBadgeHindi = "🕯️ पंचायती सुधार संकल्प #3",
            proposedByCommitteeHindi = "चौरासी पंचायत एवं वरिष्ठ मार्गदर्शक मंडल",
            deadlineLabelHindi = "वोटिंग जारी • 5,190+ सत्यापित वोट",
            descriptionHindi = "शोकाकुल परिवार पर आर्थिक बोझ समाप्त करने हेतु अनेक जिलों में यह नियम सफलतापूर्वक लागू किया जा चुका है।",
            options = listOf(
                SamajPollOption("opt_3a", "✅ हाँ, मृत्युभोज पूर्णतः बंद हो (100% समर्थन)", 4680),
                SamajPollOption("opt_3b", "🙏 केवल दूर से आए रिश्तेदारों हेतु साधारण भोजन रहे", 435),
                SamajPollOption("opt_3c", "अन्य सुझाव", 78)
            ),
            selectedOptionId = null,
            elderConsensusSummaryHindi = "90% समाज सदस्यों ने मृत्युभोज प्रथा को पूर्णतः बंद कर शोकाकुल परिवार को संबल देने का समर्थन किया है।"
        )
    )
}

// ============================================================================
// 12. SUPER ADMIN PANEL & CONTENT MANAGEMENT CONSOLE MODELS
// ============================================================================

data class TrustBankAccountConfig(
    val trustNameHindi: String = "श्री सती शिरोमणि माता जसमा ओडन मंदिर एवं अखिल भारतीय ओड राजपूत महासभा ट्रस्ट",
    val bankName: String = "भारतीय स्टेट बैंक (State Bank of India - पाटण/जयपुर मुख्य शाखा)",
    val accountHolderName: String = "MAA JASMA ODAN SAMAJ TRUST PATAN",
    val accountNumber: String = "3984019284710",
    val ifscCode: String = "SBIN0004821",
    val officialUpiId: String = "maajasma.patandham@sbi",
    val qrCodeTitleLabel: String = "पाटण धाम एवं समाज विकास आधिकारिक मर्चेंट QR (BHIM / GPay / PhonePe)",
    val qrCodeThemeStyle: Int = 0, // 0 = Royal Gold Crest QR, 1 = Saffron Mandir QR, 2 = Emerald Verified 80G QR
    val customQrImageUri: String? = null,
    val lastUpdatedByAdmin: String = "मुख्य प्रशासक (Chief Administrator)"
)

data class KundaliMilanConfig(
    val minRequiredGuna: Int = 18, // Out of 36 Ashtakoot Gunas
    val enforceSelfGotraExclusion: Boolean = true,
    val enforceNanihalGotraExclusion: Boolean = true,
    val strictManglikCompatibility: Boolean = true,
    val requireNadiDoshaCheck: Boolean = true,
    val approvedProfileIds: Set<String> = setOf("mat_101", "mat_102", "mat_103"),
    val rejectedProfileIds: Set<String> = emptySet()
)

data class KundaliGunaScoreReport(
    val groomName: String,
    val brideName: String,
    val groomGotra: String,
    val brideGotra: String,
    val groomManglik: String,
    val brideManglik: String,
    val varnaGuna: Int = 1,       // Max 1
    val vashyaGuna: Int = 2,      // Max 2
    val taraGuna: Int = 3,        // Max 3
    val yoniGuna: Int = 3,        // Max 4
    val grahaMaitriGuna: Int = 4, // Max 5
    val ganaGuna: Int = 5,        // Max 6
    val bhakootGuna: Int = 6,     // Max 7
    val nadiGuna: Int = 8,        // Max 8
    val gotraValid: Boolean = true,
    val manglikCompatible: Boolean = true,
    val verdictHindi: String = "उत्तम वैवाहिक मिलान (शुभ एवं शास्त्र सम्मत)"
) {
    val totalGuna: Int
        get() = (varnaGuna + vashyaGuna + taraGuna + yoniGuna + grahaMaitriGuna + ganaGuna + bhakootGuna + nadiGuna).coerceIn(0, 36)
}

data class AdminPromptPreviewConfig(
    val currentPromptInput: String = "",
    val stagedBannerHeadlineHindi: String = "॥ जय सती शिरोमणि माता जसमा ओडन • सूर्यवंशी ओड राजपूत समाज महासंघ ॥",
    val stagedAnnouncementSubtextHindi: String = "पाटण धाम वार्षिक महाकुंभ, सामूहिक विवाह एवं छात्रवृत्ति पंजीकरण प्रारंभ — अभी जुड़ें!",
    val stagedCardTitleHindi: String = "सुपर एडमिन विशेष सूचना कार्ड",
    val stagedCardBodyHindi: String = "अखिल भारतीय ओड राजपूत समाज के सभी प्रदेश अध्यक्षों एवं युवाओं से अपील है कि डिजिटल डायरेक्टरी एवं रक्तदाता सूची में अपना नाम सत्यापित करें।",
    val stagedThemePresetId: Int = 0, // 0 = Royal Maroon & Gold, 1 = Sacred Kesariya & Ivory, 2 = Imperial Navy & Heritage Gold
    val showDynamicAnnouncementOnHome: Boolean = true,
    val isLiveAppliedToApp: Boolean = false,
    val appliedHistoryLogs: List<String> = listOf(
        "सिस्टम प्रारंभ: रॉयल राजपूताना केसरिया-मैरून थीम व १०३ पीढ़ी वंशावली सक्रिय।",
        "सुपर एडमिन सुरक्षा नीति सक्षम।"
    )
)

// ============================================================================
// 13. SUPER ADMIN 6 ENTERPRISE CONTROL SYSTEMS MODELS
// ============================================================================

// 1) Sub-Admin & District Coordinator Manager (उप-एडमिन एवं जिला समन्वयक प्रबंधन)
data class SubAdminCoordinatorRecord(
    val id: String,
    val memberUid: String,
    val leaderNameHindi: String,
    val mobileNumber: String,
    val stateHindi: String,
    val districtHindi: String,
    val roleTitleHindi: String, // e.g., "जिला एडमिन एवं संयोजक", "प्रदेश युवा समन्वयक"
    val adminRole: AdminRole = AdminRole.DISTRICT_ADMIN,
    val canVerifyMemberKyc: Boolean = true,
    val canModerateUgcPosts: Boolean = true,
    val canApproveBloodSos: Boolean = true,
    val canSendDistrictAlerts: Boolean = false,
    val assignedByMasterPhone: String = "super_admin",
    val assignedDateHindi: String = "सक्रिय • 2026",
    val isActive: Boolean = true
)

// 2) Reported Content & Abuse Queue (UGC Moderation Desk)
data class UgcModerationQueueItem(
    val reportId: String,
    val targetType: String, // "POST", "REEL", "COMMENT", "PROFILE"
    val targetId: String,
    val authorId: String,
    val authorName: String,
    val authorLocation: String,
    val contentPreviewHindi: String,
    val reasonHindi: String,
    val reportedByHindi: String,
    val reportedTimeHindi: String,
    val statusLabelHindi: String = "लंबित (Pending Review)"
)

// 3) Mass Community Broadcast & Push Notification Sender
enum class BroadcastTargetScope(val hindiLabel: String, val englishLabel: String) {
    ALL_INDIA("अखिल भारतीय (All India)", "All India"),
    SPECIFIC_STATE("विशेष राज्य (Specific State)", "Specific State"),
    SPECIFIC_DISTRICT("विशेष जिला (Specific District)", "Specific District")
}

data class CommunityBroadcastRecord(
    val id: String,
    val headlineHindi: String,
    val messageHindi: String,
    val targetScope: BroadcastTargetScope,
    val targetStateHindi: String,
    val targetDistrictHindi: String,
    val priorityLabelHindi: String, // "🚨 अति आवश्यक पुश अलर्ट", "📢 सामान्य समाज ब्रॉडकास्ट"
    val estimatedRecipientsCount: Int,
    val sentTimestampHindi: String
)

// 4) Excel/PDF Data Exporter
enum class AdminExportDatasetType(val hindiTitle: String, val englishSub: String) {
    DIRECTORY_MEMBERS("समाज डायरेक्टरी सदस्य (Directory Members)", "Directory Members"),
    BLOOD_DONORS("रक्तदाता सूची (Blood Donors)", "Blood Donors"),
    DONATION_ACCOUNTS("दान व ट्रस्ट खाता लॉग (Donation Accounts Log)", "Donation Accounts")
}

enum class AdminExportFormat(val label: String, val extension: String) {
    EXCEL("Excel (.xlsx / CSV)", ".xlsx"),
    PDF("PDF (.pdf Report)", ".pdf")
}

data class AdminDataExportReport(
    val exportId: String,
    val datasetType: AdminExportDatasetType,
    val format: AdminExportFormat,
    val fileName: String,
    val generatedAtHindi: String,
    val totalRecords: Int,
    val tableHeaders: List<String>,
    val tableRows: List<List<String>>,
    val summaryNoteHindi: String
)

// 6) Home Dynamic Banner & Notice Controller
data class HomeDynamicNoticeBanner(
    val id: String,
    val badgeTypeHindi: String, // e.g., "🚨 अति आवश्यक सूचना", "🚩 पाटण धाम महासम्मेलन", "🩸 रक्तदान अपील"
    val headlineHindi: String,
    val messageHindi: String,
    val themeStyleId: Int = 0, // 0 = Royal Maroon & Gold, 1 = Kesariya Saffron, 2 = Emergency Crimson
    val isActive: Boolean = true,
    val isPinnedTop: Boolean = true,
    val updatedAtHindi: String = "अभी लाइव (मुख्य प्रशासक)"
)

object AdminEnterpriseSampleRepository {

    val initialSubAdminCoordinators: List<SubAdminCoordinatorRecord> = listOf(
        SubAdminCoordinatorRecord(
            id = "subadm_1",
            memberUid = "usr_02",
            leaderNameHindi = "कुंवर विक्रम सिंह ओड",
            mobileNumber = "+91 98250 11223",
            stateHindi = "गुजरात",
            districtHindi = "पाटण (Patan)",
            roleTitleHindi = "प्रदेश एडमिन (State Admin) एवं पाटण धाम ट्रस्ट समन्वयक",
            adminRole = AdminRole.STATE_ADMIN,
            canVerifyMemberKyc = true,
            canModerateUgcPosts = true,
            canApproveBloodSos = true,
            canSendDistrictAlerts = true,
            assignedDateHindi = "10 जनवरी 2026 से सक्रिय"
        ),
        SubAdminCoordinatorRecord(
            id = "subadm_2",
            memberUid = "usr_04",
            leaderNameHindi = "इं. महेंद्र सिंह ओड",
            mobileNumber = "+91 94140 55678",
            stateHindi = "राजस्थान",
            districtHindi = "जयपुर (Jaipur)",
            roleTitleHindi = "जयपुर संभाग एवं जिला समन्वयक (District Admin)",
            adminRole = AdminRole.DISTRICT_ADMIN,
            canVerifyMemberKyc = true,
            canModerateUgcPosts = true,
            canApproveBloodSos = true,
            canSendDistrictAlerts = false,
            assignedDateHindi = "15 फरवरी 2026 से सक्रिय"
        ),
        SubAdminCoordinatorRecord(
            id = "subadm_3",
            memberUid = "usr_05",
            leaderNameHindi = "ठाकुर भंवर लाल ओड",
            mobileNumber = "+91 98292 88990",
            stateHindi = "राजस्थान",
            districtHindi = "जोधपुर (Jodhpur)",
            roleTitleHindi = "राजस्थान प्रदेश एडमिन (State Admin) • मारवाड़ संभाग",
            adminRole = AdminRole.STATE_ADMIN,
            canVerifyMemberKyc = true,
            canModerateUgcPosts = true,
            canApproveBloodSos = true,
            canSendDistrictAlerts = true,
            assignedDateHindi = "02 मार्च 2026 से सक्रिय"
        ),
        SubAdminCoordinatorRecord(
            id = "subadm_4",
            memberUid = "usr_10",
            leaderNameHindi = "ठाकुर देवेंद्र सिंह ओड",
            mobileNumber = "+91 94250 91234",
            stateHindi = "मध्य प्रदेश",
            districtHindi = "उज्जैन (Ujjain)",
            roleTitleHindi = "मालवा प्रांत जिला एडमिन (District Admin) • उज्जैन",
            adminRole = AdminRole.DISTRICT_ADMIN,
            canVerifyMemberKyc = true,
            canModerateUgcPosts = true,
            canApproveBloodSos = false,
            canSendDistrictAlerts = false,
            assignedDateHindi = "18 मार्च 2026 से सक्रिय"
        )
    )

    val initialUgcModerationQueue: List<UgcModerationQueueItem> = listOf(
        UgcModerationQueueItem(
            reportId = "rep_ugc_101",
            targetType = "POST",
            targetId = "post_2",
            authorId = "user_spam_91",
            authorName = "अज्ञात प्रचार अकाउंट (Unverified Promo)",
            authorLocation = "अहमदाबाद, गुजरात",
            contentPreviewHindi = "पोस्ट: बिना सत्यापन बाहरी व्यावसायिक लोन एजेंट का विज्ञापन एवं स्पैम लिंक...",
            reasonHindi = "स्पैम या भ्रामक प्रचार (Spam / Misleading)",
            reportedByHindi = "3 समाज सदस्यों द्वारा रिपोर्ट किया गया",
            reportedTimeHindi = "25 मिनट पहले"
        ),
        UgcModerationQueueItem(
            reportId = "rep_ugc_102",
            targetType = "REEL",
            targetId = "reel_3",
            authorId = "user_fake_88",
            authorName = "फर्जी प्रोफाइल यूजर (Suspected ID)",
            authorLocation = "कोटा, राजस्थान",
            contentPreviewHindi = "रील: समाज के नाम पर अमर्यादित ऑडियो ट्रैक एवं भ्रामक टिप्पणी...",
            reasonHindi = "अभद्र या आपत्तिजनक सामग्री (Inappropriate Media)",
            reportedByHindi = "जयपुर जिला मॉडरेटर द्वारा फ्लैग किया गया",
            reportedTimeHindi = "1 घंटे पहले"
        ),
        UgcModerationQueueItem(
            reportId = "rep_ugc_103",
            targetType = "COMMENT",
            targetId = "cmt_402",
            authorId = "user_troll_77",
            authorName = "राकेश कुमार (असत्यापित)",
            authorLocation = "दिल्ली NCR",
            contentPreviewHindi = "कमेंट: महासम्मेलन पोस्ट पर अनावश्यक राजनीतिक विवाद एवं व्यक्तिगत आक्षेप...",
            reasonHindi = "उत्पीड़न या अपमानजनक भाषा (Harassment / Abuse)",
            reportedByHindi = "ठाकुर राजवीर सिंह ओड द्वारा रिपोर्ट",
            reportedTimeHindi = "2 घंटे पहले"
        )
    )

    val initialBroadcastHistory: List<CommunityBroadcastRecord> = listOf(
        CommunityBroadcastRecord(
            id = "bcast_101",
            headlineHindi = "🚩 पाटण धाम वार्षिक महासम्मेलन एवं सामूहिक विवाह पंजीकरण प्रारंभ",
            messageHindi = "सभी प्रदेश व जिला पदाधिकारियों को सूचित किया जाता है कि आगामी पूर्णिमा को पाटण धाम में राष्ट्रीय बैठक आयोजित होगी।",
            targetScope = BroadcastTargetScope.ALL_INDIA,
            targetStateHindi = "संपूर्ण भारत (All States)",
            targetDistrictHindi = "सभी जिले",
            priorityLabelHindi = "🚨 अति आवश्यक पुश अलर्ट (High Priority)",
            estimatedRecipientsCount = 18450,
            sentTimestampHindi = "आज • प्रातः 09:30 बजे"
        ),
        CommunityBroadcastRecord(
            id = "bcast_102",
            headlineHindi = "🩸 जयपुर जिला आपातकालीन रक्तदान शिविर — रविवार प्रातः 10 बजे",
            messageHindi = "सांगानेर समाज भवन में आयोजित रक्तदान शिविर में अधिक से अधिक युवा पधारें।",
            targetScope = BroadcastTargetScope.SPECIFIC_DISTRICT,
            targetStateHindi = "राजस्थान",
            targetDistrictHindi = "जयपुर",
            priorityLabelHindi = "📢 जिला विशेष अलर्ट",
            estimatedRecipientsCount = 3420,
            sentTimestampHindi = "कल • सायं 06:15 बजे"
        )
    )

    val initialHomeDynamicBanners: List<HomeDynamicNoticeBanner> = listOf(
        HomeDynamicNoticeBanner(
            id = "hb_1",
            badgeTypeHindi = "🚩 राष्ट्रीय महासम्मेलन घोषणा",
            headlineHindi = "श्री पाटण धाम माता जसमा मंदिर स्वर्ण कलश एवं समाज महाकुंभ 2026",
            messageHindi = "अखिल भारतीय ओड राजपूत समाज के समस्त बंधुओं का पाटण धाम (गुजरात) में हार्दिक स्वागत है। धर्मशाला बुकिंग एवं डिजिटल आईडी कार्ड ऐप से डाउनलोड करें।",
            themeStyleId = 0,
            isActive = true,
            isPinnedTop = true,
            updatedAtHindi = "मुख्य प्रशासक द्वारा पिन किया गया"
        ),
        HomeDynamicNoticeBanner(
            id = "hb_2",
            badgeTypeHindi = "🎓 मेधावी छात्रवृत्ति सूचना",
            headlineHindi = "UPSC, RAS, GPSC एवं इंजीनियरिंग छात्रवृत्ति आवेदन पोर्टल खुला है",
            messageHindi = "10वीं/12वीं में 85%+ अंक प्राप्त करने वाले एवं प्रतियोगी परीक्षाओं की तैयारी कर रहे विद्यार्थी 'शिक्षा व मार्गदर्शन' टैब में पंजीकरण करें।",
            themeStyleId = 1,
            isActive = true,
            isPinnedTop = false,
            updatedAtHindi = "शिक्षा प्रकोष्ठ एवं सुपर एडमिन द्वारा जारी"
        )
    )

    val initialCommunityExpenses: List<CommunityExpenseRecord> = listOf(
        CommunityExpenseRecord(
            id = "exp_01",
            causeTitleHindi = "पाटण धाम माता जसमा मंदिर गर्भगृह मकराना मार्बल व नक्काशी कार्य",
            categoryHindi = "🏛️ मंदिर निर्माण व जीर्णोद्धार",
            vendorOrBeneficiaryHindi = "श्री विश्वकर्मा मार्बल आर्ट्स, पाटण",
            amountInr = 850000L,
            expenseDateHindi = "12 अक्टूबर 2026",
            voucherNumber = "EXP-PATAN-2026-081",
            receiptNoteHindi = "जीएसटी बिल नं. GST-90412 एवं ट्रस्टी निरीक्षण रिपोर्ट संलग्न।"
        ),
        CommunityExpenseRecord(
            id = "exp_02",
            causeTitleHindi = "जयपुर छात्र छात्रावास 24x7 डिजिटल लाइब्रेरी फर्नीचर एवं 10 कंप्यूटर/टैबलेट",
            categoryHindi = "🎓 छात्रावास एवं शिक्षा विस्तार",
            vendorOrBeneficiaryHindi = "राजपूत इंफोटेक सॉल्यूशंस, जयपुर",
            amountInr = 320000L,
            expenseDateHindi = "28 सितंबर 2026",
            voucherNumber = "EXP-JPR-2026-140",
            receiptNoteHindi = "10 कंप्यूटर सेट, हाई-स्पीड राउटर एवं इनवर्टर बैकअप बिल स्वीकृत।"
        ),
        CommunityExpenseRecord(
            id = "exp_03",
            causeTitleHindi = "UPSC एवं RAS मेधावी छात्रवृत्ति — 5 विद्यार्थियों की वार्षिक कोचिंग फीस",
            categoryHindi = "📚 मेधावी छात्रवृत्ति वितरण",
            vendorOrBeneficiaryHindi = "दृष्टि IAS एवं स्प्रिंगबोर्ड अकादमी, जयपुर/दिल्ली",
            amountInr = 450000L,
            expenseDateHindi = "15 सितंबर 2026",
            voucherNumber = "EXP-SCH-2026-022",
            receiptNoteHindi = "5 मेधावी छात्रों के कोचिंग रसीद वाउचर एवं आधार कार्ड संलग्न।"
        ),
        CommunityExpenseRecord(
            id = "exp_04",
            causeTitleHindi = "भीलवाड़ा सड़क दुर्घटना में घायल समाज परिवार को आपातकालीन ICU चिकित्सा सहायता",
            categoryHindi = "🏥 आपातकालीन चिकित्सा सहायता",
            vendorOrBeneficiaryHindi = "महात्मा गांधी हॉस्पिटल, भीलवाड़ा",
            amountInr = 175000L,
            expenseDateHindi = "02 अक्टूबर 2026",
            voucherNumber = "EXP-MED-2026-049",
            receiptNoteHindi = "जिला संयोजक की संस्तुति पर हॉस्पिटल अकाउंट में सीधे RTGS भुगतान।"
        ),
        CommunityExpenseRecord(
            id = "exp_05",
            causeTitleHindi = "अखिल भारतीय सामूहिक विवाह सम्मेलन मंडप, साफा व कन्यादान बर्तन किट अग्रिम",
            categoryHindi = "🤝 सामूहिक विवाह कोष",
            vendorOrBeneficiaryHindi = "श्री श्याम टेंट एवं इवेंट्स, जोधपुर",
            amountInr = 280000L,
            expenseDateHindi = "20 अक्टूबर 2026",
            voucherNumber = "EXP-VIVAH-2026-015",
            receiptNoteHindi = "21 कन्याओं के कन्यादान उपहार एवं मंडप व्यवस्था हेतु अग्रिम भुगतान।"
        )
    )

    val initialAuditLogs: List<AdminAuditLogEntry> = listOf(
        AdminAuditLogEntry(
            id = "aud_01",
            actorNameHindi = "मुख्य प्रशासक",
            actorRoleHindi = "सुपर एडमिन पोर्टल",
            actionSummaryHindi = "सुरक्षा सत्र लॉगिन",
            targetDetailsHindi = "बायोमेट्रिक व मास्टर ओटीपी प्रमाणीकरण सफल। एडमिन कंसोल सक्रिय।",
            timestampHindi = "आज • 10:45 AM",
            isHighAlert = false,
            iconCategory = "SECURITY"
        ),
        AdminAuditLogEntry(
            id = "aud_02",
            actorNameHindi = "मुख्य प्रशासक",
            actorRoleHindi = "सुपर एडमिन पोर्टल",
            actionSummaryHindi = "व्यय वाउचर #EXP-PATAN-2026-081 स्वीकृत",
            targetDetailsHindi = "पाटण धाम मंदिर मार्बल कार्य हेतु ₹8,50,000 व्यय लेजर में दर्ज।",
            timestampHindi = "आज • 09:15 AM",
            isHighAlert = false,
            iconCategory = "FINANCE"
        ),
        AdminAuditLogEntry(
            id = "aud_03",
            actorNameHindi = "कुंवर विक्रम सिंह ओड",
            actorRoleHindi = "जिला एडमिन (पाटण)",
            actionSummaryHindi = "UGC आपत्तिजनक पोस्ट हटाई गई",
            targetDetailsHindi = "स्पैम विज्ञापन पोस्ट (ID: post_2) को मॉडरेट कर यूजर अकाउंट चेतावनी जारी की।",
            timestampHindi = "कल • 04:30 PM",
            isHighAlert = true,
            iconCategory = "UGC"
        ),
        AdminAuditLogEntry(
            id = "aud_04",
            actorNameHindi = "मुख्य प्रशासक",
            actorRoleHindi = "सुपर एडमिन पोर्टल",
            actionSummaryHindi = "मास ब्रॉडकास्ट पुश अलर्ट प्रेषित",
            targetDetailsHindi = "अखिल भारतीय स्तर पर 18,450 सदस्यों को महासम्मेलन सूचना भेजी गई।",
            timestampHindi = "कल • 11:20 AM",
            isHighAlert = false,
            iconCategory = "BROADCAST"
        ),
        AdminAuditLogEntry(
            id = "aud_05",
            actorNameHindi = "इं. महेंद्र सिंह ओड",
            actorRoleHindi = "जिला एडमिन (जयपुर)",
            actionSummaryHindi = "3 रक्तदाताओं का KYC सत्यापन",
            targetDetailsHindi = "जयपुर जिले के 3 युवाओं के ब्लड ग्रुप व फोन नंबर सत्यापित कर राजपूती शील्ड प्रदान की।",
            timestampHindi = "2 दिन पूर्व • 02:10 PM",
            isHighAlert = false,
            iconCategory = "SETTINGS"
        ),
        AdminAuditLogEntry(
            id = "aud_06",
            actorNameHindi = "मुख्य प्रशासक",
            actorRoleHindi = "सुपर एडमिन पोर्टल",
            actionSummaryHindi = "टॉक्सिक शब्द ब्लैकलिस्ट अपडेट",
            targetDetailsHindi = "सार्वजनिक चैट एवं कमेंट्स में अपशब्दों व फर्जी प्रचार पर स्वतः फिल्टर लागू।",
            timestampHindi = "3 दिन पूर्व • 06:40 PM",
            isHighAlert = true,
            iconCategory = "SECURITY"
        )
    )

    val defaultToxicBlacklist: List<String> = listOf(
        "गाली", "अपशब्द", "farrad", "scam", "बकवास", "फर्जी", "धोखा", "चोर", "abuse", "fraud", "नकली"
    )

    val initialStateDemographics: List<StateDemographicMetric> = listOf(
        StateDemographicMetric(
            stateNameHindi = "राजस्थान (Rajasthan)",
            totalMembers = 15420,
            youthCount = 8950,
            govtOfficersCount = 740,
            businessOwnersCount = 3380,
            matrimonyProfilesCount = 1240,
            bloodDonorsCount = 1680,
            percentageOfTotal = 38.6f
        ),
        StateDemographicMetric(
            stateNameHindi = "गुजरात (Gujarat)",
            totalMembers = 12850,
            youthCount = 7420,
            govtOfficersCount = 510,
            businessOwnersCount = 3120,
            matrimonyProfilesCount = 980,
            bloodDonorsCount = 1350,
            percentageOfTotal = 32.1f
        ),
        StateDemographicMetric(
            stateNameHindi = "मध्य प्रदेश (Madhya Pradesh)",
            totalMembers = 6980,
            youthCount = 4120,
            govtOfficersCount = 310,
            businessOwnersCount = 1290,
            matrimonyProfilesCount = 540,
            bloodDonorsCount = 690,
            percentageOfTotal = 17.4f
        ),
        StateDemographicMetric(
            stateNameHindi = "दिल्ली NCR (Delhi NCR)",
            totalMembers = 3360,
            youthCount = 2080,
            govtOfficersCount = 190,
            businessOwnersCount = 680,
            matrimonyProfilesCount = 270,
            bloodDonorsCount = 340,
            percentageOfTotal = 8.4f
        ),
        StateDemographicMetric(
            stateNameHindi = "हरियाणा व पंजाब (Haryana & Punjab)",
            totalMembers = 3140,
            youthCount = 1890,
            govtOfficersCount = 150,
            businessOwnersCount = 610,
            matrimonyProfilesCount = 230,
            bloodDonorsCount = 310,
            percentageOfTotal = 7.9f
        ),
        StateDemographicMetric(
            stateNameHindi = "महाराष्ट्र (Maharashtra)",
            totalMembers = 1720,
            youthCount = 1040,
            govtOfficersCount = 80,
            businessOwnersCount = 450,
            matrimonyProfilesCount = 130,
            bloodDonorsCount = 180,
            percentageOfTotal = 4.3f
        )
    )

    val popupBannerPresetImages: List<Pair<String, String>> = listOf(
        "🏛️ पाटण धाम मंदिर" to "https://images.unsplash.com/photo-1544717305-2782549b5136?auto=format&fit=crop&w=1000&q=80",
        "🚩 सूर्यवंशी ध्वज व महाकुंभ" to "https://images.unsplash.com/photo-1590076215667-875d4ef2d7ee?auto=format&fit=crop&w=1000&q=80",
        "🎓 मेधावी छात्रवृत्ति" to "https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=1000&q=80",
        "🩸 रक्तदान शिविर" to "https://images.unsplash.com/photo-1615461066841-6116e61058f4?auto=format&fit=crop&w=1000&q=80"
    )
}

// ============================================================================
// 14. SUPER ADMIN 6 CORE ADMINISTRATIVE SYSTEMS MODELS
// ============================================================================

// 1) Maintenance Mode & App Kill-Switch
data class AppMaintenanceConfig(
    val isMaintenanceModeEnabled: Boolean = false,
    val maintenanceNoticeHindi: String = "समाज ऐप मेंटेनेंस एवं डेटाबेस अपग्रेड कार्य प्रगति पर है, कृपया थोड़ी देर बाद पुनः प्रयास करें।",
    val scheduledResumeTime: String = "आज सायं 08:00 बजे",
    val emergencyContactPhone: String = "admin@oadrajputsamaj.org",
    val lastToggledByAdmin: String = "मुख्य प्रशासक (Super Admin)"
)

// 2) Force Update Version Controller
data class AppVersionControlConfig(
    val currentClientVersionCode: Int = com.example.BuildConfig.VERSION_CODE,
    val minimumSupportedVersionCode: Int = 1,
    val latestPlayStoreVersionName: String = com.example.BuildConfig.VERSION_NAME,
    val releaseNotesHindi: String = "नवीनतम क्रैश-सेफ स्टार्टअप फिक्स, रोबस्ट डेटाबेस फॉलबैक और वर्जन ${com.example.BuildConfig.VERSION_CODE} अपडेट",
    val isForceUpdateActive: Boolean = false,
    val playStoreUrl: String = "https://play.google.com/store/apps/details?id=com.aistudio.oadrajputsamaj.kxmzpq"
)

// 3) Expense Ledger & Financial Transparency
data class CommunityExpenseRecord(
    val id: String,
    val causeTitleHindi: String,
    val categoryHindi: String,
    val vendorOrBeneficiaryHindi: String,
    val amountInr: Long,
    val expenseDateHindi: String,
    val voucherNumber: String,
    val receiptNoteHindi: String,
    val approvedByAdminPhone: String = "मुख्य प्रशासक"
)

// 4) Admin Audit Trail (Security Log)
data class AdminAuditLogEntry(
    val id: String,
    val actorNameHindi: String,
    val actorRoleHindi: String,
    val actionSummaryHindi: String,
    val targetDetailsHindi: String,
    val timestampHindi: String,
    val isHighAlert: Boolean = false,
    val iconCategory: String = "SECURITY" // "SECURITY", "FINANCE", "UGC", "SETTINGS", "BROADCAST"
)

// 5) In-App Profanity & Toxic Word Blacklist Filter
data class ToxicWordFilterConfig(
    val isFilterEnabled: Boolean = true,
    val blacklistedWords: List<String> = AdminEnterpriseSampleRepository.defaultToxicBlacklist,
    val replacementMask: String = "****",
    val totalFilteredAttempts: Int = 14
)

// 6) Samaj Demographic Growth Analytics
data class StateDemographicMetric(
    val stateNameHindi: String,
    val totalMembers: Int,
    val youthCount: Int,
    val govtOfficersCount: Int,
    val businessOwnersCount: Int,
    val matrimonyProfilesCount: Int,
    val bloodDonorsCount: Int,
    val percentageOfTotal: Float
)

// 7) App-Open Announcement Popup Banner Config (होम पॉपअप बैनर व घोषणा)
data class AppOpenPopupBannerConfig(
    val isEnabled: Boolean = true,
    val imageUrl: String = "https://images.unsplash.com/photo-1544717305-2782549b5136?auto=format&fit=crop&w=1000&q=80",
    val bannerMediaUrl: String = "",
    val bannerMediaType: String = "image", // "image" or "video"
    val titleHindi: String = "॥ श्री पाटण धाम माता जसमा महाकुंभ एवं वार्षिक अधिवेशन 2026 ॥",
    val descriptionHindi: String = "अखिल भारतीय ओड राजपूत समाज के समस्त बंधुओं को सूचित किया जाता है कि आगामी पूर्णिमा को कुलदेवी माता जसमा धाम, पाटण (गुजरात) में भव्य महाकुंभ एवं 100+ मेधावी प्रतिभा सम्मान समारोह आयोजित होगा।",
    val actionButtonTextHindi: String = "अधिक जानकारी व फॉलो करें",
    val destinationUrl: String = "https://www.instagram.com/oadrajputsamaj",
    val actionUrlOrTarget: String = "https://www.instagram.com/oadrajputsamaj",
    val lastUpdatedByAdmin: String = "मुख्य प्रशासक (Super Admin)"
) {
    val effectiveDestinationUrl: String
        get() = destinationUrl.ifBlank { actionUrlOrTarget }

    val effectiveMediaUrl: String
        get() = bannerMediaUrl.ifBlank { imageUrl }

    val isVideoBanner: Boolean
        get() {
            if (bannerMediaType.equals("video", ignoreCase = true)) return true
            val lower = effectiveMediaUrl.trim().lowercase()
            return lower.contains(".mp4") ||
                lower.contains(".webm") ||
                lower.contains(".mov") ||
                lower.contains(".m4v") ||
                lower.contains(".3gp") ||
                lower.contains("/video/") ||
                lower.contains("%2fvideo%2f")
        }
}

// ============================================================================
// 15. TWO-WAY LIVE EMERGENCY LOCATION TRACKING & ROUTE ASSISTANCE MODELS
// ============================================================================

data class EmergencyLatLng(
    val latitude: Double,
    val longitude: Double,
    val landmarkHindi: String = ""
)

data class EmergencyRouteWaypoint(
    val point: EmergencyLatLng,
    val distanceFromStartMeters: Int,
    val instructionHindi: String,
    val roadNameHindi: String
)

data class NearbyEmergencyHelper(
    val id: String,
    val helperNameHindi: String,
    val gotraHindi: String,
    val designationHindi: String,
    val bloodGroupLabel: String,
    val distanceMeters: Int,
    val distanceLabelHindi: String, // e.g., "आपसे 650 मीटर दूर"
    val etaMinutes: Int,
    val vehicleTypeHindi: String, // e.g., "🚗 कार (NH-27 सर्विस रोड)"
    val isDrivingCar: Boolean = true,
    val currentLandmarkHindi: String,
    val contactPhone: String,
    val avatarStyleId: Int = 1,
    val helperLocation: EmergencyLatLng,
    val routeWaypointsToUser: List<EmergencyRouteWaypoint>,
    val isOnlineOnRadar: Boolean = true
)

data class IncomingEmergencyAlert(
    val alertId: String,
    val distressedUserId: String,
    val distressedUserNameHindi: String,
    val distressedUserGotraHindi: String,
    val distressedUserBloodGroup: String,
    val distressedUserPhone: String,
    val distressedUserAvatarStyle: Int = 1,
    val distressedUserPhotoUri: String? = null,
    val distressedLandmarkHindi: String,
    val helperId: String,
    val helperNameHindi: String,
    val helperDesignationHindi: String,
    val helperPhone: String,
    val helperVehicleHindi: String,
    val helperIsCarPin: Boolean = true,
    val exactDistanceMeters: Int,
    val exactDistanceLabelHindi: String, // e.g., "आपसे 650 मीटर दूर"
    val distressNoteHindi: String,
    val distressedLocation: EmergencyLatLng,
    val helperStartLocation: EmergencyLatLng,
    val routeWaypoints: List<EmergencyRouteWaypoint>,
    val dispatchedTimeHindi: String = "अभी लाइव (आपातकालीन SOS सिग्नल)"
)

data class LiveEmergencyTrackingSession(
    val sessionId: String,
    val distressedUserNameHindi: String,
    val distressedUserPhone: String,
    val distressedUserGotraHindi: String,
    val distressedUserBloodGroup: String,
    val distressedUserAvatarStyle: Int = 1,
    val distressedUserPhotoUri: String? = null,
    val distressedLandmarkHindi: String,
    val distressedLocation: EmergencyLatLng,
    val helperId: String,
    val helperNameHindi: String,
    val helperDesignationHindi: String,
    val helperPhone: String,
    val helperVehicleHindi: String,
    val helperIsCarPin: Boolean = true,
    val helperStartLocation: EmergencyLatLng,
    val helperCurrentLocation: EmergencyLatLng,
    val routeWaypoints: List<EmergencyRouteWaypoint>,
    val routeProgressFraction: Float = 0.0f, // 0.0f (start) -> 1.0f (arrived at User A)
    val initialDistanceMeters: Int = 650,
    val remainingDistanceMeters: Int = 650,
    val etaMinutes: Int = 2,
    val currentTurnInstructionHindi: String = "सीधे आगे बढ़ें — गोपालपुरा बाईपास मुख्य मार्ग",
    val currentRoadNameHindi: String = "NH-27 सर्विस रोड / टोंक रोड कॉरिडोर",
    val helperSpeedKmh: Int = 36,
    val helperBearingDegrees: Float = 42f,
    val distressNoteHindi: String = "आपातकालीन सहायता अनुरोध — लाइव लोकेशन साझा है",
    val isSimulationPaused: Boolean = false,
    val hasArrived: Boolean = false,
    val isGpsPermissionGranted: Boolean = false,
    val realDeviceGpsLocation: EmergencyLatLng? = null
) {
    val remainingDistanceFormattedHindi: String
        get() = if (remainingDistanceMeters <= 15 || hasArrived) {
            "बची हुई दूरी: 0 मीटर (सहायक पहुँच गए!)"
        } else {
            "बची हुई दूरी: $remainingDistanceMeters मीटर"
        }

    val etaFormattedHindi: String
        get() = when {
            hasArrived || remainingDistanceMeters <= 15 -> "पहुँचने का अनुमानित समय: पहुँच गए ✓"
            remainingDistanceMeters < 180 -> "पहुँचने का अनुमानित समय: < 1 मिनट"
            else -> "पहुँचने का अनुमानित समय: $etaMinutes मिनट"
        }
}

object EmergencyRadarSampleRepository {

    val defaultDistressedUserLocation = EmergencyLatLng(
        latitude = 26.8865,
        longitude = 75.7964,
        landmarkHindi = "गोपालपुरा बाईपास चौराहा, श्री माता जसमा सामुदायिक केंद्र के पास, जयपुर"
    )

    val presetDistressReasonsHindi: List<String> = listOf(
        "🚨 सड़क पर वाहन ब्रेकडाउन / दुर्घटना सहायता — तुरंत लोकेशन पर पधारें",
        "🏥 अचानक स्वास्थ्य आपातकाल / अस्पताल पहुँचाने हेतु तुरंत मदद चाहिए",
        "🛡️ रात्रि यात्रा सुरक्षा सहायता — परिवार साथ है, नजदीकी समाज बंधु जुड़ें",
        "🩸 आपातकालीन रक्त व मेडिकल किट सहायता — लाइव लोकेशन पर संपर्क करें"
    )

    val initialNearbyHelpers: List<NearbyEmergencyHelper> = listOf(
        NearbyEmergencyHelper(
            id = "hlp_01",
            helperNameHindi = "कुंवर विक्रम सिंह ओड",
            gotraHindi = "राठौड़ (सूर्यवंश)",
            designationHindi = "प्रदेश युवा समन्वयक एवं आपातकालीन रक्षक",
            bloodGroupLabel = "O+",
            distanceMeters = 650,
            distanceLabelHindi = "आपसे 650 मीटर दूर",
            etaMinutes = 2,
            vehicleTypeHindi = "🚗 कार द्वारा (NH-27 सर्विस रोड)",
            isDrivingCar = true,
            currentLandmarkHindi = "त्रिवेणी नगर चौराहा, गोपालपुरा रोड",
            contactPhone = "+919825011223",
            avatarStyleId = 1,
            helperLocation = EmergencyLatLng(
                latitude = 26.8812,
                longitude = 75.7912,
                landmarkHindi = "त्रिवेणी नगर चौराहा, गोपालपुरा रोड"
            ),
            routeWaypointsToUser = listOf(
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8812, 75.7912, "त्रिवेणी नगर चौराहा (प्रारंभ)"),
                    distanceFromStartMeters = 0,
                    instructionHindi = "त्रिवेणी नगर चौराहे से उत्तर-पूर्व दिशा में NH-27 सर्विस रोड पर बढ़ें",
                    roadNameHindi = "त्रिवेणी नगर मुख्य मार्ग"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8824, 75.7921, "ऋद्धि-सिद्धि कॉरिडोर"),
                    distanceFromStartMeters = 140,
                    instructionHindi = "180 मीटर सीधे चलें — ऋद्धि-सिद्धि चौराहे से दाएं मुड़ें",
                    roadNameHindi = "गोपालपुरा बाईपास लिंक रोड"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8835, 75.7936, "सूर्य नगर मोड़"),
                    distanceFromStartMeters = 300,
                    instructionHindi = "सूर्य नगर सेक्टर-3 मोड़ से बाएं सर्विस लेन पकड़ें (350 मीटर शेष)",
                    roadNameHindi = "NH-27 गोपालपुरा बाईपास"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8848, 75.7945, "महेश नगर अंडरपास"),
                    distanceFromStartMeters = 450,
                    instructionHindi = "महेश नगर 80 फीट रोड क्रॉसिंग से सीधे आगे बढ़ें (200 मीटर शेष)",
                    roadNameHindi = "गोपालपुरा फ्लाईओवर सर्विस रोड"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8858, 75.7956, "माता जसमा भवन मार्ग"),
                    distanceFromStartMeters = 560,
                    instructionHindi = "90 मीटर आगे दाएं मुड़ें — पीड़ित सदस्य की लाइव लोकेशन सामने है",
                    roadNameHindi = "श्री माता जसमा सामुदायिक केंद्र मार्ग"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8865, 75.7964, "गोपालपुरा बाईपास चौराहा (पीड़ित सदस्य)"),
                    distanceFromStartMeters = 650,
                    instructionHindi = "पहुँच गए! आप पीड़ित समाज बंधु की सटीक लोकेशन पर हैं",
                    roadNameHindi = "गोपालपुरा बाईपास चौराहा, जयपुर"
                )
            )
        ),
        NearbyEmergencyHelper(
            id = "hlp_02",
            helperNameHindi = "ठाकुर रणवीर सिंह ओड (सेवानिवृत्त DSP)",
            gotraHindi = "चौहान (सूर्यवंश)",
            designationHindi = "पुलिस प्रशासन एवं सुरक्षा सलाहकार",
            bloodGroupLabel = "B+",
            distanceMeters = 480,
            distanceLabelHindi = "आपसे 480 मीटर दूर",
            etaMinutes = 2,
            vehicleTypeHindi = "🚙 SUV पेट्रोलिंग (टोंक रोड लिंक)",
            isDrivingCar = true,
            currentLandmarkHindi = "टोंक रोड फ्लाईओवर, जयपुर",
            contactPhone = "+919829077551",
            avatarStyleId = 2,
            helperLocation = EmergencyLatLng(
                latitude = 26.8830,
                longitude = 75.7995,
                landmarkHindi = "टोंक रोड फ्लाईओवर, जयपुर"
            ),
            routeWaypointsToUser = listOf(
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8830, 75.7995, "टोंक रोड फ्लाईओवर (प्रारंभ)"),
                    distanceFromStartMeters = 0,
                    instructionHindi = "टोंक रोड फ्लाईओवर से पश्चिम दिशा में गोपालपुरा मार्ग पर मुड़ें",
                    roadNameHindi = "टोंक रोड मुख्य कॉरिडोर"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8842, 75.7984, "बसंत बहार चौराहा"),
                    distanceFromStartMeters = 160,
                    instructionHindi = "बसंत बहार कॉलोनी मोड़ से सीधे 200 मीटर आगे बढ़ें",
                    roadNameHindi = "गोपालपुरा मुख्य मार्ग"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8855, 75.7973, "गांधी नगर मोड़"),
                    distanceFromStartMeters = 330,
                    instructionHindi = "150 मीटर आगे बाएं मुड़ें — पीड़ित सदस्य का लाल पिन सामने है",
                    roadNameHindi = "गोपालपुरा बाईपास चौराहा"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8865, 75.7964, "गोपालपुरा बाईपास चौराहा (पीड़ित सदस्य)"),
                    distanceFromStartMeters = 480,
                    instructionHindi = "पहुँच गए! आप पीड़ित समाज बंधु की सटीक लोकेशन पर हैं",
                    roadNameHindi = "गोपालपुरा बाईपास चौराहा, जयपुर"
                )
            )
        ),
        NearbyEmergencyHelper(
            id = "hlp_03",
            helperNameHindi = "इं. महेंद्र सिंह ओड",
            gotraHindi = "भाटी (सूर्यवंश)",
            designationHindi = "जिला समन्वयक एवं युवा रक्तदाता प्रमुख",
            bloodGroupLabel = "A+",
            distanceMeters = 890,
            distanceLabelHindi = "आपसे 890 मीटर दूर",
            etaMinutes = 3,
            vehicleTypeHindi = "🏍️ टू-व्हीलर त्वरित रिस्पॉन्स",
            isDrivingCar = false,
            currentLandmarkHindi = "मानसरोवर मेट्रो स्टेशन गेट-2",
            contactPhone = "+919414055678",
            avatarStyleId = 3,
            helperLocation = EmergencyLatLng(
                latitude = 26.8798,
                longitude = 75.7895,
                landmarkHindi = "मानसरोवर मेट्रो स्टेशन गेट-2"
            ),
            routeWaypointsToUser = listOf(
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8798, 75.7895, "मानसरोवर मेट्रो स्टेशन (प्रारंभ)"),
                    distanceFromStartMeters = 0,
                    instructionHindi = "मानसरोवर मेट्रो स्टेशन से न्यू सांगानेर रोड होते हुए आगे बढ़ें",
                    roadNameHindi = "न्यू सांगानेर रोड"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8820, 75.7918, "गुर्जर की थड़ी लिंक"),
                    distanceFromStartMeters = 310,
                    instructionHindi = "त्रिवेणी फ्लाईओवर पार कर सीधे गोपालपुरा बाईपास पर रहें",
                    roadNameHindi = "त्रिवेणी फ्लाईओवर मार्ग"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8845, 75.7942, "महेश नगर मोड़"),
                    distanceFromStartMeters = 620,
                    instructionHindi = "270 मीटर आगे सर्विस लेन में प्रवेश करें",
                    roadNameHindi = "गोपालपुरा बाईपास सर्विस लेन"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8865, 75.7964, "गोपालपुरा बाईपास चौराहा (पीड़ित सदस्य)"),
                    distanceFromStartMeters = 890,
                    instructionHindi = "पहुँच गए! आप पीड़ित समाज बंधु की सटीक लोकेशन पर हैं",
                    roadNameHindi = "गोपालपुरा बाईपास चौराहा, जयपुर"
                )
            )
        ),
        NearbyEmergencyHelper(
            id = "hlp_04",
            helperNameHindi = "डॉ. पूनम राठौड़ (ओड) (MD)",
            gotraHindi = "सोलंकी (सूर्यवंश)",
            designationHindi = "आपातकालीन चिकित्सा एवं फर्स्ट-एड रिस्पॉन्स",
            bloodGroupLabel = "O-",
            distanceMeters = 1150,
            distanceLabelHindi = "आपसे 1.15 किमी दूर",
            etaMinutes = 4,
            vehicleTypeHindi = "🚑 मेडिकल फर्स्ट-एड वाहन",
            isDrivingCar = true,
            currentLandmarkHindi = "दुर्गापुरा रेलवे स्टेशन मार्ग",
            contactPhone = "+919825299104",
            avatarStyleId = 1,
            helperLocation = EmergencyLatLng(
                latitude = 26.8775,
                longitude = 75.7998,
                landmarkHindi = "दुर्गापुरा रेलवे स्टेशन मार्ग"
            ),
            routeWaypointsToUser = listOf(
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8775, 75.7998, "दुर्गापुरा मार्ग (प्रारंभ)"),
                    distanceFromStartMeters = 0,
                    instructionHindi = "दुर्गापुरा एलिवेटेड रोड से उत्तर दिशा में गोपालपुरा चौराहे की ओर बढ़ें",
                    roadNameHindi = "दुर्गापुरा-टोंक रोड"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8808, 75.7985, "महारानी फार्म ब्रिज"),
                    distanceFromStartMeters = 420,
                    instructionHindi = "महारानी फार्म पुलिया पार कर बाएं गोपालपुरा रिंग में मुड़ें",
                    roadNameHindi = "गोपालपुरा रिंग कॉरिडोर"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8840, 75.7972, "त्रिवेणी नगर पुलिया"),
                    distanceFromStartMeters = 810,
                    instructionHindi = "340 मीटर सीधे चलें — पीड़ित सदस्य की लाइव लोकेशन सामने है",
                    roadNameHindi = "गोपालपुरा बाईपास मुख्य मार्ग"
                ),
                EmergencyRouteWaypoint(
                    point = EmergencyLatLng(26.8865, 75.7964, "गोपालपुरा बाईपास चौराहा (पीड़ित सदस्य)"),
                    distanceFromStartMeters = 1150,
                    instructionHindi = "पहुँच गए! आप पीड़ित समाज बंधु की सटीक लोकेशन पर हैं",
                    roadNameHindi = "गोपालपुरा बाईपास चौराहा, जयपुर"
                )
            )
        )
    )
}





