package com.pinder.app.di

import android.content.Context
import com.pinder.app.persistance.MatchesFirebase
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
    fun matchesFirebase(@ApplicationContext context: Context) = MatchesFirebase(context)

    @ActivityRetainedScoped
    @Provides
    fun matchesRepository(matchesFirebase: MatchesFirebase) = MatchesRepository(matchesFirebase)

    @ActivityRetainedScoped
    @Provides
    fun matchesViewModel(matchesRepository: MatchesRepository) = MatchesViewModel(matchesRepository)
}
