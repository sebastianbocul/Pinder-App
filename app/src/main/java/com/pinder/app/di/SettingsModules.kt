package com.pinder.app.di

import com.pinder.app.persistance.SettingsFirebase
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
    fun settingsFirebase() = SettingsFirebase()

    @ActivityRetainedScoped
    @Provides
    fun settingsRepository(settingsFirebase: SettingsFirebase) = SettingsRepository(settingsFirebase)

    @ActivityRetainedScoped
    @Provides
    fun settingsViewModel(settingsRepository: SettingsRepository) = SettingsViewModel(settingsRepository)
}
