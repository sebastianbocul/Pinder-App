package com.pinder.app.matches

import kotlinx.coroutines.flow.StateFlow

interface MatchesRepository {
    /** In no particular order. */
    val matches: StateFlow<List<MatchesObject>?>
}
