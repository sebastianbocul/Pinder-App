package com.pinder.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.pinder.app.persistance.MapFirebase
import com.pinder.app.repository.MapRepository
import com.pinder.app.viewmodels.MapViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.ActivityRetainedLifecycle
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object MapModules {
    @ActivityRetainedScoped
    @Provides
    fun mapFirebase(lifecycle: ActivityRetainedLifecycle): MapFirebase {
        val mapFirebase = MapFirebase(FirebaseDatabase.getInstance().reference.child("Users"), FirebaseAuth.getInstance().currentUser!!.uid)
        // Stop listening for changes when the map is closed for good
        lifecycle.addOnClearedListener(mapFirebase::stop)
        return mapFirebase
    }

    @ActivityRetainedScoped
    @Provides
    fun mapRepository(mapFirebase: MapFirebase) = MapRepository(mapFirebase)

    @ActivityRetainedScoped
    @Provides
    fun mapViewModel(mapRepository: MapRepository) = MapViewModel(mapRepository)
}
