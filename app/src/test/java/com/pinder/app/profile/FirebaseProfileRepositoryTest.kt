package com.pinder.app.profile

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.UploadTask
import com.pinder.app.FakeFirebase
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

class FirebaseProfileRepositoryTest {
    private val firebase = FakeFirebase("me")
    private val picture = mock(Uri::class.java)
    private val deletedFiles = mutableListOf<String>()
    private val storage = mock(FirebaseStorage::class.java)
    private var jpeg: ByteArray? = ByteArray(100)
    private var uploadError: Exception? = null
    private var addressError: Exception? = null
    private var deletionError: Exception? = null

    @BeforeEach
    fun setup() {
        firebase.set("Users/me/name", "Ania")
        firebase.set("Users/me/description", "Bio")
        firebase.set("Users/me/images", listOf(image("a"), image("b")))
        whenever(storage.reference).thenAnswer { file("") }
    }

    @AfterEach
    fun tearDown() {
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
        profile.moveImage(1, 0)

        assertEquals(listOf(image("b"), image("a")), firebase.get("Users/me/images"))
        assertEquals("uri-b", firebase.get("Users/me/profileImageUrl"))
        assertEquals(listOf("uri-b", "uri-a"), profile.images.value!!.data)
        assertEquals(ProfileMessage.PROFILE_PICTURE_CHANGED, message(profile))
    }

    @Test
    fun movedImage_shiftsTheOthers_andTheRightFileIsDeletedLater() {
        firebase.set("Users/me/images", listOf(image("a"), image("b"), image("c"), image("d")))
        val profile = load()
        profile.moveImage(1, 3)
        assertEquals(listOf(image("a"), image("c"), image("d"), image("b")), firebase.get("Users/me/images"))
        assertEquals(listOf("uri-a", "uri-c", "uri-d", "uri-b"), profile.images.value!!.data)
        // The main one is the same
        assertNull(profile.message.value)

        profile.moveImage(0, 2)
        assertEquals("uri-c", firebase.get("Users/me/profileImageUrl"))
        assertEquals(ProfileMessage.PROFILE_PICTURE_CHANGED, message(profile))
        profile.setImagePosition(2)
        profile.deleteImage()
        assertEquals(listOf("images/me/a"), deletedFiles)
        assertEquals(listOf(image("c"), image("d"), image("b")), firebase.get("Users/me/images"))
    }

    @Test
    fun imageMovedToNowhere_staysWhereItWas() {
        val profile = load()
        profile.moveImage(1, 2)
        profile.moveImage(5, 0)
        assertEquals(listOf(image("a"), image("b")), firebase.get("Users/me/images"))
        assertEquals(listOf("uri-a", "uri-b"), profile.images.value!!.data)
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
        runBlocking { profile.addImage(picture) }

        assertEquals(listOf(image("a"), image("b"), image("pushed1")), firebase.get("Users/me/images"))
        assertEquals(listOf("uri-a", "uri-b", "uri-pushed1"), profile.images.value!!.data)
        assertEquals(ProfileMessage.IMAGE_ADDED, message(profile))
        assertEquals(false, profile.showProgressBar.value)
    }

    @Test
    fun imageThatCannotBeRead_isNotAdded() {
        jpeg = null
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

    private fun checkImageIsNotAdded() {
        val profile = load()
        runBlocking { profile.addImage(picture) }

        assertEquals(ProfileMessage.IMAGE_NOT_ADDED, message(profile))
        assertEquals(false, profile.showProgressBar.value)
        assertEquals(listOf(image("a"), image("b")), firebase.get("Users/me/images"))
    }

    private fun load(): FirebaseProfileRepository {
        val profile = FirebaseProfileRepository({ jpeg }, firebase.auth, firebase.database, storage)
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
