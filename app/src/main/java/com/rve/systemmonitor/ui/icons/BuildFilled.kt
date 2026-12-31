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
val BuildFilled: ImageVector
    get() {
        if (buildFilled != null) {
            return buildFilled!!
        }
        buildFilled =
            ImageVector.Builder(
                name = "Build Filled",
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
                        moveTo(9f, 15f)
                        quadTo(6.5f, 15f, 4.75f, 13.25f)
                        reflectiveQuadTo(3f, 9f)
                        quadTo(3f, 8.5f, 3.08f, 8f)
                        reflectiveQuadTo(3.35f, 7.05f)
                        quadTo(3.48f, 6.8f, 3.66f, 6.68f)
                        reflectiveQuadTo(4.08f, 6.5f)
                        reflectiveQuadTo(4.54f, 6.51f)
                        reflectiveQuadTo(4.98f, 6.77f)
                        lineTo(7.6f, 9.4f)
                        lineTo(9.4f, 7.6f)
                        lineTo(6.78f, 4.97f)
                        quadTo(6.58f, 4.77f, 6.51f, 4.54f)
                        reflectiveQuadTo(6.5f, 4.07f)
                        reflectiveQuadTo(6.68f, 3.66f)
                        reflectiveQuadTo(7.05f, 3.35f)
                        quadTo(7.5f, 3.15f, 8f, 3.07f)
                        reflectiveQuadTo(9f, 3f)
                        quadToRelative(2.5f, 0f, 4.25f, 1.75f)
                        reflectiveQuadTo(15f, 9f)
                        quadToRelative(0f, 0.57f, -0.1f, 1.09f)
                        reflectiveQuadTo(14.6f, 11.1f)
                        lineToRelative(5.05f, 5f)
                        quadToRelative(0.72f, 0.72f, 0.72f, 1.77f)
                        reflectiveQuadToRelative(-0.72f, 1.77f)
                        quadToRelative(-0.73f, 0.73f, -1.78f, 0.73f)
                        reflectiveQuadTo(16.1f, 19.63f)
                        lineToRelative(-5f, -5.03f)
                        quadToRelative(-0.5f, 0.2f, -1.01f, 0.3f)
                        quadTo(9.58f, 15f, 9f, 15f)
                        close()
                    }
                }
                .build()
        return buildFilled!!
    }

private var buildFilled: ImageVector? = null
