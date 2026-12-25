package com.pinder.app.repository

import com.pinder.app.models.MatchesObject
import kotlinx.coroutines.flow.StateFlow

interface MatchesRepository {
    /** In no particular order. */
    val matches: StateFlow<List<MatchesObject>?>
}
