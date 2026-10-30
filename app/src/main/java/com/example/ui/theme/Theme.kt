package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }

object AppTheme {
    val c: AppColors
        @Composable
        get() = LocalAppColors.current
}

private val TvDarkScheme = darkColorScheme(
    primary = TvBlue,
    onPrimary = Color.White,
    primaryContainer = TvSurface2,
    onPrimaryContainer = TvTextPrimary,
    background = TvBg,
    onBackground = TvTextPrimary,
    surface = TvSurface,
    onSurface = TvTextPrimary,
    surfaceVariant = TvSurface2,
    onSurfaceVariant = TvTextSecondary,
    outline = TvBorder,
    outlineVariant = TvBorderLight
)

private val TvLightScheme = lightColorScheme(
    primary = TvBlue,
    onPrimary = Color.White,
    primaryContainer = LightSurface2,
    onPrimaryContainer = LightTextPrimary,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurface2,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorderLight
)

@Composable
fun USAStocksTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val appColors = if (darkTheme) DarkAppColors else LightAppColorsPalette
    val colorScheme = if (darkTheme) TvDarkScheme else TvLightScheme

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

// Backward-compatibility alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    USAStocksTheme(darkTheme = darkTheme, content = content)
}
