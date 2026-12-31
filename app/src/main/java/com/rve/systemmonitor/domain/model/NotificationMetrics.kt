package com.rve.systemmonitor.domain.model

import androidx.compose.runtime.Immutable

/**
 * Readings for the persistent monitor notification. Every field is nullable because the underlying
 * native/privileged sources report "unavailable" as zero, which is indistinguishable from a real
 * reading unless normalised at the read site.
 */
@Immutable
data class NotificationMetrics(
    val cpuLoad: Double? = null,
    val cpuTempCelsius: Double? = null,
    val gpuTempCelsius: Double? = null,
    val ramUsedGb: Double? = null,
    val ramTotalGb: Double? = null,
    val ramUsedPercentage: Double? = null,
    val batteryLevel: Int? = null,
    val batteryTempCelsius: Double? = null,
)

@Immutable
data class NotificationMetricFlags(
    val showCpuLoad: Boolean = false,
    val showCpuTemp: Boolean = false,
    val showGpuTemp: Boolean = false,
    val showRam: Boolean = false,
    val showBatteryLevel: Boolean = false,
    val showBatteryTemp: Boolean = false,
) {
    val hasAnyMetric: Boolean
        get() = showCpuLoad || showCpuTemp || showGpuTemp || showRam || showBatteryLevel || showBatteryTemp
}

@Immutable
data class NotificationText(val summary: String, val bigText: String)
