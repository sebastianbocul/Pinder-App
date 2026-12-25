package com.pinder.app.viewmodels;

import com.pinder.app.MainDispatcherExtension;
import com.pinder.app.models.Card;
import com.pinder.app.repository.CardsRepository;
import com.pinder.app.repository.LikesRepository;
import com.pinder.app.repository.NotificationsRepository;
import com.pinder.app.util.Event;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import kotlinx.coroutines.flow.MutableStateFlow;

import static kotlinx.coroutines.flow.StateFlowKt.MutableStateFlow;
import static com.pinder.app.MainDispatcherExtension.show;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MainDispatcherExtension.class)
class MainViewModelTest {
    private final MutableStateFlow<Resource<List<Card>>> found = MutableStateFlow(null);
    private final MutableStateFlow<Event<Card>> matches = MutableStateFlow(null);
    private final MutableStateFlow<Boolean> nearestFirst = MutableStateFlow(true);
    private final CardsRepository cards = mock(CardsRepository.class);
    private final LikesRepository likes = mock(LikesRepository.class);
    private final Card near = card("near", 1, false);
    private final Card far = card("far", 50, false);
    private final Card fan = card("fan", 90, true);
    private MainViewModel viewModel;

    @BeforeEach
    void setup() {
        when(cards.getFoundCards()).thenReturn(found);
        when(likes.getNewMatch()).thenReturn(matches);
        when(cards.getNearestFirst()).thenReturn(nearestFirst);
        viewModel = new MainViewModel(cards, likes, mock(NotificationsRepository.class));
        show(viewModel.getState());
        show(viewModel.getNewMatch());
    }

    @Test
    void beforeTheSearch_thereIsNoState() {
        assertNull(viewModel.getState().getValue());
    }

    @Test
    void whoLikesMe_isFirst_andThenWhoIsNear() {
        finish(far, near, fan);
        assertEquals(Arrays.asList("fan", "near", "far"), shown());
    }

    @Test
    void withoutSortingByDistance_othersKeepTheirOrder() {
        nearestFirst.setValue(false);
        finish(far, near, fan);
        assertEquals(Arrays.asList("fan", "far", "near"), shown());
        nearestFirst.setValue(true);
        assertEquals(Arrays.asList("fan", "near", "far"), shown());
    }

    @Test
    void answeredCards_disappear() {
        finish(far, near, fan);
        viewModel.removeCard(fan);
        assertEquals(Arrays.asList("near", "far"), shown());
        viewModel.removeCard(near);
        viewModel.removeCard(far);
        viewModel.removeCard(far);
        assertEquals(Collections.emptyList(), shown());
        assertEquals(Resource.Status.SUCCESS, viewModel.getState().getValue().getStatus());
    }

    @Test
    void answeredCard_doesNotComeBackWithTheSameResults() {
        finish(near, far);
        viewModel.removeCard(near);
        finish(near, far);
        assertEquals(Collections.singletonList("far"), shown());
    }

    @Test
    void newSearch_canReturnThePersonAgain() {
        finish(near);
        viewModel.removeCard(near);
        found.setValue(Resource.loading(new ArrayList<>()));
        assertEquals(Resource.Status.LOADING, viewModel.getState().getValue().getStatus());
        finish(near);
        assertEquals(Collections.singletonList("near"), shown());
    }

    @Test
    void errorsAndMissingTags_areShown() {
        found.setValue(Resource.error("No internet", null));
        assertEquals(new CardsState(Resource.Status.ERROR, Collections.emptyList()), viewModel.getState().getValue());
        found.setValue(Resource.emptydata(new ArrayList<>()));
        assertEquals(new CardsState(Resource.Status.EMPTY, Collections.emptyList()), viewModel.getState().getValue());
    }

    @Test
    void newMatch_isShownUntilItIsClosed_andOnlyOnce() {
        Event<Card> event = new Event<>(near);
        matches.setValue(event);
        assertEquals(near, viewModel.getNewMatch().getValue());

        viewModel.closeNewMatch();
        matches.setValue(event);
        assertNull(viewModel.getNewMatch().getValue());
    }

    private void finish(Card... cards) {
        found.setValue(Resource.success(new ArrayList<>(Arrays.asList(cards))));
    }

    private List<String> shown() {
        return viewModel.getState().getValue().getCards().stream().map(Card::getUserId).collect(Collectors.toList());
    }

    private static Card card(String id, double distance, boolean likesMe) {
        return new Card(id, id, "default", Collections.emptyList(), "Female", "01/01/1990", "", Collections.emptyMap(),
                distance, "", likesMe, "");
    }
}
