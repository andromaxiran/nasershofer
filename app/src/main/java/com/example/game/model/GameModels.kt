package com.example.game.model

import androidx.compose.ui.graphics.Color

enum class GameRoute {
    MAIN_MENU,
    DRIVING,
    CARGO_MARKET,
    GARAGE,
    UPGRADE,
    IRAN_MAP,
    STORY,
    DAILY_MISSIONS,
    COIN_STORE,
    SETTINGS
}

enum class CameraMode(val labelFa: String) {
    THIRD_PERSON("سوم‌شخص"),
    CABIN("کابین"),
    FREE("دوربین آزاد")
}

enum class DriveGear(val labelFa: String, val code: String) {
    FORWARD("جلو", "D"),
    NEUTRAL("خلاص", "N"),
    REVERSE("عقب", "R")
}

enum class WeatherType(val labelFa: String) {
    SUNNY("آفتابی"),
    DUSTY("گردوغبار"),
    CLOUDY("ابری"),
    SNOWY("برفی")
}

enum class RoadBiome(
    val labelFa: String,
    val subtitleFa: String,
    val representativeCityId: String,
    val curveIntensity: Float,
    val hillIntensity: Float,
    val accentColor: Color,
    val defaultWeather: WeatherType
) {
    DESERT_HIGHWAY(
        labelFa = "کویر مرکزی",
        subtitleFa = "تپه‌های شنی، بادگیر یزد و پیچ‌های آرام",
        representativeCityId = "yazd",
        curveIntensity = 0.72f,
        hillIntensity = 0.65f,
        accentColor = Color(0xFFD97706),
        defaultWeather = WeatherType.DUSTY
    ),
    NORTH_FOREST(
        labelFa = "جنگل‌های شمال",
        subtitleFa = "جاده چالوس، درختان بلند و پیچ‌های سبز",
        representativeCityId = "chalous",
        curveIntensity = 1.25f,
        hillIntensity = 1.05f,
        accentColor = Color(0xFF15803D),
        defaultWeather = WeatherType.CLOUDY
    ),
    ZAGROS_MOUNTAIN(
        labelFa = "کوهستان زاگرس",
        subtitleFa = "سربالایی تند، گردنه و کوه‌های برفی",
        representativeCityId = "hamedan",
        curveIntensity = 1.38f,
        hillIntensity = 1.42f,
        accentColor = Color(0xFF475569),
        defaultWeather = WeatherType.CLOUDY
    ),
    PERSIAN_GULF_COAST(
        labelFa = "ساحل خلیج فارس",
        subtitleFa = "دریای آبی، نخلستان و نسیم جنوب",
        representativeCityId = "bandar_abbas",
        curveIntensity = 0.90f,
        hillIntensity = 0.48f,
        accentColor = Color(0xFF0284C7),
        defaultWeather = WeatherType.SUNNY
    ),
    CANYON_PASS(
        labelFa = "دره سرخ کرمان",
        subtitleFa = "صخره‌های بلند، سربالایی و سرپایینی",
        representativeCityId = "kerman",
        curveIntensity = 1.15f,
        hillIntensity = 1.32f,
        accentColor = Color(0xFFB45309),
        defaultWeather = WeatherType.SUNNY
    ),
    SNOW_PASS(
        labelFa = "گردنه برفی اردبیل",
        subtitleFa = "قله‌های سفید، برف‌ریزش و پیچ‌های زمستانی",
        representativeCityId = "ardabil",
        curveIntensity = 1.30f,
        hillIntensity = 1.36f,
        accentColor = Color(0xFF38BDF8),
        defaultWeather = WeatherType.SNOWY
    )
}

enum class CharacterId(val displayName: String, val roleTitle: String) {
    NASER("ناصر شوفر", "راننده افسانه‌ای"),
    MECHANIC("اکبر", "مکانیک گاراژ"),
    CARGO_BOSS("رحمان", "صاحب باربری"),
    CUSTOMER("خانم و آقای رضایی", "مشتری خوش‌قول"),
    TRUCK_DRIVER("رضا ترک‌سوار", "راننده پیشکسوت"),
    SHEPHERD("عمو حسن", "چوپان روستا"),
    SHOPKEEPER("آقا مهدی", "فروشنده مغازه")
}

enum class CargoCategory(val labelFa: String, val badgeColor: Color) {
    WATERMELON("هندوانه", Color(0xFF16A34A)),
    CEMENT("سیمان", Color(0xFF64748B)),
    BRICK("آجر", Color(0xFFC2410C)),
    STEEL("آهن‌آلات", Color(0xFF334155)),
    AGRICULTURE("محصولات کشاورزی", Color(0xFF65A30D)),
    FUEL("سوخت", Color(0xFFD97706)),
    MINERAL("بار معدنی", Color(0xFF57534E)),
    APPLIANCES("لوازم خانگی", Color(0xFF0E7C7B)),
    LIVESTOCK("دام و محصولات روستایی", Color(0xFF92400E))
}

data class TruckSpec(
    val id: String,
    val nameFa: String,
    val subtitleFa: String,
    val priceCoins: Int,
    val baseMaxSpeedKmh: Float,
    val baseAccel: Float,
    val baseBraking: Float,
    val baseFuelTank: Float,
    val maxCargoTons: Int,
    val baseHandling: Float,
    val bodyStyle: TruckBodyStyle,
    val defaultColorIndex: Int = 0
)

enum class TruckBodyStyle {
    BENZ_1924,
    BENZ_10_TON,
    VOLVO_FH,
    SCANIA,
    KAMAZ,
    MINI_TRUCK
}

data class TruckColorOption(
    val nameFa: String,
    val primary: Color,
    val accent: Color
)

data class WheelOption(
    val nameFa: String,
    val priceCoins: Int,
    val rimColor: Color,
    val gripBonus: Float
)

data class IranCity(
    val id: String,
    val nameFa: String,
    val regionFa: String,
    val mapX: Float, // 0..1 normalized
    val mapY: Float, // 0..1 normalized
    val weather: WeatherType,
    val descriptionFa: String,
    val unlockStage: Int,
    val biome: RoadBiome = RoadBiome.DESERT_HIGHWAY
)

data class CargoContract(
    val id: String,
    val titleFa: String,
    val category: CargoCategory,
    val fromCityId: String,
    val toCityId: String,
    val distanceKm: Int,
    val weightTons: Int,
    val payoutCoins: Int,
    val xpReward: Int,
    val fragile: Boolean = false,
    val customerId: CharacterId = CharacterId.CARGO_BOSS,
    val briefFa: String
)

data class StoryStage(
    val stageNumber: Int,
    val titleFa: String,
    val subtitleFa: String,
    val fromCityId: String,
    val toCityId: String,
    val cargoId: String,
    val speakerId: CharacterId,
    val introDialogueFa: String,
    val outroDialogueFa: String,
    val rewardCoins: Int,
    val requiresUpgrade: Boolean = false,
    val requiresNewTruck: Boolean = false,
    val foundsBarbari: Boolean = false
)

data class DailyMission(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val target: Int,
    val rewardCoins: Int,
    val iconName: String
)

data class CoinPackage(
    val productId: String,
    val titleFa: String,
    val coins: Int,
    val bonusCoins: Int,
    val priceToman: Int,
    val popular: Boolean = false,
    val bestValue: Boolean = false
)

data class DialogueState(
    val speaker: CharacterId,
    val text: String
)

data class DeliverySummary(
    val cargoTitle: String,
    val fromCityName: String,
    val toCityName: String,
    val basePayout: Int,
    val damagePenalty: Int,
    val timeBonus: Int,
    val storyBonus: Int,
    val totalPayout: Int,
    val damagePercent: Int,
    val distanceKm: Int,
    val newStageUnlocked: Int?,
    val rivalWon: Boolean = false,
    val rivalBonus: Int = 0,
    val policeFines: Int = 0,
    val roadCoinsCollected: Int = 0,
    val roadCoinBonus: Int = 0
)
