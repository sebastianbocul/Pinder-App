package com.pinder.app.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.PopularTagsObject;
import com.pinder.app.models.TagsObject;
import com.pinder.app.repository.PopularTagsRepository;
import com.pinder.app.repository.TagsRepository;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class TagsViewModelTest {
    private static final TagsObject BIKE = new TagsObject("bike", "Any", "18", "99", "100");
    private final MutableLiveData<Resource<List<TagsObject>>> loaded = new MutableLiveData<>();
    private final TagsRepository repository = mock(TagsRepository.class);
    private TagsViewModel viewModel;

    @BeforeEach
    void setup() {
        when(repository.getAllTags()).thenReturn(loaded);
        viewModel = new TagsViewModel(repository);
        viewModel.getTags().observeForever(tags -> {
        });
    }

    @Test
    void shownTags_doNotChangeTogetherWithTheRepository() {
        assertNull(viewModel.getTags().getValue());
        List<TagsObject> tags = new ArrayList<>(Collections.singletonList(BIKE));
        loaded.setValue(Resource.success(tags));
        tags.clear();
        assertEquals(Collections.singletonList(BIKE), viewModel.getTags().getValue());
    }

    @Test
    void newTag_isAdded() {
        viewModel.saveTag(null, BIKE);
        verify(repository).addTag(BIKE);
        verify(repository, never()).deleteTag(any());
    }

    @Test
    void renamedTag_replacesTheOldOne() {
        TagsObject renamed = new TagsObject("cycling", "Any", "18", "99", "100");
        viewModel.saveTag(BIKE, renamed);
        InOrder order = inOrder(repository);
        order.verify(repository).deleteTag(BIKE);
        order.verify(repository).addTag(renamed);
    }

    @Test
    void changedPreferences_areSavedInTheSameTag() {
        TagsObject changed = new TagsObject("bike", "Male", "18", "50", "100");
        viewModel.saveTag(BIKE, changed);
        verify(repository).addTag(changed);
        verify(repository, never()).deleteTag(any());
    }

    @Test
    void unchangedTag_isNotSaved() {
        viewModel.saveTag(BIKE, new TagsObject("bike", "Any", "18", "99", "100"));
        verify(repository, never()).addTag(any());
    }

    @Test
    void mostPopularTag_isFirst() {
        PopularTagsObject rare = new PopularTagsObject("rare", 9);
        PopularTagsObject popular = new PopularTagsObject("popular", 100);
        PopularTagsObject medium = new PopularTagsObject("medium", 20);
        PopularTagsRepository popularTags = mock(PopularTagsRepository.class);
        when(popularTags.getAllPopularTags()).thenReturn(new MutableLiveData<>(Resource.success(Arrays.asList(rare, popular, medium))));
        LiveData<List<PopularTagsObject>> shown = new PopularTagsViewModel(popularTags).getTags();
        shown.observeForever(tags -> {
        });
        assertEquals(Arrays.asList(popular, medium, rare), shown.getValue());
    }
}
