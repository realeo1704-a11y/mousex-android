package dev.mousex.android.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Ink = Color(0xFF070B0C)
val MxSurface = Color(0xFF10191A)
val MxSurfaceHigh = Color(0xFF172325)
val Lime = Color(0xFFC9F94E)
val LimeSoft = Color(0xFF283313)
val Teal = Color(0xFF5FE3D0)
val MxText = Color(0xFFEAF2ED)
val MxMuted = Color(0xFF8CA39D)
val MxOutline = Color(0xFF243234)
val MxDanger = Color(0xFFFF7A6B)

private val MxColors = darkColorScheme(
    primary = Lime,
    onPrimary = Ink,
    primaryContainer = LimeSoft,
    onPrimaryContainer = Lime,
    secondary = Teal,
    onSecondary = Ink,
    background = Ink,
    onBackground = MxText,
    surface = MxSurface,
    onSurface = MxText,
    surfaceVariant = MxSurfaceHigh,
    onSurfaceVariant = MxMuted,
    outline = MxOutline,
    error = MxDanger,
    onError = Ink
)

private val MxTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 42.sp,
        letterSpacing = (-1.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.3.sp
    )
)

@Composable
fun MouseXTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MxColors,
        typography = MxTypography,
        content = content
    )
}
