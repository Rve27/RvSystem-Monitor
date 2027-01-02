package com.rve.systemmonitor.utils

/**
 * Assigns sysfs thermal zone names to logical core indices. Vendor naming is the entire problem:
 * Qualcomm reports `cpu<cluster>-<core>-<sensor>`, some kernels `cpu_little3` / `cpu_big1`, others
 * `cpu-little-core0`, and `tsens_tz_sensorN` carries no cluster at all.
 */
object ThermalZoneRanker {

    private val CLUSTER_NAMES = mapOf("little" to 0, "medium" to 1, "big" to 2, "prime" to 3)

    fun rankCoreZones(zoneNames: List<String>, cores: Int): List<String?> {
        if (cores <= 0) return emptyList()

        // readdir order varies, so sort first: two zones sharing a (cluster, core) pair must resolve
        // the same way on every run, which the Rust original could not guarantee over a HashMap.
        val byCluster = LinkedHashMap<Pair<Int, Int>, String>()
        for (zone in zoneNames.sorted()) {
            val placement = place(zone) ?: continue
            val existing = byCluster[placement]
            if (existing == null || zone.endsWith("-0") || zone.endsWith("-0-0") || zone.endsWith("-usr")) {
                byCluster[placement] = zone
            }
        }

        val ordered = byCluster.entries.sortedWith(compareBy({ it.key.first }, { it.key.second }))
        return List(cores) { core -> ordered.getOrNull(core)?.value }
    }

    private fun place(zone: String): Pair<Int, Int>? = when {
        zone.startsWith("cpu-") -> qualcommZone(zone)
        zone.startsWith("cpu_") -> underscoreZone(zone)
        zone.startsWith("cpu") -> prefixedZone(zone)
        zone.startsWith(TSENS_PREFIX) -> tsensZone(zone)
        else -> null
    }

    private fun qualcommZone(zone: String): Pair<Int, Int>? {
        val parts = zone.split('-')
        if (parts.size < 3) return null

        val cluster = parts[1].toIntOrNull()
        val core = parts[2].toIntOrNull()
        if (cluster != null && core != null) return cluster to core

        // Bare cluster names only count when the core arrives as "core0", "core1", ...
        if (!parts[2].startsWith("core")) return null
        val numbered = parts[2].removePrefix("core").toIntOrNull() ?: return null
        val namedCluster = CLUSTER_NAMES[parts[1]] ?: return null
        return namedCluster to numbered
    }

    private fun underscoreZone(zone: String): Pair<Int, Int>? {
        val little = zone.startsWith("cpu_little")
        val big = zone.startsWith("cpu_big")
        if (!little && !big) return null

        val prefixLength = if (little) "cpu_little".length else "cpu_big".length
        val numbered = zone.substring(prefixLength).toIntOrNull() ?: return null
        return (if (little) 0 else 1) to (numbered - 1)
    }

    private fun prefixedZone(zone: String): Pair<Int, Int>? {
        val separator = zone.indexOf('-')
        if (separator < 4) return null

        val core = zone.substring(3, separator).toIntOrNull() ?: return null
        val suffix = zone.substring(separator + 1)
        val cluster = when {
            suffix.startsWith("silver") || suffix.startsWith("little") -> 0
            suffix.startsWith("gold") || suffix.startsWith("big") -> 1
            suffix.startsWith("prime") -> 2
            else -> return null
        }
        return cluster to core
    }

    private fun tsensZone(zone: String): Pair<Int, Int>? {
        val sensor = zone.removePrefix(TSENS_PREFIX).toIntOrNull() ?: return null
        val core = when {
            sensor in 1..8 -> sensor - 1
            sensor == 0 -> UNCLUSTERED
            else -> sensor
        }
        return UNCLUSTERED to core
    }

    private const val TSENS_PREFIX = "tsens_tz_sensor"
    private const val UNCLUSTERED = 99
}
