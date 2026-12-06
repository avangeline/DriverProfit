package com.grabdriver.driverprofit.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.grabdriver.driverprofit.domain.model.ThemeMode

@Immutable
data class DriverColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val hairline: Color,
    val profit: Color,
    val onProfit: Color,
    val cost: Color,
    val idle: Color,
    val loss: Color
)

private val LightDriverColors = DriverColors(
    isDark = false,
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceRaised = SurfaceRaisedLight,
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    textMuted = TextMutedLight,
    hairline = HairlineLight,
    profit = ProfitAccentLight,
    onProfit = OnProfitAccentLight,
    cost = CostAccentLight,
    idle = IdleAccentLight,
    loss = LossAccentLight
)

private val DarkDriverColors = DriverColors(
    isDark = true,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceRaised = SurfaceRaisedDark,
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    textMuted = TextMutedDark,
    hairline = HairlineDark,
    profit = ProfitAccentDark,
    onProfit = OnProfitAccentDark,
    cost = CostAccentDark,
    idle = IdleAccentDark,
    loss = LossAccentDark
)

val LocalDriverColors = staticCompositionLocalOf { LightDriverColors }

object DriverTheme {
    val colors: DriverColors
        @Composable get() = LocalDriverColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = ProfitAccentDark,
    onPrimary = OnProfitAccentDark,
    secondary = TextSecondaryDark,
    onSecondary = BackgroundDark,
    tertiary = CostAccentDark,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = SurfaceRaisedDark,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = HairlineDark,
    outlineVariant = HairlineDark,
    error = LossAccentDark,
    onError = OnProfitAccentDark
)

private val LightColorScheme = lightColorScheme(
    primary = ProfitAccentLight,
    onPrimary = OnProfitAccentLight,
    secondary = TextSecondaryLight,
    onSecondary = SurfaceLight,
    tertiary = CostAccentLight,
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceVariant = SurfaceRaisedLight,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = HairlineLight,
    outlineVariant = HairlineLight,
    error = LossAccentLight,
    onError = OnProfitAccentLight
)

@Composable
fun DriverProfitTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
    val driverColors = if (useDarkTheme) DarkDriverColors else LightDriverColors

    CompositionLocalProvider(LocalDriverColors provides driverColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
