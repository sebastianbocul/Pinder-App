package com.pinder.app.persistance;

import com.pinder.app.FakeFirebase;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.PopularTagsObject;
import com.pinder.app.models.TagsObject;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@ExtendWith(InstantExecutorExtension.class)
class TagsFirebaseTest {
    private static final TagsObject BIKE = new TagsObject("bike", "Any", "20", "30", "100");
    private final FakeFirebase firebase = new FakeFirebase("me");

    @BeforeEach
    void setup() {
        firebase.set("Users/me/tags/bike", saved("Any", "20", "30", "100"));
        firebase.set("Tags/bike/me", true);
    }

    @AfterEach
    void tearDown() {
        firebase.close();
    }

    @Test
    void savedTags_areLoaded() {
        assertEquals(Collections.singletonList(BIKE), shown(new TagsFirebase()));
    }

    @Test
    void addedTag_isSavedForMeAndInTheListOfTags() {
        TagsFirebase tags = new TagsFirebase();
        TagsObject music = new TagsObject("music", "Male", "18", "99", "50");
        tags.addTag(music);

        assertEquals(saved("Male", "18", "99", "50"), firebase.get("Users/me/tags/music"));
        assertEquals(true, firebase.get("Tags/music/me"));
        assertEquals(Arrays.asList(BIKE, music), shown(tags));
    }

    @Test
    void deletedTag_disappearsEverywhere_butOnlyForMe() {
        firebase.set("Tags/bike/adam", true);
        TagsFirebase tags = new TagsFirebase();
        tags.deleteTag(BIKE);

        assertFalse(firebase.exists("Users/me/tags/bike"));
        assertEquals(Collections.singletonMap("adam", true), firebase.get("Tags/bike"));
        assertEquals(Collections.emptyList(), shown(tags));
    }

    @Test
    void tagChangedOnAnotherPhone_isUpdated() {
        TagsFirebase tags = new TagsFirebase();
        firebase.set("Users/me/tags/bike", saved("Female", "25", "35", "10"));

        assertEquals(Collections.singletonList(new TagsObject("bike", "Female", "25", "35", "10")), shown(tags));
    }

    @Test
    void tagRemovedAndAddedOnAnotherPhone_isShownOnce() {
        TagsFirebase tags = new TagsFirebase();
        firebase.set("Users/me/tags/bike", null);
        assertEquals(Collections.emptyList(), shown(tags));

        firebase.set("Users/me/tags/bike", saved("Any", "20", "30", "100"));
        assertEquals(Collections.singletonList(BIKE), shown(tags));
    }

    @Test
    void withoutTags_theListIsEmpty_insteadOfLoadingForever() {
        firebase.set("Users/me/tags", null);
        assertEquals(Collections.emptyList(), shown(new TagsFirebase()));
    }

    @Test
    void tagWithoutUsers_isNotPopularAnyMore() {
        PopularTagsFirebase tags = new PopularTagsFirebase();
        firebase.set("Tags/bike", null);
        assertEquals(Collections.emptyMap(), popularity(tags));
    }

    @Test
    void popularTags_countTheirUsers_andFollowChanges() {
        firebase.set("Tags/music/adam", true);
        PopularTagsFirebase tags = new PopularTagsFirebase();
        assertEquals(popularity(1, 1), popularity(tags));

        firebase.set("Tags/bike/adam", true);
        assertEquals(popularity(2, 1), popularity(tags));
    }

    private static Map<String, Integer> popularity(int bike, int music) {
        Map<String, Integer> result = new HashMap<>();
        result.put("bike", bike);
        result.put("music", music);
        return result;
    }

    private static Map<String, Integer> popularity(PopularTagsFirebase tags) {
        return tags.getAllPopularTags().getValue().data.stream()
                .collect(Collectors.toMap(PopularTagsObject::getTagName, PopularTagsObject::getTagPopularity));
    }

    private static List<TagsObject> shown(TagsFirebase tags) {
        Resource<List<TagsObject>> resource = tags.getAllTags().getValue();
        assertEquals(Resource.Status.SUCCESS, resource.status);
        return resource.data;
    }

    private static Map<String, Object> saved(String gender, String minAge, String maxAge, String maxDistance) {
        Map<String, Object> tag = new HashMap<>();
        tag.put("gender", gender);
        tag.put("minAge", minAge);
        tag.put("maxAge", maxAge);
        tag.put("maxDistance", maxDistance);
        return tag;
    }
}
