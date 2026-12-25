package com.pinder.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.R
import com.pinder.app.models.ProfileMessage
import com.pinder.app.ui.profile.PhotoActions
import com.pinder.app.ui.profile.ProfileScreen
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.collectWhenStarted
import com.pinder.app.viewmodels.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : Fragment() {
    @Inject
    lateinit var profileViewModel: ProfileViewModel

    private val photoPicker = registerForActivityResult(PickVisualMedia()) { photo ->
        if (photo != null) profileViewModel.addPhoto(photo)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = ComposeView(requireContext())
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        val photoActions = PhotoActions(
                onAdd = { photoPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                onDelete = profileViewModel::deletePhoto,
                onMakeMain = profileViewModel::makePhotoMain)
        view.setContent {
            val text by profileViewModel.text.collectAsStateWithLifecycle()
            val photos by profileViewModel.photos.collectAsStateWithLifecycle()
            val isPhotoSent by profileViewModel.isPhotoSent.collectAsStateWithLifecycle()
            PinderTheme {
                ProfileScreen(text, photos, isPhotoSent, photoActions, profileViewModel::editName, profileViewModel::editDescription)
            }
        }
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        profileViewModel.loadPhotos()
        profileViewModel.message.collectWhenStarted(viewLifecycleOwner) { event ->
            event?.getContentIfNotHandled()?.let { Toast.makeText(requireContext(), describe(it), Toast.LENGTH_SHORT).show() }
        }
    }

    // Called when another tab is selected
    @Deprecated("The tabs still use it")
    @Suppress("DEPRECATION")
    override fun setUserVisibleHint(isVisibleToUser: Boolean) {
        super.setUserVisibleHint(isVisibleToUser)
        if (!isVisibleToUser && view != null) profileViewModel.saveText()
    }

    // Called when the app goes to the background, which may be the last chance to save
    override fun onPause() {
        profileViewModel.saveText()
        super.onPause()
    }

    @StringRes
    private fun describe(message: ProfileMessage) = when (message) {
        ProfileMessage.IMAGE_ADDED -> R.string.profile_photo_added
        ProfileMessage.IMAGE_NOT_ADDED -> R.string.profile_photo_not_added
        ProfileMessage.IMAGE_DELETED -> R.string.profile_photo_deleted
        ProfileMessage.IMAGE_NOT_DELETED -> R.string.profile_photo_not_deleted
        ProfileMessage.PROFILE_PICTURE_CHANGED -> R.string.profile_main_photo_changed
    }
}
