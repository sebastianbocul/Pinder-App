package com.pinder.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.pinder.app.persistance.FirebaseAuthRepository
import com.pinder.app.repository.AuthRepository
import com.pinder.app.viewmodels.AuthViewModel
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
