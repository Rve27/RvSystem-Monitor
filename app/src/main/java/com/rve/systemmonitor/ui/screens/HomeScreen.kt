package com.rve.systemmonitor.ui.screens

import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.rve.systemmonitor.R
import com.rve.systemmonitor.domain.model.NetworkData
import com.rve.systemmonitor.ui.components.card.InfoCardData
import com.rve.systemmonitor.ui.components.card.InfoOverviewCard
import com.rve.systemmonitor.ui.components.dialog.HelpBottomSheetContent
import com.rve.systemmonitor.ui.components.layout.ScreenLazyColumn
import com.rve.systemmonitor.ui.icons.AndroidRounded
import com.rve.systemmonitor.ui.icons.MemoryFilled
import com.rve.systemmonitor.ui.icons.Mobile3Filled
import com.rve.systemmonitor.ui.icons.MobileFilled
import com.rve.systemmonitor.ui.icons.SensorsRounded
import com.rve.systemmonitor.ui.icons.ViewInArFilled
import com.rve.systemmonitor.ui.icons.WifiRounded
import com.rve.systemmonitor.ui.utils.formatBytes
import com.rve.systemmonitor.ui.utils.formatRate
import com.rve.systemmonitor.ui.utils.rememberLifecycleAwareState
import com.rve.systemmonitor.ui.viewmodel.HomeUiState
import com.rve.systemmonitor.ui.viewmodel.HomeViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

@Composable
fun HomeScreen(
    isActive: Boolean,
    onNavigateToCPU: () -> Unit,
    onNavigateToGPU: () -> Unit,
    onNavigateToNetwork: () -> Unit,
    onNavigateToSensors: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by rememberLifecycleAwareState(isActive, viewModel.uiState)
    val networkData by rememberLifecycleAwareState(isActive, viewModel.networkData)
    HomeScreenContent(
        uiState = uiState,
        networkData = networkData,
        onNavigateToCPU = onNavigateToCPU,
        onNavigateToGPU = onNavigateToGPU,
        onNavigateToNetwork = onNavigateToNetwork,
        onNavigateToSensors = onNavigateToSensors,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreenContent(
    uiState: HomeUiState,
    networkData: NetworkData,
    onNavigateToCPU: () -> Unit,
    onNavigateToGPU: () -> Unit,
    onNavigateToNetwork: () -> Unit,
    onNavigateToSensors: () -> Unit,
) {
    var showHelpSheet by remember { mutableStateOf(false) }
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val context = LocalContext.current

    if (showHelpSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHelpSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            HomeHelpContent()
        }
    }

    val hardwareCards = remember(
        context,
        uiState.device,
        uiState.os,
        uiState.display,
        uiState.cpu,
        uiState.gpu,
        onNavigateToCPU,
        onNavigateToGPU,
    ) {
        listOf(
            InfoCardData(
                title = context.getString(R.string.home_title_device),
                headline = if (uiState.device.marketName != "unknown") {
                    "${uiState.device.marketName} (${uiState.device.model})"
                } else {
                    uiState.device.model
                },
                subhead = context.getString(R.string.label_by, uiState.device.brand),
                icon = MobileFilled,
                badges = listOf(uiState.device.device).toImmutableList(),
                onHelpClick = { showHelpSheet = true },
            ),
            InfoCardData(
                title = context.getString(R.string.home_title_os),
                headline = "${context.getString(R.string.home_os_name_version, uiState.os.name, uiState.os.version)} " +
                    "(${context.getString(uiState.os.dessertNameRes)})",
                subhead = uiState.os.hyperOSVersion?.let { "HyperOS $it" } ?: "",
                icon = AndroidRounded,
                backgroundIconOffset = 45.dp,
                badges = listOf(
                    context.getString(R.string.home_badge_api, uiState.os.sdk),
                    context.getString(R.string.home_badge_patch, uiState.os.securityPatch),
                ).toImmutableList(),
            ),
            InfoCardData(
                title = context.getString(R.string.home_title_display),
                headline = uiState.display.resolution,
                subhead = run {
                    val displaySupported = uiState.display.supportedRefreshRates.joinToString(", ") { "${it}Hz" }
                    val displaySubhead = context.getString(R.string.home_screen_size, uiState.display.screenSizeInches)
                    if (displaySupported.isNotEmpty()) "$displaySubhead\n$displaySupported" else displaySubhead
                },
                icon = Mobile3Filled,
                backgroundIconOffset = 20.dp,
                badges = buildList {
                    add(context.getString(R.string.home_badge_density, uiState.display.densityDpi))
                    if (uiState.display.isHdrSupported) {
                        add(context.getString(R.string.home_badge_hdr))
                        addAll(uiState.display.hdrTypes)
                    }
                }.toImmutableList(),
                secondaryBadgeIndices = listOf(0).toImmutableList(),
            ),
            InfoCardData(
                title = context.getString(R.string.home_title_processor),
                headline = uiState.cpu.model,
                subhead = context.getString(R.string.label_by, uiState.cpu.manufacturer),
                icon = MemoryFilled,
                badges = listOf(context.getString(R.string.home_cores_count, uiState.cpu.cores)).toImmutableList(),
                onClick = onNavigateToCPU,
            ),
            InfoCardData(
                title = context.getString(R.string.home_title_graphics),
                headline = uiState.gpu.renderer,
                subhead = context.getString(R.string.label_by, uiState.gpu.vendor),
                icon = ViewInArFilled,
                badges = listOf(
                    context.getString(R.string.home_badge_opengl_es, uiState.gpu.glesVersion),
                    context.getString(R.string.home_badge_vulkan, uiState.gpu.vulkanVersion),
                ).toImmutableList(),
                onClick = onNavigateToGPU,
            ),
        ).toImmutableList()
    }

    val networkCard = remember(context, networkData, onNavigateToNetwork) {
        InfoCardData(
            title = context.getString(R.string.home_title_network),
            headline = "↓ ${formatRate(networkData.total.rxRateBps)}   ↑ ${formatRate(networkData.total.txRateBps)}",
            subhead = buildString {
                append(context.getString(R.string.network_total_received))
                append(": ")
                appendLine(formatBytes(networkData.total.rxBytes))
                append(context.getString(R.string.network_total_sent))
                append(": ")
                append(formatBytes(networkData.total.txBytes))
            },
            icon = WifiRounded,
            onClick = onNavigateToNetwork,
        )
    }

    val sensorsCard = remember(context, uiState.sensorCount, onNavigateToSensors) {
        InfoCardData(
            title = context.getString(R.string.home_title_sensors),
            headline = context.getString(R.string.home_sensors_count, uiState.sensorCount),
            subhead = context.getString(R.string.home_sensors_subhead),
            icon = SensorsRounded,
            onClick = onNavigateToSensors,
        )
    }

    ScreenLazyColumn {
        items(
            items = hardwareCards,
            key = { it.title },
            contentType = { "info_card" },
        ) { cardData ->
            InfoOverviewCard(data = cardData)
        }
        item(key = networkCard.title, contentType = "info_card") {
            InfoOverviewCard(data = networkCard)
        }
        item(key = sensorsCard.title, contentType = "info_card") {
            InfoOverviewCard(data = sensorsCard)
        }
    }
}

@Composable
private fun HomeHelpContent() {
    val helpItems = persistentListOf(
        stringResource(R.string.home_help_device_os_title) to stringResource(R.string.home_help_device_os_desc),
        stringResource(R.string.home_help_display_title) to stringResource(R.string.home_help_display_desc),
        stringResource(R.string.home_help_processor_title) to stringResource(R.string.home_help_processor_desc),
        stringResource(R.string.home_help_graphics_title) to stringResource(R.string.home_help_graphics_desc),
        stringResource(R.string.home_help_network_title) to stringResource(R.string.home_help_network_desc),
    )

    HelpBottomSheetContent(helpItems = helpItems)
}
