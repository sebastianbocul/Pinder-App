package com.pinder.app.cards

import android.content.Context
import android.preference.PreferenceManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.pinder.app.location.LocationRepository
import com.pinder.app.notifications.NotificationsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object CardsModules {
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
    fun cardsViewModel(cardsRepository: CardsRepository, likesRepository: LikesRepository, notificationsRepository: NotificationsRepository) =
            CardsViewModel(cardsRepository, likesRepository, notificationsRepository)
}
