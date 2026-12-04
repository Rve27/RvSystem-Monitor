package com.rve.systemmonitor.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkDataParserTest {

    private val procNetDev = """
        Inter-|   Receive                                                |  Transmit
         face |bytes    packets errs drop fifo frame compressed multicast|bytes    packets errs drop fifo colls carrier compressed
            lo: 444874646 8099372    0    0    0     0          0         0 444874646 8099372    0    0    0     0       0          0
        dummy0:       0       0    0    0    0     0          0         0        0       0    0    0    0     0       0          0
          eth0:    1000      10    0    0    0     0          0         0      500       5    0    0    0     0       0          0
          wlan0: 4000000 1500    100   80    0     0          0         0  2000000  500    50   40    0     0       0          0
    """.trimIndent()

    private val ipLink = """
        1: lo: <LOOPBACK,UP,LOWER_UP> mtu 65536 qdisc noqueue state UNKNOWN mode DEFAULT group default qlen 1000
        2: dummy0: <BROADCAST,NOARP> mtu 1500 qdisc noop state DOWN mode DEFAULT group default qlen 1000
        3: eth0: <BROADCAST,MULTICAST> mtu 1500 qdisc noop state DOWN mode DEFAULT group default qlen 1000
        4: wlan0: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 qdisc noqueue state UP mode DORMANT group default qlen 3000
    """.trimIndent()

    @Test
    fun `parses interfaces, skips lo and headers, sums totals`() {
        val data = NetworkDataParser.parseProcNetDev(procNetDev, ipLink)

        assertEquals(4001000L, data.total.rxBytes)
        assertEquals(2000500L, data.total.txBytes)
        assertEquals(2, data.interfaces.size)

        val wlan = data.interfaces[0]
        assertEquals("wlan0", wlan.name)
        assertEquals(4000000L, wlan.rxBytes)
        assertEquals(2000000L, wlan.txBytes)
        assertEquals(1500L, wlan.rxPackets)
        assertEquals(500L, wlan.txPackets)
        assertEquals(100L, wlan.rxErrors)
        assertEquals(50L, wlan.txErrors)
        assertEquals(80L, wlan.rxDrops)
        assertEquals(40L, wlan.txDrops)
        assertTrue(wlan.isUp)
    }

    @Test
    fun `sorts interfaces by total traffic`() {
        val data = NetworkDataParser.parseProcNetDev(procNetDev, ipLink)

        assertEquals(listOf("wlan0", "eth0"), data.interfaces.map { it.name })
    }

    @Test
    fun `uses ip link states when available`() {
        val data = NetworkDataParser.parseProcNetDev(procNetDev, ipLink)

        val eth = data.interfaces.first { it.name == "eth0" }
        assertFalse(eth.isUp)
    }

    @Test
    fun `falls back to traffic-based state without ip link output`() {
        val data = NetworkDataParser.parseProcNetDev(procNetDev)

        val wlan = data.interfaces.first { it.name == "wlan0" }
        assertTrue(wlan.isUp)

        val eth = data.interfaces.first { it.name == "eth0" }
        assertTrue(eth.isUp)
    }

    @Test
    fun `filters out down interfaces without traffic`() {
        val data = NetworkDataParser.parseProcNetDev(procNetDev, ipLink)

        assertTrue(data.interfaces.none { it.name == "dummy0" })
    }

    @Test
    fun `skips malformed lines and handles empty input`() {
        val data = NetworkDataParser.parseProcNetDev("garbage\nno colon here\nx: not numbers\n")

        assertEquals(0L, data.total.rxBytes)
        assertTrue(data.interfaces.isEmpty())
    }
}
