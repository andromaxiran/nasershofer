package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 1200,
    val totalEarnings: Int = 0,
    val level: Int = 1,
    val xp: Int = 0,
    val completedDeliveries: Int = 0,
    val totalDistanceKm: Int = 0,
    val storyStageUnlocked: Int = 1,
    val currentStoryStage: Int = 1,
    val selectedTruckId: String = "benz_1924",
    val currentCityId: String = "tehran",
    val lastDailyBonusDay: Long = 0L,
    val dailyStreak: Int = 0,
    val barbariFounded: Boolean = false,
    val activeCargoId: String? = null
)

@Entity(tableName = "truck_states")
data class TruckStateEntity(
    @PrimaryKey val truckId: String,
    val owned: Boolean,
    val engineLevel: Int = 1,
    val tankLevel: Int = 1,
    val brakeLevel: Int = 1,
    val bodyLevel: Int = 1,
    val wheelStyleIndex: Int = 0,
    val colorIndex: Int = 0,
    val currentFuel: Float = 100f,
    val currentDamage: Float = 0f
)

@Entity(tableName = "delivery_history")
data class DeliveryHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val cargoTitle: String,
    val fromCity: String,
    val toCity: String,
    val payoutCoins: Int,
    val damagePercent: Int,
    val timestampMs: Long
)

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val missionId: String,
    val progress: Int = 0,
    val claimed: Boolean = false,
    val dayKey: Long = 0L
)

@Entity(tableName = "billing_transactions")
data class BillingTransactionEntity(
    @PrimaryKey val transactionId: String,
    val productId: String,
    val packTitle: String,
    val coinsGranted: Int,
    val priceToman: Int,
    val purchaseToken: String,
    val verificationSignature: String,
    val status: String, // COMPLETED, FAILED, CANCELLED
    val provider: String, // CAFE_BAZAAR_SANDBOX
    val message: String,
    val createdAtMs: Long
)
