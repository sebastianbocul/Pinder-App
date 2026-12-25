package com.pinder.app.login

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModules {
    @Singleton
    @Provides
    fun authRepository(auth: FirebaseAuth, database: DatabaseReference): AuthRepository =
            FirebaseAuthRepository(auth, database)

    @Singleton
    @Provides
    fun authViewModel(authRepository: AuthRepository) = AuthViewModel(authRepository)
}
