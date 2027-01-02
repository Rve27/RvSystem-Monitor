package com.rve.systemmonitor.utils

import com.rve.systemmonitor.domain.model.RAM
import com.rve.systemmonitor.domain.model.ZRAM
import kotlin.math.round

/**
 * Parses `/proc/meminfo`. Reports GB using the decimal factor so the figures match the
 * storage sizes shown elsewhere in the app, and rounds to two decimals.
 */
object MeminfoParser {
    private const val GB_FACTOR = 1_000_000_000.0

    fun parse(text: String): Pair<RAM, ZRAM> {
        var memTotal = 0.0
        var memAvailable = 0.0
        var swapTotal = 0.0
        var swapFree = 0.0
        var cached = 0.0
        var buffers = 0.0
        var active = 0.0
        var inactive = 0.0
        var slab = 0.0

        for (line in text.lineSequence()) {
            val separator = line.indexOf(':')
            if (separator < 0) continue
            val bytes = leadingValueBytes(line.substring(separator + 1)) ?: continue
            when (line.substring(0, separator)) {
                "MemTotal" -> memTotal = bytes
                "MemAvailable" -> memAvailable = bytes
                "SwapTotal" -> swapTotal = bytes
                "SwapFree" -> swapFree = bytes
                "Cached" -> cached = bytes
                "Buffers" -> buffers = bytes
                "Active" -> active = bytes
                "Inactive" -> inactive = bytes
                "Slab" -> slab = bytes
            }
        }

        val usedPercentage = percentageOf(memTotal - memAvailable, memTotal)
        val ram = RAM(
            total = toGb(memTotal),
            available = toGb(memAvailable),
            used = toGb(memTotal - memAvailable),
            usedPercentage = twoDecimals(usedPercentage),
            cached = toGb(cached),
            buffers = toGb(buffers),
            active = toGb(active),
            inactive = toGb(inactive),
            slab = toGb(slab),
        )

        val swapPercentage = percentageOf(swapTotal - swapFree, swapTotal)
        val zram = ZRAM(
            isActive = swapTotal > 0.0,
            total = toGb(swapTotal),
            available = toGb(swapFree),
            used = toGb(swapTotal - swapFree),
            usedPercentage = twoDecimals(swapPercentage),
        )

        return ram to zram
    }

    private fun leadingValueBytes(field: String): Double? =
        field.trimStart().takeWhile { !it.isWhitespace() }.toDoubleOrNull()?.let { it * 1024.0 }

    private fun percentageOf(part: Double, whole: Double): Double = if (whole > 0.0) part / whole * 100.0 else 0.0

    private fun toGb(bytes: Double): Double = twoDecimals(bytes / GB_FACTOR)

    private fun twoDecimals(value: Double): Double = round(value * 100.0) / 100.0
}
