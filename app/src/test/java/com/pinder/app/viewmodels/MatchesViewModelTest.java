package com.pinder.app.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.MatchesObject;
import com.pinder.app.repository.MatchesRepository;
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
class MatchesViewModelTest {
    private final MutableLiveData<Resource<ArrayList<MatchesObject>>> loaded = new MutableLiveData<>();
    private MatchesViewModel viewModel;
    private LiveData<Resource<ArrayList<MatchesObject>>> shown;

    @BeforeEach
    void setup() {
        MatchesRepository repository = mock(MatchesRepository.class);
        when(repository.getMatches()).thenReturn(loaded);
        viewModel = new MatchesViewModel(repository);
        shown = viewModel.getOryginalMatches();
        shown.observeForever(resource -> {
        });
    }

    @Test
    void newestConversation_isFirst() {
        load();
        assertEquals(Arrays.asList("ewa", "ola", "adam"), ids(shown.getValue().data));
    }

    @Test
    void beforeMatchesAreLoaded_thereAreNone() {
        assertEquals(Collections.emptyList(), viewModel.getSortedMatches());
        assertEquals(Collections.emptyList(), viewModel.setTag("bike"));
    }

    @Test
    void chosenTag_leavesOnlyMatchesWithIt() {
        load();
        assertEquals(Arrays.asList("ewa", "adam"), ids(viewModel.setTag("bike")));
        assertEquals(Collections.singletonList("ola"), ids(viewModel.setTag("music")));
        assertEquals(Collections.emptyList(), ids(viewModel.setTag("unknown")));
        assertEquals("unknown", viewModel.tagLD.getValue());
    }

    @Test
    void tagAll_showsEveryoneAgain() {
        load();
        viewModel.setTag("music");
        assertEquals(Arrays.asList("ewa", "ola", "adam"), ids(viewModel.setTag("all")));
    }

    @Test
    void error_isPassedOn() {
        loaded.setValue(Resource.error("No internet", null));
        assertEquals("No internet", shown.getValue().message);
    }

    private void load() {
        loaded.setValue(Resource.success(new ArrayList<>(Arrays.asList(
                match("adam", "1", "bike"), match("ewa", "3", "bike"), match("ola", "2", "music")))));
    }

    private static MatchesObject match(String id, String sortId, String tag) {
        return new MatchesObject(id, id, "default", "Hi", true, sortId, new ArrayList<>(Collections.singletonList(tag)));
    }

    private static List<String> ids(List<MatchesObject> matches) {
        return matches.stream().map(MatchesObject::getUserId).collect(Collectors.toList());
    }
}
