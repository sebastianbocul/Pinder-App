package com.pinder.app.userprofile

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object UserProfileModules {
    @ActivityRetainedScoped
    @Provides
    fun userProfileRepository(auth: FirebaseAuth, database: DatabaseReference): UserProfileRepository =
            FirebaseUserProfileRepository(database, auth.currentUser!!.uid)

    @ActivityRetainedScoped
    @Provides
    fun userProfileViewModel(userProfileRepository: UserProfileRepository) = UserProfileViewModel(userProfileRepository)
}
