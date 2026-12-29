package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.RahmanExchange
import com.example.data.local.DeliveryHistoryEntity
import com.example.data.local.PlayerProfileEntity
import com.example.game.model.CargoCategory
import com.example.game.model.CargoContract
import com.example.game.model.CharacterId
import com.example.game.model.GameCatalog
import com.example.game.ui.CharacterAvatar
import com.example.ui.components.DialogueBubbleCard
import com.example.ui.components.NaserPrimaryButton
import com.example.ui.components.RahmanCargoOfferOverlay
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BenzAmberDark
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmCreamCard

@Composable
fun CargoMarketScreen(
    profile: PlayerProfileEntity,
    deliveries: List<DeliveryHistoryEntity>,
    onAcceptAndDrive: (CargoContract) -> Unit,
    onRejectCargo: () -> Unit,
    onPlayRahmanExchange: ((Boolean) -> Unit) -> RahmanExchange,
    onOpenCoinStore: () -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<CargoCategory?>(null) }
    var pendingCargo by remember { mutableStateOf<CargoContract?>(null) }
    var activeExchange by remember { mutableStateOf<RahmanExchange?>(null) }
    var naserSpeaking by remember { mutableStateOf(false) }

    BackHandler {
        if (pendingCargo != null) {
            pendingCargo = null
            activeExchange = null
        } else {
            onBack()
        }
    }

    val selectedTruck = GameCatalog.truckById(profile.selectedTruckId)
    val filteredCargos = remember(selectedCategory) {
        if (selectedCategory == null) GameCatalog.cargos
        else GameCatalog.cargos.filter { it.category == selectedCategory }
    }

    val triggerOffer: (CargoContract) -> Unit = { cargo ->
        pendingCargo = cargo
        naserSpeaking = false
        activeExchange = onPlayRahmanExchange { isNaser -> naserSpeaking = isNaser }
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
            title = "بازار بار ایران",
            coins = profile.coins,
            onBack = onBack,
            onCoinsClick = onOpenCoinStore
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                DialogueBubbleCard(
                    speaker = CharacterId.CARGO_BOSS,
                    text = "سلام ناصر! بارهای تازه امروز روی میزن. ظرفیت ${selectedTruck.nameFa} الان ${selectedTruck.maxCargoTons.toPersianDigits()} تن هست."
                )
            }

            // Active order banner if any
            if (profile.activeCargoId != null) {
                val active = GameCatalog.cargoById(profile.activeCargoId)
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PersianTurquoise.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, PersianTurquoise),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            CharacterAvatar(characterId = CharacterId.CARGO_BOSS, size = 44.dp, borderColor = PersianTurquoise)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("سفارش فعال: ${active.titleFa}", style = MaterialTheme.typography.titleSmall, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    "${GameCatalog.cityById(active.fromCityId).nameFa} ← ${GameCatalog.cityById(active.toCityId).nameFa}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PersianTurquoise
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = onRejectCargo, modifier = Modifier.heightIn(min = 48.dp)) {
                                    Icon(Icons.Filled.Close, contentDescription = "رد بار", tint = DangerRed, modifier = Modifier.size(18.dp))
                                }
                                NaserPrimaryButton(
                                    text = "حرکت",
                                    containerColor = SuccessGreen,
                                    onClick = { triggerOffer(active) }
                                )
                            }
                        }
                    }
                }
            }

            // Category chips
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("همه بارها") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = LapisNavy, selectedLabelColor = Color.White),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    CargoCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.labelFa) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = cat.badgeColor, selectedLabelColor = Color.White),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            items(filteredCargos, key = { it.id }) { cargo ->
                val from = GameCatalog.cityById(cargo.fromCityId)
                val to = GameCatalog.cityById(cargo.toCityId)
                val heavyWarning = cargo.weightTons > selectedTruck.maxCargoTons
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = WarmCreamCard,
                    border = BorderStroke(1.5.dp, cargo.category.badgeColor.copy(alpha = 0.45f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cargo_card_${cargo.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CharacterAvatar(characterId = CharacterId.CARGO_BOSS, size = 48.dp, borderColor = cargo.category.badgeColor)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cargo.titleFa, style = MaterialTheme.typography.titleMedium, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    "${from.nameFa} ← ${to.nameFa} • ${cargo.category.labelFa}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PersianTurquoise,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SaffronGold.copy(alpha = 0.25f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = BenzAmberDark, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(cargo.payoutCoins.toPersianDigits(), style = MaterialTheme.typography.labelLarge, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }

                        Text(cargo.briefFa, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF57534E))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            StatPill(Icons.Filled.Route, "${cargo.distanceKm.toPersianDigits()} کیلومتر")
                            StatPill(Icons.Filled.Scale, "${cargo.weightTons.toPersianDigits()} / ${selectedTruck.maxCargoTons.toPersianDigits()} تن", tint = if (heavyWarning) DangerRed else LapisNavy)
                            if (cargo.fragile) {
                                StatPill(Icons.Filled.Warning, "حساس", tint = DangerRed)
                            }
                        }

                        // Weight vs truck capacity ratio bar
                        val loadRatio = (cargo.weightTons.toFloat() / selectedTruck.maxCargoTons.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                            LinearProgressIndicator(
                                progress = { loadRatio },
                                color = when {
                                    heavyWarning -> DangerRed
                                    loadRatio > 0.8f -> BenzAmberDark
                                    else -> SuccessGreen
                                },
                                trackColor = Color(0xFFE7DAC2),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            if (heavyWarning) {
                                Text(
                                    text = "توجه: وزن بار از ظرفیت پیشنهادی ${selectedTruck.nameFa} بیشتر است!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DangerRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            NaserPrimaryButton(
                                text = "قبول بار و حرکت",
                                icon = Icons.Filled.LocalShipping,
                                containerColor = if (heavyWarning) Color(0xFFD97706) else PersianTurquoise,
                                onClick = { triggerOffer(cargo) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("accept_${cargo.id}")
                            )
                        }
                    }
                }
            }

            if (deliveries.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "تاریخچه تحویل‌های اخیر",
                        style = MaterialTheme.typography.titleMedium,
                        color = LapisNavy,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                items(deliveries.take(5)) { d ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF2E2C4),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Column {
                                Text(d.cargoTitle, style = MaterialTheme.typography.titleSmall, color = LapisNavy, fontWeight = FontWeight.Bold)
                                Text("${d.fromCity} ← ${d.toCity} • آسیب ${d.damagePercent.toPersianDigits()}٪", style = MaterialTheme.typography.labelSmall, color = Color(0xFF5C4B38))
                            }
                            Text("+${d.payoutCoins.toPersianDigits()} سکه", style = MaterialTheme.typography.labelLarge, color = SuccessGreen, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
        }

        val offerCargo = pendingCargo
        val offerExchange = activeExchange
        if (offerCargo != null && offerExchange != null) {
            RahmanCargoOfferOverlay(
                cargo = offerCargo,
                exchange = offerExchange,
                naserSpeaking = naserSpeaking,
                onReplay = {
                    naserSpeaking = false
                    activeExchange = onPlayRahmanExchange { isNaser -> naserSpeaking = isNaser }
                },
                onConfirmStart = {
                    pendingCargo = null
                    activeExchange = null
                    onAcceptAndDrive(offerCargo)
                },
                onDismiss = {
                    pendingCargo = null
                    activeExchange = null
                }
            )
        }
    }
}

@Composable
private fun StatPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, tint: Color = LapisNavy) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = tint, fontWeight = FontWeight.SemiBold)
    }
}
