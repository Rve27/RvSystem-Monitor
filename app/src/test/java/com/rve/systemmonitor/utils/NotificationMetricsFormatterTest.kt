package com.rve.systemmonitor.utils

import com.rve.systemmonitor.domain.model.NotificationMetricFlags
import com.rve.systemmonitor.domain.model.NotificationMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationMetricsFormatterTest {

    private val labels = NotificationMetricsFormatter.Labels(
        cpuLoad = "CPU %1\$s",
        cpuTemp = "CPU temp %1\$s",
        gpuTemp = "GPU temp %1\$s",
        ram = "RAM %1\$s",
        batteryLevel = "Bat %1\$s",
        batteryTemp = "Bat temp %1\$s",
        unavailable = "N/A",
        noneSelected = "No metrics selected",
        inlineSeparator = " · ",
    )

    private val fullMetrics = NotificationMetrics(
        cpuLoad = 42.0,
        cpuTempCelsius = 60.0,
        gpuTempCelsius = 55.0,
        ramUsedGb = 6.2,
        ramTotalGb = 12.0,
        ramUsedPercentage = 52.0,
        batteryLevel = 84,
        batteryTempCelsius = 31.5,
    )

    private val allFlags = NotificationMetricFlags(
        showCpuLoad = true,
        showCpuTemp = true,
        showGpuTemp = true,
        showRam = true,
        showBatteryLevel = true,
        showBatteryTemp = true,
    )

    @Test
    fun formatsEveryEnabledMetricAsItsOwnLine() {
        val text = NotificationMetricsFormatter.format(fullMetrics, allFlags, TemperatureUnit.CELSIUS, labels)

        assertEquals(
            listOf(
                "CPU 42%",
                "CPU temp 60.0 °C",
                "GPU temp 55.0 °C",
                "RAM 6.2/12.0 GB (52%)",
                "Bat 84%",
                "Bat temp 31.5 °C",
            ),
            text.bigText.lines(),
        )
        assertEquals(text.bigText.replace("\n", " · "), text.summary)
    }

    @Test
    fun rendersNothingSelectedWhenAllMetricsDisabled() {
        val text = NotificationMetricsFormatter.format(fullMetrics, NotificationMetricFlags(), TemperatureUnit.CELSIUS, labels)

        assertEquals(labels.noneSelected, text.summary)
        assertEquals(labels.noneSelected, text.bigText)
    }

    @Test
    fun unavailableReadingsFallBackToNa() {
        val text = NotificationMetricsFormatter.format(NotificationMetrics(), allFlags, TemperatureUnit.CELSIUS, labels)

        val lines = text.bigText.lines()
        assertEquals(allFlags.countEnabled(), lines.size)
        assertTrue(lines.all { line -> line.endsWith("N/A") })
    }

    @Test
    fun convertsTemperaturesToFahrenheit() {
        val text = NotificationMetricsFormatter.format(fullMetrics, allFlags, TemperatureUnit.FAHRENHEIT, labels)
        val lines = text.bigText.lines()

        assertEquals("CPU temp 140.0 °F", lines[1])
        assertEquals("Bat temp 88.7 °F", lines[5])
    }

    @Test
    fun omitsPercentageWhenRamPercentageIsMissing() {
        val metrics = fullMetrics.copy(ramUsedPercentage = null)

        val text = NotificationMetricsFormatter.format(metrics, allFlags, TemperatureUnit.CELSIUS, labels)

        assertEquals("RAM 6.2/12.0 GB", text.bigText.lines()[3])
    }

    @Test
    fun treatsMissingRamTotalAsUnavailableEvenWithUsedReported() {
        val metrics = fullMetrics.copy(ramTotalGb = null)

        val text = NotificationMetricsFormatter.format(metrics, allFlags, TemperatureUnit.CELSIUS, labels)

        assertEquals("RAM N/A", text.bigText.lines()[3])
    }

    @Test
    fun keepsOnlyEnabledRowsInSummary() {
        val flags = NotificationMetricFlags(showCpuLoad = true, showRam = true)

        val text = NotificationMetricsFormatter.format(fullMetrics, flags, TemperatureUnit.CELSIUS, labels)

        assertEquals("CPU 42% · RAM 6.2/12.0 GB (52%)", text.summary)
        assertEquals(2, text.bigText.lines().size)
    }

    private fun NotificationMetricFlags.countEnabled(): Int = listOf(
        showCpuLoad,
        showCpuTemp,
        showGpuTemp,
        showRam,
        showBatteryLevel,
        showBatteryTemp,
    ).count { it }
}
