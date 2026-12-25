package com.pinder.app.persistance;

import com.google.firebase.messaging.FirebaseMessaging;
import com.pinder.app.FakeFirebase;
import com.pinder.app.FakePreferences;
import com.pinder.app.ui.dialogs.SharedPreferencesHelper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FirebaseNotificationsRepositoryTest {
    private final FakeFirebase firebase = new FakeFirebase("me");
    private final FakePreferences phone = new FakePreferences();
    private final FirebaseMessaging messaging = mock(FirebaseMessaging.class);
    private final FirebaseNotificationsRepository notifications =
            new FirebaseNotificationsRepository(phone.context, firebase.auth, firebase.database, messaging);

    @AfterEach
    void tearDown() {
        firebase.close();
    }

    @Test
    void token_isSavedForTheSignedInUser() {
        when(messaging.getToken()).thenAnswer(call -> FakeFirebase.done("token1"));
        notifications.register();

        assertEquals("token1", firebase.get("Tokens/me/token"));
        assertEquals("me", SharedPreferencesHelper.getCurrentUserID(phone.context));
    }

    @Test
    void withoutAUserOrAToken_nothingIsSaved() {
        when(messaging.getToken()).thenAnswer(call -> FakeFirebase.failed(new Exception()));
        notifications.register();
        firebase.auth.signOut();
        notifications.register();
        assertNull(firebase.get("Tokens"));
    }
}
