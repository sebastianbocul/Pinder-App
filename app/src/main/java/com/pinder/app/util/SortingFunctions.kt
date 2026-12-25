package com.pinder.app.util

import com.pinder.app.models.Card

object SortingFunctions {
    @JvmStatic
    fun sortCollectionByLikesMeThenDistance(cards: List<Card>) =
            ArrayList(cards.sortedWith(compareByDescending<Card> { it.likesMe }.thenBy { it.distance }))

    @JvmStatic
    fun sortCollectionByLikesMe(cards: List<Card>) = ArrayList(cards.sortedByDescending { it.likesMe })
}
