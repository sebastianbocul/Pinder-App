package com.pinder.app.persistance;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.pinder.app.FakeFirebase;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.NewUser;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class AuthFirebaseSignInTest {
    private static final NewUser ANIA = new NewUser("Ania", "Female", "14/05/1997");
    private final FakeFirebase firebase = new FakeFirebase("me");
    private final AuthCredential credential = mock(AuthCredential.class);
    private final AuthFirebase auth = new AuthFirebase();

    @AfterEach
    void tearDown() {
        firebase.close();
    }

    @Test
    void signIn_tellsWhetherThereIsAProfile() {
        when(firebase.auth.signInWithCredential(credential)).thenAnswer(call -> FakeFirebase.done(mock(AuthResult.class)));

        auth.signIn(credential);
        check(auth.getSignInResult().getValue().getContentIfNotHandled(), Resource.Status.SUCCESS, false, null);

        firebase.set("Users/me/name", "Ania");
        auth.signIn(credential);
        check(auth.getSignInResult().getValue().getContentIfNotHandled(), Resource.Status.SUCCESS, true, null);
    }

    @Test
    void failedSignIn_isReported() {
        when(firebase.auth.signInWithCredential(credential)).thenAnswer(call -> FakeFirebase.failed(new Exception()));
        auth.signIn(credential);
        check(auth.getSignInResult().getValue().getContentIfNotHandled(), Resource.Status.ERROR, null, "Authentication failed.");
    }

    @Test
    void profileThatCannotBeRead_isReported_andCanBeCheckedAgain() {
        firebase.denyReading("Users/me");
        auth.checkProfile();
        check(auth.getSignInResult().getValue().getContentIfNotHandled(), Resource.Status.ERROR, null, "Something went wrong. Please try again");
        auth.checkProfile();
        assertEquals(Resource.Status.ERROR, auth.getSignInResult().getValue().getContentIfNotHandled().status);
    }

    @Test
    void startOfTheApp_checksTheProfile() {
        assertTrue(auth.isSignedIn());
        auth.checkProfile();
        check(auth.getSignInResult().getValue().getContentIfNotHandled(), Resource.Status.SUCCESS, false, null);
        firebase.set("Users/me/name", "Ania");
        auth.checkProfile();
        check(auth.getSignInResult().getValue().getContentIfNotHandled(), Resource.Status.SUCCESS, true, null);
    }

    @Test
    void registration_createsTheAccountAndTheProfile() {
        when(firebase.auth.createUserWithEmailAndPassword("ania@example.com", "secret"))
                .thenAnswer(call -> FakeFirebase.done(mock(AuthResult.class)));
        auth.register("ania@example.com", "secret", ANIA);

        check(auth.getRegistrationResult().getValue().getContentIfNotHandled(), Resource.Status.SUCCESS, true, null);
        assertEquals("Ania", firebase.get("Users/me/name"));
        assertEquals("default", firebase.get("Users/me/profileImageUrl"));
        assertEquals(true, firebase.get("Tags/default/me"));
    }

    @Test
    void refusedAccount_leavesNoProfile() {
        when(firebase.auth.createUserWithEmailAndPassword("ania@example.com", "secret"))
                .thenAnswer(call -> FakeFirebase.failed(new FirebaseNetworkException("offline")));
        auth.register("ania@example.com", "secret", ANIA);

        check(auth.getRegistrationResult().getValue().getContentIfNotHandled(), Resource.Status.ERROR, null, "No internet connection");
        assertFalse(firebase.exists("Users/me"));
    }

    @Test
    void profileThatCannotBeSaved_isReported() {
        firebase.denyWriting();
        auth.createProfile(ANIA);
        check(auth.getRegistrationResult().getValue().getContentIfNotHandled(), Resource.Status.ERROR, null, "Registration failed. Please try again");
    }

    @Test
    void profileWithoutAnAccount_isNotCreated() {
        firebase.auth.signOut();
        auth.createProfile(ANIA);

        assertEquals(Resource.Status.ERROR, auth.getRegistrationResult().getValue().getContentIfNotHandled().status);
        assertNull(firebase.get(""));
    }

    @Test
    void cancelledRegistration_removesTheAccount() {
        auth.cancelRegistration();
        verify(firebase.user).delete();
        assertFalse(auth.isSignedIn());
    }

    private static void check(Resource<Boolean> result, Resource.Status status, Boolean data, String message) {
        assertEquals(status, result.status);
        assertEquals(data, result.data);
        assertEquals(message, result.message);
    }
}
