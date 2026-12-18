package com.example.domain

import com.example.data.local.BatteryPackEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class ChargeStatus {
    READY,
    CHARGING,
    PAUSED,
    COMPLETE
}

data class ChargingTelemetry(
    val pack: BatteryPackEntity,
    val status: ChargeStatus,
    val currentPercent: Int,
    val stepFraction: Float,
    val exactPercentFloat: Float,
    val secondsToNextPercent: Long,
    val remainingSecondsToTarget: Long,
    val elapsedSessionSeconds: Long,
    val estimatedCompletionEpochMs: Long?,
    val isTargetReached: Boolean
) {
    val progressFraction: Float
        get() = (exactPercentFloat / 100f).coerceIn(0f, 1f)

    val rateDisplay: String
        get() {
            val mins = pack.secondsPerPercent / 60L
            val secs = pack.secondsPerPercent % 60L
            return if (secs == 0L) {
                "1% / ${mins}M"
            } else {
                "1% / ${mins}M ${secs}S"
            }
        }

    val wattsDisplay: String
        get() = "${pack.inputWatts}W"

    val nextPercentCountdown: String
        get() = formatMmSs(secondsToNextPercent)

    val etaDurationDisplay: String
        get() = if (isTargetReached) {
            "DONE"
        } else {
            formatDurationCompact(remainingSecondsToTarget)
        }

    val etaClockTimeDisplay: String
        get() {
            val ts = estimatedCompletionEpochMs ?: return "--:--"
            val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
            return formatter.format(Date(ts))
        }
}

fun computeTelemetry(pack: BatteryPackEntity, nowMs: Long): ChargingTelemetry {
    val stepDurationMs = (pack.secondsPerPercent * 1000L).coerceAtLeast(1000L)

    val totalMsIntoProgress = if (pack.isCharging && pack.sessionStartedAtEpochMs != null) {
        val elapsedSinceStart = (nowMs - pack.sessionStartedAtEpochMs).coerceAtLeast(0L)
        pack.accumulatedMsInStep + elapsedSinceStart
    } else {
        pack.accumulatedMsInStep
    }

    val percentGained = (totalMsIntoProgress / stepDurationMs).toInt()
    val rawPercent = pack.basePercent + percentGained
    val isTargetReached = rawPercent >= pack.targetPercent
    val currentPercent = if (isTargetReached) {
        pack.targetPercent.coerceIn(0, 100)
    } else {
        rawPercent.coerceIn(0, 100)
    }

    val msIntoStep = if (isTargetReached) 0L else totalMsIntoProgress % stepDurationMs
    val stepFraction = if (isTargetReached) {
        0f
    } else {
        (msIntoStep.toFloat() / stepDurationMs.toFloat()).coerceIn(0f, 1f)
    }

    val exactPercent = if (isTargetReached) {
        pack.targetPercent.toFloat()
    } else {
        (currentPercent + stepFraction).coerceIn(0f, pack.targetPercent.toFloat())
    }

    val secondsToNext = if (isTargetReached) {
        0L
    } else {
        ((stepDurationMs - msIntoStep) + 999L) / 1000L
    }

    val stepsRemaining = (pack.targetPercent - currentPercent).coerceAtLeast(0)
    val remainingMs = if (isTargetReached) {
        0L
    } else {
        (stepsRemaining * stepDurationMs - msIntoStep).coerceAtLeast(0L)
    }
    val remainingSeconds = remainingMs / 1000L

    val elapsedSessionSeconds = if (pack.isCharging && pack.segmentStartEpochMs != null) {
        ((nowMs - pack.segmentStartEpochMs).coerceAtLeast(0L)) / 1000L
    } else {
        0L
    }

    val status = when {
        isTargetReached -> ChargeStatus.COMPLETE
        pack.isCharging -> ChargeStatus.CHARGING
        pack.accumulatedMsInStep > 0L || pack.segmentStartEpochMs != null -> ChargeStatus.PAUSED
        else -> ChargeStatus.READY
    }

    val etaEpochMs = if (isTargetReached) null else nowMs + remainingMs

    return ChargingTelemetry(
        pack = pack,
        status = status,
        currentPercent = currentPercent,
        stepFraction = stepFraction,
        exactPercentFloat = exactPercent,
        secondsToNextPercent = secondsToNext,
        remainingSecondsToTarget = remainingSeconds,
        elapsedSessionSeconds = elapsedSessionSeconds,
        estimatedCompletionEpochMs = etaEpochMs,
        isTargetReached = isTargetReached
    )
}

fun formatMmSs(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

fun formatDurationCompact(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3600L
    val mins = (safe % 3600L) / 60L
    val secs = safe % 60L
    return when {
        hours > 0L -> "${hours}H ${mins.toString().padStart(2, '0')}M"
        mins > 0L -> "${mins}M ${secs.toString().padStart(2, '0')}S"
        else -> "${secs}S"
    }
}

fun formatSessionTimestamp(epochMs: Long): String {
    val formatter = SimpleDateFormat("MMM d · HH:mm", Locale.getDefault())
    return formatter.format(Date(epochMs))
}

fun formatEnergyWh(energyWh: Double): String {
    return if (energyWh >= 10.0) {
        "${energyWh.roundToInt()} Wh"
    } else {
        String.format(Locale.US, "%.1f Wh", energyWh)
    }
}
