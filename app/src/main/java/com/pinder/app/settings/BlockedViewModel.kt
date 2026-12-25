package com.pinder.app.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * @param people null while they are loading
 * @param unblocking who is being unblocked now
 * @param answer shown once
 */
data class BlockedUiState(val people: List<BlockedPerson>? = null, val hasFailed: Boolean = false, val unblocking: Set<String> = emptySet(),
                          val answer: UnblockAnswer? = null)

data class UnblockAnswer(val person: BlockedPerson, val isUnblocked: Boolean)

@HiltViewModel
class BlockedViewModel @Inject constructor(private val repository: BlockedRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(BlockedUiState())
    val uiState: StateFlow<BlockedUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(hasFailed = false) }
        viewModelScope.launch {
            val people = repository.load()
            _uiState.update { it.copy(people = people, hasFailed = people == null) }
        }
    }

    fun unblock(person: BlockedPerson) {
        if (person.id in _uiState.value.unblocking) return
        _uiState.update { it.copy(unblocking = it.unblocking + person.id) }
        viewModelScope.launch {
            val isUnblocked = repository.unblock(person.id)
            _uiState.update { state ->
                state.copy(people = if (isUnblocked) state.people?.minus(person) else state.people,
                        unblocking = state.unblocking - person.id, answer = UnblockAnswer(person, isUnblocked))
            }
        }
    }

    fun answerShown() = _uiState.update { it.copy(answer = null) }
}
