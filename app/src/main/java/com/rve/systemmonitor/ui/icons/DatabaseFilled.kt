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
val DatabaseFilled: ImageVector
    get() {
        if (databaseFilled != null) {
            return databaseFilled!!
        }
        databaseFilled =
            ImageVector.Builder(
                name = "Database Filled",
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
                        moveTo(18.38f, 9.82f)
                        quadTo(21f, 8.65f, 21f, 7f)
                        reflectiveQuadTo(18.38f, 4.17f)
                        reflectiveQuadTo(12f, 3f)
                        reflectiveQuadTo(5.63f, 4.17f)
                        reflectiveQuadTo(3f, 7f)
                        reflectiveQuadTo(5.63f, 9.82f)
                        reflectiveQuadTo(12f, 11f)
                        reflectiveQuadTo(18.38f, 9.82f)
                        close()
                        moveToRelative(-3.81f, 3.46f)
                        quadTo(16.1f, 13.08f, 17.53f, 12.6f)
                        reflectiveQuadToRelative(2.45f, -1.24f)
                        reflectiveQuadTo(21f, 9.5f)
                        verticalLineTo(12f)
                        quadToRelative(0f, 1.1f, -1.02f, 1.86f)
                        quadToRelative(-1.03f, 0.76f, -2.45f, 1.24f)
                        reflectiveQuadToRelative(-2.96f, 0.69f)
                        quadTo(13.03f, 16f, 12f, 16f)
                        reflectiveQuadTo(9.44f, 15.79f)
                        reflectiveQuadTo(6.48f, 15.1f)
                        reflectiveQuadTo(4.03f, 13.86f)
                        reflectiveQuadTo(3f, 12f)
                        verticalLineTo(9.5f)
                        quadToRelative(0f, 1.1f, 1.03f, 1.86f)
                        quadToRelative(1.03f, 0.76f, 2.45f, 1.24f)
                        reflectiveQuadToRelative(2.96f, 0.69f)
                        reflectiveQuadTo(12f, 13.5f)
                        quadToRelative(1.03f, 0f, 2.56f, -0.21f)
                        close()
                        moveToRelative(0f, 5f)
                        quadTo(16.1f, 18.08f, 17.53f, 17.6f)
                        reflectiveQuadToRelative(2.45f, -1.24f)
                        reflectiveQuadTo(21f, 14.5f)
                        verticalLineTo(17f)
                        quadToRelative(0f, 1.1f, -1.02f, 1.86f)
                        reflectiveQuadTo(17.53f, 20.1f)
                        reflectiveQuadToRelative(-2.96f, 0.69f)
                        quadTo(13.03f, 21f, 12f, 21f)
                        reflectiveQuadTo(9.44f, 20.79f)
                        reflectiveQuadTo(6.48f, 20.1f)
                        reflectiveQuadTo(4.03f, 18.86f)
                        reflectiveQuadTo(3f, 17f)
                        verticalLineTo(14.5f)
                        quadToRelative(0f, 1.1f, 1.03f, 1.86f)
                        reflectiveQuadTo(6.48f, 17.6f)
                        reflectiveQuadToRelative(2.96f, 0.69f)
                        reflectiveQuadTo(12f, 18.5f)
                        quadToRelative(1.03f, 0f, 2.56f, -0.21f)
                        close()
                    }
                }
                .build()
        return databaseFilled!!
    }

private var databaseFilled: ImageVector? = null
