package com.pinder.app.repository

import androidx.lifecycle.LiveData
import com.pinder.app.models.MatchesObject
import com.pinder.app.persistance.MatchesFirebase

class MatchesRepository(private val matchesFirebase: MatchesFirebase) {
    val matches: LiveData<List<MatchesObject>> get() = matchesFirebase.matches
}
