package com.pinder.app.viewmodels

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.pinder.app.models.ProfileMessage
import com.pinder.app.repository.ProfileRepository
import com.pinder.app.util.Event

/** What other people read about me. */
data class ProfileText(val name: String, val description: String)

class ProfileViewModel(private val profileRepository: ProfileRepository) : ViewModel() {
    /** Text in the fields which may differ from the saved one. */
    private val edited = MutableLiveData<ProfileText?>()
    private val saved: ProfileText?
        get() = profileRepository.name.value?.data?.let { ProfileText(it, profileRepository.description.value?.data.orEmpty()) }

    /** Has no value until the profile is loaded. */
    val text: LiveData<ProfileText> = MediatorLiveData<ProfileText>().apply {
        val update = { (edited.value ?: saved)?.let { if (it != value) value = it } }
        val onSavedText = {
            // After saving, later changes from another phone should be shown
            if (edited.value == saved) edited.value = null
            update()
        }
        addSource(profileRepository.name) { onSavedText() }
        addSource(profileRepository.description) { onSavedText() }
        addSource(edited) { update() }
    }

    /** Addresses of my photos, from the main one. Has no value until they are loaded. */
    val photos: LiveData<List<String>> = profileRepository.images.map { it.data.orEmpty().toList() }
    val message: LiveData<Event<ProfileMessage>> get() = profileRepository.message
    val isPhotoSent: LiveData<Boolean> get() = profileRepository.showProgressBar

    fun editName(name: String) = edit { it.copy(name = name.take(MAX_NAME_LENGTH)) }

    /** Ignores lines above the limit, so that they do not cover the whole screen of other people. */
    fun editDescription(description: String) {
        if (description.lines().size <= MAX_LINES) edit { it.copy(description = description.take(MAX_DESCRIPTION_LENGTH)) }
    }

    private fun edit(change: (ProfileText) -> ProfileText) {
        edited.value = change(edited.value ?: saved ?: return)
    }

    /**
     * Saves the edited text. Before the profile is loaded there is nothing to compare with,
     * and saving would replace it with empty fields.
     */
    fun saveText() {
        val saved = saved ?: return
        val text = edited.value ?: return
        // Other people have to see some name
        val correct = ProfileText(text.name.trim().ifEmpty { saved.name }, text.description.trim())
        edited.value = correct.takeIf { it != saved }
        if (correct != saved) profileRepository.saveUserInformation(correct.name, correct.description)
    }

    fun loadPhotos() = profileRepository.loadImages()

    fun addPhoto(picture: Uri) = profileRepository.addImage(picture)

    fun deletePhoto(position: Int) {
        profileRepository.setImagePosition(position)
        profileRepository.deleteImage()
    }

    fun makePhotoMain(position: Int) {
        profileRepository.setImagePosition(position)
        profileRepository.setDefault()
    }

    companion object {
        const val MAX_NAME_LENGTH = 15
        const val MAX_DESCRIPTION_LENGTH = 200
        const val MAX_LINES = 5
    }
}
