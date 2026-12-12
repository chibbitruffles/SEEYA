package com.seeya.visualcompanion.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class PreparedPhoto(
    val savedPath: String,
    val base64Jpeg: String,
)

/**
 * Fixes EXIF rotation, downscales to <= 1280px longest edge, compresses to JPEG ~82%,
 * saves a local copy inside app internal storage (so History survives restarts),
 * and encodes Base64 for Gemini Vision.
 */
object ImageProcessor {
    private const val MAX_DIMENSION = 1280
    private const val JPEG_QUALITY = 82
    private const val AVATAR_MAX_DIMENSION = 512
    private const val AVATAR_JPEG_QUALITY = 88

    suspend fun processUri(context: Context, uri: Uri): PreparedPhoto = withContext(Dispatchers.IO) {
        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight)
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: throw IllegalStateException("Could not decode the selected image.")

        encodeAndPersist(context, decoded, orientation)
    }

    suspend fun processFile(context: Context, rawFile: File): PreparedPhoto = withContext(Dispatchers.IO) {
        val orientation = ExifInterface(rawFile.absolutePath).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL,
        )

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(rawFile.absolutePath, bounds)

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight)
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeFile(rawFile.absolutePath, decodeOpts)
            ?: throw IllegalStateException("Could not decode the captured camera photo.")

        encodeAndPersist(context, decoded, orientation)
    }

    suspend fun loadBase64FromSavedPath(path: String): String = withContext(Dispatchers.IO) {
        val file = File(path)
        if (!file.exists()) {
            throw IllegalStateException("Saved photo file is no longer available on device.")
        }
        Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
    }

    /**
     * Copies a gallery photo into app-internal storage as the profile avatar:
     * fixes EXIF rotation, downscales to <= 512px, compresses to JPEG, and returns
     * the absolute path so it survives app restarts.
     */
    suspend fun saveProfileAvatar(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }

        var sampleSize = 1
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        while (longest / sampleSize > AVATAR_MAX_DIMENSION * 2) sampleSize *= 2

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: throw IllegalStateException("Could not decode the selected photo.")

        val rotated = applyExifRotation(decoded, orientation)
        val maxSide = maxOf(rotated.width, rotated.height)
        val scaled = if (maxSide > AVATAR_MAX_DIMENSION) {
            val ratio = AVATAR_MAX_DIMENSION.toFloat() / maxSide.toFloat()
            Bitmap.createScaledBitmap(
                rotated,
                (rotated.width * ratio).toInt().coerceAtLeast(1),
                (rotated.height * ratio).toInt().coerceAtLeast(1),
                true,
            )
        } else {
            rotated
        }

        val bytes = ByteArrayOutputStream().use { baos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, AVATAR_JPEG_QUALITY, baos)
            baos.toByteArray()
        }

        if (scaled !== rotated) scaled.recycle()
        if (rotated !== decoded) rotated.recycle()
        decoded.recycle()

        val avatarDir = File(context.filesDir, "seeya_profile").apply { mkdirs() }
        val outFile = File(avatarDir, "avatar.jpg")
        FileOutputStream(outFile).use { it.write(bytes) }
        outFile.absolutePath
    }

    private fun encodeAndPersist(
        context: Context,
        source: Bitmap,
        exifOrientation: Int,
    ): PreparedPhoto {
        val rotated = applyExifRotation(source, exifOrientation)
        val scaled = scaleDownIfNeeded(rotated)

        val bytes = ByteArrayOutputStream().use { baos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, baos)
            baos.toByteArray()
        }

        if (scaled !== rotated) scaled.recycle()
        if (rotated !== source) rotated.recycle()
        source.recycle()

        val scansDir = File(context.filesDir, "seeya_scans").apply { mkdirs() }
        val outFile = File(scansDir, "scan_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { it.write(bytes) }

        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        return PreparedPhoto(savedPath = outFile.absolutePath, base64Jpeg = b64)
    }

    private fun calculateInSampleSize(width: Int, height: Int): Int {
        var inSampleSize = 1
        val longest = maxOf(width, height)
        if (longest > MAX_DIMENSION) {
            while ((longest / inSampleSize) > MAX_DIMENSION * 2) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap): Bitmap {
        val maxSide = maxOf(bitmap.width, bitmap.height)
        if (maxSide <= MAX_DIMENSION) return bitmap
        val ratio = MAX_DIMENSION.toFloat() / maxSide.toFloat()
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun applyExifRotation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
