package com.rve.systemmonitor.ui.screens

import android.hardware.Sensor
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.rve.systemmonitor.R
import com.rve.systemmonitor.domain.model.SensorInfo
import com.rve.systemmonitor.domain.model.SensorReading
import com.rve.systemmonitor.domain.model.SensorVisualType
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBar
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBarTopPadding
import com.rve.systemmonitor.ui.components.card.OverviewCard
import com.rve.systemmonitor.ui.components.card.StandardCard
import com.rve.systemmonitor.ui.components.chip.BadgeChip
import com.rve.systemmonitor.ui.components.haptic.rememberHapticOnClick
import com.rve.systemmonitor.ui.components.item.InfoItem
import com.rve.systemmonitor.ui.components.layout.ScreenLazyColumn
import com.rve.systemmonitor.ui.components.row.TwoColumnInfoRow
import com.rve.systemmonitor.ui.components.topProgressiveBlur
import com.rve.systemmonitor.ui.icons.ArrowForwardiOSRounded
import com.rve.systemmonitor.ui.icons.SensorsRounded
import com.rve.systemmonitor.ui.viewmodel.SensorsViewModel
import com.rve.systemmonitor.utils.SensorUtils
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.launch

@Composable
fun SensorsScreen(onNavigateBack: () -> Unit, viewModel: SensorsViewModel = hiltViewModel()) {
    val sensors = viewModel.sensors
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>()
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val selectedId = navigator.currentDestination?.contentKey
    val selectedSensor = remember(selectedId, sensors) { sensors.firstOrNull { it.id == selectedId } }
    val isListPaneHidden = navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Hidden

    val backdrop = rememberLayerBackdrop()

    Scaffold(
        topBar = {
            ExitUntilCollapsedMediumTopAppBar(
                title = stringResource(R.string.title_sensors),
                onNavigateBack = {
                    coroutineScope.launch {
                        if (isListPaneHidden && navigator.canNavigateBack()) {
                            navigator.navigateBack()
                        } else {
                            onNavigateBack()
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        val contentPadding = PaddingValues(
            top = ExitUntilCollapsedMediumTopAppBarTopPadding() + 16.dp,
            bottom = innerPadding.calculateBottomPadding() + 16.dp,
        )

        NavigableListDetailPaneScaffold(
            navigator = navigator,
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop),
            listPane = {
                AnimatedPane {
                    ScreenLazyColumn(
                        modifier = Modifier.topProgressiveBlur(),
                        contentPadding = contentPadding,
                    ) {
                        if (sensors.isEmpty()) {
                            item(key = "sensors_empty", contentType = "sensors_empty") {
                                StandardCard {
                                    Text(
                                        text = stringResource(R.string.sensors_empty),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        } else {
                            items(
                                items = sensors,
                                key = { it.id },
                                contentType = { "sensor_card" },
                            ) { sensor ->
                                SensorCard(
                                    sensor = sensor,
                                    isSelected = sensor.id == selectedId,
                                    onClick = {
                                        coroutineScope.launch {
                                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, sensor.id)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            },
            detailPane = {
                AnimatedPane {
                    val reading by remember(selectedSensor?.id) {
                        viewModel.sensorReading(selectedSensor?.id ?: -1)
                    }.collectAsStateWithLifecycle<SensorReading?>(initialValue = null)

                    SensorDetailContent(
                        sensor = selectedSensor,
                        reading = reading,
                        contentPadding = contentPadding,
                    )
                }
            },
        )
    }
}

@Composable
private fun SensorCard(sensor: SensorInfo, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = rememberHapticOnClick(onClick),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = SensorsRounded,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sensor.typeName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = sensor.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = sensor.vendor,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = ArrowForwardiOSRounded,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun SensorDetailContent(sensor: SensorInfo?, reading: SensorReading?, contentPadding: PaddingValues) {
    ScreenLazyColumn(
        modifier = Modifier.topProgressiveBlur(),
        contentPadding = contentPadding,
    ) {
        if (sensor == null) {
            item(key = "sensor_placeholder", contentType = "sensor_placeholder") {
                StandardCard {
                    Text(
                        text = stringResource(R.string.sensors_select_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            return@ScreenLazyColumn
        }

        item(key = "sensor_overview", contentType = "overview_card") {
            OverviewCard(icon = SensorsRounded) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text(
                            text = sensor.typeName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = sensor.name,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }

                    BadgeChip(
                        text = sensor.vendor,
                        containerColor = MaterialTheme.colorScheme.primary,
                        textColor = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }

        item(key = "sensor_live_values", contentType = "sensor_card") {
            StandardCard {
                Text(
                    text = stringResource(R.string.sensors_live_values),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp),
                )

                val values = reading?.values
                if (values.isNullOrEmpty()) {
                    Text(
                        text = stringResource(R.string.sensors_values_unavailable),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    val visualType = sensorVisualType(sensor, values)
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SensorVisual(sensor = sensor, values = values, visualType = visualType)

                        // the channel strip already prints every slot it reports on
                        if (visualType != SensorVisualType.ChannelStrip) {
                            values.chunked(2).forEachIndexed { rowIndex, chunk ->
                                TwoColumnInfoRow {
                                    chunk.forEachIndexed { index, value ->
                                        InfoItem(
                                            label = axisLabel(rowIndex * 2 + index, values.size),
                                            value = formatSensorValue(value, sensor.unit),
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (chunk.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "sensor_specs", contentType = "sensor_card") {
            val unknown = stringResource(R.string.value_unknown)

            StandardCard {
                TwoColumnInfoRow(modifier = Modifier.padding(bottom = 16.dp)) {
                    InfoItem(
                        label = stringResource(R.string.sensors_label_type),
                        value = "${sensor.typeName} (${sensor.type})",
                        modifier = Modifier.weight(1f),
                    )
                    InfoItem(
                        label = stringResource(R.string.sensors_label_vendor),
                        value = sensor.vendor,
                        modifier = Modifier.weight(1f),
                    )
                }

                InfoItem(
                    label = stringResource(R.string.sensors_label_string_type),
                    value = sensor.stringType.ifBlank { unknown },
                    modifier = Modifier.padding(bottom = 16.dp),
                )

                TwoColumnInfoRow(modifier = Modifier.padding(bottom = 16.dp)) {
                    InfoItem(
                        label = stringResource(R.string.sensors_label_version),
                        value = "${sensor.version}",
                        modifier = Modifier.weight(1f),
                    )
                    InfoItem(
                        label = stringResource(R.string.sensors_label_resolution),
                        value = formatSensorValue(sensor.resolution, sensor.unit),
                        modifier = Modifier.weight(1f),
                    )
                }

                TwoColumnInfoRow(modifier = Modifier.padding(bottom = 16.dp)) {
                    InfoItem(
                        label = stringResource(R.string.sensors_label_max_range),
                        value = formatSensorValue(sensor.maximumRange, sensor.unit),
                        modifier = Modifier.weight(1f),
                    )
                    InfoItem(
                        label = stringResource(R.string.sensors_label_power),
                        value = String.format(Locale.US, "%.2f mA", sensor.power),
                        modifier = Modifier.weight(1f),
                    )
                }

                TwoColumnInfoRow(modifier = Modifier.padding(bottom = 16.dp)) {
                    InfoItem(
                        label = stringResource(R.string.sensors_label_min_delay),
                        value = if (sensor.minDelay > 0) "${sensor.minDelay} µs" else unknown,
                        modifier = Modifier.weight(1f),
                    )
                    InfoItem(
                        label = stringResource(R.string.sensors_label_max_delay),
                        value = if (sensor.maxDelay > 0) "${sensor.maxDelay} µs" else unknown,
                        modifier = Modifier.weight(1f),
                    )
                }

                TwoColumnInfoRow {
                    InfoItem(
                        label = stringResource(R.string.sensors_label_reporting_mode),
                        value = sensor.reportingModeName,
                        modifier = Modifier.weight(1f),
                    )
                    InfoItem(
                        label = stringResource(R.string.sensors_label_wake_up),
                        value = stringResource(
                            if (sensor.isWakeUp) R.string.sensors_value_yes else R.string.sensors_value_no,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private fun axisLabel(index: Int, valueCount: Int): String = when {
    valueCount == 1 -> "Value"
    index == 0 -> "X"
    index == 1 -> "Y"
    index == 2 -> "Z"
    index == 3 -> "W"
    else -> "#${index + 1}"
}

private fun formatSensorValue(value: Float, unit: String): String {
    val formatted = String.format(Locale.US, "%.2f", value)
    return if (unit.isEmpty()) formatted else "$formatted $unit"
}

private fun niceCeil(value: Float): Float {
    if (value <= 0f || !value.isFinite()) return 1f
    val exponent = floor(log10(value.toDouble())).toInt()
    val magnitude = 10.0.pow(exponent).toFloat()
    val normalized = value / magnitude
    val step = when {
        normalized <= 1f -> 1f
        normalized <= 2f -> 2f
        normalized <= 5f -> 5f
        else -> 10f
    }
    return step * magnitude
}

private const val CAMERA_DISTANCE = 4f
private const val CAMERA_YAW_DEGREES = 35f
private const val CAMERA_ELEVATION_DEGREES = 30f
private const val RING_STEP_DEGREES = 6f
private const val TRAIL_LENGTH = 24

private data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3): Vec3 = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3): Vec3 = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(scale: Float): Vec3 = Vec3(x * scale, y * scale, z * scale)
    fun dot(other: Vec3): Float = x * other.x + y * other.y + z * other.z
    fun cross(other: Vec3): Vec3 = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x,
    )

    val length: Float get() = sqrt(x * x + y * y + z * z)

    fun normalized(): Vec3 {
        val norm = length
        return if (norm <= 1e-6f) Zero else Vec3(x / norm, y / norm, z / norm)
    }

    companion object {
        val Zero = Vec3(0f, 0f, 0f)
        val X = Vec3(1f, 0f, 0f)
        val Y = Vec3(0f, 1f, 0f)
        val Z = Vec3(0f, 0f, 1f)
    }
}

private class ProjectedPoint(val position: Offset, val depth: Float)

private class Camera3D(val center: Offset, val radius: Float, val yaw: Float, val elevation: Float) {
    fun project(point: Vec3): ProjectedPoint {
        val rotatedX = point.x * cos(yaw) - point.y * sin(yaw)
        val rotatedY = point.x * sin(yaw) + point.y * cos(yaw)
        val up = rotatedY * sin(elevation) + point.z * cos(elevation)
        val depth = rotatedY * cos(elevation) - point.z * sin(elevation)
        val perspective = CAMERA_DISTANCE / (CAMERA_DISTANCE + depth)
        return ProjectedPoint(center + Offset(rotatedX * radius * perspective, -up * radius * perspective), depth)
    }
}

private class Rotation3D(private val matrix: FloatArray) {
    fun apply(point: Vec3): Vec3 = Vec3(
        matrix[0] * point.x + matrix[1] * point.y + matrix[2] * point.z,
        matrix[3] * point.x + matrix[4] * point.y + matrix[5] * point.z,
        matrix[6] * point.x + matrix[7] * point.y + matrix[8] * point.z,
    )

    companion object {
        val Identity = Rotation3D(floatArrayOf(1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f))
    }
}

private class SceneStyle(
    val axisColors: List<Color>,
    val axisLabels: List<TextLayoutResult>,
    val cardinalLabels: List<TextLayoutResult>,
    val edgeColor: Color,
    val accentColor: Color,
)

private fun cameraFor(size: Size): Camera3D = Camera3D(
    center = Offset(size.width / 2f, size.height / 2f),
    radius = size.minDimension * 0.36f,
    yaw = Math.toRadians(CAMERA_YAW_DEGREES.toDouble()).toFloat(),
    elevation = Math.toRadians(CAMERA_ELEVATION_DEGREES.toDouble()).toFloat(),
)

private fun normalizeQuaternion(x: Float, y: Float, z: Float, w: Float): FloatArray? {
    val norm = sqrt(x * x + y * y + z * z + w * w)
    if (norm <= 1e-6f || !norm.isFinite()) return null
    return floatArrayOf(x / norm, y / norm, z / norm, w / norm)
}

private fun toQuaternion(type: Int, values: List<Float>): FloatArray? {
    if (values.size < 3) return null
    val x = values[0]
    val y = values[1]
    val z = values[2]

    if (type == Sensor.TYPE_HEAD_TRACKER) {
        val angle = sqrt(x * x + y * y + z * z)
        if (angle <= 1e-6f) return floatArrayOf(0f, 0f, 0f, 1f)
        val scale = sin(angle / 2f) / angle
        return normalizeQuaternion(x * scale, y * scale, z * scale, cos(angle / 2f))
    }

    val w = if (values.size >= 4) values[3] else sqrt((1f - x * x - y * y - z * z).coerceAtLeast(0f))
    return normalizeQuaternion(x, y, z, w)
}

private fun rotationFromQuaternion(quaternion: FloatArray): Rotation3D {
    val x = quaternion[0]
    val y = quaternion[1]
    val z = quaternion[2]
    val w = quaternion[3]
    return Rotation3D(
        floatArrayOf(
            1f - 2f * (y * y + z * z),
            2f * (x * y - z * w),
            2f * (x * z + y * w),
            2f * (x * y + z * w),
            1f - 2f * (x * x + z * z),
            2f * (y * z - x * w),
            2f * (x * z - y * w),
            2f * (y * z + x * w),
            1f - 2f * (x * x + y * y),
        ),
    )
}

private fun rotationBetween(from: Vec3, to: Vec3): Rotation3D {
    val source = from.normalized()
    val target = to.normalized()
    if (source.length <= 0f || target.length <= 0f) return Rotation3D.Identity

    val axis = source.cross(target)
    val sinAngle = axis.length
    val cosAngle = source.dot(target)
    val rotationAxis = if (sinAngle <= 1e-6f) {
        source.cross(if (abs(source.x) < 0.9f) Vec3.X else Vec3.Y).normalized()
    } else {
        axis.normalized()
    }
    if (rotationAxis.length <= 0f) return Rotation3D.Identity

    val halfAngle = atan2(sinAngle, cosAngle) / 2f
    val scale = sin(halfAngle)
    return rotationFromQuaternion(
        floatArrayOf(rotationAxis.x * scale, rotationAxis.y * scale, rotationAxis.z * scale, cos(halfAngle)),
    )
}

private fun scaledVector(vector: Vec3, scale: Float): Vec3 {
    val currentScale = scale.takeIf { it > 0f } ?: 1f
    val length = vector.length / currentScale
    if (length <= 1e-4f) return Vec3.Zero
    return vector * ((if (length > 1f) 1f / length else 1f) / currentScale)
}

private val UnitAxes = arrayOf(Vec3.X, Vec3.Y, Vec3.Z)
private val CardinalDirections = arrayOf(Vec3.Y, Vec3.X, Vec3.Y * -1f, Vec3.X * -1f)
private val DipoleShells = floatArrayOf(0.55f, 0.9f)
private const val DIPOLE_STEPS = 24
private const val DIPOLE_AZIMUTHS = 6

/** Corner index pairs of the device box: back face, front face, then the four pillars. */
private val BoxEdges = intArrayOf(
    0, 1, 1, 2, 2, 3, 3, 0,
    4, 5, 5, 6, 6, 7, 7, 4,
    0, 4, 1, 5, 2, 6, 3, 7,
)

private const val BOX_EDGE_COUNT = 12
private val boxEdgeOrder = IntArray(BOX_EDGE_COUNT)
private val boxEdgeDepths = FloatArray(BOX_EDGE_COUNT)

// The scene helpers build a path and draw it before the next helper runs, so a single path and a
// single edge order buffer serve the whole scene. Draw recording is single-threaded.
private val scenePath = Path()

private fun ringPosition(camera: Camera3D, center: Vec3, u: Vec3, v: Vec3, radius: Float, angleRadians: Double): Offset = camera.project(
    center + u * (cos(angleRadians).toFloat() * radius) + v * (sin(angleRadians).toFloat() * radius),
).position

/** Appends a projected ring to [path] as line segments; the caller draws the path. */
private fun appendRing(
    path: Path,
    camera: Camera3D,
    center: Vec3,
    u: Vec3,
    v: Vec3,
    radius: Float,
    startAngle: Float = 0f,
    sweepAngle: Float = 360f,
) {
    val steps = max(1, (abs(sweepAngle) / RING_STEP_DEGREES).toInt())
    for (step in 0..steps) {
        val angle = Math.toRadians((startAngle + sweepAngle * step / steps).toDouble())
        val position = ringPosition(camera, center, u, v, radius, angle)
        if (step == 0) {
            path.moveTo(position.x, position.y)
        } else {
            path.lineTo(position.x, position.y)
        }
    }
}

private fun DrawScope.drawSceneStroke(color: Color, strokeWidth: Float, pathEffect: PathEffect? = null) {
    drawPath(scenePath, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, pathEffect = pathEffect))
}

private fun DrawScope.drawSceneFill(color: Color) {
    scenePath.close()
    drawPath(scenePath, color = color)
}

private fun DrawScope.drawRing3D(
    camera: Camera3D,
    center: Vec3,
    u: Vec3,
    v: Vec3,
    radius: Float,
    color: Color,
    strokeWidth: Float,
    pathEffect: PathEffect? = null,
) {
    scenePath.rewind()
    appendRing(scenePath, camera, center, u, v, radius)
    drawSceneStroke(color, strokeWidth, pathEffect)
}

private fun DrawScope.drawArrowHead(tip: Offset, from: Offset, color: Color) {
    val direction = tip - from
    val distance = direction.getDistance()
    if (distance <= 0f) return
    val unitDirection = direction / distance
    val perpendicular = Offset(-unitDirection.y, unitDirection.x)
    val base = tip - unitDirection * 10.dp.toPx()
    val left = base + perpendicular * 5.dp.toPx()
    val right = base - perpendicular * 5.dp.toPx()
    scenePath.rewind()
    scenePath.moveTo(tip.x, tip.y)
    scenePath.lineTo(left.x, left.y)
    scenePath.lineTo(right.x, right.y)
    drawSceneFill(color)
}

private fun DrawScope.drawArrow(start: Offset, end: Offset, color: Color, strokeWidth: Float) {
    val direction = end - start
    if (direction.getDistance() <= 0f) return
    drawLine(color = color, start = start, end = end, strokeWidth = strokeWidth, cap = StrokeCap.Round)
    if (direction.getDistance() > 10.dp.toPx()) {
        drawArrowHead(end, start, color)
    }
}

private fun DrawScope.drawVectorArrow(camera: Camera3D, tip: Vec3, color: Color) {
    drawCircle(color = color, radius = 4.dp.toPx(), center = camera.center)
    drawArrow(camera.center, camera.project(tip).position, color, 3.dp.toPx())
}

private fun DrawScope.drawAxisGizmo(camera: Camera3D, style: SceneStyle) {
    UnitAxes.forEachIndexed { index, axis ->
        val end = camera.project(axis)
        drawLine(
            color = style.axisColors[index],
            start = camera.center,
            end = end.position,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        val label = style.axisLabels[index]
        val labelPoint = camera.project(axis * 1.16f).position
        drawText(
            textLayoutResult = label,
            color = style.axisColors[index],
            topLeft = labelPoint - Offset(label.size.width / 2f, label.size.height / 2f),
        )
    }
}

private fun DrawScope.drawDeviceBox(camera: Camera3D, rotation: Rotation3D, offset: Vec3, style: SceneStyle, alpha: Float = 1f) {
    val halfWidth = 0.42f
    val halfHeight = 0.85f
    val halfThickness = 0.06f

    fun modelPoint(x: Float, y: Float, z: Float): ProjectedPoint = camera.project(rotation.apply(Vec3(x, y, z)) + offset)

    val corners = listOf(
        modelPoint(-halfWidth, -halfHeight, -halfThickness),
        modelPoint(halfWidth, -halfHeight, -halfThickness),
        modelPoint(halfWidth, halfHeight, -halfThickness),
        modelPoint(-halfWidth, halfHeight, -halfThickness),
        modelPoint(-halfWidth, -halfHeight, halfThickness),
        modelPoint(halfWidth, -halfHeight, halfThickness),
        modelPoint(halfWidth, halfHeight, halfThickness),
        modelPoint(-halfWidth, halfHeight, halfThickness),
    )

    scenePath.rewind()
    scenePath.moveTo(corners[4].position.x, corners[4].position.y)
    for (corner in 5..7) {
        scenePath.lineTo(corners[corner].position.x, corners[corner].position.y)
    }
    drawSceneFill(style.accentColor.copy(alpha = 0.18f * alpha))

    for (edge in 0 until BOX_EDGE_COUNT) {
        boxEdgeDepths[edge] = corners[BoxEdges[edge * 2]].depth + corners[BoxEdges[edge * 2 + 1]].depth
        boxEdgeOrder[edge] = edge
    }
    // Selection sort, far edges first, swapping the two scratch buffers in step so the draw order
    // stays a permutation without allocating a sorted copy every frame.
    for (slot in 0 until BOX_EDGE_COUNT) {
        var best = slot
        for (edge in slot + 1 until BOX_EDGE_COUNT) {
            if (boxEdgeDepths[edge] > boxEdgeDepths[best]) best = edge
        }
        if (best == slot) continue
        val depth = boxEdgeDepths[slot]
        boxEdgeDepths[slot] = boxEdgeDepths[best]
        boxEdgeDepths[best] = depth
        val order = boxEdgeOrder[slot]
        boxEdgeOrder[slot] = boxEdgeOrder[best]
        boxEdgeOrder[best] = order
    }
    val edgeStroke = 2.dp.toPx()
    for (slot in 0 until BOX_EDGE_COUNT) {
        val edge = boxEdgeOrder[slot]
        val start = corners[BoxEdges[edge * 2]]
        val end = corners[BoxEdges[edge * 2 + 1]]
        val depth = boxEdgeDepths[slot] / 2f
        drawLine(
            color = style.edgeColor.copy(alpha = (0.65f - depth * 0.35f).coerceIn(0.3f, 1f) * alpha),
            start = start.position,
            end = end.position,
            strokeWidth = edgeStroke,
            cap = StrokeCap.Round,
        )
    }

    val arrowEnd = modelPoint(0f, 0.5f, halfThickness).position
    val arrowStart = modelPoint(0f, -0.45f, halfThickness).position
    val arrowColor = style.accentColor.copy(alpha = alpha)
    drawLine(
        color = arrowColor,
        start = arrowStart,
        end = arrowEnd,
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round,
    )
    val headLeft = modelPoint(-0.16f, 0.26f, halfThickness).position
    val headRight = modelPoint(0.16f, 0.26f, halfThickness).position
    scenePath.rewind()
    scenePath.moveTo(arrowEnd.x, arrowEnd.y)
    scenePath.lineTo(headLeft.x, headLeft.y)
    scenePath.lineTo(headRight.x, headRight.y)
    drawSceneFill(arrowColor)
}

private fun DrawScope.drawComponentGuides(camera: Camera3D, tip: Vec3, color: Color) {
    if (tip.length <= 0f) return
    val tipPosition = camera.project(tip).position
    listOf(Vec3(tip.x, 0f, 0f), Vec3(0f, tip.y, 0f), Vec3(0f, 0f, tip.z)).forEach { axisPoint ->
        val position = camera.project(axisPoint).position
        drawLine(
            color = color,
            start = tipPosition,
            end = position,
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(color = color, radius = 2.5.dp.toPx(), center = position)
    }
}

private fun DrawScope.drawGroundPlane(camera: Camera3D, height: Float, radius: Float, color: Color) {
    val center = Vec3(0f, 0f, height)
    drawRing3D(camera, center, Vec3.X, Vec3.Y, radius, color, 1.5.dp.toPx())
    drawRing3D(camera, center, Vec3.X, Vec3.Y, radius * 0.5f, color.copy(alpha = 0.6f), 1.dp.toPx())
    drawLine(
        color = color.copy(alpha = 0.6f),
        start = camera.project(center - Vec3.X * radius).position,
        end = camera.project(center + Vec3.X * radius).position,
        strokeWidth = 1.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color.copy(alpha = 0.6f),
        start = camera.project(center - Vec3.Y * radius).position,
        end = camera.project(center + Vec3.Y * radius).position,
        strokeWidth = 1.dp.toPx(),
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawCompassRing(camera: Camera3D, style: SceneStyle) {
    drawRing3D(camera, Vec3.Zero, Vec3.X, Vec3.Y, 1.05f, style.edgeColor.copy(alpha = 0.7f), 1.5.dp.toPx())
    CardinalDirections.forEachIndexed { index, direction ->
        val label = style.cardinalLabels[index]
        val position = camera.project(direction * 1.22f).position
        drawText(
            textLayoutResult = label,
            color = if (index == 0) style.accentColor else style.edgeColor,
            topLeft = position - Offset(label.size.width / 2f, label.size.height / 2f),
        )
    }
}

private fun DrawScope.drawMagneticNeedle(camera: Camera3D, color: Color) {
    val north = camera.project(Vec3.Y * 1.02f).position
    val south = camera.project(Vec3.Y * -1.02f).position
    drawLine(color = color, start = south, end = north, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
    drawArrowHead(north, south, color)
    drawCircle(color = color, radius = 4.dp.toPx(), center = camera.center)
}

private fun DrawScope.drawGimbalRing(camera: Camera3D, u: Vec3, v: Vec3, fraction: Float, color: Color, trackColor: Color) {
    drawRing3D(camera, Vec3.Zero, u, v, 1f, trackColor.copy(alpha = 0.6f), 2.dp.toPx())
    val sweep = fraction.coerceIn(-1f, 1f) * 300f
    if (abs(sweep) < 1f) return
    scenePath.rewind()
    appendRing(scenePath, camera, Vec3.Zero, u, v, 1f, sweepAngle = sweep)
    drawSceneStroke(color, 4.dp.toPx())
    drawArrowHead(
        ringPosition(camera, Vec3.Zero, u, v, 1f, Math.toRadians(sweep.toDouble())),
        ringPosition(camera, Vec3.Zero, u, v, 1f, Math.toRadians((sweep - RING_STEP_DEGREES).toDouble())),
        color,
    )
}

private fun DrawScope.drawDipoleLines(camera: Camera3D, axis: Vec3, color: Color) {
    val normal = axis.normalized()
    if (normal.length <= 0f) return
    val reference = if (abs(normal.z) < 0.9f) Vec3.Z else Vec3.X
    val u = normal.cross(reference).normalized()
    val v = normal.cross(u)
    val lineStroke = 1.5.dp.toPx()
    for (azimuth in 0 until DIPOLE_AZIMUTHS) {
        val phi = Math.toRadians((azimuth * (360 / DIPOLE_AZIMUTHS)).toDouble())
        val direction = u * cos(phi).toFloat() + v * sin(phi).toFloat()
        for (shell in DipoleShells) {
            scenePath.rewind()
            for (step in 0..DIPOLE_STEPS) {
                val theta = Math.toRadians(step * 180.0 / DIPOLE_STEPS)
                val sinTheta = sin(theta).toFloat()
                val cosTheta = cos(theta).toFloat()
                val radius = shell * sinTheta * sinTheta
                val position = camera.project(direction * (radius * sinTheta) + normal * (radius * cosTheta)).position
                if (step == 0) {
                    scenePath.moveTo(position.x, position.y)
                } else {
                    scenePath.lineTo(position.x, position.y)
                }
            }
            drawSceneStroke(color, lineStroke)
        }
    }
}

private fun DrawScope.drawHead(camera: Camera3D, rotation: Rotation3D, style: SceneStyle) {
    val radius = 0.62f
    val axisX = rotation.apply(Vec3.X)
    val axisY = rotation.apply(Vec3.Y)
    val axisZ = rotation.apply(Vec3.Z)
    drawRing3D(camera, Vec3.Zero, axisX, axisY, radius, style.edgeColor, 2.dp.toPx())
    drawRing3D(camera, Vec3.Zero, axisY, axisZ, radius, style.edgeColor.copy(alpha = 0.7f), 1.5.dp.toPx())
    drawRing3D(camera, Vec3.Zero, axisZ, axisX, radius, style.edgeColor.copy(alpha = 0.7f), 1.5.dp.toPx())

    val noseTip = camera.project(axisY * (radius * 1.35f)).position
    val noseLeft = camera.project(axisY * radius + axisX * -0.14f).position
    val noseRight = camera.project(axisY * radius + axisX * 0.14f).position
    scenePath.rewind()
    scenePath.moveTo(noseTip.x, noseTip.y)
    scenePath.lineTo(noseLeft.x, noseLeft.y)
    scenePath.lineTo(noseRight.x, noseRight.y)
    drawSceneFill(style.accentColor)
    drawCircle(color = style.accentColor, radius = 6.dp.toPx(), center = camera.project(axisX * radius).position)
    drawCircle(color = style.accentColor, radius = 6.dp.toPx(), center = camera.project(axisX * -radius).position)
}

private fun DrawScope.drawTrail(camera: Camera3D, trail: List<Vec3>, color: Color) {
    if (trail.size < 2) return
    trail.forEachIndexed { index, point ->
        if (index == 0) return@forEachIndexed
        val previous = camera.project(trail[index - 1]).position
        val current = camera.project(point).position
        drawLine(
            color = color.copy(alpha = index.toFloat() / trail.size * 0.6f),
            start = previous,
            end = current,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

// Hidden and vendor sensors report fixed-size arrays padded with unused slots, so they get a per-slot readout
private fun sensorVisualType(sensor: SensorInfo, values: List<Float>): SensorVisualType = SensorUtils.getVisualType(sensor.type)
    ?: when {
        values.size >= CHANNEL_STRIP_MIN_VALUES -> SensorVisualType.ChannelStrip
        values.size >= 2 -> SensorVisualType.AxisBars
        else -> SensorVisualType.Gauge
    }

@Composable
private fun SensorVisual(sensor: SensorInfo, values: List<Float>, visualType: SensorVisualType) {
    val peak = rememberSaveable(sensor.id) { mutableFloatStateOf(0f) }
    val observed = values.maxOf { abs(it) }
    SideEffect {
        if (observed > peak.floatValue) peak.floatValue = observed
    }
    val scale = niceCeil(maxOf(peak.floatValue, observed, sensor.resolution))

    when (visualType) {
        SensorVisualType.AxisBars -> SensorAxisBars(values = values, unit = sensor.unit, scale = scale)

        SensorVisualType.Gauge -> SensorGauge(value = values.first(), unit = sensor.unit, rangeMax = scale)

        SensorVisualType.Compass -> SensorCompass(heading = values.first())

        SensorVisualType.Light -> LightVisual(value = values.first(), unit = sensor.unit)

        SensorVisualType.Proximity -> ProximityVisual(
            value = values.first(),
            unit = sensor.unit,
            maximumRange = sensor.maximumRange,
        )

        SensorVisualType.DeviceOrientation -> DeviceOrientationVisual(
            sensorId = sensor.id,
            value = values.first(),
            unit = sensor.unit,
        )

        SensorVisualType.ChannelStrip -> ChannelStripVisual(
            sensorId = sensor.id,
            values = values,
            unit = sensor.unit,
        )

        SensorVisualType.Accelerometer3D,
        SensorVisualType.Gravity3D,
        SensorVisualType.LinearAcceleration3D,
        SensorVisualType.Gyroscope3D,
        SensorVisualType.MagneticField3D,
        SensorVisualType.RotationVector3D,
        SensorVisualType.GameRotationVector3D,
        SensorVisualType.GeomagneticRotationVector3D,
        SensorVisualType.Pose6Dof3D,
        SensorVisualType.HeadTracker3D,
        -> if (values.size >= 3) {
            Sensor3DVisual(visualType = visualType, sensor = sensor, values = values, scale = scale)
        } else {
            SensorAxisBars(values = values, unit = sensor.unit, scale = scale)
        }
    }
}

@Composable
private fun Sensor3DVisual(visualType: SensorVisualType, sensor: SensorInfo, values: List<Float>, scale: Float) {
    when (visualType) {
        SensorVisualType.Accelerometer3D -> AccelerometerVisual(values = values, unit = sensor.unit, scale = scale)

        SensorVisualType.Gravity3D -> GravityVisual(values = values, unit = sensor.unit, scale = scale)

        SensorVisualType.LinearAcceleration3D -> LinearAccelerationVisual(values = values, unit = sensor.unit, scale = scale)

        SensorVisualType.Gyroscope3D -> GyroscopeVisual(values = values, unit = sensor.unit, scale = scale)

        SensorVisualType.MagneticField3D -> MagneticFieldVisual(values = values, unit = sensor.unit, scale = scale)

        SensorVisualType.RotationVector3D -> RotationVectorVisual(sensor = sensor, values = values)

        SensorVisualType.GameRotationVector3D -> GameRotationVectorVisual(sensor = sensor, values = values)

        SensorVisualType.GeomagneticRotationVector3D -> GeomagneticRotationVectorVisual(sensor = sensor, values = values)

        SensorVisualType.Pose6Dof3D -> Pose6DofVisual(sensor = sensor, values = values, scale = scale)

        SensorVisualType.HeadTracker3D -> HeadTrackerVisual(sensor = sensor, values = values)

        SensorVisualType.AxisBars,
        SensorVisualType.Gauge,
        SensorVisualType.Compass,
        SensorVisualType.Light,
        SensorVisualType.Proximity,
        SensorVisualType.DeviceOrientation,
        SensorVisualType.ChannelStrip,
        -> Unit
    }
}

@Composable
private fun SensorAxisBars(values: List<Float>, unit: String, scale: Float) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val barColor = MaterialTheme.colorScheme.primary
    val centerMarkColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        values.forEachIndexed { index, value ->
            val valueState = rememberUpdatedState(value)
            val scaleState = rememberUpdatedState(scale)
            val trackColorState = rememberUpdatedState(trackColor)
            val barColorState = rememberUpdatedState(barColor)
            val centerMarkColorState = rememberUpdatedState(centerMarkColor)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = axisLabel(index, values.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatSensorValue(value, unit),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .drawBehind {
                            val cornerRadius = CornerRadius(size.height / 2f)
                            val centerX = size.width / 2f
                            val currentScale = scaleState.value.takeIf { it > 0f } ?: 1f
                            val fraction = (valueState.value / currentScale).coerceIn(-1f, 1f)
                            val barWidth = abs(fraction) * centerX

                            drawRoundRect(color = trackColorState.value, cornerRadius = cornerRadius)
                            if (barWidth > 0f) {
                                drawRoundRect(
                                    color = barColorState.value,
                                    topLeft = Offset(if (fraction >= 0f) centerX else centerX - barWidth, 0f),
                                    size = Size(barWidth, size.height),
                                    cornerRadius = cornerRadius,
                                )
                            }
                            drawLine(
                                color = centerMarkColorState.value,
                                start = Offset(centerX, 0f),
                                end = Offset(centerX, size.height),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        },
                )
            }
        }

        Text(
            text = "±${formatSensorValue(scale, unit)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.End),
        )
    }
}

@Composable
private fun SensorGauge(value: Float, unit: String, rangeMax: Float) {
    val animatedValue by animateFloatAsState(
        targetValue = value,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "SensorGaugeValue",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val accentColor = MaterialTheme.colorScheme.primary
    val fractionState = rememberUpdatedState(
        (animatedValue / (rangeMax.takeIf { it > 0f } ?: 1f)).coerceIn(0f, 1f),
    )
    val trackColorState = rememberUpdatedState(trackColor)
    val accentColorState = rememberUpdatedState(accentColor)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 20.dp)
                .drawBehind {
                    val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    val center = Offset(size.width / 2f, size.height - stroke.width / 2f)
                    val radius = minOf(center.x, center.y) - stroke.width / 2f
                    val topLeft = Offset(center.x - radius, center.y - radius)
                    val arcSize = Size(radius * 2f, radius * 2f)

                    drawArc(
                        color = trackColorState.value,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke,
                    )
                    drawArc(
                        color = accentColorState.value,
                        startAngle = 180f,
                        sweepAngle = 180f * fractionState.value,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke,
                    )
                },
        )

        Text(
            text = formatSensorValue(animatedValue, unit),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            modifier = Modifier.padding(bottom = 28.dp),
        )
        Text(
            text = "0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.BottomStart),
        )
        Text(
            text = formatSensorValue(rangeMax, unit),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
    }
}

@Composable
private fun SensorCompass(heading: Float) {
    val animatedHeading by animateFloatAsState(
        targetValue = heading,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "SensorCompassHeading",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val accentColor = MaterialTheme.colorScheme.primary
    val labelStyle = MaterialTheme.typography.labelMedium
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val needleColorState = rememberUpdatedState(accentColor)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(168.dp), contentAlignment = Alignment.Center) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val stroke = Stroke(width = 2.dp.toPx())
                        val radius = size.minDimension / 2f - stroke.width
                        val center = Offset(size.width / 2f, size.height / 2f)

                        drawCircle(color = trackColor, radius = radius, style = stroke)
                        for (degree in 0 until 360 step 30) {
                            val angle = Math.toRadians(degree.toDouble())
                            val isMajor = degree % 90 == 0
                            val outer = radius
                            val inner = radius - if (isMajor) 10.dp.toPx() else 6.dp.toPx()
                            drawLine(
                                color = trackColor,
                                start = center + Offset(
                                    (sin(angle) * outer).toFloat(),
                                    (-cos(angle) * outer).toFloat(),
                                ),
                                end = center + Offset(
                                    (sin(angle) * inner).toFloat(),
                                    (-cos(angle) * inner).toFloat(),
                                ),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                    },
            )

            Text(
                text = "N",
                style = labelStyle,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 14.dp),
            )
            Text(
                text = "E",
                style = labelStyle,
                color = labelColor,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp),
            )
            Text(
                text = "S",
                style = labelStyle,
                color = labelColor,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
            )
            Text(
                text = "W",
                style = labelStyle,
                color = labelColor,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 14.dp),
            )

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = animatedHeading }
                    .drawBehind {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawLine(
                            color = needleColorState.value,
                            start = center,
                            end = Offset(center.x, size.height * 0.24f),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(color = needleColorState.value, radius = 4.dp.toPx(), center = center)
                    },
            )
        }
    }
}

@Composable
private fun Sensor3DCanvas(caption: String = "", trailingCaption: String = "", content: DrawScope.(Camera3D, SceneStyle) -> Unit) {
    val labelStyle = MaterialTheme.typography.labelSmall
    val textMeasurer = rememberTextMeasurer()
    val labels = remember(textMeasurer, labelStyle) {
        listOf("X", "Y", "Z", "N", "E", "S", "W").map { textMeasurer.measure(it, labelStyle) }
    }
    val style = SceneStyle(
        axisColors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.tertiary,
        ),
        axisLabels = labels.take(3),
        cardinalLabels = labels.drop(3),
        edgeColor = MaterialTheme.colorScheme.onSurfaceVariant,
        accentColor = MaterialTheme.colorScheme.primary,
    )
    val contentState = rememberUpdatedState(content)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val camera = cameraFor(size)
                        drawAxisGizmo(camera, style)
                        contentState.value.invoke(this, camera, style)
                    },
            )
        }

        if (caption.isNotEmpty() || trailingCaption.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = caption,
                    style = labelStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = trailingCaption,
                    style = labelStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun rememberAnimatedVector(values: List<Float>): Vec3 {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val x by animateFloatAsState(values.getOrElse(0) { 0f }, spec, label = "SensorVectorX")
    val y by animateFloatAsState(values.getOrElse(1) { 0f }, spec, label = "SensorVectorY")
    val z by animateFloatAsState(values.getOrElse(2) { 0f }, spec, label = "SensorVectorZ")
    return Vec3(x, y, z)
}

@Composable
private fun rememberAnimatedRotation(sensor: SensorInfo, values: List<Float>): Rotation3D {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val previous = rememberSaveable(sensor.id) { mutableStateOf(floatArrayOf(0f, 0f, 0f, 1f)) }
    val aligned = toQuaternion(sensor.type, values)?.let { quaternion ->
        val last = previous.value
        val dot = quaternion[0] * last[0] + quaternion[1] * last[1] + quaternion[2] * last[2] + quaternion[3] * last[3]
        if (dot < 0f) floatArrayOf(-quaternion[0], -quaternion[1], -quaternion[2], -quaternion[3]) else quaternion
    }
    SideEffect {
        aligned?.let { quaternion ->
            if (!quaternion.contentEquals(previous.value)) previous.value = quaternion
        }
    }

    val fallback = previous.value
    val x by animateFloatAsState(aligned?.get(0) ?: fallback[0], spec, label = "SensorOrientationX")
    val y by animateFloatAsState(aligned?.get(1) ?: fallback[1], spec, label = "SensorOrientationY")
    val z by animateFloatAsState(aligned?.get(2) ?: fallback[2], spec, label = "SensorOrientationZ")
    val w by animateFloatAsState(aligned?.get(3) ?: fallback[3], spec, label = "SensorOrientationW")
    return rotationFromQuaternion(normalizeQuaternion(x, y, z, w) ?: fallback)
}

@Composable
private fun AccelerometerVisual(values: List<Float>, unit: String, scale: Float) {
    val vector = rememberAnimatedVector(values)
    val vectorState = rememberUpdatedState(vector)
    val scaleState = rememberUpdatedState(scale)

    Sensor3DCanvas(
        caption = "|a| ${formatSensorValue(vector.length, unit)}",
        trailingCaption = "±${formatSensorValue(scale, unit)}",
    ) { camera, style ->
        drawDeviceBox(camera, Rotation3D.Identity, Vec3.Zero, style)
        val tip = scaledVector(vectorState.value, scaleState.value)
        drawComponentGuides(camera, tip, style.edgeColor.copy(alpha = 0.6f))
        drawVectorArrow(camera, tip, style.accentColor)
    }
}

@Composable
private fun GravityVisual(values: List<Float>, unit: String, scale: Float) {
    val vector = rememberAnimatedVector(values)
    val vectorState = rememberUpdatedState(vector)
    val scaleState = rememberUpdatedState(scale)

    Sensor3DCanvas(
        caption = "|g| ${formatSensorValue(vector.length, unit)}",
        trailingCaption = "±${formatSensorValue(scale, unit)}",
    ) { camera, style ->
        val gravity = vectorState.value
        val pull = scaledVector(gravity, scaleState.value).length
        drawGroundPlane(camera, height = -0.95f, radius = 1f, color = style.edgeColor.copy(alpha = 0.5f))
        drawDeviceBox(camera, rotationBetween(gravity, Vec3.Z), Vec3.Zero, style)
        drawVectorArrow(camera, Vec3(0f, 0f, -pull), style.accentColor)
    }
}

@Composable
private fun LinearAccelerationVisual(values: List<Float>, unit: String, scale: Float) {
    val vector = rememberAnimatedVector(values)
    val vectorState = rememberUpdatedState(vector)
    val scaleState = rememberUpdatedState(scale)
    val tip = scaledVector(vector, scale)
    val trail = remember { mutableStateOf(listOf<Vec3>()) }
    SideEffect {
        if (trail.value.lastOrNull() != tip) {
            trail.value = (trail.value + tip).takeLast(TRAIL_LENGTH)
        }
    }
    val trailState = rememberUpdatedState(trail.value)

    Sensor3DCanvas(
        caption = "|a| ${formatSensorValue(vector.length, unit)}",
        trailingCaption = "±${formatSensorValue(scale, unit)}",
    ) { camera, style ->
        drawDeviceBox(camera, Rotation3D.Identity, Vec3.Zero, style)
        drawTrail(camera, trailState.value, style.accentColor)
        drawVectorArrow(camera, scaledVector(vectorState.value, scaleState.value), style.accentColor)
    }
}

@Composable
private fun GyroscopeVisual(values: List<Float>, unit: String, scale: Float) {
    val vector = rememberAnimatedVector(values)
    val vectorState = rememberUpdatedState(vector)
    val scaleState = rememberUpdatedState(scale)

    Sensor3DCanvas(
        caption = "|ω| ${formatSensorValue(vector.length, unit)}",
        trailingCaption = "±${formatSensorValue(scale, unit)}",
    ) { camera, style ->
        val currentScale = scaleState.value.takeIf { it > 0f } ?: 1f
        val angular = vectorState.value
        drawGimbalRing(camera, Vec3.Y, Vec3.Z, angular.x / currentScale, style.axisColors[0], style.edgeColor)
        drawGimbalRing(camera, Vec3.Z, Vec3.X, angular.y / currentScale, style.axisColors[1], style.edgeColor)
        drawGimbalRing(camera, Vec3.X, Vec3.Y, angular.z / currentScale, style.axisColors[2], style.edgeColor)
    }
}

@Composable
private fun MagneticFieldVisual(values: List<Float>, unit: String, scale: Float) {
    val vector = rememberAnimatedVector(values)
    val vectorState = rememberUpdatedState(vector)
    val scaleState = rememberUpdatedState(scale)

    Sensor3DCanvas(
        caption = "|B| ${formatSensorValue(vector.length, unit)}",
        trailingCaption = "±${formatSensorValue(scale, unit)}",
    ) { camera, style ->
        val tip = scaledVector(vectorState.value, scaleState.value)
        drawDipoleLines(camera, tip, style.axisColors[2].copy(alpha = 0.8f))
        drawVectorArrow(camera, tip, style.accentColor)
    }
}

@Composable
private fun RotationVectorVisual(sensor: SensorInfo, values: List<Float>) {
    val rotation = rememberAnimatedRotation(sensor, values)
    val rotationState = rememberUpdatedState(rotation)

    Sensor3DCanvas { camera, style ->
        drawCompassRing(camera, style)
        drawDeviceBox(camera, rotationState.value, Vec3.Zero, style)
    }
}

@Composable
private fun GameRotationVectorVisual(sensor: SensorInfo, values: List<Float>) {
    val rotation = rememberAnimatedRotation(sensor, values)
    val rotationState = rememberUpdatedState(rotation)

    Sensor3DCanvas { camera, style ->
        drawRing3D(
            camera = camera,
            center = Vec3.Zero,
            u = Vec3.X,
            v = Vec3.Y,
            radius = 1.05f,
            color = style.edgeColor.copy(alpha = 0.6f),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())),
        )
        drawDeviceBox(camera, rotationState.value, Vec3.Zero, style)
    }
}

@Composable
private fun GeomagneticRotationVectorVisual(sensor: SensorInfo, values: List<Float>) {
    val rotation = rememberAnimatedRotation(sensor, values)
    val rotationState = rememberUpdatedState(rotation)

    Sensor3DCanvas { camera, style ->
        drawCompassRing(camera, style)
        drawMagneticNeedle(camera, style.axisColors[2])
        drawDeviceBox(camera, rotationState.value, Vec3.Zero, style)
    }
}

@Composable
private fun Pose6DofVisual(sensor: SensorInfo, values: List<Float>, scale: Float) {
    val rotation = rememberAnimatedRotation(sensor, values)
    val translation = rememberAnimatedVector(values.drop(4))
    val rotationState = rememberUpdatedState(rotation)
    val translationState = rememberUpdatedState(translation)
    val scaleState = rememberUpdatedState(scale)

    Sensor3DCanvas(
        caption = "|t| ${formatSensorValue(translation.length, sensor.unit)}",
        trailingCaption = "±${formatSensorValue(scale, sensor.unit)}",
    ) { camera, style ->
        val offset = scaledVector(translationState.value, scaleState.value) * 0.8f
        drawDeviceBox(camera, Rotation3D.Identity, Vec3.Zero, style, alpha = 0.35f)
        drawLine(
            color = style.accentColor.copy(alpha = 0.7f),
            start = camera.center,
            end = camera.project(offset).position,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawDeviceBox(camera, rotationState.value, offset, style)
    }
}

@Composable
private fun HeadTrackerVisual(sensor: SensorInfo, values: List<Float>) {
    val rotation = rememberAnimatedRotation(sensor, values)
    val rotationState = rememberUpdatedState(rotation)

    Sensor3DCanvas { camera, style ->
        drawHead(camera, rotationState.value, style)
    }
}

private const val LIGHT_MIN_LUX = 0.1f
private const val LIGHT_MAX_LUX = 100_000f
private const val LIGHT_DECADES = 6

private fun lightFraction(lux: Float): Float {
    if (lux <= 0f || !lux.isFinite()) return 0f
    val lowest = log10(LIGHT_MIN_LUX.toDouble())
    val highest = log10(LIGHT_MAX_LUX.toDouble())
    return ((log10(lux.toDouble()) - lowest) / (highest - lowest)).toFloat().coerceIn(0f, 1f)
}

@Composable
private fun LightVisual(value: Float, unit: String) {
    val animated by animateFloatAsState(
        targetValue = value,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "SensorLightValue",
    )
    val fractionState = rememberUpdatedState(lightFraction(animated))
    val accentColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val edgeColor = MaterialTheme.colorScheme.onSurfaceVariant
    val labelStyle = MaterialTheme.typography.labelSmall
    val textMeasurer = rememberTextMeasurer()

    val levelLabel = when {
        animated < 1f -> stringResource(R.string.sensors_light_level_dark)
        animated < 50f -> stringResource(R.string.sensors_light_level_dim)
        animated < 1_000f -> stringResource(R.string.sensors_light_level_indoor)
        animated < 20_000f -> stringResource(R.string.sensors_light_level_shade)
        else -> stringResource(R.string.sensors_light_level_sun)
    }
    val markerLabels = listOf(
        stringResource(R.string.sensors_light_level_dark),
        stringResource(R.string.sensors_light_level_dim),
        stringResource(R.string.sensors_light_level_shade),
        stringResource(R.string.sensors_light_level_sun),
    )
    val tickLabels = listOf("0.1", "10", "1,000", "100,000")
    val measuredLabels = remember(textMeasurer, labelStyle, markerLabels, tickLabels) {
        (tickLabels + markerLabels).map { textMeasurer.measure(it, labelStyle) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val current = fractionState.value
                        val sourceCenter = Offset(size.width / 2f, 44.dp.toPx())
                        val sourceRadius = 12.dp.toPx() + 8.dp.toPx() * current
                        val sensorCenter = Offset(size.width / 2f, size.height - 18.dp.toPx())
                        val sensorHalfWidth = 48.dp.toPx()

                        for (index in -2..2) {
                            drawLine(
                                color = accentColor.copy(alpha = 0.15f + 0.6f * current),
                                start = Offset(sourceCenter.x + index * 4.dp.toPx(), sourceCenter.y + sourceRadius),
                                end = Offset(sensorCenter.x + index * sensorHalfWidth * 0.35f, sensorCenter.y - 12.dp.toPx()),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        drawCircle(
                            color = accentColor.copy(alpha = 0.08f + 0.14f * current),
                            radius = sourceRadius * 2.1f,
                            center = sourceCenter,
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = 0.12f + 0.2f * current),
                            radius = sourceRadius * 1.5f,
                            center = sourceCenter,
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = 0.35f + 0.65f * current),
                            radius = sourceRadius,
                            center = sourceCenter,
                        )

                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(sensorCenter.x - sensorHalfWidth, sensorCenter.y - 12.dp.toPx()),
                            size = Size(sensorHalfWidth * 2f, 24.dp.toPx()),
                            cornerRadius = CornerRadius(12.dp.toPx()),
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = 0.25f + 0.75f * current),
                            radius = 7.dp.toPx(),
                            center = sensorCenter,
                        )
                        drawCircle(
                            color = edgeColor,
                            radius = 7.dp.toPx(),
                            center = sensorCenter,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                    },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatSensorValue(animated, unit),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
            )
            Text(
                text = levelLabel,
                style = MaterialTheme.typography.labelLarge,
                color = edgeColor,
            )
        }

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .drawBehind {
                    val barTop = 18.dp.toPx()
                    val barHeight = 8.dp.toPx()
                    val barWidth = size.width
                    val cornerRadius = CornerRadius(barHeight / 2f)
                    val current = fractionState.value

                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(0f, barTop),
                        size = Size(barWidth, barHeight),
                        cornerRadius = cornerRadius,
                    )
                    val fillWidth = barWidth * current
                    if (fillWidth > 0f) {
                        drawRoundRect(
                            color = accentColor,
                            topLeft = Offset(0f, barTop),
                            size = Size(fillWidth, barHeight),
                            cornerRadius = cornerRadius,
                        )
                    }

                    for (decade in 0..LIGHT_DECADES) {
                        val x = barWidth * decade / LIGHT_DECADES
                        drawLine(
                            color = edgeColor.copy(alpha = 0.6f),
                            start = Offset(x, barTop + barHeight + 2.dp.toPx()),
                            end = Offset(x, barTop + barHeight + 6.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    drawCircle(
                        color = accentColor,
                        radius = 6.dp.toPx(),
                        center = Offset(fillWidth, barTop + barHeight / 2f),
                    )

                    val positions = listOf(0f, 2f / LIGHT_DECADES, 4f / LIGHT_DECADES, 1f)
                    positions.forEachIndexed { index, position ->
                        val x = barWidth * position
                        val tick = measuredLabels[index]
                        val marker = measuredLabels[index + tickLabels.size]
                        val tickLeft = when (index) {
                            0 -> x
                            positions.lastIndex -> x - tick.size.width
                            else -> x - tick.size.width / 2f
                        }
                        val markerLeft = when (index) {
                            0 -> x
                            positions.lastIndex -> x - marker.size.width
                            else -> x - marker.size.width / 2f
                        }
                        drawText(textLayoutResult = tick, color = edgeColor, topLeft = Offset(tickLeft, 0f))
                        drawText(
                            textLayoutResult = marker,
                            color = edgeColor,
                            topLeft = Offset(markerLeft, barTop + barHeight + 8.dp.toPx()),
                        )
                    }
                },
        )
    }
}

private const val PROXIMITY_FALLBACK_RANGE = 5f
private const val PROXIMITY_NEAR_RATIO = 0.99f

private fun proximityRange(maximumRange: Float): Float =
    if (maximumRange > 0f && maximumRange.isFinite()) maximumRange else PROXIMITY_FALLBACK_RANGE

@Composable
private fun ProximityVisual(value: Float, unit: String, maximumRange: Float) {
    val rangeMax = proximityRange(maximumRange)
    val isNear = value < rangeMax * PROXIMITY_NEAR_RATIO
    val animatedValue by animateFloatAsState(
        targetValue = value.coerceIn(0f, rangeMax),
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "SensorProximityValue",
    )
    val fractionState = rememberUpdatedState(animatedValue / rangeMax)
    val accentColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val edgeColor = MaterialTheme.colorScheme.onSurfaceVariant
    val labelStyle = MaterialTheme.typography.labelSmall
    val textMeasurer = rememberTextMeasurer()
    val rangeLabels = remember(textMeasurer, labelStyle, rangeMax, unit) {
        listOf("0", formatSensorValue(rangeMax, unit)).map { textMeasurer.measure(it, labelStyle) }
    }
    val stateLabel = if (isNear) {
        stringResource(R.string.sensors_proximity_near)
    } else {
        stringResource(R.string.sensors_proximity_far)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val fraction = fractionState.value
                        val nearness = 1f - fraction
                        val centerX = size.width / 2f
                        val phoneWidth = minOf(size.width * 0.56f, 148.dp.toPx())
                        val phoneHeight = 26.dp.toPx()
                        val phoneTop = size.height - phoneHeight
                        val objectRadius = 18.dp.toPx()
                        val maxGap = (phoneTop - objectRadius * 2f - 8.dp.toPx()).coerceAtLeast(0f)
                        val objectCenter = Offset(centerX, phoneTop - maxGap * fraction - objectRadius)
                        val objectBottom = objectCenter.y + objectRadius
                        val lensHalfWidth = 6.dp.toPx()
                        val spread = 20.dp.toPx() + 18.dp.toPx() * fraction

                        scenePath.rewind()
                        scenePath.moveTo(centerX - lensHalfWidth, phoneTop)
                        scenePath.lineTo(centerX - spread, objectBottom)
                        scenePath.lineTo(centerX + spread, objectBottom)
                        scenePath.lineTo(centerX + lensHalfWidth, phoneTop)
                        drawSceneFill(accentColor.copy(alpha = 0.10f + 0.22f * nearness))

                        drawCircle(
                            color = accentColor.copy(alpha = 0.30f * nearness),
                            radius = objectRadius + 6.dp.toPx() + 10.dp.toPx() * nearness,
                            center = objectCenter,
                        )
                        drawCircle(color = trackColor, radius = objectRadius, center = objectCenter)
                        drawCircle(
                            color = edgeColor,
                            radius = objectRadius,
                            center = objectCenter,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )

                        val phoneTopLeft = Offset(centerX - phoneWidth / 2f, phoneTop)
                        val phoneSize = Size(phoneWidth, phoneHeight)
                        val phoneCorner = CornerRadius(10.dp.toPx())
                        drawRoundRect(
                            color = trackColor,
                            topLeft = phoneTopLeft,
                            size = phoneSize,
                            cornerRadius = phoneCorner,
                        )
                        drawRoundRect(
                            color = edgeColor,
                            topLeft = phoneTopLeft,
                            size = phoneSize,
                            cornerRadius = phoneCorner,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                        drawRoundRect(
                            color = accentColor.copy(alpha = 0.35f + 0.65f * nearness),
                            topLeft = Offset(centerX - lensHalfWidth, phoneTop - 3.dp.toPx()),
                            size = Size(lensHalfWidth * 2f, 6.dp.toPx()),
                            cornerRadius = CornerRadius(3.dp.toPx()),
                        )
                    },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatSensorValue(value, unit),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
            )
            Text(
                text = stateLabel,
                style = MaterialTheme.typography.labelLarge,
                color = if (isNear) accentColor else edgeColor,
            )
        }

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .drawBehind {
                    val barTop = 6.dp.toPx()
                    val barHeight = 8.dp.toPx()
                    val barWidth = size.width
                    val cornerRadius = CornerRadius(barHeight / 2f)
                    val fillWidth = barWidth * fractionState.value

                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(0f, barTop),
                        size = Size(barWidth, barHeight),
                        cornerRadius = cornerRadius,
                    )
                    if (fillWidth > 0f) {
                        drawRoundRect(
                            color = accentColor,
                            topLeft = Offset(0f, barTop),
                            size = Size(fillWidth, barHeight),
                            cornerRadius = cornerRadius,
                        )
                    }
                    drawCircle(
                        color = accentColor,
                        radius = 6.dp.toPx(),
                        center = Offset(fillWidth, barTop + barHeight / 2f),
                    )

                    val labelTop = barTop + barHeight + 8.dp.toPx()
                    drawText(textLayoutResult = rangeLabels[0], color = edgeColor, topLeft = Offset(0f, labelTop))
                    drawText(
                        textLayoutResult = rangeLabels[1],
                        color = edgeColor,
                        topLeft = Offset(barWidth - rangeLabels[1].size.width, labelTop),
                    )
                },
        )
    }
}

private const val DEVICE_ORIENTATION_STATES = 4
private const val DEVICE_ORIENTATION_HISTORY = 8
private const val DEVICE_ORIENTATION_GLYPH_RATIO = 0.48f

private fun deviceOrientationState(value: Float): Int =
    if (value.isFinite() && value >= 0f && value < DEVICE_ORIENTATION_STATES) value.toInt() else -1

private fun deviceOrientationAngle(state: Int): Float = -90f * state

// Rotating the device recreates the activity, so the state history must outlive the composition
private val deviceOrientationHistorySaver = Saver<SnapshotStateList<Int>, IntArray>(
    save = { history -> history.toIntArray() },
    restore = { saved -> mutableStateListOf(*saved.toTypedArray()) },
)

@Composable
private fun DeviceOrientationVisual(sensorId: Int, value: Float, unit: String) {
    val state = deviceOrientationState(value)
    val isKnown = state >= 0
    val accentColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val edgeColor = MaterialTheme.colorScheme.onSurfaceVariant

    val stateName = when (state) {
        0 -> stringResource(R.string.sensors_orientation_portrait)
        1 -> stringResource(R.string.sensors_orientation_landscape)
        2 -> stringResource(R.string.sensors_orientation_reverse_portrait)
        3 -> stringResource(R.string.sensors_orientation_reverse_landscape)
        else -> stringResource(R.string.sensors_orientation_undetermined)
    }

    val lastKnownAngle = rememberSaveable(sensorId) { mutableFloatStateOf(0f) }
    SideEffect {
        if (isKnown) lastKnownAngle.floatValue = deviceOrientationAngle(state)
    }
    val animatedAngle by animateFloatAsState(
        targetValue = if (isKnown) deviceOrientationAngle(state) else lastKnownAngle.floatValue,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "SensorDeviceOrientationAngle",
    )

    val history = rememberSaveable(sensorId, saver = deviceOrientationHistorySaver) { mutableStateListOf<Int>() }
    LaunchedEffect(state) {
        if (history.lastOrNull() != state) {
            history.add(state)
            if (history.size > DEVICE_ORIENTATION_HISTORY) history.removeAt(0)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val glyphHeight = 84.dp.toPx()
                        val glyphWidth = glyphHeight * DEVICE_ORIENTATION_GLYPH_RATIO
                        val detentRadius = glyphHeight / 2f + 16.dp.toPx()

                        drawRoundRect(
                            color = trackColor.copy(alpha = 0.55f),
                            topLeft = Offset(center.x - glyphWidth / 2f, center.y - glyphHeight / 2f),
                            size = Size(glyphWidth, glyphHeight),
                            cornerRadius = CornerRadius(10.dp.toPx()),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 8.dp.toPx())),
                            ),
                        )

                        for (detent in 0 until DEVICE_ORIENTATION_STATES) {
                            val angle = Math.toRadians(deviceOrientationAngle(detent).toDouble())
                            drawCircle(
                                color = if (detent == state) accentColor else trackColor,
                                radius = if (detent == state) 5.dp.toPx() else 3.5.dp.toPx(),
                                center = center + Offset(
                                    (sin(angle) * detentRadius).toFloat(),
                                    (-cos(angle) * detentRadius).toFloat(),
                                ),
                            )
                        }
                    },
            )

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = animatedAngle
                        alpha = if (isKnown) 1f else 0.45f
                    }
                    .drawBehind {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val glyphHeight = 84.dp.toPx()
                        val glyphWidth = glyphHeight * DEVICE_ORIENTATION_GLYPH_RATIO
                        val topLeft = Offset(center.x - glyphWidth / 2f, center.y - glyphHeight / 2f)
                        val glyphSize = Size(glyphWidth, glyphHeight)
                        val glyphCorner = CornerRadius(10.dp.toPx())

                        drawRoundRect(color = trackColor, topLeft = topLeft, size = glyphSize, cornerRadius = glyphCorner)
                        drawRoundRect(
                            color = edgeColor,
                            topLeft = topLeft,
                            size = glyphSize,
                            cornerRadius = glyphCorner,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )

                        val earpieceY = topLeft.y + 9.dp.toPx()
                        drawLine(
                            color = accentColor,
                            start = Offset(center.x - 9.dp.toPx(), earpieceY),
                            end = Offset(center.x + 9.dp.toPx(), earpieceY),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = accentColor,
                            radius = 2.5.dp.toPx(),
                            center = Offset(center.x + 15.dp.toPx(), earpieceY),
                        )
                    },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stateName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (isKnown) accentColor else edgeColor,
            )
            Text(
                text = formatSensorValue(value, unit),
                style = MaterialTheme.typography.labelLarge,
                color = edgeColor,
            )
        }

        if (history.size > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.sensors_orientation_recent),
                    style = MaterialTheme.typography.labelSmall,
                    color = edgeColor,
                )
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .drawBehind {
                            val slotWidth = size.width / DEVICE_ORIENTATION_HISTORY
                            val glyphHeight = 24.dp.toPx()
                            val glyphWidth = glyphHeight * DEVICE_ORIENTATION_GLYPH_RATIO

                            history.forEachIndexed { index, recorded ->
                                val center = Offset(slotWidth * (index + 0.5f), size.height / 2f)
                                if (recorded < 0) {
                                    drawCircle(color = trackColor, radius = 4.dp.toPx(), center = center)
                                } else {
                                    val isLatest = index == history.lastIndex
                                    val color = if (isLatest) accentColor else edgeColor
                                    rotate(degrees = deviceOrientationAngle(recorded), pivot = center) {
                                        val topLeft = Offset(center.x - glyphWidth / 2f, center.y - glyphHeight / 2f)
                                        drawRoundRect(
                                            color = color,
                                            topLeft = topLeft,
                                            size = Size(glyphWidth, glyphHeight),
                                            cornerRadius = CornerRadius(5.dp.toPx()),
                                            style = Stroke(width = if (isLatest) 2.5.dp.toPx() else 1.5.dp.toPx()),
                                        )
                                        drawLine(
                                            color = color,
                                            start = Offset(center.x - 3.dp.toPx(), topLeft.y + 4.5.dp.toPx()),
                                            end = Offset(center.x + 3.dp.toPx(), topLeft.y + 4.5.dp.toPx()),
                                            strokeWidth = 1.5.dp.toPx(),
                                            cap = StrokeCap.Round,
                                        )
                                    }
                                }
                            }
                        },
                )
            }
        }
    }
}

private const val CHANNEL_STRIP_MIN_VALUES = 5
private const val CHANNEL_TRACE_SAMPLES = 48
private const val CHANNEL_TRACE_DIVISIONS = 4

private class ChannelTrace(val slotCount: Int) {
    val head = mutableIntStateOf(0)
    val filled = mutableIntStateOf(0)
    val mins = FloatArray(slotCount)
    val maxes = FloatArray(slotCount)
    val varied = BooleanArray(slotCount)
    val samples = Array(slotCount) { FloatArray(CHANNEL_TRACE_SAMPLES) }

    fun record(values: List<Float>) {
        val previous = (head.value - 1 + CHANNEL_TRACE_SAMPLES) % CHANNEL_TRACE_SAMPLES
        for (slot in 0 until slotCount) {
            val value = values.getOrElse(slot) { 0f }
            if (filled.value > 0 && samples[slot][previous] != value) varied[slot] = true
            samples[slot][head.value] = value
            if (filled.value == 0 || value < mins[slot]) mins[slot] = value
            if (filled.value == 0 || value > maxes[slot]) maxes[slot] = value
        }
        head.value = (head.value + 1) % CHANNEL_TRACE_SAMPLES
        if (filled.value < CHANNEL_TRACE_SAMPLES) filled.value++
    }

    fun sample(slot: Int, order: Int): Float = samples[slot][
        (head.value - filled.value + order + CHANNEL_TRACE_SAMPLES) %
            CHANNEL_TRACE_SAMPLES,
    ]

    fun reports(slot: Int): Boolean = (0 until filled.value).any { sample(slot, it) != 0f }
}

// Rotating the device recreates the activity, and a trace that restarts on every rotation reads as noise
private val channelTraceSaver = Saver<ChannelTrace, FloatArray>(
    save = { trace ->
        val window = trace.slotCount * CHANNEL_TRACE_SAMPLES
        FloatArray(2 + trace.slotCount * (CHANNEL_TRACE_SAMPLES + 3)).also { flat ->
            flat[0] = trace.head.value.toFloat()
            flat[1] = trace.filled.value.toFloat()
            for (slot in 0 until trace.slotCount) {
                trace.samples[slot].copyInto(flat, 2 + slot * CHANNEL_TRACE_SAMPLES)
                val tail = 2 + window + slot
                flat[tail] = trace.mins[slot]
                flat[tail + trace.slotCount] = trace.maxes[slot]
                flat[tail + trace.slotCount * 2] = if (trace.varied[slot]) 1f else 0f
            }
        }
    },
    restore = { flat ->
        val slotCount = (flat.size - 2) / (CHANNEL_TRACE_SAMPLES + 3)
        val window = slotCount * CHANNEL_TRACE_SAMPLES
        ChannelTrace(slotCount).apply {
            head.value = flat[0].toInt()
            filled.value = flat[1].toInt()
            for (slot in 0 until slotCount) {
                val base = 2 + slot * CHANNEL_TRACE_SAMPLES
                flat.copyInto(samples[slot], 0, base, base + CHANNEL_TRACE_SAMPLES)
                val tail = 2 + window + slot
                mins[slot] = flat[tail]
                maxes[slot] = flat[tail + slotCount]
                varied[slot] = flat[tail + slotCount * 2] > 0f
            }
        }
    },
)

private fun formatChannelValue(value: Float, unit: String): String {
    val formatted = String.format(Locale.US, "%,.2f", value)
    return if (unit.isEmpty()) formatted else "$formatted $unit"
}

private fun formatSlotRanges(slots: List<Int>): String {
    val parts = mutableListOf<String>()
    var start = slots.first()
    var end = start
    for (slot in slots.drop(1)) {
        if (slot == end + 1) {
            end = slot
        } else {
            parts += if (start == end) "${start + 1}" else "${start + 1}–${end + 1}"
            start = slot
            end = slot
        }
    }
    parts += if (start == end) "${start + 1}" else "${start + 1}–${end + 1}"
    return parts.joinToString(", ")
}

@Composable
private fun ChannelStripVisual(sensorId: Int, values: List<Float>, unit: String) {
    val trace = rememberSaveable(sensorId, saver = channelTraceSaver) { ChannelTrace(values.size) }
    SideEffect { trace.record(values) }
    if (trace.filled.value < 2) return

    val reported = (0 until values.size).filter { it < trace.slotCount && trace.reports(it) }.toSet()
    val changingSlots = reported.filter { trace.varied[it] }
    val steadySlots = reported.filterNot { changingSlots.contains(it) }
    val silentSlots = (0 until values.size).filterNot { reported.contains(it) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (changingSlots.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.sensors_channel_changing, changingSlots.size),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                changingSlots.forEach { slot ->
                    ChannelLane(slot = slot, value = values[slot], unit = unit, trace = trace)
                }
            }
        }

        if (steadySlots.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.sensors_channel_steady, steadySlots.size),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    steadySlots.forEach { slot ->
                        BadgeChip(
                            text = "${slot + 1} · ${formatChannelValue(values[slot], unit)}",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (silentSlots.isNotEmpty()) {
            Text(
                text = stringResource(R.string.sensors_channel_silent_note, formatSlotRanges(silentSlots)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun ChannelLane(slot: Int, value: Float, unit: String, trace: ChannelTrace) {
    val accentColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val edgeColor = MaterialTheme.colorScheme.onSurfaceVariant
    val filledState = rememberUpdatedState(trace.filled.value)
    val lowestState = rememberUpdatedState(trace.mins[slot])
    val highestState = rememberUpdatedState(trace.maxes[slot])
    val tracePath = remember { Path() }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.sensors_channel_slot, slot + 1),
                style = MaterialTheme.typography.labelMedium,
                color = edgeColor,
            )
            Text(
                text = formatChannelValue(value, unit),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .drawWithCache {
                    val inset = 4.dp.toPx()
                    val margin = 6.dp.toPx()
                    val laneWidth = size.width - inset * 2f
                    val traceHeight = size.height - margin * 2f
                    val step = laneWidth / (CHANNEL_TRACE_SAMPLES - 1)
                    val trackCorner = CornerRadius(8.dp.toPx())
                    val gridStrokeWidth = 1.dp.toPx()
                    val zeroLineEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 6.dp.toPx()))
                    val traceStroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val dotRadius = 3.dp.toPx()

                    onDrawBehind {
                        val count = filledState.value
                        val lowest = lowestState.value
                        val highest = highestState.value
                        val span = if (highest > lowest) highest - lowest else 1f

                        fun pointAt(order: Int): Offset {
                            val fraction = ((trace.sample(slot, order) - lowest) / span).coerceIn(0f, 1f)
                            return Offset(inset + step * order, size.height - margin - fraction * traceHeight)
                        }

                        drawRoundRect(color = trackColor.copy(alpha = 0.45f), cornerRadius = trackCorner)

                        for (division in 1 until CHANNEL_TRACE_DIVISIONS) {
                            val x = inset + laneWidth * division / CHANNEL_TRACE_DIVISIONS
                            drawLine(
                                color = edgeColor.copy(alpha = 0.12f),
                                start = Offset(x, margin),
                                end = Offset(x, size.height - margin),
                                strokeWidth = gridStrokeWidth,
                            )
                        }

                        if (lowest < 0f && highest > 0f) {
                            val zeroY = size.height - margin - (-lowest / span).coerceIn(0f, 1f) * traceHeight
                            drawLine(
                                color = edgeColor.copy(alpha = 0.35f),
                                start = Offset(inset, zeroY),
                                end = Offset(size.width - inset, zeroY),
                                strokeWidth = gridStrokeWidth,
                                pathEffect = zeroLineEffect,
                            )
                        }

                        if (count == 0) return@onDrawBehind

                        tracePath.rewind()
                        tracePath.moveTo(pointAt(0).x, pointAt(0).y)
                        for (order in 1 until count) {
                            val point = pointAt(order)
                            tracePath.lineTo(point.x, point.y)
                        }
                        drawPath(
                            path = tracePath,
                            color = accentColor,
                            style = traceStroke,
                        )
                        drawCircle(color = accentColor, radius = dotRadius, center = pointAt(count - 1))
                    }
                },
        )
    }
}
