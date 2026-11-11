package com.example.model

enum class LineageEraPart(
    val partNumber: Int,
    val titleHindi: String,
    val subtitleHindi: String,
    val rangeLabel: String
) {
    PART_1(
        partNumber = 1,
        titleHindi = "भाग १: आदि सूर्यवंश एवं इक्ष्वाकु काल",
        subtitleHindi = "ब्रह्मा जी एवं भगवान सूर्य देव से सत्यवादी राजा हरिश्चंद्र तक",
        rangeLabel = "पीढ़ी १ से ३७"
    ),
    PART_2(
        partNumber = 2,
        titleHindi = "भाग २: चक्रवर्ती सगर एवं भगीरथ काल",
        subtitleHindi = "राजा रोहित से गंगा अवतरणकर्ता महाराजा भगीरथ तक",
        rangeLabel = "पीढ़ी ३८ से ४९"
    ),
    PART_3(
        partNumber = 3,
        titleHindi = "भाग ३: रघुवंश उत्कर्ष एवं श्री राम काल",
        subtitleHindi = "राजा श्रुत एवं सम्राट रघु से मर्यादा पुरुषोत्तम प्रभु श्री राम तक",
        rangeLabel = "पीढ़ी ५० से ७१"
    ),
    PART_4(
        partNumber = 4,
        titleHindi = "भाग ४: उत्तर रघुवंश एवं महाभारत काल",
        subtitleHindi = "महाराज कुश से महाभारत वीर वृहदबल एवं अंतिम सूर्यवंशी राजा सुमित्र तक",
        rangeLabel = "पीढ़ी ७२ से १०३"
    )
}

data class SuryavanshKingNode(
    val generationNumber: Int,
    val nameHindi: String,
    val fatherNameHindi: String,
    val sonNameHindi: String,
    val eraPart: LineageEraPart,
    val specialNoteHindi: String? = null,
    val searchKeywords: String = ""
)

object SuryavanshLineageRepository {

    private data class RawGenerationEntry(
        val gen: Int,
        val name: String,
        val note: String? = null,
        val englishHint: String = "",
        val customFatherOverride: String? = null,
        val customSonOverride: String? = null
    )

    private val rawEntries: List<RawGenerationEntry> = listOf(
        // ====================================================================
        // PART 1: Generations 1 to 37 (ब्रह्मा जी से सत्यवादी राजा हरिश्चंद्र तक)
        // ====================================================================
        RawGenerationEntry(1, "ब्रह्मा जी", "सृष्टि के आदि रचयिता एवं वंश के मूल स्रोत", "brahma ji", customFatherOverride = "स्वयंभू (आदि सृष्टिकर्ता)", customSonOverride = "मरीचि"),
        RawGenerationEntry(2, "मरीचि", "सप्तर्षियों में प्रमुख महर्षि", "marichi"),
        RawGenerationEntry(3, "कश्यप", "महर्षि कश्यप — देवताओं एवं सूर्य के पिता", "kashyap"),
        RawGenerationEntry(4, "विवस्वान सूर्य देव", "सूर्यवंश के आदि आराध्य एवं प्रवर्तक", "vivaswan surya dev sun", customFatherOverride = "कश्यप", customSonOverride = "वैवस्वत मनु"),
        RawGenerationEntry(5, "वैवस्वत मनु", "मानव जाति के आदि सम्राट • अयोध्या संस्थापक", "vaivaswat manu", customFatherOverride = "सूर्य देव", customSonOverride = "इक्ष्वाकु"),
        RawGenerationEntry(6, "इक्ष्वाकु", "सूर्यवंश में 'इक्ष्वाकु वंश' के प्रथम चक्रवर्ती सम्राट", "ikshvaku", customFatherOverride = "वैवस्वत मनु", customSonOverride = "विकुक्षि"),
        RawGenerationEntry(7, "विकुक्षि", "शशाद नाम से प्रसिद्ध प्रतापी सूर्यवंशी राजा", "vikukshi shashada"),
        RawGenerationEntry(8, "ककुत्स्थ", "देवासुर संग्राम के विजेता (इन्हें पुरंजय भी कहा गया)", "kakutstha puranjaya"),
        RawGenerationEntry(9, "अनेना", "धर्मात्मा सूर्यवंशी नरेश", "anena"),
        RawGenerationEntry(10, "पृथु", "प्रजापालक एवं भूमि-सुधारक सम्राट", "prithu"),
        RawGenerationEntry(11, "विष्टराश्व", "अयोध्या के पराक्रमी शासक", "vishtarashwa"),
        RawGenerationEntry(12, "आर्द्र", "चक्रवर्ती सूर्यवंशी राजा", "ardra"),
        RawGenerationEntry(13, "युवनाश्व (प्रथम)", "प्राचीन इक्ष्वाकु वंशीय नरेश", "yuvanashwa first"),
        RawGenerationEntry(14, "श्रावस्त", "इन्होंने प्रसिद्ध 'श्रावस्ती' नगरी की स्थापना की", "shravasta shravasti"),
        RawGenerationEntry(15, "बृहदश्व", "तपस्वी एवं वीर सूर्यवंशी सम्राट", "brihadashwa"),
        RawGenerationEntry(16, "कुवलाश्व", "'धुंधुमार' की उपाधि से विभूषित महापराक्रमी राजा", "kuvalashwa dhundhumar"),
        RawGenerationEntry(17, "दृढ़ाश्व", "कुवलाश्व के ज्येष्ठ उत्तराधिकारी", "dridhashwa"),
        RawGenerationEntry(18, "प्रमोद", "सूर्यवंश की अखंड परंपरा के वाहक", "pramoda"),
        RawGenerationEntry(19, "हर्यश्व (प्रथम)", "न्यायप्रिय अयोध्या नरेश", "haryashwa first"),
        RawGenerationEntry(20, "निकुम्भ", "क्षत्रिय धर्म के महान रक्षक", "nikumbha"),
        RawGenerationEntry(21, "संहताश्व", "शस्त्र और शास्त्र दोनों में पारंगत", "samhatashwa"),
        RawGenerationEntry(22, "कृशाश्व", "अस्त्र-शस्त्र विद्या के ज्ञाता", "krishashwa"),
        RawGenerationEntry(23, "प्रसेनजित", "सुशासन एवं लोककल्याणकारी राजा", "prasenajit"),
        RawGenerationEntry(24, "युवनाश्व (द्वितीय)", "चक्रवर्ती मानधाता के पिता", "yuvanashwa second"),
        RawGenerationEntry(25, "मानधाता", "तीनों लोकों में प्रसिद्ध चक्रवर्ती सम्राट", "mandhata"),
        RawGenerationEntry(26, "पुरुकुत्स", "नर्मदा तट तक साम्राज्य विस्तार करने वाले राजा", "purukutsa"),
        RawGenerationEntry(27, "त्रसदस्यु", "जिनके नाम मात्र से अधर्मी भयभीत होते थे", "trasadasyu"),
        RawGenerationEntry(28, "सम्भूत", "सूर्यवंशी परंपरा के तेजस्वी शासक", "sambhuta"),
        RawGenerationEntry(29, "अनरण्य", "प्रजा की रक्षा हेतु सदैव तत्पर वीर नरेश", "anaranya"),
        RawGenerationEntry(30, "पृषदश्व", "सूर्यवंश के धर्मनिष्ठ सम्राट", "prishadashwa"),
        RawGenerationEntry(31, "हर्यश्व (द्वितीय)", "प्रतापी इक्ष्वाकु वंशीय शासक", "haryashwa second"),
        RawGenerationEntry(32, "हस्त", "हस्तकौशल एवं स्थापत्य के संरक्षक", "hasta"),
        RawGenerationEntry(33, "सुमनस", "विद्वानों और शिल्पियों के आश्रयदाता", "sumanas"),
        RawGenerationEntry(34, "त्रिधन्वा", "महान धनुर्धर एवं धर्मरक्षक", "tridhanva"),
        RawGenerationEntry(35, "त्र्यारुण", "सत्य और न्याय के कठोर पालक", "tryaruna"),
        RawGenerationEntry(36, "सत्यव्रत त्रिशंकु", "महर्षि विश्वामित्र के तपोबल से सदेह स्वर्ग गमन हेतु प्रसिद्ध", "satyavrata trishanku"),
        RawGenerationEntry(37, "हरिश्चंद्र", "सत्यवादी राजा — सत्य और वचन की रक्षा के अमर प्रतीक", "harishchandra satyavadi"),

        // ====================================================================
        // PART 2: Generations 38 to 49 (रोहित से गंगा अवतरणकर्ता भगीरथ तक)
        // ====================================================================
        RawGenerationEntry(38, "रोहित", "इन्होंने 'रोहतासगढ़' दुर्ग की स्थापना की", "rohita rohtas"),
        RawGenerationEntry(39, "हरित", "सूर्यवंश के तेजस्वी उत्तराधिकारी", "harita"),
        RawGenerationEntry(40, "चंचु", "पराक्रमी इक्ष्वाकु वंशीय राजा", "chanchu"),
        RawGenerationEntry(41, "विजय", "दिग्विजयी क्षत्रिय सम्राट", "vijaya"),
        RawGenerationEntry(42, "रुरुक", "प्रजावत्सल अयोध्या नरेश", "ruruka"),
        RawGenerationEntry(43, "वृक", "सूर्यवंश की गौरव परंपरा के रक्षक", "vrika"),
        RawGenerationEntry(44, "बाहु", "महाराजा सगर के पिता", "bahu"),
        RawGenerationEntry(45, "सगर", "चक्रवर्ती सम्राट सगर — इनके ६०,००० पुत्रों ने सागर खनन किया", "sagara चक्रवर्ती"),
        RawGenerationEntry(46, "असमंजस", "सम्राट सगर के ज्येष्ठ पुत्र", "asamanjas"),
        RawGenerationEntry(47, "अंशुमान", "अश्वमेध यज्ञ पूर्ण करने वाले प्रतापी राजा", "anshuman"),
        RawGenerationEntry(48, "दिलीप (प्रथम)", "गंगा अवतरण हेतु तपस्या करने वाले धर्मनिष्ठ शासक", "dilip first"),
        RawGenerationEntry(49, "भगीरथ", "गंगा अवतरणकर्ता — कठोर तप और जल-अभियांत्रिकी से धरती पर माँ गंगा लेकर आए (ओड राजपूत समाज के आराध्य पूर्वज)", "bhagirath ganga", customSonOverride = "श्रुत"),

        // ====================================================================
        // PART 3: Generations 50 to 71 (श्रुत से प्रभु श्री राम तक)
        // ====================================================================
        RawGenerationEntry(50, "श्रुत", "महाराजा भगीरथ के सुयोग्य पुत्र एवं उत्तराधिकारी", "shruta"),
        RawGenerationEntry(51, "नाभाग", "सत्यनिष्ठ एवं दानी सूर्यवंशी सम्राट", "nabhaga"),
        RawGenerationEntry(52, "अम्बरीष", "महान भगवद्भक्त एवं चक्रवर्ती राजा", "ambarisha"),
        RawGenerationEntry(53, "विरूप", "सूर्यवंश के पराक्रमी शासक", "virupa"),
        RawGenerationEntry(54, "पृषदश्व (द्वितीय)", "तेजस्वी क्षत्रिय नरेश", "prishadashwa second"),
        RawGenerationEntry(55, "रथीतरी", "रथ-युद्ध कला में निपुण सम्राट", "rathitari"),
        RawGenerationEntry(56, "सिंधुद्वीप", "जल-दुर्ग एवं समुद्री सीमाओं के रक्षक", "sindhudwipa"),
        RawGenerationEntry(57, "अयुतायु", "दीर्घायु एवं धर्मपरायण शासक", "ayutayu"),
        RawGenerationEntry(58, "ऋतुपर्ण", "अक्षविद्या एवं गणित में पारंगत अयोध्या नरेश", "rituparna"),
        RawGenerationEntry(59, "सर्वकाम", "प्रजा की समस्त कामनाएँ पूर्ण करने वाले राजा", "sarvakama"),
        RawGenerationEntry(60, "सुदास", "वैदिक काल के प्रसिद्ध पराक्रमी सम्राट", "sudas"),
        RawGenerationEntry(61, "मित्रसह", "सौदास (कल्माषपाद) नाम से भी विख्यात राजा", "mitrasaha"),
        RawGenerationEntry(62, "अश्मक", "दक्षिण पथ में अश्मक राज्य बसाने वाले वीर", "ashmaka"),
        RawGenerationEntry(63, "मूलक", "'नारीकवच' नाम से प्रसिद्ध सूर्यवंशी वंशधर", "mulaka"),
        RawGenerationEntry(64, "शतरथ", "सैकड़ों रथों की अजेय सेना के स्वामी", "shataratha"),
        RawGenerationEntry(65, "वृद्धशर्मा", "अनुभवी एवं नीतिज्ञ सम्राट", "vriddhasharma"),
        RawGenerationEntry(66, "विश्वसह", "संपूर्ण विश्व में यशस्वी सूर्यवंशी राजा", "vishwasaha"),
        RawGenerationEntry(67, "दिलीप (द्वितीय)", "खट्वांग नाम से प्रसिद्ध • कामधेनु नंदिनी की सेवा करने वाले सम्राट", "dilip second khatvanga"),
        RawGenerationEntry(68, "रघु", "दिग्विजयी चक्रवर्ती सम्राट — इन्हीं के प्रतापी नाम से वंश का नाम 'रघुवंश' पड़ा", "raghu raghuvansh"),
        RawGenerationEntry(69, "अज", "महाराजा रघु के पुत्र एवं इंदुमती के पति", "aja"),
        RawGenerationEntry(70, "दशरथ", "चक्रवर्ती अयोध्या सम्राट — प्रभु श्री राम, लक्ष्मण, भरत व शत्रुघ्न के पिता", "dasharatha"),
        RawGenerationEntry(71, "प्रभु श्री राम", "रघुवंश शिरोमणि • मर्यादा पुरुषोत्तम भगवान श्री रामचंद्र जी", "prabhu shri ram rama", customSonOverride = "लव-कुश (कुश से वंश आगे बढ़ा)"),

        // ====================================================================
        // PART 4: Generations 72 to 103 (कुश से अंतिम सूर्यवंशी राजा सुमित्र तक)
        // ====================================================================
        RawGenerationEntry(72, "कुश", "प्रभु श्री राम के ज्येष्ठ उत्तराधिकारी • कुशावती एवं अयोध्या सम्राट", "kusha lav kush", customFatherOverride = "प्रभु श्री राम"),
        RawGenerationEntry(73, "अतिथि", "महाराज कुश एवं नागकन्या कुमुद्वती के प्रतापी पुत्र", "atithi"),
        RawGenerationEntry(74, "निषध", "सूर्यवंश-रघुवंश के तेजस्वी सम्राट", "nishadha niषध"),
        RawGenerationEntry(75, "नल", "रघुवंशी राजा नल (अयोध्या शाखा)", "nala"),
        RawGenerationEntry(76, "नभ", "धर्मनिष्ठ कोसल नरेश", "nabha"),
        RawGenerationEntry(77, "पुण्डरीक", "श्वेत कमल के समान निष्कलंक यश वाले सम्राट", "pundarika"),
        RawGenerationEntry(78, "क्षेमधन्वा", "प्रजा को अभय और क्षेम प्रदान करने वाले धनुर्धर", "kshemadhanva"),
        RawGenerationEntry(79, "देवानीक", "देव-तुल्य सेना के सेनानायक सम्राट", "devanika"),
        RawGenerationEntry(80, "अहीनगु", "संपूर्ण पृथ्वी पर शासन करने वाले रघुवंशी राजा", "ahinagu"),
        RawGenerationEntry(81, "पारियात्र", "पारियात्र पर्वत श्रृंखला तक विजय प्राप्त करने वाले नरेश", "pariyatra"),
        RawGenerationEntry(82, "दल", "शिल / दल नाम से प्रसिद्ध सूर्यवंशी शासक", "dala"),
        RawGenerationEntry(83, "छल", "बल / छल नाम से विख्यात अयोध्या नरेश", "chhala"),
        RawGenerationEntry(84, "उक्थ", "वैदिक यज्ञों के महान संरक्षक", "uktha"),
        RawGenerationEntry(85, "वज्रनाभ", "भगवान श्री कृष्ण के प्रपौत्र वज्रनाभ के समकालीन मित्र सम्राट", "vajranabha"),
        RawGenerationEntry(86, "शंखण", "शंखध्वनि से रणभूमि गुंजाने वाले वीर", "shankhana"),
        RawGenerationEntry(87, "व्युषिताश्व", "अश्वमेध यज्ञकर्ता प्रतापी सूर्यवंशी राजा", "vyushitashwa"),
        RawGenerationEntry(88, "विश्वसह (द्वितीय)", "उत्तर रघुवंश के न्यायप्रिय सम्राट", "vishwasaha second"),
        RawGenerationEntry(89, "हिरण्यनाभ", "योगविद्या के आचार्य एवं याज्ञवल्क्य से संबंधित कोसल राजर्षि", "hiranyanabha"),
        RawGenerationEntry(90, "पुष्य", "पुष्य नक्षत्र के समान तेजस्वी शासक", "pushya"),
        RawGenerationEntry(91, "ध्रुवसंधि", "अटल संधि और वचन के धनी अयोध्या सम्राट", "dhruvasandhi"),
        RawGenerationEntry(92, "सुदर्शन", "अत्यंत रूपवान एवं प्रजाप्रिय नरेश", "sudarshana"),
        RawGenerationEntry(93, "अग्निवर्ण", "रघुवंश महाकाव्य में वर्णित अयोध्या शासक", "agnivarna"),
        RawGenerationEntry(94, "शीघ्र", "त्वरित न्याय और सैन्य संचालन में निपुण", "shighra"),
        RawGenerationEntry(95, "मरु", "योगबल से कल्पांत तक जीवित रहने वाले प्रसिद्ध सूर्यवंशी राजर्षि", "maru"),
        RawGenerationEntry(96, "प्रसुश्रुत", "सूर्यवंश की परंपरा को आगे बढ़ाने वाले नरेश", "prasushruta"),
        RawGenerationEntry(97, "सुसंधि", "कुशल कूटनीतिज्ञ एवं कोसल सम्राट", "susandhi"),
        RawGenerationEntry(98, "अमर्ष", "शत्रुओं का दमन करने वाले वीर शासक", "amarsha"),
        RawGenerationEntry(99, "महस्वान", "महान तेज और ऐश्वर्य से संपन्न राजा", "mahaswan"),
        RawGenerationEntry(100, "विश्रुतवान", "द्वापर के अंतिम चरण के प्रसिद्ध सूर्यवंशी सम्राट", "vishrutavan"),
        RawGenerationEntry(101, "वृहदबल", "महाभारत युद्ध में वीरगति प्राप्त करने वाले कोसल के महान सूर्यवंशी सम्राट", "brihadbala mahabharata"),
        RawGenerationEntry(102, "वृहतक्षय", "महाभारत युद्ध के पश्चात अयोध्या की गद्दी संभालने वाले नरेश", "brihatkshaya"),
        RawGenerationEntry(103, "सुमित्र", "अंतिम प्राचीन सूर्यवंशी सम्राट (इनके पश्चात सूर्यवंश की विभिन्न राजपूत शाखाएँ देश भर में विस्तारित हुईं)", "sumitra last suryavanshi king", customSonOverride = "विभिन्न सूर्यवंशी एवं ओड राजपूत शाखाएँ")
    )

    val all103Generations: List<SuryavanshKingNode> by lazy {
        rawEntries.mapIndexed { index, current ->
            val prevName = if (index > 0) rawEntries[index - 1].name else "स्वयंभू (आदि सृष्टिकर्ता)"
            val nextName = if (index < rawEntries.lastIndex) rawEntries[index + 1].name else "सूर्यवंशी राजपूत शाखाएँ"

            val father = current.customFatherOverride ?: prevName
            val son = current.customSonOverride ?: nextName

            val eraPart = when (current.gen) {
                in 1..37 -> LineageEraPart.PART_1
                in 38..49 -> LineageEraPart.PART_2
                in 50..71 -> LineageEraPart.PART_3
                else -> LineageEraPart.PART_4
            }

            SuryavanshKingNode(
                generationNumber = current.gen,
                nameHindi = current.name,
                fatherNameHindi = father,
                sonNameHindi = son,
                eraPart = eraPart,
                specialNoteHindi = current.note,
                searchKeywords = "${current.gen} ${current.name} $father $son ${current.englishHint} ${current.note.orEmpty()}".lowercase()
            )
        }
    }
}
