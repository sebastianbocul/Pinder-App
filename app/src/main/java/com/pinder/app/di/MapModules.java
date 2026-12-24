package com.pinder.app.di;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.pinder.app.persistance.MapFirebase;
import com.pinder.app.repository.MapRepository;
import com.pinder.app.viewmodels.MapViewModel;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.components.ActivityRetainedComponent;
import dagger.hilt.android.scopes.ActivityRetainedScoped;

@Module
@InstallIn(ActivityRetainedComponent.class)
class MapModules {
    @ActivityRetainedScoped
    @Provides
    public static MapFirebase mapFirebase(ActivityRetainedLifecycle lifecycle) {
        MapFirebase mapFirebase = new MapFirebase(
                FirebaseDatabase.getInstance().getReference().child("Users"),
                FirebaseAuth.getInstance().getCurrentUser().getUid());
        // Stop listening for changes when the map is closed for good
        lifecycle.addOnClearedListener(mapFirebase::stop);
        return mapFirebase;
    }

    @ActivityRetainedScoped
    @Provides
    public static MapRepository mapRepository(MapFirebase mapFirebase) {
        return new MapRepository(mapFirebase);
    }

    @ActivityRetainedScoped
    @Provides
    public static MapViewModel mapViewModel(MapRepository mapRepository) {
        return new MapViewModel(mapRepository);
    }
}
