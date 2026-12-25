package com.pinder.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.pinder.app.persistance.FirebaseTagsRepository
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
    fun tagsRepository(auth: FirebaseAuth, database: DatabaseReference): TagsRepository =
            FirebaseTagsRepository(auth, database)

    @ActivityRetainedScoped
    @Provides
    fun tagsViewModel(tagsRepository: TagsRepository) = TagsViewModel(tagsRepository)
}
