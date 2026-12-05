package com.rve.systemmonitor.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class WifiSpecs(val rssiDbm: Int? = null, val linkSpeedMbps: Int? = null, val frequencyMHz: Int? = null, val standard: Int? = null)
