package com.pinder.app.common

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** The only place that repositories get Firebase from, so tests can give them another one. */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModules {
    @Provides
    fun auth(): FirebaseAuth = FirebaseAuth.getInstance()

    /** The root of the database. */
    @Provides
    fun database(): DatabaseReference = FirebaseDatabase.getInstance().reference

    @Provides
    fun storage(): FirebaseStorage = FirebaseStorage.getInstance()

    @Provides
    fun functions(): FirebaseFunctions = FirebaseFunctions.getInstance()

    @Provides
    fun messaging(): FirebaseMessaging = FirebaseMessaging.getInstance()
}
