package com.pinder.app.persistance;

import com.google.firebase.auth.GetTokenResult;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.ListResult;
import com.google.firebase.storage.StorageReference;
import com.pinder.app.FakeFirebase;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FirebaseAccountRepositoryTest {
    private final FakeFirebase firebase = new FakeFirebase("me");
    private final StorageReference image = mock(StorageReference.class);
    private final FirebaseStorage storage = mock(FirebaseStorage.class);
    private final FirebaseAccountRepository account = new FirebaseAccountRepository(firebase.auth, firebase.database, storage);

    @BeforeEach
    void setup() {
        firebase.set("Users/me/dateOfBirth", "14/05/1997");
        firebase.set("Users/me/tags/bike/gender", "Any");
        firebase.set("Tags/bike/me", true);

        when(image.child(anyString())).thenReturn(image);
        when(image.delete()).thenAnswer(call -> FakeFirebase.done(null));
        ListResult images = mock(ListResult.class);
        when(images.getItems()).thenReturn(Collections.singletonList(image));
        when(image.listAll()).thenAnswer(call -> FakeFirebase.done(images));
        when(storage.getReference()).thenReturn(image);
    }

    @AfterEach
    void tearDown() {
        firebase.close();
    }

    @Test
    void deletedAccount_leavesNothingBehind() {
        firebase.set("Users/me/connections/matches/adam/ChatId", "chat1");
        firebase.set("Users/adam/connections/matches/me/ChatId", "chat1");
        firebase.set("Users/adam/name", "Adam");
        firebase.set("Chat/chat1/m1/text", "Hi");
        signedInSecondsAgo(10);
        when(firebase.user.delete()).thenAnswer(call -> FakeFirebase.done(null));
        account.delete();

        assertEquals(Resource.Status.SUCCESS, account.getDeletion().getValue().status);
        assertEquals(true, account.getDeletion().getValue().data);
        assertEquals(Collections.singletonMap("Users", Collections.singletonMap("adam", Collections.singletonMap("name", "Adam"))), firebase.get(""));
        verify(image).delete();
        verify(firebase.user).delete();
    }

    @Test
    void afterAnOldSignIn_theAccountIsNotTouched() {
        signedInSecondsAgo(3600);
        account.delete();

        assertEquals(Resource.Status.ERROR, account.getDeletion().getValue().status);
        assertEquals("Due to safety reasons please re-login and try again", account.getDeletion().getValue().message);
        assertTrue(firebase.exists("Users/me"));
        account.closeDeletionError();
        assertNull(account.getDeletion().getValue());
        verify(image, never()).delete();
        verify(firebase.user, never()).delete();
    }

    @Test
    void whenDataCannotBeDeleted_theAccountStays() {
        signedInSecondsAgo(10);
        firebase.denyWriting();
        account.delete();

        assertEquals("Account could not be deleted. Check your internet connection and try again", account.getDeletion().getValue().message);
        verify(firebase.user, never()).delete();
    }

    @Test
    void signOut_endsTheSession() {
        account.signOut();
        assertNull(firebase.auth.getCurrentUser());
        assertTrue(firebase.exists("Users/me"));
    }

    @Test
    void deletingAccount_removesEverythingAboutTheUser() {
        Map<String, Object> updates = FirebaseAccountRepository.deletionUpdates("me",
                Arrays.asList("default", "bike"), Collections.singletonMap("adam", "chat1"));

        assertEquals(new HashSet<>(Arrays.asList(
                "Users/me", "Geofire/me", "Tokens/me", "Tags/default/me", "Tags/bike/me",
                "Users/adam/connections/matches/me", "Users/adam/connections/yes/me", "Chat/chat1", "ChatMembers/chat1")), updates.keySet());
        assertEquals(Collections.singleton(null), new HashSet<>(updates.values()));
    }

    @Test
    void deletingAccount_withBrokenMatch_neverTouchesAllChats() {
        Map<String, String> chatIds = new HashMap<>();
        chatIds.put("adam", null);

        assertTrue(FirebaseAccountRepository.deletionUpdates("me", Collections.emptyList(), chatIds).keySet().stream()
                .noneMatch(path -> path.startsWith("Chat")));
    }

    @Test
    void signIn_isRecentForFourMinutes() {
        assertTrue(FirebaseAccountRepository.isSignInRecent(1000, 1000));
        assertTrue(FirebaseAccountRepository.isSignInRecent(1000, 1239));
        assertFalse(FirebaseAccountRepository.isSignInRecent(1000, 1240));
    }

    private void signedInSecondsAgo(long seconds) {
        GetTokenResult token = mock(GetTokenResult.class);
        when(token.getAuthTimestamp()).thenReturn(100000 - seconds);
        when(token.getIssuedAtTimestamp()).thenReturn(100000L);
        when(firebase.user.getIdToken(true)).thenAnswer(call -> FakeFirebase.done(token));
    }
}
