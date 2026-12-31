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
val MobileChargeFilled: ImageVector
    get() {
        if (mobileChargeFilled != null) {
            return mobileChargeFilled!!
        }
        mobileChargeFilled =
            ImageVector.Builder(
                name = "Mobile Charge Filled",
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
                        moveTo(7f, 23f)
                        quadTo(6.18f, 23f, 5.59f, 22.41f)
                        reflectiveQuadTo(5f, 21f)
                        verticalLineTo(3f)
                        quadTo(5f, 2.17f, 5.59f, 1.59f)
                        reflectiveQuadTo(7f, 1f)
                        horizontalLineTo(17f)
                        quadToRelative(0.82f, 0f, 1.41f, 0.59f)
                        reflectiveQuadTo(19f, 3f)
                        verticalLineTo(6.1f)
                        quadToRelative(0.45f, 0.18f, 0.73f, 0.55f)
                        reflectiveQuadTo(20f, 7.5f)
                        verticalLineToRelative(2f)
                        quadToRelative(0f, 0.47f, -0.27f, 0.85f)
                        reflectiveQuadTo(19f, 10.9f)
                        verticalLineTo(21f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(17f, 23f)
                        horizontalLineTo(7f)
                        close()
                        moveTo(11.5f, 13f)
                        verticalLineToRelative(2.95f)
                        quadToRelative(0f, 0.2f, 0.19f, 0.24f)
                        reflectiveQuadToRelative(0.29f, -0.14f)
                        lineToRelative(2.17f, -4.33f)
                        quadToRelative(0.13f, -0.25f, -0.03f, -0.49f)
                        reflectiveQuadTo(13.7f, 11f)
                        horizontalLineTo(12.5f)
                        verticalLineTo(8.05f)
                        quadToRelative(0f, -0.2f, -0.19f, -0.24f)
                        quadTo(12.13f, 7.77f, 12.03f, 7.95f)
                        lineTo(9.85f, 12.27f)
                        quadToRelative(-0.13f, 0.25f, 0.02f, 0.49f)
                        quadTo(10.03f, 13f, 10.3f, 13f)
                        horizontalLineToRelative(1.2f)
                        close()
                    }
                }
                .build()
        return mobileChargeFilled!!
    }

private var mobileChargeFilled: ImageVector? = null
