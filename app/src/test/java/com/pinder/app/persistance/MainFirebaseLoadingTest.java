package com.pinder.app.persistance;

import android.preference.PreferenceManager;

import com.firebase.geofire.GeoFire;
import com.firebase.geofire.GeoLocation;
import com.firebase.geofire.GeoQuery;
import com.firebase.geofire.GeoQueryEventListener;
import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.messaging.FirebaseMessaging;
import com.pinder.app.FakeFirebase;
import com.pinder.app.FakePreferences;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.Card;
import com.pinder.app.ui.dialogs.SharedPreferencesHelper;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class MainFirebaseLoadingTest {
    private FakeFirebase firebase;
    private final FakePreferences phone = new FakePreferences();
    private final DeviceLocation deviceLocation = mock(DeviceLocation.class);
    private final MainFirebase main = new MainFirebase(phone.context, deviceLocation);
    private final List<Double> searchedDistances = new ArrayList<>();
    private boolean searchFails = false;
    private MockedStatic<PreferenceManager> preferences;
    private MockedConstruction<GeoFire> geoFire;

    @BeforeEach
    void setup() {
        firebase = new FakeFirebase("me");
        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
        preferences = mockStatic(PreferenceManager.class);
        preferences.when(() -> PreferenceManager.getDefaultSharedPreferences(any())).thenReturn(phone.preferences);
        // Everyone in the database is near
        geoFire = mockConstruction(GeoFire.class, (mock, call) -> {
            doAnswer(it -> {
                firebase.set("Geofire/" + it.getArgument(0) + "/l", location(it.getArgument(1)));
                return null;
            }).when(mock).setLocation(any(), any(), any());
            when(mock.queryAtLocation(any(), anyDouble())).thenAnswer(it -> {
                searchedDistances.add(it.getArgument(1));
                return everyone();
            });
        });
        phoneIsAt(new LatLng(52.23, 21.01));
        person("me", "Female");
    }

    @AfterEach
    void tearDown() {
        geoFire.close();
        preferences.close();
        RxJavaPlugins.reset();
        firebase.close();
    }

    @Test
    void peopleWithMyTag_areShown_andIAmNot() {
        person("adam", "Male");
        person("ewa", "Female");
        main.fetchDataOrUpdateLocationAndFetchData();

        assertEquals(Resource.Status.SUCCESS, main.getCardsArrayLD().getValue().status);
        assertEquals(new HashSet<>(Arrays.asList("adam", "ewa")), shown());
        assertEquals(Collections.singletonList(100.0), searchedDistances);
    }

    @Test
    void peopleISwipedAlready_areNotShown() {
        person("liked", "Male");
        firebase.set("Users/liked/connections/yes/me", true);
        person("disliked", "Male");
        firebase.set("Users/disliked/connections/nope/me", true);
        person("adam", "Male");
        main.fetchDataOrUpdateLocationAndFetchData();

        assertEquals(Collections.singleton("adam"), shown());
    }

    @Test
    void someoneWhoLikesMe_isShownOnce() {
        person("adam", "Male");
        firebase.set("Users/me/connections/yes/adam", true);
        main.fetchDataOrUpdateLocationAndFetchData();

        assertEquals(1, main.getCardsArrayLD().getValue().data.size());
        assertEquals(Collections.singleton("adam"), shown());
    }

    @Test
    void someoneWhoLikesMe_isHidden_whenMatchedOrDisliked() {
        person("matched", "Male");
        firebase.set("Users/me/connections/yes/matched", true);
        firebase.set("Users/me/connections/matches/matched/ChatId", "chat1");
        firebase.set("Users/matched/connections/yes/me", true);
        person("disliked", "Male");
        firebase.set("Users/me/connections/yes/disliked", true);
        firebase.set("Users/disliked/connections/nope/me", true);
        main.fetchDataOrUpdateLocationAndFetchData();

        assertEquals(Resource.Status.SUCCESS, main.getCardsArrayLD().getValue().status);
        assertEquals(Collections.emptySet(), shown());
    }

    @Test
    void withoutTags_thereIsNobodyToShow() {
        person("adam", "Male");
        firebase.set("Users/me/tags", null);
        main.fetchDataOrUpdateLocationAndFetchData();

        assertEquals(Resource.Status.EMPTY, main.getCardsArrayLD().getValue().status);
    }

    @Test
    void unchangedTags_doNotLoadPeopleAgain() {
        person("adam", "Male");
        main.fetchDataOrUpdateLocationAndFetchData();
        main.fetchDataOrUpdateLocationAndFetchData();
        assertEquals(1, searchedDistances.size());

        firebase.set("Users/me/tags/date/maxDistance", "200");
        main.fetchDataOrUpdateLocationAndFetchData();
        assertEquals(Arrays.asList(100.0, 200.0), searchedDistances);
    }

    @Test
    void myLocation_isSaved() {
        main.fetchDataOrUpdateLocationAndFetchData();

        assertEquals(52.23, firebase.get("Users/me/location/latitude"));
        assertEquals(21.01, firebase.get("Users/me/location/longitude"));
        assertEquals(Arrays.asList(52.23, 21.01), firebase.get("Geofire/me/l"));
    }

    @Test
    void unknownLocation_theLastOneIsUsed() {
        phoneIsAt(null);
        person("adam", "Male");
        main.fetchDataOrUpdateLocationAndFetchData();
        assertEquals(Collections.singleton("adam"), shown());
    }

    @Test
    void locationNeverKnown_nobodyIsSearchedFor() {
        phoneIsAt(null);
        firebase.set("Geofire/me", null);
        main.fetchDataOrUpdateLocationAndFetchData();

        assertNull(main.getCardsArrayLD().getValue());
        assertTrue(searchedDistances.isEmpty());
    }

    @Test
    void sorting_isReadFromThePhone_andThenFromTheDatabase() {
        firebase.set("Users/me/sortByDistance", true);
        main.fetchDataOrUpdateLocationAndFetchData();
        assertEquals("true", main.getSortByDistance());

        phone.values.put("sortByDistance", "false");
        main.fetchDataOrUpdateLocationAndFetchData();
        assertEquals("false", main.getSortByDistance());
    }

    @Test
    void like_isSavedAtTheOtherPerson() {
        main.like(card("adam"));

        assertEquals(true, firebase.get("Users/adam/connections/yes/me"));
        assertNull(main.getNewMatch().getValue());
        assertNull(firebase.get("ChatMembers"));
    }

    @Test
    void mutualLike_isAMatchForBoth() {
        firebase.set("Users/me/connections/yes/adam", true);
        Card adam = card("adam");
        main.like(adam);

        assertSame(adam, main.getNewMatch().getValue().getContentIfNotHandled());
        Object chatId = firebase.get("Users/me/connections/matches/adam/ChatId");
        assertEquals(chatId, firebase.get("Users/adam/connections/matches/me/ChatId"));
        assertEquals(true, firebase.get("Users/adam/connections/matches/me/mutualTags/date"));
        assertEquals(new HashSet<>(Arrays.asList("me", "adam")), ((Map<?, ?>) firebase.get("ChatMembers/" + chatId)).keySet());
    }

    @Test
    void dislike_isSavedAtTheOtherPerson() {
        main.dislike(card("adam"));
        assertEquals(true, firebase.get("Users/adam/connections/nope/me"));
    }

    @Test
    void notificationToken_isSavedForTheCurrentUser() {
        FirebaseMessaging messaging = mock(FirebaseMessaging.class);
        when(messaging.getToken()).thenAnswer(call -> FakeFirebase.done("token1"));
        try (MockedStatic<FirebaseMessaging> messagingStatic = mockStatic(FirebaseMessaging.class)) {
            messagingStatic.when(FirebaseMessaging::getInstance).thenReturn(messaging);
            main.checkUserStatus();
            main.updateToken();
        }

        assertEquals("token1", firebase.get("Tokens/me/token"));
        assertEquals("me", SharedPreferencesHelper.getCurrentUserID(phone.context));
    }

    @Test
    void nearbyPersonWhoCannotBeRead_isSkipped() {
        person("adam", "Male");
        person("ewa", "Female");
        firebase.denyReading("Users/ewa");
        main.fetchDataOrUpdateLocationAndFetchData();

        assertEquals(Resource.Status.SUCCESS, main.getCardsArrayLD().getValue().status);
        assertEquals(Collections.singleton("adam"), shown());
    }

    @Test
    void failedSearch_isReported() {
        searchFails = true;
        main.fetchDataOrUpdateLocationAndFetchData();
        assertEquals(Resource.Status.ERROR, main.getCardsArrayLD().getValue().status);
    }

    @Test
    void tagsThatCannotBeRead_startNoSearch() {
        firebase.denyReading("Users/me/tags");
        main.fetchDataOrUpdateLocationAndFetchData();

        assertNull(main.getCardsArrayLD().getValue());
        assertTrue(searchedDistances.isEmpty());
    }

    @Test
    void savedLocationThatCannotBeRead_startsNoSearch() {
        phoneIsAt(null);
        firebase.denyReading("Geofire/me");
        main.fetchDataOrUpdateLocationAndFetchData();
        assertTrue(searchedDistances.isEmpty());
    }

    @Test
    void likeThatCannotBeChecked_isNoMatch() {
        firebase.denyReading("Users/me/connections/yes/adam");
        main.like(card("adam"));

        assertEquals(true, firebase.get("Users/adam/connections/yes/me"));
        assertNull(main.getNewMatch().getValue());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Users/ewa", "Users/ewa/connections/nope/me"})
    void personWhoLikesMeAndCannotBeRead_isSkipped(String refusedPath) {
        person("adam", "Male");
        person("ewa", "Female");
        firebase.set("Users/me/connections/yes/ewa", true);
        firebase.denyReading(refusedPath);
        main.fetchDataOrUpdateLocationAndFetchData();

        assertEquals(Resource.Status.SUCCESS, main.getCardsArrayLD().getValue().status);
        assertTrue(shown().contains("adam"));
    }

    private void phoneIsAt(LatLng area) {
        doAnswer(call -> {
            call.<DeviceLocation.OnLocation>getArgument(0).onLocation(area, null);
            return null;
        }).when(deviceLocation).getLastLocation(any());
    }

    private void person(String id, String sex) {
        firebase.set("Users/" + id + "/name", id);
        firebase.set("Users/" + id + "/sex", sex);
        firebase.set("Users/" + id + "/dateOfBirth", "01/01/1995");
        firebase.set("Users/" + id + "/location/latitude", 52.2);
        firebase.set("Users/" + id + "/location/longitude", 21.0);
        firebase.set("Users/" + id + "/tags/date/gender", "Any");
        firebase.set("Users/" + id + "/tags/date/minAge", "18");
        firebase.set("Users/" + id + "/tags/date/maxAge", "99");
        firebase.set("Users/" + id + "/tags/date/maxDistance", "100");
        firebase.set("Geofire/" + id + "/l", Arrays.asList(52.2, 21.0));
    }

    private GeoQuery everyone() {
        GeoQuery query = mock(GeoQuery.class);
        doAnswer(call -> {
            GeoQueryEventListener listener = call.getArgument(0);
            if (searchFails) {
                listener.onGeoQueryError(mock(DatabaseError.class));
                return null;
            }
            ((Map<?, ?>) firebase.get("Geofire")).keySet().forEach(id -> listener.onKeyEntered((String) id, new GeoLocation(52.2, 21.0)));
            listener.onGeoQueryReady();
            return null;
        }).when(query).addGeoQueryEventListener(any());
        return query;
    }

    private static List<Double> location(GeoLocation location) {
        return Arrays.asList(location.latitude, location.longitude);
    }

    private Set<String> shown() {
        return main.getCardsArrayLD().getValue().data.stream().map(Card::getUserId).collect(Collectors.toSet());
    }

    private static Card card(String id) {
        return new Card(id, id, "default", Collections.emptyList(), "Male", "01/01/1995", "#date ",
                Collections.singletonMap("date", true), 1, "", true, "");
    }
}
