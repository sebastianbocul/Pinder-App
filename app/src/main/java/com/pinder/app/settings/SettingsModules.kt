package com.pinder.app.settings

import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object SettingsModules {
    @ActivityRetainedScoped
    @Provides
    fun settingsRepository(auth: FirebaseAuth, database: DatabaseReference, preferences: SharedPreferences): SettingsRepository =
            FirebaseSettingsRepository(auth, database, preferences)

    @ActivityRetainedScoped
    @Provides
    fun accountRepository(auth: FirebaseAuth, database: DatabaseReference, storage: FirebaseStorage): AccountRepository =
            FirebaseAccountRepository(auth, database, storage)

    @Provides
    fun blockedRepository(auth: FirebaseAuth, database: DatabaseReference): BlockedRepository = FirebaseBlockedRepository(auth, database)
}
