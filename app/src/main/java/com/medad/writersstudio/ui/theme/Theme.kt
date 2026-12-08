package com.medad.writersstudio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class MiraxColorTokens(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val hairline: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val ribbon: Color,
    val onRibbon: Color,
    val ribbonSoft: Color,
    val sage: Color,
    val cobalt: Color,
    val danger: Color
)

private val CarbonPressDarkTokens = MiraxColorTokens(
    isDark = true,
    canvas = Color(0xFF111110),
    surface = Color(0xFF191917),
    surfaceElevated = Color(0xFF23221F),
    hairline = Color(0xFF2F2E2A),
    inkPrimary = Color(0xFFF2EFE9),
    inkSecondary = Color(0xFFA8A49B),
    ribbon = Color(0xFFC94A38),
    onRibbon = Color(0xFFFAF8F4),
    ribbonSoft = Color(0xFF2B1815),
    sage = Color(0xFF5EA87A),
    cobalt = Color(0xFF6FA3D6),
    danger = Color(0xFFE05A4F)
)

private val ArchivalPressLightTokens = MiraxColorTokens(
    isDark = false,
    canvas = Color(0xFFFAF8F4),
    surface = Color(0xFFF2EFE9),
    surfaceElevated = Color(0xFFFFFFFF),
    hairline = Color(0xFFE2DDD3),
    inkPrimary = Color(0xFF171614),
    inkSecondary = Color(0xFF5A564E),
    ribbon = Color(0xFFB53827),
    onRibbon = Color(0xFFFAF8F4),
    ribbonSoft = Color(0xFFF7E7E4),
    sage = Color(0xFF2B7A4B),
    cobalt = Color(0xFF2B5F96),
    danger = Color(0xFFC0342A)
)

val LocalMiraxColors = staticCompositionLocalOf { CarbonPressDarkTokens }

object MiraxTheme {
    val colors: MiraxColorTokens
        @Composable get() = LocalMiraxColors.current
}

object MiraxIconSize {
    val Sm = 18.dp
    val Md = 22.dp
    val Lg = 24.dp
}

object MiraxSpace {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 16.dp
    val Lg = 24.dp
    val Xl = 32.dp
}

private fun MiraxColorTokens.toMaterialColorScheme() = if (isDark) {
    darkColorScheme(
        primary = ribbon,
        onPrimary = onRibbon,
        primaryContainer = ribbonSoft,
        onPrimaryContainer = ribbon,
        secondary = cobalt,
        onSecondary = canvas,
        secondaryContainer = surfaceElevated,
        onSecondaryContainer = inkPrimary,
        background = canvas,
        onBackground = inkPrimary,
        surface = surface,
        onSurface = inkPrimary,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = inkSecondary,
        outline = hairline,
        outlineVariant = hairline,
        error = danger,
        onError = onRibbon
    )
} else {
    lightColorScheme(
        primary = ribbon,
        onPrimary = onRibbon,
        primaryContainer = ribbonSoft,
        onPrimaryContainer = ribbon,
        secondary = cobalt,
        onSecondary = onRibbon,
        secondaryContainer = surface,
        onSecondaryContainer = inkPrimary,
        background = canvas,
        onBackground = inkPrimary,
        surface = surface,
        onSurface = inkPrimary,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = inkSecondary,
        outline = hairline,
        outlineVariant = hairline,
        error = danger,
        onError = onRibbon
    )
}

private val LiteraryTypography = Typography(
    displaySmall = TextStyle(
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
        fontFamily = FontFamily.Serif,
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
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun MedadWritersStudioTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val tokens = if (darkTheme) CarbonPressDarkTokens else ArchivalPressLightTokens
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalMiraxColors provides tokens
    ) {
        MaterialTheme(
            colorScheme = tokens.toMaterialColorScheme(),
            typography = LiteraryTypography,
            content = content
        )
    }
}
