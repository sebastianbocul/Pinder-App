package com.pinder.app.chat

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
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
    fun chatRepository(auth: FirebaseAuth, database: DatabaseReference, lifecycle: ActivityRetainedLifecycle): ChatRepository {
        val repository = FirebaseChatRepository(auth, database)
        // Stop listening for messages when the chat screen is closed for good
        lifecycle.addOnClearedListener(repository::stop)
        return repository
    }

    @ActivityRetainedScoped
    @Provides
    fun chatViewModel(chatRepository: ChatRepository) = ChatViewModel(chatRepository)
}
