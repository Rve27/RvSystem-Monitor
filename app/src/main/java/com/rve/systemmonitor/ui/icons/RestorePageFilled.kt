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
val RestorePageFilled: ImageVector
    get() {
        if (restorePageFilled != null) {
            return restorePageFilled!!
        }
        restorePageFilled =
            ImageVector.Builder(
                name = "restore_page",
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
                        moveTo(9.7f, 10.75f)
                        quadToRelative(0.42f, -0.45f, 1.03f, -0.73f)
                        reflectiveQuadTo(12f, 9.75f)
                        quadToRelative(1.35f, 0f, 2.3f, 0.95f)
                        reflectiveQuadTo(15.25f, 13f)
                        reflectiveQuadTo(14.3f, 15.3f)
                        reflectiveQuadTo(12f, 16.25f)
                        quadToRelative(-0.9f, 0f, -1.64f, -0.45f)
                        reflectiveQuadTo(9.2f, 14.63f)
                        quadTo(9.05f, 14.35f, 8.76f, 14.26f)
                        reflectiveQuadTo(8.2f, 14.3f)
                        quadTo(7.9f, 14.43f, 7.79f, 14.74f)
                        reflectiveQuadToRelative(0.06f, 0.59f)
                        quadToRelative(0.6f, 1.1f, 1.7f, 1.76f)
                        reflectiveQuadTo(12f, 17.75f)
                        quadToRelative(1.95f, 0f, 3.35f, -1.4f)
                        reflectiveQuadTo(16.75f, 13f)
                        reflectiveQuadTo(15.35f, 9.65f)
                        reflectiveQuadTo(12f, 8.25f)
                        quadToRelative(-0.95f, 0f, -1.77f, 0.35f)
                        reflectiveQuadTo(8.75f, 9.55f)
                        verticalLineTo(8.75f)
                        quadTo(8.75f, 8.42f, 8.54f, 8.21f)
                        quadTo(8.33f, 8f, 8f, 8f)
                        quadTo(7.68f, 8f, 7.46f, 8.21f)
                        reflectiveQuadTo(7.25f, 8.75f)
                        verticalLineTo(11.5f)
                        quadToRelative(0f, 0.32f, 0.21f, 0.54f)
                        reflectiveQuadTo(8f, 12.25f)
                        horizontalLineToRelative(2.75f)
                        quadToRelative(0.33f, 0f, 0.54f, -0.21f)
                        reflectiveQuadTo(11.5f, 11.5f)
                        reflectiveQuadTo(11.29f, 10.96f)
                        reflectiveQuadTo(10.75f, 10.75f)
                        horizontalLineTo(9.7f)
                        close()
                        moveTo(6f, 22f)
                        quadTo(5.18f, 22f, 4.59f, 21.41f)
                        reflectiveQuadTo(4f, 20f)
                        verticalLineTo(4f)
                        quadTo(4f, 3.17f, 4.59f, 2.59f)
                        reflectiveQuadTo(6f, 2f)
                        horizontalLineToRelative(7.18f)
                        quadToRelative(0.4f, 0f, 0.76f, 0.15f)
                        reflectiveQuadToRelative(0.64f, 0.43f)
                        lineToRelative(4.85f, 4.85f)
                        quadTo(19.7f, 7.7f, 19.85f, 8.06f)
                        quadTo(20f, 8.42f, 20f, 8.82f)
                        verticalLineTo(20f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(18f, 22f)
                        horizontalLineTo(6f)
                        close()
                    }
                }
                .build()
        return restorePageFilled!!
    }

private var restorePageFilled: ImageVector? = null
