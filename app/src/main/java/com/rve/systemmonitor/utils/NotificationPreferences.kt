package com.rve.systemmonitor.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow

val Context.notificationDataStore: DataStore<Preferences> by preferencesDataStore(name = "notification_settings")

class NotificationPreferences(private val context: Context) {
    companion object {
        val IS_NOTIFICATION_ENABLED_KEY = booleanPreferencesKey("is_notification_enabled")
        val SHOW_CPU_LOAD_KEY = booleanPreferencesKey("show_cpu_load")
        val SHOW_CPU_TEMP_KEY = booleanPreferencesKey("show_cpu_temp")
        val SHOW_GPU_TEMP_KEY = booleanPreferencesKey("show_gpu_temp")
        val SHOW_RAM_KEY = booleanPreferencesKey("show_ram")
        val SHOW_BATTERY_LEVEL_KEY = booleanPreferencesKey("show_battery_level")
        val SHOW_BATTERY_TEMP_KEY = booleanPreferencesKey("show_battery_temp")
        val NOTIFICATION_UPDATE_INTERVAL_KEY = longPreferencesKey("notification_update_interval")
        val USE_BIG_STYLE_KEY = booleanPreferencesKey("use_big_style")
    }

    val isNotificationEnabledFlow: Flow<Boolean> = context.notificationDataStore.getValueFlow(IS_NOTIFICATION_ENABLED_KEY, false)
    val isCpuLoadEnabledFlow: Flow<Boolean> = context.notificationDataStore.getValueFlow(SHOW_CPU_LOAD_KEY, true)
    val isCpuTempEnabledFlow: Flow<Boolean> = context.notificationDataStore.getValueFlow(SHOW_CPU_TEMP_KEY, true)
    val isGpuTempEnabledFlow: Flow<Boolean> = context.notificationDataStore.getValueFlow(SHOW_GPU_TEMP_KEY, false)
    val isRamEnabledFlow: Flow<Boolean> = context.notificationDataStore.getValueFlow(SHOW_RAM_KEY, true)
    val isBatteryLevelEnabledFlow: Flow<Boolean> = context.notificationDataStore.getValueFlow(SHOW_BATTERY_LEVEL_KEY, true)
    val isBatteryTempEnabledFlow: Flow<Boolean> = context.notificationDataStore.getValueFlow(SHOW_BATTERY_TEMP_KEY, false)
    val notificationUpdateIntervalFlow: Flow<Long> = context.notificationDataStore.getValueFlow(NOTIFICATION_UPDATE_INTERVAL_KEY, 5000L)
    val isBigStyleEnabledFlow: Flow<Boolean> = context.notificationDataStore.getValueFlow(USE_BIG_STYLE_KEY, true)

    suspend fun saveIsNotificationEnabled(enabled: Boolean) = context.notificationDataStore.setValue(IS_NOTIFICATION_ENABLED_KEY, enabled)
    suspend fun saveIsCpuLoadEnabled(enabled: Boolean) = context.notificationDataStore.setValue(SHOW_CPU_LOAD_KEY, enabled)
    suspend fun saveIsCpuTempEnabled(enabled: Boolean) = context.notificationDataStore.setValue(SHOW_CPU_TEMP_KEY, enabled)
    suspend fun saveIsGpuTempEnabled(enabled: Boolean) = context.notificationDataStore.setValue(SHOW_GPU_TEMP_KEY, enabled)
    suspend fun saveIsRamEnabled(enabled: Boolean) = context.notificationDataStore.setValue(SHOW_RAM_KEY, enabled)
    suspend fun saveIsBatteryLevelEnabled(enabled: Boolean) = context.notificationDataStore.setValue(SHOW_BATTERY_LEVEL_KEY, enabled)
    suspend fun saveIsBatteryTempEnabled(enabled: Boolean) = context.notificationDataStore.setValue(SHOW_BATTERY_TEMP_KEY, enabled)
    suspend fun saveNotificationUpdateInterval(delayMillis: Long) =
        context.notificationDataStore.setValue(NOTIFICATION_UPDATE_INTERVAL_KEY, delayMillis)
    suspend fun saveIsBigStyleEnabled(enabled: Boolean) = context.notificationDataStore.setValue(USE_BIG_STYLE_KEY, enabled)
}
