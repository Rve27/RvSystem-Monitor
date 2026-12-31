package com.rve.systemmonitor.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.rve.systemmonitor.MainActivity
import com.rve.systemmonitor.R
import com.rve.systemmonitor.data.di.ApplicationScope
import com.rve.systemmonitor.domain.model.CPU
import com.rve.systemmonitor.domain.model.NotificationMetricFlags
import com.rve.systemmonitor.domain.model.NotificationMetrics
import com.rve.systemmonitor.domain.model.NotificationText
import com.rve.systemmonitor.domain.repository.CpuRepository
import com.rve.systemmonitor.domain.repository.NotificationRepository
import com.rve.systemmonitor.domain.repository.SettingsRepository
import com.rve.systemmonitor.privileged.PrivilegedAccess
import com.rve.systemmonitor.utils.BatteryUtils
import com.rve.systemmonitor.utils.GpuUtils
import com.rve.systemmonitor.utils.MemoryUtils
import com.rve.systemmonitor.utils.NotificationMetricsFormatter
import com.rve.systemmonitor.utils.TemperatureUnit
import com.rve.systemmonitor.utils.ThermalUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@AndroidEntryPoint
class SystemMetricsNotificationService : Service() {

    @Inject
    lateinit var notificationRepository: NotificationRepository

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var cpuRepository: CpuRepository

    @Inject
    lateinit var privilegedAccess: PrivilegedAccess

    @Inject
    @field:ApplicationScope
    lateinit var applicationScope: CoroutineScope

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)

    // Set in onCreate: @AndroidEntryPoint injects fields after the constructor returns.
    private lateinit var cpuReadings: StateFlow<CPU>

    private val privilegedReady = MutableStateFlow(false)

    private val notificationManager: NotificationManager by lazy { getSystemService(NotificationManager::class.java) }

    private data class RenderConfig(val flags: NotificationMetricFlags, val temperatureUnit: TemperatureUnit, val useBigStyle: Boolean)

    private data class Rendered(val text: NotificationText, val useBigStyle: Boolean)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        cpuReadings = cpuRepository.getCpuStream()
            .stateIn(serviceScope, SharingStarted.Eagerly, CPU())
        createNotificationChannel()

        val started = runCatching { startForeground(NOTIFICATION_ID, buildNotification(placeholder(), useBigStyle = true)) }
        if (started.isFailure) {
            stopSelf()
            return
        }

        isRunning = true
        privilegedAccess.isReady
            .onEach { privilegedReady.value = it }
            .launchIn(serviceScope)
        startRenderPipeline()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        serviceScope.cancel()
        applicationScope.launch {
            // Skipped when a fresh instance already started, so a quick stop/start keeps the flag true.
            if (!isRunning) notificationRepository.setNotificationEnabled(false)
        }
    }

    private fun startRenderPipeline() {
        val flagsFlow = combine(
            combine(
                notificationRepository.isCpuLoadEnabled,
                notificationRepository.isCpuTempEnabled,
                notificationRepository.isGpuTempEnabled,
            ) { load, cpuTemp, gpuTemp -> Triple(load, cpuTemp, gpuTemp) },
            combine(
                notificationRepository.isRamEnabled,
                notificationRepository.isBatteryLevelEnabled,
                notificationRepository.isBatteryTempEnabled,
            ) { ram, batteryLevel, batteryTemp -> Triple(ram, batteryLevel, batteryTemp) },
        ) { cpuFlags, otherFlags ->
            NotificationMetricFlags(
                showCpuLoad = cpuFlags.first,
                showCpuTemp = cpuFlags.second,
                showGpuTemp = cpuFlags.third,
                showRam = otherFlags.first,
                showBatteryLevel = otherFlags.second,
                showBatteryTemp = otherFlags.third,
            )
        }

        val configFlow = flagsFlow
            .combine(settingsRepository.temperatureUnit) { flags, unit -> flags to unit }
            .combine(notificationRepository.isBigStyleEnabled) { (flags, unit), useBigStyle -> RenderConfig(flags, unit, useBigStyle) }

        configFlow
            .flatMapLatest { config ->
                notificationRepository.notificationUpdateInterval.flatMapLatest { interval ->
                    tickFlow(interval.coerceAtLeast(MIN_UPDATE_INTERVAL_MS)).map { config }
                }
            }
            .map { (flags, temperatureUnit, useBigStyle) -> Rendered(render(flags, temperatureUnit), useBigStyle) }
            .distinctUntilChanged()
            .onEach { rendered ->
                notificationManager.notify(NOTIFICATION_ID, buildNotification(rendered.text, rendered.useBigStyle))
            }
            .launchIn(serviceScope)
    }

    private fun tickFlow(intervalMillis: Long) = flow {
        while (true) {
            emit(Unit)
            delay(intervalMillis)
        }
    }

    private suspend fun render(flags: NotificationMetricFlags, temperatureUnit: TemperatureUnit): NotificationText {
        val cpu = cpuReadings.value
        val ram = MemoryUtils.getRamData()
        val battery = BatteryUtils.getBatteryIntent(this)

        val metrics = NotificationMetrics(
            cpuLoad = cpu.load.takeIf { cpu.isLoadAvailable && it >= 0.0 },
            cpuTempCelsius = cpu.temperature.takeIf { it > 0.0 },
            gpuTempCelsius = gpuTempCelsius(),
            ramUsedGb = ram.used.takeIf { ram.total > 0.0 },
            ramTotalGb = ram.total.takeIf { it > 0.0 },
            ramUsedPercentage = ram.usedPercentage.takeIf { ram.total > 0.0 },
            batteryLevel = battery?.let { BatteryUtils.getLevel(it) }?.takeIf { it >= 0 },
            batteryTempCelsius = battery?.let { BatteryUtils.getTemperature(it) }?.toDouble()?.takeIf { it > 0.0 },
        )

        return NotificationMetricsFormatter.format(metrics, flags, temperatureUnit, labels())
    }

    private suspend fun gpuTempCelsius(): Double? {
        GpuUtils.getGpuTemperature().takeIf { it > 0.0 }?.let { return it }
        if (!privilegedReady.value) return null
        return ThermalUtils.getGpuTemperature(privilegedAccess).takeIf { it > 0.0 }
    }

    private fun labels() = NotificationMetricsFormatter.Labels(
        cpuLoad = getString(R.string.notif_fmt_cpu_load),
        cpuTemp = getString(R.string.notif_fmt_cpu_temp),
        gpuTemp = getString(R.string.notif_fmt_gpu_temp),
        ram = getString(R.string.notif_fmt_ram),
        batteryLevel = getString(R.string.notif_fmt_battery_level),
        batteryTemp = getString(R.string.notif_fmt_battery_temp),
        unavailable = getString(R.string.value_na),
        noneSelected = getString(R.string.notif_no_metrics),
        inlineSeparator = getString(R.string.notif_separator),
    )

    private fun placeholder() = NotificationText(
        summary = getString(R.string.notif_text_collecting),
        bigText = getString(R.string.notif_text_collecting),
    )

    private fun buildNotification(text: NotificationText, useBigStyle: Boolean): Notification {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentText(text.summary)
            .setSmallIcon(R.drawable.ic_stat_notifications_active)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(openAppIntent())
            .addAction(R.drawable.ic_launcher_foreground, getString(R.string.notif_action_stop), stopIntent())

        if (useBigStyle) {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(text.bigText))
        }
        return builder.build()
    }

    private fun openAppIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            // CLEAR_TOP would recreate standard-launchMode MainActivity and wipe the back stack.
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(this, REQUEST_CODE_OPEN, intent, PendingIntent.FLAG_IMMUTABLE)
    }

    private fun stopIntent(): PendingIntent {
        val intent = Intent(this, SystemMetricsNotificationService::class.java).apply { action = ACTION_STOP }
        return PendingIntent.getService(this, REQUEST_CODE_STOP, intent, PendingIntent.FLAG_IMMUTABLE)
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_metrics),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            setShowBadge(false)
        }
        notificationManager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "system_metrics_channel"
        private const val NOTIFICATION_ID = 1002
        private const val REQUEST_CODE_OPEN = 2001
        private const val REQUEST_CODE_STOP = 2002
        private const val MIN_UPDATE_INTERVAL_MS = 1000L

        const val ACTION_STOP = "com.rve.systemmonitor.action.STOP_METRICS_NOTIFICATION"

        var isRunning = false
    }
}
