package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val NetLoginColorScheme = darkColorScheme(
    primary = TechCyanAccent,
    onPrimary = TechBlueAbyss,
    primaryContainer = TechBluePrimary,
    onPrimaryContainer = NeutralWhite,
    secondary = TechCyanSoft,
    onSecondary = TechBlueAbyss,
    secondaryContainer = SurfaceElevatedDark,
    onSecondaryContainer = NeutralOffWhite,
    tertiary = StatusConnectedGreen,
    onTertiary = TechBlueAbyss,
    background = TechBlueAbyss,
    onBackground = NeutralWhite,
    surface = SurfaceCardDark,
    onSurface = NeutralWhite,
    surfaceVariant = SurfaceGlassDark,
    onSurfaceVariant = NeutralSlateLight,
    outline = NeutralBorderSubtle,
    outlineVariant = SurfaceElevatedDark,
    error = StatusErrorRed,
    onError = TechBlueAbyss,
    errorContainer = StatusErrorContainer,
    onErrorContainer = NeutralWhite,
)

private val NetLoginShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NetLoginTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = NetLoginColorScheme,
            typography = NetLoginTypography,
            shapes = NetLoginShapes,
            content = content,
        )
    }
}
