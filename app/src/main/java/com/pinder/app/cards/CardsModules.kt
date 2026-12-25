package com.pinder.app.cards

import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.functions.FirebaseFunctions
import com.pinder.app.location.LocationRepository
import com.pinder.app.tags.PREFERENCES_TAG
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Provider

@Module
@InstallIn(ActivityRetainedComponent::class)
object CardsModules {
    @ActivityRetainedScoped
    @Provides
    fun cardsRepository(
            auth: FirebaseAuth,
            database: DatabaseReference,
            locationRepository: LocationRepository,
            preferences: SharedPreferences,
            functions: Provider<FirebaseFunctions>): CardsRepository =
            // Tags are switched off, so only the preferences decide. To bring tags back, remove the last argument
            FirebaseCardsRepository(auth, database, functions::get, locationRepository, preferences, onlyTag = PREFERENCES_TAG)

    @ActivityRetainedScoped
    @Provides
    fun likesRepository(auth: FirebaseAuth, database: DatabaseReference): LikesRepository = FirebaseLikesRepository(auth, database)
}
