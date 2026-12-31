package com.rve.systemmonitor.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.rve.systemmonitor.R
import com.rve.systemmonitor.service.SystemMetricsNotificationService
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBar
import com.rve.systemmonitor.ui.components.SectionHeader
import com.rve.systemmonitor.ui.components.card.SettingsSliderCard
import com.rve.systemmonitor.ui.components.haptic.hapticClickable
import com.rve.systemmonitor.ui.components.haptic.rememberHapticOnValueChange
import com.rve.systemmonitor.ui.components.topProgressiveBlur
import com.rve.systemmonitor.ui.icons.BatteryAndroidFullRounded
import com.rve.systemmonitor.ui.icons.CheckRounded
import com.rve.systemmonitor.ui.icons.CloseRounded
import com.rve.systemmonitor.ui.icons.DeviceThermostatRounded
import com.rve.systemmonitor.ui.icons.DvrFilled
import com.rve.systemmonitor.ui.icons.ErrorFilled
import com.rve.systemmonitor.ui.icons.MemoryAltFilled
import com.rve.systemmonitor.ui.icons.NotificationsActiveFilled
import com.rve.systemmonitor.ui.icons.SensorsRounded
import com.rve.systemmonitor.ui.icons.TimelineRounded
import com.rve.systemmonitor.ui.icons.ViewInArFilled
import com.rve.systemmonitor.ui.viewmodel.NotificationMonitorViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val DEFAULT_UPDATE_SECONDS = 5f
private const val MIN_UPDATE_SECONDS = 1f
private const val MAX_UPDATE_SECONDS = 15f

@Composable
fun NotificationMonitorScreen(viewModel: NotificationMonitorViewModel = hiltViewModel(), onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val isNotificationEnabled by viewModel.isNotificationEnabled.collectAsStateWithLifecycle()
    val isCpuLoadEnabled by viewModel.isCpuLoadEnabled.collectAsStateWithLifecycle()
    val isCpuTempEnabled by viewModel.isCpuTempEnabled.collectAsStateWithLifecycle()
    val isGpuTempEnabled by viewModel.isGpuTempEnabled.collectAsStateWithLifecycle()
    val isRamEnabled by viewModel.isRamEnabled.collectAsStateWithLifecycle()
    val isBatteryLevelEnabled by viewModel.isBatteryLevelEnabled.collectAsStateWithLifecycle()
    val isBatteryTempEnabled by viewModel.isBatteryTempEnabled.collectAsStateWithLifecycle()
    val isBigStyleEnabled by viewModel.isBigStyleEnabled.collectAsStateWithLifecycle()
    val updateIntervalMillis by viewModel.notificationUpdateInterval.collectAsStateWithLifecycle()

    var hasNotificationPermission by remember { mutableStateOf(context.areNotificationsAllowed()) }
    var isServiceRunning by remember { mutableStateOf(SystemMetricsNotificationService.isRunning) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasNotificationPermission = granted
    }

    fun stopMonitoring() {
        context.stopService(Intent(context, SystemMetricsNotificationService::class.java))
        isServiceRunning = false
        viewModel.setNotificationEnabled(false)
    }

    fun startMonitoring() {
        if (!context.areNotificationsAllowed()) {
            hasNotificationPermission = false
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        hasNotificationPermission = true
        context.startForegroundService(Intent(context, SystemMetricsNotificationService::class.java))
        isServiceRunning = true
        viewModel.setNotificationEnabled(true)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = context.areNotificationsAllowed()
                isServiceRunning = SystemMetricsNotificationService.isRunning

                if (!hasNotificationPermission && (isNotificationEnabled || isServiceRunning)) {
                    stopMonitoring()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val snapAnimationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    val intervalSliderState = rememberSliderState(
        value = (updateIntervalMillis / 1000f).coerceIn(MIN_UPDATE_SECONDS, MAX_UPDATE_SECONDS),
        steps = (MAX_UPDATE_SECONDS - MIN_UPDATE_SECONDS).toInt(),
        trackRange = MIN_UPDATE_SECONDS..MAX_UPDATE_SECONDS,
    )
    var intervalCurrentValue by rememberSaveable(updateIntervalMillis) {
        mutableFloatStateOf((updateIntervalMillis / 1000f).coerceIn(MIN_UPDATE_SECONDS, MAX_UPDATE_SECONDS))
    }
    var intervalAnimateJob: Job? by remember { mutableStateOf(null) }

    LaunchedEffect(updateIntervalMillis) {
        if (!intervalSliderState.isDragging) {
            val seconds = (updateIntervalMillis / 1000f).coerceIn(MIN_UPDATE_SECONDS, MAX_UPDATE_SECONDS)
            intervalSliderState.value = seconds
            intervalCurrentValue = seconds
        }
    }

    intervalSliderState.shouldAutoSnap = false
    val onIntervalValueChange: (Float) -> Unit = rememberHapticOnValueChange { newValue ->
        intervalCurrentValue = newValue
        if (intervalSliderState.isDragging) {
            intervalAnimateJob?.cancel()
            intervalSliderState.value = newValue
        }
    }

    val onIntervalValueChangeFinished: () -> Unit = {
        intervalAnimateJob = coroutineScope.launch {
            animate(
                initialValue = intervalSliderState.value,
                targetValue = intervalCurrentValue,
                animationSpec = snapAnimationSpec,
            ) { value, _ ->
                intervalSliderState.value = value
            }
            viewModel.setNotificationUpdateInterval((intervalCurrentValue * 1000).toLong())
        }
    }

    val metricsAlpha by animateFloatAsState(
        targetValue = if (isServiceRunning) 1f else 0.55f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "Notification Metrics Alpha",
    )

    val backdrop = rememberLayerBackdrop()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ExitUntilCollapsedMediumTopAppBar(
                title = stringResource(R.string.title_notification_monitor),
                onNavigateBack = onNavigateBack,
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .topProgressiveBlur()
                .layerBackdrop(backdrop),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item(key = "notification_master", contentType = "notification_master") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(title = stringResource(R.string.notification_section_monitor))

                    ToggleRow(
                        title = stringResource(R.string.notification_monitor_switch),
                        description = stringResource(
                            if (isServiceRunning) R.string.notification_monitor_running else R.string.notification_monitor_stopped,
                        ),
                        icon = NotificationsActiveFilled,
                        checked = isServiceRunning,
                        onCheckedChange = { requested ->
                            if (requested) startMonitoring() else stopMonitoring()
                        },
                    )
                }
            }

            if (!hasNotificationPermission) {
                item(key = "notification_permission", contentType = "notification_permission") {
                    NotificationPermissionCard(
                        onRequest = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        onOpenSystemSettings = { context.openNotificationSettings() },
                    )
                }
            }

            item(key = "notification_metrics", contentType = "notification_metrics") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SectionHeader(title = stringResource(R.string.notification_section_metrics))

                    ToggleRow(
                        title = stringResource(R.string.notification_cpu_load),
                        description = stringResource(R.string.notification_cpu_load_desc),
                        icon = DvrFilled,
                        checked = isCpuLoadEnabled,
                        onCheckedChange = viewModel::setCpuLoadEnabled,
                        alpha = metricsAlpha,
                    )

                    ToggleRow(
                        title = stringResource(R.string.notification_cpu_temp),
                        description = stringResource(R.string.notification_cpu_temp_desc),
                        icon = DeviceThermostatRounded,
                        checked = isCpuTempEnabled,
                        onCheckedChange = viewModel::setCpuTempEnabled,
                        alpha = metricsAlpha,
                    )

                    ToggleRow(
                        title = stringResource(R.string.notification_gpu_temp),
                        description = stringResource(R.string.notification_gpu_temp_desc),
                        icon = ViewInArFilled,
                        checked = isGpuTempEnabled,
                        onCheckedChange = viewModel::setGpuTempEnabled,
                        alpha = metricsAlpha,
                    )

                    ToggleRow(
                        title = stringResource(R.string.notification_ram),
                        description = stringResource(R.string.notification_ram_desc),
                        icon = MemoryAltFilled,
                        checked = isRamEnabled,
                        onCheckedChange = viewModel::setRamEnabled,
                        alpha = metricsAlpha,
                    )

                    ToggleRow(
                        title = stringResource(R.string.notification_battery_level),
                        description = stringResource(R.string.notification_battery_level_desc),
                        icon = BatteryAndroidFullRounded,
                        checked = isBatteryLevelEnabled,
                        onCheckedChange = viewModel::setBatteryLevelEnabled,
                        alpha = metricsAlpha,
                    )

                    ToggleRow(
                        title = stringResource(R.string.notification_battery_temp),
                        description = stringResource(R.string.notification_battery_temp_desc),
                        icon = DeviceThermostatRounded,
                        checked = isBatteryTempEnabled,
                        onCheckedChange = viewModel::setBatteryTempEnabled,
                        alpha = metricsAlpha,
                    )

                    ToggleRow(
                        title = stringResource(R.string.notification_big_style),
                        description = stringResource(R.string.notification_big_style_desc),
                        icon = SensorsRounded,
                        checked = isBigStyleEnabled,
                        onCheckedChange = viewModel::setBigStyleEnabled,
                        alpha = metricsAlpha,
                    )
                }
            }

            item(key = "notification_interval", contentType = "notification_interval") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeader(title = stringResource(R.string.notification_section_refresh))

                    SettingsSliderCard(
                        title = stringResource(R.string.notification_update_interval),
                        description = stringResource(R.string.notification_update_interval_desc),
                        icon = TimelineRounded,
                        sliderState = intervalSliderState,
                        onValueChange = onIntervalValueChange,
                        onValueChangeFinished = onIntervalValueChangeFinished,
                        currentDisplayValue = intervalCurrentValue,
                        displayValueFormatter = { "${it.toInt()}s" },
                        onReset = { viewModel.setNotificationUpdateInterval((DEFAULT_UPDATE_SECONDS * 1000).toLong()) },
                        isResetVisible = intervalCurrentValue != DEFAULT_UPDATE_SECONDS,
                        valueLabel = stringResource(R.string.notification_interval_label),
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationPermissionCard(onRequest: () -> Unit, onOpenSystemSettings: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .hapticClickable(onClick = onRequest)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ErrorFilled,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onError,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.notification_permission_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    text = stringResource(R.string.notification_permission_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f),
                )
            }
        }

        TextButton(
            onClick = onOpenSystemSettings,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.notification_permission_settings_action),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    description: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .hapticClickable { onCheckedChange(!checked) }
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedIconColor = MaterialTheme.colorScheme.primary,
                ),
                thumbContent = {
                    Crossfade(
                        targetState = checked,
                        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                        label = "Notification Toggle Icon",
                    ) { isChecked ->
                        Icon(
                            imageVector = if (isChecked) CheckRounded else CloseRounded,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize),
                        )
                    }
                },
            )
        }
    }
}

private fun Context.areNotificationsAllowed(): Boolean = NotificationManagerCompat.from(this).areNotificationsEnabled()

private fun Context.openNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { startActivity(intent) }
}
