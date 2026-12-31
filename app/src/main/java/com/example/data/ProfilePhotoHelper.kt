package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.min

private const val TAG = "ProfilePhotoHelper"
private const val TARGET_SIZE_PX = 180
private const val MAX_BASE64_CHARS = 96_000
private const val MAX_RAW_BYTES = 70_000

/**
 * Compresses a gallery-picked image into a small square JPEG Base64 string safe to store
 * inside Firestore (avoids Firebase Storage requirement on the free Spark plan).
 * Uses zero-permission Android Photo Picker URIs only.
 */
object ProfilePhotoHelper {
    suspend fun encodeUriToBase64(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val decoded = decodeScaledBitmap(context, uri)
                    ?: return@withContext Result.failure(IllegalStateException("Could not read selected image."))

                val square = centerCropSquare(decoded, TARGET_SIZE_PX)
                if (square !== decoded) decoded.recycle()

                var quality = 78
                var bytes: ByteArray
                do {
                    val out = ByteArrayOutputStream()
                    square.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    bytes = out.toByteArray()
                    quality -= 14
                } while (bytes.size > MAX_RAW_BYTES && quality >= 22)

                square.recycle()

                val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                if (base64.length > MAX_BASE64_CHARS) {
                    return@withContext Result.failure(IllegalStateException("Image is too large. Please pick a smaller photo."))
                }
                Result.success(base64)
            } catch (t: Throwable) {
                Log.e(TAG, "Failed compressing profile photo", t)
                Result.failure(t)
            }
        }

    /**
     * Compresses a gallery-picked photo into a lightweight JPEG Base64 string safe for
     * 24-hour Firestore story docs (max 640px edge, ~180KB raw bytes cap).
     */
    suspend fun encodeStoryImageToBase64(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val decoded = decodeStoryBitmap(context, uri)
                    ?: return@withContext Result.failure(IllegalStateException("Could not read selected image."))

                var quality = 72
                var bytes: ByteArray
                do {
                    val out = ByteArrayOutputStream()
                    decoded.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    bytes = out.toByteArray()
                    quality -= 12
                } while (bytes.size > 175_000 && quality >= 24)

                decoded.recycle()

                val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                if (base64.length > 250_000) {
                    return@withContext Result.failure(IllegalStateException("Image is too large. Please pick another photo."))
                }
                Result.success(base64)
            } catch (t: Throwable) {
                Log.e(TAG, "Failed compressing story image", t)
                Result.failure(t)
            }
        }

    private fun decodeStoryBitmap(context: Context, uri: Uri): Bitmap? {
        val maxEdge = 640
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val longest = maxOf(info.size.width, info.size.height)
                if (longest > maxEdge) {
                    val scale = maxEdge.toFloat() / longest.toFloat()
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
            while (bounds.outWidth / sampleSize > maxEdge || bounds.outHeight / sampleSize > maxEdge) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }
    }

    fun decodeBase64ToImageBitmap(base64: String?): ImageBitmap? {
        if (base64.isNullOrBlank() || BuiltInAvatars.isBuiltInAvatar(base64)) return null
        return try {
            val cleaned = base64.substringAfter("base64,", base64)
            val bytes = Base64.decode(cleaned, Base64.DEFAULT)
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            bmp.asImageBitmap()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed decoding Base64 avatar: ${t.message}")
            null
        }
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxDim = maxOf(info.size.width, info.size.height)
                if (maxDim > 360) {
                    val scale = 360f / maxDim.toFloat()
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
            while (bounds.outWidth / sampleSize > 512 || bounds.outHeight / sampleSize > 512) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }
    }

    private fun centerCropSquare(source: Bitmap, targetPx: Int): Bitmap {
        val side = min(source.width, source.height).coerceAtLeast(1)
        val x = (source.width - side) / 2
        val y = (source.height - side) / 2
        val cropped = Bitmap.createBitmap(source, x, y, side, side)
        val scaled = if (side == targetPx) cropped else Bitmap.createScaledBitmap(cropped, targetPx, targetPx, true)
        if (scaled !== cropped) cropped.recycle()
        return scaled
    }
}
