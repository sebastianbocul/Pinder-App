package com.pinder.app.di

import com.pinder.app.persistance.AuthFirebase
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
    fun authFirebase() = AuthFirebase()

    @Singleton
    @Provides
    fun authRepository(authFirebase: AuthFirebase) = AuthRepository(authFirebase)

    @Singleton
    @Provides
    fun authViewModel(authRepository: AuthRepository) = AuthViewModel(authRepository)
}
