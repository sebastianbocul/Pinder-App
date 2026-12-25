package com.pinder.app.profile

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.UploadTask
import com.pinder.app.FakeFirebase
import java.io.ByteArrayInputStream
import java.io.FileNotFoundException
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyBoolean
import org.mockito.ArgumentMatchers.anyFloat
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyString
import org.mockito.MockedStatic
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockConstruction
import org.mockito.Mockito.mockStatic
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

class FirebaseProfileRepositoryTest {
    private val firebase = FakeFirebase("me")
    private val resolver = mock(ContentResolver::class.java)
    private val context = mock(Context::class.java)
    private val picture = mock(Uri::class.java)
    private val deletedFiles = mutableListOf<String>()
    private val storage = mock(FirebaseStorage::class.java)
    private lateinit var media: MockedStatic<MediaStore.Images.Media>
    private var uploadError: Exception? = null
    private var addressError: Exception? = null
    private var deletionError: Exception? = null

    @BeforeEach
    fun setup() {
        firebase.set("Users/me/name", "Ania")
        firebase.set("Users/me/description", "Bio")
        firebase.set("Users/me/images", listOf(image("a"), image("b")))
        whenever(storage.reference).thenAnswer { file("") }
        media = mockStatic(MediaStore.Images.Media::class.java)
        media.`when`<Any> { MediaStore.Images.Media.getBitmap(any(), any()) }.thenReturn(mock(Bitmap::class.java))
        whenever(context.contentResolver).thenReturn(resolver)
        whenever(resolver.openInputStream(picture)).thenAnswer { ByteArrayInputStream(ByteArray(100)) }
    }

    @AfterEach
    fun tearDown() {
        media.close()
        firebase.close()
    }

    @Test
    fun savedProfile_isLoaded() {
        val profile = load()

        assertEquals("Ania", profile.name.value!!.data)
        assertEquals("Bio", profile.description.value!!.data)
        assertEquals(listOf("uri-a", "uri-b"), profile.images.value!!.data)
        assertEquals(false, profile.showProgressBar.value)
    }

    @Test
    fun firstImage_isTheProfilePicture() {
        load()
        assertEquals("uri-a", firebase.get("Users/me/profileImageUrl"))
        firebase.set("Users/me/images", null)
        load()
        assertEquals("default", firebase.get("Users/me/profileImageUrl"))
    }

    @Test
    fun gapsBetweenImages_areRemoved() {
        firebase.set("Users/me/images", null)
        firebase.set("Users/me/images/1", image("a"))
        firebase.set("Users/me/images/4", image("b"))
        load()
        assertEquals(listOf(image("a"), image("b")), firebase.get("Users/me/images"))
    }

    @Test
    fun gapAfterTheFirstImage_losesNoImages() {
        firebase.set("Users/me/images/1", null)
        firebase.set("Users/me/images/2", image("b"))
        load()
        assertEquals(listOf(image("a"), image("b")), firebase.get("Users/me/images"))
    }

    @Test
    fun editedProfile_isSaved() {
        val profile = load()
        profile.saveUserInformation("Anna", "")

        assertEquals("Anna", firebase.get("Users/me/name"))
        assertEquals("", firebase.get("Users/me/description"))
        assertEquals("Anna", profile.name.value!!.data)
    }

    @Test
    fun chosenImage_becomesTheProfilePicture() {
        val profile = load()
        profile.setImagePosition(1)
        profile.setDefault()

        assertEquals(listOf(image("b"), image("a")), firebase.get("Users/me/images"))
        assertEquals("uri-b", firebase.get("Users/me/profileImageUrl"))
        assertEquals(listOf("uri-b", "uri-a"), profile.images.value!!.data)
        assertEquals(ProfileMessage.PROFILE_PICTURE_CHANGED, message(profile))
    }

    @Test
    fun deletedImage_isRemovedWithItsFile() {
        val profile = load()
        profile.setImagePosition(1)
        profile.deleteImage()

        assertEquals(listOf("images/me/b"), deletedFiles)
        assertEquals(listOf(image("a")), firebase.get("Users/me/images"))
        assertEquals(listOf("uri-a"), profile.images.value!!.data)
        assertEquals(ProfileMessage.IMAGE_DELETED, message(profile))
    }

    @Test
    fun deletedProfilePicture_isReplacedWithTheNextImage() {
        val profile = load()
        profile.deleteImage()

        assertEquals(listOf(image("b")), firebase.get("Users/me/images"))
        assertEquals("uri-b", firebase.get("Users/me/profileImageUrl"))
    }

    @Test
    fun withoutImages_thereIsNothingToDelete() {
        firebase.set("Users/me/images", null)
        val profile = load()
        profile.deleteImage()

        assertEquals(emptyList<Any>(), deletedFiles)
        assertNull(profile.message.value)
    }

    @Test
    fun addedImage_isTheLastOne() {
        val profile = load()
        profile.addImage(picture)

        assertEquals(listOf(image("a"), image("b"), image("pushed1")), firebase.get("Users/me/images"))
        assertEquals(listOf("uri-a", "uri-b", "uri-pushed1"), profile.images.value!!.data)
        assertEquals(ProfileMessage.IMAGE_ADDED, message(profile))
        assertEquals(false, profile.showProgressBar.value)
    }

    @Test
    fun imageThatCannotBeRead_isNotAdded() {
        media.`when`<Any> { MediaStore.Images.Media.getBitmap(any(), any()) }.thenThrow(FileNotFoundException())
        checkImageIsNotAdded()
    }

    @Test
    fun imageThatCannotBeUploaded_isNotAdded() {
        uploadError = Exception("offline")
        checkImageIsNotAdded()
    }

    @Test
    fun addressThatCannotBeRead_meansNoImage() {
        addressError = Exception("offline")
        checkImageIsNotAdded()
    }

    @Test
    fun fileThatCannotBeDeleted_isReported() {
        deletionError = Exception("offline")
        val profile = load()
        profile.deleteImage()
        assertEquals(ProfileMessage.IMAGE_NOT_DELETED, message(profile))
    }

    @ParameterizedTest
    @CsvSource("6, 90", "3, 180", "8, 270")
    fun photoTakenSideways_isRotated(orientation: Int, angle: Float) {
        val angles = mutableListOf<Float>()
        val profile = load()
        val exif = mockConstruction(ExifInterface::class.java) { mock, _ ->
            whenever(mock.getAttributeInt(any(), anyInt())).thenReturn(orientation)
        }
        val matrix = mockConstruction(Matrix::class.java) { mock, _ ->
            whenever(mock.postRotate(anyFloat())).thenAnswer { angles.add(it.getArgument(0)) }
        }
        val bitmap = mockStatic(Bitmap::class.java)
        try {
            val rotated = mock(Bitmap::class.java)
            bitmap.`when`<Any> {
                Bitmap.createBitmap(any(Bitmap::class.java), anyInt(), anyInt(), anyInt(), anyInt(), any(Matrix::class.java), anyBoolean())
            }.thenReturn(rotated)
            profile.addImage(picture)
            verify(rotated).compress(any(), anyInt(), any())
        } finally {
            listOf(exif, matrix, bitmap).forEach { it.close() }
        }
        assertEquals(listOf(angle), angles)
        assertEquals(ProfileMessage.IMAGE_ADDED, message(profile))
    }

    private fun checkImageIsNotAdded() {
        val profile = load()
        profile.addImage(picture)

        assertEquals(ProfileMessage.IMAGE_NOT_ADDED, message(profile))
        assertEquals(false, profile.showProgressBar.value)
        assertEquals(listOf(image("a"), image("b")), firebase.get("Users/me/images"))
    }

    private fun load(): FirebaseProfileRepository {
        val profile = FirebaseProfileRepository(context, firebase.auth, firebase.database, storage)
        profile.loadImages()
        return profile
    }

    private fun message(profile: FirebaseProfileRepository): ProfileMessage? {
        return profile.message.value!!.getContentIfNotHandled()
    }

    private fun file(path: String): StorageReference {
        val file = mock(StorageReference::class.java)
        whenever(file.child(anyString())).thenAnswer { file(if (path.isEmpty()) it.getArgument(0) else path + "/" + it.getArgument(0)) }
        whenever(file.delete()).thenAnswer {
            deletedFiles.add(path)
            deletionError?.let { FakeFirebase.failed<Any>(it) } ?: FakeFirebase.done<Any>(null)
        }
        whenever(file.putBytes(any())).thenAnswer {
            FakeFirebase.finish(mock(UploadTask::class.java), mock(UploadTask.TaskSnapshot::class.java), uploadError)
        }
        whenever(file.downloadUrl).thenAnswer {
            val uri = mock(Uri::class.java)
            whenever(uri.toString()).thenReturn("uri-" + path.substring(path.lastIndexOf('/') + 1))
            addressError?.let { FakeFirebase.failed<Any>(it) } ?: FakeFirebase.done(uri)
        }
        return file
    }

    private fun image(name: String): Map<String, Any?> {
        val image = mutableMapOf<String, Any?>()
        image["name"] = name
        image["uri"] = "uri-$name"
        return image
    }
}
