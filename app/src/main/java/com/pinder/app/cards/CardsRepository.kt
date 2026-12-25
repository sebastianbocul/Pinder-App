package com.pinder.app.cards

import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.StateFlow

interface CardsRepository {
    /** People to show on the cards. Null until the first search. EMPTY when I have no tags, so there is nobody to look for. */
    val foundCards: StateFlow<Resource<List<Card>>?>

    /** Whether the nearest should come first among those who do not like me yet. */
    val nearestFirst: StateFlow<Boolean>

    /** Looks for people, unless my tags are the same as in the last search. */
    suspend fun search()
}
