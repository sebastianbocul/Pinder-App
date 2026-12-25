package com.pinder.app.cards

import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.pinder.app.location.LocationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object CardsModules {
    @ActivityRetainedScoped
    @Provides
    fun cardsRepository(
            auth: FirebaseAuth,
            database: DatabaseReference,
            locationRepository: LocationRepository,
            preferences: SharedPreferences): CardsRepository =
            FirebaseCardsRepository(auth, database, locationRepository, preferences)

    @ActivityRetainedScoped
    @Provides
    fun likesRepository(auth: FirebaseAuth, database: DatabaseReference): LikesRepository = FirebaseLikesRepository(auth, database)
}
