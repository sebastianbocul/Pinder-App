package com.pinder.app;

import com.google.firebase.auth.AuthCredential;
import com.pinder.app.cards.Card;
import com.pinder.app.cards.CardsRepository;
import com.pinder.app.cards.LikesRepository;
import com.pinder.app.cards.CardsViewModel;
import com.pinder.app.login.AuthRepository;
import com.pinder.app.login.AuthViewModel;
import com.pinder.app.login.NewUser;
import com.pinder.app.notifications.NotificationsRepository;
import com.pinder.app.settings.AccountRepository;
import com.pinder.app.settings.SettingsRepository;
import com.pinder.app.settings.SettingsViewModel;
import com.pinder.app.userprofile.UserProfileRepository;
import com.pinder.app.userprofile.UserProfileViewModel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Collections;

import static kotlinx.coroutines.flow.StateFlowKt.MutableStateFlow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Some methods of view models only pass the call on. These tests check that it reaches the right
 * method of the repository, with its arguments in the right order.
 */
@ExtendWith(MainDispatcherExtension.class)
class PassedOnCallsTest {
    @Test
    void auth() {
        AuthRepository repository = mock(AuthRepository.class);
        AuthViewModel viewModel = new AuthViewModel(repository);
        NewUser user = new NewUser("Ania", "Female", "14/05/1997");
        AuthCredential credential = mock(AuthCredential.class);

        when(repository.isSignedIn()).thenReturn(true);
        assertTrue(viewModel.isSignedIn());
        when(repository.getDisplayName()).thenReturn("Ania");
        assertEquals("Ania", viewModel.getDisplayName());
        viewModel.signIn(credential);
        verify(repository).signIn(credential);
        viewModel.checkProfile();
        verify(repository).checkProfile();
        viewModel.register("ania@example.com", "secret", user);
        verify(repository).register("ania@example.com", "secret", user);
        viewModel.createProfile(user);
        verify(repository).createProfile(user);
        viewModel.cancelRegistration();
        verify(repository).cancelRegistration();
    }

    @Test
    void main() {
        CardsRepository cards = mock(CardsRepository.class);
        LikesRepository likes = mock(LikesRepository.class);
        NotificationsRepository notifications = mock(NotificationsRepository.class);
        when(cards.getFoundCards()).thenReturn(MutableStateFlow(null));
        when(cards.getNearestFirst()).thenReturn(MutableStateFlow(false));
        when(likes.getNewMatch()).thenReturn(MutableStateFlow(null));
        CardsViewModel viewModel = new CardsViewModel(cards, likes, notifications);
        Card card = new Card("adam", "Adam", "default", Collections.emptyList(), "Male", "01/01/1990", "",
                Collections.emptyMap(), 1, "", false, "");

        viewModel.like(card);
        verify(likes).like(card);
        viewModel.dislike(card);
        verify(likes).dislike(card);
        viewModel.registerForNotifications();
        verify(notifications).register();
        viewModel.findPeople();
        // Mockito leaves out the continuation of suspend functions
        verify(cards).search(null);
    }

    @Test
    void settings() {
        SettingsRepository repository = mock(SettingsRepository.class);
        AccountRepository account = mock(AccountRepository.class);
        when(repository.getDate()).thenReturn(MutableStateFlow(null));
        when(repository.getShowMyLocation()).thenReturn(MutableStateFlow(null));
        when(repository.getSortByDistance()).thenReturn(MutableStateFlow(null));
        SettingsViewModel viewModel = new SettingsViewModel(repository, account);

        viewModel.setDate("14/05/1997");
        verify(repository).setDate("14/05/1997");
        viewModel.setShowMyLocation(true);
        verify(repository).setShowMyLocation(true);
        viewModel.deleteAccount();
        verify(account).delete();
        viewModel.closeAccountDeletionError();
        verify(account).closeDeletionError();
        viewModel.restartMatches();
        verify(repository).restartMatches();
        viewModel.signOut();
        verify(account).signOut();
        viewModel.addMissingGeofireLocations();
        verify(repository).addMissingGeofireLocations();
    }

    @Test
    void otherProfile() {
        UserProfileRepository repository = mock(UserProfileRepository.class);
        UserProfileViewModel viewModel = new UserProfileViewModel(repository);

        when(repository.getCurrentUserId()).thenReturn("me");
        assertEquals("me", viewModel.getCurrentUserId());
        viewModel.unmatch("adam");
        verify(repository).unmatch("adam");
    }
}
