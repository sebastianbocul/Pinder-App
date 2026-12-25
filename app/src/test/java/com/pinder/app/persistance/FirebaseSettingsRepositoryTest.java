package com.pinder.app.persistance;

import com.firebase.geofire.GeoFire;
import com.pinder.app.FakeFirebase;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

class FirebaseSettingsRepositoryTest {
    private final FakeFirebase firebase = new FakeFirebase("me");

    @BeforeEach
    void setup() {
        firebase.set("Users/me/dateOfBirth", "14/05/1997");
        firebase.set("Users/me/showMyLocation", true);
        firebase.set("Users/me/sortByDistance", false);
    }

    @AfterEach
    void tearDown() {
        firebase.close();
    }

    @Test
    void savedSettings_areLoaded() {
        FirebaseSettingsRepository settings = new FirebaseSettingsRepository(firebase.auth, firebase.database);

        assertEquals("14/05/1997", settings.getDate().getValue().data);
        assertEquals(true, settings.getShowMyLocation().getValue().data);
        assertEquals(false, settings.getSortByDistance().getValue().data);
    }

    @Test
    void missingSettings_getDefaultValues() {
        firebase.set("Users/me", Collections.singletonMap("name", "Ania"));
        FirebaseSettingsRepository settings = new FirebaseSettingsRepository(firebase.auth, firebase.database);

        assertEquals("01/01/2000", settings.getDate().getValue().data);
        assertEquals(false, settings.getShowMyLocation().getValue().data);
        assertEquals("01/01/2000", firebase.get("Users/me/dateOfBirth"));
        assertEquals(false, firebase.get("Users/me/showMyLocation"));
        assertEquals(false, firebase.get("Users/me/sortByDistance"));
    }

    @Test
    void changes_areShownAndSavedAtOnce() {
        FirebaseSettingsRepository settings = new FirebaseSettingsRepository(firebase.auth, firebase.database);
        settings.setDate("01/02/1990");
        settings.setShowMyLocation(false);
        settings.setSortByDistance(true);

        assertEquals("01/02/1990", settings.getDate().getValue().data);
        assertEquals(false, settings.getShowMyLocation().getValue().data);
        assertEquals(true, settings.getSortByDistance().getValue().data);
        assertEquals("01/02/1990", firebase.get("Users/me/dateOfBirth"));
        assertEquals(false, firebase.get("Users/me/showMyLocation"));
        assertEquals(true, firebase.get("Users/me/sortByDistance"));
    }

    @Test
    void restartedMatches_areRemovedOnBothSides() {
        firebase.set("Geofire/me/g", "u5");
        firebase.set("Geofire/adam/g", "u5");
        firebase.set("Users/me/connections/matches/adam/ChatId", "chat1");
        firebase.set("Users/me/connections/yes/adam", true);
        firebase.set("Users/adam/connections/matches/me/ChatId", "chat1");
        firebase.set("Users/adam/connections/yes/me", true);
        firebase.set("Users/adam/connections/nope/me", true);
        firebase.set("Users/adam/connections/nope/ewa", true);
        new FirebaseSettingsRepository(firebase.auth, firebase.database).restartMatches();

        assertNull(firebase.get("Users/me/connections/matches"));
        // Whom Adam likes is Adam's decision
        assertEquals(true, firebase.get("Users/me/connections/yes/adam"));
        assertEquals(Collections.singletonMap("nope", Collections.singletonMap("ewa", true)), firebase.get("Users/adam/connections"));
    }

    @Test
    void missingSearchLocations_areAdded() {
        firebase.set("Users/adam/location/latitude", 52.2224607);
        firebase.set("Users/adam/location/longitude", 20.9570382);
        firebase.set("Users/ewa/location/latitude", 54.0);
        firebase.set("Users/ewa/location/longitude", 18.0);
        firebase.set("Geofire/ewa/g", "u5");
        List<String> added = new ArrayList<>();
        try (MockedConstruction<GeoFire> ignored = mockConstruction(GeoFire.class, (geoFire, call) ->
                doAnswer(it -> added.add(it.getArgument(0) + " " + it.getArgument(1))).when(geoFire).setLocation(any(), any(), any()))) {
            new FirebaseSettingsRepository(firebase.auth, firebase.database).addMissingGeofireLocations();
        }

        assertEquals(1, added.size());
        assertTrue(added.get(0).startsWith("adam ") && added.get(0).contains("52.22, 20.96"), added.get(0));
    }
}
