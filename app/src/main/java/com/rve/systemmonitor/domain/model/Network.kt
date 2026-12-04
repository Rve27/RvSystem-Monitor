package com.rve.systemmonitor.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class NetworkInterface(
    val name: String = "",
    val rxBytes: Long = 0L,
    val txBytes: Long = 0L,
    val rxPackets: Long = 0L,
    val txPackets: Long = 0L,
    val rxErrors: Long = 0L,
    val txErrors: Long = 0L,
    val rxDrops: Long = 0L,
    val txDrops: Long = 0L,
    val rxRateBps: Long = 0L,
    val txRateBps: Long = 0L,
    val isUp: Boolean = false,
)

@Immutable
data class NetworkData(val total: NetworkInterface = NetworkInterface(), val interfaces: List<NetworkInterface> = emptyList())
