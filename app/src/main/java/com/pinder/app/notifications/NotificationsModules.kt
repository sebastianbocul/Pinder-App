package com.pinder.app.notifications

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.messaging.FirebaseMessaging
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object NotificationsModules {
    @ActivityRetainedScoped
    @Provides
    fun notificationsRepository(
            auth: FirebaseAuth,
            database: DatabaseReference,
            messaging: FirebaseMessaging): NotificationsRepository =
            FirebaseNotificationsRepository(auth, database, messaging)
}
