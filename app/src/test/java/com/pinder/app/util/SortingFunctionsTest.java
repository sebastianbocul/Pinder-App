package com.pinder.app.util;

import com.pinder.app.AndroidVersion;
import com.pinder.app.models.Card;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SortingFunctionsTest {
    @AfterEach
    void tearDown() {
        AndroidVersion.set(0);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 24, 36})
    void likesMeThenDistance(int androidVersion) {
        AndroidVersion.set(androidVersion);
        assertEquals(Arrays.asList("nearLikes", "farLikes", "near", "far"),
                ids(SortingFunctions.sortCollectionByLikesMeThenDistance(cards())));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 24, 36})
    void likesMe_keepsTheOrderOfOthers(int androidVersion) {
        AndroidVersion.set(androidVersion);
        assertEquals(Arrays.asList("farLikes", "nearLikes", "far", "near"),
                ids(SortingFunctions.sortCollectionByLikesMe(cards())));
    }

    private static ArrayList<Card> cards() {
        return new ArrayList<>(Arrays.asList(card("far", 200, false), card("farLikes", 90, true),
                card("near", 5, false), card("nearLikes", 10, true)));
    }

    private static Card card(String id, double distance, boolean likesMe) {
        return new Card(id, id, "default", Collections.emptyList(), "Female", "01/01/1990", "", Collections.emptyMap(),
                distance, "", likesMe, "");
    }

    private static List<String> ids(List<Card> cards) {
        return cards.stream().map(Card::getUserId).collect(Collectors.toList());
    }
}
