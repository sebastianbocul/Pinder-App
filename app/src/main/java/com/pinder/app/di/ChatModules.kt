package com.pinder.app.di

import com.pinder.app.persistance.ChatFirebase
import com.pinder.app.repository.ChatRepository
import com.pinder.app.viewmodels.ChatViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.ActivityRetainedLifecycle
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object ChatModules {
    @ActivityRetainedScoped
    @Provides
    fun chatFirebase(lifecycle: ActivityRetainedLifecycle): ChatFirebase {
        val chatFirebase = ChatFirebase()
        // Stop listening for messages when the chat screen is closed for good
        lifecycle.addOnClearedListener(chatFirebase::stop)
        return chatFirebase
    }

    @ActivityRetainedScoped
    @Provides
    fun chatRepository(chatFirebase: ChatFirebase) = ChatRepository(chatFirebase)

    @ActivityRetainedScoped
    @Provides
    fun chatViewModel(chatRepository: ChatRepository) = ChatViewModel(chatRepository)
}
