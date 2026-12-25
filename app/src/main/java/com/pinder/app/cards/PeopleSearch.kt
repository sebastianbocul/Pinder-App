package com.pinder.app.cards

import java.io.IOException

/** One search for people. Finds them in parts. */
interface PeopleSearch {
    /** Everybody found so far. */
    val cards: List<Card>
    val hasMore: Boolean

    /**
     * Adds the next people to [cards]. The first time also all those who like me.
     *
     * @throws IOException when it did not work
     */
    suspend fun findMore()
}
