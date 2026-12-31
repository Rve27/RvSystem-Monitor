package com.rve.systemmonitor.data.di

import com.rve.systemmonitor.data.repository.AboutRepositoryImpl
import com.rve.systemmonitor.data.repository.BatteryRepositoryImpl
import com.rve.systemmonitor.data.repository.CpuRepositoryImpl
import com.rve.systemmonitor.data.repository.HardwareRepositoryImpl
import com.rve.systemmonitor.data.repository.InternetProviderRepositoryImpl
import com.rve.systemmonitor.data.repository.MemoryRepositoryImpl
import com.rve.systemmonitor.data.repository.NetworkRepositoryImpl
import com.rve.systemmonitor.data.repository.NotificationRepositoryImpl
import com.rve.systemmonitor.data.repository.OverlayRepositoryImpl
import com.rve.systemmonitor.data.repository.SensorRepositoryImpl
import com.rve.systemmonitor.data.repository.SettingsRepositoryImpl
import com.rve.systemmonitor.data.repository.SpeedTestRepositoryImpl
import com.rve.systemmonitor.data.repository.UpdateRepositoryImpl
import com.rve.systemmonitor.data.repository.WifiRepositoryImpl
import com.rve.systemmonitor.domain.repository.AboutRepository
import com.rve.systemmonitor.domain.repository.BatteryRepository
import com.rve.systemmonitor.domain.repository.CpuRepository
import com.rve.systemmonitor.domain.repository.HardwareRepository
import com.rve.systemmonitor.domain.repository.InternetProviderRepository
import com.rve.systemmonitor.domain.repository.MemoryRepository
import com.rve.systemmonitor.domain.repository.NetworkRepository
import com.rve.systemmonitor.domain.repository.NotificationRepository
import com.rve.systemmonitor.domain.repository.OverlayRepository
import com.rve.systemmonitor.domain.repository.SensorRepository
import com.rve.systemmonitor.domain.repository.SettingsRepository
import com.rve.systemmonitor.domain.repository.SpeedTestRepository
import com.rve.systemmonitor.domain.repository.UpdateRepository
import com.rve.systemmonitor.domain.repository.WifiRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindBatteryRepository(batteryRepositoryImpl: BatteryRepositoryImpl): BatteryRepository

    @Binds
    @Singleton
    abstract fun bindCpuRepository(cpuRepositoryImpl: CpuRepositoryImpl): CpuRepository

    @Binds
    @Singleton
    abstract fun bindMemoryRepository(memoryRepositoryImpl: MemoryRepositoryImpl): MemoryRepository

    @Binds
    @Singleton
    abstract fun bindNetworkRepository(networkRepositoryImpl: NetworkRepositoryImpl): NetworkRepository

    @Binds
    @Singleton
    abstract fun bindSensorRepository(sensorRepositoryImpl: SensorRepositoryImpl): SensorRepository

    @Binds
    @Singleton
    abstract fun bindSpeedTestRepository(speedTestRepositoryImpl: SpeedTestRepositoryImpl): SpeedTestRepository

    @Binds
    @Singleton
    abstract fun bindWifiRepository(wifiRepositoryImpl: WifiRepositoryImpl): WifiRepository

    @Binds
    @Singleton
    abstract fun bindInternetProviderRepository(internetProviderRepositoryImpl: InternetProviderRepositoryImpl): InternetProviderRepository

    @Binds
    @Singleton
    abstract fun bindHardwareRepository(hardwareRepositoryImpl: HardwareRepositoryImpl): HardwareRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(settingsRepositoryImpl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(notificationRepositoryImpl: NotificationRepositoryImpl): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindOverlayRepository(overlayRepositoryImpl: OverlayRepositoryImpl): OverlayRepository

    @Binds
    @Singleton
    abstract fun bindAboutRepository(aboutRepositoryImpl: AboutRepositoryImpl): AboutRepository

    @Binds
    @Singleton
    abstract fun bindUpdateRepository(updateRepositoryImpl: UpdateRepositoryImpl): UpdateRepository
}
