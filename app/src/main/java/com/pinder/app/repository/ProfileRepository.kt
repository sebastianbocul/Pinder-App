package com.pinder.app.repository

import android.net.Uri
import com.pinder.app.models.ProfileMessage
import com.pinder.app.persistance.ProfileFirebase
import com.pinder.app.util.Event
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

class ProfileRepository(private val profileFirebase: ProfileFirebase) {
    val name: StateFlow<Resource<String>?> get() = profileFirebase.name
    val description: StateFlow<Resource<String>?> get() = profileFirebase.description
    val images: StateFlow<Resource<ArrayList<String>>?> get() = profileFirebase.images
    val message: StateFlow<Event<ProfileMessage>?> get() = profileFirebase.message
    val showProgressBar: StateFlow<Boolean> get() = profileFirebase.showProgressBar

    fun saveUserInformation(name: String, description: String) = profileFirebase.saveUserInformation(name, description)

    fun deleteImage() = profileFirebase.deleteImage()

    fun setImagePosition(position: Int) = profileFirebase.setImagePosition(position)

    fun loadImages() = profileFirebase.loadImages()

    fun setDefault() = profileFirebase.setDefault()

    fun addImage(picture: Uri) = profileFirebase.addImage(picture)
}
