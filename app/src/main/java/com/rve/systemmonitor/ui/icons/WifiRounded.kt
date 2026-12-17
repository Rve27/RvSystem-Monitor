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
val WifiRounded: ImageVector
    get() {
        if (wifiRounded != null) {
            return wifiRounded!!
        }
        wifiRounded =
            ImageVector.Builder(
                name = "Wifi Rounded",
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
                        moveTo(10.23f, 20.27f)
                        quadTo(9.5f, 19.55f, 9.5f, 18.5f)
                        reflectiveQuadToRelative(0.73f, -1.77f)
                        reflectiveQuadTo(12f, 16f)
                        reflectiveQuadToRelative(1.78f, 0.73f)
                        reflectiveQuadTo(14.5f, 18.5f)
                        reflectiveQuadToRelative(-0.72f, 1.77f)
                        reflectiveQuadTo(12f, 21f)
                        reflectiveQuadTo(10.23f, 20.27f)
                        close()
                        moveTo(15.56f, 10.6f)
                        quadToRelative(1.69f, 0.6f, 3.06f, 1.65f)
                        quadToRelative(0.5f, 0.38f, 0.51f, 0.99f)
                        reflectiveQuadTo(18.7f, 14.3f)
                        quadToRelative(-0.42f, 0.43f, -1.05f, 0.44f)
                        reflectiveQuadTo(16.53f, 14.4f)
                        quadToRelative(-0.95f, -0.65f, -2.1f, -1.02f)
                        reflectiveQuadTo(12f, 13f)
                        reflectiveQuadTo(9.58f, 13.38f)
                        reflectiveQuadTo(7.48f, 14.4f)
                        quadToRelative(-0.5f, 0.35f, -1.13f, 0.33f)
                        reflectiveQuadTo(5.3f, 14.27f)
                        quadTo(4.88f, 13.83f, 4.88f, 13.21f)
                        reflectiveQuadToRelative(0.5f, -0.99f)
                        quadTo(6.75f, 11.18f, 8.44f, 10.59f)
                        reflectiveQuadTo(12f, 10f)
                        reflectiveQuadToRelative(3.56f, 0.6f)
                        close()
                        moveTo(17.89f, 5.02f)
                        quadToRelative(2.76f, 1.03f, 4.96f, 2.9f)
                        quadToRelative(0.5f, 0.42f, 0.52f, 1.05f)
                        reflectiveQuadToRelative(-0.42f, 1.07f)
                        quadToRelative(-0.43f, 0.43f, -1.05f, 0.44f)
                        reflectiveQuadTo(20.78f, 10.1f)
                        quadTo(18.98f, 8.63f, 16.74f, 7.81f)
                        reflectiveQuadTo(12f, 7f)
                        reflectiveQuadTo(7.26f, 7.81f)
                        reflectiveQuadTo(3.23f, 10.1f)
                        quadTo(2.73f, 10.5f, 2.1f, 10.49f)
                        quadTo(1.48f, 10.48f, 1.05f, 10.05f)
                        quadTo(0.6f, 9.6f, 0.63f, 8.98f)
                        reflectiveQuadTo(1.15f, 7.93f)
                        quadTo(3.35f, 6.05f, 6.11f, 5.02f)
                        reflectiveQuadTo(12f, 4f)
                        reflectiveQuadToRelative(5.89f, 1.02f)
                        close()
                    }
                }
                .build()
        return wifiRounded!!
    }

private var wifiRounded: ImageVector? = null
