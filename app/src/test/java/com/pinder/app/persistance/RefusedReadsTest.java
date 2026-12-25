package com.pinder.app.persistance;

import androidx.lifecycle.LiveData;

import com.pinder.app.FakeFirebase;
import com.pinder.app.FakePreferences;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.UserProfile;
import com.pinder.app.ui.dialogs.SharedPreferencesHelper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * When Firebase refuses to read something, the app keeps working and saved data is not changed.
 */
@ExtendWith(InstantExecutorExtension.class)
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
        SettingsFirebase settings = new SettingsFirebase();

        assertNull(settings.getDate().getValue());
        settings.updateMyDb(true, 0);
    }

    @Test
    void restartingMatches_changesNothing() {
        SettingsFirebase settings = new SettingsFirebase();
        saved = firebase.get("");
        firebase.denyReading("Geofire");
        settings.restartMatches();
        firebase.denyReading("Users");
        settings.addMissingGeofireLocations();
    }

    @Test
    void profile_staysEmpty_andImagesAreNotLost() {
        firebase.denyReading("Users/me");
        ProfileFirebase profile = new ProfileFirebase(phone.context);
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

        assertNull(new TagsFirebase().getAllTags().getValue());
        assertNull(new PopularTagsFirebase().getAllPopularTags().getValue());
    }

    @Test
    void matches_stayEmpty() {
        firebase.denyReading("Users/me");
        MatchesFirebase matches = new MatchesFirebase(phone.context);

        assertNull(matches.getOryginalMatches().getValue());
        assertNull(matches.getTags().getValue());
        assertEquals("default", SharedPreferencesHelper.getCurrentProfilePicture(phone.context));
    }

    @Test
    void matchWhoCannotBeRead_isNotShown() {
        firebase.denyReading("Users/adam");
        firebase.denyReading("Users/me/connections/matches/adam/mutualTags");
        MatchesFirebase matches = new MatchesFirebase(phone.context);

        assertNull(matches.getOryginalMatches().getValue());
        assertNull(matches.getTags().getValue());
    }

    @Test
    void matchWithoutAName_isShownWithoutIt() {
        firebase.set("Users/adam", Collections.singletonMap("sex", "Male"));
        saved = firebase.get("");
        MatchesFirebase matches = new MatchesFirebase(phone.context);

        assertEquals("", matches.getOryginalMatches().getValue().data.get(0).getName());
        assertEquals("", matches.getOryginalMatches().getValue().data.get(0).getProfileImageUrl());
    }

    @Test
    void otherUsersProfile_isShownWithWhatCouldBeRead() {
        firebase.denyReading("Users/adam/images");
        firebase.denyReading("Users/me/connections/matches/adam/mutualTags");
        firebase.denyReading("Users/adam/location");
        UserProfileFirebase profiles = new UserProfileFirebase(firebase.reference(""), "me");
        LiveData<UserProfile> profile = profiles.getProfile("adam");

        assertEquals("Adam", profile.getValue().getName());
        assertEquals(Collections.emptyList(), profile.getValue().getImages());
        assertEquals(Collections.emptyList(), profile.getValue().getTags());
        assertNull(profile.getValue().getDistance());
    }

    @Test
    void matchThatCannotBeRead_countsAsNone() {
        firebase.denyReading("Users/me/connections");
        UserProfileFirebase profiles = new UserProfileFirebase(firebase.reference(""), "me");
        assertEquals(false, profiles.isMatch("adam").getValue());
    }
}
