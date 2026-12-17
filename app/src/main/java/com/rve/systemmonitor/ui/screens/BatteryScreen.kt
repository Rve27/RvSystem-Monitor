package com.rve.systemmonitor.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rve.systemmonitor.R
import com.rve.systemmonitor.domain.model.Battery
import com.rve.systemmonitor.domain.model.BatteryDataPoint
import com.rve.systemmonitor.ui.components.card.OverviewCard
import com.rve.systemmonitor.ui.components.card.StandardCard
import com.rve.systemmonitor.ui.components.chip.BadgeChip
import com.rve.systemmonitor.ui.components.dialog.HelpBottomSheetContent
import com.rve.systemmonitor.ui.components.haptic.rememberHapticOnClick
import com.rve.systemmonitor.ui.components.item.InfoItem
import com.rve.systemmonitor.ui.components.layout.ScreenLazyColumn
import com.rve.systemmonitor.ui.components.row.TwoColumnInfoRow
import com.rve.systemmonitor.ui.icons.BatteryAndroid0Rounded
import com.rve.systemmonitor.ui.icons.BatteryAndroid1Rounded
import com.rve.systemmonitor.ui.icons.BatteryAndroid2Rounded
import com.rve.systemmonitor.ui.icons.BatteryAndroid3Rounded
import com.rve.systemmonitor.ui.icons.BatteryAndroid4Rounded
import com.rve.systemmonitor.ui.icons.BatteryAndroid5Rounded
import com.rve.systemmonitor.ui.icons.BatteryAndroid6Rounded
import com.rve.systemmonitor.ui.icons.BatteryAndroidFullRounded
import com.rve.systemmonitor.ui.icons.BoltBoostRounded
import com.rve.systemmonitor.ui.icons.BoltFilled
import com.rve.systemmonitor.ui.icons.HelpFilled
import com.rve.systemmonitor.ui.icons.MobileChargeFilled
import com.rve.systemmonitor.ui.theme.LocalBlurEffectMode
import com.rve.systemmonitor.ui.utils.rememberLifecycleAwareState
import com.rve.systemmonitor.ui.viewmodel.BatteryViewModel
import com.rve.systemmonitor.utils.TemperatureUnit
import kotlin.math.abs
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun BatteryScreen(isActive: Boolean, viewModel: BatteryViewModel = hiltViewModel()) {
    val batteryInfo by rememberLifecycleAwareState(isActive, viewModel.batteryInfo)
    val batteryHistory by rememberLifecycleAwareState(isActive, viewModel.batteryHistory)
    val temperatureUnit by viewModel.temperatureUnit.collectAsStateWithLifecycle()

    BatteryScreenContent(
        batteryInfo = batteryInfo,
        batteryHistory = batteryHistory,
        temperatureUnit = temperatureUnit,
        hasAlreadyAnimated = viewModel.hasAnimated,
        onAnimated = { viewModel.markAsAnimated() },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BatteryScreenContent(
    batteryInfo: Battery,
    batteryHistory: ImmutableList<BatteryDataPoint>,
    temperatureUnit: TemperatureUnit,
    hasAlreadyAnimated: Boolean,
    onAnimated: () -> Unit,
) {
    var showHelpSheet by remember { mutableStateOf(false) }
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)

    if (showHelpSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHelpSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            BatteryHelpContent()
        }
    }

    ScreenLazyColumn {
        item(key = "battery_overview", contentType = "overview_card") {
            BatteryOverviewCard(batteryInfo)
        }

        item(key = "charging_speed", contentType = "charging_speed") {
            ChargingSpeedCard(
                battery = batteryInfo,
                history = batteryHistory,
                hasAnimated = hasAlreadyAnimated,
                onAnimated = onAnimated,
            )
        }

        item(key = "battery_details", contentType = "battery_details") {
            BatteryDetailsCard(
                battery = batteryInfo,
                temperatureUnit = temperatureUnit,
                onHelpClick = { showHelpSheet = true },
            )
        }
    }
}

@Composable
private fun ChargingSpeedCard(battery: Battery, history: ImmutableList<BatteryDataPoint>, hasAnimated: Boolean, onAnimated: () -> Unit) {
    val currentMA = abs(battery.current)
    val isCharging = battery.status == "Charging"
    val isDischarging = battery.status == "Discharging"

    val speedLabel = when {
        isCharging -> stringResource(R.string.battery_charging_speed)
        isDischarging -> stringResource(R.string.battery_discharging_speed)
        else -> stringResource(R.string.battery_current_speed)
    }

    val accentColor = MaterialTheme.colorScheme.primary

    val currentSessionHistory = remember(history, battery.status) {
        history.takeLastWhile { it.status == battery.status }
    }
    val isGraphVisible = currentSessionHistory.size >= 2

    StandardCard(contentPadding = 0.dp) {
        Column(
            modifier = Modifier.animateContentSize(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        top = 20.dp,
                        end = 20.dp,
                        bottom = if (isGraphVisible) 16.dp else 20.dp,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = speedLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val displaySign = if (isDischarging && battery.current != 0) "-" else ""
                    Text(
                        text = if (battery.current != 0) "$displaySign$currentMA mA" else "0 mA",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                    )
                }

                BadgeChip(
                    text = String.format(LocalLocale.current.platformLocale, "%.2f W", battery.wattage),
                    containerColor = MaterialTheme.colorScheme.primary,
                    textColor = MaterialTheme.colorScheme.onPrimary,
                )
            }

            val actualMax = remember(currentSessionHistory) {
                if (currentSessionHistory.isNotEmpty()) currentSessionHistory.maxOf { abs(it.mA) }.toFloat() else 0f
            }
            val renderMax = actualMax.coerceAtLeast(1000f)
            val minValInHistory = remember(currentSessionHistory) {
                if (currentSessionHistory.isNotEmpty()) currentSessionHistory.minOf { abs(it.mA) }.toFloat() else 0f
            }

            val enterTransition = if (hasAnimated) EnterTransition.None else fadeIn(
                animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
            )

            CapturedAnimatedVisibility(
                visible = isGraphVisible,
                enter = enterTransition,
                exit = fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
            ) {
                SideEffect(Unit) {
                    onAnimated()
                }
                val historyState = rememberUpdatedState(currentSessionHistory)
                val renderMaxState = rememberUpdatedState(renderMax)
                val accentColorState = rememberUpdatedState(accentColor)
                val linePath = remember { Path() }
                val fillPath = remember { Path() }

                // Fixed height keeps constraints stable while animateContentSize reveals the graph (avoids per-frame path recompute)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .requiredHeight(110.dp),
                ) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithCache {
                                val sessionHistory = historyState.value
                                val maxVal = renderMaxState.value
                                val lineColor = accentColorState.value
                                val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                val fillBrush = Brush.verticalGradient(
                                    colors = listOf(lineColor.copy(alpha = 0.4f), Color.Transparent),
                                    endY = size.height,
                                )

                                linePath.rewind()
                                fillPath.rewind()

                                if (sessionHistory.size >= 2) {
                                    val width = size.width
                                    val height = size.height
                                    val range = if (maxVal > 0f) maxVal else 1f
                                    val stepX = width / (sessionHistory.size - 1)

                                    fun getY(value: Int): Float = height - (abs(value).toFloat() / range * height)

                                    linePath.moveTo(0f, getY(sessionHistory[0].mA))
                                    for (i in 0 until sessionHistory.size - 1) {
                                        val x1 = i * stepX
                                        val y1 = getY(sessionHistory[i].mA)
                                        val x2 = (i + 1) * stepX
                                        val y2 = getY(sessionHistory[i + 1].mA)
                                        val controlX = x1 + (x2 - x1) / 2f
                                        linePath.cubicTo(controlX, y1, controlX, y2, x2, y2)
                                    }

                                    fillPath.addPath(linePath)
                                    fillPath.lineTo(width, height)
                                    fillPath.lineTo(0f, height)
                                    fillPath.close()
                                }

                                onDrawBehind {
                                    if (sessionHistory.size > 1) {
                                        drawPath(
                                            path = linePath,
                                            color = lineColor,
                                            style = stroke,
                                        )
                                        drawPath(
                                            path = fillPath,
                                            brush = fillBrush,
                                        )
                                    }
                                }
                            },
                    )

                    if (currentSessionHistory.size >= 2) {
                        val sign = if (isDischarging) "-" else ""
                        Text(
                            text = stringResource(R.string.battery_graph_max, "$sign${actualMax.toInt()}"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = 4.dp, start = 20.dp),
                        )
                        Text(
                            text = stringResource(R.string.battery_graph_min, "$sign${minValInHistory.toInt()}"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(bottom = 4.dp, start = 20.dp),
                        )
                    }
                }
            }
        }
    }
}

private val ChargingIcons = setOf(
    MobileChargeFilled,
    BoltFilled,
    BoltBoostRounded,
)

@Composable
private fun BatteryOverviewCard(battery: Battery) {
    val isCharging = battery.status == "Charging"
    val context = LocalContext.current
    val spatialSpec = MaterialTheme.motionScheme.slowSpatialSpec<IntOffset>()
    val scaleSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    val effectsSpec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    val motionBlurRadius = 8f * LocalBlurEffectMode.current.radiusScale

    val batteryIcon = remember(battery.level, isCharging, battery.wattage) {
        if (isCharging) {
            when {
                battery.wattage >= 25.0 -> BoltBoostRounded
                battery.wattage >= 15.0 -> BoltFilled
                else -> MobileChargeFilled
            }
        } else {
            when {
                battery.level >= 100 -> BatteryAndroidFullRounded
                battery.level >= 85 -> BatteryAndroid6Rounded
                battery.level >= 70 -> BatteryAndroid5Rounded
                battery.level >= 55 -> BatteryAndroid4Rounded
                battery.level >= 40 -> BatteryAndroid3Rounded
                battery.level >= 25 -> BatteryAndroid2Rounded
                battery.level >= 10 -> BatteryAndroid1Rounded
                else -> BatteryAndroid0Rounded
            }
        }
    }

    val displayStatus = remember(context, battery.status, battery.wattage, battery.statusRes) {
        if (isCharging) {
            when {
                battery.wattage >= 25.0 -> context.getString(R.string.battery_hyper_charging)
                battery.wattage >= 15.0 -> context.getString(R.string.battery_fast_charging)
                else -> context.getString(R.string.battery_charging)
            }
        } else {
            context.getString(battery.statusRes)
        }
    }

    OverviewCard(
        backgroundIcon = {
            AnimatedContent(
                targetState = batteryIcon,
                transitionSpec = {
                    val isChargingTransition = targetState in ChargingIcons || initialState in ChargingIcons
                    if (isChargingTransition) {
                        (
                            slideInVertically(
                                initialOffsetY = { it },
                                animationSpec = spatialSpec,
                            ) + scaleIn(
                                animationSpec = scaleSpec,
                            )
                            ).togetherWith(
                            slideOutVertically(
                                targetOffsetY = { it },
                                animationSpec = spatialSpec,
                            ) + scaleOut(
                                animationSpec = scaleSpec,
                            ),
                        )
                    } else {
                        fadeIn(
                            animationSpec = effectsSpec,
                        ).togetherWith(
                            fadeOut(
                                animationSpec = effectsSpec,
                            ),
                        )
                    }
                },
                label = "Battery Icon Animation",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(y = 30.dp),
            ) { icBattery ->
                val blurRadiusState = transition.animateFloat(
                    transitionSpec = { scaleSpec },
                    label = "BatteryIconMotionBlur",
                ) { state ->
                    when (state) {
                        EnterExitState.PreEnter -> motionBlurRadius
                        EnterExitState.Visible -> 0f
                        EnterExitState.PostExit -> motionBlurRadius
                    }
                }

                Icon(
                    imageVector = icBattery,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(160.dp)
                        .alpha(0.20f)
                        .graphicsLayer {
                            val r = blurRadiusState.value
                            val rx = (r * 0.25f).dp.toPx()
                            val ry = r.dp.toPx()
                            renderEffect = if (rx > 0f && ry > 0f) {
                                BlurEffect(rx, ry, TileMode.Decal)
                            } else {
                                null
                            }
                        },
                )
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${battery.level}%",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                )
                AnimatedContent(
                    targetState = displayStatus,
                    transitionSpec = {
                        (
                            slideInHorizontally(
                                initialOffsetX = { -it },
                                animationSpec = spatialSpec,
                            ) + scaleIn(
                                animationSpec = scaleSpec,
                            )
                            ).togetherWith(
                            slideOutHorizontally(
                                targetOffsetX = { -it },
                                animationSpec = spatialSpec,
                            ) + scaleOut(
                                animationSpec = scaleSpec,
                            ),
                        )
                    },
                    label = "BatteryStatusAnimation",
                ) { status ->
                    val blurRadiusState = transition.animateFloat(
                        transitionSpec = { scaleSpec },
                        label = "BatteryStatusMotionBlur",
                    ) { state ->
                        when (state) {
                            EnterExitState.PreEnter -> motionBlurRadius
                            EnterExitState.Visible -> 0f
                            EnterExitState.PostExit -> motionBlurRadius
                        }
                    }

                    Text(
                        text = status,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.graphicsLayer {
                            val r = blurRadiusState.value
                            val rx = r.dp.toPx()
                            val ry = (r * 0.25f).dp.toPx()
                            renderEffect = if (rx > 0f && ry > 0f) {
                                BlurEffect(rx, ry, TileMode.Decal)
                            } else {
                                null
                            }
                        },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BadgeChip(
                    text = stringResource(battery.healthRes),
                    containerColor = MaterialTheme.colorScheme.primary,
                    textColor = MaterialTheme.colorScheme.onPrimary,
                )
                BadgeChip(
                    text = battery.technology,
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    textColor = MaterialTheme.colorScheme.onTertiary,
                )
                BadgeChip(
                    text = if (battery.capacity > 0) "${battery.capacity.toInt()} mAh" else stringResource(R.string.value_unknown),
                    containerColor = MaterialTheme.colorScheme.secondary,
                    textColor = MaterialTheme.colorScheme.onSecondary,
                )
            }
        }
    }
}

@Composable
private fun BatteryDetailsCard(battery: Battery, temperatureUnit: TemperatureUnit, onHelpClick: () -> Unit) {
    val spatialSpec = MaterialTheme.motionScheme.slowSpatialSpec<IntOffset>()
    val scaleSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()

    StandardCard(shape = RoundedCornerShape(16.dp), contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.battery_details_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                IconButton(
                    onClick = rememberHapticOnClick(onHelpClick),
                    modifier = Modifier.size(24.dp),
                ) {
                    Icon(
                        imageVector = HelpFilled,
                        contentDescription = stringResource(R.string.cd_help),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            TwoColumnInfoRow {
                InfoItem(
                    label = stringResource(R.string.battery_label_voltage),
                    value = "${battery.voltage} mV",
                    modifier = Modifier.weight(1f),
                )
                InfoItem(
                    label = stringResource(R.string.battery_label_temperature),
                    value = temperatureUnit.format(battery.temperature.toDouble()),
                    modifier = Modifier.weight(1f),
                )
            }

            TwoColumnInfoRow {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.battery_label_power_source),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AnimatedContent(
                        targetState = battery.powerSourceRes,
                        transitionSpec = {
                            (
                                slideInHorizontally(
                                    initialOffsetX = { -it },
                                    animationSpec = spatialSpec,
                                ) + scaleIn(
                                    animationSpec = scaleSpec,
                                )
                                ).togetherWith(
                                slideOutHorizontally(
                                    targetOffsetX = { -it },
                                    animationSpec = spatialSpec,
                                ) + scaleOut(
                                    animationSpec = scaleSpec,
                                ),
                            )
                        },
                        label = "PowerSourceAnimation",
                    ) { powerSourceRes ->
                        Text(
                            text = stringResource(powerSourceRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                InfoItem(
                    label = stringResource(R.string.battery_label_cycle_count),
                    value = if (battery.cycleCount >= 0) "${battery.cycleCount}" else stringResource(R.string.value_unknown),
                    modifier = Modifier.weight(1f),
                )
            }

            TwoColumnInfoRow {
                InfoItem(
                    label = stringResource(R.string.battery_label_uptime),
                    value = formatUptime(battery.uptime),
                    modifier = Modifier.weight(1f),
                )
                InfoItem(
                    label = stringResource(R.string.battery_label_deep_sleep),
                    value = formatUptime(battery.deepSleep),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun formatUptime(millis: Long): String {
    val totalSeconds = millis / 1000
    val days = totalSeconds / 86400
    val hours = (totalSeconds % 86400) / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return buildString {
        if (days > 0) append("${days}d ")
        if (hours > 0 || days > 0) append("${hours}h ")
        if (minutes > 0 || hours > 0 || days > 0) append("${minutes}m ")
        append("${seconds}s")
    }.trim()
}

@Composable
private fun BatteryHelpContent() {
    val helpItems = persistentListOf(
        stringResource(R.string.battery_help_voltage_temp_title) to stringResource(R.string.battery_help_voltage_temp_desc),
        stringResource(R.string.battery_help_power_source_title) to stringResource(R.string.battery_help_power_source_desc),
        stringResource(R.string.battery_help_charging_speed_title) to stringResource(R.string.battery_help_charging_speed_desc),
        stringResource(R.string.battery_help_wattage_title) to stringResource(R.string.battery_help_wattage_desc),
        stringResource(R.string.battery_help_current_title) to stringResource(R.string.battery_help_current_desc),
        stringResource(R.string.battery_help_design_capacity_title) to stringResource(R.string.battery_help_design_capacity_desc),
        stringResource(R.string.battery_help_cycle_count_title) to stringResource(R.string.battery_help_cycle_count_desc),
        stringResource(R.string.battery_help_uptime_title) to stringResource(R.string.battery_help_uptime_desc),
    )

    HelpBottomSheetContent(helpItems = helpItems)
}
