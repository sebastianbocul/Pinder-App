package com.pinder.app.repository

import android.net.Uri
import com.pinder.app.models.ProfileMessage
import com.pinder.app.util.Event
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

/** The current user's profile. The first image is the profile picture. */
interface ProfileRepository {
    val name: StateFlow<Resource<String>?>
    val description: StateFlow<Resource<String>?>
    val images: StateFlow<Resource<ArrayList<String>>?>
    val message: StateFlow<Event<ProfileMessage>?>
    val showProgressBar: StateFlow<Boolean>

    fun saveUserInformation(name: String, description: String)

    fun loadImages()

    fun addImage(picture: Uri)

    /** Chooses the image for the two methods below. */
    fun setImagePosition(position: Int)

    /** Deletes the chosen image. */
    fun deleteImage()

    /** Makes the chosen image the profile picture. */
    fun setDefault()
}
