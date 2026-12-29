package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.MechanicExchange
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.TruckStateEntity
import com.example.game.model.CargoCategory
import com.example.game.model.CharacterId
import com.example.game.model.GameCatalog
import com.example.game.ui.TruckShowcaseCanvas
import com.example.ui.components.DialogueBubbleCard
import com.example.ui.components.MechanicRepairOverlay
import com.example.ui.components.NaserPrimaryButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BenzAmber
import com.example.ui.theme.BenzAmberDark
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmCreamCard

@Composable
fun GarageUpgradeScreen(
    initialTab: Int,
    profile: PlayerProfileEntity,
    trucks: List<TruckStateEntity>,
    onSelectTruck: (String) -> Unit,
    onBuyTruck: (String) -> Unit,
    onUpgradePart: (String, String) -> Unit,
    onChangeColor: (String, Int) -> Unit,
    onChangeWheel: (String, Int) -> Unit,
    onRepairTruck: () -> Unit,
    onRefuelTruck: () -> Unit,
    onPlayMechanicExchange: ((Boolean) -> Unit) -> MechanicExchange,
    onOpenCoinStore: () -> Unit,
    onBack: () -> Unit
) {
    var tabIndex by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var mechanicExchange by remember { mutableStateOf<MechanicExchange?>(null) }
    var naserSpeakingToMechanic by remember { mutableStateOf(false) }
    var previewCargo by remember { mutableStateOf(CargoCategory.WATERMELON) }

    BackHandler {
        if (mechanicExchange != null) {
            mechanicExchange = null
        } else {
            onBack()
        }
    }

    val activeTruckState = trucks.firstOrNull { it.truckId == profile.selectedTruckId }
    val activeSpec = GameCatalog.truckById(profile.selectedTruckId)
    val maxFuel = activeSpec.baseFuelTank + ((activeTruckState?.tankLevel ?: 1) - 1) * 20f

    val triggerMechanicTalk: () -> Unit = {
        naserSpeakingToMechanic = false
        mechanicExchange = onPlayMechanicExchange { isNaser -> naserSpeakingToMechanic = isNaser }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
        ScreenTopBar(
            title = if (tabIndex == 0) "گاراژ کامیون‌ها" else "ارتقا و تیونینگ",
            coins = profile.coins,
            onBack = onBack,
            onCoinsClick = onOpenCoinStore
        )

        // Live Interactive Iranian Truck Showroom Stage
        val showroomTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "showroom")
        val showroomSpin by showroomTransition.animateFloat(
            initialValue = 0f,
            targetValue = 20f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                androidx.compose.animation.core.tween(8500, easing = androidx.compose.animation.core.LinearEasing),
                androidx.compose.animation.core.RepeatMode.Restart
            ),
            label = "showroom_spin"
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(198.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFF0A1624), LapisNavy, Color(0xFF1F3B54))))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0x55FDE68A), Color(0x180E7C7B), Color.Transparent),
                            radius = 520f
                        )
                    )
            )
            TruckShowcaseCanvas(
                spec = activeSpec,
                colorIndex = activeTruckState?.colorIndex ?: activeSpec.defaultColorIndex,
                wheelIndex = activeTruckState?.wheelStyleIndex ?: 0,
                wheelSpinRad = showroomSpin,
                cargoCategory = previewCargo,
                headlightsOn = true,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xCC0B1928),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = "${activeSpec.nameFa} • ظرفیت ${activeSpec.maxCargoTons.toPersianDigits()} تن",
                    style = MaterialTheme.typography.labelMedium,
                    color = SaffronGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SuccessGreen,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onRefuelTruck)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Icon(Icons.Filled.LocalGasStation, contentDescription = "سوخت", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "سوخت ${(((activeTruckState?.currentFuel ?: maxFuel) / maxFuel) * 100).toInt().toPersianDigits()}٪",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BenzAmberDark,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable {
                            onRepairTruck()
                            triggerMechanicTalk()
                        }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Icon(Icons.Filled.Build, contentDescription = "تعمیر", tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "تعمیر (آسیب ${(activeTruckState?.currentDamage ?: 0f).toInt().toPersianDigits()}٪)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Live cargo load preview strip under showroom stage
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F2134))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = "پیش‌نمایش بار:",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
                fontWeight = FontWeight.Bold
            )
            CargoCategory.entries.forEach { cat ->
                val isSel = previewCargo == cat
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSel) cat.badgeColor else Color(0x33FFFFFF),
                    border = BorderStroke(1.dp, if (isSel) Color.White else Color.Transparent),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable { previewCargo = cat }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(
                            text = cat.labelFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = WarmCreamCard,
            contentColor = LapisNavy
        ) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("کامیون‌ها", fontWeight = FontWeight.Bold) })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("ارتقای فنی", fontWeight = FontWeight.Bold) })
            Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("رنگ و چرخ", fontWeight = FontWeight.Bold) })
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when (tabIndex) {
                0 -> {
                    item {
                        DialogueBubbleCard(
                            speaker = CharacterId.TRUCK_DRIVER,
                            text = "هر کامیون یه شخصیت داره داداش! از بنز ۱۹۲۴ قدیمی تا اسکانیا لوکس همشون آماده جاده‌ان."
                        )
                    }
                    items(GameCatalog.trucks, key = { it.id }) { spec ->
                        val state = trucks.firstOrNull { it.truckId == spec.id }
                        val owned = state?.owned == true
                        val selected = profile.selectedTruckId == spec.id
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = WarmCreamCard,
                            border = BorderStroke(if (selected) 2.5.dp else 1.2.dp, if (selected) PersianTurquoise else Color(0xFFD5B88E)),
                            shadowElevation = 3.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(spec.nameFa, style = MaterialTheme.typography.titleMedium, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                                        Text(spec.subtitleFa, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF5C4B38))
                                    }
                                    if (selected) {
                                        Surface(shape = RoundedCornerShape(50), color = PersianTurquoise) {
                                            Text("انتخاب شده", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                        }
                                    }
                                }

                                TruckShowcaseCanvas(
                                    spec = spec,
                                    colorIndex = state?.colorIndex ?: spec.defaultColorIndex,
                                    wheelIndex = state?.wheelStyleIndex ?: 0,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(86.dp)
                                )

                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("سرعت: ${spec.baseMaxSpeedKmh.toInt().toPersianDigits()} km/h", style = MaterialTheme.typography.labelMedium, color = LapisNavy)
                                    Text("ظرفیت: ${spec.maxCargoTons.toPersianDigits()} تن", style = MaterialTheme.typography.labelMedium, color = LapisNavy)
                                    Text("باک: ${spec.baseFuelTank.toInt().toPersianDigits()} لیتر", style = MaterialTheme.typography.labelMedium, color = LapisNavy)
                                }

                                when {
                                    selected -> Unit
                                    owned -> NaserPrimaryButton(
                                        text = "انتخاب برای رانندگی",
                                        containerColor = PersianTurquoise,
                                        onClick = { onSelectTruck(spec.id) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    else -> NaserPrimaryButton(
                                        text = "خرید با ${spec.priceCoins.toPersianDigits()} سکه",
                                        containerColor = BenzAmberDark,
                                        enabled = profile.coins >= spec.priceCoins,
                                        onClick = { onBuyTruck(spec.id) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        DialogueBubbleCard(
                            speaker = CharacterId.MECHANIC,
                            text = "اکبر مکانیک اینجاست! موتور و ترمز رو ارتقا بده تا تو گردنه‌های ایران هیچ‌کس به گرد پات نرسه.",
                            modifier = Modifier.clickable { triggerMechanicTalk() }
                        )
                    }
                    val engineLv = activeTruckState?.engineLevel ?: 1
                    val tankLv = activeTruckState?.tankLevel ?: 1
                    val brakeLv = activeTruckState?.brakeLevel ?: 1
                    val bodyLv = activeTruckState?.bodyLevel ?: 1
                    item {
                        UpgradePartCard("موتور و قدرت کشش", "افزایش حداکثر سرعت، شتاب و کاهش مصرف سوخت", engineLv, Icons.Filled.Speed) {
                            onUpgradePart(profile.selectedTruckId, "engine")
                        }
                    }
                    item {
                        UpgradePartCard("باک سوخت بزرگ‌تر", "افزایش ۲۰ لیتری ظرفیت سوخت در هر سطح", tankLv, Icons.Filled.LocalGasStation) {
                            onUpgradePart(profile.selectedTruckId, "tank")
                        }
                    }
                    item {
                        UpgradePartCard("سیستم ترمز و کنترل", "قدرت ترمزگیری بهتر در سراشیبی و برخورد با گوسفندان", brakeLv, Icons.Filled.Build) {
                            onUpgradePart(profile.selectedTruckId, "brake")
                        }
                    }
                    item {
                        UpgradePartCard("شاسی و بدنه مقاوم", "کاهش خسارت ناشی از چاله‌ها و تصادفات", bodyLv, Icons.Filled.Build) {
                            onUpgradePart(profile.selectedTruckId, "body")
                        }
                    }
                }

                2 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = WarmCreamCard,
                            border = BorderStroke(1.dp, Color(0xFFD5B88E)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Palette, contentDescription = null, tint = BenzAmberDark)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("رنگ‌آمیزی بدنه (۹۰ سکه)", style = MaterialTheme.typography.titleMedium, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                                }
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    GameCatalog.truckColors.forEachIndexed { idx, opt ->
                                        val isCurrent = (activeTruckState?.colorIndex ?: 0) == idx
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(opt.primary)
                                                .border(if (isCurrent) 3.5.dp else 1.5.dp, if (isCurrent) LapisNavy else Color.White, CircleShape)
                                                .clickable { onChangeColor(profile.selectedTruckId, idx) }
                                        ) {
                                            if (isCurrent) {
                                                Icon(Icons.Filled.Check, contentDescription = opt.nameFa, tint = if (idx == 4) LapisNavy else Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("تعویض رینگ و چرخ", style = MaterialTheme.typography.titleMedium, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                    }

                    items(GameCatalog.wheelOptions.indices.toList()) { idx ->
                        val w = GameCatalog.wheelOptions[idx]
                        val isCurrent = (activeTruckState?.wheelStyleIndex ?: 0) == idx
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = WarmCreamCard,
                            border = BorderStroke(if (isCurrent) 2.dp else 1.dp, if (isCurrent) PersianTurquoise else Color(0xFFD5B88E)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF1F2937))
                                            .border(6.dp, w.rimColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(w.nameFa, style = MaterialTheme.typography.titleSmall, color = LapisNavy, fontWeight = FontWeight.Bold)
                                        Text("فرمان‌پذیری +${(w.gripBonus * 100).toInt().toPersianDigits()}٪", style = MaterialTheme.typography.labelSmall, color = PersianTurquoise)
                                    }
                                }
                                if (isCurrent) {
                                    Text("فعال", style = MaterialTheme.typography.labelLarge, color = PersianTurquoise, fontWeight = FontWeight.ExtraBold)
                                } else {
                                    NaserPrimaryButton(
                                        text = if (w.priceCoins == 0) "رایگان" else "${w.priceCoins.toPersianDigits()} سکه",
                                        containerColor = BenzAmberDark,
                                        onClick = { onChangeWheel(profile.selectedTruckId, idx) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        val currentMechanicEx = mechanicExchange
        if (currentMechanicEx != null) {
            MechanicRepairOverlay(
                exchange = currentMechanicEx,
                naserSpeaking = naserSpeakingToMechanic,
                onReplay = { triggerMechanicTalk() },
                onDismiss = { mechanicExchange = null }
            )
        }
    }
}

@Composable
private fun UpgradePartCard(
    title: String,
    description: String,
    level: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onUpgrade: () -> Unit
) {
    val cost = level * 240
    val maxed = level >= 5
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = WarmCreamCard,
        border = BorderStroke(1.2.dp, Color(0xFFD5B88E)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(icon, contentDescription = null, tint = BenzAmberDark, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                        Text(description, style = MaterialTheme.typography.labelSmall, color = Color(0xFF5C4B38))
                    }
                }
                Text("سطح ${level.toPersianDigits()}/۵", style = MaterialTheme.typography.labelLarge, color = PersianTurquoise, fontWeight = FontWeight.ExtraBold)
            }
            LinearProgressIndicator(
                progress = { level / 5f },
                color = BenzAmber,
                trackColor = Color(0xFFE5D5B7),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )
            NaserPrimaryButton(
                text = if (maxed) "حداکثر سطح" else "ارتقا با ${cost.toPersianDigits()} سکه",
                enabled = !maxed,
                containerColor = if (maxed) Color.Gray else PersianTurquoise,
                onClick = onUpgrade,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
