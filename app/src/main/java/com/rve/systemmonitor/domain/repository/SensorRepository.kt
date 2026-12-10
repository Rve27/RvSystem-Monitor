package com.rve.systemmonitor.domain.repository

import com.rve.systemmonitor.domain.model.SensorInfo
import com.rve.systemmonitor.domain.model.SensorReading
import kotlinx.coroutines.flow.Flow

interface SensorRepository {
    fun getSensors(): List<SensorInfo>
    fun getSensorReading(sensorId: Int): Flow<SensorReading>
}
