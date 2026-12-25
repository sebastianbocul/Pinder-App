package com.pinder.app.matches

import com.pinder.app.MainDispatcherExtension
import com.pinder.app.MainDispatcherExtension.Companion.show
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class MatchesViewModelTest {
    private val loaded = MutableStateFlow<List<MatchesObject>?>(null)
    private lateinit var viewModel: MatchesViewModel

    @BeforeEach
    fun setup() {
        val repository = mock(MatchesRepository::class.java)
        whenever(repository.matches).thenReturn(loaded)
        viewModel = MatchesViewModel(repository)
        show(viewModel.uiState)
    }

    @Test
    fun newestConversation_isFirst() {
        load()
        assertEquals(listOf("ewa", "ola", "adam"), shown())
    }

    @Test
    fun beforeMatchesAreLoaded_thereIsNoState() {
        assertNull(viewModel.uiState.value)
        viewModel.chooseTag("bike")
        assertNull(viewModel.uiState.value)
    }

    @Test
    fun withoutMatches_theStateIsEmpty() {
        loaded.value = emptyList()
        assertEquals(MatchesUiState(emptyList(), null, emptyList()), viewModel.uiState.value)
    }

    @Test
    fun tagsOfAllMatches_areSortedAndNotRepeated() {
        load()
        assertEquals(listOf("bike", "music"), viewModel.uiState.value!!.tags)
        viewModel.chooseTag("music")
        assertEquals(listOf("bike", "music"), viewModel.uiState.value!!.tags)
    }

    @Test
    fun chosenTag_leavesOnlyMatchesWithIt() {
        load()
        viewModel.chooseTag("bike")
        assertEquals(listOf("ewa", "adam"), shown())
        viewModel.chooseTag("music")
        assertEquals(listOf("ola"), shown())
        assertEquals("music", viewModel.uiState.value!!.chosenTag)

        viewModel.chooseTag(null)
        assertEquals(listOf("ewa", "ola", "adam"), shown())
    }

    @Test
    fun chosenTag_isKeptWhenAMessageComes() {
        load()
        viewModel.chooseTag("bike")
        loaded.value = listOf(match("adam", "4", "bike"), match("ewa", "3", "bike"), match("ola", "2", "music"))
        assertEquals(listOf("adam", "ewa"), shown())
    }

    @Test
    fun whenTheLastMatchWithTheChosenTagDisappears_allAreShown() {
        load()
        viewModel.chooseTag("music")
        loaded.value = listOf(match("adam", "1", "bike"))

        assertNull(viewModel.uiState.value!!.chosenTag)
        assertEquals(listOf("adam"), shown())
    }

    private fun load() {
        loaded.value = listOf(match("adam", "1", "bike"), match("ewa", "3", "bike"), match("ola", "2", "music"))
    }

    private fun shown(): List<String> {
        return viewModel.uiState.value!!.matches.map { it.userId }
    }

    private fun match(id: String, sortId: String, tag: String): MatchesObject {
        return MatchesObject(id, id, "default", "Hi", true, false, sortId, listOf(tag))
    }
}
