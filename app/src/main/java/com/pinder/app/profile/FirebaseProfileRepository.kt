package com.pinder.app.profile

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.storage.FirebaseStorage
import com.pinder.app.common.Event
import com.pinder.app.common.Resource
import com.pinder.app.common.readOnce
import com.pinder.app.common.text
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/** The current user's profile. Images are saved as a list, and the first one is the profile picture. */
class FirebaseProfileRepository(
        private val photoReader: PhotoReader,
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

    override fun moveImage(from: Int, to: Int) {
        // Shown before the database answers, so that the photo does not jump back for a moment
        val shown = _images.value?.data.orEmpty()
        if (from in shown.indices && to in shown.indices) {
            fileNames = fileNames.moved(from, to)
            _images.value = Resource.success(ArrayList(shown.moved(from, to)))
        }
        imagesReference.readOnce { saved ->
            val images = saved.children.toList()
            if (from == to || from !in images.indices || to !in images.indices) return@readOnce
            val ordered = images.moved(from, to)
            userReference.updateChildren(mapOf("images" to ordered.map { it.value }, "profileImageUrl" to ordered[0].child("uri").value))
            if (from == 0 || to == 0) report(ProfileMessage.PROFILE_PICTURE_CHANGED)
            loadImages()
        }
    }

    private fun <T> List<T>.moved(from: Int, to: Int): List<T> = toMutableList().apply { add(to, removeAt(from)) }

    /** Once started it is finished also when the user leaves the screen. */
    override suspend fun addImage(picture: Uri) = withContext(NonCancellable) {
        _showProgressBar.value = true
        val jpeg = photoReader.read(picture)
        if (jpeg == null) {
            onImageNotAdded()
            return@withContext
        }
        val fileName = imagesReference.push().key!!
        val file = imageFile(fileName)
        file.putBytes(jpeg)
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
}
