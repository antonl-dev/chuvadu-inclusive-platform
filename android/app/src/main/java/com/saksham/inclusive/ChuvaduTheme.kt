package com.saksham.inclusive

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Default: "Burger" Food Delivery Kit style — Crisp White + Warm Orange + Deep Charcoal
val ChuvaduWarmOrangeColors: ColorScheme = lightColorScheme(
    primary = Color(0xFFFF7622),
    onPrimary = Color.White,
    secondary = Color(0xFF181C2E),
    onSecondary = Color.White,
    tertiary = Color(0xFF16A34A),
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF181C2E),
    surface = Color.White,
    onSurface = Color(0xFF181C2E),
    surfaceVariant = Color(0xFFF0F2F6),
    onSurfaceVariant = Color(0xFF646982),
    outline = Color(0xFFE6E9F0)
)

// Selectable Theme 2: Prototyping Kit style — Crisp White + Royal Blue
val ChuvaduRoyalBlueColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF0066FF),
    onPrimary = Color.White,
    secondary = Color(0xFF111827),
    onSecondary = Color.White,
    tertiary = Color(0xFF16A34A),
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFEEF4FF),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFE5E7EB)
)

// Selectable Theme 3: Neutral Clean Dark Mode
val ChuvaduDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFFF8A3D),
    onPrimary = Color(0xFF1F0D00),
    secondary = Color(0xFFE2E8F0),
    onSecondary = Color(0xFF121316),
    tertiary = Color(0xFF4ADE80),
    background = Color(0xFF121316),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF1C1E24),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF262932),
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0xFF2E323D)
)

// Selectable Theme 4: WCAG AAA High Contrast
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
    ThemeMode.WARM_ORANGE -> ChuvaduWarmOrangeColors
    ThemeMode.ROYAL_BLUE -> ChuvaduRoyalBlueColors
    ThemeMode.DARK -> ChuvaduDarkColors
    ThemeMode.HIGH_CONTRAST -> ChuvaduHighContrastColors
}
