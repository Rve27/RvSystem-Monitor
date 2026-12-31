package com.rve.systemmonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rve.systemmonitor.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class NotificationMonitorViewModel @Inject constructor(private val notificationRepository: NotificationRepository) : ViewModel() {

    val isNotificationEnabled: StateFlow<Boolean> = notificationRepository.isNotificationEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false,
        )

    val isCpuLoadEnabled: StateFlow<Boolean> = notificationRepository.isCpuLoadEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true,
        )

    val isCpuTempEnabled: StateFlow<Boolean> = notificationRepository.isCpuTempEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true,
        )

    val isGpuTempEnabled: StateFlow<Boolean> = notificationRepository.isGpuTempEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false,
        )

    val isRamEnabled: StateFlow<Boolean> = notificationRepository.isRamEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true,
        )

    val isBatteryLevelEnabled: StateFlow<Boolean> = notificationRepository.isBatteryLevelEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true,
        )

    val isBatteryTempEnabled: StateFlow<Boolean> = notificationRepository.isBatteryTempEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false,
        )

    val notificationUpdateInterval: StateFlow<Long> = notificationRepository.notificationUpdateInterval
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 5000L,
        )

    val isBigStyleEnabled: StateFlow<Boolean> = notificationRepository.isBigStyleEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true,
        )

    fun setNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            notificationRepository.setNotificationEnabled(enabled)
        }
    }

    fun setCpuLoadEnabled(enabled: Boolean) {
        viewModelScope.launch {
            notificationRepository.setCpuLoadEnabled(enabled)
        }
    }

    fun setCpuTempEnabled(enabled: Boolean) {
        viewModelScope.launch {
            notificationRepository.setCpuTempEnabled(enabled)
        }
    }

    fun setGpuTempEnabled(enabled: Boolean) {
        viewModelScope.launch {
            notificationRepository.setGpuTempEnabled(enabled)
        }
    }

    fun setRamEnabled(enabled: Boolean) {
        viewModelScope.launch {
            notificationRepository.setRamEnabled(enabled)
        }
    }

    fun setBatteryLevelEnabled(enabled: Boolean) {
        viewModelScope.launch {
            notificationRepository.setBatteryLevelEnabled(enabled)
        }
    }

    fun setBatteryTempEnabled(enabled: Boolean) {
        viewModelScope.launch {
            notificationRepository.setBatteryTempEnabled(enabled)
        }
    }

    fun setNotificationUpdateInterval(delayMillis: Long) {
        viewModelScope.launch {
            notificationRepository.setNotificationUpdateInterval(delayMillis)
        }
    }

    fun setBigStyleEnabled(enabled: Boolean) {
        viewModelScope.launch {
            notificationRepository.setBigStyleEnabled(enabled)
        }
    }
}
