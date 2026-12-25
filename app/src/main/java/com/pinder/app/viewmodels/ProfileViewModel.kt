package com.pinder.app.viewmodels

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.models.ProfileMessage
import com.pinder.app.repository.ProfileRepository
import com.pinder.app.util.Event
import com.pinder.app.util.Resource

class ProfileViewModel(private val profileRepository: ProfileRepository) : ViewModel() {
    val name: LiveData<Resource<String>> get() = profileRepository.name
    val description: LiveData<Resource<String>> get() = profileRepository.description
    val images: LiveData<Resource<ArrayList<String>>> get() = profileRepository.images
    val message: LiveData<Event<ProfileMessage>> get() = profileRepository.message
    val showProgressBar: LiveData<Boolean> get() = profileRepository.showProgressBar

    /**
     * Saves the profile if it was edited. Before the profile is loaded there is nothing to compare
     * with, and saving would replace it with empty fields.
     */
    fun saveUserInformation(name: String, description: String) {
        val savedName = this.name.value?.data ?: return
        val savedDescription = this.description.value?.data.orEmpty()
        if (name == savedName && description == savedDescription) return
        profileRepository.saveUserInformation(name, description)
    }

    fun deleteImage() = profileRepository.deleteImage()

    fun setImagePosition(position: Int) = profileRepository.setImagePosition(position)

    fun loadImages() = profileRepository.loadImages()

    fun setDefault() = profileRepository.setDefault()

    fun addImage(picture: Uri) = profileRepository.addImage(picture)
}
