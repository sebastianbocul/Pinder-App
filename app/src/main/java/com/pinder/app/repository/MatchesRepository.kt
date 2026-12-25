package com.pinder.app.repository

import com.pinder.app.models.MatchesObject
import com.pinder.app.persistance.MatchesFirebase
import kotlinx.coroutines.flow.StateFlow

class MatchesRepository(private val matchesFirebase: MatchesFirebase) {
    val matches: StateFlow<List<MatchesObject>?> get() = matchesFirebase.matches
}
