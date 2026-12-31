package com.example.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class CompressedImageResult(
    val bytes: ByteArray,
    val width: Int,
    val height: Int,
    val sizeKb: Int
)

/**
 * Compresses user-selected photos client-side to max 1080px on the longest edge
 * and under ~600KB JPEG before uploading to Supabase Storage bucket `post-images`.
 */
suspend fun compressImageForUpload(
    context: Context,
    uri: Uri,
    maxDimensionPx: Int = 1080,
    maxSizeBytes: Int = 600 * 1024
): Result<CompressedImageResult> = withContext(Dispatchers.IO) {
    try {
        val resolver = context.contentResolver
        // First pass: measure bounds without allocating full bitmap memory
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        val origW = boundsOptions.outWidth
        val origH = boundsOptions.outHeight
        if (origW <= 0 || origH <= 0) {
            return@withContext Result.failure(IllegalArgumentException("ছবিটি পড়া যায়নি"))
        }

        var sampleSize = 1
        while (max(origW / sampleSize, origH / sampleSize) > maxDimensionPx * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return@withContext Result.failure(IllegalStateException("ছবিটি ডিকোড করা যায়নি"))

        val longestEdge = max(decoded.width, decoded.height)
        val scaledBitmap = if (longestEdge > maxDimensionPx) {
            val scale = maxDimensionPx.toFloat() / longestEdge.toFloat()
            val targetW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
            val targetH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        // Progressive JPEG quality reduction until under target size
        var quality = 82
        val output = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
        while (output.size() > maxSizeBytes && quality > 38) {
            output.reset()
            quality -= 10
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
        }

        val resultBytes = output.toByteArray()
        val finalW = scaledBitmap.width
        val finalH = scaledBitmap.height
        scaledBitmap.recycle()

        Result.success(
            CompressedImageResult(
                bytes = resultBytes,
                width = finalW,
                height = finalH,
                sizeKb = (resultBytes.size / 1024).coerceAtLeast(1)
            )
        )
    } catch (e: Exception) {
        Result.failure(e)
    }
}
