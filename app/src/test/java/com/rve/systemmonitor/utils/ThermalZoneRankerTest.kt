package com.rve.systemmonitor.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThermalZoneRankerTest {

    // The full thermal_zone type list from a Snapdragon device, decoys included.
    private val onyxZones = listOf(
        "aoss-0", "aoss-2", "aoss-3", "camera-0", "camera-1", "video", "ddr-0",
        "cpu-0-0-0", "cpu-0-1-0", "cpu-1-0-0", "cpu-1-0-1", "cpu-1-1-0", "cpu-1-1-1",
        "cpu-1-2-0", "cpu-1-2-1", "cpu-1-3-0", "cpu-1-3-1", "cpu-1-4-0", "cpu-1-4-1",
        "cpu-2-0-0", "cpu-2-0-1", "cpu-2-0-2", "cpu_therm", "cpuss-0-0", "cpuss-0-1",
        "gpu-0", "gpu-1", "gpu-2", "gpu-3", "gpu-4", "gpu-5", "socd",
        "nsphvx-0", "mdmss-0", "pmxr2230-bcl-lvl0", "pm7550ba-ibat-lvl0", "vbat",
    )

    @Test
    fun `qualcomm cluster-core-sensor zones map onto cores in cluster order`() {
        assertEquals(
            listOf(
                "cpu-0-0-0", "cpu-0-1-0", "cpu-1-0-0", "cpu-1-1-0",
                "cpu-1-2-0", "cpu-1-3-0", "cpu-1-4-0", "cpu-2-0-0",
            ),
            ThermalZoneRanker.rankCoreZones(onyxZones, 8),
        )
    }

    @Test
    fun `electrical and cluster-wide zones never take a core slot`() {
        val ranked = ThermalZoneRanker.rankCoreZones(onyxZones, 8)

        assertTrue(ranked.filterNotNull().none { it in NON_CORE_ZONES })
    }

    @Test
    fun `the duplicate sensor of a core loses to the zeroth one`() {
        val ranked = ThermalZoneRanker.rankCoreZones(onyxZones, 8)

        assertTrue(ranked.none { it?.endsWith("-1") == true })
    }

    @Test
    fun `mtk cpu_little and cpu_big zones are placed by their number`() {
        val mtk = listOf("cpu_little1", "cpu_little2", "cpu_big1", "cpu-thermal")

        assertEquals(
            listOf("cpu_little1", "cpu_little2", "cpu_big1"),
            ThermalZoneRanker.rankCoreZones(mtk, 3),
        )
    }

    @Test
    fun `bare cluster names with a core suffix are understood`() {
        val qualcommNamed = listOf("cpu-little-core0", "cpu-big-core1", "gpu-thermal")

        // Slots are positional, so the big core lands on index 1 even though its cluster is 2.
        assertEquals(
            listOf("cpu-little-core0", "cpu-big-core1", null),
            ThermalZoneRanker.rankCoreZones(qualcommNamed, 3),
        )
    }

    @Test
    fun `silver gold prime naming is ranked by cluster then core`() {
        val armNamed = listOf("cpu0-silver", "cpu1-gold", "cpu2-prime")

        assertEquals(
            listOf("cpu0-silver", "cpu1-gold", "cpu2-prime"),
            ThermalZoneRanker.rankCoreZones(armNamed, 3),
        )
    }

    @Test
    fun `tsens sensors are ordered by core with the unnumbered one last`() {
        val tsens = listOf("tsens_tz_sensor0", "tsens_tz_sensor1", "tsens_tz_sensor9")

        assertEquals(
            listOf("tsens_tz_sensor1", "tsens_tz_sensor9"),
            ThermalZoneRanker.rankCoreZones(tsens, 2),
        )
    }

    @Test
    fun `cores without a zone read as absent`() {
        assertEquals(
            listOf("cpu-0-0-0", null, null),
            ThermalZoneRanker.rankCoreZones(listOf("cpu-0-0-0", "cpu-0-0-1"), 3),
        )
    }

    @Test
    fun `an unknown core count yields no mapping`() {
        assertTrue(ThermalZoneRanker.rankCoreZones(onyxZones, 0).isEmpty())
    }

    @Test
    fun `the ranking does not depend on directory order`() {
        assertEquals(
            ThermalZoneRanker.rankCoreZones(onyxZones, 8),
            ThermalZoneRanker.rankCoreZones(onyxZones.reversed(), 8),
        )
    }

    @Test
    fun `a zone with no digits is ignored`() {
        assertNull(ThermalZoneRanker.rankCoreZones(listOf("cpu-thermal", "soc-thermal"), 1)[0])
    }

    private companion object {
        val NON_CORE_ZONES = setOf("vbat", "pmxr2230-bcl-lvl0", "pm7550ba-ibat-lvl0", "cpu_therm", "cpuss-0-0", "socd", "gpu-0")
    }
}
