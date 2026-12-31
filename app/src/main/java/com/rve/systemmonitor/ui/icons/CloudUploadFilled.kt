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
val CloudUploadFilled: ImageVector
    get() {
        if (cloudUploadFilled != null) {
            return cloudUploadFilled!!
        }
        cloudUploadFilled =
            ImageVector.Builder(
                name = "Cloud Upload Filled",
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
                        moveTo(6.5f, 20f)
                        quadTo(4.23f, 20f, 2.61f, 18.43f)
                        reflectiveQuadTo(1f, 14.58f)
                        quadTo(1f, 12.63f, 2.18f, 11.1f)
                        reflectiveQuadTo(5.25f, 9.15f)
                        quadTo(5.88f, 6.85f, 7.75f, 5.43f)
                        reflectiveQuadTo(12f, 4f)
                        quadToRelative(2.93f, 0f, 4.96f, 2.04f)
                        reflectiveQuadTo(19f, 11f)
                        quadToRelative(1.73f, 0.2f, 2.86f, 1.49f)
                        reflectiveQuadTo(23f, 15.5f)
                        quadToRelative(0f, 1.88f, -1.31f, 3.19f)
                        reflectiveQuadTo(18.5f, 20f)
                        horizontalLineTo(13f)
                        verticalLineTo(12.85f)
                        lineToRelative(0.9f, 0.88f)
                        quadTo(14.18f, 14f, 14.59f, 14f)
                        reflectiveQuadTo(15.3f, 13.7f)
                        quadTo(15.58f, 13.43f, 15.58f, 13f)
                        reflectiveQuadTo(15.3f, 12.3f)
                        lineTo(12.7f, 9.7f)
                        quadTo(12.4f, 9.4f, 12f, 9.4f)
                        reflectiveQuadTo(11.3f, 9.7f)
                        lineTo(8.7f, 12.3f)
                        quadTo(8.43f, 12.58f, 8.41f, 12.99f)
                        reflectiveQuadTo(8.7f, 13.7f)
                        quadToRelative(0.27f, 0.28f, 0.69f, 0.29f)
                        reflectiveQuadTo(10.1f, 13.73f)
                        lineTo(11f, 12.85f)
                        verticalLineTo(20f)
                        horizontalLineTo(6.5f)
                        close()
                    }
                }
                .build()
        return cloudUploadFilled!!
    }

private var cloudUploadFilled: ImageVector? = null
