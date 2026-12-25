package com.pinder.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.pinder.app.persistance.ReportFirebase
import com.pinder.app.repository.ReportRepository
import com.pinder.app.viewmodels.ReportViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
object ReportModules {
    @ActivityRetainedScoped
    @Provides
    fun reportFirebase() = ReportFirebase(FirebaseDatabase.getInstance().reference, FirebaseAuth.getInstance().currentUser!!.uid)

    @ActivityRetainedScoped
    @Provides
    fun reportRepository(reportFirebase: ReportFirebase) = ReportRepository(reportFirebase)

    @ActivityRetainedScoped
    @Provides
    fun reportViewModel(reportRepository: ReportRepository) = ReportViewModel(reportRepository)
}
