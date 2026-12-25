package com.pinder.app

import android.app.Application
import android.app.NotificationManager
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.database.FirebaseDatabase
import com.pinder.app.settings.Appearance
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BaseApplication : Application(), DefaultLifecycleObserver {
    override fun onCreate() {
        super<Application>.onCreate()
        Appearance.saved(this).show(this)
        FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        getSystemService(NotificationManager::class.java).cancelAll()
        inForeground = true
    }

    override fun onStop(owner: LifecycleOwner) {
        inForeground = false
    }

    companion object {
        /** Whether any screen of the app is visible. Then notifications are not needed. */
        @JvmField
        var inForeground = false
    }
}
