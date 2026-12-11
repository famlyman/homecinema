package com.clay.homecinema.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clay.homecinema.model.AccentVariant

// ==================== Color Schemes ====================

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00E5FF),        // Electric Cyan
    onPrimary = Color(0xFF0D0D12),
    primaryContainer = Color(0xFF006677),
    onPrimaryContainer = Color(0xFFE0FFFF),

    secondary = Color(0xFF00FF88),      // Neon Green
    onSecondary = Color(0xFF0D0D12),
    secondaryContainer = Color(0xFF006644),
    onSecondaryContainer = Color(0xFFCCFFE5),

    tertiary = Color(0xFFFF006E),       // Vibrant Magenta
    onTertiary = Color(0xFF0D0D12),
    tertiaryContainer = Color(0xFF770033),
    onTertiaryContainer = Color(0xFFFFCCE0),

    surface = Color(0xFF1A1A24),
    onSurface = Color(0xFFE8E8F0),
    surfaceVariant = Color(0xFF242430),
    onSurfaceVariant = Color(0xFFA0A0B0),

    background = Color(0xFF0D0D12),
    onBackground = Color(0xFFFFFFFF),

    error = Color(0xFFFF4444),
    onError = Color(0xFF0D0D12),
    errorContainer = Color(0xFF771111),
    onErrorContainer = Color(0xFFFFCCCC),

    outline = Color(0xFF404050),
    outlineVariant = Color(0xFF303040),

    inverseSurface = Color(0xFFE8E8F0),
    inverseOnSurface = Color(0xFF0D0D12),
    inversePrimary = Color(0xFF008899),

    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    surfaceTint = Color(0xFF00E5FF)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF008899),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCCFFFF),
    onPrimaryContainer = Color(0xFF002228),

    secondary = Color(0xFF008844),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCFFE0),
    onSecondaryContainer = Color(0xFF002211),

    tertiary = Color(0xFFCC0044),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFCCDD),
    onTertiaryContainer = Color(0xFF330011),

    surface = Color(0xFFF8F8FC),
    onSurface = Color(0xFF101018),
    surfaceVariant = Color(0xFFE0E0EC),
    onSurfaceVariant = Color(0xFF404050),

    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF101018),

    error = Color(0xFFCC0000),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFCCCC),
    onErrorContainer = Color(0xFF330000),

    outline = Color(0xFF707080),
    outlineVariant = Color(0xFFC0C0D0),

    inverseSurface = Color(0xFF242430),
    inverseOnSurface = Color(0xFFE8E8F0),
    inversePrimary = Color(0xFF00E5FF),

    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    surfaceTint = Color(0xFF008899)
)

fun colorSchemeForAccent(accent: AccentVariant, isDark: Boolean = true): androidx.compose.material3.ColorScheme {
    val base = if (isDark) DarkColorScheme else LightColorScheme
    return base.copy(
        primary = accent.primary,
        primaryContainer = accent.primary.copy(alpha = 0.3f),
        onPrimaryContainer = if (isDark) Color.White else Color.Black,
        secondary = accent.secondary,
        secondaryContainer = accent.secondary.copy(alpha = 0.3f),
        onSecondaryContainer = if (isDark) Color.White else Color.Black,
        tertiary = accent.tertiary,
        tertiaryContainer = accent.tertiary.copy(alpha = 0.3f),
        onTertiaryContainer = if (isDark) Color.White else Color.Black,
        surfaceTint = accent.primary
    )
}

// ==================== Typography ====================

val HomeCinemaTypography = androidx.compose.material3.Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        letterSpacing = (-1.5).sp,
        lineHeight = 60.sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        letterSpacing = (-0.5).sp,
        lineHeight = 44.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        letterSpacing = 0.15.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 0.1.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.5.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.25.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 0.1.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.5.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.5.sp,
        lineHeight = 16.sp
    )
)

// ==================== Shapes ====================

val HomeCinemaShapes = androidx.compose.material3.Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
)

// ==================== Theme Composable ====================

@Composable
fun HomeCinemaTheme(
    accent: AccentVariant = AccentVariant.CYAN,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = colorSchemeForAccent(accent, darkTheme)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = HomeCinemaTypography,
        shapes = HomeCinemaShapes,
        content = content
    )
}

// ==================== Helper Extensions ====================

@Composable
fun AccentColor(): Color = MaterialTheme.colorScheme.primary

@Composable
fun AccentSurface(): Color = MaterialTheme.colorScheme.primaryContainer

@Composable
fun OnAccent(): Color = MaterialTheme.colorScheme.onPrimary

val Alignment.CenterStart: Alignment
    get() = Alignment.CenterHorizontally