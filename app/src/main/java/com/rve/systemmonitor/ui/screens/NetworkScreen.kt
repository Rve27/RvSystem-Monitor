package com.rve.systemmonitor.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rve.systemmonitor.R
import com.rve.systemmonitor.domain.model.NetworkInterface
import com.rve.systemmonitor.domain.model.SpeedTestFailureReason
import com.rve.systemmonitor.domain.model.SpeedTestPhase
import com.rve.systemmonitor.domain.model.SpeedTestResult
import com.rve.systemmonitor.domain.model.SpeedTestState
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBar
import com.rve.systemmonitor.ui.components.card.OverviewCard
import com.rve.systemmonitor.ui.components.dialog.InfoDialog
import com.rve.systemmonitor.ui.components.layout.ScreenLazyColumn
import com.rve.systemmonitor.ui.utils.formatBytes
import com.rve.systemmonitor.ui.utils.formatMBps
import com.rve.systemmonitor.ui.utils.formatMbps
import com.rve.systemmonitor.ui.utils.formatRate
import com.rve.systemmonitor.ui.viewmodel.NetworkUiState
import com.rve.systemmonitor.ui.viewmodel.NetworkViewModel
import com.rve.systemmonitor.ui.viewmodel.SpeedTestViewModel
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkScreen(onNavigateBack: () -> Unit, viewModel: NetworkViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            ExitUntilCollapsedMediumTopAppBar(
                title = stringResource(R.string.title_network_info),
                onNavigateBack = onNavigateBack,
                scrollBehavior = scrollBehavior,
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NetworkScreenContent(uiState = uiState)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NetworkScreenContent(uiState: NetworkUiState) {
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

    ScreenLazyColumn {
        item {
            NetworkOverviewCard(total = uiState.networkData.total)
        }

        item {
            SpeedTestCard()
        }

        item {
            Text(
                text = stringResource(R.string.network_section_interfaces),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        if (interfaces.isEmpty()) {
            item {
                InterfacesEmptyState()
            }
        } else {
            items(interfaces, key = { it.name }) { iface ->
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
private fun NetworkOverviewCard(total: NetworkInterface) {
    val downloadRate = remember(total.rxRateBps) { formatRate(total.rxRateBps) }
    val uploadRate = remember(total.txRateBps) { formatRate(total.txRateBps) }
    val totalReceived = remember(total.rxBytes) { formatBytes(total.rxBytes) }
    val totalSent = remember(total.txBytes) { formatBytes(total.txBytes) }

    OverviewCard(
        iconResId = R.drawable.wifi,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = stringResource(R.string.network_overview_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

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
    val sharePercent = remember(trafficShare) { (trafficShare * 100).roundToInt() }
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
    val animatedShare by animateFloatAsState(
        targetValue = share.coerceIn(0f, 1f),
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "TrafficShareBar",
    )
    Box(
        modifier = modifier
            .height(4.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedShare)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}

@Composable
private fun SpeedTestCard(viewModel: SpeedTestViewModel = hiltViewModel()) {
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
                    painter = painterResource(R.drawable.network_check),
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
                        0 -> SpeedTestIdleContent(onStart = viewModel::startTest)

                        1 -> lastRunning?.let { current ->
                            SpeedTestRunningContent(current = current, onCancel = viewModel::cancelTest)
                        }

                        2 -> lastCompleted?.let { result ->
                            SpeedTestCompletedContent(result = result, onRetry = viewModel::startTest)
                        }

                        else -> lastFailed?.let { failed ->
                            SpeedTestFailedContent(failed = failed, onRetry = viewModel::startTest)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedTestIdleContent(onStart: () -> Unit) {
    Text(
        text = stringResource(R.string.network_speed_test_desc),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    SpeedTestButton(
        text = stringResource(R.string.network_speed_start),
        onClick = onStart,
    )
}

@Composable
private fun SpeedTestRunningContent(current: SpeedTestState.Running, onCancel: () -> Unit) {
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (current.phase == SpeedTestPhase.PING) {
            Text(
                text = stringResource(R.string.network_speed_phase_ping),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            val animatedSpeed by animateFloatAsState(
                targetValue = (current.currentSpeedMBps ?: 0.0).toFloat(),
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "SpeedTestSpeed",
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f", animatedSpeed),
                        style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = " MB/s",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                Text(
                    text = formatMbps(animatedSpeed.toDouble()),
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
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
    OutlinedButton(
        onClick = onCancel,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    ) {
        Text(stringResource(R.string.network_speed_cancel))
    }
}

@Composable
private fun SpeedTestCompletedContent(result: SpeedTestResult, onRetry: () -> Unit) {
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
    )
}

@Composable
private fun SpeedTestFailedContent(failed: SpeedTestState.Failed, onRetry: () -> Unit) {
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
                painter = painterResource(R.drawable.error),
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
    )
}

@Composable
private fun SpeedTestButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        shapes = ButtonDefaults.shapes(),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary,
        ),
    ) {
        Icon(
            painter = painterResource(R.drawable.network_check),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(text)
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
                painter = painterResource(R.drawable.info_filled),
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
