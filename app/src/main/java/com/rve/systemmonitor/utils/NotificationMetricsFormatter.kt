package com.rve.systemmonitor.utils

import com.rve.systemmonitor.domain.model.NotificationMetricFlags
import com.rve.systemmonitor.domain.model.NotificationMetrics
import com.rve.systemmonitor.domain.model.NotificationText
import java.util.Locale

/**
 * Renders monitor readings into the three notification text slots. Context-free so it can be unit
 * tested; localized label strings are supplied by the caller through [Labels].
 */
object NotificationMetricsFormatter {

    data class Labels(
        val cpuLoad: String,
        val cpuTemp: String,
        val gpuTemp: String,
        val ram: String,
        val batteryLevel: String,
        val batteryTemp: String,
        val unavailable: String,
        val noneSelected: String,
        val inlineSeparator: String,
    )

    fun format(metrics: NotificationMetrics, flags: NotificationMetricFlags, unit: TemperatureUnit, labels: Labels): NotificationText {
        val na = labels.unavailable

        val rows = buildList<Pair<String, String>> {
            if (flags.showCpuLoad) {
                add(labels.cpuLoad to (metrics.cpuLoad?.percent() ?: na))
            }
            if (flags.showCpuTemp) {
                add(labels.cpuTemp to (metrics.cpuTempCelsius?.temperature(unit) ?: na))
            }
            if (flags.showGpuTemp) {
                add(labels.gpuTemp to (metrics.gpuTempCelsius?.temperature(unit) ?: na))
            }
            if (flags.showRam) {
                add(labels.ram to metrics.ram(na))
            }
            if (flags.showBatteryLevel) {
                add(labels.batteryLevel to (metrics.batteryLevel?.percent() ?: na))
            }
            if (flags.showBatteryTemp) {
                add(labels.batteryTemp to (metrics.batteryTempCelsius?.temperature(unit) ?: na))
            }
        }

        if (rows.isEmpty()) {
            return NotificationText(labels.noneSelected, labels.noneSelected)
        }

        return NotificationText(
            summary = rows.joinToString(labels.inlineSeparator) { (label, value) -> String.format(label, value) },
            bigText = rows.joinToString("\n") { (label, value) -> String.format(label, value) },
        )
    }

    private fun NotificationMetrics.ram(unavailable: String): String {
        val used = ramUsedGb ?: return unavailable
        val total = ramTotalGb ?: return unavailable
        val percentage = ramUsedPercentage
        return if (percentage == null) {
            "%.1f/%.1f GB".formatUs(used, total)
        } else {
            "%.1f/%.1f GB (%.0f%%)".formatUs(used, total, percentage)
        }
    }

    private fun Double.percent(): String = "%.0f%%".formatUs(this)

    private fun Int.percent(): String = "%d%%".formatUs(this)

    private fun Double.temperature(unit: TemperatureUnit): String = unit.format(this, 1)

    private fun String.formatUs(vararg args: Any): String = String.format(Locale.US, this, *args)
}
