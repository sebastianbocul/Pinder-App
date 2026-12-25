package com.pinder.app.tags

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TagsTab(tagsViewModel: TagsViewModel, popularTagsViewModel: PopularTagsViewModel) {
    val myTags by tagsViewModel.tags.collectAsStateWithLifecycle()
    val popularTags by popularTagsViewModel.tags.collectAsStateWithLifecycle()
    TagsScreen(myTags, popularTags, tagsViewModel::saveTag, tagsViewModel::removeTag)
}
