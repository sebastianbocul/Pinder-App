package com.pinder.app.di

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.storage.FirebaseStorage
import com.pinder.app.persistance.FirebaseProfileRepository
import com.pinder.app.repository.ProfileRepository
import com.pinder.app.viewmodels.ProfileViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object ProfileModules {
    @ActivityRetainedScoped
    @Provides
    fun profileRepository(
            @ApplicationContext context: Context,
            auth: FirebaseAuth,
            database: DatabaseReference,
            storage: FirebaseStorage): ProfileRepository =
            FirebaseProfileRepository(context, auth, database, storage)

    @ActivityRetainedScoped
    @Provides
    fun profileViewModel(profileRepository: ProfileRepository) = ProfileViewModel(profileRepository)
}
