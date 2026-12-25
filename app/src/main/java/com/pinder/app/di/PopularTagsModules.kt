package com.pinder.app.di

import com.google.firebase.database.DatabaseReference
import com.pinder.app.persistance.FirebasePopularTagsRepository
import com.pinder.app.repository.PopularTagsRepository
import com.pinder.app.viewmodels.PopularTagsViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object PopularTagsModules {
    @ActivityRetainedScoped
    @Provides
    fun popularTagsRepository(database: DatabaseReference): PopularTagsRepository =
            FirebasePopularTagsRepository(database)

    @ActivityRetainedScoped
    @Provides
    fun popularTagsViewModel(popularTagsRepository: PopularTagsRepository) = PopularTagsViewModel(popularTagsRepository)
}
