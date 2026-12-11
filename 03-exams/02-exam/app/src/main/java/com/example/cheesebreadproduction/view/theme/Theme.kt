package com.example.cheesebreadproduction.view.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = GoldenCrust,
    onPrimary = OnGoldenCrust,
    primaryContainer = CheeseCream,
    onPrimaryContainer = OnCheeseCream,
    secondary = CoffeeBrown,
    onSecondary = OnCoffeeBrown,
    secondaryContainer = LightCoffee,
    onSecondaryContainer = OnLightCoffee,
    tertiary = HerbGreen,
    onTertiary = OnHerbGreen,
    tertiaryContainer = LightHerb,
    onTertiaryContainer = OnLightHerb,
    background = WarmWhite,
    onBackground = WarmBlack,
    surface = WarmWhite,
    onSurface = WarmBlack,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = OnWarmSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldenCrustDark,
    onPrimary = OnGoldenCrustDark,
    primaryContainer = CheeseCreamDark,
    onPrimaryContainer = OnCheeseCreamDark,
    secondary = CoffeeBrownDark,
    onSecondary = OnCoffeeBrownDark,
    secondaryContainer = LightCoffeeDark,
    onSecondaryContainer = OnLightCoffeeDark,
    tertiary = HerbGreenDark,
    onTertiary = OnHerbGreenDark,
    tertiaryContainer = LightHerbDark,
    onTertiaryContainer = OnLightHerbDark,
    background = WarmBlackBackground,
    onBackground = WarmWhiteText,
    surface = WarmBlackBackground,
    onSurface = WarmWhiteText,
    surfaceVariant = WarmSurfaceVariantDark,
    onSurfaceVariant = OnWarmSurfaceVariantDark,
    outline = WarmOutlineDark,
    outlineVariant = WarmOutlineVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark
)

@Composable
fun CheeseBreadProductionTheme(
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
