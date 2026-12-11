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
    val accent: Color,
    val coral: Color,
    val peach: Color,
    val mint: Color,
    val softSurface: Color,
    val border: Color,
    val heroText: Color,
    val mutedText: Color,
    val isDark: Boolean
)

val LocalFinanceColors = staticCompositionLocalOf {
    FinanceExtendedColors(
        positive = PositiveEmerald,
        positiveContainer = PositiveMintContainer,
        negative = NegativeCoral,
        negativeContainer = NegativeCoralContainer,
        accent = VioletPrimary,
        coral = CoralAccent,
        peach = PeachWarm,
        mint = MintTeal,
        softSurface = LavenderMist,
        border = LilacBorder,
        heroText = HeroWhite,
        mutedText = SlateMuted,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = VioletPrimary,
    onPrimary = Color.White,
    primaryContainer = LavenderMist,
    onPrimaryContainer = VioletDeep,
    secondary = CoralAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFECE9),
    onSecondaryContainer = IndigoInk,
    tertiary = MintTeal,
    onTertiary = Color.White,
    background = FrostBg,
    onBackground = IndigoInk,
    surface = PureCard,
    onSurface = IndigoInk,
    surfaceVariant = LavenderMist,
    onSurfaceVariant = SlateMuted,
    outline = LilacBorder,
    error = NegativeCoral,
    onError = Color.White,
    errorContainer = NegativeCoralContainer,
    onErrorContainer = NegativeCoral
)

private val DarkColorScheme = darkColorScheme(
    primary = VioletSoft,
    onPrimary = MidnightBg,
    primaryContainer = MidnightSurfaceElevated,
    onPrimaryContainer = MidnightText,
    secondary = CoralAccent,
    onSecondary = MidnightBg,
    secondaryContainer = Color(0xFF3E2942),
    onSecondaryContainer = MidnightText,
    tertiary = MintTeal,
    onTertiary = MidnightBg,
    background = MidnightBg,
    onBackground = MidnightText,
    surface = MidnightSurface,
    onSurface = MidnightText,
    surfaceVariant = MidnightSurfaceElevated,
    onSurfaceVariant = MidnightMuted,
    outline = MidnightBorder,
    error = MidnightNegative,
    onError = MidnightBg,
    errorContainer = Color(0xFF472030),
    onErrorContainer = MidnightNegative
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
            positive = MidnightPositive,
            positiveContainer = Color(0xFF193C38),
            negative = MidnightNegative,
            negativeContainer = Color(0xFF472030),
            accent = VioletSoft,
            coral = CoralAccent,
            peach = PeachWarm,
            mint = MintTeal,
            softSurface = MidnightSurfaceElevated,
            border = MidnightBorder,
            heroText = HeroWhite,
            mutedText = MidnightMuted,
            isDark = true
        )
    } else {
        FinanceExtendedColors(
            positive = PositiveEmerald,
            positiveContainer = PositiveMintContainer,
            negative = NegativeCoral,
            negativeContainer = NegativeCoralContainer,
            accent = VioletPrimary,
            coral = CoralAccent,
            peach = PeachWarm,
            mint = MintTeal,
            softSurface = LavenderMist,
            border = LilacBorder,
            heroText = HeroWhite,
            mutedText = SlateMuted,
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
