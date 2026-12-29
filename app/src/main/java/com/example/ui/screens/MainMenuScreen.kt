package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.TruckStateEntity
import com.example.game.model.CharacterId
import com.example.game.model.GameCatalog
import com.example.game.model.GameRoute
import com.example.game.ui.TruckShowcaseCanvas
import com.example.ui.components.CoinBadge
import com.example.ui.components.DialogueBubbleCard
import com.example.ui.components.NaserPrimaryButton
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BenzAmber
import com.example.ui.theme.BenzAmberDark
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.ZagrosTerracotta

@Composable
fun MainMenuScreen(
    profile: PlayerProfileEntity,
    trucks: List<TruckStateEntity>,
    naserQuoteIndex: Int,
    onNextQuote: () -> Unit,
    onStartGame: () -> Unit,
    onNavigate: (GameRoute) -> Unit
) {
    val selectedTruckSpec = GameCatalog.truckById(profile.selectedTruckId)
    val selectedTruckState = trucks.firstOrNull { it.truckId == profile.selectedTruckId }
    val activeCargo = profile.activeCargoId?.let { GameCatalog.cargoById(it) }
    val quote = GameCatalog.naserQuotes[naserQuoteIndex % GameCatalog.naserQuotes.size]

    val infiniteTransition = rememberInfiniteTransition(label = "garage_idle")
    val engineBob by infiniteTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(380, easing = LinearEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val exhaustPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "exhaust"
    )

    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Warm sunlit Iranian garage background image
        val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_garage_hero) else null
        AsyncImage(
            model = R.drawable.img_garage_hero,
            contentDescription = "گاراژ ایرانی ناصر شوفر",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Warm atmospheric readability gradient + golden hour sun bloom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x990D1B2A),
                            Color(0x330D1B2A),
                            Color(0xE60B1928)
                        )
                    )
                )
        )
        // Floating golden sunlit dust motes across garage courtyard
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 16) {
                val fx = ((i * 61 + exhaustPhase * 6f) % 100f) / 100f
                val fy = ((i * 37 + kotlin.math.sin(exhaustPhase + i) * 4f + 100f) % 100f) / 100f
                drawCircle(
                    color = Color(0xFFFFE599).copy(alpha = 0.16f + (i % 3) * 0.08f),
                    radius = (2f + (i % 4) * 1.4f),
                    center = androidx.compose.ui.geometry.Offset(fx * w, fy * h)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar: Title + Level + Coin Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (profile.barbariFounded) "باربری ناصر شوفر" else "ناصر شوفر",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SaffronGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "سطح ${profile.level.toPersianDigits()} • ${GameCatalog.cityById(profile.currentCityId).nameFa} • ${selectedTruckSpec.nameFa}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFDE68A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                CoinBadge(
                    coins = profile.coins,
                    onClick = { onNavigate(GameRoute.COIN_STORE) },
                    modifier = Modifier.testTag("menu_coin_badge")
                )
            }

            // Hero interactive garage truck stage with overhead spotlight & glossy floor
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0x550A1826),
                border = BorderStroke(2.dp, Brush.horizontalGradient(listOf(PersianTurquoise, SaffronGold, BenzAmberDark))),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .clickable { onNavigate(GameRoute.GARAGE) }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Overhead warm garage spotlight radial glow
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0x55FDE68A), Color(0x110E7C7B), Color.Transparent),
                                    radius = 520f
                                )
                            )
                    )
                    TruckShowcaseCanvas(
                        spec = selectedTruckSpec,
                        colorIndex = selectedTruckState?.colorIndex ?: selectedTruckSpec.defaultColorIndex,
                        wheelIndex = selectedTruckState?.wheelStyleIndex ?: 0,
                        wheelSpinRad = exhaustPhase,
                        bobOffset = engineBob,
                        cargoCategory = activeCargo?.category,
                        headlightsOn = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LapisNavy.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = selectedTruckSpec.nameFa,
                            style = MaterialTheme.typography.labelMedium,
                            color = SaffronGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (activeCargo != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PersianTurquoise.copy(alpha = 0.92f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "بار فعال: ${activeCargo.category.labelFa}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    // Showroom metallic floor sheen accent strip
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, PersianTurquoise, SaffronGold, PersianTurquoise, Color.Transparent)
                                )
                            )
                    )
                }
            }

            // 2D Cartoon Naser Shofer Dialogue Bubble (tap for humor!)
            DialogueBubbleCard(
                speaker = CharacterId.NASER,
                text = quote,
                onTapNext = onNextQuote,
                modifier = Modifier.testTag("naser_dialogue_card")
            )

            // Primary CTAs: شروع بازی & ادامه داستان
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                NaserPrimaryButton(
                    text = "شروع بازی",
                    icon = Icons.Filled.PlayArrow,
                    containerColor = BenzAmberDark,
                    onClick = onStartGame,
                    modifier = Modifier
                        .weight(1.15f)
                        .testTag("btn_start_game")
                )
                NaserPrimaryButton(
                    text = "ادامه داستان",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    containerColor = PersianTurquoise,
                    onClick = { onNavigate(GameRoute.STORY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_continue_story")
                )
            }

            // Remaining 7 Requested Menu Tiles in crisp 2-column grid
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MenuTileCard(
                    title = "بازار بار",
                    subtitle = "${GameCatalog.cargos.size.toPersianDigits()} سفارش فعال",
                    icon = Icons.Filled.LocalShipping,
                    accent = ZagrosTerracotta,
                    onClick = { onNavigate(GameRoute.CARGO_MARKET) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_cargo_market")
                )
                MenuTileCard(
                    title = "گاراژ",
                    subtitle = "${trucks.count { it.owned }.toPersianDigits()} از ${GameCatalog.trucks.size.toPersianDigits()} کامیون",
                    icon = Icons.Filled.Garage,
                    accent = PersianTurquoise,
                    onClick = { onNavigate(GameRoute.GARAGE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_garage")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MenuTileCard(
                    title = "ارتقای کامیون",
                    subtitle = "موتور، رنگ و چرخ",
                    icon = Icons.Filled.Build,
                    accent = BenzAmberDark,
                    onClick = { onNavigate(GameRoute.UPGRADE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_upgrade")
                )
                MenuTileCard(
                    title = "نقشه ایران",
                    subtitle = "${GameCatalog.cities.size.toPersianDigits()} شهر و جاده",
                    icon = Icons.Filled.Map,
                    accent = Color(0xFF0284C7),
                    onClick = { onNavigate(GameRoute.IRAN_MAP) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_iran_map")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MenuTileCard(
                    title = "مأموریت‌های روزانه",
                    subtitle = "جایزه و سکه روزانه",
                    icon = Icons.Filled.EmojiEvents,
                    accent = Color(0xFF15803D),
                    onClick = { onNavigate(GameRoute.DAILY_MISSIONS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_daily_missions")
                )
                MenuTileCard(
                    title = "فروشگاه سکه",
                    subtitle = "بسته‌های کافه‌بازار",
                    icon = Icons.Filled.Storefront,
                    accent = Color(0xFFB45309),
                    onClick = { onNavigate(GameRoute.COIN_STORE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_coin_store")
                )
            }

            // Full-width Settings Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = LapisNavy.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, Color(0x55FFFFFF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { onNavigate(GameRoute.SETTINGS) }
                    .testTag("btn_settings")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = "تنظیمات", tint = SaffronGold, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "تنظیمات گرافیک، موسیقی و فرمان",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun MenuTileCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xEEFFFBF0),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.4f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .heightIn(min = 76.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f))
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = LapisNavy,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF6B5B4B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
