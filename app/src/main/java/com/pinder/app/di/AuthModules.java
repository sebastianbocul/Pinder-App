package com.pinder.app.di;

import com.pinder.app.persistance.AuthFirebase;
import com.pinder.app.repository.AuthRepository;
import com.pinder.app.viewmodels.AuthViewModel;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
class AuthModules {
    @Singleton
    @Provides
    public static AuthFirebase authFirebase() {
        return new AuthFirebase();
    }

    @Singleton
    @Provides
    public static AuthRepository authRepository(AuthFirebase authFirebase) {
        return new AuthRepository(authFirebase);
    }
    @Singleton
    @Provides
    public static AuthViewModel authViewModel(AuthRepository authRepository) {
        return new AuthViewModel(authRepository);
    }
}


