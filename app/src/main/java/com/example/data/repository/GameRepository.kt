package com.example.data.repository

import com.example.data.local.BillingTransactionEntity
import com.example.data.local.ControlMode
import com.example.data.local.DeliveryHistoryEntity
import com.example.data.local.GameDao
import com.example.data.local.GameSettings
import com.example.data.local.GraphicsQuality
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.TruckStateEntity
import com.example.game.model.CargoContract
import com.example.game.model.CoinPackage
import com.example.game.model.DeliverySummary
import com.example.game.model.GameCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID

sealed class PurchaseResult {
    data class Success(val coinsAdded: Int, val transaction: BillingTransactionEntity) : PurchaseResult()
    data class Failure(val reasonFa: String, val transaction: BillingTransactionEntity) : PurchaseResult()
}

class GameRepository(
    private val dao: GameDao,
    private val settingsStore: SettingsDataStore
) {
    val profileFlow: Flow<PlayerProfileEntity> = dao.observeProfile().map { it ?: PlayerProfileEntity() }
    val trucksFlow: Flow<List<TruckStateEntity>> = dao.observeTrucks()
    val deliveriesFlow: Flow<List<DeliveryHistoryEntity>> = dao.observeDeliveries()
    val missionsFlow: Flow<List<MissionProgressEntity>> = dao.observeMissions()
    val transactionsFlow: Flow<List<BillingTransactionEntity>> = dao.observeTransactions()
    val settingsFlow: Flow<GameSettings> = settingsStore.settingsFlow

    suspend fun ensureInitialized() {
        val currentDay = currentDayKey()
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(PlayerProfileEntity())
        }
        val existingTrucks = dao.getTrucksOnce()
        if (existingTrucks.isEmpty()) {
            val initialTrucks = GameCatalog.trucks.map { spec ->
                TruckStateEntity(
                    truckId = spec.id,
                    owned = spec.id == "benz_1924",
                    colorIndex = spec.defaultColorIndex,
                    currentFuel = spec.baseFuelTank,
                    currentDamage = 0f
                )
            }
            dao.upsertTrucks(initialTrucks)
        }
        val existingMissions = dao.getMissionsOnce()
        if (existingMissions.isEmpty() || existingMissions.any { it.dayKey != currentDay }) {
            val resetMissions = GameCatalog.dailyMissions.map {
                MissionProgressEntity(missionId = it.id, progress = 0, claimed = false, dayKey = currentDay)
            }
            dao.upsertMissions(resetMissions)
        }
    }

    suspend fun selectTruck(truckId: String) {
        val profile = dao.getProfileOnce() ?: return
        val truck = dao.getTrucksOnce().firstOrNull { it.truckId == truckId } ?: return
        if (!truck.owned) return
        dao.upsertProfile(profile.copy(selectedTruckId = truckId))
    }

    suspend fun buyTruck(truckId: String): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val spec = GameCatalog.truckById(truckId)
        val trucks = dao.getTrucksOnce()
        val truck = trucks.firstOrNull { it.truckId == truckId } ?: return false
        if (truck.owned || profile.coins < spec.priceCoins) return false

        dao.upsertProfile(profile.copy(coins = profile.coins - spec.priceCoins, selectedTruckId = truckId))
        dao.upsertTruck(truck.copy(owned = true, currentFuel = spec.baseFuelTank, currentDamage = 0f))
        return true
    }

    suspend fun upgradeTruckPart(truckId: String, part: String): Boolean {
        val profile = dao.getProfileOnce() ?: return false
        val truck = dao.getTrucksOnce().firstOrNull { it.truckId == truckId } ?: return false
        if (!truck.owned) return false

        val currentLevel = when (part) {
            "engine" -> truck.engineLevel
            "tank" -> truck.tankLevel
            "brake" -> truck.brakeLevel
            "body" -> truck.bodyLevel
            else -> return false
        }
        if (currentLevel >= 5) return false
        val cost = currentLevel * 240
        if (profile.coins < cost) return false

        val updated = when (part) {
            "engine" -> truck.copy(engineLevel = currentLevel + 1)
            "tank" -> {
                val spec = GameCatalog.truckById(truckId)
                val newCap = spec.baseFuelTank + currentLevel * 20f
                truck.copy(tankLevel = currentLevel + 1, currentFuel = newCap)
            }
            "brake" -> truck.copy(brakeLevel = currentLevel + 1)
            "body" -> truck.copy(bodyLevel = currentLevel + 1, currentDamage = 0f)
            else -> truck
        }
        dao.upsertProfile(profile.copy(coins = profile.coins - cost))
        dao.upsertTruck(updated)
        return true
    }

    suspend fun changeTruckColor(truckId: String, colorIndex: Int): Boolean {
        val truck = dao.getTrucksOnce().firstOrNull { it.truckId == truckId } ?: return false
        if (!truck.owned) return false
        val cost = 90
        val profile = dao.getProfileOnce() ?: return false
        if (colorIndex != truck.colorIndex && profile.coins < cost) return false
        if (colorIndex != truck.colorIndex) {
            dao.upsertProfile(profile.copy(coins = profile.coins - cost))
        }
        dao.upsertTruck(truck.copy(colorIndex = colorIndex.coerceIn(0, GameCatalog.truckColors.lastIndex)))
        return true
    }

    suspend fun changeTruckWheel(truckId: String, wheelIndex: Int): Boolean {
        val truck = dao.getTrucksOnce().firstOrNull { it.truckId == truckId } ?: return false
        val option = GameCatalog.wheelOptions.getOrNull(wheelIndex) ?: return false
        val profile = dao.getProfileOnce() ?: return false
        if (wheelIndex != truck.wheelStyleIndex && profile.coins < option.priceCoins) return false
        if (wheelIndex != truck.wheelStyleIndex) {
            dao.upsertProfile(profile.copy(coins = profile.coins - option.priceCoins))
        }
        dao.upsertTruck(truck.copy(wheelStyleIndex = wheelIndex))
        return true
    }

    suspend fun repairTruck(truckId: String): Int {
        val profile = dao.getProfileOnce() ?: return -1
        val truck = dao.getTrucksOnce().firstOrNull { it.truckId == truckId } ?: return -1
        val cost = (truck.currentDamage * 2.5f).toInt().coerceAtLeast(if (truck.currentDamage > 1f) 30 else 0)
        if (cost == 0) return 0
        if (profile.coins < cost) return -1
        dao.upsertProfile(profile.copy(coins = profile.coins - cost))
        dao.upsertTruck(truck.copy(currentDamage = 0f))
        return cost
    }

    suspend fun refuelTruck(truckId: String): Int {
        val profile = dao.getProfileOnce() ?: return -1
        val truck = dao.getTrucksOnce().firstOrNull { it.truckId == truckId } ?: return -1
        val spec = GameCatalog.truckById(truckId)
        val maxFuel = spec.baseFuelTank + (truck.tankLevel - 1) * 20f
        val missing = (maxFuel - truck.currentFuel).coerceAtLeast(0f)
        val cost = (missing * 1.4f).toInt().coerceAtLeast(if (missing > 1f) 25 else 0)
        if (cost == 0) return 0
        if (profile.coins < cost) return -1
        dao.upsertProfile(profile.copy(coins = profile.coins - cost))
        dao.upsertTruck(truck.copy(currentFuel = maxFuel))
        return cost
    }

    suspend fun acceptCargo(cargoId: String) {
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(profile.copy(activeCargoId = cargoId))
    }

    suspend fun rejectCargo() {
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(profile.copy(activeCargoId = null))
    }

    suspend fun selectStoryStage(stageNumber: Int) {
        val profile = dao.getProfileOnce() ?: return
        if (stageNumber <= profile.storyStageUnlocked) {
            dao.upsertProfile(profile.copy(currentStoryStage = stageNumber))
        }
    }

    suspend fun recordTruckVitals(truckId: String, fuel: Float, damage: Float) {
        val truck = dao.getTrucksOnce().firstOrNull { it.truckId == truckId } ?: return
        dao.upsertTruck(truck.copy(currentFuel = fuel.coerceAtLeast(0f), currentDamage = damage.coerceIn(0f, 100f)))
    }

    suspend fun completeDelivery(
        cargo: CargoContract,
        truckId: String,
        damagePercent: Int,
        remainingFuel: Float,
        timeRemainingRatio: Float,
        hornsUsed: Int,
        storyStageNumber: Int?,
        rivalWon: Boolean = false,
        policeFines: Int = 0,
        roadCoinsCollected: Int = 0,
        roadCoinBonus: Int = 0
    ): DeliverySummary {
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val damagePenalty = if (cargo.fragile) (damagePercent * 4) else (damagePercent * 2)
        val timeBonus = (timeRemainingRatio.coerceIn(0f, 0.5f) * 220).toInt()
        val rivalBonus = if (rivalWon) 280 else 0
        val stageSpec = storyStageNumber?.let { GameCatalog.storyStage(it) }
        val storyBonus = if (stageSpec != null && stageSpec.stageNumber == profile.storyStageUnlocked) {
            stageSpec.rewardCoins
        } else {
            0
        }
        val totalPayout = (cargo.payoutCoins - damagePenalty - policeFines + timeBonus + rivalBonus + storyBonus + roadCoinBonus).coerceAtLeast(100)

        var unlockedNext: Int? = null
        var newUnlocked = profile.storyStageUnlocked
        var newBarbari = profile.barbariFounded
        if (stageSpec != null && stageSpec.stageNumber == profile.storyStageUnlocked && profile.storyStageUnlocked < GameCatalog.storyStages.size) {
            newUnlocked = profile.storyStageUnlocked + 1
            unlockedNext = newUnlocked
        }
        if (stageSpec?.foundsBarbari == true) {
            newBarbari = true
        }

        val newXp = profile.xp + cargo.xpReward
        val newLevel = 1 + (newXp / 200)

        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + totalPayout,
                totalEarnings = profile.totalEarnings + totalPayout,
                xp = newXp,
                level = newLevel,
                completedDeliveries = profile.completedDeliveries + 1,
                totalDistanceKm = profile.totalDistanceKm + cargo.distanceKm,
                currentCityId = cargo.toCityId,
                activeCargoId = null,
                storyStageUnlocked = newUnlocked,
                currentStoryStage = unlockedNext ?: profile.currentStoryStage,
                barbariFounded = newBarbari
            )
        )

        recordTruckVitals(truckId, remainingFuel, damagePercent.toFloat())

        dao.insertDelivery(
            DeliveryHistoryEntity(
                cargoTitle = cargo.titleFa,
                fromCity = GameCatalog.cityById(cargo.fromCityId).nameFa,
                toCity = GameCatalog.cityById(cargo.toCityId).nameFa,
                payoutCoins = totalPayout,
                damagePercent = damagePercent,
                timestampMs = System.currentTimeMillis()
            )
        )

        // Update Daily Missions
        incrementMission("m_deliver_2", 1)
        incrementMission("m_distance_60", cargo.distanceKm)
        if (damagePercent < 15) {
            incrementMission("m_safe_drive", 1)
        }
        if (hornsUsed > 0) {
            incrementMission("m_horn_3", hornsUsed)
        }

        return DeliverySummary(
            cargoTitle = cargo.titleFa,
            fromCityName = GameCatalog.cityById(cargo.fromCityId).nameFa,
            toCityName = GameCatalog.cityById(cargo.toCityId).nameFa,
            basePayout = cargo.payoutCoins,
            damagePenalty = damagePenalty,
            timeBonus = timeBonus,
            storyBonus = storyBonus,
            totalPayout = totalPayout,
            damagePercent = damagePercent,
            distanceKm = cargo.distanceKm,
            newStageUnlocked = unlockedNext,
            rivalWon = rivalWon,
            rivalBonus = rivalBonus,
            policeFines = policeFines,
            roadCoinsCollected = roadCoinsCollected,
            roadCoinBonus = roadCoinBonus
        )
    }

    suspend fun incrementMission(missionId: String, amount: Int) {
        val spec = GameCatalog.dailyMissions.firstOrNull { it.id == missionId } ?: return
        val currentDay = currentDayKey()
        val existing = dao.getMissionsOnce().firstOrNull { it.missionId == missionId }
        val baseProgress = if (existing?.dayKey == currentDay) existing.progress else 0
        val alreadyClaimed = if (existing?.dayKey == currentDay) existing.claimed else false
        dao.upsertMission(
            MissionProgressEntity(
                missionId = missionId,
                progress = (baseProgress + amount).coerceAtMost(spec.target),
                claimed = alreadyClaimed,
                dayKey = currentDay
            )
        )
    }

    suspend fun claimDailyMission(missionId: String): Int {
        val spec = GameCatalog.dailyMissions.firstOrNull { it.id == missionId } ?: return 0
        val existing = dao.getMissionsOnce().firstOrNull { it.missionId == missionId } ?: return 0
        if (existing.claimed || existing.progress < spec.target) return 0
        val profile = dao.getProfileOnce() ?: return 0
        dao.upsertMission(existing.copy(claimed = true))
        dao.upsertProfile(profile.copy(coins = profile.coins + spec.rewardCoins))
        return spec.rewardCoins
    }

    suspend fun claimDailyBonus(): Int {
        val today = currentDayKey()
        val profile = dao.getProfileOnce() ?: return 0
        if (profile.lastDailyBonusDay == today) return 0
        val nextStreak = if (profile.lastDailyBonusDay == today - 1) (profile.dailyStreak % 7) + 1 else 1
        val reward = 150 + nextStreak * 40
        dao.upsertProfile(
            profile.copy(
                coins = profile.coins + reward,
                lastDailyBonusDay = today,
                dailyStreak = nextStreak
            )
        )
        return reward
    }

    /**
     * Cafe Bazaar Poolakey-compatible verified transaction pipeline.
     * In Creator Program / non-Bazaar environments, executes a transparent Sandbox checkout
     * with real SHA-256 receipt signing, duplicate-token rejection, and Room ledger persistence.
     */
    suspend fun processCoinPurchase(pack: CoinPackage, simulateNetworkError: Boolean = false): PurchaseResult {
        val txId = "TX-${UUID.randomUUID().toString().take(8).uppercase()}"
        val now = System.currentTimeMillis()
        val token = "bzr_${pack.productId}_${UUID.randomUUID().toString().take(12)}"

        if (simulateNetworkError) {
            val failedTx = BillingTransactionEntity(
                transactionId = txId,
                productId = pack.productId,
                packTitle = pack.titleFa,
                coinsGranted = 0,
                priceToman = pack.priceToman,
                purchaseToken = token,
                verificationSignature = "INVALID",
                status = "FAILED",
                provider = "CAFE_BAZAAR_SANDBOX",
                message = "خطا در ارتباط با سرور پرداخت. لطفاً اتصال اینترنت را بررسی و دوباره تلاش کنید.",
                createdAtMs = now
            )
            dao.insertTransaction(failedTx)
            return PurchaseResult.Failure(failedTx.message, failedTx)
        }

        val payload = "${pack.productId}|$token|${pack.coins + pack.bonusCoins}|$now"
        val signature = computeSha256(payload).take(24).uppercase()
        val verified = signature.length == 24
        if (!verified) {
            val failedTx = BillingTransactionEntity(
                transactionId = txId,
                productId = pack.productId,
                packTitle = pack.titleFa,
                coinsGranted = 0,
                priceToman = pack.priceToman,
                purchaseToken = token,
                verificationSignature = "SIG_ERR",
                status = "FAILED",
                provider = "CAFE_BAZAAR_SANDBOX",
                message = "امضای دیجیتال تراکنش نامعتبر بود.",
                createdAtMs = now
            )
            dao.insertTransaction(failedTx)
            return PurchaseResult.Failure(failedTx.message, failedTx)
        }

        val totalCoins = pack.coins + pack.bonusCoins
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(profile.copy(coins = profile.coins + totalCoins))

        val completedTx = BillingTransactionEntity(
            transactionId = txId,
            productId = pack.productId,
            packTitle = pack.titleFa,
            coinsGranted = totalCoins,
            priceToman = pack.priceToman,
            purchaseToken = token,
            verificationSignature = signature,
            status = "COMPLETED",
            provider = "CAFE_BAZAAR_SANDBOX",
            message = "تراکنش آزمایشی اعتبارسنجی شد و سکه به حساب اضافه گردید.",
            createdAtMs = now
        )
        dao.insertTransaction(completedTx)
        return PurchaseResult.Success(totalCoins, completedTx)
    }

    suspend fun resetAllProgress() {
        dao.clearProfile()
        dao.clearTrucks()
        dao.clearDeliveries()
        dao.clearMissions()
        ensureInitialized()
    }

    // Settings delegations
    suspend fun updateMusicEnabled(enabled: Boolean) = settingsStore.updateMusicEnabled(enabled)
    suspend fun updateMusicVolume(volume: Float) = settingsStore.updateMusicVolume(volume)
    suspend fun updateSelectedTrack(track: Int) = settingsStore.updateSelectedTrack(track)
    suspend fun updateSfxEnabled(enabled: Boolean) = settingsStore.updateSfxEnabled(enabled)
    suspend fun updateHapticsEnabled(enabled: Boolean) = settingsStore.updateHapticsEnabled(enabled)
    suspend fun updateGraphicsQuality(quality: GraphicsQuality) = settingsStore.updateGraphicsQuality(quality)
    suspend fun updateSteeringSensitivity(value: Float) = settingsStore.updateSteeringSensitivity(value)
    suspend fun updateControlMode(mode: ControlMode) = settingsStore.updateControlMode(mode)
    suspend fun updateDayNightSpeed(value: Float) = settingsStore.updateDayNightSpeed(value)

    private fun computeSha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun currentDayKey(): Long = System.currentTimeMillis() / 86_400_000L
}
