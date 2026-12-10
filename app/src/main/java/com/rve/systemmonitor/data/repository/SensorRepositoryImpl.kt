package com.rve.systemmonitor.data.repository

import android.app.Application
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.rve.systemmonitor.domain.model.SensorInfo
import com.rve.systemmonitor.domain.model.SensorReading
import com.rve.systemmonitor.domain.repository.SensorRepository
import com.rve.systemmonitor.utils.SensorUtils
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

@Singleton
class SensorRepositoryImpl @Inject constructor(private val application: Application) : SensorRepository {

    private val sensorManager: SensorManager? = application.getSystemService(SensorManager::class.java)

    private val sensorList: List<Sensor> by lazy {
        sensorManager?.getSensorList(Sensor.TYPE_ALL).orEmpty()
    }

    override fun getSensors(): List<SensorInfo> = sensorList
        .mapIndexed { index, sensor ->
            // legacy HALs can report no string type at all
            val stringType = sensor.stringType.orEmpty()
            SensorInfo(
                id = index,
                name = sensor.name,
                vendor = sensor.vendor,
                version = sensor.version,
                type = sensor.type,
                typeName = SensorUtils.getTypeName(sensor.type, stringType),
                stringType = stringType,
                unit = SensorUtils.getUnit(sensor.type),
                resolution = sensor.resolution,
                maximumRange = sensor.maximumRange,
                power = sensor.power,
                minDelay = sensor.minDelay,
                maxDelay = sensor.maxDelay,
                reportingModeName = SensorUtils.getReportingModeName(sensor.reportingMode),
                isWakeUp = sensor.isWakeUpSensor,
            )
        }
        .sortedWith(compareBy({ it.typeName }, { it.name }, { it.id }))

    override fun getSensorReading(sensorId: Int): Flow<SensorReading> = callbackFlow {
        val manager = sensorManager
        val sensor = sensorList.getOrNull(sensorId)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                trySend(SensorReading(event.values.toList().toImmutableList()))
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val registered = manager != null && sensor != null && runCatching {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }.getOrDefault(false)

        if (!registered) {
            close()
        }

        awaitClose {
            if (registered) {
                runCatching { manager?.unregisterListener(listener) }
            }
        }
    }.conflate()
}
