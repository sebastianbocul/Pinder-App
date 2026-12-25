package com.pinder.app.persistance

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.exifinterface.media.ExifInterface
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.storage.FirebaseStorage
import com.pinder.app.models.ProfileMessage
import com.pinder.app.repository.ProfileRepository
import com.pinder.app.util.Event
import com.pinder.app.util.Resource
import com.pinder.app.util.readOnce
import com.pinder.app.util.text
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The current user's profile. Images are saved as a list, and the first one is the profile picture. */
class FirebaseProfileRepository(
        private val context: Context,
        auth: FirebaseAuth,
        database: DatabaseReference,
        private val storage: FirebaseStorage) : ProfileRepository {
    private val userId = auth.currentUser!!.uid
    private val userReference = database.child("Users").child(userId)
    private val imagesReference = userReference.child("images")
    private val _name = MutableStateFlow<Resource<String>?>(null)
    private val _description = MutableStateFlow<Resource<String>?>(null)
    private val _images = MutableStateFlow<Resource<ArrayList<String>>?>(null)
    private val _message = MutableStateFlow<Event<ProfileMessage>?>(null)
    private val _showProgressBar = MutableStateFlow(false)

    /** Names of the image files, in the order of the images. */
    private var fileNames = emptyList<String>()
    private var chosenPosition = 0
    private var chosenFileName: String? = null

    override val name: StateFlow<Resource<String>?> get() = _name
    override val description: StateFlow<Resource<String>?> get() = _description
    override val images: StateFlow<Resource<ArrayList<String>>?> get() = _images
    override val message: StateFlow<Event<ProfileMessage>?> get() = _message
    override val showProgressBar: StateFlow<Boolean> get() = _showProgressBar

    init {
        removeGapsBetweenImages()
        loadUser()
    }

    override fun loadImages() = imagesReference.readOnce { saved ->
        saved.child("$chosenPosition").text("name")?.let { chosenFileName = it }
        fileNames = saved.children.map { it.text("name").orEmpty() }
        _images.value = Resource.success(saved.children.mapTo(ArrayList()) { it.text("uri").orEmpty() })
    }

    override fun setImagePosition(position: Int) {
        chosenPosition = position
        fileNames.getOrNull(position)?.let { chosenFileName = it }
    }

    override fun saveUserInformation(name: String, description: String) {
        _name.value = Resource.success(name)
        _description.value = Resource.success(description)
        userReference.updateChildren(mapOf("name" to name, "description" to description))
    }

    override fun deleteImage() {
        val fileName = chosenFileName ?: return
        imageFile(fileName).delete()
                .addOnSuccessListener { report(ProfileMessage.IMAGE_DELETED) }
                .addOnFailureListener { report(ProfileMessage.IMAGE_NOT_DELETED) }
        imagesReference.child("$chosenPosition").removeValue()
        imagesReference.readOnce { left ->
            saveImages(left.children.map { it.value })
            loadUser()
            chosenPosition = 0
            loadImages()
        }
    }

    override fun setDefault() = imagesReference.readOnce { saved ->
        val first = saved.child("0")
        val chosen = saved.child("$chosenPosition")
        imagesReference.child("0").setValue(chosen.value)
        imagesReference.child("$chosenPosition").setValue(first.value)
        userReference.child("profileImageUrl").setValue(chosen.child("uri").value)
        report(ProfileMessage.PROFILE_PICTURE_CHANGED)
        setImagePosition(0)
        loadImages()
    }

    override fun addImage(picture: Uri) {
        _showProgressBar.value = true
        val bitmap = readBitmap(picture)
        if (bitmap == null) {
            onImageNotAdded()
            return
        }
        val fileName = imagesReference.push().key!!
        val file = imageFile(fileName)
        val jpeg = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
        file.putBytes(jpeg.toByteArray())
                .addOnFailureListener { onImageNotAdded() }
                .addOnSuccessListener {
                    file.downloadUrl
                            .addOnSuccessListener { uri -> onImageUploaded(fileName, uri) }
                            .addOnFailureListener { onImageNotAdded() }
                }
    }

    private fun onImageUploaded(fileName: String, uri: Uri) {
        val position = _images.value?.data?.size ?: 0
        imagesReference.updateChildren(mapOf("$position" to mapOf("uri" to uri.toString(), "name" to fileName)))
        report(ProfileMessage.IMAGE_ADDED)
        loadImages()
        loadUser()
        _showProgressBar.value = false
    }

    private fun onImageNotAdded() {
        report(ProfileMessage.IMAGE_NOT_ADDED)
        _showProgressBar.value = false
    }

    private fun report(message: ProfileMessage) {
        _message.value = Event(message)
    }

    private fun imageFile(name: String) =
            storage.reference.child("images").child(userId).child(name)

    /** Also makes sure that the first image is the profile picture. */
    private fun loadUser() = userReference.readOnce { user ->
        if (!user.exists()) return@readOnce
        user.text("name")?.let { _name.value = Resource.success(it) }
        user.text("description")?.let { _description.value = Resource.success(it) }
        val images = user.child("images")
        val profilePicture = if (images.exists()) images.child("0").text("uri") else "default"
        if (profilePicture != null) userReference.child("profileImageUrl").setValue(profilePicture)
    }

    /** Images are found by their position, so the positions have to be 0, 1, 2... */
    private fun removeGapsBetweenImages() = imagesReference.readOnce { saved ->
        val hasGaps = saved.children.withIndex().any { (position, image) -> image.key != "$position" }
        if (hasGaps) saveImages(saved.children.map { it.value })
    }

    private fun saveImages(images: List<Any?>) {
        imagesReference.setValue(images)
    }

    /** Returns null when the picture cannot be read. */
    @Suppress("DEPRECATION") // The replacement needs Android 9
    private fun readBitmap(picture: Uri): Bitmap? = try {
        val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, picture)
        val orientation = context.contentResolver.openInputStream(picture)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotate(bitmap, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotate(bitmap, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotate(bitmap, 270f)
            else -> bitmap
        }
    } catch (e: IOException) {
        Log.w(TAG, "readBitmap: ", e)
        null
    }

    private fun rotate(bitmap: Bitmap, angle: Float): Bitmap {
        val rotation = Matrix()
        rotation.postRotate(angle)
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, rotation, true)
    }

    private companion object {
        const val TAG = "ProfileRepository"
        const val JPEG_QUALITY = 20
    }
}
