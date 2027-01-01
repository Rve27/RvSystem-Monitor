package com.rve.systemmonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rve.systemmonitor.domain.model.NetworkData
import com.rve.systemmonitor.domain.repository.CpuRepository
import com.rve.systemmonitor.domain.repository.HardwareRepository
import com.rve.systemmonitor.domain.repository.NetworkRepository
import com.rve.systemmonitor.domain.repository.SensorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel
@Inject
constructor(
    private val hardwareRepository: HardwareRepository,
    private val cpuRepository: CpuRepository,
    private val networkRepository: NetworkRepository,
    private val sensorRepository: SensorRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = MutableStateFlow(
        HomeUiState(
            device = hardwareRepository.getDeviceInfo(),
            os = hardwareRepository.getOSInfo(),
            display = hardwareRepository.getDisplayInfo(),
            cpu = cpuRepository.getCpuInfo(),
            gpu = hardwareRepository.getGpuInfo(),
            sensorCount = sensorRepository.getSensors().size,
        ),
    )

    val networkData: StateFlow<NetworkData> = networkRepository.getNetworkData()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NetworkData(),
        )
}
