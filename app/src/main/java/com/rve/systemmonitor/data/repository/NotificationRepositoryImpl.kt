package com.rve.systemmonitor.data.repository

import android.app.Application
import com.rve.systemmonitor.domain.repository.NotificationRepository
import com.rve.systemmonitor.utils.NotificationPreferences
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class NotificationRepositoryImpl @Inject constructor(application: Application) : NotificationRepository {

    private val notificationPreferences = NotificationPreferences(application)

    override val isNotificationEnabled: Flow<Boolean> = notificationPreferences.isNotificationEnabledFlow
    override val isCpuLoadEnabled: Flow<Boolean> = notificationPreferences.isCpuLoadEnabledFlow
    override val isCpuTempEnabled: Flow<Boolean> = notificationPreferences.isCpuTempEnabledFlow
    override val isGpuTempEnabled: Flow<Boolean> = notificationPreferences.isGpuTempEnabledFlow
    override val isRamEnabled: Flow<Boolean> = notificationPreferences.isRamEnabledFlow
    override val isBatteryLevelEnabled: Flow<Boolean> = notificationPreferences.isBatteryLevelEnabledFlow
    override val isBatteryTempEnabled: Flow<Boolean> = notificationPreferences.isBatteryTempEnabledFlow
    override val notificationUpdateInterval: Flow<Long> = notificationPreferences.notificationUpdateIntervalFlow
    override val isBigStyleEnabled: Flow<Boolean> = notificationPreferences.isBigStyleEnabledFlow

    override suspend fun setNotificationEnabled(enabled: Boolean) {
        notificationPreferences.saveIsNotificationEnabled(enabled)
    }

    override suspend fun setCpuLoadEnabled(enabled: Boolean) {
        notificationPreferences.saveIsCpuLoadEnabled(enabled)
    }

    override suspend fun setCpuTempEnabled(enabled: Boolean) {
        notificationPreferences.saveIsCpuTempEnabled(enabled)
    }

    override suspend fun setGpuTempEnabled(enabled: Boolean) {
        notificationPreferences.saveIsGpuTempEnabled(enabled)
    }

    override suspend fun setRamEnabled(enabled: Boolean) {
        notificationPreferences.saveIsRamEnabled(enabled)
    }

    override suspend fun setBatteryLevelEnabled(enabled: Boolean) {
        notificationPreferences.saveIsBatteryLevelEnabled(enabled)
    }

    override suspend fun setBatteryTempEnabled(enabled: Boolean) {
        notificationPreferences.saveIsBatteryTempEnabled(enabled)
    }

    override suspend fun setNotificationUpdateInterval(delayMillis: Long) {
        notificationPreferences.saveNotificationUpdateInterval(delayMillis)
    }

    override suspend fun setBigStyleEnabled(enabled: Boolean) {
        notificationPreferences.saveIsBigStyleEnabled(enabled)
    }
}
