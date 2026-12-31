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
val ApkInstallFilled: ImageVector
    get() {
        if (apkInstallFilled != null) {
            return apkInstallFilled!!
        }
        apkInstallFilled =
            ImageVector.Builder(
                name = "Apk Install Filled",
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
                        moveTo(4f, 22f)
                        quadTo(3.18f, 22f, 2.59f, 21.41f)
                        reflectiveQuadTo(2f, 20f)
                        verticalLineTo(4f)
                        quadTo(2f, 3.17f, 2.59f, 2.59f)
                        reflectiveQuadTo(4f, 2f)
                        horizontalLineToRelative(7.18f)
                        quadToRelative(0.4f, 0f, 0.76f, 0.15f)
                        reflectiveQuadToRelative(0.64f, 0.43f)
                        lineToRelative(4.85f, 4.85f)
                        quadTo(17.7f, 7.7f, 17.85f, 8.06f)
                        quadTo(18f, 8.42f, 18f, 8.82f)
                        verticalLineToRelative(2.43f)
                        quadToRelative(0f, 0.42f, -0.29f, 0.71f)
                        reflectiveQuadTo(17f, 12.25f)
                        horizontalLineTo(16f)
                        quadToRelative(-0.42f, 0f, -0.71f, 0.29f)
                        reflectiveQuadTo(15f, 13.25f)
                        verticalLineTo(21f)
                        quadToRelative(0f, 0.43f, -0.29f, 0.71f)
                        reflectiveQuadTo(14f, 22f)
                        horizontalLineTo(4f)
                        close()
                        moveTo(11f, 9f)
                        horizontalLineToRelative(5f)
                        lineTo(11f, 4f)
                        verticalLineTo(9f)
                        close()
                        moveTo(5f, 19f)
                        horizontalLineTo(15f)
                        quadTo(14.9f, 17.77f, 14.25f, 16.75f)
                        reflectiveQuadToRelative(-1.7f, -1.63f)
                        lineToRelative(0.95f, -1.7f)
                        quadToRelative(0.05f, -0.1f, 0.03f, -0.22f)
                        reflectiveQuadTo(13.38f, 13.02f)
                        quadTo(13.28f, 12.98f, 13.16f, 13f)
                        quadTo(13.05f, 13.02f, 13f, 13.13f)
                        lineToRelative(-0.97f, 1.75f)
                        quadToRelative(-0.5f, -0.2f, -1f, -0.31f)
                        reflectiveQuadTo(10f, 14.45f)
                        reflectiveQuadTo(8.98f, 14.56f)
                        reflectiveQuadToRelative(-1f, 0.31f)
                        lineTo(7f, 13.13f)
                        quadTo(6.95f, 13f, 6.84f, 13f)
                        reflectiveQuadTo(6.6f, 13.05f)
                        quadToRelative(0f, 0f, -0.1f, 0.38f)
                        lineToRelative(0.95f, 1.7f)
                        quadToRelative(-1.05f, 0.6f, -1.7f, 1.63f)
                        reflectiveQuadTo(5f, 19f)
                        close()
                        moveTo(7.4f, 17.35f)
                        quadTo(7.25f, 17.2f, 7.25f, 17f)
                        reflectiveQuadTo(7.4f, 16.65f)
                        reflectiveQuadTo(7.75f, 16.5f)
                        reflectiveQuadTo(8.1f, 16.65f)
                        reflectiveQuadTo(8.25f, 17f)
                        reflectiveQuadTo(8.1f, 17.35f)
                        reflectiveQuadTo(7.75f, 17.5f)
                        reflectiveQuadTo(7.4f, 17.35f)
                        close()
                        moveToRelative(4.5f, 0f)
                        quadTo(11.75f, 17.2f, 11.75f, 17f)
                        reflectiveQuadTo(11.9f, 16.65f)
                        reflectiveQuadTo(12.25f, 16.5f)
                        reflectiveQuadToRelative(0.35f, 0.15f)
                        reflectiveQuadTo(12.75f, 17f)
                        reflectiveQuadTo(12.6f, 17.35f)
                        reflectiveQuadTo(12.25f, 17.5f)
                        reflectiveQuadTo(11.9f, 17.35f)
                        close()
                        moveToRelative(7.1f, 0.8f)
                        verticalLineTo(15f)
                        quadToRelative(0f, -0.43f, 0.29f, -0.71f)
                        reflectiveQuadTo(20f, 14f)
                        quadToRelative(0.43f, 0f, 0.71f, 0.29f)
                        reflectiveQuadTo(21f, 15f)
                        verticalLineToRelative(3.15f)
                        lineToRelative(0.9f, -0.88f)
                        quadTo(22.2f, 17f, 22.6f, 17f)
                        reflectiveQuadToRelative(0.7f, 0.3f)
                        quadToRelative(0.28f, 0.3f, 0.29f, 0.7f)
                        reflectiveQuadTo(23.3f, 18.7f)
                        lineToRelative(-2.6f, 2.6f)
                        quadTo(20.4f, 21.6f, 20f, 21.6f)
                        reflectiveQuadTo(19.3f, 21.3f)
                        lineTo(16.7f, 18.7f)
                        quadTo(16.43f, 18.43f, 16.41f, 18.01f)
                        reflectiveQuadTo(16.7f, 17.3f)
                        quadTo(16.98f, 17f, 17.4f, 17f)
                        reflectiveQuadToRelative(0.72f, 0.27f)
                        lineTo(19f, 18.15f)
                        close()
                    }
                }
                .build()
        return apkInstallFilled!!
    }

private var apkInstallFilled: ImageVector? = null
