package com.zykrave.kikaispec.core.design

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.zykrave.kikaispec.R
import com.zykrave.kikaispec.core.model.AccentPreset
import com.zykrave.kikaispec.core.model.ThemeMode

// Cream Ink primary typeface: Manrope (bundled locally)
val ManropeFontFamily = FontFamily(
    Font(R.font.manrope, FontWeight.Light),
    Font(R.font.manrope, FontWeight.Normal),
    Font(R.font.manrope, FontWeight.Medium),
    Font(R.font.manrope, FontWeight.SemiBold),
    Font(R.font.manrope, FontWeight.Bold),
    Font(R.font.manrope, FontWeight.ExtraBold)
)

// Technical companion font for compact identifiers, flags, and telemetry units
val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

@Immutable
data class CreamInkPalette(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val bgPrimary: Color,
    val bgSecondary: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val accent: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val positive: Color,
    val warning: Color,
    val critical: Color,
    val info: Color
)

@Immutable
data class SemanticColors(
    val positive: Color,
    val warning: Color,
    val critical: Color,
    val info: Color,
    val secondaryChart: Color,
    val tertiaryChart: Color,
    val cardBorder: Color,
    val subtleSurface: Color
)

val LocalCreamInk = staticCompositionLocalOf {
    CreamInkPalette(
        isDark = false,
        isAmoled = false,
        bgPrimary = Color(0xFFF2EBDD),
        bgSecondary = Color(0xFFF9F4EA),
        surface = Color(0xFFFBF8F1),
        surfaceElevated = Color(0xFFF4EFE4),
        textPrimary = Color(0xFF12100E),
        textSecondary = Color(0xFF4F473E),
        divider = Color(0xFFDDD3C2),
        accent = Color(0xFFD1243B),
        accentSoft = Color(0x1FD1243B),
        onAccent = Color.White,
        positive = Color(0xFF15803D),
        warning = Color(0xFFB45309),
        critical = Color(0xFFB91C1C),
        info = Color(0xFF0E7490)
    )
}

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(
        positive = Color(0xFF15803D),
        warning = Color(0xFFB45309),
        critical = Color(0xFFB91C1C),
        info = Color(0xFF0E7490),
        secondaryChart = Color(0xFF6E665B),
        tertiaryChart = Color(0xFF15803D),
        cardBorder = Color(0xFFDDD3C2),
        subtleSurface = Color(0xFFF9F4EA)
    )
}

// Cream Ink Manrope Type Scale
val CreamInkNumeralStyle = TextStyle(
    fontFamily = ManropeFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 36.sp,
    lineHeight = 40.sp,
    letterSpacing = (-1.0).sp,
    shadow = Shadow(
        color = Color.Black.copy(alpha = 0.18f),
        offset = Offset(0f, 1.5f),
        blurRadius = 3f
    )
)

val CreamInkTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.8).sp,
        shadow = Shadow(
            color = Color.Black.copy(alpha = 0.18f),
            offset = Offset(0f, 1.5f),
            blurRadius = 3f
        )
    ),
    displayMedium = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp,
        shadow = Shadow(
            color = Color.Black.copy(alpha = 0.18f),
            offset = Offset(0f, 1.5f),
            blurRadius = 3f
        )
    ),
    headlineLarge = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.15).sp
    ),
    titleMedium = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    titleSmall = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.1.sp
    ),
    labelSmall = TextStyle(
        fontFamily = ManropeFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.15.sp
    )
)

val CreamInkShapes = Shapes(
    small = CreamInkRadius.sm,
    medium = CreamInkRadius.md,
    large = CreamInkRadius.lg,
    extraLarge = CreamInkRadius.xl
)

private fun buildLightPalette(accent: Color) = CreamInkPalette(
    isDark = false,
    isAmoled = false,
    bgPrimary = Color(0xFFF2EBDD),
    bgSecondary = Color(0xFFF9F4EA),
    surface = Color(0xFFFBF8F1),
    surfaceElevated = Color(0xFFEFE7D8),
    textPrimary = Color(0xFF12100E),
    textSecondary = Color(0xFF4F473E),
    divider = Color(0xFFDDD3C2),
    accent = accent,
    accentSoft = accent.copy(alpha = 0.13f),
    onAccent = Color.White,
    positive = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    critical = Color(0xFFB91C1C),
    info = Color(0xFF0E7490)
)

private fun buildDarkPalette(accent: Color) = CreamInkPalette(
    isDark = true,
    isAmoled = false,
    bgPrimary = Color(0xFF171512),
    bgSecondary = Color(0xFF1F1C18),
    surface = Color(0xFF26221D),
    surfaceElevated = Color(0xFF302B25),
    textPrimary = Color(0xFFF2EBDD),
    textSecondary = Color(0xFFC2B9A9),
    divider = Color(0xFF34302A),
    accent = accent,
    accentSoft = accent.copy(alpha = 0.20f),
    onAccent = Color.White,
    positive = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    critical = Color(0xFFF87171),
    info = Color(0xFF38BDF8)
)

private fun buildAmoledPalette(accent: Color) = CreamInkPalette(
    isDark = true,
    isAmoled = true,
    bgPrimary = Color(0xFF000000),
    bgSecondary = Color(0xFF0B0A09),
    surface = Color(0xFF14120F),
    surfaceElevated = Color(0xFF1D1A16),
    textPrimary = Color(0xFFF2EBDD),
    textSecondary = Color(0xFFC2B9A9),
    divider = Color(0xFF26231E),
    accent = accent,
    accentSoft = accent.copy(alpha = 0.22f),
    onAccent = Color.White,
    positive = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    critical = Color(0xFFF87171),
    info = Color(0xFF38BDF8)
)

private fun CreamInkPalette.toColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSoft,
        onPrimaryContainer = accent,
        secondary = textSecondary,
        onSecondary = bgPrimary,
        secondaryContainer = bgSecondary,
        onSecondaryContainer = textPrimary,
        tertiary = positive,
        onTertiary = bgPrimary,
        tertiaryContainer = positive.copy(alpha = 0.16f),
        onTertiaryContainer = positive,
        background = bgPrimary,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = bgSecondary,
        onSurfaceVariant = textSecondary,
        surfaceContainerLowest = bgPrimary,
        surfaceContainerLow = bgSecondary,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceElevated,
        surfaceContainerHighest = surfaceElevated,
        outline = divider,
        outlineVariant = divider,
        error = critical,
        onError = Color.White,
        errorContainer = critical.copy(alpha = 0.18f),
        onErrorContainer = critical
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSoft,
        onPrimaryContainer = accent,
        secondary = textSecondary,
        onSecondary = surface,
        secondaryContainer = bgSecondary,
        onSecondaryContainer = textPrimary,
        tertiary = positive,
        onTertiary = Color.White,
        tertiaryContainer = positive.copy(alpha = 0.12f),
        onTertiaryContainer = positive,
        background = bgPrimary,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = bgSecondary,
        onSurfaceVariant = textSecondary,
        surfaceContainerLowest = surface,
        surfaceContainerLow = bgSecondary,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceElevated,
        surfaceContainerHighest = surfaceElevated,
        outline = divider,
        outlineVariant = divider,
        error = critical,
        onError = Color.White,
        errorContainer = critical.copy(alpha = 0.12f),
        onErrorContainer = critical
    )
}

@Composable
fun KikaiSpecTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    accentPreset: AccentPreset = AccentPreset.RED,
    useDynamicAccent: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.DARK_AMOLED -> true
    }
    val useAmoled = themeMode == ThemeMode.DARK_AMOLED

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDark
            controller.isAppearanceLightNavigationBars = !useDark
        }
    }

    // Optional Android 12+ Dynamic Color (accent only) preserving Cream Ink surfaces
    val context = LocalContext.current
    val resolvedAccent = if (useDynamicAccent && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (useDark) dynamicDarkColorScheme(context).primary else dynamicLightColorScheme(context).primary
    } else {
        Color(accentPreset.colorHex)
    }

    val targetPalette = when {
        useAmoled -> buildAmoledPalette(resolvedAccent)
        useDark -> buildDarkPalette(resolvedAccent)
        else -> buildLightPalette(resolvedAccent)
    }

    // Subtle smooth theme transitions
    val animSpec = tween<Color>(durationMillis = CreamInkMotion.themeMs)
    val palette = targetPalette.copy(
        bgPrimary = animateColorAsState(targetPalette.bgPrimary, animSpec, label = "bgPrimary").value,
        bgSecondary = animateColorAsState(targetPalette.bgSecondary, animSpec, label = "bgSecondary").value,
        surface = animateColorAsState(targetPalette.surface, animSpec, label = "surface").value,
        surfaceElevated = animateColorAsState(targetPalette.surfaceElevated, animSpec, label = "surfaceElevated").value,
        textPrimary = animateColorAsState(targetPalette.textPrimary, animSpec, label = "textPrimary").value,
        textSecondary = animateColorAsState(targetPalette.textSecondary, animSpec, label = "textSecondary").value,
        divider = animateColorAsState(targetPalette.divider, animSpec, label = "divider").value,
        accent = animateColorAsState(targetPalette.accent, animSpec, label = "accent").value,
        accentSoft = animateColorAsState(targetPalette.accentSoft, animSpec, label = "accentSoft").value
    )

    val semanticColors = SemanticColors(
        positive = palette.positive,
        warning = palette.warning,
        critical = palette.critical,
        info = palette.info,
        secondaryChart = palette.textSecondary,
        tertiaryChart = palette.positive,
        cardBorder = palette.divider,
        subtleSurface = palette.bgSecondary
    )

    CompositionLocalProvider(
        LocalCreamInk provides palette,
        LocalSemanticColors provides semanticColors
    ) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(),
            typography = CreamInkTypography,
            shapes = CreamInkShapes,
            content = content
        )
    }
}
