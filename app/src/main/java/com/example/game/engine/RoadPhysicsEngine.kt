package com.example.game.engine

import com.example.audio.NaserVoiceEvent
import com.example.game.model.DriveGear
import com.example.game.model.RoadBiome
import com.example.game.model.TruckSpec
import com.example.game.model.WeatherType
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class RoadsideType(val signFa: String) {
    BAKERY("نانوایی"),
    SUPERMARKET("سوپرمارکت"),
    REPAIR_SHOP("تعمیرگاه"),
    BUS_STATION("ایستگاه اتوبوس"),
    GAS_STATION("پمپ بنزین"),
    VILLAGE_HOUSE("روستا"),
    CYPRESS_TREE(""),
    TALL_FOREST_TREE(""),
    PALM_TREE(""),
    APARTMENT_BUILDING(""),
    MOSQUE_DOME(""),
    MOUNTAIN_PEAK(""),
    POWER_PYLON(""),
    SILO_FACTORY("کارخانه"),
    DIRECTION_SIGN("تهران - اصفهان"),
    POLICE_CHECKPOINT("پلیس راه"),
    OVERHEAD_GANTRY("بزرگراه ایران • حد مجاز ۸۵")
}

enum class HazardType {
    POTHOLE,
    CRACK,
    SHEEP_CROSSING,
    AI_PAYKAN,
    AI_PRIDE,
    AI_TRACTOR,
    AI_TRUCK,
    POLICE_PATROL
}

data class RoadProp(
    var active: Boolean = false,
    var z: Float = 0f,
    var side: Float = 1f,
    var extraOffset: Float = 0f, // extra lateral push for giant outer mountains/buildings
    var scaleMul: Float = 1f,
    var type: RoadsideType = RoadsideType.VILLAGE_HOUSE,
    var signText: String = "",
    var variant: Int = 0
)

data class RoadHazard(
    var active: Boolean = false,
    var z: Float = 0f,
    var laneX: Float = 0f,
    var speed: Float = 0f,
    var moveDir: Float = 0f,
    var type: HazardType = HazardType.POTHOLE,
    var hitCooldown: Float = 0f,
    var colorVariant: Int = 0,
    var nearMissed: Boolean = false
)

data class RoadCoin(
    var active: Boolean = false,
    var z: Float = 0f,
    var laneX: Float = 0f,
    var spinOffset: Float = 0f,
    var valueCoins: Int = 25
)

data class BirdAgent(var x: Float, var y: Float, var speed: Float, var flapPhase: Float)
data class CloudAgent(var x: Float, var y: Float, var scale: Float, var speed: Float)
data class DustParticle(var x: Float, var y: Float, var vx: Float, var vy: Float, var life: Float, var size: Float)

enum class TripPhase { LOADING, DRIVING, UNLOADING, COMPLETED, OUT_OF_FUEL, WRECKED }

data class DrivingSnapshot(
    val speedKmh: Float = 0f,
    val rpmRatio: Float = 0.15f,
    val gear: DriveGear = DriveGear.FORWARD,
    val gearNumber: Int = 1, // 1..5 in forward
    val steerAngle: Float = 0f,
    val roadX: Float = 0f,
    val fuel: Float = 100f,
    val maxFuel: Float = 100f,
    val damage: Float = 0f,
    val distanceTraveledKm: Float = 0f,
    val totalDistanceKm: Float = 28f,
    val progress: Float = 0f,
    val dayTime: Float = 0.34f,
    val curveAtPlayer: Float = 0f,
    val hillPhase: Float = 0f,
    val slopeGradePercent: Int = 0, // + uphill, - downhill
    val upcomingCurveDir: Int = 0, // -1 left, 0 straight, +1 right
    val biome: RoadBiome = RoadBiome.DESERT_HIGHWAY,
    val phase: TripPhase = TripPhase.LOADING,
    val phaseProgress: Float = 0f,
    val headlightsOn: Boolean = false,
    val handbrakeOn: Boolean = false,
    val turnSignal: Int = 0, // -1 left, 0 off, 1 right, 2 hazard
    val blinkOn: Boolean = false,
    val nearGasStation: Boolean = false,
    val nearRepairShop: Boolean = false,
    val hitFlash: Float = 0f,
    val bumpOffset: Float = 0f,
    val hornsUsed: Int = 0,
    val statusAlertFa: String? = null,
    // King of the Road Systems
    val rivalDistanceKm: Float = 0.2f,
    val rivalLaneX: Float = -0.60f,
    val rivalVisibleZ: Float = -1f, // 0..1 when visible on road ahead
    val rivalDeltaMeters: Int = 200, // positive means rival is ahead
    val speedLimitKmh: Int = 85,
    val policeAlertActive: Boolean = false,
    val policeSirenFlash: Boolean = false,
    val policeFines: Int = 0,
    val policeBlipZ: Float = -1f,
    val cbSpeakerFa: String = "بی‌سیم شوفرها",
    val cbMessageFa: String? = null,
    val weather: WeatherType = WeatherType.SUNNY,
    val scrollZ: Float = 0f,
    val elapsedSec: Float = 0f,
    val targetTimeSec: Float = 120f,
    val cameraOrbitX: Float = 0f,
    val voiceEvent: NaserVoiceEvent? = null,
    val voiceEventSeq: Int = 0,
    val nearMissCount: Int = 0,
    val nearMissSeq: Int = 0,
    val roadCoinsCollected: Int = 0,
    val roadCoinBonus: Int = 0,
    val coinCollectSeq: Int = 0,
    val lastCoinValue: Int = 25
)

/**
 * Shared road spline functions used identically by BOTH physics and HighwayCanvas rendering.
 * `z` is distance from player: 0 = player bumper, 1 = far horizon.
 */
object RoadSpline {
    /** Lateral curvature at position `scrollZ + z * 2.4f` (-1 = sharp LEFT, +1 = sharp RIGHT). */
    fun curvatureAt(scrollZ: Float, z: Float, intensity: Float): Float {
        val s = scrollZ + z * 2.4f
        val wave = sin(s * 0.58f) * 0.72f + sin(s * 1.18f + 0.8f) * 0.38f + cos(s * 0.27f) * 0.32f
        return wave * intensity
    }

    /** Normalized horizontal bend shift accumulated from player (z=0) toward distance `z`. */
    fun roadBendOffsetX(scrollZ: Float, z: Float, intensity: Float): Float {
        val cNear = curvatureAt(scrollZ, 0.05f, intensity)
        val cMid = curvatureAt(scrollZ, z * 0.55f, intensity)
        val cFar = curvatureAt(scrollZ, z, intensity)
        val avgCurve = cNear * 0.25f + cMid * 0.45f + cFar * 0.30f
        // Quadratic bend makes sweeping left & right S-curves unmistakable!
        return avgCurve * z * z * 0.42f
    }

    /** Vertical hill elevation offset (positive = road rises UP ahead, negative = drops DOWN ahead). */
    fun hillElevationOffset(scrollZ: Float, z: Float, intensity: Float): Float {
        val base = sin(scrollZ * 0.46f) * 0.65f + cos(scrollZ * 0.92f) * 0.35f
        val ahead = sin((scrollZ + z * 2.6f) * 0.46f) * 0.65f + cos((scrollZ + z * 2.6f) * 0.92f) * 0.35f
        // Smooth elevation curve anchored at z=0 so the player sits solidly on the asphalt
        return (ahead - base) * intensity * z * (0.45f + 0.55f * z)
    }

    /** Instantaneous slope grade right under the truck (+ climbing uphill, - going downhill). */
    fun slopeAtPlayer(scrollZ: Float, intensity: Float): Float {
        val d = cos(scrollZ * 0.46f) * 0.65f * 0.46f - sin(scrollZ * 0.92f) * 0.35f * 0.92f
        return d * intensity * 2.4f
    }
}

class RoadPhysicsEngine(
    private val maxPropsPool: Int = 56,
    private val maxHazardsPool: Int = 20
) {
    val propsPool = Array(maxPropsPool.coerceAtLeast(48)) { RoadProp() }
    val hazardsPool = Array(maxHazardsPool) { RoadHazard() }
    val coinsPool = Array(18) { RoadCoin() }
    val clouds = Array(7) { i ->
        CloudAgent(i / 7f + Random.nextFloat() * 0.08f, 0.08f + Random.nextFloat() * 0.16f, 0.7f + Random.nextFloat() * 0.7f, 0.008f + Random.nextFloat() * 0.012f)
    }
    val birds = Array(6) { i ->
        BirdAgent(Random.nextFloat(), 0.12f + Random.nextFloat() * 0.14f, 0.035f + Random.nextFloat() * 0.03f, i * 1.1f)
    }
    val dustParticles = Array(32) {
        DustParticle(Random.nextFloat(), 0.15f + Random.nextFloat() * 0.80f, -0.06f - Random.nextFloat() * 0.08f, (Random.nextFloat() - 0.5f) * 0.02f, Random.nextFloat(), 2f + Random.nextFloat() * 4f)
    }

    var state = DrivingSnapshot()
        private set

    private var maxSpeedKmh = 95f
    private var accelPower = 1f
    private var brakePower = 1f
    private var handling = 1f
    private var armorFactor = 1f
    private var fuelBurnFactor = 1f
    private var nextPropSpawnZ = 0.08f
    private var nextMountainSpawnZ = 0.16f
    private var nextHazardSpawnZ = 0.28f
    private var nextCoinSpawnZ = 0.22f
    private var alertTimer = 0f
    private var cbTimer = 0f
    private var fineCooldown = 0f
    private var rivalSpeedKmh = 72f
    private var targetCityLabel = "قم"
    private var originCityLabel = "تهران"
    private var activeBiome = RoadBiome.DESERT_HIGHWAY
    private var voiceSeq = 0
    private var highSpeedVoiceCd = 0f
    private var brakeVoiceCd = 0f
    private var lowFuelVoiceSaid = false
    private var nightVoiceSaid = false
    private var scoldVoiceCd = 0f
    private var potholeVoiceCd = 0f
    private var nearMissCount = 0
    private var nearMissSeq = 0
    private var roadCoinsCollected = 0
    private var roadCoinBonus = 0
    private var coinCollectSeq = 0
    private var lastCoinValue = 25

    var throttlePressed: Boolean = false
    var brakePressed: Boolean = false
    var steerInput: Float = 0f

    private fun emitVoice(event: NaserVoiceEvent) {
        voiceSeq += 1
        state = state.copy(
            voiceEvent = event,
            voiceEventSeq = voiceSeq,
            cbSpeakerFa = "ناصر شوفر",
            cbMessageFa = event.subtitleFa
        )
        cbTimer = 4.2f
    }

    fun resetTrip(
        truck: TruckSpec,
        engineLevel: Int,
        tankLevel: Int,
        brakeLevel: Int,
        bodyLevel: Int,
        wheelGripBonus: Float,
        initialFuel: Float,
        initialDamage: Float,
        distanceKm: Int,
        weather: WeatherType,
        fromCityFa: String,
        toCityFa: String,
        biome: RoadBiome = RoadBiome.DESERT_HIGHWAY
    ) {
        maxSpeedKmh = truck.baseMaxSpeedKmh + (engineLevel - 1) * 7.5f
        accelPower = truck.baseAccel + (engineLevel - 1) * 0.14f
        brakePower = truck.baseBraking + (brakeLevel - 1) * 0.18f
        handling = truck.baseHandling + wheelGripBonus + (brakeLevel - 1) * 0.05f
        armorFactor = (1f - (bodyLevel - 1) * 0.12f).coerceAtLeast(0.45f)
        fuelBurnFactor = (1f - (engineLevel - 1) * 0.06f).coerceAtLeast(0.68f)
        val maxFuel = truck.baseFuelTank + (tankLevel - 1) * 20f
        originCityLabel = fromCityFa
        targetCityLabel = toCityFa
        activeBiome = biome

        val playableKm = distanceKm.toFloat().coerceAtLeast(18f)
        val targetSec = (playableKm * 2.2f).coerceIn(55f, 160f)
        rivalSpeedKmh = (truck.baseMaxSpeedKmh * 0.72f).coerceIn(60f, 84f)

        state = DrivingSnapshot(
            speedKmh = 0f,
            fuel = initialFuel.coerceIn(15f, maxFuel),
            maxFuel = maxFuel,
            damage = initialDamage.coerceIn(0f, 85f),
            totalDistanceKm = playableKm,
            rivalDistanceKm = 0.65f,
            phase = TripPhase.LOADING,
            phaseProgress = 0f,
            weather = weather,
            biome = biome,
            dayTime = 0.34f + Random.nextFloat() * 0.24f,
            targetTimeSec = targetSec,
            cbSpeakerFa = "رضا ترک‌سوار (رقیب)",
            cbMessageFa = "مسیر «${biome.labelFa}» فعاله ناصر! زودتر از من برسی $toCityFa جایزه می‌گیری!",
            statusAlertFa = "در حال بارگیری در $fromCityFa..."
        )
        alertTimer = 2.5f
        cbTimer = 4.6f
        fineCooldown = 0f
        nextPropSpawnZ = 0.09f
        nextMountainSpawnZ = 0.14f
        nextHazardSpawnZ = 0.28f
        nextCoinSpawnZ = 0.20f
        throttlePressed = false
        brakePressed = false
        steerInput = 0f
        highSpeedVoiceCd = 2f
        brakeVoiceCd = 2f
        lowFuelVoiceSaid = false
        nightVoiceSaid = false
        scoldVoiceCd = 2f
        potholeVoiceCd = 1f
        nearMissCount = 0
        nearMissSeq = 0
        roadCoinsCollected = 0
        roadCoinBonus = 0
        coinCollectSeq = 0
        lastCoinValue = 25

        for (i in propsPool.indices) propsPool[i].active = false
        for (i in hazardsPool.indices) hazardsPool[i].active = false
        for (i in coinsPool.indices) coinsPool[i].active = false

        // Populate rich roadside scenery immediately (trees, buildings, pylons, mosques, shops)
        for (i in 0 until 20) {
            spawnProp(0.10f + i * 0.046f, side = if (i % 2 == 0) -1f else 1f)
        }
        // Populate towering outer background landmarks (mountains & cliffs)
        for (i in 0 until 10) {
            spawnBackdropLandmark(0.16f + i * 0.09f, side = if (i % 2 == 0) -1f else 1f)
        }
        // Spawn an iconic overhead freeway gantry right ahead!
        propsPool.firstOrNull { !it.active }?.apply {
            active = true
            z = 0.62f
            side = 0f
            extraOffset = 0f
            scaleMul = 1f
            type = RoadsideType.OVERHEAD_GANTRY
            signText = "$toCityFa ← حد مجاز ۸۵"
        }
        for (i in 0 until 5) {
            spawnHazard(0.32f + i * 0.14f)
        }
        // Seed an enticing welcoming trail of spinning Bahar Azadi gold coins straight ahead!
        spawnCoinTrail(startZ = 0.36f, preferredLane = 0f, count = 3)
    }

    fun setGear(gear: DriveGear) {
        if (state.phase != TripPhase.DRIVING) return
        state = state.copy(gear = gear)
    }

    fun toggleHandbrake() { state = state.copy(handbrakeOn = !state.handbrakeOn) }
    fun toggleHeadlights() { state = state.copy(headlightsOn = !state.headlightsOn) }
    fun toggleTurnSignal(sig: Int) {
        state = state.copy(turnSignal = if (state.turnSignal == sig) 0 else sig)
    }
    fun shiftCameraOrbit(delta: Float) {
        state = state.copy(cameraOrbitX = (state.cameraOrbitX + delta).coerceIn(-1f, 1f))
    }

    fun triggerHorn(): Boolean {
        if (state.phase != TripPhase.DRIVING) return false
        var scaredAnySheep = false
        for (h in hazardsPool) {
            if (h.active && h.type == HazardType.SHEEP_CROSSING && h.z < 0.72f) {
                h.moveDir = if (h.laneX >= 0f) 1.9f else -1.9f
                scaredAnySheep = true
            }
        }
        state = state.copy(
            hornsUsed = state.hornsUsed + 1,
            statusAlertFa = if (scaredAnySheep) "بوووق! گله گوسفندان کنار رفتند!" else "بوووق ۱۰۱۱ ناصر شوفر!"
        )
        alertTimer = 1.8f
        return true
    }

    fun quickRefuel() {
        state = state.copy(fuel = state.maxFuel, statusAlertFa = "باک پر شد! یا علی به راهت ادامه بده.")
        alertTimer = 2.0f
    }

    fun quickRepair() {
        state = state.copy(damage = 0f, statusAlertFa = "اکبر ماشین رو مثل صفر تحویل داد!")
        alertTimer = 2.0f
    }

    fun step(dtRaw: Float, steeringSensitivity: Float, dayNightSpeed: Float, drawDust: Boolean) {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)

        for (cloud in clouds) {
            cloud.x += cloud.speed * dt
            if (cloud.x > 1.25f) cloud.x = -0.25f
        }
        for (bird in birds) {
            bird.x -= bird.speed * dt
            bird.flapPhase += dt * 7.5f
            if (bird.x < -0.1f) {
                bird.x = 1.12f
                bird.y = 0.09f + Random.nextFloat() * 0.16f
            }
        }
        if (drawDust || state.weather == WeatherType.SNOWY) {
            val isSnow = state.weather == WeatherType.SNOWY
            for (p in dustParticles) {
                if (isSnow) {
                    p.x += (p.vx * 0.6f + sin(state.elapsedSec * 2f + p.size) * 0.03f) * dt
                    p.y += (0.18f + p.size * 0.02f) * dt
                    p.life += dt * 0.3f
                    if (p.y > 1.02f || p.x < -0.05f) {
                        p.x = Random.nextFloat() * 1.1f
                        p.y = -0.02f
                        p.life = 0f
                    }
                } else {
                    p.x += p.vx * dt * (if (state.weather == WeatherType.DUSTY) 1.8f else 0.9f)
                    p.y += p.vy * dt
                    p.life += dt * 0.6f
                    if (p.x < -0.05f || p.life > 1f) {
                        p.x = 1.04f
                        p.y = 0.35f + Random.nextFloat() * 0.6f
                        p.life = 0f
                    }
                }
            }
        }

        if (alertTimer > 0f) {
            alertTimer -= dt
            if (alertTimer <= 0f) state = state.copy(statusAlertFa = null)
        }
        if (cbTimer > 0f) {
            cbTimer -= dt
            if (cbTimer <= 0f) state = state.copy(cbMessageFa = null)
        }
        if (fineCooldown > 0f) fineCooldown -= dt
        if (highSpeedVoiceCd > 0f) highSpeedVoiceCd -= dt
        if (brakeVoiceCd > 0f) brakeVoiceCd -= dt
        if (scoldVoiceCd > 0f) scoldVoiceCd -= dt
        if (potholeVoiceCd > 0f) potholeVoiceCd -= dt

        when (state.phase) {
            TripPhase.LOADING -> {
                val p = state.phaseProgress + dt * 0.48f
                state = if (p >= 1f) {
                    alertTimer = 2.2f
                    voiceSeq += 1
                    cbTimer = 4.2f
                    state.copy(
                        phase = TripPhase.DRIVING,
                        phaseProgress = 1f,
                        statusAlertFa = "بارگیری تمام شد! رقیب جلوئه، گازشو بگیر!",
                        voiceEvent = NaserVoiceEvent.START_DRIVE,
                        voiceEventSeq = voiceSeq,
                        cbSpeakerFa = "ناصر شوفر",
                        cbMessageFa = NaserVoiceEvent.START_DRIVE.subtitleFa
                    )
                } else state.copy(phaseProgress = p)
                return
            }
            TripPhase.UNLOADING -> {
                val p = state.phaseProgress + dt * 0.45f
                state = if (p >= 1f) state.copy(phase = TripPhase.COMPLETED, phaseProgress = 1f)
                else state.copy(phaseProgress = p, speedKmh = (state.speedKmh * 0.9f).coerceAtLeast(0f))
                return
            }
            TripPhase.COMPLETED, TripPhase.OUT_OF_FUEL, TripPhase.WRECKED -> return
            TripPhase.DRIVING -> Unit
        }

        val nextDayTime = (state.dayTime + dt * 0.0085f * dayNightSpeed) % 1f
        val autoHeadlights = nextDayTime < 0.22f || nextDayTime > 0.78f
        val blinkOn = ((state.elapsedSec * 2.6f).toInt() % 2 == 0)
        val sirenFlash = ((state.elapsedSec * 7.5f).toInt() % 2 == 0)

        // Compute real road slope & curvature at player position
        val slope = RoadSpline.slopeAtPlayer(state.scrollZ, activeBiome.hillIntensity)
        val slopeGradePercent = (slope * 9.5f).roundToInt().coerceIn(-12, 12)
        val gravityEffect = -slope * 13.5f // uphill slows truck, downhill pulls truck faster!

        var speed = state.speedKmh
        val handbrakeDrag = if (state.handbrakeOn) 68f else 0f
        when {
            brakePressed -> {
                if (speed > 0f) speed = (speed - (62f * brakePower + handbrakeDrag - gravityEffect * 0.4f) * dt).coerceAtLeast(0f)
                else if (state.gear == DriveGear.REVERSE && !state.handbrakeOn) speed = (speed - 22f * accelPower * dt).coerceAtLeast(-28f)
            }
            throttlePressed && !state.handbrakeOn -> {
                when (state.gear) {
                    DriveGear.FORWARD -> {
                        val drag = 0.08f + (speed / maxSpeedKmh) * 0.45f
                        val climbCap = if (slope > 0.25f) maxSpeedKmh * 0.92f else maxSpeedKmh * (if (slope < -0.25f) 1.08f else 1f)
                        speed = (speed + (40f * accelPower * (1f - drag * 0.65f) + gravityEffect) * dt).coerceIn(0f, climbCap)
                    }
                    DriveGear.REVERSE -> speed = (speed - 24f * accelPower * dt).coerceAtLeast(-28f)
                    DriveGear.NEUTRAL -> speed = (speed + gravityEffect * dt) * (1f - dt * 0.45f)
                }
            }
            else -> {
                val decel = (11f + handbrakeDrag) * dt
                if (speed > 0f) speed = (speed - decel + gravityEffect * dt * 0.65f).coerceAtLeast(0f)
                else if (speed < 0f) speed = (speed + decel).coerceAtMost(0f)
            }
        }

        val worldScroll = state.scrollZ + speed * dt * 0.012f
        val curve = RoadSpline.curvatureAt(worldScroll, 0.20f, activeBiome.curveIntensity)
        val aheadCurve = RoadSpline.curvatureAt(worldScroll, 0.62f, activeBiome.curveIntensity)
        val upcomingCurveDir = when {
            aheadCurve > 0.42f -> 1 // right bend
            aheadCurve < -0.42f -> -1 // left bend
            else -> 0
        }
        val hill = RoadSpline.hillElevationOffset(worldScroll, 0.85f, activeBiome.hillIntensity)

        val steerTarget = steerInput.coerceIn(-1f, 1f)
        val smoothSteer = state.steerAngle + (steerTarget - state.steerAngle) * (dt * 9.5f).coerceAtMost(1f)
        val speedFactor = (abs(speed) / 42f).coerceIn(0f, 1.38f)
        val directionSign = if (speed >= -0.1f) 1f else -1f
        // Smooth centrifugal curve pull tuned for the wider multi-lane highway
        val snowSlip = if (activeBiome == RoadBiome.SNOW_PASS) 1.15f else 1.0f
        var roadX = state.roadX + (smoothSteer * handling * steeringSensitivity * 1.44f * directionSign - curve * 0.48f * snowSlip) * speedFactor * dt
        var damage = state.damage
        var bump = state.bumpOffset * (1f - dt * 9f).coerceAtLeast(0f)
        var hitFlash = (state.hitFlash - dt * 2.8f).coerceAtLeast(0f)
        var policeFines = state.policeFines

        if (abs(roadX) > 1.10f && abs(speed) > 15f) {
            roadX = roadX.coerceIn(-1.26f, 1.26f)
            speed *= (1f - dt * 0.50f)
            bump = sin(worldScroll * 38f).toFloat() * 6f
            damage = (damage + dt * 1.6f * armorFactor).coerceAtMost(100f)
        } else roadX = roadX.coerceIn(-1.26f, 1.26f)

        val uphillFuelExtra = if (slope > 0f) 1f + slope * 0.25f else 0.88f
        val fuelBurn = if (abs(speed) > 1f) (0.24f + abs(speed) / maxSpeedKmh * 0.60f) * fuelBurnFactor * uphillFuelExtra * dt else 0.03f * dt
        val nextFuel = (state.fuel - fuelBurn).coerceAtLeast(0f)

        // Voice trigger: Low Fuel
        if (nextFuel / state.maxFuel < 0.24f && !lowFuelVoiceSaid) {
            lowFuelVoiceSaid = true
            emitVoice(NaserVoiceEvent.LOW_FUEL)
        } else if (nextFuel / state.maxFuel > 0.45f) {
            lowFuelVoiceSaid = false
        }

        // Voice trigger: Hard Braking at speed
        if (brakePressed && speed > 52f && brakeVoiceCd <= 0f) {
            brakeVoiceCd = 11f
            emitVoice(NaserVoiceEvent.BRAKE)
        }

        // Voice trigger: High Speed warning
        if (speed > 86f && highSpeedVoiceCd <= 0f) {
            highSpeedVoiceCd = 16f
            emitVoice(NaserVoiceEvent.HIGH_SPEED)
        }

        // Voice trigger: Nightfall monologue
        val isNightNow = nextDayTime < 0.21f || nextDayTime > 0.74f
        if (isNightNow && !nightVoiceSaid) {
            nightVoiceSaid = true
            emitVoice(NaserVoiceEvent.NIGHT)
        } else if (!isNightNow && nextDayTime in 0.30f..0.65f) {
            nightVoiceSaid = false
        }

        // Roadside Props & Police radar check
        val zDelta = speed * dt * 0.0086f
        var nearGas = false
        var nearRepair = false
        var policeAhead = false
        var closestPoliceZ = -1f
        for (prop in propsPool) {
            if (!prop.active) continue
            prop.z -= zDelta
            if (prop.z in 0.05f..0.28f) {
                if (prop.type == RoadsideType.GAS_STATION) nearGas = true
                if (prop.type == RoadsideType.REPAIR_SHOP) nearRepair = true
            }
            if (prop.type == RoadsideType.POLICE_CHECKPOINT && prop.z in 0.05f..0.95f) {
                policeAhead = true
                closestPoliceZ = prop.z
                if (prop.z in 0.08f..0.22f && abs(speed) > state.speedLimitKmh + 4 && fineCooldown <= 0f) {
                    fineCooldown = 6f
                    policeFines += 85
                    hitFlash = 0.45f
                    if (scoldVoiceCd <= 0f) {
                        scoldVoiceCd = 8f
                        emitVoice(NaserVoiceEvent.SCOLD)
                    } else {
                        state = state.copy(
                            cbSpeakerFa = "پلیس راه (بی‌سیم)",
                            cbMessageFa = "توقف کنید! سرعت غیرمجاز در جاده: جریمه ۸۵ سکه ثبت شد!"
                        )
                        cbTimer = 3.8f
                    }
                }
            }
            if (prop.z < -0.08f || prop.z > 1.18f) prop.active = false
        }
        nextPropSpawnZ -= zDelta
        if (nextPropSpawnZ <= 0f) {
            spawnProp(1.0f, side = -1f)
            spawnProp(1.04f, side = 1f)
            nextPropSpawnZ = 0.085f + Random.nextFloat() * 0.035f
        }
        nextMountainSpawnZ -= zDelta
        if (nextMountainSpawnZ <= 0f) {
            spawnBackdropLandmark(1.05f, side = -1f)
            spawnBackdropLandmark(1.08f, side = 1f)
            nextMountainSpawnZ = 0.16f + Random.nextFloat() * 0.06f
        }

        // Hazards & AI Traffic (with same-lane anti-stacking cruise control so cars never overlap)
        val rivalVisibleZCheck = run {
            val gap = state.rivalDistanceKm - state.distanceTraveledKm
            if (gap in 0.02f..1.4f) (gap / 1.4f).coerceIn(0.14f, 0.96f) else -1f
        }
        for (h in hazardsPool) {
            if (!h.active) continue
            val isMovingVehicle = h.type == HazardType.AI_PAYKAN ||
                h.type == HazardType.AI_PRIDE ||
                h.type == HazardType.AI_TRACTOR ||
                h.type == HazardType.AI_TRUCK ||
                h.type == HazardType.POLICE_PATROL
            var effectiveAiSpeed = h.speed
            if (isMovingVehicle) {
                for (other in hazardsPool) {
                    if (!other.active || other === h) continue
                    val otherMoving = other.type == HazardType.AI_PAYKAN ||
                        other.type == HazardType.AI_PRIDE ||
                        other.type == HazardType.AI_TRACTOR ||
                        other.type == HazardType.AI_TRUCK ||
                        other.type == HazardType.POLICE_PATROL
                    if (!otherMoving) continue
                    val zGap = other.z - h.z
                    if (zGap > 0f && zGap < 0.22f && abs(other.laneX - h.laneX) < 0.36f) {
                        effectiveAiSpeed = minOf(effectiveAiSpeed, other.speed * if (zGap < 0.14f) 0.72f else 0.96f)
                        if (zGap < 0.11f) {
                            h.z = (other.z - 0.11f).coerceAtLeast(-0.07f)
                        }
                    }
                }
            }
            val relSpeed = if (h.type == HazardType.POTHOLE || h.type == HazardType.CRACK || h.type == HazardType.SHEEP_CROSSING) zDelta
            else (speed - effectiveAiSpeed) * dt * 0.0086f
            h.z -= relSpeed
            if (h.type == HazardType.POLICE_PATROL && h.z in 0.05f..0.95f) {
                policeAhead = true
                if (closestPoliceZ < 0f || h.z < closestPoliceZ) closestPoliceZ = h.z
            }
            if (h.type == HazardType.SHEEP_CROSSING) {
                h.laneX += h.moveDir * dt * 0.34f
                if (h.laneX > 1.35f) h.moveDir = -0.9f
                if (h.laneX < -1.35f) h.moveDir = 0.9f
            }
            if (h.hitCooldown > 0f) h.hitCooldown -= dt

            if (h.z in 0.06f..0.16f && h.hitCooldown <= 0f && abs(h.laneX - roadX) < hitWidth(h.type)) {
                h.hitCooldown = 1.2f
                val dmgHit = when (h.type) {
                    HazardType.POTHOLE -> 5.5f
                    HazardType.CRACK -> 2.5f
                    HazardType.SHEEP_CROSSING -> 12f
                    HazardType.AI_TRACTOR -> 15f
                    HazardType.AI_TRUCK -> 18f
                    HazardType.POLICE_PATROL -> 20f
                    else -> 11f
                } * armorFactor
                damage = (damage + dmgHit).coerceAtMost(100f)
                speed *= when (h.type) {
                    HazardType.CRACK -> 0.93f
                    HazardType.POTHOLE -> 0.80f
                    else -> 0.58f
                }
                bump = 14f
                hitFlash = 1f
                alertTimer = 1.8f
                state = state.copy(
                    statusAlertFa = when (h.type) {
                        HazardType.POTHOLE -> "ای بابا! افتادیم تو چاله!"
                        HazardType.CRACK -> "آسفالت ترک خورده بود!"
                        HazardType.SHEEP_CROSSING -> "مواظب گوسفندای عمو حسن باش! بوق بزن!"
                        HazardType.POLICE_PATROL -> "اوه! برخورد با گشت پلیس راه!"
                        HazardType.AI_TRACTOR -> "برخورد با تراکتور روستایی!"
                        else -> "اوووه! تصادف! فرمون رو نگه دار!"
                    }
                )
                when (h.type) {
                    HazardType.POTHOLE, HazardType.CRACK -> {
                        if (potholeVoiceCd <= 0f) {
                            potholeVoiceCd = 6f
                            emitVoice(NaserVoiceEvent.POTHOLE)
                        }
                    }
                    else -> {
                        if (scoldVoiceCd <= 0f) {
                            scoldVoiceCd = 6.5f
                            emitVoice(NaserVoiceEvent.SCOLD)
                        }
                    }
                }
            }
            // Near-miss overtake thrill reward when slicing cleanly past moving vehicles or sheep
            if (!h.nearMissed && h.hitCooldown <= 0f && h.z in 0.04f..0.11f &&
                h.type != HazardType.POTHOLE && h.type != HazardType.CRACK && speed > 36f
            ) {
                val dx = abs(h.laneX - roadX)
                val hw = hitWidth(h.type)
                if (dx in hw..(hw + 0.30f)) {
                    h.nearMissed = true
                    nearMissCount += 1
                    nearMissSeq += 1
                }
            }
            if (h.z < -0.08f || h.z > 1.06f) h.active = false
        }
        nextHazardSpawnZ -= zDelta
        if (nextHazardSpawnZ <= 0f && speed > 8f) {
            spawnHazard(0.98f, rivalVisibleZCheck)
            nextHazardSpawnZ = 0.28f + Random.nextFloat() * 0.22f
        }

        // Spinning Bahar Azadi gold coins movement, generous pickup check & trail spawning
        for (c in coinsPool) {
            if (!c.active) continue
            c.z -= zDelta
            if (c.z in 0.04f..0.18f && abs(c.laneX - roadX) < 0.44f) {
                c.active = false
                roadCoinsCollected += 1
                roadCoinBonus += c.valueCoins
                coinCollectSeq += 1
                lastCoinValue = c.valueCoins
            } else if (c.z < -0.06f || c.z > 1.08f) {
                c.active = false
            }
        }
        nextCoinSpawnZ -= zDelta
        if (nextCoinSpawnZ <= 0f && speed > 8f) {
            spawnCoinTrail(startZ = 0.88f, preferredLane = null, count = 3 + Random.nextInt(2))
            nextCoinSpawnZ = 0.42f + Random.nextFloat() * 0.28f
        }

        // Trip & King of the Road Rival Progression
        val deltaKm = (abs(speed) / 3600f) * dt * 16f
        val newDist = (state.distanceTraveledKm + (if (speed >= 0f) deltaKm else 0f)).coerceAtMost(state.totalDistanceKm)
        val rivalDeltaKm = (rivalSpeedKmh / 3600f) * dt * 16f
        val prevRivalGap = state.rivalDistanceKm - state.distanceTraveledKm
        val newRivalDist = (state.rivalDistanceKm + rivalDeltaKm).coerceAtMost(state.totalDistanceKm + 0.5f)
        val rivalGapKm = newRivalDist - newDist
        val rivalDeltaMeters = (rivalGapKm * 1000f).toInt()
        val rivalVisibleZ = if (rivalGapKm in 0.02f..1.4f) (rivalGapKm / 1.4f).coerceIn(0.14f, 0.96f) else -1f

        if (prevRivalGap > 0f && rivalGapKm <= 0f) {
            state = state.copy(
                cbSpeakerFa = "ناصر شوفر (بی‌سیم)",
                cbMessageFa = "ماشالله! از رضا ترک‌سوار سبقت گرفتیم! خدا پشت و پناهمون!"
            )
            cbTimer = 4.0f
        } else if (policeAhead && cbTimer <= 0f && abs(speed) > state.speedLimitKmh) {
            state = state.copy(
                cbSpeakerFa = "هشدار رادار",
                cbMessageFa = "پلیس راه جلوئه! سرعت رو بیار زیر ۸۵ کیلومتر بر ساعت!"
            )
            cbTimer = 3.2f
        }

        // Realistic 5-speed diesel gear & RPM calculation
        val speedRatio = (abs(speed) / maxSpeedKmh).coerceIn(0f, 1f)
        val gearNumber = when {
            speed < 1f -> 1
            speedRatio < 0.22f -> 1
            speedRatio < 0.42f -> 2
            speedRatio < 0.62f -> 3
            speedRatio < 0.82f -> 4
            else -> 5
        }
        val rpmInGear = ((speedRatio * 5f) % 1f)
        val rpm = (0.20f + rpmInGear * 0.65f + (if (throttlePressed) 0.14f else 0f) + (if (slope > 0.2f) 0.08f else 0f)).coerceIn(0.15f, 1f)

        val progress = (newDist / state.totalDistanceKm).coerceIn(0f, 1f)
        val nextPhase = when {
            nextFuel <= 0f -> TripPhase.OUT_OF_FUEL
            damage >= 100f -> TripPhase.WRECKED
            progress >= 1f -> TripPhase.UNLOADING
            else -> TripPhase.DRIVING
        }

        state = state.copy(
            speedKmh = speed,
            rpmRatio = rpm,
            gearNumber = gearNumber,
            steerAngle = smoothSteer,
            roadX = roadX,
            fuel = nextFuel,
            damage = damage,
            distanceTraveledKm = newDist,
            progress = progress,
            dayTime = nextDayTime,
            curveAtPlayer = curve,
            hillPhase = hill,
            slopeGradePercent = slopeGradePercent,
            upcomingCurveDir = upcomingCurveDir,
            biome = activeBiome,
            phase = nextPhase,
            phaseProgress = if (nextPhase == TripPhase.UNLOADING) 0f else state.phaseProgress,
            headlightsOn = state.headlightsOn || autoHeadlights,
            blinkOn = blinkOn,
            nearGasStation = nearGas,
            nearRepairShop = nearRepair,
            hitFlash = hitFlash,
            bumpOffset = bump,
            rivalDistanceKm = newRivalDist,
            rivalVisibleZ = rivalVisibleZ,
            rivalDeltaMeters = rivalDeltaMeters,
            policeAlertActive = policeAhead,
            policeSirenFlash = sirenFlash,
            policeFines = policeFines,
            policeBlipZ = closestPoliceZ,
            scrollZ = worldScroll,
            elapsedSec = state.elapsedSec + dt,
            statusAlertFa = if (nextPhase == TripPhase.UNLOADING) "رسیدیم $targetCityLabel! در حال تخلیه بار..." else state.statusAlertFa,
            nearMissCount = nearMissCount,
            nearMissSeq = nearMissSeq,
            roadCoinsCollected = roadCoinsCollected,
            roadCoinBonus = roadCoinBonus,
            coinCollectSeq = coinCollectSeq,
            lastCoinValue = lastCoinValue
        )
    }

    private fun hitWidth(type: HazardType): Float = when (type) {
        HazardType.POTHOLE -> 0.34f
        HazardType.CRACK -> 0.38f
        HazardType.SHEEP_CROSSING -> 0.36f
        HazardType.AI_TRACTOR -> 0.42f
        HazardType.AI_TRUCK -> 0.44f
        HazardType.POLICE_PATROL -> 0.40f
        else -> 0.38f
    }

    /** Spawns giant outer mountains, rock cliffs, or industrial skyline silhouettes beside the highway. */
    private fun spawnBackdropLandmark(z: Float, side: Float) {
        // Keep right side open to showcase the sparkling turquoise Persian Gulf sea on coastal map!
        if (activeBiome == RoadBiome.PERSIAN_GULF_COAST && side > 0f) return
        val slot = propsPool.firstOrNull { !it.active } ?: return
        val type = when (activeBiome) {
            RoadBiome.DESERT_HIGHWAY -> if (Random.nextInt(10) < 7) RoadsideType.MOUNTAIN_PEAK else RoadsideType.SILO_FACTORY
            RoadBiome.NORTH_FOREST -> if (Random.nextInt(10) < 6) RoadsideType.MOUNTAIN_PEAK else RoadsideType.TALL_FOREST_TREE
            RoadBiome.ZAGROS_MOUNTAIN -> RoadsideType.MOUNTAIN_PEAK
            RoadBiome.PERSIAN_GULF_COAST -> if (Random.nextInt(10) < 6) RoadsideType.APARTMENT_BUILDING else RoadsideType.MOUNTAIN_PEAK
            RoadBiome.CANYON_PASS -> RoadsideType.MOUNTAIN_PEAK
            RoadBiome.SNOW_PASS -> RoadsideType.MOUNTAIN_PEAK
        }
        slot.active = true
        slot.z = z
        slot.side = side
        slot.extraOffset = 1.45f + Random.nextFloat() * 0.95f
        slot.scaleMul = 1.15f + Random.nextFloat() * 0.55f
        slot.type = type
        slot.variant = Random.nextInt(4)
        slot.signText = if (type == RoadsideType.SILO_FACTORY) "کارخانه" else ""
    }

    private fun spawnProp(z: Float, side: Float) {
        val slot = propsPool.firstOrNull { !it.active } ?: return
        // On coastal highway right side, scatter palms & occasional light sign so sea view sparkles
        if (activeBiome == RoadBiome.PERSIAN_GULF_COAST && side > 0f) {
            slot.active = true
            slot.z = z
            slot.side = side
            slot.extraOffset = 0.05f + Random.nextFloat() * 0.25f
            slot.scaleMul = 0.95f + Random.nextFloat() * 0.35f
            slot.type = if (Random.nextInt(10) < 8) RoadsideType.PALM_TREE else RoadsideType.DIRECTION_SIGN
            slot.variant = Random.nextInt(3)
            slot.signText = if (slot.type == RoadsideType.DIRECTION_SIGN) "$originCityLabel ← $targetCityLabel" else ""
            return
        }

        val roll = Random.nextInt(100)
        val type = when {
            roll < 6 -> RoadsideType.OVERHEAD_GANTRY
            roll < 12 -> RoadsideType.POLICE_CHECKPOINT
            roll < 18 -> RoadsideType.GAS_STATION
            roll < 24 -> RoadsideType.REPAIR_SHOP
            roll < 30 -> RoadsideType.BAKERY
            roll < 35 -> RoadsideType.SUPERMARKET
            roll < 40 -> RoadsideType.BUS_STATION
            roll < 48 -> RoadsideType.APARTMENT_BUILDING
            roll < 54 -> RoadsideType.MOSQUE_DOME
            roll < 60 -> RoadsideType.SILO_FACTORY
            roll < 68 -> RoadsideType.POWER_PYLON
            roll < 74 -> RoadsideType.VILLAGE_HOUSE
            roll < 80 -> RoadsideType.DIRECTION_SIGN
            else -> when (activeBiome) {
                RoadBiome.PERSIAN_GULF_COAST -> RoadsideType.PALM_TREE
                RoadBiome.NORTH_FOREST, RoadBiome.SNOW_PASS -> RoadsideType.TALL_FOREST_TREE
                RoadBiome.ZAGROS_MOUNTAIN -> if (Random.nextBoolean()) RoadsideType.TALL_FOREST_TREE else RoadsideType.CYPRESS_TREE
                else -> if (Random.nextBoolean()) RoadsideType.PALM_TREE else RoadsideType.CYPRESS_TREE
            }
        }
        slot.active = true
        slot.z = z
        slot.side = if (type == RoadsideType.OVERHEAD_GANTRY) 0f else side
        slot.extraOffset = when (type) {
            RoadsideType.APARTMENT_BUILDING, RoadsideType.MOSQUE_DOME, RoadsideType.SILO_FACTORY -> 0.55f + Random.nextFloat() * 0.45f
            RoadsideType.POWER_PYLON -> 0.35f + Random.nextFloat() * 0.4f
            RoadsideType.TALL_FOREST_TREE, RoadsideType.PALM_TREE -> 0.12f + Random.nextFloat() * 0.55f
            else -> (Random.nextFloat() * 0.25f)
        }
        slot.scaleMul = 0.92f + Random.nextFloat() * 0.34f
        slot.type = type
        slot.variant = Random.nextInt(4)
        slot.signText = when (type) {
            RoadsideType.DIRECTION_SIGN -> "$originCityLabel ← $targetCityLabel"
            RoadsideType.OVERHEAD_GANTRY -> "$targetCityLabel • حد مجاز ۸۵"
            else -> type.signFa
        }
    }

    private fun spawnHazard(z: Float, rivalVisibleZ: Float = -1f) {
        val slot = hazardsPool.firstOrNull { !it.active } ?: return
        val lanes = listOf(-0.68f, 0f, 0.68f)
        val roll = Random.nextInt(100)
        val type = when {
            roll < 20 -> HazardType.POTHOLE
            roll < 32 -> HazardType.CRACK
            roll < 46 -> HazardType.SHEEP_CROSSING
            roll < 58 -> HazardType.AI_PAYKAN
            roll < 70 -> HazardType.AI_PRIDE
            roll < 80 -> HazardType.AI_TRACTOR
            roll < 90 -> HazardType.POLICE_PATROL
            else -> HazardType.AI_TRUCK
        }
        val minZGap = if (type == HazardType.POTHOLE || type == HazardType.CRACK) 0.18f else 0.26f
        val freeLanes = lanes.filter { candidateX ->
            val clearOfHazards = hazardsPool.none { other ->
                other.active && abs(other.z - z) < minZGap && abs(other.laneX - candidateX) < 0.44f
            }
            val clearOfRival = rivalVisibleZ < 0f ||
                abs(rivalVisibleZ - z) >= 0.26f ||
                abs(state.rivalLaneX - candidateX) >= 0.48f
            clearOfHazards && clearOfRival
        }
        // For sheep crossing, avoid spawning on top of another active sheep flock or close vehicle
        if (type == HazardType.SHEEP_CROSSING) {
            val sheepZoneClear = hazardsPool.none { other ->
                other.active && abs(other.z - z) < 0.24f
            }
            if (!sheepZoneClear) return
        } else if (freeLanes.isEmpty()) {
            return
        }
        slot.active = true
        slot.z = z
        slot.type = type
        slot.laneX = if (type == HazardType.SHEEP_CROSSING) (if (Random.nextBoolean()) -0.95f else 0.95f) else freeLanes.random()
        slot.moveDir = if (type == HazardType.SHEEP_CROSSING) (if (slot.laneX < 0f) 0.95f else -0.95f) else 0f
        slot.speed = when (type) {
            HazardType.AI_TRACTOR -> 28f
            HazardType.AI_TRUCK -> 48f
            HazardType.AI_PAYKAN -> 56f
            HazardType.AI_PRIDE -> 64f
            HazardType.POLICE_PATROL -> 62f
            else -> 0f
        }
        slot.hitCooldown = 0f
        slot.colorVariant = Random.nextInt(4)
        slot.nearMissed = false
    }

    /** Spawns a line of spinning Bahar Azadi gold coins along a safe lane clear of immediate hazards. */
    private fun spawnCoinTrail(startZ: Float, preferredLane: Float?, count: Int) {
        val lanes = listOf(-0.68f, 0f, 0.68f)
        val lane = preferredLane ?: lanes.filter { candidate ->
            hazardsPool.none { h -> h.active && abs(h.z - startZ) < 0.22f && abs(h.laneX - candidate) < 0.36f }
        }.ifEmpty { lanes }.random()

        for (i in 0 until count) {
            val slot = coinsPool.firstOrNull { !it.active } ?: break
            slot.active = true
            slot.z = (startZ + i * 0.075f).coerceAtMost(1.02f)
            slot.laneX = lane
            slot.spinOffset = i * 0.65f
            // Last coin in some trails is a shiny rare double-value Bahar Azadi coin!
            slot.valueCoins = if (i == count - 1 && Random.nextInt(4) == 0) 50 else 25
        }
    }
}
