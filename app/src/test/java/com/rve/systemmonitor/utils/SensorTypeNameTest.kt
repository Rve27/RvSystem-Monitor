package com.rve.systemmonitor.utils

import android.hardware.Sensor
import org.junit.Assert.assertEquals
import org.junit.Test

class SensorTypeNameTest {

    @Test
    fun knownTypesKeepTheirConstantName() {
        assertEquals("Accelerometer", SensorUtils.getTypeName(Sensor.TYPE_ACCELEROMETER, "android.sensor.accelerometer"))
        assertEquals("Device Orientation", SensorUtils.getTypeName(27, ""))
    }

    @Test
    fun hiddenAndVendorTypesFallBackToStringType() {
        assertEquals("Tilt Detector", SensorUtils.getTypeName(22, "android.sensor.tilt_detector"))
        assertEquals("Dynamic Sensor Meta", SensorUtils.getTypeName(32, "android.sensor.dynamic_sensor_meta"))
        assertEquals("Ambientlight Factory", SensorUtils.getTypeName(33171007, "xiaomi.sensor.ambientlight.factory"))
        assertEquals("Sar", SensorUtils.getTypeName(33171015, "xiaomi.sensor.sar"))
        assertEquals("Weird Vendor Name", SensorUtils.getTypeName(999, "weird.vendor_name"))
    }

    @Test
    fun typesWithoutAStringTypeStillShowTheirId() {
        assertEquals("Type 999", SensorUtils.getTypeName(999, ""))
        assertEquals("Type 999", SensorUtils.getTypeName(999, "android.sensor."))
    }
}
