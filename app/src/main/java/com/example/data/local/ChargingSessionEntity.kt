package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "charging_sessions")
data class ChargingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val packId: String,
    val packName: String,
    val startPercent: Int,
    val endPercent: Int,
    val inputWatts: Int,
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long,
    val durationSeconds: Long,
    val energyWhDelivered: Double,
    val completedTarget: Boolean
)
