package com.pinder.app.di;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.pinder.app.persistance.UserProfileFirebase;
import com.pinder.app.repository.UserProfileRepository;
import com.pinder.app.viewmodels.UserProfileViewModel;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.components.ActivityRetainedComponent;
import dagger.hilt.android.scopes.ActivityRetainedScoped;

@Module
@InstallIn(ActivityRetainedComponent.class)
class UserProfileModules {
    @ActivityRetainedScoped
    @Provides
    public static UserProfileFirebase userProfileFirebase() {
        return new UserProfileFirebase(
                FirebaseDatabase.getInstance().getReference(),
                FirebaseAuth.getInstance().getCurrentUser().getUid());
    }

    @ActivityRetainedScoped
    @Provides
    public static UserProfileRepository userProfileRepository(UserProfileFirebase userProfileFirebase) {
        return new UserProfileRepository(userProfileFirebase);
    }

    @ActivityRetainedScoped
    @Provides
    public static UserProfileViewModel userProfileViewModel(UserProfileRepository userProfileRepository) {
        return new UserProfileViewModel(userProfileRepository);
    }
}
