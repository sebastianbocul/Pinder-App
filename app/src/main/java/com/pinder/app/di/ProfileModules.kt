package com.pinder.app.di

import android.content.Context
import com.pinder.app.persistance.ProfileFirebase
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
    fun profileFirebase(@ApplicationContext context: Context) = ProfileFirebase(context)

    @ActivityRetainedScoped
    @Provides
    fun profileRepository(profileFirebase: ProfileFirebase) = ProfileRepository(profileFirebase)

    @ActivityRetainedScoped
    @Provides
    fun profileViewModel(profileRepository: ProfileRepository) = ProfileViewModel(profileRepository)
}
