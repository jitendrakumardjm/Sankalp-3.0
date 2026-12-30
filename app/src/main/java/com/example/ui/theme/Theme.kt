package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    val colorScheme = remember(appearance.palette, isDark) {
        colorSchemeFor(appearance.palette, isDark)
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
            content = content,
        )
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
