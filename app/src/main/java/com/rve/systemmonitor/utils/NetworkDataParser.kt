package com.rve.systemmonitor.utils

import com.rve.systemmonitor.domain.model.NetworkData
import com.rve.systemmonitor.domain.model.NetworkInterface

/**
 * Pure parser for privileged network statistics (no Android imports, unit-testable).
 *
 * [parseProcNetDev] parses the text of `/proc/net/dev` and optionally the output of
 * `ip link` (used for per-interface up/down state).
 */
object NetworkDataParser {

    /**
     * @param procNetDevText raw contents of /proc/net/dev
     * @param ipLinkText raw output of `ip link`, or empty when unavailable
     */
    fun parseProcNetDev(procNetDevText: String, ipLinkText: String = ""): NetworkData {
        val linkStates = parseLinkStates(ipLinkText)

        var totalRx = 0L
        var totalTx = 0L
        val interfaces = mutableListOf<NetworkInterface>()

        for (line in procNetDevText.lineSequence().drop(2)) {
            val colonIndex = line.indexOf(':')
            if (colonIndex <= 0) continue

            val name = line.substring(0, colonIndex).trim()
            if (name.isEmpty() || name == "lo") continue

            val counters = line.substring(colonIndex + 1)
                .split(' ')
                .filter { it.isNotEmpty() }
                .mapNotNull { it.toLongOrNull() }
            if (counters.size < 12) continue

            val rxBytes = counters[0]
            val txBytes = counters[8]
            totalRx += rxBytes
            totalTx += txBytes

            val isUp = linkStates[name]
                ?: (rxBytes > 0 || txBytes > 0)

            interfaces += NetworkInterface(
                name = name,
                rxBytes = rxBytes,
                txBytes = txBytes,
                rxPackets = counters[1],
                txPackets = counters[9],
                rxErrors = counters[2],
                txErrors = counters[10],
                rxDrops = counters[3],
                txDrops = counters[11],
                isUp = isUp,
            )
        }

        return NetworkData(
            total = NetworkInterface(rxBytes = totalRx, txBytes = totalTx, isUp = true),
            interfaces = interfaces
                .filter { it.isUp || it.rxBytes > 0 || it.txBytes > 0 }
                .sortedByDescending { it.rxBytes + it.txBytes },
        )
    }

    /** Maps interface name to up-state from `ip link` output ("state UP", "state UNKNOWN"). */
    private fun parseLinkStates(ipLinkText: String): Map<String, Boolean> {
        if (ipLinkText.isBlank()) return emptyMap()

        val states = mutableMapOf<String, Boolean>()
        for (line in ipLinkText.lineSequence()) {
            val colonIndex = line.indexOf(':')
            if (colonIndex <= 0) continue

            val name = line.substring(colonIndex + 1).substringBefore(':').trim()
            if (name.isEmpty()) continue

            val state = line.substringAfter("state ", "").substringBefore(' ')
            states[name] = state == "UP" || state == "UNKNOWN"
        }
        return states
    }
}
