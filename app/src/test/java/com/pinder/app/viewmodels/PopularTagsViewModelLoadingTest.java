package com.pinder.app.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.pinder.app.AndroidVersion;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.PopularTagsObject;
import com.pinder.app.repository.PopularTagsRepository;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class PopularTagsViewModelLoadingTest {
    private final MutableLiveData<Resource<List<PopularTagsObject>>> loaded = new MutableLiveData<>();
    private LiveData<Resource<List<PopularTagsObject>>> shown;

    @BeforeEach
    void setup() {
        PopularTagsRepository repository = mock(PopularTagsRepository.class);
        when(repository.getAllPopularTags()).thenReturn(loaded);
        shown = new PopularTagsViewModel(repository).getAllPopularTags();
        shown.observeForever(resource -> {
        });
    }

    @AfterEach
    void tearDown() {
        AndroidVersion.set(0);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 36})
    void mostPopularTag_isFirst(int androidVersion) {
        AndroidVersion.set(androidVersion);
        loaded.setValue(Resource.success(new ArrayList<>(Arrays.asList(new PopularTagsObject("rare", 9),
                new PopularTagsObject("popular", 100), new PopularTagsObject("medium", 20)))));

        assertEquals(Arrays.asList("popular", "medium", "rare"),
                shown.getValue().data.stream().map(PopularTagsObject::getTagName).collect(Collectors.toList()));
    }

    @Test
    void error_isPassedOn() {
        Resource<List<PopularTagsObject>> error = Resource.error("No internet", null);
        loaded.setValue(error);
        assertSame(error, shown.getValue());
    }
}
