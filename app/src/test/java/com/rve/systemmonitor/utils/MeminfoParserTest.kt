package com.rve.systemmonitor.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MeminfoParserTest {

    // Captured from a Snapdragon device with 12 GB of ZRAM.
    private val meminfo = """
        MemTotal:       11502936 kB
        MemFree:          130176 kB
        MemAvailable:    4759976 kB
        Buffers:           10568 kB
        Cached:          3799700 kB
        SwapCached:         9492 kB
        Active:          2154696 kB
        Inactive:        3852584 kB
        Active(anon):     618980 kB
        Inactive(anon):  1834284 kB
        Active(file):    1535716 kB
        Inactive(file):  2018300 kB
        SwapTotal:      12582908 kB
        SwapFree:        9718720 kB
        KReclaimable:    1309144 kB
        Slab:             898216 kB
        SReclaimable:     317784 kB
        SUnreclaim:       580432 kB
        CmaFree:               0 kB
    """.trimIndent()

    @Test
    fun `reports decimal gigabytes with two decimals`() {
        val (ram, _) = MeminfoParser.parse(meminfo)

        assertEquals(11.78, ram.total, TOLERANCE)
        assertEquals(4.87, ram.available, TOLERANCE)
        assertEquals(6.9, ram.used, TOLERANCE)
        assertEquals(3.89, ram.cached, TOLERANCE)
        assertEquals(0.01, ram.buffers, TOLERANCE)
        assertEquals(0.92, ram.slab, TOLERANCE)
    }

    @Test
    fun `used percentage is measured against total`() {
        val (ram, _) = MeminfoParser.parse(meminfo)

        assertEquals(58.62, ram.usedPercentage, TOLERANCE)
    }

    @Test
    fun `aggregate keys win over their anon and file sub-keys`() {
        val (ram, _) = MeminfoParser.parse(meminfo)

        // Active(anon) and Active(file) appear before and after Active; picking either would shift these.
        assertEquals(2.21, ram.active, TOLERANCE)
        assertEquals(3.95, ram.inactive, TOLERANCE)
    }

    @Test
    fun `swap is reported as zram usage`() {
        val (_, zram) = MeminfoParser.parse(meminfo)

        assertTrue(zram.isActive)
        assertEquals(12.88, zram.total, TOLERANCE)
        assertEquals(9.95, zram.available, TOLERANCE)
        assertEquals(2.93, zram.used, TOLERANCE)
        assertEquals(22.76, zram.usedPercentage, TOLERANCE)
    }

    @Test
    fun `unreadable meminfo degrades to zeroes`() {
        val (ram, zram) = MeminfoParser.parse("")

        assertEquals(0.0, ram.total, TOLERANCE)
        assertEquals(0.0, ram.usedPercentage, TOLERANCE)
        assertFalse(zram.isActive)
        assertEquals(0.0, zram.usedPercentage, TOLERANCE)
    }

    @Test
    fun `a device without swap reads as inactive zram`() {
        val withoutSwap = "MemTotal:  4000000 kB\nMemAvailable: 2000000 kB\nSwapTotal: 0 kB\nSwapFree: 0 kB"
        val (_, zram) = MeminfoParser.parse(withoutSwap)

        assertFalse(zram.isActive)
        assertEquals(0.0, zram.usedPercentage, TOLERANCE)
    }

    @Test
    fun `lines without a colon and non numeric values are skipped`() {
        val (ram, _) = MeminfoParser.parse("MemTotal:  not-a-number kB\nJunk line\nMemAvailable: 5000000 kB")

        assertEquals(0.0, ram.total, TOLERANCE)
        assertEquals(5.12, ram.available, TOLERANCE)
    }

    private companion object {
        const val TOLERANCE = 0.005
    }
}
