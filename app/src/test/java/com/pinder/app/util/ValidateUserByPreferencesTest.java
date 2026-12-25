package com.pinder.app.util;

import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.DataSnapshot;
import com.pinder.app.models.Card;
import com.pinder.app.models.TagsObject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static com.pinder.app.util.ValidateUserByPreferences.validateUserByPreferences;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ValidateUserByPreferencesTest {
    private static final LatLng WARSAW = new LatLng(52.2224607, 20.9570382);
    private DataSnapshot user;
    private DataSnapshot dateTag;
    private ArrayList<TagsObject> myTags;
    private Map<String, String> myInfo;

    @BeforeEach
    void setup() {
        myTags = new ArrayList<>(Arrays.asList(
                new TagsObject("default", "Any", "18", "99", "1000"),
                new TagsObject("date", "Any", "18", "99", "1000")));
        myInfo = new HashMap<>();
        myInfo.put("sex", "Female");
        myInfo.put("age", "30");

        // A user in Gdynia, about 290 km from Warsaw
        DataSnapshot latitude = snapshot(54.4398);
        DataSnapshot longitude = snapshot(18.5466069);
        DataSnapshot locality = snapshot("Gdynia");
        DataSnapshot location = snapshot(null);
        when(location.child("latitude")).thenReturn(latitude);
        when(location.child("longitude")).thenReturn(longitude);
        when(location.child("locality")).thenReturn(locality);

        dateTag = tag("date", "Female", "18", "99", "1000");
        DataSnapshot musicTag = tag("music", "Any", "18", "99", "1000");
        DataSnapshot tags = snapshot(null);
        when(tags.getChildren()).thenReturn(Arrays.asList(dateTag, musicTag));
        DataSnapshot images = snapshot(null);
        when(images.getChildren()).thenReturn(Collections.emptyList());

        user = snapshot(null);
        when(user.getKey()).thenReturn("userId");
        addChild(user, "name", "Natalie");
        addChild(user, "dateOfBirth", "19/01/1997");
        addChild(user, "sex", "Female");
        addChild(user, "profileImageUrl", "https://example.com/photo.jpg");
        addChild(user, "description", "Hello");
        when(user.child("location")).thenReturn(location);
        when(user.child("tags")).thenReturn(tags);
        when(user.child("images")).thenReturn(images);
    }

    @Test
    void matchingUser_returnsCardWithOnlyMutualTags() {
        Card card = validate();

        assertNotNull(card);
        assertEquals("userId", card.getUserId());
        assertEquals("Natalie", card.getName());
        assertEquals("Gdynia", card.getLocation());
        assertEquals("#date ", card.getTags());
        assertEquals(Collections.singletonMap("date", true), card.getMutualTagsMap());
        assertEquals(290, card.getDistance(), 15);
        assertTrue(card.getLikesMe());
    }

    @Test
    void noMutualTags_returnsNull() {
        myTags.removeIf(tag -> tag.getTagName().equals("date"));
        assertNull(validate());
    }

    @Test
    void userLooksForAnotherGender_returnsNull() {
        addChild(dateTag, "gender", "Male");
        assertNull(validate());
    }

    @Test
    void iLookForAnotherGender_returnsNull() {
        myTags = new ArrayList<>(Collections.singletonList(new TagsObject("date", "Male", "18", "99", "1000")));
        assertNull(validate());
    }

    @Test
    void myAgeOutsideUsersRange_returnsNull() {
        addChild(dateTag, "maxAge", "29");
        assertNull(validate());
    }

    @Test
    void userTooFarForMe_returnsNull() {
        myTags = new ArrayList<>(Collections.singletonList(new TagsObject("date", "Any", "18", "99", "100")));
        assertNull(validate());
    }

    @Test
    void iAmTooFarForUser_returnsNull() {
        addChild(dateTag, "maxDistance", "100");
        assertNull(validate());
    }

    private Card validate() {
        return validateUserByPreferences(user, true, WARSAW, myTags, myInfo);
    }

    private static DataSnapshot tag(String name, String gender, String minAge, String maxAge, String maxDistance) {
        DataSnapshot tag = snapshot(null);
        when(tag.getKey()).thenReturn(name);
        addChild(tag, "gender", gender);
        addChild(tag, "minAge", minAge);
        addChild(tag, "maxAge", maxAge);
        addChild(tag, "maxDistance", maxDistance);
        return tag;
    }

    private static void addChild(DataSnapshot parent, String key, Object value) {
        DataSnapshot child = snapshot(value);
        when(parent.child(key)).thenReturn(child);
    }

    private static DataSnapshot snapshot(Object value) {
        DataSnapshot snapshot = mock(DataSnapshot.class);
        when(snapshot.getValue()).thenReturn(value);
        when(snapshot.exists()).thenReturn(value != null);
        return snapshot;
    }
}
