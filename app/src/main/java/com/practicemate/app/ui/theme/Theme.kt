package com.practicemate.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F6F5C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD2E9E1),
    onPrimaryContainer = Color(0xFF0D4437),
    secondary = Color(0xFFB94C39),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDBD4),
    onSecondaryContainer = Color(0xFF6B2418),
    tertiary = Color(0xFF7A5D00),
    onTertiary = Color.White,
    background = Color(0xFFF8FAF7),
    onBackground = Color(0xFF191C1B),
    surface = Color(0xFFF8FAF7),
    onSurface = Color(0xFF191C1B),
    surfaceVariant = Color(0xFFE1E5E1),
    onSurfaceVariant = Color(0xFF424845),
    outline = Color(0xFF727874),
    outlineVariant = Color(0xFFC1C9C4),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9FD1BF),
    onPrimary = Color(0xFF00382D),
    primaryContainer = Color(0xFF145746),
    onPrimaryContainer = Color(0xFFD2E9E1),
    secondary = Color(0xFFFFB4A5),
    onSecondary = Color(0xFF6A261A),
    secondaryContainer = Color(0xFF8E3829),
    onSecondaryContainer = Color(0xFFFFDAD3),
    tertiary = Color(0xFFEAC34D),
    onTertiary = Color(0xFF3F2E00),
    background = Color(0xFF111412),
    onBackground = Color(0xFFE1E4E1),
    surface = Color(0xFF111412),
    onSurface = Color(0xFFE1E4E1),
    surfaceVariant = Color(0xFF414845),
    onSurfaceVariant = Color(0xFFC1C9C4),
    outline = Color(0xFF8B938E),
    outlineVariant = Color(0xFF414845),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    headlineMedium = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    ),
)

private val AppShapes = Shapes(
    small = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
)

@Composable
fun PracticeMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

