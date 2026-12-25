package com.pinder.app.repository

import android.net.Uri
import androidx.lifecycle.LiveData
import com.pinder.app.models.ProfileMessage
import com.pinder.app.persistance.ProfileFirebase
import com.pinder.app.util.Event
import com.pinder.app.util.Resource

class ProfileRepository(private val profileFirebase: ProfileFirebase) {
    val name: LiveData<Resource<String>> get() = profileFirebase.name
    val description: LiveData<Resource<String>> get() = profileFirebase.description
    val images: LiveData<Resource<ArrayList<String>>> get() = profileFirebase.images
    val message: LiveData<Event<ProfileMessage>> get() = profileFirebase.message
    val showProgressBar: LiveData<Boolean> get() = profileFirebase.showProgressBar

    fun saveUserInformation(name: String, description: String) = profileFirebase.saveUserInformation(name, description)

    fun deleteImage() = profileFirebase.deleteImage()

    fun setImagePosition(position: Int) = profileFirebase.setImagePosition(position)

    fun loadImages() = profileFirebase.loadImages()

    fun setDefault() = profileFirebase.setDefault()

    fun addImage(picture: Uri) = profileFirebase.addImage(picture)
}
