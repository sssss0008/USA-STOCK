package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// TradingView dark theme palette
val TvBg = Color(0xFF0F0F0F)
val TvBg2 = Color(0xFF151515)
val TvSurface = Color(0xFF1A1A1A)
val TvSurface2 = Color(0xFF1F1F1F)
val TvSurface3 = Color(0xFF262626)
val TvBorder = Color(0xFF2A2A2A)
val TvBorderLight = Color(0xFF363636)

val TvTextPrimary = Color(0xFFDBDBDB)
val TvTextSecondary = Color(0xFF9C9C9C)
val TvTextTertiary = Color(0xFF6A6D78)

val TvBlue = Color(0xFF2962FF)
val TvBlueLight = Color(0xFF4C7CFF)
val TvUp = Color(0xFF22AB94)
val TvDown = Color(0xFFF7525F)
val TvUpSoft = Color(0x3322AB94)
val TvDownSoft = Color(0x33F7525F)
val TvAmber = Color(0xFFFFB74D)
val TvViolet = Color(0xFFAB47BC)

// Light theme palette
val LightBg = Color(0xFFF4F6F9)
val LightBg2 = Color(0xFFE9EDF2)
val LightSurface = Color(0xFFFFFFFF)
val LightSurface2 = Color(0xFFF0F2F5)
val LightSurface3 = Color(0xFFE4E7EB)
val LightBorder = Color(0xFFD3D8DF)
val LightBorderLight = Color(0xFFE2E6EC)
val LightTextPrimary = Color(0xFF131722)
val LightTextSecondary = Color(0xFF505663)
val LightTextTertiary = Color(0xFF787B86)

data class AppColors(
    val bg: Color,
    val bg2: Color,
    val surface: Color,
    val surface2: Color,
    val surface3: Color,
    val border: Color,
    val borderLight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val blue: Color,
    val blueLight: Color,
    val up: Color,
    val down: Color,
    val upSoft: Color,
    val downSoft: Color,
    val amber: Color,
    val violet: Color
)

val DarkAppColors = AppColors(
    bg = TvBg,
    bg2 = TvBg2,
    surface = TvSurface,
    surface2 = TvSurface2,
    surface3 = TvSurface3,
    border = TvBorder,
    borderLight = TvBorderLight,
    textPrimary = TvTextPrimary,
    textSecondary = TvTextSecondary,
    textTertiary = TvTextTertiary,
    blue = TvBlue,
    blueLight = TvBlueLight,
    up = TvUp,
    down = TvDown,
    upSoft = TvUpSoft,
    downSoft = TvDownSoft,
    amber = TvAmber,
    violet = TvViolet
)

val LightAppColorsPalette = AppColors(
    bg = LightBg,
    bg2 = LightBg2,
    surface = LightSurface,
    surface2 = LightSurface2,
    surface3 = LightSurface3,
    border = LightBorder,
    borderLight = LightBorderLight,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextTertiary,
    blue = TvBlue,
    blueLight = TvBlueLight,
    up = TvUp,
    down = TvDown,
    upSoft = TvUpSoft,
    downSoft = TvDownSoft,
    amber = TvAmber,
    violet = TvViolet
)

val DefaultAppColors = DarkAppColors
