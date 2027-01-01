package com.rve.systemmonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rve.systemmonitor.domain.model.OverlayPosition
import com.rve.systemmonitor.domain.repository.OverlayRepository
import com.rve.systemmonitor.domain.repository.SettingsRepository
import com.rve.systemmonitor.privileged.PrivilegedAccess
import com.rve.systemmonitor.shizuku.ShizukuManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class OverlaySettingsViewModel @Inject constructor(
    private val overlayRepository: OverlayRepository,
    private val settingsRepository: SettingsRepository,
    private val shizukuManager: ShizukuManager,
    privilegedAccess: PrivilegedAccess,
) : ViewModel() {

    /**
     * One merged snapshot per change instead of eighteen independently collected keys: each extra
     * flow the screen subscribes to costs a lifecycle observer registration on entry and on resume.
     */
    val uiState: StateFlow<OverlayUiState> = combine(
        overlayRepository.isOverlayEnabled,
        overlayRepository.isAutoToggleEnabled,
        overlayRepository.isFpsEnabled,
        overlayRepository.isRamPercentageEnabled,
        overlayRepository.isRamGbEnabled,
        overlayRepository.isBatteryTempEnabled,
        overlayRepository.isCpuTempEnabled,
        overlayRepository.isVerticalLayout,
    ) { flags ->
        OverlayUiState(
            isOverlayEnabled = flags[0],
            isAutoToggleEnabled = flags[1],
            isFpsEnabled = flags[2],
            isRamPercentageEnabled = flags[3],
            isRamGbEnabled = flags[4],
            isBatteryTempEnabled = flags[5],
            isCpuTempEnabled = flags[6],
            isVerticalLayout = flags[7],
        )
    }
        .combine(overlayRepository.overlayUpdateInterval) { state, value -> state.copy(updateIntervalMillis = value) }
        .combine(overlayRepository.overlayTextSize) { state, value -> state.copy(textSize = value) }
        .combine(overlayRepository.overlayBgOpacity) { state, value -> state.copy(bgOpacity = value) }
        .combine(overlayRepository.overlayPadding) { state, value -> state.copy(padding = value) }
        .combine(overlayRepository.overlayTextColor) { state, value -> state.copy(textColor = value) }
        .combine(overlayRepository.overlayCornerRadius) { state, value -> state.copy(cornerRadius = value) }
        .combine(overlayRepository.overlayPosition) { state, value -> state.copy(position = value) }
        .combine(shizukuManager.isShizukuAvailable) { state, value -> state.copy(isShizukuAvailable = value) }
        .combine(shizukuManager.hasPermission) { state, value -> state.copy(hasShizukuPermission = value) }
        .combine(privilegedAccess.isReady) { state, value -> state.copy(isPrivilegedReady = value) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = OverlayUiState(),
        )

    fun setOverlayEnabled(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                overlayRepository.setAutoToggleEnabled(false)
            }
            overlayRepository.setOverlayEnabled(enabled)
        }
    }

    fun setFpsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            overlayRepository.setFpsEnabled(enabled)
        }
    }

    fun setRamEnabled(enabled: Boolean) {
        viewModelScope.launch {
            overlayRepository.setRamEnabled(enabled)
        }
    }

    fun setRamPercentageEnabled(enabled: Boolean) {
        viewModelScope.launch {
            overlayRepository.setRamPercentageEnabled(enabled)
        }
    }

    fun setRamGbEnabled(enabled: Boolean) {
        viewModelScope.launch {
            overlayRepository.setRamGbEnabled(enabled)
        }
    }

    fun setBatteryTempEnabled(enabled: Boolean) {
        viewModelScope.launch {
            overlayRepository.setBatteryTempEnabled(enabled)
        }
    }

    fun setCpuTempEnabled(enabled: Boolean) {
        viewModelScope.launch {
            overlayRepository.setCpuTempEnabled(enabled)
        }
    }

    fun setOverlayUpdateInterval(delayMillis: Long) {
        viewModelScope.launch {
            overlayRepository.setOverlayUpdateInterval(delayMillis)
        }
    }

    fun setOverlayTextSize(size: Float) {
        viewModelScope.launch {
            overlayRepository.setOverlayTextSize(size)
        }
    }

    fun setOverlayBgOpacity(opacity: Float) {
        viewModelScope.launch {
            overlayRepository.setOverlayBgOpacity(opacity)
        }
    }

    fun setOverlayPadding(padding: Int) {
        viewModelScope.launch {
            overlayRepository.setOverlayPadding(padding)
        }
    }

    fun setOverlayTextColor(color: Int) {
        viewModelScope.launch {
            overlayRepository.setOverlayTextColor(color)
        }
    }

    fun setVerticalLayout(vertical: Boolean) {
        viewModelScope.launch {
            overlayRepository.setVerticalLayout(vertical)
        }
    }

    fun setOverlayCornerRadius(radius: Int) {
        viewModelScope.launch {
            overlayRepository.setOverlayCornerRadius(radius)
        }
    }

    fun setOverlayPosition(position: OverlayPosition) {
        viewModelScope.launch {
            overlayRepository.setOverlayPosition(position)
        }
    }

    fun disableAll() {
        viewModelScope.launch {
            overlayRepository.setOverlayEnabled(false)
            overlayRepository.setFpsEnabled(false)
            overlayRepository.setRamEnabled(false)
            overlayRepository.setRamPercentageEnabled(false)
            overlayRepository.setRamGbEnabled(false)
            overlayRepository.setBatteryTempEnabled(false)
            overlayRepository.setCpuTempEnabled(false)
            overlayRepository.setAutoToggleEnabled(false)
        }
    }

    fun setAutoToggleEnabled(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                overlayRepository.setOverlayEnabled(false)
            }
            overlayRepository.setAutoToggleEnabled(enabled)
        }
    }

    fun setAutoToggleApps(apps: Set<String>) {
        viewModelScope.launch {
            overlayRepository.setAutoToggleApps(apps)
        }
    }
}
