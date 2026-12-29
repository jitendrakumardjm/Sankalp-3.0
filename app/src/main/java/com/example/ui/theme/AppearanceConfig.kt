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
            entries.firstOrNull { it.raw == raw } ?: SYSTEM
    }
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
    val darkMode: DarkModePreference = DarkModePreference.SYSTEM,
    val frostedGlassEnabled: Boolean = true,
    val posterPreset: PosterPreset = PosterPreset.NONE,
    val posterDimOpacity: Float = 0.25f,
    val customPosterVersion: Long = 0L,
) {
    val hasActivePoster: Boolean
        get() = posterPreset != PosterPreset.NONE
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
                darkMode = DarkModePreference.fromRaw(prefs.getString(KEY_DARK_MODE, DarkModePreference.SYSTEM.raw)),
                frostedGlassEnabled = prefs.getBoolean(KEY_FROSTED_GLASS, true),
                posterPreset = resolvedPoster,
                posterDimOpacity = prefs.getFloat(KEY_POSTER_DIM, 0.25f).coerceIn(0f, 0.75f),
                customPosterVersion = prefs.getLong(KEY_CUSTOM_POSTER_VERSION, 0L),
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
                .putBoolean(KEY_FROSTED_GLASS, settings.frostedGlassEnabled)
                .putString(KEY_POSTER_PRESET, settings.posterPreset.raw)
                .putFloat(KEY_POSTER_DIM, settings.posterDimOpacity.coerceIn(0f, 0.75f))
                .putLong(KEY_CUSTOM_POSTER_VERSION, settings.customPosterVersion)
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
