package com.pinder.app.di

import com.pinder.app.persistance.PopularTagsFirebase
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
    fun popularTagsFirebase() = PopularTagsFirebase()

    @ActivityRetainedScoped
    @Provides
    fun popularTagsRepository(popularTagsFirebase: PopularTagsFirebase) = PopularTagsRepository(popularTagsFirebase)

    @ActivityRetainedScoped
    @Provides
    fun popularTagsViewModel(popularTagsRepository: PopularTagsRepository) = PopularTagsViewModel(popularTagsRepository)
}
