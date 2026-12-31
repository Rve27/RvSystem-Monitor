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
val BoltBoostRounded: ImageVector
    get() {
        if (boltBoostRounded != null) {
            return boltBoostRounded!!
        }
        boltBoostRounded =
            ImageVector.Builder(
                name = "Bolt Boost Rounded",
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
                        moveTo(13.11f, 21.06f)
                        quadTo(13.03f, 20.93f, 13.05f, 20.73f)
                        lineTo(14f, 14f)
                        horizontalLineTo(9.95f)
                        quadTo(9.33f, 14f, 9.05f, 13.45f)
                        reflectiveQuadTo(9.13f, 12.4f)
                        lineTo(16.05f, 2.92f)
                        quadTo(16.18f, 2.77f, 16.34f, 2.74f)
                        reflectiveQuadToRelative(0.31f, 0.01f)
                        reflectiveQuadToRelative(0.24f, 0.19f)
                        quadToRelative(0.09f, 0.14f, 0.06f, 0.34f)
                        lineTo(16f, 10f)
                        horizontalLineToRelative(4.05f)
                        quadToRelative(0.63f, 0f, 0.9f, 0.55f)
                        reflectiveQuadTo(20.88f, 11.6f)
                        lineToRelative(-6.92f, 9.48f)
                        quadToRelative(-0.13f, 0.15f, -0.29f, 0.19f)
                        reflectiveQuadTo(13.35f, 21.25f)
                        reflectiveQuadTo(13.11f, 21.06f)
                        close()
                        moveTo(4f, 18f)
                        quadTo(3.58f, 18f, 3.29f, 17.71f)
                        quadTo(3f, 17.43f, 3f, 17f)
                        reflectiveQuadTo(3.29f, 16.29f)
                        reflectiveQuadTo(4f, 16f)
                        horizontalLineToRelative(6.55f)
                        quadToRelative(0.5f, 0f, 0.75f, 0.31f)
                        reflectiveQuadTo(11.55f, 17f)
                        reflectiveQuadTo(11.3f, 17.69f)
                        reflectiveQuadTo(10.55f, 18f)
                        horizontalLineTo(4f)
                        close()
                        moveTo(3f, 13f)
                        quadTo(2.58f, 13f, 2.29f, 12.71f)
                        quadTo(2f, 12.43f, 2f, 12f)
                        reflectiveQuadTo(2.29f, 11.29f)
                        reflectiveQuadTo(3f, 11f)
                        horizontalLineTo(5.75f)
                        quadToRelative(0.5f, 0f, 0.75f, 0.31f)
                        reflectiveQuadTo(6.75f, 12f)
                        reflectiveQuadTo(6.5f, 12.69f)
                        reflectiveQuadTo(5.75f, 13f)
                        horizontalLineTo(3f)
                        close()
                        moveTo(5f, 8f)
                        quadTo(4.58f, 8f, 4.29f, 7.71f)
                        quadTo(4f, 7.43f, 4f, 7f)
                        reflectiveQuadTo(4.29f, 6.29f)
                        reflectiveQuadTo(5f, 6f)
                        horizontalLineTo(9.38f)
                        quadToRelative(0.5f, 0f, 0.75f, 0.31f)
                        reflectiveQuadTo(10.38f, 7f)
                        reflectiveQuadTo(10.13f, 7.69f)
                        reflectiveQuadTo(9.38f, 8f)
                        horizontalLineTo(5f)
                        close()
                    }
                }
                .build()
        return boltBoostRounded!!
    }

private var boltBoostRounded: ImageVector? = null
