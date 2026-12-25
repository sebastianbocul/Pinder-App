package com.pinder.app.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.core.app.ApplicationProvider
import java.io.File
import kotlin.math.abs
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** Pictures are really drawn and compressed here. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PhotoReaderTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val file = File(context.cacheDir, "photo.jpg")

    @Test
    fun bigPhoto_isMadeSmaller() {
        savePhoto(4000, 3000)
        assertEquals(1600 to 1200, read().run { width to height })
    }

    @Test
    fun smallPhoto_keepsItsSize() {
        savePhoto(300, 200)
        assertEquals(300 to 200, read().run { width to height })
    }

    @Test
    fun photoTakenSideways_isTurned() {
        savePhoto(300, 200, ExifInterface.ORIENTATION_ROTATE_90)
        val photo = read()
        assertEquals(200 to 300, photo.width to photo.height)
        // The left half was red
        assertColor(Color.RED, photo.getPixel(100, 50))
        assertColor(Color.BLUE, photo.getPixel(100, 250))
    }

    @Test
    fun mirroredPhoto_isFlippedBack() {
        savePhoto(300, 200, ExifInterface.ORIENTATION_FLIP_HORIZONTAL)
        assertColor(Color.BLUE, read().getPixel(50, 100))
    }

    @Test
    fun fileThatIsNotAPhoto_isNotRead() {
        file.writeText("not a photo")
        assertNull(readBytes())
    }

    @Test
    fun missingFile_isNotRead() {
        file.delete()
        assertNull(readBytes())
    }

    @Test
    fun hugePhoto_isReadInParts_butNotTooSmall() {
        assertArrayEquals(intArrayOf(1, 1, 2, 4), intArrayOf(AndroidPhotoReader.sampleSize(1600, 900), AndroidPhotoReader.sampleSize(3199, 100),
                AndroidPhotoReader.sampleSize(100, 4000), AndroidPhotoReader.sampleSize(12000, 9000)))
    }

    /** The left half is red, the right one is blue. */
    private fun savePhoto(width: Int, height: Int, orientation: Int? = null) {
        val photo = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        photo.eraseColor(Color.BLUE)
        Canvas(photo).drawRect(0f, 0f, width / 2f, height.toFloat(), Paint().apply { color = Color.RED })
        file.outputStream().use { photo.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        if (orientation != null) ExifInterface(file).run {
            setAttribute(ExifInterface.TAG_ORIENTATION, "$orientation")
            saveAttributes()
        }
    }

    private fun readBytes() = runBlocking { AndroidPhotoReader(context).read(Uri.fromFile(file)) }

    private fun read() = readBytes()!!.let { BitmapFactory.decodeByteArray(it, 0, it.size) }

    private fun assertColor(expected: Int, actual: Int) = assertTrue(Integer.toHexString(actual),
            listOf<(Int) -> Int>(Color::red, Color::green, Color::blue).all { abs(it(expected) - it(actual)) < 20 })
}
