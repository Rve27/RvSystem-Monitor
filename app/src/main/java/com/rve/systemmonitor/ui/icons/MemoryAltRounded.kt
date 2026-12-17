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
val MemoryAltRounded: ImageVector
    get() {
        if (memoryAltRounded != null) {
            return memoryAltRounded!!
        }
        memoryAltRounded =
            ImageVector.Builder(
                name = "Memory Alt Rounded",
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
                        moveTo(7.71f, 14.71f)
                        quadTo(8f, 14.43f, 8f, 14f)
                        verticalLineTo(10f)
                        quadTo(8f, 9.57f, 7.71f, 9.29f)
                        reflectiveQuadTo(7f, 9f)
                        quadTo(6.58f, 9f, 6.29f, 9.29f)
                        reflectiveQuadTo(6f, 10f)
                        verticalLineToRelative(4f)
                        quadToRelative(0f, 0.42f, 0.29f, 0.71f)
                        reflectiveQuadTo(7f, 15f)
                        reflectiveQuadTo(7.71f, 14.71f)
                        close()
                        moveToRelative(5f, 0f)
                        quadTo(13f, 14.43f, 13f, 14f)
                        verticalLineTo(10f)
                        quadTo(13f, 9.57f, 12.71f, 9.29f)
                        reflectiveQuadTo(12f, 9f)
                        reflectiveQuadTo(11.29f, 9.29f)
                        reflectiveQuadTo(11f, 10f)
                        verticalLineToRelative(4f)
                        quadToRelative(0f, 0.42f, 0.29f, 0.71f)
                        reflectiveQuadTo(12f, 15f)
                        reflectiveQuadToRelative(0.71f, -0.29f)
                        close()
                        moveToRelative(5f, 0f)
                        quadTo(18f, 14.43f, 18f, 14f)
                        verticalLineTo(10f)
                        quadTo(18f, 9.57f, 17.71f, 9.29f)
                        reflectiveQuadTo(17f, 9f)
                        reflectiveQuadTo(16.29f, 9.29f)
                        reflectiveQuadTo(16f, 10f)
                        verticalLineToRelative(4f)
                        quadToRelative(0f, 0.42f, 0.29f, 0.71f)
                        reflectiveQuadTo(17f, 15f)
                        reflectiveQuadToRelative(0.71f, -0.29f)
                        close()
                        moveTo(4f, 17f)
                        horizontalLineTo(20f)
                        verticalLineTo(7f)
                        horizontalLineTo(4f)
                        verticalLineTo(17f)
                        close()
                        moveToRelative(0f, 0f)
                        verticalLineTo(7f)
                        verticalLineTo(17f)
                        close()
                        moveToRelative(0f, 2f)
                        quadTo(3.18f, 19f, 2.59f, 18.41f)
                        reflectiveQuadTo(2f, 17f)
                        verticalLineTo(7f)
                        quadTo(2f, 6.18f, 2.59f, 5.59f)
                        reflectiveQuadTo(4f, 5f)
                        horizontalLineTo(5f)
                        verticalLineTo(4f)
                        quadTo(5f, 3.57f, 5.29f, 3.29f)
                        reflectiveQuadTo(6f, 3f)
                        reflectiveQuadTo(6.71f, 3.29f)
                        reflectiveQuadTo(7f, 4f)
                        verticalLineTo(5f)
                        horizontalLineToRelative(4f)
                        verticalLineTo(4f)
                        quadTo(11f, 3.57f, 11.29f, 3.29f)
                        reflectiveQuadTo(12f, 3f)
                        reflectiveQuadToRelative(0.71f, 0.29f)
                        reflectiveQuadTo(13f, 4f)
                        verticalLineTo(5f)
                        horizontalLineToRelative(4f)
                        verticalLineTo(4f)
                        quadTo(17f, 3.57f, 17.29f, 3.29f)
                        reflectiveQuadTo(18f, 3f)
                        reflectiveQuadToRelative(0.71f, 0.29f)
                        reflectiveQuadTo(19f, 4f)
                        verticalLineTo(5f)
                        horizontalLineToRelative(1f)
                        quadToRelative(0.83f, 0f, 1.41f, 0.59f)
                        quadTo(22f, 6.18f, 22f, 7f)
                        verticalLineTo(17f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(20f, 19f)
                        horizontalLineTo(19f)
                        verticalLineToRelative(1f)
                        quadToRelative(0f, 0.43f, -0.29f, 0.71f)
                        reflectiveQuadTo(18f, 21f)
                        reflectiveQuadTo(17.29f, 20.71f)
                        quadTo(17f, 20.43f, 17f, 20f)
                        verticalLineTo(19f)
                        horizontalLineTo(13f)
                        verticalLineToRelative(1f)
                        quadToRelative(0f, 0.43f, -0.29f, 0.71f)
                        reflectiveQuadTo(12f, 21f)
                        reflectiveQuadTo(11.29f, 20.71f)
                        quadTo(11f, 20.43f, 11f, 20f)
                        verticalLineTo(19f)
                        horizontalLineTo(7f)
                        verticalLineToRelative(1f)
                        quadToRelative(0f, 0.43f, -0.29f, 0.71f)
                        reflectiveQuadTo(6f, 21f)
                        quadTo(5.58f, 21f, 5.29f, 20.71f)
                        quadTo(5f, 20.43f, 5f, 20f)
                        verticalLineTo(19f)
                        horizontalLineTo(4f)
                        close()
                    }
                }
                .build()
        return memoryAltRounded!!
    }

private var memoryAltRounded: ImageVector? = null
