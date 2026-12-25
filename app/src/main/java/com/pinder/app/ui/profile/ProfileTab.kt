package com.pinder.app.ui.profile

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.R
import com.pinder.app.models.ProfileMessage
import com.pinder.app.viewmodels.ProfileViewModel

@Composable
fun ProfileTab(viewModel: ProfileViewModel) {
    val context = LocalContext.current
    val text by viewModel.text.collectAsStateWithLifecycle()
    val photos by viewModel.photos.collectAsStateWithLifecycle()
    val isPhotoSent by viewModel.isPhotoSent.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    LaunchedEffect(message) {
        message?.getContentIfNotHandled()?.let { Toast.makeText(context, describe(it), Toast.LENGTH_SHORT).show() }
    }
    val photoPicker = rememberLauncherForActivityResult(PickVisualMedia()) { photo -> if (photo != null) viewModel.addPhoto(photo) }
    val photoActions = PhotoActions(
            onAdd = { photoPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            onDelete = viewModel::deletePhoto,
            onMakeMain = viewModel::makePhotoMain)
    ProfileScreen(text, photos, isPhotoSent, photoActions, viewModel::editName, viewModel::editDescription)
}

@StringRes
private fun describe(message: ProfileMessage) = when (message) {
    ProfileMessage.IMAGE_ADDED -> R.string.profile_photo_added
    ProfileMessage.IMAGE_NOT_ADDED -> R.string.profile_photo_not_added
    ProfileMessage.IMAGE_DELETED -> R.string.profile_photo_deleted
    ProfileMessage.IMAGE_NOT_DELETED -> R.string.profile_photo_not_deleted
    ProfileMessage.PROFILE_PICTURE_CHANGED -> R.string.profile_main_photo_changed
}
