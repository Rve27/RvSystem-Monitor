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
val PaidFilled: ImageVector
    get() {
        if (paidFilled != null) {
            return paidFilled!!
        }
        paidFilled =
            ImageVector.Builder(
                name = "Paid Filled",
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
                        moveTo(12f, 22f)
                        quadTo(9.93f, 22f, 8.1f, 21.21f)
                        quadTo(6.28f, 20.43f, 4.93f, 19.08f)
                        quadTo(3.58f, 17.73f, 2.79f, 15.9f)
                        reflectiveQuadTo(2f, 12f)
                        quadTo(2f, 9.92f, 2.79f, 8.1f)
                        quadTo(3.58f, 6.27f, 4.93f, 4.93f)
                        quadTo(6.28f, 3.57f, 8.1f, 2.79f)
                        quadTo(9.93f, 2f, 12f, 2f)
                        reflectiveQuadToRelative(3.9f, 0.79f)
                        reflectiveQuadToRelative(3.17f, 2.14f)
                        quadToRelative(1.35f, 1.35f, 2.14f, 3.17f)
                        quadTo(22f, 9.92f, 22f, 12f)
                        reflectiveQuadToRelative(-0.79f, 3.9f)
                        reflectiveQuadToRelative(-2.14f, 3.17f)
                        quadToRelative(-1.35f, 1.35f, -3.17f, 2.14f)
                        reflectiveQuadTo(12f, 22f)
                        close()
                        moveToRelative(0.59f, -3.26f)
                        quadToRelative(0.26f, -0.26f, 0.26f, -0.61f)
                        verticalLineTo(17.75f)
                        quadTo(14.1f, 17.52f, 15f, 16.77f)
                        reflectiveQuadToRelative(0.9f, -2.22f)
                        quadToRelative(0f, -1.05f, -0.6f, -1.92f)
                        reflectiveQuadTo(12.9f, 11.1f)
                        quadTo(11.4f, 10.6f, 10.83f, 10.23f)
                        reflectiveQuadTo(10.25f, 9.2f)
                        reflectiveQuadTo(10.71f, 8.17f)
                        reflectiveQuadTo(12.05f, 7.8f)
                        quadToRelative(0.5f, 0f, 0.88f, 0.17f)
                        reflectiveQuadToRelative(0.63f, 0.48f)
                        reflectiveQuadToRelative(0.56f, 0.41f)
                        quadTo(14.43f, 8.98f, 14.7f, 8.85f)
                        quadTo(15.08f, 8.7f, 15.21f, 8.34f)
                        reflectiveQuadTo(15.15f, 7.68f)
                        quadTo(14.75f, 7.1f, 14.16f, 6.7f)
                        reflectiveQuadTo(12.9f, 6.25f)
                        verticalLineTo(5.88f)
                        quadToRelative(0f, -0.35f, -0.26f, -0.61f)
                        reflectiveQuadTo(12.03f, 5f)
                        reflectiveQuadTo(11.41f, 5.26f)
                        reflectiveQuadTo(11.15f, 5.88f)
                        verticalLineTo(6.25f)
                        quadTo(9.9f, 6.52f, 9.2f, 7.35f)
                        reflectiveQuadTo(8.5f, 9.2f)
                        quadToRelative(0f, 1.18f, 0.69f, 1.9f)
                        reflectiveQuadToRelative(2.16f, 1.25f)
                        quadToRelative(1.57f, 0.57f, 2.19f, 1.03f)
                        reflectiveQuadToRelative(0.61f, 1.17f)
                        quadToRelative(0f, 0.83f, -0.59f, 1.21f)
                        reflectiveQuadToRelative(-1.41f, 0.39f)
                        quadToRelative(-0.65f, 0f, -1.17f, -0.31f)
                        reflectiveQuadTo(10.1f, 14.9f)
                        quadTo(9.9f, 14.55f, 9.58f, 14.43f)
                        reflectiveQuadToRelative(-0.65f, 0f)
                        quadTo(8.58f, 14.55f, 8.41f, 14.9f)
                        reflectiveQuadTo(8.4f, 15.58f)
                        quadToRelative(0.4f, 0.85f, 1.07f, 1.39f)
                        reflectiveQuadTo(11.1f, 17.7f)
                        verticalLineToRelative(0.43f)
                        quadToRelative(0f, 0.35f, 0.26f, 0.61f)
                        reflectiveQuadTo(11.98f, 19f)
                        reflectiveQuadToRelative(0.61f, -0.26f)
                        close()
                    }
                }
                .build()
        return paidFilled!!
    }

private var paidFilled: ImageVector? = null
