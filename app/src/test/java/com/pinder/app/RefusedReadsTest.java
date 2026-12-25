package com.pinder.app;

import com.google.firebase.storage.FirebaseStorage;
import com.pinder.app.common.SharedPreferencesHelper;
import com.pinder.app.matches.FirebaseMatchesRepository;
import com.pinder.app.profile.FirebaseProfileRepository;
import com.pinder.app.settings.FirebaseSettingsRepository;
import com.pinder.app.tags.FirebasePopularTagsRepository;
import com.pinder.app.tags.FirebaseTagsRepository;
import com.pinder.app.userprofile.FirebaseUserProfileRepository;
import com.pinder.app.userprofile.UserProfile;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import kotlinx.coroutines.flow.StateFlow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;

/**
 * When Firebase refuses to read something, the app keeps working and saved data is not changed.
 */
class RefusedReadsTest {
    private final FakeFirebase firebase = new FakeFirebase("me");
    private final FakePreferences phone = new FakePreferences();
    private Object saved;

    @BeforeEach
    void setup() {
        firebase.set("Users/me/name", "Ania");
        firebase.set("Users/me/dateOfBirth", "14/05/1997");
        firebase.set("Users/me/images/0/uri", "uri-a");
        firebase.set("Users/me/images/0/name", "a");
        firebase.set("Users/me/tags/bike/gender", "Any");
        firebase.set("Users/me/connections/matches/adam/ChatId", "chat1");
        firebase.set("Users/adam/name", "Adam");
        firebase.set("Tags/bike/me", true);
        firebase.set("Geofire/adam/g", "u5");
        saved = firebase.get("");
    }

    @AfterEach
    void tearDown() {
        assertEquals(saved, firebase.get(""));
        firebase.close();
    }

    @Test
    void settings_stayEmpty_andAreNotReplacedWithDefaults() {
        firebase.denyReading("Users/me");
        FirebaseSettingsRepository settings = new FirebaseSettingsRepository(firebase.auth, firebase.database);

        assertNull(settings.getDate().getValue());
    }

    @Test
    void restartingMatches_changesNothing() {
        FirebaseSettingsRepository settings = new FirebaseSettingsRepository(firebase.auth, firebase.database);
        saved = firebase.get("");
        firebase.denyReading("Geofire");
        settings.restartMatches();
        firebase.denyReading("Users");
        settings.addMissingGeofireLocations();
    }

    @Test
    void profile_staysEmpty_andImagesAreNotLost() {
        firebase.denyReading("Users/me");
        FirebaseProfileRepository profile = new FirebaseProfileRepository(phone.context, firebase.auth, firebase.database, mock(FirebaseStorage.class));
        profile.loadImages();
        profile.setDefault();

        assertNull(profile.getName().getValue());
        assertNull(profile.getImages().getValue());
        assertNull(profile.getMessage().getValue());
    }

    @Test
    void tags_stayEmpty() {
        firebase.denyReading("Users/me/tags");
        firebase.denyReading("Tags");

        assertNull(new FirebaseTagsRepository(firebase.auth, firebase.database).getAllTags().getValue());
        assertNull(new FirebasePopularTagsRepository(firebase.database).getAllPopularTags().getValue());
    }

    @Test
    void matches_stayEmpty() {
        firebase.denyReading("Users/me");
        FirebaseMatchesRepository matches = new FirebaseMatchesRepository(phone.context, firebase.auth, firebase.database);

        assertNull(matches.getMatches().getValue());
        assertEquals("default", SharedPreferencesHelper.getCurrentProfilePicture(phone.context));
    }

    @Test
    void matchWhoCannotBeRead_isNotShown() {
        firebase.denyReading("Users/adam");
        FirebaseMatchesRepository matches = new FirebaseMatchesRepository(phone.context, firebase.auth, firebase.database);

        assertEquals(Collections.emptyList(), matches.getMatches().getValue());
    }

    @Test
    void matchWithoutAName_isShownWithoutIt() {
        firebase.set("Users/adam", Collections.singletonMap("sex", "Male"));
        saved = firebase.get("");
        FirebaseMatchesRepository matches = new FirebaseMatchesRepository(phone.context, firebase.auth, firebase.database);

        assertEquals("", matches.getMatches().getValue().get(0).getName());
        assertEquals("", matches.getMatches().getValue().get(0).getProfileImageUrl());
    }

    @Test
    void otherUsersProfile_isShownWithWhatCouldBeRead() {
        firebase.denyReading("Users/adam/images");
        firebase.denyReading("Users/me/connections/matches/adam/mutualTags");
        firebase.denyReading("Users/adam/location");
        FirebaseUserProfileRepository profiles = new FirebaseUserProfileRepository(firebase.database, "me");
        StateFlow<UserProfile> profile = profiles.getProfile("adam");

        assertEquals("Adam", profile.getValue().getName());
        assertEquals(Collections.emptyList(), profile.getValue().getImages());
        assertEquals(Collections.emptyList(), profile.getValue().getTags());
        assertNull(profile.getValue().getDistance());
    }

    @Test
    void matchThatCannotBeRead_countsAsNone() {
        firebase.denyReading("Users/me/connections");
        FirebaseUserProfileRepository profiles = new FirebaseUserProfileRepository(firebase.database, "me");
        assertEquals(false, profiles.isMatch("adam").getValue());
    }
}
