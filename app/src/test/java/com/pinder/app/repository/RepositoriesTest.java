package com.pinder.app.repository;

import android.net.Uri;

import com.google.firebase.auth.AuthCredential;
import com.pinder.app.MainDispatcherExtension;
import com.pinder.app.models.Card;
import com.pinder.app.models.NewUser;
import com.pinder.app.models.TagsObject;
import com.pinder.app.persistance.AuthFirebase;
import com.pinder.app.persistance.ChatFirebase;
import com.pinder.app.persistance.MainFirebase;
import com.pinder.app.persistance.MapFirebase;
import com.pinder.app.persistance.MatchesFirebase;
import com.pinder.app.persistance.PopularTagsFirebase;
import com.pinder.app.persistance.ProfileFirebase;
import com.pinder.app.persistance.ReportFirebase;
import com.pinder.app.persistance.SettingsFirebase;
import com.pinder.app.persistance.TagsFirebase;
import com.pinder.app.persistance.UserProfileFirebase;
import com.pinder.app.viewmodels.AuthViewModel;
import com.pinder.app.viewmodels.MainViewModel;
import com.pinder.app.viewmodels.SettingsViewModel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Collections;
import java.util.function.Supplier;

import static kotlinx.coroutines.flow.StateFlowKt.MutableStateFlow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Repositories and most view models only pass calls on. These tests check that each call reaches
 * the right method, with its arguments in the right order.
 */
@ExtendWith(MainDispatcherExtension.class)
class RepositoriesTest {
    @Test
    void auth() {
        AuthFirebase firebase = mock(AuthFirebase.class);
        AuthViewModel viewModel = new AuthViewModel(new AuthRepository(firebase));
        NewUser user = new NewUser("Ania", "Female", "14/05/1997");
        AuthCredential credential = mock(AuthCredential.class);

        returnsTheSame(MutableStateFlow(null), firebase::getSignInResult, viewModel::getSignInResult);
        returnsTheSame(MutableStateFlow(null), firebase::getRegistrationResult, viewModel::getRegistrationResult);
        when(firebase.isSignedIn()).thenReturn(true);
        assertTrue(viewModel.isSignedIn());
        when(firebase.getDisplayName()).thenReturn("Ania");
        assertEquals("Ania", viewModel.getDisplayName());
        viewModel.signIn(credential);
        verify(firebase).signIn(credential);
        viewModel.checkProfile();
        verify(firebase).checkProfile();
        viewModel.register("ania@example.com", "secret", user);
        verify(firebase).register("ania@example.com", "secret", user);
        viewModel.createProfile(user);
        verify(firebase).createProfile(user);
        viewModel.cancelRegistration();
        verify(firebase).cancelRegistration();
    }

    @Test
    void chat() {
        ChatFirebase firebase = mock(ChatFirebase.class);
        ChatRepository repository = new ChatRepository(firebase);

        returnsTheSame(MutableStateFlow(null), () -> firebase.getMessages("adam", "theirs", "mine"),
                () -> repository.getMessages("adam", "theirs", "mine"));
        repository.sendMessage("Hi");
        verify(firebase).sendMessage("Hi");
    }

    @Test
    void main() {
        MainFirebase firebase = mock(MainFirebase.class);
        MainRepository repository = new MainRepository(firebase);
        Card card = new Card("adam", "Adam", "default", Collections.emptyList(), "Male", "01/01/1990", "",
                Collections.emptyMap(), 1, "", false, "");

        returnsTheSame(MutableStateFlow(null), firebase::getFoundCards, repository::getFoundCards);
        returnsTheSame(MutableStateFlow(null), firebase::getNewMatch, repository::getNewMatch);
        when(firebase.getSortByDistance()).thenReturn("true");
        assertEquals("true", repository.getSortByDistanceString());
        MainViewModel viewModel = new MainViewModel(repository);
        viewModel.like(card);
        verify(firebase).like(card);
        viewModel.dislike(card);
        verify(firebase).dislike(card);
        viewModel.updateToken();
        verify(firebase).updateToken();
        viewModel.checkUserStatus();
        verify(firebase).checkUserStatus();
        viewModel.fetchDataOrUpdateLocationAndFetchData();
        verify(firebase).fetchDataOrUpdateLocationAndFetchData();
    }

    @Test
    void mapAndMatches() {
        MapFirebase mapFirebase = mock(MapFirebase.class);
        MapRepository mapRepository = new MapRepository(mapFirebase);
        returnsTheSame(MutableStateFlow(null), mapFirebase::getCurrentUser, mapRepository::getCurrentUser);
        returnsTheSame(MutableStateFlow(null), mapFirebase::getMatches, mapRepository::getMatches);
        mapRepository.start();
        verify(mapFirebase).start();

        MatchesFirebase matchesFirebase = mock(MatchesFirebase.class);
        MatchesRepository matchesRepository = new MatchesRepository(matchesFirebase);
        returnsTheSame(MutableStateFlow(null), matchesFirebase::getMatches, matchesRepository::getMatches);
    }

    @Test
    void profile() {
        ProfileFirebase firebase = mock(ProfileFirebase.class);
        ProfileRepository repository = new ProfileRepository(firebase);
        Uri picture = mock(Uri.class);

        returnsTheSame(MutableStateFlow(null), firebase::getName, repository::getName);
        returnsTheSame(MutableStateFlow(null), firebase::getDescription, repository::getDescription);
        returnsTheSame(MutableStateFlow(null), firebase::getImages, repository::getImages);
        returnsTheSame(MutableStateFlow(null), firebase::getMessage, repository::getMessage);
        returnsTheSame(MutableStateFlow(null), firebase::getShowProgressBar, repository::getShowProgressBar);
        repository.addImage(picture);
        verify(firebase).addImage(picture);
        repository.setImagePosition(2);
        verify(firebase).setImagePosition(2);
        repository.setDefault();
        verify(firebase).setDefault();
        repository.deleteImage();
        verify(firebase).deleteImage();
        repository.loadImages();
        verify(firebase).loadImages();
        repository.saveUserInformation("Ania", "Bio");
        verify(firebase).saveUserInformation("Ania", "Bio");
    }

    @Test
    void settings() {
        SettingsFirebase firebase = mock(SettingsFirebase.class);
        SettingsRepository repository = new SettingsRepository(firebase);

        returnsTheSame(MutableStateFlow(null), firebase::getDate, repository::getDate);
        returnsTheSame(MutableStateFlow(null), firebase::getSortByDistance, repository::getSortByDistance);
        returnsTheSame(MutableStateFlow(null), firebase::getShowMyLocation, repository::getShowMyLocation);
        returnsTheSame(MutableStateFlow(null), firebase::getAccountDeletion, repository::getAccountDeletion);
        SettingsViewModel viewModel = new SettingsViewModel(repository);
        viewModel.setDate("14/05/1997");
        verify(firebase).setDate("14/05/1997");
        viewModel.setShowMyLocation(true);
        verify(firebase).setShowMyLocation(true);
        viewModel.deleteAccount();
        verify(firebase).deleteAccount();
        viewModel.closeAccountDeletionError();
        verify(firebase).closeAccountDeletionError();
        viewModel.restartMatches();
        verify(firebase).restartMatches();
        viewModel.signOut();
        verify(firebase).signOut();
        viewModel.addMissingGeofireLocations();
        verify(firebase).addMissingGeofireLocations();
    }

    @Test
    void tags() {
        TagsFirebase firebase = mock(TagsFirebase.class);
        TagsRepository repository = new TagsRepository(firebase);
        TagsObject added = new TagsObject("bike", "Any", "18", "99", "100");
        TagsObject removed = new TagsObject("music", "Any", "18", "99", "100");

        returnsTheSame(MutableStateFlow(null), firebase::getAllTags, repository::getAllTags);
        repository.addTag(added);
        verify(firebase).addTag(added);
        repository.deleteTag(removed);
        verify(firebase).deleteTag(removed);

        PopularTagsFirebase popular = mock(PopularTagsFirebase.class);
        returnsTheSame(MutableStateFlow(null), popular::getAllPopularTags, new PopularTagsRepository(popular)::getAllPopularTags);
    }

    @Test
    void reportsAndOtherProfiles() {
        ReportFirebase reportFirebase = mock(ReportFirebase.class);
        ReportRepository reportRepository = new ReportRepository(reportFirebase);
        reportRepository.reportUser("adam", "Spam", "2026-01-01");
        verify(reportFirebase).reportUser("adam", "Spam", "2026-01-01");
        reportRepository.reportProblem("Crash", "2026-01-01");
        verify(reportFirebase).reportProblem("Crash", "2026-01-01");

        UserProfileFirebase profileFirebase = mock(UserProfileFirebase.class);
        UserProfileRepository profileRepository = new UserProfileRepository(profileFirebase);
        when(profileFirebase.getCurrentUserId()).thenReturn("me");
        assertEquals("me", profileRepository.getCurrentUserId());
        returnsTheSame(MutableStateFlow(null), () -> profileFirebase.getProfile("adam"), () -> profileRepository.getProfile("adam"));
        returnsTheSame(MutableStateFlow(null), () -> profileFirebase.isMatch("adam"), () -> profileRepository.isMatch("adam"));
        profileRepository.unmatch("adam");
        verify(profileFirebase).unmatch("adam");
    }

    @SuppressWarnings("unchecked")
    private static <T> void returnsTheSame(Object value, Supplier<T> source, Supplier<?> passedOn) {
        when(source.get()).thenReturn((T) value);
        assertSame(value, passedOn.get());
    }
}
