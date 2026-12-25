package com.pinder.app.ui.tags

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.viewmodels.PopularTagsViewModel
import com.pinder.app.viewmodels.TagsViewModel

@Composable
fun TagsTab(tagsViewModel: TagsViewModel, popularTagsViewModel: PopularTagsViewModel) {
    val myTags by tagsViewModel.tags.collectAsStateWithLifecycle()
    val popularTags by popularTagsViewModel.tags.collectAsStateWithLifecycle()
    TagsScreen(myTags, popularTags, tagsViewModel::saveTag, tagsViewModel::removeTag)
}
