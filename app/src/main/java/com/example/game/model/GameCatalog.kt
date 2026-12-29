package com.example.game.model

import androidx.compose.ui.graphics.Color

object GameCatalog {

    val truckColors: List<TruckColorOption> = listOf(
        TruckColorOption("نارنجی بنز کلاسیک", Color(0xFFF59E0B), Color(0xFFB45309)),
        TruckColorOption("فیروزه‌ای ایرانی", Color(0xFF0E7C7B), Color(0xFF064E52)),
        TruckColorOption("قرمز زاگرس", Color(0xFFC83E37), Color(0xFF7F1D1D)),
        TruckColorOption("آبی جاده‌ای", Color(0xFF1D4ED8), Color(0xFF1E3A8A)),
        TruckColorOption("سفید صدفی", Color(0xFFEFF2F6), Color(0xFF94A3B8)),
        TruckColorOption("سبز مازندران", Color(0xFF15803D), Color(0xFF14532D))
    )

    val wheelOptions: List<WheelOption> = listOf(
        WheelOption("رینگ فابریک", 0, Color(0xFFCBD5E1), 0.0f),
        WheelOption("رینگ استیل برق‌دار", 250, Color(0xFFE2E8F0), 0.08f),
        WheelOption("رینگ طلایی شوفر", 480, Color(0xFFFBBF24), 0.14f),
        WheelOption("رینگ آفرود سنگین", 720, Color(0xFF64748B), 0.22f)
    )

    val trucks: List<TruckSpec> = listOf(
        TruckSpec(
            id = "benz_1924",
            nameFa = "بنز ۱۹۲۴",
            subtitleFa = "اسطوره جاده‌های ایران، جان‌سخت و پرخاطره",
            priceCoins = 0,
            baseMaxSpeedKmh = 92f,
            baseAccel = 1.0f,
            baseBraking = 1.0f,
            baseFuelTank = 100f,
            maxCargoTons = 16,
            baseHandling = 1.0f,
            bodyStyle = TruckBodyStyle.BENZ_1924,
            defaultColorIndex = 0
        ),
        TruckSpec(
            id = "mini_truck",
            nameFa = "کامیونت ایرانی",
            subtitleFa = "چابک و کم‌مصرف برای بارهای سبک و شهری",
            priceCoins = 950,
            baseMaxSpeedKmh = 108f,
            baseAccel = 1.3f,
            baseBraking = 1.2f,
            baseFuelTank = 85f,
            maxCargoTons = 8,
            baseHandling = 1.35f,
            bodyStyle = TruckBodyStyle.MINI_TRUCK,
            defaultColorIndex = 4
        ),
        TruckSpec(
            id = "benz_10ton",
            nameFa = "بنز ۱۰ تن",
            subtitleFa = "رفیق قدیمی گردنه‌ها و بارهای کشاورزی",
            priceCoins = 1800,
            baseMaxSpeedKmh = 98f,
            baseAccel = 1.12f,
            baseBraking = 1.05f,
            baseFuelTank = 120f,
            maxCargoTons = 18,
            baseHandling = 1.05f,
            bodyStyle = TruckBodyStyle.BENZ_10_TON,
            defaultColorIndex = 2
        ),
        TruckSpec(
            id = "kamaz",
            nameFa = "کاماز",
            subtitleFa = "قدرتمند در جاده‌های خاکی، معدنی و کوهستانی",
            priceCoins = 2900,
            baseMaxSpeedKmh = 102f,
            baseAccel = 1.18f,
            baseBraking = 1.12f,
            baseFuelTank = 145f,
            maxCargoTons = 24,
            baseHandling = 1.1f,
            bodyStyle = TruckBodyStyle.KAMAZ,
            defaultColorIndex = 5
        ),
        TruckSpec(
            id = "volvo_fh",
            nameFa = "ولوو FH",
            subtitleFa = "نرم، پرقدرت و سلطان بزرگراه‌های بین‌شهری",
            priceCoins = 4400,
            baseMaxSpeedKmh = 118f,
            baseAccel = 1.38f,
            baseBraking = 1.3f,
            baseFuelTank = 175f,
            maxCargoTons = 30,
            baseHandling = 1.25f,
            bodyStyle = TruckBodyStyle.VOLVO_FH,
            defaultColorIndex = 1
        ),
        TruckSpec(
            id = "scania",
            nameFa = "اسکانیا",
            subtitleFa = "پرچم‌دار لوکس، فوق‌سریع و مخصوص سلطان باربری",
            priceCoins = 6200,
            baseMaxSpeedKmh = 128f,
            baseAccel = 1.52f,
            baseBraking = 1.38f,
            baseFuelTank = 195f,
            maxCargoTons = 36,
            baseHandling = 1.32f,
            bodyStyle = TruckBodyStyle.SCANIA,
            defaultColorIndex = 3
        )
    )

    val cities: List<IranCity> = listOf(
        IranCity("tehran", "تهران", "پایتخت و قلب باربری", 0.46f, 0.29f, WeatherType.CLOUDY, "شروع داستان ناصر شوفر از گاراژ کوچک جنوب شهر با ساختمان‌های بلند.", 1, RoadBiome.ZAGROS_MOUNTAIN),
        IranCity("qom", "قم", "مسیر طلایی جنوب", 0.46f, 0.39f, WeatherType.SUNNY, "جاده صاف و پرتردد با ایستگاه‌های چای، نانوایی و گنبدهای فیروزه‌ای.", 1, RoadBiome.DESERT_HIGHWAY),
        IranCity("isfahan", "اصفهان", "نصف جهان", 0.49f, 0.50f, WeatherType.SUNNY, "مرکز تجارت و بارهای سنگین صنعتی و کشاورزی.", 2, RoadBiome.DESERT_HIGHWAY),
        IranCity("shiraz", "شیراز", "دیار هندوانه و بهار", 0.50f, 0.69f, WeatherType.SUNNY, "جاده‌های کوهستانی و باغ‌های سبز پر از بار شیرین.", 3, RoadBiome.ZAGROS_MOUNTAIN),
        IranCity("tabriz", "تبریز", "دروازه شمال‌غرب", 0.20f, 0.21f, WeatherType.CLOUDY, "گردنه‌های سرد و پیچ‌درپیچ با بارهای لوازم خانگی.", 4, RoadBiome.ZAGROS_MOUNTAIN),
        IranCity("rasht", "رشت", "جاده سبز شمال", 0.34f, 0.19f, WeatherType.CLOUDY, "مه سبک، پیچ‌های جنگلی و محصولات کشاورزی تازه.", 4, RoadBiome.NORTH_FOREST),
        IranCity("yazd", "یزد", "قلب کویر", 0.63f, 0.52f, WeatherType.DUSTY, "بادگیرها، تپه‌های شنی و بارهای آجر و معدنی.", 5, RoadBiome.DESERT_HIGHWAY),
        IranCity("mashhad", "مشهد", "شاهراه شرق ایران", 0.80f, 0.27f, WeatherType.SUNNY, "مقصد پایانی برای تبدیل شدن به سلطان باربری ایران.", 6, RoadBiome.CANYON_PASS),
        // New Iconic Maps & Biomes
        IranCity("chalous", "چالوس", "جنگل و گردنه کندوان", 0.44f, 0.19f, WeatherType.CLOUDY, "جنگل‌های انبوه هیرکانی، درختان غول‌پیکر و پیچ‌های چپ و راست تند!", 1, RoadBiome.NORTH_FOREST),
        IranCity("hamedan", "همدان", "گردنه اسدآباد زاگرس", 0.31f, 0.35f, WeatherType.CLOUDY, "کوه‌های سر به فلک کشیده، سربالایی‌های تند و سرپایینی‌های هیجان‌انگیز.", 1, RoadBiome.ZAGROS_MOUNTAIN),
        IranCity("bandar_abbas", "بندرعباس", "ساحل خلیج فارس", 0.65f, 0.81f, WeatherType.SUNNY, "جاده ساحلی در کنار دریای آبی، نخلستان‌های بلند و آفتاب جنوب.", 1, RoadBiome.PERSIAN_GULF_COAST),
        IranCity("bushehr", "بوشهر", "بندر نخل و دریا", 0.43f, 0.78f, WeatherType.SUNNY, "مسیر گرم ساحلی با نخل‌های سرسبز و ساختمان‌های بندری.", 1, RoadBiome.PERSIAN_GULF_COAST),
        IranCity("kerman", "کرمان", "دره سرخ و کلوت‌ها", 0.72f, 0.62f, WeatherType.DUSTY, "صخره‌های بلند قرمز، دره‌های عمیق و جاده کوهستانی شرق.", 1, RoadBiome.CANYON_PASS),
        IranCity("ardabil", "اردبیل", "گردنه برفی حیران", 0.27f, 0.13f, WeatherType.SNOWY, "قله‌های سفید پوشیده از برف، پیچ‌های زمستانی و هوای سرد کوهستان!", 1, RoadBiome.SNOW_PASS)
    )

    val cargos: List<CargoContract> = listOf(
        CargoContract(
            id = "c_watermelon",
            titleFa = "بار هندوانه شیرین",
            category = CargoCategory.WATERMELON,
            fromCityId = "shiraz",
            toCityId = "tehran",
            distanceKm = 42,
            weightTons = 11,
            payoutCoins = 520,
            xpReward = 70,
            fragile = true,
            customerId = CharacterId.SHOPKEEPER,
            briefFa = "آقا مهدی منتظر هندوانه‌هاست؛ تو چاله‌ها یواش برو که هندوانه‌ها آب‌دوغ‌خیار نشن!"
        ),
        CargoContract(
            id = "c_cement",
            titleFa = "کیسه‌های سیمان",
            category = CargoCategory.CEMENT,
            fromCityId = "tehran",
            toCityId = "qom",
            distanceKm = 28,
            weightTons = 15,
            payoutCoins = 390,
            xpReward = 55,
            customerId = CharacterId.CARGO_BOSS,
            briefFa = "اولین بار جدی حاج رضا! سیمان‌های ساختمانی را سالم برسان به انبار قم."
        ),
        CargoContract(
            id = "c_brick",
            titleFa = "آجر سفالی یزد",
            category = CargoCategory.BRICK,
            fromCityId = "yazd",
            toCityId = "isfahan",
            distanceKm = 36,
            weightTons = 16,
            payoutCoins = 490,
            xpReward = 65,
            customerId = CharacterId.MECHANIC,
            briefFa = "آجرهای کوره کویر سنگین است، ترمز دستی را تو سراشیبی یادت نره!"
        ),
        CargoContract(
            id = "c_steel",
            titleFa = "تیرآهن و آهن‌آلات",
            category = CargoCategory.STEEL,
            fromCityId = "isfahan",
            toCityId = "tabriz",
            distanceKm = 55,
            weightTons = 22,
            payoutCoins = 780,
            xpReward = 95,
            customerId = CharacterId.TRUCK_DRIVER,
            briefFa = "بار سنگین و پردرآمد برای حرفه‌ای‌های جاده؛ باک را قبل حرکت پر کن."
        ),
        CargoContract(
            id = "c_agri",
            titleFa = "محصولات کشاورزی تازه",
            category = CargoCategory.AGRICULTURE,
            fromCityId = "rasht",
            toCityId = "tehran",
            distanceKm = 34,
            weightTons = 9,
            payoutCoins = 450,
            xpReward = 60,
            fragile = true,
            customerId = CharacterId.CUSTOMER,
            briefFa = "برنج و سبزی تازه شمال باید سریع برسه دست مشتری."
        ),
        CargoContract(
            id = "c_fuel",
            titleFa = "تانکر سوخت و گازوئیل",
            category = CargoCategory.FUEL,
            fromCityId = "tehran",
            toCityId = "isfahan",
            distanceKm = 46,
            weightTons = 20,
            payoutCoins = 720,
            xpReward = 90,
            fragile = true,
            customerId = CharacterId.CARGO_BOSS,
            briefFa = "سوخت خیلی حساس است؛ از کنار خودروها و گوسفندان با احتیاط رد شو."
        ),
        CargoContract(
            id = "c_mineral",
            titleFa = "بار معدنی و سنگ آهن",
            category = CargoCategory.MINERAL,
            fromCityId = "yazd",
            toCityId = "mashhad",
            distanceKm = 60,
            weightTons = 26,
            payoutCoins = 940,
            xpReward = 115,
            customerId = CharacterId.TRUCK_DRIVER,
            briefFa = "مسیر طولانی کویری به سمت شرق؛ پاداش عالی برای کامیون‌های قدرتمند."
        ),
        CargoContract(
            id = "c_appliances",
            titleFa = "لوازم خانگی و یخچال",
            category = CargoCategory.APPLIANCES,
            fromCityId = "tabriz",
            toCityId = "tehran",
            distanceKm = 44,
            weightTons = 12,
            payoutCoins = 640,
            xpReward = 80,
            fragile = true,
            customerId = CharacterId.CUSTOMER,
            briefFa = "جهیزیه و لوازم خانگی ظریف است؛ بدون تصادف تحویل بده و انعام بگیر."
        ),
        CargoContract(
            id = "c_livestock",
            titleFa = "دام و محصولات روستایی",
            category = CargoCategory.LIVESTOCK,
            fromCityId = "qom",
            toCityId = "shiraz",
            distanceKm = 48,
            weightTons = 14,
            payoutCoins = 680,
            xpReward = 85,
            fragile = true,
            customerId = CharacterId.SHEPHERD,
            briefFa = "عمو حسن سفارش داده گوسفندان را با آرامش و بدون ترمز ناگهانی ببری."
        ),
        // New routes showcasing every distinct Iranian map biome
        CargoContract(
            id = "c_chalous_tea",
            titleFa = "چای و مرکبات شمال",
            category = CargoCategory.AGRICULTURE,
            fromCityId = "tehran",
            toCityId = "chalous",
            distanceKm = 32,
            weightTons = 10,
            payoutCoins = 540,
            xpReward = 75,
            fragile = true,
            customerId = CharacterId.SHOPKEEPER,
            briefFa = "جاده چالوس پر از پیچ چپ و راست و درخت‌های بلنده؛ حواست به سراشیبی باشه!"
        ),
        CargoContract(
            id = "c_hamedan_stone",
            titleFa = "سنگ گرانیت زاگرس",
            category = CargoCategory.MINERAL,
            fromCityId = "tehran",
            toCityId = "hamedan",
            distanceKm = 38,
            weightTons = 21,
            payoutCoins = 690,
            xpReward = 90,
            customerId = CharacterId.TRUCK_DRIVER,
            briefFa = "سربالایی تند گردنه اسدآباد موتور کامیون رو امتحان می‌کنه؛ دنده سنگین یادت نره!"
        ),
        CargoContract(
            id = "c_bandar_appliances",
            titleFa = "کانتینر بندرعباس",
            category = CargoCategory.APPLIANCES,
            fromCityId = "shiraz",
            toCityId = "bandar_abbas",
            distanceKm = 42,
            weightTons = 18,
            payoutCoins = 740,
            xpReward = 95,
            fragile = true,
            customerId = CharacterId.CARGO_BOSS,
            briefFa = "بزن به جاده ساحلی خلیج فارس! کنار دریا و نخلستان‌ها برون تا گمرک بندر."
        ),
        CargoContract(
            id = "c_bushehr_dates",
            titleFa = "خرما و محصولات نخلستان",
            category = CargoCategory.AGRICULTURE,
            fromCityId = "shiraz",
            toCityId = "bushehr",
            distanceKm = 30,
            weightTons = 12,
            payoutCoins = 510,
            xpReward = 70,
            customerId = CharacterId.CUSTOMER,
            briefFa = "بار شیرین جنوب کنار موج‌های خلیج فارس! سر وقت برسان انبار ساحلی."
        ),
        CargoContract(
            id = "c_kerman_steel",
            titleFa = "ماشین‌آلات معدن کرمان",
            category = CargoCategory.STEEL,
            fromCityId = "yazd",
            toCityId = "kerman",
            distanceKm = 40,
            weightTons = 23,
            payoutCoins = 790,
            xpReward = 100,
            customerId = CharacterId.MECHANIC,
            briefFa = "دره‌های سرخ کرمان پر از پستی‌وبلندی و صخره‌های غول‌پیکر هست؛ پرگاز برو!"
        ),
        CargoContract(
            id = "c_ardabil_honey",
            titleFa = "عسل سبلان و لبنیات",
            category = CargoCategory.LIVESTOCK,
            fromCityId = "tabriz",
            toCityId = "ardabil",
            distanceKm = 35,
            weightTons = 11,
            payoutCoins = 660,
            xpReward = 95,
            fragile = true,
            customerId = CharacterId.SHEPHERD,
            briefFa = "گردنه برفی اردبیل لیز و پیچ‌درپیچه؛ چراغ و فلاشر رو روشن کن ناصر!"
        )
    )

    val storyStages: List<StoryStage> = listOf(
        StoryStage(
            stageNumber = 1,
            titleFa = "شروع در گاراژ کوچک",
            subtitleFa = "گرم کردن بنز ۱۹۲۴ و آشنایی با اوستا کریم",
            fromCityId = "tehran",
            toCityId = "qom",
            cargoId = "c_cement",
            speakerId = CharacterId.NASER,
            introDialogueFa = "به به! بالاخره موتور بنز ۱۹۲۴ رو روشن کردیم. یه چایی بریز بریم ببینیم جاده چطوریه!",
            outroDialogueFa = "ایول! هنوز دود اگزوزش بوی جوانی میده. آماده‌ای بریم سراغ بارهای جدی‌تر؟",
            rewardCoins = 250
        ),
        StoryStage(
            stageNumber = 2,
            titleFa = "قبول اولین بار",
            subtitleFa = "سفارش هندوانه‌های شیرین برای مغازه آقا مهدی",
            fromCityId = "shiraz",
            toCityId = "tehran",
            cargoId = "c_watermelon",
            speakerId = CharacterId.CARGO_BOSS,
            introDialogueFa = "ناصرجان! این بار هندوانه خیلی حساسه. تو چاله‌ها آروم برو که آبروش نره!",
            outroDialogueFa = "آفرین شوفر! حتی یه هندوانه هم ترک نخورد. پولت رو نقد واریز کردم!",
            rewardCoins = 380
        ),
        StoryStage(
            stageNumber = 3,
            titleFa = "تعمیر کامیون",
            subtitleFa = "بازسازی موتور و ترمز در گاراژ اوستا کریم",
            fromCityId = "rasht",
            toCityId = "tehran",
            cargoId = "c_agri",
            speakerId = CharacterId.MECHANIC,
            introDialogueFa = "ناصر جان، اگه می‌خوای تو گردنه‌ها نفس کامیونت نبره، یه دستی به موتور و ترمزش بکش!",
            outroDialogueFa = "ماشالله! مثل ساعت سوئیسی کار می‌کنه. حالا برو تو دل جاده‌های بین‌شهری.",
            rewardCoins = 450,
            requiresUpgrade = true
        ),
        StoryStage(
            stageNumber = 4,
            titleFa = "سفر بین شهرها",
            subtitleFa = "حمل بار سوخت در مسیر تهران به اصفهان",
            fromCityId = "tehran",
            toCityId = "isfahan",
            cargoId = "c_fuel",
            speakerId = CharacterId.TRUCK_DRIVER,
            introDialogueFa = "مسیر اصفهان پر از چاله و گوسفنده داداش! چشم از جاده و بنزین برنگردون.",
            outroDialogueFa = "دست مریزاد! تو واقعاً جاده رو مثل کف دستت بلدی.",
            rewardCoins = 600
        ),
        StoryStage(
            stageNumber = 5,
            titleFa = "خرید کامیون جدید",
            subtitleFa = "ارتقای ناوگان و عبور از کویر یزد",
            fromCityId = "yazd",
            toCityId = "isfahan",
            cargoId = "c_brick",
            speakerId = CharacterId.SHEPHERD,
            introDialogueFa = "یه کامیون تازه‌نفس بگیر ناصر! گله من هم امروز قراره از عرض جاده رد بشه، بوق بزن!",
            outroDialogueFa = "به به به این کامیون تازه! گرد و خاک کویر هم حریفت نیست.",
            rewardCoins = 800,
            requiresNewTruck = true
        ),
        StoryStage(
            stageNumber = 6,
            titleFa = "تأسیس باربری",
            subtitleFa = "افتتاح باربری بزرگ ناصر شوفر با لوازم خانگی تبریز",
            fromCityId = "tabriz",
            toCityId = "tehran",
            cargoId = "c_appliances",
            speakerId = CharacterId.CUSTOMER,
            introDialogueFa = "حالا که معروف شدی، اسم «باربری ناصر شوفر» رو بزن سردر گاراژ و این سفارش VIP رو ببر!",
            outroDialogueFa = "مبارکه! باربری ناصر شوفر رسماً افتتاح شد و اسم و رسمت همه جا پیچید.",
            rewardCoins = 1100,
            foundsBarbari = true
        ),
        StoryStage(
            stageNumber = 7,
            titleFa = "سلطان باربری ایران",
            subtitleFa = "مسیر نهایی از کویر یزد تا شاهراه مشهد",
            fromCityId = "yazd",
            toCityId = "mashhad",
            cargoId = "c_mineral",
            speakerId = CharacterId.NASER,
            introDialogueFa = "یا علی! آخرین مأموریت بزرگ برای تاج‌گذاری سلطان باربری ایران. موزیک رو زیاد کن بریم!",
            outroDialogueFa = "تبریک! حالا همه جای ایران با اسم «ناصر شوفر، سلطان باربری ایران» آشنا هستن!",
            rewardCoins = 1800
        )
    )

    val dailyMissions: List<DailyMission> = listOf(
        DailyMission("m_deliver_2", "دو تحویل موفق", "۲ بار در بازار بار با موفقیت تحویل بده.", 2, 320, "local_shipping"),
        DailyMission("m_distance_60", "پیمودن ۶۰ کیلومتر", "مسافت ۶۰ کیلومتر را در جاده‌های ایران رانندگی کن.", 60, 260, "route"),
        DailyMission("m_safe_drive", "شوفر بی‌دردسر", "یک بار را با کمتر از ۱۵٪ آسیب تحویل بده.", 1, 350, "shield"),
        DailyMission("m_horn_3", "سلام به چوپان و جاده", "در طول رانندگی ۳ بار بوق کامیون را بزن.", 3, 180, "volume_up")
    )

    val coinPackages: List<CoinPackage> = listOf(
        CoinPackage("coins_small_500", "بسته استارت شوفر", 500, 0, 29000),
        CoinPackage("coins_med_1500", "بسته باربری پررونق", 1500, 200, 69000, popular = true),
        CoinPackage("coins_large_3500", "بسته کاروان طلایی", 3500, 750, 139000),
        CoinPackage("coins_king_8000", "بسته سلطان جاده", 8000, 2500, 249000, bestValue = true)
    )

    val naserQuotes: List<String> = listOf(
        "یا علی! فرمان دست ناصره، جاده که چیزی نیست!",
        "چایی نبات تو کابین نباشه اصلاً گاز نمی‌خوره این بنز!",
        "چاله‌ها رو جوری رد می‌کنم انگار هندوانه‌ها تو پر قو خوابیدن!",
        "بوق ۱۰۱۱ که می‌زنم، گوسفندا هم خودشون صف می‌کشن!",
        "اگه بنزین کم آوردی، پمپ بنزین کنار جاده همیشه رفیقمونه!",
        "داداش سبیل فقط برای قشنگی نیست، تعادل کامیون رو نگه می‌داره!"
    )

    fun truckById(id: String): TruckSpec = trucks.firstOrNull { it.id == id } ?: trucks.first()
    fun cityById(id: String): IranCity = cities.firstOrNull { it.id == id } ?: cities.first()
    fun cargoById(id: String): CargoContract = cargos.firstOrNull { it.id == id } ?: cargos.first()
    fun storyStage(number: Int): StoryStage = storyStages.firstOrNull { it.stageNumber == number } ?: storyStages.first()
}
