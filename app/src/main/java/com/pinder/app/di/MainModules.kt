package com.pinder.app.di

import android.content.Context
import android.preference.PreferenceManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.messaging.FirebaseMessaging
import com.pinder.app.persistance.DeviceLocation
import com.pinder.app.persistance.FirebaseCardsRepository
import com.pinder.app.persistance.FirebaseLikesRepository
import com.pinder.app.persistance.FirebaseLocationRepository
import com.pinder.app.persistance.FirebaseNotificationsRepository
import com.pinder.app.repository.CardsRepository
import com.pinder.app.repository.LikesRepository
import com.pinder.app.repository.LocationRepository
import com.pinder.app.repository.NotificationsRepository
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
    @Suppress("DEPRECATION") // The replacement is a separate library
    fun cardsRepository(
            @ApplicationContext context: Context,
            auth: FirebaseAuth,
            database: DatabaseReference,
            locationRepository: LocationRepository): CardsRepository =
            FirebaseCardsRepository(auth, database, locationRepository, PreferenceManager.getDefaultSharedPreferences(context))

    @ActivityRetainedScoped
    @Provides
    fun likesRepository(auth: FirebaseAuth, database: DatabaseReference): LikesRepository = FirebaseLikesRepository(auth, database)

    @ActivityRetainedScoped
    @Provides
    fun locationRepository(@ApplicationContext context: Context, auth: FirebaseAuth, database: DatabaseReference): LocationRepository =
            FirebaseLocationRepository(DeviceLocation(context), auth, database)

    @ActivityRetainedScoped
    @Provides
    fun notificationsRepository(
            @ApplicationContext context: Context,
            auth: FirebaseAuth,
            database: DatabaseReference,
            messaging: FirebaseMessaging): NotificationsRepository =
            FirebaseNotificationsRepository(context, auth, database, messaging)

    @ActivityRetainedScoped
    @Provides
    fun mainViewModel(cardsRepository: CardsRepository, likesRepository: LikesRepository, notificationsRepository: NotificationsRepository) =
            MainViewModel(cardsRepository, likesRepository, notificationsRepository)
}
