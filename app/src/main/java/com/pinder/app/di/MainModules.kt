package com.pinder.app.di

import android.content.Context
import com.pinder.app.persistance.DeviceLocation
import com.pinder.app.persistance.MainFirebase
import com.pinder.app.repository.MainRepository
import com.pinder.app.viewmodels.MainViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object MainModules {
    @ActivityRetainedScoped
    @Provides
    fun mainFirebase(@ApplicationContext context: Context) = MainFirebase(context, DeviceLocation(context))

    @ActivityRetainedScoped
    @Provides
    fun mainRepository(mainFirebase: MainFirebase) = MainRepository(mainFirebase)

    @ActivityRetainedScoped
    @Provides
    fun mainViewModel(mainRepository: MainRepository) = MainViewModel(mainRepository)
}
