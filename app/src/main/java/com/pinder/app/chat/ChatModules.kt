package com.pinder.app.chat

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.ViewModelLifecycle
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

/** Each opened chat has its own repository, because it remembers the messages. */
@Module
@InstallIn(ViewModelComponent::class)
object ChatModules {
    @ViewModelScoped
    @Provides
    fun chatRepository(auth: FirebaseAuth, database: DatabaseReference, lifecycle: ViewModelLifecycle): ChatRepository {
        val repository = FirebaseChatRepository(auth, database)
        // Stop listening for messages when the chat is closed for good
        lifecycle.addOnClearedListener(repository::stop)
        return repository
    }
}
