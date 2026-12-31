package com.example.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private const val TAG = "AppearanceConfig"
private const val PREFS_NAME = "sankalp_appearance_prefs"
private const val KEY_PALETTE = "theme_palette"
private const val KEY_DARK_MODE = "dark_mode_pref"
private const val KEY_FROSTED_GLASS = "frosted_glass_enabled"
private const val KEY_POSTER_PRESET = "poster_preset"
private const val KEY_POSTER_DIM = "poster_dim_opacity"
private const val KEY_TEXT_COLOR = "text_color_preset"
private const val KEY_PER_TAB_PASTEL = "per_tab_pastel_enabled"
private const val KEY_GLOBAL_GLASS_THEME = "global_glass_theme_id"
private const val KEY_CUSTOM_POSTER_VERSION = "custom_poster_version"
private const val CUSTOM_POSTER_FILENAME = "custom_poster.jpg"

enum class ThemePalette(val raw: String, val swatchColor: Color) {
    FOREST_GREEN("FOREST_GREEN", Color(0xFF0F6A5F)),
    SUNSET_ORANGE("SUNSET_ORANGE", Color(0xFFD95A2B)),
    OCEAN_BLUE("OCEAN_BLUE", Color(0xFF1565C0)),
    ROYAL_PURPLE("ROYAL_PURPLE", Color(0xFF6A3FB5)),
    ROSE_PINK("ROSE_PINK", Color(0xFFC2356B)),
    CLASSIC_DARK("CLASSIC_DARK", Color(0xFF334155));

    companion object {
        fun fromRaw(raw: String?): ThemePalette =
            entries.firstOrNull { it.raw == raw } ?: FOREST_GREEN
    }
}

enum class DarkModePreference(val raw: String) {
    SYSTEM("SYSTEM"),
    LIGHT("LIGHT"),
    DARK("DARK");

    companion object {
        fun fromRaw(raw: String?): DarkModePreference =
            entries.firstOrNull { it.raw == raw } ?: DARK
    }
}

enum class TextColorPreset(val raw: String, val color: Color) {
    AUTO("AUTO", Color.Unspecified),
    PURE_WHITE("PURE_WHITE", Color(0xFFFFFFFF)),
    SOFT_CREAM("SOFT_CREAM", Color(0xFFF5EFE6)),
    MINT_GLOW("MINT_GLOW", Color(0xFFB8F7DF)),
    ICE_BLUE("ICE_BLUE", Color(0xFFB8DCFF)),
    SOFT_LAVENDER("SOFT_LAVENDER", Color(0xFFDDC8FF)),
    GOLDEN_SAND("GOLDEN_SAND", Color(0xFFFFE1A8)),
    SOFT_ROSE("SOFT_ROSE", Color(0xFFFFC8DC)),
    CHARCOAL("CHARCOAL", Color(0xFF1A2024));

    companion object {
        fun fromRaw(raw: String?): TextColorPreset =
            entries.firstOrNull { it.raw == raw } ?: AUTO
    }

    fun resolve(defaultColor: Color): Color =
        if (this == AUTO) defaultColor else color

    fun resolveVariant(defaultVariant: Color): Color =
        if (this == AUTO) defaultVariant else color.copy(alpha = 0.74f)
}

enum class PosterPreset(
    val raw: String,
    val lightGradient: List<Color>,
    val darkGradient: List<Color>,
) {
    NONE(
        raw = "NONE",
        lightGradient = emptyList(),
        darkGradient = emptyList(),
    ),
    MORNING_MIST(
        raw = "MORNING_MIST",
        lightGradient = listOf(Color(0xFFCDEEE8), Color(0xFFE7F5F0), Color(0xFFF6E7D8)),
        darkGradient = listOf(Color(0xFF0C2B27), Color(0xFF12373E), Color(0xFF1B2430)),
    ),
    GOLDEN_SUNSET(
        raw = "GOLDEN_SUNSET",
        lightGradient = listOf(Color(0xFFFFD8C2), Color(0xFFFFB8A2), Color(0xFFE7C6E8)),
        darkGradient = listOf(Color(0xFF3B1B2A), Color(0xFF5A2C27), Color(0xFF231D3D)),
    ),
    OCEAN_HORIZON(
        raw = "OCEAN_HORIZON",
        lightGradient = listOf(Color(0xFFBEE3F8), Color(0xFFCFE8FF), Color(0xFFE0D7FF)),
        darkGradient = listOf(Color(0xFF0C2340), Color(0xFF10375C), Color(0xFF1B1F42)),
    ),
    AURORA_NIGHT(
        raw = "AURORA_NIGHT",
        lightGradient = listOf(Color(0xFFC8F4E2), Color(0xFFD2E2FF), Color(0xFFEAD4FF)),
        darkGradient = listOf(Color(0xFF0A2424), Color(0xFF162C46), Color(0xFF2A1940)),
    ),
    BLOSSOM_ROSE(
        raw = "BLOSSOM_ROSE",
        lightGradient = listOf(Color(0xFFFFDCE5), Color(0xFFFBE7EF), Color(0xFFEAE2FA)),
        darkGradient = listOf(Color(0xFF3A1826), Color(0xFF2F1D3A), Color(0xFF1B1729)),
    ),
    CUSTOM(
        raw = "CUSTOM",
        lightGradient = emptyList(),
        darkGradient = emptyList(),
    );

    companion object {
        fun fromRaw(raw: String?): PosterPreset =
            entries.firstOrNull { it.raw == raw } ?: NONE

        val builtInPresets: List<PosterPreset>
            get() = entries.filter { it != CUSTOM }
    }
}

data class AppearanceSettings(
    val palette: ThemePalette = ThemePalette.FOREST_GREEN,
    val darkMode: DarkModePreference = DarkModePreference.DARK,
    val textColor: TextColorPreset = TextColorPreset.AUTO,
    val perTabPastelEnabled: Boolean = true,
    val frostedGlassEnabled: Boolean = true,
    val posterPreset: PosterPreset = PosterPreset.NONE,
    val posterDimOpacity: Float = 0.25f,
    val customPosterVersion: Long = 0L,
    val globalGlassThemeId: String? = null,
) {
    val hasActivePoster: Boolean
        get() = posterPreset != PosterPreset.NONE
}

enum class TabThemePreset(
    val raw: String,
    val isDark: Boolean,
    val previewBg: Color,
    val previewAccent: Color,
) {
    DEFAULT("DEFAULT", false, Color.Unspecified, Color.Unspecified),
    // Soft Light Pastels
    PASTEL_SKY("PASTEL_SKY", false, Color(0xFFE3F2FD), Color(0xFF1565C0)),
    PASTEL_MINT("PASTEL_MINT", false, Color(0xFFE8F5E9), Color(0xFF2E7D32)),
    PASTEL_PEACH("PASTEL_PEACH", false, Color(0xFFFFF3E0), Color(0xFFD84315)),
    PASTEL_LAVENDER("PASTEL_LAVENDER", false, Color(0xFFF3E5F5), Color(0xFF7B1FA2)),
    PASTEL_ROSE("PASTEL_ROSE", false, Color(0xFFFCE4EC), Color(0xFFC2185B)),
    PASTEL_CREAM("PASTEL_CREAM", false, Color(0xFFFFFDE7), Color(0xFF9E6B00)),
    PASTEL_AQUA("PASTEL_AQUA", false, Color(0xFFE0F7FA), Color(0xFF00838F)),
    // Rich Dark Themes
    DARK_EMERALD("DARK_EMERALD", true, Color(0xFF0E1715), Color(0xFF4DD0B8)),
    DARK_MIDNIGHT("DARK_MIDNIGHT", true, Color(0xFF0F172A), Color(0xFF60A5FA)),
    DARK_PLUM("DARK_PLUM", true, Color(0xFF17111E), Color(0xFFCE93D8)),
    DARK_SUNSET("DARK_SUNSET", true, Color(0xFF1B1210), Color(0xFFFFAB91)),
    DARK_SLATE("DARK_SLATE", true, Color(0xFF121619), Color(0xFF94A3B8));

    companion object {
        fun fromRaw(raw: String?): TabThemePreset =
            entries.firstOrNull { it.raw == raw } ?: DEFAULT

        val lightPastels: List<TabThemePreset>
            get() = entries.filter { it != DEFAULT && !it.isDark }

        val darkThemes: List<TabThemePreset>
            get() = entries.filter { it.isDark }
    }
}

data class TabThemeOverride(
    val themePreset: TabThemePreset = TabThemePreset.DEFAULT,
    val textColor: TextColorPreset = TextColorPreset.AUTO,
) {
    val isCustomized: Boolean
        get() = themePreset != TabThemePreset.DEFAULT || textColor != TextColorPreset.AUTO
}

data class ScopeThemeConfig(
    val scopeThemes: Map<String, String> = emptyMap(),
    val applyToSubTabs: Map<String, Boolean> = mapOf(
        ThemeScopeKey.TAB_TASKS.raw to true,
        ThemeScopeKey.TAB_PROGRESS.raw to true,
        ThemeScopeKey.TAB_CIRCLE.raw to true,
    ),
) {
    fun shouldApplyToSubTabs(mainTab: ThemeScopeKey): Boolean =
        applyToSubTabs[mainTab.raw] ?: true

    fun resolveGlassThemeId(
        activeScope: ThemeScopeKey,
        globalGlassThemeId: String?,
    ): String? {
        scopeThemes[activeScope.raw]?.takeIf { it.isNotBlank() }?.let { return it }
        val parent = activeScope.parentMainTab
        if (parent != null && shouldApplyToSubTabs(parent)) {
            scopeThemes[parent.raw]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return globalGlassThemeId?.takeIf { it.isNotBlank() }
    }

    fun hasOverride(scope: ThemeScopeKey): Boolean =
        !scopeThemes[scope.raw].isNullOrBlank()

    fun withScopeTheme(scope: ThemeScopeKey, presetId: String?): ScopeThemeConfig {
        val next = scopeThemes.toMutableMap()
        if (presetId.isNullOrBlank()) {
            next.remove(scope.raw)
        } else {
            next[scope.raw] = presetId
        }
        return copy(scopeThemes = next)
    }

    fun withApplyToSubTabs(mainTab: ThemeScopeKey, enabled: Boolean): ScopeThemeConfig {
        val nextFlags = applyToSubTabs.toMutableMap()
        nextFlags[mainTab.raw] = enabled
        val nextThemes = scopeThemes.toMutableMap()
        if (enabled) {
            // Optionally clear individual sub-tab overrides when user switches apply-to-sub-tabs back on?
            // Keep explicit sub-tab overrides intact only if desired; clearing makes the toggle feel immediate.
            mainTab.subTabs().forEach { sub -> nextThemes.remove(sub.raw) }
        }
        return copy(scopeThemes = nextThemes, applyToSubTabs = nextFlags)
    }

    fun toJson(): String {
        return try {
            val root = org.json.JSONObject()
            val themesObj = org.json.JSONObject()
            scopeThemes.forEach { (k, v) ->
                if (ThemeScopeKey.fromRaw(k) != null && v.isNotBlank() && v.length <= 48) {
                    themesObj.put(k, v)
                }
            }
            val flagsObj = org.json.JSONObject()
            ThemeScopeKey.mainTabs.forEach { tab ->
                flagsObj.put(tab.raw, shouldApplyToSubTabs(tab))
            }
            root.put("t", themesObj)
            root.put("s", flagsObj)
            root.toString().take(3950)
        } catch (_: Throwable) {
            ""
        }
    }

    companion object {
        fun fromJson(raw: String?): ScopeThemeConfig {
            if (raw.isNullOrBlank()) return ScopeThemeConfig()
            return try {
                val root = org.json.JSONObject(raw)
                val themes = mutableMapOf<String, String>()
                val themesObj = root.optJSONObject("t")
                if (themesObj != null) {
                    val keys = themesObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val value = themesObj.optString(key, "").trim()
                        if (ThemeScopeKey.fromRaw(key) != null && value.isNotEmpty() && GlassThemeLibrary.byId(value) != null) {
                            themes[key] = value
                        }
                    }
                }
                val flags = mutableMapOf(
                    ThemeScopeKey.TAB_TASKS.raw to true,
                    ThemeScopeKey.TAB_PROGRESS.raw to true,
                    ThemeScopeKey.TAB_CIRCLE.raw to true,
                )
                val flagsObj = root.optJSONObject("s")
                if (flagsObj != null) {
                    ThemeScopeKey.mainTabs.forEach { tab ->
                        if (flagsObj.has(tab.raw)) {
                            flags[tab.raw] = flagsObj.optBoolean(tab.raw, true)
                        }
                    }
                }
                ScopeThemeConfig(scopeThemes = themes, applyToSubTabs = flags)
            } catch (_: Throwable) {
                ScopeThemeConfig()
            }
        }
    }
}

object TabThemePreferences {
    private const val TAB_PREFS_NAME = "sankalp_tab_themes_prefs"
    private const val KEY_SCOPE_CONFIG_JSON = "scope_theme_config_json"

    fun loadAll(context: Context): Map<String, TabThemeOverride> {
        return try {
            val prefs = context.getSharedPreferences(TAB_PREFS_NAME, Context.MODE_PRIVATE)
            val result = mutableMapOf<String, TabThemeOverride>()
            TabAccentKind.entries.forEach { kind ->
                val rawTheme = prefs.getString("tab_${kind.name}_theme", TabThemePreset.DEFAULT.raw)
                val rawText = prefs.getString("tab_${kind.name}_text", TextColorPreset.AUTO.raw)
                result[kind.name] = TabThemeOverride(
                    themePreset = TabThemePreset.fromRaw(rawTheme),
                    textColor = TextColorPreset.fromRaw(rawText),
                )
            }
            result
        } catch (t: Throwable) {
            Log.w(TAG, "Failed loading per-tab theme prefs", t)
            emptyMap()
        }
    }

    fun save(context: Context, kind: TabAccentKind, override: TabThemeOverride) {
        try {
            context.getSharedPreferences(TAB_PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("tab_${kind.name}_theme", override.themePreset.raw)
                .putString("tab_${kind.name}_text", override.textColor.raw)
                .apply()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed saving per-tab theme pref for ${kind.name}", t)
        }
    }

    fun reset(context: Context, kind: TabAccentKind) {
        try {
            context.getSharedPreferences(TAB_PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove("tab_${kind.name}_theme")
                .remove("tab_${kind.name}_text")
                .apply()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed resetting per-tab theme pref for ${kind.name}", t)
        }
    }

    fun loadScopeConfig(context: Context): ScopeThemeConfig {
        return try {
            val raw = context.getSharedPreferences(TAB_PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_SCOPE_CONFIG_JSON, null)
            ScopeThemeConfig.fromJson(raw)
        } catch (t: Throwable) {
            Log.w(TAG, "Failed loading scope theme config", t)
            ScopeThemeConfig()
        }
    }

    fun saveScopeConfig(context: Context, config: ScopeThemeConfig) {
        try {
            context.getSharedPreferences(TAB_PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SCOPE_CONFIG_JSON, config.toJson())
                .apply()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed saving scope theme config", t)
        }
    }

    fun resetAll(context: Context) {
        try {
            context.getSharedPreferences(TAB_PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed resetting all tab theme prefs", t)
        }
    }
}

object AppearancePreferences {
    fun load(context: Context): AppearanceSettings {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val poster = PosterPreset.fromRaw(prefs.getString(KEY_POSTER_PRESET, PosterPreset.NONE.raw))
            val resolvedPoster = if (poster == PosterPreset.CUSTOM && !customPosterFile(context).exists()) {
                PosterPreset.NONE
            } else {
                poster
            }
            AppearanceSettings(
                palette = ThemePalette.fromRaw(prefs.getString(KEY_PALETTE, ThemePalette.FOREST_GREEN.raw)),
                darkMode = DarkModePreference.fromRaw(prefs.getString(KEY_DARK_MODE, DarkModePreference.DARK.raw)),
                textColor = TextColorPreset.fromRaw(prefs.getString(KEY_TEXT_COLOR, TextColorPreset.AUTO.raw)),
                perTabPastelEnabled = prefs.getBoolean(KEY_PER_TAB_PASTEL, true),
                frostedGlassEnabled = prefs.getBoolean(KEY_FROSTED_GLASS, true),
                posterPreset = resolvedPoster,
                posterDimOpacity = prefs.getFloat(KEY_POSTER_DIM, 0.25f).coerceIn(0f, 0.75f),
                customPosterVersion = prefs.getLong(KEY_CUSTOM_POSTER_VERSION, 0L),
                globalGlassThemeId = prefs.getString(KEY_GLOBAL_GLASS_THEME, null)?.takeIf { it.isNotBlank() },
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Failed loading appearance prefs", t)
            AppearanceSettings()
        }
    }

    fun save(context: Context, settings: AppearanceSettings) {
        try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_PALETTE, settings.palette.raw)
                .putString(KEY_DARK_MODE, settings.darkMode.raw)
                .putString(KEY_TEXT_COLOR, settings.textColor.raw)
                .putBoolean(KEY_PER_TAB_PASTEL, settings.perTabPastelEnabled)
                .putBoolean(KEY_FROSTED_GLASS, settings.frostedGlassEnabled)
                .putString(KEY_POSTER_PRESET, settings.posterPreset.raw)
                .putFloat(KEY_POSTER_DIM, settings.posterDimOpacity.coerceIn(0f, 0.75f))
                .putLong(KEY_CUSTOM_POSTER_VERSION, settings.customPosterVersion)
                .putString(KEY_GLOBAL_GLASS_THEME, settings.globalGlassThemeId)
                .apply()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed saving appearance prefs", t)
        }
    }

    fun customPosterFile(context: Context): File =
        File(context.applicationContext.filesDir, CUSTOM_POSTER_FILENAME)

    /**
     * Compresses a gallery-picked poster image locally on-device (max 1080px longest edge)
     * so it never bloats Firestore or requires Firebase Storage.
     */
    suspend fun saveCustomPoster(context: Context, uri: Uri): Result<Long> =
        withContext(Dispatchers.IO) {
            try {
                val appCtx = context.applicationContext
                val decoded = decodePosterBitmap(appCtx, uri)
                    ?: return@withContext Result.failure(IllegalStateException("Could not read selected image."))

                val dest = customPosterFile(appCtx)
                FileOutputStream(dest).use { out ->
                    decoded.compress(Bitmap.CompressFormat.JPEG, 82, out)
                }
                decoded.recycle()
                Result.success(System.currentTimeMillis())
            } catch (t: Throwable) {
                Log.e(TAG, "Failed compressing custom poster", t)
                Result.failure(t)
            }
        }

    fun loadCustomPosterBitmap(context: Context): ImageBitmap? {
        return try {
            val file = customPosterFile(context)
            if (!file.exists()) return null
            val bmp = BitmapFactory.decodeFile(file.absolutePath) ?: return null
            bmp.asImageBitmap()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed decoding custom poster", t)
            null
        }
    }

    fun clearCustomPoster(context: Context) {
        try {
            val file = customPosterFile(context)
            if (file.exists()) file.delete()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed deleting custom poster", t)
        }
    }

    private fun decodePosterBitmap(context: Context, uri: Uri): Bitmap? {
        val maxDim = 1080
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val longest = maxOf(info.size.width, info.size.height)
                if (longest > maxDim) {
                    val scale = maxDim.toFloat() / longest.toFloat()
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt().coerceAtLeast(1),
                        (info.size.height * scale).toInt().coerceAtLeast(1),
                    )
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = false
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }
    }
}
