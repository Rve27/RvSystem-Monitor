package com.rve.systemmonitor.domain.repository

import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    val isNotificationEnabled: Flow<Boolean>
    val isCpuLoadEnabled: Flow<Boolean>
    val isCpuTempEnabled: Flow<Boolean>
    val isGpuTempEnabled: Flow<Boolean>
    val isRamEnabled: Flow<Boolean>
    val isBatteryLevelEnabled: Flow<Boolean>
    val isBatteryTempEnabled: Flow<Boolean>
    val notificationUpdateInterval: Flow<Long>
    val isBigStyleEnabled: Flow<Boolean>

    suspend fun setNotificationEnabled(enabled: Boolean)
    suspend fun setCpuLoadEnabled(enabled: Boolean)
    suspend fun setCpuTempEnabled(enabled: Boolean)
    suspend fun setGpuTempEnabled(enabled: Boolean)
    suspend fun setRamEnabled(enabled: Boolean)
    suspend fun setBatteryLevelEnabled(enabled: Boolean)
    suspend fun setBatteryTempEnabled(enabled: Boolean)
    suspend fun setNotificationUpdateInterval(delayMillis: Long)
    suspend fun setBigStyleEnabled(enabled: Boolean)
}
