package com.pinder.app.di;

import com.pinder.app.persistance.ChatFirebase;
import com.pinder.app.repository.ChatRepository;
import com.pinder.app.viewmodels.ChatViewModel;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.components.ActivityRetainedComponent;
import dagger.hilt.android.scopes.ActivityRetainedScoped;

@Module
@InstallIn(ActivityRetainedComponent.class)
class ChatModules {
    @ActivityRetainedScoped
    @Provides
    public static ChatFirebase chatFirebase(ActivityRetainedLifecycle lifecycle) {
        ChatFirebase chatFirebase = new ChatFirebase();
        // Stop listening for messages when the chat screen is closed for good
        lifecycle.addOnClearedListener(chatFirebase::stop);
        return chatFirebase;
    }

    @ActivityRetainedScoped
    @Provides
    public static ChatRepository chatRepository(ChatFirebase chatFirebase) {
        return new ChatRepository(chatFirebase);
    }

    @ActivityRetainedScoped
    @Provides
    public static ChatViewModel chatViewModel(ChatRepository chatRepository) {
        return new ChatViewModel(chatRepository);
    }
}
