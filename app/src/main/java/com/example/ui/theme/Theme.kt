package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class FinanceExtendedColors(
    val positive: Color,
    val positiveContainer: Color,
    val negative: Color,
    val negativeContainer: Color,
    val burgundy: Color,
    val burgundyRich: Color,
    val champagne: Color,
    val terracotta: Color,
    val softSurface: Color,
    val border: Color,
    val heroText: Color,
    val mutedText: Color,
    val isDark: Boolean
)

val LocalFinanceColors = staticCompositionLocalOf {
    FinanceExtendedColors(
        positive = PositiveJade,
        positiveContainer = PositiveJadeContainer,
        negative = NegativeCrimson,
        negativeContainer = NegativeCrimsonContainer,
        burgundy = BurgundyDeep,
        burgundyRich = BurgundyRich,
        champagne = ChampagnePeach,
        terracotta = RoseTerracotta,
        softSurface = SilkBlush,
        border = SilkBorder,
        heroText = ChampagneBright,
        mutedText = MauveMuted,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = BurgundyDeep,
    onPrimary = ChampagneBright,
    primaryContainer = ChampagnePeach,
    onPrimaryContainer = BurgundyDeep,
    secondary = BurgundyRich,
    onSecondary = ChampagneBright,
    secondaryContainer = SilkBlush,
    onSecondaryContainer = BurgundyInk,
    tertiary = RoseTerracotta,
    onTertiary = Color.White,
    background = SilkBg,
    onBackground = BurgundyInk,
    surface = SilkCard,
    onSurface = BurgundyInk,
    surfaceVariant = SilkBlush,
    onSurfaceVariant = MauveMuted,
    outline = SilkBorder,
    error = NegativeCrimson,
    onError = Color.White,
    errorContainer = NegativeCrimsonContainer,
    onErrorContainer = NegativeCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = ChampagnePeach,
    onPrimary = BurgundyDeep,
    primaryContainer = BordeauxElevated,
    onPrimaryContainer = ChampagnePeach,
    secondary = RoseTerracotta,
    onSecondary = BordeauxNightBg,
    secondaryContainer = BordeauxElevated,
    onSecondaryContainer = ChampagneInk,
    tertiary = BurgundyRich,
    onTertiary = ChampagneBright,
    background = BordeauxNightBg,
    onBackground = ChampagneInk,
    surface = BordeauxCard,
    onSurface = ChampagneInk,
    surfaceVariant = BordeauxElevated,
    onSurfaceVariant = ChampagneMuted,
    outline = BordeauxBorder,
    error = BordeauxNegative,
    onError = BordeauxNightBg,
    errorContainer = Color(0xFF4A1720),
    onErrorContainer = BordeauxNegative
)

@Composable
fun MyFinancesTheme(
    darkTheme: Boolean = false,
    isBengali: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = if (darkTheme) {
        FinanceExtendedColors(
            positive = BordeauxPositive,
            positiveContainer = Color(0xFF17382D),
            negative = BordeauxNegative,
            negativeContainer = Color(0xFF4A1720),
            burgundy = BurgundyDeep,
            burgundyRich = BurgundyRich,
            champagne = ChampagnePeach,
            terracotta = RoseTerracotta,
            softSurface = BordeauxElevated,
            border = BordeauxBorder,
            heroText = ChampagneBright,
            mutedText = ChampagneMuted,
            isDark = true
        )
    } else {
        FinanceExtendedColors(
            positive = PositiveJade,
            positiveContainer = PositiveJadeContainer,
            negative = NegativeCrimson,
            negativeContainer = NegativeCrimsonContainer,
            burgundy = BurgundyDeep,
            burgundyRich = BurgundyRich,
            champagne = ChampagnePeach,
            terracotta = RoseTerracotta,
            softSurface = SilkBlush,
            border = SilkBorder,
            heroText = ChampagneBright,
            mutedText = MauveMuted,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalFinanceColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(isBengali),
            content = content
        )
    }
}
