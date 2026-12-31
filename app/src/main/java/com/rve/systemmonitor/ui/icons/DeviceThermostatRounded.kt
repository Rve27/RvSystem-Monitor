package com.rve.systemmonitor.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
val DeviceThermostatRounded: ImageVector
    get() {
        if (deviceThermostatRounded != null) {
            return deviceThermostatRounded!!
        }
        deviceThermostatRounded =
            ImageVector.Builder(
                name = "Device Thermostat Rounded",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.NonZero,
                    ) {
                        moveTo(8.46f, 20.54f)
                        quadTo(7f, 19.08f, 7f, 17f)
                        quadTo(7f, 15.8f, 7.53f, 14.76f)
                        reflectiveQuadTo(9f, 13f)
                        verticalLineTo(5f)
                        quadTo(9f, 3.75f, 9.88f, 2.88f)
                        reflectiveQuadTo(12f, 2f)
                        reflectiveQuadToRelative(2.13f, 0.88f)
                        reflectiveQuadTo(15f, 5f)
                        verticalLineToRelative(8f)
                        quadToRelative(0.95f, 0.72f, 1.48f, 1.76f)
                        reflectiveQuadTo(17f, 17f)
                        quadToRelative(0f, 2.07f, -1.46f, 3.54f)
                        reflectiveQuadTo(12f, 22f)
                        quadTo(9.93f, 22f, 8.46f, 20.54f)
                        close()
                        moveTo(11f, 11f)
                        horizontalLineToRelative(2f)
                        verticalLineTo(10f)
                        horizontalLineTo(12f)
                        verticalLineTo(9f)
                        horizontalLineToRelative(1f)
                        verticalLineTo(7f)
                        horizontalLineTo(12f)
                        verticalLineTo(6f)
                        horizontalLineToRelative(1f)
                        verticalLineTo(5f)
                        quadTo(13f, 4.57f, 12.71f, 4.29f)
                        reflectiveQuadTo(12f, 4f)
                        reflectiveQuadTo(11.29f, 4.29f)
                        reflectiveQuadTo(11f, 5f)
                        verticalLineToRelative(6f)
                        close()
                    }
                }
                .build()
        return deviceThermostatRounded!!
    }

private var deviceThermostatRounded: ImageVector? = null
