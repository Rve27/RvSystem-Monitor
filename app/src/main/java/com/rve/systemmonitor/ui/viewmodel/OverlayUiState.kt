package com.rve.systemmonitor.ui.viewmodel

import android.graphics.Color
import com.rve.systemmonitor.domain.model.OverlayPosition

/**
 * Every overlay setting the screen renders, merged into one snapshot so the composable subscribes
 * once instead of once per stored key. Defaults mirror the per-key `stateIn` initial values.
 */
data class OverlayUiState(
    val isOverlayEnabled: Boolean = false,
    val isAutoToggleEnabled: Boolean = false,
    val isFpsEnabled: Boolean = false,
    val isRamPercentageEnabled: Boolean = false,
    val isRamGbEnabled: Boolean = false,
    val isBatteryTempEnabled: Boolean = false,
    val isCpuTempEnabled: Boolean = false,
    val isVerticalLayout: Boolean = false,
    val updateIntervalMillis: Long = 1000L,
    val textSize: Float = 14f,
    val bgOpacity: Float = 0.5f,
    val padding: Int = 16,
    val textColor: Int = Color.GREEN,
    val cornerRadius: Int = 8,
    val position: OverlayPosition = OverlayPosition.FREE,
    val isShizukuAvailable: Boolean = false,
    val hasShizukuPermission: Boolean = false,
    val isPrivilegedReady: Boolean = false,
)
