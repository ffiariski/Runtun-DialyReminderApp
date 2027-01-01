package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RuntunDarkColorScheme = darkColorScheme(
    primary = EmberDarkPrimary,
    onPrimary = EmberDarkOnPrimary,
    primaryContainer = EmberDarkPrimaryContainer,
    onPrimaryContainer = EmberDarkOnPrimaryContainer,
    secondary = AmberDarkSecondary,
    onSecondary = AmberDarkOnSecondary,
    secondaryContainer = AmberDarkSecondaryContainer,
    onSecondaryContainer = AmberDarkOnSecondaryContainer,
    tertiary = SageDarkTertiary,
    onTertiary = SageDarkOnTertiary,
    tertiaryContainer = SageDarkTertiaryContainer,
    onTertiaryContainer = SageDarkOnTertiaryContainer,
    background = ObsidianBackground,
    onBackground = ObsidianInk,
    surface = ObsidianSurface,
    onSurface = ObsidianInk,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = ObsidianMutedInk,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianOutlineStrong,
    outlineVariant = ObsidianOutline,
    error = DarkError,
    errorContainer = DarkErrorContainer
)

private val RuntunLightColorScheme = lightColorScheme(
    primary = EmberPrimary,
    onPrimary = EmberOnPrimary,
    primaryContainer = EmberPrimaryContainer,
    onPrimaryContainer = EmberOnPrimaryContainer,
    secondary = AmberSecondary,
    onSecondary = AmberOnSecondary,
    secondaryContainer = AmberSecondaryContainer,
    onSecondaryContainer = AmberOnSecondaryContainer,
    tertiary = SageTertiary,
    onTertiary = SageOnTertiary,
    tertiaryContainer = SageTertiaryContainer,
    onTertiaryContainer = SageOnTertiaryContainer,
    background = AlabasterBackground,
    onBackground = WarmInk,
    surface = PureSurface,
    onSurface = WarmInk,
    surfaceVariant = WarmSurfaceHigh,
    onSurfaceVariant = WarmMutedInk,
    surfaceContainerLowest = PureSurface,
    surfaceContainerLow = WarmSurfaceLow,
    surfaceContainer = PureSurface,
    surfaceContainerHigh = WarmSurfaceHigh,
    surfaceContainerHighest = WarmSurfaceHighest,
    outline = WarmOutlineStrong,
    outlineVariant = WarmOutline,
    error = SoftError,
    errorContainer = SoftErrorContainer
)

val RuntunShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RuntunTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Intentionally use Runtun's signature warm terracotta & sage palette instead of dynamic
    // wallpaper colors so the day streak identity remains distinct and cohesive.
    val colorScheme = if (darkTheme) RuntunDarkColorScheme else RuntunLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RuntunTypography,
        shapes = RuntunShapes,
        content = content
    )
}
