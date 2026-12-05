package com.rve.systemmonitor.utils

import kotlinx.serialization.Serializable

@Serializable
enum class BlurEffectMode(val radiusScale: Float) {
    ENABLED(1f),
    DISABLED(0f),
    REDUCED(0.5f),
}
