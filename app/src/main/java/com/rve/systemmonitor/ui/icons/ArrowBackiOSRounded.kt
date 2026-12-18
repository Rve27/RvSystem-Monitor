package com.rve.systemmonitor.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
val ArrowBackiOSRounded: ImageVector
    get() {
        if (arrowBackiOSRounded != null) {
            return arrowBackiOSRounded!!
        }
        arrowBackiOSRounded =
            ImageVector.Builder(
                name = "Arrow Back iOS Rounded",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    group(translationX = 6f) {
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
                            moveTo(3.55f, 12f)
                            lineToRelative(7.35f, 7.35f)
                            quadToRelative(0.38f, 0.38f, 0.36f, 0.88f)
                            reflectiveQuadTo(10.88f, 21.1f)
                            reflectiveQuadTo(10f, 21.48f)
                            reflectiveQuadTo(9.13f, 21.1f)
                            lineTo(1.43f, 13.43f)
                            quadTo(1.13f, 13.13f, 0.98f, 12.75f)
                            reflectiveQuadTo(0.83f, 12f)
                            reflectiveQuadTo(0.98f, 11.25f)
                            reflectiveQuadTo(1.43f, 10.58f)
                            lineToRelative(7.7f, -7.7f)
                            quadTo(9.5f, 2.5f, 10.01f, 2.51f)
                            reflectiveQuadTo(10.9f, 2.9f)
                            reflectiveQuadToRelative(0.38f, 0.88f)
                            reflectiveQuadTo(10.9f, 4.65f)
                            lineTo(3.55f, 12f)
                            close()
                        }
                    }
                }
                .build()
        return arrowBackiOSRounded!!
    }

private var arrowBackiOSRounded: ImageVector? = null
