package com.rve.systemmonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.rve.systemmonitor.domain.model.SensorInfo
import com.rve.systemmonitor.domain.model.SensorReading
import com.rve.systemmonitor.domain.repository.SensorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow

@HiltViewModel
class SensorsViewModel @Inject constructor(private val sensorRepository: SensorRepository) : ViewModel() {

    val sensors: ImmutableList<SensorInfo> by lazy { sensorRepository.getSensors().toImmutableList() }

    fun sensorReading(sensorId: Int): Flow<SensorReading> = sensorRepository.getSensorReading(sensorId)
}
