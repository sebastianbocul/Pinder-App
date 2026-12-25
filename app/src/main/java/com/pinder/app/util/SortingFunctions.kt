package com.pinder.app.util

import com.pinder.app.models.Card
import com.pinder.app.models.TagsObject

object SortingFunctions {
    /** Distances are saved as text, but "90" has to be less than "1000". */
    @JvmStatic
    fun sortTagsCollectionByDistance(tags: List<TagsObject>) = ArrayList(tags.sortedBy { it.distance.toDouble() })

    @JvmStatic
    fun sortCollectionByLikesMeThenDistance(cards: List<Card>) =
            ArrayList(cards.sortedWith(compareByDescending<Card> { it.likesMe }.thenBy { it.distance }))

    @JvmStatic
    fun sortCollectionByLikesMe(cards: List<Card>) = ArrayList(cards.sortedByDescending { it.likesMe })
}
