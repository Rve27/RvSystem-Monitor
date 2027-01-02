package com.rve.systemmonitor.utils

import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Device smoke test for the sysfs readers. Candidate-path resolution and the thermal zone heuristics
 * only exist on real hardware, so these assertions guard the fallbacks a JVM fixture cannot cover.
 */
@RunWith(AndroidJUnit4::class)
class SysfsReadersTest {

    @Test
    fun coreCountIsResolved() {
        assertTrue("no cores resolved", CpuTopology.coreCount > 0)
        assertEquals(CpuTopology.coreCount.toLong(), CpuUtils.getCoreCount().toLong())
    }

    @Test
    fun frequencyBoundsAreResolved() {
        val ranges = CpuTopology.frequencyRanges()
        assertEquals(CpuTopology.coreCount.toLong(), ranges.size.toLong())
        assertTrue("every core reported zero bounds", ranges.any { it.maxKhz > 0 })
        for ((core, range) in ranges.withIndex()) {
            assertTrue("core $core reports min ${range.minKhz} above max ${range.maxKhz}", range.minKhz <= range.maxKhz)
        }
    }

    @Test
    fun currentFrequencyIsResolved() {
        for (core in 0 until CpuTopology.coreCount) {
            val frequency = CpuTopology.frequency(core, CpuTopology.Frequency.CURRENT)
            assertTrue("core $core reported no frequency", frequency > 0)
        }
    }

    @Test
    fun governorsAreResolved() {
        assertTrue(
            "no governor resolved",
            CpuTopology.governors().any { it.isNotBlank() && it != "N/A" },
        )
    }

    @Test
    fun cpuTemperatureIsPlausible() {
        val temperature = ThermalSensors.cpuTemperature()
        assertTrue("cpu temperature $temperature", temperature > 5.0 && temperature < 120.0)
    }

    @Test
    fun coreTemperaturesArePlausible() {
        assertTrue(
            "no core reported a temperature",
            (0 until CpuTopology.coreCount).any { ThermalSensors.coreTemperature(it) > 0.0 },
        )
    }

    @Test
    fun gpuTemperatureIsPlausible() {
        val temperature = ThermalSensors.gpuTemperature()
        assertTrue("gpu temperature $temperature", temperature > 5.0 && temperature < 120.0)
    }

    @Test
    fun meminfoYieldsCoherentRamFigures() {
        val (ram, zram) = MeminfoParser.parse(File("/proc/meminfo").readText())
        assertTrue("ram total ${ram.total}", ram.total > 0.0)
        assertTrue("ram used ${ram.used} of total ${ram.total}", ram.used in 0.0..ram.total)
        assertTrue("used percentage ${ram.usedPercentage}", ram.usedPercentage in 0.0..100.0)
        assertTrue("zram total ${zram.total}", zram.total >= 0.0)
    }
}
