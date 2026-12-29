package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM truck_states")
    fun observeTrucks(): Flow<List<TruckStateEntity>>

    @Query("SELECT * FROM truck_states")
    suspend fun getTrucksOnce(): List<TruckStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTruck(truck: TruckStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrucks(trucks: List<TruckStateEntity>)

    @Query("SELECT * FROM delivery_history ORDER BY timestampMs DESC LIMIT 30")
    fun observeDeliveries(): Flow<List<DeliveryHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDelivery(delivery: DeliveryHistoryEntity)

    @Query("SELECT * FROM mission_progress")
    fun observeMissions(): Flow<List<MissionProgressEntity>>

    @Query("SELECT * FROM mission_progress")
    suspend fun getMissionsOnce(): List<MissionProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMission(mission: MissionProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMissions(missions: List<MissionProgressEntity>)

    @Query("SELECT * FROM billing_transactions ORDER BY createdAtMs DESC LIMIT 50")
    fun observeTransactions(): Flow<List<BillingTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: BillingTransactionEntity)

    @Query("DELETE FROM player_profile")
    suspend fun clearProfile()

    @Query("DELETE FROM truck_states")
    suspend fun clearTrucks()

    @Query("DELETE FROM delivery_history")
    suspend fun clearDeliveries()

    @Query("DELETE FROM mission_progress")
    suspend fun clearMissions()
}
