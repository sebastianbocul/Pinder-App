package com.pinder.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.ui.tags.TagsScreen
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.viewmodels.PopularTagsViewModel
import com.pinder.app.viewmodels.TagsViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TagsManagerFragment : Fragment() {
    @Inject
    lateinit var tagsViewModel: TagsViewModel

    @Inject
    lateinit var popularTagsViewModel: PopularTagsViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = ComposeView(requireContext())
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        view.setContent {
            val myTags by tagsViewModel.tags.collectAsStateWithLifecycle()
            val popularTags by popularTagsViewModel.tags.collectAsStateWithLifecycle()
            PinderTheme { TagsScreen(myTags, popularTags, tagsViewModel::saveTag, tagsViewModel::removeTag) }
        }
        return view
    }
}
