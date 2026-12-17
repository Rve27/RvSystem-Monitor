package com.rve.systemmonitor.ui.screens

import androidx.compose.animation.core.animate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.rve.systemmonitor.R
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBar
import com.rve.systemmonitor.ui.components.SectionHeader
import com.rve.systemmonitor.ui.components.card.SettingsSliderCard
import com.rve.systemmonitor.ui.components.haptic.rememberHapticOnValueChange
import com.rve.systemmonitor.ui.components.topProgressiveBlur
import com.rve.systemmonitor.ui.icons.BatteryAndroidFullRounded
import com.rve.systemmonitor.ui.icons.MemoryAltFilled
import com.rve.systemmonitor.ui.icons.MemoryFilled
import com.rve.systemmonitor.ui.icons.TimelineRounded
import com.rve.systemmonitor.ui.icons.ViewInArFilled
import com.rve.systemmonitor.ui.icons.WifiRounded
import com.rve.systemmonitor.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun MonitoringSettingsScreen(viewModel: SettingsViewModel = hiltViewModel(), onNavigateBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val cpuDelayMillis by viewModel.cpuRefreshDelay.collectAsStateWithLifecycle()
    val memoryDelayMillis by viewModel.memoryRefreshDelay.collectAsStateWithLifecycle()
    val gpuDelayMillis by viewModel.gpuRefreshDelay.collectAsStateWithLifecycle()
    val batteryDelayMillis by viewModel.batteryRefreshDelay.collectAsStateWithLifecycle()
    val networkDelayMillis by viewModel.networkRefreshDelay.collectAsStateWithLifecycle()
    val batteryGraphHistorySeconds by viewModel.batteryGraphHistorySeconds.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()
    val snapAnimationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    val cpuSliderState = rememberSliderState(
        value = (cpuDelayMillis / 1000).toFloat(),
        steps = 3,
        trackRange = 1f..5f,
    )
    var cpuCurrentValue by rememberSaveable(cpuDelayMillis) { mutableFloatStateOf((cpuDelayMillis / 1000).toFloat()) }
    var cpuAnimateJob: Job? by remember { mutableStateOf(null) }

    val memorySliderState = rememberSliderState(
        value = (memoryDelayMillis / 1000).toFloat(),
        steps = 3,
        trackRange = 1f..5f,
    )
    var memoryCurrentValue by rememberSaveable(memoryDelayMillis) { mutableFloatStateOf((memoryDelayMillis / 1000).toFloat()) }
    var memoryAnimateJob: Job? by remember { mutableStateOf(null) }

    val gpuSliderState = rememberSliderState(
        value = (gpuDelayMillis / 1000).toFloat(),
        steps = 3,
        trackRange = 1f..5f,
    )
    var gpuCurrentValue by rememberSaveable(gpuDelayMillis) { mutableFloatStateOf((gpuDelayMillis / 1000).toFloat()) }
    var gpuAnimateJob: Job? by remember { mutableStateOf(null) }

    val batterySliderState = rememberSliderState(
        value = (batteryDelayMillis / 1000).toFloat(),
        steps = 3,
        trackRange = 1f..5f,
    )
    var batteryCurrentValue by rememberSaveable(batteryDelayMillis) { mutableFloatStateOf((batteryDelayMillis / 1000).toFloat()) }
    var batteryAnimateJob: Job? by remember { mutableStateOf(null) }

    val networkSliderState = rememberSliderState(
        value = (networkDelayMillis / 1000).toFloat(),
        steps = 3,
        trackRange = 1f..5f,
    )
    var networkCurrentValue by rememberSaveable(networkDelayMillis) { mutableFloatStateOf((networkDelayMillis / 1000).toFloat()) }
    var networkAnimateJob: Job? by remember { mutableStateOf(null) }

    val historySliderState = rememberSliderState(
        value = batteryGraphHistorySeconds.toFloat().coerceIn(30f, 300f),
        steps = 8,
        trackRange = 30f..300f,
    )
    var historyCurrentValue by rememberSaveable(batteryGraphHistorySeconds) {
        mutableFloatStateOf(batteryGraphHistorySeconds.toFloat().coerceIn(30f, 300f))
    }
    var historyAnimateJob: Job? by remember { mutableStateOf(null) }

    LaunchedEffect(cpuDelayMillis) {
        if (!cpuSliderState.isDragging) {
            cpuSliderState.value = (cpuDelayMillis / 1000).toFloat()
            cpuCurrentValue = (cpuDelayMillis / 1000).toFloat()
        }
    }

    LaunchedEffect(memoryDelayMillis) {
        if (!memorySliderState.isDragging) {
            memorySliderState.value = (memoryDelayMillis / 1000).toFloat()
            memoryCurrentValue = (memoryDelayMillis / 1000).toFloat()
        }
    }

    LaunchedEffect(gpuDelayMillis) {
        if (!gpuSliderState.isDragging) {
            gpuSliderState.value = (gpuDelayMillis / 1000).toFloat()
            gpuCurrentValue = (gpuDelayMillis / 1000).toFloat()
        }
    }

    LaunchedEffect(batteryDelayMillis) {
        if (!batterySliderState.isDragging) {
            batterySliderState.value = (batteryDelayMillis / 1000).toFloat()
            batteryCurrentValue = (batteryDelayMillis / 1000).toFloat()
        }
    }

    LaunchedEffect(networkDelayMillis) {
        if (!networkSliderState.isDragging) {
            networkSliderState.value = (networkDelayMillis / 1000).toFloat()
            networkCurrentValue = (networkDelayMillis / 1000).toFloat()
        }
    }

    LaunchedEffect(batteryGraphHistorySeconds) {
        if (!historySliderState.isDragging) {
            val coercedValue = batteryGraphHistorySeconds.toFloat().coerceIn(30f, 300f)
            historySliderState.value = coercedValue
            historyCurrentValue = coercedValue
        }
    }

    cpuSliderState.shouldAutoSnap = false
    val onCpuValueChange: (Float) -> Unit = rememberHapticOnValueChange { newValue ->
        cpuCurrentValue = newValue
        if (cpuSliderState.isDragging) {
            cpuAnimateJob?.cancel()
            cpuSliderState.value = newValue
        }
    }

    val onCpuValueChangeFinished: () -> Unit = {
        cpuAnimateJob = coroutineScope.launch {
            animate(
                initialValue = cpuSliderState.value,
                targetValue = cpuCurrentValue,
                animationSpec = snapAnimationSpec,
            ) { value, _ ->
                cpuSliderState.value = value
            }
            viewModel.setCpuRefreshDelay(cpuCurrentValue.toLong() * 1000)
        }
    }

    memorySliderState.shouldAutoSnap = false
    val onMemoryValueChange: (Float) -> Unit = rememberHapticOnValueChange { newValue ->
        memoryCurrentValue = newValue
        if (memorySliderState.isDragging) {
            memoryAnimateJob?.cancel()
            memorySliderState.value = newValue
        }
    }

    val onMemoryValueChangeFinished: () -> Unit = {
        memoryAnimateJob = coroutineScope.launch {
            animate(
                initialValue = memorySliderState.value,
                targetValue = memoryCurrentValue,
                animationSpec = snapAnimationSpec,
            ) { value, _ ->
                memorySliderState.value = value
            }
            viewModel.setMemoryRefreshDelay(memoryCurrentValue.toLong() * 1000)
        }
    }

    gpuSliderState.shouldAutoSnap = false
    val onGpuValueChange: (Float) -> Unit = rememberHapticOnValueChange { newValue ->
        gpuCurrentValue = newValue
        if (gpuSliderState.isDragging) {
            gpuAnimateJob?.cancel()
            gpuSliderState.value = newValue
        }
    }

    val onGpuValueChangeFinished: () -> Unit = {
        gpuAnimateJob = coroutineScope.launch {
            animate(
                initialValue = gpuSliderState.value,
                targetValue = gpuCurrentValue,
                animationSpec = snapAnimationSpec,
            ) { value, _ ->
                gpuSliderState.value = value
            }
            viewModel.setGpuRefreshDelay(gpuCurrentValue.toLong() * 1000)
        }
    }

    batterySliderState.shouldAutoSnap = false
    val onBatteryValueChange: (Float) -> Unit = rememberHapticOnValueChange { newValue ->
        batteryCurrentValue = newValue
        if (batterySliderState.isDragging) {
            batteryAnimateJob?.cancel()
            batterySliderState.value = newValue
        }
    }

    val onBatteryValueChangeFinished: () -> Unit = {
        batteryAnimateJob = coroutineScope.launch {
            animate(
                initialValue = batterySliderState.value,
                targetValue = batteryCurrentValue,
                animationSpec = snapAnimationSpec,
            ) { value, _ ->
                batterySliderState.value = value
            }
            viewModel.setBatteryRefreshDelay(batteryCurrentValue.toLong() * 1000)
        }
    }

    networkSliderState.shouldAutoSnap = false
    val onNetworkValueChange: (Float) -> Unit = rememberHapticOnValueChange { newValue ->
        networkCurrentValue = newValue
        if (networkSliderState.isDragging) {
            networkAnimateJob?.cancel()
            networkSliderState.value = newValue
        }
    }

    val onNetworkValueChangeFinished: () -> Unit = {
        networkAnimateJob = coroutineScope.launch {
            animate(
                initialValue = networkSliderState.value,
                targetValue = networkCurrentValue,
                animationSpec = snapAnimationSpec,
            ) { value, _ ->
                networkSliderState.value = value
            }
            viewModel.setNetworkRefreshDelay(networkCurrentValue.toLong() * 1000)
        }
    }

    historySliderState.shouldAutoSnap = false
    val onHistoryValueChange: (Float) -> Unit = rememberHapticOnValueChange { newValue ->
        historyCurrentValue = newValue
        if (historySliderState.isDragging) {
            historyAnimateJob?.cancel()
            historySliderState.value = newValue
        }
    }

    val onHistoryValueChangeFinished: () -> Unit = {
        historyAnimateJob = coroutineScope.launch {
            animate(
                initialValue = historySliderState.value,
                targetValue = historyCurrentValue,
                animationSpec = snapAnimationSpec,
            ) { value, _ ->
                historySliderState.value = value
            }
            viewModel.setBatteryGraphHistorySeconds(historyCurrentValue.toInt())
        }
    }

    val backdrop = rememberLayerBackdrop()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ExitUntilCollapsedMediumTopAppBar(
                title = stringResource(R.string.title_monitoring),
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
            item(key = "monitoring_intervals", contentType = "settings_section") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SectionHeader(title = stringResource(R.string.monitoring_refresh_intervals))

                    SettingsSliderCard(
                        title = stringResource(R.string.monitoring_cpu_interval),
                        description = stringResource(R.string.monitoring_cpu_interval_desc),
                        icon = MemoryFilled,
                        sliderState = cpuSliderState,
                        onValueChange = onCpuValueChange,
                        onValueChangeFinished = onCpuValueChangeFinished,
                        currentDisplayValue = cpuCurrentValue,
                        displayValueFormatter = { "${it.toInt()}s" },
                        onReset = { viewModel.setCpuRefreshDelay(3000L) },
                        isResetVisible = cpuCurrentValue != 3.0f,
                    )

                    SettingsSliderCard(
                        title = stringResource(R.string.monitoring_gpu_interval),
                        description = stringResource(R.string.monitoring_gpu_interval_desc),
                        icon = ViewInArFilled,
                        sliderState = gpuSliderState,
                        onValueChange = onGpuValueChange,
                        onValueChangeFinished = onGpuValueChangeFinished,
                        currentDisplayValue = gpuCurrentValue,
                        displayValueFormatter = { "${it.toInt()}s" },
                        onReset = { viewModel.setGpuRefreshDelay(3000L) },
                        isResetVisible = gpuCurrentValue != 3.0f,
                    )

                    SettingsSliderCard(
                        title = stringResource(R.string.monitoring_memory_interval),
                        description = stringResource(R.string.monitoring_memory_interval_desc),
                        icon = MemoryAltFilled,
                        sliderState = memorySliderState,
                        onValueChange = onMemoryValueChange,
                        onValueChangeFinished = onMemoryValueChangeFinished,
                        currentDisplayValue = memoryCurrentValue,
                        displayValueFormatter = { "${it.toInt()}s" },
                        onReset = { viewModel.setMemoryRefreshDelay(3000L) },
                        isResetVisible = memoryCurrentValue != 3.0f,
                    )

                    SettingsSliderCard(
                        title = stringResource(R.string.monitoring_battery_interval),
                        description = stringResource(R.string.monitoring_battery_interval_desc),
                        icon = BatteryAndroidFullRounded,
                        sliderState = batterySliderState,
                        onValueChange = onBatteryValueChange,
                        onValueChangeFinished = onBatteryValueChangeFinished,
                        currentDisplayValue = batteryCurrentValue,
                        displayValueFormatter = { "${it.toInt()}s" },
                        onReset = { viewModel.setBatteryRefreshDelay(1000L) },
                        isResetVisible = batteryCurrentValue != 1.0f,
                    )

                    SettingsSliderCard(
                        title = stringResource(R.string.monitoring_network_interval),
                        description = stringResource(R.string.monitoring_network_interval_desc),
                        icon = WifiRounded,
                        sliderState = networkSliderState,
                        onValueChange = onNetworkValueChange,
                        onValueChangeFinished = onNetworkValueChangeFinished,
                        currentDisplayValue = networkCurrentValue,
                        displayValueFormatter = { "${it.toInt()}s" },
                        onReset = { viewModel.setNetworkRefreshDelay(3000L) },
                        isResetVisible = networkCurrentValue != 3.0f,
                    )

                    SettingsSliderCard(
                        title = stringResource(R.string.monitoring_battery_graph_history),
                        description = stringResource(R.string.monitoring_battery_graph_desc),
                        icon = TimelineRounded,
                        sliderState = historySliderState,
                        onValueChange = onHistoryValueChange,
                        onValueChangeFinished = onHistoryValueChangeFinished,
                        currentDisplayValue = historyCurrentValue,
                        displayValueFormatter = { value ->
                            if (value >= 60) {
                                val minutes = value.toInt() / 60
                                val seconds = value.toInt() % 60
                                if (seconds == 0) "${minutes}m" else "${minutes}m ${seconds}s"
                            } else {
                                "${value.toInt()}s"
                            }
                        },
                        onReset = { viewModel.setBatteryGraphHistorySeconds(60) },
                        isResetVisible = historyCurrentValue != 60.0f,
                        valueLabel = stringResource(R.string.monitoring_history_duration),
                    )
                }
            }
        }
    }
}
