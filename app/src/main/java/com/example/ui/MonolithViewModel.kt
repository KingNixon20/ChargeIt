package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BatteryRepository
import com.example.data.local.BatteryPackEntity
import com.example.data.local.ChargingSessionEntity
import com.example.data.local.MonolithDatabase
import com.example.domain.ChargingTelemetry
import com.example.domain.computeTelemetry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class MonolithDestination {
    STAGE,
    PACKS,
    LOG
}

data class MonolithUiState(
    val isLoading: Boolean = true,
    val destination: MonolithDestination = MonolithDestination.STAGE,
    val packs: List<BatteryPackEntity> = emptyList(),
    val activePackTelemetry: ChargingTelemetry? = null,
    val packTelemetries: List<ChargingTelemetry> = emptyList(),
    val sessions: List<ChargingSessionEntity> = emptyList(),
    val totalWhLogged: Double = 0.0,
    val totalSecondsLogged: Long = 0L,
    val showCalibrateSheet: Boolean = false,
    val showAddPackSheet: Boolean = false
)

class MonolithViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BatteryRepository(MonolithDatabase.getInstance(application).batteryDao())
    private val nowMs = MutableStateFlow(System.currentTimeMillis())
    private val destination = MutableStateFlow(MonolithDestination.STAGE)
    private val showCalibrateSheet = MutableStateFlow(false)
    private val showAddPackSheet = MutableStateFlow(false)
    private val isSeeded = MutableStateFlow(false)

    val uiState: StateFlow<MonolithUiState> = combine(
        repository.allPacks,
        repository.allSessions,
        nowMs,
        destination,
        combine(showCalibrateSheet, showAddPackSheet, isSeeded) { cal, add, seeded ->
            Triple(cal, add, seeded)
        }
    ) { packs, sessions, currentNow, currentDest, flags ->
        val (calSheet, addSheet, seeded) = flags
        val telemetries = packs.map { computeTelemetry(it, currentNow) }
        val activeTelemetry = telemetries.firstOrNull { it.pack.isSelected } ?: telemetries.firstOrNull()
        MonolithUiState(
            isLoading = !seeded && packs.isEmpty(),
            destination = currentDest,
            packs = packs,
            activePackTelemetry = activeTelemetry,
            packTelemetries = telemetries,
            sessions = sessions,
            totalWhLogged = sessions.sumOf { it.energyWhDelivered },
            totalSecondsLogged = sessions.sumOf { it.durationSeconds },
            showCalibrateSheet = calSheet,
            showAddPackSheet = addSheet
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MonolithUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultPacksSeeded()
            isSeeded.value = true
        }
        viewModelScope.launch {
            while (isActive) {
                val currentNow = System.currentTimeMillis()
                nowMs.value = currentNow
                // Auto-finalize any pack that reached its target ceiling while charging
                uiState.value.packTelemetries
                    .filter { it.pack.isCharging && it.isTargetReached }
                    .forEach { repository.finalizeTargetReached(it.pack.id, currentNow) }
                delay(250L)
            }
        }
    }

    fun navigateTo(dest: MonolithDestination) {
        destination.value = dest
    }

    fun toggleCharging() {
        val telemetry = uiState.value.activePackTelemetry ?: return
        val packId = telemetry.pack.id
        val currentNow = System.currentTimeMillis()
        nowMs.value = currentNow
        viewModelScope.launch {
            if (telemetry.pack.isCharging) {
                repository.pauseCharging(packId, currentNow)
            } else {
                if (telemetry.isTargetReached) {
                    repository.resetPackCharge(packId)
                    repository.startCharging(packId, currentNow)
                } else {
                    repository.startCharging(packId, currentNow)
                }
            }
        }
    }

    fun resetActivePack() {
        val packId = uiState.value.activePackTelemetry?.pack?.id ?: return
        viewModelScope.launch {
            repository.resetPackCharge(packId)
        }
    }

    fun selectPack(packId: String, openStage: Boolean = true) {
        viewModelScope.launch {
            repository.selectPack(packId)
            if (openStage) {
                destination.value = MonolithDestination.STAGE
            }
        }
    }

    fun setCalibrateSheetVisible(visible: Boolean) {
        showCalibrateSheet.value = visible
    }

    fun calibrateActivePack(newPercent: Int, newTargetPercent: Int) {
        val packId = uiState.value.activePackTelemetry?.pack?.id ?: return
        val currentNow = System.currentTimeMillis()
        nowMs.value = currentNow
        viewModelScope.launch {
            repository.calibratePack(packId, newPercent, newTargetPercent, currentNow)
            showCalibrateSheet.value = false
        }
    }

    fun setAddPackSheetVisible(visible: Boolean) {
        showAddPackSheet.value = visible
    }

    fun addCustomPack(
        name: String,
        subtitle: String,
        inputWatts: Int,
        secondsPerPercent: Long,
        capacityWh: Int,
        initialPercent: Int
    ) {
        viewModelScope.launch {
            repository.addCustomPack(
                name = name,
                subtitle = subtitle,
                inputWatts = inputWatts,
                secondsPerPercent = secondsPerPercent,
                capacityWh = capacityWh,
                initialPercent = initialPercent
            )
            showAddPackSheet.value = false
            destination.value = MonolithDestination.STAGE
        }
    }

    fun deletePack(packId: String) {
        viewModelScope.launch {
            repository.deletePack(packId)
        }
    }

    fun clearSessionLog() {
        viewModelScope.launch {
            repository.clearSessions()
        }
    }
}
