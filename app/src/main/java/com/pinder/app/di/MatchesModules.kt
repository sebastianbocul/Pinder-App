package com.pinder.app.di

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.pinder.app.persistance.FirebaseMatchesRepository
import com.pinder.app.repository.MatchesRepository
import com.pinder.app.viewmodels.MatchesViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object MatchesModules {
    @ActivityRetainedScoped
    @Provides
    fun matchesRepository(
            @ApplicationContext context: Context,
            auth: FirebaseAuth,
            database: DatabaseReference): MatchesRepository =
            FirebaseMatchesRepository(context, auth, database)

    @ActivityRetainedScoped
    @Provides
    fun matchesViewModel(matchesRepository: MatchesRepository) = MatchesViewModel(matchesRepository)
}
