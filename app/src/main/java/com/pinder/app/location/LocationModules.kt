package com.pinder.app.location

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object LocationModules {
    @ActivityRetainedScoped
    @Provides
    fun locationRepository(@ApplicationContext context: Context, auth: FirebaseAuth, database: DatabaseReference): LocationRepository =
            FirebaseLocationRepository(DeviceLocation(context), auth, database)
}
