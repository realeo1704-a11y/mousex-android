package dev.mousex.android.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import dev.mousex.android.core.MxColors
import dev.mousex.android.core.MxTheme
import dev.mousex.android.core.MxThemes

data class MxPalette(
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val accent: Color,
    val accentSoft: Color,
    val secondary: Color,
    val text: Color,
    val muted: Color,
    val outline: Color,
    val danger: Color,
    val onAccent: Color,
    val dark: Boolean
)

private val LocalMxPalette = staticCompositionLocalOf { MxThemes.Ink.toPalette() }

val Ink: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.background

val MxSurface: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.surface

val MxSurfaceHigh: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.surfaceHigh

val Lime: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.accent

val LimeSoft: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.accentSoft

val Teal: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.secondary

val MxText: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.text

val MxMuted: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.muted

val MxOutline: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.outline

val MxDanger: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.danger

val MxOnAccent: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.onAccent

val MxIsDark: Boolean
    @Composable
    @ReadOnlyComposable
    get() = LocalMxPalette.current.dark

fun MxTheme.toPalette(): MxPalette {
    val dark = dark
    val backgroundInt = background
    val textInt = text ?: if (dark) 0xFFEAF2ED.toInt() else 0xFF1B221E.toInt()
    val accentInt = MxColors.ensureContrast(accent, backgroundInt, 3.0)
    val secondaryInt = MxColors.ensureContrast(secondary, backgroundInt, 2.8)
    val softInt = accentSoft ?: MxColors.blend(accentInt, backgroundInt, 0.80)
    val surfaceInt = surface ?: MxColors.blend(backgroundInt, if (dark) 0xFFFFFFFF.toInt() else 0xFF000000.toInt(), 0.06)
    val surfaceHighInt = surfaceHigh ?: MxColors.blend(backgroundInt, if (dark) 0xFFFFFFFF.toInt() else 0xFF000000.toInt(), 0.12)
    val outlineInt = outline ?: MxColors.blend(backgroundInt, textInt, 0.22)
    val mutedInt = muted ?: MxColors.blend(textInt, backgroundInt, 0.42)
    val dangerInt = danger ?: MxColors.ensureContrast(0xFFE4574B.toInt(), backgroundInt, 3.0)
    return MxPalette(
        background = Color(backgroundInt),
        surface = Color(surfaceInt),
        surfaceHigh = Color(surfaceHighInt),
        accent = Color(accentInt),
        accentSoft = Color(softInt),
        secondary = Color(secondaryInt),
        text = Color(textInt),
        muted = Color(mutedInt),
        outline = Color(outlineInt),
        danger = Color(dangerInt),
        onAccent = Color(MxColors.onColor(accentInt)),
        dark = dark
    )
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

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
fun MouseXTheme(theme: MxTheme = MxThemes.Ink, content: @Composable () -> Unit) {
    val palette = theme.toPalette()
    val scheme = if (palette.dark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentSoft,
            onPrimaryContainer = palette.accent,
            secondary = palette.secondary,
            onSecondary = Color(MxColors.onColor(theme.secondary)),
            background = palette.background,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.surfaceHigh,
            onSurfaceVariant = palette.muted,
            outline = palette.outline,
            error = palette.danger,
            onError = Color(MxColors.onColor(theme.danger ?: 0xFFE4574B.toInt()))
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentSoft,
            onPrimaryContainer = palette.accent,
            secondary = palette.secondary,
            onSecondary = Color(MxColors.onColor(theme.secondary)),
            background = palette.background,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.surfaceHigh,
            onSurfaceVariant = palette.muted,
            outline = palette.outline,
            error = palette.danger,
            onError = Color(MxColors.onColor(theme.danger ?: 0xFFE4574B.toInt()))
        )
    }
    val view = LocalView.current
    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !palette.dark
            isAppearanceLightNavigationBars = !palette.dark
        }
    }
    CompositionLocalProvider(LocalMxPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = MxTypography,
            content = content
        )
    }
}