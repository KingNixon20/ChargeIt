package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "battery_packs")
data class BatteryPackEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subtitle: String,
    val inputWatts: Int,
    val secondsPerPercent: Long,
    val capacityWh: Int,
    val basePercent: Int,
    val targetPercent: Int = 100,
    val accumulatedMsInStep: Long = 0L,
    val isCharging: Boolean = false,
    val sessionStartedAtEpochMs: Long? = null,
    val segmentStartPercent: Int? = null,
    val segmentStartEpochMs: Long? = null,
    val isSelected: Boolean = false,
    val imageKey: String = "generic",
    val isBuiltIn: Boolean = false,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)
