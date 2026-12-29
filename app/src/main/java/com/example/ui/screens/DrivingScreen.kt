package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.MechanicExchange
import com.example.audio.NaserVoiceEvent
import com.example.audio.RahmanExchange
import com.example.data.local.ControlMode
import com.example.data.local.GameSettings
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.TruckStateEntity
import com.example.game.engine.RoadPhysicsEngine
import com.example.game.engine.TripPhase
import com.example.game.model.CameraMode
import com.example.game.model.CharacterId
import com.example.game.model.DeliverySummary
import com.example.game.model.DriveGear
import com.example.game.model.GameCatalog
import com.example.game.ui.HighwayCanvas
import com.example.game.ui.LoadingYardScene
import com.example.ui.ActiveTripConfig
import com.example.ui.components.DialogueBubbleCard
import com.example.ui.components.GyroscopeSteeringEffect
import com.example.ui.components.GyroscopeTiltBadge
import com.example.ui.components.MechanicNaserDialoguePanel
import com.example.ui.components.NaserPrimaryButton
import com.example.ui.components.RahmanNaserDialoguePanel
import com.example.ui.components.RealisticTruckSteeringWheel
import com.example.ui.components.SteeringButtonsControl
import com.example.ui.components.StoryIllustrationCard
import com.example.ui.components.StorySceneOverlay
import com.example.ui.components.storyIllustrationRes
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BenzAmber
import com.example.ui.theme.BenzAmberDark
import com.example.ui.theme.DangerRed
import com.example.ui.theme.HudGlassDark
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessGreen
import kotlin.math.roundToInt

@Composable
fun DrivingScreen(
    trip: ActiveTripConfig,
    profile: PlayerProfileEntity,
    truckState: TruckStateEntity?,
    settings: GameSettings,
    summary: DeliverySummary?,
    onHornSound: () -> Unit,
    onCrashSound: () -> Unit,
    onCoinSound: () -> Unit,
    onVoiceEvent: (NaserVoiceEvent) -> Unit,
    onPlayRahmanExchange: ((Boolean) -> Unit) -> RahmanExchange,
    onPlayMechanicExchange: ((Boolean) -> Unit) -> MechanicExchange,
    onFinishDelivery: (damagePercent: Int, remainingFuel: Float, timeRemainingRatio: Float, hornsUsed: Int, rivalWon: Boolean, policeFines: Int, roadCoinsCollected: Int, roadCoinBonus: Int) -> Unit,
    onQuickRefuel: (currentFuel: Float, currentDamage: Float) -> Unit,
    onQuickRepair: (currentFuel: Float, currentDamage: Float) -> Unit,
    onSaveVitals: (fuel: Float, damage: Float) -> Unit,
    onControlModeChange: (ControlMode) -> Unit,
    onExitToMenu: () -> Unit
) {
    val truckSpec = remember(profile.selectedTruckId) { GameCatalog.truckById(profile.selectedTruckId) }
    val fromCity = remember(trip.cargo.fromCityId) { GameCatalog.cityById(trip.cargo.fromCityId) }
    val toCity = remember(trip.cargo.toCityId) { GameCatalog.cityById(trip.cargo.toCityId) }
    val wheelOption = GameCatalog.wheelOptions.getOrElse(truckState?.wheelStyleIndex ?: 0) { GameCatalog.wheelOptions.first() }
    val engine = remember { RoadPhysicsEngine(maxPropsPool = settings.graphicsQuality.maxObjects) }
    val haptics = LocalHapticFeedback.current

    var snapshot by remember { mutableStateOf(engine.state) }
    var cameraMode by remember { mutableStateOf(CameraMode.THIRD_PERSON) }
    var isPaused by remember { mutableStateOf(false) }
    var finishedReported by remember { mutableStateOf(false) }
    var throttleHeld by remember { mutableStateOf(false) }
    var brakeHeld by remember { mutableStateOf(false) }
    var steerDrag by remember { mutableFloatStateOf(0f) }
    var prevHitFlash by remember { mutableFloatStateOf(0f) }
    var prevVoiceSeq by remember { mutableIntStateOf(0) }
    var prevNearMissSeq by remember { mutableIntStateOf(0) }
    var nearMissBannerTimer by remember { mutableFloatStateOf(0f) }
    var prevCoinCollectSeq by remember { mutableIntStateOf(0) }
    var coinPopupTimer by remember { mutableFloatStateOf(0f) }
    var gyroAvailable by remember { mutableStateOf(true) }
    var arrivalExchange by remember { mutableStateOf<RahmanExchange?>(null) }
    var arrivalNaserSpeaking by remember { mutableStateOf(false) }
    var roadsideMechanicExchange by remember { mutableStateOf<MechanicExchange?>(null) }
    var roadsideMechanicNaserSpeaking by remember { mutableStateOf(false) }
    var showStoryIntro by remember(trip.cargo.id, trip.storyStageNumber) { mutableStateOf(trip.storyStageNumber != null) }

    LaunchedEffect(roadsideMechanicExchange) {
        if (roadsideMechanicExchange != null) {
            kotlinx.coroutines.delay(9500L)
            roadsideMechanicExchange = null
        }
    }

    GyroscopeSteeringEffect(
        enabled = settings.controlMode == ControlMode.GYROSCOPE && !isPaused && !showStoryIntro && snapshot.phase == TripPhase.DRIVING,
        onSteerChange = { steerDrag = it },
        onAvailabilityChanged = { gyroAvailable = it }
    )

    LaunchedEffect(trip.cargo.id, profile.selectedTruckId) {
        finishedReported = false
        prevVoiceSeq = 0
        prevNearMissSeq = 0
        nearMissBannerTimer = 0f
        prevCoinCollectSeq = 0
        coinPopupTimer = 0f
        arrivalExchange = null
        arrivalNaserSpeaking = false
        engine.resetTrip(
            truck = truckSpec,
            engineLevel = truckState?.engineLevel ?: 1,
            tankLevel = truckState?.tankLevel ?: 1,
            brakeLevel = truckState?.brakeLevel ?: 1,
            bodyLevel = truckState?.bodyLevel ?: 1,
            wheelGripBonus = wheelOption.gripBonus,
            initialFuel = truckState?.currentFuel ?: truckSpec.baseFuelTank,
            initialDamage = truckState?.currentDamage ?: 0f,
            distanceKm = trip.cargo.distanceKm,
            weather = toCity.weather,
            fromCityFa = fromCity.nameFa,
            toCityFa = toCity.nameFa,
            biome = toCity.biome
        )
        snapshot = engine.state
    }

    LaunchedEffect(summary) {
        if (summary != null) {
            arrivalNaserSpeaking = false
            arrivalExchange = onPlayRahmanExchange { isNaser ->
                arrivalNaserSpeaking = isNaser
            }
        }
    }

    // Main 60fps simulation loop
    LaunchedEffect(isPaused, showStoryIntro, settings.steeringSensitivity, settings.dayNightSpeed, settings.graphicsQuality) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos == 0L) lastNanos = now
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = now

                if (!isPaused && !showStoryIntro) {
                    engine.throttlePressed = throttleHeld
                    engine.brakePressed = brakeHeld
                    engine.steerInput = steerDrag
                    engine.step(
                        dtRaw = dt,
                        steeringSensitivity = settings.steeringSensitivity,
                        dayNightSpeed = settings.dayNightSpeed,
                        drawDust = settings.graphicsQuality.drawDust
                    )
                    val s = engine.state
                    if (s.hitFlash > 0.7f && prevHitFlash <= 0.7f) {
                        onCrashSound()
                        if (settings.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }
                    prevHitFlash = s.hitFlash
                    if (s.voiceEventSeq != prevVoiceSeq) {
                        prevVoiceSeq = s.voiceEventSeq
                        s.voiceEvent?.let { onVoiceEvent(it) }
                    }
                    if (s.nearMissSeq != prevNearMissSeq) {
                        prevNearMissSeq = s.nearMissSeq
                        nearMissBannerTimer = 1.25f
                        if (settings.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    } else if (nearMissBannerTimer > 0f) {
                        nearMissBannerTimer = (nearMissBannerTimer - dt).coerceAtLeast(0f)
                    }
                    if (s.coinCollectSeq != prevCoinCollectSeq) {
                        prevCoinCollectSeq = s.coinCollectSeq
                        coinPopupTimer = 1.25f
                        onCoinSound()
                        if (settings.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    } else if (coinPopupTimer > 0f) {
                        coinPopupTimer = (coinPopupTimer - dt).coerceAtLeast(0f)
                    }
                    snapshot = s

                    if (s.phase == TripPhase.COMPLETED && !finishedReported) {
                        finishedReported = true
                        val timeRatio = ((s.targetTimeSec - s.elapsedSec) / s.targetTimeSec).coerceIn(0f, 1f)
                        val rivalWon = s.rivalDeltaMeters <= 0
                        onFinishDelivery(s.damage.roundToInt(), s.fuel, timeRatio, s.hornsUsed, rivalWon, s.policeFines, s.roadCoinsCollected, s.roadCoinBonus)
                    }
                }
            }
        }
    }

    BackHandler {
        if (snapshot.phase == TripPhase.COMPLETED) {
            onExitToMenu()
        } else {
            isPaused = !isPaused
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Live 3D-perspective Iranian Highway Scene
        HighwayCanvas(
            engine = engine,
            snapshot = snapshot,
            cameraMode = cameraMode,
            truckColorIndex = truckState?.colorIndex ?: truckSpec.defaultColorIndex,
            cargoCategory = trip.cargo.category,
            graphicsQuality = settings.graphicsQuality,
            brakePressed = brakeHeld,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Unified Compact Top Cockpit Instrument Cluster (Speedo + Radar + All Utility Switches, NO subtitles!)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xCC09131F),
                border = BorderStroke(1.2.dp, Color(0x55FFFFFF)),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // TIER 1: Pause | Speedometer Arc | Fuel/Damage/Route/Coins | Radar+Limit | Camera
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = { isPaused = !isPaused },
                            modifier = Modifier.testTag("btn_pause_drive")
                        ) {
                            Icon(
                                imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                contentDescription = "توقف",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Compact Analog Arc Speedometer Gauge + Live Gear
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(54.dp)) {
                            val speedRatio = (kotlin.math.abs(snapshot.speedKmh) / 130f).coerceIn(0f, 1f)
                            Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                                val strokeW = 6f
                                drawArc(
                                    color = Color(0x38FFFFFF),
                                    startAngle = 135f,
                                    sweepAngle = 270f,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                )
                                val arcColor = when {
                                    speedRatio > 0.78f -> DangerRed
                                    speedRatio > 0.48f -> SaffronGold
                                    else -> PersianTurquoise
                                }
                                drawArc(
                                    color = arcColor,
                                    startAngle = 135f,
                                    sweepAngle = 270f * speedRatio,
                                    useCenter = false,
                                    style = Stroke(width = strokeW, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = kotlin.math.abs(snapshot.speedKmh).roundToInt().toPersianDigits(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SaffronGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 14.sp
                                )
                                Text(
                                    text = if (snapshot.gear == DriveGear.REVERSE) "R" else "D${snapshot.gearNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (snapshot.gear == DriveGear.REVERSE) DangerRed else Color(0xFFCBD5E1),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.sp,
                                    lineHeight = 9.sp
                                )
                            }
                        }

                        // Center compact telemetry stack: Route progress + Fuel & Damage bars + Coins
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${snapshot.distanceTraveledKm.roundToInt().toPersianDigits()}/${snapshot.totalDistanceKm.roundToInt().toPersianDigits()} کم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "${(profile.coins + snapshot.roadCoinBonus).toPersianDigits()} سکه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SaffronGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                )
                            }
                            LinearProgressIndicator(
                                progress = { snapshot.progress },
                                color = PersianTurquoise,
                                trackColor = Color(0x33FFFFFF),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val fuelRatio = (snapshot.fuel / snapshot.maxFuel).coerceIn(0f, 1f)
                                val dmgRatio = (snapshot.damage / 100f).coerceIn(0f, 1f)
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.LocalGasStation, contentDescription = "سوخت", tint = Color(0xFFFDE68A), modifier = Modifier.size(11.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    LinearProgressIndicator(
                                        progress = { fuelRatio },
                                        color = if (fuelRatio < 0.25f) DangerRed else BenzAmber,
                                        trackColor = Color(0x33FFFFFF),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.Build, contentDescription = "آسیب", tint = Color(0xFFFECACA), modifier = Modifier.size(11.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    LinearProgressIndicator(
                                        progress = { dmgRatio },
                                        color = if (dmgRatio > 0.6f) DangerRed else if (dmgRatio > 0.3f) BenzAmber else SuccessGreen,
                                        trackColor = Color(0x33FFFFFF),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }

                        // Compact GPS Radar Minimap with tucked Speed Limit Badge
                        Box(modifier = Modifier.size(50.dp)) {
                            GpsRadarMinimap(
                                rivalDeltaMeters = snapshot.rivalDeltaMeters,
                                policeBlipZ = snapshot.policeBlipZ,
                                policeSirenFlash = snapshot.policeSirenFlash,
                                modifier = Modifier
                                    .size(46.dp)
                                    .align(Alignment.Center)
                            )
                            val isSpeeding = kotlin.math.abs(snapshot.speedKmh) > snapshot.speedLimitKmh + 4
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(2.dp, if (snapshot.policeAlertActive || isSpeeding) DangerRed else Color(0xFFDC2626)),
                                modifier = Modifier
                                    .size(21.dp)
                                    .align(Alignment.BottomEnd)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = snapshot.speedLimitKmh.toPersianDigits(),
                                        color = if (isSpeeding) DangerRed else Color(0xFF0F172A),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 8.sp,
                                        lineHeight = 8.sp
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                val modes = CameraMode.entries
                                cameraMode = modes[(cameraMode.ordinal + 1) % modes.size]
                            },
                            modifier = Modifier.testTag("btn_switch_camera")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = cameraMode.labelFa,
                                tint = SaffronGold,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    // Hairline divider separating gauges from integrated switch bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x28FFFFFF))
                    )

                    // TIER 2: Integrated Automotive Dashboard Switches (Signals, Hazard, Lights, Horn, Handbrake, Gear D/R)
                    val leftActive = (snapshot.turnSignal == -1 || snapshot.turnSignal == 2) && snapshot.blinkOn
                    val hazardActive = snapshot.turnSignal == 2 && snapshot.blinkOn
                    val rightActive = (snapshot.turnSignal == 1 || snapshot.turnSignal == 2) && snapshot.blinkOn
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp)
                    ) {
                        DashboardToggleIcon(
                            active = rightActive,
                            activeColor = SaffronGold,
                            contentDescription = "راهنما راست",
                            onClick = { engine.toggleTurnSignal(1) },
                            testTag = "btn_signal_right",
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = if (rightActive) Color(0xFF0F172A) else Color(0xFFCBD5E1),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        DashboardToggleIcon(
                            active = hazardActive,
                            activeColor = DangerRed,
                            contentDescription = "فلاشر",
                            onClick = { engine.toggleTurnSignal(2) },
                            testTag = "btn_hazard_lights",
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (hazardActive) Color.White else Color(0xFFFCA5A5),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DashboardToggleIcon(
                            active = leftActive,
                            activeColor = SaffronGold,
                            contentDescription = "راهنما چپ",
                            onClick = { engine.toggleTurnSignal(-1) },
                            testTag = "btn_signal_left",
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = if (leftActive) Color(0xFF0F172A) else Color(0xFFCBD5E1),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        DashboardToggleIcon(
                            active = snapshot.headlightsOn,
                            activeColor = SaffronGold,
                            contentDescription = "چراغ",
                            onClick = { engine.toggleHeadlights() },
                            testTag = "btn_headlights",
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.Lightbulb,
                                contentDescription = null,
                                tint = if (snapshot.headlightsOn) Color(0xFF0F172A) else Color(0xFFE2E8F0),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DashboardToggleIcon(
                            active = false,
                            activeColor = BenzAmber,
                            contentDescription = "بوق",
                            onClick = {
                                if (engine.triggerHorn()) {
                                    onHornSound()
                                }
                            },
                            testTag = "btn_horn",
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.VolumeUp,
                                contentDescription = null,
                                tint = SaffronGold,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        DashboardToggleIcon(
                            active = snapshot.handbrakeOn,
                            activeColor = DangerRed,
                            contentDescription = "ترمز دستی",
                            onClick = { engine.toggleHandbrake() },
                            testTag = "btn_handbrake",
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "P",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (snapshot.handbrakeOn) Color.White else Color(0xFFFCA5A5),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        DashboardToggleIcon(
                            active = snapshot.gear == DriveGear.REVERSE,
                            activeColor = BenzAmberDark,
                            contentDescription = "تعویض دنده جلو و عقب",
                            onClick = {
                                val next = if (snapshot.gear == DriveGear.FORWARD) DriveGear.REVERSE else DriveGear.FORWARD
                                engine.setGear(next)
                            },
                            testTag = "btn_gear_toggle",
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (snapshot.gear == DriveGear.REVERSE) "R" else "D",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (snapshot.gear == DriveGear.REVERSE) Color.White else PersianTurquoise,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Ultra-minimal contextual pills (NO dialogue subtitles!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val rivalAhead = snapshot.rivalDeltaMeters > 0
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (rivalAhead) Color(0xAA450A0A) else Color(0xAA064E3B),
                    border = BorderStroke(1.dp, if (rivalAhead) DangerRed.copy(alpha = 0.8f) else SuccessGreen.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = if (rivalAhead) "+${snapshot.rivalDeltaMeters.toPersianDigits()}م" else "پیشتاز",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                if (kotlin.math.abs(snapshot.slopeGradePercent) >= 3) {
                    val isUphill = snapshot.slopeGradePercent > 0
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xAA0F172A),
                        border = BorderStroke(1.dp, if (isUphill) BenzAmber else Color(0xFF38BDF8))
                    ) {
                        Text(
                            text = if (isUphill) "▲ ${snapshot.slopeGradePercent.toPersianDigits()}٪" else "▼ ${kotlin.math.abs(snapshot.slopeGradePercent).toPersianDigits()}٪",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                if (snapshot.upcomingCurveDir != 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xDDFACC15)
                    ) {
                        Text(
                            text = if (snapshot.upcomingCurveDir > 0) "◄ پیچ" else "پیچ ►",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (snapshot.policeAlertActive) {
                    val sirenColor = if (snapshot.policeSirenFlash) Color(0xFF2563EB) else Color(0xFFDC2626)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = sirenColor
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = "پلیس راه", tint = Color.White, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("پلیس ${snapshot.speedLimitKmh.toPersianDigits()}", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                        }
                    }
                }

                if (nearMissBannerTimer > 0f) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SuccessGreen,
                        border = BorderStroke(1.dp, Color.White)
                    ) {
                        Text(
                            text = "سبقت ×${snapshot.nearMissCount.toPersianDigits()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                if (coinPopupTimer > 0f) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFB45309),
                        border = BorderStroke(1.5.dp, SaffronGold)
                    ) {
                        Text(
                            text = "+${snapshot.lastCoinValue.toPersianDigits()} سکه بهار آزادی",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFFBEB),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Roadside Gas Station / Repair Shop Quick Action Buttons (functional only)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.align(Alignment.CenterHorizontally)) {
                if (snapshot.nearGasStation && snapshot.phase == TripPhase.DRIVING) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SuccessGreen,
                        border = BorderStroke(1.5.dp, Color.White),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                                val curFuel = snapshot.fuel
                                val curDmg = snapshot.damage
                                engine.quickRefuel()
                                onQuickRefuel(curFuel, curDmg)
                            }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Filled.LocalGasStation, contentDescription = "سوخت‌گیری", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("پمپ بنزین", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (snapshot.nearRepairShop && snapshot.damage > 5f && snapshot.phase == TripPhase.DRIVING) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BenzAmberDark,
                        border = BorderStroke(1.5.dp, Color.White),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                                val curFuel = snapshot.fuel
                                val curDmg = snapshot.damage
                                engine.quickRepair()
                                onQuickRepair(curFuel, curDmg)
                                roadsideMechanicNaserSpeaking = false
                                roadsideMechanicExchange = onPlayMechanicExchange { isNaser ->
                                    roadsideMechanicNaserSpeaking = isNaser
                                }
                            }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Filled.Build, contentDescription = "تعمیر", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تعمیرگاه", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2B. Brief Akbar mechanic ↔ Naser portrait dialogue card after roadside repair
        roadsideMechanicExchange?.let { ex ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 152.dp, start = 16.dp, end = 16.dp)
                    .clickable { roadsideMechanicExchange = null }
            ) {
                MechanicNaserDialoguePanel(
                    exchange = ex,
                    naserSpeaking = roadsideMechanicNaserSpeaking,
                    onReplay = {
                        roadsideMechanicNaserSpeaking = false
                        roadsideMechanicExchange = onPlayMechanicExchange { isNaser ->
                            roadsideMechanicNaserSpeaking = isNaser
                        }
                    }
                )
            }
        }

        // 3. Free Camera Orbit Controls
        if (cameraMode == CameraMode.FREE && snapshot.phase == TripPhase.DRIVING) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 60.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = HudGlassDark,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { engine.shiftCameraOrbit(-0.35f) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("چرخش ◄", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = HudGlassDark,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { engine.shiftCameraOrbit(0.35f) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("► چرخش", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4. Clean Bottom Controls: ONLY Gas/Brake Pedals & Realistic 4-Spoke Truck Steering Wheel!
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                PedalButton(
                    label = "گاز",
                    color = if (throttleHeld) Color(0xFF22C55E) else SuccessGreen,
                    pressed = throttleHeld,
                    width = 72.dp,
                    height = 102.dp,
                    onPressedChange = { throttleHeld = it },
                    testTag = "pedal_gas"
                )
                PedalButton(
                    label = "ترمز",
                    color = if (brakeHeld) Color(0xFFEF4444) else DangerRed,
                    pressed = brakeHeld,
                    width = 64.dp,
                    height = 84.dp,
                    onPressedChange = { brakeHeld = it },
                    testTag = "pedal_brake"
                )
            }

            when (settings.controlMode) {
                ControlMode.WHEEL -> RealisticTruckSteeringWheel(
                    steerAngle = snapshot.steerAngle,
                    onSteerChange = { steerDrag = it },
                    onHornTap = {
                        if (engine.triggerHorn()) {
                            onHornSound()
                        }
                    },
                    modifier = Modifier
                        .size(144.dp)
                        .testTag("touch_steering_wheel")
                )
                ControlMode.BUTTONS -> SteeringButtonsControl(
                    onSteerChange = { steerDrag = it },
                    modifier = Modifier.testTag("buttons_steering_control")
                )
                ControlMode.GYROSCOPE -> GyroscopeTiltBadge(
                    steerAngle = steerDrag,
                    sensorAvailable = gyroAvailable,
                    modifier = Modifier.testTag("gyroscope_steering_badge")
                )
            }
        }

        // 5. Loading / Unloading Phase Overlay with Animated Freight Yard, Crane & Forklift
        if (snapshot.phase == TripPhase.LOADING || snapshot.phase == TripPhase.UNLOADING) {
            val isLoadingPhase = snapshot.phase == TripPhase.LOADING
            val pct = (snapshot.phaseProgress * 100f).roundToInt().coerceIn(0, 100)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xB8091420))
                    .padding(18.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xF7FFFBF0),
                    border = BorderStroke(2.5.dp, BenzAmber),
                    shadowElevation = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isLoadingPhase) "در حال بارگیری ${trip.cargo.titleFa}" else "در حال تخلیه در ${toCity.nameFa}",
                                style = MaterialTheme.typography.titleMedium,
                                color = LapisNavy,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isLoadingPhase) PersianTurquoise else SuccessGreen
                            ) {
                                Text(
                                    text = "${pct.toPersianDigits()}٪ • ${trip.cargo.weightTons.toPersianDigits()} تن",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(186.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF0F2134))
                        ) {
                            LoadingYardScene(
                                truckSpec = truckSpec,
                                truckColorIndex = truckState?.colorIndex ?: truckSpec.defaultColorIndex,
                                wheelIndex = truckState?.wheelStyleIndex ?: 0,
                                cargoCategory = trip.cargo.category,
                                progress = snapshot.phaseProgress,
                                isLoading = isLoadingPhase,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xCC0D1B2A),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = if (isLoadingPhase) "جرثقیل دروازه‌ای پایانه" else "لیفتراک تخلیه بار",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SaffronGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        DialogueBubbleCard(
                            speaker = CharacterId.CARGO_BOSS,
                            text = if (isLoadingPhase) trip.cargo.briefFa else "خسته نباشی ناصر! بار سالم رسید مقصد."
                        )
                        LinearProgressIndicator(
                            progress = { snapshot.phaseProgress },
                            color = if (isLoadingPhase) PersianTurquoise else SuccessGreen,
                            trackColor = Color(0xFFE5DAC2),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        // 6. Pause Menu Overlay
        if (isPaused && snapshot.phase == TripPhase.DRIVING) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA0D1B2A))
                    .padding(24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xF5FFFBF0),
                    border = BorderStroke(2.dp, PersianTurquoise),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text("توقف بازی", style = MaterialTheme.typography.headlineMedium, color = LapisNavy, fontWeight = FontWeight.ExtraBold)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "روش کنترل فرمان",
                                style = MaterialTheme.typography.labelLarge,
                                color = LapisNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ControlMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = settings.controlMode == mode,
                                        onClick = {
                                            steerDrag = 0f
                                            onControlModeChange(mode)
                                        },
                                        label = {
                                            Text(
                                                text = mode.labelFa,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                fontSize = 11.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PersianTurquoise,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("pause_control_${mode.name.lowercase()}")
                                    )
                                }
                            }
                        }
                        NaserPrimaryButton(
                            text = "ادامه رانندگی",
                            icon = Icons.Filled.PlayArrow,
                            onClick = { isPaused = false },
                            modifier = Modifier.fillMaxWidth()
                        )
                        NaserPrimaryButton(
                            text = "پر کردن اضطراری سوخت",
                            icon = Icons.Filled.LocalGasStation,
                            containerColor = SuccessGreen,
                            onClick = {
                                val curFuel = snapshot.fuel
                                val curDmg = snapshot.damage
                                engine.quickRefuel()
                                onQuickRefuel(curFuel, curDmg)
                                isPaused = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        NaserPrimaryButton(
                            text = "بازگشت به گاراژ",
                            containerColor = DangerRed,
                            onClick = {
                                onSaveVitals(snapshot.fuel, snapshot.damage)
                                onExitToMenu()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // 7. Out-of-Fuel / Wrecked Rescue Dialog
        if (snapshot.phase == TripPhase.OUT_OF_FUEL || snapshot.phase == TripPhase.WRECKED) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB0D1B2A))
                    .padding(24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xF5FFFBF0),
                    border = BorderStroke(2.dp, DangerRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = if (snapshot.phase == TripPhase.OUT_OF_FUEL) "سوخت تمام شد!" else "کامیون آسیب دید!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DangerRed,
                            fontWeight = FontWeight.ExtraBold
                        )
                        DialogueBubbleCard(
                            speaker = CharacterId.MECHANIC,
                            text = "نگران نباش ناصر! الان با یدک‌کش میام کمکت، فقط دفعه بعد حواست به بنزین و چاله‌ها باشه."
                        )
                        NaserPrimaryButton(
                            text = "بازگشت به گاراژ",
                            containerColor = BenzAmberDark,
                            onClick = {
                                onSaveVitals(snapshot.fuel.coerceAtLeast(20f), snapshot.damage.coerceAtMost(80f))
                                onExitToMenu()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // 8. Delivery Complete Celebration & Receipt
        if (summary != null) {
            val stageOutro = trip.storyStageNumber?.let { GameCatalog.storyStage(it).outroDialogueFa }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC0D1B2A))
                    .padding(20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFFFFFCF5),
                    border = BorderStroke(2.5.dp, SaffronGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(48.dp))
                        Text(
                            text = "بار با موفقیت تحویل داده شد!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = LapisNavy,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${summary.cargoTitle} • ${summary.fromCityName} ← ${summary.toCityName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PersianTurquoise,
                            fontWeight = FontWeight.Bold
                        )
                        arrivalExchange?.let { ex ->
                            RahmanNaserDialoguePanel(
                                exchange = ex,
                                naserSpeaking = arrivalNaserSpeaking,
                                onReplay = {
                                    arrivalNaserSpeaking = false
                                    arrivalExchange = onPlayRahmanExchange { isNaser ->
                                        arrivalNaserSpeaking = isNaser
                                    }
                                }
                            )
                        }
                        if (stageOutro != null) {
                            DialogueBubbleCard(
                                speaker = trip.storyStageNumber.let { GameCatalog.storyStage(it).speakerId },
                                text = stageOutro
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF7E7CE),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SummaryRow("کرایه پایه", "+${summary.basePayout.toPersianDigits()} سکه", SuccessGreen)
                                if (summary.timeBonus > 0) SummaryRow("پاداش سرعت", "+${summary.timeBonus.toPersianDigits()} سکه", SuccessGreen)
                                if (summary.rivalBonus > 0) SummaryRow("پاداش پیروزی بر رقیب", "+${summary.rivalBonus.toPersianDigits()} سکه", SuccessGreen)
                                if (summary.storyBonus > 0) SummaryRow("پاداش داستان", "+${summary.storyBonus.toPersianDigits()} سکه", BenzAmberDark)
                                if (summary.roadCoinBonus > 0) SummaryRow("سکه بهار آزادی (${summary.roadCoinsCollected.toPersianDigits()} عدد)", "+${summary.roadCoinBonus.toPersianDigits()} سکه", Color(0xFFB45309))
                                if (summary.damagePenalty > 0) SummaryRow("خسارت بار (${summary.damagePercent.toPersianDigits()}٪)", "-${summary.damagePenalty.toPersianDigits()} سکه", DangerRed)
                                if (summary.policeFines > 0) SummaryRow("جریمه پلیس راه", "-${summary.policeFines.toPersianDigits()} سکه", DangerRed)
                                SummaryRow("دریافتی کل", "${summary.totalPayout.toPersianDigits()} سکه", LapisNavy, bold = true)
                            }
                        }
                        if (summary.newStageUnlocked != null) {
                            StoryIllustrationCard(
                                imageRes = storyIllustrationRes(summary.newStageUnlocked),
                                contentDescription = "باز شدن مرحله داستانی جدید",
                                badgeText = "قصه جدید باز شد",
                                captionTitle = "مرحله ${summary.newStageUnlocked.toPersianDigits()} باز شد!",
                                captionSubtitle = GameCatalog.storyStage(summary.newStageUnlocked).titleFa,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                            )
                        }
                        NaserPrimaryButton(
                            text = "ادامه و بازگشت به گاراژ",
                            icon = Icons.Filled.MonetizationOn,
                            onClick = onExitToMenu,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_delivery_done")
                        )
                    }
                }
            }
        }

        // 9. Opening 2D Comic Story Scene Overlay (skippable) for story-mode trips
        val storyStageNum = trip.storyStageNumber
        if (showStoryIntro && storyStageNum != null && summary == null) {
            StorySceneOverlay(
                stage = GameCatalog.storyStage(storyStageNum),
                buttonText = "بزن بریم تو جاده!",
                onContinue = { showStoryIntro = false },
                onDismiss = { showStoryIntro = false }
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color, bold: Boolean = false) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium, color = LapisNavy, fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Medium)
        Text(value, style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium, color = valueColor, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun GpsRadarMinimap(
    rivalDeltaMeters: Int,
    policeBlipZ: Float,
    policeSirenFlash: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color(0xEE0B1928),
        border = BorderStroke(1.8.dp, PersianTurquoise),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = size.minDimension / 2f

            // Radar range rings
            drawCircle(Color(0x332DD4BF), radius = r * 0.72f, center = Offset(cx, cy), style = Stroke(1f))
            drawCircle(Color(0x222DD4BF), radius = r * 0.42f, center = Offset(cx, cy), style = Stroke(1f))

            // Vertical asphalt road strip
            val roadW = w * 0.30f
            drawRect(
                color = Color(0xFF334155),
                topLeft = Offset(cx - roadW / 2f, 0f),
                size = Size(roadW, h)
            )
            // Dashed center line
            drawLine(
                color = Color(0xAAFFFFFF),
                start = Offset(cx, 0f),
                end = Offset(cx, h),
                strokeWidth = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )

            val playerY = cy + r * 0.22f

            // Rival truck red blip (scaled smoothly from rivalDeltaMeters)
            val normalizedDelta = (rivalDeltaMeters / 1200f).coerceIn(-1f, 1f)
            val rivalY = (playerY - normalizedDelta * r * 0.78f).coerceIn(h * 0.14f, h * 0.86f)
            drawCircle(
                color = Color(0x66EF4444),
                radius = 7f,
                center = Offset(cx - roadW * 0.18f, rivalY)
            )
            drawCircle(
                color = Color(0xFFEF4444),
                radius = 4f,
                center = Offset(cx - roadW * 0.18f, rivalY)
            )

            // Police radar flashing blip
            if (policeBlipZ in 0f..1f) {
                val policeY = (playerY - (1f - policeBlipZ) * r * 0.85f).coerceIn(h * 0.14f, h * 0.86f)
                val pColor = if (policeSirenFlash) Color(0xFF3B82F6) else Color(0xFFEF4444)
                drawCircle(
                    color = pColor.copy(alpha = 0.45f),
                    radius = 8f,
                    center = Offset(cx + roadW * 0.22f, policeY)
                )
                drawCircle(
                    color = pColor,
                    radius = 4.2f,
                    center = Offset(cx + roadW * 0.22f, policeY)
                )
            }

            // Player white directional triangle
            val tri = Path().apply {
                moveTo(cx, playerY - 7f)
                lineTo(cx - 5.5f, playerY + 5f)
                lineTo(cx + 5.5f, playerY + 5f)
                close()
            }
            drawPath(tri, color = Color.White)
        }
    }
}

@Composable
private fun DashboardToggleIcon(
    active: Boolean,
    activeColor: Color,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { this.contentDescription = contentDescription }
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 2.dp, vertical = 5.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (active) activeColor else Color(0x33FFFFFF),
            border = BorderStroke(
                width = 1.dp,
                color = if (active) Color.White.copy(alpha = 0.85f) else Color(0x28FFFFFF)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}

@Composable
private fun PedalButton(
    label: String,
    color: Color,
    pressed: Boolean,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    onPressedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(2.5.dp, if (pressed) Color.White else Color(0xCCFFFFFF)),
        shadowElevation = if (pressed) 1.dp else 10.dp,
        modifier = Modifier
            .size(width = width, height = height)
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressedChange(true)
                    waitForUpOrCancellation()
                    onPressedChange(false)
                }
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(
                            color.copy(alpha = if (pressed) 1f else 0.94f),
                            color.copy(alpha = if (pressed) 0.85f else 0.68f),
                            Color(0xFF0F172A).copy(alpha = 0.72f)
                        )
                    )
                )
        ) {
            // Ribbed metallic grip bars
            Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 14.dp)) {
                for (i in 0..3) {
                    val y = size.height * (i / 3f)
                    drawLine(Color(0x55FFFFFF), Offset(0f, y), Offset(size.width, y), strokeWidth = 5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0x990B1928)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}
