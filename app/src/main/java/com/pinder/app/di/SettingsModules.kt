package com.pinder.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.storage.FirebaseStorage
import com.pinder.app.persistance.FirebaseSettingsRepository
import com.pinder.app.repository.SettingsRepository
import com.pinder.app.viewmodels.SettingsViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object SettingsModules {
    @ActivityRetainedScoped
    @Provides
    fun settingsRepository(auth: FirebaseAuth, database: DatabaseReference, storage: FirebaseStorage): SettingsRepository =
            FirebaseSettingsRepository(auth, database, storage)

    @ActivityRetainedScoped
    @Provides
    fun settingsViewModel(settingsRepository: SettingsRepository) = SettingsViewModel(settingsRepository)
}
