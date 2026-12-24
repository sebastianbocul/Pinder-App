package com.pinder.app.repository;

import androidx.lifecycle.LiveData;

import com.pinder.app.models.UserProfile;
import com.pinder.app.persistance.UserProfileFirebase;

public class UserProfileRepository {
    private final UserProfileFirebase userProfileFirebase;

    public UserProfileRepository(UserProfileFirebase userProfileFirebase) {
        this.userProfileFirebase = userProfileFirebase;
    }

    public String getCurrentUserId() {
        return userProfileFirebase.getCurrentUserId();
    }

    public LiveData<UserProfile> getProfile(String userId) {
        return userProfileFirebase.getProfile(userId);
    }

    public LiveData<Boolean> isMatch(String userId) {
        return userProfileFirebase.isMatch(userId);
    }

    public void unmatch(String userId) {
        userProfileFirebase.unmatch(userId);
    }
}
