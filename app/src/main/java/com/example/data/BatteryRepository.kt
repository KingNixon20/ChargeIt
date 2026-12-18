package com.example.data

import com.example.data.local.BatteryDao
import com.example.data.local.BatteryPackEntity
import com.example.data.local.ChargingSessionEntity
import com.example.domain.computeTelemetry
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class BatteryRepository(private val dao: BatteryDao) {

    val allPacks: Flow<List<BatteryPackEntity>> = dao.observeAllPacks()
    val allSessions: Flow<List<ChargingSessionEntity>> = dao.observeAllSessions()

    suspend fun ensureDefaultPacksSeeded() {
        if (dao.countPacks() == 0) {
            dao.insertPack(
                BatteryPackEntity(
                    id = "ebl-300",
                    name = "EBL-300",
                    subtitle = "PORTABLE POWER STATION · 288WH",
                    inputWatts = 50,
                    secondsPerPercent = 180L, // Exact: 1% every 3 minutes at 50W
                    capacityWh = 288,
                    basePercent = 24,
                    targetPercent = 100,
                    accumulatedMsInStep = 0L,
                    isCharging = false,
                    isSelected = true,
                    imageKey = "ebl_300",
                    isBuiltIn = true
                )
            )
        }
    }

    suspend fun selectPack(packId: String) {
        dao.selectPack(packId)
    }

    suspend fun startCharging(packId: String, nowMs: Long = System.currentTimeMillis()) {
        val pack = dao.getPackById(packId) ?: return
        if (pack.isCharging) return
        val effectiveBase = pack.basePercent.coerceIn(0, 100)
        if (effectiveBase >= pack.targetPercent) return

        dao.updatePack(
            pack.copy(
                isCharging = true,
                sessionStartedAtEpochMs = nowMs,
                segmentStartPercent = pack.segmentStartPercent ?: effectiveBase,
                segmentStartEpochMs = pack.segmentStartEpochMs ?: nowMs
            )
        )
    }

    suspend fun pauseCharging(packId: String, nowMs: Long = System.currentTimeMillis()) {
        val pack = dao.getPackById(packId) ?: return
        if (!pack.isCharging) return

        val telemetry = computeTelemetry(pack, nowMs)
        val stepDurationMs = pack.secondsPerPercent * 1000L
        val elapsedSinceStart = pack.sessionStartedAtEpochMs?.let { (nowMs - it).coerceAtLeast(0L) } ?: 0L
        val totalMs = pack.accumulatedMsInStep + elapsedSinceStart
        val newAccumulatedMs = if (telemetry.isTargetReached) 0L else totalMs % stepDurationMs

        recordSessionIfMeaningful(
            pack = pack,
            endPercent = telemetry.currentPercent,
            endedAtEpochMs = nowMs,
            completedTarget = telemetry.isTargetReached
        )

        dao.updatePack(
            pack.copy(
                basePercent = telemetry.currentPercent,
                accumulatedMsInStep = newAccumulatedMs,
                isCharging = false,
                sessionStartedAtEpochMs = null,
                segmentStartPercent = if (telemetry.isTargetReached) null else pack.segmentStartPercent,
                segmentStartEpochMs = if (telemetry.isTargetReached) null else nowMs
            )
        )
    }

    suspend fun finalizeTargetReached(packId: String, nowMs: Long = System.currentTimeMillis()) {
        val pack = dao.getPackById(packId) ?: return
        if (!pack.isCharging) return
        val telemetry = computeTelemetry(pack, nowMs)
        if (!telemetry.isTargetReached) return

        recordSessionIfMeaningful(
            pack = pack,
            endPercent = pack.targetPercent,
            endedAtEpochMs = nowMs,
            completedTarget = true
        )

        dao.updatePack(
            pack.copy(
                basePercent = pack.targetPercent,
                accumulatedMsInStep = 0L,
                isCharging = false,
                sessionStartedAtEpochMs = null,
                segmentStartPercent = null,
                segmentStartEpochMs = null
            )
        )
    }

    suspend fun resetPackCharge(packId: String) {
        val pack = dao.getPackById(packId) ?: return
        dao.updatePack(
            pack.copy(
                basePercent = 0,
                accumulatedMsInStep = 0L,
                isCharging = false,
                sessionStartedAtEpochMs = null,
                segmentStartPercent = null,
                segmentStartEpochMs = null
            )
        )
    }

    suspend fun calibratePack(
        packId: String,
        newPercent: Int,
        newTargetPercent: Int,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val pack = dao.getPackById(packId) ?: return
        val clampedTarget = newTargetPercent.coerceIn(10, 100)
        val clampedPercent = newPercent.coerceIn(0, 100)
        val shouldStop = clampedPercent >= clampedTarget

        dao.updatePack(
            pack.copy(
                basePercent = clampedPercent,
                targetPercent = clampedTarget,
                accumulatedMsInStep = 0L,
                isCharging = if (shouldStop) false else pack.isCharging,
                sessionStartedAtEpochMs = if (pack.isCharging && !shouldStop) nowMs else null,
                segmentStartPercent = if (pack.isCharging && !shouldStop) clampedPercent else null,
                segmentStartEpochMs = if (pack.isCharging && !shouldStop) nowMs else null
            )
        )
    }

    suspend fun addCustomPack(
        name: String,
        subtitle: String,
        inputWatts: Int,
        secondsPerPercent: Long,
        capacityWh: Int,
        initialPercent: Int
    ): String {
        val newId = "pack-${UUID.randomUUID().toString().take(8)}"
        val pack = BatteryPackEntity(
            id = newId,
            name = name.trim().uppercase(),
            subtitle = subtitle.trim().ifBlank { "CUSTOM BATTERY PACK" }.uppercase(),
            inputWatts = inputWatts.coerceIn(1, 5000),
            secondsPerPercent = secondsPerPercent.coerceIn(5L, 3600L),
            capacityWh = capacityWh.coerceIn(10, 20000),
            basePercent = initialPercent.coerceIn(0, 100),
            targetPercent = 100,
            isSelected = true,
            imageKey = "generic",
            isBuiltIn = false
        )
        dao.insertPack(pack)
        dao.selectPack(newId)
        return newId
    }

    suspend fun deletePack(packId: String) {
        val pack = dao.getPackById(packId) ?: return
        if (pack.isBuiltIn) return
        dao.deletePackById(packId)
        if (pack.isSelected) {
            dao.selectPack("ebl-300")
        }
    }

    suspend fun clearSessions() {
        dao.clearAllSessions()
    }

    private suspend fun recordSessionIfMeaningful(
        pack: BatteryPackEntity,
        endPercent: Int,
        endedAtEpochMs: Long,
        completedTarget: Boolean
    ) {
        val startEpoch = pack.sessionStartedAtEpochMs ?: return
        val durationSeconds = ((endedAtEpochMs - startEpoch).coerceAtLeast(0L)) / 1000L
        if (durationSeconds < 3L) return

        val startPct = pack.basePercent.coerceIn(0, 100)
        val energyWh = pack.inputWatts * (durationSeconds / 3600.0)
        dao.insertSession(
            ChargingSessionEntity(
                packId = pack.id,
                packName = pack.name,
                startPercent = startPct,
                endPercent = endPercent.coerceIn(0, 100),
                inputWatts = pack.inputWatts,
                startedAtEpochMs = startEpoch,
                endedAtEpochMs = endedAtEpochMs,
                durationSeconds = durationSeconds,
                energyWhDelivered = energyWh,
                completedTarget = completedTarget
            )
        )
    }
}
