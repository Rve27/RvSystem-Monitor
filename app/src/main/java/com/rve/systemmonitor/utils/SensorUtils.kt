package com.rve.systemmonitor.utils

import android.hardware.Sensor
import com.rve.systemmonitor.domain.model.SensorVisualType

object SensorUtils {

    fun getTypeName(type: Int, stringType: String): String = when (type) {
        Sensor.TYPE_ACCELEROMETER -> "Accelerometer"

        Sensor.TYPE_ACCELEROMETER_UNCALIBRATED -> "Accelerometer (Uncalibrated)"

        Sensor.TYPE_AMBIENT_TEMPERATURE -> "Ambient Temperature"

        // AOSP keeps this id hidden (TYPE_DEVICE_ORIENTAION / android.sensor.device_orientation), so no constant exists
        27 -> "Device Orientation"

        Sensor.TYPE_GAME_ROTATION_VECTOR -> "Game Rotation Vector"

        Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> "Geomagnetic Rotation Vector"

        Sensor.TYPE_GRAVITY -> "Gravity"

        Sensor.TYPE_GYROSCOPE -> "Gyroscope"

        Sensor.TYPE_GYROSCOPE_UNCALIBRATED -> "Gyroscope (Uncalibrated)"

        Sensor.TYPE_HEAD_TRACKER -> "Head Tracker"

        Sensor.TYPE_HEADING -> "Heading"

        Sensor.TYPE_HEART_BEAT -> "Heart Beat"

        Sensor.TYPE_HEART_RATE -> "Heart Rate"

        Sensor.TYPE_HINGE_ANGLE -> "Hinge Angle"

        Sensor.TYPE_LIGHT -> "Light"

        Sensor.TYPE_LINEAR_ACCELERATION -> "Linear Acceleration"

        Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT -> "Low Latency Offbody Detect"

        Sensor.TYPE_MAGNETIC_FIELD -> "Magnetic Field"

        Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED -> "Magnetic Field (Uncalibrated)"

        Sensor.TYPE_MOTION_DETECT -> "Motion Detect"

        Sensor.TYPE_ORIENTATION -> "Orientation"

        Sensor.TYPE_POSE_6DOF -> "Pose 6DOF"

        Sensor.TYPE_PRESSURE -> "Pressure"

        Sensor.TYPE_PROXIMITY -> "Proximity"

        Sensor.TYPE_RELATIVE_HUMIDITY -> "Relative Humidity"

        Sensor.TYPE_ROTATION_VECTOR -> "Rotation Vector"

        Sensor.TYPE_SIGNIFICANT_MOTION -> "Significant Motion"

        Sensor.TYPE_STATIONARY_DETECT -> "Stationary Detect"

        Sensor.TYPE_STEP_COUNTER -> "Step Counter"

        Sensor.TYPE_STEP_DETECTOR -> "Step Detector"

        Sensor.TYPE_TEMPERATURE -> "Temperature"

        else -> nameFromTypeString(stringType) ?: "Type $type"
    }

    // Hidden and vendor types have no public constant, but their string type still reads well:
    // "android.sensor.tilt_detector" -> "Tilt Detector", "xiaomi.sensor.sar" -> "Sar"
    private fun nameFromTypeString(stringType: String): String? = stringType
        .substringAfterLast(".sensor.", stringType)
        .split('.', '_')
        .filter { it.isNotBlank() }
        .joinToString(" ") { it.replaceFirstChar(Char::uppercaseChar) }
        .takeIf { it.isNotEmpty() }

    fun getUnit(type: Int): String = when (type) {
        Sensor.TYPE_ACCELEROMETER,
        Sensor.TYPE_ACCELEROMETER_UNCALIBRATED,
        Sensor.TYPE_GRAVITY,
        Sensor.TYPE_LINEAR_ACCELERATION,
        -> "m/s²"

        Sensor.TYPE_GYROSCOPE,
        Sensor.TYPE_GYROSCOPE_UNCALIBRATED,
        -> "rad/s"

        Sensor.TYPE_MAGNETIC_FIELD,
        Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED,
        -> "µT"

        Sensor.TYPE_AMBIENT_TEMPERATURE,
        Sensor.TYPE_TEMPERATURE,
        -> "°C"

        Sensor.TYPE_HEADING,
        Sensor.TYPE_HINGE_ANGLE,
        Sensor.TYPE_ORIENTATION,
        -> "°"

        Sensor.TYPE_HEART_BEAT,
        Sensor.TYPE_HEART_RATE,
        -> "bpm"

        Sensor.TYPE_LIGHT -> "lx"

        Sensor.TYPE_PRESSURE -> "hPa"

        Sensor.TYPE_PROXIMITY -> "cm"

        Sensor.TYPE_RELATIVE_HUMIDITY -> "%"

        Sensor.TYPE_STEP_COUNTER -> "steps"

        else -> ""
    }

    fun getReportingModeName(mode: Int): String = when (mode) {
        Sensor.REPORTING_MODE_CONTINUOUS -> "Continuous"
        Sensor.REPORTING_MODE_ON_CHANGE -> "On Change"
        Sensor.REPORTING_MODE_ONE_SHOT -> "One Shot"
        Sensor.REPORTING_MODE_SPECIAL_TRIGGER -> "Special Trigger"
        else -> "Unknown"
    }

    fun getVisualType(type: Int): SensorVisualType? = when (type) {
        Sensor.TYPE_ACCELEROMETER,
        Sensor.TYPE_ACCELEROMETER_UNCALIBRATED,
        -> SensorVisualType.Accelerometer3D

        Sensor.TYPE_GRAVITY -> SensorVisualType.Gravity3D

        Sensor.TYPE_LINEAR_ACCELERATION -> SensorVisualType.LinearAcceleration3D

        Sensor.TYPE_GYROSCOPE,
        Sensor.TYPE_GYROSCOPE_UNCALIBRATED,
        -> SensorVisualType.Gyroscope3D

        Sensor.TYPE_MAGNETIC_FIELD,
        Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED,
        -> SensorVisualType.MagneticField3D

        Sensor.TYPE_ROTATION_VECTOR -> SensorVisualType.RotationVector3D

        Sensor.TYPE_GAME_ROTATION_VECTOR -> SensorVisualType.GameRotationVector3D

        Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> SensorVisualType.GeomagneticRotationVector3D

        Sensor.TYPE_POSE_6DOF -> SensorVisualType.Pose6Dof3D

        Sensor.TYPE_HEAD_TRACKER -> SensorVisualType.HeadTracker3D

        Sensor.TYPE_ORIENTATION,
        Sensor.TYPE_HEADING,
        -> SensorVisualType.Compass

        Sensor.TYPE_LIGHT -> SensorVisualType.Light

        Sensor.TYPE_PROXIMITY -> SensorVisualType.Proximity

        27 -> SensorVisualType.DeviceOrientation

        Sensor.TYPE_AMBIENT_TEMPERATURE,
        Sensor.TYPE_TEMPERATURE,
        Sensor.TYPE_HEART_BEAT,
        Sensor.TYPE_HEART_RATE,
        Sensor.TYPE_HINGE_ANGLE,
        Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT,
        Sensor.TYPE_MOTION_DETECT,
        Sensor.TYPE_PRESSURE,
        Sensor.TYPE_RELATIVE_HUMIDITY,
        Sensor.TYPE_SIGNIFICANT_MOTION,
        Sensor.TYPE_STATIONARY_DETECT,
        Sensor.TYPE_STEP_COUNTER,
        Sensor.TYPE_STEP_DETECTOR,
        -> SensorVisualType.Gauge

        else -> null
    }
}
