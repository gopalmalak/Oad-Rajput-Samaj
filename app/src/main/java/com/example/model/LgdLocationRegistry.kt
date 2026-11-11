package com.example.model

/**
 * India LGD (Local Government Directory) Style Hierarchical Location Registry.
 * Supports:
 * - Rural Hierarchy: State -> District -> Block / Tehsil (Panchayat Samiti) -> Village (Gram Panchayat)
 * - Urban Hierarchy: State -> District -> City / Town (ULB / Nagarpalika) -> Ward / Locality
 * - Dynamic registration of user-typed custom States, Districts, Blocks, Cities, Villages, and Wards.
 */
object LgdLocationRegistry {

    const val ADD_MANUALLY_OPTION = "➕ अन्य (खुद टाइप करें) / Add Manually"

    data class DistrictLgdData(
        val ruralBlocksToVillages: Map<String, List<String>>,
        val urbanCitiesToWards: Map<String, List<String>>
    )

    private val defaultUrbanWards = listOf(
        "वार्ड 1 - नगर पालिका मध्य क्षेत्र (Ward 1)",
        "वार्ड 5 - सिविल लाइन्स / कलेक्ट्रेट क्षेत्र (Ward 5)",
        "वार्ड 9 - आदर्श नगर / राजपूत कॉलोनी (Ward 9)",
        "वार्ड 12 - वैशाली नगर / मुख्य बाजार (Ward 12)",
        "वार्ड 18 - गांधीनगर / सेक्टर क्षेत्र (Ward 18)",
        "वार्ड 24 - नया विस्तार क्षेत्र / बाईपास (Ward 24)"
    )

    private fun buildDistrict(
        blocks: Map<String, List<String>>,
        cities: List<String>
    ): DistrictLgdData {
        return DistrictLgdData(
            ruralBlocksToVillages = blocks,
            urbanCitiesToWards = cities.associateWith { city ->
                listOf(
                    "वार्ड 1 - $city नगर निकाय",
                    "वार्ड 5 - $city मुख्य क्षेत्र",
                    "वार्ड 12 - $city राजपूत मोहल्ला",
                    "वार्ड 18 - $city सिविल लाइन्स",
                    "वार्ड 22 - $city आदर्श कॉलोनी"
                )
            }
        )
    }

    // Comprehensive Pre-populated LGD Hierarchy across key States & Districts
    val stateToDistrictsMap: Map<String, Map<String, DistrictLgdData>> = linkedMapOf(
        // ====================================================================
        // 1. राजस्थान (RAJASTHAN)
        // ====================================================================
        "राजस्थान (Rajasthan)" to linkedMapOf(
            "जयपुर (Jaipur)" to buildDistrict(
                blocks = linkedMapOf(
                    "सांगानेर (Sanganer)" to listOf("मुहाना (Muhana)", "भांकरोटा (Bhankrota)", "गोनेर (Goner)", "नेवटा (Nevta)", "बीलवा (Beelwa)", "महापुरा (Mahapura)"),
                    "आमेर (Amber)" to listOf("अचरोल (Achrol)", "कूकस (Kukas)", "जालसू (Jalsu)", "चंदवाजी (Chandwaji)", "रामपुरा (Rampura)"),
                    "झोटवाड़ा (Jhotwara)" to listOf("कालवाड़ (Kalwar)", "हाथोज (Hathoj)", "माचवा (Machwa)", "पचार (Pachar)"),
                    "बस्सी (Bassi)" to listOf("कानोता (Kanota)", "तूंगा (Tunga)", "बांसखो (Banskho)"),
                    "चौमू (Chomu)" to listOf("गोविंदगढ़ (Govindgarh)", "सामोद (Samod)", "कालाडेरा (Kaladera)"),
                    "कोटपूतली (Kotputli)" to listOf("पावटा (Paota)", "विराटनगर (Viratnagar)", "भाबरू (Bhabru)")
                ),
                cities = listOf("जयपुर नगर निगम ग्रेटर (Jaipur Greater)", "जयपुर हेरिटेज (Jaipur Heritage)", "चौमू नगरपालिका (Chomu)", "बगरू नगरपालिका (Bagru)", "चाकसू नगरपालिका (Chaksu)")
            ),
            "जोधपुर (Jodhpur)" to buildDistrict(
                blocks = linkedMapOf(
                    "मंडोर (Mandore)" to listOf("दईजर (Daijar)", "केरू (Keru)", "बंबोर (Bambor)", "नारवा (Narwa)"),
                    "ओसियां (Osian)" to listOf("तिंवरी (Tiwari)", "मथानिया (Mathania)", "भेड (Bhed)", "चेराई (Cherai)"),
                    "लूणी (Luni)" to listOf("बोरानाडा (Boranada)", "सालावास (Salawas)", "झंवर (Jhanwar)", "कांकाणी (Kankani)"),
                    "भोपालगढ़ (Bhopalgarh)" to listOf("आसोप (Asop)", "बावड़ी (Bawari)", "रजलानी (Rajlani)"),
                    "फलोदी (Phalodi)" to listOf("लोहावट (Lohawat)", "देचू (Dechu)", "आऊ (Aau)"),
                    "बिलाड़ा (Bilara)" to listOf("पीपाड़ शहर ग्रामीण (Pipar)", "भावी (Bhavi)", "खेरवा (Kherwa)")
                ),
                cities = listOf("जोधपुर नगर निगम उत्तर (Jodhpur North)", "जोधपुर नगर निगम दक्षिण (Jodhpur South)", "फलोदी नगरपालिका (Phalodi)", "बिलाड़ा नगरपालिका (Bilara)", "पीपाड़ सिटी (Pipar City)")
            ),
            "उदयपुर (Udaipur)" to buildDistrict(
                blocks = linkedMapOf(
                    "गिर्वा (Girwa)" to listOf("बड़गांव (Badgaon)", "सीसारमा (Sisarma)", "देबारी (Debari)", "टीडी (Tidi)"),
                    "मावली (Mavli)" to listOf("डबोक (Dabok)", "घासा (Ghasa)", "खेमली (Khemli)"),
                    "वल्लभनगर (Vallabhnagar)" to listOf("भींडर (Bhinder)", "कानोड़ (Kanor)", "मेनार (Menar)"),
                    "गोगुंदा (Gogunda)" to listOf("सायरा (Sayra)", "चाटियाखेड़ी (Chatiyakheri)", "मजावद (Majawad)")
                ),
                cities = listOf("उदयपुर नगर निगम (Udaipur City)", "फतहनगर-सनवाड़ नगरपालिका (Fatehnagar)", "भींडर नगरपालिका (Bhinder)", "कानोड़ नगरपालिका (Kanor)")
            ),
            "अजमेर (Ajmer)" to buildDistrict(
                blocks = linkedMapOf(
                    "अजमेर ग्रामीण (Ajmer Rural)" to listOf("पुष्कर ग्रामीण (Pushkar)", "गनाहेड़ा (Ganahera)", "मांगलियावास (Mangliyawas)"),
                    "किशनगढ़ (Kishangarh)" to listOf("सिलोरा (Silora)", "रूपनगढ़ (Roopangarh)", "अरांई (Arain)"),
                    "ब्यावर (Beawar)" to listOf("जवाजा (Jawaja)", "मसूदा (Masuda)", "विजयनगर ग्रामीण (Vijainagar)")
                ),
                cities = listOf("अजमेर नगर निगम (Ajmer City)", "किशनगढ़ नगर परिषद (Kishangarh)", "ब्यावर नगर परिषद (Beawar)", "पुष्कर नगरपालिका (Pushkar)")
            ),
            "कोटा (Kota)" to buildDistrict(
                blocks = linkedMapOf(
                    "लाडपुरा (Ladpura)" to listOf("कैथून ग्रामीण (Kaithoon)", "मंडाना (Mandana)", "कसार (Kasar)"),
                    "सांगोद (Sangod)" to listOf("कनवास (Kanwas)", "बपावर कलां (Bapawar)", "कुंदनपुर (Kundanpur)"),
                    "रामगंज मंडी (Ramganj Mandi)" to listOf("चेचट (Chechat)", "मोडक (Modak)", "सुकेत (Suket)")
                ),
                cities = listOf("कोटा नगर निगम उत्तर (Kota North)", "कोटा नगर निगम दक्षिण (Kota South)", "रामगंज मंडी नगरपालिका (Ramganj Mandi)", "सांगोद नगरपालिका (Sangod)")
            ),
            "बीकानेर (Bikaner)" to buildDistrict(
                blocks = linkedMapOf(
                    "बीकानेर (Bikaner Block)" to listOf("नापासर (Napasar)", "देशनोक ग्रामीण (Deshnok)", "पलाना (Palana)"),
                    "नोखा (Nokha)" to listOf("जसरासर (Jasrasar)", "कक्कू (Kakku)", "पांचू (Panchu)"),
                    "लूणकरणसर (Lunkaransar)" to listOf("महाजन (Mahajan)", "कालू (Kalu)", "खोखराणा (Khokhrana)")
                ),
                cities = listOf("बीकानेर नगर निगम (Bikaner City)", "नोखा नगरपालिका (Nokha)", "देशनोक नगरपालिका (Deshnok)", "श्रीडूंगरगढ़ (Sri Dungargarh)")
            ),
            "सीकर (Sikar)" to buildDistrict(
                blocks = linkedMapOf(
                    "सीकर ग्रामीण (Sikar Rural)" to listOf("पिपराली (Piprali)", "धोद (Dhod)", "राशिदपुरा (Rashidpura)"),
                    "श्रीमाधोपुर (Sri Madhopur)" to listOf("रींगस ग्रामीण (Reengus)", "अजीतगढ़ (Ajeetgarh)", "मऊ (Mau)"),
                    "फतेहपुर (Fatehpur)" to listOf("रोलसाहबसर (Rolsahabsar)", "बेसवा (Beswa)"),
                    "लक्ष्मणगढ़ (Lachhmangarh)" to listOf("नेछवा (Nechhwa)", "बलारां (Balaran)")
                ),
                cities = listOf("सीकर नगर परिषद (Sikar City)", "फतेहपुर शेखावाटी (Fatehpur)", "रींगस नगरपालिका (Reengus)", "श्रीमाधोपुर नगरपालिका (Sri Madhopur)")
            ),
            "अलवर (Alwar)" to buildDistrict(
                blocks = linkedMapOf(
                    "उमरैण (Umren)" to listOf("मालाखेड़ा (Malakhera)", "बहादरपुर (Bahadarpur)"),
                    "बहरोड़ (Behror)" to listOf("नीमराणा (Neemrana)", "मांढण (Mandhan)"),
                    "तिजारा (Tijara)" to listOf("टपूकड़ा (Tapukara)", "भिवाड़ी ग्रामीण (Bhiwadi)")
                ),
                cities = listOf("अलवर नगर परिषद (Alwar City)", "भिवाड़ी नगर परिषद (Bhiwadi)", "बहरोड़ नगरपालिका (Behror)", "राजगढ़ नगरपालिका (Rajgarh)")
            ),
            "पाली (Pali)" to buildDistrict(
                blocks = linkedMapOf(
                    "पाली (Pali Block)" to listOf("रोहट (Rohat)", "गुंदोज (Gundoj)"),
                    "सुमेरपुर (Sumerpur)" to listOf("तखतगढ़ ग्रामीण (Takhatgarh)", "सांडेराव (Sanderao)"),
                    "सोजत (Sojat)" to listOf("बगड़ी नगर (Bagri Nagar)", "चंडावल (Chandawal)")
                ),
                cities = listOf("पाली नगर परिषद (Pali City)", "सुमेरपुर नगरपालिका (Sumerpur)", "सोजत सिटी (Sojat City)", "फालना नगरपालिका (Falna)")
            ),
            "भीलवाड़ा (Bhilwara)" to buildDistrict(
                blocks = linkedMapOf(
                    "सुवाणा (Suwana)" to listOf("हमीरगढ़ (Hamirgarh)", "पुर (Pur)"),
                    "आसींद (Asind)" to listOf("बदनोर (Badnor)", "शंभुगढ़ (Shambhugarh)"),
                    "मांडलगढ़ (Mandalgarh)" to listOf("बिजौलिया (Bijoliya)", "काछोला (Kachhola)")
                ),
                cities = listOf("भीलवाड़ा नगर परिषद (Bhilwara City)", "शाहपुरा नगरपालिका (Shahpura)", "गंगापुर नगरपालिका (Gangapur)", "आसींद नगरपालिका (Asind)")
            )
        ),

        // ====================================================================
        // 2. गुजरात (GUJARAT)
        // ====================================================================
        "गुजरात (Gujarat)" to linkedMapOf(
            "पाटन (Patan)" to buildDistrict(
                blocks = linkedMapOf(
                    "पाटन तालुका (Patan Taluka)" to listOf("अनावाड़ा (Anavada)", "बालीसाणा (Balisana)", "डेर (Der)", "रुणी (Runi)", "संकरी (Sankhari)", "कुणघेर (Kungher)"),
                    "सिद्धपुर (Sidhpur)" to listOf("काकोशी (Kakoshi)", "कल्याणा (Kalyana)", "मेत्राणा (Metrana)", "बिंदु सरोवर ग्रामीण (Bindu Sarovar)"),
                    "राधनपुर (Radhanpur)" to listOf("गोटका (Gotka)", "कमालपुर (Kamalpur)", "मसाक (Masak)"),
                    "चाणस्मा (Chanasma)" to listOf("कंबोई (Kamboi)", "मोढेरा ग्रामीण (Modhera)", "लणवा (Lanva)"),
                    "हारीज (Harij)" to listOf("दुनवाड़ा (Dunawada)", "रोडा (Roda)", "सरवल (Sarval)")
                ),
                cities = listOf("पाटन नगरपालिका (Patan City)", "सिद्धपुर नगरपालिका (Sidhpur Town)", "राधनपुर नगरपालिका (Radhanpur)", "चाणस्मा नगरपालिका (Chanasma)", "हारीज नगरपालिका (Harij)")
            ),
            "अहमदाबाद (Ahmedabad)" to buildDistrict(
                blocks = linkedMapOf(
                    "सानंद (Sanand)" to listOf("छारोड़ी (Chharodi)", "बोल (Bol)", "गोराज (Goraj)", "तेलाव (Telav)"),
                    "दसक्रोई (Daskroi)" to listOf("कठवाड़ा (Kathwada)", "सिंगरवा (Singarva)", "बारेजा ग्रामीण (Bareja)"),
                    "धोलका (Dholka)" to listOf("कोठ (Koth)", "सरोड़ा (Saroda)", "वौठा (Vautha)"),
                    "विरमगाम (Viramgam)" to listOf("मांडल (Mandal)", "देत्रोज (Detroj)", "हांसलपुर (Hansalpur)")
                ),
                cities = listOf("अहमदाबाद महानगरपालिका (AMC)", "बोपल-घुमा जोन (Bopal)", "साबरमती जोन (Sabarmati)", "सानंद नगरपालिका (Sanand City)", "धोलका नगरपालिका (Dholka)")
            ),
            "मेहसाणा (Mehsana)" to buildDistrict(
                blocks = linkedMapOf(
                    "मेहसाणा तालुका (Mehsana)" to listOf("लांघणज (Langhnaj)", "जगूदन (Jagudan)", "लिनच (Linch)"),
                    "उंझा (Unjha)" to listOf("ऐठोर (Aithor)", "कामली (Kamli)", "उनावा (Unava)"),
                    "विसनगर (Visnagar)" to listOf("भांडू (Bhandu)", "कंसा (Kansa)", "उमटा (Umta)"),
                    "कड़ी (Kadi)" to listOf("नंदसान (Nandasan)", "थोल (Thol)", "मेढ़ा (Medha)")
                ),
                cities = listOf("मेहसाणा नगरपालिका (Mehsana City)", "उंझा नगरपालिका (Unjha)", "विसनगर नगरपालिका (Visnagar)", "कड़ी नगरपालिका (Kadi)")
            ),
            "बनासकांठा (Banaskantha)" to buildDistrict(
                blocks = linkedMapOf(
                    "पालनपुर (Palanpur)" to listOf("चंडीसर (Chandisar)", "गढ (Gadh)", "कानोदर (Kanodar)"),
                    "डीसा (Deesa)" to listOf("भीलड़ी (Bhildi)", "जेरड़ा (Jherda)", "रामसन (Ramsan)"),
                    "दांता (Danta)" to listOf("अंबाजी ग्रामीण (Ambaji)", "हड़द (Hadad)")
                ),
                cities = listOf("पालनपुर नगरपालिका (Palanpur City)", "डीसा नगरपालिका (Deesa City)", "थराद नगरपालिका (Tharad)", "धानेरा नगरपालिका (Dhanera)")
            ),
            "गांधीनगर (Gandhinagar)" to buildDistrict(
                blocks = linkedMapOf(
                    "गांधीनगर तालुका" to listOf("अडालज (Adalaj)", "पेथापुर (Pethapur)", "रांधेजा (Randheja)"),
                    "कलोल (Kalol)" to listOf("छत्राल (Chhatral)", "पानसर (Pansar)", "सईज (Saij)"),
                    "दहेगाम (Dahegam)" to listOf("रखियाल (Rakhiyal)", "बहियल (Bahiyal)")
                ),
                cities = listOf("गांधीनगर महानगरपालिका (GMC)", "कलोल नगरपालिका (Kalol)", "दहेगाम नगरपालिका (Dahegam)", "माणसा नगरपालिका (Mansa)")
            ),
            "सूरत (Surat)" to buildDistrict(
                blocks = linkedMapOf(
                    "चोर्यासी (Choryasi)" to listOf("सचिन ग्रामीण (Sachin)", "हजीरा (Hazira)", "कड़ोदरा (Kadodara)"),
                    "बारडोली (Bardoli)" to listOf("मढ़ी (Madhi)", "सरभोण (Sarbhon)"),
                    "कामरेज (Kamrej)" to listOf("खोलवड़ (Kholvad)", "नवगाम (Navgam)")
                ),
                cities = listOf("सूरत महानगरपालिका (SMC)", "बारडोली नगरपालिका (Bardoli)", "कड़ोदरा नगरपालिका (Kadodara)")
            ),
            "कच्छ (Kutch)" to buildDistrict(
                blocks = linkedMapOf(
                    "भुज तालुका (Bhuj)" to listOf("माधापर (Madhapar)", "मानकुवा (Mankuwa)", "कुकमा (Kukma)"),
                    "अंजार (Anjar)" to listOf("मेघपर (Meghpar)", "वरसामेड़ी (Varsamedi)"),
                    "गांधीधाम ग्रामीण (Gandhidham)" to listOf("अंतरजाल (Antarjal)", "किदाणा (Kidana)")
                ),
                cities = listOf("भुज नगरपालिका (Bhuj City)", "गांधीधाम नगरपालिका (Gandhidham)", "अंजार नगरपालिका (Anjar)", "मांडवी नगरपालिका (Mandvi)")
            )
        ),

        // ====================================================================
        // 3. हरियाणा (HARYANA)
        // ====================================================================
        "हरियाणा (Haryana)" to linkedMapOf(
            "हिसार (Hisar)" to buildDistrict(
                blocks = linkedMapOf(
                    "हिसार प्रथम (Hisar-I)" to listOf("मंगाली (Mangali)", "कैमरी (Kaimri)", "गंगवा (Gangwa)", "रायपुर (Raipur)"),
                    "हांसी (Hansi)" to listOf("सोरखी (Sorkhi)", "उमरा (Umra)", "ढाणी पीरवाली (Dhani)", "भाटला (Bhatla)"),
                    "बरवाला (Barwala)" to listOf("बयाना खेड़ा (Bayana Khera)", "सरसौद (Sarsaud)", "पन्नीवाला (Panniwala)"),
                    "आदमपुर (Adampur)" to listOf("सदलपुर (Sadalpur)", "सीसवाल (Siswal)", "खैरमपुर (Khairampur)")
                ),
                cities = listOf("हिसार नगर निगम (Hisar MC)", "हांसी नगर परिषद (Hansi Town)", "बरवाला नगरपालिका (Barwala)", "नारनौंद नगरपालिका (Narnaund)")
            ),
            "करनाल (Karnal)" to buildDistrict(
                blocks = linkedMapOf(
                    "करनाल ब्लॉक (Karnal)" to listOf("कुंजपुरा (Kunjpura)", "काछवा (Kachhwa)", "नेवल (Newal)"),
                    "घरौंडा (Gharaunda)" to listOf("कोहंड (Kohand)", "बरसत (Barsat)", "चोरा (Chora)"),
                    "नीलोखेड़ी (Nilokheri)" to listOf("तरावड़ी ग्रामीण (Taraori)", "निगदू (Nigdhu)", "रायपुर रोरन (Raipur)"),
                    "असंध (Assandh)" to listOf("जलमाना (Jalmana)", "सालवन (Salwan)", "बल्ला (Balla)")
                ),
                cities = listOf("करनाल नगर निगम (Karnal MC)", "घरौंडा नगरपालिका (Gharaunda)", "तरावड़ी नगरपालिका (Taraori)", "नीलोखेड़ी नगरपालिका (Nilokheri)", "असंध नगरपालिका (Assandh)")
            ),
            "सिरसा (Sirsa)" to buildDistrict(
                blocks = linkedMapOf(
                    "सिरसा ब्लॉक (Sirsa)" to listOf("रानियां ग्रामीण (Rania)", "माधोसिंघाना (Madhosinghana)", "डिंग (Ding)"),
                    "डबवाली (Dabwali)" to listOf("चौटाला (Chautala)", "गोरीवाला (Goriwala)", "अबूबशहर (Abubshahar)"),
                    "ऐलनाबाद (Ellenabad)" to listOf("मल्लेकां (Mallekan)", "तलवाड़ा खुर्द (Talwara)")
                ),
                cities = listOf("सिरसा नगर परिषद (Sirsa City)", "मंडी डबवाली (Mandi Dabwali)", "ऐलनाबाद नगरपालिका (Ellenabad)", "रानियां नगरपालिका (Rania)")
            ),
            "फतेहाबाद (Fatehabad)" to buildDistrict(
                blocks = linkedMapOf(
                    "फतेहाबाद ब्लॉक" to listOf("भट्टू कलां (Bhattu Kalan)", "बड़ोपल (Badopal)", "धांगड़ (Dhangar)"),
                    "टोहाना (Tohana)" to listOf("जाखल (Jakhal)", "समैन (Samain)", "डांगरा (Dangra)"),
                    "रतिया (Ratia)" to listOf("नागपुर (Nagpur)", "भूना (Bhuna)")
                ),
                cities = listOf("फतेहाबाद नगर परिषद (Fatehabad City)", "टोहाना नगर परिषद (Tohana)", "रतिया नगरपालिका (Ratia)", "भूना नगरपालिका (Bhuna)")
            ),
            "कुरुक्षेत्र (Kurukshetra)" to buildDistrict(
                blocks = linkedMapOf(
                    "थानेसर (Thanesar)" to listOf("ज्योतिसर (Jyotisar)", "अमीन (Amin)", "किरमच (Kirmach)"),
                    "पेहोवा (Pehowa)" to listOf("गुमथला गढ़ू (Gumthala)", "भोर सैदां (Bhor Saidan)"),
                    "शाहबाद (Shahbad)" to listOf("यारा (Yara)", "नगला (Nagla)")
                ),
                cities = listOf("थानेसर नगर परिषद (Kurukshetra City)", "पेहोवा नगरपालिका (Pehowa)", "शाहबाद मारकंडा (Shahbad)", "लाडवा नगरपालिका (Ladwa)")
            ),
            "गुरुग्राम (Gurugram)" to buildDistrict(
                blocks = linkedMapOf(
                    "गुरुग्राम ब्लॉक" to listOf("बादशाहपुर ग्रामीण (Badshahpur)", "मानेसर ग्रामीण (Manesar)", "गढ़ी हरसरू (Garhi Harsaru)"),
                    "सोहना (Sohna)" to listOf("भोंडसी (Bhondsi)", "दमदमा (Damdama)"),
                    "पटौदी (Pataudi)" to listOf("हेलीमंडी ग्रामीण (Hailey Mandi)", "भोड़ा कलां (Bhora Kalan)")
                ),
                cities = listOf("गुरुग्राम नगर निगम (MCG)", "मानेसर नगर निगम (MCM)", "सोहना नगर परिषद (Sohna)", "पटौदी नगरपालिका (Pataudi)")
            )
        ),

        // ====================================================================
        // 4. मध्य प्रदेश (MADHYA PRADESH)
        // ====================================================================
        "मध्य प्रदेश (Madhya Pradesh)" to linkedMapOf(
            "उज्जैन (Ujjain)" to buildDistrict(
                blocks = linkedMapOf(
                    "घट्टिया (Ghatiya)" to listOf("पानबिहार (Panbihar)", "कालूहेड़ा (Kaluheda)", "बिछड़ौद (Bichhadod)"),
                    "उज्जैन ग्रामीण (Ujjain Rural)" to listOf("ताजपुर (Tajpur)", "नरवर (Narwar)", "चिंतामण जवासिया (Chintaman)"),
                    "नागदा-खाचरौद (Khachrod)" to listOf("उन्हेल ग्रामीण (Unhel)", "बड़ागांव (Badagaon)"),
                    "महिदपुर (Mahidpur)" to listOf("झारड़ा (Jharda)", "डोंगरखेड़ा (Dongarkheda)")
                ),
                cities = listOf("उज्जैन नगर निगम (Ujjain MC)", "नागदा नगरपालिका (Nagda)", "खाचरौद नगरपालिका (Khachrod)", "महिदपुर नगरपालिका (Mahidpur)")
            ),
            "इंदौर (Indore)" to buildDistrict(
                blocks = linkedMapOf(
                    "इंदौर ग्रामीण (Indore)" to listOf("राऊ ग्रामीण (Rau)", "तेजाजी नगर ग्रामीण (Tejaji Nagar)", "कनाड़िया (Kanadia)"),
                    "महू (Mhow / Dr. Ambedkar Nagar)" to listOf("मानपुर (Manpur)", "सिमरोल (Simrol)", "कोदरिया (Kodariya)"),
                    "सांवेर (Sanwer)" to listOf("क्षिप्रा (Kshipra)", "मांगल्या (Manglia)", "चंद्रावतीगंज (Chandrawatiganj)"),
                    "देपालपुर (Depalpur)" to listOf("बेटमा ग्रामीण (Betma)", "गौतमपुरा (Gautampura)")
                ),
                cities = listOf("इंदौर नगर निगम (IMC)", "महू छावनी परिषद (Mhow Cantt)", "राऊ नगर परिषद (Rau)", "सांवेर नगर परिषद (Sanwer)")
            ),
            "मंदसौर (Mandsaur)" to buildDistrict(
                blocks = linkedMapOf(
                    "मंदसौर ग्रामीण" to listOf("दलौदा (Dalauda)", "मुल्तानपुरा (Multanpura)", "भावगढ़ (Bhavgarh)"),
                    "मल्हारगढ़ (Malhargarh)" to listOf("पिपलिया मंडी (Pipliya Mandi)", "नारायणगढ़ (Narayangarh)"),
                    "गरोठ (Garoth)" to listOf("भानपुरा ग्रामीण (Bhanpura)", "शामगढ़ ग्रामीण (Shamgarh)")
                ),
                cities = listOf("मंदसौर नगरपालिका (Mandsaur City)", "शामगढ़ नगर परिषद (Shamgarh)", "गरोठ नगर परिषद (Garoth)", "भानपुरा नगर परिषद (Bhanpura)")
            ),
            "नीमच (Neemuch)" to buildDistrict(
                blocks = linkedMapOf(
                    "नीमच ग्रामीण" to listOf("जीरन ग्रामीण (Jeeran)", "कनावटी (Kanawati)", "भादवामाता (Bhadwamata)"),
                    "जावद (Jawad)" to listOf("सरवानिया महाराज (Sarwaniya)", "मोरवन (Morwan)", "नयागांव (Nayagaon)"),
                    "मनासा (Manasa)" to listOf("कुकड़ेश्वर (Kukdeshwar)", "रामपुरा ग्रामीण (Rampura)")
                ),
                cities = listOf("नीमच नगरपालिका (Neemuch City)", "जावद नगर परिषद (Jawad)", "मनासा नगर परिषद (Manasa)", "रामपुरा नगर परिषद (Rampura)")
            ),
            "भोपाल (Bhopal)" to buildDistrict(
                blocks = linkedMapOf(
                    "फंदा (Phanda)" to listOf("रातीबड़ (Ratibad)", "भौरी (Bhauri)", "मिसरोद ग्रामीण (Misrod)"),
                    "बैरसिया (Berasia)" to listOf("नजीराबाद (Nazirabad)", "ललरिया (Lalariya)")
                ),
                cities = listOf("भोपाल नगर निगम (BMC)", "बैरसिया नगरपालिका (Berasia)", "कोलार जोन (Kolar)")
            )
        ),

        // ====================================================================
        // 5. उत्तर प्रदेश (UTTAR PRADESH)
        // ====================================================================
        "उत्तर प्रदेश (Uttar Pradesh)" to linkedMapOf(
            "आगरा (Agra)" to buildDistrict(
                blocks = linkedMapOf(
                    "बिचपुरी (Bichpuri)" to listOf("पथौली (Patholi)", "मिढाकुर (Midhakur)"),
                    "फतेहाबाद (Fatehabad)" to listOf("शमसाबाद ग्रामीण (Shamsabad)", "डौकी (Dauki)"),
                    "खेरागढ़ (Kheragarh)" to listOf("सैंया (Saiyan)", "कागारौल (Kagarol)")
                ),
                cities = listOf("आगरा नगर निगम (Agra MC)", "फतेहपुर सीकरी नगरपालिका (Fatehpur Sikri)", "फतेहाबाद नगर पंचायत (Fatehabad)")
            ),
            "मथुरा (Mathura)" to buildDistrict(
                blocks = linkedMapOf(
                    "मथुरा ब्लॉक" to listOf("गोवर्धन ग्रामीण (Govardhan)", "अड़ींग (Ading)", "जैंत (Jaint)"),
                    "छाता (Chhata)" to listOf("कोसी कलां ग्रामीण (Kosi Kalan)", "बरसाना ग्रामीण (Barsana)")
                ),
                cities = listOf("मथुरा-वृंदावन नगर निगम (MVNN)", "कोसी कलां नगरपालिका (Kosi Kalan)", "गोवर्धन नगर पंचायत (Govardhan)")
            ),
            "गौतम बुद्ध नगर / नोएडा (Gautam Buddha Nagar)" to buildDistrict(
                blocks = linkedMapOf(
                    "बिसरख (Bisrakh)" to listOf("चिपियाना बुजुर्ग (Chipiyana)", "रोजा याकूबपुर (Roza)"),
                    "दादरी (Dadri)" to listOf("जारचा (Jarcha)", "चिटहेरा (Chithera)"),
                    "जेवर (Jewar)" to listOf("रबूपुरा ग्रामीण (Rabupura)", "दयानतपुर (Dayanatpur)")
                ),
                cities = listOf("नोएडा प्राधिकरण क्षेत्र (Noida City)", "ग्रेटर नोएडा क्षेत्र (Greater Noida)", "दादरी नगरपालिका (Dadri)", "जेवर नगर पंचायत (Jewar)")
            )
        ),

        // ====================================================================
        // 6. दिल्ली एनसीआर (DELHI NCR)
        // ====================================================================
        "दिल्ली एनसीआर (Delhi NCR)" to linkedMapOf(
            "पश्चिमी एवं दक्षिणी दिल्ली (West & South Delhi)" to buildDistrict(
                blocks = linkedMapOf(
                    "नजफगढ़ ग्रामीण जोन (Najafgarh)" to listOf("मित्राऊं (Mitraon)", "दिचाऊं कलां (Dichaon Kalan)", "झाड़ौदा कलां (Jharoda)"),
                    "महरौली ग्रामीण जोन (Mehrauli)" to listOf("छतरपुर ग्रामीण (Chhatarpur)", "सुल्तानपुर (Sultanpur)", "आया नगर (Aya Nagar)")
                ),
                cities = listOf("दिल्ली नगर निगम - द्वारका जोन (Dwarka)", "दिल्ली नगर निगम - रोहिणी जोन (Rohini)", "दक्षिणी दिल्ली जोन (South Delhi)", "करोल बाग एवं मध्य दिल्ली (Central Delhi)")
            )
        )
    )

    // Runtime user-added custom locations so manually typed entries immediately appear in dropdowns too
    private val customStates = linkedSetOf<String>()
    private val customDistrictsByState = mutableMapOf<String, LinkedHashSet<String>>()
    private val customBlocksByDistrict = mutableMapOf<String, LinkedHashSet<String>>()
    private val customVillagesByBlock = mutableMapOf<String, LinkedHashSet<String>>()
    private val customCitiesByDistrict = mutableMapOf<String, LinkedHashSet<String>>()
    private val customWardsByCity = mutableMapOf<String, LinkedHashSet<String>>()

    fun registerCustomLocation(
        areaType: AreaType,
        state: String,
        district: String,
        tehsilOrCity: String,
        villageOrWard: String
    ) {
        val s = state.trim()
        val d = district.trim()
        val tc = tehsilOrCity.trim()
        val vw = villageOrWard.trim()

        if (s.isNotEmpty() && s !in stateToDistrictsMap) {
            customStates.add(s)
        }
        if (s.isNotEmpty() && d.isNotEmpty()) {
            customDistrictsByState.getOrPut(s) { linkedSetOf() }.add(d)
        }
        if (areaType == AreaType.RURAL) {
            if (d.isNotEmpty() && tc.isNotEmpty()) {
                customBlocksByDistrict.getOrPut("$s|$d") { linkedSetOf() }.add(tc)
            }
            if (tc.isNotEmpty() && vw.isNotEmpty()) {
                customVillagesByBlock.getOrPut("$s|$d|$tc") { linkedSetOf() }.add(vw)
            }
        } else {
            if (d.isNotEmpty() && tc.isNotEmpty()) {
                customCitiesByDistrict.getOrPut("$s|$d") { linkedSetOf() }.add(tc)
            }
            if (tc.isNotEmpty() && vw.isNotEmpty()) {
                customWardsByCity.getOrPut("$s|$d|$tc") { linkedSetOf() }.add(vw)
            }
        }
    }

    fun getStates(): List<String> {
        return (stateToDistrictsMap.keys + customStates).distinct()
    }

    fun getDistricts(state: String?): List<String> {
        if (state.isNullOrBlank()) return emptyList()
        val preset = stateToDistrictsMap[state]?.keys?.toList() ?: emptyList()
        val custom = customDistrictsByState[state]?.toList() ?: emptyList()
        return (preset + custom).distinct()
    }

    fun getRuralBlocks(state: String?, district: String?): List<String> {
        if (state.isNullOrBlank() || district.isNullOrBlank()) return emptyList()
        val preset = stateToDistrictsMap[state]?.get(district)?.ruralBlocksToVillages?.keys?.toList() ?: emptyList()
        val custom = customBlocksByDistrict["$state|$district"]?.toList() ?: emptyList()
        return (preset + custom).distinct()
    }

    fun getRuralVillages(state: String?, district: String?, block: String?): List<String> {
        if (state.isNullOrBlank() || district.isNullOrBlank() || block.isNullOrBlank()) return emptyList()
        val preset = stateToDistrictsMap[state]?.get(district)?.ruralBlocksToVillages?.get(block) ?: emptyList()
        val custom = customVillagesByBlock["$state|$district|$block"]?.toList() ?: emptyList()
        return (preset + custom).distinct()
    }

    fun getUrbanCities(state: String?, district: String?): List<String> {
        if (state.isNullOrBlank() || district.isNullOrBlank()) return emptyList()
        val preset = stateToDistrictsMap[state]?.get(district)?.urbanCitiesToWards?.keys?.toList() ?: emptyList()
        val custom = customCitiesByDistrict["$state|$district"]?.toList() ?: emptyList()
        return (preset + custom).distinct()
    }

    fun getUrbanWards(state: String?, district: String?, city: String?): List<String> {
        if (state.isNullOrBlank() || district.isNullOrBlank() || city.isNullOrBlank()) return defaultUrbanWards
        val preset = stateToDistrictsMap[state]?.get(district)?.urbanCitiesToWards?.get(city) ?: defaultUrbanWards
        val custom = customWardsByCity["$state|$district|$city"]?.toList() ?: emptyList()
        return (preset + custom).distinct()
    }
}
