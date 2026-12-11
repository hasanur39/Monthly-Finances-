package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
    val gold: Color,
    val espressoDark: Color,
    val espressoDeep: Color,
    val caramel: Color,
    val softSurface: Color,
    val border: Color,
    val heroText: Color,
    val mutedText: Color
)

val LocalFinanceColors = staticCompositionLocalOf {
    FinanceExtendedColors(
        positive = PositiveGreen,
        positiveContainer = PositiveContainer,
        negative = NegativeRed,
        negativeContainer = NegativeContainer,
        gold = WarmGold,
        espressoDark = EspressoDark,
        espressoDeep = EspressoDeep,
        caramel = Caramel,
        softSurface = CreamSurfaceVariant,
        border = CreamBorder,
        heroText = HeroText,
        mutedText = MutedText
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CoffeeBrown,
    onPrimary = HeroText,
    primaryContainer = CreamSurfaceVariant,
    onPrimaryContainer = EspressoDark,
    secondary = Caramel,
    onSecondary = HeroText,
    secondaryContainer = CreamBorder,
    onSecondaryContainer = WarmText,
    tertiary = WarmGold,
    onTertiary = EspressoDark,
    background = CreamBg,
    onBackground = WarmText,
    surface = CardCream,
    onSurface = WarmText,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = MutedText,
    outline = CreamBorder,
    error = NegativeRed,
    onError = Color.White,
    errorContainer = NegativeContainer,
    onErrorContainer = NegativeRed
)

private val DarkColorScheme = darkColorScheme(
    primary = WarmGold,
    onPrimary = EspressoDeep,
    primaryContainer = DarkSurfaceElevated,
    onPrimaryContainer = DarkText,
    secondary = Latte,
    onSecondary = EspressoDeep,
    secondaryContainer = DarkBorder,
    onSecondaryContainer = DarkText,
    tertiary = GoldTint,
    onTertiary = EspressoDeep,
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    error = DarkNegative,
    onError = EspressoDeep,
    errorContainer = Color(0xFF4B211E),
    onErrorContainer = DarkNegative
)

@Composable
fun MyFinancesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isBengali: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = if (darkTheme) {
        FinanceExtendedColors(
            positive = DarkPositive,
            positiveContainer = Color(0xFF1F3824),
            negative = DarkNegative,
            negativeContainer = Color(0xFF4B211E),
            gold = WarmGold,
            espressoDark = EspressoDark,
            espressoDeep = EspressoDeep,
            caramel = Caramel,
            softSurface = DarkSurfaceElevated,
            border = DarkBorder,
            heroText = HeroText,
            mutedText = DarkMuted
        )
    } else {
        FinanceExtendedColors(
            positive = PositiveGreen,
            positiveContainer = PositiveContainer,
            negative = NegativeRed,
            negativeContainer = NegativeContainer,
            gold = WarmGold,
            espressoDark = EspressoDark,
            espressoDeep = EspressoDeep,
            caramel = Caramel,
            softSurface = CreamSurfaceVariant,
            border = CreamBorder,
            heroText = HeroText,
            mutedText = MutedText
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
