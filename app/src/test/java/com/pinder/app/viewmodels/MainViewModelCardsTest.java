package com.pinder.app.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.Card;
import com.pinder.app.repository.MainRepository;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class MainViewModelCardsTest {
    private final MutableLiveData<Resource<ArrayList<Card>>> loaded = new MutableLiveData<>();
    private MainRepository repository;
    private MainViewModel viewModel;
    private LiveData<Resource<ArrayList<Card>>> shown;

    @BeforeEach
    void setup() {
        repository = mock(MainRepository.class);
        when(repository.getCardsArrayLD()).thenReturn(loaded);
        when(repository.getSortByDistanceString()).thenReturn("false");
        viewModel = new MainViewModel(repository);
        shown = viewModel.getCardsArrayLD();
        shown.observeForever(resource -> {
        });
    }

    @Test
    void peopleWhoLikeMe_areFirst() {
        loaded.setValue(Resource.success(cards()));

        assertEquals(Resource.Status.SUCCESS, shown.getValue().status);
        assertEquals(Arrays.asList("farLikes", "nearLikes", "far", "near"), shownIds());
    }

    @Test
    void sortingByDistance_isUsedWhenTurnedOn() {
        when(repository.getSortByDistanceString()).thenReturn("true");
        loaded.setValue(Resource.success(cards()));

        assertEquals(Arrays.asList("nearLikes", "farLikes", "near", "far"), shownIds());
    }

    @Test
    void swipedCard_isRemovedOnlyFromTheScreen() {
        ArrayList<Card> cards = cards();
        loaded.setValue(Resource.success(cards));
        viewModel.removeFirstObjectInAdapter();

        assertEquals(Arrays.asList("nearLikes", "far", "near"), shownIds());
        assertEquals(4, cards.size());
    }

    @Test
    void afterTheLastCard_theListIsEmpty() {
        loaded.setValue(Resource.success(new ArrayList<>(cards().subList(0, 1))));
        viewModel.removeFirstObjectInAdapter();

        assertEquals(Resource.Status.EMPTY, shown.getValue().status);
        assertEquals(Collections.emptyList(), shownIds());
    }

    @Test
    void errorWithoutCards_isPassedOn() {
        loaded.setValue(Resource.error("No internet", null));

        assertEquals(Resource.Status.ERROR, shown.getValue().status);
        assertEquals("No internet", shown.getValue().message);
        assertEquals(Collections.emptyList(), shownIds());
    }

    private List<String> shownIds() {
        return shown.getValue().data.stream().map(Card::getUserId).collect(Collectors.toList());
    }

    private static ArrayList<Card> cards() {
        return new ArrayList<>(Arrays.asList(card("far", 200, false), card("farLikes", 90, true),
                card("near", 5, false), card("nearLikes", 10, true)));
    }

    private static Card card(String id, double distance, boolean likesMe) {
        return new Card(id, id, "default", Collections.emptyList(), "Female", "01/01/1990", "", Collections.emptyMap(),
                distance, "", likesMe, "");
    }
}
