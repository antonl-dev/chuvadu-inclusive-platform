package com.saksham.inclusive

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val ChuvaduDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF042F2E),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF1F1600),
    background = Color(0xFF0D1117),
    onBackground = Color(0xFFF0F6FC),
    surface = Color(0xFF161B22),
    onSurface = Color(0xFFF0F6FC),
    surfaceVariant = Color(0xFF1F2630),
    onSurfaceVariant = Color(0xFF9FB1C6),
    outline = Color(0xFF2D3748)
)

val ChuvaduLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF0B4F6C),
    onPrimary = Color.White,
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    background = Color(0xFFF6F8FA),
    onBackground = Color(0xFF102A43),
    surface = Color.White,
    onSurface = Color(0xFF102A43),
    surfaceVariant = Color(0xFFEAF0F6),
    onSurfaceVariant = Color(0xFF486581),
    outline = Color(0xFFD0D7DE)
)

val ChuvaduHighContrastColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFFACC15),
    onPrimary = Color.Black,
    secondary = Color(0xFF00E5FF),
    onSecondary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0B0B0B),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFFFACC15),
    outline = Color.White
)

fun colorSchemeFor(mode: ThemeMode): ColorScheme = when (mode) {
    ThemeMode.DARK -> ChuvaduDarkColors
    ThemeMode.LIGHT -> ChuvaduLightColors
    ThemeMode.HIGH_CONTRAST -> ChuvaduHighContrastColors
}
