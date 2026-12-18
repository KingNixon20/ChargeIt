package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MonolithColorScheme = darkColorScheme(
    primary = SterlingPlatinum,
    onPrimary = ObsidianVoid,
    primaryContainer = TitaniumSurface,
    onPrimaryContainer = PureWhiteSpecular,
    secondary = BrushedSilver,
    onSecondary = ObsidianVoid,
    secondaryContainer = GraphiteElevated,
    onSecondaryContainer = SterlingPlatinum,
    tertiary = SatinAluminum,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = SterlingPlatinum,
    surface = ObsidianVoid,
    onSurface = SterlingPlatinum,
    surfaceVariant = GraphiteElevated,
    onSurfaceVariant = MutedPewter,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = CarbonBase,
    surfaceContainer = GraphiteElevated,
    surfaceContainerHigh = TitaniumSurface,
    surfaceContainerHighest = AnodizedHigh,
    outline = ChromeBorder,
    outlineVariant = GunmetalStroke,
    error = DestructiveMuted,
    errorContainer = DestructiveContainer,
    onError = ObsidianVoid,
    onErrorContainer = DestructiveMuted
)

val MonolithShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MonolithTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MonolithColorScheme,
        typography = MonolithTypography,
        shapes = MonolithShapes,
        content = content
    )
}
