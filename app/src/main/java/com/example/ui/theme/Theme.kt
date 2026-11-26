package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GuidoLightColorScheme = lightColorScheme(
    primary = GuidoGreen,
    onPrimary = Color.White,
    primaryContainer = GuidoGreenLight,
    onPrimaryContainer = GuidoGreenDark,
    secondary = GuidoOrange,
    onSecondary = Color.White,
    secondaryContainer = GuidoOrangeSoft,
    onSecondaryContainer = GuidoOrangeDark,
    tertiary = GuidoBlue,
    onTertiary = Color.White,
    tertiaryContainer = GuidoBlueSoft,
    onTertiaryContainer = GuidoBlue,
    error = GuidoRed,
    onError = Color.White,
    errorContainer = GuidoRedSoft,
    onErrorContainer = GuidoRed,
    background = GuidoBackground,
    onBackground = GuidoTextPrimary,
    surface = GuidoSurface,
    onSurface = GuidoTextPrimary,
    surfaceVariant = GuidoGreenSoft,
    onSurfaceVariant = GuidoTextSecondary,
    outline = GuidoSurfaceBorder,
    outlineVariant = GuidoGreenBorder
)

val GuidoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun GuidoCafeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GuidoLightColorScheme,
        typography = AppTypography,
        shapes = GuidoShapes,
        content = content
    )
}
