package com.example.candysales.view.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Caramel,
    onPrimary = OnCaramel,
    primaryContainer = MilkCream,
    onPrimaryContainer = OnMilkCream,
    secondary = FigWine,
    onSecondary = OnFigWine,
    secondaryContainer = LightFig,
    onSecondaryContainer = OnLightFig,
    tertiary = Pumpkin,
    onTertiary = OnPumpkin,
    tertiaryContainer = LightPumpkin,
    onTertiaryContainer = OnLightPumpkin,
    background = SugarWhite,
    onBackground = CocoaBlack,
    surface = SugarWhite,
    onSurface = CocoaBlack,
    surfaceVariant = SugarSurfaceVariant,
    onSurfaceVariant = OnSugarSurfaceVariant,
    outline = SugarOutline,
    outlineVariant = SugarOutlineVariant,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CaramelDark,
    onPrimary = OnCaramelDark,
    primaryContainer = MilkCreamDark,
    onPrimaryContainer = OnMilkCreamDark,
    secondary = FigWineDark,
    onSecondary = OnFigWineDark,
    secondaryContainer = LightFigDark,
    onSecondaryContainer = OnLightFigDark,
    tertiary = PumpkinDark,
    onTertiary = OnPumpkinDark,
    tertiaryContainer = LightPumpkinDark,
    onTertiaryContainer = OnLightPumpkinDark,
    background = CocoaBackground,
    onBackground = SugarText,
    surface = CocoaBackground,
    onSurface = SugarText,
    surfaceVariant = SugarSurfaceVariantDark,
    onSurfaceVariant = OnSugarSurfaceVariantDark,
    outline = SugarOutlineDark,
    outlineVariant = SugarOutlineVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark
)

@Composable
fun CandySalesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
