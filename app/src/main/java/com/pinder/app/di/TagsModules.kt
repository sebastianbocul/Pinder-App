package com.pinder.app.di

import com.pinder.app.persistance.TagsFirebase
import com.pinder.app.repository.TagsRepository
import com.pinder.app.viewmodels.TagsViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object TagsModules {
    @ActivityRetainedScoped
    @Provides
    fun tagsFirebase() = TagsFirebase()

    @ActivityRetainedScoped
    @Provides
    fun tagsRepository(tagsFirebase: TagsFirebase) = TagsRepository(tagsFirebase)

    @ActivityRetainedScoped
    @Provides
    fun tagsViewModel(tagsRepository: TagsRepository) = TagsViewModel(tagsRepository)
}
