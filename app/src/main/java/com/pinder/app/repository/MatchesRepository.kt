package com.pinder.app.repository

import androidx.lifecycle.LiveData
import com.pinder.app.models.MatchesObject
import com.pinder.app.persistance.MatchesFirebase
import com.pinder.app.util.Resource

class MatchesRepository(private val matchesFirebase: MatchesFirebase) {
    val tags: LiveData<Resource<ArrayList<String>>> get() = matchesFirebase.tags
    val matches: LiveData<Resource<ArrayList<MatchesObject>>> get() = matchesFirebase.oryginalMatches
}
