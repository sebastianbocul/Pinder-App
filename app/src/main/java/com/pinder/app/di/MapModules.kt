package com.pinder.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.pinder.app.persistance.FirebaseMapRepository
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
    fun mapRepository(auth: FirebaseAuth, database: DatabaseReference, lifecycle: ActivityRetainedLifecycle): MapRepository {
        val repository = FirebaseMapRepository(database.child("Users"), auth.currentUser!!.uid)
        // Stop listening for changes when the map is closed for good
        lifecycle.addOnClearedListener(repository::stop)
        return repository
    }

    @ActivityRetainedScoped
    @Provides
    fun mapViewModel(mapRepository: MapRepository) = MapViewModel(mapRepository)
}
