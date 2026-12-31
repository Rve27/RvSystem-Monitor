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
val NotificationsActiveFilled: ImageVector
  get() {
    if (notificationsActiveFilled != null) {
      return notificationsActiveFilled!!
    }
    notificationsActiveFilled =
      ImageVector.Builder(
          name = "Notifications Active Filled",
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
            moveTo(5f, 19f)
            quadTo(4.58f, 19f, 4.29f, 18.71f)
            quadTo(4f, 18.43f, 4f, 18f)
            reflectiveQuadTo(4.29f, 17.29f)
            reflectiveQuadTo(5f, 17f)
            horizontalLineTo(6f)
            verticalLineTo(10f)
            quadTo(6f, 7.93f, 7.25f, 6.31f)
            reflectiveQuadTo(10.5f, 4.2f)
            verticalLineTo(3.5f)
            quadToRelative(0f, -0.63f, 0.44f, -1.06f)
            reflectiveQuadTo(12f, 2f)
            reflectiveQuadToRelative(1.06f, 0.44f)
            reflectiveQuadTo(13.5f, 3.5f)
            verticalLineTo(4.2f)
            quadToRelative(2f, 0.5f, 3.25f, 2.11f)
            reflectiveQuadTo(18f, 10f)
            verticalLineToRelative(7f)
            horizontalLineToRelative(1f)
            quadToRelative(0.43f, 0f, 0.71f, 0.29f)
            reflectiveQuadTo(20f, 18f)
            reflectiveQuadToRelative(-0.29f, 0.71f)
            reflectiveQuadTo(19f, 19f)
            horizontalLineTo(5f)
            close()
            moveToRelative(7f, 3f)
            quadToRelative(-0.82f, 0f, -1.41f, -0.59f)
            reflectiveQuadTo(10f, 20f)
            horizontalLineToRelative(4f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(12f, 22f)
            close()
            moveTo(3f, 10f)
            quadTo(2.58f, 10f, 2.29f, 9.67f)
            reflectiveQuadTo(2.05f, 8.92f)
            quadTo(2.25f, 7.05f, 3.1f, 5.44f)
            reflectiveQuadTo(5.28f, 2.63f)
            quadTo(5.6f, 2.35f, 6.01f, 2.38f)
            reflectiveQuadTo(6.68f, 2.75f)
            reflectiveQuadTo(6.88f, 3.5f)
            quadTo(6.83f, 3.9f, 6.5f, 4.2f)
            quadTo(5.53f, 5.13f, 4.9f, 6.35f)
            reflectiveQuadTo(4.08f, 9f)
            quadTo(4.03f, 9.42f, 3.73f, 9.71f)
            reflectiveQuadTo(3f, 10f)
            close()
            moveToRelative(18f, 0f)
            quadTo(20.58f, 10f, 20.28f, 9.71f)
            reflectiveQuadTo(19.93f, 9f)
            quadTo(19.73f, 7.57f, 19.1f, 6.35f)
            quadTo(18.48f, 5.13f, 17.5f, 4.2f)
            quadTo(17.18f, 3.9f, 17.13f, 3.5f)
            reflectiveQuadToRelative(0.2f, -0.75f)
            reflectiveQuadTo(17.99f, 2.38f)
            reflectiveQuadToRelative(0.74f, 0.25f)
            quadToRelative(1.32f, 1.2f, 2.18f, 2.81f)
            reflectiveQuadToRelative(1.05f, 3.49f)
            quadTo(22f, 9.35f, 21.71f, 9.67f)
            reflectiveQuadTo(21f, 10f)
            close()
          }
        }
        .build()
    return notificationsActiveFilled!!
  }

private var notificationsActiveFilled: ImageVector? = null
