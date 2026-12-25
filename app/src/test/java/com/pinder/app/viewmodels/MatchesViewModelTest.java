package com.pinder.app.viewmodels;

import com.pinder.app.MainDispatcherExtension;
import com.pinder.app.models.MatchesObject;
import com.pinder.app.repository.MatchesRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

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
class MatchesViewModelTest {
    private final MutableStateFlow<List<MatchesObject>> loaded = MutableStateFlow(null);
    private MatchesViewModel viewModel;

    @BeforeEach
    void setup() {
        MatchesRepository repository = mock(MatchesRepository.class);
        when(repository.getMatches()).thenReturn(loaded);
        viewModel = new MatchesViewModel(repository);
        show(viewModel.getState());
    }

    @Test
    void newestConversation_isFirst() {
        load();
        assertEquals(Arrays.asList("ewa", "ola", "adam"), shown());
    }

    @Test
    void beforeMatchesAreLoaded_thereIsNoState() {
        assertNull(viewModel.getState().getValue());
        viewModel.chooseTag("bike");
        assertNull(viewModel.getState().getValue());
    }

    @Test
    void withoutMatches_theStateIsEmpty() {
        loaded.setValue(Collections.emptyList());
        assertEquals(new MatchesState(Collections.emptyList(), null, Collections.emptyList()), viewModel.getState().getValue());
    }

    @Test
    void tagsOfAllMatches_areSortedAndNotRepeated() {
        load();
        assertEquals(Arrays.asList("bike", "music"), viewModel.getState().getValue().getTags());
        viewModel.chooseTag("music");
        assertEquals(Arrays.asList("bike", "music"), viewModel.getState().getValue().getTags());
    }

    @Test
    void chosenTag_leavesOnlyMatchesWithIt() {
        load();
        viewModel.chooseTag("bike");
        assertEquals(Arrays.asList("ewa", "adam"), shown());
        viewModel.chooseTag("music");
        assertEquals(Collections.singletonList("ola"), shown());
        assertEquals("music", viewModel.getState().getValue().getChosenTag());

        viewModel.chooseTag(null);
        assertEquals(Arrays.asList("ewa", "ola", "adam"), shown());
    }

    @Test
    void chosenTag_isKeptWhenAMessageComes() {
        load();
        viewModel.chooseTag("bike");
        loaded.setValue(Arrays.asList(match("adam", "4", "bike"), match("ewa", "3", "bike"), match("ola", "2", "music")));
        assertEquals(Arrays.asList("adam", "ewa"), shown());
    }

    @Test
    void whenTheLastMatchWithTheChosenTagDisappears_allAreShown() {
        load();
        viewModel.chooseTag("music");
        loaded.setValue(Collections.singletonList(match("adam", "1", "bike")));

        assertNull(viewModel.getState().getValue().getChosenTag());
        assertEquals(Collections.singletonList("adam"), shown());
    }

    private void load() {
        loaded.setValue(Arrays.asList(match("adam", "1", "bike"), match("ewa", "3", "bike"), match("ola", "2", "music")));
    }

    private List<String> shown() {
        return viewModel.getState().getValue().getMatches().stream().map(MatchesObject::getUserId).collect(Collectors.toList());
    }

    private static MatchesObject match(String id, String sortId, String tag) {
        return new MatchesObject(id, id, "default", "Hi", true, sortId, Collections.singletonList(tag));
    }
}
