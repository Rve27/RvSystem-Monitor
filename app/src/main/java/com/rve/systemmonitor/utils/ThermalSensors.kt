package com.rve.systemmonitor.utils

import java.io.File
import java.util.Locale

/**
 * Reads temperatures straight from `/sys/class/thermal`, which is the only source of per-core
 * figures — the `dumpsys thermalservice` path collapses to one value per sensor name.
 *
 * Zone selection happens once and is remembered. Re-picking per poll would let the reported sensor
 * drift as its reading moves through the plausible window, so only the file content is re-read.
 */
internal object ThermalSensors {

    private val zones: Map<String, String> by lazy { discover() }
    private val cpuZone: String? by lazy { select(CPU_PRIORITY) }
    private val gpuZone: String? by lazy { select(GPU_PRIORITY) }
    private val coreZones: List<String?> by lazy {
        ThermalZoneRanker.rankCoreZones(zones.keys.toList(), CpuTopology.coreCount)
            .map { name -> name?.let { zones[it] } }
    }

    fun cpuTemperature(): Double = read(cpuZone)

    fun gpuTemperature(): Double = read(gpuZone)

    /** Falls back to the package temperature for a core without a readable zone. */
    fun coreTemperature(core: Int): Double {
        val temperature = read(coreZones.getOrNull(core))
        return if (temperature != 0.0) temperature else cpuTemperature()
    }

    private fun discover(): Map<String, String> {
        val directories = runCatching { File(THERMAL_ROOT).listFiles() }.getOrNull().orEmpty()
        val found = LinkedHashMap<String, String>()
        for (directory in directories.sortedBy { it.name }) {
            if (!directory.name.startsWith("thermal_zone")) continue
            val type = Sysfs.trimmedText("${directory.absolutePath}/type") ?: continue
            found[type.lowercase(Locale.US)] = "${directory.absolutePath}/temp"
        }
        return found
    }

    private fun select(priority: List<String>): String? {
        for (name in priority) {
            val exact = zones[name]
            if (exact != null && isPlausible(exact)) return exact
        }

        // Sorted so that a fuzzy match resolves the same way on every boot.
        for (name in priority) {
            val match = zones.entries.sortedBy { it.key }
                .firstOrNull { (type, path) -> name in type && isPlausible(path) }
            if (match != null) return match.value
        }
        return null
    }

    private fun isPlausible(path: String?): Boolean {
        val temperature = read(path)
        return temperature > 5.0 && temperature < 120.0
    }

    /** Kernels report millidegrees, decidegrees or degrees depending on the driver. */
    private fun read(path: String?): Double {
        if (path == null) return 0.0
        val reported = Sysfs.double(path) ?: return 0.0
        return when {
            reported > 1000.0 -> reported / 1000.0
            reported > 150.0 -> reported / 10.0
            else -> reported
        }
    }

    private const val THERMAL_ROOT = "/sys/class/thermal"

    private val CPU_PRIORITY = listOf(
        "soc_max", "soc_thermal", "soc-thermal", "cpu_max", "cpu-thermal", "msm_therm",
        "mtktsap", "ap_ntc", "apc", "cpuss", "cpu", "soc", "tsens_tz_sensor0", "thermal-cpufreq",
    )

    private val GPU_PRIORITY = listOf(
        "gpu-thermal", "gpu0-thermal", "gpuss-0-usr", "gpu", "tsens_tz_sensor9",
    )
}
