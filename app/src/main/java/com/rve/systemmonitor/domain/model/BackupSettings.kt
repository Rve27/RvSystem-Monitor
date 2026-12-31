package com.rve.systemmonitor.domain.model

import com.rve.systemmonitor.utils.AppLanguage
import com.rve.systemmonitor.utils.BlurEffectMode
import com.rve.systemmonitor.utils.TemperatureUnit
import com.rve.systemmonitor.utils.ThemeMode
import com.rve.systemmonitor.utils.VibrationIntensity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonTransformingSerializer
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class BackupSettings(
    @Serializable(with = AppSettingsMigrationSerializer::class)
    val app: AppSettings = AppSettings(),
    val monitoring: MonitoringSettings = MonitoringSettings(),
    val overlay: OverlaySettings = OverlaySettings(),
    val notification: NotificationSettings = NotificationSettings(),
)

internal object AppSettingsMigrationSerializer : JsonTransformingSerializer<AppSettings>(AppSettings.serializer()) {
    override fun transformDeserialize(element: JsonElement): JsonElement {
        val settings = element.jsonObject
        if ("blurEffectMode" in settings) return element
        val enabled = settings["blurEffectEnabled"]?.jsonPrimitive?.boolean ?: return element
        val mode = if (enabled) BlurEffectMode.ENABLED else BlurEffectMode.DISABLED
        return JsonObject((settings - "blurEffectEnabled") + ("blurEffectMode" to JsonPrimitive(mode.name)))
    }
}

@Serializable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val amoledMode: Boolean = false,
    val isSetupCompleted: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val vibrationIntensity: VibrationIntensity = VibrationIntensity.LIGHT,
    val autoUpdateEnabled: Boolean = true,
    val useShizuku: Boolean = false,
    val useRoot: Boolean = false,
    val updatesPausedUntil: Long = 0L,
    val blurEffectMode: BlurEffectMode = BlurEffectMode.ENABLED,
    val navBarBlurEffectEnabled: Boolean = true,
    val navBarIsFloating: Boolean = true,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
)

@Serializable
data class MonitoringSettings(
    val cpuRefreshDelay: Long = 3000L,
    val memoryRefreshDelay: Long = 3000L,
    val gpuRefreshDelay: Long = 3000L,
    val batteryRefreshDelay: Long = 1000L,
    val networkRefreshDelay: Long = 3000L,
    val batteryGraphHistorySeconds: Int = 60,
)

@Serializable
data class OverlaySettings(
    val isOverlayEnabled: Boolean = false,
    val isFpsEnabled: Boolean = false,
    val isRamEnabled: Boolean = false,
    val isRamPercentageEnabled: Boolean = false,
    val isRamGbEnabled: Boolean = false,
    val isBatteryTempEnabled: Boolean = false,
    val isCpuTempEnabled: Boolean = false,
    val updateInterval: Long = 1000L,
    val textSize: Float = 14f,
    val bgOpacity: Float = 0.5f,
    val padding: Int = 16,
    val textColor: String = "#FF00FF00", // Default Green
    val isVerticalLayout: Boolean = false,
    val cornerRadius: Int = 8,
    val position: OverlayPosition = OverlayPosition.FREE,
    val x: Int = 100,
    val y: Int = 100,
)

@Serializable
data class NotificationSettings(
    val isNotificationEnabled: Boolean = false,
    val isCpuLoadEnabled: Boolean = true,
    val isCpuTempEnabled: Boolean = true,
    val isGpuTempEnabled: Boolean = false,
    val isRamEnabled: Boolean = true,
    val isBatteryLevelEnabled: Boolean = true,
    val isBatteryTempEnabled: Boolean = false,
    val updateInterval: Long = 5000L,
    val useBigStyle: Boolean = true,
)
