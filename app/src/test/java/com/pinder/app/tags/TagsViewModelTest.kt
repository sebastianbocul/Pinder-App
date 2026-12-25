package com.pinder.app.tags

import com.pinder.app.MainDispatcherExtension
import com.pinder.app.MainDispatcherExtension.Companion.show
import com.pinder.app.anything
import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.inOrder
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class TagsViewModelTest {
    private val BIKE = TagsObject("bike", "Any", "18", "99", "100")
    private val loaded = MutableStateFlow<Resource<List<TagsObject>>?>(null)
    private val repository = mock(TagsRepository::class.java)
    private val everyone = MutableStateFlow<Resource<List<PopularTagsObject>>?>(null)
    private val popularTags = mock(PopularTagsRepository::class.java)
    private lateinit var viewModel: TagsViewModel

    @BeforeEach
    fun setup() {
        whenever(repository.allTags).thenReturn(loaded)
        whenever(popularTags.allPopularTags).thenReturn(everyone)
        viewModel = TagsViewModel(repository, popularTags)
        show(viewModel.uiState)
    }

    @Test
    fun shownTags_doNotChangeTogetherWithTheRepository() {
        assertNull(viewModel.uiState.value.mine)
        val tags = arrayListOf(BIKE)
        loaded.value = Resource.success(tags)
        tags.clear()
        assertEquals(listOf(BIKE), viewModel.uiState.value.mine)
    }

    @Test
    fun newTag_isAdded() {
        viewModel.saveTag(null, BIKE)
        verify(repository).addTag(BIKE)
        verify(repository, never()).deleteTag(anything())
    }

    @Test
    fun renamedTag_replacesTheOldOne() {
        val renamed = TagsObject("cycling", "Any", "18", "99", "100")
        viewModel.saveTag(BIKE, renamed)
        val order = inOrder(repository)
        order.verify(repository).deleteTag(BIKE)
        order.verify(repository).addTag(renamed)
    }

    @Test
    fun changedPreferences_areSavedInTheSameTag() {
        val changed = TagsObject("bike", "Male", "18", "50", "100")
        viewModel.saveTag(BIKE, changed)
        verify(repository).addTag(changed)
        verify(repository, never()).deleteTag(anything())
    }

    @Test
    fun unchangedTag_isNotSaved() {
        viewModel.saveTag(BIKE, TagsObject("bike", "Any", "18", "99", "100"))
        verify(repository, never()).addTag(anything())
    }

    @Test
    fun mostPopularTag_isFirst() {
        val rare = PopularTagsObject("rare", 9)
        val popular = PopularTagsObject("popular", 100)
        val medium = PopularTagsObject("medium", 20)
        everyone.value = Resource.success(listOf(rare, popular, medium))
        assertEquals(listOf(popular, medium, rare), viewModel.uiState.value.popular)
    }
}
