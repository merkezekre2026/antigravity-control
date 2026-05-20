package com.antigravity.control.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Elegant dark neon HSL-tailored colors
val DeepVoidJetBlack = Color(0xFF0A0A0E)
val CosmicPurple = Color(0xFF8A2BE2)
val ElectricCyan = Color(0xFF00F0FF)
val BrightLimeGreen = Color(0xFF39FF14)
val CarbonGray = Color(0xFF161622)
val TranslucentGrey = Color(0x991C1C26)
val TextWhite = Color(0xFFE2E2E9)
val TextMuted = Color(0xFF8F8F9E)

private val DarkColorScheme = darkColorScheme(
    primary = CosmicPurple,
    secondary = ElectricCyan,
    tertiary = BrightLimeGreen,
    background = DeepVoidJetBlack,
    surface = CarbonGray,
    onPrimary = Color.White,
    onSecondary = DeepVoidJetBlack,
    onBackground = TextWhite,
    onSurface = TextWhite
)

val Typography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = 0.5.sp,
        color = TextWhite
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        letterSpacing = 0.5.sp,
        color = TextWhite
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.5.sp,
        color = TextWhite
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = TextMuted
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        color = ElectricCyan
    )
)

@Composable
fun AntigravityTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
