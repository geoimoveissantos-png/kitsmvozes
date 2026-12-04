package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val KnightCockpitColorScheme = darkColorScheme(
    primary = KittCrimson,
    onPrimary = CockpitWhite,
    primaryContainer = KittCrimsonDim,
    onPrimaryContainer = KittCrimsonGlow,
    secondary = TeslaCyan,
    onSecondary = CockpitInk,
    secondaryContainer = TeslaCyanDim,
    onSecondaryContainer = TeslaCyan,
    tertiary = KittAmberYellow,
    onTertiary = CockpitInk,
    tertiaryContainer = KittAmberDim,
    onTertiaryContainer = KittAmberYellow,
    background = ObsidianVoid,
    onBackground = CockpitWhite,
    surface = CarbonConsole,
    onSurface = CockpitWhite,
    surfaceVariant = CarbonPanel,
    onSurfaceVariant = CockpitSilver,
    outline = SteelBorder,
    outlineVariant = CarbonElevated,
    error = KittCrimsonGlow,
    onError = CockpitInk
)

private val CockpitShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun KnightAiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KnightCockpitColorScheme,
        typography = CockpitTypography,
        shapes = CockpitShapes,
        content = content
    )
}
