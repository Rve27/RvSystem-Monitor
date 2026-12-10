package com.rve.systemmonitor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.rve.systemmonitor.R
import com.rve.systemmonitor.domain.model.CoreCpuTime
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBar
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBarTopPadding
import com.rve.systemmonitor.ui.components.card.StandardCard
import com.rve.systemmonitor.ui.components.layout.ScreenLazyColumn
import com.rve.systemmonitor.ui.components.topProgressiveBlur
import com.rve.systemmonitor.ui.viewmodel.CPUViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CpuTimesScreen(onNavigateBack: () -> Unit, viewModel: CPUViewModel = hiltViewModel()) {
    val coreTimes by viewModel.cpuTimeInState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val backdrop = rememberLayerBackdrop()

    Scaffold(
        topBar = {
            ExitUntilCollapsedMediumTopAppBar(
                title = stringResource(R.string.title_cpu_times),
                onNavigateBack = onNavigateBack,
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            ScreenLazyColumn(
                modifier = Modifier
                    .topProgressiveBlur()
                    .layerBackdrop(backdrop),
                contentPadding = PaddingValues(
                    top = ExitUntilCollapsedMediumTopAppBarTopPadding() + 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                ),
            ) {
                if (coreTimes.isEmpty()) {
                    item(key = "cpu_times_unavailable", contentType = "cpu_times_unavailable") {
                        StandardCard {
                            Text(
                                text = stringResource(R.string.cpu_times_unavailable),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                } else {
                    items(
                        items = coreTimes,
                        key = { core -> core.coreId },
                        contentType = { "cpu_time_core" },
                    ) { core ->
                        CoreCpuTimeCard(core)
                    }
                }
            }
        }
    }
}

@Composable
private fun CoreCpuTimeCard(core: CoreCpuTime) {
    StandardCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.cpu_core_label, core.coreId),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
            )

            core.freqTimes.forEach { freqTime ->
                CpuTimeRow(
                    label = stringResource(R.string.cpu_times_freq_mhz, freqTime.freqKhz / 1000),
                    durationMillis = freqTime.durationMillis,
                    totalMillis = core.totalMillis,
                )
            }

            CpuTimeRow(
                label = stringResource(R.string.cpu_times_deep_sleep),
                durationMillis = core.deepSleepMillis,
                totalMillis = core.totalMillis,
            )

            HorizontalDivider()

            CpuTimeRow(
                label = stringResource(R.string.cpu_times_total),
                durationMillis = core.totalMillis,
                totalMillis = core.totalMillis,
                isTotal = true,
            )
        }
    }
}

@Composable
private fun CpuTimeRow(label: String, durationMillis: Long, totalMillis: Long, isTotal: Boolean = false) {
    val fraction = if (totalMillis > 0L) {
        (durationMillis.toFloat() / totalMillis).coerceIn(0f, 1f)
    } else {
        0f
    }
    val fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = fontWeight,
            modifier = Modifier.width(84.dp),
        )
        Text(
            text = formatCpuTimeDuration(durationMillis),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = fontWeight,
            color = if (isTotal) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CpuTimeBar(
            fraction = fraction,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = String.format(Locale.US, "%.1f%%", fraction * 100.0),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = fontWeight,
            modifier = Modifier.width(52.dp),
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun CpuTimeBar(fraction: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}

private fun formatCpuTimeDuration(durationMillis: Long): String {
    val totalSeconds = durationMillis / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}
