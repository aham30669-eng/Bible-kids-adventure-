package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StorybookColorScheme = lightColorScheme(
    primary = RoyalSapphire,
    onPrimary = WarmWhite,
    primaryContainer = SkyBlueLight,
    onPrimaryContainer = RoyalSapphireDark,
    secondary = OliveMeadow,
    onSecondary = WarmWhite,
    secondaryContainer = OliveMeadowLight,
    onSecondaryContainer = OliveMeadow,
    tertiary = WarmCoral,
    onTertiary = WarmWhite,
    tertiaryContainer = WarmCoralLight,
    onTertiaryContainer = WarmCoral,
    background = CreamParchment,
    onBackground = InkPrimary,
    surface = WarmWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftSand,
    onSurfaceVariant = InkSecondary,
    outline = SoftBorder,
    error = WrongRed,
    onError = WarmWhite,
    errorContainer = WrongRedBg,
    onErrorContainer = WrongRed,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun BibleKidsTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = StorybookColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
