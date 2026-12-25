package com.pinder.app.persistance;

import com.pinder.app.FakeFirebase;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.UserProfile;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@ExtendWith(InstantExecutorExtension.class)
class UserProfileFirebaseSavingTest {
    private final FakeFirebase firebase = new FakeFirebase("me");
    private final UserProfileFirebase profiles = new UserProfileFirebase(firebase.reference(""), "me");

    @BeforeEach
    void setup() {
        firebase.set("Users/adam/name", "Adam");
        firebase.set("Users/adam/images/0/uri", "uri-a");
        firebase.set("Users/adam/images/1/uri", "uri-b");
        firebase.set("Users/adam/connections/matches/me/ChatId", "chat1");
        firebase.set("Users/me/connections/matches/adam/ChatId", "chat1");
        firebase.set("Users/me/connections/matches/adam/mutualTags/bike", true);
        firebase.set("Users/me/connections/yes/adam", true);
        firebase.set("Users/me/tags/music/gender", "Any");
        firebase.set("Chat/chat1/m1/text", "Hi");
        firebase.set("Chat/chat2/m1/text", "Other");
    }

    @AfterEach
    void tearDown() {
        firebase.close();
    }

    @Test
    void match_isShownWithImagesAndMutualTags() {
        UserProfile adam = profiles.getProfile("adam").getValue();
        assertEquals(Arrays.asList("uri-a", "uri-b"), adam.getImages());
        assertEquals(Collections.singletonList("bike"), adam.getTags());
        assertEquals(true, profiles.isMatch("adam").getValue());
        assertEquals(false, profiles.isMatch("ewa").getValue());
    }

    @Test
    void ownProfile_showsOwnTags() {
        assertEquals("me", profiles.getCurrentUserId());
        assertEquals(Collections.singletonList("music"), profiles.getProfile("me").getValue().getTags());
    }

    @Test
    void unmatching_removesOnlyThisChat_andHidesBothFromEachOther() {
        profiles.unmatch("adam");

        assertEquals(false, profiles.isMatch("adam").getValue());
        assertFalse(firebase.exists("Users/adam/connections/matches"));
        assertFalse(firebase.exists("Chat/chat1"));
        assertEquals("Other", firebase.get("Chat/chat2/m1/text"));
        assertEquals(true, firebase.get("Users/me/connections/nope/adam"));
        assertEquals(true, firebase.get("Users/adam/connections/nope/me"));
    }
}
