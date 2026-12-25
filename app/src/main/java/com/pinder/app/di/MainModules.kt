package com.pinder.app.di

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.messaging.FirebaseMessaging
import com.pinder.app.persistance.DeviceLocation
import com.pinder.app.persistance.FirebaseMainRepository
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
    fun mainRepository(
            @ApplicationContext context: Context,
            auth: FirebaseAuth,
            database: DatabaseReference,
            messaging: FirebaseMessaging): MainRepository =
            FirebaseMainRepository(context, DeviceLocation(context), auth, database, messaging)

    @ActivityRetainedScoped
    @Provides
    fun mainViewModel(mainRepository: MainRepository) = MainViewModel(mainRepository)
}
