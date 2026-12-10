package com.rve.systemmonitor.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class SensorInfo(
    val id: Int = 0,
    val name: String = "unknown",
    val vendor: String = "unknown",
    val version: Int = 0,
    val type: Int = 0,
    val typeName: String = "unknown",
    val stringType: String = "",
    val unit: String = "",
    val resolution: Float = 0f,
    val maximumRange: Float = 0f,
    val power: Float = 0f,
    val minDelay: Int = 0,
    val maxDelay: Int = 0,
    val reportingModeName: String = "unknown",
    val isWakeUp: Boolean = false,
)

@Immutable
data class SensorReading(val values: ImmutableList<Float> = persistentListOf())

enum class SensorVisualType {
    AxisBars,
    Gauge,
    Compass,
    Light,
    Proximity,
    DeviceOrientation,
    ChannelStrip,
    Accelerometer3D,
    Gravity3D,
    LinearAcceleration3D,
    Gyroscope3D,
    MagneticField3D,
    RotationVector3D,
    GameRotationVector3D,
    GeomagneticRotationVector3D,
    Pose6Dof3D,
    HeadTracker3D,
}
