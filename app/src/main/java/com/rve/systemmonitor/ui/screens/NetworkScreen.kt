package com.rve.systemmonitor.ui.screens

import android.net.wifi.ScanResult
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.rve.systemmonitor.R
import com.rve.systemmonitor.domain.model.InternetProviderState
import com.rve.systemmonitor.domain.model.NetworkInterface
import com.rve.systemmonitor.domain.model.SpeedTestFailureReason
import com.rve.systemmonitor.domain.model.SpeedTestPhase
import com.rve.systemmonitor.domain.model.SpeedTestResult
import com.rve.systemmonitor.domain.model.SpeedTestState
import com.rve.systemmonitor.domain.model.WifiSpecs
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBar
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBarTopPadding
import com.rve.systemmonitor.ui.components.LiquidButton
import com.rve.systemmonitor.ui.components.card.OverviewCard
import com.rve.systemmonitor.ui.components.dialog.InfoDialog
import com.rve.systemmonitor.ui.components.layout.ScreenLazyColumn
import com.rve.systemmonitor.ui.components.topProgressiveBlur
import com.rve.systemmonitor.ui.icons.ErrorFilled
import com.rve.systemmonitor.ui.icons.InfoFilled
import com.rve.systemmonitor.ui.icons.NetworkCheckRounded
import com.rve.systemmonitor.ui.icons.Public
import com.rve.systemmonitor.ui.icons.WifiRounded
import com.rve.systemmonitor.ui.utils.formatBytes
import com.rve.systemmonitor.ui.utils.formatMBps
import com.rve.systemmonitor.ui.utils.formatMbps
import com.rve.systemmonitor.ui.utils.formatRate
import com.rve.systemmonitor.ui.viewmodel.NetworkUiState
import com.rve.systemmonitor.ui.viewmodel.NetworkViewModel
import com.rve.systemmonitor.ui.viewmodel.SpeedTestViewModel
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln1p
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun NetworkScreen(onNavigateBack: () -> Unit, viewModel: NetworkViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val backdrop = rememberLayerBackdrop()

    Scaffold(
        topBar = {
            ExitUntilCollapsedMediumTopAppBar(
                title = stringResource(R.string.title_network_info),
                onNavigateBack = onNavigateBack,
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        val liquidBackdrop = rememberLayerBackdrop()
        Box(modifier = Modifier.fillMaxSize()) {
            // Only the background is recorded: the liquid buttons must not be
            // inside the layer they sample, or hwui crashes on the
            // self-referencing render node.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .layerBackdrop(liquidBackdrop),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop),
            ) {
                NetworkScreenContent(
                    uiState = uiState,
                    backdrop = liquidBackdrop,
                    contentPadding = PaddingValues(
                        top = ExitUntilCollapsedMediumTopAppBarTopPadding() + 16.dp,
                        bottom = innerPadding.calculateBottomPadding() + 16.dp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun NetworkScreenContent(uiState: NetworkUiState, backdrop: Backdrop, contentPadding: PaddingValues) {
    var selectedInterface by remember { mutableStateOf<NetworkInterface?>(null) }

    selectedInterface?.let { iface ->
        val description = buildString {
            appendLine("${stringResource(R.string.network_label_data_received)}: ${formatBytes(iface.rxBytes)}")
            appendLine("${stringResource(R.string.network_label_data_sent)}: ${formatBytes(iface.txBytes)}")
            appendLine("${stringResource(R.string.network_label_packets_received)}: ${iface.rxPackets}")
            appendLine("${stringResource(R.string.network_label_packets_sent)}: ${iface.txPackets}")
            appendLine("${stringResource(R.string.network_label_errors_received)}: ${iface.rxErrors}")
            appendLine("${stringResource(R.string.network_label_errors_sent)}: ${iface.txErrors}")
            appendLine("${stringResource(R.string.network_label_dropped_received)}: ${iface.rxDrops}")
            append(stringResource(R.string.network_label_dropped_sent) + ": ${iface.txDrops}")
        }

        InfoDialog(
            title = iface.name,
            description = description,
            onDismiss = { selectedInterface = null },
        )
    }

    val interfaces = uiState.networkData.interfaces
    val totalTraffic = interfaces.sumOf { it.rxBytes + it.txBytes }.coerceAtLeast(1L)

    ScreenLazyColumn(modifier = Modifier.topProgressiveBlur(), contentPadding = contentPadding) {
        item(key = "network_top", contentType = "network_top") {
            NetworkTopSection(uiState = uiState)
        }

        item(key = "speed_test", contentType = "speed_test") {
            SpeedTestCard(backdrop = backdrop)
        }

        item(key = "interfaces_header", contentType = "section_header") {
            Text(
                text = stringResource(R.string.network_section_interfaces),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        if (interfaces.isEmpty()) {
            item(key = "interfaces_empty", contentType = "empty_state") {
                InterfacesEmptyState()
            }
        } else {
            items(
                items = interfaces,
                key = { it.name },
                contentType = { "network_interface" },
            ) { iface ->
                InterfaceCard(
                    interfaceStats = iface,
                    trafficShare = (iface.rxBytes + iface.txBytes).toFloat() / totalTraffic,
                    onClick = { selectedInterface = iface },
                )
            }
        }
    }
}

@Composable
internal fun NetworkTopSection(uiState: NetworkUiState) {
    val wifiSpecs = uiState.wifiSpecs

    Column {
        CapturedAnimatedVisibility(
            visible = wifiSpecs != null,
            enter = expandVertically(
                animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
                expandFrom = Alignment.Top,
            ) + fadeIn(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec()),
            exit = shrinkVertically(
                animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(animationSpec = MaterialTheme.motionScheme.slowEffectsSpec()),
        ) {
            wifiSpecs?.let { specs ->
                Column {
                    WifiSpecsCard(specs = specs)
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
        NetworkOverviewCard(
            total = uiState.networkData.total,
            internetProvider = uiState.internetProvider,
        )
    }
}

@Composable
private fun WifiSpecsCard(specs: WifiSpecs) {
    OverviewCard(
        icon = WifiRounded,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = WifiRounded,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(R.string.network_iface_wifi),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpeedStatBox(
                    label = stringResource(R.string.wifi_specs_link_speed),
                    value = specs.linkSpeedMbps?.let { "$it Mbps" } ?: "—",
                    modifier = Modifier.weight(1f),
                )
                SpeedStatBox(
                    label = stringResource(R.string.wifi_specs_frequency),
                    value = specs.frequencyMHz?.let { wifiBandLabel(it) } ?: "—",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpeedStatBox(
                    label = stringResource(R.string.wifi_specs_signal),
                    value = specs.rssiDbm?.let { "$it dBm" } ?: "—",
                    modifier = Modifier.weight(1f),
                )
                SpeedStatBox(
                    label = stringResource(R.string.wifi_specs_standard),
                    value = specs.standard?.let { wifiStandardLabel(it) } ?: "—",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun wifiBandLabel(frequencyMHz: Int): String = when {
    frequencyMHz < 3_000 -> "2.4 GHz"
    frequencyMHz < 6_000 -> "5 GHz"
    else -> "6 GHz"
}

private fun wifiStandardLabel(standard: Int): String = when (standard) {
    ScanResult.WIFI_STANDARD_11BE -> "Wi-Fi 7"
    ScanResult.WIFI_STANDARD_11AX -> "Wi-Fi 6"
    ScanResult.WIFI_STANDARD_11AC -> "Wi-Fi 5"
    ScanResult.WIFI_STANDARD_11N -> "Wi-Fi 4"
    ScanResult.WIFI_STANDARD_11AD -> "WiGig"
    else -> "802.11"
}

@Composable
private fun NetworkOverviewCard(total: NetworkInterface, internetProvider: InternetProviderState) {
    val downloadRate = remember(total.rxRateBps) { formatRate(total.rxRateBps) }
    val uploadRate = remember(total.txRateBps) { formatRate(total.txRateBps) }
    val totalReceived = remember(total.rxBytes) { formatBytes(total.rxBytes) }
    val totalSent = remember(total.txBytes) { formatBytes(total.txBytes) }

    OverviewCard(
        icon = Public,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = stringResource(R.string.network_overview_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            InternetProviderRow(provider = internetProvider)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                RateColumn(
                    label = stringResource(R.string.network_download),
                    value = downloadRate,
                    modifier = Modifier.weight(1f),
                )
                RateColumn(
                    label = stringResource(R.string.network_upload),
                    value = uploadRate,
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.4f),
                thickness = 1.dp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TotalColumn(
                    label = stringResource(R.string.network_total_received),
                    value = totalReceived,
                    modifier = Modifier.weight(1f),
                )
                TotalColumn(
                    label = stringResource(R.string.network_total_sent),
                    value = totalSent,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun InternetProviderRow(provider: InternetProviderState) {
    val providerValue = when (provider) {
        InternetProviderState.Loading -> stringResource(R.string.network_provider_loading)
        InternetProviderState.Unavailable -> stringResource(R.string.network_provider_unavailable)
        is InternetProviderState.Available -> provider.name ?: stringResource(R.string.network_provider_unavailable)
    }
    val ipValue = when (provider) {
        InternetProviderState.Loading -> stringResource(R.string.network_lookup_loading)
        InternetProviderState.Unavailable -> stringResource(R.string.network_provider_unavailable)
        is InternetProviderState.Available -> provider.ipAddress ?: stringResource(R.string.network_provider_unavailable)
    }
    val locationValue = when (provider) {
        InternetProviderState.Loading -> stringResource(R.string.network_lookup_loading)
        InternetProviderState.Unavailable -> stringResource(R.string.network_provider_unavailable)
        is InternetProviderState.Available -> provider.location ?: stringResource(R.string.network_provider_unavailable)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProviderDetail(
            label = stringResource(R.string.network_provider_title),
            value = providerValue,
        )
        ProviderDetail(
            label = stringResource(R.string.network_provider_ip_label),
            value = ipValue,
        )
        ProviderDetail(
            label = stringResource(R.string.network_provider_location_label),
            value = locationValue,
        )
        if (provider is InternetProviderState.Available && provider.viaVpn) {
            Text(
                text = stringResource(R.string.network_provider_vpn_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProviderDetail(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RateColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
            .padding(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TotalColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
            .padding(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun InterfaceCard(interfaceStats: NetworkInterface, trafficShare: Float, onClick: () -> Unit) {
    val downloadRate = remember(interfaceStats.rxRateBps) { formatRate(interfaceStats.rxRateBps) }
    val uploadRate = remember(interfaceStats.txRateBps) { formatRate(interfaceStats.txRateBps) }
    val totalTraffic = remember(interfaceStats.rxBytes, interfaceStats.txBytes) {
        formatBytes(interfaceStats.rxBytes + interfaceStats.txBytes)
    }
    val sharePercent = (trafficShare * 100).roundToInt()
    val stateLabel = if (interfaceStats.isUp) {
        stringResource(R.string.network_state_up)
    } else {
        stringResource(R.string.network_state_down)
    }
    val stateContainerColor = if (interfaceStats.isUp) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val stateContentColor = if (interfaceStats.isUp) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = interfaceStats.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = totalTraffic,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = stateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = stateContentColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(stateContainerColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RateChip(
                    direction = "↓",
                    value = downloadRate,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                RateChip(
                    direction = "↑",
                    value = uploadRate,
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TrafficShareBar(
                    share = trafficShare,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "$sharePercent%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RateChip(direction: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = direction,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TrafficShareBar(share: Float, modifier: Modifier = Modifier) {
    val animatedShareState = animateFloatAsState(
        targetValue = share.coerceIn(0f, 1f),
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "TrafficShareBar",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val fillColor = MaterialTheme.colorScheme.primary
    Spacer(
        modifier = modifier
            .height(4.dp)
            .clip(CircleShape)
            .drawBehind {
                drawRect(trackColor)
                val fillWidth = size.width * animatedShareState.value
                if (fillWidth > 0f) {
                    val cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(
                        color = fillColor,
                        size = Size(fillWidth, size.height),
                        cornerRadius = cornerRadius,
                    )
                }
            },
    )
}

@Composable
private fun SpeedTestCard(backdrop: Backdrop, viewModel: SpeedTestViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = NetworkCheckRounded,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(R.string.network_speed_test_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            var lastRunning by remember { mutableStateOf<SpeedTestState.Running?>(null) }
            var lastCompleted by remember { mutableStateOf<SpeedTestResult?>(null) }
            var lastFailed by remember { mutableStateOf<SpeedTestState.Failed?>(null) }
            val currentState = state
            when (currentState) {
                is SpeedTestState.Running -> lastRunning = currentState
                is SpeedTestState.Completed -> lastCompleted = currentState.result
                is SpeedTestState.Failed -> lastFailed = currentState
                is SpeedTestState.Idle -> Unit
            }
            AnimatedContent(
                targetState = when (currentState) {
                    SpeedTestState.Idle -> 0
                    is SpeedTestState.Running -> 1
                    is SpeedTestState.Completed -> 2
                    is SpeedTestState.Failed -> 3
                },
                transitionSpec = {
                    (
                        fadeIn(tween(220)) +
                            slideInVertically(tween(260)) { it / 20 }
                        ).togetherWith(
                        fadeOut(tween(140)),
                    ).using(SizeTransform(clip = true))
                },
                label = "SpeedTestState",
            ) { key ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (key) {
                        0 -> SpeedTestIdleContent(onStart = viewModel::startTest, backdrop = backdrop)

                        1 -> lastRunning?.let { current ->
                            SpeedTestRunningContent(current = current, onCancel = viewModel::cancelTest, backdrop = backdrop)
                        }

                        2 -> lastCompleted?.let { result ->
                            SpeedTestCompletedContent(result = result, onRetry = viewModel::startTest, backdrop = backdrop)
                        }

                        else -> lastFailed?.let { failed ->
                            SpeedTestFailedContent(failed = failed, onRetry = viewModel::startTest, backdrop = backdrop)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedTestIdleContent(onStart: () -> Unit, backdrop: Backdrop) {
    Text(
        text = stringResource(R.string.network_speed_test_desc),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    SpeedTestButton(
        text = stringResource(R.string.network_speed_start),
        onClick = onStart,
        backdrop = backdrop,
    )
}

@Composable
private fun SpeedTestRunningContent(current: SpeedTestState.Running, onCancel: () -> Unit, backdrop: Backdrop) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SpeedTestPhase.entries.forEach { phase ->
            PhaseChip(
                label = stringResource(phase.labelRes()),
                active = phase == current.phase,
                done = phase.ordinal < current.phase.ordinal,
                modifier = Modifier.weight(1f),
            )
        }
    }
    key(current.phase) {
        SpeedTestSpeedometer(current = current)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = current.progress.coerceIn(0f, 1f),
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "SpeedTestProgress",
    )
    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier.fillMaxWidth(),
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SpeedStatBox(
            label = stringResource(R.string.network_speed_ping),
            value = current.pingMs?.let { "$it ms" } ?: "—",
            modifier = Modifier.weight(1f),
        )
        SpeedStatBox(
            label = stringResource(R.string.network_speed_jitter),
            value = current.jitterMs?.let { "$it ms" } ?: "—",
            modifier = Modifier.weight(1f),
        )
        SpeedStatBox(
            label = stringResource(R.string.network_download),
            value = current.downloadMBps?.let { formatMBps(it) }
                ?: current.currentSpeedMBps?.takeIf { current.phase == SpeedTestPhase.DOWNLOAD }
                    ?.let { formatMBps(it) }
                ?: "—",
            modifier = Modifier.weight(1f),
        )
    }
    LiquidButton(
        onClick = onCancel,
        backdrop = backdrop,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.network_speed_cancel),
            color = MaterialTheme.colorScheme.error,
        )
    }
}

private val speedometerTicksMbps = listOf(0, 10, 100, 1_000, 10_000)

internal fun speedometerFraction(speedMBps: Float): Float =
    (ln1p(speedMBps.coerceAtLeast(0f).toDouble() * 8.0) / ln1p(10_000.0)).toFloat().coerceIn(0f, 1f)

@Composable
private fun SpeedTestSpeedometer(current: SpeedTestState.Running) {
    val isPing = current.phase == SpeedTestPhase.PING
    val speed = if (isPing) 0.0 else current.currentSpeedMBps ?: 0.0
    val animatedSpeedState = animateFloatAsState(
        targetValue = speed.toFloat(),
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "SpeedTestSpeed",
    )
    val accent = if (current.phase == SpeedTestPhase.UPLOAD) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.primary
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
    val hubColor = MaterialTheme.colorScheme.surface
    val labelStyle = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum")
    val textMeasurer = rememberTextMeasurer()
    val locale = LocalLocale.current.platformLocale
    val tickLabels = remember(textMeasurer, labelStyle, locale) {
        speedometerTicksMbps.map { mbps ->
            textMeasurer.measure(String.format(locale, "%,d", mbps), labelStyle)
        }
    }
    val unitLabel = remember(textMeasurer, labelStyle) {
        textMeasurer.measure("Mbps", labelStyle)
    }
    val phaseLabel = stringResource(current.phase.labelRes())
    val pingLabel = stringResource(R.string.network_speed_phase_ping)
    val speedDescription = if (isPing) pingLabel else "${formatMBps(speed)}, ${formatMbps(speed)}"

    val accentState = rememberUpdatedState(accent)
    val trackColorState = rememberUpdatedState(trackColor)
    val tickColorState = rememberUpdatedState(tickColor)
    val hubColorState = rememberUpdatedState(hubColor)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = phaseLabel
                stateDescription = speedDescription
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .aspectRatio(1.65f)
                .drawWithCache {
                    val labelGap = 10.dp.toPx()
                    val edgePadding = 8.dp.toPx()
                    val arcStroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    val labelClearance = arcStroke.width / 2f + labelGap
                    val center = Offset(size.width / 2f, size.height - unitLabel.size.height - 20.dp.toPx())
                    val radius = minOf(
                        center.x - tickLabels.maxOf { it.size.width } - labelClearance - edgePadding,
                        center.y - tickLabels.maxOf { it.size.height } - labelClearance - edgePadding,
                    ).coerceAtLeast(0f)
                    val arcOrigin = Offset(center.x - radius, center.y - radius)
                    val arcSize = Size(radius * 2f, radius * 2f)
                    val majorTickOuter = radius - 10.dp.toPx()
                    val majorTickInner = radius - 18.dp.toPx()
                    val minorTickInner = radius - 14.dp.toPx()
                    val majorStrokeWidth = 2.dp.toPx()
                    val minorStrokeWidth = 1.dp.toPx()
                    val needleStrokeWidth = 3.dp.toPx()
                    val needleLength = (radius - 26.dp.toPx()).coerceAtLeast(0f)
                    val hubOuterRadius = 7.dp.toPx()
                    val hubInnerRadius = 3.dp.toPx()
                    val unitTopLeft = Offset(center.x - unitLabel.size.width / 2f, center.y + 12.dp.toPx())

                    fun pointAt(fraction: Float, distance: Float): Offset {
                        val angle = Math.PI * (1.0 + fraction)
                        return center + Offset(cos(angle).toFloat() * distance, sin(angle).toFloat() * distance)
                    }

                    val majorTickCount = speedometerTicksMbps.size
                    val majorStarts = Array(majorTickCount) { Offset.Zero }
                    val majorEnds = Array(majorTickCount) { Offset.Zero }
                    val labelTopLefts = Array(majorTickCount) { Offset.Zero }
                    val minorTickCount = (majorTickCount - 1) * 3
                    val minorStarts = Array(minorTickCount) { Offset.Zero }
                    val minorEnds = Array(minorTickCount) { Offset.Zero }

                    var minorIdx = 0
                    for (index in 0 until majorTickCount) {
                        val tickFraction = speedometerFraction(speedometerTicksMbps[index] / 8f)
                        majorStarts[index] = pointAt(tickFraction, majorTickOuter)
                        majorEnds[index] = pointAt(tickFraction, majorTickInner)
                        val label = tickLabels[index]
                        val angle = Math.PI * (1.0 + tickFraction)
                        val labelHalfExtent = (abs(cos(angle)) * label.size.width + abs(sin(angle)) * label.size.height).toFloat() / 2f
                        val labelCenter = pointAt(tickFraction, radius + labelClearance + labelHalfExtent)
                        labelTopLefts[index] = labelCenter - Offset(label.size.width / 2f, label.size.height / 2f)

                        if (index < majorTickCount - 1) {
                            val nextFraction = speedometerFraction(speedometerTicksMbps[index + 1] / 8f)
                            for (step in 1..3) {
                                val minorFraction = tickFraction + (nextFraction - tickFraction) * step / 4f
                                minorStarts[minorIdx] = pointAt(minorFraction, majorTickOuter)
                                minorEnds[minorIdx] = pointAt(minorFraction, minorTickInner)
                                minorIdx++
                            }
                        }
                    }

                    onDrawBehind {
                        val currentAccent = accentState.value
                        val currentTrackColor = trackColorState.value
                        val currentTickColor = tickColorState.value
                        val currentMinorTickColor = currentTickColor.copy(alpha = 0.4f)
                        val currentHubColor = hubColorState.value
                        val fraction = speedometerFraction(animatedSpeedState.value)

                        drawArc(
                            color = currentTrackColor,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = arcOrigin,
                            size = arcSize,
                            style = arcStroke,
                        )
                        if (fraction > 0f) {
                            drawArc(
                                color = currentAccent,
                                startAngle = 180f,
                                sweepAngle = 180f * fraction,
                                useCenter = false,
                                topLeft = arcOrigin,
                                size = arcSize,
                                style = arcStroke,
                            )
                        }
                        for (index in 0 until majorTickCount) {
                            drawLine(
                                color = currentTickColor,
                                start = majorStarts[index],
                                end = majorEnds[index],
                                strokeWidth = majorStrokeWidth,
                                cap = StrokeCap.Round,
                            )
                            drawText(
                                textLayoutResult = tickLabels[index],
                                color = currentTickColor,
                                topLeft = labelTopLefts[index],
                            )
                        }
                        for (m in 0 until minorTickCount) {
                            drawLine(
                                color = currentMinorTickColor,
                                start = minorStarts[m],
                                end = minorEnds[m],
                                strokeWidth = minorStrokeWidth,
                                cap = StrokeCap.Round,
                            )
                        }
                        drawLine(
                            color = currentAccent,
                            start = center,
                            end = pointAt(fraction, needleLength),
                            strokeWidth = needleStrokeWidth,
                            cap = StrokeCap.Round,
                        )
                        drawCircle(color = currentAccent, radius = hubOuterRadius, center = center)
                        drawCircle(color = currentHubColor, radius = hubInnerRadius, center = center)
                        drawText(
                            textLayoutResult = unitLabel,
                            color = currentTickColor,
                            topLeft = unitTopLeft,
                        )
                    }
                },
        )
        SpeedometerReadout(
            isPing = isPing,
            pingLabel = pingLabel,
            speedProvider = { animatedSpeedState.value },
            accent = accent,
            tickColor = tickColor,
            locale = locale,
        )
    }
}

@Composable
private fun SpeedometerReadout(
    isPing: Boolean,
    pingLabel: String,
    speedProvider: () -> Float,
    accent: Color,
    tickColor: Color,
    locale: Locale,
) {
    Box(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isPing) {
            Text(
                text = pingLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = accent,
            )
        } else {
            val currentSpeed = speedProvider()
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format(locale, "%.1f", currentSpeed),
                        style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = " MB/s",
                        style = MaterialTheme.typography.titleMedium,
                        color = tickColor,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                Text(
                    text = formatMbps(currentSpeed.toDouble()),
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = tickColor,
                )
            }
        }
    }
}

@Composable
private fun SpeedTestCompletedContent(result: SpeedTestResult, onRetry: () -> Unit, backdrop: Backdrop) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SpeedStatBox(
            label = stringResource(R.string.network_speed_ping),
            value = "${result.pingMs} ms",
            modifier = Modifier.weight(1f),
        )
        SpeedStatBox(
            label = stringResource(R.string.network_speed_jitter),
            value = "${result.jitterMs} ms",
            modifier = Modifier.weight(1f),
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SpeedStatBox(
            label = stringResource(R.string.network_download),
            value = formatMBps(result.downloadMBps),
            subValue = formatMbps(result.downloadMBps),
            modifier = Modifier.weight(1f),
        )
        SpeedStatBox(
            label = stringResource(R.string.network_upload),
            value = formatMBps(result.uploadMBps),
            subValue = formatMbps(result.uploadMBps),
            modifier = Modifier.weight(1f),
        )
    }
    SpeedTestButton(
        text = stringResource(R.string.network_speed_retry),
        onClick = onRetry,
        backdrop = backdrop,
    )
}

@Composable
private fun SpeedTestFailedContent(failed: SpeedTestState.Failed, onRetry: () -> Unit, backdrop: Backdrop) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = ErrorFilled,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(R.string.network_speed_failed),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Text(
            text = stringResource(
                if (failed.reason == SpeedTestFailureReason.AIRPLANE_MODE) {
                    R.string.network_speed_failed_airplane
                } else {
                    R.string.network_speed_failed_hint
                },
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
        if (failed.message.isNotEmpty()) {
            Text(
                text = failed.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.75f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    SpeedTestButton(
        text = stringResource(R.string.network_speed_retry),
        onClick = onRetry,
        backdrop = backdrop,
    )
}

@Composable
private fun SpeedTestButton(text: String, onClick: () -> Unit, backdrop: Backdrop) {
    LiquidButton(
        onClick = onClick,
        backdrop = backdrop,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(
            imageVector = NetworkCheckRounded,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun PhaseChip(label: String, active: Boolean, done: Boolean, modifier: Modifier = Modifier) {
    val background = when {
        active -> MaterialTheme.colorScheme.primaryContainer
        done -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
    }
    val contentColor = when {
        active -> MaterialTheme.colorScheme.onPrimaryContainer
        done -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Text(
        text = label,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(vertical = 6.dp),
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun SpeedTestPhase.labelRes(): Int = when (this) {
    SpeedTestPhase.PING -> R.string.network_speed_ping
    SpeedTestPhase.DOWNLOAD -> R.string.network_download
    SpeedTestPhase.UPLOAD -> R.string.network_upload
}

@Composable
private fun SpeedStatBox(label: String, value: String, modifier: Modifier = Modifier, subValue: String? = null) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
            .padding(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        subValue?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun InterfacesEmptyState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = InfoFilled,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.network_interfaces_empty),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.network_interfaces_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
