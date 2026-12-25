package com.pinder.app.profile

import android.net.Uri
import com.pinder.app.common.Event
import com.pinder.app.common.Resource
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

    suspend fun addImage(picture: Uri)

    /** Images between the two places move by one. */
    fun moveImage(from: Int, to: Int)

    /** Chooses the image for the method below. */
    fun setImagePosition(position: Int)

    /** Deletes the chosen image. */
    fun deleteImage()
}
