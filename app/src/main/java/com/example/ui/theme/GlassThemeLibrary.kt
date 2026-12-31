package com.example.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

enum class ThemeFamily(val raw: String, val labelEn: String, val labelHi: String) {
    ALL("ALL", "All", "सभी"),
    SIGNATURE("SIGNATURE", "Signature", "सिग्नेचर"),
    BLUES("BLUES", "Blues", "नीला"),
    GREENS("GREENS", "Greens", "हरा"),
    PURPLES("PURPLES", "Purples", "बैंगनी"),
    WARM("WARM", "Warm", "गर्म रंग"),
    GOLDS("GOLDS", "Golds", "सुनहरा"),
    MONOCHROME("MONOCHROME", "Glass", "ग्लास"),
}

enum class ThemeScopeKey(
    val raw: String,
    val parentMainTab: ThemeScopeKey?,
    val isMainTab: Boolean = false,
    val isGlobal: Boolean = false,
) {
    GLOBAL("GLOBAL", null, isMainTab = false, isGlobal = true),

    // Main bottom navigation tabs
    TAB_TASKS("TAB_TASKS", null, isMainTab = true),
    TAB_PROGRESS("TAB_PROGRESS", null, isMainTab = true),
    TAB_CIRCLE("TAB_CIRCLE", null, isMainTab = true),

    // Sub-tabs under Tasks
    SUB_TASKS_GENERAL("SUB_TASKS_GENERAL", TAB_TASKS),
    SUB_TASKS_STUDY("SUB_TASKS_STUDY", TAB_TASKS),
    SUB_TASKS_WORKOUT("SUB_TASKS_WORKOUT", TAB_TASKS),

    // Sub-tabs under My Progress
    SUB_PROGRESS_TODAY("SUB_PROGRESS_TODAY", TAB_PROGRESS),
    SUB_PROGRESS_HISTORY("SUB_PROGRESS_HISTORY", TAB_PROGRESS),
    SUB_PROGRESS_AI("SUB_PROGRESS_AI", TAB_PROGRESS),

    // Sub-tabs under Circle
    SUB_CIRCLE_PEOPLE("SUB_CIRCLE_PEOPLE", TAB_CIRCLE),
    SUB_CIRCLE_ADD_NEW("SUB_CIRCLE_ADD_NEW", TAB_CIRCLE);

    fun subTabs(): List<ThemeScopeKey> = when (this) {
        TAB_TASKS -> listOf(SUB_TASKS_GENERAL, SUB_TASKS_STUDY, SUB_TASKS_WORKOUT)
        TAB_PROGRESS -> listOf(SUB_PROGRESS_TODAY, SUB_PROGRESS_HISTORY, SUB_PROGRESS_AI)
        TAB_CIRCLE -> listOf(SUB_CIRCLE_PEOPLE, SUB_CIRCLE_ADD_NEW)
        else -> emptyList()
    }

    companion object {
        val mainTabs: List<ThemeScopeKey> = listOf(TAB_TASKS, TAB_PROGRESS, TAB_CIRCLE)

        fun fromRaw(raw: String?): ThemeScopeKey? =
            entries.firstOrNull { it.raw == raw }
    }
}

@Immutable
data class GlassThemePreset(
    val id: String,
    val name: String,
    val family: ThemeFamily,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val darkBackground: Color,
    val lightBackground: Color,
    val isSignature: Boolean = false,
) {
    fun toColorScheme(isDark: Boolean): ColorScheme {
        return if (isDark) buildDarkGlassScheme() else buildLightGlassScheme()
    }

    private fun buildDarkGlassScheme(): ColorScheme {
        val onPrimary = if (primary.luminance() > 0.36f) {
            lerp(primary, Color.Black, 0.84f)
        } else {
            Color.White
        }
        val onSecondary = if (secondary.luminance() > 0.36f) {
            lerp(secondary, Color.Black, 0.84f)
        } else {
            Color.White
        }
        val onTertiary = if (tertiary.luminance() > 0.36f) {
            lerp(tertiary, Color.Black, 0.84f)
        } else {
            Color.White
        }
        val primaryContainer = lerp(darkBackground, primary, 0.24f)
        val secondaryContainer = lerp(darkBackground, secondary, 0.22f)
        val tertiaryContainer = lerp(darkBackground, tertiary, 0.22f)
        val onPrimaryContainer = lerp(primary, Color.White, 0.72f)
        val onSecondaryContainer = lerp(secondary, Color.White, 0.72f)
        val onTertiaryContainer = lerp(tertiary, Color.White, 0.72f)

        val scLowest = lerp(darkBackground, Color.White, 0.045f)
        val scLow = lerp(darkBackground, Color.White, 0.07f)
        val scHigh = lerp(darkBackground, Color.White, 0.11f)
        val scHighest = lerp(darkBackground, Color.White, 0.15f)
        val surfaceVariant = lerp(darkBackground, primary, 0.12f)
        val onBg = Color(0xFFF1F5F9)
        val onSurfaceVariant = Color(0xFFCBD5E1)
        val outline = lerp(darkBackground, primary, 0.36f)
        val outlineVariant = lerp(darkBackground, Color.White, 0.16f)

        return darkColorScheme(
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
            background = darkBackground,
            onBackground = onBg,
            surface = darkBackground,
            onSurface = onBg,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceContainerLowest = scLowest,
            surfaceContainerLow = scLow,
            surfaceContainer = darkBackground,
            surfaceContainerHigh = scHigh,
            surfaceContainerHighest = scHighest,
            outline = outline,
            outlineVariant = outlineVariant,
            error = MissedRed,
            onError = Color.White,
            errorContainer = MissedRedContainer,
        )
    }

    private fun buildLightGlassScheme(): ColorScheme {
        val deepPrimary = lerp(primary, Color.Black, 0.36f)
        val deepSecondary = lerp(secondary, Color.Black, 0.36f)
        val deepTertiary = lerp(tertiary, Color.Black, 0.36f)
        val primaryContainer = lerp(lightBackground, primary, 0.20f)
        val secondaryContainer = lerp(lightBackground, secondary, 0.18f)
        val tertiaryContainer = lerp(lightBackground, tertiary, 0.18f)
        val onPrimaryContainer = lerp(deepPrimary, Color.Black, 0.45f)
        val onSecondaryContainer = lerp(deepSecondary, Color.Black, 0.45f)
        val onTertiaryContainer = lerp(deepTertiary, Color.Black, 0.45f)

        val scLowest = Color.White
        val scLow = lerp(lightBackground, Color.White, 0.55f)
        val scHigh = lerp(lightBackground, primary, 0.10f)
        val scHighest = lerp(lightBackground, primary, 0.16f)
        val surfaceVariant = lerp(lightBackground, primary, 0.14f)
        val onBg = Color(0xFF141B24)
        val onSurfaceVariant = Color(0xFF425061)
        val outline = lerp(lightBackground, deepPrimary, 0.42f)
        val outlineVariant = lerp(lightBackground, Color.Black, 0.14f)

        return lightColorScheme(
            primary = deepPrimary,
            onPrimary = Color.White,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = deepSecondary,
            onSecondary = Color.White,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = deepTertiary,
            onTertiary = Color.White,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = lightBackground,
            onBackground = onBg,
            surface = lightBackground,
            onSurface = onBg,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceContainerLowest = scLowest,
            surfaceContainerLow = scLow,
            surfaceContainer = lightBackground,
            surfaceContainerHigh = scHigh,
            surfaceContainerHighest = scHighest,
            outline = outline,
            outlineVariant = outlineVariant,
            error = MissedRed,
            onError = Color.White,
            errorContainer = MissedRedContainer,
        )
    }
}

/**
 * Lightweight programmatic library of 180 curated dark-mode frosted & liquid glass themes.
 * Keeps APK size tiny while guaranteeing smooth 60fps horizontal LazyRow scrolling.
 */
object GlassThemeLibrary {
    private fun hsv(h: Float, s: Float, v: Float): Color {
        val hue = ((h % 360f) + 360f) % 360f
        return Color(AndroidColor.HSVToColor(floatArrayOf(hue, s.coerceIn(0f, 1f), v.coerceIn(0f, 1f))))
    }

    private val signaturePresets: List<GlassThemePreset> = listOf(
        GlassThemePreset(
            id = "sig_iphone_liquid",
            name = "Liquid Glass",
            family = ThemeFamily.SIGNATURE,
            primary = Color(0xFF9ED5FF),
            secondary = Color(0xFFC4B5FD),
            tertiary = Color(0xFF67E8F9),
            darkBackground = Color(0xFF0A101B),
            lightBackground = Color(0xFFF0F6FF),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_midnight_gold",
            name = "Midnight Gold",
            family = ThemeFamily.GOLDS,
            primary = Color(0xFFFBBF24),
            secondary = Color(0xFFF59E0B),
            tertiary = Color(0xFFA78BFA),
            darkBackground = Color(0xFF0F0D12),
            lightBackground = Color(0xFFFCF8EE),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_royal_cyan",
            name = "Royal Cyan",
            family = ThemeFamily.BLUES,
            primary = Color(0xFF5B9BFF),
            secondary = Color(0xFF22D3EE),
            tertiary = Color(0xFF7DD3FC),
            darkBackground = Color(0xFF0A111F),
            lightBackground = Color(0xFFEDF4FF),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_cosmic_violet",
            name = "Cosmic Violet",
            family = ThemeFamily.PURPLES,
            primary = Color(0xFFA78BFA),
            secondary = Color(0xFF818CF8),
            tertiary = Color(0xFFE879F9),
            darkBackground = Color(0xFF100C1E),
            lightBackground = Color(0xFFF5F1FF),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_nebula_rose",
            name = "Nebula Rose",
            family = ThemeFamily.WARM,
            primary = Color(0xFFFB7185),
            secondary = Color(0xFFF472B6),
            tertiary = Color(0xFFC084FC),
            darkBackground = Color(0xFF170D14),
            lightBackground = Color(0xFFFFF1F5),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_deep_emerald",
            name = "Deep Emerald",
            family = ThemeFamily.GREENS,
            primary = Color(0xFF34D399),
            secondary = Color(0xFF2DD4BF),
            tertiary = Color(0xFF6EE7B7),
            darkBackground = Color(0xFF081413),
            lightBackground = Color(0xFFECFAF5),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_arctic_silver",
            name = "Arctic Silver",
            family = ThemeFamily.MONOCHROME,
            primary = Color(0xFFE2E8F0),
            secondary = Color(0xFF94A3B8),
            tertiary = Color(0xFF7DD3FC),
            darkBackground = Color(0xFF0B0F14),
            lightBackground = Color(0xFFF4F7FA),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_amber_dusk",
            name = "Amber Dusk",
            family = ThemeFamily.GOLDS,
            primary = Color(0xFFFB923C),
            secondary = Color(0xFFFBBF24),
            tertiary = Color(0xFFF43F5E),
            darkBackground = Color(0xFF160E0A),
            lightBackground = Color(0xFFFFF5EB),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_ocean_slate",
            name = "Ocean Slate",
            family = ThemeFamily.BLUES,
            primary = Color(0xFF38BDF8),
            secondary = Color(0xFF64748B),
            tertiary = Color(0xFF2DD4BF),
            darkBackground = Color(0xFF091218),
            lightBackground = Color(0xFFEDF7FC),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_aurora_teal",
            name = "Aurora Teal",
            family = ThemeFamily.GREENS,
            primary = Color(0xFF2DD4BF),
            secondary = Color(0xFF38BDF8),
            tertiary = Color(0xFFA7F3D0),
            darkBackground = Color(0xFF071516),
            lightBackground = Color(0xFFEBFBF9),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_obsidian_indigo",
            name = "Obsidian Indigo",
            family = ThemeFamily.PURPLES,
            primary = Color(0xFF818CF8),
            secondary = Color(0xFF6366F1),
            tertiary = Color(0xFF38BDF8),
            darkBackground = Color(0xFF0A0B18),
            lightBackground = Color(0xFFEEF1FF),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_obsidian_ruby",
            name = "Obsidian Ruby",
            family = ThemeFamily.WARM,
            primary = Color(0xFFF43F5E),
            secondary = Color(0xFFFB7185),
            tertiary = Color(0xFFFB923C),
            darkBackground = Color(0xFF180A0E),
            lightBackground = Color(0xFFFFF0F3),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_forest_jade",
            name = "Forest Jade",
            family = ThemeFamily.GREENS,
            primary = Color(0xFF4ADE80),
            secondary = Color(0xFF10B981),
            tertiary = Color(0xFF2DD4BF),
            darkBackground = Color(0xFF09150E),
            lightBackground = Color(0xFFEDFBEF),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_sapphire_mist",
            name = "Sapphire Mist",
            family = ThemeFamily.BLUES,
            primary = Color(0xFF60A5FA),
            secondary = Color(0xFF818CF8),
            tertiary = Color(0xFF67E8F9),
            darkBackground = Color(0xFF0A1020),
            lightBackground = Color(0xFFEEF4FF),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_champagne_bronze",
            name = "Champagne",
            family = ThemeFamily.GOLDS,
            primary = Color(0xFFE5C185),
            secondary = Color(0xFFD4A373),
            tertiary = Color(0xFFF3E5AB),
            darkBackground = Color(0xFF14100C),
            lightBackground = Color(0xFFFBF6EE),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_electric_berry",
            name = "Electric Berry",
            family = ThemeFamily.PURPLES,
            primary = Color(0xFFE879F9),
            secondary = Color(0xFFF472B6),
            tertiary = Color(0xFFA78BFA),
            darkBackground = Color(0xFF170B19),
            lightBackground = Color(0xFFFDF0FF),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_nordic_ice",
            name = "Nordic Ice",
            family = ThemeFamily.BLUES,
            primary = Color(0xFF7DD3FC),
            secondary = Color(0xFF93C5FD),
            tertiary = Color(0xFFE0F2FE),
            darkBackground = Color(0xFF0B131C),
            lightBackground = Color(0xFFF0F9FF),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_solar_copper",
            name = "Solar Copper",
            family = ThemeFamily.WARM,
            primary = Color(0xFFFF9E7D),
            secondary = Color(0xFFFB923C),
            tertiary = Color(0xFFFBBF24),
            darkBackground = Color(0xFF170E0B),
            lightBackground = Color(0xFFFFF4EE),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_velvet_plum",
            name = "Velvet Plum",
            family = ThemeFamily.PURPLES,
            primary = Color(0xFFC084FC),
            secondary = Color(0xFFA855F7),
            tertiary = Color(0xFFFB7185),
            darkBackground = Color(0xFF130B1A),
            lightBackground = Color(0xFFF8F0FF),
            isSignature = true,
        ),
        GlassThemePreset(
            id = "sig_carbon_titanium",
            name = "Titanium Glass",
            family = ThemeFamily.MONOCHROME,
            primary = Color(0xFFCBD5E1),
            secondary = Color(0xFF64748B),
            tertiary = Color(0xFF94A3B8),
            darkBackground = Color(0xFF0C0E11),
            lightBackground = Color(0xFFF5F6F8),
            isSignature = true,
        ),
    )

    private fun generateFamilyVariations(): List<GlassThemePreset> {
        val result = mutableListOf<GlassThemePreset>()

        // 1. Blues & Cyans (32 themes)
        val blueNames = listOf(
            "Cobalt", "Glacier", "Lagoon", "Azure", "Cerulean", "Fjord", "Pacific", "Skyline",
            "Iceberg", "Marine", "Harbor", "Frostbite", "Arctic", "Breeze", "Mist", "Cyanite",
            "Aqua", "Laguna", "Wave", "Tempest", "Zephyr", "Cirrus", "Stratus", "Denim",
            "Cornflower", "Periwinkle", "Tidal", "Current", "Monsoon", "Horizon", "Deep Sea", "Starlight",
        )
        blueNames.forEachIndexed { idx, base ->
            val hue = 186f + (idx * 1.45f) // 186..231
            val sat = if (idx % 3 == 0) 0.56f else if (idx % 3 == 1) 0.68f else 0.44f
            val valLight = if (idx % 2 == 0) 0.96f else 0.90f
            result.add(
                GlassThemePreset(
                    id = "blue_${idx + 1}",
                    name = "$base Glass",
                    family = ThemeFamily.BLUES,
                    primary = hsv(hue, sat, valLight),
                    secondary = hsv(hue - 18f, (sat - 0.08f).coerceAtLeast(0.3f), 0.92f),
                    tertiary = hsv(hue + 22f, (sat - 0.12f).coerceAtLeast(0.28f), 0.94f),
                    darkBackground = hsv(hue, 0.48f, 0.08f + (idx % 3) * 0.015f),
                    lightBackground = hsv(hue, 0.06f, 0.98f),
                )
            )
        }

        // 2. Greens & Teals (28 themes)
        val greenNames = listOf(
            "Mint", "Sage", "Pine", "Clover", "Eucalyptus", "Moss", "Fern", "Willow",
            "Bamboo", "Olive", "Verdant", "Meadow", "Spearmint", "Pistachio", "Jade", "Beryl",
            "Cypress", "Juniper", "Seafoam", "Lagoon Mint", "Viridian", "Basil", "Matcha", "Limeade",
            "Botanic", "Rainforest", "Canopy", "Lichen",
        )
        greenNames.forEachIndexed { idx, base ->
            val hue = 112f + (idx * 2.55f) // 112..181
            val sat = if (idx % 3 == 0) 0.58f else if (idx % 3 == 1) 0.46f else 0.66f
            val valLight = if (idx % 2 == 0) 0.88f else 0.94f
            result.add(
                GlassThemePreset(
                    id = "green_${idx + 1}",
                    name = "$base Glass",
                    family = ThemeFamily.GREENS,
                    primary = hsv(hue, sat, valLight),
                    secondary = hsv(hue + 20f, (sat - 0.06f).coerceAtLeast(0.28f), 0.90f),
                    tertiary = hsv(hue - 16f, (sat - 0.10f).coerceAtLeast(0.25f), 0.92f),
                    darkBackground = hsv(hue, 0.45f, 0.075f + (idx % 3) * 0.015f),
                    lightBackground = hsv(hue, 0.06f, 0.98f),
                )
            )
        }

        // 3. Purples & Violets (28 themes)
        val purpleNames = listOf(
            "Iris", "Orchid", "Lilac", "Wisteria", "Amethyst", "Lavender", "Thistle", "Mauve",
            "Heather", "Plum", "Mulberry", "Grape", "Ultraviolet", "Dusk", "Twilight", "Nebula",
            "Astra", "Galaxy", "Quartz", "Hyacinth", "Fuchsia", "Magenta", "Periwinkle", "Royal",
            "Phantom", "Eclipse", "Prism", "Mystic",
        )
        purpleNames.forEachIndexed { idx, base ->
            val hue = 240f + (idx * 2.4f) // 240..305
            val sat = if (idx % 3 == 0) 0.50f else if (idx % 3 == 1) 0.62f else 0.40f
            val valLight = if (idx % 2 == 0) 0.97f else 0.92f
            result.add(
                GlassThemePreset(
                    id = "purple_${idx + 1}",
                    name = "$base Glass",
                    family = ThemeFamily.PURPLES,
                    primary = hsv(hue, sat, valLight),
                    secondary = hsv(hue + 26f, (sat - 0.06f).coerceAtLeast(0.28f), 0.95f),
                    tertiary = hsv(hue - 24f, (sat - 0.08f).coerceAtLeast(0.26f), 0.94f),
                    darkBackground = hsv(hue, 0.46f, 0.08f + (idx % 3) * 0.016f),
                    lightBackground = hsv(hue, 0.055f, 0.98f),
                )
            )
        }

        // 4. Warm Rose, Coral & Terracotta (28 themes)
        val warmNames = listOf(
            "Sakura", "Peony", "Coral", "Blush", "Flamingo", "Hibiscus", "Crimson", "Garnet",
            "Salmon", "Apricot", "Peach", "Terracotta", "Sienna", "Sunset", "Carmine", "Berry",
            "Lotus", "Tulip", "Rosewood", "Nectar", "Papaya", "Melon", "Velvet", "Ruby",
            "Rouge", "Dahlia", "Camellia", "Poppy",
        )
        warmNames.forEachIndexed { idx, base ->
            val hue = (316f + (idx * 2.3f)) % 360f // wraps 316..360..18
            val sat = if (idx % 3 == 0) 0.56f else if (idx % 3 == 1) 0.46f else 0.66f
            val valLight = if (idx % 2 == 0) 0.97f else 0.92f
            result.add(
                GlassThemePreset(
                    id = "warm_${idx + 1}",
                    name = "$base Glass",
                    family = ThemeFamily.WARM,
                    primary = hsv(hue, sat, valLight),
                    secondary = hsv((hue + 22f) % 360f, (sat - 0.08f).coerceAtLeast(0.28f), 0.96f),
                    tertiary = hsv((hue - 26f + 360f) % 360f, (sat - 0.12f).coerceAtLeast(0.26f), 0.94f),
                    darkBackground = hsv(hue, 0.46f, 0.085f + (idx % 3) * 0.015f),
                    lightBackground = hsv(hue, 0.055f, 0.985f),
                )
            )
        }

        // 5. Golds, Ambers & Bronzes (24 themes)
        val goldNames = listOf(
            "Honey", "Saffron", "Ochre", "Marigold", "Caramel", "Cinnamon", "Topaz", "Citrine",
            "Sandstone", "Dune", "Brass", "Bronze", "Amber", "Goldleaf", "Sunburst", "Butterscotch",
            "Toffee", "Turmeric", "Wheat", "Gilded", "Mirage", "Solstice", "Harvest", "Sovereign",
        )
        goldNames.forEachIndexed { idx, base ->
            val hue = 22f + (idx * 1.4f) // 22..54
            val sat = if (idx % 3 == 0) 0.64f else if (idx % 3 == 1) 0.50f else 0.72f
            val valLight = if (idx % 2 == 0) 0.97f else 0.92f
            result.add(
                GlassThemePreset(
                    id = "gold_${idx + 1}",
                    name = "$base Glass",
                    family = ThemeFamily.GOLDS,
                    primary = hsv(hue, sat, valLight),
                    secondary = hsv(hue - 14f, (sat - 0.06f).coerceAtLeast(0.32f), 0.95f),
                    tertiary = hsv(265f + (idx % 4) * 12f, 0.42f, 0.92f),
                    darkBackground = hsv(hue, 0.42f, 0.08f + (idx % 3) * 0.014f),
                    lightBackground = hsv(hue, 0.06f, 0.985f),
                )
            )
        }

        // 6. Monochrome & Smoked Liquid Glass (20 themes)
        val monoNames = listOf(
            "Pearl", "Fog", "Quartz", "Opal", "Cloud", "Pewter", "Graphite", "Obsidian",
            "Ash", "Basalt", "Chrome", "Nickel", "Platinum", "Silver", "Frost", "Vapor",
            "Haze", "Shale", "Flint", "Moonstone",
        )
        monoNames.forEachIndexed { idx, base ->
            val hue = 200f + (idx * 8f)
            val sat = 0.06f + (idx % 4) * 0.04f
            val valLight = 0.80f + (idx % 3) * 0.08f
            result.add(
                GlassThemePreset(
                    id = "mono_${idx + 1}",
                    name = "$base Glass",
                    family = ThemeFamily.MONOCHROME,
                    primary = hsv(hue, sat, valLight.coerceAtMost(0.96f)),
                    secondary = hsv((hue + 30f) % 360f, sat + 0.06f, 0.76f),
                    tertiary = hsv((hue + 190f) % 360f, sat + 0.14f, 0.86f),
                    darkBackground = hsv(hue, 0.16f, 0.065f + (idx % 3) * 0.015f),
                    lightBackground = hsv(hue, 0.025f, 0.975f),
                )
            )
        }

        return result
    }

    val allPresets: List<GlassThemePreset> by lazy {
        signaturePresets + generateFamilyVariations()
    }

    private val presetMap: Map<String, GlassThemePreset> by lazy {
        allPresets.associateBy { it.id }
    }

    fun byId(id: String?): GlassThemePreset? =
        if (id.isNullOrBlank()) null else presetMap[id]

    fun filter(family: ThemeFamily): List<GlassThemePreset> = when (family) {
        ThemeFamily.ALL -> allPresets
        ThemeFamily.SIGNATURE -> allPresets.filter { it.isSignature }
        else -> allPresets.filter { it.family == family }
    }
}
