package com.pinder.app.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.common.whileShown
import com.pinder.app.matches.MatchesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class MainViewModel @Inject constructor(matchesRepository: MatchesRepository) : ViewModel() {
    /** How many people wrote something I have not seen yet. */
    val unreadConversations: StateFlow<Int> = matchesRepository.matches.map { matches -> matches.orEmpty().count { it.isUnread } }
            .stateIn(viewModelScope, whileShown, 0)
}
