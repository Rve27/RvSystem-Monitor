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
val GithubFilled: ImageVector
    get() {
        if (githubFilled != null) {
            return githubFilled!!
        }
        githubFilled =
            ImageVector.Builder(
                name = "Github Filled",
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
                        moveTo(10.457f, 16.395f)
                        curveTo(7.879f, 16.082f, 6.062f, 14.227f, 6.062f, 11.824f)
                        curveTo(6.062f, 10.848f, 6.414f, 9.793f, 7f, 9.09f)
                        curveTo(6.746f, 8.445f, 6.785f, 7.078f, 7.078f, 6.512f)
                        curveTo(7.859f, 6.414f, 8.914f, 6.824f, 9.539f, 7.391f)
                        curveTo(10.281f, 7.156f, 11.062f, 7.039f, 12.02f, 7.039f)
                        curveTo(12.977f, 7.039f, 13.758f, 7.156f, 14.461f, 7.371f)
                        curveTo(15.066f, 6.824f, 16.141f, 6.414f, 16.922f, 6.512f)
                        curveTo(17.195f, 7.039f, 17.234f, 8.406f, 16.98f, 9.07f)
                        curveTo(17.605f, 9.812f, 17.937f, 10.809f, 17.937f, 11.824f)
                        curveTo(17.937f, 14.227f, 16.121f, 16.043f, 13.504f, 16.375f)
                        curveTo(14.168f, 16.805f, 14.617f, 17.742f, 14.617f, 18.816f)
                        lineTo(14.617f, 20.848f)
                        curveTo(14.617f, 21.434f, 15.105f, 21.766f, 15.691f, 21.531f)
                        curveTo(19.227f, 20.184f, 22f, 16.648f, 22f, 12.273f)
                        curveTo(22f, 6.746f, 17.508f, 2.234f, 11.98f, 2.234f)
                        curveTo(6.453f, 2.234f, 2f, 6.746f, 2f, 12.273f)
                        curveTo(2f, 16.609f, 4.754f, 20.203f, 8.465f, 21.551f)
                        curveTo(8.992f, 21.746f, 9.5f, 21.395f, 9.5f, 20.867f)
                        lineTo(9.5f, 19.305f)
                        curveTo(9.227f, 19.422f, 8.875f, 19.5f, 8.562f, 19.5f)
                        curveTo(7.273f, 19.5f, 6.512f, 18.797f, 5.965f, 17.488f)
                        curveTo(5.75f, 16.961f, 5.516f, 16.648f, 5.066f, 16.59f)
                        curveTo(4.832f, 16.57f, 4.754f, 16.473f, 4.754f, 16.355f)
                        curveTo(4.754f, 16.121f, 5.145f, 15.945f, 5.535f, 15.945f)
                        curveTo(6.102f, 15.945f, 6.59f, 16.297f, 7.098f, 17.02f)
                        curveTo(7.488f, 17.586f, 7.898f, 17.84f, 8.387f, 17.84f)
                        curveTo(8.875f, 17.84f, 9.187f, 17.664f, 9.637f, 17.215f)
                        curveTo(9.969f, 16.883f, 10.223f, 16.59f, 10.457f, 16.395f)
                        close()
                    }
                }
                .build()
        return githubFilled!!
    }

private var githubFilled: ImageVector? = null
