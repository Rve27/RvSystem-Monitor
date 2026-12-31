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
val DvrFilled: ImageVector
    get() {
        if (dvrFilled != null) {
            return dvrFilled!!
        }
        dvrFilled =
            ImageVector.Builder(
                name = "Dvr Filled",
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
                        moveTo(7.71f, 13.71f)
                        quadTo(8f, 13.43f, 8f, 13f)
                        reflectiveQuadTo(7.71f, 12.29f)
                        reflectiveQuadTo(7f, 12f)
                        quadTo(6.58f, 12f, 6.29f, 12.29f)
                        reflectiveQuadTo(6f, 13f)
                        reflectiveQuadToRelative(0.29f, 0.71f)
                        reflectiveQuadTo(7f, 14f)
                        reflectiveQuadTo(7.71f, 13.71f)
                        close()
                        moveToRelative(0f, -4f)
                        quadTo(8f, 9.42f, 8f, 9f)
                        quadTo(8f, 8.57f, 7.71f, 8.29f)
                        reflectiveQuadTo(7f, 8f)
                        quadTo(6.58f, 8f, 6.29f, 8.29f)
                        reflectiveQuadTo(6f, 9f)
                        quadTo(6f, 9.42f, 6.29f, 9.71f)
                        reflectiveQuadTo(7f, 10f)
                        reflectiveQuadTo(7.71f, 9.71f)
                        close()
                        moveTo(10f, 14f)
                        horizontalLineToRelative(7f)
                        quadToRelative(0.43f, 0f, 0.71f, -0.29f)
                        quadTo(18f, 13.43f, 18f, 13f)
                        reflectiveQuadTo(17.71f, 12.29f)
                        reflectiveQuadTo(17f, 12f)
                        horizontalLineTo(10f)
                        quadTo(9.58f, 12f, 9.29f, 12.29f)
                        reflectiveQuadTo(9f, 13f)
                        reflectiveQuadToRelative(0.29f, 0.71f)
                        quadTo(9.58f, 14f, 10f, 14f)
                        close()
                        moveToRelative(0f, -4f)
                        horizontalLineToRelative(7f)
                        quadToRelative(0.43f, 0f, 0.71f, -0.29f)
                        reflectiveQuadTo(18f, 9f)
                        quadTo(18f, 8.57f, 17.71f, 8.29f)
                        reflectiveQuadTo(17f, 8f)
                        horizontalLineTo(10f)
                        quadTo(9.58f, 8f, 9.29f, 8.29f)
                        reflectiveQuadTo(9f, 9f)
                        quadTo(9f, 9.42f, 9.29f, 9.71f)
                        quadTo(9.58f, 10f, 10f, 10f)
                        close()
                        moveTo(4f, 19f)
                        quadTo(3.18f, 19f, 2.59f, 18.41f)
                        reflectiveQuadTo(2f, 17f)
                        verticalLineTo(5f)
                        quadTo(2f, 4.17f, 2.59f, 3.59f)
                        reflectiveQuadTo(4f, 3f)
                        horizontalLineTo(20f)
                        quadToRelative(0.83f, 0f, 1.41f, 0.59f)
                        reflectiveQuadTo(22f, 5f)
                        verticalLineTo(17f)
                        quadToRelative(0f, 0.82f, -0.59f, 1.41f)
                        reflectiveQuadTo(20f, 19f)
                        horizontalLineTo(16f)
                        verticalLineToRelative(1f)
                        quadToRelative(0f, 0.43f, -0.29f, 0.71f)
                        reflectiveQuadTo(15f, 21f)
                        horizontalLineTo(9f)
                        quadTo(8.58f, 21f, 8.29f, 20.71f)
                        quadTo(8f, 20.43f, 8f, 20f)
                        verticalLineTo(19f)
                        horizontalLineTo(4f)
                        close()
                    }
                }
                .build()
        return dvrFilled!!
    }

private var dvrFilled: ImageVector? = null
