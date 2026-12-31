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
val HomeStorageGearFilled: ImageVector
    get() {
        if (homeStorageGearFilled != null) {
            return homeStorageGearFilled!!
        }
        homeStorageGearFilled =
            ImageVector.Builder(
                name = "Home Storage Gear Filled",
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
                        moveTo(6f, 6f)
                        horizontalLineTo(18f)
                        quadToRelative(0.43f, 0f, 0.71f, 0.29f)
                        reflectiveQuadTo(19f, 7f)
                        reflectiveQuadTo(18.71f, 7.71f)
                        reflectiveQuadTo(18f, 8f)
                        horizontalLineTo(6f)
                        quadTo(5.58f, 8f, 5.29f, 7.71f)
                        quadTo(5f, 7.43f, 5f, 7f)
                        reflectiveQuadTo(5.29f, 6.29f)
                        reflectiveQuadTo(6f, 6f)
                        close()
                        moveTo(8f, 3f)
                        horizontalLineToRelative(8f)
                        quadToRelative(0.43f, 0f, 0.71f, 0.29f)
                        reflectiveQuadTo(17f, 4f)
                        quadToRelative(0f, 0.42f, -0.29f, 0.71f)
                        reflectiveQuadTo(16f, 5f)
                        horizontalLineTo(8f)
                        quadTo(7.58f, 5f, 7.29f, 4.71f)
                        reflectiveQuadTo(7f, 4f)
                        quadTo(7f, 3.57f, 7.29f, 3.29f)
                        reflectiveQuadTo(8f, 3f)
                        close()
                        moveToRelative(8.88f, 18.52f)
                        quadTo(16.58f, 21.4f, 16.31f, 21.26f)
                        reflectiveQuadTo(15.78f, 20.93f)
                        lineToRelative(-0.72f, 0.22f)
                        quadToRelative(-0.32f, 0.1f, -0.64f, -0.02f)
                        reflectiveQuadToRelative(-0.49f, -0.4f)
                        lineToRelative(-0.2f, -0.35f)
                        quadTo(13.55f, 20.08f, 13.6f, 19.73f)
                        reflectiveQuadToRelative(0.32f, -0.58f)
                        lineToRelative(0.55f, -0.47f)
                        quadTo(14.43f, 18.35f, 14.43f, 18.02f)
                        reflectiveQuadToRelative(0.05f, -0.65f)
                        lineTo(13.93f, 16.9f)
                        quadTo(13.65f, 16.68f, 13.6f, 16.34f)
                        reflectiveQuadTo(13.73f, 15.7f)
                        lineToRelative(0.22f, -0.38f)
                        quadToRelative(0.17f, -0.28f, 0.47f, -0.4f)
                        reflectiveQuadTo(15.05f, 14.9f)
                        lineToRelative(0.72f, 0.22f)
                        quadToRelative(0.28f, -0.2f, 0.54f, -0.34f)
                        reflectiveQuadToRelative(0.56f, -0.26f)
                        lineTo(17.03f, 13.8f)
                        quadToRelative(0.07f, -0.35f, 0.34f, -0.56f)
                        reflectiveQuadToRelative(0.61f, -0.21f)
                        horizontalLineToRelative(0.4f)
                        quadToRelative(0.35f, 0f, 0.61f, 0.23f)
                        reflectiveQuadToRelative(0.34f, 0.57f)
                        lineToRelative(0.15f, 0.7f)
                        quadToRelative(0.3f, 0.13f, 0.56f, 0.26f)
                        reflectiveQuadToRelative(0.54f, 0.34f)
                        lineTo(21.3f, 14.9f)
                        quadToRelative(0.32f, -0.1f, 0.64f, 0.02f)
                        reflectiveQuadToRelative(0.49f, 0.4f)
                        lineToRelative(0.2f, 0.35f)
                        quadToRelative(0.18f, 0.3f, 0.13f, 0.65f)
                        quadTo(22.7f, 16.68f, 22.43f, 16.9f)
                        lineToRelative(-0.55f, 0.48f)
                        quadToRelative(0.05f, 0.32f, 0.05f, 0.65f)
                        reflectiveQuadToRelative(-0.05f, 0.65f)
                        lineToRelative(0.55f, 0.47f)
                        quadToRelative(0.28f, 0.23f, 0.32f, 0.56f)
                        reflectiveQuadToRelative(-0.13f, 0.64f)
                        lineTo(22.4f, 20.73f)
                        quadTo(22.23f, 21f, 21.93f, 21.13f)
                        reflectiveQuadTo(21.3f, 21.15f)
                        lineTo(20.58f, 20.93f)
                        quadToRelative(-0.28f, 0.2f, -0.54f, 0.34f)
                        reflectiveQuadToRelative(-0.56f, 0.26f)
                        lineToRelative(-0.15f, 0.73f)
                        quadToRelative(-0.08f, 0.35f, -0.34f, 0.56f)
                        reflectiveQuadToRelative(-0.61f, 0.21f)
                        horizontalLineToRelative(-0.4f)
                        quadToRelative(-0.35f, 0f, -0.61f, -0.22f)
                        reflectiveQuadTo(17.03f, 22.23f)
                        lineToRelative(-0.15f, -0.7f)
                        close()
                        moveToRelative(2.71f, -2.09f)
                        quadToRelative(0.59f, -0.59f, 0.59f, -1.41f)
                        reflectiveQuadTo(19.59f, 16.61f)
                        quadTo(19f, 16.02f, 18.18f, 16.02f)
                        reflectiveQuadToRelative(-1.41f, 0.59f)
                        quadToRelative(-0.59f, 0.59f, -0.59f, 1.41f)
                        reflectiveQuadToRelative(0.59f, 1.41f)
                        reflectiveQuadToRelative(1.41f, 0.59f)
                        reflectiveQuadToRelative(1.41f, -0.59f)
                        close()
                        moveTo(5.85f, 21f)
                        quadTo(5.48f, 21f, 5.19f, 20.76f)
                        reflectiveQuadTo(4.85f, 20.18f)
                        lineTo(3.2f, 10.17f)
                        quadTo(3.13f, 9.73f, 3.41f, 9.36f)
                        reflectiveQuadTo(4.18f, 9f)
                        horizontalLineTo(19.8f)
                        quadToRelative(0.48f, 0f, 0.78f, 0.36f)
                        quadToRelative(0.3f, 0.36f, 0.22f, 0.81f)
                        lineToRelative(-0.22f, 1.28f)
                        quadTo(20f, 11.23f, 19.4f, 11.11f)
                        reflectiveQuadTo(18.18f, 11f)
                        quadToRelative(-2.93f, 0f, -4.97f, 2.05f)
                        reflectiveQuadToRelative(-2.05f, 4.97f)
                        quadToRelative(0f, 0.78f, 0.18f, 1.53f)
                        reflectiveQuadTo(11.83f, 21f)
                        horizontalLineTo(5.85f)
                        close()
                    }
                }
                .build()
        return homeStorageGearFilled!!
    }

private var homeStorageGearFilled: ImageVector? = null
