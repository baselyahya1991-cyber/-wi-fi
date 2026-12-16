package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.unit.dp

/**
 * Lightweight bundled Material Rounded vector icons used by the app,
 * replacing the 84 MB material-icons-extended library to minimize APK size.
 */
object AppIcons {
    val Login: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.Login",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(10.3f, 7.7f)
                    lineTo(10.3f, 7.7f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.01f, 0f, 1.4f)
                    lineToRelative(1.9f, 1.9f)
                    horizontalLineTo(3.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, 0.45f, -1.0f, 1f)
                    verticalLineToRelative(0f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    horizontalLineToRelative(9.2f)
                    lineToRelative(-1.9f, 1.9f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.01f, 0f, 1.4f)
                    lineToRelative(0f, 0f)
                    curveToRelative(0.39f, 0.39f, 1.01f, 0.39f, 1.4f, 0f)
                    lineToRelative(3.59f, -3.59f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
                    lineTo(11.7f, 7.7f)
                    curveTo(11.31f, 7.31f, 10.69f, 7.31f, 10.3f, 7.7f)
                    close()
                    moveTo(20.0f, 19.0f)
                    horizontalLineToRelative(-7.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, 0.45f, -1.0f, 1f)
                    verticalLineToRelative(0f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    horizontalLineToRelative(7.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    verticalLineTo(5.0f)
                    curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    horizontalLineToRelative(-7.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, 0.45f, -1.0f, 1f)
                    verticalLineToRelative(0f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    horizontalLineToRelative(7.0f)
                    verticalLineTo(19.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val OpenInNew: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.OpenInNew",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(18.0f, 19.0f)
                    horizontalLineTo(6.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineTo(6.0f)
                    curveToRelative(0f, -0.55f, 0.45f, -1.0f, 1f, -1.0f)
                    horizontalLineToRelative(5.0f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineTo(5.0f)
                    curveToRelative(-1.11f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(14.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(14.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    verticalLineToRelative(-6.0f)
                    curveToRelative(0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1f)
                    verticalLineToRelative(5.0f)
                    curveToRelative(0f, 0.55f, -0.45f, 1f, -1.0f, 1f)
                    close()
                    moveTo(14.0f, 4.0f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    horizontalLineToRelative(2.59f)
                    lineToRelative(-9.13f, 9.13f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    lineTo(19.0f, 6.41f)
                    verticalLineTo(9.0f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    reflectiveCurveToRelative(1f, -0.45f, 1f, -1.0f)
                    verticalLineTo(4.0f)
                    curveToRelative(0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineToRelative(-5.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, 0.45f, -1.0f, 1f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val HelpOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.HelpOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(12.0f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12.0f)
                    reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
                    reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
                    reflectiveCurveTo(17.52f, 2f, 12.0f, 2f)
                    close()
                    moveTo(12.0f, 20.0f)
                    curveToRelative(-4.41f, 0f, -8.0f, -3.59f, -8.0f, -8.0f)
                    reflectiveCurveToRelative(3.59f, -8.0f, 8.0f, -8.0f)
                    reflectiveCurveToRelative(8.0f, 3.59f, 8.0f, 8.0f)
                    reflectiveCurveToRelative(-3.59f, 8.0f, -8.0f, 8.0f)
                    close()
                    moveTo(11.0f, 16.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(-2.0f)
                    close()
                    moveTo(12.61f, 6.04f)
                    curveToRelative(-2.06f, -0.3f, -3.88f, 0.97f, -4.43f, 2.79f)
                    curveToRelative(-0.18f, 0.58f, 0.26f, 1.17f, 0.87f, 1.17f)
                    horizontalLineToRelative(0.2f)
                    curveToRelative(0.41f, 0f, 0.74f, -0.29f, 0.88f, -0.67f)
                    curveToRelative(0.32f, -0.89f, 1.27f, -1.5f, 2.3f, -1.28f)
                    curveToRelative(0.95f, 0.2f, 1.65f, 1.13f, 1.57f, 2.1f)
                    curveToRelative(-0.1f, 1.34f, -1.62f, 1.63f, -2.45f, 2.88f)
                    curveToRelative(0f, 0.01f, -0.01f, 0.01f, -0.01f, 0.02f)
                    curveToRelative(-0.01f, 0.02f, -0.02f, 0.03f, -0.03f, 0.05f)
                    curveToRelative(-0.09f, 0.15f, -0.18f, 0.32f, -0.25f, 0.5f)
                    curveToRelative(-0.01f, 0.03f, -0.03f, 0.05f, -0.04f, 0.08f)
                    curveToRelative(-0.01f, 0.02f, -0.01f, 0.04f, -0.02f, 0.07f)
                    curveToRelative(-0.12f, 0.34f, -0.2f, 0.75f, -0.2f, 1.25f)
                    horizontalLineToRelative(2f)
                    curveToRelative(0f, -0.42f, 0.11f, -0.77f, 0.28f, -1.07f)
                    curveToRelative(0.02f, -0.03f, 0.03f, -0.06f, 0.05f, -0.09f)
                    curveToRelative(0.08f, -0.14f, 0.18f, -0.27f, 0.28f, -0.39f)
                    curveToRelative(0.01f, -0.01f, 0.02f, -0.03f, 0.03f, -0.04f)
                    curveToRelative(0.1f, -0.12f, 0.21f, -0.23f, 0.33f, -0.34f)
                    curveToRelative(0.96f, -0.91f, 2.26f, -1.65f, 1.99f, -3.56f)
                    curveToRelative(-0.24f, -1.74f, -1.61f, -3.21f, -3.35f, -3.47f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val Radar: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.Radar",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(19.74f, 18.33f)
                    curveTo(21.15f, 16.6f, 22.0f, 14.4f, 22.0f, 12.0f)
                    curveToRelative(0f, -5.52f, -4.48f, -10.0f, -10.0f, -10.0f)
                    reflectiveCurveTo(2f, 6.48f, 2f, 12.0f)
                    reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
                    curveToRelative(2.4f, 0f, 4.6f, -0.85f, 6.33f, -2.26f)
                    curveToRelative(0.27f, -0.22f, 0.53f, -0.46f, 0.78f, -0.71f)
                    curveToRelative(0.03f, -0.03f, 0.05f, -0.06f, 0.07f, -0.08f)
                    curveTo(19.38f, 18.75f, 19.57f, 18.54f, 19.74f, 18.33f)
                    close()
                    moveTo(12.0f, 20.0f)
                    curveToRelative(-4.41f, 0f, -8.0f, -3.59f, -8.0f, -8.0f)
                    reflectiveCurveToRelative(3.59f, -8.0f, 8.0f, -8.0f)
                    reflectiveCurveToRelative(8.0f, 3.59f, 8.0f, 8.0f)
                    curveToRelative(0f, 1.85f, -0.63f, 3.54f, -1.69f, 4.9f)
                    lineToRelative(-1.43f, -1.43f)
                    curveToRelative(0.69f, -0.98f, 1.1f, -2.17f, 1.1f, -3.46f)
                    curveToRelative(0f, -3.31f, -2.69f, -6.0f, -6.0f, -6.0f)
                    reflectiveCurveToRelative(-6.0f, 2.69f, -6.0f, 6.0f)
                    reflectiveCurveToRelative(2.69f, 6.0f, 6.0f, 6.0f)
                    curveToRelative(1.3f, 0f, 2.51f, -0.42f, 3.49f, -1.13f)
                    lineToRelative(1.42f, 1.42f)
                    curveTo(15.54f, 19.37f, 13.85f, 20.0f, 12.0f, 20.0f)
                    close()
                    moveTo(13.92f, 12.51f)
                    curveToRelative(0.17f, -0.66f, 0.02f, -1.38f, -0.49f, -1.9f)
                    lineToRelative(-0.02f, -0.02f)
                    curveToRelative(-0.77f, -0.77f, -2.0f, -0.78f, -2.78f, -0.04f)
                    curveToRelative(-0.01f, 0.01f, -0.03f, 0.02f, -0.05f, 0.04f)
                    curveToRelative(-0.78f, 0.78f, -0.78f, 2.05f, 0f, 2.83f)
                    lineToRelative(0.02f, 0.02f)
                    curveToRelative(0.52f, 0.51f, 1.25f, 0.67f, 1.91f, 0.49f)
                    lineToRelative(1.51f, 1.51f)
                    curveToRelative(-0.6f, 0.36f, -1.29f, 0.58f, -2.04f, 0.58f)
                    curveToRelative(-2.21f, 0f, -4.0f, -1.79f, -4.0f, -4.0f)
                    reflectiveCurveToRelative(1.79f, -4.0f, 4.0f, -4.0f)
                    reflectiveCurveToRelative(4.0f, 1.79f, 4.0f, 4.0f)
                    curveToRelative(0f, 0.73f, -0.21f, 1.41f, -0.56f, 2f)
                    lineTo(13.92f, 12.51f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val EditLocationAlt: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.EditLocationAlt",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(13.54f, 13.0f)
                    horizontalLineTo(10.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineTo(8.46f)
                    curveTo(9.0f, 8.2f, 9.11f, 7.94f, 9.29f, 7.76f)
                    lineToRelative(5.32f, -5.32f)
                    curveTo(13.78f, 2.16f, 12.9f, 2f, 12.0f, 2f)
                    curveToRelative(-4.2f, 0f, -8.0f, 3.22f, -8.0f, 8.2f)
                    curveToRelative(0f, 3.18f, 2.44f, 6.92f, 7.33f, 11.22f)
                    curveToRelative(0.38f, 0.33f, 0.96f, 0.33f, 1.34f, 0f)
                    curveTo(17.56f, 17.12f, 20.0f, 13.37f, 20.0f, 10.2f)
                    curveToRelative(0f, -1.01f, -0.16f, -1.94f, -0.45f, -2.8f)
                    lineToRelative(-5.31f, 5.31f)
                    curveTo(14.06f, 12.89f, 13.8f, 13.0f, 13.54f, 13.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(11.0f, 11.0f)
                    lineToRelative(2.12f, 0f)
                    lineToRelative(6.16f, -6.16f)
                    lineToRelative(-2.12f, -2.12f)
                    lineToRelative(-6.16f, 6.16f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(20.71f, 2f)
                    lineTo(20.0f, 1.29f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
                    lineToRelative(-0.72f, 0.72f)
                    lineToRelative(2.12f, 2.12f)
                    lineToRelative(0.72f, -0.72f)
                    curveTo(21.1f, 3.02f, 21.1f, 2.39f, 20.71f, 2f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val Bookmark: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.Bookmark",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(17.0f, 3.0f)
                    horizontalLineTo(7.0f)
                    curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(16.0f)
                    lineToRelative(7.0f, -3.0f)
                    lineToRelative(7.0f, 3.0f)
                    verticalLineTo(5.0f)
                    curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val BookmarkAdd: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.BookmarkAdd",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(21.0f, 6.0f)
                    curveToRelative(0f, 0.55f, -0.45f, 1f, -1.0f, 1f)
                    horizontalLineToRelative(-1.0f)
                    verticalLineToRelative(1f)
                    curveToRelative(0f, 0.55f, -0.45f, 1f, -1.0f, 1f)
                    reflectiveCurveToRelative(-1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineTo(7.0f)
                    horizontalLineToRelative(-1.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(0.45f, -1.0f, 1f, -1.0f)
                    horizontalLineToRelative(1f)
                    verticalLineTo(4.0f)
                    curveToRelative(0f, -0.55f, 0.45f, -1.0f, 1f, -1.0f)
                    reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
                    verticalLineToRelative(1f)
                    horizontalLineToRelative(1f)
                    curveTo(20.55f, 5.0f, 21.0f, 5.45f, 21.0f, 6.0f)
                    close()
                    moveTo(19.0f, 19.48f)
                    curveToRelative(0f, 0.72f, -0.73f, 1.2f, -1.39f, 0.92f)
                    lineTo(12.0f, 18.0f)
                    lineToRelative(-5.61f, 2.4f)
                    curveTo(5.73f, 20.69f, 5.0f, 20.2f, 5.0f, 19.48f)
                    verticalLineTo(5.0f)
                    curveToRelative(0f, -1.1f, 0.9f, -2.0f, 2f, -2.0f)
                    lineToRelative(7.0f, 0f)
                    curveToRelative(-0.63f, 0.84f, -1.0f, 1.87f, -1.0f, 3.0f)
                    curveToRelative(0f, 2.76f, 2.24f, 5.0f, 5.0f, 5.0f)
                    curveToRelative(0.34f, 0f, 0.68f, -0.03f, 1f, -0.1f)
                    verticalLineTo(19.48f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val Wifi: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.Wifi",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(2.06f, 10.06f)
                    curveToRelative(0.51f, 0.51f, 1.32f, 0.56f, 1.87f, 0.1f)
                    curveToRelative(4.67f, -3.84f, 11.45f, -3.84f, 16.13f, -0.01f)
                    curveToRelative(0.56f, 0.46f, 1.38f, 0.42f, 1.89f, -0.09f)
                    curveToRelative(0.59f, -0.59f, 0.55f, -1.57f, -0.1f, -2.1f)
                    curveToRelative(-5.71f, -4.67f, -13.97f, -4.67f, -19.69f, 0f)
                    curveToRelative(-0.65f, 0.52f, -0.7f, 1.5f, -0.1f, 2.1f)
                    close()
                    moveTo(9.82f, 17.82f)
                    lineToRelative(1.47f, 1.47f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    lineToRelative(1.47f, -1.47f)
                    curveToRelative(0.47f, -0.47f, 0.37f, -1.28f, -0.23f, -1.59f)
                    curveToRelative(-1.22f, -0.63f, -2.68f, -0.63f, -3.91f, 0f)
                    curveToRelative(-0.57f, 0.31f, -0.68f, 1.12f, -0.21f, 1.59f)
                    close()
                    moveTo(6.09f, 14.09f)
                    curveToRelative(0.49f, 0.49f, 1.26f, 0.54f, 1.83f, 0.13f)
                    curveToRelative(2.44f, -1.73f, 5.72f, -1.73f, 8.16f, 0f)
                    curveToRelative(0.57f, 0.4f, 1.34f, 0.36f, 1.83f, -0.13f)
                    lineToRelative(0.01f, -0.01f)
                    curveToRelative(0.6f, -0.6f, 0.56f, -1.62f, -0.13f, -2.11f)
                    curveToRelative(-3.44f, -2.49f, -8.13f, -2.49f, -11.58f, 0f)
                    curveToRelative(-0.69f, 0.5f, -0.73f, 1.51f, -0.12f, 2.12f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val WifiOff: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.WifiOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(20.06f, 10.14f)
                    curveToRelative(0.56f, 0.46f, 1.38f, 0.42f, 1.89f, -0.09f)
                    curveToRelative(0.59f, -0.59f, 0.55f, -1.57f, -0.1f, -2.1f)
                    curveToRelative(-3.59f, -2.94f, -8.2f, -4.03f, -12.55f, -3.26f)
                    lineToRelative(2.59f, 2.59f)
                    curveToRelative(2.89f, -0.03f, 5.8f, 0.92f, 8.17f, 2.86f)
                    close()
                    moveTo(17.79f, 11.97f)
                    curveToRelative(-0.78f, -0.57f, -1.63f, -1.0f, -2.52f, -1.3f)
                    lineToRelative(2.95f, 2.95f)
                    curveToRelative(0.24f, -0.58f, 0.1f, -1.27f, -0.43f, -1.65f)
                    close()
                    moveTo(13.95f, 16.23f)
                    curveToRelative(-1.22f, -0.63f, -2.68f, -0.63f, -3.91f, 0f)
                    curveToRelative(-0.59f, 0.31f, -0.7f, 1.12f, -0.23f, 1.59f)
                    lineToRelative(1.47f, 1.47f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    lineToRelative(1.47f, -1.47f)
                    curveToRelative(0.49f, -0.47f, 0.39f, -1.28f, -0.21f, -1.59f)
                    close()
                    moveTo(19.68f, 17.9f)
                    lineTo(4.12f, 2.34f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    lineTo(5.05f, 6.1f)
                    curveToRelative(-1.01f, 0.5f, -1.99f, 1.11f, -2.89f, 1.85f)
                    curveToRelative(-0.65f, 0.53f, -0.69f, 1.51f, -0.1f, 2.1f)
                    curveToRelative(0.51f, 0.51f, 1.32f, 0.56f, 1.87f, 0.1f)
                    curveToRelative(1f, -0.82f, 2.1f, -1.46f, 3.25f, -1.93f)
                    lineToRelative(2.23f, 2.23f)
                    curveToRelative(-1.13f, 0.3f, -2.21f, 0.8f, -3.19f, 1.51f)
                    curveToRelative(-0.69f, 0.5f, -0.73f, 1.51f, -0.13f, 2.11f)
                    lineToRelative(0.01f, 0.01f)
                    curveToRelative(0.49f, 0.49f, 1.26f, 0.54f, 1.83f, 0.13f)
                    curveToRelative(1.19f, -0.84f, 2.58f, -1.26f, 3.97f, -1.29f)
                    lineToRelative(6.37f, 6.37f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    curveToRelative(0.39f, -0.37f, 0.39f, -1.0f, 0f, -1.39f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val Router: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.Router",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(11.45f, 5.55f)
                    curveToRelative(0.19f, 0.19f, 0.5f, 0.21f, 0.72f, 0.04f)
                    curveTo(13.3f, 4.69f, 14.65f, 4.2f, 16.0f, 4.2f)
                    reflectiveCurveToRelative(2.7f, 0.49f, 3.84f, 1.39f)
                    curveToRelative(0.21f, 0.17f, 0.52f, 0.15f, 0.72f, -0.04f)
                    lineToRelative(0.04f, -0.05f)
                    curveToRelative(0.22f, -0.22f, 0.21f, -0.59f, -0.03f, -0.8f)
                    curveTo(19.24f, 3.57f, 17.62f, 3.0f, 16.0f, 3.0f)
                    reflectiveCurveToRelative(-3.24f, 0.57f, -4.57f, 1.7f)
                    curveToRelative(-0.24f, 0.21f, -0.26f, 0.57f, -0.03f, 0.8f)
                    lineToRelative(0.05f, 0.05f)
                    close()
                    moveTo(13.15f, 6.31f)
                    curveToRelative(-0.25f, 0.2f, -0.26f, 0.58f, -0.04f, 0.8f)
                    lineToRelative(0.04f, 0.04f)
                    curveToRelative(0.2f, 0.2f, 0.5f, 0.2f, 0.72f, 0.04f)
                    curveToRelative(0.63f, -0.48f, 1.38f, -0.69f, 2.13f, -0.69f)
                    reflectiveCurveToRelative(1.5f, 0.21f, 2.13f, 0.68f)
                    curveToRelative(0.22f, 0.17f, 0.53f, 0.16f, 0.72f, -0.04f)
                    lineToRelative(0.04f, -0.04f)
                    curveToRelative(0.23f, -0.23f, 0.21f, -0.6f, -0.04f, -0.8f)
                    curveToRelative(-0.83f, -0.64f, -1.84f, -1.0f, -2.85f, -1.0f)
                    reflectiveCurveToRelative(-2.02f, 0.36f, -2.85f, 1.01f)
                    close()
                    moveTo(19.0f, 13.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(-3.0f)
                    curveToRelative(0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1f)
                    verticalLineToRelative(3.0f)
                    lineTo(5.0f, 13.0f)
                    curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(4.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(14.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    verticalLineToRelative(-4.0f)
                    curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    close()
                    moveTo(8.0f, 18.0f)
                    lineTo(6.0f, 18.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(2f)
                    close()
                    moveTo(11.5f, 18.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(2f)
                    close()
                    moveTo(15.0f, 18.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(2f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val Speed: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.Speed",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(19.46f, 10.0f)
                    arcToRelative(1f, 1f, 0f, false, false, -0.07f, 1f)
                    arcToRelative(7.55f, 7.55f, 0f, false, true, 0.52f, 1.81f)
                    arcToRelative(8.0f, 8.0f, 0f, false, true, -0.69f, 4.73f)
                    arcToRelative(1f, 1f, 0f, false, true, -0.89f, 0.53f)
                    horizontalLineTo(5.68f)
                    arcToRelative(1f, 1f, 0f, false, true, -0.89f, -0.54f)
                    arcTo(8.0f, 8.0f, 0f, false, true, 13.0f, 6.06f)
                    arcToRelative(7.69f, 7.69f, 0f, false, true, 2.11f, 0.56f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, -0.07f)
                    arcToRelative(1f, 1f, 0f, false, false, -0.17f, -1.76f)
                    arcTo(10.0f, 10.0f, 0f, false, false, 3.35f, 19.0f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.72f, 1f)
                    horizontalLineToRelative(13.85f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.74f, -1.0f)
                    arcToRelative(10.0f, 10.0f, 0f, false, false, 0.55f, -8.89f)
                    arcToRelative(1f, 1f, 0f, false, false, -1.75f, -0.11f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(10.59f, 12.59f)
                    arcToRelative(2f, 2f, 0f, false, false, 2.83f, 2.83f)
                    lineToRelative(5.66f, -8.49f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val ArrowDownward: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.ArrowDownward",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(11.0f, 5.0f)
                    verticalLineToRelative(11.17f)
                    lineToRelative(-4.88f, -4.88f)
                    curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    lineToRelative(6.59f, 6.59f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    lineToRelative(6.59f, -6.59f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
                    lineTo(13.0f, 16.17f)
                    verticalLineTo(5.0f)
                    curveToRelative(0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val ArrowUpward: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.ArrowUpward",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(13.0f, 19.0f)
                    verticalLineTo(7.83f)
                    lineToRelative(4.88f, 4.88f)
                    curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.42f, 0f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
                    lineToRelative(-6.59f, -6.59f)
                    curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
                    lineToRelative(-6.6f, 6.58f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    lineTo(11.0f, 7.83f)
                    verticalLineTo(19.0f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    reflectiveCurveToRelative(1f, -0.45f, 1f, -1.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val ExpandLess: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.ExpandLess",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(11.29f, 8.71f)
                    lineTo(6.7f, 13.3f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    lineTo(12.0f, 10.83f)
                    lineToRelative(3.88f, 3.88f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
                    lineTo(12.7f, 8.71f)
                    curveToRelative(-0.38f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val SignalWifi4Bar: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.SignalWifi4Bar",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(23.64f, 7.0f)
                    curveToRelative(-0.45f, -0.34f, -4.93f, -4.0f, -11.64f, -4.0f)
                    curveTo(5.28f, 3.0f, 0.81f, 6.66f, 0.36f, 7.0f)
                    lineToRelative(10.08f, 12.56f)
                    curveToRelative(0.8f, 1f, 2.32f, 1f, 3.12f, 0f)
                    lineTo(23.64f, 7.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val OpenInBrowser: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.OpenInBrowser",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(19.0f, 4.0f)
                    lineTo(5.0f, 4.0f)
                    curveToRelative(-1.11f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(12.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    lineTo(5.0f, 18.0f)
                    lineTo(5.0f, 8.0f)
                    horizontalLineToRelative(14.0f)
                    verticalLineToRelative(10.0f)
                    horizontalLineToRelative(-3.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, 0.45f, -1.0f, 1f)
                    reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    lineTo(21.0f, 6.0f)
                    curveToRelative(0f, -1.1f, -0.89f, -2.0f, -2.0f, -2.0f)
                    close()
                    moveTo(11.65f, 10.35f)
                    lineToRelative(-2.79f, 2.79f)
                    curveToRelative(-0.32f, 0.32f, -0.1f, 0.86f, 0.35f, 0.86f)
                    lineTo(11.0f, 14.0f)
                    verticalLineToRelative(5.0f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    reflectiveCurveToRelative(1f, -0.45f, 1f, -1.0f)
                    verticalLineToRelative(-5.0f)
                    horizontalLineToRelative(1.79f)
                    curveToRelative(0.45f, 0f, 0.67f, -0.54f, 0.35f, -0.85f)
                    lineToRelative(-2.79f, -2.79f)
                    curveToRelative(-0.19f, -0.2f, -0.51f, -0.2f, -0.7f, -0.01f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val WarningAmber: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.WarningAmber",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(12.0f, 5.99f)
                    lineTo(19.53f, 19.0f)
                    lineTo(4.47f, 19.0f)
                    lineTo(12.0f, 5.99f)
                    moveTo(2.74f, 18.0f)
                    curveToRelative(-0.77f, 1.33f, 0.19f, 3.0f, 1.73f, 3.0f)
                    horizontalLineToRelative(15.06f)
                    curveToRelative(1.54f, 0f, 2.5f, -1.67f, 1.73f, -3.0f)
                    lineTo(13.73f, 4.99f)
                    curveToRelative(-0.77f, -1.33f, -2.69f, -1.33f, -3.46f, 0f)
                    lineTo(2.74f, 18.0f)
                    close()
                    moveTo(11.0f, 11.0f)
                    verticalLineToRelative(2f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    reflectiveCurveToRelative(1f, -0.45f, 1f, -1.0f)
                    verticalLineToRelative(-2.0f)
                    curveToRelative(0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1f)
                    close()
                    moveTo(11.0f, 16.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(-2.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val DeleteOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.DeleteOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(6.0f, 19.0f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(8.0f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    lineTo(18.0f, 9.0f)
                    curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    lineTo(8.0f, 7.0f)
                    curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
                    verticalLineToRelative(10.0f)
                    close()
                    moveTo(9.0f, 9.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                    verticalLineToRelative(8.0f)
                    curveToRelative(0f, 0.55f, -0.45f, 1f, -1.0f, 1f)
                    lineTo(9.0f, 19.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineToRelative(-8.0f)
                    curveToRelative(0f, -0.55f, 0.45f, -1.0f, 1f, -1.0f)
                    close()
                    moveTo(15.5f, 4.0f)
                    lineToRelative(-0.71f, -0.71f)
                    curveToRelative(-0.18f, -0.18f, -0.44f, -0.29f, -0.7f, -0.29f)
                    lineTo(9.91f, 3.0f)
                    curveToRelative(-0.26f, 0f, -0.52f, 0.11f, -0.7f, 0.29f)
                    lineTo(8.5f, 4.0f)
                    lineTo(6.0f, 4.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, 0.45f, -1.0f, 1f)
                    reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
                    horizontalLineToRelative(12.0f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineToRelative(-2.5f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val Link: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.Link",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(17.0f, 7.0f)
                    horizontalLineToRelative(-3.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, 0.45f, -1.0f, 1f)
                    reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(1.65f, 0f, 3.0f, 1.35f, 3.0f, 3.0f)
                    reflectiveCurveToRelative(-1.35f, 3.0f, -3.0f, 3.0f)
                    horizontalLineToRelative(-3.0f)
                    curveToRelative(-0.55f, 0f, -1.0f, 0.45f, -1.0f, 1f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(2.76f, 0f, 5.0f, -2.24f, 5.0f, -5.0f)
                    reflectiveCurveTo(19.76f, 7.0f, 17.0f, 7.0f)
                    close()
                    moveTo(8.0f, 12.0f)
                    curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineTo(9.0f)
                    curveTo(8.45f, 11.0f, 8.0f, 11.45f, 8.0f, 12.0f)
                    close()
                    moveTo(10.0f, 15.0f)
                    horizontalLineTo(7.0f)
                    curveToRelative(-1.65f, 0f, -3.0f, -1.35f, -3.0f, -3.0f)
                    reflectiveCurveToRelative(1.35f, -3.0f, 3.0f, -3.0f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineTo(7.0f)
                    curveToRelative(-2.76f, 0f, -5.0f, 2.24f, -5.0f, 5.0f)
                    reflectiveCurveToRelative(2.24f, 5.0f, 5.0f, 5.0f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1.0f)
                    curveTo(11.0f, 15.45f, 10.55f, 15.0f, 10.0f, 15.0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val ErrorOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.ErrorOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(12.0f, 7.0f)
                    curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                    verticalLineToRelative(4.0f)
                    curveToRelative(0f, 0.55f, -0.45f, 1f, -1.0f, 1f)
                    reflectiveCurveToRelative(-1.0f, -0.45f, -1.0f, -1.0f)
                    lineTo(11.0f, 8.0f)
                    curveToRelative(0f, -0.55f, 0.45f, -1.0f, 1f, -1.0f)
                    close()
                    moveTo(11.99f, 2f)
                    curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12.0f)
                    reflectiveCurveToRelative(4.47f, 10.0f, 9.99f, 10.0f)
                    curveTo(17.52f, 22.0f, 22.0f, 17.52f, 22.0f, 12.0f)
                    reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
                    close()
                    moveTo(12.0f, 20.0f)
                    curveToRelative(-4.42f, 0f, -8.0f, -3.58f, -8.0f, -8.0f)
                    reflectiveCurveToRelative(3.58f, -8.0f, 8.0f, -8.0f)
                    reflectiveCurveToRelative(8.0f, 3.58f, 8.0f, 8.0f)
                    reflectiveCurveToRelative(-3.58f, 8.0f, -8.0f, 8.0f)
                    close()
                    moveTo(13.0f, 17.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(2f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val ContactSupport: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.ContactSupport",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(11.5f, 2f)
                    curveTo(6.81f, 2f, 3.0f, 5.81f, 3.0f, 10.5f)
                    reflectiveCurveTo(6.81f, 19.0f, 11.5f, 19.0f)
                    horizontalLineToRelative(0.5f)
                    verticalLineToRelative(3.0f)
                    curveToRelative(4.86f, -2.34f, 8.0f, -7.0f, 8.0f, -11.5f)
                    curveTo(20.0f, 5.81f, 16.19f, 2f, 11.5f, 2f)
                    close()
                    moveTo(12.5f, 16.5f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(2f)
                    verticalLineToRelative(2f)
                    close()
                    moveTo(12.9f, 11.72f)
                    curveToRelative(-0.01f, 0.01f, -0.02f, 0.03f, -0.03f, 0.05f)
                    curveToRelative(-0.05f, 0.08f, -0.1f, 0.16f, -0.14f, 0.24f)
                    curveToRelative(-0.02f, 0.03f, -0.03f, 0.07f, -0.04f, 0.11f)
                    curveToRelative(-0.03f, 0.07f, -0.06f, 0.14f, -0.08f, 0.21f)
                    curveToRelative(-0.07f, 0.21f, -0.1f, 0.43f, -0.1f, 0.68f)
                    lineTo(10.5f, 13.01f)
                    curveToRelative(0f, -0.51f, 0.08f, -0.94f, 0.2f, -1.3f)
                    curveToRelative(0f, -0.01f, 0f, -0.02f, 0.01f, -0.03f)
                    curveToRelative(0.01f, -0.04f, 0.04f, -0.06f, 0.05f, -0.1f)
                    curveToRelative(0.06f, -0.16f, 0.13f, -0.3f, 0.22f, -0.44f)
                    curveToRelative(0.03f, -0.05f, 0.07f, -0.1f, 0.1f, -0.15f)
                    curveToRelative(0.03f, -0.04f, 0.05f, -0.09f, 0.08f, -0.12f)
                    lineToRelative(0.01f, 0.01f)
                    curveToRelative(0.84f, -1.1f, 2.21f, -1.44f, 2.32f, -2.68f)
                    curveToRelative(0.09f, -0.98f, -0.61f, -1.93f, -1.57f, -2.13f)
                    curveToRelative(-1.04f, -0.22f, -1.98f, 0.39f, -2.3f, 1.28f)
                    curveToRelative(-0.14f, 0.36f, -0.47f, 0.65f, -0.88f, 0.65f)
                    horizontalLineToRelative(-0.2f)
                    curveToRelative(-0.6f, 0f, -1.04f, -0.59f, -0.87f, -1.17f)
                    curveToRelative(0.55f, -1.82f, 2.37f, -3.09f, 4.43f, -2.79f)
                    curveToRelative(1.69f, 0.25f, 3.04f, 1.64f, 3.33f, 3.33f)
                    curveToRelative(0.44f, 2.44f, -1.63f, 3.03f, -2.53f, 4.35f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val Public: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.Public",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(12.0f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12.0f)
                    reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
                    reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
                    reflectiveCurveTo(17.52f, 2f, 12.0f, 2f)
                    close()
                    moveTo(11.0f, 19.93f)
                    curveToRelative(-3.95f, -0.49f, -7.0f, -3.85f, -7.0f, -7.93f)
                    curveToRelative(0f, -0.62f, 0.08f, -1.21f, 0.21f, -1.79f)
                    lineTo(9.0f, 15.0f)
                    verticalLineToRelative(1f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    verticalLineToRelative(1.93f)
                    close()
                    moveTo(17.9f, 17.39f)
                    curveToRelative(-0.26f, -0.81f, -1.0f, -1.39f, -1.9f, -1.39f)
                    horizontalLineToRelative(-1.0f)
                    verticalLineToRelative(-3.0f)
                    curveToRelative(0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    lineTo(8.0f, 12.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(2f)
                    curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1.0f)
                    lineTo(11.0f, 7.0f)
                    horizontalLineToRelative(2f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
                    verticalLineToRelative(-0.41f)
                    curveToRelative(2.93f, 1.19f, 5.0f, 4.06f, 5.0f, 7.41f)
                    curveToRelative(0f, 2.08f, -0.8f, 3.97f, -2.1f, 5.39f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val Security: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.Security",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(11.19f, 1.36f)
                    lineToRelative(-7.0f, 3.11f)
                    curveTo(3.47f, 4.79f, 3.0f, 5.51f, 3.0f, 6.3f)
                    verticalLineTo(11.0f)
                    curveToRelative(0f, 5.55f, 3.84f, 10.74f, 9.0f, 12.0f)
                    curveToRelative(5.16f, -1.26f, 9.0f, -6.45f, 9.0f, -12.0f)
                    verticalLineTo(6.3f)
                    curveToRelative(0f, -0.79f, -0.47f, -1.51f, -1.19f, -1.83f)
                    lineToRelative(-7.0f, -3.11f)
                    curveToRelative(-0.51f, -0.23f, -1.11f, -0.23f, -1.62f, 0f)
                    close()
                    moveTo(12.0f, 11.99f)
                    horizontalLineToRelative(7.0f)
                    curveToRelative(-0.53f, 4.12f, -3.28f, 7.79f, -7.0f, 8.94f)
                    verticalLineTo(12.0f)
                    horizontalLineTo(5.0f)
                    verticalLineTo(6.3f)
                    lineToRelative(7.0f, -3.11f)
                    verticalLineToRelative(8.8f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

    val VerifiedUser: ImageVector by lazy {
        ImageVector.Builder(
            name = "Rounded.VerifiedUser",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = false,
        ).apply {
            addPath(
                pathData = PathBuilder().apply {
                    moveTo(11.19f, 1.36f)
                    lineToRelative(-7.0f, 3.11f)
                    curveTo(3.47f, 4.79f, 3.0f, 5.51f, 3.0f, 6.3f)
                    lineTo(3.0f, 11.0f)
                    curveToRelative(0f, 5.55f, 3.84f, 10.74f, 9.0f, 12.0f)
                    curveToRelative(5.16f, -1.26f, 9.0f, -6.45f, 9.0f, -12.0f)
                    lineTo(21.0f, 6.3f)
                    curveToRelative(0f, -0.79f, -0.47f, -1.51f, -1.19f, -1.83f)
                    lineToRelative(-7.0f, -3.11f)
                    curveToRelative(-0.51f, -0.23f, -1.11f, -0.23f, -1.62f, 0f)
                    close()
                    moveTo(9.29f, 16.29f)
                    lineTo(6.7f, 13.7f)
                    curveToRelative(-0.39f, -0.39f, -0.39f, -1.02f, 0f, -1.41f)
                    curveToRelative(0.39f, -0.39f, 1.02f, -0.39f, 1.41f, 0f)
                    lineTo(10.0f, 14.17f)
                    lineToRelative(5.88f, -5.88f)
                    curveToRelative(0.39f, -0.39f, 1.02f, -0.39f, 1.41f, 0f)
                    curveToRelative(0.39f, 0.39f, 0.39f, 1.02f, 0f, 1.41f)
                    lineToRelative(-6.59f, 6.59f)
                    curveToRelative(-0.38f, 0.39f, -1.02f, 0.39f, -1.41f, 0f)
                    close()
                }.nodes,
                pathFillType = PathFillType.NonZero,
                fill = SolidColor(Color.Black),
            )
        }.build()
    }

}
