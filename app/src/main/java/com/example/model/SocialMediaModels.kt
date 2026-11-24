package com.example.model

data class SocialComment(
    val id: String,
    val authorId: String = "",
    val authorName: String,
    val authorLocation: String,
    val avatarStyleId: Int,
    val text: String,
    val timeAgo: String
)

data class SocialStory(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorLocation: String,
    val avatarStyleId: Int,
    val titleHindi: String,
    val subtitleHindi: String,
    val badgeText: String,
    val timeAgo: String,
    val viewsCount: Int,
    val isOwnStory: Boolean = false,
    val isViewed: Boolean = false,
    val visualThemeId: Int = 0,
    val useMaaJasmaPhoto: Boolean = false,
    val mediaUrl: String = "",
    val mediaType: String = "TEXT"
)

data class SocialPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorLocation: String,
    val authorDesignation: String,
    val avatarStyleId: Int,
    val timeAgo: String,
    val categoryTag: String,
    val bannerTitleHindi: String,
    val bannerSubtitleHindi: String,
    val captionHindi: String,
    val likesCount: Int,
    val isLiked: Boolean = false,
    val sharesCount: Int = 0,
    val viewsCount: Int = 0,
    val visualThemeId: Int = 0,
    val useMaaJasmaPhoto: Boolean = false,
    val mediaUrl: String = "",
    val mediaType: String = "TEXT",
    val comments: List<SocialComment> = emptyList()
)

data class SocialReel(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorLocation: String,
    val avatarStyleId: Int,
    val reelTitleHindi: String,
    val captionHindi: String,
    val audioTrackName: String,
    val viewsCount: Int,
    val viewsLabel: String, // e.g., "0 व्यूज"
    val likesCount: Int,
    val isLiked: Boolean = false,
    val sharesCount: Int = 0,
    val visualThemeId: Int = 0,
    val useMaaJasmaPhoto: Boolean = false,
    val mediaUrl: String = "",
    val mediaType: String = "TEXT",
    val comments: List<SocialComment> = emptyList()
)

object SocialSampleRepository {

    val initialStories: List<SocialStory> = listOf(
        SocialStory(
            id = "story_own_user",
            authorId = "user_current_101",
            authorName = "➕ आपकी स्टोरी",
            authorLocation = "जयपुर, राजस्थान",
            avatarStyleId = 1,
            titleHindi = "॥ जय सती शिरोमणि माता जसमा ओडन ॥",
            subtitleHindi = "ओड राजपूत समाज के डिजिटल मंच से आज ही जुड़ें! २४ घंटे की लाइव स्टोरी।",
            badgeText = "आपकी लाइव स्टोरी (24h)",
            timeAgo = "अभी",
            viewsCount = 142,
            isOwnStory = true,
            isViewed = false,
            visualThemeId = 0,
            useMaaJasmaPhoto = true
        ),
        SocialStory(
            id = "story_2",
            authorId = "user_102",
            authorName = "विक्रम सिंह",
            authorLocation = "उदयपुर, राजस्थान",
            avatarStyleId = 2,
            titleHindi = "सूर्यवंश १०३ पीढ़ी गौरव यात्रा",
            subtitleHindi = "ब्रह्मा जी से महाराज रघु, श्री राम एवं राजा सुमित्र तक का प्रामाणिक इतिहास अब ऐप में उपलब्ध।",
            badgeText = "वंशावली विशेष",
            timeAgo = "2 घंटे पहले",
            viewsCount = 538,
            isOwnStory = false,
            isViewed = false,
            visualThemeId = 1,
            useMaaJasmaPhoto = false
        ),
        SocialStory(
            id = "story_3",
            authorId = "user_103",
            authorName = "डॉ. पूनम ओड",
            authorLocation = "अहमदाबाद, गुजरात",
            avatarStyleId = 3,
            titleHindi = "प्रतिभा सम्मान समारोह २०२६",
            subtitleHindi = "गुजरात एवं राजस्थान के मेधावी छात्र-छात्राओं का भव्य सम्मान समारोह — पाटण।",
            badgeText = "समाज उत्सव",
            timeAgo = "4 घंटे पहले",
            viewsCount = 812,
            isOwnStory = false,
            isViewed = false,
            visualThemeId = 2,
            useMaaJasmaPhoto = false
        ),
        SocialStory(
            id = "story_4",
            authorId = "user_104",
            authorName = "महेंद्र सिंह",
            authorLocation = "जोधपुर, राजस्थान",
            avatarStyleId = 0,
            titleHindi = "माता जसमा धाम दर्शन",
            subtitleHindi = "कुलदेवी सती माता जसमा के पावन मंदिर से प्रातःकालीन महाआरती दर्शन।",
            badgeText = "प्रातः दर्शन",
            timeAgo = "6 घंटे पहले",
            viewsCount = 1240,
            isOwnStory = false,
            isViewed = false,
            visualThemeId = 0,
            useMaaJasmaPhoto = true
        ),
        SocialStory(
            id = "story_5",
            authorId = "user_105",
            authorName = "देवेंद्र सिंह",
            authorLocation = "हिसार, हरियाणा",
            avatarStyleId = 1,
            titleHindi = "हरियाणा ओड राजपूत युवा सम्मेलन",
            subtitleHindi = "हिसार और सिरसा के युवाओं द्वारा रक्तदान एवं समाज जोड़ो अभियान।",
            badgeText = "युवा शक्ति",
            timeAgo = "9 घंटे पहले",
            viewsCount = 695,
            isOwnStory = false,
            isViewed = false,
            visualThemeId = 3,
            useMaaJasmaPhoto = false
        )
    )

    val initialPosts: List<SocialPost> = listOf(
        SocialPost(
            id = "post_user_1",
            authorId = "usr_current_01",
            authorName = "ठाकुर राजवीर सिंह ओड",
            authorLocation = "जयपुर, राजस्थान",
            authorDesignation = "सहायक अभियंता (AEn - PWD)",
            avatarStyleId = 1,
            timeAgo = "1 दिन पहले",
            categoryTag = "समाज सम्मेलन एवं युवा एकता",
            bannerTitleHindi = "जयपुर में ओड राजपूत समाज युवा बैठक एवं करियर सेमिनार",
            bannerSubtitleHindi = "समाज के युवाओं को उच्च शिक्षा, प्रशासनिक सेवाओं और तकनीकी क्षेत्र में मार्गदर्शन देने हेतु सफल बैठक।",
            captionHindi = "आज जयपुर में हमारे समाज के युवाओं के साथ प्रेरणादायक विचार-विमर्श हुआ। शिक्षा, संस्कार और स्वाभिमान ही समाज की प्रगति के आधार स्तम्भ हैं। जय माता जसमा जी की! 🚩",
            likesCount = 84,
            isLiked = true,
            sharesCount = 31,
            viewsCount = 1420,
            visualThemeId = 1,
            useMaaJasmaPhoto = false,
            comments = listOf(
                SocialComment(
                    id = "c_u_1",
                    authorName = "विक्रम सिंह ओड",
                    authorLocation = "उदयपुर, राजस्थान",
                    avatarStyleId = 2,
                    text = "राजवीर जी, जयपुर में यह सेमिनार बहुत ही ऐतिहासिक रहा। समाज आगे बढ़ रहा है!",
                    timeAgo = "18 घंटे पहले"
                )
            )
        ),
        SocialPost(
            id = "post_user_2",
            authorId = "usr_current_01",
            authorName = "ठाकुर राजवीर सिंह ओड",
            authorLocation = "जयपुर, राजस्थान",
            authorDesignation = "सहायक अभियंता (AEn - PWD)",
            avatarStyleId = 1,
            timeAgo = "3 दिन पहले",
            categoryTag = "कुलदेवी पावन दर्शन",
            bannerTitleHindi = "सती शिरोमणि माता जसमा ओडन धाम — पावन दर्शन एवं महाआरती",
            bannerSubtitleHindi = "कुलदेवी के श्रीचरणों में नमन। समस्त समाज बंधुओं के सुख, समृद्धि और आरोग्य की मंगल कामना।",
            captionHindi = "॥ जय सती शिरोमणि माता जसमा ओडन ॥ परिवार सहित कुलदेवी के दर्शन कर समाज कल्याण की प्रार्थना की। सभी समाज बंधुओं को हार्दिक शुभकामनाएं। 🙏🚩",
            likesCount = 126,
            isLiked = true,
            sharesCount = 54,
            viewsCount = 2890,
            visualThemeId = 0,
            useMaaJasmaPhoto = true,
            comments = listOf(
                SocialComment(
                    id = "c_u_2",
                    authorName = "डॉ. पूनम राठौड़",
                    authorLocation = "अहमदाबाद, गुजरात",
                    avatarStyleId = 3,
                    text = "जय माता जसमा ओडन! माता रानी का आशीर्वाद समाज पर सदैव बना रहे। 🙏",
                    timeAgo = "2 दिन पहले"
                )
            )
        ),
        SocialPost(
            id = "post_user_3",
            authorId = "usr_current_01",
            authorName = "ठाकुर राजवीर सिंह ओड",
            authorLocation = "जयपुर, राजस्थान",
            authorDesignation = "सहायक अभियंता (AEn - PWD)",
            avatarStyleId = 1,
            timeAgo = "5 दिन पहले",
            categoryTag = "सूर्यवंश १०३ पीढ़ी गौरव",
            bannerTitleHindi = "सूर्यवंश-रघुवंश १०३ पीढ़ियों की गौरवशाली वंशावली चार्ट",
            bannerSubtitleHindi = "ब्रह्मा जी, महर्षि कश्यप, विवस्वान (सूर्य), मनु, इक्ष्वाकु, भगीरथ, रघु और प्रभु श्री राम का पावन वंश।",
            captionHindi = "अपने बच्चों और युवा पीढ़ी को हमारे १०३ पीढ़ियों के सूर्यवंशी इतिहास से अवश्य परिचित कराएं। 🚩☀️",
            likesCount = 195,
            isLiked = true,
            sharesCount = 78,
            viewsCount = 3410,
            visualThemeId = 2,
            useMaaJasmaPhoto = false
        ),
        SocialPost(
            id = "post_user_4",
            authorId = "usr_current_01",
            authorName = "ठाकुर राजवीर सिंह ओड",
            authorLocation = "जयपुर, राजस्थान",
            authorDesignation = "सहायक अभियंता (AEn - PWD)",
            avatarStyleId = 1,
            timeAgo = "1 सप्ताह पहले",
            categoryTag = "शिक्षा एवं प्रतिभा सम्मान",
            bannerTitleHindi = "ओड राजपूत समाज मेधावी छात्र-छात्रा सम्मान समारोह — राजस्थान",
            bannerSubtitleHindi = "बोर्ड परीक्षाओं एवं राजकीय सेवाओं में चयनित समाज के गौरवशाली युवाओं का अभिनंदन।",
            captionHindi = "शिक्षा की ज्योति से ही समाज का हर घर रोशन होगा। सभी सफल विद्यार्थियों को हार्दिक बधाई! 🎓🚩",
            likesCount = 142,
            isLiked = false,
            sharesCount = 44,
            viewsCount = 2190,
            visualThemeId = 3,
            useMaaJasmaPhoto = false
        ),
        SocialPost(
            id = "post_user_5",
            authorId = "usr_current_01",
            authorName = "ठाकुर राजवीर सिंह ओड",
            authorLocation = "जयपुर, राजस्थान",
            authorDesignation = "सहायक अभियंता (AEn - PWD)",
            avatarStyleId = 1,
            timeAgo = "2 सप्ताह पहले",
            categoryTag = "पाटण सहस्त्रलिंग इतिहास",
            bannerTitleHindi = "पाटण (गुजरात) — सहस्त्रलिंग सरोवर एवं माता जसमा स्मृति यात्रा",
            bannerSubtitleHindi = "कुलदेवी सती माता जसमा के अद्वितीय बलिदान और ओड क्षत्रियों के स्वाभिमान की अमर भूमि।",
            captionHindi = "पाटण की पावन धरा पर समाज बंधुओं के साथ दर्शन। जय सती शिरोमणि माता जसमा ओडन! 🙏",
            likesCount = 230,
            isLiked = true,
            sharesCount = 91,
            viewsCount = 4120,
            visualThemeId = 0,
            useMaaJasmaPhoto = true
        ),
        SocialPost(
            id = "post_user_6",
            authorId = "usr_current_01",
            authorName = "ठाकुर राजवीर सिंह ओड",
            authorLocation = "जयपुर, राजस्थान",
            authorDesignation = "सहायक अभियंता (AEn - PWD)",
            avatarStyleId = 1,
            timeAgo = "3 सप्ताह पहले",
            categoryTag = "डिजिटल समाज डायरेक्टरी",
            bannerTitleHindi = "अखिल भारतीय ओड राजपूत डिजिटल जनगणना एवं डायरेक्टरी अभियान",
            bannerSubtitleHindi = "गाँव, तहसील, जिला और राज्य स्तर पर प्रत्येक ओड राजपूत परिवार को जोड़ने का संकल्प।",
            captionHindi = "आज ही अपना और अपने परिवार का बायो-डाटा ऐप में अपडेट करें और समाज की एकता को मजबूत बनाएं। 🤝🚩",
            likesCount = 168,
            isLiked = true,
            sharesCount = 63,
            viewsCount = 2780,
            visualThemeId = 1,
            useMaaJasmaPhoto = false
        ),
        SocialPost(
            id = "post_1",
            authorId = "user_102",
            authorName = "ठाकुर विक्रम सिंह ओड",
            authorLocation = "गिर्वा, उदयपुर (राजस्थान)",
            authorDesignation = "उप-निरीक्षक (SI) • राजस्थान पुलिस",
            avatarStyleId = 2,
            timeAgo = "1 घंटे पहले",
            categoryTag = "कुलदेवी दर्शन एवं इतिहास",
            bannerTitleHindi = "सती शिरोमणि माता जसमा ओडन — पावन भव्य दर्शन",
            bannerSubtitleHindi = "पाटण (गुजरात) के सहस्त्रलिंग तालाब में अपने सतीत्व और स्वाभिमान की रक्षा करने वाली कुलदेवी को कोटि-कोटि नमन।",
            captionHindi = "जय माता जसमा जी की! सभी ओड राजपूत समाज बंधुओं से निवेदन है कि अपने परिवार और युवाओं को माता जसमा के त्याग और हमारे सूर्यवंशी इतिहास से अवश्य जोड़ें। कमेंट में 'जय माता जसमा' अवश्य लिखें। 🙏🚩",
            likesCount = 15,
            isLiked = false,
            sharesCount = 42,
            viewsCount = 1280,
            visualThemeId = 0,
            useMaaJasmaPhoto = true,
            comments = listOf(
                SocialComment(
                    id = "c_101",
                    authorName = "डॉ. पूनम राठौड़ (ओड)",
                    authorLocation = "अहमदाबाद, गुजरात",
                    avatarStyleId = 3,
                    text = "जय सती शिरोमणि माता जसमा ओडन! बहुत ही दिव्य और भव्य दर्शन। 🙏",
                    timeAgo = "45 मिनट पहले"
                ),
                SocialComment(
                    id = "c_102",
                    authorName = "महेंद्र सिंह ओड",
                    authorLocation = "मंडोर, जोधपुर",
                    avatarStyleId = 0,
                    text = "जय माँ जसमा! हमारे समाज की गौरवशाली विरासत।",
                    timeAgo = "20 मिनट पहले"
                )
            )
        ),
        SocialPost(
            id = "post_2",
            authorId = "user_103",
            authorName = "डॉ. पूनम राठौड़ (ओड)",
            authorLocation = "मणिनगर, अहमदाबाद (गुजरात)",
            authorDesignation = "वरिष्ठ चिकित्सक • सिविल अस्पताल",
            avatarStyleId = 3,
            timeAgo = "3 घंटे पहले",
            categoryTag = "शिक्षा एवं युवा मार्गदर्शन",
            bannerTitleHindi = "अखिल भारतीय ओड राजपूत प्रतिभा सम्मान एवं करियर सेमिनार",
            bannerSubtitleHindi = "UPSC, RAS, GPSC, मेडिकल और इंजीनियरिंग की तैयारी कर रहे समाज के छात्र-छात्राओं के लिए निःशुल्क मार्गदर्शन।",
            captionHindi = "शिक्षा ही समाज की सबसे बड़ी शक्ति है। आगामी रविवार को अहमदाबाद और जयपुर केंद्रों पर समाज के १०वीं, १२वीं और प्रतियोगी परीक्षाओं में चयनित युवाओं का सम्मान किया जाएगा। अपने गाँव/शहर के छात्रों को डायरेक्टरी के माध्यम से सूचित करें।",
            likesCount = 48,
            isLiked = false,
            sharesCount = 29,
            viewsCount = 940,
            visualThemeId = 1,
            useMaaJasmaPhoto = false,
            comments = listOf(
                SocialComment(
                    id = "c_201",
                    authorName = "आदित्य प्रताप ओड",
                    authorLocation = "मथुरा, उत्तर प्रदेश",
                    avatarStyleId = 2,
                    text = "डॉ. साहिबा, यह पहल समाज के विद्यार्थियों के लिए अत्यंत प्रेरणादायक है!",
                    timeAgo = "2 घंटे पहले"
                ),
                SocialComment(
                    id = "c_202",
                    authorName = "कविता परमार (ओड)",
                    authorLocation = "इंदौर, मध्य प्रदेश",
                    avatarStyleId = 3,
                    text = "इंदौर से भी हम ऑनलाइन इस सेमिनार से जुड़ेंगे। जय राजपूताना!",
                    timeAgo = "1 घंटे पहले"
                )
            )
        ),
        SocialPost(
            id = "post_3",
            authorId = "user_104",
            authorName = "महेंद्र सिंह ओड",
            authorLocation = "मंडोर, जोधपुर (राजस्थान)",
            authorDesignation = "संचालक • मां जसमा इंफ्रास्ट्रक्चर",
            avatarStyleId = 0,
            timeAgo = "6 घंटे पहले",
            categoryTag = "सूर्यवंश-रघुवंश वंशावली",
            bannerTitleHindi = "ब्रह्मा जी से प्रभु श्री राम व राजा सुमित्र तक — १०३ पीढ़ियों का गौरव",
            bannerSubtitleHindi = "महाराज सगर, अंशुमान और भगीरथ के महान जल-अभियानों की परंपरा के वाहक ओड राजपूत समाज।",
            captionHindi = "हमारे पूर्वजों ने भागीरथी गंगा के मार्ग से लेकर विशाल दुर्गों, किलों और सहस्त्रलिंग सरोवर तक राष्ट्र निर्माण में अद्वितीय योगदान दिया। ऐप के 'ज्ञान केंद्र' में १०३ पीढ़ियों की पूरी वंशावली अवश्य पढ़ें।",
            likesCount = 92,
            isLiked = true,
            sharesCount = 61,
            viewsCount = 2150,
            visualThemeId = 2,
            useMaaJasmaPhoto = false,
            comments = listOf(
                SocialComment(
                    id = "c_301",
                    authorName = "देवेंद्र सिंह ओड",
                    authorLocation = "हिसार, हरियाणा",
                    avatarStyleId = 1,
                    text = "गर्व है हमें अपने सूर्यवंशी-रघुवंशी क्षत्रिय इतिहास पर! 🚩",
                    timeAgo = "4 घंटे पहले"
                )
            )
        )
    )

    val initialReels: List<SocialReel> = listOf(
        SocialReel(
            id = "reel_user_1",
            authorId = "usr_current_01",
            authorName = "ठाकुर राजवीर सिंह ओड",
            authorLocation = "जयपुर, राजस्थान",
            avatarStyleId = 1,
            reelTitleHindi = "जय माता जसमा — जयपुर धाम महाआरती दर्शन",
            captionHindi = "कुलदेवी सती माता जसमा की भव्य संध्या आरती दर्शन। समस्त समाज बंधुओं का कल्याण हो। #MaaJasma #OadRajput #RoyalHeritage",
            audioTrackName = "🎵 माता जसमा पावन आरती • ओरिजिनल ऑडियो",
            viewsCount = 1540,
            viewsLabel = "1.5K व्यूज",
            likesCount = 210,
            isLiked = true,
            sharesCount = 48,
            visualThemeId = 0,
            useMaaJasmaPhoto = true,
            comments = listOf(
                SocialComment(
                    id = "rc_u_1",
                    authorName = "विक्रम सिंह ओड",
                    authorLocation = "उदयपुर, राजस्थान",
                    avatarStyleId = 2,
                    text = "जय माता जसमा जी की! बहुत ही सुंदर आरती दर्शन। 🙏",
                    timeAgo = "1 दिन पहले"
                )
            )
        ),
        SocialReel(
            id = "reel_user_2",
            authorId = "usr_current_01",
            authorName = "ठाकुर राजवीर सिंह ओड",
            authorLocation = "जयपुर, राजस्थान",
            avatarStyleId = 1,
            reelTitleHindi = "ओड राजपूत समाज युवा सम्मेलन — जयपुर झलकियाँ",
            captionHindi = "एकता और स्वाभिमान का भव्य संगम। सभी समाज बंधुओं का हार्दिक आभार। #YouthPower #OadRajputSamaj",
            audioTrackName = "🎵 राजपूताना शौर्य धुन • वीर रस",
            viewsCount = 2890,
            viewsLabel = "2.8K व्यूज",
            likesCount = 385,
            isLiked = true,
            sharesCount = 92,
            visualThemeId = 1,
            useMaaJasmaPhoto = false,
            comments = emptyList()
        ),
        SocialReel(
            id = "reel_user_3",
            authorId = "usr_current_01",
            authorName = "ठाकुर राजवीर सिंह ओड",
            authorLocation = "जयपुर, राजस्थान",
            avatarStyleId = 1,
            reelTitleHindi = "सूर्यवंश-रघुवंश क्षत्रिय वंशावली गौरव गाथा",
            captionHindi = "ब्रह्मा जी से प्रभु श्री राम और महाराज सुमित्र तक १०३ पीढ़ियों का स्वर्णिम इतिहास। #Suryavansh #OadRajput",
            audioTrackName = "🎵 सूर्यवंश शंखनाद • ऐतिहासिक गौरव ट्रैक",
            viewsCount = 4120,
            viewsLabel = "4.1K व्यूज",
            likesCount = 512,
            isLiked = true,
            sharesCount = 134,
            visualThemeId = 2,
            useMaaJasmaPhoto = false,
            comments = emptyList()
        ),
        SocialReel(
            id = "reel_1",
            authorId = "user_102",
            authorName = "ठाकुर विक्रम सिंह ओड",
            authorLocation = "उदयपुर, राजस्थान",
            avatarStyleId = 2,
            reelTitleHindi = "सती शिरोमणि माता जसमा ओडन — गौरव गाथा रील",
            captionHindi = "पाटण के सहस्त्रलिंग सरोवर और कुलदेवी माता जसमा के अखण्ड सतीत्व की अमर कथा। #MaaJasma #OadRajputSamaj #Suryavansh",
            audioTrackName = "🎵 माता जसमा भजन एवं राजपूती गौरव धुन • मूल ऑडियो",
            viewsCount = 1240,
            viewsLabel = "1.2K व्यूज",
            likesCount = 184,
            isLiked = false,
            sharesCount = 76,
            visualThemeId = 0,
            useMaaJasmaPhoto = true,
            comments = listOf(
                SocialComment(
                    id = "rc_1",
                    authorName = "महेंद्र सिंह ओड",
                    authorLocation = "जोधपुर, राजस्थान",
                    avatarStyleId = 0,
                    text = "जय माता जसमा ओडन! रोंगटे खड़े कर देने वाली गौरव गाथा। 🙏🚩",
                    timeAgo = "30 मिनट पहले"
                ),
                SocialComment(
                    id = "rc_2",
                    authorName = "डॉ. पूनम राठौड़",
                    authorLocation = "अहमदाबाद, गुजरात",
                    avatarStyleId = 3,
                    text = "हर ओड राजपूत परिवार तक यह रील पहुँचनी चाहिए!",
                    timeAgo = "15 मिनट पहले"
                )
            )
        ),
        SocialReel(
            id = "reel_2",
            authorId = "user_104",
            authorName = "महेंद्र सिंह ओड",
            authorLocation = "जोधपुर, राजस्थान",
            avatarStyleId = 0,
            reelTitleHindi = "सूर्यवंश-रघुवंश की १०३ पीढ़ियाँ — १ मिनट में संपूर्ण दर्शन",
            captionHindi = "ब्रह्मा जी → मरीचि → कश्यप → सूर्य देव → मनु → इक्ष्वाकु → भगीरथ → रघु → श्री राम → लव → सुमित्र! #Raghuvansh #KshatriyaLineage",
            audioTrackName = "🎵 सूर्यवंश शंखनाद एवं वीर रस वाद्य • ऐतिहासिक ट्रैक",
            viewsCount = 3420,
            viewsLabel = "3.4K व्यूज",
            likesCount = 412,
            isLiked = false,
            sharesCount = 145,
            visualThemeId = 1,
            useMaaJasmaPhoto = false,
            comments = listOf(
                SocialComment(
                    id = "rc_3",
                    authorName = "आदित्य प्रताप ओड",
                    authorLocation = "मथुरा, उत्तर प्रदेश",
                    avatarStyleId = 2,
                    text = "१०३ पीढ़ियों का इतना सुंदर और स्पष्ट प्रस्तुतीकरण पहली बार देखा!",
                    timeAgo = "1 घंटे पहले"
                )
            )
        ),
        SocialReel(
            id = "reel_3",
            authorId = "user_103",
            authorName = "डॉ. पूनम राठौड़ (ओड)",
            authorLocation = "अहमदाबाद, गुजरात",
            avatarStyleId = 3,
            reelTitleHindi = "ओड राजपूत समाज महासम्मेलन एवं युवा एकता झलकियाँ",
            captionHindi = "राजस्थान, गुजरात, हरियाणा, मध्यप्रदेश और यूपी के समाज बंधुओं का भव्य संगम। #SamajEkta #OadRajputYouth",
            audioTrackName = "🎵 केसरिया बालम पधारो म्हारे देश • राजपूती फोक",
            viewsCount = 5890,
            viewsLabel = "5.8K व्यूज",
            likesCount = 629,
            isLiked = true,
            sharesCount = 210,
            visualThemeId = 2,
            useMaaJasmaPhoto = false,
            comments = listOf(
                SocialComment(
                    id = "rc_4",
                    authorName = "देवेंद्र सिंह ओड",
                    authorLocation = "हिसार, हरियाणा",
                    avatarStyleId = 1,
                    text = "एकता में ही समाज की शक्ति है! जय माता जसमा।",
                    timeAgo = "2 घंटे पहले"
                )
            )
        ),
        SocialReel(
            id = "reel_4",
            authorId = "user_105",
            authorName = "देवेंद्र सिंह ओड",
            authorLocation = "हिसार, हरियाणा",
            avatarStyleId = 1,
            reelTitleHindi = "प्राचीन दुर्ग एवं सरोवर निर्माण के शिल्पी — ओड क्षत्रिय",
            captionHindi = "चित्तौड़गढ़ से पाटण तक जल-संरचनाओं और दुर्ग निर्माण में ओड राजपूत वंश का स्वर्णिम इतिहास। #RoyalHeritage #OadRajput",
            audioTrackName = "🎵 राजपूताना शौर्य गाथा • इंस्ट्रूमेंटल",
            viewsCount = 2190,
            viewsLabel = "2.1K व्यूज",
            likesCount = 275,
            isLiked = false,
            sharesCount = 88,
            visualThemeId = 3,
            useMaaJasmaPhoto = false,
            comments = emptyList()
        )
    )
}
