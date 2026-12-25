package com.pinder.app.cards

import com.pinder.app.AndroidVersion
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class SortingFunctionsTest {
    @AfterEach
    fun tearDown() {
        AndroidVersion.set(0)
    }

    @ParameterizedTest
    @ValueSource(ints = [0, 24, 36])
    fun likesMeThenDistance(androidVersion: Int) {
        AndroidVersion.set(androidVersion)
        assertEquals(listOf("nearLikes", "farLikes", "near", "far"),
                ids(SortingFunctions.sortCollectionByLikesMeThenDistance(cards())))
    }

    @ParameterizedTest
    @ValueSource(ints = [0, 24, 36])
    fun likesMe_keepsTheOrderOfOthers(androidVersion: Int) {
        AndroidVersion.set(androidVersion)
        assertEquals(listOf("farLikes", "nearLikes", "far", "near"),
                ids(SortingFunctions.sortCollectionByLikesMe(cards())))
    }

    private fun cards(): ArrayList<Card> {
        return ArrayList(listOf(card("far", 200.0, false), card("farLikes", 90.0, true),
                card("near", 5.0, false), card("nearLikes", 10.0, true)))
    }

    private fun card(id: String, distance: Double, likesMe: Boolean): Card {
        return Card(id, id, "default", emptyList(), "Female", "01/01/1990", "", emptyMap(),
                distance, "", likesMe, "")
    }

    private fun ids(cards: List<Card>): List<String> {
        return cards.map { it.userId }
    }
}
