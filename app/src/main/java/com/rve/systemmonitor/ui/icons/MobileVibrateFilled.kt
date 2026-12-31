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
val MobileVibrateFilled: ImageVector
    get() {
        if (mobileVibrateFilled != null) {
            return mobileVibrateFilled!!
        }
        mobileVibrateFilled =
            ImageVector.Builder(
                name = "Mobile Vibrate Filled",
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
                        moveTo(8f, 21f)
                        quadTo(7.18f, 21f, 6.59f, 20.41f)
                        reflectiveQuadTo(6f, 19f)
                        verticalLineTo(5f)
                        quadTo(6f, 4.17f, 6.59f, 3.59f)
                        reflectiveQuadTo(8f, 3f)
                        horizontalLineToRelative(8f)
                        quadToRelative(0.82f, 0f, 1.41f, 0.59f)
                        reflectiveQuadTo(18f, 5f)
                        verticalLineTo(19f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(16f, 21f)
                        horizontalLineTo(8f)
                        close()
                        moveTo(12.71f, 7.71f)
                        quadTo(13f, 7.43f, 13f, 7f)
                        reflectiveQuadTo(12.71f, 6.29f)
                        reflectiveQuadTo(12f, 6f)
                        reflectiveQuadTo(11.29f, 6.29f)
                        reflectiveQuadTo(11f, 7f)
                        reflectiveQuadToRelative(0.29f, 0.71f)
                        reflectiveQuadTo(12f, 8f)
                        reflectiveQuadTo(12.71f, 7.71f)
                        close()
                        moveTo(0f, 14f)
                        verticalLineTo(10f)
                        quadTo(0f, 9.57f, 0.29f, 9.29f)
                        reflectiveQuadTo(1f, 9f)
                        quadTo(1.43f, 9f, 1.71f, 9.29f)
                        reflectiveQuadTo(2f, 10f)
                        verticalLineToRelative(4f)
                        quadToRelative(0f, 0.42f, -0.29f, 0.71f)
                        reflectiveQuadTo(1f, 15f)
                        quadTo(0.58f, 15f, 0.29f, 14.71f)
                        reflectiveQuadTo(0f, 14f)
                        close()
                        moveToRelative(3f, 2f)
                        verticalLineTo(8f)
                        quadTo(3f, 7.57f, 3.29f, 7.29f)
                        reflectiveQuadTo(4f, 7f)
                        reflectiveQuadTo(4.71f, 7.29f)
                        reflectiveQuadTo(5f, 8f)
                        verticalLineToRelative(8f)
                        quadToRelative(0f, 0.43f, -0.29f, 0.71f)
                        reflectiveQuadTo(4f, 17f)
                        reflectiveQuadTo(3.29f, 16.71f)
                        quadTo(3f, 16.43f, 3f, 16f)
                        close()
                        moveTo(22f, 14f)
                        verticalLineTo(10f)
                        quadTo(22f, 9.57f, 22.29f, 9.29f)
                        reflectiveQuadTo(23f, 9f)
                        quadToRelative(0.43f, 0f, 0.71f, 0.29f)
                        reflectiveQuadTo(24f, 10f)
                        verticalLineToRelative(4f)
                        quadToRelative(0f, 0.42f, -0.29f, 0.71f)
                        reflectiveQuadTo(23f, 15f)
                        reflectiveQuadTo(22.29f, 14.71f)
                        reflectiveQuadTo(22f, 14f)
                        close()
                        moveToRelative(-3f, 2f)
                        verticalLineTo(8f)
                        quadTo(19f, 7.57f, 19.29f, 7.29f)
                        reflectiveQuadTo(20f, 7f)
                        quadToRelative(0.43f, 0f, 0.71f, 0.29f)
                        reflectiveQuadTo(21f, 8f)
                        verticalLineToRelative(8f)
                        quadToRelative(0f, 0.43f, -0.29f, 0.71f)
                        reflectiveQuadTo(20f, 17f)
                        reflectiveQuadTo(19.29f, 16.71f)
                        quadTo(19f, 16.43f, 19f, 16f)
                        close()
                    }
                }
                .build()
        return mobileVibrateFilled!!
    }

private var mobileVibrateFilled: ImageVector? = null
