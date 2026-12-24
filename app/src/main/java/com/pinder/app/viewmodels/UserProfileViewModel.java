package com.pinder.app.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.pinder.app.models.UserProfile;
import com.pinder.app.repository.UserProfileRepository;

public class UserProfileViewModel extends ViewModel {
    private final UserProfileRepository userProfileRepository;
    private LiveData<UserProfile> profile;
    private LiveData<Boolean> isMatch;

    public UserProfileViewModel(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    public String getCurrentUserId() {
        return userProfileRepository.getCurrentUserId();
    }

    /**
     * Loads the profile once; later calls, e.g. after a rotation, return the same data.
     */
    public LiveData<UserProfile> getProfile(String userId) {
        if (profile == null) {
            profile = userProfileRepository.getProfile(userId);
        }
        return profile;
    }

    public LiveData<Boolean> isMatch(String userId) {
        if (isMatch == null) {
            isMatch = userProfileRepository.isMatch(userId);
        }
        return isMatch;
    }

    public void unmatch(String userId) {
        userProfileRepository.unmatch(userId);
    }
}
