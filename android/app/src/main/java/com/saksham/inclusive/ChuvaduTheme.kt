package com.saksham.inclusive

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val ChuvaduDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF062030),
    secondary = Color(0xFFFB7185),
    onSecondary = Color(0xFF2B0710),
    tertiary = Color(0xFF34D399),
    background = Color(0xFF090B10),
    onBackground = Color(0xFFF3F6FA),
    surface = Color(0xFF12161F),
    onSurface = Color(0xFFF3F6FA),
    surfaceVariant = Color(0xFF1B212E),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF232A38)
)

val ChuvaduLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF0A66C2),
    onPrimary = Color.White,
    secondary = Color(0xFFE1306C),
    onSecondary = Color.White,
    tertiary = Color(0xFF059669),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFE2E8F0)
)

val ChuvaduHighContrastColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFFACC15),
    onPrimary = Color.Black,
    secondary = Color(0xFF00E5FF),
    onSecondary = Color.Black,
    tertiary = Color(0xFF4ADE80),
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
