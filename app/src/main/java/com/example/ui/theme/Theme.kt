package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class GlassStyle(
    val enabled: Boolean = true,
    val hasPoster: Boolean = false,
    val isDark: Boolean = false,
) {
    /**
     * Translucent surface fill for task cards, profile cards, and dashboard panels.
     */
    fun cardFill(base: Color): Color {
        if (!enabled) return base
        val alpha = when {
            isDark && hasPoster -> 0.56f
            isDark -> 0.72f
            hasPoster -> 0.68f
            else -> 0.84f
        }
        return base.copy(alpha = alpha)
    }

    /**
     * Translucent tinted container fill (e.g., summary hero, language card).
     */
    fun tintedCardFill(base: Color): Color {
        if (!enabled) return base
        val alpha = when {
            isDark && hasPoster -> 0.52f
            isDark -> 0.60f
            hasPoster -> 0.54f
            else -> 0.62f
        }
        return base.copy(alpha = alpha)
    }

    /**
     * Translucent surface fill for top app bar and bottom navigation bar / rail.
     */
    fun barFill(base: Color): Color {
        if (!enabled) return base
        val alpha = when {
            isDark && hasPoster -> 0.50f
            isDark -> 0.74f
            hasPoster -> 0.62f
            else -> 0.86f
        }
        return base.copy(alpha = alpha)
    }

    /**
     * Translucent surface fill for modal sheets & dialogs so text remains razor-sharp.
     */
    fun dialogFill(base: Color): Color {
        if (!enabled) return base
        return base.copy(alpha = if (hasPoster) 0.88f else 0.92f)
    }

    /**
     * Thin subtle light/white border stroke (`1.dp`) for iOS-style crystal glass edges.
     */
    fun border(width: Dp = 1.dp): BorderStroke? {
        if (!enabled) return null
        val color = if (isDark) {
            Color.White.copy(alpha = if (hasPoster) 0.24f else 0.16f)
        } else {
            Color.White.copy(alpha = if (hasPoster) 0.68f else 0.55f)
        }
        return BorderStroke(width, color)
    }

    /**
     * Subtle divider line between glass bar and scrolling body.
     */
    fun barEdgeColor(): Color = if (isDark) {
        Color.White.copy(alpha = if (hasPoster) 0.18f else 0.12f)
    } else {
        Color.White.copy(alpha = if (hasPoster) 0.55f else 0.45f)
    }
}

val LocalGlassStyle = staticCompositionLocalOf { GlassStyle() }
val LocalAppearanceSettings = staticCompositionLocalOf { AppearanceSettings() }

@Composable
fun glassStyle(): GlassStyle = LocalGlassStyle.current

private fun buildLightScheme(
    primary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    secondaryContainer: Color,
    onSecondaryContainer: Color,
    tertiary: Color,
    tertiaryContainer: Color,
    onTertiaryContainer: Color,
    background: Color = IvoryBackground,
): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = Color.White,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = Color.White,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = Color.White,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    background = background,
    onBackground = CharcoalOnBackground,
    surface = background,
    onSurface = CharcoalOnBackground,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = MissedRed,
    onError = Color.White,
    errorContainer = MissedRedContainer,
)

private fun buildDarkScheme(
    primary: Color,
    onPrimary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    onSecondary: Color,
    secondaryContainer: Color,
    onSecondaryContainer: Color,
    tertiary: Color,
    onTertiary: Color,
    tertiaryContainer: Color,
    onTertiaryContainer: Color,
    background: Color = DarkBackground,
): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    background = background,
    onBackground = DarkOnBackground,
    surface = background,
    onSurface = DarkOnBackground,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = MissedRed,
    onError = Color.White,
    errorContainer = MissedRedContainer,
)

fun colorSchemeFor(palette: ThemePalette, darkTheme: Boolean): ColorScheme = when (palette) {
    ThemePalette.FOREST_GREEN -> if (darkTheme) {
        buildDarkScheme(
            primary = TealPrimaryDark,
            onPrimary = TealOnPrimaryDark,
            primaryContainer = TealPrimaryContainerDark,
            onPrimaryContainer = TealOnPrimaryContainerDark,
            secondary = TerracottaSecondaryDark,
            onSecondary = TerracottaOnSecondaryDark,
            secondaryContainer = TerracottaContainerDark,
            onSecondaryContainer = TerracottaOnSecondaryContainerDark,
            tertiary = SlateTertiaryDark,
            onTertiary = SlateOnTertiaryDark,
            tertiaryContainer = SlateContainerDark,
            onTertiaryContainer = SlateOnTertiaryContainerDark,
        )
    } else {
        buildLightScheme(
            primary = TealPrimary,
            primaryContainer = TealPrimaryContainer,
            onPrimaryContainer = TealOnPrimaryContainer,
            secondary = TerracottaSecondary,
            secondaryContainer = TerracottaContainer,
            onSecondaryContainer = TerracottaOnSecondaryContainer,
            tertiary = SlateTertiary,
            tertiaryContainer = SlateContainer,
            onTertiaryContainer = SlateOnTertiaryContainer,
        )
    }

    ThemePalette.SUNSET_ORANGE -> if (darkTheme) {
        buildDarkScheme(
            primary = Color(0xFFFFB494),
            onPrimary = Color(0xFF5A1E08),
            primaryContainer = Color(0xFF7B2F12),
            onPrimaryContainer = Color(0xFFFFDFD1),
            secondary = Color(0xFFFFC978),
            onSecondary = Color(0xFF472A00),
            secondaryContainer = Color(0xFF663F00),
            onSecondaryContainer = Color(0xFFFFE5BE),
            tertiary = Color(0xFFD7BAFF),
            onTertiary = Color(0xFF3E1E6B),
            tertiaryContainer = Color(0xFF553583),
            onTertiaryContainer = Color(0xFFEBDCFF),
            background = Color(0xFF181210),
        )
    } else {
        buildLightScheme(
            primary = Color(0xFFD95A2B),
            primaryContainer = Color(0xFFFFE0D3),
            onPrimaryContainer = Color(0xFF3B1102),
            secondary = Color(0xFFBA6D00),
            secondaryContainer = Color(0xFFFFE9C7),
            onSecondaryContainer = Color(0xFF3A1F00),
            tertiary = Color(0xFF6C4AA8),
            tertiaryContainer = Color(0xFFE9DDFF),
            onTertiaryContainer = Color(0xFF230E4A),
            background = Color(0xFFFCF7F4),
        )
    }

    ThemePalette.OCEAN_BLUE -> if (darkTheme) {
        buildDarkScheme(
            primary = Color(0xFF91C5FF),
            onPrimary = Color(0xFF003263),
            primaryContainer = Color(0xFF00498C),
            onPrimaryContainer = Color(0xFFD4E6FF),
            secondary = Color(0xFF66D8DF),
            onSecondary = Color(0xFF00373A),
            secondaryContainer = Color(0xFF004F54),
            onSecondaryContainer = Color(0xFFC2F5F8),
            tertiary = Color(0xFFB5BFFF),
            onTertiary = Color(0xFF1B2B72),
            tertiaryContainer = Color(0xFF33438A),
            onTertiaryContainer = Color(0xFFDCE1FF),
            background = Color(0xFF0D141D),
        )
    } else {
        buildLightScheme(
            primary = Color(0xFF1565C0),
            primaryContainer = Color(0xFFD4E6FF),
            onPrimaryContainer = Color(0xFF001C3B),
            secondary = Color(0xFF007E87),
            secondaryContainer = Color(0xFFC6F3F6),
            onSecondaryContainer = Color(0xFF002022),
            tertiary = Color(0xFF4758A9),
            tertiaryContainer = Color(0xFFDCE1FF),
            onTertiaryContainer = Color(0xFF071759),
            background = Color(0xFFF5F8FC),
        )
    }

    ThemePalette.ROYAL_PURPLE -> if (darkTheme) {
        buildDarkScheme(
            primary = Color(0xFFD0BCFF),
            onPrimary = Color(0xFF381E72),
            primaryContainer = Color(0xFF4F378B),
            onPrimaryContainer = Color(0xFFEADDFF),
            secondary = Color(0xFFFFB1C8),
            onSecondary = Color(0xFF5D1130),
            secondaryContainer = Color(0xFF7B2947),
            onSecondaryContainer = Color(0xFFFFD9E3),
            tertiary = Color(0xFF8CD5E6),
            onTertiary = Color(0xFF003640),
            tertiaryContainer = Color(0xFF004F5C),
            onTertiaryContainer = Color(0xFFC6F2FC),
            background = Color(0xFF14111A),
        )
    } else {
        buildLightScheme(
            primary = Color(0xFF6A3FB5),
            primaryContainer = Color(0xFFEADDFF),
            onPrimaryContainer = Color(0xFF21005D),
            secondary = Color(0xFFB33968),
            secondaryContainer = Color(0xFFFFD9E3),
            onSecondaryContainer = Color(0xFF3E001B),
            tertiary = Color(0xFF177083),
            tertiaryContainer = Color(0xFFC8F1FA),
            onTertiaryContainer = Color(0xFF001F26),
            background = Color(0xFFF8F5FC),
        )
    }

    ThemePalette.ROSE_PINK -> if (darkTheme) {
        buildDarkScheme(
            primary = Color(0xFFFFB0C8),
            onPrimary = Color(0xFF5E1032),
            primaryContainer = Color(0xFF7D2748),
            onPrimaryContainer = Color(0xFFFFD9E4),
            secondary = Color(0xFFFFB59D),
            onSecondary = Color(0xFF5C1E0B),
            secondaryContainer = Color(0xFF7A341E),
            onSecondaryContainer = Color(0xFFFFDBD0),
            tertiary = Color(0xFFD1BCFF),
            onTertiary = Color(0xFF3A1F6F),
            tertiaryContainer = Color(0xFF523787),
            onTertiaryContainer = Color(0xFFEBDCFF),
            background = Color(0xFF191115),
        )
    } else {
        buildLightScheme(
            primary = Color(0xFFC2356B),
            primaryContainer = Color(0xFFFFD9E5),
            onPrimaryContainer = Color(0xFF3E001C),
            secondary = Color(0xFFBF5A36),
            secondaryContainer = Color(0xFFFFDBD0),
            onSecondaryContainer = Color(0xFF3B0E00),
            tertiary = Color(0xFF6847A1),
            tertiaryContainer = Color(0xFFEBDCFF),
            onTertiaryContainer = Color(0xFF22005B),
            background = Color(0xFFFDF6F8),
        )
    }

    ThemePalette.CLASSIC_DARK -> if (darkTheme) {
        buildDarkScheme(
            primary = Color(0xFFCBD5E1),
            onPrimary = Color(0xFF0F172A),
            primaryContainer = Color(0xFF334155),
            onPrimaryContainer = Color(0xFFF1F5F9),
            secondary = Color(0xFF60A5FA),
            onSecondary = Color(0xFF0B2545),
            secondaryContainer = Color(0xFF1E3A5F),
            onSecondaryContainer = Color(0xFFDBEAFE),
            tertiary = Color(0xFF34D399),
            onTertiary = Color(0xFF022C22),
            tertiaryContainer = Color(0xFF064E3B),
            onTertiaryContainer = Color(0xFFD1FAE5),
            background = Color(0xFF0B0F14),
        )
    } else {
        buildLightScheme(
            primary = Color(0xFF334155),
            primaryContainer = Color(0xFFE2E8F0),
            onPrimaryContainer = Color(0xFF0F172A),
            secondary = Color(0xFF2563EB),
            secondaryContainer = Color(0xFFDBEAFE),
            onSecondaryContainer = Color(0xFF1E3A8A),
            tertiary = Color(0xFF0F766E),
            tertiaryContainer = Color(0xFFCCFBF1),
            onTertiaryContainer = Color(0xFF134E4A),
            background = Color(0xFFF6F7F9),
        )
    }
}

val SankalpShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun resolveDarkTheme(preference: DarkModePreference): Boolean = when (preference) {
    DarkModePreference.SYSTEM -> isSystemInDarkTheme()
    DarkModePreference.LIGHT -> false
    DarkModePreference.DARK -> true
}

@Composable
fun SankalpTheme(
    appearance: AppearanceSettings = AppearanceSettings(),
    content: @Composable () -> Unit,
) {
    val isDark = resolveDarkTheme(appearance.darkMode)
    val baseScheme = remember(appearance.palette, isDark) {
        colorSchemeFor(appearance.palette, isDark)
    }
    val colorScheme = remember(baseScheme, appearance.textColor) {
        if (appearance.textColor == TextColorPreset.AUTO) {
            baseScheme
        } else {
            val fg = appearance.textColor.resolve(baseScheme.onBackground)
            val fgVariant = appearance.textColor.resolveVariant(baseScheme.onSurfaceVariant)
            baseScheme.copy(
                onBackground = fg,
                onSurface = fg,
                onSurfaceVariant = fgVariant,
            )
        }
    }
    val glass = remember(appearance.frostedGlassEnabled, appearance.hasActivePoster, isDark) {
        GlassStyle(
            enabled = appearance.frostedGlassEnabled,
            hasPoster = appearance.hasActivePoster,
            isDark = isDark,
        )
    }

    CompositionLocalProvider(
        LocalAppearanceSettings provides appearance,
        LocalGlassStyle provides glass,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SankalpTypography,
            shapes = SankalpShapes,
        ) {
            // Ensure translucent glass surfaces never fall back to Color.Black when contentColorFor misses alpha-modified fills.
            CompositionLocalProvider(
                LocalContentColor provides colorScheme.onBackground,
                content = content,
            )
        }
    }
}

enum class TabAccentKind(val previewDot: Color) {
    GENERAL(Color(0xFF90CAF9)),
    STUDY(Color(0xFFA5D6A7)),
    WORKOUT(Color(0xFFFFCC80)),
    PARTNER(Color(0xFFCE93D8)),
}

fun pastelColorSchemeFor(tab: TabAccentKind): ColorScheme = when (tab) {
    TabAccentKind.GENERAL -> lightColorScheme(
        primary = Color(0xFF1565C0),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFBBDEFB),
        onPrimaryContainer = Color(0xFF0D253F),
        secondary = Color(0xFF0277BD),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD4ECFC),
        onSecondaryContainer = Color(0xFF0A2A43),
        tertiary = Color(0xFF283593),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFE1E7F9),
        onTertiaryContainer = Color(0xFF141E4A),
        background = Color(0xFFE3F2FD),
        onBackground = Color(0xFF16202A),
        surface = Color(0xFFE3F2FD),
        onSurface = Color(0xFF16202A),
        surfaceVariant = Color(0xFFD6E8F8),
        onSurfaceVariant = Color(0xFF435362),
        surfaceContainerLowest = Color(0xFFF8FCFF),
        surfaceContainerLow = Color(0xFFEFF7FE),
        surfaceContainer = Color(0xFFE3F2FD),
        surfaceContainerHigh = Color(0xFFD5E9FA),
        surfaceContainerHighest = Color(0xFFC5E0F7),
        outline = Color(0xFF7B98B2),
        outlineVariant = Color(0xFFAEC6DB),
        error = MissedRed,
        onError = Color.White,
        errorContainer = MissedRedContainer,
    )

    TabAccentKind.STUDY -> lightColorScheme(
        primary = Color(0xFF2E7D32),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFC8E6C9),
        onPrimaryContainer = Color(0xFF102B13),
        secondary = Color(0xFF00796B),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCCEBE6),
        onSecondaryContainer = Color(0xFF062925),
        tertiary = Color(0xFF2E7D32),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD6F0D8),
        onTertiaryContainer = Color(0xFF102B13),
        background = Color(0xFFE8F5E9),
        onBackground = Color(0xFF162319),
        surface = Color(0xFFE8F5E9),
        onSurface = Color(0xFF162319),
        surfaceVariant = Color(0xFFD9EEDA),
        onSurfaceVariant = Color(0xFF405644),
        surfaceContainerLowest = Color(0xFFF9FFFA),
        surfaceContainerLow = Color(0xFFF0FAF1),
        surfaceContainer = Color(0xFFE8F5E9),
        surfaceContainerHigh = Color(0xFFD7EED8),
        surfaceContainerHighest = Color(0xFFC8E6CA),
        outline = Color(0xFF7EA382),
        outlineVariant = Color(0xFFB1D1B4),
        error = MissedRed,
        onError = Color.White,
        errorContainer = MissedRedContainer,
    )

    TabAccentKind.WORKOUT -> lightColorScheme(
        primary = Color(0xFFD84315),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE0B2),
        onPrimaryContainer = Color(0xFF3A1903),
        secondary = Color(0xFFE65100),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFE4C4),
        onSecondaryContainer = Color(0xFF3E1A04),
        tertiary = Color(0xFFBF360C),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFE2D6),
        onTertiaryContainer = Color(0xFF361204),
        background = Color(0xFFFFF3E0),
        onBackground = Color(0xFF261A10),
        surface = Color(0xFFFFF3E0),
        onSurface = Color(0xFF261A10),
        surfaceVariant = Color(0xFFFBE7C9),
        onSurfaceVariant = Color(0xFF5B4837),
        surfaceContainerLowest = Color(0xFFFFFDF9),
        surfaceContainerLow = Color(0xFFFFF8EE),
        surfaceContainer = Color(0xFFFFF3E0),
        surfaceContainerHigh = Color(0xFFFDE8C8),
        surfaceContainerHighest = Color(0xFFFADAB0),
        outline = Color(0xFFB69269),
        outlineVariant = Color(0xFFDFC4A3),
        error = MissedRed,
        onError = Color.White,
        errorContainer = MissedRedContainer,
    )

    TabAccentKind.PARTNER -> lightColorScheme(
        primary = Color(0xFF7B1FA2),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE1BEE7),
        onPrimaryContainer = Color(0xFF2A0B38),
        secondary = Color(0xFF8E24AA),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFECD4F1),
        onSecondaryContainer = Color(0xFF2F0E3B),
        tertiary = Color(0xFF5E35B1),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFE3DCF7),
        onTertiaryContainer = Color(0xFF1E1042),
        background = Color(0xFFF3E5F5),
        onBackground = Color(0xFF211526),
        surface = Color(0xFFF3E5F5),
        onSurface = Color(0xFF211526),
        surfaceVariant = Color(0xFFEAD5EE),
        onSurfaceVariant = Color(0xFF53415C),
        surfaceContainerLowest = Color(0xFFFDF9FF),
        surfaceContainerLow = Color(0xFFF8EFFA),
        surfaceContainer = Color(0xFFF3E5F5),
        surfaceContainerHigh = Color(0xFFE9D4EC),
        surfaceContainerHighest = Color(0xFFDFC2E3),
        outline = Color(0xFF9F7FA7),
        outlineVariant = Color(0xFFCEB2D4),
        error = MissedRed,
        onError = Color.White,
        errorContainer = MissedRedContainer,
    )
}

fun TabAccentKind.defaultPreset(): TabThemePreset = when (this) {
    TabAccentKind.GENERAL -> TabThemePreset.PASTEL_SKY
    TabAccentKind.STUDY -> TabThemePreset.PASTEL_MINT
    TabAccentKind.WORKOUT -> TabThemePreset.PASTEL_PEACH
    TabAccentKind.PARTNER -> TabThemePreset.PASTEL_LAVENDER
}

/**
 * Rich frosted dark-glass per-tab accent schemes used by default in Dark Mode so glass cards,
 * specular borders, and ambient glow orbs look crisp and dimensional without turning bright white.
 */
fun darkGlassColorSchemeFor(tab: TabAccentKind): ColorScheme = when (tab) {
    TabAccentKind.GENERAL -> buildDarkScheme(
        primary = Color(0xFF64B5F6),
        onPrimary = Color(0xFF002F52),
        primaryContainer = Color(0xFF132D4A),
        onPrimaryContainer = Color(0xFFD2E8FF),
        secondary = Color(0xFF4FC3F7),
        onSecondary = Color(0xFF003247),
        secondaryContainer = Color(0xFF0F3B52),
        onSecondaryContainer = Color(0xFFCDEEFF),
        tertiary = Color(0xFF90CAF9),
        onTertiary = Color(0xFF0A2E4D),
        tertiaryContainer = Color(0xFF193C5C),
        onTertiaryContainer = Color(0xFFDCEEFF),
        background = Color(0xFF0B121B),
    )

    TabAccentKind.STUDY -> buildDarkScheme(
        primary = Color(0xFF66D9A6),
        onPrimary = Color(0xFF003824),
        primaryContainer = Color(0xFF123327),
        onPrimaryContainer = Color(0xFFC6F5DE),
        secondary = Color(0xFF81C784),
        onSecondary = Color(0xFF0B3812),
        secondaryContainer = Color(0xFF194220),
        onSecondaryContainer = Color(0xFFD1F2D4),
        tertiary = Color(0xFF4DD0B8),
        onTertiary = Color(0xFF003730),
        tertiaryContainer = Color(0xFF0F3E37),
        onTertiaryContainer = Color(0xFFC4F5EC),
        background = Color(0xFF0B1511),
    )

    TabAccentKind.WORKOUT -> buildDarkScheme(
        primary = Color(0xFFFFAB76),
        onPrimary = Color(0xFF4E1E00),
        primaryContainer = Color(0xFF3E2215),
        onPrimaryContainer = Color(0xFFFFE0CE),
        secondary = Color(0xFFFFC178),
        onSecondary = Color(0xFF472900),
        secondaryContainer = Color(0xFF4A2F0C),
        onSecondaryContainer = Color(0xFFFFE7C8),
        tertiary = Color(0xFFFF8A65),
        onTertiary = Color(0xFF531802),
        tertiaryContainer = Color(0xFF461F13),
        onTertiaryContainer = Color(0xFFFFDCD0),
        background = Color(0xFF15100D),
    )

    TabAccentKind.PARTNER -> buildDarkScheme(
        primary = Color(0xFFCE93D8),
        onPrimary = Color(0xFF3D0E47),
        primaryContainer = Color(0xFF311B3F),
        onPrimaryContainer = Color(0xFFF3D9F8),
        secondary = Color(0xFFB39DDB),
        onSecondary = Color(0xFF28154E),
        secondaryContainer = Color(0xFF2D1E4B),
        onSecondaryContainer = Color(0xFFE7DEFC),
        tertiary = Color(0xFFF48FB1),
        onTertiary = Color(0xFF4F0E27),
        tertiaryContainer = Color(0xFF471B2E),
        onTertiaryContainer = Color(0xFFFFD8E6),
        background = Color(0xFF130E19),
    )
}

private fun contrastRatio(c1: Color, c2: Color): Float {
    val l1 = c1.luminance()
    val l2 = c2.luminance()
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05f) / (darker + 0.05f)
}

/**
 * Adjusts a chosen foreground text color only if its contrast against [background] would be
 * hard to read, preserving its hue tint while keeping text & icons crisp (WCAG >= 4.5:1 target).
 */
fun ensureReadableTextColor(candidate: Color, background: Color, isDarkBg: Boolean): Color {
    if (contrastRatio(candidate, background) >= 4.5f) return candidate
    val anchor = if (isDarkBg) Color.White else Color(0xFF12181E)
    var fraction = 0.2f
    while (fraction <= 1.0f) {
        val adjusted = lerp(candidate, anchor, fraction)
        if (contrastRatio(adjusted, background) >= 4.5f) return adjusted
        fraction += 0.15f
    }
    return anchor
}

fun resolveTabColorScheme(
    tab: TabAccentKind,
    override: TabThemeOverride,
    preferDarkMode: Boolean = true,
): Pair<ColorScheme, Boolean> {
    if (override.themePreset == TabThemePreset.DEFAULT) {
        val baseScheme = if (preferDarkMode) darkGlassColorSchemeFor(tab) else pastelColorSchemeFor(tab)
        if (override.textColor == TextColorPreset.AUTO) {
            return baseScheme to preferDarkMode
        }
        val safeOnBg = ensureReadableTextColor(override.textColor.color, baseScheme.background, preferDarkMode)
        val safeOnCard = ensureReadableTextColor(override.textColor.color, baseScheme.surfaceContainerLowest, preferDarkMode)
        val safeOnSurface = if (contrastRatio(safeOnBg, baseScheme.surfaceContainerLowest) >= 4.5f) safeOnBg else safeOnCard
        val safeVariant = safeOnSurface.copy(alpha = if (preferDarkMode) 0.78f else 0.74f)
        return baseScheme.copy(
            onBackground = safeOnBg,
            onSurface = safeOnSurface,
            onSurfaceVariant = safeVariant,
        ) to preferDarkMode
    }
    val effectivePreset = override.themePreset
    val baseScheme: ColorScheme = when (effectivePreset) {
        TabThemePreset.DEFAULT,
        TabThemePreset.PASTEL_SKY -> pastelColorSchemeFor(TabAccentKind.GENERAL)
        TabThemePreset.PASTEL_MINT -> pastelColorSchemeFor(TabAccentKind.STUDY)
        TabThemePreset.PASTEL_PEACH -> pastelColorSchemeFor(TabAccentKind.WORKOUT)
        TabThemePreset.PASTEL_LAVENDER -> pastelColorSchemeFor(TabAccentKind.PARTNER)
        TabThemePreset.PASTEL_ROSE -> lightColorScheme(
            primary = Color(0xFFC2185B),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFF8BBD0),
            onPrimaryContainer = Color(0xFF3E0A1E),
            secondary = Color(0xFFAD1457),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFCE0EC),
            onSecondaryContainer = Color(0xFF38091C),
            tertiary = Color(0xFF880E4F),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFF5D5E4),
            onTertiaryContainer = Color(0xFF33061C),
            background = Color(0xFFFCE4EC),
            onBackground = Color(0xFF2A141D),
            surface = Color(0xFFFCE4EC),
            onSurface = Color(0xFF2A141D),
            surfaceVariant = Color(0xFFF4D3DF),
            onSurfaceVariant = Color(0xFF5E3F4B),
            surfaceContainerLowest = Color(0xFFFFFAFC),
            surfaceContainerLow = Color(0xFFFDF0F4),
            surfaceContainer = Color(0xFFFCE4EC),
            surfaceContainerHigh = Color(0xFFF7D5E1),
            surfaceContainerHighest = Color(0xFFF0C4D4),
            outline = Color(0xFFB38697),
            outlineVariant = Color(0xFFD9B7C4),
            error = MissedRed,
            onError = Color.White,
            errorContainer = MissedRedContainer,
        )
        TabThemePreset.PASTEL_CREAM -> lightColorScheme(
            primary = Color(0xFF9E6B00),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFECB3),
            onPrimaryContainer = Color(0xFF332200),
            secondary = Color(0xFF8C5A00),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFFF0C2),
            onSecondaryContainer = Color(0xFF2F1D00),
            tertiary = Color(0xFF6D4C41),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFEDE0DB),
            onTertiaryContainer = Color(0xFF271813),
            background = Color(0xFFFFFDE7),
            onBackground = Color(0xFF25210F),
            surface = Color(0xFFFFFDE7),
            onSurface = Color(0xFF25210F),
            surfaceVariant = Color(0xFFF4F0CE),
            onSurfaceVariant = Color(0xFF57523A),
            surfaceContainerLowest = Color(0xFFFFFFFA),
            surfaceContainerLow = Color(0xFFFFFEF0),
            surfaceContainer = Color(0xFFFFFDE7),
            surfaceContainerHigh = Color(0xFFF7F3CF),
            surfaceContainerHighest = Color(0xFFEDE8BC),
            outline = Color(0xFFA8A07A),
            outlineVariant = Color(0xFFD4CCA9),
            error = MissedRed,
            onError = Color.White,
            errorContainer = MissedRedContainer,
        )
        TabThemePreset.PASTEL_AQUA -> lightColorScheme(
            primary = Color(0xFF00838F),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFB2EBF2),
            onPrimaryContainer = Color(0xFF002B30),
            secondary = Color(0xFF00796B),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFC4EAE5),
            onSecondaryContainer = Color(0xFF002924),
            tertiary = Color(0xFF0277BD),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFCBE7F7),
            onTertiaryContainer = Color(0xFF04263B),
            background = Color(0xFFE0F7FA),
            onBackground = Color(0xFF102427),
            surface = Color(0xFFE0F7FA),
            onSurface = Color(0xFF102427),
            surfaceVariant = Color(0xFFCEEDF1),
            onSurfaceVariant = Color(0xFF3A575B),
            surfaceContainerLowest = Color(0xFFF6FEFF),
            surfaceContainerLow = Color(0xFFECFBFD),
            surfaceContainer = Color(0xFFE0F7FA),
            surfaceContainerHigh = Color(0xFFD1EFF3),
            surfaceContainerHighest = Color(0xFFC0E6EB),
            outline = Color(0xFF709EA4),
            outlineVariant = Color(0xFFA4CAD0),
            error = MissedRed,
            onError = Color.White,
            errorContainer = MissedRedContainer,
        )
        TabThemePreset.DARK_EMERALD -> buildDarkScheme(
            primary = Color(0xFF4DD0B8),
            onPrimary = Color(0xFF003730),
            primaryContainer = Color(0xFF0B5046),
            onPrimaryContainer = Color(0xFFB8F5EA),
            secondary = Color(0xFF81C784),
            onSecondary = Color(0xFF0D3B14),
            secondaryContainer = Color(0xFF1F5428),
            onSecondaryContainer = Color(0xFFD1F2D4),
            tertiary = Color(0xFF80CBC4),
            onTertiary = Color(0xFF00332F),
            tertiaryContainer = Color(0xFF114D47),
            onTertiaryContainer = Color(0xFFCCF2EE),
            background = Color(0xFF0E1715),
        )
        TabThemePreset.DARK_MIDNIGHT -> buildDarkScheme(
            primary = Color(0xFF60A5FA),
            onPrimary = Color(0xFF072B57),
            primaryContainer = Color(0xFF15437D),
            onPrimaryContainer = Color(0xFFD6E8FF),
            secondary = Color(0xFF67E8F9),
            onSecondary = Color(0xFF00363E),
            secondaryContainer = Color(0xFF0A4E59),
            onSecondaryContainer = Color(0xFFC7F6FC),
            tertiary = Color(0xFFA5B4FC),
            onTertiary = Color(0xFF1B2460),
            tertiaryContainer = Color(0xFF2D3987),
            onTertiaryContainer = Color(0xFFE0E6FF),
            background = Color(0xFF0F172A),
        )
        TabThemePreset.DARK_PLUM -> buildDarkScheme(
            primary = Color(0xFFCE93D8),
            onPrimary = Color(0xFF3E1049),
            primaryContainer = Color(0xFF5A2169),
            onPrimaryContainer = Color(0xFFF3D9F8),
            secondary = Color(0xFFF48FB1),
            onSecondary = Color(0xFF4F0E28),
            secondaryContainer = Color(0xFF701E3F),
            onSecondaryContainer = Color(0xFFFFD6E4),
            tertiary = Color(0xFFB39DDB),
            onTertiary = Color(0xFF2B1752),
            tertiaryContainer = Color(0xFF422A73),
            onTertiaryContainer = Color(0xFFE7DEFC),
            background = Color(0xFF17111E),
        )
        TabThemePreset.DARK_SUNSET -> buildDarkScheme(
            primary = Color(0xFFFFAB91),
            onPrimary = Color(0xFF541C0A),
            primaryContainer = Color(0xFF752F17),
            onPrimaryContainer = Color(0xFFFFDED4),
            secondary = Color(0xFFFFCC80),
            onSecondary = Color(0xFF4A2B00),
            secondaryContainer = Color(0xFF694100),
            onSecondaryContainer = Color(0xFFFFE6C2),
            tertiary = Color(0xFFF48FB1),
            onTertiary = Color(0xFF4E0E26),
            tertiaryContainer = Color(0xFF6D1E3B),
            onTertiaryContainer = Color(0xFFFFD6E4),
            background = Color(0xFF1B1210),
        )
        TabThemePreset.DARK_SLATE -> buildDarkScheme(
            primary = Color(0xFF94A3B8),
            onPrimary = Color(0xFF121C29),
            primaryContainer = Color(0xFF263345),
            onPrimaryContainer = Color(0xFFDCE5F2),
            secondary = Color(0xFF7DD3FC),
            onSecondary = Color(0xFF003248),
            secondaryContainer = Color(0xFF0F4A66),
            onSecondaryContainer = Color(0xFFCDEEFF),
            tertiary = Color(0xFFA7F3D0),
            onTertiary = Color(0xFF043828),
            tertiaryContainer = Color(0xFF10523D),
            onTertiaryContainer = Color(0xFFD1FAE5),
            background = Color(0xFF121619),
        )
    }
    val isTabDark = effectivePreset.isDark
    if (override.textColor == TextColorPreset.AUTO) {
        return baseScheme to isTabDark
    }
    val safeOnBg = ensureReadableTextColor(override.textColor.color, baseScheme.background, isTabDark)
    val safeOnCard = ensureReadableTextColor(override.textColor.color, baseScheme.surfaceContainerLowest, isTabDark)
    val safeOnSurface = if (contrastRatio(safeOnBg, baseScheme.surfaceContainerLowest) >= 4.5f) safeOnBg else safeOnCard
    val safeVariant = safeOnSurface.copy(alpha = if (isTabDark) 0.78f else 0.74f)
    return baseScheme.copy(
        onBackground = safeOnBg,
        onSurface = safeOnSurface,
        onSurfaceVariant = safeVariant,
    ) to isTabDark
}

/**
 * Smoothly animates the active tab's light pastel or custom theme tint, cards, and active accents
 * while enforcing crisp readable text contrast. When [enabled] is false, passes through
 * the user's global custom theme untouched.
 */
@Composable
fun TabPastelTheme(
    tab: TabAccentKind,
    enabled: Boolean,
    appearance: AppearanceSettings,
    override: TabThemeOverride = TabThemeOverride(),
    preferDarkMode: Boolean = resolveDarkTheme(appearance.darkMode),
    content: @Composable (isTabDark: Boolean) -> Unit,
) {
    if (!enabled) {
        content(preferDarkMode)
        return
    }
    val (target, isTabDark) = remember(tab, override, preferDarkMode) {
        resolveTabColorScheme(tab, override, preferDarkMode)
    }
    val animSpec = tween<Color>(durationMillis = 320)

    val primary by animateColorAsState(target.primary, animSpec, label = "tab_primary")
    val onPrimary by animateColorAsState(target.onPrimary, animSpec, label = "tab_on_primary")
    val primaryContainer by animateColorAsState(target.primaryContainer, animSpec, label = "tab_primary_c")
    val onPrimaryContainer by animateColorAsState(target.onPrimaryContainer, animSpec, label = "tab_on_primary_c")
    val secondary by animateColorAsState(target.secondary, animSpec, label = "tab_secondary")
    val onSecondary by animateColorAsState(target.onSecondary, animSpec, label = "tab_on_secondary")
    val secondaryContainer by animateColorAsState(target.secondaryContainer, animSpec, label = "tab_secondary_c")
    val onSecondaryContainer by animateColorAsState(target.onSecondaryContainer, animSpec, label = "tab_on_secondary_c")
    val tertiary by animateColorAsState(target.tertiary, animSpec, label = "tab_tertiary")
    val onTertiary by animateColorAsState(target.onTertiary, animSpec, label = "tab_on_tertiary")
    val tertiaryContainer by animateColorAsState(target.tertiaryContainer, animSpec, label = "tab_tertiary_c")
    val onTertiaryContainer by animateColorAsState(target.onTertiaryContainer, animSpec, label = "tab_on_tertiary_c")
    val background by animateColorAsState(target.background, animSpec, label = "tab_bg")
    val onBackground by animateColorAsState(target.onBackground, animSpec, label = "tab_on_bg")
    val onSurface by animateColorAsState(target.onSurface, animSpec, label = "tab_on_surf")
    val surfaceVariant by animateColorAsState(target.surfaceVariant, animSpec, label = "tab_sv")
    val onSurfaceVariant by animateColorAsState(target.onSurfaceVariant, animSpec, label = "tab_osv")
    val scLowest by animateColorAsState(target.surfaceContainerLowest, animSpec, label = "tab_sc_lowest")
    val scLow by animateColorAsState(target.surfaceContainerLow, animSpec, label = "tab_sc_low")
    val scHigh by animateColorAsState(target.surfaceContainerHigh, animSpec, label = "tab_sc_high")
    val scHighest by animateColorAsState(target.surfaceContainerHighest, animSpec, label = "tab_sc_highest")
    val outline by animateColorAsState(target.outline, animSpec, label = "tab_outline")
    val outlineVariant by animateColorAsState(target.outlineVariant, animSpec, label = "tab_outline_v")

    val animatedScheme = target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = background,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLowest = scLowest,
        surfaceContainerLow = scLow,
        surfaceContainer = background,
        surfaceContainerHigh = scHigh,
        surfaceContainerHighest = scHighest,
        outline = outline,
        outlineVariant = outlineVariant,
    )

    val tabGlass = remember(appearance.frostedGlassEnabled, isTabDark) {
        GlassStyle(
            enabled = appearance.frostedGlassEnabled,
            hasPoster = false,
            isDark = isTabDark,
        )
    }

    CompositionLocalProvider(LocalGlassStyle provides tabGlass) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = SankalpTypography,
            shapes = SankalpShapes,
        ) {
            CompositionLocalProvider(LocalContentColor provides animatedScheme.onBackground) {
                content(isTabDark)
            }
        }
    }
}

/**
 * Full-screen ambient background layer displaying either the user's local compressed gallery
 * poster image or a built-in gradient preset, with optical blur (API 31+) and adjustable dim scrim.
 */
@Composable
fun BackdropPosterLayer(
    appearance: AppearanceSettings,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val customBitmap = remember(appearance.posterPreset, appearance.customPosterVersion) {
        if (appearance.posterPreset == PosterPreset.CUSTOM) {
            AppearancePreferences.loadCustomPosterBitmap(context)
        } else {
            null
        }
    }

    val bgModifier = if (appearance.frostedGlassEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(12.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        when {
            appearance.posterPreset == PosterPreset.CUSTOM && customBitmap != null -> {
                Image(
                    bitmap = customBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(bgModifier),
                )
            }
            appearance.posterPreset != PosterPreset.NONE && appearance.posterPreset != PosterPreset.CUSTOM -> {
                val colors = if (isDark) {
                    appearance.posterPreset.darkGradient
                } else {
                    appearance.posterPreset.lightGradient
                }
                if (colors.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(colors = colors)),
                    )
                }
            }
            appearance.frostedGlassEnabled -> {
                // Layered ambient glow orbs so Dark Mirror Glass & Light Frosted Glass look dimensional immediately.
                val primaryGlow = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.12f)
                val primarySoft = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.08f else 0.04f)
                val secondaryGlow = MaterialTheme.colorScheme.secondary.copy(alpha = if (isDark) 0.14f else 0.08f)
                val tertiaryGlow = MaterialTheme.colorScheme.tertiary.copy(alpha = if (isDark) 0.12f else 0.06f)
                val bgBase = MaterialTheme.colorScheme.background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithCache {
                            val topLeftOrb = Brush.radialGradient(
                                colors = listOf(primaryGlow, primarySoft, Color.Transparent),
                                center = Offset(size.width * 0.16f, size.height * 0.08f),
                                radius = size.maxDimension * 0.62f,
                            )
                            val midRightOrb = Brush.radialGradient(
                                colors = listOf(tertiaryGlow, Color.Transparent),
                                center = Offset(size.width * 0.92f, size.height * 0.42f),
                                radius = size.maxDimension * 0.48f,
                            )
                            val bottomOrb = Brush.radialGradient(
                                colors = listOf(secondaryGlow, Color.Transparent),
                                center = Offset(size.width * 0.72f, size.height * 0.92f),
                                radius = size.maxDimension * 0.56f,
                            )
                            onDrawBehind {
                                drawRect(color = bgBase)
                                drawRect(brush = topLeftOrb)
                                drawRect(brush = midRightOrb)
                                drawRect(brush = bottomOrb)
                            }
                        },
                )
            }
        }

        // Adjustable dim/scrim overlay over posters so tasks and text stay crisp and readable.
        if (appearance.hasActivePoster && appearance.posterDimOpacity > 0.005f) {
            val scrimBase = if (isDark) Color.Black else Color.White
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimBase.copy(alpha = appearance.posterDimOpacity.coerceIn(0f, 0.75f))),
            )
        }
    }
}
