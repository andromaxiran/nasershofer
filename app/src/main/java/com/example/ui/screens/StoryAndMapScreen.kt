package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.game.model.GameCatalog
import com.example.game.model.RoadBiome
import com.example.game.model.StoryStage
import com.example.ui.components.DialogueBubbleCard
import com.example.ui.components.NaserPrimaryButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.StoryIllustrationCard
import com.example.ui.components.StorySceneOverlay
import com.example.ui.components.storyIllustrationRes
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BenzAmber
import com.example.ui.theme.BenzAmberDark
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmCreamCard
import kotlin.math.roundToInt

@Composable
fun StoryScreen(
    profile: PlayerProfileEntity,
    onPlayStage: (Int) -> Unit,
    onOpenCoinStore: () -> Unit,
    onBack: () -> Unit
) {
    var previewStage by remember { mutableStateOf<StoryStage?>(null) }

    BackHandler(onBack = {
        if (previewStage != null) previewStage = null else onBack()
    })

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCream)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScreenTopBar(
                title = "داستان ناصر شوفر",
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
                    StoryIllustrationCard(
                        imageRes = R.drawable.img_story_khavar_naser,
                        contentDescription = "ناصر شوفر با خاور بنز زرد",
                        badgeText = "قصه مصور",
                        captionTitle = "داستان ناصر شوفر و خاور بنز",
                        captionSubtitle = "مرحله فعلی: ${profile.storyStageUnlocked.toPersianDigits()} از ۷ • برای دیدن قصه روی مراحل بزن",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(215.dp)
                            .clickable {
                                previewStage = GameCatalog.storyStage(profile.storyStageUnlocked)
                            }
                    )
                }

            items(GameCatalog.storyStages, key = { it.stageNumber }) { stage ->
                val unlocked = stage.stageNumber <= profile.storyStageUnlocked
                val completed = stage.stageNumber < profile.storyStageUnlocked
                val from = GameCatalog.cityById(stage.fromCityId).nameFa
                val to = GameCatalog.cityById(stage.toCityId).nameFa

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (unlocked) WarmCreamCard else Color(0xFFEDE0C8),
                    border = BorderStroke(
                        if (stage.stageNumber == profile.storyStageUnlocked) 2.5.dp else 1.2.dp,
                        when {
                            completed -> SuccessGreen
                            unlocked -> BenzAmber
                            else -> Color(0xFFCBB692)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (completed) SuccessGreen else if (unlocked) BenzAmberDark else Color.Gray)
                                ) {
                                    when {
                                        completed -> Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                        !unlocked -> Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        else -> Text(stage.stageNumber.toPersianDigits(), color = Color.White, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("مرحله ${stage.stageNumber.toPersianDigits()}: ${stage.titleFa}", style = MaterialTheme.typography.titleSmall, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                                    Text("$from ← $to • پاداش ${stage.rewardCoins.toPersianDigits()} سکه", style = MaterialTheme.typography.labelSmall, color = PersianTurquoise, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (unlocked) {
                            StoryIllustrationCard(
                                imageRes = storyIllustrationRes(stage.stageNumber),
                                contentDescription = stage.titleFa,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(126.dp)
                                    .clickable { previewStage = stage }
                            )
                            DialogueBubbleCard(speaker = stage.speakerId, text = stage.introDialogueFa)
                            NaserPrimaryButton(
                                text = if (completed) "تکرار این مرحله" else "شروع مرحله ${stage.stageNumber.toPersianDigits()}",
                                icon = Icons.Filled.PlayArrow,
                                containerColor = if (completed) PersianTurquoise else BenzAmberDark,
                                onClick = { onPlayStage(stage.stageNumber) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(stage.subtitleFa, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF78716C))
                        }
                    }
                }
            }
        }
        }

        val activePreview = previewStage
        if (activePreview != null) {
            StorySceneOverlay(
                stage = activePreview,
                buttonText = "شروع مرحله ${activePreview.stageNumber.toPersianDigits()}",
                onContinue = {
                    previewStage = null
                    onPlayStage(activePreview.stageNumber)
                },
                onDismiss = { previewStage = null }
            )
        }
    }
}

@Composable
fun IranMapScreen(
    profile: PlayerProfileEntity,
    onSelectCityDrive: (String) -> Unit,
    onOpenCoinStore: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedCityId by remember { mutableStateOf(profile.currentCityId) }
    val selectedCity = GameCatalog.cityById(selectedCityId)
    val routeEdges = remember {
        listOf(
            "tabriz" to "ardabil", "ardabil" to "rasht", "rasht" to "chalous",
            "chalous" to "tehran", "tabriz" to "hamedan", "hamedan" to "tehran",
            "hamedan" to "isfahan", "tehran" to "qom", "tehran" to "mashhad",
            "qom" to "isfahan", "isfahan" to "shiraz", "isfahan" to "yazd",
            "yazd" to "kerman", "kerman" to "bandar_abbas", "shiraz" to "bushehr",
            "shiraz" to "bandar_abbas", "yazd" to "mashhad", "kerman" to "mashhad",
            "qom" to "yazd"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenTopBar(
            title = "نقشه جاده‌ها و مسیرها",
            coins = profile.coins,
            onBack = onBack,
            onCoinsClick = onOpenCoinStore
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Section 1: 6 Playable Iranian Highway Biome Maps Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "انتخاب سریع نقشه‌های ایران (۶ منطقه متنوع)",
                        style = MaterialTheme.typography.titleMedium,
                        color = LapisNavy,
                        fontWeight = FontWeight.ExtraBold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(RoadBiome.entries) { biome ->
                            val repCity = GameCatalog.cityById(biome.representativeCityId)
                            val isSelectedBiome = selectedCity.biome == biome
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelectedBiome) biome.accentColor else WarmCreamCard,
                                border = BorderStroke(
                                    width = if (isSelectedBiome) 2.5.dp else 1.2.dp,
                                    color = if (isSelectedBiome) SaffronGold else biome.accentColor.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier
                                    .width(172.dp)
                                    .clickable { selectedCityId = repCity.id }
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = biome.labelFa,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isSelectedBiome) Color.White else LapisNavy,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = biome.subtitleFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelectedBiome) Color(0xFFF8FAFC) else Color(0xFF57534E),
                                        maxLines = 2
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelectedBiome) Color(0x44000000) else biome.accentColor.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "پیچ ${if (biome.curveIntensity >= 1.2f) "تند" else "ملایم"} • شیب ${if (biome.hillIntensity >= 1.15f) "زیاد" else "متوسط"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelectedBiome) SaffronGold else biome.accentColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Stylized Interactive Iran Map with all 14 Cities
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = LapisNavy,
                    border = BorderStroke(2.dp, SaffronGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.06f)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            drawRect(Brush.radialGradient(listOf(Color(0xFF1F3B54), Color(0xFF0D1B2A))))

                            val iranPath = Path().apply {
                                moveTo(w * 0.12f, h * 0.14f)
                                lineTo(w * 0.28f, h * 0.08f)
                                lineTo(w * 0.44f, h * 0.18f)
                                lineTo(w * 0.62f, h * 0.16f)
                                lineTo(w * 0.87f, h * 0.24f)
                                lineTo(w * 0.90f, h * 0.50f)
                                lineTo(w * 0.82f, h * 0.86f)
                                lineTo(w * 0.55f, h * 0.88f)
                                lineTo(w * 0.34f, h * 0.78f)
                                lineTo(w * 0.15f, h * 0.44f)
                                close()
                            }
                            drawPath(iranPath, color = Color(0xFFD99E5C).copy(alpha = 0.35f))
                            drawPath(iranPath, color = SaffronGold.copy(alpha = 0.7f), style = Stroke(width = 4f))

                            val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            for ((a, b) in routeEdges) {
                                val c1 = GameCatalog.cityById(a)
                                val c2 = GameCatalog.cityById(b)
                                drawLine(
                                    color = PersianTurquoise.copy(alpha = 0.85f),
                                    start = Offset(c1.mapX * w, c1.mapY * h),
                                    end = Offset(c2.mapX * w, c2.mapY * h),
                                    strokeWidth = 4.2f,
                                    pathEffect = dash
                                )
                            }
                        }

                        androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val mapW = maxWidth
                            val mapH = maxHeight
                            GameCatalog.cities.forEach { city ->
                                val isSelected = city.id == selectedCityId
                                val isCurrent = city.id == profile.currentCityId
                                val unlocked = city.unlockStage <= profile.storyStageUnlocked
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .offset(
                                            x = mapW * city.mapX - 24.dp,
                                            y = mapH * city.mapY - 18.dp
                                        )
                                        .clickable { selectedCityId = city.id }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(if (isSelected) 28.dp else 20.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> SaffronGold
                                                    isCurrent -> SuccessGreen
                                                    unlocked -> city.biome.accentColor
                                                    else -> Color.Gray
                                                }
                                            )
                                    ) {
                                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color.White))
                                    }
                                    Text(
                                        text = city.nameFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) SaffronGold else Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Selected City & Map Launch Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = WarmCreamCard,
                    border = BorderStroke(1.5.dp, selectedCity.biome.accentColor.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Text(selectedCity.nameFa, style = MaterialTheme.typography.headlineMedium, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    text = "${selectedCity.biome.labelFa} • ${selectedCity.regionFa} • ${selectedCity.weather.labelFa}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = selectedCity.biome.accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (selectedCity.id == profile.currentCityId) {
                                Surface(shape = RoundedCornerShape(50), color = SuccessGreen) {
                                    Text("موقعیت فعلی", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                        }
                        Text(selectedCity.descriptionFa, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF57534E))
                        NaserPrimaryButton(
                            text = "حرکت و باربری به سمت ${selectedCity.nameFa}",
                            containerColor = BenzAmberDark,
                            onClick = { onSelectCityDrive(selectedCity.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
