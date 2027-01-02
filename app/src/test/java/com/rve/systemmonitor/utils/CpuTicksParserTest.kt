package com.rve.systemmonitor.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CpuTicksParserTest {

    private val firstSample = """
        cpu  100 0 0 700 0 0 0 0
        cpu0 100 0 0 300 0 0 0 0
        cpu1 0 0 0 400 0 0 0 0
        intr 514176599 0 222358540
        ctxt 954164650
        btime 1767000000
    """.trimIndent()

    private val secondSample = """
        cpu  200 0 0 750 0 0 0 0
        cpu0 180 0 0 320 0 0 0 0
        cpu1 20 0 0 400 0 0 0 0
    """.trimIndent()

    @Test
    fun `the first sample reports unmeasured rather than zero load`() {
        val loads = CpuTicksParser.loadsBetween(null, CpuTicksParser.parse(firstSample, CORES)!!)

        assertTrue(loads.contentEquals(doubleArrayOf(-1.0, -1.0, -1.0)))
    }

    @Test
    fun `load is the busy share of the tick delta`() {
        val loads = CpuTicksParser.loadsBetween(
            CpuTicksParser.parse(firstSample, CORES),
            CpuTicksParser.parse(secondSample, CORES)!!,
        )

        assertEquals(66.67, loads[0], TOLERANCE)
        assertEquals(80.0, loads[1], TOLERANCE)
        assertEquals(100.0, loads[2], TOLERANCE)
    }

    @Test
    fun `iowait counts as idle time`() {
        val busy = "cpu  100 0 0 0 0 0 0 0"
        val withIowait = "cpu  100 0 0 0 100 0 0 0"

        val loads = CpuTicksParser.loadsBetween(
            CpuTicksParser.parse(busy, 0),
            CpuTicksParser.parse(withIowait, 0)!!,
        )

        assertEquals(0.0, loads[0], TOLERANCE)
    }

    @Test
    fun `unchanged counters read as idle`() {
        val loads = CpuTicksParser.loadsBetween(
            CpuTicksParser.parse(firstSample, CORES),
            CpuTicksParser.parse(firstSample, CORES)!!,
        )

        assertTrue(loads.contentEquals(doubleArrayOf(0.0, 0.0, 0.0)))
    }

    @Test
    fun `counter regressions saturate instead of wrapping`() {
        val loads = CpuTicksParser.loadsBetween(
            CpuTicksParser.parse(secondSample, CORES),
            CpuTicksParser.parse(firstSample, CORES)!!,
        )

        assertTrue(loads.contentEquals(doubleArrayOf(0.0, 0.0, 0.0)))
    }

    @Test
    fun `a core missing from the new sample reads as idle`() {
        val lostCore = "cpu  200 0 0 750 0 0 0 0\ncpu0 180 0 0 320 0 0 0 0"
        val loads = CpuTicksParser.loadsBetween(
            CpuTicksParser.parse(firstSample, CORES),
            CpuTicksParser.parse(lostCore, CORES)!!,
        )

        assertEquals(0.0, loads[2], TOLERANCE)
        assertEquals(80.0, loads[1], TOLERANCE)
    }

    @Test
    fun `non cpu lines are never parsed`() {
        val parsed = CpuTicksParser.parse(firstSample, CORES)!!

        assertEquals(3, parsed.size)
        assertEquals(100L, parsed[0]?.user)
    }

    @Test
    fun `cores beyond the reported count are dropped`() {
        val extra = "cpu  1 0 0 1 0 0 0 0\ncpu0 1 0 0 1 0 0 0 0\ncpu1 1 0 0 1 0 0 0 0\ncpu2 9 0 0 9 0 0 0 0"
        val parsed = CpuTicksParser.parse(extra, CORES)!!

        assertEquals(CORES + 1, parsed.size)
    }

    @Test
    fun `blank proc stat reports no data`() {
        assertNull(CpuTicksParser.parse("", CORES))
        assertNull(CpuTicksParser.parse("   \n  ", CORES))
    }

    @Test
    fun `a real proc stat yields one row per core plus the aggregate`() {
        val parsed = CpuTicksParser.parse(ONYX_STAT, ONYX_CORES)!!

        assertEquals(ONYX_CORES + 1, parsed.size)
        assertTrue(parsed.all { it != null })
        assertEquals(460649L, parsed[8]?.user)
    }

    private companion object {
        const val CORES = 2
        const val ONYX_CORES = 8
        const val TOLERANCE = 0.01

        val ONYX_STAT = """
            cpu  4842083 326187 5615157 33577344 12979 1259273 143457 1603 0 0
            cpu0 770322 52467 1483215 2596071 2087 537383 89323 223 0 0
            cpu1 840596 65035 1253669 3246955 2201 197593 21309 175 0 0
            cpu2 526462 38996 463575 4670772 1271 74970 3747 188 0 0
            cpu3 531065 34048 423485 4735412 1245 65520 2648 147 0 0
            cpu4 605412 32400 418817 4659061 1275 63736 2609 155 0 0
            cpu5 552729 37120 678134 4285609 1211 149443 11967 314 0 0
            cpu6 554845 37978 676830 4296510 1236 143228 10103 184 0 0
            cpu7 460649 28139 217429 5086950 2449 27398 1748 215 0 0
            intr 514176599 0 222358540 23467974
            ctxt 954164650 0
        """.trimIndent()
    }
}
