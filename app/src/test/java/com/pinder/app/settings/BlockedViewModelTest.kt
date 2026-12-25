package com.pinder.app.settings

import com.pinder.app.MainDispatcherExtension
import kotlinx.coroutines.CompletableDeferred
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainDispatcherExtension::class)
class BlockedViewModelTest {
    private val adam = BlockedPerson("adam", "Adam", null)
    private val tom = BlockedPerson("tom", "Tom", null)
    private var people: List<BlockedPerson>? = listOf(adam, tom)
    private var answer = CompletableDeferred<Boolean>()
    private val asked = mutableListOf<String>()
    private val repository = object : BlockedRepository {
        override suspend fun load() = people

        override suspend fun unblock(userId: String): Boolean {
            asked += userId
            return answer.await()
        }
    }

    @Test
    fun unblockedPerson_disappears_andTheUserIsToldOnce() {
        val viewModel = BlockedViewModel(repository)
        assertEquals(BlockedUiState(listOf(adam, tom)), viewModel.uiState.value)
        viewModel.unblock(adam)
        // A second tap changes nothing
        viewModel.unblock(adam)
        assertEquals(BlockedUiState(listOf(adam, tom), unblocking = setOf("adam")), viewModel.uiState.value)
        answer.complete(true)
        assertEquals(BlockedUiState(listOf(tom), answer = UnblockAnswer(adam, true)), viewModel.uiState.value)
        viewModel.answerShown()
        assertEquals(BlockedUiState(listOf(tom)), viewModel.uiState.value)
        assertEquals(listOf("adam"), asked)
    }

    @Test
    fun personWhoCouldNotBeUnblocked_stays_andCanBeTriedAgain() {
        val viewModel = BlockedViewModel(repository)
        answer.complete(false)
        viewModel.unblock(adam)
        assertEquals(BlockedUiState(listOf(adam, tom), answer = UnblockAnswer(adam, false)), viewModel.uiState.value)
        answer = CompletableDeferred(true)
        viewModel.unblock(adam)
        assertEquals(listOf(tom), viewModel.uiState.value.people)
    }

    @Test
    fun failedLoading_canBeRepeated() {
        people = null
        val viewModel = BlockedViewModel(repository)
        assertEquals(BlockedUiState(hasFailed = true), viewModel.uiState.value)
        people = listOf(tom)
        viewModel.load()
        assertEquals(BlockedUiState(listOf(tom)), viewModel.uiState.value)
    }
}
