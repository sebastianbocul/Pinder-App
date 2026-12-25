package com.pinder.app.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Prepares pictures from the phone for sending. */
fun interface PhotoReader {
    /** Returns a JPEG file, or null when the picture cannot be read. */
    suspend fun read(picture: Uri): ByteArray?
}

/** Makes big pictures smaller, because a photo of a camera has several megabytes, and turns them the right way up. */
class AndroidPhotoReader(private val context: Context) : PhotoReader {
    override suspend fun read(picture: Uri): ByteArray? = withContext(Dispatchers.IO) {
        try {
            decode(picture)?.let { bitmap ->
                ByteArrayOutputStream().also { correct(bitmap, picture).compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }.toByteArray()
            }
        } catch (e: IOException) {
            Log.w(TAG, "read: ", e)
            null
        } catch (e: SecurityException) {
            // The app that shared the picture has already taken the permission back
            Log.w(TAG, "read: ", e)
            null
        }
    }

    /** Checks the size first, so that the whole picture never has to fit in the memory. */
    private fun decode(picture: Uri): Bitmap? {
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open(picture) { BitmapFactory.decodeStream(it, null, size) }
        if (size.outWidth <= 0 || size.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(size.outWidth, size.outHeight) }
        return open(picture) { BitmapFactory.decodeStream(it, null, options) }
    }

    private fun correct(bitmap: Bitmap, picture: Uri): Bitmap {
        val exif = open(picture) { ExifInterface(it) }
        val scale = minOf(1f, LONGEST_SIDE.toFloat() / max(bitmap.width, bitmap.height))
        val change = Matrix().apply {
            postScale(if (exif?.isFlipped == true) -scale else scale, scale)
            postRotate(exif?.rotationDegrees?.toFloat() ?: 0f)
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, change, true)
    }

    private fun <T> open(picture: Uri, read: (InputStream) -> T): T? =
            context.contentResolver.openInputStream(picture)?.use(read)

    companion object {
        private const val TAG = "PhotoReader"
        private const val JPEG_QUALITY = 85

        /** In pixels. Enough for the full width of a phone. */
        const val LONGEST_SIDE = 1600

        /** How many times smaller the picture is read. The result is never smaller than [LONGEST_SIDE]. */
        internal fun sampleSize(width: Int, height: Int): Int {
            var size = 1
            while (max(width, height) / (size * 2) >= LONGEST_SIDE) size *= 2
            return size
        }
    }
}
