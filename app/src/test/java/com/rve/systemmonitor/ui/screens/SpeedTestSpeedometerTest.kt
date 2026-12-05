package com.rve.systemmonitor.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedTestSpeedometerTest {
    @Test
    fun zeroSpeed_parksNeedleAtStart() {
        assertEquals(0f, speedometerFraction(0f), 0f)
    }

    @Test
    fun negativeSpeed_doesNotMoveNeedleBelowStart() {
        assertEquals(0f, speedometerFraction(-1f), 0f)
    }

    @Test
    fun scaleTicks_convertMegabytesToMegabits() {
        val ticksMbps = listOf(0f, 10f, 100f, 1_000f, 10_000f)
        val expectedFractions = listOf(0f, 0.2603453f, 0.5010749f, 0.7501004f, 1f)

        ticksMbps.zip(expectedFractions).forEach { (mbps, expected) ->
            assertEquals(expected, speedometerFraction(mbps / 8f), 0.00001f)
        }
    }

    @Test
    fun risingSpeeds_moveNeedleForwardAcrossTheRange() {
        val speeds = listOf(0f, 0.01f, 0.1f, 1f, 10f, 100f, 500f, 1_250f)

        speeds.zipWithNext().forEach { (slower, faster) ->
            assertTrue(speedometerFraction(slower) < speedometerFraction(faster))
        }
    }

    @Test
    fun fallingSpeeds_moveNeedleBackward() {
        val speeds = listOf(500f, 125f, 12.5f, 1.25f, 0f)

        speeds.zipWithNext().forEach { (faster, slower) ->
            assertTrue(speedometerFraction(faster) > speedometerFraction(slower))
        }
    }

    @Test
    fun speedsAboveTenGigabits_stopNeedleAtEnd() {
        assertEquals(1f, speedometerFraction(1_250f), 0f)
        assertEquals(1f, speedometerFraction(2_500f), 0f)
        assertEquals(1f, speedometerFraction(Float.MAX_VALUE), 0f)
    }
}
