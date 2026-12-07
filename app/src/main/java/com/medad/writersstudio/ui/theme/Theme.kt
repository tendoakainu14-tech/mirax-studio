package com.medad.writersstudio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

// Luxury Dark Editorial Studio Palette — Mirax Studio
val ObsidianBg = Color(0xFF090B10)
val ObsidianElevated = Color(0xFF10141E)
val StudioSurface = Color(0xFF141926)
val StudioSurfaceHigh = Color(0xFF1D2436)
val EditorialBorder = Color(0xFF283147)
val GoldLight = Color(0xFFF5D48E)
val GoldAccent = Color(0xFFE5B869)
val GoldDeep = Color(0xFFC2903D)
val GoldContainer = Color(0xFF2D2314)
val InkWhite = Color(0xFFF5F1EA)
val InkMuted = Color(0xFF98A2B8)
val EmeraldOk = Color(0xFF4ADE80)
val CrimsonAlert = Color(0xFFF87171)
val SkyInfo = Color(0xFF7DD3FC)
val VioletAccent = Color(0xFFC4B5FD)

private val EditorialDarkScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = Color(0xFF161006),
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldLight,
    secondary = SkyInfo,
    onSecondary = Color(0xFF08141E),
    secondaryContainer = StudioSurfaceHigh,
    onSecondaryContainer = InkWhite,
    background = ObsidianBg,
    onBackground = InkWhite,
    surface = StudioSurface,
    onSurface = InkWhite,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = InkMuted,
    outline = EditorialBorder,
    outlineVariant = Color(0xFF1D2436),
    error = CrimsonAlert,
    onError = Color(0xFF1F0909)
)

private val EditorialTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun MedadWritersStudioTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = EditorialDarkScheme,
            typography = EditorialTypography,
            content = content
        )
    }
}
