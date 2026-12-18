package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BatteryDao {
    @Query("SELECT * FROM battery_packs ORDER BY isBuiltIn DESC, createdAtEpochMs ASC")
    fun observeAllPacks(): Flow<List<BatteryPackEntity>>

    @Query("SELECT * FROM battery_packs WHERE id = :id LIMIT 1")
    suspend fun getPackById(id: String): BatteryPackEntity?

    @Query("SELECT COUNT(*) FROM battery_packs")
    suspend fun countPacks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPack(pack: BatteryPackEntity)

    @Update
    suspend fun updatePack(pack: BatteryPackEntity)

    @Query("UPDATE battery_packs SET isSelected = (id = :selectedId)")
    suspend fun selectPackOnly(selectedId: String)

    @Query("DELETE FROM battery_packs WHERE id = :id")
    suspend fun deletePackById(id: String)

    @Query("SELECT * FROM charging_sessions ORDER BY endedAtEpochMs DESC")
    fun observeAllSessions(): Flow<List<ChargingSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChargingSessionEntity)

    @Query("DELETE FROM charging_sessions")
    suspend fun clearAllSessions()

    @Transaction
    suspend fun selectPack(selectedId: String) {
        selectPackOnly(selectedId)
    }
}
