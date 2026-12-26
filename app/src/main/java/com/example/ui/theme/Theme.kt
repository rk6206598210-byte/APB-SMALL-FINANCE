package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = WarmGoldSecondary,
    onSecondary = OnWarmGoldSecondary,
    secondaryContainer = WarmGoldContainer,
    onSecondaryContainer = OnWarmGoldContainer,
    tertiary = DeepTealTertiary,
    onTertiary = OnDeepTealTertiary,
    tertiaryContainer = DeepTealContainer,
    onTertiaryContainer = OnDeepTealContainer,
    background = WarmIvoryBackground,
    onBackground = OnWarmIvoryBackground,
    surface = PurePaperSurface,
    onSurface = OnPurePaperSurface,
    surfaceVariant = SoftSageSurfaceVariant,
    onSurfaceVariant = OnSoftSageSurfaceVariant,
    outline = SubtleSageOutline,
    outlineVariant = SubtleSageOutlineVariant,
    error = AlertCrimson,
    onError = OnAlertCrimson,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = OnAlertCrimsonContainer,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = OnDarkEmeraldPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = OnDarkEmeraldContainer,
    secondary = DarkWarmGoldSecondary,
    onSecondary = OnDarkWarmGoldSecondary,
    secondaryContainer = DarkWarmGoldContainer,
    onSecondaryContainer = OnDarkWarmGoldContainer,
    tertiary = DarkTealTertiary,
    onTertiary = OnDarkTealTertiary,
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = OnDarkTealContainer,
    background = ForestBackground,
    onBackground = OnForestBackground,
    surface = ForestSurface,
    onSurface = OnForestSurface,
    surfaceVariant = ForestSurfaceVariant,
    onSurfaceVariant = OnForestSurfaceVariant,
    outline = ForestOutline,
    outlineVariant = ForestOutlineVariant,
    error = AlertCrimsonContainer,
    onError = OnAlertCrimsonContainer,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LoanSaathiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
