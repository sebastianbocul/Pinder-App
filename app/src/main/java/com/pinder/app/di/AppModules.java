package com.pinder.app.di;

import android.content.Context;
import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import dagger.hilt.android.qualifiers.ApplicationContext;

@Module
@InstallIn(SingletonComponent.class)
class AppModules {

    @Singleton
    @Provides
    public static Context application(@ApplicationContext Context context) {
        return context;
    }
}


