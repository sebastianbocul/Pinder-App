package com.pinder.app.tags

import com.google.firebase.database.DatabaseReference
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
